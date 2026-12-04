#!/usr/bin/env python3
"""Step 2 of the mascot pipeline: cut-outs, common canvas for evolution forms, avatars.

Reads the BiRefNet masks from mascot_masks.py and writes:
  res/drawable-nodpi/mascot_level_1..8, mascot_golden   (shared canvas, feet on one baseline,
                                                         head centred on one x)
  res/drawable-nodpi/mascot_<pose>                      (trimmed, consistent padding)
  res/drawable-nodpi/mascot_avatar_level_1..8, _golden  (square head-and-shoulders crops)
  assets-source/processed/forms/<form>.png              (full-res RGBA on the shared canvas,
                                                         input for mascot_layers.py)
  assets-source/processed/forms/canvas.json             (canvas geometry + per-form metrics)
"""
import json
import sys
from pathlib import Path
import cv2
import numpy as np
from PIL import Image
sys.path.insert(0, str(Path(__file__).parent))
from mascot_masks import working_image, PROC, ROOT, WORK

DRAW = ROOT / "app/src/main/res/drawable-nodpi"
FORMS = [f"level_{i}" for i in range(1, 9)] + ["golden"]
POSES = ["standing", "sad", "celebrating", "winking", "parent", "logo"]
MAX_EDGE = 1024
PAD = 0.03  # padding around trimmed art, fraction of the long edge


# Hand-made cut-outs supplied by the product owner. Their edges are rougher than BiRefNet's, but
# they exclude the clouds BiRefNet keeps next to the arms, so they bound our mask (dilated).
NOBG = {
    "standing": "Brushy-standing.png", "sad": "Brushy-being-sad.png",
    "celebrating": "Brushy-Celebrating.png", "parent": "Brushy-Parent.png", "level_1": "Brushy-Level1.png",
}


# Cloud pieces fused with an arm (no drawn contour there): erased with a polygon that follows
# the arm's curve, in source-image pixels.
ERASE = {
    "parent": (2048, [(1455, 860), (1455, 1000), (1530, 1030), (1590, 1090), (1620, 1160), (1636, 1225),
                      (1900, 1225), (1900, 860)]),
}


def fill(img, w):
    """Fill img everywhere by normalized convolution from pixels where w > 0 (coarse-to-fine)."""
    out = np.zeros_like(img)
    have = np.zeros(w.shape, np.float32)
    for s in (2, 6, 18, 54, 160):
        num = cv2.GaussianBlur(img * w[..., None], (0, 0), s)
        den = cv2.GaussianBlur(w, (0, 0), s)
        est = num / np.maximum(den, 1e-6)[..., None]
        take = (den > 1e-3) & (have == 0)
        out[take] = est[take]
        have[take] = 1
    return out


def smoothstep(e0, e1, x):
    t = np.clip((x - e0) / (e1 - e0), 0, 1)
    return t * t * (3 - 2 * t)


def cutout(name):
    """RGBA float array: colour decontaminated against the local sky colour."""
    c = np.asarray(working_image(name), np.float32) / 255
    a = np.asarray(Image.open(PROC / "mascot_masks" / f"{name}.png").convert("L"), np.float32) / 255
    if name in NOBG:
        ref = Image.open(ROOT / "assets-source/avatar/No background" / NOBG[name]).getchannel("A")
        ref = np.asarray(ref.resize((WORK, WORK), Image.LANCZOS), np.float32) / 255
        ref = cv2.GaussianBlur(cv2.dilate(ref, np.ones((15, 15), np.uint8)), (0, 0), 3)
        a = a * np.clip(ref * 1.5, 0, 1)
    if name in ERASE:
        size, pts = ERASE[name]
        er = np.zeros((WORK, WORK), np.float32)
        cv2.fillPoly(er, [(np.array(pts) * WORK / size).astype(np.int32)], 1.0)
        a = a * (1 - cv2.GaussianBlur(er, (0, 0), 1.5))
    a[a < 0.02] = 0
    bg = fill(c, (a < 0.02).astype(np.float32))
    fg_in = fill(c, (a > 0.97).astype(np.float32))
    solved = np.clip((c - (1 - a[..., None]) * bg) / np.maximum(a, 0.05)[..., None], 0, 1)
    t = smoothstep(0.15, 0.6, a)[..., None]
    f = np.where(a[..., None] > 0.97, c, fg_in * (1 - t) + solved * t)
    return np.dstack([f, a])


