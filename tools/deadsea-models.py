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

# ---------- Knochenharpune: im Inventar flach, in der Hand mit Ankerkopf; solange sie fliegt, bleibt nur der Schaft ----------
def cuboid(a, b, at, rot=None):
    u, v = at
    w, h, d = b[0] - a[0], b[1] - a[1], b[2] - a[2]
    uv = lambda x, y: [u, v, round(u + min(8, x / 2), 3), round(v + min(8, y / 2), 3)]
    e = {'from': a, 'to': b, 'faces': {f: {'uv': uv(*s), 'texture': '#0'} for f, s in
         {'north': (w, h), 'south': (w, h), 'east': (d, h), 'west': (d, h), 'up': (w, d), 'down': (w, d)}.items()}}
    if rot:
        e['rotation'] = rot
    return e


BONE, SHAFT, BAND, DARK = (0, 0), (8, 0), (0, 8), (8, 8)
shaft = [cuboid([7, -9, 7], [9, 11, 9], SHAFT), cuboid([6.4, 9, 6.4], [9.6, 12, 9.6], BAND), cuboid([6.5, -4, 6.5], [9.5, -3, 9.5], BAND),
         cuboid([5.5, -11, 7.25], [10.5, -9.5, 8.75], DARK), cuboid([5.5, -14.5, 7.25], [7, -11, 8.75], DARK), cuboid([9, -14.5, 7.25], [10.5, -11, 8.75], DARK), cuboid([5.5, -16, 7.25], [10.5, -14.5, 8.75], DARK)]
tilt = lambda x, y, a: {'origin': [x, y, 8], 'axis': 'z', 'angle': a}
head = [cuboid([6.75, 12, 6.75], [9.25, 21, 9.25], BONE), cuboid([7.25, 21, 7.25], [8.75, 24.5, 8.75], BONE),
        cuboid([3, 16.5, 7.2], [7, 18.5, 8.8], BONE), cuboid([9, 16.5, 7.2], [13, 18.5, 8.8], BONE),
        cuboid([2, 11, 7.2], [4, 17.5, 8.8], BONE, tilt(3, 17.5, -22.5)), cuboid([12, 11, 7.2], [14, 17.5, 8.8], BONE, tilt(13, 17.5, 22.5))]
hand = {'thirdperson_righthand': {'rotation': [0, -90, 10], 'translation': [0, 5, 0.5], 'scale': [0.75, 0.75, 0.75]}, 'firstperson_righthand': {'rotation': [0, -90, 14], 'translation': [0, 3.0, 1.2], 'scale': [0.5, 0.5, 0.5]}}
hand['thirdperson_lefthand'] = {**hand['thirdperson_righthand'], 'rotation': [0, 90, -10]}
hand['firstperson_lefthand'] = {**hand['firstperson_righthand'], 'rotation': [0, 90, -14]}
TX = {'0': ID + 'item/bone_harpoon_in_hand', 'particle': ID + 'item/bone_harpoon'}
write('models/item/bone_harpoon_in_hand', {'textures': TX, 'elements': shaft + head, 'display': hand})
write('models/item/bone_harpoon_empty_in_hand', {'textures': TX, 'elements': shaft, 'display': hand})
for n in ('bone_harpoon', 'bone_harpoon_empty'):
    write('models/item/' + n, {'parent': 'minecraft:item/generated', 'textures': {'layer0': ID + 'item/' + n}})


def by_place(n):
    return {'type': 'minecraft:select', 'property': 'minecraft:display_context', 'cases': [{'when': ['gui', 'ground', 'fixed', 'on_shelf'], 'model': {'type': 'minecraft:model', 'model': ID + 'item/' + n}}],
            'fallback': {'type': 'minecraft:model', 'model': ID + 'item/' + n + '_in_hand'}}


write('items/bone_harpoon', {'model': {'type': 'minecraft:condition', 'property': 'minecraft:has_component', 'component': ID + 'thrown_harpoon', 'on_true': by_place('bone_harpoon_empty'), 'on_false': by_place('bone_harpoon')}})
