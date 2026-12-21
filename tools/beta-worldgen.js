// Beta-Land: seltenes Biom, das aussieht und sich anfühlt wie Minecraft in der Beta-Zeit.
// Kräftig grünes Gras, nur Eichen (ab und zu eine große), Löwenzahn und Mohn, alte Tiere, alte Musik,
// und im Boden nur die alten Erze: kein Kupfer, kein Tuff, kein Granit/Diorit/Andesit, keine Amethyst-Geoden.
// Läuft am Ende von tools/worldgen.js.
const fs = require('fs');
const path = require('path');
const ROOT = path.join(__dirname, '..', 'src', 'main', 'resources', 'data');
const VANILLA = path.join(__dirname, '..', '..', 'vanilla', 'data', 'minecraft', 'worldgen');
const NS = 'lostchapters';
const id = p => `${NS}:${p}`;
function write(ns, file, obj) {
  const f = path.join(ROOT, ns, file + '.json');
  fs.mkdirSync(path.dirname(f), { recursive: true });
  fs.writeFileSync(f, JSON.stringify(obj, null, 2) + '\n');
}
const vanilla = file => JSON.parse(fs.readFileSync(path.join(VANILLA, file + '.json'), 'utf8'));

// Bäume: Eiche, jede zehnte groß. Ohne Bienen und Laubstreu, die gab es damals nicht.
write(NS, 'worldgen/feature/beta_tree', { type: 'minecraft:random_selector',
  features: [{ chance: 0.1, feature: { feature: 'minecraft:fancy_oak', placement: [] } }],
  default: { feature: 'minecraft:oak', placement: [] } });
write(NS, 'worldgen/placed_feature/trees_beta', { feature: id('beta_tree'), placement: [
  { type: 'minecraft:count', count: { type: 'minecraft:weighted_list', distribution: [{ data: 1, weight: 4 }, { data: 3, weight: 4 }, { data: 6, weight: 2 }] } },
  { type: 'minecraft:in_square' }, { type: 'minecraft:surface_water_depth_filter', max_water_depth: 0 },
  { type: 'minecraft:heightmap', heightmap: 'OCEAN_FLOOR' }, { type: 'minecraft:biome' },
  { type: 'minecraft:block_predicate_filter', predicate: { type: 'minecraft:would_survive', state: { id: 'minecraft:oak_sapling', properties: { stage: '0' } } } }] });

const OLD_ORES = new Set(['minecraft:ore_dirt', 'minecraft:ore_gravel', 'minecraft:ore_coal_upper', 'minecraft:ore_coal_lower',
  'minecraft:ore_iron_upper', 'minecraft:ore_iron_middle', 'minecraft:ore_iron_small', 'minecraft:ore_gold', 'minecraft:ore_gold_lower',
  'minecraft:ore_redstone', 'minecraft:ore_redstone_lower', 'minecraft:ore_diamond', 'minecraft:ore_diamond_medium', 'minecraft:ore_diamond_large',
  'minecraft:ore_diamond_buried', 'minecraft:ore_lapis', 'minecraft:ore_lapis_buried', 'minecraft:disk_sand', 'minecraft:disk_clay', 'minecraft:disk_gravel']);
const b = vanilla('biome/plains');
b.features = b.features.map((step, i) => {
  if (i === 2) return []; // Amethyst-Geoden
  if (i === 6) return step.filter(f => OLD_ORES.has(f));
  if (i === 9) return [id('trees_beta'), 'minecraft:flower_default', 'minecraft:patch_grass_plain', 'minecraft:brown_mushroom_normal',
    'minecraft:red_mushroom_normal', 'minecraft:patch_pumpkin', 'minecraft:patch_sugar_cane'];
  return step;
});
b.effects = { water_color: '#2b4cdb', grass_color: '#6dbf3e', foliage_color: '#55ae2e' };
const group = (type, min, max, weight) => ({ type: 'minecraft:' + type, count: min === max ? min : { type: 'minecraft:uniform', min_inclusive: min, max_inclusive: max }, weight });
b.attributes = {
  'minecraft:audio/background_music': { default: { min_delay: 6000, max_delay: 18000, sound: 'minecraft:music.game' } },
  'minecraft:gameplay/natural_mob_spawns': { argument: { spawn_costs: {}, spawns_by_category: {
    ambient: [group('bat', 8, 8, 10)],
    creature: [group('pig', 4, 4, 10), group('cow', 4, 4, 8), group('sheep', 4, 4, 12), group('chicken', 4, 4, 10), group('wolf', 2, 4, 2)],
    monster: [group('zombie', 4, 4, 100), group('skeleton', 4, 4, 100), group('creeper', 4, 4, 100), group('spider', 4, 4, 100), group('slime', 4, 4, 100)],
  } }, modifier: 'override' },
  'minecraft:visual/sky_color': '#88aaff',
};
// Schlüssel sortiert wie in den anderen Biomen.
const sorted = {};
for (const k of Object.keys(b.attributes).sort()) sorted[k] = b.attributes[k];
b.attributes = sorted;
write(NS, 'worldgen/biome/beta_land', b);
for (const tag of ['is_overworld', 'is_forest', 'has_structure/village_plains', 'has_structure/mineshaft', 'has_structure/ruined_portal_standard']) {
  const f = path.join(ROOT, 'minecraft', 'tags/worldgen/biome/' + tag + '.json');
  const old = fs.existsSync(f) ? JSON.parse(fs.readFileSync(f, 'utf8')).values : [];
  write('minecraft', 'tags/worldgen/biome/' + tag, { replace: false, values: [...old.filter(v => v !== id('beta_land')), id('beta_land')] });
}
// Errungenschaft im Abenteuer-Reiter von Minecraft.
write(NS, 'advancement/beta_land', { parent: 'minecraft:adventure/root',
  criteria: { beta: { trigger: 'minecraft:location', conditions: { player: { type: 'minecraft:entity_properties', entity: 'this', predicate: { 'minecraft:location': { biomes: id('beta_land') } } } } } },
  display: { icon: { id: 'minecraft:grass_block' }, title: { translate: 'advancements.lostchapters.beta_land.title' },
    description: { translate: 'advancements.lostchapters.beta_land.description' }, frame: 'goal' }, requirements: [['beta']] });
console.log('Beta-Land geschrieben.');
