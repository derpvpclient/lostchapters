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
trees('trees_lightning_pine', 'lightning_pine_mix', [{ data: 7, weight: 3 }, { data: 10, weight: 2 }]);
trees('trees_lightning_pine_sparse', 'lightning_pine_highland_mix', [{ data: 0, weight: 7 }, { data: 1, weight: 3 }]);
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
const MONSTERS = [group(id('storm_zombie'), 2, 4, 90), group(id('storm_skeleton'), 2, 4, 95), group(id('storm_creeper'), 1, 3, 90), group(id('storm_spider'), 1, 3, 90), group(id('ball_lightning'), 1, 1, 60)];
biome('storm_highlands', 'meadow', { water: '#3a6f8c', grass: '#8a8f3a', foliage: '#777a33', sky: '#7f9cc4', fog: '#b4c2cc',
  creatures: [group(id('storm_bison'), 3, 5, 10), group(id('marmot'), 2, 4, 8), group('minecraft:goat', 1, 3, 3)], monsters: MONSTERS,
  vegetation: [id('schist_boulders'), id('trees_lightning_pine_sparse'), id('struck_pines')], dropVeg: ['minecraft:trees_meadow', 'minecraft:wildflowers_meadow'] });
biome('lightning_forest', 'taiga', { water: '#2f6374', grass: '#6c7d3c', foliage: '#4f6d3c', sky: '#6f8cb0', fog: '#a3b4bc',
  creatures: [group('minecraft:fox', 2, 3, 4), group('minecraft:rabbit', 2, 3, 4), group(id('marmot'), 1, 2, 3)], monsters: MONSTERS,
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
// ---------- Beute ----------
const looting = { type: 'minecraft:enchanted_count_increase', count: { type: 'minecraft:uniform', min: 0, max: 1 }, enchantment: 'minecraft:looting' };
const smelt = JSON.parse(fs.readFileSync(path.join(ROOT, NS, 'loot_table/entities/monitor_lizard.json'), 'utf8')).pools[0].entries[0].modifier.find(m => m.type === 'minecraft:furnace_smelt');
const drop = (item, min, max, more = []) => ({ rolls: 1, entries: [{ type: 'minecraft:item', name: item, modifier: [{ type: 'minecraft:set_count', count: { type: 'minecraft:uniform', min, max } }, looting, ...more] }] });
const rare = (item, chance, per) => ({ rolls: 1, entries: [{ type: 'minecraft:item', name: item }], condition: { type: 'minecraft:all_of', terms: [{ type: 'minecraft:killed_by_player' },
  { type: 'minecraft:random_chance_with_enchanted_bonus', enchantment: 'minecraft:looting', unenchanted_chance: chance, enchanted_chance: { type: 'minecraft:linear', base: chance + per, per_level_above_first: per } }] } });
const loot = (name, pools) => write(NS, 'loot_table/entities/' + name, { type: 'minecraft:entity', pools, random_sequence: id('entities/' + name) });
loot('storm_bison', [drop(id('raw_bison'), 2, 3, [smelt]), drop('minecraft:leather', 1, 2)]);
loot('marmot', [drop(id('raw_marmot'), 1, 1, [smelt])]);
loot('ball_lightning', [drop('minecraft:glowstone_dust', 0, 2), rare(id('spark_core'), 0.35, 0.1)]);
loot('temple_guard', [drop('minecraft:copper_ingot', 1, 3), rare(id('lightning_glass'), 0.12, 0.04)]);
loot('storm_zombie', [drop('minecraft:rotten_flesh', 0, 2), drop('minecraft:raw_copper', 0, 1)]);
loot('storm_skeleton', [drop('minecraft:bone', 0, 2), drop('minecraft:arrow', 0, 2), drop('minecraft:copper_nugget', 0, 3)]);
loot('storm_creeper', [drop('minecraft:gunpowder', 1, 3), rare(id('spark_core'), 0.06, 0.02)]);
loot('storm_spider', [drop('minecraft:string', 0, 2), rare('minecraft:spider_eye', 0.33, 0.1), drop('minecraft:glowstone_dust', 0, 1)]);
const plain = item => ({ rolls: 1, entries: [{ type: 'minecraft:item', name: item }] });
loot('thunder_god', [plain(id('thunder_wedge')), plain(id('drum_ring')), drop('minecraft:copper_ingot', 8, 16), drop(id('spark_core'), 1, 3), drop(id('lightning_glass'), 3, 6)]);
loot('storm_researcher', [drop('minecraft:paper', 0, 2)]);

// ---------- Handel ----------
const trade = (name, wants, gives, uses = 8) => { write(NS, 'villager_trade/storm_researcher/' + name, { gives: { id: gives[0], count: gives[1] }, max_uses: uses, reputation_discount: 0, wants: { id: wants[0], count: wants[1] } }); return id('storm_researcher/' + name); };
const EM = 'minecraft:emerald';
write(NS, 'tags/villager_trade/storm_researcher', { values: [
  trade('buy_lightning_glass', [id('lightning_glass'), 4], [EM, 1], 16), trade('buy_spark_wool', [id('spark_wool'), 3], [EM, 1], 16), trade('buy_copper', ['minecraft:copper_ingot', 12], [EM, 1], 16),
  trade('sell_lightning_rod', [EM, 2], ['minecraft:lightning_rod', 1]), trade('sell_storm_lamp', [EM, 6], [id('storm_lamp'), 1]), trade('sell_spark_core', [EM, 12], [id('spark_core'), 1], 3),
  trade('sell_sapling', [EM, 3], [id('lightning_pine_sapling'), 1])] });
write(NS, 'trade_set/storm_researcher', { amount: 7, random_sequence: id('trade_set/storm_researcher'), trades: '#' + id('storm_researcher') });

// ---------- Item- und Wesen-Tags ----------
const itemTag = (name, values) => write(NS, 'tags/item/' + name, { values });
itemTag('bison_food', ['minecraft:wheat', 'minecraft:short_grass']);
itemTag('marmot_food', ['minecraft:dandelion', 'minecraft:carrot', 'minecraft:sweet_berries']);
itemTag('metal_armor', ['copper', 'iron', 'golden', 'chainmail'].flatMap(m => ['helmet', 'chestplate', 'leggings', 'boots'].map(p => `minecraft:${m}_${p}`)));
const typeTag = (name, values) => { const f = path.join(ROOT, 'minecraft/tags/entity_type/' + name + '.json'); const old = fs.existsSync(f) ? JSON.parse(fs.readFileSync(f, 'utf8')).values : [];
  write('minecraft', 'tags/entity_type/' + name, { replace: false, values: [...old.filter(v => !values.includes(v)), ...values] }); };
typeTag('zombies', [id('storm_zombie')]); typeTag('skeletons', [id('storm_skeleton')]); typeTag('arthropod', [id('storm_spider')]);
typeTag('fall_damage_immune', [id('temple_guard'), id('ball_lightning')]);

// ---------- Bauwerke (die Wetterhütte ist eine Vorlage aus dem Spieltest "storm-hut", der Gipfeltempel eine Formel in SummitTempleStructure) ----------
const uni = (min, max) => ({ type: 'minecraft:uniform', min, max });
const item = (name, weight, min, max, ...extra) => ({ type: 'minecraft:item', name, weight, modifier: [{ type: 'minecraft:set_count', count: uni(min, max) }, ...extra] });
const chest = (name, pools) => write(NS, 'loot_table/chests/' + name, { type: 'minecraft:chest', pools, random_sequence: id('chests/' + name) });
const enchanted = { type: 'minecraft:enchant_randomly', options: '#minecraft:on_random_loot' };
// Im Tempel liegt immer ein Funkenkern: ohne ihn lässt sich die Trommel nicht laden.
chest('summit_temple', [
  { rolls: 1, entries: [item(id('spark_core'), 1, 1, 2)] },
  { rolls: uni(3, 6), entries: [item('minecraft:copper_ingot', 12, 4, 10), item(id('lightning_glass'), 10, 1, 4), item('minecraft:gold_ingot', 8, 2, 5), item('minecraft:lightning_rod', 8, 1, 2),
    item('minecraft:amethyst_shard', 6, 2, 5), item('minecraft:diamond', 3, 1, 2)] },
  { rolls: 1, entries: [item('minecraft:book', 4, 1, 1, enchanted), item('minecraft:golden_apple', 3, 1, 1), { type: 'minecraft:empty', weight: 4 }] }]);
chest('weather_hut', [
  { rolls: uni(3, 6), entries: [item('minecraft:paper', 10, 2, 5), item('minecraft:copper_ingot', 10, 2, 6), item(id('spark_wool'), 8, 1, 2), item(id('cooked_bison'), 8, 1, 3), item('minecraft:map', 5, 1, 1),
    item('minecraft:spyglass', 2, 1, 1), item(id('lightning_glass'), 6, 1, 3), item(id('lightning_pine_sapling'), 6, 1, 2), item('minecraft:redstone', 6, 2, 6)] }]);
const place = (name, spacing, separation, salt, structure, more) => {
  write(NS, 'tags/worldgen/biome/has_structure/' + name, { values: BIOMES });
  write(NS, 'worldgen/structure/' + name, { biomes: '#' + id('has_structure/' + name), spawn_overrides: {}, step: 'surface_structures', ...structure });
  write(NS, 'worldgen/structure_set/' + name, { structures: [{ structure: id(name), weight: 1 }], placement: { type: 'minecraft:random_spread', spacing, separation, salt, ...more } });
};
place('summit_temple', 18, 7, 73921501, { type: id('summit_temple'), terrain_adaptation: 'none' });
write(NS, 'worldgen/template_pool/weather_hut', { fallback: 'minecraft:empty', elements: [{ weight: 1, element: {
  element_type: 'minecraft:single_pool_element', location: id('weather_hut'), processors: { processors: [] }, projection: 'rigid' } }] });
place('weather_hut', 14, 5, 73921502, { type: id('dry_jigsaw'), max_distance_from_center: 80, project_start_to_heightmap: 'WORLD_SURFACE_WG', size: 1, start_height: { absolute: -1 },
  start_pool: id('weather_hut'), terrain_adaptation: 'beard_thin', use_expansion_hack: false }, { exclusion_zone: { other_set: id('summit_temple'), chunk_count: 7 } });

// ---------- Errungenschaften (eigener Reiter) ----------
const has = it => ({ trigger: 'minecraft:inventory_changed', conditions: { items: [{ items: it }] } });
const inBiomes = biomes => ({ trigger: 'minecraft:location', conditions: { player: { type: 'minecraft:entity_properties', entity: 'this', predicate: { 'minecraft:location': { biomes } } } } });
const killed = type => ({ trigger: 'minecraft:player_killed_entity', conditions: { entity: { type: 'minecraft:entity_properties', entity: 'this', predicate: { 'minecraft:entity_type': type } } } });
// Vom Mod selbst vergeben (StormAdvancements.award).
const BY_CODE = { trigger: 'minecraft:impossible' };
for (const a of [
  { name: 'root', icon: id('storm_lamp'), when: inBiomes(BIOMES) },
  { name: 'marmot_warning', parent: 'root', icon: id('marmot_spawn_egg'), when: BY_CODE },
  { name: 'well_grounded', parent: 'root', icon: 'minecraft:lightning_rod', when: BY_CODE },
  { name: 'glass_clear', parent: 'root', icon: id('lightning_glass'), when: has(id('lightning_glass')) },
  { name: 'out_of_beat', parent: 'well_grounded', icon: id('thunder_drum'), when: BY_CODE },
  { name: 'thunder_god', parent: 'out_of_beat', icon: id('thunder_wedge'), frame: 'challenge', xp: 150, when: killed(id('thunder_god')) },
  { name: 'all_in_line', parent: 'thunder_god', icon: id('spark_core'), frame: 'challenge', xp: 100, when: BY_CODE },
]) {
  const key = 'advancements.lostchapters.storm.' + a.name;
  const display = { icon: { id: a.icon }, title: { translate: key + '.title' }, description: { translate: key + '.description' } };
  if (a.frame) display.frame = a.frame;
  if (!a.parent) Object.assign(display, { background: id('block/schist_bricks'), show_toast: true, announce_to_chat: false });
  write(NS, 'advancement/storm/' + a.name, { ...(a.parent ? { parent: id('storm/' + a.parent) } : {}), criteria: { done: a.when }, display, requirements: [['done']], ...(a.xp ? { rewards: { experience: a.xp } } : {}) });
}
console.log('Gewitter-Weltgenerierung geschrieben.');
