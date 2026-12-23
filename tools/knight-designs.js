// Gruftritter „Hohler König“: 128x64-Textur und Leuchtbild, passend zu client/dungeon/CryptKnightModel.
// Aufruf: node tools/knight-designs.js
const fs = require('fs');
const path = require('path');
const zlib = require('zlib');
const DIR = path.join(__dirname, '..', 'src', 'main', 'resources', 'assets', 'lostchapters', 'textures', 'entity');
const CRC = (() => { const t = []; for (let n = 0; n < 256; n++) { let c = n; for (let k = 0; k < 8; k++) c = c & 1 ? 0xedb88320 ^ (c >>> 1) : c >>> 1; t[n] = c >>> 0; } return t; })();
const crc = buf => { let c = 0xffffffff; for (const b of buf) c = CRC[(c ^ b) & 255] ^ (c >>> 8); return (c ^ 0xffffffff) >>> 0; };
function chunk(type, data) {
  const len = Buffer.alloc(4); len.writeUInt32BE(data.length);
  const td = Buffer.concat([Buffer.from(type), data]); const c = Buffer.alloc(4); c.writeUInt32BE(crc(td));
  return Buffer.concat([len, td, c]);
}
const W = 128, H = 64;
function save(name, px) {
  const raw = Buffer.alloc((W * 4 + 1) * H);
  for (let i = 0; i < W * H; i++) {
    const c = px[i]; if (!c) continue;
    const o = Math.floor(i / W) * (W * 4 + 1) + 1 + (i % W) * 4;
    raw[o] = parseInt(c.slice(0, 2), 16); raw[o + 1] = parseInt(c.slice(2, 4), 16); raw[o + 2] = parseInt(c.slice(4, 6), 16); raw[o + 3] = 255;
  }
  const ihdr = Buffer.alloc(13); ihdr.writeUInt32BE(W, 0); ihdr.writeUInt32BE(H, 4); ihdr[8] = 8; ihdr[9] = 6;
  fs.writeFileSync(path.join(DIR, name + '.png'), Buffer.concat([Buffer.from([137, 80, 78, 71, 13, 10, 26, 10]), chunk('IHDR', ihdr), chunk('IDAT', zlib.deflateSync(raw)), chunk('IEND', Buffer.alloc(0))]));
}
const SH = { top: 1, front: 0, right: 0, left: -1, back: -1, bottom: -2 };
const hash = (x, y, s = 0) => { let h = (x * 374761393 + y * 668265263 + s * 2147483647) | 0; h = (h ^ (h >>> 13)) * 1274126177; return ((h ^ (h >>> 16)) >>> 0) / 4294967296; };
const t = (r, i) => r[Math.max(0, Math.min(r.length - 1, Math.round(i)))];
// Quader im Minecraft-Layout bemalen; fn(face, x, y, fw, fh, k, gx, gy) mit gx/gy = Lage in der Textur (für Rauschen).
function box(px, u, v, w, h, d, fn) {
  const faces = [['top', u + d, v, w, d], ['bottom', u + d + w, v, w, d], ['right', u, v + d, d, h], ['front', u + d, v + d, w, h],
    ['left', u + d + w, v + d, d, h], ['back', u + 2 * d + w, v + d, w, h]];
  for (const [f, fx, fy, fw, fh] of faces) for (let y = 0; y < fh; y++) for (let x = 0; x < fw; x++) {
    const c = fn(f, x, y, fw, fh, SH[f], fx + x, fy + y); if (c !== undefined) px[(fy + y) * W + fx + x] = c;
  }
}
// Pixelkarte: rows = Zeilen aus Zeichen, legend = Zeichen -> Farbe oder (x, y) => Farbe; '.' bleibt durchsichtig.
const pix = (rows, legend, x, y) => { const ch = rows[y][x]; if (ch === '.') return null; const v = legend[ch]; return typeof v === 'function' ? v(x, y) : v; };
// Wenige kurze Kratzer statt Rauschen: je 6x6-Feld höchstens ein diagonaler Strich aus 2-3 Pixeln.
const scratch = (gx, gy, seed, p = 0.3) => {
  const cx = Math.floor(gx / 6), cy = Math.floor(gy / 6);
  if (hash(cx, cy, seed) > p) return false;
  const ox = Math.floor(hash(cx, cy, seed + 1) * 4), oy = Math.floor(hash(cx, cy, seed + 2) * 4), len = 2 + (hash(cx, cy, seed + 3) < 0.5 ? 1 : 0);
  const dx = gx - cx * 6 - ox, dy = gy - cy * 6 - oy;
  return dx === dy && dx >= 0 && dx < len;
};
// Kettenhemd: Ringe in versetzten 2x2-Zellen (Licht oben links, Lücke unten rechts).
const mail = (r, b, x, y) => { const lx = (x + (y >> 1)) % 2, ly = y % 2; return t(r, lx === 0 && ly === 0 ? b + 1 : lx === 1 && ly === 1 ? b - 2 : b); };
const SOUL = ['1c6c80', '2aa8c0', '6ae4f4', 'c8fcff'];
const VOID = ['060a12', '0c1420', '142034'];

