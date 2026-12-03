# Brushy — Design Specification (translated from Figma exports)

Source of truth: the 26 Figma exports in `/images`. This document translates them into
implementable terms. **When this document and an image disagree, the image wins.**
Every screen must be visually checked against its image (see "Screen ↔ image map").

All UI copy is Croatian and must match the images character-for-character where shown.

---

## 1. Design tokens

### 1.1 Colour

Sampled from the exports (dominant-colour analysis). Use these names in `BrushyColors`.

| Token | Hex | Where |
|---|---|---|
| `Cyan` (primary surface) | `#13D5F3` | Top app bars, Timer background, Streak screens background, quiz-map current node, tutorial "DALJE" button |
| `CyanLight` | `#B8F0F8` | Bottom navigation bar background, chip fills on cyan (semi-transparent white over cyan also OK) |
| `SkyGradientTop` | `#FFFFFF` | Onboarding/welcome gradient top |
| `SkyGradientBottom` | `#B3F1FC` | Onboarding/welcome gradient bottom |
| `ScreenBg` | `#F8F8F8` → `#E8F8FA` | Light screen backgrounds (dashboard `#EFF4FD`, quiz question `#E7F2F5` soft blue-white) |
| `White` | `#FFFFFF` | Cards |
| `BrushyBlue` | `#2B72C9` | Primary role buttons ("Ja sam roditelj"), chapter header card, timer quadrant title text, "DALJE" text on red panel, timer ring progress |
| `Yellow` (reward / main CTA) | `#FFC800` | Centre nav button, "Spremi profil", "PRETRAŽI", "Popravi utorak", "NASTAVI", "KUPI", "Popravi niz", price pills, Zubići amounts, quiz progress fill, "BRAVO" text |
| `YellowShadow` | `#E0A800` | 3-4 dp bottom "pressed-in" edge under yellow buttons |
| `YellowLight` | `#F6E17F` | Quiz progress-bar track |
| `Green` (success only) | `#59CC01` | Check circles, Zubi Score good, "Genijalno!" header, correct-answer border, "PREUZMI" pill |
| `GreenLight` | `#BDEAB4` | Correct-answer card fill, completed-task border tint |
| `Red` (error only) | `#F96161` | Incorrect-answer panel, delete-account text, Zubi Score bad, calendar missed-day ring |
| `RedLight` | `#EAD5DA` | Incorrect-answer card fill |
| `CalendarYellow` | `#F5C542` | Calendar ring for 1 brushing (the one place yellow is semantic-neutral) |
| `TextPrimary` | `#404040` | Titles & body text |
| `TextSecondary` | `#777777` | Subtitles ("PIN sprječava…"), disabled task text |
| `Disabled` | `#909090` / `#E0E0E0` | Locked quiz node (`#707070` disc), dash day circle (`#E0E4E7`), keypad background (`#E0E0E0`) |
| `RarityCommon` | `#9E9E9E` (grey border) | Shop card border |
| `RarityRare` | `#4FC3F7` (blue border) | Shop card border |
| `RarityEpic` | `#9C27B0` (purple border) | Shop card border |
| `RarityLegendary` | `#FFC800` (gold border) | Shop card border |

Rules from the research (§7.7): blue = freshness/brand; **yellow/gold only for rewards and
achievement and the main call-to-action**; white backgrounds; **green and red are semantic
only** (success/error) and must not be used decoratively.

### 1.2 Typography

Rounded, heavy, high-contrast sans → **Nunito** (Google Fonts, OFL), bundled in `res/font`.

| Style | Weight | Size (sp) | Used for |
|---|---|---|---|
| `Display` | Black 900 | 34–40 | "Ups, niz je stao!", "BLISTAVO!", "BRAVO!!!" (ALL CAPS) |
| `Headline` | ExtraBold 800 | 28–30 | "Bok! Ja sam Brushy!", "Postavite roditeljski PIN", "Dodajmo Vaše dijete!" |
| `Title` | ExtraBold 800 | 20–22 | "Tjedni niz", "Tjedne misije", "UPIŠI HRANU", section titles "Kalendar pranja" |
| `QuizQuestion` | Bold 700 | 20 | Quiz question text, centred |
| `Body` | Bold 700 | 15–16 | Tutorial bubble body, task names |
| `Label` | ExtraBold 800 | 14–16 | Buttons (white on blue/yellow), chips |
| `Caption` | SemiBold 600 | 12–13 | "(moguće je dodati jedno dijete po uređaju)", day letters |
| `Numeric` | Black 900 | 40–56 | Timer "1:30", streak "4", "0 DANA" |

