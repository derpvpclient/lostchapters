// Weltgenerierung und Daten des Nether-Updates (Salzmeer, Knochenriff). Aufruf: node tools/deadsea-worldgen.js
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
  const f = path.join(ROOT, 'minecraft', 'tags', file + '.json');
  const old = fs.existsSync(f) ? JSON.parse(fs.readFileSync(f, 'utf8')).values : [];
  write('minecraft', 'tags/' + file, { replace: false, values: [...old.filter(v => !values.includes(v)), ...values] });
}
const vanilla = file => JSON.parse(fs.readFileSync(path.join(VANILLA, file + '.json'), 'utf8'));

// ---------- Gelände: beide Biome sind weite, fast ebene Hallen ohne Lavaseen ----------
// Dieselben Klimapunkte wie in DeadSeaBiomes.java, als [Temperatur, Feuchte, Abstand].
const SEA = [0.35, 0.33, 0], REEF = [0.3, 0.58, 0];
const OTHERS = [[0, 0, 0], [0, -0.5, 0], [0.4, 0, 0], [0, 0.5, 0.375], [-0.5, 0, 0.175]];
const M = t => 'minecraft:' + t;
const add = (left, right) => ({ type: M('add'), left, right });
const mul = (left, right) => ({ type: M('mul'), left, right });
const min = (left, right) => ({ type: M('min'), left, right });
const max = (left, right) => ({ type: M('max'), left, right });
const clamp = (input, lo, hi) => ({ type: M('clamp'), input, min: lo, max: hi });
const cache = input => ({ type: M('cache'), input });
const noise = (name, xz, y = 0) => ({ type: M('noise'), noise: M(name), xz_scale: xz, y_scale: y });
const gradient = (y0, v0, y1, v1) => ({ type: M('gradient'), axis: 'y', from_coordinate: y0, from_value: v0, to_coordinate: y1, to_value: v1 });
const T = noise('nether/temperature', 0.25), H = noise('nether/vegetation', 0.25);
// Abstand zu b minus Abstand zu a: positiv, wo a näher liegt. Die Quadrate heben sich auf, es bleibt eine Ebene.
const nearer = (a, b) => add(add(mul(T, 2 * (a[0] - b[0])), mul(H, 2 * (a[1] - b[1]))), b[0] ** 2 + b[1] ** 2 + b[2] ** 2 - a[0] ** 2 - a[1] ** 2 - a[2] ** 2);
const inside = p => OTHERS.map(o => nearer(p, o)).reduce(min);
const share = cache(clamp(mul(max(inside(SEA), inside(REEF)), 22), 0, 1));
const reef = cache(clamp(mul(nearer(REEF, SEA), 16), 0, 1));
// Boden bei etwa y 36, im Riff mit Buckeln; Decke ab etwa y 96. 1/36 je Block.
const hills = mul(reef, clamp(add(mul(noise('gravel', 1.4), 0.32), 0.02), -0.02, 0.3));
const floor = add(gradient(0, 1, 72, -1), cache(add(mul(noise('surface', 0.35), 0.035), hills)));
const ceiling = add(gradient(60, -1, 132, 1), cache(mul(noise('surface_secondary', 0.6), 0.16)));
write('minecraft', 'worldgen/density_function/nether/base_3d_noise', { type: M('lerp'), alpha: share, first: vanilla('density_function/nether/base_3d_noise'), second: clamp(max(floor, ceiling), -1, 1) });

// ---------- Oberfläche ----------
const block = s => ({ type: M('block'), result_state: s });
const cond = (c, then) => ({ type: M('condition'), if_true: c, then_run: then });
const seq = (...s) => ({ type: M('sequence'), sequence: s });
const patch = (name, lo, hi, then) => cond({ type: M('noise_threshold'), noise: M(name), min_threshold: lo, max_threshold: hi }, then);
const biomeIs = b => ({ type: M('biome'), biome_is: b });
const depth = range => ({ type: M('stone_depth'), add_surface_depth: true, offset: 0, secondary_depth_range: range, surface_type: 'floor' });
const above = y => ({ type: M('y_above'), anchor: { absolute: y }, surface_depth_multiplier: 0, add_stone_depth: false });
const SALT = block(id('salt_block')), ROCK = block(id('reef_rock'));
write(NS, 'worldgen/material_rule/dead_sea_surface', cond({ type: M('not'), invert: above(72) }, seq(
  cond(biomeIs(id('salt_sea')), seq(
    cond(M('on_floor'), seq(patch('patch', 0.45, 10, SALT), patch('surface', -10, -0.62, ROCK), block(id('salt_crust')))),
    cond(depth(6), SALT), cond(depth(14), ROCK))),
  cond(biomeIs(id('bone_reef')), seq(
    cond(M('on_floor'), seq(patch('surface', 0.3, 10, block(id('salt_crust'))), patch('patch', 0.55, 10, SALT), ROCK)),
    cond(depth(12), ROCK))))));
