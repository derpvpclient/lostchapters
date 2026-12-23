// Zeichnet die Texturen für Kapitel 2 (Die Küste).
// Aufruf: node tools/coast-textures.js [pfad/zur/update-seite.html]
// Holzsets entstehen aus den Erlen-Texturen, umgefärbt auf eine neue Farbskala (gleicher Stil wie Kapitel 1).
// Steine, Böden und Pflanzen kommen aus den Pixel-Zeichnungen der Update-Seite.
const fs = require('fs');
const path = require('path');
const zlib = require('zlib');
const vm = require('vm');

const TEX = path.join(__dirname, '..', 'src', 'main', 'resources', 'assets', 'lostchapters', 'textures');
const PAGE = process.argv[2] || path.join(__dirname, '..', '..', 'update2-gezeiten', 'index.html');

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
  const b = fs.readFileSync(file); let p = 8, w, h, ct, idat = [], plte = null, trns = null;
  while (p < b.length) {
    const len = b.readUInt32BE(p), type = b.toString('ascii', p + 4, p + 8), d = b.subarray(p + 8, p + 8 + len);
    if (type === 'IHDR') { w = d.readUInt32BE(0); h = d.readUInt32BE(4); ct = d[9]; if (d[8] !== 8) throw new Error('nur 8 Bit: ' + file); }
    else if (type === 'PLTE') plte = d; else if (type === 'tRNS') trns = d; else if (type === 'IDAT') idat.push(d);
    p += 12 + len;
  }
  const bpp = { 6: 4, 2: 3, 3: 1, 0: 1, 4: 2 }[ct];
  const raw = zlib.inflateSync(Buffer.concat(idat)), stride = w * bpp, out = Buffer.alloc(w * h * 4), prev = Buffer.alloc(stride), cur = Buffer.alloc(stride);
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
      if (ct === 6) cur.copy(out, o, s, s + 4);
      else if (ct === 2) { out[o] = cur[s]; out[o + 1] = cur[s + 1]; out[o + 2] = cur[s + 2]; out[o + 3] = 255; }
      else if (ct === 3) { const i = cur[s]; out[o] = plte[i * 3]; out[o + 1] = plte[i * 3 + 1]; out[o + 2] = plte[i * 3 + 2]; out[o + 3] = trns && i < trns.length ? trns[i] : 255; }
      else if (ct === 0) { out[o] = out[o + 1] = out[o + 2] = cur[s]; out[o + 3] = 255; }
      else if (ct === 4) { out[o] = out[o + 1] = out[o + 2] = cur[s]; out[o + 3] = cur[s + 1]; }
    }
    cur.copy(prev);
  }
  return { w, h, data: out };
}
const hex = c => { if (!c) return null; const m = c.replace('#', ''); const s = m.length === 3 ? m.split('').map(x => x + x).join('') : m; return [parseInt(s.slice(0, 2), 16), parseInt(s.slice(2, 4), 16), parseInt(s.slice(4, 6), 16)]; };

// ---------- Umfärben: Helligkeit -> Farbskala ----------
function ramp(stops) { const c = stops.map(hex); return t => { const f = Math.max(0, Math.min(1, t)) * (c.length - 1), i = Math.min(c.length - 2, Math.floor(f)), k = f - i; return c[i].map((v, j) => Math.round(v + (c[i + 1][j] - v) * k)); }; }
function recolor(src, dst, r, keepGreen) {
  const img = readPng(path.join(TEX, src));
  const d = Buffer.from(img.data);
  let lo = 255, hi = 0;
  for (let i = 0; i < d.length; i += 4) if (d[i + 3]) { const l = 0.3 * d[i] + 0.59 * d[i + 1] + 0.11 * d[i + 2]; lo = Math.min(lo, l); hi = Math.max(hi, l); }
  for (let i = 0; i < d.length; i += 4) {
    if (!d[i + 3]) continue;
    if (keepGreen && d[i + 1] > d[i] + 12 && d[i + 1] > d[i + 2]) continue; // Blätter am Setzling behalten ihr Grün
    const l = (0.3 * d[i] + 0.59 * d[i + 1] + 0.11 * d[i + 2] - lo) / Math.max(1, hi - lo);
    const [a, b, c] = r(l); d[i] = a; d[i + 1] = b; d[i + 2] = c;
  }
  writePng(path.join(TEX, dst), img.w, img.h, d);
}

// Treibholz: vom Meer ausgeblichenes Silbergrau. Tamariske: rosa-braunes Holz.
const WOODS = {
  driftwood: { bark: ramp(['#3a3934', '#5c5a52', '#7f7b70', '#a29d90', '#c4bfb2']), inner: ramp(['#5e5a50', '#8a857a', '#aea89a', '#cfc9ba', '#e6e1d4']) },
  tamarisk: { bark: ramp(['#3a2224', '#5a3638', '#764a48', '#8e605a', '#a87a70']), inner: ramp(['#6a3e3c', '#94585a', '#b5737a', '#cf929a', '#e8b6bc']) },
};
const WOOD_FILES = [
  ['block/alder_log.png', 'block/%_log.png', 'bark'], ['block/alder_log_top.png', 'block/%_log_top.png', 'inner'],
  ['block/stripped_alder_log.png', 'block/stripped_%_log.png', 'inner'], ['block/stripped_alder_log_top.png', 'block/stripped_%_log_top.png', 'inner'],
  ['block/alder_planks.png', 'block/%_planks.png', 'inner'], ['block/alder_door_bottom.png', 'block/%_door_bottom.png', 'inner'],
  ['block/alder_door_top.png', 'block/%_door_top.png', 'inner'], ['block/alder_trapdoor.png', 'block/%_trapdoor.png', 'inner'],
  ['block/alder_sign.png', 'block/%_sign.png', 'inner'], ['block/alder_hanging_sign.png', 'block/%_hanging_sign.png', 'inner'],
  ['gui/signs/alder.png', 'gui/signs/%.png', 'inner'], ['gui/hanging_signs/alder.png', 'gui/hanging_signs/%.png', 'inner'],
  ['item/alder_door.png', 'item/%_door.png', 'inner'], ['item/alder_sign.png', 'item/%_sign.png', 'inner'], ['item/alder_hanging_sign.png', 'item/%_hanging_sign.png', 'inner'],
];
for (const [name, w] of Object.entries(WOODS)) {
  for (const [src, dst, part] of WOOD_FILES) if (fs.existsSync(path.join(TEX, src))) recolor(src, dst.replace('%', name), w[part]);
}
// Tamariske: Blätter rosa (die Blütenwedel), Setzling mit rosa Spitzen.
recolor('block/alder_leaves.png', 'block/tamarisk_leaves.png', ramp(['#6a3a52', '#a45a80', '#d08aae', '#eab2cc', '#f8d6e6']));
recolor('block/alder_sapling.png', 'block/tamarisk_sapling.png', ramp(['#4a2a2c', '#7a4a4c', '#c07a96', '#e8a8c4']));

