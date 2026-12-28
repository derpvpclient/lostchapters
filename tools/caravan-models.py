"""Blockzustände und Modelle des Karawanen-Updates, die der Datengenerator nicht kennt. Aufruf: python3 tools/caravan-models.py"""
import json, os

A = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src', 'main', 'resources', 'assets', 'lostchapters')
ID = 'lostchapters:'
B = ID + 'block/'
TURN = {'north': 0, 'east': 90, 'south': 180, 'west': 270}


def write(path, obj):
    f = os.path.join(A, path + '.json')
    os.makedirs(os.path.dirname(f), exist_ok=True)
    with open(f, 'w') as h:
        json.dump(obj, h, indent=2)
        h.write('\n')


def item(name, model):
    write('items/' + name, {'model': {'type': 'minecraft:model', 'model': model if ':' in model else ID + model}})


def box(a, b, tex, **more):
    """Quader, dessen Flächen ihre Textur in echter Größe zeigen."""
    faces = {}
    for f, uv in {'north': (16 - b[0], 16 - b[1], 16 - a[0], 16 - a[1]), 'south': (a[0], 16 - b[1], b[0], 16 - a[1]), 'west': (a[2], 16 - b[1], b[2], 16 - a[1]),
                  'east': (16 - b[2], 16 - b[1], 16 - a[2], 16 - a[1]), 'up': (a[0], a[2], b[0], b[2]), 'down': (a[0], 16 - b[2], b[0], 16 - a[2])}.items():
        t = tex.get(f, tex.get('all')) if isinstance(tex, dict) else tex
        if t:
            faces[f] = {'texture': t, 'uv': [max(0, min(16, v)) for v in uv]}
    return {'from': a, 'to': b, 'faces': faces, **more}


def model(name, textures, elements, **more):
    write('models/block/' + name, {'parent': 'minecraft:block/block', **more, 'textures': textures, 'elements': elements})


def ref(name, y=0, **more):
    return {'model': B + name, **({'y': y % 360} if y % 360 else {}), **more}


# Datteln
for age in range(3):
    write('models/block/date_cluster_%d' % age, {'parent': 'minecraft:block/cross', 'textures': {'cross': B + 'date_cluster_%d' % age}})
write('blockstates/date_cluster', {'variants': {'age=%d' % a: ref('date_cluster_%d' % a) for a in range(3)}})

# Verwehter Sand sieht aus wie jeder Sand.
write('blockstates/city_sand', {'variants': {'': [{'model': 'minecraft:block/sand', **({'y': r} if r else {})} for r in (0, 90, 180, 270)]}})
item('city_sand', 'minecraft:block/sand')

# Teppich
write('models/block/shaggy_carpet', {'parent': 'minecraft:block/carpet', 'textures': {'wool': B + 'shaggy_wool'}})
write('blockstates/shaggy_carpet', {'variants': {'': ref('shaggy_carpet')}})
item('shaggy_carpet', 'block/shaggy_carpet')

# Krug
J = {'up': '#t', 'down': '#t', 'all': '#s'}
model('clay_jar', {'particle': B + 'clay_jar', 's': B + 'clay_jar', 't': B + 'clay_jar_top'},
      [box([2, 1, 2], [14, 10, 14], J), box([3, 0, 3], [13, 1, 13], J), box([3, 10, 3], [13, 12, 13], J), box([5, 12, 5], [11, 14, 11], J), box([4, 14, 4], [12, 16, 12], J)])
write('blockstates/clay_jar', {'variants': {'': ref('clay_jar')}})
item('clay_jar', 'block/clay_jar')

# Kanalstein: gezeichnet mit offener Seite nach Norden, der Blockzustand dreht.
CT = {'particle': B + 'canal_tile', 't': B + 'canal_tile', 'f': B + 'turquoise_tiles', 's': 'minecraft:block/sandstone', 'b': 'minecraft:block/sandstone_bottom', 'w': B + 'canal_water'}
SIDES = {'north': ([4, 13, 0], [12, 16, 4]), 'south': ([4, 13, 12], [12, 16, 16]), 'west': ([0, 13, 4], [4, 16, 12]), 'east': ([12, 13, 4], [16, 16, 12])}
WALL = {'up': '#t', 'all': '#t'}
for shape, openings in {'straight': ('north', 'south'), 'corner': ('north', 'east'), 'end': ('north',), 'spring': ('north',)}.items():
    base = [box([0, 0, 0], [16, 13, 16], {'up': '#f', 'down': '#b', 'all': '#s'})]
    base += [box([x, 13, z], [x + 4, 16, z + 4], WALL) for x in (0, 12) for z in (0, 12)]
    base += [box(*SIDES[s], WALL) for s in SIDES if s not in openings]
    if shape == 'spring':
        base.append(box([6, 13, 6], [10, 16, 10], {'up': '#w', 'all': '#t'}))
    for filled in (False, True):
        a, b = [4 if 'west' not in openings else 0, 13, 4 if 'north' not in openings else 0], [12 if 'east' not in openings else 16, 15, 12 if 'south' not in openings else 16]
        water = [box([4, 13, a[2]], [12, 15, b[2]], {'up': '#w'})] + ([box([12, 13, 4], [16, 15, 12], {'up': '#w'})] if 'east' in openings else []) if filled else []
        model('canal_%s%s' % (shape, '_filled' if filled else ''), CT, base + water)
