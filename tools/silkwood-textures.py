"""Zeichnet die Block- und Item-Texturen des Seidenwalds. Aufruf: python3 tools/silkwood-textures.py
Tiere, Gegner und die Königin haben eigene Skripte."""
import math
from storm_paint import *

TURF = ['#3f5a73', '#4b6a81', '#587a90', '#668a9e', '#7a9dae']
STONE = ['#a5a574', '#c0bf8a', '#d6d59c', '#e6e5ad', '#f2f0bd']
BARK = ['#11162f', '#1a2145', '#242d5a', '#303a70', '#424d88']
WOOD = ['#1b2249', '#262f5e', '#323e76', '#404e88', '#56659c']
LEAF = ['#527f74', '#6b9a8b', '#86b1a0', '#a3c6b3', '#c2d6c8']
SILK = ['#8c879b', '#aaa5b4', '#c6c1c9', '#dedad9', '#f3f0ea']
WARM = ['#b0713a', '#dd9a4d', '#fbc672', '#ffe09c', '#fff4cf']
SHELL = ['#0c2624', '#123a35', '#1a5046', '#28695a', '#4a8f6e']
GOLD = ['#7a5a26', '#a98338', '#d2ae58', '#efd58a']


def wrap(points, x, y, w=16):
    """Nächster Punkt auf der gekachelten Fläche: (dx, dy, Nummer), nach Abstand geordnet."""
    return sorted((((x - px + w // 2) % w - w // 2, (y - py + w // 2) % w - w // 2, i) for i, (px, py) in enumerate(points)), key=lambda t: t[0] ** 2 + t[1] ** 2)


# ---------- Mondrasen: kurze, flach liegende Halme in Büscheln ----------
TUFTS = [(1, 2, 3), (6, 0, 2), (11, 3, 4), (3, 6, 4), (9, 7, 3), (14, 8, 3), (1, 11, 3), (6, 12, 4), (12, 13, 3), (8, 4, 2), (4, 14, 2), (13, 5, 2), (10, 10, 2)]


def turf(x, y):
    for tx, ty, n in TUFTS:
        dx, dy = (x - tx) % 16, (y - ty) % 16
        if dy == 0 and dx < n:
            return TURF[3 if dx else 4]
        if dy == 1 and 0 < dx <= n:
            return TURF[1]
    return TURF[2] if rnd(x // 3, y // 2, 11) < 0.72 else TURF[1]


draw('block/moon_turf', turf)
FRINGE = [4, 3, 3, 5, 4, 2, 3, 4, 6, 4, 3, 3, 5, 3, 2, 3]
CRUMBS = [(2, 7, 4), (9, 8, 3), (5, 11, 5), (13, 12, 4), (1, 14, 3), (10, 14, 3)]


def turf_side(x, y):
    if y < FRINGE[x]:
        return TURF[4 if y == 0 and x % 5 < 2 else 1 if y == FRINGE[x] - 1 else 3 if (x * 3 + y) % 7 == 0 else 2]
    if y == FRINGE[x]:
        return STONE[0]
    for cx, cy, n in CRUMBS:
        if y == cy and cx <= x < cx + n:
            return STONE[1]
        if y == cy + 1 and cx <= x < cx + n:
            return STONE[4]
    return STONE[2] if rnd(x // 3, y // 2, 23) < 0.4 else STONE[3]


draw('block/moon_turf_side', turf_side)


# ---------- Mondholz: dunkelblaue Rinde mit Mondsicheln ----------
SCARS = [(3, 3), (11, 6), (6, 11), (14, 14)]


def bark(x, y):
    for sx, sy in SCARS:
        dx, dy = (x - sx) % 16, (y - sy) % 16
        if dy == 0 and dx < 3:
            return BARK[4]
        if (dy == 1 and dx in (0, 1, 2)) or (dy == 0 and dx == 3):
            return BARK[0]
    rib = (x + (1 if 4 <= y < 10 else 0)) % 4
    if rib == 0 and (y + x * 5) % 11 != 3:
        return BARK[0]
    return BARK[{0: 1, 1: 3, 2: 2, 3: 1}[rib]] if rnd(x, y // 4, 7) < 0.8 else BARK[2]


draw('block/moonwood_log', bark)


def rings(outer):
    def f(x, y):
        dx, dy = x - 7.5, y - 7.5
        d = math.hypot(dx, dy) * 0.45 + max(abs(dx), abs(dy)) * 0.55
        if max(abs(dx), abs(dy)) > 6.6:
            return BARK[1 + (x + y) % 2] if outer else WOOD[1]
        if d < 1.2:
            return WOOD[0]
        k = int(d + 0.3) % 2
        return WOOD[4 if k and dx + dy < 0 else 3 if k else 2]
    return f


draw('block/moonwood_log_top', rings(True))
draw('block/stripped_moonwood_log_top', rings(False))
draw('block/stripped_moonwood_log', lambda x, y: WOOD[1] if (x % 6 == 2 and (y + x * 3) % 9 < 4) else WOOD[[2, 3, 3, 4, 3, 2, 2, 3, 3, 2, 3, 4, 3, 3, 2, 1][x]])
MOONS = {(9, 5): 4, (10, 5): 4, (8, 6): 4, (9, 6): 1, (10, 6): 1, (11, 6): 1, (3, 13): 4, (4, 13): 4, (2, 14): 4, (3, 14): 1, (4, 14): 1, (5, 14): 1}


def planks(x, y):
    row, yy = y // 4, y % 4
    if yy == 3:
        return WOOD[0]
    if (x, y) in MOONS:
        return WOOD[MOONS[x, y]]
    seam = (12, 4, 14, 7)[row]
    if x == seam:
        return WOOD[1]
    if yy == 0:
        return WOOD[4] if (x + row * 5) % 9 < 6 else WOOD[3]
    return WOOD[2] if (x + row * 3 + yy * 5) % 8 < 3 else WOOD[3]


draw('block/moonwood_planks', planks)
for f in ('block/%s_sign', 'block/%s_hanging_sign', 'item/%s_sign', 'item/%s_hanging_sign', 'gui/signs/%s', 'gui/hanging_signs/%s'):
    recolor(f % 'alder', f % 'moonwood', WOOD)


def shelf(x, y):
    # Gleicher Aufbau wie jedes Regal (32x32).
    for x0, y0, x1, y1 in ((1, 4, 4, 11), (6, 4, 9, 11), (11, 4, 14, 11), (1, 16, 30, 22), (0, 24, 15, 30), (17, 24, 30, 30)):
        if x0 <= x <= x1 and y0 <= y <= y1:
            return BARK[0] if y == y0 or x == x0 else BARK[2] if (x * 3 + y) % 7 == 0 else BARK[1]
    if y in (0, 12, 23, 31):
        return WOOD[4]
    if y in (2, 14) and x % 16 in (4, 5, 10, 11):
        return SILK[2]
    if x in (0, 15, 16, 31):
        return WOOD[0]
    return WOOD[3] if (x // 3 + y // 2) % 3 else WOOD[2]


draw('block/moonwood_shelf', shelf, 32, 32)


def door(x, y):
    if x in (0, 15) or y in (0, 31):
        return WOOD[0]
    # Oben ein rundes Mondfenster, unten zwei Falterflügel.
    d = math.hypot(x - 7.5, y - 7.5)
    if d < 4.2:
        return None if math.hypot(x - 9.4, y - 6.4) > 3.1 or d < 0 else SILK[3] if x + y < 15 else SILK[1]
    if d < 5.2:
        return WOOD[4] if x + y < 15 else WOOD[0]
    wing = ['..aa....aa..', '.abba..abba.', '.abcba.abba.'.replace('abcba.abba', 'abcbaabcba'), '..abbaabba..', '...abaaba...', '...abaaba...', '....a..a....']
    if 19 <= y < 26 and 2 <= x <= 13:
        c = wing[y - 19][x - 2]
        if c != '.':
            return {'a': WOOD[0], 'b': WOOD[4], 'c': SILK[2]}[c]
    if x in (1, 14) or y in (1, 14, 16, 30):
        return WOOD[4] if x == 1 or y in (1, 16) else WOOD[1]
    if y == 15:
        return WOOD[0]
    if x == 2 and y in (17, 18):
        return SILK[2]
    return WOOD[3] if x % 5 else WOOD[2]


draw('block/moonwood_door_top', door)
draw('block/moonwood_door_bottom', lambda x, y: door(x, y + 16))
sprite('item/moonwood_door', ['....aaaaaaaa', '....addddddb', '....adabbadb', '....ab....cb', '....ab....cb', '....adabbacb', '....acccccbb', '....abbbbbbb', '....adddddcb', '....saccacbb', '....adabbacb', '....acabbacb', '....accabccb', '....acccccbb', '....abbbbbbb', '....aaaaaaaa'],
       {'a': WOOD[0], 'b': WOOD[1], 'c': WOOD[3], 'd': WOOD[4], 's': SILK[3]})


def trapdoor(x, y):
    if x in (0, 15) or y in (0, 15):
        return WOOD[0]
    d = math.hypot(x - 7.5, y - 7.5)
    if d < 4.2:
        return None if math.hypot(x - 9.4, y - 6.4) < 3.1 else SILK[3] if x + y < 15 else SILK[1]
    if d < 5.2:
        return WOOD[4] if x + y > 15 else WOOD[0]
    return WOOD[4] if x == 1 or y == 1 else WOOD[1] if x == 14 or y == 14 else WOOD[3] if x % 5 else WOOD[2]


draw('block/moonwood_trapdoor', trapdoor)

# ---------- Laub: jedes Blatt ein Paar Falterflügel ----------
WING = ['dc.cd', 'cbabc', '.bab.', '..a..']
WING2 = ['.ed.de', 'edcacd', '.cbabc', '..bab.', '...a..']


def leaves(x, y, tint=0):
    c = None
    for px, py, big in ((0, 1, 0), (8, 0, 0), (12, 5, 0), (3, 5, 0), (7, 9, 0), (0, 11, 0), (12, 12, 0), (5, 14, 0), (4, 1, 1), (10, 2, 1), (14, 8, 1), (2, 8, 1), (9, 12, 1), (6, 5, 1)):
        rows = WING2 if big else WING
        dx, dy = (x - px) % 16, (y - py) % 16
        if dy < len(rows) and dx < len(rows[dy]) and rows[dy][dx] != '.':
            c = LEAF['abcde'.index(rows[dy][dx])]
    if c is None and rnd(x, y, 3) < 0.55:
        return LEAF[0]
    return c


draw('block/moon_leaves', leaves)
sprite('block/moon_sapling', ['', '......de.ed', '.....edcbcde', '......cbabc', '..de.ed.bab', '.edcbcde.g', '..cbabc..g.de.ed', '...bab...gedcbcd', '....g....g.cbabc', '....gg...g..bab', '.....gg..gg..g', '......gg.gg.gg', '.......ggggg', '.......hgg', '.......hg', '......hhgg'],
       {**dict(zip('abcde', LEAF)), 'g': BARK[4], 'h': BARK[2]})

# ---------- Pflanzen ----------
BLADES = [(1, 9, 1), (3, 5, 0), (5, 8, -1), (6, 3, 1), (8, 6, 0), (10, 2, -1), (11, 7, 1), (13, 5, 0), (14, 10, -1)]


def grass(x, y):
    for bx, top, lean in reversed(BLADES):
        if y < top:
            continue
        at = bx + (lean if y < top + 3 else 0)
        if x == at:
            return '#a9c4ca' if y == top else TURF[4] if y < top + 3 else TURF[3] if y < 12 else TURF[2]
        if x == at + 1 and y > top + 5:
            return TURF[1]
    return None


draw('block/moon_grass', grass)
STEM = {'g': '#6f9f93', 'h': '#4d7a72', 'l': '#8fbda9'}
sprite('block/moonbloom', ['', '', '', '......dd', '.....dccb', '.....dcbb', '....dccbba', '....dcbbba', '.....bbaa', '......gh', '.......g', '...ll..g', '....lg.g.ll', '.....ghggl', '......hgh', '.......g'],
       {'a': '#a08aa0', 'b': '#c3b0bd', 'c': '#ddd0d2', 'd': '#f1e9e3', **STEM})
sprite('block/moonbloom_lit', ['', '..dd.......dd', '..dcd.dd..dcd', '...dcbdcbdcd', '...dcbeebcd', '..ddcbeeebcdd', '.dccbaeefabccd', '..dddbaaabddd', '.....dbbd', '......gh', '.......g', '...ll..g', '....lg.g.ll', '.....ghggl', '......hgh', '.......g'],
       {'a': '#eaa95c', 'b': '#fbcf85', 'c': '#ffe9bd', 'd': '#fff6e6', 'e': '#fffbea', 'f': WARM[2], **STEM})

# ---------- Seide ----------
WEFT = [(0, 1, 7), (9, 3, 8), (2, 6, 7), (11, 8, 7), (4, 11, 8), (13, 13, 6)]


def silk(x, y):
    # Verfilzte Bahnen: helle Faser oben, weicher Schatten darunter, leicht durchhängend.
    for fx, fy, n in WEFT:
        dx = (x - fx) % 16
        if dx < n:
            sag = 1 if 1 < dx < n - 2 else 0
            dy = (y - fy - sag) % 16
            if dy == 0:
                return SILK[4]
            if dy == 1:
                return SILK[1] if dx % 3 else SILK[2]
    return SILK[3] if rnd(x // 4, y // 2, 19) < 0.7 else '#d2cdd2'


draw('block/silk_block', silk)
THREADS = [(1, 16, 0), (3, 12, 1), (4, 9, 0), (7, 15, 1), (8, 11, 0), (10, 16, 0), (12, 10, 1), (14, 13, 0)]


def strands(tip):
    def f(x, y):
        for tx, end, seed in THREADS:
            if tip and y >= end - 1:
                continue
            at = (tx + (1 if (y + seed * 7) % 16 in (5, 6, 7, 8) else 0)) % 16
            if x == at:
                return SILK[4] if (y + tx) % 6 < 2 else SILK[3] if seed else SILK[2]
            if x == at + 1 and tx in (1, 7, 10, 14) and (not tip or y < end - 5):
                return SILK[1]
        return None
    return f


draw('block/silk_strands', strands(False))
draw('block/silk_strands_tip', strands(True))


def cocoon(x, y):
    # y 3 bis 6 obere Seidenkappe, bis 13 der leuchtende Leib, darunter die untere Kappe.
    if y < 6 or y >= 13:
        return SILK[4] if y in (3, 13) else SILK[1] if y in (5, 14) and x % 3 else SILK[3] if (x + y) % 4 else SILK[2]
    if (x - y) % 7 == 0:
        return SILK[4]
    if (x + y) % 9 == 0:
        return WARM[1]
    return WARM[4] if 7 <= x <= 9 and 7 <= y <= 10 else WARM[3] if 6 <= x <= 10 else WARM[2]


draw('block/silk_cocoon', cocoon)
draw('block/silk_cocoon_end', lambda x, y: SILK[1] if x in (4, 11) or y in (4, 11) else SILK[2 + (max(abs(x - 7.5), abs(y - 7.5)) < 2) * 2] if (x + y) % 5 else SILK[3])
draw('block/silk_rope', lambda x, y: (SILK[4] if (x + y) % 4 == 0 else SILK[1] if (x + y) % 4 == 2 else SILK[3]) if x > 1 else SILK[2])
sprite('block/silk_rope_tip', ['.......ca', '.......ba', '.......cb', '.......ac', '......cba', '......c.b', '.....b..ac', '.....a...b', '....c.b..a', '......a', '.......'], dict(zip('abc', SILK[1:4:1])))
sprite('item/silk_rope', ['.....dddd', '....dccccb', '...dcbaabcb', '...dca..acb', '...dcbaabcb', '...ddccccbb', '..dccdddbbcb', '..dcbbccccba', '..ddccbbbbcb', '..dccdddddba', '...dcbbbbbca', '....aaaaabcc', '..........bcd', '...........bc.d', '............bcc', '.............b'],
       {'a': SILK[0], 'b': SILK[1], 'c': SILK[3], 'd': SILK[4]})
sprite('item/silk_strands', ['.eeeeeeeeeeeee', '.dbdcdbcdbdcdb', '.d.dc.b.db.c.b', '.d.cc.b.db.c.b', '.c.dc.b.cb.d.b', '.c.d..c.cb.d.a', '.d.d..c.d..c.a', '.d.c..b.d..c.b', '.c.c..b.d..b.b', '.c....b.c..b', '.d......c..b', '.d......c', '.b......b', '.b'],
       dict(zip('abcde', SILK)))
sprite('item/silk_cocoon', ['.......d', '.......c', '......dcb', '....ddccba', '....dcccba', '....gihhgf', '...ghiiihgf', '...dhiihdgf', '...ghidihgf', '...gdhihhff', '...ghhdhgff', '....gghgdf', '....dccbba', '.....dcba', '......ba'],
       {'a': SILK[0], 'b': SILK[1], 'c': SILK[3], 'd': SILK[4], 'f': WARM[0], 'g': WARM[1], 'h': WARM[2], 'i': WARM[4]})
# Mondseide: gedrehte Docke, oben und unten eine offene Schlaufe.
sprite('item/moon_silk', ['', '..........ee', '........eed.de', '.......ed...cd', '......edc..bdc', '......cddcbdca', '.....edbcddca', '....eddcbbca', '....eddddca', '...edcbddba', '..eddcbbca', '..edc..bca', '..dc...ca', '..dcb.ca', '...ccba', '....aa'],
       dict(zip('abcde', ['#77738c', '#9a95aa', '#bdb8c5', '#dcd8dc', '#f8f5ee'])))


# ---------- Käferkugel ----------
def ball(x, y):
    # Spiralig aufgerollte Lagen mit eingedrückten Brocken.
    dx, dy = x - 7.5, y - 7.5
    r, a = math.hypot(dx, dy), math.atan2(dy, dx) / math.tau
    arm = (r / 3.6 - a) % 1
    if (x, y) in {(4, 5), (5, 5), (10, 3), (11, 4), (9, 11), (10, 11), (4, 11)}:
        return STONE[0]
    if arm < 0.2:
        return '#8f8e62' if r > 2 else STONE[0]
    if arm < 0.45:
        return STONE[4] if dx + dy < 3 else STONE[3]
    return STONE[2] if arm < 0.8 or (x + y) % 3 else STONE[1]


draw('block/beetle_ball', ball)


# ---------- Panzerkacheln: Flügeldecken in Reihen, grün schillernd mit Goldrand ----------
def tiles(x, y):
    row = y // 8
    xx, yy = (x + 4 * row) % 8, y % 8
    dx = abs(xx - 3.5)
    edge = 6 if dx < 2 else 5 if dx < 3 else 3
    if yy == edge or (dx > 3 and yy == 2):
        return GOLD[2] if xx in (2, 3) and yy == 6 else GOLD[1] if dx < 3 else GOLD[0]
    if yy > edge:
        # Hier schaut schon die nächste Reihe hervor.
        return SHELL[0] if yy == edge + 1 else SHELL[1]
    if yy == 0:
        return SHELL[1]
    if xx == 2 and yy in (2, 3, 4):
        return SHELL[4]
    if dx > 2 or yy == edge - 1:
        return SHELL[2]
    return '#24666a' if xx > 4 else SHELL[3]


draw('block/chitin_tiles', tiles)
BEETLE = ['................', '.gggggggggggggg.', '.g............g.', '.g..k......k..g.', '.g...k....k...g.', '.g....khhk....g.', '.g...khhhhk...g.', '.g.k.aabbaa.k.g.', '.g..kabccbak..g.', '.g..abdccdba..g.', '.g.kabdccdbak.g.', '.g..abbccbba..g.', '.g.k.abccba.k.g.', '.g....abba....g.', '.gggggggggggggg.', '................']
draw('block/chiseled_chitin_tiles', lambda x, y: {'.': SHELL[1] if 1 < x < 14 and 1 < y < 14 else SHELL[2] if x == 0 or y == 0 else SHELL[0], 'g': GOLD[1] if x + y < 16 else GOLD[0], 'k': GOLD[0], 'h': GOLD[2],
                                                   'a': SHELL[3], 'b': SHELL[4], 'c': GOLD[1], 'd': '#7fbf95'}[BEETLE[y][x]])
print('Texturen des Seidenwalds gezeichnet')
