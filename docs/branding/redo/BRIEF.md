# Brushy: agency brief (brand redo, checkpoint 1)

> **Superseded (2026-12-04) by `docs/branding/BRAND_FOUNDATION.md`.** Kept as history only; do not build from this file.

Status: 2026-12-03. Written before any concept exists. Concept teams read this file and
`INSIGHTS.md` and nothing from the rejected brand book. Owner picks the winning idea at checkpoint 3.

## 1. Why we are doing this

The first Brushy brand book and the six decks were rejected by the owner on 2026-12-03 as
boilerplate. They were written in one pass by one agent, went straight from guidelines to slides,
and could have carried any dental app's logo. They ignored what makes Brushy impossible to fake:
a 70-child survey with its numbers and its honest limits, a working offline app, a published
food-scoring formula, a 66-day habit design and a competitor field that is tied to brushes,
accounts and marketing data.

The benchmark is the owner's own Kravopis brand. Its name and metaphor (krava + pravopis: rules,
red-pen corrections) carried every touchpoint, the voice was sharp, and the marketing taught real
content. The lesson is how Kravopis was made, not what it looks like: a written brief, many
genuinely different options, hard tests (obvious after one explanation, natural to a local ear),
the owner choosing from finalists, and only then a brand book and content built from the winner.

Our job is to find one idea that could only belong to Brushy, then let it run through the name
set, voice, slogans, screens, the six decks and the store listing.

## 2. What Brushy is (facts, not slogans)

- A free, offline Croatian-language Android app for children aged 7 to 11 who already brush alone
  (97 % of 70 surveyed pupils, INSIGHTS N3). Kotlin and Jetpack Compose. Portrait. One child per device.
- Core loop: the child taps PERI, a timer guides 4 quadrants (or 8 zones in "Pro pranje"), Zubići
  are credited only when the whole session finishes, an evening ending says "Do jutra samo voda"
  and closes the app.
- Around it: a streak (Niz), weekly missions, 4 quiz chapters with 16 levels, Laboratorij with
  168 foods scored by the published Zubi Score formula, an evolving mascot over 8 levels, a shop,
  a trip across Croatia from day 28, a diploma and a Golden Brushy at 66 days, a PIN-protected
  parent panel with a dentist summary.
- Built from a survey the owner ran in January 2026 (n = 70, OŠ Mitnica, Vukovar), 2nd to 4th grade.
- The app has no internet permission, no account, no ads, no analytics. The promise "free, no ads,
  no in-app purchases" is permanent and may be used in the store listing and in every deck
  (owner, 2026-12-03).
- Providers: Kiara Lemac and Marin Sabo, Osijek.

## 3. The problem the brand has to solve

Children do not lack knowledge. 85 % name sweets and fizzy drinks as harmful, yet the reasons they
give for skipping a brush are forgetting (39 %) and tiredness (37 %). Nobody has to be convinced
that brushing matters; somebody has to be there at 20:30 when a tired child forgets. Existing
apps either need a branded brush, ask for an account and share data for marketing, or are English
and aimed at adults. Brushy must be remembered, trusted and chosen on the strength of what it is,
not of how friendly its mascot looks.

## 4. Audiences

For each: what they believe now, what they must believe after, and what proof they accept.

| Audience | Believes now | Must believe after | Accepts as proof |
|---|---|---|---|
| Children 7 to 11 | "Brushing is something grown-ups tell me to do; a brushing app is for little kids." | "This is mine, it is quick, it does not treat me like a baby, and something happens when I keep going." | The screen itself, a 2-minute demo, what they can earn and do, a joke that lands |
| Parents | "Free kids' apps spy, sell or nag; my child already brushes, I just can't check." | "It collects nothing, it ends in bed, it tells me what happened without me standing in the bathroom." | Zero data use, no account, the parent panel on screen, a specific bedtime ending |
| Schools and teachers | "Phones are banned; brushing is grade 1 content, done once." | "I can teach it phone-free and the habit continues at home." | A curriculum link, a printable, a classroom format that needs no device |
| Dentists and public health | "Apps are gimmicks with invented claims; children only come when it hurts." | "These people state what they have not proven, the content is checkable, and it supports the visit." | A published formula, sources, the dentist summary, the survey with its limits |
| Academia and funders | "A student app plus a convenience-sample survey." | "A documented design-from-evidence chain with an honest untested hypothesis and a clear next study." | Hypotheses H1 to H3 with verdicts, limitations (thesis 9.3, 9.4), the planned trial |
| Tech conferences and developers | "Privacy-first is a slogan; kids' apps leak through SDKs." | "A shipping app whose promise is enforced by the build, not by a policy page." | Merged-manifest evidence, a CI check, deterministic domain logic, no SDK that phones home |

Funders, the Play review and the press can be served from the same material; they are not separate decks.

## 5. What must be true after we are done

1. A stranger can say what Brushy is in one sentence and could not say it about any other app.
2. A Croatian child, parent and teacher can say the name and the idea aloud without cringing.
3. A grant reviewer reads the same idea and finds it traceable to the thesis.
4. Every claim in any asset is either a measured survey figure with "n = 70, one school", a cited
   public source, or a statement about how the app is built that can be checked in the build.
5. The idea shows up in the product (screen names, microcopy, rewards), not only on the poster.

## 6. Mandatories

- **Claims policy.** Efficacy is untested. Thesis hypothesis 3 (children using Brushy are more
  motivated and better educated) is explicitly not tested (thesis 9.3). No "proven", "clinically",
  "dentist-approved", no health outcome promised. Survey figures always carry "n = 70, one school"
  (OŠ Mitnica, Vukovar, January 2026, self-report). Do not use chart 16's "[25]", the "4 % of health
  apps" figure, or the 15-study count until verified (the old guidelines section 4 lists these).
