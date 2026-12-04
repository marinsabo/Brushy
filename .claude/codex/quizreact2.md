NOTE: an earlier run of this task was interrupted (Codex usage limit). Its partial work is uncommitted in this worktree. Review it with git diff, keep what is right, fix what is not, and finish the whole task below.

# Task: Brushy reacts in the quiz (branch quiz-react)

Do the backlog item "Brushy must react in the quiz" in docs/BACKLOG.md. Owner: Brushy now "just stands there, has no real purpose".

- Idle: gentle breathing (scale ~2 %) and a blink every few seconds (pose swap or eyelid overlay if the art allows; otherwise a quick vertical squash).
- Correct answer: a jump with squash and stretch and a short cheer bubble ("Točno!" and 2–3 varied lines).
- Wrong answer: an encouraging gesture (tilt, small nod) and a kind bubble, never mocking. A hint nudge bubble after a short idle on a question.
- Streak within the level (3 correct in a row): a bigger cheer and a bubble naming it.
- Use the existing mascot poses (MascotMood etc.) and Compose animation; time each reaction with the haptics and sounds that already fire. Keep each reaction under ~1.2 s and never block input or the 1.5 s auto-advance.
- Reduced motion (the app's existing setting/system flag): pose swap and bubble only, no movement.
- Extend to the timer and Dom only where a hook already exists and it stays small; list what you did not extend.
- Bubbles: new strings in strings_quiz.xml, short, singular "ti", standard Croatian, no em dashes. TalkBack: bubbles announced politely (liveRegion), Brushy itself stays decorative.
- Must still fit the one-screen quiz layout at font scale 1.35 on a 360 dp phone (there is a test for that; keep it green).
- Tests: which reaction fires for correct / wrong / streak / idle hint, and reduced motion shows no animation.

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
