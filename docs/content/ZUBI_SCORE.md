# Zubi Score — method (v2)

> The owner approved v2 on 2026-12-03. §3–5 document v1 and §10 records the v2 changes.
> `nutrients/zubi_score.py` computes the bundled catalog scores and retains v1 for the reference
> self-test. Weights marked **[judgment]** are calibration choices.

## 1. Purpose

The Zubi Score tells a child aged 7–11 how much a food or drink endangers teeth: caries
(sugar → plaque acid) and erosion (acid from the food itself). It is not a nutrition score.
Salt, fat, caffeine and vitamins do not change it; they may appear as a pill.

The formula is meant to be:

- **reproducible**: the same per-100 g data always gives the same score;
- **auditable**: every point gained or lost comes from one named component;
- **explainable**: a dentist can check each term against a source, and a child can hear the
  main reason in one sentence ("puno šećera", "kiselo za caklinu", "lijepi se za zube").

## 2. Scale

Unchanged from the app (`Food.score: Int`, `Food.isGood = score >= 5`, PRODUCT_SPEC §8):

| Score | Colour / Brushy pose | Meaning |
|---|---|---|
| 10 | green, thumbs-up | protects teeth: no free sugar plus a protective factor |
| 8–9 | green | tooth-friendly: no free sugar, little acid |
| 5–7 | green | fine, best with a meal: intrinsic sugar, starch, mild acid |
| 3–4 | red, worried | free sugar, or strong acid, or starch that stays on the teeth |
| 1–2 | red | a lot of free sugar plus acid or long contact |
| 0 | red | sugar and acid and stickiness or long contact together |

## 3. Formula

All amounts are per 100 g (drinks: per 100 mL, recorded under the same `_g` fields).

```
Score = clamp( round( 10 − SUGAR − STARCH − RETENTION − COMBO − ACID − CONTACT + PROTECT ), 0, 10 )
then: if free sugar is above the red line, Score = min(Score, 4)
```

| Component | Formula | Range |
|---|---|---|
| Effective sugar `S` | `(free + (total − free) / 3) × (2 if drink)` | g |
| **SUGAR** | `min(6, 0.25 × S)` | 0–6 |
| **STARCH** | `min(3, 0.06 × starch) × m` | 0–3 |
| **RETENTION** | `2.5 × sticky × min(1, (total sugars + starch) / 40) × m` | 0–2.5 |
| **COMBO** | `0.5` if free ≥ 10 and starch ≥ 15 | 0–0.5 |
| **ACID** | `4.5 × min(1, (5.5 − pH) / 2.5) × exposure × calcium_shield`, only if pH < 5.5 | 0–4.5 |
| **CONTACT** | `1` if long contact and (S ≥ 1 or ACID > 0) | 0–1 |
| **PROTECT** | `min(2.5, calcium + chewing + polyol) × max(0, 1 − S / 22.5)` | 0–2.5 |
| Red line | free sugar `× (2 if drink)` > 5 → score ≤ 4 | |

where

- `m` (meal factor) = 0.5 if `eating_context = meal`, else 1;
- `sticky` = 1 if `sticky_retentive = yes`, else 0;
- `exposure` = 1 for drinks and long-contact foods, 0.5 for chewed solids;
- `calcium_shield` = `1 − clamp((calcium_mg − 50) / 70, 0, 1)` (no effect below 50 mg,
  full shield at 120 mg, the calcium of plain yoghurt);
- `calcium` credit = `min(1.5, calcium_mg / 400)`;
- `chewing` credit = 0.5 if `requires_chewing = yes` and `sticky_retentive = no`;
- `polyol` credit = 1 if `contains_xylitol_or_polyols = yes` and total sugars < 1 g (a sugar-free
  product sweetened with polyols, not fruit with natural sorbitol);
- pH given as a range (`3.30–4.00`) uses the midpoint; rounding is half-up.

### Pseudo-code

```python
def zubi_score(f):
    drink = f.form == "drink"
    x     = 2 if drink else 1
    free  = f.free_sugars_g
    total = max(f.total_sugars_g, free)
    S     = (free + (total - free) / 3) * x            # effective sugar
    m     = 0.5 if f.eating_context == "meal" else 1.0

    sugar     = min(6.0, 0.25 * S)
    starch    = min(3.0, 0.06 * f.starch_g) * m
    retention = 2.5 * (f.sticky_retentive == "yes") * min(1, (total + f.starch_g) / 40) * m
    combo     = 0.5 if free >= 10 and f.starch_g >= 15 else 0.0

    acid = 0.0
    ph = midpoint(f.ph)
    if ph < 5.5:
        exposure = 1.0 if drink or f.long_contact == "yes" else 0.5
        shield   = 1 - clamp((f.calcium_mg - 50) / 70, 0, 1)
        acid     = 4.5 * min(1, (5.5 - ph) / 2.5) * exposure * shield
    contact = 1.0 if f.long_contact == "yes" and (S >= 1 or acid > 0) else 0.0

    protect = min(1.5, f.calcium_mg / 400)
    if f.requires_chewing == "yes" and f.sticky_retentive == "no": protect += 0.5
    if f.contains_xylitol_or_polyols == "yes" and total < 1:        protect += 1.0
    protect = min(2.5, protect) * max(0.0, 1 - S / 22.5)

    raw   = 10 - sugar - starch - retention - combo - acid - contact + protect
    score = clamp(floor(raw + 0.5), 0, 10)
    if free * x > 5:                                     # red line
        score = min(score, 4)
    return score, {sugar, starch, retention, combo, acid, contact, protect, raw}
```

