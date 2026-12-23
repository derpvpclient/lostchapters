// Pilzwesen im Riesenpilzwald: Beute, Handel, Pilzhaus, Spawns, Errungenschaften, Klänge, Item-Modelle.
// Läuft am Ende von tools/shroom-worldgen.js (das Biom muss schon geschrieben sein).
const fs = require('fs');
const path = require('path');
const RES = path.join(__dirname, '..', 'src', 'main', 'resources');
const NS = 'lostchapters';
const id = p => `${NS}:${p}`;
const read = file => JSON.parse(fs.readFileSync(path.join(RES, file + '.json'), 'utf8'));
function write(file, obj) {
  const f = path.join(RES, file + '.json');
  fs.mkdirSync(path.dirname(f), { recursive: true });
  fs.writeFileSync(f, JSON.stringify(obj, null, 2) + '\n');
}
const MONSTERS = ['puffroller', 'morel_lurker', 'veilcap'];

// ---------- Beute ----------
// Brennt der Bovist, ist die Scheibe schon gebraten (wie beim Huhn).
const CHICKEN = JSON.parse(fs.readFileSync(path.join(__dirname, 'chicken_loot.json'), 'utf8'));
const looting = CHICKEN.pools[0].entries[0].modifier[1];
const smelt = CHICKEN.pools[1].entries[0].modifier[0];
const uniform = (min, max) => ({ type: 'minecraft:uniform', min, max });
const drop = (item, min, max, ...first) => ({ rolls: 1, entries: [{ type: 'minecraft:item', name: item, modifier: [...first, { type: 'minecraft:set_count', count: uniform(min, max) }, looting] }] });
const rare = (item, chance) => ({ rolls: 1, entries: [{ type: 'minecraft:item', name: item }], conditions: [{ type: 'minecraft:killed_by_player' },
  { type: 'minecraft:random_chance_with_enchanted_bonus', enchantment: 'minecraft:looting', unenchanted_chance: chance,
    enchanted_chance: { type: 'minecraft:linear', base: chance + 0.1, per_level_above_first: 0.1 } }] });
const loot = (name, pools) => write(`data/${NS}/loot_table/entities/${name}`, { type: 'minecraft:entity', pools, random_sequence: id('entities/' + name) });
loot('puffroller', [drop(id('raw_puffball'), 1, 2, smelt)]);
loot('morel_lurker', [drop('minecraft:brown_mushroom', 1, 3), rare(id('spore_pouch'), 0.3)]);
loot('veilcap', [drop(id('glowshroom'), 0, 2), rare(id('spore_pouch'), 0.5)]);
loot('mushling', [drop('minecraft:red_mushroom', 0, 1), drop('minecraft:brown_mushroom', 0, 1)]);
const entry = (name, weight, min = 1, max = min) => ({ type: 'minecraft:item', name, weight, modifier: [{ type: 'minecraft:set_count', count: uniform(min, max) }] });
write(`data/${NS}/loot_table/chests/mushroom_house`, { type: 'minecraft:chest', random_sequence: id('chests/mushroom_house'), pools: [{ rolls: uniform(3, 6), entries: [
  entry('minecraft:red_mushroom', 10, 1, 4), entry('minecraft:brown_mushroom', 10, 1, 4), entry(id('glowshroom'), 6, 1, 3), entry('minecraft:bowl', 6, 1, 3),
  entry(id('cooked_puffball'), 6, 1, 3), entry('minecraft:bone_meal', 5, 2, 5), entry('minecraft:emerald', 4, 1, 3), entry(id('spore_pouch'), 3, 1, 2)] }] });

// ---------- Handel ----------
// Je Beruf zwei Ankäufe und drei Verkäufe, zufällig aus der Liste.
const E = 'minecraft:emerald';
const stack = (item, count) => (count > 1 ? { count, id: item } : { id: item });
function trades(job, buying, selling) {
  const save = (kind, amount, list) => write(`data/${NS}/trade_set/mushling/${job}_${kind}`, { amount, random_sequence: id(`trade_set/mushling/${job}_${kind}`),
    trades: list.map(([item, count, emeralds, uses, potion]) => {
      const name = `mushling/${job}/${kind}_${potion ? potion + '_' : ''}${item.split(':')[1]}`;
      const ware = { ...stack(item, count), ...(potion && { components: { 'minecraft:potion_contents': { potion: 'minecraft:' + potion } } }) }, money = stack(E, emeralds);
      write(`data/${NS}/villager_trade/${name}`, { wants: kind === 'buying' ? ware : money, gives: kind === 'buying' ? money : ware, max_uses: uses });
      return id(name);
    }) });
  save('buying', 2, buying);
  save('selling', 3, selling);
}
// Rot: Sammler und Koch.
trades('cook', [['minecraft:red_mushroom', 16, 1, 12], [id('raw_puffball'), 6, 1, 12], ['minecraft:bowl', 12, 1, 8]],
  [[id('cooked_puffball'), 5, 1, 12], ['minecraft:mushroom_stew', 1, 1, 8], ['minecraft:red_mushroom_block', 8, 1, 12], ['minecraft:sweet_berries', 8, 1, 8], ['minecraft:honey_bottle', 1, 2, 6]]);
