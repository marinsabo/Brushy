# Concept team brief (shared by every team)

You are one independent concept team. Do not open other teams' folders under `docs/branding/logo-v2/`
or the old attempts in `docs/branding/logo-options/` (their failures are summarised in BRIEF.md).

Read: `docs/branding/logo-v2/BRIEF.md` (hard rules, judging), `docs/branding/logo-v2/RESEARCH.md`
(insights I1–I30 and the implications section), and look at the mascot:
`app/src/main/res/drawable-nodpi/mascot_avatar_level_1.webp` and `mascot_level_5.webp` (white tooth
character, big blue oval eyes with dark-blue brows, a small smile, a cape, a blue toothbrush).
Note: the research warns against a plain tooth or sparkle as the *main* idea, while §10 says build from
Brushy's face or tooth shape. Resolve it like this: a tooth silhouette is fine only when Brushy's
character (eyes, brows, expression, pose) makes it unmistakably *this* Brushy, not a dental cliché.

Deliver 3 genuinely different concepts within your angle, in `docs/branding/logo-v2/<team>/`:
- `c<N>-icon.svg`: full-colour adaptive icon, viewBox 0 0 108 108, `<g id="background">` (full-bleed
  108×108) and `<g id="foreground">`; key content inside the 66×66 safe zone (21–87).
- `c<N>-mono.svg`: the foreground only, as one flat colour (#000), same viewBox, for the themed icon.
  Interior details must be cut-outs (fill-rule evenodd), not a second colour.
- `c<N>-lockup.svg`: the symbol + "Brushy" wordmark, horizontal. Use
  `<text font-family="Nunito" font-weight="900">` for letters (outlined later) plus your one ownable
  custom touch drawn as paths.
- `RATIONALE.md`: per concept a name, ONE paragraph rationale tied to insight IDs (e.g. "I1, I6"),
  a one-line rationale (≤ 20 words, for a review page), and an honest self-score 0–2 on the 7 tests in
  BRIEF.md.

Rules: palette only BrushyBlue #2B72C9, white, a darker blue #1D58A3 allowed for brows/pupils, plus at
most ONE accent (Cyan #13D5F3 or Yellow #FFC800). No red, no gradients, no strokes thinner than 4 units,
no masks/filters, ≤ 20 shapes per icon. Hand-write the SVG with clean coordinates.

Self-check (do it, max 2 rounds of fixes per concept to save usage): run
`docs/branding/logo-v2/tools/sheet.sh <icon.svg> <mono.svg> <out.png>` (writes a PNG
showing the icon at 192/48/24 px on white, sky and blue, cropped like a launcher, plus the themed mono
icon) and open the PNG with Read. Put the PNGs in the scratchpad, not the repo. If it is a blob at 24 px,
simplify.

Don't touch any other file, don't commit. Final reply: max 6 lines — files made and one line per concept.
