# Lektura – faza 1 (quiz.json, foods.json, facts.json)

Norma: *Hrvatski pravopis* IHJJ (pravopis.hr), HJP (hjp.znanje.hr), IHJJ „Jezični savjeti”.
Pregledana su sva tri datoteke u cijelosti (nakon izmjena `hr-copy-editor`a). Izvan opsega:
`ch1_l1_q1` i hrana `apple` (uređuje ih drugi inženjer), `strings*.xml` i pravila privatnosti (faza 2).
Pseudonimi (aliasi) hrane nisu ispravljani; dodan je samo jedan pseudonim koji validator traži.

## Izmjene

| Datoteka | Ključ / id | Prije | Poslije | Pravilo i izvor |
|---|---|---|---|---|
| facts.json | činjenica 0 (sir) | Sir je super-hrana za zube! On neutralizira kiseline i vraća kalcij… | Sir je superhrana za zube! Smanjuje kiselinu i vraća kalcij… | Prefiksoid *super-* piše se sastavljeno (IHJJ pravopis, „Pisanje složenica”: *superhrana*, *superjunak*); usklađeno s kvizom (`ch1_l3_q1`) i hranom `cheese`; *neutralizira* zamijenjeno riječju razumljivom djetetu (odluka vlasnika). Pin u `validate_content.py` ažuriran. |
| quiz.json | ch1_l3_q2 hint | a nema ni malo šećera? | a nema nimalo šećera? | Prilog *nimalo* piše se sastavljeno (IHJJ pravopis, rječnik: *nimalo*; HJP *nimalo*) |
| quiz.json | ch1_l4_q5 hint | Što nema ni malo šećera? | Što nema nimalo šećera? | isto |
| quiz.json | ch1_l3_q4 explanation | guma s ksilitolom | guma sa ksilitolom | *sa* ispred riječi koje počinju skupom *ks*, *ps* (*sa ksilofonom*, *sa psom*) – IHJJ pravopis, „Prijedlozi s i sa” |
| quiz.json | ch2_l1_q5 explanation | Tako fluor duže štiti zube. | Tako fluor dulje štiti zube. | IHJJ preporučuje *dulji/dulje* (Jezični savjeti „dulji i duži”); usklađeno s *najdulje* u `ch2_l2_q3` i *dulje* u foods.json |
| foods.json | gum_xylitol name | Žvakaća guma s ksilitolom | Žvakaća guma sa ksilitolom | IHJJ pravopis, „Prijedlozi s i sa” |
| foods.json | gum_xylitol comment | Žvakaća guma s ksilitolom tjera… | Žvakaća guma sa ksilitolom tjera… | isto |
| foods.json | gum_xylitol aliases | – | + `zvakaca guma sa ksilitolom` | Validator traži pseudonim bez dijakritika za novo ime; stari pseudonimi ostaju |
| foods.json | mandarin comment | …ali su malo kisele pa poslije popij vodu. | …ali su malo kisele, pa poslije popij vodu. | Zarez ispred zaključnoga *pa* (IHJJ pravopis, „Zarez”, zaključne rečenice); dosljedno ostalim komentarima (`banana`, `orange`…) |
| foods.json | juice property | Slobodni šećer | Šećer bez vlakana | Stručni naziv nerazumljiv djeci od 7 godina (odluka vlasnika); 17 znakova; parnjak dobrom svojstvu *Šećer u vlaknima* |
| foods.json | orange_juice property | Slobodni šećer | Šećer bez vlakana | isto |
| foods.json | smoothie property | Slobodni šećer | Šećer kao u soku | isto; 16 znakova; *bez vlakana* ne bi bilo točno za smoothie (vlakna ostaju, ali su usitnjena) |
| foods.json | juice comment | Sok ima slobodni šećer, pa… | Sok ima šećer bez vlakana, pa… | usklađeno sa svojstvom |
| foods.json | orange_juice comment | …cijeđeni sok ima slobodni šećer i kiselinu… | …cijeđeni sok ima šećer bez vlakana i kiselinu… | usklađeno sa svojstvom |
| foods.json | smoothie comment | U smoothieju je šećer slobodan kao u soku, pa ga pij uz obrok. | Smoothie ima šećer kao i sok, pa ga pij uz obrok. | usklađeno sa svojstvom; i dalje jedna rečenica |
| docs/content/validate_content.py | pin činjenice o siru | stari tekst | novi tekst | samo taj pin, prema odluci vlasnika |

## Pitanja za vlasnika

1. **`ch1_l1_q1` (izvan mog opsega):** objašnjenje glasi *„Za pranje zubi…”*; standardno je *pranje zuba*
   (G mn. *zuba*, HJP). Neka to ispravi onaj tko uređuje to pitanje.
