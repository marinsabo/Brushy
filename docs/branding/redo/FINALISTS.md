# Brushy brand redo: hard filter and finalists (checkpoint 2)

Status: 2026-12-03. Filter applied by me, not copied from the teams' self-checks. Survey figures are
n = 70, one school (OŠ Mitnica, Vukovar), January 2026, self-report. N-numbers are from `INSIGHTS.md`.
Tests: 1 One explanation. 2 Croatian ear. 3 Fake test (could a rival print its logo on it). 4 Truth.
5 Range (7-year-old and grant reviewer). 6 Reach (screen, reward, notification, slide).

## 1. Filter table (12 concepts)

| # | Concept (team) | 1 One-expl. | 2 Ear | 3 Fake | 4 Truth | 5 Range | 6 Reach | Verdict |
|---|---|---|---|---|---|---|---|---|
| 1 | Večernja smjena (child) | pass | FAIL: "smjena" already means prijepodnevna/poslijepodnevna school shift, children will hear "afternoon school" | weak: any evening-reminder app can say "shift" | pass (behaviour only); "20:30" is a brand time, not a measured fact (reminder is parent-set, N6) | pass | pass | Out as named; idea survives in cluster A |
| 2 | Vilin trag (child) | pass | pass; "štit" is invented | pass (Vila in quiz + Zubi Score) | alt slogan "Brojka ne laže" FAILS: the score lists its own weak spots (N25) | pass | partial: foods only | Fold into Račun as the cheeky foil |
| 3 | Nitko ne gleda (child) | pass | pass ("Ni mi" is natural) | pass (0 B) | FAIL as written: the PIN parent panel and dentist summary do show sessions, so "nobody watches" is false for the parent | pass | pass | Out as named; child register of 0 B (cluster B) |
| 4 | Druga smjena (croatia) | pass | FAIL: same "smjena" collision; slogan "škola je do podne" is wrong for the afternoon-shift half of pupils | weak | pass if the 2018/19 pilot (N32) stays dated; do not claim it covers the home evening for real | pass | pass; bell sound needs a new asset | Out; merged into cluster A |
| 5 | Putokaz (croatia) | pass | pass; Pula 61 before Split 72 is a tour, not a straight road | pass (Vukovar to Dubrovnik is only Brushy's) | pass (N17); lead with "total never falls" or it reads as a streak with a map | pass | pass; days 1 to 27 are off the road | Finalist 3 (cluster D) |
| 6 | Na stolu (croatia) | pass | pass; "Ocjena za zube" can read as a school grade 1 to 5; krafna/grožđice regional | pass (foods in `foods.json`: štrukli, sarma, burek, palačinke, krafna, kiseli krastavci checked present) | pass if "tooth harm, not nutrition" is always on it; food-shame risk | pass | foods only | Fold into Račun as its Croatian content |
| 7 | Račun (science) | pass | pass; pun is real ("račun" = sum and bill), but "Bez skrivenih troškova" echoes calories, not teeth | pass (needs published formula and the missing permissions) | pass, all figures verified (section 2) | pass | pass | Finalist 2 (cluster C) |
| 8 | Pokus na 66 dana (science) | pass | pass; "bez obećanja" formal | weak: Lally can be cited by anyone | pass only if "prosjek" is never "postaje navika"; "pokus" implies we run an experiment on children, yet the app collects nothing | pass | pass; diploma line is a proposed change | Fold into Putokaz (the range ruler is a good device) |
| 9 | Mali uzorak (science) | pass | pass; "Je li Brushy pomaže?" is ungrammatical | pass (Vukovar survey, H3 verdict) | pass; "social desirability 88 %" must read "88 % say they brush every tooth, probably desirability" (N8) | FAIL: a 7-year-old has no use for a sample size | pass | Out as a lead idea; the "n = 70" tag becomes the claims system of every finalist |
| 10 | Nula bajta (trust) | pass | pass; "Nula bajta. Dva minuta." is wrong, it is "dvije minute" | pass while no INTERNET (N29, N30) | pass; say "mobilni podaci", never "permissions"; menu path differs per phone brand; slogan 3 ("ostaje u telefonu") untrue if the dentist summary can be exported | pass | partial: no reward, no notification | Out as a lead idea (privacy alone is the slogan the brief warns about); lives on as a device in all finalists |
| 11 | Zadnja stvar večeras (trust) | pass | pass | pass (shipped ending; a rival would contradict its ad model) | FIX: "sama se ugasi" is false, the dark screen closes the app on a tap (N18); 5.5 to 8 h is for ages 10 to 16, the users are 7 to 11 | pass | partial: morning has no ending | Finalist 1 (cluster A) |
| 12 | Dani ostaju (trust) | pass | pass; slogan 2 "Što si oprao" sounds like laundry | weak: "no pressure" is common; the two-counter rule is what is Brushy's | pass; Zubići can be spent, so "never below zero", not "never falls" | pass | pass | Fold into Putokaz |

## 2. Number check

| Quoted figure | Source checked | Result |
|---|---|---|
| Cola 0: sugar 5,30 + acid 4,50 + contact 1,00 = 10,80, 10 minus 10,8 = minus 0,8, clamped to 0 | `ZUBI_SCORE.md` section 5 row "Cola" and section 10.6 (raw v2 minus 0.80) | Correct, unchanged in v2 |
| Plain yoghurt 10, raisins 4, milk chocolate 4, white bread 5 in v2 (7 in v1) | section 5 and 10.6 | Correct. Never quote bread 7 |
| Yoghurt "pH about 4.2" (N23) | section 5 gives pH 4.35, acid term 0 (shield) | Discrepancy in INSIGHTS: write "pH about 4,4" or "below 4,5". Fix N23 |
| 168 foods | `foods.json` has 168 entries; Zubi section 10.6 validates 108 | Both true; say "168 foods" and do not claim all 168 were validated |
| 39 % forget, 37 % tired, 85 % name sweets and fizzy drinks, 97 % brush alone, 72 % white teeth | N1, N2, N3, N4 | Correct as quoted by the teams |
| Trip Vukovar 28, Zagreb 39, Plitvice 50, Pula 61, Split 72, Dubrovnik 83 | N17 | Correct; Dubrovnik "55 dana" from day 28 is consistent |
| Evening dark screen "closes the app on a tap"; "Do jutra samo voda" | `strings_timer.xml` line 45, N18 | String exists; closing is on a tap |
| "20:30" as the evening time | no source; N1 is about "evening" | Brand device only, never present as a finding |

## 3. Overlaps: the convergence is a signal

| Cluster | Concepts | Teams | What it says |
|---|---|---|---|
| A The evening ending | 1, 4, 11 | child, croatia, trust | Three teams, three angles, same moment: the dark screen and "Do jutra samo voda". The strongest shipped, unfakeable behaviour. "Smjena" is the one wording that breaks, so the idea is kept and the word is dropped |
| B 0 B | 3, 10, device 2 of 7 | child, trust, science | Every team found the same proof, so it is a fact to show everywhere, but not a whole brand on its own |
| C The Zubi Score as a story | 2, 6, 7 | child, croatia, science | One formula, three skins: foil (Vila), kitchen (Na stolu), receipt (Račun). Račun is the frame that holds both others |
| D The 66-day path that forgives | 5, 8, 12 | croatia, science, trust | Road, ruler and two counters are one rule: the total never falls and the range is stated |
| E Say what is unproven | 9, margin label of 12, 8 | science, trust | Not a concept but a system: "n = 70" tag and "Nije dokazano" label on every claim |

Merges: 1+4+11 = finalist 1. 2+6+7 = finalist 2. 5+8+12 = finalist 3. 9 and 10 become cross-cutting rules.

## 4. The three finalists

### Finalist 1. DO JUTRA SAMO VODA (the app that ends the evening)

**Big idea.** Every other app wants more of the evening; Brushy is the one that says "do jutra samo voda", goes dark and lets the child sleep.

**Slogan.** "Do jutra samo voda." Alt: "Dvije minute, pa spavanje." / "Zadnja stvar večeras."

**Proofs.**
1. The enemy is a tired evening, not ignorance: 39 % forget, 37 % tired, 85 % know sweets are harmful (N1, N2; n = 70, one school).
2. The ending is shipped: string "Do jutra samo voda.", a dark screen, the app closes on a tap, one reward per slot, repeats pay 0 (N15, N18).
3. The one card before it, "Ispljuni pjenu, ne ispiri vodom!", then silence (N19); 4 quadrants x 30 s in a fixed order (N20).

**Audiences.**
- Child: two minutes, then it is over and nobody bargains with you.
- Parent: it does not ask for ten more minutes; it ends, and the panel tells you what happened.
- School: "Što znači kad aplikacija kaže dosta?", a device-free lesson on screens that end (N34).
- Dentist: the last thing the child hears is the one fluoride instruction (N19), then it stops talking.
- Academia: a design choice against forgetting and tiredness; no outcome claimed, H3 untested (N10).
- Tech: session length is the metric the product tries to shorten; no push loop, nothing to measure.

**Signature devices.** 1) The dark close: every deck, video and the store listing ends on a near-black slide with one lowercase line, no URL. 2) The 20:30 sign-off: the closing line is the sign-off of every asset, like a last bell (sound only with owner approval).

