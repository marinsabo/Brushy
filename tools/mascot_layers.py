#!/usr/bin/env python3
"""Cosmetic layers for the evolution forms (run after mascot_build.py forms).

Writes
  app/src/main/assets/mascot/anchors.json      canvas, per-form anchors, mask bboxes, tint refs
  res/drawable-nodpi/mask_cape_<form>.webp      white RGB + alpha = cape cloth (soft)
  res/drawable-nodpi/mask_brush_<form>.webp     white RGB + alpha = complete visible toothbrush
  res/drawable-nodpi/mask_front_<form>.webp     white RGB + alpha = brush + gripping hands, i.e.
                                                base pixels to redraw above the belt
  res/drawable-nodpi/mask_torso_<form>.webp    torso coverage for the belt
  res/drawable-nodpi/mask_crown_<form>.webp     painted crown cutout for crowned forms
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
from make_store_items import BELT_SPAN, belt_sprite, ramp, over, flame, star_rgba

ROOT = Path(__file__).resolve().parent.parent
PROC = ROOT / "assets-source/processed"
DRAW = ROOT / "app/src/main/res/drawable-nodpi"
ASSETS = ROOT / "app/src/main/assets/mascot"
FORMS = [f"level_{i}" for i in range(1, 9)] + ["golden"]
CROWNED = {"level_7", "level_8", "golden"}   # forms with a crown painted in
RED_BELT = {"level_7", "level_8", "golden"}  # forms with a red belt painted in, kept out of the cape mask

# Measured on the 1024-wide canvas (see grids in the manifest notes).
# crown: centre x, y of the crown base (where it meets the head), width
# belt:  centre x/y of the buckle, width, angle in degrees (clockwise positive, y down)
ANCHORS = {
    "level_1": {"crown": (532, 300, 235), "belt": (570, 698, 365, -4)},
    "level_2": {"crown": (535, 308, 245), "belt": (563, 675, 272, -6)},
    "level_3": {"crown": (520, 245, 265), "belt": (573, 659, 298, -7)},
    "level_4": {"crown": (532, 258, 265), "belt": (573, 659, 301, -7)},
    "level_5": {"crown": (525, 233, 265), "belt": (579, 662, 323, -8)},
    "level_6": {"crown": (527, 253, 265), "belt": (589, 669, 301, -9)},
    "level_7": {"crown": (531, 248, 318), "belt": (589, 656, 307, -8)},
    "level_8": {"crown": (532, 248, 320), "belt": (592, 656, 310, -8)},
    "golden": {"crown": (493, 228, 312), "belt": (557, 648, 282, -8)},
}

GOLDEN_HANDS = [
    [(306, 608), (327, 604), (349, 611), (360, 624), (379, 637),
     (398, 651), (405, 665), (400, 674), (388, 674), (385, 686),
     (373, 690), (362, 683), (361, 699), (348, 705), (331, 699), (311, 687)],
]

BELTS = ["belt_broncani", "belt_srebrni", "belt_zlatni", "belt_dijamantni"]
FXS = ["fx_iskrice", "fx_ledeni_prah", "fx_vatreni_prsten", "fx_rainbow_aura"]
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


def belt_box(shape, belt, grow=1.0):
    cx, cy, w, ang = belt
    m = np.zeros(shape, np.uint8)
    rect = ((cx, cy), (w * 1.12 * grow, w * 0.2 * grow), ang)
    cv2.fillPoly(m, [cv2.boxPoints(rect).astype(np.int32)], 1)
    return m.astype(bool)


def cape_mask(rgba, a, n):
    rgb, al = rgba[..., :3], rgba[..., 3]
    hue, sat, val = hsv_of(rgb)
    hd = np.minimum(hue, 360 - hue)                       # distance from pure red
    m = (1 - smooth(9, 17, hd)) * smooth(0.38, 0.52, sat) * smooth(0.06, 0.16, val) * al
    if n in RED_BELT:
        m[belt_box(al.shape, a["belt"], 1.15)] = 0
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


# Visible brush contours, on a 320 × 281 reference canvas. Each trace follows
# the grip so the fingers stay part of the body when the brush is exchanged.
BRUSH_CONTOURS = {
    "level_1": [
        [(136,232),(140,224),(150,217),(167,216),(172,221),(166,227),(148,238),(138,238)],
        [(174,198),(190,188),(211,176),(219,182),(213,190),(201,197),(190,201),(183,206)],
        [(226,161),(233,150),(227,145),(225,138),(232,126),(239,119),(246,124),(254,128),
         (256,133),(250,150),(241,159),(232,170)],
    ],
    "level_2": [
        [(73,255),(74,247),(97,227),(116,218),(123,228),(132,233),(110,248),(90,263),(76,264)],
        [(127,207),(145,197),(174,184),(197,175),(213,169),(247,156),(255,158),(259,167),
         (255,173),(229,183),(215,194),(184,203),(146,215),(139,221)],
        [(247,155),(244,135),(249,125),(268,116),(287,114),(295,120),(293,140),(302,143),(302,151),
         (279,164),(274,166),(272,156),(263,154),(257,158)],
    ],
    "level_3": [
        [(57,249),(61,240),(81,224),(103,213),(110,224),(126,231),(108,243),(78,257),(64,258)],
        [(124,197),(146,184),(173,171),(192,161),(219,154),(250,136),(263,138),(266,149),
         (259,157),(235,167),(219,184),(184,194),(143,211),(135,218)],
        [(251,142),(251,130),(246,122),(250,111),(266,101),(291,95),(306,98),(305,123),(312,127),
         (312,136),(284,153),(277,156),(274,145),(269,140),(261,142)],
    ],
    "level_4": [
        [(57,249),(62,239),(83,222),(103,212),(111,222),(126,231),(108,243),(78,257),(62,258)],
        [(125,197),(147,184),(174,171),(196,160),(220,154),(250,138),(262,139),(266,153),
         (257,160),(231,171),(218,185),(185,195),(143,210),(136,218)],
        [(248,144),(248,134),(245,121),(252,110),(272,101),(293,99),(302,104),(300,124),
         (309,126),(310,136),(282,152),(276,156),(272,146),(266,141),(258,144)],
    ],
    "level_5": [
        [(55,249),(61,239),(83,221),(101,212),(111,223),(126,232),(106,243),(76,257),(61,258)],
        [(125,197),(146,184),(174,170),(196,159),(223,153),(250,136),(262,139),(266,151),
         (258,160),(231,170),(218,184),(185,195),(145,210),(136,219)],
        [(249,145),(250,133),(246,121),(253,109),(273,100),(292,96),(301,101),(300,123),
         (308,126),(310,135),(283,151),(276,154),(273,145),(266,140),(258,145)],
    ],
    "level_6": [
        [(60,249),(62,241),(85,223),(103,213),(111,224),(126,232),(107,245),(79,258),(62,260)],
        [(125,201),(147,187),(173,175),(197,164),(224,157),(251,141),(264,143),(268,157),
         (257,164),(231,176),(219,189),(188,198),(146,213),(136,222)],
        [(250,147),(252,136),(247,124),(253,114),(273,106),(294,103),(300,108),(300,128),
         (307,132),(308,140),(283,155),(278,159),(274,149),(268,145),(260,147)],
    ],
    "level_7": [
        [(59,249),(63,239),(85,220),(103,212),(111,223),(126,232),(107,244),(77,258),(63,259)],
        [(126,198),(145,186),(175,172),(198,161),(221,154),(250,137),(262,139),(268,153),
         (257,162),(230,173),(218,188),(186,196),(147,211),(137,219)],
        [(249,146),(251,134),(247,122),(254,112),(273,103),(294,99),(301,104),(300,125),
         (307,130),(309,137),(283,152),(277,156),(273,147),(266,141),(259,146)],
    ],
    "level_8": [
        [(59,249),(62,239),(86,222),(103,212),(111,224),(125,232),(108,244),(78,259),(62,259)],
        [(126,200),(146,185),(175,171),(197,160),(224,154),(251,137),(264,140),(267,154),
         (258,163),(230,174),(218,187),(187,196),(146,211),(137,220)],
        [(250,145),(253,133),(247,120),(253,111),(271,102),(291,98),(300,103),(299,123),
         (308,127),(310,136),(283,152),(278,157),(273,146),(267,142),(258,146)],
    ],
    "golden": [
        [(47,244),(49,232),(57,225),(73,214),(94,207),(99,215),(108,221),(92,234),
         (71,245),(57,251),(50,251)],
        [(116,190),(143,175),(170,161),(182,154),(196,152),(209,155),(230,146),(240,137),
         (244,139),(252,142),(258,151),(249,157),(229,166),(216,173),(208,183),(185,189),
         (169,188),(149,197),(128,209),(120,200)],
        [(243,141),(241,128),(234,119),(232,110),(238,104),(252,99),(272,96),(284,96),
         (289,100),(286,120),(292,123),(295,129),(291,136),(274,145),(267,150),(264,143),
         (259,138),(253,137),(249,142)],
    ],
}


def brush_cutout(rgba, form):
    h, w = rgba.shape[:2]
    contours = [[(round(x * w / 320), round(y * h / 281)) for x, y in path]
                for path in BRUSH_CONTOURS[form]]
    return poly_mask((h, w), contours).astype(np.float32)


# The crown band is painted across the top of the forehead in these poses.
# Remove that band and everything above it when a shop crown is equipped.
CROWN_EDGES = {
    "level_7": [(0,72),(121,72),(136,72),(157,78),(178,78),(197,73),(211,72),(320,72)],
    "level_8": [(0,72),(119,72),(138,71),(156,76),(177,79),(195,73),(211,72),(320,72)],
    "golden": [(0,68),(105,68),(119,68),(139,72),(159,77),(180,73),(195,68),(320,68)],
}


def painted_crown_mask(rgba, form):
    h, w = rgba.shape[:2]
    points = [(0, 0), (320, 0)] + list(reversed(CROWN_EDGES[form]))
    return poly_mask((h, w), [[(round(x * w / 320), round(y * h / 281)) for x, y in points]])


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
    # The replacement brush trace is slightly generous. At the belt, keep
    # painted trim and enamel outside the foreground redraw.
    r, g, b = np.moveaxis(rgba[..., :3], -1, 0)
    if form in {"level_1", "level_5", "level_6", "level_7"}:
        blue = smooth(0.005, 0.045, b - r)
        # Fill specular streaks enclosed by the blue handle.
        brush = brush * cv2.morphologyEx(blue, cv2.MORPH_CLOSE, np.ones((5, 5), np.uint8))
    elif form == "level_8":
        brush = brush * (1 - smooth(0.30, 0.39, r - g))
    return np.maximum(cv2.GaussianBlur(hand, (0, 0), 1.3) * alpha, brush)


# Torso contours on the same 320 × 281 reference canvas as the brush traces.
# Follow the arm and cape seams where they meet the torso. Extend beyond the
# free outline so the base alpha supplies the antialiased edge there.
TORSO_CONTOURS = {
    "level_1": [(133,176),(207,169),(219,181),(219,195),(221,207),(236,274),
                (180,274),(184,244),(181,233),(176,225),(171,233),(165,248),(159,274),
                (127,274),(128,245),(126,231),(125,218),(124,206),
                (131,211),(141,214),(153,216),(166,216),(165,200),(147,195),(138,187)],
    "level_2": [(125,162),(208,162),(217,177),(215,194),(215,200),(228,272),
                (180,272),(177,242),(175,231),(170,222),(165,229),(160,243),(155,272),
                (113,272),(116,245),(119,233),(122,222),(125,206),(122.5,193),(119,185)],
    "level_3": [(122,155),(213,152),(224,170),(222,183),(222,196),(233,272),
                (183,272),(180,240),(176,225),(171,216),(165,223),(159,240),(152,272),
                (109,272),(112,245),(116,228),(117,212),(117,197),(112.5,178)],
    "level_4": [(122,155),(212,154),(224,170),(222,184),(222,198),(233,273),
                (183,273),(179,240),(176,225),(171,216),(165,224),(160,239),(153,273),
                (109,273),(112,245),(115,228),(116,213),(117.5,197),(113,179)],
    "level_5": [(122,153),(214,148),(224,167),(223,181),(224,187),(227,195),(234,273),
                (182,273),(179,240),(176,225),(171,215),(165,222),(159,240),(152,273),
                (109,273),(112,245),(115,228),(116,213),(117,197),(112.5,178)],
    "level_6": [(123,158),(217,154),(224,170),(221,181),(220,190),(224,196),(227,203),(235,273),
                (184,273),(180,240),(176,225),(170,217),(165,226),(159,240),(152,273),
                (110,273),(113,245),(116,231),(117,215),(119.5,198),(114.5,181)],
    "level_7": [(123,157),(216,153),(224,168),(222,181),(223,190),(226,196),(234,273),
                (183,273),(179,240),(176,225),(170,216),(165,224),(159,240),(152,273),
                (110,273),(113,245),(116,229),(117,214),(118,197),(113.5,180)],
    "level_8": [(123,157),(216,153),(225,168),(223,181),(224,190),(226,197),(235,273),
                (184,273),(180,240),(176,225),(170,216),(165,225),(159,240),(152,273),
                (110,273),(113,245),(116,230),(117,214),(118,197),(113.5,180)],
    "golden": [(106,153),(204,145),(212,164),(210,178),(210,183),(213,190),(223,269),
               (174,269),(168,237),(163,220),(157,208),(151,217),(145,235),(140,269),
               (94,269),(97,238),(99,219),(105,204),(107,190),(101,174)],
}


def torso_mask(rgba, form, front):
    h, w = rgba.shape[:2]
    # Supersample the painted seams before intersecting with the canvas alpha.
    contour = np.array([(round(x * w * 2 / 320), round(y * h * 2 / 281))
                        for x, y in TORSO_CONTOURS[form]], np.int32)
    coverage = np.zeros((h * 2, w * 2), np.uint8)
    cv2.fillPoly(coverage, [contour], 255)
    coverage = cv2.resize(coverage, (w, h), interpolation=cv2.INTER_AREA) / 255
    alpha = rgba[..., 3]
    # The cape recolour mask omits the waist, where the buckle can cover the cape.
    hue, sat, _ = hsv_of(rgba[..., :3])
    cape = (np.minimum(hue, 360 - hue) < 17) & (sat > 0.38)
    if form == "level_8":
        cape |= (hue >= 38) & (hue <= 54) & (sat > 0.38)

    body = (coverage == 1) & (alpha > 0.5) & (front < 0.5)
    enclosed = np.maximum.accumulate(body, axis=1) & np.maximum.accumulate(body[:, ::-1], axis=1)[:, ::-1]
    cape_rows = np.any(enclosed & (coverage < 0.5) & cape & (alpha > 0.5), axis=1, keepdims=True)
    # Include the painted seam on the rows immediately beside the cape tip.
    cape_rows = cv2.dilate(cape_rows.astype(np.uint8), np.ones((7, 1), np.uint8)).astype(bool)
    coverage = np.maximum(coverage, enclosed & cape_rows)
    return coverage * (1 - front) * alpha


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
    """Back→front: fx back, base, cape tint, belt clipped to torso, front redraw,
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
        weight = lay[..., 3:] * (masks["torso"] * (1 - masks["front"]))[..., None]
        b[..., :3] = b[..., :3] * (1 - weight) + lay[..., :3] * weight
    if items.get("crown") and masks["crown"] is not None:
        b[..., 3] *= 1 - masks["crown"]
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
        sprites[k] = belt_sprite(k, BELT_SPAN)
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
        cm = cape_mask(base, a, n)
        bm = brush_cutout(base, n)
        fm = front_mask(base, bm * base[..., 3], n)
        save_mask(cm, DRAW / f"mask_cape_{n}.webp")
        save_mask(bm, DRAW / f"mask_brush_{n}.webp")
        save_mask(fm, DRAW / f"mask_front_{n}.webp")
        save_mask(torso_mask(base, n, fm), DRAW / f"mask_torso_{n}.webp")
        if n in CROWNED:
            save_mask(painted_crown_mask(base, n), DRAW / f"mask_crown_{n}.webp")
        lum = luminance(base[..., :3])
        ref = {"cape": float(lum[cm > 0.5].mean()), "brush": float(lum[(bm > 0.5) & (base[..., 3] > 0.5)].mean())}
        cx, by, cwid = a["crown"]
        bx, byy, bw, ang = a["belt"]
        def nb(m):
            x0, y0, x1, y1 = mask_bbox(m)
            return [round(x0 / cw, 4), round(y0 / ch, 4), round(x1 / cw, 4), round(y1 / ch, 4)]
        doc["forms"][n] = {
            "drawable": f"mascot_{n}",
            "painted_crown_mask": f"mask_crown_{n}" if n in CROWNED else None,
            "head_top": {"x": round(cx / cw, 4), "y": round(by / ch, 4), "width": round(cwid / cw, 4)},
            "waist": {"x": round(bx / cw, 4), "y": round(byy / ch, 4), "width": round(bw * BELT_SPAN / cw, 4), "angle": ang,
                      "clip_mask": f"mask_torso_{n}"},
            "cape": {"mask": f"mask_cape_{n}", "bbox": nb(cm), "ref_luma": round(ref["cape"], 4)},
            "brush": {"mask": f"mask_brush_{n}", "bbox": nb(bm), "ref_luma": round(ref["brush"], 4)},
            "front": {"mask": f"mask_front_{n}"},
        }
        print("layers", n, ref, flush=True)
    (ASSETS / "anchors.json").write_text(json.dumps(doc, indent=1) + "\n")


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
        masks["crown"] = read_rgba(form["painted_crown_mask"])[..., 3] if form["painted_crown_mask"] else None
        masks["torso"] = read_rgba(form["waist"]["clip_mask"])[..., 3]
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
