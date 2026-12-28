"""Maulwurf, Glutkäfer und Wurzelspinne: Quader, Haut und Netz an einer Stelle. Schreibt textures/entity/* und RootMeshes.java.
Aufruf: python3 tools/roots-mobs.py [Ordner für Vorschaubilder]"""
import sys
from caravan_mesh import Model, preview, write
from PIL import Image
from storm_paint import draw, rgb, rnd, save

FUR = ['#28232d', '#332d39', '#403946', '#4d4654', '#5d5564']
PINK = ['#9c5355', '#c1706f', '#dd918b', '#efb3a9']
SHELL = ['#3c1a13', '#57281c', '#743827', '#944c33', '#b96a45']
GLOW = ['#a8461a', '#dd7424', '#ffa838', '#ffd873', '#fff3bd']
BARK = ['#2e211e', '#40302a', '#554038', '#6b5247', '#84685a']
MOSS = ['#3f5428', '#56702f', '#708c3c']
BELLY = ['#a3805f', '#c29d77', '#dcbc95']
FANG = ['#b39c7c', '#e2d0ae']
DARK = '#0b090d'


# ---------- Maulwurf: samtige Walze ohne Hals, rosa Rüssel, riesige Schaufelhände ----------
def velvet(face, x, y, w, h):
    # Kurzes Fell: nur ein paar weiche Striche, oben heller.
    k = {'top': 3, 'bottom': 1}.get(face, 3 if y == 0 else 2 if y < h - 1 else 1)
    if rnd(x, y // 2, len(face) + w) < .14:
        k -= 1
    elif face == 'top' and rnd(x, y // 2, 40) > .86:
        k += 1
    return FUR[max(0, k)]


def paw(face, x, y, w, h):
    # Handfläche mit fünf kurzen Krallen am Ende.
    if face in ('front', 'back') and y == h - 1:
        return FANG[1 if x % 2 == 0 else 0]
    if face == 'bottom':
        return FANG[0]
    return PINK[3 if face == 'top' or y == 0 else 2 if y == 1 else 1]


def mole():
    m = Model('mole', 64)
    body = m.part('body', None, (0, 3.6, 0))
    body.box(8, 6, 9, 0, -3, -1.5, velvet)
    rump = m.part('rump', body, (0, 0, -6))
    rump.box(6, 5, 2, 0, -2.8, -1, velvet)
    m.part('tail', rump, (0, 0, -1.6), (.5, 0, 0)).box(1, 1, 3, 0, -.5, -1.5, lambda f, x, y, w, h: PINK[2 if f == 'top' else 1])
    head = m.part('head', body, (0, -.4, 3))

    def face_(face, x, y, w, h):
        # Winzige Augen, fast im Fell versteckt, mit hellem Rand.
        if face == 'front':
            if y == 1 and x in (1, 4):
                return DARK
            if y == 1 and x in (0, 5) or y == 0 and x in (1, 4):
                return FUR[4]
        return velvet(face, x, y, w, h)
    head.box(6, 5, 4, 0, -2.6, 2, face_)
    snout = m.part('snout', head, (0, -.8, 4))
    snout.box(3, 3, 2, 0, -1.4, 1, lambda f, x, y, w, h: FUR[4 if f == 'top' else 1 if f == 'bottom' else 3])
    tip = m.part('tip', snout, (0, 0, 2))

    def nose(face, x, y, w, h):
        if face == 'front':
            return '#5c2a2d' if y == 1 and x in (0, 2) else PINK[3 if y == 0 else 2]
        return PINK[{'top': 3, 'bottom': 0}.get(face, 1)]
    tip.box(3, 2, 1, 0, -1, .5, nose)
    # Tasthaare als flache Ebene.
    tip.box(9, 3, 0, 0, -1.5, .2, lambda f, x, y, w, h: FUR[4] if f in ('front', 'back') and (x if f == 'front' else w - 1 - x, y) in ((0, 0), (1, 1), (2, 1), (6, 1), (7, 1), (8, 0), (0, 2), (8, 2)) else None)
    for n, s in (('r', -1), ('l', 1)):
        hand = m.part('hand_' + n, body, (4 * s, -1.2, 1.6), (0, 0, .35 * s))
        hand.box(2, 2, 2, .6 * s, -1, 0, velvet, uv='wrist')
        # Handflächen zeigen nach hinten, wie beim Graben.
        hand.box(5, 4, 1, 3.2 * s, -2.4, .4, paw, uv='paw')
        foot = m.part('foot_' + n, None, (2.4 * s, 1, -4))
        foot.box(2, 1, 4, .4 * s, -1, .8, lambda f, x, y, w, h: PINK[3 if f == 'top' and y < 3 else 2 if f == 'top' else 1], uv='foot')
    m.pack()
    return m


# ---------- Glutkäfer: roter Panzer, unter dem der Hinterleib glüht ----------
def beetle():
    m = Model('ember_beetle', 32)
    body = m.part('body', None, (0, 2.6, 0))
    body.box(3, 2, 3, 0, -1, 1, lambda f, x, y, w, h: SHELL[{'top': 3 if x != 1 else 2, 'bottom': 0}.get(f, 1)])

    def ember(face, x, y, w, h):
        if face == 'top':
            return GLOW[2 if y % 2 else 3]
        if face == 'back':
            return GLOW[4 if 0 < x < w - 1 and y == 1 else 3]
        return GLOW[4 if face == 'bottom' and x in (1, 2) else 3 if y < 2 else 2]
    m.part('ember', body, (0, 0, -.5)).box(4, 3, 4, 0, -1.6, -2, ember)
    head = m.part('head', body, (0, .1, 2.5))
    head.box(3, 2, 2, 0, -1.1, 1, lambda f, x, y, w, h: '#fff3e0' if f == 'front' and y == 0 and x != 1 else DARK if f in ('left', 'right') and y == 0 and (x == 0) == (f == 'left') else SHELL[{'top': 2, 'bottom': 0}.get(f, 1)])
    head.box(5, 3, 0, 0, .8, 1.6, lambda f, x, y, w, h: SHELL[1] if f in ('front', 'back') and (x, y) in ((1, 2), (1, 1), (0, 0), (3, 2), (3, 1), (4, 0)) else None)
    for n, s in (('r', -1), ('l', 1)):
        def shell(face, x, y, w, h, s=s):
            if face == 'top':
                return SHELL[4 if (x, y) in ((0, 1), (1, 3)) else 3 if (x == (0 if s < 0 else w - 1)) else 2]
            return SHELL[1 if face != 'bottom' else 0]
        m.part('shell_' + n, body, (.1 * s, 1.5, -.4)).box(2.4, 1, 5, 1.2 * s, -.6, -2.2, shell)
        m.part('wing_' + n, body, (.3 * s, 1.2, -.4)).box(6, 0, 3, 3 * s, 0, -.6, lambda f, x, y, w, h: ('#ffe6b4b0' if (x + y) % 3 else '#ffffffc8') if f in ('top', 'bottom') and not (y in (0, 2) and x in (0, w - 1)) else None, uv='wing')
        m.part('legs_' + n, body, (1.5 * s, -.8, 1)).box(2, 2, 5, 1 * s, -1.8, -1.5, lambda f, x, y, w, h: SHELL[0] if f in ('left', 'right') and x % 2 == 0 else None, uv='legs')
    m.pack()
    return m


# ---------- Wurzelspinne: ein Wurzelknoten mit acht Wurzelbeinen. Eingeklappt nicht vom Holz zu unterscheiden ----------
def knot(seed, moss=False):
    def pick(face, x, y, w, h):
        # Rinde wie am Wurzelholz: gewundene Längsrillen.
        u = (x + int(round(1.2 * ((y + seed) % 8 - 4) / 3))) % 5
        k = {0: 3, 1: 2, 2: 2, 3: 1, 4: 0}[u] + (face == 'top') - (face == 'bottom')
        if u == 0 and (y + seed) % 8 < 3:
            k += 1
        if moss and face == 'top' and rnd(x // 2, y // 2, seed) > .45:
            return MOSS[1 + (rnd(x, y, 3) > .5)]
        if moss and face not in ('top', 'bottom') and y < 1 + rnd(x, 1, seed) * 2.4:
            return MOSS[0 if y else 1]
        return BARK[max(0, min(4, k))]
    return pick


def spider(hidden=False):
    """hidden: auf der Lauer sind Bauch, Augen und Fänge so braun wie die Rinde."""
    m = Model('root_spider', 64)
    body = m.part('body', None, (0, 7, 0))
    hump = m.part('hump', body, (0, 1, -1))
    knotty = knot(2, True)

    def under(face, x, y, w, h):
        # Der weiche Bauch: hell und ungeschützt, zu sehen, wenn sie feststeckt.
        if not hidden and face == 'bottom' and 0 < x < w - 1 and 0 < y < h - 1:
            return BELLY[1 + (rnd(x // 2, y // 2, 6) > .5) - (y % 3 == 0)]
        return knotty(face, x, y, w, h)
    hump.box(10, 7, 10, 0, -3, -4, under)
    hump.box(5, 3, 5, 1, 3, -4.5, knot(5, True))
    head = m.part('head', body, (0, 0, 3.5))

    def face_(face, x, y, w, h):
        if face == 'front' and not hidden:
            if (x, y) in EYES:
                return DARK
            if y == 0 or y == h - 1:
                return BARK[1]
        return knot(1)(face, x, y, w, h)
    head.box(7, 5, 5, 0, -2.6, 1.5, face_)
    for n, s in (('r', -1), ('l', 1)):
        m.part('fang_' + n, head, (1.7 * s, -2, 3.8)).box(1, 3, 1, 0, -3, 0, lambda f, x, y, w, h: BARK[1] if y == 0 or hidden else FANG[1 if f in ('front', 'left') else 0], uv='fang')
        for i, (z, yaw) in enumerate(((2.6, .75), (.8, .25), (-1.2, -.25), (-3.4, -.8))):
            # Vorn dreht nach vorn: die Hüfte trägt nur die Richtung, das Bein nur das Heben.
            hip = m.part(f'hip_{n}{i}', body, (3.4 * s, .4, z), (0, -yaw * s, 0))
            leg = m.part(f'leg_{n}{i}', hip, (0, 0, 0), (0, 0, 1.95 * s))
            leg.box(2, 8, 2, 0, -8, 0, knot(3), uv='leg')
            shin = m.part(f'shin_{n}{i}', leg, (0, -7.5, 0), (0, 0, -1.75 * s))
            shin.box(1.6, 7, 1.6, 0, -7, 0, knot(6), uv='shin')
            shin.box(1, 4.5, 1, 0, -11.5, 0, lambda f, x, y, w, h: BARK[2 if y < 2 else 1 if y < 4 else 0], uv='claw')
    m.pack()
    return m


EYES = {(1, 1): 2, (2, 1): 3, (4, 1): 3, (5, 1): 2, (1, 2): 1, (2, 2): 2, (4, 2): 2, (5, 2): 1, (0, 3): 1, (6, 3): 1}


def only(m, field, cells):
    img = Image.new('RGBA', (m.width, m.height))
    u, v = m.fields[field]['at']
    w, h, d = m.fields[field]['size']
    for (x, y), c in cells.items():
        img.putpixel((u + d + x, v + d + y), rgb(c))
    return img


if __name__ == '__main__':
    models = [mole(), beetle(), spider()]
    skins = [m.paint() for m in models]
    spider(True).paint('root_spider_hidden')
    save('entity/root_spider_eyes', only(models[2], 2, {p: GLOW[k] for p, k in EYES.items()}))
    # Nur der glühende Hinterleib.
    f = models[1].fields[1]
    (u, v), (w, h, d) = f['at'], f['size']
    ember = Image.new('RGBA', skins[1].size)
    ember.paste(skins[1].crop((u, v, u + 2 * (w + d), v + h + d)), (u, v))
    save('entity/ember_beetle_glow', ember)
    # Schatten der Wurzelspinne: rund, mit acht Beinen, in Pixeln statt weichem Verlauf.
    def shadow(x, y):
        dx, dy = x - 15.5, y - 15.5
        r = (dx * dx + dy * dy) ** .5
        if r < 7.5:
            return '#000000c0'
        import math
        a = math.atan2(dy, dx)
        near = min(abs((a - (k * math.pi / 4 + math.pi / 8) + math.pi) % (2 * math.pi) - math.pi) for k in range(8))
        return '#000000a0' if r < 15 and near * r < 1.3 else None
    draw('entity/root_spider_shadow', shadow, 32, 32)
    draw('entity/root_spider_thread', lambda x, y: ['#8f8a80', '#e9e4d8'][(x + y) % 3 > 0] if 6 <= x <= 9 else None)
    write(models, 'roots', 'RootMeshes', 'Wurzelhöhlen-Figuren', 'roots-mobs.py')
    if len(sys.argv) > 1:
        for m, s, z in zip(models, skins, (26, 40, 16)):
            for i, yaw in enumerate((-35, 140)):
                preview([m], f'{sys.argv[1]}/{m.name}_{i}.png', yaw=yaw, pitch=18, scale=z, skins=[s], size=(520, 420), ground=.2)