2. **„Smoothie”:** anglizam bez ustaljene hrvatske zamjene (HJP ga ne bilježi; *voćni napitak* je
   preširoko, a *frape* je nešto drugo). Ostavljeno kako je jer ga djeca tako zovu. Zadržati?
3. **„Rade kiselinu”, „radi rupice” (`ch1_l1_q2`, `ch1_l1_q3`, činjenica 4):** HJP bilježi *raditi* u
   značenju „izrađivati”, pa to nije pogreška, ali je razgovorno. U udžbeničkom stilu češće je
   *stvaraju kiselinu* ili *stvara rupice*. Odluka o stilu pripada copy editoru ili vlasniku.
4. **„Sa ksilitolom”:** IHJJ propisuje *sa* ispred *ks*, ali u svakodnevnoj pisanoj uporabi češće je
   *s ksilitolom*. Primijenjena je norma IHJJ-a.

## Kratko izvješće

Izmjene: facts.json 1, quiz.json 4, foods.json 10 (uključujući dodani pseudonim), validator 1 (pin).
Ostali tekst je u skladu s normom: padeži uz brojeve (*2 minute*, *svakih 6 mjeseci*, *8 žličica*),
*je/ju* (*najbolje ju je jesti*), *bjelji*, posvojni pridjev *Brushyjev* i *u smoothieju*,
crtice i povlake te mjesto enklitika. `validate_content.py` ispisuje OK, a `testDebugUnitTest` prolazi.

---

# Lektura – faza 2 (strings*.xml, PRIVACY_POLICY_HR.md, `ch1_l1_q1`)

Pregledane su sve datoteke `app/src/main/res/values/strings*.xml` u cijelosti (ne samo retci koje je
mijenjao `hr-copy-editor`), `docs/PRIVACY_POLICY_HR.md` i pitanje `ch1_l1_q1`. Primijenjene su i
odluke voditelja (1–4); one su u tablici označene s *Odluka*. Ključevi, rezervirana mjesta i XML
nisu mijenjani.

## Provjereno i ispravno (bez izmjene)

- **`privacy_p_children`**: *„Zubići” … ne mogu se kupiti, a njima se ne može kupiti ništa izvan
  aplikacije.* Gramatički je ispravno: suprotni veznik *a* sa zarezom, enklitika *se* na drugom mjestu,
  dvostruka negacija *ne može … ništa*. Značenje je isto kao prije, a rečenica je sad i točna.
- **`lab_choose`**: *Na koju hranu misliš?* Glagol *misliti* u značenju „imati na umu” traži *na* +
  akuzativ (HJP *misliti*: *misliti na koga, na što*).
- **`streak_previous_length`**: *Bravo za %d dan / dana zaredom!* Prijedlog *za* traži akuzativ, a kod
  neživoga *dan* on je jednak nominativu: *za 1 dan, za 21 dan, za 2 dana, za 5 dana, za 11 dana*.
  Androidovo pravilo `one` za hrvatski (i % 10 = 1 i i % 100 ≠ 11) daje točan oblik. Dodana je stavka
  `few` (vidi tablicu).
- **Spojnica i crtica**: sve crtice u tekstu su razmaknute (*uređaju – ništa*, *ispočetka – danas*,
  *tebe – pokažimo*). Raspon *3.10–3.11* u komentaru je bez razmaka, što je ispravno (IHJJ pravopis,
  „Crtica”). Znak `—` u `stored_empty` nije interpunkcija nego oznaka za praznu vrijednost, pa ostaje.
- **Vi**: u tekstu za roditelje dosljedno se piše veliko slovo (*Vaše dijete*, *Vašem uređaju*,
  *Vaša prava*, *Vaši podaci*). Glagolski oblici *možete*, *unesite*, *ponovite* nemaju zamjenicu, pa
  nema što pisati velikim slovom. Tekst za djecu koristi *ti* malim slovom. Odstupanja nema.
- **Množine**: `cd_parent_brushings` (*1 pranje / 2 pranja / 5 pranja*) i `cd_streak_length` su točne.
- **Ostalo**: *je li*, *bit će*, *ispočetka*, *sa mnom*, *s Brushyjem*, *Zubiće za ovo pranje već imaš*,
  akuzativ dana u `streak_repair_weekdays` (*srijedu, subotu, nedjelju*), *2010.* s točkom za redni broj,
  *100 %* s razmakom, navodnici „…”.
- **`ch1_l1_q1`**: *Što ima dršku i sitne dlačice?* je ispravno. Objašnjenje sada glasi *pranje zuba*,
  pa je zatvoreno pitanje 1 iz faze 1.

