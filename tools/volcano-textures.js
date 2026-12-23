// Zeichnet die Texturen der Vulkaninseln. Aufruf: node tools/volcano-textures.js
// Holz und Laub entstehen aus den Erlen-Texturen, Steine und Pflanzen aus umgefärbten Vanilla-Texturen,
// der Rest wird hier Pixel für Pixel gezeichnet.
const fs = require('fs');
const path = require('path');
const zlib = require('zlib');

const TEX = path.join(__dirname, '..', 'src', 'main', 'resources', 'assets', 'lostchapters', 'textures');
const VAN = path.join(__dirname, '..', '..', 'vanilla', 'assets', 'minecraft', 'textures');

// ---------- PNG lesen/schreiben (RGBA, 8 Bit) ----------
const CRC = (() => { const t = []; for (let n = 0; n < 256; n++) { let c = n; for (let k = 0; k < 8; k++) c = c & 1 ? 0xedb88320 ^ (c >>> 1) : c >>> 1; t[n] = c >>> 0; } return t; })();
function crc(buf) { let c = 0xffffffff; for (const b of buf) c = CRC[(c ^ b) & 255] ^ (c >>> 8); return (c ^ 0xffffffff) >>> 0; }
function chunk(type, data) {
  const len = Buffer.alloc(4); len.writeUInt32BE(data.length);
  const td = Buffer.concat([Buffer.from(type), data]);
  const c = Buffer.alloc(4); c.writeUInt32BE(crc(td));
  return Buffer.concat([len, td, c]);
}
function writePng(file, w, h, rgba) {
  const raw = Buffer.alloc((w * 4 + 1) * h);
  for (let y = 0; y < h; y++) { raw[y * (w * 4 + 1)] = 0; rgba.copy(raw, y * (w * 4 + 1) + 1, y * w * 4, (y + 1) * w * 4); }
  const ihdr = Buffer.alloc(13); ihdr.writeUInt32BE(w, 0); ihdr.writeUInt32BE(h, 4); ihdr[8] = 8; ihdr[9] = 6;
  fs.mkdirSync(path.dirname(file), { recursive: true });
  fs.writeFileSync(file, Buffer.concat([Buffer.from([137, 80, 78, 71, 13, 10, 26, 10]), chunk('IHDR', ihdr), chunk('IDAT', zlib.deflateSync(raw)), chunk('IEND', Buffer.alloc(0))]));
}
function readPng(file) {
  const b = fs.readFileSync(file); let p = 8, w, h, ct, bits, idat = [], plte = null, trns = null;
  while (p < b.length) {
    const len = b.readUInt32BE(p), type = b.toString('ascii', p + 4, p + 8), d = b.subarray(p + 8, p + 8 + len);
    if (type === 'IHDR') { w = d.readUInt32BE(0); h = d.readUInt32BE(4); ct = d[9]; bits = d[8]; if (bits !== 8 && ct !== 3 && ct !== 0) throw new Error('nur 8 Bit: ' + file); }
    else if (type === 'PLTE') plte = d; else if (type === 'tRNS') trns = d; else if (type === 'IDAT') idat.push(d);
    p += 12 + len;
  }
  const bpp = { 6: 4, 2: 3, 3: 1, 0: 1, 4: 2 }[ct];
  const raw = zlib.inflateSync(Buffer.concat(idat)), stride = bits < 8 ? Math.ceil(w * bits / 8) : w * bpp, out = Buffer.alloc(w * h * 4), prev = Buffer.alloc(stride), cur = Buffer.alloc(stride);
  for (let y = 0; y < h; y++) {
    const f = raw[y * (stride + 1)];
    for (let i = 0; i < stride; i++) {
      const x = raw[y * (stride + 1) + 1 + i], a = i >= bpp ? cur[i - bpp] : 0, up = prev[i], c = i >= bpp ? prev[i - bpp] : 0;
      let v = x;
      if (f === 1) v = x + a; else if (f === 2) v = x + up; else if (f === 3) v = x + ((a + up) >> 1);
      else if (f === 4) { const pp = a + up - c, pa = Math.abs(pp - a), pb = Math.abs(pp - up), pc = Math.abs(pp - c); v = x + (pa <= pb && pa <= pc ? a : pb <= pc ? up : c); }
      cur[i] = v & 255;
    }
    for (let x = 0; x < w; x++) {
      const o = (y * w + x) * 4, s = x * bpp;
      if (bits < 8) { const v = (cur[(x * bits) >> 3] >> (8 - bits - ((x * bits) & 7))) & ((1 << bits) - 1); if (ct === 3) { out[o] = plte[v * 3]; out[o + 1] = plte[v * 3 + 1]; out[o + 2] = plte[v * 3 + 2]; out[o + 3] = trns && v < trns.length ? trns[v] : 255; } else { out[o] = out[o + 1] = out[o + 2] = v * 255 / ((1 << bits) - 1); out[o + 3] = 255; } continue; }
      if (ct === 6) cur.copy(out, o, s, s + 4);
      else if (ct === 2) { out[o] = cur[s]; out[o + 1] = cur[s + 1]; out[o + 2] = cur[s + 2]; out[o + 3] = 255; }
      else if (ct === 3) { const i = cur[s]; out[o] = plte[i * 3]; out[o + 1] = plte[i * 3 + 1]; out[o + 2] = plte[i * 3 + 2]; out[o + 3] = trns && i < trns.length ? trns[i] : 255; }
      else if (ct === 0) { out[o] = out[o + 1] = out[o + 2] = cur[s]; out[o + 3] = 255; }
      else if (ct === 4) { out[o] = out[o + 1] = out[o + 2] = cur[s]; out[o + 3] = cur[s + 1]; }
    }
    cur.copy(prev);
  }
  // Animierte Vanilla-Texturen: nur das erste Bild.
  return { w, h: Math.min(h, w), data: out.subarray(0, w * Math.min(h, w) * 4) };
}
const hex = c => { const m = c.replace('#', ''); return [parseInt(m.slice(0, 2), 16), parseInt(m.slice(2, 4), 16), parseInt(m.slice(4, 6), 16)]; };
const lumOf = (d, i) => 0.3 * d[i] + 0.59 * d[i + 1] + 0.11 * d[i + 2];
function ramp(stops) { const c = stops.map(hex); return t => { const f = Math.max(0, Math.min(1, t)) * (c.length - 1), i = Math.min(c.length - 2, Math.floor(f)), k = f - i; return c[i].map((v, j) => Math.round(v + (c[i + 1][j] - v) * k)); }; }
const src = s => s.startsWith('vanilla:') ? path.join(VAN, s.slice(8)) : path.join(TEX, s);

