# Brushy: concepts, angle "privacy and trust"

Three concepts. Survey figures: n = 70, one school (OŠ Mitnica, Vukovar, January 2026, self-report).
Tests are the six lines of BRIEF section 7. Flags for the owner are marked FLAG.

---

## 1. Nula bajta

**Idea.** Brushy's proof is a number a parent can read on their own phone: 0 B of data used. The brand
is the unit "0 B" and the ritual "Provjeri sam".

**Slogan.** "Nula bajta. Dva minuta." Alternatives: "Provjeri sam: 0 B." / "Što se pere u Brushyju, ostaje u telefonu."
(FLAG: the third is a build fact only if the owner confirms nothing in the app exports data; the dentist
summary must be checked.)

**Stands on.** N30 (no INTERNET, no ACCESS_NETWORK_STATE, no AD_ID, allowBackup off; 0 B is the checkable proof),
N29 (rivals consent to ad use and partner sharing), N31 (permanent free), N3 (97 % brush alone, so the parent cannot
stand there and must trust a tool).

**Audiences.**
- Child: "Kaži mami da pogleda koliko je Brushy potrošio. Nula. Kao tvoj džeparac za sladoled u utorak." (joke on zero)
- Parent: three taps in Postavke, Aplikacije, Brushy, Mobilni podaci, and the number is 0 B. No account, no ad.
- School: a printed "kartica provjere" for the roditeljski sastanak, no device needed.
- Dentist/public health: the number is not a health claim; it is why a dentist can recommend a tool to a parent without a privacy worry.
- Academia: data-minimisation by construction; the thesis survey's ethics (children, one school) matched by an app with no collection.
- Tech: merged manifest diff on one slide, a CI check that fails the build if INTERNET returns.

**Signature devices.**
1. The stamp "0 B" (rounded, Nunito, palette), on the store listing, onboarding screen, deck covers and the parent panel header.
2. The ritual "Provjeri sam": every asset ends with the three-tap path to the number; the parent panel gets a screen showing exactly that path.

**Tako / Ne.**
- Tako: "Otvori Postavke, pa Brushy, pa Mobilni podaci. Piše 0 B. Tako treba i ostati."
- Ne: "Vaša privatnost nam je važna." (stock, no proof)

**Self-check.**
1. Obvious after one explanation: PASS. "The app uses zero data; check it yourself."
2. Natural to a Croatian ear: PASS with FLAG. "bajt" is everyday; "Provjeri sam" is plain. "potrošio podatke" is colloquial but standard.
3. Impossible for a generic app: PASS only while the claim is the missing permission; a rival with a branded "0 B" would still need no INTERNET, which almost none have (N29, N30).
4. True and provable: PASS. Build fact plus a parent-checkable number. FAIL risk: Android's permission screen may not list INTERNET, so never say "check permissions", only "check data" (BRIEF).
5. Range: PASS. 7-year-old gets a number game, reviewer gets a design principle.
6. Reach: PASS. Screen (parent panel), reward (none, a badge would be gimmick), notification (none, by design), slide (cover stamp).

---

## 2. Zadnja stvar večeras

**Idea.** Every other app wants more of the evening; Brushy is built to be the last thing in it. The brand is the
ending: "Do jutra samo voda", dark screen, app closed.

**Slogan.** "Aplikacija koja se sama ugasi." Alternatives: "Do jutra samo voda." / "Zadnja stvar večeras."

**Stands on.** N18 (the evening ending closes the app, against 5.5 to 8 hours of daily screen time for ages 10 to 16),
N1 (the enemy is a tired 20:30, forgetting 39 %, tiredness 37 %), N15 (one reward per slot, repeats pay 0, so no reason to
stay), N19 (the last card is a fluoride habit, not an offer), N13 (a patient, not a lecturer).

**Audiences.**
- Child: "Gotovo je. Ekran se gasi. Ostalo je samo spavanje." Short, no bargaining; the mascot waves, does not beg.
- Parent: the app shows the child to bed instead of asking for ten more minutes; no streak-anxiety push at 22:00.
- School: lesson "Što znači kad aplikacija kaže dosta?", device-free, ties to the screen-time concern behind phone restrictions (N34).
- Dentist/public health: the ending carries the one instruction clinicians repeat ("Ispljuni pjenu, ne ispiri vodom!") and then stops talking.
- Academia: a design choice that inverts the engagement-maximising norm, documented in the spec; no outcome claimed.
- Tech: no push, no dark patterns, session length is the metric the product tries to shorten.

