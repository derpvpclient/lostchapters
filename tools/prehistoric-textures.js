// Zeichnet die Texturen des Urzeittals. Aufruf: node tools/prehistoric-textures.js
// Tiere: Jeder Quader wird im Raum bemalt (Funktion Farbe(x, y, z)), damit Muster über Kanten hinweg passen.
// Die UV-Plätze stehen hier und in client/prehistoric/PrehistoricModels.java, beide müssen übereinstimmen.
const fs = require('fs');
const path = require('path');
const zlib = require('zlib');
const TEX = path.join(__dirname, '..', 'src', 'main', 'resources', 'assets', 'lostchapters', 'textures');

function writePng(file, w, h, rgba) {
  const raw = Buffer.alloc((w * 4 + 1) * h);
  for (let y = 0; y < h; y++) rgba.copy(raw, y * (w * 4 + 1) + 1, y * w * 4, (y + 1) * w * 4);
  const chunk = (type, data) => {
    const td = Buffer.concat([Buffer.from(type), data]), out = Buffer.alloc(td.length + 8);
    out.writeUInt32BE(data.length); td.copy(out, 4); out.writeUInt32BE(zlib.crc32(td), td.length + 4);
    return out;
  };
  const ihdr = Buffer.alloc(13); ihdr.writeUInt32BE(w, 0); ihdr.writeUInt32BE(h, 4); ihdr[8] = 8; ihdr[9] = 6;
  fs.mkdirSync(path.dirname(file), { recursive: true });
  fs.writeFileSync(file, Buffer.concat([Buffer.from([137, 80, 78, 71, 13, 10, 26, 10]), chunk('IHDR', ihdr), chunk('IDAT', zlib.deflateSync(raw)), chunk('IEND', Buffer.alloc(0))]));
}
const rgb = c => [1, 3, 5].map(i => parseInt(c.slice(i, i + 2), 16)).concat(c.length > 7 ? parseInt(c.slice(7, 9), 16) : 255);
const N = (x, y, s) => { let h = (x * 374761393 + y * 668265263 + s * 2147483647) | 0; h = Math.imul(h ^ (h >>> 13), 1274126177); return ((h ^ (h >>> 16)) >>> 0) / 4294967295; };
function canvas(w, h) {
  const d = Buffer.alloc(w * h * 4);
  return { w, h, d, set(x, y, c) { if (c && x >= 0 && y >= 0 && x < w && y < h) d.set(rgb(c), (y * w + x) * 4); }, save(f) { writePng(path.join(TEX, f + '.png'), w, h, d); } };
}
/** Bild aus Zeichen: jedes Zeichen steht in pal für eine Farbe, Punkt ist leer. */
function art(file, pal, rows) {
  const c = canvas(16, 16);
  if (rows.length !== 16 || rows.some(r => r.length !== 16)) throw new Error(file + ': ' + rows.map(r => r.length));
  rows.forEach((r, y) => [...r].forEach((ch, x) => c.set(x, y, ch === '.' ? null : pal[ch] || (() => { throw new Error(file + ' ' + ch); })())));
  c.save(file);
}
/**
 * Bemalt einen Quader. paint(face, x, y, z): x von rechts (0) nach links, y von oben, z von vorn, face = top bottom front back right left.
 * Ein Ton heller oben, ein Ton dunkler unten, wie bei Vanilla.
 */
