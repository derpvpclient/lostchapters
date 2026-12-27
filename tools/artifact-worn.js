// Zeichnet die Textur der getragenen Artefakte (Gürtel und Ringe als 3D-Teile am Spieler), 64x64.
// Farben aus den Item-Texturen. Aufruf: node tools/artifact-worn.js
const fs = require('fs');
const path = require('path');
const zlib = require('zlib');
const OUT = path.join(__dirname, '..', 'src', 'main', 'resources', 'assets', 'lostchapters', 'textures', 'entity', 'artifact_worn.png');

const CRC = (() => { const t = []; for (let n = 0; n < 256; n++) { let c = n; for (let k = 0; k < 8; k++) c = c & 1 ? 0xedb88320 ^ (c >>> 1) : c >>> 1; t[n] = c >>> 0; } return t; })();
function crc(buf) { let c = 0xffffffff; for (const b of buf) c = CRC[(c ^ b) & 255] ^ (c >>> 8); return (c ^ 0xffffffff) >>> 0; }
function chunk(type, data) {
  const len = Buffer.alloc(4); len.writeUInt32BE(data.length);
  const td = Buffer.concat([Buffer.from(type), data]);
  const c = Buffer.alloc(4); c.writeUInt32BE(crc(td));
  return Buffer.concat([len, td, c]);
}

const W = 64, H = 64;
const img = Array.from({ length: H }, () => Array(W).fill(null));
const px = (x, y, c) => {
  if (!c) return;
  if (x < 0 || y < 0 || x >= W || y >= H) throw new Error(`pixel out of sheet: ${x},${y}`);
  if (img[y][x] && img[y][x] !== c) throw new Error(`overlap at ${x},${y}`); // self-check: no two faces share texels
  img[y][x] = c;
};
// Fläche aus Zeichenzeilen; '.' bleibt transparent.
const face = (x0, y0, rows, pal) => rows.forEach((r, y) => [...r].forEach((ch, x) => px(x0 + x, y0 + y, pal[ch])));
// Rahmen (Ober-/Unterseite eines Rings um Körper oder Arm): nur der Rand, innen frei.
const frame = (x0, y0, w, h, c) => { for (let y = 0; y < h; y++) for (let x = 0; x < w; x++) if (x === 0 || y === 0 || x === w - 1 || y === h - 1) px(x0 + x, y0 + y, c); };
// Minecraft-Würfel-UV ab texOffs(u,v) mit Größe w,h,d.
const uv = (u, v, w, h, d) => ({
  top: [u + d, v], bottom: [u + d + w, v], right: [u, v + d], front: [u + d, v + d], left: [u + d + w, v + d], back: [u + 2 * d + w, v + d],
});

// ---------- Gürtel: Riemen 9x2x5 ----------
// s = {top, row0, row1, back0, back1, bottom}; buckle = 2 Zeilen, mittig auf die Vorderseite
function strap(u, v, s, buckle, sideDot) {
  const f = uv(u, v, 9, 2, 5);
  frame(...f.top, 9, 5, s.top);
  frame(...f.bottom, 9, 5, s.bottom);
  for (const k of ['right', 'left']) {
    const [x, y] = f[k];
    for (let i = 0; i < 5; i++) { px(x + i, y, sideDot && i === 2 ? sideDot : s.row0); px(x + i, y + 1, s.side1 || s.row1); }
  }
  const [fx, fy] = f.front;
  for (let i = 0; i < 9; i++) {
    const b = buckle && i >= 3 && i <= 5 ? i - 3 : -1;
    px(fx + i, fy, b >= 0 && buckle[0][b] || (s.stitch && i % 3 === 1 ? s.stitch : s.row0));
    px(fx + i, fy + 1, b >= 0 && buckle[1][b] || s.row1);
  }
  const [bx, by] = f.back;
  for (let i = 0; i < 9; i++) { px(bx + i, by, s.back0); px(bx + i, by + 1, s.back1); }
}

// Federgürtel: helles Leder, Silberschnalle, zwei Federn
const fb = { j: 'f0d8a0', g: 'dcb87a', i: 'c49a5e', k: 'a87c46', l: '8a6234', o: '5a3c1e' };
const silver = { d: 'f6f9ff', e: 'c8d0de', f: '949eb4', h: '62708a' };
strap(0, 0, { top: fb.g, row0: fb.g, row1: fb.k, stitch: fb.j, side1: fb.k, back0: fb.i, back1: fb.l, bottom: fb.l },
  [[silver.d, silver.e, silver.f], [silver.e, fb.l, silver.h]]);
const feather = { q: '6a5e50', m: '5e554a', n: 'a89c84', p: 'd6d0c4', o: 'ffffff' };
face(32, 0, [ // Vorderseite: zwei Federn, links länger
  '.qq.',
  'oppo',
  'oppn',
  'npm.',
  '.m..',
], feather);
face(36, 0, [ // Rückseite gespiegelt und dunkler
  '.qq.',
  'nppn',
  'nppn',
  '.mpq',
  '..m.',
], { ...feather, p: 'a89c84', n: 'd6d0c4' });

