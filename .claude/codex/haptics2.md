NOTE: an earlier run of this task was interrupted (Codex usage limit). Its partial work is uncommitted in this worktree. Review it with git diff, keep what is right, fix what is not, and finish the whole task below.

# Task: build the haptics language (branch haptics)

Build docs/design/HAPTICS.md exactly (read all of it first). The owner approved on 2026-12-03:
- adding `android.permission.VIBRATE` to the manifest (this overrides the "no new permissions" rule below for VIBRATE only; nothing else);
- a parent-panel haptics switch, on by default, next to the existing sound switch.

1. The `Haptics` engine with the named patterns, the tier chain and the evening transform from §3–§8; one instance provided the way the app provides its other app-wide services; Compose access as in §8.
2. Replace every existing haptic call (performHapticFeedback etc., including the reward feedback) with engine patterns, and wire every event family in §5: every pressable control gets KEY_DOWN on press and KEY_UP on release (do it once in the shared button/card components, not per screen), tabs, toggles, answers, count-ups and progress bars that ramp with the value, timer zones and countdown, purchase/equip/level-up/streak/journey/diploma, brushing done.
3. The off/reduced/system-setting rules in §7 and the parent switch (DataStore, Spremljeni podaci list, TalkBack label).
4. Privacy texts: add VIBRATE and the haptics setting to docs/PRIVACY_POLICY_HR.md and _EN.md and to the in-app privacy strings and Spremljeni podaci, short, in the existing style; bump the policy version to 1.2 in all places. Update PRODUCT_SPEC (settings list and a short haptics rule) and docs/COMPLIANCE.md (permissions list).
5. Tests per §8: RecordingHaptics double; assert the pattern per event, the evening transform, the fallback tier selection (fake vibrator capabilities), the parent switch and the system setting silencing everything.

If another branch has meanwhile changed the same files, that is fine: work from main as checked out.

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
