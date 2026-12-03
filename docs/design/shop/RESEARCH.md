# Shop and reward design: research brief

Input for the "Shop and reward design department" (docs/BACKLOG.md). All sources accessed 2026-12-03.
Evidence grade: **A** = peer-reviewed or official text, **B** = industry/official summary, **C** = commentary or
practitioner blog. Where I found no good evidence I say so instead of filling the gap.

Brushy today (PRODUCT_SPEC §5, §9a, §10): append-only Zubići ledger; +25 per quadrant, max 2 rewarded sessions/day,
+15/day Pitanje dana, +40 weekly task, +150 dentist visit; 21 cosmetic items in 5 categories x 4 rarities priced
500 / 1 500 / 4 000 / 10 000; one savings goal; postcards on the Put od 66 dana; no real money, no network.
Rough earn rate (assumes 4 quadrants per session, to be checked in code): ~100/session, up to ~215/day, so a Common
item is ~3 days, Rare ~8, Epic ~20, Legendary ~47 days for a perfect child and ~100 days at one session a day.

## Q1. What 7-11 year olds value in collectible/cosmetic rewards

| Finding | Evidence | Grade |
|---|---|---|
| Collecting is common in middle childhood; motives are order, ownership, control, identity, and (increasingly with age) emotional/psychosocial | [Princeton thesis, 95 children](https://theses-dissertations.princeton.edu/entities/publication/390b43e6-3bf8-4b67-98c7-3eaddad4b59e); [Psychology Today, Root-Bernstein](https://www.psychologytoday.com/au/blog/imagine-that/201107/collecting-a-connection-between-playing-and-learning) | C (thin) |
| Completion drive: a visible record of progress (Pokédex) and a "nearly done" set pull harder; collecting is the core loop of Pokémon | [Press Start 2017](https://press-start.gla.ac.uk/press-start/article/download/64/56/440); [Game design blog](https://gamedesign.hongmoe.com/?p=141) | C |
| Sticker albums work socially: duplicates force swapping, owning the album gives belonging and talk topics at school | [UBS kids' finance guide](https://www.ubs.com/ch/en/services/guide/financial-education-kids/articles/why-kids-collect-benefits.html); [Valora](https://stories.valora.com/en/?p=11065); [LRB](https://lrb.co.uk/blog/2018/june/swapsies-and-shinies) | C |
| Tweens (8-12) are drawn to open worlds where they create, explore, connect (Minecraft, Roblox); 46% of 8-11s talk to friends while playing | [YPulse Tweens Gaming 2026, n=1 500 US/CA](https://www.ypulse.com/r/tweens-gaming); [GWI](https://www.gwi.com/blog/kids-relationship-with-video-games) | B |
| Toca Boca's own pitch: no rules, scores, timers or levels; child owns the story. Parent guides note some kids exhaust novelty in weeks | [Toca Boca](https://tocaboca.com/magazine/open-ended-play/); [Screenwise](https://screenwiseapp.com/guides/the-parents-guide-to-toca-boca-games-why-theyre-the-gold-standard) | C (company claim) |
| Animal Crossing satisfies autonomy, relatedness, competence through decorating (adult samples); child evidence only commentary | [Frontiers 2022](https://frontiersin.org/articles/10.3389/fpsyg.2022.800683/pdf) | B (adults) |
| Games appeal because they satisfy competence, autonomy, relatedness (SDT model) | [Przybylski, Rigby, Ryan 2010](https://repository.essex.ac.uk/7228/) | A |
| Ages 6-12 = "industry vs inferiority": children build identity through competence at valued skills; effort-based rewards help persistence | [Simply Psychology](https://www.simplypsychology.org/erikson-industry-vs-inferiority.html) | C (textbook theory) |
| Possession raises valuation: endowment effect found in 5-10 year olds (Harbaugh 2001, details thin) | [Hood et al. 2016](https://pure.mpg.de/pubman/item/item_2261691_5/component/file_2261689/Hood_Picture_Cognition_2016.pdf); [Plymouth](https://pearl.plymouth.ac.uk/handle/10026.1/16592?show=full) | B (thin) |
| Virtual pets/companions: attachment and caregiving appeal; the "we work for them" inversion; ethics concern about guilt/neglect loops | [Tamagotchi effect overview](https://Www.Wikipedia.org/wiki/Tamagotchi_effect); [narrative review, Curr Psychol 2022](https://link.springer.com/article/10.1007/s12144-022-03792-7) | B/C |

**Age differences (weakest area, no direct 7 vs 9 vs 11 comparison found):**

| Age | What the evidence supports | Source |
|---|---|---|
| ~7 | Simple spending strategies, immediate gratification; challenge over competition (5th graders); girls' gaming peaks 9-10 (industry data) | [PMC spendthrift/tightwad 5-10 y](https://pmc.ncbi.nlm.nih.gov/articles/PMC6178823/); [Olson review via search](https://d.lib.msu.edu/etd/33115/OBJ/download); [Viacom UK](https://internationalinsights.viacom.com/post/kids-and-gaming-in-the-uk/) |
| ~9 | Collecting peak, sets and swapping; goal-keeping while spending starts | same + UBS/Valora above |
| ~11 | Competition and peer status matter more; wants "not for little kids"; more nuanced game aesthetics | [Game Developer: developmental game aesthetics](https://www.gamedeveloper.com/business/children-and-their-desired-game-experiences-a-developmental-look-at-game-aesthetics) (theory) |
Treat the table as hypotheses for the persona teams, not facts.

## Q2. Reward design for habit formation and motivation

| Finding | Evidence | Grade |
|---|---|---|
| Habit plateau: median 66 days to peak automaticity, range 18-254 (modelled); simple actions faster; one missed day has little effect. Adults (mean age 27), self-report | [Lally 2010 via UCL](https://www.ucl.ac.uk/epidemiology-health-care/research/behavioural-science-health/research/healthy-habits/science-of-habits); [BPS Digest](https://bps.org.uk/research-digest/how-form-habit); [PMC](https://pmc.ncbi.nlm.nih.gov/articles/PMC3505409/) | A (adults) |
| Over-justification: preschoolers promised a reward for drawing later drew less; **unexpected** reward and no reward did not differ | [Lepper, Greene, Nisbett 1973](https://link.springer.com/article/10.1007/BF03394906) (secondary summary) | A |
| Meta-analysis, 128 studies: tangible, expected, completion/performance-contingent rewards undermine intrinsic motivation (d about -0.28 to -0.40), more so in children; verbal positive feedback raises it (d about +0.31/+0.33) | [Deci, Koestner, Ryan 1999](https://pubmed.ncbi.nlm.nih.gov/10589297/) (read abstract and excerpts only) | A |
| Counter-view: rewards are mostly harmless; negative effects concentrate in high-interest tasks with tangible, expected, loosely tied rewards (Cameron & Pierce). Brushing is a low-interest task, so the risk is smaller than for drawing | same Deci page, search summary | A (disputed) |
| Cognitive evaluation theory: every reward has an informational side (competence) and a controlling side; design for information | [Deci et al. 2001](https://selfdeterminationtheory.org/SDT/documents/2001_DeciKoestnerRyan.pdf) | A |
| Token economies change classroom behaviour (K-5, large effects, 24 studies) but maintenance/generalisation after removal is weak | [Meta-analysis 2021](https://pubmed.ncbi.nlm.nih.gov/34784784/) | A |
| Praise for effort/process beats praise for ability (5th graders): more challenge-seeking | [Mueller & Dweck 1998](https://www.columbia.edu/cu/psychology/courses/3615/Readings/Mueller_Dweck.pdf) | A |
| Gamified oral-health interventions (41 studies) improve engagement and hygiene, moderate risk of bias, no clear data on decay | [JMIR 2025 review](https://www.ncbi.nlm.nih.gov/pmc/articles/PMC12627974/) | A (weak) |
| Duolingo (adults): streak wager (spend currency to commit 7 days) raised D7 retention +14%; critics: users do the shortest lesson to keep a streak; streak freeze is paid with currency | [Duolingo engineering blog](https://blog.duolingo.com/how-duolingo-streak-builds-habit) | B (company) |
| Fixed vs variable rewards: I found no child-specific trial. Variable rewards are the loot-box mechanism and are what regulators target (Q2b) | n/a | gap |

### Q2b. Loot boxes, dark patterns, regulation

| Rule / evidence | What it means for Brushy | Source |
|---|---|---|
| DSA Art. 28 guidelines (14 Jul 2025): minors should not meet loot boxes or gambling-like mechanics; avoid intermediate virtual currencies; avoid engagement-driven design such as "virtual rewards" timed to regain attention. Voluntary but the Commission's benchmark | Randomised drops: no. Re-engagement notifications tied to rewards: no. Brushy has one currency, which is fine | [Commission](https://digital-strategy.ec.europa.eu/en/library/commission-publishes-guidelines-protection-minors); [Hunton](https://www.hunton.com/privacy-and-cybersecurity-law-blog/european-commission-issues-guidelines-on-the-protection-of-minors) (B) |
| CPC Network key principles on in-game currencies (21 Mar 2025): Star Stable case, "pressuring techniques" such as time-limited offers aimed at children; avoid mixing currencies and multi-step exchanges. Principles cover bought currency; earn-only currency is out of scope | No FOMO timers, no rotating "leaving soon" shop. Our currency is earn-only, so out of scope but we should follow the spirit | [Reed Smith Q&A](https://www.reedsmith.com/articles/qas-on-the-eu-consumer-protection-authorities-joint-guidance-paper/); [Bird & Bird](https://www.twobirds.com/en/insights/2025/european-move-towards-protecting-users-from-harmful-practices-in-video-games-eu-consumer-protection) (B) |
| UK ICO Age-Appropriate Design Code, standard 13 "nudge techniques": do not nudge children toward weaker privacy; use nudges toward wellbeing (breaks); the 2019 draft named streaks and reward loops; ICO games guidance: avoid FOMO rewards | Streak is in the app already: keep it forgiving, never guilt-based | [ICO standard 13](https://ico.org.uk/for-organisations/uk-gdpr-guidance-and-resources/childrens-information/childrens-code-guidance-and-resources/age-appropriate-design-a-code-of-practice-for-online-services/13-nudge-techniques/); [IAPP on draft](https://iapp.org/news/a/ico-bans-use-of-nudge-techniques-in-new-draft-guidelines/); [ICO games, 2023](https://ico.org.uk/about-the-ico/media-centre/news-and-blogs/2023/02/new-guidance-to-industry-issued-for-game-developers-on-protecting-children) (A/B) |
| UK government (2022): loot boxes associated with harm, causation not shown; children should not buy them without parental approval; industry principles instead of law | Association only; still, no reason to take the risk | [GOV.UK response](https://gov.uk/government/consultations/loot-boxes-in-video-games-call-for-evidence/outcome/government-response-to-the-call-for-evidence-on-loot-boxes-in-video-games) (A) |
| Loot-box spending correlates with problem gambling, incl. 16-18 year olds (n=1 155); all studies cross-sectional | Justification, not proof | [Zendle et al. 2019](https://www.ncbi.nlm.nih.gov/pmc/articles/PMC6599795/); [meta-analysis](https://pmc.ncbi.nlm.nih.gov/articles/PMC8794181) (A) |
| 5Rights "Disrupted Childhood": streaks and persuasive design cost children; streak restore for money is a named pattern | Brushy's paid-with-Zubići streak repair (-200) must stay optional and never shame | [5Rights](https://5rightsfoundation.com/in-action/disrupted-childhood-the-cost-of-persuasive-technology.html) (B) |
| Brawl Stars removed loot boxes Dec 2022 for deterministic unlocks; revenue later up 8.8x with other changes (causality unclear) | Fixed, known prices are commercially survivable | [Game Developer](https://gamedeveloper.com/business/supercell-pulls-loot-boxes-from-brawl-stars-in-favor-of-deterministic-rewards-); [MobileGamer](https://mobilegamer.biz/supercell-explains-brawl-stars-big-comeback-from-an-all-time-low-to-8-8x-revenue/) (B) |

## Q3. Economy design for kids' apps

| Finding | Evidence | Grade |
|---|---|---|
| Economy = currencies, faucets, sinks, converters; inflation starts when earn sources grow and sinks do not | [Unity guide](https://unity.com/resources/game-economy-design-guide); [Android Developers](https://android-developers.googleblog.com/2015/10/virtual-currency-sources-and-sinks.html?hl=en) | C |
| Surplus fix: add things to spend on or cut earn rate; spending lags earning, so changes show late | Android Developers, same | C |
| Patience grows with age but 8-12 year olds still favour instant rewards; older children plan to save while spending | [Psychology Today summary](https://www.psychologytoday.com/intl/blog/biology-development-and-behavior/202402/the-development-of-time-preferences-in-children); [Vohs et al. 2024 JECP](https://carlsonschool.umn.edu/sites/carlsonschool.umn.edu/files/2026-01/vohs-et-al-2024-jecp-imagining-future-saving.pdf); [PMC 6178823](https://pmc.ncbi.nlm.nih.gov/articles/PMC6178823/) | B/A |
| No published price-tier benchmarks for kids' earn-only currencies found. Price ladder below is an inference, not evidence | n/a | gap |

Implication for tiers (inference): a first purchase within 1-3 days, a mid goal in about 1-2 weeks, a long goal in about
a month; 10 000 at ~47-100 days sits beyond the 66-day habit window and creates grind for the average child.

## Q4. Constraints

| Constraint | Consequence | Source |
|---|---|---|
| Offline, no accounts, no network | No trading, leaderboards or live events; "social proof" must be local (parent, sibling, school-day show-and-tell, shareable-by-hand things) | PRODUCT_SPEC; CLAUDE.md |
| No real money | Out of scope of the CPC currency principles; DSA/ICO spirit still applies (no FOMO, no randomness) | Q2b |
| Small team, cheap art | Layered paper-doll sprites with palette swaps give many variants from few drawings | [itch.io dev notes](https://itch.io/post/14616073); [palette-swap assets](https://itch.io/tools/15-dollars-or-less/tag-character-customization/tag-sprite-layering) (C) |
| Renderer already layers items on Brushy (MascotRenderer, Cosmetics.kt) | Recolours and new-slot items cost less than new animated effects | repo |

## Design insights

| # | Insight | Evidence |
|---|---|---|
| I1 | Make rewards informational, not a wage: an item should say "you did this" (66 days, a quiz level, a dentist visit), not "you bought this with brushing". Tie some items to a behaviour milestone with a named reason | Deci 1999; Deci 2001 (informational vs controlling) |
| I2 | Surprise gifts are safe, contingent promised ones risk over-justification: keep at least some unannounced rewards (milestone gift, postcard) that are fixed and known afterwards, never random | Lepper 1973 |
| I3 | No randomness anywhere: fixed price, visible catalogue, no mystery packs, no pity timers. This is also the regulators' line | DSA Art. 28 guidelines; Zendle 2019; Brawl Stars 2022 |
| I4 | Kill FOMO: no rotating stock, no countdowns, no "last chance". Everything stays buyable forever | CPC Star Stable finding; ICO games guidance |
| I5 | Completion needs a visible set: grouped collections with empty silhouettes and "3/6" progress, not a flat grid. Sets must be finishable (6-8 items), not 21 loose items | Press Start 2017; Pokédex mechanic (C) |
| I6 | Ownership grows with identity: let the child name, arrange or pose what they own (Brushy's room, a shelf, a favourite) so possession becomes "mine", not just "bought" | Endowment effect 5-10 y (thin); Toca Boca/Animal Crossing (C) |
| I7 | Without a network, social proof must be local and handmade: a printable/screen "Brushy card", a shelf the child shows a friend or parent. Swap-style desire can be met by showing, not trading | Panini swapping commentary (C); Valora |
| I8 | Use a smooth price ladder with a near goal always visible: first buy in 1-3 days, a goal every ~1-2 weeks, a top goal inside ~50-66 days for an average child. Today's 10 000 is out of range for a one-session-a-day child (~100 days) | Time-preference data; inference from §5 |
| I9 | Prefer sinks that are items to want over grinds: more things at the same low-mid price beat one huge price. Earn-only currency inflates silently if the earn rate is not paired with enough things to buy | Unity / Android Developers (C) |
| I10 | After day 66 the reward must change character: from buying to caring, showing and curating (Čuvar osmijeha, journey postcards, titles). Token economies lose effect when removed; plan the fade, do not rely on the shop | Token-economy meta-analysis 2021; Lally 2010; BACKLOG 66-day plan |
| I11 | Reward effort and routine, not perfection: praise the process (full 2 minutes, evening brush) and keep missed days cheap (one missed day barely hurts habit formation); never take items away | Mueller & Dweck 1998; Lally 2010; ICO nudge standard |
| I12 | Companions and a room give the strongest identity, but keep them guilt-free: no hunger bar, no "Brushy is sad", no decay. Attachment can be built with care that cannot fail | Tamagotchi literature (B/C); DSA engagement guidance |
| I13 | Cheap art strategy: one body/slot system with palette recolours, per-set theme and a few "hero" pieces drawn by hand; spend the art budget on the end-of-set and 66-day moments, not on 21 equal items | itch.io layered-sprite practice (C); renderer in repo |
| I14 | Design for 3 ages in one catalogue: 7 likes cute, simple, immediate (animals, sparkles); 9 likes sets and rarity feel; 11 wants something "not babyish" and a way to show skill (titles, hard-earned items). Tiers can map to these without extra systems. Hypothesis, needs testing with children | Olson/Viacom/developmental-aesthetics sources (weak) |
| I15 | Keep currency count at one and the rules sayable in one sentence for a 7 year old ("every brushing gives Zubići; buy what you want"). Avoid exchange chains | CPC principles; DSA "avoid intermediate currencies" |

## Things to avoid

| Avoid | Why |
|---|---|
| Loot boxes, mystery packs, gacha, pity timers | DSA Art. 28 guidelines; gambling association; ICO and UK position |
| Time-limited stock, countdowns, seasonal exclusives | CPC Star Stable "pressuring techniques"; FOMO |
| Real-money purchases, any second or bought currency | Project rule; CPC principles |
| Items that give an advantage (extra Zubići, streak shields sold as power) | Pay-to-win logic even without money; turns informational reward into controlling |
| Guilt loops: sad Brushy, wilting items, pet hunger | Tamagotchi ethics; ICO nudge standard |
| Losing or repossessing items on a missed day | Contradicts spec ("total never goes down"); habit science says one miss is harmless |
| Making the shop the reason to brush (only shop messaging in notifications) | Over-justification; DSA guidance on reward-timed notifications |
| 10 000-class prices that need ~100 days | Grind; falls outside the 66-day habit window |
| Competitive ranks or comparison between children | Needs a network; ICO/5Rights concerns; unfair for low-engagement kids |
| Claims that rewards "cause" good teeth | Reward charts change behaviour (token meta-analysis), not clinical outcome |

## Gaps and caveats

- No direct 7 vs 9 vs 11 evidence; age table is for persona teams to challenge.
- No child-specific trial on fixed vs variable rewards (regulatory argument only).
- No price-tier benchmarks for earn-only kids' currencies.
- Several figures come from abstracts or secondary summaries (Deci 1999, Lepper 1973, Lally 2010); verify before quoting numbers in public copy.
- Habit evidence is from adults.
- I did not check the app's per-session quadrant count; verify the earn-rate estimate in code.

## Sources (all accessed 2026-12-03)

Regulation: [DSA minors guidelines](https://digital-strategy.ec.europa.eu/en/library/commission-publishes-guidelines-protection-minors) | [Hunton](https://www.hunton.com/privacy-and-cybersecurity-law-blog/european-commission-issues-guidelines-on-the-protection-of-minors) | [Reed Smith CPC](https://www.reedsmith.com/articles/qas-on-the-eu-consumer-protection-authorities-joint-guidance-paper/) | [Bird & Bird](https://www.twobirds.com/en/insights/2025/european-move-towards-protecting-users-from-harmful-practices-in-video-games-eu-consumer-protection) | [ICO nudge](https://ico.org.uk/for-organisations/uk-gdpr-guidance-and-resources/childrens-information/childrens-code-guidance-and-resources/age-appropriate-design-a-code-of-practice-for-online-services/13-nudge-techniques/) | [ICO games 2023](https://ico.org.uk/about-the-ico/media-centre/news-and-blogs/2023/02/new-guidance-to-industry-issued-for-game-developers-on-protecting-children) | [IAPP](https://iapp.org/news/a/ico-bans-use-of-nudge-techniques-in-new-draft-guidelines/) | [GOV.UK loot boxes](https://gov.uk/government/consultations/loot-boxes-in-video-games-call-for-evidence/outcome/government-response-to-the-call-for-evidence-on-loot-boxes-in-video-games) | [5Rights](https://5rightsfoundation.com/in-action/disrupted-childhood-the-cost-of-persuasive-technology.html)

Motivation and habits: [Deci 1999](https://pubmed.ncbi.nlm.nih.gov/10589297/) | [Deci 2001](https://selfdeterminationtheory.org/SDT/documents/2001_DeciKoestnerRyan.pdf) | [Lepper 1973](https://link.springer.com/article/10.1007/BF03394906) | [Mueller & Dweck](https://www.columbia.edu/cu/psychology/courses/3615/Readings/Mueller_Dweck.pdf) | [Przybylski 2010](https://repository.essex.ac.uk/7228/) | [Lally 2010 (UCL)](https://www.ucl.ac.uk/epidemiology-health-care/research/behavioural-science-health/research/healthy-habits/science-of-habits) | [Lally PMC](https://pmc.ncbi.nlm.nih.gov/articles/PMC3505409/) | [Token economy meta](https://pubmed.ncbi.nlm.nih.gov/34784784/) | [Gamified oral health](https://www.ncbi.nlm.nih.gov/pmc/articles/PMC12627974/) | [Duolingo streak](https://blog.duolingo.com/how-duolingo-streak-builds-habit)

Children and collecting: [Princeton thesis](https://theses-dissertations.princeton.edu/entities/publication/390b43e6-3bf8-4b67-98c7-3eaddad4b59e) | [Psychology Today](https://www.psychologytoday.com/au/blog/imagine-that/201107/collecting-a-connection-between-playing-and-learning) | [Press Start](https://press-start.gla.ac.uk/press-start/article/download/64/56/440) | [UBS](https://www.ubs.com/ch/en/services/guide/financial-education-kids/articles/why-kids-collect-benefits.html) | [Valora](https://stories.valora.com/en/?p=11065) | [YPulse](https://www.ypulse.com/r/tweens-gaming) | [GWI](https://www.gwi.com/blog/kids-relationship-with-video-games) | [Toca Boca](https://tocaboca.com/magazine/open-ended-play/) | [Frontiers Animal Crossing](https://frontiersin.org/articles/10.3389/fpsyg.2022.800683/pdf) | [Simply Psychology](https://www.simplypsychology.org/erikson-industry-vs-inferiority.html) | [Hood 2016](https://pure.mpg.de/pubman/item/item_2261691_5/component/file_2261689/Hood_Picture_Cognition_2016.pdf) | [Tamagotchi review](https://link.springer.com/article/10.1007/s12144-022-03792-7) | [Game aesthetics](https://www.gamedeveloper.com/business/children-and-their-desired-game-experiences-a-developmental-look-at-game-aesthetics)

Economy and art: [Unity economy guide](https://unity.com/resources/game-economy-design-guide) | [Android Developers](https://android-developers.googleblog.com/2015/10/virtual-currency-sources-and-sinks.html?hl=en) | [Time preferences](https://www.psychologytoday.com/intl/blog/biology-development-and-behavior/202402/the-development-of-time-preferences-in-children) | [Vohs 2024](https://carlsonschool.umn.edu/sites/carlsonschool.umn.edu/files/2026-01/vohs-et-al-2024-jecp-imagining-future-saving.pdf) | [PMC 6178823](https://pmc.ncbi.nlm.nih.gov/articles/PMC6178823/) | [Zendle 2019](https://www.ncbi.nlm.nih.gov/pmc/articles/PMC6599795/) | [Loot-box meta](https://pmc.ncbi.nlm.nih.gov/articles/PMC8794181) | [Brawl Stars](https://gamedeveloper.com/business/supercell-pulls-loot-boxes-from-brawl-stars-in-favor-of-deterministic-rewards-) | [itch.io sprite layering](https://itch.io/tools/15-dollars-or-less/tag-character-customization/tag-sprite-layering)
