"""Bausteine für selbst erzeugte Klänge (tools/silkwood-mob-sounds.py, tools/caravan-sounds.py)."""
import json
import pathlib
import numpy as np
import soundfile as sf

RATE = 44100
ASSETS = pathlib.Path(__file__).parent.parent / "src/main/resources/assets/lostchapters"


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


def n(seconds):
    return int(seconds * RATE)


def write(folder, sounds):
    """Schreibt die .ogg und die Einträge in sounds.json. sounds: Name -> (Anzahl, Funktion, Lautstärke)."""
    out = ASSETS / "sounds" / folder
    out.mkdir(parents=True, exist_ok=True)
    table = json.loads((ASSETS / "sounds.json").read_text(encoding="utf-8"))
    for name, (count, make, volume) in sounds.items():
        entries = []
        for i in range(count):
            rng = np.random.default_rng(sum(map(ord, name)) * 31 + i)
            file = name.replace("entity.", "").replace(".", "_") + (str(i + 1) if count > 1 else "")
            sf.write(out / f"{file}.ogg", norm(make(rng)).astype(np.float32), RATE, format="OGG", subtype="VORBIS")
            entries.append({"name": f"lostchapters:{folder}/{file}", "volume": volume} if volume != 1 else f"lostchapters:{folder}/{file}")
        table[name] = {"subtitle": f"subtitles.lostchapters.{name}", "sounds": entries}
    (ASSETS / "sounds.json").write_text(json.dumps(table, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
    print(len(sounds), "Klänge")
