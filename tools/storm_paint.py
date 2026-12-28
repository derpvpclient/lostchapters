"""Malwerkzeuge für tools/storm-textures.py: feste Zufallswerte, Rampen, Sprites aus Zeichen, Quader-Netze."""
import math
import os
from PIL import Image

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src', 'main', 'resources')
TEX = os.path.join(ROOT, 'assets', 'lostchapters', 'textures')


def rgb(c):
    if isinstance(c, tuple):
        return c if len(c) == 4 else c + (255,)
    c = c.lstrip('#')
    return tuple(int(c[i:i + 2], 16) for i in range(0, len(c), 2)) + ((255,) if len(c) == 6 else ())


def rnd(x, y, s):
    """Fester Zufall je Pixel (0 bis 1), damit jede Ausführung dieselben Bilder malt."""
    h = (x * 374761393 + y * 668265263 + s * 2147483647) & 0xffffffff
    h = ((h ^ (h >> 13)) * 1274126177) & 0xffffffff
    return (h ^ (h >> 16)) / 4294967296


def save(name, img, root=TEX):
    f = os.path.join(root, name + '.png')
    os.makedirs(os.path.dirname(f), exist_ok=True)
    img.save(f)


def draw(name, fn, w=16, h=16, root=TEX):
    img = Image.new('RGBA', (w, h))
    for y in range(h):
        for x in range(w):
            c = fn(x, y)
            if c:
                img.putpixel((x, y), rgb(c))
    save(name, img, root)
    return img


def sprite(name, rows, pal, w=16, h=16):
    """Bild aus Zeichen: jede Zeile ein String, '.' ist durchsichtig, kurze Zeilen werden aufgefüllt."""
    return draw(name, lambda x, y: pal.get(rows[y][x]) if y < len(rows) and x < len(rows[y]) and rows[y][x] != '.' else None, w, h)


def ramp(stops):
    c = [rgb(s) for s in stops]

    def at(t):
        f = max(0, min(1, t)) * (len(c) - 1)
        return c[min(len(c) - 1, int(f + 0.5))]
    return at


def recolor(src, dst, stops, keep=None):
    """Helligkeit -> Farbskala, für die Kleinteile des Holzsatzes (Schilder, Tür-Item)."""
    img = Image.open(os.path.join(TEX, src + '.png')).convert('RGBA')
    px = img.load()
    lum = lambda p: 0.3 * p[0] + 0.59 * p[1] + 0.11 * p[2]
    pts = [(x, y) for y in range(img.height) for x in range(img.width) if px[x, y][3] and not (keep and keep(px[x, y]))]
    lo, hi = min(lum(px[p]) for p in pts), max(lum(px[p]) for p in pts)
    r = ramp(stops)
    for p in pts:
        px[p] = r((lum(px[p]) - lo) / max(1, hi - lo))[:3] + (px[p][3],)
    save(dst, img)


class Skin:
    """Textur für ein Entity-Modell. box() malt einen Quader im UV-Schema von Minecraft; pick(face, x, y, w, h) nennt die Farbe."""

    def __init__(self, w, h):
        self.img = Image.new('RGBA', (w, h))

    def box(self, u, v, w, h, d, pick):
        for face, fx, fy, fw, fh in (('top', u + d, v, w, d), ('bottom', u + d + w, v, w, d), ('right', u, v + d, d, h),
                                     ('front', u + d, v + d, w, h), ('left', u + d + w, v + d, d, h), ('back', u + 2 * d + w, v + d, w, h)):
            for y in range(fh):
                for x in range(fw):
                    c = pick(face, x, y, fw, fh)
                    if c:
                        self.img.putpixel((fx + x, fy + y), rgb(c))
        return self

    def save(self, name):
        save('entity/' + name, self.img)


def material(pal, seed, sx=3, sy=2, edge=True):
    """Ruhige Fläche aus Flecken: vier Töne von dunkel nach hell, Oberseite heller, Unterseite dunkler, Kanten mit Licht und Schatten."""
    n = len(pal)

    def pick(face, x, y, w, h):
        k = 1 + int(rnd(x // sx + (y // sy) % 2, y // sy, seed + len(face)) * (n - 1.01))
        if face == 'top':
            k = max(k, n - 2)
        elif face == 'bottom':
            k = 0
        elif edge and h > 3:
            if y == 0:
                k = n - 1
            elif y == h - 1:
                k = 0
        return pal[max(0, min(n - 1, k))]
    return pick


def poly(pts, x, y):
    c, j = False, len(pts) - 1
    for i in range(len(pts)):
        (a, b), (d, e) = pts[i], pts[j]
        if (b > y) != (e > y) and x < (d - a) * (y - b) / (e - b) + a:
            c = not c
        j = i
    return c


class Icon:
    """Bild aus Formen: jede bekommt Licht von oben links und einen dunklen Umriss in ihrer eigenen Farbe."""

    def __init__(self):
        self.px = {}

    def shape(self, inside, pal, centre, size, outline=True):
        cells = {(x, y) for x in range(16) for y in range(16) if inside(x + .5, y + .5)}
        for x, y in cells:
            edge = outline and any((x + a, y + b) not in cells for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1)))
            t = ((x + .5 - centre[0]) + (y + .5 - centre[1]) * 1.3) / size
            if edge:
                self.px[x, y] = pal[1] if t < -.55 else pal[0]
            else:
                self.px[x, y] = pal[5] if t < -.55 else pal[4] if t < -.05 else pal[3] if t < .55 else pal[2]
        return self

    def oval(self, cx, cy, a, b, turn, pal, outline=True):
        c, s = math.cos(turn), math.sin(turn)
        return self.shape(lambda x, y: (((x - cx) * c + (y - cy) * s) / a) ** 2 + ((-(x - cx) * s + (y - cy) * c) / b) ** 2 <= 1, pal, (cx, cy), min(a, b) * 1.5, outline)

    def poly(self, pts, pal, outline=True):
        cx, cy = sum(p[0] for p in pts) / len(pts), sum(p[1] for p in pts) / len(pts)
        return self.shape(lambda x, y: poly(pts, x, y), pal, (cx, cy), max(abs(p[0] - cx) + abs(p[1] - cy) for p in pts) * .7, outline)

    def dots(self, colour, *at):
        for p in at:
            self.px[p] = colour
        return self

    def over(self, colour, *at):
        """Nur dort malen, wo schon etwas ist."""
        for p in at:
            if p in self.px:
                self.px[p] = colour
        return self

    def save(self, name):
        draw('item/' + name, lambda x, y: self.px.get((x, y)))
