// Zeichnet die sichtbaren Teile der Boss-Angriffe (entity/boss_hazard.png) und die Bossleisten von Moorwächter, Wrackkrebs und Kraterfürst.
// Aufruf: node tools/boss-textures.js
const fs = require('fs');
const path = require('path');
const zlib = require('zlib');

const RES = path.join(__dirname, '..', 'src', 'main', 'resources');
const TEX = path.join(RES, 'assets', 'lostchapters', 'textures');
const BAR = path.join(RES, 'resourcepacks', 'storm_warden_bar', 'assets', 'lostchapters', 'textures', 'gui', 'sprites', 'boss_bar');

const crc = buf => { let c = 0xffffffff; for (const b of buf) { c ^= b; for (let k = 0; k < 8; k++) c = c & 1 ? 0xedb88320 ^ (c >>> 1) : c >>> 1; } return (c ^ 0xffffffff) >>> 0; };
const chunk = (type, data) => {
  const len = Buffer.alloc(4), sum = Buffer.alloc(4), td = Buffer.concat([Buffer.from(type), data]);
  len.writeUInt32BE(data.length); sum.writeUInt32BE(crc(td));
  return Buffer.concat([len, td, sum]);
};
/** Malt ein Bild: fn(x, y) gibt '#rrggbb' oder null (durchsichtig). */
function draw(file, w, h, fn) {
  const raw = Buffer.alloc((w * 4 + 1) * h);
  for (let y = 0; y < h; y++) for (let x = 0; x < w; x++) {
    const c = fn(x, y);
    if (c) { raw.writeUInt32BE(parseInt(c.slice(1), 16) * 256 + 255, y * (w * 4 + 1) + 1 + x * 4); }
  }
  const head = Buffer.alloc(13); head.writeUInt32BE(w, 0); head.writeUInt32BE(h, 4); head[8] = 8; head[9] = 6;
  fs.writeFileSync(file, Buffer.concat([Buffer.from([137, 80, 78, 71, 13, 10, 26, 10]), chunk('IHDR', head), chunk('IDAT', zlib.deflateSync(raw)), chunk('IEND', Buffer.alloc(0))]));
}
const N = (x, y, s) => { let h = (x * 374761393 + y * 668265263 + s * 2147483647) | 0; h = Math.imul(h ^ (h >>> 13), 1274126177); return ((h ^ (h >>> 16)) >>> 0) / 4294967296; };

// ---------- Angriffe: Würfel im üblichen UV-Schema, 128x128 ----------
const px = new Map();
function box(u, v, w, h, d, paint) {
  for (const [face, fx, fy, fw, fh] of [['top', u + d, v, w, d], ['bottom', u + d + w, v, w, d], ['side', u, v + d, d, h], ['front', u + d, v + d, w, h], ['side', u + d + w, v + d, d, h], ['front', u + 2 * d + w, v + d, w, h]])
    for (let y = 0; y < fh; y++) for (let x = 0; x < fw; x++) px.set((fy + y) * 128 + fx + x, paint(face, x, y, fw, fh));
}
// Moorwurzel: Längsfasern, oben helle Spitze, unten Moos.
const wood = (f, x, y, w, h) => f === 'top' ? '#8f7048' : f !== 'bottom' && y >= h - 2 && N(x, y, 1) < 0.6 ? (x % 2 ? '#5f7a2c' : '#4a6122')
  : ['#3a2817', '#543a22', '#6b4d2e', '#543a22', '#46301b'][(x + (N(x, y >> 2, 2) < 0.25 ? 1 : 0)) % 5];