trades('gardener', [['minecraft:brown_mushroom', 16, 1, 12], ['minecraft:bone_meal', 14, 1, 12], ['minecraft:rotten_flesh', 24, 1, 8]],
  [['minecraft:mycelium', 2, 3, 8], ['minecraft:podzol', 4, 1, 12], ['minecraft:brown_mushroom_block', 8, 1, 12], ['minecraft:mushroom_stem', 8, 1, 12], ['minecraft:moss_block', 4, 1, 8]]);
trades('lamplighter', [[id('glowshroom'), 10, 1, 12], [id('spore_pouch'), 2, 1, 12], ['minecraft:glass_bottle', 9, 1, 8]],
  [['minecraft:shroomlight', 1, 2, 8], [id('glowcap_block'), 6, 1, 12], ['minecraft:glow_lichen', 4, 1, 8], ['minecraft:glow_berries', 6, 1, 8], [id('spore_pouch'), 2, 3, 6]]);

trades('brewer', [['minecraft:spider_eye', 8, 1, 12], ['minecraft:sugar', 16, 1, 12], ['minecraft:fermented_spider_eye', 3, 1, 8]],
  [['minecraft:potion', 1, 3, 6, 'healing'], ['minecraft:potion', 1, 3, 6, 'night_vision'], ['minecraft:potion', 1, 4, 6, 'regeneration'], ['minecraft:splash_potion', 1, 4, 6, 'poison'], ['minecraft:nether_wart', 3, 2, 8]]);
trades('weaver', [['minecraft:string', 14, 1, 12], ['minecraft:leather', 6, 1, 12], ['minecraft:feather', 16, 1, 8]],
  [['minecraft:white_wool', 4, 1, 12], ['minecraft:purple_carpet', 8, 1, 12], ['minecraft:bundle', 1, 3, 4], ['minecraft:lead', 2, 2, 8], ['minecraft:cyan_bed', 1, 3, 6]]);

// ---------- Pilzhaus und Spawns ----------
write(`data/${NS}/worldgen/feature/mushroom_house`, { type: id('mushroom_house') });
// Kleine Weiler: selten, dann mehrere Versuche im selben Chunk.
write(`data/${NS}/worldgen/placed_feature/mushroom_house`, { feature: id('mushroom_house'), placement: [
  { type: 'minecraft:rarity_filter', chance: 9 }, { type: 'minecraft:count', count: 6 }, { type: 'minecraft:in_square' },
  { type: 'minecraft:surface_water_depth_filter', max_water_depth: 0 }, { type: 'minecraft:heightmap', heightmap: 'OCEAN_FLOOR_WG' }, { type: 'minecraft:biome' }] });
const biome = `data/${NS}/worldgen/biome/giant_mushroom_forest`;
const b = read(biome);
b.features[9] = [id('mushroom_house'), ...b.features[9].filter(f => f !== id('mushroom_house'))]; // vor den Riesenpilzen, solange noch Platz ist
const spawns = b.attributes['minecraft:gameplay/natural_mob_spawns'].argument.spawns_by_category;
const VANILLA_WEIGHT = { spider: 60, zombie: 40, skeleton: 40, creeper: 40, slime: 30 };
spawns.monster = spawns.monster.filter(m => !m.type.startsWith(NS + ':'));
for (const m of spawns.monster) m.weight = VANILLA_WEIGHT[m.type.split(':')[1]] ?? m.weight;
for (const [type, min, max, weight] of [['puffroller', 1, 3, 110], ['morel_lurker', 1, 2, 100], ['veilcap', 1, 2, 70]])
  spawns.monster.push({ type: id(type), count: { type: 'minecraft:uniform', min_inclusive: min, max_inclusive: max }, weight });
