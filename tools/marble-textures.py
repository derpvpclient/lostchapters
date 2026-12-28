"""Texturen des Marmors: kühles Hellgrau mit breiten, weichen Schwaden, die von Block zu Block weiterfließen.
Aufruf: python3 tools/marble-textures.py (braucht Pillow)"""
import os
from math import cos, exp, pi, sin
from PIL import Image

OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../src/main/resources/assets/lostchapters/textures/block/')
# hell nach dunkel: Kante, Licht, Stein, Schatten, dunkle Stelle, weiche Fuge, Fuge
TONES = {'O': 'eef2f2', 'o': 'e0e5e5', '.': 'd6dbdc', ',': 'c8cfd1', '-': 'b8c0c4', '#': 'a5aeb3', 'X': '8a949a'}

# Feine schräge Striche als Grund, o hell, . Stein, , dunkel.
GRAIN = '''
..oo..,,...oo...
.oo..,,...oo..,.
oo..,,...o...,,.
o......oo...,,..
..,,..oo......oo
.,,..oo...oo.oo.
.,......,,oo..o.
...oo..,,o.....,
..oo..,,....,,..
.oo........,,..o
.o...oo...,,..oo
...,oo...oo..oo.
..,,o...oo...o..
.,,....oo..,....
.....,,...,,...o
...o.,...,,..oo.'''.split()

def marbling(wide, thin):
    """Schräge Schwaden ohne Naht über dem feinen Grund: ein breites, weiches Band und ein schmales, blasses."""
    g = []
    for y in range(16):
        row = []
        for x in range(16):
            u, v = 2 * pi * x / 16, 2 * pi * y / 16
            t = (x + y) / 16 + 0.07 * sin(u - v) + 0.035 * sin(2 * u - 2 * v + 1)
            near = lambda at: abs((t - at + 0.5) % 1 - 0.5)
            swell = 0.8 + 0.2 * cos(u - v - 1)
            d = wide * swell * exp(-(near(0.35) / 0.12) ** 2) + thin * exp(-(near(0.80) / 0.05) ** 2) * (1.7 - swell)
            row.append('o.,-#'[max(0, min(4, round('o.,'.index(GRAIN[y][x]) * 0.55 + d * 3)))])
        g.append(row)
    return g

SMOOTH = marbling(0.75, 0.35)
RAW = marbling(1.05, 0.75)

def pixels(g):
    return [r[:] for r in g]

def bevel(g, x0, y0, x1, y1, light='O', dark='#'):
    """Kante wie bei polierten Steinen: oben und links hell, unten und rechts dunkel."""
    for x in range(x0, x1 + 1): g[y0][x], g[y1][x] = light, dark
    for y in range(y0, y1 + 1): g[y][x0], g[y][x1] = light, dark
    g[y1][x0] = g[y0][x1] = '.'

def save(name, g):
    im = Image.new('RGB', (16, 16))
    for y in range(16):
        for x in range(16):
            c = TONES[g[y][x]]
            im.putpixel((x, y), tuple(int(c[i:i + 2], 16) for i in (0, 2, 4)))
    im.save(OUT + name + '.png')

save('raw_marble', pixels(RAW))
save('marble', pixels(SMOOTH))

# Poliert: glatte Platte mit einer weichen Kante.
g = pixels(SMOOTH); bevel(g, 0, 0, 15, 15); save('polished_marble', g)

# Ziegel: zwei Reihen langer Quader, um einen halben Stein versetzt.
def bricks(cracks=()):
    g = pixels(SMOOTH)
    for y0, start in ((0, 0), (8, 8)):
        for dy in range(8):
            for dx in range(16):
                x = (start + dx) % 16
                if dy == 0 or dx == 0: g[y0 + dy][x] = 'O'
                if dy == 6 and 0 < dx < 15: g[y0 + dy][x] = ','
                if dy == 7 or dx == 15: g[y0 + dy][x] = '#'
    for x, y in cracks: g[y][x] = 'X'
    return g
save('marble_bricks', bricks())
save('cracked_marble_bricks', bricks([(4, 0), (4, 1), (5, 2), (5, 3), (4, 4), (3, 5), (12, 6), (12, 5), (11, 4),
    (2, 8), (2, 9), (3, 10), (3, 11), (2, 12), (11, 14), (11, 13), (10, 12), (10, 11)]))

# Gemeißelt: zwei ineinanderliegende, vertiefte Quadrate.
g = pixels(SMOOTH); bevel(g, 0, 0, 15, 15)
bevel(g, 3, 3, 12, 12, light='#', dark='O')
bevel(g, 5, 5, 10, 10)
save('chiseled_marble', g)

# Säule: vier weiche Rillen an der Seite, Ring oben.
g = [list('.oo-' * 4) for _ in range(16)]
save('marble_pillar', g)
g = pixels(SMOOTH); bevel(g, 0, 0, 15, 15); bevel(g, 3, 3, 12, 12, light='#', dark='O')
save('marble_pillar_top', g)