function box(c, u, v, w, h, d, paint) {
  for (let z = 0; z < d; z++) for (let x = 0; x < w; x++) { c.set(u + d + x, v + z, paint('top', x, 0, d - 1 - z)); c.set(u + d + w + x, v + z, paint('bottom', x, h - 1, d - 1 - z)); }
  for (let y = 0; y < h; y++) {
    for (let z = 0; z < d; z++) { c.set(u + z, v + d + y, paint('right', 0, y, d - 1 - z)); c.set(u + d + w + z, v + d + y, paint('left', w - 1, y, z)); }
    for (let x = 0; x < w; x++) { c.set(u + d + x, v + d + y, paint('front', x, y, 0)); c.set(u + 2 * d + w + x, v + d + y, paint('back', w - 1 - x, y, d - 1)); }
  }
}
/** Haut mit hellem Bauch, dunklem Rücken und Streifen, die vom Rücken herunterlaufen. p = [dunkel, schatten, grund, licht, bauch]. */
const hide = (p, h, stripe, seed) => (f, x, y, z) => {
  if (f === 'bottom') return p[4];
  const s = Math.floor(z / stripe), long = 2 + Math.floor(N(s, 3, seed) * h * 0.45), on = z % stripe < stripe / 2;
  if (f === 'top') return on ? p[1] : p[2];
  if (y >= h - 2 && h > 5) return p[4];
  if (on && y < long) return p[1];
  if (f === 'back') return p[1];
  // Hautfalten: kurze waagerechte Striche in Gruppen.
  if (N(z >> 2, y, seed + 1) < 0.1) return p[1];
  return y < 2 ? p[3] : p[2];
};
const plain = (p) => (f, x, y, z) => f === 'top' ? p[3] : f === 'bottom' ? p[1] : p[2];