The prototype used for validation is `zubi_validation_sketch.py`; the production script is
`nutrients/zubi_score.py` (v2 by default, v1 reproduced term by term in `--selftest`).

## 4. Rationale per term

Evidence grades below ("convincing", "probable", "possible") are those of the WHO/FAO Expert
Consultation, TRS 916 (2003), Table 14 (caries) and Table 15 (erosion) [WHO-916].

### SUGAR — free sugars carry the score

- Free sugars are the necessary cause of caries; the amount of free sugars is a *convincing*
  risk factor [WHO-916], caries is lower below 10 % energy (moderate-quality evidence) [MK14],
  and WHO recommends < 10 % with a conditional < 5 % [WHO15]. Sheiham & James argue there is no
  safe threshold and that caries rises with intake on a log-linear scale [SJ15].
- **Linear term.** A prospective study in 1 702 adults found no curve fitting better than a
  straight line between amount of sugars and DMFT, and amount mattered more than frequency
  [Ber16]. A linear term with a ceiling is the simplest shape consistent with this.
- **Slope 0.25 per g and ceiling 6 [judgment]**, anchored on public labelling thresholds:
  5 g/100 g ("low" in UK front-of-pack labelling) costs 1.25 points; 22.5 g ("high") costs 5.6,
  enough to put any high-sugar food in the red without help from other terms [UK-FOP].
- **Free vs intrinsic.** Free sugars follow the WHO definition (added sugars plus sugars in
  honey, syrups, juices and concentrates) [WHO15]. Sugars inside whole fruit, vegetables and
  plain milk count at **1/3 weight [judgment]**: fresh fruit has a *probable* "no relationship"
  with caries [WHO-916] and milk is *possibly* protective, but dried fruit (concentrated intrinsic
  sugar) has *insufficient* evidence either way [WHO-916]. The 1/3 weight keeps an apple
  (10 g sugar → 0.9 points) green and still makes raisins (59 g → 4.9 points) red. Raisins alone
  did not drop plaque pH below 6 in children aged 7–11 [Utr09], which is why raisins do not fall
  further.
- **Drinks ×2 [judgment, from labelling].** UK front-of-pack thresholds for drinks are half of
  those for foods (low ≤ 2.5 g/100 mL, high > 11.25 g/100 mL) because a serving is larger
  [UK-FOP]. Doubling drink sugar per 100 mL applies the same logic.
- **Red line.** More than 5 g free sugar per 100 g (2.5 g per 100 mL) is never green. This keeps
  the existing rubric rule that protective factors never lift a sugary food into the green
  (`CONTENT_NOTES.md`, step 5), and uses the "low sugar" labelling line so a parent can check it
  on the pack. Protective credit also fades as sugar rises (`1 − S/22.5`), because the evidence
  for sugars is convincing while that for milk and xylitol is only possible [WHO-916].

### STARCH, RETENTION, COMBO — what stays on the teeth

- Cooked staple starch (rice, potatoes, bread) has a *convincing* "no relationship" with caries
  when eaten as part of meals [WHO-916]. Processed starches still show cariogenic potential in
  plaque-pH, animal and in-situ studies, especially with sugar and frequent eating [LvHK00]; the
  human data are not unequivocal [SJ15]. So starch costs little (**0.06 per g, ceiling 3
  [judgment]**) and the cost is **halved when the food is normally eaten with a meal
  [judgment]**.
- **Retention.** Measured tooth retention does not match perceived stickiness: cookies,
  crackers and potato chips were the most retained; caramels, jelly beans, raisins and milk
  chocolate were poorly retained [Kas91]. Retained starchy particles accumulate maltose and
  acids, reaching as much fermentable sugar as confectionery, and stay up to 20 min [Kas96].
  `sticky_retentive` should therefore be set from retention data where available, not from
  how sticky a food feels. The penalty scales with the fermentable carbohydrate present
  (`(sugars + starch) / 40`), so a sticky but carbohydrate-free food is not punished.
  **Weight 2.5 [judgment].**
- **Combo.** Cooked starch with sucrose (biscuits, cakes) is more cariogenic than sucrose alone
  in animal and plaque-pH studies, and WHO excludes "cakes, biscuits and snacks with added
  sugars" from the starch no-relationship finding [LvHK00; WHO-916]. **0.5 [judgment]**, small
  because human data are weak [SJ15].
