"""Builds the supporting SVGs for docs/branding/BRAND_GUIDELINES.md."""
import re, sys
from pathlib import Path

ROOT = Path(sys.argv[1])
LOGO = ROOT / "docs/branding/logo-options/sparkle-tooth-pro"
OUT = ROOT / "docs/branding/guidelines"
OUT.mkdir(parents=True, exist_ok=True)
FONT = 'font-family="Nunito, Arial, sans-serif"'


def load(name, prefix):
    """Return (viewBox w, h, inner markup) with ids prefixed so copies can coexist."""
    s = (LOGO / name).read_text()
    vb = re.search(r'viewBox="([^"]+)"', s).group(1).split()
    inner = re.search(r"<svg[^>]*>(.*)</svg>", s, re.S).group(1)
    inner = re.sub(r'id="([^"]+)"', lambda m: f'id="{prefix}{m.group(1)}"', inner)
    inner = re.sub(r"url\(#([^)]+)\)", lambda m: f"url(#{prefix}{m.group(1)})", inner)
    inner = re.sub(r'href="#([^"]+)"', lambda m: f'href="#{prefix}{m.group(1)}"', inner)
    return float(vb[2]), float(vb[3]), inner


def nest(name, prefix, x, y, w, h=None, extra=""):
    vw, vh, inner = load(name, prefix)
    if h is None:
        h = w * vh / vw
    return (f'<svg x="{x:.1f}" y="{y:.1f}" width="{w:.1f}" height="{h:.1f}" '
            f'viewBox="0 0 {vw} {vh}" {extra}>{inner}</svg>'), h


def label(x, y, text, size=13, fill="#404040", weight=700, anchor="start"):
    return (f'<text x="{x}" y="{y}" {FONT} font-size="{size}" font-weight="{weight}" '
            f'fill="{fill}" text-anchor="{anchor}">{text}</text>')


def write(name, w, h, body, bg="#FFFFFF"):
    svg = (f'<?xml version="1.0" encoding="UTF-8"?>\n<svg xmlns="http://www.w3.org/2000/svg" '
           f'viewBox="0 0 {w} {h}" width="{w}" height="{h}">\n'
           f'<rect width="{w}" height="{h}" fill="{bg}"/>\n{body}\n</svg>\n')
    (OUT / name).write_text(svg)


# 1. Clear space and minimum sizes ---------------------------------------------------------
# Lockup proportions (README): C = cap height = 40 units; clear space 0.5C = 20 units is
# already inside the viewBox of lockup-horizontal.svg (341.66 x 143.33).
b = []
s = 1.6  # scale of the big specimen
x0, y0 = 40, 60
lock, lh = nest("lockup-horizontal.svg", "a", x0, y0, 341.66 * s)
b.append(label(40, 34, "Zaštitna zona / clear space = 0.5 C (C = visina verzala riječi Brushy)", 16, weight=800))
b.append(f'<rect x="{x0}" y="{y0}" width="{341.66*s:.1f}" height="{lh:.1f}" fill="#E7F2F5"/>')
b.append(f'<rect x="{x0+20*s}" y="{y0+20*s}" width="{(341.66-40)*s:.1f}" height="{lh-40*s:.1f}" fill="#FFFFFF"/>')
b.append(lock)
b.append(f'<rect x="{x0}" y="{y0}" width="{341.66*s:.1f}" height="{lh:.1f}" fill="none" stroke="#2B72C9" stroke-width="1.5" stroke-dasharray="6 4"/>')
b.append(label(x0 + 341.66 * s + 12, y0 + 18, "0.5 C", 14, "#2B72C9", 800))
b.append(label(x0 + 341.66 * s + 12, y0 + 36, "nothing inside", 12, "#5B6670", 700))
b.append(label(x0 + 341.66 * s + 12, y0 + 52, "the tinted band", 12, "#5B6670", 700))

# minimum sizes, shown at true pixel size
my = y0 + lh + 60
b.append(label(40, my, "Minimalne veličine (stvarna veličina u px) / minimum sizes, actual px", 16, weight=800))
xs = 40
for px in (48, 32, 24):
    icon, _ = nest("icon-full.svg", f"i{px}", xs, my + 20, px, px)
    b.append(f'<g>{icon}</g>')
    b.append(label(xs + px / 2, my + 20 + 48 + 22, f"{px} px", 12, anchor="middle"))
    xs += px + 40
