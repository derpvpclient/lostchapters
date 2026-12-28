// Weltgenerierung der Vulkaninseln (Aschefelder, Basaltküste, Dampfdschungel).
// Läuft am Ende von tools/worldgen.js, das auch volcano_surface in die Oberwelt-Regel hängt.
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
function addToTag(file, values) {
  const f = path.join(ROOT, 'minecraft', 'tags/worldgen/biome/' + file + '.json');
  const old = fs.existsSync(f) ? JSON.parse(fs.readFileSync(f, 'utf8')).values : [];
  write('minecraft', 'tags/worldgen/biome/' + file, { replace: false, values: [...old.filter(v => !values.includes(v)), ...values] });
}
const vanilla = file => JSON.parse(fs.readFileSync(path.join(VANILLA, file + '.json'), 'utf8'));
const feature = (name, obj) => write(NS, 'worldgen/feature/' + name, obj);
const placed = (name, obj) => write(NS, 'worldgen/placed_feature/' + name, obj);
const tri = r => ({ type: 'minecraft:trapezoid', max: r, min: -r, plateau: 0 });
const state = (b, props) => props ? { id: b, properties: props } : { id: b };
const surface = (...extra) => [...extra, { type: 'minecraft:in_square' }, { type: 'minecraft:heightmap', heightmap: 'WORLD_SURFACE_WG' }, { type: 'minecraft:biome' }];

// ---------- Pflanzen ----------
function plantPatch(name, st, patches, tries, radius) {
  feature(name, { type: 'minecraft:simple_block', to_place: st });
  placed('patch_' + name, { feature: id(name), placement: [
    { type: 'minecraft:count', count: patches }, { type: 'minecraft:in_square' },
    { type: 'minecraft:heightmap', heightmap: 'WORLD_SURFACE_WG' }, { type: 'minecraft:biome' },
    { type: 'minecraft:count', count: tries }, { type: 'minecraft:offset', x: tri(radius), y: tri(2), z: tri(radius) },
    { type: 'minecraft:block_predicate_filter', predicate: { type: 'minecraft:all_of', predicates: [
      { type: 'minecraft:matching_block_tag', tag: 'minecraft:air' }, { type: 'minecraft:would_survive', state: { id: st.id } }] } }] });
}
plantPatch('fire_lily', state(id('fire_lily')), 2, 12, 5);
plantPatch('steam_fern', state(id('steam_fern')), 8, 32, 6);

// ---------- Glutbaum: gerader Stamm, flache Schirmkrone ----------
feature('ember_tree', {
  type: 'minecraft:tree', below_trunk_provider: 'minecraft:soil_beneath_tree', decorators: [], ignore_vines: true,
  foliage_placer: { type: 'minecraft:acacia_foliage_placer', offset: 0, radius: 3 },
  foliage_provider: state(id('ember_leaves'), { distance: '7', persistent: 'false', waterlogged: 'false' }),
  minimum_size: { type: 'minecraft:two_layers_feature_size', limit: 1, lower_size: 0, upper_size: 2 },
  trunk_placer: { type: 'minecraft:forking_trunk_placer', base_height: 6, height_rand_a: 2, height_rand_b: 2 },
  trunk_provider: state(id('ember_log'), { axis: 'y' }),
});
const trees = (name, f, dist) => placed(name, { feature: id(f), placement: [
  { type: 'minecraft:count', count: { type: 'minecraft:weighted_list', distribution: dist } },
  { type: 'minecraft:in_square' }, { type: 'minecraft:surface_water_depth_filter', max_water_depth: 0 },
  { type: 'minecraft:heightmap', heightmap: 'OCEAN_FLOOR' }, { type: 'minecraft:biome' },
  { type: 'minecraft:block_predicate_filter', predicate: { type: 'minecraft:would_survive', state: { id: id('ember_sapling'), properties: { stage: '0' } } } }] });
