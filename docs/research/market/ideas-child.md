# Brushy feature ideas: the child's perspective

Persona: a child-development and game designer thinking as a 7–11-year-old. The question: what makes
brushing fun and meaningful for me every evening, when I'm tired, for months?

Inputs read: `MARKET_BRIEF.md` (insights cited as **I1–I20**), `PRODUCT_SPEC.md`, `BACKLOG.md`,
`docs/design/UX_STRUCTURE_AUDIT.md`. I avoid the audit's structural fixes: Danas card (S1), bedtime
ending and sleep screen (S2), Home tab (S3), parent report (S4), "Moj Brushy" level, 66-day path and
savings goal (S5), no streak gate (S6), "Spremni?" step (S7), brushing tasks every week (S8), Pro
8-zone mode (S10), Pitanje dana (S11), picture-category Lab (S12), first-run handoff and gift (S13).
Some ideas below build on top of these.

What the child sees today: the timer is silent and visual only (DESIGN_SPEC §3.6). A child brushing at
the mirror isn't looking at the phone, and nothing in the app changes between day 3 and day 50 except
coin totals and new store items.

---

## Divergent list (15)

1. **Laku noć, zvijezde (night-sky collection).** Every evening brushing puts a star in Brushy's sky.
   Stars join into constellations. Missed nights leave a gap but never remove a star. (I1, I5, I6, I9)
2. **Brushy talks while I brush (audio-first timer).** Croatian voice lines and a chime at every
   quadrant change, so I can brush looking at the mirror, not the screen. (I10, I19, Brush DJ <40% [29])
3. **Zagonetka navečer, odgovor ujutro (riddle tonight, answer in the morning).** Evening brushing ends
   with a riddle; the answer unlocks only after morning brushing. (I1, I4, I18)
4. **Moji zubi: lost-tooth map** *(bold)*. I mark wobbly and lost baby teeth on a tooth map, Brushy
   celebrates, and new permanent teeth get a "look after me" badge. (I3, I14, I19)
5. **Brushyjevo putovanje (a journey across Croatia)** *(bold)*. A second act: every ~2 weeks of
   brushing Brushy travels to a new place, with a postcard, a story scene and a themed store item.
   (I4, competitor table: nobody speaks Croatian)
6. **Mali Brushy: graduate by teaching** *(bold)*. Around day 66 I "graduate" and get a baby Brushy to
   coach: I tell it which side is next. The app gets lighter and I become the expert. (I4, I5)
7. **Pospani način (sleepy mode).** After about 21:00 the timer goes dim and quiet, Brushy yawns,
   effects are calmer. Same 2 minutes, less stimulation. (I1, I6)
8. **Test jezikom (tongue check).** After the timer: "Prođi jezikom po zubima. Glatko? Super! Hrapavo
   negdje? Još 10 sekundi tamo." A sensor-free self-check. (I10, I2)
9. **Obiteljsko pranje (brush with me).** A parent or sibling taps "I'm brushing too". A second Brushy
   appears on the timer and both get a shared "ekipa" sticker. Supervision becomes play. (I2, I18)
10. **Pick tonight's song.** Four bundled, original 2-minute songs whose verses line up with the
    quadrants; I choose one before brushing. (I10, Brush DJ "can't wait to brush" [37])
11. **Sjaj-o-metar (smile shine).** Brushy's smile on the dashboard gets visibly shinier through the
    day's brushings and resets gently overnight. Smile, not germs. (I3)
12. **Posjet zubaru story pack.** Before a check-up, Brushy goes to the dentist too: a short picture
    story, then a "Hrabri" badge after the visit. (I14)
13. **Brushy na ogledalu (paper bridge).** A printable Brushy to stick on the bathroom mirror, with a
    tick box for morning and evening, for nights the phone isn't around. (I11, I1)
14. **Izazovi za velike (challenges for 10–11).** Optional weekly stunts: "brush with your other hand",
    "3-minute marathon", "spit, don't rinse" week. Status for the older child. (I19, I4)
15. **Mrljići bestiary** *(bold; reframed)*. Silly, non-scary "smudge" characters hide in each quadrant
    and pop with a sparkle as the quadrant finishes; collect all 40. Framed as "making the smile shine",
    never as decay or pain. (I3, I4)

---

## Best 6

### 1. Laku noć, zvijezde (night-sky collection)

**Pitch.** Every evening brushing hangs a new star in Brushy's night sky, and the stars slowly draw
constellations that are mine.

