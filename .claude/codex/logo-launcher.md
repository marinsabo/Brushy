# Codex job: make the finished Namig logo the app's launcher icon

The owner approved the Namig logo you finished in `docs/branding/logo-final/` and wants it on their phone
tonight. Make it the app's launcher icon. This is the owner's confirmation that was pending in PROCESS.md
step 7.

## Do
1. The app's icon today is `app/src/main/res/mipmap-anydpi/ic_launcher.xml`
   (`android:icon="@mipmap/ic_launcher"` in `AndroidManifest.xml`). Replace it with the adaptive icon from
   `docs/branding/logo-final/android/`:
   - background, foreground and monochrome layers as drawables;
   - `ic_launcher.xml` and `ic_launcher_round.xml` that point to them, including the `<monochrome>` layer.
   Check the app's minSdk. If it is below 26, keep a working fallback (PNG mipmaps from `png/`, or the
   existing setup) so older phones still show the icon. Add `android:roundIcon="@mipmap/ic_launcher_round"`
   to the manifest.
2. Delete the old launcher resources that nothing uses anymore. Don't leave two icons.
3. If anything else in the app uses the old icon (the splash screen, the about screen, notifications or
   `res/values` themes), list it in the report. Don't redesign those.
4. Build and test:
   `source ~/.brushy-toolchain/env.sh && ./gradlew -q :app:assembleDebug :app:testDebugUnitTest :app:lintDebug --max-workers=2 -Pkotlin.compiler.execution.strategy=in-process`
   All three must pass.
5. Render the built icon to check it: take the three layers out of the built APK resources or the drawables,
   and show the launcher icon at 192, 48 and 24 px in circle and squircle masks, plus the themed monochrome
   icon. Use headless Chrome (`docs/branding/logo-v2/tools/render.sh`) and save the result as
   `docs/branding/logo-final/proofs/launcher-installed.png`. Look at it and fix anything that's clipped or
   off-centre.

## Rules
- Follow `.claude/codex/common.md` ("Rules for every Brushy job"). Change only launcher-icon resources and
  the manifest's icon attributes. Change no app behaviour and add no permissions.
- Don't commit or push; Claude commits and merges after you finish.
- Final report (short): files changed, the minSdk and fallback you chose, test results, and other places
  that still use the old icon.
