"""Zeichnet die Block- und Item-Texturen des Nether-Updates. Aufruf: python3 tools/deadsea-textures.py
Tiere und Gegner malt tools/deadsea-mobs.py."""
import json, os
from PIL import Image
from storm_paint import *

SALT = ['#a48d7c', '#c7b09a', '#dccab3', '#eaddc9', '#f7efe1']
ROSE = ['#b98479', '#d3a091', '#e5bbab', '#f1d2c3']
ROCK = ['#75624f', '#8f7a62', '#a69076', '#bba689', '#cdbb9f']
BARK = ['#2f2140', '#422f57', '#553d6c', '#694c81', '#805f96']
INNER = ['#6c4a63', '#8a6279', '#a0748a', '#b5889b', '#c9a0ae']
POLYP = ['#b0757f', '#d8a3a3', '#ecc5bd', '#f6dfd3', '#fff6ea']
CRYSTAL = ['#9a5a78', '#bf7c93', '#dca3b0', '#f0c9cd', '#fdeeea']


def cells(points, w=16):
    """Kachelbare Zellen: (nächster Punkt, Abstand zur Grenze)."""
    def f(x, y):
        d = sorted((min((x - px - ox) ** 2 + (y - py - oy) ** 2 for ox in (-w, 0, w) for oy in (-w, 0, w)) ** 0.5, i) for i, (px, py) in enumerate(points))
        return d[0][1], d[1][0] - d[0][0]
    return f


# ---------- Salz ----------
CRUST = cells([(2, 3), (8, 1), (13, 5), (5, 8), (11, 11), (1, 13), (7, 14)])


def crust(x, y):
    # Aufgeplatzte Schollen: dunkler Riss, die Kante zum Licht hin hochgewölbt.
    cell, edge = CRUST(x, y)
    pal = [ROSE[2], '#efd6c6', '#f4e0d2', '#f9ebdf'] if cell == 3 else [SALT[1], '#e0d5c4', SALT[3], '#f6f0e5']
    if edge < 0.75:
        return '#ddc0b2' if (x * 5 + y * 3) % 5 == 0 else '#d3c5b2'
    left = CRUST((x - 1) % 16, y)[1] < 0.75 or CRUST(x, (y - 1) % 16)[1] < 0.75
    right = CRUST((x + 1) % 16, y)[1] < 0.75 or CRUST(x, (y + 1) % 16)[1] < 0.75
    return pal[3] if left else pal[1] if right else pal[2]


draw('block/salt_crust', crust)
FLAKES = [(1, 2, 4), (9, 1, 3), (5, 5, 5), (13, 6, 3), (2, 9, 3), (9, 10, 5), (4, 13, 4), (12, 14, 3)]


