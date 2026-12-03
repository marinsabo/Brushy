# Shop catalogue: the brand and story lead

Persona: brand and story. Brushy is a superhero tooth; Šećerna Vila is the friendly villain; the 66-day habit
plus the trip across Croatia is the plot. Binding inputs: RESEARCH.md I1-I15 and the avoid list, PRODUCT_SPEC §5, §9, §9a, §10,
BRAND_GUIDELINES §2 (villains are cute, never scary; no guilt; no "LIMITED!").

## Concept

**Štab: "Brushy's headquarters" is the shop.** The child does not buy a wardrobe, they build a hero's base and meet
the allies who join the fight against Šećerna Vila. Zubići (one currency, fixed visible prices) buy the things a
hero *wants* (allies, gadgets, room pieces, outfit). Behaviour unlocks the things a hero *earns* (lore, souvenirs,
titles, the map, the redeemed Vila), each with a named reason ("you brushed 7 evenings", I1). Everything is
deterministic and always buyable (I3, I4). After day 66 the story does not end: Šećerna Vila changes sides, the trip
continues, and the base becomes a place to curate and show (I10). Allies only cheer; none has hunger or sadness (I12).

## Economy basis

Earn rate (§5, to verify in code): ~100/session, one session/day plus quiz ~ 120/day, perfect child ~ 215/day, planning
figure **~150/day** = ~10 000 lifetime at day 66, ~18 000 at day 120. Tier ladder (replaces 500/1 500/4 000/10 000, I8):

| Tier | Price | Days at ~150/day | Role |
|---|---|---|---|
| T1 | 300 | 2 | First buy on day 1-3 (the free creation-day cape stays) |
| T2 | 800 | ~5 | Goal inside the first fortnight |
| T3 | 1 800 | ~12 | Mid goal, a set piece |
| T4 | 3 500 | ~23 | Long goal; top item reachable well inside 66 days (I8) |

## Catalogue (unlock: Z = Zubići, B = behaviour, free; art S = recolour/text/UI, M = one static sprite, L = animated or multi-state hero art)

### Saveznici (allies, live in the Štab and stand beside Brushy; reactions only joyful)

