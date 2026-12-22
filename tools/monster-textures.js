// Färbt die Vanilla-Monster für die Moor- und Küsten-Varianten um und malt ihre Spawn-Eier.
// Aufruf: node tools/monster-textures.js [pfad/zum/vanilla-ordner]
const fs = require('fs');
const path = require('path');
const zlib = require('zlib');

const TEX = path.join(__dirname, '..', 'src', 'main', 'resources', 'assets', 'lostchapters', 'textures');
const VANILLA = path.join(process.argv[2] || path.join(__dirname, '..', '..', 'vanilla'), 'assets', 'minecraft', 'textures', 'entity');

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
  const b = fs.readFileSync(file); let p = 8, w, h, ct, bd, idat = [], plte = null, trns = null;
  while (p < b.length) {
    const len = b.readUInt32BE(p), type = b.toString('ascii', p + 4, p + 8), d = b.subarray(p + 8, p + 8 + len);
    if (type === 'IHDR') { w = d.readUInt32BE(0); h = d.readUInt32BE(4); ct = d[9]; bd = d[8]; if (bd !== 8 && ct !== 3) throw new Error('nur 8 Bit: ' + file); }
    else if (type === 'PLTE') plte = d; else if (type === 'tRNS') trns = d; else if (type === 'IDAT') idat.push(d);
    p += 12 + len;
  }
  const bpp = { 6: 4, 2: 3, 3: 1, 0: 1, 4: 2 }[ct];
  const raw = zlib.inflateSync(Buffer.concat(idat)), stride = Math.ceil(w * bpp * bd / 8), out = Buffer.alloc(w * h * 4), prev = Buffer.alloc(stride), cur = Buffer.alloc(stride);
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
      else if (ct === 3) { const i = bd === 8 ? cur[s] : (cur[(x * bd) >> 3] >> (8 - bd - ((x * bd) & 7))) & ((1 << bd) - 1); out[o] = plte[i * 3]; out[o + 1] = plte[i * 3 + 1]; out[o + 2] = plte[i * 3 + 2]; out[o + 3] = trns && i < trns.length ? trns[i] : 255; }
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
const toHex = c => '#' + c.map(v => v.toString(16).padStart(2, '0')).join('');
const N = (x, y, s) => { let h = (x * 374761393 + y * 668265263 + s * 2246822519) >>> 0; h = Math.imul(h ^ (h >>> 13), 1274126177) >>> 0; return ((h ^ (h >>> 16)) >>> 0) / 4294967296; };
const seedOf = s => [...s].reduce((a, c) => a + c.charCodeAt(0), 0);
const lum = c => (0.3 * c[0] + 0.59 * c[1] + 0.11 * c[2]) / 255;
function hue([r, g, b]) {
  const mx = Math.max(r, g, b), mn = Math.min(r, g, b), d = mx - mn;
  if (d < 12) return -1;
  const h = mx === r ? ((g - b) / d) % 6 : mx === g ? (b - r) / d + 2 : (r - g) / d + 4;
  return (h * 60 + 360) % 360;
}

// Vanilla-Textur umfärben: Helligkeit -> Farbskala, je nach Bereich (pick) eine andere Skala.
// extra(x, y, rgb) darf einzelne Pixel überschreiben (Seepocken, Moos, Salzkristalle).
function monster(src, dst, pick, extra) {
  const img = readPng(path.join(VANILLA, src)), d = Buffer.from(img.data), s = seedOf(dst);
  for (let y = 0; y < img.h; y++) for (let x = 0; x < img.w; x++) {
    const o = (y * img.w + x) * 4;
    if (!d[o + 3]) continue;
    const c = [d[o], d[o + 1], d[o + 2]], r = pick(c);
    if (!r) continue;
    let out = r(lum(c) * 1.15);
    if (extra) { const e = extra(x, y, c, N(x, y, s)); if (e) out = hex(e); }
    d[o] = out[0]; d[o + 1] = out[1]; d[o + 2] = out[2];
  }
  writePng(path.join(TEX, 'entity', dst + '.png'), img.w, img.h, d);
}
const keepRed = r => c => (c[0] > c[1] + 60 && c[0] > c[2] + 60 ? null : r); // Spinnenaugen bleiben rot

