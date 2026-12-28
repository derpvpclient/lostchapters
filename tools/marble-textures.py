"""Texturen des Marmors: ruhiger, kühl weißer Stein mit wenigen blaugrauen Adern.
Jedes Zeichen ist ein Pixel. Aufruf: python3 tools/marble-textures.py (braucht Pillow)"""
import os
from PIL import Image

OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../src/main/resources/assets/lostchapters/textures/block/')
# hell nach dunkel: Licht, Stein, Schatten, helle Ader, Ader, Fuge
TONES = {'o': 'f3f3f1', '.': 'e8e8e6', ',': 'dddfe0', '-': 'c8ccd0', '#': 'abb1b8', 'X': '878d96'}

NATURAL = '''
.,--,,.....ooo..
...,-#-,.....,,,
oo...,,--,...,--
ooo.....,,,..,,.
.....,,...,-,...
..,,-,,....,-,..
,,,,,...oo..,,,.
....,..oooo...,,
-,......ooo.....
#--,.........,,-
,,-#-,...,,--,,,
...,,,,.,--,,...
.oo..,,,,,...oo.
ooo...,-,...oooo
.......,-,...oo.
,,......,,,.....'''

def pixels(text):
    return [list(r) for r in text.split()]

def bevel(g, x0, y0, x1, y1, light='o', dark='-'):
    """Kante wie bei polierten Steinen: oben und links hell, unten und rechts dunkel."""
    for x in range(x0, x1 + 1): g[y0][x], g[y1][x] = light, dark
    for y in range(y0, y1 + 1): g[y][x0], g[y][x1] = light, dark
    g[y1][x0] = g[y0][x1] = '.'

def save(name, g, dull=1.0):
    im = Image.new('RGB', (16, 16))
    for y in range(16):
        for x in range(16):
            c = TONES[g[y][x]]
            im.putpixel((x, y), tuple(round(int(c[i:i + 2], 16) * dull) for i in (0, 2, 4)))
    im.save(OUT + name + '.png')

save('marble', pixels(NATURAL))

# Roh: gebrochene, matte Stücke mit Licht oben und dunkler Bruchkante unten, dazwischen kräftigere Adern.
RAW = '''
,,...,--,,,....,
-,oo..,,#--,,oo.
,.ooo...,-#X-,..
...oo.,...,--#-,
,,...,,,oo..,,,-
--,,,-#,ooo...,,
-#--#X-,.oo..,..
,,--#-,...,,,-,.
.oo,,,...,-#--,.
ooo...,,,-#X-,..
.oo..,-#--#-,.oo
.,..,-X#-,,..ooo
,-,,,--,,.oo..oo
-#-,,,...ooo..,,
#X--,.oo..o..,--
--,,.ooo...,,-#-'''
save('raw_marble', pixels(RAW), dull=0.94)  # ungeschliffen, also matter

# Natürlich: helle Schwaden mit Adern, die über die Blockgrenze weiterlaufen, damit große Flächen ruhig bleiben.
# Poliert: eine einzige klare Ader, sonst glatte Fläche.
POLISHED = '''
................
................
...........,-,..
..........,#,...
.........,-,....
........,#,.....
.......,#,......
.....,,#-,......
....,#--,#,.....
...,-,..,,-,....
..,#,.....,#,...
..,,.......,,...
................
............,,..
................
................'''
g = pixels(POLISHED); bevel(g, 0, 0, 15, 15, dark='#'); save('polished_marble', g)

# Ziegel: zwei Reihen langer Quader, um einen halben Stein versetzt, jeder mit einem kurzen Aderstück.
def bricks(cracks=()):
    g = [['.'] * 16 for _ in range(16)]
    for y0, start in ((0, 0), (8, 8)):
        for dy in range(8):
            for dx in range(16):
                c = '.'
                if dy == 6 or dx == 14: c = ','
                if dy == 0 or dx == 0: c = 'o'
                if dy == 7 or dx == 15: c = '#'
                g[y0 + dy][(start + dx) % 16] = c
    for x, y, c in ((8, 1, ','), (8, 2, '-'), (7, 3, '-'), (6, 4, '-'), (5, 5, ','), (5, 4, ','), (9, 3, ','),
                    (13, 9, ','), (13, 10, '-'), (14, 11, '-'), (15, 12, '-'), (0, 13, ',')):
        g[y][x] = c
    for x, y in cracks: g[y][x] = 'X'
    return g
save('marble_bricks', bricks())
save('cracked_marble_bricks', bricks([(4, 0), (4, 1), (5, 2), (5, 3), (4, 4), (3, 5), (12, 6), (12, 5), (11, 4),
    (2, 8), (2, 9), (3, 10), (3, 11), (2, 12), (11, 14), (11, 13), (10, 12), (10, 11)]))

# Gemeißelt: Rosette mit vier Blättern in einem Rahmen.
CHISELED = '''
................
................
..############..
..#,,,,,,,,,,o..
..#,oo#,,#oo,o..
..#,o.-##-.o,o..
..#,#-.##.-#,o..
..#,,##oo##,,o..
..#,,##oo##,,o..
..#,#-.##.-#,o..
..#,o.-##-.o,o..
..#,oo#,,#oo,o..
..#,,,,,,,,,,o..
..#ooooooooooo..
................
................'''
g = pixels(CHISELED); bevel(g, 0, 0, 15, 15, dark='#'); save('chiseled_marble', g)

# Säule: Kanneluren an der Seite, Ring oben.
g = [list('o.,-o.,-o.,-o.,-') for _ in range(16)]
save('marble_pillar', g)
g = [['.'] * 16 for _ in range(16)]
bevel(g, 0, 0, 15, 15, dark='#')
bevel(g, 3, 3, 12, 12, light='#', dark='o')
save('marble_pillar_top', g)