/** Färbt eine Textur um: Helligkeit -> Farbskala. keep(r,g,b) = Pixel unverändert lassen. */
function recolor(from, dst, r, keep) {
  const img = readPng(src(from)), d = Buffer.from(img.data);
  let lo = 255, hi = 0;
  for (let i = 0; i < d.length; i += 4) if (d[i + 3] && !(keep && keep(d[i], d[i + 1], d[i + 2]))) { const l = lumOf(d, i); lo = Math.min(lo, l); hi = Math.max(hi, l); }
  for (let i = 0; i < d.length; i += 4) {
    if (!d[i + 3] || (keep && keep(d[i], d[i + 1], d[i + 2]))) continue;
    const [a, b, c] = r((lumOf(d, i) - lo) / Math.max(1, hi - lo)); d[i] = a; d[i + 1] = b; d[i + 2] = c;
  }
  writePng(path.join(TEX, dst), img.w, img.h, d);
  return { w: img.w, h: img.h, data: d };
}
// Fester Zufall je Pixel, damit jede Ausführung dieselben Bilder malt.
const N = (x, y, s) => { let h = (x * 374761393 + y * 668265263 + s * 2147483647) | 0; h = Math.imul(h ^ (h >>> 13), 1274126177); return ((h ^ (h >>> 16)) >>> 0) / 4294967295; };
function draw(dst, fn, w = 16, h = 16) {
  const d = Buffer.alloc(w * h * 4);
  for (let y = 0; y < h; y++) for (let x = 0; x < w; x++) { const c = fn(x, y); if (c) { const o = (y * w + x) * 4; const v = typeof c === 'string' ? hex(c) : c; d[o] = v[0]; d[o + 1] = v[1]; d[o + 2] = v[2]; d[o + 3] = v[3] === undefined ? 255 : v[3]; } }
  writePng(path.join(TEX, dst), w, h, d);
}
const isGreen = (r, g, b) => g > r + 10 && g > b;
const isBrown = (r, g, b) => r > b + 20 && g < r && Math.abs(r - g) < 60 && r < 170;