## Izmjene

| Datoteka | Ključ / mjesto | Prije | Poslije | Pravilo i izvor |
|---|---|---|---|---|
| strings_parent.xml | `parent_delete` | Obriši korisnički račun i sve podatke | Obriši sve podatke | *Odluka 1*: aplikacija nema računa (usp. *nema korisničkih računa* u `privacy_p_offline`) |
| strings_parent.xml | `stored_delete_hint` | …Sigurnost → Obriši korisnički račun i sve podatke. | …Sigurnost → Obriši sve podatke. | *Odluka 1*, navod natpisa gumba |
| strings_parent.xml | `privacy_p_rights` | („Obriši korisnički račun i sve podatke”) | („Obriši sve podatke”) | *Odluka 1*, navod natpisa gumba |
| PRIVACY_POLICY_HR.md | §6 | („Sigurnost → Obriši korisnički račun i sve podatke”, …) | („Sigurnost → Obriši sve podatke”, …) | *Odluka 1* |
| PRIVACY_POLICY_EN.md | §6 | ("Sigurnost → Obriši korisnički račun i sve podatke", …) | ("Sigurnost → Obriši sve podatke" – Security → Delete all data, …) | *Odluka 1*: hrvatski natpis zadržan jer ga korisnik vidi u aplikaciji, uz engleski prijevod |
| strings_parent.xml | `stored_tasks` | Tjedni zadaci: preuzete nagrade | Tjedne misije: preuzete nagrade | *Odluka 2* |
| strings_parent.xml | `stored_lab` | (za tjedni zadatak) | (za tjednu misiju) | *Odluka 2* |
| strings_parent.xml | `privacy_p_what` | …dodjelu nagrada, tjedne zadatke i podsjetnike. | …dodjelu nagrada, tjedne misije i podsjetnike. | *Odluka 2* |
| PRIVACY_POLICY_HR.md | §3 tablica (2 retka) | tjedni zadaci | tjedne misije | *Odluka 2*; malo slovo jer je to opća imenica u tekstu, a ne naslov |
| strings_quiz.xml | `quiz_end_genius` | Genije! | Genijalno! | *Odluka 3*: *genije* je imenica muškoga roda; prilog *genijalno* je rodno neutralan (HJP *genijalan*) |
| strings_parent.xml | `change_pin_old` | Unesite trenutni PIN | Unesite trenutačni PIN | IHJJ, Jezični savjeti „trenutačan i trenutan”: *trenutačan* = „sadašnji”, *trenutan* = „koji traje trenutak”. HJP dopušta oba oblika, a ovdje je odabran oblik IHJJ-a |
| strings_parent.xml | `privacy_p_summary` | …jer nema internet. | …jer nema interneta. | Uz zanijekani *nemati* u značenju „ne postoji / ne raspolaže” dolazi dijelni genitiv (Babić/Brozović/Težak, genitiv uz niječne glagole; usp. *nema kruha*) |
| PRIVACY_POLICY_HR.md | Ukratko (za djecu) | …jer nema internet. | …jer nema interneta. | isto; tekst ostaje jednak onome u aplikaciji |
| strings_parent.xml | `privacy_p_who` | dijete mlađe od 16 godina ne može samo pristati | …ne može samostalno pristati | Dvoznačnost: *samo* se može čitati kao čestica „jedino” (= „može samo pristati”). *Samostalno* je jednoznačno i jednako tekstu u PRIVACY_POLICY_HR.md §2 (HJP *samostalno*) |
| strings_parent.xml | `privacy_p_offline` | Nikome ne šaljemo i nikome ne prodajemo nikakve podatke. | Nikome ne šaljemo niti prodajemo nikakve podatke. | Zanijekane rečenice povezuje niječni sastavni veznik *ni/niti*, a ne *i* (Babić/Brozović/Težak, sastavni veznici). Varijanta s *i ne* je razgovorna |
| PRIVACY_POLICY_HR.md | §4 | Podaci se ne dijele, ne prodaju i ne uključuju u… | Podaci se ne dijele, ne prodaju niti se uključuju u… | isto |
| strings_parent.xml | `privacy_p_retention` | …ne mogu se vratiti, jer se ne spremaju nigdje drugdje. | …ne mogu se vratiti jer se ne spremaju nigdje drugdje. | Ispred zavisne rečenice koja dolazi iza glavne zarez se ne piše (IHJJ pravopis, „Zarez”, zavisnosložene rečenice); tako je i u `privacy_p_summary` |
| strings_parent.xml | `stored_items` | …predmeta iz trgovine: | …predmeta iz Trgovine: | Naziv dijela aplikacije piše se velikim slovom, kao *Laboratorij* i *Roditeljski panel* (pojmovnik iz COPY_REVIEW §1; IHJJ pravopis, „Veliko početno slovo”, imena) |
| strings_dashboard.xml | `task_savrsen_dan_desc` | 3 dana operi zube i ujutro i navečer. | Tri dana operi zube i ujutro i navečer. | Rečenica ne počinje brojkom; broj na početku rečenice piše se slovima (IHJJ pravopis, „Pisanje brojeva”) |
| strings_streak.xml | `streak_extended_days` | samo `one` i `other` | + `<item quantity="few">dana zaredom!</item>` | Hrvatski u Androidu ima kategorije `one`, `few` i `other` (CLDR). Bez `few` se koristi `other`, što daje isti oblik (*2 dana*), ali Lint javlja *MissingQuantity*. Sad je dosljedno s `cd_streak_length` |
| strings_streak.xml | `streak_previous_length` | samo `one` i `other` | + `<item quantity="few">Bravo za %d dana zaredom!</item>` | isto |
| PRODUCT_SPEC.md | §2.1, §3 (2×), §6 (4×), §7, §11 | stari navodi | novi tekst iz `strings*.xml` | *Odluka 4*: promijenjen je samo navedeni tekst (*Roditelj prvo mora…*, *Sigurno želiš stati?…* [NASTAVI PRANJE] [PREKINI], *Zubiće za ovo pranje već imaš*, *Tjedne misije*, Četkač, *Tri dana…*, *PREUZMI*, *Genijalno!*, *Obriši sve podatke*). Pravila nisu mijenjana |
| QuizScoring.kt | KDoc | 5 → "Genije!" | 5 → "Genijalno!" | komentar navodi tekst, *Odluka 3* |

