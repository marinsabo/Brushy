#!/usr/bin/env python3
"""brush-timer-pro: generates every SVG from one set of constants.

Grid: 108-unit adaptive canvas, centre C=(54,54). Unit u = 1.
Shared rules: lip offset LIP (light from the top, extrusion straight down),
gloss offset -GL, gap between separate shapes >= GAP.
"""
import math, re, sys, os

OUT = sys.argv[1] if len(sys.argv) > 1 else "."
V1 = "/home/marin/dev/Personal/Brushy/docs/branding/logo-options/brush-timer/lockup-horizontal.svg"

# ---------------------------------------------------------------- palette
CYAN, CYAN_LIP, CYAN_GLOSS = "#13D5F3", "#0AA8CC", "#8CF0FD"
BLUE, BLUE_TOP, BLUE_DEEP = "#2B72C9", "#3A86DC", "#1D58A3"
WHITE, WHITE_SHADE = "#FFFFFF", "#DCEBFB"
YEL, YEL_LIP, YEL_GLOSS = "#FFC800", "#E0A800", "#FFE88A"

# ---------------------------------------------------------------- grid constants
CX = CY = 54.0
LIP = 2.6          # extrusion depth for every shape
GL = 1.6           # gloss offset toward the light
GAP = 5.0          # minimum clear gap between separate shapes
RING_R = 25.0      # ring centre-line radius
RING_W = 8.0       # ring stroke
SEG_GAP_DEG = None # computed: GAP between round caps

def f(v):
    s = f"{v:.2f}".rstrip("0").rstrip(".")
    return "0" if s in ("-0", "") else s

def pt(p):
    return f"{f(p[0])} {f(p[1])}"

# ---------------------------------------------------------------- transforms
def rot(p, a, o=(0, 0)):
    c, s = math.cos(a), math.sin(a)
    x, y = p[0] - o[0], p[1] - o[1]
    return (o[0] + x * c - y * s, o[1] + x * s + y * c)

class Frame:
    """local -> global: rotate by a around origin, then translate by t."""
    def __init__(self, a=0.0, t=(0, 0), parent=None):
        self.a, self.t, self.parent = a, t, parent
    def __call__(self, p):
        q = rot(p, self.a)
        q = (q[0] + self.t[0], q[1] + self.t[1])
        return self.parent(q) if self.parent else q

IDENT = Frame()

# ---------------------------------------------------------------- primitives (return path d)
def rrect(x, y, w, h, r, F=IDENT, dy=0.0):
    """rounded rect, r = (tl, tr, br, bl) or scalar. dy = global y offset (lip/gloss)."""
    if not isinstance(r, (tuple, list)):
        r = (r, r, r, r)
    tl, tr, br, bl = r
    P = lambda p: (F(p)[0], F(p)[1] + dy)
    d = [f"M{pt(P((x + tl, y)))}", f"L{pt(P((x + w - tr, y)))}"]
    if tr: d.append(f"A{f(tr)} {f(tr)} 0 0 1 {pt(P((x + w, y + tr)))}")
    d.append(f"L{pt(P((x + w, y + h - br)))}")
    if br: d.append(f"A{f(br)} {f(br)} 0 0 1 {pt(P((x + w - br, y + h)))}")
    d.append(f"L{pt(P((x + bl, y + h)))}")
    if bl: d.append(f"A{f(bl)} {f(bl)} 0 0 1 {pt(P((x, y + h - bl)))}")
    d.append(f"L{pt(P((x, y + tl)))}")
    if tl: d.append(f"A{f(tl)} {f(tl)} 0 0 1 {pt(P((x + tl, y)))}")
    return "".join(d) + "Z"

def taper(c0, r0, c1, r1, F=IDENT, dy=0.0):
    """convex hull of two circles on a horizontal local axis (c0 left)."""
    d = c1[0] - c0[0]
    b = math.acos((r0 - r1) / d)
    nu, nl = (math.cos(b), -math.sin(b)), (math.cos(b), math.sin(b))
    P = lambda p: (F(p)[0], F(p)[1] + dy)
    a0 = (c0[0] + r0 * nu[0], c0[1] + r0 * nu[1])
    a1 = (c1[0] + r1 * nu[0], c1[1] + r1 * nu[1])
    b1 = (c1[0] + r1 * nl[0], c1[1] + r1 * nl[1])
    b0 = (c0[0] + r0 * nl[0], c0[1] + r0 * nl[1])
    return (f"M{pt(P(a0))}L{pt(P(a1))}A{f(r1)} {f(r1)} 0 0 1 {pt(P(b1))}"
            f"L{pt(P(b0))}A{f(r0)} {f(r0)} 0 1 1 {pt(P(a0))}Z")

