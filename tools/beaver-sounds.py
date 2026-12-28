"""Klänge des Biberfluss-Updates, komplett selbst erzeugt (keine Mojang-Aufnahmen). Schreibt die .ogg und die Einträge in sounds.json.
Aufruf: uv run --with numpy --with soundfile tools/beaver-sounds.py"""
from sound_kit import *

NASAL = [(620, 180, 1), (1450, 300, .6), (2600, 500, .2)]
CHIRP = [(2100, 500, 1), (3400, 800, .5)]


def later(seconds, x):
    return np.r_[np.zeros(n(seconds)), x]


def splash(r, length, low=300, high=5000, power=1.6):
    return noise(r, n(length), low, high) * np.exp(-time(length) * 5 / length) * swell(length, .15) ** .3 * (1 + .4 * noise(r, n(length), 3, 30))


def bubbles(r, length, count, low=300, high=900):
    x = np.zeros(n(length))
    for _ in range(count):
        d, f = r.uniform(.03, .07), r.uniform(low, high)
        t = time(d)
        at = int(r.uniform(0, length - d - .01) * RATE)
        x[at:at + len(t)] += np.sin(2 * np.pi * f * (t + 4 * t * t)) * np.sin(np.pi * t / d) * r.uniform(.4, 1)
    return x


def gnaw(r):
    return mix(*(later(.13 * i * r.uniform(.95, 1.05), mix(crunch(r, .1, 5, 900, 5200), .5 * bone(r, .08, 760 * r.uniform(.9, 1.1), 1))) for i in range(3)))


SOUNDS = {
    "entity.beaver.ambient": (3, lambda r: mix(voice(r, r.uniform(.3, .45), 330 * r.uniform(.92, 1.08), 420, .08, NASAL, .15), later(.45, voice(r, .3, 400, 300, .08, NASAL, .15))), .6),
    "entity.beaver.hurt": (2, lambda r: voice(r, .3, 520, 360, .2, NASAL, .35), .8),
    "entity.beaver.death": (1, lambda r: voice(r, .9, 480, 170, .2, NASAL, .35), .8),
    "entity.beaver.gnaw": (3, gnaw, .7),
    "entity.beaver.build": (3, lambda r: mix(drum(r, 170 * r.uniform(.9, 1.1), .05, .4, .5), .7 * bone(r, .2, 330 * r.uniform(.9, 1.1), 2), .4 * crunch(r, .25, 8, 500, 3500)), .8),
    "entity.beaver.tail_slap": (2, lambda r: mix(1.3 * drum(r, 120, .05, .5, .9), splash(r, .8, 400, 7000)), 1),
    "entity.otter.ambient": (3, lambda r: mix(voice(r, .12, 1500 * r.uniform(.92, 1.08), 1900, .03, CHIRP, .1), later(.18, voice(r, .14, 1700, 1400, .03, CHIRP, .1)), later(.4, voice(r, .1, 1600, 2000, .03, CHIRP, .1))), .4),
    "entity.otter.hurt": (2, lambda r: voice(r, .25, 1900, 1300, .1, CHIRP, .25), .6),
    "entity.otter.death": (1, lambda r: voice(r, .7, 1800, 700, .1, CHIRP, .25), .6),
    "entity.otter.crack": (3, lambda r: mix(bone(r, .1, 1250 * r.uniform(.9, 1.1), 1), .5 * later(.02, crunch(r, .1, 5, 1500, 7000))), .7),
    "block.rapids.ambient": (3, lambda r: mix(noise(r, n(2.6), 180, 3200) * swell(2.6, .5) * (1 + .35 * noise(r, n(2.6), 1, 9)), .35 * bubbles(r, 2.6, 30)), .6),
    "block.beaver_dam.rise": (1, lambda r: mix(.6 * noise(r, n(2.4), 150, 1400) * swell(2.4, .6), .7 * bubbles(r, 2.4, 34, 240, 700)), .8),
    "block.beaver_dam.drain": (1, lambda r: mix(noise(r, n(2.8), 200, 4200) * swell(2.8, .4) * np.linspace(1, .3, n(2.8)), .6 * bubbles(r, 2.8, 40, 200, 600), .5 * bone(r, .5, 260, 4)), 1),
}
write("biberfluss", SOUNDS)
