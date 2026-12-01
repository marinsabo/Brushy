#!/usr/bin/env python3
"""Extract Doctor Brushy from the Real-ESRGAN Figma crops (upscale_sources.py)."""
from pathlib import Path

import cv2
import numpy as np
from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
PROC = ROOT / "assets-source/processed"
DRAW = ROOT / "app/src/main/res/drawable-nodpi"

# Traces in a 530 × 550 reference view of each crop. The crown of the tooth is
# nearly white on white, so colour alone cannot close its silhouette.
HEADS = {
    "doctor": [
        [(79, 171), (53, 105), (84, 55), (143, 40)],
        [(143, 40), (172, 25), (201, 60), (234, 48)],
        [(234, 48), (283, 26), (300, 41), (304, 90)],
        [(304, 90), (309, 116), (307, 151), (300, 173)],
    ],
    "doctor_thumbs": [
        [(145, 180), (115, 116), (139, 55), (197, 33)],
        [(197, 33), (220, 25), (246, 32), (267, 42)],
        [(267, 42), (313, 66), (337, 21), (374, 37)],
        [(374, 37), (409, 52), (407, 132), (386, 175)],
    ],
}


def curve(points):
    t = np.linspace(0, 1, 120)[:, None]
    a, b, c, d = np.asarray(points)
    return (1-t)**3 * a + 3*(1-t)**2*t * b + 3*(1-t)*t**2 * c + t**3 * d


def cut(rgb, name):
    height, width = rgb.shape[:2]
    scale = np.array([width / 530, height / 550])
    head = np.zeros((height, width), np.uint8)
    points = np.concatenate([*(curve(segment) for segment in HEADS[name]), [(275, 216), (170, 214)]])
    if name == "doctor_thumbs":
        points[-2:] = [(360, 208), (232, 209)]
    cv2.fillPoly(head, [np.round(points * scale).astype(np.int32)], 1)
    # Dark outlines form a barrier. Seal small gaps before flooding from outside.
    outline = (rgb.min(axis=2) < 225).astype(np.uint8)
    if name == "doctor":
        outline[:, -int(8 * scale[0]):] = 0  # Figma card border
    # Along the pale upper head the trace is more reliable than isolated shading.
    stop = round((156 if name == "doctor" else 164) * scale[1])
    right = round((312 if name == "doctor" else 414) * scale[0])
    outline[:stop, :right] = head[:stop, :right]
    kernel = cv2.getStructuringElement(cv2.MORPH_ELLIPSE, (5, 5))
    barrier = cv2.morphologyEx(outline | head, cv2.MORPH_CLOSE, kernel)
    _, labels, stats, _ = cv2.connectedComponentsWithStats(barrier, 8)
    silhouette = (labels == 1 + stats[1:, cv2.CC_STAT_AREA].argmax()).astype(np.uint8)
    if name == "doctor":
        # The blue liquid drop is intentionally detached from the tube.
        x0, y0 = (np.array([360, 77]) * scale).astype(int)
        x1, y1 = (np.array([381, 93]) * scale).astype(int)
        silhouette[y0:y1, x0:x1] |= outline[y0:y1, x0:x1]
    padded = np.pad(silhouette, 1)
    cv2.floodFill(padded, None, (0, 0), 2)
    silhouette = (padded[1:-1, 1:-1] != 2).astype(np.uint8)

    # Recover antialias coverage from the dark outline in a narrow edge band.
    # The white head uses the smoothed trace wherever the outline has low contrast.
    matte = cv2.GaussianBlur(silhouette.astype(np.float32), (0, 0), 0.85)
    depth = np.maximum(254 - rgb.min(axis=2).astype(np.float32), 0)
    local_depth = cv2.dilate(depth, np.ones((5, 5), np.uint8))
    edge_alpha = np.clip(depth / np.maximum(local_depth, 1), 0, 1)
    alpha = np.where((matte > 0.015) & (matte < 0.985) & (local_depth > 75),
                     edge_alpha, matte)
    alpha[alpha < 0.012] = 0
    alpha[alpha > 0.985] = 1
    # Undo the screenshot's near-white matte before storing straight RGB.
    foreground = 254 + (rgb.astype(np.float32) - 254) / np.maximum(alpha[..., None], 0.01)
    return np.dstack([np.clip(foreground, 0, 255), alpha * 255]).round().astype(np.uint8)


def worried(rgba):
    """Retouch the brows and mouth while retaining the original eyes and pose."""
    rgb = rgba[..., :3].copy()
    h, w = rgb.shape[:2]
    scale = np.array([w / 530, h / 550])

    def path(points):
        return np.round(curve(points) * scale).astype(np.int32)

    erase = np.zeros((h, w), np.uint8)
    for a, b in [((157, 60), (200, 80)), ((236, 62), (278, 80)), ((173, 141), (248, 163))]:
        cv2.rectangle(erase, tuple((a * scale).astype(int)), tuple((b * scale).astype(int)), 255, -1)
    rgb = cv2.inpaint(rgb, erase, 4, cv2.INPAINT_TELEA)
    for segment in [
        [(163, 78), (176, 79), (187, 69), (193, 65)],
        [(240, 65), (246, 71), (256, 79), (271, 79)],
        [(192, 161), (203, 143), (223, 142), (238, 158)],
    ]:
        cv2.polylines(rgb, [path(segment)], False, (52, 69, 105), 4, cv2.LINE_AA)
    return np.dstack([rgb, rgba[..., 3]])


def save(name, rgba):
    img = Image.fromarray(rgba)
    x0, y0, x1, y1 = img.getbbox(alpha_only=True)
    pad = round(max(x1 - x0, y1 - y0) * 0.03)
    img = img.crop((x0 - pad, y0 - pad, x1 + pad, y1 + pad))
    img.save(DRAW / f"mascot_{name}.webp", lossless=True, method=6)


def main():
    for name in HEADS:
        with Image.open(PROC / "upscaled" / f"{name}.png") as source:
            rgba = cut(np.asarray(source.convert("RGB")), name)
        save(name, rgba)
        if name == "doctor":
            save("doctor_worried", worried(rgba))


if __name__ == "__main__":
    main()