## Brojevi s imenicom u običnim nizovima (označeno, nije mijenjano)

| Ključ | Tekst | Stanje |
|---|---|---|
| `streak_days` (StreakScreens.kt `DaysCard`) | **N** + *DANA* | **Pogreška za 1, 21, 31…** (*1 DANA* umjesto *1 DAN*). Treba ga pretvoriti u `<plurals>` (`one` DAN, `few`/`other` DANA) i u kodu pozvati `pluralStringResource`. To mijenja vrstu resursa i kod, pa nisam dirao. **Preporučeno ispraviti.** |
| `cd_shop_buy` | Kupi za %d Zubića | Trenutačno je točno jer su cijene 500, 1500, 4000 i 10 000 (*za 500 Zubića*). Bilo bi pogrešno za cijenu koja završava na 1 (*za 21 Zubić*). Ako se cijene promijene, pretvoriti u `<plurals>`. |
| `cd_streak_repair` | Popravi %1$s za %2$d Zubića | Cijena je stalna, 200 (`STREAK_REPAIR_COST`), pa je oblik točan. Vrijedi ista napomena. |

## Pitanja za vlasnika

1. **Naslov mjeseca u kalendaru** (ParentScreens.kt `MonthRow`, kod, a ne resurs): prikazuje
   *prosinac, 2026*. Prema pravopisu piše se bez zareza i s točkom iza godine: *prosinac 2026.* Kao
   samostalan naslov može i velikim slovom: *Prosinac 2026.* Format je u kodu, pa ga nisam mijenjao.
2. **„crtica” u `add_child_name_error`**: u nazivlju IHJJ-a znak `-` zove se *spojnica*, a *crtica* je
   `–`. U svakodnevnoj uporabi roditelji pod *crticom* misle na `-`, pa sam tekst ostavio. Zamijeniti
   ga riječju *spojnica*?
3. **„Kontrole”** (`parent_controls`): to je prevedenica engleskoga *Controls*. U HJP-u *kontrola*
   znači „nadzor, provjera”. Prirodnije bi bilo *Postavke*, ali to je naslov odjeljka iz dizajna i
   pitanje stila.
4. **Vrijeme 08:00 / 20:00** (`notifications_body`, MD §5): IHJJ pravopis dopušta *8.00* i *8:00*. Nula
   na početku je digitalni zapis. Ostavljeno je radi podudaranja s biračem vremena u aplikaciji.
5. **„Zubi Score”**: u nizovima se više ne pojavljuje (`lab_zubi_score` = *OCJENA ZA ZUBE*). Brend se
   još spominje u DESIGN_SPEC-u.
