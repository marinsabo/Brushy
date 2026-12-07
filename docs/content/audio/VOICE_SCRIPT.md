# Brushy govori – upute za snimanje

Ukupno **29 snimaka**: 16 za vrijeme pranja (8 dnevnih i 8 večernjih) i 13 za ekrane prije i nakon
pranja te za uvodni vodič. Brushy kratko kaže ono najvažnije s ekrana, za djecu koja još ne čitaju; ne mora pročitati sve što piše.
Snimke koje nedostaju aplikacija preskače, pa ih možete dodavati postupno.

## Kako predati snimke

1. Svaku rečenicu snimite kao zasebnu datoteku. Format nije važan (m4a s mobitela, wav, mp3, ogg).
2. Datoteku nazovite kao u tablici, bez nastavka ili s njim: `day_start.m4a`,
   `brushy_voice_day_start.wav` i `brushy_voice_day_start.ogg` su sve u redu.
3. Sve stavite u jednu mapu i predajte je Claudeu, ili sami pokrenite iz korijena projekta:
   `python3 -I docs/content/audio/import_voice.py ~/putanja/do/mape`

Skripta provjeri nazive, skrati tišinu na početku i kraju, ujednači glasnoću svih snimaka,
pretvori ih u mono OGG i spremi u `app/src/main/res/raw/`. Na kraju ispiše koje snimke još
nedostaju. Treba joj `ffmpeg` (`sudo apt install ffmpeg`). Stanje bez uvoza:
`python3 -I docs/content/audio/import_voice.py --check`

## Dnevne snimke

| Datoteka                           | Kada se čuje                           | Rečenica                            | Ciljano trajanje |
| ---------------------------------- | -------------------------------------- | ----------------------------------- | ---------------- |
| `brushy_voice_day_start.ogg`       | Početak i prva zona                    | Kreni gore desno!                   | 1,2–1,6 s        |
| `brushy_voice_day_upper_left.ogg`  | Druga zona                             | Sad peri gore lijevo!               | 1,4–1,8 s        |
| `brushy_voice_day_lower_right.ogg` | Treća zona                             | Sad peri dolje desno!               | 1,4–1,8 s        |
| `brushy_voice_day_halfway.ogg`     | Odmah nakon upute za treću zonu        | Na pola si!                         | 0,9–1,3 s        |
| `brushy_voice_day_lower_left.ogg`  | Četvrta zona                           | Još dolje lijevo!                   | 1,2–1,6 s        |
| `brushy_voice_day_last_ten.ogg`    | Deset sekundi do kraja                 | Još samo deset sekundi!             | 1,2–1,6 s        |
| `brushy_voice_day_pro_inner.ogg`   | Pro pranje: unutarnja strana iste zone | Sad peri s unutarnje strane!        | 1,2–1,6 s        |
| `brushy_voice_day_pro_finish.ogg`  | Pro pranje: zadnjih deset sekundi      | Za kraj operi vrhove zubi i jezik! | 1,4–1,8 s        |

## Večernje snimke

| Datoteka                               | Kada se čuje                           | Rečenica                            | Ciljano trajanje |
| -------------------------------------- | -------------------------------------- | ----------------------------------- | ---------------- |
| `brushy_voice_evening_start.ogg`       | Početak i prva zona                    | Polako kreni gore desno.            | 1,7–2,1 s        |
| `brushy_voice_evening_upper_left.ogg`  | Druga zona                             | Sad prijeđi gore lijevo.            | 1,6–2,0 s        |
| `brushy_voice_evening_lower_right.ogg` | Treća zona                             | Sad prijeđi dolje desno.            | 1,6–2,0 s        |
| `brushy_voice_evening_halfway.ogg`     | Odmah nakon upute za treću zonu        | Super ti ide.                       | 1,0–1,4 s        |
| `brushy_voice_evening_lower_left.ogg`  | Četvrta zona                           | Još samo dolje lijevo.            | 1,6–2,0 s        |
| `brushy_voice_evening_last_ten.ogg`    | Deset sekundi do kraja                 | Još samo deset sekundi.            | 1,6–2,0 s        |
| `brushy_voice_evening_pro_inner.ogg`   | Pro pranje: unutarnja strana iste zone | Polako peri s unutarnje strane.     | 1,6–2,0 s        |
| `brushy_voice_evening_pro_finish.ogg`  | Pro pranje: zadnjih deset sekundi      | Za kraj operi vrhove zubi i jezik. | 1,6–2,0 s        |

## Snimke izvan pranja

Ove snimke nemaju večernju inačicu. Večernje rečenice (`bravo_evening`, `goodnight`) recite tiho i
mirno, ostale vedro.

