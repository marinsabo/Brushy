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