// ---------- Zeichnungen der Update-Seite ----------
const html = fs.readFileSync(PAGE, 'utf8');
const start = html.indexOf('const N=('), endTex = html.indexOf('\n};', html.indexOf('const TEXF={', start)) + 3;
const upStart = html.indexOf('const UPDATE={'), upEnd = html.indexOf('\n};', upStart) + 3;
const ctx = { document: { createElement: () => ({ getContext: () => ({}) }) }, Math };
vm.createContext(ctx);
vm.runInContext(html.slice(upStart, upEnd).replace('const UPDATE=', 'var UPDATE=') + '\n' + html.slice(start, endTex).replace('const TEXF=', 'var TEXF=').replace('const N=', 'var N=').replace('const pick=', 'var pick='), ctx);
const { TEXF, UPDATE, N, pick } = ctx;
function draw(dst, fn, w = 16, h = 16) {
  const d = Buffer.alloc(w * h * 4);
  for (let y = 0; y < h; y++) for (let x = 0; x < w; x++) { const c = hex(fn(x, y)); if (c) { const o = (y * w + x) * 4; d[o] = c[0]; d[o + 1] = c[1]; d[o + 2] = c[2]; d[o + 3] = 255; } }
  writePng(path.join(TEX, dst), w, h, d);
}
const seedOf = s => [...s].reduce((a, c) => a + c.charCodeAt(0), 0);
const sprite = n => { const sp = UPDATE.sprites[n], s = seedOf(n); return (x, y) => { const ch = (sp.rows[y] || '')[x]; return !ch || ch === '.' ? null : pick(sp.pal[ch], N(x, y, s)); }; };
const BLOCKS = {
  tidal_mud: 'watt', tidal_mud_side: 'wattSide', chalk: 'chalk', chalk_bricks: 'chalkBr', reed_thatch: 'reet',
};
for (const [file, key] of Object.entries(BLOCKS)) draw('block/' + file + '.png', TEXF[key]);
// Gemeißelte Kreideziegel: Kreide mit eingeritzter Welle.
draw('block/chiseled_chalk_bricks.png', (x, y) => {
  if (x === 0 || y === 0 || x === 15 || y === 15) return '#bdbab0';
  if (x === 1 || y === 1 || x === 14 || y === 14) return '#f6f5ef';
  const wave = Math.round(7.5 + 2.2 * Math.sin((x - 2) / 1.9));
  if (x > 2 && x < 13 && (y === wave || y === wave + 1)) return y === wave ? '#9c9890' : '#b4b0a6';
  return TEXF.chalk(x, y);
});
for (const [file, key] of Object.entries({ samphire: 'queller', sea_lavender: 'flieder', beach_grass: 'hafer' })) draw('block/' + file + '.png', sprite(key));
draw('item/salt.png', sprite('salt'));
// ---------- Tiere: Essen, Daunen, Spawn-Eier ----------
const lum = c => (0.3 * c[0] + 0.59 * c[1] + 0.11 * c[2]) / 255;
const sat = c => (Math.max(...c) - Math.min(...c)) / 255;
const toHex = c => '#' + c.map(v => v.toString(16).padStart(2, '0')).join('');
// Gebraten: alles Farbige wird goldbraun, Knochen und Teller bleiben hell.
const roast = ramp(['#3e1c0c', '#7a3c16', '#b86a2c', '#e2a860']);
const cook = fn => (x, y) => { const c = hex(fn(x, y)); if (!c) return null; return sat(c) < 0.12 && lum(c) > 0.7 ? toHex(c) : toHex(roast(lum(c) * 1.1)); };
draw('item/goose_down.png', sprite('down'));
// Rohes und gebratenes Fleisch: eigene, saubere Bilder.
require('./coast-sprites')(draw, hex, toHex, TEXF);
// Gerichte aus den Zeichnungen der Update-Seite; Salzhering = Hering mit Salzkörnern.
// Spawn-Eier im Stil von Vanilla: Ei mit Grundfarbe und Flecken.
function egg(file, base, spot) {
  const b = ramp([base[0], base[1]]), sp = ramp([spot[0], spot[1]]);
  draw('item/' + file + '.png', (x, y) => {
    const dx = (x - 7.5) / 5.6, dy = (y - 8.6) / 6.9 + (y < 8 ? (8 - y) * 0.012 : 0);
    const r = dx * dx + dy * dy * (y < 8 ? 1.25 : 1);
    if (r > 1) return null;
    if (r > 0.78) return toHex(b(0.05));
    const n = N(x, y, seedOf(file));
    if (n > 0.72) return toHex(sp(1 - r));
    return toHex(b(0.35 + (1 - r) * 0.55 - (x > 8 ? 0.15 : 0)));
  });
}
egg('seal_spawn_egg', ['#4e555b', '#a9b0b6'], ['#2a2e33', '#5d646a']);
egg('oystercatcher_spawn_egg', ['#141414', '#4a4a4a'], ['#e9e6df', '#ff6a3a']);
egg('brent_goose_spawn_egg', ['#2e2a26', '#6e665c'], ['#f2f0ea', '#cfcac0']);

// ---------- Tiere: Körper-Texturen ----------
// Malt Würfel im UV-Schema von Minecraft: oben/unten, dann rechts, vorne, links, hinten.
function entity(file, w, h, boxes) {
  const d = Buffer.alloc(w * h * 4);
  const put = (x, y, col) => { const c = hex(col); if (!c || x < 0 || y < 0 || x >= w || y >= h) return; const o = (y * w + x) * 4; d[o] = c[0]; d[o + 1] = c[1]; d[o + 2] = c[2]; d[o + 3] = 255; };
  for (const [u, v, bw, bh, bd, paint] of boxes) {
    const faces = [['top', u + bd, v, bw, bd], ['bottom', u + bd + bw, v, bw, bd], ['right', u, v + bd, bd, bh], ['front', u + bd, v + bd, bw, bh],
      ['left', u + bd + bw, v + bd, bd, bh], ['back', u + 2 * bd + bw, v + bd, bw, bh]];
    for (const [face, fx, fy, fw, fh] of faces) for (let y = 0; y < fh; y++) for (let x = 0; x < fw; x++)
      put(fx + x, fy + y, paint(face, x, y, fw, fh, N(fx + x, fy + y, seedOf(file))));
  }
  writePng(path.join(TEX, 'entity', file + '.png'), w, h, d);
}
const shade = (c, n, k = 0.12) => toHex(hex(c).map(v => Math.max(0, Math.min(255, Math.round(v * (1 - k / 2 + n * k))))));
// Seehund: grau mit dunklen Tupfen, heller Bauch, schwarze Knopfaugen und Schnauze mit Barthaaren.
const sealFur = (face, x, y, fw, fh, n) => face === 'bottom' ? shade('#c9ccc8', n) : n > 0.86 ? shade('#4f5459', n) : shade('#8b9196', n, 0.18);
entity('seal', 64, 64, [
  [0, 0, 10, 7, 14, sealFur], [0, 21, 8, 5, 7, sealFur],
  [30, 21, 6, 6, 6, (f, x, y, fw, fh, n) => f === 'front' && y === 2 && (x === 1 || x === 4) ? '#111111' : f === 'front' && y === 1 && (x === 1 || x === 4) ? '#2a2a2a' : sealFur(f, x, y, fw, fh, n)],
  [48, 21, 4, 2, 2, (f, x, y, fw, fh, n) => f === 'front' && y === 0 && (x === 1 || x === 2) ? '#1a1a1a' : f === 'front' && y === 1 ? (x % 2 ? '#d8d8d0' : '#9a9ea2') : shade('#a3a8ac', n)],
  [0, 33, 2, 1, 4, (f, x, y, fw, fh, n) => shade('#5d6368', n)], [12, 33, 6, 1, 4, (f, x, y, fw, fh, n) => shade('#5d6368', n)]]);
