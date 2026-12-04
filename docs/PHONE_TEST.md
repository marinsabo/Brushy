# Phone test checklist (OPPO, owner)

Install (phone plugged in, USB debugging on), from the repo:
`source ~/.brushy-toolchain/env.sh && ./gradlew -q :app:assembleDebug && adb install -r app/build/outputs/apk/debug/app-debug.apk`

Already checked on the emulator (2026-12-03, 21:18): all 15 instrumented journeys pass.
Test at the phone's normal font (1.15) and once at the largest font (1.35).
Mark each line ✓ or write what went wrong.

## Merged 2026-12-03, never seen on a phone

1. **Welcome screen:** "Ja sam roditelj / Ja sam dijete" visible without scrolling, above the navigation bar.
2. **Consent link:** Add child → "Pročitajte uvjete korištenja i politiku privatnosti" opens the terms, then the
   privacy policy; back returns with the typed name and year still there.
3. **Parent panel → Privatnost:** "Uvjeti korištenja" row opens the terms; the last section (Kontakt) is reachable.
4. **Parent guides:** "Kako pomoći" now has "Koja pasta?"; "Hitni slučajevi" (renamed) has the tooth steps and the
   signs, no paste section; both end with "Izvori provjereni 3. prosinca 2026."
5. **Renames:** mission "Jutro i večer"; quiz and BRAVO titles say "BRAVO!".
6. **Spit card:** after the last zone, "Ispljuni pjenu, ne ispiri vodom!" with the finish sound; it moves on after
   ~3 s; a tap skips it; it appears once. Try with sound off and with Pro pranje.
7. **Evening BRAVO** (after 18:00): "Do jutra samo voda." under the good-night line.
8. **Laboratorij:** open long food names (e.g. the longest dishes in each category): the name fits on up to
   2 lines, nothing cut off; the search pills too. Check the pills on a few foods make sense with the score.
9. **Shop items on Brushy** (belt and brush fix): equip each belt and a brush on two different levels; buckle
   whole, nothing half-drawn.
10. **Copy-review leftovers:** "Ispod noktiju" fits the 2×2 quiz answer grid at 1.35.

## Only when the Codex leftovers are merged (see BACKLOG)

- **Lab back:** category → food → system back returns to the category at the same scroll; search → food →
  back keeps the search text.
- **Brushy in the quiz:** breathing and blinking, cheer on correct, kind gesture on wrong, streak bubble; with
  "remove animations" on in Android settings, only poses and bubbles.
- **Haptics:** run the tuning checklist in `docs/design/HAPTICS.md` §10 (it also asks the phone which vibration
  primitives ColorOS supports). Parent panel haptics switch silences everything.
