import json
from gen import *

F = C['finals']
STAND = ['#FF6B2C', '#7C4DFF', '#00A884', '#FFB300', '#E91E63', '#00ACC1', '#3D5AFE', '#7CB342',
         '#FF7043', '#8E24AA', '#43A047', '#F4511E', '#1E88E5', '#00897B', '#6D4C41', '#546E7A', '#5E35B1']
SHAPES = ['<circle cx="12" cy="12" r="7" fill="{c}"/>', '<path d="M12 4l8 15H4z" fill="{c}"/>',
          '<rect x="5" y="5" width="14" height="14" rx="3" fill="{c}"/>', '<path d="M12 3l2.6 6 6.4.6-4.9 4.3 1.5 6.3L12 17l-5.6 3.2 1.5-6.3L3 9.6l6.4-.6z" fill="{c}"/>',
          '<path d="M12 3l9 9-9 9-9-9z" fill="{c}"/>', '<path d="M13 2L5 13h6l-1 9 8-11h-6z" fill="{c}"/>',
          '<circle cx="12" cy="12" r="7" fill="none" stroke="{c}" stroke-width="4"/>', '<path d="M4 18h16v-3H4zM4 11h16V8H4z" fill="{c}"/>']

def stand(i, s, themed=False):
    bg, fg = ('#D3E4FD', '#0B3D78') if themed else (STAND[i % len(STAND)], '#FFFFFF')
    g = SHAPES[i % len(SHAPES)].format(c=fg)
    return f'<div style="width: {s}px; height: {s}px; border-radius: 50%; background: {bg}; display: flex; align-items: center; justify-content: center; flex: none"><svg viewBox="0 0 24 24" width="{int(s*0.55)}" height="{int(s*0.55)}" aria-hidden="true">{g}</svg></div>'

def cell(icon, label, order=None):
    o = f' order: {order};' if order else ''
    return f'<div style="display: flex; flex-direction: column; align-items: center; gap: 6px;{o}">{icon}<span style="font-size: 12px; font-weight: 600; color: #FFFFFF">{esc(label)}</span></div>'

def phone(cid, tint=False, wall='#22313F'):
    names = F['standins']
    cells = []
    for i in range(19):
        if i == 6:
            ic = themed(cid, 56) if tint else masked(cid, 56)
            cells.append(cell(ic, 'Brushy'))
        cells.append(cell(stand(i, 56, tint), names[i % len(names)]))
    cells = cells[:20]
    grid = ''.join(cells)
    if tint: grid = grid.replace('color: #FFFFFF', 'color: #14273D')
    return f'''<div style="width: 390px; height: 844px; box-sizing: border-box; border-radius: 48px; border: 12px solid #0E141B; background: {wall}; padding: 72px 18px 24px; display: flex; flex-direction: column; justify-content: space-between; flex: none">
<div style="display: grid; grid-template-columns: repeat(4, minmax(0, 1fr)); row-gap: 26px">{grid}</div>
<div style="height: 6px; width: 120px; border-radius: 3px; background: {'#14273D' if tint else '#FFFFFF'}; opacity: 0.5; align-self: center"></div>
</div>'''

def h2(t, note=None):
    n = f'<p style="margin: 6px 0 0; font-size: 18px; color: {MUTED}; line-height: 1.45">{esc(note)}</p>' if note else ''
    return f'<div><h2 style="margin: 0; font-size: 34px; font-weight: 900">{esc(t)}</h2>{n}</div>'

def label(t): return f'<div style="font-size: 14px; font-weight: 800; color: {MUTED}; text-transform: uppercase; letter-spacing: 0.06em">{esc(t)}</div>'

def shirt(fill, inner):
    path = 'M90 20 L130 20 Q150 44 170 20 L210 20 L270 60 L246 112 L216 98 L216 280 L84 280 L84 98 L54 112 L30 60 Z'
    return f'<div style="position: relative; width: 260px; height: 260px"><svg viewBox="0 0 300 300" width="260" height="260" aria-hidden="true" style="position: absolute; left: 0; top: 0"><path d="{path}" fill="{fill}" stroke="#C9D3DE" stroke-width="2" stroke-linejoin="round"/></svg><div style="position: absolute; left: 99px; top: 72px">{inner}</div></div>'