**User problem (I1, I5, I9, I6).** The evening is the brushing I miss most (tiredness 37%), and it is
the one that matters most. Streaks punish one missed night, and pets that "need" me stress me out (I9).
I need a reason to brush tonight that feels calm, collects something, and never takes anything away.

**How it works.** Each completed evening-slot session adds one star to a persistent sky; a missed night
adds nothing and removes nothing. Every 7 stars complete a constellation (Četkica, Zubić, Brushy,
Kruna, ...), and the first one is named by the child from 3 choices. The sky is the backdrop of the S2
sleep screen, so the last thing I see before bed is my own sky, and it can be opened from "Moj Brushy"
(S5). Around 9–10 constellations line up with the 66-day window and the Golden Brushy.

**Market position.** Most competitors use a hungry pet (Sonicare, Joon) or a streak. This is a
forgiving, bedtime-native collection that matches Lally's finding that a single miss doesn't hurt
(I5), and it gives parents a calm picture to praise ("look, you finished the Crown!").

**Effort.** M (a star table derived from session history, a sky composable, constellation art).

**Risks.** Art quality: a flat sky won't hold interest for 10 weeks. It needs an economy check so it
doesn't become a second currency. Morning brushing gets no equivalent, so pair it with idea 3.

### 2. Brushy talks while I brush (audio-first timer)

**Pitch.** Brushy tells me in Croatian when to switch sides, so I can watch the mirror instead of the
phone.

**User problem (I10, I19).** I brush at a mirror, with foam in my mouth and the phone on the sink. The
timer is silent, so I can't tell when the quadrant changes, and 7-year-olds can't read "GORNJI LIJEVI"
fast anyway. In the Brush DJ trial, under 40% reported brushing for 2 minutes [29]; the cue has to
reach me without looking.

**How it works.** Bundled, recorded Croatian voice clips: a start line, a chime plus "Sad gore lijevo!"
at every quadrant change, "Još 10 sekundi!" near the end, and a short varied praise line. Each slot has
several variants that rotate so it doesn't get repetitive. A volume and voice on/off switch is in the
parent panel. After about 21:00 the clips switch to a softer, whispered set (idea 7, "pospani način").

**Market position.** Brush-agnostic coaching that works for the 60% on manual brushes, with no camera
or Bluetooth to fail (I8, I10). A native Croatian voice is something no competitor has.

**Effort.** M (recordings with a child-friendly speaker, `SoundPool` or `MediaPlayer` wiring to the
existing quadrant events, a settings toggle). Offline, no permissions.

**Risks.** Voice talent and recording quality; a bad voice is worse than none. APK size (keep clips
short, Opus/OGG). Audio at 21:00 may wake siblings, so it needs a volume default and the whisper set.

### 3. Zagonetka navečer, odgovor ujutro (riddle tonight, answer in the morning)

**Pitch.** After the evening brushing Brushy tells me a riddle, and I only find out the answer when I
brush in the morning.

**User problem (I1, I4, I18).** I forget the morning brushing (forgetting 39%), and after a few weeks
the rewards feel the same every day (I4). Kids of 7–11 love riddles and jokes, and like testing them on
family (social motivation, I18), with no accounts.

**How it works.** The S2 bedtime screen shows tonight's riddle ("Što ima zube, a ne grize?"). The next
morning, completing the morning session reveals the answer on the BRAVO screen, with a "Jesi li
pogodio?" yes/no tap (no penalty either way). Content is a bundled JSON of 120+ Croatian riddles and
child jokes, ordered so they don't repeat for months, with an easier set for ages ≤ 8. If the morning is
missed, the answer appears at the next brushing.

**Market position.** It links the two slots, which is the real health goal (twice a day), with a hook
that costs nothing in screen time: a riddle is something I carry to breakfast and tell my parents. It
is also content in Croatian, so hard to copy for English-first competitors.

**Effort.** S (one content file plus a validator, one state field, two text slots on existing screens).
Copy goes through hr-copy-editor and hr-lektor.

**Risks.** Riddle quality and age fit (wordplay is hard for 7-year-olds). It needs a few hundred items to
last past the novelty window. Must not become a reason to stay on screen after the evening brushing:
one riddle, no "next" button.

### 4. Moji zubi: the lost-tooth map

**Pitch.** I mark my wobbly and lost teeth on a tooth map, Brushy throws a party, and my new big teeth
get extra care.

**User problem (I3, I14, I19).** At 7–11, losing baby teeth is one of the most exciting things in my
life, and every child in the age band is in mixed dentition (roughly ages 6–12). The app talks about
teeth in general, never about *my* teeth. Children brush for their smile (72%), and 41% think the
dentist is only for pain, so a positive personal story about teeth is missing.