6. **DESIGN_SPEC.md** još navodi stari tekst (*Genije!*, *Tjedni zadaci*, *Preuzmi*, *UTIPKAJ HRANU*,
   *Analitika*, *Obriši korisnički račun i sve podatke*). Odluka 4 odnosila se samo na PRODUCT_SPEC, pa
   DESIGN_SPEC nije mijenjan.
7. **Pravna pitanja** (uvjete korištenja, pravna osnova, poštanska adresa): nisu mijenjana, kako je i
   traženo. I dalje su otvorena za vlasnika (COPY_REVIEW faza 2, P2 i P3).

## Kratko izvješće

Izmjene: strings_parent.xml 12, strings_quiz.xml 1, strings_dashboard.xml 1, strings_streak.xml 2
(stavke `few`), PRIVACY_POLICY_HR.md 5, PRIVACY_POLICY_EN.md 1, PRODUCT_SPEC.md 9 navoda,
QuizScoring.kt 1 komentar. Izmjene `hr-copy-editor`a u fazi 2 su u skladu s normom. Jedina prava
pogreška sa slaganjem broja i imenice je `streak_days` (*1 DANA*), za koju je potrebna izmjena koda.

---

# Lektura – faza 3 (uklanjanje AI stila i nove značajke)

Pregledani su svi retci iz COPY_REVIEW „Faza 3” (strings, quiz.json, foods.json, facts.json, oba
pravila privatnosti) i svi nizovi dodani nakon faze 2 (`git diff e1d69ce`): Moj Brushy, Put od 66 dana
i diploma, Pitanje dana, priča o zubaru i sažetak Za stomatologa, Hitno i pasta, Kako pomoći, Pro
pranje, zaslon za laku noć, podsjetnici, Čuvar osmijeha, uvodni vodič i predaja uređaja djetetu.
Ključevi, rezervirana mjesta i XML nisu mijenjani.

## Provjereno i ispravno (bez izmjene)

- **Točke iz predaje copy editora:** *Dopušteni su slova, razmaci i spojnice* – subjekti različitih rodova
  traže predikat u muškom rodu množine (Babić/Brozović/Težak, sročnost s više subjekata); slaganje s
  najbližim (*Dopuštena su*) također je moguće, ali nije potrebno. *Prednost dajte pasti* (D jd.),
  *s 1450* (čita se *s tisuću…*, pa *s*, ne *sa*), *na mjesto, bez sile*, *Malim ogledalom pogleda mu zube*
  (enklitika iza prve sastavnice), *Isprobaj to na Brushyju* (IHJJ pravopis, strana imena na -y:
  *Brushyja, Brushyju*), *Svaki točan odgovor: +%1$d 🦷* i ispravak putanje *Privatnost → …* u §6 su ispravni.
- **Množine (`one`/`few`/`other`):** `dashboard_slot_done` (*Osvojen je 1 Zubić / Osvojena su 2 Zubića /
  Osvojeno je 5 Zubića*, sročnost predikata s brojem), `dashboard_repair_missing` (uz 2–4 predikat u
  množini ili srednjem rodu jednine, oboje normativno), `dashboard_streak_stopped` (*nakon 1 / 21 dana*,
  G jd.), `journey_starts_in`, `journey_next_stop`, `timer_new_streak`, `parent_week_more/less`,
  `parent_week_abandoned`, `dentist_rewarded`, `dentist_brushings`, `cd_shop_buy`, `cd_streak_repair`
  (*za 21 Zubić*, A = N za neživo) i `streak_days` (*1 DAN*, zatvorena pogreška iz faze 2) su točne.
  Oblici iza *od* (*%1$d od %2$d dana*, *od %3$d Zubića*) uvijek su u genitivu, pa su točni za svaki broj.
- **Broj + imenica u običnom nizu:** `cd_brushy_milestone_done/open` (*%1$d dana: …*) dobivaju samo 7,
  14, 30 i 66 (`GOLDEN_MILESTONES`), pa je *dana* točno. Ako se doda prag 21 ili 31, treba `<plurals>`.
- **Ostalo:** *Brushy ide zubaru* i *Odmah krenite stomatologu* (dativ smjera uz glagol kretanja prema
  osobi; uz *k zubaru* standardno, IHJJ Jezični savjeti), *Ako niste sigurni je li zub trajni,*, *(2020.)*,
  *3. prosinca 2026.*, *u 1. i 6. razredu*, *1000–1450* bez razmaka, navodnici „…”, *Jutarnje se pranje*
  (enklitika unutar imenske skupine), *Vi* velikim slovom u `privacy_p_what`. Tekst za djecu
  dosljedno koristi *ti*; tekst za roditelje *Vi* (osim gumba, vidi pitanje 5).

## Izmjene

