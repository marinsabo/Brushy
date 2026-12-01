#!/usr/bin/env python3
"""Cosmetic layers for the evolution forms (run after mascot_build.py forms).

Writes
  app/src/main/assets/mascot/anchors.json      canvas, per-form anchors, mask bboxes, tint refs
  res/drawable-nodpi/mask_cape_<form>.webp      white RGB + alpha = cape cloth (soft)
  res/drawable-nodpi/mask_brush_<form>.webp     white RGB + alpha = toothbrush handle (soft)
  res/drawable-nodpi/mask_front_<form>.webp     white RGB + alpha = brush + gripping hands, i.e.
                                                base pixels to redraw above the belt
  res/drawable-nodpi/layer_crown_<id>.webp      crowns, pivot = bottom centre
  res/drawable-nodpi/layer_belt_<id>.webp       belts, pivot = centre (buckle)
  res/drawable-nodpi/layer_fx_<id>_back|front   effects at the canvas aspect ratio
  assets-source/processed/proof_cosmetics.png   proof composited exactly like the app

All geometry below is in canvas pixels of the 1024-wide shared mascot canvas and is written
normalized (0..1) to anchors.json. See docs/design/ASSET_MANIFEST.md for the recipe.
"""
import json
import sys
from pathlib import Path
import cv2
import numpy as np
from PIL import Image, ImageDraw
sys.path.insert(0, str(Path(__file__).parent))
from cosmetics import TINTS, tint, colour_for, drawable_pattern, hex2f, luminance, mask_bbox, _star, _gradient
from make_store_items import ramp, over, flame, star_rgba

ROOT = Path(__file__).resolve().parent.parent
PROC = ROOT / "assets-source/processed"
DRAW = ROOT / "app/src/main/res/drawable-nodpi"
ASSETS = ROOT / "app/src/main/assets/mascot"
FORMS = [f"level_{i}" for i in range(1, 9)] + ["golden"]
CROWNED = {"level_7", "level_8", "golden"}   # forms with a crown painted in

# Measured on the 1024-wide canvas (see grids in the manifest notes).
# crown: centre x, y of the crown base (where it meets the head), width
# belt:  centre x/y of the buckle, width, angle in degrees (clockwise positive, y down)
# brush: handle end (x, y), bristle end (x, y), half width of the search band
ANCHORS = {
    "level_1": {"crown": (532, 300, 235), "belt": (575, 665, 300, -8), "brush": ((450, 708), (812, 405), 42)},
    "level_2": {"crown": (535, 308, 245), "belt": (575, 662, 280, -8), "brush": ((250, 795), (945, 375), 62)},
    "level_3": {"crown": (520, 245, 265), "belt": (595, 662, 340, -8), "brush": ((200, 795), (955, 355), 66)},
    "level_4": {"crown": (532, 258, 265), "belt": (600, 662, 340, -8), "brush": ((205, 795), (955, 355), 66)},
    "level_5": {"crown": (525, 233, 265), "belt": (591, 664, 294, -7), "brush": ((195, 795), (955, 375), 66)},
    "level_6": {"crown": (527, 253, 265), "belt": (580, 665, 294, -8), "brush": ((205, 795), (955, 385), 66)},
    "level_7": {"crown": (531, 248, 318), "belt": (579, 664, 292, -8), "brush": ((195, 805), (955, 355), 66)},
    "level_8": {"crown": (532, 248, 320), "belt": (584, 664, 296, -8), "brush": ((195, 795), (955, 385), 66)},
    "golden": {"crown": (493, 228, 312), "belt": (533, 641, 292, -8), "brush": ((160, 795), (955, 360), 66)},
}

# Golden's handle is gold on a gold body, so colour cannot separate it: traced by hand on the
# 1024 canvas (display coords of a 1.5x zoom of the crop at (140, 300); converted below).
_G = lambda pts: [(x / 1.5 + 140, y / 1.5 + 300) for x, y in pts]
GOLDEN_BRUSH = [
    _G([(420, 420), (600, 320), (700, 295), (760, 300), (820, 285), (900, 250), (975, 215),
        (985, 290), (880, 330), (760, 380), (640, 430), (520, 490), (430, 545)]),
    _G([(25, 690), (60, 650), (150, 615), (250, 575), (300, 560), (315, 640), (250, 690), (150, 725),
        (60, 745), (30, 730)]),
    _G([(1100, 175), (1150, 140), (1195, 145), (1195, 180), (1140, 215), (1100, 225)]),
]
GOLDEN_HANDS = [
    _G([(290, 470), (380, 470), (430, 520), (420, 600), (360, 640), (300, 620), (280, 560)]),
]