def arc_band(r, w, a0, a1, dy=0.0, cx=CX, cy=CY):
    """filled ring segment with round caps (outline, so it is a fill not a stroke)."""
    ro, ri, rc = r + w / 2, r - w / 2, w / 2
    P = lambda rr, a: (cx + rr * math.cos(a), cy + rr * math.sin(a) + dy)
    large = 1 if (a1 - a0) > math.pi else 0
    return (f"M{pt(P(ro, a0))}A{f(ro)} {f(ro)} 0 {large} 1 {pt(P(ro, a1))}"
            f"A{f(rc)} {f(rc)} 0 0 1 {pt(P(ri, a1))}"
            f"A{f(ri)} {f(ri)} 0 {large} 0 {pt(P(ri, a0))}"
            f"A{f(rc)} {f(rc)} 0 0 1 {pt(P(ro, a0))}Z")

def star(cx, cy, R, dy=0.0, k=0.2):
    """4-point sparkle: one construction for every sparkle. Quadratic flanks, control at k*R."""
    c = k * R
    cy += dy
    T, Rt, B, L = (cx, cy - R), (cx + R, cy), (cx, cy + R), (cx - R, cy)
    return (f"M{pt(T)}Q{pt((cx + c, cy - c))} {pt(Rt)}Q{pt((cx + c, cy + c))} {pt(B)}"
            f"Q{pt((cx - c, cy + c))} {pt(L)}Q{pt((cx - c, cy - c))} {pt(T)}Z")

# ---------------------------------------------------------------- geometry of the mark
# Ring: 4 quadrant zones centred on the diagonals; the top-right zone is the one the brush finishes.
seg_half_gap = (GAP + RING_W) / 2 / RING_R  # angular half-gap between round caps
ZONES = [48, 138, 228]                       # done zones (deg, y-down: 45 = bottom-right)
def zone(c):
    a = math.radians(c)
    return a - math.pi / 4 + seg_half_gap, a + math.pi / 4 - seg_half_gap

# Brush local frame: x along the handle toward the head, -y = bristle side.
BR_ANGLE = math.radians(-45)          # handle direction (up-right)
BR_ORIGIN = (CX + 1.2, CY - 1.2)                # brush axis passes through the ring centre
F_BR = Frame(BR_ANGLE, BR_ORIGIN)
GRIP = ((-13.3, 0.0), 4.4)            # grip end circle
HANDLE_TOP = ((2.0, 0.0), 3.5)
NECK_R = 2.5
NECK = ((2.0, 0.0), NECK_R)             # neck circle (narrowest point >= 4.5 wide x2)
HEAD_PIVOT = (9.0, 0.0)
HEAD_TILT = math.radians(-11)         # head bends toward the bristle side
F_HEAD = Frame(HEAD_TILT, HEAD_PIVOT, F_BR)
HEAD = (0.0, -5.0, 18.5, 10.0)         # x, y, w, h in head frame
HEAD_R = (3.6, 4.4, 5.0, 5.0)
TUFT_W, TUFT_GAP, TUFT_H = 4.6, 1.3, 7.2
TUFT_X0 = 1.9
TUFTS = [(TUFT_X0 + i * (TUFT_W + TUFT_GAP), -5.0 - TUFT_H + 2.5) for i in range(3)]
GRIP_PAD = ((-17.0, 0.0), 2.6, (-7.0, 0.0), 2.1)  # cyan grip inlay (tapered)

SPARK_A, SPARK_R = math.radians(-14), 6.0
SPARK = (CX + RING_R * math.cos(SPARK_A), CY + RING_R * math.sin(SPARK_A), SPARK_R)  # on the ring path: the finish
SPARK2 = (86.5, 42.5, 3.0)  # small echo