**How it works.** A simple tooth map (upper and lower arch) where I tap a tooth to mark it "klima se",
"ispao" (with the date) or "novi zub". Each lost tooth triggers a one-off celebration with Brushy and a
small Zubići gift (once per tooth, max 20 in total, so it can't be farmed). New permanent teeth,
especially the first molars, get a "Novi zub! Čuvaj ga zauvijek" badge and a tip to brush the back
teeth well. The map lives in "Moj Brushy" (S5), all local.

**Market position.** No competitor touches the child's own teeth without a camera. It makes the app
personal and builds a positive dentist and check-up storyline (I14) that dentists and nurses can
endorse (I15).

**Effort.** M (map composable, one small table, celebration reuse, content reviewed by a dentist).

**Risks.** It needs simple, correct dental content (eruption order, no medical advice). It is
child-entered data, so false taps happen; the reward cap handles that. It stores dates about a child's
body: harmless, but list it in "Spremljeni podaci".

### 5. Brushyjevo putovanje (a journey across Croatia, the second act)

**Pitch.** Every two weeks of brushing, Brushy travels somewhere new in Croatia and sends me a postcard.

**User problem (I4).** By weeks 4–8 the timer and store feel the same, and gamification effects fade
(I4, [26][27][56]). The brief asks for a deliberate second act around weeks 4–6, not an endless coin
treadmill. As a child I want a story where something happens next.

**How it works.** A map of Croatia with 6–8 stops (for example Vukovar, Osijek, Plitvice, Zagreb,
Rijeka, Split, Dubrovnik). Brushed days (the forgiving streak-day rule, not consecutive) move Brushy
along the road, about 10–12 days per stop, so the full trip spans roughly the 66–90-day window. Each
arrival unlocks a short illustrated postcard scene with a Brushy line about the place and one themed
store item (a Dalmatian sailor cape, a Plitvice waterfall effect). The timer background can pick up the
current place's colours.

**Market position.** A planned narrative arc designed around the habit window instead of day 7. It is
Croatian identity content that brand-licence competitors can't match (I4, competitor table), and it
gives schools and the Vukovar origin of the research a natural hook.

**Effort.** L (map screen, progress rule, 6–8 illustrated scenes, themed items, economy check).

**Risks.** Art cost is the main one. Places must be chosen to avoid regional favouritism. Progress
must never go backwards on a missed day, or it becomes a streak in disguise.

### 6. Mali Brushy: graduate by teaching

**Pitch.** When I've mastered brushing, I get a baby Brushy to teach, and I become the expert.

**User problem (I4, I5).** The brief says Brushy has to carry me to about day 66 and then deliberately
fade itself out, with a graduation plan. Kids of 9–11 also hate feeling babied (I19). When the rewards
end, there needs to be a reason to keep the routine that isn't "more coins".

**How it works.** After the Golden Brushy (66-day streak) or a total of about 100 brushed days, a
"Diploma" celebration names me "Majstor pranja" and hatches Mali Brushy. In the timer, Mali Brushy
sometimes asks "Koja strana je sljedeća?" and I tap the right quadrant, or it does something wrong
("Mali Brushy ispire usta vodom!") and I tap to correct it, teaching spit-don't-rinse and the pea-sized
amount. Rewards shrink to a quiet minimum, and the parent can switch to a plain timer. This is the
learning-by-teaching ("protégé effect") pattern from teachable-agent research.

**Market position.** No competitor plans for the end of the novelty curve; they add more stickers. A
visible graduation is the honest answer to the Brush Up fade (I4, [27]) and a strong story for
dentists, researchers and parents (I16).

**Effort.** M (a diploma screen, a second mascot state, 4–6 timer prompts, a graduated reward mode).

**Risks.** Taps during brushing must be rare and optional (foam and wet hands). The protégé-effect
evidence is from classroom learning, not oral hygiene, so it needs measuring. The economy has to keep
working after graduation, so items stay owned and nothing is taken away.

---

## Notes for the judge

- All six are fully offline, need no new permissions, and store at most a few local rows.
- Natural pairings: 1 + 3 cover both slots (evening star, morning answer); 2 is the cheapest large
  improvement to the core 2 minutes; 5 and 6 together form the 90-day arc the brief asks for.
- Not in the top 6 but worth a look: 8 (tongue check, S) and 9 (family brushing, M), which also serve
  the parent's supervision problem (I2).
