#!/usr/bin/env python3
"""Validates the bundled content JSON against ARCHITECTURE.md §4.

Run from the repo root:  python3 -I docs/content/validate_content.py [--online]
--online re-checks every emoji key with a HEAD request against the Noto Emoji repo.
"""
import json
import os
import re
import sys
import unicodedata
import urllib.request

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", ".."))
CONTENT = os.path.join(ROOT, "app", "src", "main", "assets", "content")
NOTO_URL = "https://raw.githubusercontent.com/googlefonts/noto-emoji/main/2D/png/128/emoji_{}.png"

ILLUSTRATED = {
    "toothbrush", "candy_cane", "juice_glass", "orange_juice", "apple", "chocolate", "ice_cream",
    "tooth", "tooth_sparkle", "calendar", "light_bulb", "cutlery", "treasure", "lightning",
    "sparkles", "crown",
}

# Noto Emoji keys verified (HTTP 200 at NOTO_URL) on 2026-12-01.
VERIFIED_EMOJI = {
    "u0030_20e3", "u0031_20e3", "u0032_20e3", "u0033_20e3", "u0034_20e3", "u0035_20e3",
    "u0036_20e3", "u1f30a", "u1f319", "u1f32d", "u1f330", "u1f331", "u1f337", "u1f33b", "u1f33d",
    "u1f345", "u1f347", "u1f349", "u1f34a", "u1f34b", "u1f34c", "u1f34d", "u1f350", "u1f351",
    "u1f352", "u1f353", "u1f354", "u1f355", "u1f356", "u1f357", "u1f358", "u1f35a", "u1f35d",
    "u1f35e", "u1f35f", "u1f367", "u1f369", "u1f36a", "u1f36c", "u1f36d", "u1f36e", "u1f36f",
    "u1f370", "u1f375", "u1f37e", "u1f37f", "u1f382", "u1f3a8", "u1f3b5", "u1f3c3", "u1f3eb",
    "u1f408", "u1f41f", "u1f440", "u1f441", "u1f442", "u1f443", "u1f444", "u1f445", "u1f44d",
    "u1f453", "u1f45f", "u1f466", "u1f467", "u1f468", "u1f46a", "u1f474", "u1f476", "u1f479",
    "u1f484", "u1f485", "u1f487", "u1f494", "u1f49a", "u1f4a7", "u1f4aa", "u1f4e6", "u1f4f8",
    "u1f4fa", "u1f504", "u1f50d", "u1f514", "u1f51f", "u1f525", "u1f527", "u1f528", "u1f573",
    "u1f58c", "u1f58d", "u1f5d1", "u1f5d3", "u1f601", "u1f60b", "u1f622", "u1f62c", "u1f62e",
    "u1f631", "u1f634", "u1f648", "u1f6bf", "u1f6cf", "u1f6d1", "u1f6e1", "u1f7e1", "u1f910",
    "u1f915", "u1f91d", "u1f937", "u1f944", "u1f950", "u1f952", "u1f953", "u1f954", "u1f955",
    "u1f956", "u1f957", "u1f95a", "u1f95b", "u1f95c", "u1f95d", "u1f95e", "u1f963", "u1f964",
    "u1f966", "u1f967", "u1f968", "u1f96a", "u1f96b", "u1f96c", "u1f971", "u1f973", "u1f988",
    "u1f989", "u1f9a0", "u1f9b4", "u1f9b7", "u1f9c0", "u1f9c1", "u1f9c2", "u1f9c3", "u1f9c7",
    "u1f9c8", "u1f9ca", "u1f9cb", "u1f9d1_200d_1f373", "u1f9d1_200d_1f692", "u1f9d1_200d_2695",
    "u1f9d1_200d_2708", "u1f9d2", "u1f9e2", "u1f9e3", "u1f9ee", "u1f9f4", "u1f9f5", "u1f9f6",
    "u1f9fc", "u1fa79", "u1fa99", "u1fa9e", "u1faa2", "u1faa8", "u1fab6", "u1fad0", "u1fad1",
    "u1fad2", "u1fad8", "u1fad9", "u1fadb", "u1fae7", "u2194", "u23f0", "u23f3", "u2600", "u2614",
    "u2615", "u26bd", "u270f", "u2744", "u274c", "u2b06", "u2b50",
}

EMOJI_KEY = re.compile(r"^u[0-9a-f]{4,5}(_[0-9a-f]{4,5})*$")
errors = []


def err(where, msg):
    errors.append(f"{where}: {msg}")


def load(name):
    with open(os.path.join(CONTENT, name), encoding="utf-8") as fh:
        return json.load(fh)


def fold(s):
    s = s.replace("đ", "d").replace("Đ", "D")
    return "".join(c for c in unicodedata.normalize("NFD", s) if unicodedata.category(c) != "Mn").lower()


