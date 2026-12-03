# Zubi Score v1 — proposed scores for owner review

> Status: **proposal**. Nothing here is in the app: `foods.json` keeps its hand-placed scores
> until the owner (and the dental co-author) approve. Generated on 2026-12-03 by
> `zubi_score.py` from `foods_nutrients.csv` and `new_foods_candidates.csv`; the full output,
> with every component, is `proposed_scores.csv`.
>
> Re-run: `python3 docs/content/nutrients/zubi_score.py` (and `--selftest`).

## 1. Summary

| | Value |
|---|---|
| Current foods scored | 108 of 108 |
| Score changed | **71** (41 up, 30 down, 37 unchanged) |
| Changed by ≥ 2 points | **37** |
| Colour flips (green ↔ red) | **6**: kiflica, hamburger, popcorn → red; chips, fries, lemon → green |
| Mean absolute change | 1.13 points (0.53 on the 15 reference foods in ZUBI_SCORE.md §5) |
| New candidate foods scored | **60** (37 green, 23 red) |
| 4/5 boundary flags | 6: hamburger, chips, popcorn, vitamin drink, seed roll, cheese corn puffs |
| Free sugar over the red line | 39 current, 19 new |

Score distribution (current foods):

| Score | 0 | 1 | 2 | 3 | 4 | 5 | 6 | 7 | 8 | 9 | 10 |
|---|---|---|---|---|---|---|---|---|---|---|---|
| Now (`foods.json`) | 2 | 6 | 7 | 16 | 13 | 1 | 7 | 12 | 18 | 15 | 11 |
| Proposed | **14** | 10 | 3 | 3 | 14 | 3 | 0 | 6 | 18 | 4 | **33** |
| New candidates | 8 | 1 | 0 | 2 | 12 | 3 | 1 | 4 | 5 | 18 | 6 |

The formula keeps the red/green split for 102 of 108 foods but **pushes both ends of the
scale outward**: 24 foods land on 0–1 (now 8) and 33 on 10 (now 11). The middle (2–3, 5–7)
almost empties. See §4.

### Validation

- `--selftest` scores the researcher's reference inputs (`zubi_validation_sketch.py`) with the
  production code: **23 of 23 match** the ZUBI_SCORE.md §5 table and the prototype, component
  by component.
- With the sourced CSV values instead of the sketch's rounded values, 13 of the 15 reference
  foods give the same score. Raisins 4 → **3** (CSV sugars 65.2 g, sketch 59 g) and chips
  4 → **5** (raw 4.52; CSV free sugar 0 vs 0.3 g). Of the spot checks, cake 0 → 1 (CSV starch
  12 g vs 20 g, so no COMBO), sparkling water 8 → 10 (CSV pH 7.0–8.35 vs 5.0) and lemon
  4 → 5 (chewing credit, see §4) differ.

## 2. Inputs filled for this run

`zubi_score.py` stops on any blank required field. 173 blanks were filled (81 current, 92
candidates) and every fill carries a `_source` and a `_status` of `reference`, `derived` or
`estimate`; no existing value was changed. Two columns were added: `form` (28 drinks) and
`long_contact` (30 foods). Details and the rules used are in `README.md`. The fills that
matter most for colour:

- **Hamburger** free sugar 5.95 g is a conservative upper bound (= total; the FDC sugar profile
  is glucose/fructose/maltose from bun and ketchup). Any value ≤ 5.0 g makes it green (8).
- **Apple purée, nectars, smoothie, jam**: free = total under the UK definition, which counts
  sugars in purées, smoothies and jam as free (Swan et al. 2018). WHO 2015 itself names only
  juices and concentrates.
- **Chocolate** free sugar 43.5 g: lactose estimated from the calcium of the milk solids.
- **pH**: 93 values were filled, most as estimates from FDA/CFSAN table proxies or from the
  span of a mixed dish's components. Only pH < 5.5 changes a score, so for neutral foods
  (meat, bread, rice dishes) the estimate does not move the score.

## 3. Foods whose score changes by ≥ 2 or that change colour

Components are the points the term removes (`+Pro` adds). "Red line" means free sugar is above 5 g/100 g (2.5 g/100 mL),
so the score is capped at 4.

