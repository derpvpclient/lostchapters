"""Formen und Bilder der Königin der Nacht: Boss, Nachtfalter, Blöcke, Items, Bossleiste. Aufruf: python3 tools/silkwood-queen-textures.py
Die Quader landen in QueenLayers.java, bewegt werden sie in QueenModels.java.
Koordinaten: x zur Seite, y nach oben, z nach vorn, 1 = ein Pixel. Quader: Mitte in x und z, Unterkante in y."""
import json
import math
from storm_paint import *

JAVA = os.path.join(ROOT, '..', '..', 'client', 'java', 'de', 'derpvpclient', 'lostchapters', 'client', 'silkwood', 'QueenLayers.java')
NIGHT = ['#10152f', '#1b2350', '#28336d', '#364487', '#4b5ca6']
FUR = ['#b3a793', '#cfc5b3', '#e4dccd', '#f5f0e4', '#fffdf6']
GOLD = ['#6e4a17', '#a97a27', '#d3a63c', '#f0cd62', '#fff0a8']
MINT = ['#4f8a7f', '#6fa99b', '#8ec4b3', '#aedbca', '#cfeee0']
SILK = ['#8fa8a5', '#b3cac5', '#d0e2dc', '#e8f4ef', '#fbfffd']
EYE = {'rust': '#a4502a', 'amber': '#e79a2c', 'bright': '#ffc64f', 'black': '#110e1f', 'white': '#fff3d0'}
TEAL = ['#1f8f86', '#38c2b1', '#7ff0dd', '#dcfff7']
WARM = ['#c9782a', '#f0ae4a', '#ffd98a', '#fff3c4']
PURP = ['#5c3a66', '#7a5283', '#97699f', '#b184b7', '#cba5cf']


class Figure:
    """Packt Quader auf eine Textur, malt sie und schreibt die Modelldaten. pick(face, x, y, w, h) nennt die Farbe."""

    def __init__(self, name, width):
        self.name, self.width, self.parts, self.cubes, self.uv = name, width, [], [], {}

    def part(self, name, parent=None, at=(0, 0, 0), rot=(0, 0, 0)):
        self.parts.append([name, parent, at, rot, []])
        return name

    def box(self, part, w, h, d, x, y, z, pick, glow=None, mirror=False):
        c = (w, h, d, x, y, z, pick, glow, mirror)
        next(q for q in self.parts if q[0] == part)[4].append(c)
        self.cubes.append(c)

    def pack(self):
        kinds = sorted({(w, h, d, id(p)): (w, h, d, p, g) for w, h, d, _, _, _, p, g, _ in self.cubes}.items(), key=lambda k: (-(k[1][1] + k[1][2]), -k[1][0]))
        rows, height = [], 0
        for key, (w, h, d, p, g) in kinds:
            fw, fh = 2 * (w + d), h + d
            r = next((r for r in rows if r[0] + fw <= self.width and fh <= r[2]), None)
            if not r:
                r = [0, height, fh]
                rows.append(r)
                height += fh
            self.uv[key] = (r[0], r[1])
            r[0] += fw
        self.height = 1 << (height - 1).bit_length()
        skin, light = Skin(self.width, self.height), Skin(self.width, self.height)
        for key, (w, h, d, p, g) in kinds:
            skin.box(*self.uv[key], w, h, d, p)
            if g:
                light.box(*self.uv[key], w, h, d, g)
        skin.save('silkwood/' + self.name)
        light.save('silkwood/' + self.name + '_glow')

    def java(self):
        self.pack()
        f = lambda v: ('%g' % round(v, 3)) + ('F' if round(v, 3) % 1 else '')
        out = ['\tstatic LayerDefinition %s() {' % self.name, '\t\tMeshDefinition mesh = new MeshDefinition();',
               '\t\tPartDefinition all = mesh.getRoot().addOrReplaceChild("all", CubeListBuilder.create(), PartPose.offset(0, 24, 0));']
        kids = {q[1] for q in self.parts}
        for name, parent, (x, y, z), rot, cubes in self.parts:
            c = 'CubeListBuilder.create()'
            for w, h, d, bx, by, bz, p, g, m in cubes:
                u, v = self.uv[(w, h, d, id(p))]
                c += '.texOffs(%d, %d)%s.addBox(%s, %s, %s, %d, %d, %d)%s' % (u, v, '.mirror()' if m else '', f(bx - w / 2), f(-by - h), f(-bz - d / 2), w, h, d, '.mirror(false)' if m else '')
            pose = 'PartPose.offset(%s, %s, %s)' % (f(x), f(-y), f(-z)) if not any(rot) else 'PartPose.offsetAndRotation(%s, %s, %s, %s, %s, %s)' % (f(x), f(-y), f(-z), f(rot[0]), f(-rot[1]), f(-rot[2]))
            out.append('\t\t%s%s.addOrReplaceChild("%s", %s, %s);' % ('PartDefinition %s = ' % name if name in kids else '', parent or 'all', name, c, pose))
        return '\n'.join(out + ['\t\treturn LayerDefinition.create(mesh, %d, %d);' % (self.width, self.height), '\t}'])


