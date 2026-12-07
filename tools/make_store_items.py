#!/usr/bin/env python3
"""Store card icons item_<id>.webp (256 px). Run after make_icons.py.

Reused as-is (Shop.webp): fx_iskrice=ic_sparkles, fx_ledeni_prah=ic_ice_crystals,
belt_broncani=ic_hex_bronze, belt_srebrni=ic_hex_silver, crown_cvijece=ic_sakura,
crown_klasicna=ic_crown. Others are recoloured / composited from existing art; capes and
brushes are tinted with cosmetics.tint() — the same function the app uses on the mascot.
Rarity: epic gets a white glint, legendary a warm glow plus glints.
"""
import sys
from pathlib import Path
import cv2
import numpy as np
from PIL import Image
sys.path.insert(0, str(Path(__file__).parent))
from cosmetics import tint, colour_for, hex2f, luminance, _star, _gradient
from make_icons import square, DRAW

S = 1024


def C(h):
    """cv2-friendly RGBA float colour."""
    return tuple(float(v) for v in hex2f(h)) + (1.0,)

RARITY = {
    "fx_iskrice": "common", "fx_ledeni_prah": "rare", "fx_vatreni_prsten": "epic", "fx_rainbow_aura": "legendary",
    "belt_broncani": "common", "belt_srebrni": "rare", "belt_zlatni": "epic", "belt_dijamantni": "legendary",
    "crown_cvijece": "common", "crown_klasicna": "rare", "crown_ledena": "epic", "crown_dijamantna": "legendary",
    "cape_plavi": "common", "cape_zeleni": "common", "cape_zvjezdani": "rare", "cape_vatreni": "epic",
    "cape_galakticki": "legendary",
    "cape_gusarski": "rare", "cape_dino": "rare", "cape_nindza": "rare", "cape_kockasti": "rare",
    "brush_elektricna": "common", "brush_ledena": "rare", "brush_vatrena": "epic", "brush_rainbow": "legendary",
}


def star_rgba(lay):
    """Stars drawn with _star onto black: coverage = max channel (star colours have a channel at
    1.0), colour = lay / coverage. Avoids the dark fringe of a binary alpha."""
    cov = lay.max(2)
    return np.dstack([lay / np.maximum(cov, 1e-6)[..., None], cov])


def ic(key, size=S):
    return np.asarray(Image.open(DRAW / f"ic_{key}.webp").convert("RGBA").resize((size, size), Image.LANCZOS),
                      np.float32) / 255


def ramp(rgba, stops):
    """Replace colour by a gradient indexed by luminance (keeps the shading of metal art)."""
    L = luminance(rgba[..., :3])
    lo, hi = np.percentile(L[rgba[..., 3] > 0.5], [2, 98])
    t = np.clip((L - lo) / max(hi - lo, 1e-3), 0, 1)
    g = _gradient(stops, 256)
    out = rgba.copy()
    out[..., :3] = g[(t * 255).astype(int)]
    return out


def over(dst, src, x=0, y=0):
    """src-over of float RGBA src at (x, y) onto dst (in place)."""
    h, w = src.shape[:2]
    d = dst[y:y + h, x:x + w]
    a = src[..., 3:]
    oa = a + d[..., 3:] * (1 - a)
    d[..., :3] = np.where(oa > 1e-6, (src[..., :3] * a + d[..., :3] * d[..., 3:] * (1 - a)) / np.maximum(oa, 1e-6), 0)
    d[..., 3:] = oa


def scaled(rgba, f):
    n = int(rgba.shape[0] * f)
    return np.asarray(Image.fromarray((rgba * 255).astype(np.uint8), "RGBA").resize((n, n), Image.LANCZOS),
                      np.float32) / 255


def glints(img, n, rng, col=None):
    col = hex2f("#FFC800") if col is None else col
    for _ in range(n):
        x, y = rng.uniform(0.12, 0.88) * S, rng.uniform(0.1, 0.4) * S
        layer = np.zeros((S, S, 3), np.float32)
        _star(layer, x, y, rng.uniform(40, 70), col)
        m = (layer.max(2) > 0).astype(np.float32)
        over(img, np.dstack([layer, m * 0.95]))


