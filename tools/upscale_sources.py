#!/usr/bin/env python3
"""Pre-upscale the low-resolution mascot sources with Real-ESRGAN (CPU).

Usage: upscale_sources.py <weights dir>   (needs RealESRGAN_x4plus.pth and
RealESRGAN_x4plus_anime_6B.pth from github.com/xinntao/Real-ESRGAN/releases)

- ~930 px painterly poses → x4plus → 1536 px squares (assets-source/processed/upscaled/<name>.png)
- Doctor Brushy only exists as ~170 px crops of the Figma exports → anime_6B (line art) x4.
"""
import sys
from pathlib import Path
from PIL import Image
sys.path.insert(0, str(Path(__file__).parent))
from upscale import load, upscale
from mascot_masks import SOURCES, PROC, WORK

ROOT = Path(__file__).resolve().parent.parent
SMALL = ["golden", "standing", "sad", "celebrating", "winking", "logo"]
# Figma export crops (x0, y0, x1, y1) around doctor Brushy.
DOCTORS = {
    "doctor": ("images/Laboratory.webp", (6, 92, 180, 270)),
    "doctor_thumbs": ("images/Laboratory_search-result.webp", (0, 186, 178, 372)),
}

wdir = Path(sys.argv[1])
out = PROC / "upscaled"
out.mkdir(parents=True, exist_ok=True)
only = sys.argv[2:]
m = load(wdir / "RealESRGAN_x4plus.pth")
for name in SMALL:
    if only and name not in only:
        continue
    im = upscale(m, Image.open(SOURCES[name]).convert("RGB"))
    im.resize((WORK, WORK), Image.LANCZOS).save(out / f"{name}.png")
    print(name, flush=True)
m = load(wdir / "RealESRGAN_x4plus_anime_6B.pth")
for name, (src, box) in DOCTORS.items():
    if only and name not in only:
        continue
    upscale(m, Image.open(ROOT / src).convert("RGB").crop(box)).save(out / f"{name}.png")
    print(name, flush=True)