// ---------------- A: Hohler König ----------------
{
  const px = new Array(W * H).fill(null), glow = new Array(W * H).fill(null);
  const lit = (gx, gy, c) => { glow[gy * W + gx] = c; return c; };
  // gebläuter Stahl, Schatten kühl-violett, Licht kühl-hell
  const S = ['232438', '2f3450', '3e4866', '515f80', '687b9c', '8698b6', 'b0bfd4'];
  const G = ['5a3010', '8a5418', 'b88024', 'e0aa3a', 'f8dc7c'];
  const BONE = ['6a5e4c', '958870', 'beb294', 'e2dac2', 'f8f4e4'];
  const CAPE = ['2e0814', '4c0e1e', '6c1628', '8e2232', 'ae3440'];
  const L = ['2a160c', '442616', '623a20'];
  const steel = (b, k, gx, gy) => t(S, b + k + (scratch(gx, gy, 3) ? 1 : 0));

  // Helm: Krone als Goldreif, Visier mit Nasengrat, Sehschlitz mit zwei Seelenaugen
  const stl = Object.fromEntries([1, 2, 3, 4, 5, 6, 7].map(i => [String(i), S[i - 1]])); // Ziffer = Stahlton
  const helmFront = ['GGGGgggd', '56676654', '56677654', '55677544', 'aEaaaaEa', '556ss544', '455ss443', '445ss433', '22222211'];
  box(px, 0, 0, 8, 9, 8, (f, x, y, fw, fh, k, gx, gy) => {
    if (f === 'top') return (x === 0 || y === 0 || x === 7 || y === 7) ? t(G, 2 + (x === 0 || y === 0 ? 1 : 0)) : steel(5, 0, gx, gy);
    if (f === 'bottom') return S[1];
    if (f === 'front') return pix(helmFront, { g: G[3], G: G[4], d: G[2], a: VOID[0], s: VOID[1], E: () => lit(gx, gy, SOUL[3]), ...stl }, x, y);
    if (y === 0) return t(G, 3 + k);
    if (y === fh - 1) return S[1];
    if ((f === 'right' || f === 'left') && x === (f === 'right' ? 5 : 2) && y === 4) return t(G, 3 + k); // Niete am Wangenstück
    if (f === 'back' && (x === 3 || x === 4) && y > 1) return t(S, 4 + k + (x === 3 ? 1 : 0)); // Nackengrat
    return steel(4 - (y > 5 ? 1 : 0), k, gx, gy);
  });
  box(px, 32, 0, 1, 3, 1, (f, x, y) => t(G, 4 - y)); // Kronenzacken
  // Hörner als L: waagrechter Ansatz (Wurzel am Helm dunkel) und aufrechte Spitze, Ringwülste werden nach oben feiner
  box(px, 40, 0, 3, 2, 2, (f, x, y, fw, fh, k) => {
    if (f === 'bottom') return BONE[0];
    const root = f === 'back' ? x === 0 : x === fw - 1; // Helmseite (Modell-x = 0)
    if (f === 'right') return t(BONE, 2 + Math.min(0, k) - y); // Außenende, unter der Spitze
    if (f === 'left') return BONE[0];
    if (root) return t(BONE, 1 - y + (f === 'top' ? 1 : 0));
    if (x === 1 && f !== 'top') return t(BONE, 1 + Math.min(0, k)); // Ringwulst
    return t(BONE, 2 + Math.min(1, k + 1) - y);
  });
  box(px, 50, 0, 2, 5, 2, (f, x, y, fw, fh, k) => {
    if (f === 'top') return BONE[4]; if (f === 'bottom') return BONE[1];
    const ridge = y === 2 || y === 4; // Ringwülste, unten dichter
    return t(BONE, [4, 3, 2, 3, 2][y] - (ridge ? 1 : 0) + Math.min(0, k) - (x === fw - 1 && y > 0 ? 1 : 0));
  });

  // Brustpanzer, aufgebrochen: Rippen aus Seelenlicht in der Höhle
  const chest = ['dGGGGGGGGGGd', 'g6654bc5444g', 'g65bcccccb4g', 'g65crRRrrc4g', 'g6bcccccccbg', 'g65crRrrrc3g', 'g65ccccccc3g', 'g54bcrRrc43g', 'g5544bc4433g', 'd2222222222d'];
  box(px, 0, 17, 12, 10, 7, (f, x, y, fw, fh, k, gx, gy) => {
    if (f === 'top') return y === 0 || y === fh - 1 ? t(G, 3) : steel(5, 0, gx, gy);
    if (f === 'bottom') return S[1];
    if (f === 'front') return pix(chest, { ...stl, g: G[2], G: G[3], d: G[1], b: S[6], c: VOID[1], r: () => lit(gx, gy, SOUL[2]), R: () => lit(gx, gy, SOUL[3]) }, x, y);
    if (y === 0) return t(G, 3 + k);
    if (y === fh - 1) return t(G, 1);
    if (f === 'back' && (x === 5 || x === 6)) return t(S, 4 + k + (x === 5 ? 1 : 0));
    if (f === 'back' && y === 4) return t(S, 2 + k); // Plattenfuge
    return steel(4 - (y > 6 ? 1 : 0), k, gx, gy);
  });

  // Taille: Ledergürtel mit Goldschnalle, Kettenhemd, unten Goldsaum
  box(px, 38, 17, 8, 8, 5, (f, x, y, fw, fh, k, gx, gy) => {
    if (f === 'top' || f === 'bottom') return L[1];
    if (y === 0) return f === 'front' && (x === 3 || x === 4) ? G[4] : t(L, 2 + Math.min(0, k));
    if (y === 1) return f === 'front' && (x === 3 || x === 4) ? G[2] : t(L, 1 + Math.min(0, k));
    if (y === fh - 1) return x % 2 === 0 ? t(S, 3 + k) : t(S, 1 + k); // ausgefranster Kettensaum
    return mail(S, 4 + k, x, y);
  });

  // Umhang: Purpur mit Goldborte, feste Falten, zerfetzter Saum
  const folds = [0, 1, 1, 0, -1, 0, 1, 1, 0, -1, -1, 0];
  const hem = [27, 29, 28, 26, 29, 27, 25, 28, 29, 26, 28, 27];
  box(px, 64, 17, 12, 30, 1, (f, x, y, fw, fh, k, gx, gy) => {
    if (f === 'top') return G[3];
    if (f === 'bottom') return CAPE[0];
    if (f === 'left' || f === 'right') return y >= 26 ? (y > 27 ? null : CAPE[1]) : y < 2 ? G[2] : CAPE[1];
    if (y > hem[x]) return null;
    if (f === 'back' && x === 4 && (y === 13 || y === 14) || f === 'back' && x === 8 && y === 19) return null; // Risse
    const inside = f === 'front';
    if (y === 0) return inside ? G[1] : G[3];
    if (y === 1) return inside ? G[0] : G[2];
    if (!inside && (x === 0 || x === fw - 1) && y < 24) return G[x === 0 ? 3 : 2]; // Goldborte
    if (!inside && y >= 4 && y <= 8) { // Kronenwappen auf dem Rücken
      const row = ['....g.g.g...', '....gGgGg...', '....ggggg...', '....ddddd...', '............'][y - 4];
      if (row[x] !== '.') return { g: G[2], G: G[4], d: G[1] }[row[x]];
    }
    if (y === hem[x]) return t(CAPE, 0 + (inside ? 0 : 1));
    return t(CAPE, (inside ? 1 : 3) + folds[x] - (y > 18 && folds[x] <= 0 ? 1 : 0)); // unten nur die Faltentäler dunkler
  });

  // Königskragen über den Schultern: vorn Hermelinbesatz und zwei Goldspangen, sonst Purpur mit Goldkante
  const ERM = ['1e1a20', 'bcb4a6', 'e6e0d2', 'f8f4ea'];
  const ermine = (x, k) => (x % 4 === 1 ? ERM[0] : t(ERM, 2 + Math.min(1, k + (x % 4 === 2 ? 1 : 0))));
  box(px, 0, 56, 13, 2, 6, (f, x, y, fw, fh, k) => {
    if (f === 'bottom') return CAPE[0];
    if (f === 'top') {
      if (y === fh - 1) return ermine(x, 1);
      if (x === 0 || x === fw - 1) return G[x === 0 ? 3 : 2];
      return t(CAPE, 4 - (y === 0 ? 1 : 0) - (x === fw - 2 ? 1 : 0));
    }
    if (f === 'front') {
      if (y === 0) return ermine(x, 0);
      return x === 3 || x === 9 ? G[4] : x === 2 || x === 10 ? G[2] : CAPE[2];
    }
    return y === 0 ? t(CAPE, 3 + k) : t(G, 2 + Math.min(0, k));
  });

  // Arme: Oberarm, Ellbogenkachel mit Goldrand, Panzerhandschuh
  box(px, 0, 34, 4, 16, 4, (f, x, y, fw, fh, k, gx, gy) => {
    if (f === 'top') return S[4]; if (f === 'bottom') return S[1];
    if (y === 11) return t(G, 3 + Math.min(0, k));
    if (y >= 12) return y === 14 && f === 'front' ? t(S, 2) : t(S, 4 + k - (y === 15 ? 1 : 0) + (x === 0 ? 1 : 0)); // Handschuh mit Fingerfuge
    if (y === 6) return t(G, 2 + Math.min(0, k));
    if (y === 7 || y === 8) return t(S, 5 + k - (y === 8 ? 1 : 0));
    return steel(4 + (x === 0 ? 1 : 0) - (x === fw - 1 ? 1 : 0), k, gx, gy);
  });
  const pauldron = (f, x, y, fw, fh, k, gx, gy) => {
    if (f === 'top') return (x === 0 || y === 0 || x === fw - 1 || y === fh - 1) ? t(G, 2 + (x === 0 || y === 0 ? 1 : 0)) : t(S, 5 + (scratch(gx, gy, 7) ? 1 : 0) - (y > fh / 2 ? 1 : 0));
    if (f === 'bottom') return S[1];
    if (y === fh - 1) return t(G, 2 + Math.min(1, k + 1));
    return t(S, 5 + k - y);
  };
  box(px, 16, 34, 7, 3, 8, pauldron);
  box(px, 16, 45, 6, 3, 7, pauldron);

  // Beine 5x16x5: Goldband, Schenkelplatte mit Grat, Kniegelenk aus Lamellen, Beinschiene mit Nieten; unten steckt der Schuh
  box(px, 94, 10, 5, 16, 5, (f, x, y, fw, fh, k, gx, gy) => {
    if (f === 'top') return S[2]; if (f === 'bottom') return S[0];
    const front = f === 'front', mid = front && x === 2, lite = front && x === 1;
    if (y === 0) return t(S, 1 + Math.min(0, k)); // Schatten unter dem Kettenrock
    if (y === 1) return t(G, 3 + Math.min(0, k) - (x === fw - 1 ? 1 : 0)); // Goldband
    if (y <= 3) return mid ? S[6] : lite ? S[5] : steel(4 - (x === fw - 1 ? 1 : 0), k, gx, gy);
    if (y <= 5) return y === 4 ? t(S, 3 + k) : t(S, 2 + Math.min(0, k)); // Unterkante der Schenkelplatte, Fuge
    if (y <= 7) return y === 6 ? t(S, 4 + k) : t(S, 2 + Math.min(0, k)); // Kniegelenk: Lamelle zwischen zwei Fugen
    if (y >= 13) return S[1]; // unter dem Schuh
    if (y === 9 && !front && (x === 1 || x === 3)) return t(G, 3 + Math.min(0, k)); // Nieten an der Schiene
    if (y === 12) return t(S, 2 + Math.min(0, k));
    return mid ? t(S, 6 - (y > 10 ? 1 : 0)) : lite ? t(S, 5 - (y > 10 ? 1 : 0)) : steel(4 - (y > 10 ? 1 : 0) - (x === fw - 1 ? 1 : 0), k, gx, gy);
  });
  // Kniekachel mit Goldrand und hellem Buckel
  box(px, 46, 54, 5, 3, 2, (f, x, y, fw, fh, k) => {
    if (f === 'top') return S[5]; if (f === 'bottom') return S[1];
    if (y === 2) return t(G, 2 + Math.min(0, k));
    if (f !== 'front') return t(S, 4 + k);
    return x === 2 && y === 1 ? S[6] : t(S, 5 - y - (x === 4 ? 1 : 0) + (x === 1 && y === 0 ? 1 : 0));
  });
  // Eisenschuhe 6x3x7: Lamellen quer über dem Spann, goldener Saum über der Spitze, dunkle Ledersohle
  box(px, 60, 54, 6, 3, 7, (f, x, y, fw, fh, k, gx, gy) => {
    if (f === 'bottom') return x === 0 || x === fw - 1 ? L[1] : L[0];
    if (f === 'top') {
      if (y === fh - 1) return t(G, 3 - (x === fw - 1 ? 1 : 0)); // Kappe (Zeile an der Vorderseite)
      if (x === 0 || x === fw - 1) return t(S, 3 + (x === 0 ? 1 : 0));
      return y % 2 === 1 ? S[2] : t(S, 5 - (x === fw - 2 ? 1 : 0) + (x === 1 ? 1 : 0) - (y > 3 ? 1 : 0)); // Lamellen mit Fugen
    }
    if (y === fh - 1) return t(L, 1 + Math.min(0, k)); // Sohle
    if (f === 'front') return y === 0 ? t(S, 5 + (x === 1 ? 1 : 0) - (x === fw - 1 ? 1 : 0)) : t(S, 3 + (x === 2 || x === 3 ? 1 : 0)); // Spitze
    if (f === 'back') return y === 0 ? t(S, 3 + k) : t(S, 2 + k);
    if (x % 2 === 1 && y === 1) return t(S, 2 + Math.min(0, k)); // Lamellenfugen an der Seite
    return t(S, 4 + k - y + (y === 0 ? 1 : 0));
  });

  // Schwert: Lederwicklung, goldene Parierstange, Knauf mit Seelenstein, Klinge mit Runenrinne
  box(px, 90, 0, 2, 8, 2, (f, x, y) => (y === 0 || y === 7 ? G[2] : (y + x) % 3 === 0 ? L[0] : y % 2 ? L[1] : L[2]));
  box(px, 64, 49, 12, 2, 3, (f, x, y, fw, fh, k) => {
    if ((f === 'front' || f === 'back') && (x === 0 || x === fw - 1)) return t(G, 4 - y * 2);
    if ((f === 'front' || f === 'back') && (x === 5 || x === 6) && y === 0) return G[4];
    return t(G, 3 + k - y);
  });
  box(px, 98, 0, 3, 3, 3, (f, x, y, fw, fh, k, gx, gy) => ((f === 'front' || f === 'back') && x === 1 && y === 1 ? lit(gx, gy, SOUL[3]) : t(G, 3 + k - (y === 2 ? 1 : 0))));
  const BL = ['4c566a', '6e7a90', '96a2b6', 'bcc6d6', 'e2e8f0'];
  const runes = ['10', '11', '01', '00', '11', '10', '01', '11'];
  box(px, 114, 0, 6, 30, 1, (f, x, y, fw, fh, k, gx, gy) => {
    if (f === 'top') return BL[4]; if (f === 'bottom') return BL[1];
    if (f === 'left' || f === 'right') return t(BL, 3 + k);
    if (y < 3 && (x < 2 - y || x > fw - 3 + y)) return null; // Spitze
    if (x === 0) return BL[4]; if (x === fw - 1) return BL[1];
    if (x === 1) return BL[3]; if (x === fw - 2) return BL[2];
    if (y < 4 || y > 27) return x === 2 ? BL[2] : BL[1];
    const r = (y - 4) % 3 !== 2 && runes[Math.floor((y - 4) / 3) % 8][x - 2] === '1';
    return r ? lit(gx, gy, y % 3 === 0 ? SOUL[3] : SOUL[2]) : '1a2c3c';
  });
  save('crypt_knight', px); save('crypt_knight_glow', glow);
}
console.log('Gruftritter gemalt');