b.append(label(40, my + 20 + 48 + 44, "icon: 24 px absolute minimum, 48 px+ preferred", 12, "#5B6670"))
xs += 60
lk, lkh = nest("lockup-horizontal.svg", "m", xs, my + 20, 140)
b.append(lk)
b.append(label(xs + 70, my + 20 + 48 + 22, "lockup: 140 px wide min.", 12, anchor="middle"))
xs += 180
lk2, _ = nest("lockup-stacked.svg", "st", xs, my + 10, 80)
b.append(lk2)
b.append(label(xs + 40, my + 20 + 48 + 44, "stacked: 80 px wide min.", 12, anchor="middle"))
W = int(x0 + 341.66 * s + 150)
write("logo-clearspace-minsize.svg", W, int(my + 150), "\n".join(b))

# 2. Don'ts --------------------------------------------------------------------------------
b = []
cw, ch = 300, 170
cells = [
    ("Ne rastežite / don't stretch", "#FFFFFF",
     lambda x, y: nest("lockup-horizontal.svg", "d1", x + 20, y + 40, 260, 70, 'preserveAspectRatio="none"')[0]),
    ("Ne rotirajte / don't rotate", "#FFFFFF",
     lambda x, y: f'<g transform="rotate(-12 {x+150} {y+85})">' + nest("lockup-horizontal.svg", "d2", x + 30, y + 35, 240)[0] + "</g>"),
    ("Ne na Cyan / not on Cyan", "#13D5F3",
     lambda x, y: nest("lockup-horizontal.svg", "d3", x + 30, y + 35, 240)[0]),
    ("Na plavoj: tamna verzija / dark lockup on blue", "#2B72C9",
     lambda x, y: nest("lockup-horizontal.svg", "d4", x + 30, y + 35, 240)[0]),
    ("Ne mijenjajte boje / don't recolour", "#FFFFFF",
     lambda x, y: nest("lockup-horizontal.svg", "d5", x + 30, y + 35, 240,
                       extra='style="filter:hue-rotate(150deg)"')[0]),
    ("Ne na šarenu pozadinu / no busy backgrounds", "#FFFFFF",
     lambda x, y: ('<defs><pattern id="busy" width="24" height="24" patternUnits="userSpaceOnUse">'
                   '<rect width="24" height="24" fill="#F6E17F"/><circle cx="6" cy="6" r="7" fill="#F96161"/>'
                   '<circle cx="18" cy="18" r="8" fill="#59CC01"/></pattern></defs>'
                   f'<rect x="{x+10}" y="{y+30}" width="{cw-20}" height="{ch-40}" rx="12" fill="url(#busy)"/>'
                   + nest("lockup-horizontal.svg", "d6", x + 30, y + 35, 240)[0])),
]
for i, (title, bg, draw) in enumerate(cells):
    x = 20 + (i % 3) * (cw + 20)
    y = 20 + (i // 3) * (ch + 20)
    b.append(f'<rect x="{x}" y="{y}" width="{cw}" height="{ch}" rx="16" fill="{bg}" stroke="#E0E4E7" stroke-width="2"/>')
    b.append(draw(x, y))
    b.append(f'<rect x="{x+8}" y="{y+6}" width="{cw-16}" height="22" rx="11" fill="#FFFFFF" opacity="0.92"/>')
    b.append(label(x + 18, y + 22, "✕  " + title, 12, "#B3261E", 800))
write("logo-donts.svg", 3 * cw + 80, 2 * ch + 60, "\n".join(b), "#F8F8F8")

# 3. Palette and accessible pairings -------------------------------------------------------
def lum(h):
    h = h.lstrip("#")
    r, g, bb = [int(h[i:i + 2], 16) / 255 for i in (0, 2, 4)]
    f = lambda c: c / 12.92 if c <= 0.03928 else ((c + 0.055) / 1.055) ** 2.4
    return 0.2126 * f(r) + 0.7152 * f(g) + 0.0722 * f(bb)


def ratio(a, c):
    x, y = sorted([lum(a), lum(c)], reverse=True)
    return (x + 0.05) / (y + 0.05)


sw = [("BrushyBlue", "#2B72C9", "#FFFFFF"), ("BrushyBlueShadow", "#1D58A3", "#FFFFFF"),
      ("Cyan", "#13D5F3", "#404040"), ("CyanLight", "#BAF3FD", "#404040"),
      ("Yellow", "#FFC800", "#404040"), ("YellowShadow", "#E0A800", "#404040"),
      ("TextPrimary", "#404040", "#FFFFFF"), ("ScreenBg", "#F8F8F8", "#404040"),
      ("Green (semantic)", "#59CC01", "#404040"), ("Red (semantic)", "#F96161", "#404040")]
b = [label(20, 34, "Paleta / palette (BrushyColors, Color.kt)", 18, weight=800)]
for i, (n, hx, on) in enumerate(sw):
    x = 20 + (i % 5) * 172
    y = 52 + (i // 5) * 132
    b.append(f'<rect x="{x}" y="{y}" width="160" height="120" rx="20" fill="{hx}" stroke="#E0E4E7" stroke-width="1.5"/>')
    b.append(label(x + 14, y + 30, n, 13, on, 800))
    b.append(label(x + 14, y + 104, hx, 15, on, 900))
y0 = 52 + 2 * 132 + 30
b.append(label(20, y0, "Parovi teksta / text pairings (WCAG 2.2 contrast)", 18, weight=800))
pairs = [("#FFFFFF", "#2B72C9"), ("#FFFFFF", "#1D58A3"), ("#2B72C9", "#FFFFFF"), ("#404040", "#FFFFFF"),
         ("#404040", "#13D5F3"), ("#404040", "#FFC800"), ("#775800", "#FFFFFF"), ("#404040", "#59CC01"),
         ("#FFFFFF", "#13D5F3"), ("#FFFFFF", "#FFC800"), ("#FFFFFF", "#59CC01"), ("#FFC800", "#FFFFFF")]
for i, (fg, bg) in enumerate(pairs):
    x = 20 + (i % 4) * 215
    y = y0 + 16 + (i // 4) * 84
    r = ratio(fg, bg)
    verdict = "AA" if r >= 4.5 else ("AA large only" if r >= 3 else "FAIL")
    col = "#2E7D32" if r >= 4.5 else ("#8A6100" if r >= 3 else "#B3261E")
    b.append(f'<rect x="{x}" y="{y}" width="200" height="72" rx="16" fill="{bg}" stroke="#C6CCD1" stroke-width="1.5"/>')
    b.append(label(x + 14, y + 34, "Aa Brushy", 20, fg, 900))
    b.append(label(x + 14, y + 58, f"{fg} / {bg}", 10, fg, 700))
    b.append(f'<rect x="{x+118}" y="{y+8}" width="74" height="20" rx="10" fill="#FFFFFF" stroke="{col}" stroke-width="1.5"/>')
    b.append(label(x + 155, y + 22, f"{r:.1f} {verdict if verdict!='AA large only' else 'L'}", 10, col, 800, "middle"))
b.append(label(20, y0 + 16 + 3 * 84 + 14, "AA = 4.5:1+ for body text · L = 3:1+, only for text 24 px+ (or 18.7 px+ bold) · FAIL = never for text", 12, "#5B6670"))
write("palette-contrast.svg", 900, int(y0 + 16 + 3 * 84 + 34), "\n".join(b))

# 4. Data visualisation example (thesis survey, n = 70) ------------------------------------
data = [("Pere zube 2× dnevno ili više", 82, "#A9C3E6"),
        ("Pere zube bez pomoći odrasle osobe", 97, "#A9C3E6"),
        ("Imalo je karijes barem jednom", 61, "#A9C3E6"),
        ("Zubaru ide samo kad boli", 41, "#2B72C9"),
        ("Preskoči pranje jer zaboravi", 39, "#2B72C9"),
        ("Preskoči pranje jer je umorno", 37, "#2B72C9"),
        ("Pranje zuba mu je dosadno", 27, "#A9C3E6")]
b = [label(40, 48, "Djeca znaju zašto, ali navika još nije automatska", 24, weight=900),
     label(40, 74, "Children know why; the habit is not automatic yet · % of pupils aged 7–11 (n = 70)", 14, "#5B6670")]
bx, by, bw = 360, 104, 420
for i, (t, v, c) in enumerate(data):
    y = by + i * 46
    b.append(label(bx - 16, y + 22, t, 15, anchor="end"))
    b.append(f'<rect x="{bx}" y="{y+4}" width="{bw}" height="26" rx="13" fill="#E0E4E7"/>')
    b.append(f'<rect x="{bx}" y="{y+4}" width="{bw*v/100:.1f}" height="26" rx="13" fill="{c}"/>')
    b.append(label(bx + bw * v / 100 + 10 if v < 88 else bx + bw * v / 100 - 10, y + 23, f"{v} %", 16,
                   "#404040" if (v < 88 or c == "#A9C3E6") else "#FFFFFF", 900, "start" if v < 88 else "end"))
fy = by + len(data) * 46 + 18
b.append(f'<rect x="{bx}" y="{fy-12}" width="14" height="14" rx="7" fill="#2B72C9"/>')
b.append(label(bx + 22, fy, "= the gap Brushy targets (reminders, routine)", 13, "#404040"))
b.append(label(40, fy + 34, "Izvor / source: Lemac K., Sabo M. Brushy (FDMZ Osijek, FERIT Osijek, 2026), anketa u OŠ Mitnica Vukovar, siječanj 2026., n = 70.", 12, "#5B6670"))
b.append(label(40, fy + 52, "Self-reported, convenience sample, one school: descriptive only. \"2× or more\" = 62 % twice + 20 % more than twice.", 12, "#5B6670"))
write("chart-example.svg", 860, int(fy + 72), "\n".join(b))
print("ok")
