# Brushy feature ideas: the product strategist

Perspective: market position, differentiation from the brand ecosystems, sustainability without ads
or data, retention past weeks 4–8, offline progress transfer, and visible privacy. Insight numbers
(I1–I20) refer to "Insights for ideation" in `MARKET_BRIEF.md`; [n] are its references. Ideas that the
backlog or `docs/design/UX_STRUCTURE_AUDIT.md` already cover (Danas card S1, bedtime ending S2,
parent report S4, Moj Brushy S5, Pro mode S10, daily quiz S11, picture Lab S12, Kako pomoći S15,
the Zubi Score formula) are not repeated; where an idea builds on one, it says so.

## The strategic frame in one paragraph

Brushy cannot out-spend Oral-B, Philips or Disney, and it shouldn't try. Its defensible position is
the one none of them can copy without breaking their business model: **Croatian, brush-agnostic,
provably private, clinically honest, and backed by public-health institutions rather than a
brand**. Each feature below either makes that position visible (privacy, evidence), extends it into
a channel competitors can't reach (schools, nurses, dentists, HZJZ), or fixes the one structural
weakness of being offline (progress lost with the phone, retention with no live content).

## Divergent list (15)

1. **Brushy prijenos** — offline progress transfer to a new phone (OS device-to-device transfer +
   encrypted export file + QR fallback). I8.
2. **"Provjerite sami"** — privacy made visible and verifiable: setup card, a panel page that shows
   the app's real permissions, and an F-Droid listing with reproducible builds. I7.
3. **The 90-day arc** — a planned second act at week 5 and a graduation ("Diploma") around day
   66–90, after which the app deliberately fades into a light maintenance mode. I4, I5.
4. **School and nurse kit** — phone-free printable materials (66-day paper calendar, classroom
   poster, QR handout) plus a teacher projector mode, as the "home half" of supervised brushing. I11, I12.
5. **Partner endorsement slot** — a build-time content pack that shows "Preporučuje: [zavod / dental
   faculty]" and the partner's clinical reviewer, so institutions can fund and co-brand Brushy. I15, I20.
6. **Research mode** — opt-in, parent-controlled, on-device outcome summary exported as an anonymous
   file for a study, with no network. I16.
7. **Dentist bridge** — a 6-month check-up reminder, a non-scary visit story, and a one-screen
   "Za stomatologa" summary aligned with Zubna putovnica milestones. I14, I15.
8. **Home-screen widget** — Brushy's face plus today's morning/evening status; one tap to the timer.
   Retention without notifications. I1.
9. **NFC mirror sticker** (bold) — a cheap NFC tag stuck on the bathroom mirror; tapping the phone
   starts the timer. NFC is local radio, no network. Lowest-friction start. I1.
10. **Bundled seasonal events** (bold) — date-triggered content shipped inside the APK (school start
    in September, Advent, Easter-egg sugar week, summer holidays "bez rutine"). Live-ops feel with no
    server. I4.
11. **Open evidence page** — an in-app "Na čemu se temelji" listing every health claim with its
    source, plus public source code. I16, I7.
12. **Hand-me-down Brushy** (bold) — when a child graduates, the parent can "pass Brushy on" to a
    younger sibling: a fresh profile with a legacy badge from the older child. I18, I4.
13. **Family challenge on one device** — a second, light "sudionik" (parent or sibling) whose
    brushings are tallied together for a weekly family goal, without breaking the one-profile model. I18.
14. **Institutional licence, free to families** — the sustainability model: no IAP, no subscription;
    public bodies, faculties and EU health/digital grants fund development and content packs. I17, I20.
15. **"Pasta check" packaging tie-in** (bold) — partner with a Croatian pharmacy chain or the
    Zubna putovnica programme to print a Brushy QR/code on a 1450 ppm children's toothpaste leaflet;
    the code unlocks a cosmetic offline (codes validated by a local checksum, no server). I15, I10.

