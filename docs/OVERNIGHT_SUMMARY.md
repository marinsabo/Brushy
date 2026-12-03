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
- **Brand redo:** brief, 36 sourced insights, 12 concepts from 4 independent teams, hard filter → 3 finalists.
- **Phone test checklist** `docs/PHONE_TEST.md` and the updated backlog.

## Not done (in the backlog, top of the list)

- **Codex leftovers:** Codex hit its own usage limit at ~19:00. Lab back bug, Brushy in the quiz and the haptics
  build stopped halfway; partial work is safe in their worktrees. Rerun with
  `bash .claude/codex/queue.sh labback2:lab-back quizreact2:quiz-react haptics2:haptics`, then review and merge.
- **Verification:** emulator journeys, code review of today's merges, Roborazzi screenshots.

## Needs you

1. **Shop: pick A "Štab", B "Zbirka" or C "Put do mora"** — `docs/design/shop/FINALISTS.md`. Judge: C (the only
   reason to keep brushing after day 66 that can't be bought); B if art capacity is tight. Whichever you pick,
   today's prices must drop: the 21 items cost 80 500 Zubići, which no child can earn.
2. **Brand: pick 1 "Do jutra samo voda", 2 "Račun" or 3 "Putokaz"** — `docs/branding/redo/FINALISTS.md`.
   Creative director: Račun as the idea, "Do jutra samo voda" as every asset's sign-off, Putokaz as the
   progress screen. Note C (shop) and Putokaz (brand) fit together.
   Visual comparison (private page): https://claude.ai/artifact/2WvQNEdz1CmCpU33ZJZWK4
3. **Thesis chart 16** reports "[25]" with no unit: what is it? Until then nobody quotes it.
4. **Plug in the phone** and run `docs/PHONE_TEST.md`.
5. Still open from before: voice recordings (`VOICE_SCRIPT.md`, now incl. the spit line), journey art, a
   spitting pose for the spit card, where to host the privacy policy and terms, the lawyer's review of the terms.
