# Brushy — Content notes

> **All content in `app/src/main/assets/content/` (quiz, foods, facts) is a draft and must be
> reviewed and signed off by the dental co-author before release.** Items flagged under
> "Open clinical questions" need an explicit decision.

Files (contracts in `docs/ARCHITECTURE.md` §4):

| File | Contents |
|---|---|
| `quiz.json` | 4 chapters × 4 levels × 5 questions = 80 questions, 4 picture answers each |
| `foods.json` | 108 foods and drinks with Zubi Score, 2–3 property chips, Brushy comment, aliases |
| `facts.json` | 36 "Jeste li znali?" facts |

Check after every edit (from the repo root):

```
python3 -I docs/content/validate_content.py            # schema, counts, ids, icons
python3 -I docs/content/validate_content.py --online   # also HEAD-checks every emoji key
```

## Writing rules

- Audience: Croatian children 7–11 (concrete-operational stage), including children with
  reading or language difficulties. Short sentences, concrete situations, no jargon, standard
  Croatian (e.g. *rajčica*, *kruh*, *tjestenina*; Serbian/Bosnian variants only as search aliases).
- Story frame: Brushy the superhero tooth against Šećerna Vila, bakterije and karijes.
- Positive tone. Explanations say what is right, never shame the child. Aesthetics (a clean,
  shiny smile) is used as a motivator because it was the top motivator in the survey (72 %).
- Quiz: exactly one clearly correct answer; distractors are plausible for a 7-year-old but
  clearly wrong after the explanation. Hint = a gentle nudge question. Correct position varies
  (a 21, b 19, c 20, d 20). Labels follow the case the question asks for (e.g. "Čime…?" →
  instrumental), so `{chosen}` is **not** used anywhere.
- `ch1_l1_q1` is the design sample from `images/Quiz_question.webp` /
  `Quiz_incorrect-answer.webp`, verbatim (the validator enforces it). Its explanation names
  "jabuku" whichever wrong answer was chosen, exactly as in the design.
- `"young": true` marks content easiest for 7–8-year-olds: chapters 1 and 2, and level 1 of
  every chapter.

## Quiz overview

| Chapter | Level | Topics (survey finding addressed) |
|---|---|---|
| **1 Napad Šećerne Vile** (`ice_cream`, young) | 1 Upoznaj neprijatelja (young) | sugar feeds bacteria → acid → cavities; sticky sweets; tooth-friendly snacks |
| | 2 Skriveni šećer | soft drinks, juice vs whole fruit, sweet cereals, honey, chocolate milk (uncertainty about fruit, juice, milk) |
| | 3 Superhrana za zube | cheese, water, crunchy vegetables, sugar-free/xylitol gum, calcium (cariostatic foods) |
| | 4 Kiselina i grickanje | sipping and grazing frequency, sweets with meals, water after sweets, erosion, only water after the evening brush |
| **2 Brushyjev trening** (`toothbrush`, young) | 1 Četkica i pasta (young) | fluoride toothpaste, pea-sized amount, soft bristles, own brush, spit don't rinse |
| | 2 Dvije minute | 2 minutes, twice a day, evening brush most important, tiredness and forgetting (39 % / 37 %) |
| | 3 Svaki kutak | 4 quadrants, all surfaces, gentle small movements, tongue, back teeth |
| | 4 Pametne navike | new brush every 3 months, frayed brush, flossing with a parent, what floss cleans, clean shiny smile |
| **3 Kod zubara** (`u1f9d1_200d_2695`) | 1 Zubar je prijatelj (young) | who the dentist is, the mirror, what happens in the chair, it is OK to say you're scared |
| | 2 Svakih 6 mjeseci | check-ups every 6 months, prevention not pain (41 % think "only when it hurts"), not every month |
| | 3 Što zubar radi | sealants, fluoride varnish, the exam, plaque disclosing, X-rays |
| | 4 Znakovi upozorenja | bleeding gums, toothache, knocked-out permanent tooth, white/brown spots, cavities don't heal by themselves |
| **4 Moji zubi** (`tooth`) | 1 Mliječni i trajni (young) | baby vs permanent teeth, wobbly tooth, why baby teeth matter, permanent teeth are for life |
| | 2 Kutnjaci i caklina | first permanent molar at ~6 y, enamel, molar grooves, incisors |
| | 3 Konac i voda | floss once a day with help, water when thirsty in sport, saliva, tooth-friendly school snack |
| | 4 Zaštiti osmijeh | sport mouthguard, teeth are not tools, chipped tooth → dentist, the "recipe", sweets with meals |

