"""Schritt- und Blockklänge fürs Beta-Land, komplett selbst erzeugt (keine Mojang-Aufnahmen).
Aufruf: uv run --with numpy --with soundfile tools/beta-sounds.py"""
import pathlib
import numpy as np
import soundfile as sf

RATE = 44100
OUT = pathlib.Path(__file__).parent.parent / "src/main/resources/assets/lostchapters/sounds/beta"


def band(rng, n, low, high):
    """Rauschen mit weichen Flanken zwischen low und high Hz."""
    f = np.maximum(np.fft.rfftfreq(n, 1 / RATE), 1)
    gain = 1 / np.sqrt((1 + (low / f) ** 6) * (1 + (f / high) ** 6))
    x = np.fft.irfft(np.fft.rfft(rng.standard_normal(n)) * gain, n)
    return x / np.abs(x).max()


def grains(rng, length, count, low, high, ms, times):
    """Viele kurze Knirscher: jeder ein abklingendes Rauschen in eigener Tonlage."""
    out = np.zeros(int(length * RATE))
    for t in times(rng, count):
        n = int(RATE * rng.uniform(*ms) / 1000)
        centre = np.exp(rng.uniform(np.log(low), np.log(high)))
        g = band(rng, n * 2, centre * 0.7, centre * 1.4)[:n] * np.exp(-np.linspace(0, 5, n)) * rng.uniform(0.2, 1) ** 2
        i = int(np.clip(t, 0, length - 0.03) * RATE)
        g = g[: len(out) - i]
        out[i : i + len(g)] += g
    return out / np.abs(out).max()


def knock(rng, length, modes, click):
    """Harter Schlag: gedämpfte, rauhe Eigentöne plus kurzer Klick."""
    t = np.arange(int(length * RATE)) / RATE
    out = sum(a * band(rng, len(t), f * 0.8, f * 1.2) * np.exp(-t / d) for f, d, a in modes)
    out = out / np.abs(out).max() + click * band(rng, len(t), 900, 5000) * np.exp(-t / 0.004)
    return out / np.abs(out).max()


def step(rng, n):
    """Zeitpunkte eines Tritts: Ferse, dann Ballen."""
    return np.concatenate([rng.gamma(2, 0.012, n // 2), rng.uniform(0.05, 0.08) + rng.gamma(2, 0.018, n - n // 2)])


def pad(x, length):
    return np.pad(x, (0, int(length * RATE) - len(x)))


SOUNDS = {
    "grass": (0.22, lambda r: grains(r, 0.26, 70, 1800, 7000, (6, 22), step) + 0.25 * pad(knock(r, 0.08, [(110, 0.018, 1)], 0), 0.26)),
    "gravel": (0.42, lambda r: grains(r, 0.28, 55, 700, 4200, (4, 16), step) + 0.45 * pad(knock(r, 0.08, [(95, 0.02, 1)], 0), 0.28)),
    "sand": (0.32, lambda r: 0.6 * band(r, int(0.22 * RATE), 900, 4800) * np.hanning(int(0.22 * RATE)) ** 1.5 + 0.5 * grains(r, 0.22, 40, 1200, 5000, (5, 15), step)),
    "stone": (0.42, lambda r: knock(r, 0.14, [(240, 0.012, 1), (610, 0.009, 0.7), (1450, 0.006, 0.4)], 0.55) + 0.12 * pad(grains(r, 0.12, 12, 900, 3500, (3, 9), step), 0.14)),
    "wood": (0.48, lambda r: knock(r, 0.2, [(165, 0.030, 1), (330, 0.022, 0.7), (560, 0.014, 0.45), (980, 0.008, 0.25)], 0.3)),
}

OUT.mkdir(parents=True, exist_ok=True)
for number, (name, (peak, make)) in enumerate(SOUNDS.items()):
    for i in range(1, 5):
        x = make(np.random.default_rng([number, i]))
        ramp = np.minimum(1, np.minimum(np.arange(len(x)) / 40, np.arange(len(x))[::-1] / 600))  # ohne Knacken an Anfang und Ende
        x = x * ramp
        sf.write(OUT / f"{name}{i}.ogg", x / np.abs(x).max() * peak, RATE, format="OGG", subtype="VORBIS")
# Für alles, was damals lautlos war.
sf.write(OUT / "silence.ogg", np.zeros(RATE // 20), RATE, format="OGG", subtype="VORBIS")