trees('trees_ember', 'ember_mix', [{ data: 3, weight: 3 }, { data: 5, weight: 2 }, { data: 8, weight: 1 }]);
// Aschefelder: fast nur verbrannte Bäume, sie stehen auch auf Basalt und Tuff.
placed('trees_ember_sparse', { feature: id('ember_ash_mix'), placement: [
  { type: 'minecraft:count', count: { type: 'minecraft:weighted_list', distribution: [{ data: 1, weight: 2 }, { data: 2, weight: 1 }] } },
  { type: 'minecraft:in_square' }, { type: 'minecraft:surface_water_depth_filter', max_water_depth: 0 },
  { type: 'minecraft:heightmap', heightmap: 'OCEAN_FLOOR' }, { type: 'minecraft:biome' },
  { type: 'minecraft:block_predicate_filter', predicate: { type: 'minecraft:matching_blocks', offset: [0, -1, 0],
    blocks: [id('volcanic_ash'), id('black_sand'), id('pumice'), 'minecraft:basalt', 'minecraft:tuff', 'minecraft:dirt'] } }] });

// ---------- Basaltsäulen, heiße Quellen, Schwefel ----------
placed('basalt_columns', { feature: 'minecraft:small_basalt_columns', placement: surface({ type: 'minecraft:count', count: 2 }) });
feature('hot_spring', {
  type: 'minecraft:lake', barrier: { id: 'minecraft:smooth_basalt' }, can_place_feature: { type: 'minecraft:true' },
  can_replace_with_air_or_fluid: { type: 'minecraft:not', predicate: { type: 'minecraft:matching_block_tag', tag: 'minecraft:features_cannot_replace' } },
  can_replace_with_barrier: { type: 'minecraft:not', predicate: { type: 'minecraft:matching_block_tag', tag: 'minecraft:lava_pool_stone_cannot_replace' } },
  fluid: { id: 'minecraft:water', properties: { level: '0' } },
});
placed('hot_springs', { feature: id('hot_spring'), placement: surface({ type: 'minecraft:rarity_filter', chance: 3 }) });
feature('ore_sulfur', { type: 'minecraft:ore', discard_chance_on_air_exposure: 0.0, size: 8, targets: [
  { state: { id: id('sulfur_ore') }, target: { predicate_type: 'minecraft:tag_match', tag: 'minecraft:stone_ore_replaceables' } },
  { state: { id: id('basalt_sulfur_ore') }, target: { predicate_type: 'minecraft:block_match', block: 'minecraft:basalt' } }] });
placed('ore_sulfur', { feature: id('ore_sulfur'), placement: [{ type: 'minecraft:count', count: 14 }, { type: 'minecraft:in_square' },
  { type: 'minecraft:height_range', height: { type: 'minecraft:uniform', min_inclusive: { absolute: 0 }, max_inclusive: { absolute: 120 } } }, { type: 'minecraft:biome' }] });

// ---------- Tiere: Spawngruppen, Beute, Futter ----------
const group = (type, min, max, weight) => ({ type, count: { type: 'minecraft:uniform', min_inclusive: min, max_inclusive: max }, weight });
const own = (t, min, max, w) => group(id(t), min, max, w);
const CHICKEN = JSON.parse(fs.readFileSync(path.join(__dirname, 'chicken_loot.json'), 'utf8'));
const looting = CHICKEN.pools[0].entries[0].modifier[1];
const smelt = CHICKEN.pools[1].entries[0].modifier[0];
const drop = (item, min, max, cooked) => ({ rolls: 1, entries: [{ type: 'minecraft:item', name: item, modifier: [
  { type: 'minecraft:set_count', count: { type: 'minecraft:uniform', min, max } }, looting, ...(cooked ? [smelt] : [])] }] });
const mobLoot = (name, pools) => write(NS, 'loot_table/entities/' + name, { type: 'minecraft:entity', pools, random_sequence: id('entities/' + name) });
mobLoot('flamingo', [drop(id('raw_flamingo'), 1, 1, true), drop('minecraft:feather', 0, 2)]);
mobLoot('lava_crab', [drop(id('lava_crab_claw'), 1, 2), drop('minecraft:magma_cream', 0, 1)]);
mobLoot('monitor_lizard', [drop(id('raw_monitor'), 1, 2, true), drop('minecraft:leather', 0, 1)]);
write(NS, 'tags/item/flamingo_food', { values: ['minecraft:cod', 'minecraft:salmon', 'minecraft:kelp'] });
write(NS, 'tags/item/lava_crab_food', { values: ['minecraft:magma_cream', id('fire_lily')] });
write(NS, 'tags/item/monitor_food', { values: ['minecraft:egg', 'minecraft:chicken', id('raw_flamingo')] });

