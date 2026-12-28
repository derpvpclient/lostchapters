"""Blockzustände und Modelle des Heiße-Quellen-Updates, die der Datengenerator nicht kennt. Aufruf: python3 tools/springs-models.py"""
import json, os

A = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src', 'main', 'resources', 'assets', 'lostchapters')
ID = 'lostchapters:'
B = ID + 'block/'
COLOURS = ['white', 'orange', 'magenta', 'light_blue', 'yellow', 'lime', 'pink', 'gray', 'light_gray', 'cyan', 'purple', 'blue', 'brown', 'green', 'red', 'black']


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
        faces[f] = {'texture': sides, 'uv': [uv[0], uv[1], uv[0] + fw, uv[1] + h]}
    for f, t in (('up', up or sides), ('down', down or up or sides)):
        faces[f] = {'texture': t, 'uv': [tu, tv, tu + w, tv + d]}
    return {'from': list(a), 'to': list(b), 'faces': faces, **more}


# ---------- Papierlaternen: Papier zwischen zwei Bambusringen, oben offen. Angezündet leuchtet das Papier ----------
def shade(y, lit):
    glow = {'light_emission': 15} if lit else {}
    return [box([3, y, 3], [13, y + 1, 13], '#ring', uv=(0, 11), top_uv=(0, 0)),
            box([3, y + 1, 3], [13, y + 12, 13], '#paper', up='#inside', **glow),
            box([3, y + 12, 3], [13, y + 13, 13], '#ring', uv=(0, 11), top_uv=(0, 0))]


CORD = [{'from': [7, 14, 8], 'to': [9, 16, 8], 'faces': {f: {'texture': '#cord', 'uv': [0, 0, 2, 2]} for f in ('north', 'south')}},
        {'from': [8, 14, 7], 'to': [8, 16, 9], 'faces': {f: {'texture': '#cord', 'uv': [0, 0, 2, 2]} for f in ('west', 'east')}}]
for c in COLOURS:
    n = c + '_paper_lantern'
    variants = {}
    for lit in (False, True):
        t = n + ('_lit' if lit else '')
        tex = {'particle': B + n, 'paper': B + t, 'ring': B + 'paper_lantern_ring' + ('_lit' if lit else ''), 'inside': B + 'paper_lantern_ring', 'cord': B + 'paper_lantern_cord'}
        write('models/block/' + t, {'parent': 'minecraft:block/block', 'textures': tex, 'elements': shade(0, lit)})
        write('models/block/' + t + '_hanging', {'parent': 'minecraft:block/block', 'textures': tex, 'elements': shade(1, lit) + CORD})
        for hanging in (False, True):
            variants[f'hanging={str(hanging).lower()},lit={str(lit).lower()}'] = {'model': B + t + ('_hanging' if hanging else '')}
    write('blockstates/' + n, {'variants': variants})
    write('items/' + n, {'model': {'type': 'minecraft:model', 'model': B + n}})

# ---------- Steinlaterne ----------
write('models/block/stone_lantern', {'parent': 'minecraft:block/block', 'textures': {'particle': B + 'stone_lantern', 'stone': B + 'stone_lantern', 'light': B + 'stone_lantern_light', 'roof': B + 'stone_lantern_roof'}, 'elements': [
    box([3, 0, 3], [13, 2, 13], '#stone', uv=(3, 14), top_uv=(3, 3)),
    box([6, 2, 6], [10, 6, 10], '#stone', uv=(6, 10), top_uv=(6, 6)),
    box([4, 6, 4], [12, 7, 12], '#stone', uv=(4, 9), top_uv=(4, 4)),
    box([5, 7, 5], [11, 11, 11], '#light', up='#stone', top_uv=(5, 5), light_emission=15),
    box([1, 11, 1], [15, 13, 15], '#roof', uv=(1, 14), top_uv=(1, 1)),
    box([4, 13, 4], [12, 14, 12], '#roof', uv=(4, 13), top_uv=(4, 4)),
    box([7, 14, 7], [9, 16, 9], '#stone', uv=(7, 7), top_uv=(7, 7))]})
write('blockstates/stone_lantern', {'variants': {'': {'model': B + 'stone_lantern'}}})
write('items/stone_lantern', {'model': {'type': 'minecraft:model', 'model': B + 'stone_lantern'}})

# ---------- Unsichtbares: Wasser zeichnet das Spiel selbst ----------
write('models/block/hot_spring_water', {'textures': {'particle': 'minecraft:block/water_still'}})
write('blockstates/hot_spring_water', {'variants': {'': {'model': B + 'hot_spring_water'}}})
write('blockstates/lantern_glow', {'variants': {'': {'model': 'minecraft:block/air'}}})
write('particles/steam', {'textures': [ID + 'steam_%d' % i for i in range(3)]})
