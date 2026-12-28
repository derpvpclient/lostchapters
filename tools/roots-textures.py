"""Zeichnet die Block- und Item-Texturen des Wurzelhöhlen-Updates. Aufruf: python3 tools/roots-textures.py
Die Figuren hat tools/roots-mobs.py."""
from storm_paint import *

BARK = ['#2e211e', '#40302a', '#554038', '#6b5247', '#84685a']
WOOD = ['#7a4238', '#96554a', '#b06a5a', '#c27d69', '#d6967f']
GLOW = ['#a8461a', '#dd7424', '#ffa838', '#ffd873', '#fff3bd']
EARTH = ['#2c1f19', '#382820', '#443127', '#513b2e', '#614836']
SOIL = ['#4a3324', '#5d412d', '#735238', '#886446', '#9c7656']
STRAND = ['#4c382c', '#69503d', '#8a6c51', '#a98a68', '#c5a883']


# ---------- Wurzelholz: drei Wurzeln, die sich umeinander schlängeln ----------
def sway(y):
    return int(round(1.7 * math.sin(2 * math.pi * y / 16)))


ROOTS = ((0, 6), (6, 4), (10, 6))


def strand_at(x, y):
    """Welche Wurzel, wie weit von ihrem linken Rand, wie breit."""
    u = (x + sway(y)) % 16
    return next((i, u - a, w) for i, (a, w) in enumerate(ROOTS) if a <= u < a + w)


def bark(x, y):
    i, a, w = strand_at(x, y)
    if a == w - 1:
        return BARK[0]
    if a == 0:
        return BARK[4 if (y + i * 5) % 16 < 9 else 3]
    if a == w - 2:
        return BARK[1]
    # Kurze Risse längs der Faser.
    if a == 2 and (y + i * 6) % 16 in (3, 4, 5, 12):
        return BARK[1]
    return BARK[3 if a == 1 and (y + i * 7) % 16 < 6 else 2]


draw('block/rootwood_log', bark)


def glowing(x, y):
    i, a, w = strand_at(x, y)
    t = (y + i * 6) % 16
    if a == w - 1 and t < 11:
        return GLOW[1 if t in (0, 10) else 2 if t in (1, 2, 8, 9) else 3]
    if a == w - 2 and 2 < t < 8:
        return GLOW[1]
    if a == 0 and strand_at(x - 1, y)[0] != i and 2 < (y + (i - 1) % 3 * 6) % 16 < 9:
        return '#a4603a'
    return bark(x, y)


draw('block/glowing_root', glowing)


def cut(edge, lit=False):
    # Kein runder Baumstamm: drei zusammengewachsene Wurzeln, jede mit eigenem Kern.
    cores = ((4.6, 5, 1), (11, 5.6, .95), (7, 11.2, 1.1))

    def f(x, y):
        m = max(abs(x - 7.5), abs(y - 7.5))
        if m > 6.6:
            return BARK[(1 if (x + y) % 3 else 2) + (x + y < 9)] if edge else WOOD[1]
        ds = sorted((math.hypot(x - a, y - b) / s, n) for n, (a, b, s) in enumerate(cores))
        if ds[1][0] - ds[0][0] < .75:
            return GLOW[2 if ds[0][0] < 4 else 1] if lit else WOOD[0]
        ring = int(ds[0][0] + .45)
        return WOOD[1] if ring == 0 else WOOD[2] if ring % 2 == 0 else WOOD[4 if x + y < 11 else 3]
    return f


draw('block/rootwood_log_top', cut(True))
draw('block/glowing_root_top', cut(True, True))
draw('block/stripped_rootwood_log_top', cut(False))


def stripped(x, y):
    i, a, w = strand_at(x, y)
    if a == w - 1:
        return WOOD[1]
    if a == 0:
        return WOOD[4 if (y + i * 5) % 16 < 10 else 3]
    return WOOD[2 if a == w - 2 or a == 2 and (y + i * 6) % 16 in (4, 5, 6) else 3]


draw('block/stripped_rootwood_log', stripped)


def planks(x, y):
    # Vier Bretter; die Maserung wellt sich, wie die Wurzel gewachsen ist.
    row, b = divmod(y, 4)
    if b == 3:
        return WOOD[0]
    if x == (4, 12, 8, 1)[row]:
        return WOOD[1]
    wave = (1 if (x + row * 5) % 16 in range(3, 9) else 0) + (1 if (x + row * 5) % 16 in range(11, 14) else 0) * 2
    if b == 0:
        return WOOD[3 if (x + row * 3) % 16 in range(5, 9) else 4]
    if b == wave and (x + row * 3) % 5:
        return WOOD[2]
    return WOOD[3]


