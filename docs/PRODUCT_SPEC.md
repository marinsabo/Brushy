# Brushy — Product Specification & PM Decisions

Brushy is an offline, Croatian-language Android app that helps children aged 7–11 build a
tooth-brushing habit through a guided quadrant timer, gamification (Zubići, streak, weekly
tasks), quizzes, a food lab and an evolving mascot, with a PIN-protected parental panel.

Inputs: `docs/research/` (thesis ch. 7–8 + Phase 1 development plan), `docs/design/DESIGN_SPEC.md`,
`/images`. This file records every product rule and every decision taken where those sources
are silent. **It is binding for all departments.**

Hard constraints (from the research):
- 100% on-device. No network permission, no analytics, no ads, no accounts, no third-party SDKs
  that phone home. (GDPR, children's data.)
- Android only, Kotlin + Jetpack Compose. Croatian only (all strings in resources).
- One child profile per device.
- Simple, icon-first language for the child; parent-facing screens may be denser.

---

## 1. Navigation

```
first launch ─► Welcome(role) ─► [child: AskParent] ─► PinSetup ─► PinConfirm ─► AddChild
             ─► (request POST_NOTIFICATIONS) ─► Handoff ─► [First-day cape] ─► Dom + Tutorial (once)
later launches ─► Dom
Child bar ─► Dom | Kviz | Peri! | Lab | Brushy (Moj Brushy)
Dom ─► Za roditelje ─► ParentPinGate ─► ParentPanel
Dom avatar ─► Moj Brushy ─► Trgovina
Peri! / reminder ─► Ready ─► Timer ─► BRAVO ─► [Diploma] ─► [LevelUp] ─► Dom | Bedtime (closes the app)
Quiz map ─► level preview ─► QuizSession ─► QuizEnd ─► [LevelUp] ─► Quiz map
```

- Child tabs show the selected destination and share streak and Zubići chips. The streak chip opens
  streak progress. The Zubići chip opens the shop, or shows the savings goal when in the shop.
- The Dom avatar opens Moj Brushy. After the tutorial it hops once to show that it can be tapped
  when system animations are enabled.
- System back from a child tab returns to Dom. Back on Dom exits. Activity exits ask for
  confirmation. Celebrations wait for a tap or their single continue button.

## 2. Onboarding

### 2.1 Role choice
- "Ja sam roditelj" → PIN setup.
- "Ja sam dijete" → **AskParent** screen: child Brushy + "Pozovi roditelja! 👋" / "Roditelj
  prvo mora postaviti aplikaciju. Onda krećemo!" + blue pill "Roditelj je tu" → PIN setup.
  (Decision confirmed by the product owner.)

### 2.2 PIN
- 4 digits, entered twice (setup + confirm). Stored as a salted PBKDF2 hash, HMAC-bound to an Android Keystore key (never plaintext).
- PIN gate: 5 wrong attempts → 30 s lockout with countdown text.
- "Promijeni PIN" in the panel: old PIN → new PIN → confirm.

### 2.3 Child profile
- Name: 1–20 chars, letters/spaces/hyphen, trimmed. Birth year: 4 digits, 2010..current year.
- The parent must accept the terms and privacy policy. One link opens the terms followed by the
  privacy policy. Then request notification permission (Android 13+) with a short
  parent-facing explanation, then schedule reminders (defaults 08:00 / 20:00).
- Quiz chapters run in the same order (1 → 10) for every age, so the story stays in order (owner,
  2026-12-07). Birth year (≤ 8) only adapts the parent guide and the lab.

### 2.4 Handoff and tutorial

- After notification setup, the parent confirms the child has the phone. The tutorial greets the
  child by name and introduces Brushy, today’s slots, the week, missions and Zubići.
- The last step offers brushing when the active slot is unfinished. Otherwise it points to the
  next slot and opens the quiz map.

## 3. Brushing timer

- Ready screen prompts for a toothbrush and pea-sized toothpaste. The child taps “KRENI!”
  for a 3–2–1 countdown before brushing time starts. Brushy hops with each count when animations
  are enabled. Leaving during setup records no session.
- Duration 2 min (default) or 3 min (parent setting). 4 quadrants, equal length (30 s / 45 s),
  order: **GORNJI DESNI → GORNJI LIJEVI → DONJI DESNI → DONJI LIJEVI** (research order).
- Each finished quadrant: +25 shown in the top chip (pending), sparkle animation, haptic tick.
- The running timer feels alive (owner, 2026-12-04): a finished zone flashes gold, its +25 flies
  into the chip, which counts it on landing, and the next zone's name slides in; clean quadrants
  shine now and then.
- The zone must read from across the bathroom, with the phone leaned on the wall (owner,
  2026-12-07). The teeth never zoom or move (owner, 2026-12-07): the highlight alone carries it.
  The zone's outline is a thin clean blue line with a white core (only its outer or inner side in
  Pro pranje) and a soft blue glow that breathes slowly (owner, 2026-12-07: blue reads as clean).
  At each zone change it draws itself on around the new zone. Two wide, soft swells of light drift
  slowly along it like water to hold attention; there is no single dot to chase, so nothing hurries
  the brushing. The teeth still to brush and the gums dim to about half; brushed teeth never dim (clean means shiny),
  so its dirt fading stays the brightest thing on screen. Toothpaste foam builds up on
  the zone as it is brushed and bursts when it finishes. The ring's arc warms from blue through violet to
  pink with a light running along it and a glowing head, the halo breathes (faster in the last
  10 s), changed digits drop in, and passing halfway lights a star on the ring with "Pola puta!".
  Pausing freezes all of it; with system animations off the screen stays still.
