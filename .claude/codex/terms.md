# Task: show the terms of use in the app (branch terms)

The onboarding consent checkbox says the parent accepts "uvjete korištenja i politiku privatnosti", but its link opens only the privacy policy, and the terms exist nowhere in the app. The approved terms are in docs/TERMS_OF_USE_HR.md (binding text, already checked by the lektor).

1. Add the terms to the app as strings (a new strings_terms.xml, `terms_*` keys, one heading + paragraph pair per section, built like the existing `privacy_h_*` / `privacy_p_*` strings). Copy the Croatian text word for word; do not reword it. Turn markdown into plain text (no ** or links; "Politici privatnosti" stays as plain text).
2. Show them on a Uvjeti korištenja screen built like the existing privacy policy screen (same components, scrolling, headings with heading() semantics, version line).
3. The onboarding consent link must give access to both documents: either two separate tappable links ("uvjete korištenja" and "politiku privatnosti", each its own ≥ 48 dp target with a TalkBack label), or one screen showing the terms followed by the privacy policy. Pick the one that works best at font scale 1.35 on a 360 dp phone, and say which in the report.
4. In the Parent panel, add a "Uvjeti korištenja" row next to the existing privacy policy entry.
5. Update PRODUCT_SPEC (onboarding consent and the parent panel list, short) and docs/COMPLIANCE.md where it says the dental disclaimer "is in the terms".
6. Tests: the consent link reaches the terms and the privacy policy; the Parent panel row opens the terms; the last section (Kontakt) is reachable by scrolling at font scale 1.35. Update androidTest journeys that break (compile with :app:compileDebugAndroidTestKotlin). Never use performScrollTo while mainClock.autoAdvance = false.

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
