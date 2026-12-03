# Brushy structure audit (2026-12-02)

This is an audit only. No app code was changed. It is the second audit: `UX_AUDIT.md` covered individual
screens, and all of its A, B and C1–C13 items are built. This one looks at **structure**: the information
architecture, the core loop, the flows, consistency, the parent area and growth with age. The Figma was
only a direction, so the proposals here are free to change it.

Device: OPPO CPH2339 (`F6IFORRCKVRK9D6X`), current build as installed. The existing profile was used
(Mia, streak 1, 235 Zubići, one brushing today). The font scale was left at the phone's setting (1.15).
Walked: dashboard, avatar and chip taps, quiz map, shop, Laboratorij, timer and its quit dialog, the parent
gate and the parental panel (uiautomator dump only, because FLAG_SECURE makes the screenshots black).
Celebration, streak-broken and onboarding flows were judged from the code and the first audit's walk.

Each proposal gives the problem and its evidence, the proposal, the impact (C = child, P = parent),
the effort (S/M/L) and its dependencies. The list is ranked by impact. **★ marks the 5 to do first.**

---

## Summary: the structural diagnosis

Brushy's parts work well one at a time, but they don't add up to a loop that a 7-year-old can see.
1. **The app never tells the child the real goal: twice a day.** The streak, the week strip and the
   dashboard are satisfied by one brushing a day. Only the parent calendar (green ≥ 2) and the
   hidden reward slots know about morning and evening.
2. **After brushing, the child is dropped on the dashboard** with no "done for now, see you tonight".
   In the evening the app invites more screen time right before bed.
3. **Long-term progress is invisible.** The Brushy level (8 forms) and the 66-day Golden Brushy, which
   are the spine of the economy, appear only on a level-up screen. There is no place to see them.
4. **Navigation has no Home, and the parent's padlock takes a child tab.** Tab screens use an X to get
   home, and the selected tab has no visual state.
5. **The parent area is a calendar plus settings.** It doesn't answer the parent's real questions:
   is it twice a day, is it 2 minutes, is it getting better, and do the reminders even work?

---

## Proposals (ranked by impact)

### ★ S1. A "Danas" card: make morning and evening visible, and give the dashboard one primary action

**Problem.** The dashboard (`feature/dashboard/DashboardScreen.kt:116-139`) is a week strip plus weekly tasks.
Nothing says whether today's morning or evening brushing is done, and nothing on the screen itself says
"brush now". The only CTA is the nav button. A day is "done ✓" after **one** brushing
(PRODUCT_SPEC §4, `WeekStrip`), while the parent calendar calls the same day yellow (1) and only ≥ 2 green
(§11). Rewards already work in two slots (§3: 04:00–13:59 / 14:00–03:59). The child-facing model teaches
"once a day is enough", which is the opposite of the health goal. On the device, Wednesday shows a full ✓
after one brushing.

**Proposal.** Add a card at the top of the dashboard, above "Tjedni niz", with two halves, each in one of three states:

```
┌──────────────────────────────────────┐
│  DANAS                               │
│ ┌───────────────┐ ┌────────────────┐ │
│ │ ☀️  JUTRO      │ │ 🌙  VEČER       │ │
│ │     ✓ +100    │ │  [ PERI SADA ] │ │   ← current open slot = the primary button
│ └───────────────┘ └────────────────┘ │
└──────────────────────────────────────┘
```
- The current slot not done: a big yellow "PERI SADA" (same action as the nav button).
- Done: ✓ and the amount earned. A future slot: dimmed, with "večeras" or "sutra ujutro".
- Week strip circles get two halves (☀️ top half, 🌙 bottom half), so a full circle = a perfect day. The streak
  rule stays at ≥ 1 per day (forgiving). Only the visual changes, and it matches the parent's green/yellow.

**Impact.** C: one obvious thing to do on every visit, and a "second brushing" goal that the child can see.
P: the app teaches what the parent cares about, and it matches the calendar colours.
**Effort.** M (UI plus a `todaySlots` flow from `BrushingRepository`; the slot logic already exists).
**Deps.** None. It pairs with S2.

### ★ S2. Close the loop after brushing: one celebration, "see you tonight", and a calm bedtime ending