def brush_paths(dy=0.0):
    handle = taper(GRIP[0], GRIP[1], HANDLE_TOP[0], HANDLE_TOP[1], F_BR, dy)
    neck = taper(NECK[0], NECK[1], (12.0, 0.0), NECK_R, F_BR, dy)
    head = rrect(*HEAD, HEAD_R, F_HEAD, dy)
    return [handle, neck, head]

def tuft_paths(dy=0.0):
    return [rrect(x, y, TUFT_W, TUFT_H, (TUFT_W / 2, TUFT_W / 2, 0.8, 0.8), F_HEAD, dy) for x, y in TUFTS]

# ---------------------------------------------------------------- radius check
def sample_extent():
    """numeric check of the maximum radius from the centre (outer silhouettes incl. lip)."""
    pts = []
    for c in ZONES:
        a0, a1 = zone(c)
        for i in range(41):
            a = a0 + (a1 - a0) * i / 40
            for k in range(24):
                t = 2 * math.pi * k / 24
                pts.append((CX + RING_R * math.cos(a) + RING_W / 2 * math.cos(t),
                            CY + RING_R * math.sin(a) + RING_W / 2 * math.sin(t)))
    def circ(c, r, F):
        g = F(c)
        return [(g[0] + r * math.cos(2 * math.pi * k / 48), g[1] + r * math.sin(2 * math.pi * k / 48)) for k in range(48)]
    pts += circ(*GRIP, F_BR) + circ(*NECK, F_BR)
    x, y, w, h = HEAD
    for p in [(x, y), (x + w, y), (x + w, y + h), (x, y + h)]:
        pts.append(F_HEAD(p))
    for tx, ty in TUFTS:
        pts += [F_HEAD((tx, ty)), F_HEAD((tx + TUFT_W, ty))]
    sx, sy, R = SPARK
    pts += [(sx, sy - R), (sx + R, sy), (sx, sy + R), (sx - R, sy)]
    lip = [(p[0], p[1] + LIP) for p in pts]
    # clearance checks (must be >= GAP or the shapes merge at 48 px)
    z0 = zone(ZONES[0])[0]
    cap = (CX + RING_R * math.cos(z0), CY + RING_R * math.sin(z0))
    sx, sy, R = SPARK
    print(f"sparkle tip -> zone cap gap: {math.hypot(sx - cap[0], sy - cap[1]) - RING_W / 2 - R * 0.75:.2f} (approx, flank)")
    g = F_BR(GRIP[0])
    print(f"grip end -> ring inner edge gap: {RING_R - RING_W / 2 - math.hypot(g[0] - CX, g[1] - CY) - GRIP[1]:.2f}")
    rmax = max(math.hypot(p[0] - CX, p[1] - CY) for p in pts + lip)
    xs = [p[0] for p in pts + lip]; ys = [p[1] for p in pts + lip]
    return rmax, (min(xs), min(ys), max(xs), max(ys))

# ---------------------------------------------------------------- svg assembly
def P(d, fill, extra=""):
    return f'  <path d="{d}" fill="{fill}"{extra}/>'

DEFS_FG = f"""  <defs>
    <linearGradient id="bt-white" x1="0" y1="24" x2="0" y2="84" gradientUnits="userSpaceOnUse">
      <stop offset="0" stop-color="{WHITE}"/>
      <stop offset="1" stop-color="{WHITE_SHADE}"/>
    </linearGradient>
  </defs>"""

def fg_body():
    L = []
    L.append("  <!-- lips: every shape extruded straight down by LIP -->")
    for c in ZONES:
        L.append(P(arc_band(RING_R, RING_W, *zone(c), dy=LIP), CYAN_LIP))
    for d in tuft_paths(LIP):
        L.append(P(d, CYAN_LIP))
    for d in brush_paths(LIP):
        L.append(P(d, BLUE_DEEP))
    L.append(P(star(*SPARK, dy=LIP), YEL_LIP))
    L.append("  <!-- ring: three finished zones -->")
    for c in ZONES:
        L.append(P(arc_band(RING_R, RING_W, *zone(c)), CYAN))
    for c in ZONES:  # gloss: a narrower band shifted toward the light, trimmed at the ends
        a0, a1 = zone(c)
        trim = 0.22
        L.append(P(arc_band(RING_R + 1.2, 2.2, a0 + trim, a1 - trim, dy=-GL), CYAN_GLOSS))
    L.append("  <!-- brush -->")
    for d in tuft_paths():
        L.append(P(d, CYAN))
    for d in brush_paths():
        L.append(P(d, "url(#bt-white)"))
    L.append("  <!-- sparkle at the finish -->")
    L.append(P(star(*SPARK), YEL))
    sx, sy, R = SPARK
    L.append(P(star(sx - R * 0.18, sy - R * 0.18, R * 0.42), YEL_GLOSS))
    return "\n".join(L)

