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

// Moos, Runensteine, Statuen und Trollhöhlen (Java: fjord/world/SiteFeature).
const site = (kind, placement) => {
  write(NS, 'worldgen/feature/fjord_' + kind, { type: id('fjord_site'), kind });
  write(NS, 'worldgen/placed_feature/fjord_' + kind, { feature: id('fjord_' + kind), placement: [...placement, { type: M('biome') }] });
};
const rare = chance => [{ type: M('rarity_filter'), chance }, { type: M('in_square') }, { type: M('heightmap'), heightmap: 'OCEAN_FLOOR_WG' }];
site('moss', [{ type: M('count'), count: 2 }, { type: M('in_square') }, { type: M('heightmap'), heightmap: 'OCEAN_FLOOR_WG' }]);
site('runes', rare(9));
site('statue', rare(30));
site('den', rare(2));

// ---------- Bootshäuser ----------
write(NS, 'worldgen/structure/boathouse', { type: id('boathouse'), biomes: '#' + id('has_structure/boathouse'), spawn_overrides: {}, step: 'surface_structures', terrain_adaptation: 'none' });
write(NS, 'worldgen/structure_set/boathouse', { structures: [{ structure: id('boathouse'), weight: 1 }], placement: { type: M('random_spread'), spacing: 5, separation: 2, salt: 31420759 } });
write(NS, 'tags/worldgen/biome/has_structure/boathouse', { values: [FJORD] });

// ---------- Biom ----------
const group = (type, lo, hi, weight) => ({ type, count: lo === hi ? lo : { type: M('uniform'), min_inclusive: lo, max_inclusive: hi }, weight });
const b = read(path.join(VANILLA, 'biome/taiga.json'));
const spawns = b.attributes['minecraft:gameplay/natural_mob_spawns'].argument.spawns_by_category;
spawns.creature = [group(id('reindeer'), 3, 5, 12), group(M('sheep'), 2, 4, 4), group(M('rabbit'), 2, 3, 4), group(M('fox'), 1, 2, 3)];
spawns.water_creature = [group(id('orca'), 2, 4, 5), group(M('squid'), 1, 3, 3)];
spawns.water_ambient = [group(M('cod'), 3, 6, 10), group(M('salmon'), 2, 5, 15)];
b.attributes['minecraft:visual/sky_color'] = '#84adf5';
b.attributes['minecraft:visual/fog_color'] = '#c3d6ec';
b.attributes['minecraft:visual/water_fog_color'] = '#0b2a45';
b.effects = { ...b.effects, water_color: '#2a64a8', grass_color: '#6fae58', foliage_color: '#5a9a55' };
b.features[0] = [id('fjord_rock')];
b.features[4] = [...(b.features[4] || []), id('fjord_den')];
// Erde, Granit und Sand sähen in den blanken Wänden wie Flicken aus.
const PATCHES = ['ore_dirt', 'ore_granite_upper', 'ore_diorite_upper', 'disk_sand', 'disk_clay'].map(M);
b.features[6] = b.features[6].filter(f => !PATCHES.includes(f));
b.features[8] = [...b.features[8], id('fjord_waterfalls')];
b.features[9] = [M('glow_lichen'), M('patch_large_fern'), id('fjord_trees'), id('fjord_birches'), M('flower_default'), M('patch_grass_taiga_2'), M('brown_mushroom_taiga'), M('red_mushroom_taiga'), M('patch_berry_common'), M('seagrass_cold'), M('kelp_cold'), id('fjord_runes'), id('fjord_statue'), id('fjord_moss')];
// Kühl, aber eisfrei: Schnee liegt erst hoch oben auf den Wänden.
b.temperature = 0.195;
b.downfall = 0.8;
b.attributes = Object.fromEntries(Object.keys(b.attributes).sort().map(k => [k, b.attributes[k]]));
write(NS, 'worldgen/biome/fjord', b);
for (const t of ['is_overworld', 'has_structure/trial_chambers', 'has_structure/mineshaft', 'stronghold_biased_to']) addToTag('minecraft', 'worldgen/biome/' + t, [FJORD]);

