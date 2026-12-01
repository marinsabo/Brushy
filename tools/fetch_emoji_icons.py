#!/usr/bin/env python3
"""Fetch Noto Emoji PNGs for content icon keys that have no drawable yet.

Scans app/src/main/assets/content/*.json for strings like "u1f34e" or "u1f9d1_200d_1f4bb"
(Noto codepoint keys) and, for each key without res/drawable-nodpi/ic_<key>.webp, downloads
https://raw.githubusercontent.com/googlefonts/noto-emoji/main/2D/png/128/emoji_<key>.png
(Apache-2.0) and writes ic_<key>.webp. Noto drops U+FE0F from file names, so a key containing
_fe0f is retried without it. Safe to re-run; existing drawables are left alone.

Usage: fetch_emoji_icons.py [--force]
"""
import io
import json
import re
import sys
import urllib.error
import urllib.request
from pathlib import Path
from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
CONTENT = ROOT / "app/src/main/assets/content"
DRAW = ROOT / "app/src/main/res/drawable-nodpi"
BASE = "https://raw.githubusercontent.com/googlefonts/noto-emoji/main/2D/png/128/emoji_{}.png"
KEY = re.compile(r"^u[0-9a-f]{4,5}(_[0-9a-f]{4,5})*$")


def keys():
    found = set()

    def walk(v):
        if isinstance(v, dict):
            for x in v.values():
                walk(x)
        elif isinstance(v, list):
            for x in v:
                walk(x)
        elif isinstance(v, str) and KEY.match(v):
            found.add(v)

    for f in sorted(CONTENT.glob("*.json")):
        walk(json.loads(f.read_text(encoding="utf-8")))
    return sorted(found)


def fetch(key):
    names = [key]
    if "_fe0f" in key:
        names.append(key.replace("_fe0f", ""))
    for n in names:
        try:
            with urllib.request.urlopen(BASE.format(n), timeout=30) as r:
                return r.read()
        except urllib.error.HTTPError as e:
            if e.code != 404:
                raise
    return None


def main():
    force = "--force" in sys.argv
    DRAW.mkdir(parents=True, exist_ok=True)
    ks = keys()
    missing, done = [], 0
    for k in ks:
        dst = DRAW / f"ic_{k}.webp"
        if dst.exists() and not force:
            continue
        data = fetch(k)
        if data is None:
            missing.append(k)
            continue
        Image.open(io.BytesIO(data)).convert("RGBA").save(dst, "WEBP", lossless=True, method=6, exact=False)
        done += 1
    print(f"{len(ks)} keys, {done} downloaded, {len(missing)} not found in Noto")
    for k in missing:
        print("  missing:", k)
    return 1 if missing else 0


if __name__ == "__main__":
    sys.exit(main())
