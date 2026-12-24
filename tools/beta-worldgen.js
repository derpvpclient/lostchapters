// Beta-Land: seltenes Biom, das aussieht und sich anfühlt wie Minecraft in der Beta-Zeit.
// Kräftig grünes Gras, nur Eichen (ab und zu eine große), Löwenzahn und Mohn, alte Tiere, alte Musik,
// und im Boden nur die alten Erze: kein Kupfer, kein Tuff, kein Granit/Diorit/Andesit, keine Amethyst-Geoden.
// Blöcke, Modelle, Beute und Rezepte entstehen aus den Vanilla-Daten, nur mit den Beta-Blöcken (Java: beta/BetaSetup).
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

// ---------- Blöcke ----------
const ASSETS = path.join(__dirname, '..', 'src', 'main', 'resources', 'assets', NS);
const VDATA = path.join(VANILLA, '..');
const GRASS = '#76c441', LEAVES = '#4eb224'; // auch in client/beta/BetaClient
const argb = hex => (0xff000000 | parseInt(hex.slice(1), 16)) | 0;
function asset(file, obj) {
  const f = path.join(ASSETS, file + '.json');
  fs.mkdirSync(path.dirname(f), { recursive: true });
  fs.writeFileSync(f, JSON.stringify(obj, null, 2) + '\n');
}
// Beta-Name (ohne "beta_") → Vanilla-Name, wo er abweicht.
const VANILLA_NAME = { rose: 'poppy', pumpkin: 'carved_pumpkin' };
const CUBES = ['dirt', 'stone', 'cobblestone', 'mossy_cobblestone', 'sand', 'gravel', 'clay', 'coal_ore', 'iron_ore', 'gold_ore', 'redstone_ore', 'diamond_ore', 'lapis_ore', 'oak_planks'];
const PLANTS = ['oak_sapling', 'rose', 'dandelion', 'short_grass', 'sugar_cane', 'brown_mushroom', 'red_mushroom'];
const ALL = [...CUBES, ...PLANTS, 'grass_block', 'oak_log', 'oak_leaves', 'pumpkin'];
const tex = name => id('block/' + (name === 'rose' ? 'beta_rose' : 'beta/' + name));
const model = name => id('block/beta_' + name);
const single = name => ({ variants: { '': { model: model(name) } } });
const item = (name, m, tint) => asset('items/beta_' + name, { model: { type: 'minecraft:model', model: m,
  ...(tint ? { tints: [{ type: 'minecraft:constant', value: argb(tint) }] } : {}) } });
for (const n of CUBES) {
  asset('blockstates/beta_' + n, single(n));
  asset('models/block/beta_' + n, { parent: 'minecraft:block/cube_all', textures: { all: tex(n) } });
  item(n, model(n));
}
for (const n of PLANTS) {
  const tint = n === 'short_grass';
  asset('blockstates/beta_' + n, single(n));
  asset('models/block/beta_' + n, { parent: 'minecraft:block/' + (tint ? 'tinted_cross' : 'cross'), textures: { cross: tex(n) } });
  // Zuckerrohr hat in der Hand ein eigenes Bild.
  asset('models/item/beta_' + n, { parent: 'minecraft:item/generated', textures: { layer0: n === 'sugar_cane' ? 'minecraft:item/sugar_cane' : tex(n) } });
  item(n, id('item/beta_' + n), tint && GRASS);
}
const grassTextures = { particle: tex('dirt'), bottom: tex('dirt'), top: tex('grass_block_top'), side: tex('grass_block_side'), overlay: tex('grass_block_side_overlay') };
asset('models/block/beta_grass_block', { parent: 'minecraft:block/grass_block', textures: grassTextures });
asset('models/block/beta_grass_block_snow', { parent: 'minecraft:block/cube_bottom_top',
  textures: { particle: tex('dirt'), bottom: tex('dirt'), top: 'minecraft:block/snow', side: tex('grass_block_snow') } });
