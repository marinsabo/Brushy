# Shop and reward catalogue: persona age 11 (5. razred)

**Concept: "Agent Zubić".** An 11-year-old does not want to feed a cute pet; they want a *space of their own*, *titles
that prove skill* and *a few things that look rare*. So the catalogue is three layers: (1) **Moj kutak**, Brushy's room,
which the child arranges and can show to a parent or friend; (2) **Titule, Dosjei and Album**, which are earned only by
behaviour and are never for sale (I1, I2); (3) a small shop of "cool, not cute" cosmetics, room pieces and two
companions, bought with Zubići. Price and rarity are visible and fixed (I3, I4); no decay, no sad Brushy (I12).
Tone: dry humour, a spy-agency joke ("Dosje: tajno"), no baby wording.

## Economy anchor (PRODUCT_SPEC §5, to be checked in code)

Max ~215/day (2 sessions x 100 + 15 quiz), a typical child ~130/day (1 session + quiz + ~17/day weekly task).
New ladder replaces 500/1 500/4 000/10 000 (I8): **Sitno 300** (~2 days), **Solidno 900** (~1 week),
**Cool 2 200** (~2.5 weeks), **Rijetko 4 500** (~5 weeks avg, ~3 weeks perfect child). Rarity names are the older-kid
labels; the visual rarity cue (frame) stays. Shop total 25 800: a typical child owns ~8 600 worth by day 66 and
~15 600 by day 120, so the shop never empties and no price needs more than ~35 days. The catalogue is a wishlist, not a checklist.

## Catalogue

Art cost for a small team: **S** = recolour, text or reuse of an existing layer; **M** = one new hand-drawn sprite or
layer; **L** = animation, a full scene or a multi-panel story.
Unlock: **Z** = bought with Zubići; **B** = behaviour only, free, named reason shown (I1).

| # | Item (HR) | Type | Unlock | Price / condition | Art |
|---|---|---|---|---|---|
| 1 | Naočale Pixel | Cosmetic (lice) | Z | 300 | S |
| 2 | Ninja traka | Cosmetic (glava) | Z | 300 | S |
| 3 | Plakat "Retro arkada" | Room (zid) | Z | 300 | S |
| 4 | Polica za pehare | Room (polica; shows titles, stickers, postcards) | Z | 300 | M |
| 5 | Slušalice | Cosmetic (glava) | Z | 900 | M |
| 6 | Turbo četkica | Cosmetic (četkica) | Z | 900 | S |
| 7 | Neonski natpis "ZUBI" (child picks colour) | Room (zid) | Z | 900 | M |
| 8 | Lava lampa | Room (animated glow) | Z | 900 | M |
| 9 | Gaming stolica | Room (namještaj) | Z | 900 | M |
| 10 | Crna hudica | Cosmetic (tijelo) | Z | 2 200 | M |
| 11 | Tapeta "Svemir" | Room (zid, theme) | Z | 2 200 | M |
| 12 | Zubobot (mali robot-pomoćnik) | Companion, sits in room, 3 idle animations, reacts to BRAVO | Z | 2 200 | L |
| 13 | Kaciga astronauta | Cosmetic (glava) | Z | 4 500 | M |
| 14 | Rex-Zub (dinosaur) | Companion, 3 idle animations | Z | 4 500 | L |
| 15 | Soba "Laboratorij" (zid, pod, svjetlo as one theme) | Room theme | Z | 4 500 | L |
| 16 | Titula Čistač | Title | B | 7 brushed days | S |
| 17 | Titula Majstor dvije minute | Title | B | 20 full 2-minute sessions | S |
| 18 | Titula Noćna smjena | Title | B | 14 evening sessions | S |
| 19 | Titula Znanstvenik | Title | B | finish one quiz chapter | S |
| 20 | Titula Putnik | Title | B | reach Vukovar (day 28) | S |
| 21 | Titula Legenda 66 | Title | B | 66 brushed days | S |
| 22 | Titula Veteran | Title | B | 100 brushed days | S |
| 23 | Dosje 1: Slučaj nestalog zubića | Story (6 text+image panels, no voice) | B | 7 brushed days | M |
| 24 | Dosje 2: Šećerni gusar | Story | B | 28 days (with trip start) | M |
| 25 | Dosje 3: Operacija Zlatni osmijeh (finale) | Story | B | 66 days | L |
| 26 | Dosje 4: Povratak gusara | Story | B | 100 days | M |
| 27 | Album agenta (12 stickers, empty silhouettes, "5/12") | Sticker album | B | each sticker has a named reason: first full brush, 3 evenings in a row, quiz perfect, dentist visit, 14/28/50/66 days etc. | M (12 simple icons) |
| 28 | Noćko (šišmiš, noćni pomoćnik) | Companion, hangs in the room, sleeps in the morning view | B | 20 evenings brushed | M |
| 29 | Brushy iskaznica (screen card: title, level, days, 3 shelf items) | Show-off card, shown on screen to parent or friend | B | day 7 | M |
| 30 | Zid razglednica | Room (pins journey postcards, child arranges) | B | first postcard (day 28) | S |
| 31 | Tajna vrata (hidden corner with a hologram Brushy) | Room secret, found by tapping the wall | B | 50 days | M |
| 32 | Zlatna četkica | Cosmetic, only look-alike of golden Brushy | B | 66-day streak/days per §9 | S |
| 33 | Soba majstora (all room slots become free-form) | Room mode | B | 120 brushed days | M |

