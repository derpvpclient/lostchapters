"""Klänge der Tiere und Gegner des Seidenwalds, komplett selbst erzeugt (keine Mojang-Aufnahmen). Schreibt die .ogg und die Einträge in sounds.json.
Aufruf: uv run --with numpy --with soundfile tools/silkwood-mob-sounds.py"""
import json
import pathlib
import numpy as np
import soundfile as sf

RATE = 44100
ASSETS = pathlib.Path(__file__).parent.parent / "src/main/resources/assets/lostchapters"
OUT = ASSETS / "sounds/silkwood"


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


def flutter(rng, length, beats, low=250, high=2600):
    """Flügelschlagen: weiche Luftstöße im Takt."""
    t = time(length)
    return noise(rng, len(t), low, high) * (np.maximum(np.sin(2 * np.pi * beats * t), 0) ** 1.5) * swell(length, .5)[:len(t)]


def chirp(length, f0, f1, rate, amount=.9):
    """Zirpen eines Käfers: schneller, heller Triller."""
    t = time(length)
    return sweep(np.linspace(f0, f1, len(t))) * (1 - amount * (np.sin(2 * np.pi * rate * t) > 0)) * swell(length, .5)[:len(t)]


def armour(rng, length, pitch, hits):
    """Chitin schlägt auf Metall: kurz, trocken, mit wenig Nachklang."""
    return mix(bone(rng, length, pitch, hits), .35 * chime(rng, length, [pitch * 3.1], .06), .4 * stone(rng, length, .03, 300, 3500, hits))


def string(length, f0, f1, decay=.18):
    """Gezupfter Faden: ein dünner, gleitender Ton."""
    t = time(length)
    f = np.linspace(f0, f1, len(t))
    return (sweep(f) + .5 * sweep(f * 2.01) + .3 * sweep(f * 3.03)) * np.exp(-t / decay)


