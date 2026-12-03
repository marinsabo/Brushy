# Task: fix broken shop item art (owner report from the phone, 2026-12-03)
The owner reports some shop items are broken:
- **Belts** look bad in the shop preview: wrong position, scale or clipping.
- **Toothbrush items** render half as the default toothbrush and half as the new one. The equipped brush is drawn on top of, or merged with, the base pose's built-in brush, instead of replacing it.
Audit EVERY shop item (all 21) in EVERY place it is drawn: the shop grid tile, the item sheet preview, Moj Brushy's wardrobe and main avatar, the Dom avatar circle, BRAVO/celebrations, level-up and the bedtime screen, for all 9 Brushy forms. Read the shared MascotRenderer/MascotCompositor/MascotAnchors and the item art in res/drawable*.
Fix the root causes:
- a brush item must fully replace the base brush (hide or mask the base pose's brush, or use poses without a built-in brush when a brush is equipped);
- anchors and scale per form and per category must place belts, crowns, capes, effects and brushes correctly;
- previews must frame the whole item.
Render a contact sheet of every item × form × context with Roborazzi (save it to build/outputs/roborazzi/shop_audit/) and check it yourself. Add screenshot tests that cover each category on at least 2 forms, plus a test asserting that an equipped brush hides the default brush layer.
Report: the root cause per bug, the items fixed, and any item whose art itself is broken (bad source asset) and needs new art from the owner.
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