// ---------- Brachiosaurus (256x128) ----------
{
  const c = canvas(256, 128), p = ['#38483f', '#516656', '#6c836a', '#87997a', '#b5ae88'];
  box(c, 0, 0, 24, 22, 36, hide(p, 22, 8, 11));
  const leg = (f, x, y, z) => y >= 22 && f !== 'top' && f !== 'bottom' ? (f === 'front' && x % 3 !== 2 ? '#d8cfa8' : p[0]) : y > 17 ? p[1] : N(y >> 1, z >> 1, 12) < 0.08 ? p[1] : p[2];
  box(c, 120, 0, 8, 24, 8, leg);
  box(c, 152, 0, 10, 22, 10, (f, x, y, z) => f === 'front' ? p[4] : f === 'back' ? p[1] : y % 7 < 2 && z > 3 ? p[1] : p[2]);
  box(c, 192, 0, 8, 21, 8, (f, x, y, z) => f === 'front' ? p[4] : f === 'back' ? p[1] : y % 7 < 2 && z > 2 ? p[1] : p[2]);
  // Kopf: Auge seitlich, heller Unterkiefer.
  box(c, 120, 34, 9, 7, 10, (f, x, y, z) => {
    if ((f === 'left' || f === 'right') && y === 2 && z === 3) return '#16140f';
    if ((f === 'left' || f === 'right') && y === 2 && z === 4) return '#e8d070';
    if ((f === 'left' || f === 'right') && y === 1 && (z === 3 || z === 4)) return p[0];
    return f === 'bottom' || y > 4 ? p[4] : f === 'top' ? p[3] : p[2];
  });
  box(c, 160, 34, 7, 4, 6, (f, x, y, z) => f === 'bottom' || y === 3 ? p[4] : y === 2 && f !== 'top' ? p[0] : f === 'top' && z === 1 && (x === 2 || x === 4) ? p[0] : f === 'top' ? p[3] : p[2]);
  // Scheitelkamm mit Nasenlöchern.
  box(c, 188, 34, 5, 3, 6, (f, x, y, z) => f === 'front' && y === 1 && (x === 1 || x === 3) ? p[0] : f === 'top' ? '#a8684a' : '#8c5440');
  box(c, 0, 60, 10, 10, 20, hide(p, 10, 8, 13));
  box(c, 60, 60, 6, 6, 22, hide(p, 6, 8, 14));
  c.save('entity/brachiosaurus');
}
// ---------- Triceratops (128x128) ----------
{
  const c = canvas(128, 128), p = ['#4a3124', '#6f4b33', '#936742', '#af8454', '#cfb184'], horn = ['#8d8064', '#c9bc96', '#ece3c4'];
  box(c, 0, 0, 18, 15, 24, hide(p, 15, 6, 21));
  box(c, 84, 0, 6, 9, 6, (f, x, y, z) => y === 8 && f === 'front' ? (x % 2 ? p[0] : horn[1]) : y > 5 ? p[1] : p[2]);
  box(c, 0, 40, 12, 10, 10, (f, x, y, z) => {
    const side = f === 'left' || f === 'right';
    if (side && y === 4 && z === 4) return '#17110c';
    if (side && y === 4 && z === 5) return '#f0d878';
    if (side && y === 3 && z > 2 && z < 7) return p[0];
    return f === 'bottom' || y > 7 ? p[4] : f === 'top' ? p[3] : p[2];
  });
  // Schnabel aus Horn.
  box(c, 44, 40, 6, 6, 6, (f, x, y, z) => f === 'top' ? horn[1] : y === 3 && f !== 'front' ? p[0] : y > 3 ? horn[0] : horn[1]);
  box(c, 68, 40, 2, 3, 2, (f, x, y) => y === 0 ? horn[2] : horn[1]);
  box(c, 78, 36, 2, 2, 11, (f, x, y, z) => z < 3 ? horn[2] : z < 8 ? horn[1] : horn[0]);
  // Nackenschild: zwei große Augenflecken, heller Saum.
  box(c, 0, 62, 22, 16, 2, (f, x, y) => {
    if (f !== 'front' && f !== 'back') return p[4];
    if (y === 0 || x === 0 || x === 21) return p[4];
    if (f === 'back') return p[1];
    const e = Math.min(Math.hypot(x - 5.5, (y - 6.5) * 0.9), Math.hypot(x - 15.5, (y - 6.5) * 0.9));
    if (e < 1.4) return '#3a1c16';
    if (e < 2.9) return '#e6a640';
    if (e < 4.1) return '#b8452c';
    return y > 11 ? p[1] : p[2];
  });
  box(c, 50, 62, 2, 2, 2, () => horn[1]);
  box(c, 0, 82, 8, 8, 14, hide(p, 8, 6, 23));
  box(c, 44, 82, 4, 4, 10, hide(p, 4, 4, 24));
  c.save('entity/triceratops');
}
// ---------- Raptor (64x64) ----------
{
  const c = canvas(64, 64), p = ['#3b1f1a', '#6b3423', '#9c4f2c', '#c0703a', '#e2c08c'], teal = ['#1c5a5c', '#2f8f88', '#6fd0b8'];
  box(c, 0, 0, 6, 7, 13, hide(p, 7, 4, 31));
  box(c, 38, 0, 3, 8, 4, (f, x, y, z) => f === 'front' ? p[4] : f === 'back' ? teal[1] : y % 3 === 0 && z > 1 ? p[1] : p[2]);
  box(c, 0, 20, 5, 5, 6, (f, x, y, z) => {
    const side = f === 'left' || f === 'right';
    if (side && y === 1 && z === 2) return '#120c08';
    if (side && y === 1 && z === 1) return '#ffd640';
    if (side && y === 0) return p[0];
    return f === 'top' ? (x === 2 ? teal[1] : p[2]) : f === 'bottom' || y > 3 ? p[4] : p[2];
  });
  box(c, 22, 20, 3, 2, 5, (f, x, y, z) => f === 'top' && z === 0 && x !== 1 ? p[0] : f === 'top' ? p[3] : f === 'bottom' ? p[0] : y === 1 && z % 2 === 0 ? '#f4ecd2' : p[2]);
  box(c, 38, 20, 3, 1, 5, (f, x, y, z) => f === 'top' ? '#a8443c' : p[4]);
  // Federkamm (flache Fläche): Spitzen oben ausgefranst.
  box(c, 50, 12, 0, 5, 7, (f, x, y, z) => (y < 2 && (z + y) % 2 === 0) || y < 1 && z > 4 ? null : y < 2 ? teal[2] : y < 4 ? teal[1] : teal[0]);
  // Arm mit Schwungfedern.
  box(c, 0, 32, 1, 5, 7, (f, x, y, z) => z > 3 && y > 1 && (y + z) % 3 === 0 && (z === 6 || y === 4) ? null : z < 2 ? p[2] : y === 0 ? p[1] : z > 4 ? teal[1] : p[3]);
  box(c, 18, 32, 3, 6, 4, (f, x, y, z) => f === 'back' || y < 1 ? p[1] : y === 3 && z > 1 ? p[1] : p[2]);
  box(c, 34, 32, 2, 6, 2, (f, x, y) => y < 2 ? p[1] : '#c9a24e');
  box(c, 44, 32, 3, 1, 5, (f, x, y, z) => z === 0 ? '#2a221c' : '#c9a24e');
  box(c, 0, 46, 3, 3, 13, (f, x, y, z) => f === 'bottom' ? p[4] : z % 4 < 2 ? p[1] : p[2]);
  // Schwanzfächer (flach, liegend).
  box(c, 24, 46, 8, 0, 8, (f, x, y, z) => { const e = Math.abs(x - 3.5); if (z === 7 && e % 2 < 1 || e > z * 0.5 + 1.5) return null; return z > 5 ? teal[2] : z > 3 ? teal[1] : e < 1 ? p[1] : p[2]; });
  c.save('entity/raptor');
}
// ---------- Riesentausendfüßer (64x64) ----------
{
  const c = canvas(64, 64), p = ['#231518', '#3a2224', '#573231', '#75473a', '#c98a3a'];
  box(c, 0, 0, 12, 6, 8, (f, x, y, z) => {
    if (f === 'bottom') return p[1];
    if (f === 'front' || f === 'back') return p[0];
    // Hinterrand jedes Rückenschilds in Bernsteinfarbe.
    if (z >= 6) return f === 'top' && z === 7 ? p[4] : p[1];
    if (f === 'top') return x < 2 || x > 9 ? (z > 1 && z < 5 ? p[4] : p[2]) : (x === 5 || x === 6) ? p[3] : p[2];
    return y > 3 ? p[1] : y === 0 ? p[3] : p[2];
  });
  // Beine je Seite: drei Paare auf einer flachen, durchsichtigen Fläche.
  box(c, 0, 16, 5, 0, 7, (f, x, y, z) => z % 3 === 0 ? (x > 2 ? '#b87a34' : '#e0a850') : null);
  box(c, 0, 26, 8, 5, 5, (f, x, y, z) => {
    if (f === 'front' && y === 1 && (x === 1 || x === 6)) return '#f0e0a0';
    if (f === 'front' && y > 2) return x > 1 && x < 6 ? p[0] : '#b87a34';
    return f === 'top' ? p[3] : p[2];
  });
  box(c, 28, 26, 0, 6, 5, (f, x, y, z) => z + y === 5 || z + y === 6 && y > 3 ? '#b87a34' : y === 0 && z < 2 ? '#e0a850' : null);
  c.save('entity/giant_millipede');
}
// ---------- Riesenlibelle (64x64) ----------
{
  const c = canvas(64, 64), p = ['#1d1a14', '#3d3420', '#6b5424', '#a57a2a', '#dcae4c'], eye = ['#174a56', '#2f8c94', '#8fe0d4'];
  box(c, 0, 0, 5, 5, 6, (f, x, y, z) => f === 'bottom' ? p[1] : (f === 'left' || f === 'right') && (z + y) % 4 === 0 ? p[4] : f === 'top' ? (x === 2 ? p[1] : p[3]) : p[2]);
  box(c, 22, 0, 6, 4, 3, (f, x, y, z) => {
    const e = x < 2 || x > 3 || f === 'left' || f === 'right';
    if (e && f !== 'bottom' && f !== 'back') return y === 0 && (x === 0 || x === 5) && f !== 'left' && f !== 'right' ? eye[2] : y < 2 ? eye[1] : eye[0];
    return f === 'front' && y > 2 ? p[0] : p[3];
  });
  const abdomen = (f, x, y, z) => f === 'bottom' ? p[1] : z % 4 === 0 ? p[0] : f === 'top' ? (x === 1 ? p[4] : p[3]) : y === 0 ? p[3] : p[2];
  box(c, 0, 11, 3, 3, 9, abdomen);
  box(c, 24, 11, 2, 2, 9, (f, x, y, z) => z % 4 === 0 ? p[0] : f === 'top' ? p[3] : p[2]);
  // Flügel: dunkle Vorderkante, Adern, Flügelmal nahe der Spitze.
  box(c, 0, 24, 16, 0, 5, (f, x, y, z) => {
    const out = 15 - x; // 0 = am Körper
    if (out > 13 && (z === 0 || z === 4) || out < 2 && z > 3) return null;
    if (z === 0) return p[1];
    if (z === 1 && out > 10 && out < 14) return p[2];
    if ((out + z * 2) % 5 === 0 || z === 2 && out < 10) return '#8a7a4ab0';
    return '#d8ecd060';
  });
  box(c, 0, 30, 4, 3, 0, (f, x, y) => f === 'front' || f === 'back' ? (x === 0 || x === 3 ? p[0] : null) : null);
  c.save('entity/meganeura');
}

