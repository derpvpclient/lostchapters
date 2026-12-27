// Daten für die Versunkene Feste: Beute, Prüfungsspawner, Ausrüstung der Gegner, Weltgenerierung.
// Aufruf: node tools/dungeon-data.js   -> schreibt nach src/main/resources/data
// Je tiefer die Etage, desto mehr und stärkere Gegner und desto bessere Beute.
const fs = require('fs');
const path = require('path');
const ROOT = path.join(__dirname, '..', 'src', 'main', 'resources', 'data');
const NS = 'lostchapters';
function write(file, obj) {
  const f = path.join(ROOT, NS, file + '.json');
  fs.mkdirSync(path.dirname(f), { recursive: true });
  fs.writeFileSync(f, JSON.stringify(obj, null, 2) + '\n');
}
const item = (name, weight, min, max, extra) => {
  const e = { type: 'minecraft:item', name, weight };
  const mods = [];
  if (min) mods.push({ type: 'minecraft:set_count', count: min === max ? min : { type: 'minecraft:uniform', min, max } });
  if (extra) mods.push(extra);
  if (mods.length) e.modifier = mods.length === 1 ? mods[0] : mods;
  return e;
};
const enchant = { type: 'minecraft:enchant_randomly' };
const enchantLevels = lv => ({ type: 'minecraft:enchant_with_levels', levels: lv });
const fix = e => e;
const pool = (rolls, entries) => ({ rolls, entries: entries.map(fix) });
const POOLS = {};
const table = (type, file, pools) => { POOLS[file] = pools; write('loot_table/' + file, { type, pools, random_sequence: NS + ':' + file }); };

// Ganz seltene (Amulett des Lebens, Heil- und Wolkentalisman) gibt es nur von Bossen, nicht hier.
const ARTIFACTS = ['ring_of_strength', 'ring_of_haste', 'ring_of_fortune', 'ring_of_the_miner', 'ring_of_reach', 'amulet_of_the_deep', 'amulet_of_embers', 'fencers_amulet', 'feather_belt', 'giants_belt', 'climbers_belt', 'talisman_of_shadows',
  'endless_steak', 'endless_golden_carrot'];
const artifacts = weight => ARTIFACTS.map(a => item(NS + ':' + a, weight));
// Bücher mit den Feste-Verzauberungen (Stufe 1, im Tresor auch höher).
const BOOKS = [['vampirism', 2], ['thunderstrike', 2], ['wisdom', 3], ['vitality', 2]];
const books = (empty, high) => pool(1, [...BOOKS.map(([e, max]) => item('minecraft:book', 1, 0, 0,
  { type: 'minecraft:set_enchantments', enchantments: { [NS + ':' + e]: high ? { type: 'minecraft:uniform', min: 1, max } : 1 } })),
  { type: 'minecraft:empty', weight: empty }]);

