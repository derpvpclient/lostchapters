// Zeichnet die Texturen der Pilzwesen Pixel für Pixel. Aufruf: node tools/shroom-textures.js
// Die UV-Felder gehören zu client/shroom/ShroomModels.java, beides zusammen ändern.
const fs = require('fs');
const path = require('path');
const zlib = require('zlib');
const TEX = path.join(__dirname, '..', 'src', 'main', 'resources', 'assets', 'lostchapters', 'textures');

function png(file, w, h, px) {
  const raw = Buffer.alloc((w * 4 + 1) * h);
  for (let y = 0; y < h; y++) for (let x = 0; x < w; x++) {
    const c = px[y * w + x]; if (!c) continue;
    raw.writeUInt32BE(parseInt(c.slice(1), 16) * 256 + 255, y * (w * 4 + 1) + 1 + x * 4);
  }
  const chunk = (type, data) => { const td = Buffer.concat([Buffer.from(type), data]), b = Buffer.alloc(8 + td.length); b.writeUInt32BE(data.length, 0); td.copy(b, 4); b.writeUInt32BE(zlib.crc32(td), 4 + td.length); return b; };
  const ihdr = Buffer.alloc(13); ihdr.writeUInt32BE(w, 0); ihdr.writeUInt32BE(h, 4); ihdr[8] = 8; ihdr[9] = 6;
  const f = path.join(TEX, file + '.png');
  fs.mkdirSync(path.dirname(f), { recursive: true });
  fs.writeFileSync(f, Buffer.concat([Buffer.from([137, 80, 78, 71, 13, 10, 26, 10]), chunk('IHDR', ihdr), chunk('IDAT', zlib.deflateSync(raw)), chunk('IEND', Buffer.alloc(0))]));
}
function sheet(w, h) {
  const px = new Array(w * h).fill(null);
  return {
    px, w, h,
    /** Quader im Minecraft-UV-Netz bemalen. fn(seite, x, y, breite, höhe), Seiten: top bottom right front left back. */
    box(u, v, bw, bh, bd, fn) {
      for (const [side, x0, y0, fw, fh] of [['top', u + bd, v, bw, bd], ['bottom', u + bd + bw, v, bw, bd], ['right', u, v + bd, bd, bh],
        ['front', u + bd, v + bd, bw, bh], ['left', u + bd + bw, v + bd, bd, bh], ['back', u + 2 * bd + bw, v + bd, bw, bh]])
        for (let y = 0; y < fh; y++) for (let x = 0; x < fw; x++) px[(y0 + y) * w + x0 + x] = fn(side, x, y, fw, fh);
    },
    save(name) { png(name, w, h, px); },
  };
}
const at = (list, x, y) => list.some(([a, b, w = 1, h = 1]) => x >= a && x < a + w && y >= b && y < b + h);