def to_img(rgba):
    return Image.fromarray((np.clip(rgba, 0, 1) * 255 + 0.5).astype(np.uint8), "RGBA")


def save_webp(img, path):
    img.save(path, "WEBP", lossless=True, method=6)


def head_and_base(rgba, golden=False):
    """(head centre x, tooth top y, feet baseline y) in working pixels."""
    rgb, a = rgba[..., :3], rgba[..., 3]
    if golden:
        body = (a > 0.9) & (rgb[..., 0] > 0.6) & (rgb[..., 2] < 0.45) & (rgb[..., 0] - rgb[..., 2] > 0.3)
    else:
        mx, mn = rgb.max(2), rgb.min(2)
        body = (a > 0.9) & (mn > 0.55) & (mx - mn < 0.2)
    base = int(np.where(a > 0.5)[0].max())
    rows = np.where(body.sum(1) > 150)[0]
    top = int(rows.min())
    if golden:  # skip the golden crown: tooth starts where the body gets wide
        rows = np.where(body.sum(1) > 450)[0]
        top = int(rows.min())
    seg = body[top + 120:top + 140].any(0).astype(np.int8)
    d = np.diff(np.r_[0, seg, 0])
    starts, ends = np.where(d == 1)[0], np.where(d == -1)[0]
    k = int(np.argmax(ends - starts))
    return (starts[k] + ends[k]) / 2, top, base


def trim_box(a, thr=0.02):
    ys, xs = np.where(a > thr)
    return xs.min(), ys.min(), xs.max() + 1, ys.max() + 1


def register(src_a, dst_a, init):
    """Affine transform mapping src alpha onto dst alpha (ECC on blurred masks)."""
    def prep(a):
        return cv2.GaussianBlur(cv2.resize(a, None, fx=0.25, fy=0.25), (0, 0), 2)
    S = np.diag([0.25, 0.25, 1]).astype(np.float32)
    M = (S @ np.vstack([init, [0, 0, 1]]) @ np.linalg.inv(S))[:2].astype(np.float32)
    crit = (cv2.TERM_CRITERIA_EPS | cv2.TERM_CRITERIA_COUNT, 300, 1e-6)
    _, M = cv2.findTransformECC(prep(dst_a), prep(src_a), M, cv2.MOTION_AFFINE, crit, None, 5)
    return (np.linalg.inv(S) @ np.vstack([M, [0, 0, 1]]) @ S)[:2]


def warp(rgba, M, size):
    """Premultiplied warp so transparent colour does not bleed into edges."""
    pm = np.dstack([rgba[..., :3] * rgba[..., 3:], rgba[..., 3]])
    w = cv2.warpAffine(pm, M.astype(np.float32), size, flags=cv2.INTER_LINEAR, borderValue=0)
    a = w[..., 3:]
    return np.dstack([np.where(a > 1e-4, w[..., :3] / np.maximum(a, 1e-4), 0), a])


