#!/usr/bin/env python3
"""Timer teeth: teeth_clean + four pixel-aligned dirt overlays + fx_sparkle.

teeth_clean       trimmed 'Adobe Express - file.png' (AI-generated), 1024 px wide.
teeth_dirt_q1..q4 same canvas, transparent except dirt on that quadrant's teeth. Quadrants are
                  as seen by the viewer: q1 upper right, q2 upper left, q3 lower right,
                  q4 lower left. Draw on top of teeth_clean and fade alpha 1→0 while brushing.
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
PROC = ROOT / "assets-source/processed"
OUT_W = 1024

PLAQUE = np.array([228, 205, 128]) / 255
PLAQUE_DARK = np.array([196, 160, 84]) / 255
TARTAR = np.array([104, 72, 40]) / 255
STAIN = np.array([170, 128, 72]) / 255
FOOD = np.array([52, 128, 44]) / 255
FOOD_DARK = np.array([30, 84, 28]) / 255


def load():
    im = Image.open(SRC).convert("RGBA")
    im = im.crop(im.getchannel("A").point(lambda v: 255 if v > 8 else 0).getbbox())
    h = round(im.height * OUT_W / im.width)
    return im.convert("RGBa").resize((OUT_W, h), Image.LANCZOS).convert("RGBA")


def segment(rgba):
    """Label individual teeth. Returns (labels, list of tooth dicts, gum mask)."""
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
    for i in range(1, n):
        area = stats[i, cv2.CC_STAT_AREA]
        if i == mouth or area < 700 or area > 40000:
            continue
        m = (lab == i).astype(np.uint8)
        # grow back over the erode and up to the middle of the outline
        m = cv2.dilate(m, cv2.getStructuringElement(cv2.MORPH_ELLIPSE, (7, 7))) & (~gum).astype(np.uint8)
        cx, cy = cent[i]
        teeth.append({"mask": m.astype(bool), "cx": cx, "cy": cy, "area": int(area)})
    my = cent[mouth][1]
    mx = W / 2
    for t in teeth:
        upper = t["cy"] < my
        right = t["cx"] > mx
        t["q"] = (1 if right else 2) if upper else (3 if right else 4)
        t["upper"] = upper
    return teeth, gum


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
        # plaque band along the gum line, wavy edge
        depth = th * rng.uniform(0.18, 0.34)
        band = dist_gum < depth + noise * th * 0.045
        alpha = soft(band & m, 1.5) * clip * rng.uniform(0.75, 0.92)
        over(L, PLAQUE, alpha)
        # darker rim inside the plaque, then tartar line right at the gum
        rim = (dist_gum < depth * 0.4 + noise * th * 0.02) & m
        over(L, PLAQUE_DARK, soft(rim, 1.5) * clip * 0.55)
        if rng.random() < 0.55:
            tart = (dist_gum < th * rng.uniform(0.06, 0.1)) & m
            over(L, TARTAR, soft(tart, 1.2) * clip * 0.85)
        # brown interdental stains along the sides touching neighbours
        others = all_teeth & ~m
        near = cv2.dilate(others.astype(np.uint8), np.ones((15, 15), np.uint8)).astype(bool)
        edge = m & ~cv2.erode(m.astype(np.uint8), np.ones((9, 9), np.uint8)).astype(bool)
        side = edge & near
        over(L, STAIN, soft(side, 1.5) * clip * 0.8)
        # occasional brown spot
        if rng.random() < 0.4:
            yy = ys.min() + th * (rng.uniform(0.55, 0.75) if t["upper"] else rng.uniform(0.25, 0.45))
            xx = t["cx"] + rng.uniform(-0.15, 0.15) * tw
            spot = np.zeros((H, W), np.uint8)
            r = max(4, int(tw * rng.uniform(0.09, 0.14)))
            cv2.ellipse(spot, (int(xx), int(yy)), (r, int(r * 0.85)), rng.uniform(0, 180), 0, 360, 1, -1)
            over(L, STAIN, soft(spot.astype(bool) & m, 1.5) * 0.85)
    # green food bits wedged between neighbouring teeth of this quadrant (near biting edge)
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
        s = (ya.max() - ya.min()) * rng.uniform(0.13, 0.19)
        ang = rng.uniform(0, 2 * np.pi)
        pts = np.array([[gap_x + s * np.cos(ang + k * 2.1 + rng.uniform(-0.3, 0.3)),
                         gy + s * np.sin(ang + k * 2.1 + rng.uniform(-0.3, 0.3))] for k in range(3)], np.int32)
        bit = np.zeros((H, W), np.uint8)
        cv2.fillPoly(bit, [pts], 1)
        bit = cv2.morphologyEx(bit, cv2.MORPH_OPEN, np.ones((3, 3), np.uint8))
        over(L, FOOD_DARK, soft(cv2.dilate(bit, np.ones((5, 5), np.uint8)), 0.8))
        over(L, FOOD, soft(bit, 0.8))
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


def focus_layers(teeth, shape):
    # The uppermost back molars in the lower arch sit above the mouth centroid.
    # Keep the original segmentation assignments for the dirt assets.
    rows = np.arange(shape[0])[:, None]
    masks = {q: np.zeros(shape, bool) for q in (1, 2, 3, 4)}
    for tooth in teeth:
        q = tooth["q"]
        if q <= 2 and tooth["cy"] > shape[0] * 0.44:
            q += 2
        masks[q] |= tooth["mask"]
    blue = np.array([43, 114, 201]) / 255
    sky = np.array([87, 181, 250]) / 255
    kernel = cv2.getStructuringElement(cv2.MORPH_ELLIPSE, (15, 15))

    def layer(active, edge, inactive):
        overlay = np.zeros((*shape, 4), np.float32)
        over(overlay, blue, soft(inactive) * 0.09)
        over(overlay, sky, soft(active) * 0.31)
        over(overlay, blue, soft(edge, 1.4) * 0.88)
        return overlay

    bite_edges = np.zeros(shape, bool)
    all_teeth = np.logical_or.reduce(list(masks.values()))
    for q, mask in masks.items():
        enamel = np.ones((*shape, 4), np.float32)
        enamel[..., 3] = soft(mask)
        yield f"enamel_q{q}", enamel
        contour = mask & ~cv2.erode(mask.astype(np.uint8), kernel).astype(bool)
        inactive = all_teeth & ~mask
        yield f"q{q}", layer(mask, contour, inactive)

        # Follow each column's actual tooth edge, including the curved lower row.
        upper_edge = np.argmax(mask, axis=0)
        lower_edge = shape[0] - 1 - np.argmax(mask[::-1], axis=0)
        near_top = rows - upper_edge
        near_bottom = lower_edge - rows
        inner = near_bottom if q <= 2 else near_top
        outer = near_top if q <= 2 else near_bottom
        for surface, distance in (("inner", inner), ("outer", outer)):
            edge = mask & (distance < 9)
            yield f"{surface}_q{q}", layer(mask & (distance < 24), edge, inactive)
        bite_edges |= mask & (inner < 9)
    yield "finish", layer(all_teeth, bite_edges, np.zeros(shape, bool))


def to_img(f):
    return Image.fromarray((np.clip(f, 0, 1) * 255 + 0.5).astype(np.uint8), "RGBA")


def main():
    clean = load()
    clean.save(DRAW / "teeth_clean.webp", "WEBP", lossless=True, method=6, exact=False)
    rgba = np.asarray(clean).astype(np.float32)
    teeth, gum = segment(rgba)
    for name, layer in focus_layers(teeth, gum.shape):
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
