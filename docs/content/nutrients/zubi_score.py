"""Zubi Score v2: reproducible scoring of the nutrient CSVs (method: docs/content/ZUBI_SCORE.md).

Usage (from the repo root):
    python3 docs/content/nutrients/zubi_score.py            # score both CSVs, write proposed_scores.csv
    python3 docs/content/nutrients/zubi_score.py --write-foods # update scores and pills in the app catalog
    python3 docs/content/nutrients/zubi_score.py --selftest # check against the ZUBI_SCORE.md §5 table

Inputs:  foods_nutrients.csv (current foods), new_foods_candidates.csv (candidates) and
         app/src/main/assets/content/foods.json (bundled catalog).
Output:  proposed_scores.csv by default, or updated foods.json with --write-foods.

A blank required field is an error, never a zero (ZUBI_SCORE.md §6). Standard library only.
"""
import argparse
import csv
import json
import math
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
REPO = HERE.parents[2]
CSV_FILES = (("current", HERE / "foods_nutrients.csv"), ("new", HERE / "new_foods_candidates.csv"))
FOODS_JSON = REPO / "app/src/main/assets/content/foods.json"
OUT = HERE / "proposed_scores.csv"

# Weights (ZUBI_SCORE.md §3-4). Most are [judgment] calibration choices; change only together with
# the validation table.
SUGAR_PER_G, SUGAR_MAX = 0.25, 6.0
INTRINSIC_W = 1 / 3          # weight of intrinsic (whole fruit, vegetable, plain milk) sugars
DRINK_X = 2                  # drinks: UK FOP drink thresholds are half the food thresholds
STARCH_PER_G, STARCH_MAX = 0.06, 3.0
MEAL_FACTOR = 0.5            # starch and retention when normally eaten with a meal
MEAL_DISCOUNT_MAX = 1.0      # v2: the meal discount is at most 1 point (same size as CONTACT)
RETENTION_MAX, RETENTION_CARB = 2.5, 40.0
COMBO, COMBO_FREE, COMBO_STARCH = 0.5, 10.0, 15.0
ACID_MAX, ACID_START, ACID_RANGE = 4.5, 5.5, 2.5   # zero at pH 5.5, full at pH <= 3.0
CHEWED_EXPOSURE = 0.5
SHIELD_FROM, SHIELD_SPAN = 50.0, 70.0              # calcium shield: none < 50 mg, full at 120 mg
CONTACT = 1.0
CA_PER_MG, CA_MAX = 1 / 400, 1.5
CHEW_CREDIT, POLYOL_CREDIT, POLYOL_MAX_SUGAR = 0.5, 1.0, 1.0
PROTECT_MAX, PROTECT_FADE = 2.5, 22.5
RED_LINE = 5.0               # free sugar g/100 g (drinks 2.5 g/100 mL through DRINK_X)
GREEN_FROM = 5               # Food.isGood = score >= 5
NO_PROTECTION_MAX = 9        # v2: 10 needs a protective factor (or plain water)
PROTECTIVE_CALCIUM = 100.0   # mg; the dairy threshold of the "Puno kalcija" pill
WATER_MIN_PH = 6.5           # plain water: a drink with no sugar, no starch and a neutral pH

# Method switches. V1 is the formula as first published (zubi_validation_sketch.py); V2 adds the
# calibration of ZUBI_SCORE.md §10. --selftest checks both.
V1 = dict(chew_field="requires_chewing", substrate_cap=False, meal_discount_max=None, protection_cap=False)
V2 = dict(chew_field="fibrous_chewing", substrate_cap=True, meal_discount_max=MEAL_DISCOUNT_MAX,
          protection_cap=True)

COMPONENTS = ("SUGAR", "STARCH", "RETENTION", "COMBO", "ACID", "CONTACT", "PROTECT")
NUMERIC = ("total_sugars_g", "free_sugars_g", "starch_g", "calcium_mg")
YES_NO = ("sticky_retentive", "requires_chewing", "fibrous_chewing", "contains_xylitol_or_polyols",
          "long_contact")
ENUMS = {"eating_context": ("meal", "snack"), "form": ("solid", "drink")}


class InputError(ValueError):
    pass


