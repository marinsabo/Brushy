# Brushy feature ideas: the parent's perspective

Persona: a busy Croatian parent of a 7–11-year-old. It is 20:30, everyone is tired, and the parent
wants the teeth brushed properly without a fight, without the phone turning into another hour of
screen time, without paying a subscription, and without handing the child's data to a brand.

Inputs: `docs/research/market/MARKET_BRIEF.md` ("Insights for ideation", cited as **I1–I20**),
`docs/PRODUCT_SPEC.md`, `docs/BACKLOG.md` and `docs/design/UX_STRUCTURE_AUDIT.md`. These ideas
deliberately avoid repeating what the structure audit already proposes: the Danas card (S1), the
calm bedtime ending and auto-close (S2), the weekly parent report (S4), the panel IA, the
notification warning and the forgot-PIN text (S9), and the "Kako pomoći" page with the optional
"Roditelj je provjerio ✓" tap (S15). Where an idea builds on one of these, it says so.

All ideas are on-device only: no network, no accounts, no ads, no analytics.

---

## Part 1: diverge (15 ideas)

Bold or unusual ideas are marked **[bold]**.

1. **Subotnji test bojanja (weekly plaque-disclosing check).** Once a week the parent and child chew
   a disclosing tablet (sold in Croatian pharmacies) after brushing. The app guides a 60-second
   "detective" look at each quadrant, the child taps where pink remains, and the next week's timer
   gives the weak quadrant extra time. Quality is checked by chemistry, not by nagging. (I2, I10)
   **[bold]**
2. **Home-screen widget "Danas ☀️ 🌙".** The parent sees on the phone's home screen whether today's
   evening brushing is done, without opening the app. One tap on the widget goes straight to the
   timer. (I1, I2)
3. **Prijenos na novi mobitel (offline backup file).** Export the whole progress to one
   PIN-encrypted file through the system file picker, and import it on the new phone. There is no
   cloud and no account. (I8)
4. **Mirni sati (screen-time receipt plus an evening lock).** The panel states plainly how many
   minutes the app was used today and this week. After a parent-set hour, only the timer is
   available; quiz, lab and shop are locked until morning. (I6)
5. **Plan od 66 dana and graduation to paper.** The parent sees where the child is on the habit
   curve and what to expect. After day 66 the app offers "Samostalni način": fewer reminders, less
   gamification, and a printable paper chart, so the app deliberately fades itself out. (I4, I5, I6)
   **[bold]**
6. **Dokaz privatnosti (verify it yourself) at setup.** One onboarding card: "Brushy nema pristup
   internetu. Provjerite sami:" with the exact Android path to the app's permissions, where no
   network permission appears. It turns an invisible trust asset into something the parent can
   check in 20 seconds. (I7)
7. **Kome pripada mobitel? (whose device is this).** One setup question: the parent's phone, a
   shared family tablet, or the child's own phone. It changes the notification wording (to the
   parent: "Vrijeme je da Mia opere zube"; to the child: Brushy's voice) and adds a "predaj
   mobitel Miji" hand-off on the parent's phone. (I1; brief §1 device access)
8. **Zubni kalendar: dentist check-up and brush-change reminders.** The parent records the last
   check-up; the app reminds them every 6 months and nudges a new brush every 3 months. The child
   gets a brave-visit badge after a check-up. (I14; Brush DJ has this [37])
9. **Obiteljska nagrada (a real-world family reward).** The parent sets one offline reward in the
   panel ("10 večeri zaredom → ti biraš subotnji doručak"). The child sees progress towards it on
   the dashboard. The app suggests experiences, not toys or sweets. (I4, I9, I17)
10. **Izvještaj za stomatologa (dentist report).** A one-page local PDF of the last 4–8 weeks
    (sessions, evening ratio, average duration, disclosing-check results) to show at the
    check-up. It is shared only through an explicit Android share action by the parent. (I15, I16)
    **[bold]**
11. **Brushy za braću (up to 3 profiles on one family tablet).** Siblings share one device; each has
    a mascot and streak, and an optional "family evening" goal when everyone has brushed. This
    conflicts with the spec's one-profile rule and needs an owner decision. (I18) **[bold]**
12. **Večernja rutina (a short bedtime checklist).** The parent configures 3–4 steps (pidžama →
    zubi → knjiga → svjetlo), with brushing as the anchor. It is a free, offline Brili, but it
    risks scope creep. (I1; [62] behaviour management)
13. **Roditeljska glasovna poruka (a recorded parent "bravo").** The parent records a 5-second
    message that plays after the evening brushing, for nights when they work a shift or the child
    is at grandma's. It needs a microphone permission, with the audio stored only on the device.
    (I18, I3) **[bold]**
14. **"Zauvijek besplatno" promise.** An in-app statement in the panel and the store listing: no
    ads, no in-app purchases, no subscription, and progress never removed by updates. It is a
    trust feature, not code. (I17, I8)
