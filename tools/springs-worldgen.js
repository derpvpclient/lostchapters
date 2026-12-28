// Weltgenerierung und Daten des Heiße-Quellen-Updates (Bambustal, Quellen, Schreine, Beute, Errungenschaften).
// Läuft am Ende von tools/worldgen.js, geht aber auch allein.
const fs = require('fs');
const path = require('path');
const ROOT = path.join(__dirname, '..', 'src', 'main', 'resources', 'data');
const VANILLA = path.join(__dirname, '..', '..', 'vanilla', 'data', 'minecraft', 'worldgen');
const NS = 'lostchapters';
const id = p => `${NS}:${p}`;
const M = p => `minecraft:${p}`;
function write(ns, file, obj) {
  const f = path.join(ROOT, ns, file + '.json');
  fs.mkdirSync(path.dirname(f), { recursive: true });
  fs.writeFileSync(f, JSON.stringify(obj, null, 2) + '\n');
}
function addToTag(ns, file, values) {
  const f = path.join(ROOT, ns, 'tags', file + '.json');
  const old = fs.existsSync(f) ? JSON.parse(fs.readFileSync(f, 'utf8')).values : [];
  write(ns, 'tags/' + file, { ...(ns === 'minecraft' ? { replace: false } : {}), values: [...old.filter(v => !values.includes(v)), ...values] });
}
const SPRINGS = id('hot_springs');
const COLOURS = ['white', 'orange', 'magenta', 'light_blue', 'yellow', 'lime', 'pink', 'gray', 'light_gray', 'cyan', 'purple', 'blue', 'brown', 'green', 'red', 'black'];

// ---------- Quellen (gebaut in PoolFeature.java) und Bewuchs ----------
write(NS, 'worldgen/feature/hot_spring_pool', { type: id('hot_spring_pool') });
write(NS, 'worldgen/placed_feature/hot_spring_pool', { feature: id('hot_spring_pool'), placement: [{ type: M('rarity_filter'), chance: 3 }] });
// Bambus steht in Hainen, dazwischen bleibt Platz für Quellen und Schreine.
write(NS, 'worldgen/placed_feature/hot_springs_bamboo', { feature: M('bamboo_some_podzol'), placement: [
  { type: M('noise_based_count'), noise_factor: 70, noise_offset: -0.12, noise_to_count_ratio: 150 }, { type: M('in_square') }, { type: M('heightmap'), heightmap: 'WORLD_SURFACE_WG' }, { type: M('biome') }] });
write(NS, 'worldgen/placed_feature/hot_springs_trees', { feature: M('oak_bees_0002_leaf_litter'), placement: [
  { type: M('count'), count: 1 }, { type: M('in_square') }, { type: M('surface_water_depth_filter'), max_water_depth: 0 }, { type: M('heightmap'), heightmap: 'OCEAN_FLOOR' }, { type: M('biome') }] });

// Rosa Blütenblätter nur stellenweise, nicht als Teppich wie im Kirschhain.
const petals = JSON.parse(fs.readFileSync(path.join(VANILLA, 'placed_feature/flower_cherry.json'), 'utf8'));
petals.placement.unshift({ type: M('rarity_filter'), chance: 4 });
write(NS, 'worldgen/placed_feature/hot_springs_petals', petals);

// ---------- Biom ----------
const group = (type, lo, hi, weight) => ({ type, count: lo === hi ? lo : { type: M('uniform'), min_inclusive: lo, max_inclusive: hi }, weight });
const b = JSON.parse(fs.readFileSync(path.join(VANILLA, 'biome/forest.json'), 'utf8'));
const spawns = b.attributes['minecraft:gameplay/natural_mob_spawns'].argument.spawns_by_category;
spawns.creature = [group(id('tanuki'), 2, 4, 20), group(id('crane'), 2, 4, 14), group(M('rabbit'), 2, 3, 6), group(M('panda'), 1, 2, 4), group(M('fox'), 1, 2, 3)];
// Ein Ort zum Ausruhen: hier entstehen keine Monster, wie auf den Pilzinseln.
spawns.monster = [];
b.attributes['minecraft:audio/background_music'].default.sound = M('music.overworld.cherry_grove');
b.attributes['minecraft:visual/sky_color'] = '#8fa8ec';
b.attributes['minecraft:visual/fog_color'] = '#d8dcea';
b.attributes['minecraft:visual/water_fog_color'] = '#2c8f8a';
b.effects = { ...b.effects, water_color: '#45b5ad', grass_color: '#7cba52', foliage_color: '#69a83f' };
b.features[4] = [id('hot_spring_pool'), ...b.features[4]];
b.features[9] = [M('glow_lichen'), id('hot_springs_bamboo'), id('hot_springs_trees'), M('patch_bush'), M('patch_large_fern'), id('hot_springs_petals'), M('patch_grass_forest'), M('brown_mushroom_normal'), M('patch_sugar_cane'), M('patch_firefly_bush_near_water')];
b.temperature = 0.8;
b.downfall = 0.9;
b.attributes = Object.fromEntries(Object.keys(b.attributes).sort().map(k => [k, b.attributes[k]]));
write(NS, 'worldgen/biome/hot_springs', b);
for (const t of ['is_overworld', 'has_structure/trial_chambers', 'has_structure/mineshaft', 'stronghold_biased_to']) addToTag('minecraft', 'worldgen/biome/' + t, [SPRINGS]);

