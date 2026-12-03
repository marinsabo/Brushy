# Zubi Score v2: proposed scores for owner review

> Status: **proposal**. Nothing here is in the app: `foods.json` keeps its hand-placed scores
> until the owner (and the dental co-author) approve. Generated on 2026-12-03 by
> `zubi_score.py` (method v2, ZUBI_SCORE.md §10) from `foods_nutrients.csv` and
> `new_foods_candidates.csv`; every component is in `proposed_scores.csv`.
>
> Re-run: `python3 docs/content/nutrients/zubi_score.py` (and `--selftest`).

## 1. Summary

| | v2 | v1 (first run) |
|---|---|---|
| Current foods scored | 108 | 108 |
| Score changed vs `foods.json` | **66** (33 up, 33 down) | 71 |
| Changed by ≥ 2 points | **29** | 37 |
| Colour flips (green ↔ red) | **5** | 6 |
| Mean absolute change | 0.93 | 1.13 |
| Foods at 10 | **13** | 33 |
| Foods at 0 | **9** | 14 |
| New candidate foods | **60** (37 green, 23 red) | 60 (37 green) |
| 4/5 boundary flags | 6: bread, chips, popcorn, vitamin drink, seed roll, cheese corn puffs | 6 |
| Capped at 9 (no protective factor) | 14 current, 6 new | — |
| Free sugar over the red line | 38 current, 19 new | 39, 19 |

Colour flips: **kiflica 6 → 3, muesli 5 → 3, popcorn 6 → 4** go red; **chips 4 → 5, fries
4 → 7** go green.

Score distribution (current foods):

| Score | 0 | 1 | 2 | 3 | 4 | 5 | 6 | 7 | 8 | 9 | 10 |
|---|---|---|---|---|---|---|---|---|---|---|---|
| Now (`foods.json`) | 2 | 6 | 7 | 16 | 13 | 1 | 7 | 12 | 18 | 15 | 11 |
| v1 | 14 | 10 | 3 | 3 | 14 | 3 | 0 | 6 | 18 | 4 | 33 |
| **v2** | **9** | **12** | **6** | **4** | **14** | **2** | **1** | **8** | **15** | **24** | **13** |
| New candidates (v2) | 5 | 4 | 1 | 2 | 11 | 3 | 1 | 5 | 8 | 20 | 0 |

**What v2 changed** (evidence in ZUBI_SCORE.md §10): the chewing credit goes only to firm,
fibrous foods; a 10 needs a protective factor (dairy calcium, polyols, fibrous chewing or
plain water); sugar and starch share one substrate ceiling; the meal discount is at most
1 point. Data fixes: lemon is not chewed, hamburger free sugar from a bun-plus-ketchup recipe.

**The ranking now reads by mechanism.**

- **10 (13):** raw carrot, cucumber, pepper, lettuce, mixed salad; cheese, yoghurt, kefir;
  nuts, peanuts; xylitol gum; still and sparkling water.
- **9 (24):** tooth-neutral foods without a protective factor: meat, fish, egg, butter, cooked
  vegetables, potato, milk (raw 9.4), tea.
- **7–8:** fruit (acid at half weight), pasta, rice, pizza, fries.
- **5–6:** bread with a meal.
- **4:** sugar or acid alone: chocolate, fruit yoghurt, chocolate milk, caramel, crackers,
  lemon.
- **3:** dried fruit, cocoa, kiflica, muesli.
- **2:** sugar plus retention: cake, croissant, cereal, chocolate spread, orange juice.
- **1:** biscuits, doughnut, muffin, wafers, jam, honey, juice, smoothie.
- **0:** sugar plus acid plus long contact: soft drinks, lemonade, iced tea, energy drink,
  syrup, hard candy, lollipop, gummies, sour sweets.

### Validation

`--selftest` passes: with the researcher's reference inputs, v1 reproduces the prototype term
by term and the ZUBI_SCORE.md §5 table, and v2 reproduces the §10.6 table. In that table only
white bread (7 → 5) and cake (0 → 1) change.

## 2. Inputs

All 168 foods have every required field. v1 filled 173 blanks; v2 added `fibrous_chewing`
(24 yes: raw firm fruit, raw crisp vegetables, nuts and seeds). It also changed two values:

- **Hamburger** free sugar 5.95 → **4.0 g** (estimate). This is the FNDDS recipe for food
  code 27510575 (52 g bun + 65 g patty) plus 17 g ketchup (the FNDDS amount for a regular
  sandwich), using FPED added sugars: white bread 4.2 g/100 g, ketchup 18.9 g/100 g.
- **Lemon** `requires_chewing` yes → no (it is sucked).

**Apple purée stays red (4)** by choice. It follows the UK free-sugars rule (Swan et al.
2018), which counts sugars in purées, smoothies, nectars and jam as free because the cell
structure is broken. WHO 2015 alone names only juices and concentrates; under that rule apple
purée would be green.

## 3. Foods whose score changes by ≥ 2 or that change colour

The components are the points each term removes (`+Pro` adds them back). "Red line" means
free sugar is above 5 g/100 g (2.5 g/100 mL), so the score is capped at 4. "Cap 9" means the
food has no protective factor.

| Food | Now | v2 | Δ | Colour | Dominant | Components | Reason |
|---|---|---|---|---|---|---|---|
| Kiflica (`kiflica`) | 6 | 3 | -3 | green → red | STARCH + red line | Sug 1.7 · Sta 2.9 · Ret 2.5 · +Pro 0.2 | Free sugar 6.3 g over the red line; starch + retention as a snack (raw 3.2). |
| Musli (`muesli`) | 5 | 3 | -2 | green → red | STARCH | Sug 2.3 · Sta 2.5 · Ret 2.0 · +Pro 0.2 | Dry muesli per 100 g: 51 g starch + retention; meal discount capped at 1. Eaten with milk the portion is diluted (per-100 g limitation). |
| Kokice (`popcorn`) | 6 | 4 | -2 | green → red | STARCH | Sug 0.1 · Sta 3.0 · Ret 2.5 | Raw 4.44, 0.06 below the line (same terms as chips). |
| Čips (`chips`) | 4 | 5 | +1 | red → green | STARCH | Sta 3.0 · Ret 2.5 · +Pro 0.1 | Raw 4.52, 0.02 above the line (STARCH 3 + RETENTION 2.5). |
| Pomfrit (`fries`) | 4 | 7 | +3 | red → green | RETENTION | Sug 0.1 · Sta 1.5 · Ret 1.6 | Meal discount 1 point; starch 32.5 g vs 58.7 g in popcorn. |
| Smoothie (`smoothie`) | 4 | 1 | -3 |  | SUGAR + red line | Sug 5.0 · Sta 0.1 · Aci 3.1 · Con 1.0 | Drink ×2 sugar + acid 3.1 + sipping. |
| Jabuka (`apple`) | 10 | 8 | -2 |  | ACID | Sug 0.9 · Aci 1.7 · +Pro 0.4 | Acid (pH 3.65) at half weight for a chewed solid; chewing credit kept (raw fruit). |
| Kruh (`bread`) | 7 | 5 | -2 |  | RETENTION | Sug 1.2 · Sta 1.8 · Ret 2.0 · +Pro 0.3 | Starch + retention as a meal food, discount capped at 1 point (v1: 2.4). |
| Integralni kruh (`wholegrain_bread`) | 8 | 6 | -2 |  | RETENTION | Sug 1.1 · Sta 1.3 · Ret 1.5 · +Pro 0.3 | As white bread, slightly less starch. |
| Kroasan (`croissant`) | 4 | 2 | -2 |  | SUGAR + red line | Sug 2.7 · Sta 2.3 · Ret 2.5 · Com 0.5 · +Pro 0.1 | Free sugar 10.5 g + starch + retention + combo. |
| Čokoladni kroasan (`choc_croissant`) | 3 | 1 | -2 |  | SUGAR + red line | Sug 4.9 · Sta 1.1 · Ret 2.5 · Com 0.5 | Substrate at the ceiling + retention + combo. |
| Marmelada (`jam`) | 3 | 1 | -2 |  | SUGAR + red line | Sug 6.0 · Ret 1.5 · Aci 1.4 | Substrate ceiling + acid 1.35 + retention. |
| Med (`honey`) | 3 | 1 | -2 |  | SUGAR + red line | Sug 6.0 · Ret 1.5 · Aci 1.4 | Substrate ceiling + acid 1.39 + retention. |
| Keksi (`cookies`) | 3 | 1 | -2 |  | SUGAR + red line | Sug 5.3 · Sta 0.7 · Ret 2.5 · Com 0.5 | Substrate ceiling + retention + combo. |
| Krafna (`donut`) | 3 | 1 | -2 |  | SUGAR + red line | Sug 6.0 · Ret 2.5 · Com 0.5 · Aci 0.3 | Substrate ceiling + retention + combo + a little acid (jam). |
| Mafin (`muffin`) | 3 | 1 | -2 |  | SUGAR + red line | Sug 6.0 · Ret 2.5 · Com 0.5 | Substrate ceiling + retention + combo. |
| Napolitanke (`wafers`) | 3 | 1 | -2 |  | SUGAR + red line | Sug 6.0 · Ret 2.5 · Com 0.5 | Substrate ceiling + retention + combo. |
| Sok (`juice`) | 3 | 1 | -2 |  | SUGAR + red line | Sug 4.8 · Aci 3.3 · Con 1.0 | Drink ×2 sugar + acid 3.3 + sipping. |
| Sirup (`syrup`) | 2 | 0 | -2 |  | SUGAR + red line | Sug 4.6 · Aci 4.5 · Con 1.0 | Drink ×2 sugar + acid at maximum + sipping. |
| Limunada (`lemonade`) | 2 | 0 | -2 |  | SUGAR + red line | Sug 5.8 · Aci 3.9 · Con 1.0 | Drink ×2 sugar + acid 3.9 + sipping. |
| Ledeni čaj (`ice_tea`) | 2 | 0 | -2 |  | SUGAR + red line | Sug 4.8 · Aci 3.9 · Con 1.0 | Drink ×2 sugar + acid 3.9 + sipping. |
| Žitna pločica (`cereal_bar`) | 3 | 1 | -2 |  | SUGAR + red line | Sug 6.0 · Ret 2.5 · Com 0.5 · Aci 0.2 | Substrate ceiling + retention + combo + a little acid. |
| Ananas (`pineapple`) | 6 | 8 | +2 |  | ACID | Sug 0.8 · Aci 1.7 · +Pro 0.5 | Intrinsic sugar at 1/3 weight; acid at half weight (1.7). Rubric had 6. |
| Krumpir (`potato`) | 7 | 9 | +2 |  | STARCH | Sug 0.1 · Sta 0.5 | Starch halved with a meal; no protective factor, so capped at 9. |
| Hrenovka (`hot_dog`) | 7 | 9 | +2 |  | SUGAR | Sug 0.7 · Sta 0.1 · +Pro 0.2 | Sugar 2.7 g costs 0.7; calcium 107 mg (not dairy) counts as protective, but raw 9.5 rounds to 9. |
| Hamburger (`hamburger`) | 6 | 8 | +2 |  | SUGAR | Sug 1.2 · Sta 0.7 · +Pro 0.2 | Free sugar 4.0 g (bun + ketchup recipe) is under the red line; not retentive in the data. |
| Mineralna voda (`sparkling_water`) | 8 | 10 | +2 |  | PROTECT |  | Plain water rule (Parry 2001: carbonation not erosive per se); degassed pH 7.0–8.35. |
| Vitaminski napitak (`vitamin_drink`) | 2 | 4 | +2 |  | ACID | Sug 1.2 · Aci 3.6 · Con 1.0 | 2.5 g/100 mL × 2 = 5.0, on (not over) the red line; acid 3.6 + sipping keep it red. |
| Karamele (`caramel`) | 1 | 4 | +3 |  | SUGAR + red line | Sug 6.0 | Only SUGAR: pH 6.33 (estimate), not retentive (Kashket 1991), not long contact. |
| Kobasica (`sausage`) | 6 | 9 | +3 |  | SUGAR + cap 9 | Sug 0.1 | Nothing to penalise, no protective factor: capped at 9. |