// Ringelgans: dunkles Graubraun, Kopf und Hals schwarz mit weißem Halsband, weißer Steiß.
const black = (f, x, y, fw, fh, n) => shade('#1c1b1a', n, 0.3);
entity('brent_goose', 64, 32, [
  [0, 0, 6, 5, 9, (f, x, y, fw, fh, n) => f === 'bottom' ? shade('#8d877d', n) : f === 'back' ? '#efede8' : (f === 'left' || f === 'right') && x > fw - 3 && y > 1 ? '#e8e5de' : shade(y > 2 ? '#6e675e' : '#4a443e', n, 0.2)],
  [30, 0, 2, 6, 2, (f, x, y, fw, fh, n) => f !== 'top' && f !== 'bottom' && y === 1 ? (f === 'back' ? '#1c1b1a' : '#f2f0ea') : black(f, x, y, fw, fh, n)],
  [38, 0, 3, 3, 4, (f, x, y, fw, fh, n) => (f === 'left' || f === 'right') && y === 1 && x === 1 ? '#050505' : black(f, x, y, fw, fh, n)],
  [52, 0, 2, 1, 2, (f, x, y, fw, fh, n) => shade('#262422', n)],
  [30, 9, 4, 2, 2, (f, x, y, fw, fh, n) => f === 'bottom' || f === 'back' ? '#f2f0ea' : shade('#2a2724', n)],
  [0, 14, 1, 4, 7, (f, x, y, fw, fh, n) => shade(y === 3 || (f !== 'front' && f !== 'back' && x % 3 === 2 && y > 0) ? '#2e2a26' : '#4e4842', n, 0.2)],
  [16, 14, 1, 3, 1, black], [20, 14, 2, 0, 2, black]]);
// Austernfischer: oben schwarz, unten weiß, roter Schnabel und rotes Auge, rosa Beine, weißes Flügelband.
const pied = (f, x, y, fw, fh, n) => f === 'top' ? shade('#151515', n, 0.3) : f === 'bottom' ? shade('#f4f2ec', n) : y < fh / 2 ? shade('#151515', n, 0.3) : shade('#f4f2ec', n);
entity('oystercatcher', 64, 32, [
  [0, 0, 4, 4, 7, pied],
  [22, 0, 3, 3, 3, (f, x, y, fw, fh, n) => (f === 'left' || f === 'right') && y === 1 && x === 1 ? '#e2231a' : shade('#151515', n, 0.3)],
  [34, 0, 1, 1, 4, (f, x, y, fw, fh, n) => shade('#f0521e', n, 0.15)],
  [44, 0, 3, 1, 3, (f, x, y, fw, fh, n) => f === 'bottom' ? '#f4f2ec' : shade('#151515', n, 0.3)],
  [0, 11, 1, 3, 6, (f, x, y, fw, fh, n) => y === 1 && f !== 'top' && f !== 'bottom' ? '#f4f2ec' : shade('#151515', n, 0.3)],
  [14, 11, 1, 5, 1, (f, x, y, fw, fh, n) => shade('#e7959a', n)]]);
// ---------- Schritt 5: Möwe, Einsiedlerkrebs, Laternenmann ----------
draw('item/seashell.png', sprite('shell'));
const feather = sprite('feather');
draw('item/gull_feather.png', (x, y) => { const c = hex(feather(x, y)); if (!c) return null; return lum(c) > 0.55 ? toHex(c.map(v => Math.round(v * 0.82))) : toHex(c); });
egg('gull_spawn_egg', ['#8f979e', '#eef0f0'], ['#f2c230', '#3a3a3a']);
egg('hermit_crab_spawn_egg', ['#a8401c', '#f08a4a'], ['#d8c4a0', '#f4e6c8']);
egg('lantern_man_spawn_egg', ['#14221f', '#3e5a4c'], ['#c9ffe4', '#fff6a0']);
// Geisterlaterne: die Vanilla-Laterne in kaltem, blassem Grün.
recolor('../../../../../../../vanilla/assets/minecraft/textures/block/lantern.png', 'block/ghost_lantern.png', ramp(['#0e1a19', '#26403c', '#4f7d74', '#9fe0c8', '#f0fff8']));
recolor('../../../../../../../vanilla/assets/minecraft/textures/item/lantern.png', 'item/ghost_lantern.png', ramp(['#0e1a19', '#26403c', '#4f7d74', '#9fe0c8', '#f0fff8']));
draw('item/samphire.png', sprite('queller'));
fs.copyFileSync(path.join(__dirname, '..', '..', 'vanilla', 'assets', 'minecraft', 'textures', 'block', 'lantern.png.mcmeta'), path.join(TEX, 'block', 'ghost_lantern.png.mcmeta'));
// Möwe: silbergrauer Mantel, weißer Kopf und Bauch, gelber Schnabel mit rotem Fleck, schwarze Flügelspitzen.
const W = '#f3f4f2', GREY = '#a7b0b8';
entity('gull', 64, 32, [
  [0, 0, 4, 4, 7, (f, x, y, fw, fh, n) => f === 'top' ? shade(GREY, n) : f === 'bottom' || f === 'back' || f === 'front' ? shade(W, n, 0.06) : y < 2 ? shade(GREY, n) : shade(W, n, 0.06)],
  [22, 0, 3, 3, 3, (f, x, y, fw, fh, n) => (f === 'left' || f === 'right') && y === 1 && x === 1 ? '#1a1a1a' : shade(W, n, 0.05)],
  [34, 0, 1, 1, 2, (f, x, y, fw, fh, n) => f === 'front' || (f !== 'top' && f !== 'bottom' && x === 0 && f === 'right') ? '#d8331f' : '#f2c230'],
  [44, 0, 3, 1, 3, (f, x, y, fw, fh, n) => shade(W, n, 0.06)],
  [0, 11, 1, 3, 8, (f, x, y, fw, fh, n) => { const z = f === 'top' || f === 'bottom' ? y : f === 'right' ? fw - 1 - x : x;
    return z >= 6 ? (z === 7 && y === 1 && f !== 'top' ? '#f3f4f2' : '#1c1c1c') : f === 'bottom' ? shade(W, n) : shade(GREY, n); }],
  [18, 11, 1, 3, 1, () => '#e5b48a']]);