// ---------- Truhen ----------
table('minecraft:chest', 'chests/dungeon_floor_1', [
  pool({ type: 'minecraft:uniform', min: 3, max: 6 }, [
    item('minecraft:bread', 20, 1, 4), item('minecraft:bone', 15, 2, 6), item('minecraft:rotten_flesh', 10, 2, 5),
    item('minecraft:arrow', 15, 4, 10), item('minecraft:torch', 15, 3, 8), item('minecraft:coal', 15, 2, 6),
    item('minecraft:iron_ingot', 10, 1, 3), item('minecraft:gold_ingot', 5, 1, 2), item('minecraft:leather', 10, 1, 3),
    item('minecraft:experience_bottle', 4, 1, 2)]),
  pool(1, [item('minecraft:iron_sword', 3), item('minecraft:chainmail_chestplate', 2), item('minecraft:book', 4, 0, 0, enchant),
    item('minecraft:golden_apple', 1), { type: 'minecraft:empty', weight: 6 }]),
]);
table('minecraft:chest', 'chests/dungeon_floor_2', [
  pool({ type: 'minecraft:uniform', min: 4, max: 7 }, [
    item('minecraft:cooked_beef', 15, 2, 4), item('minecraft:iron_ingot', 20, 2, 5), item('minecraft:gold_ingot', 12, 2, 4),
    item('minecraft:redstone', 10, 3, 8), item('minecraft:lapis_lazuli', 10, 3, 8), item('minecraft:emerald', 6, 1, 3),
    item('minecraft:diamond', 3, 1, 2), item('minecraft:experience_bottle', 8, 2, 4), item('minecraft:arrow', 10, 8, 16)]),
  pool(1, [item('minecraft:iron_chestplate', 3, 0, 0, enchantLevels(15)), item('minecraft:iron_sword', 3, 0, 0, enchantLevels(15)),
    item('minecraft:bow', 3, 0, 0, enchantLevels(15)), item('minecraft:book', 4, 0, 0, enchantLevels(20)), item('minecraft:golden_apple', 3),
    { type: 'minecraft:empty', weight: 4 }]),
  books(44, false),
  // Artefakt: etwa jede vierzigste Truhe.
  pool(1, [...artifacts(1), { type: 'minecraft:empty', weight: 468 }]),
]);
table('minecraft:chest', 'chests/dungeon_floor_3', [
  pool({ type: 'minecraft:uniform', min: 4, max: 8 }, [
    item('minecraft:diamond', 10, 1, 3), item('minecraft:emerald', 12, 2, 5), item('minecraft:gold_ingot', 15, 3, 7),
    item('minecraft:iron_ingot', 15, 3, 7), item('minecraft:experience_bottle', 12, 3, 6), item('minecraft:obsidian', 6, 2, 4),
    item('minecraft:ender_pearl', 6, 1, 3), item('minecraft:golden_carrot', 10, 3, 6)]),
  pool(1, [item('minecraft:diamond_sword', 3, 0, 0, enchantLevels(25)), item('minecraft:diamond_chestplate', 2, 0, 0, enchantLevels(25)),
    item('minecraft:book', 4, 0, 0, enchantLevels(30)), item('minecraft:enchanted_golden_apple', 1), item('minecraft:golden_apple', 4)]),
  books(16, false),
  // Artefakt: etwa jede zwölfte Truhe.
  pool(1, [...artifacts(1), { type: 'minecraft:empty', weight: 132 }]),
]);

// ---------- Tresor ganz unten: jedes zweite Mal ein Artefakt, dazu Schätze ----------
table('minecraft:chest', 'dungeon/vault', [
  pool(1, [...artifacts(1), { type: 'minecraft:empty', weight: 12 }]),
  books(8, true),
  pool({ type: 'minecraft:uniform', min: 2, max: 3 }, [item('minecraft:diamond', 10, 2, 4), item('minecraft:emerald', 10, 4, 8),
    item('minecraft:enchanted_golden_apple', 2), item('minecraft:book', 6, 0, 0, enchantLevels(30)), item('minecraft:experience_bottle', 8, 5, 10)]),
]);

// ---------- Beute aus den Prüfungsspawnern ----------
table('minecraft:chest', 'spawners/dungeon/floor_1', [pool(1, [
  item('minecraft:bread', 3, 2, 4), item('minecraft:arrow', 3, 6, 12), item('minecraft:iron_ingot', 2, 2, 4), item('minecraft:experience_bottle', 2, 1, 3)])]);
table('minecraft:chest', 'spawners/dungeon/floor_2', [pool(1, [
  item('minecraft:cooked_beef', 3, 2, 4), item('minecraft:gold_ingot', 3, 2, 5), item('minecraft:experience_bottle', 3, 2, 4), item('minecraft:golden_apple', 1)])]);
table('minecraft:chest', 'spawners/dungeon/floor_3', [
  pool(1, [item(NS + ':dungeon_key', 1)]),
  pool(1, [item('minecraft:diamond', 2, 1, 2), item('minecraft:experience_bottle', 3, 3, 6), item('minecraft:golden_apple', 2)])]);

// ---------- Ausrüstung der Gegner ----------
const armor = (mat, chance, lv) => ['helmet', 'chestplate', 'leggings', 'boots'].map(p => ({
  rolls: 1, condition: { type: 'minecraft:random_chance', chance },
  entries: [fix(item(`minecraft:${mat}_${p}`, 1, 0, 0, lv ? enchantLevels(lv) : null))] }));
write('loot_table/equipment/dungeon_floor_2', { type: 'minecraft:equipment', random_sequence: NS + ':equipment/dungeon_floor_2', pools: [
  ...armor('iron', 0.5, 0), pool(1, [item('minecraft:iron_sword', 1), item('minecraft:stone_sword', 1)])] });
