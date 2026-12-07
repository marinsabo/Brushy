# Priče u kvizu: upute za pisanje i crtanje

Za autoricu priča. Ovdje piše kako priča ulazi u aplikaciju, koliko teksta stane, koje slike trebaju i kako
provjeriti svoj rad. Motor priča već je ugrađen: kad stigne tekst i slike, samo ih ubacimo u mape opisane dolje.

## 1. Kako priča radi u kvizu

- Kviz ima **10 poglavlja**. Svako poglavlje ima **5 razina**, a svaka razina **5 pitanja**.
- Svaka razina ima svoj komadić priče. Dijete ga vidi **kao strip**: sliku po sliku, i dodirom na **DALJE**
  ide na sljedeću.
- Priča razine ima tri dijela:
  1. **Uvod**: prije prvog pitanja, najviše 5 slika (preporuka 2–3).
  2. **Prije pitanja**: prije bilo kojeg od 5 pitanja smije doći 1–3 slike. Ne mora prije svakog.
     Pitanje tada postaje Brushyjev problem ("O ne! Vila je prosula sirup… Što Brushy treba?").
  3. **Kraj**: poslije zadnjeg pitanja, a prije ekrana s rezultatom, najviše 4 slike (preporuka 1–2).
- Priča **nikad ne ovisi o točnosti odgovora**: kraj je isti i s 0/5 i s 5/5. Tako dijete nikad ne zapne.
- Priča ne donosi Zubiće. Zubiće daju samo pitanja, kao i dosad.
- Kad dijete ponavlja razinu, može dodirnuti **"Preskoči priču"**. Prvi put mora proći kroz nju.

## 2. Što dijete radi u priči

Osim čitanja, slika može tražiti jednu od dvije radnje:

**Izbor (od 2)**: dijete bira jedan od dva gumba.
- Ako je jedan izbor "krivi", Brushy kratko kaže zašto, taj gumb izblijedi i dijete bira opet.
  Nitko ne gubi bodove.
- Ako su oba izbora dobra, to je slobodna odluka: Brushy odgovori na izabrani i priča ide dalje.

**Pronađi i dodirni**: dijete traži nešto na slici (npr. Kario se skriva iza tanjura) i dodirne ga.
- Na jednoj slici mogu biti 1–3 stvari za pronaći.
- Ako dijete dvaput promaši, mjesto zasvijetli žuto, pa ga nitko ne može zapeti tražiti.

Animacija nema: slike se ne miču. "Pronađi" radi na mirnoj slici.

## 3. Koliko teksta (djeca od 7 godina tek uče čitati)

| Što | Najviše | Preporuka |
|---|---|---|
| Oblačić (što lik kaže) | 8 riječi | 3–6 riječi |
| Oblačića na slici | 2 | 1 |
| Pripovjedač (traka na vrhu slike) | 20 riječi | 1 kratka rečenica |
| Pitanje uz izbor/pronađi | 8 riječi | |
| Tekst na gumbu izbora | 4 riječi | 1–2 riječi |
| Odgovor na izbor / "pronašao si" | 12 riječi | |
| Likova na jednoj slici | 3 | 1–2 |

Ako je granica prijeđena, automatska provjera (poglavlje 7) javi točno koja slika i koji tekst.

Svaka slika može imati i **snimku** (glas čita pripovjedača i oblačiće). Za mlađu djecu to puno znači.
Snimke nisu obavezne, ali ako ih ima za jednu razinu, neka budu za sve slike te razine.

## 4. Likovi i poze

Popis likova i njihovih poza je u `app/src/main/assets/content/stories/cast.json`. Trenutno:

| id | Ime | Poze |
|---|---|---|
| `brushy` | Brushy | stand, happy, sad, wink (već postoje u aplikaciji), surprised, thinking, pointing, brave (treba nacrtati) |
| `vila` | Šećerna vila | stand, sneaky, laugh, angry, surprised, flying, defeated |
| `flosi` | Flosi | stand, happy, stretch, pointing, worried, cheer |
| `dr_zubic` | Dr. Zubić | stand, thumbs, worried (zasad Brushyjeva liječnička slika iz aplikacije), cooking, explaining, happy |
| `kario` | Kario | stand, sneaky, hiding, laugh, scared, defeated |

Poza se smije dodati ili preimenovati: samo javi, ili dopiši u `cast.json`. Novi lik isto tako.

**Otvoreno pitanje:** je li Dr. Zubić Brushy u bijeloj kuti (onda ne može biti na istoj slici s Brushyjem)
ili zaseban lik? Zasad koristi Brushyjeve liječničke slike koje već imamo.

## 5. Slike: pravila za crtanje (AI)

Slika u aplikaciji se **slaže iz slojeva**: pozadina + izrezani likovi + oblačići. Oblačiće i tekst crta
aplikacija, **nikad ih ne crtaj u sliku**. Tako lik izgleda isto na svakoj slici, a tekst se može ispraviti bez
novog crtanja.

**Pozadine**
- Uspravne, omjer **3:4**, veličina **768 × 1024 px**, format WebP (može i PNG, mi pretvorimo).
- Bez likova i bez teksta. Donja trećina neka bude "pod" na kojem likovi stoje, a gornji dio
  mirniji, jer tamo ide traka pripovjedača.
- Jedna pozadina se smije koristiti na više slika (preporuka: 2–4 pozadine po poglavlju).

**Likovi (izrezi)**
- Svaka poza je zasebna slika lika **na prozirnoj pozadini**, cijelo tijelo, stopala na donjem rubu slike,
  bez sjene na podu.
