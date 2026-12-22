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

// ---------- Bäume, Gruben, Skelette, Nester ----------
const u = (min, max) => ({ type: 'minecraft:uniform', min_inclusive: min, max_inclusive: max });
const rare = chance => [{ type: 'minecraft:rarity_filter', chance }, ...ground(1)];
function place(name, placed, feature, placement) {
  write(NS, 'worldgen/feature/' + name, feature);
  write(NS, 'worldgen/placed_feature/' + placed, { feature: id(name), placement });
}
place('giant_fern', 'giant_ferns', { type: id('giant_fern') }, ground(u(4, 8)));
place('scale_tree', 'scale_trees', { type: id('scale_tree') }, ground(u(1, 3)));
place('tar_pit', 'tar_pits', { type: id('prehistoric_pit'), tar: true }, [{ type: 'minecraft:rarity_filter', chance: 2 }, ...ground(3)]);
place('prehistoric_pond', 'prehistoric_ponds', { type: id('prehistoric_pit'), tar: false }, [{ type: 'minecraft:rarity_filter', chance: 2 }, ...ground(3)]);
place('prehistoric_fossil', 'prehistoric_fossils', { type: id('prehistoric_fossil') }, [{ type: 'minecraft:rarity_filter', chance: 9 }, ...ground(1)]);
place('dinosaur_nest', 'dinosaur_nests', { type: id('dinosaur_nest') }, [{ type: 'minecraft:rarity_filter', chance: 6 }, ...ground(4)]);
// Bodenpflanzen in Gruppen. chance: in jedem wievielten Chunk.
const tri = r => ({ type: 'minecraft:trapezoid', max: r, min: -r, plateau: 0 });
function patch(name, state, count, tries) {
  place(name, 'patch_' + name, { type: 'minecraft:simple_block', to_place: state }, [
    { type: 'minecraft:count', count }, { type: 'minecraft:in_square' }, { type: 'minecraft:heightmap', heightmap: 'MOTION_BLOCKING_NO_LEAVES' }, { type: 'minecraft:biome' },
    { type: 'minecraft:count', count: tries }, { type: 'minecraft:offset', x: tri(6), y: tri(2), z: tri(6) },
    { type: 'minecraft:block_predicate_filter', predicate: { type: 'minecraft:all_of', predicates: [
      { type: 'minecraft:matching_block_tag', tag: 'minecraft:air' }, { type: 'minecraft:would_survive', state }] } }]);
}
patch('horsetail', { id: id('horsetail'), properties: { half: 'lower' } }, 1, 24);
patch('prehistoric_large_fern', { id: 'minecraft:large_fern', properties: { half: 'lower' } }, 1, 40);
patch('prehistoric_fern', { id: 'minecraft:fern' }, 4, 40);
write(NS, 'worldgen/feature/ore_amber', { type: 'minecraft:ore', discard_chance_on_air_exposure: 0, size: 6, targets: [
  { state: { id: id('amber_block') }, target: { predicate_type: 'minecraft:block_match', block: 'minecraft:orange_terracotta' } },
  { state: { id: id('amber_ore') }, target: { predicate_type: 'minecraft:tag_match', tag: 'minecraft:terracotta' } }] });
write(NS, 'worldgen/placed_feature/ore_amber', { feature: id('ore_amber'), placement: [{ type: 'minecraft:count', count: 40 }, { type: 'minecraft:in_square' },
  { type: 'minecraft:height_range', height: { type: 'minecraft:uniform', min_inclusive: { absolute: 60 }, max_inclusive: { absolute: 200 } } }, { type: 'minecraft:biome' }] });

// ---------- Biom ----------
const b = vanilla('biome/jungle');
b.features[6] = [...b.features[6], id('ore_amber')];
// Nur eigene Pflanzen: keine Dschungelbäume, Lianen, Melonen oder Bambus.
b.features[9] = ['minecraft:glow_lichen', id('prehistoric_fossils'), id('tar_pits'), id('prehistoric_ponds'), id('dinosaur_nests'), id('scale_trees'), id('giant_ferns'),
  id('patch_horsetail'), id('patch_prehistoric_large_fern'), id('patch_prehistoric_fern')];
