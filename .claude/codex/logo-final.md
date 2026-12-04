# Codex job: turn the winning Brushy logo into a real, finished logo

The owner picked **wink c1 "Namig"** (`docs/branding/logo-v2/wink/c1-*.svg`) after a test with children,
where it was icon A. Your job is to turn this concept into a professional, finished logo system. It must
look like a real brand mark, not a mockup. This is PROCESS.md step 7, plus a quality pass on the drawing
itself.

## Read first
- `docs/branding/logo-v2/PROCESS.md` (step 7 and the Rules), `BRIEF.md` (the hard rules: breaking any one
  is a fail), `FILTER.md`, `wink/RATIONALE.md`, and the "Implications" section of `RESEARCH.md`.
- `docs/branding/BRAND_FOUNDATION.md` §7.2 (mascot), §9 (colour, type, shapes) and §10 (logo brief).
- The in-app mascot: `app/src/main/res/drawable-nodpi/mascot_avatar_*` and `mascot_level_*`. The logo
  must read as this same character.

## Keep (what won)
The full tooth with roots, one big open eye, one winking arc, one raised brow, one flat brow and a
lopsided smirk. BrushyBlue `#2B72C9`, white, dark `#1D58A3`; Yellow `#FFC800` is the only accent allowed.
No red, no gradients, no strokes under 4 units on the 108 canvas, no masks or filters, and everything
must convert to an Android VectorDrawable.

## Improve (what "real logo" means here)
1. **Redraw the tooth outline as clean, deliberate geometry.** Use symmetric crown bumps, consistent curve
   tension, roots of equal weight and an optical centre, and as few nodes as possible. Draw it as a set
   of designed shapes, not hand-placed bezier points.
2. **Draw the face features to one system.** Give the eye, the wink, the brows and the smirk one stroke
   weight and one terminal style (round). The face must still read at 24 px (about 6–8 units at minimum
   for the important gaps). Keep the cheeky expression, and keep it from looking angry.
3. **Do optical checks.** The mark must sit on the adaptive-icon keyline (48–66 dp of the 108 canvas, all
   key content inside 21–87) and look centred in circle, squircle and rounded-square masks.
4. **Wordmark.** Build "Brushy" from Nunito Black (`~/.local/share/fonts/nunito_black.ttf`), convert it to
   outlines, and tune the spacing by eye. Add exactly ONE custom touch. Right now the yellow wink arc above
   the "u" looks like a circumflex ("û"), which reads badly in Croatian, so redesign it: for example, a wink
   arc made from the "u" itself, or a smirk-shaped tail on the "y". Pick the best of several options.
5. **Lockups.** One with the icon and wordmark side by side, one stacked, and one with the tagline
   "Dvije minute. Nula svađe." (copy this tagline exactly, including the đ). Each needs a full-colour,
   one-colour and reversed (on BrushyBlue) version.

## Use parallel agents
Use as many sub-agents as help the result, for example:
- 3 agents each redraw the icon independently; compare them at 512, 48 and 24 px and in one colour, and
  merge the best parts into one;
- 2–3 agents explore the wordmark's custom touch;
- 1 agent builds the Android adaptive icon set and the PNG exports;
- 1 critic agent judges each round against BRIEF.md's 7 tests from a 10-year-old's point of view and sends
  back fixes.
Iterate until the critic passes it. Before you judge anything, render it with `docs/branding/logo-v2/tools/sheet.sh`
(icon sheet) and `tools/render.sh` (PNG at a given size), and look at the PNGs; don't judge from the SVG code.

## Deliver in `docs/branding/logo-final/`
- `master/`: hand-written SVG masters: icon (full), foreground, background, monochrome, the outlined
  wordmark and every lockup listed above.
- `android/`: adaptive icon VectorDrawables (`ic_launcher_foreground.xml`, `ic_launcher_background.xml`,
  `ic_launcher_monochrome.xml`) and `mipmap-anydpi-v26/ic_launcher.xml` + `ic_launcher_round.xml`, ready to
  copy into `app/src/main/res/`. **Don't replace the app's current launcher icon**; the owner confirms that
  first.
- `png/`: the 512×512 Play Store icon (full square, no rounding or shadow, no text), plus the icon at
  48/72/96/144/192 px and each lockup at 2× size. Export them with `tools/render.sh` (headless Chrome).
  Ask before installing anything.
- `USAGE.md` and `usage-sheet.svg` (one page): clear space, minimum sizes (icon in dp and mm; wordmark
  in px and mm), the allowed colour versions, and 6 or more don'ts (stretching, recolouring, adding red,
  effects, putting the wordmark inside the avatar, rotating).
- `REPORT.md`: what changed from the concept and why, the critic's final scores, and the before/after
  render sheets saved as PNGs.

## Rules
- Use only the palette above. Art is drawn by hand in SVG (no AI image generation for the logo itself).
- Don't change app code or the current launcher icon. Don't commit or push; the owner and Claude review first.
- If the task is ambiguous, write the question in REPORT.md and continue with your best choice.
- Final report (short): what you built, the file list, and anything the owner has to decide.
