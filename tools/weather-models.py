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
