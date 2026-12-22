// Riesenpilzwald: dunkler Wald aus Pilzen, höher als Bäume, mit Sporen in der Luft und Leuchten in der Nacht.
// Läuft am Ende von tools/worldgen.js, das auch shroom_surface in die Oberwelt-Regel hängt.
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
const tri = r => ({ type: 'minecraft:trapezoid', max: r, min: -r, plateau: 0 });
const BIOME = id('giant_mushroom_forest');

// ---------- Riesenpilze ----------
const cap = b => ({ id: b, properties: { down: 'false' } });
const giant = (name, capBlock, glow, flat, min, max) => write(NS, 'worldgen/feature/' + name,
  { type: id('giant_mushroom'), cap: cap(capBlock), glow: { id: glow }, flat, min_height: min, max_height: max });
giant('giant_red_mushroom', 'minecraft:red_mushroom_block', 'minecraft:shroomlight', false, 12, 22);
giant('giant_brown_mushroom', 'minecraft:brown_mushroom_block', 'minecraft:shroomlight', true, 10, 18);
giant('giant_glowcap', id('glowcap_block'), id('glowcap_block'), false, 11, 19);
write(NS, 'worldgen/feature/giant_mushrooms', { type: 'minecraft:random_selector',
  default: { feature: id('giant_brown_mushroom'), placement: [] },
  features: [{ chance: 0.35, feature: { feature: id('giant_red_mushroom'), placement: [] } },
    { chance: 0.4, feature: { feature: id('giant_glowcap'), placement: [] } }] });
write(NS, 'worldgen/placed_feature/giant_mushrooms', { feature: id('giant_mushrooms'), placement: [
  { type: 'minecraft:count', count: { type: 'minecraft:weighted_list', distribution: [{ data: 3, weight: 3 }, { data: 5, weight: 4 }, { data: 7, weight: 2 }] } },
  { type: 'minecraft:in_square' }, { type: 'minecraft:surface_water_depth_filter', max_water_depth: 0 },
  { type: 'minecraft:heightmap', heightmap: 'OCEAN_FLOOR' }, { type: 'minecraft:biome' }] });
// Kleine Pilze am Boden.
function patch(name, block, patches, tries, radius) {
  write(NS, 'worldgen/feature/' + name, { type: 'minecraft:simple_block', to_place: { id: block } });
  write(NS, 'worldgen/placed_feature/patch_' + name, { feature: id(name), placement: [
    { type: 'minecraft:count', count: patches }, { type: 'minecraft:in_square' },
    { type: 'minecraft:heightmap', heightmap: 'WORLD_SURFACE_WG' }, { type: 'minecraft:biome' },
    { type: 'minecraft:count', count: tries }, { type: 'minecraft:offset', x: tri(radius), y: tri(2), z: tri(radius) },
    { type: 'minecraft:block_predicate_filter', predicate: { type: 'minecraft:all_of', predicates: [
      { type: 'minecraft:matching_block_tag', tag: 'minecraft:air' }, { type: 'minecraft:would_survive', state: { id: block } }] } }] });
}
patch('glowshroom', id('glowshroom'), 3, 24, 6);
patch('forest_brown_mushroom', 'minecraft:brown_mushroom', 2, 16, 6);
patch('forest_red_mushroom', 'minecraft:red_mushroom', 1, 16, 6);

// ---------- Biom ----------
const b = vanilla('biome/dark_forest');
b.features[9] = [id('giant_mushrooms'), id('patch_glowshroom'), id('patch_forest_brown_mushroom'), id('patch_forest_red_mushroom'),
  'minecraft:glow_lichen', 'minecraft:patch_grass_forest'];