Notes. Items 1-15 give 15 buy goals (a goal every ~1 week for a typical child; fills the ladder at all four prices, I9).
Titles are set as "my title" under Brushy's name; the child may pick any earned one (I6). Companions are optional
decoration: no hunger, no death, no "missed you" (I12). Album and titles are never sold, so nothing here can be bought with
Zubići that says "you did X" (I1). Streak repair (-200) is unchanged and stays shame-free. Albums sets are finishable (I5).

## Progression: 0, 66, 120 days

| Phase | What the child does | What is new |
|---|---|---|
| Day 0 | Free 500 cape (keep as is) or, if the free gift stays, the choice of Naočale Pixel or Ninja traka beside it. First BRAVO fills sticker 1 | Room is an empty grey corner with a polica slot: the "empty room" is the hook (I6) |
| Day 1-7 | Buys first 300 item in ~2 days. Day 7: Čistač, Dosje 1, iskaznica | Sticker slots fill in with named reasons (I11: process, not perfection) |
| Day 8-28 | One 900 item per ~week; first goal set with ŽELIM OVO. Day 14 Noćna smjena likely. Day 28 trip starts, Zid razglednica, Dosje 2 | Room reads as "mine": poster, neon, lamp, chair |
| Day 29-65 | 2 200 and one 4 500 goal; Zubobot, hudica, tapeta, Laboratorij. Day 50 Tajna vrata | A typical child has bought ~8 600 by day 66, i.e. about 6 to 8 items |
| Day 66 | Diploma, Legenda 66, Zlatna četkica, Dosje 3 finale | The big moment is behaviour, not a purchase (I10) |
| Day 67-120 | The remaining 4 500 goals, trip stops (Split 72, Dubrovnik 83), Veteran and Dosje 4 at 100, Soba majstora at 120 | Shift from *buying* to *curating*: rearranging the room, picking the title, showing the iskaznica, finishing the album (I10). With Čuvar osmijeha on, the shop stays open; evenings brushed show on the polica |

## Three reasons an 11-year-old comes back

1. **Own space, own taste.** Moj kutak is theirs: they choose neon colour, which poster, where Zubobot sits. Nobody can
   see it unless they show it, so it avoids the embarrassment of "kids' stuff" (SDT autonomy; Toca/Animal Crossing, I6).
2. **Status that is earned and legible.** Titles like Majstor dvije minute and Veteran, and the Album with named
   reasons, say "I did that", and no one can buy them. The Brushy iskaznica can be held up to a friend (I7).
3. **A story with a next chapter.** Dosje 1-4 and the trip give a reason for the next 11 or 28 days that is not
   a currency (I2: unannounced and fixed). Each is known afterwards, never random.

## Risks

| Risk | Mitigation |
|---|---|
| Titles and Dosjei become a "wage" (Deci 1999) | Reason is shown as fact ("jer si oprao zube 20 večeri"), shown only after unlock; never promised in notifications (I1, I2) |
| Still babyish to a 11-year-old | Hudica, neon and headphones instead of capes and crowns; no baby wording; keep old 21 items but move them to a "Klasik" tab to avoid deleting purchased goods |
| Price ladder is inference, not evidence | Make price a data file, instrument nothing; test with 5 to 10 children before the numbers ship |
| Art cost: items 12, 14, 15, 25 are L | Ship in two waves: wave 1 = items 1-11, 16-24, 27-30 (mostly S/M); wave 2 = L items. Recolour Zubobot and Rex-Zub for later variants |
| Competence pressure (Majstor dvije minute) | Titles count full sessions, not "perfect days"; missing a day costs nothing; no title is ever removed |
| Companions can drift into guilt | Hard rule in spec: idle only, never a bar, never a message about absence |
| 120-day item is out of reach for low-engagement child | Veteran/Soba majstora count brushed days (not streak), so gaps never block them |
| Room is content-heavy to build (layout, saved state) | Fixed slots first (zid, polica, pod, kut), free-form only at day 120 |
