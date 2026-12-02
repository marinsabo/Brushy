# brush-timer-pro

A chunky white toothbrush breaks into the last open zone of the 4-zone brushing ring, and a yellow
sparkle marks the point where the ring will close. Three zones are already done, and the brush is
finishing the fourth: "routine" for the parent, "fill the ring" for the child.

## Files

| File | Notes |
|---|---|
| `icon-foreground.svg` | 108 canvas, transparent, 20 paths, max radius 31.5 from centre (incl. lip) |
| `icon-background.svg` | full-bleed BrushyBlue linear gradient plus a soft radial glow |
| `icon-full.svg` | both composed (store/preview) |
| `icon-monochrome.svg` | `#000` silhouette; bristles are one block separated from the head by a cut-out gap |
| `lockup-horizontal.svg` / `-dark.svg` | tile + wordmark |
| `lockup-stacked.svg` / `-dark.svg` | tile above wordmark |
| `preview.png` | final render sheet (512/192/48 px under circle, squircle and square masks, greyscale, monochrome, busy wallpaper, lockups) |
| `construct.py` | the generator; `python3 construct.py <out-dir>` rebuilds every SVG |

## Construction (all computed in `construct.py`, nothing eyeballed)

- Centre (54,54). Ring centre-line r 25, band 8, round caps. Zones centred on 48/138/228 deg; the gap
  between caps is exactly 5 units (the 48 dp minimum). The open zone is centred on 318 deg.
- Brush in its own frame on a -45 deg axis: tapered handle (grip r 4.4 to r 3.5, circle-hull
  tangents), neck r 2.5 (5 units wide), head 18.5 x 10 rotated -11 deg about the neck (the angled
  head), and three tufts 4.6 wide with 1.3 gaps (they merge into one bristle block at 48 px, which is
  intended). Grip end to ring inner edge: 5.0. Sparkle to zone cap: 5.2.
- One depth rule everywhere: every shape has a lip that is a copy shifted 2.6 units straight down
  (light from the top); white shapes carry a top-to-bottom white to `#DCEBFB` gradient, and cyan
  zones carry a gloss band shifted 1.6 towards the light.
- One sparkle construction (`star()`: four quadratic flanks, control at 0.2 R) for the icon and
  the wordmark.
- Only paths, rects and linear/radial gradients. There are no filters, masks, images, strokes or transforms in the
  icon files, so they convert to VectorDrawable as they are.

## Colours

Background `#3A86DC` to `#2B72C9` to `#1D58A3`, glow `#5AA6F0` (55% to 0%). Ring and tufts Cyan
`#13D5F3`, lip `#0AA8CC`, gloss `#8CF0FD`. Brush White `#FFFFFF` to `#DCEBFB`, lip `#1D58A3`.
Sparkle Yellow `#FFC800`, lip `#E0A800`, glint `#FFE88A`. Wordmark BrushyBlue `#2B72C9` with a
`#1D58A3` lip on light, and White with a `#143F78` lip on the `#1D58A3` dark plate. No green, no red.

## Wordmark and lockups

- Nunito Black outlines (the same glyphs as round 1, taken from the bundled `nunito_black.ttf`),
  re-spaced by optical gaps between glyph bounds, in font units. Stock gaps were B-r 92, r-u 54,
  u-s 82, s-h 73 and h-y 66. Now they are 60, 34, 58, 52 and 34, so Br and hy are pulled in hardest.
- Glyph modification: the y's right arm finishes in the icon's sparkle, the same star at 0.21 cap
  height. Depth: the same downward lip as the icon (0.055 x cap height).
- Proportions, with Kc = cap height. Horizontal: the tile is 1.75 Kc tall and centred on the cap
  height, with a 0.5 Kc gap to the B. Stacked: the tile is 3 Kc and sits 0.75 Kc above the cap line.
  Clear space is 0.5 Kc on all sides. The tile shows the central 72 units of the 108 canvas (the
  launcher's visible area), with corner radius 25%.

## What changed from round 1

- The mark fills the safe circle: max radius 31.5, up from about 26.
- The brush is about 20% longer and is unmistakably a toothbrush: a slim handle, a pinched neck, an
  angled head and separate tufts. In round 1 it read as a microphone or key.
- The flat clip-art is replaced by a gradient background, lips under every shape, gloss and a white shade gradient.
- There is one sparkle, sitting on the ring path at the finish point and clear of the zones by 5 units.
- The wordmark has tighter optical spacing, a sparkle on the y, a lip, and defined lockup proportions.
- Process: 9 render-and-critique rounds. The notes are in the scratchpad (`critique-*.md`). One idea
  was tried and dropped: a dark recessed track for the open zone, which read as a smudge behind the tufts.

## Known weaknesses (honest)

- The "brush completes the ring" idea is implied rather than literal. The open zone is just empty
  space, because a drawn track or fill collided with the tufts. Some people will read it as "a brush
  inside a ring".
- A diagonal bar inside a circle carries a faint "no entry" echo. The gaps, the head and the sparkle
  break it up, but it isn't zero.
- The cyan zones with gloss are the most "toy-like" part. At 512 px they read a little like jelly
  beans. Dropping the gloss would look calmer but flatter.
- At 48 px the monochrome mark is busy (a brush, a separate bristle block and a sparkle inside a
  broken ring), and the bristle block can read as a second utensil (fork/knife).
- The kerning is bounding-box based, done by hand. It isn't a GPOS kern table, so check it once at display size.
- `construct.py` takes the glyph outlines from round 1's `brush-timer/lockup-horizontal.svg`
  (fontTools wasn't available), so that file must exist to rebuild the wordmark.
