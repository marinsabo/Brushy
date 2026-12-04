# Overnight summary (2026-12-03 → 12-04)

The owner was away. Claude worked the approved plan, then (at 50 % usage left, owner's instruction) stopped
at what it could surely finish and moved the rest to `docs/BACKLOG.md`. Nothing was pushed; all on `main`.
Main is green: unit tests, lint, androidTest compile and the content validator pass.

## Done

- **Terms of use** (HR + EN, lektor-checked) `docs/TERMS_OF_USE_*.md`, and in the app: the onboarding consent
  link opens the terms + privacy policy; Parent panel → Uvjeti korištenja. The app text matches the doc word for word.
- **Copy renames:** "Hitni slučajevi", "Jutro i večer", "BRAVO!"; the paste check moved to Kako pomoći.
- **Welcome screen** fits a 360 dp phone at font 1.35 without scrolling.
- **"Ispljuni, ne ispiri" card** after the last zone (3 s, tap skips); evening BRAVO adds "Do jutra samo voda."
- **Laboratorij:** long food names fit on 2 lines (tested on the 10 longest); pills are now generated from the
  score (80 foods' pills changed, list in `ZUBI_SCORE_V2_REPORT.md`), and the validator enforces it.
- **Haptics spec** `docs/design/HAPTICS.md` with your two approvals (VIBRATE, parent switch).
- **Shop and reward department:** research, 6 independent catalogues, judge → 3 finalists.
- **Brand redo:** parked by the owner until after the first MVP is published (see the backlog).
- **Phone test checklist** `docs/PHONE_TEST.md` and the updated backlog.

## Not done (in the backlog, top of the list)

- **22:38:** the Codex reruns were killed by Claude Code's low-memory guard (3 parallel builds). They need
  your OK to restart, one at a time (see `docs/HANDOFF.md`).

- **Codex leftovers:** Codex hit its own usage limit at ~19:00. Lab back bug, Brushy in the quiz and the haptics
  build stopped halfway; partial work is safe in their worktrees. Rerun with
  `bash .claude/codex/queue.sh labback2:lab-back quizreact2:quiz-react haptics2:haptics`, then review and merge.
- **Verification:** emulator journeys, code review of today's merges, Roborazzi screenshots.

## Needs you

1. ~~Shop pick~~ decided: C "Put do mora" with the AI-art changes (see the backlog).
   Art prompts ready: `docs/design/art-prompts/SHOP_C_PROMPTS.md` (25 pictures; generate on white, cut out after).
   Decide: the trip after day 66 goes Šibenik (94) → Mljet (105) → Osijek (116)? (one catalogue said Rijeka for 94).
2. **Plug in the phone** and run `docs/PHONE_TEST.md`.
3. Still open from before: voice recordings (`VOICE_SCRIPT.md`, now incl. the spit line), journey art, a
   spitting pose for the spit card, where to host the privacy policy and terms, the lawyer's review of the terms.