def parse_ph(text):
    """'3.30–4.00' -> 3.65 (midpoint); '5.40' -> 5.4."""
    parts = [p for p in str(text).replace("–", "-").split("-") if p.strip()]
    if not 1 <= len(parts) <= 2:
        raise InputError(f"bad pH {text!r}")
    vals = [float(p) for p in parts]
    return sum(vals) / len(vals)


def parse_food(row, yes_no=YES_NO):
    """Validate one CSV row and return typed scoring inputs. Raises InputError on any blank."""
    fid = row.get("id", "?")
    blank = [k for k in NUMERIC + yes_no + tuple(ENUMS) + ("ph",) if not str(row.get(k, "")).strip()]
    if blank:
        raise InputError(f"{fid}: blank required field(s): {', '.join(blank)}")
    f = {"id": fid}
    for k in NUMERIC:
        try:
            f[k] = float(row[k])
        except ValueError:
            raise InputError(f"{fid}: {k} is not a number: {row[k]!r}") from None
        if f[k] < 0:
            raise InputError(f"{fid}: {k} is negative")
    for k in yes_no:
        if row[k] not in ("yes", "no"):
            raise InputError(f"{fid}: {k} must be yes/no, got {row[k]!r}")
        f[k] = row[k] == "yes"
    for k, allowed in ENUMS.items():
        if row[k] not in allowed:
            raise InputError(f"{fid}: {k} must be one of {allowed}, got {row[k]!r}")
        f[k] = row[k]
    f["ph"] = parse_ph(row["ph"])
    return f


def round_half_up(x):
    return math.floor(x + 0.5)


def zubi_score(f, method=V2):
    """Return (score, components dict) for typed inputs (ZUBI_SCORE.md §3, v2 changes in §10)."""
    drink = f["form"] == "drink"
    x = DRINK_X if drink else 1
    free = f["free_sugars_g"]
    total = max(f["total_sugars_g"], free)
    starch_g = f["starch_g"]
    ca = f["calcium_mg"]
    s_eff = (free + INTRINSIC_W * (total - free)) * x          # effective sugar S
    meal = f["eating_context"] == "meal"

    sugar = min(SUGAR_MAX, SUGAR_PER_G * s_eff)
    starch = min(STARCH_MAX, STARCH_PER_G * starch_g)
    if method["substrate_cap"]:                                # v2: one ceiling for all substrate
        starch = min(starch, max(0.0, SUGAR_MAX - sugar))
    retention = RETENTION_MAX * f["sticky_retentive"] * min(1.0, (total + starch_g) / RETENTION_CARB)
    discount = 0.0
    if meal:
        discount = (1 - MEAL_FACTOR) * (starch + retention)
        if method["meal_discount_max"] is not None:            # v2: at most 1 point
            discount = min(discount, method["meal_discount_max"])
        share = discount / (starch + retention) if starch + retention else 0.0
        starch, retention = starch * (1 - share), retention * (1 - share)
    combo = COMBO if free >= COMBO_FREE and starch_g >= COMBO_STARCH else 0.0

    acid = 0.0
    if f["ph"] < ACID_START:
        exposure = 1.0 if drink or f["long_contact"] else CHEWED_EXPOSURE
        shield = 1.0 - min(1.0, max(0.0, (ca - SHIELD_FROM) / SHIELD_SPAN))
        acid = ACID_MAX * min(1.0, (ACID_START - f["ph"]) / ACID_RANGE) * exposure * shield
    contact = CONTACT if f["long_contact"] and (s_eff >= 1 or acid > 0) else 0.0

    chew = f[method["chew_field"]] and not f["sticky_retentive"]
    polyol = f["contains_xylitol_or_polyols"] and total < POLYOL_MAX_SUGAR
    protect = min(CA_MAX, ca * CA_PER_MG) + CHEW_CREDIT * chew + POLYOL_CREDIT * polyol
    protect = min(PROTECT_MAX, protect) * max(0.0, 1.0 - s_eff / PROTECT_FADE)

    raw = 10 - sugar - starch - retention - combo - acid - contact + protect
    score = min(10, max(0, round_half_up(raw)))
    plain_water = drink and total == 0 and starch_g == 0 and f["ph"] >= WATER_MIN_PH
    protective = ca >= PROTECTIVE_CALCIUM or chew or polyol or plain_water
    capped_9 = method["protection_cap"] and not protective and score > NO_PROTECTION_MAX
    if capped_9:                                               # v2: neutral is not protective
        score = NO_PROTECTION_MAX
    red_line = free * x > RED_LINE
    if red_line:
        score = min(score, 4)
    comps = dict(SUGAR=sugar, STARCH=starch, RETENTION=retention, COMBO=combo, ACID=acid,
                 CONTACT=contact, PROTECT=protect, raw=raw, S=s_eff, red_line=red_line,
                 protective=protective, capped_9=capped_9, meal_discount=discount,
                 CHEW=CHEW_CREDIT * chew, POLYOL=POLYOL_CREDIT * polyol)
    return score, comps


