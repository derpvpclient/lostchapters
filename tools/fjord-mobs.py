"""Rentier, Orca, Troll mit Statue und Langboot. Schreibt textures/entity/* und FjordMeshes.java.
Aufruf: python3 tools/fjord-mobs.py [Ordner für Vorschaubilder]"""
import sys
from caravan_mesh import Model, preview, write
from storm_paint import rgb, rnd

COAT = ['#5d4531', '#73573f', '#8a6b4f', '#a08061']
CREAM = ['#b5a68e', '#cfc2ab', '#e2d8c5', '#f1ebde']
DARK = ['#33261d', '#433227', '#544032']
HORN = {'a': '#cdb48c', 'b': '#a98d66', 'c': '#7f6749'}
EYE, SHINE, NOSE = '#130d0b', '#f6efe2', '#2a1b17'
LEATHER = ['#4a2a17', '#643a20', '#7d4b2a', '#955e38']
CLOTH = ['#7d1f22', '#a02a2b', '#bf3a36']
BLACK = ['#0f1218', '#171b23', '#20252f', '#2c323e']
WHITE = ['#b7c2cc', '#d3dbe2', '#e8edf1', '#f7f9fa']
GREY = ['#59616c', '#6c7580', '#808a94']
TROLL = ['#474d44', '#5a6156', '#6c7466', '#7e8777', '#919a88']
STONE = ['#4f4f50', '#626263', '#757576', '#878788', '#9a9a9a']
MOSS = ['#3f5f2a', '#4f7634', '#628d3f', '#79a44c']
MOSS_OLD = ['#4b5a3c', '#5a6b47', '#6b7c54', '#7d8d63']
HIDE = ['#4d3826', '#634a33', '#7a5d41']
TUSK = ['#b9a886', '#d9cba9', '#efe6cd']
WOOD = ['#4b331f', '#61442a', '#785636', '#8f6a45']
PLANK = ['#6f5030', '#86633d', '#9c764a', '#b18b59']
SAIL = ['#c9bda2', '#dfd5bd', '#efe8d6']
TINT = ['#c4c4c4', '#dedede', '#f6f6f6']
IRON = ['#5b6066', '#83898f', '#b3b9be']


