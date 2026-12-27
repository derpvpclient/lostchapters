// Weltgenerierung und Daten des Gewitter-Updates (Gewitterhochland, Blitzwald).
// Läuft am Ende von tools/worldgen.js, das auch storm_surface in die Oberwelt-Regel hängt.
const fs = require('fs');
const path = require('path');
const ROOT = path.join(__dirname, '..', 'src', 'main', 'resources', 'data');
const VANILLA = path.join(__dirname, '..', '..', 'vanilla', 'data', 'minecraft', 'worldgen');
const NS = 'lostchapters';
const id = p => `${NS}:${p}`;
function write(ns, file, obj) {
  const f = path.join(ROOT, ns, file + '.json');
  fs.mkdirSync(path.dirname(f), { recursive: true });
  fs.writeFileSync(f, JSON.stringify(obj, null, 2) + '\n');
}
function addToTag(file, values) {
  const f = path.join(ROOT, 'minecraft', 'tags/worldgen/biome/' + file + '.json');
  const old = fs.existsSync(f) ? JSON.parse(fs.readFileSync(f, 'utf8')).values : [];
  write('minecraft', 'tags/worldgen/biome/' + file, { replace: false, values: [...old.filter(v => !values.includes(v)), ...values] });
}
const vanilla = file => JSON.parse(fs.readFileSync(path.join(VANILLA, file + '.json'), 'utf8'));
const feature = (name, obj) => write(NS, 'worldgen/feature/' + name, obj);
const placed = (name, obj) => write(NS, 'worldgen/placed_feature/' + name, obj);

// ---------- Blitzkiefer: schlank und hoch, mancher Stamm vom Blitz gespalten ----------
const LOG = { id: id('lightning_pine_log'), properties: { axis: 'y' } };
const SPLIT = { id: id('split_lightning_pine_log'), properties: { axis: 'y' } };
function pine(name, base, rand, split) {
  const f = vanilla('feature/spruce');
  f.trunk_placer = { type: 'minecraft:straight_trunk_placer', base_height: base, height_rand_a: rand, height_rand_b: 2 };
  f.trunk_provider = split ? { type: 'minecraft:weighted', entries: [{ data: LOG, weight: 3 }, { data: SPLIT, weight: 2 }] } : LOG;
  f.foliage_provider = { id: id('lightning_pine_leaves'), properties: { distance: '7', persistent: 'false', waterlogged: 'false' } };
  f.foliage_placer = { type: 'minecraft:spruce_foliage_placer', offset: { type: 'minecraft:uniform', min_inclusive: 0, max_inclusive: 2 },
    radius: { type: 'minecraft:uniform', min_inclusive: 2, max_inclusive: 3 }, trunk_height: { type: 'minecraft:uniform', min_inclusive: 2, max_inclusive: 4 } };
  feature(name, f);
}
pine('lightning_pine', 8, 4, false);
pine('split_lightning_pine', 7, 3, true);
// Toter Stamm: vom Blitz gekappt, ohne Nadeln.
feature('struck_pine', { type: 'minecraft:block_column', direction: 'up', prioritize_tip: false, allowed_placement: { type: 'minecraft:matching_blocks', blocks: 'minecraft:air' },
  layers: [{ height: { type: 'minecraft:uniform', min_inclusive: 1, max_inclusive: 3 }, provider: LOG }, { height: { type: 'minecraft:uniform', min_inclusive: 1, max_inclusive: 3 }, provider: SPLIT }] });
const SURVIVES = { type: 'minecraft:block_predicate_filter', predicate: { type: 'minecraft:would_survive', state: { id: id('lightning_pine_sapling'), properties: { stage: '0' } } } };
const trees = (name, f, dist) => placed(name, { feature: id(f), placement: [
  { type: 'minecraft:count', count: { type: 'minecraft:weighted_list', distribution: dist } },
  { type: 'minecraft:in_square' }, { type: 'minecraft:surface_water_depth_filter', max_water_depth: 0 },
  { type: 'minecraft:heightmap', heightmap: 'OCEAN_FLOOR' }, { type: 'minecraft:biome' }, SURVIVES] });
trees('trees_lightning_pine', 'lightning_pine', [{ data: 7, weight: 3 }, { data: 10, weight: 2 }]);
trees('trees_lightning_pine_sparse', 'lightning_pine', [{ data: 0, weight: 7 }, { data: 1, weight: 3 }]);
trees('trees_split_lightning_pine', 'split_lightning_pine', [{ data: 1, weight: 3 }, { data: 2, weight: 1 }]);
trees('struck_pines', 'struck_pine', [{ data: 0, weight: 5 }, { data: 1, weight: 2 }]);
// Schieferbrocken auf den Matten.
feature('schist_boulder', { type: 'minecraft:block_blob', can_place_on: { type: 'minecraft:matching_blocks', blocks: ['minecraft:grass_block', id('schist')] }, state: { id: id('schist') } });
placed('schist_boulders', { feature: id('schist_boulder'), placement: [{ type: 'minecraft:rarity_filter', chance: 3 }, { type: 'minecraft:in_square' },
  { type: 'minecraft:heightmap', heightmap: 'MOTION_BLOCKING' }, { type: 'minecraft:biome' }] });

