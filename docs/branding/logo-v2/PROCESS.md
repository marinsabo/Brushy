# Logo v2: remaining steps (owner's brief, 2026-12-04)

Done: 1 brief (`BRIEF.md`), 2 research (`RESEARCH.md`), 3 five concept teams (`face/ wink/ quadrant/
letter/ wildcard/`), 4 filter, first pass (`FILTER.md`). Render tools are in `tools/`; they run headless
Chrome with `--no-sandbox`.

## 5. All-candidates artifact
Publish a private artifact page, "Brushy logo – svi kandidati", with the claude-artifacts tools. Call its
`guide` tool first (intent "design", then the pages and design topics) and follow it. Put the SVGs inline
in the page, so nothing has to be converted to PNG. For every concept, grouped by team, show:
- the icon large, at 48 px and at 24 px;
- the monochrome version;
- the icon on white, on the sky gradient and on BrushyBlue;
- its filter score, a pass/cut badge and its one-line rationale (from each team's `RATIONALE.md`).

Give the owner the link and a 3-line summary.

## 6. Finalists artifact
Pick the 3 strongest, from different teams if possible (see the notes in `FILTER.md`). Publish a second
private artifact, "Brushy logo – finalisti", and make it look like a real pitch, not a contact sheet.
Show each finalist:
- as the icon at 512, 192, 48 and 24 px;
- on a mock Android home screen next to plain-shape stand-ins for popular kids' app icons;
- as a monochrome themed icon;
- as a wordmark lockup and as a lockup with the tagline "Dvije minute. Nula svađe.";
- on a sticker, a school letter header, a social avatar and a T-shirt.

Add a short "why this one" for each finalist, tied to the research. Also add a 5-minute test the owner can
run with real children: show the 3 icons on a phone and ask a few short questions. The children's answers
count more than our opinion. Check all Croatian copy with the `hr-lektor` agent. Give the link, then
**stop and ask the owner to choose. Never pick for them.** If they ask for changes, republish the same
artifact; don't make a new one.

## 7. Only after the owner chooses
Build the full set from §10 for the winner:
- an adaptive app icon (foreground, background and monochrome layers), with the Android sizes and the
  safe zone checked;
- the "Brushy" wordmark, outlined;
- an icon + wordmark lockup, and a lockup with the tagline;
- a 512 px Play Store icon;
- SVG masters plus PNG exports (use headless Chrome, `tools/render.sh`; ask before installing anything);
- a one-page logo usage sheet: clear space, minimum sizes, the allowed colour versions and the don'ts.

Add the final set as a third section of the finalists artifact. Don't replace the app's launcher icon
until the owner confirms.

## Rules
Artifacts stay private. Judge from the child's side first. Tell the owner roughly how big each step is
before starting it. Commit titles are plain sentences. Never push.
