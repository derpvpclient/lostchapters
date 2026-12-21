// Urzeittal: seltenes Tal im Dschungel mit Baumfarnen, Teergruben, Bernsteinklippen und Riesenlibellen.
// Läuft am Ende von tools/worldgen.js, das auch prehistoric_surface in die Oberwelt-Regel hängt.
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
const BIOME = id('prehistoric_valley');
const ground = (count) => [{ type: 'minecraft:count', count }, { type: 'minecraft:in_square' },
  { type: 'minecraft:surface_water_depth_filter', max_water_depth: 0 }, { type: 'minecraft:heightmap', heightmap: 'OCEAN_FLOOR' }, { type: 'minecraft:biome' }];

// ---------- Baumfarne, Teergruben, Bernstein ----------
write(NS, 'worldgen/feature/giant_fern', { type: id('giant_fern') });
write(NS, 'worldgen/placed_feature/giant_ferns', { feature: id('giant_fern'), placement: ground({ type: 'minecraft:uniform', min_inclusive: 10, max_inclusive: 16 }) });
write(NS, 'worldgen/feature/tar_pit', { type: id('tar_pit') });
write(NS, 'worldgen/placed_feature/tar_pits', { feature: id('tar_pit'), placement: [{ type: 'minecraft:rarity_filter', chance: 3 }, ...ground(1)] });
write(NS, 'worldgen/feature/ore_amber', { type: 'minecraft:ore', discard_chance_on_air_exposure: 0, size: 6, targets: [
  { state: { id: id('amber_block') }, target: { predicate_type: 'minecraft:block_match', block: 'minecraft:orange_terracotta' } },
  { state: { id: id('amber_ore') }, target: { predicate_type: 'minecraft:tag_match', tag: 'minecraft:terracotta' } }] });
write(NS, 'worldgen/placed_feature/ore_amber', { feature: id('ore_amber'), placement: [{ type: 'minecraft:count', count: 40 }, { type: 'minecraft:in_square' },
  { type: 'minecraft:height_range', height: { type: 'minecraft:uniform', min_inclusive: { absolute: 60 }, max_inclusive: { absolute: 200 } } }, { type: 'minecraft:biome' }] });

// ---------- Biom ----------
const b = vanilla('biome/jungle');
b.features[6] = [...b.features[6], id('ore_amber')];
// Reihenfolge wie im Dschungel, sonst meldet Minecraft einen Zyklus in der Feature-Reihenfolge.
b.features[9] = ['minecraft:glow_lichen', id('tar_pits'), id('giant_ferns'), 'minecraft:trees_sparse_jungle', 'minecraft:patch_grass_jungle', 'minecraft:vines'];
b.effects = { water_color: '#4a7a5a', grass_color: '#5a9a2a', foliage_color: '#4a8a22' };
const sp = b.attributes['minecraft:gameplay/natural_mob_spawns'].argument.spawns_by_category;
sp.creature = [{ type: 'minecraft:frog', count: { type: 'minecraft:uniform', min_inclusive: 2, max_inclusive: 4 }, weight: 8 },
  { type: 'minecraft:turtle', count: { type: 'minecraft:uniform', min_inclusive: 1, max_inclusive: 3 }, weight: 4 }];
sp.ambient = [...(sp.ambient || []), { type: id('meganeura'), count: { type: 'minecraft:uniform', min_inclusive: 1, max_inclusive: 3 }, weight: 20 }];
Object.assign(b.attributes, {
  'minecraft:visual/sky_color': '#d8b878',
  'minecraft:visual/fog_color': '#c8b080',
  'minecraft:visual/fog_start_distance': { argument: 0.2, modifier: 'multiply' },
  'minecraft:visual/fog_end_distance': { argument: 0.7, modifier: 'multiply' },
  'minecraft:visual/ambient_particles': { argument: [{ particle: { type: 'minecraft:white_ash' }, probability: 0.004 }], modifier: 'append' },
});
const sorted = {};
for (const k of Object.keys(b.attributes).sort()) sorted[k] = b.attributes[k];
b.attributes = sorted;
write(NS, 'worldgen/biome/prehistoric_valley', b);
for (const tag of ['is_overworld', 'is_jungle', 'has_structure/mineshaft', 'has_structure/ruined_portal_jungle']) {
  const f = path.join(ROOT, 'minecraft', 'tags/worldgen/biome/' + tag + '.json');
  const old = fs.existsSync(f) ? JSON.parse(fs.readFileSync(f, 'utf8')).values : [];
  write('minecraft', 'tags/worldgen/biome/' + tag, { replace: false, values: [...old.filter(v => v !== BIOME), BIOME] });
}

// ---------- Oberfläche: Bernsteinklippen an steilen Hängen, Boden mit Podsol und grobem Dreck ----------
const block = s => ({ type: 'minecraft:block', result_state: { id: s } });
const cond = (c, then) => ({ type: 'minecraft:condition', if_true: c, then_run: then });
const seq = (...s) => ({ type: 'minecraft:sequence', sequence: s });
const noise = (min, max, then) => cond({ type: 'minecraft:noise_threshold', noise: 'minecraft:surface', min_threshold: min, max_threshold: max }, then);
const depth = range => ({ type: 'minecraft:stone_depth', add_surface_depth: true, offset: 0, secondary_depth_range: range, surface_type: 'floor' });
write(NS, 'worldgen/material_rule/prehistoric_surface', cond({ type: 'minecraft:biome', biome_is: [BIOME] }, seq(
  // Steile Hänge: farbige Erdschichten wie in den Tafelbergen, darin Bernstein (siehe ore_amber).
  cond({ type: 'minecraft:steep' }, cond(depth(8), { type: 'minecraft:bandlands' })),
  cond({ type: 'minecraft:y_above', anchor: { absolute: 90 }, surface_depth_multiplier: 0, add_stone_depth: false }, cond(depth(6), { type: 'minecraft:bandlands' })),
  cond('minecraft:on_floor', seq(noise(0.4, 10, block('minecraft:podzol')), noise(-10, -0.5, block('minecraft:coarse_dirt')))),
)));

// ---------- Errungenschaften (Abenteuer-Reiter von Minecraft) ----------
const where = pred => ({ trigger: 'minecraft:location', conditions: { player: { type: 'minecraft:entity_properties', entity: 'this', predicate: { 'minecraft:location': pred } } } });
const adv = (name, parent, icon, criteria) => write(NS, 'advancement/' + name, { parent, criteria,
  display: { icon: { id: icon }, title: { translate: 'advancements.lostchapters.' + name + '.title' },
    description: { translate: 'advancements.lostchapters.' + name + '.description' } }, requirements: [Object.keys(criteria)] });
adv('prehistoric_valley', 'minecraft:adventure/root', id('fern_frond'), { valley: where({ biomes: BIOME }) });
adv('stuck_in_tar', id('prehistoric_valley'), id('tar'), { tar: where({ block: { blocks: id('tar') } }) });
adv('amber_hunter', id('prehistoric_valley'), id('amber_block'), { amber: { trigger: 'minecraft:inventory_changed', conditions: { items: [{ items: id('amber_block') }] } } });
console.log('Urzeittal geschrieben.');
