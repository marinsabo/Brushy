"""Generator for the sparkle-tooth-pro logo set.

All geometry is built from primitives (circles, hulls, polygons) on a 1.5-unit grid, combined with
real path booleans (skia-pathops) and rounded with morphological open/close operations so every
fillet and tip uses the same radius. Run: venv/bin/python gen.py <outdir>
"""
import math, sys, os
import pathops
from fontTools.pens.svgPathPen import SVGPathPen
from fontTools.pens.transformPen import TransformPen
from fontTools.ttLib import TTFont

OUT = sys.argv[1]
FONT = '/home/marin/dev/Personal/Brushy/app/src/main/res/font/nunito_black.ttf'

# ---------------------------------------------------------------- palette
BLUE_TOP, BLUE, BLUE_DEEP = '#3A86DC', '#2B72C9', '#1D58A3'
YELLOW, YELLOW_SHADOW, YELLOW_LIGHT = '#FFC800', '#E0A800', '#FFDC4A'
WHITE = '#FFFFFF'
ENAMEL_LOW = '#DCE8F7'      # bottom of the enamel gradient (white tinted toward BrushyBlue)
ENAMEL_SHADE = '#C6D9F1'    # turned-away edge of the tooth
CAST = '#A9C3E6'            # shadow the sparkle casts on the tooth

# ---------------------------------------------------------------- grid + shared dimensions
G = 1.5                 # unit grid (108 canvas)
DEPTH = 2 * G           # 3.0  bottom lip under every main shape
FILLET = 2 * G          # 3.0  concave fillets on the tooth
TIP = G                 # 1.5  tip radius on every sparkle
GLOSS_W = 2 * G         # 3.0  gloss stroke
LIGHT = (-1, -1)        # light comes from the upper left; shade falls lower right


# ---------------------------------------------------------------- path helpers
def P():
    return pathops.Path()


def circle(cx, cy, r, n=4):
    p = P(); k = 0.5522847498 * r
    p.moveTo(cx + r, cy)
    p.cubicTo(cx + r, cy + k, cx + k, cy + r, cx, cy + r)
    p.cubicTo(cx - k, cy + r, cx - r, cy + k, cx - r, cy)
    p.cubicTo(cx - r, cy - k, cx - k, cy - r, cx, cy - r)
    p.cubicTo(cx + k, cy - r, cx + r, cy - k, cx + r, cy)
    p.close(); return p


def poly(pts):
    p = P(); p.moveTo(*pts[0])
    for q in pts[1:]:
        p.lineTo(*q)
    p.close(); return p


def hull2(c1, r1, c2, r2):
    """Convex hull of two circles (a tapered capsule)."""
    (x1, y1), (x2, y2) = c1, c2
    dx, dy = x2 - x1, y2 - y1; d = math.hypot(dx, dy)
    a = math.atan2(dy, dx); b = math.acos((r1 - r2) / d)
    pts = []
    for s in (1, -1):
        pts.append((x1 + r1 * math.cos(a + s * b), y1 + r1 * math.sin(a + s * b)))
        pts.append((x2 + r2 * math.cos(a + s * b), y2 + r2 * math.sin(a + s * b)))
    quad = poly([pts[0], pts[1], pts[3], pts[2]])
    return union(quad, circle(*c1, r1), circle(*c2, r2))


def op(a, b, kind):
    return pathops.op(a, b, kind, fix_winding=True)


def union(*ps):
    out = ps[0]
    for q in ps[1:]:
        out = op(out, q, pathops.PathOp.UNION)
    return out


def diff(a, b):
    return op(a, b, pathops.PathOp.DIFFERENCE)


def inter(a, b):
    return op(a, b, pathops.PathOp.INTERSECTION)


def xf(p, a=1, b=0, c=0, d=1, e=0, f=0):
    q = P(); p.draw(TransformPen(q.getPen(), (a, b, c, d, e, f))); return q


def move(p, dx, dy):
    return xf(p, e=dx, f=dy)


def ring(p, r):
    """Band of width 2r centred on the outline of p."""
    s = P(); s.addPath(p)
    s.stroke(2 * r, pathops.LineCap.ROUND_CAP, pathops.LineJoin.ROUND_JOIN, 4)
    s.convertConicsToQuads()
    return union(s, s)


