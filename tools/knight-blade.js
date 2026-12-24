// Zackenkrone, das Großschwert des Hohlen Königs. Eine Quaderliste für alles: Boss-Modellteil (CryptKnightModel, Kind
// "sword"), 64x64-Waffentextur (im Boss-Bild ab 0,64 und als item/knight_blade_model.png) und das 3D-Modell in der Hand.
// Waffenraum wie im Modell: Ursprung = Mitte der Faust, -y zeigt zur Spitze. Wird von tools/knight-designs.js benutzt.
// paint(f, x, y, fw, fh, k): f = Seite, x/y auf der Seite (vorn und hinten zeigen dasselbe Bild), k = Licht der Seite.
// Rückgabe Farbe, '*farbe' leuchtet, null = durchsichtig. mask = Umriss der Vorderseite, Ränder und Deckel folgen ihm.
const t = (r, i) => r[Math.max(0, Math.min(r.length - 1, Math.round(i)))];

// Dieselben Töne wie im Inventarbild: je Material vier Stufen, Licht links oben, Schatten rechts unten.
const STEEL = ['3a4258', '6e7a90', 'aab4c6', 'e2e8f0'];
const GOLD = ['5a3010', 'a8701e', 'e0aa3a', 'f8dc7c'];
const LEATHER = ['241208', '3e2210', '5a341a', '7a4a26'];
const SOUL = ['2aa8c0', '6ae4f4', '8af0ff'];
const GROOVE = '1a2c3c';

// Klinge 10 breit: Mitte 6, außen je 2 Spalten für drei große Zinken pro Seite (oben flach, darunter abgestuft).
const TEETH = [2, 2, 1, 1, 0, 0];
const bladeMask = Array.from({ length: 28 }, (_, y) => {
  if (y < 4) return ['....xx....', '...xxxx...', '...xxxx...', '..xxxxxx..'][y];
  const w = y < 22 ? TEETH[(y - 4) % 6] : 0;
  return '.'.repeat(2 - w) + 'x'.repeat(6 + 2 * w) + '.'.repeat(2 - w);
});

const PARTS = [
  { // Griff: Lederwicklung in zwei Tönen, Goldring oben und unten
    from: [-1, -4, -1], size: [2, 8, 2], uv: [0, 0],
    paint: (f, x, y, fw, fh, k) => (y === 0 || y === fh - 1 ? t(GOLD, 2 + Math.min(0, k)) : t(LEATHER, (y % 2 ? 3 : 1) + Math.min(0, k))),
  },
  { // Knauf mit Seelenstein
    from: [-1.5, 4, -1.5], size: [3, 3, 3], uv: [8, 0],
    paint: (f, x, y, fw, fh, k) => ((f === 'front' || f === 'back') && x === 1 && y === 1 ? '*' + SOUL[2] : t(GOLD, 2 + k - (y === 2 ? 1 : 0))),
  },
  { // Krone als Parierstange: Reif mit Seelenstein in der Mitte ...
    from: [-7, -7, -1.5], size: [14, 3, 3], uv: [20, 0],
    paint: (f, x, y, fw, fh, k) => {
      if (f === 'top') return GOLD[2];
      if (f === 'bottom') return GOLD[0];
      if (f !== 'front' && f !== 'back') return t(GOLD, 2 + k - (y === 2 ? 1 : 0));
      if (y === 1 && (x === 6 || x === 7)) return '*' + SOUL[x === 6 ? 2 : 1];
      return [GOLD[3], GOLD[2], GOLD[1]][y];
    },
  },
  { // ... und fünf Zacken darauf, die linke Kante jeder Zacke im Licht
    from: [-7, -9, -1.5], size: [14, 2, 3], uv: [20, 6], mask: ['x..x..xx..x..x', 'xx.xx.xx.xx.xx'],
    paint: (f, x, y, fw, fh, k) => {
      if (f === 'top') return GOLD[3];
      if (f !== 'front' && f !== 'back') return t(GOLD, 2 + k);
      return x === 0 || x === 3 || x === 6 || x === 10 || x === 13 ? GOLD[3] : GOLD[2];
    },
  },
  { // Klinge aus Nachtstahl, wie bei Vanilla nach Kanten schattiert: Ober- und linke Kanten hell, rechte Kanten und
    // Unterseiten der Zinken dunkel, innen links hell und rechts Mittelton; in der Mitte die Rinne unter der Runenleiste.
    from: [-5, -34, -0.5], size: [10, 28, 1], uv: [0, 16], mask: bladeMask,
    paint: (f, x, y, fw, fh, k) => {
      if (f === 'top') return STEEL[3];
      if (f === 'bottom') return STEEL[0];
      if (f === 'left' || f === 'right') return t(STEEL, 2 + k);
      const on = (a, b) => b >= 0 && b < fh && a >= 0 && a < fw && bladeMask[b][a] === 'x', left = x < 5;
      if (x === 4 || x === 5) return y > 2 && y < 25 ? GROOVE : STEEL[3 - (y > 2 ? 1 : 0)];
      if (!on(x, y - 1)) return left ? STEEL[3] : STEEL[2];
      if (!on(x - 1, y)) return STEEL[3];
      if (!on(x + 1, y)) return STEEL[0];
      if (!on(x, y + 1)) return left ? STEEL[1] : STEEL[0];
      return left ? STEEL[2] : STEEL[1];
    },
  },
  { // Runenleiste in der Rinne, eine Spur dicker als die Klinge, damit sie im Item allein leuchten kann
    from: [-1, -31, -0.5], size: [2, 21, 1], uv: [24, 16], grow: 0.1, glow: true,
    paint: (f, x) => '*' + (f === 'front' || f === 'back' ? SOUL[x === 0 ? 2 : 1] : SOUL[1]),
  },
];