| Food | Now | Proposed | Δ | Colour | Dominant | Components | Reason |
|---|---|---|---|---|---|---|---|
| Kiflica (`kiflica`) | 6 | 3 | -3 | green → red | STARCH + red line | Sug 1.7 · Sta 2.9 · Ret 2.5 · +Pro 0.2 | Free sugar 6.3 g (FPED 1.5 tsp) is over the red line; starch 48.8 g and retention as a snack would make it red anyway (raw 3.2). |
| Hamburger (`hamburger`) | 6 | 4 | -2 | green → red | SUGAR + red line | Sug 1.5 · Sta 0.7 · +Pro 0.6 | Red line only: free sugar is the upper-bound estimate 5.95 g (= total). Without the cap it scores 8 (raw 8.4). |
| Kokice (`popcorn`) | 6 | 4 | -2 | green → red | STARCH | Sug 0.1 · Sta 3.0 · Ret 2.5 | 58.7 g starch, sticky, eaten as a snack: STARCH and RETENTION both at their ceiling (raw 4.44). |
| Limun (`lemon`) | 4 | 5 | +1 | red → green | ACID | Sug 0.2 · Aci 4.5 · Con 1.0 · +Pro 0.5 | Data issue: `requires_chewing = yes` gives a 0.5 chewing credit (raw 4.35 → 4.84). With `no` it stays 4. |
| Čips (`chips`) | 4 | 5 | +1 | red → green | STARCH | Sta 3.0 · Ret 2.5 · +Pro 0.1 | Raw 4.52, 0.02 above the line. Same inputs as the §5 table except free sugar 0 vs 0.3 g. |
| Pomfrit (`fries`) | 4 | 8 | +4 | red → green | RETENTION | Sug 0.1 · Sta 1.0 · Ret 1.1 | `eating_context = meal` halves STARCH and RETENTION; the rubric placed fries at 4. |
| Keksi (`cookies`) | 3 | 0 | -3 |  | SUGAR + red line | Sug 5.3 · Sta 2.8 · Ret 2.5 · Com 0.5 | All four sugar/starch terms at or near ceiling (floor of the scale). |
| Krafna (`donut`) | 3 | 0 | -3 |  | SUGAR + red line | Sug 6.0 · Sta 1.7 · Ret 2.5 · Com 0.5 · Aci 0.3 | Sugar at ceiling + starch + retention + combo; jam adds a little acid. |
| Mafin (`muffin`) | 3 | 0 | -3 |  | SUGAR + red line | Sug 6.0 · Sta 1.2 · Ret 2.5 · Com 0.5 | Sugar at ceiling + starch + retention + combo. |
| Napolitanke (`wafers`) | 3 | 0 | -3 |  | SUGAR + red line | Sug 6.0 · Sta 1.6 · Ret 2.5 · Com 0.5 | Sucrose 40.6 g: sugar at ceiling + retention + combo. |
| Smoothie (`smoothie`) | 4 | 1 | -3 |  | SUGAR + red line | Sug 5.0 · Sta 0.1 · Aci 3.1 · Con 1.0 | Free sugar ×2 (drink) + acid 3.1 + sipping. |
| Žitna pločica (`cereal_bar`) | 3 | 0 | -3 |  | SUGAR + red line | Sug 6.0 · Sta 1.7 · Ret 2.5 · Com 0.5 · Aci 0.2 | Sugar at ceiling + starch + retention + combo. |
| Jabuka (`apple`) | 10 | 8 | -2 |  | ACID | Sug 0.9 · Aci 1.7 · +Pro 0.4 | Acid (pH 3.65) at half weight for a chewed solid. Design image shows 10. |
| Kroasan (`croissant`) | 4 | 2 | -2 |  | SUGAR + red line | Sug 2.7 · Sta 2.3 · Ret 2.5 · Com 0.5 · +Pro 0.1 | Free sugar 10.5 g + starch + retention + combo. |
| Čokoladni kroasan (`choc_croissant`) | 3 | 1 | -2 |  | SUGAR + red line | Sug 4.9 · Sta 1.6 · Ret 2.5 · Com 0.5 | Free sugar 19.3 g + starch + retention + combo. |
| Žitarice za doručak (`cereal`) | 3 | 1 | -2 |  | SUGAR + red line | Sug 6.0 · Sta 1.2 · Ret 1.2 · Com 0.5 · Aci 0.2 | Free sugar 33.6 g; meal factor halves only starch/retention. |
| Marmelada (`jam`) | 3 | 1 | -2 |  | SUGAR + red line | Sug 6.0 · Ret 1.2 · Aci 1.4 | Sugar at ceiling + acid 1.35 + retention. |
| Med (`honey`) | 3 | 1 | -2 |  | SUGAR + red line | Sug 6.0 · Ret 1.2 · Aci 1.4 | Sugar at ceiling + acid 1.39 + retention. |
| Kolač (`cake`) | 3 | 1 | -2 |  | SUGAR + red line | Sug 6.0 · Sta 0.7 · Ret 2.5 | Sugar at ceiling + retention. |
| Sok (`juice`) | 3 | 1 | -2 |  | SUGAR + red line | Sug 4.8 · Aci 3.3 · Con 1.0 | Drink ×2 sugar + acid 3.3 + sipping. |
| Sirup (`syrup`) | 2 | 0 | -2 |  | SUGAR + red line | Sug 4.6 · Aci 4.5 · Con 1.0 | Drink ×2 sugar + acid at maximum (proxy pH 2.0–4.0) + sipping. |
| Limunada (`lemonade`) | 2 | 0 | -2 |  | SUGAR + red line | Sug 5.8 · Aci 3.9 · Con 1.0 | Drink ×2 sugar + acid 3.9 + sipping. |
| Ledeni čaj (`ice_tea`) | 2 | 0 | -2 |  | SUGAR + red line | Sug 4.8 · Aci 3.9 · Con 1.0 | Drink ×2 sugar + acid 3.9 + sipping. |
| Lubenica (`watermelon`) | 8 | 10 | +2 |  | SUGAR | Sug 0.5 · Aci 0.1 · +Pro 0.5 | Intrinsic sugar at 1/3 weight, pH ≈ 5.4 (almost no acid) + chewing credit. |
| Ananas (`pineapple`) | 6 | 8 | +2 |  | ACID | Sug 0.8 · Aci 1.7 · +Pro 0.5 | Intrinsic sugar at 1/3 weight; acid at half weight (1.7). |
| Kukuruz (`corn`) | 8 | 10 | +2 |  | PROTECT | Sug 0.4 · Sta 0.2 · +Pro 0.5 | Meal factor halves starch; chewing credit. |
| Maslac (`butter`) | 8 | 10 | +2 |  | PROTECT | +Pro 0.1 | Nothing to penalise; tiny calcium credit. |
| Šunka (`ham`) | 8 | 10 | +2 |  | PROTECT | Sug 0.2 · +Pro 0.5 | Nothing to penalise; chewing credit. |
| Pašteta (`pate`) | 8 | 10 | +2 |  | PROTECT |  | Nothing to penalise. |
| Ćevapi (`cevapi`) | 8 | 10 | +2 |  | PROTECT | +Pro 0.6 | Nothing to penalise; chewing credit. |
| Pizza (`pizza`) | 6 | 8 | +2 |  | RETENTION | Sug 0.7 · Sta 0.8 · Ret 0.9 · +Pro 0.4 | Meal factor halves starch and retention. |
| Mineralna voda (`sparkling_water`) | 8 | 10 | +2 |  | PROTECT |  | CSV pH 7.00–8.35 (Croatian mineral waters, Muz) gives no acid; the §5 spot check assumed pH 5.0. |
| Vitaminski napitak (`vitamin_drink`) | 2 | 4 | +2 |  | ACID | Sug 1.2 · Aci 3.6 · Con 1.0 | Free sugar 2.5 g/100 mL × 2 = 5.0, exactly on (not over) the red line; acid 3.6 + sipping. |
| Dinja (`melon`) | 8 | 10 | +2 |  | SUGAR | Sug 0.7 · +Pro 0.5 | Intrinsic sugar at 1/3 weight, pH 6.4, chewing credit. |
| Juha (`soup`) | 8 | 10 | +2 |  | PROTECT | Sug 0.1 · Sta 0.1 · +Pro 0.5 | Low sugar and starch, meal, pH 5.8. |
| Krumpir (`potato`) | 7 | 10 | +3 |  | PROTECT | Sug 0.1 · Sta 0.5 · +Pro 0.5 | Meal factor halves starch (16.7 g); chewing credit; pH 5.65. |
| Hrenovka (`hot_dog`) | 7 | 10 | +3 |  | PROTECT | Sug 0.7 · Sta 0.1 · +Pro 0.7 | Sugar 2.7 g (free) costs 0.7; chewing credit offsets it. |
| Karamele (`caramel`) | 1 | 4 | +3 |  | SUGAR + red line | Sug 6.0 | Only SUGAR (6.0): pH 6.33 (estimate), not retentive per Kashket 1991, no long contact. |
| Kobasica (`sausage`) | 6 | 10 | +4 |  | PROTECT | Sug 0.1 · +Pro 0.5 | Nothing to penalise; chewing credit. |

