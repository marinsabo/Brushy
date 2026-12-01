#!/usr/bin/env python3
"""Adaptive launcher icon: Brushy face (AI 'Brushy.png', sky keyed out) on Cyan #13D5F3.

Writes mipmap-anydpi-v26/ic_launcher(.xml, _round.xml) with foreground / background /
monochrome layers (PNG per density) and legacy ic_launcher / ic_launcher_round PNGs.
"""
from pathlib import Path
import cv2
import numpy as np
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parent.parent
RES = ROOT / "app/src/main/res"
FACE = ROOT / "assets-source/processed/face_cut.png"
SRC = ROOT / "assets-source/icons/AI generated/Brushy.png"
CYAN = (0x13, 0xD5, 0xF3, 255)
DENS = {"mdpi": 1, "hdpi": 1.5, "xhdpi": 2, "xxhdpi": 3, "xxxhdpi": 4}


def face_cut():
    """Key out the sky inside the round AI avatar (saturated light blue), keep the tooth."""
    im = np.asarray(Image.open(SRC).convert("RGBA").resize((1536, 1536), Image.LANCZOS)).astype(np.float32) / 255
    rgb, a = im[..., :3], im[..., 3]
    r, b = rgb[..., 0], rgb[..., 2]
    lum = rgb @ np.array([0.2126, 0.7152, 0.0722], np.float32)
    sky = np.clip((b - r - 0.10) / 0.12, 0, 1) * (lum > 0.45)
    fg = ((a > 0.5) & (sky < 0.5)).astype(np.uint8)
    n, lab, st, _ = cv2.connectedComponentsWithStats(fg, 8)
    body = (lab == 1 + np.argmax(st[1:, cv2.CC_STAT_AREA])).astype(np.uint8)
    body = cv2.morphologyEx(body, cv2.MORPH_CLOSE, np.ones((9, 9), np.uint8))
    ff = body.copy()
    cv2.floodFill(ff, np.zeros((ff.shape[0] + 2, ff.shape[1] + 2), np.uint8), (0, 0), 1)
    body = body | (1 - ff)
    alpha = cv2.GaussianBlur(body.astype(np.float32), (0, 0), 1.2) * a
    out = Image.fromarray((np.dstack([rgb, alpha]) * 255).astype(np.uint8), "RGBA")
    out.save(FACE)
    return out


def foreground(size):
    """108dp layer: face centred, head top at ~23% so the face fills the 72dp safe zone; the
    disc-cut bottom of the source lies below the visible area."""
    face = Image.open(FACE)
    bbox = face.getchannel("A").getbbox()
    face = face.crop(bbox)
    w = int(size * 0.62)
    h = int(face.height * w / face.width)
    face = face.convert("RGBa").resize((w, h), Image.LANCZOS).convert("RGBA")
    c = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    c.alpha_composite(face, ((size - w) // 2, int(size * 0.23)))
    return c


def monochrome(fg):
    """Themed-icon layer: white silhouette with eyes/mouth punched out."""
    a = np.asarray(fg).astype(np.float32) / 255
    lum = a[..., :3] @ np.array([0.2126, 0.7152, 0.0722], np.float32)
    keep = a[..., 3] * np.clip((lum - 0.35) / 0.2, 0, 1)
    out = np.zeros(a.shape, np.uint8)
    out[..., :3] = 255
    out[..., 3] = (keep * 255).astype(np.uint8)
    return Image.fromarray(out, "RGBA")


XML = """<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@mipmap/ic_launcher_background" />
    <foreground android:drawable="@mipmap/ic_launcher_foreground" />
    <monochrome android:drawable="@mipmap/ic_launcher_monochrome" />
</adaptive-icon>
"""


def main():
    face_cut()
    (RES / "mipmap-anydpi-v26").mkdir(parents=True, exist_ok=True)
    for n in ("ic_launcher", "ic_launcher_round"):
        (RES / "mipmap-anydpi-v26" / f"{n}.xml").write_text(XML)
    for d, f in DENS.items():
        out = RES / f"mipmap-{d}"
        out.mkdir(parents=True, exist_ok=True)
        layer = int(108 * f)
        fg = foreground(layer * 2).resize((layer, layer), Image.LANCZOS)
        fg.save(out / "ic_launcher_foreground.png", optimize=True)
        Image.new("RGBA", (layer, layer), CYAN).save(out / "ic_launcher_background.png", optimize=True)
        monochrome(fg).save(out / "ic_launcher_monochrome.png", optimize=True)
        # legacy (pre-26): 48dp, artwork inside a 44dp shape
        L = int(48 * f) * 4
        big = foreground(int(L * 108 / 72))
        off = (big.width - L) // 2
        big = big.crop((off, off, off + L, off + L))
        for name, rnd in (("ic_launcher", False), ("ic_launcher_round", True)):
            m = Image.new("L", (L, L), 0)
            pad = L // 24
            dr = ImageDraw.Draw(m)
            if rnd:
                dr.ellipse((pad, pad, L - pad, L - pad), fill=255)
            else:
                dr.rounded_rectangle((pad, pad, L - pad, L - pad), radius=L // 5, fill=255)
            icon = Image.new("RGBA", (L, L), CYAN)
            icon.alpha_composite(big)
            res = Image.new("RGBA", (L, L), (0, 0, 0, 0))
            res.paste(icon, (0, 0), m)
            res.resize((L // 4, L // 4), Image.LANCZOS).save(out / f"{name}.png", optimize=True)
    print("launcher done")


if __name__ == "__main__":
    main()