**Signature devices.**
1. The dark ending screen as brand: a near-black slide closes every deck, every video and the store listing, with one line of text ("Do jutra samo voda.").
2. "Kraj dana" typography: all final lines are lowercase, short, and followed by nothing (no CTA, no URL on the last slide; the URL sits one slide earlier).

**Tako / Ne.**
- Tako: "Zubi su oprani. Pljuni pjenu, ne ispiri. Laku noć, Brushy se gasi."
- Ne: "Još samo jedna igra prije spavanja!"

**Self-check.**
1. Obvious after one explanation: PASS. "It's the app that switches itself off."
2. Natural to a Croatian ear: PASS. "sama se ugasi", "do jutra samo voda" are plain; real strings exist.
3. Impossible for a generic app: PASS, rests on the shipped evening ending; a rival could copy, but would contradict its business model.
4. True and provable: PASS with care. Never claim better sleep or less screen time achieved; only that the app ends.
5. Range: PASS.
6. Reach: PASS. Screen (ending), notification (the reminder is the only one and says nothing after), slide (black close). Weak: morning has no ending story.

---

## 3. Dani ostaju

**Idea.** Brushy never takes back what the child has done: brushed days never go down, Zubići never go negative, the
ledger is append-only. The brand says only what it can keep adding to, and says openly what is unproven.

**Slogan.** "Niz stane, dani ostaju." Alternatives: "Što si oprao, ostaje." / "Ovdje se dani ne brišu."
(FLAG: "oprao zube" in slogan 2 is short for "oprao zube"; read aloud it can sound like washing clothes, ask hr-lektor.
The streak does reset, so never write "ništa se ne gubi".)

**Stands on.** N15 (append-only ledger, balance never negative, repeats pay 0), N17 (brushed days total never goes down,
one free repair per week, trip across Croatia from day 28), N12 (66 days is an average with a range of 18 to 254, one miss
did not derail it), N10 and N36 (the research states what it has not proven), N16 (quiz pays only for improvement).

**Audiences.**
- Child: "Zaboravio si jučer? Dani koje si oprao ostaju. Danas je novi dan." (real string: "Kreni ispočetka. Danas je novi dan!")
- Parent: no guilt screen, no lost-streak panic; the parent decides on the one weekly repair, in the PIN panel.
- School: a classroom chart where the total only grows and the "streak" line is drawn separately, so a missed day is visible but not a failure.
- Dentist/public health: the honesty rule extends to numbers: the Zubi Score's formula is published with its limits (N22, N25).
- Academia: "what we have not proven" slide; H3 untested (thesis 9.3), the RCT as next step; the app's refusal to punish is a design reading of the habit literature, not a result.
- Tech: the ledger as an append-only, non-negative invariant with tests; verifiable in domain code, not a policy.

**Signature devices.**
1. Two counters, always side by side: "Niz" (can stop) and "Dani pranja" (never falls). Every asset that shows progress shows both.
2. The label "Nije dokazano" in the margin of any claim the thesis leaves open, in the same style as a source note; nothing else in the margin colour.

**Tako / Ne.**
- Tako: "Niz je stao nakon 9 dana. Dani pranja: 31. Oni ostaju."
- Ne: "Izgubio si svoj niz! Brushy je tužan." (guilt from the mascot, banned by the brief)

**Self-check.**
1. Obvious after one explanation: PASS. "Your total never goes down."
2. Natural to a Croatian ear: PASS with FLAG ("Niz" is an existing app word; "dani ostaju" is plain).
3. Impossible for a generic app: PASS only through the two-counter rule (N17) and the published ledger invariants (N15); many apps say "no pressure", few can show the invariant.
4. True and provable: PASS. Risk: Zubići can be spent in the shop, so "nikad minus" must mean "never below zero", not "never decreases".
5. Range: PASS; the "Nije dokazano" label is what makes a reviewer trust it.
6. Reach: PASS. Screen (two counters on Dom), reward (days stay), notification (missed-day text), slide (margin label). Weaker on privacy than 1, strongest on tone.
