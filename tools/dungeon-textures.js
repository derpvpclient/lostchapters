// Zeichnet die Item-Texturen für Dungeons und Artefakte (16x16).
// Aufruf: node tools/dungeon-textures.js
const fs = require('fs');
const path = require('path');
const zlib = require('zlib');
const OUT = path.join(__dirname, '..', 'src', 'main', 'resources', 'assets', 'lostchapters', 'textures', 'item');

const CRC = (() => { const t = []; for (let n = 0; n < 256; n++) { let c = n; for (let k = 0; k < 8; k++) c = c & 1 ? 0xedb88320 ^ (c >>> 1) : c >>> 1; t[n] = c >>> 0; } return t; })();
function crc(buf) { let c = 0xffffffff; for (const b of buf) c = CRC[(c ^ b) & 255] ^ (c >>> 8); return (c ^ 0xffffffff) >>> 0; }
function chunk(type, data) {
  const len = Buffer.alloc(4); len.writeUInt32BE(data.length);
  const td = Buffer.concat([Buffer.from(type), data]);
  const c = Buffer.alloc(4); c.writeUInt32BE(crc(td));
  return Buffer.concat([len, td, c]);
}
function writePng(file, rows, pal) {
  const w = rows[0].length, h = rows.length, raw = Buffer.alloc((w * 4 + 1) * h);
  rows.forEach((row, y) => [...row].forEach((ch, x) => {
    const c = pal[ch]; if (!c) return;
    const o = y * (w * 4 + 1) + 1 + x * 4;
    raw[o] = parseInt(c.slice(0, 2), 16); raw[o + 1] = parseInt(c.slice(2, 4), 16); raw[o + 2] = parseInt(c.slice(4, 6), 16); raw[o + 3] = 255;
  }));
  const ihdr = Buffer.alloc(13); ihdr.writeUInt32BE(w, 0); ihdr.writeUInt32BE(h, 4); ihdr[8] = 8; ihdr[9] = 6;
  fs.mkdirSync(path.dirname(file), { recursive: true });
  fs.writeFileSync(file, Buffer.concat([Buffer.from([137, 80, 78, 71, 13, 10, 26, 10]), chunk('IHDR', ihdr), chunk('IDAT', zlib.deflateSync(raw)), chunk('IEND', Buffer.alloc(0))]));
}
// Buchstaben: o Umriss, d/m/M/l Metall dunkel bis Glanzlicht, g/G/h Stein dunkel/mittel/hell, w Funkeln.
// Eigene Buchstaben je Bild stehen in dessen Palette (b/B Leder, f/F Feder).
const RING = [
  '................',
  '......owwo......',
  '.....ogGhwo.....',
  '....ogGGhhGo....',
  '....odgGGgdo....',
  '...odmoggomdo...',
  '..odMo....omdo..',
  '..oMo......odo..',
  '.oMlo......omdo.',
  '.oMlo......omdo.',
  '..oMo......odo..',
  '..odMo....omdo..',
  '...odMMmmMmdo...',
  '....oodddddo....',
  '......oooo......',
  '................'];
const AMULET = pendant => [
  '.d............d.',
  '.m............m.',
  '..d..........d..',
  '..m..........m..',
  '...d........d...',
  '...m........m...',
  '....d......d....',
  '.....dm..md.....',
  '......oMMo......',
  ...pendant];
const HEART = [
  '...oo....oo.....',
  '..ogGo..oGho....',
  '.ogGGGooGhwho...',
  '.ogGGGGGGGhho...',
  '..ogGGGGGGGo....',
  '...oggGGGgo.....',
  '.....oggo.......'].map(r => '.' + r.slice(0, 15));
const DROP = [
  '......oMMo......',
  '.....odhwho.....',
  '....odGhhGdo....',
  '....oGGGGGgo....',
  '....ogGGGGgo....',
  '.....oggggo.....',
  '......oooo......'];
const FLAME = [
  '......omMo......',
  '.....ohwGo......',
  '....ohGwGGo.....',
  '....oGGhGGo.....',
  '....ogGGGgo.....',
  '.....oggggo.....',
  '......oooo......'];
const SWORD = [
  '......oMMo......',
  '.....oMlwMo.....',
  '....oMwGGlMo....',
  '....oMGhhGMo....',
  '....omgGGgmo....',
  '.....ommmmo.....',
  '......oooo......'];
const EMPTY = '................';
const BELT = buckle => [EMPTY, EMPTY, EMPTY, EMPTY, 'oooooooooooooooo', ...buckle, 'oooooooooooooooo', EMPTY, EMPTY, EMPTY, EMPTY];
const BUCKLE = [
  'BbBBbBoMMMMMoBbB',
  'bBBbBBoMoooMoBBb',
  'BBbBBBoMo.oMbBBB',
  'bBBBbBoMoooMoBbB',
  'BbBBBboMMMMMoBBb',
  'bbbbbbodddddobbb'];