## Zubi Score rubric (foods.json)

The score rates how much a food or drink endangers teeth (cariogenic and erosive potential),
not overall nutrition. Colour in the app: ≥ 5 green, ≤ 4 red.

**Bands**

| Score | Meaning | Examples |
|---|---|---|
| 10 | Protects teeth: no free sugar plus a cariostatic effect (calcium/phosphate, neutralises acid, stimulates saliva, xylitol) | Voda, Sir, Svježi sir, Mrkva, Krastavac, Paprika, Brokula, salata, Žvakaća s ksilitolom, Jabuka (design sample) |
| 8–9 | Tooth-friendly: no free sugar, low acid | Mlijeko, Jogurt, Kefir, Jaje, Riba, Piletina, Orašasti plodovi, Grah, Kruška, Čaj bez šećera (9); Jagode, Borovnice, Lubenica, Integralni kruh, Šunka, Pašteta, Mineralna voda (8) |
| 6–7 | Fine with meals: whole fruit (intrinsic sugar) or cooked starch that can stick | Kruh, Tjestenina, Riža, Krumpir, Banana, Naranča, Grožđe, Kivi, Sendvič (7); Kiflica, Burek, Pizza, Kokice, Ananas, Hamburger (6) |
| 5 | Borderline: sticky refined starch, little or some added sugar | Kroasan, Krekeri, Slani štapići, Pomfrit, Musli |
| 3–4 | Moderate free sugar and/or acid | Sok, Sok od naranče, Čokolada, Med, Suho voće, Keksi, Kolač, Krafna, Sladoled, Marmelada, Žitarice za doručak (3); Voćni jogurt, Čokoladno mlijeko, Kakao, Smoothie, Kečap, Palačinke, Čips, Limun (4) |
| 1–2 | High free sugar plus stickiness, long contact time or acid | Čokoladni namaz, Ledeni čaj, Limunada, Sirup, Sportski napitak, Ledena lizalica (2); Bomboni, Lizalica, Karamele, Gumeni bomboni, Žvakaća sa šećerom, Gazirani sok (1) |
| 0 | Sugar + acid + stickiness/caffeine together | Kisele bombone, Energetsko piće |

**How a score is placed** (start from 10, then move down; use bands above as anchors):

1. *Free sugars* (WHO definition: added sugars plus sugars in honey, syrups, fruit juices and
   concentrates; sugars inside whole fruit, vegetables and plain milk are **not** free sugars):
   none 0; small/some added −2 to −3; moderate −4 to −5; high −6 to −7.
2. *Stickiness / retention*: soft refined starch or chewy sweets −1 to −2.
3. *Contact time / frequency*: sipped drinks, lollies sucked slowly, hard candy −1.
4. *Acidity / erosion*: acidic fruit −1 to −3, soft drinks, juices, sour sweets −2.
5. *Cariostatic bonus* (cheese, plain dairy, xylitol, crunchy vegetables that stimulate saliva):
   keeps or brings the item back to 9–10. A bonus never lifts a food with high free sugar above 4.
6. Clamp to 0–10. Non-dental health (salt, fat, caffeine) does not change the score; it may
   appear as a red chip.

Worked examples: *Sok od naranče* — free sugar (−4), acidic (−2), sipped (−1) → 3.
*Gazirani sok* — high sugar (−6), acidic (−2), sipped (−1) → 1. *Banana* — intrinsic sugar
(0), soft and slightly sticky (−2), slight acid (−1) → 7. *Kruh* — no free sugar, refined
starch sticks (−3) → 7. *Sir* — no sugar, neutralises acid, calcium → 10.

