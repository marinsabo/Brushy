# Brushy: discovery insights

Mined 2026-12-03. Each insight is one sentence and carries its exact source. Survey figures are
n = 70, OŠ Mitnica (Vukovar), grades 2 to 4, January 2026, self-reported, one school.

Source key. "Thesis" = `docs/research/Brushy_cijeli-final_ISPRAVLJENO.txt` (section numbers are the
thesis's own; "Graf." = the numbered chart in section 6). "Market" = `docs/research/market/MARKET_BRIEF.md`.
"Spec" = `docs/PRODUCT_SPEC.md`. "Zubi" = `docs/content/ZUBI_SCORE.md`. "Top10" =
`docs/research/market/TOP_10_FEATURES.md`. "Backlog" = `docs/BACKLOG.md`.

## A. What the children said

**N1.** Children skip brushing because they forget (39 %) or are tired (37 %), ahead of boredom (27 %), so the enemy is 20:30 on a tired evening, not ignorance. (Thesis 6.2 Graf. 3 and 6.7 Graf. 15; 9.1.2.)

**N2.** 85 % of the same children correctly named sweets and fizzy drinks as harmful, yet the thesis found they were unsure about fruit, vegetables, milk and bread, so they know the villain but not the rest of the cast. (Thesis 6.6 Graf. 9.)

**N3.** 97 % brush with no adult helping, at an age when the clinical literature the thesis cites says children cannot yet reach every surface alone, so nobody is watching the technique. (Thesis 6.3 Graf. 4 and 9.1.3.)

**N4.** Children's top reason for brushing is clean white teeth (72 %), ahead of health (70 %) and avoiding pain (61 %), and 80 % like their own smile, so the reward is the smile, not the disease. (Thesis 6.5 Graf. 8 and 6.7 Graf. 11.)

**N5.** 41 % think you go to the dentist only when something hurts and only 29 % named check-ups, while 62 % say they like going and 61 % have already had a cavity: they like the dentist but file him under pain. (Thesis 6.4 Graf. 6 and 7; 6.7 Graf. 10.)

**N6.** Brushing after eating is the weakest habit at 21 %, while morning and evening dominate, which is why the thesis turned this finding into a parent-set reminder. (Thesis 6.1 Graf. 2 and 9.1.1.)

**N7.** Roughly a third said they worry what others would say if they did not brush, 36 % were neutral and 34 % disagreed, a social motive that the thesis suggests tapping through family challenges rather than feeds. (Thesis 6.7 Graf. 12 and 9.5.)

**N8.** 88 % say they take care to brush every tooth, and the thesis itself flags this as probably social desirability, so the research admits its own best-looking number is soft. (Thesis 6.7 Graf. 13; 9.1.1; 9.4.)

**N9.** The seven pupils with learning or language difficulties (2 + 1 + 4, some with an assistant) were in the sample, and the questionnaire used emoji-faced Likert scales for them, so the evidence base already includes the children a reading-heavy app would lose. (Thesis 5.2, 5.3.2.)

## B. What the research is honest about

**N10.** The thesis says in writing that hypothesis 3 (children using Brushy will be more motivated and better educated) is untested and names a randomised controlled trial as the only design that could show it: the brand can say what it has not proven because its source does. (Thesis 9.3, 9.5.)

**N11.** The same document confirms H1 and H2 with specific numbers (41 % dentist-only-when-hurts, 27 % boring, 72 % aesthetic motive, a spread from "not daily" to "more than twice a day"), so there is a real, small evidence trail from survey to feature. (Thesis 9.3; 9.2.1.)

**N12.** Habit research cited in the thesis gives a mean of about 66 days to automaticity with a range of 18 to 254, and one missed day did not derail it, so "66 days" is an average with a wide spread, not a promise. (Thesis 9.1.2, ref. 29; Market insight 5, Lally.)

**N13.** One school workshop or one dentist visit cannot build a habit, the thesis argues, which makes repetition over about two months the product's real job and makes the app a patient, not a lecturer. (Thesis 9.1.2, refs 13 and 29.)

## C. How the research became the app

**N14.** The economy is timed to the habit window: about 238 Zubići a day reach level 8 around day 65, and the 10 000-Zubići Legendary item takes about six weeks of regular use. (Spec section 9; Thesis 7.6.7; Phase 1 plan, store economy.)

**N15.** Zubići are credited only when the whole session finishes, one reward per morning and evening slot, repeats pay 0, the ledger is append-only and the balance can never go negative: the economy cannot be farmed and does not pretend to. (Spec sections 3 and 5.)

**N16.** Quiz replays pay only for improvement over the child's best result, so the app pays for learning and never for repetition. (Spec section 7.)

**N17.** A missed day does not reset the "brushed days" total (it never goes down), a parent can repair one day a week for free, and from day 28 Brushy starts a trip across Croatia (Vukovar 28, Zagreb 39, Plitvička jezera 50, Pula 61, Split 72, Dubrovnik 83), a second act placed exactly where novelty usually fades at 4 to 8 weeks. (Spec sections 4 and 9a; Market exec. summary item 7.)

**N18.** The evening ending says "Do jutra samo voda", then a dark screen closes the app on a tap, so the product ends the child's screen time instead of extending it, set against children aged 10 to 16 spending 5.5 to 8 hours a day on screens. (Spec section 3; Market exec. summary item 10.)

**N19.** After brushing, one card says "Ispljuni pjenu, ne ispiri vodom!" before the celebration, so a fluoride habit rides inside the reward flow. (Spec section 3; Top10 section 1.)

**N20.** The timer order is fixed (gornji desni, gornji lijevi, donji desni, donji lijevi, 30 s each at 2 minutes), and quadrants are an answer to the 97 %-brush-alone finding rather than a gadget. (Spec section 3; Thesis 9.1.3.)

**N21.** The quiz's first chapter is already called "Napad Šećerne Vile" and the third "Kod zubara", while the child hero is a tooth with a cape that evolves through 8 forms and turns golden at 66 days, so a hero and a villain exist in the shipped content. (`app/src/main/assets/content/quiz.json`; Spec section 9.)

## D. The Zubi Score, a formula as a story

**N22.** The Zubi Score is published arithmetic: `10 − SUGAR − STARCH − RETENTION − COMBO − ACID − CONTACT + PROTECT`, clamped to 0 to 10, every point traceable to one named term, so a dentist can audit a number a child reads as a face. (Zubi sections 1 and 3.)

**N23.** Cola scores 0 because its three terms stack to −0.8 before clamping (sugar 5.30, acid 4.50, contact 1.00), while plain yoghurt scores 10 despite pH about 4.2, because its calcium "shields" the acid. (Zubi section 5 table and section 4, ACID.)

**N24.** Raisins score 4 (red) and plain yoghurt 10, so "fruit is healthy" and "dairy is fine" are both tested against a number, which is exactly where the survey found the knowledge gap (fruit, milk, bread). (Zubi section 5; Thesis 6.6.)

**N25.** The score is limited on purpose: it measures tooth harm, not nutrition, so salt, fat and vitamins do not move it, and the document lists its own weak spots (the bottom of the scale is crowded, some data fields are blank). (Zubi sections 1 and 8; 168 foods in `foods.json`.)

## E. The field and the trust gap

**N26.** None of the 13 competitors and substitutes in the market table showed Croatian support, and the one Croatian app found (Zubić, a 2021 student project) has no evidence of being public or maintained. (Market section 5 and section 6, first row.)

**N27.** Colgate Magik works only with its own brush and is not sold in Croatia, while 60 % of the surveyed children use a manual brush and 8 % alternate, so the glossiest rival cannot reach most of them. (Thesis 6.3 Graf. 5 and 7.4.2; Market section 5 patterns.)

**N28.** Camera, AR and Bluetooth coaching is the leading complaint category in the competitors' reviews, with Magik costing up to 10 % of an iPhone 7 Plus battery in two minutes and missing correct brushing, whereas a timer needs no sensor to fail. (Thesis 7.4.2; Market exec. summary item 8.)

**N29.** Registering in the Oral-B app consents to health data used for personalised advertising and shared with partners, and a 2021 suit alleged biometric collection, while Sonicare For Kids, Playbrush and Magik declare identity-linked data. (Thesis 7.4.3; Market exec. summary item 6 and section 5.)

**N30.** The built app removes `INTERNET`, `ACCESS_NETWORK_STATE` and `AD_ID` from its merged manifest and sets `allowBackup="false"`, so "no internet permission" is a build fact, though Android's permission screen may not list it, which is why the parent-checkable proof is 0 B of mobile data. (`app/src/main/AndroidManifest.xml` lines 11 to 13, 17; Top10 section 10.)

**N31.** The promise "free, no ads, no in-app purchases" is permanent by owner decision, while the paid field charges for routine apps (Joon $89.99 a year, Playbrush about £24.99 a year, Sonicare kids subscription $5.99 a month in the US). (Backlog owner decisions 2026-12-03; Market section 5.)

## F. Croatia, schools and dentists

**N32.** The only supervised-brushing evidence in Croatian schools is a 2018/19 pilot of 351 seven-year-olds in 10 schools where only 1.5 % refused, and it covers school days, leaving the home evening as the empty half. (Market section 3 and insight 12, ref. 11.)

**N33.** Croatian 12-year-olds' DMFT fell from about 4 (2015) to 2.6 (6th graders, 2017/18) against Germany's 0.5, and prevention is only 36 % of dental procedures, so the honest public-health story is "improving, not solved", and 4.18 must not be called current. (Market section 4 table and "Reading".)

**N34.** Croatian schooling already puts "pravilno pranje zuba po modelu" in grade 1 and "Skrivene kalorije" and water as the best drink in grade 3, yet phones are restricted and some towns recommend bans, so a classroom format must work on a projector. (Market section 3, ref. 14 and 17; insight 11.)

**N35.** The dentist bridge is in the build: a parent-confirmed visit earns 150 Zubići at most once per 90 days, the child gets a five-page picture story from seven days before the visit, and the parent panel has a 28-day "Za stomatologa" summary, answering the 41 % who think dentists are only for pain. (Spec sections 5 and 11; Thesis 6.4.)

## G. Traps (claims to avoid, found in the sources)

**N36.** Thesis chart 16 reports "[25]" with no unit, §9.1.8 says interest "confirms" H3 while §9.3 says untested, and the "4 % of health apps use gamification" figure is unverified, so none of these may appear in a deck until the authors confirm. (Thesis 6.8 Graf. 16, 9.3, 7.1; `docs/branding/BRAND_GUIDELINES.md` section 4 "Known problems", the old book kept for this list only.)
