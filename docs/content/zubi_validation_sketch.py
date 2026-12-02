"""Zubi Score v1 prototype and validation against reference foods (approximate per-100 g values).

Field names follow docs/content/nutrients/foods_nutrients.csv (Codex job), plus the two proposed
fields `form` (solid | drink) and `long_contact` (yes | no).
"""
import math

SUGAR_PER_G = 0.25    # linear dose-response per g of effective sugar
SUGAR_MAX = 6.0       # reached at 24 g
INTRINSIC_W = 1 / 3   # weight of non-free (intrinsic + milk) sugars
DRINK_X = 2           # drinks: per-100 mL thresholds are half of food thresholds (UK FOP)
STARCH_PER_G, STARCH_MAX = 0.06, 3.0
RETENTION_MAX = 2.5
COMBO = 0.5
ACID_MAX = 4.5
ACID_RANGE = 2.5     # full penalty at pH <= 3.0
RED_FREE_SUGAR = 5.0 # g per 100 g (drinks: 2.5 g per 100 mL, via DRINK_X)
CONTACT = 1.0
CREDIT_MAX = 2.5


def ph_value(v):
    """'3.30–4.00' -> midpoint; '' -> None."""
    if v in ("", None):
        return None
    if isinstance(v, (int, float)):
        return float(v)
    parts = [float(p) for p in str(v).replace("–", "-").split("-") if p.strip()]
    return sum(parts) / len(parts)


def yes(v):
    return v in (True, "yes", 1)


def components(f):
    fs = f["free_sugars_g"]
    ts = max(f["total_sugars_g"], fs)
    starch = f["starch_g"]
    drink = f["form"] == "drink"
    meal = f["eating_context"] == "meal"
    x = DRINK_X if drink else 1
    s_free = fs * x
    s_eff = (fs + INTRINSIC_W * (ts - fs)) * x

    sugar = min(SUGAR_MAX, SUGAR_PER_G * s_eff)
    meal_f = 0.5 if meal else 1.0
    starch_p = min(STARCH_MAX, STARCH_PER_G * starch) * meal_f
    retention = RETENTION_MAX * yes(f["sticky_retentive"]) * min(1.0, (ts + starch) / 40) * meal_f
    combo = COMBO if fs >= 10 and starch >= 15 else 0.0

    ph = ph_value(f["ph"])
    acid = 0.0
    if ph is not None and ph < 5.5:
        exposure = 1.0 if (drink or yes(f["long_contact"])) else 0.5
        ca_f = 1 - min(1.0, max(0.0, (f["calcium_mg"] - 50) / 70))
        acid = ACID_MAX * min(1.0, (5.5 - ph) / ACID_RANGE) * exposure * ca_f
    contact = CONTACT if yes(f["long_contact"]) and (s_eff >= 1 or acid > 0) else 0.0

    credit_ca = min(1.5, f["calcium_mg"] / 400)
    credit_chew = 0.5 if yes(f["requires_chewing"]) and not yes(f["sticky_retentive"]) else 0.0
    credit_pol = 1.0 if yes(f["contains_xylitol_or_polyols"]) and ts < 1 else 0.0
    credit = min(CREDIT_MAX, credit_ca + credit_chew + credit_pol) * max(0.0, 1 - s_eff / 22.5)

    raw = 10 - sugar - starch_p - retention - combo - acid - contact + credit
    score = max(0, min(10, math.floor(raw + 0.5)))
    if s_free > RED_FREE_SUGAR:
        score = min(score, 4)
    return score, dict(sugar=sugar, starch=starch_p, retention=retention, combo=combo, acid=acid,
                       contact=contact, credit=credit, raw=raw)


def food(id, ts, fs, starch, prot, ca, ph, sticky, chew, pol, ctx, form="solid", contact="no", now=None):
    return dict(id=id, total_sugars_g=ts, free_sugars_g=fs, starch_g=starch, protein_g=prot,
                calcium_mg=ca, ph=ph, sticky_retentive=sticky, requires_chewing=chew,
                contains_xylitol_or_polyols=pol, eating_context=ctx, form=form, long_contact=contact,
                now=now)


