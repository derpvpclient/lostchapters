"""Klänge des Karawanen-Updates, komplett selbst erzeugt (keine Mojang-Aufnahmen). Schreibt die .ogg und die Einträge in sounds.json.
Aufruf: uv run --with numpy --with soundfile tools/caravan-sounds.py"""
from sound_kit import *

CHEST = [(95, 45, 1), (230, 80, .8), (520, 160, .3)]
THROAT = [(180, 70, 1), (420, 120, .6)]
SQUEAK = [(2400, 600, 1), (3600, 900, .5)]


def bell(length, pitch, strokes=(0,)):
    """Bronzeglocke mit Schlagton, Unteroktave und schwebender Terz."""
    t = time(length)
    x = np.zeros(len(t))
    for at in strokes:
        s = np.maximum(t - at, 0)
        for mult, amp, decay in ((.5, .5, 1.6), (1, 1, 1.1), (1.19, .55, .8), (1.5, .4, .6), (2, .6, .5), (2.52, .3, .3), (3.01, .25, .2), (4.1, .2, .1)):
            x += np.where(t >= at, amp * np.sin(2 * np.pi * pitch * mult * s) * np.exp(-s / decay), 0)
    return x


def later(seconds, x):
    return np.r_[np.zeros(n(seconds)), x]


SOUNDS = {
    "entity.load_giant.ambient": (3, lambda r: mix(voice(r, r.uniform(1.4, 1.9), 62 * r.uniform(.9, 1.1), 48, .1, CHEST, .25), .15 * later(1.2, noise(r, n(.5), 200, 1200) * swell(.5))), .8),
    "entity.load_giant.hurt": (2, lambda r: voice(r, .8, 120, 70, .25, CHEST, .35), 1),
    "entity.load_giant.death": (1, lambda r: mix(voice(r, 2.4, 100, 34, .25, CHEST, .35), .7 * later(1.7, drum(r, 45, .2))), 1),
    "entity.load_giant.step": (4, lambda r: mix(drum(r, 48 * r.uniform(.9, 1.1), .09, .5, .15), .35 * noise(r, n(.35), 200, 2200) * np.exp(-time(.35) / .08)), .7),
    "block.caravan_bell.ring": (2, lambda r: bell(3.6, 392 * r.uniform(.99, 1.01), (0, .62)), 1),
    "entity.ostrich.ambient": (3, lambda r: mix(voice(r, .28, 105 * r.uniform(.9, 1.1), 95, .05, THROAT, .1), later(.36, voice(r, .3, 108, 92, .05, THROAT, .1)), later(.76, voice(r, r.uniform(.6, .9), 112, 82, .05, THROAT, .1))), .7),
    "entity.ostrich.stomp": (2, lambda r: mix(drum(r, 75, .07, .7, .5), .4 * crunch(r, .3, 14, 500, 3500)), .9),
    "entity.ostrich.hurt": (2, lambda r: voice(r, .4, 260, 170, .2, [(500, 160, 1), (1200, 300, .5)], .5), .8),
    "entity.ostrich.death": (1, lambda r: voice(r, 1.1, 240, 80, .2, [(420, 160, 1), (1100, 300, .4)], .5), .8),
    "entity.jerboa.ambient": (3, lambda r: mix(voice(r, .09, 2300 * r.uniform(.9, 1.1), 2700, .02, SQUEAK, .1), later(.14, voice(r, .08, 2500, 2200, .02, SQUEAK, .1))), .3),
    "entity.jerboa.hurt": (2, lambda r: voice(r, .16, 3000, 2100, .05, SQUEAK, .2), .5),
    "entity.jar_crawler.rattle": (3, lambda r: bone(r, .6, 620 * r.uniform(.9, 1.1), 6), .6),
    "entity.jar_crawler.hurt": (2, lambda r: mix(voice(r, .3, 330, 210, .3, [(700, 200, 1), (1700, 400, .5)], .6), .4 * bone(r, .25, 540, 2)), .8),
    "entity.jar_crawler.break": (2, lambda r: mix(stone(r, .7, .05, 500, 5000, 9), .8 * bone(r, .6, 760, 9)), 1),
    "entity.sand_scorpion.clack": (3, lambda r: mix(bone(r, .1, 900, 1), later(.13, bone(r, .1, 980, 1)), later(.25, bone(r, .1, 900 * r.uniform(.95, 1.1), 1))), .8),
    "entity.sand_scorpion.sting": (2, lambda r: mix(noise(r, n(.22), 1200, 7000) * swell(.22, .7), .7 * later(.12, bone(r, .15, 420, 1))), .9),
    "entity.sand_scorpion.hurt": (2, lambda r: mix(armour(r, .25, 520, 2), .5 * noise(r, n(.25), 1500, 6000) * swell(.25)), .8),
    "item.stinger_whip.crack": (3, lambda r: mix(.5 * noise(r, n(.2), 500, 3000) * np.linspace(0, 1, n(.2)) ** 2, later(.17, noise(r, n(.25), 900, 12000) * np.exp(-time(.25) / .018))), .8),
    "block.sluice.open": (1, lambda r: mix(.7 * stone(r, 2.2, .12, 60, 900, 12), .6 * later(.8, noise(r, n(2.6), 250, 3000) * swell(2.6, .6)), .5 * bone(r, 1.2, 240, 5)), 1),
    "block.city.sand_rush": (2, lambda r: noise(r, n(2.8), 300, 5500) * swell(2.8, .7) * (1 + .25 * noise(r, n(2.8), 1, 6)), .8),
    "block.canal.turn": (2, lambda r: mix(noise(r, n(.4), 120, 1500) * swell(.4, .5) * (1 + .7 * np.sin(2 * np.pi * 27 * time(.4))), .6 * later(.34, stone(r, .2, .03, 90, 1500))), .8),
    "entity.sand_sailer.glide": (2, lambda r: noise(r, n(1.6), 250, 2600) * swell(1.6, .6) * (1 + .3 * np.sin(2 * np.pi * 7 * time(1.6))), .5),
}
write("karawane", SOUNDS)
