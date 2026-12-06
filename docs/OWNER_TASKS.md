# Owner tasks

The owner ticks these in the project dashboard (`python3 tools/dashboard.py`), which writes the tick back
here. Claude reads this file to know what is done. Keep one task per line. The italic name at the end of a
line says who it is waiting on.

## Road to Play

- [ ] Create the upload key (`keytool -genkeypair -v -keystore ~/keys/brushy-upload.jks -keyalg RSA -keysize 4096 -validity 10000 -alias upload`) and add the four `brushyUpload…` lines to `~/.gradle/gradle.properties` — *you*
- [ ] Create the app in Play Console and turn on Play App Signing — *you*
- [ ] Host the privacy policy at a public HTTPS address and put it in Play Console — *you*
- [ ] Store listing: feature graphic 1024×500, 2–8 phone screenshots, Croatian short and full description — *you*
- [ ] Fill in the content rating questionnaire, Data safety form and target audience (Families) — *you*
- [ ] Decide: remove the terms of use from onboarding for v1, or keep them — *you*
- [ ] Decide: device transfer (#7A) and "Provjerite sami" (#10) in v1 or after — *you*
- [ ] Dentist checks the "Hitno i pasta" content — *dentist*
- [ ] Lektor pass on the new copy (ready screen, streak wording, repair confirmation, voice lines) — *Claude*
- [ ] Tune the haptics on your phone — *you*
- [ ] Phone check with TalkBack and font size 1.35 — *you*
- [ ] Walk every screen once in the signed release build on your phone — *you*
- [ ] Build the bundle with `./gradlew bundleRelease` and upload it to internal testing — *you*

## My tasks

- [ ] Install ffmpeg for the voice import: `sudo apt install ffmpeg` — *you*
- [ ] Record the 31 voice lines (`docs/content/audio/RECORDING_LIST.md`); the dashboard counts the imported ones — *you*
- [ ] Ask ZAMP what in-app, offline, free use of the choir songs costs — *you*
- [ ] Pick one brand finalist in `docs/branding/redo/FINALISTS.md` (after v1) — *you*

## Waiting on others

- [ ] Choir and ZAMP: written licence and the WAV files for the timer music — *choir / ZAMP*
- [ ] Story chapters and characters for the comic quiz (after v1) — *partner*
- [ ] Review of "Hitno i pasta" — *dentist*
- [ ] Review of the terms of use — *lawyer*
