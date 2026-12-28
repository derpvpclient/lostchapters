// Zeichnet das unendliche Essen (Steak und goldene Karotte) und alles zum Meteorschauer.
// Aufruf: node tools/meteor-textures.js
const fs = require('fs');
const path = require('path');
const zlib = require('zlib');
const TEX = path.join(__dirname, '..', 'src', 'main', 'resources', 'assets', 'lostchapters', 'textures');

const CRC = (() => { const t = []; for (let n = 0; n < 256; n++) { let c = n; for (let k = 0; k < 8; k++) c = c & 1 ? 0xedb88320 ^ (c >>> 1) : c >>> 1; t[n] = c >>> 0; } return t; })();
const crc = buf => { let c = 0xffffffff; for (const b of buf) c = CRC[(c ^ b) & 255] ^ (c >>> 8); return (c ^ 0xffffffff) >>> 0; };
const chunk = (type, data) => { const len = Buffer.alloc(4); len.writeUInt32BE(data.length); const td = Buffer.concat([Buffer.from(type), data]); const c = Buffer.alloc(4); c.writeUInt32BE(crc(td)); return Buffer.concat([len, td, c]); };
const DRAWN = {};
/** at(x, y) liefert 'rrggbb' oder 'rrggbbaa' oder null. */
function write(name, w, h, at) {
  DRAWN[name] = { w, h, at };
  const raw = Buffer.alloc((w * 4 + 1) * h);
  for (let y = 0; y < h; y++) for (let x = 0; x < w; x++) {
    const c = at(x, y); if (!c) continue;
    const o = y * (w * 4 + 1) + 1 + x * 4;
    for (let i = 0; i < 4; i++) raw[o + i] = i < 3 || c.length === 8 ? parseInt(c.slice(i * 2, i * 2 + 2), 16) : 255;
  }
  const ihdr = Buffer.alloc(13); ihdr.writeUInt32BE(w, 0); ihdr.writeUInt32BE(h, 4); ihdr[8] = 8; ihdr[9] = 6;
  fs.mkdirSync(path.dirname(path.join(TEX, name)), { recursive: true });
  fs.writeFileSync(path.join(TEX, name + '.png'), Buffer.concat([Buffer.from([137, 80, 78, 71, 13, 10, 26, 10]), chunk('IHDR', ihdr), chunk('IDAT', zlib.deflateSync(raw)), chunk('IEND', Buffer.alloc(0))]));
}
function rows(name, art, pal) {
  if (art.length !== 16 || art.some(r => r.length !== 16)) throw new Error(name + ': nicht 16x16: ' + art.map(r => r.length));
  write(name, 16, 16, (x, y) => art[y][x] === '.' ? null : pal[art[y][x]]);
}

// Unendliches Essen: schlicht wie Vanilla-Essen, schräg liegend und mit schmalem Goldrand (oben links hell, unten rechts dunkel).
const GOLD = { 1: 'fff9b8', 2: 'fbd63c', 3: 'e39a1a', 4: 'b8650c' };

// Unendliches Steak: längliche gebratene Scheibe mit drei kurzen Grillstreifen.
rows('item/endless_steak', [
  '................',
  '................',
  '.........1122...',
  '.......12eeee3..',
  '......1eelmdb3..',
  '....12eldmmmbo4.',
  '...1eemmdmlmbo4.',
  '..1emlmmmdmmbo4.',
  '.1emmdmlmmmbo4..',
  '.2elmmdmmmbbo4..',
  '.2emmmmdmbbo4...',
  '.2emlmmmbbo4....',
  '.3bbmmbbbo4.....',
  '..3oobooo4......',
  '...344444.......',
  '................'],
{ ...GOLD, e: '5f3123', o: '2f170e', b: '55301f', m: '7e4632', l: '9a5e45', d: '4a2618' });