- **Pro pranje** (parent setting, off by default): the same 2/3 min split into 8 equal zones (outer,
  then inner surface of each quadrant in the order above) and a final 10 s "ŽVAČNE PLOHE + JEZIK".
  Each zone change gives a chime and a haptic tick; the pending chip grows in eighths of 100. The
  parent panel recommends it from age 9 or Brushy level 4, but it never switches on by itself.
- Zubići are **credited only when the whole session completes** (anti-farming). Quitting (X)
  asks "Sigurno želiš stati? Još malo i zubi su čisti!" [NASTAVI PRANJE] [PREKINI]; quitting
  records an abandoned session (not shown to child, no rewards, no streak).
- App to background / screen off → auto-pause. Pause button toggles. Screen kept on.
- Brushy govori plays a chime at the start and each switch, and a distinct sound at completion.
  The zone chimes climb the C pentatonic scale, so progress can be heard at the mirror: C E G C for
  the four quadrants, a rung per zone in Pro pranje (G above for the chewing surfaces). Halfway has
  its own seesaw figure, ten seconds left a quick run up, and the last three seconds tick up to the
  finish, so the timer guides by sound even without recordings.
  Bundled Croatian recordings can guide each zone, halfway, the last ten seconds and the finish.
  The first zone is named in the start line. Missing recordings are skipped. While a line plays,
  other apps' audio ducks. At bedtime (18:00–03:59, as BRAVO), timer guidance uses calmer
  recordings, darker chimes and lower volume. BRAVO uses the bedtime rules
  below. Audio plays on media volume like a game: it respects Do Not Disturb and muted media, not
  the ringer's silent or vibrate mode (owner, 2026-12-04). Pausing stops playback.
- **Reward slots**: morning = 04:00–13:59, evening = 14:00–03:59 (local). The first completed
  session in each slot per day earns 4 × 25 = 100. Further sessions in the same slot are
  recorded (count for calendar) but earn 0 and the end chip shows "+0" with Brushy message
  "Super! Zubiće za ovo pranje već imaš." (Keeps ≈ 200/day max from brushing, research
  Table 3.)
- After the last zone in either mode, BRAVO opens straight away: the finish cue, then Brushy's BRAVO
  line. The app gives no advice on spitting or rinsing after brushing until a dentist has confirmed
  it (owner, 2026-12-06).
