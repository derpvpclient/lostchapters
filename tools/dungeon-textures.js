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
// Schlicht wie Vanilla: klare Form, wenige Töne, ein Merkmal. Jede Familie teilt die Grundform (Reif, Kette, Gurt, Schnur).
// Licht oben links: q = Umriss auf der Lichtseite, o = Umriss im Schatten, d/m/M/l = Metall dunkel bis Glanz.
const over = (base, top) => base.map((r, y) => [...r].map((c, x) => (top[y] && top[y][x] !== '.' ? top[y][x] : c)).join(''));
const pad = (rows, at) => Array.from({ length: 16 }, (_, y) => rows[y - at] || EMPTY);
const HOOP = pad([
  '.....qqqqoo.....',
  '....qlMMMMmo....',
  '...qlMddddmdo...',
  '..qlMd....dmdo..',
  '..qMd......mdo..',
  '..qMd......mdo..',
  '..qMd......mdo..',
  '..qmmM....Mmdo..',
  '...qmmMMMMmdo...',
  '....odmmmddo....',
  '.....oooooo.....'], 5);
const ring = top => over(HOOP, pad(top, 0));
// Geschlossene Kette, daran der Anhänger ab Zeile 6.
const CHAIN = pad([
  '.....dMlMMd.....',
  '...lM......md...',
  '..M..........m..',
  '..l..........d..',
  '..M..........m..',
  '...d........d...',
  '....Ml....md....',
  '......dMMd......'], 0);
const amulet = (pendant, at = 7) => over(CHAIN, pad(pendant, at));
// Gurt als Schlaufe von schräg oben: hinten innen dunkel, vorn hell.
const STRAP = [
  '...xxxxxxxxxx...',
  '.xxnnnnnnnnnnxx.',
  'xBnxxxxxxxxxxnbx',
  'xBx..........xbx',
  'xBbxx......xxbnx',
  'xeBBbxxxxxxbbbnx',
  'xeeBBBBBBBBBbbnx',
  '.xeeeeeBBBBbbnx.',
  '..xxbbbbbbbnxx..',
  '....xxxxxxxx....'];
const belt = (at, top) => over(pad(STRAP, at), pad(top, 0));
const CORD = ['......cCCc......', '.....C....c.....', '.....C....c.....', '......C..c......', '.......Cc.......'];
const charm = body => over(pad(CORD, 0), pad(body, 4));

const GOLD = { q: '8a4a10', o: '752802', d: 'b26411', m: 'd6900f', M: 'f0bc2a', l: 'fdf27a' };
const SILVER = { q: '5a6478', o: '343c4e', d: '7a869e', m: 'a2adc2', M: 'cfd7e4', l: 'ffffff' };
const IRON = { q: '55565c', o: '35353b', d: '6e6f76', m: '96979e', M: 'c0c1c7', l: 'ececf0' };
const COPPER = { q: '8a4630', o: '5a2a1c', d: '9c4a30', m: 'c06a45', M: 'e08a60', l: 'fbc09a' };
const CORD_PAL = { c: '5a3a1e', C: '8a6236' };
const gem = (k, g, G, h, w) => ({ k, g, G, h, w });