Text on yellow and blue buttons is **white**, ExtraBold. Titles are `TextPrimary`, not black.

### 1.3 Shape & elevation

- Cards: corner radius **20–24 dp**, white, soft shadow (y=4dp, blur 12dp, 8–10% black).
- Buttons: fully rounded pill (radius 50%). Big CTA height 56–60 dp, small pill 32–36 dp.
- **3D button style**: yellow/blue/cyan buttons have a darker 3–4 dp bottom edge (pressed state
  removes it and shifts content down). Applies to: yellow CTAs, cyan "DALJE", quiz-map nodes,
  quick-search pills, price pills, timer X / pause round buttons, chapter header card.
- Text fields: pill outline 1.5 dp `TextPrimary`, height 48 dp, leading black icon.
- Chips in headers (streak ⚡ / Zubići 🦷): pill, translucent white/light-cyan fill on cyan bar,
  icon + bold number. Zubići chip number is underlined in some exports (clickable look) — keep
  plain bold, tappable → opens Store.
- No sharp corners anywhere (research: avoid sharp angles for children).
- Minimum touch target 48 dp.

### 1.4 Iconography (assets in `assets-source/icons`)

Flat, colourful, FlatIcon-style. Black glyph icons (cutlery, calendar, user, gear, shield,
donut chart, back arrow, X) are used only on parent-facing / utility controls.
Bottom-nav icons are the AI-generated blue set: `Lab.png` (flask), `Quiz.png` (?✓),
`Toothbrush.png` (centre), `Parental-Control.png`/shop bag, `Account`/lock.

---

## 2. Global layout patterns

### 2.1 Child top bar (Laboratorij, Kvizovi map, Trgovina)
- Height ≈ 56 dp, background `Cyan`, no title.
- Left: grey/dark **X** icon (close → Dashboard).
- Right: Zubići chip (tooth-with-sparkles icon + balance, e.g. "350").

### 2.2 Dashboard / quiz-session header
- Cyan band ≈ 64 dp at the top.
- Left: streak chip (yellow lightning + number "3").
- Right: Zubići chip (sparkle tooth + "350").
- Dashboard only: centre **circular avatar** (≈ 110 dp, white ring + cyan outer ring)
  overlapping the band and the content below, showing Brushy's current evolution (head &
  shoulders crop).

### 2.3 Bottom navigation (child area)
- Light cyan bar (`CyanLight`), height ≈ 64 dp, 5 slots, icons only (no labels):
  1. **Laboratorij** (blue flask with magnifier)
  2. **Kvizovi** (blue question mark with green check)
  3. **Brojač** — centre: large **yellow circle (≈ 96 dp)** that protrudes ~32 dp above the
     bar, with a toothbrush icon; 3D shadow.
  4. **Trgovina** (blue shopping bag)
  5. **Roditeljski panel** (blue/grey padlock)
- Order is exactly as above (design overrides the order listed in the paper).
- Shown on: Dashboard, Laboratorij (+result), Kvizovi map, Trgovina.
- Hidden on: onboarding, PIN screens, parent panel, Timer, quiz session, streak screens.

### 2.4 Speech bubble (tutorial)
- White card, radius 20 dp, with a small triangular tail pointing at the anchor.
- Title (Bold 18, optional emoji), body (Bold 15, centred), cyan pill button "DALJE"/"ZAVRŠI"
  (white text), centred.
- A small Brushy (winking/flying cut-out) peeks over the bubble corner on steps 2–5.
- Everything except the highlighted anchor is dimmed with a ~55% black scrim.

### 2.5 Number keypad (PIN, birth year)
- iOS-style: grey `#E0E0E0` panel at the bottom ~ 32% of the screen, white rounded keys
  (radius 6 dp) in 3 columns: 1-9, then empty, 0, backspace (⌫ outline icon).
- PIN dots: four 40 dp outlined circles (2 dp `TextPrimary`), filled when a digit is entered.

---

## 3. Screens

