// Essens-Bilder der Küste im Vanilla-Stil: klare Form, dunkle Kontur, Licht von oben links, 3-4 Töne je Material.
// Wird von coast-textures.js geladen: require('./coast-food')(draw, hex, toHex).
module.exports = (draw, hex, toHex, TEXF) => {
  const mix = (a, b, t) => toHex(hex(a).map((v, i) => Math.round(v + (hex(b)[i] - v) * Math.max(0, Math.min(1, t)))));
  const rand = (x, y, s) => { const n = Math.sin(x * 127.1 + y * 311.7 + s * 74.7) * 43758.5453; return n - Math.floor(n); };

  // Zeichnet eine Form: part(x, y) gibt den Teil an einer Stelle (oder null), paint(part, x, y, light) die Farbe.
  // Kontur: Randpixel bekommen die dunkle Farbe ihres Teils. light: 0 = Schatten (unten rechts) bis 1 = Licht (oben links).
  function sprite(file, part, paint, outline) {
    const grid = [];
    for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) grid[y * 16 + x] = part(x + 0.5, y + 0.5);
    const at = (x, y) => x < 0 || y < 0 || x > 15 || y > 15 ? null : grid[y * 16 + x];
    draw('item/' + file + '.png', (x, y) => {
      const p = at(x, y);
      if (!p) return null;
      if (!at(x - 1, y) || !at(x + 1, y) || !at(x, y - 1) || !at(x, y + 1)) return outline(p);
      // Licht: wie viele Nachbarn oben links fehlen bzw. unten rechts fehlen (zwei Pixel tief).
      let light = 0.5;
      if (!at(x - 1, y - 1) || !at(x - 2, y) || !at(x, y - 2)) light = 0.9;
      else if (!at(x + 1, y + 1) || !at(x + 2, y) || !at(x, y + 2)) light = 0.15;
      return paint(p, x, y, light);
    });
  }
  const seg = (x, y, ax, ay, bx, by) => { const dx = bx - ax, dy = by - ay, t = Math.max(0, Math.min(1, ((x - ax) * dx + (y - ay) * dy) / (dx * dx + dy * dy))); return Math.hypot(x - ax - t * dx, y - ay - t * dy); };
  const tone = (ramp, light, x, y, s) => { const t = Math.max(0, Math.min(ramp.length - 1, Math.round(light * (ramp.length - 1) + (rand(x, y, s) - 0.5) * 0.8))); return ramp[t]; };

  // ---------- Sturmanker: schwerer, rostiger Eisenanker mit Ring ----------
  const anchorPart = (x, y) => {
    if (Math.abs(Math.hypot(x - 8, y - 2.4) - 1.8) < 0.95) return 'iron';
    if (Math.abs(x - 8) < 1.6 && y > 3.8 && y < 13.8) return 'iron';
    if (Math.abs(y - 5.8) < 1.1 && Math.abs(x - 8) < 4.8) return 'stock';
    const r = Math.hypot(x - 8, y - 7.2);
    if (y > 8.6 && Math.abs(r - 6.2) < 1.5 && Math.abs(x - 8) < 7) return 'iron';
    for (const sx of [1.8, 14.2]) if (seg(x, y, sx, 10.6, sx + (sx < 8 ? -0.6 : 0.6), 7.4) < 1.4) return 'iron';
    return null;
  };
  sprite('storm_anchor', anchorPart, (p, x, y, light) => rand(x, y, 23) > 0.9 && light >= 0.5 ? '#a85a26'
    : tone(p === 'stock' ? ['#4a3a2a', '#6a5238', '#8a6c48'] : ['#33373b', '#4e5357', '#6d7378', '#959ca2'], light, x, y, 21), () => '#15171a');

  // ---------- Quallenschleim: glänzender, halbklarer Tropfen ----------
  const blob = (x, y) => Math.hypot((x - 8) / 5.2, (y - 9.2) / 4.6) < 1 || Math.hypot((x - 8) / 2.4, (y - 4.6) / 2.4) < 1 ? 'jelly' : null;
  sprite('jelly', blob, (p, x, y, light) => (Math.floor(x) === 6 && (Math.floor(y) === 6 || Math.floor(y) === 7)) || (Math.floor(x) === 7 && Math.floor(y) === 5) ? '#fff4e0'
    : tone(['#c8401c', '#e8662a', '#f88a44', '#ffb070'], light, x, y, 19), () => '#6a1a08');

  // ---------- Blöcke ----------
  // Muschelschill: sandiger Grund voller kleiner Schalenstücke, kachelt nahtlos.
  const frags = [];
  for (let i = 0; i < 22; i++) frags.push([Math.floor(rand(i, 1, 41) * 16), Math.floor(rand(i, 2, 41) * 16), Math.floor(rand(i, 3, 41) * 4), rand(i, 4, 41)]);
  draw('block/shell_grit.png', (x, y) => {
    for (const [fx, fy, dir, kind] of frags) {
      const dx = (x - fx + 16) % 16, dy = (y - fy + 16) % 16;
      const shape = [[[0, 0], [1, 0], [2, 1]], [[0, 0], [0, 1], [1, 2]], [[1, 0], [0, 1], [0, 2]], [[0, 1], [1, 0], [2, 0]]][dir];
      const hitAt = shape.findIndex(([a, b]) => a === dx && b === dy);
      if (hitAt >= 0) {
        if (kind < 0.12) return hitAt === 0 ? '#56607a' : '#2e3440';          // Miesmuschel
        if (kind < 0.3) return hitAt === 0 ? '#f6d8cc' : '#e0aa98';          // rosa Herzmuschel
        return hitAt === 0 ? '#fffaf0' : hitAt === 1 ? '#efe4ce' : '#d8c8a8'; // helle Schale
      }
      if (shape.some(([a, b]) => a === dx && b === (dy + 15) % 16) && kind >= 0.12) return '#9a8a6c'; // Schatten darunter
    }
    return ['#b5a586', '#c4b597', '#d2c4a8', '#c9ba9c'][Math.floor(rand(x, y, 43) * 4)];
  });
  // Feuersteinknolle: Kreide mit drei unregelmäßigen, glänzenden Feuersteinen und heller Rinde.
  const nodules = [[4.5, 4.5, 2.8], [11.5, 7.5, 3.4], [5.5, 12, 2.4]];
  const inNodule = (x, y, grow) => nodules.find(([cx, cy, r]) => { const a = Math.atan2(y - cy, x - cx); return Math.hypot(x - cx, y - cy) < r + grow + Math.sin(a * 3 + cx) * 0.5; });
  draw('block/flint_nodule.png', (x, y) => {
    const px = x + 0.5, py = y + 0.5, n = inNodule(px, py, 0);
    if (n) {
      const [cx, cy, r] = n, lx = (px - cx) / r, ly = (py - cy) / r;
      if (lx < -0.1 && ly < -0.1 && lx + ly > -1.1 && lx + ly < -0.5) return '#7a7f8a';
      return ['#1c1d22', '#2a2c33', '#3b3e46', '#4e525c'][Math.max(0, Math.min(3, Math.round(1.6 - (lx + ly) * 1.2 + (rand(x, y, 47) - 0.5))))];
    }
    if (inNodule(px, py, 0.9)) return rand(x, y, 49) > 0.5 ? '#cfccc0' : '#bdb9ab';
    return TEXF.chalk(x, y);
  });
};