## Best 6

### 1. Brushy prijenos (offline progress transfer)

**Pitch.** A new phone never costs a child their Brushy, and no cloud is ever involved.

**User problem (I8).** Competitors' worst reviews are about lost progress: Disney stickers removed
after updates, a Colgate Magik "entire account has been deleted", resets after reinstall
[39][51][54]. Brushy has the opposite weakness: `data_extraction_rules.xml` currently excludes
*everything* from both cloud backup and device transfer, so a phone upgrade silently wipes the
mascot, the streak and every Zubić. For a 66-day habit plan, that is a real churn point.

**How it works.** Three layers, cheapest first.
1. Allow Android's own **device-to-device transfer** (cable or local Wi-Fi in the new-phone setup
   wizard, Android 12+) in `data_extraction_rules.xml`, while keeping cloud backup fully excluded.
   The data goes phone to phone and never to Google.
2. In the parent panel (behind the PIN): **"Spremi kopiju"** writes a small encrypted file through
   the Storage Access Framework (the parent chooses where, e.g. a USB stick or the new phone over
   cable). The key is derived from the parent PIN; **"Vrati kopiju"** on the new phone's Welcome
   screen restores it. Restore validates and recomputes the streak from session history (the spec
   already makes history the source of truth).
3. Fallback for two phones in the same room: an animated sequence of QR codes on the old phone,
   scanned by the new one. This needs a camera permission only on the receiving side and only
   during import (optional; drop it if the permission story hurts the privacy pitch).

**Why it improves market position.** It turns the offline app's biggest liability into a selling
point: "Napredak ostaje s djetetom, ne s našim serverom." It is the only brushing app that keeps
progress without an account, which is a direct answer to the competitors' top complaint.

**Effort.** M for layers 1–2 (rules change, serialise Room + DataStore, AES-GCM with a PBKDF2 key,
import validation, tests for version migration). L if the QR layer is added.

**Risks.** Children's data in a file the parent moves around: it must be encrypted and the panel
must say so plainly. The PIN is only 4 digits, so the key derivation must be slow and the file
should say it's protected by the PIN, not "secure". Schema versioning: every future Room migration
must also migrate old export files. D2D transfer changes a privacy decision recorded in the
manifest comment, so the owner must approve it and `PRODUCT_SPEC.md` §11 ("Spremljeni podaci") must
be updated to mention it.

### 2. "Provjerite sami" (verifiable privacy)

**Pitch.** Don't ask parents to trust the privacy claim; show them how to check it in 10 seconds.

**User problem (I7).** Sonicare, Playbrush and Magik link identity data and use it for marketing
[41][49][51]; most child-directed Android apps leak through SDKs [22]. Brushy collects nothing, but
the only evidence is a text list in the parent panel. The brief calls this "a trust asset that is
currently invisible".

**How it works.** (a) One card at the end of onboarding: "Brushy nema pristup internetu. Nema
računa, oglasa ni praćenja." with three icons. (b) A "Provjerite sami" page in the panel's
Privatnost section (audit S9) that reads the app's own granted permissions at runtime and lists
them in plain Croatian, showing that INTERNET is absent, with a button that opens Android's app-info
screen so the parent sees the same thing from the OS. (c) Outside the app: publish on F-Droid with
reproducible builds, whose listing has no "anti-features", and fill in Play's Data safety form as
"No data collected / No data shared". The page links (as text, not a live link) to both.

