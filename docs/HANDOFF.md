# Hand-off: state at 2026-12-04 00:00

For a fresh session that continues the manager role. Read this, then `docs/OVERNIGHT_SUMMARY.md` (what the
owner sees) and `docs/BACKLOG.md`. Delete this file once everything below is merged.

## Owner rules (current)

- **App only until the first MVP is on Play.** Branding, marketing, decks and store copy are parked
  (backlog section "After the first MVP is published"; memory `no-branding-before-mvp`).
- **All art is AI-generated** (no designer): prefer standalone pictures; no new recurring characters, no new
  items worn on Brushy (memory `ai-art-only`).
- **Watch usage.** The owner was frustrated on 2026-12-03 that usage went to research with no visible app
  progress. Spend Claude usage on app work, send screenshots of visible changes, give a usage plan before big
  jobs. Delegate coding to Codex (costs no Claude usage); subagents on `sonnet`.
- Claude reviews, commits and merges into local `main`. Never push. Commit titles are plain sentences; every
  message ends with `Claude-Session: https://claude.ai/code/session_01K2i7Za2urfLSdzPYHB2VBd`. Merges use
  `git merge --no-ff` with a "Merge the …" message.

## Tooling

- **Codex runner:** `bash .claude/codex/run.sh <lane> <branch>` (worktree `../Brushy-<branch>`, prompt
  `.claude/codex/<lane>.md`, writes `<lane>.log` / `<lane>.report.md`). `queue.sh lane:branch …` starts jobs
  while fewer than 3 run, **but 3 parallel Gradle builds ran the 14 GB machine out of memory on 2026-12-03
  (Claude Code killed the jobs).** Run Codex jobs **one at a time**; stop leftover Gradle first:
  `pkill -f '[G]radleDaemon'; pkill -f '[G]radleWorkerMain'`.
- Codex has its own usage limit; it ran out at ~19:00 on 2026-12-03 (reset 22:31). A job that stops halfway
  leaves its partial work uncommitted in the worktree; the `*2.md` prompts tell Codex to review and finish it.
- Every Codex lane prompt ends with "Rules for every Brushy job" (copy it from `spitcard.md`).
- **Verify Codex's claims**: the spit card job said its androidTest compiled but missed two imports.
- **Gradle:** `source ~/.brushy-toolchain/env.sh`, always `--max-workers=2
  -Pkotlin.compiler.execution.strategy=in-process`. Full check: `:app:testDebugUnitTest :app:lintDebug
  :app:compileDebugAndroidTestKotlin` + `python3 -I docs/content/validate_content.py`.
- **Emulator:** `$ANDROID_HOME/emulator/emulator -avd brushy_test -no-window -no-audio -no-snapshot-save
  -gpu swiftshader_indirect -memory 2048`. If it says "multiple emulators", delete the stale
  `~/.android/avd/brushy_test.avd/*.lock`. Stop it with `adb emu kill` before Codex runs (RAM).
- **Screenshots:** `./gradlew :app:testDebugUnitTest -Proborazzi.test.record=true` →
  `app/build/outputs/roborazzi/`.
- **Phone:** OPPO CPH2339, font 1.15. Never change its settings. `connectedDebugAndroidTest` wipes app data.

## State of main (green at 21:18 on 2026-12-03)

Merged today: terms of use in the app, copy renames, welcome screen fit, spit card, Lab long names + pills
from the score, belt/brush art fix. Unit tests, lint, androidTest compile, validator OK; all 15 instrumented
journeys pass on the emulator; debug APK installs. Ready for the owner's phone test (`docs/PHONE_TEST.md`).

## Next, in order

1. **Ask the owner** before restarting the Codex jobs (they were killed by the memory guard). Then, one at
   a time:
   1. `run.sh labback2 lab-back`: Lab back keeps category/search/scroll (partial work in `../Brushy-lab-back`).
   2. `run.sh quizreact2 quiz-react`: Brushy reacts in the quiz (partial work in `../Brushy-quiz-react`).
   3. `run.sh haptics2 haptics`: build `docs/design/HAPTICS.md` (VIBRATE and the parent switch are approved;
      partial work, 42 files, in `../Brushy-haptics`).
   4. `run.sh shopprice shop-price`: reprice the 21 shop items to the real earn rate (~232/125/70 a day),
      plus a spit card screenshot test.
   After each: review the diff, merge, run the full check, tick the backlog, add it to `PHONE_TEST.md`.
2. The owner's phone test, then fix what it finds.
3. Shop C "Put do mora" build: art prompts are in `docs/design/art-prompts/SHOP_C_PROMPTS.md` (owner
   generates the art); route after day 66 still to confirm (Šibenik/Mljet/Osijek vs Rijeka).
4. Not yet done from the overnight plan: a medium code review of the 2026-12-03 merges.

## Waiting on the owner

Voice recordings (`VOICE_SCRIPT.md`, incl. the spit line), journey and shop art, a spitting pose, where to
host the privacy policy and terms, the lawyer's review of the terms (esp. §13), a dentist's sign-off on
Hitni slučajevi, art for 11 foods that use their category picture.
