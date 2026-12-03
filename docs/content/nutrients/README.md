# Nutrient data and Zubi Score inputs

Per-100 g composition and dental factors for every food in the app (`foods_nutrients.csv`,
108 rows, one per `foods.json` entry) and for 60 candidate foods
(`new_foods_candidates.csv`). They are the inputs to the Zubi Score
(`../ZUBI_SCORE.md`), computed by `zubi_score.py`.

| File | What it is |
|---|---|
| `foods_nutrients.csv` | Current foods; `zubi_score` is the hand-placed score copied from `foods.json` |
| `new_foods_candidates.csv` | Candidate foods, same columns without `zubi_score` |
| `zubi_score.py` | Scoring script (standard library only); `--selftest` checks ZUBI_SCORE.md §5 |
| `proposed_scores.csv` | Script output: proposed score, delta and every component |
| `SCORES_REVIEW.md` | Review of the proposed scores and the owner decisions |

```
python3 docs/content/nutrients/zubi_score.py --selftest
python3 docs/content/nutrients/zubi_score.py
```

## 1. Field definitions

Every measured or derived value has two companion columns: `<field>_source` (where the value
comes from, in words) and `<field>_status` (how good it is, §3). `requires_chewing`,
`eating_context`, `form` and `long_contact` have a `_source` rationale only.

| Field | Unit / values | Meaning | Used in score |
|---|---|---|---|
| `id`, `name_hr`, `aliases` | text | App id, Croatian name, search aliases (`|`-separated) | — |
| `basis` | `100 g` / `100 mL` | Amount the values refer to. Drinks are per 100 mL ≈ 100 g even where `basis` says `100 g` | — |
| `reference_food` | text | The concrete food the values describe (the "example" of a generic app food) | — |
| `fdc_ids`, `fdc_reference_foods` | FDC ids | USDA FoodData Central records used (`|`-separated for recipes) | — |
| `total_sugars_g` | g | Total sugars | SUGAR, RETENTION, polyol credit |
| `free_sugars_g` | g | Free sugars, WHO 2015 definition (added sugars + sugars in honey, syrups, juices, concentrates); purées, smoothies and jam counted as free (Swan et al. 2018) | SUGAR, COMBO, red line |
| `starch_g` | g | Starch; where no analysed starch exists, carbohydrate by difference − sugars − fibre | STARCH, RETENTION, COMBO |
| `protein_g` | g | Protein | no (v1) |
| `calcium_mg` | mg | Calcium, marker of the dairy matrix | calcium credit, calcium shield |
| `phosphorus_mg` | mg | Phosphorus | no (v1) |
| `fibre_g` | g | Dietary fibre | no (v1) |
| `ph` | number or range `a–b` | pH; the script uses the midpoint of a range | ACID |
| `titratable_acidity`, `_unit` | mixed units | As published; units are not yet normalised | no (v1) |
| `sticky_retentive` | yes / no | Stays on the teeth, from retention data where available (Kashket 1991) | RETENTION, chewing credit |
| `requires_chewing` | yes / no | Food that is chewed (any texture) | v1 chewing credit only |
| `fibrous_chewing` | yes / no | Raw firm fruit, raw crisp vegetables, nuts and seeds: chewing that stimulates saliva | v2 chewing credit, protective factor |
| `contains_xylitol_or_polyols` | yes / no | Contains xylitol or other polyols (also natural sorbitol in fruit) | polyol credit if total sugars < 1 g |
| `eating_context` | `meal` / `snack` | How the food is normally eaten | meal factor (halves STARCH, RETENTION; v2: at most 1 point) |
| `form` | `solid` / `drink` | Drunk (drink: sugar ×2, full acid exposure) or eaten | SUGAR, ACID, red line |
| `long_contact` | yes / no | Sipped over time, sucked or slowly dissolving | CONTACT, ACID exposure |
| `zubi_score` | 0–10 | Hand-placed score from `foods.json` (current foods only) | no (comparison) |

## 2. How `form`, `long_contact` and `fibrous_chewing` were set (2026-12-03)

- `fibrous_chewing = yes` for 24 foods: raw firm fruit (apple, pear, citrus, grapes, berries,
  stone fruit, kiwi, pineapple, fruit salad), raw crisp vegetables (carrot, cucumber, pepper,
  tomato, cherry tomatoes, lettuce, mixed salad), nuts, peanuts and seeds. `no` for soft raw
  fruit (banana, watermelon, melon), cooked or processed foods, and the lemon (sucked).

- `form = drink` for the 28 foods drunk from a cup or bottle: milk, kefir, drinkable yoghurt
  and flavoured kefir, chocolate milk, cocoa, waters, teas, juices, nectars, smoothie, syrup,
  soft, sports, energy and vitamin drinks. Soups and stews (`soup`, `lentil_stew`,
  `bean_stew_bacon`, `green_bean_stew`) are `solid`: eaten with a spoon as a meal course.
