"""Klänge des Wetter-Updates, komplett selbst erzeugt (keine Mojang-Aufnahmen). Schreibt die .ogg und die Einträge in sounds.json.
Aufruf: uv run --with numpy --with soundfile tools/weather-sounds.py"""
import json
import pathlib
import numpy as np
import soundfile as sf

RATE = 44100
ASSETS = pathlib.Path(__file__).parent.parent / "src/main/resources/assets/lostchapters"
OUT = ASSETS / "sounds/weather"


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


def fade(x, edge=0.25):
    """Weich ein- und ausblenden, damit sich wiederholte Wetterklänge überlappen."""
    n = int(len(x) * edge)
    x = x.copy()
    x[:n] *= np.sin(np.linspace(0, np.pi / 2, n))
    x[-n:] *= np.cos(np.linspace(0, np.pi / 2, n))
    return x


def tap(rng, pitch, decay, hard=.5):
    """Ein Korn schlägt auf: kurzer, glasiger Klick mit etwas Körper."""
    t = time(decay * 7)
    x = sum(a * np.sin(2 * np.pi * pitch * m * t) * np.exp(-t / decay * m) for m, a in ((1, 1), (1.83, .5), (2.9, .3)))
    return x + hard * noise(rng, len(t), 1500, 8000) * np.exp(-t / .004)


def scatter(rng, length, count, make):
    n = int(length * RATE)
    x = np.zeros(n)
    for at in rng.uniform(0, length * .95, count):
        i, s = int(at * RATE), make(rng) * rng.uniform(.15, 1) ** 2
        x[i:i + len(s)] += s[:n - i]
    return x


def wind(rng, length, low, high, gust):
    """Wind: Rauschen, dessen Kraft und Farbe in Böen schwankt."""
    n = int(length * RATE)
    slow = np.interp(np.arange(n), np.linspace(0, n, 9), rng.uniform(.35, 1, 9)) ** gust
    return noise(rng, n, low, high * .5) * slow + .6 * noise(rng, n, high * .5, high) * slow ** 2


def breath(rng, length, low, high, roll=0):
    """Schnauben: kurzer Luftstoß, auf Wunsch mit flatternden Nüstern."""
    n = int(length * RATE)
    t = np.linspace(0, 1, n)
    x = noise(rng, n, low, high) * np.sin(np.pi * t ** .4) ** 1.5
    return x * (1 - roll * .5 * (1 + np.sign(np.sin(2 * np.pi * 24 * length * t))))


def bark(rng, length, start, end, rough=.35):
    """Kurzer, heiserer Ruf aus Obertönen."""
    n = int(length * RATE)
    t = np.linspace(0, 1, n)
    f = start + (end - start) * t + 12 * np.cumsum(rng.standard_normal(n)) / RATE ** .5
    x = sum(sweep(f * k) * a for k, a in ((1, .7), (2, 1), (3, .8), (4, .5), (5, .35), (7, .2)))
    return (x / 3 * (1 - rough) + noise(rng, n, 500, 3000) * rough) * np.sin(np.pi * t ** .35)


def croak(rng, pulses, pitch, rate):
    """Quaken: schnelle Folge kurzer, klangvoller Pulse, lauter werdend."""
    n = int((pulses / rate + .08) * RATE)
    x, t = np.zeros(n), time(.03)
    for i in range(pulses):
        p = pitch * rng.uniform(.97, 1.03)
        pulse = (np.sin(2 * np.pi * p * t) + .6 * np.sin(2 * np.pi * p * 2 * t) + .2 * np.sin(2 * np.pi * p * 3 * t)) * np.exp(-t / .007)
        at = int(i / rate * RATE)
        x[at:at + len(pulse)] += pulse[:n - at] * min(1, .4 + i / pulses)
    return x


def pause(length):
    return np.zeros(int(length * RATE))


def whirl(rng, length, turns, low, high):
    """Kreisender Wind: das Rauschen schwillt mit jeder Umdrehung an und ab."""
    n = int(length * RATE)
    return noise(rng, n, low, high) * (.35 + .65 * np.sin(np.pi * turns * np.linspace(0, 1, n)) ** 2) + .4 * noise(rng, n, 60, 220)


def creak(rng, length, start, end):
    n = int(length * RATE)
    f = np.linspace(start, end, n) * (1 + .05 * np.sin(2 * np.pi * 9 * np.arange(n) / RATE))
    grip = .5 + .5 * np.sign(np.sin(2 * np.pi * np.cumsum(np.linspace(34, 60, n)) / RATE))
    return (sweep(f) + .5 * sweep(f * 2.01) + .3 * sweep(f * 3.4)) * (.3 + .7 * grip) * np.sin(np.pi * np.linspace(0, 1, n))