- Visina oko **1024 px**, širina koliko lik treba. Format WebP ili PNG s prozirnošću.
- Lik gleda **udesno** ili prema gledatelju; aplikacija ga zna zrcaliti da gleda ulijevo.
- Isti stil, iste boje i iste proporcije u svim pozama. Najlakše: prvo napravi jednu "referentnu" sliku lika,
  pa svaku pozu generiraj iz nje.

**Stvari za pronaći** (npr. Kario koji viri iza čaše): mali izrez na prozirnoj pozadini, ili nacrtan izravno
u pozadinu. Mjesto se zadaje brojevima (poglavlje 6).

Dok slika ne postoji, aplikacija na njezinom mjestu crta obojeni lik s imenom i pozom, pa se priča može
isprobati i prije crteža.

## 6. Kako se priča zapisuje

Svako poglavlje ima svoju mapu: `app/src/main/assets/content/stories/<poglavlje>/` (npr. `ch3/`). U njoj su
`story.json` (tekst priče), pozadine i snimke tog poglavlja. Izrezi likova idu u `stories/cast/<lik>/<poza>.webp`.

Ako ti je JSON nezgodan, piši priču u tablici ili dokumentu po ovom istom redoslijedu (razina → uvod / prije
pitanja N / kraj → slika po slika), a mi je prepišemo. Primjer cijele razine je u
`app/src/debug/assets/content/stories/ch1/story.json` (demo koji se vidi samo u testnoj verziji).

Jedna slika izgleda ovako:

```json
{
  "background": "kuhinja.webp",
  "narration": "Ali tko to leti kroz kuhinju?",
  "characters": [
    { "who": "brushy", "pose": "surprised", "place": "left" },
    { "who": "vila", "pose": "laugh", "place": "right", "y": 0.8, "flip": true }
  ],
  "bubbles": [ { "who": "vila", "text": "Hi-hi! Volim šećer!" } ],
  "audio": "ch3_l1_02.ogg"
}
```

- `background`: datoteka iz mape poglavlja, ili boja poput `"#FFF3D6"`.
- `characters`: tko je na slici. `place` je `left`, `center` ili `right`. Za precizno mjesto:
  `x` (0 = lijevi rub, 1 = desni rub), `y` (gdje su stopala: 1 = dno, 0.8 = malo u zraku), `size`
  (visina lika kao dio visine slike, zadano 0.55). `flip: true` zrcali lika.
- `bubbles`: oblačić se sam postavi iznad glave lika koji govori. Ako taj lik nije na slici, oblačić je dolje.
- `narration`: traka na vrhu slike.
- `audio`: snimka u mapi poglavlja (OGG ili MP3).

**Izbor:**

```json
"interaction": {
  "type": "choice",
  "prompt": "Pomozi Brushyju!",
  "options": [
    { "text": "Pozovi pomoć", "icon": "toothbrush", "right": true, "reply": "Super ideja! Zajedno smo jači!" },
    { "text": "Pojedi bombon", "icon": "candy_cane", "right": false, "reply": "Hmm, to Vila želi! Probaj drugo." }
  ]
}
```

`icon` je neobavezna sličica na gumbu (iste sličice kao u odgovorima kviza). Krivi izbor mora imati `reply`.
`replyBy` bira tko odgovara (zadano Brushy).

**Pronađi i dodirni:**

```json
"interaction": {
  "type": "find",
  "prompt": "Pronađi Karija i dodirni ga!",
  "targets": [ { "x": 0.8, "y": 0.63, "r": 0.1, "image": "kario_viri.webp", "size": 0.2 } ],
  "found": "Evo ga! Ne možeš se sakriti!"
}
```

`x` i `y` su sredina mjesta (0–1 po širini i visini slike), `r` polumjer mjesta kao dio širine.
`image` je neobavezan izrez koji se tamo nacrta (`size` je njegova širina kao dio širine slike).

Cijela razina:

```json
{
  "chapter": "ch3",
  "title": "Napad Šećerne vile",
  "levels": [
    {
      "level": "ch3_l1",
      "intro": [ "…slike…" ],
      "beforeQuestion": { "1": [ "…" ], "4": [ "…" ] },
      "ending": [ "…" ]
    }
  ]
}
```

Brojevi u `beforeQuestion` su redni brojevi pitanja u razini (1–5).

## 7. Provjera

1. **Automatska provjera teksta** (Marin ili Claude pokreće):
   `./gradlew :app:testDebugUnitTest --tests '*StoryContentTest*'`.
   Javlja svaki problem s točnim mjestom, npr. `ch3/ch3_l1 intro 2: bubble "…" has 11 words, at most 8`,
   i popis slika i snimki koje još nedostaju.
2. **Pregled svih slika bez igranja**: `./gradlew :app:recordRoborazziDebug --tests '*StoryProofScreenshotTest*'`
   napravi sliku ekrana za svaku sliku priče u `app/build/outputs/roborazzi/stories/`, kako će izgledati na
   mobitelu (i izbor nakon krivog odgovora, i "pronađi" kad zasvijetli).
3. **Na mobitelu**: testna (debug) verzija aplikacije.

## 8. Redoslijed rada

1. Pilot: jedno poglavlje ("Napad Šećerne vile") do kraja, s pravim slikama. Isprobati s djecom.
2. Tek onda ostalih 9, prema `CHAPTER_PLAN.md`.
3. Nova pitanja trebaju izvor (kao postojeća: polje `source`) i stomatološku provjeru, kao i dosad.
