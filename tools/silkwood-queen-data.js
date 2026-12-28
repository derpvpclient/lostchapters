// Beute der Königin der Nacht und ihrer Falter. Aufruf: node tools/silkwood-queen-data.js
const fs = require('fs');
const path = require('path');
const DIR = path.join(__dirname, '..', 'src', 'main', 'resources', 'data', 'lostchapters', 'loot_table', 'entities');
const M = t => 'minecraft:' + t, id = p => 'lostchapters:' + p;
const uni = (min, max) => ({ type: M('uniform'), min, max });
const looting = { type: M('enchanted_count_increase'), count: uni(0, 1), enchantment: M('looting') };
const plain = item => ({ rolls: 1, entries: [{ type: M('item'), name: item }] });
const drop = (item, lo, hi) => ({ rolls: 1, entries: [{ type: M('item'), name: item, modifier: [{ type: M('set_count'), count: uni(lo, hi) }, looting] }] });
const loot = (name, pools) => fs.writeFileSync(path.join(DIR, name + '.json'), JSON.stringify({ type: M('entity'), pools, random_sequence: id('entities/' + name) }, null, 2) + '\n');
// Die Kokonlaterne brennt nach dem Kampf aus; wer sie noch einmal rufen will, baut aus der Seide eine neue.
loot('night_queen', [plain(id('wing_fan')), plain(id('moon_brooch')), drop(id('moon_silk'), 10, 18), drop(id('beetle_plate'), 4, 8), drop(M('ender_pearl'), 3, 6)]);
loot('night_moth', [drop(id('moon_silk'), 0, 1)]);
console.log('Beute der Königin geschrieben.');
