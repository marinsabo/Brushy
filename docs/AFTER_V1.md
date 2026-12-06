# After v1: what we decided to add

The owner's list of everything planned for after the first Play release, so nothing gets lost. One line per
idea, with what has been decided. Details live in the linked docs. Tick an item off when it ships, and add
new ideas here as they come up.

Last updated: 2026-12-06. Each idea opens with one line saying what it is, then what must happen first.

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

- [ ] **Detektiv plaka**
  - The child chews a pink disclosing tablet (about €2), marks on a tooth map where plaque stayed, and next week's timer gives those zones more time.
  - Before: a pilot with 5–10 families, then change the equal-quadrant rule in PRODUCT_SPEC §3.
- [ ] **Prijenos part B**
  - A backup file the parent saves and restores with a PIN ("Spremi kopiju" / "Vrati kopiju"), so progress survives a lost or reset phone.
  - Part A (Android's own phone-to-phone transfer) is the v1 decision in Tasks.
- [ ] **Moji zubi**
  - A map of the child's own teeth for ages 7–11: they mark wobbly and lost milk teeth, and when a new molar comes in, the timer reminds them to reach it.
  - Before: check the eruption ages against a dental source.
- [ ] **Školski paket**
  - A phone-free kit for schools and nurses: a classroom mode for the grade 1 brushing lesson, a chart to take home, and a slip handed out at the check-up.
  - Tied to the school pitch. Classroom mode needs exceptions to "portrait only" and "one profile".
- [ ] **Napad kiseline**
  - A Laboratorij lesson on how often sugar is eaten, not just how much: every snack starts a new acid attack on the teeth.
  - Before: a review that it is safe for children prone to eating disorders.
- [ ] **Večer i jutro**
  - Brushy asks a riddle on the bedtime screen, and the child gets the answer after brushing the next morning.
  - Before: 120+ riddles, checked by the lektor.
- [ ] **Home-screen widget**
  - A calm "morning done / evening next" status on the phone's home screen, without the streak.
- [ ] **Weekend, holiday and seasonal tasks**
  - Extra weekly missions for weekends, holidays and seasons, added as content to the existing task pool, with no new event system.
- [ ] **Multiple child profiles**
  - Siblings on one phone, each with their own Brushy, streak and zubići.
- [ ] **Izazovi za velike + interdental starter**
  - Harder challenges for the oldest kids inside Pro mode, plus a first step towards cleaning between the teeth.
  - No flossing claims without a verified source.
- [ ] **Kome pripada mobitel; bedtime checklist**
  - One setup question: whose phone is this (the parent's, a shared tablet or the child's). The answer changes who the reminder speaks to.
  - The checklist: the parent sets 3–4 bedtime steps (pyjamas, teeth, book, light) with brushing as the anchor.
- [ ] **Terms of use**
  - Bring the terms of use back into onboarding once a lawyer has reviewed them.
- [ ] **F-Droid and public source code**
  - Publish the code openly and list the app on F-Droid, so parents can verify it has no tracking.
  - Not decided yet.

## Kids' UX ideas from the v1 audit (2026-12-06)

- [x] **Voice for screens a 7-year-old can't read**
  - Brushy reads the ready check, BRAVO, goodnight and the tutorial aloud.
  - Built in v1; it plays once those lines are among the 31 recordings.
- [ ] **Show how to brush**
  - A looping arrow that draws small circles over the active zone, so the child sees the motion, not only where to brush.
- [ ] **Brushy brushes along**
  - Brushy stands beside the teeth during the timer, holding a brush and bobbing, as if brushing with the child.
- [ ] **Read-aloud questions in the young quiz levels**
  - Recorded audio for each question, so 7-year-olds who read slowly can play.
  - Recorded, not the phone's text-to-speech, which may lack a Croatian voice or need the internet.
- [ ] **Brushy-styled cards instead of system dialogs**
  - Replace Android's grey pop-ups (quiz hint, streak info, savings info) with cards in Brushy's look.
- [ ] **Bigger bottom-bar labels**
  - The tab names under the icons are 11 sp, too small for early readers.
- [ ] **Tablet layout**
  - On tablets, centre the content at a maximum width instead of stretching it edge to edge.
- [ ] **Softer quit question**
  - Reword "Sigurno želiš stati?" if pilot kids read it as scolding.
- [ ] **Calmer streak repair**
  - An alternative to paying zubići to fix a broken streak, if pilot data shows kids feel loss too strongly.
- [ ] **Painted pea of paste**
  - A painted picture for the "paste the size of a pea" card on the ready screen; today it is drawn in code.

## Mascot

- [ ] **Face animation**
  - Brushy blinks and changes expression in every form.
  - Needs the face parts cut out for each form; only Level 3 exists. Don't restart full-body animation from cut-up paintings (that failed); the prototype is on the `animation-level3-prototype` branch.

## Technical, before or with the first update

- [ ] **Database migration for the first data change**
  - The first update that changes the database needs a Room migration (1 → 2) and a test for it, or the app crashes on update and kids lose progress.
  - Keep `app/schemas/.../1.json` committed.
- [ ] **Baseline profile**
  - Pre-compile the startup code (Macrobenchmark) so the app opens faster, if cold start feels slow on cheap phones.
- [ ] **Smaller big pictures**
  - Re-encode the heaviest images (`teeth_clean`, `mascot_parent`, `mascot_golden`, mascot levels 4–8; 300–840 KB each) to save memory on 2 GB phones.
- [ ] **Unit tests on Android 36**
  - The tests run on the Android 35 sandbox because 36 needs Java 21; switch once the toolchain has it (`app/src/test/resources/robolectric.properties`).

## Parked business work

- [ ] **Brand redo and the 6 pitch decks**
  - A new brand look and pitch decks for schools, dentists, sponsors and others (see "After the first MVP is published" in `docs/BACKLOG.md`).
  - Next step: the owner picks one of the 3 finalists in `docs/branding/redo/FINALISTS.md`.
