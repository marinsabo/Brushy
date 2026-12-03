# Task: owner-approved renames, the welcome screen fit, and the "Ispljuni, ne ispiri" card (2026-12-03)
1. The weekly mission "Savršen dan" (task_savrsen_dan: 3 days with both morning and evening brushing) becomes **"Jutro i večer"**. Update the string, PRODUCT_SPEC §6 and any tests or docs quoting it. Keep the task id and logic.
2. Split the parent page "Hitno i pasta" (behind the PIN):
   - **"Hitni slučajevi"** is its own page: knocked-out permanent tooth first aid, warning signs, the "call the dentist/hitnu pomoć" line, and its sources.
   - The toothpaste fluoride check moves into **"Kako pomoći"** as a section **"Koja pasta?"**, with its sources, next to the existing paste-and-brushing advice. Merge any duplicate sentences. Stay behind the PIN, keep FLAG_SECURE, keep sources and the "reviewed on" line.
   Update the Pregled link rows, the navigation, strings (string ids may be renamed, but update every usage), tests, androidTest journeys, PRODUCT_SPEC and docs/content/CONTENT_NOTES.md.
3. "BRAVO!!!" becomes **"BRAVO!"** everywhere it appears (strings, tests, docs).
4. **Welcome screen fits without scrolling.** On a 360×806 dp phone at font scale 1.15 (the owner's), the "Ja sam roditelj / Ja sam dijete" buttons sit under the navigation bar until the user scrolls. Make the whole first screen, both cards and buttons included, fit at 1.15 and 1.35 without scrolling (shrink the hero mascot and spacing). Add a layout test at 360 dp for both font scales.
5. **Feature "Ispljuni, ne ispiri"** (docs/research/market/TOP_10_FEATURES.md §1, the #1 feature; read it). After the last zone, show one card: Brushy and the line "Ispljuni pjenu, ne ispiri vodom!". It adds no brushing time and auto-advances after ~3 s (no tap needed with wet hands; a tap skips). In Pro pranje mode it comes after the last zone too. In the evening (BEDTIME ending), BRAVO adds "Do jutra samo voda." Fire the existing finish cue as before. Add a voice slot for the line (Brushy govori naming scheme) and add it to docs/content/audio/VOICE_SCRIPT.md. If no "spitting" pose art exists, use the closest existing pose plus a simple foam/water-drop graphic, and list the art need in the report. Tests: the card appears once per finished session, auto-advances, and respects reduced motion.
Keep the standard Croatian of the existing strings: polite "Vi" for parent sentences, no em dashes.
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
