// Monster-Varianten für Moor und Küste: Beute, Spawns, Errungenschaften, Item-Modelle der Spawn-Eier.
// Läuft am Ende von tools/worldgen.js (die Biome müssen schon geschrieben sein), geht aber auch allein: node tools/monster-data.js
const fs = require('fs');
const path = require('path');
const RES = path.join(__dirname, '..', 'src', 'main', 'resources');
const NS = 'lostchapters';
const id = p => `${NS}:${p}`;
function write(file, obj) {
  const f = path.join(RES, file + '.json');
  fs.mkdirSync(path.dirname(f), { recursive: true });
  fs.writeFileSync(f, JSON.stringify(obj, null, 2) + '\n');
}

const MOOR = ['bog_body', 'peat_skeleton', 'marsh_gas_creeper', 'raft_spider'];
const COAST = ['barnacle_zombie', 'salt_skeleton', 'kelp_creeper', 'cliff_spider'];
const NEW = [...MOOR.slice(1), ...COAST];

// ---------- Beute ----------
const looting = { type: 'minecraft:enchanted_count_increase', count: { type: 'minecraft:uniform', min: 0.0, max: 1.0 }, enchantment: 'minecraft:looting' };
const drop = (item, min, max) => ({ rolls: 1, entries: [{ type: 'minecraft:item', name: item, modifier: [
  { type: 'minecraft:set_count', count: { type: 'minecraft:uniform', min, max } }, looting] }] });
const rare = (item, chance, bonus) => ({ rolls: 1, entries: [{ type: 'minecraft:item', name: item }], conditions: [
  { type: 'minecraft:killed_by_player' },
  { type: 'minecraft:random_chance_with_enchanted_bonus', enchantment: 'minecraft:looting', unenchanted_chance: chance,
    enchanted_chance: { type: 'minecraft:linear', base: chance + bonus, per_level_above_first: bonus } }] });
const loot = (name, pools) => write(`data/${NS}/loot_table/entities/${name}`, { type: 'minecraft:entity', pools, random_sequence: id('entities/' + name) });
loot('peat_skeleton', [drop('minecraft:bone', 0, 2), drop('minecraft:arrow', 0, 2), drop(id('peat'), 0, 1)]);
loot('marsh_gas_creeper', [drop('minecraft:gunpowder', 1, 2), rare(id('bog_amber'), 0.12, 0.04)]);
loot('raft_spider', [drop('minecraft:string', 0, 2), rare('minecraft:spider_eye', 0.33, 0.1)]);
loot('barnacle_zombie', [drop('minecraft:rotten_flesh', 0, 2), drop(id('seashell'), 0, 2), rare('minecraft:nautilus_shell', 0.03, 0.02)]);
loot('salt_skeleton', [drop('minecraft:bone', 0, 2), drop('minecraft:arrow', 0, 2), drop('minecraft:bone_meal', 0, 2)]);
loot('kelp_creeper', [drop('minecraft:gunpowder', 0, 2), drop('minecraft:kelp', 1, 3), rare('minecraft:sea_pickle', 0.15, 0.05)]);
loot('cliff_spider', [drop('minecraft:string', 0, 2), drop('minecraft:flint', 0, 2)]);

