"""Zeichnet die Block- und Item-Texturen des Biberfluss-Updates. Aufruf: python3 tools/beaver-textures.py
Die Figuren hat tools/beaver-mobs.py."""
import json
from storm_paint import *

CUT = {'oak': ['#8a6636', '#a98148', '#c39b5e', '#d8b679'], 'birch': ['#a08a58', '#bfa870', '#d8c48c', '#eadba9'], 'spruce': ['#5f4326', '#7a5733', '#956e43', '#ae8656'],
       'alder': ['#8a4a26', '#a96233', '#c57c47', '#db9962']}
REED = ['#3f5a2a', '#557537', '#6f9145', '#8eac58', '#b0c676']
CAT = ['#3f2415', '#5a341d', '#754627', '#8f5b34']
SHELL = ['#171c2c', '#242d44', '#34425f', '#4a5d7e', '#7189a6']


# ---------- Angenagtes Holz: schräge Zahnspuren, je zwei Pixel breit ----------
def gnawed(pal, seed):
    def f(x, y):
        row = y // 4
        k = (x + row * 3 + (y % 4) // 2) % 5
        if y % 4 == 3:
            return pal[0 if rnd(x // 2, row, seed) < .45 else 1]
        return pal[1 if k == 0 else 3 if k == 2 and y % 4 == 0 else 2]
    return f


for i, (wood, pal) in enumerate(CUT.items()):
    draw(f'block/gnawed_{wood}_log', gnawed(pal, 11 + i))


# ---------- Schilf: Halme mit Knoten, schmale Blätter, oben braune Kolben ----------
STALKS = [(2, 0, 3), (5, 1, 0), (8, 0, 6), (11, 1, 2), (14, 0, 7)]   # x, Ton, oberes Ende im oberen Block


def reeds(top):
    px = {}
    for n, (x, tone, end) in enumerate(STALKS):
        for y in range(16):
            if top and y < end:
                continue
            node = (y + n * 3) % 7 == 0
            px[x, y] = REED[4 if node else 2 + tone]
            if not top and y > 11:
                px[x, y] = REED[1 + tone]
        side = 1 if n % 2 else -1
        # Blätter biegen vom Halm weg.
        for start in ((9, 2) if top else (13, 6)):
            start += n % 3
            for s in range(1, 5):
                q = (x + side * (s + 1) // 2 if s < 3 else x + side * 2, start - s)
                if 0 <= q[0] < 16 and 0 <= q[1] < 16 and q not in px and not (top and q[1] < end):
                    px[q] = REED[3 if s > 2 else 1]
        if top and n % 2 == 0:
            for y in range(end, end + 5):
                for a in (0, 1):
                    if x + a < 16:
                        px[x + a, y] = CAT[3 if a == 0 and y < end + 3 else 1 if a else 2]
            if end:
                px[x, end - 1] = REED[3]
    return lambda x, y: px.get((x, y))


draw('block/reeds_bottom', reeds(False))
draw('block/reeds_top', reeds(True))
sprite('item/reeds', [
    '..........dc....',
    '..dc......dcb...',
    '..dc......dcb...',
    '..dcb.....dcb...',
    '..dcb..dc.dcb...',
    '..dcb..dc..G....',
    '...G...dcb.G....',
    '...G...dcb.GH...',
    '.H.G...dcb.G.H..',
    '..HG....G..G.H..',
    '...GH...G.HG....',
    '...G.H..GH.F....',
    '...F.H..G..F....',
    '...F....F..F....',
    '....F...F.F.....',
    '....FEEEFEF.....'], {'b': CAT[0], 'c': CAT[1], 'd': CAT[3], 'E': REED[0], 'F': REED[1], 'G': REED[3], 'H': REED[2]})


# ---------- Muscheln ----------
def shell(x, y):
    # Zuwachsringe laufen quer, das Schloss oben ist hell abgerieben.
    if y < 2:
        return SHELL[4 if x % 5 < 2 else 3]
    return SHELL[{2: 3, 3: 1, 4: 2, 5: 2, 6: 0}.get((y + (x % 6 in (0, 5))) % 7, 3 if x % 6 == 2 else 2)]


draw('block/mussel_bed', shell)
MUS = {'0': SHELL[0], '1': SHELL[1], '2': SHELL[2], '3': SHELL[3], '4': SHELL[4], 'p': '#c9cede', 'q': '#eef0f7', 'a': '#a8481f', 'b': '#d4702f', 'c': '#f09a4a', 'd': '#ffc777',
       'm': '#7c4a1c', 'n': '#b9782e', 'o': '#e0a548', 'r': '#f8d583'}
sprite('item/raw_mussel', [
    '................',
    '.........0000...',
    '.......00qqp10..',
    '......0qqppp10..',
    '.....0qppppp10..',
    '....0qpppbpp10..',
    '....0qpbbcb110..',
    '...0qpbcdcba0...',
    '...0pabccba000..',
    '..00aabbaa04320.',
    '..0100a0004332..',
    '..044310433321..',
    '..0033443332210.',
    '....0022222110..',
    '......000000....',
    '................'], MUS)
sprite('item/cooked_mussel', [
    '................',
    '..000......000..',
    '.0qp10....01pq0.',
    '.0qpp10..01ppq0.',
    '.0qppp1001pppq0.',
    '.0qpppp11ppppq0.',
    '.01ppmnnnnmpp10.',
    '..0pmnorronmp0..',
    '..01morrroom10..',
    '...0morroonm0...',
    '...01mnoonm10...',
    '....01mmmm10....',
    '.....014410.....',
    '......0430......',
    '.......00.......',
    '................'], MUS)

RAW = ['#5f1f2c', '#7e2b38', '#a3434a', '#bd5a5c', '#d27a76', '#eeb0a4']
DONE = ['#3a1c0e', '#552c15', '#774220', '#95572b', '#b5723c', '#dba263']
FAT = ['#a8825f', '#c09a74', '#dcbd95', '#eacfaa', '#f5e2c4', '#fff3df']
CRUST = ['#291409', '#3c2010', '#573018', '#704022', '#8c5732', '#b27c4c']


def loin(name, meat, rim, cooked):
    # Rückenstück vom Otter: lang und geschwungen, ein Fettstreifen läuft außen entlang.
    bow = [(1, 4.4), (3.4, 1.6), (7.2, 2), (11, 5), (14, 9.4), (15, 13.4), (12.6, 15), (9.6, 12.8), (7, 9.4), (4.2, 7.8), (1.6, 7.4)]
    inner = [(2.4, 5), (4.2, 3.4), (7, 4), (10, 6.6), (12.4, 10.2), (13.2, 13), (12.2, 13.4), (10.2, 11.4), (7.8, 8.2), (4.8, 6.6)]
    i = Icon().poly(bow, rim).poly(inner, meat, False)
    if cooked:
        i.over(CRUST[1], (5, 4), (5, 5), (5, 6), (8, 5), (8, 6), (8, 7), (7, 8), (11, 8), (11, 9), (10, 10), (10, 11)).over(DONE[5], (6, 4), (9, 6), (12, 10))
    else:
        i.over(FAT[3], (6, 5), (7, 6), (8, 7), (9, 8), (10, 10), (11, 11)).over(RAW[5], (4, 4), (5, 4))
    i.save(name)


loin('raw_otter', RAW, FAT, False)
loin('cooked_otter', DONE, CRUST, True)

# ---------- Floß ----------
sprite('item/log_raft', [
    '................',
    '..........00....',
    '........00420...',
    '......0043320...',
    '....004332004...',
    '..00433200422r..',
    '.0433200423rr10.',
    '.02200423rr3310.',
    '0yx0423rr332100.',
    '0xy01rr3321004r0',
    '.00yxr332004rr10',
    '..0xy02004rr310.',
    '...000yxrr3310..',
    '.....0xyr3100...',
    '......000yx0....',
    '.........00.....'], {'0': '#3a2a16', '1': '#5c482b', '2': '#6f5836', '3': '#836a43', '4': '#9b8156', 'r': '#c9ad78', 'x': '#a98349', 'y': '#d3b073'})

# Spawn-Ei: Kopf eines Otters, wie die anderen Tiere des Mods.
sprite('item/otter_spawn_egg', [
    '................',
    '..00........00..',
    '.0340000000040..',
    '.033444443333200',
    '..0344444433320.',
    '..0344333333320.',
    '..03e433333e320.',
    '..03e33333.e320.',
    '..033ccnnncc210.',
    'w.03cccnnnccc10w',
    '.w0ccccdnccccd0.',
    'w.0cccddcdccd0.w',
    '..00cccccccd00..',
    '...00ddddddd0...',
    '.....0000000....',
    '................'], {'0': '#33231a', '1': '#3f2c20', '2': '#523a2a', '3': '#674a36', '4': '#7d5c44', 'c': '#e6d2ad', 'd': '#c9b088', 'e': '#17110e', 'n': '#1f1512', '.': None, 'w': '#cdbb98'})
img = Image.open(os.path.join(TEX, 'item/otter_spawn_egg.png'))
img.putpixel((10, 7), rgb('#674a36'))
save('item/otter_spawn_egg', img)

# ---------- Stromschnellen: Schaumstreifen, die in Fließrichtung ziehen; gerade nach unten, schräg nach links unten ----------
STREAKS = {'': [(1, 2, 6), (2, 4, 7), (6, 12, 4), (9, 9, 6), (10, 10, 5), (13, 1, 4)], '_calm': [(3, 6, 4), (12, 13, 6), (13, 14, 5)]}
FRAMES = 8


def foam(diagonal, streaks):
    def f(x, yy):
        frame, y = divmod(yy, 16)
        t = frame * 2
        for sx, sy, length in streaks:
            for k in range(length):
                q = ((sx - sy - k - t) % 16, (sy + k + t) % 16) if diagonal else (sx, (sy + k + t) % 16)
                if (x, y) == q:
                    return (240, 249, 252, 235) if k >= length - 2 else (214, 236, 243, 165) if k else (196, 226, 238, 90)
    return f


for kind, streaks in STREAKS.items():
    for name, diagonal in (('rapids' + kind, False), ('rapids_diagonal' + kind, True)):
        draw('block/' + name, foam(diagonal, streaks), 16, 16 * FRAMES)
        with open(os.path.join(TEX, 'block', name + '.png.mcmeta'), 'w') as h:
            json.dump({'animation': {'frametime': 2}}, h, indent=2)
            h.write('\n')