// ---------- Pilzling ----------
const STEM = { hi: '#f6eed8', mid: '#e9ddc0', low: '#cfbf9d', dark: '#ab987a' };
function stem(side, x, y, w, h) {
  if (side === 'top') return STEM.hi;
  if (side === 'bottom') return STEM.dark;
  if (side === 'back') return x % 3 === 1 ? STEM.low : STEM.mid;
  if (x === w - 1) return STEM.low;
  return x === 0 && side === 'front' ? STEM.hi : (x === 3 && y > 4 ? STEM.low : STEM.mid);
}
const HATS = {
  red: { cap: ['#7d1a20', '#a92529', '#c93631', '#e0584a'], spot: ['#f7ecd9', '#dcc7ae'],
    spots: { top: [[2, 2, 3, 2], [8, 1, 2, 2], [11, 5, 2, 3], [1, 8, 2, 2], [4, 11, 3, 2], [10, 11, 2, 2]], side: [[1, 1, 2, 2], [6, 2, 3, 2], [11, 0, 2, 2]], knob: [[1, 1, 2, 2], [5, 3, 2, 2], [2, 6, 2, 1]] } },
  brown: { cap: ['#4d3322', '#6c4a30', '#896142', '#a67c58'], spot: ['#c39a72', '#a67c58'],
    spots: { top: [[1, 1, 5, 1], [1, 2, 1, 4], [9, 12, 4, 1], [12, 9, 1, 3], [6, 2, 3, 1]], side: [[2, 0, 4, 1], [9, 1, 3, 1]], knob: [[1, 1, 3, 1], [1, 2, 1, 2]] } },
  glow: { cap: ['#0f4657', '#16697d', '#2292a3', '#46bcc2'], spot: ['#d9fbc4', '#8fe8cf'],
    spots: { top: [[3, 3, 1, 1], [9, 2, 2, 2], [2, 9, 2, 1], [6, 11, 1, 2], [11, 8, 2, 1], [12, 12]], side: [[2, 2, 1, 2], [5, 1], [8, 2, 2, 1], [12, 1, 1, 2]], knob: [[2, 2], [5, 1, 1, 2], [3, 5, 2, 1]] } },
};
// Berufe: Ärmel [dunkel, mittel, hell], Ärmellänge, Hose und Stiefel, dazu die Kleidung am Körper ab Zeile 5 (null = Stiel).
const GREEN = ['#2f5526', '#44762f', '#5f9a3f'], WOOD = ['#5f4023', '#85602f', '#ab8245', '#caa562'];
const shade = (c, side, x, w) => (side === 'back' || side === 'left' || x === w - 1 ? c[0] : c[1]);
const JOBS = {
  // Koch: ziegelrotes Hemd, breite weiße Schürze, hinten zur Schleife gebunden.
  cook: { cloth: ['#6e2f1f', '#94452b', '#b7603d'], sleeve: 4, leg: '#4a4a55', boot: ['#3a2a20', '#503a2b'], wear(side, x, y, w) {
    if (side === 'front' && x > 0 && x < 5 && y > 5) return y === 8 && x > 1 && x < 4 ? '#b9c3c8' : x === 4 || y === 9 ? '#d5dcde' : '#f8faf8';
    if (side === 'front' && y === 5) return x === 1 || x === 4 ? '#f8faf8' : null;
    if (side === 'back' && at([[1, 6], [4, 6], [2, 7, 2, 1], [1, 8], [4, 8]], x, y)) return '#d5dcde';
    if (y === 5) return null;
    return y === 7 ? '#d5dcde' : y === 6 ? this.cloth[2] : shade(this.cloth, side, x, w);
  } },
  // Gärtner: strohfarbenes Hemd unter grüner Latzhose mit Trägern.
  gardener: { cloth: ['#a07a35', '#c79c4b', '#e0bb6a'], sleeve: 3, leg: GREEN[1], boot: ['#243f1e', '#37602a'], wear(side, x, y, w) {
    if (y > 6) return y === 7 && side !== 'front' ? GREEN[2] : shade(GREEN, side, x, w);
    if (side === 'front' && (x === 1 || x === 4)) return y === 6 ? '#f1d27a' : GREEN[1];
    if (side === 'front' && x > 1 && x < 4 && y === 6) return GREEN[2];
    if (side === 'back' && (y === 5 ? x === 1 || x === 4 : x === 2 || x === 3)) return GREEN[1];
    return shade(this.cloth, side, x, w);
  } },
  // Lichtsammler: hochgeschlossener nachtblauer Mantel bis zu den Stiefeln, Messingknöpfe und heller Saum.
  lamplighter: { cloth: ['#161d3a', '#222e57', '#3a4c85'], sleeve: 5, cuff: '#f0bf4a', leg: '#161d3a', boot: ['#11131f', '#1c2033'], wear(side, x, y, w) {
    if (y === 9) return side === 'front' && x === 2 ? this.cloth[0] : side === 'back' || side === 'left' ? '#c8923a' : '#f0bf4a';
    if (y === 5) return this.cloth[2];
    if (side === 'front' && x === 2) return this.cloth[0];
    if (side === 'front' && (x === 1 || x === 3) && y % 2 === 0) return '#f0bf4a';
    return shade(this.cloth, side, x, w);
  } },
  // Sporenbrauer: heller violetter Kittel, breiter Ledergürtel, grüne Spritzer am Saum.
  brewer: { cloth: ['#5f3a7d', '#8654a8', '#ab7fca'], sleeve: 5, cuff: '#4b3322', leg: '#4b3322', boot: ['#33241a', '#4b3524'], wear(side, x, y, w) {
    if (y === 8) return side === 'front' && x === 1 ? '#d9c08a' : side === 'back' ? '#4b3322' : '#6b4a2f';
    if (side === 'front' && y === 5 && (x === 2 || x === 3)) return null;
    if (y === 9 && x % 3 === 1) return '#a5d65a';
    return y === 5 ? this.cloth[2] : shade(this.cloth, side, x, w);
  } },
  // Weber: ockerfarbener Kittel mit eingewebtem Zackenband.
  weaver: { cloth: ['#a56c22', '#d29a3a', '#ebbb5e'], sleeve: 4, cuff: '#7a2c1e', leg: '#6b4a2f', boot: ['#4a2f1c', '#66442a'], wear(side, x, y, w) {
    if ((y === 7 || y === 8) && (x + y) % 2) return '#7a2c1e';
    return y === 5 ? this.cloth[2] : shade(this.cloth, side, x, w);
  } },
};
for (const [job, j] of Object.entries(JOBS)) for (const [hat, l] of Object.entries(HATS)) {
  const t = sheet(64, 64);
  const [dark, low, mid, hi] = l.cap;
  const cap = spots => (side, x, y, w, h) => {
    if (side === 'bottom') return x === 0 || y === 0 || x === w - 1 || y === h - 1 ? low : (x + (y < h / 2 ? 0 : 1)) % 2 ? '#d8c6a4' : '#b9a482';
    const list = side === 'top' ? spots.top : spots.side;
    if (list && at(list, x, y)) return at(list, x - 1, y) && at(list, x, y - 1) ? l.spot[0] : (at(list, x, y + 1) || at(list, x + 1, y) ? l.spot[0] : l.spot[1]);
    if (side === 'top') return x + y < 7 ? hi : x + y > w + h - 8 ? low : mid;
    if (y === h - 1) return dark;
    return side === 'back' || side === 'left' ? (y === 0 ? mid : low) : y === 0 ? hi : y >= h - 2 ? low : mid;
  };
  t.box(0, 0, 14, 5, 14, cap(l.spots));
  t.box(0, 19, 8, 2, 8, cap({ top: l.spots.knob }));
  t.box(0, 29, 6, 10, 5, (side, x, y, w, h) => {
    if (side === 'front' && (x === 1 || x === 4) && (y === 2 || y === 3)) return y === 2 ? '#3a2a22' : '#1d1410';
    if (side === 'front' && (x === 0 || x === 5) && y === 4) return '#e3b596';
    if (side === 'bottom') return j.cloth[0];
    if (side === 'top') return STEM.mid;
    return (y > 4 && j.wear(side, x, y, w)) || stem(side, x, y, w, h);
  });
  t.box(22, 29, 2, 6, 2, (side, x, y) => (side === 'top' ? j.cloth[2] : side === 'bottom' ? STEM.low : y < j.sleeve ? (y === j.sleeve - 1 ? j.cuff || j.cloth[0] : j.cloth[1]) : x === 0 ? STEM.mid : STEM.low));
  t.box(30, 29, 2, 3, 2, (side, x, y) => (side === 'bottom' ? j.boot[0] : y === 0 ? j.leg : j.boot[x === 0 ? 1 : 0]));
  t.box(38, 29, 3, 3, 1, (side, x, y) => (y === 0 ? '#c89a4a' : x === 1 && y === 1 && side === 'front' ? '#ffe89a' : '#8a5f34'));
  t.box(46, 29, 2, 3, 2, (side, x, y) => (side === 'top' ? '#f3d9bd' : side === 'bottom' ? '#b98c6c' : y === 2 ? '#cfa180' : x === 0 ? '#ecc9a8' : '#dfb794'));
  if (job === 'cook') {
    t.box(0, 44, 1, 1, 7, side => (side === 'top' ? WOOD[3] : side === 'left' ? WOOD[1] : WOOD[2]));
    // Schöpfseite zeigt nach vorn (Unterseite des Quaders), die Mulde ist dunkler.
    t.box(16, 44, 3, 1, 3, (side, x, y) => (side === 'top' || side === 'bottom' ? (x === 1 && y === 1 ? (side === 'bottom' ? WOOD[1] : WOOD[2]) : x + y < 3 ? WOOD[3] : WOOD[2]) : WOOD[1]));
  } else if (job === 'gardener') {
    // Weidenkorb mit Erde, darüber zwei Setzlinge.
    t.box(0, 52, 6, 3, 4, (side, x, y, w, h) => {
      if (side === 'top') return x === 0 || y === 0 || x === w - 1 || y === h - 1 ? WOOD[3] : (x + y) % 3 ? '#4b3322' : '#67462c';
      return side === 'bottom' ? WOOD[0] : y === 0 ? WOOD[3] : (Math.floor(x / 2) + y) % 2 ? WOOD[2] : WOOD[1];
    });
    for (const [y, row] of ['gh..hg', '.g..g.'].entries()) for (let x = 0; x < 12; x++) t.px[(60 + y) * 64 + x] = { g: '#4f9a34', h: '#9fd455' }[row[x % 6]] || null;
  } else if (job === 'lamplighter') {
    t.box(20, 52, 3, 4, 3, (side, x, y) => (side === 'top' || side === 'bottom' ? (x === 1 && y === 1 ? '#5a6078' : '#3a3f55') : y === 0 || y === 3 ? '#3a3f55' : x === 1 ? '#fffbd6' : y === 1 ? '#ffd95e' : '#ffb83d'));
    for (let x = 0; x < 6; x++) { t.px[60 * 64 + 20 + x] = x % 3 === 1 ? '#5a6078' : null; t.px[61 * 64 + 20 + x] = x % 3 === 1 ? null : '#5a6078'; }
  } else if (job === 'brewer') {
    // Bauchige Flasche: Glas oben, leuchtend grüner Sporensud, Korken.
    t.box(32, 44, 3, 3, 2, (side, x, y) => (side === 'top' || y === 0 ? '#d6f0ee' : side === 'bottom' || y === 2 ? '#5f9a2c' : x === 0 ? '#e4f7a0' : '#a5d65a'));
    t.box(42, 44, 1, 2, 1, (side, x, y) => (side === 'top' || y === 0 ? '#caa562' : '#b4d8d8'));
  } else {
    // Gestreifter Schal mit Fransen, auf dem Rücken eine liegende Garnrolle.
    const wool = i => (i % 3 === 2 ? '#f0e6cd' : i % 3 ? '#1f6f74' : '#2f8f90');
    t.box(32, 52, 7, 2, 6, (side, x, y) => (side === 'bottom' ? '#174f55' : wool(x + (side === 'top' ? y : 0))));
    t.box(58, 52, 2, 4, 1, (side, x, y) => (y === 3 && side !== 'top' ? '#f0e6cd' : wool(y)));
    t.box(46, 44, 5, 3, 3, (side, x, y) => (side === 'right' || side === 'left' ? (x === 1 && y === 1 ? WOOD[0] : WOOD[2]) : x === 0 || x === 4 ? WOOD[3] : (x + y) % 3 ? '#b3372c' : '#d95f49'));
  }
  t.save(`entity/mushling_${job}_${hat}`);
}