| Datoteka | Ključ / mjesto | Prije | Poslije | Pravilo i izvor |
|---|---|---|---|---|
| strings_mojbrushy.xml | `journey_arrived` | Nova razglednica čeka te na zaslonu Moj Brushy. | Nova razglednica te čeka na zaslonu Moj Brushy. | Enklitika stoji na drugom mjestu, iza prve sastavnice (*Nova razglednica*), a ne iza glagola (Babić/Brozović/Težak, red riječi – enklitike) |
| strings_mojbrushy.xml | `diploma_message` | Pranje zuba sada je tvoja navika. | Pranje zuba je sada tvoja navika. | isto: *je* iza prve sastavnice *Pranje zuba* |
| strings_mojbrushy.xml | `brushy_wardrobe_empty` | Još nemaš odjeću. | Još nemaš odjeće. | Dijelni genitiv uz zanijekani *nemati* kod gradivne/zbirne imenice (usp. *nemam vremena*; isto pravilo kao *nema interneta* u fazi 2) |
| strings_tutorial.xml | `tutorial_quiz_tonight`, `tutorial_quiz_morning` | Do tada istraži Kviz. | Dotad istraži Kviz. | Prilozi od prijedloga i priloga pišu se sastavljeno: *dosad, dotad, otad, odsad* (IHJJ pravopis, „Sastavljeno i rastavljeno pisanje”; HJP *dotad*) |
| strings_quiz.xml | `quiz_daily_text` | 3 pitanja iz riješenih razina. | Tri pitanja iz riješenih razina. | Rečenica ne počinje brojkom (IHJJ pravopis, „Pisanje brojeva”); isto kao `task_savrsen_dan_desc` u fazi 2 |
| strings_timer.xml | `timer_ready_title` | Imaš četkicu i pastu? | Imaš li četkicu i pastu? | Upitna rečenica bez upitne riječi tvori se česticom *li*; samo intonacijsko pitanje je razgovorno (Babić/Brozović/Težak, upitne rečenice) |
| strings_parent.xml | `parent_forgot_pin` | Zaboravili ste PIN? | Jeste li zaboravili PIN? | isto |
| strings_parent.xml | `parent_forgot_body` | U postavkama telefona otvorite… | U postavkama uređaja otvorite… | Pojmovnik (COPY_REVIEW faza 3, §1: *uređaj*); aplikacija radi i na tabletu, usp. *postavkama uređaja* u `privacy_p_notifications` |
| strings_parent.xml | `parent_urgent_signs_body` | …odmah nazovite hitnu. | …odmah nazovite hitnu pomoć. | *hitna* u značenju „hitna pomoć” je razgovorna elipsa (HJP *hitan*: *hitna* razg.); u hitnim uputama puni naziv |
| strings_parent.xml | `parent_urgent_call` | Kod znakova hitnog stanja nazovite hitnu. | …nazovite hitnu pomoć. | isto |
| strings_parent.xml | `privacy_p_what` | …i postavke. Ako unesete termin pregleda kod stomatologa, spremamo datum i Vašu potvrdu dolaska. Služe za praćenje… Godina rođenja služi za prilagodbu redoslijeda kvizova i savjeta za roditelje dobi djeteta. | …i postavke. Služe za praćenje… podsjetnike. Ako unesete termin pregleda kod stomatologa, spremamo datum i Vašu potvrdu dolaska. Godina rođenja služi za to da se redoslijed kvizova i savjeti za roditelje prilagode dobi djeteta. | (1) *Služe* nema izrečen subjekt i odnosi se na popis podataka; umetnuta rečenica ga je odvajala od popisa. (2) Niz genitiva *savjeta za roditelje dobi djeteta* čita se kao „roditelje dobi djeteta”; dopuna *dobi djeteta* sad stoji uz glagol *prilagode*. Sadržaj nije mijenjan |

## Mišljenje o otvorenim pitanjima copy editora

- **P1 „Pitanje dana” / „Pitanja dana”:** oba su oblika gramatički ispravna. *Pitanje dana* je ustaljen
  nazivni obrazac (*riječ dana, vijest dana*) i kao naziv ne mora brojčano odgovarati sadržaju. Ali
  tekst odmah ispod kaže *Tri pitanja*, a `quiz_daily_done` *Pitanja za danas*, pa je *Pitanja dana*
  precizniji i djetetu nema proturječja. Lektorski: prednost množini. Ako se preimenuje, promijeniti i
  `quiz_daily_locked` (*otključaj Pitanja dana*). Veliko je slovo samo na prvoj riječi (IHJJ pravopis,
  višerječni nazivi).
