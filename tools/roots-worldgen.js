// Weltgenerierung und Daten des Wurzelhöhlen-Updates (Höhlen-Biom, uralte Bäume, Beute, Tags, Errungenschaften).
// Läuft am Ende von tools/worldgen.js, geht aber auch allein.
const fs = require('fs');
const path = require('path');
const ROOT = path.join(__dirname, '..', 'src', 'main', 'resources', 'data');
const VANILLA = path.join(__dirname, '..', '..', 'vanilla', 'data', 'minecraft', 'worldgen');
const NS = 'lostchapters';
const id = p => `${NS}:${p}`;
const M = p => `minecraft:${p}`;
function write(ns, file, obj) {
  const f = path.join(ROOT, ns, file + '.json');
  fs.mkdirSync(path.dirname(f), { recursive: true });
  fs.writeFileSync(f, JSON.stringify(obj, null, 2) + '\n');
}
function addToTag(ns, file, values) {
  const f = path.join(ROOT, ns, 'tags', file + '.json');
  const old = fs.existsSync(f) ? JSON.parse(fs.readFileSync(f, 'utf8')).values : [];
  write(ns, 'tags/' + file, { ...(ns === 'minecraft' ? { replace: false } : {}), values: [...old.filter(v => !values.includes(v)), ...values] });
}
const CAVES = id('root_caves');

// ---------- Bewuchs: gebaut in RootFeature.java, sucht sich seine Plätze selbst ----------
write(NS, 'worldgen/feature/root_caves', { type: CAVES });
write(NS, 'worldgen/placed_feature/root_caves', { feature: CAVES, placement: [] });

// ---------- Biom ----------
const group = (type, lo, hi, weight) => ({ type, count: lo === hi ? lo : { type: M('uniform'), min_inclusive: lo, max_inclusive: hi }, weight });
const b = JSON.parse(fs.readFileSync(path.join(VANILLA, 'biome/lush_caves.json'), 'utf8'));
const spawns = b.attributes['minecraft:gameplay/natural_mob_spawns'].argument.spawns_by_category;
delete spawns.axolotls;
delete spawns.water_ambient;
spawns.creature = [group(id('mole'), 2, 3, 10)];
spawns.ambient = [group(id('ember_beetle'), 2, 4, 10)];
spawns.monster = [group(id('root_spider'), 1, 1, 90), ...spawns.monster.filter(m => m.type !== M('slime'))];
spawns.monster.find(m => m.type === M('spider')).weight = 40;
b.attributes['minecraft:visual/fog_color'] = '#c98f4e';
b.attributes['minecraft:visual/water_fog_color'] = '#3a2a16';
b.attributes['minecraft:visual/ambient_light_color'] = '#1c130b'; // etwas wärmer und heller als in anderen Höhlen (#0a0a0a)
b.effects = { ...b.effects, water_color: '#6f7a4a', grass_color: '#9aa04a', foliage_color: '#93903c' };
b.features[9] = [M('glow_lichen'), id('root_caves')];
b.attributes = Object.fromEntries(Object.keys(b.attributes).sort().map(k => [k, b.attributes[k]]));
write(NS, 'worldgen/biome/root_caves', b);
for (const t of ['is_overworld', 'is_cave', 'has_structure/trial_chambers', 'has_structure/mineshaft', 'stronghold_biased_to']) addToTag('minecraft', 'worldgen/biome/' + t, [CAVES]);

// ---------- Uralte Bäume (Bauplan in AncientTree.java). Geprüft wird das Biom unten in der Halle ----------
write(NS, 'tags/worldgen/biome/has_structure/ancient_tree', { values: [CAVES] });
write(NS, 'worldgen/structure/ancient_tree', { type: id('ancient_tree'), biomes: '#' + id('has_structure/ancient_tree'), spawn_overrides: {}, step: 'surface_structures', terrain_adaptation: 'none' });
write(NS, 'worldgen/structure_set/ancient_tree', { structures: [{ structure: id('ancient_tree'), weight: 1 }], placement: { type: M('random_spread'), spacing: 10, separation: 4, salt: 60418827 } });