def rarity_fx(img, rarity, seed=1):
    rng = np.random.default_rng(seed)
    if rarity == "legendary":
        a = cv2.GaussianBlur(img[..., 3], (0, 0), 40)
        halo = np.dstack([np.broadcast_to(hex2f("#FFD84A"), (S, S, 3)), np.clip(a * 0.9, 0, 0.75)])
        base = halo.copy()
        over(base, img)
        img[:] = base
        glints(img, 3, rng)
    elif rarity == "epic":
        glints(img, 1, rng)
    return img


def draw_cape():
    """Flat red cape (front view, gold collar and trim). Returns (rgba, fabric mask)."""
    m = np.zeros((S, S), np.uint8)
    hem = [(int(150 + 724 * t), int(860 + 40 * np.sin(t * np.pi * 4))) for t in np.linspace(0, 1, 40)]
    pts = np.array([(380, 200), (644, 200)] + hem[::-1], np.int32)
    pts = np.array([(380, 200), (644, 200)] + [(874, 860)] + hem[::-1][1:-1] + [(150, 860)], np.int32)
    cv2.fillPoly(m, [pts], 255, cv2.LINE_AA)
    fabric = m.astype(np.float32) / 255
    yy, xx = np.mgrid[0:S, 0:S].astype(np.float32) / S
    shade = 0.92 + 0.12 * (0.5 - xx) - 0.08 * yy
    for fx in (0.32, 0.5, 0.68):  # soft folds
        shade -= 0.16 * np.exp(-((xx - fx - (yy - 0.2) * (fx - 0.5) * 1.2) ** 2) / 0.0012) * (yy > 0.25)
    rgba = np.zeros((S, S, 4), np.float32)
    rgba[..., :3] = hex2f("#D7302B") * shade[..., None]
    rgba[..., 3] = fabric
    # gold trim along the edges and hem
    edge = cv2.morphologyEx(m, cv2.MORPH_GRADIENT, np.ones((19, 19), np.uint8)).astype(np.float32) / 255 * fabric
    gold = np.dstack([np.broadcast_to(hex2f("#F2B53A"), (S, S, 3)), edge])
    over(rgba, gold)
    # collar bar with clasps
    col = np.zeros((S, S, 4), np.float32)
    cv2.rectangle(col, (350, 170), (674, 240), C("#F2B53A"), -1, cv2.LINE_AA)
    cv2.rectangle(col, (350, 215), (674, 240), C("#D9952A"), -1, cv2.LINE_AA)
    for x in (360, 664):
        cv2.circle(col, (x, 205), 52, C("#F2B53A"), -1, cv2.LINE_AA)
        cv2.circle(col, (x, 205), 30, C("#C8392F"), -1, cv2.LINE_AA)
    over(rgba, col)
    fabric_only = fabric * (1 - np.clip(edge * 1.5, 0, 1))
    fabric_only[:250] = 0
    return rgba, fabric_only


def flame(mask, cx, cy, ang, length, width):
    """Teardrop flame from (cx, cy) pointing at angle ang."""
    d = np.array([np.cos(ang), np.sin(ang)])
    n = np.array([-d[1], d[0]])
    pts = []
    for t in np.linspace(0, 1, 24):
        w = width * np.sin(np.pi * (t * 0.85 + 0.15)) * (1 - t) ** 0.6
        pts.append((cx + d[0] * length * t + n[0] * w, cy + d[1] * length * t + n[1] * w))
    for t in np.linspace(1, 0, 24):
        w = width * np.sin(np.pi * (t * 0.85 + 0.15)) * (1 - t) ** 0.6
        pts.append((cx + d[0] * length * t - n[0] * w, cy + d[1] * length * t - n[1] * w))
    cv2.fillPoly(mask, [np.array(pts, np.int32)], 1.0, cv2.LINE_AA)


