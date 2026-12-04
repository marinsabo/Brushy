# Brushy: logo brief

> **Superseded (2026-12-04) by `docs/branding/BRAND_FOUNDATION.md`.** Kept as history only; do not build from this file.

Owner picks the final logo. This brief sets the frame for 4 competing directions; the
`logo-designer` agents each take one. Nothing here replaces `app/src/main/res` until the owner chooses.

## Where we are

- Current launcher icon (`mipmap-*/ic_launcher_foreground.png`) is a cropped raster of the
  mascot art: gradients, thin outlines, a red cape cut off at the edges, white tooth on a
  near-white field. At 48 dp it reads as "white blob with eyes"; red is an *error* colour in our
  palette; the monochrome layer is a silhouette of a detailed illustration. This is the bar to beat.
- The app world (`/images`): cyan bars, white rounded cards, Nunito Black/ExtraBold, pill
  buttons with a 3-4 dp darker bottom edge, no sharp corners, flat FlatIcon-style icons.
- The mascot "Brushy" (`assets-source/avatar/`) is a white molar with big blue eyes and a cape,
  and it evolves over 8 levels. The logo may borrow from him but must not depend on the detailed art.

## Audience

1. **The child (7-11)** taps it every morning and evening. It has to look friendly, bright and
   a bit heroic: something they are proud to have on *their* phone, not a baby app. Kids at
   the older end of the range reject anything that looks like it is meant for toddlers.
2. **The parent** finds it in the store, installs it and hands over the phone. It has to look
   calm, clean, healthy and trustworthy, with dentist-friendly credibility. No candy, no
   noise, no casino-coin energy. It should feel like it will not sell anything or spy on their child.

## Personality

**Cheerful · Clean · Encouraging · Confident · Simple**

It is *not*: babyish (no pacifiers, no pastel nursery), clinical (no dental-office
blue-grey, no molar cross-sections), loud or gimmicky (no glossy 3D, lens flares or lots of
sparkles), scary (no germs, cavities or drills in the mark), or "game-store" (no coins or
gems as the hero).

## Hard constraints

- **48 dp test.** It must be recognisable at 48 dp on a busy wallpaper: one dominant shape,
  at most 3 colours plus white, and no detail thinner than ~2 dp at 48 dp (≈ 4.5 units on the
  108 canvas). Faces need eyes that survive the shrink.
- **Adaptive icon.** Canvas is 108 × 108 dp. Everything meaningful stays inside the
  **66 dp safe zone, centred (x/y 21-87)**, and should sit comfortably within a ~60 dp optical
  circle so circle masks do not clip it. The background is a separate full-bleed layer
  (solid or simple gradient, no art that matters at the edges).
- **Monochrome (themed icon).** A single-colour silhouette version that still reads.
  Interior details are done as cut-outs (negative space), not as a second tone.
- **Horizontal lockup.** Symbol + "Brushy" wordmark in Nunito Black (900) or ExtraBold (800),
  OFL (the TTFs are bundled in `app/src/main/res/font/`). The wordmark is `TextPrimary #404040`
  or BrushyBlue on light, and white on dark. Letterforms may be customised (for example the
  dot or swash on the "y") but must stay Nunito-based.
- **Palette** (DESIGN_SPEC §1.1): Cyan `#13D5F3`, BrushyBlue `#2B72C9`, White, with Yellow
  `#FFC800` for small accents (sparkle/reward). Green `#59CC01` is allowed only as a minor
  accent and Red `#F96161` is not allowed (both are semantic in the UI). Contrast is carried by
  **lightness**, not by hue: the icon must still read in greyscale and under deuteranopia/protanopia.
  Never put white on Cyan where the shape must be read from that contrast alone (it is low,
  about 1.7:1). Use BrushyBlue edges or the blue background for key contrast.
- **Shape language.** Rounded everything, no sharp corners, chunky strokes. An optional
  darker bottom edge echoes the app's 3D buttons.
- **Original.** Do not imitate any existing mark: toothpaste/brush brands (Colgate,
  Oral-B, Aquafresh stripes, Signal, Sensodyne), kids' brushing apps (Disney Magic Timer,
  Brush DJ, Chomper Chums, etc.), or known cartoon teeth. Generic tooth and brush symbols are fine;
  distinctive brand devices are not.

## Deliverables per direction

Folder `docs/branding/logo-options/<slug>/`:

