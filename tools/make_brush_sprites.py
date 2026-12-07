#!/usr/bin/env python3
"""Shop brushes drawn by AI (docs/design/art-prompts/SHOP_ITEMS_PROMPTS.md) → app sprites.

Input: horizontal brush pictures (handle left, bristles up) on a black background with a soft grey-blue glow.
Output, in res/drawable-nodpi:
  layer_<id>.webp  the cut-out brush, horizontal, 1024 px wide (worn: drawn along the form's brush axis)
  item_<id>.webp   256 px card picture, the brush turned 45° like the other brush cards

Usage: make_brush_sprites.py brush_sablja=/path/a.png brush_kost=/path/b.png ...
"""
import sys
import cv2
import numpy as np
from PIL import Image

from cosmetics import DRAW


def cut_out(rgb):
    """Alpha for the object: its fill grown by the outline's width, without the soft glow around it.

    Every fill colour is brighter than V 155; the glow tops out near V 140 next to the outline. The
    dark-blue outline is about 10 px wide at the 1536 px source, so the fill is grown by that much.
    """
    v = cv2.cvtColor(rgb, cv2.COLOR_RGB2HSV)[..., 2]
    fill = (v > 155).astype(np.uint8)
    fill = cv2.morphologyEx(fill, cv2.MORPH_OPEN, np.ones((3, 3), np.uint8))
    n, labels, stats, _ = cv2.connectedComponentsWithStats(fill)
    keep = np.zeros_like(fill)
    big = stats[1:, cv2.CC_STAT_AREA].max()
    for i in range(1, n):
        if stats[i, cv2.CC_STAT_AREA] > big * 0.01:
            keep[labels == i] = 1
    # Close the gaps the outline leaves between parts (ring, stripes), then fill holes (dark details).
    keep = cv2.morphologyEx(keep, cv2.MORPH_CLOSE, cv2.getStructuringElement(cv2.MORPH_ELLIPSE, (25, 25)))
    flood = keep.copy()
    h, w = flood.shape
    cv2.floodFill(flood, np.zeros((h + 2, w + 2), np.uint8), (0, 0), 1)
    keep = keep | (1 - flood)
    keep = cv2.dilate(keep, cv2.getStructuringElement(cv2.MORPH_ELLIPSE, (19, 19)))
    return cv2.GaussianBlur(keep.astype(np.float32), (0, 0), 1.2)


def sprite(path):
    rgb = np.asarray(Image.open(path).convert("RGB"))
    a = cut_out(rgb)
    ys, xs = np.where(a > 0.05)
    x0, x1, y0, y1 = xs.min(), xs.max() + 1, ys.min(), ys.max() + 1
    rgba = np.dstack([rgb[y0:y1, x0:x1], (a[y0:y1, x0:x1] * 255).astype(np.uint8)])
    img = Image.fromarray(rgba, "RGBA")
    return img.resize((1024, round(1024 * img.height / img.width)), Image.LANCZOS)


def card(layer):
    turned = layer.rotate(40, resample=Image.BICUBIC, expand=True)
    turned = turned.crop(turned.getbbox())
    turned.thumbnail((236, 236), Image.LANCZOS)
    tile = Image.new("RGBA", (256, 256))
    tile.paste(turned, ((256 - turned.width) // 2, (256 - turned.height) // 2))
    return tile


def main(args):
    for arg in args:
        item, path = arg.split("=", 1)
        layer = sprite(path)
        layer.save(DRAW / f"layer_{item}.webp", "WEBP", quality=92, method=6)
        card(layer).save(DRAW / f"item_{item}.webp", "WEBP", lossless=True, method=6)
        print(item, layer.size)


if __name__ == "__main__":
    main(sys.argv[1:])
