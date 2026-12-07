#!/usr/bin/env python3
"""Timer teeth: teeth_clean + four pixel-aligned dirt overlays + fx_sparkle.

teeth_clean       trimmed 'Adobe Express - file.png' (AI-generated), 1024 px wide, with its empty
                  light-grey mouth painted as a dark mouth with a tongue.
teeth_dirt_q1..q4 same canvas, transparent except dirt on that quadrant's teeth. Quadrants are
                  as seen by the viewer: q1 upper right, q2 upper left, q3 lower right,
                  q4 lower left. Draw on top of teeth_clean and fade alpha 1→0 while brushing.
teeth_focus_enamel_q1..q4  white where that quadrant's teeth are: masks for the spotlight and the gleam.
teeth_outlines.txt  (res/raw) each zone's outline as polylines; the app draws and animates the line.
fx_sparkle        white 4-point star with a soft glow, 256 px.
Dirt is procedural (seeded) so re-running gives identical output.
"""
import json
from pathlib import Path
import cv2
import numpy as np
from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
SRC = ROOT / "assets-source/icons/AI generated/Adobe Express - file.png"
DRAW = ROOT / "app/src/main/res/drawable-nodpi"
RAW = ROOT / "app/src/main/res/raw"
# How far outside the teeth the zone outline runs, in px of the 1024 px art.
OUTLINE_GAP = 14
PROC = ROOT / "assets-source/processed"
OUT_W = 1024

# A sticky yellow film, never brown: the brand shows no decayed teeth (BRAND_FOUNDATION).
PLAQUE = np.array([240, 222, 140]) / 255
PLAQUE_DARK = np.array([222, 192, 104]) / 255
STAIN = np.array([214, 178, 104]) / 255
# Food crumbs: (fill, rim) for a leafy bit, a carrot bit and a biscuit crumb. No red: on teeth it reads as blood.
FOODS = [
    (np.array([126, 196, 76]) / 255, np.array([70, 140, 48]) / 255),
    (np.array([246, 156, 64]) / 255, np.array([196, 104, 32]) / 255),
    (np.array([228, 186, 122]) / 255, np.array([176, 128, 70]) / 255),
]
MOUTH_TOP = np.array([92, 30, 52]) / 255
MOUTH_BOTTOM = np.array([140, 52, 72]) / 255
TONGUE = np.array([240, 128, 140]) / 255
TONGUE_SHADE = np.array([206, 90, 110]) / 255
TONGUE_LIGHT = np.array([255, 186, 192]) / 255


def load():
    im = Image.open(SRC).convert("RGBA")
    im = im.crop(im.getchannel("A").point(lambda v: 255 if v > 8 else 0).getbbox())
    h = round(im.height * OUT_W / im.width)
    return im.convert("RGBa").resize((OUT_W, h), Image.LANCZOS).convert("RGBA")


def segment(rgba):
    """Label individual teeth. Returns (list of tooth dicts, gum mask, mouth interior mask)."""
    a = rgba[..., 3] / 255
    r, g, b = [rgba[..., i] / 255 for i in range(3)]
    gum = (a > 0.5) & (r - b > 0.12)
    outline = (a > 0.5) & (b - r > 0.13) & (r < 0.82)
    free = ((a > 0.5) & ~gum & ~outline).astype(np.uint8)
    free = cv2.erode(free, np.ones((3, 3), np.uint8))
    n, lab, stats, cent = cv2.connectedComponentsWithStats(free, 4)
    H, W = a.shape
    teeth = []
    areas = stats[1:, cv2.CC_STAT_AREA]
    mouth = 1 + int(np.argmax(areas))  # the big light-grey mouth interior
    teeth_area = np.zeros((H, W), bool)
    for i in range(1, n):
        area = stats[i, cv2.CC_STAT_AREA]
        if i == mouth or area < 700 or area > 40000:
            continue
        m = (lab == i).astype(np.uint8)
        # grow back over the erode and up to the middle of the outline
        m = cv2.dilate(m, cv2.getStructuringElement(cv2.MORPH_ELLIPSE, (7, 7))) & (~gum).astype(np.uint8)
        cx, cy = cent[i]
        teeth.append({"mask": m.astype(bool), "cx": cx, "cy": cy, "area": int(area)})
        teeth_area |= m.astype(bool)
    my = cent[mouth][1]
    mx = W / 2
    for t in teeth:
        upper = t["cy"] < my
        right = t["cx"] > mx
        t["q"] = (1 if right else 2) if upper else (3 if right else 4)
        t["upper"] = upper
    # grow the interior back over the erode, up to the gums and the teeth's outlines
    interior = cv2.dilate((lab == mouth).astype(np.uint8), np.ones((5, 5), np.uint8)).astype(bool)
    interior &= (a > 0.5) & ~gum & ~teeth_area & ~outline
    return teeth, gum, interior


