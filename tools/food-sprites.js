// Zeichnet alle Essens-Texturen des Mods in einem Stil: eigene Form pro Tier, roh und gebraten.
// Aufruf: node tools/food-sprites.js   (Moosbeeren und Moosbeerenkuchen bleiben bewusst unangetastet)
// Jede Form ist ein Pixelraster mit Buchstaben für Bereiche. Licht oben links, Schatten unten rechts
// und die dunkle Kontur werden automatisch gesetzt.
const fs = require('fs');
const path = require('path');
const zlib = require('zlib');

const OUT = path.join(__dirname, '..', 'src', 'main', 'resources', 'assets', 'lostchapters', 'textures', 'item');

const CRC = (() => { const t = []; for (let n = 0; n < 256; n++) { let c = n; for (let k = 0; k < 8; k++) c = c & 1 ? 0xedb88320 ^ (c >>> 1) : c >>> 1; t[n] = c >>> 0; } return t; })();
const crc = buf => { let c = 0xffffffff; for (const b of buf) c = CRC[(c ^ b) & 255] ^ (c >>> 8); return (c ^ 0xffffffff) >>> 0; };
const chunk = (type, data) => { const len = Buffer.alloc(4); len.writeUInt32BE(data.length); const td = Buffer.concat([Buffer.from(type), data]); const c = Buffer.alloc(4); c.writeUInt32BE(crc(td)); return Buffer.concat([len, td, c]); };
function writePng(file, px) {
  const raw = Buffer.alloc(65 * 16);
  for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) {
    const c = px[y][x]; if (!c) continue; const o = y * 65 + 1 + x * 4;
    raw[o] = parseInt(c.slice(1, 3), 16); raw[o + 1] = parseInt(c.slice(3, 5), 16); raw[o + 2] = parseInt(c.slice(5, 7), 16); raw[o + 3] = 255;
  }
  const ihdr = Buffer.alloc(13); ihdr.writeUInt32BE(16, 0); ihdr.writeUInt32BE(16, 4); ihdr[8] = 8; ihdr[9] = 6;
  fs.writeFileSync(file, Buffer.concat([Buffer.from([137, 80, 78, 71, 13, 10, 26, 10]), chunk('IHDR', ihdr), chunk('IDAT', zlib.deflateSync(raw)), chunk('IEND', Buffer.alloc(0))]));
}
const darken = (c, f) => '#' + [1, 3, 5].map(i => Math.round(parseInt(c.slice(i, i + 2), 16) * f).toString(16).padStart(2, '0')).join('');

// pal: Buchstabe -> [dunkel, mittel, hell] (schattiert) oder '#rrggbb' (feste Farbe).
// thin: Buchstaben ohne Kontur (Barteln, Stiele). sear: dunkle Grillstreifen auf diesen Bereichen.
function sprite(name, rows, pal, opt = {}) {
  const w = Math.max(...rows.map(r => r.length)), h = rows.length;
  if (w > 14 || h > 14) throw new Error(name + ': Raster zu groß ' + w + 'x' + h);
  const ox = Math.floor((16 - w) / 2), oy = Math.floor((16 - h) / 2) + (opt.dy || 0);
  const at = (x, y) => { const r = rows[y - oy]; const ch = r ? r[x - ox] : undefined; return ch && ch !== ' ' ? ch : null; };
  const solid = (x, y) => { const c = at(x, y); return c && !(opt.thin || '').includes(c); };
  const px = [...Array(16)].map(() => Array(16).fill(null));
  for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) {
    const ch = at(x, y);
    if (ch) {
      const p = pal[ch]; if (!p) throw new Error(name + ': keine Farbe für ' + ch);
      if (typeof p === 'string') { px[y][x] = p; continue; }
      let i = 1;
      if (!at(x, y - 1) || !at(x - 1, y)) i = 2;
      else if (!at(x, y + 1) || !at(x + 1, y)) i = 0;
      if (opt.sear && opt.sear.includes(ch) && (x + y) % 4 === 0) i = -1;
      px[y][x] = i < 0 ? darken(p[0], 0.7) : p[i];
    } else if ([[0, 1], [1, 0], [0, -1], [-1, 0]].some(([dx, dy]) => solid(x + dx, y + dy))) {
      const d = [[0, 1], [1, 0], [0, -1], [-1, 0]].find(([dx, dy]) => solid(x + dx, y + dy)), n = at(x + d[0], y + d[1]);
      px[y][x] = opt.outline || darken(typeof pal[n] === 'string' ? pal[n] : pal[n][0], 0.45);
    }
  }
  writePng(path.join(OUT, name + '.png'), px);
}

