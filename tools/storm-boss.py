"""Texturen des Donnergottes: Körper, Leuchtschicht, Bossleiste mit vier Trommeln, Donnerkeil-Modell. UV-Felder siehe ThunderGodModel.java.
Aufruf: python3 tools/storm-boss.py"""
import json
import os
from storm_paint import Skin, draw, material, rnd, ROOT, save

SKIN = ['#26304a', '#2f3b59', '#3a486a', '#48587e']
SKIND = ['#1c2338', '#242d47', '#2d3856', '#374466']
CLOUD = ['#8f98ab', '#a9b2c4', '#c3cad8', '#e6eaf2']
CLOUDD = ['#6f788d', '#858ea3', '#9aa3b6', '#b3bbca']
FUR = ['#2a1c14', '#3a2a20', '#4a3527', '#5c4331']
COP = ['#8a4630', '#b0593a', '#c96f49', '#e59a70']
PAT = ['#2f6f5e', '#3f8a75', '#57a58c', '#7cc4aa']
HORN = ['#8f8468', '#b3a785', '#cfc4a2', '#e6ddc0']
HIDE = ['#b39c70', '#cdb98f', '#ddcba2', '#ecdfc1']
WOOD = ['#33231a', '#4a3524', '#5b432e', '#6d5239']
GLOW, GLOWH, BLUE = '#ffd86a', '#fff4bc', '#8fe3ff'
SYMBOL = {
    'blue': ('#2f5cb8', '#7fb0f4', {(2, 3), (3, 2), (4, 2), (5, 3), (6, 4), (7, 3), (1, 4), (2, 6), (3, 5), (4, 5), (5, 6), (6, 7), (7, 6), (1, 7)}),
    'yellow': ('#d9960f', '#ffd24a', {(5, 1), (4, 2), (5, 2), (3, 3), (4, 3), (3, 4), (4, 4), (5, 4), (4, 5), (5, 5), (3, 6), (4, 6), (3, 7)}),
    'red': ('#b8322a', '#ff7a5a', {(4, 1), (3, 2), (4, 2), (5, 2), (2, 3), (3, 3), (4, 3), (5, 3), (6, 3), (3, 4), (4, 4), (5, 4), (3, 5), (4, 5), (5, 5), (4, 6), (4, 7)}),
    'green': ('#1f8a68', '#7fe0b4', {(3, 2), (4, 1), (5, 1), (6, 2), (6, 3), (5, 4), (1, 4), (2, 4), (3, 4), (4, 4), (1, 6), (2, 6), (3, 6), (4, 6), (5, 6), (6, 7), (5, 8)}),
}

cloud = lambda s: material(CLOUD, s, 3, 2)
skin = lambda s: material(SKIN, s, 3, 2)
skind = lambda s: material(SKIND, s, 3, 2)
cop = lambda s: material(COP, s, 3, 1)


def copper_patina(seed):
    def pick(face, x, y, w, h):
        c = cop(seed)(face, x, y, w, h)
        return PAT[2] if h > 3 and y == h // 2 and x % 3 != 1 else c
    return pick


