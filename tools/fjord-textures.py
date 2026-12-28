"""Zeichnet die Block- und Item-Texturen des Fjord-Updates. Aufruf: python3 tools/fjord-textures.py
Die Figuren hat tools/fjord-mobs.py."""
from storm_paint import *

# ---------- Trollmoos: zottige Polster in vier Grüntönen, dazwischen kleine gelbe Becher ----------
MOSS = ['#38542a', '#476a33', '#598240', '#729c50']
CUPS = {(3, 4): '#d9b545', (4, 4): '#a9832f', (11, 9): '#d9b545', (12, 9): '#a9832f', (6, 13): '#d9b545'}


def moss(x, y):
    if (x, y) in CUPS:
        return CUPS[x, y]
    # Polster: jedes hat oben links Licht und unten rechts Schatten, die Kachel schließt nahtlos.
    best = min(((((x - a + 8) % 16 - 8) ** 2 + ((y - b + 8) % 16 - 8) ** 2) / r, (x - a + 8) % 16 - 8 + (y - b + 8) % 16 - 8)
               for a, b, r in ((2, 2, 9), (9, 1, 12), (14, 6, 8), (6, 7, 11), (1, 10, 8), (11, 12, 11), (5, 14, 7)))
    d, side = best
    if d > 1.05:
        return MOSS[0]
    if d < .5 and side < 0:
        return MOSS[3]
    return MOSS[1 if side > 2 else 2]


draw('block/troll_moss', moss)

# ---------- Runenstein: verwitterter Fels, eingemeißelte Runen, unten Moos ----------
ROCK = ['#4a4f55', '#5d636a', '#70777e', '#848c93', '#9aa2a8']
CARVED, GLOW = ['#363a40', '#8f979e'], ['#1fa7c4', '#54d9ee', '#c4faff']


