# Brushy logo v2: brief

Status: 2026-12-04. Binding sources: `docs/branding/BRAND_FOUNDATION.md` §10 (logo brief), §9 (colour,
type, shapes), §7.2 (mascot). The mascot art is in `app/src/main/res/drawable-nodpi/` (`mascot_level_*`,
`mascot_avatar_*`).

## Goal
Find a logo and app icon for Brushy, the free, offline Android app that turns brushing into a 2-minute
game for Croatian children aged 7–11. The **child** should love it and pick it out on a home screen. The
**adults** should trust it. A two-person team must be able to use it cheaply for years: stickers,
school letters, avatars, T-shirts and one-colour print. The owner picks the winner from 3 finalists.

## Audiences, in priority order
1. **The child (7–11).** Finds the icon among 30 others, recognises "my Brushy", and is not embarrassed
   by it at 10. Too babyish loses them (§7.1: "for big kids, not toddlers").
2. **The parent.** Sees a calm, trustworthy, clearly local product, not a toy or a toothpaste ad.
3. **The school/teacher.** Puts it on a letter or poster next to the school crest without it looking
   silly.
4. **The dentist.** Can hang it in a waiting room; it must not look like a rival clinic or brand.

## Hard rules (§10; breaking any one means cut)
- Built from Brushy's simplest recognisable feature (face or tooth shape), not the full illustration.
- Flat colour only: no gradients, no thin lines (strokes ≥ 4 units on the 108 canvas), **no red**.
  Note: the mascot's cape is red in the app art; the logo may not use it.
- BrushyBlue `#2B72C9` + white as the base; at most one accent, either Cyan `#13D5F3` or Yellow `#FFC800`.
- Readable at 48 dp and as an Android monochrome themed icon (one colour, foreground only).
- Wordmark built on Nunito Black with **one** ownable custom touch.
- Works on white, on the sky gradient (`#FFFFFF → #B3F1FC`) and on BrushyBlue.
- Not babyish: a 10-year-old is happy to have it on their phone.
- Adaptive icon: 108×108 canvas, all key content inside the 66×66 safe zone (21–87).
- Hand-written SVG, simple enough to convert to an Android VectorDrawable (no masks, filters or blur).

## Why the earlier attempts failed (`docs/branding/logo-options/`)
- **Brush & ring (v1, v2, pro):** no character. It reads as a utility or progress app, not the Brushy the
  child meets. The cyan ring on blue is low contrast, v2 was muddled at 48 dp, and the sparkle vanishes.
- **Hero face (v1, v2):** a generic smiling tooth, the most crowded dental cliché. It doesn't look like
  the app's Brushy (wrong eyes, no brows). The cape reads as a ghost sheet or a flick at 48 dp, and the
  mouth is a 1.5-unit thin line.
- **Sparkle tooth (v1, v2, pro):** a tooth and a sparkle is what every dentist and toothpaste uses.
  Nothing in it is Brushy. The pro version used gradients and a 3D edge, and in v2 the sparkle ring
  reads as a cavity.
- **B monogram (v1, v2):** it says "B", not Brushy or brushing. The notch in the B is unreadable at
  48 dp, and v2 is crowded. A letter mark only means something after years of advertising.
- **Across all of them:** one agent, no research and no test from the child's side. Every option was a
  white shape on a blue circle, so they all looked alike. Lockups used plain Nunito with a speck of a
  sparkle, which is not ownable. The 3D shadow steps made one-colour printing harder.

## How finalists are judged
Each concept is scored 0–2 on the tests below; tests 1–3 are gates (a 0 means cut).
1. Recognisable at 48 dp **and** 24 dp.
2. Reads as a one-colour silhouette (monochrome themed icon, one-colour sticker).
3. Clearly Brushy, not a generic tooth (it ties to the in-app character or ritual).
4. A 10-year-old would want it on their phone (cool, not babyish).
5. Works on white, on the sky gradient and on BrushyBlue.
6. A parent or teacher could draw it from memory (a few shapes).
7. Cheap to print: one colour, no fine detail, survives a vinyl sticker and embroidery.

The child's side weighs most: tests 1, 3 and 4 count double. The final word comes from a 5-minute test
with real children, run by the owner.

## Deliverables
- Now: research (`RESEARCH.md`), 4–5 independent concept teams with 3 SVG concepts each
  (`<team>/`), the filter table (`FILTER.md`), an all-candidates artifact and a finalists pitch artifact.
- After the owner picks: an adaptive icon (foreground, background, monochrome), the "Brushy" wordmark, an
  icon + wordmark lockup, a tagline lockup ("Dvije minute. Nula svađe."), a 512 px Play Store icon, SVG
  masters with PNG exports, and a one-page usage sheet. The launcher icon is replaced only after the owner
  confirms.
