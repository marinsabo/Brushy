# Brushy feature ideas: the primary-school teacher and school nurse

Persona: a grade 1–4 class teacher (*učiteljica razredne nastave*) who must deliver the
health-education outcomes in *sat razrednika*, in a school that bans pupils' phones, working with
the school-medicine nurse who runs Zubna putovnica check-ups and, in some schools, supervised
brushing. What they need from Brushy: something they can **show** in class without pupils'
phones, something they can **send home** on paper, and a reason to trust it enough to recommend.
None of it may need a network, an account or tracking.

Sources: `MARKET_BRIEF.md` insights (cited as I-n), `PRODUCT_SPEC.md`, `BACKLOG.md`,
`docs/design/UX_STRUCTURE_AUDIT.md` (cited as S-n).

Already planned and therefore not proposed: pitch decks for schools (backlog 3), the food-score
formula (backlog 4), the parent weekly report (S4), age-adaptive "Pro" mode (S10), Laboratorij by
picture category (S12), "Kako pomoći" for parents (S15).

---

## Diverge: 15 ideas

1. **Školski način (classroom mode).** A teacher-only mode with no child profile: a big-screen
   2-minute quadrant timer and technique demo for a projector or one teacher tablet. (I-11, I-12)
2. **Kartica za doma.** The parent panel prints a monthly paper brushing chart and a one-page
   parent letter through Android's own print service, offline. (I-11, I-7)
3. **Curriculum-tagged quiz chapters + "Za učitelje" sheet.** Tag chapters by grade outcome
   (grade 1 "pranje po modelu", grade 3 "skrivene kalorije" and water, grade 4 oral hygiene) and
   ship a one-page teacher map. (I-11, I-13)
4. **Pečat (bold).** An offline "stamp" the app shows after a completed evening session: a daily
   picture code the child can draw on a class poster. The teacher checks it against a printed key.
   It proves nothing cryptographically but makes the home habit visible at school without any
   data leaving the phone. (I-12, I-2)
5. **Vikend i praznici.** Weekend and school-holiday missions, because supervised brushing in
   school covers school days only. (I-12, I-4)
6. **Recept za Brushy (nurse kit).** A printable "prescription" slip plus QR to the store listing
   that nurses hand out at the Zubna putovnica check-up, with a privacy promise on the back. (I-15,
   I-7, I-14)
7. **Razred instead of birth year.** Let the parent pick the school grade (1–5) as the age
   driver, since teachers and parents talk in grades. (I-19)
8. **HZJZ supervised-brushing steps in the timer.** Pea-sized 1450 ppm paste, 2 minutes, spit
   don't rinse: the same three rules the child hears at school, as the closing step. (I-12, I-10)
9. **Dnevnik prehrane (grade 4).** A local, 3-day food and drink diary in Laboratorij that
   produces a printable sheet for the grade 4 "voditi dnevnik prehrane" outcome. (I-13)
10. **Razredni izazov (bold).** A 66-day class challenge run on paper: the teacher prints one
    poster, children add stickers; the app has a matching "class challenge" badge the parent
    switches on, with no link between devices. (I-4, I-18)
11. **Teacher content pack by code (bold).** The teacher reads out a short code; the parent enters
    it and the app unlocks a bundled seasonal task set or a cosmetic ("školska kapa"). All content
    is already in the APK; the code only selects it. (I-12, I-18)
12. **Anonymous class survey on the teacher tablet (bold).** An HU-DBI-lite questionnaire that
    pupils fill in on one teacher device, aggregated locally and exported as CSV for the thesis
    RCT. (I-16) Needs ethics approval and research consent; dropped from the top 6.
13. **Model-demo animation.** A looped, narrated animation of the brushing technique on a tooth
    model, usable in class and as the in-app "how to" before the first session. (I-10, I-11)
14. **Brushing after lunch in produženi boravak.** A "midday" optional slot for children in
    after-school care, matching the integrated outcome "prati zube nakon obroka". (I-11)
15. **Sticker-sheet export of the Zubići wardrobe.** Print Brushy's owned cosmetics as a sticker
    sheet the child brings to class. Fun but weak on evidence; dropped.

---

## Converge: the best 6

### 1. Školski način (classroom mode)

**Pitch:** One teacher tablet or a projector becomes a class-wide brushing coach, no pupil phones
involved.

