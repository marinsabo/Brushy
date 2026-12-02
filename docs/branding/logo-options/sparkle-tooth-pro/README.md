# sparkle-tooth-pro

A chunky white molar (two clean cusps, two rounded roots) on a deep BrushyBlue gradient, with a
Yellow four-point sparkle that sits *in front of* the right cusp on its own yellow lip and casts a
shadow onto the enamel: "clean and shining", and the Zubići reward note. The tooth keeps its whole
silhouette, so it no longer reads as chipped. Every shape carries the app's pressed-in button
edge.

## What changed from round 1

- **No more chipped tooth.** The sparkle is no longer carved out of the crown. It overlaps it as a
  separate object with its own `#E0A800` lip and a `#A9C3E6` cast shadow on the enamel.
- **The mark fills the icon.** It fills the safe circle, at a radius of exactly 32.00 from (54,54).
  This was measured on the flattened outlines, not estimated (round 1 filled about 45% of the canvas).
- **There is now a finish.** The background is a gradient with a radial glow. The enamel has a
  gradient, a shaded edge on the side turned away from the light, and a white gloss arc on the
  lit cusp. The sparkle has a lighter upper-left facet. One light direction (upper left) is used
  throughout.
- **The molar is redrawn.** The crown is wider than in round 1, the roots are shorter and splay
  slightly, and the arch between the roots is round. The flat-topped slot from round 1 read as
  trousers.
- **There is one tiny white secondary sparkle.** It survives at 192 px and fades gracefully at 48 px.
- **The wordmark is custom.** It also has defined lockup proportions (see below).

## Construction

The geometry comes from a Python script (skia-pathops booleans and fontTools), not hand-placed numbers:

- **Grid:** G = 1.5 units. The lip depth is 2G (3.0) under the tooth and the sparkle. The
  concave fillets are 2G (3.0). The gloss stroke is 2G. The monochrome gap is 2G.
- **Molar:** two cusp circles (r 12.5, centres ±10.5), a tapered body trapezoid, and two root
  capsules (each the hull of an r 8 circle and an r 6 circle). The arch is subtracted as a
  capsule (r 5), and the whole shape is then morphologically *closed* with r 3. Because of that,
  every concave corner has the same radius.
- **Star:** one function for every sparkle (icon, mini, wordmark). It has four tips joined by
  concave quadratic sides (control at 0.17R), and is then morphologically *opened*. The tip radius
  is proportional to R, so the small sparkles keep the same silhouette as the big one.
- **Fit:** the script iterates scale and offset until the minimum enclosing circle of the whole
  mark, lips included, is centred at (54,54) with r = 32. The art bounds are x 29.8–82.6 and
  y 26.4–82.1, inside the 21–87 safe zone.
- **Icon foreground:** 9 paths. The background is 2 rects. It uses only linear and radial
  gradients, with no masks, filters, clip paths or images, so it is VectorDrawable-safe.

## Wordmark and lockups

- "Brushy" is outlined from the bundled `nunito_black.ttf`, with no live text. Tracking is
  −18/1000. The optical pair kerning is B-r −8, r-u −14, u-s −4, s-h −2 and h-y −10.
- **Signature:** the same star sits in front of the top of the y's right arm. It is the same
  place, the same overlap and the same lip as the sparkle on the tooth's right cusp, so the word
  echoes the symbol.
- **Depth:** the letters are BrushyBlue `#2B72C9` on a `#1D58A3` lip (0.075 C) on light
  backgrounds, and White on a `#1D58A3` lip on the BrushyBlue panel (dark version).
- **Proportions** (C = cap height): horizontal symbol = 2.5C, with the cap band centred on the
  symbol. The gap from the tile to the B is 0.45C (0.7C from the bare mark in the dark version).
  The stacked symbol is 3C, with 0.5C from the tile to the cap top. The clear space is 0.5C on
  every side, and it is already included in the viewBoxes.
- The light lockups use the full icon tile (rx 24/108, with its own lip). The dark lockup uses the
  bare mark, cropped to its bounds.

## Colours

| Role | Hex |
|---|---|
| Background gradient | `#3A86DC` → `#2B72C9` (BrushyBlue) → `#1D58A3`, glow `#6FB0F2` at 55% → 0 |
| Tooth / lip | enamel `#F4F9FF` → `#DCE8F7`, gloss `#FFFFFF`, shaded edge `#C6D9F1`, lip `#1D58A3` |
| Sparkle | Yellow `#FFC800`, facet `#FFDC4A`, lip YellowShadow `#E0A800`, cast shadow `#A9C3E6` |
| Mini sparkle | `#FFFFFF` |
| Wordmark | `#2B72C9` / `#1D58A3` on light; `#FFFFFF` / `#1D58A3` on BrushyBlue |

No Cyan, Green or Red.

## Known weaknesses

- **Greyscale:** the part of the sparkle that lies over the enamel has low lightness contrast
  (yellow against near-white). The part over the blue and the cast shadow carry it at 48 px, but
  in greyscale the sparkle reads mostly as a notch of light grey.
- **Generic trope:** a tooth with a sparkle is still the most common dental trope. The roots, the
  lip and the overlapping sparkle with depth make it more crafted, but not much more ownable.
- **Gloss tension:** the brand brief says "no glossy 3D", and this round's brief asks for gloss.
  The gloss here is one small arc and one facet, but it is more finished than the flat app
  icons on the screens.
- **Monochrome:** the monochrome version needs a 3-unit gap around the sparkle, because it has
  only one tone. At 48 px that gap is about 1.3 px, and the sparkle can merge with the cusp
  there.
- **Mini sparkle:** the white mini sparkle disappears below about 64 px. This is intended, but it
  also means it adds nothing to the launcher icon.