def big_flame(n):
    """Single three-tone flame pointing up, n×n."""
    img = np.zeros((n, n, 4), np.float32)
    for col, f in (("#E8361C", 1.0), ("#FF8A1F", 0.7), ("#FFD23F", 0.42)):
        m = np.zeros((n, n), np.float32)
        flame(m, n / 2, n * (0.55 + 0.4 * f), -np.pi / 2, n * 0.9 * f, n * 0.3 * f)
        over(img, np.dstack([np.broadcast_to(hex2f(col), (n, n, 3)), m]))
    return img


def fire_ring():
    img = np.zeros((S, S, 4), np.float32)
    c, R = S / 2, S * 0.3
    rng = np.random.default_rng(5)
    for col, lf, wf in (("#E8361C", 1.0, 1.0), ("#FF8A1F", 0.72, 0.72), ("#FFD23F", 0.45, 0.45)):
        m = np.zeros((S, S), np.float32)
        for k in range(18):
            a = k / 18 * 2 * np.pi + rng.uniform(-0.05, 0.05)
            L = S * 0.17 * lf * rng.uniform(0.8, 1.15)
            flame(m, c + R * np.cos(a), c + R * np.sin(a), a, L, S * 0.055 * wf)
        cv2.circle(m, (int(c), int(c)), int(R + S * 0.03 * lf), 1.0, int(S * 0.07 * lf), cv2.LINE_AA)
        over(img, np.dstack([np.broadcast_to(hex2f(col), (S, S, 3)), m]))
    return img