// ---------- Rollbovist ----------
{
  const t = sheet(128, 64);
  const P = { hi: '#f3ecd8', mid: '#e2d6b9', low: '#c5b592', dark: '#9d8b6a', wart: '#a98d62', wartHi: '#fbf6e8' };
  const skin = (side, x, y, w, h) => {
    const row = Math.floor(y / 3), wx = (x + (row % 2) * 2) % 4;
    if (side === 'bottom') return wx === 1 && y % 3 === 1 ? P.dark : P.low;
    const base = side === 'top' ? P.hi : y > h * 0.7 ? P.low : side === 'back' ? P.mid : y < h * 0.3 ? P.hi : P.mid;
    if (y % 3 === 1 && wx === 1) return P.wart;
    if (y % 3 === 1 && wx === 0) return P.wartHi;
    return base;
  };
  t.box(0, 0, 12, 12, 12, skin);
  t.box(0, 24, 14, 8, 14, (side, x, y, w, h) => {
    if (side === 'front') {
      // Böser Blick: schräge Brauen, zwei dunkle Augen mit Glut, breiter Mund mit Zähnen.
      if (at([[2, 1], [3, 2, 2, 1], [11, 1], [9, 2, 2, 1]], x, y)) return '#6b5233';
      if (at([[3, 3, 2, 2], [9, 3, 2, 2]], x, y)) return (x === 4 || x === 9) && y === 3 ? '#e8742a' : '#2a1d14';
      if (at([[5, 6, 4, 1]], x, y)) return '#3a281b';
      if (at([[4, 5], [9, 5]], x, y)) return '#3a281b';
      if (y > 0 && y < 7 && x > 1 && x < 12) return y > 5 ? P.low : P.mid;
    }
    return skin(side, x, y, w, h);
  });
  t.box(56, 0, 8, 14, 8, skin);
  t.box(64, 24, 4, 1, 4, (side, x, y) => (side === 'top' ? (x > 0 && x < 3 && y > 0 && y < 3 ? '#33241a' : P.wart) : P.dark));
  t.box(64, 32, 3, 3, 3, (side, x, y) => (side === 'bottom' || y === 2 ? P.dark : x === 0 ? P.mid : P.low));
  t.save('entity/puffroller');
}