CROWNS = ["crown_cvijece", "crown_klasicna", "crown_ledena", "crown_dijamantna"]
BELTS = ["belt_broncani", "belt_srebrni", "belt_zlatni", "belt_dijamantni"]
FXS = ["fx_iskrice", "fx_ledeni_prah", "fx_vatreni_prsten", "fx_rainbow_aura"]
CAPES = ["cape_plavi", "cape_zeleni", "cape_zvjezdani", "cape_vatreni", "cape_galakticki"]
BRUSHES = ["brush_elektricna", "brush_ledena", "brush_vatrena", "brush_rainbow"]
FX_SCALE = 0.75   # effect sprites are stored at 75 % resolution; the app stretches them
FX_MARGIN = 0.12  # effect sprites cover the canvas grown by 12 % of its size on every side


def load_form(n, size):
    im = Image.open(PROC / "forms" / f"{n}.png").convert("RGBa").resize(size, Image.LANCZOS).convert("RGBA")
    return np.asarray(im).astype(np.float32) / 255


def hsv_of(rgb):
    h = cv2.cvtColor((rgb * 255).astype(np.uint8), cv2.COLOR_RGB2HSV).astype(np.float32)
    return h[..., 0] * 2, h[..., 1] / 255, h[..., 2] / 255   # hue degrees, sat, val


def smooth(e0, e1, x):
    t = np.clip((x - e0) / (e1 - e0), 0, 1)
    return t * t * (3 - 2 * t)


def band_mask(shape, p0, p1, hw):
    m = np.zeros(shape, np.uint8)
    cv2.line(m, tuple(int(v) for v in p0), tuple(int(v) for v in p1), 1, int(2 * hw), cv2.LINE_8)
    return m.astype(bool)


def belt_box(shape, belt, grow=1.0):
    cx, cy, w, ang = belt
    m = np.zeros(shape, np.uint8)
    rect = ((cx, cy), (w * 1.12 * grow, w * 0.2 * grow), ang)
    cv2.fillPoly(m, [cv2.boxPoints(rect).astype(np.int32)], 1)
    return m.astype(bool)


def fill_holes(m):
    m = m.astype(np.uint8)
    ff = m.copy()
    cv2.floodFill(ff, np.zeros((m.shape[0] + 2, m.shape[1] + 2), np.uint8), (0, 0), 1)
    return (m | (1 - ff)).astype(bool)


def cape_mask(rgba, a):
    rgb, al = rgba[..., :3], rgba[..., 3]
    hue, sat, val = hsv_of(rgb)
    hd = np.minimum(hue, 360 - hue)                       # distance from pure red
    m = (1 - smooth(9, 17, hd)) * smooth(0.38, 0.52, sat) * smooth(0.06, 0.16, val) * al
    m[belt_box(al.shape, a["belt"], 1.15)] = 0               # painted belts (L7/L8/golden are red)
    # drop small specks (cheek blush, gems)
    hard = (m > 0.5).astype(np.uint8)
    n, lab, st, _ = cv2.connectedComponentsWithStats(hard, 8)
    keep = np.zeros_like(hard, bool)
    for i in range(1, n):
        if st[i, cv2.CC_STAT_AREA] > 600:
            keep |= lab == i
    keep = cv2.dilate(keep.astype(np.uint8), np.ones((5, 5), np.uint8)).astype(bool)
    return np.clip(m * keep, 0, 1)


def poly_mask(shape, polys):
    m = np.zeros(shape, np.uint8)
    for p in polys:
        cv2.fillPoly(m, [np.array(p, np.int32)], 1, cv2.LINE_AA)
    return m.astype(bool)


def brush_mask(rgba, a, form):
    rgb, al = rgba[..., :3], rgba[..., 3]
    if form == "golden":
        m = poly_mask(al.shape, GOLDEN_BRUSH)
        return np.clip(cv2.GaussianBlur(m.astype(np.float32), (0, 0), 1.5), 0, 1) * al
    hue, sat, val = hsv_of(rgb)
    (p0, p1, hw) = a["brush"]
    if form == "level_8":
        col = (hue > 28) & (hue < 62) & (sat > 0.3) & (val > 0.35)
    else:
        col = (hue > 170) & (hue < 250) & (sat > 0.22)
    col &= al > 0.5
    # 1) rough band from the measured anchors, 2) refit the axis to the largest handle piece
    m = (col & band_mask(al.shape, p0, p1, hw * 1.3)).astype(np.uint8)
    m = cv2.morphologyEx(m, cv2.MORPH_OPEN, np.ones((3, 3), np.uint8))
    n, lab, st, _ = cv2.connectedComponentsWithStats(m, 8)
    big = 1 + int(np.argmax(st[1:, cv2.CC_STAT_AREA]))
    ys, xs = np.where(lab == big)
    vx, vy, x0, y0 = cv2.fitLine(np.stack([xs, ys], 1).astype(np.float32), cv2.DIST_HUBER, 0, 0.01, 0.01).ravel()
    d = np.abs((np.arange(al.shape[1])[None, :] - x0) * vy - (np.arange(al.shape[0])[:, None] - y0) * vx)
    half = np.percentile(np.abs((xs - x0) * vy - (ys - y0) * vx), 97) * 1.25
    band = d < half
    m = (col & band).astype(np.uint8)
    m = cv2.morphologyEx(m, cv2.MORPH_OPEN, np.ones((3, 3), np.uint8))
    m = cv2.morphologyEx(m, cv2.MORPH_CLOSE, np.ones((7, 7), np.uint8))
    n, lab, st, cen = cv2.connectedComponentsWithStats(m, 8)
    bigA = st[1:, cv2.CC_STAT_AREA].max() if n > 1 else 0
    keep = np.zeros_like(m, bool)
    for i in range(1, n):
        if st[i, cv2.CC_STAT_AREA] > max(300, bigA * 0.02):
            keep |= lab == i
    keep = fill_holes(keep) & band & (al > 0.3)
    soft = cv2.GaussianBlur(keep.astype(np.float32), (0, 0), 0.8)
    return np.clip(soft, 0, 1) * al