- `long_contact = yes` for 30 foods: drinks usually sipped between meals (juices, nectars,
  soft/iced/sports/energy/vitamin drinks, syrup, smoothie, sweet and fruit tea, plain tea,
  sparkling water, cocoa, chocolate milk, flavoured kefir) and foods sucked or chewed for long
  (hard candy, lollipop, ice lolly, both chewing gums, lemon wedge). Plain water, milk, kefir
  and drinkable yoghurt are `no`. Gummies, sour gummies and caramels are chewed, so `no`.

## 3. Status values

| Status | Meaning |
|---|---|
| `reference` | Taken directly from the named source for the reference food |
| `derived` | Calculated from referenced values by a stated rule (e.g. carbohydrate − sugars − fibre; sucrose = free sugar) |
| `recipe_estimate` | Weighted from ingredient records by recipe weights (data job, 2026-12-02) |
| `proxy_estimate` | Taken from a similar food (data job, 2026-12-02) |
| `inferred` | Set from texture or composition reasoning, rationale in `_source` |
| `estimate` | Filled 2026-12-03: a proxy food, a span of a dish's components, or a conservative bound, with the reasoning in `_source` |

Fill rules used on 2026-12-03 (all stated in the `_source` text):

- **Starch**: FDC carbohydrate by difference − total sugars − fibre (an upper bound: the
  residual may hold organic acids, sorbitol or gums). Exception: confectionery, ice lollies and
  gum have no starch ingredient; their residual is glucose-syrup oligosaccharides or gum base,
  so starch = 0 (`estimate`).
- **Free sugars**: from the FDC sugar profile where it separates sucrose and lactose; from the
  WHO/UK definition for juices, purées and jam (free = total); for products whose sugars are
  mostly added but the split is unknown, a conservative upper bound free = total
  (`estimate`). Exception (v2): hamburger 4.0 g from the FNDDS bun-plus-ketchup recipe
  (`SCORES_REVIEW.md` §2).
- **pH**: FDA/CFSAN table value for the food or a close proxy; for mixed dishes the range
  spanning the main components (`estimate`). A pH ≥ 5.5 does not affect the score.

## 4. Coverage (2026-12-03)

All fields the score needs are filled for all 168 foods. Counts by status:

| Field | Current foods (108) | Candidates (60) |
|---|---|---|
| `total_sugars_g` | 96 reference, 10 proxy, 2 recipe | 25 reference, 12 proxy, 23 recipe |
| `free_sugars_g` | 74 derived, 23 recipe, 4 proxy, 7 estimate | 20 derived, 35 recipe, 5 estimate |
| `starch_g` | 29 reference, 15 derived, 33 proxy, 22 inferred, 1 recipe, 8 estimate | 2 reference, 29 derived, 5 proxy, 7 inferred, 17 recipe |
| `calcium_mg` | 94 reference, 11 proxy, 2 recipe, 1 estimate | 23 reference, 13 proxy, 23 recipe, 1 estimate |
| `ph` | 54 reference, 13 proxy, 41 estimate | 8 reference, 7 proxy, 45 estimate |
| `sticky_retentive` | 9 reference, 99 inferred | 60 inferred |
| `contains_xylitol_or_polyols` | 1 reference, 12 proxy, 95 inferred | 7 proxy, 53 inferred |
| `titratable_acidity` | 20 reference, 4 proxy, 84 blank | 2 reference, 1 proxy, 57 blank |
| `phosphorus_mg`, `fibre_g` | 1 blank each (vitamin drink) | 1 blank each (orange soda) |

The weakest inputs for scoring are pH (86 of 168 are estimates) and free sugars (data tables
rarely report them). `sticky_retentive` is inferred for all but 9 foods.

## 5. Sources

Citations resolved on 2026-12-03 from the data job's search log and the papers themselves.
Keys marked **unresolved** could not be traced to one publication. Their values are still in
the CSVs, but they should be re-sourced before the data is published.

Short keys as they appear in the `_source` columns.

**Composition**

- **FDC** — USDA FoodData Central (SR Legacy and FNDDS Survey records), https://fdc.nal.usda.gov;
  values for this run fetched through the FDC API on 2026-12-03.
- **FPED** — USDA Food Patterns Equivalents Database, added sugars in teaspoon equivalents per
  FNDDS food code (1 tsp eq. = 4.2 g).
- **CoFID** — UK Composition of Foods Integrated Dataset (McCance and Widdowson), by food code.
- **Labels** — manufacturer labels: Mlinar (burek), Konzum (vitamin drink), Orbit gum, Croatian
  orange soda; Alpen Original muesli ingredient list (raisins 16%) and Open Food Facts
  ingredient estimates.

**Free-sugar definition**

- **WHO 2015** — WHO. *Guideline: Sugars intake for adults and children.* Geneva, 2015.
- **Swan 2018** — Swan GE, Powell NA, Knowles BL, Bush MT, Levy LB. A definition of free sugars
  for the UK. *Public Health Nutr* 2018;21(9):1636–1638. doi:10.1017/S136898001800085X.

**pH**

- **FDA** — US FDA/CFSAN. *Approximate pH of Foods and Food Products*, April 2007 (archived
  copy; first published 2003). Entries cited by name, e.g. "FDA Bread, white".
