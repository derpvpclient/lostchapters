"""Blockzustände und Modelle des Seidenwalds, die der Datengenerator nicht kennt. Aufruf: python3 tools/silkwood-models.py"""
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


def item(name, model):
    write('items/' + name, {'model': {'type': 'minecraft:model', 'model': ID + model}})


def flat(name, texture):
    write('models/item/' + name, {'parent': 'minecraft:item/generated', 'textures': {'layer0': ID + texture}})
    item(name, 'item/' + name)


def box(a, b, tex, **more):
    """Quader, dessen Flächen ihre Textur in echter Größe zeigen."""
    faces = {}
    for f, uv in {'north': (16 - b[0], 16 - b[1], 16 - a[0], 16 - a[1]), 'south': (a[0], 16 - b[1], b[0], 16 - a[1]), 'west': (a[2], 16 - b[1], b[2], 16 - a[1]),
                  'east': (16 - b[2], 16 - b[1], 16 - a[2], 16 - a[1]), 'up': (a[0], a[2], b[0], b[2]), 'down': (a[0], 16 - b[2], b[0], 16 - a[2])}.items():
        t = tex.get(f, tex.get('all')) if isinstance(tex, dict) else tex
        if t:
            faces[f] = {'texture': t, 'uv': list(uv)}
    return {'from': a, 'to': b, 'faces': faces, **more}


def cross(name, texture, glow=0):
    plane = lambda axis: {'from': [0.8, 0, 8] if axis else [8, 0, 0.8], 'to': [15.2, 16, 8] if axis else [8, 16, 15.2], 'shade': False, **({'light_emission': glow} if glow else {}),
                          'rotation': {'origin': [8, 8, 8], 'axis': 'y', 'angle': 45, 'rescale': True},
                          'faces': {f: {'uv': [0, 0, 16, 16], 'texture': '#cross'} for f in (('north', 'south') if axis else ('west', 'east'))}}
    write('models/block/' + name, {'ambientocclusion': False, 'textures': {'particle': B + texture, 'cross': B + texture}, 'elements': [plane(1), plane(0)]} if glow
          else {'parent': 'minecraft:block/cross', 'textures': {'cross': B + texture}})


# Mondrasen: Halme oben, darunter Endstein; vier Drehungen gegen Muster.
write('models/block/moon_turf', {'parent': 'minecraft:block/cube_bottom_top', 'textures': {'top': B + 'moon_turf', 'side': B + 'moon_turf_side', 'bottom': 'minecraft:block/end_stone'}})
write('blockstates/moon_turf', {'variants': {'': [{'model': B + 'moon_turf', **({'y': r} if r else {})} for r in (0, 90, 180, 270)]}})
item('moon_turf', 'block/moon_turf')

# Pflanzen
cross('moon_grass', 'moon_grass')
write('blockstates/moon_grass', {'variants': {'': {'model': B + 'moon_grass'}}})
flat('moon_grass', 'block/moon_grass')
cross('moonbloom', 'moonbloom')
cross('moonbloom_lit', 'moonbloom_lit', 11)
write('blockstates/moonbloom', {'variants': {'lit=false': {'model': B + 'moonbloom'}, 'lit=true': {'model': B + 'moonbloom_lit'}}})
flat('moonbloom', 'block/moonbloom')
write('models/block/potted_moonbloom', {'parent': 'minecraft:block/flower_pot_cross', 'textures': {'plant': B + 'moonbloom'}})
write('blockstates/potted_moonbloom', {'variants': {'': {'model': B + 'potted_moonbloom'}}})

# Seidenfäden
cross('silk_strands', 'silk_strands')
cross('silk_strands_tip', 'silk_strands_tip')
write('blockstates/silk_strands', {'variants': {'tip=false': {'model': B + 'silk_strands'}, 'tip=true': {'model': B + 'silk_strands_tip'}}})
flat('silk_strands', 'item/silk_strands')

# Kokon: zwei Seidenkappen, dazwischen leuchtet der Leib.
caps = {'up': '#e', 'down': '#e', 'all': '#s'}
write('models/block/silk_cocoon', {'parent': 'minecraft:block/block', 'textures': {'particle': B + 'silk_block', 's': B + 'silk_cocoon', 'e': B + 'silk_cocoon_end'}, 'elements': [
    box([7, 13, 7], [9, 16, 9], caps), box([4, 10, 4], [12, 13, 12], caps), box([5, 3, 5], [11, 10, 11], caps, light_emission=13), box([4, 1, 4], [12, 3, 12], caps)]})
write('blockstates/silk_cocoon', {'variants': {'': {'model': B + 'silk_cocoon'}}})
flat('silk_cocoon', 'item/silk_cocoon')

# Seidenseil: Knoten oben, das Ende franst aus.
TX = {'particle': B + 'silk_rope', 'r': B + 'silk_rope', 't': B + 'silk_rope_tip'}
long, short, knot = box([7, 0, 7], [9, 16, 9], '#r'), box([7, 9, 7], [9, 16, 9], '#r'), [box([5, 11, 5], [11, 15, 11], '#r'), box([6, 15, 6], [10, 16, 10], '#r')]
tip = [{'from': [0, 0, 8], 'to': [16, 9, 8], 'faces': {f: {'uv': [0, 0, 16, 9], 'texture': '#t'} for f in ('north', 'south')}},
       {'from': [8, 0, 0], 'to': [8, 9, 16], 'faces': {f: {'uv': [0, 0, 16, 9], 'texture': '#t'} for f in ('west', 'east')}}]
rope = {'silk_rope': [long], 'silk_rope_end': [short, *tip], 'silk_rope_knot': [long, *knot], 'silk_rope_knot_end': [short, *tip, *knot]}
for n, e in rope.items():
    write('models/block/' + n, {'parent': 'minecraft:block/block', 'ambientocclusion': False, 'textures': TX, 'elements': e})
write('blockstates/silk_rope', {'variants': {'knot=%s,tip=%s' % (k, t): {'model': B + 'silk_rope' + ('_knot' if k == 'true' else '') + ('_end' if t == 'true' else '')} for k in ('true', 'false') for t in ('true', 'false')}})
flat('silk_rope', 'item/silk_rope')

# Käferkugel: Würfel mit abgesetzten Rundungen
write('models/block/beetle_ball', {'parent': 'minecraft:block/block', 'textures': {'particle': B + 'beetle_ball', 'b': B + 'beetle_ball'}, 'elements': [
    box([1, 2, 2], [15, 12, 14], '#b'), box([2, 2, 1], [14, 12, 15], '#b'), box([2, 0, 2], [14, 14, 14], '#b')]})
write('blockstates/beetle_ball', {'variants': {'': [{'model': B + 'beetle_ball', **({'y': r} if r else {})} for r in (0, 90, 180, 270)]}})
item('beetle_ball', 'block/beetle_ball')
print('Modelle des Seidenwalds geschrieben')
