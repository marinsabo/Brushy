# Journey postcards: image prompts

Six postcards for Put od 66 dana. Each one shows Brushy at the landmark its postcard text mentions
(`domain/journey/Journey.kt`).

**Output:** PNG, landscape 3:2 (e.g. 1200×800).
**File names:** `journey_<id>.png` in `app/src/main/res/drawable-nodpi/`.
The app crops the picture to fill its frame, so keep the important parts in the middle 80%.

## How to use with Gemini

- Attach a Brushy reference picture to **every** prompt, so Brushy looks the same on all six:
  `app/src/main/res/drawable-nodpi/mascot_avatar_level_1.webp` or the Welcome screen's Brushy.
- Paste the shared style block plus one stop's prompt.
- Generate all six in the same chat, so the style stays the same.
- If Gemini adds text or letters, ask it again with "no text, no letters, no signs".

## Shared style block (paste before each prompt)

> Children's book illustration in the same style as the attached character: soft cel shading, clean
> dark-blue outlines, bright friendly colours, gentle gradients, no harsh shadows. The character is Brushy,
> a cheerful white cartoon tooth superhero with big blue eyes, a small smile, short arms and legs and a red
> cape with a yellow edge. Keep Brushy exactly as in the reference: same face, proportions, cape and colours.
> No other clothes. Brushy is about one third of the picture height, in the lower middle, fully visible.
> The landmark is clearly recognisable but simplified, like a postcard for children aged 7–11. Daytime, clear
> sky, warm light. Landscape 3:2. No text, no letters, no logos, no signs, no flags with writing, no
> borders, no people's faces in detail. Keep the edges simple, because the image will be cropped slightly.

## 1. Vukovar (`journey_vukovar.png`, day 28)
Postcard text: "Brushy je vidio Dunav i vodotoranj."

> Brushy stands on a grassy riverbank of the wide blue Danube, waving happily at the viewer. Behind Brushy,
> slightly to the right, rises the Vukovar water tower: a tall round concrete tower with a wide top, its
> surface marked by many small round holes, with a small Croatian flag on top. The river curves gently
> across the picture, with a small boat in the distance and green fields and trees on the far bank. Calm,
> hopeful mood, soft morning light.

The water tower is a war memorial. Keep the mood calm and respectful: no damage close-ups and nothing
funny on the tower.

## 2. Zagreb (`journey_zagreb.png`, day 39)
Postcard text: "Brushy je brojao crvene krovove."

> Brushy stands on a low old stone wall in Zagreb's Upper Town, pointing at the rooftops and counting on
> its fingers, looking delighted. Below and behind Brushy is a sea of red-orange terracotta roofs. In the
> middle distance is St. Mark's Church with its colourful tiled roof in a red, white and blue checkered
> pattern with two coat-of-arms shapes (shapes only, no detail), and the two tall pointed spires of Zagreb
> Cathedral rise on the horizon. A small blue funicular car is on a slope at one side. Sunny, cheerful.

## 3. Plitvička jezera (`journey_plitvice.png`, day 50)
Postcard text: "Brushy je slušao slapove."

> Brushy stands on a light wooden boardwalk just above turquoise water, holding one hand cupped to its ear
> and smiling, listening. Behind Brushy, several white waterfalls pour over mossy green rock terraces into
> clear turquoise and emerald lakes, framed by lush green beech and pine forest. A few small fish are
> visible in the clear water near the boardwalk. Fresh, misty, magical mood with soft sunbeams.

## 4. Pula (`journey_pula.png`, day 61)
Postcard text: "Brushy je obišao Arenu."

> Brushy walks happily on a sunny stone square in front of the Pula Arena, a large Roman amphitheatre with
> three tiers of pale limestone arches (two tiers of large round arches and a top row of square windows),
> seen from outside at a slight angle. A few cypress trees and a glimpse of blue sea and harbour on one
> side. Brushy looks up at the arches in amazement, with one hand pointing. Warm Mediterranean light,
> blue sky.

## 5. Split (`journey_split.png`, day 72)
Postcard text: "Brushy je šetao rivom."

> Brushy strolls along the Split Riva, a wide sunny seaside promenade paved with white stone, lined with a
> row of tall palm trees and white modern canopies. To one side the sparkling blue Adriatic with a few
> sailboats. Behind the palms are old stone buildings of Diocletian's Palace, and the tall stone bell tower
> of the Cathedral of Saint Domnius rises above them. Brushy swings its arms cheerfully mid-step, cape
> fluttering in the sea breeze.

## 6. Dubrovnik (`journey_dubrovnik.png`, day 83)
Postcard text: "Brushy je hodao po zidinama."

> Brushy walks along the top of Dubrovnik's massive pale stone city walls, with crenellations along the
> edge, arms spread wide with joy. Below and behind Brushy are the old town's orange-red roofs, the round
> Minčeta tower, and the deep blue Adriatic sea with the green island of Lokrum offshore. A sense of
> arriving at the grand final stop: bright, triumphant, golden afternoon light.

## Optional: matching the app's sky

The postcard frame's background is the app's light sky blue (`BrushyColors.Sky`). If a picture looks too
dark next to the others, ask Gemini to "make it lighter and pastel, matching a light sky blue background".