# ---------- Malweisen ----------
def fur(face, x, y, w, h):
    """Büschel in versetzten Reihen."""
    if face == 'bottom':
        return FUR[1 if rnd(x // 3, y // 2, 9) < .7 else 0]
    # Spitze Büschel, je Spalte versetzt, damit keine Streifen entstehen
    col = x // 4
    tx, ty = x % 4, (y + int(rnd(col, 0, 5) * 6)) % 6
    k = 3 if ty < 3 else 2
    if ty == 5:
        k = 1 if tx in (1, 2) else 0
    elif ty == 4 and tx in (0, 3):
        k = 1
    elif tx == 3 and ty > 1:
        k = 2 if ty < 4 else 1
    if y == 0:
        k = 4
    return FUR[k]


def chitin(pal, lo=1):
    """Glatter Panzer: oben Licht, unten Schatten, ein Glanzfleck."""
    def pick(face, x, y, w, h):
        if face == 'top':
            return pal[lo + 2]
        if face == 'bottom':
            return pal[lo - 1]
        if y == 0:
            return pal[lo + 2]
        if y == h - 1 or x == w - 1 and w > 4:
            return pal[lo - 1]
        if h > 4 and 1 <= x <= 2 and 1 <= y <= h // 2:
            return pal[lo + 1] if x == 2 or y == h // 2 else pal[lo + 2]
        return pal[lo]
    return pick


night, blue, gold = chitin(NIGHT, 1), chitin(NIGHT, 2), chitin(GOLD, 2)


def head(face, x, y, w, h):
    if face == 'front':
        if y >= 9 and 6 <= x <= 9:
            return FUR[3 if y < 11 else 2]
        if y == 8 and 7 <= x <= 8:
            return FUR[4]
        if x in (7, 8) and y < 7:
            return NIGHT[4]
    return blue(face, x, y, w, h)


def eyeball(face, x, y, w, h):
    if face == 'front' and (x, y) in ((1, 1), (2, 1), (1, 2), (2, 2), (3, 5)):
        return EYE['white']
    if face in ('left', 'right') and 1 <= y <= 2 and w > 3 and 2 <= x <= 3:
        return EYE['bright']
    return '#241d3d' if y == 0 or face == 'top' else EYE['black']


def eyeball_glow(face, x, y, w, h):
    c = eyeball(face, x, y, w, h)
    return c if c in (EYE['white'], EYE['bright']) else None


def gem(face, x, y, w, h):
    return TEAL[3 if x == 0 and y == 0 else 2 if y < h - 1 else 1]


def antenna(face, x, y, w, h):
    """Gefiederter Fühler; er steht als flache Ebene."""
    if face not in ('front', 'back'):
        return None
    if face == 'back':
        x = w - 1 - x
    stem = 5 + round(math.sin(y / h * 2.6) * 2)
    if x in (stem, stem + 1):
        return GOLD[3 if x == stem else 1]
    reach = round(math.sin((y + 2) / (h + 2) * math.pi) * 7)
    side = x - stem if x < stem else x - stem - 1
    if (y + abs(side) // 2) % 3 == 0 and 0 < abs(side) <= reach:
        return GOLD[2 if side < 0 else 1]
    return None


# ---------- Flügel ----------
def inside(poly, x, y):
    hit = False
    for (ax, ay), (bx, by) in zip(poly, poly[1:] + poly[:1]):
        if (ay > y) != (by > y) and x < (bx - ax) * (y - ay) / (by - ay) + ax:
            hit = not hit
    return hit


def edge(poly, x, y):
    best = 1e9
    for (ax, ay), (bx, by) in zip(poly, poly[1:] + poly[:1]):
        dx, dy = bx - ax, by - ay
        t = max(0, min(1, ((x - ax) * dx + (y - ay) * dy) / (dx * dx + dy * dy)))
        best = min(best, math.hypot(x - ax - t * dx, y - ay - t * dy))
    return best


def rounded(poly, n=2):
    """Ecken abschneiden, bis die Linie weich läuft."""
    for _ in range(n):
        out = []
        for (ax, ay), (bx, by) in zip(poly, poly[1:] + poly[:1]):
            out += [(ax * .75 + bx * .25, ay * .75 + by * .25), (ax * .25 + bx * .75, ay * .25 + by * .75)]
        poly = out
    return poly


UPPER = rounded([(-4, 52), (8, 26), (26, 10), (50, 1), (86, 0), (105, 6), (101, 24), (98, 38), (84, 58), (62, 68), (34, 74), (-4, 70)])
LOWER = rounded([(-4, -4), (30, 0), (58, 2), (66, 18), (60, 40), (46, 52), (42, 68), (37, 84), (28, 84), (25, 66), (24, 52), (10, 42), (-4, 14)])


def wing(poly, root, eye, r, pal, rays, seed):
    """Flügel: dunkler Saum mit Goldfaden, helle Bögen am Rand, Adern vom Ansatz aus, geschlossenes Auge."""
    rim, cells = 4.2, {}

    def pick(face, x, y, w, h):
        if face not in ('front', 'back'):
            return None
        if face == 'back':
            x = w - 1 - x
        if (x, y) in cells:
            return cells[x, y]
        px, py, c = x + .5, y + .5, None
        if inside(poly, px, py):
            d, dist = edge(poly, px, py), math.hypot(px - root[0], py - root[1])
            ang, ex, ey = math.atan2(py - root[1], px - root[0]), px - eye[0], py - eye[1]
            near = min(rays, key=lambda a: abs(a - ang))
            vein = abs(math.sin(ang - near)) * dist
            at = (ang - rays[0]) / (rays[-1] - rays[0]) * (len(rays) - 1)
            bow = abs(at - round(at - .5) - .5)  # 0 in der Mitte zwischen zwei Adern
            if d < rim:
                c = NIGHT[0] if d < 1.3 else NIGHT[1] if d < 3 else NIGHT[2]
            elif d < rim + 1.7:
                c = GOLD[3] if py < eye[1] else GOLD[2]
            elif math.hypot(ex, ey) < r + 2.2:
                # Das geschlossene Lid: glatte Fläche mit Schlitz und Wimpern
                lid = abs(ey + 1 - (ex / r) ** 2 * -2)
                c = pal[1] if math.hypot(ex, ey) > r + .8 else NIGHT[1] if lid < 1.1 and abs(ex) < r - 1 else GOLD[2] if lid < 2.2 and abs(ex) < r - 2 else pal[3] if ey < 0 else pal[2]
            elif vein < .75 and dist > 6:
                c = pal[0] if dist < 45 else pal[1]
            elif d < rim + 8.5 - bow * 9 and dist > 24:
                c = pal[4]
            elif d < rim + 10 - bow * 9 and dist > 24:
                c = pal[1]
            else:
                # Drei ruhige Zonen vom dunklen Ansatz zum hellen Rand, die Grenze folgt den Schuppen
                step = dist + bow * 9
                c = pal[1] if step < 20 else pal[2] if step < 54 else pal[3]
                if int(px + py * 2) % 11 == 0 and int(px - py) % 7 == 0:
                    c = pal[2] if c == pal[3] else pal[3] if c == pal[2] else pal[2]
        cells[x, y] = c
        return c
    return pick


def wing_eye(r):
    """Offenes Flügelauge aus klaren Ringen."""
    def pick(face, x, y, w, h):
        if face not in ('front', 'back'):
            return None
        if face == 'back':
            x = w - 1 - x
        dx, dy = x + .5 - w / 2, y + .5 - h / 2
        d = math.hypot(dx, dy) / r
        if d > 1:
            return None
        if d > .84:
            return NIGHT[0]
        if d > .72:
            return EYE['rust']
        if d > .46:
            return EYE['bright'] if dx + dy < -r * .15 else EYE['amber']
        if math.hypot(dx + r * .12, dy + r * .14) < r * .2:
            return EYE['white']
        return EYE['black']
    return pick


def lit(pick):
    """Leuchtet: Iris und Lichtpunkt."""
    def glow(*a):
        c = pick(*a)
        return c if c in (EYE['amber'], EYE['bright'], EYE['white'], EYE['rust']) else None
    return glow


def queen():
    f = Figure('night_queen', 256)
    f.part('body', at=(0, 46, 0))   # Drehpunkt in der Körpermitte
    f.box('body', 17, 18, 15, 0, -5, 0, fur)
    f.part('collar', 'body', (0, 9, 0))
    f.box('collar', 26, 6, 21, 0, 2, 0, fur)
    f.box('collar', 22, 6, 18, 0, -3, .5, fur)
    last = 'body'
    for i in range(5):
        last = f.part('tail%d' % i, last, (0, -5 if i == 0 else -8, 0 if i == 0 else -1))
        w = 15 - i * 2
        f.box(last, w, 9, w - 2, 0, -8, 0, gold if i % 2 else night)
    f.part('head', 'body', (0, 16, 3))
    f.box('head', 16, 13, 14, 0, 0, 0, head)
    for s, n in ((-1, 'r'), (1, 'l')):
        f.box('head', 5, 8, 9, s * 6.4, 2.5, 3.2, eyeball, eyeball_glow, mirror=s > 0)
        f.part('antenna_' + n, 'head', (s * 4, 14, 3), (.25, 0, s * -.5))
        f.box('antenna_' + n, 18, 30, 0, s * 2, 0, 0, antenna, mirror=s < 0)
        f.part('wing_' + n, 'body', (s * 7, 5, -6))
        f.box('wing_' + n, 104, 74, 0, s * 52, -20, 0, upper, mirror=s < 0)
        f.part('eye_' + n, 'wing_' + n, (s * 66, 23, 0))
        f.part('hind_' + n, 'body', (s * 7, 2, -7.5))
        f.box('hind_' + n, 66, 84, 0, s * 33, -82, 0, lower, mirror=s < 0)
        f.part('hind_eye_' + n, 'hind_' + n, (s * 39, -23, 0))
        # Je eine Ebene nach vorn und hinten, jede nur einseitig bemalt, sonst flimmern sie.
        for k, z in enumerate((.35, -.35)):
            f.box('eye_' + n, 38, 38, 0, 0, -19, z, *big[k], mirror=s < 0)
            f.box('hind_eye_' + n, 26, 26, 0, 0, -13, z, *small[k], mirror=s < 0)
        for i in range(3):
            leg = f.part('leg_%s%d' % (n, i), 'body', (s * 7, 5 - i * 4, 6 - i * 3), (-.7 + i * .25, 0, s * (.9 - i * .12)))
            f.box(leg, 3, 17, 3, 0, -16, 0, blue)
            foot = f.part('foot_%s%d' % (n, i), leg, (0, -16, 0), (.8, 0, s * -.7))
            f.box(foot, 2, 16, 2, 0, -15, 0, gold)
    f.part('crown', 'head', (0, 12, 0))
    f.box('crown', 18, 4, 16, 0, 0, 0, gold)
    for x, k in ((-7, 5), (-3.5, 8), (0, 12), (3.5, 8), (7, 5)):
        f.box('crown', 3, k, 3, x, 4, 6.5, gold)
    f.box('crown', 4, 4, 2, 0, 3, 8.2, gem, gem)
    return f


RAYS = [-1.28, -.98, -.72, -.46, -.2, .02]
upper = wing(UPPER, (0, 62), (66, 31), 17, MINT, RAYS, 1)
lower = wing(LOWER, (0, 4), (39, 25), 11.5, SILK, [.08, .42, .76, 1.08, 1.4], 2)
one_sided = lambda pick, only: lambda face, *a: pick(face, *a) if face == only else None
big, small = [[(one_sided(e, s), one_sided(lit(e), s)) for s in ('front', 'back')] for e in (wing_eye(18.5), wing_eye(12.5))]

MOTH = ['.....ooooo.', '...oogsssgo', '.oogsssSSgo', 'ogssSeeSSgo', 'gsssSekSsgo', 'osssSSSsgo.', '.ogsssssgo.', '.oggsssgo..', '..oogggo...', '....ooo....']


def moth_wing(face, x, y, w, h):
    if face not in ('top', 'bottom') or y >= len(MOTH):
        return None
    return {'o': NIGHT[2], 'g': GOLD[2], 's': MINT[2], 'S': MINT[4], 'e': EYE['amber'], 'k': EYE['black']}.get(MOTH[y][x])


def moth_feeler(face, x, y, w, h):
    return (GOLD[3] if x == 1 else GOLD[2] if y % 2 == 0 else None) if face in ('front', 'back') else None


def moth_head(face, x, y, w, h):
    if face == 'front' and x in (0, 3) and y in (1, 2):
        return EYE['bright'] if y == 1 else EYE['black']
    return blue(face, x, y, w, h)


def moth():
    f = Figure('night_moth', 64)
    f.part('body', at=(0, 5, 0))
    f.box('body', 5, 5, 5, 0, -2, 1, fur)
    f.part('tail', 'body', (0, .5, -1.5))
    f.box('tail', 4, 4, 5, 0, -2, -2.5, night)
    f.part('head', 'body', (0, .5, 3.5))
    f.box('head', 4, 4, 3, 0, -2, 1.5, moth_head, lambda f, x, y, w, h: EYE['bright'] if f == 'front' and x in (0, 3) and y == 1 else None)
    for s, n in ((-1, 'r'), (1, 'l')):
        f.part('feeler_' + n, 'head', (s * 1.2, 2, 2), (.4, 0, s * -.5))
        f.box('feeler_' + n, 3, 5, 0, 0, 0, 0, moth_feeler)
        f.part('wing_' + n, 'body', (s * 2, 2.6, 1))
        f.box('wing_' + n, 11, 0, 10, s * 5.5, 0, -.5, moth_wing, mirror=s < 0)
    return f


with open(JAVA, 'w') as h:
    h.write('''package de.derpvpclient.lostchapters.client.silkwood;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Quader und UV-Felder der Königin der Nacht und ihrer Falter. Erzeugt von tools/silkwood-queen-textures.py, nicht von Hand ändern. */
final class QueenLayers {
	private QueenLayers() {}

''' + '\n\n'.join(f().java() for f in (queen, moth)) + '\n}\n')

# Seidenfaden: heller Strang mit dunkler Kante
draw('entity/silkwood/silk_thread', lambda x, y: SILK[4] if x == 1 and y % 8 < 5 else SILK[3] if x in (1, 2) else SILK[1], 4, 16)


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


egg('night_queen', MINT, [EYE['bright'], NIGHT[1]])
egg('night_moth', FUR, [NIGHT[3], GOLD[2]])

# ---------- Items ----------
I = {'o': NIGHT[0], 'n': NIGHT[2], 'g': GOLD[3], 'G': GOLD[1], 'm': MINT[2], 'M': MINT[4], 'l': MINT[3], 'd': MINT[1], 'e': EYE['amber'], 'E': EYE['bright'], 'k': EYE['black'], 'w': EYE['white'], 'h': GOLD[2], 'H': GOLD[0],
     's': SILK[3], 'S': SILK[4], 't': SILK[2], 'T': SILK[1], 'q': TEAL[2], 'Q': TEAL[1], 'W': TEAL[3], 'r': WARM[2], 'R': WARM[3], 'c': WARM[1], 'x': SILK[0]}
FAN = ['.....nnnn.......', '....nggggn......', '...ngMMMlgn.....', '...ngMEElmgn....', '...ngEkwElmg....', '...ngEkkEmmg....', '...ngMEElmm.....', '...ngMllmm......', '....ngmmm.......', '....ngmm........', '....ohg.........', '...ohH..........']


def fan(x, y):
    # Der zweite Flügel ist der gespiegelte erste, im Schatten.
    for a, b, dark in ((x, y, False), (15 - y, 15 - x, True)):
        if a + b < 15 and b < len(FAN) and FAN[b][a] != '.':
            c = FAN[b][a]
            return I[{'M': 'l', 'l': 'm', 'm': 'd', 'g': 'h', 'n': 'o', 'E': 'e'}.get(c, c) if dark and c not in 'ohH' else c]
    if x + y == 15:
        return I['h'] if x in (0, 1) else I['g'] if x in (2, 3, 4) else I['h'] if x < 8 else I['o'] if x < 11 else None
    if (x, y) in ((0, 14), (1, 13), (2, 12)):
        return I['H']
    if (x, y) in ((1, 15), (2, 14), (3, 13), (4, 12)):
        return I['H']
    return None


draw('item/wing_fan', fan)
sprite('item/moon_brooch', ['', '....GGGG........', '...GSSSgG.......', '..GSSsgG........', '..gSsgG.........', '.gSSsG....G.....', '.gSssG...GqG....', '.gSssG..GqWqG...', '.gSstG..GqqQG...', '.gsstgG..GQG....', '..gssthG..G..G..', '..GgsstthGGGhG..', '...GgsstttthG...', '....GGhhhhGG....', '......GGGG......'], I)
sprite('item/cocoon_lantern', ['.......T........', '......xT........', '.......Tx.......', '......TsT.......', '.....TSstT......', '....TSsccsT.....', '....SscrrctT....', '...TSsrRRrtx....', '...TsTcRRctx....', '...TSsrRrTtx....', '...TstcrrctT....', '....TsTcctx.....', '....xttttxx.....', '.....xTTxx......', '......xx........'], I)


# ---------- Blöcke ----------
def cocoon(x, y):
    """Links die Seite mit dem leuchtenden Spalt (8 breit, 11 hoch), rechts Ober- und Unterseite."""
    if x < 8 and y < 11:
        # Schräg gewickelte Seide, durch einen schmalen Riss scheint das Licht.
        slit = {1: (4, 4), 2: (4, 4), 3: (3, 4), 4: (3, 4), 5: (3, 4), 6: (3, 4), 7: (3, 3), 8: (3, 3)}.get(y)
        if slit and slit[0] <= x <= slit[1]:
            return WARM[3] if 3 <= y <= 6 else WARM[2]
        if 3 <= y <= 6 and x in (2, 5):
            return WARM[2] if x == 2 else WARM[1]
        k = (x + y * 2) % 6
        return SILK[1] if k == 0 else SILK[4] if k in (2, 3) and x < 5 else SILK[2] if x > 5 or y > 8 else SILK[3]
    if x >= 8 and y < 8:
        d = max(abs(x - 11.5), abs(y - 3.5))
        return SILK[1] if d > 3 and (x + y) % 3 == 0 else SILK[4] if d < 1 else SILK[3] if d < 3 else SILK[2]
    if y >= 11:
        # Fäden: Aufhängung (0 bis 3) und Standfuß (4 bis 15)
        if x < 4:
            return SILK[3 if (y // 2) % 2 else 2] if x in (1, 2) else None
        return SILK[1 if (x * 2 + y) % 5 == 0 else 2]
    return SILK[2]


draw('block/cocoon_lantern', cocoon)


def glass(on):
    def pick(x, y):
        if x in (0, 15) or y in (0, 15):
            return WARM[1] if on else NIGHT[1]
        if on:
            d = max(abs(x - 7.5), abs(y - 7.5) * .9)
            return WARM[3] if d < 3 else WARM[2]
        return '#3a4270' if 3 <= x - y + 6 <= 4 and x < 11 and y > 2 else '#171a33' if y > 9 else '#1e2241'
    return pick


draw('block/ring_lantern_glass', glass(False))
draw('block/ring_lantern_glass_lit', glass(True))


def frame(x, y):
    # Goldrahmen: glatte Bänder mit Licht oben links und Nieten in den Ecken
    if y in (0, 13):
        return GOLD[4 if y == 0 else 3]
    if y in (1, 14):
        return GOLD[2] if x not in (2, 13) else GOLD[4]
    if y in (2, 15):
        return GOLD[0]
    return GOLD[3 if x % 3 == 0 else 2 if x % 3 == 1 else 1]


draw('block/ring_lantern_frame', frame)
draw('block/ring_lantern_top', lambda x, y: GOLD[1] if x in (1, 14) or y in (1, 14) else GOLD[0] if x in (0, 15) or y in (0, 15) else GOLD[3] if x == 2 or y == 2 else GOLD[2])


def crescent(x, y, cx, cy, r):
    return math.hypot(x + .5 - cx, y + .5 - cy) < r and math.hypot(x + .5 - cx - r * .5, y + .5 - cy + r * .3) > r * .82


def dais_side(x, y):
    if y < 4 or y > 11:
        t = y if y < 4 else y - 12
        joint = t == 3 or x in ((7,) if y < 4 else (3, 11)) and t
        return PURP[4] if t == 0 else PURP[0] if joint else PURP[3] if t == 1 else PURP[2]
    if crescent(x, y, 7.5, 8, 3.6):
        return SILK[4] if x < 7 else SILK[3]
    return PURP[0] if y == 4 else PURP[1] if x < 3 or x > 12 or y == 11 else PURP[2]


def dais_top(x, y):
    d = math.hypot(x - 7.5, y - 7.5)
    if x in (0, 15) or y in (0, 15):
        return PURP[4] if x == 0 or y == 0 else PURP[1]
    if 6 <= d < 7:
        return GOLD[3] if x + y < 15 else GOLD[2]
    if crescent(x, y, 7.5, 8, 4.6):
        return SILK[4] if x < 6 else SILK[3]
    return NIGHT[2] if d < 6 and (x + y) % 5 == 0 and x % 3 == 0 else NIGHT[1] if d < 6 else PURP[3] if (x // 5 + y // 6) % 2 else PURP[2]


draw('block/moon_dais_side', dais_side)
draw('block/moon_dais_top', dais_top)
draw('block/moon_dais_bottom', lambda x, y: PURP[1] if x in (0, 15) or y in (0, 15) else PURP[2])

# ---------- Fächer in der Hand: zwei große Flügel an einem Griff, 32 x 32 ----------
FW = rounded([(16, 24), (12, 19), (4, 14), (0, 7), (3, 1), (9, 0), (14, 4), (16.6, 12)], 2)


def hand_fan(x, y):
    m = min(x, 31 - x)
    if x in (15, 16) and y >= 9:
        return I['g' if x == 15 else 'G'] if y < 30 else I['H']
    if 13 <= x <= 18 and 22 <= y <= 24:
        return I['g'] if y == 22 else I['h'] if y == 23 else I['G']
    if 14 <= x <= 17 and y >= 30:
        return I['h'] if y == 30 else I['G']
    if not inside(FW, m + .5, y + .5):
        return None
    d, e = edge(FW, m + .5, y + .5), math.hypot(m + .5 - 7.5, y + .5 - 7.5)
    if d < 1.1:
        return NIGHT[1]
    if e < 4.4:
        return NIGHT[0] if e > 3.6 else (EYE['bright'] if y < 7 else EYE['amber']) if e > 1.9 else EYE['white'] if m == 7 and y == 6 else EYE['black']
    if d < 2.1:
        return GOLD[3 if y < 12 else 2]
    vein = abs((m - 16) - (y - 25) * .62) < .5 and y > 12
    return MINT[1] if vein else MINT[3] if d > 3.4 or y < 10 else MINT[4]


draw('item/wing_fan_in_hand', hand_fan, 32, 32)

# ---------- Mondbrosche am Körper, auf der Textur der getragenen Artefakte ----------
worn = Image.open(os.path.join(TEX, 'entity', 'artifact_worn.png')).convert('RGBA')
BROOCH = ['.gSS.', 'gSsG.', 'gSGqG', 'gSsGg', '.gsSg']
for y, row in enumerate(BROOCH):
    for x, c in enumerate(row):
        for at in (52 + x, 57 + 4 - x):
            worn.putpixel((at, 58 + y), rgb(I[c]) if c != '.' else (0, 0, 0, 0))
save('entity/artifact_worn', worn)

# ---------- Bossleiste: Flügel links und rechts, Seide als Füllung ----------
BAR = os.path.join(ROOT, 'resourcepacks', 'storm_warden_bar', 'assets', 'lostchapters', 'textures', 'gui', 'sprites', 'boss_bar')
BU = rounded([(34, 17), (28, 7), (18, 1), (6, 0), (1, 4), (4, 12), (12, 18), (34, 21)], 2)
BL = rounded([(34, 17), (14, 18), (10, 23), (14, 28), (17, 34), (21, 33), (22, 27), (30, 24), (34, 21)], 2)
PENDANT = ['ghhGGGGhhG', '.ghqWqqhG.', '..gqqqQG..', '...gqQG...', '....gG....']


def bar_frame(x, y):
    if 34 <= x < 216 and 9 <= y < 14:
        return '#0c1024' if y == 9 else '#141a35'
    if 120 <= x < 130 and 15 <= y < 20 and PENDANT[y - 15][x - 120] != '.':
        return I[PENDANT[y - 15][x - 120]]
    if 33 <= x < 217 and 7 <= y < 16:
        # Nachtblaue Fassung mit Goldfaden, alle 26 Pixel ein Knoten
        knot = (x - 34) % 26 in (0, 1)
        if x in (33, 216):
            return NIGHT[0]
        return {7: GOLD[4] if knot else NIGHT[3], 8: GOLD[2] if knot else NIGHT[1], 14: GOLD[2] if knot else GOLD[1], 15: GOLD[0] if knot else NIGHT[0]}[y]
    m = x if x < 125 else 249 - x
    for poly, pal, eye, r in ((BU, MINT, (13, 8), 4.6), (BL, SILK, (17, 23), 2.9)):
        if inside(poly, m + .5, y + .5):
            d, e = edge(poly, m + .5, y + .5), math.hypot(m + .5 - eye[0], y + .5 - eye[1])
            if d < 1:
                return NIGHT[1]
            if e < r:
                return NIGHT[0] if e > r - .9 else EYE['bright'] if e > r * .42 else EYE['black']
            return GOLD[3] if d < 1.9 else pal[3] if y < eye[1] + 2 else pal[2]
    return None


draw('night_queen_frame', bar_frame, 256, 34, BAR)
for name, pal in (('night_queen_progress', [SILK[0], SILK[2], SILK[3], SILK[4]]), ('night_queen_progress_rage', [EYE['rust'], EYE['amber'], EYE['bright'], EYE['white']])):
    def fill(x, y, pal=pal):
        # Gewebte Seide: schräge Fäden, über die ein Glanz wandert.
        f, r = y // 5, y % 5
        if r == 4:
            return pal[0]
        return pal[3] if (x + r - f * 3) % 24 in (0, 1) else pal[1] if (x + r) % 6 == 0 else pal[2]
    draw(name, fill, 182, 40, BAR)
    with open(os.path.join(BAR, name + '.png.mcmeta'), 'w') as out:
        json.dump({'animation': {'frametime': 3, 'width': 182, 'height': 5}}, out, indent=2)
draw('night_queen_tip', lambda x, y: {2: GOLD[4], 1: GOLD[2], 3: GOLD[1]}.get(x) if abs(y - 4) <= (4 if x == 2 else 2) and 1 <= x <= 3 else None, 5, 9, BAR)
print('Königin der Nacht gemalt')