def outset(p, r):
    return union(p, ring(p, r))


def inset(p, r):
    return diff(p, ring(p, r))


def close_(p, r):   # fillets concave corners with radius r
    return inset(outset(p, r), r)


def open_(p, r):    # rounds convex corners with radius r
    return outset(inset(p, r), r)


def arc_stroke(cx, cy, r, a0, a1, w, steps=24):
    s = P()
    for i in range(steps + 1):
        t = math.radians(a0 + (a1 - a0) * i / steps)
        pt = (cx + r * math.cos(t), cy + r * math.sin(t))
        s.moveTo(*pt) if i == 0 else s.lineTo(*pt)
    s.stroke(w, pathops.LineCap.ROUND_CAP, pathops.LineJoin.ROUND_JOIN, 4)
    s.convertConicsToQuads()
    return union(s, s)


def d(p):
    pen = SVGPathPen(None, ntos=lambda v: ('%.2f' % v).rstrip('0').rstrip('.'))
    p.draw(pen); return pen.getCommands()


def samples(p, n=40):
    """Points on the outline (including curve interiors) for numeric checks."""
    pts = []
    for verb, seg in p.segments:
        if not seg:
            continue
        pts.extend(seg)
    # densify by flattening via stroke-free approach: use bounds of tiny segments
    return pts


def max_radius(p, cx=54, cy=54):
    # control points bound the curve (convex hull property): a safe upper bound
    return max(math.hypot(x - cx, y - cy) for x, y in samples(p))


# ---------------------------------------------------------------- the star (shared by every sparkle)
def star(cx, cy, R, k=0.17, tip=None):
    """Four-point star with concave quadratic sides, then opened so the tips are round."""
    tip = tip if tip is not None else TIP * R / 12.75   # tip radius is proportional to the star
    Rs = R + tip * (1 / math.sin(math.radians(20)) - 1) * 0.55  # compensate tip loss from rounding
    p = P(); tips = [(Rs, 0), (0, Rs), (-Rs, 0), (0, -Rs)]
    p.moveTo(cx + tips[0][0], cy + tips[0][1])
    for i in range(4):
        a, b = tips[i], tips[(i + 1) % 4]
        p.quadTo(cx + (a[0] + b[0]) * k, cy + (a[1] + b[1]) * k, cx + b[0], cy + b[1])
    p.close()
    return open_(p, tip)


# ---------------------------------------------------------------- the molar (local coords, origin = crown top centre)
def molar():
    cusps = union(circle(-10.5, 12.5, 12.5), circle(10.5, 12.5, 12.5))
    body = poly([(-23, 12.5), (23, 12.5), (20.5, 32), (-20.5, 32)])
    roots = union(hull2((-12.5, 32), 8, (-12, 44.5), 6), hull2((12.5, 32), 8, (12, 44.5), 6))
    arch = hull2((0, 37), 5, (0, 60), 5)
    return close_(diff(union(cusps, body, roots), arch), FILLET)


def flat(p, n=12):
    """Accurate outline points: evaluates every curve segment."""
    pts, cur, start = [], None, None
    for verb, seg in p.segments:
        if verb == 'moveTo':
            cur = start = seg[0]; pts.append(cur); continue
        if verb == 'closePath' or not seg:
            cur = start; continue
        if verb == 'lineTo':
            cur = seg[0]; pts.append(cur); continue
        if verb == 'qCurveTo' and len(seg) == 2:
            c, e = seg
            for i in range(1, n + 1):
                t = i / n; u_ = 1 - t
                pts.append((u_*u_*cur[0] + 2*u_*t*c[0] + t*t*e[0], u_*u_*cur[1] + 2*u_*t*c[1] + t*t*e[1]))
            cur = e; continue
        if verb == 'curveTo':
            c1, c2, e = seg
            for i in range(1, n + 1):
                t = i / n; u_ = 1 - t
                pts.append(tuple(u_**3*cur[k] + 3*u_*u_*t*c1[k] + 3*u_*t*t*c2[k] + t**3*e[k] for k in (0, 1)))
            cur = e; continue
        pts.extend(seg); cur = seg[-1]
    return pts


