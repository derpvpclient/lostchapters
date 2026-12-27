"""Blockzustände, Modelle und Partikellisten des Wetter-Updates, die der Datengenerator nicht kennt.
Aufruf: python3 tools/weather-models.py"""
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


# ---------- Partikel ----------
for name, count in {'hail': 3, 'big_flake': 3, 'sand_gust': 3, 'snow_gust': 3, 'mist': 2, 'breath': 2}.items():
    write('particles/' + name, {'textures': [ID + '%s_%d' % (name, i) for i in range(count)]})
write('particles/ice_glint', {'textures': [ID + 'ice_glint']})

# ---------- Neuschnee ----------
SIDES = ('north', 'south', 'east', 'west')
variants = {}
for h in (1, 2, 3):
    for tracks in ('', '_tracks'):
        top = 2 * h
        faces = {s: {'uv': [0, 16 - top, 16, 16], 'texture': '#side', 'cullface': s} for s in SIDES}
        faces.update(down={'texture': '#side', 'cullface': 'down'}, up={'uv': [0, 0, 16, 16], 'texture': '#top'})
        write('models/block/fresh_snow%s_%d' % (tracks, h), {'parent': 'minecraft:block/thin_block',
              'textures': {'particle': ID + 'block/fresh_snow', 'side': ID + 'block/fresh_snow', 'top': ID + 'block/fresh_snow' + tracks},
              'elements': [{'from': [0, 0, 0], 'to': [16, top, 16], 'faces': faces}]})
    for t in range(3):
        m = {'model': ID + 'block/fresh_snow%s_%d' % ('_tracks' if t else '', h)}
        variants['layers=%d,tracks=%d' % (h, t)] = {**m, 'y': 90} if t == 2 else m
write('blockstates/fresh_snow', {'variants': variants})

# ---------- Pfütze ----------
for i in range(2):
    write('models/block/puddle_%d' % i, {'textures': {'particle': ID + 'block/puddle_%d' % i, 'water': ID + 'block/puddle_%d' % i}, 'ambientocclusion': False,
          'elements': [{'from': [0, 0.4, 0], 'to': [16, 0.4, 16], 'faces': {'up': {'uv': [0, 0, 16, 16], 'texture': '#water'}}}]})
write('blockstates/puddle', {'variants': {'': [{'model': ID + 'block/puddle_%d' % i, 'y': y} for i in range(2) for y in (0, 90, 180, 270)]}})

# ---------- Geweih an der Wand ----------
def cube(a, b, tex, r=None, faces=SIDES + ('up', 'down')):
    """Quader mit Flächen in natürlicher Pixelgröße."""
    s = [b[i] - a[i] for i in range(3)]
    size = {'north': (s[0], s[1]), 'south': (s[0], s[1]), 'east': (s[2], s[1]), 'west': (s[2], s[1]), 'up': (s[0], s[2]), 'down': (s[0], s[2])}
    e = {'from': a, 'to': b, 'faces': {f: {'uv': [0, 0, min(16, size[f][0]), min(16, size[f][1])], 'texture': tex} for f in faces}}
    if r:
        e['rotation'] = {'angle': r[1], 'axis': r[0], 'origin': r[2]}
    return e


horns = [cube([6, 2, 15], [10, 8, 16], '#board')]
for s in (-1, 1):
    x = lambda v, w: (8 + v, 8 + v + w) if s > 0 else (8 - v - w, 8 - v)
    def part(v, w, y0, y1, z0, z1, *r):
        a, b = x(v, w)
        return cube([a, y0, z0], [b, y1, z1], '#horn', *r)
    horns += [part(1, 2, 5, 7, 11, 15), part(2, 2, 6, 11, 10, 12, ('z', -22.5 * s, [8 + 3 * s, 6, 11])), part(4, 2, 10, 16, 10, 12), part(1, 1, 7, 11, 9.5, 10.5, ('x', -22.5, [8, 7, 10])),
              part(6, 1, 11, 15, 10.5, 11.5, ('z', -45 * s, [8 + 6 * s, 11, 11])), part(4.5, 1, 13, 17, 8, 9, ('x', -22.5, [8, 13, 9]))]
