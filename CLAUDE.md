# Brushy (Android)

Offline Kotlin/Compose app teaching children 7–11 to brush their teeth. Croatian UI.

Read before working:
1. `docs/PRODUCT_SPEC.md` — every product rule and decision (binding).
2. `docs/design/DESIGN_SPEC.md` + the images in `/images` — the Figma design; the app must
   look like the images. Image wins over text.
3. `docs/ARCHITECTURE.md` — stack, packages, data model, content/asset contracts, testing.
4. Background: `docs/research/*.txt` (thesis text and Phase 1 plan, Croatian/English).

Toolchain: `source ~/.brushy-toolchain/env.sh` then `./gradlew ...`. Emulator AVD: `brushy_test`.

Conventions: match surrounding code, no drive-by refactors, commit titles are plain sentences,
never push, never add network/analytics.