write('loot_table/equipment/dungeon_floor_3', { type: 'minecraft:equipment', random_sequence: NS + ':equipment/dungeon_floor_3', pools: [
  ...armor('diamond', 0.6, 10), pool(1, [item('minecraft:diamond_sword', 1, 0, 0, enchantLevels(15)), item('minecraft:iron_axe', 1, 0, 0, enchantLevels(10))])] });
write('loot_table/equipment/dungeon_archer_3', { type: 'minecraft:equipment', random_sequence: NS + ':equipment/dungeon_archer_3', pools: [
  ...armor('chainmail', 0.7, 10), pool(1, [item('minecraft:bow', 1, 0, 0, enchantLevels(20))])] });

// ---------- Prüfungsspawner ----------
// Gegner werden pro Etage zäher: mehr Leben, Rüstung, Stärke. Rüstung fällt nicht ab (sonst zu viel Beute).
const mob = (id, weight, { hp, effects, equipment } = {}) => {
  const entity = { id };
  if (hp) { entity.attributes = [{ id: 'minecraft:max_health', base: hp }]; entity.Health = hp; }
  if (effects) entity.active_effects = effects.map(([e, a]) => ({ id: 'minecraft:' + e, amplifier: a, duration: -1, show_particles: false }));
  const data = { entity };
  if (equipment) data.equipment = { loot_table: NS + ':equipment/' + equipment, slot_drop_chances: 0.0 };
  return { data, weight };
};
const spawner = (name, cfg) => write('trial_spawner/dungeon/' + name, { ticks_between_spawn: 20, simultaneous_mobs_added_per_player: 0.5, total_mobs_added_per_player: 1.0, ...cfg });
spawner('floor_1', { total_mobs: 6, simultaneous_mobs: 2,
  spawn_potentials: [mob('minecraft:zombie', 3), mob('minecraft:skeleton', 2), mob('minecraft:spider', 1)],
  loot_tables_to_eject: [{ data: NS + ':spawners/dungeon/floor_1', weight: 1 }] });
spawner('floor_2', { total_mobs: 8, simultaneous_mobs: 3,
  spawn_potentials: [mob('minecraft:zombie', 3, { hp: 28, equipment: 'dungeon_floor_2' }), mob('minecraft:skeleton', 2, { hp: 24, equipment: 'dungeon_floor_2' }),
    mob('minecraft:cave_spider', 1), mob('minecraft:witch', 1)],
  loot_tables_to_eject: [{ data: NS + ':spawners/dungeon/floor_2', weight: 1 }] });
spawner('floor_3', { total_mobs: 10, simultaneous_mobs: 4,
  spawn_potentials: [mob('minecraft:zombie', 2, { hp: 40, effects: [['strength', 0], ['speed', 0]], equipment: 'dungeon_floor_3' }),
    mob('minecraft:wither_skeleton', 2, { hp: 40, effects: [['strength', 0]], equipment: 'dungeon_floor_3' }),
    mob('minecraft:skeleton', 2, { hp: 32, effects: [['resistance', 0]], equipment: 'dungeon_archer_3' }),
    mob('minecraft:vindicator', 1, { hp: 36 })],
  loot_tables_to_eject: [{ data: NS + ':spawners/dungeon/floor_3', weight: 1 }] });

// ---------- Weltgenerierung ----------
write('worldgen/structure/sunken_keep', {
  type: 'minecraft:jigsaw', biomes: '#lostchapters:has_structure/sunken_keep', max_distance_from_center: 80,
  project_start_to_heightmap: 'WORLD_SURFACE_WG', size: 1, spawn_overrides: {},
  // Vorlage: Boden der Ruine liegt auf y=23, darunter drei Etagen.
  start_height: { absolute: -24 }, start_pool: NS + ':sunken_keep', step: 'underground_structures',
  terrain_adaptation: 'none', use_expansion_hack: false });
write('worldgen/template_pool/sunken_keep', { fallback: 'minecraft:empty', elements: [{ weight: 1, element: {
  element_type: 'minecraft:single_pool_element', location: NS + ':sunken_keep', processors: { processors: [] }, projection: 'rigid' } }] });
