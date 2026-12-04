#!/bin/bash
# usage: sheet.sh icon.svg icon-monochrome.svg out.png
# One PNG: full icon at 192/48/24 px on white, sky gradient and BrushyBlue, plus the mono layer
# themed (dark-on-light-tint) at 48 and 24, all at real pixel size. Open the PNG with the Read tool.
S=$(dirname "$0"); icon=$(realpath "$1"); mono=$(realpath "$2"); out=$(realpath -m "$3")
d=$(mktemp -d)
row(){ printf '<div style="display:flex;align-items:center;gap:16px;padding:12px;background:%s">' "$1"
  # adaptive icon: the launcher shows the centre 72 of the 108 canvas, here as a circle mask
  for s in 192 48 24; do b=$((s*108/72)); printf '<div style="width:%spx;height:%spx;border-radius:50%%;overflow:hidden;position:relative"><img src="file://%s" width="%s" height="%s" style="position:absolute;left:-%spx;top:-%spx"></div>' $s $s "$icon" $b $b $(((b-s)/2)) $(((b-s)/2)); done
  printf '</div>'; }
{ printf '<html><body style="margin:0;font:12px sans-serif">'
  row '#ffffff'; row 'linear-gradient(#ffffff,#B3F1FC)'; row '#2B72C9'
  printf '<div style="display:flex;align-items:center;gap:16px;padding:12px;background:#e8eef3">'
  for s in 48 24; do printf '<div style="width:%spx;height:%spx;border-radius:50%%;background:#cfe6f7;display:flex;align-items:center;justify-content:center;overflow:hidden"><img src="file://%s" width="%s" height="%s" style="flex:none;filter:brightness(0) invert(18%%) sepia(60%%) hue-rotate(180deg)"></div>' $s $s "$mono" $((s*108/72)) $((s*108/72)); done
  printf ' <span>mono themed 48 / 24</span></div></body></html>'; } > $d/p.html
google-chrome --headless=new --no-sandbox --user-data-dir=$d/u --disable-gpu --hide-scrollbars --window-size=360,960 --screenshot="$out" "file://$d/p.html" >/dev/null 2>&1
rm -rf $d; [ -f "$out" ] && echo "$out"