| Datoteka                                 | Kada se čuje                                            | Rečenica                                                                               | Ciljano trajanje |
| ---------------------------------------- | ------------------------------------------------------- | -------------------------------------------------------------------------------------- | ---------------- |
| `brushy_voice_ready.ogg`                 | Ekran „Imaš li četkicu i pastu?” prije pranja           | Imaš li četkicu i pastu? Stavi malo paste i krećemo u avanturu!                                | 4,5–6 s          |
| `brushy_voice_bravo_morning.ogg`         | BRAVO nakon jutarnjeg pranja                            | Bravo! Super početak dana! Vidimo se večeras.                                         | 2,5–3,5 s        |
| `brushy_voice_bravo_afternoon.ogg`       | BRAVO nakon pranja poslijepodne                         | Bravo! Zubi blistaju! Vidimo se sutra ujutro.                                          | 2,5–3,5 s        |
| `brushy_voice_bravo_evening.ogg`         | BRAVO nakon večernjeg pranja                            | Bravo! Zubi blistaju. Do jutra samo voda.                                              | 3–4 s            |
| `brushy_voice_goodnight.ogg`             | Tamni ekran „Brushy spava”                              | Laku noć! Vidimo se ujutro.                                                            | 2–3 s            |
| `brushy_voice_tutorial_hello.ogg`        | Vodič, 1. korak                                         | Bok! Ja sam Brushy. Skupljaj Zubiće i ja ću rasti!                               | 3,5–4,5 s        |
| `brushy_voice_tutorial_today.ogg`        | Vodič, 2. korak (Danas)                                 | Svaki dan operi zube ujutro i navečer.                                                 | 2,5–3,5 s        |
| `brushy_voice_tutorial_week.ogg`         | Vodič, 3. korak (Ovaj tjedan)                           | Svaki krug je jedan dan. Munja broji dane zaredom!                         | 4–5 s            |
| `brushy_voice_tutorial_tasks.ogg`        | Vodič, 4. korak (Tjedne misije)                         | Riješi misiju i dobij četrdeset Zubića!                                      | 3–4 s            |
| `brushy_voice_tutorial_zubici.ogg`       | Vodič, 5. korak (Zubići)                                | Zubiće dobivaš za pranje zuba, kvizove i misije. Njima kupuješ nove stvari u Trgovini! | 5–6,5 s          |
| `brushy_voice_tutorial_brush.ogg`        | Vodič, zadnji korak kad je vrijeme za pranje            | Idemo oprati zube!                                                                     | 1,2–1,8 s        |
| `brushy_voice_tutorial_quiz_tonight.ogg` | Vodič, zadnji korak ujutro kad je pranje već obavljeno  | Vidimo se večeras! Dotad zaigraj Kviz!                                                 | 2,5–3,5 s        |
| `brushy_voice_tutorial_quiz_morning.ogg` | Vodič, zadnji korak navečer kad je pranje već obavljeno | Vidimo se ujutro! Dotad zaigraj Kviz!                                                  | 2,5–3,5 s        |

Prvi korak vodiča na ekranu piše djetetovo ime („Bok, Mia!”), a snimka ga ne izgovara.

U Pro pranju vanjska strana svake zone koristi iste snimke kao obično pranje
(„Kreni gore desno!”, „Sad peri gore lijevo!” …). Snimka „Još samo deset sekundi!” tada se ne
čuje jer zadnjih deset sekundi najavljuje snimka „Za kraj operi vrhove zubi i jezik!”.

## Snimanje i provjera

- Govorite razgovijetno, kao da ste uz dijete pred ogledalom. Dnevne upute recite vedro,
  a večernje mirnim i toplim glasom. Zadržite jasan izgovor uz manji naglasak.
- Snimajte u tihoj prostoriji, s mikrofonom 15–20 cm od usta. Između rečenica ostavite kratku
  stanku. Glasnoću i tišinu na rubovima ujednačuje skripta za uvoz.
- Provjerite upute na zvučniku mobitela. Posebno poslušajte čuju li se jasno riječi
  „gore”, „dolje”, „lijevo” i „desno”. Na ekranu BRAVO prvo se čuje završni zvuk,
  a zatim Brushyjeva rečenica.
- Aplikacija od 18:00 do 03:59 (kao večernji BRAVO) bira večernje snimke i smanjuje glasnoću svih znakova.
  Kad pojedina snimka nedostaje, čuju se dostupni zvučni znakovi. Upute na pola pranja
  i deset sekundi prije kraja imaju samo govor.
- Zvučni znakovi `brushy_chime.wav` i `brushy_finish.wav` izvorni su i dostupni pod CC0 1.0.
  Ponovno ih izradite iz korijena projekta naredbom `python3 -I docs/content/audio/generate_cues.py`.
