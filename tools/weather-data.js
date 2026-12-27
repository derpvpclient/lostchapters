// Daten des Wetter-Updates: Tags, Beute, Schaden, Windmühle, Errungenschaften.
// Aufruf: node tools/weather-data.js   -> schreibt nach src/main/resources/data
const fs = require('fs');
const path = require('path');
const ROOT = path.join(__dirname, '..', 'src', 'main', 'resources', 'data');
const NS = 'lostchapters';
const id = p => `${NS}:${p}`;
const mc = (...names) => names.map(n => (n[0] === '#' ? '#minecraft:' + n.slice(1) : 'minecraft:' + n));
function write(ns, file, obj) {
  const f = path.join(ROOT, ns, file + '.json');
  fs.mkdirSync(path.dirname(f), { recursive: true });
  fs.writeFileSync(f, JSON.stringify(obj, null, 2) + '\n');
}
const tag = (file, values) => write(NS, 'tags/' + file, { values });

// ---------- Tags ----------
tag('worldgen/biome/own_weather', ['#' + id('is_stormy'), id('beta_land')]);
tag('worldgen/biome/sandstorms', mc('desert', '#is_badlands'));
tag('worldgen/biome/deer_meadows', mc('plains', 'sunflower_plains', 'meadow', 'flower_forest', 'cherry_grove', 'dappled_forest', 'birch_forest', 'forest'));
tag('worldgen/biome/tree_frogs', mc('swamp', 'mangrove_swamp', 'forest', 'birch_forest', 'flower_forest', 'dappled_forest', '#is_jungle').concat(id('alder_carr')));
tag('block/puddle_ground', mc('grass_block', 'dirt', 'coarse_dirt', 'podzol', 'mycelium', 'rooted_dirt', 'gravel', 'dirt_path', 'stone', 'cobblestone', 'clay', 'moss_block'));

// ---------- Schaden ----------
write(NS, 'damage_type/hail', { exhaustion: 0.1, message_id: 'lostchapters.hail', scaling: 'never' });

// ---------- Beute ----------
const item = (name, weight, min, max, ...modifiers) => {
  const list = [...(max > 1 ? [{ type: 'minecraft:set_count', count: { type: 'minecraft:uniform', min, max } }] : []), ...modifiers];
  return { type: 'minecraft:item', name, ...(weight > 1 ? { weight } : {}), ...(list.length ? { modifier: list } : {}) };
};
// Der Sandsturm legt nur Kleinigkeiten frei, damit Wüstentempel und Brunnen ihren Wert behalten.
write(NS, 'loot_table/archaeology/sandstorm', { type: 'minecraft:archaeology', random_sequence: id('archaeology/sandstorm'), pools: [{ rolls: 1, entries: [
  item('minecraft:stick', 4), item('minecraft:bone', 4), item('minecraft:gold_nugget', 4), item('minecraft:clay_ball', 3), item('minecraft:emerald', 2),
  item('minecraft:brewer_pottery_sherd', 1), item('minecraft:arms_up_pottery_sherd', 1)] }] });

// Tiere und Staubteufel
const looting = { type: 'minecraft:enchanted_count_increase', count: { type: 'minecraft:uniform', min: 0, max: 1 }, enchantment: 'minecraft:looting' };
const smelt = JSON.parse(fs.readFileSync(path.join(ROOT, NS, 'loot_table/entities/monitor_lizard.json'), 'utf8')).pools[0].entries[0].modifier.find(m => m.type === 'minecraft:furnace_smelt');
const drop = (name, min, max, more = []) => ({ rolls: 1, entries: [{ type: 'minecraft:item', name, modifier: [{ type: 'minecraft:set_count', count: { type: 'minecraft:uniform', min, max } }, looting, ...more] }] });
const rare = (entries, chance, per) => ({ rolls: 1, entries, condition: { type: 'minecraft:all_of', terms: [{ type: 'minecraft:killed_by_player' },
  { type: 'minecraft:random_chance_with_enchanted_bonus', enchantment: 'minecraft:looting', unenchanted_chance: chance, enchanted_chance: { type: 'minecraft:linear', base: chance + per, per_level_above_first: per } }] } });
const loot = (name, pools) => write(NS, 'loot_table/entities/' + name, { type: 'minecraft:entity', pools, random_sequence: id('entities/' + name) });
loot('deer', [drop(id('raw_venison'), 1, 3, [smelt]), drop('minecraft:leather', 0, 2)]);
loot('tree_frog', [drop(id('raw_frog_legs'), 1, 1, [smelt])]);
loot('dust_devil', [drop('minecraft:sand', 2, 5), rare([item('minecraft:brewer_pottery_sherd', 1), item('minecraft:arms_up_pottery_sherd', 1), item('minecraft:archer_pottery_sherd', 1), item('minecraft:skull_pottery_sherd', 1)], 0.08, 0.03)]);
tag('item/deer_food', mc('apple', 'wheat', 'sweet_berries', 'beetroot'));
tag('item/tree_frog_food', mc('spider_eye', 'slime_ball'));
tag('item/umbrellas', ['white', 'orange', 'magenta', 'light_blue', 'yellow', 'lime', 'pink', 'gray', 'light_gray', 'cyan', 'purple', 'blue', 'brown', 'green', 'red', 'black'].map(c => id(c + '_umbrella')));