**User problem:** The grade 1 outcome is "pravilno pranje zuba po modelu", but phones are banned
in many primary schools, so the teacher has nothing interactive to show (I-11). Schools in the
supervised-brushing programme need a 2-minute timer with the HZJZ rules for a whole group
(I-12; HZJZ standard [10], 351 seven-year-olds in the pilot [11]).

**How it works:** A third choice on the Welcome screen, "Ja sam učitelj/ica", or a hidden entry
from the parent panel, opens a profile-free mode: large quadrant timer, the existing mouth art,
an optional music beat, and the HZJZ closing step ("pljuni, ne ispiri"). It stores nothing
(no ledger, no streak, no sessions), so there is no pupil data on the device at all. It works with
the tablet's screen mirrored to a classroom projector via cable or HDMI, which needs no network
permission in the app. A "Pokaži model" button plays the technique demo (idea 13) in a loop.

**Market position:** No competitor has a classroom format; every one assumes one child and one
device. This is the bridge that puts Brushy in front of 20–25 families per class at once, in
Croatian, in the exact age band of the national programme. It also makes the school pitch deck
(backlog 3) demonstrable instead of theoretical.

**Effort:** M (reuses the timer engine and art; new layout for landscape or large screens, which
the portrait lock currently forbids, so it needs a spec decision).

**Risks:** The spec says "one child profile per device" and "portrait only"; this mode needs an
explicit exception. Teachers may not have a tablet; the fallback is the printed kit (ideas 2
and 6). Must not leak child UI elements such as coins that make no sense for a class.

### 2. Kartica za doma (printable chart and parent letter)

**Pitch:** The app prints the paper version of itself, so school and home use the same chart.

**User problem:** The school route is "paper and projector, not pupils' phones" (I-11). Parents
don't know Brushy is private (I-7), and teachers need something they can staple into a notebook.

**How it works:** In the parent panel, "Ispiši" generates two PDFs on the device with
`PdfDocument` and hands them to Android's `PrintManager` or the share sheet (no network
permission; the user chooses the printer or where to save). Sheet one: a monthly morning/evening
chart with Brushy and the week's tasks, which also works for children without the app. Sheet two:
a one-page Croatian letter for parents ("Bez interneta, bez računa, bez oglasa", how to set up,
what is stored). The teacher can also get both as static PDFs from the project's materials, so the
kit works before any family installs the app.

**Market position:** Turns the paper sticker chart, Brushy's most common real substitute (table
row 13), into a funnel instead of a competitor. Gives teachers and nurses a ready, Croatian
hand-out, which no competitor has.

**Effort:** M (PDF layout in code, two templates, copy through hr-copy-editor and hr-lektor).

**Risks:** Printing from Android is clunky on some phones; the static PDF route covers it. The
chart must not duplicate the S4 parent report; keep it a blank paper chart, not a data export.

### 3. Curriculum map: grade-tagged chapters and a "Za učitelje" sheet

**Pitch:** Every quiz chapter says which curriculum outcome it supports, so a teacher can assign
it as homework with a clear conscience.

**User problem:** Laboratorij and the quizzes already match grade 3 "Skrivene kalorije" and
"Voda – najzdravije piće" and the grade 4 oral-hygiene outcome almost one-to-one, but nobody can
see that (I-11, I-13; Kurikulum zdravstvenog odgoja [14], *Zdravlje* [16]). Children's gaps are on
fruit, juice, milk and bread, and on sugar timing (I-13).

**How it works:** Add an optional `curriculum` field to chapters in `quiz.json` (for example
`"1. razred – Osobna higijena"`) and show it in small type on the parent side only. Add or
reorder one chapter per outcome: technique (grade 1), water and hidden sugar (grade 3), oral
hygiene and check-ups (grade 4). Ship a one-page "Za učitelje" PDF mapping chapters to outcomes
and suggesting a 10-minute *sat razrednika* activity for each, including the Laboratorij
quick-search as a class game on the projector.

**Market position:** "Aligned with the Croatian health-education curriculum" is a claim no
competitor can make, and it is the reason a teacher recommends one app over another. It feeds the
schools pitch deck with a concrete table.

**Effort:** S–M (content field plus validator update; new questions need the copy and lektor
pass; the PDF is a document, not code).

**Risks:** The claim must be accurate per outcome, so a teacher should review the mapping. The
curriculum gets revised; keep the tag text in content, not code.

### 4. Pečat: an offline stamp that brings the home habit to school (bold)

**Pitch:** After an evening session the child gets a picture stamp to draw on the class poster;
no data ever leaves the phone.