- **Meal factor.** Between-meal eating of processed sugar- and starch-containing foods is
  consistently associated with more caries in children [HZS20], and sweets eaten with meals
  caused far less caries than the same sweets between meals in the Vipeholm study [Gus54]. The
  meal factor is applied to starch and retention only, not to free sugars, because free sugars
  are harmful in amount at any time [Ber16; SJ15].

### ACID — erosion

- Soft drinks and fruit juices are a *probable* cause of erosion [WHO-916]. In vitro, pH is the
  variable with the greatest effect on enamel softening; calcium and buffer capacity add to
  it [LMSW12]. pH is the dominant factor; buffer capacity matters in a pH-dependent way [BLS11].
- **pH 5.5 start.** Enamel hydroxyapatite starts to dissolve around pH 5.5; the term is zero
  above it. **Full penalty at pH ≤ 3.0 (range 2.5), maximum 4.5 [judgment]**, so that a
  highly acidic drink alone puts a sugar-free product near the red line.
- **Exposure.** Juices are more destructive than whole fruit in animal studies, and evidence
  for whole fruit causing erosion is *insufficient* [WHO-916]: chewed solids get **0.5
  [judgment]**; drinks and foods held in the mouth (sucked lemon, sour hard candy) get 1.
- **Calcium shield.** Plain yoghurt (pH ≈ 4.2) did not soften enamel in vitro [LMSW12];
  elevated calcium reduces erosion, but naturally occurring levels may not [BLS11]. So calcium
  has no effect below 50 mg/100 g and fully cancels the acid term at 120 mg/100 g
  (the calcium of plain yoghurt) **[judgment]**.
- **Titratable acidity is recorded but not used in v1.** The values in the nutrient CSV come in
  five incompatible units (% citric, % malic, mL of NaOH or KOH per 50 mL, mmol/L), and pH alone
  explains most of the variation [BLS11; LMSW12]. Add TA as a ×0.9 / ×1.2 modifier once it is
  normalised to mmol/L to pH 7.0.

### CONTACT — sipping and slow-dissolving

- Frequency and duration of sugar exposure are a *convincing* risk factor [WHO-916]; sticky
  sweets between meals caused the most caries at Vipeholm [Gus54]; frequent sipping of acidic
  drinks raises erosion risk [LMSW12; BLS11]. **1 point [judgment]** for drinks usually sipped
  over time and for lollipops, hard candy and chewing gum, but only when there is sugar or acid
  to prolong (plain water and xylitol gum are not penalised).

### PROTECT — cheese, dairy, chewing, xylitol

- **Calcium (dairy marker).** Hard cheese is *probably* protective, milk *possibly* [WHO-916].
  Cheese stimulates saliva, raises plaque calcium and phosphate, and its casein and casein
  phosphopeptides reduce demineralisation [Her91]. Calcium is used as the measurable marker of
  this dairy matrix (casein cannot be separated from protein in food tables). **Up to 1.5 points
  at 600 mg/100 g [judgment]**: hard cheese ≈ 1.5, milk and yoghurt ≈ 0.3.
- **Chewing.** Sugar-free chewing gum is *probably* protective and dietary fibre *possibly*
  [WHO-916]; the benefit of gum comes from stimulated saliva rather than an ingredient
  [Sto08]. Fibrous and firm foods that need chewing get **0.5 [judgment]**, but not when they
  are retentive (chewing chips makes a paste that stays on the teeth [Kas91]).
- **Polyols.** EFSA accepted that sugar-free chewing gum reduces tooth demineralisation [EFSA10]
  and that foods in which sugars are replaced by xylitol or other polyols maintain tooth
  mineralisation, on condition that plaque pH does not drop below 5.7 during and 30 min after
  eating and that the product is not erosive [EFSA11]; 100 % xylitol gum reduced caries risk
  in children [EFSA08]. Xylitol is not fermented; sorbitol gum does not drop plaque pH
  [Edg98]. **1 point [judgment]**, only for sugar-free products (total sugars < 1 g).
- **Cap 2.5 and fade with sugar.** Protection cannot cancel a large risk: the credit falls
  linearly to zero at 22.5 g effective sugar. Because the score is capped at 10, protection
  mostly separates 9 from 10 and keeps neutral foods at the top.

## 5. Validation

Approximate per-100 g values from USDA FoodData Central-style composition data and published pH
ranges; the same values as the reference script. "Now" is the hand-placed score from before v2 shipped.

