#!/usr/bin/env python3
"""UI icons → res/drawable-nodpi/ic_<key>.webp (≤256 px, transparent, trimmed, square).

Sources: assets-source/icons/FlatIcon (licensed, see docs/ATTRIBUTIONS.md) and the AI-generated
set. ic_nav_shop and ic_play have no source and are drawn here in the matching style.
"""
from pathlib import Path
import cv2
import numpy as np
from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
FI = ROOT / "assets-source/icons/FlatIcon"
AI = ROOT / "assets-source/icons/AI generated"
DRAW = ROOT / "app/src/main/res/drawable-nodpi"
SIZE = 256
MARGIN = 0.04

# key → source file. File names are misleading; mapping checked visually.
FLATICON = {
    "apple": "apple - Freepik.png",
    "calendar": "calendar - Freepik.png",
    "candy_cane": "candy-cane - Freepik.png",
    "check_box": "check-box - juicy_fish.png",
    "check": "check - Pixel perfect.png",
    "chocolate": "chocolate-bar - iconixar.png",
    "tooth_sparkle": "clean - Freepik.png",          # Zubići currency
    "close": "close - ariefstudio.png",
    "hex_bronze": "coin - Nsit.png",                 # bronze hexagon with star
    "confetti": "confetti - Freepik.png",
    "crown": "crown -  Pixel perfect.png",
    "cutlery": "cutlery - edt.im.png",
    "donut_chart": "donut-chart - Freepik.png",
    "ice_crystals": "freeze - max.icons.png",
    "ice_cream": "ice-cream - Freepik.png",
    "back": "left-arrow - Roundicons.png",
    "light_bulb": "light-bulb - Freepik.png",
    "lightning": "lighting - Freepik.png",
    "minus": "minus-sign - Freepik.png",
    "orange_juice": "orange-juice -  Freepik.png",   # glass with orange slice
    "juice_glass": "orange-juice - Ina Mella.png",    # plain glass of juice
    "pause": "pause - inkubators.png",
    "sakura": "sakura - Vitaly Gorbachev.png",
    "shield": "secure - Freepik.png",
    "settings": "settings - Pixel perfect.png",
    "hex_silver": "silver - Nsit.png",               # silver hexagon with star
    "sparkles": "star - Muhammad_Usman.png",
    "tooth": "tooth - Freepik.png",                  # black silhouette, tint in app
    "user": "user - Freepik.png",
}
AIGEN = {
    "nav_lab": "Lab.png",
    "nav_quiz": "Quiz.png",
    "nav_toothbrush": "Toothbrush.png",
    # The toothbrush content key aliases nav_toothbrush in res/values/drawable_aliases.xml.
    "nav_lock": "Parental-Control.png",
    "nav_account": "Account.png",
    "treasure": "Treassure.png",
}


def clean_alpha(img, floor):
    """Drop the faint matte/fringe the AI icons carry around their edges."""
    a = np.asarray(img).copy()
    al = a[..., 3].astype(np.float32)
    al = np.clip((al - floor) / (255 - floor), 0, 1) * 255
    a[..., 3] = al.astype(np.uint8)
    # remove isolated specks (connected components far smaller than the icon)
    n, lab, stats, _ = cv2.connectedComponentsWithStats((a[..., 3] > 0).astype(np.uint8), 8)
    if n > 2:
        big = stats[1:, cv2.CC_STAT_AREA].max()
        for i in range(1, n):
            if stats[i, cv2.CC_STAT_AREA] < big * 0.002:
                a[lab == i, 3] = 0
    return Image.fromarray(a, "RGBA")


