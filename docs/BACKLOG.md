# Brushy backlog

The owner's to-do list. Work runs top to bottom unless the owner reorders it. Cost is a rough
estimate of Claude usage: S is small, M medium, L large, XL very large. Codex jobs cost almost no
Claude usage.

## In progress (2026-12-02)

- [x] Codex: replace the launcher icon with the sparkle-tooth-pro logo, then install it on the phone and check it. (S)
- [x] Codex: finish the interrupted unit and instrumented test suite, then review and merge it. (S)
- [x] Codex: UX_AUDIT bugs A1–A14 and polish B1–B14, then review, merge and test on the phone. (M)
- [x] Codex: approved redesigns C1–C13, then review, merge and test on the phone. (M)
- [x] Full test on the phone at font 1.35, then ping the owner to test. (M)
- [x] Language phase 2 (hr-copy-editor, then hr-lektor): `strings*.xml`, the privacy text, and quiz `ch1_l1_q1`. (L)
- [x] Croatian plurals, wording follow-ups, and a fixed `hr` app locale. (S)
- [x] Structure audit (`docs/design/UX_STRUCTURE_AUDIT.md`), market brief, top 10 features, brand guidelines, 6 pitch decks, Zubi Score formula and nutrient data.

## Building now (2026-12-03, owner-approved)

Owner decisions: all of S1–S16; the S11 daily quiz (+~15 Zubići a day) and the S13 first-day free cape; the 66-day
diploma counts 66 brushed days in total (not a streak); Brushy's voice comes from recorded clips (chimes until then);
Hitno i pasta lives behind the parent PIN.

- [x] Codex wave 1, child: S3, S14, S1, S6, S7, S13, S16.
- [x] Codex, parent: S9, S4, S15, then Hitno i pasta.
- [x] Codex: Brushy govori (audio timer, chimes, voice-clip slots, `VOICE_SCRIPT.md` for the owner to record).
- [x] Codex wave 2, child: S2, S5, S8, S10, S11, S12. Then Put od 66 dana (needs S5).
- [x] Codex: Brushy ide zubaru (after the parent wave).
- [x] Codex: "Ispljuni, ne ispiri" card after the last zone (top-10 feature #1). Art and voice clips still needed.
- [x] Zubi Scores for all 168 foods → owner approval → into foods.json, then a copy and lektor check.
- [x] (2026-12-06: covered by `LabFoodNameLayoutTest` and `QuizQuestionLayoutTest` at 1.35, which check every bundled food and question; both pass) Open questions from the copy review (long names now have a Robolectric test; the rest is in `docs/PHONE_TEST.md`): check that long food names and pills fit at 1.35, and that "Ispod noktiju" fits the 2×2 answer grid. (S, during the phone test)

## From the owner's phone test (2026-12-03)

- [x] **Bug: equipping an item does nothing.** Bought "Iskrice"; applying it changed nothing and it is
  not shown anywhere. Find out why equipped cosmetics don't render on Brushy (dashboard avatar,
  celebration, level-up), fix it, and add a test that equipping changes the rendered avatar. (S–M)
- [x] **Tap Brushy on Dom → "Moj Brushy".** The big avatar circle is not clickable. Proposal for the
  owner (builds on S5, which is in progress): tapping the avatar opens Moj Brushy. It shows the
  current Brushy form for the child's level with everything equipped, the level and the next form,
  the wardrobe (owned items, tap to put on or take off, with a live preview) and a savings goal for the
  next item. A small "tap me" bounce on Dom the first time hints that the avatar is tappable. (M)
- [x] **Remove AI-style copy.** Go through all strings, quiz, foods, facts and the parent texts, and
  remove em dashes (—), "not X, but Y" constructions, stacked colons, filler like "simply" or "just",
  and other tells of machine-written text. Spaced en dashes (–) that the IHJJ norm requires in
  Croatian stay. Run by hr-copy-editor, then hr-lektor. (M)
- [x] **Bigger rewards for real achievements.** When the child finishes brushing (and at milestones:
  streak days, level-up, 66-day diploma, a finished quiz level), make it feel great: a short
  celebration animation (confetti or stars, Brushy reacting), a success sound, and a haptic pattern.
  Scale it to the moment: brushing done is the biggest every time, milestones bigger still, and small
  things (a correct answer) get a light tick. Rules: reward the behaviour (brushing) consistently, no
  random loot-box rewards, respect the sound/silent settings, keep the evening version calmer so it
  doesn't wake the child up before bed, and keep the whole thing under ~3 s with a tap to skip. (M)