b.effects = { water_color: '#4a7a5a', grass_color: '#8f9b3c', foliage_color: '#6f8a2e' };
const sp = b.attributes['minecraft:gameplay/natural_mob_spawns'].argument.spawns_by_category;
const mob = (type, min, max, weight) => ({ type, count: u(min, max), weight });
sp.creature = [mob(id('triceratops'), 2, 4, 10), mob(id('brachiosaurus'), 1, 2, 6), mob(id('raptor'), 2, 3, 5), mob(id('giant_millipede'), 1, 2, 5), mob('minecraft:frog', 1, 3, 3)];
sp.ambient = [mob(id('meganeura'), 1, 3, 20)];
sp.monster = sp.monster.filter(m => m.type !== 'minecraft:ocelot');
// Saurier sollen auffallen: dreimal so oft Tiere beim Erzeugen der Welt wie üblich.
b.attributes['minecraft:gameplay/creature_world_gen_spawn_probability'] = 0.3;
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
  cond('minecraft:on_floor', cond('minecraft:not_underwater', seq(noise(0.35, 10, block('minecraft:podzol')), noise(-10, -0.55, block('minecraft:mud')), noise(-0.55, -0.35, block('minecraft:coarse_dirt')),
    noise(0.05, 0.18, block('minecraft:moss_block')), block('minecraft:grass_block')))),
)));

// ---------- Errungenschaften (Abenteuer-Reiter von Minecraft) ----------
const where = pred => ({ trigger: 'minecraft:location', conditions: { player: { type: 'minecraft:entity_properties', entity: 'this', predicate: { 'minecraft:location': pred } } } });
const adv = (name, parent, icon, criteria) => write(NS, 'advancement/' + name, { parent, criteria,
  display: { icon: { id: icon }, title: { translate: 'advancements.lostchapters.' + name + '.title' },
    description: { translate: 'advancements.lostchapters.' + name + '.description' } }, requirements: [Object.keys(criteria)] });
adv('prehistoric_valley', 'minecraft:adventure/root', id('fern_frond'), { valley: where({ biomes: BIOME }) });
adv('stuck_in_tar', id('prehistoric_valley'), id('tar'), { tar: where({ block: { blocks: id('tar') } }) });
adv('amber_hunter', id('prehistoric_valley'), id('amber_block'), { amber: { trigger: 'minecraft:inventory_changed', conditions: { items: [{ items: id('amber_block') }] } } });
const got = items => ({ trigger: 'minecraft:inventory_changed', conditions: { items: [{ items }] } });
const entity = type => ({ type: 'minecraft:entity_properties', entity: 'this', predicate: { 'minecraft:entity_type': type } });
const EGGS = ['brachiosaurus_egg', 'triceratops_egg', 'raptor_egg'];
adv('egg_thief', id('prehistoric_valley'), id('triceratops_egg'), { egg: got(EGGS.map(id)) });
adv('dont_turn_around', id('prehistoric_valley'), id('raptor_egg'), { raptor: { trigger: 'minecraft:player_killed_entity', conditions: { entity: entity(id('raptor')) } } });
adv('taken_by_the_horns', id('prehistoric_valley'), 'minecraft:goat_horn', { hit: { trigger: 'minecraft:entity_hurt_player', conditions: { damage: { type: { source_entity: { 'minecraft:entity_type': id('triceratops') } } } } } });
adv('stone_age_barbecue', id('egg_thief'), id('cooked_dinosaur_meat'), { eat: { trigger: 'minecraft:consume_item', conditions: { item: { items: id('cooked_dinosaur_meat') } } } });

