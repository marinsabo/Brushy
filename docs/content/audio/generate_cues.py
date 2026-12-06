"""Generate Brushy's original CC0 sound cues (Python standard library only).

One family, one key: every cue is a soft mallet bell in C major pentatonic (C D E G A), so sounds never
clash when they follow each other. Right answers are a quick soft-then-bright "dong-ding" a major third up,
like Duolingo's chime; wrong answers fall softly ("bong", never a buzzer), as in Khan Academy Kids. Everything
is under a second except the milestone fanfare. A small room reverb gives the bells air instead of a bare beep.

Brushy's signature is three rising notes, E G C ("da-da-DAA"). The finish sound is the motif, the milestone
fanfare plays it twice and lands on a chord, the calm bedtime finish plays it slowly, and the sleep screen
turns it upside down.

Built for phone speakers, which play almost nothing below 400-500 Hz: notes under that get stronger
harmonics, so the ear still hears the low note (the "missing fundamental"). Each cue is set to a loudness
measured through a simulated phone speaker, plus its place in the mix (MIX), not to a peak level. Run the
script to rewrite res/raw; it prints each cue's length, loudness, peak and how much survives the speaker.
"""

import math
from pathlib import Path
import random
import struct
import wave

RATE = 48_000  # Android mixes at 48 kHz, so cues play without resampling.
RAW = Path(__file__).resolve().parents[3] / "app/src/main/res/raw"

C4, D4, E4, G4, A4 = 261.63, 293.66, 329.63, 392.00, 440.00
C5, D5, E5, G5, A5 = 523.25, 587.33, 659.25, 783.99, 880.00
C6, D6, E6, G6, A6 = 1046.50, 1174.66, 1318.51, 1567.98, 1760.00
C7, E7 = 2093.00, 2637.02

# Loudness through the phone speaker, in dB relative to a zone chime. One table is the whole mix.
REFERENCE = -16.0
MIX = {
    "zone": 0, "halfway": 0, "last_ten": 0, "countdown": -3,
    "brushy_finish": 1, "brushy_reward_milestone": 2, "brushy_reward_calm": -2, "brushy_goodnight": -3,
    "brushy_quiz_correct": -1, "brushy_quiz_correct_2": -1, "brushy_quiz_streak": 0, "brushy_quiz_correct_4": -1,
    "brushy_quiz_perfect": 1, "brushy_quiz_wrong": -3,
    "brushy_coin_tick": -8, "brushy_coin_done": -3,
    "brushy_lab_good": -3, "brushy_lab_bad": -4, "brushy_task_claim": -2,
    "brushy_boop": -2, "brushy_giggle": -2, "brushy_purchase": -1, "brushy_equip": -2,
}


def bell(frequency, time, length, bright=1.0, bend=0.0, decay=7.0, attack=0.003):
    """Mallet bell: warm fundamental, an octave and a faint high partial that die away fast (a lower decay rings on)."""
    if not 0 <= time < length:
        return 0.0
    envelope = min(time / attack, (length - time) / 0.05, 1)
    # A gentle downward bend makes a cue sound "deflated" (wrong answer).
    phase = math.tau * frequency * (time - bend * time * time / (2 * length))
    # Below ~500 Hz a phone speaker drops the fundamental; the 2nd and 3rd harmonics carry the pitch instead.
    body = min(max((560 - frequency) / 300, 0), 1)
    # The fundamental is thinned as well: a speaker can't play it, and it would only use up headroom.
    tone = (1 - 0.5 * body) * math.sin(phase) * math.exp(-decay * time)
    tone += (0.22 * bright + 0.55 * body) * math.sin(2 * phase) * math.exp(-(15 - 8 * body) * time)
    tone += 0.3 * body * math.sin(3 * phase) * math.exp(-12 * time)
    tone += 0.07 * bright * math.sin(4.07 * phase) * math.exp(-32 * time)
    return envelope * tone


def render(notes, click=0.10, bright=1.0, bend=0.0, attack=0.003):
    """notes: (hz, start s, length s, level) or (hz, start s, length s, level, decay)."""
    duration = max(note[1] + note[2] for note in notes) + 0.18
    dry = [0.0] * round(duration * RATE)
    noise = random.Random(7)
    for hz, start, length, level, *decay in notes:
        first = round(start * RATE)
        for i in range(round(length * RATE)):
            if first + i < len(dry):
                dry[first + i] += level * bell(hz, i / RATE, length, bright, bend, *(decay or [7.0]), attack)
        tap(dry, first, click * level, noise)
    return room(dry)


