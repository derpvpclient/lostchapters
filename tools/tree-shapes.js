// Baumformen: junge, krumme, breite, tote und umgestürzte Bäume für die Biome, dazu die Mischungen je Biom.
// Die Mischungen (…_mix) werden von worldgen.js, storm-worldgen.js und volcano-worldgen.js gepflanzt.
const fs = require('fs');
const path = require('path');
const ROOT = path.join(__dirname, '..', 'src', 'main', 'resources', 'data', 'lostchapters', 'worldgen', 'feature');
const id = p => `lostchapters:${p}`;
const mc = p => `minecraft:${p}`;
const feature = (name, obj) => fs.writeFileSync(path.join(ROOT, name + '.json'), JSON.stringify(obj, null, 2) + '\n');
const u = (min, max) => ({ type: mc('uniform'), min_inclusive: min, max_inclusive: max });
const log = name => ({ id: id(name), properties: { axis: 'y' } });
const leaves = name => ({ id: id(name), properties: { distance: '7', persistent: 'false', waterlogged: 'false' } });

// ---------- Stämme ----------
const straight = (base, a, b = 0) => ({ type: mc('straight_trunk_placer'), base_height: base, height_rand_a: a, height_rand_b: b });
const bent = (base, a, bend, minLeaves) => ({ type: mc('bending_trunk_placer'), base_height: base, height_rand_a: a, height_rand_b: 0, bend_length: bend, min_height_for_leaves: minLeaves });
const branched = (base, a, reach, fewest = 2) => ({ type: mc('cherry_trunk_placer'), base_height: base, height_rand_a: a, height_rand_b: 0,
  branch_count: { type: mc('weighted_list'), distribution: [{ data: fewest, weight: 1 }, { data: 3, weight: 2 }] },
  branch_horizontal_length: reach, branch_start_offset_from_top: { min_inclusive: -5, max_inclusive: -3 }, branch_end_offset_from_top: u(-1, 0) });

// ---------- Kronen ----------
const blob = (radius, height) => ({ type: mc('blob_foliage_placer'), radius, offset: 0, height });
const flat = (radius, offset = 0) => ({ type: mc('acacia_foliage_placer'), radius, offset });
const loose = (radius, height, tries) => ({ type: mc('random_spread_foliage_placer'), radius, offset: 0, foliage_height: height, leaf_placement_attempts: tries });
const bushy = { type: mc('bush_foliage_placer'), radius: 2, offset: 1, height: 2 };

const HANGING_MOSS = { type: mc('attached_to_leaves'), block_provider: { id: mc('pale_hanging_moss') }, directions: ['down'],
  exclusion_radius_xz: 0, exclusion_radius_y: 0, probability: 0.2, required_empty_blocks: 1 };
const onLogs = (block, probability) => ({ type: mc('attached_to_logs'), block_provider: { id: mc(block) }, directions: ['up'], probability });

function tree(name, trunk, wood, crown, leaf, decorators = [], soil = mc('soil_beneath_tree')) {
  feature(name, { type: mc('tree'), below_trunk_provider: soil, ignore_vines: true, decorators,
    foliage_placer: crown, foliage_provider: leaf,
    minimum_size: { type: mc('two_layers_feature_size'), limit: 1, lower_size: 0, upper_size: 1 },
    trunk_placer: trunk, trunk_provider: wood });
}
const fallen = (name, wood, length, decorators) => feature(name, { type: mc('fallen_tree'), log_length: length, log_decorators: decorators, stump_decorators: [], trunk_provider: wood });

/** Anteile sind echte Wahrscheinlichkeiten. random_selector prüft der Reihe nach, deshalb wird umgerechnet. */
function mix(name, usual, shares) {
  let left = 1;
  const features = Object.entries(shares).map(([f, share]) => {
    const chance = Math.round(share / left * 10000) / 10000;
    left -= share;
    return { chance, feature: { feature: id(f), placement: [] } };
  });
  feature(name, { type: mc('random_selector'), features, default: { feature: id(usual), placement: [] } });
}

// ---------- Erle (Moor) ----------
const ALDER = log('alder_log'), ALDER_LEAVES = leaves('alder_leaves');
tree('young_alder', straight(3, 2), ALDER, blob(2, 2), ALDER_LEAVES);
tree('crooked_alder', bent(6, 2, u(2, 4), 5), ALDER, loose(3, 2, 60), ALDER_LEAVES, [HANGING_MOSS]);
tree('broad_alder', branched(8, 2, u(3, 5)), ALDER, blob(3, 4), ALDER_LEAVES, [{ type: mc('leave_vine'), probability: 0.15 }, HANGING_MOSS]);
fallen('fallen_alder', ALDER, u(5, 9), [onLogs('moss_carpet', 0.5), onLogs('brown_mushroom', 0.1)]);
// Toter Baum mit Ästen: Statt Laub steht Luft.
tree('dead_alder', branched(6, 2, u(2, 3), 1), log('alder_wood'), blob(0, 1), { id: mc('air') });
mix('stilt_alder_mix', 'stilt_alder', { crooked_alder: 0.18, broad_alder: 0.14, young_alder: 0.16, fallen_alder: 0.07 });
mix('alder_mix', 'alder', { crooked_alder: 0.3, broad_alder: 0.2, young_alder: 0.15 });
mix('dead_snag_mix', 'dead_snag', { dead_alder: 0.2, crooked_alder: 0.08, young_alder: 0.07 });

