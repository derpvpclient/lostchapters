// Weltgenerierung und Beute des End-Updates (Seidenwald, Falterwiese). Aufruf: node tools/silkwood-worldgen.js
const fs = require('fs');
const path = require('path');
// Erst einschalten, wenn die Tiere und Gegner registriert sind, sonst lädt das Spiel die Biome nicht.
const MOBS = true;
const ROOT = path.join(__dirname, '..', 'src', 'main', 'resources', 'data');
const VANILLA = path.join(__dirname, '..', '..', 'vanilla', 'data', 'minecraft', 'worldgen');
const NS = 'lostchapters';
const id = p => `${NS}:${p}`;
const M = t => 'minecraft:' + t;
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
const BIOMES = ['silkwood', 'moth_meadow'];

// ---------- Oberfläche: Mondrasen mit Endsteinflecken und schmalen Pfaden, sonst alles wie in Vanilla ----------
const block = s => ({ type: M('block'), result_state: s });
const cond = (c, then) => ({ type: M('condition'), if_true: c, then_run: then });
const seq = (...s) => ({ type: M('sequence'), sequence: s });
const patch = (name, lo, hi, then) => cond({ type: M('noise_threshold'), noise: M(name), min_threshold: lo, max_threshold: hi }, then);
const STONE = block(M('end_stone'));
write('minecraft', 'worldgen/material_rule/end', seq(
  cond({ type: M('biome'), biome_is: BIOMES.map(id) }, cond(M('on_floor'), seq(
    patch('surface', -0.035, 0.035, STONE), patch('patch', 0.62, 10, STONE), block(id('moon_turf'))))),
  vanilla('material_rule/end')));

// ---------- Bewuchs: gebaut in SilkwoodFeature.java ----------
const placedNames = {};
function grow(biomes, name, kind, count, rarity) {
  write(NS, 'worldgen/feature/' + name, { type: id('silkwood'), kind });
  const placement = [];
  if (rarity) placement.push({ type: M('rarity_filter'), chance: rarity });
  if (count) placement.push({ type: M('count'), count });
  write(NS, 'worldgen/placed_feature/' + name, { feature: id(name), placement: [...placement, { type: M('in_square') }, { type: M('biome') }] });
  for (const b of biomes) (placedNames[b] ||= []).push(id(name));
}
// Reihenfolge ist in beiden Biomen gleich, sonst meldet das Spiel einen Kreis.
grow(['silkwood'], 'moon_tree', 'tree', 2);
grow(['moth_meadow'], 'lone_moon_tree', 'tree', 0, 9);
grow(['silkwood'], 'fallen_moon_log', 'log', 0, 14);
grow(['silkwood'], 'moon_grass_patch', 'grass', 2);
grow(['moth_meadow'], 'moonbloom_field', 'flowers', 3);
grow(['moth_meadow'], 'beetle_ball', 'ball', 0, 7);

