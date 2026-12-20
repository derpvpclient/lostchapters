// Weltgenerierung von Kapitel 2: Die Küste (Wattenmeer, Salzwiese, Kreideklippen).
// Läuft automatisch am Ende von tools/worldgen.js (Kapitel 1), das auch coast_surface in die Oberwelt-Regel hängt.
// Einzeln: node tools/coast-worldgen.js   -> schreibt nach src/main/resources/data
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
// Vanilla-Tags teilt sich Kapitel 2 mit Kapitel 1: Einträge anhängen statt die Datei zu ersetzen.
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

// ---------- Pflanzen ----------
function plantPatch(name, st, patches, tries, radius, rarity) {
  feature(name, { type: 'minecraft:simple_block', to_place: st });
  const placement = [];
  if (rarity) placement.push({ type: 'minecraft:rarity_filter', chance: rarity });
  placement.push({ type: 'minecraft:count', count: patches }, { type: 'minecraft:in_square' },
    { type: 'minecraft:heightmap', heightmap: 'WORLD_SURFACE_WG' }, { type: 'minecraft:biome' },
    { type: 'minecraft:count', count: tries }, { type: 'minecraft:offset', x: tri(radius), y: tri(2), z: tri(radius) },
    { type: 'minecraft:block_predicate_filter', predicate: { type: 'minecraft:all_of', predicates: [
      { type: 'minecraft:matching_block_tag', tag: 'minecraft:air' },
      { type: 'minecraft:would_survive', state: { id: st.id } }] } });
  placed('patch_' + name, { feature: id(name), placement });
}
// Strandflieder färbt die Salzwiese lila, Queller wächst im Watt, Strandhafer oben auf den Klippen.
plantPatch('sea_lavender', state(id('sea_lavender')), 10, 40, 7);
plantPatch('sea_lavender_sparse', state(id('sea_lavender')), 2, 16, 4);
plantPatch('samphire', state(id('samphire')), 6, 30, 6);
plantPatch('samphire_sparse', state(id('samphire')), 2, 12, 4);
plantPatch('beach_grass', state(id('beach_grass')), 8, 32, 6);

// ---------- Tamariske ----------
feature('tamarisk', {
  type: 'minecraft:tree', below_trunk_provider: 'minecraft:soil_beneath_tree', decorators: [], ignore_vines: true,
  foliage_placer: { type: 'minecraft:acacia_foliage_placer', offset: 0, radius: 2 },
  foliage_provider: state(id('tamarisk_leaves'), { distance: '7', persistent: 'false', waterlogged: 'false' }),
  minimum_size: { type: 'minecraft:two_layers_feature_size', limit: 1, lower_size: 0, upper_size: 2 },
  trunk_placer: { type: 'minecraft:forking_trunk_placer', base_height: 4, height_rand_a: 2, height_rand_b: 1 },
  trunk_provider: state(id('tamarisk_log'), { axis: 'y' }),
});
placed('trees_tamarisk', { feature: id('tamarisk'), placement: [
  { type: 'minecraft:count', count: { type: 'minecraft:weighted_list', distribution: [{ data: 0, weight: 5 }, { data: 1, weight: 3 }, { data: 2, weight: 1 }] } },
  { type: 'minecraft:in_square' }, { type: 'minecraft:surface_water_depth_filter', max_water_depth: 0 },
  { type: 'minecraft:heightmap', heightmap: 'OCEAN_FLOOR' }, { type: 'minecraft:biome' },
  { type: 'minecraft:block_predicate_filter', predicate: { type: 'minecraft:would_survive', state: { id: id('tamarisk_sapling'), properties: { stage: '0' } } } }] });