// ---------- Blitzkiefer (Gewitter) ----------
const PINE = log('lightning_pine_log'), PINE_LEAVES = leaves('lightning_pine_leaves'), SPLIT = log('split_lightning_pine_log');
const SCARRED = { type: mc('weighted'), entries: [{ data: PINE, weight: 3 }, { data: SPLIT, weight: 1 }] };
tree('young_lightning_pine', straight(4, 2), PINE, { type: mc('spruce_foliage_placer'), radius: u(1, 2), offset: u(0, 1), trunk_height: 1 }, PINE_LEAVES);
tree('slender_lightning_pine', straight(10, 5), PINE, { type: mc('spruce_foliage_placer'), radius: u(1, 2), offset: u(0, 1), trunk_height: u(4, 7) }, PINE_LEAVES);
// Vom Wind schief gewachsen, mit flachen Nadeldächern.
tree('wind_bent_lightning_pine', bent(5, 2, u(3, 4), 5), SCARRED, flat(2, 1), PINE_LEAVES);
feature('giant_lightning_pine', { type: mc('tree'), below_trunk_provider: mc('soil_beneath_tree'), ignore_vines: true,
  decorators: [{ type: mc('alter_ground'), provider: mc('podzol_beneath_tree') }],
  foliage_placer: { type: mc('mega_pine_foliage_placer'), radius: 0, offset: 0, crown_height: u(9, 14) }, foliage_provider: PINE_LEAVES,
  minimum_size: { type: mc('two_layers_feature_size'), limit: 1, lower_size: 1, upper_size: 2 },
  trunk_placer: { type: mc('giant_trunk_placer'), base_height: 17, height_rand_a: 3, height_rand_b: 6 }, trunk_provider: SCARRED });
fallen('fallen_lightning_pine', SCARRED, u(5, 10), [onLogs('moss_carpet', 0.25)]);
mix('lightning_pine_mix', 'lightning_pine', { slender_lightning_pine: 0.22, young_lightning_pine: 0.18, giant_lightning_pine: 0.06, fallen_lightning_pine: 0.04 });
mix('lightning_pine_highland_mix', 'lightning_pine', { wind_bent_lightning_pine: 0.55, young_lightning_pine: 0.2 });

// ---------- Glutbaum (Vulkaninseln) ----------
const EMBER = log('ember_log'), EMBER_LEAVES = leaves('ember_leaves');
tree('ember_bush', straight(1, 0), EMBER, bushy, EMBER_LEAVES);
tree('crooked_ember_tree', bent(5, 2, u(3, 4), 5), EMBER, flat(2, 1), EMBER_LEAVES);
// Rinde rundum (wood), damit auf den Astknicken keine hellen Schnittflächen zu sehen sind.
tree('broad_ember_tree', branched(9, 2, u(3, 4), 3), log('ember_wood'), flat(3), EMBER_LEAVES);
tree('tall_ember_tree', straight(13, 4), EMBER, flat(3), EMBER_LEAVES);
tree('dead_ember_tree', branched(6, 1, u(2, 3), 1), log('ember_wood'), blob(0, 1), { id: mc('air') }, [], { id: mc('basalt'), properties: { axis: 'y' } });
fallen('fallen_ember_tree', EMBER, u(4, 8), []);
mix('ember_mix', 'ember_tree', { ember_bush: 0.2, crooked_ember_tree: 0.16, broad_ember_tree: 0.14, tall_ember_tree: 0.12, fallen_ember_tree: 0.04 });
mix('ember_ash_mix', 'dead_ember_tree', { fallen_ember_tree: 0.25, crooked_ember_tree: 0.1 });

// ---------- Tamariske (Küste, nur aus Setzlingen) ----------
const TAMARISK = log('tamarisk_log'), TAMARISK_LEAVES = leaves('tamarisk_leaves');
tree('crooked_tamarisk', bent(4, 2, u(2, 3), 4), TAMARISK, flat(2, 1), TAMARISK_LEAVES);
tree('broad_tamarisk', branched(7, 1, u(2, 3), 3), log('tamarisk_wood'), flat(2), TAMARISK_LEAVES);
