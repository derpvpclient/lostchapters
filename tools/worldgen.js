// Erzeugt die Weltgenerierung (Biome, Features, Oberflächen) als Daten.
// Aufruf: node tools/worldgen.js   -> schreibt nach src/main/resources/data
// Ein neues Kapitel bekommt hier einen eigenen Abschnitt, alles andere bleibt gleich.
const fs = require('fs');
const path = require('path');
const ROOT = path.join(__dirname, '..', 'src', 'main', 'resources', 'data');
const NS = 'lostchapters';
const id = p => `${NS}:${p}`;
function write(ns, file, obj) {
  const f = path.join(ROOT, ns, file + '.json');
  fs.mkdirSync(path.dirname(f), { recursive: true });
  fs.writeFileSync(f, JSON.stringify(obj, null, 2) + '\n');
}
const feature = (name, obj) => write(NS, 'worldgen/feature/' + name, obj);
const placed = (name, obj) => write(NS, 'worldgen/placed_feature/' + name, obj);
const tri = r => ({ type: 'minecraft:trapezoid', max: r, min: -r, plateau: 0 });

// ---------- Kapitel 1: Das Moor ----------
const BOG_GROUND = [id('peat'), id('bog_soil'), id('sphagnum_moss'), id('wet_sphagnum_moss'), 'minecraft:grass_block', 'minecraft:dirt', 'minecraft:mud', 'minecraft:moss_block'];