**Chips**: 2–3 per food, sentence case (the UI uppercases), green = protective
(e.g. *Jača zube, Puno kalcija, Bez šećera, Potiče slinu, Hrskavo, Izvor vlakana*), red =
risk (e.g. *Puno šećera, Dodani šećer, Slobodni šećer, Lijepi se za zube, Kiselo za caklinu,
Dugo u ustima, Šteti gutljaj po gutljaj, Škrob se lijepi*).

**Aliases**: lower-case inflections, diacritic-free spellings (e.g. *čokoladu → cokoladu*),
common regional words (*paradajz, krompir, hljeb, putar*) and a few common brand words used by
children (*nutella, cedevita, cola, fanta, red bull*). No alias belongs to two foods.

## Sources

Short `source` strings in the JSON refer to:

- **ADA** (American Dental Association, ada.org and MouthHealthy): *Nutrition and Oral Health*;
  *Brushing Your Teeth* / *Home Oral Care*; *Toothbrush care*; *Fluoride*; *Floss / Interdental
  cleaners*; *Regular dental visits*; *Dental sealants*; *Mouthguards*; *Dental erosion*;
  *Gum disease*; *Plaque*; *Tooth eruption charts*; *Chewing gum*; *Xylitol*; *Tooth enamel*.
- **WHO 2015** — *Guideline: Sugars intake for adults and children* (free sugars < 10 %,
  ideally < 5 % of energy).
- **Moynihan & Kelly 2014** — *Effect on caries of restricting sugars intake: systematic review
  to inform WHO guidelines*, J Dent Res 93(1):8–18. ("WHO 2017 (Moynihan)" in the Jabuka sample
  is kept verbatim from the design contract.)
- **WHO — Oral health fact sheet** (caries prevalence, fluoride, sugars, twice-daily brushing).
- **EAPD 2019** — *Policy document on fluoride use in children*: 1000–1450 ppm toothpaste from
  age 6, pea-sized amount, spit don't rinse.
- **IADT 2020** — *International Association of Dental Traumatology guidelines* (avulsed
  permanent tooth: hold by the crown, store in milk, see a dentist immediately).
- **Lally et al. 2010** — *How are habits formed*, Eur J Soc Psychol (≈ 66 days).
- **Brushy anketa 2026** — survey results in `docs/research/Brushy_cijeli-final_ISPRAVLJENO.txt`,
  chapter 6 and 9.1.

## Open clinical questions for the dental co-author

1. **Jabuka = 10 with "Jača zube"** and "Hrskava jabuka čisti zube" are fixed by the design
   sample. Apples contain intrinsic sugar and are mildly acidic, and the "apple cleans teeth"
   idea is weak evidence. Consider 9 and a softer comment if the design allows.
2. **Mlijeko 9** (lactose, cariostatic). Plain milk is tooth-friendly, but the comment adds
   "only water after the evening brush". Confirm.
3. **Bread, pasta, rice 7; crisps 4; croissant/crackers 5.** Starch cariogenicity is
   modest and depends on processing; scores reflect stickiness of refined starch. Confirm the
   bands.
4. **Whole fruit 7–9, banana 7, citrus 7, pineapple 6, lemon 4.** Chosen to say "fruit is fine
   with meals" while flagging acidity. Confirm.
5. **Chocolate 3 vs gummies/caramel 1.** Chocolate clears faster than chewy sweets; both red.
6. **Sladoled 3, Voćni jogurt 4, Čokoladno mlijeko 4** — dairy with added sugar. Confirm red.
7. **Mineralna voda 8** — plain sparkling water is only weakly erosive. Flavoured sparkling
   waters are not listed and would score lower.
8. **Žvakaća s ksilitolom 10** — the comment and quiz say it does not replace brushing.
   Xylitol effect size is debated; sugar-free gum after meals (saliva) is the safer claim.