// Moor.
const PEAT = ramp(['#1e140c', '#3d2a1a', '#6a4c30', '#94744e', '#b89a70']);
monster('skeleton/skeleton.png', 'peat_skeleton', () => PEAT, (x, y, c, n) => (n > 0.93 && lum(c) > 0.35 ? (n > 0.97 ? '#7d9a3a' : '#4f6a24') : null));
const MARSH = ramp(['#14160a', '#3a3e1a', '#5e6426', '#8a8a3a', '#b4a95a']);
monster('creeper/creeper.png', 'marsh_gas_creeper', () => MARSH, (x, y, c, n) => (n > 0.95 && lum(c) > 0.3 ? '#d6cf86' : null));
const RAFT = ramp(['#120c06', '#2a1c10', '#463020', '#644a32', '#866648']);
monster('spider/spider.png', 'raft_spider', keepRed(RAFT), (x, y, c, n) => (n > 0.9 && lum(c) > 0.25 && !(c[0] > c[1] + 60) ? '#d8c89a' : null));
// Küste.
const SALT = ramp(['#4a525a', '#9aa6b0', '#d6dee4', '#eef4f8', '#ffffff']);
monster('skeleton/skeleton.png', 'salt_skeleton', () => SALT, (x, y, c, n) => (n > 0.9 && lum(c) > 0.3 ? (n > 0.96 ? '#bfe2f2' : '#f8fcff') : null));
const KELP = ramp(['#081a14', '#16382a', '#2a5a3c', '#3f7a48', '#6a9a52']);
monster('creeper/creeper.png', 'kelp_creeper', () => KELP, (x, y, c, n) => (lum(c) > 0.3 && (x % 4 === 1 ? n > 0.45 : n > 0.96) ? '#6b5a24' : null));
const CHALK = ramp(['#5e5e5a', '#a2a29a', '#d0d0c8', '#e8e8e2', '#fafaf6']);
monster('spider/spider.png', 'cliff_spider', keepRed(CHALK), (x, y, c, n) => (n > 0.94 && lum(c) > 0.25 && !(c[0] > c[1] + 60) ? '#3a3a38' : null));
// Seepockenleiche: Haut, Hemd und Hose bekommen je eine eigene Skala, dazu Seepocken.
const SKIN = ramp(['#1e2a24', '#3e5246', '#647a6a', '#8ea090', '#b4c2b0']);
const SHIRT = ramp(['#121c28', '#243a52', '#3e5c78', '#6a88a2']);
const PANTS = ramp(['#1e170e', '#3a2e1c', '#5c4a30', '#806a48']);
monster('zombie/zombie.png', 'barnacle_zombie', c => { const h = hue(c); return h < 0 || h < 150 ? SKIN : h < 215 ? SHIRT : PANTS; },
  (x, y, c, n) => (n > 0.92 && lum(c) > 0.2 ? (n > 0.975 ? '#7a7466' : '#ddd6c6') : null));

