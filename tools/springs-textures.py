"""Zeichnet die Block-, Item- und Partikel-Texturen des Heiße-Quellen-Updates. Aufruf: python3 tools/springs-textures.py
Die Figuren hat tools/springs-mobs.py."""
import colorsys
from storm_paint import *

# ---------- Quellstein: heller Sinter in Stufen um zwei Quellschlote, innen steht türkises Wasser ----------
SINTER = ['#77706a', '#8d867e', '#a29b91', '#b9b1a5', '#d3cabb']
OCHRE = ['#a8622f', '#cf8a45', '#e8b56c']
POOL = ['#1f8f8c', '#35bdb0', '#7fe6d4']
VENTS = ((4.5, 4.5, 3.6, 1.0), (12, 12, 3.1, 1.2))


def sinter(x, y):
    # Abstand zum nächsten Schlot, leicht gewellt, damit die Stufen nicht wie Zielscheiben aussehen.
    near = []
    for n, (a, b, r, sy) in enumerate(VENTS):
        dx, dy = (x - a + 8) % 16 - 8, ((y - b + 8) % 16 - 8) * sy
        near.append((math.hypot(dx, dy) / r + .1 * math.sin(3 * math.atan2(dy, dx) + 2 * n), dx + dy))
    d, side = min(near)
    if d < .42:
        return POOL[2 if side < 0 else 1]
    if d < .68:
        return POOL[0] if side < 0 else POOL[1]
    if d < .98:
        return OCHRE[1 if side < 0 else 2]
    if d < 1.22:
        return SINTER[4 if side < 0 else 2]
    if d < 1.5:
        return SINTER[1 if side < 0 else 3]
    return SINTER[3 if (x // 3 + 3 * y) % 7 == 0 else 2]


draw('block/spring_stone', sinter)

# ---------- Papierlaternen ----------
DYES = {'white': '#eee6d2', 'orange': '#e8842c', 'magenta': '#c654bd', 'light_blue': '#6cb4e0', 'yellow': '#f2c73c', 'lime': '#8cc63a', 'pink': '#ec9ab4', 'gray': '#5c6166', 'light_gray': '#a9aaa2', 'cyan': '#2a9a9e',
        'purple': '#8a45b8', 'blue': '#4353b4', 'brown': '#8a5a36', 'green': '#5e8030', 'red': '#c23a30', 'black': '#2f2d35'}
BAMBOO = ['#6b4a22', '#8c6630', '#b08a45', '#cfab63']


def tone(colour, light, warm=0.0):
    """light: Faktor auf die Helligkeit, warm: Anteil Kerzenlicht."""
    r, g, b = (v / 255 for v in rgb(colour)[:3])
    h, l, s = colorsys.rgb_to_hls(r, g, b)
    r, g, b = colorsys.hls_to_rgb(h, max(0, min(1, l * light)), s)
    r, g, b = r + (1 - r) * warm, g + (.86 - g) * warm, b + (.5 - b) * warm
    return tuple(int(max(0, min(1, v)) * 255 + .5) for v in (r, g, b))


def paper(colour, lit):
    # Fünf Töne, waagerechte Bambusrippen, die Kerze scheint unten in der Mitte durch.
    def f(x, y):
        if x > 9 or y > 10:
            return None
        rib = y in (3, 7)
        edge = x in (0, 9)
        if lit:
            d = math.hypot((x - 4.5) * 1.0, (y - 7) * .8)
            k = 0 if d < 1.7 else 1 if d < 3.2 else 2 if d < 5 else 3
            if rib:
                k = min(3, k + 1)
            if edge:
                k = 3
            return tone(colour, (1.35, 1.25, 1.12, .98)[k], (.72, .46, .24, .1)[k])
        k = 1 if rib else 2 if edge and x == 9 or y == 10 else 4 if x in (1, 2) and y in (0, 1, 2, 4, 5) else 3
        return tone(colour, (.6, .74, .84, 1, 1.1)[k])
    return f


for name, colour in DYES.items():
    draw(f'block/{name}_paper_lantern', paper(colour, False))
    draw(f'block/{name}_paper_lantern_lit', paper(colour, True))


def ring(lit):
    # Oben Bambusring mit Kreuz, darin die Öffnung; Zeile 11 ist der Ring von der Seite.
    def f(x, y):
        if y == 11 and x < 10:
            return BAMBOO[1 if x in (0, 9) else 3 if x in (2, 3, 6) else 2]
        if x > 9 or y > 9:
            return None
        m = max(abs(x - 4.5), abs(y - 4.5))
        if m > 4:
            return BAMBOO[3 if x + y < 9 else 1]
        if m > 3:
            return BAMBOO[2 if x + y < 9 else 0]
        if x in (4, 5) and y in (4, 5):
            return '#fff3c4' if lit else '#e9e0c8'
        if x in (4, 5) or y in (4, 5):
            return BAMBOO[1]
        return ('#ffb648' if m < 2 else '#e08a30') if lit else ('#2c2118' if x + y < 9 else '#3a2c20')
    return f


draw('block/paper_lantern_ring', ring(False))
draw('block/paper_lantern_ring_lit', ring(True))
draw('block/paper_lantern_cord', lambda x, y: BAMBOO[(x + y) % 2] if x < 2 and y < 2 else None)

# ---------- Steinlaterne: verwitterter Stein, etwas Moos auf dem Dach ----------
STONE = ['#5b5f62', '#6f7476', '#84898a', '#9a9f9e', '#b1b5b2']
MOSS = ['#4d6330', '#64803c', '#7d9a4c']


def hewn(x, y):
    # Grob behauen: kurze schräge Schläge.
    k = (x + 2 * y) % 7
    return STONE[1 if k == 0 and (x // 3 + y) % 2 else 3 if k in (1, 2) and (x // 4 + y // 2) % 2 else 2]


def roof(x, y):
    if y >= 13:
        # Rand von der Seite.
        return MOSS[1 if x % 5 else 0] if y == 13 + (x % 6 == 4) and x % 6 in (2, 3, 4) else STONE[3 if y == 14 else 1]
    m = max(abs(x - 7.5), abs(y - 7.5))
    if rnd(x // 3, y // 3, 12) < .3 and rnd(x, y, 5) < .8:
        return MOSS[2 if x + y < 14 else 1]
    if m > 6 and x + y < 15 or m > 3 and m < 4 and x + y < 15:
        return STONE[4]
    if m > 6 or m > 3 and m < 4:
        return STONE[1]
    return STONE[3 if x + y < 15 else 2]


def light(x, y):
    # Vier Fenster zu 6 x 4 mit Mittelstrebe.
    if x > 5 or y > 3:
        return None
    if x in (0, 5) or y == 0:
        return STONE[2 if x == 0 or y == 0 else 1]
    return '#fff2bf' if y == 2 and x in (2, 3) else '#ffc65a' if y > 1 else '#f09a38'


draw('block/stone_lantern', hewn)
draw('block/stone_lantern_roof', roof)
draw('block/stone_lantern_light', light)

# ---------- Dampf: weiche, blockige Wölkchen ----------
PUFFS = (['..aaaa..', '.abbbba.', 'abbccbba', 'abccccba', 'abbccbba', 'aabbbba.', '.aaabba.', '...aaa..'],
         ['........', '..aaaa..', '.abbbaa.', 'aabccbba', 'abbccbba', '.abbbba.', '..aaaa..', '........'],
         ['.aaa....', 'abbbaa..', 'abccbba.', 'abccccba', 'aabbccba', '.aabbba.', '...aaaa.', '........'])
for i, rows in enumerate(PUFFS):
    sprite('particle/steam_%d' % i, rows, {'a': '#dfeaf0', 'b': '#eef5f8', 'c': '#ffffff'}, 8, 8)

# ---------- Wirkung „Wohlig warm“: Tropfen warmen Wassers mit drei Dampfschwaden ----------
sprite('mob_effect/warmth', [
    '..................',
    '....d....d....d...',
    '...de...de...de...',
    '...de...de...de...',
    '....de...de...de..',
    '....de...de...de..',
    '...de...de...de...',
    '...d....d....d....',
    '..................',
    '.0000000000000000.',
    '.0344334433443330.',
    '..03222222222210..',
    '..01222222222110..',
    '...011222222110...',
    '....0111111110....',
    '.....00000000.....',
    '....0aabbbbaa0....',
    '.....00000000.....'], {'0': '#1c5f63', '1': '#249a96', '2': '#35c4b6', '3': '#6fe3d2', '4': '#c9fff2', 'd': '#f7e3cf', 'e': '#ffffff', 'a': '#8a5a36', 'b': '#b57c4c'}, 18, 18)

# ---------- Marderhundfleisch: rundes Schulterstück mit Fettrand, darin der Knochenring ----------
MEAT = [
    '................',
    '................',
    '....000000......',
    '..004ff44f000...',
    '.0ff33332334f0..',
    '.0f3322222233f0.',
    '0f33220bb022330.',
    '0432220ddb0223f0',
    '04322b0ddb02230.',
    '0f33220bb022330.',
    '.043322222233f0.',
    '.0f433223333f0..',
    '..0fff4334f400..',
    '...000ffff00....',
    '......0000......',
    '................']
sprite('item/raw_tanuki', MEAT, {'0': '#6a2531', '2': '#a8414a', '3': '#c75c5d', '4': '#df8079', 'f': '#f3d3bd', 'b': '#efe4cb', 'd': '#c7a08a'})
roast = [list(r) for r in MEAT]
# Grillstreifen quer über das Stück, der Fettrand wird knusprig.
for x in range(16):
    for y in range(16):
        if roast[y][x] in '234' and (x + y) % 5 == 0:
            roast[y][x] = '1'
        elif roast[y][x] == 'f' and (x * 3 + y) % 4 == 0:
            roast[y][x] = 'g'
sprite('item/cooked_tanuki', [''.join(r) for r in roast], {'0': '#3a1c0d', '1': '#54290f', '2': '#8a4b22', '3': '#a9652f', '4': '#c98545', 'f': '#e2ad62', 'g': '#a96c30', 'b': '#ead9b6', 'd': '#9b7044'})

# ---------- Spawn-Ei: Kopf mit Augenbinde und Blatt ----------
sprite('item/tanuki_spawn_egg', [
    '..........l.....',
    '....llmmmll.....',
    '.k.lmmnnmmml.k..',
    '.kklllmmmlllkk..',
    '.k0022222220 0k.'.replace(' ', '0'),
    '..013333333210..',
    '.01cc33333cc210.',
    '.0kkkk333kkkk10.',
    '.0kewkkckkewk10.',
    '0bkeekkckkeekb0.',
    '0bckkcccccKkcb0.'.replace('K', 'k'),
    '.0bcccnnncccb0..'.replace('nnn', 'ooo'),
    '..0bccooocc00...',
    '...0bbccbb0.....',
    '....000000......',
    '................'], {'0': '#33211a', '1': '#6b4a33', '2': '#8d6647', '3': '#a57d5a', 'c': '#efe1c4', 'b': '#cbb693', 'k': '#3a2a23', 'e': '#0e0a09', 'w': '#f6efe2', 'o': '#17100f', 'l': '#3d7a2a', 'm': '#5ea338', 'n': '#8bcb52'})
