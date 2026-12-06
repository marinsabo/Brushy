# Brushy — Compliance assessment

Status as of December 2026, app version 1.0. **This is an engineering assessment, not legal advice.** Where a judgment call is marked (J), have a Croatian lawyer or the AZOP confirm it before release. Verified against the repo, not against the live Play Console.

Legend: OK = met · OWNER = needs an action only the owner can do · GAP = code/config gap · N/A.

## 1. Facts the assessment rests on

- No INTERNET / ACCESS_NETWORK_STATE / AD_ID (`app/src/main/AndroidManifest.xml`, `tools:node="remove"`); no analytics, ads, SDKs, accounts, external links, real-money purchases.
- `allowBackup=false`, `fullBackupContent=false`, `res/xml/data_extraction_rules.xml` excludes cloud backup and device transfer.
- Stored: child first name, birth year, sessions, quiz progress, Zubići ledger, owned items, lab views, settings, PIN digest (PBKDF2 + Keystore HMAC, `data/repo/PinHasher.kt`). Full wipe in parent panel (double confirmation + PIN).
- Permissions: POST_NOTIFICATIONS, RECEIVE_BOOT_COMPLETED, HIDE_OVERLAY_WINDOWS.

## 2. GDPR

| Topic | Requirement | How Brushy meets it | Gaps | Status |
|---|---|---|---|---|
| Controller? (Art. 4(7)) | Controller = decides purposes and means. | Data never leaves the device and the developer has no access. Strong argument that the developer processes no personal data (cf. household exemption applies to the parent, Art. 2(2)(c); developer is not a controller or processor of on-device-only data). Counter-risk: the developer decides the means (the app). (J) | None in code. Policy is published anyway with a named contact. | OK (J) |
| Art. 5 principles | Lawfulness, minimisation, accuracy, storage limitation, integrity | Minimal fields (name up to 20 chars, birth year only); retention until wipe/uninstall; PIN hash, secure delete (`866a9e5`), no backup. | Name field could be a nickname: policy says so. | OK |
| Art. 6 basis | Valid basis | Parent's consent at onboarding (`add_child_terms_*`); if the developer were a controller, Art. 6(1)(b)/(f) would also fit. | — | OK (J) |
| Art. 8 | Child consent needs parent authorisation under 16 (Croatia: 16, Zakon o provedbi Opće uredbe o zaštiti podataka, NN 42/2018) | Child cannot finish setup: role choice leads to AskParent, then PIN. Checkbox now states the user is the parent/guardian and consents (`strings_onboarding.xml`). | Parent identity is not verified (self-declaration, which is the accepted standard for an offline app). | OK |
| Art. 12–14 transparency | Concise, clear, child-appropriate | In-app policy with child summary (`strings_parent.xml` `privacy_*`, shown from onboarding and the panel) + public policy `docs/PRIVACY_POLICY_HR.md`/`_EN.md`. | Controller name and e-mail placeholders. | OWNER |
| Art. 15–22 rights | Access, rectification, erasure, restriction, portability, objection, withdrawal | Access: "Spremljeni podaci". Erasure/withdrawal: full wipe. Rectification: no in-app name/year edit (data is local, wipe + recreate). Portability: no export (data not leaving the device is the design). Policy lists rights and says so. | No profile edit/export: acceptable for local-only data (J); optional future feature. | OK (J) |
| Art. 25 by design/default | Minimal, protected by default | Offline, no backup, tapjacking protection, PIN gate, notifications opt-in. | — | OK |
| Art. 30 records | Only controllers with high-risk/non-occasional processing | Developer holds no data; if treated as controller, a short Art. 30 record is cheap insurance (see checklist). | — | OWNER (optional) |
| Art. 35 DPIA | Required if high risk (children are vulnerable, but no profiling, monitoring, or large-scale processing off-device). | Advisory: a DPIA is **not required**; keep this document as the screening record and revisit if any network feature, sync, or analytics is added. (J) | — | OK (J) |
| Art. 13 retention + AZOP | Retention and complaint right stated | Added to both policies. | — | OK |

## 3. ePrivacy Directive Art. 5(3)

Storing on and reading from the terminal equipment needs consent unless strictly necessary for a service the user requested. The database and settings are the app's own function (strictly necessary); no cookies, identifiers, fingerprints, or reading of other apps' data. Notifications are user-permitted via the system dialog. **Status: OK.**

## 4. EU consumer and child protection

| Topic | How Brushy stands | Gap / action | Status |
|---|---|---|---|
| UCPD, Annex I no. 28 (direct exhortation to children) and CPC network 2024 key principles on in-game virtual currencies | Zubići cannot be bought with money, there is no real-money link, no randomised loot, no countdown or scarcity timers, prices are shown in the in-game currency only, no ads. | Copy review: reminder "Brushy te čeka" (guilt-tinged) rewritten to "Vrijeme je za jutarnje pranje zuba s Brushyjem." Streak-broken screen ("NIZ JE PUKAO!", paid repair 200 Zubića) is part of the Figma design; it is a loss-framing pattern but it only costs in-app points, the child can decline without penalty ("Ne hvala, kreni ispočetka"), and the parent can repair for free. Keep it as is, but do not add timers, "last chance" copy, or real-money repair. (J) | OK (J) |
| Rewards design | Rewards capped (2 sessions/day), anti-farming. | Avoid adding daily-login pressure. | OK |
| DSA Art. 28 | Applies to online platforms. Brushy has no user-generated content, no hosting, no recommender: **not an online platform**. | None. | N/A |
| European Accessibility Act (Directive 2019/882, applies since 28 June 2025; Croatian transposition) | Covers consumer services such as e-commerce, banking, e-books, transport apps. A free offline educational app that sells nothing is probably out of scope; microenterprises providing services are exempt in any case. (J) | Good practice anyway: content descriptions exist (`cd_*` strings), touch targets 48 dp in the terms checkbox. Do a TalkBack and font-scale pass before launch (not done here). | N/A (J) |
| AI Act | No AI system in the app. Mascot art was AI-generated offline (see `docs/ATTRIBUTIONS.md`); no transparency duty arises from the app. | None. | N/A |
| Children's Code-style defaults | No chat, no external links, no data sharing. | — | OK |

