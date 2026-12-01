#!/usr/bin/env python3
"""Icons with no source art, drawn in the flat FlatIcon colour style (flat fills, one darker
shade side, white highlight, no outline): ic_toothpaste, ic_dried_fruit, ic_tooth_illustrated.
Run after make_icons.py (uses its square()/save())."""
import sys
from pathlib import Path
import cv2
import numpy as np
from PIL import Image
sys.path.insert(0, str(Path(__file__).parent))
from make_icons import square, save

N = 2048


def hexc(h):
    h = h.lstrip("#")
    return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (255,)


def poly(img, pts, col):
    cv2.fillPoly(img, [np.array(pts, np.int32)], hexc(col), cv2.LINE_AA)


def ell(img, c, ax, ang, col):
    cv2.ellipse(img, (int(c[0]), int(c[1])), (int(ax[0]), int(ax[1])), ang, 0, 360, hexc(col), -1, cv2.LINE_AA)


def rrect(img, x0, y0, x1, y1, r, col):
    m = np.zeros(img.shape[:2], np.uint8)
    cv2.rectangle(m, (int(x0 + r), int(y0)), (int(x1 - r), int(y1)), 255, -1)
    cv2.rectangle(m, (int(x0), int(y0 + r)), (int(x1), int(y1 - r)), 255, -1)
    for cx, cy in ((x0 + r, y0 + r), (x1 - r, y0 + r), (x0 + r, y1 - r), (x1 - r, y1 - r)):
        cv2.circle(m, (int(cx), int(cy)), int(r), 255, -1, cv2.LINE_AA)
    img[m > 0] = hexc(col)
    return m


def toothpaste():
    img = np.zeros((N, N, 4), np.uint8)
    # tube lying diagonally: draw upright on a layer then rotate
    L = np.zeros((N, N, 4), np.uint8)
    cx = N // 2
    # crimped end
    rrect(L, cx - 330, 260, cx + 330, 400, 40, "#C9D3DE")
    for i in range(7):
        x = cx - 290 + i * 97
        cv2.line(L, (x, 280), (x, 380), hexc("#AEB9C6"), 22, cv2.LINE_AA)
    # body: trapezoid narrowing towards the cap
    poly(L, [(cx - 300, 390), (cx + 300, 390), (cx + 190, 1380), (cx - 190, 1380)], "#F4F7FB")
    poly(L, [(cx + 90, 390), (cx + 300, 390), (cx + 190, 1380), (cx + 60, 1380)], "#DCE4EE")
    # brand band
    poly(L, [(cx - 262, 720), (cx + 262, 720), (cx + 232, 1000), (cx - 232, 1000)], "#13B5E8")
    poly(L, [(cx + 80, 720), (cx + 262, 720), (cx + 232, 1000), (cx + 60, 1000)], "#0E97C6")
    # little white tooth on the band
    ell(L, (cx - 40, 830), (70, 55), 0, "#FFFFFF")
    ell(L, (cx + 40, 830), (70, 55), 0, "#FFFFFF")
    poly(L, [(cx - 105, 840), (cx + 105, 840), (cx + 70, 960), (cx + 20, 960), (cx, 900), (cx - 20, 960), (cx - 70, 960)], "#FFFFFF")
    # shoulder + cap
    poly(L, [(cx - 190, 1370), (cx + 190, 1370), (cx + 110, 1480), (cx - 110, 1480)], "#DCE4EE")
    rrect(L, cx - 150, 1470, cx + 150, 1760, 50, "#2B72C9")
    rrect(L, cx + 40, 1470, cx + 150, 1760, 50, "#1F5DA8")
    for y in range(1520, 1740, 55):
        cv2.line(L, (cx - 120, y), (cx + 120, y), hexc("#1F5DA8"), 14, cv2.LINE_AA)
    # highlight stripe on the body
    poly(L, [(cx - 250, 430), (cx - 200, 430), (cx - 150, 690), (cx - 205, 690)], "#FFFFFF")
    M = cv2.getRotationMatrix2D((N / 2, N / 2), -38, 0.82)
    L = cv2.warpAffine(L, M, (N, N), flags=cv2.INTER_LINEAR)
    img = L
    # paste ribbon squeezed out of the cap tip: white with a cyan stripe, rounded ends
    tip = M @ np.array([cx, 1790, 1.0])
    t = np.linspace(0, 1, 60)
    path = np.stack([tip[0] - 60 - 420 * t + 120 * np.sin(t * 3.2),
                     tip[1] + 60 + 260 * t - 90 * np.sin(t * 2.4) * t], 1).astype(np.int32)
    paste = np.zeros((N, N, 4), np.uint8)
    cv2.polylines(paste, [path], False, hexc("#9ED8EE"), 260, cv2.LINE_AA)
    cv2.circle(paste, tuple(path[-1]), 130, hexc("#9ED8EE"), -1, cv2.LINE_AA)
    cv2.polylines(paste, [path], False, hexc("#FFFFFF"), 210, cv2.LINE_AA)
    cv2.circle(paste, tuple(path[-1]), 105, hexc("#FFFFFF"), -1, cv2.LINE_AA)
    cv2.polylines(paste, [path[3:-4]], False, hexc("#2FB8EA"), 70, cv2.LINE_AA)
    cv2.polylines(paste, [path[2:-2] + np.array([0, 75])], False, hexc("#E3EEF6"), 36, cv2.LINE_AA)
    sa = paste[..., 3:] / 255.0
    out = (paste * sa + img * (1 - sa)).astype(np.uint8)
    out[..., 3] = np.maximum(img[..., 3], paste[..., 3])
    img = out
    return Image.fromarray(img, "RGBA")


