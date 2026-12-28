"""Zeichnet die Block- und Item-Texturen des Krähenfelder-Updates. Aufruf: python3 tools/crow-textures.py
Die Figuren und Windspiele hat tools/crow-mobs.py."""
from storm_paint import *

STRAW = ['#7d5a1e', '#9f7629', '#c0963a', '#dbb550', '#f0d57c']
GRAIN = ['#8a6420', '#b0842c', '#d0a53e', '#e6c35c', '#f6dd8a']
TWIG = ['#2e2219', '#443225', '#5c4532', '#775b42', '#93734f']


# ---------- Strohdach: drei Lagen Bündel, unten spitz zugeschnitten und versetzt ----------
def thatch(x, y):
    row, yy = divmod(y, 8)
    q = (x + row * 4) % 8
    cut = (3 if q in (0, 7) else 5 if q in (1, 6) else 6)
    if yy > cut + (rnd(x, row, 5) > .75):
        # Schatten unter dem Bündel, darunter schaut die nächste Lage hervor.
        return STRAW[0 if yy <= cut + 1 else 1]
    if q == 0:
        return STRAW[1]
    k = 2 + (rnd(x, row, 31) > .45) + (yy < 2 and rnd(x, row, 77) > .5) - (rnd(x, row * 2 + yy // 4, 13) < .2)
    return STRAW[max(1, min(4, k))]


draw('block/straw_thatch', thatch)


# ---------- Wildkorn: gebogene Halme, die Ähren hängen über ----------
def grain(seed, stalks):
    px = {}
    for n, (x, top, lean) in enumerate(stalks):
        for y in range(15, top, -1):
            xx = x + (lean if y < top + 5 else 0)
            px[xx % 16, y] = GRAIN[0 if y > 13 else 1 if (y + n) % 5 else 2]
        # Ähre: zwei Pixel breit, Körner versetzt, Spitze zeigt nach unten außen.
        ear = [(0, 0), (1, 0), (0, 1), (1, 1), (0, -1), (1, 2), (2, 1), (2, 2), (2, 3)]
        for i, (dx, dy) in enumerate(ear):
            q = (x + lean + (dx if lean >= 0 else -dx)) % 16, top + dy
            if 0 <= q[1] < 16:
                px[q] = GRAIN[4 if i % 3 == 0 else 3 if i % 3 == 1 else 2]
        if n % 2 == seed % 2:
            for s in range(1, 4):
                q = (x + (s if lean < 0 else -s)) % 16, 11 - s + (s > 2) * 2
                px.setdefault(q, GRAIN[1])
    return lambda x, y: px.get((x, y))


draw('block/wild_grain', grain(0, [(0, 6, 1), (2, 3, 0), (4, 5, -1), (6, 8, 1), (8, 2, 1), (10, 6, -1), (12, 3, 1), (14, 7, 0)]))
draw('block/wild_grain_1', grain(1, [(1, 4, -1), (3, 7, 1), (5, 2, 1), (7, 6, -1), (9, 4, 1), (11, 8, 0), (13, 2, -1), (15, 5, 0)]))


# ---------- Krähennest: Zweige kreuz und quer, innen Stroh ----------
def twigs(x, y):
    a, b = (x + 2 * y) % 7, (x - 2 * y + 32) % 9
    if a == 0:
        return TWIG[4 if (x + y) % 3 else 3]
    if b == 0:
        return TWIG[3]
    return TWIG[1 if (a == 1 or b == 1) else 2 if rnd(x // 2, y, 9) > .4 else 0]


draw('block/crow_nest', twigs)
draw('block/crow_nest_inside', lambda x, y: STRAW[1 + int(rnd((x + y) // 2, (x - y + 32) // 3, 4) * 2.9)])
# Diebesgut: vier Felder von je 4x4 Pixeln: Gold, Smaragd, Kupfer, Silber.
LOOT = {(0, 0): ['#a8741a', '#e2ad2e', '#ffe27a'], (1, 0): ['#137a3c', '#23c264', '#a6f5c0'], (0, 1): ['#8f4a33', '#cf7a56', '#f6b393'], (1, 1): ['#7d8792', '#b9c3cb', '#f4f8fa']}
draw('block/crow_nest_loot', lambda x, y: LOOT[(x // 8, y // 8)][2 if (x % 4, y % 4) in ((0, 0), (1, 0), (0, 1)) else 0 if x % 4 == 3 or y % 4 == 3 else 1])


# ---------- Strohhut ----------
def brim(x, y):
    d = max(abs(x - 7.5), abs(y - 7.5))
    ring = int(d)
    along = (x if abs(y - 7.5) > abs(x - 7.5) else y)
    if d > 6.6 and rnd(x, y, 8) < .25:
        return STRAW[1]
    return STRAW[(3 if ring % 2 else 2) + (along % 4 == ring % 4 and ring % 2) - (d > 6.6)]


draw('item/straw_hat_brim', brim)


def crown(x, y):
    # Oben Geflecht, ganz unten das dunkle Band mit einer Krähenfeder.
    if y in (12, 13, 14, 15):
        return '#5a2620' if y > 13 else '#7d3a2e' if y == 13 else STRAW[1]
    return STRAW[3 if (x // 2 + y) % 2 else 2] if (x + y * 3) % 7 else STRAW[4]


draw('item/straw_hat_crown', crown)
sprite('item/straw_hat_feather', ['.gf', 'ggf', 'gfk', 'gfk', 'gfk', '.k.'], {'f': '#1c1f2b', 'g': '#3c4358', 'k': '#10121a'})
ST = {'0': '#5f4314', '1': STRAW[0], '2': STRAW[1], '3': STRAW[2], '4': STRAW[3], '5': STRAW[4], 'r': '#7d3a2e', 's': '#5a2620', 'f': '#1c1f2b', 'g': '#3c4358', 'k': '#10121a'}
sprite('item/straw_hat', [
    '................',
    '..........kk....',
    '.........kgfk...',
    '....00000kgfk...',
    '...0545430gfk...',
    '..054543430fk...',
    '..045434330k....',
    '..0rrrrrrr0.....',
    '.00srrssss000...',
    '0554545454343300',
    '0454343434333210',
    '.03433323322210.',
    '..002222211200..',
    '....00000000....',
    '................',
    '................'], ST)

# ---------- Vogelscheuche als Item: Kreuz mit Sackkopf ----------
sprite('item/scarecrow', [
    '......3.4.3.....',
    '.....3a43a4.....',
    '.....abbbba.....',
    '.....bebbea.....',
    '.....bbbbba.....',
    '.....absssa.....',
    '..4...aaaa...4..',
    'p34343rrrr34343p',
    'p23434343432342p',
    '.2.1.234342.1.2.',
    '......rrrr......',
    '.....234343.....',
    '.....2.342.1....',
    '.......pq.......',
    '.......pq.......',
    '.......pq.......'], {'a': '#6d5233', 'b': '#b8955c', 'e': '#1a100a', 's': '#3a281a', '1': STRAW[0], '2': STRAW[1], '3': STRAW[2], '4': STRAW[4], 'r': '#7a5930', 'p': '#6c5439', 'q': '#3f2f21'})

# ---------- Fleisch: schmale Brust mit Flügelstück, dunkler als Huhn ----------
MEAT = {'0': '#3d1420', '1': '#5e2030', '2': '#813243', '3': '#a24a56', '4': '#c4727a', 'f': '#e2b9a2', 'b': '#efe6d3', 'c': '#b9ab92', 'd': '#6e6350'}
DONE = {'0': '#26120a', '1': '#422010', '2': '#653419', '3': '#8a4e26', '4': '#b57238', 'f': '#d99a52', 'b': '#efe0c0', 'c': '#b99d74', 'd': '#6e5536'}
CROW = [
    '................',
    '.............dd.',
    '............dbcd',
    '....0000...dbbd.',
    '..00444300dbcd..',
    '.04ff44332bcd...',
    '.04f44433321....',
    '044444333321000.',
    '0444433332213320',
    '0344333322134431',
    '0333333221344331',
    '.03333221333310.',
    '..0222211321100.',
    '...00000133100..',
    '........0000....',
    '................']
sprite('item/raw_crow', CROW, MEAT)
burn = [list(r) for r in CROW]
for x, y in ((4, 6), (5, 7), (6, 8), (7, 9), (2, 8), (3, 9), (4, 10), (8, 6), (9, 7), (11, 10), (12, 11), (12, 9)):
    burn[y][x] = '1'
sprite('item/cooked_crow', [''.join(r) for r in burn], DONE)

# ---------- Windspiele ----------
CH = ['................', '.......s........', '.......s........', '...pppppppppp...', '...qqqqqqqqqq...']
sprite('item/bamboo_wind_chime', CH + [
    '...s..s..s..s...',
    '..dcb.s..s.dcb..',
    '..ecbdcbdcbecb..',
    '..dcbecbecbdcb..',
    '..aaadcbdcbaaa..',
    '..dcbaaaaaadcb..',
    '..ecbdcbdcbecb..',
    '..dcbecbecbaaa..',
    '..aaadcbaaadcb..',
    '.....aaa...ecb..',
    '...........aaa..'], {'s': '#7a5930', 'p': '#836948', 'q': '#54402c', 'a': '#55621f', 'b': '#7d8c33', 'c': '#a9b64c', 'd': '#c8d068', 'e': '#dfe592'})
sprite('item/copper_wind_chime', CH + [
    '...s.s.s..s.s...',
    '...e.e.s..e.e...',
    '...d.d.s..d.d...',
    '...d.d.s..d.d...',
    '...d.d.s..d.d...',
    '...c.d.ec.c.d...',
    '...c.a.cb.c.c...',
    '...c...a..a.c...',
    '...a........c...',
    '............a...',
    '................'], {'s': '#7a5930', 'p': '#e58f69', 'q': '#a4553a', 'a': '#6b3423', 'b': '#a4553a', 'c': '#c86f4d', 'd': '#e58f69', 'e': '#ffd0b0'})
sprite('item/amethyst_wind_chime', CH + [
    '...s...s...s....',
    '..edc..s..edb...',
    '..dcb..s..dcb...',
    '..dcb.edb.dcb...',
    '..ccb.dcb.ccb...',
    '...ba.dcb.ccb...',
    '...a..dcb..ba...',
    '......ccb..a....',
    '.......ba.......',
    '.......a........',
    '................'], {'s': '#7a5930', 'p': '#836948', 'q': '#54402c', 'a': '#46297c', 'b': '#7a55b8', 'c': '#9d78d6', 'd': '#c3a2ee', 'e': '#f1e4ff'})

# ---------- Spawn-Eier: Kopf der Figur, wie bei den anderen Tieren des Mods ----------
sprite('item/crow_spawn_egg', [
    '................',
    '....000000......',
    '...03343420.....',
    '..0334332220....',
    '..03332222210...',
    '.033gg22222100..',
    '.03gewg2222cbb0.',
    '.03geeg22dccbbb0',
    '.022gg222dcbbaa0',
    '.0222222210aa00.',
    '.0122222110.....',
    '.01ff2ff110.....',
    '..0fhfhf10......',
    '...0hfh00.......',
    '....000.........',
    '................'], {'0': '#08090d', '1': '#181a23', '2': '#232632', '3': '#313546', '4': '#46506b', 'g': '#5f6472', 'e': '#050507', 'w': '#e8ecf5', 'a': '#2f2d33', 'b': '#47444b', 'c': '#66626a', 'd': '#1c1b20', 'f': '#4b4f5c', 'h': '#767c8b'})
sprite('item/strawman_spawn_egg', [
    '...4..4..3......',
    '..3.43.44.4.....',
    '...444344430....',
    '..0bbbbbbbba0...',
    '.0bbbabbbbbba0..',
    '.0bkkkbbkkkba0..',
    '.0koyokkoyoka0..',
    '.0kooykkooyka0..',
    '.0bkkkbbkkkaa0..',
    '.0bbbbkbbbbrr0..',
    '.0abkbkbkbkrs0..',
    '.0akkkkkkkkaa0..',
    '.00akakakaka0...',
    '.43400000004343.',
    '..3.434.434.3...',
    '....3..4..3.....'], {'0': '#4a3420', 'a': '#87683f', 'b': '#bd9b63', 'k': '#2c1f15', 'o': '#ff8a1e', 'y': '#ffd24a', 'r': '#a65c46', 's': '#8b4a3a', '3': STRAW[2], '4': STRAW[4]})
