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
