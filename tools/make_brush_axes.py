#!/usr/bin/env python3
"""Per-form data for brushes worn as pictures (layer_brush_<id>, tools/make_brush_sprites.py).

For every form in anchors.json this finds the painted brush's axis from mask_brush_<form>: the
handle end, the bristle end (the brighter end) and which side the bristles face. It also writes
nobrush_<form>.webp: the base art inside the brush's box with the brush painted out (inpainted),
so a thinner new brush leaves no hole. Both are stored under the form's "brush_sprite" key.
"""
import json
import cv2
import numpy as np
from PIL import Image

from cosmetics import DRAW, ROOT, luminance

ANCHORS = ROOT / "app/src/main/assets/mascot/anchors.json"


def rgba(name):
    return np.asarray(Image.open(DRAW / f"{name}.webp").convert("RGBA")).astype(np.float32) / 255


def axis(base, mask):
    h, w = mask.shape
    ys, xs = np.nonzero(mask > 0.5)
    pts = np.stack([xs, ys], 1).astype(np.float32)
    centre = pts.mean(0)
    _, vecs = np.linalg.eigh(np.cov((pts - centre).T))
    d = vecs[:, 1]
    along = (pts - centre) @ d
    lo, hi = np.percentile(along, 0.5), np.percentile(along, 99.5)
    luma = luminance(base[ys, xs, :3])
    # The bristle head is the brighter end.
    if luma[along > lo + 0.8 * (hi - lo)].mean() < luma[along < lo + 0.2 * (hi - lo)].mean():
        d, along, lo, hi = -d, -along, -hi, -lo
    handle, tip = centre + d * lo, centre + d * hi
    normal = np.array([d[1], -d[0]])  # the sprite's "up" once rotated onto d (y grows downwards)
    across = (pts - centre) @ normal
    head = along > lo + 0.8 * (hi - lo)
    flip = bool(np.median(across[head]) < np.median(across[~head]))
    thickness = float(np.percentile(np.abs(across[~head] - np.median(across[~head])), 95) * 2)
    return {
        "from": [round(float(handle[0]) / w, 4), round(float(handle[1]) / h, 4)],
        "to": [round(float(tip[0]) / w, 4), round(float(tip[1]) / h, 4)],
        "flip": flip,
        "thickness": round(thickness / w, 4),
    }


def patch(base, mask, name):
    """Brush painted out of its bounding box (RGB and alpha inpainted separately)."""
    grown = cv2.dilate((mask > 0.05).astype(np.uint8), np.ones((7, 7), np.uint8))
    ys, xs = np.nonzero(grown)
    x0, y0, x1, y1 = xs.min(), ys.min(), xs.max() + 1, ys.max() + 1
    rgb8 = (base[..., :3] * 255 + .5).astype(np.uint8)
    a8 = (base[..., 3] * 255 + .5).astype(np.uint8)
    rgb = cv2.inpaint(rgb8, grown, 9, cv2.INPAINT_TELEA)
    alpha = cv2.inpaint(a8, grown, 9, cv2.INPAINT_TELEA)
    out = np.dstack([rgb, alpha])[y0:y1, x0:x1]
    Image.fromarray(out, "RGBA").save(DRAW / f"{name}.webp", "WEBP", quality=92, method=6)
    h, w = mask.shape
    return [round(x0 / w, 4), round(y0 / h, 4), round(x1 / w, 4), round(y1 / h, 4)]


def main():
    anchors = json.loads(ANCHORS.read_text())
    for key, form in anchors["forms"].items():
        brush = form.get("brush")
        if not brush:
            continue
        base = rgba(form["drawable"])
        mask = rgba(brush["mask"])[..., 3]
        data = axis(base, mask)
        data["patch"] = f"nobrush_{key}"
        data["patch_bbox"] = patch(base, mask, data["patch"])
        form["brush_sprite"] = data
        print(key, data)
    ANCHORS.write_text(json.dumps(anchors, indent=1, ensure_ascii=False) + "\n")


if __name__ == "__main__":
    main()