// ---------- Glutbaum: dunkelrote Rinde, orangerotes Kernholz ----------
const EMBER = { bark: ramp(['#2a1210', '#4a1c16', '#6a2a1c', '#8a3a22', '#a84e2a']), inner: ramp(['#6a2a14', '#9a421c', '#c45e24', '#e07c34', '#f4a050']) };
const WOOD_FILES = [
  ['block/alder_log.png', 'block/ember_log.png', 'bark'], ['block/alder_log_top.png', 'block/ember_log_top.png', 'inner'],
  ['block/stripped_alder_log.png', 'block/stripped_ember_log.png', 'inner'], ['block/stripped_alder_log_top.png', 'block/stripped_ember_log_top.png', 'inner'],
  ['block/alder_planks.png', 'block/ember_planks.png', 'inner'], ['block/alder_door_bottom.png', 'block/ember_door_bottom.png', 'inner'],
  ['block/alder_door_top.png', 'block/ember_door_top.png', 'inner'], ['block/alder_trapdoor.png', 'block/ember_trapdoor.png', 'inner'],
  ['block/alder_sign.png', 'block/ember_sign.png', 'inner'], ['block/alder_hanging_sign.png', 'block/ember_hanging_sign.png', 'inner'],
  ['gui/signs/alder.png', 'gui/signs/ember.png', 'inner'], ['gui/hanging_signs/alder.png', 'gui/hanging_signs/ember.png', 'inner'],
  ['item/alder_door.png', 'item/ember_door.png', 'inner'], ['item/alder_sign.png', 'item/ember_sign.png', 'inner'], ['item/alder_hanging_sign.png', 'item/ember_hanging_sign.png', 'inner'],
];
for (const [from, to, part] of WOOD_FILES) if (fs.existsSync(src(from))) recolor(from, to, EMBER[part]);
// Entity-Schild (Hängeschild-Körper) gibt es auch.
for (const kind of ['signs', 'signs/hanging']) {
  const from = `entity/${kind}/alder.png`;
  if (fs.existsSync(src(from))) recolor(from, `entity/${kind}/ember.png`, EMBER.inner);
}
// Laub: sattes Dunkelgrün mit roten Spitzen (wie ein Drachenbaum mit Harztropfen).
{
  const leaves = recolor('block/alder_leaves.png', 'block/ember_leaves.png', ramp(['#16301a', '#24502a', '#3a7034', '#5a9040', '#7aa84a']));
  const d = leaves.data;
  for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) { const o = (y * 16 + x) * 4; if (d[o + 3] && N(x, y, 7) < 0.07) { d[o] = 200; d[o + 1] = 52; d[o + 2] = 30; } }
  writePng(path.join(TEX, 'block/ember_leaves.png'), 16, 16, d);
}
recolor('block/alder_sapling.png', 'block/ember_sapling.png', ramp(['#2a1210', '#6a2a1c', '#3a7034', '#7aa84a']));