## 5. Google Play

| Policy | Requirement | Brushy | Gap | Status |
|---|---|---|---|---|
| Families Policy | Declare child audience; no ads/ad SDKs; no device identifiers; appropriate content; privacy policy | See declaration checklist (section 6). | Policy URL | OWNER |
| User Data policy | Privacy policy link in listing and in-app, accurate Data safety | In-app: Roditeljski panel → Politika privatnosti, and from the onboarding checkbox. Public: `docs/PRIVACY_POLICY_*.md` to publish. | Public URL | OWNER |
| Permissions | VIBRATE: local touch and reward feedback, normal permission. POST_NOTIFICATIONS: core reminder feature, requested with an explanation after setup. RECEIVE_BOOT_COMPLETED: re-schedule reminders. HIDE_OVERLAY_WINDOWS: normal permission, anti-tapjacking, no declaration. No SCHEDULE_EXACT_ALARM / USE_EXACT_ALARM (inexact alarms). | — | OK |
| Target API | New apps and updates must target a recent API level: API 35 was required from 31 Aug 2025 and **API 36 from 31 Aug 2026**. The repo has `targetSdk = 35` / `compileSdk = 35` (`app/build.gradle.kts`, PRODUCT_SPEC §13). | **GAP: raise to 36 before submitting** (behaviour changes testing needed: edge-to-edge and orientation rules; the portrait lock may be ignored on large screens). Not changed here (it is a build/feature change). Please confirm the current requirement in Play Console. | GAP |
| Teacher Approved | Optional programme for apps in Families; needs age-range fit, learning value, no ads/IAP, privacy-safe. | Likely eligible in principle (educational, no ads or IAP). Apply after launch; reviewers look at design quality and the child content. | OWNER (optional) |
| IARC rating | Questionnaire: no violence, no user interaction, no sharing of location, no digital purchases, no gambling. Expected rating: PEGI 3 / Everyone. | Answer honestly; "in-app currency without real money" is not a purchase. | OWNER |

## 6. Play Console answers

### Data safety form
- Does the app collect or share user data? **No data collected, no data shared.** (All data is processed only on the device; Play defines "collect" as transmitting off the device. Ephemeral/on-device-only processing need not be declared.)
- Is all collected data encrypted in transit? Not applicable (no transmission; the form skips this when nothing is collected).
- Can users request data deletion? Not applicable as no data is collected; optionally state: users can delete all data in-app (Parent panel) or by uninstalling.
- Privacy policy URL: the published URL of `PRIVACY_POLICY_HR.md` (with the English one linked).
- Independent security review: no. Following Families Policy: yes.

### Families / target audience checklist
- Target age groups: **6–8 and 9–12** (the app is 7–11). Do not tick 13+. Appeals to children: yes.
- App is primarily child-directed: yes. Ads: none, none declared. Ad SDKs: none.
- Content: educational, no user-generated content, no chat, no location, no external links.
- Only Families-compliant APIs; no advertising ID (AD_ID removed); no AAID reads.
- Privacy policy URL in Console and the in-app policy (done).
- Store listing: no misleading claims (e.g. "dentist approved" unless true); screenshots show the real app. The dental disclaimer appears in section 4, “Brushy ne zamjenjuje stomatologa”, of the in-app terms available from onboarding and the Parent panel.
- Data safety form consistent with the above.
- Add the "Designed for Families" questionnaire in Console → App content.

## 7. Changes made in this branch

- In-app policy (`strings_parent.xml`): child summary, controller placeholders, retention, rights (access, rectification, erasure, restriction, portability, objection, withdrawal), AZOP complaint, uninstall data loss, Art. 8 note, version and date; PIN description corrected to PBKDF2 + Keystore.
- The onboarding dialog and the parent screen now render the same section list (`PrivacySections` in `OnboardingScreens.kt`); the older separate short text `privacy_policy_text` was removed so the two cannot drift.
- Consent checkbox (`add_child_terms_prefix`): parent/guardian confirmation and consent.
- Morning reminder copy softened (also `PRODUCT_SPEC.md` §12, test).
- Public policies in Croatian and English.

## 8. Owner actions before release

1. ~~Replace the controller name and privacy e-mail placeholders.~~ Done: Marin Sabo, marin.sabo.development@gmail.com (`privacy_p_controller`, `privacy_p_rights`, both `docs/PRIVACY_POLICY_*.md`). Keep the address monitored. Policies and terms ask senders to start the subject with "Brushy:" (Gmail filter `subject:Brushy`).
2. Publish the policy at a public, stable HTTPS URL (no login, not a PDF viewer) and enter it in Play Console (Store presence → Privacy policy) and Data safety.
3. Fill in Data safety, Target audience and content (Families), Content rating (IARC), Ads = No, as in section 6.
4. Raise `targetSdk`/`compileSdk` to the level Play currently requires (see section 5) and retest.
5. Have a lawyer (or AZOP's guidance) confirm the judgment calls marked (J): controller status, no DPIA, no EAA coverage.
6. Optional: keep a one-page Art. 30 record and the DPIA screening result (section 2) with your files.
7. Run a TalkBack / large-font pass; check the policy text at a 1.3x font scale (the policy screen is long).
8. Re-run the compliance review when adding any network, sync, export, analytics, or purchase feature.