draw('block/rootwood_planks', planks)
for f in ('block/%s_sign', 'block/%s_hanging_sign', 'item/%s_sign', 'item/%s_hanging_sign', 'gui/signs/%s', 'gui/hanging_signs/%s'):
    recolor(f % 'alder', f % 'rootwood', WOOD)


def shelf(x, y):
    # Gleicher Aufbau wie jedes Regal (32x32).
    for x0, y0, x1, y1 in ((1, 4, 4, 11), (6, 4, 9, 11), (11, 4, 14, 11), (1, 16, 30, 22), (0, 24, 15, 30), (17, 24, 30, 30)):
        if x0 <= x <= x1 and y0 <= y <= y1:
            return BARK[0] if y == y0 or x == x0 else BARK[1]
    if y in (0, 12, 23, 31):
        return WOOD[4]
    if x in (0, 15, 16, 31):
        return WOOD[0]
    return WOOD[2 if (x + sway(y)) % 5 == 0 else 3]


draw('block/rootwood_shelf', shelf, 32, 32)


# Tür: Rahmen, in dem sich Wurzeln kreuzen. Oben kann man hindurchsehen.
def door(x, y):
    if x in (0, 15) or y in (0, 31):
        return WOOD[0]
    if x in (1, 14) or y in (1, 30):
        return WOOD[4 if x == 1 or y == 1 else 2]
    if y in (14, 15, 16) and 2 <= x <= 13:
        if (x, y) in ((12, 15), (12, 16)):
            return GLOW[3 if y == 15 else 1]
        return WOOD[{14: 4, 15: 3, 16: 1}[y]]
    if 2 <= y <= 13 or 17 <= y <= 29:
        c = 5.2 * math.sin((y - (2 if y < 15 else 17)) / (11 if y < 15 else 12) * math.pi)
        for n, p in enumerate((7.5 - c, 7.5 + c)):
            d = x - p
            if -1 <= d <= 1:
                return BARK[4 if d < -.3 else 2 if d > .4 else 3]
        if y > 16:
            return WOOD[1 if abs(x - 7.5) < c else 3] if abs(x - 7.5) > c or (x + y) % 4 else WOOD[2]
        return WOOD[3] if abs(x - 7.5) > c else None
    return WOOD[3]


draw('block/rootwood_door_top', door)
draw('block/rootwood_door_bottom', lambda x, y: door(x, y + 16))
sprite('item/rootwood_door', [
    '....00000000',
    '....0433332a',
    '....043rs33a',
    '....04r..s3a',
    '....0r....sa',
    '....0r....sa',
    '....04r..s3a',
    '....043rs32a',
    '....0444422a',
    '....01rs1g1a',
    '....0r1111sa',
    '....0r1111sa',
    '....0r1111sa',
    '....04r11s2a',
    '....0433222a',
    '....aaaaaaaa'], {'0': WOOD[1], 'a': WOOD[0], '1': WOOD[1], '2': WOOD[2], '3': WOOD[3], '4': WOOD[4], 'r': BARK[4], 's': BARK[2], 'g': GLOW[2]})


def trapdoor(x, y):
    m = max(abs(x - 7.5), abs(y - 7.5))
    if m > 7:
        return WOOD[0]
    if m > 6:
        return WOOD[4] if x + y < 15 else WOOD[2]
    # Ein Wurzelring mit vier Ausläufern in die Ecken.
    r = math.hypot(x - 7.5, y - 7.5)
    if 2.6 < r < 4.7:
        return BARK[4 if x + y < 12 else 3 if x + y < 17 else 2]
    if abs(abs(x - 7.5) - abs(y - 7.5)) < 1.1 and r >= 4.7:
        return BARK[4 if x < 8 and y < 8 else 2]
    if m > 5:
        return WOOD[3 if x + y < 15 else 2]
    return None


draw('block/rootwood_trapdoor', trapdoor)


# ---------- Humus: dunkle Krume in Klumpen, wenige Wurzelhaare und ein Engerling ----------
CLODS = ((2, 2), (7, 1), (12, 3), (4, 6), (10, 7), (15, 8), (1, 10), (6, 11), (12, 12), (3, 14), (9, 15))


