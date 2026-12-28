// Zeichnet das unendliche Essen (Steak und goldene Karotte) und alles zum Meteorschauer.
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

// Alles Unendliche trägt einen goldenen Glanzrand: oben links hell, unten rechts dunkel.
function endless(name, art, pal) {
  if (art.length !== 16 || art.some(r => r.length !== 16)) throw new Error(name + ': nicht 16x16: ' + art.map(r => r.length));
  const full = (x, y) => art[y] && art[y][x] && art[y][x] !== '.';
  write(name, 16, 16, (x, y) => {
    if (full(x, y)) return pal[art[y][x]];
    const right = full(x + 1, y), below = full(x, y + 1), left = full(x - 1, y), above = full(x, y - 1);
    if (!right && !below && !left && !above) return null;
    if ((right || below) && !left && !above) return right && below ? 'fffbd0' : 'ffe45c';
    if ((left || above) && !right && !below) return left && above ? 'b86a08' : 'd98c14';
    return 'f4b828';
  });
}

// Unendliches Steak: dicke gebratene Beinscheibe mit rundem Markknochen, Fettrand und Grillstreifen.
endless('item/endless_steak', [
  '................',
  '................',
  '...fffff........',
  '..fllllmfff.....',
  '.flhBBBmmmmff...',
  '.flBWrcBmmdmmf..',
  '.flBrrcBmdmmmdo.',
  '.fmmBccmdmmmdbo.',
  '.ofmmmmdmmmdmbo.',
  '.xofmmmmmmdmmbo.',
  '.oxoffmmmdmmbbo.',
  '..oxxofffmmbboo.',
  '...ooxxxoooooxo.',
  '.....oooxxxxxo..',
  '........ooooo...',
  '................'],
{ f: 'e6c68c', o: '35160c', x: '5a2a16', b: '64301a', m: '8a4a26', l: 'b06a38', h: 'd8965a', d: '4c2212', B: 'f2e6cc', W: 'fffaf0', c: 'c2a888', r: 'a04838' });

// Unendliche goldene Karotte: dick am Grün, spitz am Ende, mit Querrillen.
endless('item/endless_golden_carrot', [
  '................',
  '..........gg.gg.',
  '.........gLMgLg.',
  '.........gLMMMg.',
  '.......kkkgMMLg.',
  '......khhmDMDMg.',
  '.....khWhmmDgg..',
  '.....hWhmddkk...',
  '....khhmmmbk....',
  '....kddmmbbk....',
  '...khhmmdbk.....',
  '...khmmmbk......',
  '..khddbkk.......',
  '..kmbkk.........',
  '.kkkk...........',
  '................'],
{ k: '8a4208', W: 'ffffff', h: 'ffe06c', m: 'f8ac28', b: 'd07c14', d: 'a4560c', g: '1c4818', L: 'a8e060', M: '58a83c', D: '2c6c22' });

// Sternensplitter: ein kleiner fünfzackiger Stern, dem unten rechts ein Zacken abgebrochen ist.
rows('item/star_shard', [
  '.......kk.......',
  '......kWak......',
  '......kWak......',
  '.....kWaabk.....',
  '.kkkkkWaabkkkkk.',
  'kWWaaaWyabaabbck',
  '.kWaaWyyyabbbck.',
  '..kkaayyyabbck..',
  '....kaayabbk....',
  '....kWaaabck....',
  '...kWaabbkk.....',
  '...kWabbk.......',
  '..kWabkk........',
  '..kabk....kk....',
  '..kkk....kack...',
  '..........kk....'],
{ k: '24406c', W: 'ffffff', a: 'b8e4fa', b: '78b4e4', c: '4c80bc', y: 'fff0b0' });

// Meteorit: raue Schmelzkruste mit großen, runden Mulden. Jede Mulde hat oben links Schatten und unten rechts eine helle Kante.
const MET = ['1f1c26', '2c2834', '3b3645', '4d4758', '655e70', '837b8c'];
const base = [...Array(16)].map(() => Array(16).fill(3));
const wrap = v => (v + 16) % 16;
const PITS = [[3, 3, 3.2], [11, 2, 2.3], [8, 9, 2.8], [14, 9, 2.4], [2, 12, 2.6], [11, 14, 2.1]];
for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) for (const [cx, cy, r] of PITS) {
  const dx = wrap(x - cx + 8) - 8, dy = wrap(y - cy + 8) - 8, d = Math.hypot(dx, dy);
  if (d > r) continue;
  const side = (dx + dy) / r; // -1 oben links, +1 unten rechts
  base[y][x] = d > r - 1.1 ? (side < -0.35 ? 1 : side > 0.5 ? 5 : 2) : side < -0.2 ? 0 : side > 0.6 ? 2 : 1;
}
// Ein paar Buckel zwischen den Mulden.
for (const [x, y] of [[7, 5], [8, 5], [5, 7], [12, 5], [13, 5], [5, 15], [6, 14], [15, 5], [0, 7]]) base[y][x] = 4;
const stone = (x, y) => MET[base[y][x]];
write('block/meteorite', 16, 16, stone);