// Einsiedlerkrebs: gewundenes Schneckenhaus in Sand und Braun, darunter ein orangeroter Krebs.
const shellCol = (f, x, y, fw, fh, n) => { const band = (x + y * 2 + (f === 'top' ? 3 : 0)) % 5; return band === 0 ? shade('#7a4a2a', n) : band === 1 ? shade('#b98a5a', n) : shade('#e6d2ae', n, 0.15); };
const crab = (f, x, y, fw, fh, n) => f === 'bottom' ? shade('#f0b088', n) : shade(n > 0.8 ? '#c8502a' : '#e0643a', n);
entity('hermit_crab', 64, 32, [
  [0, 0, 6, 5, 6, shellCol], [24, 0, 3, 3, 3, (f, x, y, fw, fh, n) => shade('#efe2c6', n)],
  [0, 11, 4, 2, 3, crab],
  [14, 11, 1, 2, 1, (f, x, y, fw, fh, n) => f === 'top' || y === 0 ? '#101010' : '#e0643a'],
  [18, 11, 2, 2, 3, (f, x, y, fw, fh, n) => f === 'front' ? '#f2a07a' : crab(f, x, y, fw, fh, n)], [28, 11, 1, 1, 2, crab],
  [0, 17, 3, 1, 1, (f, x, y, fw, fh, n) => x % 2 ? '#f0a070' : '#d0582e']]);
// Laternenmann: Treibholz-Gestell, triefend von Tang, darüber eine schwarze Kapuze mit leerem Gesicht.
const drift = (n) => shade(n > 0.7 ? '#4a4238' : '#6a6052', n, 0.25);
const kelp = (x, y, n) => shade((x * 7 + Math.floor(y / 3)) % 3 === 0 ? '#2e4a1e' : '#3f6326', n, 0.3);
const wet = (f, x, y, fw, fh, n) => (x * 5 + 3) % 4 < (y > fh * 0.4 ? 2 : 1) ? kelp(x, y, n) : drift(n);
entity('lantern_man', 64, 64, [
  [0, 0, 6, 12, 4, wet],
  [20, 0, 6, 6, 6, (f, x, y, fw, fh, n) => f === 'front' ? (y >= 1 && y <= 4 && x >= 1 && x <= 4 ? (y === 2 && (x === 1 || x === 4) ? '#2a2a26' : '#060606') : kelp(x, y, n)) : kelp(x, y, n)],
  [44, 0, 6, 6, 1, (f, x, y, fw, fh, n) => (x * 3 + 1) % 4 === 0 || y < 6 - ((x * 5) % 4) ? kelp(x, y, n) : null],
  [0, 16, 2, 16, 2, wet], [8, 16, 2, 13, 2, wet],
  [16, 16, 4, 5, 4, (f, x, y, fw, fh, n) => f === 'top' || f === 'bottom' || x === 0 || x === fw - 1 || y === 0 || y === fh - 1 ? shade('#2c2f2e', n) : '#cfe8a0'],
  [32, 16, 2, 2, 0, (f, x, y) => y === 0 || x === 0 ? '#2c2f2e' : null],
  [40, 16, 6, 8, 0, (f, x, y, fw, fh, n) => y < 8 - ((x * 3 + 2) % 5) ? kelp(x, y, n) : null]]);
