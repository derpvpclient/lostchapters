"""Marderhund, sein Blatt und der weiße Kranich mit roter Kappe. Schreibt textures/entity/* und SpringMeshes.java.
Aufruf: python3 tools/springs-mobs.py [Ordner für Vorschaubilder]"""
import sys
from caravan_mesh import Model, preview, write
from storm_paint import Skin, rnd

COAT = ['#5b3d28', '#735037', '#8d6647', '#a57d5a']
CREAM = ['#b39c7c', '#cbb693', '#dfccaa', '#efe1c4']
MASK = ['#251a16', '#32241d', '#403027', '#503e33']
EYE, SHINE, NOSE = '#0e0a09', '#f6efe2', '#17100f'
LEAF = ['#8f8f8f', '#b4b4b4', '#d6d6d6', '#f4f4f4']
WHITE = ['#b9bfca', '#d5dae2', '#ebeef2', '#fbfcfd']
BLACK = ['#16171c', '#212329', '#2d3038', '#3a3e48']
RED = ['#9c1a1e', '#c92a2a', '#e4473d']
HORN = ['#5d5f4c', '#7b7d62']


def fur(pal, seed, belly=None):
    """Dichtes Fell: Büschel statt einzelner Haare, Rücken hell, Bauch in eigener Farbe."""
    def pick(face, x, y, w, h):
        tuft = rnd(x // 2 + (y // 2) % 2, y // 2, seed + len(face))
        if face == 'top':
            return pal[3 if tuft > .3 else 2]
        if face == 'bottom':
            return (belly or pal)[2 if belly and tuft > .3 else 1]
        if belly and y >= h - 2 + (tuft > .5):
            return belly[2 if y < h - 1 else 1]
        if y == 0:
            return pal[3]
        return pal[1 if tuft < .22 or y == h - 1 else 2]
    return pick


def flat(pal, seed=1):
    def pick(face, x, y, w, h):
        k = {'top': 3, 'bottom': 0}.get(face, 2)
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


# ---------- Marderhund: rundlich, dunkle Augenbinde, heller Backenbart, buschiger Schwanz ----------
def tanuki():
    m = Model('tanuki', 64)
    body = m.part('body', None, (0, 4, -4))
    # Vorn auf der Brust und am Bauch hell, das sieht man, wenn er aufrecht im Bad sitzt.
    body.box(8, 7, 12, 0, 0, 4, deco(fur(COAT, 3, CREAM), bottom=lambda x, y, w, h: COAT[1] if x in (0, w - 1) else CREAM[3 if rnd(x // 2, y // 3, 8) > .35 else 2]))
    head = m.part('head', body, (0, 4.5, 9.5))

    def face(x, y, w, h):
        # Stirn braun, helle Brauen, dunkle Binde, helle Backen.
        if y == 1 and x in (1, 2, 6, 7):
            return CREAM[3]
        if y in (2, 3):
            if x in (1, 7):
                return SHINE if y == 2 else EYE
            return CREAM[2] if x == 4 else MASK[2 if y == 2 else 1]
        if y == 4:
            return MASK[2] if x in (1, 7) else CREAM[3 if 3 <= x <= 5 else 2]
        return CREAM[2] if y == 5 else None

    def cheek(x, y, w, h):
        if y in (2, 3) and x < 3:
            return MASK[1 if x else 2]
        if y == 4 and x < 4 or y == 5 and x < 5:
            return CREAM[2 if y == 4 else 1]
        return None
    head.box(9, 6, 6, 0, -2.5, 2, deco(fur(COAT, 7), front=face, side=cheek, bottom=lambda x, y, w, h: CREAM[1]))
    head.box(3, 2, 2, 0, -2.5, 6, deco(flat(CREAM, 2), front=lambda x, y, w, h: NOSE if y == 0 else MASK[2] if x == 1 else CREAM[2], top=lambda x, y, w, h: NOSE if y == 1 else CREAM[2]))
    # Backenbart: zwei flache Büschel seitlich am Kopf.
    for n, s in (('beard_r', -1), ('beard_l', 1)):
        m.part(n, head, (4.5 * s, -1, 2.5), (0, .5 * s, 0)).box(2, 4, 0, s, -1.8, 0, lambda f, x, y, w, h: None if f not in ('front', 'back') or y == 3 and x == (1 if f == 'front' else 0) else CREAM[2 if y < 2 else 1], uv='beard')
    for n, s in (('ear_r', -1), ('ear_l', 1)):
        m.part(n, head, (3.2 * s, 3.5, 1.5), (0, 0, -.12 * s)).box(3, 2, 1, 0, -.3, 0, deco(flat(MASK, 4), front=lambda x, y, w, h: COAT[2] if x == 1 and y == 1 else None), uv='ear')
    for n, s in (('lid_r', -1), ('lid_l', 1)):
        m.part(n, head, (3 * s, .5, 5.06)).box(1, 2, 0, 0, -1, 0, lambda f, x, y, w, h: MASK[3] if y == 0 else EYE, uv='lid')
    tail = m.part('tail', body, (0, 4, -2), (-.35, 0, 0))
    tail.box(5, 5, 9, 0, -3, -4, deco(fur(COAT, 9), side=lambda x, y, w, h: MASK[1 + (y == 0)] if x >= w - 3 - (y % 2) else None, top=lambda x, y, w, h: MASK[2] if y < 3 + x % 2 else None,
                                     bottom=lambda x, y, w, h: MASK[0] if y < 3 else None, back=lambda x, y, w, h: MASK[1 + (y == 0)]))
    for i, (x, z) in enumerate(((-2.4, 0), (2.4, 0), (-2.4, 8), (2.4, 8))):
        m.part('leg%d' % i, body, (x, 1, z)).box(3, 5, 3, 0, -5, 0, flat(MASK, 6), uv='leg')
    m.pack()
    return m


# ---------- Blatt: zwei leicht geknickte Hälften, Grautöne, im Spiel nach dem Laub gefärbt ----------
HALF = ['...ab', '.aabc', 'aabbc', 'abbbc', 'abbab', 'abbbc', 'aabbc', '.abab', '.aabc', '..aab', '....d']


def leaf():
    m = Model('tanuki_leaf', 32)
    spine = m.part('spine', None, (.6, 24 + 3.85, 1.6), (.06, .5, .05))
    tones = {'a': LEAF[1], 'b': LEAF[2], 'c': LEAF[3], 'd': LEAF[0]}
    for n, s in (('half_r', -1), ('half_l', 1)):
        def half(f, x, y, w, h, s=s):
            if f not in ('top', 'bottom'):
                return None
            c = HALF[h - 1 - y][x if s < 0 else w - 1 - x]
            return tones.get(c)
        m.part(n, spine, (0, 0, 0), (0, 0, .16 * s)).box(5, 0, 11, 2.5 * s, 0, 0, half)
    m.pack()
    return m


# ---------- Kranich mit roter Kappe: weiß, schwarzer Hals mit hellem Nacken. UV-Felder wie in CraneModel ----------
def crane():
    skin = Skin(64, 32)

    def feathers(seed):
        def pick(face, x, y, w, h):
            t = rnd(x // 2, y // 2, seed + len(face))
            return WHITE[1 if face == 'bottom' else 3 if face == 'top' or y == 0 else 2 if t > .25 else 1]
        return pick
    skin.box(0, 0, 6, 6, 10, feathers(1))
    skin.box(32, 0, 2, 10, 2, lambda f, x, y, w, h: WHITE[2] if f == 'back' and y < 6 or y >= 9 else BLACK[2 if f == 'front' and x == 0 else 1])
    skin.box(40, 0, 3, 3, 4, lambda f, x, y, w, h: WHITE[3 if f != 'back' else 2] if f in ('top', 'back') or f in ('left', 'right') and y < 2 and (x if f == 'left' else w - 1 - x) > 1 else
             '#0b0b0e' if f in ('left', 'right') and y == 1 and (x if f == 'left' else w - 1 - x) == 1 else BLACK[1])
    skin.box(40, 8, 1, 1, 5, lambda f, x, y, w, h: HORN[1 if f in ('top', 'left', 'right') else 0])
    skin.box(54, 0, 2, 1, 2, lambda f, x, y, w, h: RED[2 if f == 'top' else 1])
    skin.box(56, 4, 1, 11, 1, lambda f, x, y, w, h: BLACK[2 if y in (5, 6) else 1])
    # Flügel: weiß, die Schwungfedern am hinteren Rand schwarz.
    skin.box(0, 16, 1, 5, 9, lambda f, x, y, w, h: feathers(4)(f, x, y, w, h) if f in ('top', 'front') or f in ('left', 'right') and y < 4 and (x if f == 'left' else w - 1 - x) < 7 - y // 2 else BLACK[1 + (y == 3)])
    skin.box(20, 16, 5, 2, 4, lambda f, x, y, w, h: BLACK[2 if f == 'top' and (x + y) % 3 else 1])
    skin.save('crane_red_crowned')


if __name__ == '__main__':
    models = [tanuki(), leaf()]
    skins = [m.paint() for m in models]
    crane()
    write(models, 'springs', 'SpringMeshes', 'Heiße-Quellen-Figuren', 'springs-mobs.py')
    if len(sys.argv) > 1:
        preview([models[0]], sys.argv[1] + '/tanuki.png', yaw=-35, pitch=18, scale=18, skins=skins[:1], size=(520, 420), ground=.3)
        preview([models[0]], sys.argv[1] + '/tanuki_2.png', yaw=0, pitch=8, scale=18, skins=skins[:1], size=(520, 420), ground=.3)
        preview([models[1]], sys.argv[1] + '/leaf.png', yaw=-20, pitch=50, scale=18, skins=skins[1:], size=(520, 420), ground=2)
