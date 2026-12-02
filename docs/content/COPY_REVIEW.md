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
