"""Blockzustände und Modelle des Gewitter-Updates, die der Datengenerator nicht kennt (leuchtende Risse, runde Trommel,
Sturmlampe, Schrein-Trommeln). Aufruf: python3 tools/storm-models.py"""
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


FULL = {'from': [0, 0, 0], 'to': [16, 16, 16]}
SIDES = ('north', 'south', 'east', 'west')


def faces(names, tex, cull=True):
    return {n: ({'texture': tex, 'cullface': n} if cull else {'texture': tex}) for n in names}


def overlay(name, textures, base, glow):
    """Würfel mit einer zweiten, selbst leuchtenden Ebene."""
    write('models/block/' + name, {'parent': 'minecraft:block/block', 'textures': textures, 'elements': [
        {**FULL, 'faces': base}, {**FULL, 'light_emission': 15, 'shade': False, 'faces': glow}]})


# Gespaltener Blitzkiefernstamm
base = faces(SIDES, '#side')
base.update(faces(('up', 'down'), '#end'))
overlay('split_lightning_pine_log', {'particle': ID + 'block/split_lightning_pine_log', 'side': ID + 'block/split_lightning_pine_log',
        'end': ID + 'block/lightning_pine_log_top', 'glow': ID + 'block/split_lightning_pine_log_glow'}, base, faces(SIDES, '#glow'))
M = ID + 'block/split_lightning_pine_log'
write('blockstates/split_lightning_pine_log', {'variants': {'axis=y': {'model': M}, 'axis=z': {'model': M, 'x': 90}, 'axis=x': {'model': M, 'x': 90, 'y': 90}}})
item('split_lightning_pine_log')

# Blitzglas
ALL = SIDES + ('up', 'down')
write('models/block/lightning_glass', {'parent': 'minecraft:block/cube_all', 'textures': {'all': ID + 'block/lightning_glass'}})
overlay('lightning_glass_lit', {'particle': ID + 'block/lightning_glass_lit', 'all': ID + 'block/lightning_glass_lit', 'glow': ID + 'block/lightning_glass_glow'},
        faces(ALL, '#all'), faces(ALL, '#glow'))
write('blockstates/lightning_glass', {'variants': {'storm=%d' % i: {'model': ID + 'block/lightning_glass' + ('_lit' if i else '')} for i in range(4)}})
item('lightning_glass')

# Sturmlampe
for i in range(4):
    write('models/block/storm_lamp_%d' % i, {'parent': 'minecraft:block/cube_column', 'textures': {'side': ID + 'block/storm_lamp_%d' % i, 'end': ID + 'block/storm_lamp_top'}})
write('blockstates/storm_lamp', {'variants': {'storm=%d' % i: {'model': ID + 'block/storm_lamp_%d' % i} for i in range(4)}})
item('storm_lamp', 'storm_lamp_2')

# Funkenwolle
for s in ('', '_powered'):
    write('models/block/spark_wool' + s, {'parent': 'minecraft:block/cube_all', 'textures': {'all': ID + 'block/spark_wool' + s}})
write('blockstates/spark_wool', {'variants': {'powered=false': {'model': ID + 'block/spark_wool'}, 'powered=true': {'model': ID + 'block/spark_wool_powered'}}})
item('spark_wool')

# Donnertrommel: achteckig, aus zwei Quaderpaaren, eines davon um 45 Grad gedreht
LO, HI = 4.69, 11.31
rot = {'origin': [8, 8, 8], 'axis': 'y', 'angle': 45}
uv = [LO, 2, HI, 16]
for s in ('', '_charged'):
    els = []
    for r in (None, rot):
        for frm, to, names in (([LO, 0, 0], [HI, 14, 16], ('north', 'south')), ([0, 0, LO], [16, 14, HI], ('east', 'west'))):
            e = {'from': frm, 'to': to, 'faces': {n: {'texture': '#side', 'uv': uv} for n in names}}
            if r:
                e['rotation'] = r
            els.append(e)
    top = {'from': [0, 14, 0], 'to': [16, 14, 16], 'faces': {'up': {'texture': '#top', 'uv': [0, 0, 16, 16]}}}
    if s:
        top['light_emission'] = 15
    els.append(top)
    els.append({'from': [0, 0, 0], 'to': [16, 0, 16], 'faces': {'down': {'texture': '#bottom', 'uv': [0, 0, 16, 16], 'cullface': 'down'}}})
    write('models/block/thunder_drum' + s, {'parent': 'minecraft:block/block', 'textures': {'particle': ID + 'block/thunder_drum_side', 'side': ID + 'block/thunder_drum_side',
          'top': ID + 'block/thunder_drum_top' + s, 'bottom': ID + 'block/thunder_drum_top'}, 'elements': els})
