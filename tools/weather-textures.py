"""Zeichnet Partikel-, Block- und Item-Texturen des Wetter-Updates. Aufruf: python3 tools/weather-textures.py
Tiere und Staubteufel malt tools/weather-mobs.py."""
import math
from storm_paint import *

# ---------- Partikel ----------
ICE = ['#7f9fb8', '#a4c2d6', '#c8dfea', '#e6f3f7', '#ffffff']
P = {'a': ICE[0], 'b': ICE[1], 'c': ICE[2], 'd': ICE[3], 'e': ICE[4]}
sprite('particle/hail_0', ['.cdd.', 'ceedb', 'dedcb', 'cdcba', '.bba.'], P, 5, 5)
sprite('particle/hail_1', ['.dc.', 'dedb', 'cdba', '.ba.'], P, 4, 4)
sprite('particle/hail_2', ['cdc..', 'deedb', 'cedcb', '.bcba', '...a.'], P, 5, 5)
F = {'w': '#ffffff', 'l': '#e4f0f7', 'd': '#c3d8e6'}
sprite('particle/big_flake_0', ['...w...', '.w.l.w.', '..lwl..', 'wlwdwlw', '..lwl..', '.w.l.w.', '...w...'], F, 7, 7)
sprite('particle/big_flake_1', ['..w..', '.lwl.', 'wwdww', '.lwl.', '..w..'], F, 5, 5)
sprite('particle/big_flake_2', ['w.l.w', '.lwl.', 'lwdwl', '.lwl.', 'w.l.w'], F, 5, 5)
S = {'a': '#c79a5c', 'b': '#dcb274', 'c': '#ecca8f'}
sprite('particle/sand_gust_0', ['.bc.', 'bccb', 'abba', '.aa.'], S, 4, 4)
sprite('particle/sand_gust_1', ['bc', 'ab'], S, 2, 2)
sprite('particle/sand_gust_2', ['.cb..', 'bccba', '.abb.'], S, 5, 5)
sprite('particle/snow_gust_0', ['.lw.', 'lwwl', 'dlld', '.dd.'], F, 4, 4)
sprite('particle/snow_gust_1', ['wl', 'ld'], F, 2, 2)
sprite('particle/snow_gust_2', ['.wl..', 'lwwld', '.dll.'], F, 5, 5)


