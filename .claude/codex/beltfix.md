# Task: finish the shop belt art (branch fix-shop, uncommitted work already in the worktree)

The worktree already holds a large uncommitted fix (anchors, BrushLayer, cape/brush/front/crown masks, belt art, ShopArtScreenshotTest). Keep it. Brushes now look right on every form. Belts still have two defects, visible in the hi-res bakes from app/src/test/java/hr/brushy/app/ui/TmpHiResBakeTest.kt:

1. **level_1 (and check every form):** the belt ends in a hard vertical cut inside the body, well short of the body's left edge, and its top edge is cut off in a box shape near the hand. A belt must wrap the waist edge to edge.
2. **level_6 (and check every form):** the belt's right end pokes out past the torso onto the wrist/arm area as a flat clipped tab. It is clipped to the whole silhouette (arms included) instead of the torso.

Fix it robustly, not by nudging anchors per form:
- In tools/mascot_layers.py, generate a per-form torso mask (`mask_torso_<form>`: the body below the head, minus arms, hands, brush and cape) and reference it from anchors.json (e.g. `waist.clip_mask`).
- BeltLayer clips the belt to that torso mask instead of the full base silhouette. Make the belt sprite span wider than the widest torso at the waist so its ends are always the torso's own edges (both ends tuck behind the body outline naturally); keep the buckle centred on the waist anchor and redraw the front (hands + brush) on top as now.
- Re-run TmpHiResBakeTest (it writes PNGs; point its output dir at /tmp so it works in your sandbox) and LOOK at every form × belt: belt touches both torso edges, never crosses arms/hands/cape, buckle visible, no hard cuts. Fix until all 36 are clean.
- Then delete TmpHiResBakeTest.kt (scratch). Keep ShopArtScreenshotTest. Update docs/design/ASSET_MANIFEST.md for the new masks.
- In your final report, list for each form one line on how the belt looks.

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