| Food | Free / total sugar | Starch | Ca | pH | Sticky · chew · polyol · context | Sugar | Starch + ret. | Acid | Contact | Protect | **Score** | Now |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| Cheese (hard) | 0 / 0.5 | 0 | 700 | 5.4 | no · yes · no · meal | 0.04 | 0 | 0 | 0 | 1.99 | **10** | 10 |
| Xylitol gum | 0 / 0 | 0 | 0 | 7.0 | no · yes · yes · long contact | 0 | 0 | 0 | 0 | 1.50 | **10** | 10 |
| Carrot (raw) | 0 / 4.7 | 1.4 | 33 | 6.1 | no · yes · no · snack | 0.39 | 0.08 | 0 | 0 | 0.54 | **10** | 10 |
| Water | 0 / 0 | 0 | 3 | 7.3 | drink | 0 | 0 | 0 | 0 | 0.01 | **10** | 10 |
| Yoghurt (plain) | 0 / 4.7 | 0 | 121 | 4.35 | no · no · no · snack | 0.39 | 0 | 0 (shield) | 0 | 0.28 | **10** | 9 |
| Milk | 0 / 4.8 | 0 | 120 | 6.6 | drink · meal | 0.80 | 0 | 0 | 0 | 0.26 | **9** | 9 |
| Apple | 0 / 10.4 | 0.1 | 6 | 3.65 | no · yes · natural sorbitol · snack | 0.87 | 0.01 | 1.67 | 0 | 0.44 | **8** | 10 |
| Banana | 0 / 12.2 | 5.4 | 5 | 4.85 | yes · yes · no · snack | 1.02 | 1.42 | 0.59 | 0 | 0.01 | **7** | 7 |
| White bread | 4 / 5 | 45 | 140 | 5.6 | yes · yes · no · meal | 1.08 | 2.60 | 0 | 0 | 0.28 | **7** | 7 |
| Chips (crisps) | 0.3 / 0.5 | 50 | 21 | 6.0 | yes · yes · no · snack | 0.09 | 5.50 | 0 | 0 | 0.05 | **4** | 4 |
| Raisins | 0 / 59 | 0 | 62 | 3.95 | no · yes · natural sorbitol · snack | 4.92 | 0 | 1.40 | 0 | 0.08 | **4** | 3 |
| Milk chocolate | 45 / 52 | 5 | 189 | 6.2 | no · yes · no · snack | 6.00 | 0.30 | 0 | 0 | 0 | **4** | 3 |
| Orange juice | 8.4 / 8.4 | 0 | 11 | 3.75 | drink · sipped | 4.20 | 0 | 3.15 | 1 | 0.01 | **2** | 3 |
| Gummy candy | 46 / 46 | 0 | 5 | 3.5 | yes · yes · no · snack | 6.00 | 2.50 | 1.80 | 0 | 0 | **0** | 1 |
| Cola | 10.6 / 10.6 | 0 | 2 | 2.55 | drink · sipped | 5.30 | 0 | 4.50 | 1 | 0 | **0** | 1 |

Raw (unrounded) ranking: cheese 11.9 > xylitol gum 11.5 > carrot 10.1 > water 10.0 >
yoghurt 9.9 > milk 9.5 > apple 7.9 > banana 7.0 > white bread 6.6 > chips 4.5 > raisins 3.8 >
chocolate 3.7 > orange juice 1.7 > gummies −0.3 > cola −0.8.

**Result.** The ranking matches the dental consensus: cariostatic and neutral foods at the top
(cheese, xylitol gum, raw vegetables, water, plain dairy); whole fruit and staple starch in the
"fine with a meal" band; retentive starchy snacks, dried fruit and chocolate just in the red;
acidic sugary drinks and acidified sweets at the bottom. Against the hand-placed scores the
mean absolute difference is 0.53 points, no food changes colour, and the largest change is
apple (10 → 8, because of its acidity; see Limitations).

Spot checks outside the 15: chocolate milk 4 (now 4), fruit yoghurt 4 (4), cake 0 (3),
sour hard candy 0 (1), sugared gum 1 (1), pasta 8 (7), sparkling water 8 (8), lemon 4 (4).

**Sensitivity.** Changing sugars, starch or calcium by ±20 % or pH by ±0.3 moves any of the 15
scores by at most 1 point. Two foods can change colour: chips (starch −20 % → 5) and raisins
(sugar −20 % → 5). Both sit on the 4/5 boundary by nature, so their source values need care.

## 6. Data fields

Names follow `docs/content/nutrients/foods_nutrients.csv` (Codex job). Each value keeps its
`_source` and `_status` columns. A field marked *required* must not be blank: the scoring
script should stop with an error rather than treat a blank as zero.

