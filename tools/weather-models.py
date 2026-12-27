"""Blockzustände, Modelle und Partikellisten des Wetter-Updates, die der Datengenerator nicht kennt.
Aufruf: python3 tools/weather-models.py"""
import json, os

A = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src', 'main', 'resources', 'assets', 'lostchapters')
ID = 'lostchapters:'


def write(path, obj):
    f = os.path.join(A, path + '.json')
    os.makedirs(os.path.dirname(f), exist_ok=True)
    with open(f, 'w') as h:
        json.dump(obj, h, indent=2)
        h.write('\n')


def item(name, model=None):
    write('items/' + name, {'model': {'type': 'minecraft:model', 'model': ID + 'block/' + (model or name)}})


# ---------- Partikel ----------
for name, count in {'hail': 3, 'big_flake': 3, 'sand_gust': 3, 'snow_gust': 3, 'mist': 2, 'breath': 2}.items():
    write('particles/' + name, {'textures': [ID + '%s_%d' % (name, i) for i in range(count)]})
write('particles/ice_glint', {'textures': [ID + 'ice_glint']})

# ---------- Neuschnee ----------
SIDES = ('north', 'south', 'east', 'west')
variants = {}
for h in (1, 2, 3):
    for tracks in ('', '_tracks'):
        top = 2 * h
        faces = {s: {'uv': [0, 16 - top, 16, 16], 'texture': '#side', 'cullface': s} for s in SIDES}
        faces.update(down={'texture': '#side', 'cullface': 'down'}, up={'uv': [0, 0, 16, 16], 'texture': '#top'})
        write('models/block/fresh_snow%s_%d' % (tracks, h), {'parent': 'minecraft:block/thin_block',
              'textures': {'particle': ID + 'block/fresh_snow', 'side': ID + 'block/fresh_snow', 'top': ID + 'block/fresh_snow' + tracks},
              'elements': [{'from': [0, 0, 0], 'to': [16, top, 16], 'faces': faces}]})
    for t in range(3):
        m = {'model': ID + 'block/fresh_snow%s_%d' % ('_tracks' if t else '', h)}
        variants['layers=%d,tracks=%d' % (h, t)] = {**m, 'y': 90} if t == 2 else m
write('blockstates/fresh_snow', {'variants': variants})

# ---------- Pfütze ----------
for i in range(2):
    write('models/block/puddle_%d' % i, {'textures': {'particle': ID + 'block/puddle_%d' % i, 'water': ID + 'block/puddle_%d' % i}, 'ambientocclusion': False,
          'elements': [{'from': [0, 0.4, 0], 'to': [16, 0.4, 16], 'faces': {'up': {'uv': [0, 0, 16, 16], 'texture': '#water'}}}]})
write('blockstates/puddle', {'variants': {'': [{'model': ID + 'block/puddle_%d' % i, 'y': y} for i in range(2) for y in (0, 90, 180, 270)]}})

# ---------- Geweih an der Wand ----------
def cube(a, b, tex, r=None, faces=SIDES + ('up', 'down')):
    """Quader mit Flächen in natürlicher Pixelgröße."""
    s = [b[i] - a[i] for i in range(3)]
    size = {'north': (s[0], s[1]), 'south': (s[0], s[1]), 'east': (s[2], s[1]), 'west': (s[2], s[1]), 'up': (s[0], s[2]), 'down': (s[0], s[2])}
    e = {'from': a, 'to': b, 'faces': {f: {'uv': [0, 0, min(16, size[f][0]), min(16, size[f][1])], 'texture': tex} for f in faces}}
    if r:
        e['rotation'] = {'angle': r[1], 'axis': r[0], 'origin': r[2]}
    return e


horns = [cube([6, 2, 15], [10, 8, 16], '#board')]
for s in (-1, 1):
    x = lambda v, w: (8 + v, 8 + v + w) if s > 0 else (8 - v - w, 8 - v)
    def part(v, w, y0, y1, z0, z1, *r):
        a, b = x(v, w)
        return cube([a, y0, z0], [b, y1, z1], '#horn', *r)
    horns += [part(1, 2, 5, 7, 11, 15), part(2, 2, 6, 11, 10, 12, ('z', -22.5 * s, [8 + 3 * s, 6, 11])), part(4, 2, 10, 16, 10, 12), part(1, 1, 7, 11, 9.5, 10.5, ('x', -22.5, [8, 7, 10])),
              part(6, 1, 11, 15, 10.5, 11.5, ('z', -45 * s, [8 + 6 * s, 11, 11])), part(4.5, 1, 13, 17, 8, 9, ('x', -22.5, [8, 13, 9]))]
write('models/block/antlers', {'parent': 'minecraft:block/block', 'textures': {'particle': ID + 'block/antlers', 'horn': ID + 'block/antlers', 'board': ID + 'block/antlers_board'}, 'elements': horns})
write('blockstates/antlers', {'variants': {'facing=' + f: {'model': ID + 'block/antlers', 'y': y} if y else {'model': ID + 'block/antlers'} for f, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270))}})