## 4. The 60 new candidate foods

Sorted by raw score. "4/5 boundary" means ±20 % on sugars, starch or calcium, or ±0.3 pH,
flips the colour.

| Food | Score | Raw | Dominant | Components | Free / total sugar | Flags |
|---|---|---|---|---|---|---|
| Varivo od mahuna s piletinom (`green_bean_stew`) | **10** | 10.42 | PROTECT | Sug 0.1 · +Pro 0.6 | 0 / 1.21 |  |
| Varivo od leće (`lentil_stew`) | **10** | 10.24 | PROTECT | Sug 0.1 · Sta 0.1 · +Pro 0.5 | 0 / 1.72 |  |
| Juneći gulaš (`beef_stew`) | **10** | 10.12 | PROTECT | Sug 0.1 · Sta 0.1 · Aci 0.2 · +Pro 0.5 | 0 / 0.622 |  |
| Varivo od graha sa slaninom (`bean_stew_bacon`) | **10** | 10.05 | PROTECT | Sug 0.4 · Sta 0.1 · +Pro 0.5 | 1.47 / 1.47 |  |
| Mesna štruca (`meatloaf`) | **10** | 9.57 | SUGAR | Sug 0.2 · Sta 0.1 · Ret 0.2 · +Pro 0.1 | 0.42 / 1.8 |  |
| Okruglice u umaku od rajčice (`meatballs_tomato`) | **10** | 9.52 | ACID | Sug 0.1 · Sta 0.1 · Ret 0.1 · Aci 0.2 · +Pro 0.1 | 0.21 / 1.335 |  |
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
| Pileći medaljoni (`chicken_nuggets`) | **9** | 8.79 | RETENTION | Sta 0.6 · Ret 0.7 · +Pro 0.1 | 0 / 0.49 |  |
| Sarma (`sarma`) | **9** | 8.76 | SUGAR | Sug 0.5 · Sta 0.1 · Ret 0.2 · Aci 0.5 · +Pro 0.1 | 1.26 / 3.45 |  |
| Špageti s umakom bolonjez (`spaghetti_bolognese`) | **9** | 8.75 | RETENTION | Sug 0.1 · Sta 0.5 · Ret 0.6 · Aci 0.1 | 0 / 0.89 |  |
| Lisnato sa sirom (`cheese_puff_pastry`) | **9** | 8.70 | RETENTION | Sta 0.8 · Ret 0.8 · +Pro 0.3 | 0 / 0.2 |  |
| Pileći rižoto (`chicken_risotto`) | **9** | 8.68 | RETENTION | Sug 0.1 · Sta 0.6 · Ret 0.7 | 0 / 0.625 |  |
| Rizi-bizi (`rizi_bizi`) | **9** | 8.59 | RETENTION | Sug 0.1 · Sta 0.6 · Ret 0.7 | 0 / 1.11 |  |
| Kiseli kupus (`sauerkraut_side`) | **9** | 8.57 | ACID | Sug 0.1 · Aci 1.8 · +Pro 0.6 | 0 / 1.73 |  |
| Kiseli krastavci (`sour_pickles`) | **9** | 8.56 | ACID | Sug 0.1 · Aci 1.8 · +Pro 0.5 | 0 / 1.06 |  |
| Voćna salata (`fruit_salad`) | **8** | 8.39 | ACID | Sug 0.8 · Sta 0.1 · Aci 1.1 · +Pro 0.5 | 0 / 10.2 |  |
| Riblji štapići (`fish_fingers`) | **8** | 8.34 | RETENTION | Sug 0.4 · Sta 0.6 · Ret 0.7 | 1.53 / 1.65 |  |
| Pita sa špinatom i sirom (`spinach_cheese_pie`) | **8** | 8.19 | RETENTION | Sug 0.1 · Sta 0.9 · Ret 1.0 · +Pro 0.2 | 0.26 / 1.326 |  |
| Kruh s namazom od slanutka (`hummus_bread`) | **8** | 7.82 | RETENTION | Sug 0.8 · Sta 0.8 · Ret 0.9 · +Pro 0.3 | 3.15 / 3.322 |  |
| Pecivo s namazom od tune (`tuna_roll`) | **8** | 7.75 | RETENTION | Sug 0.8 · Sta 0.7 · Ret 0.9 · +Pro 0.1 | 2.94 / 3.12 |  |
| Kruh sa sirnim namazom (`spread_bread`) | **7** | 7.45 | RETENTION | Sug 1.0 · Sta 0.8 · Ret 1.0 · +Pro 0.3 | 3.15 / 5.193 |  |
| Mliječni griz s kakaom (`semolina_cocoa`) | **4** | 7.39 | SUGAR | Sug 2.1 · Sta 0.2 · Ret 0.6 · +Pro 0.3 | 7 / 11.2 | red line |
| Burek sa sirom (`burek_cheese`) | **7** | 7.15 | RETENTION | Sug 0.5 · Sta 1.2 · Ret 1.4 · +Pro 0.2 | 2.10 / 2.10 |  |
| Riža na mlijeku (`rice_milk_pudding`) | **4** | 6.99 | SUGAR | Sug 1.9 · Sta 0.4 · Ret 0.7 · +Pro 0.1 | 7 / 9.433 | red line |
| Pita s krumpirom (`potato_pie`) | **7** | 6.77 | RETENTION | Sug 0.1 · Sta 1.5 · Ret 1.6 | 0.26 / 0.854 |  |
| Sendvič sa šunkom i sirom (`ham_cheese_sandwich`) | **7** | 6.67 | RETENTION | Sug 0.8 · Sta 1.4 · Ret 1.6 · +Pro 0.4 | 2.77 / 3.652 |  |
| Voćni čaj s medom (`fruit_tea_honey`) | **4** | 6.64 | SUGAR | Sug 1.6 · Aci 0.7 · Con 1.0 | 3.285 / 3.285 | red line |
| Pohani kruh (`fried_bread`) | **4** | 6.30 | SUGAR | Sug 2.3 · Sta 0.6 · Ret 1.0 · +Pro 0.2 | 8.82 / 10.1 | red line |
| Voćni kompot (`fruit_compote`) | **4** | 6.17 | SUGAR | Sug 2.6 · Aci 1.5 · +Pro 0.3 | 8 / 14.9 | red line |
| Kefir s jagodom (`flavored_kefir`) | **4** | 5.72 | SUGAR | Sug 3.3 · Sta 0.1 · Con 1.0 · +Pro 0.1 | 5.34 / 9.21 | red line |
| Sendvič s pilećom paštetom (`pate_sandwich`) | **6** | 5.65 | RETENTION | Sug 0.9 · Sta 1.7 · Ret 2.0 · +Pro 0.2 | 3.15 / 4.253 |  |
| Kašica od jabuke (`apple_puree`) | **4** | 5.56 | SUGAR | Sug 2.4 · Sta 0.1 · Aci 1.9 | 9.66 / 9.66 | red line |
| Pecivo sa sjemenkama (`seed_roll`) | **5** | 4.90 | RETENTION | Sug 0.5 · Sta 2.5 · Ret 2.5 · +Pro 0.4 | 1.953 / 1.699 | 4/5 boundary |
| Slanac (`salty_roll`) | **5** | 4.69 | STARCH | Sug 0.1 · Sta 2.9 · Ret 2.5 · +Pro 0.2 | 0 / 1.11 |  |
| Kruh s maslacem i marmeladom (`jam_bread`) | **4** | 4.54 | SUGAR | Sug 3.0 · Sta 0.8 · Ret 1.2 · Com 0.5 · Aci 0.1 · +Pro 0.1 | 11.62 / 12.655 | red line |
| Kola bez šećera (`diet_cola`) | **5** | 4.51 | ACID | Aci 4.5 · Con 1.0 | 0 / 0 |  |
| Rižini krekeri (`rice_cakes`) | **4** | 4.45 | STARCH | Sug 0.1 · Sta 3.0 · Ret 2.5 | 0 / 0.88 |  |
| Kukuruzni flips sa sirom (`cheese_corn_puffs`) | **4** | 4.33 | STARCH | Sug 0.3 · Sta 3.0 · Ret 2.5 · +Pro 0.1 | 0 / 3.57 | 4/5 boundary |
| Kifla od bijelog brašna (`plain_kifla`) | **4** | 3.87 | STARCH | Sug 0.7 · Sta 3.0 · Ret 2.5 · +Pro 0.1 | 2.1 / 4.62 |  |
| Kruh s čokoladnim namazom (`chocolate_spread_bread`) | **4** | 3.58 | SUGAR | Sug 3.9 · Sta 0.8 · Ret 1.2 · Com 0.5 · +Pro 0.1 | 14.7 / 17.765 | red line |
| Kukuruzno pecivo (`corn_roll`) | **3** | 3.45 | STARCH | Sug 1.3 · Sta 3.0 · Ret 2.5 · +Pro 0.2 | 4.725 / 5.62 |  |
| Gazirani napitak od naranče (`orange_soda`) | **3** | 2.60 | ACID | Sug 1.9 · Aci 4.5 · Con 1.0 | 3.8 / 3.8 | red line |
| Savijača od jabuka (`apple_strudel`) | **1** | 0.65 | SUGAR | Sug 4.6 · Sta 1.1 · Ret 2.5 · Com 0.5 · Aci 0.7 | 16.8 / 21.1 | red line |
| Sok od mandarine (`tangerine_juice`) | **0** | 0.35 | SUGAR | Sug 5.0 · Aci 3.7 · Con 1.0 | 9.9 / 9.9 | red line |
| Nektar od marelice (`nectar_apricot`) | **0** | -0.14 | SUGAR | Sug 6.0 · Aci 3.1 · Con 1.0 | 12.8 / 12.8 | red line |
| Nektar od breskve (`nectar_peach`) | **0** | -0.65 | SUGAR | Sug 6.0 · Aci 3.6 · Con 1.0 | 12.1 / 12.1 | red line |
| Čokoladom preliveni pereci (`choc_pretzels`) | **0** | -0.67 | SUGAR | Sug 6.0 · Sta 1.7 · Ret 2.5 · Com 0.5 | 33.6 / 38.8 | red line |
| Gazirani napitak od limuna i limete (`lemon_lime_soda`) | **0** | -0.69 | SUGAR | Sug 5.2 · Aci 4.5 · Con 1.0 | 10.38 / 10.38 | red line |
| Medenjak (`spice_cookie`) | **0** | -0.78 | SUGAR | Sug 4.8 · Sta 3.0 · Ret 2.5 · Com 0.5 | 18.9 / 19.9 | red line |
| Keks s vanilijom (`vanilla_biscuit`) | **0** | -1.15 | SUGAR | Sug 6.0 · Sta 2.1 · Ret 2.5 · Com 0.5 | 33.6 / 35.1 | red line |
| Sok od grožđa (`grape_juice`) | **0** | -1.50 | SUGAR | Sug 6.0 · Aci 4.5 · Con 1.0 | 14.2 / 14.2 | red line |

