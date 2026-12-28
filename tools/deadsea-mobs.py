"""Formen und Texturen der Tiere, Gegner und des Leviathans. Aufruf: python3 tools/deadsea-mobs.py
Jede Figur ist hier einmal beschrieben. Das Skript packt die Quader auf die Textur, malt sie und schreibt die passenden
Modelldaten nach DeadSeaLayers.java. Bewegt werden die Teile in DeadSeaModels.java und LeviathanModel.java.
Koordinaten: x zur Seite, y nach oben, z nach vorn, 1 = ein Pixel. Quader: Mitte in x und z, Unterkante in y."""
import math
from storm_paint import *

JAVA = os.path.join(ROOT, '..', '..', 'client', 'java', 'de', 'derpvpclient', 'lostchapters', 'client', 'deadsea', 'DeadSeaLayers.java')
P = {
    'salt': ['#b9a294', '#d3bfae', '#e8d6c6', '#f4e8db', '#fdf6ee'], 'saltD': ['#9a8178', '#af968a', '#c4ab9d', '#d6c0b1'],
    'bone': ['#a3926f', '#bfae8a', '#d5c6a3', '#e6dabb', '#f3ead2'], 'boneD': ['#6a5d49', '#81725a', '#988870', '#ad9d84'],
    'pink': ['#a9678a', '#c485a2', '#dba5ba', '#edc6d2', '#fbe6ea'], 'hole': ['#1a1114', '#211619', '#2a1c20'],
    'brine': ['#1c8a86', '#2aa99c', '#45c6b4', '#77e2d0'], 'core': ['#8df3e0', '#c4fff0', '#effffa'],
    'ray': ['#6d4237', '#865343', '#9b6552', '#b07a64', '#c4927a'], 'rayL': ['#c9a98b', '#dabfa2', '#e9d3b8', '#f5e6d0'],
    'shell': ['#7a4636', '#9e6247', '#bd7f56', '#d6a071', '#ecc79a'], 'shellL': ['#c39a70', '#d8b388', '#e9cba3', '#f6e2c0'],
    'flesh': ['#b98a94', '#cda3a8', '#dfbcba', '#eed5cd'], 'tentacle': ['#8c5f80', '#a67798', '#bd90ad'],
    'pig': ['#a57a63', '#bb8f76', '#cda489', '#dcb89d', '#e9ccb3'], 'leather': ['#432a1f', '#573827', '#6a4631', '#7d553c'],
    'gold': ['#a8691a', '#cf9126', '#efb93a', '#ffdc6a'], 'moray': ['#38253f', '#4a3253', '#5e4268', '#74547e', '#8b6a94'],
    'reef': ['#75624f', '#8f7a62', '#a69076', '#bba689', '#cdbb9f'], 'tooth': ['#cfc2a4', '#e9dfc6', '#fbf5e4'], 'gum': ['#7a3048', '#9a4059', '#b5566c'],
}
DARK, WHITE = '#1d1216', '#f7f3ea'


class Paint:
    """Farbskala und Muster je Seite; glow-Flecken kommen zusätzlich auf die leuchtende Textur."""

    def __init__(self, pal, glow=None, **deco):
        self.pal, self.deco, self.glow = pal, deco, glow or {}
        self.key = (pal, repr(deco), repr(glow))


def paint(p):
    return p if isinstance(p, Paint) else Paint(p)