**Problem.** The chain is TimerEnd (auto 2.5 s) → StreakExtended (first brushing of the day only) →
[LevelUp] → Dashboard (`navigation/BrushyNavHost.kt:202-219`). The second brushing of the day goes straight
from TimerEnd to the dashboard, so the evening, the most important brushing, gets the least ceremony.
None of the screens says what comes next. After evening brushing the child lands on the dashboard with the
Kviz/Lab/Trgovina tabs one tap away, which means screen time right before bed. A parent will notice this,
and it works against the habit.

**Proposal.**
- Merge TimerEnd and StreakExtended into one "BRAVO" screen that always shows the Danas card from S1 with the
  slot just filled, the streak and the Zubići (LevelUp stays a separate, rarer moment).
- End with time-aware copy and one button:
  - Morning: "Super jutro! Vidimo se večeras 🌙" → [NASTAVI] → Dashboard.
  - Evening: "Laku noć, Mia! Zubi blistaju ✨" → [LAKU NOĆ] → a calm sleep screen: dark, Brushy asleep,
    no nav bar. The next tap closes the app (`finish()`).
```
  ┌────────────────────────┐        ┌────────────────────────┐
  │        BRAVO!          │        │      (dark blue)       │
  │   [☀️ ✓] [🌙 ✓]        │  ───►  │    💤 Brushy spava     │
  │   ⚡ 4 dana   🦷 +100   │        │  Laku noć, Mia!        │
  │ Laku noć, Mia! ✨      │        │  Vidimo se ujutro ☀️   │
  │     [ LAKU NOĆ ]       │        │                        │
  └────────────────────────┘        └────────────────────────┘
```
- An optional parent switch, "Nakon večernjeg pranja zatvori aplikaciju" (on by default).

**Impact.** C: every brushing feels complete, and the next step is named. P: the app ends bedtime
screen time instead of extending it. This is a strong trust signal for parents and fits Designed for
Families well.
**Effort.** M. **Deps.** S1 (the shared Danas component). The parent switch depends on S9.

### ★ S3. Navigation: a real Home tab, the parent entry out of the child bar, and a visible selected state

**Problem.**
- The bottom nav is Lab | Kviz | PERI! | Trgovina | Roditelj (`core/ui/components/Bars.kt:138-145`). There is
  no Home. To get to the dashboard the child has to find the grey X top-left (`ChildTopBar`, `Bars.kt:60`)
  or press system back. Tabs plus a close button are two conflicting models: tabs say "peers", X says
  "this is a modal".
- The selected tab has **no visual state**, only `semantics.selected` (`Bars.kt:188`). On the quiz map and
  in the shop the bar looks identical to the dashboard's (verified on the device).
- "Roditelj" takes one of four child slots. A curious 7-year-old taps the padlock and gets a PIN pad with
  adult copy ("PIN sprječava neovlašten pristup postavkama"), which is a dead end.

**Proposal.**
```
Now:     [Lab] [Kviz] (PERI!) [Trgovina] [Roditelj]     + X on every tab screen
Propose: [Dom] [Kviz] (PERI!) [Lab]      [Brushy]       no X on tab screens
           ▲ selected: filled pill behind the icon + bold label
```
- **Dom** = the dashboard. **Brushy** = S5 (the wardrobe and progress hub, with the shop inside it).
- The parent entry moves to a quiet text row at the end of the dashboard scroll ("🔒 Za roditelje") and
  to the gate. Parents look for it, children ignore it. The PIN gate itself is unchanged. Add a
  child-facing line on the gate ("Ovo je za roditelje. Vrati se na 🏠") with a big Home button.
- System back from any tab goes to Dom (the current `navigateTab` popUpTo already does this). Back on Dom exits.

**Impact.** C: a home they can always find, the current place always shown, and no dead-end padlock.
P: unchanged security, one more scroll to reach the panel.
**Effort.** M (Bars + nav host + removing X from 3 screens; update the nav tests).
**Deps.** The "Brushy" tab needs S5. Until then keep "Trgovina" in that slot.

### ★ S4. Parent report: "Ovaj tjedan" above the calendar