- **P5 gumbi za roditelje u 2. licu jednine:** norma ne propisuje oblik natpisa gumba. Kratki imperativ
  u 2. l. jd. (*Spremi, Odustani, Obriši sve podatke, Odaberi datum*) ustaljena je konvencija hrvatskih
  sučelja i ne čita se kao oslovljavanje, a infinitiv (*Spremiti*) nije idiomatičan. Usklađivanje je
  prihvatljivo uz uvjet da **rečenice, upute i pitanja** ostanu u *Vi* obliku (to je sada tako). Iznimka
  je `parent_bedtime_ending` *Nakon večernjeg pranja zatvori aplikaciju*: to je rečenica-opis postavke i
  čita se kao *ti*. Prijedlog: *Zatvaranje aplikacije nakon večernjeg pranja* (imenička sintagma, kao
  *Zvuk pri pranju*, *Podsjetnik za pregled*). Nisam mijenjao jer je to izbor stila.
- **P6 „BRAVO!!!”:** nije pravopisna pogreška. IHJJ pravopis dopušta ponavljanje uskličnika za izricanje
  jačega osjećaja. U udžbeničkom stilu preporučuje se jedan, ali za slavljenički natpis velikim slovima
  tri su prihvatljiva. Odluka je stilska.

## Pitanja za vlasnika

1. **`parent_help_brushing_body`** *pastu s fluorom veličine zrna graška*: dopuna *veličine zrna graška*
   gramatički se veže uz najbližu imenicu (*fluorom*). Roditelj će razumjeti, ali jednoznačnije je npr.
   *Na četkicu stavite pastu s fluorom, količinu veličine zrna graška.* Prepuštam copy editoru.
2. **`lab_dairy` „Mliječno”:** poimeničen pridjev kao naziv skupine je razgovoran; standardno je
   *Mliječni proizvodi* (dulje za gumb). Ostavljeno.
3. **„Pro pranje”:** *pro* je anglizam (*pro* = profesionalno). Ako je to namjerni naziv značajke, ostaje;
   inače *Temeljito pranje*. Nije mijenjano.
4. **`tutorial_gift_body`** *za svog Brushyja*: IHJJ u pisanom standardu daje prednost oblicima *svojega /
   svoga*, ali *svog* je normativan. Ostavljeno.

## Kratko izvješće

Izmjene: strings_parent.xml 5, strings_mojbrushy.xml 3, strings_tutorial.xml 2, strings_quiz.xml 1,
strings_timer.xml 1 (ukupno 12 nizova). JSON, PRIVACY_POLICY_HR.md i izmjene copy editora u fazi 3 su u
skladu s normom i nisu dirani. Nijedan test ne provjerava izmijenjene nizove. `validate_content.py`
ispisuje OK, a `testDebugUnitTest` prolazi.

# Lektura – faza 4 (foods.json, Zubi Score v2)

Norma: *Hrvatski pravopis* IHJJ, HJP, Babić/Brozović/Težak. Pregledana su sva polja `name` i `comment`
za svih 168 namirnica i svi nazivi svojstava (pillovi), uz prioritet na popis iz COPY_REVIEW „Hand-over
(phase 4)”. Id-ovi, ocjene, pseudonimi i struktura JSON-a nisu mijenjani. `validate_content.py` ispisuje OK
(svi komentari ostaju jedna rečenica i do 86 znakova). Gradle nije pokretan.

## Izmjene