class Figure:
    def __init__(self, name, width):
        self.name, self.width, self.parts, self.cubes, self.uv = name, width, [], [], {}

    def part(self, name, parent=None, at=(0, 0, 0), rot=(0, 0, 0)):
        self.parts.append([name, parent, at, rot, []])
        return name

    def box(self, part, w, h, d, x, y, z, p, rot=None):
        """Quader an einem Teil; mit rot bekommt er ein eigenes Teil, das sich um seine Mitte dreht."""
        if rot:
            part = self.part('%s_%d' % (part, len(self.parts)), part, (x, y + h / 2, z), rot)
            x, y, z = 0, -h / 2, 0
        c = (w, h, d, x, y, z, paint(p))
        next(q for q in self.parts if q[0] == part)[4].append(c)
        self.cubes.append(c)

    def crystals(self, part, x, y, z, n, s, seed, spread=6):
        for i in range(n):
            r = [rnd(i, k, seed) for k in range(6)]
            w = max(2, round((3 + r[0] * 3) * s))
            self.box(part, w, max(3, round((6 + r[1] * 13) * s)), w, x + (r[2] - .5) * spread * 2 * s, y - 2, z + (r[3] - .5) * spread * 2 * s,
                     'pink' if i % 3 == 0 else 'salt', (round((r[4] - .5) * .8, 2), 0, round((r[5] - .5) * .8, 2)))

    def pack(self):
        kinds = sorted({(w, h, d, p.key): (w, h, d, p) for w, h, d, *_, p in self.cubes}.items(), key=lambda k: (-(k[1][1] + k[1][2]), -k[1][0], str(k[0])))
        rows, height = [], 0
        for key, (w, h, d, p) in kinds:
            fw, fh = 2 * (w + d), h + d
            for r in rows:
                if r[0] + fw <= self.width and fh <= r[2]:
                    break
            else:
                r = [0, height, fh]
                rows.append(r)
                height += fh
            self.uv[key] = (r[0], r[1])
            r[0] += fw
        self.height = 1 << (height - 1).bit_length()
        skin, glow, lit = Skin(self.width, self.height), Skin(self.width, self.height), False
        for i, (key, (w, h, d, p)) in enumerate(kinds):
            base = material(P[p.pal], 7 * i + 3)

            def pick(face, x, y, fw, fh, deco=p.deco, base=base):
                side = 'side' if face in ('left', 'right') else face
                for col, rects in deco.get(side, []):
                    for rx, ry, *s in rects:
                        rw, rh = (s + [1, 1])[:2]
                        # Die Seiten liegen gespiegelt auf der Textur: auf beiden zählt x von hinten nach vorn.
                        px = fw - 1 - x if face == 'left' else x
                        if rx <= px < rx + rw and ry <= y < ry + rh:
                            return col
                return base(face, x, y, fw, fh) if base else None
            skin.box(*self.uv[key], w, h, d, pick)
            if p.glow:
                lit = True
                glow.box(*self.uv[key], w, h, d, lambda f, x, y, a, b, g=p.glow: pick(f, x, y, a, b, g, None) if g != 'all' else P[p.pal][min(2, 1 + (x + y) % 2)])
        skin.save('deadsea/' + self.name)
        if lit:
            glow.save('deadsea/' + self.name + '_glow')

    def java(self):
        self.pack()
        f = lambda v: ('%g' % round(v, 3)) + ('F' if round(v, 3) % 1 else '')
        out = ['\tstatic LayerDefinition %s() {' % self.name, '\t\tMeshDefinition mesh = new MeshDefinition();',
               '\t\tPartDefinition all = mesh.getRoot().addOrReplaceChild("all", CubeListBuilder.create(), PartPose.offset(0, 24, 0));']
        kids = {q[1] for q in self.parts}
        for name, parent, (x, y, z), rot, cubes in self.parts:
            c = 'CubeListBuilder.create()'
            for w, h, d, bx, by, bz, p in cubes:
                u, v = self.uv[(w, h, d, p.key)]
                c += '.texOffs(%d, %d).addBox(%s, %s, %s, %d, %d, %d)' % (u, v, f(bx - w / 2), f(-by - h), f(-bz - d / 2), w, h, d)
            pose = 'PartPose.offset(%s, %s, %s)' % (f(x), f(-y), f(-z)) if not any(rot) else 'PartPose.offsetAndRotation(%s, %s, %s, %s, %s, %s)' % (f(x), f(-y), f(-z), f(rot[0]), f(-rot[1]), f(-rot[2]))
            out.append('\t\t%s%s.addOrReplaceChild("%s", %s, %s);' % ('PartDefinition %s = ' % name if name in kids else '', parent or 'all', name, c, pose))
        return '\n'.join(out + ['\t\treturn LayerDefinition.create(mesh, %d, %d);' % (self.width, self.height), '\t}'])


