# Task: food texts follow-ups (branch food-fix)

Do the backlog item "Food texts (copy pass 4) follow-ups" in docs/BACKLOG.md. Read docs/content/ZUBI_SCORE.md (§7, the pill trigger table) and docs/content/ZUBI_SCORE_V2_REPORT.md first.

1. **Cut-off names.** 66 of the 168 food names are cut off on the Lab result screen at font scale 1.35 on a 360 dp phone. Give the name up to 2 lines with a step-down auto-size before ellipsis, and do the same for the match pills. Add a Robolectric test that renders the result screen for the 10 longest names at 1.35 and asserts nothing is truncated (TextLayoutResult.hasVisualOverflow false).
2. **Derive the pills from the score components.** Move pill selection into zubi_score.py (the script that computes the scores) from the §7 trigger table, so pills can never contradict the score. Regenerate the pills for all foods. That fixes the known breaks: "Dodani šećer" on 4 foods under the limit, "Ima žitarica" as the only green pill on red foods, "Dobro uz obrok" under 15 g starch, and decide the trigger for the new "Malo se lijepi" pill (add it to the §7 table). List every food whose pills changed in the report.
3. python3 -I docs/content/validate_content.py must print OK; make it also check that pills match the §7 triggers.

Do not change scores, names or the food texts themselves. Keep the standard Croatian of the existing strings, no em dashes.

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
