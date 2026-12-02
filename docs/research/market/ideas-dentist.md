# Brushy feature ideas: the paediatric dentist and public-health view

Persona: a paediatric dentist who also works in public health. The question behind every idea is
"would I hand this app to a patient's parent, and would it change what I see in the chair?".
What decides caries in a 7–11-year-old is fluoride contact time, sugar *frequency*, plaque left at
the gumline and on the newly erupted molars, and whether the family comes in for prevention or
for pain. An app can affect all four. Points are not the outcome.

Grounding: numbered insights refer to "Insights for ideation" in `MARKET_BRIEF.md`, and bracketed
numbers to that brief's references. Clinical sources outside the brief are named inline and
tagged **[not fetched]**: they are standard references that I did not open in this session, so
check them before any claim reaches a pitch deck.

Already planned, so not proposed again: the "Spremni?" pea-sized paste step (S7), Pro 8-zone
brushing (S10), the "Kako pomoći" age-aware parent page (S15), the parent weekly report (S4),
the bedtime close (S2), and the food-score formula (backlog item 4).

---

## Divergent list (15)

1. **Ispljuni, ne ispiri: the finish step.** The last 10 seconds of the timer teach spit-don't-rinse
   and "only water until morning" after the evening brush. (Insight 1; [10][33])
2. **Detektiv plaka.** A weekly disclosing-tablet check: the child marks where pink is left on a
   tooth map, and next week's timer gives those zones extra time. (Insights 2, 10)
3. **Moji zubi: a mixed-dentition map.** The child records lost baby teeth and new permanent ones.
   The timer points at the erupting molar, and the parent gets a fissure-sealant prompt. (Insights 3, 10, 19)
4. **Check-up companion.** Zubna putovnica milestones, a parent-set next-visit date, a calm
   "what happens at the dentist" story, and a "Za stomatologa" summary screen. (Insights 14, 15, 16)
5. **Napad kiseline: teach frequency, not "bad foods".** A Laboratorij module with the acid-attack
   curve. Each snack starts a 20–30 min attack, so five small snacks are worse than one dessert. (Insight 13)
6. **Hitno i upozorenja.** An offline parent card with knocked-out tooth first aid, warning signs
   (bleeding gums, white spots, pain with sweets or cold) and a toothpaste fluoride check. (Insights 2, 14, 15)
7. **Stomatološki recept (bold).** A dentist writes a short code on an appointment card. The parent
   types it in, and it configures the app offline: 3 min, a focus zone, the next check-up month. (Insights 15, 16)
8. **Pasta check at setup.** The parent reads the ppm off the tube. Under 1000 ppm, a gentle note
   says that 7+ should use 1350–1500 ppm. (Insight 2; [33][10])
9. **Voda je najbolje piće week.** A weekly task, "3 days of water only between meals". It is
   self-reported by the child and fits the grade 3 outcome. (Insights 13, 11; [12][14])
10. **Krvari mi desni? button (child).** One tap tells the child "keep brushing gently there, that's
    how gums heal" and flags it for the parent, so a sore area doesn't get skipped. (Insights 2, 10)