// ---------- Spawn-Eier (wie die Küsten-Eier) ----------
function draw(dst, fn, w = 16, h = 16) {
  const d = Buffer.alloc(w * h * 4);
  for (let y = 0; y < h; y++) for (let x = 0; x < w; x++) { const c = hex(fn(x, y)); if (c) { const o = (y * w + x) * 4; d[o] = c[0]; d[o + 1] = c[1]; d[o + 2] = c[2]; d[o + 3] = 255; } }
  writePng(path.join(TEX, dst), w, h, d);
}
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
egg('peat_skeleton_spawn_egg', ['#2a1c10', '#94744e'], ['#4f6a24', '#7d9a3a']);
egg('marsh_gas_creeper_spawn_egg', ['#2a2e12', '#8a8a3a'], ['#b4a95a', '#e6dc90']);
egg('raft_spider_spawn_egg', ['#1a120a', '#5a4430'], ['#d8c89a', '#c0302a']);
egg('salt_skeleton_spawn_egg', ['#8a96a0', '#eef4f8'], ['#bfe2f2', '#ffffff']);
egg('kelp_creeper_spawn_egg', ['#0c2418', '#3f7a48'], ['#6b5a24', '#8a7a34']);
egg('cliff_spider_spawn_egg', ['#a2a29a', '#f4f4ee'], ['#3a3a38', '#c0302a']);
egg('barnacle_zombie_spawn_egg', ['#2a3a32', '#7a907e'], ['#ddd6c6', '#3e5c78']);
// Effekt-Symbol „Eingesponnen“: Spinnennetz über hellem Grund, 18x18.
draw('mob_effect/webbed.png', (x, y) => {
  const dx = x - 8.5, dy = y - 8.5, r = Math.hypot(dx, dy), a = Math.atan2(dy, dx);
  if (r > 8.6) return null;
  const spoke = Math.abs(Math.sin(a * 4)) < 0.22, ring = [3, 5.5, 8].some(k => Math.abs(r - k) < 0.55);
  return spoke || ring ? (r > 7.6 ? '#8a7a58' : '#f4ecd6') : null;
}, 18, 18);
console.log('Monster-Texturen geschrieben.');

// ---------- Vulkaninseln: verbrannte Monster ----------
const CHAR = ramp(['#0e0a08', '#1e1612', '#2e241e', '#463a30', '#5e5044']);
const glow = n => (n > 0.985 ? '#ffd060' : n > 0.955 ? '#f07020' : null);
monster('zombie/zombie.png', 'charred_zombie', () => CHAR, (x, y, c, n) => (lum(c) > 0.2 ? glow(n) : null));
const SLAG = ramp(['#1a0a04', '#4a1c0a', '#8a3a12', '#d8641c', '#ffb050']);
monster('skeleton/skeleton.png', 'ember_skeleton', () => SLAG, (x, y, c, n) => (n > 0.93 && lum(c) > 0.3 ? '#2a1a12' : null));
const MAGMA = ramp(['#140806', '#2e120a', '#4a1e10', '#6a2c16', '#8a3a1e']);
monster('creeper/creeper.png', 'magma_creeper', () => MAGMA, (x, y, c, n) => (lum(c) > 0.25 && (x % 5 === 2 ? n > 0.5 : n > 0.95) ? (n > 0.8 ? '#ffb040' : '#f05a18') : null));
const LAVA = ramp(['#100604', '#2a0e08', '#4a1a0e', '#6a2414', '#8a3018']);
monster('spider/spider.png', 'lava_spider', keepRed(LAVA), (x, y, c, n) => (n > 0.9 && lum(c) > 0.2 && !(c[0] > c[1] + 60) ? '#f07020' : null));
egg('charred_zombie_spawn_egg', ['#0e0a08', '#463a30'], ['#f07020', '#ffd060']);
egg('ember_skeleton_spawn_egg', ['#4a1c0a', '#d8641c'], ['#2a1a12', '#ffb050']);
egg('magma_creeper_spawn_egg', ['#2e120a', '#6a2c16'], ['#f05a18', '#ffb040']);
egg('lava_spider_spawn_egg', ['#2a0e08', '#6a2414'], ['#f07020', '#c0302a']);

// ---------- Rittergruft: Gruftritter, alte Knochen mit Seelenlicht in den Augen ----------
const CRYPT = ramp(['#16181e', '#2c3038', '#4a505a', '#7a808a', '#a8acb2']);
monster('skeleton/skeleton.png', 'crypt_knight', () => CRYPT, (x, y, c) => (x >= 8 && x < 16 && y >= 11 && y <= 13 && lum(c) < 0.3 ? (y === 12 ? '#9cf4ff' : '#2ab8c8') : null));
egg('crypt_knight_spawn_egg', ['#1e2026', '#6c707a'], ['#2ab8c8', '#9cf4ff']);
