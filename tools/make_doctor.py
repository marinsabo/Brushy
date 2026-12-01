#!/usr/bin/env python3
"""Doctor Brushy cut-outs from the Real-ESRGAN-upscaled Figma crops (upscale_sources.py).

mascot_doctor          lab coat + test tube (Laboratory.webp)
mascot_doctor_thumbs   lab coat + thumbs up (Laboratory_search-result.webp)
mascot_doctor_worried  mascot_doctor with a worried face: mouth flipped into a frown, brows
                       tilted up at the inner ends, a small sweat drop (for bad foods)
Only ~170 px originals exist; hi-res exports from the designer would improve all three.
"""
import sys
from pathlib import Path
import cv2
import numpy as np
from PIL import Image
from rembg import new_session, remove

ROOT = Path(__file__).resolve().parent.parent
PROC = ROOT / "assets-source/processed"
DRAW = ROOT / "app/src/main/res/drawable-nodpi"
PAD = 0.03


def cut(name, session):
    im = Image.open(PROC / "upscaled" / f"{name}.png").convert("RGB")
    mpath = PROC / "mascot_masks" / f"{name}.png"
    if not mpath.exists():
        remove(im, session=session, only_mask=True).save(mpath)
    a = np.asarray(Image.open(mpath).convert("L"), np.float32) / 255
    # keep the largest blob only (drops stray UI bits from the screenshot crop)
    n, lab, st, _ = cv2.connectedComponentsWithStats((a > 0.5).astype(np.uint8), 8)
    keep = cv2.dilate((lab == 1 + np.argmax(st[1:, cv2.CC_STAT_AREA])).astype(np.uint8), np.ones((9, 9), np.uint8))
    a = a * keep
    # The white coat is classed as background by the model; the screenshot background is pure
    # white and the art has closed dark outlines, so flood-fill the background from the border
    # and treat everything else as opaque. Final alpha = max(model, not-background).
    rgb8 = np.asarray(im)
    light = (rgb8.min(2) > 238).astype(np.uint8)
    n, lab, st, _ = cv2.connectedComponentsWithStats(light, 4)
    border = set(np.unique(np.r_[lab[0], lab[-1], lab[:, 0], lab[:, -1]])) - {0}
    bgm = np.isin(lab, list(border))
    fg = cv2.morphologyEx((~bgm).astype(np.uint8), cv2.MORPH_OPEN, np.ones((3, 3), np.uint8))
    n, lab, st, _ = cv2.connectedComponentsWithStats(fg, 8)
    fg = (lab == 1 + np.argmax(st[1:, cv2.CC_STAT_AREA])).astype(np.float32)
    a = np.maximum(a, cv2.GaussianBlur(fg, (0, 0), 0.8))
    rgb = np.asarray(im, np.float32) / 255
    # background was white: un-mix white from semi-transparent edge pixels
    al = np.maximum(a, 1e-3)[..., None]
    f = np.clip((rgb - (1 - al)) / al, 0, 1)
    f = np.where(a[..., None] > 0.95, rgb, f)
    return np.dstack([f, a])


def trim_pad(rgba):
    ys, xs = np.where(rgba[..., 3] > 0.02)
    c = rgba[ys.min():ys.max() + 1, xs.min():xs.max() + 1]
    h, w = c.shape[:2]
    p = int(PAD * max(h, w))
    out = np.zeros((h + p + p // 2, w + 2 * p, 4), np.float32)
    out[p:p + h, p:p + w] = c
    return out


def to_img(f):
    return Image.fromarray((np.clip(f, 0, 1) * 255 + 0.5).astype(np.uint8), "RGBA")


def worried(rgba, face):
    """face: dict of boxes in rgba pixel coords: mouth, brow_l, brow_r, drop (x, y)."""
    out = rgba.copy()
    x0, y0, x1, y1 = face["mouth"]
    m = out[y0:y1, x0:x1].copy()
    skin = np.median(out[y0 - 6:y0 - 2, x0:x1, :3].reshape(-1, 3), axis=0)
    out[y0:y1, x0:x1, :3] = skin          # clear the smile
    flipped = m[::-1]
    dark = (flipped[..., :3].mean(2) < 0.6)[..., None]
    out[y0:y1, x0:x1, :3] = np.where(dark, flipped[..., :3], out[y0:y1, x0:x1, :3])
    for key, ang in (("brow_l", -14), ("brow_r", 14)):
        x0, y0, x1, y1 = face[key]
        b = out[y0:y1, x0:x1].copy()
        sk = np.median(out[y1 + 2:y1 + 6, x0:x1, :3].reshape(-1, 3), axis=0)
        h, w = b.shape[:2]
        M = cv2.getRotationMatrix2D((w / 2, h / 2), ang, 1.0)
        dark = (b[..., :3].mean(2) < 0.65).astype(np.float32)
        rd = cv2.warpAffine(dark, M, (w, h))
        rb = cv2.warpAffine(b[..., :3], M, (w, h), borderMode=cv2.BORDER_REPLICATE)
        base = out[y0:y1, x0:x1, :3]
        base[dark > 0.5] = sk
        out[y0:y1, x0:x1, :3] = base * (1 - rd[..., None]) + rb * rd[..., None]
    # sweat drop
    dx, dy, r = face["drop"]
    lay = np.zeros(out.shape[:2], np.float32)
    pts = np.array([[dx, dy - 2.2 * r], [dx - r, dy], [dx + r, dy]], np.int32)
    cv2.fillPoly(lay, [pts], 1.0, cv2.LINE_AA)
    cv2.circle(lay, (dx, dy), r, 1.0, -1, cv2.LINE_AA)
    lay = cv2.GaussianBlur(lay, (0, 0), 0.8)[..., None]
    out[..., :3] = out[..., :3] * (1 - lay) + np.array([0.45, 0.78, 0.95]) * lay
    hl = np.zeros(out.shape[:2], np.float32)
    cv2.circle(hl, (dx - r // 3, dy - r // 4), max(2, r // 4), 1.0, -1, cv2.LINE_AA)
    hl = cv2.GaussianBlur(hl, (0, 0), 0.6)[..., None]
    out[..., :3] = out[..., :3] * (1 - hl) + hl
    return out


def main():
    session = new_session("birefnet-general-lite")
    d = trim_pad(cut("doctor", session))
    t = trim_pad(cut("doctor_thumbs", session))
    for name, img in (("doctor", d), ("doctor_thumbs", t)):
        to_img(img).save(DRAW / f"mascot_{name}.webp", "WEBP", quality=92, method=6)
        np.save(PROC / f"{name}_rgba.npy", img)
        print(name, img.shape)
    if len(sys.argv) > 1 and sys.argv[1] == "--faces-only":
        return
    to_img(worried(d, FACE)).save(DRAW / "mascot_doctor_worried.webp", "WEBP", quality=92, method=6)
    print("doctor_worried")


# Face feature boxes on the trimmed mascot_doctor (measured; see make_doctor.py --faces-only)
FACE = {"mouth": (0, 0, 1, 1), "brow_l": (0, 0, 1, 1), "brow_r": (0, 0, 1, 1), "drop": (0, 0, 1)}

if __name__ == "__main__":
    main()
