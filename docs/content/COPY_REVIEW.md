# Copy review (Croatian, child register)

**Phase 1** covers the content assets only: `quiz.json`, `foods.json` and `facts.json`.
Phase 2 will cover `strings*.xml` and the privacy text, after the open UI work is merged. Two items
were left alone on purpose. `ch1_l1_q1` is being rewritten separately. The `apple` food and the
cheese fact (*"Sir je super-hrana…"*) are pinned by `validate_content.py` to the old design sample.

Checks: `python3 -I docs/content/validate_content.py` prints OK. No unit test asserts on asset
text, because `ContentAndSettingsTest` uses inline fixtures. Ids, keys, `correct`, icons, scores and
sources are unchanged.

## 1. Glossary

| Term | Use | Don't use |
|---|---|---|
| **Zubići** | the in-app currency (plural, capitalised) | bodovi, novčići |
| **niz** | days in a row of brushing (streak) | serija, streak |
| **misija** | a task the child completes | zadatak (in child copy) |
| **Laboratorij** | the food-checking screen | lab, laboratorija |
| **četkica** | the toothbrush; *četkati* = to move the brush over a surface | četka |
| **prati zube / pranje zuba** | the whole act of brushing | čišćenje zuba |
| **pasta s fluorom** | toothpaste | zubna krema |
| **konac za zube** | floss | zubni konac, flos |
| **zubar** | the dentist (child copy) | stomatolog, doktor dentalne medicine (parent copy only) |
| **pregled** | a dental check-up | kontrola |
| **caklina** | enamel; first mention may say *zaštitni oklop zuba* | emajl |
| **plak** | the sticky layer of bacteria | naslage, zubni kamenac (different thing) |
| **karijes / rupica** | *karijes* is the disease, *rupica/rupa* is what the child sees | kvaran zub |
| **kiselina** | always singular in child copy | kiseline |
| **smanjuje kiselinu** | what cheese, saliva and water do | neutralizira |
| **slobodni šećer** | sugar in juice; contrasted with *šećer u vlaknima* (whole fruit) | oslobođeni šećer |
| **uz obrok** | with a meal (when sweets are least harmful) | za vrijeme jela |
| **mliječni / trajni zubi** | baby / permanent teeth | stalni zubi |
| **kutnjak, sjekutić** | molar, incisor | — |
| **Šećerna Vila, bakterije, karijes** | the villains in the story frame | — |
| Buttons | verb or short phrase in capitals, the same verb everywhere: DALJE, NASTAVI, KUPI | (phase 2) |

Style rules applied: one idea per sentence, at most about 12 words; no abbreviations (*npr.* → *na
primjer*); gender-neutral present tense where it is free (*Pojedeš slatkiš…* instead of *Pojeo si…*);
answer labels in the case the question asks for, and in the same form as the other three answers.
The clitic is *je*, not *ju*, except before *je* (*najbolje ju je jesti* stays).

## 2. Before / after

### quiz.json (33 changes)