SOUNDS = {
    "entity.deer.ambient": (3, lambda r: breath(r, r.uniform(.4, .6), 300, 2200, 1), .5),
    "entity.deer.alarm": (2, lambda r: np.r_[bark(r, .22, 420, 330), pause(.12), bark(r, .18, 400, 320) * .7], .8),
    "entity.deer.hurt": (2, lambda r: bark(r, .3, 520, 380, .4), .7),
    "entity.deer.death": (1, lambda r: bark(r, .9, 460, 190, .45), .7),
    "entity.tree_frog.croak": (4, lambda r: np.r_[croak(r, 9, r.uniform(1050, 1250), 44), pause(.12), croak(r, 9, r.uniform(1050, 1250), 44)], .6),
    "entity.tree_frog.hurt": (2, lambda r: croak(r, 6, 1700, 60), .5),
    "entity.tree_frog.death": (1, lambda r: croak(r, 10, 800, 30), .5),
    "entity.tree_frog.stick": (3, lambda r: noise(r, int(.06 * RATE), 300, 2500) * np.exp(-time(.06)[:int(.06 * RATE)] / .012), .4),
    "entity.dust_devil.whirl": (3, lambda r: fade(whirl(r, 2.2, 5, 300, 3200)), .9),
    "entity.dust_devil.launch": (2, lambda r: noise(r, int(.7 * RATE), 250, 4200) * np.sin(np.pi * np.linspace(0, 1, int(.7 * RATE)) ** .5) ** 2, 1),
    "entity.dust_devil.hurt": (2, lambda r: noise(r, int(.3 * RATE), 900, 6000) * np.exp(-time(.3)[:int(.3 * RATE)] / .07), .7),
    "entity.dust_devil.death": (1, lambda r: noise(r, int(1.4 * RATE), 400, 5000) * np.exp(-np.linspace(0, 4, int(1.4 * RATE))) + .3 * whirl(r, 1.4, 3, 200, 1500) * np.linspace(1, 0, int(1.4 * RATE)), .9),
    "block.weather_vane.creak": (3, lambda r: creak(r, r.uniform(.5, .8), 620, 760), .35),
    "item.umbrella.open": (2, lambda r: np.r_[tap(r, 900, .008) * .5, noise(r, int(.22 * RATE), 150, 1800) * np.exp(-np.linspace(0, 5, int(.22 * RATE)))], .8),
    "item.cloud_rocket.launch": (2, lambda r: noise(r, int(1.1 * RATE), 500, 5200) * np.exp(-np.linspace(0, 3.2, int(1.1 * RATE))) * np.minimum(1, np.linspace(0, 12, int(1.1 * RATE))), .9),
    "item.cloud_rocket.burst": (2, lambda r: sweep(150 * np.exp(-time(1.2) / .12) + 45) * np.exp(-time(1.2) / .18) + .7 * noise(r, int(1.2 * RATE), 120, 1600) * np.exp(-np.linspace(0, 5, int(1.2 * RATE))), 1),
    "weather.hail": (4, lambda r: fade(scatter(r, 2.2, 150, lambda q: tap(q, q.uniform(1200, 3400), .006)) + .15 * noise(r, int(2.2 * RATE), 800, 5000)), 1),
    "weather.hail.hit": (4, lambda r: tap(r, r.uniform(1300, 2000), .012, .8), .8),
    "weather.hail.helmet": (3, lambda r: tap(r, r.uniform(1900, 2600), .07, .5), .7),
    "weather.sandstorm": (3, lambda r: fade(wind(r, 5, 250, 4200, 1.2) + .25 * noise(r, 5 * RATE, 4000, 9000)), 1),
    "weather.blizzard": (3, lambda r: fade(wind(r, 5, 160, 1500, 1.6) + .3 * wind(r, 5, 700, 1100, 2)), 1),
    "weather.storm.approach": (3, lambda r: fade(wind(r, 6, 40, 260, 1.4)), 1),
}

if __name__ == "__main__":
    OUT.mkdir(parents=True, exist_ok=True)
    table = json.loads((ASSETS / "sounds.json").read_text(encoding="utf-8"))
    for name, (count, make, volume) in SOUNDS.items():
        entries = []
        for i in range(count):
            rng = np.random.default_rng(sum(map(ord, name)) * 31 + i)
            file = name.replace("entity.", "").replace("weather.", "").replace(".", "_") + (str(i + 1) if count > 1 else "")
            sf.write(OUT / f"{file}.ogg", norm(make(rng)).astype(np.float32), RATE, format="OGG", subtype="VORBIS")
            entries.append({"name": f"lostchapters:weather/{file}", "volume": volume} if volume != 1 else f"lostchapters:weather/{file}")
        table[name] = {"subtitle": f"subtitles.lostchapters.{name}", "sounds": entries}
    (ASSETS / "sounds.json").write_text(json.dumps(table, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
    print(len(SOUNDS), "Klänge")
