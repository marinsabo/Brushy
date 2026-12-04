# Brushy govori – upute za snimanje

Snimite svaku rečenicu kao zasebnu datoteku u `app/src/main/res/raw/`. Koristite
nazive iz tablice i izvezite mono OGG (Vorbis) ili PCM WAV. Za WAV zadržite isti
naziv i zamijenite nastavak s `.wav`. Za svaki naziv dodajte samo jednu datoteku.

## Dnevne snimke

| Datoteka | Kada se čuje | Rečenica | Ciljano trajanje |
|---|---|---|---|
| `brushy_voice_day_start.ogg` | Početak i prva zona | Kreni gore desno! | 1,2–1,6 s |
| `brushy_voice_day_upper_left.ogg` | Druga zona | Sad četkaj gore lijevo! | 1,4–1,8 s |
| `brushy_voice_day_lower_right.ogg` | Treća zona | Sad četkaj dolje desno! | 1,4–1,8 s |
| `brushy_voice_day_halfway.ogg` | Odmah nakon upute za treću zonu | Na pola si! | 0,9–1,3 s |
| `brushy_voice_day_lower_left.ogg` | Četvrta zona | Još dolje lijevo! | 1,2–1,6 s |
| `brushy_voice_day_last_ten.ogg` | Deset sekundi do kraja | Još deset sekundi! | 1,2–1,6 s |
| `brushy_voice_day_pro_inner.ogg` | Pro pranje: unutarnja strana iste zone | Sad s unutarnje strane! | 1,2–1,6 s |
| `brushy_voice_day_pro_finish.ogg` | Pro pranje: zadnjih deset sekundi | Sad žvačne plohe i jezik! | 1,4–1,8 s |
| `brushy_voice_day_spit.ogg` | Na kartici nakon završnog zvuka | Ispljuni pjenu, ne ispiri vodom! | 1,7–1,9 s |

## Večernje snimke

| Datoteka | Kada se čuje | Rečenica | Ciljano trajanje |
|---|---|---|---|
| `brushy_voice_evening_start.ogg` | Početak i prva zona | Polako kreni gore desno. | 1,7–2,1 s |
| `brushy_voice_evening_upper_left.ogg` | Druga zona | Sad prijeđi gore lijevo. | 1,6–2,0 s |
| `brushy_voice_evening_lower_right.ogg` | Treća zona | Sad prijeđi dolje desno. | 1,6–2,0 s |
| `brushy_voice_evening_halfway.ogg` | Odmah nakon upute za treću zonu | Lijepo ti ide. | 1,0–1,4 s |
| `brushy_voice_evening_lower_left.ogg` | Četvrta zona | Još nježno dolje lijevo. | 1,6–2,0 s |
| `brushy_voice_evening_last_ten.ogg` | Deset sekundi do kraja | Još malo, deset sekundi. | 1,6–2,0 s |
| `brushy_voice_evening_pro_inner.ogg` | Pro pranje: unutarnja strana iste zone | Polako s unutarnje strane. | 1,6–2,0 s |
| `brushy_voice_evening_pro_finish.ogg` | Pro pranje: zadnjih deset sekundi | Još žvačne plohe i jezik. | 1,6–2,0 s |
| `brushy_voice_evening_spit.ogg` | Na kartici nakon završnog zvuka | Ispljuni pjenu, ne ispiri vodom! | 1,7–1,9 s |

U Pro pranju vanjska strana svake zone koristi iste snimke kao obično pranje
(„Kreni gore desno!”, „Sad četkaj gore lijevo!” …). Snimka „Još deset sekundi!” tada se ne
čuje jer zadnjih deset sekundi najavljuje snimka za žvačne plohe.

## Snimanje i provjera

- Govorite razgovijetno, kao da ste uz dijete pred ogledalom. Dnevne upute recite vedro,
  a večernje mirnim i toplim glasom. Zadržite jasan izgovor uz manji naglasak.
- Snimajte u tihoj prostoriji, s mikrofonom 15–20 cm od usta. Ujednačite glasnoću snimaka
  i skratite tišinu na početku i kraju. Ciljajte na vrhove oko −6 dBFS.
- Provjerite upute na zvučniku mobitela. Posebno poslušajte čuju li se jasno riječi
  „gore”, „dolje”, „lijevo” i „desno”. Na kartici nakon pranja prvo se čuje kratki zvuk,
  a zatim završna uputa koja traje do dvije sekunde.
- Aplikacija od 21:00 do ponoći bira večernje snimke i smanjuje glasnoću svih znakova.
  Kad pojedina snimka nedostaje, čuju se dostupni zvučni znakovi. Upute na pola pranja
  i deset sekundi prije kraja imaju samo govor.
- Zvučni znakovi `brushy_chime.wav` i `brushy_finish.wav` izvorni su i dostupni pod CC0 1.0.
  Ponovno ih izradite iz korijena projekta naredbom `python3 -I docs/content/audio/generate_cues.py`.