const rule = vanilla('material_rule/nether');
rule.sequence.splice(3, 0, cond(biomeIs([id('salt_sea'), id('bone_reef')]), id('dead_sea_surface')));
write('minecraft', 'worldgen/material_rule/nether', rule);

// ---------- Bewuchs und Becken: gebaut in DeadSeaFeatures.java ----------
const placedNames = {};
function grow(biomes, name, kind, count, rarity) {
  write(NS, 'worldgen/feature/' + name, { type: id('dead_sea'), kind });
  const placement = [];
  if (rarity) placement.push({ type: M('rarity_filter'), chance: rarity });
  if (count) placement.push({ type: M('count'), count });
  write(NS, 'worldgen/placed_feature/' + name, { feature: id(name), placement: [...placement, { type: M('in_square') }, { type: M('biome') }] });
  for (const b of biomes) (placedNames[b] ||= []).push(id(name));
}
// Reihenfolge ist in beiden Biomen gleich, sonst meldet das Spiel einen Kreis.
const BOTH = ['salt_sea', 'bone_reef'];
grow(['salt_sea'], 'brine_pool', 'pool', 0, 3);
grow(['bone_reef'], 'reef_pool', 'pool', 0, 5);
grow(['salt_sea'], 'salt_spire', 'spire', 0, 5);
grow(BOTH, 'whale_ribs', 'ribs', 0, 40);
grow(['bone_reef'], 'reef_arch', 'arch', 0, 6);
grow(['bone_reef'], 'reef_tree', 'tree', 2);
grow(['salt_sea'], 'salt_crystals', 'crystals', 0, 2);
grow(['bone_reef'], 'reef_crystals', 'crystals', 0, 5);
grow(['bone_reef'], 'reef_sprouts', 'sprouts', 2);
grow(BOTH, 'ceiling_crystals', 'ceiling', 2);

// ---------- Biome ----------
const group = (type, lo, hi, weight) => ({ type, count: { type: M('uniform'), min_inclusive: lo, max_inclusive: hi }, weight });
const ORES = ['ore_gravel_nether', 'ore_blackstone', 'ore_gold_nether', 'ore_quartz_nether', 'ore_ancient_debris_large', 'ore_debris_small'].map(M);
const ENDERMAN = group(M('enderman'), 1, 2, 2);
const MOBS = {
  salt_sea: { creature: [group(id('salt_ray'), 3, 5, 10), group(id('ammonite'), 1, 3, 7)],
    monster: [group(id('saltling'), 1, 3, 40), group(id('pickled_piglin'), 1, 2, 25), group(id('fishbone_skeleton'), 1, 3, 35), ENDERMAN] },
  bone_reef: { creature: [group(id('ammonite'), 2, 4, 10), group(id('salt_ray'), 2, 3, 4)],
    monster: [group(id('reef_moray'), 1, 2, 50), group(id('fishbone_skeleton'), 1, 3, 40), group(id('pickled_piglin'), 1, 2, 8), ENDERMAN] },
};
function biome(name, o) {
  const b = vanilla('biome/nether_wastes');
  b.effects = { water_color: '#3fc4b4' };
  b.carvers = [];
  b.features = [[], [], [], [], [], [], [], [M('glowstone_extra'), M('glowstone'), ...ORES], [], placedNames[name]];
  const spawns = b.attributes['minecraft:gameplay/natural_mob_spawns'].argument;
  spawns.spawns_by_category = MOBS[name];
  Object.assign(b.attributes, { 'minecraft:visual/fog_color': o.fog, 'minecraft:visual/water_fog_color': '#2a8f88', 'minecraft:visual/ambient_light_color': o.light });
  b.attributes['minecraft:visual/ambient_particles'] = { argument: [{ particle: { type: M('white_ash') }, probability: o.dust }], modifier: 'append' };
  b.attributes = Object.fromEntries(Object.keys(b.attributes).sort().map(k => [k, b.attributes[k]]));
  write(NS, 'worldgen/biome/' + name, b);
}
biome('salt_sea', { fog: '#b59a9c', light: '#8a7d78', dust: 0.012 });
biome('bone_reef', { fog: '#7c5a80', light: '#6b5f70', dust: 0.006 });
const BIOMES = BOTH.map(id);
write(NS, 'tags/worldgen/biome/is_dead_sea', { values: BIOMES });
for (const t of ['is_nether', 'has_structure/ruined_portal_nether', 'has_structure/nether_fossil']) addToTag('worldgen/biome/' + t, BIOMES);
addToTag('fluid/water', [id('brine')]);