| Id | Field | Before | After | Reason |
|---|---|---|---|---|
| ch1_l2_q1 | text | …U kojem ima najviše šećera? | …Koje piće ima najviše šećera? | "U kojem" requires locative labels; the labels are nominative. |
| ch1_l2_q2 | explanation | …šećer zatvoren u vlaknima… | …šećer je skriven u vlaknima… | Same term as the fact and the food pills. |
| ch1_l2_q3 | text | Gdje se Šećerna Vila skriva za doručak? | Šećerna Vila se skriva u doručku. Što ima najviše šećera? | "Gdje" requires locative labels; the labels are nominative. |
| ch1_l2_q4 | hint | Što pčele rade i jako je slatko? | Što rade pčele? Žuto je i jako slatko. | Ungrammatical run-on; now two short ideas. |
| ch1_l3_q1 | answer d | Krafna | Krafnu | "Što će izabrati?" takes the accusative. |
| ch1_l3_q1 | explanation | Sir neutralizira kiseline i vraća kalcij tvojim zubima… | Sir smanjuje kiselinu i vraća kalcij u zube… | A 7-year-old doesn't know "neutralizira". |
| ch1_l3_q4 | text | Pojeo si ručak, a nemaš četkicu… | Poslije ručka nemaš četkicu… | Gender-neutral, shorter. |
| ch1_l3_q4 | explanation | Žvakaća guma bez šećera, npr. s ksilitolom, tjera slinu… | Žvakaća guma bez šećera tjera slinu da pere zube. Takva je i guma s ksilitolom… | No abbreviation, no inserted clause. |
| ch1_l4_q1 | answer b | Stalni napad | Stalno su pod napadom | The other labels are verbs answering "Što se događa njezinim zubima?". |
| ch1_l4_q3 | text | Pojeo si slatkiš, a ne možeš odmah oprati zube. Što je dobro napraviti? | Pojedeš slatkiš, a četkica nije blizu. Što ti Brushy savjetuje? | Gender-neutral, Brushy's voice, fits imperative labels. |
| ch1_l4_q3 | answer a | Još jedan bombon | Pojedi još bombon | Same imperative form as "Popij sok / Popij vodu". |
| ch1_l4_q3 | answer c | Ništa | Ne radi ništa | Same imperative form. |
| ch2_l1_q4 | hint | Bi li posudio tuđu četkicu? | Smiješ li posuditi tuđu četkicu? | Gender-neutral. |
| ch2_l2_q4 | explanation | Operi zube prije nego što postaneš jako umoran, npr. odmah nakon večere. | Operi zube ranije, prije nego što postaneš jako umoran. Na primjer, odmah nakon večere. | No abbreviation; two short sentences. |
| ch2_l3_q2 | explanation | …vanjsku stranu, unutarnju stranu i plohu za žvakanje… | …zube izvana, iznutra i odozgo, gdje žvačeš… | "Ploha za žvakanje" is abstract; directions are concrete. |
| ch2_l3_q3 | hint | Kako nježno maziš psa – jako ili lagano? | Kako maziš psa – jako ili lagano? | "Nježno" gave the answer away and contradicted "jako". |
| ch2_l3_q3 | explanation | Lagani mali pokreti… Prejako ribanje… | Lagani mali krugovi… Jako ribanje… | Repeats the words of the correct and wrong labels. |
| ch2_l4_q1 | text | Koliko često treba nova četkica? | Koliko često trebaš novu četkicu? | Ungrammatical in the standard language. |
| ch2_l4_q2 | answer c | Nova četkica | Uzeti novu | Same infinitive form as the other three ("Sakriti je"…). |
| ch2_l4_q4 | text | Što čisti konac za zube? | Gdje čisti konac za zube? | The correct label "Između zuba" is a place; the hint asks "Gdje". |
| ch2_l4_q4 | answers a, b, c | Cipele / Nokte / Uši | Na cipelama / Ispod noktiju / U ušima | Match the "Gdje" question and the correct answer. |
| ch3_l1_q3 | text | Sjeo si u zubarski stolac. Što zubar treba od tebe? | Sjedaš u zubarski stolac. Što ti zubar kaže? | Gender-neutral; the labels are imperatives the dentist says. |
| ch3_l2_q3 | text | …Koliko je zapravo dovoljno za redoviti pregled? | …Koliko često je zapravo dovoljno? | Shorter; "koliko često" matches the labels. |
| ch3_l2_q3 | hint | Koliko puta u godini prođe po 6 mjeseci? | Koliko puta u godini prođe 6 mjeseci? | "Po" was superfluous. |
| ch3_l4_q3 | answer b | Pod jastuk | Staviti pod jastuk | Same infinitive form as the others. |
| ch3_l4_q3 | answer d | Brzo zubaru | Odnijeti ga zubaru | Full verb; the hint already says "brzo". |
| ch3_l4_q3 | explanation | …ne za korijen, stavi ga u mlijeko i odmah idite zubaru… | …ne za korijen. Stavi ga u mlijeko i odmah idite zubaru… | An 18-word sentence split into two steps. |
| ch4_l2_q2 | explanation | …kiselina ju ipak može oštetiti, zato je čuvaj… | …kiselina je ipak može oštetiti. Zato je čuvaj… | Standard clitic "je"; split. |
| ch4_l3_q5 | explanation | …a sendvič nema šećera… | …a sendvič nije sladak… | Bread has some sugar; "nije sladak" is accurate. |
| ch4_l4_q3 | text | Pao si i udario zub. Malo se okrhnuo… | Na igralištu udariš zub i malo ga okrhneš… | Gender-neutral. |
| ch4_l4_q5 | text | …Što si naučio – kad je… | …Sad znaš: kada je… | Gender-neutral. |

### foods.json (46 changes)

Property pills are 300 dp x 52 dp, 18 sp uppercase, with no `maxLines`. At font scale 1.35 about
18 characters fit on one line, and a second line is clipped by the fixed height. Every pill is now
18 characters or fewer. This is an estimate from the layout code; check it on the device in phase 2.