// ---------- Böden ----------
recolor('vanilla:block/sand.png', 'block/volcanic_ash.png', ramp(['#4e4b48', '#63605c', '#7a7672', '#8f8b86', '#a6a19b']));
recolor('vanilla:block/sand.png', 'block/black_sand.png', ramp(['#121214', '#1c1c20', '#26262b', '#323238', '#45454c']));
// Bims: hellgrau-beige mit vielen kleinen Poren.
draw('block/pumice.png', (x, y) => {
  const n = N(x, y, 3), hole = N(x >> 1, y >> 1, 11) < 0.16 && N(x, y, 5) < 0.7;
  if (hole) return n < 0.5 ? '#7c766c' : '#8a8478';
  return ['#bdb6a8', '#c8c1b2', '#d2ccbe', '#b2ab9c'][Math.floor(n * 4)];
});

// ---------- Basaltziegel ----------
const BASALT = ramp(['#1a1a1e', '#26262c', '#323238', '#40404a', '#55555f']);
recolor('vanilla:block/stone_bricks.png', 'block/basalt_bricks.png', BASALT);
recolor('vanilla:block/chiseled_stone_bricks.png', 'block/chiseled_basalt_bricks.png', BASALT);

// ---------- Schwefel ----------
const SULFUR = ['#8a7a10', '#c8b018', '#e8d42a', '#f6ec6a'];
function oreOn(base, dst, seed) {
  const img = readPng(src(base)), d = img.data;
  draw(dst, (x, y) => {
    const o = (y * 16 + x) * 4;
    const blob = N(x >> 1, y >> 1, seed) < 0.22 && N(x, y, seed + 1) < 0.85;
    if (blob) return SULFUR[Math.floor(N(x, y, seed + 2) * 4)];
    return [d[o], d[o + 1], d[o + 2]];
  });
}
oreOn('vanilla:block/stone.png', 'block/sulfur_ore.png', 21);
oreOn('vanilla:block/smooth_basalt.png', 'block/basalt_sulfur_ore.png', 31);
draw('block/sulfur_block.png', (x, y) => {
  const edge = x === 0 || y === 0 || x === 15 || y === 15;
  const n = N(x, y, 41);
  return edge ? '#b8a014' : SULFUR[1 + Math.floor(n * 3)];
});
recolor('vanilla:item/glowstone_dust.png', 'item/sulfur.png', ramp(['#6a5c0c', '#b09a16', '#e0cc28', '#faf080']));
recolor('vanilla:item/resin_clump.png', 'item/ember_resin.png', ramp(['#4a0c06', '#8a1e0c', '#c83a14', '#f06a24', '#ffb060']));

// ---------- Obsidianglas: dunkelvioletter Rahmen, getönte Scheibe ----------
draw('block/obsidian_glass.png', (x, y) => {
  const edge = x === 0 || y === 0 || x === 15 || y === 15;
  if (edge) return N(x, y, 51) < 0.5 ? [30, 18, 44, 255] : [44, 28, 64, 255];
  if ((x + y === 6 || x + y === 7) && x > 1 && y > 1) return [120, 90, 170, 150];
  return [26, 16, 40, 110];
});

// ---------- Pflanzen ----------
// Feuerlilie: Blüten orangerot, Stiel bleibt grün.
recolor('vanilla:block/lily_of_the_valley.png', 'block/fire_lily.png', ramp(['#8a1a08', '#d0400e', '#f07020', '#ffb040']), isGreen);
recolor('vanilla:block/fern.png', 'block/steam_fern.png', ramp(['#1a3a1a', '#2a5a26', '#3e7a32', '#5a9a3e', '#80b850']));