// ---------- Morchelschreck ----------
{
  const t = sheet(64, 64);
  const comb = (side, x, y, w, h) => {
    const row = Math.floor(y / 4), cx = (x + (row % 2) * 2) % 4, cy = y % 4;
    if (side === 'bottom') return x === 0 || y === 0 || x === w - 1 || y === h - 1 ? '#8a6438' : '#2e1c10';
    if (cy === 0 || cx === 0) return side === 'top' || (cx === 0 && side !== 'back') || y < 2 ? '#cfa765' : '#b38a4e';
    return cy === 1 ? '#3f2817' : cy === 2 ? '#5a3b22' : '#74502e';
  };
  t.box(0, 0, 8, 10, 8, comb);
  t.box(32, 0, 6, 4, 6, comb);
  const S = ['#efe4c6', '#dccda9', '#bfae88', '#96845f'];
  t.box(0, 18, 6, 10, 6, (side, x, y, w, h) => {
    if (side === 'front') {
      if (at([[1, 2, 1, 2], [4, 2, 1, 2]], x, y)) return y === 3 ? '#ffb13d' : '#22150c';
      if (at([[1, 5, 4, 1], [1, 6], [2, 6], [3, 6], [4, 6], [2, 7, 2, 1]], x, y)) return y === 6 && (x === 1 || x === 3) ? S[0] : '#22150c';
    }
    if (side === 'top' || side === 'bottom') return S[3];
    if (y >= 8) return (x + y) % 3 ? '#7a5c3c' : S[3];
    return x === w - 1 || side === 'back' ? S[2] : x === 0 ? S[0] : x === 3 && y > 7 ? S[2] : S[1];
  });
  t.box(24, 18, 2, 12, 2, (side, x, y) => (y >= 9 || side === 'bottom' ? (y === 11 ? '#3f2817' : '#5a3b22') : y === 4 || y === 7 ? S[3] : x === 0 ? S[1] : S[2]));
  t.box(32, 18, 3, 4, 3, (side, x, y) => (y >= 2 || side === 'bottom' ? '#5a3b22' : x === 0 ? S[1] : S[2]));
  t.save('entity/morel_lurker');
}

