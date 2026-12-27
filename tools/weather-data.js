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
