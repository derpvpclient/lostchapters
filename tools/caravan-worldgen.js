// Weltgenerierung und Daten des Karawanen-Updates (Dünenmeer, Palmenoase, Felsenschlucht, versunkene Stadt).
// Läuft am Ende von tools/worldgen.js, das auch caravan_surface in die Oberwelt-Regel hängt.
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
const vanilla = file => JSON.parse(fs.readFileSync(path.join(VANILLA, file + '.json'), 'utf8'));
const BIOMES = ['dune_sea', 'palm_oasis', 'painted_gorge'].map(id);
const [DUNES, OASIS, GORGE] = BIOMES;

// ---------- Gelände und Bewuchs: gebaut in CaravanFeature.java ----------
const kind = (name, k, placement) => {
  write(NS, 'worldgen/feature/' + name, { type: id('caravan'), kind: k });
  if (placement) write(NS, 'worldgen/placed_feature/' + name, { feature: id(name), placement });
};
const HERE = [{ type: M('in_square') }, { type: M('heightmap'), heightmap: 'WORLD_SURFACE_WG' }, { type: M('biome') }];
const one_in = chance => ({ type: M('rarity_filter'), chance });
// Je Chunk einmal und ohne Biomfilter: der Übergang läuft über die Biomgrenze hinaus.
kind('dunes', 'dunes', []);
kind('gorge', 'gorge', []);
kind('date_palm', 'palm', [one_in(6), ...HERE]);
kind('ostrich_nest', 'nest', [one_in(90), ...HERE]);
kind('petroglyphs', 'petroglyphs', [one_in(3), ...HERE]);

// ---------- Biome ----------
const group = (type, lo, hi, weight) => ({ type, count: lo === hi ? lo : { type: M('uniform'), min_inclusive: lo, max_inclusive: hi }, weight });
const HERDS = [group(id('load_giant'), 2, 3, 5), group(id('ostrich'), 2, 4, 8), group(id('jerboa'), 2, 3, 9), group(M('camel'), 1, 1, 1)];
function biome(name, o) {
  const b = vanilla('biome/desert');
  Object.assign(b.attributes, { 'minecraft:visual/sky_color': o.sky, 'minecraft:visual/fog_color': o.fog });
  const spawns = b.attributes['minecraft:gameplay/natural_mob_spawns'].argument.spawns_by_category;
  spawns.creature = o.creatures;
  spawns.monster = [...spawns.monster.filter(m => m.type !== M('slime')), group(id('sand_scorpion'), 1, 2, o.scorpions)];
  if (o.water) b.effects = { ...b.effects, water_color: o.water, grass_color: '#8db44e', foliage_color: '#86ad48' };
  b.features[0] = o.ground;
  b.features[4] = o.wells ? b.features[4] : [];
  b.features[9] = [...o.own.map(id), ...b.features[9].filter(f => !o.drop.map(M).includes(f))];
  b.attributes = Object.fromEntries(Object.keys(b.attributes).sort().map(k => [k, b.attributes[k]]));
  write(NS, 'worldgen/biome/' + name, b);
}
const BUSHY = ['patch_grass_badlands', 'patch_dry_grass_desert', 'patch_sugar_cane_desert', 'patch_pumpkin'];
biome('dune_sea', { sky: '#7fb6ec', fog: '#ecd9b0', creatures: HERDS, scorpions: 60, ground: [id('dunes')], own: ['ostrich_nest'], drop: [...BUSHY, 'patch_cactus_desert', 'flower_default'] });
biome('painted_gorge', { sky: '#78b0e6', fog: '#e6bd97', creatures: [group(id('jerboa'), 2, 4, 10), group(id('ostrich'), 1, 3, 4)], scorpions: 80, ground: [id('gorge')], own: ['date_palm', 'petroglyphs'], drop: ['patch_pumpkin', 'patch_sugar_cane_desert', 'flower_default'] });
biome('palm_oasis', { sky: '#7ab9e8', fog: '#e8e0bd', water: '#38b4bb', creatures: [group(id('jerboa'), 1, 3, 10), group(M('camel'), 1, 1, 3), group(M('rabbit'), 2, 3, 4)], scorpions: 15, ground: [], own: [], drop: ['patch_cactus_desert', 'patch_dead_bush_2', 'patch_pumpkin'] });