// ---------- Schleierling ----------
{
  const t = sheet(64, 64);
  const V = ['#43346a', '#655194', '#8a76bd', '#b3a1de'];
  const cap = spots => (side, x, y, w, h) => {
    if (side === 'bottom') return (x + (y < h / 2 ? 0 : 1)) % 2 ? '#cfc4e8' : '#a697cc';
    if (side === 'top') return at(spots, x, y) ? '#aef5ea' : x + y < 6 ? V[3] : x + y > w + h - 8 ? V[1] : V[2];
    if (y === h - 1) return V[0];
    if (h > 3 && y === 1 && x % 5 === 2) return '#aef5ea';
    return y === 0 ? V[3] : side === 'back' || side === 'left' ? V[1] : V[2];
  };
  t.box(0, 0, 12, 4, 12, cap([[2, 2, 2, 1], [8, 1], [10, 6, 1, 2], [1, 8], [4, 10, 2, 1]]));
  t.box(0, 16, 6, 3, 6, cap([[1, 1], [3, 3, 1, 1]]));
  t.box(24, 16, 4, 7, 4, (side, x, y, w, h) => {
    if (side === 'front' && (x === 0 || x === 3) && (y === 2 || y === 3)) return y === 2 ? '#d8fff6' : '#4fe0d2';
    if (side === 'front' && (x === 1 || x === 2) && y === 4) return '#54437c';
    return side === 'bottom' ? '#8f82b4' : y > 4 ? '#c3b8dd' : x === w - 1 ? '#cfc6e6' : '#e6e0f4';
  });
  // Netz: Rautenmaschen, unten in Zipfeln auslaufend.
  for (let x = 0; x < 24; x++) for (let y = 0; y < 9; y++) {
    const lx = x % 12, end = 8 - [0, 0, 1, 2, 1, 0, 0, 1, 2, 1, 0, 0][lx];
    const net = y === 0 || (lx + y) % 4 === 0 || (lx - y + 12) % 4 === 0;
    t.px[(27 + y) * 64 + x] = y <= end && net ? (y < 3 ? '#f4eeff' : y < 6 ? '#ddd1f6' : '#bfaee6') : null;
  }
  for (let x = 0; x < 8; x++) for (let y = 0; y < 6; y++) t.px[(16 + y) * 64 + 40 + x] = y <= [5, -1, 3, 4][x % 4] ? (y > 2 ? '#7fe9dc' : '#c3b8dd') : null;
  t.save('entity/veilcap');
}