def fur(face, x, y, w, h):
    if face in ('top', 'bottom'):
        return FUR[2] if face == 'top' else None
    end = h - 1 - int(rnd(x // 2, 5, len(face)) * 3.4)
    if y > end:
        return None
    return FUR[0] if y == end else FUR[1 + int(rnd(x, y // 3, 7) * 2.99)]


# Blitzadern auf der Brust (je Seite gespiegelt) und die Zacken im Bart.
VEIN = {(3, 2), (3, 3), (4, 4), (4, 5), (3, 6), (4, 7), (4, 8)}
VEINS = VEIN | {(22 - x, y) for x, y in VEIN}
face_eyes = {(1, 2), (2, 2), (3, 2), (1, 3), (2, 3), (3, 3), (6, 2), (7, 2), (8, 2), (6, 3), (7, 3), (8, 3)}


def chest(face, x, y, w, h):
    if face == 'front':
        if (x, y) in VEINS:
            return BLUE
        if y == 8 and 6 < x < 16:
            return SKIN[0]
    return skin(1)(face, x, y, w, h)


def head(face, x, y, w, h):
    if face == 'front':
        if (x, y) in face_eyes:
            return GLOWH if y == 2 else GLOW
        if y == 1 and x not in (4, 5):
            return SKIND[0]
    return skin(3)(face, x, y, w, h)


def fist(face, x, y, w, h):
    if face in ('front', 'left', 'right') and x % 2 == 1 and y > 1:
        return SKIND[0]
    return skind(12)(face, x, y, w, h)


BUCKLE = {(3, 0), (2, 1), (3, 1), (1, 2), (2, 2), (3, 2), (4, 2), (2, 3), (3, 3), (2, 4)}


def hide(color, lit):
    dark, light, sign = SYMBOL[color]

    def pick(face, x, y, w, h):
        if face not in ('front', 'back'):
            return HIDE[0]
        if (x, y) in sign:
            return dark if not lit else light if color != 'yellow' else '#b87400'
        if lit:
            return '#ffffff' if 1 < x < 7 and 1 < y < 7 else '#fff0a8'
        return HIDE[3 if x + y < 5 else 2 if rnd(x // 2, y // 2, 31) > .3 else 1]
    return pick


def torn(face, x, y, w, h):
    """Zerrissenes Fell: schwarzes Loch mit ausgefransten Rändern."""
    if face not in ('front', 'back'):
        return HIDE[0]
    d = abs(x - 4 + (y - 4) * .5) + abs(y - 4) * .35
    if d < 1.6 + rnd(x, y, 33) * 1.3:
        return '#0f0b0a'
    return HIDE[0] if d < 3.2 else HIDE[1]


UV = {}


def build(glow):
    s = Skin(256, 128)

    def box(name, u, v, w, h, d, pick):
        UV[name] = (u, v, w, h, d)
        if not glow:
            s.box(u, v, w, h, d, pick)
    box('chest', 0, 0, 23, 11, 13, chest)
    box('belly', 72, 0, 16, 6, 10, skind(2))
    box('belt', 124, 0, 20, 9, 12, fur)
    box('buckle', 188, 0, 6, 5, 1, lambda f, x, y, w, h: GLOW if f == 'front' and (x, y) in BUCKLE else cop(4)(f, x, y, w, h))
    box('leg', 0, 24, 7, 9, 7, skind(5))
    box('foot', 28, 24, 8, 3, 9, cop(6))
    box('shoulder', 62, 24, 9, 5, 14, material(CLOUDD, 7, 3, 2))
    box('shoulder2', 108, 24, 7, 3, 10, cloud(8))
    box('head', 142, 24, 10, 9, 9, head)
    box('brow', 180, 24, 11, 2, 2, material(CLOUDD, 9, 2, 1))
    box('nose', 206, 24, 3, 3, 2, skin(10))
    box('cap', 0, 43, 12, 4, 10, cloud(11))
    box('cap2', 44, 43, 9, 3, 8, cloud(12))
    box('hair', 78, 43, 12, 8, 3, material(CLOUDD, 13, 2, 3))
    box('beard1', 108, 43, 11, 4, 4, cloud(14))
    box('beard2', 138, 43, 10, 4, 4, cloud(15))
    box('beard3', 166, 43, 7, 4, 4, material(CLOUDD, 16, 2, 2))
    box('beard4', 188, 43, 4, 3, 3, material(CLOUDD, 17, 2, 2))
    box('whisker', 202, 43, 3, 4, 3, material(CLOUDD, 18, 2, 2))
    box('horn1', 214, 43, 6, 4, 4, material(HORN, 19, 2, 4))
    box('horn2', 234, 43, 3, 6, 3, material(HORN, 20, 3, 2))
    box('horn3', 246, 43, 2, 3, 2, lambda f, x, y, w, h: CLOUD[3] if y < 2 else CLOUD[2])
    box('upperarm', 0, 57, 7, 11, 7, skin(21))
    box('forearm', 28, 57, 8, 10, 8, skind(22))
    box('cuff', 60, 57, 9, 5, 9, copper_patina(23))
    box('fist', 96, 57, 8, 5, 8, fist)
    box('stick', 128, 57, 2, 2, 17, lambda f, x, y, w, h: WOOD[1 + (x + y) % 2])
    box('mallet', 166, 57, 5, 5, 5, cloud(24))
    box('arc', 186, 57, 2, 8, 2, material(PAT, 25, 2, 2))
    box('frame1', 194, 57, 12, 9, 5, cop(26))
    box('frame2', 228, 57, 9, 12, 5, cop(27))
    for i, c in enumerate(SYMBOL):
        box('hide_' + c, i * 30, 78, 9, 9, 6, hide(c, False))
        box('lit_' + c, i * 30, 94, 9, 9, 6, hide(c, True))
        if glow:
            s.box(i * 30, 94, 9, 9, 6, hide(c, True))
    box('torn', 120, 78, 9, 9, 6, torn)
    # Bartblitz
    marks = {'beard2': {(5, 0), (6, 0), (5, 1), (4, 2), (5, 2), (6, 3)}, 'beard3': {(4, 0), (3, 1), (3, 2)}, 'shoulder': {(5, 1), (4, 2), (5, 3)}}
    for name, spots in marks.items():
        u, v, w, h, d = UV[name]
        s.box(u, v, w, h, d, lambda f, x, y, bw, bh, spots=spots: GLOW if f == 'front' and (x, y) in spots else None)
    if glow:
        for name, spots, col in (('head', face_eyes, None), ('chest', VEINS, BLUE), ('buckle', BUCKLE, GLOW)):
            u, v, w, h, d = UV[name]
            s.box(u, v, w, h, d, lambda f, x, y, bw, bh, spots=spots, col=col: (col or (GLOWH if y == 2 else GLOW)) if f == 'front' and (x, y) in spots else None)
    s.save('thunder_god' + ('_glow' if glow else ''))


build(False)
build(True)

# ---------- Bossleiste ----------
BAR = os.path.join(ROOT, 'resourcepacks', 'storm_warden_bar', 'assets', 'lostchapters', 'textures', 'gui', 'sprites', 'boss_bar')
FACE = ['..o................o..', '.obo..............obo.', '.obbo............obbo.', '..obbooooooooooooobbo.'[:22], '...oobcdddcddddcbboo..', '....ocddddddddddddo...', '....obaaaaaaaaaabo....', '....osyyyssssyyyso....', '....osywyssssywyso....', '....occcssssssccco....', '....obddcccccdddbo....', '.....occdddddcco......', '......obccccbo........', '.......oobboo.........']
FPAL = {'o': '#2a3044', 'b': HORN[2], 'a': SKIND[1], 'c': CLOUD[1], 'd': CLOUD[3], 's': SKIN[2], 'y': GLOW, 'w': '#ffffff'}


def frame(x, y):
    if 34 <= x < 216 and 9 <= y < 14:
        return '#060606' if y == 9 else '#121110'
    fx, fy = x - 114, y - 15
    if 0 <= fy < len(FACE) and 0 <= fx < len(FACE[fy]) and FACE[fy][fx] != '.':
        return FPAL[FACE[fy][fx]]
    if 32 <= x < 218 and 7 <= y < 16:
        if y in (7, 15):
            return '#1e3f38'
        if y in (8, 14) or x in (32, 33, 216, 217):
            seg = (x - 34) % 36
            return COP[2 if y == 8 else 1] if seg in (0, 1, 2) or x < 34 or x > 215 else PAT[2 if y == 8 else 1]
    # Wolken hängen links und rechts vom Gesicht unter der Leiste, darunter kleine Blitze.
    if y >= 16:
        for cx, r in ((52, 4), (62, 5), (72, 4), (86, 4), (96, 5), (106, 7)):
            for mx in (cx, 249 - cx):
                d = ((x - mx) ** 2 + ((y - 15) * 1.15) ** 2) ** .5
                if d < r:
                    return CLOUD[3] if d < r - 2 else CLOUD[2]
                if d < r + .9:
                    return '#5c6478'
        for bx in (62, 97):
            for mx, sg in ((bx, 1), (249 - bx, -1)):
                if ((x - mx) * sg, y) in {(1, 21), (0, 22), (1, 22), (0, 23), (1, 24), (0, 25)}:
                    return GLOW
    return None


draw('thunder_god_frame', frame, 256, 34, BAR)
for i, (c, (dark, light, sign)) in enumerate(SYMBOL.items()):
    for broken in (False, True):
        def drum(x, y, sign=sign, dark=dark, broken=broken):
            if x in (0, 15) and y in (0, 15):
                return None
            if x in (0, 15) or y in (0, 15):
                return '#3f1d12'
            if x in (1, 2, 13, 14) or y in (1, 2, 13, 14):
                return (COP[3] if x + y < 14 else COP[1]) if not broken else COP[1] if x + y < 14 else COP[0]
            if broken:
                return '#0f0b0a' if abs(x + y - 15) < 2 + rnd(x, y, 9) * 1.5 else HIDE[0]
            return dark if (x - 4, y - 4) in sign else HIDE[3] if x + y < 12 else HIDE[2]
        draw('thunder_god_drum_%s%s' % (c, '_broken' if broken else ''), drum, 16, 16, BAR)
for name, pal in (('thunder_god_progress', ['#7a4a08', '#b8780f', '#f2b82e', '#fff2b0']), ('thunder_god_progress_rage', ['#1c4a78', '#2f7fb8', '#6fc8f0', '#e8fbff'])):
    frames = 6

    def fill(x, y, pal=pal):
        f, r = y // 5, y % 5
        # Eine Zickzacklinie läuft durch die Füllung.
        zig = abs((x + f * 2) % 12 - 6)
        line = 1 + round(zig / 3)
        return pal[3] if r == line else pal[0] if r == 4 else pal[2] if r < line else pal[1]
    draw(name, fill, 182, 5 * frames, BAR)
    with open(os.path.join(BAR, name + '.png.mcmeta'), 'w') as out:
        json.dump({'animation': {'frametime': 2, 'width': 182, 'height': 5}}, out, indent=2)
draw('thunder_god_tip', lambda x, y: {(2, 0): GLOW, (3, 1): GLOW, (2, 2): GLOWH, (1, 3): GLOWH, (2, 3): '#ffffff', (2, 4): '#ffffff', (3, 4): GLOWH, (2, 5): '#ffffff', (1, 6): GLOWH, (2, 7): GLOW, (3, 8): GLOW}.get((x, y)), 5, 9, BAR)

# ---------- Donnerkeil in der Hand: geschliffener Blitz aus Glas, Kupferfassung, Patina-Zacken; 32x32 für das Quadermodell ----------
GLASS = ['#9fc7d2', '#c4e2e6', '#e8f6f2', '#ffffff']


def wedge(x, y):
    if y < 16:
        if x < 16:
            v = (x * 2 + y) % 9
            return '#f7dc93' if v == 0 or (v == 1 and rnd(x // 2, y // 2, 41) > .5) else GLASS[1 + int(rnd(x // 3, y // 3, 42) * 2.99)]
        return PAT[int(rnd(x // 2, y // 2, 43) * 3.99)]
    return COP[1 + int(rnd(x // 3, y // 2, 44) * 2.99)] if x < 16 else WOOD[1 + (x // 2) % 3]


draw('item/thunder_wedge_in_hand', wedge, 32, 32)
print('Donnergott-Texturen geschrieben.')
print({k: v[:2] for k, v in UV.items()})
