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
const EMPTY = '................';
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
// ---------- Artefakte ----------
// Jede Familie hat dieselbe Grundform (Reif, Kette, Gurt, Schnur), das Motiv obendrauf ist eigen.
// Licht oben links: q = Umriss auf der Lichtseite, o = Umriss im Schatten, d/m/M/l = Metall dunkel bis Glanz.
const over = (base, top) => base.map((r, y) => [...r].map((c, x) => (top[y] && top[y][x] !== '.' ? top[y][x] : c)).join(''));
const pad = (rows, at) => Array.from({ length: 16 }, (_, y) => rows[y - at] || EMPTY);
const BAND = pad([
  '....qqqooooo....',
  '..qqlMMMMmmmoo..',
  '.qlMoooooooomdo.',
  '.qMmo......omdo.',
  '.qMmo......omdo.',
  '.qmmo......oddo.',
  '.odmmo....omddo.',
  '..odmmMMMMmddo..',
  '...ooddddddoo...',
  '.....oooooo.....'], 6);
const ring = top => over(BAND, pad(top, 0));
const CHAIN = [
  '.M............m.',
  '.d............o.',
  '..M..........m..',
  '..d..........o..',
  '...M........m...',
  '...d........o...',
  '....M......m....'];
const BAIL = '.....dqlMoo.....';
const amulet = pendant => [...CHAIN, BAIL, ...pendant];
const CORD = ['......cCCc......', '.....C....c.....', '......C..c......', '.......cc.......'];
const charm = body => pad([...CORD, ...body], 0);

const GOLD = { q: '8a5a18', o: '5a3210', d: '9c5e12', m: 'd08c1e', M: 'f0c03c', l: 'fff0a0' };
const SILVER = { q: '5a6478', o: '343c4e', d: '62708a', m: '949eb4', M: 'c8d0de', l: 'f6f9ff' };
const IRON = { q: '50525c', o: '2c2d34', d: '4e5058', m: '787a84', M: 'a9abb4', l: 'dcdee6' };
const CORD_PAL = { c: '5a3a1e', C: '8a6236' };
const gem = (k, g, G, h, w) => ({ k, g, G, h, w });

