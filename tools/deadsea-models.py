"""Blockzustände und Modelle des Nether-Updates, die der Datengenerator nicht kennt (Salzlampe, Salzspur, Ammonitenhaus,
versteinertes Herz, Harpune). Aufruf: python3 tools/deadsea-models.py"""
import json, os

A = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src', 'main', 'resources', 'assets', 'lostchapters')
ID = 'lostchapters:'


def write(path, obj):
    f = os.path.join(A, path + '.json')
    os.makedirs(os.path.dirname(f), exist_ok=True)
    with open(f, 'w') as h:
        json.dump(obj, h, indent=2)
        h.write('\n')


def item(name, model):
    write('items/' + name, {'model': {'type': 'minecraft:model', 'model': ID + model}})


def box(a, b, tex, uv=None, rot=None, **more):
    """Quader, dessen Flächen ihre Textur in echter Größe zeigen."""
    faces = {}
    for f, (u0, v0, u1, v1) in {'north': (16 - b[0], 16 - b[1], 16 - a[0], 16 - a[1]), 'south': (a[0], 16 - b[1], b[0], 16 - a[1]), 'west': (a[2], 16 - b[1], b[2], 16 - a[1]),
                                'east': (16 - b[2], 16 - b[1], 16 - a[2], 16 - a[1]), 'up': (a[0], a[2], b[0], b[2]), 'down': (a[0], 16 - b[2], b[0], 16 - a[2])}.items():
        t = tex.get(f, tex.get('all')) if isinstance(tex, dict) else tex
        if t:
            faces[f] = {'texture': t, 'uv': [max(0, min(16, c)) for c in (uv or (u0, v0, u1, v1))]}
    e = {'from': a, 'to': b, 'faces': faces, **more}
    if rot:
        e['rotation'] = {'origin': rot[0], 'axis': rot[1], 'angle': rot[2]}
    return e


# Salzlampe: grob behauener Kristall auf einem Holzfuß
write('models/block/salt_lamp', {'parent': 'minecraft:block/block', 'textures': {'particle': ID + 'block/salt_lamp', 'k': ID + 'block/salt_lamp', 'f': ID + 'block/salt_lamp_foot'}, 'elements': [
    box([4, 0, 4], [12, 2, 12], '#f'), box([3, 2, 3], [13, 8, 13], '#k', light_emission=12), box([4, 8, 4], [12, 11, 11], '#k', light_emission=12),
    box([6, 11, 5], [10, 13, 9], '#k', light_emission=12)]})
write('blockstates/salt_lamp', {'variants': {'': {'model': ID + 'block/salt_lamp'}}})
item('salt_lamp', 'block/salt_lamp')

# Salzspur: Häufchen in der Mitte, dazu ein Streifen zu jedem Nachbarn, mit jeder Abnutzung dünner
parts = []
for worn in range(4):
    for part in ('dot', 'line'):
        n = 'salt_trail_%s_%d' % (part, worn)
        write('models/block/' + n, {'ambientocclusion': False, 'textures': {'particle': ID + 'block/salt_block', 't': ID + 'block/' + n}, 'elements': [
            {'from': [0, 0.25, 0], 'to': [16, 0.25, 16], 'shade': False, 'faces': {f: {'texture': '#t', 'uv': [0, 0, 16, 16] if f == 'up' else [0, 16, 16, 0]} for f in ('up', 'down')}}]})
    parts.append({'when': {'worn': str(worn)}, 'apply': {'model': ID + 'block/salt_trail_dot_%d' % worn}})
    for y, d in enumerate(('north', 'east', 'south', 'west')):
        a = {'model': ID + 'block/salt_trail_line_%d' % worn}
        if y:
            a['y'] = 90 * y
        parts.append({'when': {'AND': [{'worn': str(worn)}, {d: 'true'}]}, 'apply': a})
write('blockstates/salt_trail', {'multipart': parts})

# Ammonitenhaus: runde Scheibe mit gestuftem Rand
side = {'north': '#s', 'south': '#s', 'all': '#r'}
write('models/block/ammonite_shell', {'parent': 'minecraft:block/block', 'textures': {'particle': ID + 'block/ammonite_shell', 's': ID + 'block/ammonite_shell', 'r': ID + 'block/ammonite_shell_rim'}, 'elements': [
    box([4, 0, 5], [12, 14, 11], '#r'), box([1, 3, 5.02], [15, 11, 10.98], '#r'), box([2, 1, 5.01], [14, 13, 10.99], '#r'),
    {'from': [0, -1, 4.6], 'to': [16, 15, 4.6], 'faces': {'north': {'texture': '#s', 'uv': [0, 0, 16, 16]}}},
    {'from': [0, -1, 11.4], 'to': [16, 15, 11.4], 'faces': {'south': {'texture': '#s', 'uv': [0, 0, 16, 16]}}},
    box([5, 4, 4], [11, 10, 12], {'north': '#s', 'south': '#s', 'all': '#r'})]})
write('blockstates/ammonite_shell', {'variants': {'facing=' + f: {'model': ID + 'block/ammonite_shell', **({'y': 90 * i} if i else {})} for i, f in enumerate(('north', 'east', 'south', 'west'))}})
item('ammonite_shell', 'block/ammonite_shell')

# Versteinertes Herz
for s in ('', '_beating'):
    write('models/block/petrified_heart' + s, {'parent': 'minecraft:block/cube_column', 'textures': {'side': ID + 'block/petrified_heart' + s, 'end': ID + 'block/petrified_heart_top' + s}})
write('blockstates/petrified_heart', {'variants': {'beating=false': {'model': ID + 'block/petrified_heart'}, 'beating=true': {'model': ID + 'block/petrified_heart_beating'}}})
item('petrified_heart', 'block/petrified_heart')

# Lauge
write('models/block/brine', {'textures': {'particle': ID + 'block/brine_still'}})
write('blockstates/brine', {'variants': {'': {'model': ID + 'block/brine'}}})
print('Modelle des Nether-Updates geschrieben')