11. **Ogledalo mode (bold).** The front camera works only as a live mirror: no recognition, no
    storage, no frames saved. The child sees the brush reach the back teeth. (Insight 10; [46] shows why there's no recognition)
12. **Grickalice brojač (bold).** The child taps a snack icon when eating, and Brushy's teeth show
    the day's "napadi kiseline" count. All local, with no calories and no body talk. (Insight 13)
13. **Outcome self-audit for parents.** A 4-question parent check every 4 weeks (bleeding?
    plaque visible? brushed alone? dentist visit?), shown as a local trend line. This is the
    on-device outcome measure that the thesis RCT and the brief call for. (Insight 16)
14. **Graduation to maintenance after about 90 days.** The app thins its rewards and keeps only the
    evening reminder plus a monthly plaque check, so the habit doesn't depend on the app. (Insight 4; [25][27])
15. **Interdental starter for 10–11 (bold).** An optional weekly floss session for children whose
    contacts have closed, honestly framed. The evidence for child flossing is weaker than for
    brushing (Cochrane, Sambunjak 2011, adults [not fetched]). (Insight 19)

---

## Best 6

### 1. Ispljuni, ne ispiri (the fluoride finish)
**Pitch:** The last 10 seconds of every session teach the single cheapest caries-prevention step
there is.

**User problem.** Children finish brushing and rinse their mouth with water, which washes away the
fluoride. SDCEP notes significantly less caries in children who spit and don't rinse [33][10]. The
HZJZ school standard requires spit-without-rinsing [10], but nobody enforces it at home in the
evening (insight 1, insight 12: the app is the "home half" of the school programme). The thesis
shows that 8% think toothpaste isn't needed at all.

**How it works.** After the last quadrant, a short final card shows Brushy spitting: "Ispljuni pjenu
— ne ispiri vodom! ✨". The child taps ✓, which counts as part of the session, and the card
adds no time to the session. In the evening slot a second line follows: "Do jutra samo voda 💧".
This line sits on the S2 bravo screen and needs no new screen. It is copy plus one illustration
inside the existing session flow.

**Market position.** None of the competitors teaches the finish. It is the line a dentist checks
first ("does it say spit, don't rinse?"), and the line that lets the app claim it follows the
HZJZ standard, word for word.

**Effort:** S.

**Risks.** A child with a small sink or a younger sibling may still rinse, so the copy has to
stay non-scolding. Don't add a timer for it, or the 2 minutes stretch out.

### 2. Detektiv plaka (a weekly disclosing-tablet check that personalises the timer)
**Pitch:** A sensor-free way to see where the brush actually misses, and to make the timer
fix that spot.

**User problem.** 88% of children say they brush every tooth, but observed brushing is far worse
than self-report (brief §1). Parents can't supervise every session (insight 2: 97% brush alone).
Coaching that depends on a camera or Bluetooth is the leading 1-star category (insight 10, [46][54]).
Disclosing tablets are cheap, sold in Croatian pharmacies, and give the child and parent
objective feedback in 30 seconds. Their use in self-assessment is standard in oral-hygiene
instruction (PHE *Delivering Better Oral Health* 2021 [not fetched]). The evidence that they
lower plaque long-term is modest, so the feature should present them as a check, not a cure.

**How it works.** Once a week (Sunday, next to the treasure chest), Brushy offers an optional
"Detektiv" mission. The parent's instructions and the "where to buy" note sit behind the PIN.
After brushing, the child chews the tablet and taps the pink zones on a simple tooth map
(4 quadrants × outer, inner and chewing). The app stores the zones locally. During the next
week's sessions, the missed zones get a highlighted reminder and +5 s taken from the
best-cleaned zone, and the total stays 2 minutes. The parent report shows the zone trend over
time: "Unutarnja strana donjih zuba: bolje 3 tjedna zaredom".

**Market position.** This is Brushy's answer to smart brushes: technique feedback that works
with a €2 pack of tablets and a manual brush (60% of children [T]), and no data leaves the phone.
A dentist can recommend it as "do the pink test on Sundays and tell me what the app shows".

**Effort:** M. It needs the tooth-map component (shared with idea 3), a zone-weighting rule in
the timer engine with unit tests, and parent copy.

**Risks.** Tablets stain lips, the sink and clothes, so some parents will refuse; the mission must
stay optional, and the economy can't depend on it. Self-marking by a 7-year-old is inaccurate,
so recommend that a parent does it at 7–8. The tooth-map UI has to be tappable at a font scale
of 1.35.

### 3. Moji zubi (a mixed-dentition map with a new-molar focus)
**Pitch:** Ages 7–11 are the years of wobbly teeth, so make that the story, and make the timer
protect the most vulnerable teeth.

**User problem.** Every child in Brushy's age band is in mixed dentition. The first permanent
molars erupt at about 6–7 and the second at about 11–13 (standard eruption charts [not fetched]).
An erupting molar sits below the bite plane, the brush skips it, and pits and fissures account
for most caries in children's permanent posterior teeth (ADA/AAPD sealant guideline, Wright et
al., JADA 2016 [not fetched]). Children are motivated by their smile, not disease (insight 3:
72% name aesthetics), and losing a tooth is the most exciting dental event of their year. The
7-year-old and the 11-year-old are different users (insight 19).

