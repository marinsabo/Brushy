"""Brushy project dashboard: a local page built fresh from the repo on every load.

    python3 -I tools/dashboard.py            # serves http://127.0.0.1:8742 and opens the browser
    python3 -I tools/dashboard.py --no-open  # just serve

Nothing is stored here: tasks and ideas come from docs/OWNER_TASKS.md and docs/AFTER_V1.md, and ticking a
box in the page writes the tick back into that file. Recordings, tests, lint, the APK and git history are
read from the repo and its build output. Only listens on localhost.
"""

import html
import json
import re
import subprocess
import sys
import time
import webbrowser
import xml.etree.ElementTree as ET
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
APP = ROOT / "app"
TASKS = "docs/OWNER_TASKS.md"
IDEAS = "docs/AFTER_V1.md"
TICKABLE = {TASKS, IDEAS}
SHOTS = APP / "build/outputs/roborazzi"
# Main screens to show, in app order: (screenshot name, caption).
SCREENS = [
    ("FeatureAScreenshotTest.welcome", "Welcome"),
    ("FeatureAScreenshotTest.dashboard", "Dom"),
    ("TimerScreenshotTest.readyChecklist", "Ready check"),
    ("TimerScreenshotTest.timerRunningQuadrant1", "Timer"),
    ("StreakScreenshotTest.bravoMorning", "BRAVO"),
    ("QuizLabScreenshotTest.quizMap", "Quiz map"),
    ("QuizLabScreenshotTest.quizQuestion", "Quiz question"),
    ("QuizLabScreenshotTest.labResultApple", "Laboratorij"),
    ("ShopScreenshotTest.", "Shop"),
    ("MojBrushyScreenshotTest.", "Moj Brushy"),
    ("StreakScreenshotTest.streakBroken", "Streak broken"),
    ("ParentScreenshotTest.", "Parent panel"),
]
CHECKBOX = re.compile(r"^- \[([ xX])\] (.*)$")
DRAFT = "[draft] "  # a detail line the owner wrote roughly; Claude rewrites it into structured details


# ---------- reading the repo ----------