const thorn = (f, x, y, w, h) => f === 'top' || y < 2 ? '#b8965e' : y < 4 ? '#8f7048' : wood(f, x, y, w, h + 9);
box(0, 0, 5, 10, 5, wood); box(20, 0, 3, 10, 3, thorn); box(32, 0, 2, 9, 2, thorn);
box(40, 0, 2, 5, 2, (f, x, y, w, h) => y === 0 || f === 'top' ? '#8b8f96' : y === h - 1 ? '#33363b' : x ? '#4a4c50' : '#6a6d73');
box(48, 0, 8, 8, 8, (f, x, y) => f === 'top' ? (N(x >> 1, y >> 1, 3) < 0.4 ? '#5f7a2c' : '#4a6122') : y < 2 && N(x, 0, 4) < 0.6 ? '#4a6122' : ['#2e231a', '#3b2d21', '#4a3929'][Math.floor(N(x >> 1, y >> 1, 5) * 3)]);
// Basaltklumpen mit Glutrissen.
const crack = (x, y, s) => {
  // Schmale Adern, die sich nach unten schlängeln, mit Lücken.
  const v = (x + Math.round(Math.sin(y * 0.8 + s) * 1.6) + 70) % 7;
  return v !== 3 || N(x >> 1, y >> 1, s + 2) < 0.25 ? 9 : N(x, y, s + 3) < 0.4 ? 0 : 1;
};
const ember = s => (f, x, y) => { const c = crack(x, y, s); return c === 0 ? '#ffb040' : c === 1 ? '#d8501a' : N(x >> 1, y >> 1, s + 1) < 0.35 ? '#2a1c18' : '#3c2c27'; };
box(80, 0, 8, 8, 8, ember(6)); box(64, 16, 10, 10, 10, ember(8));
// Lava: fließt in Bahnen, unten hell, oben mit dunkler Kruste.
const lava = (f, x, y, w, h) => { const t = y / h + (N(x, y >> 2, 11) - 0.5) * 0.5; return t < 0.12 ? '#8a2a10' : t < 0.35 ? '#d8501a' : t < 0.7 ? '#f07a20' : t < 0.95 ? '#ffb040' : '#ffe08a'; };
box(0, 16, 6, 22, 6, lava);
// Spritzer am Boden: oben offen und gezackt. Darüber läuft die Säule in eine dünne Spitze aus.
box(24, 16, 10, 5, 10, (f, x, y) => f === 'top' || f === 'bottom' || y < 1 + N(x >> 1, 0, 13) * 4 ? null : y === 4 ? '#ffe08a' : N(x, y, 12) < 0.4 ? '#ffb040' : '#f07a20');
box(0, 92, 4, 9, 4, (f, x, y) => f === 'top' || f !== 'bottom' && y < N(x, 1, 16) * 4 ? null : y < 4 ? '#d8501a' : N(x, y >> 1, 17) < 0.5 ? '#f07a20' : '#ffb040');
// Welle: unten tief, nach oben heller, oben Schaum.
const deep = ['#1d5a7e', '#22688f', '#2d7ba3', '#3a8db4', '#4fa3c6'];
const water = o => (f, x, y, w, h) => { const i = Math.max(0, Math.min(4, Math.floor(4.5 - (y + o) / 4))); return (x + y * 3) % 17 < 3 ? deep[Math.min(4, i + 1)] : deep[i]; };
box(0, 48, 48, 9, 8, water(7));
box(0, 68, 48, 7, 5, water(0));
box(0, 82, 48, 3, 4, (f, x, y) => f === 'bottom' ? '#7cc4dc' : (f === 'front' || f === 'side') && y === 2 && N(x >> 1, 0, 14) < 0.45 ? null : N(x >> 1, y, 15) < 0.25 ? '#bfe6f2' : '#f2fbff');
draw(path.join(TEX, 'entity', 'boss_hazard.png'), 128, 128, (x, y) => px.get(y * 128 + x) || null);