// ---------- Treibholz: liegt angespült am Strand ----------
const fallen = vanilla('feature/fallen_oak_tree');
fallen.trunk_provider = state(id('driftwood_log'), { axis: 'y' });
fallen.log_decorators = [];
fallen.stump_decorators = [];
fallen.log_length = { type: 'minecraft:uniform', min_inclusive: 3, max_inclusive: 6 };
feature('fallen_driftwood', fallen);
placed('fallen_driftwood', { feature: id('fallen_driftwood'), placement: [
  { type: 'minecraft:rarity_filter', chance: 2 }, { type: 'minecraft:in_square' },
  { type: 'minecraft:surface_water_depth_filter', max_water_depth: 0 },
  { type: 'minecraft:heightmap', heightmap: 'OCEAN_FLOOR' }, { type: 'minecraft:biome' }] });

// ---------- Priele und Tümpel im Watt ----------
feature('tidal_pool', {
  type: 'minecraft:lake', barrier: { id: id('tidal_mud') },
  can_place_feature: { type: 'minecraft:true' },
  can_replace_with_air_or_fluid: { type: 'minecraft:not', predicate: { type: 'minecraft:matching_block_tag', tag: 'minecraft:features_cannot_replace' } },
  can_replace_with_barrier: { type: 'minecraft:not', predicate: { type: 'minecraft:matching_block_tag', tag: 'minecraft:lava_pool_stone_cannot_replace' } },
  fluid: { id: 'minecraft:water', properties: { level: '0' } },
});
const pools = (name, count, rarity) => placed(name, { feature: id('tidal_pool'), placement: [
  ...(rarity ? [{ type: 'minecraft:rarity_filter', chance: rarity }] : []),
  { type: 'minecraft:count', count }, { type: 'minecraft:in_square' },
  { type: 'minecraft:heightmap', heightmap: 'WORLD_SURFACE_WG' }, { type: 'minecraft:biome' }] });
pools('tidal_pools', 4);
pools('marsh_creeks', 2);

// ---------- Böden und Erze ----------
function disk(name, block, targets, rmin, rmax, count) {
  feature(name, { type: 'minecraft:disk', half_height: 1, radius: { type: 'minecraft:uniform', min_inclusive: rmin, max_inclusive: rmax },
    state_provider: { id: block }, target: { type: 'minecraft:matching_blocks', blocks: targets } });
  placed(name, { feature: id(name), placement: [{ type: 'minecraft:count', count }, { type: 'minecraft:in_square' },
    { type: 'minecraft:heightmap', heightmap: 'OCEAN_FLOOR_WG' }, { type: 'minecraft:biome' }] });
}
disk('disk_shell_grit', id('shell_grit'), [id('tidal_mud'), 'minecraft:sand', 'minecraft:gravel', 'minecraft:dirt'], 2, 4, 2);
feature('ore_salt', { type: 'minecraft:ore', discard_chance_on_air_exposure: 0.0, size: 9, targets: [
  { state: { id: id('salt_ore') }, target: { predicate_type: 'minecraft:tag_match', tag: 'minecraft:stone_ore_replaceables' } },
  { state: { id: id('deepslate_salt_ore') }, target: { predicate_type: 'minecraft:tag_match', tag: 'minecraft:deepslate_ore_replaceables' } },
  { state: { id: id('salt_ore') }, target: { predicate_type: 'minecraft:block_match', block: id('chalk') } }] });
placed('ore_salt', { feature: id('ore_salt'), placement: [{ type: 'minecraft:count', count: 10 }, { type: 'minecraft:in_square' },
  { type: 'minecraft:height_range', height: { type: 'minecraft:trapezoid', min_inclusive: { absolute: -16 }, max_inclusive: { absolute: 64 } } }, { type: 'minecraft:biome' }] });
feature('ore_flint_nodule', { type: 'minecraft:ore', discard_chance_on_air_exposure: 0.0, size: 4, targets: [
  { state: { id: id('flint_nodule') }, target: { predicate_type: 'minecraft:block_match', block: id('chalk') } }] });