## 5. Sanity concerns

1. **The top is crowded with "neutral", not "protective", foods.** 33 current foods score 10
   (now 11), including sausage (6 → 10), hot dog (7 → 10), ham, ćevapi, pâté, butter,
   potato, soup and plain water. ZUBI_SCORE.md §2 defines 10 as "no free sugar *plus a
   protective factor*", but a 0.5 chewing credit is enough to lift any sugar-free, acid-free
   food to 10, and `requires_chewing = yes` is set for meats. A child would see a hot dog
   rated like cheese. This is the largest disagreement with the hand-placed scale.
2. **The bottom is crowded.** 14 current foods score 0 and 10 score 1 (now 2 and 6). Cookies,
   muffins, wafers, doughnuts, cereal bars, soda, lemonade, iced tea, energy drink and sour
   sweets all reach 0: SUGAR saturates at 24 g effective sugar, and retention, combo, acid and
   contact stack on top. The red band loses its spread (cake 3 → 1, cookies 3 → 0), so the app
   can no longer say "cake is less bad than cola".
3. **Apple 10 → 8** (and other acidic fruit at 7–8). The acid term costs a whole apple 1.7
   points at half weight. The design image shows apple at 10.
4. **Starchy snacks sit on the 4/5 line.** Chips (raw 4.52 → 5), popcorn (4.44 → 4), rice
   cakes (4.45 → 4) and cheese corn puffs (4.33 → 4) all hit STARCH 3 + RETENTION 2.5 = 5.5
   and differ only by hundredths. Their colour is decided by rounding, not by evidence.
