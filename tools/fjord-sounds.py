"""Klänge des Fjord-Updates, komplett selbst erzeugt (keine Mojang-Aufnahmen). Schreibt die .ogg und die Einträge in sounds.json.
Aufruf: uv run --with numpy --with soundfile tools/fjord-sounds.py"""
from sound_kit import *

DEER = [(380, 120, 1), (900, 220, .6), (1900, 420, .2)]
THROAT = [(150, 70, 1), (420, 140, .7), (900, 260, .3)]


def later(seconds, x):
    return np.r_[np.zeros(n(seconds)), x]


def grunt(r):
    """Kurzes, kehliges Schnarren, zwei- oder dreimal hintereinander."""
    p = 95 * r.uniform(.9, 1.12)
    parts = [later(k * .24, voice(r, .17, p * 1.15, p * .9, .45, DEER, .3)) for k in range(int(r.integers(2, 4)))]
    return mix(*parts)


def whistle(r, f0, f1, f2, length):
    """Orca-Ruf: gleitender Ton mit rauem Oberton."""
    t = np.linspace(0, 1, n(length))
    f = np.where(t < .4, f0 + (f1 - f0) * t / .4, f1 + (f2 - f1) * (t - .4) / .6) * (1 + .012 * np.sin(2 * np.pi * 9 * t * length))
    return (sweep(f) + .45 * sweep(f * 2) + .2 * sweep(f * 3)) * swell(length, .6)[:len(t)]


def clicks(r, length, rate):
    x = np.zeros(n(length))
    at = 0.0
    while at < length - .01:
        i, w = n(at), n(.004)
        x[i:i + w] += noise(r, w, 1800, 9000)[:len(x) - i] * np.exp(-np.linspace(0, 6, w))
        at += 1 / (rate * r.uniform(.85, 1.15))
    return x


def orca(r):
    k = r.integers(0, 3)
    call = whistle(r, 620, 1150, 880, .9) if k == 0 else whistle(r, 980, 700, 1350, .75) if k == 1 else whistle(r, 540, 820, 560, 1.1)
    return mix(.8 * call, .35 * clicks(r, .5, 26))


def blow(r):
    """Atemstoß: scharfer Beginn, dann rauscht das Wasser nach."""
    t = time(1.3)
    return mix(noise(r, len(t), 300, 5200) * np.minimum(t / .03, 1) * np.exp(-t * 4.2), .3 * later(.35, noise(r, n(.8), 900, 6000) * swell(.8)))


def splash(r):
    t = time(1.2)
    return mix(noise(r, len(t), 90, 2600) * np.exp(-t * 5), .5 * later(.12, noise(r, n(1.0), 800, 7000) * np.exp(-time(1.0) * 4.5)), .7 * drum(r, 62, .1))


def grind(r, length=.55, hits=5):
    """Stein mahlt auf Stein."""
    t = time(length)
    rub = noise(r, len(t), 90, 1100) * (.4 + .6 * np.abs(np.sin(2 * np.pi * r.uniform(7, 11) * t + r.uniform(0, 6)))) * swell(length, .5)[:len(t)]
    return mix(rub, .8 * stone(r, length, .05, 90, 2200, hits), .5 * crunch(r, length, 9, 500, 3800))


def snore(r):
    p = 48 * r.uniform(.92, 1.08)
    return mix(voice(r, 1.3, p, p * 1.25, .5, THROAT, .55) * swell(1.3, .8)[:n(1.3)], .5 * later(1.5, noise(r, n(1.1), 120, 900) * swell(1.1)))


def growl(r):
    p = 62 * r.uniform(.9, 1.1)
    return mix(voice(r, 1.1, p * 1.2, p * .8, .55, THROAT, .4), .3 * later(.1, grind(r, .7, 3)))


SOUNDS = {
    "entity.reindeer.ambient": (3, grunt, .7),
    "entity.reindeer.angry": (2, lambda r: voice(r, .7, 170 * r.uniform(.95, 1.05), 110, .5, DEER, .45), .8),
    "entity.reindeer.hurt": (2, lambda r: voice(r, .3, 260 * r.uniform(.93, 1.07), 170, .4, DEER, .3), .8),
    "entity.reindeer.death": (1, lambda r: voice(r, .9, 230, 80, .45, DEER, .4), .8),
    "entity.orca.ambient": (3, orca, .55),
    "entity.orca.blow": (2, blow, .9),
    "entity.orca.splash": (2, splash, .9),
    "entity.orca.hurt": (2, lambda r: whistle(r, 1500 * r.uniform(.95, 1.05), 1900, 1000, .35), .6),
    "entity.orca.death": (1, lambda r: whistle(r, 1300, 900, 320, 1.4), .6),
    "entity.troll.snore": (2, snore, .8),
    "entity.troll.crunch": (4, grind, .9),
    "entity.troll.ambient": (3, growl, .9),
    "entity.troll.windup": (2, lambda r: mix(voice(r, .9, 55, 120 * r.uniform(.95, 1.05), .5, THROAT, .4), .5 * grind(r, .8, 6)), .95),
    "entity.troll.slam": (2, lambda r: mix(1.2 * drum(r, 44, .16, .8, .5), stone(r, .8, .11, 60, 1500, 7), .4 * later(.08, crunch(r, .6, 22, 400, 3200))), 1.0),
    "entity.troll.harden": (1, lambda r: mix(*(later(.18 * k, (.5 + .1 * k) * stone(r, .4, .05, 250 + 90 * k, 3200, 3)) for k in range(8)), .5 * voice(r, 1.5, 85, 45, .5, THROAT, .4), .25 * crunch(r, 1.9, 50, 900, 5000)), .95),
    "entity.troll.hurt": (2, lambda r: mix(voice(r, .4, 95 * r.uniform(.94, 1.06), 65, .5, THROAT, .3), .5 * stone(r, .3, .04, 150, 2400, 3)), .9),
    "entity.troll.death": (1, lambda r: mix(voice(r, 1.4, 90, 34, .55, THROAT, .4), later(.8, stone(r, 1.2, .12, 70, 1700, 9)), .4 * later(.9, crunch(r, .9, 30, 500, 3600))), .95),
    "block.rune_stone.glow": (2, lambda r: mix(chime(r, 1.9, [294, 440, 587 * r.uniform(.99, 1.01)], .6), .25 * noise(r, n(1.4), 200, 900) * swell(1.4)), .6),
    "block.rune_stone.fade": (1, lambda r: chime(r, 1.6, [440, 330, 220], .5), .5),
    "entity.longship.row": (3, lambda r: mix(.7 * noise(r, n(.6), 150, 1500) * swell(.6, .8), .35 * later(.05, bone(r, .2, 240, 2)), .4 * later(.25, noise(r, n(.6), 700, 5000) * swell(.6))), .6),
    "entity.longship.creak": (3, lambda r: voice(r, .8, 130 * r.uniform(.85, 1.2), 175 * r.uniform(.85, 1.2), .7, [(520, 90, 1), (1150, 160, .6), (2100, 300, .25)], .08) * swell(.8, .7)[:n(.8)], .4),
}
write("fjord", SOUNDS)