placed('ore_flint_nodule', { feature: id('ore_flint_nodule'), placement: [{ type: 'minecraft:count', count: 30 }, { type: 'minecraft:in_square' },
  { type: 'minecraft:height_range', height: { type: 'minecraft:uniform', min_inclusive: { absolute: 30 }, max_inclusive: { absolute: 140 } } }, { type: 'minecraft:biome' }] });

// ---------- Biome ----------
// Reihenfolge der eigenen Features ist in allen Küsten-Biomen gleich (sonst meldet Minecraft einen Zyklus).
const OWN_VEG = ['fallen_driftwood', 'trees_tamarisk', 'patch_sea_lavender', 'patch_sea_lavender_sparse', 'patch_samphire', 'patch_samphire_sparse', 'patch_beach_grass'].map(id);
const OWN_ORES = ['disk_shell_grit', 'ore_salt', 'ore_flint_nodule'].map(id);
const OWN_LAKES = ['tidal_pools', 'marsh_creeks'].map(id);
function biome(name, base, o) {
  const b = vanilla('biome/' + base);
  b.temperature = o.temperature; b.downfall = o.downfall;
  b.effects = { water_color: o.water, grass_color: o.grass, foliage_color: o.foliage };
  Object.assign(b.attributes, {
    'minecraft:visual/sky_color': o.sky, 'minecraft:visual/fog_color': o.fog, 'minecraft:visual/water_fog_color': o.waterFog,
  });
  const spawns = b.attributes['minecraft:gameplay/natural_mob_spawns'].argument.spawns_by_category;
  spawns.creature = o.creatures;
  if (o.monsters) spawns.monster = [...spawns.monster, ...o.monsters];
  b.features[1] = [...b.features[1].filter(f => f !== 'minecraft:lake_lava_surface'), ...OWN_LAKES.filter(f => o.lakes.includes(f))];
  b.features[6] = [...b.features[6].filter(f => !o.dropOres || !o.dropOres.includes(f)), ...OWN_ORES.filter(f => o.ores.includes(f))];
  b.features[9] = [...OWN_VEG.filter(f => o.vegetation.includes(f)), ...b.features[9].filter(f => !o.dropVeg || !o.dropVeg.includes(f))];
  const sorted = {};
  for (const k of Object.keys(b.attributes).sort()) sorted[k] = b.attributes[k];
  b.attributes = sorted;
  write(NS, 'worldgen/biome/' + name, b);
}
const ownGroup = (type, min, max, weight) => group(id(type), min, max, weight);
const group = (type, min, max, weight) => ({ type, count: { type: 'minecraft:uniform', min_inclusive: min, max_inclusive: max }, weight });
// Wattenmeer: weite, graue Schlickebene, silbriges Licht, Tümpel und angespültes Holz.
biome('tidal_flats', 'beach', { temperature: 0.6, downfall: 0.7, water: '#5e8a8e', waterFog: '#2c4448', grass: '#8ea36c', foliage: '#7a9a5c',
  sky: '#a9c2d6', fog: '#cdd6da', creatures: [ownGroup('seal', 1, 3, 8), ownGroup('oystercatcher', 2, 4, 12), ownGroup('hermit_crab', 2, 4, 10), ownGroup('gull', 2, 4, 6)],
  monsters: [ownGroup('lantern_man', 1, 1, 15)],
  lakes: [id('tidal_pools')], ores: [id('disk_shell_grit'), id('ore_salt')], dropOres: ['minecraft:disk_clay'],
  vegetation: [id('fallen_driftwood'), id('patch_samphire')] });