### 3.1 Welcome / role selection — `First-load-page.webp`
- Background vertical gradient white → `SkyGradientBottom`.
- Title "Bok! Ja sam Brushy!" (Headline, 2 lines, centred).
- Large Brushy (standing, hands on hips) ≈ 45% width.
- "Tko koristi aplikaciju?" (Headline-ish 24).
- Two white cards side by side (radius 24): left Brushy with moustache (`Brushy-Parent.png`) +
  blue pill **"Ja sam roditelj"**; right baby Brushy with pacifier (`Brushy-Level1`) + blue pill
  **"Ja sam dijete"**.
- Child path: shows the "ask a parent" step (see PRODUCT_SPEC §2.1), then continues into the
  parent flow.

### 3.2 Set parental PIN — `Role-Roditelj (screen 1).webp`
- Gradient bg (light cyan → white). Top-left "‹ Natrag".
- Title "Postavite roditeljski PIN" (2 lines). Subtitle "PIN sprječava slučajne izmjene postavki".
- 4 PIN circles. Keypad at bottom.
- After 4 digits: same layout, title "Ponovite PIN" (confirmation step; mismatch → shake +
  "PIN-ovi se ne podudaraju").

### 3.3 Add child — `Role-Roditelj (screen 2).webp`
- "‹ Natrag". Title "Dodajmo Vaše dijete!" + caption "(moguće je dodati jedno dijete po uređaju)".
- Label "Ime djeteta:" + pill field with black user icon (system text keyboard).
- Label "Godina rođenja:" + pill field with calendar icon (custom numeric keypad shown, 4 digits).
- Terms line (added, small, Caption): checkbox "Roditelj sam ili skrbnik djeteta, pristajem na spremanje podataka na ovom uređaju i prihvaćam uvjete korištenja i politiku
  privatnosti" (link opens policy text). Sits between the fields and the button.
- Yellow pill **"Spremi profil"** (disabled until name, valid year 2010–current, and terms).

### 3.4 Dashboard — `Dashboard.webp`
Top to bottom:
1. Header (§2.2) with avatar.
2. **Tjedni niz** card: title centred; row of 7 day letters **P U S Č P S N**; under them a
   horizontal blue line with 7 circles:
   - done: green circle + white check
   - missed: light grey circle with dark dash "—"
   - Sunday (not yet reached): **treasure chest** icon on a yellow circle
   - future / today not yet done: light grey empty circle
3. **Tjedni zadaci** card: chest icon in a cyan circle (left), title, and a circular progress
   ring (right, blue arc on light grey track, "70%" inside). Three rows:
   - in progress: white row, number badge (cyan circle "1"), bold task name, reward on right
     (sparkle-tooth icon + yellow "+40").
   - completed, unclaimed: white row with **green border**, green pill **"PREUZMI"** on right.
   - claimed: light grey filled row, greyed text, green check on right.
4. Bottom nav (§2.3).

### 3.5 Tutorial overlay — `Dashboard_instruction-1…6.webp`
Six steps over the dimmed dashboard (exact copy):
1. Anchor avatar. "Bok! Ja sam Brushy, tvoj zubni prijatelj! Pokazat ću ti kako sve radi." — [DALJE]
2. Anchor Tjedni niz card (shown un-dimmed, bubble below with tail at top-right).
   Title "Tvoj tjedni niz! 🔥", body "Ovo je tvoj tjedni niz. Munja na vrhu pokazuje koliko dana zaredom pereš zube. Peri zube svaki dan i gledaj kako niz raste!" — [DALJE]
3. Anchor Tjedni zadaci card (bubble above it). Title "Tjedne misije 📋",
   body "Ovo su tvoje tjedne misije! Završi misiju i preuzmi nagradu!" — [DALJE]
4. Anchor Zubići chip (top-right; tail up-right). Title "Skupljaj Zubiće! 🦷",
   body "Zubiće dobivaš za pranje zuba, kvizove i misije. Njima kupuješ nove stvari u Trgovini!" — [DALJE]
5. Anchor streak chip (top-left; tail up-left). Title "Tvoj niz! ⚡",
   body "Ovdje vidiš svoj trenutni niz. Četkaj zube svaki dan kako bi bio što veći!" — [DALJE]
6. Anchor avatar. Title "Sve znaš!", body "Sad je red na tebe – pokažimo karijesu i bakterijama tko je šef!" — [ZAVRŠI]

