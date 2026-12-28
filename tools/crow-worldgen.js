// Weltgenerierung und Daten des Krähenfelder-Updates (Krähenfelder, verlassene Höfe, Beute, Errungenschaften).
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
const FIELDS = id('crow_fields');

// ---------- Bewuchs: gebaut in CrowFeature.java ----------
const surface = (...first) => [...first, { type: M('in_square') }, { type: M('heightmap'), heightmap: 'WORLD_SURFACE_WG' }, { type: M('biome') }];
for (const [name, kind, placement] of [
  ['wild_grain', 'grain', []],
  ['old_field', 'old_field', surface({ type: M('rarity_filter'), chance: 9 })],
  ['nest_tree', 'nest_tree', surface({ type: M('rarity_filter'), chance: 14 })],
]) {
  write(NS, 'worldgen/feature/' + name, { type: FIELDS, kind });
  write(NS, 'worldgen/placed_feature/' + name, { feature: id(name), placement });
}
write(NS, 'worldgen/feature/crow_fields_trees', { type: M('random_selector'), default: M('yellow_poplar_leaf_litter'), features: [{ chance: 0.45, feature: M('orange_poplar_leaf_litter') }] });
write(NS, 'worldgen/placed_feature/crow_fields_trees', { feature: id('crow_fields_trees'), placement: [
  { type: M('rarity_filter'), chance: 3 }, { type: M('in_square') }, { type: M('surface_water_depth_filter'), max_water_depth: 0 }, { type: M('heightmap'), heightmap: 'OCEAN_FLOOR' }, { type: M('biome') }] });
const pumpkins = JSON.parse(fs.readFileSync(path.join(VANILLA, 'placed_feature/patch_pumpkin.json'), 'utf8'));
pumpkins.placement[0].chance = 24;
pumpkins.placement.find(p => p.type === M('count')).count = 32;
write(NS, 'worldgen/placed_feature/crow_fields_pumpkins', pumpkins);

// ---------- Biom ----------
const group = (type, lo, hi, weight) => ({ type, count: lo === hi ? lo : { type: M('uniform'), min_inclusive: lo, max_inclusive: hi }, weight });
const b = JSON.parse(fs.readFileSync(path.join(VANILLA, 'biome/plains.json'), 'utf8'));
const spawns = b.attributes['minecraft:gameplay/natural_mob_spawns'].argument.spawns_by_category;
spawns.creature = [group(id('crow'), 3, 5, 24), group(M('rabbit'), 2, 3, 6), group(M('fox'), 1, 2, 4), group(M('sheep'), 2, 4, 6)];
spawns.monster = [group(id('strawman'), 1, 1, 45), ...spawns.monster.filter(m => m.type !== M('zombie_horse'))];
b.attributes['minecraft:visual/sky_color'] = '#8a90d8';
b.attributes['minecraft:visual/fog_color'] = '#d9c9c4';
b.effects = { ...b.effects, grass_color: '#c9a94a', foliage_color: '#c08f35', dry_foliage_color: '#b5732c' };
b.features[9] = [M('glow_lichen'), id('crow_fields_trees'), id('nest_tree'), id('old_field'), id('wild_grain'), M('patch_bush'), M('patch_grass_plain'), id('crow_fields_pumpkins'), M('brown_mushroom_normal'), M('patch_sugar_cane')];
b.temperature = 0.6;
b.downfall = 0.35;
b.attributes = Object.fromEntries(Object.keys(b.attributes).sort().map(k => [k, b.attributes[k]]));
write(NS, 'worldgen/biome/crow_fields', b);
for (const t of ['is_overworld', 'has_structure/trial_chambers', 'has_structure/mineshaft', 'stronghold_biased_to']) addToTag('minecraft', 'worldgen/biome/' + t, [FIELDS]);

