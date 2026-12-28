"""Klänge des Nether-Updates, komplett selbst erzeugt (keine Mojang-Aufnahmen). Schreibt die .ogg und die Einträge in sounds.json.
Aufruf: uv run --with numpy --with soundfile tools/deadsea-sounds.py"""
import json
import pathlib
import numpy as np
import soundfile as sf

RATE = 44100
ASSETS = pathlib.Path(__file__).parent.parent / "src/main/resources/assets/lostchapters"
OUT = ASSETS / "sounds/deadsea"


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


def mix(*parts):
    """Klänge verschiedener Länge übereinander."""
    x = np.zeros(max(map(len, parts)))
    for p in parts:
        x[:len(p)] += p
    return x


def swell(length, power=1.0):
    """Hüllkurve: leise, laut, leise."""
    return np.sin(np.pi * np.linspace(0, 1, int(length * RATE))) ** power


def crunch(rng, length, count, low=700, high=6500):
    """Knirschendes Salz: viele kurze, helle Körner."""
    n = int(length * RATE)
    x = np.zeros(n)
    for at in np.sort(rng.uniform(0, length * 0.85, count)):
        i, w = int(at * RATE), int(rng.uniform(0.004, 0.02) * RATE)
        x[i:i + w] += (noise(rng, w, low, high) * np.exp(-np.linspace(0, 6, w)) * rng.uniform(0.3, 1))[:n - i]
    return x


def chime(rng, length, notes, decay=0.35):
    """Kristall: gläserne Töne mit unreinen Obertönen."""
    t = time(length)
    x = np.zeros(len(t))
    for k, f in enumerate(notes):
        at = k * rng.uniform(0.03, 0.08)
        e = np.where(t >= at, np.exp(-np.maximum(t - at, 0) / decay), 0)
        x += e * (np.sin(2 * np.pi * f * t) + 0.4 * np.sin(2 * np.pi * f * 2.76 * t) * e + 0.2 * np.sin(2 * np.pi * f * 5.4 * t) * e ** 2)
    return x


def bone(rng, length, pitch, hits):
    """Hohle Knochen, die aneinanderschlagen."""
    t = time(length)
    x = np.zeros(len(t))
    for k in range(hits):
        at, p = 0 if k == 0 else rng.uniform(0.04, length * 0.7), pitch * rng.uniform(0.8, 1.3)
        e = np.where(t >= at, np.exp(-np.maximum(t - at, 0) / 0.035), 0) * (1 if k == 0 else rng.uniform(0.3, 0.8))
        x += e * (np.sin(2 * np.pi * p * t) + 0.5 * np.sin(2 * np.pi * p * 2.4 * t) + 0.3 * noise(rng, len(t), 400, 4000))
    return x


def whale(rng, length, f0, f1, f2, depth=0.03):
    """Gesang des Leviathans: ein weiter, hohler Ruf mit Nachhall."""
    t = time(length)
    p = np.linspace(0, 1, len(t))
    f = np.interp(p, [0, 0.4, 1], [f0, f1, f2]) * (1 + depth * np.sin(2 * np.pi * 3.1 * t))
    x = (sweep(f) + 0.5 * sweep(f * 2.01) + 0.25 * sweep(f * 3.02) + 0.12 * noise(rng, len(t), 100, 900)) * np.sin(np.pi * p) ** 0.6
    out = np.zeros(len(x) + int(0.9 * RATE))
    for delay, level in ((0, 1), (0.13, 0.45), (0.29, 0.3), (0.51, 0.2), (0.8, 0.1)):
        i = int(delay * RATE)
        out[i:i + len(x)] += x * level
    return out