**Problem.** The "Analitika" section is only a month calendar with coloured rings
(`feature/parent/ParentScreens.kt:244-268`). The data to answer real parent questions is already stored
(start, end, duration, slot, abandoned sessions; `stored_sessions` lists them). None of it is shown.
Abandoned sessions are recorded "not shown to child" (§3), and they aren't shown to the parent either.

**Proposal.** A summary card before the calendar, with three plain sentences and a comparison:
```
┌ Ovaj tjedan ─────────────────────────────┐
│ Pranja: 9 od 14        ▲ 2 više nego prošli│
│ ☀️ Jutro 3/7   🌙 Večer 6/7                │
│ Prosječno trajanje: 2:00 · prekinuto: 1    │
│ Savjet: jutarnje pranje se najčešće        │
│ preskače. Probajte podsjetnik u 07:30.     │
└───────────────────────────────────────────┘
[ kalendar … ]  (tap a day → list: 07:42 ☀️ 2:00 ✓ · 20:15 🌙 0:40 prekinuto)
```
- The tip is a simple rule (whichever slot is weaker), not profiling. It is all local, with no export and no network.
- The day tap shows that day's sessions in a sheet. It keeps today's red-day selection for repair.

**Impact.** P: answers "twice a day? full 2 minutes? better or worse?" in 5 seconds, which is the reason a
parent opens the panel. C: indirect, because parents can praise specifics ("you did all your evenings!").
**Effort.** M (a DAO aggregate query + a card + a day sheet; behind `ParentSettingsProxy` like `calendar`).
**Deps.** None. S9 puts it in its final place.

### ★ S5. "Moj Brushy": make long-term progress and the wardrobe visible

**Problem.** The Brushy level (L1–L8 by lifetime Zubići, §9) and the **66-day Golden Brushy** are the
long-term goals of the whole economy, but no child screen shows the level, the progress to the next form
or the 66-day path. `Razina` appears only in `feature/levelup/LevelUpScreen.kt`. The dashboard avatar and
streak chip don't respond to a tap (verified). The shop opens straight into a catalogue with no Brushy on
screen (`feature/shop/ShopScreen.kt:116`). What Brushy is wearing is only visible in the preview sheet.
Items cost up to 10 000 (≈ 42 days of saving), and nothing helps a 7-year-old save toward one.

**Proposal.** A "Brushy" screen (tab in S3, and also opened by tapping the dashboard avatar):
```
┌────────────────────────────────┐
│        [ Brushy, dressed ]     │
│   Razina 3  ▓▓▓▓▓▓░░░  1 120/1 500 │
│   Sljedeći oblik: [silhouette] │
│ ───────────────────────────── │
│  Put do Zlatnog Brushyja        │
│  ●──●──●──○────○─────────○ 🏆   │
│  7   14  30         66 dana     │
│ ───────────────────────────── │
│  Štedim za: Zvjezdani plašt     │
│  ▓▓▓▓░░░░░░  620 / 1500 🦷      │
│ ───────────────────────────── │
│  MOJA ODJEĆA   [owned items]    │
│  [ TRGOVINA → ]                 │
└────────────────────────────────┘
```
- "Štedim za…" is set by tapping "Želim ovo" in the shop sheet. The same bar shows as a thin line under the
  Zubići chip on Dom.
- Equip/unequip moves here (owned items). The shop becomes only for buying.
- The 66-day path shows the existing streak bonuses (7/14/30), so they stop being surprises.

**Impact.** C: a reason to come back on day 20 that isn't just "don't break the streak". It shows saving and
growth, and gives the avatar a purpose. P: the child can explain their own progress.
**Effort.** M–L (new screen; reuse `MascotRenderer`, `LevelRules`, `StreakCalculator`; savings goal = 1 DataStore key).
**Deps.** S3 for the tab slot (the avatar tap alone works without it).

---

### S6. Don't interrupt brushing with the streak-break screen

**Problem.** On every resume, a pending break navigates to the full-screen StreakBroken
(`navigation/BrushyNavHost.kt:91-106`). That includes a resume from a reminder notification, whose
intent is "brush now" (`:108-116`), so the child who came to brush sees "Ups, niz je stao!" first. System
back on StreakBroken pops without dismissing (`:182`, no BackHandler in `StreakScreens.kt:99`), so the
screen comes back on the next resume. That is a nag loop.