// ---------- Glutfackel: Stiel wie die Fackel, Flamme kräftiger und röter ----------
{
  const img = readPng(src('vanilla:block/torch.png')), d = img.data;
  for (let i = 0; i < d.length; i += 4) {
    if (!d[i + 3] || isBrown(d[i], d[i + 1], d[i + 2])) continue;
    const [a, b, c] = ramp(['#a01808', '#e04010', '#ff8020', '#ffd070'])(lumOf(d, i) / 255); d[i] = a; d[i + 1] = b; d[i + 2] = c;
  }
  writePng(path.join(TEX, 'block/ember_torch.png'), img.w, img.h, d);
}
console.log('Vulkan-Texturen geschrieben.');

// ---------- Tiere ----------
// Malt ein Quader-Netz wie CubeListBuilder es erwartet: oben/unten, dann Seiten. pick(face, x, y) liefert die Farbe.
function boxes(dst, w, h, list) {
  const d = Buffer.alloc(w * h * 4);
  const put = (x, y, c) => { if (x < 0 || y < 0 || x >= w || y >= h) return; const o = (y * w + x) * 4, v = hex(c); d[o] = v[0]; d[o + 1] = v[1]; d[o + 2] = v[2]; d[o + 3] = 255; };
  for (const [u, v, bw, bh, bd, pick] of list) {
    const face = (fx, fy, fw, fh, name) => { for (let y = 0; y < fh; y++) for (let x = 0; x < fw; x++) put(fx + x, fy + y, pick(name, x, y, fw, fh)); };
    face(u + bd, v, bw, bd, 'top'); face(u + bd + bw, v, bw, bd, 'bottom');
    face(u, v + bd, bd, bh, 'side'); face(u + bd, v + bd, bw, bh, 'front'); face(u + bd + bw, v + bd, bd, bh, 'side'); face(u + 2 * bd + bw, v + bd, bw, bh, 'back');
  }
  writePng(path.join(TEX, dst), w, h, d);
}
const shade = (cols, seed) => (f, x, y) => cols[Math.floor(N(x, y, seed) * cols.length)];
const PINK = ['#f07a9a', '#f58aa8', '#ea6a8c', '#f698b2'];
boxes('entity/flamingo.png', 64, 32, [
  [0, 0, 6, 5, 9, shade(PINK, 1)], [30, 0, 2, 10, 2, shade(PINK, 2)], [38, 0, 3, 3, 4, (f, x, y) => f === 'front' && y === 1 && (x === 0 || x === 2) ? '#202020' : shade(PINK, 3)(f, x, y)],
  [52, 0, 1, 2, 3, (f, x, y, fw) => (f === 'side' ? x < 1 : f === 'front') ? '#1a1a1a' : '#f4d8d0'],
  [0, 14, 1, 4, 8, (f, x, y, fw, fh) => (f === 'side' && x <= 1) || (f !== 'side' && y >= fh - 1) ? '#1a1a1a' : shade(['#e85a80', '#f07a9a', '#d84a70'], 4)(f, x, y)],
  [20, 14, 1, 14, 1, (f, x, y) => y === 13 ? '#8a2a3a' : '#c8506a'], [40, 14, 4, 1, 3, shade(['#d84a70', '#1a1a1a'], 5)],
]);
const SCALE = ['#2a2624', '#33302c', '#3e3934', '#26221f'];
const scales = seed => (f, x, y) => N(x, y, seed + 9) < 0.08 ? (N(x, y, seed) < 0.5 ? '#e0601a' : '#f0902a') : f === 'bottom' ? '#6a5a48' : shade(SCALE, seed)(f, x, y);
boxes('entity/monitor_lizard.png', 64, 32, [
  [0, 0, 6, 4, 12, scales(11)], [36, 0, 4, 3, 5, (f, x, y) => f === 'side' && y === 0 && x === 1 ? '#f0c020' : f === 'front' && y === 2 ? '#1a1614' : scales(12)(f, x, y)],
  [0, 16, 2, 2, 12, scales(13)], [30, 16, 2, 3, 2, (f, x, y, fw, fh) => y === fh - 1 ? '#a89070' : scales(14)(f, x, y)],
]);
// Lavakrebs: Einsiedlerkrebs-Netz, umgefärbt: dunkler Basaltpanzer mit Glutadern, Körper glühend rot.
recolor('entity/hermit_crab.png', 'entity/lava_crab.png', ramp(['#1a1210', '#3a1a12', '#8a2410', '#d8501a', '#ffb040']));

