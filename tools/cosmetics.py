#!/usr/bin/env python3
"""Shared cosmetics definitions: tint palettes, pattern textures and the tint function.

The Kotlin renderer must reproduce tint() exactly (see docs/design/ASSET_MANIFEST.md,
"Compositing recipe"). Patterns are written to res/drawable-nodpi/pattern_<name>.webp.
"""
from functools import lru_cache
from pathlib import Path
import cv2
import numpy as np
from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
DRAW = ROOT / "app/src/main/res/drawable-nodpi"
PAT = 512

# Recolour items. kind 'solid' → colour; kind 'pattern' → pattern_<name> stretched over the
# mask's bounding box. 'ref' is filled per form in anchors.json (mean luminance under the mask).
TINTS = {
    "cape_plavi": {"kind": "solid", "color": "#2B72C9"},
    "cape_zeleni": {"kind": "solid", "color": "#3FAE49"},
    "cape_zvjezdani": {"kind": "pattern", "pattern": "stars"},
    "cape_vatreni": {"kind": "pattern", "pattern": "fire"},
    "cape_galakticki": {"kind": "pattern", "pattern": "galaxy"},
    "cape_gusarski": {"kind": "pattern", "pattern": "pirate"},
    "cape_dino": {"kind": "pattern", "pattern": "dino"},
    "cape_nindza": {"kind": "pattern", "pattern": "ninja"},
    "cape_kockasti": {"kind": "pattern", "pattern": "checks"},
    "brush_elektricna": {"kind": "pattern", "pattern": "electric"},
    "brush_ledena": {"kind": "pattern", "pattern": "ice"},
    "brush_vatrena": {"kind": "pattern", "pattern": "fire"},
    "brush_rainbow": {"kind": "pattern", "pattern": "rainbow"},
}


def hex2f(h):
    h = h.lstrip("#")
    return np.array([int(h[i:i + 2], 16) for i in (0, 2, 4)], np.float32) / 255


def luminance(rgb):
    """Rec. 709 luma on sRGB values (what Android's ColorMatrix saturation 0 uses)."""
    return rgb[..., 0] * 0.2126 + rgb[..., 1] * 0.7152 + rgb[..., 2] * 0.0722


def tint(base_rgb, mask, colour_rgb, ref):
    """Shading-preserving recolour.

    k = luma(base) / ref                  (ref = mean luma of the base under the mask)
    shaded = colour * k                   if k <= 1   (multiply: shadows keep their depth)
           = colour + (1-colour)*(k-1)    if k > 1    (screen-like: highlights stay bright)
    out = lerp(base, shaded, mask)        (mask in 0..1, soft edges)
    colour_rgb is a flat colour (3,) or a per-pixel pattern (H, W, 3).
    """
    k = luminance(base_rgb) / max(ref, 1e-3)
    k = k[..., None]
    c = np.broadcast_to(colour_rgb, base_rgb.shape)
    shaded = np.where(k <= 1, c * k, c + (1 - c) * np.clip(k - 1, 0, 1))
    m = mask[..., None]
    return base_rgb * (1 - m) + np.clip(shaded, 0, 1) * m


def _gradient(stops, n):
    xs = np.linspace(0, 1, n)
    pos = [p for p, _ in stops]
    cols = np.array([hex2f(c) for _, c in stops])
    return np.stack([np.interp(xs, pos, cols[:, i]) for i in range(3)], 1)


def _star(img, x, y, r, col, a=1.0):
    """4-point sparkle star (astroid) of radius r drawn into float RGB img."""
    n = int(r * 2 + 3)
    yy, xx = np.mgrid[-n:n + 1, -n:n + 1].astype(np.float32)
    s = (np.abs(xx / r) ** 0.55 + np.abs(yy / r) ** 0.55) <= 1
    s = cv2.GaussianBlur(s.astype(np.float32), (0, 0), 0.7) * a
    H, W = img.shape[:2]
    x0, y0 = int(x) - n, int(y) - n
    xa, ya, xb, yb = max(0, x0), max(0, y0), min(W, x0 + 2 * n + 1), min(H, y0 + 2 * n + 1)
    if xa >= xb or ya >= yb:
        return
    sub = s[ya - y0:yb - y0, xa - x0:xb - x0][..., None]
    img[ya:yb, xa:xb] = img[ya:yb, xa:xb] * (1 - sub) + np.asarray(col) * sub


