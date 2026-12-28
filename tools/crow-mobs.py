"""Krähe, Vogelscheuche und Windspiele: Quader, Haut und Netz an einer Stelle. Schreibt textures/entity/* und CrowMeshes.java.
Aufruf: python3 tools/crow-mobs.py [Ordner für Vorschaubilder]"""
import sys
from caravan_mesh import Model, preview, write
from PIL import Image
from storm_paint import rgb, rnd, save

FEATHER = ['#0f1016', '#181a23', '#232632', '#313546', '#46506b']
GREY = ['#3a3d48', '#4b4f5c', '#5f6472', '#767c8b']
BEAK = ['#1c1b20', '#2f2d33', '#47444b', '#66626a']
STRAW = ['#7d5a1e', '#9f7629', '#c0963a', '#dbb550', '#f0d57c']
SACK = ['#6d5233', '#87683f', '#a5834f', '#bd9b63', '#d1b47c']
POLE = ['#3f2f21', '#54402c', '#6c5439', '#836948']
ROPE = ['#5a4022', '#7a5930', '#9a7440']
STITCH = '#2c1f15'
BAMBOO = ['#6b7a2c', '#8b9a3a', '#a9b64c', '#c8d068']
COPPER = ['#7d3f2a', '#a4553a', '#c86f4d', '#e58f69', '#f7b48c']
AMETHYST = ['#5a3a94', '#7a55b8', '#9d78d6', '#c3a2ee', '#ecd9ff']
EYE, SHINE = '#08080b', '#e8ecf5'