write('worldgen/structure_set/sunken_keep', { structures: [{ structure: NS + ':sunken_keep', weight: 1 }],
  placement: { type: 'minecraft:random_spread', spacing: 24, separation: 8, salt: 73910511 } });
write('tags/worldgen/biome/has_structure/sunken_keep', { values: [
  '#minecraft:is_forest', '#minecraft:is_taiga', '#minecraft:is_hill', '#minecraft:is_savanna', '#minecraft:is_jungle', '#minecraft:is_mountain', '#minecraft:is_badlands',
  'minecraft:plains', 'minecraft:sunflower_plains', 'minecraft:meadow', 'minecraft:desert', 'minecraft:snowy_plains', 'minecraft:swamp', 'minecraft:mangrove_swamp', 'minecraft:cherry_grove', 'minecraft:ice_spikes', 'minecraft:pale_garden', 'minecraft:dark_forest',
  NS + ':raised_bog', NS + ':alder_carr', NS + ':salt_marsh', NS + ':chalk_cliffs', NS + ':tidal_flats'] });

// ---------- Rittergruft: tief unter der Erde, findet sich beim Höhlenwandern oder Graben ----------
write('worldgen/structure/knight_crypt', {
  type: 'minecraft:jigsaw', biomes: '#lostchapters:has_structure/knight_crypt', max_distance_from_center: 80, size: 1, spawn_overrides: {},
  start_height: { type: 'minecraft:uniform', min_inclusive: { absolute: -44 }, max_inclusive: { absolute: -22 } },
  start_pool: NS + ':knight_crypt', step: 'underground_structures', terrain_adaptation: 'encapsulate', use_expansion_hack: false });
write('worldgen/template_pool/knight_crypt', { fallback: 'minecraft:empty', elements: [{ weight: 1, element: {
  element_type: 'minecraft:single_pool_element', location: NS + ':knight_crypt', processors: { processors: [] }, projection: 'rigid' } }] });
write('worldgen/structure_set/knight_crypt', { structures: [{ structure: NS + ':knight_crypt', weight: 1 }],
  placement: { type: 'minecraft:random_spread', spacing: 32, separation: 12, salt: 51873022 } });
write('tags/worldgen/biome/has_structure/knight_crypt', { values: ['#minecraft:is_overworld'] });
// Der Ritter lässt immer seine Klinge fallen, dazu Eisen, Knochen und ein Feste-Buch.
table('minecraft:entity', 'entities/crypt_knight', [
  pool(1, [item(NS + ':knight_blade', 1)]),
  pool(1, [item('minecraft:iron_ingot', 1, 2, 5)]),
  pool(1, [item('minecraft:bone', 1, 1, 3)]),
  pool(1, BOOKS.map(([e, max]) => item('minecraft:book', 1, 0, 0,
    { type: 'minecraft:set_enchantments', enchantments: { [NS + ':' + e]: { type: 'minecraft:uniform', min: 1, max } } })))]);

// ---------- Vier Dungeons mit Stockwerken (gebaut in FloorDungeons.java): Wachturm leicht, Zisterne mittel, Frostgruft schwer, Glutschmiede sehr schwer ----------
// Truhen: Beute der passenden Feste-Etage (Stufe 1 bis 3) plus Sachen, die zum Ort passen.
const themed = (name, grade, extras) => table('minecraft:chest', 'chests/dungeon/' + name,
  [...POOLS['chests/dungeon_floor_' + grade], pool({ type: 'minecraft:uniform', min: 1, max: 2 }, extras)]);