## 4. The 60 new candidate foods

Sorted by raw score. "4/5 boundary" means ±20 % on sugars, starch or calcium, or ±0.3 pH,
flips the colour.


| Food | Score | Raw | Dominant | Components | Free / total sugar | Flags |
|---|---|---|---|---|---|---|
| Varivo od mahuna s piletinom (`green_bean_stew`) | **9** | 9.93 | SUGAR | Sug 0.1 · +Pro 0.1 | 0 / 1.21 | cap 9 |
| Varivo od leće (`lentil_stew`) | **9** | 9.75 | STARCH | Sug 0.1 · Sta 0.1 | 0 / 1.72 | cap 9 |
| Juneći gulaš (`beef_stew`) | **9** | 9.63 | ACID | Sug 0.1 · Sta 0.1 · Aci 0.2 | 0 / 0.622 | cap 9 |
| Varivo od graha sa slaninom (`bean_stew_bacon`) | **9** | 9.59 | SUGAR | Sug 0.4 · Sta 0.1 · +Pro 0.1 | 1.47 / 1.47 | cap 9 |
| Mesna štruca (`meatloaf`) | **9** | 9.57 | SUGAR | Sug 0.2 · Sta 0.1 · Ret 0.2 · +Pro 0.1 | 0.42 / 1.8 | cap 9 |
| Okruglice u umaku od rajčice (`meatballs_tomato`) | **9** | 9.52 | ACID | Sug 0.1 · Sta 0.1 · Ret 0.1 · Aci 0.2 · +Pro 0.1 | 0.21 / 1.335 | cap 9 |
| Cherry rajčice (`cherry_tomatoes`) | **9** | 9.48 | ACID | Sug 0.2 · Aci 0.8 · +Pro 0.5 | 0 / 2.63 |  |
| Punjena paprika (`stuffed_peppers`) | **9** | 9.41 | RETENTION | Sug 0.3 · Sta 0.2 · Ret 0.3 · +Pro 0.2 | 0.42 / 2.22 |  |
| Palenta s mlijekom (`polenta_milk`) | **9** | 9.34 | RETENTION | Sug 0.1 · Sta 0.3 · Ret 0.3 · +Pro 0.1 | 0 / 1.578 |  |
| Musaka od krumpira i mesa (`potato_moussaka`) | **9** | 9.34 | RETENTION | Sug 0.1 · Sta 0.3 · Ret 0.3 | 0 / 0.658 |  |
| Piletina s mlincima (`chicken_mlinci`) | **9** | 9.28 | RETENTION | Sta 0.3 · Ret 0.4 | 0 / 0.252 |  |
| Tekući obični jogurt (`drink_yogurt`) | **9** | 9.23 | SUGAR | Sug 0.7 · Aci 0.3 · +Pro 0.2 | 0 / 4.194 |  |
| Pohani pileći odrezak (`chicken_schnitzel`) | **9** | 9.15 | RETENTION | Sta 0.4 · Ret 0.4 | 0.08 / 0.08 |  |
| Štrukli sa sirom (`cheese_strukli`) | **9** | 9.14 | RETENTION | Sug 0.1 · Sta 0.4 · Ret 0.5 · +Pro 0.1 | 0 / 1.484 |  |
| Njoki od krumpira (`boiled_gnocchi`) | **9** | 9.01 | RETENTION | Sug 0.1 · Sta 0.5 · Ret 0.5 · +Pro 0.1 | 0 / 0.99 |  |
| Pire krumpir (`mashed_potatoes`) | **9** | 8.90 | RETENTION | Sug 0.2 · Sta 0.5 · Ret 0.5 · +Pro 0.1 | 0 / 2.13 |  |
| Sarma (`sarma`) | **9** | 8.76 | SUGAR | Sug 0.5 · Sta 0.1 · Ret 0.2 · Aci 0.5 · +Pro 0.1 | 1.26 / 3.45 |  |
| Lisnato sa sirom (`cheese_puff_pastry`) | **9** | 8.70 | RETENTION | Sta 0.8 · Ret 0.8 · +Pro 0.3 | 0 / 0.2 |  |
| Špageti s umakom bolonjez (`spaghetti_bolognese`) | **9** | 8.69 | RETENTION | Sug 0.1 · Sta 0.5 · Ret 0.6 · Aci 0.1 | 0 / 0.89 |  |
| Pileći medaljoni (`chicken_nuggets`) | **9** | 8.53 | RETENTION | Sta 0.7 · Ret 0.8 · +Pro 0.1 | 0 / 0.49 |  |
| Voćna salata (`fruit_salad`) | **8** | 8.39 | ACID | Sug 0.8 · Sta 0.1 · Aci 1.1 · +Pro 0.5 | 0 / 10.2 |  |
| Pileći rižoto (`chicken_risotto`) | **8** | 8.37 | RETENTION | Sug 0.1 · Sta 0.8 · Ret 0.8 | 0 / 0.625 |  |
| Rizi-bizi (`rizi_bizi`) | **8** | 8.24 | RETENTION | Sug 0.1 · Sta 0.8 · Ret 0.9 | 0 / 1.11 |  |
| Pita sa špinatom i sirom (`spinach_cheese_pie`) | **8** | 8.19 | RETENTION | Sug 0.1 · Sta 0.9 · Ret 1.0 · +Pro 0.2 | 0.26 / 1.326 |  |
| Kiseli kupus (`sauerkraut_side`) | **8** | 8.08 | ACID | Sug 0.1 · Aci 1.8 · +Pro 0.1 | 0 / 1.73 |  |
| Kiseli krastavci (`sour_pickles`) | **8** | 8.07 | ACID | Sug 0.1 · Aci 1.8 | 0 / 1.06 |  |
| Riblji štapići (`fish_fingers`) | **8** | 8.04 | RETENTION | Sug 0.4 · Sta 0.8 · Ret 0.8 | 1.53 / 1.65 |  |
| Pecivo s namazom od tune (`tuna_roll`) | **8** | 7.75 | RETENTION | Sug 0.8 · Sta 0.7 · Ret 0.9 · +Pro 0.1 | 2.94 / 3.12 |  |
| Mliječni griz s kakaom (`semolina_cocoa`) | **4** | 7.39 | SUGAR | Sug 2.1 · Sta 0.2 · Ret 0.6 · +Pro 0.3 | 7 / 11.2 | red line |
| Burek sa sirom (`burek_cheese`) | **7** | 7.15 | RETENTION | Sug 0.5 · Sta 1.2 · Ret 1.4 · +Pro 0.2 | 2.10 / 2.10 |  |
| Kruh s namazom od slanutka (`hummus_bread`) | **7** | 7.15 | RETENTION | Sug 0.8 · Sta 1.1 · Ret 1.3 · +Pro 0.3 | 3.15 / 3.322 |  |
| Riža na mlijeku (`rice_milk_pudding`) | **4** | 6.84 | SUGAR | Sug 1.9 · Sta 0.5 · Ret 0.8 · +Pro 0.1 | 7 / 9.433 | red line |
| Pita s krumpirom (`potato_pie`) | **7** | 6.77 | RETENTION | Sug 0.1 · Sta 1.5 · Ret 1.6 | 0.26 / 0.854 |  |
| Sendvič sa šunkom i sirom (`ham_cheese_sandwich`) | **7** | 6.67 | RETENTION | Sug 0.8 · Sta 1.4 · Ret 1.6 · +Pro 0.4 | 2.77 / 3.652 |  |
| Voćni čaj s medom (`fruit_tea_honey`) | **4** | 6.64 | SUGAR | Sug 1.6 · Aci 0.7 · Con 1.0 | 3.285 / 3.285 | red line |
| Kruh sa sirnim namazom (`spread_bread`) | **7** | 6.58 | RETENTION | Sug 1.0 · Sta 1.2 · Ret 1.5 · +Pro 0.3 | 3.15 / 5.193 |  |
| Voćni kompot (`fruit_compote`) | **4** | 5.90 | SUGAR | Sug 2.6 · Aci 1.5 | 8 / 14.9 | red line |
| Kefir s jagodom (`flavored_kefir`) | **4** | 5.72 | SUGAR | Sug 3.3 · Sta 0.1 · Con 1.0 · +Pro 0.1 | 5.34 / 9.21 | red line |
| Pohani kruh (`fried_bread`) | **4** | 5.70 | SUGAR | Sug 2.3 · Sta 0.9 · Ret 1.3 · +Pro 0.2 | 8.82 / 10.1 | red line |
| Sendvič s pilećom paštetom (`pate_sandwich`) | **6** | 5.65 | RETENTION | Sug 0.9 · Sta 1.7 · Ret 2.0 · +Pro 0.2 | 3.15 / 4.253 |  |
| Kašica od jabuke (`apple_puree`) | **4** | 5.56 | SUGAR | Sug 2.4 · Sta 0.1 · Aci 1.9 | 9.66 / 9.66 | red line |
| Pecivo sa sjemenkama (`seed_roll`) | **5** | 4.90 | RETENTION | Sug 0.5 · Sta 2.5 · Ret 2.5 · +Pro 0.4 | 1.953 / 1.699 | 4/5 boundary |
| Slanac (`salty_roll`) | **5** | 4.69 | STARCH | Sug 0.1 · Sta 2.9 · Ret 2.5 · +Pro 0.2 | 0 / 1.11 |  |
| Kola bez šećera (`diet_cola`) | **5** | 4.51 | ACID | Aci 4.5 · Con 1.0 | 0 / 0 |  |
| Rižini krekeri (`rice_cakes`) | **4** | 4.45 | STARCH | Sug 0.1 · Sta 3.0 · Ret 2.5 | 0 / 0.88 |  |
| Kukuruzni flips sa sirom (`cheese_corn_puffs`) | **4** | 4.33 | STARCH | Sug 0.3 · Sta 3.0 · Ret 2.5 · +Pro 0.1 | 0 / 3.57 | 4/5 boundary |
| Kifla od bijelog brašna (`plain_kifla`) | **4** | 3.87 | STARCH | Sug 0.7 · Sta 3.0 · Ret 2.5 · +Pro 0.1 | 2.1 / 4.62 |  |
| Kruh s maslacem i marmeladom (`jam_bread`) | **4** | 3.55 | SUGAR | Sug 3.0 · Sta 1.2 · Ret 1.8 · Com 0.5 · Aci 0.1 · +Pro 0.1 | 11.62 / 12.655 | red line |
| Kukuruzno pecivo (`corn_roll`) | **3** | 3.45 | STARCH | Sug 1.3 · Sta 3.0 · Ret 2.5 · +Pro 0.2 | 4.725 / 5.62 |  |
| Gazirani napitak od naranče (`orange_soda`) | **3** | 2.60 | ACID | Sug 1.9 · Aci 4.5 · Con 1.0 | 3.8 / 3.8 | red line |
| Kruh s čokoladnim namazom (`chocolate_spread_bread`) | **2** | 2.49 | SUGAR | Sug 3.9 · Sta 1.3 · Ret 1.9 · Com 0.5 · +Pro 0.1 | 14.7 / 17.765 | red line |
| Medenjak (`spice_cookie`) | **1** | 1.03 | SUGAR | Sug 4.8 · Sta 1.2 · Ret 2.5 · Com 0.5 | 18.9 / 19.9 | red line |
| Keks s vanilijom (`vanilla_biscuit`) | **1** | 1.00 | SUGAR | Sug 6.0 · Ret 2.5 · Com 0.5 | 33.6 / 35.1 | red line |
| Čokoladom preliveni pereci (`choc_pretzels`) | **1** | 1.00 | SUGAR | Sug 6.0 · Ret 2.5 · Com 0.5 | 33.6 / 38.8 | red line |
| Savijača od jabuka (`apple_strudel`) | **1** | 0.65 | SUGAR | Sug 4.6 · Sta 1.1 · Ret 2.5 · Com 0.5 · Aci 0.7 | 16.8 / 21.1 | red line |
| Sok od mandarine (`tangerine_juice`) | **0** | 0.35 | SUGAR | Sug 5.0 · Aci 3.7 · Con 1.0 | 9.9 / 9.9 | red line |
| Nektar od marelice (`nectar_apricot`) | **0** | -0.10 | SUGAR | Sug 6.0 · Aci 3.1 · Con 1.0 | 12.8 / 12.8 | red line |
| Nektar od breskve (`nectar_peach`) | **0** | -0.65 | SUGAR | Sug 6.0 · Aci 3.6 · Con 1.0 | 12.1 / 12.1 | red line |
| Gazirani napitak od limuna i limete (`lemon_lime_soda`) | **0** | -0.69 | SUGAR | Sug 5.2 · Aci 4.5 · Con 1.0 | 10.38 / 10.38 | red line |
| Sok od grožđa (`grape_juice`) | **0** | -1.50 | SUGAR | Sug 6.0 · Aci 4.5 · Con 1.0 | 14.2 / 14.2 | red line |