def build_forms():
    cut = {n: cutout(n) for n in FORMS}
    # levels: pure translation (head centre x, feet baseline); same source scale
    X0, Y0 = WORK, WORK  # head centre / baseline in an oversized intermediate space
    T = {}
    metrics = {}
    for n in FORMS[:-1]:
        hx, top, base = head_and_base(cut[n])
        metrics[n] = (hx, top, base)
        T[n] = np.float32([[1, 0, X0 - hx], [0, 1, Y0 - base]])
    # golden shares level 8's pose but not its framing/scale: register it onto level 8
    a8, ag = cut["level_8"][..., 3], cut["golden"][..., 3]
    b8, bg = trim_box(a8), trim_box(ag)
    s0 = (b8[3] - b8[1]) / (bg[3] - bg[1])
    init = np.float32([[s0, 0, b8[0] - bg[0] * s0], [0, s0, b8[3] - bg[3] * s0]])
    G = register(ag, a8, init)
    T["golden"] = (np.vstack([T["level_8"], [0, 0, 1]]) @ np.vstack([G, [0, 0, 1]]))[:2].astype(np.float32)
    boxes = []
    for n in FORMS:
        x0, y0, x1, y1 = trim_box(cut[n][..., 3])
        corners = np.float32([[x0, y0, 1], [x1, y0, 1], [x0, y1, 1], [x1, y1, 1]]) @ T[n].T
        boxes.append((*corners.min(0), *corners.max(0)))
    bx0 = min(b[0] for b in boxes); by0 = min(b[1] for b in boxes)
    bx1 = max(b[2] for b in boxes); by1 = max(b[3] for b in boxes)
    pad = PAD * max(bx1 - bx0, by1 - by0)
    bx0, by0, bx1, by1 = bx0 - pad, by0 - pad, bx1 + pad, by1 + pad * 0.5
    W, H = int(round(bx1 - bx0)), int(round(by1 - by0))
    scale = MAX_EDGE / max(W, H)
    out_w, out_h = int(round(W * scale)), int(round(H * scale))
    fdir = PROC / "forms"
    fdir.mkdir(parents=True, exist_ok=True)
    meta = {"work_canvas": [W, H], "canvas": [out_w, out_h], "forms": {}}
    shift = np.float32([[1, 0, -bx0], [0, 1, -by0], [0, 0, 1]])
    for n in FORMS:
        M = (shift @ np.vstack([T[n], [0, 0, 1]]))[:2]
        full = to_img(warp(cut[n], M, (W, H)))
        full.save(fdir / f"{n}.png")
        save_webp(full.resize((out_w, out_h), Image.LANCZOS), DRAW / f"mascot_{n}.webp")
        ref = metrics.get(n, metrics["level_8"])
        meta["forms"][n] = {"transform": M.tolist(), "head_cx": float(X0 - bx0),
                            "tooth_top": float((M @ np.float32([ref[0], ref[1], 1]))[1]) if n != "golden"
                            else meta["forms"]["level_8"]["tooth_top"],
                            "baseline": float(Y0 - by0)}
        print("mascot", n, out_w, out_h, flush=True)
    (fdir / "canvas.json").write_text(json.dumps(meta, indent=1))
    return meta


def build_avatars(meta):
    """Square head-and-shoulders crop for the Dom bubble: the same size for every form, centred on
    the head and starting a fixed margin above each form's own tooth top, so the whole head (and
    the crown of the top forms) sits inside the round frame and the shoulders run off the bottom."""
    fdir = PROC / "forms"
    f = meta["forms"]
    side = 1200  # working px; head is ~680 px wide
    for n in FORMS:
        x0, y0 = int(f[n]["head_cx"] - side / 2), int(f[n]["tooth_top"] - 150)
        im = Image.open(fdir / f"{n}.png").crop((x0, y0, x0 + side, y0 + side))
        save_webp(im.resize((512, 512), Image.LANCZOS), DRAW / f"mascot_avatar_{n}.webp")
        print("avatar", n, flush=True)
    # Level 1's form holds a pacifier, which 7–11 year olds read as "baby" (UX audit C7): its
    # avatar comes from the standing pose, framed the same way (head ~560 px wide, centred at 608).
    head, cx, top = 560, 608, 26
    side = int(head * 1200 / 680)
    y0 = int(top - head * 150 / 680)
    im = Image.open(DRAW / "mascot_standing.webp").convert("RGBA").crop((cx - side // 2, y0, cx - side // 2 + side, y0 + side))
    save_webp(im.resize((512, 512), Image.LANCZOS), DRAW / "mascot_avatar_level_1.webp")


def build_poses():
    for n in POSES:
        rgba = cutout(n)
        x0, y0, x1, y1 = trim_box(rgba[..., 3])
        w, h = x1 - x0, y1 - y0
        pad = int(PAD * max(w, h))
        side_pad = pad
        canvas = np.zeros((h + pad + pad // 2, w + 2 * side_pad, 4), np.float32)
        canvas[pad:pad + h, side_pad:side_pad + w] = rgba[y0:y1, x0:x1]
        img = to_img(canvas)
        img.thumbnail((MAX_EDGE, MAX_EDGE), Image.LANCZOS)
        save_webp(img, DRAW / f"mascot_{n}.webp")
        print("pose", n, img.size, flush=True)


if __name__ == "__main__":
    DRAW.mkdir(parents=True, exist_ok=True)
    what = sys.argv[1:] or ["forms", "poses"]
    if "forms" in what:
        build_avatars(build_forms())
    elif "avatars" in what:  # re-crop only, from the forms already built
        build_avatars(json.loads((PROC / "forms" / "canvas.json").read_text()))
    if "poses" in what:
        build_poses()