- [x] **Quiz fits on one screen.** The question and all answers must be visible without scrolling, on
  a 360 dp phone at font scale 1.35. The hint is hidden until the child taps the hint button, then it
  shows over or in place of the space it needs. Shrink spacing and the answer layout as needed, and
  keep 48 dp touch targets. (S–M)

- [x] **Welcome screen:** on the owner's phone (font 1.15) the "Ja sam roditelj / Ja sam dijete" buttons sit
  under the navigation bar until the child scrolls. Make the first screen fit without scrolling, or make
  the buttons the first thing visible. (S)
- [x] Copy pass 3 follow-ups: "Pitanje dana" stays (owner). Renames proposed for "Savršen dan" and
  "Hitno i pasta", plus "BRAVO!!!" vs "BRAVO!", waiting for the owner. (S)
- [x] **Bug: broken shop item art** (owner, phone): belts look bad in the preview, and an equipped toothbrush
  shows half the default brush and half the new one. Codex is auditing all 21 items × 9 forms × every
  place they are drawn. (M)
- [x] **Terms of use (HR + EN):** providers Kiara Lemac and Marin Sabo (31000 Osijek); free, offline, no
  ads and no in-app purchases (permanent, owner 2026-12-03); no warranty; does not replace a dentist;
  Croatian law. Draft, then hr-lektor. (S) Done: `docs/TERMS_OF_USE_*.md`. Codex is adding them to the app.
- [ ] **A lawyer reviews the terms before the app is published** (owner, 2026-12-03), especially §13 (court and
  consumer jurisdiction).
- [ ] **Publish the privacy policy (and later the terms)** at a public HTTPS URL for Play. Where: owner
  decides later. (S)
- [ ] Owner decisions recorded 2026-12-03: no mentors and no faculty logos anywhere in the app, the decks or
  the store listing (they get credit in the thesis only). The thesis may still be cited as a source. The
  "free, no ads, no in-app purchases" promise is permanent and may be used in the listing and decks.
- [ ] Owner recordings for Brushy govori: `docs/content/audio/VOICE_SCRIPT.md` (16 lines incl. Pro pranje).
- [ ] Art for journey stops Pula, Split and Dubrovnik (`journey_<id>`), and better art for the first three.

- [ ] **Shop and reward design department: decide what the shop sells.** The current 21 items (capes,
  belts, crowns, brushes, effects) were the owner's first ideas, not a researched set. Run it like the
  branding process:
  - **Research:** what children aged 7–11 actually value in collectible and cosmetic rewards (games and
    apps they use, collecting and identity, ownership and self-expression, social proof without
    networking), plus the evidence on reward design for habit apps (what keeps motivation after the
    novelty fades, and the over-justification risk of extrinsic rewards).
  - **Independent idea teams** from different angles: a child persona per age (7, 9 and 11), a game
    designer (progression and economy), a child psychologist (healthy motivation, no compulsion
    loops), and the brand (Brushy as a superhero tooth vs. Šećerna Vila). Each brings a full item
    catalogue: item types beyond cosmetics (e.g. Brushy's room or base, companions, story unlocks,
    journey postcards, titles), price tiers, and what unlocks by behaviour vs. by Zubići.
  - **A judge** scores the catalogues on motivation over 66+ days, fit with the economy (PRODUCT_SPEC §5),
    the cost to make the art, ethics (no loot boxes, no pay-to-win, no FOMO timers), and the brand.
  - **The owner picks.** Then the art brief, the economy rebalance, and the build.
  Cost: L. Run it after the shop art fix lands, so the renderer is solid.
  Status 2026-12-03: research, 6 catalogues and the judge are done (`docs/design/shop/FINALISTS.md`).
  **Dropped 2026-12-07:** the owner dropped "Put do mora"; the shop focuses on items. Was: owner picked C "Put do mora" (2026-12-03), with two changes for AI-only art:** no new recurring character
  (Vila Voćka only on one or two postcards, or dropped); the items Brushy wears stay as they are now, repriced
  to the real earn rate (~232 / 125 / 70 Zubići a day); every new reward is a standalone picture (postcards,
  souvenirs, stickers) or a title. Next: the AI art prompt list, the repricing, then the build. (M)