// ---------- Farben, die oft vorkommen ----------
const BONE = ['#c8bca4', '#e6dcc8', '#fbf6ec'];
const COOK = { b: ['#7a3c14', '#a85c24', '#d08a42'], w: ['#a86a2c', '#cc8c44', '#e8b46c'], k: ['#5e2e10', '#82461a', '#a8642c'], f: ['#6a3612', '#8c4e1c', '#b06c30'], e: '#f2ead8' };
const EYE = '#0c0c0c';

// ===================== FISCHE (waagerecht, Kopf links) =====================
sprite('raw_herring', [
  '            ff',
  ' kkkkkkkkk ff ',
  'kekkkkkkkkkf  ',
  'bbbbbbbbbbbf  ',
  'wwwwwwwwwwwf  ',
  ' wwwwwwwww ff ',
  '            ff',
], { k: ['#1e4a60', '#2e6c88', '#4a8eaa'], b: ['#7c9cb0', '#a4c0d0', '#cadce6'], w: ['#b8c8d0', '#dce6ec', '#f6fafc'], f: ['#3a5a6c', '#58788a', '#7a98a8'], e: EYE });
sprite('cooked_herring', [
  '            ff',
  ' kkkkkkkkk ff ',
  'kekkkkkkkkkf  ',
  'bbbbbbbbbbbf  ',
  'wwwwwwwwwwwf  ',
  ' wwwwwwwww ff ',
  '            ff',
], { k: ['#5e3012', '#80481c', '#a2622a'], b: COOK.b, w: COOK.w, f: COOK.f, e: COOK.e }, { sear: 'bw' });

sprite('raw_pike', [
  '        ff    ',
  ' kkkkkkkkkk ff',
  'kkekkskkskkff ',
  'bbbsbbsbbsbf  ',
  'wwwwwwwwwwwff ',
  '  f     f   ff',
], { k: ['#1e3416', '#2e4c22', '#406430'], s: ['#9aa850', '#bcc868', '#d8e08c'], b: ['#3e5e2c', '#567a3a', '#6e944a'], w: ['#a8b478', '#c8d29a', '#e4ecc0'], f: ['#4a5a28', '#64763a', '#7e904c'], e: '#e8d040' });
sprite('cooked_pike', [
  '        ff    ',
  ' kkkkkkkkkk ff',
  'kkekkskkskkff ',
  'bbbsbbsbbsbf  ',
  'wwwwwwwwwwwff ',
  '  f     f   ff',
], { ...COOK, s: ['#8a4c1c', '#b06c30', '#d49450'] }, { sear: 'bw' });

const CARP = [
  '     ffff     ',
  '   kkkkkkk    ',
  '  kkkkkkkkk  f',
  ' kekkkkkkkkkff',
  'bbbbsbsbsbbbf ',
  'bbsbbbbbbsbbff',
  ' wwwwwwwwww  f',
  '  wwwwwwww    ',
  't   f  f      ',
];
sprite('raw_carp', CARP, { k: ['#6e4a18', '#8e6424', '#aa7e34'], b: ['#a87a30', '#c89a44', '#e2b864'], s: ['#7a5420', '#94682a', '#b08036'], w: ['#d4b070', '#e8cc90', '#f6e4b8'], f: ['#8a5a24', '#a87230', '#c48c40'], e: EYE, t: '#6a4a20' }, { thin: 't' });
sprite('cooked_carp', CARP, { ...COOK, s: ['#6a3412', '#8a4c1c', '#a8642c'], t: '#5a2e10' }, { thin: 't', sear: 'bw' });