**User problem:** The supervised-brushing pilot works in school (only 1.5% refused) but stops at
the school gate; nurses and teachers have nothing for evenings and weekends (I-12). Parents need
a cheap check of the evening slot (I-2), and about a third of children respond to social
motivation (I-18).

**How it works:** On the TimerEnd screen of the first evening session, Brushy shows the day's
stamp: one of about 12 simple pictures (star, moon, apple) chosen deterministically from the
date, the same on every device. The child copies it next to their name on the class poster the
next morning. The teacher's printed key (from the "Za učitelje" PDF, idea 3) lists the stamp for
each date, so a matching picture means "brushed with Brushy last night". It is honest about
being an honour system: the app says nothing about verification, and children without the app
can draw the paper chart's symbol instead, so nobody is excluded.

**Market position:** It gives Brushy the social and school link that competitors build with
accounts and cloud dashboards, using nothing but a date and a picture. It is a talking point for
the privacy pitch: "we connect home and school without a single byte of data".

**Effort:** S–M (deterministic picker, one TimerEnd element, 12 icons, the printed key).

**Risks:** Pupils without a phone at home could feel left out; the paper-chart alternative and
the teacher's framing must handle it. A public class poster can shame non-brushers; the
teacher guide should recommend counting class totals, not ranking names (I-5, ICO nudge
guidance [36]). Easy to cheat, which is fine as long as nobody claims otherwise.

### 5. Vikend i praznici (the home half on non-school days)

**Pitch:** When school brushing pauses, Brushy steps up with weekend and holiday missions.

**User problem:** School programmes cover school days only (I-12), and habits fade over the 4–8
week novelty window, with summer holiday the longest gap of all (I-4). Missed days are where
streaks break.

**How it works:** Weekly tasks get two new pool entries that only appear in weeks containing a
public holiday or in school-holiday weeks (Croatian calendar bundled as static data, updated with
app releases): "Vikend-misija: subota i nedjelja, ujutro i navečer" and "Praznička straža".
Sunday's existing treasure chest becomes the visible weekend goal. No school data is needed; the
calendar is national.

**Market position:** Positions Brushy explicitly as the complement to HZJZ's programme rather
than a rival, which is the message nurses and school doctors need to hear before recommending
it.

**Effort:** S (two tasks, a bundled date list, task-selection rule; ties in with S8, which already
wants a brushing task every week).

**Risks:** School holiday dates differ by region in some years (winter break); use the national
dates and keep the copy generic. A stale calendar after a few years needs a fallback to ordinary
weeks.

### 6. Recept za Brushy (the nurse and dentist hand-out kit)

**Pitch:** A printable "prescription" slip that a school nurse hands out at the Zubna putovnica
check-up.

**User problem:** Parents trust health professionals more than brands, and no app carries
Croatian clinical endorsement; nurses need "something they can hand out (a QR code, a leaflet)"
(I-15). The grade 1 Zubna putovnica exam is exactly when 7-year-olds enter Brushy's band (I-14).
Parents can't see that Brushy is private until told (I-7).

**How it works:** A small, A6 printable slip in two versions (nurse and dentist): child's name and
the professional's signature written by hand, a QR to the Play Store listing, three setup steps,
and on the back the privacy promise in plain Croatian. In the app, the first-run AddChild screen
gets an optional "Preporučio/la: škola / zubar / liječnik" chip whose only effect is a friendly
line on the dashboard ("Tvoja medicinska sestra bi bila ponosna!"); it is stored locally and never
sent anywhere.

**Market position:** Builds the institutional channel the brief points to (HZJZ, school
medicine, dental faculties) at almost no cost, and creates the "dentist recommended" trust
signal that drives competitor reviews [39].

**Effort:** S (a printable document; the in-app chip is optional and tiny).

**Risks:** The QR points to a store page, which is the family's own network use, not the app's;
the app itself stays offline. Any implied endorsement by HZJZ or a named school needs their
written consent before it appears on the slip. Nurses must not be asked to collect anything back.

---

## Notes for the judge

- Ideas 1, 2, 3 and 6 form one coherent **school kit** (show, send home, map to curriculum, hand
  out). If only one is built, build 3 first: it is the cheapest and unlocks the teacher's reason
  to recommend.
- Idea 12 (class survey) is the best fit for the thesis RCT but was dropped because it collects
  pupil data and needs ethics approval; it belongs in the research plan, not the app.