def salt_ray():
    f = Figure('salt_ray', 128)
    f.part('body', at=(0, 8, 0))
    f.box('body', 14, 5, 20, 0, 0, 0, Paint('ray', bottom=[(P['rayL'][2], [(1, 1, 12, 18)]), (P['rayL'][0], [(4, 5, 1, 4), (9, 5, 1, 4)])], top=[(P['ray'][1], [(6, 3, 2, 14)]), (P['rayL'][1], [(3, 6), (10, 8), (4, 13), (9, 15)])]))
    for s, n in ((-1, 'r'), (1, 'l')):
        f.part('wing_' + n, 'body', (s * 7, 3, 1))
        f.box('wing_' + n, 11, 3, 16, s * 5.5, -2, 0, Paint('ray', top=[(P['rayL'][1], [(3, 4, 2, 2), (7, 9, 2, 2)])], bottom=[(P['rayL'][2], [(0, 1, 11, 14)])]))
        f.part('tip_' + n, 'wing_' + n, (s * 11, 0, 0))
        f.box('tip_' + n, 9, 2, 10, s * 4.5, -2, -1, Paint('ray', bottom=[(P['rayL'][1], [(0, 1, 9, 8)])]))
        f.box('tip_' + n, 5, 2, 5, s * 11.5, -2, -2, 'rayL')
        f.box('body', 3, 3, 4, s * 5, 5, 7, Paint('ray', front=[(DARK, [(0, 1, 2, 2)]), (WHITE, [(1, 1)])], side=[(DARK, [(1, 1, 2, 2)]), (WHITE, [(2, 1)])]))
        f.box('body', 3, 2, 5, s * 4, 1, 12, 'rayL')
    f.part('tail', 'body', (0, 3, -10))
    f.box('tail', 3, 3, 14, 0, -1, -7, 'ray')
    f.part('tail2', 'tail', (0, 0, -14))
    f.box('tail2', 2, 2, 13, 0, -1, -6, 'ray')
    f.box('tail2', 1, 4, 3, 0, 1, -3, 'rayL')
    f.box('body', 3, 6, 3, 1, 4, -4, 'salt', (-.2, 0, .3))
    f.box('body', 2, 4, 2, -3, 4, -6, 'pink', (-.3, 0, -.25))
    return f


def ammonite():
    f = Figure('ammonite', 128)
    ring = lambda c, n: (P['shell'][0], [(2, 2, n - 4, 1), (n - 3, 2, 1, n - 4), (3, n - 3, n - 5, 1), (3, 5, 1, n - 8), (3, 5, n - 9, 1), (n - 7, 5, 1, n - 11), (6, n - 7, n - 12, 1), (6, 8, 1, max(1, n - 15))])
    light = (P['shell'][4], [(1, 1, 3, 1), (7, 1, 3, 1), (13, 1, 2, 1), (1, 6, 1, 3), (1, 12, 1, 2), (16, 4, 1, 2), (16, 9, 1, 3)])
    f.part('foot')
    f.box('foot', 9, 4, 17, 0, 0, 2, Paint('flesh', side=[(P['flesh'][0], [(2, 2), (6, 2), (10, 2), (14, 2)])]))
    f.part('head', 'foot', (0, 3, 9))
    f.box('head', 8, 6, 7, 0, 0, 2, Paint('flesh', front=[(DARK, [(1, 2, 2, 2), (5, 2, 2, 2)]), (WHITE, [(1, 2), (5, 2)])], side=[(DARK, [(3, 2, 2, 2)]), (WHITE, [(4, 2)])]))
    for i in range(4):
        f.part('arm%d' % i, 'head', (-3 + i * 2, 1, 5), (.35, 0, 0))
        f.box('arm%d' % i, 2, 2, 7, 0, -2, 3, 'tentacle')
    f.part('shell', at=(0, 3, -2))
    f.box('shell', 8, 18, 18, 0, 0, 0, Paint('shell', side=[ring(0, 18), light], front=[(P['shell'][0], [(0, 3, 8, 1), (0, 8, 8, 1), (0, 13, 8, 1)])], back=[(P['shell'][0], [(0, 4, 8, 1), (0, 9, 8, 1), (0, 14, 8, 1)])], top=[(P['shell'][0], [(0, 4, 8, 1), (0, 9, 8, 1), (0, 14, 8, 1)])]))
    f.box('shell', 10, 12, 12, 0, 3, 0, Paint('shellL', side=[ring(0, 12)]))
    return f


