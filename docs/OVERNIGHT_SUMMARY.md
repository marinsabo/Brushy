# Overnight summary (2026-12-03 → 12-04)

The owner was away; Claude worked through the plan the owner approved: finish and verify the
build, the shop department up to the owner's pick, then the brand redo up to the owner's pick.
Nothing was pushed. Everything is on `main` unless noted. Updated as work finishes.

## Done

- Terms of use (HR + EN), lektor-checked: `docs/TERMS_OF_USE_*.md`. In the app: the onboarding
  consent link opens the terms and the privacy policy; Parent panel → Uvjeti korištenja.
- Copy renames: "Hitni slučajevi", "Jutro i večer", "BRAVO!"; the paste check moved to Kako pomoći.
- Welcome screen fits a 360 dp phone at font 1.35 without scrolling.
- "Ispljuni, ne ispiri" card after the last zone (3 s, tap skips); evening BRAVO adds "Do jutra samo voda."
- Haptics spec `docs/design/HAPTICS.md` (owner approved VIBRATE and a parent haptics switch).
- Shop and reward department: research (`docs/design/shop/RESEARCH.md`), 6 independent catalogues
  (ages 7/9/11, game designer, psychologist, brand) and a judge → 3 finalists in
  `docs/design/shop/FINALISTS.md`. Key finding: today's 21 items cost 80.5k Zubići in total, which no
  child can finish at the real earn rate (~232/day at best, ~125 at one brush a day).

## In progress

- Codex: Lab back bug, food follow-ups, Brushy reacts in the quiz, haptics build.
- Brand redo: creative director brief and insights, then concept teams → 3 finalists.

## Needs the owner

1. **Shop: pick A "Štab", B "Zbirka" or C "Put do mora"** (`docs/design/shop/FINALISTS.md`; judge picks C, B if art is tight).
- (more filled in at the end)