def enclosing(pts, iters=4000):
    """Badoiu-Clarkson approximation of the minimum enclosing circle."""
    cx = sum(p[0] for p in pts) / len(pts); cy = sum(p[1] for p in pts) / len(pts)
    for i in range(1, iters):
        far = max(pts, key=lambda p: (p[0]-cx)**2 + (p[1]-cy)**2)
        cx += (far[0] - cx) / (i + 1); cy += (far[1] - cy) / (i + 1)
    return cx, cy, max(math.hypot(p[0]-cx, p[1]-cy) for p in pts)


def compose(s, ox, oy, spec):
    T = lambda p: xf(p, s, 0, 0, s, ox, oy)
    at = lambda x, y: (ox + s * x, oy + s * y)
    tooth = T(molar())
    lip = move(tooth, 0, DEPTH)
    shade = diff(tooth, move(tooth, LIGHT[0] * 2.4, LIGHT[1] * 2.8))
    gloss = T(arc_stroke(-10.5, 12.5, 7.0, 192, 250, GLOSS_W / s))
    sx, sy = at(*spec['spark'][:2]); sr = spec['spark'][2] * s
    spark = star(sx, sy, sr)
    spark_lip = move(spark, 0, DEPTH)
    cast = inter(move(spark, 1.5, DEPTH + 2.0), tooth)
    facet = inter(spark, poly([(sx - 40, sy + 40), (sx + 40, sy - 40), (sx - 40, sy - 40)]))
    minis = [star(*at(x, y), r * s) for x, y, r in spec['minis']]
    return dict(tooth=tooth, lip=lip, shade=shade, gloss=gloss, spark=spark, spark_lip=spark_lip,
                cast=cast, facet=facet, minis=minis)


def silhouette(m):
    return union(m['lip'], m['tooth'], m['spark'], m['spark_lip'], *m['minis'])


def build(spec, target_r=32.0, centre=(54, 54)):
    s, ox, oy = 1.0, 54.0, 26.0
    for _ in range(6):
        cx, cy, r = enclosing(flat(silhouette(compose(s, ox, oy, spec))))
        s *= target_r / r
        ox += centre[0] - cx; oy += centre[1] - cy
    m = compose(s, ox, oy, spec)
    cx, cy, r = enclosing(flat(silhouette(m)))
    far = max(math.hypot(x - 54, y - 54) for x, y in flat(silhouette(m)))
    b = silhouette(m).bounds
    print(f'scale {s:.3f} origin ({ox:.2f},{oy:.2f}) enclosing c=({cx:.2f},{cy:.2f}) r={r:.2f}; '
          f'max dist from (54,54) = {far:.2f}; bounds {[round(v, 2) for v in b]}')
    return m


HERO = dict(spark=(19.5, 5.0, 12.0), minis=[(29.0, 25.0, 4.5)])


def defs(prefix=''):
    return f'''<defs>
  <linearGradient id="{prefix}bg" x1="0" y1="0" x2="0" y2="108" gradientUnits="userSpaceOnUse">
    <stop offset="0" stop-color="{BLUE_TOP}"/><stop offset="0.55" stop-color="{BLUE}"/><stop offset="1" stop-color="{BLUE_DEEP}"/>
  </linearGradient>
  <radialGradient id="{prefix}glow" cx="52" cy="50" r="40" gradientUnits="userSpaceOnUse">
    <stop offset="0" stop-color="#6FB0F2" stop-opacity="0.55"/><stop offset="1" stop-color="#6FB0F2" stop-opacity="0"/>
  </radialGradient>
  <linearGradient id="{prefix}enamel" x1="0" y1="26" x2="0" y2="84" gradientUnits="userSpaceOnUse">
    <stop offset="0" stop-color="#F4F9FF"/><stop offset="1" stop-color="{ENAMEL_LOW}"/>
  </linearGradient>
</defs>'''


def background_g(prefix=''):
    return (f'<g id="background">\n  <rect width="108" height="108" fill="url(#{prefix}bg)"/>\n'
            f'  <rect width="108" height="108" fill="url(#{prefix}glow)"/>\n</g>')