// Verbrannte Monster: Beute.
mobLoot('charred_zombie', [drop('minecraft:rotten_flesh', 0, 2), drop('minecraft:charcoal', 0, 2)]);
mobLoot('ember_skeleton', [drop('minecraft:bone', 0, 2), drop('minecraft:arrow', 0, 2), drop('minecraft:blaze_powder', 0, 1)]);
mobLoot('magma_creeper', [drop('minecraft:gunpowder', 1, 2), drop(id('sulfur'), 0, 2)]);
mobLoot('lava_spider', [drop('minecraft:string', 0, 2), drop('minecraft:magma_cream', 0, 1)]);
mobLoot('crater_lord', [{ rolls: 1, entries: [{ type: 'minecraft:item', name: id('magma_hammer') }] }, drop('minecraft:magma_cream', 3, 6), drop(id('sulfur'), 4, 9), drop('minecraft:obsidian', 2, 4)]);
const MONSTERS = [own('charred_zombie', 2, 4, 90), own('ember_skeleton', 1, 2, 80), own('magma_creeper', 1, 1, 60), own('lava_spider', 1, 2, 70)];

// ---------- Biome ----------
const OWN_VEG = ['basalt_columns', 'trees_ember', 'trees_ember_sparse', 'patch_fire_lily', 'patch_steam_fern'].map(id);
function biome(name, base, o) {
  const b = vanilla('biome/' + base);
  b.temperature = o.temperature; b.downfall = o.downfall; b.has_precipitation = o.downfall > 0;
  b.effects = { water_color: o.water, grass_color: o.grass, foliage_color: o.foliage };
  Object.assign(b.attributes, { 'minecraft:visual/sky_color': o.sky, 'minecraft:visual/fog_color': o.fog, 'minecraft:visual/water_fog_color': o.waterFog });
  if (o.ash) b.attributes['minecraft:visual/ambient_particles'] = { argument: [{ particle: { type: 'minecraft:white_ash' }, probability: o.ash }], modifier: 'append' };
  // Auf den Inseln ersetzen die verbrannten Monster Zombie, Skelett, Creeper und Spinne.
  const sp = b.attributes['minecraft:gameplay/natural_mob_spawns'].argument.spawns_by_category;
  sp.monster = [...sp.monster.filter(m => !['minecraft:zombie', 'minecraft:zombie_villager', 'minecraft:skeleton', 'minecraft:creeper', 'minecraft:spider', 'minecraft:husk', 'minecraft:bogged'].includes(m.type)), ...MONSTERS];
  if (o.creatures) b.attributes['minecraft:gameplay/natural_mob_spawns'].argument.spawns_by_category.creature = o.creatures;
  b.features[1] = [...b.features[1].filter(f => f !== 'minecraft:lake_lava_surface'), ...(o.springs ? [id('hot_springs')] : [])];
  b.features[6] = [...b.features[6], id('ore_sulfur')];
  b.features[9] = [...OWN_VEG.filter(f => o.vegetation.includes(f)), ...b.features[9].filter(f => !(o.dropVeg || []).includes(f))];
  const sorted = {};
  for (const k of Object.keys(b.attributes).sort()) sorted[k] = b.attributes[k];
  b.attributes = sorted;
  write(NS, 'worldgen/biome/' + name, b);
}
// Aschefelder: graue Ascheebene, Basaltsäulen, einzelne Glutbäume, Asche rieselt aus der Luft.
biome('ash_fields', 'savanna', { temperature: 1.2, downfall: 0.0, water: '#4a5a5e', waterFog: '#1e2628', grass: '#8a8a6a', foliage: '#6a7050',
  sky: '#9a9088', fog: '#8a8480', ash: 0.04, creatures: [own('monitor_lizard', 1, 2, 8), own('lava_crab', 2, 3, 6)],
  vegetation: [id('basalt_columns'), id('trees_ember_sparse'), id('patch_fire_lily')],
  dropVeg: ['minecraft:trees_savanna', 'minecraft:patch_tall_grass', 'minecraft:patch_grass_savanna', 'minecraft:flower_warm', 'minecraft:patch_pumpkin', 'minecraft:patch_sugar_cane'] });