write('models/block/antlers', {'parent': 'minecraft:block/block', 'textures': {'particle': ID + 'block/antlers', 'horn': ID + 'block/antlers', 'board': ID + 'block/antlers_board'}, 'elements': horns})
write('blockstates/antlers', {'variants': {'facing=' + f: {'model': ID + 'block/antlers', 'y': y} if y else {'model': ID + 'block/antlers'} for f, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270))}})

# ---------- Wetterhahn: Stange und Kreuz, den Hahn zeichnet WindRenderers ----------
for age in ('', 'exposed_', 'weathered_', 'oxidized_'):
    name = age + 'weather_vane'
    write('models/block/' + name, {'parent': 'minecraft:block/block', 'textures': {'particle': ID + 'block/' + name, 'all': ID + 'block/' + name}, 'elements': [
        cube([6, 0, 6], [10, 1, 10], '#all'), cube([7.5, 1, 7.5], [8.5, 8, 8.5], '#all'),
        cube([2, 4, 7.5], [14, 5, 8.5], '#all'), cube([7.5, 4, 2], [8.5, 5, 14], '#all')]})
    for wax in ('', 'waxed_'):
        write('blockstates/' + wax + name, {'variants': {'': {'model': ID + 'block/' + name}}})

# ---------- Wetterglas ----------
OAK = 'minecraft:block/oak_planks'
glass = [cube([2, 0, 2], [14, 2, 14], '#wood'), cube([2, 14, 2], [14, 16, 14], '#wood')]
glass += [cube([x, 2, 10], [x + 1, 14, 11], '#wood') for x in (5, 10)] + [cube([6, y, 10], [10, y + 1, 11], '#wood') for y in (4, 7, 10)]
glass.append(cube([3, 2, 3], [13, 4, 13], '#water', faces=SIDES + ('up',)))
for side, a, b in (('north', [2, 2, 2.5], [14, 14, 2.5]), ('south', [2, 2, 13.5], [14, 14, 13.5]), ('west', [2.5, 2, 2], [2.5, 14, 14]), ('east', [13.5, 2, 2], [13.5, 14, 14])):
    back = {'north': 'south', 'south': 'north', 'west': 'east', 'east': 'west'}[side]
    glass.append({'from': a, 'to': b, 'faces': {f: {'uv': [0, 0, 12, 12], 'texture': '#glass'} for f in (side, back)}})
write('models/block/weather_glass', {'parent': 'minecraft:block/block', 'textures': {'particle': ID + 'block/weather_glass', 'wood': OAK, 'glass': ID + 'block/weather_glass', 'water': ID + 'block/weather_glass_water'}, 'elements': glass})
TURNS = (('north', 0), ('east', 90), ('south', 180), ('west', 270))
parts = [{'when': {'facing': f}, 'apply': {'model': ID + 'block/weather_glass', 'y': y}} for f, y in TURNS]
for step, y in enumerate((3, 5, 8, 10)):
    def frog(a, b, **uv):
        return {'from': [a[0], a[1] + y, a[2]], 'to': [b[0], b[1] + y, b[2]], 'faces': {f: {'uv': uv.get(f, [0, 0, 5, 5]), 'texture': '#frog'} for f in SIDES + ('up', 'down')}}
    side = {'east': [0, 5, 5, 8], 'west': [0, 5, 5, 8]}
    body = [frog([5.5, 0, 5], [10.5, 2, 10], north=[5, 1, 10, 3], south=[0, 5, 5, 7], **side), frog([5.5, 2, 5], [10.5, 3, 8], north=[5, 0, 10, 1], **side)]
    eye = {'north': [10, 0, 12, 2], 'east': [10, 0, 12, 2], 'west': [10, 0, 12, 2], 'south': [0, 0, 2, 2], 'up': [0, 0, 2, 2]}
    body += [frog([x, 2.5, 4.8], [x + 1.4, 3.9, 6.2], **eye) for x in (5.2, 9.4)]
    body += [frog([x, -.2, 3.6], [x + 1.2, .4, 5]) for x in (5, 9.8)] + [frog([x, 0, 7], [x + 1.4, 1.4, 10.4]) for x in (4.4, 10.2)]
    write('models/block/weather_glass_frog_%d' % step, {'textures': {'particle': ID + 'block/weather_glass_frog', 'frog': ID + 'block/weather_glass_frog'}, 'elements': body})
    parts += [{'when': {'facing': f, 'frog': 'true', 'step': str(step)}, 'apply': {'model': ID + 'block/weather_glass_frog_%d' % step, 'y': turn}} for f, turn in TURNS]