| Id(s) | Field | Before | After | Reason |
|---|---|---|---|---|
| 10 fruits | property | Šećer skriven u vlaknima | Šećer u vlaknima | Fit (24 → 16 characters). |
| 10 drinks | property | Šteti gutljaj po gutljaj | Pijuckanje šteti | Fit (24 → 16); concrete verb. |
| honey | property | Prirodan, ali ipak šećer | Ipak je šećer | Fit. |
| sparkling_water | property | Mjehurići su malo kiseli | Malo kiselo | Fit; the same pill as kiwi, orange and tomato. |
| banana | property | Mekano, malo se lijepi | Malo se lijepi | Fit; the same pill as corn. |
| muesli, cereal_bar | property | Često ima dodani šećer | Često zaslađeno | Fit. |
| cheese | property | Neutralizira kiseline | Smanjuje kiselinu | Fit; a word the child knows. |
| soup | property | Toplo, ne lijepi se | Ne lijepi se | Fit. |
| sour_candy | name | Kisele bombone | Kiseli bomboni | Standard: *bombon* is masculine. |
| sour_candy | alias | kiseli bomboni | kisele bombone | The old colloquial form stays searchable; the new name is no longer duplicated as an alias. |
| sour_candy | comment | Kisele bombone su… | Kiseli bomboni su… | Gender agreement. |
| banana | comment | …ali mekana je i malo se lijepi, pa poslije popij vodu. | …ali se malo lijepi, pa poslije nje popij vodu. | Shorter, one idea less. |
| lemon | comment | …nemoj sisati i grickati. | …nemoj sisati ni grickati. | Negation takes "ni". |
| cheese | comment | Sir neutralizira kiseline i vraća kalcij tvojim zubima! | Sir smanjuje kiselinu i vraća kalcij u zube! | Familiar word. |
| ham | comment | …pa je dosta malo. | …pa je jedi malo. | A clear instruction. |
| popcorn | comment | …a karamelizirane su pravi slatkiš. | …a kokice s karamelom su pravi slatkiš. | A concrete word. |
| honey | comment | …ali zubima je šećer kao i svaki drugi. | …ali za zube je to ipak šećer. | Simpler syntax. |
| gum_sugar | comment | Žvakaća sa šećerom… | Žvakaća guma sa šećerom… | Full name, the same as the food name and the quiz. |
| gum_xylitol | comment | Žvakaća s ksilitolom…, ali četkicu ne zamjenjuje. | Žvakaća guma s ksilitolom…, ali ne zamjenjuje četkicu. | Full name; natural word order. |
| donut, lemonade | comment | …pa ju jedi / pa ju pij… | …pa je jedi / pa je pij… | Standard clitic "je". |
| sparkling_water | comment | Mineralna voda bez okusa nema šećera… | Mineralna voda nema šećera… | Shorter; the acidity is in the pill. |
| smoothie | comment | …šećer iz voća oslobođen… | …šećer slobodan kao u soku… | The same term as the juice pill and the quiz. |
| syrup | comment | Sirup razrijeđen vodom… | Sirup s vodom… | Familiar words. |
| vitamin_drink | comment | …u prahu…, a vitamine daje i voće. | …, a vitamine radije uzmi iz voća. | Shorter; a positive instruction. |
| sports_drink | comment | Za trening je najbolja obična voda, a sportski napici imaju šećer. | Sportski napitak ima puno šećera, a za trening je najbolja obična voda. | Ends on the positive choice; singular matches the name. |
| cereal_bar | comment | …pa pročitaj koliko ima šećera. | …pa s roditeljima provjeri koliko ima šećera. | A 7-year-old can't read a nutrition label alone. |

The validator requires each food comment to be **one sentence** because it appears in a speech
bubble. Comments were therefore shortened, not split.

### facts.json (5 changes)

| # | Before | After | Reason |
|---|---|---|---|
| 13 | …otprilike svakih 6 mjeseci, čak i kad ništa ne boli. Tako zubar pronađe… | …otprilike svakih 6 mjeseci. Idu i kad ništa ne boli. Tako zubar nađe… | A 15-word sentence split. |
| 16 | …kiselinu koja nagriza caklinu. | …kiselinu koja otapa caklinu. | The same verb as the quiz. |
| 19 | Med je prirodan, ali zubima je šećer kao i svaki drugi… | Med je prirodan, ali za zube je to ipak šećer… | Simpler syntax. |
| 25 | Ako ti ispadne trajni zub, primi ga za bijeli dio, a ne za korijen, i stavi ga u mlijeko. Odmah idite zubaru! | Ispao ti je trajni zub? Odmah reci odrasloj osobi. Zub primi za bijeli dio, ne za korijen. Stavi ga u mlijeko i idite zubaru! | Three clear steps; "tell an adult" first, as in quiz ch3_l4_q3. |
| 34 | Kisele bombone imaju… | Kiseli bomboni imaju… | Standard gender of *bombon*. |

## 3. Open questions for the owner

1. **Pinned cheese fact.** The validator pins *"Sir je super-hrana za zube! On neutralizira
   kiseline…"*. Its hyphen and "neutralizira" now differ from the quiz, the level title
   (*Superhrana*) and the cheese food. May the pin in `validate_content.py` be updated to *"Sir je
   superhrana za zube! Smanjuje kiselinu i vraća kalcij u zube. Grickaj sir za jači osmijeh!"*?
2. **Pinned apple.** The apple pill *"Jača zube"* is a stronger claim than the other fruits make,
   and its comment is fine. Keep it as the design sample, or align it with the other fruits?
3. **Gender.** I removed masculine forms where it cost nothing. Some remain: *žedan* (ch1_l2_q1,
   ch1_l3_q2, ch4_l3_q3), *umoran* (ch2_l2_q4), and the UI strings (*Zaradio si…*). Is generic
   masculine acceptable, or should phase 2 make the child copy fully neutral?
4. **"Slobodni šećer".** This pill (juice, smoothie) is abstract for 7–8-year-olds, though the quiz
   and a fact explain it. Keep it, or use *Šećer bez vlakana*?
5. **Pill fit at 1.35** was estimated from `LabScreen.kt` (fixed 52 dp height, no `maxLines`).
   Long food names in the result title (`maxLines = 1`, for example *ŽVAKAĆA GUMA S KSILITOLOM*)
   were not changed. Check both on `brushy_test` at 1.35. Is a layout fix (auto-size or two lines)
   preferred over renaming the food?
6. **ch2_l4_q4** now has place labels (*Na cipelama / Ispod noktiju / U ušima / Između zuba*).
   Please confirm that the 2x2 answer grid fits *Ispod noktiju* at 1.35.