b.effects = { water_color: '#3a5a6e', grass_color: '#4f6e4a', foliage_color: '#4a6a48' };
const spawns = b.attributes['minecraft:gameplay/natural_mob_spawns'];
spawns.argument.spawns_by_category.creature = [{ type: 'minecraft:mooshroom', count: { type: 'minecraft:uniform', min_inclusive: 2, max_inclusive: 4 }, weight: 6 }];
const spider = spawns.argument.spawns_by_category.monster.find(m => m.type === 'minecraft:spider');
if (spider) spider.weight = 160;
Object.assign(b.attributes, {
  'minecraft:audio/background_music': { default: { min_delay: 12000, max_delay: 24000, sound: 'minecraft:music.overworld.lush_caves' } },
  'minecraft:visual/sky_color': '#5e6a80',
  'minecraft:visual/fog_color': '#6e5f86',
  'minecraft:visual/fog_start_distance': { argument: 0.1, modifier: 'multiply' },
  'minecraft:visual/fog_end_distance': { argument: 0.55, modifier: 'multiply' },
  'minecraft:visual/ambient_particles': { argument: [{ particle: { type: 'minecraft:spore_blossom_air' }, probability: 0.02 },
    { particle: { type: 'minecraft:end_rod' }, probability: 0.0006 }], modifier: 'append' },
});
const sorted = {};
for (const k of Object.keys(b.attributes).sort()) sorted[k] = b.attributes[k];
b.attributes = sorted;
write(NS, 'worldgen/biome/giant_mushroom_forest', b);
for (const tag of ['is_overworld', 'is_forest', 'has_structure/mineshaft', 'has_structure/ruined_portal_standard', 'has_structure/woodland_mansion']) {
  const f = path.join(ROOT, 'minecraft', 'tags/worldgen/biome/' + tag + '.json');
  const old = fs.existsSync(f) ? JSON.parse(fs.readFileSync(f, 'utf8')).values : [];
  write('minecraft', 'tags/worldgen/biome/' + tag, { replace: false, values: [...old.filter(v => v !== BIOME), BIOME] });
}

// ---------- Oberfläche: Myzel, fleckig Podsol ----------
const block = s => ({ type: 'minecraft:block', result_state: { id: s } });
const cond = (c, then) => ({ type: 'minecraft:condition', if_true: c, then_run: then });
write(NS, 'worldgen/material_rule/shroom_surface', cond({ type: 'minecraft:biome', biome_is: [BIOME] }, { type: 'minecraft:sequence', sequence: [
  cond('minecraft:on_floor', cond({ type: 'minecraft:water', offset: -1, surface_depth_multiplier: 0, add_stone_depth: false }, { type: 'minecraft:sequence', sequence: [
    cond({ type: 'minecraft:noise_threshold', noise: 'minecraft:surface', min_threshold: 0.3, max_threshold: 10 }, block('minecraft:podzol')),
    block('minecraft:mycelium')] })),
] }));

// ---------- Errungenschaften (Abenteuer-Reiter von Minecraft) ----------
const adv = (name, parent, icon, criteria, frame) => write(NS, 'advancement/' + name, { parent, criteria,
  display: { icon: { id: icon }, title: { translate: 'advancements.lostchapters.' + name + '.title' },
    description: { translate: 'advancements.lostchapters.' + name + '.description' }, ...(frame ? { frame } : {}) },
  requirements: [Object.keys(criteria)] });
adv('giant_mushroom_forest', 'minecraft:adventure/root', 'minecraft:red_mushroom_block',
  { forest: { trigger: 'minecraft:location', conditions: { player: { type: 'minecraft:entity_properties', entity: 'this', predicate: { 'minecraft:location': { biomes: BIOME } } } } } });
adv('glowshroom', id('giant_mushroom_forest'), id('glowshroom'),
  { grow: { trigger: 'minecraft:item_used_on_block', conditions: { location: { type: 'minecraft:all_of', terms: [
    { type: 'minecraft:location_check', predicate: { block: { blocks: id('glowshroom') } } },
    { type: 'minecraft:match_tool', predicate: { items: 'minecraft:bone_meal' } }] } } } });
console.log('Riesenpilzwald geschrieben.');
require('./shroom-mobs.js');
