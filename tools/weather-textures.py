"""Zeichnet Partikel-, Block- und Item-Texturen des Wetter-Updates. Aufruf: python3 tools/weather-textures.py
Tiere und Staubteufel malt tools/weather-mobs.py."""
import math
from storm_paint import *

# ---------- Partikel ----------
ICE = ['#7f9fb8', '#a4c2d6', '#c8dfea', '#e6f3f7', '#ffffff']
P = {'a': ICE[0], 'b': ICE[1], 'c': ICE[2], 'd': ICE[3], 'e': ICE[4]}
sprite('particle/hail_0', ['.cdd.', 'ceedb', 'dedcb', 'cdcba', '.bba.'], P, 5, 5)
sprite('particle/hail_1', ['.dc.', 'dedb', 'cdba', '.ba.'], P, 4, 4)
sprite('particle/hail_2', ['cdc..', 'deedb', 'cedcb', '.bcba', '...a.'], P, 5, 5)
F = {'w': '#ffffff', 'l': '#e4f0f7', 'd': '#c3d8e6'}
sprite('particle/big_flake_0', ['...w...', '.w.l.w.', '..lwl..', 'wlwdwlw', '..lwl..', '.w.l.w.', '...w...'], F, 7, 7)
sprite('particle/big_flake_1', ['..w..', '.lwl.', 'wwdww', '.lwl.', '..w..'], F, 5, 5)
sprite('particle/big_flake_2', ['w.l.w', '.lwl.', 'lwdwl', '.lwl.', 'w.l.w'], F, 5, 5)
S = {'a': '#c79a5c', 'b': '#dcb274', 'c': '#ecca8f'}
sprite('particle/sand_gust_0', ['.bc.', 'bccb', 'abba', '.aa.'], S, 4, 4)
sprite('particle/sand_gust_1', ['bc', 'ab'], S, 2, 2)
sprite('particle/sand_gust_2', ['.cb..', 'bccba', '.abb.'], S, 5, 5)
sprite('particle/snow_gust_0', ['.lw.', 'lwwl', 'dlld', '.dd.'], F, 4, 4)
sprite('particle/snow_gust_1', ['wl', 'ld'], F, 2, 2)
sprite('particle/snow_gust_2', ['.wl..', 'lwwld', '.dll.'], F, 5, 5)


