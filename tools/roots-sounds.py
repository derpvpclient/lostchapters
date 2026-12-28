"""Klänge des Wurzelhöhlen-Updates, komplett selbst erzeugt (keine Mojang-Aufnahmen). Schreibt die .ogg und die Einträge in sounds.json.
Aufruf: uv run --with numpy --with soundfile tools/roots-sounds.py"""
from sound_kit import *

SNOUT = [(1500, 500, 1), (2700, 700, .6), (4200, 900, .25)]
HISS = [(420, 160, 1), (1300, 400, .5), (3100, 900, .3)]


def later(seconds, x):
    return np.r_[np.zeros(n(seconds)), x]


def squeak(r, length=.12, pitch=1150, bend=1.25, rasp=.12):
    """Kurzes Fiepen, das am Ende kippt."""
    p = pitch * r.uniform(.92, 1.08)
    return voice(r, length * r.uniform(.9, 1.1), p, p * bend, rasp, SNOUT, .35)


def sniff(r, length=.09):
    return noise(r, n(length), 900, 4200) * swell(length, 1.6)


def soil(r, length, count):
    """Erde wird weggeschaufelt: dumpfer Schub und nachrieselnde Krümel."""
    return mix(noise(r, n(length), 90, 900) * swell(length, 1.4), .45 * crunch(r, length * 1.2, count, 400, 3200))


def creak(r, length, pitch):
    """Holz unter Spannung: langsames Rucken, das höher wird."""
    t = time(length)
    ticks = np.sin(np.cumsum(2 * np.pi * np.linspace(16, 34, len(t)) / RATE))
    return mix(voice(r, length, pitch, pitch * 1.5, .7, [(380, 90, 1), (820, 140, .7), (1700, 300, .3)], .3) * (.35 + .65 * np.clip(ticks, 0, 1)), .5 * crunch(r, length, int(length * 26), 700, 4000))


def buzz(r, length, pitch):
    t = time(length)
    wave = np.sin(np.cumsum(2 * np.pi * pitch * (1 + .05 * np.sin(2 * np.pi * 5 * t)) / RATE))
    return (np.tanh(wave * 2.5) * .5 + .2 * noise(r, len(t), 600, 3000)) * swell(length, .8)


SOUNDS = {
    "entity.mole.ambient": (4, lambda r: mix(*(later(i * r.uniform(.13, .2), squeak(r)) for i in range(int(r.integers(1, 4)))), later(.35, .5 * sniff(r))), .45),
    "entity.mole.hurt": (2, lambda r: squeak(r, .2, 1450, .8, .3), .6),
    "entity.mole.death": (1, lambda r: mix(squeak(r, .4, 1350, .5, .3), later(.3, .5 * soil(r, .2, 8))), .6),
    "entity.mole.eat": (3, lambda r: mix(*(later(i * .1, crunch(r, .07, 5, 500, 3500)) for i in range(4))), .6),
    "entity.mole.sniff": (3, lambda r: mix(*(later(i * .12, sniff(r)) for i in range(5))), .5),
    "entity.mole.dig": (4, lambda r: mix(soil(r, .16, 9), later(.14, .8 * soil(r, .16, 9))), .7),
    "entity.mole.find": (2, lambda r: mix(*(later(i * .13, squeak(r, .11, p, 1.12, .08)) for i, p in enumerate((1050, 1250, 1600)))), .7),
    "entity.ember_beetle.ambient": (3, lambda r: buzz(r, r.uniform(.7, 1.1), 118 * r.uniform(.94, 1.06)), .35),
    "entity.ember_beetle.hurt": (2, lambda r: mix(armour(r, .1, 1500, 1), .5 * buzz(r, .18, 190)), .5),
    "entity.ember_beetle.death": (1, lambda r: mix(armour(r, .2, 1100, 2), .6 * buzz(r, .4, 90)), .5),
    "entity.ember_beetle.catch": (1, lambda r: mix(.6 * chime(r, .35, [1900, 2600], .08), later(.06, bone(r, .1, 520, 1)), later(.12, .4 * buzz(r, .35, 130))), .7),
    "entity.root_spider.ambient": (3, lambda r: mix(voice(r, .6, 88 * r.uniform(.9, 1.1), 70, .8, HISS, 1.3), .4 * creak(r, .4, 120)), .5),
    "entity.root_spider.warn": (2, lambda r: creak(r, 1.5, 74), 1),
    "entity.root_spider.drop": (2, lambda r: mix(noise(r, n(.45), 250, 2400) * np.linspace(.1, 1, n(.45)) ** 2, .7 * string(.4, 260, 700)), .8),
    "entity.root_spider.stuck": (2, lambda r: mix(drum(r, 70, .16, .5, .5), .8 * soil(r, .3, 20), later(.1, .5 * bone(r, .25, 190, 3))), 1),
    "entity.root_spider.hurt": (2, lambda r: mix(voice(r, .3, 150, 110, .7, HISS, 1), .6 * bone(r, .15, 260, 2)), .7),
    "entity.root_spider.death": (1, lambda r: mix(voice(r, .9, 150, 55, .8, HISS, 1.1), later(.3, .7 * bone(r, .6, 180, 6))), .8),
}
write("wurzelhoehlen", SOUNDS)