def mono_body():
    L = []
    for c in ZONES:
        L.append(P(arc_band(RING_R, RING_W, *zone(c)), "#000"))
    # one bristle block, separated from the head by a cut-out gap (three tufts on a head read as a fork)
    x0 = TUFTS[0][0]; x1 = TUFTS[-1][0] + TUFT_W
    L.append(P(rrect(x0, -5.0 - 1.3 - 5.4, x1 - x0, 5.4, (2.4, 2.4, 1.2, 1.2), F_HEAD), "#000"))
    for d in brush_paths():
        L.append(P(d, "#000"))
    L.append(P(star(*SPARK), "#000"))
    return "\n".join(L)

BG_DEFS = f"""  <defs>
    <linearGradient id="bt-bg" x1="0" y1="0" x2="0" y2="108" gradientUnits="userSpaceOnUse">
      <stop offset="0" stop-color="{BLUE_TOP}"/>
      <stop offset="0.55" stop-color="{BLUE}"/>
      <stop offset="1" stop-color="{BLUE_DEEP}"/>
    </linearGradient>
    <radialGradient id="bt-glow" cx="54" cy="50" r="40" gradientUnits="userSpaceOnUse">
      <stop offset="0" stop-color="#5AA6F0" stop-opacity="0.55"/>
      <stop offset="1" stop-color="#5AA6F0" stop-opacity="0"/>
    </radialGradient>
  </defs>"""
BG_BODY = """  <rect width="108" height="108" fill="url(#bt-bg)"/>
  <rect width="108" height="108" fill="url(#bt-glow)"/>"""

def svg(vb, body, defs=""):
    return f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="{vb}">\n{defs + chr(10) if defs else ""}{body}\n</svg>\n'

# ---------------------------------------------------------------- wordmark
def load_glyphs():
    src = open(V1).read()
    d = re.search(r'scale\(0\.07092\)" fill="#404040" d="([^"]+)"', src).group(1)
    subs = re.findall(r"M[^M]+", d)
    ranges = [("B", 0, 700), ("r", 700, 1150), ("u", 1150, 1720), ("s", 1720, 2250), ("h", 2250, 2830), ("y", 2830, 9999)]
    g = {k: [] for k, _, _ in ranges}
    for s in subs:
        x0 = float(re.match(r"M(-?[\d.]+)", s).group(1))
        for k, a, b in ranges:
            if a <= x0 < b:
                g[k].append(s)
    return g

def tf_path(d, sx, dx, dy):
    """apply x' = sx*x + dx, y' = sx*y + dy to an absolute M/L/H/V/Q/Z path."""
    out = []
    for cmd, args in re.findall(r"([MLHVQZ])([^MLHVQZ]*)", d):
        nums = [float(n) for n in re.findall(r"-?[\d.]+", args)]
        if cmd == "H":
            nums = [sx * n + dx for n in nums]
        elif cmd == "V":
            nums = [sx * n + dy for n in nums]
        else:
            nums = [sx * n + (dx if i % 2 == 0 else dy) for i, n in enumerate(nums)]
        out.append(cmd + " ".join(f(n) for n in nums))
    return "".join(out)

def bbox_x(subs):
    xs = []
    for s in subs:
        for cmd, args in re.findall(r"([MLHVQZ])([^MLHVQZ]*)", s):
            nums = [float(n) for n in re.findall(r"-?[\d.]+", args)]
            if cmd == "H": xs += nums
            elif cmd in "MLQ": xs += nums[0::2]
    return min(xs), max(xs)

