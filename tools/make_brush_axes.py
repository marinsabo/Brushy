#!/usr/bin/env python3
"""Per-form data for brushes worn as pictures (layer_brush_<id>, tools/make_brush_sprites.py).

For every form in anchors.json this finds the painted brush's axis from mask_brush_<form>: the
handle end, the bristle end (the brighter end) and which side the bristles face. It also writes
nobrush_<form>.webp: the base art inside the brush's box with the brush painted out (inpainted),
so a thinner new brush leaves no hole. Both are stored under the form's "brush_sprite" key.

    make_brush_axes.py [--ai DIR]

With --ai, a form whose DIR/nobrush_<form>.png exists (the base art on white with the brush
painted out by an image model) takes the patch from that picture instead: aligned onto the base
art, used only inside the grown brush mask, background white made transparent. Forms without one,
or whose picture does not align, keep the inpainted patch.
"""
import json
import sys
from pathlib import Path
import cv2
import numpy as np
from PIL import Image

from cosmetics import DRAW, ROOT, luminance

ANCHORS = ROOT / "app/src/main/assets/mascot/anchors.json"
MIN_CC = 0.9  # ECC correlation below this means the AI picture was redrawn, not just edited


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


def aligned(base, grown, path):
    """The AI picture resized to the base and warped onto it (ECC, affine), or None if it won't fit."""
    h, w = grown.shape
    ai = cv2.resize(np.asarray(Image.open(path).convert("RGB")), (w, h), interpolation=cv2.INTER_AREA)
    # Compare against the base on white, as it was exported for the model.
    on_white = base[..., :3] * base[..., 3:] + (1 - base[..., 3:])
    ref = cv2.cvtColor((on_white * 255 + .5).astype(np.uint8), cv2.COLOR_RGB2GRAY).astype(np.float32)
    mov = cv2.cvtColor(ai, cv2.COLOR_RGB2GRAY).astype(np.float32)
    # Hands near the brush were redrawn open, so keep well clear of it.
    keep = (cv2.dilate(grown, np.ones((61, 61), np.uint8)) == 0).astype(np.uint8)
    warp = np.eye(2, 3, dtype=np.float32)
    crit = (cv2.TERM_CRITERIA_EPS | cv2.TERM_CRITERIA_COUNT, 200, 1e-6)
    try:
        for scale in (0.25, 0.5, 1.0):  # coarse to fine; the shift doubles with each level
            warp[:, 2] *= 1 if scale == 0.25 else 2
            size = (round(w * scale), round(h * scale))
            small = [cv2.resize(i, size, interpolation=cv2.INTER_AREA) for i in (ref, mov)]
            m = cv2.resize(keep, size, interpolation=cv2.INTER_NEAREST)
            cc, warp = cv2.findTransformECC(small[0], small[1], warp, cv2.MOTION_AFFINE, crit, m, 5)
    except cv2.error:
        return None, 0.0
    out = cv2.warpAffine(ai, warp, (w, h), flags=cv2.INTER_CUBIC | cv2.WARP_INVERSE_MAP,
                         borderMode=cv2.BORDER_CONSTANT, borderValue=(255, 255, 255))
    return out.astype(np.float32) / 255, float(cc)


def background(ai, base, grown):
    """Inside the grown brush mask: the model's white backdrop, i.e. near-white pixels reached
    from the base art's own background without leaving the mask. Staying inside the mask keeps
    the flood out of the white body, which only touches it across the outline the model drew."""
    rgb8 = (ai * 255 + .5).astype(np.uint8)
    white = (rgb8.min(2) >= 243) & (rgb8.max(2) - rgb8.min(2) <= 10)
    outside = (base[..., 3] < 0.05) & (grown == 0)
    region = (outside | (white & (grown > 0))).astype(np.uint8)
    _, labels = cv2.connectedComponents(region, connectivity=4)
    seeds = np.unique(labels[outside])
    bg = np.isin(labels, seeds[seeds > 0]) & (grown > 0)
    # Drop the faint strokes the model left where the brush stuck out: anything opaque but thinner
    # than a few pixels (the body's outline survives, it is attached to the body).
    solid = np.where(grown > 0, ~bg, base[..., 3] > 0.5).astype(np.uint8)
    solid = cv2.morphologyEx(solid, cv2.MORPH_OPEN, cv2.getStructuringElement(cv2.MORPH_ELLIPSE, (7, 7)))
    bg = ((solid == 0) & (grown > 0)).astype(np.float32)
    return cv2.GaussianBlur(bg, (3, 3), 0)


def patch(base, mask, name, ai_path=None):
    """Brush painted out of its bounding box: inpainted (RGB and alpha separately), or taken
    from the aligned AI picture inside the grown brush mask."""
    grown = cv2.dilate((mask > 0.05).astype(np.uint8), np.ones((7, 7), np.uint8))
    ys, xs = np.nonzero(grown)
    x0, y0, x1, y1 = xs.min(), ys.min(), xs.max() + 1, ys.max() + 1
    ai, cc = aligned(base, grown, ai_path) if ai_path else (None, 0.0)
    if ai is not None and cc >= MIN_CC:
        # 0 on the grown mask's rim, 1 three pixels in (the brush itself), so the edge is feathered.
        feather = np.clip(cv2.distanceTransform(grown, cv2.DIST_L2, 5) / 3, 0, 1)[..., None]
        ai_rgba = np.dstack([ai, 1 - background(ai, base, grown)])
        out = base * (1 - feather) + ai_rgba * feather
        out = (out * 255 + .5).astype(np.uint8)[y0:y1, x0:x1]
        print(f"{name}: from the AI picture (cc {cc:.3f})")
    else:
        if ai_path:
            print(f"{name}: AI picture does not align (cc {cc:.3f}), inpainting instead")
        rgb8 = (base[..., :3] * 255 + .5).astype(np.uint8)
        a8 = (base[..., 3] * 255 + .5).astype(np.uint8)
        rgb = cv2.inpaint(rgb8, grown, 9, cv2.INPAINT_TELEA)
        alpha = cv2.inpaint(a8, grown, 9, cv2.INPAINT_TELEA)
        out = np.dstack([rgb, alpha])[y0:y1, x0:x1]
    Image.fromarray(out, "RGBA").save(DRAW / f"{name}.webp", "WEBP", quality=92, method=6)
    h, w = mask.shape
    return [round(x0 / w, 4), round(y0 / h, 4), round(x1 / w, 4), round(y1 / h, 4)]


def main():
    ai_dir = Path(sys.argv[sys.argv.index("--ai") + 1]).expanduser() if "--ai" in sys.argv else None
    anchors = json.loads(ANCHORS.read_text())
    for key, form in anchors["forms"].items():
        brush = form.get("brush")
        if not brush:
            continue
        base = rgba(form["drawable"])
        mask = rgba(brush["mask"])[..., 3]
        data = axis(base, mask)
        data["patch"] = f"nobrush_{key}"
        ai = ai_dir / f"nobrush_{key}.png" if ai_dir else None
        data["patch_bbox"] = patch(base, mask, data["patch"], ai if ai and ai.exists() else None)
        form["brush_sprite"] = data
        print(key, data)
    ANCHORS.write_text(json.dumps(anchors, indent=1, ensure_ascii=False) + "\n")


if __name__ == "__main__":
    main()
