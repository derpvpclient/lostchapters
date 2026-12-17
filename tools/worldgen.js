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
trees('trees_alder_sparse', 'alder', 1, 4);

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

// Biome. Untergrund und Erze wie im Sumpf, eigene Pflanzen und Farben.
const swamp = JSON.parse(fs.readFileSync(path.join(__dirname, 'swamp.json'), 'utf8'));
function biome(name, o) {
  const b = JSON.parse(JSON.stringify(swamp));
  b.temperature = o.temperature; b.downfall = o.downfall;
  b.effects = { water_color: '#4b4630', foliage_color: o.foliage, grass_color: o.grass, dry_foliage_color: '#7b5334' };
  b.attributes['minecraft:visual/water_fog_color'] = '#211d10';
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
const OWN = ['trees_alder_carr', 'trees_alder_sparse', 'patch_cotton_grass', 'patch_cotton_grass_sparse', 'patch_sundew', 'patch_cranberry_bush'].map(id);
const frogs = { type: 'minecraft:frog', count: { type: 'minecraft:uniform', min_inclusive: 2, max_inclusive: 5 }, weight: 10 };
const common = ['minecraft:glow_lichen', 'minecraft:patch_grass_normal', 'minecraft:brown_mushroom_swamp', 'minecraft:red_mushroom_swamp', 'minecraft:patch_waterlily'];
biome('raised_bog', { temperature: 0.5, downfall: 0.9, grass: '#8e9450', foliage: '#6c7a3c', sky: '#8aa8c8',
  creatures: [{ type: 'minecraft:sheep', count: 4, weight: 8 }, { type: 'minecraft:rabbit', count: 3, weight: 6 }, frogs],
  lakes: [id('bog_ponds_rare')],
  vegetation: [...common, id('trees_alder_sparse'), id('patch_cotton_grass'), id('patch_sundew'), id('patch_cranberry_bush'), 'minecraft:patch_firefly_bush_swamp'] });
biome('alder_carr', { temperature: 0.6, downfall: 1.0, grass: '#5f7a35', foliage: '#4e6a2e', sky: '#7da4d6',
  creatures: [{ type: 'minecraft:pig', count: 4, weight: 6 }, { type: 'minecraft:chicken', count: 4, weight: 6 }, frogs],
  lakes: [],
  vegetation: [...common, id('trees_alder_carr'), id('patch_cotton_grass_sparse'), 'minecraft:patch_sugar_cane_swamp', 'minecraft:patch_firefly_bush_near_water_swamp', 'minecraft:seagrass_swamp'] });
biome('bog_lake', { temperature: 0.5, downfall: 0.9, grass: '#879050', foliage: '#6a7a3c', sky: '#8aa8c8',
  creatures: [frogs],
  lakes: [id('bog_ponds')],
  vegetation: [...common, id('trees_alder_sparse'), id('patch_cotton_grass_sparse'), id('patch_sundew'), 'minecraft:seagrass_swamp', 'minecraft:patch_firefly_bush_near_water_swamp'] });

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
  if (step && step.then_run === 'minecraft:overworld/surface') step.then_run = seq(id('bog_surface'), 'minecraft:overworld/surface');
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
addSpawn('bog_lake', 'creature', group('beaver', 1, 3, 10));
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
for (const b of ['raised_bog', 'bog_lake', 'alder_carr']) addSpawn(b, 'ambient', group('wisp', 1, 3, b === 'alder_carr' ? 4 : 8));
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