- Every completed session ends on one BRAVO screen: today's Danas slots, the streak, the Zubići
  earned and what comes next, with one button. Before 14:00: "Super jutro! Vidimo se večeras 🌙"
  → NASTAVI → Dom. 14:00–17:59: "Vidimo se sutra ujutro" → NASTAVI → Dom. From 18:00 to 03:59:
  "Laku noć, <ime>! Zubi blistaju ✨" and “Do jutra samo voda.” → LAKU NOĆ → a dark sleep screen
  without navigation. Any tap or back closes the app. If the parent turns off "Zatvaranje aplikacije nakon večernjeg pranja",
  the evening BRAVO leads back to Dom. The switch is on by default. Diploma, golden Brushy and
  LevelUp come between BRAVO and the ending.

### Reward feedback

- Every completed brushing celebrates on BRAVO, including repeat sessions that earn no Zubići.
  Brushy cheers, brand-colour confetti bursts, the earned amount counts up, Brushy's three-note
  motif (E G C) plays, and a short haptic pattern plays. Milestones play the motif as a fanfare; the
  bedtime finish plays it slowly, and the sleep screen turns it upside down before "Laku noć". A new personal streak record, streak day 7/14/30/66, a journey
  stop, a level or form unlock, the diploma, and a completed quiz level or Pitanje dana get
  stronger feedback. A correct answer, purchase or equip gets a small sparkle and light tick.
- Feedback is deterministic and does not change Zubići awards. The BEDTIME ending uses shorter,
  softer feedback even if automatic closing is off. Audio follows the parent’s sound switch (Zvukovi,
  which covers every app sound), Do Not Disturb and media volume. Quiz answers, purchase and equip have
  short sounds of their own, and so do coins counting up (a tick climbing the scale, a clink on landing;
  at bedtime only the clink; after a quiz the jingle plays alone and the coins are heard landing in the
  Zubići chip of the next screen, which pops and counts up), a Laboratorij result (a bright chord for a good score, a soft "hmm" for a
  bad one) and claiming a weekly task. Taps and tabs are felt, never heard, except poking Brushy
  (the home avatar and Moj Brushy), which boops; in Moj Brushy quick pokes boop higher and the fifth
  makes him giggle. Quickly repeated sounds (coin ticks, boops) vary slightly each time. All sounds
  share one loudness, tuned for phone speakers, and play quieter at bedtime. Haptics follow the device touch-feedback setting and the
  parent’s vibration switch. At bedtime, vibrations are softer and count-up ticks are silent.
  Reduced motion removes haptic ramps and keeps the final reward beat.
- Feedback ends within three seconds. A tap skips it and the continue button is always available.
  The system’s remove-animations setting shows the final visuals and amount immediately.

## 4. Streak (Niz)

- A **streak day** = a calendar day with ≥ 1 completed session, or a day that was repaired
  (paid or parent-approved). (Decision confirmed by the product owner.)