// Salzwiese: sattgrün mit lila Strandflieder, rosa Tamarisken und kleinen Prielen.
biome('salt_marsh', 'plains', { temperature: 0.65, downfall: 0.8, water: '#4f8a8a', waterFog: '#1f3d3d', grass: '#6fae5a', foliage: '#6a9e54',
  sky: '#8fbce6', fog: '#c6dde6',
  monsters: [ownGroup('lantern_man', 1, 1, 10)],
  creatures: [ownGroup('brent_goose', 3, 6, 12), ownGroup('oystercatcher', 2, 3, 4), ownGroup('gull', 2, 3, 4), group('minecraft:sheep', 2, 4, 10), group('minecraft:rabbit', 2, 3, 4)],
  lakes: [id('marsh_creeks')], ores: [id('ore_salt')],
  vegetation: [id('trees_tamarisk'), id('patch_sea_lavender'), id('patch_samphire_sparse')],
  dropVeg: ['minecraft:trees_plains', 'minecraft:patch_pumpkin', 'minecraft:flower_plains'] });
// Kreideklippen: strahlend weiße Steilküste mit Grasdecke und Feuersteinbändern.
biome('chalk_cliffs', 'stony_shore', { temperature: 0.55, downfall: 0.6, water: '#3d8ab0', waterFog: '#123a50', grass: '#86b45e', foliage: '#6f9e4c',
  sky: '#86b8f0', fog: '#d8e6f0', creatures: [group('minecraft:sheep', 2, 3, 6), ownGroup('gull', 3, 5, 14)],
  lakes: [], ores: [id('ore_salt'), id('ore_flint_nodule')],
  vegetation: [id('patch_beach_grass'), id('patch_sea_lavender_sparse')], dropVeg: ['minecraft:patch_grass_badlands'] });

// Biome-Tags.
const BIOMES = ['tidal_flats', 'salt_marsh', 'chalk_cliffs'].map(id);
write(NS, 'tags/worldgen/biome/is_coast', { values: BIOMES });
for (const t of ['is_overworld', 'stronghold_biased_to', 'has_structure/mineshaft', 'has_structure/trial_chambers', 'has_structure/ruined_portal_standard'])
  addToTag(t, BIOMES);
addToTag('is_beach', [id('tidal_flats')]);
addToTag('has_structure/village_plains', [id('salt_marsh')]);

// ---------- Tiere: Beute und Futter ----------
// Fleisch wird gebraten, wenn das Tier brennt; Plünderung gibt mehr (wie beim Huhn aus Kapitel 1).
const CHICKEN = JSON.parse(fs.readFileSync(path.join(__dirname, 'chicken_loot.json'), 'utf8'));
const looting = CHICKEN.pools[0].entries[0].modifier[1];
const smelt = CHICKEN.pools[1].entries[0].modifier[0];
const drop = (item, min, max, cooked) => ({ rolls: 1, entries: [{ type: 'minecraft:item', name: item, modifier: [
  ...(cooked ? [smelt] : []), { type: 'minecraft:set_count', count: { type: 'minecraft:uniform', min, max } }, looting] }] });
const mobLoot = (name, pools) => write(NS, 'loot_table/entities/' + name, { type: 'minecraft:entity', pools, random_sequence: id('entities/' + name) });
mobLoot('seal', [drop(id('raw_herring'), 1, 3, true)]);
mobLoot('brent_goose', [drop(id('raw_goose'), 1, 1, true), drop(id('goose_down'), 0, 2)]);
mobLoot('oystercatcher', [drop(id('raw_wader'), 1, 1, true), drop('minecraft:feather', 0, 2)]);
mobLoot('gull', [drop(id('gull_feather'), 0, 2)]);
mobLoot('hermit_crab', [drop(id('raw_crab'), 1, 1, true), { rolls: 1, conditions: [{ type: 'minecraft:random_chance', chance: 0.3 }], entries: [{ type: 'minecraft:item', name: id('seashell') }] }]);
// Laternenmann: Tang immer, seine Geisterlaterne nur selten (öfter mit Plünderung).
mobLoot('lantern_man', [drop('minecraft:kelp', 2, 5), { rolls: 1, conditions: [{ type: 'minecraft:killed_by_player' },
  { type: 'minecraft:random_chance_with_enchanted_bonus', enchantment: 'minecraft:looting', unenchanted_chance: 0.15, enchanted_chance: { type: 'minecraft:linear', base: 0.2, per_level_above_first: 0.05 } }],
  entries: [{ type: 'minecraft:item', name: id('ghost_lantern') }] }]);
