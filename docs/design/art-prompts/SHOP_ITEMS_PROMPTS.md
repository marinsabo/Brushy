# Shop items: image prompts (shop step 4)

The 🎨 items of PRODUCT_SPEC §10: six hats, five brushes and the four karate/title belts earned by brushed
days. Everything else in the shop is drawn in code or already exists. Until a picture lands, the app shows
the missing-art badge for that item; nothing else breaks.

## What each item needs

| Kind | Card picture | Worn picture | How the app wears it |
|---|---|---|---|
| Hat (Krune i kape) | `item_<id>.webp`, 256×256, transparent | `layer_<id>.webp`, about 480×330, transparent | Scaled to the head width; the **bottom edge sits on top of the head** (`crown_pivot_y` 0.97) |
| Belt | `item_<id>.webp`, 256×256, transparent | `layer_<id>.webp`, 1024×308, transparent | Centred on the waist, clipped to the body, hands and brush redrawn on top |
| Brush | `item_<id>.webp`, 256×256, transparent | `layer_<id>.webp`, 1024×256, transparent (see note) | **Needs engine work first** (see below) |

All files go in `app/src/main/res/drawable-nodpi/`. Add each one to `docs/design/ASSET_MANIFEST.md`. After
adding art, run `MascotEquipmentTest` and `MascotGalleryScreenshotTest` and look at every form (L1–L8, golden):
the hat must sit on the head on all nine forms, the belt must stay inside the body.

**Brushes:** today a brush is a recolour of the painted brush's own shape, so a sabre, bone or rocket cannot
change the outline. These five need a sprite mode in the renderer first: remove the painted brush through its
mask (already done for recolours), then draw the sprite along the brush axis, then redraw the gripping hands
(`mask_front_*`). The axis per form has to be added to `anchors.json`. Generate the pictures anyway; the
sprite is drawn **horizontal, handle on the left, bristles on the right**, so one picture fits every form.

## How to use with Gemini

1. One chat per kind (hats, belts, brushes), so the style stays the same within a kind.
2. Attach `item_crown_klasicna.webp` and `item_cape_zvjezdani.webp` as style references to every prompt.
3. Paste the style block, the object block, then the item prompt. Add "Avoid: …" from the negative block.
4. Gemini cannot save transparency: ask for a flat pure white background, then cut it out (`rembg`,
   remove.bg or GIMP "Colour to alpha") and check the edge on a dark background.
5. Crop tight to the object, then scale: worn picture to the size in the table, card picture to fit 236 px
   inside a 256 px transparent square.
6. Save WebP (lossless for the card, quality ~90 for the worn picture).

## Style block (paste before every prompt)

> Children's game item illustration for ages 7-11, matching the attached references: soft cel shading with
> gentle gradients, clean thin dark-blue outlines (never black), smooth rounded shapes, one soft highlight and
> one soft shadow, no texture noise. Bright, friendly, slightly pastel colours. Brand colours where they fit:
> cyan #13D5F3, blue #2B72C9, yellow #FFC800, green #59CC01, red #F96161, white.

## Object block

> A single object, centred, filling about 80% of the picture, on a flat pure white background (#FFFFFF), no
> floor, no cast shadow, nothing else in the picture.

## Negative block

Avoid: text, letters, numbers, logos, watermark, hands, people, characters, faces on the object, background
scenery, floor shadow, photorealism, 3D render, glossy plastic look, black outlines, cropping at the edges.

---

## Hats (worn on top of Brushy's head)

Shared hat line, add to every hat prompt:

> Seen from the front, slightly from above, as if sitting on top of a round head. The bottom edge is a
> gentle curve that would rest on the head; nothing hangs below it. Wider than tall. Landscape picture 3:2.

1. **Gusarski šešir** (`crown_gusarski_sesir`, 500): a black pirate tricorn hat with a yellow trim and a
   small white tooth emblem over two crossed toothbrushes on the front (no skull, no bones).
2. **Ljuska jajeta** (`crown_ljuska_jajeta`, 500): the top half of a cracked cream dinosaur egg worn like a
   helmet, with a zig-zag broken edge at the bottom and a few soft green speckles.
3. **Antene** (`crown_antene`, 500): a light-blue headband with two springy silver antennae ending in glowing
   yellow balls, like a friendly space alien.
4. **Nindža traka** (`crown_nindza_traka`, 500): a red ninja headband, front view, with a small knot and two
   short tails fluttering to the right side, both tails above the bottom edge.
5. **Pehar** (`crown_pehar`, 1 000): a small shiny gold trophy cup with two handles, worn upright like a hat,
   a blue ribbon around its foot.
6. **Vrtlog paste** (`crown_vrtlog_paste`, 500): a big soft-serve-like swirl of toothpaste in white, cyan and
   blue stripes, three turns high, with a tiny sparkle on top.

Check: the bottom edge is the widest part or close to it; no part hangs below; reads as the item at 52 dp.

## Belts (earned at 7 / 14 / 30 / 100 brushed days)

Shared belt line, add to every belt prompt:

> A belt seen straight from the front, lying flat and horizontal as if worn around a round waist, slightly
> curved downwards in the middle. Very wide picture, about 10:3. The ends disappear at the left and right
> edges, as if going around the back.

1. **Žuti pojas** (`belt_zuti`, 7 days): a yellow cotton karate belt with a neat square knot in the middle and
   two short tails hanging down from the knot, no longer than the belt is tall times two.
2. **Zeleni pojas** (`belt_zeleni`, 14 days): the same karate belt in green, same knot and tails.
3. **Plavi pojas** (`belt_plavi`, 30 days): the same karate belt in blue, same knot and tails.
4. **Šampionski pojas** (`belt_sampionski`, 100 days): a champion's title belt: a wide brown leather strap
   with a big round gold plate in the middle, a white tooth shape on the plate, and two smaller gold side
   plates with blue gems. No letters on any plate.

Generate the yellow belt first, then ask for "exactly the same belt and knot, only green / blue", so the three
match. Card picture: the same belt, cropped closer around the knot.

## Brushes (sprite mode needed, see above)

Shared brush line, add to every brush prompt:

> A toothbrush lying perfectly horizontal, handle on the left and the bristle head on the right, bristles
> pointing up. Very wide picture, about 4:1. The handle end is rounded so a small hand could hold it at
> one third from the left.

1. **Sablja** (`brush_sablja`, 500): the handle is a curved pirate sabre with a gold hand guard; the bristle
   head is white and cyan at the tip of the blade (blunt and rounded, clearly a toy, not sharp).
2. **Kost** (`brush_kost`, 500): the handle is a cartoon dinosaur bone, cream with round knobby ends, the
   bristle head is green and white.
3. **Raketa** (`brush_raketa`, 1 000): the handle is a white and red rocket with small fins at the left end
   and a little yellow flame, the bristle head is at the nose of the rocket.
4. **Bambus** (`brush_bambus`, 500): the handle is a green bamboo cane with three nodes and one small leaf,
   the bristle head is soft white.
5. **Kist** (`brush_kist`, 500): the handle is a wooden paintbrush handle with a silver ferrule, the
   bristles are a rainbow of paint colours like a painter's brush.

Check: horizontal, handle left; the shape reads at 52 dp; nothing sharp or scary.