## Hand-over

Next: `hr-lektor` checks the norm of the changed strings above (clitics *je/ju*, *ni* after
negation, *kada/kad*, punctuation around the dash and colon).

---

# Phase 2: UI strings, privacy text and `ch1_l1_q1`

Scope: every `app/src/main/res/values/strings*.xml`, `docs/PRIVACY_POLICY_HR.md` and quiz
`ch1_l1_q1`. Keys, placeholders, plurals and XML escaping are unchanged.

Checks: `validate_content.py` prints OK; `testDebugUnitTest` passes (265 tests) after
`recordRoborazziDebug`. Two tests were updated: `StreakScreenshotTest` (*Bravo za 2 dana zaredom!*)
and `FeatureAScreenshotTest` (*PREUZMI*). The 1.35 screenshots (`dashboardNavFontScale135`,
`streakBrokenNeedMoreLargeText`) show the new texts fit. `BrushyButton` allows 2 lines, and the
streak, Lab quick-search and welcome texts now wrap (A11 is fixed in code), so no text was shortened
only for fit.

## 1. Glossary additions

| Term | Use | Don't use |
|---|---|---|
| **Tjedne misije** | the weekly tasks (child UI, tutorial) | tjedni zadaci (parent copy may keep it, see Q3) |
| **Zubići** | capitalised in parent copy too | zubići |
| **Trgovina** | the shop screen, capitalised like *Laboratorij* | trgovina |
| **Roditeljski panel** | always capitalised | roditeljski panel |
| **Natrag** | the back link | Nazad |
| **upisati** | typing in a field | utipkati |
| Child buttons | verb in capitals: DALJE, NASTAVI, ZAVRŠI, IZAĐI, PREKINI, PREUZMI, KUPI | Dalje, Nastavi |
| Parent buttons | sentence case, calm: *Spremi profil*, *Nastavi*, *Odustani* | capitals |
| Dash | spaced en dash *–* | em dash *—* |

## 2. Before / after

| File / key | Before | After | Reason |
|---|---|---|---|
| core `back_label` | Nazad | Natrag | Standard; matches *Natrag na pretragu*. |
| core `cd_day_done` | Opran | Zubi oprani | TalkBack read "1. prosinca, Opran"; a day isn't washed. |
| core `cd_day_empty` | Nije još | Još nije | Natural word order. |
| dashboard `dashboard_tasks_title` | Tjedni zadaci | Tjedne misije | Glossary term for child copy. |
| dashboard `dashboard_claim` | Preuzmi | PREUZMI | Child button style. Fits at 1.35 (screenshot). |
| dashboard `task_cetkac_desc` | Operi zube 10 puta (ujutro i navečer se broji posebno). | Operi zube 10 puta. Broji se jednom ujutro i jednom navečer. | No parenthesis; states the real anti-farm rule (UX A15/C12). |
| lab `lab_type_food` | UTIPKAJ HRANU | UPIŠI HRANU | Standard verb; matches *Upiši hranu* (TalkBack). |
| lab `lab_choose` | Koju hranu misliš? | Na koju hranu misliš? | *Misliti na* is the standard construction. |
| onboarding `welcome_title` | Bok! Moje ime je Brushy | Bok! Ja sam Brushy! | Shorter; same as the tutorial greeting; final punctuation. |
| onboarding `ask_parent_body` | Roditelj treba postaviti aplikaciju prije nego krenemo. | Roditelj prvo mora postaviti aplikaciju. Onda krećemo! | Two short ideas; *prije nego* lacked *što*. |
| onboarding `notifications_body` | …u roditeljskom panelu… uređaju — ništa… | …u Roditeljskom panelu… uređaju – ništa… | Same capitalisation as elsewhere; en dash. |
| parent `parent_analytics` | Analitika | Kalendar pranja | The section is a calendar. "Analitika" clashes with "ne koristi analitiku" in the privacy text. |
| parent `parent_delete_confirm_body` | …niz, zubići, … | …niz, Zubići, … | Glossary capitalisation. |
| parent `stored_zubici` | …potrošenih zubića… | …potrošenih Zubića… | Glossary capitalisation. |
| parent `privacy_p_summary` + policy MD | …koliko si puta oprao/la zube… | …koliko puta pereš zube… | The slash form is hard for early readers; neutral; same data disclosed. |
| policy MD (child summary) | …na tvom telefonu… | …na ovom telefonu… | Same as the in-app text. |
| parent `privacy_p_what` | …niz, zubiće, … | …niz, Zubiće, … | Capitalisation only. |
| parent `privacy_p_children` | …ne mogu se kupiti niti kupovati ništa izvan aplikacije. | …ne mogu se kupiti, a njima se ne može kupiti ništa izvan aplikacije. | Grammar: the old subject didn't fit *kupovati*. Same meaning (please confirm). |
| policy MD §3 table | Pranja zubi | Pranja zuba | Standard genitive plural. |
| quiz `quiz_pause_continue`, `quiz_pause_exit` | Nastavi / Izađi | NASTAVI / IZAĐI | Child button style, same as the other quiz buttons. |
| streak `streak_previous_length` | Imao si %d dan(a)! | Bravo za %d dan(a) zaredom! | Neutral; praises what was done instead of stressing the loss. |
| streak `cd_streak_earned` | Zaradio si %d Zubića | Zubići: +%d | Neutral; avoids the wrong form *1 Zubića* (not a plural resource). |
| timer `timer_already_earned` | Super! Zubići za ovo pranje su već osvojeni. | Super! Zubiće za ovo pranje već imaš. | Active, addressed to the child. |
| timer `timer_quit_question` | Sigurno želiš prestati? Brushy još nije gotov! | Sigurno želiš stati? Još malo i zubi su čisti! | A concrete, positive goal instead of "Brushy isn't done". |
| timer `timer_quit_continue`, `timer_quit_stop` | Nastavi pranje / Prekini | NASTAVI PRANJE / PREKINI | Child button style. |
| tutorial `tutorial_next`, `tutorial_finish` | Dalje / Završi | DALJE / ZAVRŠI | Child button style, same as the quiz *DALJE*. |
| tutorial `tutorial_1_body` | …Provest ću te kroz aplikaciju. | …Pokazat ću ti kako sve radi. | Concrete words. |
| tutorial `tutorial_2_body` | Ovdje vidiš tjedni niz. … Četkaj svaki dan… | Ovo je tvoj tjedni niz. … Peri zube svaki dan… | Glossary: *prati zube* for the whole act. |
| tutorial `tutorial_3_title`, `_body` | Tjedni zadaci 📋 / Ovo su tvoji tjedni zadaci! Završi ih sve i osvoji nagradu! | Tjedne misije 📋 / Ovo su tvoje tjedne misije! Završi misiju i preuzmi nagradu! | Glossary term. Each mission pays on its own (+40); "all" was inaccurate. |
| tutorial `tutorial_4_title`, `_body` | Skupljaj zubiće! / Za brojne aktivnosti dobivaš zubiće. Skupi ih i kupi nove stvari u trgovini! | Skupljaj Zubiće! / Zubiće dobivaš za pranje zuba, kvizove i misije. Njima kupuješ nove stvari u Trgovini! | Concrete sources instead of "brojne aktivnosti"; capitalisation. |
| tutorial `tutorial_6_body` | …tebe — pokažimo… | …tebe – pokažimo… | En dash. |
| tutorial `tutorial_brush_body` | …peri zube sa mnom 2 minute! | …peri zube sa mnom! | The parent can set 3 minutes, so "2 minute" can be false. |
| quiz.json `ch1_l1_q1` hint | Ima dršku i sitne dlačice. | Što ima dršku i sitne dlačice? | Hints are nudge questions (writing rules). The explanation *Za pranje zuba trebamo četkicu, a ne {chosen}!* is unchanged. It reads correctly for *slatkiš*, *sok* and *jabuku*, and all labels stay accusative. |