def saltling():
    f = Figure('saltling', 64)
    for i, (x, z) in enumerate(((-4, 3), (4, 3), (-4, -3), (4, -3))):
        f.part('leg%d' % i, at=(x, 4, z))
        f.box('leg%d' % i, 3, 4, 3, 0, -4, 0, 'saltD')
    f.part('body', at=(0, 3, 0))
    f.box('body', 13, 8, 11, 0, 0, 0, Paint('salt', side=[(P['pink'][2], [(2, 2, 3, 1), (7, 5, 2, 1)])], front=[(P['salt'][0], [(2, 3, 3, 1), (8, 3, 3, 1)])]))
    for n, (x, z, h, a, c) in enumerate(((-4, -1, 10, .3, 'salt'), (0, -2, 15, 0, 'pink'), (4, 0, 10, -.3, 'salt'), (2, 3, 7, -.15, 'pink'), (-3, 3, 6, .2, 'salt'))):
        f.box('body', 4, h, 4, x, 7, z, c, (.08 * n - .1, 0, a))
    # Das Gesicht liegt knapp vor dem Körper und erscheint erst beim Aufwachen.
    f.part('face', 'body')
    f.box('face', 9, 5, 1, 0, 2, 5.2, Paint('salt', front=[(DARK, [(0, 0, 3, 3), (6, 0, 3, 3), (3, 4, 3, 1)]), ('#ff9db0', [(1, 1, 2, 2), (6, 1, 2, 2)])], glow={'front': [('#ff9db0', [(1, 1, 2, 2), (6, 1, 2, 2)])]}))
    return f


def pickled_piglin():
    f = Figure('pickled_piglin', 64)
    for s, n in ((-1, 'r'), (1, 'l')):
        f.part('leg_' + n, at=(s * 2, 12, 0))
        f.box('leg_' + n, 4, 12, 4, 0, -12, 0, Paint('leather', front=[(P['salt'][2], [(0, 9, 3, 2), (2, 8)])], side=[(P['salt'][2], [(1, 10, 3, 1)])]))
    f.part('body', at=(0, 12, 0))
    f.box('body', 8, 12, 4, 0, 0, 0, Paint('leather', front=[(P['gold'][2], [(0, 9, 8, 1), (3, 8, 2, 3)]), (P['pig'][2], [(2, 0, 4, 2)]), (P['salt'][3], [(0, 3, 3, 3), (1, 6), (6, 5, 2, 2)])]))
    f.box('body', 9, 3, 5, -1, 10, 0, 'salt')
    f.crystals('body', -4, 13, 0, 3, .38, 21, 4)
    f.part('head', 'body', (0, 12, 0))
    f.box('head', 10, 8, 8, 0, 0, 0, Paint('pig', front=[(DARK, [(1, 3, 2, 1), (7, 3, 2, 1)]), (WHITE, [(1, 3), (8, 3)]), (P['salt'][3], [(0, 0, 10, 1), (0, 1, 3, 1), (6, 1, 2, 1), (8, 5, 2, 3)]), (P['pig'][0], [(3, 7, 4, 1)])]))
    f.box('head', 4, 4, 1, 0, 0, 4.5, Paint('pig', front=[('#5d3a30', [(0, 1), (3, 1)])]))
    f.box('head', 11, 2, 9, 0, 7, 0, 'salt')
    f.crystals('head', 1, 9, -1, 4, .42, 5, 5)
    for s, n in ((-1, 'r'), (1, 'l')):
        f.part('ear_' + n, 'head', (s * 5, 6, 0), (0, 0, s * .5))
        f.box('ear_' + n, 1, 5, 4, s * .5, -5, 0, 'pig')
        f.box('head', 1, 2, 1, s * 2.5, 0, 5.2, 'tooth')
        f.part('arm_' + n, 'body', (s * 6, 10, 0))
        f.box('arm_' + n, 4, 12, 4, 0, -10, 0, Paint('pig', side=[(P['salt'][3], [(0, 0, 4, 2), (1, 2, 2, 1), (0, 8, 2, 2)])], front=[(P['salt'][3], [(0, 0, 4, 2), (2, 2)]), (P['leather'][1], [(0, 7, 4, 1)])]))
    # Goldspitzhacke in der rechten Hand.
    f.part('pick', 'arm_r', (0, -9, 1), (1.5, 0, 0))
    f.box('pick', 1, 18, 1, 0, -4, 0, 'leather')
    f.box('pick', 1, 2, 11, 0, 13, 0, 'gold')
    f.box('pick', 1, 2, 2, 0, 11, 5.5, 'gold')
    f.box('pick', 1, 2, 2, 0, 11, -5.5, 'gold')
    return f