# Hand outlines in canvas pixels. Trace these independently of the enamel
# colour, since the wrist and the torso can belong to the same light region.
FRONT_HANDS = {
    "level_1": [(510, 640), (538, 640), (555, 627), (573, 637), (592, 650),
                (601, 663), (595, 672), (587, 673), (595, 681), (584, 692),
                (572, 690), (571, 700), (552, 706), (527, 693), (510, 690)],
    "level_2": [(376, 671), (391, 660), (418, 655), (434, 664), (428, 670),
                (451, 683), (467, 703), (467, 715), (456, 723), (453, 734),
                (439, 742), (429, 737), (422, 750), (404, 748), (383, 730), (367, 702)],
    "level_3": [(361, 636), (383, 626), (403, 632), (410, 644), (405, 646),
                (429, 658), (446, 679), (453, 695), (443, 707), (431, 705),
                (427, 721), (412, 728), (400, 723), (388, 737), (374, 733), (354, 710)],
    "level_4": [(353, 643), (381, 627), (403, 634), (410, 647), (404, 647),
                (427, 660), (446, 679), (454, 697), (446, 711), (433, 712),
                (425, 726), (411, 731), (400, 727), (391, 740), (375, 738), (348, 715)],
    "level_5": [(353, 644), (381, 627), (400, 629), (411, 643), (402, 643),
                (428, 659), (442, 674), (450, 691), (443, 706), (430, 708),
                (425, 721), (410, 729), (397, 724), (390, 737), (375, 736), (350, 714)],
    "level_6": [(351, 651), (379, 637), (397, 636), (411, 644), (410, 652),
                (436, 670), (451, 687), (454, 704), (446, 713), (432, 713),
                (426, 729), (412, 733), (400, 729), (392, 743), (374, 738), (349, 720)],
    "level_7": [(352, 650), (381, 633), (399, 634), (413, 644), (408, 649),
                (433, 665), (450, 684), (452, 699), (446, 709), (432, 711),
                (426, 724), (413, 731), (402, 726), (395, 740), (376, 738), (350, 712)],
    "level_8": [(352, 657), (360, 639), (382, 633), (401, 638), (416, 651),
                (437, 673), (449, 691), (445, 706), (432, 715), (430, 727),
                (417, 735), (405, 730), (394, 743), (374, 738), (353, 719)],
}


def front_mask(rgba, brush, form):
    """Restore the handle and gripping hand over the accessory belt."""
    alpha = rgba[..., 3]
    hands = GOLDEN_HANDS if form == "golden" else [FRONT_HANDS[form]]
    hand = poly_mask(alpha.shape, hands).astype(np.float32)
    return np.maximum(cv2.GaussianBlur(hand, (0, 0), 1.3) * alpha, brush)


def save_mask(m, path):
    h, w = m.shape
    out = np.zeros((h, w, 4), np.uint8)
    out[..., :3] = 255
    out[..., 3] = (np.clip(m, 0, 1) * 255 + 0.5).astype(np.uint8)
    Image.fromarray(out, "RGBA").save(path, "WEBP", lossless=True, method=6, exact=False)


def save_rgba(f, path):
    img = Image.fromarray((np.clip(f, 0, 1) * 255 + 0.5).astype(np.uint8), "RGBA")
    img.save(path, "WEBP", lossless=True, method=6)


# ---------------------------------------------------------------- crowns