# id, total sugars, free sugars, starch, protein, Ca, pH, sticky, chewing, polyols, context, form, long contact, current
REF = [
    food("water", 0, 0, 0, 0, 3, "6.9-7.6", "no", "no", "no", "snack", "drink", now=10),
    food("milk", 4.8, 0, 0, 3.4, 120, "6.4-6.8", "no", "no", "no", "meal", "drink", now=9),
    food("cheese", 0.5, 0, 0, 25, 700, 5.4, "no", "yes", "no", "meal", now=10),
    food("apple", 10.4, 0, 0.1, 0.3, 6, "3.3-4.0", "no", "yes", "yes", "snack", now=10),
    food("banana", 12.2, 0, 5.4, 1.1, 5, "4.5-5.2", "yes", "yes", "no", "snack", now=7),
    food("raisins", 59, 0, 0, 3.1, 50, "3.8-4.1", "no", "yes", "yes", "snack", now=3),
    food("white_bread", 5.0, 4.0, 45, 9, 140, "5.0-6.2", "yes", "yes", "no", "meal", now=7),
    food("chips", 0.5, 0.3, 50, 6.4, 21, 6.0, "yes", "yes", "no", "snack", now=4),
    food("chocolate", 52, 45, 5, 7.6, 189, 6.2, "no", "yes", "no", "snack", now=3),
    food("gummies", 46, 46, 0, 6.9, 5, 3.5, "yes", "yes", "no", "snack", now=1),
    food("cola", 10.6, 10.6, 0, 0, 2, "2.4-2.7", "no", "no", "no", "snack", "drink", "yes", now=1),
    food("orange_juice", 8.4, 8.4, 0, 0.7, 11, "3.3-4.2", "no", "no", "no", "snack", "drink", "yes", now=3),
    food("gum_xylitol", 0, 0, 0, 0, 0, 7.0, "no", "yes", "yes", "snack", contact="yes", now=10),
    food("yogurt", 4.7, 0, 0, 3.5, 121, "4.2-4.5", "no", "no", "no", "snack", now=9),
    food("carrot", 4.7, 0, 1.4, 0.9, 33, "5.9-6.4", "no", "yes", "no", "snack", now=10),
    # spot checks beyond the 15
    food("chocolate_milk", 9.5, 4.6, 0, 3.2, 112, 6.7, "no", "no", "no", "snack", "drink", "yes", now=4),
    food("fruit_yogurt", 10.3, 6.7, 1.1, 3.3, 112, 4.2, "no", "no", "no", "snack", now=4),
    food("cake", 37.8, 37, 20, 3.3, 70, 6.5, "yes", "yes", "no", "snack", now=3),
    food("candy", 62.9, 62.9, 0, 0, 3, "2.3-2.4", "no", "no", "no", "snack", contact="yes", now=1),
    food("gum_sugar", 66, 66, 0, 0, 0, 6.5, "yes", "yes", "no", "snack", contact="yes", now=1),
    food("pasta", 0.6, 0, 26, 5.8, 7, "6.1-6.5", "yes", "yes", "no", "meal", now=7),
    food("sparkling_water", 0, 0, 0, 0, 10, 5.0, "no", "no", "no", "snack", "drink", "yes", now=8),
    food("lemon", 2.5, 0, 0, 1.1, 26, 2.3, "no", "no", "no", "snack", contact="yes", now=4),
]

if __name__ == "__main__":
    rows = [(f, *components(f)) for f in REF]
    print(f"{'id':16} {'score':>5} {'now':>4} {'raw':>6} {'sug':>5} {'stch':>5} {'ret':>5} {'cmb':>4} {'acid':>5} {'cnt':>4} {'cred':>5}")
    for i, (f, s, c) in enumerate(rows):
        if i == 15:
            print("-- spot checks --")
        print(f"{f['id']:16} {s:5d} {f['now']:4d} {c['raw']:6.2f} {c['sugar']:5.2f} {c['starch']:5.2f} "
              f"{c['retention']:5.2f} {c['combo']:4.1f} {c['acid']:5.2f} {c['contact']:4.1f} {c['credit']:5.2f}")
    core = rows[:15]
    d = [abs(s - f["now"]) for f, s, _ in core]
    print("15 reference foods: mean |score - current| =", round(sum(d) / len(d), 2),
          "| colour flips:", [f["id"] for f, s, _ in rows if (s >= 5) != (f["now"] >= 5)])
    print("ranking:", " > ".join(f"{f['id']}({s})" for f, s, c in sorted(core, key=lambda r: -r[2]["raw"])))
