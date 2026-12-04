import json, re, os, sys, datetime
SRC = '/home/marin/dev/Personal/Brushy/docs/branding/logo-v2'
OUT = os.environ.get('OUT', '/tmp/brushy-logo-artifacts')
C = json.load(open(os.path.join(os.path.dirname(__file__), 'copy.json')))
BLUE, DARK, SKY, YEL, INK, MUTED = '#2B72C9', '#1D58A3', '#B3F1FC', '#FFC800', '#14273D', '#4A5A6A'

SCORES = {  # FILTER.md, second pass
 'wink-c1': ([2,2,2,2,2,2,2], 20, 'keep'), 'letter-c1': ([2,2,2,1,2,2,2], 18, 'keep'),
 'wink-c3': ([2,2,1,2,2,2,2], 18, 'keep'), 'wildcard-c2': ([2,2,2,1,2,2,1], 17, 'keep'),
 'face-c2': ([1,2,2,1,2,2,2], 16, 'keep'), 'face-c1': ([2,1,1,1,2,2,2], 15, 'keep'),
 'wink-c2': ([1,1,2,2,2,1,1], 15, 'weak'), 'quadrant-c3': ([1,1,2,1,2,2,1], 14, 'weak'),
 'wildcard-c1': ([2,1,1,1,2,2,1], 14, 'weak'), 'quadrant-c1': ([1,1,1,1,2,2,2], 13, 'cut'),
 'quadrant-c2': ([1,1,1,1,2,2,1], 12, 'weak'), 'face-c3': ([1,1,1,1,2,1,1], 11, 'weak'),
 'letter-c3': ([1,1,1,1,2,1,1], 11, 'weak'), 'letter-c2': ([2,2,0,1,2,2,2], None, 'cut'),
 'wildcard-c3': ([2,2,0,1,2,2,1], None, 'cut'),
}
RANK = list(SCORES)
TEAMS = ['wink', 'face', 'letter', 'wildcard', 'quadrant']
FIN = ['wink-c1', 'letter-c1', 'wildcard-c2']
FINFILE = {'wink-c1': 'Namig', 'letter-c1': 'Kutnjak-B', 'wildcard-c2': 'Naljepnica'}

def esc(s): return s.replace('&', '&amp;').replace('<', '&lt;').replace('>', '&gt;')

def raw(cid, kind):
    t, c = cid.split('-')
    s = open(f'{SRC}/{t}/{c}-{kind}.svg').read()
    s = re.sub(r'\s+id="[^"]*"', '', s)
    s = re.sub(r'<!--.*?-->', '', s, flags=re.S)
    m = re.search(r'<svg[^>]*>(.*)</svg>', s, re.S)
    vb = re.search(r'viewBox="([^"]*)"', s).group(1)
    return m.group(1).strip(), vb

def svg(inner, vb, w, h=None, label=None, extra=''):
    a = f'role="img" aria-label="{esc(label)}"' if label else 'aria-hidden="true"'
    return f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="{vb}" width="{w}" height="{h or w}" {a} style="display: block{extra}">{inner}</svg>'

def masked(cid, s, label=None):
    inner, _ = raw(cid, 'icon')
    return f'<div style="width: {s}px; height: {s}px; border-radius: 50%; overflow: hidden; flex: none">{svg(inner, "18 18 72 72", s, label=label)}</div>'

def square(cid, s, radius=0.2, label=None):
    inner, _ = raw(cid, 'icon')
    return f'<div style="width: {s}px; height: {s}px; border-radius: {int(s*radius)}px; overflow: hidden; flex: none">{svg(inner, "0 0 108 108", s, label=label)}</div>'

def monoinner(cid, fg):
    inner, _ = raw(cid, 'mono')
    return inner.replace('fill="#000"', f'fill="{fg}"').replace('stroke="#000"', f'stroke="{fg}"')

def themed(cid, s, bg='#D3E4FD', fg='#0B3D78'):
    return f'<div style="width: {s}px; height: {s}px; border-radius: 50%; overflow: hidden; background: {bg}; flex: none">{svg(monoinner(cid, fg), "18 18 72 72", s)}</div>'

def lockup(cid, h, reverse=False):
    inner, vb = raw(cid, 'lockup')
    if reverse:
        i = inner.index('<text')
        tail = inner[i:].replace(f'fill="{BLUE}"', 'fill="#FFFFFF"').replace(f'fill="{DARK}"', 'fill="#FFFFFF"').replace(f'stroke="{DARK}"', 'stroke="#FFFFFF"')
        inner = inner[:i] + tail
    x, y, w, hh = map(float, vb.split())
    return svg(inner, vb, round(h * w / hh), h)

def page(title, body, props='{}', logic='return {};', lang='hr'):
    return f'''<!doctype html>
<html lang="{lang}">
<head>
<meta charset="utf-8">
<title>{esc(title)}</title>
<script src="./support.js"></script>
</head>
<body>
<x-dc>
<helmet>
<link rel="preconnect" href="https://fonts.googleapis.com">
<link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Nunito:wght@400;600;700;800;900&amp;display=swap">
<style>
body{{margin:0;font-family:Nunito,system-ui,sans-serif;color:{INK}}}
a{{color:{BLUE}}}a:hover{{color:{DARK}}}
</style>
</helmet>
{body}
</x-dc>
<script type="text/x-dc" data-dc-script data-props='{props}'>
class Component extends DCLogic {{
renderVals() {{
{logic}
}}
}}
</script>
</body>
</html>
'''