// ---------- Bossleisten: Rahmen 256x34 GUI-Pixel bei x-34, y-9. Der Schacht liegt bei 34..215 / 9..13, über der Mitte steht der Name. ----------
function frame(name, paint) {
  const p = Array.from({ length: 34 }, () => Array(256).fill(null));
  const set = (x, y, c) => { x = Math.round(x); y = Math.round(y); if (x >= 0 && y >= 0 && x < 256 && y < 34) p[y][x] = c; };
  /** Halbes Bild als Text, wird nach rechts gespiegelt. Mitte der Leiste liegt zwischen 124 und 125. */
  const emblem = (rows, pal, y0) => rows.forEach((r, y) => [...r].forEach((c, x) => { if (c !== '.') { set(125 - r.length + x, y0 + y, pal[c]); set(124 + r.length - x, y0 + y, pal[c]); } }));
  paint(set, emblem);
  // Dunkle Umrandung um alles, dann der Schacht.
  draw(path.join(BAR, name + '_frame.png'), 256, 34, (x, y) => x >= 34 && x < 216 && y >= 9 && y < 14 ? (y === 9 ? '#060606' : '#121110') : p[y][x]);
}
function outline(set, cells, color) {
  const has = new Set(cells.map(([x, y]) => x + ',' + y));
  for (const [x, y] of cells) for (const [a, b] of [[1, 0], [-1, 0], [0, 1], [0, -1]]) if (!has.has((x + a) + ',' + (y + b))) set(x + a, y + b, color);
  for (const [x, y, c] of cells) set(x, y, c);
}
/** Füllung 182x5, acht Bilder untereinander, plus Glanzpunkt an der Spitze. */
function fill(name, paint) {
  draw(path.join(BAR, name + '.png'), 182, 40, (x, y) => paint(x, y % 5, Math.floor(y / 5)));
  fs.writeFileSync(path.join(BAR, name + '.png.mcmeta'), JSON.stringify({ animation: { frametime: 3, width: 182, height: 5 } }, null, 2));
}
const tip = (name, edge, core) => draw(path.join(BAR, name + '_tip.png'), 5, 9, (x, y) => { const d = Math.abs(x - 2) * 2 + Math.abs(y - 4); return d > 4 ? null : d > 2 ? edge : core; });