// ---------- Pflanzen und Stämme ----------
{
  // Schuppenbaum: Rautenmuster der Blattnarben, versetzt wie Fischschuppen. Kachelt nach 4x4 mit Versatz.
  const s = canvas(16, 16), p = ['#4a4538', '#645d4a', '#7f7860', '#9a9278'];
  for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) {
    const row = Math.floor(y / 4), dx = (x + (row % 2) * 2) % 4, dy = y % 4;
    const edge = Math.abs(dx - 1.5) + Math.abs(dy - 1.5);
    s.set(x, y, edge > 2.4 ? p[0] : dx === 1 && dy === 1 ? p[3] : dy === 3 || dx === 3 ? p[1] : p[2]);
  }
  s.save('block/scale_log');
  const rings = (file, q, core) => {
    const t = canvas(16, 16);
    for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) {
      const r = Math.max(Math.abs(x - 7.5), Math.abs(y - 7.5));
      const corner = Math.abs(x - 7.5) + Math.abs(y - 7.5) > r * 2 - 1 && r > 2;
      t.set(x, y, r > 7 ? q[0] : r > 6 ? q[1] : r < 2 ? core : (Math.floor(r) % 2 ? q[2] : q[3]) && (corner ? q[2] : Math.floor(r) % 2 ? q[2] : q[3]));
    }
    t.save(file);
  };
  rings('block/scale_log_top', ['#4a4538', '#645d4a', '#a8986a', '#c2b283'], '#8a7a50');
  // Baumfarnstamm: faserig, mit ovalen Narben abgefallener Wedel.
  const f = canvas(16, 16), q = ['#2c1e17', '#432e22', '#5a4030', '#745640'];
  for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) f.set(x, y, N(x, y >> 2, 41) < 0.3 ? q[1] : N(x, (y + 2) >> 2, 42) < 0.2 ? q[3] : q[2]);
  for (const [cx, cy] of [[3, 3], [11, 7], [4, 12]]) for (const [dx, dy, k] of [[0, -1, 0], [1, -1, 0], [-1, 0, 0], [2, 0, 0], [0, 0, 3], [1, 0, 1], [-1, 1, 0], [2, 1, 0], [0, 1, 1], [1, 1, 1], [0, 2, 0], [1, 2, 0]]) f.set(cx + dx, (cy + dy + 16) % 16, q[k]);
  f.save('block/fern_trunk');
  rings('block/fern_trunk_top', ['#2c1e17', '#432e22', '#6e5038', '#866446'], '#3a281e');
}
// Schuppenbaumlaub: Büschel langer, schmaler Blätter, die von einem Punkt ausstrahlen. Feste Farbe, kein Biom-Ton.
{
  const l = canvas(16, 16), p = ['#2b4a22', '#3f672b', '#578536', '#7aa548'];
  const wrap = v => (v + 16) % 16;
  const tufts = [[3, 4], [11, 2], [7, 10], [14, 11], [1, 14]];
  tufts.forEach(([cx, cy], i) => {
    for (const [dx, dy, len] of [[-1, -1, 4], [0, -1, 5], [1, -1, 4], [1, 0, 4], [-1, 0, 4], [1, 1, 3], [-1, 1, 3], [0, 1, 4]])
      for (let k = 0; k <= len; k++) l.set(wrap(cx + dx * k), wrap(cy + dy * k), k === 0 ? p[0] : dy < 0 || dy === 0 && dx < 0 ? (k > len - 2 ? p[3] : p[2]) : k > len - 1 ? p[2] : p[1]);
  });
  for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) if (!l.d[(y * 16 + x) * 4 + 3] && N(x >> 1, y >> 1, 51) < 0.62) l.set(x, y, p[0]);
  l.save('block/scale_leaves');
}
// Schachtelhalm: gegliederte Stängel mit Quirlen aus Nadeln, oben ein Sporenzapfen.
{
  const p = ['#36481f', '#50692b', '#748c3c', '#a8b465'], cone = ['#7a4e2a', '#b07a40'];
  const top = canvas(16, 16), low = canvas(16, 16);
  const stem = (c, x, from, to, off) => { for (let y = from; y < to; y++) { const j = (y + off) % 5 === 0; c.set(x, y, j ? p[0] : p[2]); c.set(x + 1, y, j ? p[0] : p[1]); if (j) for (let k = 1; k <= 3; k++) { c.set(x - k, y - (k >> 1), k === 3 ? p[2] : p[1]); c.set(x + 1 + k, y - (k >> 1), k === 3 ? p[1] : p[0]); } } };
  stem(low, 7, 0, 16, 1); stem(low, 3, 5, 16, 3); stem(low, 11, 0, 16, 1);
  stem(top, 7, 4, 16, 2);  stem(top, 11, 11, 16, 2);
  for (const [x, y] of [[7, 0]]) for (let k = 0; k < 4; k++) { top.set(x, y + k, k === 0 ? cone[1] : cone[k % 2]); top.set(x + 1, y + k, cone[0]); }
  top.set(11, 9, cone[1]); top.set(12, 9, cone[0]); top.set(11, 10, cone[0]); top.set(12, 10, cone[0]);
  low.set(3, 3, cone[1]); low.set(4, 3, cone[0]); low.set(3, 4, cone[0]); low.set(4, 4, cone[0]);
  low.save('block/horsetail_bottom'); top.save('block/horsetail_top');
}
art('block/fern_sprout', { a: '#2b4a22', b: '#3f7a2c', c: '#63a03a', d: '#93c455', e: '#5a4030', f: '#432e22' }, [
  '................', '................', '...cdd....ddc...', '..cb.bd..db.bc..', '..c.cdb..bdc.b..', '..cb.b....b.bc..', '...bbca..acbb...', '.....ba..ab.....',
  '......bcca......', '.......cb.......', '.......cb.......', '......dcba......', '.......eb.......', '......eeef......', '......eeff......', '.....eeefff.....']);