**How it works.** A "Moji zubi" map (the same component as idea 2) where the child, or the parent
at setup, marks lost baby teeth and new grown-up teeth. Losing a tooth is a celebration moment:
a Brushy animation plus a cosmetic, a mild nod to the tooth fairy (*zubić vila*) tradition. When
a molar is marked as "new", the timer adds the cue "Pazi na novi kutnjak straga! 🦷" in that
quadrant, with a picture showing the brush tilted in from the side. The parent panel shows a
one-line prompt: "Novi trajni kutnjaci: pitajte stomatologa o zalijevanju fisura" (fissure
sealants).

**Market position.** No competitor follows the child's own teeth. This is the most
"paediatric-dentist" feature possible, and it's the one I'd point at when recommending the app.
It also gives a natural reason to come back over months (insight 4), driven by biology rather
than by a coin treadmill.

**Effort:** M–L. It needs the tooth-map UI and a small dentition data model (FDI numbering
internally, child-friendly labels), plus timer cue hooks and art for the molar tip.

**Risks.** Wrong entries are harmless, but the map must not look like a diagnosis. The sealant
line is advice to ask, not a medical claim. Tooth-loss celebration must not encourage pulling
loose teeth early. Keep the data local and include it in the "Spremljeni podaci" list.

### 4. Check-up companion (Zubna putovnica in the app)
**Pitch:** Move families from "dentist when it hurts" to "dentist for prevention", with a calm
story for the child and one date for the parent.

**User problem.** 41% of children think you go to the dentist only when it hurts, and only 29%
name check-ups [T] (insight 14). Prevention is just 36% of children's dental procedures in Croatia
[8] (insight 20). Zubna putovnica gives the national milestones of grade 1 and grade 6 [7]. Dentists
want something they can endorse (insight 15), and professionals respect apps that measure
outcomes (insight 16).

