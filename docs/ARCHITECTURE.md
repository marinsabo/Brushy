# Brushy — Engineering Architecture & Contracts

Binding for all engineering agents. Change only with PM approval.

## 1. Toolchain

- `source ~/.brushy-toolchain/env.sh` before any Gradle/adb command (JDK 17, Android SDK,
  platform 35, build-tools 35, emulator AVD `brushy_test` — android-35 x86_64, KVM available).
- Gradle wrapper 8.11.1, AGP 8.7.3, Kotlin 2.0.21, KSP 2.0.21-1.0.28, Compose BOM 2024.11.00,
  Room 2.6.1 (these are already in the local Gradle cache; network also works).
- Version catalog in `gradle/libs.versions.toml`. Single `:app` module.
- `applicationId` / namespace: `hr.brushy.app`. minSdk 26, target/compile 35. Portrait only.
- No INTERNET permission. No analytics / Firebase / ads.
- `org.gradle.jvmargs=-Xmx2g` (several agents may build at once on a 14 GB machine).

## 2. Layers & packages (`app/src/main/java/hr/brushy/app/`)

```
BrushyApp.kt                 Application; owns AppContainer (manual DI)
AppContainer.kt              builds DB, DataStore, repositories, engine, Clock, scheduler
MainActivity.kt              single activity, edge-to-edge, hosts BrushyNavHost
core/
  time/Clock.kt              interface Clock { fun now(): Instant; fun zone(): ZoneId } + SystemClock
  ui/theme/                  Color.kt, Type.kt (Nunito), Shape.kt, Theme.kt (BrushyTheme)
  ui/components/             reusable: BrushyButton (3D yellow/blue/cyan variants), PillChip,
                             StreakChip, ZubiciChip, BrushyCard, PinPad, PinDots, SpeechBubble,
                             BottomNavBar, ChildTopBar, WeekStrip, ProgressRing, Confetti, Bubbles
  ui/mascot/                 MascotRenderer + MascotLayer (Decorator) + EmptyLayer (Null object)
  assets/AssetCatalog.kt     maps logical asset keys → drawable resource ids (one place)
data/
  db/                        BrushyDatabase, entities, DAOs
  prefs/                     SettingsDataStore (pin hash+salt, durationMin, reminder times,
                             tutorialDone, onboardingDone, lastDismissedBreak, goldenUnlocked)
  content/                   ContentLoader (kotlinx.serialization of assets/content/*.json)
  repo/                      ProfileRepository, BrushingRepository, EconomyRepository,
                             QuizRepository, FoodRepository, ShopRepository, SettingsRepository
domain/                      PURE KOTLIN — no android.* imports
  activity/                  RewardableActivity (Template Method: canStart → perform →
                             evaluate → computeReward → recordAndPublish), BrushingActivity,
                             QuizActivity, WeeklyTaskActivity
  events/                    ActivityEventBus (Observer subject) + observers: Wallet, Streak,
                             WeeklyTasks, Progression, ParentAnalytics
  streak/                    StreakCalculator, StreakSnapshot (Memento), StreakRepairService
  economy/                   RewardRules (all numbers from PRODUCT_SPEC), Ledger reasons
  tasks/                     WeeklyTaskGenerator, task definitions
  quiz/                      QuizNode (Composite: Question leaf, Level & Chapter composites),
                             QuizScoring
  mascot/                    LevelRules, MascotMood resolver, Cosmetic slots
  timer/                     TimerEngine (coroutine state machine, injectable clock/ticker)
  parent/                    ParentSettings interface, ParentSettingsProxy (Proxy, PIN session)
feature/
  onboarding/  tutorial/  dashboard/  timer/  streak/  lab/  quiz/  shop/  parent/  levelup/
  (each: XxxScreen.kt + XxxViewModel.kt + UiState; ViewModels get deps from AppContainer)
navigation/                  Routes.kt (all routes defined once), BrushyNavHost.kt
reminders/                   ReminderScheduler (interface) + AlarmReminderScheduler,
                             ReminderReceiver, BootReceiver, NotificationHelper
```

