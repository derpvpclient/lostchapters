"""Modelle der Kokonlaterne, der Ringlaterne, des Mondsockels und des Flügelfächers. Aufruf: python3 tools/silkwood-queen-models.py (nach silkwood-queen-textures.py)"""
import json, os
from PIL import Image

A = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src', 'main', 'resources', 'assets', 'lostchapters')
ID = 'lostchapters:'


def write(path, obj):
    f = os.path.join(A, path + '.json')
    os.makedirs(os.path.dirname(f), exist_ok=True)
    with open(f, 'w') as h:
        json.dump(obj, h, indent=2)
        h.write('\n')


def box(a, b, tex, **more):
    """Quader, dessen Flächen ihre Textur in echter Größe zeigen."""
    lim = lambda v: max(0, min(16, v))
    faces = {}
    for f, uv in {'north': (16 - b[0], 16 - b[1], 16 - a[0], 16 - a[1]), 'south': (a[0], 16 - b[1], b[0], 16 - a[1]), 'west': (a[2], 16 - b[1], b[2], 16 - a[1]),
                  'east': (16 - b[2], 16 - b[1], 16 - a[2], 16 - a[1]), 'up': (a[0], a[2], b[0], b[2]), 'down': (a[0], 16 - b[2], b[0], 16 - a[2])}.items():
        t = tex.get(f, tex.get('all')) if isinstance(tex, dict) else tex
        if t:
            faces[f] = {'texture': t, 'uv': [lim(c) for c in uv]}
    return {'from': a, 'to': b, 'faces': faces, **more}


# ---------- Kokonlaterne: Seite bei (0,0) 8x10, Deckel bei (8,0) 8x8, Fäden darunter ----------
def cocoon(y, dx=0):
    """Kokon mit runden Schultern; y = Unterkante."""
    side = lambda w, h, o: [o, 10 - h, o + w, 10] if h < 10 else [o, 0, o + w, h]
    def part(a, b, u, v, glow):
        w, h = b[0] - a[0], b[1] - a[1]
        f = {k: {'texture': '#c', 'uv': [u, v, u + w, v + h]} for k in ('north', 'south', 'east', 'west')}
        f.update({k: {'texture': '#c', 'uv': [8, 0, 8 + w, w]} for k in ('up', 'down')})
        return {'from': [a[0], a[1] + y, a[2]], 'to': [b[0], b[1] + y, b[2]], 'faces': f, 'light_emission': glow}
    return [part([5, 0, 5], [11, 11, 11], 1, 0, 6), part([4, 2, 4], [12, 9, 12], 0, 1, 10), part([7, 11, 7], [9, 12, 9], 11, 1, 0)]


def strands(y0, y1):
    """Zwei gekreuzte Fäden zur Decke."""
    out = []
    for a in (45, -45):
        out.append({'from': [6, y0, 8], 'to': [10, y1, 8], 'shade': False, 'rotation': {'origin': [8, 8, 8], 'axis': 'y', 'angle': a},
                    'faces': {f: {'texture': '#c', 'uv': [0, 10, 4, 10 + (y1 - y0)]} for f in ('north', 'south')}})
    return out


foot = {'from': [3, 0, 3], 'to': [13, 0.5, 13], 'faces': {**{f: {'texture': '#c', 'uv': [4, 10, 14, 16]} for f in ('up', 'down')}, **{f: {'texture': '#c', 'uv': [4, 15, 14, 15.5]} for f in ('north', 'south', 'east', 'west')}}}
T = {'particle': ID + 'block/cocoon_lantern', 'c': ID + 'block/cocoon_lantern'}
write('models/block/cocoon_lantern', {'parent': 'minecraft:block/block', 'textures': T, 'elements': [foot] + cocoon(0.5)})
write('models/block/cocoon_lantern_hanging', {'parent': 'minecraft:block/block', 'textures': T, 'elements': cocoon(1) + strands(12, 16)})
write('blockstates/cocoon_lantern', {'variants': {'hanging=false': {'model': ID + 'block/cocoon_lantern'}, 'hanging=true': {'model': ID + 'block/cocoon_lantern_hanging'}}})
write('models/item/cocoon_lantern', {'parent': 'minecraft:item/generated', 'textures': {'layer0': ID + 'item/cocoon_lantern'}})
write('items/cocoon_lantern', {'model': {'type': 'minecraft:model', 'model': ID + 'item/cocoon_lantern'}})

# ---------- Ringlaterne: Goldrahmen, Glas, Haube ----------
for s in ('', '_lit'):
    glow = {'light_emission': 15} if s else {}
    rim = {'light_emission': 7} if s else {}
    f = {'up': '#t', 'down': '#t', 'all': '#f'}
    write('models/block/ring_lantern' + s, {'parent': 'minecraft:block/block', 'textures': {'particle': ID + 'block/ring_lantern_frame', 'f': ID + 'block/ring_lantern_frame', 't': ID + 'block/ring_lantern_top', 'g': ID + 'block/ring_lantern_glass' + s}, 'elements': [
        box([2, 2, 2], [14, 12, 14], '#g', **glow), box([1, 0, 1], [15, 2, 15], f, **rim), box([1, 11, 1], [15, 13, 15], f, **rim), box([5, 13, 5], [11, 16, 11], f, **rim)]
        + [box([x, 2, z], [x + 2, 11, z + 2], '#f', **rim) for x in (1, 13) for z in (1, 13)]})
