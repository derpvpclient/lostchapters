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
const table = (type, file, pools) => write('loot_table/' + file, { type, pools, random_sequence: NS + ':' + file });

// Ganz seltene (Amulett des Lebens, Heil- und Wolkentalisman) gibt es nur von Bossen, nicht hier.
const ARTIFACTS = ['ring_of_strength', 'ring_of_haste', 'ring_of_fortune', 'ring_of_the_miner', 'ring_of_reach', 'amulet_of_the_deep', 'amulet_of_embers', 'fencers_amulet', 'feather_belt', 'giants_belt', 'climbers_belt', 'talisman_of_shadows'];
const artifacts = weight => ARTIFACTS.map(a => item(NS + ':' + a, weight));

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
  // Artefakt: etwa jede zwölfte Truhe.
  pool(1, [...artifacts(1), { type: 'minecraft:empty', weight: 132 }]),
]);

// ---------- Tresor ganz unten: jedes zweite Mal ein Artefakt, dazu Schätze ----------
table('minecraft:chest', 'dungeon/vault', [
  pool(1, [...artifacts(1), { type: 'minecraft:empty', weight: 12 }]),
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
  placement: { type: 'minecraft:random_spread', spacing: 36, separation: 12, salt: 73910511 } });
write('tags/worldgen/biome/has_structure/sunken_keep', { values: [
  '#minecraft:is_forest', '#minecraft:is_taiga', '#minecraft:is_hill', '#minecraft:is_savanna', '#minecraft:is_jungle',
  'minecraft:plains', 'minecraft:sunflower_plains', 'minecraft:meadow', 'minecraft:desert', 'minecraft:snowy_plains', 'minecraft:badlands',
  NS + ':raised_bog', NS + ':alder_carr', NS + ':salt_marsh', NS + ':chalk_cliffs'] });
console.log('Dungeon-Daten geschrieben');