- Current streak = number of consecutive streak days ending today (if today is a streak day)
  or ending yesterday (if today isn't yet). Today never breaks the streak until it is over.
- Day boundary = local midnight in the device's current time zone. Store sessions as epoch
  millis + zone id; derive the local date once, in one place.
- **Broken**: Dom shows a card when a previous unacknowledged streak ended before yesterday.
  The card disappears after today’s first completed brushing or a successful repair. Brushing and
  reminders open the ready screen directly. After a break, BRAVO shows “Novi niz: 1 dan!”.
  - Paid repair appears only when exactly yesterday is missing. It costs 200 Zubići and is
    disabled when the balance is lower. The parent can still excuse days under the rule below.
- **Parent repair**: in the panel calendar the parent taps a red past day, then "Popravi niz"
  approves it (free). Max one parent repair per ISO week (prevents abuse via child).
  If "Popravi niz" is tapped with no selection: hint "Odaberite crveni dan u kalendaru."
- **Streak bonuses** (credited once per streak, when the day becomes a streak day):
  day 7 → +25, day 14 → +50, day 30 → +100; afterwards every 30th day +100 and every other
  7th day +25.
- Dom shows morning and evening brushing in “Danas”. The unfinished active slot offers “PERI
  SADA”, completed slots show their reward, and later slots show when to return. Before 04:00 the
  active evening is labeled “Sinoć”. “Ovaj tjedan” shows separate halves for each day’s morning and
  evening slots. A full green circle marks both slots and yellow marks a single completed slot.
- Research requires Memento for restore: implement a `StreakSnapshot` (immutable, captured at
  the end of each streak day) used by the repair service; the persisted source of truth is
  session history + repaired-day records, so the streak can always be recomputed.

## 5. Zubići economy (research Tables 2–4)

Append-only ledger; balance = SUM. Sources (reason codes):
`BRUSHING` (+25/quadrant on completion, max 2 rewarded sessions/day), `QUIZ` (+5 per newly
correct answer, see §7), `DAILY_QUIZ` (Pitanje dana: up to +15 once a day with partial
credit, e.g. +3 per right card in "Prijatelj ili neprijatelj?", owner 2026-12-06), `QUIZ_PERFECT` (+10 once per level), `WEEKLY_TASK` (+40 on claim),
`STREAK_BONUS`, `PURCHASE` (−price), `STREAK_REPAIR` (−200), `FIRST_DAY_GIFT` (0), `DENTIST_VISIT` (+150).
A parent confirms attendance on or after the scheduled visit date. Each visit date can earn
the reward once, with at least 90 days between awards. Confirmation records attendance only.
Balance can never go negative; purchase + ownership insert is one transaction.
On the profile’s creation day, the child may choose one free 500-Zubići cape (blue or green).
The gift grants ownership and equips the cape in one transaction. It can be claimed once per
profile and does not change the balance or lifetime earnings.

## 6. Weekly tasks (Tjedne misije)

- 3 tasks per ISO week: 2 brushing tasks (4–7) and 1 learning task (1–3), chosen
  deterministically by week number, reset Monday 00:00. Reward +40 each (≈ 120/week).
- Pool (name — description — target):
  1. Majstor kvizova — Završi 2 kviza. — 2 quiz levels completed
  2. Sveznalica — Riješi jedan kviz bez greške. — 1 perfect quiz
  3. Istraživač — Istraži 5 namirnica u Laboratoriju. — 5 distinct food lookups
  4. Četkač — Operi zube 10 puta. Broji se jednom ujutro i jednom navečer. — 10 rewarded brushing slots (morning/evening; at most 2 per day, repeats in the same slot don't count, so it can't be farmed)
  5. Ranoranilac — Operi zube ujutro 5 puta. — 5 morning sessions
  6. Noćna straža — Operi zube navečer 5 puta. — 5 evening sessions
  7. Jutro i večer — Tri dana operi zube i ujutro i navečer. — 3 days with both slots
- Row states: in progress (shows +40), completed → green border + "PREUZMI" (tap credits),
  claimed → grey + ✓. Tapping a row shows its description in a small bubble.
- Ring % = mean of min(progress/target, 1) over the 3 tasks, rounded.
- The weekly tasks card must always render (even on day 1).

## 7. Quizzes

- Chapters → levels → questions (Composite: progress % and Zubići earned are queryable on any
  node). Content is bundled JSON (`app/src/main/assets/content/quiz.json`).
- Levels unlock strictly in order; chapter N+1 unlocks when chapter N is fully completed.
- Each level = 5 questions, single-choice with 4 picture answers (2×2), one correct, a hint
  and an explanation shown when wrong.
- The question and all four answers fit on one screen at 360 dp wide and font scale 1.35.
  Scroll only when the content cannot fit. A hint opens on tap without moving the answers.
- Rewards: +5 per correct answer and +10 for 5/5, but only for **improvement over the best
  previous result** of that level (replays are allowed for practice and never pay twice).
- Feedback: correct → green card, small sparkle, "+5" pill, auto-advance 1.5 s. Wrong → correct card
  green, chosen red, red bottom sheet with explanation, "DALJE".
- Brushy idles during questions and nudges once after five seconds when an unopened hint is
  available. Brushy cheers on a correct answer, encourages after a wrong answer and gives a
  bigger cheer on the third consecutive correct answer in the session. Reactions are brief and
  preserve answer and advance timing. With system animations removed, poses and bubbles show
  without motion.
- End screen header text by score: 5 "Genijalno!", 3–4 "Odlično!", 0–2 "Probaj opet!";
  title "BRAVO!" for ≥ 3, "DOBAR POKUŠAJ!" for < 3.
- Pause shows “Pauza”. X asks before exiting. Confirming exit discards the current attempt.
- **Pitanje dana** card at the top of the quiz map: one challenge a day (about a minute), up to +15
  Zubići with partial credit, playable once a day (quitting early can be retried). Locked until the
  first level is solved. It doesn't count for weekly tasks or level results, and ends on the quiz end
  screen. Formats rotate by day (planned: slider estimate, pick all that apply, put in order); built so far:
  - **Prijatelj ili neprijatelj?** Five Laboratorij foods fixed for the day, only clear cases (score ≥ 7
    or ≤ 3), at least two of each. Swipe the card right (friend of teeth) or left (foe), or tap the
    PRIJATELJ / NEPRIJATELJ buttons. Each answer shows right or wrong and the food's Laboratorij
    comment, then DALJE. +3 per right card.
- Preview button "POČNI +N" where N = the max Zubići still obtainable on that level
  (35 on first try); for fully-earned levels it says "PONOVI".

### 7.1 Quiz stories (v1, owner 2026-12-07)

- Target content: 10 chapters × 5 levels × 5 questions. Each level has a short comic story by the
  owner's partner (plan: `docs/stories/CHAPTER_PLAN.md`, writer's guide: `docs/stories/AUTHORING_GUIDE.md`).
  v1 is not published until the stories are in.
