# Shop C "Put do mora": image prompts for the new rewards

Owner decision 2026-12-03 (`docs/design/shop/FINALISTS.md`): every new reward is a standalone picture.
No new recurring character, nothing new worn on Brushy. 25 pictures: 10 postcards, 9 souvenirs, 6 album
stickers. Titles need no art. Worn items (capes, crowns, belts...) are not in this list; they stay as they are.

**Order = unlock order.** Stop days are from `Journey.kt` and FINALISTS C (94 / 105 / 116 are new).
Šibenik, Mljet and Osijek come from `catalogue-brand.md` (row 21); the game-designer catalogue says Rijeka for
day 94. Confirm the stop list before generating pictures 15-20.

## Formats and file names

- Postcard: generate 1200x800 (3:2), save PNG, convert to WebP (quality ~90) as `journey_<id>.webp` in
  `app/src/main/res/drawable-nodpi/` (same as the six existing stops). Keep the main subject in the middle 80%,
  because the app crops.
- Souvenir: 1024x1024 source, ship 512x512 WebP with a transparent background, `souvenir_<id>.webp`.
- Sticker: same as a souvenir, plus a thick white die-cut outline, `sticker_dosje_<n>.webp`.
- `souvenir_*` and `sticker_*` are new prefixes; add them to `ASSET_MANIFEST.md` when the files land.
- Gemini cannot save real transparency. For souvenirs and stickers, ask for a flat pure white background, then
  cut it out (remove.bg, `rembg`, or GIMP "Colour to alpha") and check the edge on a dark colour.

## Shared style block (paste before EVERY prompt)

> Children's book illustration for ages 7-11, matching the attached reference: soft cel shading with gentle
> gradients, clean thin dark-blue outlines (about 2 px at 1200 px, slightly lighter than the fill, never black),
> smooth rounded shapes, one soft highlight and one soft shadow per object, no hard cast shadows, no texture
> noise. Palette: cyan #13D5F3 and blue #2B72C9 for water, sky and shadows; sunny yellow #FFC800 for warm light and
> accents; fresh green #59CC01 for plants; warm cream, terracotta and pale stone for buildings; white for
> highlights. Clean, bright, friendly, slightly pastel. Daytime, warm light. No text, no letters, no numbers,
> no logos, no watermark, no signs, no frames or borders.

Brushy line, add ONLY on postcards that show Brushy (attach `mascot_celebrating.webp` or
`mascot_avatar_level_1.webp`):

> Brushy is a cheerful white cartoon tooth superhero with big blue eyes, a small smile, short arms and legs and a
> red cape with a yellow edge, exactly as in the reference: same face, proportions, cape, colours. No other
> clothes, no mask, no accessories. Brushy is about one third of the picture height and fully visible.

Object line, add on souvenirs and stickers:

> A single object, centred, filling about 75% of the square, seen from a slightly raised front angle, on a flat
> pure white background (#FFFFFF), no ground, no shadow on the floor, nothing else in the picture.

Sticker add-on: "with a thick even white die-cut sticker border (about 6% of the width) and a faint soft outer
shadow".

## Negative blocks (append as "Avoid: ...", Gemini has no negative field)

- **N-POST:** text, letters, numbers, signs, flags with writing, logos, watermark, borders, photorealism, 3D
  render, harsh shadows, dark or scary mood, detailed human faces, extra characters, a second tooth.
- **N-OBJ:** text, letters, numbers, background scenery, floor, cast shadow, hands, people, characters,
  photorealism, 3D render, glossy plastic look, black outlines, cropping at the edges.

## Consistency tips

1. One chat per batch. Generate the six existing stops first, then the rest, in the same chat; the tool then
   keeps the style.
2. Attach the same reference (Brushy) to every postcard. If the tool shows a seed, write it down and reuse it.
3. Style drift is the main risk: re-paste the style block every time, do not shorten it. If one picture is
   off, attach a finished good postcard as a second reference: "same style as this one".
4. Do not ask for text. If the tool adds letters, regenerate with "no text anywhere, blank surfaces".
5. Landmarks get wrong details (arches, spires). Compare each with a photo; simplified is fine, wrong is not.
6. Never ask Brushy to hold or wear the new objects. Postcards show Brushy as he is; souvenirs stand alone.
7. Compare a new picture next to `mascot_celebrating.webp` and `item_cape_zvjezdani.webp` at phone size.
   Lines that look heavier or colours that look darker than those two mean regenerate.

## Checklist for every picture

No text or letters anywhere; right file name and size; subject inside the middle 80% (postcards) or 75%
(objects); Brushy has the same face and cape as the reference; edge clean on a dark and a light background
(objects); calm friendly mood; no real person's face.

---

## Pictures

### 1. Dosje 1 sticker, day 7 (new)
`sticker_dosje_1.webp`, 512x512 transparent WebP. A magnifying glass over a single white sugar cube with a
tiny sparkle (the first clue about Šećerna Vila). No character.
> [style] [object] [sticker] A round brass-and-cyan magnifying glass lying diagonally over one white sugar cube
> with small sparkles. Simple and iconic.

Avoid: N-OBJ. Check: reads as "clue", no letters on the cube, border is even.

### 2. Vukovar postcard, day 28 (reused prompt)
`journey_vukovar.webp`, 1200x800. Prompt: **JOURNEY_POSTCARDS.md, entry 1** (Brushy at the Danube and the water
tower). Calm, respectful mood, no damage close-ups. Avoid: N-POST. Check: tower has round holes, nothing funny on it.

### 3. Vukovar souvenir, day 28 (new)
`souvenir_vukovar.webp`, 512x512. A small model of the water tower.
> [style] [object] A small toy model of a tall round concrete water tower on a wide top, covered in tiny round
> holes, with a tiny Croatian flag shape on top (red, white, blue stripes only, no coat of arms), standing on a
> little round blue base like the Danube.

Avoid: N-OBJ. Check: tower still recognisable at 128 px.

### 4. Zagreb postcard, day 39 (reused prompt)
`journey_zagreb.webp`. Prompt: **JOURNEY_POSTCARDS.md, entry 2**. Avoid: N-POST. Check: roof of St. Mark's is a
checkered pattern with only shapes, no detailed coats of arms.

### 5. Zagreb souvenir, day 39 (new)
`souvenir_zagreb.webp`. A licitar heart.
> [style] [object] A red gingerbread licitar heart with a white icing swirl border and a small round mirror
> in the centre, a tiny ribbon loop on top. Decoration made only of swirls and dots, no writing.

Avoid: N-OBJ. Check: no letters in the icing.

### 6. Plitvice postcard, day 50 (reused prompt)
`journey_plitvice.webp`. Prompt: **JOURNEY_POSTCARDS.md, entry 3**. Avoid: N-POST. Check: turquoise water uses
the cyan/green palette, not dark teal.

### 7. Plitvice souvenir, day 50 (new)
`souvenir_plitvice.webp`. A snow globe with a waterfall.
> [style] [object] A round glass snow globe on a small wooden base, inside a miniature turquoise lake with
> three little white waterfalls over mossy rocks and two tiny pine trees, a few sparkles floating.

Avoid: N-OBJ. Check: glass looks clear, not milky; base has no text.

### 8. Pula postcard, day 61 (reused prompt)
`journey_pula.webp`. Prompt: **JOURNEY_POSTCARDS.md, entry 4**. Avoid: N-POST. Check: Arena has 2 rows of round
arches and a top row of square windows.

### 9. Pula souvenir, day 61 (new)
`souvenir_pula.webp`. A Roman amphora.
> [style] [object] A terracotta Roman amphora with two curved handles and a pointed base standing upright in a
> small wooden stand, simple band pattern in blue, tiny green olive branch painted on it.

Avoid: N-OBJ. Check: stand does not become a floor or table.

### 10. Vila Voćka postcard, day 66, the diploma (new, ONE of at most two Vila pictures)
`journey_diploma.webp`, 1200x800. Brushy at the end of the first act with Vila Voćka (Šećerna Vila after she
swapped sugar for fruit) beside him, small, friendly, in the corner of the picture. She is not a character
the app draws again.
> [style] [Brushy line] Brushy stands in a sunny orchard, one hand raised in a happy wave, a golden ribbon-less
> medal glowing on a low branch next to him. Beside him, smaller, a gentle little fairy with a round friendly
> face, rosy cheeks, short pink hair in a bun and small translucent wings, wearing a simple green leaf dress,
> holding a basket of apples, pears and cherries, smiling shyly. Fruit trees with ripe fruit in the background,
> blue sky, confetti-like blossom petals in the air. Joyful, warm, forgiving mood.

Avoid: N-POST, candy, lollipops, a crown, a wand, scary eyes, fangs, any text on the medal.
Check: Vila looks friendly and clearly different from Brushy (not a second tooth); she is at most 1/3 of the
frame. If she cannot be kept consistent, drop her and regenerate with the orchard and the medal only.

### 11. Split postcard, day 72 (reused prompt)
`journey_split.webp`. Prompt: **JOURNEY_POSTCARDS.md, entry 5**. Avoid: N-POST. Check: bell tower is a tall
stone tower with arched windows, palms are green #59CC01 range.

### 12. Split souvenir, day 72 (new)
`souvenir_split.webp`. A stone bell tower magnet.
> [style] [object] A miniature pale-stone bell tower of several arched storeys with a small pointed top, like a
> fridge magnet, on a thin round blue "sea" base with two tiny sailboats.

Avoid: N-OBJ. Check: no clock face numbers.

### 13. Dubrovnik postcard, day 83 (reused prompt)
`journey_dubrovnik.webp`. Prompt: **JOURNEY_POSTCARDS.md, entry 6**. Avoid: N-POST. Check: wall with
crenellations, round tower, orange roofs, blue sea.

### 14. Dubrovnik souvenir, day 83 (new)
`souvenir_dubrovnik.webp`. A piece of the city wall.
> [style] [object] A miniature section of pale stone city wall with crenellations and a round tower at one end,
> a few orange-red roof tiles peeking out behind it, on a small wooden plaque with no writing.

Avoid: N-OBJ. Check: reads as a wall, not a castle toy.

### 15. Šibenik postcard, day 94 (new)
`journey_sibenik.webp`, 1200x800.
> [style] [Brushy line] Brushy stands on a pale stone Dalmatian street in Šibenik, looking up at the
> cathedral of St. James: a white stone church with a rounded barrel roof of overlapping stone slabs, a small
> dome, and a row of small carved stone faces along the apse (simplified round shapes, no detail). Narrow
> stone steps, a tiny blue sea strip and an island between the houses behind. Brushy waves with one hand.

Avoid: N-POST. Check: cathedral has a rounded roof, not a spire.

### 16. Šibenik souvenir, day 94 (new)
`souvenir_sibenik.webp`.
> [style] [object] A miniature white stone cathedral with a rounded ribbed roof and a small dome, on a round
> cream stone base, a tiny green olive sprig beside it.

Avoid: N-OBJ. Check: roof reads as one smooth barrel.

### 17. Mljet postcard, day 105 (new)
`journey_mljet.webp`, 1200x800.
> [style] [Brushy line] Brushy sits in a small wooden rowing boat on a calm emerald lake inside a green
> island, a tiny white-stone monastery on a little islet behind, covered in dark green pine forest rising
> around the lake, soft golden sunlight. Brushy holds one oar and smiles at the viewer.

Avoid: N-POST. Check: Brushy is fully visible and the boat sits on the water, not floating.

### 18. Mljet souvenir, day 105 (new)
`souvenir_mljet.webp`.
> [style] [object] A small clear glass bottle with a cork, inside a tiny green pine island with a white stone
> monastery on a turquoise water layer, a little sparkle.

Avoid: N-OBJ. Check: bottle shows no label or writing.

### 19. Osijek postcard, day 116, "home" (new)
`journey_osijek.webp`, 1200x800.
> [style] [Brushy line] Brushy stands happily on the riverside promenade of Osijek by the wide Drava, home at
> last, arms spread. Behind Brushy a tall slim neo-Gothic brick church tower with a pointed spire (the
> co-cathedral), a pedestrian bridge crossing the river in the distance, and warm golden Slavonian evening light
> over green trees. A small cheerful cloud of confetti in the sky. Welcoming, proud, warm.

Avoid: N-POST. Check: one tall spire, red-brick colour; the mood is the warmest of all postcards.

### 20. Osijek souvenir, day 116 (new)
`souvenir_osijek.webp`.
> [style] [object] A small embroidered round cushion in Slavonian style, white linen with red and blue
> geometric flower patterns and a golden thread edge, with a tiny cream-coloured brick church tower model
> standing on top.

Avoid: N-OBJ. Check: pattern is abstract, no letters; tower is small and clear.

### 21-25. Dosje stickers 2-6 (new, unlock at quiz chapters, timing set by the quiz)
`sticker_dosje_2.webp` to `sticker_dosje_6.webp`, 512x512 transparent. Each is one clue object about Šećerna
Vila, no character, always the same template:
> [style] [object] [sticker] SUBJECT. Simple and iconic.

| # | File | SUBJECT |
|---|---|---|
| 21 | `sticker_dosje_2` | A lollipop wand with a pink swirl and a small star on top, lying slanted |
| 22 | `sticker_dosje_3` | A trail of three tiny pink footprints made of sugar crystals |
| 23 | `sticker_dosje_4` | A glass jar full of wrapped sweets with a cork lid |
| 24 | `sticker_dosje_5` | A small sparkling cupcake with pink icing and a cherry |
| 25 | `sticker_dosje_6` | A ripe red apple with two green leaves and a sparkle (the clue that she changed) |

Avoid: N-OBJ. Check: all five share the same border width and outline weight; set them side by side at phone
size.

---

## Reuse summary

- **Reused prompt, not yet made as art:** postcards 2, 4, 6, 8, 11, 13 (the six stops in
  `JOURNEY_POSTCARDS.md`). No `journey_*` image is in `drawable-nodpi` yet; the BACKLOG says art for Pula, Split
  and Dubrovnik is missing and the first three need better art. Regenerate them with this shared style block, so
  all nine stops match.
- **New:** everything else (pictures 1, 3, 5, 7, 9, 10, 12, 14-25).
- **Vila Voćka:** only on picture 10. A second appearance is optional and not drawn here.

## First wave

Before launch: pictures 1-9 and 11-14 as needed for stops up to day 83 (FINALISTS says the first three stops
before launch, the rest by monthly update). Pictures 15-20 (day 94-116) can ship later.