def crown_sprites():
    base = np.asarray(Image.open(PROC / "crown_l8.png").convert("RGBA")).astype(np.float32) / 255
    h, w = base.shape[:2]
    sil = base[..., 3]
    out = {"crown_klasicna": base}
    out["crown_ledena"] = ramp(base, [(0, "#1F6FB0"), (0.45, "#6CCBF2"), (0.8, "#C9F1FF"), (1, "#FFFFFF")])
    d = ramp(base, [(0, "#4A6CC8"), (0.4, "#9FDDF7"), (0.75, "#E6FAFF"), (1, "#FFFFFF")])
    # keep the pink gems of the original, add glints → legendary
    hue, sat, val = hsv_of(base[..., :3])
    gem = ((hue > 290) | (hue < 10)) & (sat > 0.3)
    d[gem, :3] = base[gem, :3] * np.array([0.9, 0.85, 1.1])
    lay = np.zeros((h, w, 3), np.float32)
    for x, y, r in ((0.5, 0.05, 0.06), (0.06, 0.28, 0.045), (0.95, 0.27, 0.045), (0.7, 0.55, 0.035)):
        _star(lay, x * w, y * h + 6, r * w, (1, 1, 1))
    over(d, star_rgba(lay))
    out["crown_dijamantna"] = d
    out["crown_cvijece"] = flower_crown(sil)
    return out


def flower_crown(sil):
    """Blossoms and leaves packed into the painted crown's silhouette, so it also covers the
    crown on L7/L8/golden."""
    h, w = sil.shape
    k = 3
    H, W = h * k, w * k
    img = np.zeros((H, W, 4), np.float32)
    rng = np.random.default_rng(11)
    big = cv2.resize(sil, (W, H))
    # leafy base band
    for _ in range(420):
        x, y = rng.uniform(0.0, 1.0) * W, rng.uniform(0.0, 1.0) * H
        if big[min(int(y), H - 1), min(int(x), W - 1)] < 0.5:
            continue
        m = np.zeros((H, W), np.float32)
        ang = rng.uniform(0, 360)
        cv2.ellipse(m, (int(x), int(y)), (int(W * 0.06), int(W * 0.025)), ang, 0, 360, 1.0, -1, cv2.LINE_AA)
        col = hex2f(rng.choice(["#4CAF50", "#3E9142", "#66BB6A"]))
        over(img, np.dstack([np.broadcast_to(col, (H, W, 3)), m]))
    # blossoms: big ones on the spikes' positions, small ones elsewhere
    spots = [(0.5, 0.14, 0.12), (0.06, 0.22, 0.08), (0.94, 0.22, 0.08), (0.3, 0.32, 0.11), (0.7, 0.32, 0.11),
             (0.12, 0.52, 0.1), (0.88, 0.52, 0.1), (0.5, 0.48, 0.13), (0.31, 0.66, 0.11), (0.69, 0.66, 0.11),
             (0.07, 0.8, 0.09), (0.93, 0.8, 0.09), (0.5, 0.82, 0.1), (0.2, 0.86, 0.08), (0.8, 0.86, 0.08)]
    for x, y, r in spots:
        cx, cy, R = x * W, y * H, r * W
        for col, f in (("#F48FB1", 1.0), ("#F8BBD0", 0.72)):
            m = np.zeros((H, W), np.float32)
            for p in range(5):
                a = p / 5 * 2 * np.pi + rng.uniform(-0.1, 0.1) - np.pi / 2
                cv2.circle(m, (int(cx + np.cos(a) * R * 0.5 * f), int(cy + np.sin(a) * R * 0.5 * f)),
                           int(R * 0.42 * f), 1.0, -1, cv2.LINE_AA)
            over(img, np.dstack([np.broadcast_to(hex2f(col), (H, W, 3)), m]))
        m = np.zeros((H, W), np.float32)
        cv2.circle(m, (int(cx), int(cy)), int(R * 0.18), 1.0, -1, cv2.LINE_AA)
        over(img, np.dstack([np.broadcast_to(hex2f("#FFD54F"), (H, W, 3)), m]))
    # soft darker edge under each petal cluster for depth
    a = img[..., 3]
    shade = cv2.GaussianBlur(a, (0, 0), 6) * (1 - a) * 0.25
    img = np.dstack([img[..., :3], np.clip(a + shade, 0, 1)])
    img = cv2.resize(img, (w, h), interpolation=cv2.INTER_AREA)
    return img


# ---------------------------------------------------------------- belts

BELT_COLS = {
    "belt_broncani": ("#7A3B17", "#B5652F", "#E39A63"),
    "belt_srebrni": ("#6F7C8A", "#BCC6D0", "#F2F5F8"),
    "belt_zlatni": ("#9A6400", "#E9A915", "#FFE38A"),
    "belt_dijamantni": ("#3F78B8", "#9FDDF7", "#FFFFFF"),
}


