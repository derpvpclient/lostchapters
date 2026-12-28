"""Zeichnet die Block- und Item-Texturen des Karawanen-Updates. Aufruf: python3 tools/caravan-textures.py
Die Figuren hat tools/caravan-mobs.py."""
from storm_paint import *

BARK = ['#4a3828', '#634d37', '#7d6549', '#957b5b', '#ae9572']
WOOD = ['#8a5a30', '#a8713f', '#bd864d', '#cc985c', '#dcad72']
FROND = ['#39552f', '#4c6d3b', '#64864a', '#80a05a', '#a2ba76']
TILE = ['#13605f', '#1d7c79', '#2a9691', '#3aaca4', '#63c6ba']
GOLD = ['#8a5a14', '#b98324', '#dba838', '#f3cc62', '#fce9a4']
STONE = ['#b39a69', '#c9b27f', '#d9c694', '#e4d5a7', '#efe4bf']
SHAG = ['#33211d', '#432c26', '#543831', '#67463d', '#7c584c']
CLAY = ['#743721', '#93492e', '#ab5c3c', '#bf714e', '#d58c68']
CREAM = ['#a8977a', '#c6b795', '#ddd1b1', '#ece3c9', '#f8f2de']
ROPE = ['#6d5432', '#8d7147', '#ab8e5e']


def level(pal, k):
    return pal[max(0, min(len(pal) - 1, k))]


# ---------- Dattelpalme: Stamm aus überlappenden Blattansätzen ----------
def bark(x, y):
    # Schuppen: jede läuft unten spitz zu und liegt auf der nächsten Reihe.
    for row in (0, 1, 2, 3):
        cx = 3.5 if row % 2 else 7.5
        for c in (cx - 8, cx, cx + 8, cx + 16):
            a, b = abs(x - c), (y - row * 4) % 16
            if b < 7 and a + max(0, b - 2) * .95 < 4.2:
                if a + max(0, b - 2) * .95 > 3.1:
                    return BARK[1] if x < c else BARK[0]
                return BARK[4 if b == 0 and a < 2 else 3 if x < c and b < 4 else 2]
    return BARK[0]


draw('block/date_palm_log', bark)