def rock(seed, base=False, top=False):
    def f(x, y):
        if base:
            hang = 13 + rnd(x // 2, 0, seed + 4) * 3
            if y >= hang:
                return MOSS[2 if y - hang < 1 else 1]
        t = (rnd((x + 2 * (y // 4)) // 5, y // 4, seed) * 2 + rnd(x // 3, (y + 1) // 3, seed + 2)) / 3
        crack = 11 + (y // 2) % 2 - y // 5
        if 3 < y < 12 and x == crack and seed % 2:
            return ROCK[0]
        if 3 < y < 12 and x == crack + 1 and seed % 2:
            return ROCK[4]
        return ROCK[1 if t < .28 else 2 if t < .6 else 3]
    return f


draw('block/rune_stone', rock(5))
draw('block/rune_stone_top', rock(8))
draw('block/rune_stone_base', rock(5, base=True))

# Drei Runen im älteren Futhark-Stil: oben Thurisaz (der Riese), darunter Algiz (Schutz) und ein Band.
RUNES_UPPER = ['................',
               '................',
               '................',
               '................',
               '.......#........',
               '.......##.......',
               '.......#.#......',
               '.......#..#.....',
               '.......#.#......',
               '.......##.......',
               '.......#........',
               '.......#........',
               '................',
               '....#..#..#.....',
               '....#..#..#.....',
               '.....#.#.#......']
RUNES_LOWER = ['......###.......',
               '.......#........',
               '.......#........',
               '.......#........',
               '................',
               '...#.......#....',
               '...##.....##....',
               '...#.#...#.#....',
               '...#..#.#..#....',
               '...#...#...#....',
               '...#.......#....',
               '................',
               '................',
               '................',
               '................',
               '................']


def runes(rows, lit):
    on = lambda x, y: 0 <= y < 16 and 0 <= x < 16 and rows[y][x] == '#'

    def f(x, y):
        if on(x, y):
            if not lit:
                return CARVED[0]
            near = sum(on(x + a, y + b) for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1), (1, 1), (-1, -1), (1, -1), (-1, 1)))
            return GLOW[2 if near > 1 else 1]
        if on(x - 1, y) or on(x, y - 1):
            return GLOW[0] if lit and (on(x - 1, y) and on(x, y - 1)) else None if lit else CARVED[1]
        return None
    return f


for part, rows in (('upper', RUNES_UPPER), ('lower', RUNES_LOWER)):
    draw('block/rune_stone_runes_' + part, runes(rows, False))
    draw('block/rune_stone_runes_' + part + '_lit', runes(rows, True))

# ---------- Rentier: Rippenstück mit drei Knochen ----------
RIBS = ['................',
        '..00...00...00..',
        '.0bb0.0bb0.0bb0.',
        '.0bd0.0bd0.0bd0.',
        '..0b0.0bd0.0b0..',
        '..0bd00bd00bd0..',
        '..00bd0bd0bd00..',
        '.0332bd3bd2bf30.',
        '.034333333333f0.',
        '0f44433333333320',
        '0ff4433f3333f320',
        '0ffff333ff333220',
        '.00fffff333f220.',
        '...00ffffff200..',
        '.....000000.....',
        '................']
sprite('item/raw_reindeer', RIBS, {'0': '#5a1a26', '2': '#8e2f3a', '3': '#b0434a', '4': '#cd605f', 'f': '#efc9b4', 'b': '#f0e6cf', 'd': '#c2ad89'})
roast = [list(r) for r in RIBS]
for y in range(7, 14):
    for x in range(16):
        if roast[y][x] in '234' and (x - y) % 4 == 0:
            roast[y][x] = '1'
        elif roast[y][x] == 'f':
            roast[y][x] = 'g' if (x + 2 * y) % 5 == 0 else 'f'
sprite('item/cooked_reindeer', [''.join(r) for r in roast], {'0': '#33180c', '1': '#4a240e', '2': '#74401d', '3': '#935628', '4': '#b5743a', 'f': '#d99a4e', 'g': '#a4642b', 'b': '#e9d8b4', 'd': '#a98a5c'})

# ---------- Orca: dicke Speckscheibe, oben schwarze Haut, darunter Fett, unten Fleisch ----------
SLAB = ['................',
        '................',
        '....00000000000.',
        '...0mmkkkkmmkkk0',
        '..0kkkmmkkkkkk00',
        '..0ffkkkkkkkkf20',
        '.0fffffffffffw20',
        '.0wwffffwwffw320',
        '.03wwwwwwwwww320',
        '034333333w333320',
        '0344333333433320',
        '03333443333332 0'.replace(' ', '0').replace('200', '20.'),
        '0233333333333 0.'.replace(' ', '2'),
        '.0222222222220..',
        '..00000000000...',
        '................']
sprite('item/raw_orca', SLAB, {'0': '#3c1c2c', 'k': '#20252f', 'm': '#434c5a', 'f': '#f3e8dc', 'w': '#dcc3b4', '2': '#8b3344', '3': '#b34c58', '4': '#d47574'})
roast = [list(r) for r in SLAB]
for y in range(6, 14):
    for x in range(16):
        if roast[y][x] in '23' and (x + y) % 4 == 0:
            roast[y][x] = '1'
        elif roast[y][x] in 'fw' and (x + y) % 5 == 0:
            roast[y][x] = 'g'
sprite('item/cooked_orca', [''.join(r) for r in roast], {'0': '#2c150a', '1': '#4a240e', 'k': '#2a1c17', 'm': '#5a4030', 'f': '#efc47c', 'w': '#d89d52', 'g': '#a96a2e', '2': '#6d3a1b', '3': '#8f5427', '4': '#b67539'})

# ---------- Langboot ----------
sprite('item/longship', [
    '.......0........',
    '..rr...0........',
    '.ryr0cccrrrcc...',
    '.00r0ccrrrccc0..',
    '..0r.cccrrrcc0..',
    '..0r.ccrrrccc0..',
    '..00.cccrrrcc0..',
    '..020.cccrrrc0.0',
    '..030..0.00..000',
    '..020..0....0220',
    '..0230.0...02320',
    '...0bb3yy3bb320.',
    '...02bb3yy3bb20.',
    '....0222222220..',
    '.....000000000..',
    '................'], {'0': '#3b2615', '2': '#785636', '3': '#a37c50', 'c': '#efe8d6', 'r': '#b8322f', 'y': '#e8c14a', 'b': '#2f5f9e'})

# ---------- Trollstatue ----------
sprite('item/troll_statue', [
    '....mmnnnmm.....',
    '...mnnnmnnmm....',
    '..0m3m333m320...',
    '..033333333 20..'.replace(' ', '3'),
    '..030033300320..',
    '.00331343133200.',
    '0m3t2344432t2mm0',
    '0n0t2222222t02n0',
    '034033333322 430'.replace(' ', '0'),
    '0330344333220330',
    '0230333333220320',
    '0230223322220230',
    '0342022222203420',
    '0332023002303320',
    '.000033003300 0.'.replace(' ', '0'),
    '................'], {'0': '#39393b', '1': '#4f4f50', '2': '#626263', '3': '#828284', '4': '#a3a3a4', 't': '#c4c4c2', 'm': '#4f7634', 'n': '#79a44c'})

# ---------- Spawn-Eier: Köpfe ----------
sprite('item/reindeer_spawn_egg', [
    'h..h........h..h',
    'hh.h..h..h..h.hh',
    '.hhh.hh..hh.hhh.',
    '..hhhh....hhhh..',
    '....hi0000ih....',
    '.00.03333330.00.',
    '.0320333333 230.'.replace(' ', '0'),
    '..002333333200..',
    '...0ew3333we0...',
    '...0ee3333ee0...',
    '...0122222210...',
    '...0cccccccc0...',
    '...0ccnnnncc0...',
    '...0bccnnccb0...',
    '....0bbccbb0....',
    '.....000000.....'], {'0': '#3b2a1d', '1': '#5d4531', '2': '#73573f', '3': '#8a6b4f', 'c': '#e2d8c5', 'b': '#b5a68e', 'e': '#130d0b', 'w': '#f6efe2', 'n': '#2a1b17', 'h': '#cdb48c', 'i': '#a98d66'})
sprite('item/orca_spawn_egg', [
    '........00......',
    '.......0kk0.....',
    '......0kkk0.....',
    '......0kkkk0....',
    '...000kkkkkk00..',
    '..0mmmmmmkkkkk0.',
    '.0mmkkkkkkkkkkk0',
    '0mkkwwwkkkkgggk0',
    '0kkkkwwwkkkkkkk0',
    '0kkekkkkkkkkkkk0',
    '0000000kkkkwkkk0',
    '0wwwwwwwkkwwwk0.',
    '.0wwwwwwwwwwvv0.',
    '..0vwwwwwwvvv0..',
    '...00vvvvvv00...',
    '.....000000.....'], {'0': '#0b0d12', 'k': '#20252f', 'm': '#3a4250', 'w': '#f1f4f6', 'v': '#b7c2cc', 'g': '#6c7580', 'e': '#5f8fb0'})
sprite('item/troll_spawn_egg', [
    '....nnmnnnm.....',
    '..mnnnnmnnnnm...',
    '.mmnmnnnmmnnmm..',
    '.0m3m3m33m3mm0..',
    '.03333333333320.',
    '0031113331113200',
    '03303y1333y13230',
    '03231o1444o13220',
    '.00333344433300.',
    '..0t33344433t0..',
    '..0t33222233t0..',
    '..0u11111111u0..',
    '..023333333320..',
    '...0222222220...',
    '....00000000....',
    '................'], {'0': '#2f342d', '1': '#474d44', '2': '#5a6156', '3': '#717a6b', '4': '#919a88', 'm': '#4f7634', 'n': '#79a44c', 'y': '#ffe27a', 'o': '#e9a83a', 't': '#efe6cd', 'u': '#b9a886'})