def belt_sprite(item):
    W = 1024
    H = int(W * 0.4)
    dark, mid, light = (hex2f(c) for c in BELT_COLS[item])
    img = np.zeros((H, W, 4), np.float32)
    band_h = W * 0.15
    sag = W * 0.04
    xs = np.linspace(0, W, 200)
    ycen = H * 0.5 + sag * (1 - ((xs - W / 2) / (W / 2)) ** 2) - sag * 0.5
    yy, xx = np.mgrid[0:H, 0:W].astype(np.float32)
    yc = np.interp(xx, xs, ycen)
    t = (yy - (yc - band_h / 2)) / band_h       # 0 top → 1 bottom of the band
    inside = (t >= 0) & (t <= 1)
    col = np.where((t < 0.18)[..., None], light, np.where((t > 0.78)[..., None], dark, mid))
    col = col * (1 - 0.12 * np.abs(xx - W / 2)[..., None] / (W / 2))   # darker towards the sides
    a = inside.astype(np.float32)
    a = cv2.GaussianBlur(a, (0, 0), 1.0)
    a *= smooth(0.0, 0.018, np.minimum(xx, W - xx) / W)   # ends fade: belt wraps round the body
    edge = cv2.morphologyEx((a > 0.5).astype(np.uint8), cv2.MORPH_GRADIENT, np.ones((5, 5), np.uint8))
    img[..., :3] = col
    img[edge > 0, :3] = dark * 0.8
    img[..., 3] = a
    # stitches
    for x in np.arange(W * 0.05, W * 0.95, W * 0.035):
        y = float(np.interp(x, xs, ycen))
        if abs(x - W / 2) < W * 0.15:
            continue
        cv2.line(img, (int(x), int(y - band_h * 0.28)), (int(x + W * 0.012), int(y - band_h * 0.28)),
                 tuple(float(v) for v in dark) + (1.0,), 3, cv2.LINE_AA)
        cv2.line(img, (int(x), int(y + band_h * 0.28)), (int(x + W * 0.012), int(y + band_h * 0.28)),
                 tuple(float(v) for v in dark) + (1.0,), 3, cv2.LINE_AA)
    # buckle: the matching store badge
    badge = Image.open(DRAW / f"item_{item}.webp").convert("RGBA")
    bs = int(W * 0.34)
    badge = np.asarray(badge.resize((bs, bs), Image.LANCZOS)).astype(np.float32) / 255
    over(img, badge, int(W / 2 - bs / 2), int(H / 2 + sag * 0.5 - bs / 2))
    if item == "belt_dijamantni":
        lay = np.zeros((H, W, 3), np.float32)
        for x in (0.15, 0.3, 0.7, 0.85):
            _star(lay, x * W, float(np.interp(x * W, xs, ycen)) - band_h * 0.1, W * 0.02, (1, 1, 1))
        over(img, star_rgba(lay))
    ys, xs_ = np.where(img[..., 3] > 0.01)
    return img[ys.min():ys.max() + 1]


# ---------------------------------------------------------------- effects

