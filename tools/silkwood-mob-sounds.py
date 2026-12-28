"""Klänge der Tiere und Gegner des Seidenwalds, komplett selbst erzeugt (keine Mojang-Aufnahmen). Schreibt die .ogg und die Einträge in sounds.json.
Aufruf: uv run --with numpy --with soundfile tools/silkwood-mob-sounds.py"""
from sound_kit import *

SOFT = [(520, 160, 1), (1300, 350, .4)]
MAW = [(120, 60, 1), (340, 110, .8), (900, 260, .3)]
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

write("silkwood", SOUNDS)
