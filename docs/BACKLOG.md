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

- [ ] Codex wave 1, child: S3, S14, S1, S6, S7, S13, S16.
- [ ] Codex, parent: S9, S4, S15, then Hitno i pasta.
- [ ] Codex: Brushy govori (audio timer, chimes, voice-clip slots, `VOICE_SCRIPT.md` for the owner to record).
- [ ] Codex wave 2, child: S2, S5, S8, S10, S11, S12. Then Put od 66 dana (needs S5).
- [ ] Codex: Brushy ide zubaru (after the parent wave).
- [ ] Zubi Scores for all 168 foods → owner approval → into foods.json, then a copy and lektor check.
- [ ] Open questions from the copy review: check that long food names and pills fit at 1.35, and that "Ispod noktiju" fits the 2×2 answer grid. (S, during the phone test)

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

### 3. Marketing department → brand guidelines → pitch decks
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

## Done (recent)

- Security hardening of the parent gate, with tests.
- Logo concepts, rounds 1 and 2. The owner chose sparkle-tooth-pro.
- UX audit on the phone (docs/design/UX_AUDIT.md), plus fixes for small screens and large fonts.
- Croatian copy and lektor pass, phase 1 (quiz, foods, facts).
- Privacy and compliance pass, with the controller details filled in.