write('blockstates/canal_tile', {'variants': {'facing=%s,filled=%s,shape=%s' % (f, str(w).lower(), s): ref('canal_%s%s' % (s, '_filled' if w else ''), TURN[f])
                                              for f in TURN for w in (False, True) for s in ('straight', 'corner', 'end', 'spring')}})
item('canal_tile', 'block/canal_straight')

# Schleusenrad: hängt nach Norden schauend an der Wand im Süden.
rot = lambda angle: {'rotation': {'origin': [8, 8, 8], 'axis': 'z', 'angle': angle}}
WT = {'particle': B + 'sluice_wheel', 'w': B + 'sluice_wheel', 'h': B + 'sluice_hub', 'b': B + 'sluice_bolt', 'p': B + 'stripped_date_palm_log'}
rim = []
for a, b in (([5, 14, 11.5], [11, 16, 13.5]), ([5, 0, 11.5], [11, 2, 13.5]), ([0, 5, 11.5], [2, 11, 13.5]), ([14, 5, 11.5], [16, 11, 13.5])):
    rim += [box(a, b, '#w'), box(a, b, '#w', **rot(45))]
for lock in ('none', 'canal', 'crank'):
    for opened in (False, True):
        r = rot(45) if opened else {}
        spokes = [box([7, 2, 12], [9, 14, 13], '#p', **r), box([2, 7, 12], [14, 9, 13], '#p', **r)]
        axle = [box([6.5, 6.5, 13], [9.5, 9.5, 16], '#w')]
        # Ohne Kurbel zeigt die Nabe nur ein Loch, nach dem Kanalrätsel leuchtet sie golden.
        hub = [box([5, 5, 11], [11, 11, 13], {'north': '#h' if lock == 'crank' and not opened else '#b' if opened else '#w', 'all': '#w'})]
        if lock == 'crank' and opened:
            hub += [box([7, 7, 9.5], [9, 9, 11], '#w')]
        model('sluice_wheel_%s%s' % (lock, '_open' if opened else ''), WT, rim + spokes + axle + hub)
write('blockstates/sluice_wheel', {'variants': {'facing=%s,lock=%s,open=%s' % (f, l, str(o).lower()): ref('sluice_wheel_%s%s' % (l, '_open' if o else ''), TURN[f])
                                                for f in TURN for l in ('none', 'canal', 'crank') for o in (False, True)}})
item('sluice_wheel', 'block/sluice_wheel_none')

# Brunnen im Herzen der Stadt
for stage in range(4):
    glow = {'light_emission': 12} if stage == 3 else {}
    W = {'up': '#t', 'down': '#t', 'all': '#s'}
    e = [box([0, 0, 0], [16, 4, 16], W), box([1, 4, 1], [15, 6, 15], W)]
    for a, b in (([0, 6, 0], [16, 13, 3]), ([0, 6, 13], [16, 13, 16]), ([0, 6, 3], [3, 13, 13]), ([13, 6, 3], [16, 13, 13])):
        e.append(box(a, b, {'up': '#t', 'down': '#t', 'north': '#s', 'south': '#s', 'west': '#s', 'east': '#s'}))
    for x in (0, 13):
        for z in (0, 13):
            e.append(box([x, 13, z], [x + 3, 16, z + 3], '#g', **glow))
    top = (8, 9, 10.5, 12)[stage]
    e.append(box([3, 6, 3], [13, top, 13], {'up': '#w'}))
    model('city_well_%d' % stage, {'particle': B + 'city_well', 's': B + 'city_well', 't': B + 'city_well_top', 'g': B + 'sluice_bolt', 'w': 'minecraft:block/sand' if stage == 0 else B + 'canal_water'}, e)
write('blockstates/city_well', {'variants': {'stage=%d' % s: ref('city_well_%d' % s) for s in range(4)}})
item('city_well', 'block/city_well_3')

