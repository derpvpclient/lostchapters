// Zeichnet das unendliche Essen (Tomahawk-Steak, Karottenring) und alles zum Meteorschauer.
// Aufruf: node tools/meteor-textures.js
const fs = require('fs');
const path = require('path');
const zlib = require('zlib');
const TEX = path.join(__dirname, '..', 'src', 'main', 'resources', 'assets', 'lostchapters', 'textures');

const CRC = (() => { const t = []; for (let n = 0; n < 256; n++) { let c = n; for (let k = 0; k < 8; k++) c = c & 1 ? 0xedb88320 ^ (c >>> 1) : c >>> 1; t[n] = c >>> 0; } return t; })();
const crc = buf => { let c = 0xffffffff; for (const b of buf) c = CRC[(c ^ b) & 255] ^ (c >>> 8); return (c ^ 0xffffffff) >>> 0; };
const chunk = (type, data) => { const len = Buffer.alloc(4); len.writeUInt32BE(data.length); const td = Buffer.concat([Buffer.from(type), data]); const c = Buffer.alloc(4); c.writeUInt32BE(crc(td)); return Buffer.concat([len, td, c]); };
/** at(x, y) liefert 'rrggbb' oder 'rrggbbaa' oder null. */
function write(name, w, h, at) {
  const raw = Buffer.alloc((w * 4 + 1) * h);
  for (let y = 0; y < h; y++) for (let x = 0; x < w; x++) {
    const c = at(x, y); if (!c) continue;
    const o = y * (w * 4 + 1) + 1 + x * 4;
    for (let i = 0; i < 4; i++) raw[o + i] = i < 3 || c.length === 8 ? parseInt(c.slice(i * 2, i * 2 + 2), 16) : 255;
  }
  const ihdr = Buffer.alloc(13); ihdr.writeUInt32BE(w, 0); ihdr.writeUInt32BE(h, 4); ihdr[8] = 8; ihdr[9] = 6;
  fs.writeFileSync(path.join(TEX, name + '.png'), Buffer.concat([Buffer.from([137, 80, 78, 71, 13, 10, 26, 10]), chunk('IHDR', ihdr), chunk('IDAT', zlib.deflateSync(raw)), chunk('IEND', Buffer.alloc(0))]));
}
function rows(name, art, pal) {
  if (art.length !== 16 || art.some(r => r.length !== 16)) throw new Error(name + ': nicht 16x16: ' + art.map(r => r.length));
  write(name, 16, 16, (x, y) => art[y][x] === '.' ? null : pal[art[y][x]]);
}

// Tomahawk-Steak: rundes Fleisch mit Fettrand, langer Rippenknochen mit Goldreif.
rows('item/endless_steak', [
  '................',
  '...eeeeee.......',
  '..effffffoo.....',
  '.efflllllmmo....',
  '.eflhlldlmmmo...',
  '.efllldlmmdmo...',
  '.efmldmmmdmmo...',
  '.efmdmmmdmmbo...',
  '.efmmmmdmmbbo...',
  '..efmmdmmbbo....',
  '..oeffmmbbbxx...',
  '...ooobbbbxGgx..',
  '......ooooxgqBk.',
  '...........kBBWk',
  '............kWck',
  '.............kk.'],
{ e: '7a5630', f: 'e6c68c', o: '35160c', b: '64301a', m: '8a4a26', l: 'b06a38', h: 'd8965a', d: '4c2212', x: '6e4408', G: 'fff0a0', g: 'eab838', q: 'b47e18', k: '6a5a42', B: 'e8dcc0', W: 'fbf5e4', c: 'c2b08c' });