// Unendliche goldene Karotte: schlanke Rübe mit dunklen Rillen, das Kraut erdig wie bei der goldenen Karotte aus Vanilla.
rows('item/endless_golden_carrot', [
  '................',
  '..........K.....',
  '........K.LK.K..',
  '........LKMLKL..',
  '......111MLMMK..',
  '.....1mmmMMKLMK.',
  '....1mhhmbKMMKD.',
  '....1hwhmmbKD...',
  '...1mhwmrro4....',
  '...1mhhmmbo4....',
  '..1mrrmmbo4.....',
  '..1mhmmbo4......',
  '.2mhmrro4.......',
  '.2mmmbo4........',
  '.2mbo44.........',
  '.3444...........'],
{ ...GOLD, o: '8a430a', w: 'ffffff', h: 'fbe85a', m: 'eeb422', b: 'cf8514', r: 'a8580c', K: '4e5a14', L: '93a02c', M: '6e7c1e', D: '363f0c' });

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
// Baublöcke aus Meteorit. Töne wie die Kruste, dazu ein kühles Blau für die Einlagen.
{
  const pits = (list, x, y) => { // kleine Mulde aus zwei Pixeln, unten rechts hell
    for (const [a, b] of list) { if (y === b && (x === a || x === a + 1)) return MET[1]; if (y === b + 1 && (x === a + 1 || x === a + 2)) return MET[4]; }
    return null;
  };
  const bevel = (x, y, x0, y0, x1, y1) => x === x1 || y === y1 ? MET[1] : x === x0 || y === y0 ? MET[4] : null;
  write('block/polished_meteorite', 16, 16, (x, y) => bevel(x, y, 0, 0, 15, 15) || pits([[4, 3], [10, 5], [3, 10], [9, 11]], x, y) || MET[3]);
  // Ziegel im Läuferverband, Fugen dunkel, jeder Stein mit heller Oberkante.
  const brick = (x, y) => {
    const row = y >> 3, v = y & 7, u = (x + (row ? 8 : 0)) & 15;
    if (v === 7 || u === 15) return MET[0];
    if (v === 0) return MET[4];
    if (u === 0) return MET[4];
    if (v === 6 || u === 14) return MET[2];
    return pits(row ? [[9, 11]] : [[3, 2]], x, y) || MET[3];
  };
  write('block/meteorite_bricks', 16, 16, brick);

  // Vierzackiger Stern, nach Abstand von der Mitte: 0 Kern bis 3 Spitze, sonst -1.
  const star = (x, y, size) => {
    const dx = Math.floor(Math.abs(x - 7.5)), dy = Math.floor(Math.abs(y - 7.5)), far = Math.max(dx, dy), near = Math.min(dx, dy);
    if (far > size) return -1;
    if (near === 0) return far <= 1 ? 0 : far <= 3 ? 1 : far < size ? 2 : 3;
    if (size < 5) return near === 1 && far === 1 ? 1 : near === 2 && far === 2 ? 3 : -1;
    if (near === 1) return far === 1 ? 0 : far <= 2 ? 1 : far === 3 ? 2 : -1;
    return near === 2 && far === 2 ? 3 : -1;
  };
  write('block/chiseled_meteorite_bricks', 16, 16, (x, y) => {
    const e = bevel(x, y, 0, 0, 15, 15); if (e) return e;
    if (x === 1 || y === 1 || x === 14 || y === 14) return MET[3];
    if (x === 2 || y === 2) return MET[0];
    if (x === 13 || y === 13) return MET[4];
    const s = star(x, y, 4);
    if (s >= 0) return ['ffffff', 'c4ecff', '7cc0ee', '4684c4'][s];
    return star(x - 1, y - 1, 4) >= 0 ? MET[0] : MET[2];
  });
  // Sternenfliese: polierte Platte mit eingelegtem Stern, dunkel und leuchtend.
  const tile = lit => (x, y) => {
    const e = bevel(x, y, 0, 0, 15, 15); if (e) return lit && e === MET[4] ? '7cc0ee' : e;
    const s = star(x, y, 6);
    if (s >= 0) return (lit ? ['ffffff', 'fff8d0', 'c4ecff', '7cc0ee'] : ['6a7c9c', '566888', '465674', '3a4660'])[s];
    const corner = Math.min(x, 15 - x) + Math.min(y, 15 - y);
    if (corner === 4) return lit ? '7cc0ee' : '465674';
    return star(x - 1, y - 1, 6) >= 0 ? MET[1] : MET[3];
  };
  write('block/star_tile', 16, 16, tile(false));
  write('block/star_tile_lit', 16, 16, tile(true));

  // Nachthimmel: ruhiges dunkles Blau mit einem Hauch Milchstraße. Die Sterne funkeln nacheinander (8 Bilder).
  const SKY = ['0e1430', '131b3e', '1a2550', '243264'];
  const STARS = [[2, 3, 0, 2], [11, 1, 3, 1], [7, 7, 5, 2], [13, 10, 1, 1], [4, 12, 6, 1], [9, 13, 2, 2], [0, 9, 4, 0], [14, 5, 7, 0], [6, 1, 1, 0], [10, 9, 6, 0], [2, 15, 3, 0]];
  write('block/night_sky_block', 16, 128, (x, y) => {
    const frame = y >> 4, v = y & 15;
    for (const [sx, sy, phase, size] of STARS) {
      const t = (frame + phase) % 8, dx = Math.abs(wrap(x - sx + 8) - 8), dy = Math.abs(wrap(v - sy + 8) - 8);
      if (dx + dy === 0) return size === 0 ? (t < 4 ? '8cb4e8' : '4c6cac') : t < 5 ? 'ffffff' : 'c4ecff';
      if (dx + dy === 1 && size > 0 && t < 5) return size === 2 ? '9cd0f4' : '4c6cac';
      if ((dx === 2 && dy === 0 || dx === 0 && dy === 2) && size === 2 && t < 2) return '4c6cac';
    }
    const band = wrap(x + v * 1 - 3), wobble = [0, 0, 1, 1, 0, -1, -1, 0][v & 7];
    const d = Math.abs(band + wobble - 7);
    return d < 2 ? SKY[3] : d < 4 ? SKY[2] : d < 6 ? SKY[1] : SKY[0];
  });
  fs.writeFileSync(path.join(TEX, 'block/night_sky_block.png.mcmeta'), '{\n  "animation": {\n    "interpolate": true,\n    "frametime": 10\n  }\n}\n');
  fs.copyFileSync(path.join(TEX, 'block/night_sky_block.png.mcmeta'), path.join(TEX, 'block/purple_night_sky_block.png.mcmeta'));

  // Sternenglas: heller schmaler Rahmen, leicht blaue Scheibe, darin ein paar Sternchen.
  const GLINT = [[4, 4, 1], [11, 7, 1], [5, 11, 0], [9, 3, 0], [12, 12, 0], [7, 8, 0]];
  write('block/star_glass', 16, 16, (x, y) => {
    if (x === 0 || y === 0) return 'c4ecff';
    if (x === 15 || y === 15) return '7cc0ee';
    for (const [sx, sy, big] of GLINT) {
      const d = Math.abs(x - sx) + Math.abs(y - sy);
      if (d === 0) return 'ffffffff';
      if (d === 1 && big) return 'c4ecffc0';
    }
    return '4684c438';
  });

  // Hängender Stern am Faden.
  const HANG = { s: 'd8d0c0', t: 'a49c8c', k: '24406c', W: 'ffffff', a: 'b8e4fa', b: '78b4e4', c: '4c80bc', y: 'fff0b0' };
  const art = [
    '.......s........',
    '.......t........',
    '.......s........',
    '.......t........',
    '.......s........',
    '......kWk.......',
    '......kWk.......',
    '.....kWabk......',
    '.kkkkkWabkkkkk..',
    '.kWWaaWyaabbck..',
    '..kWaaWyyabck...',
    '...kkayyabkk....',
    '....kWaabbk.....',
    '...kWabkbbck....',
    '...kabk.kbck....',
    '...kkk...kkk....'];
  if (art.some(r => r.length !== 16)) throw new Error('hanging_star');
  write('block/hanging_star', 16, 16, (x, y) => HANG[art[y][x]] || null);
}