def reef_moray():
    f = Figure('reef_moray', 128)
    for i in range(9):
        t = i * math.tau / 9
        r = rnd(i, 1, 8)
        f.box(f.part('rock%d' % i, at=(math.cos(t) * 12, 0, math.sin(t) * 12), rot=(0, round(t, 2), 0)), 7, 5 + int(r * 5), 8, 0, -2, 0, 'reef')
    f.part('hole')
    f.box('hole', 16, 1, 16, 0, 0, 0, 'hole')
    f.part('neck')
    skin = Paint('moray', front=[(P['shellL'][2], [(2, 2, 2, 2), (6, 6, 2, 2), (3, 9)])], side=[(P['shellL'][1], [(3, 3, 2, 1), (6, 8, 2, 2)]), (P['moray'][0], [(1, 7), (7, 2)])], back=[(P['shellL'][1], [(4, 4, 2, 2)])])
    last = 'neck'
    for i in range(4):
        last = f.part('seg%d' % i, last, (0, 0 if i == 0 else 10, 0))
        f.box(last, 9, 11, 9, 0, 0, 0, skin)
        f.box(last, 1, 11, 4, 0, 0, -6, 'tentacle')
    f.part('head', last, (0, 11, 0))
    eye = [('#ffe98a', [(9, 1, 3, 3)]), (DARK, [(10, 1, 1, 3)])]
    f.box('head', 10, 6, 17, 0, 0, 5, Paint('moray', side=eye, front=[(P['moray'][0], [(2, 2), (7, 2)])], bottom=[(P['gum'][1], [(1, 0, 8, 12)])], glow={'side': eye}))
    f.part('jaw', 'head', (0, 0, -1))
    f.box('jaw', 9, 3, 16, 0, -3, 6, Paint('moray', top=[(P['gum'][1], [(1, 2, 7, 13)])]))
    for s in (-1, 1):
        for i in range(3):
            f.box('head', 1, 3, 1, s * 4, -2, 4 + i * 4, 'tooth')
            f.box('jaw', 1, 2, 1, s * 3.5, 0, 7 + i * 3, 'tooth')
    return f


