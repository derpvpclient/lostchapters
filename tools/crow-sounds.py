"""Klänge des Krähenfelder-Updates, komplett selbst erzeugt (keine Mojang-Aufnahmen). Schreibt die .ogg und die Einträge in sounds.json.
Aufruf: uv run --with numpy --with soundfile tools/crow-sounds.py"""
from sound_kit import *

CAW = [(980, 260, 1), (1650, 350, .8), (2900, 700, .35)]
HOLLOW = [(260, 120, 1), (700, 200, .5), (1500, 500, .2)]


def later(seconds, x):
    return np.r_[np.zeros(n(seconds)), x]


def caw(r, length=.32, pitch=430, rasp=.45):
    """Krächzen: rauer Ton, der am Ende abfällt."""
    p = pitch * r.uniform(.93, 1.07)
    return voice(r, length * r.uniform(.9, 1.1), p, p * .78, rasp, CAW, .7)


def rustle(r, length, count):
    """Trockenes Stroh: viele feine, helle Körner über leisem Rauschen."""
    return mix(crunch(r, length, count, 1800, 9000), .25 * noise(r, n(length), 2200, 8000) * swell(length, 1.2))


def ring(r, notes, decay, spread, partials):
    """Windspiel: einzelne Schläge kurz nacheinander, jeder mit eigenen Obertönen."""
    parts, at = [], 0
    for f in notes:
        t = time(decay * 5)
        loud = r.uniform(.45, 1)
        x = sum(a * np.sin(2 * np.pi * f * m * t) * np.exp(-t / (decay * d)) for m, a, d in partials)
        x[:40] *= np.linspace(0, 1, 40)
        parts.append(later(at, loud * x))
        at += r.uniform(*spread)
    return mix(*parts)


def pick(r, scale, count):
    return [scale[i] for i in r.choice(len(scale), count, replace=False)]


SOUNDS = {
    "entity.crow.ambient": (4, lambda r: mix(*(later(i * r.uniform(.4, .5), caw(r)) for i in range(int(r.integers(1, 4))))), .55),
    "entity.crow.hurt": (2, lambda r: caw(r, .22, 560, .55), .7),
    "entity.crow.death": (1, lambda r: mix(caw(r, .5, 470, .6), later(.35, .5 * flutter(r, .5, 12))), .7),
    "entity.crow.alarm": (2, lambda r: mix(*(later(i * .17, caw(r, .15, 600, .5)) for i in range(5))), .8),
    "entity.crow.flap": (3, lambda r: noise(r, n(.16), 180, 1500) * swell(.16, 1.5), .5),
    "entity.crow.peck": (3, lambda r: mix(bone(r, .07, 900 * r.uniform(.9, 1.1), 1), .5 * crunch(r, .08, 3, 1000, 5000)), .5),
    "entity.scarecrow.place": (1, lambda r: mix(drum(r, 150, .05, .4, .4), .7 * rustle(r, .35, 22)), .8),
    "entity.scarecrow.hit": (2, lambda r: mix(rustle(r, .22, 16), .4 * bone(r, .1, 380, 1)), .7),
    "entity.scarecrow.break": (1, lambda r: mix(rustle(r, .5, 40), .7 * bone(r, .3, 300, 3)), .8),
    "entity.strawman.rustle": (4, lambda r: mix(rustle(r, .3, 20), .5 * later(.05, bone(r, .1, 210 * r.uniform(.9, 1.1), 1))), .7),
    "entity.strawman.wake": (2, lambda r: mix(.9 * voice(r, 1.3, 95, 70, .5, HOLLOW, 1.1), .7 * rustle(r, 1.1, 45), .3 * bone(r, .9, 240, 4)), .9),
    "entity.strawman.freeze": (2, lambda r: mix(bone(r, .18, 420 * r.uniform(.9, 1.1), 2), .5 * rustle(r, .15, 8)), .6),
    "entity.strawman.attack": (2, lambda r: mix(noise(r, n(.22), 300, 3000) * swell(.22, 1.5), later(.08, rustle(r, .3, 26))), .8),
    "entity.strawman.hurt": (2, lambda r: mix(voice(r, .35, 130, 95, .6, HOLLOW, 1), .8 * rustle(r, .3, 26)), .8),
    "entity.strawman.death": (1, lambda r: mix(voice(r, 1.2, 130, 50, .6, HOLLOW, 1), .8 * rustle(r, 1, 70), .5 * later(.5, bone(r, .5, 220, 5))), .9),
    "block.bamboo_wind_chime.ring": (4, lambda r: ring(r, pick(r, [523, 587, 698, 784, 880, 1046], 4), .07, (.07, .16), [(1, 1, 1), (2.7, .35, .5), (5.2, .12, .3)]), .8),
    "block.copper_wind_chime.ring": (4, lambda r: ring(r, pick(r, [1046, 1175, 1397, 1568, 1760, 2093], 4), .55, (.1, .25), [(1, 1, 1), (2.76, .45, .6), (5.4, .2, .3)]), .6),
    "block.amethyst_wind_chime.ring": (4, lambda r: ring(r, pick(r, [1568, 1760, 2093, 2349, 2637, 3136], 4), .3, (.06, .18), [(1, 1, 1), (1.005, .6, 1), (3.1, .25, .4)]), .5),
}
write("kraehenfelder", SOUNDS)