// ---------- Biome ----------
const group = (type, min, max, weight) => ({ type, count: { type: 'minecraft:uniform', min_inclusive: min, max_inclusive: max }, weight });
const OWN_VEG = ['schist_boulders', 'trees_split_lightning_pine', 'struck_pines', 'trees_lightning_pine', 'trees_lightning_pine_sparse'].map(id);
const EXTRA = { creature: { storm_highlands: [], lightning_forest: [] }, monster: [] };
module.exports = { EXTRA };
function biome(name, base, o) {
  const b = vanilla('biome/' + base);
  b.temperature = 0.6; b.downfall = 0.9; b.has_precipitation = true;
  b.effects = { water_color: o.water, grass_color: o.grass, foliage_color: o.foliage };
  Object.assign(b.attributes, { 'minecraft:visual/sky_color': o.sky, 'minecraft:visual/fog_color': o.fog, 'minecraft:visual/water_fog_color': '#16242e' });
  const sp = b.attributes['minecraft:gameplay/natural_mob_spawns'].argument.spawns_by_category;
  sp.creature = o.creatures;
  sp.monster = [...sp.monster.filter(m => !['minecraft:zombie', 'minecraft:skeleton', 'minecraft:creeper', 'minecraft:spider'].includes(m.type)), ...o.monsters];
  b.features[9] = [...OWN_VEG.filter(f => o.vegetation.includes(f)), ...b.features[9].filter(f => !o.dropVeg.includes(f))];
  const sorted = {};
  for (const k of Object.keys(b.attributes).sort()) sorted[k] = b.attributes[k];
  b.attributes = sorted;
  write(NS, 'worldgen/biome/' + name, b);
}
const MONSTERS = [];
biome('storm_highlands', 'meadow', { water: '#3a6f8c', grass: '#8a8f3a', foliage: '#777a33', sky: '#7f9cc4', fog: '#b4c2cc',
  creatures: [group('minecraft:sheep', 2, 3, 3), group('minecraft:goat', 1, 3, 3)], monsters: MONSTERS,
  vegetation: [id('schist_boulders'), id('trees_lightning_pine_sparse'), id('struck_pines')], dropVeg: ['minecraft:trees_meadow', 'minecraft:wildflowers_meadow'] });
biome('lightning_forest', 'taiga', { water: '#2f6374', grass: '#6c7d3c', foliage: '#4f6d3c', sky: '#6f8cb0', fog: '#a3b4bc',
  creatures: [group('minecraft:fox', 2, 3, 4), group('minecraft:rabbit', 2, 3, 4)], monsters: MONSTERS,
  vegetation: [id('schist_boulders'), id('trees_split_lightning_pine'), id('struck_pines'), id('trees_lightning_pine')], dropVeg: ['minecraft:trees_taiga', 'minecraft:patch_pumpkin'] });

const BIOMES = ['storm_highlands', 'lightning_forest'].map(id);
write(NS, 'tags/worldgen/biome/is_stormy', { values: BIOMES });
for (const t of ['is_overworld', 'stronghold_biased_to', 'has_structure/mineshaft', 'has_structure/trial_chambers', 'has_structure/ruined_portal_mountain']) addToTag(t, BIOMES);
addToTag('is_mountain', [id('storm_highlands')]);
addToTag('is_forest', [id('lightning_forest')]);

// ---------- Oberfläche ----------
const block = s => ({ type: 'minecraft:block', result_state: s });
const noise = (min, max, then) => ({ type: 'minecraft:condition', if_true: { type: 'minecraft:noise_threshold', noise: 'minecraft:surface', min_threshold: min, max_threshold: max }, then_run: then });
const cond = (c, then) => ({ type: 'minecraft:condition', if_true: c, then_run: then });
const seq = (...s) => ({ type: 'minecraft:sequence', sequence: s });
const biomeIs = list => ({ type: 'minecraft:biome', biome_is: list });
const depth = range => ({ type: 'minecraft:stone_depth', add_surface_depth: true, offset: 0, secondary_depth_range: range, surface_type: 'floor' });
const above = y => ({ type: 'minecraft:y_above', anchor: { absolute: y }, surface_depth_multiplier: 2, add_stone_depth: false });
const SCHIST = block(id('schist'));
const DRY = 'minecraft:not_underwater';
write(NS, 'worldgen/material_rule/storm_surface', cond(biomeIs(BIOMES), seq(
  cond({ type: 'minecraft:steep' }, cond(depth(20), SCHIST)),
  cond(biomeIs([id('storm_highlands')]), cond(above(175), cond(depth(20), SCHIST))),
  cond('minecraft:on_floor', cond(DRY, seq(
    cond(biomeIs([id('storm_highlands')]), seq(noise(0.32, 0.5, SCHIST), noise(-0.55, -0.4, SCHIST), noise(0.2, 0.32, block('minecraft:coarse_dirt')))),
    cond(biomeIs([id('lightning_forest')]), noise(0.25, 10, block('minecraft:podzol'))),
    block('minecraft:grass_block')))),
  cond('minecraft:under_floor', cond(DRY, block('minecraft:dirt'))),
  cond(depth(25), SCHIST))));
console.log('Gewitter-Weltgenerierung geschrieben.');