write('blockstates/weather_glass', {'multipart': parts})
item('weather_glass')

# ---------- Nabe der Windmühlenflügel ----------
hub = [cube([4, 4, 2], [12, 12, 4], '#hub'), cube([6, 6, 4], [10, 10, 16], '#hub')]
for f in hub[1]['faces']:
    hub[1]['faces'][f]['uv'] = [8, 8, 12, 12] if f in ('north', 'south') else [8, 0, 12, 12] if f in ('up', 'down') else [8, 0, 16, 4]
write('models/block/windmill_sails', {'parent': 'minecraft:block/block', 'textures': {'particle': OAK, 'hub': ID + 'block/windmill_hub'}, 'elements': hub})
write('blockstates/windmill_sails', {'variants': {'facing=' + f: {'model': ID + 'block/windmill_sails', 'y': y} for f, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270))}})


# ---------- Aufgespannter Regenschirm in der Hand (Textur 64x64, darum UV durch vier) ----------
def uv(x, y, w, h):
    return [x / 4, y / 4, (x + w) / 4, (y + h) / 4]


def tier(n, y, h, top, rim, under=None):
    """Dach mit n Pixeln Breite: Oberseite, vier Ränder (von innen auch sichtbar) und Unterseite."""
    a, b = 8 - n / 2, 8 + n / 2
    faces = {'up': {'uv': uv(*top, n, n), 'texture': '#cloth'}, 'down': {'uv': uv(*(under or top), n, n), 'texture': '#cloth'}}
    out = [{'from': [a, y + h - .1, a], 'to': [b, y + h, b], 'faces': faces}]
    size = 5 if n == 28 else h
    for f, g, p, q in (('north', 'south', [a, 0, a], [b, 0, a]), ('south', 'north', [a, 0, b], [b, 0, b]), ('west', 'east', [a, 0, a], [a, 0, b]), ('east', 'west', [b, 0, a], [b, 0, b])):
        p, q = [p[0], y + h - size, p[2]], [q[0], y + h, q[2]]
        out.append({'from': p, 'to': q, 'faces': {s: {'uv': uv(*rim, n, size), 'texture': '#cloth'} for s in (f, g)}})
    return out


stick = {f: {'uv': uv(58, 0, 2, 28), 'texture': '#cloth'} for f in SIDES}
umbrella = [{'from': [7.4, -5, 7.4], 'to': [8.6, 21, 8.6], 'faces': {**stick, 'down': {'uv': uv(60, 0, 1, 1), 'texture': '#cloth'}}},
            {'from': [7.4, -5, 8.6], 'to': [8.6, -3.8, 12], 'faces': {f: {'uv': uv(59, 0, 2, 4), 'texture': '#cloth'} for f in SIDES + ('up', 'down')}},
            {'from': [7, 27, 7], 'to': [9, 30, 9], 'faces': {f: {'uv': uv(58, 32, 2, 3), 'texture': '#cloth'} for f in SIDES + ('up',)}}]
umbrella += tier(28, 18, 3, (0, 0), (0, 28), (28, 28)) + tier(20, 21, 3, (28, 0), (28, 20)) + tier(10, 24, 3, (48, 0), (48, 10))
write('models/item/umbrella_in_hand', {'gui_light': 'front', 'textures': {'particle': '#cloth'}, 'elements': umbrella, 'display': {
    'thirdperson_righthand': {'rotation': [13, 0, 0], 'translation': [0, 6, 1], 'scale': [.9, .9, .9]},
    'thirdperson_lefthand': {'rotation': [13, 0, 0], 'translation': [0, 6, 1], 'scale': [.9, .9, .9]},
    'firstperson_righthand': {'rotation': [0, 0, -8], 'translation': [2, 6, 0], 'scale': [.8, .8, .8]},
    'firstperson_lefthand': {'rotation': [0, 0, -8], 'translation': [2, 6, 0], 'scale': [.8, .8, .8]}}})
for color in 'white orange magenta light_blue yellow lime pink gray light_gray cyan purple blue brown green red black'.split():
    write('models/item/%s_umbrella_in_hand' % color, {'parent': ID + 'item/umbrella_in_hand', 'textures': {'cloth': ID + 'item/umbrella/' + color}})
