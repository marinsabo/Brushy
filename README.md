# Brushy

Brushy is a Croatian-language Android app that helps children ages 7–11 build a daily tooth-brushing habit. A parent or guardian sets up one child profile per device.

## Features

- A guided two- or three-minute brushing timer that walks children through four quadrants, with morning and evening reminders.
- Brushing streaks and weekly tasks that reward children with Zubići to spend on cosmetics for an evolving mascot.
- Illustrated quizzes and a searchable food lab with facts and Zubi Scores.
- A PIN-protected parent panel for brushing history, streak repair, reminder settings, and data deletion.

## Screenshots

[Welcome](images/First-load-page.webp) · [Dashboard](images/Dashboard.webp) · [Brushing timer](images/Timer-ongoing.webp) · [Quiz](images/Quiz_question.webp) · [Shop](images/Shop.webp)

## Architecture

Brushy uses Kotlin, Jetpack Compose, Navigation Compose, coroutines and Flow, Room with KSP, Preferences DataStore, and kotlinx.serialization for bundled JSON. A manual app container wires repositories and ViewModels to the pure Kotlin domain layer. The app supports Android 8.0 (API 26) and up.

The activity event bus uses **Observer**, rewardable activities use **Template Method**, and the quiz tree uses **Composite**. Mascot layers use **Decorator** and **Null Object**, parent settings use **Proxy**, and streak repair uses **Memento**. See the [architecture and contracts](docs/ARCHITECTURE.md).

## Build and test

Use JDK 17, Android SDK Platform 35, and Build Tools 35. In the provisioned Brushy development environment, load the toolchain before running Gradle or adb. For instrumented tests, start the `brushy_test` emulator or connect an Android device.

```sh
source ~/.brushy-toolchain/env.sh
./gradlew :app:assembleDebug --max-workers=2
./gradlew :app:assembleRelease --max-workers=2  # unsigned, with R8 and resource shrinking
./gradlew :app:testDebugUnitTest :app:lintDebug --max-workers=2
./gradlew :app:connectedDebugAndroidTest --max-workers=2
./gradlew :app:recordRoborazziDebug --max-workers=2
./gradlew :app:compareRoborazziDebug --max-workers=2
./gradlew :app:verifyRoborazziDebug --max-workers=2
```

Roborazzi writes screenshots to `app/build/outputs/roborazzi/`. To run one JVM test class, pass `--tests '*ComponentsScreenshotTest*'` to `:app:testDebugUnitTest`.

## Privacy

Brushy runs entirely offline and requests no Internet permission. All profile data and progress stay on the device. Brushy has no accounts, analytics, ads, or cloud backups. Parents can delete all app data from the parent panel.

## Project structure

- `app/src/main/java/hr/brushy/app/` contains shared UI and assets (`core`), storage and repositories (`data`), business rules (`domain`), screens and ViewModels (`feature`), navigation, and reminders.
- `app/src/main/assets/` contains bundled content and mascot configuration. `app/src/main/res/` contains Android resources.
- `app/src/test/` and `app/src/androidTest/` contain JVM, screenshot, and instrumented tests.
- `docs/` contains product, design, and architecture specifications. `images/` holds design screenshots, and `assets-source/` holds source artwork.