### 3.6 Timer running — `Timer-ongoing.webp`
- Full-screen radial gradient `Cyan` (lighter centre), decorative floating translucent bubbles.
- Top: translucent pill with sparkle tooth + yellow "+25" (Zubići earned so far this session).
- Quadrant name, Display style, `BrushyBlue`, ALL CAPS: GORNJI DESNI / GORNJI LIJEVI /
  DONJI DESNI / DONJI LIJEVI.
- Centre: white circle (≈ 85% width) with teeth illustration; the current quadrant is cleaned
  progressively (plaque/stains fade), completed quadrants sparkle (white ✦).
  Quadrants are from the viewer's perspective: "desni" = right side of the image (mirror view).
- Bottom: big white circle with countdown "1:30" (Numeric) inside a thick ring (yellow track,
  `BrushyBlue` progress), glowing.
- Bottom-left round blue button with white X (abandon). Bottom-right round yellow button with
  pause icon (toggles to play).
- White band at the very bottom behind the buttons.

### 3.7 Timer finished — `Timer-end.webp`
- Same layout; title **"BRAVO!!!"**, sparkling clean teeth, chip "+100", timer "0:00".
- Auto-advances (≈ 2.5 s) or on tap.

### 3.8 Streak extended — `Streak_extended.webp`
- Full `Cyan` background. "BLISTAVO!" (Display, white).
- Celebrating Brushy (flying pose) with confetti.
- Two white cards: left ⚡ + streak number ("4"); right sparkle tooth + "+100" (yellow).
- Week strip (rounded cyan-light container): green checks / grey dashes for this week.
- Yellow **"NASTAVI"** full-width CTA.

### 3.9 Streak broken — `Streak_broken.webp`
- Full `Cyan` background. "Ups, niz je stao!" (Display, white).
- Sad Brushy.
- White card: pale lightning + grey "0" + grey "DANA" (Numeric).
- Week strip with dashes for missed days.
- Yellow **"Popravi utorak (200 🦷)"** CTA. Below: white text link "Kreni ispočetka – danas je novi dan!".

### 3.10 Laboratorij search — `Laboratory.webp`
- Child top bar (§2.1). White background.
- Left: doctor Brushy (lab coat, holding a test tube). Right: "BRZA PRETRAGA" heading +
  three cyan 3D pills with small food icon + white caps label: ČOKOLADA, JABUKA, SOK.
- "UPIŠI HRANU" (Title, centred), pill text field with cutlery icon.
- Yellow **"PRETRAŽI"** pill.
- Card "💡 ZNAŠ LI?" with a fact paragraph (Body, `TextPrimary`). Rotates randomly on
  each screen entry and on tap.
- Bottom nav.

### 3.11 Laboratorij result — `Laboratory_search-result.webp`
- Top bar. Pill showing cutlery icon + food name in caps ("JABUKA"), tap → back to search.
- Doctor Brushy thumbs-up (left). Right: **OCJENA ZA ZUBE** box (white, radius 20, 2 dp border in
  score colour) "10/10" large in score colour (green good / red bad).
- Property chips stacked: white pill, 1.5 dp border (green for good property, red for bad),
  caps Bold text ("IZVOR VLAKANA", "BOGATO VITAMINIMA", "JAČA ZUBE").
- Bottom nav.

### 3.12 Quiz map — `Quiz.webp`
- Child top bar. Chapter header card: `BrushyBlue` rounded card "Poglavlje 1" (Caption, light)
  / "Napad Šećerne Vile" (Title, white), divider, chapter icon (ice-cream) on the right.
- Zig-zag path of round 3D nodes (≈ 80 dp) connected by `BrushyBlue` lines:
  - completed: yellow node + white check
  - current: cyan node + white tooth icon
  - locked: grey node + white "?"
- Brushy (standing, cape) peeking from the right edge.
- Bottom nav.

### 3.13 Quiz level preview — `Quiz_quiz-loading.webp`
- Tapping the current node opens a cyan popover below it: level title ("Upoznaj neprijatelja",
  Bold, light) and white pill button **"POČNI +10 🦷"** (yellow text).

### 3.14 Quiz question — `Quiz_question.webp`
- Header (§2.2) without avatar. Progress bar (yellow on `YellowLight`, rounded, full width).
- Question text (QuizQuestion, centred).
- 2×2 grid of white answer cards (radius 20) with large picture + label.
- Hint pill (white, yellow outline): e.g. "Čime možemo maknuti ljepljive stvari sa zuba?"
- Bottom-left blue round X (quit), bottom-right yellow round pause.

