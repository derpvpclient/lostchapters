"""Figuren des Karawanen-Updates: Quader, Haut und Netz an einer Stelle. Schreibt textures/entity/* und CaravanMeshes.java.
Aufruf: python3 tools/caravan-mobs.py [Ordner für Vorschaubilder]"""
import sys
from caravan_mesh import Model, preview, write
from storm_paint import rnd

FUR = ['#3c2523', '#4c2f2b', '#5c3b35', '#6d4840']
FUR_DARK = ['#291817', '#35211f', '#412a27', '#4e3430']
HIDE = ['#a5846c', '#ba9880', '#cbab92', '#dcc0a8']
HORN = ['#a08a62', '#b9a27a', '#d0bb91', '#e6d5ac']
RED = ['#7d1f2b', '#962833', '#ae343b', '#c5474a']
TURQ = ['#14666b', '#1b7d80', '#259593', '#3eb0a9']
GOLD = ['#a26d18', '#c28a22', '#dda634', '#f4c758']
CREAM = ['#c9bda3', '#dcd2ba', '#ece4d0', '#f8f3e4']
WOOD = ['#54391f', '#67482b', '#7a5836', '#8d6943']
PLANK = ['#8a6839', '#9d7946', '#b08a54', '#c29c65']
CLAY = ['#7d3d27', '#964d33', '#ab5e41', '#bd7053']
CLAY_DARK = ['#5a2a1c', '#6d3524', '#7e402b', '#8f4b34']
CHITIN = ['#2f2238', '#3f2e4a', '#51405e', '#665274']
FEATHER = ['#1d1b22', '#28252e', '#35313c', '#453f4d']
PINK = ['#b57464', '#c98a78', '#d99d8a', '#e8b3a1']
SAND = ['#a9773b', '#bf8c4b', '#d1a05e', '#e2b777']
FLESH = ['#b88b7a', '#d0a593', '#e2bcab', '#f0d3c5']
DARK = ['#17161c', '#24222b', '#33303c', '#45414f']
SKIN = ['#8a5a43', '#a06d53', '#b58064', '#c69377']