# Reference foods whose juice or cheese type is not captured by the scoring inputs.
JUICE_FOODS = {"juice", "orange_juice", "smoothie", "grape_juice", "tangerine_juice",
               "nectar_peach", "nectar_apricot"}
HARD_CHEESES = {"cheese"}  # The catalog models Sir with Edam.


def property_pills(f, score, c):
    """Select the strongest eligible green and red pills (ZUBI_SCORE.md §7)."""
    free = f["free_sugars_g"]
    total = max(f["total_sugars_g"], free)
    starch = f["starch_g"]
    ca = f["calcium_mg"]
    retention = c["RETENTION"]
    acid = c["ACID"]
    drink = f["form"] == "drink"
    calcium_credit = min(CA_MAX, ca * CA_PER_MG)
    chew_credit = c["CHEW"]
    polyol_credit = c["POLYOL"]

    # Stable table order breaks ties between pills with the same component weight.
    red = [
        (c["SUGAR"] >= 4, c["SUGAR"], "Puno šećera"),
        (c["red_line"] and c["SUGAR"] < 4, c["SUGAR"], "Dodani šećer"),
        (free > 0 and f["id"] in JUICE_FOODS, c["SUGAR"], "Šećer bez vlakana"),
        (retention >= 1 and total > starch, retention, "Lijepi se za zube"),
        (c["STARCH"] + retention >= 1 and starch >= total, c["STARCH"] + retention, "Škrob se lijepi"),
        (0 < retention < 1 and (total > starch or c["STARCH"] + retention < 1), retention, "Malo se lijepi"),
        (acid >= 2, acid, "Kiselo za caklinu"),
        (0.5 <= acid < 2, acid, "Malo kiselo"),
        (c["CONTACT"] == CONTACT, c["CONTACT"], "Pijuckanje šteti" if drink else "Dugo u ustima"),
    ]
    green = [
        (total < 1, 0, "Bez šećera"),
        (free == 0 and total >= 5 and c["SUGAR"] < 2, c["SUGAR"], "Šećer u vlaknima"),
        (ca >= PROTECTIVE_CALCIUM, calcium_credit, "Puno kalcija"),
        (calcium_credit >= 1, calcium_credit, "Jača zube"),
        ((ca >= PROTECTIVE_CALCIUM and acid == 0 and f["ph"] < ACID_START)
         or f["id"] in HARD_CHEESES, calcium_credit, "Smanjuje kiselinu"),
        (chew_credit > 0, chew_credit, "Potiče slinu"),
        (polyol_credit > 0, polyol_credit, "Ne stvara kiselinu"),
        (f["eating_context"] == "meal" and starch >= 15, c["meal_discount"], "Dobro uz obrok"),
    ]
    candidates = [(weight, good, label) for good, group in ((False, red), (True, green))
                  for eligible, weight, label in group if eligible]
    candidates.sort(key=lambda pill: pill[0], reverse=True)
    primary_good = score >= GREEN_FROM
    # Fill gaps in the table for foods with few penalties or protective components.
    fallback = [
        (1 <= total < 5, "Malo šećera"),
        (free == 0 and total >= 1, "Bez dodanog šećera"),
        (not drink and not f["sticky_retentive"], "Ne lijepi se"),
        (drink and total == 0 and acid == 0, "Gasi žeđ"),
    ]
    leading = next((pill for pill in candidates if pill[1] == primary_good), None)
    if leading is None and primary_good:
        leading = next(((0, True, label) for eligible, label in fallback if eligible), None)
    if leading is None:
        raise InputError(f"{f['id']}: no eligible leading pill")
    selected = [leading]
    for pill in candidates:
        if pill == leading or (not primary_good and pill[1] and any(good for _, good, _ in selected)):
            continue
        selected.append(pill)
        if len(selected) == 3:
            break
    if len(selected) < 2 and (primary_good or not any(good for _, good, _ in selected)):
        for eligible, label in fallback:
            pill = (0, True, label)
            if eligible and pill != leading:
                selected.append(pill)
                break
    if len(selected) < 2:
        raise InputError(f"{f['id']}: fewer than two eligible pills")
    return [{"text": label, "good": good} for _, good, label in selected]