// ---------- Spawns ----------
const group = (type, min, max, weight) => ({ type: id(type), count: { type: 'minecraft:uniform', min_inclusive: min, max_inclusive: max }, weight });
function addMonster(biome, entry) {
  const f = path.join(RES, 'data', NS, 'worldgen/biome/' + biome + '.json');
  const b = JSON.parse(fs.readFileSync(f, 'utf8'));
  const list = b.attributes['minecraft:gameplay/natural_mob_spawns'].argument.spawns_by_category.monster;
  const i = list.findIndex(m => m.type === entry.type);
  if (i >= 0) list[i] = entry; else list.push(entry);
  fs.writeFileSync(f, JSON.stringify(b, null, 2) + '\n');
}
// Moor (die Hexe und das Sumpfskelett sind dort schon entfernt).
for (const b of ['raised_bog', 'bog_lake']) {
  addMonster(b, group('peat_skeleton', 1, 2, 70));
  addMonster(b, group('marsh_gas_creeper', 1, 1, 50));
}
addMonster('bog_lake', group('raft_spider', 1, 2, 70));
addMonster('raised_bog', group('raft_spider', 1, 1, 40));
// Erlenbruch: die Moor-Varianten ersetzen Zombie, Skelett, Spinne und Creeper ganz (sonst sieht man sie neben den Vanilla-Mobs kaum).
function replaceMonster(biome, vanilla, entry) {
  const f = path.join(RES, "data", NS, "worldgen/biome/" + biome + ".json");
  const b = JSON.parse(fs.readFileSync(f, "utf8"));
  const cat = b.attributes["minecraft:gameplay/natural_mob_spawns"].argument.spawns_by_category;
  cat.monster = cat.monster.filter(m => m.type !== vanilla && m.type !== entry.type);
  fs.writeFileSync(f, JSON.stringify(b, null, 2) + "\n");
  addMonster(biome, entry);
}
replaceMonster("alder_carr", "minecraft:zombie", group("bog_body", 2, 3, 95));
replaceMonster("alder_carr", "minecraft:skeleton", group("peat_skeleton", 1, 2, 70));
replaceMonster("alder_carr", "minecraft:spider", group("raft_spider", 1, 2, 100));
replaceMonster("alder_carr", "minecraft:creeper", group("marsh_gas_creeper", 1, 1, 100));
// Küste.
addMonster('tidal_flats', group('barnacle_zombie', 1, 3, 70));
addMonster('tidal_flats', group('kelp_creeper', 1, 1, 50));
addMonster('salt_marsh', group('salt_skeleton', 1, 2, 60));
addMonster('salt_marsh', group('barnacle_zombie', 1, 2, 30));
addMonster('salt_marsh', group('kelp_creeper', 1, 1, 30));
addMonster('chalk_cliffs', group('cliff_spider', 1, 2, 70));
addMonster('chalk_cliffs', group('salt_skeleton', 1, 2, 50));

// ---------- Errungenschaften ----------
const killed = type => ({ trigger: 'minecraft:player_killed_entity', conditions: { entity: { type: 'minecraft:entity_properties', entity: 'this',
  predicate: { 'minecraft:entity_type': id(type) } } } });
function hunt(name, parent, icon, types, frame, xp) {
  const criteria = {};
  for (const t of types) criteria[t] = killed(t);
  write(`data/${NS}/advancement/monster/${name}`, {
    parent, criteria, requirements: types.map(t => [t]),
    display: { icon: { id: icon }, title: { translate: `advancements.${NS}.${name}.title` },
      description: { translate: `advancements.${NS}.${name}.description` }, frame },
    ...(xp ? { rewards: { experience: xp } } : {}) });
}
hunt('bog_vermin', id('moor/root'), id('marsh_gas_creeper_spawn_egg'), MOOR, 'task');
hunt('coast_guard', id('moor/root'), id('salt_skeleton_spawn_egg'), COAST, 'task');
hunt('monster_hunter', id('monster/coast_guard'), 'minecraft:iron_sword', [...MOOR, ...COAST, 'lantern_man'], 'challenge', 100);

// ---------- Untote ----------
// Skelette und Zombies verbrennen am Tag (in 26.4 nur über diesen Tag) und nehmen Bann-Schaden.
const UNDEAD = ["bog_body", "peat_skeleton", "barnacle_zombie", "salt_skeleton", "charred_zombie", "ember_skeleton"].map(id);
write("data/minecraft/tags/entity_type/burn_in_daylight", { replace: false, values: UNDEAD });
write("data/minecraft/tags/entity_type/undead", { replace: false, values: UNDEAD });

// ---------- Item-Modelle der Spawn-Eier ----------
for (const m of NEW) {
  write(`assets/${NS}/items/${m}_spawn_egg`, { model: { type: 'minecraft:model', model: id(`item/${m}_spawn_egg`) } });
  write(`assets/${NS}/models/item/${m}_spawn_egg`, { parent: 'minecraft:item/generated', textures: { layer0: id(`item/${m}_spawn_egg`) } });
}
console.log('Monster-Daten geschrieben.');