def square(img, size=SIZE, margin=MARGIN):
    bbox = img.getchannel("A").point(lambda v: 255 if v > 8 else 0).getbbox()
    img = img.crop(bbox)
    side = int(max(img.size) * (1 + 2 * margin))
    c = Image.new("RGBA", (side, side), (0, 0, 0, 0))
    c.paste(img, ((side - img.width) // 2, (side - img.height) // 2))
    return c.convert("RGBa").resize((size, size), Image.LANCZOS).convert("RGBA")


def save(img, key):
    img.save(DRAW / f"ic_{key}.webp", "WEBP", lossless=True, method=6, exact=False)
    print(f"ic_{key}")


def _rounded(mask, r):
    k = cv2.getStructuringElement(cv2.MORPH_ELLIPSE, (2 * r + 1, 2 * r + 1))
    return cv2.dilate(cv2.erode(mask, k), k)


def _disk(r):
    return cv2.getStructuringElement(cv2.MORPH_ELLIPSE, (2 * r + 1, 2 * r + 1))


def glossy(body_mask, extra_outline, N):
    """Render a shape in the AI nav-icon style: cyan fill, darker bottom crescent, light top
    rim, thick dark-blue outline. Masks are uint8 0/255 at N×N."""
    CYAN, SHADE, HI = (0x1C, 0xCC, 0xE8), (0x18, 0xA8, 0xC8), (0x7C, 0xE0, 0xF4)
    LINE = (0x24, 0x6C, 0xB4)
    t = int(N * 0.045)
    outline = cv2.dilate(cv2.bitwise_or(body_mask, extra_outline), _disk(t))
    img = np.zeros((N, N, 4), np.uint8)
    img[outline > 0] = (*LINE, 255)
    img[body_mask > 0] = (*CYAN, 255)
    up = np.roll(body_mask, -int(N * 0.07), axis=0)
    img[(body_mask > 0) & (up == 0)] = (*SHADE, 255)
    inner = cv2.erode(body_mask, _disk(int(N * 0.03)))
    down = np.roll(inner, int(N * 0.035), axis=0)
    img[(inner > 0) & (down == 0)] = (*HI, 255)
    return img


def draw_shop_bag():
    N = 2048
    body = np.zeros((N, N), np.uint8)
    top, bot = int(N * 0.36), int(N * 0.90)
    poly = np.array([[N * 0.22, top], [N * 0.78, top], [N * 0.84, bot], [N * 0.16, bot]], np.int32)
    cv2.fillPoly(body, [poly], 255)
    body = _rounded(body, int(N * 0.07))
    handle = np.zeros((N, N), np.uint8)
    cv2.ellipse(handle, (N // 2, top), (int(N * 0.17), int(N * 0.2)), 0, 180, 360, 255,
                int(N * 0.05), cv2.LINE_AA)
    img = glossy(body, handle, N)
    # handle: dark outline already drawn; add cyan core so it reads like the other icons
    core = np.zeros((N, N), np.uint8)
    cv2.ellipse(core, (N // 2, top), (int(N * 0.17), int(N * 0.2)), 0, 180, 360, 255,
                int(N * 0.032), cv2.LINE_AA)
    core[top:] = 0
    img[(core > 0) & (body == 0)] = (0x1C, 0xCC, 0xE8, 255)
    # rim fold line near the top of the bag
    rim = np.zeros((N, N), np.uint8)
    y = top + int(N * 0.12)
    cv2.line(rim, (int(N * 0.25), y), (int(N * 0.75), y), 255, int(N * 0.028), cv2.LINE_AA)
    img[(rim > 0) & (body > 0)] = (0x24, 0x6C, 0xB4, 255)
    # little handle rivets
    for x in (N // 2 - int(N * 0.17), N // 2 + int(N * 0.17)):
        cv2.circle(img, (x, top + int(N * 0.05)), int(N * 0.028), (0x24, 0x6C, 0xB4, 255), -1, cv2.LINE_AA)
    return Image.fromarray(img, "RGBA")


def draw_play():
    """Black rounded play triangle matching the inkubators pause glyph."""
    N = 2048
    m = np.zeros((N, N), np.uint8)
    cv2.fillPoly(m, [np.array([[N * 0.22, N * 0.1], [N * 0.9, N * 0.5], [N * 0.22, N * 0.9]], np.int32)], 255)
    m = _rounded(m, int(N * 0.08))
    img = np.zeros((N, N, 4), np.uint8)
    img[..., 3] = m
    return Image.fromarray(img, "RGBA")


def main():
    DRAW.mkdir(parents=True, exist_ok=True)
    for key, f in FLATICON.items():
        save(square(Image.open(FI / f).convert("RGBA")), key)
    for key, f in AIGEN.items():
        save(square(clean_alpha(Image.open(AI / f).convert("RGBA"), 40)), key)
    save(square(draw_shop_bag()), "nav_shop")
    save(square(draw_play()), "play")


if __name__ == "__main__":
    main()
