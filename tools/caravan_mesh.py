"""Baut Entity-Modelle aus Quadern: verteilt die UV-Felder, malt die Haut und schreibt das Netz als Java.
Einheiten wie in den Entwürfen: 16 = ein Block, y nach oben, +z ist vorn, Quader = Mitte x/z und Unterkante y."""
import math
import os
from storm_paint import Skin, rgb

JAVA = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src', 'client', 'java', 'de', 'derpvpclient', 'lostchapters', 'client', 'caravan', 'CaravanMeshes.java')


class Part:
    def __init__(self, model, name, parent, pivot, rot):
        self.model, self.name, self.parent, self.pivot, self.rot, self.boxes = model, name, parent, pivot, rot, []

    def box(self, w, h, d, x, y, z, pick, rot=None, uv=None, grow=0.0):
        """rot dreht den Quader um seine eigene Mitte; uv: Name eines Feldes, das sich mehrere gleiche Quader teilen."""
        if rot:
            p = self.model.part(f'{self.name}_{len(self.model.parts)}', self, (x, y + h / 2, z), rot)
            p.box(w, h, d, 0, -h / 2, 0, pick, uv=uv, grow=grow)
        else:
            self.boxes.append(((w, h, d), (x, y, z), self.model.field(w, h, d, pick, uv), grow))
        return self


class Model:
    def __init__(self, name, width):
        self.name, self.width, self.parts, self.fields, self.shared = name, width, [], [], {}

    def part(self, name, parent=None, pivot=(0, 0, 0), rot=(0, 0, 0)):
        p = Part(self, name, parent, pivot, rot)
        self.parts.append(p)
        return p

    def field(self, w, h, d, pick, uv):
        if uv and uv in self.shared:
            return self.shared[uv]
        f = {'size': (w, h, d), 'pick': pick, 'at': None}
        self.fields.append(f)
        if uv:
            self.shared[uv] = f
        return f

    def pack(self):
        """Regalpackung: hohe Felder zuerst, jede Reihe füllt die Breite."""
        x = y = row = 0
        for f in sorted(self.fields, key=lambda f: -(f['size'][1] + f['size'][2])):
            w, h, d = (int(math.ceil(v)) for v in f['size'])
            fw, fh = 2 * (w + d), h + d
            assert fw <= self.width, (self.name, f['size'])
            if x + fw > self.width:
                x, y, row = 0, y + row, 0
            f['at'] = (x, y)
            x, row = x + fw, max(row, fh)
        self.height = 16
        while self.height < y + row:
            self.height *= 2

    def paint(self, name=None, only=None):
        """only: Funktion, die ein Feld umfärbt (für Varianten auf demselben Netz)."""
        skin = Skin(self.width, self.height)
        for f in self.fields:
            w, h, d = (int(math.ceil(v)) for v in f['size'])
            skin.box(*f['at'], w, h, d, only(f['pick']) if only else f['pick'])
        skin.save(name or self.name)
        return skin.img

    def java(self):
        n = lambda v: f'{v:.3f}'.rstrip('0').rstrip('.') + 'F' if v % 1 else str(int(v))
        out = [f'\tstatic LayerDefinition {self.name}() {{', '\t\tMeshDefinition mesh = new MeshDefinition();', '\t\tPartDefinition root = mesh.getRoot();']
        kids = {p.parent for p in self.parts}
        for p in self.parts:
            cubes = 'CubeListBuilder.create()'
            for (w, h, d), (x, y, z), f, g in p.boxes:
                grow = f', new CubeDeformation({n(g)})' if g else ''
                cubes += f'.texOffs({f["at"][0]}, {f["at"][1]}).addBox({n(x - w / 2)}, {n(-(y + h))}, {n(-(z + d / 2))}, {n(w)}, {n(h)}, {n(d)}{grow})'
            px, py, pz = p.pivot
            py = -py if p.parent else 24 - py
            a, b, c = p.rot
            pose = f'PartPose.offsetAndRotation({n(px)}, {n(py)}, {n(-pz)}, {n(a)}, {n(-b)}, {n(-c)})' if any(p.rot) else f'PartPose.offset({n(px)}, {n(py)}, {n(-pz)})'
            head = f'PartDefinition {p.name} = ' if p in kids else ''
            out.append(f'\t\t{head}{p.parent.name if p.parent else "root"}.addOrReplaceChild("{p.name}", {cubes}, {pose});')
        out += [f'\t\treturn LayerDefinition.create(mesh, {self.width}, {self.height});', '\t}']
        return '\n'.join(out).replace('-0,', '0,')


