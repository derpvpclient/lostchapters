"""Blockzustände und Modelle des Biberfluss-Updates, die der Datengenerator nicht kennt. Aufruf: python3 tools/beaver-models.py"""
import json, os

A = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src', 'main', 'resources', 'assets', 'lostchapters')
ID = 'lostchapters:'
B = ID + 'block/'
MC = 'minecraft:block/'


def write(path, obj):
    f = os.path.join(A, path + '.json')
    os.makedirs(os.path.dirname(f), exist_ok=True)
    with open(f, 'w') as h:
        json.dump(obj, h, indent=2)
        h.write('\n')


def item(name, model):
    write('items/' + name, {'model': {'type': 'minecraft:model', 'model': ID + model}})


def box(a, b, tex, **more):
    """Quader, dessen Flächen ihre Textur in echter Größe zeigen."""
    faces = {}
    for f, uv in {'north': (16 - b[0], 16 - b[1], 16 - a[0], 16 - a[1]), 'south': (a[0], 16 - b[1], b[0], 16 - a[1]), 'west': (a[2], 16 - b[1], b[2], 16 - a[1]),
                  'east': (16 - b[2], 16 - b[1], 16 - a[2], 16 - a[1]), 'up': (a[0], a[2], b[0], b[2]), 'down': (a[0], 16 - b[2], b[0], 16 - a[2])}.items():
        t = tex.get(f, tex.get('all'))
        if t:
            faces[f] = {'texture': t, 'uv': list(uv), **({'cullface': f} if f in ('up', 'down') and (b[1] if f == 'up' else 16 - a[1]) == 16 else {})}
    return {'from': a, 'to': b, 'faces': faces, **more}


# ---------- Angenagte Stämme: Sanduhr, außen Rinde, innen helles Holz ----------
BARK, CUT = {'all': '#side', 'up': '#cut', 'down': '#cut'}, {'all': '#cut'}
shape = [box([0, 0, 0], [16, 4, 16], {**BARK, 'down': '#end'}), box([2, 4, 2], [14, 6, 14], CUT), box([4, 6, 4], [12, 10, 12], CUT), box([2, 10, 2], [14, 12, 14], CUT), box([0, 12, 0], [16, 16, 16], {**BARK, 'up': '#end'})]
write('models/block/template_gnawed_log', {'parent': 'minecraft:block/block', 'elements': shape})
for wood in ('oak', 'birch', 'spruce', 'alder'):
    name, ns = f'gnawed_{wood}_log', B if wood == 'alder' else MC
    write('models/block/' + name, {'parent': B + 'template_gnawed_log', 'textures': {'particle': B + name, 'side': f'{ns}{wood}_log', 'end': f'{ns}{wood}_log_top', 'cut': B + name}})
    write('blockstates/' + name, {'variants': {'': {'model': B + name}}})
    item(name, 'block/' + name)

# ---------- Schilf ----------
for half in ('bottom', 'top'):
    write('models/block/reeds_' + half, {'parent': 'minecraft:block/cross', 'textures': {'cross': B + 'reeds_' + half}})
write('blockstates/reeds', {'variants': {'half=lower': {'model': B + 'reeds_bottom'}, 'half=upper': {'model': B + 'reeds_top'}}})
write('models/item/reeds', {'parent': 'minecraft:item/generated', 'textures': {'layer0': ID + 'item/reeds'}})
item('reeds', 'item/reeds')


# ---------- Muschelbank: spitze Schalen, die schräg im Grund stecken ----------
def mussel(x, z, h, turn, u):
    a, b = [x, -0.5, z], [x + 4, h, z + 2.5]
    side = lambda w: {'texture': '#shell', 'uv': [u, 0, u + w, h]}
    faces = {'north': side(4), 'south': side(4), 'west': side(2.5), 'east': side(2.5), 'up': {'texture': '#shell', 'uv': [u, 0, u + 4, 2.5]}}
    return {'from': a, 'to': b, 'rotation': {'origin': [x + 2, 0, z + 1.25], 'axis': 'y', 'angle': turn}, 'faces': faces}


SPOTS = [(6, 7, 4.5, 22.5, 0), (2, 3, 4, -45, 6), (10, 10, 5, -22.5, 1), (10, 3, 3.5, 45, 7)]
for n in range(1, 5):
    write('models/block/mussel_bed_%d' % n, {'parent': 'minecraft:block/block', 'textures': {'particle': B + 'mussel_bed', 'shell': B + 'mussel_bed'}, 'elements': [mussel(*s) for s in SPOTS[:n]]})
write('blockstates/mussel_bed', {'variants': {'mussels=%d' % n: [{'model': B + 'mussel_bed_%d' % n, **({'y': r} if r else {})} for r in (0, 90, 180, 270)] for n in range(1, 5)}})

# ---------- Wasser ----------
for name in ('rapids', 'rapids_diagonal', 'rapids_calm', 'rapids_diagonal_calm'):
    write('models/block/' + name, {'ambientocclusion': False, 'textures': {'particle': MC + 'water_still', 'foam': B + name},
                                   'elements': [{'from': [0, 14.5, 0], 'to': [16, 14.5, 16], 'shade': False, 'faces': {'up': {'uv': [0, 0, 16, 16], 'texture': '#foam'}}}]})
# FLOW 0 zeigt nach Süden, dann im Uhrzeigersinn in Achteln.
# Dichter und dünner Schaum im Wechsel, damit sich nichts sichtbar wiederholt.
write('blockstates/rapids', {'variants': {'flow=%d' % f: [{'model': B + ('rapids_diagonal' if f % 2 else 'rapids') + kind, **({'y': f // 2 * 90} if f // 2 else {}), 'weight': w} for kind, w in (('', 2), ('_calm', 3))] for f in range(8)}})
write('models/block/pond_water', {'textures': {'particle': MC + 'water_still'}})
write('blockstates/pond_water', {'variants': {'': {'model': B + 'pond_water'}}})