def fx_sprites(cw, ch):
    """(back, front) RGBA arrays at FX_SCALE × canvas size for each effect."""
    iw, ih = cw * FX_SCALE, ch * FX_SCALE            # the mascot canvas inside the sprite
    ox, oy = iw * FX_MARGIN, ih * FX_MARGIN
    W, H = int(round(iw + 2 * ox)), int(round(ih + 2 * oy))
    cx, cy = ox + iw * 0.52, oy + ih * 0.5
    rx, ry = iw * 0.52, ih * 0.56
    yy, xx = np.mgrid[0:H, 0:W].astype(np.float32)
    rr = np.sqrt(((xx - cx) / rx) ** 2 + ((yy - cy) / ry) ** 2)
    rng = np.random.default_rng(21)
    out = {}

    def particles(n, rmin, rmax, cols, size, img, star_frac=0.0):
        for _ in range(n):
            ang = rng.uniform(0, 2 * np.pi)
            r = rng.uniform(rmin, rmax)
            x, y = cx + np.cos(ang) * rx * r, cy + np.sin(ang) * ry * r
            col = hex2f(rng.choice(cols))
            s = rng.uniform(*size)
            if rng.random() < star_frac:
                lay = np.zeros((H, W, 3), np.float32)
                _star(lay, x, y, s * 3, col)
                over(img, star_rgba(lay))
            else:
                m = np.zeros((H, W), np.float32)
                cv2.circle(m, (int(x), int(y)), max(1, int(s)), 1.0, -1, cv2.LINE_AA)
                over(img, np.dstack([np.broadcast_to(col, (H, W, 3)), m * rng.uniform(0.6, 1)]))

    def glow(colour, strength, r0=0.55, r1=1.0):
        a = np.clip((1 - smooth(r0, r1, rr)) * strength, 0, 1)
        return np.dstack([np.broadcast_to(hex2f(colour), (H, W, 3)), a])

    # Iskrice: golden glow + glitter all around (Shop_active-item.webp)
    back = glow("#FFF6D6", 0.4)
    particles(420, 0.3, 1.0, ["#FFD24A", "#FFC800", "#FFE070", "#FFB300"], (1.5, 4.5), back, 0.1)
    front = np.zeros((H, W, 4), np.float32)
    particles(110, 0.4, 1.0, ["#FFD24A", "#FFC800", "#FFE070"], (1.5, 4), front, 0.35)
    out["fx_iskrice"] = (back, front)
    # Ledeni prah: icy glow, frost dust and snowflakes
    back = glow("#BFEFFF", 0.5)
    particles(240, 0.35, 1.0, ["#FFFFFF", "#D8F6FF", "#9FE3F7"], (1.5, 4), back, 0.06)
    front = np.zeros((H, W, 4), np.float32)
    for _ in range(18):
        ang, r = rng.uniform(0, 2 * np.pi), rng.uniform(0.5, 1.0)
        x, y, s = cx + np.cos(ang) * rx * r, cy + np.sin(ang) * ry * r, rng.uniform(8, 16)
        for k in range(3):
            a = k * np.pi / 3
            cv2.line(front, (int(x - s * np.cos(a)), int(y - s * np.sin(a))), (int(x + s * np.cos(a)), int(y + s * np.sin(a))),
                     (1.0, 1.0, 1.0, 1.0), 2, cv2.LINE_AA)
    particles(60, 0.45, 1.0, ["#FFFFFF", "#CFF4FF"], (1.2, 3), front, 0.2)
    out["fx_ledeni_prah"] = (back, front)
    # Vatreni prsten: a flaming ring lying around the hips — back arc behind Brushy, front arc
    # in front of him — with a warm glow and rising embers
    ecx, ecy, erx, ery = cx, oy + ih * 0.8, iw * 0.47, ih * 0.09
    back = glow("#FF9A3C", 0.22, 0.5, 1.0)
    front = np.zeros((H, W, 4), np.float32)
    for target, a0, a1 in ((back, np.pi, 2 * np.pi), (front, 0, np.pi)):
        for col, lf, wf in (("#E8361C", 1.0, 1.0), ("#FF8A1F", 0.68, 0.7), ("#FFD23F", 0.4, 0.45)):
            m = np.zeros((H, W), np.float32)
            for k in range(26):
                t = a0 + (k + 0.5) / 26 * (a1 - a0)
                px, py = ecx + np.cos(t) * erx, ecy + np.sin(t) * ery
                L = ih * 0.12 * lf * rng.uniform(0.7, 1.15) * (0.75 + 0.25 * abs(np.sin(t)))
                flame(m, px, py + ih * 0.012, -np.pi / 2 + rng.uniform(-0.2, 0.2), L, ih * 0.026 * wf)
            ring = np.zeros((H, W), np.float32)
            cv2.ellipse(ring, (int(ecx), int(ecy)), (int(erx), int(ery)), 0, np.degrees(a0), np.degrees(a1),
                        1.0, max(2, int(ih * 0.022 * lf)), cv2.LINE_AA)
            m = cv2.GaussianBlur(np.maximum(m, ring), (0, 0), 0.9)  # AA (cv2 skips it on float)
            over(target, np.dstack([np.broadcast_to(hex2f(col), (H, W, 3)), m]))
    for _ in range(45):
        x = ecx + rng.uniform(-1, 1) * erx
        y = ecy - rng.uniform(0.1, 0.9) * ih * 0.55
        mm = np.zeros((H, W), np.float32)
        cv2.circle(mm, (int(x), int(y)), int(rng.uniform(1.5, 3.5)), 1.0, -1, cv2.LINE_AA)
        over(front, np.dstack([np.broadcast_to(hex2f(rng.choice(["#FFB13B", "#FF7A1F", "#FFE36B"])), (H, W, 3)),
                               mm * rng.uniform(0.5, 0.95)]))
    out["fx_vatreni_prsten"] = (back, front)
    # Rainbow aura: soft concentric rainbow halo, sparkles in front
    back = np.zeros((H, W, 4), np.float32)
    cols = ["#8E5CFF", "#2FA8FF", "#4CD964", "#FFE14D", "#FF9F1C", "#FF4D4D"]
    for i, c in enumerate(cols):
        r0 = 0.62 + i * 0.06
        a = np.exp(-((rr - r0) / 0.03) ** 2) * 0.55
        over(back, np.dstack([np.broadcast_to(hex2f(c), (H, W, 3)), a]))
    over(back, glow("#FFFFFF", 0.35, 0.3, 0.8))
    front = np.zeros((H, W, 4), np.float32)
    particles(30, 0.55, 1.0, ["#FFFFFF", "#FFE14D", "#FF9FE5", "#9FE3FF"], (3, 5), front, 0.8)
    out["fx_rainbow_aura"] = (back, front)
    return out


# ---------------------------------------------------------------- compositing (= app recipe)