// ---------- Essen und Spawn-Eier ----------
// Essen (Flamingo, Waran, Lavakrebs-Schere) zeichnet tools/food-sprites.js.
const toHex = c => '#' + c.map(v => v.toString(16).padStart(2, '0')).join('');
function egg(file, base, spot, seed) {
  const b = ramp([base[0], base[1]]), sp = ramp([spot[0], spot[1]]);
  draw('item/' + file + '.png', (x, y) => {
    const dx = (x - 7.5) / 5.6, dy = (y - 8.6) / 6.9 + (y < 8 ? (8 - y) * 0.012 : 0);
    const r = dx * dx + dy * dy * (y < 8 ? 1.25 : 1);
    if (r > 1) return null;
    if (r > 0.78) return toHex(b(0.05));
    if (N(x, y, seed) > 0.72) return toHex(sp(1 - r));
    return toHex(b(0.35 + (1 - r) * 0.55 - (x > 8 ? 0.15 : 0)));
  });
}
egg('flamingo_spawn_egg', ['#c84a70', '#f698b2'], ['#1a1a1a', '#3a3a3a'], 81);
egg('lava_crab_spawn_egg', ['#1a1210', '#3a2a24'], ['#d8501a', '#ffb040'], 82);
egg('monitor_lizard_spawn_egg', ['#26221f', '#4a4440'], ['#e0601a', '#f0c020'], 83);
console.log('Vulkan-Tiere gemalt.');

// ---------- Kraterfürst und Magmahammer ----------
// Der Körper in crater_lord.png ist fertig gemalt und bleibt stehen, hier kommt nur der Magmahammer dazu.
const BASE = ['#1c1310', '#2a1c18', '#3a2a24', '#54403a'];
// Basalt mit Lichtkante oben, Schattenkante unten und einem Glutspalt in der Mitte.
const hammerHead = (f, x, y, fw, fh) => {
  if (f === 'top') return y === 0 ? '#6e5850' : BASE[3];
  if (f === 'bottom') return BASE[0];
  if (y >= 3 && y <= 4 && x > 0 && x < fw - 1) return (x + y) % 5 === 0 ? '#d8501a' : y === 3 ? '#ffb040' : '#f07a20';
  return y === 0 ? BASE[3] : y === 2 || y === 5 ? BASE[0] : y === fh - 1 ? BASE[0] : BASE[2];
};
const hammerFace = (f, x, y, fw, fh) => f === 'top' ? '#6e5850' : f === 'bottom' ? BASE[0] : x === 0 || y === 0 ? BASE[3] : x === fw - 1 || y === fh - 1 ? BASE[0] : BASE[2];
// Stiel aus verkohltem Holz, unten mit Leder umwickelt.
const hammerGrip = (f, x, y) => f === 'top' || f === 'bottom' ? '#2a1c18' : y >= 18 ? (y % 3 === 2 ? '#1c1310' : '#3a2a24') : x === 0 ? '#844c28' : x === 2 ? '#4a2614' : '#6a3a1e';
{
  const file = path.join(TEX, 'entity', 'crater_lord.png'), { w, h, data } = readPng(file);
  const put = (x, y, c) => { const o = (y * w + x) * 4; if (c) data.set([...hex(c), 255], o); else data.fill(0, o, o + 4); };
  for (let y = 12; y < h; y++) for (let x = 80; x < w; x++) put(x, y, null);
  for (let y = 28; y < h; y++) for (let x = 40; x < 80; x++) put(x, y, null);
  for (const [u, v, bw, bh, bd, paint] of [[92, 12, 3, 30, 3, hammerGrip], [40, 28, 12, 8, 8, hammerHead], [40, 45, 2, 9, 9, hammerFace]])
    for (const [f, fx, fy, fw, fh] of [['top', u + bd, v, bw, bd], ['bottom', u + bd + bw, v, bw, bd], ['right', u, v + bd, bd, bh], ['front', u + bd, v + bd, bw, bh], ['left', u + bd + bw, v + bd, bd, bh], ['back', u + 2 * bd + bw, v + bd, bw, bh]])
      for (let y = 0; y < fh; y++) for (let x = 0; x < fw; x++) put(fx + x, fy + y, paint(f, x, y, fw, fh));
  writePng(file, w, h, data);
}
draw('entity/crater_lord_eyes.png', (x, y) => y === 11 && (x === 50 || x === 53) ? '#ffd060' : null, 128, 64);
egg('crater_lord_spawn_egg', ['#1a1210', '#463430'], ['#d8501a', '#ffd060'], 84);
// Hammer schräg im Bild wie jedes Werkzeug: Stiel von unten links nach oben rechts, der Kopf sitzt quer am oberen Ende.
draw('item/magma_hammer.png', (x, y) => {
  const along = x - y - 6, across = x + y - 15; // vom Mittelpunkt des Kopfes: zur Spitze hin, quer zum Stiel
  if (Math.abs(across) <= 7 && Math.abs(along) <= 4 && Math.abs(across) + Math.abs(along) < 11) {
    if (Math.abs(across) >= 6 || Math.abs(along) === 4) return across < 0 && along < 4 ? '#2a1c18' : '#140c0a';
    if (Math.abs(along) <= 1) return Math.abs(across) > 4 ? '#3a2a24' : across < -1 ? '#ffd060' : across < 2 ? '#ffb040' : '#f06018';
    return across < -2 ? '#6e5850' : across < 3 ? '#4e3e38' : '#33241f';
  }
  if (x - y < 3 && x >= 1 && y <= 14 && Math.abs(across) <= 1) return x < 4 ? (across < 0 ? '#3a2a24' : '#1c1310') : across < 0 ? '#a05e34' : across === 0 ? '#844c28' : '#4a2614';
  return null;
});
console.log('Kraterfürst gemalt.');