def plumage(seed, dark=False):
    """Rabenschwarz mit blauem Schimmer: Federn liegen in versetzten Reihen."""
    def pick(face, x, y, w, h):
        k = {'top': 2, 'bottom': 1}.get(face, 2) - dark
        if face == 'top':
            return FEATHER[3 if (x + (y // 2) % 2 * 2) % 4 == 0 and y % 2 == 0 else k]
        if face != 'bottom' and (x + (y // 2) % 2 * 2) % 4 == 0 and y % 2:
            k -= 1
        if face != 'bottom' and y == 0:
            k += 1
        return FEATHER[max(0, k)]
    return pick


def flat(pal, seed=1):
    def pick(face, x, y, w, h):
        k = {'top': len(pal) - 1, 'bottom': 0}.get(face, len(pal) - 2)
        return pal[max(0, k - (rnd(x, y // 2, seed) < .25))]
    return pick


# ---------- Krähe: kräftiger Schnabel, glatter Rücken, graue Brust ----------
def crow():
    m = Model('crow', 64)
    body = m.part('body', None, (0, 5, 0), (-.35, 0, 0))

    def breast(face, x, y, w, h):
        c = plumage(3)(face, x, y, w, h)
        if face == 'front':
            return GREY[2 if y < 2 else 1] if 0 < x < w - 1 or y < 2 else FEATHER[2]
        if face == 'bottom':
            return GREY[1 if y < 3 else 0] if y < 5 else FEATHER[1]
        return c
    body.box(4, 4, 7, 0, -2, 0, breast)
    head = m.part('head', body, (0, 1.6, 2.8), (.35, 0, 0))

    def face_(face, x, y, w, h):
        if face == 'right' or face == 'left':
            f = w - 1 - x if face == 'right' else x
            if y == 1 and f == 1:
                return EYE
            if y == 1 and f == 2 or y == 0 and f == 1:
                return GREY[1]
        if face == 'bottom':
            return GREY[0]
        return FEATHER[{'top': 3 if (x + y) % 3 == 0 else 2}.get(face, 2 if y < 2 else 1)]
    head.box(3, 3, 4, 0, 0, .6, face_)
    head.box(1, 1, 3, 0, 1, 4, flat(BEAK, 2))
    m.part('jaw', head, (0, 1, 2.6)).box(1, 1, 2, 0, -1, 1, lambda f, x, y, w, h: BEAK[0 if f == 'bottom' else 1])

    def fan(face, x, y, w, h):
        tip = h - 1 - y if face == 'top' else y
        if face in ('top', 'bottom'):
            if tip == 0 and x in (0, w - 1):
                return None
            return FEATHER[1 + (x % 2) + (face == 'top' and tip > 3)]
        return FEATHER[1]
    m.part('tail', body, (0, .8, -3)).box(5, 1, 6, 0, -.5, -3, lambda f, x, y, w, h: fan(f, x, y, w, h))

    for n, s in (('r', -1), ('l', 1)):
        def folded(face, x, y, w, h):
            if face in ('left', 'right'):
                back = x if face == 'right' else w - 1 - x
                if y == h - 1 and back > 5 or y == 0 and back < 1:
                    return None
                # Lange Schwungfedern hinten, Deckfedern vorn.
                if back < 4:
                    return FEATHER[1 if y % 2 else 2]
                return FEATHER[4 if (back + y) % 3 == 0 and y < 2 else 3 if y < 2 else 2]
            return FEATHER[3 if face == 'top' else 1]
        m.part('folded_' + n, body, (2 * s, 1.8, 2.5), (.08, 0, 0)).box(1, 3, 8, .5 * s, -3, -3.6, folded, uv='folded')

        # Ausgebreitet: ein Arm, dahinter die Hand mit gespreizten Fingerfedern.
        wing = m.part('wing_' + n, body, (1.8 * s, 1.6, 2))

        def arm(face, x, y, w, h, s=s):
            if face not in ('top', 'bottom'):
                return None
            front = h - 1 - y if face == 'top' else y
            return FEATHER[(3 if front < 2 else 2 if (x + front) % 3 else 1) - (face == 'bottom')]

        def hand(face, x, y, w, h, s=s):
            if face not in ('top', 'bottom'):
                return None
            front = h - 1 - y if face == 'top' else y
            out = x if s > 0 else w - 1 - x
            if front > 2 and out > 1 and (out % 2 == 0 and front > 6 - out // 2 or front > 7 - out // 2):
                return None
            if front < 1 and out > w - 2:
                return None
            return FEATHER[(3 if front < 1 else 1 + out % 2) - (face == 'bottom' and front > 0 and out % 2)]
        wing.box(6, 0, 7, 3 * s, 0, -1.5, arm)
        m.part('hand_' + n, wing, (6 * s, 0, 0)).box(7, 0, 7, 3.5 * s, 0, -1.5, hand)
        leg = m.part('leg_' + n, None, (1.1 * s, 3, -.3))
        leg.box(1, 3, 1, 0, -3, 0, lambda f, x, y, w, h: BEAK[2 if f in ('front', 'top') else 1], uv='leg')
        leg.box(3, 0, 3, 0, -2.95, .8, lambda f, x, y, w, h: None if f not in ('top', 'bottom') else BEAK[2] if x == 1 or (y == 2) == (f == 'top') and y != 1 and x != 1 else None, uv='foot')
    m.pack()
    return m


# ---------- Vogelscheuche: Sackkopf mit Nähten, Strohbündel, Querholz und Pfahl. Der Strohmann hat dasselbe Netz ----------
def straw(seed):
    def pick(face, x, y, w, h):
        k = 1 + int(rnd(x, (y + int(rnd(x, 7, seed) * 4)) // 5, seed) * 3.2)
        if face == 'top':
            k += 1
        elif face == 'bottom':
            k -= 1
        return STRAW[max(0, min(4, k))]
    return pick


def fringe(seed, solid):
    """Ausgefranster Rand: unten fehlen Halme."""
    base = straw(seed)

    def pick(face, x, y, w, h):
        if face in ('top', 'bottom'):
            return base(face, x, y, w, h) if face == 'top' else STRAW[0]
        return base(face, x, y, w, h) if y < solid + rnd(x, len(face), seed + 5) * (h - solid) else None
    return pick


def scarecrow():
    m = Model('scarecrow', 64)
    head = m.part('head', None, (0, 23, 0))
    m.part('hat', head)

    def sack(face, x, y, w, h):
        weave = (x // 2 + y) % 4 == 0
        c = SACK[{'top': 4, 'bottom': 0}.get(face, 3 if y < 4 else 2) - weave]
        if face == 'bottom':
            return SACK[0]
        if face == 'front':
            if y in (2, 3) and x in (1, 2, 5, 6):
                return '#120c09' if (x, y) not in ((1, 2), (6, 2)) else STITCH
            if (x, y) == (3, 4) or (x, y) == (4, 4):
                return SACK[1]
            if y == 6 and 1 <= x <= 6 or (x, y) in ((1, 5), (3, 5), (4, 7), (6, 5)):
                return STITCH
        if face == 'left' and 1 <= x <= 3 and 3 <= y <= 5:
            return '#8b4a3a' if (x + y) % 2 else '#a65c46'
        return SACK[1] if y == h - 1 else c
    head.box(8, 8, 8, 0, 0, 0, sack)
    # Strohhalme gucken oben heraus.
    for turn in (.785, -.785):
        m.part('tuft_%d' % (turn > 0), head, (0, 8, 0), (0, turn, 0)).box(7, 3, 0, 0, 0, 0, lambda f, x, y, w, h: STRAW[2 + (x + y) % 3] if f in ('front', 'back') and y >= 2 - rnd(x, 3, 8) * 3 and x % 2 == (y < 1) else None, uv='tuft')
    m.part('collar', head, (0, 0, 0)).box(9, 2, 9, 0, -1.6, 0, fringe(4, 1))

    body = m.part('body', None, (0, 24, 0))

    def bundle(face, x, y, w, h):
        if face not in ('top', 'bottom') and y in (3, 8):
            return ROPE[1 + (x % 2)]
        if face not in ('top', 'bottom') and y in (4, 9):
            return STRAW[0]
        return straw(9)(face, x, y, w, h)
    body.box(8, 12, 4, 0, -12, 0, bundle)
    body.box(9, 4, 5, 0, -14, 0, fringe(12, 1))

    for n, s in (('right_arm', -1), ('left_arm', 1)):
        arm = m.part(n, None, (5 * s, 22, 0))

        def sleeve(face, x, y, w, h):
            return ROPE[1 + x % 2] if face not in ('top', 'bottom') and y == 7 else straw(15)(face, x, y, w, h)
        arm.box(3, 9, 3, 1 * s, -7, 0, sleeve, uv='arm')
        arm.box(4, 4, 4, 1 * s, -10.5, 0, fringe(17, 1), uv='cuff')
        arm.box(1, 4, 1, 1 * s, -12.5, 0, flat(POLE, 3), uv='stick')
    m.part('right_leg', None, (-1.9, 12, 0)).box(2, 12, 2, 1.9, -12, 0, lambda f, x, y, w, h: POLE[{'top': 3, 'bottom': 0}.get(f, 1 + (rnd(x, y // 4, 4) > .5) + (x == 0))])
    m.part('left_leg', None, (1.9, 12, 0))
    m.pack()
    return m


# ---------- Windspiele: Schnur und Scheibe hängen fest, die Teile darunter schwingen ----------
def hanger(m, plate, size=6):
    top = m.part('top', None, (0, 0, 0))
    top.box(1, 3, 1, 0, 13, 0, lambda f, x, y, w, h: ROPE[2 if y % 2 else 1])
    top.box(size, 1, size, 0, 12, 0, plate)


def rod(m, i, x, z, w, length, pick, cord=1):
    p = m.part('tube%d' % i, None, (x, 12, z))
    p.box(1, cord, 1, 0, -cord, 0, lambda f, a, b, c, d: ROPE[1], uv='cord%d' % cord)
    p.box(w, length, w, 0, -cord - length, 0, pick)
    return p


def bamboo():
    m = Model('bamboo_wind_chime', 32)
    hanger(m, lambda f, x, y, w, h: POLE[3 if f == 'top' else 1 if f == 'bottom' else 2])

    def cane(seed):
        def pick(f, x, y, w, h):
            if f in ('top', 'bottom'):
                return BAMBOO[0]
            if (y + seed) % 4 == 3:
                return BAMBOO[0]
            return BAMBOO[3 if (y + seed) % 4 == 0 else 2 if x == 0 else 1]
        return pick
    for i, (x, z, l) in enumerate(((-2, -2, 7), (2, -2, 9), (2, 2, 6), (-2, 2, 8))):
        rod(m, i, x, z, 2, l, cane(i))
    m.pack()
    return m


def copper():
    m = Model('copper_wind_chime', 32)
    hanger(m, lambda f, x, y, w, h: COPPER[4 if f == 'top' and (x in (0, w - 1) or y in (0, h - 1)) else 3 if f == 'top' else 1 if f == 'bottom' else 2])
    pipe = lambda f, x, y, w, h: COPPER[4 if y == 0 or f == 'top' else 0 if y == h - 1 or f == 'bottom' else {'front': 3, 'right': 2, 'left': 2}.get(f, 1)]
    for i, (x, z, l) in enumerate(((-2.4, -1, 9), (-.6, -2.4, 7), (2, -1.6, 10), (2.2, 1.4, 6), (-1.2, 2.2, 8))):
        rod(m, i, x, z, 1, l, pipe)
    p = rod(m, 5, 0, .2, 2, 1, lambda f, x, y, w, h: COPPER[3 if f == 'top' else 1], 6)
    p.box(1, 2, 1, 0, -9, 0, pipe)
    m.pack()
    return m


def amethyst():
    m = Model('amethyst_wind_chime', 32)
    hanger(m, lambda f, x, y, w, h: POLE[3 if f == 'top' else 1 if f == 'bottom' else 2])
    shard = lambda f, x, y, w, h: AMETHYST[4 if (x + y) % 5 == 0 else 3 if f in ('front', 'top') else 1 if f in ('bottom', 'back') else 2]
    for i, (x, z, l, c) in enumerate(((-2, -1.6, 4, 2), (1.8, -2, 5, 1), (2, 1.8, 3, 4), (-1.6, 2, 4, 5))):
        p = rod(m, i, x, z, 2, l, shard, c)
        p.box(1, 2, 1, 0, -c - l - 2, 0, shard, uv='tip')
    m.pack()
    return m


if __name__ == '__main__':
    models = [crow(), scarecrow(), bamboo(), copper(), amethyst()]
    skins = [m.paint() for m in models]
    # Nur die Augen, sie leuchten beim wachen Strohmann.
    m = models[1]
    eyes = Image.new('RGBA', skins[1].size)
    u, v = m.fields[0]['at']
    for x, y, c in ((1, 2, '#ff9a2e'), (2, 2, '#ffd24a'), (1, 3, '#ff7a1a'), (2, 3, '#ff9a2e'), (5, 2, '#ffd24a'), (6, 2, '#ff9a2e'), (5, 3, '#ff9a2e'), (6, 3, '#ff7a1a')):
        eyes.putpixel((u + 8 + x, v + 8 + y), rgb(c))
    save('entity/strawman_eyes', eyes)
    write(models, 'crow', 'CrowMeshes', 'Krähenfelder-Figuren', 'crow-mobs.py')
    if len(sys.argv) > 1:
        for m, s, z in zip(models, skins, (26, 11, 22, 22, 22)):
            for i, yaw in enumerate((-35, 140)):
                preview([m], f'{sys.argv[1]}/{m.name}_{i}.png', yaw=yaw, pitch=18, scale=z, skins=[s], size=(520, 420), ground=.12)