// ---------- Beute ----------
const uni = (min, max) => ({ type: M('uniform'), min, max });
const looting = { type: M('enchanted_count_increase'), count: uni(0, 1), enchantment: M('looting') };
const smelt = JSON.parse(fs.readFileSync(path.join(ROOT, NS, 'loot_table/entities/monitor_lizard.json'), 'utf8')).pools[0].entries[0].modifier.find(m => m.type === M('furnace_smelt'));
const drop = (item, lo, hi, more = []) => ({ rolls: 1, entries: [{ type: M('item'), name: item, modifier: [{ type: M('set_count'), count: uni(lo, hi) }, looting, ...more] }] });
const rare = (item, chance, per) => ({ rolls: 1, entries: [{ type: M('item'), name: item }], condition: { type: M('all_of'), terms: [{ type: M('killed_by_player') },
  { type: M('random_chance_with_enchanted_bonus'), enchantment: M('looting'), unenchanted_chance: chance, enchanted_chance: { type: M('linear'), base: chance + per, per_level_above_first: per } }] } });
const plain = item => ({ rolls: 1, entries: [{ type: M('item'), name: item }] });
const loot = (name, pools) => write(NS, 'loot_table/entities/' + name, { type: M('entity'), pools, random_sequence: id('entities/' + name) });
loot('salt_ray', [drop(id('raw_ray'), 1, 2, [smelt])]);
loot('ammonite', [drop(id('raw_ammonite'), 1, 2, [smelt]), rare(id('ammonite_shell'), 0.08, 0.03)]);
loot('saltling', [drop(id('salt'), 1, 3), rare(id('salt_crystal'), 0.25, 0.08)]);
loot('pickled_piglin', [drop(id('salt'), 0, 2), drop(M('gold_nugget'), 1, 4), rare(id('salt_heart'), 0.06, 0.02)]);
loot('reef_moray', [drop(id('moray_tooth'), 1, 2)]);
loot('leviathan', [plain(id('bone_harpoon')), plain(id('brine_ring')), drop(id('salt_crystal'), 6, 12), drop(M('bone_block'), 4, 9), drop(id('moray_tooth'), 2, 4)]);
loot('fishbone_skeleton', [drop(M('bone'), 0, 2), drop(M('arrow'), 0, 2)]);

// ---------- Item- und Wesen-Tags ----------
const itemTag = (name, values) => write(NS, 'tags/item/' + name, { values });
itemTag('salt_ray_food', [id('reef_sprout')]);
itemTag('ammonite_food', [id('reef_polyps')]);
addToTag('entity_type/skeletons', [id('fishbone_skeleton')]);

// ---------- Orte (Formeln in DeadSeaStructure) ----------
const item = (name, weight, lo, hi, ...extra) => ({ type: M('item'), name, weight, modifier: [{ type: M('set_count'), count: uni(lo, hi) }, ...extra] });
const chest = (name, pools) => write(NS, 'loot_table/chests/' + name, { type: M('chest'), pools, random_sequence: id('chests/' + name) });
const enchanted = { type: M('enchant_randomly'), options: '#' + M('on_random_loot') };
const heart = chance => ({ rolls: 1, entries: [item(id('salt_heart'), chance, 1, 1), { type: M('empty'), weight: 10 - chance }] });
chest('salt_harbor', [heart(4),
  { rolls: uni(3, 6), entries: [item(M('gold_ingot'), 10, 2, 5), item(M('iron_ingot'), 8, 2, 5), item(M('iron_chain'), 8, 2, 5), item(id('salt'), 10, 4, 12), item(id('cooked_ray'), 8, 1, 3), item(M('string'), 6, 2, 6),
    item(id('brine_bucket'), 5, 1, 1), item(M('lodestone'), 1, 1, 1), item(M('obsidian'), 4, 2, 4)] },
  { rolls: 1, entries: [item(M('book'), 3, 1, 1, enchanted), item(M('golden_apple'), 2, 1, 1), { type: M('empty'), weight: 5 }] }]);
