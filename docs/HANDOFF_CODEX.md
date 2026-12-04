# Hand-off to Codex (2026-12-04, evening)

From now on the owner talks to you (Codex) directly. Claude is out of usage for the week. Read this file,
then `CLAUDE.md`, `docs/PRODUCT_SPEC.md` (binding), `docs/ARCHITECTURE.md` and the "Rules for every Brushy
job" in `.claude/codex/common.md`. Older context: `docs/HANDOFF.md` (2026-12-04 00:00, partly stale) and
`docs/TRIAGE_2026-12-04.md` (the v1 plan).

## The owner
Marin, a CS student. Write to him in Croatian if he writes in Croatian. Be blunt and short, with no
flattery. Brushy is a side project, so you write the code and he reviews it. He wants changes he can see
on his phone. Before a big job, tell him roughly how big it is.

## Rules that changed with this hand-off
- **You may commit now**, because Claude isn't there to do it. Commit to local `main` (or a branch, then
  merge). Commit titles are plain sentences that say what was wrong or what changed, with no `feat:`-style
  prefix. **Never push.** Ask before anything outward-facing.
- Before every commit, run the full check. Everything must pass:
  `source ~/.brushy-toolchain/env.sh && ./gradlew -q :app:testDebugUnitTest :app:lintDebug :app:compileDebugAndroidTestKotlin --max-workers=2 -Pkotlin.compiler.execution.strategy=in-process`
  If you touched content JSON, also run `python3 -I docs/content/validate_content.py`.
- Run one Gradle build at a time. Three parallel builds ran this 14 GB machine out of memory. Stop leftover
  daemons with `pkill -f '[G]radleDaemon'; pkill -f '[G]radleWorkerMain'`.
- Still in force: the app stays offline (no network, analytics, ads, accounts or new permissions), the UI
  is Croatian, and the parent PIN gate, FLAG_SECURE and session lock are never weakened. All art is
  AI-generated, so no designer.

## State of `main` (HEAD `ec5f248`)
- **New launcher icon: "Namig"**, the winking tooth. The owner picked it after a test with children. The
  full logo set is in `docs/branding/logo-final/`: SVG masters, Android layers, PNGs, 9 lockups, `USAGE.md`,
  `REPORT.md`, the usage sheet and proofs. The app now uses it through
  `app/src/main/res/mipmap-anydpi-v26/ic_launcher*.xml` and the `ic_launcher_*` drawables.
- Showcase pages (Claude Design canvases, private to the owner):
  - final logo: https://claude.ai/artifact/7sbBLJmi5fGjJaA9ptdt2Z
  - finalists: https://claude.ai/artifact/XxS2S2X6ryRiAj1XKt57GN
  - all candidates: https://claude.ai/artifact/1sM4ZcrQSp4aRQamaLnSAh

  You can't publish to these. Their source files are in `docs/branding/logo-final/artifact/project/` and
  `docs/branding/logo-v2/tools/artifacts/`.
- Merged earlier today: the lively timer, new sounds, haptics, quiz reactions of Brushy, the Lab back fix,
  the Dom and Moj Brushy tidy-ups, the grouped parent settings and the trip postcards.
- No unmerged branches. The old worktrees `../Brushy-*` are leftovers and can be removed with
  `git worktree remove`.

## What the owner does next
Tonight he installs the app on his phone (OPPO CPH2339, font scale 1.15) to see the new icon:
`source ~/.brushy-toolchain/env.sh && ./gradlew -q :app:assembleDebug && adb install -r app/build/outputs/apk/debug/app-debug.apk`
Never change the phone's settings. `connectedDebugAndroidTest` wipes the app's data, so don't run it on
his phone. The checklist for his phone test is `docs/PHONE_TEST.md`.

## Open work (v1 plan from `docs/TRIAGE_2026-12-04.md`, in order)
1. Shop repricing plus a screenshot test of the spit card: the prompt is ready in `.claude/codex/shopprice.md`
   and hasn't been run.
2. Item #7A, transfer to a new device, plus the §11 and privacy policy text. (S)
3. Item #10: a manifest check, an onboarding privacy card and a Privatnost permissions page. (S)
4. Remove the terms of use from the v1 build, but keep the code on a branch. (S)
5. The privacy policy on GitHub Pages. This is a push, so the owner must approve it.
6. Shop "Put do mora": art prompts in `docs/design/art-prompts/SHOP_C_PROMPTS.md`; the owner generates the art.
7. Journey art for six stops (the owner generates the AI art).
8. Verification: a phone check at font 1.35, the instrumented journeys on the emulator `brushy_test`,
   a code review of today's merges, and Roborazzi screenshots.

Waiting on the owner: the voice recordings (`docs/content/audio/VOICE_SCRIPT.md`), the art, a decision on
where to host the privacy policy, a dentist's sign-off on "Hitni slučajevi", and a lawyer's review of the
terms.

## Useful commands
- Emulator: `$ANDROID_HOME/emulator/emulator -avd brushy_test -no-window -no-audio -no-snapshot-save -gpu swiftshader_indirect -memory 2048`.
  Stop it with `adb emu kill` before heavy builds.
- Screenshots: `./gradlew :app:testDebugUnitTest -Proborazzi.test.record=true` writes to `app/build/outputs/roborazzi/`.
- Logo renders: `docs/branding/logo-v2/tools/render.sh` and `sheet.sh` (headless Chrome). Put HTML in a
  `mktemp -d` folder, because Chrome can't read hidden scratch paths.
