# Brushy UX audit (2026-12-02)

Audit only. No app code was changed. The built app is the reference design (the Figma mockups are no
longer binding), so every finding is judged on what works for a 7–11 year old.

Device: OPPO CPH2339 (ColorOS, Android 14), 360x806 dp, 3-button navigation, **font scale 1.35**.
Spot checks were also run at 1.0 and 2.0. Fresh install, onboarding as parent (PIN 1234, child "Mia", 2017).

Buckets: **A** = bug, **B** = polish (no redesign), **C** = redesign proposal (owner decides).
Section 2 is ordered as a task list: all A first, then B, each by severity, so it can be handed out as is.

---

## 1. Summary: the top 5 issues, ranked by impact on a child brushing successfully

1. **Onboarding can dead-end before the child ever brushes (A1).** If the parent goes back from
   "Dodajmo Vaše dijete!" to "Ponovite PIN", re-entering the PIN does nothing: no error, no navigation.
   The parent has to guess that they need to go back one more screen.
2. **The tutorial never shows the toothbrush button (C2).** None of the 6 steps points at the big
   centre button, which is the one action that matters. A 7-year-old finishes the tutorial knowing
   about streaks, tasks and Zubići, but not how to start brushing.
3. **The quiz screen overlaps itself on this phone, even at font scale 1.0 (A2, A3).** The faded X and pause
   buttons sit on top of the bottom answer cards. The X quits the level immediately, with no confirmation and no
   saving. The hint and "+5" pills sit under the system nav bar. At 2.0 the question text is cut off.
4. **The timer's guidance is weak at the moments that matter (B1–B3).** The quadrant highlight is a faint
   white rectangle, and the paused state only swaps an icon. The end screen auto-advances after 2.5 s,
   so a child can't read the "+0, already earned" sentence.
5. **Primary text contrast fails WCAG almost everywhere (C1).** White on yellow (`#FFC800`) is about 1.6:1,
   white on cyan (`#13D5F3`) about 1.8:1, and yellow on white about 1.5:1. That covers every main button
   ("Spremi profil", "NASTAVI", "PRETRAŽI", "POPRAVI NIZ", "KUPI"), the celebration titles and the "+40" rewards.

The known calendar jump in the parental panel (A9) is included with a concrete fix.

---

## 2. Findings (task list)

### A: bugs