// ---------- Biome ----------
const group = (type, lo, hi, weight) => ({ type, count: lo === hi ? lo : { type: M('uniform'), min_inclusive: lo, max_inclusive: hi }, weight });
const ENDERMAN = weight => group(M('enderman'), 1, 2, weight);
const SPAWNS = {
  silkwood: { creature: [group(id('silkworm'), 2, 4, 10), group(id('moon_moth'), 2, 4, 6), group(id('ball_beetle'), 1, 2, 3)],
    monster: [group(id('light_eater'), 1, 3, 30), group(id('silk_spinner'), 1, 2, 30), group(id('empty_husk'), 1, 2, 12), group(id('shrouded_enderman'), 1, 1, 12), ENDERMAN(4)] },
  moth_meadow: { creature: [group(id('moon_moth'), 3, 5, 12), group(id('ball_beetle'), 1, 3, 10), group(id('silkworm'), 1, 2, 3)],
    monster: [group(id('light_eater'), 1, 3, 30), group(id('empty_husk'), 1, 2, 12), group(id('shrouded_enderman'), 1, 1, 14), group(id('silk_spinner'), 1, 1, 6), ENDERMAN(6)] },
};
function biome(name, o) {
  const b = vanilla('biome/end_highlands');
  b.features = b.features.map((step, i) => i === 9 ? placedNames[name] : step);
  b.attributes['minecraft:gameplay/natural_mob_spawns'].argument.spawns_by_category = MOBS ? SPAWNS[name] : { monster: [ENDERMAN(10)] };
  Object.assign(b.attributes, { 'minecraft:visual/fog_color': o.fog, 'minecraft:visual/sky_color': o.sky, 'minecraft:visual/sky_light_color': o.moon, 'minecraft:visual/ambient_light_color': o.light,
    // Schaltet den Sternenhimmel ein (SilkNightSkyMixin).
    'minecraft:visual/star_brightness': 0.8 });
  b.attributes['minecraft:visual/ambient_particles'] = { argument: [{ particle: { type: M('white_ash') }, probability: o.dust }], modifier: 'append' };
  b.attributes = Object.fromEntries(Object.keys(b.attributes).sort().map(k => [k, b.attributes[k]]));
  b.effects = { water_color: '#4a6fa5' };
  write(NS, 'worldgen/biome/' + name, b);
}
biome('silkwood', { fog: '#1e2547', sky: '#0b1026', moon: '#8fa6e0', light: '#4c5470', dust: 0.0018 });
biome('moth_meadow', { fog: '#262f56', sky: '#0e1430', moon: '#9db4ea', light: '#535c7a', dust: 0.0012 });
write(NS, 'tags/worldgen/biome/is_silkwood', { values: BIOMES.map(id) });
for (const t of ['is_end', 'has_structure/end_city']) addToTag('worldgen/biome/' + t, BIOMES.map(id));

// ---------- Orte (Formeln in SilkwoodStructure) ----------
const uni = (min, max) => ({ type: M('uniform'), min, max });
const item = (name, weight, lo, hi, ...extra) => ({ type: M('item'), name, weight, modifier: [{ type: M('set_count'), count: uni(lo, hi) }, ...extra] });
const nothing = weight => ({ type: M('empty'), weight });
const chest = (name, pools) => write(NS, 'loot_table/chests/' + name, { type: M('chest'), pools, random_sequence: id('chests/' + name) });
const levels = (lo, hi) => ({ type: M('enchant_with_levels'), levels: uni(lo, hi), options: '#' + M('on_random_loot') });
const lantern = (weight, none) => ({ rolls: 1, entries: [item(id('cocoon_lantern'), weight, 1, 1), nothing(none)] });
chest('cocooned_tower', [lantern(1, 5),
  { rolls: uni(3, 6), entries: [item(id('moon_silk'), 12, 3, 9), item(id('beetle_plate'), 8, 1, 3), item(M('iron_ingot'), 8, 3, 7), item(M('gold_ingot'), 8, 2, 6), item(M('ender_pearl'), 6, 1, 3), item(id('silk_rope'), 6, 1, 2),
    item(id('wing_case'), 5, 1, 2), item(M('diamond'), 4, 1, 4), item(M('chorus_fruit'), 6, 2, 6), item(M('emerald'), 3, 2, 5)] },
  { rolls: 1, entries: [item(M('iron_chestplate'), 2, 1, 1, levels(15, 30)), item(M('iron_sword'), 2, 1, 1, levels(15, 30)), item(M('book'), 3, 1, 1, levels(15, 30)), nothing(4)] }]);
chest('cocooned_tower_top', [lantern(2, 3),
  { rolls: uni(3, 5), entries: [item(M('diamond'), 10, 2, 6), item(id('beetle_plate'), 10, 2, 5), item(id('moon_silk'), 8, 6, 14), item(M('gold_ingot'), 8, 4, 10), item(M('golden_apple'), 4, 1, 2), item(M('ender_pearl'), 6, 2, 4)] },
  { rolls: uni(1, 2), entries: [item(M('diamond_chestplate'), 2, 1, 1, levels(20, 39)), item(M('diamond_leggings'), 2, 1, 1, levels(20, 39)), item(M('diamond_helmet'), 2, 1, 1, levels(20, 39)), item(M('diamond_boots'), 2, 1, 1, levels(20, 39)),
    item(M('diamond_sword'), 2, 1, 1, levels(20, 39)), item(M('diamond_pickaxe'), 2, 1, 1, levels(20, 39)), item(M('book'), 4, 1, 1, levels(25, 39))] }]);