// ---------- Verlassene Höfe (Bauplan in FarmPlan.java) ----------
write(NS, 'tags/worldgen/biome/has_structure/abandoned_farm', { values: [FIELDS] });
write(NS, 'worldgen/structure/abandoned_farm', { type: id('abandoned_farm'), biomes: '#' + id('has_structure/abandoned_farm'), spawn_overrides: {}, step: 'surface_structures', terrain_adaptation: 'none' });
write(NS, 'worldgen/structure_set/abandoned_farm', { structures: [{ structure: id('abandoned_farm'), weight: 1 }], placement: { type: M('random_spread'), spacing: 11, separation: 5, salt: 51730926 } });

// ---------- Beute ----------
const looting = { type: M('enchanted_count_increase'), count: { type: M('uniform'), min: 0, max: 1 }, enchantment: M('looting') };
const smelt = JSON.parse(fs.readFileSync(path.join(ROOT, NS, 'loot_table/entities/monitor_lizard.json'), 'utf8')).pools[0].entries[0].modifier.find(m => m.type === M('furnace_smelt'));
const uni = (min, max) => ({ type: M('uniform'), min, max });
const drop = (item, min, max, ...more) => ({ rolls: 1, entries: [{ type: M('item'), name: item, modifier: [{ type: M('set_count'), count: uni(min, max) }, looting, ...more] }] });
write(NS, 'loot_table/entities/crow', { type: M('entity'), pools: [drop(id('raw_crow'), 1, 1, smelt), drop(M('feather'), 0, 2)], random_sequence: id('entities/crow') });
const byPlayer = { type: M('killed_by_player') };
write(NS, 'loot_table/entities/strawman', { type: M('entity'), pools: [drop(M('wheat'), 1, 3), drop(M('stick'), 0, 2), drop(M('string'), 0, 1),
  { rolls: 1, entries: [{ type: M('item'), name: id('straw_hat'), condition: { type: M('all_of'), terms: [byPlayer, { type: M('random_chance'), chance: 0.12 }] } }] }], random_sequence: id('entities/strawman') });

const item = (name, weight, lo, hi, ...extra) => ({ type: M('item'), name, weight, modifier: [{ type: M('set_count'), count: uni(lo, hi) }, ...extra] });
const table = (type, name, pools) => write(NS, 'loot_table/' + name, { type: M(type), pools, random_sequence: id(name) });
// Was Krähen so finden: meist Krimskrams, manchmal etwas Glitzerndes.
table('gift', 'gameplay/crow_finds', [{ rolls: 1, entries: [item(M('pumpkin_seeds'), 10, 1, 3), item(M('beetroot_seeds'), 10, 1, 3), item(M('string'), 8, 1, 2), item(M('iron_nugget'), 12, 2, 5), item(M('gold_nugget'), 10, 2, 5), item(M('copper_nugget'), 10, 2, 6),
  item(M('flint'), 6, 1, 2), item(M('amethyst_shard'), 6, 1, 2), item(M('lapis_lazuli'), 5, 1, 3), item(M('raw_copper'), 5, 1, 2), item(M('emerald'), 3, 1, 1), item(M('ender_pearl'), 1, 1, 1), item(M('diamond'), 1, 1, 1)] }]);
table('chest', 'chests/crow_nest', [{ rolls: uni(2, 4), entries: [item(M('gold_nugget'), 12, 2, 7), item(M('iron_nugget'), 12, 2, 7), item(M('copper_nugget'), 10, 2, 7), item(M('emerald'), 6, 1, 2), item(M('amethyst_shard'), 7, 1, 3), item(M('gold_ingot'), 4, 1, 2),
  item(M('lapis_lazuli'), 6, 1, 4), item(M('spyglass'), 1, 1, 1), item(M('clock'), 2, 1, 1), item(M('diamond'), 1, 1, 1)] }]);
