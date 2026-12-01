#!/usr/bin/env python3
"""Step 1 of the mascot pipeline: background masks with BiRefNet (rembg 'birefnet-general').

Each source is resized to a 1536 px working square (Real-ESRGAN pre-upscaled copies are used
when present in assets-source/processed/upscaled/) and its alpha mask is cached in
assets-source/processed/mascot_masks/<name>.png. Re-run with --force to recompute.
"""
import sys
from pathlib import Path
from PIL import Image
from rembg import new_session, remove

ROOT = Path(__file__).resolve().parent.parent
AV = ROOT / "assets-source/avatar"
AI = ROOT / "assets-source/icons/AI generated"
PROC = ROOT / "assets-source/processed"
WORK = 1536

SOURCES = {
    **{f"level_{i}": AV / f"Brushy-Level{i}.webp" for i in range(1, 9)},
    "golden": AV / "Brushy-Purchase-Version.webp",
    "standing": AV / "Brushy-standing.webp",
    "sad": AV / "Brushy-being-sad.webp",
    "celebrating": AV / "Brushy-celebrating.webp",
    "winking": AV / "Brushy-winking.webp",
    "parent": AI / "Parent.png",
    "logo": AV / "Brushy-logo.webp",
}


def working_image(name):
    """RGB working square at WORK px (uses the ESRGAN upscale for small sources if available)."""
    up = PROC / "upscaled" / f"{name}.png"
    im = Image.open(up if up.exists() else SOURCES[name]).convert("RGB")
    return im.resize((WORK, WORK), Image.LANCZOS)


def main():
    force = "--force" in sys.argv
    only = [a for a in sys.argv[1:] if not a.startswith("--")]
    out = PROC / "mascot_masks"
    out.mkdir(parents=True, exist_ok=True)
    # --lite uses birefnet-general-lite (≈1/4 the memory) when the machine is short on RAM
    session = new_session("birefnet-general-lite" if "--lite" in sys.argv else "birefnet-general")
    for name in SOURCES:
        if only and name not in only:
            continue
        dst = out / f"{name}.png"
        if dst.exists() and not force:
            continue
        remove(working_image(name), session=session, only_mask=True).save(dst)
        print(dst, flush=True)


if __name__ == "__main__":
    main()