// Leuchtschichten: Laternenglas, und für die Zeit ohne Laterne zwei glühende Augen.
entity('lantern_man_lantern', 64, 64, [[16, 16, 4, 5, 4, (f, x, y, fw, fh) => f !== 'top' && f !== 'bottom' && x > 0 && x < fw - 1 && y > 0 && y < fh - 1 ? (y === 2 ? '#ffffe8' : '#d8ffb0') : null]]);
entity('lantern_man_eyes', 64, 64, [[20, 0, 6, 6, 6, (f, x, y) => f === 'front' && y === 2 && (x === 1 || x === 4) ? '#e8fff0' : null]]);
// ---------- Schritt 7: Der Wrackkrebs (id storm_warden) ----------
draw('item/storm_horn.png', sprite('horn'));
egg('storm_warden_spawn_egg', ['#8a3220', '#c65a30'], ['#4a3a2c', '#85705a']);
// Eisenanker: Lichtkante, Schattenkante und einzelne Rostflecken an den Rändern.
const ANCHOR = (f, x, y, fw, fh) => {
  const [along, across, wide] = fw > fh ? [x, y, fh] : [y, x, fw], rust = (along * 3 + across * 5) % 23;
  if ((along % 9 === 4 && across > 0) || (along % 9 === 5 && across > 1)) return rust % 2 ? '#8a4a22' : '#a85a26';
  return f === 'bottom' || across === wide - 1 ? '#3c4046' : across === 0 || f === 'top' ? '#868c94' : '#5c6168';
};
// Seepocken sitzen in kleinen Gruppen: heller Kranz, dunkler Schlund.
const barnacle = (x, y, spots) => { for (const [bx, by] of spots) { const dx = x - bx, dy = y - by; if (dx === 0 && dy === 0) return '#6b6558'; if (Math.abs(dx) + Math.abs(dy) === 1) return dy > 0 || dx > 0 ? '#aaa593' : '#ded9c8'; } return null; };
// Planken: je 3 Pixel hoch mit Lichtkante, Fläche und Fuge, die Stöße sind versetzt. Unten Algen.
const plank = (algae) => (f, x, y, fw, fh) => {
  if (f === 'top' || f === 'bottom') return x === 0 || x === fw - 1 ? '#4a3a2c' : x % 4 === 3 ? '#3a2d22' : (y + (x >> 2) * 7) % 13 === 0 ? '#4a3a2c' : x % 4 === 0 ? '#85705a' : '#6f5c48';
  if (algae && y >= fh - 1 - [2, 1, 2, 3, 1, 0, 1, 3, 2, 1][x % 10]) return y === fh - 1 ? '#34491f' : '#4d6b2c';
  const row = Math.floor(y / 3);
  if (y % 3 === 2) return '#3a2d22';
  if ((x + row * 5) % 12 === 11) return '#3a2d22';
  return y % 3 === 0 ? '#85705a' : (f === 'back' ? '#5e4d3c' : '#6f5c48');
};
const hole = (x, y, cx, cy, rx, ry) => Math.abs(x - cx) / rx + Math.abs(y - cy) / ry <= 1.15;
const hull = plank(false), keel = plank(true);
// Panzer: große rote Fläche, oben hell, unten dunkel, Unterseite blass.
const CRAB = ['#6e2418', '#8f3420', '#b8492a', '#d4683a', '#eb8f58'];
const chitin = (f, x, y, fw, fh) => f === 'bottom' ? '#d9a878' : f === 'top' ? (x === 0 || y === 0 ? CRAB[4] : CRAB[3]) : y === 0 ? CRAB[4] : y >= fh - 1 ? CRAB[0] : y >= fh - Math.ceil(fh / 3) ? CRAB[1] : CRAB[2];
const tipped = (from) => (f, x, y, fw, fh) => f === 'bottom' || y >= from ? (y === from && f !== 'bottom' ? '#c98a5a' : '#f0d8a8') : chitin(f, x, y, fw, fh + 3);
entity('storm_warden', 128, 128, [
  [0, 0, 16, 7, 22, (f, x, y, fw, fh) => {
    // Vorn ist der Bug abgebrochen: zersplitterter Rand, dahinter Dunkel.
    if (f === 'front') return x < 1 || x > 14 || y < 1 + [1, 0, 2, 1, 0, 1, 2, 0][x % 8] ? (y === 0 ? '#85705a' : '#6f5c48') : '#17110d';
    if (f === 'right' && hole(x, y, 9, 3, 4, 3)) return hole(x, y, 9, 3, 3, 2) ? '#17110d' : '#3a2d22';
    if (f === 'left' && hole(x, y, 15, 4, 3, 2)) return hole(x, y, 15, 4, 2, 1) ? '#17110d' : '#3a2d22';
    if (f === 'right' || f === 'left') return barnacle(x, y, f === 'right' ? [[17, 4], [19, 3]] : [[4, 4], [6, 5]]) || hull(f, x, y, fw, fh);
    return hull(f, x, y, fw, fh);
  }],
  [0, 29, 12, 6, 18, (f, x, y, fw, fh) => (f === 'right' || f === 'left') && barnacle(x, y, [[4, 2], [6, 1], [13, 2]]) || keel(f, x, y, fw, fh)],
  [76, 0, 16, 7, 10, (f, x, y, fw, fh) => {
    // Gesicht: Mundwerkzeuge in der Mitte, darüber ein heller Stirnrand.
    if (f === 'front' && y >= 3 && x >= 5 && x <= 10) return x === 7 || x === 8 ? (y === 3 ? '#6e2418' : '#3a120e') : y === 6 ? '#c98a5a' : '#f0d8a8';
    if (f === 'top') return (y === 3 || y === 6) && x > 2 && x < 13 ? CRAB[1] : chitin(f, x, y, fw, fh);
    return chitin(f, x, y, fw, fh);
  }],
  [76, 17, 16, 6, 7, (f, x, y, fw, fh) => f === 'back' && y >= 1 && y <= 3 && (x >= 3 && x <= 5 || x >= 10 && x <= 12) ? (y === 1 ? '#3a2d22' : '#17110d') : f !== 'top' && f !== 'bottom' && y === 0 ? '#a18a6c' : hull(f, x, y, fw, fh)],
  [60, 30, 7, 7, 7, (f, x, y, fw, fh) => (f === 'front' || f === 'top') ? barnacle(x, y, f === 'front' ? [[2, 2], [4, 3]] : []) || chitin(f, x, y, fw, fh) : chitin(f, x, y, fw, fh)],
  [88, 30, 2, 7, 4, tipped(4)],
  [100, 30, 5, 5, 5, chitin], [120, 30, 1, 5, 3, tipped(3)],
  [0, 53, 4, 9, 4, chitin],
  [16, 53, 9, 3, 3, (f, x, y, fw, fh) => f === 'top' ? CRAB[3] : f === 'bottom' ? CRAB[0] : y === 0 ? CRAB[3] : y === 2 ? CRAB[1] : CRAB[2]],
  [40, 53, 3, 12, 3, (f, x, y, fw, fh) => f === 'top' ? CRAB[3] : f === 'bottom' || y >= 9 ? '#4a1812' : y === 8 ? CRAB[0] : y >= 3 && y <= 4 ? '#eb8f58' : x === 0 ? CRAB[2] : CRAB[1]],
  [52, 53, 2, 5, 2, () => CRAB[3]],
  [60, 53, 4, 4, 4, (f, x, y) => f === 'front' && x >= 1 && x <= 2 && y >= 1 && y <= 2 ? '#a8ffe4' : f === 'top' ? CRAB[4] : y === 0 ? CRAB[2] : '#1c1518'],
  [76, 53, 6, 10, 0, (f, x, y) => x % 2 === 0 && y < [9, 0, 6, 0, 10, 0][x] ? (y % 3 === 2 ? '#34491f' : '#4d6b2c') : x % 2 === 1 && y < [0, 3, 0, 5, 0, 2][x] ? '#3f5a26' : null],
  [0, 68, 2, 24, 2, (f, x, y) => f === 'top' ? '#a18a6c' : y % 8 === 7 ? '#3a2d22' : x === 0 ? '#85705a' : '#5e4d3c'],
  [0, 96, 18, 2, 2, (f, x, y) => f !== 'left' && f !== 'right' && x % 5 === 2 ? '#cfc4a4' : y === 0 ? '#85705a' : '#5e4d3c'],
  // Zerrissenes Segel: Bahnen mit Nähten, unten ausgefranst, zwei Risse.
  [8, 68, 16, 14, 0, (f, x, y) => { const X = f === 'back' ? 15 - x : x;
    if (y > [13, 12, 13, 10, 8, 9, 12, 13, 11, 7, 5, 6, 9, 10, 8, 7][X]) return null;
    if ((X === 5 && y > 3) || (X === 12 && y > 2 && y < 6) || (X === 11 && y === 4)) return null;
    return X % 4 === 3 ? '#a89c7c' : y === 0 ? '#ece4cc' : y === 7 ? '#b8ac8c' : '#d3c8a8'; }],
  [44, 70, 3, 28, 3, ANCHOR], [56, 70, 1, 5, 5, ANCHOR], [56, 80, 3, 3, 3, ANCHOR], [68, 70, 2, 8, 6, ANCHOR], [56, 86, 14, 2, 2, ANCHOR], [56, 92, 3, 14, 3, ANCHOR]]);
entity('storm_warden_eyes', 128, 128, [[60, 53, 4, 4, 4, (f, x, y) => f === 'front' && x >= 1 && x <= 2 && y >= 1 && y <= 2 ? '#a8ffe4' : null]]);
console.log('Küsten-Texturen geschrieben.');