def humus(x, y):
    ds = sorted((((x - a + 8) % 16 - 8) ** 2 + (((y - b + 8) % 16 - 8) * 1.25) ** 2, n) for n, (a, b) in enumerate(CLODS))
    (d, n), (e, _) = ds[0], ds[1]
    if e - d < 2.6:
        return EARTH[1]
    a, b = CLODS[n]
    dx, dy = (x - a + 8) % 16 - 8, (y - b + 8) % 16 - 8
    return EARTH[3 if dx + dy < 0 and dy <= 0 and n % 3 else 2]


HAIRS = {(5, 3): 4, (6, 4): 4, (6, 5): 3, (13, 9): 4, (12, 10): 4, (12, 11): 3, (1, 13): 4, (2, 12): 4}
draw('block/humus', lambda x, y: EARTH[HAIRS[x, y]] if (x, y) in HAIRS else humus(x, y))


# ---------- Wurzelstrang: zwei verdrehte Fasern, unten läuft er in Haarwurzeln aus ----------
def twine(x, y, tip=False):
    px = None
    for k, phase in enumerate((0, math.pi)):
        w = 2 * math.pi * y / 16 + phase
        cx, front = 7.5 + 1.9 * math.sin(w), math.cos(w) > 0
        if abs(x - cx) < 1.05:
            c = STRAND[(3 if front else 1) + (x < cx and front)]
            if px is None or front:
                px = c
    if px and not (tip and y > 11 and (x + y) % 2):
        return px
    hairs = {(4, 3): 2, (3, 4): 2, (3, 5): 1, (11, 9): 2, (12, 10): 2, (12, 11): 1, (4, 13): 2, (3, 14): 1} if not tip else {
        (4, 2): 2, (3, 3): 2, (3, 4): 1, (11, 6): 2, (12, 7): 2, (12, 8): 1, (5, 12): 2, (4, 13): 1, (10, 12): 2, (11, 13): 1, (7, 14): 1}
    return STRAND[hairs[x, y]] if (x, y) in hairs else None


draw('block/root_strand', twine)
draw('block/root_strand_tip', lambda x, y: twine(x, y, True) if y < 15 else None)
sprite('item/root_strand', [
    '................',
    '......0000......',
    '....00433200....',
    '...0432112320...',
    '..043100001320..',
    '..03200..00230..',
    '..0320....0230..',
    '..0320....0230..',
    '..0232000.0230..',
    '...023443002320.',
    '....0022234320..',
    '......0002220...',
    '....2...0320....',
    '.....2.032020...',
    '......220..020..',
    '................'], dict(zip('01234', STRAND)))


# ---------- Leuchtknolle: warme Knolle mit hellem Bauch, oben runzlige Haut ----------
def tuber(x, y):
    # Oben 8 Zeilen Seite (zur Haut hin dunkler), darunter links die helle Kuppe, rechts die Schulter.
    if y < 8:
        if (x, y) in ((1, 7), (2, 7), (2, 6), (5, 7), (8, 7), (9, 7), (9, 6), (9, 5), (13, 7)):
            return BARK[4]
        k = (3, 3, 2, 2, 2, 1, 1, 0)[y]
        light, dark = ((1, 1), (1, 2), (2, 1), (6, 3), (11, 1), (11, 2)), ((4, 2), (5, 4), (8, 3), (14, 3), (14, 4))
        return GLOW[k + ((x, y) in light) - ((x, y) in dark)]
    if x < 8:
        return GLOW[4 if (x, y) in ((1, 9), (2, 9), (1, 10)) else 2 if (x, y) in ((4, 12), (3, 13), (6, 10)) else 3]
    return GLOW[1 if (x + y * 3) % 7 == 0 else 2]