asset('blockstates/beta_grass_block', { variants: { 'snowy=false': { model: model('grass_block') }, 'snowy=true': { model: model('grass_block_snow') } } });
item('grass_block', model('grass_block'), GRASS);
const log = { end: tex('oak_log_top'), side: tex('oak_log') };
asset('models/block/beta_oak_log', { parent: 'minecraft:block/cube_column', textures: log });
// Liegende Stämme gab es noch nicht: auch Äste großer Eichen zeigen die Rinde immer aufrecht.
asset('blockstates/beta_oak_log', single('oak_log'));
item('oak_log', model('oak_log'));
asset('models/block/beta_oak_leaves', { parent: 'minecraft:block/leaves', textures: { all: tex('oak_leaves') } });
asset('blockstates/beta_oak_leaves', single('oak_leaves'));
item('oak_leaves', model('oak_leaves'), LEAVES);
asset('models/block/beta_pumpkin', { parent: 'minecraft:block/orientable', textures: { front: tex('carved_pumpkin'), side: tex('pumpkin_side'), top: tex('pumpkin_top') } });
asset('blockstates/beta_pumpkin', { variants: Object.fromEntries(['north', 'east', 'south', 'west'].map((d, i) => ['facing=' + d, { model: model('pumpkin'), ...(i ? { y: i * 90 } : {}) }])) });
item('pumpkin', model('pumpkin'));

// Beute: wie heute, nur dass die Blöcke selbst als Beta-Blöcke fallen.
const toBeta = Object.fromEntries(ALL.map(n => ['minecraft:' + (VANILLA_NAME[n] || n), id('beta_' + n)]));
for (const n of ALL) {
  const table = fs.readFileSync(path.join(VDATA, 'loot_table/blocks/' + (VANILLA_NAME[n] || n) + '.json'), 'utf8');
  write(NS, 'loot_table/blocks/beta_' + n, JSON.parse(table, (k, v) => k === 'name' && toBeta[v] || (k === 'random_sequence' ? id('blocks/beta_' + n) : v)));
}
// Rezepte: Bretter und Schmelzen wie immer, dazu jeder Beta-Block 1:1 in den heutigen, damit alle übrigen Rezepte erreichbar sind.
const recipe = (name, obj) => write(NS, 'recipe/' + name, obj);
recipe('beta_oak_planks', { type: 'minecraft:crafting_shapeless', category: 'building', group: 'planks', ingredients: [id('beta_oak_log')], result: { count: 4, id: id('beta_oak_planks') } });
recipe('beta_stone', { type: 'minecraft:smelting', category: 'blocks', cookingtime: 200, experience: 0.1, ingredient: id('beta_cobblestone'), result: { id: id('beta_stone') } });
for (const n of ['dirt', 'stone', 'cobblestone', 'mossy_cobblestone', 'sand', 'gravel', 'clay', 'oak_sapling', 'rose', 'dandelion', 'sugar_cane', 'pumpkin', 'brown_mushroom', 'red_mushroom'])
  recipe('modern_from_beta_' + n, { type: 'minecraft:crafting_shapeless', ingredients: [id('beta_' + n)], result: { id: 'minecraft:' + (VANILLA_NAME[n] || n) } });
for (const [ore, out] of [['coal', 'coal'], ['iron', 'iron_ingot'], ['gold', 'gold_ingot'], ['redstone', 'redstone'], ['diamond', 'diamond'], ['lapis', 'lapis_lazuli']])
  for (const how of ['smelting', 'blasting']) {
    const r = JSON.parse(fs.readFileSync(path.join(VDATA, `recipe/${out}_from_${how}_${ore}_ore.json`), 'utf8'));
    recipe(`${out}_from_${how}_beta_${ore}_ore`, { ...r, ingredient: id('beta_' + ore + '_ore') });
  }

// ---------- Klänge ----------
// Damals gab es keine eigenen Abbau-Klänge: Abbauen, Setzen und Laufen nutzten dieselben Aufnahmen. Tonhöhe und Lautstärke regelt Minecraft noch genauso.
for (const n of ['grass', 'stone', 'wood', 'gravel', 'sand']) {
  const s = id('block.beta_' + n);
  write(NS, 'block_sound_set/beta_' + n, { break_sound: s, fall_sound: s, hit_sound: s, place_sound: s, step_sound: s });
}