- **Offline and private as a fact.** Say what the build does (no INTERNET permission, no
  ACCESS_NETWORK_STATE, no AD_ID, allowBackup off), not "we take privacy seriously".
  Note: Android's permission screen does not reliably show INTERNET, so the verifiable
  proof for a parent is 0 B of mobile data in the app info (TOP_10_FEATURES section 10).
- **Croatian first.** The primary language of the idea is Croatian. English follows from it, not the
  other way round. All Croatian copy goes through the hr-lektor check.
- **Free forever.** No ads, no in-app purchases: stated plainly, usable as a headline.
- **No mentors, no faculty logos, no university names as endorsement** anywhere in the app, decks or
  store listing (owner, 2026-12-03). The thesis may be cited as a source. Do not write "developed with
  the faculty of ..." or put anyone's authority behind the app.
- **No scaring or shaming a child.** No germs with fangs, no rotten teeth, no guilt from the mascot.
- **Children's data policy still binds the content:** one child per device, no sharing, no social feed.
- **Keep what is true of the old brand:** the logo (`docs/branding/logo-options/sparkle-tooth-pro/`),
  the store icon, the palette and Nunito, and the mascot Brushy with his 8 forms and Golden Brushy.
  Concepts may add a device to them; a concept that needs to throw them out must say why.
- **Real app vocabulary exists and is an asset:** Zubići, Niz, Peri!, Dom, Laboratorij, Kviz, Put od
  66 dana, Čuvar osmijeha, Brushy govori, Pro pranje, Šećerna Vila (quiz chapter 1). Concepts should
  build on these or replace them with a reason.
- Real screens only: Roborazzi images or phone captures of the current build. `/images` mockups are history.

## 7. The hard filter every concept must pass

A concept that fails any line is out, not softened.

1. **Obvious after one explanation.** One sentence and a listener gets it and can repeat it.
2. **Natural to a Croatian ear.** Names, headlines and the signature device read as everyday
   Croatian, not translated English. Anything regional (Slavonian, Zagorje, dalmatinski) or
   uncertain is flagged for the owner, never silently used.
3. **Impossible for a generic app to fake.** Test: could a competitor put their logo on this slide
   and present it unchanged? If yes, it fails. A concept must rest on something only Brushy has:
   the Vukovar survey, the Zubi Score, the 66-day path, the missing INTERNET permission, the quadrant
   order, the Croatian-only scope, the free-forever promise.
4. **True and provable.** Every headline traces to a source in `INSIGHTS.md` or the thesis, with no
   efficacy claim. If a line needs "may help" to be true, the line is wrong.
5. **Range.** It works for a 7-year-old and for a grant reviewer. Same idea, two registers.
6. **Reach.** It can name a screen, a reward, a notification and a slide, not only a poster.

Concept teams score their own work against these five and show the scores.

## 8. What to avoid: the tells of the rejected version

The rejected book was not wrong on facts. It was generic in these specific ways:

- A positioning sentence in the template "For [age] who [need], Brushy is a [adjective] app that
  turns [chore] into a game". Any brushing app could say it. Games for chores is the category, not an idea.
- A five-adjective personality (cheerful, clean, encouraging, confident, simple) that describes
  every children's health brand. No word on it was specific to Brushy.
- "Friendly older sibling who happens to be a superhero tooth." A mascot is not a concept; every
  rival has one.
- Five messaging pillars (habit, research, privacy, parent in charge, Croatia) that read as a
  feature list, with the proof attached afterwards instead of being the idea.
- Six decks built on one shared outline, so a teacher deck and a tech deck differed in vocabulary
  only. Each audience needs a different "aha", not a different glossary.
- Boilerplate claims such as "built from research" with no number on the slide, "private by design"
  with no manifest, and "from Croatia" with no reason.
- Positioning that leaned on the two faculties' names. That is now forbidden and was borrowed
  authority anyway.
- A tone table of "we are / we are not" pairs that no one could be caught breaking.
- Stock vocabulary: revolutionary, innovative solution, engaging, empowering, seamless,
  "in today's world", emoji walls, em dashes, "we take privacy seriously".
- A brand book written before the idea. The idea decides the guidelines, not the other way round.
- Category clichés as insights ("brushing is important", "children love games"). If every dental
  app could say it, it does not go in.

## 9. What good looks like to the owner

- The first reaction on seeing the concept is recognition, as with Krava + pravopis: the name says
  the rule, the rule says the product.
- A device that recurs and can be used cheaply: a naming scheme, a sound, a gesture, a unit, a ritual.
- Marketing that teaches real content (the Stephan curve, the 66-day range of 18 to 254, why
  raisins score 4 and plain yoghurt 10) rather than adjectives.
- A voice that is sharp and could be quoted. A team that dares to say what it has not proven.
- Nothing in the idea that depends on a licence, a logo of an authority, or a toothbrush.

## 10. Process and gates

1. This brief and `INSIGHTS.md` (now).
2. At least 4 independent concept teams, each from one angle (the child's world, the science, Croatian
   culture and school life, privacy and trust), 3 concepts each: name, one-line idea, metaphor and
   signature devices, 5 headlines for different audiences, one sample slide described in detail.
3. Hard filter in `CONCEPTS.md` with scores; flagged Croatian words listed for the owner.
4. Owner picks or mixes from 3 finalists (a paragraph, 5 headlines and a sample slide each). Never
   picked for them.
5. Only then: the brand book rewritten from the winner, one brief per deck, deck-builders, and the
   deck-critic gate (at least 4/5 on every score, no truth issues).

Deliverable format for concept teams: Croatian and English, plain sentences, no em dashes, each
headline a full sentence with its source number from `INSIGHTS.md`.