// ---------- Bossleiste des Wrackkrebses ----------
// Liegt im eingebauten Ressourcenpaket „storm_warden_bar“, das der Mod immer lädt. Doppelte Auflösung (2 Pixel je GUI-Pixel).
const PACK_TEX = path.join(__dirname, '..', 'src', 'main', 'resources', 'resourcepacks', 'storm_warden_bar', 'assets', 'lostchapters', 'textures', 'gui', 'sprites', 'boss_bar');
fs.mkdirSync(PACK_TEX, { recursive: true });
for (const old of ['storm_warden_frame', 'storm_warden_background', 'storm_warden_progress', 'storm_warden_progress_flood'])
  for (const ext of ['.png', '.png.mcmeta']) fs.rmSync(path.join(TEX, 'gui', 'sprites', 'boss_bar', old + ext), { force: true });
const drawBar = (file, fn, w, h) => draw(path.relative(TEX, path.join(PACK_TEX, file)), fn, w, h);
const mix = (a, b, t) => toHex(hex(a).map((v, i) => Math.round(v + (hex(b)[i] - v) * Math.max(0, Math.min(1, t)))));
// Den Rahmen (storm_warden_frame.png) zeichnet tools/boss-textures.js zusammen mit den Leisten der anderen Bosse.
// Fortschritt: 182x5 GUI-Pixel (364x10), 8 Bilder. Brandende Welle mit Schaumkrone, Bläschen, im Flut-Modus violett mit Blitzen.
function waveBar(file, deep, mid, crest, bolt) {
  drawBar(file, (x, yy) => {
    const f = Math.floor(yy / 10), y = yy % 10;
    const top = 3 + Math.sin((x + f * 6) / 9) * 1.6 + Math.sin((x - f * 5) / 4.5) * 0.6;
    if (bolt && f % 4 < 2) {
      const bx = (f * 97 + 40) % 330 + 10, zig = bx + (y % 4 < 2 ? y % 4 : 4 - y % 4) * 2 - 2;
      if (Math.abs(x - zig) < 1) return bolt;
      if (Math.abs(x - zig) < 3) return mix(bolt, mid, 0.5);
    }
    if ((x * 13 + y * 7 + f * 31) % 113 === 0 && y > top + 1) return crest;
    if (y < top - 1) return mix(mid, crest, 0.25);
    if (y < top) return crest;
    if (y < top + 1) return mix(crest, mid, 0.6);
    const streak = (x + f * 4 + y * 3) % 23 < 2;
    return streak ? mix(mid, deep, 0.3) : mix(mid, deep, (y - top) / (10 - top));
  }, 364, 80);
  fs.writeFileSync(path.join(PACK_TEX, file + '.mcmeta'), JSON.stringify({ animation: { frametime: 2, width: 364, height: 10 } }, null, 2));
}
waveBar('storm_warden_progress.png', '#0a3a5c', '#1f9cc8', '#f2fbff', null);
waveBar('storm_warden_progress_flood.png', '#23083f', '#7a3ad8', '#ecdcff', '#fff6a0');
// Schaumkrone an der Spitze der Leiste: 5x9 GUI-Pixel (10x18).
drawBar('storm_warden_tip.png', (x, y) => {
  const r = Math.hypot((x - 4.5) / 4.6, (y - 8.5) / 8.6);
  return r > 1 ? null : mix('#ffffff', '#7fd8f0', r * 1.1);
}, 10, 18);
fs.writeFileSync(path.join(PACK_TEX, '..', '..', '..', '..', '..', '..', 'pack.mcmeta'), JSON.stringify({ pack: { description: 'Lost Chapters: Bossleiste des Wrackkrebses', min_format: [104, 0], max_format: [104, 0] } }, null, 2));

// ---------- Sachen aus Treibholz ----------
const driftPlank = (x, y, s) => shade(N(x, y, s) > 0.8 ? '#8f8a80' : '#b4ada0', N(x, y, s + 1), 0.25);
// Reuse: senkrechte Treibholzruten mit Lücken, zwei geflochtene Querbänder.
draw('block/fish_trap_side.png', (x, y) => {
  if (y === 0 || y === 15) return null;
  if (y === 3 || y === 9) return (x + y) % 2 ? '#6a6052' : '#8f8a80';
  return x % 3 === 0 ? driftPlank(x, y, 5) : null;
});
draw('block/fish_trap_top.png', (x, y) => {
  const r = Math.hypot(x - 7.5, y - 7.5);
  if (r < 3) return null;
  return (x % 3 === 0 || y % 3 === 0) ? driftPlank(x, y, 9) : null;
});
draw('block/fish_trap_catch.png', (x, y) => {
  const fish = (cx, cy) => Math.abs(y - cy) <= 1 && x >= cx && x <= cx + 5 || (x === cx + 6 && Math.abs(y - cy) <= 2);
  if (fish(2, 4) || fish(8, 11)) return x % 2 ? '#c8d4d8' : '#8fa4ac';
  if (fish(7, 7)) return '#e0643a';
  return N(x, y, 4) > 0.75 ? '#3f6326' : null;
});
// Strandkorb: geflochtenes Reet, Polster mit blau-weißen Streifen.
draw('block/beach_chair_wicker.png', (x, y) => {
  const up = ((x >> 1) + (y >> 1)) % 2 === 0;
  return shade(up ? '#d8c08a' : '#b49a62', N(x, y, 21), 0.2);
});
draw('block/beach_chair_fabric.png', (x, y) => (x >> 1) % 2 === 0 ? shade('#2f6fa8', N(x, y, 22), 0.1) : shade('#f2f0ea', N(x, y, 23), 0.08));
// ---------- Schritt 9: Wassermobs der Priele ----------
// Kleine Pixelbilder: jede Zeile ein String, '.' ist leer, Buchstaben stehen in der Palette.
const art = (rows, pal) => (x, y) => { const ch = (rows[y] || '')[x]; return !ch || ch === '.' ? null : pal[ch]; };
const FISH = { o: '#3a2a1e', b: '#6b5a3a', g: '#8a7a4e', l: '#b8a46a', y: '#e0cf8a', e: '#111111' };
const EEL_ROWS = ['', '', '', '', '', '...........oo...', '.........oobbo..', '.......oobggbo..', 'oo...oobgglbo...', 'obo.obggllbo....', '.obobgglbbo.....', '..obgglbo.......', '..oglbbo........', '..oybeo.........', '...ooo..........'];
// Eimer mit Tier: Vanilla-Eimer, das Wasser oben bekommt das Tier.
function bucket(file, animal) {
  const img = readPng(path.join(__dirname, '..', '..', 'vanilla', 'assets', 'minecraft', 'textures', 'item', 'water_bucket.png'));
  draw('item/' + file + '.png', (x, y) => { const a = animal(x, y); if (a) return a; const o = (y * 16 + x) * 4; return img.data[o + 3] ? toHex([img.data[o], img.data[o + 1], img.data[o + 2]]) : null; });
}
bucket('fire_jellyfish_bucket', art(['', '', '......ooo.......', '.....orrro......', '.....oyrro......', '......r.r.......'], { o: '#9a2a10', r: '#f06a2a', y: '#ffd08a' }));
bucket('seahorse_bucket', art(['', '', '.......oo.......', '.....ooyo.......', '.......yo.......', '.......yy.......', '........y.......'], { o: '#c86a1a', y: '#f2b23a' }));
egg('fire_jellyfish_spawn_egg', ['#a8301a', '#f4783a'], ['#ffd08a', '#fff2cc']);
egg('tidal_eel_spawn_egg', ['#3a2a1e', '#6b5a3a'], ['#d8c47a', '#efe2a8']);
egg('seahorse_spawn_egg', ['#c86a1a', '#f2b23a'], ['#fff0c0', '#ffffff']);
// Feuerqualle: glühender orangeroter Schirm mit hellen Flecken, Fäden rot.
entity('fire_jellyfish', 64, 32, [
  [0, 0, 8, 4, 8, (f, x, y, fw, fh, n) => f === 'bottom' ? (x === 0 || y === 0 || x === fw - 1 || y === fh - 1 ? shade('#e04a20', n) : shade('#5a1208', n)) : y === fh - 1 ? '#ffb070' : n > 0.82 ? '#ffd08a' : shade(y < 2 || f === 'top' ? '#f4783a' : '#e04a20', n, 0.2)],
  [32, 0, 6, 2, 6, (f, x, y, fw, fh, n) => n > 0.75 ? '#ffd08a' : shade('#ff8a48', n, 0.2)],
  [0, 14, 1, 8, 1, (f, x, y, fw, fh, n) => shade(y % 3 === 0 ? '#ff9a5a' : '#c8301a', n)],
  [8, 14, 2, 6, 2, (f, x, y, fw, fh, n) => shade('#f8a070', n, 0.2)]]);
