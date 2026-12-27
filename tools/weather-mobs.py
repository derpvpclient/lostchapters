"""Texturen von Hirsch, Laubfrosch und Staubteufel, alle selbst gemalt. Die UV-Felder stehen in WeatherModels.java.
Aufruf: python3 tools/weather-mobs.py"""
import math
from storm_paint import Skin, draw, material, rgb, rnd

# ---------- Hirsch, 128x64 ----------
HIDE = ['#6b3d25', '#7f4a2d', '#935837', '#a86a45']
DARK = ['#452818', '#563220', '#683e28', '#7a4a31']
CREAM = ['#c4aa82', '#d6bf98', '#e6d3b0', '#f1e4c8']
HORN = ['#8f7a55', '#a99268', '#c4ae82', '#dcc89d']
SPOTS = {(5, 2), (10, 1), (15, 2), (19, 1), (7, 4), (13, 4), (18, 4), (3, 4), (10, 6), (16, 6)}


def deer_body(face, x, y, w, h):
    if face == 'bottom':
        return CREAM[1 + (rnd(x // 2, y // 3, 3) > .5)]
    if face == 'top':
        # Dunkler Aalstrich auf dem Rücken.
        return DARK[1] if x in (w // 2 - 1, w // 2) else HIDE[3] if rnd(x // 2, y // 3, 5) > .45 else HIDE[2]
    if face == 'back' and y > 1:
        return CREAM[3] if 2 <= x <= w - 3 and y < 8 else HIDE[1]
    if y >= h - 2:
        return CREAM[0] if y == h - 2 and (x // 2) % 2 else CREAM[1]
    if face in ('left', 'right') and ((x if face == 'left' else w - 1 - x), y) in SPOTS:
        return CREAM[3]
    return material(HIDE, 6, 3, 3)(face, x, y + 1, w, h + 2)


def deer_head(face, x, y, w, h):
    if face in ('left', 'right'):
        front = x if face == 'left' else w - 1 - x
        if front in (2, 3) and y in (2, 3):
            return '#f3ead2' if (front, y) == (2, 2) else '#17100c'
        if front in (2, 3) and y == 4:
            return CREAM[2]
        if y == h - 1:
            return CREAM[1]
    if face == 'front' and y < 3 and x in (3,):
        return DARK[2]
    if face == 'bottom':
        return CREAM[1]
    return material(HIDE, 12, 3, 2)(face, x, y, w, h)


def snout(face, x, y, w, h):
    if face == 'front':
        return '#1b1310' if y < 2 and 1 <= x <= 3 else CREAM[2]
    if face == 'top':
        return HIDE[1] if 1 <= x <= 3 else HIDE[2]
    if face == 'bottom' or y >= h - 1:
        return CREAM[2]
    return HIDE[2] if y == 0 else CREAM[1]


def deer_leg(face, x, y, w, h):
    if face == 'bottom' or (y >= h - 2 and face != 'top'):
        return '#241712' if y == h - 1 or face == 'bottom' else '#35231b'
    return DARK[2] if y > h - 5 else HIDE[2] if face == 'front' and y < 5 else HIDE[1]


horn = lambda face, x, y, w, h: HORN[3] if face == 'top' or y == 0 else HORN[0] if y == h - 1 else HORN[2] if face in ('front', 'left') else HORN[1]
d = Skin(128, 64)
d.box(0, 0, 10, 11, 24, deer_body)
d.box(44, 0, 3, 6, 2, lambda f, x, y, w, h: HIDE[1] if f == 'back' else CREAM[3] if f == 'front' else CREAM[1])
d.box(68, 0, 6, 18, 7, material(HIDE, 21, 3, 3)).box(94, 0, 7, 9, 3, lambda f, x, y, w, h: DARK[1 + (rnd(x, y // 3, 9) > .5)] if y < h - 1 or x % 2 else DARK[0])
d.box(0, 35, 7, 7, 8, deer_head).box(30, 35, 5, 4, 5, snout)
d.box(50, 35, 5, 3, 1, lambda f, x, y, w, h: CREAM[1] if f == 'front' and 1 <= x < w - 1 and y == 1 else HIDE[1] if y else HIDE[2])
d.box(62, 35, 2, 11, 2, horn).box(70, 35, 1, 6, 1, horn).box(74, 35, 2, 9, 2, horn)
d.box(0, 50, 3, 11, 3, deer_leg).box(16, 50, 3, 11, 3, deer_leg)
d.box(82, 35, 4, 7, 4, material(HIDE, 31, 2, 3)).box(98, 35, 4, 7, 4, material(HIDE, 32, 2, 3))
d.save('deer')

# ---------- Laubfrosch, 64x32 ----------
FROG = ['#3f8427', '#529b30', '#69b53d', '#8bd052']
PALE = ['#cfd092', '#e2e4ae', '#f2f3cf']
STRIPE = '#3a2a1a'


def frog_body(face, x, y, w, h):
    if face == 'bottom':
        return PALE[1]
    if face == 'front':
        return PALE[2] if y >= 1 and 1 <= x <= w - 2 else FROG[1]
    if face in ('left', 'right'):
        return PALE[1] if y == h - 1 else STRIPE if y == 1 else FROG[1] if y else FROG[2]
    return material(FROG, 5, 3, 3)(face, x, y, w, h)


def frog_head(face, x, y, w, h):
    if face == 'front':
        # Breites Maul, darüber zwei Nasenlöcher.
        return '#2b5c1a' if y == h - 1 else '#2b5c1a' if x in (3, 5) and y == 0 else FROG[2]
    if face in ('left', 'right'):
        return STRIPE if y == h - 1 else FROG[2]
    return FROG[3] if face == 'top' and rnd(x // 2, y // 2, 7) > .4 else FROG[2]


def frog_eye(face, x, y, w, h):
    if face in ('left', 'right', 'front'):
        return '#f5bd3a' if y == 0 else '#17130b' if 0 < x < w - 1 else '#e59a22'
    return FROG[2] if face == 'top' else FROG[0]


def toes(face, x, y, w, h):
    # Drei runde Haftzehen, dazwischen Luft.
    if face not in ('top', 'bottom'):
        return None
    if y == 0:
        return FROG[3] if x != 2 else None
    return FROG[1] if y >= 2 or x != 2 else None


f = Skin(64, 32)
f.box(0, 0, 8, 4, 8, frog_body).box(0, 12, 8, 2, 5, frog_head).box(26, 12, 3, 2, 3, frog_eye)
f.box(38, 12, 5, 3, 3, lambda s, x, y, w, h: PALE[2] if y == 0 or s == 'top' else PALE[0] if y == h - 1 else PALE[1])
f.box(0, 19, 2, 3, 2, lambda s, x, y, w, h: FROG[2] if y < 2 else FROG[1]).box(8, 19, 4, 0, 4, toes).box(8, 24, 4, 0, 4, toes)
f.box(24, 19, 3, 3, 5, lambda s, x, y, w, h: FROG[3] if s == 'top' else FROG[0] if y == h - 1 else FROG[1])
f.save('tree_frog')

# ---------- Staubteufel, 256x128 ----------
SAND = ['#b08f55', '#c6a566', '#d8ba7b', '#e8cf96']
UV = [(0, 0), (28, 0), (68, 0), (120, 0), (0, 21), (76, 21), (0, 48), (100, 48), (0, 81)]
s = Skin(256, 128)
for i, w in enumerate((7, 10, 13, 16, 19, 22, 25, 28, 31)):
    def ring(face, x, y, fw, fh, i=i):
        if face in ('top', 'bottom'):
            # Spirale, damit man die Drehung auch von oben sieht.
            dx, dy = x - fw / 2 + .5, y - fh / 2 + .5
            r = math.hypot(dx, dy)
            if r < fw * .2:
                return None
            k = 1 + int((math.atan2(dy, dx) / math.pi * 2 + r * .35) % 2 * 1.5)
            return rgb(SAND[min(3, k)])[:3] + (215,)
        # Schräge Streifen: verwehter Sand läuft um den Ring.
        k = [1, 2, 3, 2][((x + y * 2 + i * 3) // 3) % 4]
        if (y in (0, fh - 1)) and rnd(x // 2, y, 40 + i) > .55:
            return None
        return rgb(SAND[max(0, k - (y == fh - 1))])[:3] + (225,)
    s.box(UV[i][0], UV[i][1], w, 5, w, ring)
HOLE = '#3f2a14'
s.box(190, 0, 6, 4, 1, lambda f, x, y, w, h: HOLE).box(204, 0, 6, 4, 1, lambda f, x, y, w, h: HOLE)
s.box(190, 6, 10, 6, 1, lambda f, x, y, w, h: None if (x in (0, w - 1) and y in (0, h - 1)) else HOLE if 0 < y else '#5a3e20')
s.save('dust_devil')
e = Skin(256, 128)
e.box(190, 0, 6, 4, 1, lambda f, x, y, w, h: ('#fff2b8' if y == 1 else '#ffc95a') if f == 'front' and y in (1, 2) and 2 <= x <= 4 else None)
e.box(204, 0, 6, 4, 1, lambda f, x, y, w, h: ('#fff2b8' if y == 1 else '#ffc95a') if f == 'front' and y in (1, 2) and 1 <= x <= 3 else None)
e.save('dust_devil_eyes')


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


egg('deer', HIDE, [CREAM[3], CREAM[1]])
egg('tree_frog', FROG, ['#f5bd3a', STRIPE])
egg('dust_devil', SAND, [HOLE, '#5a3e20'])

# ---------- Wetterhahn, 64x32, je Stufe des Kupfers eine Textur ----------
COPPER = {'unaffected': ['#8f4a34', '#b26247', '#c87456', '#e3826c'], 'exposed': ['#7a6a55', '#96785f', '#ad7f69', '#c98d80'],
          'weathered': ['#55784f', '#64906a', '#6fa57c', '#8bbd9c'], 'oxidized': ['#33695a', '#478a7a', '#54a78a', '#74c7a4']}
RED = {'unaffected': ['#8f1f1c', '#c2352b', '#dd5443'], 'exposed': ['#87302a', '#ad4437', '#c4604e'], 'weathered': ['#7d4538', '#9b5b48', '#b0755d'], 'oxidized': ['#6e5548', '#87705d', '#9c8770']}
for age, pal in COPPER.items():
    s = Skin(64, 32)
    red = lambda f, x, y, w, h: RED[age][2 if y == 0 else 1 if f in ('left', 'right') else 0]

    def feathers(face, x, y, w, h):
        # Flügel mit drei Federspitzen auf der Seite.
        if face in ('left', 'right'):
            back = x if face == 'right' else w - 1 - x
            if y in (1, 2) and 1 <= back <= 4:
                return pal[0] if (back + y) % 2 else pal[3]
        return material(pal, 3, 3, 2)(face, x, y, w, h)

    def head(face, x, y, w, h):
        if face in ('left', 'right') and y == 1 and (x if face == 'left' else w - 1 - x) == 2 - (face == 'x'):
            return '#1d1410'
        return material(pal, 8, 2, 2)(face, x, y, w, h)
    s.box(0, 0, 1, 1, 15, material(pal, 5, 3, 1)).box(34, 0, 1, 3, 2, material(pal, 6)).box(0, 16, 2, 4, 6, feathers).box(16, 16, 2, 5, 3, head)
    s.box(28, 16, 1, 1, 2, lambda f, x, y, w, h: '#e8b23a' if f != 'bottom' else '#b9822a').box(34, 8, 1, 2, 3, lambda f, x, y, w, h: None if y == 0 and x == 1 and f in ('left', 'right') else red(f, x, y, w, h)).box(44, 0, 1, 2, 1, red)
    # Schwanzfedern: die mittlere schimmert schon grün.
    for i, (u, v) in enumerate(((28, 20), (40, 20), (44, 12))):
        s.box(u, v, 1, 2, 5, material(COPPER['oxidized'] if i == 1 and age != 'oxidized' else pal, 9 + i, 2, 1))
    s.save('weather_vane/' + age)

# ---------- Windmühlenflügel, 64x96 ----------
WOOD = ['#5b3f22', '#74522d', '#8b6438', '#a67c49']
CLOTH = ['#b9ad93', '#d3c8ae', '#e4dbc4', '#f0e9d7']


def sail(x, y):
    """Lattengitter mit Segeltuch, unten hat der Wind schon ein Stück herausgerissen."""
    if x in (0, 19) or y % 15 in (0,) or y == 75:
        return WOOD[3] if x == 0 or y % 15 == 0 and x % 5 else WOOD[1]
    if (x - 13) + (y - 58) > 4 + 3 * rnd(x // 2, y // 2, 4) and y < 74 and x > 9 and y > 60:
        return WOOD[2] if x == 10 or x == 15 else None
    k = 2 + (rnd(x // 4, y // 6, 7) > .6) - (x % 10 == 9) - (y % 15 == 1)
    return CLOTH[max(0, k)]


s = Skin(64, 96)
for x in range(20):
    for y in range(76):
        c = sail(x, y)
        if c:
            s.img.putpixel((x, y), rgb(c))
            s.img.putpixel((39 - x, y), rgb(c))
s.box(44, 0, 2, 92, 2, lambda f, x, y, w, h: WOOD[0] if f == 'bottom' else WOOD[3 if x == 0 else 1] if rnd(x, y // 5, 2) > .25 else WOOD[2])
s.save('windmill_sails')