**Why it improves market position.** Privacy becomes a demonstrable feature instead of a slogan,
which is exactly what brand ecosystems can't match without dropping their marketing data. It also
feeds the pitch decks (backlog item 3) and the institutional channel: a school or HZJZ can
recommend an app with no consent paperwork, because there is no processing to consent to
(Croatia's digital consent age is 16 [20]).

**Effort.** S for (a) and (b). M for an F-Droid release with reproducible builds (build hygiene,
no proprietary dependencies).

**Risks.** The claim must stay true forever: any future library that adds a network call breaks the
promise publicly. Add a CI check that fails if the merged manifest contains INTERNET. F-Droid
requires the source to be public, which is an owner decision.

### 3. The 90-day arc: second act and graduation

**Pitch.** Brushy is designed to be needed less: a new chapter at week 5, a diploma at day 66, then
a calm maintenance mode.

**User problem (I4, I5, I9).** Gamification fades after 4–8 weeks [26][56] and Brush Up's gains
vanished a year later [27]; habits need about 66 days [25]. Brushy's current economy runs out of
novelty around L5–L6, and nothing is designed for after the Golden Brushy at day 66. The audit's
"Moj Brushy" (S5) makes progress visible but doesn't add a second act or an ending.

**How it works.** All content is bundled; progression is date- and streak-driven.
- **Weeks 1–4, "Učenje":** the current app.
- **Week 5 (≈ day 30, when novelty drops), "Drugi čin":** a new world unlocks: e.g. a "Brushy
  ekspedicija" map where each completed evening brushing moves Brushy one step through a short
  illustrated story (6–8 chapters to day 66), plus a new store row. The evening session is the one
  that advances the story, aimed squarely at the 37% tiredness barrier (I1).
- **Day 66, "Diploma":** the Golden Brushy plus a printable/shareable-as-image certificate (generated
  locally, saved through the share sheet by the parent).
- **After graduation, "Čuvar osmijeha" mode:** daily streak pressure is replaced by a weekly
  "how many evenings did you brush?" check, reminders soften to evening-only, and the parent gets a
  suggestion to switch reminders off after another 30 days. Missing days never revert anything (I5, I9).

**Why it improves market position.** Every competitor optimises for endless engagement; Brushy
would be the only one designed to fade itself out, which is the evidence-based behaviour-change
design and a strong line for dentists, schools and the planned RCT. It also gives a clear,
measurable endpoint ("diploma at 66 days") that institutions can cite.

**Effort.** L (story content and art, new progression state, mode switch in reminders and
streak UI, economy check, copy through hr-copy-editor and hr-lektor).

**Risks.** Art and writing cost is the real bottleneck. A fade mode may look like "the app stopped
working" to children unless the transition is celebrated. Must not break the streak spec (§4); the
maintenance mode changes only what is *shown and rewarded*, not the stored history.

### 4. School and nurse kit ("kućna polovica" of supervised brushing)

**Pitch.** A phone-free classroom pack that sends the grade 1 brushing lesson home to Brushy.

**User problem (I11, I12, I15).** Grade 1 must teach "Pravilno pranje zuba po modelu" [14], phones
are banned in many schools [17], and the supervised-brushing programme covers school days only [11].
Teachers and school-medicine nurses have reach and authority but nothing to hand out for the
evening slot.

**How it works.** A downloadable-from-the-repo (or printed) pack, not an app feature at first:
a 66-day paper calendar that mirrors the in-app week strip, an A3 quadrant poster using the same
order and art as the timer (GD → GL → DD → DL), a one-page parent letter in Croatian explaining
"bez interneta, bez računa", and a QR to the store listing. In the app, a hidden **"Projektor"
mode** (reachable from the parent panel) runs the timer full-screen with large quadrant visuals and
no child data, so a teacher can demo on the class projector or a single tablet. Lesson notes map
the Lab and quizzes to grade 3 "Skrivene kalorije" / "Voda – najzdravije piće" and grade 4 "higijena
usne šupljine" outcomes.

**Why it improves market position.** It opens the one channel no brand competitor can enter: a
public school will not hand out an Oral-B or Philips app that needs a €100 brush and a marketing
account. It ties Brushy to an existing national programme (HZJZ standard [10]) and creates the
institutional relationship that funds the project (idea 14) and endorses it (I15).

**Effort.** M (print design reusing existing art; projector mode is a small variant of the timer
screen with no persistence).

**Risks.** Schools need a contact person and approval; the kit is useless without the outreach the
owner plans in the pitch decks. Health content in the kit needs a dental reviewer. The projector
mode must not write sessions, to keep the child's data clean.

### 5. Research mode (on-device outcomes, exported by the parent)

**Pitch.** Brushy measures whether it works, without collecting anything.

**User problem (I16, I20).** Competitors publish marketing figures ("90% brush longer") [39][41];
the Brush DJ RCT found no change in frequency [29]. The thesis plans an RCT (§9.5), but an app with
no network has no way to deliver study data. Professionals and funders will only back Brushy if it
can show outcomes.

**How it works.** Off by default. A study coordinator gives the parent a short study code; the
parent enters it in the panel and consents on-screen. Brushy then computes, entirely on the device,
an aggregate summary: weekly counts of completed morning/evening sessions, completion rate,
abandoned-session rate, mean session duration, quiz knowledge scores before and after — no name, no
birth year (only an age band), no timestamps finer than a week. The parent exports it as a small
file through the share sheet (or shows it as a QR the researcher scans) and can view exactly what is
in it before sending. A "Završi sudjelovanje" button deletes the study state.

**Why it improves market position.** It makes Brushy the honest, research-grade app in a category
of marketing claims, and it is the asset that unlocks university, HZJZ and EU health-research
funding. It also keeps the privacy line intact, because the parent is the only transport.

**Effort.** M (aggregate queries mostly exist for the parent report S4; add an export format, a
consent screen and a preview).

**Risks.** Research ethics approval and the consent wording are outside the app and must come
first. Re-identification risk in small samples: keep the summary coarse. It must never become a
general "share data" feature; scope it to study codes only.

### 6. Dentist bridge ("Zubna putovnica" companion)

**Pitch.** Brushy prepares the child for the check-up and gives the dentist a 10-second summary
on the parent's screen.

**User problem (I14, I15).** 41% of children think you see the dentist only when it hurts [T];
first exams are rare and care is two-thirds treatment [8]. Parents trust a dentist's
recommendation more than a brand [39], but Croatian dentists have nothing to look at or hand out.

**How it works.** (a) The parent sets "Sljedeći pregled" in the panel; Brushy reminds the parent
two weeks before and on the day (local notifications), and the child gets a short, friendly "Brushy
ide zubaru" story and quiz level in the week before (bundled content, positive framing, no
drills or needles). (b) A **"Za stomatologa"** screen in the panel, separate from the audit's weekly
report (S4): last 30 days in one card — evenings brushed, average duration, longest streak, any
long gaps — designed to be shown across the chair, no export needed. (c) A one-page leaflet with a
QR and the privacy line for dental offices (shares design with idea 4).

**Why it improves market position.** It recruits dentists as the distribution channel and gives
them a reason to recommend Brushy specifically (an objective summary instead of the child's
self-report, which the thesis shows is inflated: 88% claim they brush every tooth). It aligns with
the national Zubna putovnica milestones (grade 1 and grade 6) [7], which helps the institutional
pitch.

**Effort.** S–M (one date setting and two notifications, one story and quiz level, one summary
screen reusing S4's queries).

**Risks.** The summary must be honest about what it measures (timer completion, not plaque
removal), or dentists will dismiss it. Visit-story content needs a paediatric-dentist reviewer so it
doesn't create anxiety.

## Sustainability note (applies to all six)

Idea 14 is the model the six support: **free for families, no IAP, no subscription; funded by
institutions** (dental faculties, HZJZ and county public-health institutes, school-medicine
services, EU health and digital-education grants). Ideas 2, 4, 5 and 6 are the assets those
funders need to see: provable privacy, a school channel, outcome evidence and professional
endorsement. If a paid tier is ever needed, the brief points to a one-off "family" purchase for
optional content (I17), never a subscription and never anything that removes progress.