## 3. Open questions for the owner

1. **Privacy: "Obriši korisnički račun i sve podatke".** The app has no account, and the policy says
   *nema korisničkih računa*. The button label is quoted in `privacy_p_rights`, `stored_delete_hint` and
   MD §6, so I didn't rename it. Proposal: *Obriši sve podatke*, changed in all four places at once.
2. **Privacy: "uvjete korištenja".** The consent checkbox accepts *uvjete korištenja i politiku
   privatnosti*, but there is no separate terms document. Either add one or drop the phrase. This is a
   legal decision, so I haven't changed it.
3. **Privacy: legal basis.** Neither text names the legal basis (consent, GDPR čl. 6(1)(a) and čl. 8)
   or gives a postal address for the controller. Also, MD §5 mentions re-scheduling after a reboot and
   the in-app text doesn't. Flagged for legal review; not edited.
4. **"Tjedni zadaci" in parent copy** (`stored_tasks`, `privacy_p_what`) now differs from the child UI's
   *Tjedne misije*. Align it? `privacy_p_what` is privacy text.
5. **PRODUCT_SPEC quotes old copy:** §3 (*Zubići za ovo pranje su već osvojeni*), §6 (Četkač) and the
   *Preuzmi* row state. Update the spec to match?
6. **Nav label "Lab".** The glossary says *Laboratorij*, but it doesn't fit 5 slots at 1.35. Keep
   *Lab* as a deliberate exception?
7. **Gender.** Remaining masculine forms: *Genije!* (quiz end). Everything else in the UI is now neutral.

## Hand-over (phase 2)

Next: `hr-lektor` checks the phase 2 rows above. Focus on the new privacy sentence in `privacy_p_children`,
*misliti na*, *Bravo za %d dan zaredom*, and en-dash spacing.

# Faza 3: uklanjanje AI stila i novi tekstovi (2026-12-03)

Scope: owner backlog item "Remove AI-style copy". Every `strings*.xml`, `quiz.json`, `foods.json`
(names, properties, comments; aliases untouched), `facts.json` and both privacy policies. The strings
added since phase 2 (Moj Brushy, Put od 66 dana, diploma, Pitanje dana, the dentist story, Za
stomatologa, Hitno i pasta, Kako pomoći, Pro pranje, the bedtime screen, reminders) got a full
copy-editor pass. Keys, ids, placeholders, plurals, `correct` and aliases are unchanged.