write('blockstates/thunder_drum', {'variants': {'charged=false': {'model': ID + 'block/thunder_drum'}, 'charged=true': {'model': ID + 'block/thunder_drum_charged'}}})
item('thunder_drum')

# Schrein-Trommeln
for c in ('blue', 'yellow', 'red', 'green'):
    n = 'shrine_drum_' + c
    variants = {}
    for s in ('', '_lit'):
        write('models/block/' + n + s, {'parent': 'minecraft:block/orientable', 'textures': {'front': ID + 'block/' + n + s, 'side': ID + 'block/schist', 'top': ID + 'block/schist'}})
        for y, f in enumerate(('north', 'east', 'south', 'west')):
            v = {'model': ID + 'block/' + n + s}
            if y:
                v['y'] = y * 90
            variants['facing=%s,lit=%s' % (f, 'true' if s else 'false')] = v
    write('blockstates/' + n, {'variants': variants})
    item(n)
print('Gewitter-Modelle geschrieben')

# ---------- Donnerkeil: im Inventar flach, in der Hand als geschliffener Blitz; geworfen bleibt nur die leere Fassung ----------
def cuboid(a, b, at, rot=None):
    u, v = at
    w, h, d = b[0] - a[0], b[1] - a[1], b[2] - a[2]
    uv = lambda x, y: [round(u + 0, 3), round(v + 0, 3), round(u + min(8, x) / 2, 3), round(v + min(16, y) / 2, 3)]
    e = {'from': a, 'to': b, 'faces': {f: {'uv': uv(*s), 'texture': '#0'} for f, s in
         {'north': (w, h), 'south': (w, h), 'east': (d, h), 'west': (d, h), 'up': (w, d), 'down': (w, d)}.items()}}
    if rot:
        e['rotation'] = rot
    return e


GLASS_UV, PATINA_UV, COPPER_UV, WOOD_UV = (0, 0), (8, 0), (0, 8), (8, 8)
socket = [cuboid([7, -3, 7], [9, 4, 9], WOOD_UV), cuboid([6.5, -4.5, 6.5], [9.5, -2.5, 9.5], COPPER_UV), cuboid([4.5, 3, 5.5], [11.5, 6, 10.5], COPPER_UV),
          cuboid([3, 4, 7], [4.5, 9, 9], PATINA_UV, {'origin': [4, 4, 8], 'axis': 'z', 'angle': 22.5}), cuboid([11.5, 4, 7], [13, 8, 9], PATINA_UV, {'origin': [12, 4, 8], 'axis': 'z', 'angle': -22.5})]
blade = [cuboid([5.5, 6, 6.5], [9.5, 17, 9.5], GLASS_UV), cuboid([6, 17, 7], [8.5, 21, 9], (1, 0), {'origin': [7, 17, 8], 'axis': 'z', 'angle': -22.5}),
         cuboid([9.5, 6, 7], [12, 13, 9], (2, 1), {'origin': [10, 6, 8], 'axis': 'z', 'angle': -22.5})]
hand = {'thirdperson_righthand': {'rotation': [0, -90, 10], 'translation': [0, 5, 0.5], 'scale': [0.7, 0.7, 0.7]}, 'firstperson_righthand': {'rotation': [0, -90, 12], 'translation': [0, 3.5, 1.2], 'scale': [0.5, 0.5, 0.5]}}
hand['thirdperson_lefthand'] = {**hand['thirdperson_righthand'], 'rotation': [0, 90, -10]}
hand['firstperson_lefthand'] = {**hand['firstperson_righthand'], 'rotation': [0, 90, -12]}
TX = {'0': ID + 'item/thunder_wedge_in_hand', 'particle': ID + 'item/thunder_wedge'}
write('models/item/thunder_wedge_in_hand', {'textures': TX, 'elements': socket + blade, 'display': hand})
write('models/item/thunder_wedge_empty_in_hand', {'textures': TX, 'elements': socket, 'display': hand})
for n in ('thunder_wedge', 'thunder_wedge_empty'):
    write('models/item/' + n, {'parent': 'minecraft:item/generated', 'textures': {'layer0': ID + 'item/' + n}})


def by_place(n):
    return {'type': 'minecraft:select', 'property': 'minecraft:display_context', 'cases': [{'when': ['gui', 'ground', 'fixed', 'on_shelf'], 'model': {'type': 'minecraft:model', 'model': ID + 'item/' + n}}],
            'fallback': {'type': 'minecraft:model', 'model': ID + 'item/' + n + '_in_hand'}}


write('items/thunder_wedge', {'model': {'type': 'minecraft:condition', 'property': 'minecraft:has_component', 'component': ID + 'thrown_wedge', 'on_true': by_place('thunder_wedge_empty'), 'on_false': by_place('thunder_wedge')}})
