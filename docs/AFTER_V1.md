# After v1: what we decided to add

The owner's list of everything planned for after the first Play release, so nothing gets lost. One line per
idea, with what has been decided. Details live in the linked docs. Tick an item off when it ships, and add
new ideas here as they come up.

Last updated: 2026-12-06.

## Big features (owner's own plans)

- [ ] **Music in the timer (Vukovarski Golubići)** (owner, 2026-12-06)
  - What: instrumentals from the choir as an optional soundtrack to the brushing timer.
  - Decided:
    - The music plays together with the zone cues, and it dips while a chime or voice line plays.
    - Parent setting: Glas / Glazba / Oboje.
    - The child picks the song on the ready screen.
    - Start with 2–3 songs plus one calm evening song.
    - Credits for the choir, the composers and ZAMP.
    - **All songs are free, never shop rewards.**
  - Before building: a written licence from **ZAMP** for the compositions (the songs are registered
    there; expect a fee) and from **the choir or producer** for the recordings. It must allow use inside
    a free offline app and cutting the tracks to 2:00 and 3:00.
  - From the owner: the WAV files, and which songs go with the evening timer.
  - Size: about 2 sessions of code. Watch the app size: each song is about 4–5 MB in both lengths.

- [ ] **Quiz chapters become comic stories** (owner, 2026-12-06)
  - What: each of the 4 quiz chapters becomes a story in which the child helps Brushy by answering. It
    is not animated: static pictures appear panel by panel, like a comic.
  - Who:
    - The owner's partner (co-author of the research) writes the stories, designs the characters and
      generates the art with AI.
    - Claude builds the story engine and connects it to the quiz.
  - Decided:
    - Every panel is assembled in the app from layers: a background, a character pose cut out on a
      transparent background, and a speech bubble. That keeps the characters looking the same everywhere.
    - Each character gets about 6–8 poses.
    - Bubbles hold at most 3–6 words, or are read aloud, because 7-year-olds can't read much.
    - Wrong answers never block or spoil the story.
    - Pilot one chapter first ("Napad Šećerne Vile") with real kids, then do the other 3.
  - Before building: a one-page art brief (panel size, pose list, cut-out rules, style), a scene template,
    and which quiz facts each chapter must teach.
  - Size: about 2–3 sessions of code. The writing and art take the longest.

## From the feature triage (`docs/TRIAGE_2026-12-04.md`)

- [ ] **Detektiv plaka:** first pilot it with 5–10 families, then change the equal-quadrant rule in
  PRODUCT_SPEC §3.
- [ ] **Prijenos part B:** a PIN-encrypted "Spremi kopiju" / "Vrati kopiju" file.
- [ ] **Moji zubi.**
- [ ] **Školski paket** (all three parts): tied to the school pitch. Classroom mode needs exceptions to
  "portrait only" and "one profile".
- [ ] **Napad kiseline** (how often sugar is eaten, in Laboratorij): needs an eating-disorder-safe review first.
- [ ] **Večer i jutro:** a riddle in the evening, answered the next morning. Needs 120+ riddles checked by the lektor.
- [ ] **Home-screen widget:** a calm morning/evening status, without the streak.
- [ ] **Weekend, holiday and seasonal tasks:** as content in the weekly task pool, with no event system.
- [ ] **Multiple child profiles.**
- [ ] **Izazovi za velike + interdental starter:** inside Pro mode. Make no flossing claims without a
  verified source.
- [ ] **Kome pripada mobitel; bedtime checklist.**
- [ ] **Terms of use:** the lawyer review, then add them back to the app.
- [ ] **F-Droid and public source code:** not decided yet.

## Kids' UX ideas from the v1 audit (2026-12-06)

- [ ] **Voice for screens a 7-year-old can't read:** the ready check, the spit card, BRAVO and the
  tutorial. That's about 8 lines for the owner to record, on top of the timer voice lines.
- [ ] **Show *how* to brush,** not just where: a looping circle-motion arrow over the active zone.
- [ ] **Brushy brushes along** beside the teeth during the timer: a static pose that bobs.
- [ ] **Recorded audio for the questions in the young quiz levels.** Not device text-to-speech, which may
  lack a Croatian voice or need the network.
- [ ] Replace the system dialogs (quiz hint, streak and savings info) with Brushy-styled cards.
- [ ] Bigger bottom-bar labels: 11 sp is small for early readers.
- [ ] Tablets: centre the content at a maximum width instead of stretching it.
- [ ] A softer word than "Sigurno želiš stati?" in the quit dialog, if pilot kids read it as scolding.
- [ ] A calmer alternative to the paid streak repair, once pilot data on loss aversion exists.
- [ ] A painted version of the pea-sized paste picture on the ready screen. Today it is drawn in code.

## Mascot

- [ ] **Face animation** (blinking and expressions per form). It needs face parts cut out for every form;
  only Level 3 exists. Don't restart full-body animation from cut-up paintings: that failed. The
  prototype is archived on the `animation-level3-prototype` branch.

## Technical, before or with the first update

- [ ] **The first database change needs a real Room migration (1 → 2) plus a migration test.** Without
  one, the app crashes on update. Keep `app/schemas/.../1.json` committed.
- [ ] **A baseline profile** (Macrobenchmark) if cold start feels slow.
- [ ] **Re-encode the biggest pictures** (`teeth_clean`, `mascot_parent`, `mascot_golden`, mascot levels
  4–8; 300–840 KB each) to save memory on 2 GB phones.
- [ ] **Run unit tests on the Android 36 sandbox.** That needs Java 21 for Robolectric; today they run on
  SDK 35 (`app/src/test/resources/robolectric.properties`).

## Parked business work

- [ ] **Brand redo and the 6 pitch decks** (see "After the first MVP is published" in `docs/BACKLOG.md`).
  Next step: the owner picks one of the 3 finalists in `docs/branding/redo/FINALISTS.md`.
