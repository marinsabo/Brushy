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


def item_html(it: dict, show_who: bool = True) -> str:
    text, owner = who(it["text"])
    data = html.escape(json.dumps({k: it[k] for k in ("file", "line", "text")}), quote=True)
    tag = f'<span class="who who-{html.escape(owner.split()[0].lower())}">{html.escape(owner)}</span>' if owner and show_who else ""
    details = ""
    if it["details"]:
        details = "<details><summary>details</summary><ul>" + "".join(f"<li>{inline(d)}</li>" for d in it["details"]) + "</ul></details>"
    return (f'<li class="task{" done" if it["checked"] else ""}"><label><input type="checkbox" data-item="{data}"'
            f'{" checked" if it["checked"] else ""}><span>{inline(text)} {tag}</span></label>{details}</li>')


def bar(done: int, total: int) -> str:
    pct = round(100 * done / total) if total else 0
    return f'<div class="bar"><div style="width:{pct}%"></div></div><div class="barlabel">{done}/{total} · {pct}%</div>'


def page() -> str:
    tasks, ideas = checklist(TASKS), checklist(IDEAS)
    names, have = recordings()
    t, l, a, v = tests(), lint(), apk(), version()
    dirty = [line for line in git("status", "--porcelain").splitlines() if line.strip()]
    log = [line.split("\x1f") for line in git("log", "-12", "--format=%h\x1f%cr\x1f%s").splitlines()]
    last_commit = git("log", "-1", "--format=%cr").strip()
    road = [i for i in tasks if i["section"] == "Road to Play"]
    road_done = sum(i["checked"] for i in road)
    rec_done = sum(n in have for n in names)

    kpis = [
        ("Road to Play", f"{road_done}/{len(road)}", "#road", "ok" if road and road_done == len(road) else "warn"),
        ("Recordings", f"{rec_done}/{len(names)}", "#tasks", "ok" if rec_done == len(names) else "warn"),
        ("Unit tests", "not run" if not t else (f"{t['failed']} failing" if t["failed"] else f"{t['total']} pass"), "#health",
         "bad" if t and t["failed"] else ("ok" if t else "warn")),
        ("Uncommitted", f"{len(dirty)} file{'s' if len(dirty) != 1 else ''}", "#health", "warn" if dirty else "ok"),
        ("Last commit", last_commit or "?", "#changes", ""),
    ]
    kpi_html = "".join(f'<a class="kpi {c}" href="{h}"><div class="kv">{html.escape(val)}</div><div class="kl">{k}</div></a>'
                       for k, val, h, c in kpis)

    def section_list(items, section, show_who=True):
        rows = [i for i in items if i["section"] == section]
        return "<ul class='tasks'>" + "".join(item_html(i, show_who) for i in rows) + "</ul>"

    groups = {}
    for name in names:
        key = "During brushing · day" if "_day_" in name else "During brushing · evening" if "_evening_" in name \
            else "Tutorial" if "_tutorial_" in name else "Before and after brushing"
        groups.setdefault(key, []).append(name)
    rec_html = "".join(
        f"<div class='recgroup'><h4>{g} <span class='muted'>{sum(n in have for n in ns)}/{len(ns)}</span></h4>"
        + "".join(f"<span class='chip {'have' if n in have else ''}'>{n.removeprefix('brushy_voice_')}</span>" for n in ns)
        + "</div>" for g, ns in groups.items())

    health = [
        ("Version", f"{v['name']} (code {v['code']}) · targetSdk {v['target']}"),
        ("Unit tests", "not run yet" if not t else f"{t['total']} tests, {t['failed']} failing, {t['skipped']} skipped · {ago(t['at'])}"),
        ("Lint", "not run yet" if not l else f"{l['errors']} errors, {l['warnings']} warnings · {ago(l['at'])}"),
        ("Release APK", "not built yet" if not a else f"{a['mb']:.1f} MB · built {ago(a['at'])}"),
        ("Branch", git("branch", "--show-current").strip()),
    ]
    health_html = "".join(f"<tr><th>{k}</th><td>{html.escape(val)}</td></tr>" for k, val in health)
    dirty_html = ("<p class='warn-text'>Uncommitted changes:</p><ul class='files'>"
                  + "".join(f"<li><code>{html.escape(d)}</code></li>" for d in dirty) + "</ul>") if dirty else "<p class='muted'>Working tree clean.</p>"

    log_html = "".join(f"<li><span class='muted'>{html.escape(when)}</span> {html.escape(subj)}</li>" for _, when, subj in log)

    idea_sections = list(dict.fromkeys(i["section"] for i in ideas))
    ideas_html = "".join(
        f"<div class='card'><h3>{html.escape(s)} <span class='muted'>{sum(i['checked'] for i in ideas if i['section'] == s)}/"
        f"{sum(i['section'] == s for i in ideas)}</span></h3>{section_list(ideas, s, False)}</div>" for s in idea_sections)

    decisions = [line[2:] for line in (ROOT / "docs/DECISIONS.md").read_text(encoding="utf-8").splitlines() if line.startswith("- ")]
    decisions_html = "".join(f"<li>{inline(d)}</li>" for d in decisions)

    shots = screens()
    shots_html = "".join(f"<figure><img loading='lazy' src='/shots/{html.escape(n)}'><figcaption>{c}</figcaption></figure>" for n, c in shots) \
        or "<p class='muted'>No screenshots yet. Run <code>./gradlew recordRoborazziDebug</code>.</p>"
    content_html = "".join(f"<div class='stat'><div class='kv'>{n}</div><div class='kl'>{k}</div></div>" for k, n in content()) \
        + f"<div class='stat'><div class='kv'>{rec_done}/{len(names)}</div><div class='kl'>Voice lines recorded</div></div>"

    nav = [("road", "Road to Play"), ("tasks", "My tasks"), ("waiting", "Waiting on others"), ("health", "App health"),
           ("changes", "Recent changes"), ("ideas", "After v1"), ("decisions", "Decisions"), ("screens", "Screens"),
           ("content", "Content")]
    nav_html = "".join(f"<a href='#{a}'>{b}</a>" for a, b in nav)

    return f"""<!DOCTYPE html><html lang="en"><head><meta charset="utf-8">
<meta name="viewport" content="width=device-width,initial-scale=1"><title>Brushy dashboard</title>
<style>{CSS}</style></head><body>
<nav><div class="brand">🦷 Brushy</div>{nav_html}<div class="muted small">Built {time.strftime('%d.%m.%Y %H:%M')}<br>Reload to refresh</div></nav>
<main>
<header><h1>Brushy dashboard</h1><div class="kpis">{kpi_html}</div></header>
<section id="road" class="card"><h2>Road to Play</h2>{bar(road_done, len(road))}{section_list(tasks, "Road to Play")}</section>
<section id="tasks" class="card"><h2>My tasks</h2>{section_list(tasks, "My tasks")}
<h3>Voice recordings {bar(rec_done, len(names))}</h3><p class="muted small">Counted from the files in the app. Import a folder with
<code>python3 -I docs/content/audio/import_voice.py &lt;folder&gt;</code>. Lines: <code>docs/content/audio/RECORDING_LIST.md</code>.</p>{rec_html}</section>
<section id="waiting" class="card"><h2>Waiting on others</h2>{section_list(tasks, "Waiting on others")}</section>
<section id="health" class="card"><h2>App health</h2><table>{health_html}</table>{dirty_html}
<p class="muted small">Refresh tests and lint: <code>./gradlew testDebugUnitTest lintDebug</code></p></section>
<section id="changes" class="card"><h2>Recent changes</h2><ul class="log">{log_html}</ul></section>
<section id="ideas"><h2>After v1</h2><div class="grid">{ideas_html}</div></section>
<section id="decisions" class="card"><h2>Decisions</h2><ul class="decisions">{decisions_html}</ul></section>
<section id="screens" class="card"><h2>Screens</h2><p class="muted small">Latest Roborazzi screenshots.</p><div class="shots">{shots_html}</div></section>
<section id="content" class="card"><h2>Content</h2><div class="stats">{content_html}</div></section>
</main><div id="toast"></div><script>{JS}</script></body></html>"""