chest('great_carcass', [heart(8),
  { rolls: uni(3, 6), entries: [item(M('bone_block'), 10, 3, 8), item(id('moray_tooth'), 10, 1, 4), item(id('salt_crystal'), 8, 2, 6), item(M('gold_ingot'), 6, 2, 6), item(M('diamond'), 3, 1, 3), item(M('ancient_debris'), 1, 1, 1)] },
  { rolls: 1, entries: [item(M('book'), 4, 1, 1, enchanted), item(M('golden_apple'), 3, 1, 1), { type: M('empty'), weight: 3 }] }]);
chest('saltworks', [heart(3),
  { rolls: uni(3, 6), entries: [item(id('salt'), 12, 6, 16), item(M('gold_nugget'), 10, 5, 16), item(M('gold_ingot'), 8, 2, 6), item(id('salt_crystal'), 8, 2, 5), item(id('salt_lamp'), 5, 1, 2), item(M('golden_pickaxe'), 5, 1, 1, enchanted),
    item(id('cooked_ammonite'), 6, 1, 3), item(M('quartz'), 6, 3, 9)] }]);
const place = (name, kind, biomes) => {
  write(NS, 'tags/worldgen/biome/has_structure/' + name, { values: biomes });
  write(NS, 'worldgen/structure/' + name, { type: id('dead_sea'), kind, biomes: '#' + id('has_structure/' + name), spawn_overrides: {}, step: 'surface_structures', terrain_adaptation: 'none' });
};
place('great_carcass', 'carcass', [id('salt_sea'), id('bone_reef')]);
place('salt_harbor', 'harbor', [id('salt_sea')]);
place('saltworks', 'saltworks', [id('salt_sea')]);
write(NS, 'worldgen/structure_set/great_carcass', { structures: [{ structure: id('great_carcass'), weight: 1 }], placement: { type: M('random_spread'), spacing: 11, separation: 6, salt: 82640311 } });
// Hafen und Salzwerk teilen sich ein Raster, damit sie nie ineinander stehen.
write(NS, 'worldgen/structure_set/salt_harbor', { structures: [{ structure: id('salt_harbor'), weight: 1 }, { structure: id('saltworks'), weight: 1 }],
  placement: { type: M('random_spread'), spacing: 9, separation: 5, salt: 82640312, exclusion_zone: { other_set: id('great_carcass'), chunk_count: 5 } } });

// ---------- Errungenschaften (eigener Reiter) ----------
const inBiomes = biomes => ({ trigger: M('location'), conditions: { player: { type: M('entity_properties'), entity: 'this', predicate: { [M('location')]: { biomes } } } } });
const killed = type => ({ trigger: M('player_killed_entity'), conditions: { entity: { type: M('entity_properties'), entity: 'this', predicate: { [M('entity_type')]: type } } } });
// Vom Mod selbst vergeben (DeadSeaAdvancements.award).
const BY_CODE = { trigger: M('impossible') };
for (const a of [
  { name: 'root', icon: id('salt_crystal'), when: inBiomes([id('salt_sea'), id('bone_reef')]) },
  { name: 'squeaky_clean', parent: 'root', icon: id('brine_bucket'), when: BY_CODE },
  { name: 'well_cured', parent: 'root', icon: id('pickled_piglin_spawn_egg'), when: BY_CODE },
  { name: 'ray_taxi', parent: 'root', icon: id('reef_sprout'), when: BY_CODE },
  { name: 'pinch_of_salt', parent: 'root', icon: id('salt'), when: BY_CODE },
  { name: 'big_catch', parent: 'well_cured', icon: id('bone_harpoon'), frame: 'challenge', xp: 150, when: killed(id('leviathan')) },
]) {
  const key = 'advancements.lostchapters.dead_sea.' + a.name;
  const display = { icon: { id: a.icon }, title: { translate: key + '.title' }, description: { translate: key + '.description' } };
  if (a.frame) display.frame = a.frame;
  if (!a.parent) Object.assign(display, { background: id('block/salt_bricks'), show_toast: true, announce_to_chat: false });
  write(NS, 'advancement/dead_sea/' + a.name, { ...(a.parent ? { parent: id('dead_sea/' + a.parent) } : {}), criteria: { done: a.when }, display, requirements: [['done']], ...(a.xp ? { rewards: { experience: a.xp } } : {}) });
}
console.log('Nether-Weltgenerierung geschrieben.');
