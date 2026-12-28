"""Klänge des Heiße-Quellen-Updates, komplett selbst erzeugt (keine Mojang-Aufnahmen). Schreibt die .ogg und die Einträge in sounds.json.
Aufruf: uv run --with numpy --with soundfile tools/springs-sounds.py"""
from sound_kit import *

MUMBLE = [(420, 140, 1), (1050, 260, .55), (2200, 500, .15)]
YELP = [(900, 250, 1), (2100, 500, .5)]


def later(seconds, x):
    return np.r_[np.zeros(n(seconds)), x]


def bubbles(r, length, count, low, high):
    x = np.zeros(n(length))
    for _ in range(count):
        d, f = r.uniform(.05, .12), r.uniform(low, high)
        t = time(d)
        at = int(r.uniform(0, length - d - .01) * RATE)
        x[at:at + len(t)] += np.sin(2 * np.pi * f * (t + 3 * t * t)) * np.sin(np.pi * t / d) * r.uniform(.4, 1)
    return x


def spring(r):
    """Dickes, warmes Blubbern mit leisem Zischen vom Dampf."""
    return mix(bubbles(r, 2.6, 18, 110, 330), .12 * noise(r, n(2.6), 2500, 8000) * swell(2.6), .3 * noise(r, n(2.6), 120, 600) * swell(2.6))


def mumble(r):
    p = 210 * r.uniform(.9, 1.12)
    return mix(voice(r, .16, p, p * 1.25, .06, MUMBLE, .12), later(.2, voice(r, .14, p * 1.2, p, .06, MUMBLE, .12)), later(.38, voice(r, .22, p * 1.1, p * .85, .06, MUMBLE, .12)))


def sigh(r):
    """Langes, fallendes Ausatmen."""
    p = 250 * r.uniform(.92, 1.08)
    return mix(voice(r, 1.1, p * 1.2, p * .62, .03, MUMBLE, .4), .25 * later(.3, noise(r, n(.9), 500, 3000) * swell(.9)))


SOUNDS = {
    "block.hot_spring_water.ambient": (3, spring, .6),
    "block.paper_lantern.light": (2, lambda r: mix(.7 * noise(r, n(.12), 1500, 8000) * np.exp(-time(.12) * 30), later(.08, .8 * noise(r, n(.5), 200, 1800) * swell(.5, .7)), .3 * later(.1, crunch(r, .3, 7, 1500, 6000))), .7),
    "entity.floating_lantern.rise": (2, lambda r: mix(noise(r, n(1.3), 150, 900) * swell(1.3), .25 * later(.15, chime(r, 1.2, [660 * r.uniform(.98, 1.02), 990], .35))), .6),
    "entity.floating_lantern.fade": (1, lambda r: noise(r, n(.7), 700, 5000) * np.exp(-time(.7) * 7), .5),
    "entity.tanuki.ambient": (3, mumble, .55),
    "entity.tanuki.relax": (3, sigh, .5),
    "entity.tanuki.hurt": (2, lambda r: voice(r, .28, 620 * r.uniform(.93, 1.07), 420, .15, YELP, .3), .7),
    "entity.tanuki.death": (1, lambda r: voice(r, .8, 560, 190, .15, YELP, .35), .7),
}
write("heisse_quellen", SOUNDS)