// ---------- Beute ----------
const uni = (min, max) => ({ type: M('uniform'), min, max });
const item = (name, weight, min, max) => ({ type: M('item'), name, weight, modifier: [{ type: M('set_count'), count: uni(min, max) }] });
const looting = { type: M('enchanted_count_increase'), count: uni(0, 1), enchantment: M('looting') };
const smelt = read(path.join(ROOT, NS, 'loot_table/entities/monitor_lizard.json')).pools[0].entries[0].modifier.find(m => m.type === M('furnace_smelt'));
const drop = (name, min, max, ...more) => ({ rolls: 1, entries: [{ type: M('item'), name, modifier: [{ type: M('set_count'), count: uni(min, max) }, looting, ...more] }] });
const entity = (name, ...pools) => write(NS, 'loot_table/entities/' + name, { type: M('entity'), random_sequence: id('entities/' + name), pools });
entity('reindeer', drop(id('raw_reindeer'), 1, 3, smelt), drop(M('leather'), 0, 2));
entity('orca', drop(id('raw_orca'), 2, 4, smelt));
entity('troll', drop(id('troll_moss'), 2, 5), drop(M('mossy_cobblestone'), 1, 4), drop(M('emerald'), 0, 2));
const chest = (name, ...pools) => write(NS, 'loot_table/chests/' + name, { type: M('chest'), random_sequence: id('chests/' + name), pools: pools.map(([a, b, ...entries]) => ({ rolls: uni(a, b), entries })) });
chest('boathouse',
  [3, 5, item(M('cod'), 10, 2, 5), item(M('salmon'), 10, 2, 5), item(M('string'), 8, 2, 6), item(M('spruce_planks'), 8, 4, 12), item(M('coal'), 8, 2, 6), item(M('sweet_berries'), 6, 2, 6), item(M('white_wool'), 6, 1, 4)],
  [2, 3, item(id('troll_moss'), 10, 2, 5), item(M('lapis_lazuli'), 8, 2, 5), item(M('iron_ingot'), 8, 1, 4), item(M('lead'), 6, 1, 2), item(M('red_dye'), 5, 1, 3), item(M('blue_dye'), 5, 1, 3), item(M('fishing_rod'), 4, 1, 1)],
  [1, 2, item(M('saddle'), 6, 1, 1), item(id('rune_stone'), 6, 1, 1), item(M('emerald'), 6, 1, 3), item(M('name_tag'), 4, 1, 1), item(M('compass'), 3, 1, 1), item(M('diamond'), 1, 1, 1)]);
chest('troll_den',
  [2, 4, item(M('bone'), 10, 2, 6), item(M('leather'), 8, 1, 4), item(id('raw_reindeer'), 6, 1, 3), item(M('gold_nugget'), 8, 3, 9), item(id('troll_moss'), 8, 1, 4), item(M('rotten_flesh'), 5, 1, 4)],
  [2, 4, item(M('gold_ingot'), 10, 1, 4), item(M('iron_ingot'), 10, 2, 5), item(M('emerald'), 8, 1, 4), item(M('amethyst_shard'), 6, 2, 5), item(M('lapis_lazuli'), 6, 2, 6), item(M('iron_sword'), 4, 1, 1), item(M('iron_helmet'), 4, 1, 1)],
  [1, 1, item(M('diamond'), 6, 1, 3), item(M('golden_apple'), 5, 1, 1), item(M('saddle'), 5, 1, 1), item(M('goat_horn'), 3, 1, 1), item(M('experience_bottle'), 5, 2, 5)]);

// ---------- Tags ----------
write(NS, 'tags/item/reindeer_food', { values: [id('troll_moss')] });
for (const [t, v] of [['can_equip_saddle', ['reindeer']], ['powder_snow_walkable_mobs', ['reindeer']], ['cannot_be_pushed_onto_boats', ['orca', 'troll', 'troll_statue']], ['can_turn_in_boats', []], ['aquatic', ['orca']], ['can_breathe_under_water', ['orca']]])
  if (v.length) addToTag('minecraft', 'entity_type/' + t, v.map(id));
addToTag('minecraft', 'item/meat', ['raw_reindeer', 'cooked_reindeer', 'raw_orca', 'cooked_orca'].map(id));
addToTag('minecraft', 'item/boats', [id('longship')]);

// ---------- Errungenschaften ----------
const BY_CODE = { trigger: M('impossible') };
for (const a of [
  { name: 'root', icon: id('rune_stone'), when: { trigger: M('location'), conditions: { player: { type: M('entity_properties'), entity: 'this', predicate: { [M('location')]: { biomes: FJORD } } } } } },
  { name: 'runes', parent: 'root', icon: id('rune_stone') },
  { name: 'statue', parent: 'runes', icon: id('troll_statue'), frame: 'goal', xp: 50 },
  { name: 'moved_statue', parent: 'statue', icon: M('iron_pickaxe') },
  { name: 'troll', parent: 'runes', icon: id('troll_moss'), frame: 'goal', xp: 50 },
  { name: 'sleigh_ride', parent: 'root', icon: M('saddle') },
  { name: 'red_nose', parent: 'sleigh_ride', icon: M('name_tag') },
  { name: 'set_sail', parent: 'root', icon: id('longship') },
  { name: 'escort', parent: 'set_sail', icon: M('salmon') },
  { name: 'full_ship', parent: 'set_sail', icon: M('white_banner'), frame: 'challenge', xp: 80 },
]) {
  const key = 'advancements.lostchapters.fjord.' + a.name;
  const display = { icon: { id: a.icon }, title: { translate: key + '.title' }, description: { translate: key + '.description' } };
  if (a.frame) display.frame = a.frame;
  if (!a.parent) Object.assign(display, { background: M('block/spruce_planks'), show_toast: true, announce_to_chat: false });
  write(NS, 'advancement/fjord/' + a.name, { ...(a.parent ? { parent: id('fjord/' + a.parent) } : {}), criteria: { done: a.when || BY_CODE }, display, requirements: [['done']], ...(a.xp ? { rewards: { experience: a.xp } } : {}) });
}
console.log('Fjord-Weltgenerierung geschrieben.');