Checks: `validate_content.py` prints OK (food comments stay one sentence). `testDebugUnitTest`
passes. One test was updated: `StreakScreenshotTest` (*Kreni ispočetka. Danas je novi dan!*).

What the scan found: one em dash (`stored_empty`), dashes used as pauses, two dramatic colons, one
"Dobra vijest:" opener, four "nije X, nego Y / X, a ne Y" contrasts, one rhetorical question with its
own answer (`parent_repair_text`) and a few calques. There were no filler intensifiers (*zaista,
stvarno, jednostavno, upravo*) and no hype words, except the mission name *Savršen dan* (see Q2).
Kept on purpose: en dashes in ranges (*1000–1450*, *7–11*), the colon in *Brushy je stigao: %1$s!*
(it avoids inflecting place names), content lists such as *četkicom, pastom i zdravom hranom*, and
*a ne cijeli dan* / *a ne prije spavanja* in food tips, where the contrast is the advice itself.

## 1. Glossary additions

| Term | Use | Don't use |
|---|---|---|
| **zubar / zubarica** | the dentist in child copy, the dentist story too | stomatolog(inja) in child copy |
| **malo ogledalo** | the dentist's mirror | ogledalce |
| **završeno pranje** | a brushing that ran to the end (parent copy) | dovršeno pranje |
| **pregled** | parent copy too | kontrola |
| **uređaj** | the phone or tablet (parent copy) | mobitel |
| **na zaslonu Moj Brushy** | pointing to a screen by name | u Moj Brushy |
| Parent link rows and buttons | 2nd-person-singular verb: *Uredi profil djeteta, Odaberi datum, Potvrdi dolazak* | Uredite, Odaberite |
| Dash | only in ranges and where the IHJJ norm requires it; never as a pause | – as a pause, — |

## 2. Before / after

