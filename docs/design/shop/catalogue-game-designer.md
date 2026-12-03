# Shop catalogue: game designer (progression and economy)

Persona: senior game designer, sinks and faucets, pacing, goal gradient, collection sets, retention without compulsion.
Rules kept: one currency (I15), fixed visible prices (I3), nothing leaves the shop (I4), nothing is taken away (I11), offline, no real money.

## Concept

**"Brushyjev kutak": the shop stops being a wardrobe and becomes a place that grows.** Zubići buy things to want (outfit,
room, two companions) on a smooth price ladder of 150 to 3 000, sized so a one-session-a-day child finishes the Zubići
catalogue at about day 120 and a perfect child at about day 65. A second, Zubići-free track unlocks by *what the child
did* (brushed days, evenings, quiz chapters, dentist) and carries named reasons (I1). Everything sits in 4 finishable sets
of 6 to 8 with empty silhouettes and "3/6" (I5). After day 66 the child no longer buys; they arrange, pose, name and show
(I6, I10). Companions and room have no needs and cannot decay (I12).

## Earn rate (checked in `RewardRules.kt`, spec §5-§6)

100 per completed session (4 x 25), max 2 rewarded sessions/day = 200. +15/day Pitanje dana. +40 per weekly task, 3/week = 120/week.
Not counted below: quiz levels (+5/answer, +10 perfect), streak bonuses, dentist +150 (so real numbers are a bit higher).

## Catalogue (33 items)

Price column: Z = Zubići. "Day" = brushed days (not streak, so a missed day never blocks a reward). Art: S = recolour/static,
M = new layer or 2-3 frames, L = new animation or illustrated panels.

| # | Name | Type | Unlock | Price / Day | Art |
|---|---|---|---|---|---|
| 1 | Iskrice | Efekt | Zubići | 150 Z | S (exists) |
| 2 | Cvijeće | Kruna | Zubići | 150 Z | S (exists) |
| 3 | Brončani pojas | Pojas | Zubići | 300 Z | S (exists) |
| 4 | Električna četkica | Četkica | Zubići | 300 Z | S (exists) |
| 5 | Zvjezdani plašt | Plašt | Zubići | 600 Z | S (exists) |
| 6 | Ledena kruna | Kruna | Zubići | 900 Z | S (exists) |
| 7 | Ledena četkica | Četkica | Zubići | 900 Z | S (exists) |
| 8 | Vatreni plašt | Plašt | Zubići | 1 500 Z | S (exists) |
| 9 | Galaktički plašt | Plašt | Zubići (top tier) | 3 000 Z | S (exists) |
| 10 | Zlatni pojas | Pojas | Behaviour: 30 brushed days | Day 30 | S (exists) |
| 11 | Rainbow aura | Efekt | Behaviour: 66 brushed days (with diploma) | Day 66 | S (exists) |
| 12 | Dijamantni pojas | Pojas | Behaviour: 100 brushed days | Day 100 | S (exists) |
| 13 | Prostirka s pastom | Kutak (room) | Zubići | 200 Z | S |
| 14 | Polica za zbirku | Kutak | Zubići (shows owned items, I6/I7) | 400 Z | M |
| 15 | Lampa-zvijezda | Kutak | Surprise gift on brushed day 10 (fixed, I2) | Day 10 | S |
| 16 | Krevet-oblak | Kutak | Zubići | 900 Z | M |
| 17 | Akvarij sa zubnim ribicama | Kutak | Zubići (idle animation) | 1 200 Z | L |
| 18 | Tapeta Svemir / Šuma / More | Kutak | Zubići, 3 recolours bought once each | 1 800 Z total (600 x 3) | S |
| 19 | Pasta, tuba-štene | Pratitelj | Zubići | 600 Z | M |
| 20 | Ježić Čekić | Pratitelj | Zubići | 1 500 Z | M |
| 21 | Sova Noćna straža | Pratitelj | Behaviour: 20 evening brushes | 20 evenings | M |
| 22 | Strip: Brushy i Šećerni gost | Priča (3 panels) | Behaviour: finish quiz chapter 1 | Quiz ch.1 | L |
| 23 | Strip: Tajna Laboratorija | Priča (3 panels) | Behaviour: explore 25 foods in Lab | 25 foods | L |
| 24 | Strip: Put do mora | Priča (3 panels) | Behaviour: arrive in Split (72 brushed days) | Day 72 | L |
| 25 | Naslov Jutarnja ptica | Naslov | Behaviour: 15 morning brushes | 15 mornings | S |
| 26 | Naslov Mali znanstvenik | Naslov | Behaviour: one flawless quiz level | 1 perfect | S |
| 27 | Naslov Prijatelj zubara | Naslov | Behaviour: dentist visit confirmed | Dentist | S |
| 28 | Naslov Majstor od 66 | Naslov | Behaviour: diploma | Day 66 | S |
| 29 | Razglednica Rijeka | Put | Behaviour (journey continues after Dubrovnik) | Day 94 | M |
| 30 | Razglednica Osijek | Put | Behaviour | Day 105 | M |
| 31 | Okvir Zlatni osmijeh | Set reward | Complete set Odora (all 12 wearables owned) | Set | M |
| 32 | Album "Zubni heroji" | Sticker album | One fixed sticker per behaviour item above, shown as silhouettes | Behaviour | M (one layout, small stickers S each) |
| 33 | Brushyjev vrt (8 recolours/plants, post-66 sink) | Kutak | Zubići, only appears after day 66 | 250 Z each = 2 000 Z | S |