const items = {
  // Siegelring: breite Goldplatte mit eckigem Rubin.
  ring_of_strength: [ring([
    EMPTY,
    '....qqqqoooo....',
    '...qlMMMMMMmo...',
    '...qMkkkkkkdo...',
    '...qMkwhGGkdo...',
    '...qMkhGGgkdo...',
    '...qmkGgggkdo...',
    '...qmkkkkkkdo...',
    '....oddddddo....']), { ...GOLD, ...gem('5a0a12', '9c1420', 'd8302c', 'ff7a5a', 'fff0d8') }],
  // Geflügelter Ring: Silberflügel links und rechts vom Türkis.
  ring_of_haste: [ring([
    EMPTY,
    EMPTY,
    '.qqq..kkkk..ooo.',
    'qlllMkwhGGkmmmdo',
    '.qqqlkhGGgkdooo.',
    '.qllMkGgggkmmdo.',
    '..qqqokkkkoooo..']), { ...SILVER, ...gem('0c4a40', '1a8a74', '30c4a0', '9cffe0', 'ffffff') }],
  // Kleeblatt aus vier Smaragden um einen Goldknopf.
  ring_of_fortune: [ring([
    EMPTY,
    '....kk....kk....',
    '...kwGk..khGk...',
    '...kGgkqokGgk...',
    '....kkqlMokk....',
    '....kkqMmokk....',
    '...khGkookhGk...',
    '...kGgk..kggk...',
    '....kk....kk....']), { ...GOLD, ...gem('0c4a1c', '1a8a34', '3cc454', '9cf08a', 'eaffd8') }],
  // Eisenreif mit einem rohen Erzbrocken voller Diamantsplitter.
  ring_of_the_miner: [ring([
    EMPTY,
    '.....qqqoo......',
    '....qtSSSSo.....',
    '...qtSwhSsSo....',
    '...qSSGgSSso....',
    '...qtSSSShGo....',
    '...osSSsSsgo....',
    '....ooooooo.....']), { ...IRON, t: 'b0aeac', S: '8a8886', s: '64625f', g: '1a8a90', G: '3ad6d0', h: 'a8fff2', w: 'ffffff' }],
  // Hoher Amethystsplitter, der weit über den Reif hinausragt.
  ring_of_reach: [ring([
    '.......k........',
    '......khk.......',
    '.....khGgk......',
    '.....kwGgk......',
    '.....khGgk......',
    '.....khGgk......',
    '....qlMMMdo.....']), { ...SILVER, ...gem('3a1260', '6a2aa0', 'a058dc', 'd8a8ff', 'ffffff') }],

  // Großes Herz in Goldfassung (Bossbeute).
  amulet_of_life: [amulet([
    '..qqqqq..ooooo..',
    '.qMMMMMqoMMMmmo.',
    '.qMwhGGMMGGGgmo.',
    '.qMhGGGGGGGGgmo.',
    '.qMGGGGGGGGggmo.',
    '..omGGGGGgggdo..',
    '....omGgggdo....',
    '......oddo......']), { ...GOLD, ...gem('6a0a24', 'a0143c', 'e0345a', 'ff8aa0', 'fff0f4') }],
  // Muschel mit Perle.
  amulet_of_the_deep: [amulet([
    '.....nnnnnn.....',
    '...ntsttSSsSn...',
    '..nttstxxSsSSn..',
    '.ntstsxwPxsSsSn.',
    '.nSstSxPpxSsSsn.',
    '..nSstsxxsSsSn..',
    '....nSsSSsSn....',
    '...ntSnnnnsSn...']), { ...SILVER, n: '123a4a', s: '1e5a6e', S: '3a8ea0', t: '7ccad0', x: '6a6080', p: 'b8b0cc', P: 'eae6f4', w: 'ffffff' }],
  // Flackernde Flamme in Goldkrallen.
  amulet_of_embers: [amulet([
    '....k...k..k....',
    '...kGk.kGk.kk...',
    '...kGkkhGkkGk...',
    '...kGGhwhGGgk...',
    '...kGhwwhGggk...',
    '..qMkGhhhGgkdo..',
    '..qlMkggggkmdo..',
    '...qqMMMmmooo...']), { ...GOLD, ...gem('8a2a06', 'c84a0c', 'f07c18', 'ffc840', 'fff4b0') }],
  // Zwei gekreuzte Degen, Griffe oben an der Kette.
  fencers_amulet: [amulet([
    '.....qA..Ao.....',
    '......bqob......',
    '....qaAAAaao....',
    '.....odlMmo.....',
    '....qdMoolmo....',
    '...qdMo..olmo...',
    '..qdMo....olmo..',
    '..oo........oo..']), { ...SILVER, a: 'b8861c', A: 'f0c03c', b: '6a3e1c' }],

  // Großer Goldschnalle auf dunklem Leder.
  giants_belt: [pad([
    '...qqqqqooooo...',
    '...qlMMMMMMmo...',
    '...qMmmmmmmdo...',
    'xxxqMmooooddoxx.',
    'xeeqMmBbbBddoeex',
    'xsBqMmblMbddoBsx',
    'xbbqMmbMmbddobbx',
    'xnnqMmnnnnddonx.',
    'xxxqmmmmmmddox..',
    '...qmdddddddo...',
    '...oooooooooo...'], 2), { ...GOLD, x: '2a1608', n: '4a2a12', b: '6a3e1c', B: '8a5428', e: 'a86e3a', s: 'c08a50' }],
  // Helles Leder, zwei Federn hängen herab.
  feather_belt: [pad([
    '.........qqqooo.',
    'xxxxxxxxxqlMMmox',
    'xeeeeeeeeqMeedox',
    'xBsBBsBBsqMBsdox',
    'xbbbbbbbbqMbbdox',
    'xnnnnnnnnqmnndox',
    'xxxxxxxxxqmdddox',
    '.yvy.yvy.oooooo.',
    'yFvfyFvfy.......',
    'yFvfyyFvfy......',
    'yvfy.yFvfy......',
    'yvgy..yFvfy.....',
    'ygy...ygvgy.....',
    '.y.....yyy......'], 2), { ...SILVER, x: '5a3c1e', n: '8a6234', b: 'a87c46', B: 'c49a5e', e: 'dcb87a', s: 'f0d8a0', y: '5e554a', v: 'a89c84', F: 'ffffff', f: 'd6d0c4', g: '6a5e50' }],
  // Grüner Gurt mit Karabiner und Seilrolle.
  climbers_belt: [pad([
    'xxxxxxxxxxxxxxxx',
    'xeeeeeeeeeeeeeex',
    'xBBBBBBBBBBBBBBx',
    'xbbbbbbbbbbbbbbx',
    'xnnnnnnnnnnnnnnx',
    'xxxxxxxxxxxxxxxx',
    '..ruRr...qMo....',
    '.rRrrRr.qlMMo...',
    'rRr..rRrqM..mo..',
    'rRr..rRrqM...o..',
    '.rRrrRr.qM..mo..',
    '..rRRr..qlMmdo..',
    '.........oooo...'], 3), { ...IRON, x: '2a3410', n: '485a1e', b: '687e2c', B: '8aa03e', e: 'a8bc5a', r: '6a4a24', R: 'a07a40', u: 'd0aa66' }],

  // Goldenes Henkelkreuz mit Jadestein (Bossbeute).
  talisman_of_healing: [charm([
    '......qqoo......',
    '.....qlMMmo.....',
    '....qlMwhMdo....',
    '....qMmhGmdo....',
    '....qMmGgmdo....',
    '..qqqlMmmmdooo..',
    '.qlMMMMMMMMmmmo.',
    '.qMmmmmmmmmdddo.',
    '..oooqMmmdoooo..',
    '.....qMmmdo.....',
    '.....qMmmdo.....',
    '.....qooooo.....']), { ...GOLD, ...CORD_PAL, ...gem('0c4a24', '1a7a3a', '3ab85a', '8ae8a0', 'e8fff0') }],
  // Wolke (Bossbeute).
  talisman_of_clouds: [charm([
    '......qqqo......',
    '.....qllllo.....',
    '..qqqlllllMo....',
    '.qlllqllllMooo..',
    '.qllllllMMqMMmo.',
    'qlllllllMMMMMMmo',
    'qMlllMMMMMMMmmdo',
    '.qMMMMMMMMmmmdo.',
    '..odmmmdddmmdo..',
    '...ooo.oooooo...']), { q: '7088a8', o: '4a5e80', d: '8ea4c4', m: 'b4c6dc', M: 'dce6f2', l: 'ffffff', ...CORD_PAL }],
  // Dunkle Mondsichel mit Stern.
  talisman_of_shadows: [charm([
    '......qqqqo.....',
    '....qqlMMmoo....',
    '...qlMMmoo......',
    '..qlMmmo........',
    '..qMmdo.....w...',
    '.qMmdo.....wlw..',
    '.qMmdo......w...',
    '..omddo.........',
    '..odmmmo........',
    '...oddmmoo......',
    '....ooddddoo....',
    '......ooooo.....']), { q: '3a2c50', o: '140e1c', d: '2e2442', m: '4a3a66', M: '6e5a94', l: 'a890d0', w: 'e0d0ff', ...CORD_PAL }],
  dungeon_key: [KEY, { o: '1e1e22', d: '2e3040', m: '50546e', M: '8a8eb0', l: 'd0d4f0' }],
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

// ---------- Inventar: Umrisse für leere Artefakt-Slots ----------
const GUI = path.join(__dirname, '..', 'src', 'main', 'resources', 'assets', 'lostchapters', 'textures', 'gui');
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