def puff(name, seed, w=16):
    """Wolke aus drei Stufen Deckkraft mit pixeligem Rand."""
    def f(x, y):
        dx, dy = (x - w / 2 + .5) / (w / 2), (y - w * .56) / (w * .36)
        d = (dx * dx + dy * dy) ** .5 + (rnd(x // 2, y // 2, seed) - .5) * .35
        return None if d > 1 else (238, 243, 246, 90 if d > .72 else 150 if d > .4 else 205)
    draw(name, f, w, w)


puff('particle/mist_0', 3)
puff('particle/mist_1', 8)
puff('particle/breath_0', 5, 8)
puff('particle/breath_1', 11, 8)
sprite('particle/ice_glint', ['.e.', 'eee', '.e.'], P, 3, 3)

# ---------- Neuschnee und Pfütze ----------
SNOW = ['#d3e2ee', '#e4eff7', '#f0f8fc', '#fbffff']


def snow(x, y):
    # Lockere Häufchen: wenige helle Kuppen mit Schatten rechts unten.
    for cx, cy, r in ((3, 3, 2), (11, 2, 2), (7, 8, 3), (14, 9, 2), (2, 12, 2), (11, 14, 2)):
        dx, dy = (x - cx + 8) % 16 - 8, (y - cy + 8) % 16 - 8
        if dx * dx + dy * dy <= r * r:
            return SNOW[3] if dx + dy < 1 else SNOW[2]
        if (dx - 1) ** 2 + (dy - 1) ** 2 <= r * r:
            return SNOW[1]
    return SNOW[2]


draw('block/fresh_snow', snow)
# Eine Schuhsohle links vorn, eine rechts hinten, dazu dunkler Rand: gedrückter Schnee.
SOLE = {(x, y) for x in range(3, 7) for y in range(9, 15)} | {(x, y) for x in range(9, 13) for y in range(1, 7)}
SOLE -= {(3, 9), (6, 14), (3, 14), (12, 1), (9, 6), (12, 6)}
draw('block/fresh_snow_tracks', lambda x, y: ('#b4c8da' if (x - 1, y) not in SOLE or (x, y - 1) not in SOLE else '#c6d8e6') if (x, y) in SOLE
     else SNOW[3] if (x - 1, y) in SOLE or (x, y - 1) in SOLE else snow(x, y))


def water(seed):
    def f(x, y):
        # Unregelmäßiger Umriss aus drei Wellen, damit nebeneinander liegende Pfützen ineinanderlaufen.
        a = math.atan2(y - 7.5, x - 7.5)
        r = 7.4 + 1.0 * math.sin(a * 3 + seed) + .7 * math.sin(a * 5 - seed * 2)
        d = max(abs(x - 7.5), abs(y - 7.5)) * .55 + math.hypot(x - 7.5, y - 7.5) * .45
        if d > r:
            return None
        if d > r - 1.1:
            return (74, 88, 98, 140)
        # Der helle Himmel spiegelt sich in der oberen Hälfte.
        return (126, 150, 166, 170) if y < 6 + 2 * math.sin(x * .5 + seed) else (100, 124, 142, 165)
    return f


draw('block/puddle_0', water(3))
draw('block/puddle_1', water(7))

# ---------- Hagel ----------
sprite('item/hailstone', [
    '', '', '',
    '.....aaaa.......',
    '...aaeeddaa.....',
    '..aeeeeedddab...',
    '..aeeeddddccb...',
    '.aeeeddeeddccb..',
    '.aeeddeeedccfb..',
    '.adedddddccffb..',
    '..adddcccccfb...',
    '..badccccfffb...',
    '...bbcffffbb....',
    '.....bbbbb......'], {'a': '#8fb1c8', 'b': '#5f86a3', 'f': '#a3c1d4', 'c': '#bdd6e4', 'd': '#d9eaf2', 'e': '#f6fcfe'})


# Gepresste Körner: große runde Kiesel, dicht an dicht, über den Rand hinweg kachelbar.
STONES = [(2, 2), (7, 1), (12, 3), (4, 6), (10, 7), (15, 8), (1, 11), (6, 11), (11, 12), (3, 15), (8, 15), (14, 14)]


def hail_block(x, y):
    near = sorted((((x - a + 8) % 16 - 8) ** 2 + ((y - b + 8) % 16 - 8) ** 2, i, (x - a + 8) % 16 - 8, (y - b + 8) % 16 - 8) for i, (a, b) in enumerate(STONES))
    d, i, dx, dy = near[0]
    if near[1][0] ** .5 - d ** .5 < .75:
        return '#a9c6d8' if dx + dy > 0 else '#bcd5e3'
    if dx + dy <= -2:
        return '#f2fafc'
    return '#d6e8f0' if i % 3 else '#e2eff5'


draw('block/hail_block', hail_block)

# ---------- Essen, Flaschenfrosch und Geweih ----------
# Hirschrücken: länglicher Braten mit hellem Knochenende und Fettrand, gebraten mit Kruste und Grillstreifen.
VENISON = [
    '', '',
    '..........oo....',
    '........oohho...',
    '......ooffmmo...',
    '....ooffmmmmmo..',
    '...offmmlmmmmo..',
    '..ofmmmllmmdmo..',
    '..ofmlmmmmmddo..',
    '.ofmmmmmsmmdo...',
    '.ofmmmssmmdo....',
    '.obmmmmmddo.....',
    'obBbmmdddo......',
    'oBBbodooo.......',
    '.oooo...........']
sprite('item/raw_venison', VENISON, {'o': '#4f1520', 'f': '#e9b9a8', 'm': '#a83242', 'l': '#c9505a', 'd': '#7e2232', 's': '#d98f8a', 'h': '#d2707a', 'b': '#cfc2a4', 'B': '#f1e9d2'})
sprite('item/cooked_venison', VENISON, {'o': '#351a0e', 'f': '#d9a261', 'm': '#8a4a24', 'l': '#a9642f', 'd': '#5f2f17', 's': '#3e1f10', 'h': '#b8763a', 'b': '#c4b48f', 'B': '#e9dcbb'})
# Froschschenkel: zwei gespreizte Keulen, die oben zusammenhängen.
LEGS = [
    '', '', '',
    '.....oooooo.....',
    '...oollmmmdoo...',
    '..ollmmmmmmmdo..',
    '.ollmmmoommmmdo.',
    '.olmmmo..ommmdo.',
    '.ommmdo..ommmdo.',
    '..ommdo..ommdo..',
    '...oomo..omoo...',
    '....omo..omo....',
    '...omo....omo...',
    '.oommo....ommoo.',
    'omomo......omomo',
    '.o.o........o.o.']
sprite('item/raw_frog_legs', LEGS, {'o': '#7c4f4a', 'l': '#f6dccb', 'm': '#e3b3a2', 'd': '#c98f82'})
sprite('item/cooked_frog_legs', LEGS, {'o': '#4d2a10', 'l': '#eab35a', 'm': '#c07c30', 'd': '#8f5420'})
sprite('item/tree_frog_bottle', [
    '',
    '......wccw......',
    '......cCCc......',
    '......w..w......',
    '.....w....w.....',
    '....w......w....',
    '...w..yggy..w...',
    '...w.gkggkg.w...',
    '...w.gGGGGg.w...',
    '...wgppppppgw...',
    '...wggppppggw...',
    '...wGggGGggGW...',
    '....W.aaaa.W....',
    '.....WWWWWW.....'], {'w': '#dcebf2', 'W': '#9fbccb', 'c': '#8a633c', 'C': '#b0875a', 'g': '#69b53d', 'G': '#3f8427', 'y': '#f5bd3a', 'k': '#17130b', 'p': '#e2e4ae', 'a': '#8bb8d0'})
sprite('item/antlers', [
    '',
    'o.o........o.o..',
    'olo........olo..',
    'omo.o....o.omo..',
    'omoolo..olomo...',
    '.ommo....ommo...',
    '..omo....omo....',
    'oo.omo..omo.oo..',
    'olooomoomooolo..',
    '.ommmmoommmmo...',
    '..ooomddmooo....',
    '....odddddo.....',
    '....odDDDdo.....',
    '.....odddo......',
    '......ooo.......'], {'o': '#6e5a38', 'l': '#ecdcb2', 'm': '#c4ae82', 'd': '#8a6238', 'D': '#a97c4b'})
draw('block/antlers', lambda x, y: ['#8f7a55', '#a99268', '#c4ae82', '#dcc89d'][1 + int(rnd(x // 2, y // 3, 4) * 2.9)])
draw('block/antlers_board', lambda x, y: '#6d4a29' if x in (0, 15) or y in (0, 15) else '#a97c4b' if (y + x // 5) % 4 else '#8a6238')

# ---------- Wetterhahn: Item und Stange ----------
COPPER = {'': ['#6d3322', '#a5573e', '#c87456', '#e8937a'], 'exposed_': ['#5c4d3c', '#8f725b', '#ad7f69', '#cf9a8b'],
          'weathered_': ['#3f5c3e', '#5f8a65', '#6fa57c', '#94c6a5'], 'oxidized_': ['#24503f', '#458775', '#54a78a', '#80d0ad']}
for age, (o, d, m, l) in COPPER.items():
    faded = age in ('weathered_', 'oxidized_')
    sprite('item/' + age + 'weather_vane', [
        '..........rRr...',
        'oo.......orRro..',
        'olo......olmkyy.',
        '.olo.oo..olmo...',
        '.oglomlo.olmor..',
        '..ogommmoolmo...',
        '..oogollmmmdo...',
        '...ooommmmmdo...',
        '.....ommmddo....',
        '......oomoo.....',
        'olllllllmmmmoo..',
        'oooooooomoooolo.',
        '.......olo..oo..',
        '.....oololoo....',
        '.....ommlmmo....',
        '.......oo.......'], {'o': o, 'd': d, 'm': m, 'l': l, 'k': '#1d1410', 'y': '#e8b23a', 'g': '#54a78a' if not faded else d,
                              'r': '#7d4a3c' if faded else '#8f1f1c', 'R': '#a5614d' if faded else '#d0402f'})
    draw('block/%sweather_vane' % age, lambda x, y: [d, m, m, l][int(rnd(x // 3 + (y // 2) % 2, y // 2, 5) * 3.99)])

# ---------- Wetterglas ----------
draw('block/weather_glass', lambda x, y: '#eaf6fa' if x in (0, 11) else '#c3dde6' if y in (0, 11) else (235, 247, 252, 120) if (x, y) in ((3, 2), (2, 3), (4, 1), (4, 3), (3, 4), (2, 5), (8, 8), (7, 9)) else (205, 228, 236, 28) if x < 12 and y < 12 else None)
draw('block/weather_glass_water', lambda x, y: (92, 160, 206, 190) if (x + y * 2) % 7 == 0 else (68, 134, 186, 175))
GREEN = ['#3f8427', '#55a031', '#69b53d', '#86cf52']


def frog_faces(x, y):
    """Felder: Rücken 0,0 5x5; Gesicht 5,0 5x3; Seite 0,5 5x3; Auge 10,0 2x2; Bauch 5,5 5x3."""
    if x < 5 and y < 5:
        return GREEN[2 if (x + y) % 3 else 3]
    if 5 <= x < 10 and y < 3:
        return '#2c5a1c' if y == 1 else '#e2e4ae' if y == 2 else GREEN[3]
    if x < 5 and 5 <= y < 8:
        return '#4a3320' if y == 6 and x < 4 else GREEN[1] if y == 7 else GREEN[2]
    if 10 <= x < 12 and y < 2:
        return '#17130b' if y == 1 else '#f5bd3a'
    return '#e2e4ae' if 5 <= x < 10 and 5 <= y < 8 else None


draw('block/weather_glass_frog', frog_faces)

# ---------- Regenschirme ----------
WOOL = {'white': ('#e4e8ea', '#d8504a'), 'orange': ('#ee7a1c', '#f6e3c0'), 'magenta': ('#bd4bb4', '#f0c23c'), 'light_blue': ('#41b0d8', '#f2f5f5'), 'yellow': ('#f4c430', '#e07b28'),
        'lime': ('#74bb22', '#f2ecc0'), 'pink': ('#ee8fac', '#faf0ee'), 'gray': ('#4c5257', '#c9ccca'), 'light_gray': ('#9b9b94', '#5b6a78'), 'cyan': ('#1a8b92', '#f0c23c'),
        'purple': ('#7d33ad', '#e6a4d2'), 'blue': ('#3b3f9f', '#6fc3e0'), 'brown': ('#7b5030', '#e2bd86'), 'green': ('#5d7622', '#e9d9a0'), 'red': ('#b52d27', '#f0bf35'), 'black': ('#2a2a31', '#b5352f')}


def shade(c, f):
    r, g, b = rgb(c)[:3]
    t = (255, 246, 220) if f > 0 else (20, 12, 40)
    return tuple(int(v + (w - v) * abs(f)) for v, w in zip((r, g, b), t))


for color, (main, trim) in WOOL.items():
    sprite('item/%s_umbrella' % color, [
        '.......yY.......',
        '......omdo......',
        '.....olmmdo.....',
        '....tTuuuutt....',
        '...tTTuuuuuut...',
        '..ollmmmmmmddo..',
        '.ollmmmmmmmmddo.',
        'ollmmommmmommddo',
        'omdommddmmddomdo',
        '.oo.oo.ww.oo.oo.',
        '.......wW.......',
        '.......wW.......',
        '.......wW.......',
        '.......wW.......',
        '.......wW..W....',
        '........wWW.....'], {'o': shade(main, -.5), 'l': shade(main, .3), 'm': main, 'd': shade(main, -.25), 't': shade(trim, -.4), 'T': shade(trim, .3), 'u': trim,
                              'y': '#f6d25a', 'Y': '#b98a2a', 'w': '#8b6438', 'W': '#5b3f22'})

    def cloth(x, y, main=main, trim=trim):
        """64x64: oben 28x28 großes Dach, daneben 20x20 mittleres und 10x10 kleines; darunter Ränder, Unterseite und Stock."""
        def roof(px, py, n, c):
            dx, dy = abs(px - n / 2 + .5), abs(py - n / 2 + .5)
            if abs(dx - dy) < .6:
                return shade(c, -.3)
            if max(dx, dy) > n / 2 - 1:
                return shade(c, .25)
            return shade(c, -.1) if int(max(dx, dy)) % 4 == 0 else c
        if x < 28 and y < 28:
            return roof(x, y, 28, main)
        if 28 <= x < 48 and y < 20:
            return roof(x - 28, y, 20, trim)
        if 48 <= x < 58 and y < 10:
            return roof(x - 48, y, 10, main)
        if x < 28 and 28 <= y < 33:
            # Volant mit Bögen
            row, wave = y - 28, x % 7
            return None if row == 4 and wave in (0, 1, 5, 6) or row == 3 and wave in (0, 6) else shade(main, .2 if row == 0 else -.3 if row >= 3 or row == 2 and wave in (0, 6) else 0)
        if 28 <= x < 48 and 20 <= y < 23:
            return shade(trim, (.2, 0, -.25)[y - 20])
        if 48 <= x < 58 and 10 <= y < 13:
            return shade(main, (.2, 0, -.25)[y - 10])
        if 28 <= x < 56 and 28 <= y < 56:
            px, py = x - 28, y - 28
            return '#6d4a29' if px in (13, 14) or py in (13, 14) or px == py or px == 27 - py else shade(main, -.35)
        if 58 <= x < 62 and y < 32:
            return ['#a67c49', '#8b6438', '#74522d', '#5b3f22'][x - 58]
        if 58 <= x < 62 and 32 <= y < 36:
            return '#f6d25a' if x + y < 93 else '#b98a2a'
        return None
    draw('item/umbrella/' + color, cloth, 64, 64)

# ---------- Wolkenraketen: gestufte Spitze, Streifen in der Farbe der Füllung, Stab an der Seite ----------
for name, (d, m, l) in {'rain': ('#1f4688', '#3a72bd', '#6ea4e0'), 'cold': ('#9db3c4', '#d5e4ee', '#fbffff'), 'storm': ('#5f93ae', '#93c6da', '#d3eef5'), 'clear': ('#8d7f22', '#cdbb3c', '#eadf72')}.items():
    band = '#c3cdd6' if name == 'cold' else m
    sprite('item/%s_rocket' % name, [
        '.......lm.......',
        '......olmo......',
        '.....olmmdo.....',
        '....ollmmmdo....',
        '....oddddddo....',
        '..Ww.pPPPPp.....',
        '..Ww.PBBBBb.....',
        '..Ww.PBBBBb.....',
        '..WwwPPPPPp.....',
        '..Ww.PPPPPp.....',
        '..Ww.PBBBBb.....',
        '..Ww.PBBBBb.....',
        '..WwwPPPPpp.....',
        '..Ww..kKKk......',
        '..Ww..kKKk......',
        '..Ww............'], {'o': shade(d, -.35), 'd': d, 'm': m, 'l': l, 'P': '#f1ece0', 'p': '#bdb4a2', 'B': band, 'b': shade(band, -.3), 'W': '#a67c49', 'w': '#5b3f22', 'k': '#17181f', 'K': '#343745'})

# ---------- Windmühlenflügel: Item und Nabe ----------
sprite('item/windmill_sails', [
    'cCo.........occo',
    'CCCw.......wCCCo',
    'oCCCw.....wCCCo.',
    '.oCCCw...wCCCo..',
    '..oCCWo.oWCCo...',
    '...owwWoWwwo....',
    '....oowWwoo.....',
    '.....oWnWo......',
    '....oowWwoo.....',
    '...owwWoWwwo....',
    '..oCCWo.oWCCo...',
    '.oCCCw...wCCCo..',
    'oCCCw.....wCCCo.',
    'CCCw.......wCCCo',
    'cCo.........occo',
    'o............oo.'], {'o': '#5b3f22', 'w': '#74522d', 'W': '#a67c49', 'C': '#e4dbc4', 'c': '#b9ad93', 'n': '#3c3d44'})
draw('block/windmill_hub', lambda x, y: '#5b3f22' if x in (0, 7) or y in (0, 7) else ('#3c3d44' if 2 <= x <= 5 and 2 <= y <= 5 else '#8b6438') if x < 8 and y < 8 else '#a67c49' if y % 4 == 0 else '#74522d' if y % 4 == 3 else '#8b6438')