// Basaltküste: schwarzer Sand, Basaltfelsen, türkises Wasser.
biome('basalt_coast', 'beach', { temperature: 0.9, downfall: 0.4, water: '#2ec4c0', waterFog: '#0c4a4a', grass: '#6aa84a', foliage: '#4e8a3a',
  sky: '#78b4f0', fog: '#c0dcec', creatures: [own('flamingo', 3, 6, 10), own('lava_crab', 2, 3, 8), group('minecraft:turtle', 2, 5, 3)], vegetation: [id('basalt_columns'), id('patch_steam_fern')], dropVeg: ['minecraft:patch_grass_badlands', 'minecraft:flower_default'] });
// Dampfdschungel: dichter Glutbaumwald, Farne, heiße Quellen.
biome('steam_jungle', 'jungle', { temperature: 0.95, downfall: 0.9, water: '#3ab0a0', waterFog: '#0e3a34', grass: '#4aa83a', foliage: '#3a9030',
  sky: '#8ab0c8', fog: '#d4e0e0', springs: true, creatures: [own('flamingo', 2, 4, 6), own('monitor_lizard', 1, 2, 10), group('minecraft:parrot', 1, 2, 6), group('minecraft:chicken', 2, 4, 6)], vegetation: [id('trees_ember'), id('patch_steam_fern'), id('patch_fire_lily')],
  dropVeg: ['minecraft:trees_jungle', 'minecraft:bamboo_light', 'minecraft:patch_melon'] });

const BIOMES = ['ash_fields', 'basalt_coast', 'steam_jungle'].map(id);
write(NS, 'tags/worldgen/biome/is_volcanic', { values: BIOMES });
for (const t of ['is_overworld', 'has_structure/mineshaft', 'has_structure/ruined_portal_standard']) addToTag(t, BIOMES);
addToTag('is_beach', [id('basalt_coast')]);
addToTag('is_jungle', [id('steam_jungle')]);

// ---------- Oberfläche ----------
const block = s => ({ type: 'minecraft:block', result_state: s });
const noise = (min, max, then) => ({ type: 'minecraft:condition', if_true: { type: 'minecraft:noise_threshold', noise: 'minecraft:surface', min_threshold: min, max_threshold: max }, then_run: then });
const cond = (c, then) => ({ type: 'minecraft:condition', if_true: c, then_run: then });
const seq = (...s) => ({ type: 'minecraft:sequence', sequence: s });
const biomeIs = list => ({ type: 'minecraft:biome', biome_is: list });
const depth = range => ({ type: 'minecraft:stone_depth', add_surface_depth: true, offset: 0, secondary_depth_range: range, surface_type: 'floor' });
const low = { type: 'minecraft:not', invert: { type: 'minecraft:y_above', anchor: { absolute: 65 }, surface_depth_multiplier: 0, add_stone_depth: false } };
const BASALT = block(state('minecraft:basalt', { axis: 'y' }));
write(NS, 'worldgen/material_rule/volcano_surface', cond(biomeIs(BIOMES), seq(
  // Strände und Meeresboden aller Vulkan-Biome: schwarzer Sand.
  cond(low, cond(depth(3), block(id('black_sand')))),
  cond(biomeIs([id('ash_fields')]), seq(
    cond(depth(3), seq(noise(0.35, 10, BASALT), noise(-10, -0.6, block(id('pumice'))), block(id('volcanic_ash')))),
    cond(depth(30), BASALT))),
  cond(biomeIs([id('basalt_coast')]), seq(
    cond('minecraft:on_floor', seq(noise(-0.2, 10, block(id('black_sand'))), BASALT)),
    cond(depth(4), BASALT))),
  cond(biomeIs([id('steam_jungle')]), seq(
    cond('minecraft:on_floor', seq(noise(0.5, 10, block(id('volcanic_ash'))), block('minecraft:grass_block'))),
    cond('minecraft:under_floor', block('minecraft:dirt')),
    cond(depth(12), BASALT))),
)));

// ---------- Der Vulkan ----------
write(NS, 'tags/worldgen/biome/has_structure/volcano', { values: [id('ash_fields'), id('basalt_coast')] });
write(NS, 'worldgen/structure/volcano', { type: id('volcano'), biomes: '#' + id('has_structure/volcano'), spawn_overrides: {},
  step: 'surface_structures', terrain_adaptation: 'none' });
write(NS, 'worldgen/structure_set/volcano', { structures: [{ structure: id('volcano'), weight: 1 }],
  placement: { type: 'minecraft:random_spread', spacing: 12, separation: 5, salt: 73921401 } });
