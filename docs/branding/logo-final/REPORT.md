# Namig · final logo review

**Decision proposed for approval.** Adopt the full winking tooth and the outlined “Brushy” with a smirk in the tail of the y. The owner selected the earlier Namig drawing as icon A in the child test. The finished drawing passed an independent design critique at **19/20**.

[Before sheet](proofs/before.png) · [After sheet](proofs/after.png) · [Three launcher masks](proofs/masks.png) · [Actual 512 px export](png/play-store-512.png) · [One-page usage sheet](usage-sheet.svg)

## Drawing decisions

- **Silhouette.** Two redraws were compared at 512, 48 and 24 px and in monochrome. The narrower crown and shorter, asymmetric smile retained the in-app character’s broad cheeks and two rounded roots. Ten cubic segments describe the final contour. The two halves mirror across x = 54, with horizontal tangents at the crown peaks and root tips.
- **Expression.** The original flat brow nearly touched the open eye. The redraw gives them roughly 5.7 units of clear space. The open eye remains a filled oval with a light catch. The wink, two brows and mouth use expanded round-ended curves with a nominal weight of 4.39 units. The lower brow stays level while the far end of the other lifts. The smirk rises on the wink side. The monochrome silhouette cuts out all five features and drops the catchlight so there is no loose island to weed.
- **Optical position.** The final fit included a 2.5% reduction and a downward shift of about 0.83 units. The tooth measures 56.55 × 55.57 on the 108 canvas. Its bounds are x = 25.73–82.28 and y = 27.53–83.10. Sampling the outline yielded a maximum radius of 32.86 about (54, 54), inside the 33-unit safe circle. The mask proof uses the central 72-unit launcher viewport at 192, 48 and 24 px. The Play icon uses the full square artboard.
- **Lettering.** Three rendered studies compared a lowered u terminal, a reshaped r shoulder and a returning y tail. The y kept its custom detail at small sizes, echoed the icon’s smile and left clear space above the u. All six letters came from the specified Nunito Black font. Pair adjustments in font units were Br −19, ru −3, us −13, sh −14 and hy −19. The y is the sole redrawn glyph. The tagline uses outlined Nunito SemiBold and preserves **Dvije minute. Nula svađe.**
- **Colour and lockups.** Full colour keeps the white tooth on a BrushyBlue tile, so it remains visible on white and pale sky. The one-colour and reverse lockups use the silhouette directly. Removing the old yellow accent leaves the name and expression readable in a single ink.

## Independent critic

The reviewer inspected the rendered colour and themed icons, the launcher masks and the lettering and lockups. Scores use the 0–2 scale and weights in the brief.

| Test | Score | Observation |
| --- | ---: | --- |
| 48 and 24 dp, double | 2 | The wink, rising mouth and two roots stay distinct. |
| One-colour silhouette | 2 | The face survives as openings in one ink. |
| Clearly Brushy, double | 2 | The broad tooth, oval eye and expressive brows recall the in-app guide. |
| Appeal at age ten, double | 2 | The asymmetry reads as a shared joke. This is the critic’s judgment, informed by the earlier child test. |
| White, sky and BrushyBlue | 2 | The tile holds on light fields and the white silhouette holds on blue. |
| Drawn from memory | 2 | Two roots, an oval eye, a wink and a crooked smile give a short drawing sequence. |
| Economical reproduction | 1 | The bridge above the raised brow needs a stitched proof at the intended embroidery size. |

All three gates passed. The owner’s child test covered the winning concept. The finished revision has received visual and technical review only.

## Delivery and verification

| Location | Contents |
| --- | --- |
| [master](master/) | icon.svg, foreground.svg, background.svg, monochrome.svg, wordmark.svg and nine lockup SVGs. Lockup names combine horizontal, stacked or tagline with full, one-colour or reversed. |
| [android](android/) | Three 108 dp VectorDrawables in drawable/ and ic_launcher.xml and ic_launcher_round.xml in mipmap-anydpi-v26/. The monochrome resource uses even-odd cutouts. |
| [png](png/) | play-store-512.png and icon-{48,72,96,144,192}.png. Nine @2x lockups measure 672 × 224, 512 × 376 or 672 × 240 px according to layout. |
| [USAGE.md](USAGE.md) and [usage-sheet.svg](usage-sheet.svg) | Clear space, digital and print minima, approved colours, placement and treatments to avoid. |
| [proofs](proofs/) | Before and after sheets from sheet.sh and the circle, squircle and rounded-square mask comparison. |
| [Finalists section](finalists-section/namig-final.dc.html) | Private canvas board source with the finished icon, wordmark and nine lockups inline. |

All production PNGs were rendered by the repository’s headless Chrome render.sh. Rendering at the exact output dimensions within a larger staging canvas, followed by a lossless crop, avoided partial transparency in small Chrome screenshots and preserved native lockup proportions. All six square PNGs passed opacity and corner-colour checks. The Android resources compiled and linked with the installed Android 35 SDK at minimum API 26.

## Open decisions

- **Approve the redraw and lettering for launcher rollout?** The files are staged under android/ for the owner and Claude to review. A rollout is a separate change.
- **What size will be embroidered?** The size limits in the usage guide are design specifications. Confirm the smallest embroidered application against a sample in the intended thread and fabric.
- **Private finalists canvas.** The third section is prepared locally. This session has no connected editor for the existing private Claude artifact. On publication, add namig-final.dc.html as a board to that same canvas, retain its existing boards and private audience, and give the new board a 1220 × 1170 preview.