**Proposal.** Don't use a gate. Show the break as a dashboard card (top of Dom, above Danas):
"Niz je stao na 4 dana. Danas kreće novi! [Popravi utorak 200 🦷]". It goes away after today's first
brushing. Then the BRAVO screen says "Novi niz: 1 dan!". Never redirect while the Timer is the target.
If the full screen is kept, back must equal "Kreni ispočetka".

**Impact.** C: less guilt, no barrier between intent and brushing. P: fits the Families "no pressure"
guidance. **Effort.** S–M. **Deps.** S1 (card slot).

### S7. A "Spremni?" step before the timer starts

**Problem.** The timer starts counting the moment the screen opens (`feature/timer/TimerViewModel.kt:91-97`),
including from a notification tap. A child who taps "PERI!" in the living room or a reminder on a parent's
phone loses 10–30 s walking, finding the brush and putting on toothpaste, and the first quadrant is short-changed.

**Proposal.** A 1-tap ready screen: Brushy holding a brush, "Četkica ✓  Pasta (zrno graška) ✓", one big
"KRENI!" button and a 3-2-1. It also teaches the pea-sized amount.
```
 [Brushy + 🪥]   Imaš četkicu i pastu?   [  KRENI!  ]
```
**Impact.** C: a full 2 minutes on teeth, a clear start ritual. P: correct toothpaste dose taught.
**Effort.** S. **Deps.** None.

### S8. Every week includes at least one brushing task

**Problem.** Tasks rotate through the 7-task pool by 3 each week (`domain/tasks/WeeklyTasks.kt:65-70`). The
window [Majstor kvizova, Sveznalica, Istraživač] contains **no brushing task**, so in that week 120 Zubići
reward screen activities and nothing rewards brushing. This week has 2 non-brushing tasks out of 3.

**Proposal.** Pick 2 from the brushing pool (Četkač, Ranoranilac, Noćna straža, Jutro i večer) and 1 from the
learning pool (quiz/lab) each week, still deterministic by week number. Update PRODUCT_SPEC §6.
**Impact.** C: the weekly goals point at the habit. P: rewards match the purpose of the app.
**Effort.** S (generator + unit test). **Deps.** None.

### S9. Parent panel information architecture: Pregled · Postavke · Privatnost

**Problem.** One long scroll mixes report, repair, controls and legal (`ParentScreens.kt:244-283`). Missing pieces:
- There is no way to **edit the child's name or birth year**. The only option is to delete everything.
- Reminders can't be turned off (for example on weekends at grandma's), only re-timed.
- **No warning when notifications are blocked.** `NotificationHelper.kt:31` silently skips. A parent who
  tapped "Ne sada" in onboarding thinks reminders are on.
- **There is no "forgot PIN?" path.** The gate gives no hint, and the parent is stuck.

**Proposal.**
```
Roditeljski panel
 ├─ Pregled      S4 summary · kalendar · popravi dan
 ├─ Postavke     Dijete (ime, godina) · trajanje 2/3 min ·
 │               ☀️ podsjetnik [on] 08:00 · 🌙 podsjetnik [on] 20:00 ·
 │               ⚠ "Obavijesti su isključene" → [Otvori postavke] (system app-notification settings intent)
 │               · S2 switch · Promijeni PIN
 └─ Privatnost   Spremljeni podaci · Politika · Obriši sve
```
"Zaboravili ste PIN?" on the gate explains, with no bypass, that the only reset is to delete the app's data
in the phone settings, and that this erases progress. This does **not** weaken the gate.
**Impact.** P: reminders that actually work and fixable typos. C: reminders arrive.
**Effort.** M. **Deps.** S4. The S2 switch.

### S10. Grow with the child: a "Pro" brushing mode for 9–11

**Problem.** Age is used in one place: young chapters first in the quiz (`domain/model/ProfileRules.kt:22`).
The timer is the same 4 quadrants for a 7-year-old and an 11-year-old. By 10–11, "upper right for 30 s" is
babyish, and it doesn't teach the inner and chewing surfaces, where older children miss most.