def cut(bark_edge):
    # Palmen haben keine Jahresringe, sondern Faserbündel.
    def f(x, y):
        m = max(abs(x - 7.5), abs(y - 7.5))
        if m > 6.6:
            return (BARK[1 + (x + y) // 2 % 2] if bark_edge else WOOD[1])
        if m > 5.6:
            return WOOD[2 if x + y < 15 else 1]
        if (x * 2 + y * 3) % 7 == 0 and (x + y) % 2 == 0:
            return WOOD[1]
        return WOOD[4] if (x * 3 + y * 5) % 11 == 0 else WOOD[3]
    return f


draw('block/date_palm_log_top', cut(True))
draw('block/stripped_date_palm_log_top', cut(False))
FIBRES = {1: (2, 9), 4: (7, 15), 6: (0, 5), 9: (3, 11), 11: (10, 16), 14: (1, 7)}


def stripped(x, y):
    a, b = FIBRES.get(x, (0, 0))
    if a <= y < b:
        return WOOD[1]
    return WOOD[(3, 3, 2, 3, 3, 4, 3, 2, 3, 3, 2, 3, 4, 3, 3, 2)[x]]


draw('block/stripped_date_palm_log', stripped)
KNOTS = {(3, 5): 1, (4, 5): 1, (11, 13): 1, (12, 13): 1}


def planks(x, y):
    row, yy = y // 4, y % 4
    if yy == 3:
        return WOOD[0]
    if (x, y) in KNOTS:
        return WOOD[1]
    if x == (6, 13, 3, 9)[row]:
        return WOOD[1]
    if yy == 0:
        return WOOD[4] if (x + row * 7) % 11 < 7 else WOOD[3]
    # Lange ruhige Faser
    return WOOD[2] if (yy == 2 and (x + row * 5) % 12 < 6) or (yy == 1 and (x + row * 3) % 14 < 3) else WOOD[3]


draw('block/date_palm_planks', planks)
for f in ('block/%s_sign', 'block/%s_hanging_sign', 'item/%s_sign', 'item/%s_hanging_sign', 'gui/signs/%s', 'gui/hanging_signs/%s'):
    recolor(f % 'alder', f % 'date_palm', WOOD)


def shelf(x, y):
    # Gleicher Aufbau wie jedes Regal (32x32).
    for x0, y0, x1, y1 in ((1, 4, 4, 11), (6, 4, 9, 11), (11, 4, 14, 11), (1, 16, 30, 22), (0, 24, 15, 30), (17, 24, 30, 30)):
        if x0 <= x <= x1 and y0 <= y <= y1:
            return BARK[0] if y == y0 or x == x0 else BARK[1]
    if y in (0, 12, 23, 31):
        return WOOD[4]
    if x in (0, 15, 16, 31):
        return WOOD[0]
    return WOOD[3] if (x // 3 + y // 2) % 3 else WOOD[2]


draw('block/date_palm_shelf', shelf, 32, 32)


def door(x, y):
    if x in (0, 15) or y in (0, 31):
        return WOOD[0]
    # Oben ein Bogenfenster mit Gitter, unten zwei Felder mit Raute.
    if 3 <= x <= 12 and 3 <= y <= 13:
        arch = math.hypot(x - 7.5, max(0, 8 - y))
        if arch < 4.4:
            return WOOD[1] if (x + y) % 4 == 0 or (x - y) % 4 == 3 else None
        if arch < 5.4:
            return WOOD[4] if x + y < 16 else WOOD[0]
    if x in (1, 14):
        return WOOD[4] if x == 1 else WOOD[2]
    if y in (15, 16):
        return WOOD[4 if y == 15 else 1]
    if y >= 18 and 3 <= x <= 12 and y <= 28:
        r = abs(x - 7.5) + abs(y - 23) * .9
        if 3.4 < r < 4.6:
            return WOOD[1]
        if r <= 3.4:
            return WOOD[4] if x + y < 30 else WOOD[2]
        return WOOD[2]
    if x == 12 and y == 17:
        return GOLD[3]
    return WOOD[3]


draw('block/date_palm_door_top', door)
draw('block/date_palm_door_bottom', lambda x, y: door(x, y + 16))
sprite('item/date_palm_door', ['', '....abbbbbba', '....bdddddcb', '....bd.bb.cb', '....bb.bb.bb', '....bdb..bcb', '....bdb..bcb', '....bdddddcb', '....abbbbbba', '....bddddccb', '....bddbbccb', '....bdbeebgb', '....bddbbccb', '....bdddcccb', '....abbbbbba'],
       {'a': WOOD[0], 'b': WOOD[1], 'c': WOOD[2], 'd': WOOD[3], 'e': WOOD[4], 'g': GOLD[2]})


def trapdoor(x, y):
    m = max(abs(x - 7.5), abs(y - 7.5))
    if m > 7:
        return WOOD[0]
    if m > 6:
        return WOOD[4] if x + y < 15 else WOOD[2]
    if m > 5:
        return WOOD[3]
    r = abs(x - 7.5) + abs(y - 7.5)
    if r < 2.4:
        return WOOD[3] if x + y < 15 else WOOD[2]
    if (x - y) % 5 == 0 or (x + y) % 5 == 0:
        return WOOD[2] if (x - y) % 5 == 0 else WOOD[1]
    return None


draw('block/date_palm_trapdoor', trapdoor)


# Wedel: schräge Mittelrippen, von denen schmale Fiedern abgehen.
def leaves(x, y):
    for n, (cx, cy) in enumerate(((0, 4), (8, 12))):
        a, b = (x - cx) % 16, (y - cy) % 16
        a, b = a - 16 if a > 12 else a, b - 16 if b > 8 else b
        rib = -a // 3
        if -1 <= a <= 13:
            d = b - rib
            if d == 0:
                return FROND[4]
            if 0 < d <= 5 and (a + d // 2) % 2 == 0:
                return FROND[3 if d < 3 else 2 if d < 5 else 1]
            if -5 <= d < 0 and (a - d // 2) % 2 == 0:
                return FROND[3 if d > -2 else 2 if d > -4 else 1]
    return FROND[0] if (x + 2 * y) % 5 else None


draw('block/date_palm_leaves', leaves)
sprite('block/date_palm_sapling', ['', '', '......cd', '..cc...dc..dd', '.cbdc..cd.dccd', '.b..cd.cdcd..c', '.b...cdcdc...b', '..cd..cdd..dc', '.cbbcd.dc.dcbc', '.b...bdedcb..b', '.......ed', '......baab', '......abba', '......babb', '......abba', '.......bb'],
       {'a': BARK[1], 'b': FROND[1], 'c': FROND[2], 'd': FROND[3], 'e': FROND[4]})
STALK = ['.......s', '.......s', '......ss', '......s', '......ss']
for age, (rows, c) in enumerate(((['.....s.s.s', '....a.sa.b', '....b.ab.a', '......b..b', '.....a.b', '.....b'], ('#7f9a4a', '#5f7a38', '#a8bd68')),
                                 (['....ss.ss.s', '...ab.ab.ab', '...ba.ba.bc', '....ab.ab.b', '...cb.ab.ab', '....b.cb.b', '.....ab.ab', '......b..b'], ('#e0b23e', '#b98526', '#f3d574')),
                                 (['....ss.ss.s', '...ab.ab.ab', '..ccb.bb.bcb', '..bb.ab.ab.b', '...ab.bc.bb', '..cbb.bb.ab', '...b.ab.cbb', '....abb.bb', '.....b.ab', '.......b'], ('#a4572a', '#7a3a1c', '#d08243')))):
    sprite('block/date_cluster_%d' % age, STALK + rows, {'s': '#b08a3e', 'a': c[0], 'b': c[1], 'c': c[2]})


# ---------- Stadt ----------
def tiles(x, y):
    # Vier Fliesen, jede eine Spur anders getönt.
    a, b = x % 8, y % 8
    if a == 7 or b == 7:
        return TILE[0]
    k = 2 + ((x // 8 + y // 8) % 2)
    if a == 0 or b == 0:
        return TILE[k + 1]
    return TILE[k - 1] if (a, b) in ((6, 6), (5, 6), (6, 5)) else TILE[k]


draw('block/turquoise_tiles', tiles)


def ornate(x, y):
    a, b = abs(x - 7.5), abs(y - 7.5)
    m, r = max(a, b), a + b
    if m > 7:
        return TILE[0]
    star = min(max(a, b) * 1.42, r)  # Achtstern
    if star < 2:
        return GOLD[4] if x + y < 15 else GOLD[3]
    if star < 3.2:
        return TILE[1]
    if star < 6.4:
        return GOLD[3 if x + y < 14 else 2]
    if star < 7.5:
        return GOLD[1]
    if r > 12.5:
        return GOLD[2]
    return TILE[3] if x + y < 15 else TILE[2]


draw('block/ornate_turquoise_tiles', ornate)


def lattice(x, y):
    m = max(abs(x - 7.5), abs(y - 7.5))
    if m > 7:
        return STONE[4] if x == 0 or y == 0 else STONE[0]
    if m > 6:
        return STONE[2]
    a, b = x % 8, y % 8
    r = abs(a - 3.5) + abs(b - 3.5)
    if r < 2.6:
        return None
    if r < 3.6:
        return STONE[3] if a + b < 7 else STONE[1]
    return STONE[2]


draw('block/wind_lattice', lattice)
# Zotteln: lange Strähnen, die sich spitz überlappen.
LOCKS = [(0, 0), (4, 5), (8, 1), (12, 6), (2, 10), (10, 11), (6, 14)]


def shaggy(x, y):
    best = None
    for n, (lx, ly) in enumerate(LOCKS):
        a, b = (x - lx) % 16, (y - ly) % 16
        if a < 4 and b < 8:
            half = 2 if b < 5 else 1
            if abs(a - 1.5) < half and (best is None or b < best[0]):
                best = (b, a, n)
    if best is None:
        return SHAG[1]
    b, a, n = best
    if b == 7 or (b == 5 and a in (0, 3)):
        return SHAG[0]
    return SHAG[4] if b < 2 and a == 1 else SHAG[3] if a <= 1 and b < 6 else SHAG[2]


draw('block/shaggy_wool', shaggy)


# Krug: Seitenansicht über die volle Höhe, jedes Teil des Modells nimmt seinen Ausschnitt.
def jar(x, y):
    if y == 0:
        return CLAY[4]
    if y == 1:
        return CLAY[3] if x < 9 else CLAY[2]
    if y in (2, 3):
        return CLAY[1] if x > 8 else CLAY[2]
    if y == 4:
        return CLAY[4] if x < 8 else CLAY[3]
    if y == 5:
        return CLAY[2]
    if y == 7 or y == 11:
        return TILE[1]
    if 8 <= y <= 10:
        zig = abs((x + 1) % 4 - 2) if y != 9 else 1
        return CREAM[3] if (y - 8) == abs((x + 2) % 4 - 2) else TILE[2]
    if y == 15:
        return CLAY[0]
    return CLAY[3] if x < 6 else CLAY[2] if x < 12 else CLAY[1]


draw('block/clay_jar', jar)


def jar_top(x, y):
    m = max(abs(x - 7.5), abs(y - 7.5))
    if m < 2:
        return '#1d0f0b'
    if m < 3:
        return '#2f1810' if y < 6 else CLAY[0]
    if m < 4:
        return CLAY[4] if x + y < 15 else CLAY[3]
    return CLAY[3] if x + y < 14 else CLAY[2]


draw('block/clay_jar_top', jar_top)


def canal(x, y):
    # Heller Kantenstein mit Fugen.
    if x in (0, 15) or y in (0, 15):
        return STONE[4] if x == 0 or y == 0 else STONE[1]
    if x in (3, 12) or y in (3, 12):
        return STONE[1]
    return STONE[3] if (x // 4 + y // 3) % 3 else STONE[2]


draw('block/canal_tile', canal)
WATER = ['#1f7f9c', '#2b95ad', '#3fabbd', '#7fd0d4']
img = Image.new('RGBA', (16, 16 * 8))
for f in range(8):
    for y in range(16):
        for x in range(16):
            s = (x + 2 * round(math.sin((y + f * 2) / 16 * math.tau))) % 8
            t = (y - f * 2) % 16
            c = WATER[3] if s == 2 and t % 8 < 2 else WATER[2] if s in (2, 3) and t % 8 < 5 else WATER[0] if s == 6 and (t + 4) % 8 < 3 else WATER[1]
            img.putpixel((x, y + 16 * f), rgb(c))
save('block/canal_water', img)
open(os.path.join(TEX, 'block/canal_water.png.mcmeta'), 'w').write('{\n  "animation": {"frametime": 3}\n}\n')

COPPER = ['#6d3322', '#94482e', '#bb6142', '#d67e5a', '#eba183']
draw('block/sluice_wheel', lambda x, y: COPPER[4 if y % 8 == 0 else 0 if y % 8 == 7 else 3 if (x + y // 8 * 3) % 9 < 5 and y % 8 < 4 else 2])
draw('block/sluice_hub', lambda x, y: COPPER[0] if max(abs(x - 7.5), abs(y - 7.5)) > 3 else COPPER[1] if max(abs(x - 7.5), abs(y - 7.5)) > 2 else '#1c0f0c' if x + y > 12 else '#2c1710')
draw('block/sluice_bolt', lambda x, y: GOLD[1 + (x + y < 15) + (x + y < 13)])


def well_side(x, y):
    # y zählt von der Oberkante: Kranz, Fliesenband mit goldenen Punkten, Sockel.
    if y in (4, 11):
        return GOLD[3 if x % 5 else 4]
    if 5 <= y <= 10:
        a, b = x % 8 - 3.5, y - 7.5
        r = abs(a) + abs(b)
        return GOLD[3] if r < 1.6 else TILE[4] if r < 2.6 else TILE[2] if r < 4 else TILE[1]
    if y < 4:
        return STONE[4] if y < 1 else STONE[3]
    return STONE[1] if y in (12, 15) else STONE[2] if (x + (y > 13) * 4) % 8 else STONE[0]


draw('block/city_well', well_side)
draw('block/city_well_top', lambda x, y: STONE[4] if x == 0 or y == 0 else STONE[1] if x == 15 or y == 15 else GOLD[2] if x in (1, 14) and y in (1, 14) else STONE[3])


def paint(rows):
    """Höhlenmalerei auf durchsichtigem Grund; a = ocker, b = heller Kalk."""
    return rows, {'a': '#5f2a14', 'b': '#f0dcb0'}


sprite('block/petroglyph_giant', *paint(['', '', '........aaa', '...b...aaaaa', '..b...aaaaaaa', '..bb.aaaaaaaaa', '...baaaaaaaaaaa', '..aaaaaaaaaaaaa', '..aabaaaaaaaaaa', '..aa.aaaaaaaaa', '..a..aa.aa.aa', '..a..aa....aa', '.aa..aa....aa', '.....aa....aa']))
sprite('block/petroglyph_left', *paint(['', '', '.....b', '....bb', '...bbb', '..bbbbbbbbbbbb', '.bbbbbbbbbbbbb', '..bbbbbbbbbbbb', '...bbb', '....bb', '.....b', '', '...a..a..a..a', '..a..a..a..a']))
sprite('block/petroglyph_right', *paint(['', '', '..........b', '..........bb', '..........bbb', '..bbbbbbbbbbbb', '..bbbbbbbbbbbbb', '..bbbbbbbbbbbb', '..........bbb', '..........bb', '..........b', '', '...a..a..a..a', '....a..a..a..a']))
sprite('block/petroglyph_city', *paint(['.......b', '.......b', '......bbb', '..a..bbbbb..a', '.aaabbbbbbbaaa', '..a.bbbbbbb.a', '..a.bbbbbbb.a', '..a.bbbbbbb.a', '..aaaaaaaaaaa', '..aaa.aaa.aaa', '..aa...a...aa', '..aa...a...aa', '..aa...a...aa', '', 'a.aa.a.aa.a.aaa']))


# ---------- Karawane ----------
def bell(x, y):
    # Seitenansicht der Glocke: Krone, Leib, Schlagring.
    if y in (6, 11):
        return GOLD[1]
    if y == 12:
        return GOLD[4] if x < 9 else GOLD[3]
    if y == 13:
        return GOLD[0]
    return GOLD[4] if x in (5, 6) and y < 11 else GOLD[3] if x < 9 else GOLD[2] if x < 12 else GOLD[1]


draw('block/caravan_bell', bell)
draw('block/caravan_bell_top', lambda x, y: GOLD[1] if max(abs(x - 7.5), abs(y - 7.5)) > 4 else GOLD[3] if x + y < 15 else GOLD[2])
draw('block/caravan_bell_ribbon', lambda x, y: None if (x % 8 > 5) or (y > 12 and (x % 8 in (0, 5)) and y > 13) else (('#d3565a' if x % 8 == 0 else '#b8383f' if x % 8 < 4 else '#8f2733') if x < 8 else (TILE[4] if x % 8 == 0 else TILE[2] if x % 8 < 4 else TILE[1])))
DYES = {'white': '#e8ecec', 'orange': '#ea7a1e', 'magenta': '#bd4bb3', 'light_blue': '#42acd6', 'yellow': '#f5c732', 'lime': '#77b820', 'pink': '#ea8fae', 'gray': '#4b5357', 'light_gray': '#98988f',
        'cyan': '#17898f', 'purple': '#7d30ab', 'blue': '#39429f', 'brown': '#7b4e2f', 'green': '#567221', 'red': '#a92d28', 'black': '#222126'}


def shade(c, f):
    return tuple(max(0, min(255, round(v * f + (255 * (f - 1) * .25 if f > 1 else 0)))) for v in rgb(c)[:3])


for name, base in DYES.items():
    tone = [shade(base, f) for f in (.72, .88, 1, 1.12)]
    light = [CREAM[1], CREAM[2], CREAM[3], CREAM[4]] if name != 'white' else ['#b9c0c4', '#cbd1d4', '#d9dedf', '#e6eaea']

    def cloth(x, y, tone=tone, light=light):
        pal, s = (tone, x % 8) if x % 8 < 4 else (light, x % 8 - 4)
        # Stoff hängt zwischen den Bahnen leicht durch.
        return pal[3 if s == 0 else 1 if s == 3 else 2] if (y + x // 4 * 5) % 16 not in (7, 8) else pal[2 if s == 0 else 1]

    def edge(x, y, tone=tone, light=light):
        pal, s = (tone, x % 4) if x % 8 < 4 else (light, x % 4)
        if y > 3 or (y == 3 and s in (0, 3)):
            return None
        return pal[0 if y == 3 or (y == 2 and s in (0, 3)) else 1 if y == 0 else 2]
    draw('block/%s_sun_sail' % name, cloth)
    draw('block/%s_sun_sail_edge' % name, edge)

SPECKS = [(4, 5), (11, 7), (7, 12), (13, 13), (2, 10), (9, 2)]


def ostrich_egg(crack):
    def f(x, y):
        for sx, sy in SPECKS:
            if (x, y) in ((sx, sy), (sx + 1, sy)):
                return CREAM[1]
        for i, pts in enumerate((((7, 5), (6, 6), (7, 7), (8, 8), (7, 9)), ((9, 8), (10, 7), (11, 8), (5, 9), (4, 10), (6, 10), (8, 10), (9, 11)))):
            if crack > i and (x, y) in pts:
                return '#6f5a3e'
        return CREAM[2] if y > 12 or x > 11 else CREAM[4] if x < 6 and y < 9 else CREAM[3]
    return f


for n in range(3):
    draw('block/ostrich_egg_%d' % n, ostrich_egg(n))

# ---------- Items ----------
def ink(*c):
    return list(c)


DATE = ink('#4c200f', '#6b3018', '#8a4322', '#a85a2e', '#c4753f', '#e6a96c')
RAW = ink('#6d2030', '#8a2c3c', '#b04450', '#c75d62', '#da7d7a', '#f0aaa0')
FAT = ink('#a57a6c', '#bf9582', '#dcb8a2', '#ebcfb9', '#f5e2cf', '#fff4e6')
BONE = ink('#8b7a5e', '#a5936f', '#cfbf9b', '#e0d4b5', '#eee6cd', '#fffaea')
DONE = ink('#3f1f10', '#5a2f17', '#7c4522', '#99592d', '#b8743e', '#dda165')
CRUST = ink('#2b150c', '#3d1f11', '#57301a', '#6f4023', '#8a5530', '#b07a4a')
POULTRY = ink('#7d3b3f', '#9a5052', '#c37670', '#d8938a', '#e7b0a3', '#f8d6c8')
CHITIN = ink('#1f1628', '#2f2238', '#443350', '#574466', '#6c577d', '#9b84ab')
VENOM = ink('#5f1420', '#7f1c28', '#a92b32', '#c74340', '#e0685a', '#ffa58c')
SHELL = ink('#a08d6c', '#b9a783', '#d8caa8', '#e6dcc0', '#f2ebd5', '#fffdf0')
TAN = ink('#573719', '#734c25', '#956836', '#ae8149', '#c79b60', '#e4c18b')

# Datteln: drei Früchte an einem Zweig.
i = Icon().oval(5, 10, 2.5, 3.9, .35, DATE).oval(11.4, 9.6, 2.5, 3.9, -.35, DATE).oval(8.2, 11.6, 2.5, 3.9, 0, DATE)
i.dots('#8a6a2c', (8, 2), (8, 3), (7, 4), (6, 5), (9, 4), (10, 5), (8, 5), (8, 6), (8, 7)).dots('#b8923f', (8, 1), (9, 1), (7, 5), (9, 5))
i.over(DATE[5], (4, 8), (7, 10), (10, 8)).save('dates')


def haunch(name, meat, rim, bone, cooked):
    # Riesenkeule: breite Scheibe quer durch den Schenkel, der Knochen steckt mitten drin.
    i = Icon().oval(8, 8.4, 7.4, 5.9, -.5, rim).oval(8.2, 8.2, 5.9, 4.4, -.5, meat, False)
    i.oval(9.2, 7.4, 2.4, 2.1, -.5, bone).dots(bone[0], (9, 7)).dots('#7c2c34' if not cooked else '#5a3a22', (8, 7), (9, 6))
    if cooked:
        i.over(CRUST[1], (4, 10), (5, 9), (5, 11), (6, 10), (7, 12), (8, 11), (12, 9), (13, 8))
        i.over(DONE[5], (5, 6), (6, 5), (4, 8))
    else:
        i.over(FAT[4], (4, 9), (5, 9), (6, 11), (7, 11), (12, 8), (13, 7)).over(RAW[5], (6, 6), (7, 5))
    i.save(name)


haunch('raw_giant_haunch', RAW, FAT, BONE, False)
haunch('cooked_giant_haunch', DONE, CRUST, BONE, True)


def leg(name, meat, bone, band, cooked):
    # Straußenkeule: langer dünner Laufknochen mit zwei Zehen, oben ein runder Muskel.
    i = Icon().poly([(8, 8.6), (10, 10.4), (14, 14), (12.8, 15), (8.4, 11.6), (6.6, 10)], bone).poly([(13, 12.6), (15.6, 12.4), (15.8, 14), (13.4, 14.4)], bone)
    i.oval(6, 6, 5.6, 4.3, .8, meat)
    i.over(band, (8, 10), (9, 9), (10, 8), (4, 8), (5, 9))
    if cooked:
        i.over(CRUST[1], (4, 4), (5, 5), (6, 3), (7, 4), (8, 5), (3, 6)).over(DONE[5], (3, 3), (4, 2))
    else:
        i.over(meat[5], (4, 3), (3, 4), (5, 3)).over(FAT[3], (6, 6), (7, 6), (7, 7))
    i.save(name)


leg('raw_ostrich', RAW, BONE, RAW[1], False)
leg('cooked_ostrich', DONE, BONE, CRUST[0], True)


def mouse(name, meat, bone, cooked):
    # Mauskeule: winziger Schenkel mit übergroßem Sprungfuß.
    i = Icon().poly([(8.6, 9), (10.6, 8.4), (11.4, 12), (15, 13.2), (15, 14.8), (9.6, 13.8)], bone).oval(6.4, 7, 4.4, 3.2, .6, meat)
    if cooked:
        i.over(CRUST[1], (5, 6), (6, 7), (8, 8), (4, 5)).over(DONE[5], (5, 5))
    else:
        i.over(meat[5], (4, 5), (5, 5)).over(FAT[3], (8, 8), (7, 9))
    i.save(name)


mouse('raw_jerboa', POULTRY, BONE, False)
mouse('cooked_jerboa', DONE, BONE, True)
# Spiegelei vom Straußenei: große unregelmäßige Fläche, zwei gebräunte Ränder.
YOLK = ink('#b8691a', '#d2851f', '#eda32b', '#f7bb3f', '#ffd25e', '#fff0ae')
i = Icon().poly([(1.4, 7), (4, 3.4), (7, 4.2), (10, 2), (14, 4.6), (13.4, 8), (15, 11), (11.6, 14.2), (8, 12.8), (4.6, 14), (1, 11)], SHELL).oval(7.6, 8, 3, 2.7, 0, YOLK)
i.over('#c79a5c', (13, 10), (13, 11), (12, 12), (2, 10), (3, 12), (11, 3)).save('fried_ostrich_egg')
# Stachel: gebogener Haken mit rotem Gifttropfen.
i = Icon().oval(5, 11, 3.6, 3.4, 0, CHITIN).poly([(5.6, 8), (7.4, 4), (11.6, 1.6), (14.6, 3.2), (11.4, 4.8), (9.6, 7.4), (8.4, 11)], VENOM)
i.dots('#ffb59c', (14, 5)).dots(VENOM[2], (14, 6)).save('scorpion_stinger')
# Schwanz: vier Glieder in einem Bogen, am Ende der Stachel.
i = Icon()
for x, y, r in ((3.4, 13, 2.5), (6.2, 10.6, 2.6), (8.8, 7.8, 2.5), (10.2, 4.6, 2.3)):
    i.oval(x, y, r, r, 0, CHITIN)
i.poly([(10, 4), (12, 1.4), (15, 1.8), (14.8, 5.4), (13.4, 7), (13.2, 4.2)], VENOM).save('scorpion_tail')
# Kurbel: kantiger Zapfen, abgewinkelter Arm, Holzgriff.
METAL = ink(COPPER[0], '#7f3c28', COPPER[1], COPPER[2], COPPER[3], COPPER[4])
i = Icon().poly([(.6, 12.4), (3.4, 15.2), (7.6, 11), (4.8, 8.2)], METAL).poly([(3.4, 7.6), (6, 5), (11, 10), (8.4, 12.6)], METAL).poly([(8, 7.4), (14, 1.2), (15.6, 2.8), (10.4, 9.6)], TAN)
i.dots('#1c0f0c', (2, 13), (3, 13), (2, 12)).save('sluice_crank')
# Sandsegler: Kufe, Mast und geblähtes Streifensegel.
i = Icon().poly([(.8, 11.6), (3, 12.6), (12.6, 12.6), (15.4, 11.4), (14, 14.6), (3, 14.6)], TAN)
i.dots(TAN[1], *((6, y) for y in range(1, 13))).dots(TAN[4], (6, 1), (6, 2)).poly([(7, 1.4), (11, 3), (13.8, 6.4), (14, 10.6), (7, 10.6)], SHELL)
i.over(VENOM[2], (8, 4), (9, 4), (10, 4), (11, 4), (7, 5), (8, 5), (9, 5), (10, 5), (11, 5), (8, 8), (9, 8), (10, 8), (11, 8), (12, 8), (7, 9), (8, 9), (9, 9), (10, 9), (11, 9), (12, 9))
i.dots(TILE[2], (5, 1), (4, 1), (5, 2)).dots(TILE[4], (3, 1)).save('sand_sailer')
# Peitsche: Griff unten links, Glieder bis zum Stachel.
i = Icon().poly([(.8, 13.4), (2.8, 15.4), (7, 11.2), (5, 9.2)], TAN)
path = [(7, 8), (8, 7), (9, 6), (10, 5), (11, 4), (11, 3), (10, 2), (9, 1), (8, 1), (7, 1), (6, 2), (5, 3)]
i.dots(CHITIN[0], *((x, y + 1) for x, y in path)).dots(CHITIN[4], *path).dots(CHITIN[2], *path[1::3])
i.dots(VENOM[3], (4, 3), (4, 4)).dots(VENOM[4], (3, 4)).dots(VENOM[1], (3, 5), (4, 5)).dots(VENOM[5], (2, 5)).save('stinger_whip')


def egg(name, base, spots):
    def pick(x, y):
        dx, dy = (x - 7.5) / 5.6, (y - 8.6) / 6.9
        r = dx * dx + dy * dy * (1.25 if y < 8 else 1)
        if r > 1:
            return None
        if r > .78:
            return base[0]
        if rnd(x // 2, y // 2, sum(map(ord, name))) > .7:
            return spots[0] if x + y < 15 else spots[1]
        return base[3] if dx + dy < -.7 else base[2] if dx + dy < .35 else base[1]
    draw('item/%s_spawn_egg' % name, pick)


egg('load_giant', SHAG[1:], [GOLD[3], GOLD[2]])
egg('ostrich', ['#1d1b22', '#28252e', '#35313c', '#453f4d'], ['#e9a99a', '#cf8577'])
egg('jerboa', ['#8d6a3f', '#b08a55', '#cda66d', '#e3c48e'], [CREAM[4], CREAM[2]])
egg('jar_crawler', CLAY[:4], [TILE[3], '#ffd76a'])
egg('sand_scorpion', ['#2f2238', '#3f2e4a', '#51405e', '#665274'], [VENOM[4], VENOM[2]])
egg('caravan_trader', ['#7d1f2b', '#962833', '#ae343b', '#c5474a'], [GOLD[3], CREAM[3]])


# ---------- Fata Morgana: Palmen am Wasser, flimmernd und blass ----------
def mirage():
    img = Image.new('RGBA', (128, 64))
    def dot(x, y, c, a=235):
        if 0 <= x < 128 and 0 <= y < 64:
            img.putpixel((int(x), int(y)), rgb(c)[:3] + (a,))
    for y in range(50, 64):
        for x in range(128):
            half = 60 - (y - 56) ** 2 * .55
            if abs(x - 64) < half:
                shine = (x // 5 + y * 3) % 7 == 0
                dot(x, y, '#cdeff0' if shine else '#7fc6d6' if y > 53 else '#a7d9d9', 190)
    for x in range(8, 120):
        top = 49 - (rnd(x // 3, 0, 5) * 3 if 14 < x < 114 else 0)
        for y in range(int(top), 52):
            dot(x, y, '#86a86a' if y < top + 1 else '#6d9159')
    for cx, base, tall, lean in ((24, 50, 27, 3), (37, 50, 20, -3), (88, 50, 30, -4), (101, 50, 22, 4), (70, 50, 16, 2)):
        for t in range(tall):
            x = cx + lean * (t / tall) ** 2
            dot(x, base - t, '#a58761'), dot(x + 1, base - t, '#866a4a')
        hx, hy = cx + lean, base - tall
        for ang in (-2.95, -2.45, -1.85, -1.3, -.7, -.2):
            for t in range(13):
                x, y = hx + math.cos(ang) * t, hy + math.sin(ang) * t * .7 + (t / 5.2) ** 2
                for d in range(3):
                    dot(x, y + d, ('#8fb56c', '#6f9a56', '#587f47')[d])
    # Zeltdach
    for y in range(41, 50):
        for x in range(46, 63):
            if abs(x - 54) <= (y - 40) * 1.2:
                dot(x, y, '#c9635c' if (x // 3) % 2 else '#f3e7cd')
    save('environment/mirage', img)


mirage()