def tap(dry, first, level, noise):
    """Soft mallet tap: 4 ms of smoothed noise, so the note has a touch, not a synth onset."""
    smooth = 0.0
    for i in range(round(0.004 * RATE)):
        smooth += 0.35 * (noise.uniform(-1, 1) - smooth)
        if first + i < len(dry):
            dry[first + i] += level * smooth * (1 - i / (0.004 * RATE))


def glides(chirps, vibrato=0.0):
    """Brushy's own voice: rounded "oo" chirps that slide in pitch. chirps: (from hz, to hz, start s, length s, level)."""
    duration = max(c[2] + c[3] for c in chirps) + 0.15
    dry = [0.0] * round(duration * RATE)
    for f0, f1, start, length, level in chirps:
        first, phase = round(start * RATE), 0.0
        for i in range(round(length * RATE)):
            t = i / RATE
            x = t / length
            # Eased slide, then a little wobble at the top, like a squeaky toy.
            hz = f0 * (f1 / f0) ** (1 - (1 - x) ** 2) * (1 + vibrato * math.sin(math.tau * 16 * t) * x)
            phase += math.tau * hz / RATE
            envelope = min(t / 0.008, 1) * min((length - t) / 0.04, 1) * (1 - 0.35 * x)
            dry[first + i] += level * envelope * (math.sin(phase) + 0.35 * math.sin(2 * phase) + 0.1 * math.sin(3 * phase))
    return room(dry, mix=0.1)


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


def phone(samples):
    """A phone speaker, roughly: two 12 dB/octave high-pass stages at 450 Hz."""
    out = samples
    for _ in range(2):
        w = math.tan(math.pi * 450 / RATE)
        k, q = 1 / (1 + math.sqrt(2) * w + w * w), math.sqrt(2)
        b0, b1, b2 = k, -2 * k, k
        a1, a2 = 2 * (w * w - 1) * k, (1 - q * w + w * w) * k
        x1 = x2 = y1 = y2 = 0.0
        filtered = []
        for x in out:
            y = b0 * x + b1 * x1 + b2 * x2 - a1 * y1 - a2 * y2
            x2, x1, y2, y1 = x1, x, y1, y
            filtered.append(y)
        out = filtered
    return out


def loudness(samples):
    """Gated RMS in dBFS over 10 ms blocks, ignoring blocks 30 dB below the loudest (the tail)."""
    size = RATE // 100
    blocks = [sum(s * s for s in samples[i:i + size]) / size for i in range(0, len(samples) - size + 1, size)]
    top = max(blocks)
    kept = [b for b in blocks if b > top / 1000] or [top]
    return 10 * math.log10(sum(kept) / len(kept) + 1e-12)


def limit(samples, ceiling=0.89):
    """Soft knee above 0.7 so a loud attack never clips; ceiling is -1 dBFS."""
    knee = 0.7
    out = []
    for s in samples:
        a = abs(s)
        if a > knee:
            a = knee + (ceiling - knee) * math.tanh((a - knee) / (ceiling - knee))
        out.append(math.copysign(a, s))
    return out


def trim(samples):
    """Cut the silent tail (below -66 dBFS) and fade the last 5 ms, so files stay small and end cleanly."""
    end = len(samples)
    while end > 1 and abs(samples[end - 1]) < 0.0005:
        end -= 1
    samples = samples[:end]
    fade = min(round(0.005 * RATE), len(samples))
    for i in range(fade):
        samples[-1 - i] *= i / fade
    return samples


def write_cue(name, samples, mix=None):
    target = REFERENCE + MIX[mix or name]
    heard = loudness(phone(samples))
    gain = 10 ** ((target - heard) / 20)
    samples = trim(limit([s * gain for s in samples]))
    frames = b"".join(struct.pack("<h", round(s * 32767)) for s in samples)
    with wave.open(str(RAW / f"{name}.wav"), "wb") as output:
        output.setparams((1, 2, RATE, 0, "NONE", "not compressed"))
        output.writeframes(frames)
    full, through = loudness(samples), loudness(phone(samples))
    peak = 20 * math.log10(max(abs(s) for s in samples))
    print(f"{name:32} {len(samples) / RATE:5.2f} s  phone {through:6.1f} dB  peak {peak:5.1f}  speaker keeps {through - full:5.1f} dB")


