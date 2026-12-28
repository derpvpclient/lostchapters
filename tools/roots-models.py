"""Blockzustände und Modelle des Wurzelhöhlen-Updates, die der Datengenerator nicht kennt. Aufruf: python3 tools/roots-models.py"""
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


def box(a, b, sides, up=None, down=None, uv=(0, 0), top_uv=None, **more):
    """Quader in echter Pixelgröße: uv ist die Ecke der Seitenflächen, top_uv die von Ober- und Unterseite."""
    w, h, d = (b[i] - a[i] for i in range(3))
    tu, tv = top_uv or uv
    faces = {}
    for f, fw in (('north', w), ('south', w), ('west', d), ('east', d)):
        if sides and fw and h:
            faces[f] = {'texture': sides, 'uv': [uv[0], uv[1], uv[0] + fw, uv[1] + h]}
    for f, t in (('up', up or sides), ('down', down or up or sides)):
        if w and d and t:
            faces[f] = {'texture': t, 'uv': [tu, tv, tu + w, tv + d], **({'cullface': 'down'} if f == 'down' and a[1] == 0 else {})}
    return {'from': list(a), 'to': list(b), 'faces': faces, **more}


def cross(texture, y0, y1, half, uv):
    """Zwei gekreuzte Ebenen, von allen Seiten sichtbar."""
    face = {'texture': texture, 'uv': uv}
    turn = {'origin': [8, 8, 8], 'axis': 'y', 'angle': 45}
    return [{'from': [8 - half, y0, 8], 'to': [8 + half, y1, 8], 'rotation': turn, 'shade_direction_override': 'up', 'faces': {'north': face, 'south': face}},
            {'from': [8, y0, 8 - half], 'to': [8, y1, 8 + half], 'rotation': turn, 'shade_direction_override': 'up', 'faces': {'west': face, 'east': face}}]


def flat(name, texture=None):
    write('models/item/' + name, {'parent': 'minecraft:item/generated', 'textures': {'layer0': ID + (texture or 'item/' + name)}})
    write('items/' + name, {'model': {'type': 'minecraft:model', 'model': ID + 'item/' + name}})


# ---------- Leuchtende Wurzel: wie ein Stamm, die Risse leuchten auch im Dunkeln ----------
tex = {'side': B + 'glowing_root', 'end': B + 'glowing_root_top', 'particle': B + 'glowing_root'}
write('models/block/glowing_root', {'parent': 'minecraft:block/cube_column', 'textures': tex})
write('models/block/glowing_root_horizontal', {'parent': 'minecraft:block/cube_column_horizontal', 'textures': tex})
write('blockstates/glowing_root', {'variants': {'axis=y': {'model': B + 'glowing_root'}, 'axis=x': {'model': B + 'glowing_root_horizontal', 'x': 90, 'y': 90}, 'axis=z': {'model': B + 'glowing_root_horizontal', 'x': 90}}})
write('items/glowing_root', {'model': {'type': 'minecraft:model', 'model': B + 'glowing_root'}})

# ---------- Wurzelstrang ----------
for name in ('root_strand', 'root_strand_tip'):
    write('models/block/' + name, {'parent': 'minecraft:block/cross', 'textures': {'cross': B + name}})
write('blockstates/root_strand', {'variants': {'tip=false': {'model': B + 'root_strand'}, 'tip=true': {'model': B + 'root_strand_tip'}}})
flat('root_strand')

# ---------- Leuchtknolle: sitzt mit runzliger Haut auf, der Bauch leuchtet. Größe je Alter ----------
def bulb(x, z, w, h, base=0):
    a, b = x - w / 2, z - w / 2
    parts = [box([a + 1, base, b + 1], [a + w - 1, base + 1, b + w - 1], '#skin'),
             box([a, base + 1, b], [a + w, base + h - 1, b + w], '#tuber', uv=(0, 10 - h), top_uv=(8, 8), light_emission=10)]
    return parts + [box([a + 1, base + h - 1, b + 1], [a + w - 1, base + h, b + w - 1], '#tuber', uv=(1, 0), top_uv=(0, 8), light_emission=13)]