// ---------- Beute ----------
const looting = { type: M('enchanted_count_increase'), count: { type: M('uniform'), min: 0, max: 1 }, enchantment: M('looting') };
const smelt = JSON.parse(fs.readFileSync(path.join(ROOT, NS, 'loot_table/entities/monitor_lizard.json'), 'utf8')).pools[0].entries[0].modifier.find(m => m.type === M('furnace_smelt'));
const uni = (min, max) => ({ type: M('uniform'), min, max });
const drop = (item, min, max, ...more) => ({ rolls: 1, entries: [{ type: M('item'), name: item, modifier: [{ type: M('set_count'), count: uni(min, max) }, looting, ...more] }] });
const entity = (name, ...pools) => write(NS, 'loot_table/entities/' + name, { type: M('entity'), pools, random_sequence: id('entities/' + name) });
entity('mole', drop(id('raw_mole'), 1, 2, smelt));
entity('ember_beetle', drop(id('grub'), 0, 1, smelt));
entity('root_spider', drop(M('string'), 0, 2), drop(id('root_strand'), 1, 2),
  { rolls: 1, entries: [{ type: M('item'), name: M('spider_eye'), condition: { type: M('all_of'), terms: [{ type: M('killed_by_player') }, { type: M('random_chance'), chance: 0.33 }] } }] });

const item = (name, weight, lo, hi) => ({ type: M('item'), name, weight, modifier: [{ type: M('set_count'), count: uni(lo, hi) }] });
// Was Maulwürfe aus der Erde mitbringen: rohes Erz, selten ein Edelstein.
write(NS, 'loot_table/gameplay/mole_finds', { type: M('gift'), random_sequence: id('gameplay/mole_finds'), pools: [{ rolls: 1, entries: [
  item(M('raw_iron'), 14, 1, 2), item(M('raw_copper'), 14, 1, 4), item(M('coal'), 12, 1, 3), item(M('raw_gold'), 8, 1, 2), item(M('redstone'), 7, 2, 4), item(M('lapis_lazuli'), 7, 1, 3),
  item(M('flint'), 6, 1, 2), item(M('clay_ball'), 6, 2, 4), item(id('glow_tuber'), 6, 1, 2), item(M('amethyst_shard'), 3, 1, 2), item(M('emerald'), 2, 1, 1), item(M('diamond'), 1, 1, 1)] }] });

// ---------- Tags ----------
write(NS, 'tags/item/mole_treats', { values: [id('grub')] });
write(NS, 'tags/item/mole_food', { values: [id('glow_tuber')] });
write(NS, 'tags/block/mole_ores', { values: ['#minecraft:ores'] });
write(NS, 'tags/block/mole_earth', { values: ['#minecraft:substrate_overworld', id('humus')] });
write(NS, 'tags/block/mole_diggable', { values: ['#lostchapters:mole_earth', '#minecraft:base_stone_overworld', '#minecraft:sand', M('gravel'), M('clay')] });
write(NS, 'tags/block/glow_tuber_ground', { values: [id('humus'), '#lostchapters:rootwood_logs', M('moss_block'), M('rooted_dirt')] });
addToTag('minecraft', 'item/meat', ['raw_mole', 'cooked_mole'].map(id));
addToTag('minecraft', 'entity_type/fall_damage_immune', ['ember_beetle', 'root_spider'].map(id));
addToTag('minecraft', 'entity_type/arthropod', ['ember_beetle', 'root_spider'].map(id));

// ---------- Errungenschaften (eigener Reiter) ----------
const BY_CODE = { trigger: M('impossible') }; // vom Mod selbst vergeben (RootAdvancements.award)
for (const a of [
  { name: 'root', icon: id('rootwood_log'), when: { trigger: M('location'), conditions: { player: { type: M('entity_properties'), entity: 'this', predicate: { [M('location')]: { biomes: CAVES } } } } } },
  { name: 'feed_mole', parent: 'root', icon: id('grub') },
  { name: 'mole_ore', parent: 'feed_mole', icon: M('raw_iron') },
  { name: 'mole_gift', parent: 'feed_mole', icon: id('molehill') },
  { name: 'beetle_jar', parent: 'root', icon: id('ember_beetle_jar') },
  { name: 'spider_stuck', parent: 'root', icon: id('root_strand'), frame: 'goal' },
]) {
  const key = 'advancements.lostchapters.roots.' + a.name;
  const display = { icon: { id: a.icon }, title: { translate: key + '.title' }, description: { translate: key + '.description' } };
  if (a.frame) display.frame = a.frame;
  if (!a.parent) Object.assign(display, { background: id('block/humus'), show_toast: true, announce_to_chat: false });
  write(NS, 'advancement/roots/' + a.name, { ...(a.parent ? { parent: id('roots/' + a.parent) } : {}), criteria: { done: a.when || BY_CODE }, display, requirements: [['done']] });
}
console.log('Wurzelhöhlen-Weltgenerierung geschrieben.');