// Der seltene lila Meteor: gleiche Formen, eigene Farbtafel. Neutrale Steintöne bleiben, Blau, Glut und Gelb werden zu Violett und Rosa.
{
  // Abgekühlt schimmert die Kruste violett.
  const CRUST = { '1f1c26': '20162e', '2c2834': '2f2142', '3b3645': '412f59', '4d4758': '563f73', '655e70': '71568e', '837b8c': '9678b4' };
  const PURPLE = {
    // Glut
    fff2a8: 'ffe6ff', ffc244: 'f0a0ff', f5861e: 'c45cf0', c24a14: '8430b8', '7a2a16': '4a1c6c',
    // Kristall, Splitter und Lampe
    c4ecff: 'f0ccff', '7cc0ee': 'c884f0', '4684c4': '8c48c0', '1a2c54': '34144c', fff0b0: 'ffd0ec',
    '566888': '7a5898', '6a7c9c': '9070ac', '465674': '5e407c', '3a4660': '4a3064',
    // Nachthimmel
    '0e1430': '180e30', '131b3e': '20123e', '1a2550': '2e1a54', '243264': '44246c', '4c6cac': '8450ac', '8cb4e8': 'c48ce8', '9cd0f4': 'dca4f4',
    '24406c': '441c68', b8e4fa: 'eac4fc', '78b4e4': 'c080ec', '4c80bc': '8c4cc0',
    fff8d0: 'ffe8fa', ffe48a: 'ffb8ea', f0b848: 'e07cd0', e8c878: 'd890e0', ffe9a0: 'ffc8f0',
    '6aa4e0': 'b070e0', '3c66ac': '7440a8', '24407c': '482474',
    // Schweif
    d8f2ff: 'f4d8ff', a8dcff: 'dca0ff', c8ecff: 'ecc0ff', '8cc8f8': 'c078f4',
    fff4b0: 'ffe6ff', ffb43c: 'd878ff', '5a2a1c': '40205c', fff0a0: 'ffdcff', e8641c: '9c3ce0' };
  const HOT_ROCK = new Set(['block/meteorite_hot', 'entity/meteor']); // hier bleibt der Stein schwarz
  for (const [from, to] of [['block/meteorite_hot', 'block/purple_meteorite_hot'], ['block/star_meteorite', 'block/purple_star_meteorite'], ['block/star_lamp', 'block/purple_star_lamp'],
    ['item/star_shard', 'item/purple_star_shard'], ['entity/meteor', 'entity/purple_meteor'], ...['polished_meteorite', 'meteorite_bricks', 'chiseled_meteorite_bricks', 'star_tile', 'star_tile_lit', 'night_sky_block', 'star_glass',
    'hanging_star'].map(n => ['block/' + n, 'block/purple_' + n])]) {
    const { w, h, at } = DRAWN[from];
    write(to, w, h, (x, y) => { const c = at(x, y); const k = c && c.slice(0, 6); return c && (PURPLE[k] || !HOT_ROCK.has(from) && CRUST[k] || k) + c.slice(6); });
  }
  const { at } = DRAWN['block/meteorite'];
  write('block/purple_meteorite', 16, 16, (x, y) => CRUST[at(x, y)]);
}
// Sternenstaub-Ziegel und Meteoritensäule, je normal und lila. STONE von dunkel nach hell, DUST ist der Glitzer.
for (const [prefix, STONE, DUST] of [
  ['', ['23202a', '312d39', '3d3846', '474151', '514a5c', '5d5568', '6d6479'], ['3c5680', '5878a8', '7c9ec8', 'a8c6e2']],
  ['purple_', ['251a33', '34254a', '423056', '4d3964', '583f73', '664b83', '785a96'], ['643488', '8c4cb4', 'b47cd8', 'dcb4f0']]]) {
  const dust = { '4,7': 3, '11,15': 3, '3,7': 1, '5,7': 1, '10,15': 1, '12,15': 1, '7,10': 1, '6,7': 0, '9,15': 0, '7,11': 0, '15,3': 0, '4,6': 0, '11,14': 0 };
  const chips = { '3,2': 1, '4,2': 1, '5,2': 1, '9,4': 1, '10,4': 1, '8,3': -1, '9,3': -1, '4,5': -1, '5,5': -1, '12,2': -1 };
  write('block/' + prefix + 'stardust_bricks', 16, 16, (x, y) => {
    const u = (x + (y < 8 ? 0 : 8)) % 16, v = y % 8, d = dust[x + ',' + y];
    if (d !== undefined) return DUST[d];
    if (v === 7 || u === 15) return STONE[0];
    if (v === 0) return STONE[u < 9 ? 6 : 5];
    if (u === 0) return STONE[5];
    if (v === 6) return STONE[2];
    if (u === 14) return STONE[3];
    return STONE[4 + (chips[u + ',' + v] || 0)];
  });
  const flutes = [6, 5, 4, 2, 5, 4, 3, 2, 6, 5, 3, 2, 5, 4, 3, 1];
  const marks = { '1,6': 1, '1,7': 1, '12,4': 1, '5,5': -1, '9,7': -1, '13,10': -1, '2,11': -1 };
  write('block/' + prefix + 'meteorite_pillar_side', 16, 16, (x, y) => {
    if (y === 0) return STONE[x < 15 ? 6 : 2];
    if (y === 15) return STONE[2];
    if (y === 1 || y === 14) return STONE[y === 1 ? 4 : 3];
    if (y === 2 || y === 13) return STONE[1];
    return STONE[flutes[x] + (marks[x + ',' + y] || 0)];
  });
  rows('block/' + prefix + 'meteorite_pillar_top', [
    '6666666666666661',
    '6444444444444431',
    '6422222222222431',
    '6424444444442531',
    '6424555555542531',
    '6424533333542531',
    '6424533a33542531',
    '642453abd3542531',
    '6424533a33542531',
    '6424533333542531',
    '6424555555542531',
    '6424444444442531',
    '6422222222222531',
    '6455555555555531',
    '6333333333333331',
    '1111111111111111'],
  { 1: STONE[1], 2: STONE[2], 3: STONE[3], 4: STONE[4], 5: STONE[5], 6: STONE[6], a: DUST[0], b: DUST[1], d: DUST[3] });
}
// Sternenpfeil: Meteoritenschaft, helle Federn, als Spitze ein kleiner Stern.
rows('item/star_arrow', [
  '...........k....',
  '...........kk...',
  '..........kWk...',
  '........kkkWakkk',
  '.........kaWWak.',
  '.........kWWak..',
  '.........haakak.',
  '........hmkk.kk.',
  '.......hmk......',
  '......hmk.......',
  '..kk.hmk........',
  '.kWahmk.........',
  '.kaWmaakk.......',
  '.kahWaWak.......',
  '..kaaakk........',
  '...kkk..........'],
{ k: '24406c', W: 'ffffff', a: '8cc8f0', h: '837b8c', m: '4d4758', K: '2c2834' });
// Aufteilung wie beim Vanilla-Pfeil: oben der Schaft von der Seite, darunter das Ende mit den Federn.
{
  const art = [
    'ab...........a..',
    'Wab.........aWa.',
    'mmhWabhmhmhmWWWW',
    'Wab.........aWa.',
    'ab...........a..',
    '..a..',
    '..b..',
    'abmba',
    '..b..',
    '..a..'];
  const pal = { W: 'ffffff', a: 'b8e4fa', b: '5c9cd8', m: '4d4758', h: '837b8c' };
  write('entity/projectiles/star_arrow', 32, 32, (x, y) => art[y] ? pal[art[y][x]] || null : null);
}
// Rüstungsverzierung: acht Töne von hell nach dunkel.
const TRIM = { star: ['f4fcff', 'c4ecff', '9cd6f8', '7cc0ee', '5c9cd8', '4684c4', '34629c', '24406c'], purple_star: ['fff4ff', 'f0ccff', 'dca4f8', 'c884f0', 'a864d8', '8c48c0', '683494', '441c68'] };
for (const n in TRIM) write('palettes/trim/' + n, 8, 1, x => TRIM[n][x]);