def leviathan():
    f = Figure('leviathan', 256)
    f.part('root')
    # Schädel mit langer Schnauze
    f.part('head', 'root', (0, 0, 0))
    socket = [(DARK, [(24, 6, 12, 9)]), (P['boneD'][1], [(23, 5, 14, 1), (4, 15, 16, 1)]), ('#8df3e0', [(28, 9, 5, 4)]), ('#effffa', [(29, 10, 2, 2)])]
    f.box('head', 44, 20, 38, 0, 0, 19, Paint('bone', side=socket, top=[(P['bone'][0], [(21, 4, 2, 30), (8, 14, 6, 1), (30, 20, 6, 1)])], glow={'side': [('#8df3e0', [(28, 9, 5, 4)]), ('#effffa', [(29, 10, 2, 2)])]}))
    f.box('head', 46, 6, 28, 0, 17, 9, 'bone')
    f.box('head', 32, 14, 28, 0, 1, 51, Paint('bone', side=[(P['bone'][0], [(3, 9, 22, 1)])], top=[(P['bone'][0], [(15, 0, 2, 28)])]))
    f.box('head', 22, 9, 22, 0, 2, 75, Paint('bone', front=[(DARK, [(4, 3, 4, 3), (14, 3, 4, 3)])], top=[(P['bone'][0], [(10, 0, 2, 22)])]))
    for i in range(7):
        for s in (-1, 1):
            f.box('head', 3, 6, 3, s * (15 - i * .8), -4, 42 + i * 7, 'tooth')
    f.crystals('head', -8, 23, 6, 6, 1.4, 31)
    f.crystals('head', 12, 22, 16, 4, 1.0, 37)
    f.part('jaw', 'head', (0, 1, 4), (.2, 0, 0))
    for s in (-1, 1):
        f.box('jaw', 6, 8, 72, s * 16, -9, 35, 'boneD', (0, s * -.09, 0))
        for i in range(7):
            f.box('jaw', 3, 6, 3, s * (16 - i), -2, 24 + i * 8, 'tooth')
    f.box('jaw', 28, 7, 12, 0, -9, 74, 'boneD')
    # Wirbelsäule aus drei Abschnitten, jeder mit Rippen und Salzkruste
    last, n = 'root', 0
    for seg, count in ((0, 4), (1, 3), (2, 3)):
        name = f.part('spine%d' % seg, last, (0, 0, -4 if seg == 0 else -15 * (4 if seg == 1 else 3)))
        last = name
        for i in range(count):
            k, z = 1 - max(0, n - 3) * .1, -7 - i * 15
            r = lambda v: max(2, round(v * k))
            f.box(name, r(13), r(12), 11, 0, 5, z, 'bone')
            f.box(name, 4, r(13), 7, 0, 5 + r(12), z, 'boneD')
            if n < 7:
                for s in (-1, 1):
                    f.box(name, r(19), 5, 5, s * 12 * k, 7, z, 'bone', (0, 0, s * -.35))
                    f.box(name, 5, r(26), 5, s * 22 * k, 6 - r(26), z, 'bone')
                    f.box(name, 5, r(15), 5, s * 17 * k, 6 - r(26) - r(12), z, 'boneD', (0, 0, s * -.7))
            n += 1
    # Leuchtender Kern zwischen den Rippen: die Schwachstelle
    f.part('core', 'spine0', (0, -14, -34))
    f.box('core', 20, 14, 26, 0, 0, 0, Paint('brine', glow='all'))
    f.box('core', 14, 18, 18, 0, -2, 0, Paint('core', glow='all'))
    # Salzkruste: verschwindet, sobald Lauge sie löst
    for seg in range(3):
        c = f.part('crust%d' % seg, 'spine%d' % seg)
        for i in range(2 if seg else 3):
            k = 1 - seg * .22
            f.box(c, round(32 * k), 6, 15, 0, 14 * k + 2, -8 - i * 20, 'salt')
            f.crystals(c, (rnd(i, seg, 3) - .5) * 12, 20 * k + 2, -8 - i * 20, 4, 1.2 * k, 41 + seg * 5 + i)
    f.part('crust_side', 'spine0')
    for s in (-1, 1):
        f.box('crust_side', 6, 24, 44, s * 25, -22, -32, Paint('salt', side=[(P['pink'][3], [(6, 5, 9, 2), (20, 12, 12, 2), (31, 4, 7, 2)]), (P['salt'][0], [(12, 9, 14, 1), (4, 17, 10, 1), (28, 18, 11, 1)])]))
    # Flossen
    for s, m in ((-1, 'r'), (1, 'l')):
        f.part('fin_' + m, 'spine0', (s * 24, -10, -12), (0, 0, s * -.35))
        f.box('fin_' + m, 20, 8, 12, s * 8, -4, 0, 'boneD')
        for k in range(4):
            f.box('fin_' + m, 32 - k * 4, 4, 4, s * (29 - k * 2), -2, 8 - k * 7, 'bone', (0, round(s * k * .16, 2), 0))
    f.part('tail', 'spine2', (0, 9, -46))
    for s in (-1, 1):
        for k in range(3):
            f.box('tail', 32, 4, 5, s * 15, 0, -k * 7, 'bone', (0, round(s * (.35 + k * .12), 2), 0))
    return f


