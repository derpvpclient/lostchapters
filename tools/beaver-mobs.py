"""Biber, Otter und Floß: Quader, Haut und Netz an einer Stelle. Schreibt textures/entity/* und BeaverMeshes.java.
Aufruf: python3 tools/beaver-mobs.py [Ordner für Vorschaubilder]"""
import sys
from caravan_mesh import Model, preview, write
from storm_paint import rnd

BROWN = ['#4a2a18', '#5e3620', '#744529', '#8a5635']
PALE = ['#7a5233', '#8f6340', '#a5764e', '#ba8b61']
SCALE = ['#2b211f', '#392c29', '#483936', '#594845']
PAW = ['#2c1d16', '#3a271d', '#493226', '#5a4031']
OTTER = ['#3f2c20', '#523a2a', '#674a36', '#7d5c44']
CREAM = ['#bda37c', '#d3bb93', '#e6d2ad', '#f3e5c8']
BARK = ['#4b3a22', '#5c482b', '#6f5836', '#836a43']
WOOD = ['#8d6b3c', '#a98349', '#bf9a5b', '#d3b073']
ROPE = ['#7a6238', '#96794a', '#b1935f', '#c9ad78']
SHELL = ['#232a3d', '#313c55', '#455472', '#6a7c99']
CHEST = ['#5f4318', '#7d5a22', '#99712c', '#b0873a']
EYE, SHINE, NOSE, TEETH = '#17110e', '#f4efe6', '#1f1512', ['#c9c2ae', '#e2dcca', '#f2eee0', '#fdfaf0']