def foreground_g(m, prefix=''):
    L = ['<g id="foreground">',
         f'  <path fill="{BLUE_DEEP}" d="{d(m["lip"])}"/>',
         f'  <path fill="url(#{prefix}enamel)" d="{d(m["tooth"])}"/>',
         f'  <path fill="{ENAMEL_SHADE}" d="{d(m["shade"])}"/>',
         f'  <path fill="{WHITE}" d="{d(m["gloss"])}"/>',
         f'  <path fill="{CAST}" d="{d(m["cast"])}"/>',
         f'  <path fill="{YELLOW_SHADOW}" d="{d(m["spark_lip"])}"/>',
         f'  <path fill="{YELLOW}" d="{d(m["spark"])}"/>',
         f'  <path fill="{YELLOW_LIGHT}" d="{d(m["facet"])}"/>']
    for mini in m['minis']:
        L.append(f'  <path fill="{WHITE}" d="{d(mini)}"/>')
    L.append('</g>')
    return '\n'.join(L)


def svg(body, vb='0 0 108 108', w=108, h=108):
    return (f'<?xml version="1.0" encoding="UTF-8"?>\n<svg xmlns="http://www.w3.org/2000/svg" '
            f'viewBox="{vb}" width="{w}" height="{h}">\n{body}\n</svg>\n')


def mono(m):
    gap = 2 * G
    sil = diff(m['tooth'], outset(m['spark'], gap))
    sil = union(sil, m['spark'], *m['minis'])
    return sil


def write(name, text):
    open(os.path.join(OUT, name), 'w').write(text)


if __name__ == '__main__':
    os.makedirs(OUT, exist_ok=True)
    m = build(HERO)
    write('icon-background.svg', svg(defs() + '\n' + background_g()))
    write('icon-foreground.svg', svg(defs() + '\n' + foreground_g(m)))
    write('icon-full.svg', svg(defs() + '\n' + background_g() + '\n' + foreground_g(m)))
    write('icon-monochrome.svg', svg(f'<g id="foreground">\n  <path fill="#000" d="{d(mono(m))}"/>\n</g>'))


# ---------------------------------------------------------------- wordmark
FONT_TT = TTFont(FONT)
GS = FONT_TT.getGlyphSet()
CMAP = FONT_TT.getBestCmap()
CAP = FONT_TT['OS/2'].sCapHeight      # 705
XH = FONT_TT['OS/2'].sxHeight         # 484
TRACK = -18                           # font units, tighter than default
KERN = {('B', 'r'): -8, ('r', 'u'): -14, ('u', 's'): -4, ('s', 'h'): -2, ('h', 'y'): -10}


def glyph_path(ch, sc, x, base):
    p = P(); GS[CMAP[ord(ch)]].draw(TransformPen(p.getPen(), (sc, 0, 0, -sc, x, base)))
    return union(p, p)


def wordmark(cap_px, x0, base):
    """Returns (face, sparkle, width). cap_px = cap height in output units."""
    sc = cap_px / CAP
    word, x, prev, glyphs = 'Brushy', 0.0, None, {}
    for ch in word:
        if prev:
            x += (TRACK + KERN.get((prev, ch), 0))
        glyphs[ch] = (x, glyph_path(ch, sc, x0 + x * sc, base))
        x += GS[CMAP[ord(ch)]].width
        prev = ch
    face = union(*[g for _, g in glyphs.values()])
    # Signature: a sparkle (same star construction as the icon) set on the top of the y's right arm,
    # exactly where the icon's sparkle sits on the tooth's right cusp.
    yb = glyphs['y'][1].bounds
    arm = (yb[2] - 0.115 * cap_px, base - XH * sc - 0.06 * cap_px)
    spark = star(arm[0], arm[1], 0.30 * cap_px, tip=0.035 * cap_px)
    face = diff(face, outset(spark, 0.0001))  # sparkle sits in front: remove the hidden part
    width = face.bounds[2] - x0
    return face, spark, width, sc


def word_layers(cap_px, x0, base, face_col, lip_col):
    face, spark, width, sc = wordmark(cap_px, x0, base)
    dep = 0.075 * cap_px
    L = [f'  <path fill="{lip_col}" d="{d(move(face, 0, dep))}"/>',
         f'  <path fill="{face_col}" d="{d(face)}"/>',
         f'  <path fill="{YELLOW_SHADOW}" d="{d(move(spark, 0, dep))}"/>',
         f'  <path fill="{YELLOW}" d="{d(spark)}"/>']
    sx, sy = (spark.bounds[0] + spark.bounds[2]) / 2, (spark.bounds[1] + spark.bounds[3]) / 2
    facet = inter(spark, poly([(sx - 99, sy + 99), (sx + 99, sy - 99), (sx - 99, sy - 99)]))
    L.append(f'  <path fill="{YELLOW_LIGHT}" d="{d(facet)}"/>')
    return '\n'.join(L), width, face.bounds, spark.bounds


