# hero-face

Brushy redrawn as a flat sticker: the same molar with big blue eyes and a grin that the child
meets on every screen, with the red cape swapped for a palette-safe cape so he still reads as
a hero. Three colours, no gradients, and features sized to survive the 48 dp squint.

## Variants

| | v1 "Standing hero" (no suffix) | v2 "Flying hero" (`-v2`) |
|---|---|---|
| Pose | Frontal, symmetric, calm | Tilted -10°, lopsided grin, cape streaming right |
| Background | Cyan `#13D5F3` | BrushyBlue `#2B72C9` |
| Tooth | White `#FFFFFF`, 4.5-unit BrushyBlue outline | White, no outline (contrast comes from the blue field) |
| Cape | BrushyBlue high collar (two points at the shoulders) flaring to a hem | Cyan cape trailing behind the roots |
| Eyes and mouth | BrushyBlue | BrushyBlue |
| Lockup on light | Bare symbol + BrushyBlue wordmark | Symbol on a blue rounded tile + BrushyBlue wordmark |

Yellow, Green and Red are not used. In both variants the lightness steps carry the contrast
(white / cyan / blue), so the icon still reads in greyscale and with red-green colour blindness.
White never sits on Cyan without a BrushyBlue edge.

## Files

`icon-foreground*.svg`, `icon-background*.svg`, `icon-full*.svg` (`id="background"` and
`id="foreground"` groups), `icon-monochrome*.svg` (single `#000` path, the eyes and mouth are
cut-outs, and the cape is separated from the tooth by a 2.5-unit gap), `lockup-horizontal*.svg`,
`lockup-horizontal-dark*.svg`.

- The wordmark is Nunito Black (from `app/src/main/res/font/nunito_black.ttf`), already
  converted to paths. No font dependency.
- 5-6 shapes per icon. No masks, filters or gradients. Only `path`, `rect`, `ellipse` and group
  transforms, all of which convert to VectorDrawable.
- Geometry: the essential art (the tooth and face) sits inside a 30-unit radius. The v1 collar
  tips reach about 34.5 units and the v2 cape tip about 35.7, so they stay inside the 66 safe
  square and the 72 dp circle mask but lie outside the ~60 dp optical circle. They are
  decoration and can be cropped without losing the read.
- At 48 dp: each eye is about 4.4 px wide and 6 px tall, the mouth about 4 px tall, and the
  outline about 2 px. The face still reads as "tooth with a face" at that size.

## Known weaknesses

- v1: the cape mostly reads as a blue backing shape behind the tooth. The collar points
  are what make it a cape, and they are small at 48 dp. It is the closer cousin of the generic
  "smiling tooth" stock icons.
- v2: the tilt and trailing cape make it more distinctive and more "heroic", but the cape is
  a small flick at 48 dp. In monochrome it becomes a separate wedge.
- Neither variant has the app's darker-bottom-edge 3D cue. It would need a darker blue that
  is not in the palette.

## Next tweak to explore

For v2, give the cape a single Yellow star clasp at the shoulder. It is one small reward-colour
accent that connects to Zubići. It must stay inside the 30-unit circle, which means shrinking
the tooth by about 5%.

## Review changes (creative director)

The Android safe zone is a 66 dp *circle* (r 33), so the collar/cape tips at r 34.6 / 35.6 were
outside it. v1 is now scaled 0.86 (was 0.9); v2 is recentred and scaled by 0.97 in its outer
transform. Measured max radius: v1 33.0, v2 32.8. The monochrome files carry the same transform.
