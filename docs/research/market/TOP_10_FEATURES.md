# Brushy: the top 10 features

Judged 2026-12-02 from the five persona files (`ideas-child.md`, `ideas-parent.md`, `ideas-dentist.md`,
`ideas-teacher.md`, `ideas-strategist.md`), `MARKET_BRIEF.md` (insights **I1–I20**, references **[n]**,
thesis **[T]**), `PRODUCT_SPEC.md` (**§n**) and `docs/design/UX_STRUCTURE_AUDIT.md` (**S1–S16**).

The judge's stance is that of a product director who has watched many "engagement features" die in
week 3. A feature ranks high only if it changes what happens at the sink: fluoride left on the teeth,
plaque removed from the surfaces children miss, and the evening session done. Coins, stars and pets
only count if they serve that.

## How the scores work

| Criterion | Weight | What a 5 means |
|---|---|---|
| Value to the child's brushing outcome | ×3 | Changes fluoride contact, plaque removal or the evening session directly |
| Parent trust and adoption | ×2 | A parent would install or recommend Brushy because of it |
| Market differentiation | ×2 | No competitor in the brief has it, and a brand ecosystem can't easily copy it |
| Offline and privacy fit | ×2 | Needs no network, no new permission and no new personal data. A hard fail disqualifies |
| Effort (inverted) | ×1 | 5 = S, 3 = M, 2 = M–L, 1 = L |
| Evidence strength | ×1 | 5 = guideline or RCT read in the primary source; 3 = indirect or thin; 1 = none |

The maximum is **55**. Each score below has already been adjusted after the red-team pass; where the
red team moved a score, the table says "was N".

**Source checks.** The dentist file tagged several clinical sources [not fetched]. Three were checked
by web search on 2026-12-02 and are now cited directly:
- *Delivering Better Oral Health*, ch. 8: disclosing tablets "can help to indicate areas that are being
  missed", but no adjunct is proven to improve outcomes; children from 7 "will still require prompting,
  supervision and motivation" ([DBOH ch. 8](https://www.gov.uk/government/publications/delivering-better-oral-health-an-evidence-based-toolkit-for-prevention/chapter-8-oral-hygiene)).
- Wright et al., JADA 2016;147(8):672–682, the ADA/AAPD sealant guideline: sealants prevent and arrest
  occlusal caries in children's permanent molars and are underused ([AAPD PDF](https://www.aapd.org/globalassets/assets/piis0002817716304731-sealants-cpg.pdf)).