def pattern(name, size=PAT, seed=3):
    rng = np.random.default_rng(seed)
    yy, xx = np.mgrid[0:size, 0:size].astype(np.float32) / size
    if name == "stars":
        img = np.ones((size, size, 3), np.float32) * hex2f("#1E3C9A")
        img = img * (0.85 + 0.25 * (1 - yy))[..., None]
        for _ in range(26):
            _star(img, rng.uniform(0, size), rng.uniform(0, size), rng.uniform(7, 16), hex2f("#FFE066"))
        for _ in range(60):
            cv2.circle(img, (int(rng.uniform(0, size)), int(rng.uniform(0, size))), int(rng.uniform(1, 3)),
                       tuple(float(v) for v in hex2f("#FFFFFF")), -1, cv2.LINE_AA)
    elif name == "fire":
        # top (shoulders / handle start) deep red → orange → yellow tips at the bottom/end
        ramp = _gradient([(0, "#C81E12"), (0.45, "#F2561D"), (0.8, "#FF9A1F"), (1, "#FFD23F")], size)
        wob = cv2.GaussianBlur(rng.random((size, size)).astype(np.float32), (0, 0), 18)
        wob = (wob - wob.mean()) / wob.std()
        t = np.clip(yy + 0.08 * wob + 0.05 * np.sin(xx * 40), 0, 1)
        img = ramp[(t * (size - 1)).astype(int)]
    elif name == "galaxy":
        img = np.ones((size, size, 3), np.float32) * hex2f("#1A0F4A")
        for c, s in (("#6A2BBF", 60), ("#C03FB0", 40), ("#2B6FD6", 50)):
            blob = np.zeros((size, size), np.float32)
            for _ in range(4):
                cv2.circle(blob, (int(rng.uniform(0, size)), int(rng.uniform(0, size))), int(rng.uniform(40, 110)), 1.0, -1)
            blob = cv2.GaussianBlur(blob, (0, 0), s)[..., None] * 0.75
            img = img * (1 - blob) + hex2f(c) * blob
        for _ in range(120):
            cv2.circle(img, (int(rng.uniform(0, size)), int(rng.uniform(0, size))), int(rng.uniform(1, 3)),
                       (1.0, 1.0, 1.0), -1, cv2.LINE_AA)
        for _ in range(10):
            _star(img, rng.uniform(0, size), rng.uniform(0, size), rng.uniform(8, 14), (1.0, 1.0, 1.0))
    elif name == "electric":
        img = np.ones((size, size, 3), np.float32) * hex2f("#FFC800")
        img = img * (1 - 0.15 * yy[..., None]) + hex2f("#FFF3A0") * (0.15 * yy[..., None])
        # thin white zig-zag bolts across the handle
        for k in range(5):
            x = rng.uniform(0, size)
            pts = [(x, 0)]
            for i in range(1, 9):
                x += rng.uniform(-40, 40)
                pts.append((x, i * size / 8))
            cv2.polylines(img, [np.array(pts, np.int32)], False, (1.0, 1.0, 0.85), 5, cv2.LINE_AA)
    elif name == "ice":
        img = _gradient([(0, "#E8FAFF"), (0.5, "#9FE3F7"), (1, "#5CC6EE")], size)[(yy * (size - 1)).astype(int)]
        for _ in range(40):
            x, y, r = rng.uniform(0, size), rng.uniform(0, size), rng.uniform(10, 26)
            for a in range(3):
                ang = a * np.pi / 3
                p1 = (int(x - r * np.cos(ang)), int(y - r * np.sin(ang)))
                p2 = (int(x + r * np.cos(ang)), int(y + r * np.sin(ang)))
                cv2.line(img, p1, p2, (1.0, 1.0, 1.0), 2, cv2.LINE_AA)
    elif name == "rainbow":
        ramp = _gradient([(0, "#FF4D4D"), (0.18, "#FF9F1C"), (0.36, "#FFE14D"), (0.54, "#4CD964"),
                          (0.72, "#2FA8FF"), (0.9, "#8E5CFF"), (1, "#FF5CD1")], size)
        img = ramp[(((xx + 1 - yy) / 2) * (size - 1)).astype(int)]  # runs bottom-left → top-right, along the handles
    elif name == "pirate":
        # Charcoal (not black: tint() keeps the cape's shading visible) with a repeated emblem, so the
        # sides that show beside Brushy still read as a pirate flag: a white tooth over two crossed brushes.
        img = np.ones((size, size, 3), np.float32) * hex2f("#2A2D33")
        for row in range(3):
            for col in range(3):
                cx = (col + 0.5 + (0.5 if row % 2 else 0) - (1 if row % 2 and col == 2 else 0)) * size / 3
                _pirate_emblem(img, cx, (row + 0.5) * size / 3, size / 9)
    elif name == "dino":
        img = _gradient([(0, "#5DBB63"), (1, "#2E7D32")], size)[(yy * (size - 1)).astype(int)]
        for _ in range(30):
            cv2.circle(img, (int(rng.uniform(0, size)), int(rng.uniform(0, size))), int(rng.uniform(6, 16)),
                       tuple(float(v) for v in hex2f("#2E6B30")), -1, cv2.LINE_AA)
        # rows of stegosaur plates pointing up
        for row in range(4):
            y = (row + 0.75) * size / 4
            for col in range(5):
                x = (col + 0.5 + 0.5 * (row % 2)) * size / 5
                r = size / 15
                pts = np.array([(x - r, y), (x - r * 0.55, y - r * 1.3), (x, y - r * 1.9), (x + r * 0.55, y - r * 1.3), (x + r, y)], np.int32)
                cv2.fillPoly(img, [pts], tuple(float(v) for v in hex2f("#FF9F1C")), cv2.LINE_AA)
                inner = np.array([(x - r * 0.5, y - r * 0.15), (x, y - r * 1.4), (x + r * 0.5, y - r * 0.15)], np.int32)
                cv2.fillPoly(img, [inner], tuple(float(v) for v in hex2f("#FFD23F")), cv2.LINE_AA)
    elif name == "ninja":
        img = np.ones((size, size, 3), np.float32) * hex2f("#24262B")
        red = tuple(float(v) for v in hex2f("#E53935"))
        for off in (-0.35, 0.35):
            c = size * (0.5 + off)
            pts = np.array([(c - size * 0.6, size), (c - size * 0.6 + size * 0.11, size), (c + size * 0.6 + size * 0.11, 0), (c + size * 0.6, 0)], np.int32)
            cv2.fillPoly(img, [pts], red, cv2.LINE_AA)
        img[: int(size * 0.07)] = hex2f("#E53935")  # red collar band
    elif name == "checks":
        n = 8
        cell = ((xx * n).astype(int) + (yy * n).astype(int)) % 2
        img = np.where(cell[..., None] == 0, hex2f("#E53935"), hex2f("#FFFFFF")).astype(np.float32)
    else:
        raise ValueError(name)
    return np.clip(img, 0, 1).astype(np.float32)