def composite(base, masks, ref, anchors, items, sprites, fx, bboxes):
    """Back→front: fx back, base, cape tint, belt (src-atop base), front redraw (brush tint),
    crown, fx front. Returns float RGBA on the canvas."""
    H0, W0 = base.shape[:2]
    px, py = int(round(W0 * FX_MARGIN)), int(round(H0 * FX_MARGIN))
    pad = lambda m: np.pad(m, ((py, py), (px, px)) + (((0, 0),) if m.ndim == 3 else ()))
    base = pad(base)
    masks = {k: (pad(v) if v is not None else None) for k, v in masks.items()}
    anchors = dict(anchors)
    cx_, cy_, w_, a_ = anchors["belt"]
    anchors["belt"] = (cx_ + px, cy_ + py, w_, a_)
    cx_, by_, w_ = anchors["crown"]
    anchors["crown"] = (cx_ + px, by_ + py, w_)
    H, W = base.shape[:2]
    out = np.zeros((H, W, 4), np.float32)
    if items.get("fx"):
        out += cv2.resize(fx[items["fx"]][0], (W, H), interpolation=cv2.INTER_LINEAR)
    def recolour(rgb, slot):
        x0, y0, x1, y1 = bboxes[slot]
        bounds = (x0 + px, y0 + py, x1 + px, y1 + py)
        ink = colour_for(items[slot], masks[slot], pixels=drawable_pattern, bbox=bounds)
        return tint(rgb, masks[slot], ink, ref[slot])

    b = base.copy()
    if items.get("cape") and masks["cape"] is not None:
        b[..., :3] = recolour(b[..., :3], "cape")
    if items.get("brush") and masks["brush"] is not None:
        b[..., :3] = recolour(b[..., :3], "brush")
    if items.get("belt"):
        cx, cy, bw, ang = anchors["belt"]
        spr = sprites[items["belt"]]
        s = bw / spr.shape[1]
        M = cv2.getRotationMatrix2D((spr.shape[1] / 2, spr.shape[0] / 2), -ang, s)
        M[:, 2] += (cx - spr.shape[1] / 2, cy - spr.shape[0] / 2)
        lay = cv2.warpAffine(spr, M, (W, H), flags=cv2.INTER_LINEAR, borderValue=0)
        # SRC_ATOP inside the character buffer preserves the base alpha.
        # The front mask restores brushed RGB in the overlapping hand/handle.
        weight = lay[..., 3:] * (1 - masks["front"][..., None])
        b[..., :3] = b[..., :3] * (1 - weight) + lay[..., :3] * weight
    over(out, b)
    if items.get("crown"):
        cx, by, cw = anchors["crown"]
        spr = sprites[items["crown"]]
        s = cw / spr.shape[1]
        M = np.float32([[s, 0, cx - spr.shape[1] * s / 2], [0, s, by - spr.shape[0] * s * CROWN_PIVOT_Y]])
        lay = cv2.warpAffine(spr, M, (W, H), flags=cv2.INTER_LINEAR, borderValue=0)
        over(out, lay)
    if items.get("fx"):
        over(out, cv2.resize(fx[items["fx"]][1], (W, H), interpolation=cv2.INTER_LINEAR))
    return out


CROWN_PIVOT_Y = 0.97  # crown base sits at 97 % of the sprite height (band bottom curves down)


def main():
    meta = json.loads((PROC / "forms" / "canvas.json").read_text())
    cw, ch = meta["canvas"]
    ASSETS.mkdir(parents=True, exist_ok=True)
    sprites = {}
    for k, v in crown_sprites().items():
        sprites[k] = v
        save_rgba(v, DRAW / f"layer_{k}.webp")
    for k in BELTS:
        sprites[k] = belt_sprite(k)
        save_rgba(sprites[k], DRAW / f"layer_{k}.webp")
    fx = fx_sprites(cw, ch)
    for k, (bk, fr) in fx.items():
        save_rgba(bk, DRAW / f"layer_{k}_back.webp")
        save_rgba(fr, DRAW / f"layer_{k}_front.webp")
    doc = {
        "version": 1,
        "canvas": {"width": cw, "height": ch},
        "notes": "All coordinates normalized to the canvas (x / width, y / height). "
                 "See docs/design/ASSET_MANIFEST.md for the compositing recipe.",
        "crown_pivot_y": CROWN_PIVOT_Y,
        "fx_scale": FX_SCALE,
        "fx_bounds": [-FX_MARGIN, -FX_MARGIN, 1 + FX_MARGIN, 1 + FX_MARGIN],
        "tints": TINTS,
        "sprites": {k: {"width": int(v.shape[1]), "height": int(v.shape[0])} for k, v in sprites.items()},
        "forms": {},
    }
    for n in FORMS:
        a = dict(ANCHORS[n])
        base = load_form(n, (cw, ch))
        cm = cape_mask(base, a)
        bm = brush_mask(base, a, n)
        fm = front_mask(base, bm, n)
        save_mask(cm, DRAW / f"mask_cape_{n}.webp")
        save_mask(bm, DRAW / f"mask_brush_{n}.webp")
        save_mask(fm, DRAW / f"mask_front_{n}.webp")
        lum = luminance(base[..., :3])
        ref = {"cape": float(lum[cm > 0.5].mean()), "brush": float(lum[bm > 0.5].mean())}
        cx, by, cwid = a["crown"]
        bx, byy, bw, ang = a["belt"]
        def nb(m):
            x0, y0, x1, y1 = mask_bbox(m)
            return [round(x0 / cw, 4), round(y0 / ch, 4), round(x1 / cw, 4), round(y1 / ch, 4)]
        doc["forms"][n] = {
            "drawable": f"mascot_{n}",
            "has_painted_crown": n in CROWNED,
            "head_top": {"x": round(cx / cw, 4), "y": round(by / ch, 4), "width": round(cwid / cw, 4)},
            "waist": {"x": round(bx / cw, 4), "y": round(byy / ch, 4), "width": round(bw / cw, 4), "angle": ang},
            "cape": {"mask": f"mask_cape_{n}", "bbox": nb(cm), "ref_luma": round(ref["cape"], 4)},
            "brush": {"mask": f"mask_brush_{n}", "bbox": nb(bm), "ref_luma": round(ref["brush"], 4)},
            "front": {"mask": f"mask_front_{n}"},
        }
        print("layers", n, ref, flush=True)
    (ASSETS / "anchors.json").write_text(json.dumps(doc, indent=1))
    proof()


