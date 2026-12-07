# Plan poglavlja: 10 × 5 × 5

Cilj (vlasnik, 2026-12-07): **10 poglavlja × 5 razina × 5 pitanja = 250 pitanja**, svaka razina sa svojim
komadićem priče. Danas kviz ima 4 poglavlja × 4 razine = **80 pitanja**. Ovdje piše gdje postojeće razine
idu u novim poglavljima i koliko novih treba. Naslovi poglavlja su prijedlozi autorice.

| # | Poglavlje | Glavni lik/i | Postojeće razine koje ulaze | Novih razina |
|---|---|---|---|---|
| 1 | Tajna sjajnog osmjeha ✨ | Brushy | — | 5 |
| 2 | Četkasta pustolovina 🪥 | Brushy | ch2_l1 Četkica i pasta, ch2_l2 Dvije minute, ch2_l3 Svaki kutak, ch2_l4 Pametne navike | 1 |
| 3 | Napad Šećerne vile 🍭 | Vila | ch1_l1 Upoznaj neprijatelja, ch1_l2 Skriveni šećer, ch1_l4 Kiselina i grickanje | 2 |
| 4 | Gdje se Kario skrio 🦠 | Kario | ch3_l4 Znakovi upozorenja | 4 |
| 5 | Dr. Zubić kuha 🥗 | Dr. Zubić | ch1_l3 Superhrana za zube | 4 |
| 6 | Flosi u akciji 💪 | Flosi | ch4_l3 Konac i voda | 4 |
| 7 | Tajna zdravih zubića 🤭 → prijedlog: **Kod Dr. Zubića** | Dr. Zubić | ch3_l1 Zubar je prijatelj, ch3_l2 Svakih 6 mjeseci, ch3_l3 Što zubar radi, ch4_l4 Zaštiti osmijeh | 1 |
| 8 | Veliko putovanje zuba 🦷 | Brushy | ch4_l1 Mliječni i trajni, ch4_l2 Kutnjaci i caklina | 3 |
| 9 | Osmijeh u školi 🎒 | svi | — | 5 |
| 10 | Spasimo osmijeh 😁 | svi | — (završna misija: miješana pitanja iz svih poglavlja) | 5 |
| | **Ukupno** | | **16 razina (80 pitanja)** | **34 razine (170 pitanja)** |

## Mišljenje o popisu (iskreno)

- Popis je dobar: svako poglavlje ima jasnu temu i "negativca" ili pomagača, a Kario i "pronađi" su
  savršen par.
- **Nedostaje posjet zubaru.** Kviz danas ima cijelo poglavlje "Kod zubara" (4 razine), a to je jedna od
  najvažnijih poruka istraživanja (i aplikacija nagrađuje posjet zubaru). U popisu ga nema.
- **7. "Tajna zdravih zubića"** se preklapa s 1. ("Tajna sjajnog osmjeha") i 10. ("Spasimo osmijeh"): sva tri
  su "kako čuvati osmijeh". Prijedlog: 7. postaje **"Kod Dr. Zubića"** (posjet zubaru, zaštita zubi), pa
  posjet zubaru ima svoje mjesto, a Dr. Zubić ima dva poglavlja (5. i 7.).
- **Dr. Zubić "(Dr. Brushy)"**: treba odlučiti je li to Brushy u kuti ili zaseban lik (vidi
  AUTHORING_GUIDE §4). Ako je Brushy, ne mogu biti zajedno na slici.
- **Opseg je velik**: 50 razina × oko 6 slika = **oko 300 slika priče** i 170 novih pitanja. Da bude izvedivo:
  - kratke priče po razini: uvod 2, jedan trenutak prije pitanja, kraj 1;
  - 2–4 pozadine po poglavlju, korištene više puta;
  - oko 35 poza ukupno (5 likova × 6–8 poza), crtanih jednom za cijelu igru.
- **Redoslijed za mlađu djecu**: aplikacija danas mlađoj djeci (≤ 8 g.) stavlja "lakša" poglavlja naprijed.
  Uz priču koja ide od 1. do 10. to bi pomiješalo priču. Prijedlog: ukinuti to premještanje kad priče
  stignu (odluka vlasnika).

## Kad sadržaj stigne

1. Postojeća pitanja se premjeste u nova poglavlja prema tablici (id-jevi postaju `ch1`…`ch10`, `chN_l1`…`chN_l5`).
   Stari id-jevi bi tada pokazivali na druge razine, pa se testerima stari rezultati kviza jednom obrišu
   (zarađeni Zubići ostaju). Aplikacija još nije na Playu, pa je to prihvatljivo.
2. Nova pitanja idu u `quiz.json` istim oblikom (4 odgovora sa sličicama, pomoć, objašnjenje, izvor).
3. Priča svakog poglavlja ide u `stories/chN/story.json`, slike uz nju; provjera iz AUTHORING_GUIDE §7.