def _pirate_emblem(img, cx, cy, r):
    """A white tooth over two crossed toothbrushes (handles light blue, heads white)."""
    handle = tuple(float(v) for v in hex2f("#9FD8F5"))
    white = (1.0, 1.0, 1.0)
    for sign in (-1, 1):
        a = (int(cx - sign * r * 1.25), int(cy + r * 1.1))
        b = (int(cx + sign * r * 1.25), int(cy - r * 1.1))
        cv2.line(img, a, b, handle, max(2, int(r * 0.22)), cv2.LINE_AA)
        cv2.ellipse(img, b, (int(r * 0.28), int(r * 0.16)), -45 * sign, 0, 360, white, -1, cv2.LINE_AA)
    # tooth: two round cusps on top, two roots below
    for dx in (-0.32, 0.32):
        cv2.circle(img, (int(cx + dx * r), int(cy - r * 0.25)), int(r * 0.42), white, -1, cv2.LINE_AA)
    cv2.rectangle(img, (int(cx - r * 0.72), int(cy - r * 0.25)), (int(cx + r * 0.72), int(cy + r * 0.2)), white, -1, cv2.LINE_AA)
    for dx in (-0.42, 0.42):
        cv2.ellipse(img, (int(cx + dx * r), int(cy + r * 0.25)), (int(r * 0.3), int(r * 0.55)), 0, 0, 360, white, -1, cv2.LINE_AA)


def write_patterns():
    for name in ("stars", "fire", "galaxy", "electric", "ice", "rainbow", "pirate", "dino", "ninja", "checks"):
        p = pattern(name)
        Image.fromarray((p * 255 + 0.5).astype(np.uint8)).save(DRAW / f"pattern_{name}.webp", "WEBP", quality=90, method=6)
        print(f"pattern_{name}")


def mask_bbox(mask, thr=0.05):
    ys, xs = np.where(mask > thr)
    return int(xs.min()), int(ys.min()), int(xs.max()) + 1, int(ys.max()) + 1


@lru_cache(maxsize=None)
def drawable_pattern(name):
    with Image.open(DRAW / f"pattern_{name}.webp") as image:
        return np.asarray(image.convert("RGB"), np.float32) / 255


def colour_for(item, mask, *, pixels=pattern, bbox=None):
    """Flat colour, or the item's pattern stretched (non-uniformly) over the mask's bounding
    box — exactly what the app does with pattern_<name> and the bbox stored in anchors.json."""
    t = TINTS[item]
    if t["kind"] == "solid":
        return hex2f(t["color"])
    x0, y0, x1, y1 = mask_bbox(mask) if bbox is None else bbox
    out = np.zeros(mask.shape + (3,), np.float32)
    out[y0:y1, x0:x1] = cv2.resize(pixels(t["pattern"]), (x1 - x0, y1 - y0), interpolation=cv2.INTER_LINEAR)
    return out


if __name__ == "__main__":
    write_patterns()
