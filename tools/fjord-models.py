"""Blockzustände und Modelle des Fjord-Updates, die der Datengenerator nicht kennt. Aufruf: python3 tools/fjord-models.py"""
import json, os

A = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src', 'main', 'resources', 'assets', 'lostchapters')
B = 'lostchapters:block/'


def write(path, obj):
    f = os.path.join(A, path + '.json')
    os.makedirs(os.path.dirname(f), exist_ok=True)
    with open(f, 'w') as h:
        json.dump(obj, h, indent=2)
        h.write('\n')


def box(a, b, side, lift=0):
    """Fels in echter Pixelgröße, die Textur sitzt an der Stelle des Blocks."""
    (x0, y0, z0), (x1, y1, z1) = a, b
    f = {'north': [16 - x1, 16 - y1, 16 - x0, 16 - y0], 'south': [x0, 16 - y1, x1, 16 - y0], 'west': [z0, 16 - y1, z1, 16 - y0], 'east': [16 - z1, 16 - y1, 16 - z0, 16 - y0],
         'up': [x0, z0, x1, z1], 'down': [x0, z0, x1, z1]}
    return {'from': [x0, y0 + lift, z0], 'to': [x1, y1 + lift, z1], 'faces': {k: {'texture': '#top' if k in ('up', 'down') else side, 'uv': v} for k, v in f.items()}}


def runes(part, z, lit, lift=0):
    e = {'from': [0, lift, z], 'to': [16, 16 + lift, z], 'shade': False, 'faces': {'north': {'texture': '#runes_' + part, 'uv': [0, 0, 16, 16]}}}
    if lit:
        e['light_emission'] = 15
    return e


LOWER = [box([1, 0, 4], [15, 9, 12], '#base'), box([2, 9, 4], [15, 16, 12], '#side')]
UPPER = [box([2, 0, 4], [14, 8, 12], '#side'), box([2, 8, 5], [13, 12, 12], '#side'), box([4, 12, 5], [11, 14, 11], '#side')]


def textures(lit):
    s = '_lit' if lit else ''
    return {'particle': B + 'rune_stone', 'side': B + 'rune_stone', 'base': B + 'rune_stone_base', 'top': B + 'rune_stone_top', 'runes_lower': B + 'rune_stone_runes_lower' + s, 'runes_upper': B + 'rune_stone_runes_upper' + s}


variants = {}
for lit in (False, True):
    s = '_lit' if lit else ''
    for part, boxes in (('lower', LOWER), ('upper', UPPER)):
        name = 'rune_stone_' + part + s
        # Die Runen liegen eine Haaresbreite vor dem Fels.
        write('models/block/' + name, {'parent': 'minecraft:block/block', 'textures': textures(lit), 'elements': boxes + [runes(part, 3.98, lit)]})
        for face, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270)):
            variants[f'facing={face},half={part},lit={str(lit).lower()}'] = {'model': B + name, **({'y': y} if y else {})}
write('blockstates/rune_stone', {'variants': variants})
up = [{**e, 'from': [e['from'][0], e['from'][1] + 16, e['from'][2]], 'to': [e['to'][0], e['to'][1] + 16, e['to'][2]]} for e in UPPER]
write('models/block/rune_stone_item', {'parent': 'minecraft:block/block', 'textures': textures(False), 'elements': LOWER + up + [runes('lower', 3.98, False), runes('upper', 3.98, False, 16)], 'display': {
    'gui': {'rotation': [20, 200, 0], 'translation': [0, -3.6, 0], 'scale': [.5, .5, .5]}, 'ground': {'translation': [0, 1, 0], 'scale': [.25, .25, .25]}, 'fixed': {'translation': [0, -4, 0], 'scale': [.45, .45, .45]},
    'thirdperson_righthand': {'rotation': [75, 225, 0], 'translation': [0, 1, 1], 'scale': [.3, .3, .3]}, 'firstperson_righthand': {'rotation': [0, 200, 0], 'translation': [0, -1, 0], 'scale': [.35, .35, .35]},
    'firstperson_lefthand': {'rotation': [0, 200, 0], 'translation': [0, -1, 0], 'scale': [.35, .35, .35]}}})
write('items/rune_stone', {'model': {'type': 'minecraft:model', 'model': B + 'rune_stone_item'}})

# ---------- Trollmoos ----------
write('models/block/troll_moss', {'parent': 'minecraft:block/carpet', 'textures': {'wool': B + 'troll_moss'}})
write('blockstates/troll_moss', {'variants': {'': [{'model': B + 'troll_moss', **({'y': y} if y else {})} for y in (0, 90, 180, 270)]}})
write('items/troll_moss', {'model': {'type': 'minecraft:model', 'model': B + 'troll_moss'}})