write(NS, 'tags/worldgen/biome/caravan_land', { values: [...BIOMES, M('desert')] });
for (const t of ['is_overworld', 'stronghold_biased_to', 'spawns_warm_variant_farm_animals', 'spawns_warm_variant_frogs', 'spawns_gold_rabbits', 'has_structure/trial_chambers', 'has_structure/mineshaft', 'has_structure/ruined_portal_desert'])
  addToTag('minecraft', 'worldgen/biome/' + t, BIOMES);
addToTag(NS, 'worldgen/biome/sandstorms', BIOMES);

// ---------- Oberfläche ----------
const block = s => ({ type: M('block'), result_state: s });
const cond = (c, then) => ({ type: M('condition'), if_true: c, then_run: then });
const seq = (...s) => ({ type: M('sequence'), sequence: s });
const biomeIs = list => ({ type: M('biome'), biome_is: list });
const depth = range => ({ type: M('stone_depth'), add_surface_depth: true, offset: 0, secondary_depth_range: range, surface_type: 'floor' });
// Unter Überhängen Stein statt Sand, sonst fällt er herunter.
const CEILING = { type: M('stone_depth'), add_surface_depth: false, offset: 0, secondary_depth_range: 0, surface_type: 'ceiling' };
const ground = (sand, stone) => seq(cond(CEILING, block(stone)), cond(depth(0), block(sand)), cond(depth(25), block(stone)));
write(NS, 'worldgen/material_rule/caravan_surface', seq(
  cond(biomeIs([DUNES, OASIS]), ground(M('sand'), M('sandstone'))),
  cond(biomeIs([GORGE]), ground(M('red_sand'), M('red_sandstone')))));

// ---------- Beute der Wesen ----------
const looting = { type: M('enchanted_count_increase'), count: { type: M('uniform'), min: 0, max: 1 }, enchantment: M('looting') };
const smelt = JSON.parse(fs.readFileSync(path.join(ROOT, NS, 'loot_table/entities/monitor_lizard.json'), 'utf8')).pools[0].entries[0].modifier.find(m => m.type === M('furnace_smelt'));
const uni = (min, max) => ({ type: M('uniform'), min, max });
const drop = (item, min, max, ...more) => ({ rolls: 1, entries: [{ type: M('item'), name: item, modifier: [{ type: M('set_count'), count: uni(min, max) }, looting, ...more] }] });
const rare = (item, chance, per) => ({ rolls: 1, entries: [{ type: M('item'), name: item }], condition: { type: M('all_of'), terms: [{ type: M('killed_by_player') },
  { type: M('random_chance_with_enchanted_bonus'), enchantment: M('looting'), unenchanted_chance: chance, enchanted_chance: { type: M('linear'), base: chance + per, per_level_above_first: per } }] } });
const loot = (name, pools) => write(NS, 'loot_table/entities/' + name, { type: M('entity'), pools, random_sequence: id('entities/' + name) });
loot('load_giant', [drop(id('raw_giant_haunch'), 3, 5, smelt), drop(M('leather'), 3, 6), drop(id('shaggy_wool'), 2, 4)]);
loot('ostrich', [drop(id('raw_ostrich'), 1, 2, smelt), drop(M('feather'), 1, 3)]);
loot('jerboa', [drop(id('raw_jerboa'), 1, 1, smelt)]);
loot('jar_crawler', [drop(M('brick'), 0, 2), drop(M('gold_nugget'), 1, 4), rare(M('emerald'), 0.12, 0.04)]);
loot('sand_scorpion', [drop(id('scorpion_stinger'), 0, 1), rare(id('scorpion_tail'), 0.1, 0.04)]);
loot('caravan_trader', []);

// ---------- Krüge, Funde, Truhen ----------
const item = (name, weight, lo, hi, ...extra) => ({ type: M('item'), name, weight, modifier: [{ type: M('set_count'), count: uni(lo, hi) }, ...extra] });
const nothing = weight => ({ type: M('empty'), weight });
const table = (type, name, pools) => write(NS, 'loot_table/' + name, { type: M(type), pools, random_sequence: id(name) });
table('block', 'gameplay/clay_jar', [{ rolls: 1, entries: [item(M('gold_nugget'), 10, 2, 6), item(id('dates'), 10, 1, 3), item(M('brick'), 8, 1, 3), item(M('arrow'), 6, 2, 5), item(M('emerald'), 4, 1, 2), item(M('gold_ingot'), 3, 1, 2),
  item(M('lapis_lazuli'), 4, 2, 5), item(M('string'), 5, 1, 3), item(M('experience_bottle'), 1, 1, 2), nothing(12)] }]);