**Tako / Ne.** Tako: "Zubi su oprani. Ispljuni pjenu, ne ispiri. Laku noć." Ne: "Još samo jedan izazov prije spavanja!"

**Risks.** Morning has no ending story. A rival could copy a closing screen (but would contradict its model). Never claim better sleep or less screen time. The 5.5 to 8 h figure is for ages 10 to 16, so skip it for 7 to 9. Closing is on a tap, not "by itself".

**hr-lektor.** "Do jutra samo voda" as a slogan (real app string, but check as a brand line); "ugasi se" vs "zatvori se"; "laku noć" for a closing line; whether "dosta" is too blunt for a child.

### Finalist 2. RAČUN (every number comes with its sum)

**Big idea.** Brushy shows the arithmetic: a food's score is a sum a child can check, and the app's own price and data are a receipt that reads zero.

**Slogan.** "Brushy pokazuje račun." Alt: "Svaki bod ima račun." / "Ništa skriveno."

**Proofs.**
1. Cola: sugar 5,30 + acid 4,50 + contact 1,00 = 10,80 takes 10 to minus 0,8, shown as 0; plain yoghurt scores 10 although acidic, because calcium shields it (N22, N23; `ZUBI_SCORE.md` section 5).
2. Raisins 4, plain yoghurt 10: "fruit is healthy" and "dairy is fine" tested against a number, exactly where the survey found the gap in fruit, milk and bread (N24, N2; n = 70, one school). The formula prints its own limits: tooth harm, not nutrition (N25).
3. The second receipt: "Cijena 0,00 €. Reklame 0. Podaci 0 B", with INTERNET, ACCESS_NETWORK_STATE and AD_ID removed from the merged manifest, checkable as 0 B in app info (N30, N31).