Patterns from thesis ch. 8 must be visible in code with a one-line KDoc naming the pattern:
Observer, Template Method, Composite, Decorator + Null Object, Proxy, Memento.

## 3. Data model (Room)

- `ChildProfile(id=1, name, birthYear, createdAt)`
- `BrushingSession(id, startedAt: Long, endedAt: Long, zoneId: String, localDate: String
  (ISO yyyy-MM-dd), slot: MORNING|EVENING, durationSec, completedQuadrants, completed: Boolean,
  rewarded: Boolean)`
- `CoinTransaction(id, amount: Int, reason: String, refKey: String?, createdAt)` — append-only;
  `refKey` makes awards idempotent (e.g. `streak-bonus:2026-12-07`, `task:2026-W49:ISTRAZIVAC`).
- `RepairedDay(localDate PK, kind: PAID|PARENT, createdAt)`
- `StreakBreakAck(localDate PK)` — breaks the child has seen/dismissed.
- `QuizLevelResult(levelId PK, bestCorrect: Int, perfectAwarded: Boolean, completedAt)`
- `FoodLookup(foodId, localDate, createdAt)` — for the Istraživač task.
- `WeeklyTaskClaim(weekId, taskId, claimedAt)` (task progress is derived from history).
- `OwnedItem(itemId PK, purchasedAt)`, `EquippedItem(category PK, itemId)`.
- Food, quiz, facts, shop catalogue = bundled JSON, loaded in memory (not Room).

Repositories expose `Flow`s; ViewModels never see DAOs. One `clearAllData()`.

## 4. Content JSON contracts (`app/src/main/assets/content/`)

`quiz.json`
```json
{ "chapters": [ {
    "id": "ch1", "title": "Napad Šećerne Vile", "icon": "ice_cream",
    "levels": [ {
        "id": "ch1_l1", "title": "Upoznaj neprijatelja",
        "questions": [ {
            "id": "ch1_l1_q1",
            "text": "O ne! Šećerna Vila je prosula ljepljivi sirup po putu! Što Brushy treba iskoristiti da mu se noge ne zalijepe?",
            "hint": "Čime možemo maknuti ljepljive stvari sa zuba?",
            "answers": [
              { "id": "a", "label": "Četkicu", "icon": "toothbrush" },
              { "id": "b", "label": "Slatkiš", "icon": "candy_cane" },
              { "id": "c", "label": "Sok", "icon": "juice_glass" },
              { "id": "d", "label": "Jabuku", "icon": "apple" } ],
            "correct": "a",
            "explanation": "Za pranje zuba trebamo četkicu, a ne jabuku!",
            "source": "ADA – Brushing Your Teeth"
        } ] } ] } ] }
```
(`explanation` may contain `{chosen}` which the app replaces with the chosen answer label in
the accusative as written in `label`.)

`foods.json`
```json
{ "foods": [ { "id": "apple", "category": "fruit", "name": "Jabuka", "aliases": ["jabuke","jabuku"],
  "score": 10, "icon": "apple",
  "properties": [ {"text": "Izvor vlakana", "good": true}, {"text": "Bogato vitaminima", "good": true}, {"text": "Jača zube", "good": true} ],
  "comment": "Hrskava jabuka čisti zube dok je grickaš!", "source": "ADA; WHO 2017 (Moynihan)" } ] }
```
(`category`: fruit · vegetables · sweets · drinks · dairy · snacks · meals; the Lab picture tiles.)
`facts.json` → `{ "facts": [ { "text": "...", "source": "..." } ] }`