def salt_block(x, y):
    # Gepresstes Salz: ruhig, mit einzelnen kurzen Schuppen.
    for fx, fy, n in FLAKES:
        if y == fy and fx <= x < fx + n:
            return SALT[4]
        if y == fy + 1 and fx < x <= fx + n:
            return SALT[1] if (x + fx) % 5 else ROSE[2]
    return SALT[3] if rnd(x // 3, y // 2, 5) < 0.62 else SALT[2]


draw('block/salt_block', salt_block)


def salt_bricks(x, y):
    row, yy = y // 4, y % 4
    xx = (x + (4 if row % 2 else 0)) % 8
    if yy == 3 or xx == 7:
        return SALT[1] if (x + y) % 7 else ROSE[1]
    if yy == 0 or xx == 0:
        return SALT[4]
    return SALT[2] if yy == 2 or xx == 6 else SALT[3]


draw('block/salt_bricks', salt_bricks)
SPIRAL = ['................', '................', '....aaaaaaa.....', '...aa.....aa....', '..aa.......aa...', '..a...aaaa..a...', '..a..aa..aa.a...', '..a..a....a.a...', '..a..a.aa.a.a...',
          '..a..a..aaa.a...', '..aa.aa.....a...', '...a..aaaaaaa...', '...aa......aa...', '....aaaaaaaa....', '................', '................']


def chiseled(x, y):
    if x in (0, 15) or y in (0, 15):
        return SALT[4] if x == 0 or y == 0 else SALT[1]
    if SPIRAL[y][x] == 'a':
        return ROSE[0] if (x + y) % 9 else SALT[0]
    if SPIRAL[y - 1][x] == 'a' or SPIRAL[y][x - 1] == 'a':
        return SALT[4]
    return SALT[2]


draw('block/chiseled_salt_bricks', chiseled)


def crystal_block(x, y):
    # Vier Pyramiden, jede Seite mit eigenem Ton, das Licht kommt von oben links.
    bx, by = x // 8, y // 8
    dx, dy = x % 8 - 3.5, y % 8 - 3.5
    side = (0 if dy < 0 else 2) if abs(dy) > abs(dx) else (1 if dx > 0 else 3)
    k = {0: 4, 3: 3, 1: 2, 2: 1}[side]
    if max(abs(dx), abs(dy)) < 1:
        k = 4
    return CRYSTAL[max(0, k - (1 if (bx + by) % 2 else 0))]


draw('block/salt_crystal_block', crystal_block)
sprite('block/salt_crystal', ['', '.......e', '......ede', '......edc', '......edc.e', '..e...edc.ed', '.edc..edcbed', '.edc..edcbdc', '.edcb.edcbdc', '..dcb.edcbdc', '..dcbeedcbcb', '...cbedccbcb', '...bcedcbbcb', '...bbdccbabb', '....badcbab', '....aabbaa'],
       dict(zip('abcde', CRYSTAL)))
sprite('item/salt_crystal', ['', '.........ee', '........edc', '...e....edc', '..edc..eedcb', '..edc..edccb', '..edcb.edcbb', '...dcb.edcb..e', '...dcbeedcb.ed', '....cbedcb.edc', '....bbedcbedcb', '.....bdccbdcb', '.....bdcbbcba', '......bcbbba', '......abbaa'],
       dict(zip('abcde', CRYSTAL)))
# Salzlampe: rauer Kristall, innen glüht es.
GLOW = ['#c46a4e', '#e58d64', '#f7b184', '#ffd3a8', '#fff0d2']
LAMP = cells([(3, 2), (10, 1), (14, 7), (6, 7), (2, 11), (10, 12)])


def lamp(x, y):
    cell, edge = LAMP(x, y)
    if edge < 0.8:
        return GLOW[1] if (x * 3 + y) % 7 else ROSE[1]
    return (SALT[4] if cell in (1, 4) else GLOW[3] if cell in (0, 5) else GLOW[2]) if edge < 2.6 else GLOW[4]


draw('block/salt_lamp', lamp)
draw('block/salt_lamp_foot', lambda x, y: BARK[4] if y % 4 == 0 else BARK[2] if y % 4 == 3 else BARK[3])
# Salzspur: loses Häufchen in der Mitte und ein Streifen nach Norden; jede Abnutzung nimmt Körner weg.
HEAP = [(x, y) for y in range(16) for x in range(16) if ((x - 7.5) / 5.4) ** 2 + ((y - 7.5) / 5.0) ** 2 < 1 + rnd(x, y, 9) * 0.35 - 0.2]
for worn in range(4):
    keep = [1.0, 0.76, 0.5, 0.28][worn]

    def heap(x, y):
        if (x, y) not in HEAP or rnd(x, y, 31) > keep:
            return None
        return SALT[4] if (x, y - 1) not in HEAP or rnd(x, y, 7) < 0.3 else SALT[1] if (x, y + 1) not in HEAP else SALT[3]

    def line(x, y):
        if not 4 <= x <= 11 or y > 5 or rnd(x, y, 37) > keep or (x in (4, 11) and rnd(x, y, 3) < 0.45):
            return None
        return SALT[4] if x < 6 else SALT[1] if x > 9 else SALT[3]
    draw('block/salt_trail_dot_%d' % worn, heap)
    draw('block/salt_trail_line_%d' % worn, line)

# ---------- Riff ----------
REEF = cells([(3, 4), (11, 2), (7, 10), (14, 12), (1, 14)])


def reef_rock(x, y):
    # Versteinerte Koralle: flache Buckel mit kleinen Poren in Gruppen.
    cell, edge = REEF(x, y)
    if (x, y) in {(4, 3), (5, 5), (3, 6), (12, 3), (10, 4), (7, 9), (9, 11), (6, 12), (14, 11), (13, 14), (1, 13), (2, 15)}:
        return ROCK[1]
    if (x - 1, y - 1) in {(4, 3), (12, 3), (7, 9), (14, 11), (1, 13)}:
        return ROCK[4]
    if edge < 0.9:
        return ROCK[2]
    return ROCK[3] if cell % 2 == 0 or rnd(x // 3, y // 2, 13) < 0.6 else ROCK[2]


draw('block/reef_rock', reef_rock)


def bark(x, y):
    # Längsrippen, dazwischen Reihen kleiner Poren.
    rib = (x + (1 if 5 <= y < 11 and x > 5 else 0)) % 5
    if rib == 0:
        return BARK[0]
    if rib == 3 and (y + x) % 5 == 1:
        return BARK[0]
    if rib == 3 and (y + x) % 5 == 0:
        return BARK[4]
    return BARK[{1: 3, 2: 2, 3: 2, 4: 1}[rib]]


draw('block/reefwood_log', bark)


def rings(outer):
    def f(x, y):
        dx, dy = x - 7.5, y - 7.5
        d = max(abs(dx), abs(dy))
        if d > 6.6:
            return BARK[1 + (x + y) % 2] if outer else INNER[1]
        if d < 1.1:
            return INNER[0]
        # Koralle hat Strahlen statt Jahresringe.
        import math
        ray = int((math.atan2(dy, dx) / math.tau + 1) * 12) % 3
        return INNER[1] if ray == 0 else INNER[4] if ray == 1 and d < 5 else INNER[3]
    return f


draw('block/reefwood_log_top', rings(True))
draw('block/stripped_reefwood_log_top', rings(False))
draw('block/stripped_reefwood_log', lambda x, y: INNER[0] if x % 5 == 3 and (y + x) % 6 == 1 else INNER[[3, 3, 2, 2, 1, 3, 4, 3, 2, 1, 3, 3, 2, 3, 2, 1][x]])


def planks(x, y):
    # Schuppig versetzte, kurze Bretter.
    row, yy = y // 4, y % 4
    seams = {0: (5, 13), 1: (1, 9), 2: (6, 14), 3: (2, 11)}[row]
    if yy == 3:
        return INNER[1]
    if x in seams:
        return INNER[1]
    if (x - 1) in seams and yy == 1:
        return INNER[0]
    if yy == 0:
        return INNER[4]
    return INNER[3] if rnd(x // 4 + row, y, 17) < 0.7 else INNER[2]


draw('block/reefwood_planks', planks)
for f in ('block/%s_sign', 'block/%s_hanging_sign', 'item/%s_sign', 'item/%s_hanging_sign', 'gui/signs/%s', 'gui/hanging_signs/%s'):
    recolor(f % 'alder', f % 'reefwood', INNER)


def shelf(x, y):
    # Gleicher Aufbau wie jedes Regal (32x32): vorn oben Fächer, rechts die Rückseite, unten die drei Zustände mit Redstone.
    def hollow(x0, y0, x1, y1):
        if x0 <= x <= x1 and y0 <= y <= y1:
            return BARK[0] if y == y0 or x == x0 else BARK[2] if (x * 3 + y) % 7 == 0 else BARK[1]
        return None
    for box in ((1, 4, 4, 11), (6, 4, 9, 11), (11, 4, 14, 11), (1, 16, 30, 22), (0, 24, 15, 30), (17, 24, 30, 30)):
        c = hollow(*box)
        if c:
            return c
    if y in (0, 12, 23, 31):
        return INNER[4]
    if y in (2, 14) and x % 16 in (4, 5, 10, 11):
        return INNER[1]
    if x in (0, 15, 16, 31):
        return INNER[1]
    return INNER[3] if (x // 3 + y // 2) % 3 else INNER[2]


draw('block/reefwood_shelf', shelf, 32, 32)
WINDOW = {(4, 3), (5, 3), (6, 3), (9, 3), (10, 3), (11, 3), (4, 4), (6, 4), (7, 4), (8, 4), (9, 4), (11, 4), (5, 5), (6, 5), (9, 5), (10, 5), (4, 6), (6, 6), (7, 6), (8, 6), (9, 6), (11, 6), (4, 7), (5, 7), (6, 7), (9, 7), (10, 7), (11, 7)}


def door(x, yy):
    if x in (0, 15) or yy in (0, 31):
        return INNER[0]
    if yy < 16 and 3 <= x <= 12 and 2 <= yy <= 8:
        return None if (x, yy) in WINDOW else BARK[2] if (x + yy) % 3 else BARK[3]
    if x in (1, 14) or yy in (1, 10, 16, 30):
        return INNER[4] if x == 1 or yy in (1, 10, 16) else INNER[1]
    # Spirale im unteren Feld.
    if (x, yy) in {(5, 19), (6, 19), (7, 19), (8, 19), (9, 19), (10, 20), (10, 21), (10, 22), (10, 23), (9, 24), (8, 24), (7, 24), (6, 24), (5, 23), (5, 22), (5, 21), (6, 21), (7, 21), (8, 22)}:
        return INNER[0]
    if x == 2 and yy in (13, 14):
        return BARK[0]
    return INNER[3] if yy % 6 else INNER[2]


draw('block/reefwood_door_top', lambda x, y: door(x, y))
draw('block/reefwood_door_bottom', lambda x, y: door(x, y + 16))
draw('item/reefwood_door', lambda x, y: None if not 4 <= x <= 11 else INNER[0] if x in (4, 11) or y in (0, 15) else BARK[2] if 2 <= y <= 5 and x in (6, 9) else None if 2 <= y <= 5 and 6 <= x <= 9
     else INNER[0] if (x, y) in {(7, 9), (8, 9), (9, 10), (9, 11), (8, 12), (7, 12), (6, 11)} else INNER[4] if x == 5 or y in (1, 7) else INNER[3])
draw('block/reefwood_trapdoor', lambda x, y: INNER[0] if x in (0, 15) or y in (0, 15) else INNER[4] if x == 1 or y == 1 else INNER[1] if x == 14 or y == 14
     else INNER[3] if 6 <= x <= 9 or 6 <= y <= 9 else (None if (x % 7 in (3, 4) or y % 7 in (3, 4)) else BARK[3]))
DOTS = [(2, 2), (7, 1), (12, 3), (4, 6), (9, 6), (14, 8), (1, 10), (6, 11), (11, 11), (3, 15), (9, 15), (14, 13)]


def polyps(x, y):
    # Dicht stehende Blütenkelche mit dunkler Mitte.
    for i, (cx, cy) in enumerate(DOTS):
        dx, dy = (x - cx + 8) % 16 - 8, (y - cy + 8) % 16 - 8
        if (dx, dy) == (0, 0):
            return POLYP[1]
        if (dx, dy) in ((-1, 0), (0, -1), (-1, -1)):
            return POLYP[4]
        if (dx, dy) in ((1, 0), (0, 1)):
            return POLYP[3]
        if (dx, dy) == (1, 1):
            return POLYP[1]
    return POLYP[2] if rnd(x // 2, y // 2, 41) < 0.62 else POLYP[1]


draw('block/reef_polyps', polyps)
sprite('block/reef_sprout', ['', '..............e', '...e..........cb', '..eec....e....a', '...ba...eec..aa', '....a...cb..aa', '....ab...a.aab', '.e...ab..aaab', 'eec...ab.ab', '.ba....aaab', '..aa...aab', '...aab.ab', '.....aaab', '.......ab', '.......ab', '......aabb'],
       {'a': BARK[4], 'b': BARK[2], 'c': POLYP[1], 'e': POLYP[4]})
# Ammonitenhaus: Seitenfläche mit Spirale, Rand mit Rippen.
SHELL = ['#7a4636', '#9e6247', '#c08459', '#dba877', '#f0cf9f']


def shell_side(x, y):
    import math
    dx, dy = x - 7.5, y - 7.5
    r = math.hypot(dx, dy)
    if r > 7.6:
        return None
    a = math.atan2(dy, dx) / math.tau
    arm = (r / 2.6 - a) % 1
    if arm < 0.26:
        return SHELL[0]
    if arm < 0.5:
        return SHELL[4] if dx + dy < 2 else SHELL[3]
    return SHELL[2] if int((a + 1) * 14) % 2 else SHELL[1 if arm > 0.85 else 3]


draw('block/ammonite_shell', shell_side)
draw('block/ammonite_shell_rim', lambda x, y: SHELL[0] if y % 4 == 3 else SHELL[4] if y % 4 == 0 and 3 < x < 12 else SHELL[2] if 2 < x < 13 else SHELL[1])
# Versteinertes Herz
BONE = ['#6f6250', '#8e8069', '#aa9b80', '#c5b699', '#ddd0b5']
VEINS = {(7, 2), (7, 3), (6, 4), (6, 5), (7, 6), (8, 7), (9, 6), (10, 5), (11, 4), (8, 8), (7, 9), (6, 10), (5, 10), (4, 11), (8, 9), (9, 10), (9, 11), (10, 12), (3, 6), (4, 7), (5, 8), (6, 8), (12, 9), (11, 9), (10, 8), (9, 8)}
BRINE = ['#0f5f63', '#1c8a86', '#36b8aa', '#6fe0cc', '#c4fff0']


def heart(lit):
    def f(x, y):
        if (x, y) in VEINS:
            return (BRINE[4] if (x + y) % 3 == 0 else BRINE[3]) if lit else BRINE[0]
        if (x - 1, y) in VEINS or (x, y - 1) in VEINS:
            return BRINE[1] if lit else BONE[1]
        if x in (0, 15) or y in (0, 15):
            return BONE[1]
        return BONE[3] if rnd(x // 3, y // 3, 51) < 0.6 else BONE[2] if y > 7 else BONE[4]
    return f


draw('block/petrified_heart', heart(False))
draw('block/petrified_heart_beating', heart(True))
draw('block/petrified_heart_top', lambda x, y: BONE[1] if x in (0, 15) or y in (0, 15) else (BONE[0] if max(abs(x - 7.5), abs(y - 7.5)) < 2 else BRINE[0]) if max(abs(x - 7.5), abs(y - 7.5)) < 3 else BONE[4] if max(abs(x - 7.5), abs(y - 7.5)) < 4 else BONE[3 if (x // 3 + y // 3) % 2 else 2])
draw('block/petrified_heart_top_beating', lambda x, y: BONE[1] if x in (0, 15) or y in (0, 15) else BRINE[4 if max(abs(x - 7.5), abs(y - 7.5)) < 1 else 3] if max(abs(x - 7.5), abs(y - 7.5)) < 3 else BRINE[1] if max(abs(x - 7.5), abs(y - 7.5)) < 4 else BONE[3 if (x // 3 + y // 3) % 2 else 2])


# ---------- Lauge: zähe, langsame Schlieren ----------
def animate(name, size, frames, fn, time):
    import math
    img = Image.new('RGBA', (size, size * frames))
    for f in range(frames):
        t = f / frames * math.tau
        for y in range(size):
            for x in range(size):
                img.putpixel((x, y + f * size), rgb(fn(x, y, t)))
    save(name, img)
    with open(os.path.join(TEX, name + '.png.mcmeta'), 'w') as h:
        json.dump({'animation': {'frametime': time}}, h)
        h.write('\n')


def brine(flow):
    import math
    W = math.tau / 16

    def f(x, y, t):
        n = math.sin(x * W + math.sin(y * W + t) * 1.3) + math.sin(y * W * 2 - x * W + (-2 * t if flow else t)) * 0.8 + math.sin((x + y) * W * 2 + t) * 0.45
        k = 4 if n > 1.98 else 3 if n > 1.35 else 2 if n > -0.9 else 1
        return ['', '#2aa096', '#33b2a5', '#49c6b5', '#8ce6d6'][k] + 'd8'
    return f


animate('block/brine_still', 16, 32, brine(False), 3)
animate('block/brine_flow', 32, 32, brine(True), 2)

# ---------- Items ----------
sprite('item/salt', ['', '', '', '.......ee', '......eddc', '.....eedddb', '.....cdddcb..e', '......bbcb..edc', '..ee....b...cdb', '.eddc..e.....b', '.cddcbedd', '..cbb.ddccb.ee', '...b..cdcb.eddb', '......bbb..cdcb', '............bb'],
       {'e': SALT[4], 'd': SALT[3], 'c': SALT[2], 'b': SALT[0]})
sprite('item/brine_bucket', ['', '', '...ssssssssss', '..sSbcccdccbSs', '..sBbccdcccbBs', '..sSBBBBBBBBSk', '..sSmSSSSSmmMk', '...sSmSSSmmMk', '...sSmSSSmmMk', '...sSmSSSmmMk', '....sSmSSmMk', '....sSmSSmMk', '....sSmSSmMk', '.....kkkkkk'],
       {'s': '#5f5f66', 'S': '#d6d6d8', 'm': '#a9a9ad', 'M': '#828287', 'k': '#3b3b40', 'b': BRINE[1], 'B': BRINE[2], 'c': BRINE[3], 'd': BRINE[4]})
# Rochenflügel: dreieckiges Filet mit strahlenförmigen Knorpeln.
WING = ['', '...oo', '..ohhoo', '..ohmlhoo', '..ommlmmhoo', '.ohmlmmlmmhoo', '.ommlmlmmlmmho', '.omlmmlmlmmlmmo', '.omlmlmmlmmlmmo', '.ollmlmlmmlmmso', '.oslmlmlmlmmso', '..oslmlmlmsso', '...osslmsso', '....oosooo', '......o']
sprite('item/raw_ray', WING, {'o': '#8a4a4e', 's': '#c07a78', 'm': '#dfa29a', 'l': '#f3cdbd', 'h': '#fbe6d6'})
GRILLED = [''.join('g' if c in 'mlhs' and (x + 2 * y) % 9 in (0, 1) and y > 2 else c for x, c in enumerate(r)) for y, r in enumerate(WING)]
sprite('item/cooked_ray', GRILLED, {'o': '#4e2a18', 's': '#8a5228', 'm': '#b97a3c', 'l': '#dba75c', 'h': '#f0cd86', 'g': '#6b3a1c'})
# Ammonitenfleisch: eingerollter Fuß mit Fangarmen.
CURL = ['', '....ooooo', '..oohhhhmoo', '..ohhmmmmmmo', '.ohmmoooommmo', '.ohmoo..oommo', '.ohmo.oo.ommo', '.ommo.omoommso', '.ommooohmmmso', '..ommmhmmmso.oo', '..osmmmmmssoomo', '...oosssmmmmmo', '.....ooommsoo', '....omoomoomo', '....oo.oo..oo']
sprite('item/raw_ammonite', CURL, {'o': '#7c4a68', 's': '#a8708c', 'm': '#cf9aac', 'h': '#efc9cc'})
sprite('item/cooked_ammonite', [''.join('g' if c in 'mhs' and (x - y) % 5 == 0 else c for x, c in enumerate(r)) for y, r in enumerate(CURL)], {'o': '#4a2414', 's': '#8f4d24', 'm': '#c07a3a', 'h': '#eab968', 'g': '#743c1c'})
# Salzherz: kantiges Kristallherz, durch das ein türkiser Riss läuft.
sprite('item/salt_heart', ['', '...ooo...ooo', '..oeedo.oedco', '.oeeddcoeddcco', '.oeddddtcdddco', '.oedddttcddcbo', '.oddddtcdddcbo', '.oddcddttcccbo', '..ocddctuccbo', '...ocdcttcbo', '....occctbo', '.....occbo', '......obo', '.......o'],
       {'o': '#7d4560', 'e': CRYSTAL[4], 'd': CRYSTAL[3], 'c': CRYSTAL[2], 'b': CRYSTAL[1], 't': BRINE[2], 'u': BRINE[4]})
sprite('item/moray_tooth', ['', '', '..........oo', '.........ogo', '.......oogGo', '......oeGGgo', '.....oeedggo', '....oeeddoo', '....oeddo', '...oeedo', '...oedso', '...oeso', '...oeso', '....oo'],
       {'o': '#6d5a49', 'e': '#fdf8ea', 'd': '#e8dcc2', 's': '#c6b594', 'g': '#9a4059', 'G': '#c4667a'})


# ---------- Knochenharpune ----------
BONE = ['#7d6a4c', '#a8946e', '#cdbb94', '#e8dcba', '#fbf4de']
TURQ = ['#1c6f6d', '#2aa99c', '#77e2d0']


def outlined(name, px, dark):
    """Setzt um alle Pixel einen Rand im dunklen Ton des Materials, an das er grenzt."""
    def pick(x, y):
        if (x, y) in px:
            return px[x, y][0]
        for dx, dy in ((-1, 0), (0, -1), (1, 0), (0, 1)):
            if (x + dx, y + dy) in px:
                return dark[px[x + dx, y + dy][1]]
    draw(name, pick)


shaft, head = {}, {}
for i in range(8):
    shaft[(3 + i, 13 - i)] = (BARK[4] if i % 3 else BARK[3], 'w')
    shaft[(3 + i, 12 - i)] = (BARK[3] if i % 3 else BARK[2], 'w')
for x, y in ((1, 13), (1, 14), (2, 15), (3, 15), (4, 14)):
    shaft[(x, y)] = (BONE[3] if x + y < 16 else BONE[2], 'b')
for x, y, c in ((8, 6, 2), (9, 7, 1), (9, 6, 2), (8, 7, 1), (10, 7, 0), (9, 5, 2)):
    shaft[(x, y)] = (TURQ[c], 't')
for i in range(4):
    head[(10 + i, 5 - i)] = (BONE[4], 'b')
    head[(10 + i, 4 - i)] = (BONE[3], 'b')
    head[(11 + i, 5 - i)] = (BONE[2], 'b')
head[(14, 1)] = (BONE[4], 'b')
for i, (x, y) in enumerate(((9, 3), (8, 2), (7, 2), (6, 2), (5, 3), (4, 4))):
    head[(x, y)] = (BONE[4 if i < 4 else 3], 'b')
    head[(15 - y, 15 - x)] = (BONE[3 if i < 3 else 2], 'b')
EDGE = {'w': BARK[0], 'b': BONE[0], 't': TURQ[0]}
outlined('item/bone_harpoon_empty', shaft, EDGE)
outlined('item/bone_harpoon', {**shaft, **head}, EDGE)


def harpoon(x, y):
    # Vier Felder für das Modell in der Hand: Knochen, Schaft, Band, dunkler Knochen.
    if y < 16:
        if x < 16:
            return BONE[4] if x % 5 == 1 else BONE[2] if (x * 3 + y // 3) % 7 == 0 else BONE[3]
        return BARK[4] if (x + y // 5) % 4 == 0 else BARK[2] if (x + y // 5) % 4 == 2 else BARK[3]
    if x < 16:
        return TURQ[(y // 2) % 3]
    return BONE[1] if (x + y // 2) % 4 else BONE[2]


draw('item/bone_harpoon_in_hand', harpoon, 32, 32)
# Kette: links Glieder von der Seite, rechts von oben; ein Bild deckt genau einen Block ab.


def chain(x, y):
    k, r = x % 8, (y + (4 if x >= 8 else 0)) % 8
    if 1 <= r <= 6:
        if r in (1, 6):
            return BONE[1] if k in (3, 4) else BONE[0] if k in (2, 5) else None
        return BONE[3] if k == 2 else BONE[1] if k == 5 else None
    return BONE[2] if k in (3, 4) else None


draw('entity/deadsea/harpoon_chain', chain)

# ---------- Laugenring: heller Knochenreif, statt des Steins ein Tropfen Lauge ----------
sprite('item/brine_ring', ['.......t', '......tut', '.....tuuut', '.....uwuuT', '.....uuuuT', '....b.TTT.bo', '...beb...bBo', '..beb.....bBo', '..be.......Bo', '..be.......Bo', '..bB.......Bo', '..oBb.....bBo', '...oBbb.bbBo', '....oBBBBBo', '.....ooooo'],
       {'t': TURQ[1], 'u': TURQ[2], 'w': '#f0fffb', 'T': TURQ[0], 'b': BONE[3], 'e': BONE[4], 'B': BONE[2], 'o': BONE[0]})
worn = Image.open(os.path.join(TEX, 'entity', 'artifact_worn.png')).convert('RGBA')
for y in range(6):
    for x in range(20):
        worn.putpixel((40 + x, 46 + y), rgb(BONE[3 if x % 5 == 1 else 1 if y > 4 else 2]))
for y in range(4):
    for x in range(8):
        worn.putpixel((40 + x, 53 + y), rgb(TURQ[2 if x < 4 and y < 3 else 1]))
save('entity/artifact_worn', worn)
print('Texturen des Nether-Updates gemalt')
