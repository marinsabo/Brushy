# Codex job: build a showcase page for the finished Namig logo

You already built the final logo in `docs/branding/logo-final/` (masters, Android layers, PNGs, lockups,
USAGE.md, REPORT.md, usage-sheet.svg). Now build a polished showcase that lets the owner see everything
you made, as a Claude Design canvas. Claude will publish your files; you only write them.

## Output
Write the files to `docs/branding/logo-final/artifact/project/`:
- `canvas.json` in exactly this shape: `{"v":3,"createdOnFiles":{"v":1,"at":"<UTC now ISO>"},"title":"Brushy logo – završni znak","launch":{"view":"canvas"},"pages":[],"boards":{...},"order":[...],"notes":{},"designSystems":[]}`.
  Each board entry looks like `{"x":..,"y":0,"w":1440,"h":<height>,"title":"<Croatian name>"}`. Put the boards in
  one row with an 80 px gap between them. `Main.dc.html` comes first.
- One `.dc.html` file per board. Copy the page skeleton exactly from `page()` in
  `docs/branding/logo-v2/tools/artifacts/gen.py`. Keep the `<script src="./support.js"></script>` line, the
  `<x-dc>` wrapper, the `<helmet>` with the Nunito Google Fonts link, and the `<script type="text/x-dc" data-dc-script data-props='{"$preview":{"width":W,"height":H}}'>`
  block with `class Component extends DCLogic { renderVals() { return {}; } }`.

## Format rules (if you break one, the page fails silently)
- Inline every SVG in the HTML. No `<img>` tags, no external files, no data: URIs, and no network access except the Nunito link.
  Strip `id` attributes and comments from inlined SVGs, and make every `id` unique if a `url(#..)` needs one.
- Give each board's root div a fixed width of 1440 px and a fixed height equal to its `h`. Use inline `style="..."` only, and lay
  things out with flex or grid plus `gap`. Close every element and quote every attribute. No `{{` anywhere.
- Add `aria-hidden="true"` to decorative SVGs, and `role="img" aria-label="..."` to the main logo SVGs.
- Write all text in Croatian (standard Croatian, short sentences), with `lang="hr"`. Keep each file under about 200 KB.
- Size every board so its content fits with a margin. If you're unsure, make it too tall rather than clipped.

## Boards (each must look like a real brand book, not a contact sheet)
1. `Main.dc.html`: the cover. The Namig icon large, the horizontal lockup, the tagline "Dvije minute. Nula svađe."
   and 3 short lines on what changed from the concept (taken from REPORT.md).
2. `prije-poslije.dc.html`: the concept and the final side by side at 512, 192, 48 and 24 px, plus the old
   lockup next to the new one.
3. `ikona.dc.html`: the adaptive icon layers (background, foreground, monochrome), the circle, squircle and
   rounded-square masks, the 66/108 safe zone drawn as an overlay, and a themed monochrome icon at 48 and 24 px.
4. `natpis.dc.html`: the outlined wordmark large, the custom "y" touch close up, and all 9 lockups (horizontal,
   stacked and tagline × full colour, one colour and reversed), each on the right background.
5. `primjena.dc.html`: a phone home screen with plain stand-in icons, the Play Store listing tile, a sticker, a
   school letter header in colour and as a greyscale photocopy, a social avatar, and a T-shirt.
6. `pravila.dc.html`: the usage rules from USAGE.md and usage-sheet.svg: clear space, minimum sizes, allowed
   colours (with their hex values) and the don'ts, each shown as a small crossed-out example.

## Rules
- Before you finish, render every board in headless Chrome and look at the PNGs: check for clipping, overlaps and
  broken SVGs. Put the HTML in a `mktemp -d` folder, because Chrome can't read hidden scratch paths. Serve
  `support.js` as an empty file next to it, then replace the `<x-dc>` tags with divs for the preview only.
  Fix any problems you find.
- Don't change the logo files, the app code or the launcher icon. Don't commit or push.
- Final report (short): the board list with their sizes, and anything that didn't fit.