chest('beetle_burrow', [lantern(1, 7),
  { rolls: uni(3, 6), entries: [item(id('beetle_plate'), 12, 1, 4), item(M('ender_pearl'), 9, 1, 3), item(id('moon_silk'), 8, 2, 6), item(M('chorus_fruit'), 8, 3, 9), item(M('gold_nugget'), 8, 6, 20), item(id('chitin_tiles'), 7, 6, 16),
    item(M('raw_gold'), 5, 2, 6), item(M('amethyst_shard'), 5, 3, 8), item(M('diamond'), 3, 1, 3), item(id('moonbloom'), 5, 1, 4)] }]);
const place = (name, kind, biomes) => {
  write(NS, 'tags/worldgen/biome/has_structure/' + name, { values: biomes.map(id) });
  write(NS, 'worldgen/structure/' + name, { type: id('silkwood'), kind, biomes: '#' + id('has_structure/' + name), spawn_overrides: {}, step: 'surface_structures', terrain_adaptation: 'none' });
};
place('ring_of_lights', 'ring', BIOMES);
place('cocooned_tower', 'tower', BIOMES);
place('beetle_burrow', 'burrow', ['moth_meadow']);
// Alle drei teilen sich ein Raster, damit sie nie ineinander stehen, und halten Abstand zu Endstädten.
write(NS, 'worldgen/structure_set/silkwood_places', {
  structures: [['ring_of_lights', 4], ['cocooned_tower', 3], ['beetle_burrow', 10]].map(([s, weight]) => ({ structure: id(s), weight })),
  placement: { type: M('random_spread'), spacing: 8, separation: 5, salt: 90211407, exclusion_zone: { other_set: M('end_cities'), chunk_count: 5 } } });
// ---------- Errungenschaften (eigener Reiter) ----------
const inBiomes = biomes => ({ trigger: M('location'), conditions: { player: { type: M('entity_properties'), entity: 'this', predicate: { [M('location')]: { biomes } } } } });
const killed = type => ({ trigger: M('player_killed_entity'), conditions: { entity: { type: M('entity_properties'), entity: 'this', predicate: { [M('entity_type')]: type } } } });
// Vom Mod selbst vergeben (SilkAdvancements.award).
const BY_CODE = { trigger: M('impossible') };
for (const a of [
  { name: 'root', icon: id('moon_silk'), when: inBiomes(BIOMES.map(id)) },
  { name: 'hungry_caterpillar', parent: 'root', icon: id('moon_leaves'), when: BY_CODE },
  { name: 'lights_out', parent: 'root', icon: id('dark_dust'), when: BY_CODE },
  { name: 'nobody_home', parent: 'root', icon: id('beetle_plate'), when: killed(id('empty_husk')) },
  { name: 'good_night', parent: 'nobody_home', icon: id('cocoon_lantern'), frame: 'challenge', xp: 150, when: killed(id('night_queen')) },
  { name: 'fresh_air', parent: 'good_night', icon: id('wing_fan'), when: BY_CODE },
]) {
  const key = 'advancements.lostchapters.silkwood.' + a.name;
  const display = { icon: { id: a.icon }, title: { translate: key + '.title' }, description: { translate: key + '.description' } };
  if (a.frame) display.frame = a.frame;
  if (!a.parent) Object.assign(display, { background: id('block/moonwood_planks'), show_toast: true, announce_to_chat: false });
  write(NS, 'advancement/silkwood/' + a.name, { ...(a.parent ? { parent: id('silkwood/' + a.parent) } : {}), criteria: { done: a.when }, display, requirements: [['done']], ...(a.xp ? { rewards: { experience: a.xp } } : {}) });
}
console.log('Weltgenerierung des Seidenwalds geschrieben.');
