// Schaltet die Waffe des Hohlen Königs auf Entwurf a, b oder c um: Boss-Modellteil in CryptKnightModel.java,
// Boss-Textur (über knight-designs.js), Inventarbild, 3D-Handmodell samt Textur und Item-Definition.
// Aufruf: node tools/weapon-draft.js a|b|c
const fs = require('fs');
const path = require('path');
const zlib = require('zlib');
const { DRAFTS, paintWeapon, itemModel, javaPart } = require('./knight-weapons');

const key = (process.argv[2] || '').toLowerCase();
const draft = DRAFTS[key];
if (!draft) { console.error('Aufruf: node tools/weapon-draft.js a|b|c'); process.exit(1); }
const ROOT = path.join(__dirname, '..');
const ASSETS = path.join(ROOT, 'src', 'main', 'resources', 'assets', 'lostchapters');
const JAVA = path.join(ROOT, 'src', 'client', 'java', 'de', 'derpvpclient', 'lostchapters', 'client', 'dungeon', 'CryptKnightModel.java');

const CRC = (() => { const t = []; for (let n = 0; n < 256; n++) { let c = n; for (let k = 0; k < 8; k++) c = c & 1 ? 0xedb88320 ^ (c >>> 1) : c >>> 1; t[n] = c >>> 0; } return t; })();
const crc = buf => { let c = 0xffffffff; for (const b of buf) c = CRC[(c ^ b) & 255] ^ (c >>> 8); return (c ^ 0xffffffff) >>> 0; };
function chunk(type, data) {
  const len = Buffer.alloc(4); len.writeUInt32BE(data.length);
  const td = Buffer.concat([Buffer.from(type), data]); const c = Buffer.alloc(4); c.writeUInt32BE(crc(td));
  return Buffer.concat([len, td, c]);
}
function png(file, w, h, get) { // get(x, y) -> 'rrggbb' oder null
  const raw = Buffer.alloc((w * 4 + 1) * h);
  for (let y = 0; y < h; y++) for (let x = 0; x < w; x++) {
    const c = get(x, y); if (!c) continue;
    const o = y * (w * 4 + 1) + 1 + x * 4;
    raw[o] = parseInt(c.slice(0, 2), 16); raw[o + 1] = parseInt(c.slice(2, 4), 16); raw[o + 2] = parseInt(c.slice(4, 6), 16); raw[o + 3] = 255;
  }
  const ihdr = Buffer.alloc(13); ihdr.writeUInt32BE(w, 0); ihdr.writeUInt32BE(h, 4); ihdr[8] = 8; ihdr[9] = 6;
  fs.writeFileSync(file, Buffer.concat([Buffer.from([137, 80, 78, 71, 13, 10, 26, 10]), chunk('IHDR', ihdr), chunk('IDAT', zlib.deflateSync(raw)), chunk('IEND', Buffer.alloc(0))]));
}
const json = (file, obj) => fs.writeFileSync(file, JSON.stringify(obj, null, 2) + '\n');

// 1. Modellteil im Java-Code zwischen den Markierungen ersetzen
const java = fs.readFileSync(JAVA, 'utf8');
const re = /(\t\t\/\/ <waffe> Entwurf )\w([^\n]*\n)[\s\S]*?(\t\t\/\/ <\/waffe>)/;
if (!re.test(java)) throw new Error('Markierung <waffe> fehlt in CryptKnightModel.java');
fs.writeFileSync(JAVA, java.replace(re, (m, a, b, c) => `${a}${key}${b}\t\t// ${draft.name}\n\t\t${javaPart(draft)}\n${c}`));

// 2. Inventarbild und Handmodell-Textur
const [rows, pal] = draft.icon;
png(path.join(ASSETS, 'textures', 'item', 'knight_blade.png'), 16, 16, (x, y) => (rows[y][x] === '.' ? null : pal[rows[y][x]]));
const tex = new Array(64 * 64).fill(null);
paintWeapon(draft, (x, y, c) => { tex[y * 64 + x] = c; });
png(path.join(ASSETS, 'textures', 'item', 'knight_blade_model.png'), 64, 64, (x, y) => tex[y * 64 + x]);

// 3. Modelle: flaches Bild für Inventar, Boden und Rahmen, 3D-Modell in der Hand (wie beim Fernrohr)
json(path.join(ASSETS, 'models', 'item', 'knight_blade.json'), { parent: 'minecraft:item/handheld', textures: { layer0: 'lostchapters:item/knight_blade' } });
json(path.join(ASSETS, 'models', 'item', 'knight_blade_in_hand.json'), itemModel(draft));
json(path.join(ASSETS, 'items', 'knight_blade.json'), { model: { type: 'minecraft:select', property: 'minecraft:display_context',
  cases: [{ when: ['gui', 'ground', 'fixed', 'on_shelf'], model: { type: 'minecraft:model', model: 'lostchapters:item/knight_blade' } }],
  fallback: { type: 'minecraft:model', model: 'lostchapters:item/knight_blade_in_hand' } } });

// 4. Boss-Textur neu malen (liest den Entwurf aus dem Modell)
require('./knight-designs');
console.log('Waffe: Entwurf', key, draft.name);