const guard = [item('minecraft:arrow', 4, 6, 14), item('minecraft:string', 3, 2, 5), item('minecraft:apple', 3, 1, 3), item('minecraft:crossbow', 1)];
themed('watchtower_low', 1, guard);
themed('watchtower_top', 2, [...guard, item('minecraft:spyglass', 3), item('minecraft:name_tag', 2)]);
const wet = [item('minecraft:copper_ingot', 4, 4, 9), item('minecraft:prismarine_shard', 4, 3, 8), item('minecraft:cooked_cod', 3, 2, 4), item('minecraft:nautilus_shell', 1)];
themed('cistern_1', 1, wet);
themed('cistern_2', 2, wet);
themed('cistern_3', 2, [...wet, item('minecraft:prismarine_crystals', 4, 3, 7), item('minecraft:nautilus_shell', 2, 1, 2)]);
const cold = [item('minecraft:packed_ice', 4, 3, 8), item('minecraft:rabbit_stew', 2), item('minecraft:leather_boots', 2, 0, 0, enchantLevels(15)), item('minecraft:spectral_arrow', 3, 6, 12)];
themed('frost_1', 2, cold);
themed('frost_2', 2, cold);
themed('frost_3', 3, [...cold, item('minecraft:blue_ice', 4, 2, 6)]);
const hot = [item('minecraft:coal', 4, 6, 14), item('minecraft:magma_cream', 3, 1, 4), item('minecraft:raw_iron', 4, 4, 10), item('minecraft:fire_charge', 3, 2, 5)];
themed('forge_1', 2, hot);
themed('forge_2', 2, [...hot, item('minecraft:blaze_powder', 3, 1, 3)]);
themed('forge_3', 3, [...hot, item('minecraft:blaze_rod', 3, 1, 3)]);
themed('forge_4', 3, [item('minecraft:blaze_rod', 4, 2, 4), item('minecraft:gold_block', 3), item('minecraft:netherite_scrap', 1), item('minecraft:obsidian', 3, 2, 5)]);
// Tresore: wie in der Feste, das passende Artefakt etwas öfter. In der leichteren Zisterne seltener ein Artefakt.
const vaultOf = (name, artifact, empty, extras) => table('minecraft:chest', 'dungeon/vault_' + name, [
  pool(1, [...artifacts(1), item(NS + ':' + artifact, 3), { type: 'minecraft:empty', weight: empty }]),
  ...POOLS['dungeon/vault'].slice(1), pool(1, extras)]);
vaultOf('cistern', 'amulet_of_the_deep', 30, [item('minecraft:trident', 1, 0, 0, enchantLevels(15)), item('minecraft:nautilus_shell', 4, 2, 4)]);
vaultOf('frost', 'feather_belt', 15, [item('minecraft:diamond_boots', 2, 0, 0, enchantLevels(30)), item('minecraft:bow', 2, 0, 0, enchantLevels(30))]);
vaultOf('forge', 'amulet_of_embers', 15, [item('minecraft:netherite_scrap', 3, 1, 2), item('minecraft:diamond_pickaxe', 2, 0, 0, enchantLevels(30)), item('minecraft:ancient_debris', 1)]);

write('loot_table/equipment/dungeon_trident', { type: 'minecraft:equipment', random_sequence: NS + ':equipment/dungeon_trident', pools: [pool(1, [item('minecraft:trident', 1), { type: 'minecraft:empty', weight: 1 }])] });
// Mit eigenen Werten rüstet der Spawner Skelette nicht selbst aus, ohne diese Tabelle hätten sie keinen Bogen.
write('loot_table/equipment/dungeon_bow', { type: 'minecraft:equipment', random_sequence: NS + ':equipment/dungeon_bow', pools: [pool(1, [item('minecraft:bow', 1)])] });
// Der letzte Spawner jedes Dungeons gibt den Schlüssel für genau diesen Tresor.
const keyOf = name => table('minecraft:chest', 'spawners/dungeon/key_' + name, [
  pool(1, [item(NS + ':dungeon_key', 1, 0, 0, { type: 'minecraft:set_components', components: { 'minecraft:item_name': { translate: `item.${NS}.dungeon_key.${name}` } } })]),
  POOLS['spawners/dungeon/floor_3'][1]]);