- A level's story has an intro (before question 1), optional beats before any question, and an ending
  after the last answer, before the end screen. A level without a story plays as before.
- Panels are static 3:4 pictures assembled in the app from layers: background, character pose cut-outs,
  narration caption, speech bubbles (text is never drawn into the art). DALJE goes to the next panel.
  A panel can carry a recording that reads it aloud (follows the sound and Brushy-voice switches);
  an ear button next to DALJE plays it again, and is hidden when the voice is off.
- Story moments: **choice** (2 buttons; a wrong pick fades and gets a gentle reply, then the child picks
  again; two right options are a free decision) and **find** (tap 1–3 spots in the picture; they glow after
  two misses). They never pay Zubići, never count as answers, and never block. The ending is the same for
  any score.
- The first play of a level shows the whole story; a replay offers "Preskoči priču".
- Text limits per panel (checked by `StoryContentTest`): bubble ≤ 8 words, ≤ 2 bubbles, narration ≤ 20
  words, ≤ 3 characters; intro ≤ 5, beat ≤ 3, ending ≤ 4 panels.

## 8. Laboratorij

- ≥ 80 foods (`foods.json`), each: name, aliases, Zubi Score 0–10, properties (good/bad),
  short Brushy comment, icon and a picture category.
- Browsing: 7 picture tiles (Voće, Povrće, Slatkiši, Pića, Mliječno, Grickalice, Obroci) → a grid
  of that category's foods → result. System back and the result’s back pill return to the
  previous grid or search, keeping the category, search text and scroll position. In the grid,
  the back pill returns to the tiles and system back returns to Dom (§1). From age 9 a search
  field sits above the tiles (younger children browse by picture only).
- Search (owner, 2026-12-06): results appear while typing as picture tiles with the typed letters
  bold, best match first; the categories step aside until the text is cleared. Before typing, the
  focused field offers the last 3 foods looked up and "Probaj upisati:" examples. Case- and
  diacritic-insensitive ("cokolada" finds "Čokolada"), matches name and aliases. With no match,
  the foods within a typo or two are offered under "Možda tražiš:"; with nothing close, doctor
  Brushy "Hmm, tu hranu još ne poznajem. Probaj nešto drugo!". The keyboard's search key opens
  an exact match.