// ---------- Riesenpilzwald ----------
// Leuchtpilz-Hut: der rote Pilzhut umgefärbt in leuchtendes Türkis, die weißen Flecken werden hellgelb.
recolor('vanilla:block/red_mushroom_block.png', 'block/glowcap_block.png', ramp(['#0e3a4a', '#16708a', '#2ab4c8', '#7ff0e8', '#f0ffb0']));
recolor('vanilla:block/red_mushroom.png', 'block/glowshroom.png', ramp(['#0a2a34', '#1a6a7a', '#38c8d8', '#a0fff0', '#f8ffd0']));
console.log('Riesenpilzwald gemalt.');

// ---------- Urzeittal ----------
draw('block/tar.png', (x, y) => {
  const n = N(x, y, 101), m = N(x >> 2, y >> 2, 102);
  if (n > 0.97) return '#6a6a78'; // Glanzpunkte
  return m > 0.6 ? (n > 0.5 ? '#16141a' : '#1e1c24') : (n > 0.5 ? '#0c0b0e' : '#141218');
});
recolor('vanilla:block/jungle_leaves.png', 'block/fern_frond.png', ramp(['#123a12', '#1e5a1a', '#2e7a22', '#4a9a2e', '#7ab83a']));
{
  const img = readPng(src('vanilla:block/terracotta.png')), d = img.data;
  draw('block/amber_ore.png', (x, y) => {
    const o = (y * 16 + x) * 4;
    if (N(x >> 1, y >> 1, 121) < 0.2 && N(x, y, 122) < 0.85) return N(x, y, 123) > 0.5 ? '#ffb030' : '#d87a10';
    return [d[o], d[o + 1], d[o + 2]];
  });
}
console.log('Urzeittal gemalt.');