def write(models, package='caravan', name='CaravanMeshes', what='Karawanen-Figuren', tool='caravan-mobs.py'):
    with open(os.path.join(os.path.dirname(JAVA), '..', package, name + '.java'), 'w') as f:
        f.write(f'package de.derpvpclient.lostchapters.client.{package};\n\n' + ''.join(f'import net.minecraft.client.model.geom.{i};\n' for i in (
            'PartPose', 'builders.CubeDeformation', 'builders.CubeListBuilder', 'builders.LayerDefinition', 'builders.MeshDefinition', 'builders.PartDefinition'))
            + f'\n/** Netze der {what}. Erzeugt von tools/{tool}, dort ändern. */\nfinal class {name} {{\n\tprivate {name}() {{}}\n\n'
            + '\n\n'.join(m.java() for m in models) + '\n}\n')


# ---------- Vorschau ----------

def preview(models, file, yaw=-35, pitch=20, scale=4, size=(700, 600), skins=None, ground=0.12):
    """Einfaches Bild ohne Spiel: jeder Bildpunkt der Haut wird als Punktwolke mit Tiefenprüfung gezeichnet."""
    import numpy as np
    from PIL import Image

    def rot(a, b, c):
        ca, sa, cb, sb, cc, sc = math.cos(a), math.sin(a), math.cos(b), math.sin(b), math.cos(c), math.sin(c)
        x = np.array([[1, 0, 0], [0, ca, -sa], [0, sa, ca]])
        y = np.array([[cb, 0, sb], [0, 1, 0], [-sb, 0, cb]])
        z = np.array([[cc, -sc, 0], [sc, cc, 0], [0, 0, 1]])
        return z @ y @ x
    W, H = size
    img = np.zeros((H, W, 3), np.uint8) + np.array([150, 190, 225], np.uint8)
    depth = np.full((H, W), -1e9)
    view = rot(math.radians(pitch), 0, 0) @ rot(0, math.radians(yaw), 0)
    for mi, m in enumerate(models):
        tex = np.asarray(skins[mi] if skins else m.paint())
        pose = {None: (np.eye(3), np.zeros(3))}
        for p in m.parts:
            r, t = pose[p.parent]
            pose[p] = (r @ rot(*p.rot), t + r @ np.array(p.pivot, float))
            r, t = pose[p]
            for (w, h, d), (x, y, z), f, g in p.boxes:
                u, v = f['at']
                iw, ih, idd = (int(math.ceil(q)) for q in (w, h, d))
                lo, hi = np.array([x - w / 2 - g, y - g, z - d / 2 - g]), np.array([x + w / 2 + g, y + h + g, z + d / 2 + g])
                faces = [('top', u + idd, v, iw, idd, lambda a, b: (a, 1 + 0 * a, b), (0, 1, 0), 1.0), ('bottom', u + idd + iw, v, iw, idd, lambda a, b: (a, 0 * a, b), (0, -1, 0), .5),
                         ('right', u, v + idd, idd, ih, lambda a, b: (0 * a, 1 - b, a), (-1, 0, 0), .72), ('front', u + idd, v + idd, iw, ih, lambda a, b: (a, 1 - b, 1 + 0 * a), (0, 0, 1), .86),
                         ('left', u + idd + iw, v + idd, idd, ih, lambda a, b: (1 + 0 * a, 1 - b, 1 - a), (1, 0, 0), .72), ('back', u + 2 * idd + iw, v + idd, iw, ih, lambda a, b: (1 - a, 1 - b, 0 * a), (0, 0, -1), .86)]
                for _, fu, fv, fw, fh, at, normal, light in faces:
                    if (view @ r @ np.array(normal, float))[2] <= 0.001 and not (w == 0 or d == 0):
                        continue
                    n = max(2, int(scale * 1.7))
                    a, b = np.meshgrid((np.arange(fw * n) + .5) / (fw * n), (np.arange(fh * n) + .5) / (fh * n))
                    a, b = a.ravel(), b.ravel()
                    c = tex[np.minimum(fv + (b * fh).astype(int), tex.shape[0] - 1), np.minimum(fu + (a * fw).astype(int), tex.shape[1] - 1)]
                    pts = np.stack(at(a, b), 1) * (hi - lo) + lo
                    pts = (view @ (r @ pts.T + t[:, None])).T
                    sx, sy = (W / 2 + pts[:, 0] * scale).astype(int), (H * (1 - ground) - pts[:, 1] * scale).astype(int)
                    ok = (sx >= 0) & (sx < W) & (sy >= 0) & (sy < H) & (c[:, 3] > 20)
                    sx, sy, z0, col = sx[ok], sy[ok], pts[ok, 2], c[ok, :3] * light
                    o = np.argsort(z0)
                    sx, sy, z0, col = sx[o], sy[o], z0[o], col[o]
                    keep = z0 > depth[sy, sx]
                    img[sy[keep], sx[keep]] = col[keep]
                    depth[sy[keep], sx[keep]] = z0[keep]
    Image.fromarray(img).save(file)