| # | Sev | Screen | File:line | Problem (observed) | Fix |
|---|---|---|---|---|---|
| A1 | high | Onboarding PIN confirm | `feature/onboarding/OnboardingScreens.kt:211-214`, `OnboardingViewModel.kt:72-92`, `navigation/BrushyNavHost.kt:145-148` | Add child → Nazad → "Ponovite PIN" → 1234 does nothing (reproduced twice, no error shown). Only Nazad again to "Postavite PIN" and re-entering both PINs gets out. The stale `saved=true` in the shared VM races with `startPinConfirm()` on re-entry, and `confirmDigit` returns early while `saved` is true. | When navigating to AddChild, pop PinConfirm (`navigate(Route.AddChild) { popUpTo(Route.PinConfirm) { inclusive = true } }`) so Nazad from AddChild lands on PIN setup, which already resets via `startPinSetup()`. `setInitialPin` stays valid because `onboardingDone` is still false. Add a Robolectric nav test: AddChild → back → PIN setup → 1234/1234 → AddChild. |
| A2 | high | Quiz question | `feature/quiz/QuizSessionScreen.kt:120-168` | The bottom row of answer cards (y 1100–1405 px) sits under the X/pause buttons (1360–1480 px) at **1.0 and 1.35**. The hint pill and "+5" pill are drawn under the nav bar (1473–1586 px). At 2.0 the question is clipped after 4 lines, because the box is a fixed `height(241.dp)`. | Make the body column `verticalScroll` and give the question box `heightIn(min = …)` instead of a fixed 241 dp. Reserve bottom padding = 58 dp button + 2×18 dp + `navigationBars` inset, so cards and pills always end above the buttons. Move the hint and reward pills into the scrolling column. |
| A3 | high | Quiz question | `QuizSessionScreen.kt:102,165` | X quits immediately (`vm.quit(); onQuit()`) and loses the level's progress. With A2 it overlaps the "Sok"/bottom-left answer, so a fast tap on the answer can quit the quiz. | Route X to the existing `PauseOverlay` ("Nastavi"/"Izađi"), the same pattern as the timer's quit dialog. Add a Compose test: X → overlay shown, level not quit. |
| A4 | med | Quiz wrong answer | `assets/content/quiz.json:41` | `ch1_l1_q1` explanation is hard-coded: picking "Slatkiš" shows "…a ne **jabuku**!". It also says "pranje **zubi**", which should be "zuba". It is the only explanation (of 80) without `{chosen}`. | `"Za pranje zuba trebamo četkicu, a ne {chosen}!"`. Add a content test that every explanation containing "a ne" uses `{chosen}`. |
| A5 | med | Laboratorij result | `feature/lab/LabScreen.kt:266-314` | `Food.comment` (e.g. "Hrskava jabuka čisti zube dok je grickaš!") is never rendered. PRODUCT_SPEC §8 requires a short Brushy comment, and it is the only "why" a child gets. | Render `food.comment` in a `SpeechBubble` under the doctor Brushy / score row. |
| A6 | med | Laboratorij search | `feature/lab/LabViewModel.kt:51-59` | After a quick search (ČOKOLADA), "back to search" keeps "Čokolada" in the field. Typing "tortilja" produced "Čokoladatortilja" → not found. A child won't notice the leftover text. | `backToSearch()` clears `query` (or select-all on focus). Unit test in `LabViewModelTest`. |
| A7 | med | Laboratorij not found / list | `LabScreen.kt:138,178` | The "Hmm, tu hranu još ne poznajem…" bubble appears below the fold, hidden behind the toothbrush FAB and bottom bar. The child sees no reaction to "PRETRAŽI". | On outcome change, `scrollState.animateScrollTo(max)` or `BringIntoViewRequester` on the bubble/pill list. |
| A8 | med | Streak broken | `feature/streak/StreakViewModels.kt:26-27,43`, `StreakScreens.kt:141-143` | Observed 3 s after launch: "**0 DANA**" and an **empty** week pill, while today already had a completed session (the header showed 3 after repair). The UI renders the default `streak=0, week=emptyList()` before the flow emits, with no loading state. | Make `streak`/`week` nullable and keep the card/pill hidden (or skeleton) until the first emission. Show today's real value. Robolectric test with a delayed flow. |
| A9 | med | Parental panel (known) | `feature/parent/ParentScreens.kt:327`, `ParentViewModels.kt:113,199-200` | `days` starts as `emptyList()`, so the calendar card is ~0 dp tall and then grows by 4 rows (~170 dp) once loaded. Everything below ("Popravi niz", controls) jumps, and taps land on the wrong row. | Derive the row count from the month, not the data: `rows = ceil(month.lengthOfMonth() / 9.0)`. Render placeholder circles (or `Modifier.height(rows*32 + (rows-1)*17 + 26 dp)`) while `days` is empty. |
| A10 | med | Header chips (dashboard, quiz) | `core/ui/components/Bars.kt:94` (`DashboardHeader` row) | With a 4-digit balance at 1.35 the Zubići icon is squeezed under the avatar (dashboard). At 2.0 it shrinks to 4 dp (dump: `Zubići` 4x38 dp). The child loses the "this is Zubići" cue. | Give the icon a fixed, non-shrinking size and let the number take the remaining width with `softWrap=false` plus a font step-down (or cap that text's scale at ~1.3). |
| A11 | med | Clipped copy at 1.35 | `OnboardingScreens.kt:129`, `LabScreen.kt:148,159`, `QuizMapScreen.kt:177`, `DashboardScreen.kt` task row | "Tko koristi aplikaciju?" shows as "Tko koristi" (`maxLines=1`, no ellipsis). Lab shows "BRZA" (for BRZA PRETRAGA) and "ČOKOL". Chapter title shows "Napad Šećerne V…". At 2.0 task names show as "Sveznalic", "Ist…ivač". | Allow 2 lines for these headings, or step the font down (auto-size) before clipping. For the quick chips, let the label wrap or shrink to 12 sp minimum. |
| A12 | low | Quiz end | `feature/quiz/QuizEndScreen.kt:101` | At 1.35 the NASTAVI button touches the bottom of the result cards (0 dp gap) because `Spacer(weight(1f))` collapses. | Add a fixed `Spacer(height(24.dp))` alongside the weight, and make the column scroll if needed. |
| A13 | low | Dashboard scrolled | `feature/dashboard/DashboardScreen.kt:118` | When scrolled, the avatar circle and content draw under the transparent status bar, under the clock and icons. | Add a cyan status-bar scrim (`windowInsetsTopHeight(statusBars)` box drawn on top), or clip the scrolling content below the inset. |
| A14 | low | Tutorial step 1 | `feature/tutorial/TutorialOverlay.kt:83`, `res/values/strings_tutorial.xml:6` | The bubble tail points at the top-left (the streak chip) while the text introduces Brushy (the centred avatar). The body text is missing its final full stop. | Use a centred tail for the AVATAR anchor and add "." at the end. |
| A15 | low | Weekly task "Četkač" | `domain/tasks/WeeklyTasks.kt:74` vs PRODUCT_SPEC §6 | Brushed twice today, the task shows **1 / 10**. The code counts distinct slots (anti-farm), while the spec and copy say "10 completed sessions" / "Operi zube 10 puta". | Owner decision. Recommended: keep the anti-farm rule and update PRODUCT_SPEC §6. For the copy change see C12. |

### B: polish (no redesign)

| # | Sev | Screen | File:line | Problem | Fix |
|---|---|---|---|---|---|
| B1 | high | Timer end | `feature/timer/TimerScreens.kt:93,200` | Auto-advance after 2.5 s. The "+0" case shows a 9-word sentence ("Super! Zubići za ovo pranje su već osvojeni."), which an early reader can't finish in 2.5 s, so the child thinks brushing "didn't count". | Keep 2.5 s for +100. When `note != null`, use ~5 s or wait for a tap. Update the existing TimerEnd test. |
| B2 | med | Timer running | `TimerScreens.kt:348-407` (`Teeth`, `Quadrant.rect()`) | The active quadrant is a thin semi-transparent white rectangle on pink gums. It is easy to miss, and it is the only "where do I brush" cue besides the word. | Stronger outline in the palette (BrushyBlue 3 dp, rounded) plus a gentle 1 s alpha pulse. Respect `animate=false` for tests and reduced motion. |
| B3 | med | Timer paused | `TimerScreens.kt:158-186` | Pausing (or auto-pause after leaving the app) only swaps the pause icon for a play icon. Background bubbles keep moving, so it looks like the timer is running and stuck. | Dim the teeth/ring area (scrim 30%), stop the bubbles while paused, pulse the play button, and announce "Pauza" via `liveRegion`. |
| B4 | med | Shop buy | `feature/shop/ShopScreen.kt` (preview sheet button) | KUPI spends 500–10 000 Zubići with no feedback. The button morphs into OPREMI in the same spot, so a double-tap buys and equips at once. | After a purchase, disable the button for ~600 ms, fire a haptic, and show a short success state (sparkle/✓) before OPREMI appears. |
| B5 | med | Shop grid | `ShopScreen.kt:135-160` | Owned and equipped items look identical (both green ✓). Only TalkBack says "Opremljeno". The child can't see what Brushy is wearing. | Keep the dark 2 dp border (already used for "selected") on the equipped card, or add a small "✓ Nosi" tag. |
| B6 | med | Streak broken → repair | `StreakViewModels.kt:46-52` | "POPRAVI NIZ!" spends 200 Zubići and the screen closes instantly with no acknowledgement. | Show 1–1.5 s of success (week pill fills the repaired day ✓, haptic) before `_done.send`. |
| B7 | med | Parental panel | `ParentScreens.kt:347-350, 405-422, 427-436` | Day circles have 30 dp targets and a content description of only "1", "2"… (no brushing status). The 2/3 min toggle is 26 dp tall with `Role.RadioButton` but no selected state. The time pills are 24 dp tall. | `minimumInteractiveComponentSize()` on all of them. Day cd: "1. prosinca, 2 pranja / 1 pranje / propušten / popravljen". Toggle: `Modifier.selectable(selected = on, role = RadioButton)` inside `selectableGroup()`. |
| B8 | med | Streak extended, quiz end (TalkBack) | `feature/streak/StreakScreens.kt:99-124`, `QuizEndScreen.kt` | Values are read without context: "1", "+100", "4/5". | Merged semantics: "Niz: 1 dan", "Zaradio si 100 Zubića", "Točno 4 od 5". |
| B9 | med | Week strip (TalkBack) | `core/ui/components/WeekStrip.kt:71-85` | Every day reads "Nije još", with no weekday and no "today". | Description "Srijeda, danas, nije još" / "Ponedjeljak, opran". Pass the weekday and isToday into `DayCircle`. |
| B10 | low | Buttons with an inline tooth icon (TalkBack) | `ShopScreen.kt` (KUPI), `StreakScreens.kt:249-253` (POPRAVI NIZ) | Read as two fragments: "KUPI (500" … ")". | `clearAndSetSemantics { contentDescription = "Kupi za 500 Zubića" }`, and the same for repair. |
| B11 | low | Bottom nav (TalkBack) | `res/values/strings_core.xml:12` | The centre button is announced as "Brojač" (counter). | "Operi zube". |
| B12 | low | PIN entry (TalkBack) | `core/ui/components/Pin.kt` | The PIN dots have no semantics, so a blind or low-vision parent gets no feedback per digit. | `contentDescription = "Uneseno 2 od 4"` + `liveRegion = Polite` on the dots row. |
| B13 | low | Add child | `OnboardingScreens.kt:380-401`, `OnboardingViewModel.kt:42,105` | (a) The year keypad is open on arrival and hides the terms row and "Spremi profil". (b) The 4th digit auto-closes the keypad, so the parent's habitual Back press then leaves the screen (it happened in this audit and led straight into A1). (c) Tapping the long terms sentence opens the policy instead of ticking the box. | (a) Start with `yearActive = false`. (b) Consume one Back press after an auto-close, or don't auto-close. (c) Make the whole row `toggleable` and keep only the underlined span as the policy link (`LinkAnnotation`). |
| B14 | low | Quiz correct | `QuizSessionScreen.kt:154-158` | The "+5" pill sits under the nav bar on this phone (fixed by A2's layout). | Covered by A2. Verify after the fix. |

---

## 3. Per screen (pointer index)

- **Welcome / AskParent:** A11 (clipped question), C7 (pacifier art).
- **PIN setup / confirm:** A1, B12.
- **Add child:** B13.
- **Notifications step:** OK (the earlier fix is verified: the page scrolls to "Ne sada" at 1.35).
- **Dashboard + tutorial:** A10, A11, A13, A14, A15, B9, B11, C2, C3.
- **Timer (4 quadrants, pause/resume, auto-pause on Home, quit dialog):** B2, B3, C9. Quadrant order and
  the +25/quadrant chip are correct, auto-pause works, and the quit dialog pauses the timer.
- **Timer end:** B1, C11.
- **Streak extended:** B8, C1, C6.
- **Streak broken / repair:** A8, B6, B10, C5.
- **Quiz map / preview:** A11, C1, C14. "POČNI +35" then "+15" after a 4/5 run is correct.
- **Quiz question / right / wrong / end:** A2, A3, A4, A12, B8, C8.
- **Shop (not enough, buy, equip):** B4, B5, B10, C10.
- **Laboratorij (quick search, typed search, result, not found):** A5, A6, A7, A11, C7.
- **Parent gate / panel:** A9, B7, C7, C13. The wrong-PIN message and attempts counter work. FLAG_SECURE is active
  (screenshots are black), so the panel was judged from the dump and the code.

---

## 4. Proposals (bucket C). Answer with e.g. "do 1, 2, 5"

1. **Readable primary text (contrast).** White on `#FFC800` ≈ 1.6:1, white on `#13D5F3` ≈ 1.8:1, and `#FFC800`
   on white ≈ 1.5:1. All fail WCAG AA even for large text (3:1). Proposal: on yellow buttons use
   `TextPrimary #404040` (≈ 6.7:1). On cyan celebration screens, keep the white titles but add a 2 dp BrushyBlue
   outline/shadow. Show yellow numbers on white ("+40", "BRAVO!!!", "+20") in `YellowShadow #E0A800` with a dark
   outline, or as dark text on a yellow pill.
   Before: `[  Spremi profil  ]` white on yellow. After: `[  Spremi profil  ]` dark grey on yellow.
2. **Tutorial teaches the main action.** Add a step anchored on the centre toothbrush: "Pritisni
   četkicu i peri zube sa mnom 2 minute!". Merge the two streak steps ("Tvoj tjedni niz" and "Tvoj niz")
   into one, so it stays at 6 steps. Children act on the last thing shown. Today, the last thing shown is a slogan.
3. **Mark "today" in the week strip** (outline ring in BrushyBlue around today's circle). Today, all
   empty days look the same, so a child can't find "today".
   `P U S Č P S N` / `○ ○ ◎ ○ ○ ○ 🎁`
4. **Short labels under the bottom-nav icons** ("Lab", "Kviz", "Trgovina", "Roditelj"), and "PERI!" under
   the centre button. The flask and padlock icons are ambiguous to 7-year-olds. Labels cost ~14 dp of height.
5. **Gentler streak break.** "NIZ JE PUKAO!" + sad Brushy + "0 DANA" + "pay 200" is a guilt/pressure
   loop that Play's Families policy discourages. Proposal: title "Ups, niz je stao!", show the
   streak the child had ("Imao si 2 dana!"), primary action "Kreni ispočetka – danas je novi dan!", and
   the repair as a secondary option with the missed day named ("Popravi utorak (200 🦷)").
6. **Label the streak-extended values:** "1 dan zaredom!" under ⚡ and "Zubići" under +100. A child
   can't tell what the bare "1" means.
7. **Copy fixes (Croatian, child register):**
   - "JESTE LI ZNALI" → "ZNAŠ LI?". Children are addressed as "ti", and the current text is also missing "?".
   - "ZUBI SCORE" → "OCJENA ZA ZUBE".
   - Parent panel: "Dijete nije bilo u mogućnosti zabilježiti jedan od dana? Nema problema." →
     "Dijete je propustilo dan (bolest, put)? Možete ga oprostiti."
   - Tutorial 2: "…i ne prekini ga" → "…i gledaj kako raste!" (less pressure).
   - Art: the "child" Brushy (Welcome card, AskParent, level-1 avatar) holds a **pacifier**. 7–11 year
     olds read that as "baby". Consider the toothbrush-only pose.
8. **Quiz content order:** level 1 opens with the longest question in the bank (110 chars, a syrup/legs
   metaphor with weak logic). Start with the short, concrete ones (q4/q5, 30–50 chars) and rewrite q1.
9. **Which side is "DESNI"?** The highlight for GORNJI DESNI is on the viewer's right. That matches a mirror,
   but it is the opposite of the dentist's view. Add a tiny hand/arrow cue ("tvoja desna strana") on the
   first run so children and parents don't argue about it.
10. **Shop when you can't afford it.** Grey the price pill on unaffordable cards (today they look like active
    yellow buttons), and in the sheet add "Operi zube = +100 🦷" under "Treba ti još 380".
11. **Timer end: hide X and pause** (they still show and just advance). A celebration screen should have one action.
12. **Weekly task "Četkač" copy** (with A15): "Operi zube 10 puta (jutro i večer)" so 2 brushings in one evening
    showing 1/10 makes sense.
13. **Parent calendar as a 7-column week grid** with weekday initials. The 9-column grid hides patterns
    such as "every Sunday missed", which is what a parent looks for.
14. **Quiz map current level:** a slow bounce and a "KRENI" label on the current node. Today it is a plain
    cyan disc among grey ones.

---

## 5. Verification

- `./gradlew :app:testDebugUnitTest`: **229 tests, 0 failures, 0 errors** (no code changed; baseline).
- Build `./gradlew :app:installDebug` on the OPPO CPH2339 (`F6IFORRCKVRK9D6X`), `pm clear`, onboarding as parent.
- Screens walked at 1.35 (screenshot + uiautomator dump): welcome, AskParent, PIN setup/confirm (dump
  only, FLAG_SECURE), add child, notifications + system dialog, tutorial 1–6, dashboard (+ task bubble,
  scrolled), timer: 4 quadrants, pause/resume, Home auto-pause, quit dialog, two full sessions (+100, +0),
  streak extended, quiz map, preview, question, wrong, correct, end (4/5), replay preview (+15), shop (not
  enough, buy, equip; SKINI shown but not tapped), Laboratorij (quick search, typed search, result, not found), streak broken
  + paid repair, parent gate (wrong PIN, correct PIN), parental panel (dump).
- Spot checks: 2.0 (dashboard, quiz map, quiz question) and 1.0 (quiz question: overlap still present).
- To reach the shop-buy and streak-broken states, one past session (2026-11-30) and +2000 Zubići
  (`refKey='audit-seed'`) were written into the app DB on the phone. The phone is left with the app installed,
  data intact (Mia, streak 3, 1420 Zubići, Iskrice owned) and font scale restored to **1.35** (verified with
  `settings get system font_scale`).