def tile(m, size, x, y, prefix='t'):
    """The app icon as a rounded tile with its own bottom lip, for light backgrounds."""
    k = size / 108; r = 24
    fg = foreground_g(m, prefix).replace('<g id="foreground">', '<g>')
    return (f'<g transform="translate({x:.2f} {y:.2f}) scale({k:.4f})">\n'
            f'  <rect y="{DEPTH * 1.2}" width="108" height="108" rx="{r}" fill="{BLUE_DEEP}"/>\n'
            f'  <rect width="108" height="108" rx="{r}" fill="url(#{prefix}bg)"/>\n'
            f'  <rect width="108" height="108" rx="{r}" fill="url(#{prefix}glow)"/>\n{fg}\n</g>')


def bare(m, size, x, y, prefix='t'):
    k = size / 108
    fg = foreground_g(m, prefix).replace('<g id="foreground">', '<g>')
    return f'<g transform="translate({x:.2f} {y:.2f}) scale({k:.4f})">\n{fg}\n</g>'


# Lockup proportions (C = cap height):
#   horizontal: symbol = 2.5C, gap symbol->B stem = 0.6C, cap band centred on symbol centre,
#               clear space = 0.5C on every side.
#   stacked:    symbol = 3C, gap symbol->cap top = 0.6C, centred.
C = 40.0


def lockups(m):
    pad = 0.5 * C
    # horizontal, light
    H = 2.5 * C
    sym_y = pad
    base = sym_y + H / 2 + C / 2
    x_word = pad + H + 0.45 * C
    for dark in (False, True):
        face_col, lip_col = (WHITE, BLUE_DEEP) if dark else (BLUE, BLUE_DEEP)
        xw = x_word
        if dark:
            mb = silhouette(m).bounds
            xw = pad + (mb[2] - mb[0]) * H / (mb[3] - mb[1]) + 0.7 * C
        layers, w, fb, sb = word_layers(C, xw, base, face_col, lip_col)
        W = xw + w + pad
        Ht = sym_y + H + pad + (DEPTH * 1.2 * H / 108)
        Ht = max(Ht, fb[3] + 0.075 * C + pad * 0.6)
        body = defs('t') + '\n'
        if dark:
            body += f'<rect width="{W:.2f}" height="{Ht:.2f}" rx="{0.4 * C:.2f}" fill="{BLUE}"/>\n'
            mb = silhouette(m).bounds
            k = H / (mb[3] - mb[1])
            body += (f'<g transform="translate({pad - mb[0] * k:.2f} {sym_y - mb[1] * k:.2f}) scale({k:.4f})">\n'
                     + foreground_g(m, 't').replace('<g id="foreground">', '<g>') + '\n</g>\n')
        else:
            body += tile(m, H, pad, sym_y) + '\n'
        body += '<g id="wordmark">\n' + layers + '\n</g>'
        write('lockup-horizontal-dark.svg' if dark else 'lockup-horizontal.svg',
              svg(body, f'0 0 {W:.2f} {Ht:.2f}', round(W), round(Ht)))
    # stacked, light
    H = 3 * C
    layers, w, fb, sb = word_layers(C, 0, 0, BLUE, BLUE_DEEP)
    W = max(H, w) + 2 * pad
    xw = (W - w) / 2
    base = pad + H + 0.5 * C + C
    layers, w, fb, sb = word_layers(C, xw, base, BLUE, BLUE_DEEP)
    Ht = fb[3] + 0.075 * C + pad
    body = defs('t') + '\n' + tile(m, H, (W - H) / 2, pad) + '\n<g id="wordmark">\n' + layers + '\n</g>'
    write('lockup-stacked.svg', svg(body, f'0 0 {W:.2f} {Ht:.2f}', round(W), round(Ht)))


if __name__ == '__main__':
    lockups(build(HERO))