def ago(ts: float | None) -> str:
    if ts is None:
        return "never"
    s = time.time() - ts
    for unit, size in (("day", 86400), ("hour", 3600), ("minute", 60)):
        if s >= size:
            n = int(s // size)
            return f"{n} {unit}{'s' if n != 1 else ''} ago"
    return "just now"


def checklist(rel: str) -> list[dict]:
    """Top-level `- [ ]` items with their section and any indented lines under them."""
    items, section, current = [], "", None
    for i, line in enumerate((ROOT / rel).read_text(encoding="utf-8").splitlines()):
        if line.startswith("## "):
            section, current = line[3:].strip(), None
            continue
        m = CHECKBOX.match(line)
        if m:
            current = {"file": rel, "line": i, "checked": m.group(1) != " ", "text": m.group(2),
                       "section": section, "details": []}
            items.append(current)
        elif current is not None and line.startswith("  ") and line.strip():
            current["details"].append(line.strip().lstrip("- ").strip())
        elif not line.strip():
            continue
        else:
            current = None
    return items


def recordings() -> tuple[list[str], set[str]]:
    script = (ROOT / "docs/content/audio/VOICE_SCRIPT.md").read_text(encoding="utf-8")
    names = list(dict.fromkeys(re.findall(r"^\| `(brushy_voice_[a-z_]+)\.ogg`", script, re.M)))
    have = {p.stem for p in (APP / "src/main/res/raw").glob("brushy_voice_*") if p.suffix in {".ogg", ".wav"}}
    return names, have


def tests() -> dict | None:
    files = list((APP / "build/test-results/testDebugUnitTest").glob("*.xml"))
    if not files:
        return None
    total = failed = skipped = 0
    for f in files:
        r = ET.parse(f).getroot()
        total += int(r.get("tests", 0))
        failed += int(r.get("failures", 0)) + int(r.get("errors", 0))
        skipped += int(r.get("skipped", 0))
    return {"total": total, "failed": failed, "skipped": skipped, "at": max(f.stat().st_mtime for f in files)}


def lint() -> dict | None:
    f = APP / "build/reports/lint-results-debug.txt"
    if not f.exists():
        return None
    m = re.search(r"(\d+) errors?, (\d+) warnings?", f.read_text(encoding="utf-8", errors="replace"))
    return {"errors": int(m.group(1)), "warnings": int(m.group(2)), "at": f.stat().st_mtime} if m else None


def apk() -> dict | None:
    f = APP / "build/outputs/apk/release/app-release.apk"
    return {"mb": f.stat().st_size / 1e6, "at": f.stat().st_mtime} if f.exists() else None


def version() -> dict:
    gradle = (APP / "build.gradle.kts").read_text(encoding="utf-8")
    get = lambda key: (re.search(rf'{key} = "?([^"\n]+)"?', gradle) or [None, "?"])[1]
    return {"name": get("versionName"), "code": get("versionCode"), "target": get("targetSdk")}


def git(*args: str) -> str:
    return subprocess.run(["git", *args], cwd=ROOT, capture_output=True, text=True).stdout


def content() -> list[tuple[str, int]]:
    read = lambda name: json.loads((APP / f"src/main/assets/content/{name}.json").read_text(encoding="utf-8"))
    chapters = read("quiz")["chapters"]
    shop = (APP / "src/main/java/hr/brushy/app/domain/mascot/Cosmetics.kt").read_text(encoding="utf-8")
    return [
        ("Quiz chapters", len(chapters)),
        ("Quiz levels", sum(len(c["levels"]) for c in chapters)),
        ("Quiz questions", sum(len(l["questions"]) for c in chapters for l in c["levels"])),
        ("Foods in Laboratorij", len(read("foods")["foods"])),
        ("Tooth facts", len(read("facts")["facts"])),
        ("Shop items", shop.count("CosmeticItem(")),
    ]


def screens() -> list[tuple[str, str]]:
    found = sorted(p.name for p in SHOTS.glob("hr.brushy.app.ui.*.png")) if SHOTS.exists() else []
    out = []
    for prefix, caption in SCREENS:
        match = next((n for n in found if n.startswith(f"hr.brushy.app.ui.{prefix}")), None)
        if match:
            out.append((match, caption))
    return out


# ---------- rendering ----------
# One tab at a time: Now (what to do next), Tasks, After v1, Decisions, App. Rows are one short line;
# anything longer sits in a row's expandable details.

NEXT_UP = 5
FOCUS = "Internal test"  # the milestone shown on Now
LATER = "Before Play (later)"  # kept out of Now and folded away in Tasks
WAITING = "Waiting on others"


def inline(text: str) -> str:
    t = html.escape(text)
    t = re.sub(r"\*\*(.+?)\*\*", r"<b>\1</b>", t)
    t = re.sub(r"`(.+?)`", r"<code>\1</code>", t)
    t = re.sub(r"(?<!\w)\*(.+?)\*(?!\w)", r"<i>\1</i>", t)
    t = re.sub(r"\[(.+?)\]\((.+?)\)", r"\1", t)
    return t


def who(text: str) -> tuple[str, str]:
    m = re.search(r" — \*(.+?)\*$", text)
    return (text[: m.start()], m.group(1)) if m else (text, "")


def owner_kind(owner: str) -> str:
    o = owner.lower()
    return "you" if o == "you" else "claude" if o == "claude" else "others"


def headline(text: str) -> tuple[str, str]:
    """An idea's short title (its bold part) and the rest of the line."""
    m = re.match(r"\*\*(.+?)\*\*:?\s*(.*)$", text)
    if m:
        return m.group(1).rstrip(":"), m.group(2)
    return text.rstrip(".,"), ""


def row(it: dict, title: str, extra: list[str], badge: str = "", kind: str = "", place: str = "") -> str:
    data = html.escape(json.dumps({k: it[k] for k in ("file", "line", "text")}), quote=True)
    details = [d for d in extra if d and not d.startswith(DRAFT)]
    drafts = [d[len(DRAFT):] for d in extra if d.startswith(DRAFT)]
    body = "<div class='more'>"
    if details:
        body += "<ul>" + "".join(f"<li>{inline(d)}</li>" for d in details) + "</ul>"
    if drafts:
        body += ("<div class='draft'><div class='draft-h'>Your description · Claude will structure it</div>"
                 + "".join(f"<p>{html.escape(d)}</p>" for d in drafts) + "</div>")
    body += ("<div class='actions'><button class='act' data-open='describe'>✎ Describe</button>"
             "<button class='act danger' data-open='remove'>Remove…</button></div>"
             "<form class='sub describe'><textarea name='text' rows='3' maxlength='2000' required placeholder="
             "'Write it roughly: what, why, ideas, open questions. Claude turns it into clear, structured details.'></textarea>"
             "<div><button>Save</button><button type='button' class='cancel'>Cancel</button></div></form>"
             "<form class='sub remove'><textarea name='text' rows='2' maxlength='500' required placeholder="
             "'Why are you removing it?'></textarea>"
             "<div><button class='danger'>Remove</button><button type='button' class='cancel'>Cancel</button></div></form></div>")
    place_html = f"<span class='place'>{html.escape(place)}</span>" if place else ""
    badge_html = f"<span class='badge b-{kind}'>{html.escape(badge)}</span>" if badge else ""
    draft_badge = "<span class='badge b-draft'>draft</span>" if drafts else ""
    caret = "<button class='caret' aria-label='Details'>›</button>"
    badge_html = draft_badge + badge_html
    return (f"<li class='row{' done' if it['checked'] else ''}' data-kind='{kind}' data-item=\"{data}\">"
            f"<div class='line'><input type='checkbox' data-item=\"{data}\"{' checked' if it['checked'] else ''}>"
            f"<span class='title'>{inline(title)}</span>{place_html}{badge_html}{caret}</div>{body}</li>")


def task_row(it: dict, place: str = "") -> str:
    title, owner = who(it["text"])
    return row(it, title, it["details"], owner, owner_kind(owner), place)


def idea_row(it: dict) -> str:
    title, rest = headline(it["text"])
    title = title.rstrip(".,")
    size = next((m.group(1) for d in [rest, *it["details"]] if (m := re.search(r"Size: about ([^.]+?)(?: of code)?\.", d))), "")
    return row(it, title, [rest, *it["details"]], size, "size")


WHO = ["you", "Claude", "dentist", "partner", "lawyer", "choir / ZAMP"]


def add_form(rel: str, section: str, kind: str) -> str:
    """A one-line "add" field at the bottom of a card; details and owner appear once you start typing."""
    who = ""
    if kind == "task":
        default = "" if section == WAITING else "you"
        who = (f"<input name='who' list='who-list' placeholder='Who' value='{default}' maxlength='40' required>")
    note = "Description, rough is fine (optional): Claude will structure it"
    return (f"<form class='add' data-file='{html.escape(rel)}' data-section=\"{html.escape(section, quote=True)}\" data-kind='{kind}'>"
            f"<input name='title' placeholder='+ Add {'an idea' if kind == 'idea' else 'a task'}' maxlength='200' required autocomplete='off'>"
            f"<div class='extra'><textarea name='note' rows='2' placeholder='{note}' maxlength='2000'></textarea>{who}"
            f"<button>Add</button></div></form>")


def ring(done: int, total: int, label: str, href: str) -> str:
    pct = round(100 * done / total) if total else 0
    return (f"<a class='tile' href='{href}'><div class='ring' style='--p:{pct}'><span>{pct}%</span></div>"
            f"<div><div class='tv'>{done}<small>/{total}</small></div><div class='tl'>{label}</div></div></a>")


def page() -> str:
    tasks, ideas = checklist(TASKS), checklist(IDEAS)
    names, have = recordings()
    t, l, a, v = tests(), lint(), apk(), version()
    dirty = [line for line in git("status", "--porcelain").splitlines() if line.strip()]
    log = [line.split("\x1f") for line in git("log", "-10", "--format=%h\x1f%cr\x1f%s").splitlines()]
    road = [i for i in tasks if i["section"] == FOCUS]
    waiting = [i for i in tasks if i["section"] == WAITING]
    rec_done = sum(n in have for n in names)

    # Now: the next few open tasks that are yours, in file order; "later" work stays out of the way.
    mine_open = [i for i in tasks if not i["checked"] and owner_kind(who(i["text"])[1]) == "you" and i["section"] not in (WAITING, LATER)]
    next_html = "".join(task_row(i, i["section"]) for i in mine_open[:NEXT_UP]) or "<li class='empty'>Nothing left for you. 🎉</li>"
    more_mine = len(mine_open) - NEXT_UP
    waiting_open = [i for i in waiting if not i["checked"]]

    pills = []
    if t:
        pills.append(("bad", f"{t['failed']} tests failing") if t["failed"] else ("ok", f"{t['total']} tests pass"))
    else:
        pills.append(("warn", "tests not run"))
    if l:
        pills.append(("bad" if l["errors"] else "ok", f"{l['errors']} lint errors"))
    if a:
        pills.append(("", f"APK {a['mb']:.1f} MB"))
    pills.append(("warn", f"{len(dirty)} uncommitted") if dirty else ("ok", "all committed"))
    pills_html = "".join(f"<span class='pill {c}'>{html.escape(x)}</span>" for c, x in pills)

    n_drafts = sum(any(d.startswith(DRAFT) for d in i["details"]) for i in tasks + ideas)
    drafts_note = (f"<div class='card slim'><h2>✎ {n_drafts} description{'s' if n_drafts != 1 else ''} for Claude</h2>"
                   f"<span class='hint'>Tell Claude “structure the drafts” to turn them into clear details.</span></div>") if n_drafts else ""
    now_tab = f"""
<div class='tiles'>{ring(sum(i['checked'] for i in road), len(road), FOCUS, '#tasks')}
{ring(rec_done, len(names), 'Voice lines recorded', '#tasks')}
<a class='tile' href='#tasks'><div class='big'>{len(waiting_open)}</div><div><div class='tv'>waiting</div><div class='tl'>on other people</div></div></a></div>
<div class='card'><h2>Next up for you</h2><ul class='rows'>{next_html}</ul>
{f"<a class='link' href='#tasks'>+ {more_mine} more in Tasks →</a>" if more_mine > 0 else ""}</div>
{drafts_note}
<div class='card slim'><h2>App</h2><div class='pills'>{pills_html}</div><a class='link' href='#app'>Details →</a></div>"""

    def task_group(section: str) -> str:
        rows = [i for i in tasks if i["section"] == section]
        done = sum(i["checked"] for i in rows)
        head = f"{html.escape(section)} <span class='count'>{done}/{len(rows)}</span>"
        body = f"<ul class='rows'>{''.join(task_row(i) for i in rows)}</ul>{add_form(TASKS, section, 'task')}"
        if section == LATER:
            return f"<details class='card later'><summary><h2>{head}</h2></summary>{body}</details>"
        return f"<div class='card'><h2>{head}</h2>{body}</div>"

    groups = {}
    for name in names:
        key = "Brushing · day" if "_day_" in name else "Brushing · evening" if "_evening_" in name \
            else "Tutorial" if "_tutorial_" in name else "Before and after"
        groups.setdefault(key, []).append(name)
    def chip(name: str) -> str:
        return f"<span class='chip{' have' if name in have else ''}'>{name.removeprefix('brushy_voice_')}</span>"

    rec_rows = "".join(
        f"<div class='recrow'><span class='recname'>{g}</span><span class='count'>{sum(n in have for n in ns)}/{len(ns)}</span>"
        f"<span class='chips'>{''.join(chip(n) for n in ns)}</span></div>"
        for g, ns in groups.items())
    tasks_tab = f"""
<div class='toolbar'><div class='seg' data-filter>
<button data-f='all' class='on'>All</button><button data-f='you'>Mine</button><button data-f='others'>Others</button><button data-f='claude'>Claude</button></div>
<label class='toggle'><input type='checkbox' data-showdone> Show done</label></div>
{''.join(task_group(s) for s in sorted(dict.fromkeys(i['section'] for i in tasks), key=lambda x: x == LATER))}
<div class='card'><h2>Voice recordings <span class='count'>{rec_done}/{len(names)}</span></h2>
<p class='hint'>Counted from the files in the app. Import: <code>python3 -I docs/content/audio/import_voice.py &lt;folder&gt;</code></p>
<details><summary>Show all {len(names)} lines</summary>{rec_rows}</details></div>"""

    idea_sections = list(dict.fromkeys(i["section"] for i in ideas))
    ideas_tab = "<div class='toolbar'><span class='hint'>Click a row to see details. Tick when it ships.</span>" \
        "<label class='toggle'><input type='checkbox' data-showdone> Show done</label></div>" + "".join(
        f"<div class='card'><h2>{html.escape(re.sub(r'\s*\(.*\)$', '', s))} <span class='count'>{sum(i['section'] == s for i in ideas)}</span></h2>"
        f"<ul class='rows'>{''.join(idea_row(i) for i in ideas if i['section'] == s)}</ul>{add_form(IDEAS, s, 'idea')}</div>"
        for s in idea_sections)

    decisions = [line[2:] for line in (ROOT / "docs/DECISIONS.md").read_text(encoding="utf-8").splitlines() if line.startswith("- ")]
    decisions_tab = "<div class='card'><h2>Decisions</h2><ul class='plain'>" + "".join(
        f"<li><span class='date'>{html.escape(d.split(' · ', 1)[0])}</span>{inline(d.split(' · ', 1)[-1])}</li>" for d in decisions) + "</ul></div>"

    health = [
        ("Version", f"{v['name']} (code {v['code']}), targetSdk {v['target']}"),
        ("Unit tests", "not run yet" if not t else f"{t['total']} tests, {t['failed']} failing · {ago(t['at'])}"),
        ("Lint", "not run yet" if not l else f"{l['errors']} errors, {l['warnings']} warnings · {ago(l['at'])}"),
        ("Release APK", "not built yet" if not a else f"{a['mb']:.1f} MB · built {ago(a['at'])}"),
        ("Branch", git("branch", "--show-current").strip()),
    ]
    stats = content() + [("Voice lines", rec_done)]
    shots = screens()
    app_tab = f"""
<div class='card'><h2>Health</h2><table>{''.join(f'<tr><th>{k}</th><td>{html.escape(val)}</td></tr>' for k, val in health)}</table>
{f"<details><summary class='warn'>{len(dirty)} uncommitted files</summary><ul class='plain mono'>{''.join(f'<li>{html.escape(d)}</li>' for d in dirty)}</ul></details>" if dirty else "<p class='hint'>Everything is committed.</p>"}
<p class='hint'>Refresh tests and lint: <code>./gradlew testDebugUnitTest lintDebug</code></p></div>
<div class='card'><h2>Recent changes</h2><ul class='plain'>{''.join(f"<li><span class='date'>{html.escape(w)}</span>{html.escape(s)}</li>" for _, w, s in log)}</ul></div>
<div class='card'><h2>Content</h2><div class='stats'>{''.join(f"<div><b>{n}</b><span>{k}</span></div>" for k, n in stats)}</div></div>
<div class='card'><h2>Screens</h2><div class='shots'>{''.join(f"<figure><img loading='lazy' src='/shots/{html.escape(n)}'><figcaption>{c}</figcaption></figure>" for n, c in shots) or "<p class='hint'>No screenshots yet: <code>./gradlew recordRoborazziDebug</code></p>"}</div></div>"""

    open_ideas = sum(not i["checked"] for i in ideas)
    tabs = [("now", "Now", ""), ("tasks", "Tasks", str(len(mine_open))), ("ideas", "After v1", str(open_ideas)),
            ("decisions", "Decisions", ""), ("app", "App", "!" if dirty or (t and t["failed"]) else "")]
    tabs_html = "".join(f"<a href='#{k}' data-tab='{k}'>{n}{f'<span class=n>{c}</span>' if c else ''}</a>" for k, n, c in tabs)
    panels = {"now": now_tab, "tasks": tasks_tab, "ideas": ideas_tab, "decisions": decisions_tab, "app": app_tab}
    panels_html = "".join(f"<section class='panel' id='p-{k}'>{p}</section>" for k, p in panels.items())

    return f"""<!DOCTYPE html><html lang="en"><head><meta charset="utf-8">
<meta name="viewport" content="width=device-width,initial-scale=1"><title>Brushy</title><style>{CSS}</style></head><body>
<header><div class='brand'>🦷 Brushy</div><nav>{tabs_html}</nav><div class='stamp'>{time.strftime('%H:%M')} · reload to refresh</div></header>
<main>{panels_html}</main><datalist id='who-list'>{''.join(f"<option value='{html.escape(w)}'>" for w in WHO)}</datalist><div id="toast"></div><script>{JS}</script></body></html>"""


CSS = """
:root{--cyan:#13D5F3;--ink:#1f2a31;--muted:#74818a;--line:#edf1f3;--bg:#f4f7f9;--ok:#3a9a00;--warn:#c27c00;--bad:#cc3333}
*{box-sizing:border-box}body{margin:0;font:15px/1.45 system-ui,-apple-system,"Segoe UI",sans-serif;color:var(--ink);background:var(--bg)}
header{position:sticky;top:0;z-index:5;display:flex;align-items:center;gap:24px;padding:0 28px;height:60px;background:#fff;border-bottom:1px solid var(--line)}
.brand{font-weight:800;font-size:18px}nav{display:flex;gap:4px;height:100%}
nav a{display:flex;align-items:center;gap:6px;padding:0 14px;color:var(--muted);text-decoration:none;font-weight:600;border-bottom:3px solid transparent}
nav a:hover{color:var(--ink)}nav a.on{color:var(--ink);border-color:var(--cyan)}
nav .n{font-size:11px;background:#e9eef1;color:var(--muted);border-radius:9px;padding:0 7px;line-height:18px}
.stamp{margin-left:auto;color:var(--muted);font-size:12px}
main{max-width:860px;margin:0 auto;padding:24px 20px 80px}.panel{display:none}.panel.on{display:block}
.card{background:#fff;border-radius:14px;padding:16px 20px;margin-bottom:16px;box-shadow:0 1px 2px #0000000d}
.card.slim{display:flex;align-items:center;gap:16px;flex-wrap:wrap}.card.slim h2{margin:0}
h2{font-size:15px;margin:0 0 8px;display:flex;align-items:center;gap:8px}.count{font-size:12px;color:var(--muted);font-weight:600}
.tiles{display:grid;grid-template-columns:repeat(3,1fr);gap:14px;margin-bottom:16px}
.tile{display:flex;align-items:center;gap:14px;background:#fff;border-radius:14px;padding:14px 16px;text-decoration:none;color:inherit;box-shadow:0 1px 2px #0000000d}
.ring{--p:0;width:52px;height:52px;border-radius:50%;flex:none;display:grid;place-items:center;background:conic-gradient(var(--cyan) calc(var(--p)*1%),#e8eef1 0)}
.ring span{width:40px;height:40px;border-radius:50%;background:#fff;display:grid;place-items:center;font-size:11px;font-weight:700}
.big{width:52px;height:52px;border-radius:50%;background:#fff4d8;color:#8a5a00;display:grid;place-items:center;font-weight:800;font-size:20px;flex:none}
.tv{font-size:20px;font-weight:800}.tv small{font-size:13px;color:var(--muted);font-weight:600}.tl{font-size:12px;color:var(--muted)}
ul.rows{list-style:none;margin:0;padding:0}.row{border-top:1px solid var(--line)}.row:first-child{border-top:0}
.line{display:flex;align-items:center;gap:10px;padding:9px 0;cursor:pointer}
.line input{width:18px;height:18px;flex:none;margin:0;accent-color:var(--ok);cursor:pointer}
.title{flex:1;min-width:0}.row.done .title{color:var(--muted);text-decoration:line-through}
.place{font-size:11px;color:var(--muted);white-space:nowrap}
.badge{font-size:11px;font-weight:700;border-radius:9px;padding:1px 8px;white-space:nowrap;background:#eef1f3;color:#56646d}
.b-you{background:#fff1c9;color:#7a5600}.b-claude{background:#e0edff;color:#1d58a3}.b-size{background:#e6f8fb;color:#0b7486}
.caret{border:0;background:none;color:var(--muted);font-size:18px;width:20px;cursor:pointer;transition:transform .15s;padding:0}
.caret-gap{width:20px;flex:none}.row.open .caret{transform:rotate(90deg)}
.more{display:none;padding:0 0 10px 28px;color:#4b5861;font-size:13.5px}.row.open .more{display:block}.more ul{margin:0;padding-left:16px}.more li{margin:2px 0}
body:not(.showdone) .row.done{display:none}.empty{padding:10px 0;color:var(--muted)}
.toolbar{display:flex;align-items:center;justify-content:space-between;gap:12px;margin-bottom:14px}
.seg{display:flex;background:#e8eef1;border-radius:10px;padding:3px}.seg button{border:0;background:none;padding:5px 14px;border-radius:8px;font:inherit;font-weight:600;color:var(--muted);cursor:pointer}
.seg button.on{background:#fff;color:var(--ink);box-shadow:0 1px 2px #0002}.toggle{font-size:13px;color:var(--muted);display:flex;gap:6px;align-items:center;cursor:pointer}
.pills{display:flex;gap:8px;flex-wrap:wrap;flex:1}.pill{font-size:13px;font-weight:600;padding:3px 10px;border-radius:9px;background:#eef1f3}
.pill.ok{background:#e4f5d8;color:#2e6d00}.pill.warn{background:#fff1c9;color:#7a5600}.pill.bad{background:#fde1e1;color:#a01f1f}
.link{font-size:13px;font-weight:600;color:#0b7486;text-decoration:none;display:inline-block;margin-top:6px}
.hint{font-size:13px;color:var(--muted);margin:4px 0 8px}code{font:12.5px ui-monospace,monospace;background:#eef2f4;padding:1px 5px;border-radius:5px}
details.later>summary{list-style:none;cursor:pointer}details.later>summary h2{margin:0;color:var(--muted)}
details.later>summary h2::before{content:"▸ ";}details.later[open]>summary h2::before{content:"▾ ";}details.later[open]>summary{margin-bottom:8px}
details summary{cursor:pointer;font-size:13px;font-weight:600;color:#0b7486;margin:4px 0}summary.warn{color:var(--warn)}
.recrow{display:grid;grid-template-columns:150px 50px 1fr;gap:8px;align-items:start;padding:8px 0;border-top:1px solid var(--line)}
.recname{font-size:13px;font-weight:600}.chips{display:flex;flex-wrap:wrap;gap:4px}
.chip{font:11.5px ui-monospace,monospace;padding:2px 7px;border-radius:7px;background:#f1f3f5;color:#909ba2}.chip.have{background:#e4f5d8;color:#2e6d00}
ul.plain{list-style:none;padding:0;margin:0}ul.plain li{padding:6px 0;border-top:1px solid var(--line);display:flex;gap:12px}ul.plain li:first-child{border:0}
.date{flex:none;width:110px;font-size:12.5px;color:var(--muted)}.mono li{font:12.5px ui-monospace,monospace}
table{border-collapse:collapse;margin-bottom:6px}th{text-align:left;padding:4px 20px 4px 0;color:var(--muted);font-weight:600;font-size:13px}td{padding:4px 0}
.stats{display:grid;grid-template-columns:repeat(auto-fit,minmax(130px,1fr));gap:10px}.stats div{background:var(--bg);border-radius:10px;padding:10px 12px}
.stats b{display:block;font-size:20px}.stats span{font-size:12px;color:var(--muted)}
.shots{display:flex;gap:12px;overflow-x:auto;padding-bottom:6px}figure{margin:0;flex:none;text-align:center}
figure img{height:340px;border-radius:12px;box-shadow:0 1px 6px #0002}figcaption{font-size:12px;color:var(--muted);margin-top:4px}
.add{border-top:1px solid var(--line);padding-top:8px;margin-top:2px}
.add input{font:inherit;border:1px solid transparent;border-radius:8px;padding:6px 8px;background:none;width:100%}
.add input[name=title]{color:#0b7486}.add input[name=title]::placeholder{color:#0b7486;font-weight:600}
.add input:focus{outline:none;border-color:#bfe9f1;background:#f7fdfe}
.add .extra{display:none;gap:8px;margin-top:6px}.add.typing .extra{display:flex}
.add input[name=who]{width:130px;flex:none;border-color:var(--line)}.add input[name=note]{border-color:var(--line)}
.add button{border:0;background:var(--cyan);color:#06323b;font:inherit;font-weight:700;border-radius:8px;padding:6px 16px;cursor:pointer}
.add textarea,.sub textarea{font:inherit;width:100%;border:1px solid var(--line);border-radius:8px;padding:6px 8px;resize:vertical}
.add textarea:focus,.sub textarea:focus{outline:none;border-color:#bfe9f1;background:#f7fdfe}.add .extra{align-items:flex-start}
.b-draft{background:#f3e8ff;color:#6b2fa3}
.draft{background:#faf6ff;border-left:3px solid #c9a4ef;border-radius:6px;padding:6px 10px;margin:6px 0}
.draft-h{font-size:11px;font-weight:700;color:#6b2fa3;text-transform:uppercase;letter-spacing:.03em}.draft p{margin:4px 0;white-space:pre-wrap}
.actions{display:flex;gap:8px;margin-top:8px}.act{border:1px solid var(--line);background:#fff;border-radius:8px;padding:3px 10px;font:inherit;font-size:12.5px;font-weight:600;color:#4b5861;cursor:pointer}
.act:hover{background:var(--bg)}.danger{color:var(--bad)!important}
.sub{display:none;margin-top:8px}.sub.on{display:block}.sub div{display:flex;gap:8px;margin-top:6px}
.sub button{border:0;border-radius:8px;padding:5px 14px;font:inherit;font-weight:700;cursor:pointer;background:var(--cyan);color:#06323b}
.sub button.danger{background:#fde1e1}.sub button.cancel{background:#eef1f3;color:#4b5861}
#toast{position:fixed;bottom:20px;left:50%;transform:translateX(-50%);background:var(--ink);color:#fff;padding:8px 16px;border-radius:10px;opacity:0;transition:opacity .2s;pointer-events:none}
#toast.show{opacity:.95}
@media(max-width:700px){header{gap:10px;padding:0 12px}.stamp{display:none}nav a{padding:0 8px}.tiles{grid-template-columns:1fr}.recrow{grid-template-columns:1fr}}
"""

JS = """
const toast = (m) => { const t = document.getElementById('toast'); t.textContent = m; t.classList.add('show');
  clearTimeout(t._h); t._h = setTimeout(() => t.classList.remove('show'), 1800); };
function show() {
  const tab = (location.hash || '#now').slice(1);
  document.querySelectorAll('.panel').forEach(p => p.classList.toggle('on', p.id === 'p-' + tab));
  document.querySelectorAll('nav a').forEach(a => a.classList.toggle('on', a.dataset.tab === tab));
  window.scrollTo(0, 0);
}
addEventListener('hashchange', show); show();
document.querySelectorAll('.line').forEach(line => line.addEventListener('click', e => {
  if (e.target.matches('input')) return;
  const row = line.closest('.row'); if (row.querySelector('.more')) row.classList.toggle('open');
}));
const after = (msg) => { sessionStorage.setItem('toast', msg); location.reload(); };
document.querySelectorAll('.row').forEach(row => {
  const forms = row.querySelectorAll('form.sub');
  row.querySelectorAll('[data-open]').forEach(b => b.addEventListener('click', () => forms.forEach(f => {
    f.classList.toggle('on', f.classList.contains(b.dataset.open));
    if (f.classList.contains('on')) f.elements.text.focus();
  })));
  forms.forEach(f => {
    f.querySelector('.cancel').addEventListener('click', () => { f.reset(); f.classList.remove('on'); });
    f.addEventListener('submit', async e => {
      e.preventDefault();
      const kind = f.classList.contains('remove') ? 'remove' : 'describe';
      const res = await fetch('/api/' + kind, {method: 'POST', headers: {'Content-Type': 'application/json'},
        body: JSON.stringify({...JSON.parse(row.dataset.item), reason: f.elements.text.value, description: f.elements.text.value})});
      if (!res.ok) { toast('Could not save: ' + await res.text()); return; }
      after(kind === 'remove' ? 'Removed. The reason is in Decisions.' : 'Saved. Claude will structure it.');
    });
  });
});
document.querySelectorAll('input[data-item]').forEach(box => box.addEventListener('change', async () => {
  const res = await fetch('/api/toggle', {method: 'POST', headers: {'Content-Type': 'application/json'},
    body: JSON.stringify({...JSON.parse(box.dataset.item), checked: box.checked})});
  if (!res.ok) { box.checked = !box.checked; toast('The file changed. Reloading…'); setTimeout(() => location.reload(), 900); return; }
  toast(box.checked ? 'Done ✓' : 'Reopened');
  const row = box.closest('.row');
  setTimeout(() => row.classList.toggle('done', box.checked), box.checked ? 600 : 0);
}));
const showDone = localStorage.getItem('showDone') === '1';
document.body.classList.toggle('showdone', showDone);
document.querySelectorAll('[data-showdone]').forEach(b => { b.checked = showDone; b.addEventListener('change', () => {
  localStorage.setItem('showDone', b.checked ? '1' : '0'); document.body.classList.toggle('showdone', b.checked);
  document.querySelectorAll('[data-showdone]').forEach(o => o.checked = b.checked); }); });
document.querySelectorAll('form.add').forEach(form => {
  const title = form.elements.title;
  const sync = () => form.classList.toggle('typing', title.value.trim() !== '');
  title.addEventListener('input', sync);
  form.addEventListener('keydown', e => { if (e.key === 'Escape') { form.reset(); sync(); title.blur(); } });
  form.addEventListener('submit', async e => {
    e.preventDefault();
    const f = form.elements;
    const res = await fetch('/api/add', {method: 'POST', headers: {'Content-Type': 'application/json'},
      body: JSON.stringify({file: form.dataset.file, section: form.dataset.section, title: f.title.value,
        note: f.note.value, who: f.who ? f.who.value : ''})});
    if (!res.ok) { toast('Could not add: ' + await res.text()); return; }
    after('Added ✓');
  });
});
if (sessionStorage.getItem('toast')) { toast(sessionStorage.getItem('toast')); sessionStorage.removeItem('toast'); }
document.querySelectorAll('[data-filter] button').forEach(btn => btn.addEventListener('click', () => {
  btn.parentElement.querySelectorAll('button').forEach(b => b.classList.toggle('on', b === btn));
  document.querySelectorAll('#p-tasks .row').forEach(r => r.style.display = btn.dataset.f === 'all' || r.dataset.kind === btn.dataset.f ? '' : 'none');
}));
"""


# ---------- server ----------

def toggle(body: dict) -> bool:
    rel, line, text, checked = body.get("file"), body.get("line"), body.get("text"), body.get("checked")
    if rel not in TICKABLE or not isinstance(line, int) or not isinstance(text, str):
        return False
    path = ROOT / rel
    lines = path.read_text(encoding="utf-8").split("\n")
    if not 0 <= line < len(lines):
        return False
    m = CHECKBOX.match(lines[line])
    if not m or m.group(2) != text:
        return False
    lines[line] = f"- [{'x' if checked else ' '}] {text}"
    path.write_text("\n".join(lines), encoding="utf-8")
    return True


def one_line(value, limit: int) -> str:
    return " ".join(str(value or "").split())[:limit]


def drafts(text) -> list[str]:
    """The owner's rough description as detail lines marked for Claude, one per non-empty line."""
    rows = [one_line(line, 600) for line in str(text or "")[:2000].splitlines()]
    return [f"  - {DRAFT}{r}" for r in rows if r]


def find(body: dict) -> tuple[Path, list[str], int, int] | str:
    """The item a request names, checked against the file: its path, lines, first line and end (exclusive)."""
    rel, line, text = body.get("file"), body.get("line"), body.get("text")
    if rel not in TICKABLE or not isinstance(line, int) or not isinstance(text, str):
        return "unknown item"
    path = ROOT / rel
    lines = path.read_text(encoding="utf-8").split("\n")
    m = CHECKBOX.match(lines[line]) if 0 <= line < len(lines) else None
    if not m or m.group(2) != text:
        return "the file changed; reload"
    end = line + 1
    while end < len(lines):
        if lines[end].startswith("  ") and lines[end].strip():
            end += 1
        elif not lines[end].strip() and end + 1 < len(lines) and lines[end + 1].startswith("  ") and lines[end + 1].strip():
            end += 1
        else:
            break
    return path, lines, line, end


def describe(body: dict) -> str | None:
    found = find(body)
    if isinstance(found, str):
        return found
    path, lines, _, end = found
    new = drafts(body.get("description"))
    if not new:
        return "the description is empty"
    lines[end:end] = new
    path.write_text("\n".join(lines), encoding="utf-8")
    return None


def remove(body: dict) -> str | None:
    """Deletes an item with its details and records why in DECISIONS.md."""
    reason = one_line(body.get("reason"), 500)
    if not reason:
        return "say why"
    found = find(body)
    if isinstance(found, str):
        return found
    path, lines, start, end = found
    text = CHECKBOX.match(lines[start]).group(2)
    title = who(text)[0] if body["file"] == TASKS else headline(text)[0]
    del lines[start:end]
    path.write_text("\n".join(lines), encoding="utf-8")
    log = ROOT / "docs/DECISIONS.md"
    entries = log.read_text(encoding="utf-8").split("\n")
    at = next((i for i, l in enumerate(entries) if l.startswith("- ")), len(entries))
    kind = "task" if body["file"] == TASKS else "after-v1 idea"
    entries.insert(at, f"- {time.strftime('%Y-%m-%d')} · Dropped the {kind} “{one_line(title, 200)}”: {reason}")
    log.write_text("\n".join(entries), encoding="utf-8")
    return None


def add(body: dict) -> str | None:
    """Appends a new item to the end of a section. Returns an error message, or None when it was added."""
    rel, section = body.get("file"), body.get("section")
    title, owner = one_line(body.get("title"), 200), one_line(body.get("who"), 40)
    owner = owner.replace("*", "")
    if rel not in TICKABLE or not isinstance(section, str):
        return "unknown list"
    if not title:
        return "the title is empty"
    if rel == TASKS and not owner:
        return "say who it is for"
    path = ROOT / rel
    lines = path.read_text(encoding="utf-8").split("\n")
    try:
        start = lines.index(f"## {section}")
    except ValueError:
        return "the section is gone; reload"
    end = next((i for i in range(start + 1, len(lines)) if lines[i].startswith("## ")), len(lines))
    at = end
    while at > start + 1 and not lines[at - 1].strip():
        at -= 1
    if rel == TASKS:
        new = [f"- [ ] {title} — *{owner}*"] + drafts(body.get("note"))
    else:
        new = [f"- [ ] **{title}**"] + drafts(body.get("note"))
    if at == start + 1:  # empty section: keep a blank line under the heading
        new = [""] + new
    lines[at:at] = new
    path.write_text("\n".join(lines), encoding="utf-8")
    return None


class Handler(BaseHTTPRequestHandler):
    def log_message(self, *args):
        pass

    def send(self, code: int, body: bytes, kind: str):
        self.send_response(code)
        self.send_header("Content-Type", kind)
        self.send_header("Cache-Control", "no-store")
        self.end_headers()
        self.wfile.write(body)

    def do_GET(self):
        if self.path in ("/", "/index.html"):
            try:
                self.send(200, page().encode(), "text/html; charset=utf-8")
            except Exception as e:  # Show the problem instead of a blank page.
                self.send(500, f"<pre>Dashboard error: {html.escape(repr(e))}</pre>".encode(), "text/html; charset=utf-8")
        elif self.path.startswith("/shots/"):
            name = Path(self.path[len("/shots/"):]).name
            f = SHOTS / name
            if name.endswith(".png") and f.is_file():
                self.send(200, f.read_bytes(), "image/png")
            else:
                self.send(404, b"not found", "text/plain")
        else:
            self.send(404, b"not found", "text/plain")

    def do_POST(self):
        if self.path not in ("/api/toggle", "/api/add", "/api/remove", "/api/describe"):
            return self.send(404, b"not found", "text/plain")
        # Only this page may write: other websites can't send JSON here without a preflight we never answer,
        # and a browser always names the page that sent the request.
        origin = self.headers.get("Origin")
        local = (f"http://127.0.0.1:{self.server.server_port}", f"http://localhost:{self.server.server_port}")
        if self.headers.get("Content-Type", "").split(";")[0] != "application/json" or (origin and origin not in local):
            return self.send(403, b"forbidden", "text/plain")
        try:
            body = json.loads(self.rfile.read(int(self.headers.get("Content-Length", 0))))
        except (ValueError, TypeError):
            return self.send(400, b"bad request", "text/plain")
        if not isinstance(body, dict):
            return self.send(400, b"bad request", "text/plain")
        if self.path != "/api/toggle":
            error = {"/api/add": add, "/api/remove": remove, "/api/describe": describe}[self.path](body)
            return self.send(409 if error else 200, (error or "ok").encode(), "text/plain")
        ok = toggle(body)
        self.send(200 if ok else 409, b"ok" if ok else b"changed", "text/plain")


def main(argv: list[str]) -> int:
    port = 8742
    if "--port" in argv:
        port = int(argv[argv.index("--port") + 1])
    server = ThreadingHTTPServer(("127.0.0.1", port), Handler)
    url = f"http://127.0.0.1:{port}"
    print(f"Brushy dashboard on {url} (Ctrl+C to stop)")
    if "--no-open" not in argv:
        webbrowser.open(url)
    try:
        server.serve_forever()
    except KeyboardInterrupt:
        pass
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