const items = {
  // Goldring mit großem rundem Rubin.
  ring_of_strength: [ring([
    EMPTY,
    '.....kkkkkk.....',
    '....khhGGGgk....',
    '....khwGGGgk....',
    '....kGGGGggk....',
    '....qGGGgggo....',
    '....qlkkkkmo....']), { ...GOLD, ...gem('5a0a12', '9c1420', 'd8302c', 'ff7a5a', 'fff0d8') }],
  // Silberring, vom Türkis gehen zwei Flügel nach oben weg.
  ring_of_haste: [ring([
    EMPTY,
    '.qq..........oo.',
    '.qlqq......oomo.',
    '.qMllq.kk.oMMmo.',
    '..qMMlkhGkMMmo..',
    '...qqMkGgkmoo...',
    '.....qkggko.....']), { ...SILVER, ...gem('0c4a40', '1a8a74', '30c4a0', '9cffe0', 'ffffff') }],
  // Goldring mit vierblättrigem Kleeblatt.
  ring_of_fortune: [ring([
    '....kkk..kkk....',
    '...khhGkkhGgk...',
    '...khGGkkGGgk...',
    '....kkGhGgkk....',
    '...khGGkkGGgk...',
    '...kGGgkkGggk...',
    '....kkk..kkk....']), { ...GOLD, ...gem('0c4a1c', '1a8a34', '3cc454', '9cf08a', 'eaffd8') }],
  // Eisenring mit geschliffenem Diamanten.
  ring_of_the_miner: [ring([
    '.....kkkkkk.....',
    '....khwhhGGk....',
    '...khhGGGGGgk...',
    '...kkhhGGggkk...',
    '....kkhGggkk....',
    '.....kkGgkk.....',
    '......kkkk......']), { ...IRON, ...gem('0c4a4a', '1a9a98', '4aedd9', 'a8fff2', 'ffffff') }],
  // Silberring mit hohem Amethystsplitter.
  ring_of_reach: [ring([
    '........kk......',
    '.......kwhk.....',
    '......khhGk.....',
    '......khGgk.....',
    '.....khGGgk.....',
    '.....khGgk......',
    '.....qkkkko.....']), { ...SILVER, ...gem('3a1a6a', '7a4ab8', 'a878e8', 'dcb8ff', 'fff4ff') }],
  // Kupferring mit einer kleinen Trommel (Donnergott).
  drum_ring: [ring([
    '.....pppppp.....',
    '....pwwhhhhp....',
    '...oppppppppo...',
    '...qMwmMwmMwo...',
    '...qwmMwmMwmo...',
    '...qmmmmmmddo...',
    '....oooooooo....']), { ...COPPER, p: '9a8458', h: 'e0cfa4', w: 'fff4d4' }],

  // Knochenreif mit einem Tropfen Lauge (Leviathan).
  brine_ring: [ring([
    '.......kk.......',
    '......khgk......',
    '.....khGGgk.....',
    '....khwGGGgk....',
    '....kGGGGGgk....',
    '....kgGGGggk....',
    '.....kkkkkk.....']), { q: '8a7c60', o: '54492f', d: 'a89a78', m: 'cbbf9c', M: 'e6dcc0', l: 'fffaea', ...gem('0e5a56', '1c9088', '3cc8b8', '9cf4e4', 'ffffff') }],

  // Rotes Herz mit schmalem Goldrand (Bossbeute).
  amulet_of_life: [amulet([
    '...llll..MMMM...',
    '..lGhhGllGGGgm..',
    '..lGhwGGGGGGgm..',
    '..MGhGGGGGGGgd..',
    '..MGGGGGGGGggd..',
    '...mGGGGGGggd...',
    '....mGGGGggd....',
    '.....dggggo.....',
    '......oooo......']), { ...GOLD, ...gem('6a0a24', 'a81430', 'e02c40', 'ff8a90', 'ffffff') }],
  // Muschel mit Perle.
  amulet_of_the_deep: [amulet([
    '.....nnnnnn.....',
    '...nnTtsTSnnn...',
    '..nTTsTTsSSsSn..',
    '..nTtsTtsSSsSn..',
    '..nTtsTtsSSsSn..',
    '...nTtsTsSsSn...',
    '....nTsTsSsn....',
    '...nnnpPxnnnn...',
    '......nnnn......']), { ...SILVER, n: '14384e', s: '226280', S: '3a94ac', t: '62bcc6', T: 'a0e6e2', x: '7a7494', p: 'd6d0e6', P: 'ffffff' }],
  // Eine einzelne Flamme in goldener Schale.
  amulet_of_embers: [amulet([
    '.......kkk......',
    '......kGGk......',
    '.....kGhGk.k....',
    '....kGhhGkkGk...',
    '....kGhwhGGGk...',
    '....kGhwwhGgk...',
    '...lMkGhhGkmd...',
    '...oMMkggkmdo...',
    '....oooooooo....']), { ...GOLD, ...gem('9a2a06', 'd8540c', 'f88c1c', 'ffd048', 'fffad0') }],
  // Kleiner Degen, Spitze nach unten.
  fencers_amulet: [amulet([
    '......qbbo......',
    '......qnbo......',
    '...ggggAAggge...',
    '...eGeelMeeGe...',
    '......qlmo......',
    '......qlmo......',
    '......qlmo......',
    '......qMdo......',
    '.......qo.......']), { ...SILVER, A: 'fdf27a', G: 'fdf27a', g: 'f0bc2a', e: '9a5410', b: '8a5428', n: '5a3216' }],

  // Dunkles Leder mit riesiger Goldschnalle.
  giants_belt: [belt(2, pad([
    '...qqqqqqqooo...',
    '...qlMMMMMMmo...',
    '...qMoooooomo...',
    '...qMoBBbbdmo...',
    '...qMoBlMmmmo...',
    '...qMoBbbbdmo...',
    '...qmddddddmo...',
    '...qmmmmmmmdo...',
    '...oooooooooo...'], 5)), { ...GOLD, x: '32180a', n: '4e2c14', b: '6e401e', B: '8c5830', e: 'ae7644' }],
  // Helles Leder, silberne Schnalle, zwei weiße Federn.
  feather_belt: [belt(0, pad([
    '......qqqo......',
    '......qMmo......',
    '......qemo......',
    '......qMdo......',
    '..yy..oooo.yy...',
    '.yFFy.....yFFy..',
    '.yFfy.....yFfy..',
    '.yFfvy....yFfvy.',
    '..yFvy.....yFvy.',
    '...yvy......yvy.',
    '....y........y..'], 5)), { ...SILVER, x: '5a3c1e', n: '8a6234', b: 'b08650', B: 'cfa468', e: 'ecc88c', y: '5c6070', v: 'b4b8c8', F: 'ffffff', f: 'e6e6ee' }],
  // Grüner Gurt, daran ein Karabiner und eine Seilschlinge.
  climbers_belt: [belt(0, pad([
    '......qqqo......',
    '......qMmo......',
    '......qemo......',
    '......qMdo......',
    '..rrrroooooooo..',
    '.ruuRRr..qlMmo..',
    '.uRr.rR..qM.mo..',
    '.uR...R..qM.mo..',
    '.RRr.rR..qM.mo..',
    '.rRRRRr..qmmdo..',
    '..rrrr....ooo...'], 5)), { ...IRON, x: '2c3a14', n: '45591f', b: '61802c', B: '7fa23c', e: 'a4c45a', r: '6a4a24', R: 'a87c40', u: 'd8b46e' }],

  // Goldenes Henkelkreuz mit Jadestein (Bossbeute).
  talisman_of_healing: [charm([
    '.....qqqqoo.....',
    '....qlMMMMmo....',
    '....qMq..omo....',
    '....qMo..qmo....',
    '....qmMooMdo....',
    '..qqqqkhGkoooo..',
    '..qlMMkGgkmmdo..',
    '..qmmmkkkkdddo..',
    '..ooooqMmooooo..',
    '......qMmo......',
    '.....qlMmdo.....',
    '.....oooooo.....']), { ...GOLD, ...CORD_PAL, ...gem('0c4a24', '1a8a3e', '3cc45c', 'a8f4b0', 'e8fff0') }],
  // Wolke (Bossbeute).
  talisman_of_clouds: [charm([
    EMPTY,
    '......qqqq......',
    '.....qllllqoo...',
    '..qqqlllllMMmo..',
    '.qlllqlllMMMMo..',
    'qlllllMlMMMMqoo.',
    'qllllMMMMMMMMMmo',
    'qMMMMMMqmMMMmmdo',
    '.oddmmmmddmmddo.',
    '..ooooo.oooooo..']), { q: '8ea2c0', o: '5a7098', d: '9cb2d0', m: 'bccde2', M: 'e2ebf5', l: 'ffffff', ...CORD_PAL }],
  // Dunkle Mondsichel.
  talisman_of_shadows: [charm([
    '......qqqqo.....',
    '....qqlMMmo.....',
    '...qlMMmoo......',
    '...qMMmo........',
    '..qlMmo.........',
    '..qMMmo.........',
    '..qMMmo......oo.',
    '..qMMmmo...oomo.',
    '...qMMmmoooMmdo.',
    '...omMMMMMMmdo..',
    '....oodmmmdoo...',
    '......ooooo.....']), { q: '3c2a5c', o: '1c1230', d: '3e2e60', m: '5c468a', M: '8066b4', l: 'c4aef0', ...CORD_PAL }],
  dungeon_key: [KEY, { o: '1e1e22', d: '2e3040', m: '50546e', M: '8a8eb0', l: 'd0d4f0' }],
};
// Das Rittergroßschwert (knight_blade) malt tools/knight-designs.js zusammen mit dem Gruftritter.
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
    '................', '................', '................', '....oooooooo....', '..oo........oo..', '.o............o.',
    '.o.oooooooooo.o.', '.oo..........oo.', '.o....oooo....o.', '..oo..o..o..oo..', '....ooo..ooo....', '......oooo......',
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
