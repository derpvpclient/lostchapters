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


SOUNDS = {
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