15. **Pohvala za večeras (one specific praise line for the parent).** On the evening reminder the
    parent gets one concrete thing to praise ("5 večeri zaredom!"). It overlaps the S4 tip, so it
    is not pursued further.

---

## Part 2: the best 6

### 1. Subotnji test bojanja (weekly plaque-disclosing check)

- **Pitch:** once a week, a pink tablet shows what the brushing missed, and Brushy coaches that
  spot all next week.
- **User problem:** parents are told to supervise until age 7–8, but 97% of children brush alone,
  and 88% claim to reach every tooth, which observed-brushing studies contradict (**I2**). Most
  children use a manual brush, and camera or Bluetooth coaching fails (**I10**). The parent has no
  objective, non-nagging way to check quality.
- **How it works:** a parent-enabled weekly card ("Subota: detektivski test") opens a guided
  flow: brush, chew the tablet, look in the mirror. A 2×2 mouth diagram (the same quadrants as the
  timer) lets the child, with the parent, tap the quadrants that are still pink. The result is
  stored locally, and the next 7 days' timer gives that quadrant +10 s and a Brushy hint ("Ovaj
  tjedan pazimo na donje lijeve!"). The parent's report shows the trend of pink quadrants.
- **Market position:** no competitor offers sensor-free, objective quality feedback. Smart brushes
  try to and fail ([46][54]). It turns Brushy's offline limitation into a clinically familiar
  method that dentists and school nurses already use, and it is the only check that does not rely
  on the child's self-report.
- **Effort:** M (a weekly card, a quadrant picker, one table, timer weighting, report line).
- **Risks:** it needs a purchased consumable (cheap, but it is still friction) and has to be
  optional. The tablets stain lips and sinks, so the copy must warn. Dentist review is needed for
  the instructions (age, swallowing). The timer weighting must keep the total at 2 or 3 minutes.

### 2. Widget "Danas ☀️ 🌙" on the home screen

- **Pitch:** know whether the teeth are done without asking, and start brushing in one tap.
- **User problem:** forgetting (39%) and tiredness (37%) are the main barriers, so the evening
  path needs the least friction (**I1**). The parent wants a 10-second check without becoming the
  nagger (**I2**).
- **How it works:** a small Glance app widget shows today's two slots (empty, done, or the
  current slot due), updated locally when a session completes and at the slot boundaries.
  Tapping it opens the timer directly, the same deep link as the notification. It shows no names
  and no data beyond two icons and the streak, so it is safe on a shared lock screen or tablet.
- **Market position:** it puts the twice-a-day goal (S1) where the parent already looks, every
  time they unlock the phone. Competitors bury status behind accounts or dashboards. It
  strengthens daily return without any notification spam.
- **Effort:** M (Glance widget, a state flow from `BrushingRepository`, update triggers, tests).
- **Risks:** widget updates on some OEMs are throttled, so the state must be recomputed on each
  render, not only pushed. It reuses the S1 slot logic, so it should come after S1. The streak
  number on a home screen could add pressure, so it could show only the slots.

### 3. Prijenos na novi mobitel (offline, PIN-protected backup file)

- **Pitch:** a new phone does not erase 60 days of Brushy, and still no cloud.
- **User problem:** families churn when progress vanishes after updates, deleted accounts or
  reinstalls (**I8**; [39][51][54]). An offline app has no server to restore from, so a phone
  change today wipes the mascot, the Zubići and the streak.
- **How it works:** in the panel (Privatnost), "Spremi kopiju" writes one file through the Storage
  Access Framework (the system "save as" picker), encrypted with a key derived from the parent
  PIN. On a new install, the Welcome screen offers "Vrati kopiju", which asks for the file and the
  PIN, validates the schema version and restores Room and DataStore. Android Auto Backup stays
  disabled, because it would upload to Google Drive.
- **Market position:** it answers the most-cited churn reason in the category with a feature no
  account-based competitor can match in privacy terms. "Your child's progress belongs to you, as
  a file" is a strong parent message, and it keeps the "no account" promise intact.
- **Effort:** M (serialisation of the DB and settings, AES-GCM with a PBKDF2 key, schema
  versioning, import validation, tests for old versions and wrong PINs).
- **Risks:** a 4-digit PIN gives weak encryption against a determined attacker. The data is low
  sensitivity, but the copy must not overclaim. Schema migrations must stay import-compatible
  forever. The parent must actually save the file, so a gentle "zadnja kopija prije 90 dana"
  hint in the panel helps.

### 4. Mirni sati (a screen-time receipt plus an evening lock)

- **Pitch:** Brushy tells the parent exactly how much screen time it took, and after bedtime it
  only does teeth.
- **User problem:** Croatian children spend 5.5–8 h a day on screens and more than a quarter use
  devices at night (**I6**; [18]). A 2-minute app is good screen time, but parents will not assume
  that unless it is stated and enforced.
