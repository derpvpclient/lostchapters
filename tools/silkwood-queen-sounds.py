"""Klänge der Königin der Nacht, komplett selbst erzeugt (keine Mojang-Aufnahmen). Schreibt die .ogg und die Einträge in sounds.json.
Aufruf: python3 tools/silkwood-queen-sounds.py"""
import json
import pathlib
import numpy as np
import soundfile as sf

RATE = 44100
ASSETS = pathlib.Path(__file__).parent.parent / "src/main/resources/assets/lostchapters"
OUT = ASSETS / "sounds/silkwood"


def time(length):
    return np.arange(int(length * RATE)) / RATE


def noise(rng, length, low, high):
    n = int(length * RATE)
    f = np.maximum(np.fft.rfftfreq(n, 1 / RATE), 1)
    x = np.fft.irfft(np.fft.rfft(rng.standard_normal(n)) / (1 + (low / f) ** 4) / (1 + (f / high) ** 4) / np.sqrt(f), n)
    return x / np.abs(x).max()


def swell(length, peak=.5, power=1.0):
    """Hüllkurve: steigt bis peak, fällt danach."""
    p = np.linspace(0, 1, int(length * RATE))
    return np.where(p < peak, p / peak, (1 - p) / (1 - peak)) ** power


def mix(*parts):
    x = np.zeros(max(map(len, parts)))
    for p in parts:
        x[:len(p)] += p
    return x


def late(x, at):
    return np.r_[np.zeros(int(at * RATE)), x]


def tone(length, points, vib=0, rate=5, over=(1, .35, .15), power=.6):
    """Weicher Ton mit wandernder Höhe."""
    t = time(length)
    f = np.interp(np.linspace(0, 1, len(t)), np.linspace(0, 1, len(points)), points) * (1 + vib * np.sin(2 * np.pi * rate * t))
    ph = 2 * np.pi * np.cumsum(f) / RATE
    return sum(a * np.sin(ph * (k + 1) * (1 + .003 * k)) for k, a in enumerate(over)) * np.sin(np.pi * np.linspace(0, 1, len(t))) ** power


def bell(length, notes, decay=.4, gap=.05):
    t = time(length)
    x = np.zeros(len(t))
    for k, f in enumerate(notes):
        at = k * gap
        e = np.where(t >= at, np.exp(-np.maximum(t - at, 0) / decay), 0)
        x += e * (np.sin(2 * np.pi * f * t) + .4 * np.sin(2 * np.pi * f * 2.76 * t) * e + .2 * np.sin(2 * np.pi * f * 5.4 * t) * e ** 2)
    return x


def echo(x):
    out = np.zeros(len(x) + int(.8 * RATE))
    for d, level in ((0, 1), (.11, .4), (.26, .26), (.47, .16), (.72, .08)):
        i = int(d * RATE)
        out[i:i + len(x)] += x * level
    return out


def beat(r, length=.38, low=70, high=700):
    """Ein Flügelschlag: weiches, tiefes Wuschen."""
    return noise(r, length, low, high) * swell(length, .35, 1.4)


def glass(r, length, count):
    x = np.zeros(int(length * RATE))
    for _ in range(count):
        i, f = int(r.uniform(0, length * .5) ** 1.5 * RATE), r.uniform(1700, 5200)
        t = time(min(.3, length - i / RATE))
        x[i:i + len(t)] += np.sin(2 * np.pi * f * t) * np.exp(-t / r.uniform(.02, .09)) * r.uniform(.3, 1)
    return x


def flutter(r, length, rate, low=300, high=2600):
    n = noise(r, length, low, high)
    return n * (.5 + .5 * np.sign(np.sin(2 * np.pi * rate * time(length)))) * swell(length, .4, .7)


def pluck(f, length, decay):
    t = time(length)
    return sum(np.sin(2 * np.pi * f * k * t) / k * np.exp(-t * k / decay) for k in range(1, 7))