const MACKEREL = [
  '   f f f    ff',
  ' kzkkzkkzkk ff',
  'kekzkkzkkzkf  ',
  'bbbbbbbbbbbf  ',
  'wwwwwwwwwwwf  ',
  ' wwwwwwwwww ff',
  '   f f f    ff',
];
sprite('raw_mackerel', MACKEREL, { k: ['#1a6a6a', '#2a8a86', '#44a8a0'], z: '#0e1e22', b: ['#6aa4a0', '#8cc0ba', '#b0d8d2'], w: ['#c0ccd0', '#e0e8ea', '#f8fbfc'], f: ['#2a4a4c', '#3e6466', '#588280'], e: EYE });
sprite('cooked_mackerel', MACKEREL, { ...COOK, z: '#3a1a08' }, { sear: 'bw' });

const TROUT = [
  '     fff      ',
  ' kkkkkkkkkk ff',
  'kekskkskkskff ',
  'pppppppppppf  ',
  'wwswwwswwwwff ',
  ' wwwwwwwwww ff',
  '    f   f     ',
];
sprite('raw_trout', TROUT, { k: ['#4a5430', '#626e40', '#7c8a52'], s: '#1e1a14', p: ['#c0606a', '#dc8088', '#f0a8ac'], w: ['#c8c8b4', '#e2e2d0', '#f6f6ea'], f: ['#5a6038', '#727a48', '#8c945a'], e: EYE });
sprite('cooked_trout', TROUT, { ...COOK, s: '#3a1a08', p: ['#b0582a', '#d07a40', '#ec9e5c'] }, { sear: 'w' });

const CATFISH = [
  't       f     ',
  ' t kkkkkkkkk  ',
  'kkkkkkkkkkkkff',
  'kekkkkkkkkkkf ',
  'bbbbbbbbbbbbff',
  'wwwwwwwwwww  f',
  ' t  wwwww     ',
  't             ',
];
sprite('raw_catfish', CATFISH, { k: ['#2a2622', '#3c3630', '#524a42'], b: ['#4a4238', '#5e5448', '#766a5a'], w: ['#9a907c', '#b8ae98', '#d4ccb6'], f: ['#2e2a24', '#423c34', '#5a5248'], e: '#d8c040', t: '#1a1612' }, { thin: 't' });
sprite('cooked_catfish', CATFISH, { ...COOK, t: '#4a2a10' }, { thin: 't', sear: 'bw' });

const ANGLER = [
  '   aal        ',
  '  a           ',
  '  kkkkk       ',
  ' kkkkkkkk  ff ',
  'kkekkkkkkkkff ',
  'ttttbbbbbbbf  ',
  'mmmmmbbbbbbff ',
  'ttttwwwwww  f ',
  ' wwwwwww      ',
];
sprite('raw_anglerfish', ANGLER, { a: '#3a2e22', l: '#f8f070', k: ['#2a1e16', '#3e2e22', '#564030'], b: ['#4a3828', '#604a36', '#7a5e46'], w: ['#7a6a56', '#968470', '#b2a08a'], f: ['#2e2218', '#443226', '#5e4636'], e: '#e8e0a0', t: '#f4f0e4', m: '#120806' }, { thin: 'al' });
sprite('cooked_anglerfish', ANGLER, { ...COOK, a: '#5a2e10', l: '#e0a040', t: '#f4e8cc', m: '#2a1206' }, { thin: 'al', sear: 'b' });

const EEL = [
  '           kkf',
  ' kkkk     kkwf',
  'kekkkk   kkww ',
  'wwwwkkk kkww  ',
  '     wkkkkw   ',
  '      wwww    ',
];
sprite('raw_eel', EEL, { k: ['#2e2a16', '#443e22', '#5c5430'], w: ['#9a8a48', '#b8a660', '#d4c27e'], f: ['#3a3420', '#524a2e', '#6a603e'], e: EYE });
sprite('smoked_eel', EEL, { ...COOK, k: ['#4a2008', '#6e3410', '#92501e'] }, { sear: 'kw' });

