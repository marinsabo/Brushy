# Zasluge / Attributions

Short form, ready to show in the app (Croatian first, English below). Keep this list in sync
with `docs/design/ASSET_MANIFEST.md`.

## HR (za prikaz u aplikaciji)

**Ilustracije i ikone**
- Lik Brushy i ilustracije zuba: generirano umjetnom inteligencijom (Gemini 3.1 Flash Image),
  uređeno za aplikaciju Brushy.
- Ikone s Flaticona (besplatna licenca uz navođenje autora):
  - dizajn: Freepik, s Flaticona (jabuka, kalendar, slatkiš, zub, čisti zub, konfeti, sladoled,
    žarulja, munja, minus, sok od naranče, štit, kružni grafikon, korisnik)
  - dizajn: Pixel perfect, s Flaticona (kvačica, kruna, postavke)
  - dizajn: juicy_fish, s Flaticona (kućica s kvačicom)
  - dizajn: iconixar, s Flaticona (čokolada)
  - dizajn: ariefstudio, s Flaticona (zatvori)
  - dizajn: Nsit, s Flaticona (brončana i srebrna značka)
  - dizajn: edt.im, s Flaticona (pribor za jelo)
  - dizajn: max.icons, s Flaticona (ledeni kristali)
  - dizajn: Roundicons, s Flaticona (strelica natrag)
  - dizajn: Ina Mella, s Flaticona (čaša soka)
  - dizajn: inkubators, s Flaticona (pauza)
  - dizajn: Vitaly Gorbachev, s Flaticona (cvijet trešnje)
  - dizajn: Muhammad_Usman, s Flaticona (iskrice)
- Emoji ikone: Noto Emoji, Google (licenca Apache 2.0).

**Font**
- Nunito, autor Vernon Adams i suradnici (SIL Open Font License 1.1).

## EN

**Illustrations and icons**
- Brushy character and teeth illustrations: AI-generated (Gemini 3.1 Flash Image), edited for
  the Brushy app.
- Icons from Flaticon (free licence with attribution):
  - designed by Freepik from Flaticon (apple, calendar, candy cane, tooth, clean tooth, confetti,
    ice cream, light bulb, lightning, minus, orange juice, shield, donut chart, user)
  - designed by Pixel perfect from Flaticon (check, crown, settings)
  - designed by juicy_fish from Flaticon (check box)
  - designed by iconixar from Flaticon (chocolate bar)
  - designed by ariefstudio from Flaticon (close)
  - designed by Nsit from Flaticon (bronze and silver badge)
  - designed by edt.im from Flaticon (cutlery)
  - designed by max.icons from Flaticon (ice crystals)
  - designed by Roundicons from Flaticon (left arrow)
  - designed by Ina Mella from Flaticon (glass of juice)
  - designed by inkubators from Flaticon (pause)
  - designed by Vitaly Gorbachev from Flaticon (sakura)
  - designed by Muhammad_Usman from Flaticon (sparkles)
- Emoji icons: Noto Emoji by Google (Apache License 2.0),
  https://github.com/googlefonts/noto-emoji

**Font**
- Nunito by Vernon Adams and contributors (SIL Open Font License 1.1),
  https://github.com/googlefonts/nunito

## Notes for engineering

- Flaticon's free licence requires "designed by {author} from Flaticon" next to the content or,
  if that is not possible, in a credits/acknowledgements section — show the HR block above on
  an "O aplikaciji / Zasluge" screen (e.g. from the parent panel → Sigurnost).
- Derived works are allowed (store item icons recolour Nsit badges, the Pixel perfect crown,
  max.icons crystals and Muhammad_Usman sparkles — the same credits cover them).
- The OFL requires the licence text to ship with the font if the font is redistributed; an APK
  embedding it is fine, but keep `docs/licenses/OFL-Nunito.txt` (not yet added — Foundation may
  copy it from https://github.com/google/fonts/blob/main/ofl/nunito/OFL.txt) if a licences
  screen lists full texts.
- Store icons, the shop bag, play, toothpaste and dried-fruit icons, patterns, teeth dirt and
  sparkle were drawn for this project (no third-party credit needed).
