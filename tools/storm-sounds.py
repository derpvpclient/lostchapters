"""Klänge des Gewitter-Updates, komplett selbst erzeugt (keine Mojang-Aufnahmen). Schreibt die .ogg und die Einträge in sounds.json.
Aufruf: uv run --with numpy --with soundfile tools/storm-sounds.py"""
import json
import pathlib
import numpy as np
import soundfile as sf

RATE = 44100
ASSETS = pathlib.Path(__file__).parent.parent / "src/main/resources/assets/lostchapters"
OUT = ASSETS / "sounds/storm"


def time(length):
    return np.arange(int(length * RATE)) / RATE


def noise(rng, n, low, high):
    """Rauschen zwischen low und high Hertz mit weichen Rändern."""
    f = np.maximum(np.fft.rfftfreq(n, 1 / RATE), 1)
    gain = 1 / (1 + (low / f) ** 4) / (1 + (f / high) ** 4) / np.sqrt(f)
    x = np.fft.irfft(np.fft.rfft(rng.standard_normal(n)) * gain, n)
    return x / np.abs(x).max()


def norm(x, level=0.8):
    n = min(len(x) // 2, 200)
    x = x - x.mean()
    x[-n:] *= np.linspace(1, 0, n)
    x[:20] *= np.linspace(0, 1, 20)
    return x / np.abs(x).max() * level


def sweep(f):
    return np.sin(2 * np.pi * np.cumsum(f) / RATE)


def drum(rng, pitch, decay, bend=0.6, snap=0.35, ring=()):
    """Fellschlag: fallende Tonhöhe, Schlaggeräusch, dazu Obertöne des Kessels."""
    t = time(decay * 5)
    x = sweep(pitch * (1 + bend * np.exp(-t / 0.035))) * np.exp(-t / decay)
    x += 0.35 * sweep(pitch * 1.59 * (1 + bend * np.exp(-t / 0.03))) * np.exp(-t / decay * 1.8)
    for mult, amp in ring:
        x += amp * np.sin(2 * np.pi * pitch * mult * t) * np.exp(-t / decay * 1.3)
    x += snap * noise(rng, len(t), 200, 3500) * np.exp(-t / 0.02)
    return x


def crackle(rng, length, count, high=9000):
    n = int(length * RATE)
    x = np.zeros(n)
    for at in np.sort(rng.uniform(0, length * 0.9, count)):
        i, w = int(at * RATE), int(rng.uniform(0.002, 0.012) * RATE)
        burst = noise(rng, w, 1200, high) * np.exp(-np.linspace(0, 5, w)) * rng.uniform(0.2, 1)
        x[i:i + w] += burst[:n - i]
    return x


def thunder(rng, length, near):
    n = int(length * RATE)
    t = np.arange(n) / RATE
    env = np.exp(-t / (length / 4))
    for at in rng.uniform(0.1, length * 0.6, 6):
        env += 0.6 * np.exp(-((t - at) / 0.16) ** 2) * np.exp(-at / length)
    x = noise(rng, n, 30, 260) * env
    if near:
        x += 0.7 * noise(rng, n, 300, 6000) * np.exp(-t / 0.09)
    return x


def voice(rng, length, f0, f1, growl, formants, breath=0.15):
    """Tierlaut: Sägezahn mit wandernder Höhe, durch ein paar Resonanzen gefiltert."""
    t = time(length)
    p = np.linspace(0, 1, len(t))
    f = f0 + (f1 - f0) * p + 4 * np.sin(2 * np.pi * 5 * t)
    f = f * (1 + growl * noise(rng, len(t), 8, 40))
    phase = np.cumsum(f) / RATE % 1
    src = 2 * phase - 1 + breath * noise(rng, len(t), 200, 4000)
    spec, hz = np.fft.rfft(src), np.fft.rfftfreq(len(t), 1 / RATE)
    gain = sum(a / (1 + ((hz - c) / w) ** 2) for c, w, a in formants)
    return np.fft.irfft(spec * gain, len(t)) * np.sin(np.pi * p) ** 0.6


def stone(rng, length, decay, low=80, high=1800, hits=1):
    n = int(length * RATE)
    t = np.arange(n) / RATE
    x = np.zeros(n)
    for k in range(hits):
        at = 0 if k == 0 else rng.uniform(0.03, length * 0.6)
        e = np.where(t >= at, np.exp(-np.maximum(t - at, 0) / decay), 0) * (1 if k == 0 else rng.uniform(0.2, 0.6))
        x += noise(rng, n, low, high) * e
    return x


def whistle(rng, length, f0, f1):
    t = time(length)
    p = np.linspace(0, 1, len(t))
    f = f0 + (f1 - f0) * np.sin(np.pi * p) ** 0.7
    return (sweep(f) + 0.12 * sweep(2 * f) + 0.05 * noise(rng, len(t), 2000, 8000)) * np.sin(np.pi * p) ** 0.4


def mix(*parts):
    """Klänge verschiedener Länge übereinander."""
    x = np.zeros(max(map(len, parts)))
    for p in parts:
        x[:len(p)] += p
    return x


def silence(length):
    return np.zeros(int(length * RATE))


def hum(rng, length, f):
    t = time(length)
    x = sum(np.sin(2 * np.pi * f * k * t) / k for k in (1, 2, 3, 5)) * (1 + 0.4 * np.sin(2 * np.pi * 9 * t))
    return (x * 0.5 + 0.5 * crackle(rng, length, 60)[:len(t)]) * np.sin(np.pi * np.linspace(0, 1, len(t))) ** 0.5


LOW = [(180, 70, 1), (420, 120, .5), (900, 250, .15)]
GOD = [(110, 50, 1), (300, 90, .7), (650, 160, .3)]
# Name -> (Anzahl, Funktion, Lautstärke in sounds.json)
SOUNDS = {
    "block.lightning.crackle": (3, lambda r: crackle(r, 1.4, 90) * np.linspace(0.15, 1, int(1.4 * RATE)) ** 1.5, 1),
    "ambient.storm.wind": (2, lambda r: noise(r, 5 * RATE, 120, 900) * np.sin(np.pi * np.linspace(0, 1, 5 * RATE)) ** 1.5, .8),
    "entity.thunder_god.drum_blue": (1, lambda r: drum(r, 48, .5, ring=((2.3, .15),)), 1),
    "entity.thunder_god.drum_yellow": (1, lambda r: drum(r, 165, .28, .35, .3, ((2.14, .3), (3.2, .15))), 1),
    "entity.thunder_god.drum_red": (1, lambda r: drum(r, 92, .16, 1.1, .9), 1),
    "entity.thunder_god.drum_green": (1, lambda r: mix(drum(r, 120, .4, .15, .15, ((1.5, .4), (2.02, .2))), .35 * noise(r, int(1.2 * RATE), 300, 1400) * np.sin(np.pi * np.linspace(0, 1, int(1.2 * RATE)))), 1),
    "entity.thunder_god.thunder": (2, lambda r: thunder(r, 3.2, True), 1),
    "entity.thunder_god.drum_break": (1, lambda r: mix(drum(r, 70, .25, .9, .8), stone(r, 1.6, .12, 300, 5000, 9)), 1),
    "entity.thunder_god.step": (2, lambda r: mix(drum(r, 38, .14, .5, .5), .3 * stone(r, .7, .06)), .9),
    "entity.thunder_god.hurt": (2, lambda r: mix(voice(r, .7, 95, 70, .25, GOD), .3 * thunder(r, .7, False)), 1),
    "entity.thunder_god.death": (1, lambda r: mix(voice(r, 2.4, 90, 38, .35, GOD), .7 * thunder(r, 4.0, True)), 1),
    "entity.thunder_god.ambient": (2, lambda r: voice(r, 1.6, 62, 55, .3, GOD) + .4 * thunder(r, 1.6, False), 1),
    "entity.storm_bison.ambient": (3, lambda r: voice(r, r.uniform(.8, 1.2), 74, 60, .3, LOW), .7),
    "entity.storm_bison.hurt": (2, lambda r: voice(r, .45, 120, 85, .3, LOW, .3), .8),
    "entity.storm_bison.death": (1, lambda r: voice(r, 1.3, 110, 45, .35, LOW, .3), .8),
    "entity.marmot.ambient": (2, lambda r: np.concatenate([np.r_[whistle(r, .07, 900 + 80 * k, 1200) * .7, silence(.06)] for k in range(3)]), .25),
    "entity.marmot.whistle": (2, lambda r: np.r_[whistle(r, .28, 1900, 2350), silence(.09), whistle(r, .2, 1900, 2250)], .45),
    "entity.marmot.dig": (2, lambda r: stone(r, .5, .05, 200, 3000, 6), .6),
    "entity.marmot.hurt": (2, lambda r: whistle(r, .16, 1500, 2100), .4),
    "entity.marmot.death": (1, lambda r: whistle(r, .4, 900, 1700) * np.linspace(1, .3, int(.4 * RATE)), .4),
    "entity.ball_lightning.hum": (2, lambda r: hum(r, 2.0, 100), .5),
    "entity.ball_lightning.pop": (2, lambda r: crackle(r, .8, 50) + .8 * stone(r, .8, .05, 100, 5000), .9),
    "entity.temple_guard.step": (2, lambda r: stone(r, .7, .09, 60, 1200, 3), .9),
    "entity.temple_guard.hurt": (2, lambda r: stone(r, .35, .04, 300, 4500, 2), .8),
    "entity.temple_guard.death": (1, lambda r: stone(r, 1.4, .1, 100, 3000, 12), .9),
    "item.thunder_wedge.throw": (2, lambda r: noise(r, int(.45 * RATE), 500, 3500) * np.sin(np.pi * np.linspace(0, 1, int(.45 * RATE)) ** .5), .8),
    "item.thunder_wedge.recall": (2, lambda r: crackle(r, 1.2, 80) + thunder(r, 1.2, True), 1),
}

OUT.mkdir(parents=True, exist_ok=True)
table = json.loads((ASSETS / "sounds.json").read_text(encoding="utf-8"))
for name, (count, make, volume) in SOUNDS.items():
    entries = []
    for i in range(count):
        rng = np.random.default_rng(sum(map(ord, name)) * 31 + i)
        file = name.replace("entity.", "").replace(".", "_") + (str(i + 1) if count > 1 else "")
        sf.write(OUT / f"{file}.ogg", norm(make(rng)).astype(np.float32), RATE, format="OGG", subtype="VORBIS")
        entries.append({"name": f"lostchapters:storm/{file}", "volume": volume} if volume != 1 else f"lostchapters:storm/{file}")
    table[name] = {"subtitle": f"subtitles.lostchapters.{name}", "sounds": entries}
(ASSETS / "sounds.json").write_text(json.dumps(table, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
print(len(SOUNDS), "Klänge")