- **Engineering ToolBox** — Food and Foodstuff pH values (2003), used for butter and the soft
  drink range only.
- **Bae 2020** — Bae SM, Cho MG, Jeong JY. Effects of addition timing of NaCl and sodium
  tripolyphosphate and cooking rate on pink color in cooked ground chicken breasts. *Food Sci
  Anim Resour* 2020;40(2):231–241. doi:10.5851/kosfa.2020.e7.
- **Wagoner** — Wagoner SN, Marshall TA, Qian F, Wefel JS. In vitro enamel erosion associated
  with commercially available original and sour candies. *JADA* 2009;140(7):906–913.
- **Brand 2009** — Brand HS, Gambon DL, Paap A, et al. The erosive potential of lollipops.
  *Int Dent J* 2009;59(6). doi:10.1922/IDJ_2182Brand05.
- **Souza 2020** — Souza BM, Vertuan M, Gonçalves IVB, Magalhães AC. Effect of different citrus
  sweets on the development of enamel erosion in vitro. *J Appl Oral Sci* 2020;28. doi:10.1590/1678-7757-2020-0182.
- **Shen 2017** — Shen P, Walker GD, Yuan Y, et al. Food acid content and erosive potential of
  sugar-free confections. *Aust Dent J* 2017;62(2):215–222.
- **Phelan & Rees 2003** — Phelan J, Rees J. The erosive potential of some herbal teas. *J Dent*
  2003;31(4):241–246.
- **Muz** — Mužinić D, Vrček D, Ivanišević Malčić A, Matijević J, Rošin Grget K, Jukić Krmek S.
  The concentration of fluorides in tap water and commercial bottled beverages. *Acta Stomatol
  Croat* 2012;46(1):23–30. Table 1 gives the pH of Croatian waters and drinks. Carbonated drinks
  were degassed for 12 h before measurement.
- **Gasic15** — Barac R, Gasic J, Trutic N, Sunaric S, et al. Erosive effect of different soft
  drinks on enamel surface in vitro: application of stylus profilometry. *Med Princ Pract*
  2015;24(5):451–457. doi:10.1159/000433435 (Table 2: Coca-Cola 2.67, Cedevita 3.49,
  strawberry yoghurt 4.21).
- **Barac** — Barac R, Popović J, Nikolić M, et al. Evaluation of the erosion potential of
  fourteen commercial beverages by measuring pH and determining titratable acidity. *Acta Med
  Medianae* 2023;62(3):24–31. doi:10.5633/amm.2023.0304.
- **Zimmer** — Zimmer S, Kirchner G, Bizhang M, Benedix M. Influence of various acidic beverages
  on tooth erosion. Evaluation by a new method. *PLoS One* 2015;10(6):e0129462 (Table 1:
  Coca-Cola light 2.59, Red Bull 3.38).
- **Neretva** — Maslov Bandić L, Vlahoviček-Kahlina K, Sigurnjak Bureš M, et al. Fruit quality
  of Satsuma mandarins from Neretva Valley and their flavonoid and carotenoid content.
  *Horticulturae* 2023;9(3):383.
- **Brews** — Wyrostek J, Kowalski R. The effect of water mineralization on the extraction of
  active compounds from selected herbs and on the antioxidant properties of the obtained brews.
  *Foods* 2021;10(6):1227 (chamomile 5.52–7.27).
- **Lemonade** — Tamer CE, Yekeler FZ, Çopur ÖU, İncedayı B, et al. A study of fortification of
  lemonade with herbal extracts. *Food Sci Technol (Campinas)* 2017;37(1):45–51.
  doi:10.1590/1678-457x.06016 (identified from the data-job log; the control lemonade row).
- **Polyol review** — probably Lenhart A, Chey WD. A systematic review of the effects of polyols
  on gastrointestinal health and irritable bowel syndrome. *Adv Nutr* 2017;8(4):587–596
  (the only polyol review in the data-job log).
- **Nielsen** — probably Nielsen SS (ed.). *Food Analysis*, 4th ed. Springer, 2010,
  titratable acidity chapter (the table of fruit acids the data-job log retrieved).
- **Unresolved:** **Sports** (Table 2, Gatorade sample), **Yogurt20** (Table 3, plain yoghurt
  during storage), **Kefir2024** (milk kefir made with grains), **FruitRisk** (Table 2,
  kiwifruit), **FODMAP cohort**. These values are used only for pH or titratable acidity
  (Sports, Yogurt20, Kefir2024, FruitRisk) or for the polyol flag (FODMAP cohort).

**Retention and dental factors**

- **Kashket** — Kashket S, Van Houte J, Lopez LR, Stocks S. Lack of correlation between food
  retention on the human dentition and consumer perception of food stickiness. *J Dent Res*
  1991;70(10):1314–1319.
- **Linke and Birkenfeld** — Linke HA, Birkenfeld LH. Clearance and metabolism of starch foods
  in the oral cavity. *Ann Nutr Metab* 1999;43(3):131–139. PMID 10545668.
- The formula's own references are listed in `../ZUBI_SCORE.md` §9.