// Goldene Karotte, zum Ring gebogen: dick am Grün, die Spitze trifft wieder oben an.
{
  const px = [...Array(16)].map(() => Array(16).fill(null));
  const C = [7.3, 8.8], R = 4.4;
  // Winkel ab dem Grün (oben rechts) im Uhrzeigersinn, 0 bis 1 über 300 Grad.
  for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) {
    const dx = x - C[0], dy = y - C[1], r = Math.hypot(dx, dy);
    let a = (Math.atan2(dy, dx) * 180 / Math.PI + 50 + 360) % 360;
    const t = a / 295; if (t > 1) continue;
    const half = 2.3 - 1.7 * t;
    const off = r - R;
    if (Math.abs(off) > half) continue;
    const lit = (dx * off / r + dy * off / r) / half; // Licht oben links
    const side = -(dx / r + dy / r) * off / half;
    px[y][x] = side > 0.45 ? 'fff2a0' : side > -0.1 ? 'f8cc48' : side > -0.75 ? 'e09c24' : 'b8701a';
  }
  // Querrillen wie bei einer Karotte.
  for (const [x, y] of [[11, 8], [9, 12], [4, 11]]) if (px[y][x]) px[y][x] = 'b8701a';
  const leaf = [['12', 2, 'L'], ['11', 3, 'L'], ['12', 3, 'M'], ['13', 1, 'M'], ['14', 3, 'M'], ['13', 3, 'M'], ['10', 1, 'L'], ['10', 2, 'M'], ['11', 4, 'M'], ['12', 4, 'M'], ['13', 2, 'L'], ['14', 4, 'D'], ['13', 4, 'D']];
  const G = { L: 'a8e060', M: '58a83c', D: '347828' };
  for (const [x, y, c] of leaf) px[y][+x] = G[c];
  const isLeaf = c => Object.values(G).includes(c);
  const out = px.map(r => r.slice());
  for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) if (!px[y][x]) {
    const n = [[0, 1], [1, 0], [0, -1], [-1, 0]].map(([a, b]) => px[y + b] && px[y + b][x + a]).filter(Boolean);
    if (n.length) out[y][x] = n.every(isLeaf) ? '1c4818' : '6e3a0c';
  }
  write('item/endless_golden_carrot', 16, 16, (x, y) => out[y][x]);
}

// Sternensplitter: ein Zacken eines Sterns, kühl blau mit warmem Kern.
rows('item/star_shard', [
  '................',
  '............kk..',
  '...........kWak.',
  '..........kWabk.',
  '.........kWabk..',
  '...kk...kWabk...',
  '..kWakkkWaabk...',
  '..kaabWWyabk....',
  '...kabWyyabk....',
  '....kaayabbk....',
  '....kaabbbck....',
  '...kaabkkbbck...',
  '...kabk..kbck...',
  '..kabk....kk....',
  '..kkk...........',
  '................'],
{ k: '24406c', W: 'ffffff', a: 'b8e4fa', b: '78b4e4', c: '4c80bc', y: 'fff0b0' });

// Meteorit: dunkle Schmelzkruste mit fingerabdruckartigen Mulden, einzelne Metallkörner.
const MET = ['25232a', '302e36', '3d3a44', '4c4954', '615d69'];
const base = [...Array(16)].map(() => Array(16).fill(2));
const set = (x, y, v) => { base[(y + 16) % 16][(x + 16) % 16] = v; };
// Mulden: [x, y, breite, höhe]; oben links Schatten, unten rechts Lichtkante. Laufen über den Rand, damit es kachelt.
const PITS = [[1, 1, 5, 4], [9, 0, 4, 3], [6, 6, 6, 4], [13, 5, 5, 5], [2, 10, 4, 4], [9, 12, 5, 3]];
for (const [px, py, w, h] of PITS) for (let y = 0; y < h; y++) for (let x = 0; x < w; x++) {
  const corner = (x === 0 || x === w - 1) && (y === 0 || y === h - 1); if (corner) continue;
  set(px + x, py + y, y === 0 || x === 0 ? 0 : y === h - 1 || x === w - 1 ? 3 : 1);
}
const GRAIN = [[7, 3], [0, 8], [7, 14], [12, 10]];
const HOTLINE = [[0, 7], [1, 7], [2, 6], [3, 6], [4, 6], [5, 5], [6, 4], [7, 4], [8, 4], [9, 4], [10, 4], [11, 4], [12, 4], [13, 3], [14, 3], [15, 4], [15, 5], [15, 6],
  [7, 5], [5, 6], [5, 7], [5, 8], [5, 9], [6, 10], [7, 11], [8, 11], [9, 11], [10, 10], [11, 10], [12, 11], [13, 11], [14, 12], [15, 13], [0, 14], [1, 14], [2, 15], [7, 12], [7, 13], [6, 14], [6, 15], [6, 0], [6, 1], [7, 2], [7, 3]];