write('blockstates/ring_lantern', {'variants': {'lit=false': {'model': ID + 'block/ring_lantern'}, 'lit=true': {'model': ID + 'block/ring_lantern_lit'}}})
write('items/ring_lantern', {'model': {'type': 'minecraft:model', 'model': ID + 'block/ring_lantern'}})

# ---------- Mondsockel ----------
D = {'up': '#t', 'down': '#b', 'all': '#s'}
write('models/block/moon_dais', {'parent': 'minecraft:block/block', 'textures': {'particle': ID + 'block/moon_dais_side', 's': ID + 'block/moon_dais_side', 't': ID + 'block/moon_dais_top', 'b': ID + 'block/moon_dais_bottom'}, 'elements': [
    box([0, 0, 0], [16, 4, 16], {**D, 'up': '#b'}), box([2, 4, 2], [14, 12, 14], {'all': '#s'}), box([0, 12, 0], [16, 16, 16], D)]})
write('models/block/moon_dais_lantern', {'textures': T, 'elements': [{**e, 'from': [e['from'][0], e['from'][1] + 16, e['from'][2]], 'to': [e['to'][0], e['to'][1] + 16, e['to'][2]]} for e in [foot] + cocoon(0.5)]})
write('blockstates/moon_dais', {'multipart': [{'apply': {'model': ID + 'block/moon_dais'}}, {'when': {'awake': 'true'}, 'apply': {'model': ID + 'block/moon_dais_lantern'}}]})
write('items/moon_dais', {'model': {'type': 'minecraft:model', 'model': ID + 'block/moon_dais'}})

# ---------- Flügelfächer: im Inventar flach, in der Hand eine Scheibe mit echten Kanten ----------
img = Image.open(os.path.join(A, 'textures/item/wing_fan_in_hand.png')).convert('RGBA')
solid = lambda x, y: 0 <= x < 32 and 0 <= y < 32 and img.getpixel((x, y))[3] > 0
Z0, Z1, OX, OY = 7.5, 8.5, -8, 26   # Griffmitte liegt bei (8, 0)
uv = lambda x0, y0, x1, y1: [x0 / 2, y0 / 2, x1 / 2, y1 / 2]
elements = [{'from': [OX, OY - 32, Z0], 'to': [OX + 32, OY, Z1], 'faces': {'south': {'texture': '#0', 'uv': uv(0, 0, 32, 32)}, 'north': {'texture': '#0', 'uv': uv(32, 0, 0, 32)}}}]
for y in range(32):
    x = 0
    while x < 32:
        if not solid(x, y):
            x += 1
            continue
        a = x
        while solid(x, y):
            x += 1
        faces = {'west': {'texture': '#0', 'uv': uv(a, y, a + 1, y + 1)}, 'east': {'texture': '#0', 'uv': uv(x - 1, y, x, y + 1)}}
        if any(not solid(i, y - 1) for i in range(a, x)):
            faces['up'] = {'texture': '#0', 'uv': uv(a, y, x, y + 1)}
        if any(not solid(i, y + 1) for i in range(a, x)):
            faces['down'] = {'texture': '#0', 'uv': uv(a, y, x, y + 1)}
        elements.append({'from': [OX + a, OY - y - 1, Z0], 'to': [OX + x, OY - y, Z1], 'faces': faces})
hand = {'thirdperson_righthand': {'rotation': [0, -90, 20], 'translation': [0, 5, 1.5], 'scale': [0.7, 0.7, 0.7]}, 'firstperson_righthand': {'rotation': [0, -15, 8], 'translation': [-1.5, 3.5, -1], 'scale': [0.55, 0.55, 0.55]}}
hand['thirdperson_lefthand'] = {**hand['thirdperson_righthand'], 'rotation': [0, 90, -20]}
hand['firstperson_lefthand'] = {**hand['firstperson_righthand'], 'rotation': [0, 15, -8]}
write('models/item/wing_fan_in_hand', {'textures': {'0': ID + 'item/wing_fan_in_hand', 'particle': ID + 'item/wing_fan'}, 'elements': elements, 'display': hand})
for n in ('wing_fan',):
    write('models/item/' + n, {'parent': 'minecraft:item/handheld', 'textures': {'layer0': ID + 'item/' + n}})
write('items/wing_fan', {'model': {'type': 'minecraft:select', 'property': 'minecraft:display_context', 'cases': [{'when': ['gui', 'ground', 'fixed', 'on_shelf'], 'model': {'type': 'minecraft:model', 'model': ID + 'item/wing_fan'}}],
                                   'fallback': {'type': 'minecraft:model', 'model': ID + 'item/wing_fan_in_hand'}}})
print('Modelle der Königin geschrieben')