9. **Check-ups "every 6 months"** is used throughout (the thesis and survey use it). Current
   guidance says the interval is set by the dentist per risk; `ch3_l2_q3` says "if the dentist
   says come more often, listen to the dentist".
10. **Knocked-out tooth** (`ch3_l4_q3`, fact): "hold by the white part, put it in milk, go to
    the dentist now" — no re-implantation instructions for children. Confirm wording.
11. **Bleeding gums** (`ch3_l4_q1`): "keep brushing gently, tell a parent, see the dentist if
    it continues". Confirm.
12. **Acid attack "about half an hour"** (fact) — plaque pH recovery is usually 20–60 min.
13. **Toothpaste icon**: there is no toothpaste emoji; `u1f9f4` (lotion bottle) stands in.
    The asset department may want an illustrated `toothpaste` key.
14. **Dried fruit icon** `u1f347` (grapes) is used for "Suho voće"; a child may read the picture
    as fresh grapes. An illustrated `dried_fruit` icon would be better.

## Emoji icon keys used

Keys are Noto Emoji codepoints: `u` + lowercase hex joined by `_`, no FE0F. PNGs are at
`https://raw.githubusercontent.com/googlefonts/noto-emoji/main/2D/png/128/emoji_<key>.png`
(note the `2D/` prefix — the old `png/128/` path no longer exists). All keys below returned
HTTP 200 on 2026-12-01 and are listed in `VERIFIED_EMOJI` in the validator.