def night(notes):
    """Bedtime: the same notes, so the chime still tells the step, with a soft attack and a dark, quiet bell."""
    return render(notes, click=0.02, bright=0.3, attack=0.014)


# Zone chimes climb C major pentatonic, one rung per zone, so the child hears progress at the mirror.
# Pro pranje uses all eight rungs and G6 for the chewing surfaces; the normal timer uses C E G C (1, 3, 4, 6).
ZONES = [C5, D5, E5, G5, A5, C6, D6, E6, G6]


def zone(hz):
    return [(hz, 0, 0.34, 1), (hz * 2, 0, 0.18, 0.12, 12)]


# Halfway rocks like a seesaw at its middle (G-C-G); ten seconds left runs up quickly; the last three
# seconds tick up to the finish motif, which starts on E a step below.
HALFWAY = [(G5, 0, 0.16, 0.85), (C6, 0.12, 0.16, 1), (G5, 0.24, 0.32, 0.85)]
LAST_TEN = [(G5, 0, 0.10, 0.7), (A5, 0.06, 0.10, 0.75), (C6, 0.12, 0.10, 0.8), (E6, 0.18, 0.34, 1, 6)]
COUNTDOWN = {3: G5, 2: A5, 1: C6}


def countdown(hz):
    return [(hz, 0, 0.12, 1, 14)]