def fur(pal, seed, lock=5):
    """Zottelfell: senkrechte Strähnen, unten ausgefranst dunkel, oben heller."""
    def pick(face, x, y, w, h):
        s = int(rnd(x // 2, 0, seed + len(face)) * lock)
        if face == 'top':
            return pal[3 if rnd(x // 3, y // 4, seed) > 0.6 else 2]
        if face == 'bottom':
            return pal[0]
        k = 1 if (y + s) % (lock + 3) < 2 else 2
        if h > 10 and y > h * 0.7:
            k -= 1 if rnd(x // 2, 1, seed) > 0.4 else 0
        if y < 2:
            k = 3 if (x // 2 + s) % 3 else 2
        if y == h - 1:
            k = 0
        return pal[max(0, k)]
    return pick


def flat(pal, seed=1):
    """Ruhige Fläche mit wenigen dunkleren Flecken."""
    def pick(face, x, y, w, h):
        spot = rnd(x // 3 + (y // 2) % 2, y // 2, seed + len(face)) < 0.22
        if face == 'top':
            return pal[2 if spot else 3]
        if face == 'bottom':
            return pal[0]
        if h > 5 and y == h - 1:
            return pal[1]
        return pal[1 if spot else 2]
    return pick


def deco(base, **faces):
    """Malt auf einzelne Seiten Einzelheiten: Funktion (x, y, w, h) -> Farbe oder None. 'side' gilt für beide Seiten, x zählt von vorn."""
    def pick(face, x, y, w, h):
        c = None
        if face in faces:
            c = faces[face](x, y, w, h)
        elif face in ('left', 'right') and 'side' in faces:
            c = faces['side'](w - 1 - x if face == 'right' else x, y, w, h)
        elif 'all' in faces and face not in ('top', 'bottom'):
            c = faces['all'](x, y, w, h)
        return c if c else base(face, x, y, w, h)
    return pick


def hem(pal, high, seed=3):
    """Tuch mit goldenem Saum und kleinen Zacken."""
    def pick(face, x, y, w, h):
        if face in ('top', 'bottom'):
            return pal[2] if (x // 6 + y // 6) % 2 else pal[1]
        if y == h - high:
            return GOLD[2]
        if y > h - high and x % 6 < 3 - (y - (h - high)) // 2:
            return GOLD[3 if y == h - high + 1 else 1]
        if y == h - 1:
            return pal[0]
        return pal[2 if y < 2 else 1 if rnd(x // 4, y // 3, seed) < 0.35 else 2]
    return pick


def stripes(a, b, width, seed=2):
    def pick(face, x, y, w, h):
        pal = a if (x // width) % 2 == 0 else b
        return pal[3 if face == 'top' else 0 if face == 'bottom' or y == h - 1 else 2]
    return pick


def planks(pal, seed=5, width=6):
    def pick(face, x, y, w, h):
        if face in ('top', 'bottom'):
            if x % width == 0:
                return pal[0]
            if (y + (x // width) * 11) % 22 == 0:
                return pal[0]
            return pal[2 if rnd(x // width, y // 5, seed) > 0.35 else 3] if face == 'top' else pal[1]
        return pal[3 if y == 0 else 0 if y == h - 1 else 1 + (x // width) % 2]
    return pick


def eye(x0, y0, w=2, h=2, light=None):
    def at(x, y, *_):
        if x0 <= x < x0 + w and y0 <= y < y0 + h:
            return light if light and x == x0 and y == y0 else '#120c0c'
    return at


# ---------- Lastriese ----------
g = Model('load_giant', 256)
body = g.part('body')
body.box(46, 34, 74, 0, 42, 0, fur(FUR, 1, 7)).box(38, 9, 60, 0, 76, 0, fur(FUR, 2, 5))
for s in (-1, 1):
    for i in range(9):
        lock = 9 + i * 5 % 7
        body.box(3, lock, 7, s * 23, 36 - i * 5 % 7, -32 + i * 8, fur(FUR_DARK if i % 2 else FUR, 3 + i), uv=f'lock{i}')
for i in range(5):
    body.box(8, 9 + i * 3 % 5, 3, -18 + i * 9, 35, 36, fur(FUR if i % 2 else FUR_DARK, 20 + i))
tail = g.part('tail', body, (0, 68, -37), (0.15, 0, 0))
tail.box(6, 24, 4, 0, -24, -1, fur(FUR, 30)).box(8, 9, 6, 0, -32, -1, fur(FUR_DARK, 31))
body.box(24, 34, 24, 0, 58, 40, fur(FUR, 8), rot=(0.75, 0, 0))
head = g.part('head', body, (0, 84, 58))
head.box(24, 24, 22, 0, -6, 4, deco(fur(FUR, 9), side=eye(3, 9, 4, 4, '#fff1dc')))
toe = lambda x, y, w, h: HIDE[0] if y > 1 and x in (5, 10) else HIDE[3] if y == 1 else None
face = lambda x, y, w, h: '#fff1dc' if y == 5 and x in (2, 15) else '#120c0c' if 5 <= y <= 8 and x in (2, 3, 4, 15, 16, 17) else HIDE[0] if y == 12 and 3 < x < 16 else None
head.box(20, 15, 12, 0, -6, 17, deco(flat(HIDE, 5), front=face))
head.box(26, 7, 25, 0, 15, 5, fur(FUR, 10))
for i in range(5):
    n = 6 + (i * 2 % 3) * 2
    head.box(5, n, 2, -10 + i * 5, 15 - n + 6, 18, fur(FUR if i % 2 else FUR_DARK, 40 + i))
trunk = g.part('trunk', head, (0, 3, 22), (0.2, 0, 0))
wrinkle = lambda x, y, w, h: HIDE[1] if y % 4 == 2 else None
trunk.box(10, 14, 9, 0, -14, 0, deco(flat(HIDE, 6), all=wrinkle))
tip = g.part('trunk_tip', trunk, (0, -13, 0), (-0.35, 0, 0))
tip.box(8, 11, 8, 0, -11, 0, deco(flat(HIDE, 7), all=wrinkle, bottom=lambda x, y, w, h: '#5d3f36' if y in (3, 4) and x in (2, 5) else None))
for s, n in ((-1, 'r'), (1, 'l')):
    horn = g.part('horn_' + n, head, (s * 12, 12, 2))
    ring = lambda x, y, w, h: HORN[0] if y % 5 == 4 else None
    horn.box(9, 10, 9, s * 4, -5, 0, flat(HORN, 11), uv='horn0').box(9, 18, 9, s * 10, -17, 2, deco(flat(HORN, 12), all=ring), uv='horn1')
    horn.box(8, 8, 16, s * 10, -22, 9, flat(HORN, 13), uv='horn2').box(6, 12, 6, s * 10, -19, 18, deco(flat(HORN[1:] + ['#f3e8c9'], 14), all=lambda x, y, w, h: '#f3e8c9' if y < 3 else None), uv='horn3')
    g.part('ear_' + n, head, (s * 12, 10, -3), (0, 0, s * 0.45)).box(3, 13, 10, s * 1, -13, 0, fur(FUR_DARK, 15), uv='ear')
for i, (s, z) in enumerate(((-1, 24), (1, 24), (-1, -25), (1, -25))):
    leg = g.part(f'leg{i}', None, (s * 14, 46, z))
    leg.box(13, 40, 14, 0, -40, 0, fur(FUR, 16, 7), uv='leg').box(16, 14, 17, 0, -14, 0, fur(FUR, 17, 6), uv='shag').box(15, 6, 16, 0, -46, 0, deco(flat(HIDE, 18), front=toe), uv='foot')

# ---------- Aufbau der Karawane und Sattelzeug des gezähmten Riesen ----------
c = Model('load_giant_gear', 512)
base = c.part('gear')
base.box(50, 18, 50, 0, 68, -2, hem(RED, 7))
shop = c.part('shop', base)
shop.box(62, 4, 62, 0, 84, 0, planks(PLANK))
for x in (-1, 1):
    for z in (-1, 1):
        shop.box(4, 46, 4, x * 27, 88, z * 27, flat(WOOD, 21), uv='post')
shop.box(66, 5, 70, 0, 132, 0, stripes(TURQ, CREAM, 11)).box(50, 6, 54, 0, 137, 0, flat(CREAM, 22)).box(34, 6, 38, 0, 143, 0, flat(TURQ, 23)).box(16, 6, 18, 0, 149, 0, flat(GOLD, 24))


def valance(face, x, y, w, h):
    if face in ('top', 'bottom'):
        return None
    pal, k = (TURQ, CREAM)[(x // 8) % 2], x % 8
    if y >= 5 + (0 if 2 <= k <= 5 else -1):
        return None
    return GOLD[2] if y == 0 else pal[1] if y == 4 else pal[2]


for s in (-1, 1):
    shop.box(0, 7, 70, s * 33, 126, 0, valance, uv='val_side').box(66, 7, 0, 0, 126, s * 35, valance, uv='val_end')
rail = lambda face, x, y, w, h: PLANK[3 if y == 0 else 1] if y < 2 or face in ('top', 'bottom') else PLANK[1] if x % 8 in (0, 1) else None
for s in (-1, 1):
    shop.box(1, 9, 50, s * 29.5, 88, 0, rail, uv='rail')
crate = deco(planks(PLANK, 6, 4), all=lambda x, y, w, h: WOOD[1] if y in (0, h - 1) or x in (0, w - 1) else None)
shop.box(12, 11, 12, 21, 88, -21, crate).box(10, 9, 10, 20, 99, -21, crate)
barrel = lambda x, y, w, h: '#8b8f98' if y in (3, 12) else None
shop.box(12, 16, 12, 8, 88, -22, deco(planks(WOOD, 7, 3), all=barrel))
lamp = deco(flat(GOLD, 25), all=lambda x, y, w, h: '#ffe9a6' if 1 <= x <= w - 2 and 1 <= y <= h - 2 else '#2a2833')
for s in (-1, 1):
    shop.box(5, 6, 5, s * 26, 122, 26, lamp, uv='lamp').box(5, 6, 5, s * 26, 122, -26, lamp, uv='lamp')
    strap = lambda x, y, w, h: RED[2] if x in (6, 7, 8, 36, 37, 38) else None
    shop.box(10, 10, 44, s * 29, 70, -2, deco(flat(GOLD if s > 0 else TURQ, 26), side=strap))
    shop.box(11, 13, 11, s * 30, 57, 18, deco(flat(CLAY, 27), all=lambda x, y, w, h: TURQ[2] if y in (4, 5) else None), uv='jar')
shop.box(3, 24, 3, 0, 155, -14, flat(WOOD, 28))
flag = c.part('flag', shop, (0, 167, -15.5))
flag.box(1, 12, 20, 0, 0, -10, deco(flat(RED, 29), side=lambda x, y, w, h: GOLD[3] if 4 <= y <= 7 and 8 <= x <= 11 else RED[0] if y == h - 1 else None))
collar = c.part('collar', base, (0, 84, 58))
collar.box(28, 5, 26, 0, -9, 4, hem(RED, 3))
bell = c.part('bell', collar, (0, -8, 18))
bell.box(7, 8, 7, 0, -10, 1, deco(flat(GOLD, 30), all=lambda x, y, w, h: GOLD[3] if y == h - 2 else None)).box(3, 3, 3, 0, -12, 1, flat(DARK, 31))
pack = c.part('pack', base)
pack.box(44, 2, 46, 0, 85, 0, hem(TURQ, 1))
for x in (-1, 1):
    for z in (14, -13):
        pack.box(12, 2, 12, x * 12, 87, z, deco(flat(RED, 32), all=lambda x, y, w, h: GOLD[2]), uv='seat')
lock = lambda x, y, w, h: WOOD[0] if y == 5 or x in (0, w - 1) or y in (0, h - 1) else None
for i, (x, z) in enumerate(((1, 12), (-1, 12), (1, -14), (-1, -14))):
    chest = c.part(f'chest{i}', base, (x * 30, 66, z))
    chest.box(12, 14, 20, 0, -8, 0, deco(planks(PLANK, 8, 5), all=lock), uv='chest').box(1, 4, 3, x * 6.5, -3, 0, flat(GOLD, 33), uv='lock')

# ---------- Strauß ----------
o = Model('ostrich', 128)
ob = o.part('body', None, (0, 20, -1))
wing = lambda x, y, w, h: CREAM[2] if y >= h - 3 - (x // 3) % 2 and x > 4 else None
ob.box(14, 13, 21, 0, 0, 0, fur(FEATHER, 50, 4))
for s in (-1, 1):
    ob.box(2, 10, 17, s * 8, 1, -1, deco(fur(FEATHER, 51, 4), side=wing), uv='wing')
plume = lambda face, x, y, w, h: CREAM[1 if y > h - 3 or (x + y) % 5 == 0 else 3 if face == 'top' else 2]
ob.box(11, 8, 6, 0, 6, -12, plume, rot=(-0.5, 0, 0)).box(7, 6, 4, 0, 11, -14, plume, rot=(-0.8, 0, 0))
neck = o.part('neck', ob, (0, 9, 10))
neck.box(6, 5, 6, 0, -1, 0, plume).box(4, 20, 4, 0, 3, 0, flat(PINK, 52))
oh = o.part('head', neck, (0, 23, 0))
oh.box(7, 6, 7, 0, 0, 1, deco(flat(PINK, 53), side=lambda x, y, w, h: '#ffffff' if (x, y) == (1, 1) else '#120c0c' if 1 <= x <= 3 and 1 <= y <= 3 else None))
oh.box(5, 2, 5, 0, 0, 7, flat(GOLD, 54)).box(5, 3, 0, 0, 6, 0, lambda f, x, y, w, h: FEATHER[2] if x % 2 == 0 else None)
for i, s in enumerate((-1, 1)):
    ol = o.part(f'leg{i}', None, (s * 4.5, 21, -1))
    ol.box(5, 7, 5, 0, -6, 0, fur(FEATHER, 55, 3), uv='thigh').box(3, 15, 3, 0, -21, 0, flat(PINK, 56), uv='shin').box(4, 2, 7, 0, -21, 2, flat(PINK, 57), uv='claw')

# ---------- Springmaus ----------
j = Model('jerboa', 64)
jb = j.part('body', None, (0, 4, 0))
belly = lambda x, y, w, h: CREAM[2] if y >= h - 2 else None
jb.box(6, 6, 8, 0, 0, 0, deco(flat(SAND, 60), all=belly, bottom=lambda *a: CREAM[1]))
jh = j.part('head', jb, (0, 4, 3))
jh.box(6, 5, 6, 0, 0, 1, deco(flat(SAND, 61), side=lambda x, y, w, h: '#ffffff' if (x, y) == (1, 1) else '#120c0c' if 1 <= x <= 2 and 1 <= y <= 2 else CREAM[2] if y == 4 else None))
jh.box(3, 2, 2, 0, 0, 5, deco(flat(CREAM, 62), front=lambda x, y, w, h: '#9b5148' if (x, y) == (1, 0) else None))
for i, s in enumerate((-1, 1)):
    ear = j.part(f'ear{i}', jh, (s * 2, 4, -1), (-0.2, 0, -s * 0.3))
    ear.box(4, 8, 1, s * 0.6, 0, 0, deco(flat(SAND, 63), front=lambda x, y, w, h: PINK[2] if 1 <= x <= 2 and 1 <= y <= h - 2 else None), uv='ear')
    jl = j.part(f'leg{i}', None, (s * 3, 5, -1.5))
    jl.box(2, 4, 4, 0, -3, 0, flat(SAND, 64), uv='thigh').box(2, 1, 7, 0, -5, 2, flat(CREAM, 65), uv='foot')
    j.part(f'arm{i}', jb, (s * 2, 2, 4)).box(1, 3, 1, 0, -2.5, 0.4, flat(CREAM, 66), uv='arm')
jt = j.part('tail', jb, (0, 2, -4), (-0.35, 0, 0))
jt.box(1, 1, 11, 0, 0, -5, flat(SAND, 67))
j.part('tuft', jt, (0, 0.5, -10), (-0.4, 0, 0)).box(3, 3, 5, 0, -1.5, -2, lambda f, x, y, w, h: CREAM[3] if f == 'back' or f in ('left', 'top', 'bottom') and (x > 2 if f == 'left' else y < 2) or f == 'right' and x < 2 else DARK[1])


# ---------- Krugkriecher ----------
def pottery(seed, band=True):
    b = flat(CLAY, seed)

    def pick(face, x, y, w, h):
        if band and face not in ('top', 'bottom'):
            if y in (3, 4):
                return TURQ[2 if y == 3 else 1]
            if y == 6 and x % 4 in (1, 2):
                return CREAM[1]
        return b(face, x, y, w, h)
    return pick


k = Model('jar_crawler', 128)
crab = k.part('crab')
crab.box(10, 5, 10, 0, 3, 1, flat(FLESH, 70))
kh = k.part('head', crab, (0, 6, 6))
kh.box(9, 6, 6, 0, -2, 1, deco(flat(FLESH, 71), front=lambda x, y, w, h: '#7c2f33' if y == 4 and 2 <= x <= 6 else '#ffffff' if y == 5 and x in (2, 6) else None))
for i, s in enumerate((-1, 1)):
    stalk = k.part(f'stalk{i}', kh, (s * 2.5, 4, 2), (0.1, 0, -s * 0.25))
    stalk.box(1, 4, 1, 0, 0, 0, flat(FLESH, 72), uv='stalk').box(3, 3, 3, 0, 4, 0, deco(lambda *a: '#ffd873', front=lambda x, y, w, h: '#1b0f0c' if (x, y) == (1, 1) else '#fff0b0' if (x, y) == (0, 0) else None), uv='ball')
    for n in range(3):
        leg = k.part(f'leg{i}{n}', crab, (s * 5, 5, 4 - n * 4), (0, s * (n - 1) * 0.35, 0))
        leg.box(6, 2, 2, s * 3, 0, 0, flat(CLAY, 73), uv='thigh').box(2, 6, 2, s * 6, -5, 0, flat(CLAY_DARK, 74), uv='shin')
    arm = k.part(f'claw{i}', crab, (s * 5, 4, 6), (0, -s * 0.3, 0))
    arm.box(3, 3, 5, s * 1, 0, 2, flat(CLAY, 75), uv='arm').box(6, 5, 5, s * 1, -1, 6, flat(CLAY, 76), uv='palm')
    arm.box(2, 4, 4, s * 1 - 2, -0.5, 10, flat(CLAY, 77), uv='pinch').box(2, 4, 4, s * 1 + 2, -0.5, 10, flat(CLAY_DARK, 78), uv='pinch2')
jar = k.part('jar', None, (0, 0, 0))
jar.box(10, 2, 10, 0, 0, 0, flat(CLAY_DARK, 80)).box(14, 9, 14, 0, 2, 0, pottery(81)).box(8, 3, 8, 0, 11, 0, flat(CLAY_DARK, 82)).box(10, 2, 10, 0, 14, 0, deco(flat(CLAY, 83), top=lambda x, y, w, h: '#1b0f0c' if 2 <= x < w - 2 and 2 <= y < h - 2 else None))
eyes = k.part('eyes', jar)
for s in (-1, 1):
    eyes.box(2, 2, 1, s * 2, 11, 3.8, lambda *a: '#ffe27a', uv='glow')

# ---------- Sandskorpion ----------
z = Model('sand_scorpion', 128)
zb = z.part('body', None, (0, 4, 0))
plates = lambda x, y, w, h: CHITIN[0] if y % 5 == 4 else None
zb.box(16, 6, 20, 0, 0, 0, deco(flat(CHITIN, 90), top=plates)).box(12, 2, 16, 0, 6, -1, deco(flat(CHITIN, 91), top=lambda x, y, w, h: CHITIN[0] if y % 4 == 3 else None))
zb.box(12, 5, 6, 0, 0, 13, deco(flat(CHITIN, 92), front=lambda x, y, w, h: '#ffb13d' if y in (1, 2) and x in (1, 2, 9, 10) or y == 1 and x in (4, 7) else CREAM[2] if y == 4 and x in (4, 7) else None))
for i, s in enumerate((-1, 1)):
    for n in range(4):
        leg = z.part(f'leg{i}{n}', zb, (s * 8, 2, 7 - n * 5), (0, s * (n - 1.5) * 0.3, 0))
        leg.box(9, 2, 2, s * 4.5, 0, 0, flat(CHITIN, 93), uv='thigh').box(2, 7, 2, s * 9, -6, 0, flat(FUR_DARK, 94), uv='shin')
    arm = z.part(f'claw{i}', zb, (s * 7, 2, 11), (0, -s * 0.35, 0))
    arm.box(3, 3, 11, s * 2, 0, 5, flat(CHITIN, 95), uv='arm')
    hand = z.part(f'hand{i}', arm, (s * 2, 1, 11), (0, s * 0.3, 0))
    hand.box(8, 6, 7, 0, -3, 3, flat(CHITIN, 96), uv='palm').box(3, 4, 7, -2.5, -2, 10, flat(CHITIN, 97), uv='pinch')
    z.part(f'pinch{i}', hand, (2.5, 0, 6)).box(3, 4, 7, 0, -2, 4, flat(FUR_DARK, 98), uv='pinch2')
seg, y0, z0 = zb, 4, -9
for n, (w, r, l) in enumerate(((8, -0.75, 9), (7, 0.35, 9), (7, 0.6, 9), (6, 0.75, 8), (5, 0.65, 7))):
    seg = z.part(f'tail{n}', seg, (0, y0, z0), (r, 0, 0))
    seg.box(w, l, w, 0, 0, 0, deco(flat(CHITIN, 99 + n), all=lambda x, y, w, h: CHITIN[3] if y == 0 else None))
    y0, z0 = l - 1, 0
sting = z.part('sting', seg, (0, 6, 0), (0.7, 0, 0))
sting.box(7, 7, 7, 0, 0, 0, flat(RED, 105)).box(2, 6, 2, 0, 7, 1, deco(flat(HORN, 106), all=lambda x, y, w, h: '#f3e8c9' if y < 2 else None), rot=(0.35, 0, 0))

# ---------- Karawanenhändler, drei Gewänder ----------
t = Model('caravan_trader', 128)
ROBE = '#robe'
robe = lambda k: ('robe', k)
trim = lambda x, y, w, h: GOLD[2] if x in (w // 2 - 1, w // 2) and y > 2 or y == h - 2 else None


def cloth(seed):
    def pick(face, x, y, w, h):
        fold = rnd(x // 2, 0, seed + len(face))
        return robe(3 if face == 'top' or y == 0 else 0 if face == 'bottom' or y == h - 1 else 1 if fold < 0.35 else 2)
    return pick


th = t.part('head', None, (0, 24, 0))
facep = lambda x, y, w, h: '#5b3a2a' if y == 3 and 1 <= x <= 6 else '#ffffff' if y == 4 and x in (1, 6) else '#2f6b4a' if y == 4 and x in (2, 5) else DARK[1] if y >= 7 and 1 <= x <= 6 else None
th.box(8, 9, 8, 0, 0, 0, deco(flat(SKIN, 110), front=facep)).box(10, 4, 10, 0, 6, 0, stripes(CREAM, CREAM, 2)).box(8, 3, 8, 0, 10, 0, deco(flat(CREAM, 111), front=lambda x, y, w, h: TURQ[2] if 3 <= x <= 4 and y < 2 else None))
th.box(8, 10, 1, 0, -2, -5, flat(CREAM, 112))
t.part('nose', th, (0, 4, 4)).box(2, 4, 2, 0, -3, 1, flat(SKIN, 113))
t.part('body').box(8, 12, 6, 0, 12, 0, cloth(114)).box(9, 20, 7, 0, 3, 0, deco(cloth(115), front=trim), grow=0.25).box(10, 3, 9, 0, 21, 0, stripes(CREAM, TURQ, 2))
ta = t.part('arms', None, (0, 21, 1), (-0.75, 0, 0))
ta.box(4, 8, 5, -6, -6, 0, cloth(116), uv='arm').box(4, 8, 5, 6, -6, 0, cloth(116), uv='arm').box(8, 4, 4, 0, -6, 0, flat(SKIN, 117))
for i, s in enumerate((-1, 1)):
    t.part(f'leg{i}', None, (s * 2, 12, 0)).box(4, 12, 4, 0, -12, 0, deco(flat(CREAM, 118), all=lambda x, y, w, h: WOOD[1] if y > h - 4 else None), uv='leg')

# ---------- Sandsegler ----------
b = Model('sand_sailer', 256)
hull = b.part('hull')
for s in (-1, 1):
    hull.box(4, 3, 46, s * 10, 0, 0, flat(WOOD, 120), uv='runner').box(4, 3, 10, s * 10, 3, 25, flat(WOOD, 121), rot=(-0.6, 0, 0), uv='tip')
    for zz in (-14, 10):
        hull.box(3, 5, 3, s * 10, 3, zz, flat(WOOD, 122), uv='strut')
hull.box(26, 3, 38, 0, 7, -3, planks(PLANK, 123, 5)).box(22, 7, 3, 0, 10, -21, planks(PLANK, 124, 5)).box(4, 5, 4, 0, 10, 9, flat(WOOD, 125))
mast = b.part('mast', hull, (0, 10, 9))
mast.box(3, 66, 3, 0, 0, 0, flat(WOOD, 126)).box(2, 2, 42, 0, 14, -20, flat(WOOD, 127))
sail = b.part('sail', mast, (0, 15, -1))
for i in range(7):
    n = 38 - i * 5
    sail.box(1, 7, n, 0, 1 + i * 7, -n / 2 - 1, flat(CREAM if i % 2 else RED, 130 + i))
pen = b.part('pennant', mast, (0, 60, -1.5))
pen.box(1, 6, 12, 0, 0, -6, deco(flat(TURQ, 140), side=lambda x, y, w, h: GOLD[2] if y in (2, 3) else None))

ALL = [g, c, o, j, k, z, t, b]
SHOWN = {}
for m in ALL:
    m.pack()
for m in ALL:
    if m is t:
        for i, pal in enumerate((RED, TURQ, ['#a58750', '#c4a469', '#dcbf86', '#eed7a4'])):
            SHOWN[f't{i}'] = m.paint(f'caravan_trader_{i}', lambda pick, pal=pal: (lambda *a: (lambda v: pal[v[1]] if isinstance(v, tuple) else v)(pick(*a))))
    else:
        SHOWN[m] = m.paint()
CHICK = ['#6a4c30', '#7d5b3b', '#916d49', '#a7835d']
o.paint('ostrich_baby', lambda pick: (lambda *a: (lambda v: CHICK[FEATHER.index(v)] if v in FEATHER else v)(pick(*a))))
write(ALL)
if len(sys.argv) > 1:
    d = sys.argv[1] + '/'
    preview([g], d + 'riese-wild.png', scale=4, skins=[SHOWN[g]])
    preview([g, c], d + 'riese-karawane.png', scale=3.4, skins=[SHOWN[g], SHOWN[c]], size=(700, 700))
    for m, n, s in ((o, 'strauss', 9), (j, 'maus', 22), (k, 'krug', 16), (z, 'skorpion', 11), (b, 'segler', 5.5)):
        preview([m], d + n + '.png', scale=s, skins=[SHOWN[m]], size=(500, 500), ground=0.2)
    preview([t], d + 'haendler.png', scale=13, skins=[SHOWN['t0']], size=(500, 560))