# Karawanenglocke: Holzgestell entlang x
G = {'up': '#t', 'down': '#t', 'all': '#b'}
frame = [box([0, 0, 6], [2, 16, 10], '#p'), box([14, 0, 6], [16, 16, 10], '#p'), box([2, 13.5, 6.5], [14, 15.5, 9.5], '#p'), box([0, 0, 3], [2, 2, 13], '#p'), box([14, 0, 3], [16, 2, 13], '#p')]
body = [box([7, 12, 7], [9, 13.5, 9], '#t'), box([5, 10, 5], [11, 12, 11], G), box([4.5, 5, 4.5], [11.5, 10, 11.5], G), box([4, 3, 4], [12, 5, 12], G), box([7, 1.5, 7], [9, 3, 9], '#p')]
bands = [{'from': [x, 4, z], 'to': [x + 6, 13.5, z], 'shade': False, 'faces': {f: {'uv': [u, 0, u + 6, 9.5], 'texture': '#r'} for f in ('north', 'south')}} for x, z, u in ((2, 6.4, 0), (8, 9.6, 8))]
BT = {'particle': B + 'caravan_bell', 'b': B + 'caravan_bell', 't': B + 'caravan_bell_top', 'p': B + 'stripped_date_palm_log', 'r': B + 'caravan_bell_ribbon'}
model('caravan_bell', BT, frame + body)
model('caravan_bell_active', BT, frame + body + bands)
write('blockstates/caravan_bell', {'variants': {'active=%s,axis=%s' % (str(a).lower(), x): ref('caravan_bell' + ('_active' if a else ''), 90 if x == 'z' else 0) for a in (False, True) for x in 'xz'}})
item('caravan_bell', 'block/caravan_bell')

# Felszeichnungen liegen als Malerei auf rotem Sandstein.
for sign in ('giant', 'left', 'right', 'city'):
    front = {'from': [0, 0, -.01], 'to': [16, 16, -.01], 'faces': {'north': {'uv': [0, 0, 16, 16], 'texture': '#sign', 'cullface': 'north'}}}
    model('petroglyph_' + sign, {'particle': 'minecraft:block/red_sandstone_top', 'stone': 'minecraft:block/red_sandstone_top', 'sign': B + 'petroglyph_' + sign}, [box([0, 0, 0], [16, 16, 16], '#stone'), front])
write('blockstates/petroglyph', {'variants': {'facing=%s,sign=%s' % (f, s): ref('petroglyph_' + s, TURN[f]) for f in TURN for s in ('giant', 'left', 'right', 'city')}})
item('petroglyph', 'block/petroglyph_giant')

# Sonnensegel: Tuch, dazu an jeder freien Seite ein kleiner Volant.
write('models/block/template_sun_sail', {'parent': 'minecraft:block/block', 'elements': [box([0, 13, 0], [16, 14, 16], {'up': '#cloth', 'down': '#cloth'})]})
fringe = {'from': [0, 10, .1], 'to': [16, 14, .1], 'shade': False, 'faces': {f: {'uv': [0, 0, 16, 4], 'texture': '#edge'} for f in ('north', 'south')}}
write('models/block/template_sun_sail_edge', {'elements': [fringe]})
for c in 'white orange magenta light_blue yellow lime pink gray light_gray cyan purple blue brown green red black'.split():
    n = c + '_sun_sail'
    write('models/block/' + n, {'parent': B + 'template_sun_sail', 'textures': {'particle': B + n, 'cloth': B + n}})
    write('models/block/%s_edge' % n, {'parent': B + 'template_sun_sail_edge', 'textures': {'particle': B + n, 'edge': B + n + '_edge'}})
    write('blockstates/' + n, {'multipart': [{'apply': ref(n)}] + [{'when': {s: 'false'}, 'apply': ref(n + '_edge', TURN[s])} for s in TURN]})
    write('models/item/' + n, {'parent': 'minecraft:block/block', 'textures': {'particle': B + n, 'cloth': B + n, 'edge': B + n + '_edge'},
                               'elements': [box([0, 13, 0], [16, 14, 16], {'up': '#cloth', 'down': '#cloth'}), fringe, {**fringe, 'from': [0, 10, 15.9], 'to': [16, 14, 15.9]},
                                            {'from': [.1, 10, 0], 'to': [.1, 14, 16], 'shade': False, 'faces': {f: {'uv': [0, 0, 16, 4], 'texture': '#edge'} for f in ('west', 'east')}},
                                            {'from': [15.9, 10, 0], 'to': [15.9, 14, 16], 'shade': False, 'faces': {f: {'uv': [0, 0, 16, 4], 'texture': '#edge'} for f in ('west', 'east')}}]})
    item(n, 'item/' + n)

# Straußenei
for h in range(3):
    model('ostrich_egg_%d' % h, {'particle': B + 'ostrich_egg_0', 'e': B + 'ostrich_egg_%d' % h},
          [box([5, 0, 5], [11, 1, 11], '#e'), box([3, 1, 3], [13, 8, 13], '#e'), box([4, 8, 4], [12, 11, 12], '#e'), box([6, 11, 6], [10, 12, 10], '#e')])
write('blockstates/ostrich_egg', {'variants': {'hatch=%d' % h: [ref('ostrich_egg_%d' % h, r) for r in (0, 90, 180, 270)] for h in range(3)}})
item('ostrich_egg', 'block/ostrich_egg_0')

# Stachelpeitsche
write('models/item/stinger_whip', {'parent': 'minecraft:item/handheld', 'textures': {'layer0': ID + 'item/stinger_whip'}})
item('stinger_whip', 'item/stinger_whip')