| Field | Unit / values | Used in | Required |
|---|---|---|---|
| `total_sugars_g` | g per 100 g (drinks per 100 mL) | SUGAR, RETENTION, polyol credit | yes |
| `free_sugars_g` | g, approved UK definition in v2 | SUGAR, COMBO, red line | yes |
| `starch_g` | g | STARCH, RETENTION, COMBO | yes (0 if none) |
| `calcium_mg` | mg | calcium credit, calcium shield | yes |
| `ph` | number or range `a–b` (midpoint used) | ACID | yes |
| `sticky_retentive` | yes / no, from retention data where available [Kas91] | RETENTION, chewing credit | yes |
| `requires_chewing` | yes / no | chewing credit (v1 only) | yes |
| **`fibrous_chewing`** *(v2)* | yes / no: raw firm fruit, raw crisp vegetables, nuts and seeds | chewing credit, protective factor | yes |
| `contains_xylitol_or_polyols` | yes / no | polyol credit (only with total sugars < 1 g) | yes |
| `eating_context` | `meal` / `snack` | meal factor | yes |
| **`form`** *(new)* | `solid` / `drink` | drink ×2, ACID exposure | yes |
| **`long_contact`** *(new)* | yes / no: sipped over time, sucked or slowly dissolving (soft drinks, juices, lollipops, hard candy, gum, lemon wedge) | CONTACT, ACID exposure | yes |
| `protein_g` | g | not used in v1 (casein cannot be separated) | no |
| `phosphorus_mg` | mg | not used in v1 (phosphate inconclusive in humans [WHO-916]) | no |
| `fibre_g` | g | not used in v1 (captured by `requires_chewing`) | no |
| `titratable_acidity` + `_unit` | to be normalised to mmol/L to pH 7.0 | not used in v1 (units inconsistent) | no |

Notes for the CSV:

- `basis` is `100 g` for 107 of 108 rows, including drinks, so a separate `form` column is
  needed; drink sugars stay per 100 mL (≈ per 100 g).
- Blanks seen on 2026-12-02 that block scoring: `free_sugars_g` (bread, chocolate), `starch_g`
  (chocolate, gummies, chewing gums), `ph` (chips, gummies, gums, lollipop). Gummies and sour
  sweets need a measured pH; most contain citric or malic acid.
- `contains_xylitol_or_polyols = yes` on fruit (natural sorbitol) is correct data; the
  `total < 1 g` condition keeps it from earning the polyol credit.
- The script should write the components next to the score (e.g. a `zubi_components` column)
  so that reviewers and the pill rules below can use them.

## 7. Brushy comment and property pills

Pills and the comment are chosen from the components, so the text can never contradict the
score.

**Pill rules.** Each food shows 2–3 pills (sentence case, uppercased in the UI). Candidate pills
with their trigger:

| Pill | Colour | Trigger |
|---|---|---|
| *Puno šećera* | red | SUGAR ≥ 4 |
| *Dodani šećer* | red | red line hit and SUGAR < 4 |
| *Šećer bez vlakana* | red | free sugar comes from juice, fruit nectar or smoothie |
| *Lijepi se za zube* | red | RETENTION ≥ 1 and sugars > starch |
| *Škrob se lijepi* | red | STARCH + RETENTION ≥ 1 and starch ≥ sugars |
| *Malo se lijepi* | red | 0 < RETENTION < 1 and neither stronger sticking pill applies |
| *Kiselo za caklinu* | red | ACID ≥ 2 |
| *Malo kiselo* | red | 0.5 ≤ ACID < 2 |
| *Pijuckanje šteti* / *Dugo u ustima* | red | CONTACT = 1 (drink / solid) |
| *Bez šećera* | green | total sugars < 1 g |
| *Šećer u vlaknima* | green | free sugar 0, intrinsic sugar ≥ 5 g, SUGAR < 2 |
| *Puno kalcija* | green | calcium ≥ 100 mg |
| *Jača zube* | green | calcium credit ≥ 1 (≈ 400 mg) |
| *Smanjuje kiselinu* | green | calcium ≥ 100 mg and ACID = 0 with pH < 5.5 (shielded), or hard cheese |
| *Potiče slinu* | green | chewing credit |
| *Ne stvara kiselinu* | green | polyol credit |
| *Dobro uz obrok* | green | `eating_context = meal` and starch ≥ 15 g |

For foods with too few eligible pills, use the first applicable green fallback to lead on a
green score or to reach two pills. Each fallback can appear once.

| Fallback pill | Colour | Trigger |
|---|---|---|
| *Malo šećera* | green | 1 ≤ total sugars < 5 g |
| *Bez dodanog šećera* | green | free sugars = 0 and total sugars ≥ 1 g |
| *Ne lijepi se* | green | solid with `sticky_retentive = no` |
| *Gasi žeđ* | green | drink with zero total sugars and ACID = 0 |

Rank pills by the magnitude of the component in the trigger, using the table order for ties.
Rank *Škrob se lijepi* by STARCH + RETENTION and *Dobro uz obrok* by the meal discount.
Use the calcium, chewing and polyol credits before the overall protection cap and sugar fade.
Rank *Bez šećera* at zero. Lead with the highest-ranked green pill for scores ≥ 5 and the
highest-ranked red pill for scores ≤ 4. Fill the other slots in rank order, with at most one
green pill on foods scoring ≤ 4. The bundled catalog uses the dental triggers and fallbacks
in these tables.