- **Art constraint (owner, 2026-12-03): all art is AI-generated; no graphic designer.** Prefer standalone
  pictures over anything layered on Brushy or a character drawn many times.

- [ ] **Owner rule (2026-12-03): no new ideas until this list is done.** Finish what is here first.
- [x] **Codex leftovers (next session first).** Done 2026-12-06: every worktree was merged into main and removed. Codex hit its usage limit at ~19:00 on 2026-12-03; three jobs
  stopped halfway, their partial work is uncommitted in the worktrees `Brushy-lab-back`, `Brushy-quiz-react` and
  `Brushy-haptics`. 2026-12-04: lab-back merged; quiz-react finished by Codex (uncommitted, to review);
  haptics stopped again halfway. No more parallel Codex runs: Claude finishes these itself. (S–M)
- [ ] **Verification left from the overnight plan:** run the instrumented journeys on the `brushy_test` emulator
  (never run since the spit card, terms and food merges; they only compile), a medium code review of the
  2026-12-03 merges, and Roborazzi screenshots of every screen (the brand decks need them). (M)
- [x] **Bug: back from a food goes to Dom.** In Laboratorij, the system back from a food result jumps to Dom,
  so the child has to open Lab and the category again. Back must return to the list or search the food was
  opened from, keeping the category, the search text and the scroll position. Add a navigation test. (S)
