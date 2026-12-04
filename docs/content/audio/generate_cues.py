"""Generate Brushy's original CC0 bell cues (Python standard library only)."""

import math
from pathlib import Path
import struct
import wave

RATE = 16_000
RAW = Path(__file__).resolve().parents[3] / "app/src/main/res/raw"


def bell_sample(frequency, time, length):
    if not 0 <= time < length:
        return 0
    envelope = min(time / 0.012, (length - time) / 0.06, 1)
    fundamental = math.sin(math.tau * frequency * time) * math.exp(-9 * time)
    overtone = math.sin(math.tau * frequency * 2.01 * time) * math.exp(-18 * time)
    return 0.45 * envelope * (fundamental + 0.16 * overtone)


def soft_sample(frequency, time, length):
    """A rounder, overtone-free tone for the gentle wrong-answer cue."""
    if not 0 <= time < length:
        return 0
    envelope = min(time / 0.02, (length - time) / 0.08, 1)
    return 0.4 * envelope * math.sin(math.tau * frequency * time) * math.exp(-7 * time)


def write_cue(name, notes, sample=bell_sample):
    duration = max(start + length for _, start, length in notes)
    samples = bytearray()
    for frame in range(round(duration * RATE)):
        value = sum(sample(hz, frame / RATE - start, length) for hz, start, length in notes)
        samples.extend(struct.pack("<h", round(value * 32767)))
    with wave.open(str(RAW / f"{name}.wav"), "wb") as output:
        output.setparams((1, 2, RATE, 0, "NONE", "not compressed"))
        output.writeframes(samples)


if __name__ == "__main__":
    RAW.mkdir(parents=True, exist_ok=True)
    write_cue("brushy_chime", [(659.25, 0, 0.27)])
    write_cue("brushy_finish", [(523.25, 0, 0.20), (659.25, 0.10, 0.20), (783.99, 0.20, 0.28)])
    write_cue("brushy_reward_calm", [(440, 0, 0.20), (587.33, 0.08, 0.22)])
    write_cue("brushy_reward_milestone", [
        (523.25, 0, 0.22), (659.25, 0.09, 0.24), (783.99, 0.18, 0.26),
        (1046.50, 0.29, 0.34), (659.25, 0.29, 0.32),
    ])
    # Moments outside brushing (quiz and shop). Short, so they sit under the haptic beat.
    write_cue("brushy_quiz_correct", [(1318.51, 0, 0.16), (1760.00, 0.07, 0.26)])
    write_cue("brushy_quiz_wrong", [(392.00, 0, 0.18), (329.63, 0.12, 0.26)], sample=soft_sample)
    write_cue("brushy_purchase", [(1975.53, 0, 0.12), (2637.02, 0.06, 0.30)])
    write_cue("brushy_equip", [(880.00, 0, 0.12), (1108.73, 0.05, 0.12), (1318.51, 0.10, 0.24)])
