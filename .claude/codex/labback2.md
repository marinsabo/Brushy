NOTE: an earlier run of this task was interrupted (Codex usage limit). Its partial work is uncommitted in this worktree. Review it with git diff, keep what is right, fix what is not, and finish the whole task below.

# Task: back from a food result returns to where the child came from (branch lab-back)

Bug from the owner's phone test (docs/BACKLOG.md, "Back from a food goes to Dom"): in Laboratorij, the system back (gesture and button) from a food result jumps to Dom, so the child must open Lab and the category again.

Fix it so back from a food result returns to the list or search the food was opened from, with the category, the search text and the scroll position kept. Back from that list then behaves as it does today. Find the root cause first (likely the result being a separate destination that pops the Lab graph, or the Lab state living in a composable that leaves composition) and fix it there, not with a BackHandler workaround. Keep the state in the existing ViewModel/SavedStateHandle pattern so it also survives a configuration change and process death where the rest of the app does.

Also check the in-app back arrow on the result screen and Brushy's comment / food-to-food links if any: all paths must behave the same.

Tests: a navigation test for category → food → back (category and scroll kept) and search → food → back (search text kept), using the system back (Espresso.pressBack or the activity's onBackPressedDispatcher). Update any androidTest journey this changes.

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