def tongue_mask(interior):
    """The tongue: a wide rounded hump rising from the floor of the mouth, hidden behind the lower teeth."""
    ys, xs = np.where(interior)
    H, W = interior.shape
    cx = (xs.min() + xs.max()) / 2
    floor = ys.max()
    top = ys.min() + (floor - ys.min()) * 0.38
    tongue = np.zeros((H, W), np.uint8)
    cv2.ellipse(tongue, (int(cx), int(floor)), (int((xs.max() - xs.min()) * 0.3), int(floor - top)), 0, 0, 360, 1, -1)
    return tongue.astype(bool) & interior


def paint_mouth(rgba, interior):
    """Fill the empty mouth: dark inside, shadowed under the upper teeth, with a tongue."""
    H, W = interior.shape
    out = rgba / 255
    ys, xs = np.where(interior)
    rows = np.linspace(0, 1, H)[:, None] * np.ones((1, W))
    t = np.clip((rows * H - ys.min()) / max(1, ys.max() - ys.min()), 0, 1)[..., None]
    inside = MOUTH_TOP * (1 - t) + MOUTH_BOTTOM * t
    tongue = tongue_mask(interior)
    dist = cv2.distanceTransform(tongue.astype(np.uint8), cv2.DIST_L2, 5)
    edge = np.clip(1 - dist / 26, 0, 1)[..., None]
    colour = np.where(tongue[..., None], TONGUE * (1 - edge) + TONGUE_SHADE * edge, inside)
    # the groove down its middle and a soft highlight on one side
    tys, txs = np.where(tongue)
    cx = int((txs.min() + txs.max()) / 2)
    groove = np.zeros((H, W), np.uint8)
    cv2.line(groove, (cx, int(tys.min() + 22)), (cx, int(tys.min() + (tys.max() - tys.min()) * 0.75)), 1, 6)
    g = soft(groove, 3.0)[..., None] * 0.55 * tongue[..., None]
    colour = colour * (1 - g) + TONGUE_SHADE * g
    light = np.zeros((H, W), np.uint8)
    cv2.ellipse(light, (cx - int((txs.max() - txs.min()) * 0.18), int(tys.min() + 40)), (46, 16), -8, 0, 360, 1, -1)
    hl = soft(light, 8.0)[..., None] * 0.7 * tongue[..., None]
    colour = colour * (1 - hl) + TONGUE_LIGHT * hl
    # the upper teeth cast a shadow into the mouth
    shade = np.clip(1 - (rows * H - ys.min()) / 34, 0, 1)[..., None] * 0.35
    colour = colour * (1 - shade)
    mask = soft(interior, 0.8)[..., None]
    out[..., :3] = out[..., :3] * (1 - mask) + colour * mask
    return Image.fromarray((np.clip(out, 0, 1) * 255 + 0.5).astype(np.uint8), "RGBA")


def soft(mask, s=1.2):
    return cv2.GaussianBlur(mask.astype(np.float32), (0, 0), s)


def over(dst, color, alpha):
    """Porter-Duff source-over of a flat colour with per-pixel alpha onto float RGBA dst."""
    a0 = dst[..., 3]
    a = alpha + a0 * (1 - alpha)
    rgb = (color[None, None, :] * alpha[..., None] + dst[..., :3] * a0[..., None] * (1 - alpha[..., None]))
    dst[..., :3] = np.where(a[..., None] > 1e-6, rgb / np.maximum(a, 1e-6)[..., None], 0)
    dst[..., 3] = a