Sets (silhouettes plus "n/6"): **Odora** (1-12), **Kutak** (13-18, 33), **Pratitelji** (19-21), **Priča i put** (22-24, 29, 30).
Set completion gives one fixed, announced hero piece (item 31 and its three siblings, one per set, M art each) so completing
beats buying.

Counts: 12 wearables (9 by Zubići, 3 by behaviour), 6 room items plus 7 garden items, 3 companions, 3 stories, 4 titles, 2 postcards, album, set rewards. The old 500/1 500/4 000/10 000 ladder is replaced by 150-3 000.

## Price ladder (I8)

| Tier | Price | Reachable after (perfect / 1 session a day / struggling) |
|---|---|---|
| First | 150 | day 1 / day 2 / day 3 |
| Small | 300-400 | day 2 / day 3-4 / day 6 |
| Mid | 600-900 | day 4 / day 7 / day 13 |
| Big | 1 200-1 800 | day 7 / day 14 / day 26 |
| Top | 3 000 | day 14 / day 25 / day 45 |

(Day 1 also gives the free 500 cape. Counts are for that single item alone; cumulative lists are in the simulation.)

## Simulation, 120 days

Assumptions: perfect = 2 sessions/day, daily question, 3 weekly tasks (232/day). One-session = 1 session/day, daily
question, about 1 weekly task (125/day). Struggling = 1 session on 4 days a week, quiz rarely, 1 weekly task in 2 weeks
(70/day, 4 brushed days a week). Z-priced catalogue total = 14 400 Z (items 1-9, 13, 14, 16-20; item 15 is a gift) plus
2 000 Z for the post-66 garden. Cumulative Zubići earned:

| Child | Day 3 | Day 14 | Day 30 | Day 66 | Day 120 | Catalogue done |
|---|---|---|---|---|---|---|
| Perfect (232/day) | 700 | 3 250 | 6 960 | 15 300 | 27 800 | ~day 62 (14 400), garden ~day 71 |
| 1 session/day (125/day) | 375 | 1 750 | 3 750 | 8 250 | 15 000 | 14 400 at ~day 115; garden after |
| Struggling (70/day) | 210 | 980 | 2 100 | 4 600 | 8 400 | 58% of Z items; no top items before ~day 85 |

