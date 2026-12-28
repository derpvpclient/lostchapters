// Weltgenerierung und Daten des Biberfluss-Updates (Biberfluss, Biberteiche, Otter, Errungenschaften).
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
const RIVER = id('beaver_river');

// ---------- Flussbett und Bewuchs: gebaut in BeaverFeature.java, je Chunk einmal ----------
for (const [name, kind] of [['beaver_river_bed', 'bed'], ['beaver_river_plants', 'plants']]) {
  write(NS, 'worldgen/feature/' + name, { type: id('beaver_river'), kind });
  write(NS, 'worldgen/placed_feature/' + name, { feature: id(name), placement: [] });
}
write(NS, 'worldgen/feature/beaver_river_trees', { type: M('random_selector'), default: M('birch_checked'), features: [
  { chance: 0.25, feature: M('spruce_checked') }, { chance: 0.25, feature: M('oak_checked') }] });
write(NS, 'worldgen/placed_feature/beaver_river_trees', { feature: id('beaver_river_trees'), placement: [
  { type: M('count'), count: 7 }, { type: M('in_square') }, { type: M('surface_water_depth_filter'), max_water_depth: 0 }, { type: M('heightmap'), heightmap: 'OCEAN_FLOOR' }, { type: M('biome') }] });

// ---------- Biom ----------
const group = (type, lo, hi, weight) => ({ type, count: lo === hi ? lo : { type: M('uniform'), min_inclusive: lo, max_inclusive: hi }, weight });
const b = JSON.parse(fs.readFileSync(path.join(VANILLA, 'biome/river.json'), 'utf8'));
const spawns = b.attributes['minecraft:gameplay/natural_mob_spawns'].argument.spawns_by_category;
spawns.creature = [group(id('beaver'), 1, 3, 8), group(M('rabbit'), 2, 3, 4), group(M('fox'), 1, 2, 3)];
spawns.water_creature = [group(id('otter'), 1, 3, 10), group(M('squid'), 1, 2, 1)];
spawns.water_ambient = [group(M('salmon'), 2, 5, 8), group(M('cod'), 1, 3, 2)];
spawns.monster = spawns.monster.map(m => m.type === M('drowned') ? { ...m, weight: 40 } : m);
b.attributes['minecraft:visual/sky_color'] = '#7fb2f2';
b.effects = { ...b.effects, water_color: '#3d8fb8', grass_color: '#6fae4c', foliage_color: '#64a544' };
b.features[0] = [id('beaver_river_bed')];
b.features[6] = b.features[6].filter(f => !f.startsWith(M('disk_')));
b.features[9] = [id('beaver_river_trees'), id('beaver_river_plants'), ...b.features[9].filter(f => ![M('trees_water'), M('seagrass_river'), M('patch_pumpkin')].includes(f))];
b.temperature = 0.45;
b.downfall = 0.8;
b.attributes = Object.fromEntries(Object.keys(b.attributes).sort().map(k => [k, b.attributes[k]]));
write(NS, 'worldgen/biome/beaver_river', b);
for (const t of ['is_overworld', 'is_river', 'has_structure/trial_chambers', 'has_structure/mineshaft', 'stronghold_biased_to']) addToTag('minecraft', 'worldgen/biome/' + t, [RIVER]);

// ---------- Biberteiche (Formeln in BeaverPondStructure) ----------
write(NS, 'tags/worldgen/biome/has_structure/beaver_pond', { values: [RIVER] });
write(NS, 'worldgen/structure/beaver_pond', { type: id('beaver_pond'), biomes: '#' + id('has_structure/beaver_pond'), spawn_overrides: {}, step: 'surface_structures', terrain_adaptation: 'none' });
write(NS, 'worldgen/structure_set/beaver_pond', { structures: [{ structure: id('beaver_pond'), weight: 1 }], placement: { type: M('random_spread'), spacing: 9, separation: 5, salt: 82740319 } });

// ---------- Beute ----------
const looting = { type: M('enchanted_count_increase'), count: { type: M('uniform'), min: 0, max: 1 }, enchantment: M('looting') };
const smelt = JSON.parse(fs.readFileSync(path.join(ROOT, NS, 'loot_table/entities/monitor_lizard.json'), 'utf8')).pools[0].entries[0].modifier.find(m => m.type === M('furnace_smelt'));
const uni = (min, max) => ({ type: M('uniform'), min, max });
const drop = (item, min, max, ...more) => ({ rolls: 1, entries: [{ type: M('item'), name: item, modifier: [{ type: M('set_count'), count: uni(min, max) }, looting, ...more] }] });
write(NS, 'loot_table/entities/otter', { type: M('entity'), pools: [drop(id('raw_otter'), 1, 1, smelt), drop(id('raw_mussel'), 0, 2)], random_sequence: id('entities/otter') });