**Audiences.**
- Child: add up cola yourself; Vila says "samo voće", the number says 4.
- Parent: a receipt for the app itself: free, no ads, 0 B, and a way to check it.
- School: grade 3 maths on a projector beside "Skrivene kalorije", no phones (N34).
- Dentist: each point belongs to a named term (SUGAR, ACID, CONTACT, PROTECT), auditable, weak spots listed.
- Academia: a transparent, deterministic scoring model mapped to a measured knowledge gap.
- Tech: the manifest is the privacy receipt; scoring is deterministic from a 168-food table, no network.

**Signature devices.** 1) The slip: dotted lines, one term per line, a total "Zubi Score x od 10", used for foods, for a finished brushing and for the store listing. 2) "Vila kaže / Brojka kaže" plus "Evo računa" and "Provjeri ovo": a claim next to the sum.

**Tako / Ne.** Tako: "Cola: 0 od 10. Šećer 5,30, kiselina 4,50, dodir 1,00. Zbroj je 10,8, pa ide na nulu." Ne: "Cola je jako loša za zube!"

**Risks.** Does not cover the timer or the evening ending (pair with its sign-off). Food shame: score the food and the teeth, never the family. "Healthy" is banned. Never say the number "never lies". Whether a sum written on a slip suits a 7-year-old needs a child test.

**hr-lektor.** "Račun" pun ("pokazati račun"); "Bez skrivenih troškova" (echoes calories, probably drop); "Ocjena za zube" (not a grade 1 to 5); "kiselina", "dodir" as child terms for ACID and CONTACT; "štit" for PROTECT; "krafna", "grožđice" regional variants; "Ništa skriveno" as a footer.