table('chest', 'chests/abandoned_farm', [
  { rolls: uni(3, 6), entries: [item(M('wheat'), 12, 3, 10), item(M('wheat_seeds'), 10, 2, 8), item(M('bread'), 8, 1, 3), item(M('carrot'), 6, 1, 4), item(M('potato'), 6, 1, 4), item(M('beetroot_seeds'), 6, 1, 4), item(M('pumpkin_seeds'), 6, 1, 4), item(M('melon_seeds'), 4, 1, 3), item(M('hay_block'), 5, 1, 2)] },
  { rolls: uni(1, 3), entries: [item(id('straw_hat'), 8, 1, 1), item(id('bamboo_wind_chime'), 5, 1, 1), item(id('copper_wind_chime'), 4, 1, 1), item(id('amethyst_wind_chime'), 2, 1, 1), item(M('iron_hoe'), 5, 1, 1), item(M('shears'), 4, 1, 1), item(M('leather_chestplate'), 4, 1, 1),
    item(M('lead'), 4, 1, 1), item(M('saddle'), 3, 1, 1), item(M('name_tag'), 2, 1, 1), item(M('iron_ingot'), 6, 1, 4), item(M('emerald'), 5, 1, 3)] }]);

// ---------- Tags ----------
write(NS, 'tags/item/crow_food', { values: ['wheat_seeds', 'beetroot_seeds', 'melon_seeds', 'pumpkin_seeds', 'torchflower_seeds', 'pitcher_pod'].map(M) });
write(NS, 'tags/item/crow_treats', { values: [M('sweet_berries'), M('glow_berries'), id('cranberries')] });
write(NS, 'tags/item/crow_shinies', { values: ['iron_nugget', 'gold_nugget', 'copper_nugget', 'iron_ingot', 'gold_ingot', 'copper_ingot', 'diamond', 'emerald', 'amethyst_shard', 'lapis_lazuli', 'quartz', 'clock', 'compass', 'spyglass', 'gold_block', 'golden_apple', 'golden_carrot', 'bell', 'ender_pearl', 'nether_star',
  'golden_sword', 'golden_pickaxe', 'golden_axe', 'golden_shovel', 'golden_hoe', 'golden_helmet', 'golden_chestplate', 'golden_leggings', 'golden_boots', 'prismarine_crystals', 'glowstone_dust'].map(M) });
addToTag('minecraft', 'item/meat', ['raw_crow', 'cooked_crow'].map(id));
addToTag('minecraft', 'entity_type/fall_damage_immune', [id('crow')]);

// ---------- Errungenschaften (eigener Reiter) ----------
const BY_CODE = { trigger: M('impossible') }; // vom Mod selbst vergeben (CrowAdvancements.award)
for (const a of [
  { name: 'root', icon: id('wild_grain'), when: { trigger: M('location'), conditions: { player: { type: M('entity_properties'), entity: 'this', predicate: { [M('location')]: { biomes: FIELDS } } } } } },
  { name: 'dress_up', parent: 'root', icon: id('scarecrow') },
  { name: 'strawman', parent: 'dress_up', icon: M('wheat'), frame: 'goal' },
  { name: 'nest_egg', parent: 'root', icon: id('crow_nest') },
  { name: 'tame_crow', parent: 'root', icon: M('wheat_seeds') },
  { name: 'crow_gift', parent: 'tame_crow', icon: M('gold_nugget') },
  { name: 'crow_on_hat', parent: 'tame_crow', icon: id('straw_hat') },
]) {
  const key = 'advancements.lostchapters.crow.' + a.name;
  const display = { icon: { id: a.icon }, title: { translate: key + '.title' }, description: { translate: key + '.description' } };
  if (a.frame) display.frame = a.frame;
  if (!a.parent) Object.assign(display, { background: id('block/straw_thatch'), show_toast: true, announce_to_chat: false });
  write(NS, 'advancement/crow/' + a.name, { ...(a.parent ? { parent: id('crow/' + a.parent) } : {}), criteria: { done: a.when || BY_CODE }, display, requirements: [['done']], ...(a.xp ? { rewards: { experience: a.xp } } : {}) });
}
console.log('Krähenfelder-Weltgenerierung geschrieben.');
