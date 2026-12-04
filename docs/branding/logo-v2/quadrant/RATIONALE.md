# Quadrant team: the 4-part timer fused with Brushy's face

## C1 "Four-up face"
A white circle split into four wedges by a BrushyBlue cross; the face (big eyes, brows, smile) sits across all four, and one wedge is Yellow, the quadrant that is "filling now". It borrows the app's 2 minutes in 4 zones (§9.3) and keeps Brushy's eyes and brows so it is a character first, a timer second (I1, I6, I13, I18). The cross is a hard divider, so the face is read through it.
One line: Brushy's face cut into the timer's four zones, one lit yellow.
Self-score (0-2): 1 recognisable 24 dp (counted double), 2 mono, 1 clearly Brushy (counted double), 1 10-year-old (counted double), 2 on all three backgrounds, 2 drawable from memory, 2 one-colour print. Risk: cross reads as a crosshair or window at 24 dp.

## C2 "Halo"
Brushy's head in a white circle, ringed by four round-ended arcs like a timer bezel; the top-right arc is Yellow, the part that fills first. The head stays whole and legible (eyes, brows, small smile), the quadrants become a crown/halo that says "2 minutes, 4 parts" without cutting the face (I1, I2, I6, I20, I21). White on BrushyBlue gives the contrast the old cyan ring lacked.
One line: Brushy's face inside a four-part timer ring, one segment lit.
Self-score: 1, 2, 1, 1, 2, 2, 1 (the arcs need 4-unit gaps and are the first thing to vanish at 24 dp, where it still reads as a face in a ring). Best of the three at 48 dp; closest to "progress app" risk from the earlier brush-and-ring failure, mitigated by the bold face.

## C3 "Crown tooth"
A white tooth silhouette with Brushy's eyes, brows and smile, topped by a four-dot crown, three white and the last Yellow, the timer quarters as a progress row. The tooth is justified only by the face on it (I11), and the crown makes it Brushy's own timer rather than a clinic tooth (I13, I15); it is the most "collectable friend" of the set.
One line: Brushy the tooth wearing the four-quarter timer as a crown.
Self-score: 1, 1 (the four dots float as separate pieces in the mono layer), 2, 1, 2, 2, 1. Risk: a tooth plus dots still sits close to the dental cliché, and the dots shrink to specks at 24 dp.

## Notes
- Palette: BrushyBlue #2B72C9 background, white, #1D58A3 for eyes, brows and mouth, Yellow #FFC800 as the single accent. No red, no gradients, brows 4.4-5 units thick.
- Lockups use `<text font-family="Nunito" font-weight="900">`, which still needs outlining. The custom touch is a yellow quarter-pie (the filling quadrant) at the top-right of the "y".
- The lockup tile is a rounded rect with no clipPath; `c3-lockup` etc. were checked as valid XML, not rendered, because no SVG renderer was available for lockups (only the icon sheets were rendered).
- My pick: C2 for legibility, C1 for being the most ownable idea.