CSS = """
:root{--cyan:#13D5F3;--blue:#2B72C9;--ink:#26323a;--muted:#6b7780;--bg:#f3f7f9;--card:#fff;--ok:#3fa600;--warn:#d68a00;--bad:#d13b3b}
*{box-sizing:border-box}body{margin:0;font:15px/1.5 system-ui,-apple-system,"Segoe UI",sans-serif;color:var(--ink);background:var(--bg);display:flex}
nav{position:sticky;top:0;height:100vh;width:200px;flex:none;padding:20px 14px;background:#fff;border-right:1px solid #e3e9ec;display:flex;flex-direction:column;gap:4px}
nav a{color:var(--ink);text-decoration:none;padding:6px 10px;border-radius:8px}nav a:hover{background:#e8f9fd}
.brand{font-weight:800;font-size:20px;margin:0 10px 14px}nav .small{margin-top:auto;padding:0 10px}
main{flex:1;max-width:1100px;padding:24px 32px 80px}h1{margin:0 0 14px;font-size:26px}h2{margin:0 0 12px;font-size:19px}h3{font-size:15px;margin:16px 0 8px}
.kpis{display:grid;grid-template-columns:repeat(auto-fit,minmax(150px,1fr));gap:12px;margin-bottom:22px}
.kpi{background:#fff;border-radius:14px;padding:14px 16px;text-decoration:none;color:inherit;border-left:5px solid #c9d3d8}
.kpi.ok{border-color:var(--ok)}.kpi.warn{border-color:var(--warn)}.kpi.bad{border-color:var(--bad)}
.kv{font-size:22px;font-weight:800}.kl{color:var(--muted);font-size:13px}
.card,section>.grid .card{background:var(--card);border-radius:16px;padding:20px 22px;margin-bottom:18px;box-shadow:0 1px 3px #0001}
section{scroll-margin-top:16px}.grid{display:grid;grid-template-columns:repeat(auto-fit,minmax(320px,1fr));gap:16px}
ul.tasks{list-style:none;padding:0;margin:0}li.task{padding:7px 0;border-bottom:1px solid #eef2f4}li.task:last-child{border:0}
li.task label{display:flex;gap:10px;align-items:flex-start;cursor:pointer}li.task input{width:18px;height:18px;margin-top:2px;flex:none;accent-color:var(--ok)}
li.task.done>label>span{color:var(--muted);text-decoration:line-through}
details{margin:4px 0 0 28px;font-size:13px;color:var(--muted)}details ul{margin:4px 0;padding-left:18px}summary{cursor:pointer}
.who{display:inline-block;font-size:11px;font-weight:700;padding:1px 8px;border-radius:10px;background:#e8eef1;color:#4a5963;margin-left:4px;text-decoration:none}
.who-you{background:#fff3cf;color:#7a5600}.who-claude{background:#e2f0ff;color:#1d58a3}
.bar{height:10px;background:#e8eef1;border-radius:6px;overflow:hidden;margin:4px 0}.bar div{height:100%;background:linear-gradient(90deg,var(--cyan),var(--ok))}
.barlabel{font-size:12px;color:var(--muted);margin-bottom:10px}h3 .bar,h3 .barlabel{font-weight:400}
.recgroup{margin:10px 0}.recgroup h4{margin:0 0 6px;font-size:13px}
.chip{display:inline-block;font:12px ui-monospace,monospace;padding:3px 8px;margin:2px;border-radius:8px;background:#f1f3f5;color:#8a959c}
.chip.have{background:#dff5cf;color:#2f6b00}.chip.have::before{content:"✓ "}
table{border-collapse:collapse;margin-bottom:10px}th{text-align:left;padding:4px 18px 4px 0;color:var(--muted);font-weight:600}td{padding:4px 0}
code{font:13px ui-monospace,monospace;background:#eef2f4;padding:1px 5px;border-radius:5px}
ul.files,ul.log,ul.decisions{margin:0;padding-left:18px}ul.log li,ul.decisions li{margin:4px 0}
.muted{color:var(--muted)}.small{font-size:12px}.warn-text{color:var(--warn);font-weight:700;margin:8px 0 4px}
.shots{display:flex;gap:14px;overflow-x:auto;padding-bottom:8px}figure{margin:0;flex:none;text-align:center}
figure img{height:380px;border-radius:14px;box-shadow:0 2px 8px #0002;background:#fff}figcaption{font-size:13px;color:var(--muted);margin-top:6px}
.stats{display:grid;grid-template-columns:repeat(auto-fit,minmax(150px,1fr));gap:12px}.stat{background:var(--bg);border-radius:12px;padding:12px 14px}
#toast{position:fixed;bottom:20px;right:20px;background:var(--ink);color:#fff;padding:10px 16px;border-radius:10px;opacity:0;transition:opacity .2s}
#toast.show{opacity:.95}
@media(max-width:760px){nav{display:none}main{padding:16px}}
"""

JS = """
const toast = (msg) => { const t = document.getElementById('toast'); t.textContent = msg; t.classList.add('show');
  clearTimeout(t._h); t._h = setTimeout(() => t.classList.remove('show'), 2200); };
document.querySelectorAll('input[data-item]').forEach(box => box.addEventListener('change', async () => {
  const item = JSON.parse(box.dataset.item);
  const res = await fetch('/api/toggle', {method: 'POST', headers: {'Content-Type': 'application/json'},
    body: JSON.stringify({...item, checked: box.checked})});
  if (res.ok) { box.closest('li').classList.toggle('done', box.checked); toast(box.checked ? 'Done ✓' : 'Reopened'); }
  else { box.checked = !box.checked; toast('The file changed. Reloading…'); setTimeout(() => location.reload(), 900); }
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
        if self.path != "/api/toggle":
            return self.send(404, b"not found", "text/plain")
        try:
            body = json.loads(self.rfile.read(int(self.headers.get("Content-Length", 0))))
        except (ValueError, TypeError):
            return self.send(400, b"bad request", "text/plain")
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