- Fouad et al., IADT 2020 avulsion guideline: hold the tooth by the crown, replant at once or store
  in milk, never replant a baby tooth ([PubMed 32460393](https://pubmed.ncbi.nlm.nih.gov/32460393/)).

Evidence for children's use of disclosing tablets at home is thin: one 9-child study
([PMC6130122](https://www.ncbi.nlm.nih.gov/pmc/articles/PMC6130122/)) and trials registered without
results (ISRCTN39522296, NCT07924423). Still **unverified**, and scored as such: Stephan 1944 (acid
curve), WHO 2015 free sugars, Petti 2018 trauma prevalence, eruption-age charts, and the Cochrane
flossing review.

**Not features.** S1–S16 are a separate structural track and are not ranked here. Where a feature
depends on one of them, its section says so. The strategist's institutional licence, partner
endorsement slot and packaging tie-in (strategist 5, 14, 15) are business-model choices, not app
features. They are noted in the appendix.

---

## 1. Ispljuni, ne ispiri: the fluoride finish

*Credited to: dentist 1, teacher 8 (HZJZ steps in the timer).*

**Pitch.** The last moment of every session teaches the cheapest caries-prevention step there is:
spit the foam out and don't rinse with water.

**Problem and evidence.** Children rinse after brushing and wash the fluoride away. SDCEP reports
significantly less caries in children who spit and don't rinse [33]. The HZJZ supervised-brushing
standard requires spitting without rinsing [10], but the school programme covers school days only
(I12, [11]). 8% of the thesis sample think toothpaste is unnecessary [T]. Brushy's timer stops at
"done" today and never mentions the finish.

**How it works.** After the last quadrant, one card shows Brushy spitting with the line "Ispljuni
pjenu, ne ispiri vodom!". It adds no time and auto-advances after about 3 s, so wet hands don't need
to tap. In the evening slot, the BRAVO screen adds "Do jutra samo voda". With idea 2, Brushy says
the line out loud. The copy goes through hr-copy-editor and hr-lektor, plus a dentist's review.

**Why it wins.** It is the only idea in the pool that is backed by a guideline, costs S and changes
what happens in the bathroom on day 1, for every child. A dentist checks this line first. It lets
Brushy say it follows the HZJZ school standard word for word, which no competitor can say in
Croatian.

**Effort.** S: one illustration, two strings and a step in the session flow.

**Dependencies.** S2 (the merged BRAVO screen holds the evening line; until then it fits on
TimerEnd). It pairs with S7 ("Spremni?" pea-sized paste), which covers the start of the session as
this covers the end.

**Owner decisions.** None. It is copy inside the existing session.

**Risks and mitigation.**
- *A 7-year-old rinses anyway, out of habit.* Picture plus voice (idea 2), never scolding. Accept
  that some won't comply; the line is still the right default.
- *The card becomes one more screen between the child and bed.* Auto-advance, no tap required, no
  reward attached, so nothing can be farmed.
- *Parents who were taught to rinse think the app is wrong.* Add one sentence with the source to
  S15's "Kako pomoći".

| Criterion | Score | Reason |
|---|---|---|
| Value ×3 | 4 | Directly raises fluoride contact. Not a 5 because compliance is unobserved |
| Trust ×2 | 5 | It is exactly what a dentist or a school nurse would say |
| Differentiation ×2 | 3 | Easy to copy, but no competitor in the brief teaches the finish |
| Offline/privacy ×2 | 5 | Copy and art only |
| Effort ×1 | 5 | S |
| Evidence ×1 | 4 | SDCEP and the HZJZ standard, both in the brief |
| **Total** | **47 / 55** | |

---

## 2. Brushy govori: an audio-first timer

*Credited to: child 2 (talking timer), child 7 (pospani način), child 10 (pick tonight's song).*

**Pitch.** Brushy tells the child in Croatian when to switch sides, so the child watches the mirror
and not the phone.

**Problem and evidence.** The timer is silent and visual only (DESIGN_SPEC §3.6). A child at the
mirror with foam in their mouth doesn't look at the screen, and a 7-year-old can't read "GORNJI
LIJEVI" in time (I19). Under 40% of Brush DJ users reported brushing for the full 2 minutes [29], so
the cue has to reach the child without looking. 60% use a manual brush [T], and camera and Bluetooth
coaching is the top 1-star category (I10, [46][54]). Sound is the one sensor-free channel left.

**How it works.** Bundled, recorded Croatian clips hooked to the existing quadrant events: a start
line, a chime plus "Sad gore lijevo!" at each change, "Još 10 sekundi!", the spit line from idea 1,
and several rotating variants per slot. After about 21:00 a softer, quieter set plays (the child's
"pospani način"). The parent panel gets a voice on/off switch and a volume setting. The "pick tonight's
song" idea is deferred: four original songs are a music budget, not a feature.

**Why it wins.** It improves the core 2 minutes, the only part of the app that touches teeth, for
every child on every brush. A native Croatian voice is something no competitor has and that a
brand-licence app won't make for a market this size. It also fixes the youngest users' reading
problem better than any text change.

**Effort.** M: recordings with a child-friendly speaker, `SoundPool` wiring, a setting, OGG/Opus clips
to keep the APK small.

**Dependencies.** None blocking. S7's "Spremni?" step is the natural place for the start line.

**Owner decisions.** Voice talent and budget (a bad voice is worse than silence). Whether voice is on
by default. The APK size budget.

**Risks and mitigation.**
- *Repetition by week 3: the same "Bravo!" every night becomes noise.* At least 4 variants per slot,
  rotated without repeats, and new lines with the second act (idea 3).
- *Evening audio wakes a sibling, and the parent mutes it forever.* The quiet set after 21:00, a
  volume default below half, and the chime alone as an option.
- *A phone on silent mode plays nothing, and the child thinks it's broken.* Use the media stream,
  and show a small "zvuk isključen" hint on the timer when the volume is 0.
- *The voice reads as babyish to a 10-year-old.* Two voice registers by birth year (§2.3 already
  drives age variants).

| Criterion | Score | Reason |
|---|---|---|
| Value ×3 | 5 | Fixes quadrant coverage and duration where the child is actually looking (the mirror) |
| Trust ×2 | 4 | Parents like guidance; some dislike noise at night, hence the switch |
| Differentiation ×2 | 4 | Brush DJ plays music, but nobody coaches by voice in Croatian |
| Offline/privacy ×2 | 5 | Bundled audio, no permission |
| Effort ×1 | 3 | M |
| Evidence ×1 | 3 | Indirect: Brush DJ's <40% [29], reading level (I19); no direct trial of voice cues |
| **Total** | **47 / 55** | Tie with idea 1; ranked lower because it costs more |

---

## 3. Put od 66 dana: second act, diploma and maintenance mode

*Credited to: strategist 3 (90-day arc), parent 5 (66-day plan, graduation to paper), child 5
(journey across Croatia), child 6 (Mali Brushy, graduate by teaching), dentist 14 (graduation to
maintenance), teacher 10 (paper class challenge).*

**Pitch.** Brushy is designed to be needed less: a new chapter when novelty drops in week 4–5, a
diploma at day 66, then a calm maintenance mode that the parent controls.

**Problem and evidence.** Gamification fades after 4–8 weeks [26][56], and Brush Up's gains were gone
a year after the app stopped [27]. A habit takes a mean of 66 days, and one missed day doesn't derail
it [25]. Brushy's level curve ends at L8 around day 65 (§9), and nothing is designed for after the
Golden Brushy. Parents fear apps built to be used forever (I6). Pets with demands stress children
[58].

**How it works.**
- *Weeks 1–4:* the current app.
- *About day 28, "Drugi čin":* a journey map (the child's Croatia trip is the strongest framing:
  6–8 stops, a postcard and a themed item per stop). Brushed days (not consecutive days) move Brushy
  along, about 10 days per stop, so the trip runs to roughly day 70–90. Progress never goes backwards.
- *Day 66 or 66 brushed days, "Diploma":* a celebration and a certificate image the parent can save
  through the share sheet.
- *After the diploma, "Čuvar osmijeha":* offered to the parent, not switched on automatically.
  Evening reminder only, a weekly "how many evenings" view instead of the daily streak, and an
  optional printable monthly chart (`PdfDocument` plus the print intent).
- *Parent side:* a 3-phase strip ("novost, gradimo naviku, navika") with one sentence on what to
  expect, for example the week-5 dip.

Mali Brushy (teach the baby mascot) is a good later chapter, but taps mid-brushing are a problem
with foam and wet hands, so it waits.

**Why it wins.** It is the only answer in the pool to the strongest finding in the brief, the fade.
"Designed to make itself unnecessary" is a line no engagement-funded competitor can say, and
dentists, schools and the RCT can measure its end point.

**Effort.** L: map, 6–8 illustrated scenes, progression state, reminder-mode switch, economy check,
copy through the Croatian editors.

**Dependencies.** S5 ("Moj Brushy" with the 66-day path) is the home for the map and must come
first. S2 for the calm evening ending. S8 so the second act carries brushing tasks.

**Owner decisions.**
- The diploma trigger: §9 ties the Golden Brushy to a **66-day streak**, which contradicts the
  forgiving logic here. Recommend "66 brushed days" for the diploma and keep the streak rule for the
  Golden Brushy, or change both.
- Whether maintenance mode may change §12 reminders and §4 streak display.
- The art budget for 6–8 scenes.
- Which places to use (avoid regional favouritism; Vukovar as the research's origin is a natural
  first stop).

**Risks and mitigation.**
- *The fade works too well: the child stops brushing when the app goes quiet.* This is the Brush Up
  result [27] and the real danger. Maintenance mode is opt-in for the parent, keeps the evening
  reminder, and the parent's strip shows the evening rate, so a drop is visible. Measure it in the RCT
  before claiming the fade is good.
- *A flat map won't hold a 9-year-old for 60 days.* Ship 2 stops first, test with real children,
  then commission the rest.
- *A second currency or inflation.* Stops award cosmetics, not Zubići.
- *"Maintenance" reads as "the app stopped working".* The transition is a celebration screen with
  Brushy explaining it, not a silent change.

| Criterion | Score | Reason |
|---|---|---|
| Value ×3 | 4 | Targets weeks 4–10, where adherence is lost; not 5 because the fade's effect is unproven |
| Trust ×2 | 5 | "An app with an exit plan" is the strongest parent message in the pool |
| Differentiation ×2 | 5 | No competitor plans an ending; Croatian places can't be copied by brand apps |
| Offline/privacy ×2 | 5 | Bundled content, date-driven |
| Effort ×1 | 1 | L |
| Evidence ×1 | 3 | Was 4. Lally [25] and the fade [26][27] support the problem, but the Brush Up fade argues *against* assuming a graduation keeps the habit |
| **Total** | **46 / 55** | |

---

## 4. Brushy ide zubaru: the dentist bridge

*Credited to: dentist 4 (check-up companion), strategist 7 (dentist bridge), parent 8 (zubni
kalendar), parent 10 (dentist report), child 12 (dentist story pack), dentist 7 (recept code,
deferred).*

**Pitch.** One date for the parent, a calm story for the child, and a one-screen summary to show
across the dentist's chair.

**Problem and evidence.** 41% of children think you see the dentist only when it hurts, and only 29%
name check-ups [T]. Prevention is just 36% of children's dental procedures in Croatia [8]. Zubna
putovnica sets national check-ups at grade 1 and grade 6 [7]. Parents trust a dentist's
recommendation more than a brand [39] (I15). 88% of children say they brush every tooth [T], so the
dentist has no objective picture.

**How it works.**
- *Parent panel:* "Sljedeći pregled" (month or date) with a local reminder 2 weeks before and on the
  day. Defaults: 6 months after the last visit, and the Zubna putovnica milestones derived from the
  birth year. Every 3 months, a nudge to change the brush.
- *Child:* in the week before the visit, a 3-part picture story ("Što radi stomatolog?",
  "Ogledalce i svjetlo", "Pečaćenje kutnjaka") and a quiz level, told in smile terms. After the parent
  confirms the visit, a "Hrabri posjet" badge and cosmetic, rewarded for going, never for having no
  cavities.
- *"Za stomatologa":* one screen with the last 8 weeks (morning and evening rate, mean duration,
  longest gap, and Detektiv results if idea 6 exists). It is shown, not exported, and labelled
  honestly: "mjeri trajanje pranja, ne čistoću zubi".
- *Deferred:* the dentist "recept" code that configures the app. Nobody hands out codes until a
  dental partner exists.

**Why it wins.** It recruits the cheapest distribution channel Brushy has, the dentist, and gives
them a reason to ask "show me Brushy" at every visit. It aligns with an existing national programme
(Zubna putovnica), which feeds the institutional pitch.

**Effort.** M: a date setting, two notifications, a story and quiz content, a summary screen reusing
S4's queries.

**Dependencies.** S4 (the weekly aggregates), S9 (the panel's Pregled/Postavke structure).

**Owner decisions.** Whether a separate "Za stomatologa" screen is wanted next to S4's report. A
paediatric-dentist reviewer for the story. Whether a third reminder type (check-up) joins the
"Podsjetnici" channel (§12).

**Risks and mitigation.**
- *Dentists dismiss timer statistics.* The honest label above, and the summary shows rates, not
  claims.
- *Parents never set the date.* Prefill it from the birth year, and ask once at the 30-day mark.
- *The story creates anxiety.* No needles or drills; reviewed by a dentist; positive framing (I14).
- *A child with a cavity feels punished.* The reward is for the visit, always.

| Criterion | Score | Reason |
|---|---|---|
| Value ×3 | 3 | Prevention visits, sealants and brush changes; indirect for daily brushing |
| Trust ×2 | 5 | Turns Brushy into something a dentist can recommend |
| Differentiation ×2 | 4 | Brush DJ has a dentist reminder [37]; nobody ties it to Zubna putovnica or gives the dentist a screen |
| Offline/privacy ×2 | 5 | Local date and notifications; no export |
| Effort ×1 | 3 | M |
| Evidence ×1 | 4 | [T], [7], [8] in the brief |
| **Total** | **44 / 55** | |

---

## 5. Hitno i pasta: an offline parent card for emergencies, warning signs and toothpaste

*Credited to: dentist 6 (hitno i upozorenja), dentist 8 (pasta check at setup), dentist 10 (bleeding
gums, as one line).*

**Pitch.** The 2-minute read a dentist wishes every parent of a 7–11-year-old had seen, plus a check
that the family's toothpaste has enough fluoride.

**Problem and evidence.** Many children's toothpastes on the EU market have under 1000 ppm fluoride,
while children 7+ should use 1350–1500 ppm [33][10]. All of idea 1's benefit depends on it. School age
is the peak of dental trauma, and the outcome for a knocked-out permanent tooth depends on minutes:
hold it by the crown, replant it or store it in milk, never replant a baby tooth (IADT 2020, verified
above). Warning signs go unnoticed until pain, which feeds the "only when it hurts" pattern (I14).

**How it works.** A static, sourced and dated section in the parent panel:
1. *Provjerite pastu:* read the ppm on the tube; under 1000 ppm, a gentle note recommends 1350–1500
   ppm for 7+. It is also offered once during setup or the S13 handoff.
2. *Izbijen zub:* 4 picture steps.
3. *Kada nazvati stomatologa:* gums that keep bleeding after a week of good brushing ("keep brushing
   gently there" is the one child-side line), chalky white or brown spots, pain with sweets or cold,
   swelling.

**Why it wins.** Cheap, and the kind of content that makes a professional respect the app. The pasta
check is the hidden multiplier on everything else: brushing 2 minutes with 500 ppm paste wastes most
of the effort.

**Effort.** S in code; the dentist review is the real cost.

**Dependencies.** S9 (where it lives in the panel), S15 ("Kako pomoći" is its sibling page).

**Owner decisions.** The dentist file proposes a no-PIN "Hitno" link on the PIN gate. §11 says the
panel needs the PIN every time. Recommend allowing a link that opens **only** this static page, but
it is an owner call. A named clinical reviewer and a review date.

**Risks and mitigation.**
- *Nobody opens it in an emergency.* True for the trauma part. That is why the pasta check, which
  works at setup, carries most of the value. The trauma card is the bonus.
- *Medical-advice liability.* Wording stays "see a dentist", every block cites its guideline, with a
  review date.
- *It scares the child.* Parent-side only, never in the child's flow.

| Criterion | Score | Reason |
|---|---|---|
| Value ×3 | 3 | The ppm check raises the fluoride dose of every session; the trauma card is rare-event value |
| Trust ×2 | 5 | Clinical, sourced, non-commercial |
| Differentiation ×2 | 3 | Simple content; brand apps sell their own paste, so they won't do a neutral ppm check |
| Offline/privacy ×2 | 5 | Static content |
| Effort ×1 | 4 | Was 5: S code, but needs clinical review |
| Evidence ×1 | 4 | [33][10] in the brief; IADT 2020 verified |
| **Total** | **43 / 55** | Was 44 |

---

## 6. Detektiv plaka: a disclosing-tablet check that tunes the timer

*Credited to: parent 1 (subotnji test bojanja), dentist 2 (detektiv plaka), child 8 (tongue check,
as the no-tablet fallback).*

**Pitch.** A €2 pink tablet shows where the brush misses, and next week's timer spends more time
there.

**Problem and evidence.** 97% of children brush alone, while guidance says to supervise until about
7–8 [T][33][35]. 88% claim they reach every tooth, and observed brushing is worse than self-report
[T]. DBOH says disclosing tablets "can help to indicate areas that are being missed" and that 7+
children still need supervision and motivation (verified above). Camera and Bluetooth coaching is
the top complaint category (I10). This is the only quality check in the pool that doesn't rely on
the child's word.

**How it works.** An optional parent-enabled mission, **every 2 weeks rather than weekly** (red-team
change). After brushing, the child chews the tablet, and the parent and child tap the pink areas on a
2×2 quadrant map (the timer's quadrants, not 12 surfaces, for 7-year-olds). The next 2 weeks' timer
moves 5 s from the cleanest quadrant to the worst one, keeping the total at 2 or 3 minutes, and Brushy
names it ("Ovaj tjedan pazimo na donje lijeve!"). The parent report shows the trend. Without tablets,
the tongue check ("Prođi jezikom po zubima. Hrapavo negdje?") is a 5-second fallback on the BRAVO
screen.

**Why it wins.** It is Brushy's answer to €100 smart brushes: technique feedback that works with a
manual brush and a pharmacy consumable, and no data leaves the phone. A dentist can prescribe it in
one sentence.

**Effort.** M: mission card, quadrant picker, one table, timer weighting with unit tests, report line.

**Dependencies.** S4 (trend line in the report), S8 (the weekly-task slot can host the mission).

**Owner decisions.** §3 says quadrants are **equal length**; unequal timing changes a binding rule.
Whether the app may recommend a purchased product.

**Risks and mitigation.**
- *Adherence dies after the second time; the tablets stay in the drawer.* The most likely failure.
  The red team lowered the value score for it. Fortnightly, parent-paced, never tied to the economy,
  and the timer reverts to equal quadrants when the data is older than 4 weeks.
- *Stains on lips, sink and clothes; some parents refuse.* Warn in the parent copy; fully optional.
- *A 7-year-old marks inaccurately, and the timer tunes to noise.* The parent marks at 7–8; only 4
  big targets; the shift is a small 5 s.
- *Swallowing or allergy concerns.* Follow package instructions, supervised use; a dentist reviews the
  copy.
- *The evidence that home use lowers plaque long-term is thin.* Present it as a check, not a cure.

| Criterion | Score | Reason |
|---|---|---|
| Value ×3 | 3 | Was 4. Real coverage feedback, but only for the families who keep doing it |
| Trust ×2 | 4 | Clinically familiar; the mess puts some parents off |
| Differentiation ×2 | 5 | Nobody offers sensor-free objective feedback |
| Offline/privacy ×2 | 5 | Local table |
| Effort ×1 | 3 | M |
| Evidence ×1 | 3 | DBOH verified as an aid; child trials thin ([PMC6130122](https://www.ncbi.nlm.nih.gov/pmc/articles/PMC6130122/), n = 9) |
| **Total** | **43 / 55** | Was 46 |

---

## 7. Prijenos: offline progress transfer to a new phone

*Credited to: strategist 1 (Brushy prijenos), parent 3 (offline backup file).*

**Pitch.** A new phone never costs a child their Brushy, and no cloud is ever involved.

**Problem and evidence.** Competitors' worst reviews are about lost progress: Disney characters
removed after updates [39], a Colgate Magik account deleted [51], resets after reinstalls [54] (I8).
Brushy has the opposite weakness: `data_extraction_rules.xml` excludes everything, so a phone change
silently wipes the mascot, the streak and every Zubić, in the middle of a 66-day plan.

**How it works.**
1. *Device-to-device transfer:* allow Android 12+'s own phone-to-phone transfer (cable or local Wi-Fi
   in the new phone's setup wizard) in `data_extraction_rules.xml`, and keep **cloud backup
   excluded**.
2. *"Spremi kopiju" / "Vrati kopiju":* behind the PIN, write one encrypted file through the system
   save picker (Storage Access Framework), with AES-GCM and a slow PBKDF2 key from the PIN plus a
   salt. "Vrati kopiju" on the new phone's Welcome screen validates the schema and recomputes the
   streak from session history (§4 already makes history the source of truth).
3. *Dropped:* the animated-QR fallback. A camera permission in a kids' app costs more trust than it
   saves.

**Why it wins.** It turns the offline app's biggest liability into a selling line: "napredak ostaje s
djetetom, ne s našim serverom". It is the only brushing app that keeps progress without an account.

**Effort.** M: serialisation of Room and DataStore, crypto, schema versioning, tests for old versions
and wrong PINs.

**Dependencies.** S9 (the Privatnost section), S13 (the Welcome/first-run flow gains a "restore"
branch).

**Owner decisions.** **This changes a recorded privacy rule**: the manifest comment and the
exclude-everything extraction rules. §11 "Spremljeni podaci" must say that a copy can exist outside
the app. The owner must approve D2D transfer separately from the file export.

**Risks and mitigation.**
- *Few families change phones within 90 days, so the build serves a minority.* True, which is why
  value is only 3. But the one time it matters is the time a 1-star review gets written.
- *A 4-digit PIN makes weak encryption.* Don't claim "secure"; say "zaštićeno PIN-om". The data is
  low-sensitivity.
- *Every future Room migration must also import old files.* A migration test fixture per schema
  version, from day 1.
- *Nobody saves a file.* A quiet "zadnja kopija prije 90 dana" line in the panel.

| Criterion | Score | Reason |
|---|---|---|
| Value ×3 | 3 | Protects the habit arc at a phone change; no effect on most nights |
| Trust ×2 | 5 | Directly answers the category's top churn complaint |
| Differentiation ×2 | 4 | Accounts do this with a cloud; nobody does it without one |
| Offline/privacy ×2 | 4 | No network, but it changes the backup rule and creates a portable copy |
| Effort ×1 | 3 | M |
| Evidence ×1 | 4 | Review evidence [39][51][54] |
| **Total** | **42 / 55** | |

---

## 8. Moji zubi: the mixed-dentition map with a new-molar cue

*Credited to: child 4 (lost-tooth map), dentist 3 (mixed-dentition map with molar focus).*

**Pitch.** Ages 7–11 are the years of wobbly teeth: make that the child's story, and make the timer
protect the new molars.

**Problem and evidence.** Every child in the band has mixed dentition. A newly erupting molar sits
below the bite plane, and the brush skips it. Sealants prevent and arrest occlusal caries in these
molars and are underused (Wright et al. 2016, verified above). Children are motivated by their smile
(72%) [T] (I3), and losing a tooth is the year's biggest dental event. Eruption ages (first molars at
about 6–7, second at about 11–13) come from standard charts that were not checked in this pass.

**How it works (scoped down after the red team).** A simple two-arch picture, not a full FDI chart for
the child. The child or parent marks "klima se", "ispao" (with the date) or "novi zub". A lost tooth
triggers a one-off Brushy celebration and a small cosmetic, once per tooth and capped. Marking a new
back molar adds a timer cue in that quadrant ("Pazi na novi kutnjak straga!" with a picture of the
brush tilted in) and a parent line: "Novi trajni kutnjaci: pitajte stomatologa o pečaćenju fisura".
FDI numbering stays internal.

**Why it wins.** No competitor follows the child's own teeth without a camera. It gives a reason to
come back that is driven by biology rather than by a coin treadmill, and it is the feature a
paediatric dentist would point at.

**Effort.** M–L: map component (shared with idea 6's picker if built later as a surface map), small
data model, timer cue hook, molar art, dentist review.

**Dependencies.** S5 ("Moj Brushy" is its home).

**Owner decisions.** A new kind of data about the child's body (tooth status and dates). Harmless and
local, but it must be listed in §11 "Spremljeni podaci". The timer cue changes §3's fixed flow.

**Risks and mitigation.**
- *Parents don't keep it updated after the first month.* The red team's main finding. The
  lost-tooth moment is child-driven (they want the party); the molar cue is prompted once at setup and
  again at the dentist visit (idea 4).
- *Fake taps to farm rewards.* Once per tooth, max 20, cosmetic only.
- *Encouraging children to pull loose teeth.* The reward is for marking "ispao", not timed, and the
  copy never suggests pulling.
- *It looks like a diagnosis.* No colours for "bad" teeth; the sealant line is "ask your dentist".

| Criterion | Score | Reason |
|---|---|---|
| Value ×3 | 3 | Was 4. The molar cue targets the most vulnerable surfaces, but only if the map is kept up |
| Trust ×2 | 4 | Personal and positive; some parents won't bother |
| Differentiation ×2 | 5 | Unique without a camera |
| Offline/privacy ×2 | 5 | Local rows; listed in Spremljeni podaci |
| Effort ×1 | 2 | M–L |
| Evidence ×1 | 3 | The sealant guideline is verified; eruption ages and "brushes skip erupting molars" are textbook, not fetched |
| **Total** | **42 / 55** | Was 45 |

---

## 9. Školski paket: the school and nurse kit

*Credited to: teacher 1 (školski način), teacher 2 (kartica za doma), teacher 3 (curriculum map),
teacher 6 (recept za Brushy slip), strategist 4 (school and nurse kit), child 13 (paper mirror
chart), teacher 10 (class challenge on paper).*

**Pitch.** A phone-free pack that sends the grade 1 brushing lesson home to Brushy: show it in class,
send a chart home, and hand out a slip at the check-up.

**Problem and evidence.** Grade 1 must teach "pravilno pranje zuba po modelu" [14], and phones are
banned in many primary schools [17] (I11). The supervised-brushing pilot worked (only 1.5% refused)
but covers school days only [11] (I12). Nurses and teachers need something to hand out (I15). Grade
3 "Skrivene kalorije" and "Voda – najzdravije piće" map onto Laboratorij almost one-to-one [14].

**How it works (in build order).**
1. *Curriculum map (S–M):* an optional `curriculum` tag on quiz chapters, shown on the parent side
   only, plus a one-page "Za učitelje" PDF mapping chapters to outcomes, with a 10-minute class
   activity for each.
2. *Printables (S, mostly documents):* a 66-day morning/evening paper chart, a one-page parent
   letter ("bez interneta, bez računa, bez oglasa"), and an A6 slip with a QR code to the store
   listing for nurses and dentists. These are static PDFs in the project materials. Optionally the
   panel prints the chart through `PrintManager`, with no network permission.
3. *Školski način (M):* a profile-free, full-screen timer for a projector or one teacher tablet,
   with the spit line (idea 1), and with no sessions, no ledger and no child data written.

**Why it wins.** It opens the one channel no brand can enter: a public school won't hand out an app
that needs a €100 brush and a marketing account. It puts Brushy in front of 20–25 families at once,
in the exact age band of the national programme.

**Effort.** M overall: S–M for the map and printables, M for classroom mode.

**Dependencies.** None for the printables or the curriculum tag. Classroom mode reuses the timer
engine and would benefit from S14 (one child chrome) to hide coins and chips cleanly.

**Owner decisions.** **Classroom mode breaks two binding rules: "portrait only" (§13) and "one child
profile per device" (spec header).** It needs an explicit exception or should stay out. Any
"recommended by HZJZ, a school or a named dentist" line needs that body's written consent.

**Risks and mitigation.**
- *Without outreach, the kit sits in the repo.* It only works with the owner's school pitch (backlog
  3). Ship the printables with the deck, not before.
- *Teachers have no tablet.* The printables and the projector demo from the teacher's laptop cover
  it; classroom mode is the last step.
- *A class poster shames non-brushers.* The teacher guide counts class totals, never names (I5, [36]).
- *The curriculum claim is wrong for an outcome.* A teacher reviews the mapping; the tag text lives in
  content, not code.

| Criterion | Score | Reason |
|---|---|---|
| Value ×3 | 3 | School-to-home continuity and a paper fallback for phone-free nights; indirect |
| Trust ×2 | 4 | A teacher's or nurse's recommendation is a strong trust signal (I15) |
| Differentiation ×2 | 5 | No competitor has a classroom or curriculum link in Croatian |
| Offline/privacy ×2 | 4 | Fine for the printables; classroom mode needs a spec exception |
| Effort ×1 | 3 | M |
| Evidence ×1 | 4 | [14], [17], [11], [10] in the brief |
| **Total** | **42 / 55** | |

---

## 10. Provjerite sami: privacy you can verify

*Credited to: parent 6 (dokaz privatnosti), strategist 2 (provjerite sami), strategist 11 (open
evidence page), parent 14 ("zauvijek besplatno" promise).*

**Pitch.** Don't ask parents to trust the privacy claim: show them in 20 seconds that Brushy can't go
online, and keep the claim true with a build check.

**Problem and evidence.** Sonicare, Playbrush and Magik link identity data and use it for marketing
[41][49][51]. Most child-directed Android apps leak data through SDKs [22]. Croatia's
digital-consent age is 16 [20]. Brushy collects nothing, but the only evidence is a text list deep
in the panel (I7: "a trust asset that is currently invisible").

**How it works.**
- *One onboarding card* after the PIN: three icons (bez interneta, bez računa, bez oglasa) and a
  "Provjerite sami" button. **Red-team correction:** `INTERNET` is a normal install-time permission,
  and Android's app-info Permissions screen doesn't list it on most versions, so "it isn't on the list"
  proves nothing to a parent. The verifiable things are the app's **mobile data usage of 0 B** in
  app-info, and the Play listing's permission details, which show no "full network access". The card
  points there. Check the wording on several phones and OEM skins.
- *A panel page* in Privatnost: the app's own declared permissions read at runtime and listed in plain
  Croatian, plus the "zauvijek besplatno" promise (no ads, no in-app purchases, progress never
  removed).
- *A CI check* that fails the build if the merged manifest gains `INTERNET`, so the promise survives
  future libraries.
- *Later:* an F-Droid listing with reproducible builds, which requires public source.

**Why it wins.** Privacy is the brief's main differentiator, and this makes it something a parent
experiences in the first minute. The CI check is the most valuable 20 lines in the list: it stops
the product from ever quietly breaking its core promise.

**Effort.** S for the card, the panel page and the CI test. M for an F-Droid release.

**Dependencies.** S9 (the Privatnost section), S13 (the first-run flow where the card sits).

**Owner decisions.** Whether to publish the source (required for F-Droid). Whether to commit
publicly to "zauvijek besplatno" (it rules out a later paid tier unless it is worded as "no
subscription, nothing taken away").

**Risks and mitigation.**
- *Parents skip onboarding cards.* One card, no input, and the same page reachable from Privatnost
  and the store listing.
- *An overclaim on some phone ("you'll see...") that the parent can't reproduce.* Test the path on 3
  or more devices; fall back to the 0 B data-usage wording.
- *One more step before the child brushes.* It sits on the parent's side of the handoff (S13), not
  the child's.

| Criterion | Score | Reason |
|---|---|---|
| Value ×3 | 1 | Was 2. No effect at the sink; it matters for adoption only |
| Trust ×2 | 5 | The single strongest trust signal available |
| Differentiation ×2 | 5 | Brand ecosystems can't claim this without dropping their data model |
| Offline/privacy ×2 | 5 | It *is* the principle, enforced in CI |
| Effort ×1 | 5 | S (the F-Droid part is extra) |
| Evidence ×1 | 4 | [22][41][49][51][20] in the brief |
| **Total** | **42 / 55** | Was 45. Ranked last of the ties because value is weighted ×3, but it is the cheapest; build it early |

---

## Build order the director would actually use

The ranking is by value; the sequence is by cost and dependencies:
1. **Now (S, no structural dependencies):** idea 1 (spit line), idea 10's CI manifest check and
   card, idea 5's pasta check.
2. **With S2/S7:** idea 2 (audio).
3. **With S4/S9:** ideas 4, 5 (full card), 7.
4. **With S5:** ideas 8 and 3 (the arc is the biggest build; start the art early, ship 2 stops first).
5. **With the school pitch:** idea 9's printables and curriculum map; classroom mode only after the
   owner decision.
6. **Pilot first:** idea 6 with 5–10 families before building the timer weighting.

---

## Appendix: runners-up and dropped ideas

| Rank | Idea (credited to) | Score | Why it didn't make the top 10 |
|---|---|---|---|
| 11 | Napad kiseline: sugar frequency in Laboratorij (dentist 5, dentist 9 water week, teacher 9 diet diary) | 41 | Good grade 3 fit, but diet rather than brushing; a kid drags foods once and is done; the Stephan-curve source was not verified; needs an eating-disorder-safe review |
| 12 | Večer i jutro: night-sky collection + riddle tonight, answer in the morning (child 1, 3; child 11 smile shine) | 40 | Targets the right slots, but it is another collection layer on top of S5 and idea 3; the riddle needs 120+ good items. The riddle part (S) is worth stealing for the S2 bedtime screen |
| 13 | Mirni sati: screen-time receipt + evening lock (parent 4) | 40 | S2 already ends the evening session; the lock will cause fights over a quiz, and a usage counter looks like tracking. Keep the "Brushy danas: 4 min" line in S4 |
| 14 | Obiteljska nagrada: a real-world family reward (parent 9) | 38 | Cheap (S) but undifferentiated; risks extrinsic over-reward |
| 15 | Home-screen widget (parent 2, strategist 8; NFC mirror sticker, strategist 9) | 37 | Helps with forgetting, but OEM throttling, a streak on the home screen adds pressure, and S1 plus the notification cover most of it. NFC: novelty hardware |
| 16 | Brush with me / family brushing (child 9, strategist 13) | 37 | Supervision is a real need (I2), but the visual-only version is weak and the tallied version touches the one-profile rule |
| 17 | Vikend i praznici + bundled seasonal events (teacher 5, strategist 10) | 36 | Fold into S8's task pool as content, not a feature; the holiday calendar goes stale |
| 18 | Pečat: daily picture stamp for the class poster (teacher 4) | 36 | Clever, but an honour system that can shame children without a phone; revisit with a school partner |
| 19 | Multiple child profiles / hand-me-down Brushy (parent 11, strategist 12) | 33 | **Owner decision:** breaks "one child profile per device". Real need on shared tablets; large build |
| 20 | Izazovi za velike + interdental starter (child 14, dentist 15) | 32 | Belongs inside S10 (Pro mode); flossing evidence in children is weak (Cochrane review not verified) |
| 21 | Research mode / parent outcome self-audit (strategist 6, dentist 13; teacher 12 class survey) | 29 | Needs ethics approval first and exports data; belongs in the RCT plan, not the product |
| 22 | Kome pripada mobitel (parent 7), Razred instead of birth year (teacher 7), bedtime checklist (parent 12), Mrljići bestiary (child 15) | 25–32 | Small, overlapping S13 or §2.3, or scope creep |
| — | Partner endorsement slot, institutional licence, packaging codes (strategist 5, 14, 15) | n/a | Business model, not features. The sustainability stance (free, no IAP, institution-funded) supports ideas 4, 9 and 10 |
| Disqualified | Ogledalo camera mirror (dentist 11), recorded parent voice message (parent 13) | — | **Hard fail on privacy fit**: a camera or microphone permission in a children's app breaks the "nothing to verify" promise of idea 10 |
| Dropped | Grickalice snack counter (dentist 12) | — | Logging a child's real eating is a food-anxiety risk; idea 11's lesson covers it without logging |
