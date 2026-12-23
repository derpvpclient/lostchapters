// Drei Waffen-Entwürfe für den Hohlen König (Gruftritter). Jede Waffe besteht aus Quadern im Waffenraum:
// Ursprung = Mitte der Faust, -y zeigt zur Spitze (Modellkoordinaten wie in CryptKnightModel).
// Aus derselben Liste entstehen das Boss-Modellteil, die 64x64-Waffentextur (im Boss-Bild bei 0,64 und als
// item/knight_blade_model.png) und das 3D-Item-Modell für die Hand. Umschalten: node tools/weapon-draft.js a|b|c
// Malfunktion paint(f, x, y, fw, fh, k): f = Seite, x/y auf der Seite (Vorder- und Rückseite zeigen dasselbe Bild),
// k = Licht der Seite (+1 oben, 0 vorn, -1 hinten/links, -2 unten). Rückgabe Farbe, '*farbe' leuchtet, null = durchsichtig.
const t = (r, i) => r[Math.max(0, Math.min(r.length - 1, Math.round(i)))];
const pix = (rows, legend, x, y) => { const ch = rows[y][x]; if (ch === '.') return null; const v = legend[ch]; return typeof v === 'function' ? v(x, y) : v; };

const G = ['5a3010', '8a5418', 'b88024', 'e0aa3a', 'f8dc7c'];
const L = ['2a160c', '442616', '623a20'];
const S = ['232438', '2f3450', '3e4866', '515f80', '687b9c', '8698b6', 'b0bfd4'];
const BL = ['3a4258', '4c566a', '6e7a90', '96a2b6', 'bcc6d6', 'e2e8f0'];
const BONE = ['6a5e4c', '958870', 'beb294', 'e2dac2', 'f8f4e4'];
const SOUL = ['1c6c80', '2aa8c0', '6ae4f4', 'c8fcff'];
const GROOVE = '1a2c3c';

// Ledergriff mit Goldring oben und unten
const grip = (f, x, y, fw, fh, k) => (y === 0 || y === fh - 1 ? t(G, 2 + Math.min(0, k)) : (y + x) % 3 === 0 ? L[0] : t(L, (y % 2 ? 1 : 2) + Math.min(0, k)));
// Goldknauf mit Seelenstein vorn und hinten
const pommel = (f, x, y, fw, fh, k) => ((f === 'front' || f === 'back') && x === 1 && y === fh - 2 ? '*' + SOUL[3] : t(G, 3 + k - (y === fh - 1 ? 1 : 0)));
const goldBar = (f, x, y, fw, fh, k) => {
  if ((f === 'front' || f === 'back') && (x === 0 || x === fw - 1)) return t(G, 4 - y * 2);
  return t(G, 3 + k - y);
};
const runes = ['10', '11', '01', '00', '11', '10', '01', '11'];
const runeAt = (y, x) => (y % 3 !== 2) && runes[Math.floor(y / 3) % 8][x] === '1';