// Glühend: schwarz verkohlte Platten, zwischen denen die Glut hervorleuchtet.
{
  const SEEDS = [[2, 2], [9, 1], [14, 5], [6, 7], [1, 10], [11, 10], [6, 14], [15, 14]];
  write('block/meteorite_hot', 16, 16, (x, y) => {
    const d = SEEDS.map(([cx, cy]) => [Math.hypot(wrap(x - cx + 8) - 8, wrap(y - cy + 8) - 8), cx, cy]).sort((a, b) => a[0] - b[0]);
    const gap = d[1][0] - d[0][0], knot = d[2][0] - d[0][0]; // knot klein: hier treffen sich drei Risse
    if (gap < 0.75) return knot < 1.3 ? 'fff2a8' : knot < 2.4 ? 'ffc244' : 'f5861e';
    if (gap < 1.5) return knot < 2.2 ? 'c24a14' : '7a2a16';
    const lx = wrap(x - d[0][1] + 8) - 8, ly = wrap(y - d[0][2] + 8) - 8;
    return lx + ly < -2 ? '3b3645' : lx + ly > 1 ? '1f1c26' : '2c2834';
  });
}

// Eisenmeteorit: in der Kruste stecken Adern aus hellem Eisen mit den gekreuzten Streifen echter Eisenmeteoriten.
{
  const VEINS = [[4, 3, 3.6], [12, 7, 3.3], [5, 12, 3.2], [13, 14, 2.2]];
  const blob = (x, y) => Math.min(...VEINS.map(([cx, cy, r]) => (Math.abs(wrap(x - cx + 8) - 8) + Math.abs(wrap(y - cy + 8) - 8) * 1.15) / r));
  write('block/iron_meteorite', 16, 16, (x, y) => {
    const b = blob(x, y);
    if (b > 1.25) return stone(x, y);
    if (b > 1) return blob(x + 1, y + 1) < b ? '1f1c26' : '2c2834';
    if (blob(x - 1, y - 1) > 1) return 'f6eee6';
    if (blob(x + 1, y + 1) > 1) return '8c7f7c';
    return (x + y) % 4 === 0 ? 'e6d8cc' : (x - y + 16) % 4 === 0 ? 'a89a94' : 'c8bab0';
  });
}

// Meteorit mit Sternensplittern: drei Kristallgruppen stecken im Gestein.
{
  const C = { W: 'ffffff', a: 'c4ecff', b: '7cc0ee', c: '4684c4', k: '1a2c54', y: 'fff0b0' };
  const GROUPS = [[1, 1, ['...kk..', '..kWak.', '.kkWabk', 'kWkabbk', 'kabaybk', '.kkbbck', '...kkk.']], [9, 7, ['..kk..', '.kWak.', 'kWabkk', 'kaybck', '.kbck.', '..kk..']], [2, 10, ['.kk..', 'kWak.', 'kabck', '.kck.', '..k..']], [11, 1, ['.k.', 'kWk', 'kbk', '.k.']]];
  const px = [...Array(16)].map((_, y) => [...Array(16)].map((_, x) => stone(x, y)));
  for (const [gx, gy, art] of GROUPS) art.forEach((r, y) => [...r].forEach((ch, x) => { if (ch !== '.') px[wrap(gy + y)][wrap(gx + x)] = C[ch]; }));
  write('block/star_meteorite', 16, 16, (x, y) => px[y][x]);
}

// Verbrannte Erde: dunkle Krume mit hellen Aschekörnern.
{
  const T = ['1e1815', '2a211c', '372b24', '45362d', '5e5550'];
  // Krumen aus zwei bis vier Pixeln, unregelmäßig verteilt.
  const g = [
    '1121132111211221', '1322122133211121', '2211112122110113', '1112330112211122', '3112210113221211', '2111121111111132', '1132112211321112', '1022111322110211',
    '1111233112111123', '2131122011123311', '3211111132112211', '1112301122111112', '1321121111101321', '2211332112211211', '1101221113321112', '1231111121111121'].map(r => [...r].map(Number));
  for (const [x, y] of [[10, 4], [3, 5], [14, 9], [5, 10], [12, 14], [0, 0]]) g[y][x] = 4;
  write('block/scorched_earth', 16, 16, (x, y) => T[g[y][x]]);
}

// Sternenlampe: Fassung aus Meteoritenstein mit Goldecken, dahinter ein schlanker achtzackiger Stern vor Nachthimmel.
write('block/star_lamp', 16, 16, (x, y) => {
  const edge = Math.min(x, y, 15 - x, 15 - y), corner = Math.min(x, 15 - x) < 3 && Math.min(y, 15 - y) < 3;
  if (edge === 0) return corner && Math.min(x, 15 - x) + Math.min(y, 15 - y) < 3 ? (x + y < 15 ? 'f4cc58' : 'b07a20') : x === 0 || y === 0 ? '655e70' : '2c2834';
  if (edge === 1) return corner && Math.min(x, 15 - x) + Math.min(y, 15 - y) < 3 ? 'd49c30' : x === 1 || y === 1 ? '3b3645' : '4d4758';
  const dx = Math.abs(x - 7.5) - 0.5, dy = Math.abs(y - 7.5) - 0.5, far = Math.max(dx, dy), near = Math.min(dx, dy);
  if (far <= 1) return 'ffffff';
  if (near === 0) return far <= 3 ? 'fff8d0' : far === 4 ? 'ffe48a' : 'f0b848';   // lange Zacken
  if (dx === dy) return far === 2 ? 'fff0b0' : far === 3 ? 'e8c878' : '3c66ac';     // kurze Zacken
  if (near === 1 && far === 2) return 'ffe9a0';
  return dx + dy <= 5 ? '6aa4e0' : dx + dy <= 7 ? '3c66ac' : '24407c';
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
