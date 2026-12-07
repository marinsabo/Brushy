# Owner tasks

The owner ticks these in the project dashboard (`python3 -I tools/dashboard.py`), which writes the tick back
here. Claude reads this file to know what is done. Each task is one short line (the title the dashboard
shows) ending in ` — *who*`. Indented lines under a task are details, shown when it is expanded.
Detail lines starting with `[draft]` are the owner's rough description: Claude rewrites them into clear,
structured details (and drops the marker) when asked to "structure the drafts". The same holds in AFTER_V1.md.

## Internal test

- [x] Create the signing key — *you*
  - Sign the test builds with it from the start, so every later build (and the Play version) installs over the old one without wiping the testers' progress.
  - `mkdir -p ~/keys && chmod 700 ~/keys`
  - `~/.brushy-toolchain/jdk/bin/keytool -genkeypair -v -keystore ~/keys/brushy-signing.jks -storetype PKCS12 -keyalg RSA -keysize 4096 -validity 10000 -alias brushy`
  - Save the password in KeePassXC and keep a second copy of the `.jks` file (KeePassXC attachment or a USB stick). Never in git.
  - Add `brushyUploadStoreFile`, `brushyUploadStorePassword`, `brushyUploadKeyAlias` (`brushy`) and `brushyUploadKeyPassword` to `~/.gradle/gradle.properties`, then `chmod 600` it.
- [x] Decide: terms of use in v1? — *you*
  - Should onboarding still ask parents to accept terms of use before a lawyer has checked them?
  - The triage said drop them for v1; they are still in onboarding.
- [x] Decide: device transfer and "Provjerite sami" in v1? — *you*
  - Device transfer (#7A): let Android's own phone-to-phone transfer carry Brushy's progress to a new phone (cloud backup stays off).
  - "Provjerite sami" (#10): a build check that the app never gets internet access, an onboarding card "bez interneta, bez računa, bez oglasa", and a Privatnost page listing the app's permissions.
  - Both are small.
- [ ] Lektor pass on the new copy — *Claude*
  - A Croatian language check of the texts written in the last round:
  - Ready screen, streak wording, repair confirmation, voice lines.
- [x] "Hitno i pasta" content check — *dentist*
  - A dentist confirms the parent-panel page: first aid for a knocked-out permanent tooth, warning signs, and the toothpaste fluoride (ppm) check.
- [x] Tune the haptics on your phone — *you*
- [ ] TalkBack and large-font check — *you*
  - Make sure the app works with the screen reader on and with big text: nothing cut off or overlapping.
  - Font size 1.35 in Android settings.
- [x] Walk every screen in the release build — *you*
  - Go through the whole app once in the build testers get (onboarding, timer, quiz, shop, parent panel) and note anything broken or odd.
- [x] Pick the testers — *you*
  - Families with children aged 7–11 and an Android phone.
- [x] Send the test build — *you*
  - Ask Claude to "build for testers", then send the APK to the families.
  - Build: `./gradlew assembleRelease`, then send `app/build/outputs/apk/release/app-release.apk`.
  - Testers allow "Install unknown apps" for the app they open it from (Files, Viber, WhatsApp…).
  - Raise `versionCode` in `app/build.gradle.kts` for every new build you send.
- [x] Collect the testers' feedback — *you*
  - After a week or two, ask the parents and kids what was confusing, boring or broken, and add it here as tasks.
- [ ] Implement device transfer — *you*
  - [draft] Android users can transfer their progress from one device to another by using cable (or something similar) but definitely without any cloud backup or using Wi-Fi
- [ ] Remove "Hitno i pasta" content — *Claude*
  - [draft] After testing the app I find it useless. In case of such situation, parent will just google what to do or call doctor, not open kids app on the phone.
- [ ] Redesign highlight area in timer — *Claude*
  - [draft] I was testing the app while brushing my teeth and I have leaned my phone against the wall (I assume most kids will do the same, because they won't hold phone in one and brush with another hand) and highlight area was barely noticable from that distance (0.5m maybe) so I had to read the text

## Before Play (later)

- [ ] Create the app in Play Console — *you*
  - Register as a developer (one-time $25) and create Brushy's page in Google's publishing console.
  - Play App Signing: choose to use your own key and upload `brushy-signing.jks` as the app signing key, so testers' installs update from Play. Then create a separate upload key.
- [ ] Host the privacy policy online — *you*
  - Play needs the privacy policy at a public web address, even though the app is offline.
  - Any public HTTPS address; enter it in Play Console and in the Data safety form.
- [ ] Store listing graphics and text — *you*
  - What parents see on Brushy's Play page.
  - Feature graphic 1024×500, 2–8 phone screenshots, Croatian short (80 characters) and full description.
- [ ] Play Console forms — *you*
  - Google's required questionnaires about content, data and the age of the users.
  - Content rating questionnaire, Data safety form, target audience (Families).
- [ ] Upload to Play — *you*
  - Publish the app, first to a closed test on Play, then to everyone.
  - `./gradlew bundleRelease`, then upload the `.aab` in Play Console.

## My tasks

- [ ] Generate the 15 shop item pictures (hats, belts, brushes) — *you*
  - Prompts and file sizes: `docs/design/art-prompts/SHOP_ITEMS_PROMPTS.md`. Hats and belts work as soon as
    the files land; brushes also need the renderer's sprite mode (Claude).
- [ ] Install ffmpeg — *you*
  - `sudo apt install ffmpeg` (needed to import the voice recordings).
- [x] Record the 29 voice lines — *you*
  - The list is in `docs/content/audio/RECORDING_LIST.md`; the dashboard counts the imported ones.
- [ ] Ask ZAMP about the choir songs — *you*
  - Ask the Croatian music rights society what it costs to use the choir's songs inside Brushy.
  - What in-app, offline, free use costs.
- [ ] Pick a brand finalist (after v1) — *you*
  - Choose one of the 3 brand directions for the redo.
  - `docs/branding/redo/FINALISTS.md`

- [x] Decide: stop putting "young" quiz chapters first for children ≤ 8? — *you*
  - With a story that runs from chapter 1 to 10, moving chapters for younger children would scramble it.

## Waiting on others

- [ ] Music licence and WAV files — *choir / ZAMP*
  - Written permission from ZAMP and the choir to use the songs, plus the studio WAV files.
- [ ] Comic quiz stories, characters and 170 new questions (v1) — *partner*
  - Stories, characters and AI art for the 10 × 5 quiz, starting with the pilot chapter "Napad Šećerne vile".
  - Her guide: `docs/stories/AUTHORING_GUIDE.md`; the chapter plan: `docs/stories/CHAPTER_PLAN.md`.
- [ ] Terms of use review — *lawyer*
  - A lawyer checks the terms of use before they go back into the app.
- [ ] Spitting and rinsing after brushing — *dentist*
  - Ask what children 7–11 should do after brushing (spit, rinse or not), then decide what Brushy says. All such advice was taken out of the app on 2026-12-06 until then.
  - A lawyer checks the terms of use before they go back into the app.