// Moorwächter: eine knorrige Wurzel, links ein Bernsteinknoten, Moos hängt herab, in der Mitte sein Gesicht.
frame('bog_warden', (set, emblem) => {
  const cells = [], bark = (x, y, t) => t < 0.2 ? '#8a6a42' : t < 0.55 ? '#6b4d2e' : N(x >> 2, y, 21) < 0.4 ? '#3a2817' : '#4a3420';
  for (let x = 6; x < 250; x++) {
    const e = Math.min(x - 6, 249 - x), thick = Math.min(5 + (Math.sin(x * 0.21) + Math.sin(x * 0.083)) * 0.7, e * 0.22 + 0.6), mid = 11.4 + (e < 26 ? Math.sin((26 - e) * 0.16) * 3.5 * (x < 128 ? 1 : -1) : 0);
    for (let y = Math.ceil(mid - thick); y <= mid + thick; y++) cells.push([x, y, bark(x, y, (y - mid + thick) / (2 * thick))]);
  }
  // Seitenwurzeln an beiden Enden.
  for (const [x0, y0, dx, dy, n] of [[22, 13, -1, 0.7, 13], [28, 7, -0.9, -0.6, 9], [228, 14, 0.9, 0.7, 13], [222, 7, 1, -0.5, 11]]) for (let i = 0; i < n; i++) {
    cells.push([Math.round(x0 + dx * i), Math.round(y0 + dy * i + Math.sin(i * 0.8) * 0.6), i > n - 3 ? '#8a6a42' : '#6b4d2e']);
    if (i < n / 2) cells.push([Math.round(x0 + dx * i), Math.round(y0 + dy * i + Math.sin(i * 0.8) * 0.6) + 1, '#4a3420']);
  }
  outline(set, cells, '#1c130a');
  for (let x = 30; x < 220; x++) {
    if (N(x >> 2, 1, 22) < 0.45) { set(x, 6 + (N(x, 2, 22) < 0.5 ? 0 : 1), '#86a63c'); set(x, 7, '#5f7a2c'); }
    const len = N(x >> 1, 3, 23) < 0.3 ? 2 + N(x >> 1, 4, 23) * 6 : 0;
    for (let y = 0; y < len; y++) if (x % 2 || y < len - 2) set(x, 16 + y, y > len - 2 ? '#86a63c' : x % 2 ? '#5f7a2c' : '#3d5220');
  }
  for (const [cx, cy, r] of [[23, 11, 5], [226, 11, 4]]) for (let y = -r; y <= r; y++) for (let x = -r; x <= r; x++) {
    const d = Math.hypot(x, y);
    if (d <= r + 0.3) set(cx + x, cy + y, d > r - 0.7 ? '#3a2008' : x + y < -r * 0.7 ? '#ffe9a0' : d < r * 0.5 ? '#f8b838' : '#d88418');
  }
  emblem(['..k......kkk', '.khk..kkMMMM', '.khhkkMMmMmm', '..khhkmmmmdm', '...kkmmdmmmm', '...kmdbbbbbb', '...kmbBBBBBB', '...kdbkkkbBB', '...kdbkaakBB', '...kdbkyakbB', '...kmbbkkbbB', '....kmbbbbkk', '....kmmbbkMM', '.....kmmmMmm', '.....kkmmmdm', '......kkmmmm', '.......k.kmd', '..........km'],
    { k: '#1c130a', b: '#4a3420', B: '#6b4d2e', m: '#5f7a2c', M: '#86a63c', d: '#3d5220', a: '#f0a020', y: '#ffe08a', h: '#8a6a42' }, 15);
});
const bubbles = (lo, mid, hi, dot) => (x, y, f) => {
  // Blasen steigen auf und platzen oben.
  const slot = Math.floor(x / 9), at = slot * 9 + Math.floor(N(slot, 1, 31) * 7) + 1, h = 5 - ((f + Math.floor(N(slot, 2, 31) * 8)) % 8);
  if (y === h && x === at) return dot;
  const top = Math.sin((x + f * 5.75) * Math.PI * 2 / 46) * 0.8 + 1;
  return y < top ? hi : y < 3 ? mid : lo;
};
fill('bog_warden_progress', bubbles('#3f6a1a', '#6fa02c', '#a8d048', '#e4f8a0'));
fill('bog_warden_progress_rage', bubbles('#a04a0c', '#e08a1c', '#ffc850', '#fff2b8'));
tip('bog_warden', '#a8d048', '#f4ffd0');

// Kraterfürst: Basaltsäulen mit Glutrissen, Lava tropft herab, in der Mitte seine Maske.
frame('crater_lord', (set, emblem) => {
  const cells = [];
  for (let x = 8; x < 248; x++) {
    const col = Math.floor(x / 6), e = Math.min(x - 8, 247 - x), end = Math.max(0, 26 - e);
    // An den Enden stehen die Säulen ungleich hoch und laufen spitz aus.
    const up = end ? Math.min(3 + N(col, 1, 41) * 7, e * 0.45 + 1) : 4 + (N(col, 2, 41) < 0.4 ? 1 : 0), down = end ? Math.min(3 + N(col, 3, 41) * 7, e * 0.45 + 1) : 4 + (N(col, 4, 41) < 0.4 ? 1 : 0);
    for (let y = Math.ceil(11.5 - up); y <= 11.5 + down; y++) {
      const c = crack(x, y, 42);
      cells.push([x, y, (end > 0 || y > 14) && c === 0 ? '#ffb040' : (end > 0 || y > 14) && c === 1 ? '#d8501a' : x % 6 === 0 ? '#201816' : y < 12.5 - up ? '#8a786e' : x % 6 === 1 ? '#6a5a52' : '#463a36']);
    }
  }
  outline(set, cells, '#120a08');
  for (let x = 38; x < 212; x += 1) if (N(x, 5, 43) < 0.13) {
    const len = 2 + Math.floor(N(x, 6, 43) * 6);
    for (let y = 0; y < len; y++) set(x, 17 + y, y === len - 1 ? '#ffe08a' : y > len - 4 ? '#ffb040' : '#d8501a');
  }
  emblem(['k...........', 'kk...k......', '.ksk.kk...kk', '.kSskkSkkkSS', '..kSskSSsSLL', '..kksSSsSSSS', '...kSSoSSSSs', '...kSkkkSSSs', '...kskywkSSs', '...kSkoywksS', '...ksSkkkkSS', '....kSSoSSSS', '....ksokkkkk', '.....kkywyow', '.....ksokkkk', '......kSSSSo', '.......kksSo', '.........kko'],
    { k: '#120a08', s: '#2c2422', S: '#463a36', L: '#6a5a52', o: '#e0601a', y: '#ffb040', w: '#ffe9a0' }, 15);
});
const magma = (cols) => (x, y, f) => {
  const v = Math.sin((x + f * 2.875) * Math.PI * 2 / 23 + y * 0.9) + Math.sin((x - f * 5.75) * Math.PI * 2 / 46 - y * 0.7);
  return cols[Math.max(0, Math.min(3, Math.floor(v + 2 - (y === 4 ? 1 : 0))))];
};
fill('crater_lord_progress', magma(['#8a2a10', '#d8501a', '#f07a20', '#ffb040']));
fill('crater_lord_progress_rage', magma(['#f07a20', '#ffb040', '#ffe08a', '#fffbe0']));
tip('crater_lord', '#ffb040', '#fffbe0');