art('block/scale_sapling', { a: '#2b4a22', b: '#3f672b', c: '#578536', d: '#7aa548', e: '#7f7860', f: '#4a4538', g: '#9a9278' }, [
  '................', '.......d........', '....d..d..c.....', '..d..d.dc.c..c..', '...d.dcdb.b.c...', '....dccdbcbb....', '..ddccccbbbbba..', '.....cbcbbb.....',
  '...cc.bbab.ba...', '..c...geba...a..', '.......ef.......', '.......gf.......', '.......ee.......', '.......gf.......', '.......ee.......', '......geff......']);

// ---------- Eier: je Tier eigene Schale, mit zwei Rissstufen ----------
const EGGS = {
  brachiosaurus_egg: { base: ['#8d9a80', '#aab596', '#c5ceaf', '#dde2c8'], mark: '#5f7a66', spot: (x, y) => N(x >> 1, y >> 1, 61) < 0.2 },
  triceratops_egg: { base: ['#a5714a', '#c48f60', '#dcae7c', '#efcb9c'], mark: '#8a3a26', spot: (x, y) => (x + (y >> 1)) % 6 < 2 && y % 6 < 3 },
  raptor_egg: { base: ['#23595a', '#2f7674', '#45958c', '#6cb8a6'], mark: '#17373c', spot: (x, y) => N(x, y >> 1, 63) < 0.14 },
};
const CRACK = [[7, 1], [8, 2], [7, 3], [6, 4], [7, 5], [8, 5], [9, 6], [8, 7], [5, 5], [4, 6]], CRACK2 = [[8, 8], [7, 9], [6, 10], [7, 11], [10, 7], [11, 8], [12, 8], [3, 7], [2, 8], [3, 9], [5, 11], [8, 12], [9, 13], [12, 10], [11, 4], [12, 3]];
for (const [name, e] of Object.entries(EGGS)) {
  for (let stage = 0; stage < 3; stage++) {
    const c = canvas(16, 16);
    for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) c.set(x, y, e.spot(x, y) ? e.mark : y < 3 ? e.base[3] : y < 11 ? (x < 6 ? e.base[3] : e.base[2]) : e.base[1]);
    for (const [x, y] of [...(stage > 0 ? CRACK : []), ...(stage > 1 ? CRACK2 : [])]) c.set(x, y, '#2a211c');
    c.save(`block/${name}_${stage}`);
  }
  const it = canvas(16, 16);
  for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) {
    const r = ((x - 7.5) / (y < 8 ? 4.6 + (y - 1) * 0.18 : 5.7)) ** 2 + ((y - 8.5) / 6.9) ** 2;
    if (r > 1) continue;
    const l = (x - 5) + (y - 5);
    it.set(x, y, r > 0.76 ? (l < 1 ? e.base[0] : e.mark) : e.spot(x, y) ? e.mark : l < 1 ? e.base[3] : l < 9 ? e.base[2] : e.base[1]);
  }
  it.save(`item/${name}`);
}