// ---------- Items ----------
function item(name, pal, rows) {
  const px = new Array(256).fill(null);
  rows.forEach((r, y) => [...r].forEach((c, x) => { if (c !== '.') px[y * 16 + x] = pal[c]; }));
  png('item/' + name, 16, 16, px);
}
item('raw_puffball', { o: '#8d7650', p: '#b79f72', h: '#fffaf0', w: '#f1e8d3', s: '#d9ccae', r: '#cbb88f' }, [
  '................',
  '.....pppppp.....',
  '...pphhhhhhoo...',
  '..phhhhwwwwwwo..',
  '.phhwwwwwwswwwo.',
  '.phwwwsswwwwwwo.',
  '.phwwwwwwwwwswo.',
  '.pwwwswwwwwwwwo.',
  '.orwwwwwwsswwro.',
  '.orrwwwwwwwwrro.',
  '..oorrwwwwrroo..',
  '....oorwwroo....',
  '.....owwsso.....',
  '.....owsssro....',
  '......ooooo.....',
  '................']);
item('cooked_puffball', { o: '#6e3f17', p: '#a4662a', h: '#f2c468', w: '#dd9f42', s: '#bd7a2c', r: '#a4662a', k: '#5a3013', c: '#f7e6bd' }, [
  '................',
  '.....pppppp.....',
  '...pphhhhkhoo...',
  '..phhhhwkkwwwo..',
  '.phhkwwkkwwskwo.',
  '.phkkwkkwwwkkwo.',
  '.pkkwwkwwwkkwso.',
  '.pkwswwwwkkwwwo.',
  '.orwwwkwkkwswro.',
  '.osrwkkwkwwwrso.',
  '..oosrkwwwrsoo..',
  '....oocccooo....',
  '.....occcso.....',
  '.....occssro....',
  '......ooooo.....',
  '................']);
item('spore_pouch', { V: '#43346a', v: '#655194', m: '#8a76bd', l: '#b3a1de', c: '#aef5ea', o: '#4b3322', b: '#8d6540', h: '#b0855a', d: '#6b4a2f', t: '#d9c08a', u: '#a88d58', g: '#a5d65a', G: '#d6f28c' }, [
  '................',
  '......vvvv......',
  '....vvllmmvv....',
  '...vlllcmmmmV...',
  '..vlcllmmmcmvV..',
  '..VVVVVVVVVVVV..',
  '.....utttuu.....',
  '....ohhbbbdo....',
  '...ohhbbbbbdo...',
  '...ohbbGgbbdo...',
  '...ohbGgbbgdo...',
  '...obbbgbbbdo...',
  '...odbgbbbddo...',
  '....oddbbddo....',
  '.....oooooo.....',
  '................']);