# optical gaps between glyph bounding boxes (font units). Stock spacing: B-r 92, r-u 54,
# u-s 82, s-h 73, h-y 66. Tighter tracking, with Br and hy pulled in hardest.
GAPS = {"Br": 60, "ru": 34, "us": 58, "sh": 52, "hy": 34}
CAP, XH = 705.0, 500.0   # Nunito Black cap height and x-height (font units)

def wordmark(height_cap, x, baseline, fill, lip_fill, sparkle=True):
    """returns (svg lines, width). height_cap = cap height in output units."""
    g = load_glyphs()
    s = height_cap / CAP
    order = "Brushy"
    pen, lines_lip, lines = 0.0, [], []
    lipd = 0.055 * height_cap * 1.0  # same extrusion ratio as the icon (LIP / ring band)
    pos = {}
    for i, ch in enumerate(order):
        x0, x1 = bbox_x(g[ch])
        if i == 0:
            pen = -x0
        else:
            prev = order[i - 1]
            px0, px1 = bbox_x(g[prev])
            pen = pos[prev] + px1 + GAPS[prev + ch] - x0
        pos[ch] = pen
    for ch in order:
        d = "".join(tf_path(sp, s, x + pos[ch] * s, baseline) for sp in g[ch])
        lines_lip.append(tf_path_join(d, lipd))
        lines.append(d)
    x1y = bbox_x(g["y"])[1]
    width = (pos["y"] + x1y) * s
    out = [f'  <path d="{"".join(lines_lip)}" fill="{lip_fill}"/>',
           f'  <path d="{"".join(lines)}" fill="{fill}"/>']
    if sparkle:
        # the y's right arm ends in a sparkle: same star as the icon, placed on the arm's tip
        sx_ = x + (pos["y"] + 3420) * s
        sy_ = baseline - 600 * s
        R = 0.21 * height_cap
        out.append(P(star(sx_, sy_, R, dy=lipd * 0.7), YEL_LIP))
        out.append(P(star(sx_, sy_, R), YEL))
    return out, width

def tf_path_join(d, dy):
    return tf_path(d, 1.0, 0.0, dy)

# ---------------------------------------------------------------- lockups
def icon_tile(x, y, size, rid):
    """full icon (108 canvas) cropped to the central 72 (launcher visible area), rounded."""
    s = size / 72.0
    tx, ty = x - 18 * s, y - 18 * s
    r = 72 * 0.25
    clip_free = []
    # tile = background rect sized to the visible area (gradients re-mapped), then foreground
    body = f"""  <g transform="translate({f(tx)} {f(ty)}) scale({f(s)})">
    <rect x="18" y="{f(18 + LIP * 0.9)}" width="72" height="72" rx="{f(r)}" fill="{rid}-lip"/>
    <rect x="18" y="18" width="72" height="72" rx="{f(r)}" fill="url(#{rid}-bg)"/>
    <rect x="18" y="18" width="72" height="72" rx="{f(r)}" fill="url(#{rid}-glow)"/>
{indent(fg_body(), 2)}
  </g>"""
    return body

def indent(s, n):
    return "\n".join("  " * n + l.strip() if l.strip().startswith("<") else l for l in s.split("\n"))

def tile_defs(rid, tile_lip):
    return f"""  <defs>
    <linearGradient id="{rid}-bg" x1="0" y1="18" x2="0" y2="90" gradientUnits="userSpaceOnUse">
      <stop offset="0" stop-color="{BLUE_TOP}"/>
      <stop offset="0.55" stop-color="{BLUE}"/>
      <stop offset="1" stop-color="{BLUE_DEEP}"/>
    </linearGradient>
    <radialGradient id="{rid}-glow" cx="54" cy="50" r="36" gradientUnits="userSpaceOnUse">
      <stop offset="0" stop-color="#5AA6F0" stop-opacity="0.55"/>
      <stop offset="1" stop-color="#5AA6F0" stop-opacity="0"/>
    </radialGradient>
    <linearGradient id="bt-white" x1="0" y1="24" x2="0" y2="84" gradientUnits="userSpaceOnUse">
      <stop offset="0" stop-color="{WHITE}"/>
      <stop offset="1" stop-color="{WHITE_SHADE}"/>
    </linearGradient>
  </defs>"""