**Comment rules.** One or two short sentences (≤ 90 characters), in the voice of the existing
comments:

1. Name the largest component in child words (sugar feeds the bacteria, acid softens enamel,
   it stays in the teeth, it helps saliva).
2. Add one action that fits the component: *uz obrok* (starch, retention, intrinsic sugar),
   *popij vodu poslije* (sugar, retention), *ne pijuckaj dugo* / *popij odjednom uz obrok*
   (CONTACT), *popij vodu poslije* (ACID; brushing-timing advice after acid is left out for
   children).
3. Bands 8–10: praise and one fact (cheese, water, crunchy vegetables). Bands 0–2: "rijetko,
   uz obrok, pa voda" — never forbid a food, never shame.

The hr-copy-editor and hr-lektor write the final Croatian text from these rules.

## 8. Limitations

- **Per-100 g, not per serving or per day.** Caries depends on daily amount and frequency
  [Ber16; WHO-916]; the score rates a food, not a diet. Drink doubling and the meal factor are
  coarse stand-ins for portion and pattern.
- **Most weights are judgments.** The direction of every term is evidence-based; the size of
  the weights (0.25 / g, 1/3, ×2, 0.06, 2.5, 4.5, 1, 1.5, 0.5) was set so that labelling anchors
  and the 15 reference foods land where the evidence and consensus place them. They should be
  reviewed by the dental co-author and changed only together with this validation table.
- **Fluoride and brushing are outside the score.** Fluoride is the strongest protective factor
  [WHO-916] and weakens the sugar–caries link [Ber16]; the score assumes normal fluoride
  toothpaste use.
- **Erosion uses pH only.** Titratable acidity, buffer capacity, phosphate and fluoride content
  also matter [LMSW12; BLS11]. In vitro erosion data do not translate one-to-one into clinical
  wear.
- **Stickiness is binary and uncertain.** Perceived and measured retention disagree [Kas91];
  where no retention data exist, `sticky_retentive` is an inference.
- **Apple drops from 10 to 8.** The formula penalises its acidity (pH ≈ 3.3–4.0) at half weight
  for a chewed solid. The owner approved the computed score of 8.
- **Bottom of the scale is crowded.** Cola, gummies, cake and sour candy all reach 0–1. This is
  consistent with the rubric ("0 = sugar + acid + stickiness or long contact") but gives the
  red band less spread than the hand-placed scores (cake 3 → 0).
- **Free-sugar data are estimates.** Food tables rarely report free sugars; they are derived
  from recipes or added-sugar databases. The red line at 5 g makes bread (≈ 1–5 g added sugar)
  sensitive to this estimate.
- **Not a clinical tool.** The score is educational for children and has not been validated
  against caries outcomes.

## 9. References

- [WHO-916] WHO/FAO. *Diet, nutrition and the prevention of chronic diseases.* WHO Technical
  Report Series 916, 2003; §5.6, Tables 14–15. https://www.fao.org/4/AC911E/ac911e07.htm
- [WHO15] WHO. *Guideline: Sugars intake for adults and children.* Geneva: WHO, 2015.
- [MK14] Moynihan PJ, Kelly SA. Effect on caries of restricting sugars intake: systematic
  review to inform WHO guidelines. *J Dent Res* 2014;93(1):8–18. PMID 24323509.
- [SJ15] Sheiham A, James WPT. Diet and dental caries: the pivotal role of free sugars
  reemphasized. *J Dent Res* 2015;94(10):1341–1347. PMID 26261186.
- [Ber16] Bernabé E, Vehkalahti MM, Sheiham A, Lundqvist A, Suominen AL. The shape of the
  dose-response relationship between sugars and caries in adults. *J Dent Res*
  2016;95(2):167–172. PMID 26553884.
- [LvHK00] Lingström P, van Houte J, Kashket S. Food starches and dental caries. *Crit Rev Oral
  Biol Med* 2000;11(3):366–380. PMID 11021636.
- [Kas91] Kashket S, Van Houte J, Lopez LR, Stocks S. Lack of correlation between food retention
  on the human dentition and consumer perception of food stickiness. *J Dent Res*
  1991;70(10):1314–1319. PMID 1939824.
- [Kas96] Kashket S, Zhang J, Van Houte J. Accumulation of fermentable sugars and metabolic
  acids in food particles that become entrapped on the dentition. *J Dent Res*
  1996;75(11):1885–1891. PMID 9003236.
- [HZS20] Hancock S, Zinn C, Schofield G. The consumption of processed sugar- and
  starch-containing foods, and dental caries: a systematic review. *Eur J Oral Sci*
  2020;128(6):467–475. PMID 33156952.
- [Gus54] Gustafsson BE et al. The Vipeholm dental caries study. *Acta Odontol Scand*
  1954;11:232–364.