BEAST = [(95, 45, 1), (260, 90, .8), (700, 200, .3)]
PIG = [(320, 110, 1), (900, 220, .6), (1900, 400, .25)]
SOFT = [(300, 120, 1), (750, 250, .4)]
# Name -> (Anzahl, Funktion, Lautstärke in sounds.json)
SOUNDS = {
    "entity.salt_ray.ambient": (3, lambda r: whale(r, r.uniform(.5, .8), 420, 560 * r.uniform(.9, 1.15), 380, .05), .35),
    "entity.salt_ray.hurt": (2, lambda r: voice(r, .3, 620, 380, .12, SOFT, .4), .6),
    "entity.salt_ray.death": (1, lambda r: whale(r, .9, 560, 420, 190), .6),
    "entity.ammonite.hide": (2, lambda r: mix(noise(r, int(.22 * RATE), 300, 1800) * swell(.22, .6), .7 * bone(r, .3, 320, 2)), .7),
    "entity.ammonite.hurt": (2, lambda r: mix(voice(r, .25, 260, 180, .2, SOFT, .5), .6 * bone(r, .25, 380, 1)), .6),
    "entity.ammonite.death": (1, lambda r: mix(voice(r, .8, 240, 90, .25, SOFT, .5), .7 * bone(r, .8, 260, 4)), .6),
    "entity.saltling.ambient": (3, lambda r: mix(crunch(r, .5, 16), .35 * chime(r, .5, [1250 * r.uniform(.9, 1.2)], .1)), .5),
    "entity.saltling.wake": (2, lambda r: mix(crunch(r, .8, 50), .6 * chime(r, .9, [980, 1310, 1760], .2)), .9),
    "entity.saltling.hurt": (2, lambda r: mix(crunch(r, .3, 18), .5 * chime(r, .4, [1500 * r.uniform(.9, 1.1)], .08)), .8),
    "entity.saltling.death": (1, lambda r: mix(crunch(r, 1.2, 90), .6 * chime(r, 1.2, [1760, 1310, 980, 660], .2)), .9),
    "entity.pickled_piglin.ambient": (3, lambda r: mix(voice(r, r.uniform(.5, .8), 150, 120, .3, PIG, .35), .25 * crunch(r, .6, 14)), .6),
    "entity.pickled_piglin.wake": (2, lambda r: mix(1.1 * crunch(r, .7, 70), voice(r, .9, 110, 230, .35, PIG, .3)), 1),
    "entity.pickled_piglin.hurt": (2, lambda r: voice(r, .35, 290, 190, .3, PIG, .4), .8),
    "entity.pickled_piglin.death": (1, lambda r: mix(voice(r, 1.1, 240, 80, .4, PIG, .4), .7 * crunch(r, 1.1, 60)), .8),
    "entity.reef_moray.warn": (2, lambda r: noise(r, int(.65 * RATE), 900, 5200) * np.linspace(.1, 1, int(.65 * RATE)) ** 1.6, .9),
    "entity.reef_moray.snap": (2, lambda r: mix(noise(r, int(.12 * RATE), 300, 5000) * swell(.12), bone(r, .3, 210, 1), .6 * stone(r, .3, .03, 100, 2500)), 1),
    "entity.reef_moray.hurt": (2, lambda r: mix(noise(r, int(.3 * RATE), 700, 4000) * swell(.3, .5), .6 * voice(r, .3, 190, 130, .3, SOFT)), .8),
    "entity.reef_moray.death": (1, lambda r: mix(noise(r, int(1.1 * RATE), 400, 3000) * np.linspace(1, 0, int(1.1 * RATE)) ** 1.5, .6 * voice(r, .9, 170, 60, .3, SOFT)), .8),
    "block.petrified_heart.beat": (1, lambda r: mix(drum(r, 52, .13, .4, .08), np.r_[np.zeros(int(.24 * RATE)), .65 * drum(r, 44, .15, .4, .05)]), 1),
    "entity.leviathan.ambient": (2, lambda r: whale(r, 2.6, 62, 96 * r.uniform(.95, 1.1), 48), 1),
    "entity.leviathan.rumble": (2, lambda r: mix(noise(r, int(1.6 * RATE), 28, 140) * swell(1.6, .7), .3 * crunch(r, 1.6, 70, 300, 3000)), 1),
    "entity.leviathan.breach": (2, lambda r: mix(stone(r, 1.6, .3, 40, 900, 5), .8 * crunch(r, 1.6, 160, 400, 5000), .7 * drum(r, 40, .2, .8, .5)), 1),
    "entity.leviathan.roar": (1, lambda r: mix(voice(r, 2.6, 58, 84, .4, BEAST, .35), .7 * whale(r, 2.4, 110, 170, 60, .06)), 1),
    "entity.leviathan.snap": (2, lambda r: mix(bone(r, .5, 95, 1), .8 * stone(r, .5, .05, 80, 3000), .6 * bone(r, .5, 180, 3)), 1),
    "entity.leviathan.crust_break": (1, lambda r: mix(crunch(r, 1.8, 220, 500, 7000), stone(r, 1.8, .12, 150, 4000, 10), .5 * chime(r, 1.8, [1480, 1100, 830, 620], .3)), 1),
    "entity.leviathan.hurt": (2, lambda r: mix(voice(r, .7, 105, 70, .35, BEAST, .3), .5 * bone(r, .6, 130, 3)), 1),
    "entity.leviathan.death": (1, lambda r: mix(whale(r, 3.4, 90, 70, 26, .05), .6 * voice(r, 2.2, 75, 35, .4, BEAST), .6 * bone(r, 4.0, 120, 14)), 1),
    "item.bone_harpoon.throw": (2, lambda r: mix(noise(r, int(.35 * RATE), 500, 3500) * swell(.35, .6), .35 * bone(r, .5, 1500, 6)), .8),
    "item.bone_harpoon.hit": (2, lambda r: mix(bone(r, .35, 260, 1), .7 * stone(r, .35, .04, 200, 3500)), .9),
    "item.bone_harpoon.reel": (2, lambda r: sum(np.roll(np.pad(bone(r, .06, r.uniform(1100, 1600), 1), (0, int(.7 * RATE))), int(k * .06 * RATE)) for k in range(11)), .6),
}

OUT.mkdir(parents=True, exist_ok=True)
table = json.loads((ASSETS / "sounds.json").read_text(encoding="utf-8"))
for name, (count, make, volume) in SOUNDS.items():
    entries = []
    for i in range(count):
        rng = np.random.default_rng(sum(map(ord, name)) * 31 + i)
        file = name.replace("entity.", "").replace(".", "_") + (str(i + 1) if count > 1 else "")
        sf.write(OUT / f"{file}.ogg", norm(make(rng)).astype(np.float32), RATE, format="OGG", subtype="VORBIS")
        entries.append({"name": f"lostchapters:deadsea/{file}", "volume": volume} if volume != 1 else f"lostchapters:deadsea/{file}")
    table[name] = {"subtitle": f"subtitles.lostchapters.{name}", "sounds": entries}
(ASSETS / "sounds.json").write_text(json.dumps(table, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
print(len(SOUNDS), "Klänge")