table('block', 'gameplay/clay_jar_crank', [{ rolls: 1, entries: [{ type: M('item'), name: id('sluice_crank') }] }]);
table('gift', 'gameplay/jerboa_digging', [{ rolls: 1, entries: [item(M('gold_nugget'), 12, 1, 3), item(M('bone'), 8, 1, 1), item(M('flint'), 8, 1, 1), item(id('date_palm_sapling'), 5, 1, 1), item(M('emerald'), 3, 1, 1), item(M('beetroot_seeds'), 6, 1, 2),
  item(M('prismarine_shard'), 4, 1, 1), item(M('diamond'), 1, 1, 1)] }]);
const enchanted = { type: M('enchant_randomly'), options: '#' + M('on_random_loot') };
table('chest', 'chests/sunken_city', [
  { rolls: uni(3, 6), entries: [item(M('gold_ingot'), 12, 2, 7), item(M('emerald'), 10, 1, 5), item(id('dates'), 10, 2, 6), item(M('lapis_lazuli'), 8, 3, 9), item(id('ornate_turquoise_tiles'), 8, 4, 12), item(M('diamond'), 4, 1, 3),
    item(M('string'), 6, 2, 6), item(M('spyglass'), 3, 1, 1), item(id('blue_sun_sail'), 5, 2, 5)] },
  { rolls: 1, entries: [item(M('book'), 5, 1, 1, enchanted), item(M('golden_apple'), 3, 1, 1), item(M('saddle'), 3, 1, 1), item(id('scorpion_tail'), 2, 1, 1), nothing(4)] }]);

// ---------- Handel: je Oase andere Waren ----------
const EM = M('emerald');
const trade = (set, wants, gives, uses = 8) => {
  const name = `${set}/${wants[0] === EM ? 'sell' : 'buy'}_${(wants[0] === EM ? gives[0] : wants[0]).split(':')[1]}`;
  write(NS, 'villager_trade/' + name, { gives: { id: gives[0], count: gives[1] }, max_uses: uses, reputation_discount: 0.05, wants: { id: wants[0], count: wants[1] } });
  return id(name);
};
const goods = (set, amount, offers) => {
  write(NS, 'tags/villager_trade/' + set, { values: offers.map(o => trade(set, ...o)) });
  write(NS, 'trade_set/' + set, { amount, random_sequence: id('trade_set/' + set), trades: '#' + id(set) });
};
const sells = (price, what, n = 1, uses) => [[EM, price], [what, n], uses];
const buys = (what, n, uses = 16) => [[what, n], [EM, 1], uses];
// Stoffe
goods('caravan_goods_0', 4, [sells(2, id('red_sun_sail'), 4), sells(2, id('blue_sun_sail'), 4), sells(2, id('yellow_sun_sail'), 4), sells(3, id('shaggy_wool'), 2), sells(2, id('shaggy_carpet'), 3), sells(2, M('lead'), 2), sells(6, M('saddle'), 1, 3)]);
// Garten
goods('caravan_goods_1', 4, [sells(3, id('date_palm_sapling')), sells(1, id('dates'), 5), sells(2, M('bamboo'), 3), sells(3, M('cocoa_beans'), 4), sells(4, M('jungle_sapling')), sells(4, M('cherry_sapling')), sells(3, M('sea_pickle'), 2)]);
// Töpfer und Steinmetz
goods('caravan_goods_2', 4, [sells(1, id('turquoise_tiles'), 8), sells(2, id('ornate_turquoise_tiles'), 4), sells(1, id('clay_jar'), 2), sells(1, id('canal_tile'), 4), sells(1, id('wind_lattice'), 6), sells(1, M('terracotta'), 8), sells(4, M('glowstone'), 4)]);
// Fernes und Seltenes
goods('caravan_goods_3', 4, [sells(16, id('sand_sailer'), 1, 2), sells(5, M('ender_pearl'), 1, 6), sells(6, M('spyglass'), 1, 2), sells(4, M('compass'), 1, 4), sells(14, M('name_tag'), 1, 3), sells(9, id('ostrich_egg'), 1, 2), sells(3, M('amethyst_shard'), 4), sells(12, id('scorpion_tail'), 1, 2)]);
goods('caravan_common', 3, [buys(M('leather'), 5), buys(id('scorpion_stinger'), 2), buys(M('wheat'), 16), buys(M('gold_ingot'), 3), buys(M('paper'), 18), buys(M('sweet_berries'), 12)]);

