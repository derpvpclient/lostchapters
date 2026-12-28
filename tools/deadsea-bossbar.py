"""Bossleiste des Leviathans: sein Gerippe trägt die Leiste, links der Schädel, rechts die Schwanzflosse. Aufruf: python3 tools/deadsea-bossbar.py"""
import json
from storm_paint import *

BAR = os.path.join(ROOT, 'resourcepacks', 'storm_warden_bar', 'assets', 'lostchapters', 'textures', 'gui', 'sprites', 'boss_bar')
B = ['#6a5d49', '#988870', '#c9b98f', '#e6dabb', '#fbf4de']
SALT, DARK = ['#a9678a', '#dba5ba', '#fdf6ee'], '#1d1216'
PAL = {'o': B[0], 'd': B[1], 'm': B[2], 'l': B[3], 'h': B[4], 'k': DARK, 't': '#45c6b4', 'T': '#c4fff0', 'p': SALT[0], 'q': SALT[1], 'w': SALT[2]}
SKULL = ['.................wq........', '................owwqo.wq...', '.............ooooowqoowqo..', '..........ooohhhhhooohhhoo.', '......oooohhhhllllllhhlllmo', '...ooohhhhlllllllkkkkllllmo', '.oohhhhllllllllmkkTTkkllmmo', 'ohhklllllllllllmkkTtkkllmmo', 'olkklllllllmmmmmmkkkkmmmmdo', 'ommmmmmmmmmmddmmmmmmmmmmddo',
         '.ohodohodohodohodooommmddo.', '..o.oho.oho.oho.o..ommmddo.', '....o.ohoohoohoo..ommmddo..', '...oollllllllllloommmddo...', '....ommmmmmmmmmmmmmdddo....', '.....oooodddddddddddoo.....', '.........ooooooooooo.......']


def frame(x, y):
    if 34 <= x < 216 and 9 <= y < 14:
        return '#0c1a1a' if y == 9 else '#142626'
    # Schädel, blickt nach links
    if 7 <= x < 34 and 2 <= y < 2 + len(SKULL):
        c = SKULL[y - 2][x - 7]
        if c != '.':
            return PAL[c]
    # Schwanzflosse
    fx = x - 218
    if 0 <= fx < 30:
        for s in (-1, 1):
            for k, n in ((0, 27), (4, 20)):
                mid = 11.5 + s * ((fx - k) * .42 + 1)
                if k <= fx < n and abs(y - mid) < 1.6 - fx * .02:
                    return B[4] if y < mid - .5 else B[2] if y < mid + .6 else B[0]
        if fx < 5 and 8 <= y < 15:
            return B[0] if y in (8, 14) else B[3] if y < 11 else B[2]
    # Wirbel als Rahmen, Dornen nach oben, Rippen nach unten; Salz auf dem Rücken
    if 33 <= x < 219:
        seg, n = (x - 34) % 14, (x - 34) // 14
        k = max(0, 1 - max(0, n - 6) * .13)
        if y in (7, 8, 14, 15):
            if seg == 13:
                return B[0]
            return B[4] if y == 7 else B[2] if y == 8 else B[2] if y == 14 else B[0]
        if abs(x - 125) > 40 and 7 > y >= 7 - round(5 * k) and 4 <= seg <= 7:
            top = 7 - round(5 * k)
            return B[0] if seg == 7 or y == top else B[3] if seg == 5 else B[2] if seg == 6 else B[0]
        if abs(x - 125) > 40 and n % 3 == 1 and 9 <= seg <= 11 and 4 <= y < 7 and not (y == 4 and seg != 10):
            return SALT[(seg + y) % 3]
        r = round(13 * k)
        if n < 11 and 16 <= y < 16 + r:
            bend = 4 + round(((y - 16) / 13) ** 2 * 4)
            if seg in (bend, bend + 1):
                return B[0] if y == 15 + r else B[3] if seg == bend else B[1]
    return None


draw('leviathan_frame', frame, 256, 34, BAR)
for name, pal in (('leviathan_progress', ['#b58f84', '#d9bdae', '#f1e0d2', '#fffaf2']), ('leviathan_progress_rage', ['#14605f', '#23918a', '#45c6b4', '#c4fff0'])):
    def fill(x, y, pal=pal):
        # Flache Wellen laufen durch die Füllung.
        f, r = y // 5, y % 5
        crest = 1 if (x + f * 2) % 16 in (3, 4, 5, 6) else 2 if (x + f * 2) % 16 in (1, 2, 7, 8) else 3
        return pal[3] if r == crest - 1 else pal[0] if r == 4 else pal[2] if r < crest - 1 else pal[1]
    draw(name, fill, 182, 40, BAR)
    with open(os.path.join(BAR, name + '.png.mcmeta'), 'w') as out:
        json.dump({'animation': {'frametime': 3, 'width': 182, 'height': 5}}, out, indent=2)
# Spitze der Füllung: ein Zahn
draw('leviathan_tip', lambda x, y: B[4] if x == 2 and 1 <= y <= 7 else B[3] if x == 3 and 2 <= y <= 6 else B[0] if x == 1 and 1 <= y <= 7 or x == 4 and 3 <= y <= 5 or (x, y) in {(2, 0), (3, 1), (2, 8), (3, 7)} else None, 5, 9, BAR)
print('Bossleiste gemalt')