### Finalist 3. PUTOKAZ (the road that does not start over)

**Big idea.** A habit is a road from Vukovar to Dubrovnik, not a streak: the days you brushed stay, and the honest length of the road is a range, 18 to 254 days, not a promise.

**Slogan.** "Dan po dan do Dubrovnika." Alt: "Put ne počinje ispočetka." / "Prosjek je 66. Tvoj broj je tvoj."

**Proofs.**
1. Habit research cited in the thesis: mean about 66 days, range 18 to 254, one missed day did not derail it (N12); one workshop or visit cannot build a habit (N13).
2. The app is built on it: brushed-days total never falls, one free parent repair a week, the trip from day 28 (Vukovar 28, Zagreb 39, Plitvice 50, Pula 61, Split 72, Dubrovnik 83), a Golden Brushy at 66 (N17); economy timed to the window (N14).
3. It states what it has not proven: H3 untested, a randomised trial named as the only way to show it (N10, N11); the claims we refuse (N36).

**Audiences.**
- Child: a real map, a postcard at every stop, a goal bigger than a number.
- Parent: no guilt screen after a bad night; the total stayed.
- School: a classroom wall road, one sticker per agreed day; geography and habit, no device.
- Dentist: the road is the repetition between visits (N13, N35); no result promised.
- Academia: design parameter with a confidence range, the trial as the open question.
- Tech: total only goes up, append-only ledger with tests (N15).

**Signature devices.** 1) The putokaz: the blue Croatian road sign with the real stop and days left, on slides, store screenshots and notifications. 2) The range ruler: a scale 18 to 254, the 66 marked and the child's own day as a dot, never red; beside it two counters, "Niz" (can stop) and brushed days (never falls).

**Tako / Ne.** Tako: "Danas je 50. dan, Plitvička jezera. Jučer si propustio večer, a put je ostao gdje je bio." Ne: "Ne prekidaj niz! Svaki dan je važan!"

**Risks.** Days 1 to 27 are off the road (the first month, when children quit, needs its own device). Could read as a streak app with a map unless "the total never falls" leads. Never "66 days makes a habit". The streak does reset, so never "ništa se ne gubi". Zubići can be spent, so say "never below zero".

**hr-lektor.** "Putokaz" vs "znak"; "propušteni dan ne briše put"; "dani pranja" (name for the total, not yet in the app); "prosjek" and "raspon" for children; "ispočetka".

## 5. Recommendation

**Pick: RAČUN.** Reasons:
1. It is the only finalist that is a name-and-metaphor, as Kravopis was: "račun" is both the sum and the bill, so one word carries the formula and the free, 0 B promise, and it recurs as a physical object (the slip).
2. It is the hardest to fake: the Zubi Score is published arithmetic and no rival has a score to itemise. Finalist 1 could be copied as a screen; finalist 3's research is citable by anyone.
3. It teaches real content in every post (cola, raisins, yoghurt), which is the owner's marketing benchmark, and it works for a grade 3 pupil and a dentist alike.
4. It absorbs three of the five convergent signals (Zubi Score, 0 B, "say what we cannot prove" via the footer).

Mix suggestion (owner's call): Račun as the idea, "Do jutra samo voda" as the sign-off of every asset, Putokaz as the progress screen, the "n = 70" tag as the footer. Weakness to accept: Račun is about food and the app's own price, not about the 2-minute brushing.

## 6. What the owner must decide

1. Pick one finalist or the mix above; a mix needs one lead idea.
2. Does "Račun" sit as a tagline only, or do screens get renamed (a "slip" for finished brushing, "Evo računa")? That touches the app.
3. Is "Vila kaže / Brojka kaže" kept as the child voice, given that Vila is a quiz villain?
4. Do you approve a new sound (a bell or a dark-screen chime) and proposed copy changes (diploma "Prosjek dostignut", a "Dani pranja" counter)? Neither exists in the app.
5. Fix INSIGHTS N23 (yoghurt pH 4,35) before anything is printed.
6. Send the flagged words in section 4 to hr-lektor; no Croatian copy ships before that.