5. **Fries 4 → 8** only because `eating_context = meal` halves starch and retention; popcorn
   (snack) goes the other way. The meal flag is now worth up to 2.75 points.
6. **Lemon turns green (4 → 5)** because the CSV says `requires_chewing = yes`, which earns
   the chewing credit even with acid at the 4.5 maximum and long contact. A sucked lemon wedge
   is the textbook erosion example; it should not be green.
7. **The red line decides several colours on estimates.** Hamburger (raw 8.4, capped to 4) and
   kiflica rest on estimated free sugar (upper bound / FPED). Vitamin drink sits exactly on
   the line (2.5 g/100 mL × 2 = 5.0, not over), so it is not capped.
8. **Caramel 1 → 4.** Kashket 1991 found caramels poorly retained, so `sticky_retentive = no`,
   and chewy caramel is not `long_contact`. Only the sugar term applies. Dentists will
   likely expect chewy caramel near the bottom.
9. **Sparkling water 8 → 10.** The CSV pH (7.0–8.35, Croatian mineral waters) does not reflect
   dissolved CO₂ in the mouth; the §5 spot check assumed pH 5.0 and scored 8.
10. **Purées count as free sugar.** Applying Swan et al. 2018 makes unsweetened apple purée red
    (4) while a raw apple is 8. That is consistent with the UK definition but will surprise
    parents; WHO 2015 alone would leave it green.