def badge(v):
    bg, fg = {'keep': (BLUE, '#FFFFFF'), 'weak': (YEL, INK), 'cut': ('#3B4552', '#FFFFFF')}[v]
    return f'<span style="display: inline-block; padding: 4px 12px; border-radius: 999px; background: {bg}; color: {fg}; font-size: 14px; font-weight: 800">{esc(C["verdict"][v])}</span>'

def chips(sc):
    out = []
    for i, v in enumerate(sc):
        bg = {2: BLUE, 1: '#CFE0F5', 0: '#FFFFFF'}[v]; fg = {2: '#FFFFFF', 1: INK, 0: INK}[v]
        bd = '2px solid #3B4552' if v == 0 else f'2px solid {bg}'
        dbl = '×2' if i in (0, 2, 3) else ''
        out.append(f'<div title="{esc(C["tests"][i])}" style="width: 44px; height: 44px; box-sizing: border-box; border-radius: 10px; border: {bd}; background: {bg}; color: {fg}; display: flex; flex-direction: column; align-items: center; justify-content: center; line-height: 1"><span style="font-size: 10px; font-weight: 700; opacity: 0.85">{i+1}{dbl}</span><span style="font-size: 18px; font-weight: 900">{v}</span></div>')
    return f'<div style="display: flex; gap: 6px">{"".join(out)}</div>'

def scoretxt(cid):
    sc, tot, v = SCORES[cid]
    return f'{tot}/20' if tot is not None else '—'

def cap(t): return f'<div style="font-size: 13px; font-weight: 700; color: {MUTED}; margin-top: 8px">{esc(t)}</div>'

# ---------------------------------------------------------------- all candidates
def concept_card(cid):
    name, line, note = C['concepts'][cid]
    sc, tot, v = SCORES[cid]
    u = C['ui']
    sizes = f'''<div style="display: flex; flex-direction: column">
<div style="display: flex; align-items: flex-end; gap: 20px">{masked(cid, 160, f"{name}, ikona")}{masked(cid, 48)}{masked(cid, 24)}</div>{cap(f"{u['large']} · 48 · 24 px, {u['realSize']}")}</div>'''
    mono = f'''<div style="display: flex; flex-direction: column">
<div style="display: flex; align-items: flex-end; gap: 16px; padding: 16px; border-radius: 16px; background: #EEF2F6">{themed(cid, 96)}{themed(cid, 48)}{themed(cid, 24)}</div>{cap(u['mono'])}</div>'''
    sw = []
    for lab, bg in [(u['onWhite'], '#FFFFFF'), (u['onSky'], f'linear-gradient(#FFFFFF, {SKY})'), (u['onBlue'], BLUE)]:
        sw.append(f'''<div style="display: flex; flex-direction: column"><div style="width: 128px; height: 128px; box-sizing: border-box; border-radius: 16px; border: 1px solid #D5DEE8; background: {bg}; display: flex; align-items: center; justify-content: center; gap: 12px">{masked(cid, 64)}{masked(cid, 24)}</div>{cap(lab)}</div>''')
    bgs = f'<div style="display: flex; gap: 12px">{"".join(sw)}</div>'
    dim = ' opacity: 0.72;' if v == 'cut' else ''
    return f'''<div style="box-sizing: border-box; border-radius: 24px; background: #FFFFFF; border: 1px solid #D5DEE8; padding: 28px 32px; display: flex; flex-direction: column; gap: 22px">
<div style="display: flex; align-items: center; justify-content: space-between; gap: 24px">
<div style="display: flex; align-items: center; gap: 14px"><span style="font-size: 14px; font-weight: 800; color: {MUTED}">{cid.replace("-", " ")}</span><h3 style="margin: 0; font-size: 30px; font-weight: 900">{esc(name)}</h3>{badge(v)}</div>
<div style="display: flex; align-items: center; gap: 20px">{chips(sc)}<div style="font-size: 34px; font-weight: 900; color: {BLUE}; min-width: 92px; text-align: right">{scoretxt(cid)}</div></div>
</div>
<div style="display: flex; align-items: flex-start; gap: 48px;{dim}">{sizes}{mono}{bgs}</div>
<div style="display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 32px">
<div><div style="font-size: 13px; font-weight: 800; color: {MUTED}; text-transform: uppercase; letter-spacing: 0.06em">{esc(u['teamLine'])}</div><p style="margin: 6px 0 0; font-size: 18px; font-weight: 700; line-height: 1.4">{esc(line)}</p></div>
<div><div style="font-size: 13px; font-weight: 800; color: {MUTED}; text-transform: uppercase; letter-spacing: 0.06em">{esc(u['ourNote'])}</div><p style="margin: 6px 0 0; font-size: 18px; line-height: 1.4">{esc(note)}</p></div>
</div>
</div>'''