def colour_sensitive(f, score):
    """True if ±20 % sugars, starch or calcium, or pH ±0.3, flips the colour (ZUBI_SCORE.md §5)."""
    green = score >= GREEN_FROM
    variants = []
    for k in ("total_sugars_g", "free_sugars_g", "starch_g", "calcium_mg"):
        for mult in (0.8, 1.2):
            variants.append({**f, k: f[k] * mult})
    for d in (-0.3, 0.3):
        variants.append({**f, "ph": f["ph"] + d})
    variants.append({**f, "total_sugars_g": f["total_sugars_g"] * 0.8, "free_sugars_g": f["free_sugars_g"] * 0.8})
    variants.append({**f, "total_sugars_g": f["total_sugars_g"] * 1.2, "free_sugars_g": f["free_sugars_g"] * 1.2})
    return any((zubi_score(v)[0] >= GREEN_FROM) != green for v in variants)


def dominant(c):
    pen = {k: c[k] for k in COMPONENTS if k != "PROTECT"}
    top = max(pen, key=pen.get)
    if c["PROTECT"] > pen[top]:
        return "PROTECT"
    return top if pen[top] > 0 else "none"


def expected_foods():
    """Compute v2 scores and pills for all bundled and candidate IDs from the nutrient inputs."""
    expected = {}
    for _, path in CSV_FILES:
        with path.open(newline="", encoding="utf-8") as fh:
            for row in csv.DictReader(fh):
                food = parse_food(row)
                fid = food["id"]
                if fid in expected:
                    raise InputError(f"{path.name}: duplicate nutrient ID {fid}")
                score, components = zubi_score(food)
                expected[fid] = (score, property_pills(food, score, components))
    return expected


def write_foods():
    original = FOODS_JSON.read_text(encoding="utf-8")
    catalog = json.loads(original)
    expected = expected_foods()
    ids = {food["id"] for food in catalog["foods"]}
    if len(ids) != len(catalog["foods"]) or ids != expected.keys():
        raise InputError(f"Catalog IDs must match nutrient IDs. Missing: {sorted(expected.keys() - ids)}. "
                         f"Unexpected: {sorted(ids - expected.keys())}.")
    for food in catalog["foods"]:
        food["score"], food["properties"] = expected[food["id"]]
    updated = json.dumps(catalog, ensure_ascii=False, indent=2) + "\n"
    if updated != original:
        FOODS_JSON.write_text(updated, encoding="utf-8")


def load_current_scores():
    data = json.loads(FOODS_JSON.read_text(encoding="utf-8"))
    return {f["id"]: f["score"] for f in data["foods"]}


def score_all():
    current = load_current_scores()
    rows, errors = [], []
    for dataset, path in CSV_FILES:
        with path.open(newline="", encoding="utf-8") as fh:
            for row in csv.DictReader(fh):
                try:
                    f = parse_food(row)
                except InputError as e:
                    errors.append(f"{path.name}: {e}")
                    continue
                score, c = zubi_score(f)
                cur = current.get(f["id"]) if dataset == "current" else None
                if dataset == "current" and cur is None:
                    errors.append(f"{path.name}: {f['id']} is not in foods.json")
                    continue
                rows.append(dict(
                    id=f["id"], name_hr=row["name_hr"], dataset=dataset,
                    current_score="" if cur is None else cur, proposed_score=score,
                    delta="" if cur is None else score - cur,
                    **{k: f"{c[k]:.2f}" for k in COMPONENTS}, raw=f"{c['raw']:.2f}",
                    red_line="yes" if c["red_line"] else "no",
                    capped_9="yes" if c["capped_9"] else "no",
                    dominant=dominant(c),
                    colour_change="" if cur is None else
                    ("yes" if (score >= GREEN_FROM) != (cur >= GREEN_FROM) else "no"),
                    boundary_4_5="yes" if score in (4, 5) and colour_sensitive(f, score) else "no",
                ))
    if errors:
        sys.exit("zubi_score: cannot score, fix the inputs first:\n  " + "\n  ".join(errors))
    return rows


