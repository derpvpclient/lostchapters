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

  // ---------- Hering: schlanker Fisch schräg, Kopf unten links ----------
  const fishPart = (x, y) => {
    const u = ((x - 8) + (8 - y)) / Math.SQRT2, v = ((x - 8) - (8 - y)) / Math.SQRT2; // u: Kopf -> Schwanz, v: quer
    if (u > -7 && u < 5) { const w = 2.5 * Math.sqrt(1 - ((u + 1) / 6) ** 2); if (Math.abs(v) < w) return v < -0.4 ? 'back' : v > 1.1 ? 'belly' : 'side'; }
    if (u >= 4.5 && u < 8.2 && Math.abs(v) < (u - 4) * 0.9 && Math.abs(v) > (u - 6.6) * 1.2) return 'fin';
    return null;
  };
  const eye = (x, y) => Math.floor(x) === 3 && Math.floor(y) === 10;
  const herring = (cols) => (p, x, y, light) => eye(x, y) ? '#101010' : tone(cols[p], light, x, y, 3);
  sprite('raw_herring', fishPart, herring({
    back: ['#24485a', '#2f6078', '#3f7a92', '#5a96aa'], side: ['#8a9ca8', '#b4c4cc', '#d6e2e8', '#f2f8fa'],
    belly: ['#c4ccd0', '#dfe6ea', '#f4f8fa', '#ffffff'], fin: ['#3a5e70', '#527c8e', '#6a96a6', '#86aebc'] }), p => p === 'belly' || p === 'side' ? '#4a5a64' : '#14262e');
  sprite('cooked_herring', fishPart, herring({
    back: ['#4a2410', '#6a3616', '#8a4c1e', '#a8662a'], side: ['#9a5a22', '#bc7a32', '#d89a48', '#eeba66'],
    belly: ['#c8883a', '#e0a656', '#f0c27a', '#fadaa0'], fin: ['#5a2e12', '#764018', '#925422', '#ae6a2e'] }), () => '#2e1406');

  // ---------- Ringelgans: ganzer Vogel, gerupft bzw. gebraten (wie Vanilla-Hähnchen, aber größer) ----------
  const goosePart = (x, y) => {
    const bx = (x - 7.2) / 6.3, by = (y - 9.6) / 4.6;
    if (bx * bx + by * by < 1) return 'body';
    // zwei Keulen oben rechts mit Knochenenden
    for (const [lx, ly] of [[12.2, 3.6], [14.2, 6.0]]) {
      if (Math.hypot(x - lx, y - ly) < 1.25) return 'bone';
      if (seg(x, y, lx - 1, ly + 1, lx - 3.6, ly + 3.6) < 1.9) return 'leg';
    }
    return null;
  };
  const goose = (cols) => (p, x, y, light) => tone(cols[p], light, x, y, 7);
  sprite('raw_goose', goosePart, goose({
    body: ['#b8626a', '#d88a8c', '#eeaaa8', '#f8cac4'], leg: ['#c06a70', '#dc9294', '#f0b2ae', '#fad0ca'], bone: ['#d8d0c0', '#ece6da', '#fbf8f2'] }),
    p => p === 'bone' ? '#8a8476' : '#6e2c34');
  sprite('roast_goose', goosePart, (p, x, y, light) => {
    if (p === 'body' && rand(x, y, 9) > 0.9 && light > 0.3) return '#ffd890'; // Glanz vom Fett
    return goose({ body: ['#5a2a0e', '#86421a', '#ae6026', '#d08436'], leg: ['#6a3212', '#94501e', '#ba6e2c', '#da9040'], bone: ['#d8d0c0', '#ece6da', '#fbf8f2'] })(p, x, y, light);
  }, p => p === 'bone' ? '#8a8476' : '#2a1206');

  // ---------- Watvogel: kleine Keule mit Knochen ----------
  const legPart = (x, y) => {
    if (Math.hypot(x - 6.5, y - 6.5) < 4.8 || Math.hypot(x - 8.8, y - 8.8) < 2.6) return 'meat';
    const t = ((x - 9) + (y - 9)) / 2;
    if (t > 0 && t < 4.2 && Math.abs((x - 9) - (y - 9)) < 1.3) return 'bone';
    if (Math.hypot(x - 13.4, y - 12.4) < 1.2 || Math.hypot(x - 12.4, y - 13.4) < 1.2) return 'bone';
    return null;
  };
  sprite('raw_wader', legPart, (p, x, y, light) => tone(p === 'bone' ? ['#cfc6b4', '#e8e2d4', '#fbf8f2'] : ['#a8505a', '#cc7478', '#e49a98', '#f4bcb6'], light, x, y, 11),
    p => p === 'bone' ? '#7e7868' : '#5c222a');
  sprite('cooked_wader', legPart, (p, x, y, light) => tone(p === 'bone' ? ['#cfc6b4', '#e8e2d4', '#fbf8f2'] : ['#5e2c0e', '#8c4818', '#b86c28', '#d8923e'], light, x, y, 11),
    p => p === 'bone' ? '#7e7868' : '#2a1206');

  // ---------- Krebs: ganzer kleiner Krebs von oben, Scheren hoch (Pixelbild, linke Hälfte gespiegelt) ----------
  const CRAB = ['........', '..oo.o..', '.olmolo.', '.olmmmo.', '..ommdo.', '...ooo..', 'o...o.oo', '.o.olmmm', '..olmemm', 'o.olmmmm',
    '.oolmmmm', '..oodddd', '.o..oooo', 'o...o...', '........', '........'];
  const crab = (file, pal) => draw('item/' + file + '.png', (x, y) => { const row = CRAB[y], ch = x < 8 ? row[x] : row[15 - x];
    if (ch === '.') return null; const c = pal[ch]; return ch === 'm' && rand(x, y, 31) > 0.75 ? pal.l : c; });
  crab('raw_crab', { o: '#141c1a', d: '#34463f', m: '#4e6a60', l: '#6f8f82', e: '#050505' });
  crab('cooked_crab', { o: '#3e0804', d: '#9a2010', m: '#d23c1c', l: '#ff7440', e: '#1a0402' });

  // ---------- Aal: S-förmig, roh olivbraun, gebraten goldbraun ----------
  const eelPart = (x, y) => {
    for (let t = 0; t <= 1; t += 0.02) {
      const cx = 2.6 + t * 10.8 + Math.sin(t * Math.PI * 3) * 1.1, cy = 13.4 - t * 10.8 + Math.sin(t * Math.PI * 3) * 1.1, w = t < 0.1 ? 1.6 + t * 4 : 2.0 - Math.max(0, t - 0.7) * 4;
      if (Math.hypot(x - cx, y - cy) < w) return t < 0.12 ? 'head' : 'body';
    }
    return null;
  };
  const eelEye = (x, y) => Math.floor(x) === 3 && Math.floor(y) === 11;
  sprite('raw_eel', eelPart, (p, x, y, light) => eelEye(x, y) ? '#0a0a0a' : (light < 0.3 ? tone(['#b49a52', '#c8b068'], light, x, y, 17) : tone(['#3a3018', '#4e4224', '#665834', '#827246'], light, x, y, 17)),
    () => '#1a140a');
  sprite('smoked_eel', eelPart, (p, x, y, light) => eelEye(x, y) ? '#1a0a04' : tone(['#5a2c0e', '#86441a', '#b06628', '#d28a3c'], light, x, y, 17), () => '#2a1206');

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

  // ---------- Scholle: flacher, rautenförmiger Plattfisch mit orangen Punkten ----------
  const plaicePart = (x, y) => {
    const u = ((x - 7.5) + (8.5 - y)) / Math.SQRT2, v = ((x - 7.5) - (8.5 - y)) / Math.SQRT2;
    if ((Math.abs(u) / 6.4) ** 1.5 + (Math.abs(v) / 5) ** 1.5 < 1 && u < 5) return 'body';
    if (u >= 4.4 && u < 7.6 && Math.abs(v) < (u - 3.6) * 0.8) return 'fin';
    return null;
  };
  const plaiceEye = (x, y) => (Math.floor(x) === 4 && Math.floor(y) === 10) || (Math.floor(x) === 5 && Math.floor(y) === 11);
  const plaiceSpot = (x, y) => (x * 7 + y * 5) % 13 === 0;
  sprite('raw_plaice', plaicePart, (p, x, y, light) => plaiceEye(x, y) ? '#101010' : p === 'body' && plaiceSpot(Math.floor(x), Math.floor(y)) ? '#f07a28'
    : tone(p === 'fin' ? ['#4a3e26', '#5e5034', '#746444'] : ['#5a4c32', '#74644a', '#8e7e5e', '#a89878'], light, x, y, 51), () => '#221a0c');
  sprite('cooked_plaice', plaicePart, (p, x, y, light) => plaiceEye(x, y) ? '#2a1206' : tone(p === 'fin' ? ['#6a3212', '#8a4818', '#a8622a'] : ['#8a4818', '#b06a2a', '#d0904a', '#eab872'], light, x, y, 51), () => '#2e1406');

  // ---------- Hecht und Karpfen: Fisch schräg, Kopf unten links wie beim Hering ----------
  const lenFish = (len, fat) => (x, y) => {
    const u = ((x - 7.5) + (8.5 - y)) / Math.SQRT2, v = ((x - 7.5) - (8.5 - y)) / Math.SQRT2;
    if (u > -len && u < len - 1.5 && Math.abs(v) < fat * Math.sqrt(Math.max(0, 1 - (u / len) ** 2))) return 'body';
    if (u >= len - 1.8 && u < len + 1.6 && Math.abs(v) < (u - len + 2.4) * 0.9) return 'fin';
    return null;
  };
  const fishEye = (x, y, ex, ey) => Math.floor(x) === ex && Math.floor(y) === ey;
  const pike = lenFish(7.2, 1.9), carp = lenFish(5.8, 3.1);
  sprite('raw_pike', pike, (p, x, y, light) => fishEye(x, y, 4, 11) ? '#101010' : p === 'body' && (Math.floor(x) + Math.floor(y)) % 3 === 0 && light >= 0.3 ? '#c8c060'
    : tone(light < 0.3 ? ['#a8b86a', '#c8d090'] : ['#2a4420', '#3e5e2e', '#5e7e3c'], light, x, y, 53), () => '#101a0c');
  sprite('cooked_pike', pike, (p, x, y, light) => fishEye(x, y, 4, 11) ? '#2a1206' : tone(['#7a4416', '#a2642a', '#c88a48', '#e8b878'], light, x, y, 53), () => '#2e1406');
  sprite('raw_carp', carp, (p, x, y, light) => fishEye(x, y, 4, 11) ? '#101010' : p === 'body' && (Math.floor(x) * 2 + Math.floor(y)) % 4 === 0 ? '#6e5020'
    : tone(['#8a6428', '#a87e34', '#d0a450', '#ecc878'], light, x, y, 55), () => '#2a1c08');
  sprite('cooked_carp', carp, (p, x, y, light) => fishEye(x, y, 4, 11) ? '#2a1206' : tone(['#6a3a12', '#94582a', '#bc7e42', '#e0aa6a'], light, x, y, 55), () => '#2a1206');

  // ---------- Meer und Fluss: Makrele, Forelle, Wels, Thunfisch, Seeteufel ----------
  const cookedFish = (shape, seed) => (p, x, y, light) => fishEye(x, y, 4, 11) ? '#2a1206' : tone(['#6a3a12', '#94582a', '#bc7e42', '#e0aa6a'], light, x, y, seed);
  const mackerel = lenFish(6.8, 1.7), trout = lenFish(6.4, 2.2), catfish = lenFish(7.0, 2.5), tuna = lenFish(7.2, 2.8), angler = lenFish(5.2, 3.4);
  sprite('raw_mackerel', mackerel, (p, x, y, light) => fishEye(x, y, 4, 11) ? '#101010' : light >= 0.45 && p === 'body' && (Math.floor(x) - Math.floor(y) + 40) % 3 === 0 ? '#16303a'
    : tone(light < 0.4 ? ['#b8c8cc', '#e0eaec'] : ['#1e5a5a', '#2e7a72', '#4a9a88'], light, x, y, 61), () => '#0c1a1c');
  sprite('cooked_mackerel', mackerel, cookedFish(mackerel, 61), () => '#2a1206');
  sprite('raw_trout', trout, (p, x, y, light) => fishEye(x, y, 4, 11) ? '#101010' : p === 'body' && (Math.floor(x) * 3 + Math.floor(y) * 5) % 7 === 0 ? '#2a2a20'
    : tone(light > 0.35 && light < 0.6 ? ['#d86a6a', '#e88a80'] : ['#6a7a4a', '#8a9a62', '#b0b88a', '#dcdcc0'], light, x, y, 63), () => '#1c2012');
  sprite('cooked_trout', trout, cookedFish(trout, 63), () => '#2a1206');
  sprite('raw_catfish', catfish, (p, x, y, light) => fishEye(x, y, 4, 11) ? '#101010' : tone(['#2e2a24', '#46403a', '#625a50', '#8a8274'], light, x, y, 65), () => '#14120e');
  sprite('cooked_catfish', catfish, cookedFish(catfish, 65), () => '#2a1206');
  sprite('raw_tuna', tuna, (p, x, y, light) => fishEye(x, y, 4, 11) ? '#101010' : p === 'fin' ? '#e8c020' : tone(light < 0.4 ? ['#a8b0b8', '#d0d8e0'] : ['#14244a', '#20386a', '#34508a'], light, x, y, 67), () => '#0a1020');
  sprite('cooked_tuna', tuna, cookedFish(tuna, 67), () => '#2a1206');
  sprite('raw_anglerfish', angler, (p, x, y, light) => fishEye(x, y, 4, 11) ? '#e8e0a0' : tone(['#2a1e16', '#3e2e22', '#5a4434', '#7a604a'], light, x, y, 69), () => '#120c08');
  sprite('cooked_anglerfish', angler, cookedFish(angler, 69), () => '#2a1206');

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
