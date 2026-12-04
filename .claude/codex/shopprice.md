# Task: reprice the shop to the real earn rate, and a spit card screenshot (branch shop-price)

1. **Shop prices.** The owner picked shop direction C "Put do mora" (docs/design/shop/FINALISTS.md, owner decision at the top; docs/BACKLOG.md shop item). This job does only the repricing of the existing 21 items: they cost 80 500 Zubići in total, which no child can earn (real earn rate ~232 / 125 / 70 Zubići a day for a perfect / one-session / struggling child; verify in code). Keep every item (none dropped, no new items, no art changes). Set new prices from FINALISTS.md's ladder for C so a one-session-a-day child can buy everything in roughly 120 days and a perfect child in roughly 60–70; cheapest items reachable in the first 2–3 days. Update the catalog, PRODUCT_SPEC §5 (economy) and any tests or screenshot fixtures that assert prices. Owned items stay owned; balances are untouched. Put a table old → new price in the report.
2. **Spit card screenshot.** Add a Roborazzi screenshot test for the "Ispljuni, ne ispiri" card (TimerScreens.kt SpitCard), day and at font scale 1.35, in the existing TimerScreenshotTest style.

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
