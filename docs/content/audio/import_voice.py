"""Imports Brushy's voice recordings into app/src/main/res/raw/ (docs/content/audio/VOICE_SCRIPT.md).

Run from the project root:

    python3 -I docs/content/audio/import_voice.py ~/recordings   # import a folder
    python3 -I docs/content/audio/import_voice.py --check        # only list what is still missing

The names come from the tables in VOICE_SCRIPT.md, so the script and the app's list can't drift apart
(VoiceScriptTest checks the app side). Each file is trimmed of leading and trailing silence, levelled
to the same loudness and saved as mono OGG Vorbis, or as WAV when this ffmpeg has no Vorbis encoder.
"""

import re
import shutil
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[3]
SCRIPT = ROOT / "docs/content/audio/VOICE_SCRIPT.md"
RAW = ROOT / "app/src/main/res/raw"
PREFIX = "brushy_voice_"
AUDIO = {".wav", ".m4a", ".mp3", ".ogg", ".oga", ".opus", ".aac", ".flac", ".3gp", ".amr", ".webm"}
# Trim silence quieter than -45 dB at both ends, then level to -16 LUFS with peaks under -1.5 dBTP.
TRIM = "silenceremove=start_periods=1:start_threshold=-45dB:start_silence=0.08"
FILTER = f"{TRIM},areverse,{TRIM},areverse,loudnorm=I=-16:TP=-1.5:LRA=11"


def expected() -> list[str]:
    rows = re.findall(r"^\| `(brushy_voice_[a-z_]+)\.ogg`", SCRIPT.read_text(encoding="utf-8"), re.M)
    return list(dict.fromkeys(rows))


def present() -> set[str]:
    return {p.stem for p in RAW.glob(f"{PREFIX}*") if p.suffix in {".ogg", ".wav"}}


def report(names: list[str]) -> None:
    have = present()
    missing = [n for n in names if n not in have]
    print(f"{len(names) - len(missing)}/{len(names)} recordings in res/raw.")
    if missing:
        print("Still missing:")
        for name in missing:
            print(f"  {name}")


def canonical(path: Path, names: set[str]) -> str | None:
    stem = path.stem.lower().replace("-", "_").replace(" ", "_")
    if stem.endswith(".ogg") or stem.endswith(".wav"):
        stem = stem[:-4]
    name = stem if stem.startswith(PREFIX) else PREFIX + stem
    return name if name in names else None


def has_vorbis(ffmpeg: str) -> bool:
    out = subprocess.run([ffmpeg, "-hide_banner", "-encoders"], capture_output=True, text=True).stdout
    return "libvorbis" in out


def duration(ffmpeg: str, path: Path) -> str:
    err = subprocess.run([ffmpeg, "-hide_banner", "-i", str(path)], capture_output=True, text=True).stderr
    match = re.search(r"Duration: (\d+):(\d+):(\d+\.\d+)", err)
    if not match:
        return "?"
    h, m, s = match.groups()
    return f"{int(h) * 3600 + int(m) * 60 + float(s):.1f} s".replace(".", ",")


def main(argv: list[str]) -> int:
    names = expected()
    if not names:
        print(f"No recording names found in {SCRIPT}.")
        return 1
    if argv == ["--check"]:
        report(names)
        return 0
    if len(argv) != 1 or not Path(argv[0]).expanduser().is_dir():
        print(__doc__)
        return 2
    ffmpeg = shutil.which("ffmpeg")
    if ffmpeg is None:
        print("ffmpeg is not installed. Install it with: sudo apt install ffmpeg")
        return 1
    vorbis = has_vorbis(ffmpeg)
    folder = Path(argv[0]).expanduser()
    known = set(names)
    unknown, failed, seen = [], [], set()
    for source in sorted(p for p in folder.iterdir() if p.suffix.lower() in AUDIO):
        name = canonical(source, known)
        if name is None:
            unknown.append(source.name)
            continue
        if name in seen:
            print(f"Two files for {name}; keeping the first, skipping {source.name}.")
            continue
        seen.add(name)
        target = RAW / f"{name}.{'ogg' if vorbis else 'wav'}"
        codec = ["-c:a", "libvorbis", "-q:a", "5"] if vorbis else ["-c:a", "pcm_s16le"]
        result = subprocess.run(
            [ffmpeg, "-hide_banner", "-loglevel", "error", "-y", "-i", str(source),
             "-af", FILTER, "-ac", "1", "-ar", "44100", *codec, str(target)],
            capture_output=True, text=True,
        )
        if result.returncode != 0:
            failed.append(f"{source.name}: {result.stderr.strip()}")
            continue
        # Android allows one file per resource name, so an older recording in the other format goes.
        for old in RAW.glob(f"{name}.*"):
            if old != target:
                old.unlink()
        print(f"  {source.name} -> {target.name} ({duration(ffmpeg, target)})")
    if unknown:
        print("Not imported, the name matches no line in VOICE_SCRIPT.md:")
        for name in unknown:
            print(f"  {name}")
    if failed:
        print("Could not convert:")
        for line in failed:
            print(f"  {line}")
    report(names)
    return 1 if failed else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
