"""Zeichnet die Block- und Item-Texturen des Gewitter-Updates. Aufruf: python3 tools/storm-textures.py
Tiere, Gegner und Donnergott malt tools/storm-mobs.py."""
from storm_paint import *

# ---------- Blitzkiefer ----------
BARK = ['#1f1c20', '#2a262a', '#363034', '#443c3f', '#544a4a']
INNER = ['#574d4a', '#6c615c', '#7e726b', '#90847b', '#a89b8e']
VEIN, VEIN_DARK = '#c9bba6', '#5f5551'
GLOW = ['#c46a12', '#f2a01e', '#ffd24a', '#fff3b0']


def bark(x, y):
    # Lange, senkrechte Borkenplatten mit versetzten Querrissen.
    plate = (x + (1 if (y // 5) % 2 and x > 7 else 0)) % 4
    if plate == 0:
        return BARK[0]
    if (y + (x // 4) * 5) % 8 == 0:
        return BARK[1]
    return BARK[{1: 3, 2: 2, 3: 1}[plate]] if rnd(x // 4, y // 4, 3) < 0.75 else BARK[{1: 4, 2: 3, 3: 2}[plate]]


CRACK = [(8, 0), (8, 1), (9, 2), (9, 3), (8, 4), (7, 5), (7, 6), (8, 7), (9, 8), (10, 9), (10, 10), (9, 11), (8, 12), (8, 13), (7, 14), (8, 15)]
BRANCH = [(6, 6), (5, 7), (4, 8), (4, 9), (11, 10), (12, 11), (12, 12)]


def crack(x, y):
    if (x, y) in CRACK:
        return GLOW[3] if y % 5 == 2 else GLOW[2]
    if (x - 1, y) in CRACK or (x, y) in BRANCH:
        return GLOW[1]
    return None


def top(inner_only):
    def f(x, y):
        d = max(abs(x - 7.5), abs(y - 7.5))
        if d > 6.6 and not inner_only:
            return BARK[1 + (x + y) % 2]
        ring = int(d)
        if (x, y) in ((8, 6), (9, 5), (9, 4), (7, 7), (7, 8), (6, 9), (6, 10)):
            return VEIN
        return INNER[[1, 3, 2, 3, 1, 3, 2, 1][ring]] if not (d > 6.6) else INNER[1]
    return f


draw('block/lightning_pine_log', bark)
draw('block/lightning_pine_log_top', top(False))
draw('block/stripped_lightning_pine_log_top', top(True))
draw('block/stripped_lightning_pine_log', lambda x, y: VEIN if (x, y) in ((4, 2), (5, 3), (5, 4), (4, 5), (11, 9), (10, 10), (10, 11), (11, 12)) else
     INNER[[2, 3, 3, 1, 2, 3, 2, 2, 3, 1, 3, 2, 2, 3, 1, 2][x]] if rnd(x, y // 5, 7) < 0.85 else INNER[2])
# Gespaltener Stamm: dunkler Spalt in der Borke, der Glutriss liegt als eigene, leuchtende Ebene darüber.
draw('block/split_lightning_pine_log', lambda x, y: '#120d0c' if any((x + i, y) in CRACK for i in (-2, 1)) or (x, y - 1) in BRANCH else bark(x, y))
draw('block/split_lightning_pine_log_glow', crack)


def planks(x, y):
    row, yy = y // 4, y % 4
    seam = {0: 11, 1: 3, 2: 13, 3: 6}[row]
    if yy == 3:
        return INNER[0]
    if x == seam:
        return INNER[0] if yy else INNER[1]
    # Feine helle Maserung wie ein Blitz: läuft durch zwei der vier Bretter.
    path = {0: [1, 1, 0, 0, 1, 2, 2, 1, 1, 0, 0], 2: [None] * 2 + [2, 1, 1, 0, 0, 1, 2, 2, 1, 1]}.get(row, [])
    if x < len(path) and path[x] is not None and path[x] == yy:
        return VEIN
    if row == 1 and (x, yy) in ((9, 0), (10, 1), (11, 1), (12, 2)):
        return VEIN
    if row == 3 and (x, yy) in ((9, 2), (10, 1), (11, 1), (12, 0), (13, 0)):
        return VEIN
    if yy == 0:
        return INNER[3]
    return INNER[2] if rnd(x // 3, y, 11) < 0.7 else INNER[1]


draw('block/lightning_pine_planks', planks)


def _needles():
    """Hängende Nadelbüschel: kurze Fächer an unregelmäßigen Stellen, kachelbar, dazwischen Schatten und wenige Lücken."""
    grid = [[0] * 16 for _ in range(16)]
    tufts = [(2, 1), (9, 0), (13, 4), (6, 4), (1, 7), (10, 8), (5, 10), (14, 11), (8, 13), (2, 13), (12, 15)]
    for i, (cx, cy) in enumerate(tufts):
        # Zweig oben, darunter vier Nadeln, die nach außen fallen.
        for dx, dy, k in ((0, 0, 3), (-1, 1, 2), (1, 1, 3), (-2, 2, 1), (0, 1, 2), (0, 2, 2), (2, 2, 2), (-3, 3, 1), (3, 3, 1), (0, 3, 1), (-1, 2, 1), (1, 2, 1)):
            if rnd(dx + 5, dy + i * 7, 25) < 0.86:
                x, y = (cx + dx) % 16, (cy + dy) % 16
                grid[y][x] = max(grid[y][x], k)
    return grid


NEEDLES = _needles()


def needles(x, y):
    k = NEEDLES[y][x]
    if k == 0 and rnd(x // 2, y // 2, 23) < 0.42:
        return None
    return ['#12443f', '#1c5d53', '#287767', '#3f9680'][k]


draw('block/lightning_pine_leaves', needles)
sprite('block/lightning_pine_sapling', ['', '.......c', '......bcb', '.....abbc', '......abb.c', '...c.aabbcb', '..bbc.abb', '...abbcbabc', '....aabbabbc', '..c...bab.cb', '..bbcaabbabb', '...aabbbaab', '......td', '......td', '.....ttd'],
       {'a': '#12443f', 'b': '#1c5d53', 'c': '#3f9680', 't': BARK[3], 'd': BARK[1]})
for a, b in (('sign', 'sign'), ('hanging_sign', 'hanging_sign')):
    recolor('block/alder_' + a, 'block/lightning_pine_' + b, INNER)
    recolor('item/alder_' + a, 'item/lightning_pine_' + b, INNER)
recolor('gui/signs/alder', 'gui/signs/lightning_pine', INNER)
recolor('gui/hanging_signs/alder', 'gui/hanging_signs/lightning_pine', INNER)


def door(part):
    def f(x, y):
        yy = y + (16 if part == 'bottom' else 0)
        if x in (0, 15) or yy in (0, 31):
            return INNER[0]
        # Fenster in Blitzform oben, Kupferband unten.
        if part == 'top' and (x, y) in {(8, 3), (9, 3), (7, 4), (8, 4), (7, 5), (6, 5), (6, 6), (7, 6), (8, 6), (9, 6), (8, 7), (7, 7), (7, 8), (6, 8), (6, 9)}:
            return None
        if yy in (14, 24):
            return '#c06f4b' if 1 < x < 14 else '#8a4630'
        if yy in (15, 25):
            return '#8a4630'
        if x == 2 and yy in (18, 19):
            return '#2b2d38'
        if x in (5, 10):
            return INNER[1]
        return INNER[3] if x in (1, 6, 11) else INNER[2]
    return f


draw('block/lightning_pine_door_top', door('top'))
draw('block/lightning_pine_door_bottom', door('bottom'))
draw('item/lightning_pine_door', lambda x, y: None if not (4 <= x <= 11 and y < 16) else (lambda c: c)(
    INNER[0] if x in (4, 11) or y in (0, 15) else None if (x, y) in ((8, 2), (7, 3), (8, 4), (7, 5)) else '#c06f4b' if y in (7, 12) else INNER[3] if x in (5, 8) else INNER[2]))
draw('block/lightning_pine_trapdoor', lambda x, y: INNER[0] if x in (0, 15) or y in (0, 15) else None if (x, y) in {(9, 3), (10, 3), (8, 4), (9, 4), (7, 5), (8, 5), (6, 6), (7, 6), (6, 7), (7, 7), (8, 7), (9, 7), (8, 8), (9, 8), (7, 9), (8, 9), (6, 10), (7, 10), (6, 11)}
     else '#c06f4b' if (x in (2, 13) and y in (2, 13)) else INNER[3] if x in (1, 5, 9) else INNER[1] if x in (4, 8, 12) else INNER[2])

# ---------- Schiefer ----------
SCH = ['#2c3345', '#363e53', '#414a61', '#4c566e', '#5a657e']


def schist(x, y):
    # Dünne, leicht schräge Lagen.
    v = (y * 2 + x // 5 + (1 if rnd(x // 5, y // 3, 31) < 0.3 else 0)) % 7
    return SCH[[2, 3, 3, 2, 1, 2, 3][v]]


def brick(x, y, w=8, off=4):
    row = y // 4
    xx = (x + (off if row % 2 else 0)) % w
    if y % 4 == 3 or xx == w - 1:
        return SCH[0]
    if y % 4 == 0 or xx == 0:
        return SCH[4] if y % 4 == 0 and xx < w - 2 else SCH[3]
    return SCH[2] if rnd((x + row * 3) // 3, y, 33) < 0.6 else SCH[3]


BOLT = {(9, 3), (10, 3), (8, 4), (9, 4), (7, 5), (8, 5), (6, 6), (7, 6), (6, 7), (7, 7), (8, 7), (9, 7), (8, 8), (9, 8), (7, 9), (8, 9), (6, 10), (7, 10), (6, 11), (5, 12)}
draw('block/schist', schist)
draw('block/schist_bricks', brick)
draw('block/chiseled_schist_bricks', lambda x, y: SCH[0] if x in (0, 15) or y in (0, 15) else SCH[4] if x == 1 or y == 1 else SCH[1] if x == 14 or y == 14
     else SCH[4] if (x, y) in BOLT else SCH[0] if (x - 1, y - 1) in BOLT or (x - 1, y) in BOLT else SCH[2])

# ---------- Blitzglas: sandfarbenes Glas mit verästeltem Muster, bei Gewitter leuchtet das Muster ----------
VEINS = {(3, 0), (3, 1), (4, 2), (5, 3), (5, 4), (6, 5), (7, 6), (7, 7), (8, 8), (8, 9), (9, 10), (10, 11), (10, 12), (11, 13), (12, 14), (12, 15),
         (8, 5), (9, 4), (10, 3), (10, 2), (11, 1), (12, 0), (6, 9), (5, 10), (4, 11), (3, 11), (2, 12), (1, 13), (0, 13), (11, 9), (12, 8), (13, 8), (14, 7), (15, 7)}


def glass(base, vein, side):
    def f(x, y):
        if (x, y) in VEINS:
            return vein
        if ((x + 1) % 16, y) in VEINS or (x, (y + 1) % 16) in VEINS:
            return side
        return base[int(rnd(x // 3, y // 2, 41) * 3)]
    return f


draw('block/lightning_glass', glass(['#c3b98e', '#cfc59a', '#d9d0a8'], '#f0ead0', '#a99f76'))
draw('block/lightning_glass_lit', glass(['#c9c49e', '#d6d1ab', '#e2dfbd'], '#e9fbff', '#8fdcf5'))
draw('block/lightning_glass_glow', lambda x, y: '#e9fbff' if (x, y) in VEINS else None)

# ---------- Funkenwolle ----------
draw('block/spark_wool', lambda x, y: '#8fe3ff' if (x, y) in {(3, 3), (4, 4), (11, 2), (12, 3), (7, 9), (8, 10), (13, 12), (2, 12), (3, 13)} else
     ['#b39a70', '#c4ab80', '#d2ba90', '#dfca a4'.replace(' ', '')][{0: 0, 1: 2, 2: 3, 3: 1}[(x + 2 * (y // 2) + (y % 2)) % 4]])
draw('block/spark_wool_powered', lambda x, y: '#ffffff' if (x, y) in {(3, 3), (4, 4), (11, 2), (12, 3), (7, 9), (8, 10), (13, 12), (2, 12), (3, 13)} else
     '#8fe3ff' if any((x + i, y + j) in {(3, 3), (4, 4), (11, 2), (12, 3), (7, 9), (8, 10), (13, 12), (2, 12), (3, 13)} for i, j in ((1, 0), (-1, 0), (0, 1), (0, -1))) else
     ['#b39a70', '#c4ab80', '#d2ba90', '#dfcaa4'][{0: 0, 1: 2, 2: 3, 3: 1}[(x + 2 * (y // 2) + (y % 2)) % 4]])

# ---------- Sturmlampe: Kupfergehäuse mit rundem Fenster, vier Helligkeiten ----------
CU = ['#6e3524', '#8a4630', '#a85a3c', '#c06f4b', '#d98d62']


def copper(x, y, w=16, h=16):
    if x in (0, w - 1) or y in (0, h - 1):
        return CU[1] if (y == h - 1 or x == w - 1) else CU[4]
    if (x in (2, w - 3) and y in (2, h - 3)):
        return CU[0]
    return CU[3] if rnd(x // 3, y // 3, 51) < 0.55 else CU[2]


for i, cols in enumerate((['#2b2d38', '#3a3f50', '#55607a'], ['#4a5c78', '#5f86a8', '#7fb0cf'], ['#5fb2d6', '#8fe3ff', '#c6f3ff'], ['#8fe3ff', '#d9f8ff', '#ffffff'])):
    def lamp(x, y, cols=cols):
        d = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
        if d > 5.6:
            return copper(x, y)
        if d > 4.6:
            return CU[0]
        return cols[2] if (x, y) in {(8, 4), (7, 5), (7, 6), (8, 7), (9, 8), (8, 9), (8, 10), (7, 11), (6, 7), (10, 9)} else cols[1] if d < 3 else cols[0]
    draw('block/storm_lamp_%d' % i, lamp)
draw('block/storm_lamp_top', lambda x, y: CU[0] if 5 <= x <= 10 and 5 <= y <= 10 and (x in (5, 10) or y in (5, 10)) else copper(x, y))

# ---------- Trommeln ----------
HIDE = ['#b8a477', '#cdb98f', '#d8c69f', '#e3d3af', '#ecdfc1']
WOODY = ['#33241a', '#4a3524', '#5b432e', '#6d5239']
DBOLT = {(8, 4), (9, 4), (7, 5), (8, 5), (6, 6), (7, 6), (5, 7), (6, 7), (7, 7), (8, 7), (9, 7), (10, 7), (8, 8), (9, 8), (7, 9), (8, 9), (6, 10), (7, 10), (6, 11)}


def head(on):
    def f(x, y):
        d = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
        if abs(x - 7.5) + abs(y - 7.5) > 11.5:
            return None  # Ecken frei: die Trommel ist achteckig
        if (x, y) in DBOLT:
            return '#ffffff' if on else '#23252e'
        if 5.6 < d < 6.6:
            a = (x * 3 + y * 5) % 7
            return (None if a > 4 else '#8fe3ff' if on else '#3a3f6a') or HIDE[2]
        if d > 7.4 or x in (0, 15) or y in (0, 15) or abs(x - 7.5) + abs(y - 7.5) > 10.5:
            return CU[3] if x + y < 15 else CU[1]
        if on and d < 5:
            return '#aeeaff' if rnd(x // 2, y // 2, 63) < 0.5 else '#d6f5ff'
        return HIDE[3] if rnd(x // 3, y // 3, 61) < 0.6 else HIDE[2]
    return f


draw('block/thunder_drum_top', head(False))
draw('block/thunder_drum_top_charged', head(True))


def drum_side(x, y):
    if y < 3 or y > 12:
        yy = y if y < 3 else y - 13
        return CU[4] if yy == 0 else CU[0] if yy == 2 else (CU[1] if x % 4 == 2 else CU[3])
    rope = abs(((y - 3) * 8 // 10) - (x % 16 if x % 16 < 8 else 15 - x % 16))
    if rope < 1:
        return HIDE[3] if y % 2 else HIDE[1]
    return WOODY[[0, 2, 3, 2][x % 4]]


draw('block/thunder_drum_side', drum_side)
SHRINE = {
    'blue': (['#2a55a8', '#3f74c9', '#8fb8f0'], {(4, 6), (5, 5), (6, 6), (7, 7), (8, 6), (9, 5), (10, 5), (11, 6), (4, 9), (5, 8), (6, 9), (7, 10), (8, 9), (9, 8), (10, 8), (11, 9)}),
    'yellow': (['#b57c10', '#e0a51c', '#ffd86a'], {(p[0], p[1]) for p in DBOLT}),
    'red': (['#7c1f22', '#b02f2c', '#e86a50'], {(x, y) for y in range(4, 13) for x in range(16) if abs(x - 7.5) < (3.6 if y < 6 else 2.6 if y < 8 else 1.6 if y < 11 else 0.6)}),
    'green': (['#17664a', '#259066', '#74d0a0'], {(5, 5), (6, 4), (7, 4), (8, 4), (9, 4), (10, 5), (11, 6), (11, 7), (11, 8), (10, 9), (9, 10), (8, 10), (7, 10), (6, 9), (6, 8), (6, 7), (7, 6), (8, 6), (9, 7), (8, 8), (4, 7), (4, 8)}),
}
for color, (cols, sign) in SHRINE.items():
    for lit in (False, True):
        def shrine(x, y, cols=cols, sign=sign, lit=lit):
            d = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
            if d > 7.3:
                return schist(x, y)
            if d > 6.2:
                return CU[3] if x + y < 15 else CU[1]
            if (x, y) in sign:
                return '#ffffff' if lit else HIDE[4]
            return cols[2] if lit else (cols[1] if rnd(x // 3, y // 3, 71) < 0.6 else cols[0])
        draw('block/shrine_drum_%s%s' % (color, '_lit' if lit else ''), shrine)

# ---------- Items ----------
sprite('item/spark_core', ['', '.......b', '..b....w....b', '...c..bwb..c', '....cbbwwbbc', '.....bwwwwd', '....bwwyywwd', '.bbwwwyyyywwbb', '..cwwwyyyywwwdd', '....bwwyywwd', '.....bwwwwd', '....cbbwwddc', '...c..bwd..c', '..d....w....d', '.......d'],
       {'b': '#8fe3ff', 'c': '#5fb2d6', 'd': '#3f86b8', 'w': '#f2fcff', 'y': '#ffe98a'})
RAW = {'o': '#5c1420', 'd': '#8c2230', 'm': '#b8343f', 'l': '#d65a5c', 'f': '#f3d9cc', 'F': '#dcb3a6', 'b': '#efe6cf', 'B': '#bcae8c'}
COOKED = {'o': '#3a1c10', 'd': '#5e3018', 'm': '#8a4a24', 'l': '#b06a34', 'f': '#d9a55c', 'F': '#b57f40', 'b': '#efe6cf', 'B': '#bcae8c', 'g': '#2c140c'}
# Bisonfleisch: dicker Nackenbraten mit Fettbuckel und quer liegendem Knochen.
BISON = ['', '......ofFo', '....offffFo', '...offfmmmdo', '..offmmllmmdo', '..ofmmllmmmmdo', '.offmllmmmmmdo', '.ofmmlmmbbmmddo', '.ofmmmmbbBmmddo', '.ofmmmmmBmmdddo', '..odmmmmmmdddo', '..oddmmmmdddo', '...ooddddddo', '.....oooooo']
sprite('item/raw_bison', BISON, RAW)
grill = [list(r.ljust(16, '.')) for r in BISON]
for y in range(4, 12):
    for x in range(16):
        if grill[y][x] in 'mld' and (x + y) % 5 == 0:
            grill[y][x] = 'g'
sprite('item/cooked_bison', [''.join(r) for r in grill], COOKED)
# Murmeltierfleisch: kleine runde Keule mit kurzem Pfotenknochen, Fettrand unten.
MARMOT = ['', '', '....oooo', '...ollmmoo', '..ollmmmmdo', '.ollmmmmmmdo', '.olmmmmmmmdo', '.ommmffmmmddo', '.odmffFfmmddo', '.oddmffmmddoBo', '..oddmmmddobbBo', '...ooddddoobBBo', '.....oooo.oBbo', '...........oo']
sprite('item/raw_marmot', MARMOT, dict(RAW, o='#7a3038', d='#b25058', m='#d67a78', l='#eca49c'))
sprite('item/cooked_marmot', [r.replace('mmm', 'mgm', 1) if i in (5, 7, 9) else r for i, r in enumerate(MARMOT)], COOKED)
# Donnerkeil: gezackter Keil aus Blitzglas in Kupferfassung mit Grünspan.
sprite('item/thunder_wedge', ['...........wc', '..........wwc', '.........wywc', '........wwyc', '.......wwycc..w', '......wwyycc.wc', '..g..wwyywccwwc', '..Gg.wyyywwwyc', '...GowyywwyycG', '...cCowwwyyc.gG', '..cCCCowwcc.gG', '.cCCrCCoo..gG', 'cCCrrCCCo', '.cCCCCCo', '..cooo'],
       {'w': '#f4fbff', 'c': '#7cc4de', 'y': '#ffe08a', 'g': '#74c0a6', 'G': '#3f7d6b', 'o': '#6e3524', 'C': '#c06f4b', 'r': '#8a4630', 'c2': '#d98d62'})
# Leere Fassung, solange der Keil unterwegs ist: nur der Umriss der Klinge.
sprite('item/thunder_wedge_empty', ['...........oo', '..........o.o', '.........o..o', '........o..o', '.......o..o...o', '......o..oo..oo', '..g..o..o..oo.o', '..Gg.o....o..o', '...Go......o.G', '...cCo....o.gG', '..cCCCo.oo..gG', '.cCCrCCoo..gG', 'cCCrrCCCo', '.cCCCCCo', '..cooo'],
       {'c': '#7cc4de', 'g': '#74c0a6', 'G': '#3f7d6b', 'o': '#6e3524', 'C': '#c06f4b', 'r': '#8a4630'})
# Trommelring: Kupferreif, oben statt eines Steins eine kleine Trommel.
sprite('item/drum_ring', ['', '.....kkkkkk', '....khhhhhhk', '....khbbhbhk', '....rrrrrrrr', '....RwRwwRwR', '.....rrrrrr', '....c.....co', '...cC......Co', '...cC......Co', '...cC......Co', '...oC......Co', '....cC....Co', '.....oCCCCo', '......oooo'],
       {'k': '#a99a6e', 'h': '#e3d3af', 'b': '#23252e', 'r': '#c06f4b', 'R': '#4a3524', 'w': '#ecdfc1', 'c': '#d98d62', 'C': '#c06f4b', 'o': '#6e3524'})
print('Gewitter-Texturen gemalt')
