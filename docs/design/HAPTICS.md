# Brushy haptics design language

Status: spec for the BACKLOG item "Haptics: a full haptic design language". Nothing here is built yet.
Numbers are a starting point; the final values are tuned by feel on the owner's phone (section 10).

## 1. Current state (grepped 2026-12-03)

| Where | What it does today | Problem |
|---|---|---|
| `Motion.kt` `HapticFeedback.tick()` | `TextHandleMove` for everything | one sensation for every event; no down/up |
| `Buttons.kt`, `Pin.kt`, `Bars.kt` (tabs) | `tick()` in `onClick` (fires on release only) | the 3D button visibly goes down on press, the haptic comes late and only once |
| `TimerScreens.kt:170` | `LongPress` on `zoneTicks` | same constant as nothing else, but not tied to the zone |
| `RewardCelebration.kt` (812bda0) | `tick()`, then 105 ms later `CONFIRM` (API 30+, else `LONG_PRESS`), then 120 ms `tick()` for milestones; none of the second beat in bedtime | hand-timed in a composable, not testable, no ramp, no wrong-answer or count-up pattern |
| `StreakScreens.kt` | `tick()` on success / on entry | duplicates the reward pattern |
| Manifest | no `VIBRATE`, no vibrator code anywhere | Composition/waveform APIs are unavailable today |

Min SDK 26, target/compile 35. `RewardFeedback` (domain) already has `intensity` (LIGHT/BRUSHING/MILESTONE) and `bedtime`; reuse it.

## 2. Principles