Behaviour unlocks, in brushed days (a day counts once): perfect and one-session children brush 120 days; struggling
about 69. So struggling gets items 10 (day 30, at about day 52 real time), the 28-day Vukovar and 50-day Plitvice
postcards, titles 25-27, the Sova (20 evenings) and the diploma (66) at about day 115, with no streak needed. This is
the design's safety net: a child who spends little still collects every day brushed.

Level thresholds (spec §9, lifetime earned) stay unchanged. L8 at 15 500 matches the perfect child at day 66.

Sink check (I9): Z spent by the perfect child at day 66 is 14 400 of 15 300 earned (94%), by the one-session child at
day 120 it is 14 400 of 15 000 (96%). The streak repair (200) is an extra optional sink. Both keep a near, visible goal
all the way.

## Progression: days 0-66-120

| Phase | What the child does | What the shop gives |
|---|---|---|
| Day 0-7 (try) | Gets the free 500 cape, buys a 150 Z item on day 1-2; "ŽELIM OVO" sets one goal | Cheap wearables and the room starter, first surprise gift on day 10 (lamp) |
| Day 7-30 (build) | Fills the first set; a goal every 1-2 weeks | Companions at 600-1 500, brushed-day items at 30 (Zlatni pojas), 28 (Vukovar) |
| Day 30-66 (stretch) | Top tier 3 000 Z and set rewards in sight; goal gradient pulls to the 66-day diploma | Dijamantni pojas is deliberately after 66 so the diploma is not the last gift |
| Day 66 (turn) | Diploma, Rainbow aura, title Majstor od 66, golden Brushy (streak rule unchanged) | Shop messaging fades from BRAVO; the home shows the room and shelf instead |
| Day 66-120 (care) | Arrange the room, pose companions, show the album/card to a parent (I7), unlock 5 postcards and 2 stories | New purchases are small (garden 250 Z); behaviour items dominate; no new faucets |

Rule for phase 4: stop growing the Zubići price list; add things to *show* and *do*, so the shop is not the reason to brush
(I10, Q2b). The Čuvar osmijeha mode stays on the parent's PIN toggle.

## Art budget (small team)

| Type | Cost | Reuse strategy |
|---|---|---|
| Existing wearables 1-12 | S, done | Reprice only, no new art |
| Room items | S/M, 6 static + 2 animated | One room scene, one layer per item, 3 wallpaper palette swaps |
| Companions | M each, 3 total | One idle loop each, no needs, no hunger bar |
| Titles | S | Text plus a badge colour |
| Stories | L, 3 panels each | Only 3; cheapest to write, costliest to draw; defer 2 and 3 if needed |
| Postcards | M | Same layout as the existing `journey_<id>` |
| Set rewards | M x 4 | These are the hero pieces: spend art here (I13) |

Order of work: reprice and sets (code only), then room and titles (S), companions (M), then stories (L).

## Risks

- **Behaviour items read as wages** (Deci 1999, I1): mitigate with the reason text ("Za 30 dana pranja") and by showing
  them as a surprise-then-known item, never as "brush to get X"; no notification mentions them.
- **Re-pricing hits owners** of old 4 000 / 10 000 items: keep the ledger append-only, grandfather what is owned,
  no refunds; the 18 non-owned items simply get new prices.
- **Perfect child runs out** at day 62: add the garden, set rewards and journey; accept a surplus rather than raise prices.
- **Struggling child feels behind**: behaviour items count brushed days, so there is always a route; show "N dana do ..." and
  never a comparison between children.
- **Companion guilt**: no hunger or sad state, ever; the companion only reacts happily.
- **Assumptions**: 120-day rates exclude quiz and streak bonuses; 7 vs 11-year-old tastes are a hypothesis (I14) to test
  with children. Early 3 000 Z top tier may feel babyish to 11-year-olds; titles and the album are their layer.
- **Scope**: 33 items plus a room is a big feature. Ship reprice, sets and titles first, then room, then companions.
