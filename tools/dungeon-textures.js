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
  const w = 16, h = 16, raw = Buffer.alloc((w * 4 + 1) * h);
  rows.forEach((row, y) => [...row].forEach((ch, x) => {
    const c = pal[ch]; if (!c) return;
    const o = y * (w * 4 + 1) + 1 + x * 4;
    raw[o] = parseInt(c.slice(0, 2), 16); raw[o + 1] = parseInt(c.slice(2, 4), 16); raw[o + 2] = parseInt(c.slice(4, 6), 16); raw[o + 3] = 255;
  }));
  const ihdr = Buffer.alloc(13); ihdr.writeUInt32BE(w, 0); ihdr.writeUInt32BE(h, 4); ihdr[8] = 8; ihdr[9] = 6;
  fs.mkdirSync(path.dirname(file), { recursive: true });
  fs.writeFileSync(file, Buffer.concat([Buffer.from([137, 80, 78, 71, 13, 10, 26, 10]), chunk('IHDR', ihdr), chunk('IDAT', zlib.deflateSync(raw)), chunk('IEND', Buffer.alloc(0))]));
}
// o = Umriss, m/M/l = Metall dunkel/mittel/hell, g/G/w = Stein dunkel/mittel/Glanz
const RING = [
  '................',
  '................',
  '......gGGg......',
  '.....gGwwGg.....',
  '.....oGGGGo.....',
  '....mMoggoMm....',
  '...mMl.oo.lMm...',
  '..mMl......lMm..',
  '..mM........Mm..',
  '..mM........Mm..',
  '..mMl......lMm..',
  '...mMl....lMm...',
  '....mMMllMMm....',
  '.....mmmmmm.....',
  '................',
  '................'];
const AMULET = [
  '..m..........m..',
  '..M..........M..',
  '...m........m...',
  '...M........M...',
  '....m......m....',
  '....M......M....',
  '.....m....m.....',
  '......mMMm......',
  '.....oMllMo.....',
  '....oMgGGgMo....',
  '....mgGwwGgm....',
  '....mgGGwGgm....',
  '....mggGGggm....',
  '.....mggggm.....',
  '......mMMm......',
  '................'];
const BELT = [
  '................',
  '................',
  '................',
  '................',
  '................',
  'bBBBBBmMMMmBBBBB',
  'bBbBBBMllM.MbBBb',
  'BBBBBBMl.MMMBBBB',
  'BBbBBBMl.lMbBbBB',
  'bbbbbbMMMMMbbbbb',
  '................',
  '................',
  '................',
  '................',
  '................',
  '................'];
const CHARM = [
  '................',
  '.......mm.......',
  '......m..m......',
  '.......mm.......',
  '.....oooooo.....',
  '....ogGGGGgo....',
  '...ogGGwGGGgo...',
  '...oGGwwwGGGo...',
  '...oGGGwGGGGo...',
  '...oGGwGwGGgo...',
  '...ogGGGGGggo...',
  '....oggGggggo...',
  '.....oooooo.....',
  '................',
  '................',
  '................'];
const KEY = [
  '................',
  '................',
  '..mmmm..........',
  '.mMllMm.........',
  '.Ml..lM.........',
  '.Ml..lM.........',
  '.mMllMm.........',
  '..mMMmMm........',
  '.......Mm.......',
  '........Mm......',
  '.........MmM....',
  '..........Mml...',
  '.........mMm....',
  '..........m.....',
  '................',
  '................'];
const GOLD = { o: '4a3410', m: '8a6214', M: 'd9a227', l: 'fbe37a' };
const SILVER = { o: '3c3f47', m: '6b7280', M: 'aab2bd', l: 'eef2f6' };
const IRON = { o: '2e2e2e', m: '5a5a5a', M: '8e8e8e', l: 'd0d0d0' };
const gem = (d, m, w) => ({ g: d, G: m, w });
const items = {
  ring_of_strength: [RING, { ...GOLD, ...gem('7a1010', 'c8302a', 'ff9a8a') }],
  ring_of_haste: [RING, { ...SILVER, ...gem('1d6b5a', '3fbf9b', 'b4ffe6') }],
  ring_of_fortune: [RING, { ...GOLD, ...gem('1f6b1f', '45b845', 'c4ffb0') }],
  amulet_of_life: [AMULET, { ...GOLD, ...gem('7a1030', 'd8325e', 'ffb0c8') }],
  amulet_of_the_deep: [AMULET, { ...SILVER, ...gem('103a7a', '2f7bd8', 'a8d8ff') }],
  amulet_of_embers: [AMULET, { ...GOLD, ...gem('8a3a08', 'f07a18', 'ffe08a') }],
  feather_belt: [BELT, { ...SILVER, b: 'c8c0ae', B: 'efe9dc' }],
  giants_belt: [BELT, { ...IRON, b: '4a2c14', B: '7a4a24' }],
  talisman_of_healing: [CHARM, { o: '2e3a2a', m: '8a6214', ...gem('4f6b48', '7fa070', 'f4c2d6') }],
  dungeon_key: [KEY, { ...IRON, m: '3a3a46', M: '6d6f86', l: 'b9bdd8' }],
};
for (const [name, [rows, pal]] of Object.entries(items)) writePng(path.join(OUT, name + '.png'), rows, pal);
console.log('Texturen:', Object.keys(items).length);
