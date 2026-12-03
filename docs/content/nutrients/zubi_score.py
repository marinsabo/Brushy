"""Zubi Score v1: reproducible scoring of the nutrient CSVs (method: docs/content/ZUBI_SCORE.md).

Usage (from the repo root):
    python3 docs/content/nutrients/zubi_score.py            # score both CSVs, write proposed_scores.csv
    python3 docs/content/nutrients/zubi_score.py --selftest # check against the ZUBI_SCORE.md §5 table

Inputs:  foods_nutrients.csv (current foods), new_foods_candidates.csv (candidates) and
         app/src/main/assets/content/foods.json (current hand-placed scores, read only).
Output:  proposed_scores.csv next to this file.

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

COMPONENTS = ("SUGAR", "STARCH", "RETENTION", "COMBO", "ACID", "CONTACT", "PROTECT")
NUMERIC = ("total_sugars_g", "free_sugars_g", "starch_g", "calcium_mg")
YES_NO = ("sticky_retentive", "requires_chewing", "contains_xylitol_or_polyols", "long_contact")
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


def parse_food(row):
    """Validate one CSV row and return typed scoring inputs. Raises InputError on any blank."""
    fid = row.get("id", "?")
    blank = [k for k in NUMERIC + YES_NO + tuple(ENUMS) + ("ph",) if not str(row.get(k, "")).strip()]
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
    for k in YES_NO:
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


def zubi_score(f):
    """Return (score, components dict) for typed inputs, exactly as ZUBI_SCORE.md §3."""
    drink = f["form"] == "drink"
    x = DRINK_X if drink else 1
    free = f["free_sugars_g"]
    total = max(f["total_sugars_g"], free)
    starch_g = f["starch_g"]
    ca = f["calcium_mg"]
    s_eff = (free + INTRINSIC_W * (total - free)) * x          # effective sugar S
    m = MEAL_FACTOR if f["eating_context"] == "meal" else 1.0

    sugar = min(SUGAR_MAX, SUGAR_PER_G * s_eff)
    starch = min(STARCH_MAX, STARCH_PER_G * starch_g) * m
    retention = RETENTION_MAX * f["sticky_retentive"] * min(1.0, (total + starch_g) / RETENTION_CARB) * m
    combo = COMBO if free >= COMBO_FREE and starch_g >= COMBO_STARCH else 0.0

    acid = 0.0
    if f["ph"] < ACID_START:
        exposure = 1.0 if drink or f["long_contact"] else CHEWED_EXPOSURE
        shield = 1.0 - min(1.0, max(0.0, (ca - SHIELD_FROM) / SHIELD_SPAN))
        acid = ACID_MAX * min(1.0, (ACID_START - f["ph"]) / ACID_RANGE) * exposure * shield
    contact = CONTACT if f["long_contact"] and (s_eff >= 1 or acid > 0) else 0.0

    protect = min(CA_MAX, ca * CA_PER_MG)
    if f["requires_chewing"] and not f["sticky_retentive"]:
        protect += CHEW_CREDIT
    if f["contains_xylitol_or_polyols"] and total < POLYOL_MAX_SUGAR:
        protect += POLYOL_CREDIT
    protect = min(PROTECT_MAX, protect) * max(0.0, 1.0 - s_eff / PROTECT_FADE)

    raw = 10 - sugar - starch - retention - combo - acid - contact + protect
    score = min(10, max(0, round_half_up(raw)))
    red_line = free * x > RED_LINE
    if red_line:
        score = min(score, 4)
    comps = dict(SUGAR=sugar, STARCH=starch, RETENTION=retention, COMBO=combo, ACID=acid,
                 CONTACT=contact, PROTECT=protect, raw=raw, S=s_eff, red_line=red_line)
    return score, comps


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


# ZUBI_SCORE.md §5: the 15 reference foods and 8 spot checks (score after rounding).
EXPECTED = dict(water=10, milk=9, cheese=10, apple=8, banana=7, raisins=4, white_bread=7, chips=4,
                chocolate=4, gummies=0, cola=0, orange_juice=2, gum_xylitol=10, yogurt=10, carrot=10,
                chocolate_milk=4, fruit_yogurt=4, cake=0, candy=0, gum_sugar=1, pasta=8,
                sparkling_water=8, lemon=4)


def selftest():
    """Score the researcher's reference inputs and compare with §5 and with the prototype."""
    sys.dont_write_bytecode = True
    sys.path.insert(0, str(HERE.parent))
    import zubi_validation_sketch as sketch  # noqa: E402  (docs/content/zubi_validation_sketch.py)
    fails = 0
    for ref in sketch.REF:
        row = {k: ("" if v is None else str(v)) for k, v in ref.items()}
        f = parse_food(row)
        score, c = zubi_score(f)
        s_score, s_c = sketch.components(ref)
        same = score == s_score == EXPECTED[ref["id"]] and all(
            abs(c[a] - s_c[b]) < 1e-9 for a, b in (("SUGAR", "sugar"), ("STARCH", "starch"),
                                                    ("RETENTION", "retention"), ("COMBO", "combo"),
                                                    ("ACID", "acid"), ("CONTACT", "contact"),
                                                    ("PROTECT", "credit"), ("raw", "raw")))
        fails += not same
        print(f"{ref['id']:16} doc {EXPECTED[ref['id']]:2d}  sketch {s_score:2d}  script {score:2d}  "
              f"raw {c['raw']:6.2f}  {'ok' if same else 'MISMATCH'}")
    print("selftest:", "PASS" if not fails else f"FAIL ({fails})")
    return fails == 0


def main():
    ap = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    ap.add_argument("--selftest", action="store_true", help="check against ZUBI_SCORE.md §5")
    a = ap.parse_args()
    if a.selftest:
        sys.exit(0 if selftest() else 1)
    rows = score_all()
    write(rows)
    cur = [r for r in rows if r["dataset"] == "current"]
    print(f"wrote {OUT.relative_to(REPO)}: {len(cur)} current + {len(rows) - len(cur)} new foods")


if __name__ == "__main__":
    main()