const hot = new Set(HOTLINE.map(([x, y]) => x + ',' + y));
write('block/meteorite', 16, 16, (x, y) => GRAIN.some(([a, b]) => a === x && b === y) ? '8e8a98' : GRAIN.some(([a, b]) => a + 1 === x && b === y) ? '615d69' : MET[base[y][x]]);
write('block/meteorite_hot', 16, 16, (x, y) => {
  const near = [[0, 1], [1, 0], [0, -1], [-1, 0]].filter(([a, b]) => hot.has(((x + a + 16) % 16) + ',' + ((y + b + 16) % 16))).length;
  if (hot.has(x + ',' + y)) return near >= 3 ? 'fff0a0' : near === 2 && (x + y) % 3 ? 'ffb43c' : 'f07a1c';
  return near ? ['4a1c18', '5c2418', '742c18', '8a3a1c', '9a4824'][base[y][x]] : MET[base[y][x]];
});

// Sternenlampe: Fassung aus Meteoritenstein, dahinter ein vierzackiger Stern.
write('block/star_lamp', 16, 16, (x, y) => {
  const edge = Math.min(x, y, 15 - x, 15 - y);
  if (edge === 0) return x === 0 || y === 0 ? '4c4954' : '25232a';
  if (edge === 1) return x === 1 && y < 15 || y === 1 ? '3d3a44' : '302e36';
  if (edge === 2) return x === 2 || y === 2 ? '1c2c50' : '2c4678';
  const dx = Math.abs(x - 7.5) - 0.5, dy = Math.abs(y - 7.5) - 0.5;
  const s = Math.sqrt(dx) + Math.sqrt(dy);
  if (s < 1.05) return 'ffffff';
  if (s < 1.8) return 'fff4bc';
  if (s < 2.3) return 'ffd970';
  return dx + dy > 6 ? '2c4678' : dx + dy > 4 ? '3a62a0' : '5a8ccc';
});

// Sternschnuppe: links der Kopf (8x8x8), rechts der Schweif (Fläche 8 x 48). Obere Hälfte kühl, untere glühend.
{
  const ART = [
    { y0: 0, core: ['ffffff', 'd8f2ff', 'a8dcff'], tail: ['ffffff', 'c8ecff', '8cc8f8'] },
    { y0: 64, core: ['fff4b0', 'ffb43c', '5a2a1c'], tail: ['fff0a0', 'ffb43c', 'e8641c'] }];
  write('entity/meteor', 64, 128, (x, y) => {
    const a = ART[y < 64 ? 0 : 1], v = y - a.y0;
    if (v < 16 && x < 32) {
      if (v < 8 && (x < 8 || x >= 24)) return null;
      const u = x % 8, w = v % 8, n = (u * 5 + w * 3 + (u * w) % 4) % 7;
      return a.core[n < 2 ? 0 : n < 5 ? 1 : 2];
    }
    if (x >= 40 && x < 56 && v < 48) { // Vorder- und Rückseite der Fläche
      const u = Math.abs((x - 40) % 8 - 3.5) - 0.5, reach = [48, 34, 22, 10][u]; // stufig schmaler werdend
      if (v >= reach) return null;
      const k = v / reach, alpha = ['ff', 'e6', 'b4', '78', '3c'][Math.min(4, Math.floor(k * 5))];
      return a.tail[Math.min(2, u + (k > 0.6 ? 1 : 0))] + alpha;
    }
    return null;
  });
}
console.log('Meteor- und Essens-Texturen geschrieben');