FIN_H = 4000
def fin_board(cid):
    f = C['finalists'][cid]
    sc, tot, v = SCORES[cid]
    why = ''.join(f'<li style="margin: 0 0 12px">{esc(w)}</li>' for w in f['why'])
    hero = f'''<div style="display: grid; grid-template-columns: 512px minmax(0, 1fr); gap: 64px; align-items: start">
<div style="display: flex; flex-direction: column">{square(cid, 512, 0.22, f"{f['name']}, ikona za Google Play")}{cap("512 px · Google Play")}</div>
<div style="display: flex; flex-direction: column; gap: 20px">
<div style="font-size: 18px; font-weight: 800; color: {MUTED}">{esc(f["team"])} · {cid.replace("-", " ")} · {tot}/20</div>
<h1 style="margin: 0; font-size: 80px; font-weight: 900; color: {BLUE}; line-height: 1">{esc(f["name"])}</h1>
<div>{label(F["why"])}<ul style="margin: 12px 0 0; padding-left: 22px; font-size: 20px; line-height: 1.45">{why}</ul></div>
<div style="border-radius: 18px; background: #FFF4CC; padding: 18px 22px">{label(F["risk"])}<p style="margin: 8px 0 0; font-size: 18px; line-height: 1.45">{esc(f["risk"])}</p></div>
</div></div>'''
    sizes = f'''<div style="display: flex; flex-direction: column; gap: 24px">{h2(F["sizes"], F["sizesNote"])}
<div style="display: flex; gap: 32px; align-items: stretch">
<div style="display: flex; align-items: flex-end; gap: 40px; padding: 32px; border-radius: 24px; background: #FFFFFF; border: 1px solid #D5DEE8">
<div>{masked(cid, 192)}{cap("192 px")}</div><div>{masked(cid, 48)}{cap("48 px")}</div><div>{masked(cid, 24)}{cap("24 px")}</div></div>
<div style="display: flex; align-items: flex-end; gap: 40px; padding: 32px; border-radius: 24px; background: {BLUE}">
<div>{masked(cid, 192)}</div><div>{masked(cid, 48)}</div><div>{masked(cid, 24)}</div></div>
</div></div>'''
    phones = f'''<div style="display: flex; gap: 48px; align-items: flex-start">
<div style="display: flex; flex-direction: column; gap: 16px">{h2(F["home"], F["homeNote"])}{phone(cid)}</div>
<div style="display: flex; flex-direction: column; gap: 16px">{h2(F["themed"], F["themedNote"])}{phone(cid, tint=True, wall="#EEF2F8")}</div>
<div style="display: flex; flex-direction: column; gap: 20px; padding-top: 120px">
{label(F["themed"])}<div style="display: flex; align-items: flex-end; gap: 24px; padding: 28px; border-radius: 24px; background: #EEF2F8">{themed(cid, 160)}{themed(cid, 48)}{themed(cid, 24)}</div>
<div style="display: flex; align-items: flex-end; gap: 24px; padding: 28px; border-radius: 24px; background: #1B2330">{themed(cid, 160, "#2A3A52", "#CFE2FF")}{themed(cid, 48, "#2A3A52", "#CFE2FF")}{themed(cid, 24, "#2A3A52", "#CFE2FF")}</div>
</div></div>'''
    tag = f'<div style="font-size: 30px; font-weight: 800; margin-top: 10px">{esc(F["tagline"])}</div>'
    lockups = f'''<div style="display: flex; flex-direction: column; gap: 24px">{h2(F["lockups"], F["lockupNote"])}
<div style="display: grid; grid-template-columns: repeat(3, minmax(0, 1fr)); gap: 24px">
<div style="height: 300px; box-sizing: border-box; border-radius: 24px; border: 1px solid #D5DEE8; background: #FFFFFF; display: flex; align-items: center; justify-content: center; padding: 24px">{lockup(cid, 96)}</div>
<div style="height: 300px; box-sizing: border-box; border-radius: 24px; background: linear-gradient(#FFFFFF, {SKY}); display: flex; flex-direction: column; justify-content: center; padding: 24px 32px; color: {INK}">{lockup(cid, 96)}{tag}</div>
<div style="height: 300px; box-sizing: border-box; border-radius: 24px; background: {BLUE}; display: flex; flex-direction: column; justify-content: center; padding: 24px 32px; color: #FFFFFF">{lockup(cid, 96, reverse=True)}{tag}</div>
</div></div>'''
    tile = 'box-sizing: border-box; border-radius: 24px; background: #EAEFF4; padding: 24px; display: flex; flex-direction: column; gap: 16px'
    letter = lambda copy: f'''<div style="width: 100%; height: 380px; box-sizing: border-box; background: #FFFFFF; box-shadow: 0 2px 8px rgba(20,39,61,0.15); padding: 28px 30px; display: flex; flex-direction: column; gap: 14px;{' filter: grayscale(1) contrast(1.3);' if copy else ''}">
<div style="display: flex; justify-content: space-between; align-items: center">{lockup(cid, 44)}<span style="font-size: 11px; color: {MUTED}">{esc(F["letterPlace"])}</span></div>
<div style="font-size: 12px; font-weight: 700; color: {MUTED}">{esc(F["letterHead"])} · {esc(F["tagline"])}</div>
<div style="height: 2px; background: {BLUE}"></div>
<p style="margin: 0; font-size: 13px; line-height: 1.55; color: {INK}">{esc(F["letterBody"])}</p></div>'''
    uses = f'''<div style="display: flex; flex-direction: column; gap: 24px">{h2(F["uses"])}
<div style="display: grid; grid-template-columns: repeat(3, minmax(0, 1fr)); gap: 24px">
<div style="{tile}">{label(F["sticker"])}<div style="height: 380px; display: flex; align-items: center; justify-content: center"><div style="padding: 12px; border-radius: 64px; background: #FFFFFF; box-shadow: 0 6px 16px rgba(20,39,61,0.18); transform: rotate(-6deg)">{square(cid, 220, 0.24)}</div></div></div>
<div style="{tile}">{label(F["letter"])}{letter(False)}</div>
<div style="{tile}">{label(F["letterCopy"])}{letter(True)}</div>
</div>
<div style="display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 24px">
<div style="{tile}">{label(F["avatar"])}<div style="height: 300px; display: flex; flex-direction: column; justify-content: center; gap: 28px; background: #FFFFFF; border-radius: 18px; padding: 28px">
<div style="display: flex; align-items: center; gap: 24px">{masked(cid, 120)}<div><div style="font-size: 26px; font-weight: 900">Brushy</div><div style="font-size: 16px; color: {MUTED}; margin-top: 4px; max-width: 360px; line-height: 1.4">{esc(F["avatarBio"])}</div></div></div>
<div style="display: flex; align-items: center; gap: 12px">{masked(cid, 40)}<div style="font-size: 15px"><b>Brushy</b> <span style="color: {MUTED}">{esc(F["tagline"])}</span></div></div></div></div>
<div style="{tile}">{label(F["shirt"])}<div style="height: 300px; display: flex; justify-content: center; gap: 24px">
{shirt("#FFFFFF", square(cid, 62, 0.24))}{shirt(BLUE, svg(monoinner(cid, "#FFFFFF"), "18 18 72 72", 62))}</div></div>
</div></div>'''
    body = f'''<div style="width: 1440px; height: {FIN_H}px; box-sizing: border-box; padding: 80px; background: #F4F7FA; display: flex; flex-direction: column; gap: 72px">
{hero}{sizes}{phones}{lockups}{uses}
</div>'''
    return page(f'{F["title"]}: {f["name"]}', body, props=json.dumps({"$preview": {"width": 1440, "height": FIN_H}}))

