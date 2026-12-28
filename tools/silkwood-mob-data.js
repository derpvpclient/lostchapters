// Beute und Tags der Tiere und Gegner des Seidenwalds. Aufruf: node tools/silkwood-mob-data.js
const fs = require('fs');
const path = require('path');
const ROOT = path.join(__dirname, '..', 'src', 'main', 'resources', 'data');
const NS = 'lostchapters';
const id = p => `${NS}:${p}`;
const M = t => 'minecraft:' + t;
function write(ns, file, obj) {
  const f = path.join(ROOT, ns, file + '.json');
  fs.mkdirSync(path.dirname(f), { recursive: true });
  fs.writeFileSync(f, JSON.stringify(obj, null, 2) + '\n');
}
function addToTag(file, values) {
  const f = path.join(ROOT, 'minecraft', 'tags', file + '.json');
  const old = fs.existsSync(f) ? JSON.parse(fs.readFileSync(f, 'utf8')).values : [];
  write('minecraft', 'tags/' + file, { replace: false, values: [...old.filter(v => !values.includes(v)), ...values] });
}

// ---------- Beute ----------
const uni = (min, max) => ({ type: M('uniform'), min, max });
const looting = { type: M('enchanted_count_increase'), count: uni(0, 1), enchantment: M('looting') };
const smelt = JSON.parse(fs.readFileSync(path.join(ROOT, NS, 'loot_table/entities/monitor_lizard.json'), 'utf8')).pools[0].entries[0].modifier.find(m => m.type === M('furnace_smelt'));
const drop = (item, lo, hi, more = []) => ({ rolls: 1, entries: [{ type: M('item'), name: item, modifier: [{ type: M('set_count'), count: uni(lo, hi) }, looting, ...more] }] });
const loot = (name, pools) => write(NS, 'loot_table/entities/' + name, { type: M('entity'), pools, random_sequence: id('entities/' + name) });
loot('silkworm', [drop(id('raw_silkworm'), 1, 2, [smelt])]);
loot('moon_moth', [drop(id('raw_moth'), 1, 1, [smelt]), drop(id('wing_dust'), 1, 2)]);
loot('ball_beetle', [drop(id('raw_beetle'), 1, 2, [smelt]), drop(id('wing_case'), 0, 1)]);
loot('light_eater', [drop(id('dark_dust'), 1, 3)]);
loot('silk_spinner', [drop(id('moon_silk'), 1, 2), drop(M('string'), 0, 2)]);
loot('empty_husk', [drop(id('beetle_plate'), 1, 2)]);
loot('shrouded_enderman', [drop(M('ender_pearl'), 0, 1), drop(id('moon_silk'), 0, 2)]);

// ---------- Tags ----------
const optional = v => ({ id: v, required: false });
write(NS, 'tags/item/silkworm_food', { values: ['#' + M('leaves'), id('moon_leaves')] });
write(NS, 'tags/item/moon_moth_food', { values: ['#' + M('flowers'), optional(id('moonbloom'))] });
write(NS, 'tags/item/ball_beetle_food', { values: [M('chorus_fruit'), M('popped_chorus_fruit')] });
write(NS, 'tags/block/undrainable_lights', { values: [id('ring_lantern'), id('cocoon_lantern')] });
addToTag('entity_type/arthropod', ['silkworm', 'moon_moth', 'ball_beetle', 'light_eater', 'silk_spinner'].map(id));
addToTag('entity_type/fall_damage_immune', ['moon_moth', 'light_eater'].map(id));

// ---------- Schillernde Elytren: gleiches Item, Abnutzung und Verzauberungen bleiben erhalten ----------
write(NS, 'recipe/chitin_elytra', {
  type: M('crafting_transmute'), category: 'equipment', input: M('elytra'), material: id('wing_case'),
  result: { id: M('elytra'), components: {
    [M('equippable')]: { slot: 'chest', equip_sound: M('item.armor.equip_elytra'), asset_id: id('chitin_elytra'), damage_on_hurt: false },
    [M('item_model')]: id('chitin_elytra'),
  } },
});
const ASSETS = path.join(ROOT, '..', 'assets', NS);
const asset = (file, obj) => { fs.mkdirSync(path.dirname(path.join(ASSETS, file)), { recursive: true }); fs.writeFileSync(path.join(ASSETS, file + '.json'), JSON.stringify(obj, null, 2) + '\n'); };
asset('equipment/chitin_elytra', { layers: { wings: [{ texture: id('chitin_elytra') }] } });
for (const n of ['chitin_elytra', 'chitin_elytra_broken']) asset('models/item/' + n, { parent: 'item/generated', textures: { layer0: id('item/' + n) } });
const model = n => ({ type: M('model'), model: id('item/' + n) });
asset('items/chitin_elytra', { model: { type: M('condition'), property: M('broken'), on_false: model('chitin_elytra'), on_true: model('chitin_elytra_broken') } });