def write(rows):
    with OUT.open("w", newline="", encoding="utf-8") as fh:
        w = csv.DictWriter(fh, fieldnames=list(rows[0]), lineterminator="\n")
        w.writeheader()
        w.writerows(rows)


# ZUBI_SCORE.md §5 (v1) and §10 (v2): the 15 reference foods and 8 spot checks, scored from the
# researcher's reference inputs in zubi_validation_sketch.py.
EXPECTED_V1 = dict(water=10, milk=9, cheese=10, apple=8, banana=7, raisins=4, white_bread=7, chips=4,
                   chocolate=4, gummies=0, cola=0, orange_juice=2, gum_xylitol=10, yogurt=10, carrot=10,
                   chocolate_milk=4, fruit_yogurt=4, cake=0, candy=0, gum_sugar=1, pasta=8,
                   sparkling_water=8, lemon=4)
EXPECTED_V2 = dict(water=10, milk=9, cheese=10, apple=8, banana=7, raisins=4, white_bread=5, chips=4,
                   chocolate=4, gummies=0, cola=0, orange_juice=2, gum_xylitol=10, yogurt=10, carrot=10,
                   chocolate_milk=4, fruit_yogurt=4, cake=1, candy=0, gum_sugar=1, pasta=8,
                   sparkling_water=8, lemon=4)
# v2 input: firm, fibrous foods among the reference foods (the sketch predates the field).
FIBROUS_REF = {"apple", "carrot"}


def selftest():
    """V1 must equal the prototype term by term; both versions must match their expected table."""
    sys.dont_write_bytecode = True
    sys.path.insert(0, str(HERE.parent))
    import zubi_validation_sketch as sketch  # noqa: E402  (docs/content/zubi_validation_sketch.py)
    pairs = (("SUGAR", "sugar"), ("STARCH", "starch"), ("RETENTION", "retention"), ("COMBO", "combo"),
             ("ACID", "acid"), ("CONTACT", "contact"), ("PROTECT", "credit"), ("raw", "raw"))
    fails = 0
    print(f"{'food':16} {'v1 doc':>6} {'sketch':>6} {'v1':>3} {'v2 doc':>6} {'v2':>3} {'v2 raw':>7}")
    for ref in sketch.REF:
        row = {k: ("" if v is None else str(v)) for k, v in ref.items()}
        row["fibrous_chewing"] = "yes" if ref["id"] in FIBROUS_REF else "no"
        f = parse_food(row)
        s1, c1 = zubi_score(f, V1)
        s2, c2 = zubi_score(f, V2)
        sk, skc = sketch.components(ref)
        ok = (s1 == sk == EXPECTED_V1[ref["id"]] and s2 == EXPECTED_V2[ref["id"]]
              and all(abs(c1[a] - skc[b]) < 1e-9 for a, b in pairs))
        fails += not ok
        print(f"{ref['id']:16} {EXPECTED_V1[ref['id']]:6d} {sk:6d} {s1:3d} {EXPECTED_V2[ref['id']]:6d} {s2:3d} "
              f"{c2['raw']:7.2f}  {'ok' if ok else 'MISMATCH'}")
    print("selftest:", "PASS" if not fails else f"FAIL ({fails})")
    return fails == 0


def main():
    ap = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    ap.add_argument("--selftest", action="store_true", help="check against ZUBI_SCORE.md §5")
    ap.add_argument("--write-foods", action="store_true", help="update bundled scores and pills from both CSVs")
    a = ap.parse_args()
    if a.selftest:
        sys.exit(0 if selftest() else 1)
    if a.write_foods:
        try:
            write_foods()
        except InputError as error:
            ap.exit(1, f"zubi_score: {error}\n")
        return
    rows = score_all()
    write(rows)
    cur = [r for r in rows if r["dataset"] == "current"]
    print(f"wrote {OUT.relative_to(REPO)}: {len(cur)} current + {len(rows) - len(cur)} new foods")


if __name__ == "__main__":
    main()
