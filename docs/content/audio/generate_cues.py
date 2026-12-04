"""Generate Brushy's original CC0 sound cues (Python standard library only).

One family, one key: every cue is a soft mallet bell in C major pentatonic (C D E G A), so sounds never
clash when they follow each other. Right answers rise (a fifth), wrong answers fall softly ("bong", never a
buzzer), as in Duolingo and Khan Academy Kids. Everything is under half a second except the jingles. A small
room reverb gives the bells air instead of a bare beep. The app transposes the right-answer cue up the scale
for a run of right answers (see UiSounds), so the file itself stays one sound.
"""

import math
from pathlib import Path
import random
import struct
import wave

RATE = 32_000
RAW = Path(__file__).resolve().parents[3] / "app/src/main/res/raw"

C4, D4, E4, G4, A4 = 261.63, 293.66, 329.63, 392.00, 440.00
C5, D5, E5, G5, A5 = 523.25, 587.33, 659.25, 783.99, 880.00
C6, E6, G6, C7 = 1046.50, 1318.51, 1567.98, 2093.00


def bell(frequency, time, length, bright=1.0, bend=0.0):
    """Mallet bell: warm fundamental, an octave and a faint high partial that die away fast."""
    if not 0 <= time < length:
        return 0.0
    envelope = min(time / 0.003, (length - time) / 0.05, 1)
    # A gentle downward bend makes a cue sound "deflated" (wrong answer).
    phase = math.tau * frequency * (time - bend * time * time / (2 * length))
    tone = math.sin(phase) * math.exp(-7 * time)
    tone += 0.22 * bright * math.sin(2 * phase) * math.exp(-15 * time)
    tone += 0.07 * bright * math.sin(4.07 * phase) * math.exp(-32 * time)
    return envelope * tone


def render(notes, click=0.10, bright=1.0, bend=0.0):
    """notes: (hz, start s, length s, level)."""
    duration = max(start + length for _, start, length, _ in notes) + 0.18
    count = round(duration * RATE)
    dry = [0.0] * count
    noise = random.Random(7)
    for hz, start, length, level in notes:
        first = round(start * RATE)
        for i in range(round(length * RATE)):
            if first + i < count:
                dry[first + i] += level * bell(hz, i / RATE, length, bright, bend)
        # Soft mallet tap: 4 ms of smoothed noise, so the note has a touch, not a synth onset.
        smooth = 0.0
        for i in range(round(0.004 * RATE)):
            smooth += 0.35 * (noise.uniform(-1, 1) - smooth)
            if first + i < count:
                dry[first + i] += click * level * smooth * (1 - i / (0.004 * RATE))
    return room(dry)


def room(dry, mix=0.16):
    """Small, damped room: three parallel feedback combs."""
    wet = [0.0] * len(dry)
    for delay_ms, feedback in ((29.7, 0.5), (37.1, 0.46), (41.3, 0.42)):
        delay = round(delay_ms / 1000 * RATE)
        buffer, damp = [0.0] * len(dry), 0.0
        for i, sample in enumerate(dry):
            back = buffer[i - delay] if i >= delay else 0.0
            damp += 0.4 * (back - damp)
            buffer[i] = sample + feedback * damp
            wet[i] += buffer[i] / 3
    return [d + mix * w for d, w in zip(dry, wet)]


def write_cue(name, samples, peak=0.8):
    top = max(abs(s) for s in samples) or 1.0
    frames = b"".join(struct.pack("<h", round(s / top * peak * 32767)) for s in samples)
    with wave.open(str(RAW / f"{name}.wav"), "wb") as output:
        output.setparams((1, 2, RATE, 0, "NONE", "not compressed"))
        output.writeframes(frames)


if __name__ == "__main__":
    RAW.mkdir(parents=True, exist_ok=True)
    # Brushing (same notes as before, new timbre).
    write_cue("brushy_chime", render([(E5, 0, 0.30, 1)]))
    write_cue("brushy_finish", render([(C5, 0, 0.22, 0.9), (E5, 0.10, 0.22, 0.95), (G5, 0.20, 0.34, 1)]))
    write_cue("brushy_reward_calm", render([(A4, 0, 0.22, 1), (D5, 0.09, 0.30, 0.9)], click=0.04, bright=0.6), peak=0.6)
    write_cue("brushy_reward_milestone", render([
        (C5, 0, 0.22, 0.85), (E5, 0.09, 0.24, 0.9), (G5, 0.18, 0.26, 0.95),
        (C6, 0.29, 0.42, 1), (E5, 0.29, 0.40, 0.5),
    ]))
    # Moments outside brushing (quiz and shop). Short, so they sit with the haptic beat.
    write_cue("brushy_quiz_correct", render([(C6, 0, 0.16, 0.85), (G6, 0.075, 0.30, 1), (G5, 0.075, 0.26, 0.35)]))
    write_cue("brushy_quiz_wrong", render([(E4, 0, 0.17, 1), (C4, 0.12, 0.30, 0.9)], click=0.03, bright=0.35, bend=0.06),
              peak=0.6)
    write_cue("brushy_purchase", render([(G6, 0, 0.10, 0.8), (C7, 0.06, 0.32, 1), (C6, 0.06, 0.20, 0.3)], click=0.14))
    write_cue("brushy_equip", render([(G5, 0, 0.12, 0.8), (C6, 0.05, 0.12, 0.85), (E6, 0.10, 0.26, 1)], click=0.06))