STAGES = [bulb(8, 8, 4, 5), bulb(8, 8, 6, 7), bulb(7, 8, 8, 9) + bulb(12.5, 11.5, 3, 5) + bulb(11.5, 4, 4, 4)]
for age, parts in enumerate(STAGES):
    write('models/block/glow_tuber_%d' % age, {'parent': 'minecraft:block/block', 'textures': {'particle': B + 'glow_tuber', 'tuber': B + 'glow_tuber', 'skin': B + 'glow_tuber_skin', 'roots': B + 'glow_tuber_roots'},
                                               'elements': parts + cross('#roots', 0, 2, (4, 6, 8)[age], [8 - (4, 6, 8)[age], 0, 8 + (4, 6, 8)[age], 2])})
SIDE = {'up': {}, 'down': {'x': 180}, 'north': {'x': 90}, 'south': {'x': 90, 'y': 180}, 'west': {'x': 90, 'y': 270}, 'east': {'x': 90, 'y': 90}}
write('blockstates/glow_tuber', {'variants': {f'age={age},facing={side}': {'model': B + 'glow_tuber_%d' % age, **turn} for age in range(3) for side, turn in SIDE.items()}})
flat('glow_tuber')

# ---------- Maulwurfshügel: drei Lagen lockere Erde und ein paar herabgerollte Klumpen ----------
write('models/block/molehill', {'parent': 'minecraft:block/block', 'textures': {'particle': B + 'molehill', 'soil': B + 'molehill'}, 'elements': [
    box([1, 0, 1], [15, 3, 15], '#soil', uv=(1, 13), top_uv=(1, 1)), box([2, 3, 3], [12, 6, 13], '#soil', uv=(3, 10), top_uv=(3, 3)), box([5, 6, 5], [10, 7, 10], '#soil', uv=(5, 9), top_uv=(5, 6)),
    box([0, 0, 4], [1, 2, 8], '#soil', uv=(0, 14)), box([9, 0, 15], [13, 2, 16], '#soil', uv=(9, 14)), box([12, 3, 5], [14, 5, 9], '#soil', uv=(4, 4)), box([4, 3, 1.5], [8, 4, 3], '#soil', uv=(4, 4))]})
write('blockstates/molehill', {'variants': {'': [{'model': B + 'molehill', **({'y': y} if y else {})} for y in (0, 90, 180, 270)]}})
flat('molehill')


# ---------- Glutkäferglas: der Käfer sitzt innen, sein Hinterleib leuchtet ----------
def jar(y):
    glass = box([4, y, 4], [12, y + 9, 12], '#glass')
    if y:
        glass['faces']['down'].pop('cullface', None)
    return [glass, box([5, y + 9, 5], [11, y + 11, 11], '#glass', uv=(9, 0)),
            box([6.5, y + 1.5, 5.5], [9.5, y + 3.5, 8], '#beetle', light_emission=6), box([6, y + 1, 8], [10, y + 5, 11], '#beetle', uv=(4, 0), light_emission=15)]


tex = {'particle': B + 'ember_beetle_jar', 'glass': B + 'ember_beetle_jar', 'beetle': B + 'ember_beetle_jar_beetle', 'cord': B + 'root_strand'}
write('models/block/ember_beetle_jar', {'parent': 'minecraft:block/block', 'textures': tex, 'elements': jar(0)})
write('models/block/ember_beetle_jar_hanging', {'parent': 'minecraft:block/block', 'textures': tex, 'elements': jar(2) + cross('#cord', 13, 16, 3, [5, 5, 11, 8])})
write('blockstates/ember_beetle_jar', {'variants': {'hanging=false': {'model': B + 'ember_beetle_jar'}, 'hanging=true': {'model': B + 'ember_beetle_jar_hanging'}}})
flat('ember_beetle_jar')