## 5. Sanity concerns that remain

1. **Starchy snacks are decided by rounding.** Chips (raw 4.52 → 5) and popcorn (4.44 → 4)
   get identical terms (STARCH 3 + RETENTION 2.5) and differ by 0.08 points of sugar and
   calcium. Rice cakes and cheese corn puffs (4) are in the same place. Their colour is a coin
   flip, not evidence.
2. **Bread is on the line (5, flagged).** White bread drops from 7 to 5 because the meal
   discount is capped. It is still green ("fine with a meal"), but ±20 % starch moves it.
3. **Muesli turns red (5 → 3)** because it is scored as dry muesli per 100 g (51 g starch).
   Eaten with milk, the portion is diluted. This is the per-100 g limitation (ZUBI_SCORE.md
   §8), not a dental finding.
4. **Fries 7 vs popcorn 4.** The gap is now explained by measured inputs: starch 32.5 vs
   58.7 g and the meal context (1 point). It will still look odd to parents.
5. **Apple 10 → 8** and acidic fruit at 7–8. Fruit acid at half weight, as in v1.
6. **Caramel 1 → 4.** Kashket 1991 found caramels poorly retained, and chewy caramel is not
   `long_contact`, so only the sugar term applies. A dentist may expect it lower.
7. **Sparkling water 8 → 10** under the plain-water rule. The CSV pH (7.0–8.35) was measured
   after degassing (Mužinić 2012). Parry 2001 found carbonation not erosive per se, which
   supports treating it as water.