write(biome, b);
// Pilzwesen vertragen ihre eigenen Sporen.
write('data/minecraft/tags/entity_type/immune_to_poison', { replace: false, values: ['mushling', ...MONSTERS].map(id) });

// ---------- Errungenschaften ----------
const killed = type => ({ trigger: 'minecraft:player_killed_entity', conditions: { entity: { type: 'minecraft:entity_properties', entity: 'this', predicate: { 'minecraft:entity_type': id(type) } } } });
const adv = (name, parent, icon, criteria, frame = 'task') => write(`data/${NS}/advancement/shroom/${name}`, { parent, criteria, requirements: Object.keys(criteria).map(k => [k]),
  display: { icon: { id: icon }, title: { translate: `advancements.${NS}.shroom.${name}.title` }, description: { translate: `advancements.${NS}.shroom.${name}.description` }, frame } });
adv('mushling_trade', id('giant_mushroom_forest'), E, { trade: { trigger: 'minecraft:villager_trade',
  conditions: { villager: { type: 'minecraft:entity_properties', entity: 'this', predicate: { 'minecraft:entity_type': id('mushling') } } } } });
adv('morel_surprise', id('giant_mushroom_forest'), id('morel_lurker_spawn_egg'), { kill: killed('morel_lurker') });
adv('inedible', id('shroom/morel_surprise'), id('spore_pouch'), Object.fromEntries(MONSTERS.map(m => [m, killed(m)])), 'goal');

// ---------- Klänge: Vanilla-Klänge, anders gestimmt ----------
const sounds = read(`assets/${NS}/sounds`);
const sound = (name, ...list) => { sounds['entity.' + name] = { subtitle: `subtitles.${NS}.entity.${name}`, sounds: list.map(([event, pitch, volume = 1]) => ({ name: 'minecraft:' + event, type: 'event', pitch, volume })) }; };
sound('mushling.ambient', ['entity.villager.ambient', 1.7, 0.7]);
sound('mushling.yes', ['entity.villager.yes', 1.7, 0.7]);
sound('mushling.no', ['entity.villager.no', 1.7, 0.7]);
sound('mushling.hide', ['entity.armadillo.roll', 1.2]);
sound('mushling.hurt', ['entity.villager.hurt', 1.7, 0.7]);
sound('mushling.death', ['entity.villager.death', 1.7, 0.7]);
sound('puffroller.ambient', ['entity.puffer_fish.blow_out', 0.6, 0.6]);
sound('puffroller.windup', ['entity.puffer_fish.blow_up', 0.7]);
sound('puffroller.roll', ['entity.armadillo.roll', 0.6]);
sound('puffroller.crash', ['entity.slime.squish', 0.7]);
sound('puffroller.hurt', ['entity.puffer_fish.hurt', 0.7]);
sound('puffroller.death', ['entity.puffer_fish.blow_out', 0.5]);
sound('morel_lurker.ambient', ['entity.creaking.ambient', 1.4]);
sound('morel_lurker.tremble', ['entity.creaking.sway', 1.5, 0.8]);
sound('morel_lurker.emerge', ['entity.creaking.activate', 1.4], ['block.rooted_dirt.break', 0.8]);
sound('morel_lurker.hurt', ['block.shelf_mushroom.break', 0.8]);
sound('morel_lurker.death', ['entity.creaking.death', 1.4]);
sound('veilcap.ambient', ['entity.allay.ambient_with_item', 0.5, 0.7]);
sound('veilcap.close', ['entity.breeze.inhale', 1.4, 0.8]);
sound('veilcap.puff', ['entity.puffer_fish.blow_out', 1.2]);
sound('veilcap.hurt', ['entity.allay.hurt', 0.6]);
sound('veilcap.death', ['entity.allay.death', 0.6]);
write(`assets/${NS}/sounds`, sounds);

// ---------- Item-Modelle ----------
for (const i of ['raw_puffball', 'cooked_puffball', 'spore_pouch', ...['mushling', ...MONSTERS].map(m => m + '_spawn_egg')]) {
  write(`assets/${NS}/items/${i}`, { model: { type: 'minecraft:model', model: id('item/' + i) } });
  write(`assets/${NS}/models/item/${i}`, { parent: 'minecraft:item/generated', textures: { layer0: id('item/' + i) } });
}
console.log('Pilzwesen geschrieben.');