**Proposal.** Unlock "Pro pranje" at Brushy level 4 or by a parent toggle (default on for age ≥ 9). It keeps
the same 2/3 min split into 8 zones (outer / inner per quadrant) + a 10 s chewing-surfaces and tongue finish,
with smaller per-zone rewards that add up to the same 100. Copy and visuals stay; only the teeth illustration
highlight and the zone titles change. For 7–8 keep 4 quadrants and add an optional parent hint "Pomozite
djetetu do 8. godine" (S15).
```
 GORNJI DESNI · VANI  →  GORNJI DESNI · UNUTRA  → …  → ŽVAČNE PLOHE + JEZIK
```
**Impact.** C: older kids get a "grown-up" mode that keeps them in the app past the novelty. P: better
technique. **Effort.** L (new art states for inner surfaces, engine segments, tests). **Deps.** S5 (level unlock
display). PRODUCT_SPEC §3 change.

### S11. Quiz longevity: a short daily review after the 16 levels run out

**Problem.** The content is 4 chapters × 4 levels × 5 questions (`assets/content/quiz.json`). A keen child finishes
in about two weeks, after which the quiz pays nothing (replays never pay twice, §7). The quiz tab then becomes
a dead feature, and "Majstor kvizova" or "Sveznalica" weeks become replay chores.

**Proposal.** A "Pitanje dana" node at the top of the quiz map: 3 random questions from completed levels,
+5 each once per day. It doubles as spaced repetition. Older children (≥ 9) get the questions without the hint button.
**Impact.** C: a daily 1-minute reason to open the quiz. P: knowledge retained, not just seen once.
**Effort.** M. **Deps.** Economy check (≈ +15/day, still under the brushing income).

### S12. Laboratorij for early readers: browse by picture category

**Problem.** The Lab depends on typing (`feature/lab/LabScreen.kt`). A 7-year-old can't spell "jogurt" or
"čips", and there are only 3 quick buttons for 108 foods. Foods have no category field (`foods.json`
keys: id, name, aliases, score, icon, properties, comment, source).

**Proposal.** Replace "BRZA PRETRAGA" with 6 picture tiles (Voće, Povrće, Slatkiši, Pića, Mliječno, Grickalice)
→ a grid of food icons → result. Keep typed search below for 9+.
```
[🍎 Voće] [🥕 Povrće] [🍬 Slatkiši]
[🧃 Pića] [🥛 Mliječno] [🥨 Grickalice]
        UTIPKAJ HRANU [________]
```
**Impact.** C: the Lab becomes usable without reading or spelling, and the Istraživač task becomes doable for 7-year-olds.
**Effort.** M (add `category` to 108 foods + content test + grid). **Deps.** None.

### S13. First run after the tutorial: a handoff to the child and a first goal that fits the time of day

**Problem.** The parent finishes onboarding (notifications, `OnboardingScreens.kt:466`) and is dropped
straight into a tutorial that speaks to the child ("Bok! Ja sam Brushy…", `TutorialOverlay.kt:82-89`),
still holding the phone. The child's name, which was just entered, is never used in child UI. The tutorial ends
with "Pritisni četkicu", even at 15:00 when the evening slot opens in hours, or at 21:30 after
the child has already brushed.

**Proposal.**
1. A handoff screen after notifications: "Sve je spremno! Dajte mobitel Miji 👋" [Mia je tu].
2. The tutorial greets by name ("Bok, Mia!"). Merge steps 1 and 5 (both on the avatar) so it stays at 6.
3. The last step depends on the time: an open slot not yet done → "Operimo zube sada!". Otherwise →
   "Vidimo se večeras/ujutro! Do tada istraži Kviz 🧠".
4. A first-day gift (owner decision): pick one free 500 cape. It gives ownership on day 1, while the first
   purchase otherwise needs 3 days.

**Impact.** C: personal, the right first action at any time of day. P: a clear moment to hand over.
**Effort.** S (1–3), S (4). **Deps.** Owner decision for the gift (economy §5).

### S14. One chrome for all child screens

