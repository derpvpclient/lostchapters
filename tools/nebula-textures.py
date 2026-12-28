"""Texturen des Sternennebel-Blocks: ein bewegtes Bild über 4x4 Blöcke, dazu der polierte Nebelstein.
Aufruf: python3 tools/nebula-textures.py (braucht numpy und Pillow)"""
import os
import numpy as np
from PIL import Image

OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../src/main/resources/assets/lostchapters/textures/block/')
FRAMES, FRAMETIME = 40, 8  # 16 Sekunden je Durchlauf
N = 64; TAU = 2 * np.pi
Y, X = np.mgrid[0:N, 0:N].astype(float)
hexs = lambda s: np.array([[int(c[i:i + 2], 16) for i in (0, 2, 4)] for c in s.split()], np.uint8)
def noise(seed, per, t, x=X, y=Y):  # nahtloses, zeitlich geschlossenes Rauschen; per = Zellen über 64 Pixel
    r = np.random.default_rng(seed); g = np.sin(TAU * (t + r.random((per, per)))) * .5 + r.random((per, per)) - .5
    u, v = x / N * per, y / N * per; i, j = np.floor(u).astype(int), np.floor(v).astype(int)
    f = lambda a: a * a * a * (a * (a * 6 - 15) + 10); a, b = f(u - i), f(v - j)
    G = lambda p, q: g[q % per, p % per]
    return (G(i, j) * (1 - a) + G(i + 1, j) * a) * (1 - b) + (G(i, j + 1) * (1 - a) + G(i + 1, j + 1) * a) * b
def fbm(seed, per, t, x=X, y=Y, o=4):
    return sum(noise(seed + k * 7, per << k, t if k < 2 else 0, x, y) * .55 ** k for k in range(o))
def norm(a, lo=2, hi=98): p, q = np.percentile(a, [lo, hi]); return np.clip((a - p) / (q - p), 0, 1)
def soft(l):  # Einzelpixel entfernen, damit klare Farbflächen entstehen
    n = np.stack([np.roll(l, s, a) for s, a in ((1, 0), (-1, 0), (1, 1), (-1, 1))]); s = np.sort(n, 0)
    alone = (n != l).sum(0) >= 4
    return np.where(alone, s[1], l)
def paint(v, zone, ramps):  # v = Helligkeit 0..1, zone = welche Farbreihe
    R = np.stack([hexs(r) for r in ramps]); k = R.shape[1]
    l = soft(np.clip((v * k).astype(int), 0, k - 1))
    b, c = X.astype(int) % 16, Y.astype(int) % 16  # polierte Kante je Block
    l = l + ((b == 0) | (c == 0)) * 1 - ((b == 15) | (c == 15)) * 1
    im = R[zone, np.clip(l, 0, k - 1)].copy()
    d = (b == 15) | (c == 15); im[d] = (im[d] * .62).astype(np.uint8)
    e = ((b == 0) | (c == 0)) & ~d; im[e] = np.minimum(im[e] * 1.12 + 14, 255).astype(np.uint8)
    return im
def dot(im, x, y, c): im[int(y) % N, int(x) % N] = c
def stars(im, seed, n, t, tint, bigs=3, mask=None):
    r = np.random.default_rng(seed); T = hexs(tint)
    for k in range(n):
        x, y, ph = r.integers(0, N), r.integers(0, N), r.random()
        if x % 16 in (0, 15) or y % 16 in (0, 15) or (mask is not None and mask[y, x]): continue
        dot(im, x, y, T[k % len(T)] if np.sin(TAU * (t + ph)) > -.75 else (T[k % len(T)] * .55).astype(np.uint8))
    for k in range(bigs):
        x, y, ph = r.integers(0, 4) * 16 + r.integers(4, 12), r.integers(0, 4) * 16 + r.integers(4, 12), r.random()
        if mask is not None and mask[y, x]: continue
        c = T[k % len(T)]; L = 2 if np.sin(TAU * (t + ph)) > -.2 else 1
        for d in range(1, L + 1):
            for a, b in ((d, 0), (-d, 0), (0, d), (0, -d)): dot(im, x + a, y + b, c if d == 1 else (c * .6).astype(np.uint8))
        dot(im, x, y, (255, 255, 255))
    return im
def zones(a, *cuts): return sum((a > c).astype(int) for c in cuts)
VIO = '0b0820 170f3a 2a1a5c 43278a 6638b8 9250dc c07cf4 e8b4ff fff0ff'
PIN = '10081f 260f3c 4a1658 7a2078 b0308e dc4c9c f87cb0 ffb4cc fff0f0'
BLU = '060a20 0c1640 142868 1e4298 2c66c8 449ae8 70c8fc b0e8ff f4ffff'
def nebel(t):  # Wirbel: Gasfäden drehen sich um ein helles Zentrum
    cx, cy = 38, 26; dx, dy = X - cx, Y - cy; r = np.hypot(dx, dy); w = 1.9 * np.exp(-r / 17)
    x2, y2 = cx + dx * np.cos(w) - dy * np.sin(w), cy + dx * np.sin(w) + dy * np.cos(w)
    q = 7 * fbm(33, 2, t, x2, y2, 3); a = fbm(3, 3, t, x2 + q, y2 * 1.0 - q); fil = np.clip(1 - np.abs(a - np.median(a)) * 3.4, 0, 1)
    b = norm(fbm(21, 2, t, x2 + q, y2)); v = fil ** 1.2 * (.36 + .55 * b) + .7 * np.exp(-(r / 7.5) ** 2) + .2 * b
    return stars(paint(np.clip(v, 0, .97), zones(norm(fbm(77, 2, t, x2, y2 + q, 2)), .34, .64), [BLU, VIO, PIN]), 5, 46, t, 'ffffff d8c8ff a8dcff', 5)
def rand(ramp):  # polierter dunkler Rahmenblock passend zum Motiv
    p = hexs(ramp); im = np.zeros((16, 16, 3), np.uint8); im[:] = p[1]
    for y in range(1, 15):
        for x in range(1, 15):
            if 9 <= x + y <= 12: im[y, x] = p[2]  # Glanzstreifen
    im[0] = p[3]; im[:, 0] = p[3]; im[15] = p[0]; im[:, 15] = p[0]
    for x, y, k in ((11, 5, 5), (4, 12, 4), (12, 11, 3)): im[y, x] = p[k]
    return im

Image.fromarray(rand(VIO)).save(OUT + 'polished_nebula_stone.png')
film = [nebel(k / FRAMES) for k in range(FRAMES)]
for row in range(4):
    for col in range(4):
        name = f'nebula_block_{col}_{row}.png'
        strip = np.concatenate([f[row * 16:row * 16 + 16, col * 16:col * 16 + 16] for f in film])
        Image.fromarray(strip).save(OUT + name)
        with open(OUT + name + '.mcmeta', 'w') as f:
            f.write('{\n  "animation": {\n    "interpolate": true,\n    "frametime": %d\n  }\n}\n' % FRAMETIME)