COMBOS = [
    {},
    {"cape": "cape_plavi", "belt": "belt_broncani", "crown": "crown_cvijece", "fx": "fx_iskrice"},
    {"cape": "cape_zvjezdani", "belt": "belt_srebrni", "crown": "crown_klasicna", "brush": "brush_elektricna",
     "fx": "fx_ledeni_prah"},
    {"cape": "cape_vatreni", "belt": "belt_zlatni", "crown": "crown_ledena", "brush": "brush_vatrena",
     "fx": "fx_vatreni_prsten"},
    {"cape": "cape_galakticki", "belt": "belt_dijamantni", "crown": "crown_dijamantna", "brush": "brush_rainbow",
     "fx": "fx_rainbow_aura"},
    {"cape": "cape_zeleni", "brush": "brush_ledena"},
]


def read_rgba(name):
    with Image.open(DRAW / f"{name}.webp") as image:
        return np.asarray(image.convert("RGBA"), np.float32) / 255


def proof():
    doc = json.loads((ASSETS / "anchors.json").read_text())
    cw, ch = (doc["canvas"][key] for key in ("width", "height"))
    sprites = {name: read_rgba(f"layer_{name}") for name in doc["sprites"]}
    fx = {name: tuple(read_rgba(f"layer_{name}_{side}") for side in ("back", "front"))
          for name in FXS}
    cell = 300
    pw, ph = cw + 2 * round(cw * FX_MARGIN), ch + 2 * round(ch * FX_MARGIN)
    th = round(cell * ph / pw)
    sheet = Image.new("RGB", (cell * len(COMBOS), (th + 17) * len(FORMS)), "white")
    d = ImageDraw.Draw(sheet)
    for r, n in enumerate(FORMS):
        form = doc["forms"][n]
        base = read_rgba(form["drawable"])
        masks = {slot: read_rgba(form[slot]["mask"])[..., 3] for slot in ("cape", "brush", "front")}
        refs = {slot: form[slot]["ref_luma"] for slot in ("cape", "brush")}
        bboxes = {slot: tuple(round(value * side) for value, side in zip(form[slot]["bbox"], (cw, ch, cw, ch)))
                  for slot in ("cape", "brush")}
        waist, head = form["waist"], form["head_top"]
        anchors = {"belt": (waist["x"] * cw, waist["y"] * ch, waist["width"] * cw, waist["angle"]),
                   "crown": (head["x"] * cw, head["y"] * ch, head["width"] * cw)}
        for c, items in enumerate(COMBOS):
            img = composite(base, masks, refs, anchors, items, sprites, fx, bboxes)
            bg = np.ones((ph, pw, 4), np.float32)
            bg[..., :3] = hex2f("#B3F1FC") if c % 2 else hex2f("#FFFFFF")
            over(bg, img)
            tile = Image.fromarray((bg[..., :3] * 255).astype(np.uint8)).resize((cell, th), Image.LANCZOS)
            sheet.paste(tile, (c * cell, r * (th + 17)))
            label = n + " " + " ".join(v.split("_", 1)[1] for v in items.values())
            d.text((c * cell + 3, r * (th + 17) + th + 2), label[:50], fill=(0, 0, 0))
    sheet.save(PROC / "proof_cosmetics.png")
    print("proof written")


if __name__ == "__main__":
    if "--proof-only" in sys.argv:
        proof()
    else:
        main()