const DRAFTS = {
  // A: Zackenkrone. Königs-Großschwert mit gezackten Schneiden, die Parierstange ist eine Goldkrone, die Rinne glüht.
  a: {
    name: 'Zackenkrone',
    parts: [
      { uv: [0, 0], from: [-1, -4, -1], size: [2, 9, 2], paint: grip },
      { uv: [8, 0], from: [-1.5, 5, -1.5], size: [3, 3, 3], paint: pommel },
      { uv: [20, 0], from: [-6, -6, -1.5], size: [12, 2, 3], paint: goldBar },
      { // Kronenzacken auf der Parierstange (Mitte steckt in der Klinge)
        uv: [0, 12], from: [-6, -10, 0], size: [12, 4, 0],
        paint: (f, x, y) => pix(['H..........d', 'HG.H....g.gd', 'HGHG....gdgd', 'GGGG....gggd'], { H: G[4], G: G[3], g: G[2], d: G[1] }, x, y),
      },
      { // Klingenkern: Nachtstahl mit Runenrinne
        uv: [50, 0], from: [-2, -34, -0.5], size: [4, 28, 1],
        mask: ['.xx.', ...Array(27).fill('xxxx')],
        paint: (f, x, y, fw, fh, k) => {
          if (f === 'top') return BL[4]; if (f === 'bottom') return BL[1];
          if (f === 'left' || f === 'right') return t(BL, 3 + k);
          if (x === 0) return BL[4 - (y > 20 ? 1 : 0)]; if (x === 3) return BL[1];
          if (y < 3 || y > 25) return x === 1 ? BL[3] : BL[2];
          return runeAt(y - 3, x - 1) ? '*' + (y % 3 === 0 ? SOUL[3] : SOUL[2]) : GROOVE;
        },
      },
      { // gezackte Schneiden links und rechts, Zähne zeigen zur Spitze
        uv: [0, 17], from: [-5, -32, 0], size: [10, 21, 0],
        paint: (f, x, y) => {
          const r = y % 4, left = x < 3, e = left ? x : 9 - x; // e = Abstand vom Außenrand
          if (x >= 3 && x <= 6) return null;
          const width = y >= 19 ? 3 : [3, 2, 1, 1][r]; // Zahnspitze oben außen, darunter schräg zurück zur Klinge
          if (e < 3 - width) return null;
          if (left) return e === 0 ? BL[5] : e === 1 ? BL[4] : BL[3];
          return e === 0 ? BL[2] : e === 1 ? BL[3] : BL[2];
        },
      },
    ],
    // Inventarbild: Diagonale wie ein Schwert, Zacken an beiden Schneiden, Kronen-Parierstange
    icon: [[
      '.............ppo',
      '............pWco',
      '.........pppWcdo',
      '..........pWRdo.',
      '.........pWcdoo.',
      '....H.pppWRdo...',
      '...H...pWcdo....',
      '...nG.pWRdoo....',
      '....nGWcdo......',
      '.....nsdo.......',
      '....BbnG........',
      '...BbK..G.H.....',
      '..BbK....g......',
      '.BbK............',
      'sGK.............',
      'Gn..............',
    ], { p: '7e8aa2', o: '1e2232', W: 'eef2f8', c: '1a2a3a', R: '7af0ff', d: '56607a',
      H: 'f8dc7c', G: 'e0aa3a', g: 'a8701e', n: '7a4a14', B: '7a4a26', b: '553018', K: '1e1008', s: 'c8fcff' }],
    third: { s: 0.6, z: 10 }, first: { s: 0.4, z: 5 },
  },

  // B: Seelensense. Schwarzer Eisenschaft mit Goldringen, oben eine kleine Krone, aus der eine Sichel aus Seelenstahl
  // wächst; die Schneide innen glüht.
  b: {
    name: 'Seelensense',
    parts: [
      { // Schaft, Faust bei Zeile 26
        uv: [0, 0], from: [-1, -26, -1], size: [2, 34, 2],
        paint: (f, x, y, fw, fh, k) => {
          if (f === 'top' || f === 'bottom') return G[2];
          if (y === 0 || y === 11 || y >= fh - 2) return t(G, 3 + Math.min(0, k) - (y === fh - 1 ? 1 : 0));
          if (y >= 22 && y <= 30) return (y + x) % 3 === 0 ? L[0] : t(L, (y % 2 ? 1 : 2) + Math.min(0, k));
          return t(S, 2 + k + (x === 0 ? 1 : 0));
        },
      },
      { // Kronenring mit Seelenstein
        uv: [8, 0], from: [-2, -29, -2], size: [4, 3, 4],
        paint: (f, x, y, fw, fh, k) => {
          if (f === 'top') return (x + y) % 2 ? G[2] : G[4];
          if (f === 'bottom') return G[1];
          if ((f === 'front' || f === 'back') && y === 1 && (x === 1 || x === 2)) return '*' + SOUL[x === 1 ? 3 : 2];
          if (y === 0) return x % 2 === 0 ? t(G, 4 + Math.min(0, k)) : t(G, 2 + Math.min(0, k));
          return t(G, 3 + k - (y === fh - 1 ? 1 : 0));
        },
      },
      { // Dorn oben
        uv: [24, 0], from: [-0.5, -36, -0.5], size: [1, 7, 1],
        mask: ['.', 'x', 'x', 'x', 'x', 'x', 'x'],
        paint: (f, x, y, fw, fh, k) => (f === 'bottom' ? BL[1] : t(BL, 4 + k - (y > 3 ? 1 : 0))),
      },
      { // Sichel: oben der Rücken im Licht, innen die glühende Schneide; Spitze hängt nach unten
        uv: [0, 40], from: [-21, -38, 0], size: [20, 14, 0],
        paint: (f, x, y) => pix([
          '........aaaaaa......',
          '......aaWWWWLLaa....',
          '....aaWWLLLLLmmmaa..',
          '...aWWLLLmmmmmmmmmo.',
          '..aWLLmmmmddddmmmmmo',
          '.aWLmmmdddeeeeddmmmo',
          '.aLmmddeee....eeddmo',
          'aLmddee.........edmo',
          'aLmde............emo',
          'aLde..............eo',
          'ame...............eo',
          'ae.................o',
          'ae.................o',
          'e...................',
        ], { a: BL[3], W: BL[5], L: BL[4], m: BL[3], d: BL[2], o: BL[1], e: '*' + SOUL[2] }, x, y),
      },
    ],
    icon: [[
      '...l......aaa...',
      '...lW...aaWWLa..',
      '...LS..aWLLmmo..',
      '..nGGnaWLmddmmo.',
      '..gssgLmde.edmo.',
      '..ngGndee...emo.',
      '...SsLe......eo.',
      '..SsKe........e.',
      '..SsK...........',
      '.SsK............',
      '.SsK............',
      'nGgn............',
      'LkK.............',
      'kK..............',
      'gn..............',
      '................',
    ], { l: 'e2e8f0', W: 'bcc6d6', L: '96a2b6', a: '96a2b6', m: '6e7a90', d: '4c566a', o: '2e3448', e: '6ae4f4',
      S: '515f80', s: '2f3450', K: '161828', G: 'e0aa3a', g: 'b88024', n: '7a4a14', k: '442616' }],
    third: { s: 0.6, z: 10 }, first: { s: 0.4, z: 5 },
  },

  // C: Hohlklinge. Zweihänder mit hohlem Klingenfenster wie die offene Brust des Königs, darin flackert ein
  // Seelenfaden; die Parierstange trägt zwei Hörner wie sein Helm.
  c: {
    name: 'Hohlklinge',
    parts: [
      { uv: [0, 0], from: [-1, -6, -1], size: [2, 12, 2], paint: grip },
      { uv: [8, 0], from: [-1.5, 6, -1.5], size: [3, 2, 3], paint: pommel },
      { uv: [20, 0], from: [-5, -8, -1.5], size: [10, 2, 3],
        paint: (f, x, y, fw, fh, k) => (y === 1 && f !== 'top' ? t(G, 3 + Math.min(0, k)) : t(S, 4 + k - y + (x === 0 ? 1 : 0))) },
      ...[-6, 4].map(x0 => ({ // Hörner, Wurzel dunkel, Spitze hell
        uv: [46, 0], from: [x0, -12, -1], size: [2, 4, 2],
        paint: (f, x, y, fw, fh, k) => (f === 'top' ? BONE[4] : f === 'bottom' ? BONE[0] : t(BONE, 4 - y + Math.min(0, k) - (y === 2 ? 1 : 0))),
      })),
      ...[[-4, 0], [2, 6]].map(([x0, u]) => ({ // Klingenholme links (hell) und rechts (dunkel)
        uv: [u, 14], from: [x0, -34, -0.5], size: [2, 26, 1],
        paint: (f, x, y, fw, fh, k) => {
          const lit = x0 < 0 ? 1 : 0;
          if (f === 'top') return BL[4]; if (f === 'bottom') return BL[1];
          if (f === 'left' || f === 'right') return t(BL, 2 + lit + k);
          const outer = lit ? x === 0 : x === 1;
          return outer ? BL[lit ? 5 : 2] : BL[lit ? 3 : 1];
        },
      })),
      { // Fuß der Klinge unter dem Fenster, mit Rune
        uv: [12, 14], from: [-2, -14, -0.5], size: [4, 6, 1],
        paint: (f, x, y, fw, fh, k) => {
          if (f !== 'front' && f !== 'back') return t(BL, 2 + k);
          if (y === 0) return BL[1];
          return (x === 1 || x === 2) && y >= 2 && y <= 4 && (y !== 3 || x === 1) ? '*' + SOUL[y === 2 ? 3 : 2] : GROOVE;
        },
      },
      { // Spitze
        uv: [12, 21], from: [-4, -40, -0.5], size: [8, 6, 1],
        mask: ['...xx...', '..xxxx..', '..xxxx..', '.xxxxxx.', '.xxxxxx.', 'xxxxxxxx'],
        paint: (f, x, y, fw, fh, k) => {
          if (f === 'top') return BL[5]; if (f === 'bottom') return BL[1];
          if (f === 'left' || f === 'right') return t(BL, 3 + k);
          if (y === 5 && x > 1 && x < 6) return BL[1]; // Schatten über dem Fenster
          return x < 4 ? BL[x < 2 ? 5 : 4] : BL[x > 5 ? 2 : 3];
        },
      },
      { // Seelenfaden im Fenster
        uv: [32, 14], from: [-2, -34, 0], size: [4, 20, 0],
        paint: (f, x, y) => {
          const p = [1, 1, 2, 2, 2, 1, 1, 0, 1, 2, 2, 1, 1, 1, 2, 3, 2, 1, 2, 1][y];
          if (x === p) return '*' + (y % 5 === 2 ? SOUL[3] : SOUL[2]);
          if ((y === 4 && x === 0) || (y === 12 && x === 3)) return '*' + SOUL[1];
          return null;
        },
      },
    ],
    icon: [[
      '..............po',
      '.............pWo',
      '...........pWLdo',
      '..........pW.edo',
      '.........pW..do.',
      '....h...pWe.do..',
      '...h...pW..do...',
      '...S..pW.edo....',
      '....SpWLRdo.....',
      '.....Ss.........',
      '....BbSs........',
      '...BbK.Ss.h.....',
      '..BbK...Sh......',
      '.BbK............',
      'GsK.............',
      'nG..............',
    ], { p: '7e8aa2', o: '1e2232', W: 'eef2f8', L: 'b8c2d4', d: '56607a', R: '7af0ff', e: '6ae4f4',
      h: 'e2dac2', S: '8698b6', s: '3e4866', G: 'e0aa3a', n: '7a4a14', B: '7a4a26', b: '553018', K: '1e1008' }],
    third: { s: 0.6, z: 10 }, first: { s: 0.4, z: 5 },
  },
};

