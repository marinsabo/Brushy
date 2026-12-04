# Logo v2: hard filter

Status: 2026-12-04, first pass by Claude from a render of every concept at 96/48/24 px on white, sky and
BrushyBlue, plus the themed monochrome icon at 48/24 (`tools/sheet.sh`). Second pass the same day from fresh
`tools/sheet.sh` renders and the mono layers at 160 px: two scores lowered (face c2, face c1), the rest agreed.
These scores are ours, not the teams' self-scores.

Tests (0–2 each, from BRIEF.md): **1** 48 + 24 dp, **2** one-colour silhouette, **3** clearly Brushy,
**4** a 10-year-old wants it, **5** three backgrounds, **6** drawable from memory, **7** cheap print.
Tests 1–3 are gates (0 = cut). Tests 1, 3 and 4 count double, so the maximum is 20.

Automated check, all 15 pass: palette only (BrushyBlue, white, #1D58A3, one accent), no strokes under
4 units, no gradients, masks or filters.

| Concept | 1 | 2 | 3 | 4 | 5 | 6 | 7 | Score | Verdict | Note |
|---|---|---|---|---|---|---|---|---|---|---|
| wink c1 "Wink" | 2 | 2 | 2 | 2 | 2 | 2 | 2 | **20** | keep | Full tooth, one wink, raised brow, smirk; cheeky and clear at 24 px. |
| letter c1 "Molar-B" | 2 | 2 | 2 | 1 | 2 | 2 | 2 | **18** | keep | Reads as a tooth face (the B is invisible); lockup "u" with eyes is the strongest wordmark touch. |
| wink c3 "Close-up" | 2 | 2 | 1 | 2 | 2 | 2 | 2 | **18** | keep | Boldest at 24 px, but a blob more than Brushy's tooth; the sparkle is a cliché, drop it. |
| wildcard c2 "Die-cut sticker" | 2 | 2 | 2 | 1 | 2 | 2 | 1 | **17** | keep | Sticker attitude; the yellow rim nearly dominates and the shadow step adds a print colour. |
| face c2 "Full tooth head" | 1 | 2 | 2 | 1 | 2 | 2 | 2 | **16** | keep | The slanted brows read as angry, and at 24 px the blue gap between the roots reads as a goatee; near-duplicate of letter c1. |
| face c1 "Close-up" | 2 | 1 | 1 | 1 | 2 | 2 | 2 | **15** | keep | Head cropped off the bottom; reads as a face, less as Brushy's tooth. The mono silhouette is a ghost or tombstone. |
| wink c2 "Tilt" | 1 | 1 | 2 | 2 | 2 | 1 | 1 | **15** | weak | Brush becomes a yellow tick at 24 px; the mono layer is in two parts. |
| quadrant c3 "Crown tooth" | 1 | 1 | 2 | 1 | 2 | 2 | 1 | **14** | weak | The four-dot crown turns to specks at 24 px and floats in mono; a bit babyish. |
| wildcard c1 "Foam peek" | 2 | 1 | 1 | 1 | 2 | 2 | 1 | **14** | weak | Reads as a cloud or sheep; the mono version is noisy with bubble cut-outs. |
| quadrant c1 "Four-up face" | 1 | 1 | 1 | 1 | 2 | 2 | 2 | **13** | **cut** | The cross over a face reads as a rifle crosshair: wrong for a kids' app and for parents. |
| quadrant c2 "Halo" | 1 | 1 | 1 | 1 | 2 | 2 | 1 | **12** | weak | Repeats the old ring failure; busy at 24 px. |
| face c3 "Cape collar" | 1 | 1 | 1 | 1 | 2 | 1 | 1 | **11** | weak | The collar reads as a bowl or necklace. |
| letter c3 "y-head" | 1 | 1 | 1 | 1 | 2 | 1 | 1 | **11** | weak | Reads as a "g"; the scrub tail vanishes at 24 px. |
| letter c2 "B-Cyclops" | 2 | 2 | 0 | 1 | 2 | 2 | 2 | — | **cut** (gate 3) | One eye: not Brushy. Worth keeping its idea of a character B followed by "rushy" for the wordmark. |
| wildcard c3 "Brow swipe" | 2 | 2 | 0 | 1 | 2 | 2 | 1 | — | **cut** (gate 3) | A generic smiley, not Brushy. |

## Notes for the finalist pick (step 6)
- face c2 and letter c1 are near-duplicates: take one to the finals, not both. Lean: letter c1, for
  its lockup.
- Spread the 3 finalists across teams and shapes, e.g. wink c1 (cheeky tooth), letter c1 or face c2
  (calm tooth + wordmark), and wildcard c2 or wink c3 (the bolder outlier).
- Every lockup is still live Nunito `<text>`: fine for the artifacts, outline it only for the winner.

## Finalists (step 6, 2026-12-04)
wink c1 "Namig", letter c1 "Kutnjak-B" and wildcard c2 "Naljepnica": three teams, three shapes. face c2 lost
to letter c1 (near-duplicate, weaker after the second pass); wink c3 stays out so no team has two finalists.