// Prielaal: oben dunkles Olivbraun, Bauch gelblich, schwarze Augen.
const eel = (f, x, y, fw, fh, n) => f === 'bottom' ? shade('#c8b46a', n) : f === 'top' ? shade('#3a3220', n, 0.25) : y === fh - 1 ? shade('#a8945a', n) : shade('#5a4c30', n, 0.25);
entity('tidal_eel', 64, 32, [
  [0, 0, 3, 3, 4, (f, x, y, fw, fh, n) => (f === 'left' || f === 'right') && y === 0 && x === 1 ? '#0a0a0a' : f === 'front' && y === 2 ? '#2a2218' : eel(f, x, y, fw, fh, n)],
  [20, 0, 1, 3, 5, (f, x, y, fw, fh, n) => shade('#4a3e26', n, 0.3)],
  [0, 8, 3, 3, 6, eel]]);
// Seepferdchen: goldorange mit hellen Ringen, schwarzes Auge.
const horse = (f, x, y, fw, fh, n) => y % 2 === 0 && f !== 'top' && f !== 'bottom' ? shade('#f8c860', n) : shade('#d8801e', n, 0.2);
entity('seahorse', 64, 32, [
  [0, 0, 3, 5, 2, horse],
  [12, 0, 2, 2, 3, (f, x, y, fw, fh, n) => (f === 'left' || f === 'right') && y === 0 && x === 1 ? '#0a0a0a' : shade('#e08a24', n)],
  [24, 0, 1, 1, 2, (f, x, y, fw, fh, n) => shade('#c86a1a', n)],
  [0, 8, 2, 3, 2, horse], [10, 8, 1, 2, 2, horse], [18, 8, 1, 2, 1, (f, x, y, fw, fh, n) => '#ffe8b0']]);
// ---------- Neue Fische: Hering und Scholle ----------
recolor('../../../../../../../vanilla/assets/minecraft/textures/entity/fish/cod.png', 'entity/herring.png', ramp(['#16303e', '#2f6078', '#6f9fb4', '#c8d8e0', '#f4f8fa']));
const plaiceTop = (f, x, y, fw, fh, n) => f === 'bottom' ? shade('#f2efe6', n, 0.08) : (x * 5 + y * 3) % 11 === 0 ? '#f07a28' : shade('#7a6a48', n, 0.25);
entity('plaice', 64, 32, [[0, 0, 7, 1, 9, plaiceTop], [0, 10, 9, 0, 11, (f, x, y, fw, fh, n) => f === 'bottom' ? '#e8e4d8' : x === 0 || x === fw - 1 || y === 0 || y === fh - 1 ? shade('#5a4c32', n) : plaiceTop(f, x, y, fw, fh, n)],
  [32, 0, 5, 0, 3, (f, x, y, fw, fh, n) => shade(f === 'bottom' ? '#e8e4d8' : '#5a4c32', n)]]);