| File | Content |
|---|---|
| `icon-foreground.svg` | `viewBox="0 0 108 108"`, transparent, art inside the safe zone |
| `icon-background.svg` | `viewBox="0 0 108 108"`, full bleed |
| `icon-full.svg` | foreground + background composed, `viewBox="0 0 108 108"` (store/preview use) |
| `icon-monochrome.svg` | `viewBox="0 0 108 108"`, single colour `#000` on transparent, safe zone respected |
| `lockup-horizontal.svg` | symbol + "Brushy" wordmark, tight viewBox, light-background version |
| `lockup-horizontal-dark.svg` | same on dark/blue (optional if the light one works on both) |
| `README.md` | 2-sentence rationale and any notes (colours used, known weaknesses) |

SVG rules: valid XML, `viewBox` set, no `<image>`, no external `href`/`@import`/web fonts,
and no filters or blur, because adaptive icons are converted to VectorDrawable. Text should be
**converted to paths**. If that is impossible, use `font-family="Nunito"` with
`font-weight="900"` and note it in README. Keep files hand-readable (no editor bloat).

## Creative directions

### 1. `hero-face`: Brushy, icon-sized
**Concept.** A flat, bold, close-up of the mascot's *head*: the rounded molar crown filling
the safe zone, two big blue eyes and a confident grin, with a fixed hint of the hero cape as
a BrushyBlue collar or two shoulder points behind the crown (replacing the red cape). A white tooth with a
BrushyBlue outline sits on a Cyan background. This is the same character the child meets on every screen,
redrawn as a sticker: 3 colours, no gradients, eyes large enough to survive 48 dp.
**Mood.** Friendly, heroic, "that's my buddy". Strongest pull for the child.
**Fails if** it looks like a generic dental-clinic tooth emoji, the face gets fussy (brows,
highlights, teeth in the smile), it drifts into toddler-cute, or it is a sanded-down copy of the
raster instead of a redesign that works at small sizes.

### 2. `sparkle-tooth`: abstract tooth mark
**Concept.** A geometric, faceless tooth built from a few soft shapes (a rounded crown with two
chunky roots), in white on BrushyBlue, with a single Yellow four-point sparkle cut into or
overlapping the upper corner: "clean and shining". Think of a confident app-store glyph, not
an illustration. The sparkle can double as the "reward" note (Zubići), and the tooth silhouette
can carry the app's 3D button edge as a darker blue bottom lip.
**Mood.** Calm, clean, premium, and the most parent-trustworthy. It ages well as the child grows.
**Fails if** it is indistinguishable from the thousands of dental-clinic logos and stock tooth
icons, the sparkle is tiny or multiplied into glitter, or it feels cold enough that a
9-year-old skips past it.

### 3. `brush-timer`: brush and the 2-minute ring
**Concept.** The core ritual as a symbol: a chunky rounded ring split into **4 quadrant
segments** (the four mouth zones of the timer), three filled in BrushyBlue and the last one
being "completed" by a toothbrush whose head sweeps into the gap, with a small Yellow sparkle
at the finish point. It reads as both "toothbrush" and "progress / habit". The brush is drawn
as a simple diagonal pill with a bristle block, not a realistic product.
**Mood.** Active, purposeful, game-like progress without being noisy. It says "routine"
to parents and "fill the ring" to kids.
**Fails if** the ring and brush compete and neither reads at 48 dp, it looks like a loading
spinner or clock app, the brush resembles a specific brand's handle, or segment gaps are
too thin to survive the shrink.

### 4. `b-monogram`: the tooth-shaped B
**Concept.** A custom heavy rounded **"B"** derived from Nunito Black, whose shape quietly
becomes a tooth. One option is that the two bowls read as the twin cusps of a molar crown when
the letter is set upright; another is that the lower counter is cut as a tooth silhouette.
White letter on a BrushyBlue or Cyan tile with the 3D darker edge, plus at most one Yellow
sparkle dot. It is the same letter that starts the wordmark, so the lockup is very tight.
**Mood.** Bold, ownable, grown-up enough for 11-year-olds, and very app-store native.
**Fails if** the tooth double-read only works when explained (then it is just a B), it
collides with existing "B" app marks (Behance, Bitcoin, Bing, Bumble, Booking), or the
counters close up at 48 dp.

## What "done" looks like

Each direction passes the 48 dp squint test, survives circle and squircle masks, has a
monochrome variant that reads, and sits next to the app's screens without looking borrowed
from another product. Then the strategist builds `logo-options/index.html` for the owner to compare them.