// Spawn-Eier: gemeinsame Eiform, jedes trägt das Gesicht seines Wesens.
function egg(name, fn) {
  const span = [null, [6, 9], [5, 10], [4, 11], [4, 11], [3, 12], [3, 12], [2, 13], [2, 13], [2, 13], [2, 13], [2, 13], [3, 12], [4, 11], [5, 10], null];
  const px = new Array(256).fill(null);
  for (let y = 1; y < 15; y++) for (let x = span[y][0]; x <= span[y][1]; x++) {
    const up = span[y - 1], down = span[y + 1];
    const edge = x === span[y][0] || x === span[y][1] || !up || x < up[0] || x > up[1] || !down || x < down[0] || x > down[1];
    px[y * 16 + x] = fn(x, y, edge, x + y < 13);
  }
  png('item/' + name + '_spawn_egg', 16, 16, px);
}
egg('mushling', (x, y, edge, lit) => {
  if (y < 8) return edge ? '#7d1a20' : at([[6, 3, 2, 2], [9, 5, 2, 2], [4, 6, 2, 1]], x, y) ? '#f7ecd9' : lit ? '#e0584a' : '#c93631';
  if (y === 8) return '#7d1a20';
  if (at([[5, 10, 1, 2], [10, 10, 1, 2]], x, y)) return '#1d1410';
  if (at([[7, 10, 2, 2]], x, y)) return x === 7 ? '#ecc9a8' : '#cfa180';
  return edge ? '#ab987a' : lit || x < 6 ? '#f6eed8' : x > 10 ? '#cfbf9d' : '#e9ddc0';
});
egg('puffroller', (x, y, edge, lit) => {
  if (at([[4, 7], [5, 8, 2, 1], [11, 7], [9, 8, 2, 1]], x, y)) return '#6b5233';
  if (at([[5, 9, 2, 1], [9, 9, 2, 1]], x, y)) return x === 6 || x === 9 ? '#e8742a' : '#2a1d14';
  if (at([[6, 12, 4, 1]], x, y)) return '#3a281b';
  if (at([[7, 2, 2, 1]], x, y)) return '#33241a';
  if (edge) return '#9d8b6a';
  if (at([[6, 4], [9, 5], [4, 11], [11, 11], [7, 6]], x, y)) return '#a98d62';
  return lit ? '#f3ecd8' : x + y > 20 ? '#c5b592' : '#e2d6b9';
});
egg('morel_lurker', (x, y, edge, lit) => {
  if (y < 9) {
    if (edge) return '#7a5830';
    const row = Math.floor(y / 3), cx = (x + (row % 2) * 2) % 4;
    return y % 3 === 0 || cx === 0 ? (lit ? '#cfa765' : '#b38a4e') : y % 3 === 1 ? '#3f2817' : '#5a3b22';
  }
  if (y === 9) return '#3f2817';
  if (at([[5, 10], [10, 10]], x, y)) return '#22150c';
  if (at([[5, 11], [10, 11]], x, y)) return '#ffb13d';
  return edge ? '#96845f' : x > 10 ? '#bfae88' : x < 6 ? '#efe4c6' : '#dccda9';
});
egg('veilcap', (x, y, edge, lit) => {
  if (y < 7) return edge ? '#43346a' : at([[7, 3], [5, 5], [9, 4, 1, 2]], x, y) ? '#aef5ea' : lit ? '#b3a1de' : '#8a76bd';
  if (y === 7) return '#43346a';
  if (at([[6, 9], [9, 9]], x, y)) return '#d8fff6';
  if (at([[6, 10], [9, 10]], x, y)) return '#4fe0d2';
  if (edge) return '#8a76bd';
  return (x + y) % 4 === 0 || (x - y + 16) % 4 === 0 ? '#f4eeff' : '#655194';
});
console.log('Pilzwesen gemalt.');
