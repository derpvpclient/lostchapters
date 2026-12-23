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
// Rittergroßschwert (Kennung knight_blade), passend zur Runenklinge des Gruftritters: breite helle Klinge mit dunkler
// Rinne voller Seelenrunen, goldene Parierstange mit aufgebogenen Enden, Ledergriff, Knauf mit Seelenstein.
// p/o Umriss Klinge (Lichtseite/Schattenseite), W L m d Stahl, c Rinne, r R Runen, H G g Gold, n N Umriss Gold,
// B b k Leder, K Umriss Leder, s S Seelenstein.
items.knight_blade = [[
  '............ppp.',
  '...........pWLLo',
  '..........pWLLmo',
  '.........pWLcmdo',
  '........pWLRmdo.',
  '....n..pWLrmdo..',
  '...nHNpWLRmdo...',
  '..nGHpWLrmdo....',
  '...nGHLcmdo.....',
  '....nGGmdo......',
  '...KBBgGnn......',
  '..KBbkngGgN.....',
  '.KBBkK.ngN......',
  'NsGkK...N.......',
  'gSsN............',
  'ngN.............',
], { p: '3c4660', o: '1e2232', W: 'eef2f8', L: 'b8c2d4', m: '7e8aa2', d: '56607a', c: '1a2a3a', r: '2aa8c0', R: '7af0ff',
  H: 'f8dc7c', G: 'e0aa3a', g: 'a8701e', n: '7a4a14', N: '4a2808', B: '7a4a26', b: '553018', k: '361c0e', K: '1e1008', S: 'c8fcff', s: '2aa8c0' }];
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

// ---------- RGBA-Schreiber (Gruftritter-Textur selbst: tools/knight-designs.js) ----------
function writeRgba(file, w, h, px) {
  const raw = Buffer.alloc((w * 4 + 1) * h);
  for (let y = 0; y < h; y++) for (let x = 0; x < w; x++) {
    const c = px[y * w + x]; if (!c) continue;
    const o = y * (w * 4 + 1) + 1 + x * 4;
    raw[o] = parseInt(c.slice(0, 2), 16); raw[o + 1] = parseInt(c.slice(2, 4), 16); raw[o + 2] = parseInt(c.slice(4, 6), 16); raw[o + 3] = 255;
  }
  const ihdr = Buffer.alloc(13); ihdr.writeUInt32BE(w, 0); ihdr.writeUInt32BE(h, 4); ihdr[8] = 8; ihdr[9] = 6;
  fs.mkdirSync(path.dirname(file), { recursive: true });
  fs.writeFileSync(file, Buffer.concat([Buffer.from([137, 80, 78, 71, 13, 10, 26, 10]), chunk('IHDR', ihdr), chunk('IDAT', zlib.deflateSync(raw)), chunk('IEND', Buffer.alloc(0))]));
}

