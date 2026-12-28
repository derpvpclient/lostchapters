"""Texturen der Tiere, Gegner und des Forschers im Gewitter-Update, alle selbst gemalt. Die UV-Felder stehen in StormModels.java.
Aufruf: python3 tools/storm-mobs.py"""
from storm_paint import Skin, draw, material, rnd

# ---------- Gewitterbison, 128x64 ----------
MANE = ['#231c22', '#32282d', '#43363a', '#574648']
COAT = ['#5a4434', '#735943', '#8c6e52', '#a48665']
FACE = ['#1c171c', '#2a2328', '#3a3136', '#4a4045']
HORN = ['#8c8371', '#b3a88f', '#d8cfb4', '#efe8d2']
SPARK = ['#ffd86a', '#fff2b0']


def shaggy(pal, seed):
    """Zottelfell: senkrechte Strähnen verschiedener Länge."""
    def pick(face, x, y, w, h):
        lock = int(rnd(x, 0, seed + len(face)) * 4)
        k = 2 if (y + lock) % 5 < 2 else 1
        if rnd(x // 2, y // 4, seed + 3) > 0.8:
            k += 1
        if face == 'top':
            k = 3 if rnd(x // 2, y // 3, seed) > 0.5 else 2
        if face == 'bottom' or (y >= h - 1 and lock % 2 and h > 4):
            k = 0
        return pal[min(3, k)]
    return pick


def rear(face, x, y, w, h):
    # Hinten kurzes, helles Fell; am Übergang zum Buckel und unten dunkler.
    c = material(COAT, 3, 3, 3)(face, x, y, w, h)
    if (face == 'right' and x > w - 3) or (face == 'left' and x < 2):
        return COAT[0]
    return c


def bison_face(face, x, y, w, h):
    if face == 'front':
        if y in (3, 4) and x in (0, w - 1):
            return '#f4ecd6' if y == 3 else '#0c0a0e'
        if y > 6:
            if y == 8 and x in (2, w - 3):
                return '#0c0a0e'
            return FACE[3] if y == 7 else FACE[2]
        if 3 <= x <= 5 and y > 1:
            return FACE[2]
    if face in ('left', 'right') and y in (3, 4):
        front = x == (w - 1 if face == 'right' else 0)
        if front:
            return '#0c0a0e'
    return shaggy(FACE, 9)(face, x, y, w, h)


def leg(face, x, y, w, h):
    if face == 'bottom' or y >= h - 2:
        return '#18141a'
    return material(MANE, 14, 2, 3)(face, x, y, w, h)


horn = lambda face, x, y, w, h: HORN[0] if y == h - 1 and face != 'top' else HORN[3] if face == 'top' or y == 0 else HORN[2] if y == 1 else HORN[1]
tail = lambda face, x, y, w, h: COAT[1] if y < h - 3 else MANE[1]
b = Skin(128, 64)
b.box(0, 0, 12, 12, 13, rear).box(50, 0, 14, 16, 11, shaggy(MANE, 5)).box(0, 27, 9, 10, 8, bison_face)
b.box(34, 27, 7, 3, 6, shaggy(MANE, 6)).box(68, 27, 5, 5, 2, shaggy(MANE, 7)).box(84, 27, 2, 4, 2, horn).box(94, 27, 2, 4, 2, horn)
b.box(0, 46, 5, 11, 5, leg).box(20, 46, 4, 10, 4, lambda f, x, y, w, h: '#18141a' if y >= h - 2 or f == 'bottom' else material(COAT, 15, 2, 3)(f, x, y, w, h)).box(84, 34, 2, 8, 1, tail)
b.save('storm_bison')


def glow(seed, share):
    """Aufgeladenes Fell: einzelne Strähnen leuchten als kurze Zacken."""
    def pick(face, x, y, w, h):
        if face == 'bottom':
            return None
        zig = (x + (y // 2) % 2) // 1
        if rnd(zig, y // 5, seed + len(face)) < share:
            return SPARK[1] if y % 5 == 0 else SPARK[0]
        return None
    return pick


g = Skin(128, 64)
g.box(50, 0, 14, 16, 11, glow(41, .16)).box(34, 27, 7, 3, 6, glow(42, .3)).box(68, 27, 5, 5, 2, glow(43, .3)).box(0, 0, 12, 12, 13, glow(44, .06))
g.box(84, 27, 2, 4, 2, lambda f, x, y, w, h: SPARK[1] if y == 0 else None).box(94, 27, 2, 4, 2, lambda f, x, y, w, h: SPARK[1] if y == 0 else None)
g.save('storm_bison_charged')

# ---------- Murmeltier, 64x32 ----------
FUR = ['#5c4430', '#78593d', '#94714e', '#ae8a62']
BELLY = ['#b58d4e', '#caa565', '#dcbd80']


def marmot_body(face, x, y, w, h):
    if face == 'bottom':
        return BELLY[1 + int(rnd(x // 2, y // 2, 4) * 1.99)]
    if face in ('left', 'right') and y == h - 1:
        return BELLY[0]
    # Graue Haarspitzen auf dem Rücken.
    if face == 'top' and rnd(x, y // 2, 8) > 0.72:
        return '#b8aa94'
    return material(FUR, 6, 2, 2)(face, x, y, w, h)


def marmot_head(face, x, y, w, h):
    if face == 'front':
        if y == 1 and x in (0, w - 1):
            return '#141012'
        if y == 0 and x in (0, w - 1):
            return FUR[1]
        if y >= 2 and 1 <= x <= w - 2:
            return '#e6dcc6' if y == 2 else '#d2c4a8'
    if face == 'top':
        return '#3e2e22' if y > 1 else FUR[1]
    if face in ('left', 'right') and y == 1 and x == (w - 1 if face == 'right' else 0):
        return '#141012'
    if face == 'bottom':
        return BELLY[1]
    return FUR[2] if y < 2 else FUR[3]


m = Skin(64, 32)
m.box(0, 0, 6, 5, 9, marmot_body).box(30, 0, 5, 4, 5, marmot_head).box(50, 0, 2, 2, 1, lambda f, x, y, w, h: '#3e2e22' if y == 0 else '#c98f78' if f == 'front' else FUR[1])
m.box(50, 4, 3, 2, 1, lambda f, x, y, w, h: '#241a1c' if y == 0 and x == 1 and f == 'front' else '#f6f0dc' if y == 1 and x == 1 and f == 'front' else '#d2c4a8')
m.box(30, 10, 2, 3, 2, lambda f, x, y, w, h: '#3e2e22' if y == h - 1 else FUR[1]).box(0, 15, 3, 2, 5, lambda f, x, y, w, h: '#3e2e22' if (f == 'top' and y < 2) or f == 'back' else FUR[1])
m.save('marmot')

# ---------- Kugelblitz, 64x32 ----------
CORE = ['#8fd8ff', '#d6f2ff', '#ffffff', '#fff2b0']


def core(face, x, y, w, h):
    d = max(abs(x - 2.5), abs(y - 2.5))
    return CORE[2] if d < 1 else CORE[3] if d < 2 else CORE[1] if (x + y) % 3 else CORE[0]


# Entladungen: drei gezackte Arme, je zweimal gespiegelt.
ARM = {(7, 2), (8, 1), (9, 0), (6, 3), (10, 4), (11, 4), (12, 3), (13, 2), (11, 8), (12, 9), (12, 10), (13, 11), (8, 11), (8, 12), (7, 13), (3, 11), (2, 12), (1, 12), (2, 5), (1, 4), (0, 3), (2, 8), (1, 8)}
k = Skin(64, 32)
k.box(0, 0, 6, 6, 6, core)
k.box(24, 0, 14, 14, 0, lambda f, x, y, w, h: ('#ffe070' if (x + y) % 2 else '#fff8d0') if (x, y) in ARM else ('#5fb8f0' if 5.4 < ((x - 6.5) ** 2 + (y - 6.5) ** 2) ** .5 < 6.2 and rnd(x // 2, y // 2, 5) < .55 else None))
k.save('ball_lightning')

# ---------- Tempelwache, 128x64 ----------
STONE = ['#33363f', '#464a55', '#5b606c', '#737985']
COP = ['#8a4a30', '#b5653f', '#d9875a', '#f0ac7e']
PAT = ['#2f6f62', '#4a9483', '#79b8a2']


def carved(seed):
    def pick(face, x, y, w, h):
        if y == h // 2 and rnd(x, seed, 5) < 0.6 and face not in ('top', 'bottom'):
            return STONE[0]
        return material(STONE, seed, 3, 3)(face, x, y, w, h)
    return pick


def copper(seed):
    def pick(face, x, y, w, h):
        if rnd(x // 2, y // 2, seed) > 0.72:
            return PAT[1 if y % 2 else 2]
        return COP[3] if face == 'top' or y == 0 else COP[0] if y == h - 1 else COP[2] if rnd(x // 3, y, seed + 1) > 0.4 else COP[1]
    return pick


def guard_face(face, x, y, w, h):
    if face == 'front':
        if y == 4 and x in (1, 2, 5, 6):
            return '#14161c'
        if y == 3 and 1 <= x <= 6:
            return STONE[3]
        if x in (3, 4) and 4 <= y <= 6:
            return STONE[3] if x == 3 else STONE[1]
        if y == 7 and 2 <= x <= 5:
            return STONE[0]
    return carved(21)(face, x, y, w, h)


def guard_body(face, x, y, w, h):
    if face == 'front':
        # Eingemeißelte Trommelspirale auf der Brust.
        d = ((x - 5.5) ** 2 + (y - 5.5) ** 2) ** .5
        if 3.2 < d < 4.2 or d < 1.1:
            return PAT[0]
    return carved(22)(face, x, y, w, h)


t = Skin(128, 64)
t.box(0, 0, 8, 9, 8, guard_face).box(32, 0, 10, 4, 10, copper(31)).box(72, 0, 2, 4, 10, copper(32))
t.box(0, 18, 12, 13, 6, guard_body).box(36, 18, 13, 5, 7, lambda f, x, y, w, h: COP[1] if y == 0 else STONE[0] if x % 3 == 2 else STONE[1 if y > 3 else 2])
t.box(0, 38, 4, 13, 4, lambda f, x, y, w, h: copper(33)(f, x, y, w, h) if 8 < y < 11 else carved(23)(f, x, y, w, h)).box(16, 38, 5, 12, 5, carved(24))
t.box(40, 38, 2, 14, 2, lambda f, x, y, w, h: ['#2c2523', '#403431'][x % 2]).box(50, 38, 5, 8, 5, lambda f, x, y, w, h: COP[2] if y in (1, 6) else STONE[3] if (x + y) % 4 == 0 else STONE[1])
t.save('temple_guard')

# ---------- Sturmforscher, 128x64 ----------
SKIN = ['#a9765a', '#c08a6c', '#d29f80']
HAIR = ['#b9c0c8', '#d8dde2', '#f4f6f8']
COATB = ['#263a63', '#31497a', '#3f5c94', '#5576b0']


def res_face(face, x, y, w, h):
    if face == 'front':
        if y == 4 and x in (1, 2, 5, 6):
            return '#ffffff' if x in (1, 6) else '#3f7f9c'
        if y == 3 and x in (1, 2, 5, 6):
            return HAIR[1]
        if y >= 7 and not (y == 7 and x in (3, 4)):
            return HAIR[1] if (x + y) % 3 else HAIR[2]
        return SKIN[2] if y < 6 else SKIN[1]
    return SKIN[1] if face != 'bottom' else SKIN[0]


def wild(face, x, y, w, h):
    # Haare stehen zu Berge: vorn frei, seitlich und hinten in ungleichen Spitzen.
    if face == 'front':
        return (HAIR[2] if x % 2 else HAIR[1]) if y < 1 + int(rnd(x, 1, 51) * 2.2) else None
    if face == 'bottom':
        return None
    if face != 'top' and y >= h - int(rnd(x, 2, 52) * 3.5):
        return None
    return HAIR[2 if rnd(x, y // 3, 53) > .55 else 1 if rnd(x, y // 2, 54) > .2 else 0]


def goggles(face, x, y, w, h):
    if face == 'front':
        if x in (1, 2, 3, 5, 6, 7):
            if y == 1 and x in (2, 6):
                return '#bff0ff'
            return '#5fb4d0' if y == 1 else COP[2]
        return COP[1]
    return '#3a2a22' if face not in ('top', 'bottom') else None


def coat(face, x, y, w, h):
    if face in ('top', 'bottom'):
        return COATB[2] if face == 'top' else None
    if face == 'front':
        if x == w // 2 and y > 9:
            return None
        if x == w // 2:
            return COATB[0]
        if x == w // 2 + 1 and y in (2, 5, 8):
            return COP[3]
    if y == h - 1:
        return COATB[0]
    if y == 11:
        return '#4a3226'
    return material(COATB, 56, 3, 4, False)(face, x, y, w, h)


r = Skin(128, 64)
r.box(0, 0, 8, 10, 8, res_face).box(24, 0, 2, 4, 2, lambda f, x, y, w, h: SKIN[0] if y == h - 1 else SKIN[1] if f != 'front' else SKIN[2])
r.box(32, 0, 10, 7, 10, wild).box(72, 0, 9, 3, 9, goggles)
r.box(0, 18, 8, 12, 6, lambda f, x, y, w, h: '#cfc7b4' if y % 4 else '#b5ab95').box(28, 18, 9, 18, 7, coat)
r.box(60, 18, 4, 8, 4, material(COATB, 57, 2, 3)).box(76, 18, 8, 4, 4, lambda f, x, y, w, h: '#5c4030' if 2 <= x <= 5 and f not in ('left', 'right') else COATB[1])
r.box(100, 18, 4, 12, 4, lambda f, x, y, w, h: '#3a2a22' if y > 7 or f == 'bottom' else '#6e6350' if x % 3 else '#5d5343')
r.box(60, 30, 8, 9, 4, lambda f, x, y, w, h: COP[2] if f in ('back',) and y == 4 and x in (2, 5) else '#5a3a28' if y in (3, 4) else '#7a5238' if rnd(x // 2, y // 2, 58) > .3 else '#8f6446')
r.box(84, 34, 10, 3, 3, lambda f, x, y, w, h: '#7c1f22' if f in ('left', 'right') else '#b0483a' if x % 4 else '#e0d2b0')
r.box(112, 34, 1, 9, 1, lambda f, x, y, w, h: COP[3] if y < 2 else COP[1])
r.save('storm_researcher')

# ---------- Varianten von Zombie, Skelett, Creeper, Spinne: eigene Bilder auf den Vanilla-Modellen ----------
DEAD = ['#3b4854', '#4c5c69', '#5f717d', '#75888f']
SCAR = '#d8f0ff'
# Lichtenberg-Figur: Blitznarbe, die sich über die Brust verzweigt.
FORK = {(1, 0), (1, 1), (2, 2), (3, 3), (3, 4), (4, 5), (4, 6), (5, 7), (5, 8), (4, 2), (5, 1), (2, 5), (1, 6), (5, 5), (6, 4), (3, 7), (2, 8), (6, 9)}


def z_head(face, x, y, w, h):
    if face == 'top' or (face != 'bottom' and y < (1 + int(rnd(x, 1, 61 + len(face)) * 2.5) if face == 'front' else 2 + int(rnd(x, 1, 61 + len(face)) * 3))):
        return ['#c9d2d8', '#eef2f4'][int(rnd(x, y, 62) * 1.99)]
    if face == 'front':
        if y == 4 and x in (1, 2, 5, 6):
            return '#e8fbff' if x in (2, 5) else '#10161c'
        if y == 5 and x in (3, 4):
            return DEAD[0]
        if y == 6 and 2 <= x <= 5:
            return '#1d252c'
    return material(DEAD, 63, 2, 2)(face, x, y, w, h)


SHIRT = ['#2c2f4a', '#3a3f5f', '#4c5276', '#60688c']


def z_body(face, x, y, w, h):
    if face == 'front' and (x, y) in FORK:
        return SCAR
    if face == 'front' and any((x + a, y + c) in FORK for a, c in ((1, 0), (-1, 0))):
        return DEAD[0]
    if y > h - 3 and rnd(x, 3, 64) < .4:
        return DEAD[1]
    return material(SHIRT, 65, 3, 3)(face, x, y, w, h)


z_arm = lambda f, x, y, w, h: material(SHIRT, 66, 2, 2)(f, x, y, w, h) if y < 3 + rnd(x, 1, 67) * 2 or f == 'top' else SCAR if f == 'front' and (x, y) in {(1, 6), (1, 7), (2, 8), (2, 9), (1, 10)} else material(DEAD, 68, 2, 2)(f, x, y, w, h)
z_leg = lambda f, x, y, w, h: '#15161c' if y > h - 3 or f == 'bottom' else material(['#221f2a', '#2e2a38', '#3b3747', '#494556'], 69, 2, 3)(f, x, y, w, h)
z = Skin(64, 64)
z.box(0, 0, 8, 8, 8, z_head).box(16, 16, 8, 12, 4, z_body).box(40, 16, 4, 12, 4, z_arm).box(32, 48, 4, 12, 4, z_arm).box(0, 16, 4, 12, 4, z_leg).box(16, 48, 4, 12, 4, z_leg)
z.save('storm_zombie')

BONE = ['#5b616e', '#7b8290', '#9aa2ae', '#bcc3cc']


def s_head(face, x, y, w, h):
    if face == 'front':
        if y == 4 and x in (1, 2, 5, 6):
            return '#ffe070' if x in (2, 5) else '#1a1c26'
        if y == 5 and x in (3, 4):
            return '#2a2d3a'
        if y == 7 and 1 <= x <= 6:
            return '#2a2d3a' if x % 2 else BONE[2]
    if y == 1 and face not in ('top', 'bottom'):
        return COP[2] if x % 3 else PAT[1]
    if y == 2 and face not in ('top', 'bottom'):
        return COP[0]
    return material(BONE, 71, 2, 2)(face, x, y, w, h)


def s_body(face, x, y, w, h):
    if face in ('front', 'back'):
        if x in (3, 4):
            return BONE[2 if x == 3 else 1]
        if y in (1, 3, 5, 7) and not (y == 7 and x in (0, 7)):
            return BONE[3 if y < 4 else 2]
        if y > 9:
            return BONE[1]
        return None if y < 9 else BONE[0]
    if face in ('left', 'right'):
        return BONE[1] if y in (1, 3, 5, 7) or y > 9 else None
    return BONE[2]


s_limb = lambda f, x, y, w, h: BONE[3] if y in (0, h - 1) else COP[1] if y == 6 else BONE[2 if x == 0 else 1]
s = Skin(64, 32)
s.box(0, 0, 8, 8, 8, s_head).box(16, 16, 8, 12, 4, s_body).box(40, 16, 2, 12, 2, s_limb).box(0, 16, 2, 12, 2, s_limb)
s.save('storm_skeleton')

CLOUD = ['#2c3442', '#3c4657', '#515d70', '#6d7a8c']


def cloudy(face, x, y, w, h):
    """Wolkenhaut: runde helle Bäusche auf dunklem Grund."""
    k = 1
    for cx, cy, rr in ((1, 1, 2.3), (6, 3, 2.6), (2, 7, 2.4), (7, 9, 2.2), (4, 12, 2.0)):
        dx, dy = x - cx, y - cy
        d = (dx * dx + dy * dy) ** .5
        if d < rr:
            k = 3 if dy < -.5 and d < rr - .8 else 2
    if face == 'bottom' or y == h - 1:
        k = 0
    return CLOUD[k]


CBOLT = {(5, 1), (4, 2), (4, 3), (3, 4), (4, 4), (5, 4), (4, 5), (3, 6), (3, 7), (2, 8)}


def c_head(face, x, y, w, h):
    if face == 'front':
        if y in (2, 3) and x in (1, 2, 5, 6):
            return '#fff2b0' if y == 3 and x in (2, 5) else '#11141b'
        if (y == 4 and x in (3, 4)) or (y in (5, 6) and 2 <= x <= 5) or (y == 7 and x in (2, 5)):
            return '#11141b'
    return cloudy(face, x, y, w, h)


c = Skin(64, 32)
c.box(0, 0, 8, 8, 8, c_head).box(16, 16, 8, 12, 4, lambda f, x, y, w, h: ('#ffd86a' if (x + y) % 2 else '#fff2b0') if f == 'front' and (x, y) in CBOLT else cloudy(f, x, y, w, h))
c.box(0, 16, 4, 6, 4, lambda f, x, y, w, h: '#1c212c' if y > 4 else CLOUD[1 if y < 3 else 0])
c.save('storm_creeper')

NAVY = ['#10162a', '#19213c', '#242e50', '#333f66']


def cracks(seed):
    def pick(face, x, y, w, h):
        line = int(w / 2 + (abs((y + seed) % 6 - 3) - 1.5) * 1.4)
        if face != 'bottom' and (x == line or (y % 5 == 2 and line < x <= line + 2)):
            return '#ffd86a' if (x + y) % 3 else '#fff2b0'
        return material(NAVY, seed, 3, 2)(face, x, y, w, h)
    return pick


p = Skin(64, 32)
p.box(32, 4, 8, 8, 8, lambda f, x, y, w, h: ('#e23b3b' if (x, y) in {(1, 4), (6, 4), (3, 5), (4, 5), (2, 2), (5, 2)} else '#c9c2ae' if y == 7 and x in (2, 5) else material(NAVY, 81, 2, 2)(f, x, y, w, h)) if f == 'front' else material(NAVY, 81, 2, 2)(f, x, y, w, h))
p.box(0, 0, 6, 6, 6, material(NAVY, 82, 2, 2)).box(0, 12, 10, 8, 12, cracks(3)).box(18, 0, 16, 2, 2, lambda f, x, y, w, h: '#ffd86a' if x in (5, 11) else NAVY[1 + (x // 3) % 2])
p.save('storm_spider')


# ---------- Spawn-Eier ----------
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


egg('storm_bison', MANE, [COAT[3], COAT[2]])
egg('marmot', FUR, ['#e6dcc6', '#dcbd80'])
egg('ball_lightning', ['#3f7fb0', '#8fd8ff', '#d6f2ff', '#ffffff'], ['#ffe070', '#ffd040'])
egg('temple_guard', STONE, [COP[2], PAT[1]])
egg('storm_researcher', COATB, [HAIR[2], HAIR[1]])
egg('storm_zombie', DEAD, [SCAR, SHIRT[2]])
egg('storm_skeleton', BONE, [COP[2], COP[1]])
egg('storm_creeper', CLOUD, ['#ffd86a', '#fff2b0'])
egg('storm_spider', NAVY, ['#ffd86a', '#e23b3b'])
egg('thunder_god', ['#5a2222', '#8c2f2c', '#b5413a', '#d9674f'], ['#f0ac7e', '#ffd86a'])
print('Mob-Texturen geschrieben.')
