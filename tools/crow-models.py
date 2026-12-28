"""Blockzustände und Modelle des Krähenfelder-Updates, die der Datengenerator nicht kennt. Aufruf: python3 tools/crow-models.py"""
import json, os

A = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src', 'main', 'resources', 'assets', 'lostchapters')
ID = 'lostchapters:'
B = ID + 'block/'


def write(path, obj):
    f = os.path.join(A, path + '.json')
    os.makedirs(os.path.dirname(f), exist_ok=True)
    with open(f, 'w') as h:
        json.dump(obj, h, indent=2)
        h.write('\n')


def box(a, b, tex, uv=None, **more):
    """Quader, dessen Flächen ihre Textur in echter Größe zeigen; uv verschiebt alle Flächen an eine feste Ecke."""
    size = [b[i] - a[i] for i in range(3)]
    faces = {}
    for f, w, h, u, v in (('north', size[0], size[1], 16 - b[0], 16 - b[1]), ('south', size[0], size[1], a[0], 16 - b[1]), ('west', size[2], size[1], a[2], 16 - b[1]),
                          ('east', size[2], size[1], 16 - b[2], 16 - b[1]), ('up', size[0], size[2], a[0], a[2]), ('down', size[0], size[2], a[0], 16 - b[2])):
        t = tex.get(f, tex.get('all'))
        if not t:
            continue
        if uv:
            u, v = uv
        u, v = max(0, min(16 - w, u)), max(0, min(16 - h, v))
        faces[f] = {'texture': t, 'uv': [u, v, u + w, v + h], **({'cullface': 'down'} if f == 'down' and a[1] == 0 else {})}
    return {'from': a, 'to': b, 'faces': faces, **more}


def turn(axis, angle, origin):
    return {'origin': origin, 'axis': axis, 'angle': angle}


# ---------- Wildkorn ----------
for name in ('wild_grain', 'wild_grain_1'):
    write('models/block/' + name, {'parent': 'minecraft:block/cross', 'textures': {'cross': B + name}})
write('blockstates/wild_grain', {'variants': {'': [{'model': B + 'wild_grain'}, {'model': B + 'wild_grain', 'y': 90}, {'model': B + 'wild_grain_1'}, {'model': B + 'wild_grain_1', 'y': 90}]}})
write('models/item/wild_grain', {'parent': 'minecraft:item/generated', 'textures': {'layer0': B + 'wild_grain'}})
write('items/wild_grain', {'model': {'type': 'minecraft:model', 'model': ID + 'item/wild_grain'}})

# ---------- Krähennest: Boden, vier Ränder, abstehende Zweige; gefüllt glitzert es ----------
T, IN = {'all': '#twigs'}, {'all': '#twigs', 'up': '#inside'}
nest = [box([2, 0, 2], [14, 2, 14], IN), box([1, 1, 1], [15, 5, 4], T), box([1, 1, 12], [15, 5, 15], T), box([1, 1, 4], [4, 5, 12], T), box([12, 1, 4], [15, 5, 12], T),
        box([0, 3, 5], [2, 4, 15], T, rotation=turn('x', 22.5, [1, 3.5, 10])), box([6, 4, 0], [16, 5, 1.5], T, rotation=turn('z', -22.5, [11, 4.5, 1])),
        box([1, 4, 14], [11, 5, 16], T, rotation=turn('z', 22.5, [6, 4.5, 15])), box([14, 4, 1], [15.5, 5, 10], T, rotation=turn('x', -22.5, [15, 4.5, 5]))]
L = {'all': '#loot'}
loot = [box([5, 2, 5], [8, 4, 8], L, (0, 0), rotation=turn('y', 22.5, [6.5, 2, 6.5])), box([8, 2, 8], [11, 5, 10], L, (8, 0), rotation=turn('y', -22.5, [9.5, 2, 9])),
        box([5, 2, 9], [7, 3, 11], L, (0, 8), rotation=turn('y', 45, [6, 2, 10])), box([9, 2, 5], [11, 3, 7], L, (8, 8))]
tex = {'particle': B + 'crow_nest', 'twigs': B + 'crow_nest', 'inside': B + 'crow_nest_inside', 'loot': B + 'crow_nest_loot'}
write('models/block/crow_nest', {'parent': 'minecraft:block/block', 'textures': tex, 'elements': nest})
write('models/block/crow_nest_full', {'parent': 'minecraft:block/block', 'textures': tex, 'elements': nest + loot})
write('blockstates/crow_nest', {'variants': {'full=false': {'model': B + 'crow_nest'}, 'full=true': {'model': B + 'crow_nest_full'}}})
write('items/crow_nest', {'model': {'type': 'minecraft:model', 'model': B + 'crow_nest'}})

# ---------- Windspiele: gezeichnet vom Block-Entity-Renderer, hier nur die Bruchteilchen ----------
for name, particle in (('bamboo', 'minecraft:block/bamboo_planks'), ('copper', 'minecraft:block/copper_block'), ('amethyst', 'minecraft:block/amethyst_block')):
    write(f'models/block/{name}_wind_chime', {'textures': {'particle': particle}})
    write(f'blockstates/{name}_wind_chime', {'variants': {'': {'model': B + name + '_wind_chime'}}})

# ---------- Strohhut: im Inventar flach, auf dem Kopf räumlich. 1 Einheit = 1 Kopfpixel, y=12 ist der Scheitel ----------
BRIM, CROWN = {'all': '#brim'}, {'all': '#crown', 'up': '#brim'}
write('models/item/straw_hat_worn', {
    'textures': {'particle': ID + 'item/straw_hat_brim', 'brim': ID + 'item/straw_hat_brim', 'crown': ID + 'item/straw_hat_crown', 'feather': ID + 'item/straw_hat_feather'},
    'elements': [box([0, 10, 0], [16, 11, 16], BRIM), box([3.25, 11, 3.25], [12.75, 14, 12.75], CROWN, (3, 11)), box([4.5, 14, 4.5], [11.5, 15, 11.5], CROWN, (3, 2)),
                 box([13, 11, 6], [13, 17, 9], {'west': '#feather', 'east': '#feather'}, (0, 0), rotation=turn('x', -22.5, [13, 11, 7.5]))],
    'display': {'head': {'scale': [1.6, 1.6, 1.6]}, **{k: {'rotation': [20, 135, 0], 'translation': [0, 2, 0], 'scale': [0.5, 0.5, 0.5]} for k in ('thirdperson_righthand', 'thirdperson_lefthand')},
                **{k: {'rotation': [10, 45, 0], 'translation': [0, 3, 0], 'scale': [0.6, 0.6, 0.6]} for k in ('firstperson_righthand', 'firstperson_lefthand')}}})
write('models/item/straw_hat', {'parent': 'minecraft:item/generated', 'textures': {'layer0': ID + 'item/straw_hat'}})
flat, worn = ({'type': 'minecraft:model', 'model': ID + 'item/' + n} for n in ('straw_hat', 'straw_hat_worn'))
write('items/straw_hat', {'model': {'type': 'minecraft:select', 'property': 'minecraft:display_context', 'cases': [{'when': ['gui', 'ground', 'fixed', 'on_shelf'], 'model': flat}], 'fallback': worn}})
