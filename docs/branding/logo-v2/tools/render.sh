#!/bin/bash
# usage: render.sh in.svg out.png size [bg-colour]   -> PNG of the SVG at size×size px (headless Chrome)
in=$(realpath "$1"); out=$(realpath -m "$2"); sz=$3; bg=${4:-transparent}
d=$(mktemp -d); printf '<html><body style="margin:0;background:%s"><img src="file://%s" width="%s" height="%s" style="display:block"></body></html>' "$bg" "$in" "$sz" "$sz" > $d/p.html
google-chrome --headless=new --no-sandbox --user-data-dir=$d/u --disable-gpu --hide-scrollbars --default-background-color=00000000 --window-size=$sz,$sz --screenshot="$out" "file://$d/p.html" >/dev/null 2>&1
rm -rf $d; [ -f "$out" ] && echo "$out"