// Pflanzenflecken: N Flecken je Chunk, je Fleck T Versuche im Umkreis R.
function plantPatch(name, state, patches, tries, radius, rarity) {
  feature(name, { type: 'minecraft:simple_block', to_place: state });
  const placement = [];
  if (rarity) placement.push({ type: 'minecraft:rarity_filter', chance: rarity });
  placement.push({ type: 'minecraft:count', count: patches }, { type: 'minecraft:in_square' },
    { type: 'minecraft:heightmap', heightmap: 'WORLD_SURFACE_WG' }, { type: 'minecraft:biome' },
    { type: 'minecraft:count', count: tries }, { type: 'minecraft:offset', x: tri(radius), y: tri(2), z: tri(radius) },
    { type: 'minecraft:block_predicate_filter', predicate: { type: 'minecraft:all_of', predicates: [
      { type: 'minecraft:matching_block_tag', tag: 'minecraft:air' },
      { type: 'minecraft:would_survive', state: { id: state.id.replace(/\[.*/, '') } }] } });
  placed('patch_' + name, { feature: id(name), placement });
}
plantPatch('cotton_grass', { id: id('cotton_grass') }, 6, 24, 6);
plantPatch('cotton_grass_sparse', { id: id('cotton_grass') }, 1, 12, 4);
plantPatch('sundew', { id: id('sundew') }, 2, 10, 3);
plantPatch('cranberry_bush', { id: id('cranberry_bush'), properties: { age: '3' } }, 1, 14, 4, 2);

// Erlen: dicht im Erlenbruch, vereinzelt im Hochmoor.
function trees(name, featureName, count, rarity) {
  const placement = [];
  if (rarity) placement.push({ type: 'minecraft:rarity_filter', chance: rarity });
  placement.push({ type: 'minecraft:count', count }, { type: 'minecraft:in_square' },
    { type: 'minecraft:surface_water_depth_filter', max_water_depth: 2 },
    { type: 'minecraft:heightmap', heightmap: 'OCEAN_FLOOR' }, { type: 'minecraft:biome' },
    { type: 'minecraft:block_predicate_filter', predicate: { type: 'minecraft:would_survive', state: { id: id('alder_sapling'), properties: { stage: '0' } } } });
  placed(name, { feature: id(featureName), placement });
}
trees('trees_alder_carr', 'alder_bog', { type: 'minecraft:weighted_list', distribution: [{ data: 7, weight: 3 }, { data: 9, weight: 1 }] });
trees('trees_alder_sparse', 'alder_mix', 1, 4);

// Moortümpel: kleine Seen mit Torfrand.
feature('bog_pond', {
  type: 'minecraft:lake', barrier: { id: id('peat') },
  can_place_feature: { type: 'minecraft:true' },
  can_replace_with_air_or_fluid: { type: 'minecraft:not', predicate: { type: 'minecraft:matching_block_tag', tag: 'minecraft:features_cannot_replace' } },
  can_replace_with_barrier: { type: 'minecraft:not', predicate: { type: 'minecraft:matching_block_tag', tag: 'minecraft:lava_pool_stone_cannot_replace' } },
  fluid: { id: 'minecraft:water', properties: { level: '0' } }
});
const pond = (name, count, rarity) => placed(name, { feature: id('bog_pond'), placement: [
  ...(rarity ? [{ type: 'minecraft:rarity_filter', chance: rarity }] : []),
  { type: 'minecraft:count', count }, { type: 'minecraft:in_square' },
  { type: 'minecraft:heightmap', heightmap: 'WORLD_SURFACE_WG' }, { type: 'minecraft:biome' }] });
pond('bog_ponds', 6);
pond('bog_ponds_rare', 1, 3);
pond('bog_ponds_few', 3);

// Raseneisenerz knapp unter der Oberfläche, Torfscheiben unter Wasser.
feature('ore_bog_iron', { type: 'minecraft:ore', discard_chance_on_air_exposure: 0.3, size: 7, targets: [
  { state: { id: id('bog_iron_ore') }, target: { predicate_type: 'minecraft:block_match', block: id('peat') } },
  { state: { id: id('bog_iron_ore') }, target: { predicate_type: 'minecraft:block_match', block: 'minecraft:dirt' } }] });
placed('ore_bog_iron', { feature: id('ore_bog_iron'), placement: [{ type: 'minecraft:count', count: 6 }, { type: 'minecraft:in_square' },
  { type: 'minecraft:height_range', height: { type: 'minecraft:uniform', min_inclusive: { absolute: 50 }, max_inclusive: { absolute: 72 } } }, { type: 'minecraft:biome' }] });
feature('disk_peat', { type: 'minecraft:disk', half_height: 1, radius: { type: 'minecraft:uniform', min_inclusive: 2, max_inclusive: 4 },
  state_provider: { id: id('peat') }, target: { type: 'minecraft:matching_blocks', blocks: ['minecraft:dirt', 'minecraft:clay', 'minecraft:sand', 'minecraft:gravel', 'minecraft:mud'] } });
placed('disk_peat', { feature: id('disk_peat'), placement: [{ type: 'minecraft:count', count: 3 }, { type: 'minecraft:in_square' },
  { type: 'minecraft:heightmap', heightmap: 'OCEAN_FLOOR_WG' },
  { type: 'minecraft:block_predicate_filter', predicate: { type: 'minecraft:matching_fluids', fluids: 'minecraft:water', state: { source: 'true' } } }, { type: 'minecraft:biome' }] });

// ---------- Eigene Gestalt je Biom ----------
plantPatch('cotton_grass_sea', { id: id('cotton_grass') }, 14, 48, 8);
// Wurzelwald: hohe Erlen auf Stelzwurzeln mit Hängemoos, dazwischen uralte Riesenerlen.
const ROOTS = { type: 'minecraft:mangrove_root_placer',
  above_root_placement: { above_root_placement_chance: 0.6, above_root_provider: { id: 'minecraft:moss_carpet' } },
  mangrove_root_placement: { can_grow_through: '#minecraft:mangrove_roots_can_grow_through', max_root_length: 12, max_root_width: 6,
    muddy_roots_in: ['minecraft:mud'], muddy_roots_provider: { id: 'minecraft:muddy_mangrove_roots', properties: { axis: 'y' } },
    random_skew_chance: 0.2 },
  root_provider: { id: id('alder_wood'), properties: { axis: 'y' } },
  trunk_offset_y: { type: 'minecraft:uniform', min_inclusive: 2, max_inclusive: 4 } };
const ALDER_LEAVES = { id: id('alder_leaves'), properties: { distance: '7', persistent: 'false', waterlogged: 'false' } };
const MOSS = { type: 'minecraft:attached_to_leaves', block_provider: { id: 'minecraft:pale_hanging_moss' },
  directions: ['down'], exclusion_radius_xz: 0, exclusion_radius_y: 0, probability: 0.25, required_empty_blocks: 1 };
feature('stilt_alder', { type: 'minecraft:tree', below_trunk_provider: 'minecraft:soil_beneath_tree', ignore_vines: true,
  decorators: [{ type: 'minecraft:leave_vine', probability: 0.3 }, MOSS],
  foliage_placer: { type: 'minecraft:random_spread_foliage_placer', foliage_height: 3, leaf_placement_attempts: 110, offset: 0, radius: 4 },
  foliage_provider: ALDER_LEAVES, minimum_size: { type: 'minecraft:two_layers_feature_size', limit: 2, lower_size: 0, upper_size: 2 },
  root_placer: ROOTS,
  trunk_placer: { type: 'minecraft:straight_trunk_placer', base_height: 9, height_rand_a: 4, height_rand_b: 3 },
  trunk_provider: { id: id('alder_log'), properties: { axis: 'y' } } });
feature('giant_alder', { type: 'minecraft:tree', below_trunk_provider: 'minecraft:soil_beneath_tree', ignore_vines: true,
  decorators: [{ type: 'minecraft:leave_vine', probability: 0.4 }, { type: 'minecraft:trunk_vine' }, MOSS],
  foliage_placer: { type: 'minecraft:jungle_foliage_placer', height: 3, offset: 0, radius: 3 },
  foliage_provider: ALDER_LEAVES, minimum_size: { type: 'minecraft:two_layers_feature_size', limit: 1, lower_size: 1, upper_size: 2 },
  trunk_placer: { type: 'minecraft:giant_trunk_placer', base_height: 20, height_rand_a: 6, height_rand_b: 8 },
  trunk_provider: { id: id('alder_log'), properties: { axis: 'y' } } });
trees('trees_stilt_alder', 'stilt_alder_mix', { type: 'minecraft:weighted_list', distribution: [{ data: 5, weight: 3 }, { data: 7, weight: 1 }] });
trees('trees_giant_alder', 'giant_alder', 1, 3);
feature('moss_floor', { type: 'minecraft:vegetation_patch', depth: 1, extra_bottom_block_chance: 0, extra_edge_column_chance: 0.3,
  ground_state: { id: 'minecraft:moss_block' }, replaceable: '#minecraft:moss_replaceable', surface: 'floor',
  vegetation_chance: 0.25, vegetation_feature: { feature: { type: 'minecraft:simple_block', to_place: { id: 'minecraft:moss_carpet' } }, placement: [] },
  vertical_range: 3, xz_radius: { type: 'minecraft:uniform', min_inclusive: 3, max_inclusive: 6 } });
placed('moss_floor', { feature: id('moss_floor'), placement: [{ type: 'minecraft:count', count: 3 }, { type: 'minecraft:in_square' },
  { type: 'minecraft:heightmap', heightmap: 'WORLD_SURFACE_WG' }, { type: 'minecraft:biome' }] });
// Irrlichtmoor: abgestorbene, silbrige Baumstümpfe ragen aus dem Wollgras.
feature('dead_snag', { type: 'minecraft:block_column', direction: 'up', prioritize_tip: false,
  allowed_placement: { type: 'minecraft:matching_blocks', blocks: 'minecraft:air' },
  layers: [{ height: { type: 'minecraft:uniform', min_inclusive: 2, max_inclusive: 5 }, provider: { id: id('alder_log'), properties: { axis: 'y' } } }] });
placed('dead_snags', { feature: id('dead_snag_mix'), placement: [{ type: 'minecraft:count', count: 2 }, { type: 'minecraft:in_square' },
  { type: 'minecraft:heightmap', heightmap: 'WORLD_SURFACE_WG' }, { type: 'minecraft:biome' },
  { type: 'minecraft:block_predicate_filter', predicate: { type: 'minecraft:all_of', predicates: [
    { type: 'minecraft:matching_blocks', blocks: 'minecraft:air' },
    { type: 'minecraft:matching_blocks', offset: [0, -1, 0], blocks: [id('peat'), id('sphagnum_moss'), id('bog_soil'), 'minecraft:grass_block'] }] } }] });
// Bernsteinsee: leuchtende Bernsteinsäulen wachsen aus dem Wasser.
feature('amber_column', { type: 'minecraft:block_column', direction: 'up', prioritize_tip: true,
  allowed_placement: { type: 'minecraft:any_of', predicates: [{ type: 'minecraft:matching_blocks', blocks: ['minecraft:air', 'minecraft:water'] }] },
  layers: [{ height: { type: 'minecraft:uniform', min_inclusive: 2, max_inclusive: 4 }, provider: { id: id('amber_block') } },
    { height: 1, provider: { id: id('amber_lantern') } }] });
placed('amber_columns', { feature: id('amber_column'), placement: [{ type: 'minecraft:rarity_filter', chance: 2 }, { type: 'minecraft:in_square' },
  { type: 'minecraft:heightmap', heightmap: 'OCEAN_FLOOR' },
  { type: 'minecraft:block_predicate_filter', predicate: { type: 'minecraft:matching_fluids', fluids: 'minecraft:water' } }, { type: 'minecraft:biome' }] });
pond('amber_ponds', 12);

// Biome. Untergrund und Erze wie im Sumpf, eigene Pflanzen und Farben.
const swamp = JSON.parse(fs.readFileSync(path.join(__dirname, 'swamp.json'), 'utf8'));
function biome(name, o) {
  const b = JSON.parse(JSON.stringify(swamp));
  b.temperature = o.temperature; b.downfall = o.downfall;
  b.effects = { water_color: o.water || '#4b4630', foliage_color: o.foliage, grass_color: o.grass, dry_foliage_color: '#7b5334' };
  b.attributes['minecraft:visual/water_fog_color'] = o.waterFog || '#211d10';
  b.attributes['minecraft:visual/sky_color'] = o.sky;
  const spawns = b.attributes['minecraft:gameplay/natural_mob_spawns'].argument.spawns_by_category;
  spawns.creature = o.creatures;
  spawns.monster = spawns.monster.filter(m => m.type !== 'minecraft:witch' && m.type !== 'minecraft:bogged');
  b.features[6] = b.features[6].filter(f => f !== 'minecraft:disk_clay').concat([id('ore_bog_iron'), id('disk_peat')]);
  b.features[1] = [...b.features[1].filter(f => f !== 'minecraft:lake_lava_surface'), ...o.lakes];
  // Reihenfolge muss bei allen Biomen gleich sein: Vanilla-Features in Vanilla-Reihenfolge, eigene in OWN-Reihenfolge davor.
  const vanilla = swamp.features[9].filter(f => o.vegetation.includes(f));
  const own = OWN.filter(f => o.vegetation.includes(f));
  b.features[9] = [vanilla[0], ...own, ...vanilla.slice(1)];
  write(NS, 'worldgen/biome/' + name, b);
}
const OWN = ['moss_floor', 'trees_giant_alder', 'trees_stilt_alder', 'trees_alder_carr', 'trees_alder_sparse', 'dead_snags', 'amber_columns', 'patch_cotton_grass_sea', 'patch_cotton_grass', 'patch_cotton_grass_sparse', 'patch_sundew', 'patch_cranberry_bush'].map(id);
const frogs = { type: 'minecraft:frog', count: { type: 'minecraft:uniform', min_inclusive: 2, max_inclusive: 5 }, weight: 10 };
const common = ['minecraft:glow_lichen', 'minecraft:patch_grass_normal', 'minecraft:brown_mushroom_swamp', 'minecraft:red_mushroom_swamp', 'minecraft:patch_waterlily'];
biome('raised_bog', { temperature: 0.5, downfall: 0.9, grass: '#c2a65a', foliage: '#9a8a48', sky: '#8698ad', water: '#4a3520', waterFog: '#1e140a',
  creatures: [{ type: 'minecraft:sheep', count: 4, weight: 8 }, { type: 'minecraft:rabbit', count: 3, weight: 6 }, frogs],
  lakes: [id('bog_ponds_few')],
  vegetation: [...common, id('dead_snags'), id('amber_columns'), id('patch_cotton_grass_sea'), id('patch_sundew'), id('patch_cranberry_bush'), 'minecraft:patch_firefly_bush_swamp'] });
biome('alder_carr', { temperature: 0.6, downfall: 1.0, grass: '#3f6e28', foliage: '#2e5c1c', sky: '#55784a', water: '#24402a', waterFog: '#0f1f12',
  creatures: [{ type: 'minecraft:pig', count: 4, weight: 6 }, { type: 'minecraft:chicken', count: 4, weight: 6 }, frogs],
  lakes: [],
  vegetation: [...common, id('moss_floor'), id('trees_giant_alder'), id('trees_stilt_alder'), 'minecraft:patch_sugar_cane_swamp', 'minecraft:patch_firefly_bush_near_water_swamp', 'minecraft:seagrass_swamp'] });
biome('bog_lake', { temperature: 0.7, downfall: 0.8, grass: '#b4a644', foliage: '#9aa040', sky: '#f2b866', water: '#d98a1a', waterFog: '#6e3c08',
  creatures: [frogs],
  lakes: [id('amber_ponds')],
  vegetation: [...common, id('trees_alder_sparse'), id('amber_columns'), id('patch_cotton_grass_sparse'), id('patch_sundew'), 'minecraft:seagrass_swamp', 'minecraft:patch_firefly_bush_near_water_swamp'] });

// Biome-Tags.
const BIOMES = ['raised_bog', 'alder_carr', 'bog_lake'].map(id);
write(NS, 'tags/worldgen/biome/is_moor', { values: BIOMES });
for (const t of ['is_overworld', 'allows_surface_slime_spawns', 'stronghold_biased_to', 'has_structure/mineshaft', 'has_structure/trial_chambers', 'has_structure/ruined_portal_swamp', 'water_on_map_outlines'])
  write('minecraft', 'tags/worldgen/biome/' + t, { replace: false, values: BIOMES });
write('minecraft', 'tags/worldgen/biome/is_forest', { replace: false, values: [id('alder_carr')] });

// Oberfläche: Torf statt Erde, Torfmoos und Moorboden in Flecken.
const block = s => ({ type: 'minecraft:block', result_state: s });
const noise = (min, max, then) => ({ type: 'minecraft:condition', if_true: { type: 'minecraft:noise_threshold', noise: 'minecraft:surface', min_threshold: min, max_threshold: max }, then_run: then });
const cond = (c, then) => ({ type: 'minecraft:condition', if_true: c, then_run: then });
const seq = (...s) => ({ type: 'minecraft:sequence', sequence: s });
const biomeIs = list => ({ type: 'minecraft:biome', biome_is: list });
const OPEN = [id('raised_bog'), id('bog_lake')];
write(NS, 'worldgen/material_rule/bog_surface', cond(biomeIs(BIOMES), seq(
  cond('minecraft:on_floor', seq(
    cond('minecraft:not_underwater', seq(
      cond(biomeIs(OPEN), seq(
        noise(0.25, 10, block(id('sphagnum_moss'))),
        noise(-10, -0.45, block(id('bog_soil'))),
        block(id('peat')))),
      noise(-10, -0.4, block(id('bog_soil'))),
      noise(0.45, 10, block('minecraft:moss_block')),
      block('minecraft:grass_block'))),
    block(id('peat')))),
  cond('minecraft:under_floor', block(id('peat'))),
  cond(biomeIs(OPEN), cond('minecraft:deep_under_floor', block(id('peat')))))));

// Die Oberflächenregel der Oberwelt bekommt die Moorregel vorangestellt.
const overworld = JSON.parse(fs.readFileSync(path.join(__dirname, 'overworld_material_rule.json'), 'utf8'));
for (const step of overworld.sequence) {
  if (step && step.then_run === 'minecraft:overworld/surface') step.then_run = seq(id('bog_surface'), id('coast_surface'), id('volcano_surface'), id('shroom_surface'), id('prehistoric_surface'), id('storm_surface'), id('caravan_surface'), 'minecraft:overworld/surface');
}
write('minecraft', 'worldgen/material_rule/overworld', overworld);
console.log('Weltgenerierung geschrieben.');

// ---------- Beute der Mobs ----------
// Jeder Drop hat einen Zweck. Fleisch wird gebraten, wenn das Tier brennt oder die Waffe Verbrennung hat.
const VANILLA_CHICKEN = JSON.parse(fs.readFileSync(path.join(__dirname, 'chicken_loot.json'), 'utf8'));
function mobLoot(name, pools) {
  write(NS, 'loot_table/entities/' + name, { type: 'minecraft:entity', pools, random_sequence: id('entities/' + name) });
}
const looting = VANILLA_CHICKEN.pools[0].entries[0].modifier[1];
const smelt = VANILLA_CHICKEN.pools[1].entries[0].modifier[0];
const drop = (item, min, max, cooked) => ({ rolls: 1, entries: [{ type: 'minecraft:item', name: item, modifier: [
  ...(cooked ? [smelt] : []),
  { type: 'minecraft:set_count', count: { type: 'minecraft:uniform', min, max } }, looting] }] });
mobLoot('crane', [drop(id('crane_feather'), 1, 3), drop(id('raw_crane'), 1, 1, true)]);
mobLoot('beaver', [drop(id('beaver_pelt'), 0, 1), drop(id('raw_beaver'), 1, 2, true), drop('minecraft:stick', 0, 2)]);
write(NS, 'tags/item/crane_food', { values: ['minecraft:cod', 'minecraft:salmon', id('cranberries')] });
write(NS, 'tags/item/beaver_food', { values: [id('alder_sapling'), id('alder_bark'), 'minecraft:sweet_berries'] });

// Wo die Tiere leben.
function addSpawn(biomeName, category, entry) {
  const f = path.join(ROOT, NS, 'worldgen/biome/' + biomeName + '.json');
  const b = JSON.parse(fs.readFileSync(f, 'utf8'));
  b.attributes['minecraft:gameplay/natural_mob_spawns'].argument.spawns_by_category[category].push(entry);
  fs.writeFileSync(f, JSON.stringify(b, null, 2) + '\n');
}
const group = (type, min, max, weight) => ({ type: id(type), count: { type: 'minecraft:uniform', min_inclusive: min, max_inclusive: max }, weight });
addSpawn('raised_bog', 'creature', group('crane', 2, 4, 12));
addSpawn('bog_lake', 'creature', group('crane', 2, 3, 10));
addSpawn('raised_bog', 'creature', group('beaver', 1, 3, 8));
addSpawn('alder_carr', 'creature', group('beaver', 2, 3, 12));
console.log('Beute und Tiere geschrieben.');

// ---------- Brauen ----------
// Irrlichtglut braut wie eine goldene Karotte Nachtsicht, in allen drei Trankformen.
const BREW = JSON.parse(fs.readFileSync(path.join(__dirname, 'brew_template.json'), 'utf8'));
for (const form of ['potion', 'splash_potion', 'lingering_potion']) {
  const r = JSON.parse(JSON.stringify(BREW).replaceAll('minecraft:potion"', 'minecraft:' + form + '"'));
  r.reagent = { item: id('wisp_ember') };
  write(NS, 'recipe/brewing/' + form + '_awkward_wisp_ember', r);
}
console.log('Braurezepte geschrieben.');

// ---------- Irrlichter ----------
mobLoot('wisp', [drop(id('wisp_ember'), 1, 2)]);
for (const b of ['raised_bog', 'bog_lake', 'alder_carr']) addSpawn(b, 'ambient', group('wisp', 1, 3, b === 'alder_carr' ? 4 : b === 'raised_bog' ? 18 : 8));
write(NS, 'tags/worldgen/structure/wisp_treasure', { values: ['#minecraft:on_treasure_maps', '#minecraft:ruined_portal', '#minecraft:abandoned_camp', '#minecraft:shipwreck'] });
console.log('Irrlichter geschrieben.');

// ---------- Moorleiche, Moorschrat, Moorstiefel ----------
const rare = (item, chance, bonus) => ({ rolls: 1, entries: [{ type: 'minecraft:item', name: item }], conditions: [
  { type: 'minecraft:killed_by_player' },
  { type: 'minecraft:random_chance_with_enchanted_bonus', enchantment: 'minecraft:looting', unenchanted_chance: chance,
    enchanted_chance: { type: 'minecraft:linear', base: chance + bonus, per_level_above_first: bonus } }] });
mobLoot('bog_body', [drop('minecraft:rotten_flesh', 0, 2), drop(id('peat'), 0, 2), rare(id('bog_amber'), 0.25, 0.05), rare(id('bronze_fibula'), 0.04, 0.02)]);
mobLoot('bog_schrat', [drop(id('sphagnum_moss'), 1, 3), drop(id('schrat_root'), 1, 1)]);
for (const b of ['raised_bog', 'bog_lake']) addSpawn(b, 'monster', group('bog_body', 1, 2, 60));
addSpawn('alder_carr', 'monster', group('bog_body', 1, 1, 25));
addSpawn('raised_bog', 'creature', group('bog_schrat', 1, 1, 2));
addSpawn('alder_carr', 'creature', group('bog_schrat', 1, 1, 3));
write(NS, 'tags/item/repairs_bog_boots', { values: [id('beaver_pelt')] });
for (const t of ['foot_armor', 'enchantable/foot_armor', 'enchantable/armor', 'enchantable/equippable', 'enchantable/durability', 'enchantable/vanishing']) {
  write('minecraft', 'tags/item/' + t, { replace: false, values: [id('bog_boots')] });
}
console.log('Moorleiche und Moorschrat geschrieben.');

// ---------- Schritt 3: Bauwerke, Schätze, Boss ----------
const item = (name, weight, min, max, extra) => {
  const e = { type: 'minecraft:item', name: name.includes(':') ? name : id(name), weight };
  const mods = [];
  if (min !== undefined) mods.push({ type: 'minecraft:set_count', count: min === max ? min : { type: 'minecraft:uniform', min, max } });
  if (extra) mods.push(extra);
  if (mods.length) e.modifier = mods;
  return e;
};
const enchanted = { type: 'minecraft:enchant_randomly', options: '#minecraft:on_random_loot' };
const pool = (rolls, entries) => ({ rolls, entries });
const range = (min, max) => ({ type: 'minecraft:uniform', min, max });
function chest(name, pools) {
  write(NS, 'loot_table/chests/' + name, { type: 'minecraft:chest', pools, random_sequence: id('chests/' + name) });
}
// Hünengrab: Grabbeigaben aus der Bronzezeit.
chest('barrow', [
  pool(1, [item('bronze_fibula', 1, 1, 1)]),
  pool(range(3, 6), [
    item('bog_amber', 20, 1, 4), item('minecraft:gold_nugget', 15, 3, 9), item('minecraft:copper_ingot', 15, 2, 6),
    item('minecraft:bone', 12, 1, 4), item('minecraft:raw_gold', 6, 1, 3), item('wisp_ember', 8, 1, 2),
    item('minecraft:golden_sword', 5, 1, 1, enchanted), item('minecraft:golden_axe', 4, 1, 1, enchanted),
    item('minecraft:golden_helmet', 3, 1, 1, enchanted), item('minecraft:emerald', 6, 1, 3), item('minecraft:name_tag', 2, 1, 1)]),
]);
// Moorkloster: Vorräte und Wissen der Mönche.
chest('monastery', [
  pool(range(4, 8), [
    item('minecraft:book', 15, 1, 3), item('minecraft:paper', 15, 2, 6), item('minecraft:candle', 10, 1, 3),
    item('cranberries', 15, 3, 8), item('cranberry_pie', 8, 1, 2), item('bog_stew', 5, 1, 1),
    item('minecraft:glass_bottle', 10, 1, 4), item('wisp_ember', 8, 1, 3), item('minecraft:brewing_stand', 2, 1, 1),
    item('bog_amber', 10, 1, 3), item('minecraft:emerald', 6, 1, 4)]),
  pool(1, [item('minecraft:book', 6, 1, 1, enchanted), item('bronze_fibula', 2, 1, 1),
    item('wisp_in_a_bottle', 2, 1, 1), item('minecraft:golden_apple', 2, 1, 1), item('minecraft:experience_bottle', 4, 2, 5)]),
]);
// Bohlenweg: was Reisende verloren haben.
chest('boardwalk', [
  pool(range(2, 5), [
    item('minecraft:bread', 15, 1, 3), item('cooked_crane', 10, 1, 2), item('minecraft:torch', 10, 2, 6),
    item('minecraft:stick', 10, 2, 6), item('alder_bark', 10, 1, 4), item('minecraft:iron_nugget', 10, 2, 7),
    item('minecraft:glass_bottle', 8, 1, 2), item('bog_boots', 2, 1, 1), item('minecraft:map', 3, 1, 1)]),
]);
write(NS, 'loot_table/archaeology/barrow', { type: 'minecraft:archaeology', pools: [pool(1, [
  item('bog_amber', 6), item('bronze_fibula', 2), item('minecraft:gold_nugget', 5), item('minecraft:bone', 5),
  item('minecraft:copper_ingot', 4), item('peat', 4), item('minecraft:emerald', 2)])], random_sequence: id('archaeology/barrow') });
mobLoot('bog_warden', [
  pool(1, [item('heart_of_the_bog', 1)]),
  pool(1, [item('bog_amber', 1, 6, 12)]),
  pool(1, [item('schrat_root', 1, 3, 6)]),
  pool(1, [item('bronze_fibula', 1, 0, 2)]),
]);

// Bauwerke. Jedes besteht aus einer Vorlage (structure/<name>.nbt), gebaut vom Spieltest "structures".
// sink = wie viele Blöcke die Vorlage unter die Oberfläche reicht.
const STRUCTURES = [
  { name: 'barrow', biomes: ['raised_bog', 'bog_lake'], sink: 7, spacing: 24, separation: 8, salt: 51837201, adapt: 'beard_thin' },
  { name: 'boardwalk', biomes: ['raised_bog', 'bog_lake', 'alder_carr'], sink: 5, spacing: 14, separation: 5, salt: 51837202, adapt: 'none' },
  { name: 'monastery', biomes: ['raised_bog', 'alder_carr'], sink: 4, spacing: 40, separation: 14, salt: 51837203, adapt: 'beard_box' },
];
for (const s of STRUCTURES) {
  write(NS, 'tags/worldgen/biome/has_structure/' + s.name, { values: s.biomes.map(id) });
  write(NS, 'worldgen/template_pool/' + s.name, { fallback: 'minecraft:empty', elements: [{ weight: 1, element: {
    element_type: 'minecraft:single_pool_element', location: id(s.name), processors: { processors: [] }, projection: 'rigid' } }] });
  write(NS, 'worldgen/structure/' + s.name, {
    type: 'minecraft:jigsaw', biomes: '#' + id('has_structure/' + s.name), max_distance_from_center: 80,
    project_start_to_heightmap: 'WORLD_SURFACE_WG', size: 1, spawn_overrides: {}, start_height: { absolute: -s.sink },
    start_pool: id(s.name), step: 'surface_structures', terrain_adaptation: s.adapt, use_expansion_hack: false });
  write(NS, 'worldgen/structure_set/' + s.name, { structures: [{ structure: id(s.name), weight: 1 }],
    placement: { type: 'minecraft:random_spread', spacing: s.spacing, separation: s.separation, salt: s.salt } });
}
// Das Irrlicht aus der Flasche führt zu Hünengräbern und zum Kloster (und den alten Vanilla-Schätzen).
write(NS, 'tags/worldgen/structure/wisp_treasure', { values: [id('barrow'), id('monastery'),
  '#minecraft:on_treasure_maps', '#minecraft:ruined_portal', '#minecraft:abandoned_camp', '#minecraft:shipwreck'] });
console.log('Bauwerke und Schätze geschrieben.');

// ---------- Stimmung: Nebel, Himmel, Klänge ----------
const MOOD = {
  raised_bog: { fog: '#a6aeb0', sky: '#8698ad', start: 0.15, end: 0.6, particles: [['minecraft:end_rod', 0.0012], ['minecraft:spore_blossom_air', 0.004]] },
  bog_lake: { fog: '#e0a858', sky: '#f2b866', start: 0.2, end: 0.7, particles: [['minecraft:wax_on', 0.004]] },
  alder_carr: { fog: '#2c4428', sky: '#55784a', start: 0.05, end: 0.35, particles: [['minecraft:firefly', 0.012]] },
};
for (const [name, m] of Object.entries(MOOD)) {
  const f = path.join(ROOT, NS, 'worldgen/biome/' + name + '.json');
  const b = JSON.parse(fs.readFileSync(f, 'utf8'));
  Object.assign(b.attributes, {
    'minecraft:visual/fog_color': m.fog,
    'minecraft:visual/sky_color': m.sky,
    'minecraft:visual/fog_start_distance': { argument: m.start, modifier: 'multiply' },
    'minecraft:visual/fog_end_distance': { argument: m.end, modifier: 'multiply' },
    'minecraft:visual/ambient_particles': { argument: m.particles.map(([t, p]) => ({ particle: { type: t }, probability: p })), modifier: 'append' },
    'minecraft:audio/ambient_sounds': {
      additions: { sound: 'minecraft:entity.frog.ambient', tick_chance: 0.0035 },
      mood: { block_search_extent: 8, offset: 2.0, sound: 'minecraft:ambient.cave', tick_delay: 6000 },
    },
  });
  const sorted = {};
  for (const k of Object.keys(b.attributes).sort()) sorted[k] = b.attributes[k];
  b.attributes = sorted;
  fs.writeFileSync(f, JSON.stringify(b, null, 2) + '\n');
}
console.log('Moor-Stimmung geschrieben.');

// ---------- Fortschritte ----------
// Texte stehen in LangGen unter advancements.lostchapters.<name>.title/.description.
const where = (pred) => ({ trigger: 'minecraft:location', conditions: { player: { type: 'minecraft:entity_properties', entity: 'this', predicate: { 'minecraft:location': pred } } } });
const has = (it) => ({ trigger: 'minecraft:inventory_changed', conditions: { items: [{ items: id(it) }] } });
const eat = (it) => ({ trigger: 'minecraft:consume_item', conditions: { item: { items: id(it) } } });
const killed = (type) => ({ trigger: 'minecraft:player_killed_entity', conditions: { entity: { type: 'minecraft:entity_properties', entity: 'this', predicate: { 'minecraft:entity_type': id(type) } } } });
const ADV = [
  { name: 'root', icon: 'peat', criteria: { moor: where({ biomes: '#' + id('is_moor') }) }, root: true },
  { name: 'peat_cutter', parent: 'root', icon: 'dried_peat', criteria: { peat: has('peat') } },
  { name: 'dry_feet', parent: 'peat_cutter', icon: 'bog_boots', criteria: { boots: has('bog_boots') } },
  { name: 'bog_stew', parent: 'root', icon: 'bog_stew', criteria: { stew: eat('bog_stew') } },
  { name: 'beaver_friend', parent: 'root', icon: 'alder_bark', criteria: { tame: { trigger: 'minecraft:tame_animal',
    conditions: { entity: { type: 'minecraft:entity_properties', entity: 'this', predicate: { 'minecraft:entity_type': id('beaver') } } } } } },
  { name: 'wisp_catcher', parent: 'root', icon: 'wisp_in_a_bottle', criteria: { bottle: has('wisp_in_a_bottle') } },
  { name: 'all_moors', parent: 'root', icon: 'cotton_grass', frame: 'goal', xp: 50,
    criteria: Object.fromEntries(['raised_bog', 'alder_carr'].map(b => [b, where({ biomes: id(b) })])) },
  { name: 'barrow', parent: 'root', icon: 'mossy_peat_bricks', criteria: { barrow: where({ structures: id('barrow') }) } },
  { name: 'grave_robber', parent: 'barrow', icon: 'bronze_fibula', criteria: { fibula: has('bronze_fibula') } },
  { name: 'monastery', parent: 'grave_robber', icon: 'chiseled_peat_bricks', criteria: { monastery: where({ structures: id('monastery') }) } },
  { name: 'heart_of_the_bog', parent: 'monastery', icon: 'heart_of_the_bog', frame: 'challenge', xp: 150, criteria: { warden: killed('bog_warden') } },
];
for (const a of ADV) {
  const display = {
    icon: { id: id(a.icon) },
    title: { translate: 'advancements.lostchapters.' + a.name + '.title' },
    description: { translate: 'advancements.lostchapters.' + a.name + '.description' },
  };
  if (a.frame) display.frame = a.frame;
  if (a.root) Object.assign(display, { background: id('block/peat_bricks'), show_toast: true, announce_to_chat: false });
  const out = { criteria: a.criteria, display, requirements: a.name === 'all_moors' ? Object.keys(a.criteria).map(k => [k]) : [Object.keys(a.criteria)] };
  if (a.parent) out.parent = id('moor/' + a.parent);
  if (a.xp) out.rewards = { experience: a.xp };
  write(NS, 'advancement/moor/' + a.name, out);
}
console.log('Fortschritte geschrieben.');

// ---------- Neue Moorvögel: Sumpfohreule, Birkhuhn, Libelle, blauer Moorfrosch ----------
mobLoot('owl', [drop('minecraft:feather', 1, 2)]);
mobLoot('black_grouse', [drop(id('raw_grouse'), 1, 1, true), drop('minecraft:feather', 0, 2)]);
mobLoot('dragonfly', []);
write(NS, 'tags/item/owl_food', { values: ['minecraft:rabbit', 'minecraft:chicken'] });
write(NS, 'tags/item/grouse_food', { values: ['minecraft:wheat_seeds', 'minecraft:sweet_berries', id('cranberries')] });
addSpawn('raised_bog', 'creature', group('owl', 1, 2, 6));
addSpawn('alder_carr', 'creature', group('owl', 1, 2, 8));
addSpawn('raised_bog', 'creature', group('black_grouse', 2, 4, 12));
addSpawn('bog_lake', 'creature', group('black_grouse', 1, 3, 5));
addSpawn('raised_bog', 'ambient', group('dragonfly', 2, 4, 10));
addSpawn('alder_carr', 'ambient', group('dragonfly', 1, 3, 6));
addSpawn('raised_bog', 'ambient', group('dragonfly', 1, 3, 6));
write(NS, 'frog_variant/moor', { asset_id: id('entity/frog/moor_frog'),
  spawn_conditions: [{ condition: { type: 'minecraft:biome', biomes: [id('raised_bog'), id('bog_lake')] }, priority: 1 }] });
console.log('Moorvögel geschrieben.');

// Kapitel 2: Die Küste (eigene Datei, hängt sich an die gemeinsamen Tags an).
require('./coast-worldgen.js');
require('./volcano-worldgen.js');
require('./beta-worldgen.js');
require('./shroom-worldgen.js');
require('./prehistoric-worldgen.js');
require('./sea-worldgen.js');
require('./storm-worldgen.js');
require('./caravan-worldgen.js');
require('./beaver-worldgen.js');
require('./crow-worldgen.js');
require('./roots-worldgen.js');
require('./springs-worldgen.js');
require('./fjord-worldgen.js');

// Seit 26.4 heißt die Bedingung in Beutetabellen "condition" (einzeln). Die alte Liste "conditions" würde still übergangen.
(function lootConditions(dir) {
  const fix = o => {
    if (Array.isArray(o)) return o.map(fix);
    if (!o || typeof o !== 'object') return o;
    const r = {};
    for (const [k, v] of Object.entries(o)) {
      if (k === 'conditions' && Array.isArray(v)) r.condition = v.length === 1 ? fix(v[0]) : { type: 'minecraft:all_of', terms: fix(v) };
      else r[k] = fix(v);
    }
    return r;
  };
  for (const e of fs.readdirSync(dir, { withFileTypes: true })) {
    const f = path.join(dir, e.name);
    if (e.isDirectory()) lootConditions(f);
    else if (fs.readFileSync(f, 'utf8').includes('"conditions"')) fs.writeFileSync(f, JSON.stringify(fix(JSON.parse(fs.readFileSync(f, 'utf8'))), null, 2) + '\n');
  }
})(path.join(__dirname, '..', 'src', 'main', 'resources', 'data', 'lostchapters', 'loot_table'));