console.log('Vulkan-Weltgenerierung geschrieben.');

// ---------- Bauwerke (Vorlagen aus dem Spieltest "volcanostructures") ----------
const item = (name, weight, min, max, extra) => {
  const modifier = [];
  if (min !== undefined) modifier.push({ type: 'minecraft:set_count', count: { type: 'minecraft:uniform', min, max } });
  if (extra) modifier.push(extra);
  return { type: 'minecraft:item', name: name.includes(':') ? name : id(name), weight, ...(modifier.length ? { modifier } : {}) };
};
const pool = (rolls, entries) => ({ rolls, entries });
const uni = (min, max) => ({ type: 'minecraft:uniform', min, max });
const chest = (name, pools) => write(NS, 'loot_table/chests/' + name, { type: 'minecraft:chest', pools, random_sequence: id('chests/' + name) });
const enchanted = { type: 'minecraft:enchant_randomly', options: '#minecraft:on_random_loot' };
// Das Tagebuch des Forschers: was er auf den Inseln gesehen hat, bevor der Vulkan ausbrach.
const journal = { type: 'minecraft:set_written_book_pages', mode: 'replace_all', pages: [
  'Tag 1: Schwarzer Sand, heiße Quellen, rosa Vögel. Die Insel ist schöner als jede Karte.',
  'Tag 9: Der Berg grollt jede Nacht. Im Krater steht ein alter Tempel. Jemand hat ihn für etwas gebaut, das in der Glut wohnt.',
  'Tag 14: Asche fällt wie Schnee. Etwas Großes hat sich im Krater bewegt. Ich gehe nicht mehr hinauf.'] };
chest('research_station', [
  pool(uni(3, 6), [item('sulfur', 12, 2, 6), item('ember_resin', 10, 1, 4), item('minecraft:paper', 8, 2, 5), item('minecraft:compass', 4, 1, 1),
    item('minecraft:map', 4, 1, 1), item('cooked_flamingo', 8, 1, 3), item('minecraft:glass_bottle', 6, 1, 3), item('minecraft:spyglass', 2, 1, 1)]),
  pool(1, [{ type: 'minecraft:item', name: 'minecraft:written_book', weight: 1, modifier: [journal,
    { type: 'minecraft:set_book_cover', title: 'Forschertagebuch', author: 'Unbekannter Forscher' }] }]),
]);
chest('sulfur_mine', [
  pool(uni(3, 7), [item('sulfur', 20, 3, 9), item('minecraft:gunpowder', 10, 2, 5), item('minecraft:iron_ingot', 8, 1, 3), item('minecraft:coal', 10, 2, 6),
    item('minecraft:iron_pickaxe', 3, 1, 1), item('minecraft:rail', 8, 4, 10), item('ember_torch', 8, 2, 6), item('minecraft:tnt', 2, 1, 2)]),
]);
chest('crater_temple', [
  pool(uni(3, 6), [item('minecraft:gold_ingot', 12, 2, 5), item('minecraft:obsidian', 8, 1, 4), item('minecraft:magma_cream', 10, 1, 3),
    item('minecraft:blaze_powder', 8, 1, 3), item('obsidian_glass', 6, 2, 4), item('minecraft:diamond', 3, 1, 2), item('minecraft:fire_charge', 8, 1, 4)]),
  pool(1, [item('minecraft:book', 4, 1, 1, enchanted), item('minecraft:golden_apple', 3, 1, 1), item('minecraft:enchanted_golden_apple', 1, 1, 1), { type: 'minecraft:empty', weight: 4 }]),
]);
// sink = wie viele Blöcke die Vorlage unter die Oberfläche reicht.
const STRUCTURES = [
  { name: 'research_station', biomes: ['basalt_coast', 'ash_fields'], sink: 1, spacing: 18, separation: 6, salt: 73921402, adapt: 'beard_thin' },
  { name: 'sulfur_mine', biomes: ['ash_fields', 'basalt_coast'], sink: 10, spacing: 10, separation: 4, salt: 73921403, adapt: 'beard_thin' },
  { name: 'crater_temple', biomes: ['ash_fields', 'steam_jungle'], sink: 2, spacing: 20, separation: 7, salt: 73921404, adapt: 'beard_box' },
];
for (const s of STRUCTURES) {
  write(NS, 'tags/worldgen/biome/has_structure/' + s.name, { values: s.biomes.map(id) });
  write(NS, 'worldgen/template_pool/' + s.name, { fallback: 'minecraft:empty', elements: [{ weight: 1, element: {
    element_type: 'minecraft:single_pool_element', location: id(s.name), processors: { processors: [] }, projection: 'rigid' } }] });
  write(NS, 'worldgen/structure/' + s.name, {
    type: id('dry_jigsaw'), biomes: '#' + id('has_structure/' + s.name), max_distance_from_center: 80,
    project_start_to_heightmap: 'WORLD_SURFACE_WG', size: 1, spawn_overrides: {}, start_height: { absolute: -s.sink },
    start_pool: id(s.name), step: 'surface_structures', terrain_adaptation: s.adapt, use_expansion_hack: false });
  write(NS, 'worldgen/structure_set/' + s.name, { structures: [{ structure: id(s.name), weight: 1 }],
    placement: { type: 'minecraft:random_spread', spacing: s.spacing, separation: s.separation, salt: s.salt,
      exclusion_zone: { other_set: id('volcano'), chunk_count: 4 } } });
}
console.log('Vulkan-Bauwerke geschrieben.');