- A result opens with a 1.4 s lab scan (doctor Brushy's magnifier circles the food, "Analiziram…"),
  then the score pops in with the result sound and the comment and properties fade in. A tap
  skips it; with system animations off there is no scan.
- Zubi Score uses the approved [v2 nutrient formula](content/ZUBI_SCORE.md). Property pills are generated
  from the score components using §7 of that method. Brushy's comment reflects the score components.
- The result name and search result tiles can wrap to two lines and step down in size before ellipsis.
- Score colour: ≥ 5 green, ≤ 4 red. Property chip border: green = good, red = bad.
- Doctor Brushy: thumbs-up for score ≥ 5, worried/neutral pose for ≤ 4.
- "Jeste li znali?" — ≥ 30 facts (`facts.json`), random, changes on entry and on tap.
- Each distinct food viewed counts for the "Istraživač" weekly task.

## 9. Mascot & progression

- **Level** = f(lifetime earned Zubići, i.e. sum of positive ledger entries). Thresholds:
  L1 0 · L2 500 · L3 1 500 · L4 3 000 · L5 5 000 · L6 8 000 · L7 11 500 · L8 15 500
  (≈ 238/day → L8 around day 65, matching the 66-day habit window).
- **Golden Brushy** (`Brushy-Purchase-Version.webp`) is the final reward: unlocked permanently
  when the streak reaches **66 days**. Once unlocked it replaces the L8 art as the base form.
  (Decision confirmed by the product owner.)
- Level-up → celebration screen (Streak-screen layout): "NOVA RAZINA!", new Brushy, "Razina N",
  "NASTAVI".
- Emotional states (single resolver): HAPPY (standing, including after a streak break), EXCITED (rewards /
  celebrating), ENCOURAGING (quizzes / winking), DOCTOR (Laboratorij).
- Cosmetics are layered on the evolution art (Decorator; empty slot = Null object):
  order back→front: effect-back, base, cape recolour, belt, equipped brush, crown, effect-front. The equipped
  brush replaces the complete built-in brush.
  One item per category equipped at a time. Equipped items are visible on every child avatar,
  including the Dom circle, which fits the full outfit. When a standalone pose has no wearable
  layers, show the child’s equipped evolution form. Missing item art uses a visible item badge.

## 9a. Moj Brushy and Put od 66 dana

- **Moj Brushy** (5th tab, also the Dom avatar): Brushy as he is now with everything worn, the
  level and Zubići to the next form with its silhouette, the streak path to the golden Brushy
  (7/14/30 bonuses, 66), Put od 66 dana, the savings goal, the wardrobe and a button to the store.
  Order: Brushy and level, then the wardrobe with the savings goal and the store as the last tile
  of the item row (so a tap visibly dresses Brushy), then the streak path, then Put od 66 dana.
  Each 66-day card's rule sits behind a "?" (owner 2026-12-04).
- **Brushed day** = a calendar day with at least one completed session. Repaired days don't count.
  The total never goes down; missed days don't reset it (owner 2026-12-03).
- **Second act**: at 28 brushed days Brushy starts a trip across Croatia, one stop about every
  11 brushed days (Vukovar 28, Zagreb 39, Plitvička jezera 50, Pula 61, Split 72, Dubrovnik 83).
  Each stop is a postcard; BRAVO names a stop reached by today's first brushing. Stops award no
  Zubići. Each stop's postcard is bundled art `journey_<id>`; a stop without art shows a placeholder.
- **Diploma** at 66 brushed days: shown once after that BRAVO, then from Moj Brushy at any time.
  The golden Brushy stays tied to the 66-day streak (§9).
- **Čuvar osmijeha** (maintenance mode): after the diploma the parent can turn it on behind the
  PIN. It is never on by itself. Dom shows the evenings brushed this week. See §12 for reminders. Streak, rewards and the parent report are unchanged.

## 10. Store (Trgovina)

Catalogue agreed by the owner on 2026-12-07: classic items plus six themes (Gusari, Dino, Svemir,
Nindža, Navijač, Brushy). Prices are 200 / 500 / 1 000 / 2 000 only; no item is random, timed or
seasonal-only. 🎨 = new AI art worn on Brushy; everything else is drawn in code or exists already.

| Tab | Items (price) |
|---|---|
| Plaštevi | Plavi 200, Zeleni 200, Zvjezdani 500, Galaktički 1 000 · Gusarska zastava (black, tooth and two crossed brushes) 500, Dino plašt (stegosaur plates) 500, Nindža plašt (black, red stripe) 500, Kockasti plašt (red-white checks) 500 |
| Krune i kape | Cvijeće 200, Klasična kruna 500, Dijamantna kruna 2 000 · 🎨 Gusarski šešir 500, Ljuska jajeta 500, Antene 500, Nindža traka 500, Pehar 1 000, Vrtlog paste (toothpaste swirl) 500 |
| Četkice | Električna 200, Duga 1 000 · 🎨 Sablja 500, Kost 500, Raketa 1 000, Bambus 500, Kist 500 |
| Efekti (code particles) | Iskrice, Zlatnici, Dino tragovi (footprints, ferns), Planeti (orbiting), Latice trešnje, Navijački konfeti, Pjena — 200 each |
| Timer (code, on the countdown ring) | Potraga za blagom (ship → chest), Izlijeganje (egg cracks each 30 s, hatches), Let na Mjesec (rocket drops a stage each 30 s, lands), Bambus raste (a leaf each 30 s), Utakmica (goal at the end) — 1 000 each; Lov na plak (four plaque blobs wiped off the ring) 500 |
| Proslave (BRAVO confetti, code) | Zvjezdice 500, Srca 500, Mjehurići od paste 500, Zlatni pljusak (coins and gems) 1 000, Navijačke trakice (two-colour streamers) 1 000 |
| Okviri (Dom avatar, code) | Uže, Otisci, Portal, Bambus, Kockice, Zubići — 200 each |

- Defaults stay free and unlisted: the plain timer ring, the current BRAVO screen, no frame.
- Timer styles change only the countdown ring, never the middle of the timer (owner, 2026-12-07): the arc
  takes the theme, the dot that leads it becomes a small object, each 30-second quarter leaves a mark on
  the ring and the end of the ring shows a small payoff (a 4-beat story). Each style moves like the
  default ring (owner, 2026-12-07): the arc runs from a light to its full colour with the same light
  running along it, its details drift or twinkle, and the leading object glows and moves its own way
  (the ship rocks, the egg wobbles harder each quarter, the flame flickers, the leaf flutters, the
  ball rolls, the brush scrubs). With animations off or paused it holds still.
- Celebrations change only what the big reward confetti bursts are made of (BRAVO, quiz end, streak and
  level-up screens): same size and length as the default confetti (about a second), no scenes or large
  objects (owner, 2026-12-07). Small bursts (correct answer, purchase) keep the default confetti.
- **No combination may overwhelm** (owner, 2026-12-07). One loud thing at a time: while a reward burst
  plays, Brushy's effect waits; on the timer only the ring's dot moves. Effects are quiet background: about
  six small pieces, slow (one cycle in about 10 s), semi-transparent, at most one piece in front of Brushy
  and never over his face; planets stay small and behind him. A screenshot test renders the loudest outfit
  on BRAVO (`BravoCelebrationsScreenshotTest.loudestOutfitOnBravoStaysCalm`).
- Motion: effects, timers and celebrations move; reduced motion makes them still. Brushy stays static (§9).
- **Not sold, earned by brushed days** (§9a): Žuti pojas 7, Zeleni pojas 14, Plavi pojas 30,
  Zvjezdana aura 66 (a glow of 66 sparkles, code), Šampionski pojas 100. Belts are karate belts with a
  knot; the 100-day belt is a champion's title belt. Testers keep items bought earlier.
- Retired from sale: the old belts, Ledeni prah, Vatreni prsten, Rainbow aura, Vatreni plašt,
  Ledena kruna, Ledena and Vatrena četkica.
- Economy: everything costs ≈ 25 000 Zubići (232/day ≈ day 109, 125/day ≈ day 200). The longest wait
  for one item is 2 000 (9 / 16 / 29 days at 232 / 125 / 70 a day); every child can buy on day 1–3.

- Tap card → preview sheet with Brushy wearing it → "KUPI (price 🦷)". Not enough → disabled
  grey "KUPI" + "Treba ti još N 🦷". Owned card shows ✓ instead of price. An owned item's sheet
  offers "OBUCI ODMAH" (so a child sees a new purchase on Brushy at once) and links to Moj Brushy's
  wardrobe, where taking off and swapping happen (owner, 2026-12-06).
- "ŽELIM OVO" in the sheet sets the one savings goal ("Štedim za…"). Moj Brushy and a thin line
  under the Dom header show its progress. A bought goal ends by itself.

## 11. Parental panel

- **Pregled:** current ISO-week summary. One completed morning and evening slot per calendar day
  count toward the 14-slot goal. Compare the same weekdays of the previous week. Show the average
  duration of completed sessions and count interruptions. Tapping a calendar day through today
  shows completed and interrupted sessions and selects it for repair if eligible.
- Calendar (current month, chevrons to previous months back to profile creation): ring green
  ≥ 2 completed sessions, yellow 1, red 0 (past days only), repaired days red ring + small ✓.
- Parent repair (see §4).
- **Postavke:** edit the child profile using §2.3 validation while preserving progress and creation
  date. Duration 2/3 min, 24-hour reminder times, blocked-notification notice with Android notification
  settings, and Promijeni PIN. Brushing sound and Brushy voice are separate settings, both on by
  default. Turning sound off mutes all timer audio and preserves the voice preference. Turning voice
  off keeps the chimes. Vibrations are on by default and have a switch next to the sound switch.
  Morning and evening reminders have independent switches, both on by default. The Pro pranje switch (§3) sits next to the duration setting. Parents can set or
  remove the next dentist check-up date and confirm attendance. The evening closing switch is on by
  default (§3). Čuvar osmijeha is available after the diploma and is off by default (§9a).
- **Za stomatologa** in Pregled shows completed sessions, the morning/evening split, their average
  duration and interruptions over the last 28 calendar days including today. It stays in the
  PIN-protected, screenshot-blocked panel. The child Dom screen offers a five-page picture story
  from seven days before the scheduled visit through the visit date.
- **Privatnost:** "Spremljeni podaci": a "nothing leaves the device" summary on top, then seven
  collapsed category cards (Dijete, Pranje zubi, Zubići i Trgovina, Kvizovi i Laboratorij, Postavke,
  Stomatolog, Roditeljska zaštita; each with icon, one-line purpose and a count where one exists) that
  expand to the exact stored items (profile, activity and reward records, progression flags, all
  preferences, PIN protection data), and a way back to "Obriši sve podatke". "Uvjeti korištenja" and
  "Politika privatnosti" open their respective in-app documents.
- "Obriši sve podatke": two confirmations (second requires typing/entering
  the PIN) → wipe Room + DataStore + cancel alarms → restart at Welcome.
- Access via PIN gate every time the panel is opened (session ends when leaving the panel).
  Forgot-PIN help explains that clearing app data in Android settings also irreversibly erases progress.
- **Kako pomoći** and **Hitni slučajevi** are offline pages within the unlocked panel, each with
  its sources and review date. Kako pomoći adapts advice to age based on birth year and includes the
  fluoride label check ("Koja pasta?"). Hitni slučajevi covers a knocked-out permanent tooth and
  warning signs, with escalation to a dentist or emergency services.

## 12. Reminders

- Morning and evening local notifications at the parent's times; channel "Podsjetnici".
- An independently switchable dentist reminder uses the same channel at 18:00 local time
  three days before the visit, when the date was set before that time. Tap opens the app.
- Skip a brushing reminder if a completed session already exists in that slot today.
- In Čuvar osmijeha (§9a), only the evening reminder is sent if its switch is on. The other
  reminders pause while the mode is active. Their settings are preserved.
- Re-schedule on boot, time change, time-zone change and after settings change.
- Copy: morning "Dobro jutro! ☀️ Vrijeme je za jutarnje pranje zuba s Brushyjem." / evening
  "Prije spavanja još jedna misija! 🌙 Operi zube s Brushyjem." Tap → brushing ready screen.
- Use inexact-window alarms when exact alarms aren't permitted (no SCHEDULE_EXACT_ALARM
  requirement for Play policy).

## 13. Quality bar

- Pixel-faithful to the images (verify with screenshot tests vs. `/images`).
- Domain logic (streak, ledger, rewards, tasks, levels, quiz scoring, timer engine) fully unit
  tested with an injectable `Clock`, incl. midnight, DST, week boundary, double brushing,
  repair after repair, time-zone change.
- No crashes on rotation (portrait-locked anyway), process death during the timer, or empty DB.
- Portrait only. minSdk 26, target/compile 35.
