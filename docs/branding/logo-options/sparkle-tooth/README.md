# sparkle-tooth

A faceless, chunky white tooth (two-cusp crown, two rounded roots) on BrushyBlue, sitting on a
darker blue bottom edge like the app's 3D buttons, with one Yellow four-point sparkle for
"clean and shining" that doubles as the Zubići reward note. It is a calm app-store glyph rather
than an illustration, so it reads as clean to parents and grown-up enough for 11-year-olds.

## Variants

- **v1 (`*.svg`), "shine on the corner":** the sparkle overlaps the upper-right cusp and the tooth
  is cut away around it (3.6-unit gap), so the sparkle seems to burst off the enamel. Solid
  BrushyBlue background.
- **v2 (`*-v2.svg`), "sparkle inside":** a wider molar crown with the sparkle set into it, ringed by
  a 3.2-unit blue cut-out. It is more compact and centred, and it fits the 60 dp circle best. The
  background is a soft vertical BrushyBlue gradient.

## Colours

| Role | Hex |
|---|---|
| Background | BrushyBlue `#2B72C9` (v2: gradient `#3A86DC` to `#2B72C9`) |
| Tooth | White `#FFFFFF` |
| Bottom edge under the tooth | `#1D58A3` = `BrushyBlueShadow` (Color.kt token; unified across directions in review) |
| Sparkle | Yellow `#FFC800`, with a 2-unit YellowShadow `#E0A800` edge |
| Wordmark | TextPrimary `#404040` (light) / White (dark) |

The icon uses no Cyan, Green or Red. Contrast comes from lightness (white on mid-blue), and the
yellow sparkle is always separated from the white by blue, so it still reads in greyscale.

## Notes

- **Geometry:** the art spans about x 31-80 and y 28-85 (v1), or x 31-77 and y 33-82 (v2), inside
  the 21-87 safe zone. The tip of the v1 sparkle reaches about 31.6 from the centre, which is
  inside the 66 dp safe circle but slightly outside the ideal 60 dp circle. The icon has 4 paths
  in the foreground and 1 in the background, with no masks or filters. The cut-outs were made
  with real path booleans (skia-pathops), so the files convert straight to VectorDrawable. v2
  uses one `linearGradient`.
- **Monochrome:** this is the tooth with the sparkle cut-out plus the sparkle itself, in a single
  `#000` colour.
- **Wordmark:** Nunito Black (900), converted to paths from `app/src/main/res/font/nunito_black.ttf`
  (OFL), with no live text. The light lockup uses the icon tile with the symbol scaled 1.3×. The
  dark lockup is the bare symbol on a BrushyBlue rounded panel.
- **48 dp:** the tooth silhouette and the yellow sparkle both survive (checked with a Chrome
  render at 48 px, with a circle mask and in greyscale). In v2 the sparkle reads as a yellow
  diamond set into the tooth.

## Known weaknesses

- A tooth with a sparkle is the most common dental-clinic trope. The chunky roots, the blue 3D
  edge and the cut-in sparkle help, but this is still the least ownable of the four directions.
- In v1 the cut-out at the corner can read as a "chipped/bitten tooth" at large sizes, when the
  sparkle is not noticed first.
- In v2 the blue ring around the sparkle can look like a hole or cavity at mid sizes, and in
  monochrome the sparkle reads more as an outline than a solid shape.
- Without a face, it is less "my buddy" for the child than hero-face.

## Next tweak to explore

Tilt the tooth about 8° (heroic lean) and give the sparkle a slightly longer vertical arm, so the
mark feels more in motion and less like stock art. Then test the gap between the cusp and the
sparkle at 36 dp.
