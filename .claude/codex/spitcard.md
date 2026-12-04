# Task: "Ispljuni, ne ispiri" card (branch f-renames)

Items 1–4 of the earlier renames job are already done and committed on this branch; do only this one.

**Feature "Ispljuni, ne ispiri"** (docs/research/market/TOP_10_FEATURES.md §1, the #1 feature; read it). After the last zone, show one card: Brushy and the line "Ispljuni pjenu, ne ispiri vodom!". It adds no brushing time and auto-advances after ~3 s (no tap needed with wet hands; a tap anywhere skips). In Pro pranje mode it comes after the last zone too. In the evening (BEDTIME ending), BRAVO adds "Do jutra samo voda.". Fire the existing finish cue as before. Add a voice slot for the line (Brushy govori naming scheme) and add it to docs/content/audio/VOICE_SCRIPT.md. If no "spitting" pose art exists, use the closest existing pose plus a simple foam/water-drop graphic, and list the art need in the report. Update PRODUCT_SPEC (the timer/session-end rule, short). Tests: the card appears once per finished session, auto-advances, a tap skips it, the evening line shows only for BEDTIME, and it respects reduced motion. Update any androidTest journey that the extra card breaks (compile it with :app:compileDebugAndroidTestKotlin). Never use performScrollTo while mainClock.autoAdvance = false.

Keep the standard Croatian of the existing strings, no em dashes.
## Rules for every Brushy job
- Read CLAUDE.md, docs/PRODUCT_SPEC.md (binding) and docs/ARCHITECTURE.md first. The Figma in /images is NOT binding.
- Offline app for children aged 7–11 with a Croatian UI. Never add network, analytics, ads, accounts, external links or new permissions. Never weaken the parent PIN gate, FLAG_SECURE, session locking or tapjacking protection.
- Match the surrounding code (naming, comment density, idiom). No drive-by refactors.
- Croatian copy: short sentences, singular "ti" for children, polite capitalised "Vi" for parents, standard Croatian (IHJJ). Number + noun text must use <plurals>. Add new strings to the matching strings_*.xml.
- Where the behaviour changes a product rule, update docs/PRODUCT_SPEC.md in the same change (rules only, short).
- Touch targets ≥ 48 dp. Layouts must work at font scale 1.35 on a 360 dp wide phone. TalkBack labels on every new control.
- Tests: add or adjust Robolectric/Compose tests for new behaviour. Update androidTest journeys that your change breaks.
  Run: source ~/.brushy-toolchain/env.sh && ./gradlew -q :app:testDebugUnitTest :app:lintDebug --max-workers=2 -Pkotlin.compiler.execution.strategy=in-process. Both must pass. (In-process compilation avoids Kotlin daemon crashes while other jobs build in parallel.)
  If you touch assets/content JSON: python3 -I docs/content/validate_content.py must print OK.
- Git metadata is read-only: don't commit. Work only inside your worktree.
- Final report (short): what you built per item, the files changed, the test result, and anything you skipped or that needs an owner decision.