// Treibgut, das der Seehund nach dem Füttern aus dem Meer holt.
const gift = (name, weight, min, max) => ({ type: 'minecraft:item', name, weight,
  ...(max ? { modifier: [{ type: 'minecraft:set_count', count: { type: 'minecraft:uniform', min, max } }] } : {}) });
write(NS, 'loot_table/gameplay/seal_gift', { type: 'minecraft:gift', random_sequence: id('gameplay/seal_gift'), pools: [{ rolls: 1, entries: [
  gift(id('driftwood_log'), 40, 1, 3), gift(id('raw_herring'), 25, 2, 4), gift('minecraft:string', 15, 2, 5), gift('minecraft:kelp', 10, 2, 6),
  gift('minecraft:nautilus_shell', 4), gift('minecraft:compass', 2), gift('minecraft:name_tag', 1)] }] });
write(NS, 'tags/item/seal_food', { values: [id('raw_herring'), 'minecraft:cod', 'minecraft:salmon'] });
write(NS, 'tags/item/goose_food', { values: [id('samphire'), 'minecraft:wheat_seeds', 'minecraft:short_grass'] });
write(NS, 'tags/item/gull_food', { values: [id('raw_herring'), id('cooked_herring'), 'minecraft:cod', 'minecraft:bread'] });
write(NS, 'tags/item/crab_food', { values: ['minecraft:kelp', id('samphire')] });
write(NS, 'tags/item/oystercatcher_food', { values: [id('raw_herring'), 'minecraft:cod'] });

// ---------- Oberfläche ----------
const block = s => ({ type: 'minecraft:block', result_state: s });
const noise = (min, max, then) => ({ type: 'minecraft:condition', if_true: { type: 'minecraft:noise_threshold', noise: 'minecraft:surface', min_threshold: min, max_threshold: max }, then_run: then });
const cond = (c, then) => ({ type: 'minecraft:condition', if_true: c, then_run: then });
const seq = (...s) => ({ type: 'minecraft:sequence', sequence: s });
const biomeIs = list => ({ type: 'minecraft:biome', biome_is: list });
const depth = range => ({ type: 'minecraft:stone_depth', add_surface_depth: true, offset: 0, secondary_depth_range: range, surface_type: 'floor' });
const notSteep = { type: 'minecraft:not', invert: { type: 'minecraft:steep' } };
write(NS, 'worldgen/material_rule/coast_surface', cond(biomeIs(BIOMES), seq(
  // Watt: oben und darunter Wattboden, auch unter Wasser.
  cond(biomeIs([id('tidal_flats')]), cond(depth(4), block(id('tidal_mud')))),
  // Salzwiese: Gras mit Schlickflecken, unter Wasser Wattboden.
  cond(biomeIs([id('salt_marsh')]), seq(
    cond('minecraft:on_floor', seq(
      cond('minecraft:not_underwater', seq(noise(-10, -0.4, block(id('tidal_mud'))), block('minecraft:grass_block'))),
      block(id('tidal_mud')))),
    cond('minecraft:under_floor', block('minecraft:dirt')))),
  // Kreideklippen: Gras nur auf flachen Stellen, sonst weiße Kreide bis tief in den Fels.
  cond(biomeIs([id('chalk_cliffs')]), seq(
    // Gras nur auf flachen Stellen und nur in Flecken, damit die Kreide überall hervorleuchtet.
    cond('minecraft:on_floor', cond('minecraft:not_underwater', cond(notSteep, noise(-0.05, 10, block('minecraft:grass_block'))))),
    cond('minecraft:under_floor', cond(notSteep, noise(-0.05, 10, block('minecraft:dirt')))),
    cond(depth(48), block(id('chalk'))))),
)));
console.log('Küsten-Weltgenerierung geschrieben.');