const FEATHER_BUCKLE = [
  'BbBBbfFoMMMoBBbB',
  'bBBbffFoMlMobBBb',
  'BBbfFFoMoMoBbBBB',
  'bBfFFoBoMMMobBbB',
  'BffFoBbBodoBBBBb',
  'bfFobbbbbbbbbbbb'];
const ROPE_BUCKLE = [
  'BbBBbBBoMMMoBbBB',
  'bBBbBBoMo.oMoBBb',
  'BBbBBBoMo.oMoBBB',
  'bBBBbBoMo.oMobBb',
  'BbBBBbBoMMMoBBBb',
  'bbbbbbbbodobbbbb'];
const CHARM = face => [EMPTY, '.......oo.......', '......oMMo......', '.......oo.......', '.....oooooo.....',
  ...face, '.....oooooo.....', EMPTY, EMPTY, EMPTY, EMPTY].slice(0, 16);
const RUNE_FACE = [
  '....ogGGGGgo....',
  '...ogGGwwGGgo...',
  '...oGGGwwGGGo...',
  '...owwwwwwwwo...',
  '...oGGGwwGGGo...',
  '...ogGGwwGGgo...'];
const CLOUD_FACE = [
  '....ohhhhhho....',
  '...ohhwwhhhho...',
  '...ohwwwwhGGo...',
  '...ohhwwhhhGo...',
  '...oGhhhhhGGo...',
  '...ogGGhhGGgo...'];
const MOON_FACE = [
  '....ogGGGGgo....',
  '...ogGGhhhGgo...',
  '...oGGhwoooGo...',
  '...oGhwoooGGo...',
  '...oGGhwoooGo...',
  '...ogGGhhhGgo...'];
const KEY = [
  EMPTY,
  '..oooo..........',
  '.odMMdo.........',
  'odMllMdo........',
  'oMlo.oMo........',
  'oMo..oMo........',
  'odMooMdo........',
  '.odMMdMdo.......',
  '..oooodMdo......',
  '.......odMdo....',
  '........odMdoo..',
  '.........odMMdo.',
  '.........oMdoMo.',
  '........odo.oo..',
  '.........o......',
  EMPTY];
const GOLD = { o: '3a2608', d: '7a5210', m: 'b8861c', M: 'e8b836', l: 'fff0a0' };
const SILVER = { o: '2c2f36', d: '5a606c', m: '8c94a2', M: 'c4ccd8', l: 'ffffff' };
const IRON = { o: '1e1e22', d: '44464c', m: '6e7078', M: 'a2a4ac', l: 'dcdee4' };
const DARK = { o: '0e0c12', d: '2a2632', m: '4a4456', M: '7a7090', l: 'b8acd0' };
const gem = (g, G, h) => ({ g, G, h, w: 'ffffff' });
const items = {
  ring_of_strength: [RING, { ...GOLD, ...gem('6a0c0c', 'c42820', 'ff7a6a') }],
  ring_of_haste: [RING, { ...SILVER, ...gem('0c5a48', '28b88e', '9cffd8') }],
  ring_of_fortune: [RING, { ...GOLD, ...gem('125a12', '36a836', 'a6ff8a') }],
  ring_of_the_miner: [RING, { ...IRON, ...gem('0c3a5a', '2a7cc0', '9ad6ff') }],
  ring_of_reach: [RING, { ...SILVER, ...gem('3a0c5a', '8a34cc', 'dcaaff') }],
  amulet_of_life: [AMULET(HEART), { ...GOLD, ...gem('6a0c28', 'd42c5a', 'ffa4c0') }],
  amulet_of_the_deep: [AMULET(DROP), { ...SILVER, ...gem('0c2c6a', '2a6ed4', 'a4d4ff') }],
  amulet_of_embers: [AMULET(FLAME), { ...GOLD, ...gem('8a2a04', 'ee6a10', 'ffd870') }],
  fencers_amulet: [AMULET(SWORD), { ...SILVER, ...gem('5a4a08', 'd4b830', 'fff2a0') }],
  feather_belt: [BELT(FEATHER_BUCKLE), { ...SILVER, b: '8a6a44', B: 'b08a5c', f: 'd8d4cc', F: 'ffffff' }],
  giants_belt: [BELT(BUCKLE), { ...GOLD, b: '3e2410', B: '6a3e1c' }],
  climbers_belt: [BELT(ROPE_BUCKLE), { ...IRON, b: '4a5a22', B: '748a3a' }],
  talisman_of_healing: [CHARM(RUNE_FACE), { ...GOLD, ...gem('2a5a22', '4e8a3e', '8ac476'), w: 'ffd6e4' }],
  talisman_of_clouds: [CHARM(CLOUD_FACE), { ...SILVER, ...gem('6a8aa8', '9cb8d4', 'dceaf6') }],
  talisman_of_shadows: [CHARM(MOON_FACE), { ...DARK, ...gem('16121e', '2e2640', '6a5a8e'), w: 'c8bce8' }],
  dungeon_key: [KEY, { ...IRON, d: '2e3040', m: '50546e', M: '8a8eb0', l: 'd0d4f0' }],
};
// Ritterklinge: breite Klinge mit blauer Hohlkehle, weit ausladende Parierstange, runder Knauf.
// Gezeichnet entlang der Diagonale: u = Länge (Griff unten links, Spitze oben rechts), v = Breite.
items.knight_blade = [Array.from({ length: 16 }, (_, y) => Array.from({ length: 16 }, (_, x) => {
  const u = x - y, v = x + y - 15;
  if (u >= -2 && u <= 13) {
    const w = u >= 11 ? 0 : 1;
    if (Math.abs(v) <= w) return v < 0 ? 'l' : v > 0 ? 'd' : (u >= 11 ? 'l' : 'f');
    if (Math.abs(v) === w + 1) return 'o';
  }
  if (u >= -4 && u <= -3 && Math.abs(v) <= 4) return Math.abs(v) === 4 ? 'O' : v < 0 ? 'G' : 'g';
  if (u >= -9 && u <= -5) return v === 0 ? (u % 2 ? 'b' : 'B') : Math.abs(v) === 1 ? 'O' : '.';
  if (u >= -12 && u <= -10 && Math.abs(v) <= 1) return u === -12 || Math.abs(v) === 1 ? 'O' : 'G';
  return '.';
}).join('')), { o: '24262e', l: 'd4d8e2', f: '4a7ab8', d: '6c7080', O: '3a2608', g: 'b8861c', G: 'e8b836', b: '5a3418', B: '7a4a24' }];
for (const [name, [rows]] of Object.entries(items)) {
  if (rows.length !== 16 || rows.some(r => r.length !== 16)) throw new Error('Bild nicht 16x16: ' + name);
}
for (const [name, [rows, pal]] of Object.entries(items)) writePng(path.join(OUT, name + '.png'), rows, pal);
console.log('Texturen:', Object.keys(items).length);