11. **Weak pH data where it matters.** Gummies (3.5, one jelly sweet in Souza 2020), fruit tea
    (3.1–7.1, a range across herbal teas), syrup and ice lolly (soft-drink range 2.0–4.0) and
    the chewing gums (mint proxy; fruit gums can be pH 2.6) are estimates. Fruit tea with
    honey scores 4 mostly from the red line, not from acid.
12. **The red share of new foods is driven by sandwiches and baked goods.** White-bread rolls
    and kifle land on 3–5 through STARCH + RETENTION as snacks; the same bread eaten with a
    meal scores 7.

## 6. Owner decisions

1. **Approve the method.** Formula, weights and the [judgment] items in ZUBI_SCORE.md §3–4,
   ideally signed off by the dental co-author, before any score goes into `foods.json`.
2. **What earns a 10?** Recommended: give the chewing credit only to firm plant foods (raw
   vegetables, fruit, nuts), not to meat, so 10 needs calcium, polyols or fibrous chewing.
   This would move most meats, butter and soup to 9–10 by raw score instead of all to 10.
3. **Spread in the red band.** Accept 0–1 for most sweets and soft drinks, or soften the
   stacking (e.g. cap total penalties from retention + combo + contact). Recommended: accept
   for v1; the red band is still correct in colour.