def text(where, obj, key):
    v = obj.get(key)
    if not isinstance(v, str) or not v.strip():
        err(where, f"'{key}' missing or empty")
    elif v != v.strip() or "  " in v:
        err(where, f"'{key}' has stray whitespace")
    return v


def icon(where, obj, used):
    k = text(where, obj, "icon")
    if not isinstance(k, str):
        return
    used.add(k)
    if k in ILLUSTRATED:
        return
    if not EMOJI_KEY.match(k) or "fe0f" in k:
        err(where, f"icon '{k}' is neither an illustrated key nor a u<hex> emoji key")
    elif k not in VERIFIED_EMOJI:
        err(where, f"emoji icon '{k}' not in VERIFIED_EMOJI")


def keys(where, obj, required, optional=()):
    extra = set(obj) - set(required) - set(optional)
    missing = set(required) - set(obj)
    if missing:
        err(where, f"missing keys {sorted(missing)}")
    if extra:
        err(where, f"unexpected keys {sorted(extra)}")


def check_quiz(used):
    data = load("quiz.json")
    keys("quiz", data, ["chapters"])
    chapters = data["chapters"]
    if len(chapters) != 4:
        err("quiz", f"expected 4 chapters, got {len(chapters)}")
    ids, total, positions = set(), 0, {}
    for ci, ch in enumerate(chapters, 1):
        w = f"chapter {ch.get('id')}"
        keys(w, ch, ["id", "title", "icon", "levels"], ["young"])
        if ch.get("id") != f"ch{ci}":
            err(w, f"id should be ch{ci}")
        text(w, ch, "title")
        icon(w, ch, used)
        if "young" in ch and ch["young"] is not True:
            err(w, "'young' must be true when present")
        if len(ch["levels"]) != 4:
            err(w, f"expected 4 levels, got {len(ch['levels'])}")
        for li, lv in enumerate(ch["levels"], 1):
            w = f"level {lv.get('id')}"
            keys(w, lv, ["id", "title", "questions"], ["young"])
            if lv.get("id") != f"{ch['id']}_l{li}":
                err(w, "bad id")
            text(w, lv, "title")
            if "young" in lv and lv["young"] is not True:
                err(w, "'young' must be true when present")
            if len(lv["questions"]) != 5:
                err(w, f"expected 5 questions, got {len(lv['questions'])}")
            for qi, q in enumerate(lv["questions"], 1):
                w = f"question {q.get('id')}"
                keys(w, q, ["id", "text", "hint", "answers", "correct", "explanation", "source"])
                if q.get("id") != f"{lv['id']}_q{qi}":
                    err(w, "bad id")
                if q.get("id") in ids:
                    err(w, "duplicate id")
                ids.add(q.get("id"))
                for k in ("text", "hint", "explanation", "source"):
                    text(w, q, k)
                ans = q["answers"]
                if len(ans) != 4:
                    err(w, f"expected 4 answers, got {len(ans)}")
                aids = [a.get("id") for a in ans]
                if aids != ["a", "b", "c", "d"]:
                    err(w, f"answer ids must be a,b,c,d, got {aids}")
                labels = set()
                for a in ans:
                    keys(f"{w}/{a.get('id')}", a, ["id", "label", "icon"])
                    lab = text(f"{w}/{a.get('id')}", a, "label")
                    if isinstance(lab, str) and fold(lab) in labels:
                        err(w, f"duplicate label '{lab}'")
                    labels.add(fold(lab) if isinstance(lab, str) else lab)
                    icon(f"{w}/{a.get('id')}", a, used)
                if aids.count(q.get("correct")) != 1:
                    err(w, f"correct '{q.get('correct')}' does not match exactly one answer")
                positions[q.get("correct")] = positions.get(q.get("correct"), 0) + 1
                if "{chosen}" in q.get("explanation", ""):
                    err(w, "uses {chosen}; labels are not all accusative")
                total += 1
    if total != 80:
        err("quiz", f"expected 80 questions, got {total}")
    q1 = chapters[0]["levels"][0]["questions"][0]
    expect = {
        "text": "O ne! Šećerna Vila je prosula ljepljivi sirup po putu! Što Brushy treba iskoristiti da mu se noge ne zalijepe?",
        "hint": "Čime možemo maknuti ljepljive stvari sa zuba?",
        "explanation": "Za pranje zubi trebamo četkicu, a ne jabuku!",
        "correct": "a",
    }
    for k, v in expect.items():
        if q1.get(k) != v:
            err("ch1_l1_q1", f"{k} differs from the design sample")
    if [a["label"] for a in q1["answers"]] != ["Četkicu", "Slatkiš", "Sok", "Jabuku"]:
        err("ch1_l1_q1", "answers differ from the design sample")
    if (chapters[0]["title"], chapters[0]["icon"], chapters[0]["levels"][0]["title"]) != (
            "Napad Šećerne Vile", "ice_cream", "Upoznaj neprijatelja"):
        err("ch1", "title/icon/level title differ from the design")
    return total, positions


