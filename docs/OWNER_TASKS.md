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
- [ ] Decide: terms of use in v1? — *you*
  - The triage said drop them for v1; they are still in onboarding.
- [ ] Decide: device transfer and "Provjerite sami" in v1? — *you*
  - Triage items #7A and #10; both are small.
- [ ] Lektor pass on the new copy — *Claude*
  - Ready screen, streak wording, repair confirmation, voice lines.
- [ ] "Hitno i pasta" content check — *dentist*
- [x] Tune the haptics on your phone — *you*
- [ ] TalkBack and large-font check — *you*
  - Font size 1.35 in Android settings.
- [ ] Walk every screen in the release build — *you*
- [x] Pick the testers — *you*
  - Families with children aged 7–11 and an Android phone.
- [ ] Send the test build — *you*
  - Build: `./gradlew assembleRelease`, then send `app/build/outputs/apk/release/app-release.apk`.
  - Testers allow "Install unknown apps" for the app they open it from (Files, Viber, WhatsApp…).
  - Raise `versionCode` in `app/build.gradle.kts` for every new build you send.
- [ ] Collect the testers' feedback — *you*

## Before Play (later)

- [ ] Create the app in Play Console — *you*
  - Play App Signing: choose to use your own key and upload `brushy-signing.jks` as the app signing key, so testers' installs update from Play. Then create a separate upload key.
- [ ] Host the privacy policy online — *you*
  - Any public HTTPS address; enter it in Play Console and in the Data safety form.
- [ ] Store listing graphics and text — *you*
  - Feature graphic 1024×500, 2–8 phone screenshots, Croatian short (80 characters) and full description.
- [ ] Play Console forms — *you*
  - Content rating questionnaire, Data safety form, target audience (Families).
- [ ] Upload to Play — *you*
  - `./gradlew bundleRelease`, then upload the `.aab` in Play Console.

## My tasks

- [ ] Install ffmpeg — *you*
  - `sudo apt install ffmpeg` (needed to import the voice recordings).
- [ ] Record the 31 voice lines — *you*
  - The list is in `docs/content/audio/RECORDING_LIST.md`; the dashboard counts the imported ones.
- [ ] Ask ZAMP about the choir songs — *you*
  - What in-app, offline, free use costs.
- [ ] Pick a brand finalist (after v1) — *you*
  - `docs/branding/redo/FINALISTS.md`

## Waiting on others

- [ ] Music licence and WAV files — *choir / ZAMP*
- [ ] Comic quiz stories and characters (after v1) — *partner*
- [ ] Terms of use review — *lawyer*