1. Clear, never buzzy. A tick is 10-20 ms; if a device can only buzz, play nothing (Android's own rule).
2. Strength follows importance and inverse frequency: frequent = barely there, rare = big.
3. Haptics follow the screen: fire at the frame the visual lands (press-down at touch-down, not at click), ramp while a bar fills.
4. One event family = one pattern, everywhere (consistency teaches meaning).
5. Wrong is soft and short, never a buzz, never louder than a correct answer.
6. Calm by default for kids 7-11: low ceiling (scale max 0.8 outside milestones), nothing longer than ~1 s except the diploma; bedtime is quieter still.
7. Every haptic has a visual and (where it exists) audio twin and is optional; silence and system settings always win.

## 3. Tiers and fallback chain

| Tier | Needs | Used when |
|---|---|---|
| A. `VibrationEffect.Composition` | `VIBRATE` permission; API 30 (LOW_TICK needs 31); `vibrator.areAllPrimitivesSupported(...)` true for every primitive in the pattern (the whole composition silently fails if one is missing, no auto-fallback below Android 16) | phones with a real linear actuator |
| B. Waveform with amplitudes | `VIBRATE`; `hasAmplitudeControl()` | no primitives but amplitude control. Short pulses, 8-15 ms on, amplitudes 40-160. Android warns waveforms are often too loud and buzzy, so only for the 6 patterns where silence would lose meaning (press, correct, wrong, zone change, brushing done, milestone) |
| C. Waveform on/off | `VIBRATE` | no amplitude control: a single 10-12 ms pulse per beat, gaps >= 50 ms, max 3 beats. Skip patterns that depend on amplitude (ramps, count-up) and use D |
| D. `View.performHapticFeedback(constant)` | none (no permission); honours system touch feedback; platform supplies its own fallback | always available; the safety net |
| E. none | | no vibrator, user off, or a chain step would be buzzy |

Rule: pick the highest tier the device supports per pattern once at startup (cache a `HapticCapabilities`); never probe per call.

Android 16+ (`VibrationEffect.Builder` with presets and basic envelopes) has built-in fallback and replaces tier A there. Build tier A on `Composition` now (minSdk 26 and target 35) and add the Builder path only after verifying it on a device; the API doc dates it "Android 16 (26Q4)".

### performHapticFeedback constants (tier D)

| Constant | API | Use |
|---|---|---|
| `VIRTUAL_KEY` | 5 | press down |
| `VIRTUAL_KEY_RELEASE` | 27 | press up (API < 27: skip) |
| `KEYBOARD_TAP` | 27 | PIN digit |
| `CLOCK_TICK` | 21 | ticks while counting (frequent, light) |
| `CONTEXT_CLICK` | 23 | tab switch, equip |
| `CONFIRM` | 30 | correct, purchase, done |
| `REJECT` | 30 | avoid for wrong answer (Android: "stronger feedback to signal failure"); use `CLOCK_TICK`/`VIRTUAL_KEY_RELEASE` instead |
| `GESTURE_START` / `GESTURE_END` | 30 | drag start/end if added |
| `SEGMENT_TICK` / `SEGMENT_FREQUENT_TICK` | 34 | discrete steps of a progress bar |
| `TOGGLE_ON` / `TOGGLE_OFF` | 34 | switches |
| `LONG_PRESS` | 3 | last-resort strong beat for milestones below API 30 |

(Levels are from memory of the platform docs; confirm in `HapticFeedbackConstants` before coding.) Compose `HapticFeedbackType` exposes a subset and varies by Compose version; for anything newer use `LocalView.current.performHapticFeedback(constant)` as `RewardCelebration` already does.

## 4. Primitive cheat-sheet

| Primitive | API | Feel | Brushy role |
|---|---|---|---|
| `LOW_TICK` | 31 | soft, low, "pad" | release, count-up, progress steps |
| `TICK` | 30 | light crisp | press down, tab, toggle |
| `CLICK` | 30 | full click | confirm beats, milestone punctuation |
| `THUD` | 30 | heavy low | level-up/diploma landing, purchase "thunk" |
| `SPIN` | 30 | wobble | Brushy cheer, equip "wiggle" |
| `QUICK_RISE` / `SLOW_RISE` | 30 | rising swell | bar fill end, streak build |
| `QUICK_FALL` | 30 | falling | wrong answer (soft), zone end |

Rules from the Android guide: gaps >= 50 ms to be felt as separate; scales differing by >= 1.4x to be perceived as different; use 0.5 / 0.7 / 1.0 as low / medium / high; scale 0.0 is "minimum perceivable", not off. Use `getPrimitiveDurations` when placing delays so beats do not overlap.

## 5. Patterns

Notation: `P(scale)@delay-ms-after-previous-primitive-ends`. "Bed" = evening variant (section 6). Scales are the normal-mode ceiling; 0.5 / 0.7 / 1.0 steps where possible.

### 5.1 Interaction

| Pattern id | Event | A. Composition | B. Waveform + amplitude (on,off,on...) | C. On/off | D. Constant | Notes |
|---|---|---|---|---|---|---|
| `KEY_DOWN` | finger touches a button / PIN key / tab | TICK(0.6) | 10 ms @ 90 | 10 ms | `VIRTUAL_KEY` | fire on press-down, the same frame the face drops (70 ms tween in `Buttons.kt`). Disabled button: nothing |
| `KEY_UP` | finger lifts inside the button (click accepted) | LOW_TICK(0.4) | 8 ms @ 50 | none (skip) | `VIRTUAL_KEY_RELEASE` | softer and lower than down = real key bounce. Not fired if the finger slides off or cancels |
| `TAB` | tab switch | TICK(0.5) then LOW_TICK(0.3)@40 | 10 @ 70 | 10 ms | `CONTEXT_CLICK` | replaces KEY_DOWN for tabs (one family, tab press = down only, switch = this) |
| `TOGGLE_ON` | switch on | LOW_TICK(0.5) then TICK(0.7)@50 | 8 @ 60, 12 @ 110 | 10 ms | `TOGGLE_ON` (34) else `CONTEXT_CLICK` | rising pair = "on" |
| `TOGGLE_OFF` | switch off | TICK(0.7) then LOW_TICK(0.4)@50 | 12 @ 110, 8 @ 50 | 10 ms | `TOGGLE_OFF` (34) else `CONTEXT_CLICK` | falling pair = "off" |

KEY_DOWN and KEY_UP are one gesture, so the engine exposes `pressDown()` / `pressUp()` wrappers, not two ad-hoc calls (see section 8).

### 5.2 Quiz

| Pattern id | Event | A. Composition | B. Waveform | C. On/off | D. Constant |
|---|---|---|---|---|---|
| `CORRECT` | right answer | TICK(0.7), CLICK(0.9)@60 | 10 @ 100, 14 @ 160 (gap 60) | 12 ms, 60 gap, 12 ms | `CONFIRM` (30+) else `VIRTUAL_KEY` |
| `WRONG` | wrong answer | LOW_TICK(0.5), LOW_TICK(0.3)@90 | 10 @ 50, 10 @ 35 (gap 90) | **none** | `CLOCK_TICK` |
| `HINT` | hint opens | TICK(0.4) | 8 @ 50 | none | `CONTEXT_CLICK` |
| `QUIZ_LEVEL_DONE` | level finished | = `MILESTONE_SMALL` (5.5) | | | |

WRONG: two soft, low, falling beats ("hm-hm", a nudge), always weaker than CORRECT, no `REJECT`, no `THUD`, no `QUICK_FALL`. On tiers C/D that cannot be soft enough, WRONG is silent and the on-screen Brushy gesture carries it. Never repeat WRONG on a second wrong tap of the same question.

### 5.3 Zubići count-up and progress bars

Drive from the value animation, not from a timer: one tick per whole step the displayed number passes (cap 12 ticks per animation; if the number jumps by more, tick on a fixed 80 ms cadence).

| Pattern id | Event | A. Composition | B/C | D |
|---|---|---|---|---|
| `COUNT_TICK(progress 0..1)` | each step of Zubići count-up / bar fill | LOW_TICK(0.25 + 0.5 x progress) at >= 60 ms intervals | B: 6 ms pulses, amplitude 30 + 90 x progress, same cadence. C: no (skip ticks, play only the final) | `SEGMENT_TICK` (34) else `CLOCK_TICK` at every 2nd step |
| `COUNT_DONE` | value reached | CLICK(0.8) after the last tick, plus QUICK_RISE(0.4) 40 ms before it for bars | B: one 14 ms @ 140 | C/D: `CONFIRM` |

Ramp: scale goes 0.25 to 0.75 (1.4x apart at both ends, as recommended) while the bar fills, then COUNT_DONE lands slightly above. Ticks stop the moment the animation is skipped, reduced motion is on, or the screen leaves composition. A bar that fills in under 300 ms gets COUNT_DONE only.

### 5.4 Timer

| Pattern id | Event | A. Composition | B. Waveform | C. On/off | D. Constant |
|---|---|---|---|---|---|
| `ZONE_CHANGE` | next tooth zone (every ~30 s) | CLICK(0.7), LOW_TICK(0.5)@80 | 12 @ 120, 10 @ 70 (gap 80) | 12 ms, 80 gap, 12 ms | `CONFIRM` else `LONG_PRESS` |
| `COUNTDOWN_TICK` | last 3 s or 3-2-1 | LOW_TICK(0.35), 0.5, 0.7 on 3, 2, 1 | 8 ms, amp 50/80/110 | skip | `CLOCK_TICK` |
| `COUNTDOWN_GO` | start of brushing | CLICK(0.8) | 14 @ 130 | 14 ms | `CONFIRM` |

Zone change is the most frequent "medium" event during brushing (about 4 per brush), so it stays one distinct two-beat pattern and is never reused for rewards. No continuous vibration during the 2 minutes: the child's hand is holding the brush, not the phone.

### 5.5 Rewards (replaces the hand-timed code in `RewardCelebration.kt`)

Maps 1:1 onto `RewardEvent`; intensity decides the pattern. All end by 1.4 s except milestones (2.4 s, matching `RewardFeedback.durationMillis`).

| Pattern id | RewardEvent | A. Composition | B. Waveform | C. On/off | D. Constant |
|---|---|---|---|---|---|
| `PURCHASE` | PURCHASE | TICK(0.6), THUD(0.6)@70 ("coin in") | 10 @ 90, 16 @ 130 (gap 70) | 12, 70, 14 | `CONFIRM` |
| `EQUIP` | EQUIP | SPIN(0.5), CLICK(0.6)@50 | 10 @ 80, 12 @ 110 | 12 ms | `CONTEXT_CLICK` |
| `BRUSHING_DONE` | FINISHED_BRUSHING | CLICK(0.8), CLICK(0.8)@100, QUICK_RISE(0.5)@60, CLICK(1.0)@40 | 12 @ 110, 12 @ 110 (gap 100), 16 @ 160 (gap 60) | 12, 100, 12, 100, 16 | `CONFIRM`, then `CONFIRM` 150 ms later |
| `STREAK` | STREAK | LOW_TICK 0.3, 0.45, 0.6, 0.75 at 90 ms (count the flame up), then CLICK(1.0)@80 | B: same 4 pulses amp 40/70/100/130, then 16 @ 170 | 12 ms x3, gap 90, final 16 ms | `CONFIRM` + `CONFIRM` |
| `JOURNEY_STOP` | JOURNEY_STOP | TICK(0.6), SLOW_RISE(0.5)@60, CLICK(1.0)@40 ("arrived") | 10 @ 100, 16 @ 150 | 12, 90, 16 | `CONFIRM` + `LONG_PRESS` |
| `LEVEL_UP` | LEVEL_UP | QUICK_RISE(0.6), CLICK(0.9)@40, THUD(1.0)@120, SPIN(0.5)@80 | 3 rising pulses 100/140/180 gaps 80 | 3 pulses 12 ms, gaps 80 | `CONFIRM` + `LONG_PRESS` |
| `DIPLOMA` (66-day) | DIPLOMA | SLOW_RISE(0.6), THUD(1.0)@100, CLICK(0.8)@150, CLICK(0.8)@110, QUICK_RISE(0.7)@80, CLICK(1.0)@40 | as LEVEL_UP + 2 pulses | as LEVEL_UP | `CONFIRM` x3 |
| `DAILY_QUIZ` / `QUIZ_LEVEL` | same | same as `JOURNEY_STOP` | | | |

Hierarchy: CORRECT (2 beats, 0.9 max) < PURCHASE/EQUIP < BRUSHING_DONE (4 beats) < STREAK/JOURNEY/LEVEL_UP < DIPLOMA. Brushing done must feel the biggest of the routine events every single time (product rule: reward the behaviour, no random loot-box variation). No random jitter in any pattern.

Sync points: fire the first beat on the frame the burst/count-up starts; for count-ups reuse `COUNT_TICK` between the first and last beat instead of the middle beats.

## 6. Evening / bedtime variant

Pass `bedtime` (already in `RewardFeedback`) into the engine as `Mood.EVENING`. Transform, not separate patterns:

| Rule | Value |
|---|---|
| Scale | x0.6 on every primitive, floor 0.25 |
| Beats | max 2 per pattern (keep the first and the last) |
| Primitives | drop THUD, SPIN, QUICK_RISE; use LOW_TICK / TICK / CLICK only |
| Duration | milestones <= 1.0 s, brushing done <= 0.75 s (matches `RewardFeedback`) |
| Count-up ticks | off; COUNT_DONE only |
| Tiers B/C/D | B amplitude x0.6; C and D keep one short beat |
| Press down/up, tab, toggle | unchanged except x0.6 |

Evening is decided by the same clock rule the reward feedback and audio already use (`DayRules`), never by the device clock directly in the engine.

## 7. Off, reduced, and system-setting rules

| Condition | Behaviour |
|---|---|
| System "Touch feedback"/haptic feedback off (`Settings.System.HAPTIC_FEEDBACK_ENABLED == 0`) | engine is silent for everything (tiers A-C check it explicitly; D already honours it) |
| No vibrator (`!hasVibrator()`) | silent |
| Phone in silent mode | haptics stay on (silent mode is a sound setting). Vibrate-only ringer: same |
| Phone in Do Not Disturb / battery saver | follow the system (vibrations may be suppressed by the OS); do not work around it |
| Reduced motion (animator scale 0 / app setting) | no ramps, no count-up ticks, no SPIN; press, tab, toggle, and the final beat of rewards stay (they are feedback, not decoration) |
| App background / screen off | never vibrate; stop and cancel the vibrator on `ON_PAUSE` |
| Skip tapped on a celebration | `vibrator.cancel()` immediately |
| Parent setting "haptics off" (new; owner decision, section 11) | silent; a parent-panel switch next to the existing sound switch, listed in Spremljeni podaci and the privacy text (every stored setting must be listed) |
| Rapid repeats (same pattern < 40 ms apart) | drop the second (debounce in engine) |

The engine never asks for or reads any data beyond the setting values; no network, no analytics.

## 8. API sketch

```kotlin
/** Everything the UI can say through the phone. One entry per row in HAPTICS.md section 5. */
enum class HapticPattern {
    KEY_DOWN, KEY_UP, TAB, TOGGLE_ON, TOGGLE_OFF,
    CORRECT, WRONG, HINT,
    COUNT_TICK, COUNT_DONE,
    ZONE_CHANGE, COUNTDOWN_TICK, COUNTDOWN_GO,
    PURCHASE, EQUIP, BRUSHING_DONE, STREAK, JOURNEY_STOP, LEVEL_UP, DIPLOMA,
}

enum class HapticMood { NORMAL, EVENING }

interface Haptics {
    /** Plays [pattern]; [value] in 0..1 is only used by COUNT_TICK (ramp position). Never throws. */
    fun play(pattern: HapticPattern, value: Float = 0f)
    fun cancel()
}

val LocalHaptics = staticCompositionLocalOf<Haptics> { NoHaptics }
object NoHaptics : Haptics { override fun play(pattern: HapticPattern, value: Float) = Unit; override fun cancel() = Unit }
```

Android implementation (in `core/haptics/`, the only file that touches `Vibrator`/`View`):

| Piece | Job |
|---|---|
| `HapticCapabilities` | read once: hasVibrator, hasAmplitudeControl, `areAllPrimitivesSupported` per pattern's primitive set, SDK level; picks tier per pattern |
| `HapticScore` (pure Kotlin) | `PatternSpec` data: primitive + scale + delay, plus per-tier fallbacks. No Android imports, so JVM tests can read it |
| `AndroidHaptics(context, view, settings, clock)` | applies mood and settings rules (section 6, 7), debounces, plays tier A to E |
| `NoHaptics`, `RecordingHaptics` | no-op and the test double |

How Compose calls it:

```kotlin
// Buttons.kt (replaces haptics.tick())
val haptics = LocalHaptics.current
Modifier.pointerInput(enabled) {
    detectTapGestures(onPress = {
        if (enabled) haptics.play(HapticPattern.KEY_DOWN)
        val released = tryAwaitRelease()
        if (enabled && released) haptics.play(HapticPattern.KEY_UP)
    }, onTap = { onClick() })
}
// Count-up
LaunchedEffect(target) { animate(0f, 1f) { p, _ -> if (stepChanged(p)) haptics.play(COUNT_TICK, p) } }
// Rewards: RewardCelebration calls haptics.play(feedback.event.toPattern()); mood comes from feedback.bedtime
```

`Mood` is set by whoever builds `AndroidHaptics` from the bedtime state (or `play(pattern, mood)` per call for rewards, which already carry `bedtime`); pick one at build time, do not do both.

`clickable(...)` with `interactionSource` still gives accessibility semantics; keep `role = Role.Button` on the same node and keep TalkBack activation working (TalkBack double-tap produces a click without `onPress`: in that case fire KEY_UP from `onClick` guarded by a "down already played" flag).

### Tests

| Test | Asserts |
|---|---|
| Unit (JVM, no device) `RecordingHaptics` provided through `CompositionLocalProvider(LocalHaptics provides recorder)` in Compose UI tests | tapping a primary button records `[KEY_DOWN, KEY_UP]`; disabled button records `[]`; sliding off records `[KEY_DOWN]` only; correct answer records `[CORRECT]`; wrong records `[WRONG]` once; finishing brushing records `[BRUSHING_DONE]` |
| Unit `HapticScoreTest` | every `HapticPattern` has a spec; hierarchy holds (sum of scale of CORRECT < BRUSHING_DONE < LEVEL_UP < DIPLOMA); WRONG max scale < CORRECT max scale; evening spec has <= 2 beats, no THUD/SPIN/QUICK_RISE, all scales <= normal x0.6 (floor 0.25); no gap < 50 ms; total length per pattern <= budget |
| Unit `AndroidHaptics` with fake `Vibrator`/`View` and a fake `HapticCapabilities` | tier choice: primitives supported -> composition; no primitives + amplitude -> waveform; neither -> on/off; WRONG has no tier C; system setting off -> nothing recorded; reduced motion drops COUNT_TICK; debounce |
| Robolectric/instrumented smoke | engine constructed on API 26 and 35 does not throw when `Vibrator` is absent |

Existing tests must keep passing; `RewardAudioTest` is the model for faking the system service.

## 9. Permission and manifest

| Item | Status |
|---|---|
| `android.permission.VIBRATE` | **not declared** (manifest checked 2026-12-03). It is a normal, install-time permission (no prompt) but it is a new permission, so it needs the owner's approval and a line in the privacy text and in Spremljeni podaci |
| Without it | only tier D works (`performHapticFeedback`, no permission); no Composition, no ramps, no distinct count-up. That caps the design at about 40% of this spec |
| Recommendation | approve `VIBRATE`; it adds no network or tracking, unlike `INTERNET` which stays removed |

## 10. Phone tuning checklist (owner, on the OPPO)

Do this with the app in a debug build that has a hidden "Haptics lab" screen listing every pattern as a button (build it with the engine). Phone settings first: ColorOS Settings > Sounds & vibration > System vibration on, vibration intensity "Medium" (note which), ringer not muted; touch feedback on. Test with the case on and off.

| # | Check | Pass when |
|---|---|---|
| 1 | Debug screen prints `hasVibrator`, `hasAmplitudeControl`, and per-primitive support (CLICK, TICK, LOW_TICK, THUD, SPIN, QUICK_RISE, SLOW_RISE, QUICK_FALL) and the tier chosen per pattern | note which primitives are false on this phone; if LOW_TICK/THUD are missing, patterns using them drop to tier B/C automatically |
| 2 | KEY_DOWN / KEY_UP on 5 buttons, 20 presses | feels like one key with a click and a softer release, not two buzzes; no ringing after the tick |
| 3 | Press a button as fast as possible | nothing doubles or drops; no motor "stutter" |
| 4 | CORRECT vs WRONG, eyes closed, 10 each | you can tell them apart every time; WRONG never feels like a telling-off |
| 5 | Count-up of 40 Zubići and a bar fill | ramp is felt (first tick clearly weaker than last), ends with COUNT_DONE, not annoying by tick 10 |
| 6 | ZONE_CHANGE during a real 2-minute brush with the phone on the counter and in hand | felt through the counter, distinct from CORRECT, not startling |
| 7 | Reward ladder: PURCHASE, EQUIP, BRUSHING_DONE, STREAK, LEVEL_UP, DIPLOMA in order | each clearly bigger than the previous; DIPLOMA is special but not scary |
| 8 | Evening mode of each reward, in a dark room | calm; would not wake a child on the edge of sleep |
| 9 | Hand a child (7-11) the phone, 3 minutes | no flinch, no "it buzzes too much"; ask which one they liked |
| 10 | System touch feedback off, then haptics switch off in the parent panel | total silence both ways |
| 11 | Tier D only (temporarily force tier D in the lab) | still readable: down/up/confirm survive |
| 12 | Save the tuned scales/delays back into `HapticScore` | the unit tests of section 8 still pass |

If ColorOS reports primitives unsupported or plays them too weakly: tune tier B amplitudes (OPPO's actuator may ignore amplitude; then C); do not raise scales above the ceilings in section 5 to compensate.

## 11. Owner decisions and unknowns

| Item | Question |
|---|---|
| `VIBRATE` permission | **approved** by the owner, 2026-12-03 (section 9) |
| Parent setting | **approved** by the owner, 2026-12-03: a haptics switch in the parent panel, on by default |
| Duolingo | no first-party source found; see below |
| Android 16 `VibrationEffect.Builder` | dated 26Q4 in the docs; not verified on a device, so Composition is the baseline |
| Constants' API levels | from memory, confirm in the SDK before coding |
| OPPO/ColorOS | no source found on which primitives it supports; the tuning checklist measures it |
| Child-specific haptic guidance | no formal guideline found; section 6 is derived from the Android guide and general kids-app guidance |

## 12. Sources

Android (primary)
- https://developer.android.com/develop/ui/views/haptics/haptics-apis (surfaces, `VIBRATE`, primitive support check, amplitude control, `HAPTIC_FEEDBACK_ENABLED`, no auto-fallback for Composition)
- https://developer.android.com/develop/ui/views/haptics/haptic-feedback (View + `HapticFeedbackConstants`, no permission, CONFIRM/REJECT, VIRTUAL_KEY / VIRTUAL_KEY_RELEASE example, buzzy waveform warning)
- https://developer.android.com/develop/ui/views/haptics/haptics-principles (clear / rich / buzzy, strength follows importance and frequency, key click 10-20 ms, sync with visuals and audio)
- https://developer.android.com/develop/ui/views/haptics/custom-haptic-effects (primitives, gaps >= 50 ms, scale ratios 1.4x, 0.5/0.7/1.0, ramp-with-drag example)

Duolingo (secondary, no first-party haptics write-up found)
- https://www.empathylab.com/en/news-and-insights/haptic-feedback-and-sound-designing-products-beyond-visuals (marketing piece: correct answer = short vibration synced with sound and visual)
- https://medium.com/trendyol-tech/does-making-errors-feel-in-mobile-apps-improve-the-experience-a-micro-level-haptic-feedback-test-4a8740929236 (wrong-answer vibration test inspired by Duolingo)
- https://medium.com/@Bundu/little-touches-big-impact-the-micro-interactions-on-duolingo-d8377876f682 (micro-interactions, restraint)
- https://eu.community.samsung.com/t5/galaxy-s24-series/vibration-motor-causing-crackling-rattling-sound-near-camera/td-p/13205726 (user report: distinct patterns on achievements; anecdote)

Apple (design reference for causal, distinct, synced haptics)
- https://developer.apple.com/design/human-interface-guidelines/playing-haptics

Children
- https://developers.google.com/building-for-kids/designing-engaging-apps (do not rely on one channel, keep feedback essential)
- https://www.ungrammary.com/post/designing-for-kids-ux-design-tips-for-children-apps (let users adjust or turn off haptics; secondary)

Not found: any Duolingo talk, post, or teardown stating its haptic patterns or bar-ramp behaviour. The "distinct pattern per event, ramp as a bar fills" approach in this spec comes from the Android guide ("effects that become stronger as the interaction reaches a target") and is our design, not a copy of Duolingo.