def rainbow_aura():
    img = np.zeros((S, S, 4), np.float32)
    cols = ["#FF4D4D", "#FF9F1C", "#FFE14D", "#4CD964", "#2FA8FF", "#8E5CFF"]
    for i, col in enumerate(cols):
        m = np.zeros((S, S), np.float32)
        r = int(S * 0.44 - i * S * 0.05)
        cv2.ellipse(m, (S // 2, int(S * 0.72)), (r, r), 0, 180, 360, 1.0, int(S * 0.05) + 2, cv2.LINE_AA)
        over(img, np.dstack([np.broadcast_to(hex2f(col), (S, S, 3)), m]))
    # little clouds at the ends
    for x in (S * 0.12, S * 0.88):
        m = np.zeros((S, S), np.float32)
        for dx, dy, r in ((-60, 0, 70), (20, -30, 85), (90, 10, 65), (0, 30, 75)):
            cv2.circle(m, (int(x + dx), int(S * 0.76 + dy)), r, 1.0, -1, cv2.LINE_AA)
        over(img, np.dstack([np.ones((S, S, 3), np.float32), m]))
        cv2.ellipse(img, (int(x + 10), int(S * 0.82)), (130, 18), 0, 0, 180, C("#D8E6F0"), -1, cv2.LINE_AA)
    lay = np.zeros((S, S, 3), np.float32)
    for x, y, r in ((S * 0.5, S * 0.3, 70), (S * 0.27, S * 0.42, 45), (S * 0.73, S * 0.4, 50)):
        _star(lay, x, y, r, hex2f("#FFC800"))
    over(img, star_rgba(lay))
    return img


def brush(item):
    b = ic("toothbrush")
    rgb = b[..., :3]
    hsv = cv2.cvtColor((rgb * 255).astype(np.uint8), cv2.COLOR_RGB2HSV).astype(np.float32)
    handle = ((hsv[..., 1] > 70) & (hsv[..., 0] > 80) & (hsv[..., 0] < 130)).astype(np.float32) * b[..., 3]
    handle = cv2.GaussianBlur(handle, (0, 0), 1.0)
    fill = handle > 0.5
    ref = float(luminance(rgb)[fill & (hsv[..., 2] > 180)].mean())
    out = b.copy()
    out[..., :3] = tint(rgb, handle, colour_for(item, handle), ref)
    deco = {"brush_elektricna": ("lightning", 0.42), "brush_ledena": ("ice_crystals", 0.4),
            "brush_vatrena": (None, 0), "brush_rainbow": ("sparkles", 0.42)}[item]
    if deco[0]:
        over(out, scaled(ic(deco[0]), deco[1]), int(S * 0.02), int(S * 0.02))
    else:
        over(out, big_flame(int(S * 0.4)), int(S * 0.02), int(S * 0.0))
    return out


def cape(item):
    rgba, fabric = draw_cape()
    ref = float(luminance(rgba[..., :3])[fabric > 0.9].mean())
    out = rgba.copy()
    out[..., :3] = tint(rgba[..., :3], fabric, colour_for(item, fabric), ref)
    return out


def belt_badge(item):
    if item == "belt_broncani":
        return ic("hex_bronze")
    if item == "belt_srebrni":
        return ic("hex_silver")
    if item == "belt_zlatni":
        return ramp(ic("hex_silver"), [(0, "#8A5A00"), (0.45, "#E0A100"), (0.8, "#FFD84A"), (1, "#FFF6C8")])
    if item == "belt_dijamantni":
        return ramp(ic("hex_silver"), [(0, "#3A6FB0"), (0.4, "#7FD3F5"), (0.75, "#D8F6FF"), (1, "#FFFFFF")])
    raise ValueError(item)


BELT_COLS = {
    "belt_broncani": ("#7A3B17", "#B5652F", "#E39A63"),
    "belt_srebrni": ("#6F7C8A", "#BCC6D0", "#F2F5F8"),
    "belt_zlatni": ("#9A6400", "#E9A915", "#FFE38A"),
    "belt_dijamantni": ("#3F78B8", "#9FDDF7", "#FFFFFF"),
}


BELT_SPAN = 1.8  # Wearable strap span relative to the original waist scale.


def belt_sprite(item, span=1.0):
    unit = 1024 / span
    W = 1024
    H = int(unit * (0.72 if span > 1 else 0.48))
    dark, mid, light = (hex2f(c) for c in BELT_COLS[item])
    img = np.zeros((H, W, 4), np.float32)
    band_h = unit * (0.29 if span > 1 else 0.21)
    sag = unit * (0.055 if span > 1 else 0.04)
    xs = np.linspace(0, W, 200)
    along = np.clip((xs - W / 2) / (unit / 2), -1.5, 1.5)
    ycen = H * 0.5 + sag * (0.5 - along ** 2)
    yy, xx = np.mgrid[0:H, 0:W].astype(np.float32)
    yc = np.interp(xx, xs, ycen)
    t = (yy - (yc - band_h / 2)) / band_h       # 0 top → 1 bottom of the band
    inside = (t >= 0) & (t <= 1)
    highlight = np.clip((0.18 - t) * band_h + 0.5, 0, 1)[..., None]
    shadow = np.clip((t - 0.78) * band_h + 0.5, 0, 1)[..., None]
    col = mid + highlight * (light - mid) + shadow * (dark - mid)
    if span == 1:
        col = np.where((t < 0.18)[..., None], light, np.where((t > 0.78)[..., None], dark, mid))
    col = col * (1 - 0.12 * np.abs(xx - W / 2)[..., None] / (W / 2))   # darker towards the sides
    a = inside.astype(np.float32)
    a = cv2.GaussianBlur(a, (0, 0), 1.0)
    end = np.clip(np.minimum(xx, W - xx) / (W * 0.018), 0, 1)
    a *= end * end * (3 - 2 * end)  # Fade the ends as the belt wraps around the body.
    edge = cv2.morphologyEx((a > 0.5).astype(np.uint8), cv2.MORPH_GRADIENT, np.ones((5, 5), np.uint8))
    img[..., :3] = col
    img[edge > 0, :3] = dark * 0.8
    img[..., 3] = a
    # stitches
    for x in np.arange(W * 0.05, W * 0.95, unit * 0.035):
        y = float(np.interp(x, xs, ycen))
        if abs(x - W / 2) < unit * 0.15:
            continue
        cv2.line(img, (int(x), int(y - band_h * 0.28)), (int(x + unit * 0.012), int(y - band_h * 0.28)),
                 tuple(float(v) for v in dark) + (1.0,), 3, cv2.LINE_AA)
        cv2.line(img, (int(x), int(y + band_h * 0.28)), (int(x + unit * 0.012), int(y + band_h * 0.28)),
                 tuple(float(v) for v in dark) + (1.0,), 3, cv2.LINE_AA)
    # buckle: the matching store badge
    badge = Image.fromarray((belt_badge(item) * 255).astype(np.uint8), "RGBA")
    bs = int(unit * (0.46 if span > 1 else 0.39))
    badge = np.asarray(badge.resize((bs, bs), Image.LANCZOS)).astype(np.float32) / 255
    over(img, badge, int(W / 2 - bs / 2), int(H / 2 + sag * 0.5 - bs / 2))
    if item == "belt_dijamantni":
        lay = np.zeros((H, W, 3), np.float32)
        for offset in (-0.35, -0.2, 0.2, 0.35):
            x = W / 2 + offset * unit
            _star(lay, x, float(np.interp(x, xs, ycen)) - band_h * 0.1, unit * 0.02, (1, 1, 1))
        over(img, star_rgba(lay))
    ys = np.where(np.any(img[..., 3] > 0.01, axis=1))[0]
    pivot = int(H / 2 + sag / 2)
    radius = max(pivot - ys[0], ys[-1] + 1 - pivot)
    return img[pivot - radius:pivot + radius]


def build(item):
    if item == "fx_iskrice":
        return ic("sparkles")
    if item == "fx_ledeni_prah":
        return ic("ice_crystals")
    if item == "fx_vatreni_prsten":
        return fire_ring()
    if item == "fx_rainbow_aura":
        return rainbow_aura()
    if item == "crown_cvijece":
        return ic("sakura")
    if item == "crown_klasicna":
        return ic("crown")
    if item == "crown_ledena":
        c = ramp(ic("crown"), [(0, "#2C7DBF"), (0.5, "#7FD3F5"), (1, "#E8FAFF")])
        over(c, scaled(ic("ice_crystals"), 0.34), int(S * 0.62), int(S * 0.55))
        return c
    if item == "crown_dijamantna":
        c = ramp(ic("crown"), [(0, "#5A7FD6"), (0.45, "#A8E6FA"), (0.8, "#E8FAFF"), (1, "#FFFFFF")])
        for x, col in ((0.5, "#FF5CA8"), (0.3, "#4FC3F7"), (0.7, "#4FC3F7")):
            cv2.circle(c, (int(S * x), int(S * 0.55)), int(S * 0.045), C(col), -1, cv2.LINE_AA)
            cv2.circle(c, (int(S * x - 12), int(S * 0.55 - 12)), int(S * 0.014), (1, 1, 1, 1), -1, cv2.LINE_AA)
        return c
    if item.startswith("cape_"):
        return cape(item)
    if item.startswith("brush_"):
        return brush(item)
    raise ValueError(item)


def main():
    for item, rarity in RARITY.items():
        if item.startswith("belt_"):
            sprite = Image.fromarray((belt_sprite(item) * 255 + 0.5).astype(np.uint8), "RGBA")
            sprite.thumbnail((236, 236), Image.LANCZOS)
            tile = Image.new("RGBA", (256, 256))
            tile.paste(sprite, ((256 - sprite.width) // 2, (256 - sprite.height) // 2))
            tile.save(DRAW / f"item_{item}.webp", "WEBP", lossless=True, method=6)
            continue
        img = rarity_fx(build(item).copy(), rarity)
        pil = Image.fromarray((np.clip(img, 0, 1) * 255 + 0.5).astype(np.uint8), "RGBA")
        square(pil).save(DRAW / f"item_{item}.webp", "WEBP", lossless=True, method=6, exact=False)
        print(f"item_{item}")


if __name__ == "__main__":
    main()