const PLAICE = [
  '   ffffff     ',
  '  fbbbbbbf    ',
  ' febsbbbsbf   ',
  'fbbebbbbbbbf f',
  'fbbbbsbbbbbbff',
  'fbbbbbbbsbbf f',
  ' fbbsbbbbbf   ',
  '  fbbbbbbf    ',
  '   ffffff     ',
];
sprite('raw_plaice', PLAICE, { b: ['#64563a', '#7c6c4a', '#968660'], f: ['#4e4430', '#625640', '#786a50'], s: '#f07a28', e: EYE });
sprite('cooked_plaice', PLAICE, { ...COOK, s: '#c86a24' }, { sear: 'b' });

// Thunfisch als Steak: rotes Filet mit Haut und heller Muskellinie.
const STEAK = [
  '   ssssss    ',
  '  srrrrrrss  ',
  ' srrrrlrrrrs ',
  'srrrrlrrrrrrs',
  'srrrlrrrrrrrs',
  'srrrlrrrrrrs ',
  ' srrrlrrrrs  ',
  '  ssrrrrss   ',
  '    ssss     ',
];
sprite('raw_tuna', STEAK, { s: ['#1a2440', '#2a3a5e', '#40527a'], r: ['#9a1a24', '#c02c34', '#dc5058'], l: ['#d86a70', '#ec8a8e', '#f8b0b2'] });
sprite('cooked_tuna', STEAK, { s: ['#2a1a10', '#3e2a1a', '#564030'], r: ['#7a6a5e', '#9a887a', '#b8a698'], l: ['#c8b4a4', '#dccabc', '#eee0d4'] }, { sear: 'r' });

// Haifischflosse.
const FIN = [
  '     kk     ',
  '     kkk    ',
  '    kkkk    ',
  '    kkkkk   ',
  '   kkkkkk   ',
  '   kkkkkkk  ',
  '  kkkkkkkk  ',
  '  kkkkkkkkk ',
  ' kkkkkkkkkkk',
  'rrrrrrrrrrrr',
  ' rrrrrrrrrr ',
];
sprite('raw_shark', FIN, { k: ['#4a5560', '#66727e', '#8692a0'], r: ['#d8a8a8', '#ecc4c2', '#fae0de'] });
sprite('cooked_shark', FIN, { k: ['#4a2a14', '#6a3e1e', '#8c5830'], r: ['#c89c6c', '#dcb486', '#eed0a6'] }, { sear: 'k' });

// Krebs von oben, Scheren hoch.
const CRAB = [
  ' kk      kk ',
  'kkk      kkk',
  'kk k    k kk',
  ' k  k  k  k ',
  '  kkkkkkkk  ',
  ' kekkkkkkek ',
  'kkkkkkkkkkkk',
  ' kkkkkkkkkk ',
  'l  llllll  l',
  ' l l    l l ',
  'l  l    l  l',
];
sprite('raw_crab', CRAB, { k: ['#34463f', '#4e6a60', '#6f8f82'], l: '#26332e', e: EYE }, { thin: 'l' });
sprite('cooked_crab', CRAB, { k: ['#9a2010', '#d23c1c', '#ff7440'], l: '#6a1408', e: EYE }, { thin: 'l' });

// ===================== FLEISCH =====================
// Ringelgans: großer ganzer Braten auf dem Rücken, zwei Keulen nach oben.
const GOOSE = [
  '    nn   nn   ',
  '    nll  lln  ',
  '     lll lll  ',
  '   bbbllbllb  ',
  '  bbbbbbbbbb  ',
  ' bbbbbbbbbbbb ',
  'bbbbbbbbbbbbbb',
  'bbbbbbbbbbbbbb',
  'bbbbbbbbbbbbb ',
  ' bbbbbbbbbbb  ',
  '  ddddddddd   ',
];
sprite('raw_goose', GOOSE, { n: '#f4eee0', l: ['#d08c8c', '#e8aaa8', '#f6cac6'], b: ['#d89c98', '#f0bcb6', '#fcdcd6'], d: ['#b87c7a', '#cc9290', '#dca8a4'] });
sprite('roast_goose', GOOSE, { n: '#f4eee0', l: ['#8a4a18', '#b06a28', '#d49048'], b: ['#9a5a1e', '#c47e32', '#e8a854'], d: ['#6a3412', '#8a4c1c', '#a8642c'] }, { sear: 'b' });