def dried_fruit():
    img = np.zeros((N, N, 4), np.uint8)
    # two dried apricots (back), a prune, raisins (front)
    for (c, ax, ang) in [((760, 820), (440, 370), -15), ((1320, 760), (420, 360), 20)]:
        ell(img, c, ax, ang, "#F08A24")
        ell(img, (c[0] + 60, c[1] + 50), (ax[0] * 0.86, ax[1] * 0.8), ang, "#F6A13A")
        ell(img, (c[0] - ax[0] * 0.35, c[1] - ax[1] * 0.35), (ax[0] * 0.22, ax[1] * 0.12), ang - 30, "#FFC777")
        # wrinkles
        for k in range(3):
            off = (k - 1) * 110
            cv2.ellipse(img, (c[0] + off, c[1] + 60), (int(ax[0] * 0.5), int(ax[1] * 0.35)), ang, 200, 320,
                        hexc("#D8701A"), 26, cv2.LINE_AA)
    # prune
    ell(img, (1100, 1250), (380, 330), 10, "#5B2A4A")
    ell(img, (1140, 1290), (320, 270), 10, "#6E3459")
    ell(img, (980, 1130), (110, 50), -25, "#8A4F78")
    for k in range(2):
        cv2.ellipse(img, (1110 + k * 120, 1320), (180, 140), 10, 200, 330, hexc("#4A2140"), 24, cv2.LINE_AA)
    # raisins
    for (x, y, r) in [(560, 1330, 190), (760, 1500, 180), (470, 1590, 170), (1450, 1480, 175), (1600, 1300, 160)]:
        ell(img, (x, y), (r, r * 0.85), 30, "#7A3E2A")
        ell(img, (x + 25, y + 25), (r * 0.78, r * 0.62), 30, "#8E4C34")
        ell(img, (x - r * 0.35, y - r * 0.35), (r * 0.25, r * 0.12), -20, "#B8715A")
        cv2.ellipse(img, (x, y + 20), (int(r * 0.55), int(r * 0.35)), 30, 190, 330, hexc("#5E2C1D"), 18, cv2.LINE_AA)
    return Image.fromarray(img, "RGBA")


def illustrated_tooth():
    """White enamel with blue-grey side shading and a broad gloss highlight."""
    def shape(layer, start, segments, color):
        points = [start]
        t = np.linspace(0, 1, 50, dtype=np.float32)[:, None]
        for c1, c2, end in segments:
            a = np.asarray(points[-1])
            b, c, d = np.asarray([c1, c2, end])
            points.extend((1 - t)**3 * a + 3 * (1 - t)**2 * t * b
                          + 3 * (1 - t) * t**2 * c + t**3 * d)
        poly(layer, np.asarray(points) * (N / 256), color)

    img = np.zeros((N, N, 4), np.uint8)
    shape(img, (42, 43), [
        ((75, 12), (102, 39), (129, 40)),
        ((158, 41), (180, 13), (214, 39)),
        ((254, 71), (226, 130), (213, 160)),
        ((197, 194), (195, 234), (173, 235)),
        ((151, 235), (151, 168), (128, 164)),
        ((103, 161), (106, 235), (83, 235)),
        ((60, 235), (56, 187), (43, 159)),
        ((23, 117), (12, 72), (42, 43)),
    ], "#B6D7EF")
    shape(img, (45, 43), [
        ((76, 17), (102, 42), (127, 43)),
        ((157, 43), (175, 20), (202, 34)),
        ((232, 56), (215, 120), (200, 150)),
        ((185, 184), (184, 218), (174, 221)),
        ((163, 220), (158, 159), (132, 152)),
        ((99, 145), (95, 220), (83, 221)),
        ((70, 220), (68, 182), (53, 146)),
        ((35, 106), (21, 67), (45, 43)),
    ], "#F5FAFF")
    shape(img, (48, 65), [
        ((59, 39), (90, 43), (106, 52)),
        ((112, 57), (109, 66), (99, 65)),
        ((83, 61), (65, 68), (57, 82)),
        ((50, 93), (41, 79), (48, 65)),
    ], "#FFFFFF")
    return Image.fromarray(img)


if __name__ == "__main__":
    save(square(toothpaste()), "toothpaste")
    save(square(dried_fruit()), "dried_fruit")
    save(square(illustrated_tooth()), "tooth_illustrated")
