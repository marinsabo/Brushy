# Brushy: keep improving the brushing timer's motion (hand-off from Claude)

You are continuing work on the Brushy Android app (`/home/marin/dev/Personal/Brushy`, Kotlin + Compose,
offline, Croatian UI, children 7–11). First read `CLAUDE.md`, `.claude/codex/common.md` (rules for every
Brushy job) and `docs/PRODUCT_SPEC.md` §3 (brushing timer). The owner will tell you what to change next;
this file is the context.

## What was just done (commit 347037c)

Goal from the owner: the running timer felt static. They chose these ideas, now built in
`app/src/main/java/hr/brushy/app/feature/timer/TimerScreens.kt`:

- **Zone switch** (in `TimerLayout` and `Teeth`): the finished zone flashes gold (`flash` + `flashRect`,
  masked to the teeth art with `BlendMode.DstIn` in an offscreen layer). A yellow "+N" pill flies from the
  teeth circle centre to the chip (`flight`, `flying`; positions from `onGloballyPositioned`, relative to
  `origin`). The chip shows `shownChip` and only updates and bounces (`chipBounce`) when the pill lands.
  The title slides in with `AnimatedContent`. The teeth lean in 3D toward the active quadrant
  (`leanX`/`leanY` springs in `TimerRunningContent`, `TeethTilt` = 5°). They shrink 4% while leaning
  because the white circle's `shadow()` clips its content. New stars on a clean quadrant pop in (`pop`, `popping`).
- **Halfway star**: drawn on the ring at 180° (`starPath`). It lights at progress ≥ 0.5 (`starLit`), pops
  (`starPop`) and shows a yellow "Pola puta!" bubble (`timer_halfway` in `strings_timer.xml`) for 2.6 s.
  In normal 2-min mode this coincides with the end of zone 2 (all effects fire together; the owner
  hasn't judged this yet).
- **Shine**: every `ShineMs` (4 s) a light band sweeps each clean quadrant in turn (`shinePhase`), masked
  to the teeth art, and sparkles swell as it passes. No sound on purpose: it would play over the voice lines.
- **Ring** (`CountdownRing`): the arc is a sweep gradient from `BrushyBlue` to a head colour (`arcHead`:
  blue → violet `ArcViolet` → pink `ArcPink`). Gold was the owner's idea, but it doesn't read on the
  dark-yellow `RingTrack`. A white shimmer runs along the arc (`ShimmerSec`, `ShimmerHalf`). The head is a
  glowing dot with 5 trailing sparkles. The halo breathes (`HaloBreathSec` 4 s, 4× faster when
  `remainingSec <= 10`).
- **Digits** (`CountdownText`): each changed character drops in via `AnimatedContent`; the time pops on minute change.
  Semantics keep the plain "1:30" text.
- **Motion clock**: `rememberMotionClock(running, rate)` accumulates seconds only while running, so pause
  freezes everything. `TimerScreen` now passes `animate = !systemRemovesAnimations()`; with `animate = false`
  (screenshot tests, system animations off) the screen is static.
- `docs/PRODUCT_SPEC.md` §3 got a bullet describing this. It is **not committed** because that file also has
  the owner's own uncommitted journey edits. Leave those alone.

Ideas the owner did **not** pick (don't build unless asked): germs to pop, brush-motion guide, rhythm loop,
Brushy brushing along, speech bubbles, last-10-s finale/drum roll, foam build-up, journey marker, ring zone
segments (R3), orbiting bubbles (R6), wave fill (R7).

## Rules (also in common.md)

- Match surrounding code; no drive-by refactors; commit titles are plain sentences; never push; no
  network/analytics. Don't touch unrelated uncommitted files (journey/mojbrushy/parent work in progress).
- Respect `animate`: every new effect must stop when paused and disappear when `animate` is false.
- Croatian copy must be standard Croatian for children.

## Check

```
source ~/.brushy-toolchain/env.sh
./gradlew :app:testDebugUnitTest
./gradlew :app:recordRoborazziDebug --tests '*TimerScreenshotTest*'   # look at app/build/outputs/roborazzi/*Timer*
./gradlew :app:assembleDebug
```
Real-device check: AVD `brushy_test` (or the owner's phone, only when asked). To see fast animations in
screenshots, temporarily run `adb shell settings put global animator_duration_scale 5` and restore with
`settings delete global animator_duration_scale`. Ready screen: tap "Operi zube" on Dom, then "KRENI!".