const eject = t => [{ data: NS + ':spawners/dungeon/' + t, weight: 1 }];
const wave = (name, total, at_once, loot, spawn_potentials) => spawner(name, { total_mobs: total, simultaneous_mobs: at_once, spawn_potentials, loot_tables_to_eject: eject(loot) });
['cistern', 'frost', 'forge', 'deep'].forEach(keyOf);
const strong = [['strength', 0]];
wave('watchtower_1', 4, 2, 'floor_1', [mob('minecraft:zombie', 1)]);
wave('watchtower_2', 5, 2, 'floor_1', [mob('minecraft:spider', 1)]);
wave('watchtower_3', 4, 2, 'floor_1', [mob('minecraft:skeleton', 1)]);
wave('cistern_1', 6, 2, 'floor_1', [mob('minecraft:drowned', 3), mob('minecraft:zombie', 1)]);
wave('cistern_2', 7, 3, 'floor_2', [mob('minecraft:drowned', 2, { hp: 26 }), mob(NS + ':barnacle_zombie', 1)]);
wave('cistern_3', 8, 3, 'key_cistern', [mob('minecraft:drowned', 3, { hp: 30, equipment: 'dungeon_trident' }), mob(NS + ':barnacle_zombie', 2, { hp: 32 })]);
wave('frost_1', 8, 3, 'floor_2', [mob('minecraft:stray', 2, { hp: 24, equipment: 'dungeon_bow' }), mob('minecraft:zombie', 1, { hp: 26, equipment: 'dungeon_floor_2' })]);
wave('frost_2', 9, 3, 'floor_2', [mob('minecraft:stray', 2, { hp: 30, effects: [['resistance', 0]], equipment: 'dungeon_bow' }), mob('minecraft:zombie', 2, { hp: 34, equipment: 'dungeon_floor_2' })]);
wave('frost_3', 10, 4, 'key_frost', [mob('minecraft:stray', 2, { hp: 34, equipment: 'dungeon_archer_3' }), mob('minecraft:zombie', 2, { hp: 40, effects: strong, equipment: 'dungeon_floor_3' })]);
wave('forge_1', 8, 3, 'floor_2', [mob(NS + ':charred_zombie', 1, { hp: 28 })]);
wave('forge_2', 9, 3, 'floor_2', [mob(NS + ':charred_zombie', 2, { hp: 34, effects: strong }), mob(NS + ':ember_skeleton', 1, { hp: 28, equipment: 'dungeon_bow' }), mob(NS + ':lava_spider', 1)]);
wave('forge_3', 10, 4, 'floor_2', [mob(NS + ':ember_skeleton', 2, { hp: 36, equipment: 'dungeon_bow' }), mob(NS + ':charred_zombie', 1, { hp: 40, effects: strong }), mob('minecraft:blaze', 1)]);
wave('forge_4', 12, 4, 'key_forge', [mob('minecraft:wither_skeleton', 3, { hp: 44, effects: [['strength', 0], ['speed', 0]], equipment: 'dungeon_floor_3' }), mob(NS + ':ember_skeleton', 2, { hp: 40, effects: [['resistance', 0]], equipment: 'dungeon_bow' }), mob('minecraft:blaze', 1, { hp: 28 })]);

// ---------- Tiefes Verlies: zehn Stockwerke (DeepDungeon.java), Gegner und Beute steigen mit jedem Stockwerk ----------
const DEEP = 10;
const at = (n, from, list) => n >= from ? list : [];
for (let n = 1; n <= DEEP; n++) {
  themed('deep_' + n, n <= 3 ? 1 : n <= 6 ? 2 : 3, [
    item('minecraft:iron_ingot', 4, n, n + 3), item('minecraft:experience_bottle', 3, n, n + 2),
    ...at(n, 3, [item('minecraft:gold_ingot', 4, n, n + 3)]), ...at(n, 5, [item('minecraft:diamond', 2, 1, Math.ceil(n / 3))]),
    ...at(n, 6, [item('minecraft:golden_apple', 2)]), ...at(n, 8, [item('minecraft:book', 3, 0, 0, enchantLevels(30)), item('minecraft:netherite_scrap', 1)]),
    ...at(n, 10, [item('minecraft:diamond_block', 2), item('minecraft:enchanted_golden_apple', 1)])]);
  const hp = 18 + 2 * n, gear = n >= 8 ? 'dungeon_floor_3' : n >= 4 ? 'dungeon_floor_2' : undefined;
  const effects = [...at(n, 6, [['strength', 0]]), ...at(n, 9, [['speed', 0]])];
  const fighter = (id, w) => mob(id, w, { hp, ...(effects.length && { effects }), ...(gear && { equipment: gear }) });
  const archer = (id, w) => mob(id, w, { hp, equipment: n >= 8 ? 'dungeon_archer_3' : 'dungeon_bow' });
  wave('deep_' + n, 4 + Math.ceil(n / 2), n <= 3 ? 2 : n <= 7 ? 3 : 4, n === DEEP ? 'key_deep' : 'floor_' + (n <= 3 ? 1 : 2), [
    fighter(n >= 8 ? 'minecraft:wither_skeleton' : n === 5 ? 'minecraft:husk' : 'minecraft:zombie', 3),
    ...at(n, 2, [archer('minecraft:skeleton', 2)]),
    ...(n >= 3 && n <= 7 ? [mob(n >= 6 ? 'minecraft:cave_spider' : 'minecraft:spider', 1)] : []),
    ...at(n, 9, [mob('minecraft:vindicator', 1, { hp: 34, equipment: 'dungeon_axe' })])]);
}
write('loot_table/equipment/dungeon_axe', { type: 'minecraft:equipment', random_sequence: NS + ':equipment/dungeon_axe', pools: [pool(1, [item('minecraft:iron_axe', 1)])] });
vaultOf('deep', 'giants_belt', 8, [item('minecraft:netherite_scrap', 3, 2, 3), item('minecraft:diamond_block', 3, 1, 2), item('minecraft:enchanted_golden_apple', 1)]);
const jigsawPool = (file, locations) => write('worldgen/template_pool/' + file, { fallback: 'minecraft:empty', elements: locations.map(l => ({ weight: 1, element: {
  element_type: 'minecraft:single_pool_element', location: `${NS}:deep_dungeon/${l}`, processors: { processors: [] }, projection: 'rigid' } })) });