if __name__ == "__main__":
    RAW.mkdir(parents=True, exist_ok=True)
    for old in ("brushy_chime",):
        (RAW / f"{old}.wav").unlink(missing_ok=True)

    # Brushing guidance, each with a bedtime twin.
    for step, hz in enumerate(ZONES, start=1):
        write_cue(f"brushy_zone_{step}", render(zone(hz)), mix="zone")
        write_cue(f"brushy_zone_{step}_night", night(zone(hz)), mix="zone")
    write_cue("brushy_halfway", render(HALFWAY), mix="halfway")
    write_cue("brushy_halfway_night", night(HALFWAY), mix="halfway")
    write_cue("brushy_last_ten", render(LAST_TEN, click=0.12), mix="last_ten")
    write_cue("brushy_last_ten_night", night(LAST_TEN), mix="last_ten")
    for left, hz in COUNTDOWN.items():
        write_cue(f"brushy_countdown_{left}", render(countdown(hz), click=0.25, bright=0.5), mix="countdown")
        write_cue(f"brushy_countdown_{left}_night", night(countdown(hz)), mix="countdown")

    # Brushy's motif, E G C: the finish, the calm bedtime finish, the fanfare and the sleep screen.
    write_cue("brushy_finish", render([
        (E5, 0, 0.16, 0.85), (G5, 0.11, 0.16, 0.9), (C6, 0.22, 0.55, 1, 4), (G5, 0.22, 0.45, 0.35, 4), (E5, 0.22, 0.45, 0.3, 4),
    ]))
    write_cue("brushy_reward_calm", render([
        (E5, 0, 0.26, 0.8), (G5, 0.2, 0.26, 0.85), (C6, 0.4, 0.6, 1, 3.5), (C5, 0.4, 0.5, 0.35, 3.5),
    ], click=0.02, bright=0.35, attack=0.014))
    # Fanfare at 112 bpm: the motif in eighths, then again an octave up landing on a ringing C chord over a
    # soft G-to-C bass (V to I).
    eighth = 60 / 112 / 2
    land = 4 * eighth
    write_cue("brushy_reward_milestone", render([
        (E5, 0, 0.2, 0.75), (G5, eighth, 0.2, 0.8), (C6, 2 * eighth, 0.24, 0.85),
        (E6, 3 * eighth, 0.12, 0.7), (G6, 3.5 * eighth, 0.14, 0.75),
        (G4, 0, 3 * eighth, 0.35, 3),
        (C7, land, 1.3, 0.9, 2.2), (G6, land, 1.2, 0.45, 2.5), (E6, land, 1.2, 0.5, 2.5), (C6, land, 1.2, 0.55, 2.5),
        (G5, land, 1.2, 0.4, 2.5), (C5, land, 1.2, 0.45, 2.5), (C4, land, 1.2, 0.5, 2.5),
    ]))
    # Sleep screen: the motif upside down and slow (C G E), settling on a low C.
    write_cue("brushy_goodnight", render([
        (C6, 0, 0.4, 0.8, 3), (G5, 0.3, 0.4, 0.8, 3), (E5, 0.6, 0.5, 0.85, 3), (C5, 0.9, 0.9, 0.9, 2.2),
    ], click=0.01, bright=0.25, attack=0.02))

    # Moments outside brushing (quiz and shop). Short, so they sit with the haptic beat.
    # Right answers in a run: "dong-ding", the first note short and soft, the second brighter and ringing.
    # A run climbs the C chord one rung per answer (C-E, E-G, G-C, C-E, E-G-C).
    write_cue("brushy_quiz_correct", render([(C5, 0, 0.14, 0.7), (E5, 0.07, 0.34, 1)]))
    write_cue("brushy_quiz_correct_2", render([(E5, 0, 0.14, 0.7), (G5, 0.07, 0.34, 1)]))
    write_cue("brushy_quiz_streak", render([
        (G5, 0, 0.14, 0.7), (C6, 0.07, 0.50, 1, 5), (E5, 0.07, 0.45, 0.4, 5), (C5, 0.07, 0.45, 0.45, 5),
    ], click=0.12))
    write_cue("brushy_quiz_correct_4", render([(C6, 0, 0.14, 0.7), (E6, 0.07, 0.34, 1)]))
    write_cue("brushy_quiz_perfect", render([
        (E6, 0, 0.10, 0.7), (G6, 0.06, 0.10, 0.8),
        (C7, 0.12, 0.70, 1, 4), (G6, 0.12, 0.60, 0.5, 4), (E6, 0.12, 0.60, 0.45, 4), (C6, 0.12, 0.60, 0.5, 4),
        (C5, 0.12, 0.60, 0.5, 4),
    ], click=0.12))
    # Falls a third, low and dull; the body harmonics keep it audible on a phone.
    write_cue("brushy_quiz_wrong", render([(E4, 0, 0.17, 1), (C4, 0.12, 0.30, 0.9)], click=0.03, bright=0.35, bend=0.06))
    # Coins counting up: a tiny high tink the app plays up the pentatonic scale (C6 to C7), quiet so a dozen
    # in a row stay a sparkle, then a two-note clink when the number lands.
    write_cue("brushy_coin_tick", render([(C6, 0, 0.07, 1), (C7, 0, 0.05, 0.25)], click=0.15, bright=0.6))
    write_cue("brushy_coin_done", render([(G6, 0, 0.08, 0.8), (C7, 0.045, 0.30, 1), (E6, 0.045, 0.25, 0.4)], click=0.18))
    # Laboratorij verdict, softer than a quiz answer because nothing is being graded: a quick rolled C chord
    # ("mm-hm!") for tooth-friendly food, a low soft G-E dip ("hmm") for sugary food.
    write_cue("brushy_lab_good", render([(C5, 0, 0.30, 0.7), (E5, 0.05, 0.30, 0.8), (G5, 0.10, 0.36, 1)], click=0.06))
    write_cue("brushy_lab_bad", render([(G4, 0, 0.20, 0.9), (E4, 0.16, 0.36, 1)], click=0.02, bright=0.3, bend=0.03))
    # Claiming a weekly task: a light sparkle up the C chord, a quieter cousin of the quiz streak.
    write_cue("brushy_task_claim", render([
        (C6, 0, 0.08, 0.6), (E6, 0.04, 0.08, 0.65), (G6, 0.08, 0.10, 0.7), (C7, 0.12, 0.40, 0.8, 5), (E6, 0.12, 0.35, 0.35, 5),
    ], click=0.1))
    write_cue("brushy_purchase", render([(G6, 0, 0.10, 0.8), (C7, 0.06, 0.32, 1), (C6, 0.06, 0.20, 0.3)], click=0.14))
    write_cue("brushy_equip", render([(G5, 0, 0.12, 0.8), (C6, 0.05, 0.12, 0.85), (E6, 0.10, 0.26, 1)], click=0.06))

    # Poking Brushy: a squeaky "boop" sliding up a fifth with a wobble at the top. The app raises it one rung
    # per quick poke; the fifth quick poke makes him giggle (five little chirps tumbling down).
    write_cue("brushy_boop", glides([(D5, A5, 0, 0.17, 1)], vibrato=0.02))
    write_cue("brushy_giggle", glides([
        (E6, C6, 0, 0.07, 0.9), (D6, A5, 0.09, 0.07, 0.95), (C6, G5, 0.18, 0.07, 1), (A5, E5, 0.27, 0.08, 0.95),
        (G5, D5, 0.37, 0.12, 0.9),
    ], vibrato=0.01))