bucket('herring_bucket', art(['', '', '.....oo.........', '....obbooo.o....', '....ossssbob....', '.....oooooo.o...'], { o: '#16303e', b: '#2f6078', s: '#c8d8e0' }));
bucket('plaice_bucket', art(['', '', '......ooo.......', '....obrbbbo.o...', '....obbbrbbob...', '......ooo.......'], { o: '#3a2e1a', b: '#7a6a48', r: '#f07a28' }));
egg('herring_spawn_egg', ['#2f6078', '#9ab8c8'], ['#e8f0f4', '#ffffff']);
egg('plaice_spawn_egg', ['#5a4c32', '#8a7a58'], ['#f07a28', '#ff9a50']);
// ---------- Süßwasserfische: Hecht (grün, gelbe Flecken) und Karpfen (goldbraun) ----------
recolor('../../../../../../../vanilla/assets/minecraft/textures/entity/fish/cod.png', 'entity/pike.png', ramp(['#1a2a14', '#34502a', '#5e7e3c', '#a8b86a', '#e0e4b0']));
recolor('../../../../../../../vanilla/assets/minecraft/textures/entity/fish/cod.png', 'entity/carp.png', ramp(['#3a2a10', '#6e5020', '#a87e34', '#d8b05a', '#f4dc98']));
bucket('pike_bucket', art(['', '', '.....oo.........', '....ogyggo.o....', '....ollllgog....', '.....oooooo.o...'], { o: '#1a2a14', g: '#34502a', y: '#c8c060', l: '#a8b86a' }));
bucket('carp_bucket', art(['', '', '.....ooo........', '....obbbbo.o....', '....ollllbob....', '.....oooooo.o...'], { o: '#3a2a10', b: '#a87e34', l: '#f4dc98' }));
egg('pike_spawn_egg', ['#34502a', '#5e7e3c'], ['#c8c060', '#e0e4b0']);
egg('carp_spawn_egg', ['#a87e34', '#d8b05a'], ['#6e5020', '#3a2a10']);
// ---------- Meer und Fluss: neue Fische, Mantarochen, Hai, Seeteufel ----------
const COD = '../../../../../../../vanilla/assets/minecraft/textures/entity/fish/cod.png';
recolor(COD, 'entity/mackerel.png', ramp(['#0c2a2a', '#1e5a5a', '#3a8a7a', '#b8c8cc', '#eef4f4']));
recolor(COD, 'entity/trout.png', ramp(['#2a3018', '#5a6a3a', '#c86a62', '#c8c49a', '#f0ecd8']));
recolor(COD, 'entity/catfish.png', ramp(['#16120e', '#2e2a24', '#4a443a', '#7a7262', '#b0a890']));
recolor(COD, 'entity/tuna.png', ramp(['#0a1428', '#14244a', '#34508a', '#a8b0b8', '#e8ecf0']));
const sharkSkin = (f, x, y, fw, fh, n) => f === 'bottom' ? shade('#e8e8e4', n, 0.08) : f === 'top' ? shade('#5a6670', n, 0.2) : y >= fh * 0.6 ? shade('#d8dad6', n, 0.08) : shade('#6a7680', n, 0.2);
entity('shark', 64, 64, [
  [0, 0, 6, 6, 14, sharkSkin],
  [0, 20, 5, 5, 6, (f, x, y, fw, fh, n) => (f === 'left' || f === 'right') && y === 1 && x === 1 ? '#080808' : f === 'front' && y === fh - 1 ? '#f4f4f0' : sharkSkin(f, x, y, fw, fh, n)],
  [40, 0, 1, 5, 4, (f, x, y, fw, fh, n) => shade('#56626c', n, 0.2)],
  [24, 20, 6, 1, 3, (f, x, y, fw, fh, n) => shade(f === 'bottom' ? '#c8cac6' : '#5a6670', n, 0.2)],
  [24, 24, 6, 1, 3, (f, x, y, fw, fh, n) => shade(f === 'bottom' ? '#c8cac6' : '#5a6670', n, 0.2)],
  [0, 32, 4, 4, 7, sharkSkin],
  [24, 32, 1, 10, 4, (f, x, y, fw, fh, n) => shade('#56626c', n, 0.2)]]);
const manta = (f, x, y, fw, fh, n) => f === 'bottom' ? shade('#f0f0ea', n, 0.06) : f === 'top' ? (n > 0.9 ? '#e8e8e0' : shade('#1c2028', n, 0.25)) : shade('#2a2e36', n, 0.2);
entity('manta_ray', 64, 32, [[0, 0, 6, 2, 8, manta], [28, 0, 1, 1, 2, manta], [28, 3, 1, 1, 2, manta], [0, 10, 9, 1, 7, manta], [0, 18, 9, 1, 7, manta],
  [36, 0, 1, 1, 9, (f, x, y, fw, fh, n) => shade('#22262e', n, 0.2)]]);
const angler = (f, x, y, fw, fh, n) => n > 0.88 ? shade('#5a4434', n) : shade('#2e221a', n, 0.3);
entity('anglerfish', 64, 32, [
  [0, 0, 6, 6, 7, (f, x, y, fw, fh, n) => (f === 'left' || f === 'right') && y === 1 && x === 1 ? '#e8e0a0' : angler(f, x, y, fw, fh, n)],
  [0, 13, 7, 2, 5, (f, x, y, fw, fh, n) => f === 'top' ? (x % 2 === 0 && (y === 0 || x === 0 || x === fw - 1) ? '#f0ecd8' : '#5a1a14') : angler(f, x, y, fw, fh, n)],
  [26, 0, 1, 5, 1, (f, x, y, fw, fh, n) => shade('#3e2e22', n)],
  [30, 0, 2, 2, 2, (f, x, y, fw, fh, n) => n > 0.5 ? '#f4ffb0' : '#c8f080'],
  [26, 13, 1, 5, 4, (f, x, y, fw, fh, n) => shade('#3a2c20', n, 0.2)]]);
// Leucht-Ebene: nur der Köder, sonst durchsichtig.
{
  const d = Buffer.alloc(64 * 32 * 4);
  for (let y = 0; y < 4; y++) for (let x = 30; x < 38; x++) { const o = (y * 64 + x) * 4; d[o] = 230; d[o + 1] = 255; d[o + 2] = 160; d[o + 3] = 255; }
  writePng(path.join(TEX, 'entity', 'anglerfish_lure.png'), 64, 32, d);
}
// Haisteak: Scheibe mit grauer Haut am Rand.
for (const [file, meat, skin, out] of [['raw_shark', ['#d89a98', '#ecbcb6', '#f6dcd6'], '#6a7680', '#3a2a2a'], ['cooked_shark', ['#8a4a1a', '#b07034', '#d49a58'], '#4a2a12', '#2a1206']])
  draw('item/' + file + '.png', (x, y) => {
    const dx = (x - 7.5) / 6.5, dy = (y - 8) / 5;
    const r = dx * dx + dy * dy;
    if (r > 1) return null;
    if (r > 0.8) return out;
    if (r > 0.6 || (dy < -0.5 && r > 0.4)) return skin;
    return meat[Math.min(2, Math.floor(N(x, y, 77) * 2 + (dx + dy < 0 ? 1 : 0)))];
  });
bucket('mackerel_bucket', art(['', '', '.....oo.........', '....obsbbo.o....', '....ollllbob....', '.....oooooo.o...'], { o: '#0c2a2a', b: '#2e7a72', s: '#16303a', l: '#e0eaec' }));
bucket('trout_bucket', art(['', '', '.....oo.........', '....ogrggo.o....', '....ollllgog....', '.....oooooo.o...'], { o: '#2a3018', g: '#8a9a62', r: '#d86a6a', l: '#dcdcc0' }));
bucket('catfish_bucket', art(['', '', '.....ooo........', '...oobbbbo.o....', '..o.ollllbob....', '.....oooooo.o...'], { o: '#16120e', b: '#4a443a', l: '#8a8274' }));
egg('mackerel_spawn_egg', ['#1e5a5a', '#3a8a7a'], ['#16303a', '#e0eaec']);
egg('trout_spawn_egg', ['#8a9a62', '#b0b88a'], ['#d86a6a', '#2a2a20']);
egg('catfish_spawn_egg', ['#2e2a24', '#4a443a'], ['#8a8274', '#b0a890']);
egg('tuna_spawn_egg', ['#14244a', '#34508a'], ['#e8c020', '#d0d8e0']);
egg('manta_ray_spawn_egg', ['#1c2028', '#2a2e36'], ['#f0f0ea', '#ffffff']);
egg('shark_spawn_egg', ['#5a6670', '#6a7680'], ['#e8e8e4', '#ffffff']);
egg('anglerfish_spawn_egg', ['#2e221a', '#5a4434'], ['#e8ffa0', '#c8f080']);
