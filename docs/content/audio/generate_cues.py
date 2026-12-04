"""Generate Brushy's original CC0 sound cues (Python standard library only).

One family, one key: every cue is a soft mallet bell in C major pentatonic (C D E G A), so sounds never
clash when they follow each other. Right answers are a quick soft-then-bright "dong-ding" a major third up,
like Duolingo's chime; wrong answers fall softly ("bong", never a buzzer), as in Khan Academy Kids. Everything is under half a second except the jingles. A small
room reverb gives the bells air instead of a bare beep. A run of right answers climbs the C major chord one
rung per answer (C-E, E-G, G-C, C-E, E-G-C): the 3rd lands on C an octave up, the 5th (a perfect quiz) on C
two octaves up with a full chord.
"""

import math
from pathlib import Path
import random
import struct
import wave

RATE = 32_000
RAW = Path(__file__).resolve().parents[3] / "app/src/main/res/raw"

C3, G3 = 130.81, 196.00
C4, D4, E4, G4, A4 = 261.63, 293.66, 329.63, 392.00, 440.00
C5, D5, E5, G5, A5 = 523.25, 587.33, 659.25, 783.99, 880.00
C6, E6, G6, C7, E7 = 1046.50, 1318.51, 1567.98, 2093.00, 2637.02


def bell(frequency, time, length, bright=1.0, bend=0.0, decay=7.0):
    """Mallet bell: warm fundamental, an octave and a faint high partial that die away fast (a lower decay rings on)."""
    if not 0 <= time < length:
        return 0.0
    envelope = min(time / 0.003, (length - time) / 0.05, 1)
    # A gentle downward bend makes a cue sound "deflated" (wrong answer).
    phase = math.tau * frequency * (time - bend * time * time / (2 * length))
    tone = math.sin(phase) * math.exp(-decay * time)
    tone += 0.22 * bright * math.sin(2 * phase) * math.exp(-15 * time)
    tone += 0.07 * bright * math.sin(4.07 * phase) * math.exp(-32 * time)
    return envelope * tone


def render(notes, click=0.10, bright=1.0, bend=0.0):
    """notes: (hz, start s, length s, level) or (hz, start s, length s, level, decay)."""
    duration = max(note[1] + note[2] for note in notes) + 0.18
    count = round(duration * RATE)
    dry = [0.0] * count
    noise = random.Random(7)
    for hz, start, length, level, *decay in notes:
        first = round(start * RATE)
        for i in range(round(length * RATE)):
            if first + i < count:
                dry[first + i] += level * bell(hz, i / RATE, length, bright, bend, *decay)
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
    # Fanfare, "ta-ta-ra-ta ... taaa" at 112 bpm: two eighths (G C), two sixteenths (E G), an eighth's rest,
    # then a long C chord that rings on. A soft G bass under the run resolves to C under the chord (V to I).
    eighth = 60 / 112 / 2
    land = 4 * eighth
    write_cue("brushy_reward_milestone", render([
        (G4, 0, 0.24, 0.75), (C5, eighth, 0.24, 0.8), (E5, 2 * eighth, 0.13, 0.8), (G5, 2.5 * eighth, 0.16, 0.85),
        (G3, 0, 3 * eighth, 0.35, 3),
        (C6, land, 1.3, 1, 2.2), (G5, land, 1.2, 0.5, 2.5), (E5, land, 1.2, 0.5, 2.5), (C5, land, 1.2, 0.45, 2.5),
        (C3, land, 1.2, 0.55, 2.5), (C7, land, 0.8, 0.18, 4),
    ]))
    # Moments outside brushing (quiz and shop). Short, so they sit with the haptic beat.
    # Right answers in a run: "dong-ding", the first note short and soft, the second brighter and ringing.
    write_cue("brushy_quiz_correct", render([(C5, 0, 0.14, 0.7), (E5, 0.07, 0.34, 1)]))
    write_cue("brushy_quiz_correct_2", render([(E5, 0, 0.14, 0.7), (G5, 0.07, 0.34, 1)]))
    # Third in a row: the climb lands on C, an octave above the start, over a soft C chord ("click").
    write_cue("brushy_quiz_streak", render([
        (G5, 0, 0.14, 0.7), (C6, 0.07, 0.50, 1, 5), (E5, 0.07, 0.45, 0.4, 5), (C5, 0.07, 0.45, 0.45, 5),
    ], click=0.12))
    write_cue("brushy_quiz_correct_4", render([(C6, 0, 0.14, 0.7), (E6, 0.07, 0.34, 1)]))
    # Five in a row (a perfect quiz): E-G run up to C two octaves above the start, over a full ringing chord.
    write_cue("brushy_quiz_perfect", render([
        (E6, 0, 0.10, 0.7), (G6, 0.06, 0.10, 0.8),
        (C7, 0.12, 0.70, 1, 4), (G6, 0.12, 0.60, 0.5, 4), (E6, 0.12, 0.60, 0.45, 4), (C6, 0.12, 0.60, 0.5, 4),
        (C5, 0.12, 0.60, 0.5, 4),
    ], click=0.12))
    write_cue("brushy_quiz_wrong", render([(E4, 0, 0.17, 1), (C4, 0.12, 0.30, 0.9)], click=0.03, bright=0.35, bend=0.06),
              peak=0.6)
    # Coins counting up: a tiny high tink the app plays up the pentatonic scale (C6 to C7), quiet so a dozen
    # in a row stay a sparkle, then a two-note clink when the number lands.
    write_cue("brushy_coin_tick", render([(C6, 0, 0.07, 1), (C7, 0, 0.05, 0.25)], click=0.15, bright=0.6), peak=0.35)
    write_cue("brushy_coin_done", render([(G6, 0, 0.08, 0.8), (C7, 0.045, 0.30, 1), (E6, 0.045, 0.25, 0.4)], click=0.18), peak=0.6)
    # Laboratorij verdict, softer than a quiz answer because nothing is being graded: a quick rolled C chord
    # ("mm-hm!") for tooth-friendly food, a low soft G-E dip ("hmm") for sugary food.
    write_cue("brushy_lab_good", render([(C5, 0, 0.30, 0.7), (E5, 0.05, 0.30, 0.8), (G5, 0.10, 0.36, 1)], click=0.06), peak=0.55)
    write_cue("brushy_lab_bad", render([(G4, 0, 0.20, 0.9), (E4, 0.16, 0.36, 1)], click=0.02, bright=0.3, bend=0.03), peak=0.45)
    # Claiming a weekly task: a light sparkle up the C chord, a quieter cousin of the quiz streak.
    write_cue("brushy_task_claim", render([
        (C6, 0, 0.08, 0.6), (E6, 0.04, 0.08, 0.65), (G6, 0.08, 0.10, 0.7), (C7, 0.12, 0.40, 0.8, 5), (E6, 0.12, 0.35, 0.35, 5),
    ], click=0.1), peak=0.6)
    # Poking Brushy: a round "boop" that slides up a fifth (a negative bend rises).
    write_cue("brushy_boop", render([(G4, 0, 0.16, 1)], click=0.02, bright=0.25, bend=-0.5), peak=0.6)
    write_cue("brushy_purchase", render([(G6, 0, 0.10, 0.8), (C7, 0.06, 0.32, 1), (C6, 0.06, 0.20, 0.3)], click=0.14))
    write_cue("brushy_equip", render([(G5, 0, 0.12, 0.8), (C6, 0.05, 0.12, 0.85), (E6, 0.10, 0.26, 1)], click=0.06))