for (let n = 1; n <= DEEP; n++) jigsawPool('deep_dungeon/floor_' + n, Array.from({ length: n === DEEP ? 1 : n === 4 || n === 7 ? 4 : 2 }, (_, v) => `floor_${n}_${v}`));

// floor: Höhe des Geländes in der Vorlage. dry_jigsaw: nur auf trockenem, flachem Land. Abstand zu Dörfern.
const place = (name, floor, salt, spacing, biomes, extra) => {
  write('worldgen/structure/' + name, { type: NS + ':dry_jigsaw', biomes: `#${NS}:has_structure/${name}`, max_distance_from_center: 80,
    project_start_to_heightmap: 'WORLD_SURFACE_WG', size: 1, spawn_overrides: {}, start_height: { absolute: -floor - 1 },
    start_pool: NS + ':' + name, step: 'surface_structures', terrain_adaptation: 'none', use_expansion_hack: false, liquid_settings: 'ignore_waterlogging', ...extra });
  write('worldgen/template_pool/' + name, { fallback: 'minecraft:empty', elements: [{ weight: 1, element: {
    element_type: 'minecraft:single_pool_element', location: NS + ':' + name, processors: { processors: [] }, projection: 'rigid' } }] });
  write('worldgen/structure_set/' + name, { structures: [{ structure: NS + ':' + name, weight: 1 }],
    placement: { type: 'minecraft:random_spread', spacing, separation: 8, salt, exclusion_zone: { other_set: 'minecraft:villages', chunk_count: 4 } } });
  write('tags/worldgen/biome/has_structure/' + name, { values: biomes });
};
place('ruined_watchtower', 3, 61204417, 28, ['minecraft:plains', 'minecraft:sunflower_plains', 'minecraft:meadow', 'minecraft:forest', 'minecraft:birch_forest', 'minecraft:flower_forest', 'minecraft:taiga', 'minecraft:savanna', 'minecraft:cherry_grove', 'minecraft:windswept_hills']);
place('flooded_cistern', 25, 61204418, 24, ['#minecraft:is_jungle', 'minecraft:swamp', 'minecraft:mangrove_swamp', 'minecraft:dark_forest', 'minecraft:old_growth_birch_forest', 'minecraft:pale_garden', '#' + NS + ':is_moor', '#' + NS + ':is_coast']);
place('frost_crypt', 22, 61204419, 20, ['minecraft:snowy_plains', 'minecraft:snowy_taiga', 'minecraft:ice_spikes', 'minecraft:grove', 'minecraft:snowy_slopes']);
place('ember_forge', 31, 61204420, 20, ['minecraft:desert', '#minecraft:is_badlands', 'minecraft:savanna_plateau', 'minecraft:windswept_savanna', '#' + NS + ':is_volcanic']);

