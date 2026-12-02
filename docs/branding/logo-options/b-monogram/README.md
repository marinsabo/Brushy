# b-monogram: the tooth-shaped B

## v1, "Tooth in the B" (unsuffixed files)

A heavy rounded white "B" on BrushyBlue, extruded with a deeper blue bottom edge like the app's
3D buttons. Its lower counter is cut as a small two-root tooth, and a Yellow sparkle marks "clean".
The B reads first and the tooth follows as a second look, so the mark stays grown-up enough for
older kids and calm enough for parents.

- Colours: BrushyBlue `#2B72C9` (background), White `#FFFFFF` (letter), extrusion `#1D58A3`
  = `BrushyBlueShadow` (Color.kt token; unified across directions in review), Yellow `#FFC800` (sparkle).
- At 48 dp: the B and its 3D edge read clearly on a busy wallpaper. The tooth counter shrinks to
  about 9 px wide, so it reads as "a notched counter" rather than a clear tooth. It survives
  circle and squircle masks and keeps its contrast in greyscale.
- Weaknesses: the tooth is a detail that only rewards a second look. The upper counter (8 units)
  is the smallest opening. A white B on a blue tile is a common app-store pattern, so the tooth
  counter and the sparkle have to carry the ownability.

## v2, "Molar B" (`-v2` files)

The B itself is a molar. Two cusps form its top edge, two roots grow out of its base, and it is set as a
white sticker with a BrushyBlue outline and drop edge on Cyan, with the same sparkle. It is the
brighter and more character-like of the two, and it pulls hardest for the child.

- Colours: Cyan `#13D5F3` (background), BrushyBlue `#2B72C9` (outline, edge, counters),
  White (letter), Yellow `#FFC800` (sparkle).
- At 48 dp: the tooth silhouette (cusps and roots) reads at once. The counters are solid blue
  slots 9.5 to 11.5 units tall, so they stay open. The white shape is never separated from Cyan by
  white-on-cyan alone, because the blue outline always carries the edge.
- Weaknesses: the roots make it read "tooth" first and "B" second, so the letter can look like
  a tooth with two slots. The top dip leaves 6.5 units of ink above the upper counter. The extrusion
  reaches y 87.5, the edge of the safe zone, at the root tips. The monochrome version loses the outline, so
  its counters are the only cut-outs.

## Notes

- Lockups: `lockup-horizontal*.svg` puts the icon on a 72-unit rounded tile next to the "Brushy" wordmark.
  The wordmark is Nunito Black (from `app/src/main/res/font/nunito_black.ttf`) converted to paths,
  in TextPrimary `#404040`. In the `-dark` lockups it is white on BrushyBlue. On dark, the v1 tile merges into the
  background, which is intended.
- Monochrome: `#000` on transparent. The counters are real cut-outs (even-odd), and the sparkle is kept as a
  separate solid shape.
- VectorDrawable: these files use only paths, rects, arcs, a translate, and strokes with round joins. They use no masks,
  filters, or text. The sparkle tips are rounded with a same-colour 1.6 stroke.
- Next tweak to explore: replace the wordmark's own "B" with the v1 tile letter (tile + "rushy")
  for a tighter lockup. For v2, also try shortening the roots by about 2 units to bring the B read back up.

## Review changes (creative director)

- The sparkle sat in the top-right corner at r≈40.7 from centre, so the standard 72-unit circle mask
  clipped it (v1 also poked above y 21). It now sits in the B's right waist (v1 centre 76,49 arm 6;
  v2 centre 78.5,45 arm 5.5, pre-transform), and the art is recentred and scaled (v1 0.93, v2 0.88)
  in a wrapper group. Measured max radius: v1 31.7, v2 32.7, inside the 66 dp safe circle. v2's
  extrusion now ends at y 83.1 instead of 87.5.
- Extrusion colour unified with sparkle-tooth on `BrushyBlueShadow #1D58A3`.
- Not yet synced: the `lockup-horizontal*` files still show the old corner sparkle.