| Key | Emoji | Unicode name | Used in |
|---|---|---|---|
| `u0030_20e3` | 0⃣ | keycap digit zero | quiz |
| `u0031_20e3` | 1⃣ | keycap digit one | quiz |
| `u0032_20e3` | 2⃣ | keycap digit two | quiz |
| `u0033_20e3` | 3⃣ | keycap digit three | quiz |
| `u0034_20e3` | 4⃣ | keycap digit four | quiz |
| `u0035_20e3` | 5⃣ | keycap digit five | quiz |
| `u0036_20e3` | 6⃣ | keycap digit six | quiz |
| `u1f30a` | 🌊 | water wave | quiz |
| `u1f319` | 🌙 | crescent moon | quiz |
| `u1f32d` | 🌭 | hot dog | foods |
| `u1f330` | 🌰 | chestnut | foods |
| `u1f331` | 🌱 | seedling | quiz |
| `u1f337` | 🌷 | tulip | quiz |
| `u1f33b` | 🌻 | sunflower | foods |
| `u1f33d` | 🌽 | ear of maize | foods |
| `u1f345` | 🍅 | tomato | foods |
| `u1f347` | 🍇 | grapes | foods |
| `u1f349` | 🍉 | watermelon | foods, quiz |
| `u1f34a` | 🍊 | tangerine | foods, quiz |
| `u1f34b` | 🍋 | lemon | foods, quiz |
| `u1f34c` | 🍌 | banana | foods |
| `u1f34d` | 🍍 | pineapple | foods |
| `u1f350` | 🍐 | pear | foods |
| `u1f351` | 🍑 | peach | foods |
| `u1f352` | 🍒 | cherries | foods |
| `u1f353` | 🍓 | strawberry | foods |
| `u1f354` | 🍔 | hamburger | foods |
| `u1f355` | 🍕 | slice of pizza | foods |
| `u1f356` | 🍖 | meat on bone | foods |
| `u1f357` | 🍗 | poultry leg | foods |
| `u1f358` | 🍘 | rice cracker | foods |
| `u1f35a` | 🍚 | cooked rice | foods |
| `u1f35d` | 🍝 | spaghetti | foods, quiz |
| `u1f35e` | 🍞 | bread | foods, quiz |
| `u1f35f` | 🍟 | french fries | foods, quiz |
| `u1f367` | 🍧 | shaved ice | foods |
| `u1f369` | 🍩 | doughnut | foods, quiz |
| `u1f36a` | 🍪 | cookie | foods |
| `u1f36c` | 🍬 | candy | foods, quiz |
| `u1f36d` | 🍭 | lollipop | foods, quiz |
| `u1f36e` | 🍮 | custard | foods |
| `u1f36f` | 🍯 | honey pot | foods, quiz |
| `u1f370` | 🍰 | shortcake | foods, quiz |
| `u1f375` | 🍵 | teacup without handle | foods, quiz |
| `u1f37e` | 🍾 | bottle with popping cork | quiz |
| `u1f37f` | 🍿 | popcorn | foods |
| `u1f382` | 🎂 | birthday cake | quiz |
| `u1f3a8` | 🎨 | artist palette | quiz |
| `u1f3b5` | 🎵 | musical note | quiz |
| `u1f3c3` | 🏃 | runner | quiz |
| `u1f3eb` | 🏫 | school | quiz |
| `u1f408` | 🐈 | cat | quiz |
| `u1f41f` | 🐟 | fish | foods, quiz |
| `u1f440` | 👀 | eyes | quiz |
| `u1f441` | 👁 | eye | quiz |
| `u1f442` | 👂 | ear | quiz |
| `u1f443` | 👃 | nose | quiz |
| `u1f444` | 👄 | mouth | quiz |
| `u1f445` | 👅 | tongue | quiz |
| `u1f44d` | 👍 | thumbs up sign | quiz |
| `u1f453` | 👓 | eyeglasses | quiz |
| `u1f45f` | 👟 | athletic shoe | quiz |
| `u1f466` | 👦 | boy | quiz |
| `u1f467` | 👧 | girl | quiz |
| `u1f468` | 👨 | man | quiz |
| `u1f46a` | 👪 | family | quiz |
| `u1f474` | 👴 | older man | quiz |
| `u1f476` | 👶 | baby | quiz |
| `u1f479` | 👹 | japanese ogre | quiz |
| `u1f484` | 💄 | lipstick | quiz |
| `u1f485` | 💅 | nail polish | quiz |
| `u1f487` | 💇 | haircut | quiz |
| `u1f494` | 💔 | broken heart | quiz |
| `u1f49a` | 💚 | green heart | quiz |
| `u1f4a7` | 💧 | droplet | foods, quiz |
| `u1f4aa` | 💪 | flexed biceps | quiz |
| `u1f4e6` | 📦 | package | quiz |
| `u1f4f8` | 📸 | camera with flash | quiz |
| `u1f4fa` | 📺 | television | quiz |
| `u1f504` | 🔄 | anticlockwise downwards and upwards open circle arrows | quiz |
| `u1f50d` | 🔍 | left-pointing magnifying glass | quiz |
| `u1f514` | 🔔 | bell | quiz |
| `u1f51f` | 🔟 | keycap ten | quiz |
| `u1f525` | 🔥 | fire | quiz |
| `u1f527` | 🔧 | wrench | quiz |
| `u1f528` | 🔨 | hammer | quiz |
| `u1f573` | 🕳 | hole | quiz |
| `u1f58c` | 🖌 | lower left paintbrush | quiz |
| `u1f58d` | 🖍 | lower left crayon | quiz |
| `u1f5d1` | 🗑 | wastebasket | quiz |
| `u1f5d3` | 🗓 | spiral calendar pad | quiz |
| `u1f601` | 😁 | grinning face with smiling eyes | quiz |
| `u1f60b` | 😋 | face savouring delicious food | quiz |
| `u1f622` | 😢 | crying face | quiz |
| `u1f62c` | 😬 | grimacing face | quiz |
| `u1f62e` | 😮 | face with open mouth | quiz |
| `u1f631` | 😱 | face screaming in fear | quiz |
| `u1f634` | 😴 | sleeping face | quiz |
| `u1f648` | 🙈 | see-no-evil monkey | quiz |
| `u1f6bf` | 🚿 | shower | quiz |
| `u1f6cf` | 🛏 | bed | quiz |
| `u1f6d1` | 🛑 | octagonal sign | quiz |
| `u1f6e1` | 🛡 | shield | quiz |
| `u1f7e1` | 🟡 | large yellow circle | quiz |
| `u1f910` | 🤐 | zipper-mouth face | quiz |
| `u1f915` | 🤕 | face with head-bandage | quiz |
| `u1f91d` | 🤝 | handshake | quiz |
| `u1f937` | 🤷 | shrug | quiz |
| `u1f944` | 🥄 | spoon | quiz |
| `u1f950` | 🥐 | croissant | foods, quiz |
| `u1f952` | 🥒 | cucumber | foods, quiz |
| `u1f953` | 🥓 | bacon | foods |
| `u1f954` | 🥔 | potato | foods |
| `u1f955` | 🥕 | carrot | foods, quiz |
| `u1f956` | 🥖 | baguette bread | foods |
| `u1f957` | 🥗 | green salad | foods |
| `u1f95a` | 🥚 | egg | foods, quiz |
| `u1f95b` | 🥛 | glass of milk | foods, quiz |
| `u1f95c` | 🥜 | peanuts | foods |
| `u1f95d` | 🥝 | kiwifruit | foods |
| `u1f95e` | 🥞 | pancakes | foods |
| `u1f963` | 🥣 | bowl with spoon | foods, quiz |
| `u1f964` | 🥤 | cup with straw | foods, quiz |
| `u1f966` | 🥦 | broccoli | foods |
| `u1f967` | 🥧 | pie | foods |
| `u1f968` | 🥨 | pretzel | foods |
| `u1f96a` | 🥪 | sandwich | foods, quiz |
| `u1f96b` | 🥫 | canned food | foods |
| `u1f96c` | 🥬 | leafy green | foods |
| `u1f971` | 🥱 | yawning face | quiz |
| `u1f973` | 🥳 | face with party horn and party hat | quiz |
| `u1f988` | 🦈 | shark | quiz |
| `u1f989` | 🦉 | owl | quiz |
| `u1f9a0` | 🦠 | microbe | quiz |
| `u1f9b4` | 🦴 | bone | quiz |
| `u1f9b7` | 🦷 | tooth | quiz |
| `u1f9c0` | 🧀 | cheese wedge | foods, quiz |
| `u1f9c1` | 🧁 | cupcake | foods |
| `u1f9c2` | 🧂 | salt shaker | quiz |
| `u1f9c3` | 🧃 | beverage box | foods, quiz |
| `u1f9c7` | 🧇 | waffle | foods |
| `u1f9c8` | 🧈 | butter | foods, quiz |
| `u1f9ca` | 🧊 | ice cube | quiz |
| `u1f9cb` | 🧋 | bubble tea | foods, quiz |
| `u1f9d1_200d_1f373` | 🧑‍🍳 | adult + cooking | quiz |
| `u1f9d1_200d_1f692` | 🧑‍🚒 | adult + fire engine | quiz |
| `u1f9d1_200d_2695` | 🧑‍⚕ | adult + staff of aesculapius | quiz |
| `u1f9d1_200d_2708` | 🧑‍✈ | adult + airplane | quiz |
| `u1f9d2` | 🧒 | child | quiz |
| `u1f9e2` | 🧢 | billed cap | quiz |
| `u1f9e3` | 🧣 | scarf | quiz |
| `u1f9ee` | 🧮 | abacus | quiz |
| `u1f9f4` | 🧴 | lotion bottle | quiz |
| `u1f9f5` | 🧵 | spool of thread | quiz |
| `u1f9f6` | 🧶 | ball of yarn | quiz |
| `u1f9fc` | 🧼 | bar of soap | quiz |
| `u1fa79` | 🩹 | adhesive bandage | quiz |
| `u1fa99` | 🪙 | coin | quiz |
| `u1fa9e` | 🪞 | mirror | quiz |
| `u1faa2` | 🪢 | knot | quiz |
| `u1faa8` | 🪨 | rock | quiz |
| `u1fab6` | 🪶 | feather | quiz |
| `u1fad0` | 🫐 | blueberries | foods |
| `u1fad1` | 🫑 | bell pepper | foods |
| `u1fad2` | 🫒 | olive | foods |
| `u1fad8` | 🫘 | beans | foods |
| `u1fad9` | 🫙 | jar | foods |
| `u1fadb` | 🫛 | pea pod | foods, quiz |
| `u1fae7` | 🫧 | bubbles | foods, quiz |
| `u2194` | ↔ | left right arrow | quiz |
| `u23f0` | ⏰ | alarm clock | quiz |
| `u23f3` | ⏳ | hourglass with flowing sand | quiz |
| `u2600` | ☀ | black sun with rays | quiz |
| `u2614` | ☔ | umbrella with rain drops | quiz |
| `u2615` | ☕ | hot beverage | foods, quiz |
| `u26bd` | ⚽ | soccer ball | quiz |
| `u270f` | ✏ | pencil | quiz |
| `u2744` | ❄ | snowflake | quiz |
| `u274c` | ❌ | cross mark | quiz |
| `u2b06` | ⬆ | upwards black arrow | quiz |
| `u2b50` | ⭐ | white medium star | quiz |