// ---------- Essen ----------
// Saurierkeule: dickes Fleischstück quer auf einem Knochen, der an beiden Enden herausschaut.
art('item/raw_dinosaur_meat', { o: '#5e1f28', r: '#b2414a', l: '#d86a68', h: '#f09a8c', f: '#f6d0b8', b: '#e8e0c6', w: '#fbf7e6', s: '#8f8468' }, [
  '................', '............ss..', '...........swbs.', '..........swwbs.', '.....oooooobbs..', '...oohhllllro...', '..ohhflllrrrro..', '..ohfflllrrrro..',
  '.ohlffllrrrrro..', '.ollllllrffrro..', '.orllllrrffro...', '..orrrrrrrro....', '..sborrrroo.....', '.swbsoooo.......', '.sbws...........', '..ss............']);
art('item/cooked_dinosaur_meat', { o: '#3b1c10', r: '#8a4a22', l: '#b06a30', h: '#d8944a', f: '#4e2814', b: '#d9c9a0', w: '#f0e4c0', s: '#80704e' }, [
  '................', '............ss..', '...........swbs.', '..........swwbs.', '.....oooooobbs..', '...oohhfllfro...', '..ohhfllflrrfo..', '..ohfllflrrfro..',
  '.ohfllflrrfrro..', '.ofllflrrfrrfo..', '.ollfllrfrrfo...', '..orfrrfrrfo....', '..sbofrroo......', '.swbsoooo.......', '.sbws...........', '..ss............']);