**How it works.** Parent panel: "Sljedeći pregled" is a month/date picker with a local
notification two weeks before it. Two defaults are offered: 6 months from the last visit, and the
Zubna putovnica grade 1 and grade 6 milestones from the birth year. Child side: three short
picture stories in the Lab or Quiz area ("Što radi stomatolog?", "Ogledalce i svjetlo", "Pečaćenje
kutnjaka"), told in smile terms and never as threats. After the visit, the parent confirms it in
the panel. The child gets a "Hrabri posjet" badge and Brushy cosmetic, rewarded for going, never
for having no cavities. A "Za stomatologa" screen shows the last 8 weeks on one page: morning and
evening rate, mean duration and Detektiv zones. The parent shows it in the chair. Nothing is
exported, so the feature needs no network.

**Market position.** It connects the app to an existing national programme and gives the dentist
a reason to ask "show me Brushy" at every visit, which is the cheapest distribution channel
Brushy has (insight 15). It is also a ready story for the public-health pitch deck.

**Effort:** M.

**Risks.** Reward the visit, not the result: a child with a cavity must not feel punished.
Calendar reminders months away must survive reboots and time changes; the reminder rescheduler
in spec §12 already handles that. The stories need dentist review before shipping.

### 5. Napad kiseline (teach sugar frequency and timing)
**Pitch:** Teach the rule that actually predicts caries: how often you eat sugar matters more
than how much.

**User problem.** Children know sweets are bad but are unsure about fruit, juice, milk and bread
[T] (insight 13). 26% of 8-year-olds drink soft drinks more than 3 times a week [12]. The
classical Stephan curve shows plaque pH dropping within minutes of sugar and taking about 20–40
minutes to recover (Stephan 1944 [not fetched]). The WHO 2015 free-sugars guideline links intake
to caries [not fetched]. Grazing and sipping juice keep the mouth acidic. Grade 3 teaches "Skrivene
kalorije" and "Voda – najzdravije piće" [14]. Backlog item 4 fixes the *scores* in Laboratorij;
nothing in the app teaches *timing*.

**How it works.** A new Laboratorij card, "Dan Brushyjevih zubi". The child drags 3–6 food icons
onto a day timeline (doručak, užina, ručak, …), and a simple animated "acid meter" bar dips after
each sugary item and recovers over the following "minutes". The lesson lands visually: the same
sweets in one go make one dip, and spread out they make five. One rule closes it: "Slatko uz
obrok, a između obroka voda". It's offline, with no logging of real food and no calories.

**Market position.** This is diet education tied directly to the grade 3 curriculum, which no
competitor offers (brief §5 patterns), and it gives teachers and school nurses a concrete reason to
recommend Brushy (insights 11, 12). Dentists will recognise it as the core message of the
caries-risk conversation they have every day.

**Effort:** M. It is one interactive screen plus content, and it reuses the food icons and the
backlog item 4 sugar data.

**Risks.** Food messaging for children must avoid shame, "good and bad child" framing and any body
or weight talk, and should be reviewed for eating-disorder safety. Keep it about teeth only. The
simplified curve must stay scientifically honest; label it "pojednostavljeno".

### 6. Hitno i upozorenja (an offline parent card)
**Pitch:** The 2-minute read a dentist wishes every parent of a 7–11-year-old had seen before
the playground accident or the first white spot.

**User problem.** Parents can't supervise every brushing (insight 2) and trust clinical sources
(insight 15). Early warning signs go unnoticed until pain, which feeds the "only when it hurts"
pattern (insight 14). Dental trauma peaks in school age. The global prevalence of traumatic
injury to permanent teeth is about 15% (Petti et al., Dent Traumatol 2018 [not fetched]). For an
avulsed (knocked-out) permanent tooth, the outcome depends on minutes: replant it or store it in
milk, and see a dentist immediately (IADT guidelines 2020 [not fetched]). Many children's pastes
on the EU market have under 1000 ppm, while 7+ should use 1350–1500 ppm [33][10].

**How it works.** A static, offline section in the parent panel with three short blocks. (1)
*Izbijen zub* (knocked-out tooth): 4 picture steps (hold it by the crown, rinse briefly, put it
back or into milk, dentist now). It is also reachable without the PIN, from a small "Hitno" link
on the PIN gate, because in an emergency nobody remembers the PIN. (2) *Kada nazvati
stomatologa*: bleeding gums that last more than a week of good brushing, chalky white or brown
spots, pain with sweets or cold, swelling. (3) *Provjerite pastu*: read the ppm on the tube.
Content is in Croatian, sourced and dated, and reviewed by a dentist.

**Market position.** It's cheap, the kind of thing a professional immediately respects, and it
turns "a kids' timer" into "the family's tooth app". It also supports the honest-evidence brand
(insight 16), because every line cites its guideline.

**Effort:** S. It is static content plus one entry point. Dentist review is the main cost.

**Risks.** It's medical advice, so wording must stay "see a dentist" rather than diagnose, and
every block needs a source and a review date. The no-PIN emergency entry must expose only this
static page and nothing in the panel. Keep it out of the child's flow so it doesn't frighten.

---

## Notes for the judge

- Ideas 2 and 3 share the tooth-map component, so building one makes the other cheaper.
- Idea 7, the dentist "recept" code, was the strongest market-position idea left out. It is worth
  revisiting once a dental partner exists, because without one nobody hands out codes.
- Idea 12, the snack counter, was dropped on purpose. Logging a child's real eating is the riskiest
  idea here (food anxiety), and idea 5 teaches the same lesson without any logging.
