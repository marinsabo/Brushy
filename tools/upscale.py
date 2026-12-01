#!/usr/bin/env python3
"""Real-ESRGAN x4 upscaler (CPU, via spandrel).

Usage: upscale.py <model.pth> <in.png> <out.png> [passes]
Weights: https://github.com/xinntao/Real-ESRGAN/releases (RealESRGAN_x4plus_anime_6B.pth, BSD-3).
"""
import sys
import numpy as np
import torch
from PIL import Image
from spandrel import ModelLoader


def upscale(model, im, tile=256):
    """Upscale an RGB PIL image 4x, tiled with overlap to bound memory."""
    x = torch.from_numpy(np.asarray(im.convert("RGB"), np.float32) / 255).permute(2, 0, 1)[None]
    _, _, h, w = x.shape
    out = torch.zeros(1, 3, h * 4, w * 4)
    pad = 16
    with torch.no_grad():
        for y0 in range(0, h, tile):
            for x0 in range(0, w, tile):
                ya, xa = max(0, y0 - pad), max(0, x0 - pad)
                yb, xb = min(h, y0 + tile + pad), min(w, x0 + tile + pad)
                o = model(x[:, :, ya:yb, xa:xb])
                ty, tx = (y0 - ya) * 4, (x0 - xa) * 4
                th, tw = (min(h, y0 + tile) - y0) * 4, (min(w, x0 + tile) - x0) * 4
                out[:, :, y0 * 4:y0 * 4 + th, x0 * 4:x0 * 4 + tw] = o[:, :, ty:ty + th, tx:tx + tw]
    arr = (out[0].permute(1, 2, 0).clamp(0, 1).numpy() * 255 + 0.5).astype(np.uint8)
    return Image.fromarray(arr)


def load(path):
    torch.set_num_threads(16)
    return ModelLoader().load_from_file(path).model.eval()


if __name__ == "__main__":
    m = load(sys.argv[1])
    im = Image.open(sys.argv[2]).convert("RGB")
    for _ in range(int(sys.argv[4]) if len(sys.argv) > 4 else 1):
        im = upscale(m, im)
    im.save(sys.argv[3])
