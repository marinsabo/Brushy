# Shop catalogue: child-psychologist view (motivation, habit, internalisation)

Persona: child psychologist (self-determination theory, over-justification, healthy vs compulsive engagement).
Evidence IDs (I1-I15) are from `RESEARCH.md`. Prices are Zubići (Z).

## Concept

**"Brushy's Place, earned by what you did, owned by how you arrange it."** The shop stops being a mall and becomes
three shelves: (1) **Dar (gifts and marks)** that are unlocked by behaviour and named after what the child did
(I1, I2, I11), never bought; (2) **Zubići shop** for cheap-to-mid things the child chooses and arranges: room, companion,
look (autonomy, I6); (3) **Zbirka (collection)**, a curated shelf and a story that keep growing from day 66 on without
more spending (I10). The shop is a place to express, not the reason to brush: one currency, fixed visible prices,
no randomness, no timers, nothing is ever taken away, and no item changes how many Zubići you earn (I3, I4, I11, I12, I15).

## Economy basis (PRODUCT_SPEC §5, to verify in code)

| Child | Zubići/day | Day-66 total | Note |
|---|---|---|---|
| 1 session/day, 4 quadrants | ~100 + quiz ~15 = ~115 | ~7 600 | typical; weekly tasks add ~17/day, so ~8 700 |
| 2 sessions/day | ~215 | ~14 000 | engaged child |
| Catalogue total bought with Z | ~9 000 | | the typical child can own most of it by ~day 90, so there is always a next thing |

Ladder (I8, I9): **Mali 200** (~2 days) | **Srednji 600** (~1 week) | **Veliki 1 500** (~2-3 weeks) | **Vrhunski 3 000** (~4-5 weeks).
Old 4 000 / 10 000 are dropped: they need 35-90 days and are the grind the brief warns about. More items at low-mid prices instead.

## Catalogue (28 items)

Unlock: **B** = behaviour (free, named reason), **Z** = Zubići, **BZ** = behaviour unlocks the right to buy (shown, with the reason).
Art cost for a small team: **S** = recolour or one static sprite, **M** = new layered sprite/pose, **L** = animated or hand-drawn hero piece.

| # | Name (HR) | Type | Unlock | Price | Art | Why this one |
|---|---|---|---|---|---|---|
| 1 | Plavi ogrtač / Zeleni ogrtač | Look | free gift day 1 (existing) | 0 | S | autonomy from minute one, no wage |
| 2 | Iskrice | Look (effect) | Z | 200 | S | first buy in ~2 days (I8) |
| 3 | Cvjetna kruna | Look | Z | 200 | S | cute entry for 7s |
| 4 | Električna četkica | Look | Z | 200 | S | existing, cheap |
| 5 | Brončani pojas | Look | Z | 200 | S | start of the belt set |
| 6 | Srebrni pojas | Look | Z | 600 | S | belt set, recolour (I5, I13) |
| 7 | Zlatni pojas | Look | Z | 1 500 | S | belt set, 3 of 4 visible as silhouettes |
| 8 | Zvjezdani ogrtač | Look | Z | 600 | M | "not babyish" mid piece (I14) |
| 9 | Ledena kruna | Look | Z | 1 500 | M | existing, repriced |
| 10 | Galaktički ogrtač | Look | Z | 3 000 | M | top of look ladder, reachable in ~5 weeks |
| 11 | Mali drug: Zubić | Companion | Z | 600 | M | tiny sidekick that sits on a shelf/shoulder; no hunger, no mood bar (I12) |
| 12 | Drug dobiva ime | Companion | with 11 | free | S | child names him (autonomy, I6) |
| 13 | Drugov šešir (3 recolours) | Companion look | Z | 200 | S | care without duty: dressing, not feeding |
| 14 | Moja soba: Krevet i svjetiljka | Room | Z | 600 | M | room base, the child picks the layout (I6) |
| 15 | Moja soba: Polica za zbirku | Room | Z | 200 | S | holds trophies, album, postcards |
| 16 | Moja soba: Plakat po izboru (6) | Room | Z | 200 each | S | self-expression, cheap tiles |
| 17 | Moja soba: Prozor s pogledom (4 views) | Room | Z | 1 500 | M | day/night view matches morning/evening brush |
| 18 | Moja soba: Tepih zvijezda | Room | Z | 600 | S | filler item for the sink (I9) |
| 19 | Nalijepnica: Prvih 7 dana | Album sticker | B: 7 brushed days | free | S | "you did 7 days", informational (I1) |
| 20 | Nalijepnica: Cijela 2 minute | Album sticker | B: 10 full 2-minute sessions | free | S | praises process, not just a tap (I11) |
| 21 | Nalijepnica: Večernja straža | Album sticker | B: 14 evening brushes | free | S | evening is the hard slot |
| 22 | Nalijepnica: Dobar povratak | Album sticker | B: first brush after 2+ missed days | free | S | rewards coming back, cancels guilt (I11) |
| 23 | Nalijepnica: Znalac | Album sticker | B: first perfect quiz level | free | S | competence in learning |
| 24 | Nalijepnica: Zubar i ja | Album sticker | B: dentist visit confirmed by parent | free | S | links to real world (existing +150) |
| 25 | Titula: "Sam/sama od sebe" | Title | B: 10 brushes started from the Dom button, not from a reminder | free | S | marks self-started behaviour (internalisation) |
| 26 | Titula: Čuvar osmijeha | Title | B: day 66 + Čuvar on | free | S | identity after the shop |
| 27 | Priča: Brushyjev put (poglavlja 1-6) | Story/postcard | B: brushed days 28, 39, 50, 61, 72, 83 (existing stops) | free | M x6 | surprise gifts, fixed and known afterwards (I2) |
| 28 | Zlatni Brushy + Diploma | Hero | B: day 66 | free | L | the one big moment; art budget goes here (I13) |