// ---------- Welt ----------
// Bäume: Eiche, jede fünfte groß. Ohne Bienen und Laubstreu, die gab es damals nicht.
for (const [name, from] of [['beta_oak', 'oak'], ['beta_fancy_oak', 'fancy_oak']]) {
  const tree = vanilla('feature/' + from);
  tree.trunk_provider.id = id('beta_oak_log');
  tree.foliage_provider.id = id('beta_oak_leaves');
  write(NS, 'worldgen/feature/' + name, tree);
}
write(NS, 'worldgen/feature/beta_tree', { type: 'minecraft:random_selector',
  features: [{ chance: 0.2, feature: { feature: id('beta_fancy_oak'), placement: [] } }],
  default: { feature: id('beta_oak'), placement: [] } });
write(NS, 'worldgen/placed_feature/trees_beta', { feature: id('beta_tree'), placement: [
  { type: 'minecraft:count', count: { type: 'minecraft:weighted_list', distribution: [{ data: 1, weight: 3 }, { data: 4, weight: 4 }, { data: 8, weight: 3 }] } },
  { type: 'minecraft:in_square' }, { type: 'minecraft:surface_water_depth_filter', max_water_depth: 0 },
  { type: 'minecraft:heightmap', heightmap: 'OCEAN_FLOOR' }, { type: 'minecraft:biome' },
  { type: 'minecraft:block_predicate_filter', predicate: { type: 'minecraft:would_survive', state: { id: 'minecraft:oak_sapling', properties: { stage: '0' } } } }] });

// Pflanzen: Verteilung wie in Vanilla, gesetzt werden gleich die Beta-Pflanzen (sie ragen in Nachbarchunks, die schon umgestellt sein können).
const states = (...list) => ({ type: 'minecraft:simple_block', to_place: { type: 'minecraft:weighted', entries: list.map(([data, weight]) => ({ data, weight })) } });
const PATCHES = {
  beta_flowers: ['flower_default', states([id('beta_rose'), 1], [id('beta_dandelion'), 2])],
  beta_grass: ['patch_grass_plain', states([id('beta_short_grass'), 1])],
  beta_brown_mushrooms: ['brown_mushroom_normal', states([id('beta_brown_mushroom'), 1])],
  beta_red_mushrooms: ['red_mushroom_normal', states([id('beta_red_mushroom'), 1])],
  beta_pumpkins: ['patch_pumpkin', states(...['north', 'east', 'south', 'west'].map(facing => [{ id: id('beta_pumpkin'), properties: { facing } }, 1]))],
};
for (const [name, [from, feature]] of Object.entries(PATCHES)) {
  const placed = JSON.parse(JSON.stringify(vanilla('placed_feature/' + from)), (k, v) => k === 'blocks' && v === 'minecraft:grass_block' ? ['minecraft:grass_block', id('beta_grass_block')] : v);
  write(NS, 'worldgen/feature/' + name, feature);
  write(NS, 'worldgen/placed_feature/' + name, { ...placed, feature: id(name) });
}
// Zuckerrohr wächst als Säule, darum die Vanilla-Form mit ausgetauschtem Block.
const swapCane = file => JSON.parse(fs.readFileSync(path.join(VANILLA, file + '.json'), 'utf8').replaceAll('"minecraft:sugar_cane"', JSON.stringify(id('beta_sugar_cane'))));
write(NS, 'worldgen/feature/beta_sugar_cane', swapCane('feature/sugar_cane'));
write(NS, 'worldgen/placed_feature/beta_sugar_cane', swapCane('placed_feature/patch_sugar_cane'));
write(NS, 'worldgen/feature/beta_convert', { type: id('beta_convert') });
write(NS, 'worldgen/placed_feature/beta_convert', { feature: id('beta_convert'), placement: [] });
write(NS, "worldgen/feature/beta_beach", { type: id("beta_beach") });
write(NS, "worldgen/placed_feature/beta_beach", { feature: id("beta_beach"), placement: [] });
// Geländeform von damals (Java: beta/BetaTerrain): legt sich um die Formeln von Minecraft und ändert nur das Beta-Land.
const CLIMATE = ["temperature", "vegetation", "continents", "erosion", "ridges"].map(n => "minecraft:overworld/" + n);
// Erst die geschätzte Höhe, daraus folgen Gras und Grundwasser, dann die Form selbst.
const cheese = vanilla("density_function/overworld/sloped_cheese"), top = vanilla("density_function/overworld/preliminary_surface_level");
write("minecraft", "worldgen/density_function/overworld/sloped_cheese", { ...cheese, input: { type: id("beta_terrain"), climate: CLIMATE, input: cheese.input } });
write("minecraft", "worldgen/density_function/overworld/preliminary_surface_level", { type: id("beta_terrain"), climate: CLIMATE, surface: true, input: top });