const FACES = (u, v, w, h, d) => [['top', u + d, v, w, d], ['bottom', u + d + w, v, w, d], ['right', u, v + d, d, h], ['front', u + d, v + d, w, h],
  ['left', u + d + w, v + d, d, h], ['back', u + 2 * d + w, v + d, w, h]];
const SH = { top: 1, front: 0, right: 0, left: -1, back: 0, bottom: -2 };

// Malt alle Teile; set(x, y, farbe, leuchtet) bekommt Koordinaten in der 64x64-Fläche.
function paint(set) {
  for (const p of PARTS) {
    const [u, v] = p.uv, [w, h, d] = p.size, m = p.mask;
    for (const [f, fx, fy, fw, fh] of FACES(u, v, w, h, d)) for (let y = 0; y < fh; y++) for (let x = 0; x < fw; x++) {
      const lx = f === 'back' ? fw - 1 - x : x; // Rückseite zeigt dasselbe Bild wie vorn
      if (m) {
        const mx = f === 'right' ? 0 : f === 'left' ? w - 1 : lx, my = f === 'top' ? 0 : f === 'bottom' ? h - 1 : y;
        if (m[my][mx] === '.') continue;
      }
      const c = p.paint(f, lx, y, fw, fh, SH[f]);
      if (c) set(fx + x, fy + y, c.replace('*', ''), c[0] === '*');
    }
  }
}

// Inventarbild 16x16, gebaut wie die Vanilla-Schwerter: Klinge auf derselben Diagonale, 3 Pixel innen plus Umriss
// (links oben heller Umriss, rechts unten dunkelster Ton), Glanz links, Mitte als Rinne (hier die Runen), Parierstange
// 2 breit quer, Griff und Knauf an derselben Stelle. Eigen sind die je zwei Zinken an beiden Schneiden (spiegelgleich)
// und die Krone: je zwei hohe Zacken an beiden Enden der Parierstange, Seelenstein in der Mitte und als runder Knauf.
const ICON = [[
  '.............ppp',
  '............pWWo',
  '.........pppWRLo',
  '..H......pWWRLo.',
  '..G.H....pWRmo..',
  '..G.G.pppWRmmo..',
  '..ggG.pLLRmooo..',
  '..gGg.pLRmo.....',
  '...gGgLRmmo.....',
  '...gGGRmooo.....',
  '....gsgn........',
  '...bBnggnggG....',
  '..blK.nngn......',
  '.gBK....nnggG...',
  'gsg.............',
  '.n..............',
], { p: '3a4258', o: '141826', W: 'e2e8f0', L: 'aab4c6', m: '6e7a90', R: '6ae4f4', s: '8af0ff',
  H: 'f8dc7c', G: 'e0aa3a', g: 'a8701e', n: '5a3010', l: '7a4a26', B: '5a341a', b: '3e2210', K: '241208' }];
if (ICON[0].length !== 16 || ICON[0].some(r => r.length !== 16)) throw new Error('Inventarbild nicht 16x16');
for (const p of PARTS) if (p.mask && (p.mask.length !== p.size[1] || p.mask.some(r => r.length !== p.size[0]))) throw new Error('Maske passt nicht');

// 3D-Modell für die Hand: Item-Raum = Waffenraum um 180° um z gedreht, Faust bei (8, GY, 8).
const GY = -8;
const q = n => Math.round(n * 1000) / 1000;
function itemModel() {
  const uv = a => a.map(n => q(n / 4)); // 64 Pixel -> 0..16
  const elements = PARTS.map(p => {
    const [ex, ey, ez] = p.from, [w, h, d] = p.size, [u, v] = p.uv, g = p.grow || 0;
    const from = [8 - ex - w, GY - ey - h, ez + 8 - g].map(q), to = [8 - ex, GY - ey, ez + d + 8 + g].map(q);
    for (const n of [...from, ...to]) if (n < -16 || n > 32) throw new Error('Item-Modell zu groß: ' + n);
    const faces = {};
    const face = (dir, a) => { faces[dir] = { uv: uv(a), texture: '#blade' }; };
    face('north', [u + d, v + d, u + d + w, v + d + h]); face('south', [u + 2 * d + w, v + d, u + 2 * d + 2 * w, v + d + h]);
    face('east', [u, v + d, u + d, v + d + h]); face('west', [u + d + w, v + d, u + 2 * d + w, v + d + h]);
    face('up', [u + d + w, v + d, u + d, v]); face('down', [u + d + 2 * w, v + d, u + d + w, v]);
    return p.glow ? { from, to, light_emission: 15, faces } : { from, to, faces };
  });
  // Griff dorthin, wo Vanilla den Schwertgriff hat; z = Neigung der Klinge, s = Größe.
  const hand = (s, z, target, ry) => {
    const r = z * Math.PI / 180, dy = (GY - 8) * s;
    const v = [0, dy * Math.cos(r), -dy * Math.sin(r)];
    return { rotation: [0, ry, ry < 0 ? z : -z], translation: target.map((n, i) => q(n - v[i])), scale: [s, s, s] };
  };
  return {
    textures: { blade: 'lostchapters:item/knight_blade_model', particle: 'lostchapters:item/knight_blade' },
    elements,
    display: {
      thirdperson_righthand: hand(0.6, 10, [0, -3.1, 1.75], -90),
      thirdperson_lefthand: hand(0.6, 10, [0, -3.1, 1.75], 90),
      firstperson_righthand: hand(0.38, -20, [-0.5, -2.4, -0.84], -90),
      firstperson_lefthand: hand(0.38, -20, [-0.5, -2.4, -0.84], 90),
      head: { translation: [0, 12, 0], scale: [0.6, 0.6, 0.6] },
    },
  };
}

module.exports = { paint, ICON, itemModel };