Add-on (no price, not counted): **Obiteljski dogovor** (parent-set real-life treat, e.g. a walk, written on a card, parent PIN).
It lets the family give the real reward and keeps the app's currency from being the family's wage.

## Behaviour vs Zubići

| Behaviour (free, named reason) | Zubići (child chooses) |
|---|---|
| Stickers 19-24, titles 25-26, story 27, hero 28, free cape 1 | Look 2-10, companion 11 and 13, room 14-18 |
| Appear after the fact as a gift ("you did this"), never as a promised price (Lepper 1973: unexpected rewards do not undermine) | Always visible with a fixed price; "ŽELIM OVO" savings goal stays |

Rule: behaviour rewards never give Zubići (no wage) and Zubići items never give advantage. Both are cosmetic or expressive only.

## Progression 0 - 66 - 120 days

| Phase | What the child sees | What the system does |
|---|---|---|
| Day 0-7 | free cape, first buy 200 within ~2 days, album gets first sticker at 7 days, companion at ~day 6 | speed matters: quick competence feedback and a near goal (I8) |
| Day 8-28 | belts, room base (day ~10-14), poster picks; stickers 20-21; "Znalac" | choice and arranging dominate; sets visible as silhouettes (I5) |
| Day 28-66 | story stops (surprise gifts), Zvjezdani/Ledena (1 500), window view, titles | ~half of rewards arrive as gifts for effort; shop is optional decoration |
| Day 66 | diploma, Zlatni Brushy, title Čuvar osmijeha, sticker album seal "66" | marks "this is now part of you" (Lally 2010: median 66 days) |
| Day 67-120 | Zubići still earned and spent on room/companion, remaining stops 72 and 83, stickers 25 appear as they happen | **Fade**: no new price-based goals; new things come only as behaviour gifts (every ~14 brushed days one room piece appears as "Brushy i soba rastu", free); Čuvar osmijeha shows evenings this week |
| 120+ | shelf and room are the child's own; Zubići go mostly to companion hats and posters | goal: the child no longer checks the shop to brush (I10) |

Fade rules: (1) after day 66 BRAVO and praise talk about the habit ("Ovo ti je postalo navika"), not Zubići; (2) Zubići earn
rate stays but the shop never adds a goal above 3 000; (3) the free-gift cadence thins from every 7 days (early) to every
14 (after 66) to milestone-only (after 120), so the habit does not depend on a drip; (4) no push or reminder mentions the shop.

## Psychological rationale per item type

| Type | Why | Insight |
|---|---|---|
| Look | cheap identity play for 7-9; kept small so the shop is not the main thing | I14, I13 |
| Room | most autonomy, open-ended arranging (Toca/Animal Crossing logic); possession grows with identity | I6 |
| Companion | attachment without duty: care is a choice (name, hat), never a need; no loss mechanic | I12 |
| Album stickers | competence feedback named after the effort ("Cijela 2 minute"), unexpected, never promised | I1, I2, I11 |
| Titles | 11-year-olds want status that is not babyish; titles state skill, not rank vs others | I14 |
| Story/postcards | gifts tied to brushed days, no price; the "reason to continue" after the shop is bought out | I2, I10 |
| Obiteljski dogovor | moves the real reward to the family, where it can exist after the app | I10 |

## Art cost

| Type | Cost | Count | Note |
|---|---|---|---|
| Recolours and stickers (S) | low | 19 | one palette-swap pipeline |
| New layered sprites (M) | medium | 8 | companion (1 body, 3 hat recolours), room base, window views |
| Hero and story (M x6 + L) | high | 7 | story postcards exist as placeholders; reuse the journey art |
| Total new for the shop | ~2 art weeks | | far less than 21 unique rarity items |

## Risks

| Risk | Mitigation |
|---|---|
| Companion becomes a guilt object | no hunger or mood, no idle animation of sadness, can be hidden |
| Behaviour gifts become "I brush to get the sticker" | show the reason after the fact, no pre-announced sticker list; list only categories |
| "Dobar povratak" sticker could reward skipping days | needs 2+ missed days and only once per 30 days; copy says "Bok opet!", not a reward for absence |
| "Sam/sama od sebe" needs input detection | counts only the Dom button start while no reminder was shown in the last 60 minutes; a missed count is harmless |
| 11-year-olds find the room babyish | posters and window views have two styles; the titles carry status |
| Free gift cadence gets read as a promise | no countdown, no bar to the next gift; gift appears only on the BRAVO screen |
| Catalogue too small by day 90 for 2-session kids | engaged child sees "Zbirka potpuna" and gets the Čuvar title; do not add grind, and say so in the judge round |
| Evidence is mostly adults or secondary (Deci, Lepper, Lally) | treat as design principles, test with children before any claim in public copy |