Illustrated keys used: `apple`, `calendar`, `candy_cane`, `chocolate`, `cutlery`, `ice_cream`, `juice_glass`, `lightning`, `orange_juice`, `tooth`, `tooth_sparkle`, `toothbrush`

## Parent guidance: Kako pomoći and Hitni slučajevi

Sources checked on 2026-12-03. The Croatian copy is bundled in `strings_parent.xml`. Hitni slučajevi
holds the first two items; Kako pomoći holds the paste check and the general advice.

- **Izbijen trajni zub.** [IADT 2020, avulsion of permanent teeth, §2](https://doi.org/10.1111/edt.12573).
  Hold by the crown, gently rinse if dirty, replant a confirmed permanent tooth when safe, or
  keep it moist in milk or saline and see a dentist immediately. Never replant a primary tooth.
- **Kada potražiti pomoć.** [NHS tooth decay](https://www.nhs.uk/conditions/tooth-decay/),
  [gum disease](https://www.nhs.uk/conditions/gum-disease/),
  [dental abscess](https://www.nhs.uk/conditions/dental-abscess/) and
  [urgent dental care](https://www.nhs.uk/nhs-services/dentists/how-to-find-an-nhs-dentist-in-an-emergency/).
  These support the warning signs and escalation. Persistent gum bleeding warrants a dentist
  visit. The one-week example is a product prompt, with separate immediate-care advice for
  severe symptoms.
- **Koja pasta?** (in Kako pomoći) [EAPD fluoride policy, 2019, table 5](https://www.eapd.eu/uploads/files/EAPD_Fluoride_Guidelines_2019.pdf)
  specifies 1450 ppm F and up to a full brush length for children over 6.
  [HZJZ supervised brushing material](https://www.hzjz.hr/wp-content/uploads/2019/09/Nadzirano-%C4%8Detkanje-zubi-u-vrti%C4%87ima-i-%C5%A1kolama.pdf#page=11)
  uses 1450 ppm F and [HZJZ national standards](https://www.hzjz.hr/wp-content/uploads/2023/06/Nacionalni-standardi_nadzirano-cetkanje_SVE.pdf)
  use a pea-sized amount from age 3. Brushy follows the owner's approximate 1000–1450 ppm F
  label check for age 7+ and points toward 1450 ppm F. The HZJZ pea-sized amount is stated once, in
  "Pasta i pranje" next to it.
- **Kako pomoći.** [NHS brushing guidance](https://www.nhs.uk/live-well/healthy-teeth-and-gums/how-to-keep-your-teeth-clean/)
  covers adult help and spitting after brushing without rinsing. [HZJZ Zubna putovnica](https://www.hzjz.hr/wp-content/uploads/2023/06/Zubna_putovnica_obrazac.pdf)
  includes a six-month check-up. Follow the child's dentist's interval. The advice on praising
  effort is Brushy editorial guidance.

Clinical sign-off and reviewer name are pending.