const item = (name, weight, lo, hi, ...extra) => ({ type: M('item'), name, weight, modifier: [{ type: M('set_count'), count: uni(lo, hi) }, ...extra] });
const table = (type, name, pools) => write(NS, 'loot_table/' + name, { type: M(type), pools, random_sequence: id(name) });
table('gift', 'gameplay/otter_diving', [{ rolls: 1, entries: [item(id('raw_mussel'), 14, 1, 3), item(M('clay_ball'), 10, 2, 5), item(M('iron_nugget'), 10, 2, 6), item(M('gold_nugget'), 8, 2, 5), item(M('flint'), 6, 1, 2), item(M('string'), 5, 1, 2),
  item(M('raw_gold'), 4, 1, 2), item(M('prismarine_crystals'), 3, 1, 2), item(M('emerald'), 3, 1, 1), item(M('lily_pad'), 5, 1, 1), item(M('nautilus_shell'), 2, 1, 1), item(M('diamond'), 1, 1, 1)] }]);
// Was der Fluss so anschwemmt und Biber wegtragen.
table('chest', 'chests/beaver_lodge', [
  { rolls: uni(3, 5), entries: [item(M('stick'), 10, 3, 9), item(M('birch_log'), 10, 2, 5), item(id('alder_bark'), 10, 2, 5), item(id('alder_sapling'), 6, 1, 2), item(M('apple'), 6, 1, 3), item(id('raw_mussel'), 8, 1, 4), item(M('sweet_berries'), 6, 2, 5)] },
  { rolls: uni(1, 3), entries: [item(M('lead'), 6, 1, 1), item(M('fishing_rod'), 6, 1, 1), item(M('leather_boots'), 4, 1, 1), item(M('compass'), 4, 1, 1), item(M('iron_ingot'), 8, 1, 4), item(M('emerald'), 6, 1, 3), item(M('gold_ingot'), 5, 1, 2), item(M('name_tag'), 3, 1, 1),
    item(M('book'), 3, 1, 1, { type: M('enchant_randomly'), options: '#' + M('on_random_loot') })] }]);

// ---------- Tags ----------
write(NS, 'tags/item/otter_food', { values: [id('raw_mussel')] });
addToTag('minecraft', 'item/meat', ['raw_otter', 'cooked_otter'].map(id));
addToTag('minecraft', 'item/boats', [id('log_raft')]);
addToTag('minecraft', 'entity_type/can_breathe_under_water', [id('otter')]);

// ---------- Errungenschaften (eigener Reiter) ----------
const BY_CODE = { trigger: M('impossible') }; // vom Mod selbst vergeben (BeaverAdvancements.award)
for (const a of [
  { name: 'root', icon: id('reeds'), when: { trigger: M('location'), conditions: { player: { type: M('entity_properties'), entity: 'this', predicate: { [M('location')]: { biomes: RIVER } } } } } },
  { name: 'master_builder', parent: 'root', icon: id('beaver_dam'), frame: 'goal' },
  { name: 'own_home', parent: 'master_builder', icon: id('gnawed_birch_log'), frame: 'challenge', xp: 50 },
  { name: 'fishy_friendship', parent: 'root', icon: id('raw_mussel') },
  { name: 'wild_water', parent: 'root', icon: id('log_raft') },
  { name: 'all_aboard', parent: 'wild_water', icon: M('chest') },
]) {
  const key = 'advancements.lostchapters.beaver.' + a.name;
  const display = { icon: { id: a.icon }, title: { translate: key + '.title' }, description: { translate: key + '.description' } };
  if (a.frame) display.frame = a.frame;
  if (!a.parent) Object.assign(display, { background: id('block/beaver_dam_side'), show_toast: true, announce_to_chat: false });
  write(NS, 'advancement/beaver/' + a.name, { ...(a.parent ? { parent: id('beaver/' + a.parent) } : {}), criteria: { done: a.when || BY_CODE }, display, requirements: [['done']], ...(a.xp ? { rewards: { experience: a.xp } } : {}) });
}
console.log('Biberfluss-Weltgenerierung geschrieben.');