- [x] **Haptics: a full haptic design language** (built 2026-12-04; tuning on the owner's phone still to do) (owner: "make it or break it"; every button must feel like a
  real physical button). Run it as a serious, research-first job:
  - **Research:** how Duolingo designs haptics (talks, posts, teardown of the app: distinct patterns per
    event, haptics that follow what is on screen, e.g. rising strength as a bar fills); Android's
    `VibrationEffect.Composition` primitives (CLICK, TICK, LOW_TICK, THUD, SPIN, QUICK_RISE, SLOW_RISE,
    QUICK_FALL), amplitude control and the fallbacks on phones without them (the owner's OPPO);
    `View.performHapticFeedback` constants; and children's sensory design.
  - **Spec** (`docs/design/HAPTICS.md`): one pattern per event family:
    - every button press (down and up, like a real key) and tab switch;
    - correct answer vs. wrong answer (gentle, never punishing);
    - Zubići count-up and progress bars that ramp with the value;
    - timer zone changes and the countdown;
    - purchases and equips, level-up, streak, journey stop, diploma.
    No monotone buzz, and it respects the system haptics setting.
  - **Build:** one `Haptics` engine with named patterns, used everywhere; unit tests on which pattern fires.
  - **Phone test with the owner,** tuned by feel. (L)
- [x] **Brushy must react in the quiz** (owner: now it "just stands there, has no real purpose"). Brushy
  needs to animate like a living character: idle breathing and blinking; a jump or cheer on a correct
  answer; an encouraging gesture on a wrong one; short speech bubbles that react to what happened, e.g.
  "Točno!", a hint nudge, the streak in the level. Use Compose motion (squash and stretch, tilt, bounce) plus
  pose swaps, timed with the haptics and sounds. Reduced motion shows the pose and bubble. Extend it to the timer
  and Dom where it fits. (M)
- [x] Food texts (copy pass 4) follow-ups: 66 of the 168 food names are cut off on the Lab result screen at
  1.35 (give the name 2 lines or auto-size it, and do the same for the match pills); pills that break the
  ZUBI_SCORE §7 trigger table ("Dodani šećer" on 4 foods under the limit, "Ima žitarica" as the only
  green pill on red foods, "Dobro uz obrok" under 15 g starch, the new "Malo se lijepi" pill); derive the
  pills from the score components in zubi_score.py instead of by hand. (M)

## Next

### 1. Full UX audit of the whole app, including structure (not only screens)
The Figma layout was a direction, not the design. Audit the app as built: navigation and
information architecture, screen hierarchy, missing entry points (for example, there is no
dedicated Dashboard button in the bottom navigation), flow lengths, consistency across screens,
and the parent area.
- The output is numbered proposals with sketches, so the owner picks which to build.
- It covers the whole app, including the parent area and the screens the first audit skipped.
  The first audit (docs/design/UX_AUDIT.md) covered child screens and onboarding at screen level.
- Agent: `ui-ux-designer`, run on the phone. The implementation goes to Codex. Cost: L.

### 2. Market research and brainstorming department → top 10 features
- **Research:** the target audience is children aged 7–11, parents, schools and dental
  professionals in Croatia and the EU. Cover:
  - competitor brushing and kids' health apps;
  - what parents pay for and trust;
  - what schools and dentists would recommend;
  - the gaps in the market.
  Sources are the web plus `docs/research/` (the thesis and survey).
- **Brainstorming:** several agents with different perspectives (child, parent, dentist,
  teacher, product strategist) generate ideas independently. A critic and judge agent then
  scores each idea on genuine value, fit with the offline/no-tracking principles, effort, and
  market position.
- **Output:** only the top 10 feature ideas, each with its value, evidence and rough effort.
- Agents to create first: `market-researcher`, `brainstormer` (run with different personas) and
  `feature-judge`. Cost: XL. It can be split into the research first and the brainstorm later.

### 4. Update the Laboratorij food database: more foods plus a science-backed scoring formula
The owner confirmed the scope on 2026-12-02: both parts.

1. **Scoring formula.** Replace the hand-assigned Zubi Scores with a documented, reproducible
   formula built from published evidence on cariogenicity and erosion. Candidate inputs:
   - free sugar per 100 g or per serving (WHO free-sugar guidance);
   - stickiness and retention time;
   - acidity and pH, which drive erosion;
   - how often it is eaten and whether it comes with a meal;
   - protective factors: calcium, phosphate and casein (cheese), fibre and chewing that
     stimulates saliva, and xylitol.
   Cite each weight, for example the cariogenic potential index and food cariogenicity studies,
   ADA and EAPD guidance, and erosion studies of pH and titratable acidity. Write it up in
   `docs/content/ZUBI_SCORE.md` (method, sources, limitations), and implement it as a script
   that computes the scores from per-food nutrient data, so the scores are reproducible and
   auditable.
2. **More foods.** Add the foods Croatian children actually eat: school snacks, typical Croatian
   dishes and drinks, and brands as search aliases. Take the nutrient data from a citable source
   (for example the Croatian food composition tables or USDA FoodData Central), record that
   source per food, and recompute every score, old foods included, with the formula.

- Constraints: `python3 -I docs/content/validate_content.py` must print OK. The property pills
  and Brushy comments must match the computed score. Then the hr-copy-editor and hr-lektor check
  the new texts.
- Agents: a researcher for the formula and its sources, then Codex for the script and data entry.
  Cost: L.

## Make the app feel alive, before v1 (owner-picked, 2026-12-06)

Built 2026-12-06 (unit tests green; not yet seen on the phone). The six new Dom greetings and the wardrobe line still need hr-copy-editor and hr-lektor.
Queued after the open pre-v1 items above. Respect reduced motion, the sound/silent settings and the
calmer evening rule. New copy goes through hr-copy-editor, then hr-lektor.

- [x] **Morning and evening on Dom.** Dom has no time of day today. Morning: a warm tint and "Dobro jutro,
  <ime>!"; evening: a dimmer tint and a line like "Još zubići pa spavanje". Tints are drawn in code, no new
  art. Use the same morning/evening boundaries as the reminders and day rules. (S)
- [x] **Sleepy Brushy in the evening.** After about 20:30, hold the lids half closed and blink slower,
  reusing the eyelids in `core/ui/mascot/MascotLife.kt`. (S)
- [x] **Squish on tap in Moj Brushy.** Tapping Brushy there gives a squash-and-stretch, `brushy_boop.wav`
  and a light haptic. (On Dom a tap still opens Moj Brushy.) (S)
- [x] **Zubići counter counts up.** After a reward, the balance on Dom rolls up from the old to the new
  value with `brushy_coin_tick.wav`, instead of jumping. (S)
- [x] **Week strip comes alive.** Today's dot pulses gently until the child has brushed, then fills
  with a small pop when it becomes done. (S)
- [x] **Empty states with Brushy lines.** Give the empty and blocked states (no foods found in Laboratorij,
  not enough Zubići in the shop, and the like) a short Brushy line instead of plain text. (S)

## After the first MVP is published (owner, 2026-12-03)

Branding and marketing are parked: the owner called the brand redo a missed direction and wants all time,
focus and usage on the app until the first MVP is on Play. Do not start any of this before then. The work
done so far stays in `docs/branding/redo/` for later (brief, 36 insights, 12 concepts, 3 finalists; note the
owner's objection that a brand for a children's app must be judged from the child's side first).

- [ ] (parked) **Redo the brand book and all 6 pitch decks: the first versions are generic and not convincing.**
  The owner rejected them on 2026-12-03 as boilerplate. They don't use what makes Brushy
  impossible to fake: the whole thesis (survey design, numbers, quotes, hypotheses), the working
  app, the Zubi Score formula and the competitor gaps. The old team is retired (`brand-strategist`
  removed). The new team:
  - `creative-director`: finds one big idea from the research, rewrites `BRAND_GUIDELINES.md` around
    it (voice with "Tako / Ne" examples, signature devices, slogans, a strict claims policy), and
    writes a brief per audience: who is in the room, what they must believe, the one sentence to
    remember, the 3 strongest proofs, and the storyline as headline sentences.
  - `deck-builder`: one per audience. It writes the headline story first, builds one idea and one
    real visual per slide (survey charts, real screens from the current build, the habit loop, the
    Zubi Score worked on a real food, the 66-day path) and writes speaker notes.
  - `concept-team`: 4+ independent teams, each from one angle, deliver 3 concepts each to the hard filter.
  - `deck-critic`: scores each deck as its toughest listener (specificity, story, proof, truth,
    audience fit, craft); a deck ships only at ≥ 4/5 on every score with no truth issues.
  The lesson is how Kravopis got there, not what it looks like. It ran as an agency: a written brief,
  many genuinely different options, hard tests (it must be obvious after one explanation and sound
  natural to a local ear), the owner picking from finalists, and only then a brand book and content
  built from the winning idea. Brushy's first pass skipped all of that: one agent wrote the guidelines
  in one go, and the decks went straight to slides. The new process: brief → discovery of 20+ research
  insights → at least 4 independent concept teams → the hard filter → 3 finalists for the owner →
  brand book → deck briefs → decks with the critic gate. Use real screenshots, which need the current build on the phone or Roborazzi. Cost: L–XL
  in Claude usage, so run it after the current build work, or split it into one deck per session.
  Status 2026-12-03: brief, 36 insights and 12 concepts from 4 teams are in `docs/branding/redo/`; the hard filter
  and 3 finalists are in `docs/branding/redo/FINALISTS.md`. **Owner: pick one.** Then the brand book, deck briefs and decks.


### (parked) Marketing department → brand guidelines → pitch decks
No social media. The channels are regular pitches of the research and the app to academic
institutions and at health and tech conferences.
- **Step 1, the brand and marketing guidelines:**
  - the logo (sparkle-tooth-pro) and its usage rules;
  - colours and typography;
  - voice and tone per audience;
  - messaging pillars;
  - claims we may and may not make (health claims must be backed by sources);
  - privacy as a selling point.
  Output: `docs/branding/BRAND_GUIDELINES.md`.
- **Step 2, pitch decks built on those rules,** one per audience:
  - colleges and academic institutions (the research angle);
  - schools (classroom use);
  - children (a short, playful deck);
  - parents;
  - health conferences (dental and public health);
  - tech conferences (offline-first, privacy, Android).
  Tool: the Slides artifact type, which exports to .pptx and PDF.
- Agents: reuse `brand-strategist`, and add `pitch-writer` and `deck-designer`. Cost: L for the
  guidelines, plus M per deck.


## Done (recent)

- Security hardening of the parent gate, with tests.
- Logo concepts, rounds 1 and 2. The owner chose sparkle-tooth-pro.
- UX audit on the phone (docs/design/UX_AUDIT.md), plus fixes for small screens and large fonts.
- Croatian copy and lektor pass, phase 1 (quiz, foods, facts).
- Privacy and compliance pass, with the controller details filled in.