// ---------- Errungenschaften (eigener Reiter) ----------
{
  const where = pred => ({ trigger: 'minecraft:location', conditions: { player: { type: 'minecraft:entity_properties', entity: 'this', predicate: { 'minecraft:location': pred } } } });
  const has = it => ({ trigger: 'minecraft:inventory_changed', conditions: { items: [{ items: it.includes(':') ? it : id(it) }] } });
  const eat = it => ({ trigger: 'minecraft:consume_item', conditions: { item: { items: id(it) } } });
  const killed = type => ({ trigger: 'minecraft:player_killed_entity', conditions: { entity: { type: 'minecraft:entity_properties', entity: 'this', predicate: { 'minecraft:entity_type': id(type) } } } });
  const BURNT = ['charred_zombie', 'ember_skeleton', 'magma_creeper', 'lava_spider'];
  const ADV = [
    { name: 'root', icon: 'volcanic_ash', criteria: { island: where({ biomes: '#' + id('is_volcanic') }) }, root: true },
    { name: 'sulfur_nose', parent: 'root', icon: 'sulfur', criteria: { sulfur: has('sulfur') } },
    { name: 'island_cook', parent: 'root', icon: 'monitor_steak', criteria: { steak: eat('monitor_steak') } },
    { name: 'in_the_middle', parent: 'root', icon: 'minecraft:magma_block', criteria: { volcano: where({ structures: id('volcano') }) } },
    { name: 'explorer_journal', parent: 'root', icon: 'ember_planks', criteria: { station: where({ structures: id('research_station') }) } },
    { name: 'ember_hunter', parent: 'root', icon: 'magma_creeper_spawn_egg', frame: 'goal', xp: 60, all: true,
      criteria: Object.fromEntries(BURNT.map(t => [t, killed(t)])) },
    { name: 'crater_temple', parent: 'in_the_middle', icon: 'chiseled_basalt_bricks', criteria: { temple: where({ structures: id('crater_temple') }) } },
    { name: 'lord_of_the_crater', parent: 'crater_temple', icon: 'magma_hammer', frame: 'challenge', xp: 150, criteria: { lord: killed('crater_lord') } },
  ];
  for (const a of ADV) {
    const display = { icon: { id: a.icon.includes(':') ? a.icon : id(a.icon) }, title: { translate: 'advancements.lostchapters.volcano.' + a.name + '.title' },
      description: { translate: 'advancements.lostchapters.volcano.' + a.name + '.description' } };
    if (a.frame) display.frame = a.frame;
    if (a.root) Object.assign(display, { background: id('block/basalt_bricks'), show_toast: true, announce_to_chat: false });
    const out = { criteria: a.criteria, display, requirements: a.all ? Object.keys(a.criteria).map(k => [k]) : [Object.keys(a.criteria)] };
    if (a.parent) out.parent = id('volcano/' + a.parent);
    if (a.xp) out.rewards = { experience: a.xp };
    write(NS, 'advancement/volcano/' + a.name, out);
  }
  console.log('Vulkan-Errungenschaften geschrieben.');
}