draw('block/glow_tuber', tuber)
draw('block/glow_tuber_skin', lambda x, y: BARK[4 if (x + 2 * y) % 7 == 0 else 3 if (x // 2 + y) % 3 else 2])
sprite('block/glow_tuber_roots', ['.a..b....a...b..', 'ab..ab..ab..b.a.', '.b...b.a.b.ab...', '..b..a.b.a..b...'], {'a': STRAND[2], 'b': STRAND[1]})
sprite('item/glow_tuber', [
    '................',
    '.......b...b....',
    '....b..bb.b.....',
    '.....b.cbb......',
    '.....bbcdb......',
    '....0cdddc0.....',
    '...0122ccd10....',
    '..013332221100..',
    '..0344333222110.',
    '.013443332222110',
    '.013433322222110',
    '.01333332222110.',
    '..0133222221110.',
    '..0112222111100.',
    '...00111111000..',
    '.....000000.....'], {'0': '#7d3212', '1': GLOW[1], '2': GLOW[2], '3': GLOW[3], '4': GLOW[4], 'b': STRAND[1], 'c': BARK[3], 'd': BARK[4]})


# ---------- Maulwurfshügel: lockere, frisch aufgeworfene Erde ----------
LUMPS = ((1, 1), (6, 3), (11, 1), (14, 5), (3, 6), (9, 7), (0, 10), (6, 11), (12, 10), (3, 14), (9, 14), (14, 14))


def loose(x, y):
    # Runde Bröckchen, jedes oben links beleuchtet.
    d, n = min((((x - a + 8) % 16 - 8) ** 2 + ((y - b + 8) % 16 - 8) ** 2, n) for n, (a, b) in enumerate(LUMPS))
    a, b = LUMPS[n]
    t = (x - a + 8) % 16 - 8 + (y - b + 8) % 16 - 8
    return SOIL[0 if d > 7 else 3 if d < 4 and t <= 0 and n % 3 else 1 if d > 4 and n % 2 else 2]


draw('block/molehill', loose)
sprite('item/molehill', [
    '................',
    '................',
    '................',
    '................',
    '.......000......',
    '.....0034300....',
    '....034432210...',
    '....0332231210..',
    '...034321322110.',
    '..0344233212210.',
    '..03323321321110',
    '.034321332213210',
    '0343323321321110',
    '0322132212211100',
    '.00111011110000.',
    '...000.000......'], {'0': '#38261b', '1': SOIL[1], '2': SOIL[2], '3': SOIL[3], '4': SOIL[4]})

# ---------- Glutkäferglas: Flasche mit Korken, innen der Käfer. Bogen wie bei der Laterne ----------
GLASS = {'g': '#d9ecf0c8', 'h': '#f6fdffe0', 'i': '#a9c9d378', 'j': '#7fa3b0c8', 'k': '#8a6a48', 'l': '#a98560', 'm': '#6b4f36',
         'r': '#5a2a1e', 's': '#7d3d28', '1': GLOW[1], '2': GLOW[2], '3': GLOW[3], '4': GLOW[4], 'b': '#2c1814'}
sprite('block/ember_beetle_jar', [
    'ghhggggj.lkkkkm',
    'hh.....j.kkkkkm',
    'h......j.lkkkkm',
    'h.....jj.kklkkm',
    'g......j.kkkkmm',
    'g......j.mmmmmm',
    'g......j',
    'g.....jj',
    'jjjjjjjj'], GLASS)
sprite('block/ember_beetle_jar_beetle', ['rssr1331', 'srrs3443', 'rssr2332', 'brrb1221'], GLASS)
sprite('item/ember_beetle_jar', [
    '.....mmmmm......',
    '.....lkkkm......',
    '....0lkkkm0.....',
    '....0hgggj0.....',
    '.....0gij0......',
    '....0hgijj0.....',
    '...0hgi.iij0....',
    '..0hgi.b.bij0...',
    '..0hi.bssb.ij0..',
    '..0hi.srrs.ij0..',
    '..0gi.1441.ij0..',
    '..0gi.2442.ij0..',
    '..0gi.1331.jj0..',
    '..0jgi.22.ijj0..',
    '...0jjggggjj0...',
    '....00000000....'], {**GLASS, 'i': '#c4dde46e', 'g': '#d9ecf0', 'h': '#ffffff', 'j': '#8fb2bf', '0': '#5d7e8b'})

# ---------- Engerling: dicker, gekrümmter Wurm mit braunem Kopf ----------
RAW = {'0': '#8d6a4b', '1': '#b8956c', '2': '#d9bc92', '3': '#eed9b5', '4': '#fbf0d8', 'h': '#5a2f1c', 'i': '#87492a', 'j': '#b36a3d', 'l': '#6e4a2e'}
GRUB = [
    '................',
    '................',
    '.....00000......',
    '...0033233100...',
    '..034312341210..',
    '..034212332121..',
    '.0343100012121..',
    '.034210..001211.',
    '.03421....01221.',
    '.01321....01221.',
    '.hiih......0121.',
    '.hjjih.....0110.',
    '.hijil......00..',
    '..hhl...........',
    '.l..............',
    '................']
sprite('item/grub', GRUB, RAW)
fried = [list(r) for r in GRUB]
# Gebraten: Kerben werden schwarz und die Haut platzt an zwei Stellen auf.
for x, y in ((6, 4), (7, 5), (9, 5), (3, 6), (4, 7), (11, 8), (12, 9), (10, 6)):
    fried[y][x] = '5'
for x, y in ((5, 3), (4, 4), (11, 6)):
    fried[y][x] = '6'
sprite('item/cooked_grub', [''.join(r) for r in fried], {'0': '#4f2811', '1': '#7d4319', '2': '#a76426', '3': '#c98a3c', '4': '#e6b565', '5': '#3a1c0c', '6': '#ffe0a0', 'h': '#25120a', 'i': '#3f2012', 'j': '#5c331d', 'l': '#2e180d'})

# ---------- Maulwurffleisch: kurzer Rumpf mit zwei breiten Schaufelpfoten ----------
MOLE = [
    '................',
    '................',
    '..pp............',
    '.pqqp.00000.....',
    '..pqq034433200..',
    '.pqqp0444333210.',
    '..pp034433332210',
    '...0344333322210',
    '...0343332222110',
    '...0333f22221110',
    '...033ff2221110.',
    '..pp02222111100.',
    '.pqqp011111100..',
    '..pqq000000dbd..',
    '.pqqp......bcbd.',
    '..pp........dbd.']
sprite('item/raw_mole', MOLE, {'0': '#5a1f2b', '1': '#86333c', '2': '#ad4b50', '3': '#cc6a68', '4': '#e6938a', 'f': '#f0c9b4', 'p': '#a45f5f', 'q': '#eab0a6', 'b': '#efe6d3', 'c': '#c5b79c', 'd': '#7d705b'})
roast = [list(r) for r in MOLE]
for x, y in ((8, 4), (7, 5), (6, 6), (11, 5), (10, 6), (9, 7), (8, 8), (13, 6), (12, 7), (11, 8), (10, 9)):
    roast[y][x] = '1'
sprite('item/cooked_mole', [''.join(r) for r in roast], {'0': '#38190b', '1': '#5b2c12', '2': '#87481f', '3': '#ab6530', '4': '#cd8a47', 'f': '#e9bb74', 'p': '#4d2611', 'q': '#8f5128', 'b': '#e8d6b4', 'c': '#b1966c', 'd': '#6e5536'})

# ---------- Spawn-Eier: Kopf der Figur, wie bei den anderen Tieren des Mods ----------
FUR = {'0': '#1f1b24', '1': '#2f2a36', '2': '#403946', '3': '#534b59', '4': '#6a6170', 'e': '#0a080c', 'w': '#f2eef6', 'p': '#a85a5c', 'q': '#d98a86', 'r': '#f3bcb5', 'n': '#6d3538'}
sprite('item/mole_spawn_egg', [
    '................',
    '.....000000.....',
    '...0033443200...',
    '..034443333210..',
    '..034433332210..',
    '.03443333322210.',
    '.0343ew33ew2210.',
    '.0333ee33ee2210.',
    '.033333qr332210.',
    '0033333rqq322100',
    'pq0233qnqn22100q',
    'rqq02233qq210qqr',
    'qrqp0222221 pqrq'.replace(' ', '0'),
    'pqrqp001100pqrqp',
    '.p.pp......pp.p.',
    '................'], FUR)
sprite('item/ember_beetle_spawn_egg', [
    '..b........b....',
    '...b......b.....',
    '....b0000b......',
    '...00rssr00.....',
    '..0rsttssrr0....',
    '..0wbssssbw0....',
    '..0bbsrrsbb0....',
    '...0rrrrrr0.....',
    '..0stsrrstr0....',
    '.0stssrrssrr0...',
    '.0sts1331srr0...',
    '.0ss134431rr0...',
    '.0ss234432rr0...',
    '..0r123321r0....',
    '...0r1221r0.....',
    '....000000......'], {'0': '#2c130e', 'b': '#1a0c09', 'r': '#5a2a1e', 's': '#7d3d28', 't': '#a85c3a', 'w': '#fff3e0', '1': GLOW[1], '2': GLOW[2], '3': GLOW[3], '4': GLOW[4]})
sprite('item/root_spider_spawn_egg', [
    '.....g.gg.......',
    '....0hgghg0.....',
    '..004343h3200...',
    '.03443134321100.',
    '.03431334213210.',
    '0343133321332110',
    '03313y32y3312110',
    '0313yoy2yoy32110',
    '03333y32y3322110',
    '.0ooy3223yoo110.',
    '.0oo32112oo2110.',
    '..021kkkk12110..',
    '..00rk00kr0100..',
    '.0..0r..r0...0..',
    '0..0.........00.',
    '................'], {'0': BARK[0], '1': BARK[1], '2': BARK[2], '3': BARK[3], '4': BARK[4], 'o': GLOW[2], 'y': GLOW[1], 'k': '#1c1311', 'r': '#d8c4a4', 'g': '#5c7a34', 'h': '#7d9a45'})