def dirt_layer(shape, teeth, gum, q, rng):
    H, W = shape
    L = np.zeros((H, W, 4), np.float32)
    dist_gum = cv2.distanceTransform((~gum).astype(np.uint8), cv2.DIST_L2, 5)
    noise = cv2.GaussianBlur(rng.random((H, W)).astype(np.float32), (0, 0), 16)
    noise = (noise - noise.mean()) / (noise.std() + 1e-6)
    fuzz = cv2.GaussianBlur(rng.random((H, W)).astype(np.float32), (0, 0), 1.6)
    fuzz = (fuzz - fuzz.min()) / (fuzz.max() - fuzz.min() + 1e-6)
    all_teeth = np.zeros((H, W), bool)
    for t in teeth:
        all_teeth |= t["mask"]
    mine = [t for t in teeth if t["q"] == q]
    for t in mine:
        m = t["mask"]
        ys, xs = np.where(m)
        th = ys.max() - ys.min()
        tw = xs.max() - xs.min()
        clip = soft(m, 0.8)
        # sticky plaque film along the gum line, wavy edge, a little fuzzy
        depth = th * rng.uniform(0.18, 0.34)
        band = dist_gum < depth + noise * th * 0.045
        alpha = soft(band & m, 3.0) * clip * rng.uniform(0.72, 0.86) * (0.82 + 0.18 * fuzz)
        over(L, PLAQUE, alpha)
        # a slightly deeper yellow right at the gum
        rim = (dist_gum < depth * 0.4 + noise * th * 0.02) & m
        over(L, PLAQUE_DARK, soft(rim, 2.5) * clip * 0.45)
        # yellow film along the sides touching neighbours
        others = all_teeth & ~m
        near = cv2.dilate(others.astype(np.uint8), np.ones((15, 15), np.uint8)).astype(bool)
        edge = m & ~cv2.erode(m.astype(np.uint8), np.ones((9, 9), np.uint8)).astype(bool)
        side = edge & near
        over(L, STAIN, soft(side, 2.0) * clip * 0.55)
    # food crumbs wedged between neighbouring teeth of this quadrant (near biting edge)
    mine_sorted = sorted(mine, key=lambda t: t["cx"])
    for a_, b_ in zip(mine_sorted, mine_sorted[1:]):
        if rng.random() < 0.45:
            continue
        ya = np.where(a_["mask"])[0]
        yb = np.where(b_["mask"])[0]
        gap_x = (a_["cx"] + b_["cx"]) / 2
        if a_["upper"]:
            gy = min(ya.max(), yb.max()) - 0.18 * (ya.max() - ya.min())
        else:
            gy = max(ya.min(), yb.min()) + 0.18 * (ya.max() - ya.min())
        s = (ya.max() - ya.min()) * rng.uniform(0.11, 0.14)
        fill, rim = FOODS[int(rng.integers(len(FOODS)))]
        # two or three overlapping circles make a soft, lumpy crumb
        bit = np.zeros((H, W), np.uint8)
        for _ in range(int(rng.integers(2, 4))):
            ox, oy = rng.uniform(-0.45, 0.45, 2) * s
            cv2.circle(bit, (int(gap_x + ox), int(gy + oy)), int(s * rng.uniform(0.6, 0.85)), 1, -1)
        over(L, rim, soft(cv2.dilate(bit, np.ones((5, 5), np.uint8)), 1.0))
        over(L, fill, soft(bit, 1.0))
        dot = np.zeros((H, W), np.uint8)
        ys_, xs_ = np.where(bit)
        cv2.circle(dot, (int(xs_.mean() - s * 0.25), int(ys_.mean() - s * 0.25)), max(2, int(s * 0.22)), 1, -1)
        over(L, np.ones(3), soft(dot, 1.0) * 0.75)
    return L


