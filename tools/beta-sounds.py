"""Schritt- und Blockklänge fürs Beta-Land, komplett selbst erzeugt (keine Mojang-Aufnahmen).
Aufruf: uv run --with numpy --with soundfile tools/beta-sounds.py"""
import pathlib
import numpy as np
import soundfile as sf

RATE = 44100
OUT = pathlib.Path(__file__).parent.parent / "src/main/resources/assets/lostchapters/sounds/beta"


def tilt(rng, n, low, mid, high):
    """Rauschen mit Schwerpunkt um mid, das nach low und high hin ausläuft."""
    f = np.maximum(np.fft.rfftfreq(n, 1 / RATE), 1)
    width = np.where(f < mid, np.log(mid / low), np.log(high / mid)) / 1.28
    gain = np.exp(-((np.log(f / mid) / width) ** 2) / 4) / np.sqrt(f)
    x = np.fft.irfft(np.fft.rfft(rng.standard_normal(n)) * gain, n)
    return x / np.abs(x).max()


def rustle(rng, length, spectrum, count, ms, spread, floor):
    """Rascheln und Knirschen: ein Rauschen, das in vielen kurzen Stößen aufgeht. Vorn dicht, nach hinten ausgedünnt."""
    n = int(length * RATE)
    env = np.zeros(n)
    for t in rng.gamma(1.6, spread, count):
        i, w = int(min(t, length - 0.03) * RATE), int(rng.uniform(*ms) * RATE / 1000)
        env[i : i + w] += (np.exp(-np.linspace(0, 4, w)) * rng.uniform(0.15, 1) ** 2)[: n - i]
    env += floor * env.max() * np.exp(-np.arange(n) / RATE / (spread * 2))
    x = tilt(rng, n, *spectrum) * env
    return x / np.abs(x).max()


def tap(rng, length, spectrum, decay):
    """Kurzer, dumpfer Schlag wie auf Stein oder Holz."""
    n = int(length * RATE)
    x = tilt(rng, n, *spectrum) * np.exp(-np.arange(n) / RATE / decay)
    return x / np.abs(x).max()


# Lautstärke, Länge und Klangfarbe sind an der Beta gemessen, die Klänge selbst sind neu.
SOUNDS = {
    "grass": (0.76, lambda r: rustle(r, 0.5, (450, 2100, 7200), 38, (5, 30), 0.06, 0.08)),
    "gravel": (0.86, lambda r: rustle(r, 0.4, (1500, 2300, 4200), 20, (3, 14), 0.028, 0.05)),
    "sand": (0.08, lambda r: rustle(r, 0.31, (680, 4100, 10400), 60, (15, 40), 0.05, 0.5)),
    "stone": (0.60, lambda r: tap(r, 0.2, (190, 350, 600), 0.010)),
    "wood": (0.66, lambda r: tap(r, 0.25, (135, 255, 480), 0.018)),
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
