// Neue Meeres- und Flusstiere: Beute und Errungenschaften. Läuft am Ende von tools/worldgen.js.
const fs = require('fs');
const path = require('path');
const ROOT = path.join(__dirname, '..', 'src', 'main', 'resources', 'data');
const NS = 'lostchapters';
const id = p => `${NS}:${p}`;
function write(file, obj) {
  const f = path.join(ROOT, NS, file + '.json');
  fs.mkdirSync(path.dirname(f), { recursive: true });
  fs.writeFileSync(f, JSON.stringify(obj, null, 2) + '\n');
}
// Fleisch wird gebraten, wenn das Tier brennt; Plünderung gibt mehr (wie beim Huhn).
const CHICKEN = JSON.parse(fs.readFileSync(path.join(__dirname, 'chicken_loot.json'), 'utf8'));
const looting = CHICKEN.pools[0].entries[0].modifier[1];
const smelt = CHICKEN.pools[1].entries[0].modifier[0];
const drop = (item, min, max) => ({ rolls: 1, entries: [{ type: 'minecraft:item', name: id(item), modifier: [smelt, { type: 'minecraft:set_count', count: { type: 'minecraft:uniform', min, max } }, looting] }] });
const bone = chance => ({ rolls: 1, conditions: [{ type: 'minecraft:random_chance', chance }], entries: [{ type: 'minecraft:item', name: 'minecraft:bone_meal' }] });
const loot = (name, pools) => write('loot_table/entities/' + name, { type: 'minecraft:entity', pools, random_sequence: id('entities/' + name) });
loot('mackerel', [drop('raw_mackerel', 1, 1), bone(0.05)]);
loot('trout', [drop('raw_trout', 1, 1), bone(0.05)]);
loot('catfish', [drop('raw_catfish', 1, 2), bone(0.05)]);
loot('tuna', [drop('raw_tuna', 2, 4), bone(0.1)]);
loot('shark', [drop('raw_shark', 2, 3), { rolls: 1, entries: [{ type: 'minecraft:item', name: 'minecraft:bone' }] }]);
loot('anglerfish', [drop('raw_anglerfish', 1, 2), { rolls: 1, entries: [{ type: 'minecraft:item', name: 'minecraft:glow_ink_sac' }] }]);
loot('manta_ray', []);

// Errungenschaften im Abenteuer-Reiter von Minecraft.
const killed = type => ({ trigger: 'minecraft:player_killed_entity', conditions: { entity: { type: 'minecraft:entity_properties', entity: 'this', predicate: { 'minecraft:entity_type': id(type) } } } });
const adv = (name, parent, icon, criteria, frame) => write('advancement/sea/' + name, { parent, criteria,
  display: { icon: { id: icon }, title: { translate: 'advancements.lostchapters.sea.' + name + '.title' },
    description: { translate: 'advancements.lostchapters.sea.' + name + '.description' }, ...(frame ? { frame } : {}) },
  requirements: frame === 'challenge' ? Object.keys(criteria).map(k => [k]) : [Object.keys(criteria)] });
adv('big_catch', 'minecraft:husbandry/root', id('raw_tuna'), { tuna: killed('tuna') });
adv('fish_expert', id('sea/big_catch'), id('cooked_trout'), Object.fromEntries(['mackerel', 'trout', 'catfish', 'tuna', 'anglerfish'].map(f =>
  [f, { trigger: 'minecraft:consume_item', conditions: { item: { items: id('cooked_' + f) } } }])), 'challenge');
adv('jaws', 'minecraft:adventure/root', id('raw_shark'), { shark: killed('shark') });
adv('light_in_the_deep', id('sea/jaws'), 'minecraft:glow_ink_sac', { angler: killed('anglerfish') });
console.log('Meerestiere geschrieben.');