- [LMSW12] Lussi A, Megert B, Shellis RP, Wang X. Analysis of the erosive effect of different
  dietary substances and medications. *Br J Nutr* 2012;107(2):252–262. PMID 21733310.
- [BLS11] Barbour ME, Lussi A, Shellis RP. Screening and prediction of erosive potential.
  *Caries Res* 2011;45(Suppl 1):24–32. PMID 21625130.
- [Her91] Herod EL. The effect of cheese on dental caries: a review of the literature.
  *Aust Dent J* 1991;36(2):120–125. PMID 1877906.
- [Edg98] Edgar WM. Sugar substitutes, chewing gum and dental caries — a review. *Br Dent J*
  1998;184(1):29–32. PMID 9479811.
- [Sto08] Stookey GK. The effect of saliva on dental caries. *J Am Dent Assoc* 2008;139
  Suppl:11S–17S. PMID 18595200.
- [EFSA08] EFSA NDA Panel. Xylitol chewing gum/pastilles and reduction of the risk of tooth decay
  (Article 14). *EFSA Journal* 2008;852.
- [EFSA10] EFSA NDA Panel. Sugar-free chewing gum and reduction of tooth demineralisation which
  reduces the risk of caries (Article 14). *EFSA Journal* 2010;8(10):1775.
- [EFSA11] EFSA NDA Panel. Sugar replacers (xylitol, sorbitol, mannitol, maltitol, lactitol,
  isomalt, erythritol, D-tagatose, isomaltulose, sucralose, polydextrose) and maintenance of
  tooth mineralisation by decreasing tooth demineralisation (Article 13(1)). *EFSA Journal*
  2011;9(4):2076.
- [Utr09] Utreja A, Lingström P, Evans CA, Salzmann LB, Wu CD. The effect of raisin-containing
  cereals on the pH of dental plaque in young children. *Pediatr Dent* 2009;31(7):498–503.
- [UK-FOP] Department of Health / Food Standards Agency. *Guide to creating a front of pack
  (FoP) nutrition label for pre-packed products sold through retail outlets.* 2016 (sugars:
  low ≤ 5 g/100 g, ≤ 2.5 g/100 mL; high > 22.5 g/100 g, > 11.25 g/100 mL).

## 10. v2 changes (2026-12-03)

Scoring all 168 foods with v1 (`nutrients/SCORES_REVIEW.md`, first run) showed three
structural problems: 33 of 108 foods at 10, including sausage, hot dog and butter; 24 at 0–1,
with cookies and cake at the level of cola; and a meal/snack flag worth up to 2.75 points
(fries 8, popcorn 4). v2 fixes each with a rule that follows from the evidence already cited in
§4. No weight was tuned to reproduce the hand-placed scores.

### 10.1 Chewing credit only for firm, fibrous foods

**Change.** The 0.5 chewing credit now uses a new field `fibrous_chewing` (raw firm fruit, raw
crisp vegetables, nuts and seeds) instead of `requires_chewing` (anything chewed, including
ham, pâté and soft bread).

**Why.** The evidence for chewing is about *stimulated saliva*: sugar-free gum is protective
through saliva, not an ingredient [Sto08], and fibre is only *possibly* protective [WHO-916].
Chewing an apple does not remove plaque [Rub18], so the credit cannot rest on "cleaning".
Saliva flow scales with how hard and how long a food must be chewed; soft processed meat,
butter, pâté or cooked pasta give no more stimulation than any meal. Cheese keeps its
protection through the calcium credit [Her91] and no longer also gets the chewing credit.
Lemon is sucked, not chewed: `requires_chewing = no` (data fix).

### 10.2 10 needs a protective factor

**Change.** A food without a protective factor scores at most 9. Protective factors:
calcium ≥ 100 mg/100 g (dairy matrix [WHO-916; Her91]), the polyol credit [EFSA10; EFSA11],
the fibrous-chewing credit (§10.1), or plain water (a drink with no sugar, no starch and
pH ≥ 6.5).

**Why.** The scale (§2) defines 10 as "no free sugar *plus a protective factor*" and 8–9 as
"tooth-friendly: no free sugar, little acid". v1 did not enforce the "plus": absence of harm
rounded up to 10. Water is the one exception without a mechanism of its own: it is the
reference drink that replaces sugary and acidic drinks and clears the mouth. Mineral waters,
still or sparkling, dissolved about a hundred times less apatite than soft drinks and
carbonation was not an important factor [Par01], so sparkling water counts as plain water.
This option was chosen over flattening SUGAR because it changes no evidence-based dose term;
it only applies the definition of the top band.

### 10.3 One ceiling for fermentable substrate

**Change.** STARCH is limited so that SUGAR + STARCH ≤ 6 (the existing SUGAR ceiling).
RETENTION, COMBO, ACID and CONTACT are unchanged and still add on top.