| Datoteka | Ključ / id | Prije | Poslije | Pravilo i izvor |
|---|---|---|---|---|
| foods.json | `apple` comment | …a nakon nje popij vodu jer je malo kisela. | …a nakon nje popij vodu, jer je malo kisela. | Zarez ispred zavisne uzročne rečenice s *jer* (IHJJ pravopis, „Zarez”, zavisnosložene rečenice) |
| foods.json | `pear` comment | …a poslije popij vodu jer je malo kisela. | …a poslije popij vodu, jer je malo kisela. | isto |
| foods.json | `strawberry` comment | …a nakon njih popij vodu jer su malo kisele. | …a nakon njih popij vodu, jer su malo kisele. | isto |
| foods.json | `olives` comment | …a nakon njih popij vodu jer su malo kisele. | …a nakon njih popij vodu, jer su malo kisele. | isto |
| foods.json | `cherry_tomatoes` comment | …a nakon njih popij vodu jer su malo kisele. | …a nakon njih popij vodu, jer su malo kisele. | isto |
| foods.json | `gummies` comment | Gumeni bomboni puni su šećera i lijepe se… | Gumeni bomboni su puni šećera i lijepe se… | Enklitika *su* ide iza prve sastavnice (subjekta *Gumeni bomboni*), ne iza imenskoga dijela predikata (Babić/Brozović/Težak, red enklitika); kao u `cookies`, `donut` |
| foods.json | `melon` comment | Šećer u dinji skriven je u vlaknima, pa je dinja fina užina. | Šećer u dinji je skriven u vlaknima, pa je dinja fina užina. | isto: *je* iza *Šećer u dinji* |
| foods.json | `grape_juice` comment | I sok od grožđa bez dodanog šećera pun je šećera, pa uz obrok uzmi samo jednu čašu. | I sok od grožđa bez dodanog šećera je pun šećera, pa uz obrok uzmi samo jednu čašu. | isto; ponavljanje *šećera* ostavljeno jer je poanta rečenice (opovrgava mit o soku „bez šećera”) |
| foods.json | `fruit_tea_honey` comment | Med u čaju je isto šećer, pa… | Med u čaju je isto što i šećer, pa… | *isto* u značenju „također” razgovorno je; *isto što i* standardno i usklađeno s `honey` (HJP *isti*, *isto*) |
| foods.json | `crackers` comment | …pa poslije popij vode. | …pa poslije popij vodu. | Jedan oblik u cijeloj datoteci (*popij vodu*, glosar faze 4); partitiv je gramatičan, ali ostali komentari imaju akuzativ |
| foods.json | `popcorn` comment | …pa nakon grickanja popij vode. | …pa nakon grickanja popij vodu. | isto |

Ukupno 11 izmjena u 11 komentara. Imena i nazivi svojstava nisu mijenjani.

## Provjereno i ispravno (bez izmjene)

- *Za bakterije je med isto što i šećer* (`honey`): *isto što i* je standardna usporedba, a *je* stoji iza
  prve sastavnice *Za bakterije*.
- *Kad se jabuka zgnječi, šećer izlazi iz vlakana* (`apple_puree`): bezlično-opće 3. lice (*zgnječi*)
  ispravno je; *zgnječiš* bi dodalo oslovljavanje bez potrebe.
- *gutljaj vode spere mrvice sa zuba* (`chicken_schnitzel`): *sa* ispred *z* je ispravno (IHJJ pravopis,
  „Prijedlozi s i sa”); *spere* je svršeni glagol *sprati*, ispravno uz jednokratni *gutljaj*.
- *Sir je dobar za zube, a tijesto bureka ostaje na njima* (`burek_cheese`): *njima* se jednoznačno odnosi
  na *zube*; sir je jednina.
- *pa ga pij uz obrok, a ne prije spavanja* (`milk`): red enklitika i imperativ ispravni.
- Slaganje u množini (*Štrukli … nemaju … i fini su*, *Mahune … imaju … i fine su*, *Okruglice … imaju … i
  fine su*): *štrukli* je m. mn., *mahune* i *okruglice* ž. mn.; oblici su ispravni.
- Nazivi *Bijela kifla* i *Pereci s čokoladom*: ispravni; *pereci* je mn. od *perec*.
- Prijedlozi *s/sa* u svim imenima (*sa sirom*, *sa šunkom*, *sa sjemenkama*, *s čokoladom*, *s mlincima*…).
- Nazivi svojstava (27 različitih): bez pogrešaka.
- *Ovaj gazirani napitak* (`lemon_lime_soda`): zaslon prikazuje i ime, pa je *ovaj* razumljiv; stilski izbor.

## Pitanja za vlasnika

1. **`diet_cola` „Kola nema šećera”.** *Kola* za piće je u govoru jd., a po HJP-u *kola* je prvenstveno
   množinska imenica (vozilo). Ostavljeno u jednini kao u *Kola bez šećera*; alternativa je *Cola* /
   *Kola* s množinom (*Kola nemaju šećera, ali su jako kisela*). Treba odluka.
2. **`smoothie` „U smoothieju”.** Pravopis dopušta *smoothieju* (izvorno pisanje, nastavak) ili
   prilagođeno *smutiju*; nije mijenjano jer je naziv u upotrebi od ranijih faza.
3. **Zarez ispred *jer***. Pravopisna literatura nije posve jedinstvena (zarez se katkad izostavlja kad je
   uzročna rečenica kratka). Primijenjeno je strože, uobičajeno pravilo; ako vlasnik želi bez zareza,
   vratiti u svih pet komentara.

## Kratko izvješće

11 izmjena (5 zareza, 3 raspored enklitika, 1 leksička, 2 usklađivanja oblika *vodu*; svi u `comment`).
Sve stavke popisa copy editora provjereno; od njih su izmijenjene dvije (*grape_juice*, *melon*), ostale su
ispravne. `validate_content.py` ispisuje OK.