// ---------- Tags für Items und Wesen ----------
write(NS, 'tags/item/desert_animal_food', { values: [id('dates')] });
addToTag('minecraft', 'item/meat', ['raw_giant_haunch', 'cooked_giant_haunch', 'raw_ostrich', 'cooked_ostrich', 'raw_jerboa', 'cooked_jerboa'].map(id));
addToTag('minecraft', 'entity_type/arthropod', [id('sand_scorpion')]);
for (const t of ['item/enchantable/weapon', 'item/enchantable/durability', 'item/enchantable/sharp_weapon']) addToTag('minecraft', t, [id('stinger_whip')]);

// ---------- Bauwerke (Formeln in CaravanStructure) ----------
const place = (name, city, biomes, spacing, separation, salt, more) => {
  write(NS, 'tags/worldgen/biome/has_structure/' + name, { values: biomes });
  write(NS, 'worldgen/structure/' + name, { type: id('caravan_station'), city, biomes: '#' + id('has_structure/' + name), spawn_overrides: {}, step: 'surface_structures', terrain_adaptation: 'none' });
  write(NS, 'worldgen/structure_set/' + name, { structures: [{ structure: id(name), weight: 1 }], placement: { type: M('random_spread'), spacing, separation, salt, ...more } });
};
place('sunken_city', true, [DUNES, GORGE, M('desert')], 26, 12, 58120411);
place('palm_oasis', false, [DUNES, GORGE, M('desert')], 14, 6, 58120412, { exclusion_zone: { other_set: id('sunken_city'), chunk_count: 6 } });
write(NS, 'tags/worldgen/structure/caravan_stations', { values: ['palm_oasis', 'sunken_city'].map(id) });

// ---------- Errungenschaften (eigener Reiter) ----------
const inBiomes = biomes => ({ trigger: M('location'), conditions: { player: { type: M('entity_properties'), entity: 'this', predicate: { [M('location')]: { biomes } } } } });
// Vom Mod selbst vergeben (CaravanAdvancements.award).
const BY_CODE = { trigger: M('impossible') };
for (const a of [
  { name: 'root', icon: id('dates'), when: inBiomes(BIOMES) },
  { name: 'hitched_ride', parent: 'root', icon: id('shaggy_wool') },
  { name: 'next_stop_home', parent: 'hitched_ride', icon: id('caravan_bell'), frame: 'goal' },
  { name: 'looked_closer', parent: 'root', icon: id('date_palm_sapling') },
  { name: 'water_marches', parent: 'root', icon: id('sluice_crank') },
  { name: 'out_of_the_sand', parent: 'water_marches', icon: id('ornate_turquoise_tiles'), frame: 'challenge', xp: 100 },
  { name: 'not_all_jars', parent: 'water_marches', icon: id('clay_jar') },
  { name: 'dusted_off', parent: 'root', icon: id('stinger_whip') },
  { name: 'terror_of_the_dunes', parent: 'root', icon: id('sand_sailer'), frame: 'challenge', xp: 50 },
]) {
  const key = 'advancements.lostchapters.caravan.' + a.name;
  const display = { icon: { id: a.icon }, title: { translate: key + '.title' }, description: { translate: key + '.description' } };
  if (a.frame) display.frame = a.frame;
  if (!a.parent) Object.assign(display, { background: id('block/turquoise_tiles'), show_toast: true, announce_to_chat: false });
  write(NS, 'advancement/caravan/' + a.name, { ...(a.parent ? { parent: id('caravan/' + a.parent) } : {}), criteria: { done: a.when || BY_CODE }, display, requirements: [['done']], ...(a.xp ? { rewards: { experience: a.xp } } : {}) });
}
console.log('Karawanen-Weltgenerierung geschrieben.');