**Problem.** The patterns disagree:
- The ⚡ streak chip exists only on the dashboard. The Zubići chip opens the shop on Dom and Kviz, but not in the
  Lab (`BrushyNavHost.kt:222` doesn't pass `onOpenShop`) or the shop.
- X means three things: "go home" on tabs, "quit with confirm" on the timer, "pause" in the quiz.
- Celebration screens differ: auto-advance on TimerEnd, a button on the others.

**Proposal.** Child tab screens share one header: ⚡ chip (tap → the Brushy screen's streak path) and 🦷 chip
(tap → shop, or the savings goal). Tabs have no X (S3). Full-screen activities (timer, quiz) keep an X that
always asks first. Every celebration has exactly one button and no auto-advance (keep the tap-anywhere).
**Impact.** C: learn once, works everywhere. **Effort.** S–M. **Deps.** S3, S5.

### S15. "Kako pomoći" for parents (offline, age-aware)

**Problem.** Parents get controls but no guidance. For 7–8 year olds, the main factor in brushing quality is
an adult checking or finishing the job, which the app never mentions.

**Proposal.** A short static page in the panel, chosen by age: 7–8 "Pomozite ili provjerite večernje pranje",
fluoride paste in a pea-sized amount, "ispljuni, ne ispiri", a dentist visit every 6 months, how to praise
the streak without pressure. A second optional, parent-only switch, "Večernje pranje zajedno", adds a "Roditelj je
provjerio ✓" tap at the end (no reward change).
**Impact.** P: real help, and trust. C: better-brushed teeth. **Effort.** S (content) / M (with the switch).
**Deps.** S9. Content review by a dental source.

### S16. Redundancy to trim

- "Tjedni niz" card and the ⚡ chip both express the streak. With S1's half-circles the card becomes "Ovaj
  tjedan" (slots), and ⚡ remains the streak number.
- The tutorial shows the avatar twice (steps 1 and 5). Merge as in S13.
- Tutorial step 3 promises "osvoji nagradu" while each task already shows "+40". Say "+40 🦷 za svaki".
**Effort.** S. **Deps.** S1, S13.

---

## Ranked list (answer with e.g. "do S1, S2, S4")

| Rank | # | Proposal | Effort | Child | Parent |
|---|---|---|---|---|---|
| 1 ★ | S1 | "Danas" card: ☀️/🌙 slots, one primary action, half-circle week | M | high | high |
| 2 ★ | S2 | One celebration + "see you tonight" + calm bedtime ending | M | high | high |
| 3 ★ | S3 | Home tab, parent entry out of the child bar, visible selected tab | M | high | med |
| 4 ★ | S4 | Parent "Ovaj tjedan" report + day detail | M | low | high |
| 5 ★ | S5 | "Moj Brushy": level, next form, 66-day path, wardrobe, savings goal | M–L | high | med |
| 6 | S6 | Streak break as a card, never a gate over brushing | S–M | med | med |
| 7 | S7 | "Spremni?" step before the timer | S | med | med |
| 8 | S8 | ≥ 1 brushing task every week (2 brushing + 1 learning) | S | med | med |
| 9 | S9 | Parent panel IA, edit child, reminder on/off, blocked-notification warning, forgot-PIN text | M | low | high |
| 10 | S10 | "Pro pranje" 8 zones for 9–11 | L | high (9–11) | med |
| 11 | S11 | "Pitanje dana" quiz review | M | med | low |
| 12 | S12 | Lab picture categories | M | med (7–8) | low |
| 13 | S13 | Handoff screen, name, time-aware last tutorial step, first-day gift | S | med | med |
| 14 | S14 | One child chrome (chips, X meaning, celebrations) | S–M | med | low |
| 15 | S15 | "Kako pomoći" parent guidance | S–M | low | med |
| 16 | S16 | Trim redundancy | S | low | low |

Quick wins that are cheap and independent: S7, S8, S13 (1–3), and the forgot-PIN and blocked-notification
parts of S9.

## Verification

- Device `F6IFORRCKVRK9D6X`, current build, existing profile (no onboarding needed). The font scale was not changed.
- Screens: dashboard (screenshot + dump; avatar and ⚡ chip taps give no response), quiz map, shop, Laboratorij,
  timer (started, quit via X → "Prekini", one abandoned session recorded), parent gate and panel (dump, PIN 1234).
  The app was left on the dashboard.
- Code read for the flows not triggered on the device: `navigation/BrushyNavHost.kt`, `ParentGuard.kt`,
  tutorial, timer VM, streak screens, weekly task generator, parent screens and VMs.
- No tests run: this is an audit only, and no code changed.
