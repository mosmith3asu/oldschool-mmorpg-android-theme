#!/usr/bin/env python3
"""Synthesize the launcher's sound effects (DESIGN.md §7.4).

    python3 design/tools/sfx.py

Every sound is generated here from sine waves and seeded noise, so the files are original,
reproducible and need no third-party samples (ADR 0002). Writes 16-bit mono WAVs to
core/designsystem/src/main/res/raw/. Sounds are off by default and never play in silent or
vibrate mode (core/designsystem Feedback.kt).
"""

from __future__ import annotations

import math
import random
import struct
import wave
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
OUT = ROOT / "core" / "designsystem" / "src" / "main" / "res" / "raw"
RATE = 22_050
PEAK = 0.5  # about -6 dBFS: present but never loud


def env(t: float, attack: float, decay: float) -> float:
    """Linear attack, exponential decay."""
    if t < attack:
        return t / attack
    return math.exp(-(t - attack) / decay)


def noise(seed: int):
    rnd = random.Random(seed)
    low = 0.0
    while True:
        # One-pole low-pass keeps the noise woody instead of hissy.
        low += 0.35 * (rnd.uniform(-1, 1) - low)
        yield low


def use(t: float, n) -> float:
    """A short wooden 'tock' when an item is used (app opened)."""
    tone = math.sin(2 * math.pi * 880 * t) + 0.4 * math.sin(2 * math.pi * 1760 * t)
    return 0.7 * tone * env(t, 0.002, 0.018) + 0.5 * next(n) * env(t, 0.001, 0.006)


def tab(t: float, n) -> float:
    """A soft stone tap when switching panels."""
    tone = math.sin(2 * math.pi * 420 * t)
    return 0.6 * tone * env(t, 0.002, 0.020) + 0.7 * next(n) * env(t, 0.001, 0.010)


def move(t: float, n) -> float:
    """An item set down in a new slot: two quick thuds, the second softer."""
    out = 0.0
    for start, gain in ((0.0, 1.0), (0.055, 0.55)):
        u = t - start
        if u >= 0:
            freq = 190 - 60 * min(u / 0.05, 1)
            out += gain * (math.sin(2 * math.pi * freq * u) * env(u, 0.003, 0.030) + 0.6 * next(n) * env(u, 0.001, 0.012))
    return 0.8 * out


def remove(t: float, n) -> float:
    """A falling swish when an item is dropped out of the inventory."""
    freq = 620 * math.exp(-t / 0.08) + 160
    sweep = math.sin(2 * math.pi * freq * t)
    return (0.5 * sweep + 0.5 * next(n)) * env(t, 0.010, 0.060)


SOUNDS = {
    "sfx_use": (use, 0.09, 11),
    "sfx_tab": (tab, 0.07, 23),
    "sfx_move": (move, 0.16, 37),
    "sfx_remove": (remove, 0.22, 41),
}


def render(fn, seconds: float, seed: int) -> list[float]:
    n = noise(seed)
    samples = [fn(i / RATE, n) for i in range(int(seconds * RATE))]
    top = max(abs(s) for s in samples) or 1.0
    fade = int(0.005 * RATE)  # no click at the end
    for i in range(fade):
        samples[-1 - i] *= i / fade
    return [PEAK * s / top for s in samples]


def write(path: Path, samples: list[float]) -> None:
    with wave.open(str(path), "wb") as w:
        w.setnchannels(1)
        w.setsampwidth(2)
        w.setframerate(RATE)
        w.writeframes(b"".join(struct.pack("<h", int(max(-1, min(1, s)) * 32767)) for s in samples))


if __name__ == "__main__":
    OUT.mkdir(parents=True, exist_ok=True)
    for name, (fn, seconds, seed) in SOUNDS.items():
        write(OUT / f"{name}.wav", render(fn, seconds, seed))
    print(f"{len(SOUNDS)} sounds written to {OUT.relative_to(ROOT)}")