// Krabbelbein: geknicktes, gegliedertes Bein mit Kralle.
art('item/raw_bug_leg', { o: '#2c1a1c', d: '#573231', m: '#7d4a3e', l: '#a86a4c', y: '#e0a850', w: '#f0c8b8', p: '#d08a80' }, [
  '................', '......ooooo.....', '.....ollmmdo....', '....olmmmmmdo...', '....olmdoommdo..', '...yymdo..oyyo..', '...olmdo..olmdo.', '..olmdo....omdo.',
  '..olmdo....omdo.', '.ollmdo....oyo..', '.olmmdo....omo..', 'owwmmdo....odo..', 'opwwdo......oyo.', 'oppwo.......oy..', '.ooo.........y..', '................']);
art('item/cooked_bug_leg', { o: '#4a160c', d: '#8e2c16', m: '#c04a20', l: '#e8783a', y: '#ffcf70', w: '#fff0d0', p: '#f0c890', k: '#5e2010' }, [
  '................', '......ooooo.....', '.....ollmmdo....', '....olmkmmkdo...', '....olkdookmdo..', '...yymdo..oyyo..', '...olkdo..olmdo.', '..olmdo....okdo.',
  '..okmdo....omdo.', '.ollkdo....oyo..', '.olmmdo....omo..', 'owwmkdo....odo..', 'opwwdo......oyo.', 'oppwo.......oy..', '.ooo.........y..', '................']);

