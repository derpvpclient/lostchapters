"""Formen und Texturen der Tiere und Gegner des Seidenwalds, dazu ihre Items. Aufruf: python3 tools/silkwood-mobs.py
Jede Figur ist hier einmal beschrieben. Das Skript packt die Quader auf die Textur, malt sie und schreibt die passenden
Modelldaten nach SilkMobLayers.java. Bewegt werden die Teile in SilkMobModels.java.
Koordinaten: x zur Seite, y nach oben, z nach vorn, 1 = ein Pixel. Quader: Mitte in x und z, Unterkante in y."""
import math
from storm_paint import *

JAVA = os.path.join(ROOT, '..', '..', 'client', 'java', 'de', 'derpvpclient', 'lostchapters', 'client', 'silkwood', 'SilkMobLayers.java')
P = {
    'cat': ['#7f9f6e', '#97b67f', '#a9c691', '#bdd6a4', '#d3e6bd'], 'fluff': ['#b9ae9f', '#d3c9ba', '#e4dccf', '#f1ece1', '#fbf8f0'],
    'night': ['#141a3c', '#1c2450', '#263064', '#323e7a'], 'nightL': ['#2a356d', '#35437f', '#42529a', '#5164ae', '#6679c2'],
    'silk': ['#93aeaa', '#b1c9c4', '#c8dcd6', '#dcebe6', '#f1f9f7'], 'mint': ['#5d9484', '#75ad9d', '#8cc3b2', '#a5d6c6', '#c4eadc'],
    'gold': ['#7a5a1c', '#987427', '#b58f35', '#cfa948', '#e6c566'], 'beet': ['#17302f', '#224543', '#2d5a55', '#3a706a', '#4d8d83'],
    'black': ['#0b0a11', '#13121b', '#1b1a27', '#252334', '#322f45'], 'es': ['#a9ad79', '#c3c691', '#d3d6a4', '#e0e3b6', '#eef0cd'],
    'hole': ['#07070b', '#0b0b11', '#101018'], 'warm': ['#e8a94f', '#ffd98a', '#fff0c4'], 'ender': ['#0b0b10', '#121219', '#181821', '#20202b'],
}
DARK, WHITE = '#0d0d14', '#ffffff'


