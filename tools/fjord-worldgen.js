// Weltgenerierung und Daten des Fjord-Updates (Gelände, Biom, Bootshäuser, Trollhöhlen, Beute, Errungenschaften).
// Läuft am Ende von tools/worldgen.js, geht aber auch allein.
const fs = require('fs');
const path = require('path');
const ROOT = path.join(__dirname, '..', 'src', 'main', 'resources', 'data');
const VANILLA = path.join(__dirname, '..', '..', 'vanilla', 'data', 'minecraft', 'worldgen');
const NS = 'lostchapters';
const id = p => `${NS}:${p}`;
const M = p => `minecraft:${p}`;
const read = f => JSON.parse(fs.readFileSync(f, 'utf8'));
function write(ns, file, obj) {
  const f = path.join(ROOT, ns, file + '.json');
  fs.mkdirSync(path.dirname(f), { recursive: true });
  fs.writeFileSync(f, JSON.stringify(obj, null, 2) + '\n');
}
function addToTag(ns, file, values) {
  const f = path.join(ROOT, ns, 'tags', file + '.json');
  const old = fs.existsSync(f) ? read(f).values : [];
  write(ns, 'tags/' + file, { ...(ns === 'minecraft' ? { replace: false } : {}), values: [...old.filter(v => !values.includes(v)), ...values] });
}
const FJORD = id('fjord');

// ---------- Geländeform (Java: fjord/world/FjordTerrain): legt sich außen um die des Beta-Landes ----------
const CLIMATE = ['temperature', 'continents', 'erosion', 'ridges'].map(n => M('overworld/' + n));
const wrap = (inner, extra) => inner.type === id('fjord_terrain') ? inner : { type: id('fjord_terrain'), climate: CLIMATE, ...extra, input: inner };
const df = n => read(path.join(ROOT, 'minecraft/worldgen/density_function/overworld', n + '.json'));
const cheese = df('sloped_cheese');
write('minecraft', 'worldgen/density_function/overworld/sloped_cheese', { ...cheese, input: wrap(cheese.input, {}) });
write('minecraft', 'worldgen/density_function/overworld/preliminary_surface_level', wrap(df('preliminary_surface_level'), { surface: true }));

// ---------- Oberfläche und Bewuchs ----------
const simple = (name, placement) => {
  write(NS, 'worldgen/feature/' + name, { type: id(name) });
  write(NS, 'worldgen/placed_feature/' + name, { feature: id(name), placement });
};
simple('fjord_rock', []);
const height = (map, count) => [...(count ? [{ type: M('count'), count }] : []), { type: M('in_square') }, { type: M('heightmap'), heightmap: map }, { type: M('biome') }];
const weighted = (...list) => ({ type: M('weighted_list'), distribution: list.map(([data, weight]) => ({ data, weight })) });
write(NS, 'worldgen/placed_feature/fjord_trees', { feature: M('trees_taiga'), placement: [
  { type: M('count'), count: weighted([1, 4], [3, 5], [5, 1]) }, { type: M('in_square') }, { type: M('surface_water_depth_filter'), max_water_depth: 0 }, { type: M('heightmap'), heightmap: 'OCEAN_FLOOR' }, { type: M('biome') }] });
write(NS, 'worldgen/placed_feature/fjord_birches', { feature: M('birch_tall'), placement: [{ type: M('rarity_filter'), chance: 2 },
  { type: M('in_square') }, { type: M('surface_water_depth_filter'), max_water_depth: 0 }, { type: M('heightmap'), heightmap: 'OCEAN_FLOOR' }, { type: M('biome') }] });
// Wasserfälle stürzen aus den Wänden.
write(NS, 'worldgen/placed_feature/fjord_waterfalls', { feature: M('spring_water'), placement: [{ type: M('count'), count: 40 }, { type: M('in_square') },
  { type: M('height_range'), height: { type: M('uniform'), min_inclusive: { absolute: 78 }, max_inclusive: { absolute: 135 } } }, { type: M('biome') }] });

// ---------- Biom ----------
const group = (type, lo, hi, weight) => ({ type, count: lo === hi ? lo : { type: M('uniform'), min_inclusive: lo, max_inclusive: hi }, weight });
const b = read(path.join(VANILLA, 'biome/taiga.json'));
const spawns = b.attributes['minecraft:gameplay/natural_mob_spawns'].argument.spawns_by_category;
spawns.creature = [group(M('sheep'), 2, 4, 6), group(M('rabbit'), 2, 3, 4), group(M('fox'), 1, 2, 3)];
spawns.water_ambient = [group(M('cod'), 3, 6, 10), group(M('salmon'), 2, 5, 15)];
b.attributes['minecraft:visual/sky_color'] = '#84adf5';
b.attributes['minecraft:visual/fog_color'] = '#c3d6ec';
b.attributes['minecraft:visual/water_fog_color'] = '#0b2a45';
b.effects = { ...b.effects, water_color: '#2a64a8', grass_color: '#6fae58', foliage_color: '#5a9a55' };
b.features[0] = [id('fjord_rock')];
// Erde, Granit und Sand sähen in den blanken Wänden wie Flicken aus.
const PATCHES = ['ore_dirt', 'ore_granite_upper', 'ore_diorite_upper', 'disk_sand', 'disk_clay'].map(M);
b.features[6] = b.features[6].filter(f => !PATCHES.includes(f));
b.features[8] = [...b.features[8], id('fjord_waterfalls')];
b.features[9] = [M('glow_lichen'), M('patch_large_fern'), id('fjord_trees'), id('fjord_birches'), M('flower_default'), M('patch_grass_taiga_2'), M('brown_mushroom_taiga'), M('red_mushroom_taiga'), M('patch_berry_common'), M('seagrass_cold'), M('kelp_cold')];
// Kühl, aber eisfrei: Schnee liegt erst hoch oben auf den Wänden.
b.temperature = 0.195;
b.downfall = 0.8;
b.attributes = Object.fromEntries(Object.keys(b.attributes).sort().map(k => [k, b.attributes[k]]));
write(NS, 'worldgen/biome/fjord', b);
for (const t of ['is_overworld', 'has_structure/trial_chambers', 'has_structure/mineshaft', 'stronghold_biased_to']) addToTag('minecraft', 'worldgen/biome/' + t, [FJORD]);
console.log('Fjord-Weltgenerierung geschrieben.');
