// Malt die Bilder des Beta-Lands, die auch in Programmer Art jünger sind als die Beta. Selbst gemalt, nichts daraus kopiert.
// Aufruf: node tools/beta-textures.js   -> schreibt nach textures/block/beta und textures/block/beta_rose
const fs = require('fs');
const path = require('path');
const zlib = require('zlib');
const TEX = path.join(__dirname, '..', 'src', 'main', 'resources', 'assets', 'lostchapters', 'textures', 'block');
const N = (x, y, s) => { let h = (x * 374761393 + y * 668265263 + s * 974634777) | 0; h = Math.imul(h ^ (h >>> 13), 1274126177); return ((h ^ (h >>> 16)) >>> 0) / 4294967295; };
function save(name, color) {
  const raw = Buffer.alloc(65 * 16);
  for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) {
    const c = color(x, y);
    if (c) raw.set([...c.slice(0, 3).map(v => Math.max(0, Math.min(255, Math.round(v)))), 255], y * 65 + 1 + x * 4);
  }
  const chunk = (type, data) => {
    const td = Buffer.concat([Buffer.from(type), data]), out = Buffer.alloc(td.length + 8);
    out.writeUInt32BE(data.length); td.copy(out, 4); out.writeUInt32BE(zlib.crc32(td), td.length + 4);
    return out;
  };
  const head = Buffer.alloc(13); head.writeUInt32BE(16, 0); head.writeUInt32BE(16, 4); head[8] = 8; head[9] = 6;
  const file = path.join(TEX, name + '.png');
  fs.mkdirSync(path.dirname(file), { recursive: true });
  fs.writeFileSync(file, Buffer.concat([Buffer.from([137, 80, 78, 71, 13, 10, 26, 10]), chunk('IHDR', head), chunk('IDAT', zlib.deflateSync(raw)), chunk('IEND', Buffer.alloc(0))]));
}
// Kies: jeder Punkt ein eigener Stein, grau, rosa und dunkelbraun durcheinander.
save('beta/gravel', (x, y) => {
  const v = 88 + N(x, y, 1) * 84, k = N(x, y, 2);
  if (k < 0.12) return [v * 0.74, v * 0.66, v * 0.62];
  return k < 0.45 ? [v * 1.16, v, v * 0.97] : [v * 1.03, v, v * 1.02];
});
// Schwamm: gelb mit dunklen Löchern.
const holes = [[2, 1, 2, 1], [9, 0, 1, 2], [13, 3, 2, 2], [5, 4, 2, 2], [1, 6, 1, 2], [9, 7, 3, 1], [14, 8, 1, 1], [4, 9, 2, 1], [12, 11, 2, 2], [7, 11, 1, 1], [1, 12, 2, 2], [8, 14, 2, 1]];
save('beta/sponge', (x, y) => {
  const v = N(x, y, 3), hole = holes.find(([a, b, w, h]) => x >= a && x < a + w && y >= b && y < b + h);
  if (hole) return x === hole[0] && y === hole[1] ? [40, 38, 8] : [92, 88, 18];
  return [188 + v * 44, 188 + v * 42, 52 + v * 36];
});
// Eisenblock: glatt und hell, ohne die waagerechten Rillen, nur am Rand ein Schatten.
save('beta/iron_block', (x, y) => {
  if (x === 0 || y === 0) return [226, 226, 226];
  if (x === 15 || y === 15) return [178, 178, 178];
  const v = 246 - Math.max(0, x + y - 17) * 1.6 - (N(x >> 1, y >> 1, 5) > 0.75 ? 5 : 0);
  return [v, v, v];
});
const ROSE = { r: [247, 7, 15], d: [172, 0, 8], k: [104, 0, 4], g: [16, 134, 10], l: [40, 166, 24], b: [98, 68, 32] };
const rose = ['................', '................', '................', '................', '......rrr.......', '.....rrdrr......', '......rkdrr.....', '.....rrrrr......',
  '......drd.......', '.......g........', '.....l.g........', '......lgg.......', '........g.b.....', '.......gg.......', '.......g........', '.......g........'];
save('beta_rose', (x, y) => ROSE[rose[y][x]]);