// ---------- Spawn-Eier: Ei in Tierfarbe mit dem Merkmal des Tiers ----------
function spawnEgg(name, p, overlay) {
  const c = canvas(16, 16);
  for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) {
    const r = ((x - 7.5) / (y < 8 ? 4.4 + (y - 1) * 0.2 : 5.8)) ** 2 + ((y - 8.5) / 6.9) ** 2;
    if (r <= 1) c.set(x, y, r > 0.76 ? p[0] : x + y < 11 ? p[3] : x + y < 19 ? p[2] : p[1]);
  }
  for (const [x, y, k] of overlay) c.set(x, y, k);
  c.save(`item/${name}_spawn_egg`);
}
const E = '#17110c', Y = '#f0d878';
spawnEgg('brachiosaurus', ['#38483f', '#516656', '#6c836a', '#87997a'], [[4, 7, E], [5, 7, Y], [11, 7, E], [10, 7, Y], [6, 3, '#a8684a'], [7, 3, '#a8684a'], [8, 3, '#a8684a'], [9, 3, '#8c5440'], ...[5, 6, 7, 8, 9, 10].map(x => [x, 11, '#38483f']), ...[6, 7, 8, 9].map(x => [x, 12, '#b5ae88'])]);
spawnEgg('triceratops', ['#4a3124', '#6f4b33', '#936742', '#af8454'], [[4, 8, E], [11, 8, E], [4, 6, '#c9bc96'], [4, 5, '#c9bc96'], [3, 4, '#ece3c4'], [11, 6, '#c9bc96'], [11, 5, '#c9bc96'], [12, 4, '#ece3c4'], [7, 9, '#ece3c4'], [8, 9, '#c9bc96'], [7, 10, '#c9bc96'], [8, 10, '#8d8064'], [6, 12, '#c9bc96'], [7, 12, '#c9bc96'], [8, 12, '#c9bc96'], [9, 12, '#8d8064'], [6, 3, '#b8452c'], [9, 3, '#b8452c']]);
spawnEgg('raptor', ['#3b1f1a', '#6b3423', '#9c4f2c', '#c0703a'], [[7, 1, '#6fd0b8'], [8, 1, '#2f8f88'], [7, 2, '#2f8f88'], [8, 2, '#1c5a5c'], [7, 3, '#2f8f88'], [7, 4, '#1c5a5c'], [4, 7, '#ffd640'], [5, 7, E], [11, 7, '#ffd640'], [10, 7, E], [4, 11, '#f4ecd2'], [6, 11, '#f4ecd2'], [8, 11, '#f4ecd2'], [10, 11, '#f4ecd2'], [5, 11, '#3b1f1a'], [7, 11, '#3b1f1a'], [9, 11, '#3b1f1a']]);
spawnEgg('giant_millipede', ['#231518', '#3a2224', '#573231', '#75473a'], [...[4, 5, 6, 7, 8, 9, 10, 11].map(x => [x, 5, '#c98a3a']), ...[3, 4, 5, 6, 7, 8, 9, 10, 11, 12].map(x => [x, 9, '#c98a3a']), ...[4, 5, 6, 7, 8, 9, 10, 11].map(x => [x, 13, '#c98a3a'])]);
spawnEgg('meganeura', ['#3d3420', '#6b5424', '#a57a2a', '#dcae4c'], [[3, 7, '#2f8c94'], [4, 7, '#8fe0d4'], [4, 8, '#2f8c94'], [3, 8, '#174a56'], [11, 7, '#8fe0d4'], [12, 7, '#2f8c94'], [11, 8, '#2f8c94'], [12, 8, '#174a56'], ...[6, 7, 8, 9].map(x => [x, 12, '#3d3420']), ...[7, 8].map(x => [x, 4, '#1d1a14'])]);
console.log('Urzeittal gemalt.');
