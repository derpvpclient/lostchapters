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

// ---------- Verlassene Windmühle (Vorlagen aus dem Spieltest "weather-millbuild") ----------
const chestItem = (name, weight, min, max) => ({ type: 'minecraft:item', name, weight, modifier: [{ type: 'minecraft:set_count', count: { type: 'minecraft:uniform', min, max } }] });
const empty = weight => ({ type: 'minecraft:empty', weight });
write(NS, 'loot_table/chests/windmill', { type: 'minecraft:chest', random_sequence: id('chests/windmill'), pools: [
  { rolls: 1, entries: [chestItem('minecraft:wheat', 1, 6, 16)] },
  { rolls: 1, entries: [chestItem('minecraft:bread', 1, 2, 6)] },
  { rolls: { type: 'minecraft:uniform', min: 1, max: 3 }, entries: [chestItem('minecraft:wheat_seeds', 5, 2, 8), chestItem('minecraft:bone_meal', 4, 1, 4), chestItem('minecraft:string', 3, 1, 4), chestItem('minecraft:emerald', 1, 1, 2)] },
  { rolls: 1, entries: [chestItem(id('weather_vane'), 4, 1, 1), empty(6)] },
  { rolls: 1, entries: [chestItem(id('rain_rocket'), 1, 1, 1), chestItem(id('clear_rocket'), 1, 1, 1), empty(14)] }] });
const MILLS = { windmill_meadow: mc('meadow', 'plains', 'sunflower_plains', 'windswept_hills'), windmill_desert: mc('desert'), windmill_snow: mc('snowy_plains', 'snowy_slopes', 'grove') };
for (const [name, biomes] of Object.entries(MILLS)) {
  tag('worldgen/biome/has_structure/' + name, biomes);
  write(NS, 'worldgen/template_pool/' + name, { fallback: 'minecraft:empty', elements: [{ weight: 1, element: { element_type: 'minecraft:single_pool_element', location: id(name), processors: { processors: [] }, projection: 'rigid' } }] });
  write(NS, 'worldgen/structure/' + name, { biomes: '#' + id('has_structure/' + name), spawn_overrides: {}, step: 'surface_structures', type: id('dry_jigsaw'), max_distance_from_center: 80,
    project_start_to_heightmap: 'WORLD_SURFACE_WG', size: 1, start_height: { absolute: -1 }, start_pool: id(name), terrain_adaptation: 'beard_thin', use_expansion_hack: false });
}
write(NS, 'worldgen/structure_set/windmills', { structures: Object.keys(MILLS).map(m => ({ structure: id(m), weight: 1 })), placement: { type: 'minecraft:random_spread', spacing: 32, separation: 12, salt: 73921601 } });

// ---------- Errungenschaften (eigener Reiter) ----------
const BY_CODE = { trigger: 'minecraft:impossible' };  // vergibt WeatherAdvancements.award
for (const a of [
  { name: 'root', icon: 'weather_vane', criteria: { done: { trigger: 'minecraft:tick' } } },
  { name: 'hit_by_hail', parent: 'root', icon: 'hailstone' },
  { name: 'under_the_umbrella', parent: 'hit_by_hail', icon: 'red_umbrella' },
  { name: 'snow_of_yesterday', parent: 'root', icon: 'minecraft:snowball' },
  { name: 'fishing_in_the_mist', parent: 'root', icon: 'minecraft:fishing_rod' },
  { name: 'croak_ahead', parent: 'root', icon: 'weather_glass' },
  { name: 'sand_in_the_gears', parent: 'root', icon: 'minecraft:water_bucket' },
  { name: 'sponge_over_it', parent: 'croak_ahead', icon: 'clear_rocket' },
  { name: 'no_bad_weather', parent: 'root', icon: 'weather_vane', frame: 'challenge', xp: 100, criteria: Object.fromEntries(['rain', 'snow', 'hail', 'sandstorm', 'blizzard', 'mist', 'rainbow'].map(k => [k, BY_CODE])) },
]) {
  const key = 'advancements.lostchapters.weather.' + a.name, criteria = a.criteria || { done: BY_CODE };
  const display = { icon: { id: a.icon.includes(':') ? a.icon : id(a.icon) }, title: { translate: key + '.title' }, description: { translate: key + '.description' } };
  if (a.frame) display.frame = a.frame;
  if (!a.parent) Object.assign(display, { background: id('block/hail_block'), show_toast: false, announce_to_chat: false });
  write(NS, 'advancement/weather/' + a.name, { ...(a.parent ? { parent: id('weather/' + a.parent) } : {}), criteria, display, requirements: Object.keys(criteria).map(c => [c]), ...(a.xp ? { rewards: { experience: a.xp } } : {}) });
}
