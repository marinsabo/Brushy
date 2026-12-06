# Owner tasks

The owner ticks these in the project dashboard (`python3 -I tools/dashboard.py`), which writes the tick back
here. Claude reads this file to know what is done. Each task is one short line (the title the dashboard
shows) ending in ` — *who*`. Indented lines under a task are details, shown when it is expanded.

## Road to Play

- [ ] Create the upload key — *you*
  - `keytool -genkeypair -v -keystore ~/keys/brushy-upload.jks -keyalg RSA -keysize 4096 -validity 10000 -alias upload`
  - Add `brushyUploadStoreFile`, `brushyUploadStorePassword`, `brushyUploadKeyAlias` and `brushyUploadKeyPassword` to `~/.gradle/gradle.properties`.
- [ ] Create the app in Play Console — *you*
  - Turn on Play App Signing.
- [ ] Host the privacy policy online — *you*
  - Any public HTTPS address; enter it in Play Console and in the Data safety form.
- [ ] Store listing graphics and text — *you*
  - Feature graphic 1024×500, 2–8 phone screenshots, Croatian short (80 characters) and full description.
- [ ] Play Console forms — *you*
  - Content rating questionnaire, Data safety form, target audience (Families).
- [ ] Decide: terms of use in v1? — *you*
  - The triage said drop them for v1; they are still in onboarding.
- [ ] Decide: device transfer and "Provjerite sami" in v1? — *you*
  - Triage items #7A and #10; both are small.
- [ ] "Hitno i pasta" content check — *dentist*
- [ ] Lektor pass on the new copy — *Claude*
  - Ready screen, streak wording, repair confirmation, voice lines.
- [ ] Tune the haptics on your phone — *you*
- [ ] TalkBack and large-font check — *you*
  - Font size 1.35 in Android settings.
- [ ] Walk every screen in the release build — *you*
- [ ] Upload to internal testing — *you*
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