Quiz stories (PRODUCT_SPEC §7.1; models in `data/content/StoryModels.kt`, rules in `StoryRules`):
`stories/cast.json` lists characters and their pose pictures (`<id>/<pose>.webp` under `stories/cast/`, or
`res:<drawable>` for the app's own mascot art). `stories/<chapterId>/story.json` holds the chapter's level
stories (`level`, `intro`, `beforeQuestion` keyed "1".."5", `ending`; panels with `background`,
`characters`, `narration`, `bubbles`, `audio`, `interaction` choice|find), next to its backgrounds and
recordings. The full format is in `docs/stories/AUTHORING_GUIDE.md`. Story art stays in assets (not
`res/`), so a chapter is one self-contained folder; missing pictures draw a stand-in. A debug-only demo
chapter lives in `src/debug/assets/content/stories/ch1/`.

Icon keys are snake_case logical keys resolved by `AssetCatalog`; unknown keys fall back to a
generic icon (never crash). The asset department publishes the list of available keys in
`docs/design/ASSET_MANIFEST.md`.

## 5. Assets contract

- Raster art → `app/src/main/res/drawable-nodpi/` as WebP (lossless for cut-outs with alpha),
  max 1024 px on the long edge (mascot) / 256 px (icons). Names: `mascot_level_1..8`,
  `mascot_golden`, `mascot_standing`, `mascot_sad`, `mascot_celebrating`, `mascot_winking`,
  `mascot_parent`, `mascot_doctor`, `mascot_doctor_thumbs`, `mascot_avatar_*`, `teeth_*`,
  `ic_<key>`, `item_<itemId>`, overlay layers `layer_<itemId>`, trip postcards `journey_<stopId>`
  (lossy WebP, 1024 px wide).
- Fonts → `app/src/main/res/font/nunito_*.ttf`.
- Source/working files stay in `assets-source/`.

## 6. Testing

- Unit tests (JUnit4 + kotlinx-coroutines-test + Turbine) for everything in `domain/` and the
  repositories' transactional logic (Room in-memory via Robolectric).
- Screenshot tests with **Roborazzi** (Robolectric) for every screen in DESIGN_SPEC §4,
  output to `app/build/outputs/roborazzi/`; compare side by side with `/images`.
- Compose UI tests (instrumented, emulator) for: onboarding, a full brushing session with a
  fake fast clock, a purchase, the PIN gate.
- `./gradlew :app:testDebugUnitTest` must be green before any merge.

Commands (after `source ~/.brushy-toolchain/env.sh`):

| What | Command |
|---|---|
| All JVM/Robolectric unit tests (domain, Room, screenshots run in "no-op" mode) | `./gradlew :app:testDebugUnitTest` |
| Record screenshots → `app/build/outputs/roborazzi/*.png` | `./gradlew :app:recordRoborazziDebug` |
| Compare against recorded images (writes `*_compare.png` diffs) | `./gradlew :app:compareRoborazziDebug` |
| Fail on visual difference | `./gradlew :app:verifyRoborazziDebug` |
| One screenshot class only | append `--tests '*ComponentsScreenshotTest*'` |

Screenshot tests live in `app/src/test/java/hr/brushy/app/ui/`; copy `ComponentsScreenshotTest`
(Robolectric `@GraphicsMode(NATIVE)`, `@Config(qualifiers = "w390dp-h…dp-xhdpi")`, compose rule,
`onRoot().captureRoboImage()`). Freeze animations with `compose.mainClock.autoAdvance = false`.
Domain tests use the in-memory fakes in `app/src/test/java/hr/brushy/app/testing/Fakes.kt`
(`FakeClock`, `FakeWorld` = every domain port + the same observer wiring as `AppContainer`); Room
tests build `AppContainer(context, FakeClock, BrushyDatabase.inMemory(context), testDataStore)`.

## 7. Working rules for agents

- Stay inside your assigned files/packages. Shared files (`Routes.kt`, `AppContainer.kt`,
  `libs.versions.toml`, theme, components) are owned by Foundation; feature agents may add
  to them minimally and must say so in their report.
- Strings: one resource file per feature, `res/values/strings_<feature>.xml`.
- Match existing naming and idiom; no drive-by refactors.
- Commit with a plain-sentence message (no conventional-commit prefixes). Do not push.
