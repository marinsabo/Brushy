# Hand-off: state at 2026-12-03 17:25

This is for a fresh session that continues the manager role. Read it, then `docs/BACKLOG.md`. Delete this
file once everything below is merged.

## How to work (owner rules from today)

- Claude is the manager. Codex (`codex exec`) codes in git worktrees, and Claude subagents do the judgment
  and language work. Claude reviews, commits, merges into local `main`, and tests on the phone. Never push.
- **Cheapest model per job** (memory `token-budget`): subagents take `model: haiku` for mechanical work,
  `sonnet` for copy, lektor and routine features, and Opus only for hard judgment. Codex takes
  `-m <smaller model>` for mechanical lanes.
- **The runner** writes a prompt to `<scratch>/lanes/<lane>.md`, appends `common.md`, then runs
  `codex exec --cd ../Brushy-<branch> -s workspace-write -c 'sandbox_workspace_write.network_access=true' -o <lane>.report.md - < <lane>.md`.
  The old runner script and `common.md` were in the old session's scratchpad: copy `common.md` into the
  new scratchpad, or rewrite it from the rules below.
- **Shared rules for every lane (`common.md`):**
  - match the surrounding code;
  - no network or analytics;
  - never weaken the parent gate, FLAG_SECURE or session locking;
  - Croatian UI;
  - tests for every change;
  - `python3 -I docs/content/validate_content.py` must print OK;
  - don't commit.
- **Gradle:** `source ~/.brushy-toolchain/env.sh`, always with
  `--max-workers=2 -Pkotlin.compiler.execution.strategy=in-process`, and at most 2 builds at once (14 GB of
  RAM). Kill stray workers with `pkill -f '[G]radleWorkerMain'`. Never use `performScrollTo` while
  `mainClock.autoAdvance = false`.
- **Phone:** OPPO CPH2339, serial F6IFORRCKVRK9D6X, font scale 1.15. Never change its settings.
  `connectedDebugAndroidTest` (14 journeys) wipes the app's data. Parent screens are FLAG_SECURE, so their
  screenshots come out black.
- **Commits:** titles are plain sentences, and every message ends with the line
  `Claude-Session: https://claude.ai/code/session_01K2i7ZXG6myqhsH1GnMK8Wv`. Merges use `git merge --no-ff`
  with a "Merge the …" message.

## Three worktrees with unfinished work (all uncommitted unless noted)

1. **`../Brushy-f-zubi` (branch f-zubi): Zubi Score v2 and 60 new foods.**
   - The Codex work is committed (b790f7b); 328 tests passed.
   - The copy editor's 138 changes to `foods.json` are uncommitted (logged in COPY_REVIEW.md, "Faza 4").
   - **Next:**
     1. commit the copy changes;
     2. run `hr-lektor` (sonnet) on `foods.json` (hand-over list at the end of Faza 4). The lektor started,
        but the session limit cut it off, so check `git diff` for partial LEKTURA.md "Faza 4" edits;
     3. run the unit tests and merge.
   - The open food-text follow-ups are in BACKLOG ("Food texts (copy pass 4) follow-ups").
2. **`../Brushy-fix-shop` (branch fix-shop): broken shop item art.** The owner reported belts that look bad
   in the preview, and an equipped toothbrush showing half the default brush and half the new one.
   - Codex changed 43 files: anchors, MascotCompositor/Renderer, regenerated belt art, brush/cape/front masks,
     new crown masks, `tools/mascot_layers.py`, and a new `ShopArtScreenshotTest`.
   - A Claude agent then started finishing it (it was looking at the full-figure belts on levels 1 and 6),
     and the limit cut it off too.
   - **Next:** review the diff, render the contact sheet (every item × form × context), and look at every
     belt and brush yourself. Then run the tests, commit and merge, and check on the phone.
   - The prompt is "Task: fix broken shop item art" in BACKLOG; the full prompt is in the old scratchpad
     `lanes/shopfix.md`.
3. **`../Brushy-f-renames` (branch f-renames): five owner-approved items.** A Claude agent made 18 changes
   before the limit, so check what is done:
   1. "Savršen dan" → "Jutro i večer" (the string, PRODUCT_SPEC §6 and tests; keep the task id);
   2. split "Hitno i pasta":
      - "Hitni slučajevi" (knocked-out tooth, warning signs, the line to call hitnu pomoć) stays its own
        page behind the PIN;
      - the toothpaste ppm check moves into "Kako pomoći" as "Koja pasta?";
      - keep the sources and the "reviewed on" line;
   3. "BRAVO!!!" → "BRAVO!" everywhere;
   4. the Welcome screen fits at 360 dp, font 1.15 and 1.35, without scrolling. The "Ja sam roditelj / Ja
      sam dijete" buttons were under the navigation bar. Add a layout test;
   5. the "Ispljuni, ne ispiri" card (TOP_10_FEATURES §1):
      - after the last zone, Brushy shows "Ispljuni pjenu, ne ispiri vodom!" and the card auto-advances
        after about 3 s (a tap skips it);
      - the evening BRAVO adds "Do jutra samo voda.";
      - add a voice slot plus a VOICE_SCRIPT line;
      - tests;
      - list the art needs.

After all three are merged: run the full checks (unit, lint, androidTest compile, the validator), install
on the phone, run `connectedDebugAndroidTest`, and do a quick visual check of the shop, Lab and Welcome.
Then update `docs/REVIEW_2026-12-03.md`, or write a new review, for the owner.

## Then the backlog, in this order (owner: no new ideas until the list is done)

1. Lab back navigation bug (S).
2. Food-text follow-ups: name wrapping and pills derived from the score (M).
3. Brushy reacts in the quiz (M).
4. **Haptics design language** (L, research first; the owner calls it "make it or break it").
5. Terms of use draft (S).
6. Shop and reward design department (L, agency process).
7. Branding and deck redo with the new team (L, agency process, `creative-director` first).
8. The remaining top-10 features (each needs an owner decision first).

Waiting on the owner:
- the voice recordings (VOICE_SCRIPT.md);
- the 6 journey postcards (prompts in `docs/design/art-prompts/JOURNEY_POSTCARDS.md`);
- a dentist's sign-off on Hitni slučajevi;
- where to publish the policy;
- art for 11 foods that use their category picture (`docs/content/ZUBI_SCORE_V2_REPORT.md`).