// ---------- Inventar: Artefakt-Leiste im Vanilla-Stil und Umrisse für leere Slots ----------
const GUI = path.join(__dirname, '..', 'src', 'main', 'resources', 'assets', 'lostchapters', 'textures', 'gui');
{
  const W = 26, H = 98, TW = 32, TH = 128, rows = [];
  for (let y = 0; y < TH; y++) {
    let r = '';
    for (let x = 0; x < TW; x++) {
      if (x >= W || y >= H) { r += '.'; continue; }
      const cx = Math.min(x, W - 1 - x), cy = Math.min(y, H - 1 - y);
      let c;
      if (cx + cy < 2) c = '.';
      else if (cx === 0 || cy === 0 || (cx === 1 && cy === 1)) c = 'k';
      else {
        const hi = x <= 2 || y <= 2, lo = x >= W - 3 || y >= H - 3;
        c = hi && lo ? 'g' : hi ? 'w' : lo ? 's' : 'g';
        const i = Math.floor((y - 4) / 18), sx = x - 4, sy = y - 4 - i * 18;
        if (i >= 0 && i < 5 && sx >= 0 && sx < 18 && sy >= 0 && sy < 18) {
          if ((sx === 17 && sy === 0) || (sx === 0 && sy === 17)) c = 'm';
          else if (sx === 0 || sy === 0) c = 'd';
          else if (sx === 17 || sy === 17) c = 'w';
          else c = 'm';
        }
      }
      r += c;
    }
    rows.push(r);
  }
  writePng(path.join(GUI, 'artifact_panel.png'), rows, { k: '000000', w: 'ffffff', g: 'c6c6c6', s: '555555', d: '373737', m: '8b8b8b' });
}
const SLOT_ICONS = {
  amulet: [
    '................', '...o........o...', '...o........o...', '....o......o....', '....o......o....', '.....o....o.....',
    '.....o....o.....', '......o..o......', '.......oo.......', '......oooo......', '.....oo..oo.....', '.....o....o.....',
    '.....oo..oo.....', '......oooo......', '................', '................'],
  ring: [
    '................', '................', '.......oo.......', '......o..o......', '.......oo.......', '.....oooooo.....',
    '....oo....oo....', '...oo......oo...', '...o........o...', '...o........o...', '...oo......oo...', '....oo....oo....',
    '.....oooooo.....', '................', '................', '................'],
  belt: [
    '................', '................', '................', '................', '................', 'oooooo....oooooo',
    '.....oooooo.....', 'ooooo.o..o.ooooo', 'ooooo.o..o.ooooo', '.....oooooo.....', 'oooooo....oooooo', '................',
    '................', '................', '................', '................'],
  charm: [
    '................', '.......oo.......', '......o..o......', '.......oo.......', '......oooo......', '.....o....o.....',
    '....o......o....', '....o..oo..o....', '....o.o..o.o....', '....o..oo..o....', '....o......o....', '.....o....o.....',
    '......oooo......', '................', '................', '................'],
};
for (const [kind, rows] of Object.entries(SLOT_ICONS)) {
  if (rows.length !== 16 || rows.some(r => r.length !== 16)) throw new Error('Slot-Bild nicht 16x16: ' + kind);
  writePng(path.join(GUI, 'sprites', 'container', 'slot', kind + '.png'), rows, { o: '373737' });
}
console.log('Inventar-Grafik geschrieben');