COVER_H = 980
def cover():
    cards = ''.join(f'''<div style="display: flex; flex-direction: column; align-items: center; gap: 18px; padding: 36px; border-radius: 28px; background: #FFFFFF">{masked(c, 220, C["finalists"][c]["name"])}
<div style="font-size: 34px; font-weight: 900; color: {BLUE}">{esc(C["finalists"][c]["name"])}</div><div style="font-size: 17px; font-weight: 700; color: {MUTED}">{esc(C["finalists"][c]["team"])} · {SCORES[c][1]}/20</div></div>''' for c in FIN)
    body = f'''<div style="width: 1440px; height: {COVER_H}px; box-sizing: border-box; padding: 80px; background: linear-gradient(#FFFFFF, {SKY}); display: flex; flex-direction: column; gap: 40px">
<h1 style="margin: 0; font-size: 80px; font-weight: 900; color: {BLUE}; line-height: 1">{esc(F["title"])}</h1>
<p style="margin: 0; font-size: 24px; line-height: 1.5; max-width: 1000px">{esc(F["intro"])}</p>
<div style="display: grid; grid-template-columns: repeat(3, minmax(0, 1fr)); gap: 32px">{cards}</div>
<p style="margin: 0; font-size: 22px; font-weight: 800; line-height: 1.5; max-width: 1100px">{esc(F["howTo"])}</p>
</div>'''
    return page(F['title'], body, props=json.dumps({"$preview": {"width": 1440, "height": COVER_H}}))