### 3.15 Correct answer — `Quiz_correct-answer.webp`
- Question text is replaced by Brushy winking & pointing (encouraging).
- Chosen card: `GreenLight` fill, `Green` 2 dp border, confetti burst on its corners.
- Pill at bottom: sparkle tooth + "+5".
- Auto-advance after ≈ 1.5 s.

### 3.16 Incorrect answer — `Quiz_incorrect-answer.webp`
- Brushy standing (neutral). Correct card highlighted green; chosen card `RedLight` + red border.
- Bottom sheet `Red` with grabber: "Ups! Nije točno." (white Title), explanation (white Body),
  white pill **"DALJE"** (`BrushyBlue` text).

### 3.17 Quiz end — `Quiz_end.webp`
- White bg, celebrating Brushy with confetti, "BRAVO!!!" (Display, yellow).
- Two cards with coloured header strips: yellow "Zubići" → sparkle tooth "+35";
  green "Genijalno!" → green check box "5/5".
- Yellow **"NASTAVI"** CTA.

### 3.18 Store — `Shop.webp`
- Child top bar. Sections: "Efekti", "Pojasevi", "Krune", "Plaštevi", "Četkice" (Title, left).
- Each section: horizontal row of cards (≈ 110×130 dp, radius 18, 1.5 dp rarity border):
  icon, name (Bold), yellow price pill "500 🦷".
- Bottom nav.

### 3.19 Store item preview — `Shop_active-item.webp`
- Selected card gets a dark 2 dp border + elevated shadow.
- Bottom sheet (white, grabber): Brushy wearing the item (e.g. golden sparkles), item name,
  yellow **"KUPI (500 🦷)"**. Owned → "OPREMI" / "SKINI".

### 3.20 Parent PIN gate — `Parental-Control_access.webp`
- White bg. "‹ Natrag", "Unesite PIN", subtitle "PIN sprječava neovlašten pristup postavkama",
  4 circles, keypad.

### 3.21 Parental panel — `Parental-Control_dashboard.webp`
Plain white, parent-facing (black icons, compact text):
- "‹ Natrag".
- **Kalendar pranja** (donut-chart icon). Month label "travanj 2026." (lowercase month, Croatian).
  Card with 7-column grid of day circles (grey fill, number, 2 dp ring: green ≥2, yellow 1,
  red 0; future days: no ring). Month navigation chevrons (added).
- Text "Dijete je propustilo dan (bolest, put)? Možete ga oprostiti." + yellow pill
  **"Popravi niz"**.
- Divider. **Postavke** (gear): "Trajanje pranja zuba" segmented toggle **2 min | 3 min**;
  "Jutarnji podsjetnik" pill "08:00"; "Večernji podsjetnik" pill "20:00"; "Promijeni PIN".
- Divider. **Sigurnost** (shield): "Spremljeni podaci", "Politika privatnosti",
  red "Obriši sve podatke".

---

## 4. Screen ↔ image map

| Screen | Image |
|---|---|
| Welcome / role | `First-load-page.webp` |
| PIN setup | `Role-Roditelj (screen 1).webp` |
| Add child | `Role-Roditelj (screen 2).webp` |
| Dashboard | `Dashboard.webp` |
| Tutorial 1–6 | `Dashboard_instruction-1…6.webp` |
| Timer running / end | `Timer-ongoing.webp`, `Timer-end.webp` |
| Streak extended / broken | `Streak_extended.webp`, `Streak_broken.webp` |
| Laboratorij / result | `Laboratory.webp`, `Laboratory_search-result.webp` |
| Quiz map / preview | `Quiz.webp`, `Quiz_quiz-loading.webp` |
| Quiz question / correct / wrong / end | `Quiz_question.webp`, `Quiz_correct-answer.webp`, `Quiz_incorrect-answer.webp`, `Quiz_end.webp` |
| Store / preview | `Shop.webp`, `Shop_active-item.webp` |
| Parent PIN / panel | `Parental-Control_access.webp`, `Parental-Control_dashboard.webp` |

Screens with no image (level-up celebration, chapter picker, "ask a parent", privacy policy,
stored data, change PIN, empty search result) must be composed only from the patterns above.