SOFT = [(520, 160, 1), (1300, 350, .4)]
MAW = [(120, 60, 1), (340, 110, .8), (900, 260, .3)]
n = lambda s: int(s * RATE)
# Name -> (Anzahl, Funktion, Lautstärke in sounds.json)
SOUNDS = {
    "entity.silkworm.ambient": (3, lambda r: voice(r, r.uniform(.18, .3), 520 * r.uniform(.9, 1.2), 620, .06, SOFT, .3), .35),
    "entity.silkworm.eat": (3, lambda r: crunch(r, .55, 26, 900, 5000), .8),
    "entity.silkworm.spin": (2, lambda r: mix(.6 * noise(r, n(.7), 900, 4500) * swell(.7, .7) * (1 + .6 * np.sin(2 * np.pi * 14 * time(.7))), .3 * string(.7, 700, 1000, .4)), .7),
    "entity.silkworm.hatch": (1, lambda r: mix(noise(r, n(.6), 700, 5000) * swell(.6, 1.2), np.r_[np.zeros(n(.35)), .8 * flutter(r, .9, 11)], .35 * chime(r, 1.2, [880, 1175, 1480], .3)), 1),
    "entity.silkworm.hurt": (2, lambda r: voice(r, .22, 700, 480, .15, SOFT, .4), .6),
    "entity.silkworm.death": (1, lambda r: voice(r, .7, 640, 260, .2, SOFT, .4), .6),
    "entity.moon_moth.flutter": (3, lambda r: flutter(r, r.uniform(.5, .9), 12 * r.uniform(.9, 1.1)), .4),
    "entity.moon_moth.hurt": (2, lambda r: mix(flutter(r, .3, 18), .4 * chirp(.2, 1900, 1500, 45)), .7),
    "entity.moon_moth.death": (1, lambda r: mix(flutter(r, .9, 9), .4 * chirp(.6, 1700, 700, 30)), .7),
    "entity.ball_beetle.ambient": (3, lambda r: chirp(r.uniform(.25, .45), 1250 * r.uniform(.9, 1.15), 1400, 32), .3),
    "entity.ball_beetle.roll": (3, lambda r: mix(noise(r, n(.55), 70, 700) * swell(.55), .5 * stone(r, .55, .04, 200, 1800, 4)), .8),
    "entity.ball_beetle.ball_break": (2, lambda r: mix(stone(r, .7, .09, 120, 3200, 6), .5 * crunch(r, .7, 30, 400, 4000)), 1),
    "entity.ball_beetle.hurt": (2, lambda r: mix(armour(r, .25, 420, 1), .4 * chirp(.2, 1500, 1100, 50)), .8),
    "entity.ball_beetle.death": (1, lambda r: mix(armour(r, .7, 330, 3), .5 * chirp(.6, 1300, 500, 28)), .8),
    "entity.light_eater.ambient": (3, lambda r: mix(voice(r, r.uniform(.6, .9), 88, 74 * r.uniform(.9, 1.1), .35, MAW, .4), .3 * flutter(r, .8, 7, 120, 900)), .6),
    "entity.light_eater.drain": (2, lambda r: mix(.8 * noise(r, n(2.1), 200, 1600) * np.linspace(.15, 1, n(2.1)) ** 1.5, .45 * sweep(np.linspace(900, 160, n(2.1))) * swell(2.1, .7)), 1),
    "entity.light_eater.bite": (2, lambda r: mix(bone(r, .3, 170, 1), .7 * stone(r, .3, .04, 90, 2200)), 1),
    "entity.light_eater.hurt": (2, lambda r: voice(r, .35, 170, 110, .3, MAW, .45), .9),
    "entity.light_eater.death": (1, lambda r: mix(voice(r, 1.2, 150, 48, .4, MAW, .4), .35 * chime(r, 1.2, [1320, 990, 740], .25)), .9),
    "block.drained_lamp.return": (1, lambda r: mix(chime(r, .8, [740, 1110], .22), .25 * noise(r, n(.4), 1500, 6000) * swell(.4)), .6),
    "entity.silk_spinner.ambient": (3, lambda r: mix(crunch(r, .4, 7, 1500, 6000), .3 * chirp(.25, 2300, 2100, 60)), .4),
    "entity.silk_spinner.drop": (2, lambda r: mix(string(.9, 1500, 520, .5), .5 * noise(r, n(.9), 1500, 6000) * swell(.9, .8)), .9),
    "entity.silk_spinner.thread_cut": (2, lambda r: mix(string(.45, 1250, 1900, .08), .6 * noise(r, n(.1), 1500, 7000) * swell(.1)), 1),
    "entity.silk_spinner.hurt": (2, lambda r: mix(noise(r, n(.25), 1200, 5000) * swell(.25, .5), .5 * chirp(.2, 1800, 1300, 55)), .7),
    "entity.silk_spinner.death": (1, lambda r: mix(noise(r, n(.8), 700, 4000) * np.linspace(1, 0, n(.8)) ** 1.5, .5 * chirp(.7, 1600, 500, 35)), .7),
    "entity.empty_husk.ambient": (3, lambda r: mix(armour(r, .6, 230 * r.uniform(.9, 1.1), 3), .3 * noise(r, n(.7), 150, 600) * swell(.7)), .5),
    "entity.empty_husk.block": (3, lambda r: armour(r, .35, 360 * r.uniform(.92, 1.08), 1), 1),
    "entity.empty_husk.open": (2, lambda r: mix(noise(r, n(.6), 300, 1800) * np.linspace(.2, 1, n(.6)), .6 * armour(r, .6, 260, 3)), 1),
    "entity.empty_husk.stab": (2, lambda r: mix(noise(r, n(.3), 700, 4500) * swell(.3, .6), .6 * np.r_[np.zeros(n(.1)), armour(r, .3, 300, 1)]), 1),
    "entity.empty_husk.hurt": (2, lambda r: mix(armour(r, .3, 210, 2), .3 * noise(r, n(.3), 150, 700) * swell(.3)), .9),
    "entity.empty_husk.death": (1, lambda r: armour(r, 1.6, 200, 9), 1),
    "entity.shrouded_enderman.listen": (2, lambda r: mix(voice(r, .9, 92, 128 * r.uniform(.95, 1.1), .12, [(260, 90, 1), (640, 160, .6)], .5), .35 * noise(r, n(.9), 600, 2500) * swell(.9)), 1),
}

OUT.mkdir(parents=True, exist_ok=True)
table = json.loads((ASSETS / "sounds.json").read_text(encoding="utf-8"))
for name, (count, make, volume) in SOUNDS.items():
    entries = []
    for i in range(count):
        rng = np.random.default_rng(sum(map(ord, name)) * 31 + i)
        file = name.replace("entity.", "").replace(".", "_") + (str(i + 1) if count > 1 else "")
        sf.write(OUT / f"{file}.ogg", norm(make(rng)).astype(np.float32), RATE, format="OGG", subtype="VORBIS")
        entries.append({"name": f"lostchapters:silkwood/{file}", "volume": volume} if volume != 1 else f"lostchapters:silkwood/{file}")
    table[name] = {"subtitle": f"subtitles.lostchapters.{name}", "sounds": entries}
(ASSETS / "sounds.json").write_text(json.dumps(table, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
print(len(SOUNDS), "Klänge")