def test_screen():
    names = F['standins']
    cells = [cell(stand(i, 56), names[i], f'{{{{ ord.s{i} }}}}') for i in range(17)]
    for k, c in zip('ABC', FIN):
        cells.append(cell(masked(c, 56), k, f'{{{{ ord.{k} }}}}'))
    body = f'''<div style="width: 390px; height: 844px; box-sizing: border-box; background: #22313F; padding: 64px 18px 28px; display: flex; flex-direction: column; justify-content: space-between">
<div style="display: grid; grid-template-columns: repeat(4, minmax(0, 1fr)); row-gap: 28px">{"".join(cells)}</div>
<button type="button" onClick="{{{{ shuffle }}}}" style="align-self: center; min-height: 44px; padding: 10px 28px; border-radius: 999px; border: 2px solid #FFFFFF; background: transparent; color: #FFFFFF; font-family: Nunito, sans-serif; font-size: 16px; font-weight: 800; cursor: pointer">{esc(C["test"]["shuffle"])}</button>
</div>'''
    logic = '''const pos = (this.state && this.state.pos) || [5, 9, 14];
const ord = {};
let k = 0;
for (let i = 0; i < 20; i++) {
  const j = pos.indexOf(i);
  if (j >= 0) ord['ABC'[j]] = i + 1; else { ord['s' + k] = i + 1; k++; }
}
const shuffle = () => {
  const all = Array.from({ length: 20 }, (_, i) => i);
  for (let i = all.length - 1; i > 0; i--) { const r = Math.floor(Math.random() * (i + 1)); [all[i], all[r]] = [all[r], all[i]]; }
  this.setState({ pos: all.slice(0, 3) });
};
return { ord, shuffle };'''
    return page(C['test']['screen'], body, props=json.dumps({"$preview": {"width": 390, "height": 844}}), logic=logic)

GUIDE_H = 1400
def test_guide():
    T = C['test']
    rules = ''.join(f'<li style="margin: 0 0 8px">{esc(r)}</li>' for r in T['rules'])
    qs = ''.join(f'<li style="margin: 0 0 12px">{esc(q)}</li>' for q in T['questions'])
    th = 'padding: 10px 12px; text-align: left; font-size: 14px; font-weight: 800; border-bottom: 2px solid #14273D'
    td = 'padding: 0 12px; height: 44px; border-bottom: 1px solid #D5DEE8'
    head = ''.join(f'<th style="{th}">{h}</th>' for h in ['Dijete, dob', '1.', '2. A', '2. B', '2. C', '3. i zašto', '4.', '5. crtež'])
    rows = ''.join('<tr>' + ''.join(f'<td style="{td}"></td>' for _ in range(8)) + '</tr>' for _ in range(6))
    body = f'''<div style="width: 1440px; height: {GUIDE_H}px; box-sizing: border-box; padding: 80px; background: #FFFFFF; display: flex; flex-direction: column; gap: 36px">
<div><h1 style="margin: 0; font-size: 64px; font-weight: 900; color: {BLUE}">{esc(T["title"])}</h1>
<p style="margin: 14px 0 0; font-size: 24px; font-weight: 700; line-height: 1.45; max-width: 1100px">{esc(T["lead"])}</p></div>
<div style="display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 48px">
<div style="display: flex; flex-direction: column; gap: 16px"><p style="margin: 0; font-size: 19px; line-height: 1.5">{esc(T["need"])}</p>
<ul style="margin: 0; padding-left: 22px; font-size: 19px; line-height: 1.5">{rules}</ul>
<div style="border-radius: 18px; background: #F4F7FA; padding: 20px 24px; font-size: 18px; line-height: 1.5">{esc(T["count"])}</div></div>
<div><h2 style="margin: 0 0 12px; font-size: 28px; font-weight: 900">Pitanja</h2><ol style="margin: 0; padding-left: 26px; font-size: 21px; font-weight: 700; line-height: 1.45">{qs}</ol></div>
</div>
<table style="width: 100%; border-collapse: collapse; font-size: 15px"><thead><tr>{head}</tr></thead><tbody>{rows}</tbody></table>
</div>'''
    return page(T['title'], body, props=json.dumps({"$preview": {"width": 1440, "height": GUIDE_H}}))

def build():
    files = {'Main.dc.html': cover()}
    boards = {'Main.dc.html': {"x": 0, "y": 0, "w": 1440, "h": COVER_H, "title": "Naslovnica"}}
    x = 1520
    for c in FIN:
        p = f'finalist-{FINFILE[c].lower().replace("-", "")}.dc.html'
        files[p] = fin_board(c); boards[p] = {"x": x, "y": 0, "w": 1440, "h": FIN_H, "title": C['finalists'][c]['name']}; x += 1520
    files['test-upute.dc.html'] = test_guide()
    boards['test-upute.dc.html'] = {"x": x, "y": 0, "w": 1440, "h": GUIDE_H, "title": C['test']['title']}
    files['test-zaslon.dc.html'] = test_screen()
    boards['test-zaslon.dc.html'] = {"x": x + 1520, "y": 0, "w": 390, "h": 844, "title": C['test']['screen'], "is_interactive": True}
    files['canvas.json'] = canvas(F['title'], boards)
    write(f'{OUT}/fin', files)