def sparkle(size=256):
    N = size * 4
    yy, xx = np.mgrid[0:N, 0:N].astype(np.float32)
    u, v = (xx - N / 2) / (N / 2), (yy - N / 2) / (N / 2)
    # astroid-like 4-point star: |u|^p + |v|^p <= 1 with p < 1 gives concave sides
    p = 0.55
    star = (np.abs(u / 0.92) ** p + np.abs(v / 0.92) ** p) <= 1
    core = cv2.GaussianBlur(star.astype(np.float32), (0, 0), N * 0.004)
    glow = cv2.GaussianBlur(star.astype(np.float32), (0, 0), N * 0.05) * 0.55
    rad = np.exp(-((u ** 2 + v ** 2) / 0.04)) * 0.5
    a = np.clip(np.maximum(core, glow + rad), 0, 1)
    img = np.dstack([np.ones((N, N, 3), np.float32), a])
    out = Image.fromarray((img * 255).astype(np.uint8), "RGBA")
    return out.convert("RGBa").resize((size, size), Image.LANCZOS).convert("RGBA")


def focus_layers(teeth, shape, tongue):
    """The enamel masks per quadrant (`enamel_q<n>` images) and the zone outlines the app draws as lines."""
    # The uppermost back molars in the lower arch sit above the mouth centroid.
    # Keep the original segmentation assignments for the dirt assets.
    rows = np.arange(shape[0])[:, None]
    masks = {q: np.zeros(shape, bool) for q in (1, 2, 3, 4)}
    for tooth in teeth:
        q = tooth["q"]
        if q <= 2 and tooth["cy"] > shape[0] * 0.44:
            q += 2
        masks[q] |= tooth["mask"]
    all_teeth = np.logical_or.reduce(list(masks.values()))
    gap = cv2.getStructuringElement(cv2.MORPH_ELLIPSE, (61, 61))
    # The line runs this far outside the teeth, so the dirt fading under it stays visible.
    reach = cv2.getStructuringElement(cv2.MORPH_ELLIPSE, (2 * OUTLINE_GAP + 1, 2 * OUTLINE_GAP + 1))
    line = cv2.getStructuringElement(cv2.MORPH_ELLIPSE, (45, 45))

    def outline(region, keep=None):
        # The edge of the zone, OUTLINE_GAP px out, as polylines. [keep] limits it to one side: the
        # closed edge is cut into the runs that lie inside it.
        blob = cv2.morphologyEx(region.astype(np.uint8), cv2.MORPH_CLOSE, gap)
        grown = cv2.dilate(blob, reach)
        contours, _ = cv2.findContours(grown, cv2.RETR_LIST, cv2.CHAIN_APPROX_NONE)
        lines = []
        for c in contours:
            pts = c[:, 0, :]
            if len(pts) < 120:
                continue
            if keep is None:
                lines.append((np.vstack([pts, pts[:1]]), True))
                continue
            inside = bridge(keep[pts[:, 1], pts[:, 0]], 40)
            if inside.all():
                lines.append((np.vstack([pts, pts[:1]]), True))
                continue
            if not inside.any():
                continue
            # Start just after a dropped point so no run wraps around the end of the array.
            shift = int(np.argmin(inside))
            pts, inside = np.roll(pts, -shift, axis=0), np.roll(inside, -shift)
            run = []
            for p, k in zip(pts, inside):
                if k:
                    run.append(p)
                elif run:
                    lines.append((np.array(run), False))
                    run = []
            if run:
                lines.append((np.array(run), False))
        return [smooth(l, closed) for l, closed in lines if len(l) >= 150]

    def side(region, top):
        # Pixels above (or below) the middle of the zone in each column.
        cols = region.any(axis=0)
        upper_edge = np.argmax(region, axis=0)
        lower_edge = shape[0] - 1 - np.argmax(region[::-1], axis=0)
        middle = np.where(cols, (upper_edge + lower_edge) / 2, shape[0] / 2)
        return rows < middle if top else rows > middle

    outlines = {}
    for q, mask in masks.items():
        enamel = np.ones((*shape, 4), np.float32)
        enamel[..., 3] = soft(mask)
        yield f"enamel_q{q}", enamel
        outlines[f"q{q}"] = outline(mask)
        # Upper teeth face out at the top (gumline) and in at the bottom (bite); lower teeth the reverse.
        outlines[f"outer_q{q}"] = outline(mask, side(mask, top=q <= 2))
        outlines[f"inner_q{q}"] = outline(mask, side(mask, top=q > 2))
    upper = masks[1] | masks[2]
    lower = masks[3] | masks[4]
    bite = (cv2.dilate(upper.astype(np.uint8), line).astype(bool) & side(upper, top=False)) | (
        cv2.dilate(lower.astype(np.uint8), line).astype(bool) & side(lower, top=True))
    # the last Pro zone is the biting edges and the tongue
    tongue_ring = cv2.dilate(tongue.astype(np.uint8), line).astype(bool) & side(tongue, top=True)
    outlines["finish"] = outline(all_teeth | tongue, bite | tongue_ring)
    write_outlines(outlines, shape)