TEAM_H = 1660
def team_board(t):
    tn, tl = C['teams'][t]
    cards = ''.join(concept_card(f'{t}-c{i}') for i in (1, 2, 3))
    body = f'''<div style="width: 1440px; height: {TEAM_H}px; box-sizing: border-box; padding: 56px 64px; background: #F4F7FA; display: flex; flex-direction: column; gap: 24px">
<div><h1 style="margin: 0; font-size: 48px; font-weight: 900; color: {BLUE}">{esc(tn)}</h1><p style="margin: 6px 0 0; font-size: 22px; font-weight: 700; color: {MUTED}">{esc(tl)}</p></div>
{cards}
</div>'''
    return page(tn, body, props=json.dumps({"$preview": {"width": 1440, "height": TEAM_H}}))

MAIN_H = 1820
def all_main():
    u = C['ui']
    legend = ''.join(f'<li style="margin: 0 0 6px"><b>{i+1}.</b> {esc(t)}{" <b>(×2)</b>" if i in (0, 2, 3) else ""}</li>' for i, t in enumerate(C['tests']))
    rows = []
    for n, cid in enumerate(RANK):
        t = cid.split('-')[0]
        name = C['concepts'][cid][0]
        sc, tot, v = SCORES[cid]
        rows.append(f'''<div style="display: grid; grid-template-columns: 40px 64px 1fr 200px 380px 90px 110px; align-items: center; gap: 16px; padding: 10px 16px; border-radius: 14px; background: {'#FFFFFF' if n % 2 == 0 else '#F4F7FA'}">
<div style="font-size: 18px; font-weight: 900; color: {MUTED}">{n+1}.</div>{masked(cid, 48)}
<div style="font-size: 22px; font-weight: 900">{esc(name)} <span style="font-size: 14px; font-weight: 700; color: {MUTED}">{cid.replace("-", " ")}</span></div>
<div style="font-size: 16px; font-weight: 700; color: {MUTED}">{esc(C["teams"][t][0])}</div>{chips(sc)}
<div style="font-size: 24px; font-weight: 900; color: {BLUE}">{scoretxt(cid)}</div><div>{badge(v)}</div></div>''')
    body = f'''<div style="width: 1440px; height: {MAIN_H}px; box-sizing: border-box; padding: 64px; background: #FFFFFF; display: flex; flex-direction: column; gap: 32px">
<div style="display: grid; grid-template-columns: minmax(0, 1.4fr) minmax(0, 1fr); gap: 64px">
<div><h1 style="margin: 0; font-size: 64px; font-weight: 900; color: {BLUE}; line-height: 1.05">{esc(u["allTitle"])}</h1>
<p style="margin: 20px 0 0; font-size: 20px; line-height: 1.5">{esc(u["allIntro"])}</p>
<p style="margin: 16px 0 0; font-size: 20px; font-weight: 800; line-height: 1.5">{esc(u["finalistsNext"])}</p></div>
<div style="border-radius: 20px; background: #F4F7FA; padding: 24px 28px"><h2 style="margin: 0 0 12px; font-size: 22px; font-weight: 900">Testovi (0–2 boda)</h2><ol style="margin: 0; padding: 0; list-style: none; font-size: 17px; line-height: 1.4">{legend}</ol>
<div style="display: flex; gap: 10px; margin-top: 14px; flex-wrap: wrap">{badge("keep")}{badge("weak")}{badge("cut")}</div></div>
</div>
<div><h2 style="margin: 0 0 12px; font-size: 32px; font-weight: 900">{esc(u["ranking"])}</h2><div style="display: flex; flex-direction: column; gap: 4px">{"".join(rows)}</div></div>
</div>'''
    return page(u['allTitle'], body, props=json.dumps({"$preview": {"width": 1440, "height": MAIN_H}}))

def write(root, files):
    for p, s in files.items():
        fp = os.path.join(root, 'project', p); os.makedirs(os.path.dirname(fp), exist_ok=True); open(fp, 'w').write(s)

def canvas(title, boards, notes=None):
    return json.dumps({"v": 3, "createdOnFiles": {"v": 1, "at": datetime.datetime.now(datetime.timezone.utc).strftime('%Y-%m-%dT%H:%M:%SZ')},
        "title": title, "launch": {"view": "canvas"}, "pages": [], "boards": boards, "order": list(boards),
        "notes": notes or {}, "designSystems": []}, ensure_ascii=False, indent=1)

def build_all():
    files = {'Main.dc.html': all_main()}
    boards = {'Main.dc.html': {"x": 0, "y": 0, "w": 1440, "h": MAIN_H, "title": "Pregled i poredak"}}
    for i, t in enumerate(TEAMS):
        f = f'tim-{t}.dc.html'; files[f] = team_board(t)
        boards[f] = {"x": (i + 1) * 1520, "y": 0, "w": 1440, "h": TEAM_H, "title": C['teams'][t][0]}
    files['canvas.json'] = canvas(C['ui']['allTitle'], boards)
    write(f'{OUT}/all', files)

if __name__ == '__main__':
    build_all()
    if 'fin' in sys.argv:
        import fin; fin.build()