def puff(name, seed, w=16):
    """Wolke aus drei Stufen Deckkraft mit pixeligem Rand."""
    def f(x, y):
        dx, dy = (x - w / 2 + .5) / (w / 2), (y - w * .56) / (w * .36)
        d = (dx * dx + dy * dy) ** .5 + (rnd(x // 2, y // 2, seed) - .5) * .35
        return None if d > 1 else (238, 243, 246, 90 if d > .72 else 150 if d > .4 else 205)
    draw(name, f, w, w)


puff('particle/mist_0', 3)
puff('particle/mist_1', 8)
puff('particle/breath_0', 5, 8)
puff('particle/breath_1', 11, 8)
sprite('particle/ice_glint', ['.e.', 'eee', '.e.'], P, 3, 3)

# ---------- Neuschnee und Pfütze ----------
SNOW = ['#d3e2ee', '#e4eff7', '#f0f8fc', '#fbffff']


def snow(x, y):
    # Lockere Häufchen: wenige helle Kuppen mit Schatten rechts unten.
    for cx, cy, r in ((3, 3, 2), (11, 2, 2), (7, 8, 3), (14, 9, 2), (2, 12, 2), (11, 14, 2)):
        dx, dy = (x - cx + 8) % 16 - 8, (y - cy + 8) % 16 - 8
        if dx * dx + dy * dy <= r * r:
            return SNOW[3] if dx + dy < 1 else SNOW[2]
        if (dx - 1) ** 2 + (dy - 1) ** 2 <= r * r:
            return SNOW[1]
    return SNOW[2]


draw('block/fresh_snow', snow)
# Eine Schuhsohle links vorn, eine rechts hinten, dazu dunkler Rand: gedrückter Schnee.
SOLE = {(x, y) for x in range(3, 7) for y in range(9, 15)} | {(x, y) for x in range(9, 13) for y in range(1, 7)}
SOLE -= {(3, 9), (6, 14), (3, 14), (12, 1), (9, 6), (12, 6)}
draw('block/fresh_snow_tracks', lambda x, y: ('#b4c8da' if (x - 1, y) not in SOLE or (x, y - 1) not in SOLE else '#c6d8e6') if (x, y) in SOLE
     else SNOW[3] if (x - 1, y) in SOLE or (x, y - 1) in SOLE else snow(x, y))


def water(seed):
    def f(x, y):
        # Unregelmäßiger Umriss aus drei Wellen, damit nebeneinander liegende Pfützen ineinanderlaufen.
        a = math.atan2(y - 7.5, x - 7.5)
        r = 7.4 + 1.0 * math.sin(a * 3 + seed) + .7 * math.sin(a * 5 - seed * 2)
        d = max(abs(x - 7.5), abs(y - 7.5)) * .55 + math.hypot(x - 7.5, y - 7.5) * .45
        if d > r:
            return None
        if d > r - 1.1:
            return (74, 88, 98, 140)
        # Der helle Himmel spiegelt sich in der oberen Hälfte.
        return (126, 150, 166, 170) if y < 6 + 2 * math.sin(x * .5 + seed) else (100, 124, 142, 165)
    return f


draw('block/puddle_0', water(3))
draw('block/puddle_1', water(7))

# ---------- Hagel ----------
sprite('item/hailstone', [
    '', '', '',
    '.....aaaa.......',
    '...aaeeddaa.....',
    '..aeeeeedddab...',
    '..aeeeddddccb...',
    '.aeeeddeeddccb..',
    '.aeeddeeedccfb..',
    '.adedddddccffb..',
    '..adddcccccfb...',
    '..badccccfffb...',
    '...bbcffffbb....',
    '.....bbbbb......'], {'a': '#8fb1c8', 'b': '#5f86a3', 'f': '#a3c1d4', 'c': '#bdd6e4', 'd': '#d9eaf2', 'e': '#f6fcfe'})


# Gepresste Körner: große runde Kiesel, dicht an dicht, über den Rand hinweg kachelbar.
STONES = [(2, 2), (7, 1), (12, 3), (4, 6), (10, 7), (15, 8), (1, 11), (6, 11), (11, 12), (3, 15), (8, 15), (14, 14)]


def hail_block(x, y):
    near = sorted((((x - a + 8) % 16 - 8) ** 2 + ((y - b + 8) % 16 - 8) ** 2, i, (x - a + 8) % 16 - 8, (y - b + 8) % 16 - 8) for i, (a, b) in enumerate(STONES))
    d, i, dx, dy = near[0]
    if near[1][0] ** .5 - d ** .5 < .75:
        return '#a9c6d8' if dx + dy > 0 else '#bcd5e3'
    if dx + dy <= -2:
        return '#f2fafc'
    return '#d6e8f0' if i % 3 else '#e2eff5'


draw('block/hail_block', hail_block)

# ---------- Essen, Flaschenfrosch und Geweih ----------
# Hirschrücken: länglicher Braten mit hellem Knochenende und Fettrand, gebraten mit Kruste und Grillstreifen.
VENISON = [
    '', '',
    '..........oo....',
    '........oohho...',
    '......ooffmmo...',
    '....ooffmmmmmo..',
    '...offmmlmmmmo..',
    '..ofmmmllmmdmo..',
    '..ofmlmmmmmddo..',
    '.ofmmmmmsmmdo...',
    '.ofmmmssmmdo....',
    '.obmmmmmddo.....',
    'obBbmmdddo......',
    'oBBbodooo.......',
    '.oooo...........']
sprite('item/raw_venison', VENISON, {'o': '#4f1520', 'f': '#e9b9a8', 'm': '#a83242', 'l': '#c9505a', 'd': '#7e2232', 's': '#d98f8a', 'h': '#d2707a', 'b': '#cfc2a4', 'B': '#f1e9d2'})
sprite('item/cooked_venison', VENISON, {'o': '#351a0e', 'f': '#d9a261', 'm': '#8a4a24', 'l': '#a9642f', 'd': '#5f2f17', 's': '#3e1f10', 'h': '#b8763a', 'b': '#c4b48f', 'B': '#e9dcbb'})
# Froschschenkel: zwei gespreizte Keulen, die oben zusammenhängen.
LEGS = [
    '', '', '',
    '.....oooooo.....',
    '...oollmmmdoo...',
    '..ollmmmmmmmdo..',
    '.ollmmmoommmmdo.',
    '.olmmmo..ommmdo.',
    '.ommmdo..ommmdo.',
    '..ommdo..ommdo..',
    '...oomo..omoo...',
    '....omo..omo....',
    '...omo....omo...',
    '.oommo....ommoo.',
    'omomo......omomo',
    '.o.o........o.o.']
sprite('item/raw_frog_legs', LEGS, {'o': '#7c4f4a', 'l': '#f6dccb', 'm': '#e3b3a2', 'd': '#c98f82'})
sprite('item/cooked_frog_legs', LEGS, {'o': '#4d2a10', 'l': '#eab35a', 'm': '#c07c30', 'd': '#8f5420'})
sprite('item/tree_frog_bottle', [
    '',
    '......wccw......',
    '......cCCc......',
    '......w..w......',
    '.....w....w.....',
    '....w......w....',
    '...w..yggy..w...',
    '...w.gkggkg.w...',
    '...w.gGGGGg.w...',
    '...wgppppppgw...',
    '...wggppppggw...',
    '...wGggGGggGW...',
    '....W.aaaa.W....',
    '.....WWWWWW.....'], {'w': '#dcebf2', 'W': '#9fbccb', 'c': '#8a633c', 'C': '#b0875a', 'g': '#69b53d', 'G': '#3f8427', 'y': '#f5bd3a', 'k': '#17130b', 'p': '#e2e4ae', 'a': '#8bb8d0'})
sprite('item/antlers', [
    '',
    'o.o........o.o..',
    'olo........olo..',
    'omo.o....o.omo..',
    'omoolo..olomo...',
    '.ommo....ommo...',
    '..omo....omo....',
    'oo.omo..omo.oo..',
    'olooomoomooolo..',
    '.ommmmoommmmo...',
    '..ooomddmooo....',
    '....odddddo.....',
    '....odDDDdo.....',
    '.....odddo......',
    '......ooo.......'], {'o': '#6e5a38', 'l': '#ecdcb2', 'm': '#c4ae82', 'd': '#8a6238', 'D': '#a97c4b'})
draw('block/antlers', lambda x, y: ['#8f7a55', '#a99268', '#c4ae82', '#dcc89d'][1 + int(rnd(x // 2, y // 3, 4) * 2.9)])
draw('block/antlers_board', lambda x, y: '#6d4a29' if x in (0, 15) or y in (0, 15) else '#a97c4b' if (y + x // 5) % 4 else '#8a6238')