place('deep_dungeon', 8, 61204421, 30, ['#' + NS + ':has_structure/sunken_keep'], { size: DEEP + 1, max_distance_from_center: { horizontal: 80, vertical: 160 } });
jigsawPool('deep_dungeon', ['entrance']);

// Errungenschaften: jeden Dungeon einmal betreten, am Ende alle fünf.
const DUNGEONS = [['ruined_watchtower', 'minecraft:bell'], ['flooded_cistern', 'minecraft:weathered_cut_copper'], ['frost_crypt', 'minecraft:blue_ice'], ['ember_forge', 'minecraft:blast_furnace'], ['deep_dungeon', 'minecraft:iron_bars']];
const inside = s => ({ trigger: 'minecraft:location', conditions: { player: { type: 'minecraft:entity_properties', entity: 'this', predicate: { 'minecraft:location': { structures: NS + ':' + s } } } } });
const advance = (name, icon, parent, criteria, frame) => write('advancement/dungeon/' + name, { parent: NS + ':' + parent, criteria, requirements: Object.keys(criteria).map(c => [c]),
  display: { icon: { id: icon }, title: { translate: `advancements.${NS}.dungeon.${name}.title` }, description: { translate: `advancements.${NS}.dungeon.${name}.description` }, frame } });
DUNGEONS.forEach(([s, icon], i) => advance(s, icon, i ? 'dungeon/' + DUNGEONS[i - 1][0] : 'moor/root', { [s]: inside(s) }, 'task'));
advance('all_floors', NS + ':dungeon_key', 'dungeon/deep_dungeon', Object.fromEntries(DUNGEONS.map(([s]) => [s, inside(s)])), 'challenge');
console.log('Dungeon-Daten geschrieben');

// ---------- Verzauberungen: nur in der Versunkenen Feste zu finden, nicht am Zaubertisch ----------
const lin = (base, per) => ({ type: 'minecraft:linear', base, per_level_above_first: per });
const enchantment = (name, cfg) => write('enchantment/' + name, {
  anvil_cost: 4, description: { translate: `enchantment.${NS}.${name}` }, effects: {},
  min_cost: { base: 20, per_level_above_first: 20 }, max_cost: { base: 60, per_level_above_first: 20 }, weight: 1, ...cfg });
// Vampirismus: heilt 10 % des Schadens je Stufe. Die Heilung steht im Code (Dungeons.java), hier nur die Verzauberung selbst.
enchantment('vampirism', { max_level: 2, supported_items: '#minecraft:enchantable/sharp_weapon', slots: ['mainhand'] });
// Donnerschlag: 5 % je Stufe, dass ein Blitz den Gegner trifft (nur unter freiem Himmel).
enchantment('thunderstrike', { max_level: 2, supported_items: '#minecraft:enchantable/sharp_weapon', slots: ['mainhand'], effects: {
  'minecraft:post_attack': [{ affected: 'victim', enchanted: 'attacker',
    effect: { type: 'minecraft:summon_entity', entity: 'minecraft:lightning_bolt' },
    requirements: { type: 'minecraft:all_of', terms: [
      { type: 'minecraft:damage_source_properties', predicate: { is_direct: true } },
      { type: 'minecraft:random_chance', chance: { type: 'minecraft:enchantment_level', amount: lin(0.05, 0.05) } },
      { type: 'minecraft:location_check', predicate: { can_see_sky: true } }] } }] } });
// Weisheit: 25 % mehr Erfahrung von Monstern je Stufe.
enchantment('wisdom', { max_level: 3, supported_items: '#minecraft:enchantable/sharp_weapon', slots: ['mainhand'], effects: {
  'minecraft:mob_experience': [{ effect: { type: 'minecraft:multiply', factor: lin(1.25, 0.25) } }] } });
// Lebenskraft: ein halbes Herz mehr je Stufe, auf dem Brustpanzer.
enchantment('vitality', { max_level: 2, supported_items: '#minecraft:enchantable/chest_armor', slots: ['chest'], effects: {
  'minecraft:attributes': [{ id: NS + ':enchantment.vitality', attribute: 'minecraft:max_health', operation: 'add_value', amount: lin(1, 1) }] } });
console.log('Verzauberungen geschrieben');