// ---------- Beute, Futter, Beutetiere ----------
const CHICKEN = JSON.parse(fs.readFileSync(path.join(__dirname, 'chicken_loot.json'), 'utf8'));
const looting = CHICKEN.pools[1].entries[0].modifier.find(m => m.type === 'minecraft:enchanted_count_increase') || (() => { throw new Error('Plünderung fehlt'); })();
const smelt = CHICKEN.pools[1].entries[0].modifier[0];
const drop = (item, min, max, cooked) => ({ rolls: 1, entries: [{ type: 'minecraft:item', name: item, modifier: [{ type: 'minecraft:set_count', count: { type: 'minecraft:uniform', min, max } }, looting, ...(cooked ? [smelt] : [])] }] });
const mobLoot = (name, ...pools) => write(NS, 'loot_table/entities/' + name, { type: 'minecraft:entity', pools, random_sequence: id('entities/' + name) });
mobLoot('brachiosaurus', drop(id('raw_dinosaur_meat'), 4, 8, true), drop('minecraft:leather', 2, 5), drop('minecraft:bone', 2, 4));
mobLoot('triceratops', drop(id('raw_dinosaur_meat'), 2, 4, true), drop('minecraft:leather', 1, 3), drop('minecraft:bone', 1, 2));
mobLoot('raptor', drop(id('raw_dinosaur_meat'), 1, 1, true), drop('minecraft:feather', 1, 3));
mobLoot('giant_millipede', drop(id('raw_bug_leg'), 2, 4, true), drop('minecraft:bone_meal', 0, 2));
mobLoot('meganeura', drop(id('raw_bug_leg'), 1, 1, true));
write(NS, 'tags/item/plant_eater_food', { values: ['minecraft:fern', 'minecraft:large_fern', 'minecraft:leaf_litter', id('horsetail'), id('fern_sprout')] });
write(NS, 'tags/item/raptor_food', { values: ['minecraft:chicken', 'minecraft:rabbit', id('raw_bug_leg')] });
write(NS, 'tags/entity_type/meganeura_prey', { values: ['minecraft:silverfish', 'minecraft:endermite', 'minecraft:bat', id('dragonfly')] });
const find = (name, weight) => ({ type: 'minecraft:item', name, weight });
write(NS, 'loot_table/archaeology/prehistoric_fossil', { type: 'minecraft:archaeology', random_sequence: id('archaeology/prehistoric_fossil'), pools: [{ rolls: 1, entries: [
  find('minecraft:bone', 6), find('minecraft:coal', 4), find(id('bog_amber'), 4), find('minecraft:clay_ball', 3), find(id('raptor_egg'), 1), find(id('triceratops_egg'), 1), find(id('brachiosaurus_egg'), 1)] }] });

// ---------- Eier: Blockzustand, Form und Item ----------
const ASSETS = path.join(ROOT, '..', 'assets', NS);
function asset(file, obj) {
  const f = path.join(ASSETS, file + '.json');
  fs.mkdirSync(path.dirname(f), { recursive: true });
  fs.writeFileSync(f, JSON.stringify(obj, null, 2) + '\n');
}
const cube = (from, to) => ({ from, to, faces: Object.fromEntries(['north', 'south', 'east', 'west', 'up', 'down'].map(side => {
  const [a, b] = side === 'up' || side === 'down' ? [2, 2] : [1, 1];
  return [side, { texture: '#egg', uv: a === 2 ? [from[0], from[2], to[0], to[2]] : [from[0], 14 - to[1], to[0], 14 - from[1]] }];
})) });
asset('models/block/dinosaur_egg', { parent: 'minecraft:block/block', textures: { particle: '#egg' }, elements: [cube([3, 1, 3], [13, 9, 13]), cube([4, 9, 4], [12, 12, 12]), cube([5, 12, 5], [11, 13, 11]), cube([4, 0, 4], [12, 1, 12])] });
for (const egg of EGGS) {
  for (let i = 0; i < 3; i++) asset(`models/block/${egg}_${i}`, { parent: id('block/dinosaur_egg'), textures: { egg: id(`block/${egg}_${i}`) } });
  asset('blockstates/' + egg, { variants: Object.fromEntries([0, 1, 2].map(i => ['hatch=' + i, { model: id(`block/${egg}_${i}`) }])) });
  asset('models/item/' + egg, { parent: 'minecraft:item/generated', textures: { layer0: id('item/' + egg) } });
  asset('items/' + egg, { model: { type: 'minecraft:model', model: id('item/' + egg) } });
}
console.log('Urzeittal geschrieben.');