class Paint:
    """Farbskala und Muster je Seite; fn malt eine Fläche ganz frei (Flügel); glow-Flecken kommen zusätzlich auf die leuchtende Textur."""

    def __init__(self, pal, glow=None, fn=None, **deco):
        self.pal, self.deco, self.glow, self.fn = pal, deco, glow or {}, fn
        self.key = (pal, repr(deco), repr(glow), id(fn) if fn else 0)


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

    def pack(self):
        kinds = sorted({(w, h, d, p.key): (w, h, d, p) for w, h, d, *_, p in self.cubes}.items(), key=lambda k: (-(k[1][1] + k[1][2]), -k[1][0]))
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
            base = p.fn or material(P[p.pal], 7 * i + 3)

            def pick(face, x, y, fw, fh, deco=p.deco, base=base):
                side = 'side' if face in ('left', 'right') else face
                for col, rects in reversed(deco.get(side, [])):  # Späteres liegt oben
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
        skin.save('silkwood/' + self.name)
        if lit:
            # Die leuchtende Schicht wird aufaddiert, deshalb gedämpft.
            glow.img = Image.merge('RGBA', [*(c.point(lambda v: v * 6 // 10) for c in glow.img.split()[:3]), glow.img.split()[3]])
            glow.save('silkwood/' + self.name + '_glow')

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


def poly(pts, x, y):
    c, j = False, len(pts) - 1
    for i in range(len(pts)):
        (a, b), (d, e) = pts[i], pts[j]
        if (b > y) != (e > y) and x < (d - a) * (y - b) / (e - b) + a:
            c = not c
        j = i
    return c


def wing(pts, s, paint):
    """Flügelfläche: Koordinaten vom Ansatz zur Spitze und von hinten nach vorn (oder oben nach unten), Rand dunkler."""
    def pick(face, x, y, w, h):
        u = x if (s > 0) != (face == 'back') else w - 1 - x
        if not poly(pts, u + .5, y + .5):
            return None
        rim = any(not poly(pts, u + .5 + a, y + .5 + b) for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1)))
        return paint(u, y, rim)
    return pick


def silkworm():
    f = Figure('silkworm', 128)
    blue, seam = P['nightL'][2], P['cat'][0]
    for i in range(5):
        n = f.part('seg%d' % i, at=(0, 3, 11 - i * 7))
        f.box(n, 10, 9, 8, 0, 0, 0, Paint('cat', side=[(blue, [(3, 3, 3, 3)]), (P['nightL'][4], [(3, 3)]), (seam, [(0, 1, 1, 7)]), (P['fluff'][3], [(1, 7, 6, 1)])], top=[(P['cat'][4], [(3, 0, 4, 8)])], bottom=[(P['fluff'][1], [(1, 0, 8, 8)])]))
        f.box(n, 6, 2, 4, 0, 9, 0, 'fluff')
        for s, m in ((-1, 'r'), (1, 'l')):
            f.box(f.part('leg_%s%d' % (m, i), n, (s * 3, 1, 0)), 2, 4, 2, 0, -4, 0, 'gold')
    f.part('head', 'seg0', (0, 1, 4))
    f.box('head', 10, 9, 6, 0, 0, 3, Paint('nightL', front=[(DARK, [(1, 3, 3, 3), (6, 3, 3, 3)]), (WHITE, [(1, 3), (6, 3)]), (P['night'][0], [(4, 7, 2, 1)])], side=[(DARK, [(5, 3, 1, 3)])]))
    for s, m in ((-1, 'r'), (1, 'l')):
        f.part('feel_' + m, 'head', (s * 3, 9, 3), (.1, 0, s * -.3))
        f.box('feel_' + m, 1, 6, 1, 0, 0, 0, 'gold')
        f.box('feel_' + m, 3, 3, 3, 0, 5, 0, 'fluff')
    for i in (1, 2, 3):
        f.box(f.part('silk%d' % i, 'seg%d' % i), 11, 10, 3, 0, -.5, 0, 'silk')
    f.part('cocoon')
    web = Paint('silk', side=[(P['silk'][1], [(2, 3, 7, 1), (11, 5, 8, 1), (4, 8, 9, 1), (15, 9, 4, 1)]), (P['silk'][4], [(6, 2, 6, 1), (1, 6, 6, 1), (13, 7, 6, 1)])], top=[(P['silk'][1], [(2, 3, 6, 1), (6, 9, 7, 1), (1, 15, 7, 1)])])
    f.box('cocoon', 14, 12, 21, 0, 1, 0, web)
    f.box('cocoon', 10, 14, 17, 0, 0, 0, web)
    f.box('cocoon', 10, 8, 28, 0, 3, 0, web)
    return f


def moon_moth():
    f = Figure('moon_moth', 64)
    f.part('body', at=(0, 4, 0))
    f.box('body', 5, 5, 5, 0, -2, 1, 'fluff')
    f.box('body', 7, 3, 3, 0, -1, 3, 'fluff')
    f.part('tail', 'body', (0, 0, -1))
    stripes = [(P['gold'][3], [(0, 1, 4, 1), (0, 4, 4, 1)])]
    f.box('tail', 4, 4, 7, 0, -2, -3, Paint('nightL', top=stripes, bottom=stripes, side=[(P['gold'][3], [(1, 0, 1, 4), (4, 0, 1, 4)])]))
    f.part('head', 'body', (0, 0, 4))
    f.box('head', 6, 5, 4, 0, -2, 2, Paint('nightL', front=[(DARK, [(0, 1, 2, 3), (4, 1, 2, 3)]), (WHITE, [(0, 1), (4, 1)]), (P['warm'][1], [(1, 3), (5, 3)])], side=[(DARK, [(2, 1, 2, 3)])]))
    comb = lambda u, y, rim: P['gold'][4] if u == 2 else P['gold'][3] if y % 2 == 0 and abs(u - 2) <= (1 if y > 5 or y < 1 else 2) else None
    fore, hind = [(0, 3), (5, 8), (11, 12), (15, 12), (16, 9), (13, 4), (8, 1), (0, 0)], [(0, 9), (0, 5), (6, 5), (10, 8), (11, 11), (7, 11), (0, 11)]

    def fore_paint(u, y, rim):
        d = math.hypot(u - 10, y - 7)
        if rim:
            return P['gold'][3] if y > 5 and u > 4 else P['mint'][0]
        return P['warm'][1] if d < 1 else P['night'][2] if d < 2.4 else P['mint'][4] if d < 3.4 else P['mint'][1 + (u + y // 3) % 3 // 2 + (u < 6)]

    def hind_paint(u, y, rim):
        d = math.hypot(u - 6, y - 5)
        return P['silk'][0] if rim else P['warm'][1] if d < .8 else P['nightL'][1] if d < 2 else P['silk'][2 + (u + y) % 4 // 2]
    for s, m in ((-1, 'r'), (1, 'l')):
        f.box(f.part('feel_' + m, 'head', (s * 2, 3, 3), (.5, 0, s * -.5)), 5, 7, 0, 0, 0, 0, Paint('gold', fn=wing([(0, 0), (5, 0), (5, 7), (0, 7)], s, comb)))
        f.part('wing_' + m, 'body', (s * 2, 2, 1))
        f.box('wing_' + m, 16, 0, 13, s * 8, 0, 0, Paint('mint', fn=wing(fore, s, fore_paint)))
        f.part('hind_' + m, 'body', (s * 2, 1.6, -1))
        f.box('hind_' + m, 11, 0, 11, s * 5.5, 0, -5, Paint('silk', fn=wing([(0, 11), (0, 6), (2, 2), (6, 0), (10, 2), (11, 6), (9, 10), (5, 11)], s, hind_paint)))
    return f


def ball_beetle():
    f = Figure('ball_beetle', 128)
    f.part('body', at=(0, 4, -11), rot=(.12, 0, 0))
    shine = P['beet'][4]
    for s, m in ((-1, 'r'), (1, 'l')):
        f.part('case_' + m, 'body', (0, 7, 5))
        edge = (lambda x: 0 if s > 0 else 6)(0)
        f.box('case_' + m, 7, 8, 14, s * 3.5, -7, -7, Paint('beet', top=[(P['gold'][3], [(edge, 0, 1, 14)]), ('#6fb3a0', [(3, 8, 2, 3), (2, 3, 2, 2)]), (P['gold'][2], [(1, 1, 5, 1)])], side=[(P['gold'][2], [(0, 7, 14, 1)]), ('#6fb3a0', [(7, 1, 4, 1)])], back=[(P['gold'][2], [(0, 7, 7, 1)])]))
    f.box('body', 11, 6, 13, 0, -1, -2, 'black')
    f.box('body', 12, 7, 5, 0, 0, 7, Paint('gold', top=[(P['beet'][2], [(4, 1, 4, 3)])]))
    f.part('head', 'body', (0, 1, 9))
    f.box('head', 8, 5, 4, 0, -1, 2, Paint('beet', front=[('#fff3c4', [(0, 1, 2, 2), (6, 1, 2, 2)]), (DARK, [(1, 2), (6, 2)]), (P['gold'][3], [(3, 3, 2, 1)])], side=[('#fff3c4', [(2, 1, 2, 2)]), (DARK, [(3, 2)])]))
    for s, m in ((-1, 'r'), (1, 'l')):
        f.box(f.part('feel_' + m, 'head', (s * 3, 4, 3), (.4, 0, s * -.6)), 1, 4, 1, 0, 0, 0, 'gold')
        for i in range(3):
            f.part('leg_%s%d' % (m, i), at=(s * 5, 5, -4 - i * 5), rot=(0, s * (.5 - i * .5), 0))
            f.box('leg_%s%d' % (m, i), 6, 2, 2, s * 3, -1, 0, 'gold')
            f.box('leg_%s%d' % (m, i), 2, 5, 2, s * 6, -5, 0, 'gold')
    f.part('ball', at=(0, 8, 7))
    for w, h, d in ((16, 10, 10), (10, 16, 10), (10, 10, 16), (14, 14, 10), (14, 10, 14), (10, 14, 14)):
        spots = [(P['es'][0], [(2, 3, 2, 1), (w - 5, h - 4, 3, 1), (4, h - 3, 1, 2)]), (P['es'][4], [(5, 2, 2, 1), (2, h - 5, 2, 2)])]
        f.box('ball', w, h, d, 0, -h / 2, 0, Paint('es', front=spots, back=spots, top=spots, bottom=spots, side=spots))
    return f


def light_eater():
    f = Figure('light_eater', 128)
    f.part('body', at=(0, 8, 0))
    warm, eye = P['warm'], [('#efe6d2', [(2, 3, 4, 3), (12, 3, 4, 3)]), (DARK, [(4, 4, 2, 2), (12, 4, 2, 2)]), (P['black'][0], [(1, 2, 4, 1), (5, 3, 1, 1), (13, 2, 4, 1), (12, 3, 1, 1)])]
    throat = [(warm[0], [(2, 1, 14, 13)]), (warm[1], [(4, 4, 10, 10)]), (warm[2], [(6, 7, 6, 6)])]
    look = {'front': [('#efe6d2', [(2, 4, 2, 2), (14, 4, 2, 2), (3, 3), (14, 3)])], 'bottom': throat}
    f.box('body', 18, 10, 14, 0, 0, 0, Paint('black', front=eye, bottom=throat, glow=look))
    f.box('body', 13, 3, 10, 0, 10, -1, 'black')
    f.part('jaw', 'body', (0, 1, -6))
    f.box('jaw', 18, 6, 14, 0, -7, 6, Paint('black', top=throat, glow={'top': throat}))
    fang = Paint('warm', glow='all')
    for i, x in enumerate((-7, -3, 3, 7)):
        f.box('body', 2, 3 if i in (0, 3) else 2, 1, x, -3 if i in (0, 3) else -2, 7, fang)
    for x in (-5, 0, 5):
        f.box('jaw', 2, 3, 1, x, -1, 13, fang)

    def web(u, y, rim):
        if math.hypot(u - 11, y - 5) < 1.8 or math.hypot(u - 6, y - 9) < 1.3:
            return None
        return P['black'][4] if rim or (u * 3 + y * 5) % 7 < 2 else P['black'][2]
    for s, m in ((-1, 'r'), (1, 'l')):
        f.part('wing_' + m, 'body', (s * 9, 6, -4))
        f.box('wing_' + m, 17, 15, 0, s * 8.5, -5, 0, Paint('black', fn=wing([(0, 5), (9, 0), (16, 1), (17, 5), (14, 8), (15, 12), (9, 12), (6, 15), (4, 11), (0, 10)], s, web)))
        f.box(f.part('feel_' + m, 'body', (s * 4, 12, 1), (.2, 0, s * -.45)), 1, 7, 1, 0, 0, 0, 'black')
    for i in range(3):
        f.box(f.part('foot%d' % i, 'jaw', (-5 + i * 5, -7, 6)), 2, 5, 2, 0, -5, 0, 'black')
    return f


def silk_spinner():
    f = Figure('silk_spinner', 128)
    f.part('body')
    f.part('head', 'body', (0, 1, 0))
    eyes = [('#ff5a5a', [(1, 2, 2, 2), (6, 2, 2, 2), (3, 4), (5, 4)])]
    f.box('head', 9, 7, 9, 0, 0, 1, Paint('nightL', front=eyes + [('#ffb3a8', [(1, 2), (6, 2)])], glow={'front': eyes + [('#ffb3a8', [(1, 2), (6, 2)])]}, side=[('#ff5a5a', [(7, 2, 1, 2)])]))
    for s in (-1, 1):
        f.box('head', 1, 3, 1, s * 2, -2, 5, 'silk')
    f.part('back', 'body', (0, 8, 0))
    mark = [(P['nightL'][2], [(5, 2, 1, 7), (3, 3, 5, 1), (2, 6, 7, 1), (4, 9, 3, 1)])]
    f.box('back', 11, 11, 10, 0, 0, 0, Paint('silk', front=mark, back=mark, top=mark))
    f.box('back', 7, 2, 6, 0, 11, 0, 'silk')
    for s, m in ((-1, 'r'), (1, 'l')):
        for i in range(3):
            n = f.part('leg_%s%d' % (m, i), 'body', (s * 4, 6, 3 - i * 3), (0, s * (.55 - i * .55), s * .45))
            f.box(n, 11, 2, 2, s * 5.5, -1, 0, 'nightL')
            f.box(f.part('shin_%s%d' % (m, i), n, (s * 10.5, 0, 0), (0, 0, s * -.5)), 1, 12, 1, 0, -12, 0, 'silk')
    f.part('thread')
    f.box('thread', 1, 16, 1, 0, 0, 0, Paint('silk', glow='all'))
    f.part('glint')
    f.box('glint', 2, 2, 2, 0, -1, 0, Paint('fluff', glow='all'))
    return f


def empty_husk():
    f = Figure('empty_husk', 128)
    for s, m in ((-1, 'r'), (1, 'l')):
        f.part('leg_' + m, at=(s * 3, 11, 0))
        f.box('leg_' + m, 5, 9, 5, 0, -9, 0, Paint('beet', front=[(P['gold'][2], [(1, 1, 3, 1)])]))
        f.box('leg_' + m, 6, 3, 7, 0, -11, 1, 'gold')
    f.part('body', at=(0, 11, 0))
    f.box('body', 9, 12, 5, 0, 0, 0, 'hole')
    for y in (0, 4, 9):
        f.box('body', 12, 3, 7, 0, y, 0, 'beet')
    f.box('body', 2, 11, 1, 0, 1, 4, 'gold')
    f.part('head', 'body', (0, 12, 0))
    slit = [('#050508', [(1, 3, 7, 2), (4, 5, 1, 2)]), (P['gold'][3], [(0, 2, 9, 1)])]
    f.box('head', 9, 8, 8, 0, 0, 0, Paint('beet', front=slit, side=[(P['gold'][3], [(0, 2, 8, 1)]), ('#050508', [(6, 3, 2, 2)])]))
    f.box('head', 2, 3, 10, 0, 7, 0, 'gold')
    f.box('head', 2, 8, 2, 0, 8, 5, 'gold', (.45, 0, 0))
    for s, m in ((-1, 'r'), (1, 'l')):
        f.part('arm_' + m, 'body', (s * 8, 10, 0))
        f.box('arm_' + m, 6, 5, 8, s * .5, -1, 0, 'gold')
        f.box('arm_' + m, 4, 11, 5, 0, -10, 0, 'beet')
    f.part('shield', 'body', (5, 5, 6), (0, .1, 0))
    g = P['gold']
    f.box('shield', 13, 20, 2, 0, -12, 0, Paint('beet', front=[(g[4], [(6, 1, 1, 18)]), (g[3], [(0, 0, 13, 1), (0, 19, 13, 1), (2, 4, 3, 3), (8, 4, 3, 3), (2, 13, 3, 3), (8, 13, 3, 3)]), (P['beet'][1], [(3, 5), (9, 5), (3, 14), (9, 14)])]))
    f.box('shield', 7, 24, 1, 0, -14, 0, 'gold')
    f.part('lance', 'body', (-9, 1, 4))
    f.box('lance', 2, 34, 2, 0, -12, 0, 'gold')
    f.box('lance', 4, 8, 2, 0, 22, 0, 'silk')
    f.box('lance', 2, 3, 2, 0, 30, 0, 'silk')
    return f


code = [f().java() for f in (silkworm, moon_moth, ball_beetle, light_eater, silk_spinner, empty_husk)]
with open(JAVA, 'w') as h:
    h.write('''package de.derpvpclient.lostchapters.client.silkwood;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Quader und UV-Felder der Wesen des Seidenwalds. Erzeugt von tools/silkwood-mobs.py, nicht von Hand ändern. */
final class SilkMobLayers {
	private SilkMobLayers() {}

''' + '\n\n'.join(code) + '\n}\n')

# ---------- Verhüllter Enderman: Körperbau wie in Vanilla (Quader in SilkMobClient), Augen unter Seide ----------
E, S = P['ender'], P['silk']
skin = Skin(64, 64)
dark = material(E, 5, 2, 3, False)
cloth = material(S, 11, 4, 1)


def ender_head(face, x, y, w, h):
    # Wo die Augen wären, schimmert unter der Seide nur ein Hauch.
    return '#0a0a0f' if face == 'front' and y == 7 and 1 < x < 6 else dark(face, x, y, w, h)


skin.box(0, 0, 8, 8, 8, ender_head).box(0, 16, 8, 8, 8, lambda f, x, y, w, h: '#241a30' if f == 'front' and y == 7 else E[0]).box(32, 16, 8, 12, 4, dark).box(56, 0, 2, 30, 2, dark)


def band(face, x, y, w, h):
    if face == 'front' and (x, y) in ((2, 2), (6, 2)):
        return S[0]
    if face in ('front', 'back', 'left', 'right'):
        return S[4 if y == 0 else 0 if (x + y * 3) % 9 == 0 else 1 if y == h - 1 else 3 - y % 2]
    return S[3]


skin.box(0, 32, 9, 4, 9, band).box(36, 32, 2, 9, 1, cloth).box(0, 46, 9, 3, 5, cloth).box(28, 46, 3, 6, 3, cloth).save('silkwood/shrouded_enderman')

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


egg('silkworm', P['cat'], [P['nightL'][3], P['fluff'][3]])
egg('moon_moth', P['mint'], [P['warm'][1], P['nightL'][2]])
egg('ball_beetle', P['beet'], [P['es'][3], P['gold'][3]])
egg('light_eater', P['black'], [P['warm'][1], P['warm'][0]])
egg('silk_spinner', P['silk'], [P['nightL'][2], '#ff5a5a'])
egg('empty_husk', P['beet'], [P['gold'][3], P['hole'][1]])
egg('shrouded_enderman', P['ender'], [P['silk'][4], P['silk'][2]])


# ---------- Items ----------
class Icon:
    """Bild aus Formen: jede bekommt Licht von oben links und einen dunklen Umriss in ihrer eigenen Farbe."""

    def __init__(self):
        self.px = {}

    def shape(self, inside, pal, centre, size, outline=True):
        cells = {(x, y) for x in range(16) for y in range(16) if inside(x + .5, y + .5)}
        for x, y in cells:
            edge = outline and any((x + a, y + b) not in cells for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1)))
            t = ((x + .5 - centre[0]) + (y + .5 - centre[1]) * 1.3) / size
            if edge:
                self.px[x, y] = pal[1] if t < -.55 else pal[0]
            else:
                self.px[x, y] = pal[5] if t < -.55 else pal[4] if t < -.05 else pal[3] if t < .55 else pal[2]
        return self

    def oval(self, cx, cy, a, b, turn, pal, outline=True):
        c, s = math.cos(turn), math.sin(turn)
        return self.shape(lambda x, y: (((x - cx) * c + (y - cy) * s) / a) ** 2 + ((-(x - cx) * s + (y - cy) * c) / b) ** 2 <= 1, pal, (cx, cy), min(a, b) * 1.5, outline)

    def poly(self, pts, pal, outline=True):
        cx, cy = sum(p[0] for p in pts) / len(pts), sum(p[1] for p in pts) / len(pts)
        return self.shape(lambda x, y: poly(pts, x, y), pal, (cx, cy), max(abs(p[0] - cx) + abs(p[1] - cy) for p in pts) * .7, outline)

    def dots(self, colour, *at):
        for p in at:
            self.px[p] = colour
        return self

    def over(self, colour, *at):
        """Nur dort malen, wo schon etwas ist."""
        for p in at:
            if p in self.px:
                self.px[p] = colour
        return self

    def save(self, name):
        draw('item/' + name, lambda x, y: self.px.get((x, y)))


GREEN = ['#4c6340', '#64804f', '#86a571', '#a3c08a', '#bdd6a4', '#dcecc8']
ROAST = ['#4e2a14', '#6b3b1b', '#8d5426', '#ad6f34', '#c98d49', '#e5b46c']
PINK = ['#8a4a56', '#a8606a', '#c98088', '#dd9fa2', '#edbfbc', '#fadcd6']
CREAM = ['#8f6a3c', '#ab8450', '#d6b582', '#e8cd9f', '#f5e2bd', '#fff4da']
BEET = ['#122726', '#1c3a38', '#27504c', '#33665f', '#42807a', '#74b8a6']
GOLD = ['#5c4213', '#7a5a1c', '#987427', '#b58f35', '#cfa948', '#f0d583']
SMOKE = ['#07060c', '#100e18', '#1a1726', '#262237', '#37314e', '#574d78']
FUZZ = ['#77695f', '#94867b', '#b8ab9f', '#d3c9ba', '#e8e0d3', '#fbf8f0']
CRISP = ['#3d2215', '#59331e', '#7a4a2a', '#99633a', '#b98350', '#dcae78']


def worm(name, pal, cut, cooked):
    i = Icon()
    arc = [(12.6, 3.9), (9.3, 3.2), (6, 4.6), (4.2, 7.7), (5, 11)] if not cooked else [(13, 5.2), (10, 3.6), (6.8, 4), (4.4, 6.4), (4, 9.8)]
    for x, y in arc:
        i.oval(x, y, 2.7, 2.7, 0, pal)
    i.oval(8.6, 12.4, 3.1, 2.6, .2, pal).oval(10.6, 12.2, 2.4, 2.5, .2, cut)
    if cooked:
        i.over(ROAST[0], (9, 2), (8, 3), (7, 4), (6, 5), (4, 6), (3, 7), (5, 9), (4, 10), (3, 11), (12, 4), (11, 5)).over(CREAM[5], (10, 12))
    else:
        i.over(P['nightL'][2], (5, 5), (9, 4), (4, 8), (12, 4)).over(PINK[5], (10, 11)).over(PINK[2], (11, 13), (10, 13))
    i.save(name)


worm('raw_silkworm', GREEN, PINK, False)
worm('cooked_silkworm', ROAST, CREAM, True)


def moth(name, pal, stub, band, cooked):
    # Spindelförmiger Leib mit Ringen, dazu gestutzte Flügelansätze.
    i = Icon()
    i.poly([(8, 8.5), (3.5, 6.5), (1, 2), (5, 1), (10, 5.5)], stub).poly([(9, 7), (13, 7.5), (15.6, 12), (13, 14.8), (8.5, 11)], stub)
    i.oval(6.2, 10.4, 5.6, 3.2, -.78, pal).oval(11.2, 4.9, 2.7, 2.6, 0, pal)
    i.over(band, (3, 11), (4, 12), (5, 13), (5, 9), (6, 10), (7, 11), (7, 7), (8, 8), (9, 9))
    if cooked:
        i.over(CRISP[0], (2, 3), (3, 3), (4, 4), (13, 12), (14, 12), (12, 11), (10, 4), (11, 5)).over(CREAM[4], (4, 11), (6, 9), (8, 7))
    else:
        i.over(FUZZ[5], (10, 3), (12, 3), (9, 5)).over(P['mint'][0], (3, 3), (4, 4), (13, 12), (12, 11))
    i.save(name)


moth('raw_moth', FUZZ, ['#4a7a6c', '#5d9484', '#75ad9d', '#8cc3b2', '#a5d6c6', '#c4eadc'], P['nightL'][3], False)
moth('cooked_moth', ROAST, CRISP, ROAST[1], True)


def beetle(name, shell, meat, cooked):
    # Aufgeklappte halbe Schale mit Fleisch und zwei Beinstummeln.
    i = Icon()
    i.poly([(2, 9), (.6, 13.4), (2.4, 14), (5, 10.5)], GOLD).poly([(11, 12), (12.6, 15.4), (14.4, 14.6), (13.4, 10)], GOLD)
    i.oval(8, 8.6, 7.4, 5.2, -.45, shell).oval(8.3, 7.6, 5.7, 3.4, -.45, meat)
    i.over(meat[2], (5, 9), (6, 10), (7, 10), (9, 6), (10, 7), (11, 7))
    if cooked:
        i.over(ROAST[1], (7, 8), (8, 9), (11, 5), (12, 6), (4, 10)).over(CREAM[5], (6, 8), (10, 5))
    else:
        i.over(PINK[5], (6, 8), (7, 7), (11, 5)).over(BEET[5], (2, 7), (3, 6), (4, 5))
    i.save(name)


beetle('raw_beetle', BEET, ['#7e6f7c', '#9c8b97', '#c3aeb4', '#dcc6c6', '#eeddd8', '#fdf3ec'], False)
beetle('cooked_beetle', ['#3a1a12', '#5a2a1a', '#7c3c22', '#9c522c', '#bb6d3b', '#e09a5e'], CREAM, True)

# Flügelstaub: goldene Schuppen rieseln auf ein Häufchen.
D = ['#8a6420', '#ad8430', '#d0a645', '#e9c564', '#f8de8e', '#fff6cc']
i = Icon().poly([(1, 14.6), (3, 11.8), (6, 10), (8, 8.6), (11, 10.4), (13.4, 12), (15, 14.6)], D)
for x, y in ((3, 4), (8, 1), (12, 5), (7, 5)):
    i.dots(D[0], (x, y + 2), (x + 1, y + 1)).dots(D[3], (x, y + 1), (x + 1, y)).dots(D[5], (x, y))
i.over(D[5], (6, 12), (9, 11), (11, 13)).over(P['mint'][3], (4, 13), (8, 13), (12, 12)).save('wing_dust')
# Finsterstaub: schwarzes Häufchen, aus dem sich ein Wirbel dreht.
i = Icon().poly([(1.4, 14.8), (2.6, 12), (5.4, 10.6), (8.6, 10.6), (11.6, 11.2), (14, 12.6), (14.8, 14.8)], SMOKE)
i.dots(SMOKE[2], (7, 9), (8, 9), (6, 8), (10, 7), (11, 6), (11, 5), (10, 3), (9, 2), (7, 2), (5, 4), (5, 5), (8, 6))
i.dots(SMOKE[4], (7, 8), (8, 8), (9, 7), (10, 6), (10, 5), (10, 4), (9, 3), (8, 3), (7, 3), (6, 3), (6, 4), (6, 5), (7, 6)).dots(SMOKE[5], (9, 8), (8, 5), (7, 5))
i.over(SMOKE[5], (5, 12), (9, 12), (11, 13)).save('dark_dust')
# Flügeldecke: eine einzelne gewölbte Schale mit Goldsaum.
i = Icon().poly([(12.6, .6), (14.8, 3), (13.4, 8), (9.6, 12.8), (4, 15.4), (1.4, 14.4), (1.8, 10), (4.6, 5), (8.6, 1.6)], BEET)
i.over(GOLD[4], (13, 3), (13, 4), (13, 5), (12, 6), (12, 7), (11, 8), (11, 9), (10, 10), (9, 11), (8, 12), (7, 12), (6, 13), (5, 13), (4, 14))
i.over(GOLD[2], (13, 6), (12, 8), (12, 9), (10, 11), (8, 13), (6, 14)).over('#b6e6d4', (8, 3), (7, 4), (6, 5), (5, 7)).over(BEET[2], (10, 6), (9, 8), (7, 10), (5, 12)).save('wing_case')
# Käferpanzer: Brustplatte mit Mittelrippe und Nieten.
i = Icon().poly([(1, 2.4), (4.4, 1), (6, 3), (10, 3), (11.6, 1), (15, 2.4), (14.4, 8), (12.4, 12.4), (8, 15.4), (3.6, 12.4), (1.6, 8)], BEET)
i.over(GOLD[4], *[(7, y) for y in range(4, 14)]).over(GOLD[2], *[(8, y) for y in range(4, 14)])
i.over(BEET[0], *[(x, 7 + (abs(x - 7) < 4)) for x in range(3, 13) if x not in (7, 8)]).over(BEET[0], *[(x, 11) for x in range(4, 12) if x not in (7, 8)])
i.over(GOLD[5], (3, 4), (12, 4)).over('#b6e6d4', (4, 3), (3, 5)).save('beetle_plate')

# ---------- Chitin-Elytren: Bild und Flügel ----------
for name, torn in (('chitin_elytra', False), ('chitin_elytra_broken', True)):
    i = Icon()
    for m in (-1, 1):
        i.poly([(8 + m * a, b) for a, b in ((.2, 1), (4, 1.6), (6.6, 5), (7.4, 10), (6.2, 15), (3.6, 13.6), (1.6, 8))], BEET)
        at = lambda a, b: (7 - a if m < 0 else 8 + a, b)
        i.over(GOLD[4], *[at(a, b) for a, b in ((0, 2), (0, 3), (0, 4), (0, 5), (1, 6), (1, 7), (1, 8), (1, 9), (2, 10), (2, 11), (3, 12), (3, 13))])
        i.over(BEET[5], *[at(a, b) for a, b in ((3, 4), (4, 5), (4, 6), (5, 8), (5, 9))]).over('#b6e6d4', *[at(a, b) for a, b in ((3, 5), (4, 7))])
        if torn:
            for p in [at(a, b) for a, b in ((4, 13), (5, 13), (5, 14), (4, 12), (6, 10), (6, 11), (3, 9), (5, 11), (3, 10))]:
                i.px.pop(p, None)
    i.over(GOLD[5], (7, 1), (8, 1), (7, 2), (8, 2)).save(name)


def elytron(face, x, y, w, h):
    if face not in ('front', 'back'):
        return GOLD[2] if face != 'top' else GOLD[3]
    # u: vom Rücken nach außen; unten läuft die Decke rund zu.
    u = x if face == 'back' else w - 1 - x
    wide = 9.5 if y < 13 else 9.5 - (y - 13) ** 2 * .16
    start = 0 if y < 15 else (y - 15) * .7
    if not start <= u <= wide:
        return None
    if u < start + 1 or y == 0:
        return GOLD[4]
    if u > wide - 1 or y == h - 1:
        return BEET[1]
    if (u, y) in ((3, 3), (4, 4), (4, 5), (5, 7), (5, 8), (6, 10), (6, 11)):
        return '#b6e6d4'
    if u + y // 4 in (4, 5):
        return BEET[5]
    return BEET[2] if (u * 2 + y) % 11 == 0 else GOLD[2] if y in (6, 13) and u < 4 else BEET[3 + (u + y // 3) % 3 // 2]


w = Skin(64, 32).box(22, 0, 10, 20, 2, elytron)
save('entity/equipment/wings/chitin_elytra', w.img)
print('Wesen des End-Updates gemalt')