// Birkhuhn: kleiner, dunkler Wildvogel mit Beinchen.
const GROUSE = [
  '  bbbb     ',
  ' bbbbbb    ',
  'bbbbbbbbbb ',
  'bbbbbbbbbbb',
  'bbbbbbbbbbb',
  ' bbbbbbbbb ',
  '  bbbbbbb  ',
  '    ll  ll ',
  '    n    n ',
];
sprite('raw_grouse', GROUSE, { b: ['#8a3a3e', '#a85058', '#c46c72'], l: ['#7a3034', '#94444a', '#ac5a60'], n: '#f4eee0' });
sprite('cooked_grouse', GROUSE, { b: ['#5a2a12', '#7e4220', '#a25e32'], l: ['#4e2410', '#6a361a', '#88502a'], n: '#f4eee0' }, { sear: 'b' });

// Kranich: große Brust mit Hautstreifen.
const BREAST = [
  '    kkkk      ',
  '  kkkkkkkk    ',
  ' kbbbbbbbbkk  ',
  'kbbbbbbbbbbbk ',
  'bbbbbbbbbbbbbb',
  ' bbbbbbbbbbbbb',
  '  bbbbbbbbbbb ',
  '    bbbbbbbb  ',
  '       bbbb   ',
];
sprite('raw_crane', BREAST, { k: ['#d8c4a4', '#ecdcc0', '#faf0dc'], b: ['#c46470', '#dc848c', '#f0a8ac'] });
sprite('cooked_crane', BREAST, { k: ['#9a5a1a', '#c8862c', '#eab450'], b: ['#a86c4a', '#c88c66', '#e0ac88'] }, { sear: 'b' });

// Biber: der flache, geschuppte Schwanz.
const TAIL = [
  'rr           ',
  'rrbb         ',
  ' bbbbb       ',
  '  bbsbbbb    ',
  '  bsbbbsbbb  ',
  '  bbbsbbbsbb ',
  '   bsbbbsbbbb',
  '   bbbsbbbsbb',
  '    bsbbbsbbb',
  '     bbbsbbb ',
  '      bbbbb  ',
];
sprite('raw_beaver', TAIL, { r: ['#a83040', '#c84a58', '#e07078'], b: ['#3a3430', '#4e4640', '#665c54'], s: '#24201c' });
sprite('cooked_beaver', TAIL, { r: ['#7a3a1a', '#9c5428', '#bc723c'], b: ['#5a3418', '#7a4a24', '#9a6434'], s: '#e0a050' });

// Watvogel: drei kleine Stücke am Spieß.
const SKEWER = [
  '            n',
  '         bbn ',
  '        bbbb ',
  '        bbbb ',
  '       nbbb  ',
  '     bbn     ',
  '    bbbb     ',
  '    bbbb     ',
  '   nbbb      ',
  ' bbn         ',
  'bbbb         ',
  'bbbb         ',
  'nbb          ',
];
sprite('raw_wader', SKEWER, { n: ['#7a5a32', '#9a7848', '#b89662'], b: ['#c86a72', '#e08a90', '#f2acae'] });
sprite('cooked_wader', SKEWER, { n: ['#5a3e1e', '#7a5630', '#9a7044'], b: COOK.b }, { sear: 'b' });

// Flamingo: Schenkel mit Knochen und rosa Unterbein mit Knie nach hinten.
const LEG = [
  '  bbbb      ',
  ' bbbbbb     ',
  ' bbbbbbb    ',
  '  bbbbbb    ',
  '    bbbb    ',
  '      nn    ',
  '       nn   ',
  '        nkk ',
  '        kk  ',
  '       kk   ',
  '      kk    ',
  '     kkk    ',
];
sprite('raw_flamingo', LEG, { b: ['#d0607a', '#e8849a', '#f8aabb'], n: ['#c8bca4', '#e6dcc8', '#fbf6ec'], k: ['#b83a5a', '#d85a7a', '#f080a0'] });
sprite('cooked_flamingo', LEG, { b: ['#9a4a22', '#c06a34', '#e0904e'], n: BONE, k: ['#7a2e1a', '#9a4226', '#b85a36'] }, { sear: 'b' });