const FACES = (u, v, w, h, d) => [['top', u + d, v, w, d], ['bottom', u + d + w, v, w, d], ['right', u, v + d, d, h], ['front', u + d, v + d, w, h],
  ['left', u + d + w, v + d, d, h], ['back', u + 2 * d + w, v + d, w, h]];
const SH = { top: 1, front: 0, right: 0, left: -1, back: 0, bottom: -2 };

// Malt alle Teile eines Entwurfs; set(x, y, farbe, leuchtet) bekommt Koordinaten innerhalb der 64x64-Fläche.
function paintWeapon(draft, set) {
  for (const p of draft.parts) {
    const [u, v] = p.uv, [w, h, d] = p.size, m = p.mask;
    for (const [f, fx, fy, fw, fh] of FACES(u, v, w, h, d)) for (let y = 0; y < fh; y++) for (let x = 0; x < fw; x++) {
      const lx = f === 'back' ? fw - 1 - x : x; // Rückseite zeigt dasselbe Bild wie vorn
      if (m) { // Ausschnitt: Seiten und Deckel folgen dem Rand der Vorderseite
        const mx = f === 'right' ? 0 : f === 'left' ? w - 1 : lx, my = f === 'top' ? 0 : f === 'bottom' ? h - 1 : y;
        if (m[my][mx] === '.') continue;
      }
      const c = p.paint(f, lx, y, fw, fh, SH[f]);
      if (!c) continue;
      if (c[0] === '*') set(fx + x, fy + y, c.slice(1), true); else set(fx + x, fy + y, c, false);
    }
  }
}

