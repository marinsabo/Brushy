# Brushy (Android)

Offline Kotlin/Compose app teaching children 7–11 to brush their teeth. Croatian UI.

Read before working:
1. `docs/PRODUCT_SPEC.md` — every product rule and decision (binding).
2. `docs/design/DESIGN_SPEC.md` + the images in `/images` — the original Figma mockups, kept as
   history and for tokens (colours, type). No longer binding (owner, 2026-12-02): the built app is
   the design now; improve it on its own merits instead of matching the images.
3. `docs/ARCHITECTURE.md` — stack, packages, data model, content/asset contracts, testing.
4. Background: `docs/research/*.txt` (thesis text and Phase 1 plan, Croatian/English).

Toolchain: `source ~/.brushy-toolchain/env.sh` then `./gradlew ...`. Emulator AVD: `brushy_test`.

Conventions: match surrounding code, no drive-by refactors, commit titles are plain sentences,
never push, never add network/analytics.

E-mail: every e-mail about Brushy (drafts for the dentist, licensors, stores, testers) has a subject that
starts with "Brushy:", so the owner can filter Gmail. The policies and terms ask users to do the same.