def fur(pal, seed, belly=None):
    """Glattes Fell: ruhige Fläche mit kurzen senkrechten Strichen, Rücken hell, Bauch dunkel oder in eigener Farbe."""
    def pick(face, x, y, w, h):
        lock = rnd(x, y // 3, seed + len(face))
        if face == 'top':
            return pal[2 if rnd(x // 2, y // 3, seed) < 0.3 else 3]
        if face == 'bottom':
            return (belly or pal)[2 if belly and rnd(x // 2, y // 2, seed) > 0.3 else 1]
        if belly and y >= h - 1:
            return belly[1]
        if y == h - 1:
            return pal[0]
        if y == 0:
            return pal[3 if lock > 0.35 else 2]
        return pal[1 if lock < 0.2 else 3 if lock > 0.88 and y < h // 2 else 2]
    return pick


def flat(pal, seed=1):
    def pick(face, x, y, w, h):
        k = {'top': 3, 'bottom': 0}.get(face, 2)
        return pal[max(0, k - (rnd(x // 2, y // 2, seed) < 0.25))]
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


# ---------- Biber: runder Nager mit breitem Kopf, zwei weißen Zähnen und flacher Kelle ----------
def beaver():
    m = Model('beaver', 64)
    body = m.part('body', None, (0, 3, -4))
    body.box(9, 8, 12, 0, -1, 3.5, fur(BROWN, 3))
    body.box(7, 1, 9, 0, 7, 3, fur(BROWN, 5))

    head = m.part('head', body, (0, 4, 9))
    head.box(8, 7, 6, 0, -3, 2.5, deco(fur(BROWN, 7), front=lambda x, y, w, h: EYE if y in (2, 3) and x in (1, w - 2) else None,
                                      side=lambda x, y, w, h: SHINE if x == 0 and y == 2 else EYE if x == 0 and y == 3 else None))
    head.box(5, 3, 2, 0, -2.5, 6, deco(flat(PALE, 2), front=lambda x, y, w, h: NOSE if y == 0 and 1 <= x <= 3 or y == 1 and x == 2 else None))
    head.box(2, 2, 1, 0, -4.2, 6.3, lambda face, x, y, w, h: TEETH[1] if face == 'front' and x == 1 and y else TEETH[3 if face in ('front', 'top') else 1])
    for n, s in (('ear_r', -1), ('ear_l', 1)):
        m.part(n, head, (3 * s, 4, 1), (0, 0, 0)).box(2, 2, 1, 0, -.5, 0, deco(flat(BROWN, 4), front=lambda x, y, w, h: PAW[2] if y == 1 else None), uv='ear')
    # Quer im Maul, nur zu sehen, wenn er Holz trägt.
    m.part('log', head, (0, -3, 6), (0, 0, 0)).box(15, 3, 3, 0, -.5, 1, lambda face, x, y, w, h: WOOD[1 + (0 < x < w - 1 and 0 < y < h - 1)] if face in ('left', 'right') else WOOD[2] if x in (0, w - 1) and y == 1
                                                     else BARK[{'top': 3, 'bottom': 0}.get(face, 2) - (rnd(x // 3, y, 9) < 0.35 and face != 'bottom')])

    def paddle(face, x, y, w, h):
        if face in ('top', 'bottom'):
            if x in (0, w - 1) and y in (0, h - 1):
                return None
            k = 1 if (x + y) % 3 == 0 or (x - y) % 3 == 0 else 2
            return SCALE[k + (face == 'top' and k == 2 and rnd(x, y, 3) > .6)]
        return SCALE[1]
    tail = m.part('tail', body, (0, 1, -2.5), (-.12, 0, 0))
    tail.box(4, 2, 2, 0, -.5, -1, fur(BROWN, 9))
    tail.box(7, 1, 9, 0, 0, -6, paddle)
    for i, (x, z, p) in enumerate(((-3, 0, None), (3, 0, None), (-3, 8, body), (3, 8, body))):
        leg = m.part('leg%d' % i, p, (x, 3 if p is None else 0, z - (4 if p is None else 0)))
        leg.box(3, 3, 3, 0, -3, 0, flat(PAW, 6), uv='leg')
        leg.box(3, 1, 2, 0, -3, 2, flat(PAW, 8), uv='foot')
    m.pack()
    return m


# ---------- Otter: lang, flacher Kopf mit heller Schnauze, heller Bauch ----------
def otter():
    m = Model('otter', 64)
    body = m.part('body', None, (0, 4, 0))
    body.box(5, 4, 13, 0, -2, 0, fur(OTTER, 3, CREAM))
    head = m.part('head', body, (0, .5, 6.5))
    head.box(5, 4, 5, 0, -2, 2.5, deco(fur(OTTER, 5, CREAM), front=lambda x, y, w, h: EYE if y == 1 and x in (0, w - 1) else CREAM[2] if y == 3 else None,
                                       side=lambda x, y, w, h: EYE if x == 0 and y == 1 else CREAM[1] if y >= 3 else None))
    head.box(3, 2, 2, 0, -2, 6, deco(flat(CREAM, 2), front=lambda x, y, w, h: NOSE if y == 0 and x == 1 else None, top=lambda x, y, w, h: NOSE if y == 1 and x == 1 else CREAM[2]))
    # Schnurrhaare: flache Ebene quer durch die Schnauze.
    head.box(9, 2, 0, 0, -2, 5.9, lambda face, x, y, w, h: CREAM[3] if face in ('front', 'back') and (x, y) in ((1, 0), (7, 0), (0, 1), (2, 1), (6, 1), (8, 1)) else None)
    for n, s in (('ear_r', -1), ('ear_l', 1)):
        m.part(n, head, (2.3 * s, 1.5, 1.5)).box(1, 1, 1, 0, 0, 0, flat(OTTER, 4), uv='ear')
    tail = m.part('tail', body, (0, 0, -6.5))
    tail.box(3, 2, 6, 0, -1, -3, fur(OTTER, 7))
    tip = m.part('tail_tip', tail, (0, 0, -6))
    tip.box(2, 1, 5, 0, -.5, -2.5, fur(OTTER, 9))
    for i, (x, z) in enumerate(((-2, -4.5), (2, -4.5), (-2, 4.5), (2, 4.5))):
        leg = m.part('leg%d' % i, body, (x, -1.5, z))
        leg.box(2, 3, 2, 0, -2.5, 0, flat(OTTER, 6), uv='leg')
    m.part('mussel', body, (0, -2, 2.2)).box(3, 2, 2, 0, -2, 0, lambda face, x, y, w, h: SHELL[3 if face == 'top' else 1 + (x + y) % 2])
    m.pack()
    return m


# ---------- Floß: fünf Stämme, zwei Querhölzer mit Seil, Ruder am Heck ----------
def raft():
    m = Model('log_raft', 128)
    deck = m.part('deck', None, (0, 0, 0))

    def log(seed):
        def pick(face, x, y, w, h):
            if face in ('front', 'back'):
                return BARK[1] if x in (0, w - 1) or y in (0, h - 1) else WOOD[1 if x == 2 and y == 2 else 3 if (x + y) % 2 else 2]
            if face == 'bottom':
                return BARK[0]
            along, across = (y, x) if face == 'top' else (x, y)
            k = (3 if face == 'top' else 2) - (rnd(across, along // 5, seed) < .38)
            if face == 'top' and across in (0, w - 1):
                k = 1
            return BARK[k]
        return pick
    for i, (length, shift) in enumerate(((27, 0), (30, .5), (28, -.5), (30, 1), (26, 0))):
        deck.box(5, 5, length, (i - 2) * 5.1, 1, shift, log(i))

    def beam(face, x, y, w, h):
        if face in ('left', 'right'):
            return WOOD[2]
        # Seilwicklung über jeder Fuge.
        if (x + 2) % 5 in (0, 1):
            return ROPE[3 if face == 'top' and (x + 2) % 5 == 0 else 1 if y == h - 1 else 2]
        return BARK[{'top': 3, 'bottom': 0}.get(face, 2)]
    for z in (-9.5, 10.5):
        deck.box(27, 2, 2, 0, 5.4, z, beam, uv='beam')
    oar = m.part('oar', deck, (12, 6.5, -11), (-.5, 0, 0))
    oar.box(1, 1, 24, 0, 0, 0, lambda face, x, y, w, h: WOOD[{'top': 3, 'bottom': 0}.get(face, 1)])
    oar.box(4, 1, 6, 0, 0, -14, lambda face, x, y, w, h: WOOD[2 if face == 'top' and x in (1, 2) else 1])
    m.part('post', deck, (12, 6, -11)).box(2, 3, 2, 0, -.5, 0, flat(BARK, 3))

    def crate(face, x, y, w, h):
        edge = x in (0, w - 1) or y in (0, h - 1)
        if face == 'front' and 5 <= x <= 6 and y < 3:
            return '#d8d8d0' if y < 2 else '#8f8f88'
        if face not in ('top', 'bottom') and y == 3:
            return CHEST[0]
        return CHEST[0 if edge else 2 if face != 'top' else 3] if edge or rnd(x // 4, y, 5) > .3 else CHEST[1]
    m.part('chest', deck, (0, 6, -8)).box(12, 10, 11, 0, 0, 0, crate)
    m.pack()
    return m


if __name__ == '__main__':
    models = [beaver(), otter(), raft()]
    skins = [m.paint() for m in models]
    write(models, 'beaver', 'BeaverMeshes', 'Biberfluss-Figuren', 'beaver-mobs.py')
    if len(sys.argv) > 1:
        for m, s, z in zip(models, skins, (18, 18, 11)):
            preview([m], f'{sys.argv[1]}/{m.name}.png', yaw=-35, pitch=18, scale=z, skins=[s], size=(520, 420), ground=.3)
            preview([m], f'{sys.argv[1]}/{m.name}_2.png', yaw=140, pitch=25, scale=z, skins=[s], size=(520, 420), ground=.3)