def check_foods(used):
    data = load("foods.json")
    keys("foods", data, ["foods"])
    foods = data["foods"]
    if len(foods) < 80:
        err("foods", f"expected >= 80 foods, got {len(foods)}")
    ids, names = set(), {}
    for f in foods:
        w = f"food {f.get('id')}"
        keys(w, f, ["id", "name", "aliases", "score", "icon", "properties", "comment", "source"])
        if not re.match(r"^[a-z][a-z0-9_]*$", str(f.get("id"))):
            err(w, "id must be snake_case")
        if f.get("id") in ids:
            err(w, "duplicate id")
        ids.add(f.get("id"))
        name = text(w, f, "name")
        text(w, f, "comment")
        text(w, f, "source")
        icon(w, f, used)
        s = f.get("score")
        if not isinstance(s, int) or isinstance(s, bool) or not 0 <= s <= 10:
            err(w, f"score must be an int 0..10, got {s!r}")
        props = f.get("properties", [])
        if not 2 <= len(props) <= 4:
            err(w, f"expected 2-4 properties, got {len(props)}")
        for p in props:
            keys(w, p, ["text", "good"])
            text(w, p, "text")
            if not isinstance(p.get("good"), bool):
                err(w, "property 'good' must be a boolean")
        al = f.get("aliases")
        if not isinstance(al, list):
            err(w, "aliases must be a list")
            al = []
        for a in al:
            if not isinstance(a, str) or not a.strip():
                err(w, "empty alias")
        if len(set(al)) != len(al):
            err(w, "duplicate aliases")
        if isinstance(name, str) and fold(name) != name.lower() and fold(name) not in al:
            err(w, f"missing diacritic-free alias '{fold(name)}'")
        if isinstance(name, str):
            for term in [name] + al:
                other = names.setdefault(fold(term), f.get("id"))
                if other != f.get("id") and fold(term) == fold(name):
                    err(w, f"name '{name}' collides with a term of food '{other}'")
        if f.get("comment", "").count(". ") + f.get("comment", "").count("! ") > 0:
            err(w, "comment should be one sentence")
    for need, nm in (("chocolate", "Čokolada"), ("apple", "Jabuka"), ("juice", "Sok")):
        hit = [f for f in foods if f.get("id") == need]
        if not hit or hit[0]["name"] != nm:
            err("foods", f"quick-search food '{need}' ({nm}) missing")
    apple = next((f for f in foods if f.get("id") == "apple"), None)
    if apple and (apple["score"] != 10 or [p["text"] for p in apple["properties"]] != [
            "Izvor vlakana", "Bogato vitaminima", "Jača zube"]):
        err("apple", "differs from the Laboratory design sample")
    return len(foods)


def check_facts():
    data = load("facts.json")
    keys("facts", data, ["facts"])
    facts = data["facts"]
    if len(facts) < 30:
        err("facts", f"expected >= 30 facts, got {len(facts)}")
    seen = set()
    for i, f in enumerate(facts):
        w = f"fact {i}"
        keys(w, f, ["text", "source"])
        t = text(w, f, "text")
        text(w, f, "source")
        if t in seen:
            err(w, "duplicate fact")
        seen.add(t)
    sample = "Sir je super-hrana za zube! On neutralizira kiseline i vraća kalcij tvojim zubima. Grickaj sir za jači osmijeh!"
    if sample not in seen:
        err("facts", "Laboratory sample fact missing")
    return len(facts)


def check_online(used):
    for k in sorted(u for u in used if u not in ILLUSTRATED):
        req = urllib.request.Request(NOTO_URL.format(k), method="HEAD")
        try:
            with urllib.request.urlopen(req, timeout=20) as r:
                ok = r.status == 200
        except Exception:
            ok = False
        if not ok:
            err("online", f"emoji '{k}' not found at {NOTO_URL.format(k)}")


def main():
    used = set()
    q, pos = check_quiz(used)
    n_foods = check_foods(used)
    n_facts = check_facts()
    if "--online" in sys.argv:
        check_online(used)
    emoji = sorted(u for u in used if u not in ILLUSTRATED)
    print(f"quiz: 4 chapters, {q} questions, correct positions {dict(sorted(pos.items()))}")
    print(f"foods: {n_foods}   facts: {n_facts}")
    print(f"icons: {len(used)} distinct ({len(used) - len(emoji)} illustrated, {len(emoji)} Noto emoji)")
    unused = VERIFIED_EMOJI - set(emoji)
    if unused:
        print(f"note: {len(unused)} verified emoji keys are unused")
    if errors:
        print(f"\n{len(errors)} problem(s):")
        for e in errors:
            print("  " + e)
        sys.exit(1)
    print("OK")


if __name__ == "__main__":
    main()