// Wrackkrebs: bronzene Leiste, Strudel an den Enden, Ketten tragen in der Mitte sein Gesicht über der Brandung.
frame('storm_warden', (set, emblem) => {
  const cells = [];
  for (let x = 22; x < 234; x++) for (let y = 6; y <= 16; y++) cells.push([x, y, y === 6 ? '#e2bc62' : y === 7 ? '#b88c3c' : y === 16 ? '#7a5420' : y === 15 ? '#8a6024' : (x + (y >> 1)) % 6 === 0 ? '#2a6a86' : '#173f58']);
  outline(set, cells, '#120a04');
  // Ketten hängen in zwei Bögen von den Strudeln zur Mitte.
  for (let i = 0; i <= 84; i++) {
    const y = 19 + Math.sin(i / 84 * Math.PI) * 6, link = i % 5;
    for (const x of [28 + i, 221 - i]) {
      if (link < 3) { set(x, y, link === 0 ? '#8b8f96' : '#5a5d63'); set(x, y + 1, '#2c2e33'); } else set(x, y + 0.5, '#44474c');
    }
  }
  for (const cx of [20, 229]) for (let y = -9; y <= 9; y++) for (let x = -9; x <= 9; x++) {
    const r = Math.hypot(x, y), a = Math.atan2(y, x) * (cx < 100 ? 1 : -1), t = ((a / (Math.PI * 2) + r * 0.13 + 4) % (1 / 2)) * 2;
    if (r <= 9.3) set(cx + x, 11 + y, r > 8.4 ? '#120a04' : r > 6.8 ? (y < 0 ? '#e2bc62' : '#8a6024') : r < 1.2 ? '#f2fbff' : t < 0.3 ? '#7cc4dc' : t < 0.55 ? '#2d7ba3' : '#0d2c44');
  }
  emblem(['............', '...kkkk.....', '..kbbbbk....', '..kbeebk....', '..kbeebk....', '..kbbbbk....', '...kkkk.....', '....kRk.....', '....kRkkkkkk', '...kkRRRRRRR', '..kRRRRRRRRR', '.kRrrrrrrrrr', '.krrrrrrrrrr', '.krrrrrrttkd', '.kdrrrrrttkd', '..kddddddtkd', '.wwkkwwkkkww', 'llllwllllwll'],
    { k: '#2a0c08', b: '#1c1518', e: '#a8ffe4', R: '#eb8f58', r: '#b8492a', d: '#6e2418', t: '#f0d8a8', l: '#7cc4dc', w: '#f2fbff' }, 15);
});
console.log('Boss-Texturen geschrieben.');