- **How it works:** the app measures foreground time locally (a resume/pause counter per day) and
  the parent's Pregled shows "Brushy danas: 4 min (pranje 4 min, kvizovi 0 min)" and the weekly
  average. A parent setting, "Nakon 20:30 samo pranje zubi", greys out the Kvizovi, Laboratorij
  and Trgovina tabs with a sleeping-Brushy message until 06:00. This complements S2 (close after
  the evening brushing) by also covering the child who opens the app at 21:30 for a quiz.
- **Market position:** it makes a provable claim no gamified competitor makes: "this app takes
  about 5 minutes a day, and none of them at night". It is a selling line for parents, schools
  and the Designed for Families listing, and it costs almost nothing.
- **Effort:** S–M (a lifecycle counter, one DataStore table, a panel line, a tab lock with a
  time setting).
- **Risks:** the lock must never block the timer, including late brushing after a party. The
  minute counter must not turn into a usage-tracking feature; keep only daily totals, kept
  locally for a limited period. The lock hour should follow the evening reminder time by default.

### 5. Plan od 66 dana and graduation to paper

- **Pitch:** Brushy is built to make itself unnecessary, and it tells the parent so.
- **User problem:** gamification fades after 4–8 weeks and its effect disappears once the app is
  gone; a habit takes about 66 days (**I4**). Streak pressure works against habit science (**I5**).
  Parents fear apps designed to be used forever (**I6**).
- **How it works:** the panel shows a simple 3-phase strip: "Tjedni 1–2: novost", "Tjedni 3–9:
  gradimo naviku", "Od 66. dana: navika" with where the child is now and one sentence of what to
  expect ("Oko 5. tjedna zanimanje često pada. To je normalno; Brushy tada donosi nove
  zadatke."). Once the 66-day Golden Brushy is earned, the parent is offered "Samostalni način":
  one evening reminder only, rewards kept but no new pressure, and a printable A4 monthly chart
  (a local PDF) for the fridge, so the habit can continue off-screen.
- **Market position:** this is the honest app. Every competitor optimises engagement; Brushy
  publishes an exit plan grounded in Lally et al. and the Brush Up fade. That is a strong story
  for parents and for the academic and health pitch decks (backlog item 3), and it ties the
  existing Golden Brushy milestone to a parent-visible goal.
- **Effort:** M (the phase strip and copy are S; the independent mode and the PDF chart are M).
- **Risks:** a fade-out conflicts with the second-act content the brief also recommends (I4), so
  the two must be sequenced: second act in weeks 4–6, graduation after 66 days. "Independent"
  must not mean "unsupervised" for 7-year-olds; the copy should keep the parent check. The paper
  chart needs a share or print intent, which is user-initiated and has no network permission.

### 6. Dokaz privatnosti (verify it yourself) at setup

- **Pitch:** don't trust us; check in 20 seconds that Brushy cannot go online.
- **User problem:** brand apps link identity data and use it for marketing, and Croatia's consent
  age is 16, but Brushy's "no account, no internet" asset is currently invisible (**I7**). Parents
  are told this only deep in the panel, in the "Spremljeni podaci" text.
- **How it works:** one onboarding card after PIN setup, before AddChild: three icons (bez
  interneta, bez računa, bez oglasa) and "Provjerite sami: Postavke → Aplikacije → Brushy →
  Dopuštenja. Internet se ne nalazi na popisu." with a button that opens the app's system
  info screen (`ACTION_APPLICATION_DETAILS_SETTINGS`, a local intent). The same card is linked
  from the Privatnost section (S9). A build-time test asserts that the merged manifest has no
  `INTERNET` permission, so the claim stays true.
- **Market position:** it converts the brief's main differentiator into a moment the parent
  experiences in the first minute, in Croatian, with no consent wall. No competitor can make this
  claim, and the test keeps it honest for every future release.
- **Effort:** S (one screen, strings, an intent, one manifest test).
- **Risks:** Android does not list INTERNET as a user-visible runtime permission on every version
  and OEM skin, so the exact path and wording must be checked on several phones; if needed, use
  "Mrežni pristup se ne spominje" or show the app's data-usage screen (0 B) instead. It adds one
  more onboarding step, so keep it to one card with no extra input.

---

## Not chosen, and why

- **Widget vs. Kome pripada mobitel (7):** useful, but much of its value is already reached by the
  widget and S13's hand-off. Worth revisiting if the phone test shows the app mostly lives on
  parents' phones.
- **Zubni kalendar (8):** high value and small effort, but it is closer to the dentist persona's
  territory; it is the strongest runner-up.
- **Izvještaj za stomatologa (10):** depends on S4 and idea 1 for its content; build it after them.
- **Brushy za braću (11):** breaks a binding spec rule; owner decision first.
- **Glasovna poruka (13):** a microphone permission in a children's app undercuts the privacy
  story more than the feature helps.