// ---------- Schreine (Bauplan in ShrinePlan.java) ----------
write(NS, 'tags/worldgen/biome/has_structure/hot_spring_shrine', { values: [SPRINGS] });
write(NS, 'worldgen/structure/hot_spring_shrine', { type: id('hot_spring_shrine'), biomes: '#' + id('has_structure/hot_spring_shrine'), spawn_overrides: {}, step: 'surface_structures', terrain_adaptation: 'none' });
write(NS, 'worldgen/structure_set/hot_spring_shrine', { structures: [{ structure: id('hot_spring_shrine'), weight: 1 }], placement: { type: M('random_spread'), spacing: 9, separation: 4, salt: 68420137 } });

// ---------- Beute ----------
const looting = { type: M('enchanted_count_increase'), count: { type: M('uniform'), min: 0, max: 1 }, enchantment: M('looting') };
const smelt = JSON.parse(fs.readFileSync(path.join(ROOT, NS, 'loot_table/entities/monitor_lizard.json'), 'utf8')).pools[0].entries[0].modifier.find(m => m.type === M('furnace_smelt'));
const uni = (min, max) => ({ type: M('uniform'), min, max });
write(NS, 'loot_table/entities/tanuki', { type: M('entity'), random_sequence: id('entities/tanuki'),
  pools: [{ rolls: 1, entries: [{ type: M('item'), name: id('raw_tanuki'), modifier: [{ type: M('set_count'), count: uni(1, 2) }, looting, smelt] }] }] });
const item = (name, weight, lo, hi) => ({ type: M('item'), name, weight, modifier: [{ type: M('set_count'), count: uni(lo, hi) }] });
write(NS, 'loot_table/chests/hot_spring_shrine', { type: M('chest'), random_sequence: id('chests/hot_spring_shrine'), pools: [
  { rolls: uni(3, 5), entries: [item(M('paper'), 12, 2, 8), item(M('bamboo'), 10, 3, 10), item(M('torch'), 8, 2, 6), item(M('candle'), 6, 1, 3), item(M('sweet_berries'), 8, 2, 6), item(M('lead'), 7, 1, 2), item(M('string'), 5, 1, 4), item(M('flint_and_steel'), 4, 1, 1)] },
  { rolls: uni(2, 3), entries: ['white', 'red', 'orange', 'yellow', 'pink', 'light_blue'].map(c => item(id(c + '_paper_lantern'), 5, 1, 4)) },
  { rolls: uni(1, 2), entries: [item(id('spring_stone'), 10, 1, 3), item(M('gold_ingot'), 6, 1, 3), item(M('emerald'), 6, 1, 3), item(M('gold_nugget'), 8, 3, 9), item(id('crane_feather'), 6, 1, 3), item(M('bell'), 2, 1, 1), item(M('name_tag'), 3, 1, 1), item(M('diamond'), 1, 1, 1)] }] });

// ---------- Tags ----------
write(NS, 'tags/item/tanuki_food', { values: [M('sweet_berries'), M('glow_berries')] });
write(NS, 'tags/item/paper_lantern_lighters', { values: [M('flint_and_steel'), M('fire_charge'), M('torch')] });
addToTag('minecraft', 'item/meat', ['raw_tanuki', 'cooked_tanuki'].map(id));

// ---------- Errungenschaften (eigener Reiter) ----------
const BY_CODE = { trigger: M('impossible') }; // vom Mod selbst vergeben (SpringAdvancements.award)
for (const a of [
  { name: 'root', icon: id('spring_stone'), when: { trigger: M('location'), conditions: { player: { type: M('entity_properties'), entity: 'this', predicate: { [M('location')]: { biomes: SPRINGS } } } } } },
  { name: 'good_as_new', parent: 'root', icon: M('water_bucket') },
  { name: 'leaf_hat', parent: 'root', icon: M('oak_leaves') },
  { name: 'bath_company', parent: 'leaf_hat', icon: id('tanuki_spawn_egg') },
  { name: 'rain_dance', parent: 'root', icon: id('crane_feather') },
  { name: 'lift_off', parent: 'root', icon: id('white_paper_lantern') },
  { name: 'tied_down', parent: 'lift_off', icon: M('lead') },
  // Jede Farbe ist eine eigene Bedingung, damit man den Fortschritt sieht.
  { name: 'festival', parent: 'lift_off', icon: id('red_paper_lantern'), frame: 'challenge', each: COLOURS, xp: 50 },
]) {
  const key = 'advancements.lostchapters.springs.' + a.name;
  const display = { icon: { id: a.icon }, title: { translate: key + '.title' }, description: { translate: key + '.description' } };
  if (a.frame) display.frame = a.frame;
  if (!a.parent) Object.assign(display, { background: M('block/bamboo_mosaic'), show_toast: true, announce_to_chat: false });
  const names = a.each || ['done'];
  write(NS, 'advancement/springs/' + a.name, { ...(a.parent ? { parent: id('springs/' + a.parent) } : {}), criteria: Object.fromEntries(names.map(n => [n, a.when || BY_CODE])), display, requirements: names.map(n => [n]), ...(a.xp ? { rewards: { experience: a.xp } } : {}) });
}
console.log('Heiße-Quellen-Weltgenerierung geschrieben.');