// Waran: dickes Schwanzstück mit Schuppenringen und Schnittfläche.
const MONITOR = [
  '            bb',
  '          bbbb',
  '        bsbbb ',
  '      bbbsbb  ',
  '    bsbbbsb   ',
  '  rrbbsbbb    ',
  ' rrrrbbsb     ',
  'rrnrrbbb      ',
  'rrrrrbb       ',
  ' rrrr         ',
];
sprite('raw_monitor', MONITOR, { b: ['#4a5030', '#626a40', '#7c8452'], s: '#2a2e1a', r: ['#a8343a', '#c8505a', '#e0787e'], n: '#f4eee0' });
sprite('monitor_steak', MONITOR, { b: ['#4a2a12', '#6a3e1c', '#8a5428'], s: '#2a1408', r: ['#9a5a2a', '#c07c40', '#e0a060'], n: '#f4eee0' }, { sear: 'r' });

// Lavakrebs-Schere: schwarzer Panzer mit glühenden Rissen.
sprite('lava_crab_claw', [
  '      kk   kk ',
  '     kkk  kkk ',
  '    kgkk kkgk ',
  '    kkkkkkkkk ',
  '   kkgkkkgkk  ',
  '  kkkkkgkkk   ',
  ' rkkgkkkk     ',
  'rrrkkkk       ',
  'rrr           ',
], { k: ['#1a1414', '#2e2422', '#463834'], g: '#ff8a1e', r: ['#e8a890', '#f6c8b4', '#fde4d8'] });

// ===================== GERICHTE =====================
// Kranich mit Moosbeerensoße: Brust auf weißem Teller, rote Soße daneben.
sprite('crane_with_cranberry_sauce', [
  '   kkkk       ',
  ' kkbbbbkk     ',
  'kbbbbbbbbk rr ',
  'bbbbbbbbbbrrrr',
  ' bbbbbbbbrrrrr',
  'ppbbbbbbpprrpp',
  'pppppppppppppp',
  ' pppppppppppp ',
], { k: ['#9a5a1a', '#c8862c', '#eab450'], b: ['#a86c4a', '#c88c66', '#e0ac88'], r: ['#8a0e1e', '#b8202e', '#e04450'], p: ['#c8c4bc', '#e6e2da', '#fcfaf6'] }, { dy: 1 });
// Moortopf: Holzschale mit dunklem Eintopf, Fleisch- und Moosbeerenstücke.
sprite('bog_stew', [
  '  sssssssss   ',
  ' ssmsscsmsss  ',
  'sscssmssscsss ',
  'oooooooooooooo',
  ' oooooooooooo ',
  '  oooooooooo  ',
  '    oooooo    ',
], { s: ['#3e2a1a', '#54402a', '#6c563c'], m: '#a86040', c: '#c8202e', o: ['#5a3a1a', '#7a5228', '#9a6c3a'] }, { dy: 1 });
// Birkhuhn mit Pilzen: Holzschale, Braten mit Pilzköpfen.
sprite('grouse_with_mushrooms', [
  '    bbbb      ',
  ' uu bbbbb uu  ',
  'uuuubbbbbuuuu ',
  'sssssssssssss ',
  'oooooooooooooo',
  ' oooooooooooo ',
  '  oooooooooo  ',
  '    oooooo    ',
], { b: ['#5a2a12', '#7e4220', '#a25e32'], u: ['#b08458', '#d8b080', '#f4dcb0'], s: ['#6a4a2a', '#8a643a', '#a87e4e'], o: ['#5a3a1a', '#7a5228', '#9a6c3a'] }, { dy: 1 });

console.log('Essens-Texturen geschrieben.');