def fur(pal, seed, belly=None):
    def pick(face, x, y, w, h):
        tuft = rnd(x // 2 + (y // 2) % 2, y // 2, seed + len(face))
        if face == 'top':
            return pal[3 if tuft > .35 else 2]
        if face == 'bottom':
            return (belly or pal)[2 if belly and tuft > .3 else 1]
        if belly and y >= h - 2 + (tuft > .5):
            return belly[2 if y < h - 1 else 1]
        if y == 0:
            return pal[3]
        return pal[1 if tuft < .2 or y == h - 1 else 2]
    return pick


def flat(pal, seed=1):
    top = len(pal) - 1

    def pick(face, x, y, w, h):
        k = {'top': top, 'bottom': 0}.get(face, top - 1)
        return pal[max(0, k - (rnd(x // 2, y // 2, seed) < .25))]
    return pick


def deco(base, **faces):
    """Einzelheiten auf einer Seite: Funktion (x, y, w, h) -> Farbe oder None. 'side' zählt x von vorn."""
    def pick(face, x, y, w, h):
        c = None
        if face in faces:
            c = faces[face](x, y, w, h)
        elif face in ('left', 'right') and 'side' in faces:
            c = faces['side'](w - 1 - x if face == 'right' else x, y, w, h)
        return c or base(face, x, y, w, h)
    return pick


# ---------- Rentier: gedrungen, heller Hals mit Bart, weit geschwungenes Geweih, breite Hufe ----------
ANTLER = ['.a...a...a....',
          '.aa..a...aa...',
          '..aa.aa...ab..',
          '...abbbaa.ab..',
          '.......bbaabb.',
          '..........bbb.',
          '...........bb.',
          '...........bb.',
          'a.........abb.',
          'aa........bb..',
          '.aab.....abb..',
          '...bbbaaabb...',
          '......bbbc....',
          '.......cc.....']


def reindeer_parts(m):
    body = m.part('body', None, (0, 12, 0))
    neck = m.part('neck', body, (0, 6, 7.5), (.55, 0, 0))
    head = m.part('head', neck, (0, 10.5, 1), (-.4, 0, 0))
    return body, neck, head


def reindeer():
    m = Model('reindeer', 96)
    body, neck, head = reindeer_parts(m)

    def rump(x, y, w, h):
        return CREAM[2 if y < h - 1 else 1] if 2 <= x < w - 2 and y < 7 else None

    def flank(x, y, w, h):
        # Heller Streifen über dem Bauch, dunkler darunter.
        if y in (h - 4, h - 3) and 3 < x < w - 2:
            return CREAM[1 if rnd(x // 2, y, 5) < .4 else 2]
        if x < 3 and y > 1:
            return CREAM[1 + (rnd(x, y // 2, 6) > .4)]
        return None
    body.box(10, 10, 19, 0, -1, 0, deco(fur(COAT, 3, DARK + [DARK[2]]), back=rump, side=flank, front=lambda x, y, w, h: CREAM[2 if rnd(x // 2, y // 2, 4) > .3 else 1]))
    neck.box(6, 13, 7, 0, -1, 0, deco(fur(CREAM, 11), back=lambda x, y, w, h: COAT[2] if y < 9 and rnd(x, y // 2, 2) > .3 else None))
    # Bart unter der Kehle.
    m.part('beard', neck, (0, 3, 3.5)).box(0, 7, 4, 0, -4, 1, lambda f, x, y, w, h: CREAM[1 + (y < 4)] if f in ('left', 'right') and (x if f == 'left' else w - 1 - x) < 4 - max(0, y - 3) + (y % 2) - 1 else None)

    def eye(x, y, w, h):
        if x == 5 and y in (2, 3):
            return SHINE if y == 2 else EYE
        if x == 6 and y in (2, 3):
            return EYE
        return DARK[2] if x < 3 and y > 0 else None
    head.box(6, 6, 9, 0, -1, 2, deco(fur(COAT, 7), side=eye, bottom=lambda x, y, w, h: CREAM[1]))
    head.box(5, 4, 4, 0, -1, 8, deco(fur(CREAM, 9), front=lambda x, y, w, h: NOSE if y in (0, 1) and 1 <= x <= 3 else CREAM[2] if y > 1 else None, top=lambda x, y, w, h: NOSE if y == h - 1 and 1 <= x <= 3 else COAT[2] if y < 2 else None))
    m.part('red_nose', head, (0, 1.4, 10)).box(3, 3, 2, 0, -1.5, .5, lambda f, x, y, w, h: '#ff6a52' if (f == 'front' and x == 0 and y == 0) or f == 'top' else '#b3161c' if f == 'bottom' or y == 2 else '#e02a2a')
    for n, s in (('ear_r', -1), ('ear_l', 1)):
        m.part(n, head, (3 * s, 3.5, -1), (0, 0, -.35 * s)).box(4, 2, 1, 2 * s, -1, 0, deco(flat(COAT, 4), front=lambda x, y, w, h: CREAM[1] if y == 1 and 0 < x < 3 else None), uv='ear')
        a = m.part('antler_r' if s < 0 else 'antler_l', head, (1.8 * s, 4.5, 0), (0, -.35 * s, -.42 * s))
        a.box(0, 14, 14, 0, 0, -2.5, lambda f, x, y, w, h: HORN.get(ANTLER[y][w - 1 - x if f == 'right' else x]) if f in ('left', 'right') else None, uv='antler')
    m.part('tail', body, (0, 6.5, -9), (.5, 0, 0)).box(4, 5, 2, 0, -5, -1, deco(fur(CREAM, 8), back=lambda x, y, w, h: COAT[1] if y < 2 else None))

    def leg(x, y, w, h):
        return CREAM[1] if y in (h - 4, h - 3) else DARK[0] if y >= h - 2 else COAT[2] if y < 3 else None
    for i, (x, z) in enumerate(((-3, -7.5), (3, -7.5), (-3, 7.5), (3, 7.5))):
        p = m.part('leg%d' % i, body, (x, 0, z))
        p.box(4, 12, 4, 0, -12, 0, deco(flat(DARK + [COAT[1]], 6), side=leg, front=leg, back=leg), uv='leg')
        p.box(5, 2, 5, 0, -12, .3, flat(DARK, 2), uv='hoof')
    m.pack()
    return m


def reindeer_saddle():
    m = Model('reindeer_saddle', 96)
    body, neck, head = reindeer_parts(m)

    def rug(x, y, w, h):
        if y == h - 1:
            return CREAM[2] if x % 2 else CLOTH[0]
        if y == h - 3:
            return CREAM[2] if x % 4 in (0, 1) else CLOTH[1]
        return None
    body.box(10, 7, 10, 0, 2, 0, lambda f, x, y, w, h: None if f in ('bottom', 'front', 'back') else rug(x, y, w, h) if f != 'top' and rug(x, y, w, h) else CLOTH[2 if y == 0 and f != 'top' else 1], grow=.4)
    body.box(8, 2, 8, 0, 9, 0, deco(flat(LEATHER, 3), top=lambda x, y, w, h: LEATHER[2 if 0 < y < h - 1 else 3]))
    body.box(8, 2, 2, 0, 11, -3, flat(LEATHER, 5))
    body.box(4, 2, 1, 0, 11, 3.5, flat(LEATHER, 5))
    body.box(10, 10, 2, 0, -1, 2, lambda f, x, y, w, h: LEATHER[1] if f in ('left', 'right', 'bottom') else None, grow=.5)
    head.box(6, 6, 9, 0, -1, 2, lambda f, x, y, w, h: LEATHER[2] if f in ('left', 'right') and ((x if f == 'left' else w - 1 - x) in (1,) or y == 4 and (x if f == 'left' else w - 1 - x) < 8) or f in ('top', 'bottom') and (h - 1 - y) == 1 else None, grow=.25)
    m.pack()
    return m


# ---------- Orca: hohe Rückenflosse, weißer Augenfleck, grauer Sattel ----------
def orca():
    m = Model('orca', 128)

    def dark(face, x, y, w, h):
        t = rnd(x // 3, y // 2, 4 + len(face))
        return BLACK[{'top': 3, 'bottom': 0}.get(face, 2) - (t < .2)] if face != 'top' or t > .2 else BLACK[2]
    body = m.part('body', None, (0, 10, 0))

    def side(x, y, w, h):
        # Weißer Bauch, der hinten in einer Zunge die Flanke hinaufläuft.
        up = 3 if x < 8 else 2 if x < 14 else 3 + (x - 14) if x < 19 else 7 - (x - 19) if x < 25 else 1
        return WHITE[2 if y < h - 1 else 1] if y >= h - up else GREY[1 + (y == 0)] if 17 <= x <= 24 and y < 2 + (x < 22) else None
    body.box(16, 14, 28, 0, -8, 0, deco(dark, side=side, bottom=lambda x, y, w, h: WHITE[2 if 2 < x < w - 3 else 1], top=lambda x, y, w, h: GREY[1 + (rnd(x // 2, y // 2, 3) > .4)] if 3 <= h - 1 - y - 14 <= 10 and 3 < x < w - 4 else None))
    head = m.part('head', body, (0, -1.5, 13.5))

    def cheek(x, y, w, h):
        b = w - 1 - x
        if (y == 3 and 0 <= b <= 3) or (y == 4 and 0 <= b <= 5) or (y == 5 and 2 <= b <= 5):
            return WHITE[3 if y < 5 else 2]
        if b == 7 and y == 6:
            return '#5f7d92'
        if b == 7 and y == 7:
            return EYE
        if y == 8 and x < 8:
            return BLACK[0]
        if y >= 9 - (b < 2):
            return WHITE[2 if y < h - 1 else 1]
        return None
    head.box(14, 12, 12, 0, -5.5, 5.5, deco(dark, side=cheek, bottom=lambda x, y, w, h: WHITE[2], front=lambda x, y, w, h: WHITE[1] if y >= 9 else BLACK[0] if y == 8 else None))
    head.box(10, 8, 4, 0, -4.8, 13, deco(dark, side=lambda x, y, w, h: WHITE[2] if y >= 5 else BLACK[0] if y == 4 else None, front=lambda x, y, w, h: WHITE[2] if y >= 5 else BLACK[0] if y == 4 else None, bottom=lambda x, y, w, h: WHITE[2]))
    fin = m.part('fin', body, (0, 5.5, -1), (-.32, 0, 0))
    # Rückenflosse: hinten geschwungen, oben schmal.
    fin.box(1, 17, 10, 0, 0, -2, lambda f, x, y, w, h: BLACK[2 if f != 'back' else 0] if f in ('top', 'front', 'back') and (f != 'top' or h - 1 - y < 3) and (f != 'back' or y > 14) else
            BLACK[3 if (x if f == 'left' else w - 1 - x) == 0 else 2] if f in ('left', 'right') and (x if f == 'left' else w - 1 - x) < 3 + y * .45 + (y > 14) else None)
    for n, s in (('flipper_r', -1), ('flipper_l', 1)):
        m.part(n, body, (7.5 * s, -5.5, 8), (0, .35 * s, -.45 * s)).box(12, 2, 8, 6 * s, -1, -1, lambda f, x, y, w, h, s=s: BLACK[2 if f == 'top' else 1])
    tail = m.part('tail', body, (0, -.5, -13))
    tail.box(11, 10, 14, 0, -5, -6.5, deco(dark, side=lambda x, y, w, h: WHITE[1 + (x < 6)] if y >= h - 2 and x < 9 else None, bottom=lambda x, y, w, h: WHITE[1] if h - 1 - y > -1 and 2 < x < w - 3 else None))
    stem = m.part('stem', tail, (0, 0, -13))
    stem.box(6, 6, 11, 0, -3, -5, dark)
    fluke = m.part('fluke', stem, (0, 0, -9))

    def blade(f, x, y, w, h):
        if f not in ('top', 'bottom'):
            return None
        d = abs(x - (w - 1) / 2)
        front_edge = h - 1 - d * .42
        rear_edge = 2.2 - min(d, 3) * .7 + max(0, d - 9) * .3
        if y > front_edge or y < rear_edge:
            return None
        return WHITE[1] if f == 'bottom' and 3 < d < 10 else BLACK[2 if f == 'top' else 1]
    fluke.box(26, 0, 10, 0, 0, -3, blade)
    m.pack()
    return m


# ---------- Troll: Berg aus Stein, Moos auf Kopf und Schultern, lange Arme, Hauer ----------
def troll():
    m = Model('troll', 160)

    def rock(seed, moss=0):
        """Große, unregelmäßige Platten mit hellen Oberkanten; oben läuft Moos in Zacken herunter."""
        def pick(face, x, y, w, h):
            if face == 'top':
                t = rnd(x // 3, y // 3, seed)
                return MOSS[1 + (t > .3) + (t > .8)] if moss else TROLL[4 if t > .4 else 3]
            if face == 'bottom':
                return TROLL[0 if rnd(x // 3, y // 3, seed) < .4 else 1]
            hang = moss + (rnd(x // 2, 0, seed + 9) * 4 if moss else 0)
            if y < hang:
                return MOSS[0 if y >= hang - 1 else 2 if rnd(x // 2, y // 2, seed) > .35 else 1]
            # Riss: läuft gezackt ein Stück nach unten, rechts daneben fällt Licht auf die Kante.
            k = seed * 7 + len(face)
            crack = int(w * (.25 + .5 * rnd(k, 1, 2))) + (y // 3) % 2 + (y // 7)
            if w > 8 and h * .25 < y < h * .75 and x in (crack, crack + 1):
                return TROLL[0 if x == crack else 4]
            t = (rnd((x + (y // 4) * 2) // 5, y // 4, seed) * 2 + rnd((x + 2) // 3, (y + 1) // 3, seed + 3)) / 3
            shade = 1 if t < .27 else 2 if t < .58 else 3
            if y == hang // 1 and not moss:
                shade = min(4, shade + 1)
            return TROLL[max(1, shade - (y >= h - 2))]
        return pick
    hips = m.part('hips', None, (0, 14, 0))

    def pelt(face, x, y, w, h):
        if face in ('top', 'bottom'):
            return HIDE[0]
        if y >= h - 3 + int(rnd(x // 2, 1, 3) * 3):
            return None
        return HIDE[0] if y == 0 else HIDE[1 + (rnd(x // 2, y // 3, 4) > .5)]
    hips.box(24, 9, 16, 0, -5, 0, pelt)
    torso = m.part('torso', hips, (0, 1, 0), (.16, 0, 0))
    torso.box(26, 25, 17, 0, 0, 0, deco(rock(2, 3), front=lambda x, y, w, h: TROLL[4 if rnd(x // 3, y // 3, 5) > .45 else 3] if 7 < x < w - 8 and 10 < y < h - 2 else None))
    # Felsbrocken und Moos auf dem Buckel: Eingerollt sieht man vor allem sie.
    torso.box(13, 8, 9, -5, 20, -8, rock(12, 3), rot=(.1, .3, .15))
    torso.box(10, 9, 8, 6, 12, -10, rock(13, 2), rot=(-.2, -.2, -.1))
    torso.box(9, 6, 7, -5, 5, -10, rock(14, 1), rot=(.2, .1, .2))
    head = m.part('head', torso, (0, 23, 9), (-.12, 0, 0))

    def face(x, y, w, h):
        eye = y in (6, 7)
        if eye and x in (3, 4, 14, 15):
            return '#ffe27a' if y == 6 else '#e9a83a'
        if eye and x in (2, 5, 13, 16) or y == 5 and (1 < x < 6 or 12 < x < 17):
            return TROLL[0]
        if y == 4 and (1 < x < 6 or 12 < x < 17):
            return TROLL[4]
        if y == 12 and 2 < x < 16:
            return '#23211d'
        if y == 13 and 3 < x < 15:
            return TROLL[1]
        return None
    head.box(19, 15, 13, 0, -8, 6, deco(rock(6, 0), front=face))
    head.box(20, 4, 14, 0, 6, 5.6, rock(7, 3))
    head.box(5, 6, 5, 0, -4.5, 14, deco(rock(8), front=lambda x, y, w, h: TROLL[4] if y < 2 else TROLL[1] if y == h - 1 else TROLL[3]))
    for n, s in (('r', -1), ('l', 1)):
        m.part('tusk_' + n, head, (5.5 * s, -7.5, 13), (0, 0, -.12 * s)).box(2, 4, 2, 0, 0, 0, lambda f, x, y, w, h: TUSK[2 if y < 2 else 1 if y < 4 else 0], uv='tusk')
        m.part('ear_' + n, head, (9.5 * s, 0, 5), (0, -.4 * s, .3 * s)).box(7, 5, 2, 3.5 * s, -2.5, 0, deco(flat(TROLL, 4), front=lambda x, y, w, h: TROLL[1] if 0 < y < h - 1 and 0 < x < w - 1 else None), uv='ear')
        arm = m.part('arm_' + n, torso, (17.5 * s, 21, 0), (-.16, 0, .16 * s))
        arm.box(10, 18, 11, 0, -14, 0, rock(20, 3), uv='arm')
        fore = m.part('fore_' + n, arm, (0, -14, 0), (-.3, 0, 0))
        fore.box(9, 13, 10, 0, -13, 0, rock(21), uv='fore')

        def knuckles(x, y, w, h):
            return TROLL[1] if x % 4 == 3 and y > 1 else None
        fore.box(12, 9, 13, 0, -20, .8, deco(rock(22), front=knuckles), uv='fist')
        leg = m.part('leg_' + n, None, (7 * s, 14, 0))
        leg.box(10, 14, 11, 0, -14, 0, deco(rock(23), front=lambda x, y, w, h: TROLL[4] if y > h - 3 and x % 4 != 3 else TROLL[0] if y > h - 3 else None), uv='leg')
    m.pack()
    return m


def petrify(pick):
    """Dieselbe Haut als grauer Stein: Augen ohne Glut, Moos verblasst."""
    table = {rgb(a): b for src, dst in ((TROLL, STONE), (MOSS, MOSS_OLD), (HIDE, STONE[1:4]), (TUSK, STONE[2:])) for a, b in zip(src, dst)}
    table.update({rgb('#ffe27a'): STONE[1], rgb('#e9a83a'): STONE[0], rgb('#23211d'): '#39393a'})

    def out(face, x, y, w, h):
        c = pick(face, x, y, w, h)
        return table.get(rgb(c), c) if c else None
    return out


def only_eyes(pick):
    def out(face, x, y, w, h):
        c = pick(face, x, y, w, h)
        return c if c in ('#ffe27a', '#e9a83a') else None
    return out


# ---------- Langboot: Klinkerrumpf, Drachenkopf mit rotem Kamm, Schilde, sechs Ruder, gestreiftes Segel ----------
def longship():
    m = Model('longship', 256)

    def strakes(seed, shade=0):
        """Planken längs, jede überlappt die nächste: helle Oberkante, dunkle Fuge, ab und zu ein Niet."""
        def pick(face, x, y, w, h):
            if face == 'top':
                return WOOD[3]
            if face == 'bottom':
                return WOOD[0]
            k = y % 4
            if k == 3:
                return WOOD[0]
            if k == 1 and (x + (y // 4) * 5 + seed) % 12 == 5:
                return IRON[1]
            return WOOD[(3 if k == 0 else 2) - (rnd((x + (y // 4) * 7) // 9, y // 4, seed) < .35)]
        return pick

    def deck(face, x, y, w, h):
        if face != 'top':
            return PLANK[0]
        if x % 5 == 4:
            return PLANK[0]
        if (y + (x // 5) * 7) % 19 == 0:
            return PLANK[1]
        return PLANK[3 if rnd(x // 5, (y + (x // 5) * 7) // 19, 3) > .5 else 2]
    hull = m.part('hull', None, (0, 0, 0))
    hull.box(20, 3, 56, 0, 2, 0, strakes(1))
    hull.box(26, 2, 58, 0, 8, 0, deck)
    for n, s in (('side_r', -1), ('side_l', 1)):
        p = m.part(n, hull, (13.5 * s, 3, 0), (0, 0, -.08 * s))
        p.box(2, 13, 52, 0, 0, 0, strakes(2), uv='side')
    # Bug und Heck laufen spitz zu.
    for n, z in (('bow', 1), ('stern', -1)):
        for t, s in (('r', -1), ('l', 1)):
            p = m.part(f'{n}_{t}', hull, (13.3 * s, 3, 25.5 * z), (0, -.52 * s * z, -.05 * s))
            p.box(2, 14, 25, 0, 0, 12 * z, strakes(3), uv='end')
        hull.box(15, 2, 12, 0, 8, 34 * z, deck, uv='enddeck')
        hull.box(8, 2, 6, 0, 8, 42 * z, deck, uv='enddeck2')

    def beam(face, x, y, w, h):
        return WOOD[3 if face == 'top' or x == 0 else 1 if x == w - 1 else 2]
    prow = m.part('prow', hull, (0, 4, 46), (.35, 0, 0))
    prow.box(4, 16, 5, 0, 0, 0, beam)
    neck = m.part('prow_neck', prow, (0, 15, 0), (-.3, 0, 0))
    neck.box(4, 14, 4, 0, 0, 0, deco(beam, front=lambda x, y, w, h: '#c99b4a' if y % 4 == 1 else None))
    crest = lambda f, x, y, w, h: ('#d8453a' if (x if f == 'left' else w - 1 - x) > w - 3 else '#a92a28') if f in ('left', 'right') and (y % 4 != 3 or (x if f == 'left' else w - 1 - x) < 2) else None
    neck.box(0, 14, 4, 0, 1, -4, crest)
    dragon = m.part('dragon', neck, (0, 14, 0), (-.05, 0, 0))

    def snout(x, y, w, h):
        if y == 1 and x in (6, 7):
            return '#ffd553' if x == 6 else EYE
        if y == 4 and x < 6:
            return '#7d1f22'
        if y == 5 and x < 6:
            return TUSK[2] if x % 2 else '#7d1f22'
        return '#c99b4a' if y == 0 and x > 4 else None
    dragon.box(6, 7, 11, 0, -1, 3, deco(beam, side=snout, front=lambda x, y, w, h: DARK[0] if y == 2 and x in (1, 4) else '#7d1f22' if y == 4 else None))
    dragon.box(0, 5, 9, 0, 6, 0, lambda f, x, y, w, h: ('#d8453a' if y < 2 else '#a92a28') if f in ('left', 'right') and (x + y) % 3 else None)
    for s in (-1, 1):
        m.part('horn_r' if s < 0 else 'horn_l', dragon, (2.4 * s, 5, -1), (-.7, 0, -.3 * s)).box(1, 6, 1, 0, 0, 0, lambda f, x, y, w, h: TUSK[2 if y < 3 else 1], uv='horn')
    back = m.part('post', hull, (0, 4, -46), (-.4, 0, 0))
    back.box(4, 18, 4, 0, 0, 0, beam)
    curl = m.part('post_tail', back, (0, 17, 0), (.75, 0, 0))
    curl.box(3, 9, 3, 0, 0, 0, beam)
    m.part('post_curl', curl, (0, 8, 0), (1.1, 0, 0)).box(3, 6, 3, 0, 0, 0, deco(beam, top=lambda x, y, w, h: '#c99b4a'))
    # Bänke, Ruderstange, Mast mit Rahe.
    for i, z in enumerate((-10.5, 10.5)):
        hull.box(25, 2, 5, 0, 11, z, lambda f, x, y, w, h: PLANK[3 if f == 'top' and y == 0 else 2 if f == 'top' else 1], uv='bench')
    hull.box(12, 2, 5, 0, 11, 26, lambda f, x, y, w, h: PLANK[2 if f == 'top' else 1])
    hull.box(12, 4, 5, 0, 10, -28, lambda f, x, y, w, h: PLANK[2 if f == 'top' else 1])
    mast = m.part('mast', hull, (0, 9, 0))
    mast.box(4, 69, 4, 0, 0, 0, lambda f, x, y, w, h: WOOD[3 if x == 0 else 1 if x == w - 1 else 2] if f != 'top' else WOOD[3])
    mast.box(6, 4, 6, 0, 0, 0, flat(WOOD, 3))
    yard = m.part('yard', mast, (0, 62, 2.8))
    yard.box(50, 3, 3, 0, 0, 0, lambda f, x, y, w, h: LEATHER[3] if x % 12 == 5 else WOOD[3 if y == 0 or f == 'top' else 1 if y == 2 else 2])
    flag = m.part('flag', mast, (0, 65, -2))
    flag.box(0, 5, 10, 0, -1, -5, lambda f, x, y, w, h: CLOTH[1 + (y < 2)] if f in ('left', 'right') and ((x if f == 'left' else w - 1 - x) < 7 + abs(y - 2)) else None)
    for s in (-1, 1):
        t = 'r' if s < 0 else 'l'
        for i, z in enumerate((-17, 0, 17)):
            # Rund und bemalt, mit Eisenbuckel; abwechselnd blau und gelb.
            for j, (dz, pair) in enumerate(((-4.2, ('#2f5f9e', '#e8c14a')), (4.2, ('#e8c14a', '#2f5f9e')))):
                def shield(f, x, y, w, h, pair=pair):
                    if f not in ('left', 'right'):
                        return None
                    dx, dy = x - 3.5, y - 3.5
                    r = dx * dx + dy * dy
                    if r > 17:
                        return None
                    if r > 10:
                        return IRON[1 + (dx + dy < 0)]
                    return IRON[2] if r < 1 else pair[(dx < 0) != (dy < 0)]
                m.part(f'shield_{t}{i}{j}', hull, (15.3 * s, 8.5, z + dz), (0, 0, -.12 * s)).box(1, 8, 8, 0, 0, 0, shield, uv='shield%d' % j)
            oar = m.part(f'oar_{t}{i}', hull, (13 * s, 14.5, z), (0, 0, 0))
            oar.box(34, 1, 1, 11 * s, 0, 0, lambda f, x, y, w, h: PLANK[3 if f == 'top' else 2], uv='oar')
            oar.box(9, 1, 4, 32 * s, 0, 0, lambda f, x, y, w, h: PLANK[3 if f == 'top' and y < 2 else 1 if f == 'bottom' else 2], uv='blade')
    # Steuerruder hinten rechts.
    rudder = m.part('rudder', hull, (-10.5, 14, -36), (0, .5, 0))
    rudder.box(2, 22, 2, 0, -14, 0, beam)
    rudder.box(1, 9, 6, 0, -15, -1.5, lambda f, x, y, w, h: PLANK[2 if y % 4 else 0])
    m.pack()
    return m


STRIPES = 7


def sail(tint):
    """Segel aus vier Bahnen, die sich im Wind wölben. tint: nur die farbigen Streifen in Grautönen, das Spiel färbt sie."""
    def make(name):
        m = Model(name, 128)
        top, bend = None, (.32, .12, -.2, -.34)
        for i, h in enumerate((9, 9, 9, 9)):
            top = m.part('sail%d' % i, top, (0, 0, 0) if i == 0 else (0, -9, 0), (-bend[i] if i == 0 else bend[i - 1] - bend[i], 0, 0))

            def cloth(f, x, y, w, h, i=i):
                if f not in ('front', 'back'):
                    return None
                a = x if f == 'front' else w - 1 - x
                stripe = (a * STRIPES // w) % 2 == 0
                seam = i < 3 and y == h - 1
                light = 2 - (rnd(a // 3, (y + i * 9) // 4, 3) < .22) - (seam or a in (0, w - 1))
                if stripe:
                    return TINT[max(0, light)] if tint else SAIL[max(0, light)]
                return None if tint else SAIL[max(0, light)]
            top.box(46, 9, 0, 0, -9, 0, cloth)
        m.pack()
        return m
    return make('longship_sail')


if __name__ == '__main__':
    deer, saddle, whale, ogre, ship, cloth, stripes = reindeer(), reindeer_saddle(), orca(), troll(), longship(), sail(False), sail(True)
    skins = {n: m.paint(n) for n, m in (('reindeer', deer), ('reindeer_saddle', saddle), ('orca', whale), ('troll', ogre), ('longship', ship), ('longship_sail', cloth), ('longship_sail_stripes', stripes))}
    stone = ogre.paint('troll_stone', petrify)
    ogre.paint('troll_eyes', only_eyes)
    deer.paint('reindeer_nose', lambda pick: (lambda f, x, y, w, h: pick(f, x, y, w, h) if pick(f, x, y, w, h) in ('#ff6a52', '#b3161c', '#e02a2a') else None))
    write([deer, saddle, whale, ogre, ship, cloth], 'fjord', 'FjordMeshes', 'Fjord-Figuren', 'fjord-mobs.py')
    if len(sys.argv) > 1:
        o = sys.argv[1] + '/'
        preview([deer], o + 'reindeer.png', yaw=-40, pitch=15, scale=11, skins=[skins['reindeer']], size=(520, 460), ground=.2)
        preview([deer, saddle], o + 'reindeer_2.png', yaw=-80, pitch=12, scale=11, skins=[skins['reindeer'], skins['reindeer_saddle']], size=(520, 460), ground=.2)
        preview([whale], o + 'orca.png', yaw=-55, pitch=20, scale=7, skins=[skins['orca']], size=(520, 460), ground=.3)
        preview([whale], o + 'orca_2.png', yaw=-90, pitch=5, scale=7, skins=[skins['orca']], size=(520, 460), ground=.3)
        preview([ogre], o + 'troll.png', yaw=-30, pitch=12, scale=8, skins=[skins['troll']], size=(520, 460), ground=.08)
        preview([ogre], o + 'troll_2.png', yaw=150, pitch=12, scale=8, skins=[stone], size=(520, 460), ground=.08)
        preview([ship], o + 'ship.png', yaw=-50, pitch=22, scale=5, skins=[skins['longship']], size=(780, 460), ground=.2)
        preview([ogre], o + 'troll_3.png', yaw=0, pitch=5, scale=8, skins=[skins['troll']], size=(520, 460), ground=.08)