| # | Name | Pitch | Unlock | Price | Art |
|---|---|---|---|---|---|
| 1 | Vodica | A water drop, the evening "samo voda" buddy | B: 7 evenings brushed | free | M |
| 2 | Pjegica | A dalmatian pup | Z | T2 800 | M |
| 3 | Kuna Zlatnica | A marten (kuna is Croatia's old currency, so she "guards" your Zubići) | Z | T2 800 | M |
| 4 | Konac Zlatko | Floss as a rope-swinging sidekick | Z | T3 1 800 | M |
| 5 | Čuvar Molar | A big friendly molar bodyguard | Z | T3 1 800 | M |
| 6 | Sova Noćobdija | Owl on the evening shift | B: 20 evenings brushed | free | M |
| 7 | Vila Voćka | Šećerna Vila after she swaps sugar for fruit | B: day 66 diploma | free | L |

### Naprave (gadgets, skin the brushing screen and lab, no advantage)

| # | Name | Pitch | Unlock | Price | Art |
|---|---|---|---|---|---|
| 8 | Pješčani sat | The 2-minute timer as an hourglass | Z | T1 300 | S |
| 9 | Štit protiv sirupa | Shield against Vila's sticky syrup (quiz story) | Z | T2 800 | M |
| 10 | Vilin radar | Radar ring around the timer that "beeps" at each quadrant | Z | T3 1 800 | M |
| 11 | Lupa istraživača | Magnifier for the Laboratorij | B: 50 foods looked up | free | S |

### Štab (Brushy's base; a room scene of ~8 slots, items placed freely by the child, I6)

| # | Name | Pitch | Unlock | Price | Art |
|---|---|---|---|---|---|
| 12 | Štab (start room) | Plain starting room | B: profile created | free | L (once) |
| 13 | Polica za suvenire | Shelf where journey souvenirs stand | B: 7 days brushed | free | S |
| 14 | Zemljovid Hrvatske | Wall map, a pin appears at each stop reached | B: day 28 (trip starts) | free | M |
| 15 | Plakat "Tražena: Šećerna Vila" | Cute wanted poster | Z | T1 300 | S |
| 16 | Zastavica Brushyja | Pennant with the tooth logo | Z | T1 300 | S |
| 17 | Tepih zvjezdana staza | Rug | Z | T1 300 | S |
| 18 | Svjetionik-lampa | Lamp that glows in the evening | Z | T2 800 | M |
| 19 | Toranj štaba | Base upgrade: a tower with a window to the stop view | Z | T4 3 500 | L |

### Put od 66 dana (journey: behaviour only, never for sale)

| # | Name | Pitch | Unlock | Price | Art |
|---|---|---|---|---|---|
| 20 | Suveniri x6 | One shelf object per stop (Vukovar vodotoranj, Zagreb, Plitvice, Pula, Split, Dubrovnik) | B: stop reached (28/39/50/61/72/83) | free | M x6 |
| 21 | Novi stopovi x3 | Šibenik 94, Mljet 105, Osijek 116 ("home") with postcard and souvenir | B: brushed days | free | L x3 (scene) + M x3 |
| 22 | Titule x8 | "Tragač za osmijehom" (7), "Čuvar Slavonije" (Vukovar), "Čuvar Plitvica", ... "Heroj Dubrovnika" | B: milestones and stops | free | S (text) |
| 23 | Dosje: Šećerna Vila 1-6 | Lore pages (backstory, why she loves sugar); each page opens at a quiz chapter done | B: quiz chapters | free | S (text + 1 cameo each) |
| 24 | Album saveznika | Silhouette album, "3/7" per set, set-complete gives a small title | B: owning set items | free | S |

### Odjeća (existing 21 items, re-lored and a few new Croatian ones; one item per slot as now)

| # | Name | Pitch | Unlock | Price | Art |
|---|---|---|---|---|---|
| 25 | Existing 21 items, renamed into lore (e.g. Ledena kruna = "Kruna Sjevernog vjetra") | Keep art; reprice 300/800/1 800/3 500 | Z | T1-T4 | S (names) |
| 26 | Vezeni pojas (slavonski uzorak) | Folk embroidery belt | Z | T2 800 | S (recolour) |
| 27 | Plašt s kockicama | Red-white check cape | Z | T3 1 800 | S (recolour) |
| 28 | Kruna Plitvica | Waterfall-green crown | B: Plitvice stop | free | M |
| 29 | Plašt Jadrana | Sea-blue cape with waves | B: Split stop | free | S |
| 30 | Zlatni Brushy | Already planned | B: 66-day streak | free | existing |

Count: 7 allies, 4 gadgets, 8 room items, 5 journey/lore/album groups (about 25 individual pieces), 6 outfit lines. About 35 sellable or unlockable items.
Spend check: Zubići-only items outside the 21 sum to ~14 000; the 21 repriced add ~32 000. The child never "finishes the shop", but finishes **sets** (I5, I9).

## Progression: 0 - 66 - 120 days

| Phase | What happens | Reward mix |
|---|---|---|
| Day 0-3 | Free creation cape; Štab shown empty; first T1 buy (rug, poster, hourglass) in ~2 days; Vodica at 7 evenings | mostly Z, one B |
| Day 4-27 | Shelf (7 days), Sova (20 evenings), first allies at T2 and a T3 goal (Konac, Molar); Dosje pages 1-2 | 70 % Z, 30 % B |
| Day 28-65 | Map and trip start; a stop every ~11 days with postcard, souvenir, title; T4 Toranj as the long goal; Dosje 3-6 | 50 / 50, behaviour moments are the highlights |
| Day 66 | Diploma, Golden Brushy, Vila Voćka joins the Štab (she moves into the album as the 7th ally, set complete) | all B |
| Day 67-120 | Shop stays open but the focus is curating: rearrange Štab, wear titles, show the Štab to a parent or friend (screen "Brushy card"). Trip continues to Šibenik, Mljet, Osijek. Čuvar osmijeha keeps evening-only reminders; Z keeps flowing into T3/T4 outfit pieces | 30 % Z, 70 % B and curation |

Never removed: no item is lost on a missed day (I11); stops are brushed-day counts, not streaks (§9a).

## How it strengthens the brand

- One world: every item is Brushy, an ally, a Croatian place, or Vila. The shop becomes the story's trophy room, not a generic wardrobe, which no competitor tied to one toothbrush brand can copy.
- The friendly villain finally has an arc: she is the quiz antagonist, the poster joke, and at day 66 she changes sides. This reinforces "encouraging, never scary".
- Croatian specificity (dalmatinac, kuna, šokačka vez, Plitvice, Osijek as the home stop) plus the team's own city at the end of the trip: a strong parent and school talking point.
- Informational rewards: each free item names why you got it (I1), and surprise at stops is fixed and known afterwards (I2).
- Fits the offline rule: showing is done with a local "Brushy card" screen (I7), no trading.

## Risks

| Risk | Mitigation |
|---|---|
| Art load: 7 allies, 9 souvenirs, 3 new scenes, a room is real work | Build order: room + 2 allies + 3 T1 items, then allies and stops monthly; S-cost items first; reuse recolours (I13). Souvenirs can be emoji-style icons |
| Lore spoilers: Vila's turn can contradict "Šećerna Vila je poražena" in the quiz | Reuse "defeated" text: after 66 she returns as Voćka; check quiz copy with hr-lektor |
| Croatian symbols (šahovnica) have usage rules | Use a generic red-white check, avoid the coat of arms; confirm with the owner |
| Companions drifting into guilt (I12) | Reactions only to the child's action; no needs, no idle sadness; written rule |
| Reprice of the existing 21 items changes what current users paid | Grandfather ownership; no refunds needed, new prices only for unbought items |
| Too much behaviour gating feels like a task list | Cap B items per week; show reasons as congratulations, not as requirements; never advertise them as "do X to get Y" in advance except the map |
| Albums/titles for age 11 read as babyish | Names in a "hero" register (Titule, Dosje), not cute diminutives (I14) |
| Day 66+ content is thin if art slips | Day 94 and 105 stops are optional; the Štab curation loop works with what exists |