def bridge(inside, gap):
    """Fills runs of False shorter than [gap] in a closed loop, so one side is not cut into crumbs."""
    if inside.all() or not inside.any():
        return inside
    shift = int(np.argmax(inside))
    out = np.roll(inside, -shift).copy()
    i = 0
    while i < len(out):
        if out[i]:
            i += 1
            continue
        j = i
        while j < len(out) and not out[j]:
            j += 1
        if j - i < gap:
            out[i:j] = True
        i = j
    return np.roll(out, shift)


def smooth(pts, closed, step=6.0, window=7):
    """Evens out the pixel staircase: resample every [step] px, then a moving average."""
    pts = pts.astype(np.float64)
    seg = np.linalg.norm(np.diff(pts, axis=0), axis=1)
    at = np.concatenate([[0], np.cumsum(seg)])
    n = max(int(at[-1] / step), 4)
    even = np.linspace(0, at[-1], n)
    pts = np.column_stack([np.interp(even, at, pts[:, 0]), np.interp(even, at, pts[:, 1])])
    k = np.ones(window) / window
    if closed:
        pad = np.vstack([pts[-window:], pts, pts[:window]])
        pts = np.column_stack([np.convolve(pad[:, i], k, "same")[window:-window] for i in (0, 1)])
        pts[-1] = pts[0]
    else:
        pad = np.vstack([np.repeat(pts[:1], window, 0), pts, np.repeat(pts[-1:], window, 0)])
        pts = np.column_stack([np.convolve(pad[:, i], k, "same")[window:-window] for i in (0, 1)])
    return pts, closed


def write_outlines(outlines, shape):
    """res/raw/teeth_outlines.txt: one line per polyline, `zone closed|open x y x y ...` as fractions of the art."""
    h, w = shape
    with open(RAW / "teeth_outlines.txt", "w") as f:
        for zone, lines in outlines.items():
            for pts, closed in lines:
                coords = " ".join(f"{x / w:.4f} {y / h:.4f}" for x, y in pts)
                f.write(f"{zone} {'closed' if closed else 'open'} {coords}\n")


def to_img(f):
    return Image.fromarray((np.clip(f, 0, 1) * 255 + 0.5).astype(np.uint8), "RGBA")


def main():
    clean = load()
    rgba = np.asarray(clean).astype(np.float32)
    teeth, gum, interior = segment(rgba)
    clean = paint_mouth(rgba, interior)
    clean.save(DRAW / "teeth_clean.webp", "WEBP", lossless=True, method=6, exact=False)
    for name, layer in focus_layers(teeth, gum.shape, tongue_mask(interior)):
        to_img(layer).save(DRAW / f"teeth_focus_{name}.webp", "WEBP", lossless=True, method=6)
    rng = np.random.default_rng(7)
    info = {"canvas": list(clean.size), "teeth": []}
    for q in (1, 2, 3, 4):
        L = dirt_layer(gum.shape, teeth, gum, q, rng)
        to_img(L).save(DRAW / f"teeth_dirt_q{q}.webp", "WEBP", lossless=True, method=6, exact=False)
    for t in teeth:
        info["teeth"].append({"q": t["q"], "cx": round(t["cx"] / clean.width, 4), "cy": round(t["cy"] / clean.height, 4)})
    (PROC / "teeth_segmentation.json").write_text(json.dumps(info, indent=1))
    sparkle().save(DRAW / "fx_sparkle.webp", "WEBP", lossless=True, method=6, exact=False)
    print("teeth:", {q: sum(t["q"] == q for t in teeth) for q in (1, 2, 3, 4)})


if __name__ == "__main__":
    main()