| File / key | Before | After | Reason |
|---|---|---|---|
| parent `stored_empty` | — | – | Em dash removed; the en dash is the empty-value mark (average duration, stored values). |
| onboarding `notifications_body` | na ovom uređaju – ništa se ne šalje na internet. | na ovom uređaju. Ništa se ne šalje na internet. | Dash used as a pause; two plain sentences. |
| streak `streak_start_over` | Kreni ispočetka – danas je novi dan! | Kreni ispočetka. Danas je novi dan! | Dash used as a pause; two short sentences for early readers. |
| quiz `ch2_l2_q2` hint | Jednom ujutro i jednom navečer – koliko je to? | Jednom ujutro i jednom navečer. Koliko je to? | Dash used as a pause; one idea per sentence. |
| quiz `ch2_l3_q1` hint | Gore lijevo, gore desno, dolje lijevo, dolje desno – koliko je to? | Gore lijevo, gore desno, dolje lijevo, dolje desno. Koliko je to? | Dash used as a pause. |
| quiz `ch2_l3_q3` hint | Kako maziš psa – jako ili lagano? | Kako maziš psa? Jako ili lagano? | Dash used as a pause. |
| quiz `ch4_l3_q2` hint | Kao i četkanje – svaki…? | Zube četkaš svaki dan. A konac? | Dash plus trailing ellipsis was a riddle, not a nudge; now a plain question. |
| quiz `ch4_l4_q5` text | Šećerna Vila je poražena! Sad znaš: kada je najbolje pojesti slatkiš? | Šećerna Vila je poražena! Kada je najbolje pojesti slatkiš? | Dramatic "Sad znaš:" colon removed. |
| foods `sour_candy` comment | Kiseli bomboni su dvostruki napad: i šećer i kiselina! | Kiseli bomboni imaju i šećer i kiselinu, pa dvaput napadaju caklinu. | Colon used for effect; one sentence (validator rule for food comments). |
| foods `energy_drink` comment | Energetska pića nisu za djecu: imaju šećer, kiselinu i kofein. | Energetska pića nisu za djecu jer imaju šećer, kiselinu i kofein. | Colon replaced by *jer*; one sentence. |
| facts (frequency) | Nije važno samo koliko slatkiša pojedeš, nego i koliko često. | Važno je i koliko često jedeš slatkiše. | "Nije samo X, nego i Y" contrast removed; shorter. |
| facts (karijes) | Dobra vijest: možeš ga spriječiti četkicom, pastom i zdravom hranom! | Možeš ga spriječiti četkicom, pastom i zdravom hranom! | "Dobra vijest:" is a stock AI opener. |
| foods `choc_croissant` comment | Čokoladni kroasan je slatkiš, a ne pravi doručak. | Čokoladni kroasan je slatkiš, pa ga jedi samo ponekad. | "X, a ne Y" contrast; same advice form as the other sweets. |
| foods `muffin` comment | Mafin je kolač, a ne užina za svaki dan. | Mafin je kolač, pa ga jedi samo ponekad. | "X, a ne Y" contrast; same advice form as the other sweets. |
| parent `parent_repair_text` | Dijete je propustilo dan (bolest, put)? Možete ga oprostiti. | Ako je dijete propustilo dan zbog bolesti ili puta, niz možete popraviti. | Rhetorical question answered by itself; "oprostiti dan" is a calque. Same verb as the button. |
| parent `dentist_summary_scope` | Brushy mjeri trajanje pranja, ne čistoću zuba. | Brushy bilježi samo trajanje pranja. Čistoću zuba ne može provjeriti. | "X, ne Y" contrast; the limit is now stated plainly. |
| parent `privacy_p_pin` | PIN se ne sprema kao takav, nego samo kao zaštićeni sažetak | PIN se sprema samo kao zaštićeni sažetak | "Ne X, nego Y" contrast; same meaning (only the digest is stored). |
| policy HR §3 | PIN se ne sprema kao takav, nego samo kao zaštićeni sažetak | PIN se sprema samo kao zaštićeni sažetak | Same as `privacy_p_pin`. |
| policy EN §3 | The PIN is never stored as such, only as a protected digest | The PIN is stored only as a protected digest | Same as the HR text; "never X, only Y" contrast. |
| policy EN §6 | ("Sigurnost → Obriši sve podatke" – Security → Delete all data, with double confirmation and PIN) | ("Privatnost → Obriši sve podatke", that is Privacy → Delete all data, with double confirmation and PIN) | Spaced dash in English removed. The tab is called *Privatnost* in the app (`parent_privacy_tab`, `stored_delete_hint`); *Sigurnost* no longer exists. |
| policy HR §6 | („Sigurnost → Obriši sve podatke” | („Privatnost → Obriši sve podatke” | Path fix only: the tab is *Privatnost* in the app. No change to what is deleted or how. |
| parent `parent_week_tip_morning` | Pokušajte namjestiti podsjetnik na vrijeme doručka. | Postavite podsjetnik u vrijeme doručka. | "na vrijeme" read as "on time"; filler "Pokušajte" removed. |
| parent `parent_week_tip_evening` | Pokušajte namjestiti podsjetnik prije odlaska na spavanje. | Postavite podsjetnik malo prije spavanja. | Shorter; same verb as the other settings. |
| parent `parent_help_brushing_body` | Stavite fluoridnu pastu u količini zrna graška. | Na četkicu stavite pastu s fluorom veličine zrna graška. | Glossary *pasta s fluorom*; "u količini" is officialese. |
| parent `parent_help_checkup_body` | Dogovorite kontrolu za šest mjeseci | Dogovorite pregled za šest mjeseci | Glossary: *pregled*, not *kontrola*. |
| parent `parent_help_praise_body` | Pohvalite konkretan trud, primjerice što je dijete opralo i stražnje zube. | Pohvalite ono što je dijete napravilo, primjerice što je opralo i stražnje zube. | Didn't repeat the heading "Pohvalite trud"; "konkretan trud" is abstract. |
| parent `parent_help_sources` | Izvori: HZJZ, Zubna putovnica i standardi nadziranog četkanja. NHS, upute o pranju i pregledima. | Izvori: HZJZ (Zubna putovnica, standardi nadziranog četkanja) i NHS (upute o pranju zuba i pregledima). | The second sentence had no verb and read as a separate source list. |
| parent `parent_urgent_step_store` | nježno vratite trajni zub na mjesto bez forsiranja. | nježno vratite trajni zub na mjesto, bez sile. | "forsiranje" is a calque; same instruction. |
| parent `parent_urgent_signs_body` | teške ozljede lica odmah zovite hitnu. | teške ozljede lica odmah nazovite hitnu. | Same verb as the rest of the text and `parent_urgent_call`. |
| parent `parent_urgent_paste_body` | Ciljajte na 1450 ppm F. Ako pasta ima manje od 1000 ppm F, pitajte stomatologa za prikladnu pastu. Stavite količinu veličine zrna graška. | Prednost dajte pasti s 1450 ppm F. Ako pasta ima manje od 1000 ppm F, pitajte stomatologa koju pastu uzeti. Stavite pastu veličine zrna graška. | "Ciljajte na" is a calque of "aim for"; plainer wording, same advice. |
| parent `dentist_reminder_hint` | Podsjetnik stiže tri dana prije pregleda u 18:00. | Podsjetnik stiže u 18:00, tri dana prije pregleda. | Read as if the visit were at 18:00. |
| parent `parent_maintenance_note` | Stiže samo večernji podsjetnik ako je uključen. Na Domu i u Pregledu možete vidjeti večernja pranja. | Stiže samo večernji podsjetnik, ako je uključen. Večernja pranja vidite na Domu i u Pregledu. | Shorter, the condition is set off. |
| parent `dentist_brushings` one | %d dovršeno pranje | %d završeno pranje | Same word as *završena/prekinuta pranja* elsewhere. |
| parent `dentist_brushings` few | %d dovršena pranja | %d završena pranja | Same. |
| parent `dentist_brushings` other | %d dovršenih pranja | %d završenih pranja | Same. |
| parent `parent_edit_child` | Uredite profil djeteta | Uredi profil djeteta | Link rows use the 2nd-person-singular verb like *Promijeni PIN*, *Obriši sve podatke*. |
| parent `parent_notification_settings` | Otvorite postavke obavijesti | Otvori postavke obavijesti | Same button form. |
| parent `dentist_select_date` | Odaberite datum | Odaberi datum | Same button form. |
| parent `dentist_remove_date` | Uklonite termin | Ukloni termin | Same button form. |
| parent `dentist_confirm_action` | Potvrdite dolazak | Potvrdi dolazak | Same button form. |
| onboarding `add_child_name_error` | Samo slova, razmaci i spojnica (do 20 znakova). | Unesite do 20 znakova. Dopušteni su slova, razmaci i spojnice. | Same rule, same text as `parent_invalid_name`; no parenthesis. |
| onboarding `add_child_year_error` | Unesite godinu između 2010. i %1$d. | Unesite godinu od 2010. do %1$d. | Same as `parent_invalid_year`; "od…do" says both years are allowed. |
| onboarding `onboarding_handoff_body` | Dajte mobitel djetetu. | Dajte uređaj djetetu. | It can be a tablet; same word as the rest of the parent copy. |
| dashboard `dashboard_streak_fresh_start` | Danas kreće novi! | Danas kreće novi niz! | "novi" had no noun; a 7-year-old can't resolve it from the line above. |
| dentist `dentist_story_arrival` | Ondje ga dočeka stomatologinja. | Ondje ga dočeka zubarica. | Glossary: *zubar* in child copy. |
| dentist `dentist_story_mirror` | Svjetlo obasja Brushyjev osmijeh. Stomatologinja pogleda zube malim ogledalcem. | Zubarica upali svjetlo. Malim ogledalom pogleda mu zube. | Glossary *zubar*; "obasja" is literary; *malo ogledalo* as in quiz `ch3_l1_q2`. |
| dentist `dentist_story_questions` | Brushy pita čemu služi ogledalce. I ti možeš pitati što te zanima. | Brushy pita čemu služi ogledalo. I ti smiješ pitati sve što te zanima. | Same word as the page before; *smiješ* matches quiz `ch3_l1_q4`. |
| dentist `dentist_story_next` | Dalje | DALJE | Child button style. |
| dentist `dentist_story_done` | Gotovo | GOTOVO | Child button style. |
| dentist `dentist_story_previous` | Prethodna stranica | Natrag | Glossary back word; shorter for early readers. |
| mojbrushy `shop_wear_in_brushy` | Obuci ga u Moj Brushy. | Isprobaj to na Brushyju! | "u Moj Brushy" is ungrammatical, and "ga" was wrong for *kruna*, *četkica*. The MOJ BRUSHY button follows. |
| mojbrushy `journey_arrived` | Nova razglednica čeka te u Moj Brushy. | Nova razglednica čeka te na zaslonu Moj Brushy. | "u Moj Brushy" is ungrammatical; *zaslon* as in *Dodirni zaslon*. |
| mojbrushy `diploma_reason` | za 66 dana pranja zubi | za 66 dana pranja zuba | Standard genitive plural (glossary *pranje zuba*). |
| mojbrushy `diploma_message` | Pranje zubi sada je tvoja navika. | Pranje zuba sada je tvoja navika. | Same. |
| quiz `quiz_daily_locked` | Riješi prvu razinu i otključaj pitanja dana. (+%1$d 🦷 za svaki točan) | Riješi prvu razinu i otključaj Pitanje dana. Svaki točan odgovor: +%1$d 🦷 | Feature name as in the title; no parenthesis after the full stop. |
| shop `shop_savings_complete` | Imaš sve predmete iz trgovine! | Imaš sve predmete iz Trgovine! | Glossary capitalisation. |
| timer `timer_end_continue` | Nastavi | NASTAVI | Child button style (BRAVO screen). |

## 3. Open questions for the owner

1. **"Pitanje dana" shows 3 questions.** The title is singular and the body says *3 pitanja*. A
   7-year-old will read this as a contradiction. Rename to *Pitanja dana*? I didn't change the
   feature name.
2. **"Savršen dan"** (mission name) is the only hype word left. It means "brushed morning and
   evening". Proposal: *Jutro i večer* or *Puni dan*. PRODUCT_SPEC §6 names it, so I left it.
3. **"Hitno i pasta"** pairs two unrelated topics in one title. Proposal: split into two rows, or
   *Hitni slučajevi i pasta*. Left as is because the section name is in the backlog and spec.
4. **Privacy MD §6 path.** Both policies said *Sigurnost → Obriši sve podatke*; the app tab is
   *Privatnost*. I corrected the path only. Please confirm, since it is the published text.
5. **Parent buttons in 2nd person singular.** I aligned five *Vi* link rows (*Uredite, Otvorite,
   Odaberite, Uklonite, Potvrdite*) to the existing *Promijeni PIN / Spremi / Odustani* form. If you
   prefer *Vi* on every parent button, the other way round is the same size of change.
6. **"BRAVO!!!"** (`quiz_end_bravo`, `timer_bravo`) keeps the triple exclamation mark from the
   design. One mark reads calmer; your call.

## Hand-over (phase 3)

Next: `hr-lektor` checks the phase 3 rows. Focus: *Dopušteni su slova, razmaci i spojnice* (agreement),
*Prednost dajte pasti s 1450 ppm F*, *na mjesto, bez sile*, *Malim ogledalom pogleda mu zube*,
*Isprobaj to na Brushyju!*, *Svaki točan odgovor: +%1$d 🦷*, and the HR policy path fix.
