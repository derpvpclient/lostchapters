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