// Riesengürtel: dunkles Leder, schwere Goldschnalle
const gb = { k: 'c08a50', h: 'a86e3a', i: '8a5428', j: '6a3e1c', l: '4a2a12' };
const gold = { c: 'fff0a0', d: 'f0c03c', e: 'd08c1e', f: '9c5e12', a: '8a5a18', l: '4a2a12' };
strap(0, 8, { top: gb.k, row0: gb.h, row1: gb.j, side1: gb.i, back0: gb.i, back1: gb.l, bottom: gb.l }, null, gold.d);
{
  const f = uv(32, 8, 4, 3, 1);
  face(...f.top, ['ccdd'], gold);
  face(...f.bottom, ['affa'], gold);
  face(...f.front, ['cdde', 'eldf', 'effa'], gold);
  face(...f.right, ['d', 'e', 'f'], gold);
  face(...f.left, ['e', 'f', 'a'], gold);
  face(...f.back, ['ffff', 'faaf', 'aaaa'], gold);
}

// Klettergürtel: grüner Gurt, Eisenschnalle, Seilrolle mit Karabiner an der Seite
const cb = { b: 'a8bc5a', c: '8aa03e', d: '687e2c', e: '485a1e' };
const iron = { l: 'dcdee6', j: 'a9abb4', m: '787a84', n: '4e5058', k: '2c2d34' };
strap(0, 16, { top: cb.b, row0: cb.b, row1: cb.d, side1: cb.c, back0: cb.c, back1: cb.e, bottom: cb.e },
  [[iron.j, iron.l, iron.j], [iron.m, cb.e, iron.n]]);
const rope = { g: 'd0aa66', h: 'a07a40', f: '6a4a24', l: iron.l, m: iron.m };
face(32, 20, [ // außen: Seilring, oben rechts der Karabiner
  '.ghl',
  'g..m',
  'h..h',
  '.hf.',
], rope);
face(36, 20, [ // innen: gespiegelt, dunkler
  'mhh.',
  'h..h',
  'f..f',
  '.ff.',
], rope);

// ---------- Ringe: Band 5x1x5 + Stein 1x1x1 ----------
const GOLD = ['fff0a0', 'f0c03c', 'd08c1e', '9c5e12'];
const SILVER = ['f6f9ff', 'c8d0de', '949eb4', '62708a'];
const IRON = ['dcdee6', 'a9abb4', '787a84', '4e5058'];
function ring(v, metal, gem, u = 0) { // metal: hell -> dunkel, gem: [Glanz, hell, mittel, dunkel]
  const f = uv(u, v, 5, 1, 5);
  frame(...f.top, 5, 5, metal[0]);
  frame(...f.bottom, 5, 5, metal[3]);
  face(...f.front, ['abbbc'], { a: metal[0], b: metal[1], c: metal[2] });
  face(...f.right, ['bbccc'], { b: metal[1], c: metal[2] });
  face(...f.left, ['bbccc'], { b: metal[1], c: metal[2] });
  face(...f.back, ['ccddd'], { c: metal[2], d: metal[3] });
  if (!gem) return;
  const g = uv(24, v, 1, 1, 1);
  px(...g.top, gem[0]);
  px(...g.bottom, gem[3]);
  px(...g.front, gem[1]);
  px(...g.right, gem[2]);
  px(...g.left, gem[2]);
  px(...g.back, gem[3]);
}
ring(32, GOLD, ['ff7a5a', 'd8302c', '9c1420', '5a0a12']);   // Stärke: Gold, Rubin
ring(38, SILVER, ['9cffe0', '30c4a0', '1a8a74', '0c4a40']); // Eile: Silber, Türkis
ring(44, GOLD, ['9cf08a', '3cc454', '1a8a34', '0c4a1c']);   // Glück: Gold, Smaragd
ring(50, IRON, ['a8fff2', '3ad6d0', '1a8a90', '0c4a4a']);   // Bergmann: Eisen, Diamant
ring(56, SILVER, ['d8a8ff', 'a058dc', '6a2aa0', '3a1260']); // Reichweite: Silber, Amethyst

// Trommelring: Kupferreif mit kleiner Trommel statt eines Steins (3x2x2)
const COPPER = ['e59a70', 'c96f49', 'b0593a', '6e3524'];
ring(32, COPPER, null, 40);
{
  const f = uv(40, 40, 3, 2, 2), p = { h: 'ecdfc1', i: 'cdb98f', c: 'c96f49', k: '23252e', d: '8a4630' };
  face(...f.top, ['hhi', 'hki'], p);
  face(...f.bottom, ['ddd', 'ddd'], p);
  face(...f.front, ['chc', 'dcd'], p);
  face(...f.right, ['cc', 'dd'], p);
  face(...f.left, ['cc', 'dd'], p);
  face(...f.back, ['ccc', 'ddd'], p);
}

// ---------- PNG schreiben ----------
const raw = Buffer.alloc((W * 4 + 1) * H);
img.forEach((row, y) => row.forEach((c, x) => {
  if (!c) return;
  const o = y * (W * 4 + 1) + 1 + x * 4;
  raw[o] = parseInt(c.slice(0, 2), 16); raw[o + 1] = parseInt(c.slice(2, 4), 16); raw[o + 2] = parseInt(c.slice(4, 6), 16); raw[o + 3] = 255;
}));
const ihdr = Buffer.alloc(13); ihdr.writeUInt32BE(W, 0); ihdr.writeUInt32BE(H, 4); ihdr[8] = 8; ihdr[9] = 6;
fs.mkdirSync(path.dirname(OUT), { recursive: true });
fs.writeFileSync(OUT, Buffer.concat([Buffer.from([137, 80, 78, 71, 13, 10, 26, 10]), chunk('IHDR', ihdr), chunk('IDAT', zlib.deflateSync(raw)), chunk('IEND', Buffer.alloc(0))]));
console.log('geschrieben:', OUT);
