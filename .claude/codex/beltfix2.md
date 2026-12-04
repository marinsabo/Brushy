# Task: one belt detail left (branch fix-shop, uncommitted work in the worktree — keep it)

Your torso-mask belt fix works. One defect remains on every form where the red cape shows in the gap between the legs (clear on level_1 and level_6): that red cape tip cuts a notch into the bottom of the belt buckle, because the cape region is excluded from the torso mask. The cape hangs behind Brushy, so the belt and buckle must be drawn over it there.

Fix in tools/mascot_layers.py: in each torso mask, include the cape pixels that lie horizontally between body pixels on the same row (the leg gap and any other enclosed cape area), but never the cape outside the body outline. Regenerate the torso masks, re-bake all 9 forms × 4 belts (recreate a scratch bake test writing to /tmp, then delete it), and check: buckle whole, no red notch, belt ends still stop at the torso edges, nothing crosses the arms. Run the unit tests and lint. Report in a few lines.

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