// Sternenkompass: Nachthimmel hinter Glas, Fassung aus Meteorit mit Goldecken. Bild 16 zeigt nach oben, dann im Uhrzeigersinn.
for (let k = 0; k < 32; k++) {
  const a = (k - 16) / 32 * Math.PI * 2, C = 7.5, needle = {};
  for (let t = -2.6; t <= 4.4; t += 0.25) {
    const x = Math.round(C + Math.sin(a) * t), y = Math.round(C - Math.cos(a) * t);
    needle[x + ',' + y] = t > 3.2 ? 'ffffff' : t > 0.8 ? 'fff0b0' : t > -0.8 ? 'f4cc58' : '4684c4';
  }
  write('item/star_compass_' + String(k).padStart(2, '0'), 16, 16, (x, y) => {
    const r = Math.hypot(x - C, y - C);
    if (r > 7.6) return null;
    const lit = x + y < 14;
    if (r > 6.7) return Math.abs(x - C) < 1 || Math.abs(y - C) < 1 ? (lit ? 'd49c30' : '8a5a14') : lit ? '4d4758' : '1f1c26';
    if (r > 5.7) return Math.abs(x - C) < 1 || Math.abs(y - C) < 1 ? (lit ? 'fff0a0' : 'f4cc58') : lit ? '837b8c' : '4d4758';
    if (needle[x + ',' + y]) return needle[x + ',' + y];
    if (r > 4.9) return lit ? '0e1430' : '243264';
    return [[4, 5], [10, 4], [11, 10], [5, 11]].some(([sx, sy]) => sx === x && sy === y) ? '8cb4e8' : '131b3e';
  });
}
console.log('Meteor- und Essens-Texturen geschrieben');