code = [f().java() for f in (salt_ray, ammonite, saltling, pickled_piglin, reef_moray, leviathan)]
with open(JAVA, 'w') as h:
    h.write('''package de.derpvpclient.lostchapters.client.deadsea;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Quader und UV-Felder der Wesen des toten Meers. Erzeugt von tools/deadsea-mobs.py, nicht von Hand ändern. */
final class DeadSeaLayers {
	private DeadSeaLayers() {}

''' + '\n\n'.join(code) + '\n}\n')

# ---------- Grätenskelett: Vanilla-Skelettmodell, Knochen wie Fischgräten, Schädel mit Kiemen ----------
B = P['bone']


def fish_head(face, x, y, w, h):
    if face == 'front':
        if y in (3, 4) and x in (1, 2, 5, 6):
            return '#77e2d0' if (x, y) in ((2, 4), (5, 4)) else DARK
        if y == 6:
            return DARK if x % 2 else B[4]
        return B[1] if y == 7 else B[3] if y < 2 else B[2]
    if face in ('left', 'right'):
        gill = x if face == 'left' else w - 1 - x
        if gill in (4, 6) and 3 <= y <= 6:
            return P['boneD'][0]
        return P['salt'][3] if y == 0 and x % 3 else B[2 if y < 5 else 1]
    if face == 'top':
        return P['pink'][3] if x in (3, 4) and y % 3 else P['salt'][2 + (x + y) % 2]
    return B[1]


def fish_body(face, x, y, w, h):
    if face in ('front', 'back'):
        if x in (3, 4):
            return B[3 if x == 3 else 1]
        # Rippen laufen schräg nach unten wie Gräten.
        side = abs(x - 3.5) - .5
        if (y - side * .7) % 3 < 1 and y < 10:
            return B[2]
        return B[1] if y > 10 else None
    return (B[1] if y % 3 == 2 and y < 10 else None) if face in ('left', 'right') else B[2]


bones = Skin(64, 32)
limb = lambda f, x, y, w, h: B[4] if y in (0, h - 1) else P['boneD'][1] if y in (4, 8) and x == 0 else B[3 if x == 0 else 1]
bones.box(0, 0, 8, 8, 8, fish_head).box(16, 16, 8, 12, 4, fish_body).box(40, 16, 2, 12, 2, limb).box(0, 16, 2, 12, 2, limb).save('deadsea/fishbone_skeleton')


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


egg('salt_ray', P['ray'], [P['rayL'][2], P['rayL'][1]])
egg('ammonite', P['shell'], [P['flesh'][2], P['flesh'][1]])
egg('saltling', P['salt'], [P['pink'][2], P['pink'][1]])
egg('pickled_piglin', P['pig'], [P['salt'][3], P['gold'][2]])
egg('reef_moray', P['moray'], ['#ffe98a', P['shellL'][1]])
egg('fishbone_skeleton', P['bone'], [P['brine'][2], P['boneD'][1]])
egg('leviathan', P['boneD'], [P['core'][0], P['brine'][1]])
print('Wesen des Nether-Updates gemalt')