// ---------- Bossleiste des Gruftritters: die Leiste ist ein Großschwert ----------
// Links Knauf mit Seelenstein, umwickelter Griff und goldene Parierstange, die Klinge trägt die Füllung, rechts die Spitze.
// Unter der Mitte hängt ein zerschlissenes Banner mit dem Topfhelm. Logisch 256 x 34 (Rahmen), 182 x 5 (Füllung, 8 Bilder),
// 5 x 9 (Spitze); gespeichert doppelt so groß.
{
  const BAR = path.join(__dirname, '..', 'src', 'main', 'resources', 'resourcepacks', 'storm_warden_bar', 'assets', 'lostchapters', 'textures', 'gui', 'sprites', 'boss_bar');
  const save = (name, w, h, fn) => {
    const px = new Array(w * 2 * h * 2).fill(null);
    for (let y = 0; y < h; y++) for (let x = 0; x < w; x++) {
      const c = fn(x, y); if (!c) continue;
      for (let dy = 0; dy < 2; dy++) for (let dx = 0; dx < 2; dx++) px[(y * 2 + dy) * w * 2 + x * 2 + dx] = c;
    }
    writeRgba(path.join(BAR, name + '.png'), w * 2, h * 2, px);
  };
  const OUT = '0c0d12', S = ['22262e', '3a414c', '5c6672', '8a94a0', 'c4ccd6'], G = ['3a2608', '7a5410', 'b8861c', 'e8b836', 'fff0a0'];
  const L = ['1e1208', '3a2414', '5a3a1e'], B = ['0e1628', '182844', '24406a', '345a92'], SOUL = ['2ab8c8', '7af0ff', 'e0ffff'];
  const blade = (x, y) => { // Klinge fx 32..215, Zeilen 7..15; Spitze bis fx 241
    let top = 7, bot = 15;
    if (x > 215) { const k = (x - 215) / 26; top = Math.round(7 + k * 4); bot = Math.round(15 - k * 4); }
    if (x < 32 || x > 241 || y < top || y > bot) return null;
    if (y === top || y === bot || x === 241) return OUT;
    if (x > 215) return y < 11 ? S[4 - (y - top > 0 ? 1 : 0)] : y === 11 ? S[3] : S[1];
    if (y === 8) return x % 23 === 5 ? S[4] : S[3];
    if (y === 14) return S[1];
    return '07080b'; // Rinne hinter der Füllung
  };
  const guard = (x, y) => { // Parierstange fx 25..33, Zeilen 0..23, Enden verbreitert
    if (x < 25 || x > 33 || y < 0 || y > 23) return null;
    const flare = y < 3 || y > 20 ? 0 : y < 5 || y > 18 ? 1 : 2;
    if (x < 25 + flare || x > 33 - flare) return null;
    if (x === 25 + flare || x === 33 - flare || y === 0 || y === 23) return OUT;
    if (y >= 9 && y <= 13 && x >= 28 && x <= 30) return x === 29 && y === 11 ? SOUL[2] : x === 29 || y === 11 ? SOUL[1] : SOUL[0];
    return x < 29 ? G[y < 12 ? 4 : 3] : x === 29 ? G[3] : G[y < 12 ? 2 : 1];
  };
  const grip = (x, y) => (x >= 11 && x <= 24 && y >= 8 && y <= 14 ? (y === 8 || y === 14 ? OUT : (x + y) % 3 === 0 ? L[0] : y < 11 ? L[2] : L[1]) : null);
  const pommel = (x, y) => { // runder Knauf um (6, 11)
    const d = Math.hypot(x - 6, y - 11);
    if (d > 5.4) return null;
    if (d > 4.5) return OUT;
    if (d < 2.0) return d < 1 ? SOUL[2] : SOUL[1];
    if (d < 2.8) return SOUL[0];
    return x + y < 17 ? G[4] : x + y < 19 ? G[3] : G[1];
  };
  const banner = (x, y) => { // Banner unter der Mitte, fx 115..135, Zeilen 15..33, Schwalbenschwanz
    const dx = x - 125;
    if (y < 15 || y > 33 || Math.abs(dx) > 10) return null;
    if (y > 28 && Math.abs(dx) < (y - 28) * 2) return null;
    if (y === 15 || y === 16) return Math.abs(dx) <= 10 ? (y === 15 ? OUT : G[2]) : null;
    if (Math.abs(dx) === 10 || (y > 28 && Math.abs(dx) === Math.ceil((y - 28) * 2))) return OUT;
    if (Math.abs(dx) === 9) return G[dx < 0 ? 3 : 1];
    if (y === 33) return OUT;
    // Topfhelm: Zeilen 19..27
    const hx = Math.abs(dx);
    if (y >= 19 && y <= 27 && hx <= 4) {
      if (y === 22 && hx >= 1 && hx <= 3) return hx === 2 ? SOUL[1] : OUT;
      if (y === 27) return hx <= 3 ? G[2] : null;
      if (y === 19 && hx === 4) return null;
      return hx === 0 ? S[4] : dx < 0 ? S[3] : S[2];
    }
    if (y >= 17 && y <= 18 && hx === 0) return SOUL[0];
    return (x + y * 3) % 7 === 0 ? B[1] : y < 24 ? B[dx < 0 ? 3 : 2] : B[2];
  };
  save('crypt_knight_frame', 256, 34, (x, y) => guard(x, y) || pommel(x, y) || grip(x, y) || banner(x, y) || blade(x, y));
  const FR = 8;
  const fill = (ramp, glint) => {
    const w = 182, h = 5, px = new Array(w * 2 * h * 2 * FR).fill(null);
    for (let fr = 0; fr < FR; fr++) for (let y = 0; y < h; y++) for (let x = 0; x < w; x++) {
      const g = (x - y * 2 - fr * 26 + 182 * 4) % 208;
      let c = ramp[y];
      if (g < 4) c = glint; else if (g < 8) c = ramp[Math.max(0, y - 1)];
      for (let dy = 0; dy < 2; dy++) for (let dx = 0; dx < 2; dx++) px[((fr * h + y) * 2 + dy) * w * 2 + x * 2 + dx] = c;
    }
    return px;
  };
  writeRgba(path.join(BAR, 'crypt_knight_progress.png'), 364, 10 * FR, fill(['bff4ff', '6fd8ea', '3aaec4', '1f8098', '12506a'], 'ffffff'));
  writeRgba(path.join(BAR, 'crypt_knight_progress_rage.png'), 364, 10 * FR, fill(['e8ffff', '7af0ff', '2ad0e8', '1496b8', '0a5a78'], 'ffffff'));
  for (const n of ['crypt_knight_progress', 'crypt_knight_progress_rage'])
    fs.writeFileSync(path.join(BAR, n + '.png.mcmeta'), JSON.stringify({ animation: { frametime: n.endsWith('rage') ? 2 : 3, width: 364, height: 10 } }, null, 2) + '\n');
  save('crypt_knight_tip', 5, 9, (x, y) => { // kleine Seelenflamme an der Kante
    const shape = ['..#..', '.##..', '.###.', '#####', '##o##', '#ooo#', '#oOo#', '.ooo.', '..#..'][y][x];
    return shape === '.' ? null : shape === '#' ? SOUL[0] : shape === 'o' ? SOUL[1] : SOUL[2];
  });
  console.log('Bossleiste gemalt');
}