**Why.** Sugars and starch act through the same mechanism: plaque bacteria ferment them to
acid, and retained starch particles reach as much fermentable sugar as confectionery [Kas96].
The plaque-pH (Stephan) curve reaches its minimum at a moderate substrate dose; more substrate
prolongs the drop rather than deepening it [Ste44]. v1 gave sugar and starch separate
ceilings, so a biscuit paid for "acid production" twice (up to 9 points) while its extra
mechanisms (stays on the teeth, cooked starch with sucrose) were already scored by RETENTION
and COMBO. With one substrate ceiling, the bottom of the scale is ordered by the *number of
mechanisms*: sugar alone (chocolate 4) < sugar + retention (cookies 1, cake 2) < sugar + acid
+ long contact (cola, lemonade, lollipop, sour sweets 0).

### 10.4 Meal discount at most 1 point

**Change.** For `eating_context = meal`, STARCH and RETENTION are still halved, but the total
discount is capped at 1 point.

**Why.** The meal effect is an effect of *eating frequency*: between-meal eating of processed
sugar- and starch-containing foods is what is associated with caries [HZS20], and Vipeholm
compared the same sweets at or between meals [Gus54]. Frequency is graded *convincing*, but
the amount of sugars mattered more than frequency in the prospective dose–response data
[Ber16]. A per-food flag also cannot know how often a child actually eats the food. The
discount therefore gets the same size as the CONTACT term, the formula's other
frequency/duration modifier (1 point), and stays smaller than the amount terms.
Fries go from 8 (v1) to 7 and popcorn stays at 4; the remaining gap comes from starch amount
(32.5 vs 58.7 g) and the meal context, both measured.

### 10.5 Data fixes that move scores

- Hamburger free sugar: 4.0 g from the FNDDS recipe (bun 52 g + patty 65 g, food code
  27510575) plus 17 g ketchup (FNDDS guideline amount on a regular sandwich), using FPED
  added sugars for white bread (4.2 g/100 g) and ketchup (18.9 g/100 g). v1 used the upper
  bound 5.95 g.
- Apple purée, nectars, smoothies and jam keep the UK free-sugars rule [Swa18]: sugars in
  purées and jam count as free because the cell structure is broken. WHO 2015 alone names
  only juices and concentrates.

### 10.6 Validation (v2)

The 23 reference rows of §5, from the same inputs (`fibrous_chewing = yes` for apple and
carrot):

| Food | v1 | v2 | Raw v2 | Food | v1 | v2 | Raw v2 |
|---|---|---|---|---|---|---|---|
| Cheese | 10 | 10 | 11.45 | Chips | 4 | 4 | 4.46 |
| Xylitol gum | 10 | 10 | 11.00 | Raisins | 4 | 4 | 3.70 |
| Carrot | 10 | 10 | 10.07 | Milk chocolate | 4 | 4 | 4.00 |
| Water | 10 | 10 | 10.01 | Orange juice | 2 | 2 | 1.66 |
| Yoghurt | 10 | 10 | 9.89 | Gummies | 0 | 0 | −0.30 |
| Milk | 9 | 9 | 9.46 | Cola | 0 | 0 | −0.80 |
| Apple | 8 | 8 | 7.90 | Chocolate milk | 4 | 4 | 6.01 |
| Banana | 7 | 7 | 6.98 | Fruit yoghurt | 4 | 4 | 8.01 |
| White bread | 7 | **5** | 5.00 | Cake | 0 | **1** | 1.00 |
| Pasta | 8 | 8 | 7.74 | Hard candy | 0 | 0 | −1.50 |
| Sparkling water | 8 | 8 | 8.12 | Sugared gum | 1 | 1 | 0.50 |
| Lemon | 4 | 4 | 4.35 | | | | |

Only white bread (meal discount capped; 5 is still "fine with a meal") and cake (substrate
ceiling) change. On the full dataset (108 foods): 13 foods at 10 (v1: 33), 9 at 0 (v1: 14),
mean absolute change against the hand-placed scores 0.93 (v1: 1.13), 5 colour flips (v1: 6).
Details: `nutrients/SCORES_REVIEW.md`.

### 10.7 New references

- [Ste44] Stephan RM. Intra-oral hydrogen-ion concentrations associated with dental caries
  activity. *J Dent Res* 1944;23(4):257–266.
- [Par01] Parry J, Shaw L, Arnaud MJ, Smith AJ. Investigation of mineral waters and soft drinks
  in relation to dental erosion. *J Oral Rehabil* 2001;28(8):766–772. PMID 11556958.
- [Rub18] Rubido S, García-Caballero L, Abeleira MT, et al. Effect of chewing an apple on dental
  plaque removal and on salivary bacterial viability. *PLoS One* 2018;13(7):e0199812.
  PMID 30020943.
- [Swa18] Swan GE, Powell NA, Knowles BL, Bush MT, Levy LB. A definition of free sugars for the
  UK. *Public Health Nutr* 2018;21(9):1636–1638. doi:10.1017/S136898001800085X.