def lockup_h(dark):
    # proportions: cap height = 1 unit (Kc). Tile = 1.75 Kc, centred on the x-height middle
    # band... tile centre sits at cap-height/2 above the baseline; gap tile->B = 0.5 Kc;
    # clear space = 0.5 Kc on every side.
    Kc = 40.0
    tile = 1.75 * Kc
    clear = 0.5 * Kc
    gap = 0.5 * Kc
    tx, ty = clear, clear
    base = ty + tile / 2 + Kc / 2
    word_x = tx + tile + gap
    fill, lipf = (WHITE, "#143F78") if dark else (BLUE, BLUE_DEEP)
    w_lines, ww = wordmark(Kc, word_x, base, fill, lipf)
    W = word_x + ww + clear + 0.4 * Kc  # sparkle overhang
    H = ty + tile + LIP * tile / 72 * 0.9 + clear
    bg = f'  <rect width="{f(W)}" height="{f(H)}" rx="{f(Kc * 0.3)}" fill="{"#1D58A3" if dark else "#FFFFFF"}"/>\n' if dark else ""
    tl = icon_tile(tx, ty, tile, "#123")
    tl = tl.replace('fill="#123-lip"', f'fill="{"#143F78" if dark else BLUE_DEEP}"').replace("#123", "lh")
    body = bg + tl + "\n" + "\n".join(w_lines)
    return svg(f"0 0 {f(W)} {f(H)}", body, tile_defs("lh", None))

def lockup_s(dark):
    Kc = 40.0
    tile = 3.0 * Kc
    clear = 0.5 * Kc
    gap = 0.75 * Kc
    fill, lipf = (WHITE, "#143F78") if dark else (BLUE, BLUE_DEEP)
    # measure wordmark width first
    _, ww = wordmark(Kc, 0, 0, fill, lipf)
    W = max(ww + 0.4 * Kc, tile) + 2 * clear
    tx = (W - tile) / 2
    ty = clear
    base = ty + tile + LIP * tile / 72 + gap + Kc
    w_lines, _ = wordmark(Kc, (W - ww - 0.4 * Kc) / 2, base, fill, lipf)
    H = base + 0.27 * Kc / 0.705 * 0.705 + clear  # descender of y ~ 0.19 em
    H = base + 190 * Kc / CAP + clear
    bg = f'  <rect width="{f(W)}" height="{f(H)}" rx="{f(Kc * 0.3)}" fill="#1D58A3"/>\n' if dark else ""
    tl = icon_tile(tx, ty, tile, "#123")
    tl = tl.replace('fill="#123-lip"', f'fill="{"#143F78" if dark else BLUE_DEEP}"').replace("#123", "ls")
    body = bg + tl + "\n" + "\n".join(w_lines)
    return svg(f"0 0 {f(W)} {f(H)}", body, tile_defs("ls", None))

# ---------------------------------------------------------------- write
def main():
    rmax, bb = sample_extent()
    print(f"max radius from centre (incl. lip): {rmax:.2f}; bbox {tuple(round(v, 2) for v in bb)}")
    ok_safe = bb[0] >= 21 and bb[1] >= 21 and bb[2] <= 87 and bb[3] <= 87
    print("inside 21..87 safe zone:", ok_safe)
    os.makedirs(OUT, exist_ok=True)
    w = lambda n, s: open(os.path.join(OUT, n), "w").write(s)
    w("icon-foreground.svg", svg("0 0 108 108", fg_body(), DEFS_FG))
    w("icon-background.svg", svg("0 0 108 108", BG_BODY, BG_DEFS))
    full_defs = BG_DEFS.replace("  </defs>", DEFS_FG.split("<defs>\n")[1].replace("  </defs>", "") + "  </defs>")
    w("icon-full.svg", svg("0 0 108 108", BG_BODY + "\n" + fg_body(), full_defs))
    w("icon-monochrome.svg", svg("0 0 108 108", mono_body()))
    w("lockup-horizontal.svg", lockup_h(False))
    w("lockup-horizontal-dark.svg", lockup_h(True))
    w("lockup-stacked.svg", lockup_s(False))
    w("lockup-stacked-dark.svg", lockup_s(True))

if __name__ == "__main__":
    main()