8. **Non-dairy calcium counts as protective.** The calcium threshold (100 mg) does not check
   the source. Hot dog (107 mg) and hamburger (116 mg) pass it, but both round to 9 or below,
   so no score changes today.
9. **Mixed meal dishes cluster at 9** among the candidates (20 of 60): stews, nuggets,
   schnitzel, spaghetti bolognese. They have little sugar or acid, and the meal discount
   covers their starch. That is correct dentally, but parents may read it as nutritional
   approval.
10. **Weak pH data where it matters.** Gummies (3.5, one jelly sweet), fruit tea (3.1–7.1),
    syrup and ice lolly (soft-drink range) and the gums (mint proxy) are estimates.

## 6. Owner decisions

1. **Approve v2** (ZUBI_SCORE.md §10) and the v1 weights, ideally with the dental co-author's
   sign-off, before any score goes into `foods.json`.
2. **The five colour flips:** kiflica (red, red line), muesli (red, dry per-100 g), popcorn
   (red, by 0.06), chips (green, by 0.02), fries (green, meal context). For the chips/popcorn
   pair, either accept the rounding or set a rule for ties at the boundary (e.g. round
   retentive starchy snacks down).
3. **Apple at 8 or 10.** Keep 8 (reproducible); an override would break the method.
4. **Purées.** Keep the UK free-sugars rule (apple purée, nectars, smoothie and jam are red),
   or use WHO 2015 only. Recommended: keep the UK rule.
5. **Sparkling water at 10** (plain-water rule) or 9.
6. **Caramel and gum flavour.** Should chewy caramel be `long_contact = yes` despite
   Kashket 1991? Should the sugared-gum reference be mint (no acid, as now) or fruit (acidic)?
7. **`form`, `long_contact` and `fibrous_chewing` assignments** (README §2): for example, are
   tomatoes and blueberries "firm and fibrous"? Is chocolate milk sipped?
8. **Which candidate foods to add**, given §4.
9. **Missing citations.** Five source keys from the earlier data job are still unresolved
   (Sports, Yogurt20, Kefir2024, FruitRisk, FODMAP cohort) and two are only probable (Polyol
   review, Nielsen); see README §5. Only Sports (sports drink pH) and FruitRisk (kiwi pH) move a score, through ACID. The others are shielded by calcium or do not enter the formula. Accept
   them as recorded, or re-source those values.