const GY = -8; // Höhe der Faust im Item-Modell (Platz für lange Klingen bis y = 32)
const q = n => Math.round(n * 1000) / 1000;
// 3D-Item-Modell aus denselben Quadern: Item-Raum = Modellraum um 180° um z gedreht.
function itemModel(draft) {
  const uv = a => a.map(n => q(n / 4)); // 64 Pixel -> 0..16
  const elements = draft.parts.map(p => {
    const [ex, ey, ez] = p.from, [w, h, d] = p.size, [u, v] = p.uv;
    const from = [8 - ex - w, GY - ey - h, ez + 8].map(q), to = [8 - ex, GY - ey, ez + d + 8].map(q);
    for (const n of [...from, ...to]) if (n < -16 || n > 32) throw new Error('Item-Modell zu groß: ' + n);
    const faces = {};
    const face = (dir, a) => { faces[dir] = { uv: uv(a), texture: '#blade' }; };
    if (w && h) { face('north', [u + d, v + d, u + d + w, v + d + h]); face('south', [u + 2 * d + w, v + d, u + 2 * d + 2 * w, v + d + h]); }
    if (d && h) { face('east', [u, v + d, u + d, v + d + h]); face('west', [u + d + w, v + d, u + 2 * d + w, v + d + h]); }
    if (w && d) { face('up', [u + d + w, v + d, u + d, v]); face('down', [u + d + 2 * w, v + d, u + d + w, v]); }
    return { from, to, faces };
  });
  // Griffmitte liegt bei (8, GY, 8); Verschiebung so, dass sie dort sitzt, wo Vanilla den Schwertgriff hat.
  const hand = (s, z, target, ry) => {
    const r = z * Math.PI / 180, dy = (GY - 8) * s; // Vektor Mitte -> Griff ist (0, dy, 0)
    const x = -dy * Math.sin(r), y = dy * Math.cos(r); // Drehung um z
    const v = [0, y, x]; // nach Drehung um y (±90°, links mit gespiegeltem z-Winkel) landet x auf z
    return { rotation: [0, ry, ry < 0 ? z : -z], translation: target.map((n, i) => q(n - v[i])), scale: [s, s, s] };
  };
  const tp = draft.third, fp = draft.first;
  return {
    textures: { blade: 'lostchapters:item/knight_blade_model', particle: 'lostchapters:item/knight_blade' },
    elements,
    display: {
      thirdperson_righthand: hand(tp.s, tp.z, [0, -3.1, 1.75], -90),
      thirdperson_lefthand: hand(tp.s, tp.z, [0, -3.1, 1.75], 90),
      firstperson_righthand: hand(fp.s, fp.z, [1.13, -2.22, -0.84], -90),
      firstperson_lefthand: hand(fp.s, fp.z, [1.13, -2.22, -0.84], 90),
      head: { rotation: [0, 0, 0], translation: [0, 12, 0], scale: [0.6, 0.6, 0.6] },
    },
  };
}

// Java-Zeilen für das Kind "sword" am rechten Arm.
function javaPart(draft) {
  const n = v => (Number.isInteger(v) ? String(v) : v + 'F');
  const boxes = draft.parts.map(p => `.texOffs(${p.uv[0]}, ${p.uv[1] + 64}).addBox(${[...p.from, ...p.size].map(n).join(', ')})`);
  return `rightArm.addOrReplaceChild("sword", c()\n\t\t\t${boxes.join('\n\t\t\t')},\n\t\t\tPartPose.offset(0, 13, 0));`;
}

for (const [k, d] of Object.entries(DRAFTS)) {
  if (d.icon[0].length !== 16 || d.icon[0].some(r => r.length !== 16)) throw new Error('Inventarbild nicht 16x16: ' + k);
  for (const p of d.parts) if (p.mask && (p.mask.length !== p.size[1] || p.mask.some(r => r.length !== p.size[0]))) throw new Error('Maske passt nicht: ' + k);
}
module.exports = { DRAFTS, paintWeapon, itemModel, javaPart };