Q, B = "entity.night_queen.", "block."
# Name -> (Anzahl, Funktion, Lautstärke in sounds.json)
SOUNDS = {
    Q + "ambient": (3, lambda r: echo(tone(1.6, [330 * r.uniform(.9, 1.15), 494, 440, 392], .02, 6)), .9),
    Q + "flap": (3, lambda r: beat(r), .8),
    Q + "screech": (2, lambda r: echo(mix(tone(1.1, [620, 1180, 1320, 760], .05, 23, (1, .6, .5, .3)), .5 * noise(r, 1.1, 900, 5000) * swell(1.1, .3))), 1),
    Q + "dive": (1, lambda r: mix(noise(r, .9, 250, 3200) * swell(.9, .85, 2), .3 * tone(.9, [900, 380], 0)), 1),
    Q + "crash": (2, lambda r: mix(1.2 * glass(r, 1.4, 46), noise(r, 1.4, 60, 1200) * np.exp(-time(1.4) / .12), .5 * tone(.5, [110, 48], power=.3)), 1),
    Q + "dust": (1, lambda r: mix(.9 * np.r_[beat(r), beat(r), beat(r)], .3 * bell(1.6, [1568, 1760, 2093, 2349, 2637, 3136], .3, .12)), 1),
    Q + "gaze": (1, lambda r: mix(echo(tone(2.2, [110, 117, 165, 233], .015, 4, (1, .7, .6, .4, .3))), .35 * bell(1.5, [466, 494], .8, .3)), 1),
    Q + "weave": (2, lambda r: mix(*[late(pluck(f, .9, .35), i * .07) for i, f in enumerate([392, 494, 587, 784])]), .9),
    Q + "gust": (1, lambda r: noise(r, 1.7, 160, 1500) * swell(1.7, .35, 1.2), 1),
    Q + "hurt": (2, lambda r: mix(tone(.45, [880 * r.uniform(.9, 1.1), 620, 480], .04, 28, (1, .6, .4)), .4 * noise(r, .3, 400, 3000) * swell(.3, .1)), .9),
    Q + "death": (1, lambda r: echo(mix(tone(3.2, [880, 740, 587, 440, 294, 147], .03, 7, (1, .6, .4, .2)), .5 * late(glass(r, 1.4, 16), 1.6), .4 * flutter(r, 2.6, 11))), 1),
    "entity.night_moth.flutter": (3, lambda r: flutter(r, .5, 26), .35),
    "entity.night_moth.hurt": (2, lambda r: mix(tone(.16, [1900 * r.uniform(.9, 1.1), 1300], 0), .5 * flutter(r, .2, 34)), .5),
    "entity.night_moth.death": (1, lambda r: mix(tone(.4, [1700, 700], .05, 30), .6 * flutter(r, .45, 20)), .5),
    "entity.silk_thread.snap": (2, lambda r: mix(pluck(320 * r.uniform(.9, 1.1), .5, .1), .5 * noise(r, .1, 1500, 7000) * swell(.1, .1)), .8),
    B + "ring_lantern.light": (1, lambda r: mix(noise(r, .35, 300, 2400) * swell(.35, .15), .6 * bell(1.1, [784, 1175, 1568], .35, .07)), .9),
    B + "ring_lantern.fade": (1, lambda r: mix(noise(r, .5, 200, 1800) * swell(.5, .1, 1.5), .35 * bell(.8, [784, 523], .2, .1)), .8),
    B + "moon_dais.call": (1, lambda r: echo(bell(2.4, [294, 440, 587, 880, 1175], .9, .18)), 1),
    "item.wing_fan.gust": (2, lambda r: noise(r, .6, 220, 2400) * swell(.6, .25, 1.3), .9),
    "item.wing_fan.sweep": (3, lambda r: noise(r, .28, 400, 3000) * swell(.28, .4, 1.3), .7),
}

OUT.mkdir(parents=True, exist_ok=True)
table = json.loads((ASSETS / "sounds.json").read_text(encoding="utf-8"))
for name, (count, make, volume) in SOUNDS.items():
    entries = []
    for i in range(count):
        x = make(np.random.default_rng(sum(map(ord, name)) * 31 + i))
        x = x - x.mean()
        n = min(len(x) // 2, 300)
        x[-n:] *= np.linspace(1, 0, n)
        x[:30] *= np.linspace(0, 1, 30)
        file = name.replace("entity.", "").replace("block.", "").replace("item.", "").replace(".", "_") + (str(i + 1) if count > 1 else "")
        sf.write(OUT / f"{file}.ogg", (x / np.abs(x).max() * .8).astype(np.float32), RATE, format="OGG", subtype="VORBIS")
        entries.append({"name": f"lostchapters:silkwood/{file}", "volume": volume} if volume != 1 else f"lostchapters:silkwood/{file}")
    table[name] = {"subtitle": f"subtitles.lostchapters.{name}", "sounds": entries}
(ASSETS / "sounds.json").write_text(json.dumps(table, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
print(len(SOUNDS), "Klänge")
