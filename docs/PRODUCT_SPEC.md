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
             ─► (request POST_NOTIFICATIONS) ─► Dashboard + Tutorial(6 steps, once)
later launches ─► [StreakBroken if applicable] ─► Dashboard
Dashboard ─ bottom nav ─► Laboratorij | Kvizovi | Timer | Trgovina | ParentPinGate ─► ParentPanel
Timer ─► TimerEnd ─► [StreakExtended if first completed session today] ─► [LevelUp] ─► Dashboard
Quiz map ─► level preview ─► QuizSession ─► QuizEnd ─► [LevelUp] ─► Quiz map
Notification tap ─► Timer
```
X on Laboratorij/Kvizovi/Trgovina returns to Dashboard. System back behaves the same.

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
- Terms checkbox required. Then request notification permission (Android 13+) with a short
  parent-facing explanation, then schedule reminders (defaults 08:00 / 20:00).
- Birth year drives quiz difficulty: age ≤ 8 → chapters flagged `young` first; otherwise normal
  order. (Content is suitable for all 7–11; this only affects ordering/wording variants if present.)

## 3. Brushing timer

- Duration 2 min (default) or 3 min (parent setting). 4 quadrants, equal length (30 s / 45 s),
  order: **GORNJI DESNI → GORNJI LIJEVI → DONJI DESNI → DONJI LIJEVI** (research order).
- Each finished quadrant: +25 shown in the top chip (pending), sparkle animation, haptic tick.
- Zubići are **credited only when the whole session completes** (anti-farming). Quitting (X)
  asks "Sigurno želiš stati? Još malo i zubi su čisti!" [NASTAVI PRANJE] [PREKINI]; quitting
  records an abandoned session (not shown to child, no rewards, no streak).
- App to background / screen off → auto-pause. Pause button toggles. Screen kept on.
- **Reward slots**: morning = 04:00–13:59, evening = 14:00–03:59 (local). The first completed
  session in each slot per day earns 4 × 25 = 100. Further sessions in the same slot are
  recorded (count for calendar) but earn 0 and the end chip shows "+0" with Brushy message
  "Super! Zubiće za ovo pranje već imaš." (Keeps ≈ 200/day max from brushing, research
  Table 3.)
- After TimerEnd: if this was the first completed session of the day → StreakExtended screen
  ("BLISTAVO!", new streak value, coins earned). Then LevelUp if the level changed.

## 4. Streak (Niz)

- A **streak day** = a calendar day with ≥ 1 completed session, or a day that was repaired
  (paid or parent-approved). (Decision confirmed by the product owner.)
- Current streak = number of consecutive streak days ending today (if today is a streak day)
  or ending yesterday (if today isn't yet). Today never breaks the streak until it is over.
- Day boundary = local midnight in the device's current time zone. Store sessions as epoch
  millis + zone id; derive the local date once, in one place.
- **Broken**: on app start/resume, if yesterday was not a streak day and the streak that ended
  before yesterday was > 0 and the child hasn't dismissed this break → show StreakBroken.
  - "Ups, niz je stao!" shows the previous streak length. "Popravi [dan] (200 🦷)" is secondary
    and appears only when exactly one day (yesterday) is missing. Costs 200,
    marks yesterday repaired, streak restored. Disabled with "Treba ti još N 🦷" if balance <200.
  - If ≥ 2 days are missing, the repair button is hidden (only parent can excuse days).
  - "Kreni ispočetka – danas je novi dan!" is the primary action and dismisses the break. The
    current streak shows 0 until the next completed brushing.
- **Parent repair**: in the panel calendar the parent taps a red past day, then "Popravi niz"
  approves it (free). Max one parent repair per ISO week (prevents abuse via child).
  If "Popravi niz" is tapped with no selection: hint "Odaberite crveni dan u kalendaru."
- **Streak bonuses** (credited once per streak, when the day becomes a streak day):
  day 7 → +25, day 14 → +50, day 30 → +100; afterwards every 30th day +100 and every other
  7th day +25.
- Header ⚡ chip shows current streak. Week strip on dashboard = Mon..Sun of the current week:
  done ✓ (streak day), missed — (past non-streak day), today/future empty, Sunday shows the
  treasure chest until it becomes a streak day.
- Research requires Memento for restore: implement a `StreakSnapshot` (immutable, captured at
  the end of each streak day) used by the repair service; the persisted source of truth is
  session history + repaired-day records, so the streak can always be recomputed.

## 5. Zubići economy (research Tables 2–4)

Append-only ledger; balance = SUM. Sources (reason codes):
`BRUSHING` (+25/quadrant on completion, max 2 rewarded sessions/day), `QUIZ` (+5 per newly
correct answer, see §7), `QUIZ_PERFECT` (+10 once per level), `WEEKLY_TASK` (+40 on claim),
`STREAK_BONUS`, `PURCHASE` (−price), `STREAK_REPAIR` (−200), `DENTIST_VISIT` (+150).
A parent confirms attendance on or after the scheduled visit date. Each visit date can earn
the reward once, with at least 90 days between awards. Confirmation records attendance only.
Balance can never go negative; purchase + ownership insert is one transaction.

## 6. Weekly tasks (Tjedne misije)

- 3 tasks per ISO week, chosen deterministically from the pool by week number (no repeats
  within a week), reset Monday 00:00. Reward +40 each (≈ 120/week).
- Pool (name — description — target):
  1. Majstor kvizova — Završi 2 kviza. — 2 quiz levels completed
  2. Sveznalica — Riješi jedan kviz bez greške. — 1 perfect quiz
  3. Istraživač — Istraži 5 namirnica u Laboratoriju. — 5 distinct food lookups
  4. Četkač — Operi zube 10 puta. Broji se jednom ujutro i jednom navečer. — 10 rewarded brushing slots (morning/evening; at most 2 per day, repeats in the same slot don't count, so it can't be farmed)
  5. Ranoranilac — Operi zube ujutro 5 puta. — 5 morning sessions
  6. Noćna straža — Operi zube navečer 5 puta. — 5 evening sessions
  7. Savršen dan — Tri dana operi zube i ujutro i navečer. — 3 days with both slots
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
- Rewards: +5 per correct answer and +10 for 5/5, but only for **improvement over the best
  previous result** of that level (replays are allowed for practice and never pay twice).
- Feedback: correct → green card, confetti, "+5" pill, auto-advance 1.5 s. Wrong → correct card
  green, chosen red, red bottom sheet with explanation, "DALJE".
- End screen header text by score: 5 "Genijalno!", 3–4 "Odlično!", 0–2 "Probaj opet!";
  title "BRAVO!!!" for ≥ 3, "DOBAR POKUŠAJ!" for < 3.
- Pause shows an overlay "Pauza" with [Nastavi] [Izađi]. X = quit without saving progress.
- Preview button "POČNI +N" where N = the max Zubići still obtainable on that level
  (35 on first try); for fully-earned levels it says "PONOVI".

## 8. Laboratorij

- ≥ 80 foods (`foods.json`), each: name, aliases, Zubi Score 0–10, properties (good/bad),
  short Brushy comment, icon. Quick search buttons: Čokolada, Jabuka, Sok.
- Search: case- and diacritic-insensitive ("cokolada" finds "Čokolada"), matches name and
  aliases; exact match → result; several matches → a list of pills to choose; none → doctor
  Brushy "Hmm, tu hranu još ne poznajem. Probaj nešto drugo!".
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
  order back→front: effect-back, base, cape recolour, belt, brush recolour, crown, effect-front.
  One item per category equipped at a time.

## 10. Store (Trgovina)

| Category | Common 500 | Rare 1 500 | Epic 4 000 | Legendary 10 000 |
|---|---|---|---|---|
| Efekti | Iskrice | Ledeni prah | Vatreni prsten | Rainbow aura |
| Pojasevi | Brončani | Srebrni | Zlatni | Dijamantni |
| Krune | Cvijeće | Klasična kruna | Ledena kruna | Dijamantna kruna |
| Plaštevi | Plavi, Zeleni | Zvjezdani | Vatreni | Galaktički |
| Četkice | Električna | Ledena | Vatrena | Rainbow |

- Tap card → preview sheet with Brushy wearing it → "KUPI (price 🦷)". Not enough → disabled
  grey "KUPI" + "Treba ti još N 🦷". Owned → "OPREMI" / "SKINI". Owned card shows ✓ instead of price.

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
  settings, and Promijeni PIN. Morning and evening reminders have independent switches, both on
  by default. Parents can set or remove the next dentist check-up date and confirm attendance.
- **Za stomatologa** in Pregled shows completed sessions, the morning/evening split, their average
  duration and interruptions over the last 28 calendar days including today. It stays in the
  PIN-protected, screenshot-blocked panel. The child dashboard offers a five-page picture story
  from seven days before the scheduled visit through the visit date.
- **Privatnost:** "Spremljeni podaci": plain list of exactly what is stored on the device
  (child name, birth year, brushing sessions count, quiz progress, Zubići, items, settings,
  scheduled dentist date and attendance confirmations) and the statement that nothing leaves the device. "Politika privatnosti": in-app text.
- "Obriši sve podatke": two confirmations (second requires typing/entering
  the PIN) → wipe Room + DataStore + cancel alarms → restart at Welcome.
- Access via PIN gate every time the panel is opened (session ends when leaving the panel).
  Forgot-PIN help explains that clearing app data in Android settings also irreversibly erases progress.
- **Kako pomoći** and **Hitno i pasta** are offline pages within the unlocked panel. The former
  adapts advice to age based on birth year. The latter covers a knocked-out permanent tooth,
  warning signs and the fluoride label check, with escalation to a dentist or emergency services.

## 12. Reminders

- Morning and evening local notifications at the parent's times; channel "Podsjetnici".
- An independently switchable dentist reminder uses the same channel at 18:00 local time
  three days before the visit, when the date was set before that time. Tap opens the app.
- Skip a brushing reminder if a completed session already exists in that slot today.
- Re-schedule on boot, time change, time-zone change and after settings change.
- Copy: morning "Dobro jutro! ☀️ Vrijeme je za jutarnje pranje zuba s Brushyjem." / evening
  "Prije spavanja još jedna misija! 🌙 Operi zube s Brushyjem." Tap → Timer.
- Use inexact-window alarms when exact alarms aren't permitted (no SCHEDULE_EXACT_ALARM
  requirement for Play policy).

## 13. Quality bar

- Pixel-faithful to the images (verify with screenshot tests vs. `/images`).
- Domain logic (streak, ledger, rewards, tasks, levels, quiz scoring, timer engine) fully unit
  tested with an injectable `Clock`, incl. midnight, DST, week boundary, double brushing,
  repair after repair, time-zone change.
- No crashes on rotation (portrait-locked anyway), process death during the timer, or empty DB.
- Portrait only. minSdk 26, target/compile 35.