const OLD_ORES = new Set(['minecraft:ore_dirt', 'minecraft:ore_gravel', 'minecraft:ore_coal_upper', 'minecraft:ore_coal_lower',
  'minecraft:ore_iron_upper', 'minecraft:ore_iron_middle', 'minecraft:ore_iron_small', 'minecraft:ore_gold', 'minecraft:ore_gold_lower',
  'minecraft:ore_redstone', 'minecraft:ore_redstone_lower', 'minecraft:ore_diamond', 'minecraft:ore_diamond_medium', 'minecraft:ore_diamond_large',
  'minecraft:ore_diamond_buried', 'minecraft:ore_lapis', 'minecraft:ore_lapis_buried', 'minecraft:disk_sand', 'minecraft:disk_clay', 'minecraft:disk_gravel']);
const b = vanilla('biome/plains');
b.features = b.features.map((step, i) => {
  if (i === 0) return [id("beta_beach")];
  if (i === 2) return []; // Amethyst-Geoden
  if (i === 6) return step.filter(f => OLD_ORES.has(f));
  if (i === 9) return [id('trees_beta'), id('beta_flowers'), id('beta_grass'), id('beta_brown_mushrooms'), id('beta_red_mushrooms'), id('beta_pumpkins'), id('beta_sugar_cane')];
  if (i === 10) return [...step, id('beta_convert')]; // zum Schluss: heutige Blöcke gegen die von damals
  return step;
});
b.effects = { water_color: '#2342e4', grass_color: GRASS, foliage_color: LEAVES };
const group = (type, min, max, weight) => ({ type: 'minecraft:' + type, count: min === max ? min : { type: 'minecraft:uniform', min_inclusive: min, max_inclusive: max }, weight });
b.attributes = {
  'minecraft:audio/background_music': { default: { min_delay: 6000, max_delay: 18000, sound: id('music.beta_land') } },
  'minecraft:gameplay/natural_mob_spawns': { argument: { spawn_costs: {}, spawns_by_category: {
    ambient: [],
    creature: [group('pig', 4, 4, 10), group('cow', 4, 4, 8), group('sheep', 4, 4, 12), group('chicken', 4, 4, 10), group('wolf', 2, 4, 2)],
    monster: [group('zombie', 4, 4, 100), group('skeleton', 4, 4, 100), group('creeper', 4, 4, 100), group('spider', 4, 4, 100), group('slime', 4, 4, 100)],
  } }, modifier: 'override' },
  'minecraft:visual/sky_color': '#88a6ff',
  // Wolken zogen damals tief, höhere Berge ragten hindurch.
  'minecraft:visual/cloud_height': 108.33,
  // Fackellicht war weiß, nicht gelb. Die Nacht ohne Blaustich: mixin/client/BetaNightMixin.
  'minecraft:visual/block_light_tint': '#ffffff',
  // Damals begann der Dunst nach einem Viertel der Sichtweite (höchstens 256 Blöcke) und wurde gleichmäßig dichter.
  'minecraft:visual/fog_start_distance': { argument: 64, modifier: 'override' },
  'minecraft:visual/fog_end_distance': { argument: 256, modifier: 'override' },
};
// Schlüssel sortiert wie in den anderen Biomen.
const sorted = {};
for (const k of Object.keys(b.attributes).sort()) sorted[k] = b.attributes[k];
b.attributes = sorted;
write(NS, 'worldgen/biome/beta_land', b);
// Keine Bauwerke: Dörfer, Minen und Portale kämen mit heutigen Blöcken und Bewohnern.
for (const tag of ['is_overworld']) {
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