4. **Apple at 8 or 10.** Keep 8 (reproducible) and update the sample image, or keep 10 by
   changing the acid exposure for whole fruit. An override would break reproducibility.
5. **The six colour flips.** Approve or reject each: kiflica (red), hamburger (red, depends on
   the free-sugar estimate), popcorn (red), chips (green by 0.02), fries (green via meal
   context), lemon (green; recommended fix: set `requires_chewing = no` for lemon → 4).
6. **Purées and juices.** Use the UK free-sugar definition (purée, smoothie, nectar, jam =
   free) or WHO 2015 only (juice, concentrate). Recommended: UK definition, as used here.
7. **Hamburger free sugar.** Accept the upper bound (red) or source a Croatian bun/ketchup
   recipe value.
8. **`long_contact` and `form` assignments** (README §2): chocolate milk, cocoa and flavoured
   kefir are treated as sipped; sour candy (a gummy) and caramel as chewed; soups and stews as
   solids.
9. **Caramel and chewing gum flavour.** Should chewy caramel be `sticky_retentive = yes` or
   `long_contact = yes` despite Kashket 1991? Should the sugared-gum reference be mint (no acid,
   as now) or fruit (acidic)?
10. **Sparkling water**: use the measured still pH (10) or a carbonated-in-mouth pH (8).
11. **Which new foods to add** to the app, given the scores in §4.
