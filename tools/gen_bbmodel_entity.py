#!/usr/bin/env python3
"""Blockbench model (.bbmodel, cubes + groups + optional animations) -> assets/aoe2/models/entity/<name>.json + textures/entity/<name>.png.
Used by client/BbEntityModel (CPU skinning: every frame the bone matrices are rebuilt in Blockbench space, y-up, and the quads are drawn as y-down model space).
Conventions (same as gen_grave_hauler.py): right-handed rotations, R = Rz*Ry*Rx about the bone pivot, front is -z, model space y_model = 24 - y.
Usage: gen_bbmodel_entity.py <name> <path/to/model.bbmodel> [model json dir] [texture dir]   (ron-core: .../assets/reignofnether/models/entity/roce and .../textures/entities/roce)
Afterwards run tools/separate_coplanar.py <name> (ron-core), or faces in the same plane flicker."""
import base64, io, json, math, os, sys
import numpy as np
from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
FACE_DIR = {"north": (0, 0, -1), "south": (0, 0, 1), "east": (1, 0, 0), "west": (-1, 0, 0), "up": (0, 1, 0), "down": (0, -1, 0)}


def rot(rx, ry, rz):
    rx, ry, rz = np.radians([rx, ry, rz])
    X = np.array([[1, 0, 0], [0, math.cos(rx), -math.sin(rx)], [0, math.sin(rx), math.cos(rx)]])
    Y = np.array([[math.cos(ry), 0, math.sin(ry)], [0, 1, 0], [-math.sin(ry), 0, math.cos(ry)]])
    Z = np.array([[math.cos(rz), -math.sin(rz), 0], [math.sin(rz), math.cos(rz), 0], [0, 0, 1]])
    return Z @ Y @ X


def num(v):
    try:
        return float(v)
    except (TypeError, ValueError):
        return 0.0


def mesh_quads(e, shift):
    """a Blockbench mesh: every face (triangle or quad) as one quad, a triangle with its last corner doubled"""
    o = np.array(e.get("origin") or [0, 0, 0], dtype=float)
    R = rot(*(e.get("rotation") or [0, 0, 0]))
    out = []
    for f in e["faces"].values():
        keys = f["vertices"]
        if f.get("texture") is None or len(keys) < 3:
            continue
        pts = [o + R @ np.array(e["vertices"][k], dtype=float) for k in keys]
        uvs = [(f["uv"][k][0] + shift[f["texture"]], f["uv"][k][1]) for k in keys]
        if len(pts) == 4:                                   # Blockbench does not keep the corners of a mesh quad in order: sort them around the middle
            mid = sum(pts) / 4; n0 = np.cross(pts[1] - pts[0], pts[2] - pts[0]); ax = pts[0] - mid
            ang = [math.atan2(float(np.dot(np.cross(ax, p - mid), n0)), float(np.dot(ax, p - mid)) * np.linalg.norm(n0)) for p in pts]
            order = sorted(range(4), key=lambda i: ang[i] % (2 * math.pi)); pts = [pts[i] for i in order]; uvs = [uvs[i] for i in order]
        n = np.cross(pts[1] - pts[0], pts[2] - pts[0])
        if np.linalg.norm(n) < 1e-9:
            continue
        n = n / np.linalg.norm(n)
        pts, uvs = pts[::-1], uvs[::-1]                     # the winding of the cube faces below
        if len(pts) == 3:
            pts, uvs = pts + pts[-1:], uvs + uvs[-1:]
        out.append((pts, uvs, n))
    return out


def cube_quads(e, shift):
    fx, fy, fz = e["from"]; tx, ty, tz = e["to"]
    inf = num(e.get("inflate", 0))
    fx, fy, fz, tx, ty, tz = fx - inf, fy - inf, fz - inf, tx + inf, ty + inf, tz + inf
    corners = {
        "north": [(tx, ty, fz), (fx, ty, fz), (fx, fy, fz), (tx, fy, fz)],
        "south": [(fx, ty, tz), (tx, ty, tz), (tx, fy, tz), (fx, fy, tz)],
        "east": [(tx, ty, tz), (tx, ty, fz), (tx, fy, fz), (tx, fy, tz)],
        "west": [(fx, ty, fz), (fx, ty, tz), (fx, fy, tz), (fx, fy, fz)],
        "up": [(fx, ty, fz), (tx, ty, fz), (tx, ty, tz), (fx, ty, tz)],
        "down": [(fx, fy, tz), (tx, fy, tz), (tx, fy, fz), (fx, fy, fz)],
    }
    r = e.get("rotation") or [0, 0, 0]
    o = np.array(e.get("origin") or [(fx + tx) / 2, (fy + ty) / 2, (fz + tz) / 2], dtype=float)
    R = rot(*r)
    out = []
    for face, c in corners.items():
        fd = e["faces"].get(face)
        if not fd or fd.get("texture") is None:
            continue
        u1, v1, u2, v2 = fd["uv"]
        u1, u2 = u1 + shift[fd["texture"]], u2 + shift[fd["texture"]]
        if u1 == u2 or v1 == v2:
            continue
        xs = {round(p[0], 4) for p in c}; ys = {round(p[1], 4) for p in c}; zs = {round(p[2], 4) for p in c}
        if (len(xs) > 1) + (len(ys) > 1) + (len(zs) > 1) < 2:
            continue
        pts = [o + R @ (np.array(p, dtype=float) - o) for p in c]
        n = R @ np.array(FACE_DIR[face], dtype=float)
        out.append((pts, [(u1, v1), (u2, v1), (u2, v2), (u1, v2)], n))
    return out


def r3(v):
    v = round(float(v), 3)
    return 0 if v == 0 else v


def main():
    name, path = sys.argv[1], sys.argv[2]
    d = json.load(open(path, encoding="utf-8"))
    els = {e["uuid"]: e for e in d["elements"]}
    if "groups" not in d:                                   # v826: some exports (Blockbench 4.x "free" format) keep the groups only inside the outliner tree
        found = []
        def collect(nodes):
            for n in nodes:
                if isinstance(n, dict):
                    found.append(n); collect(n.get("children", []))
        collect(d["outliner"])
        d["groups"] = found
    groups = {g["uuid"]: g for g in d["groups"]}
    bones = []
    w, h = d["resolution"]["width"], d["resolution"]["height"]
    textures = d["textures"]
    used = sorted({f["texture"] for e in d["elements"] for f in (e.get("faces") or {}).values() if f.get("texture") is not None})
    shift = {t: i * w for i, t in enumerate(used)}          # UVs are in the resolution of the file: texture i starts i widths to the right
    def walk(node, parent):
        g = groups[node["uuid"]]
        idx = len(bones)
        quads = []
        b = {"n": g["name"], "p": parent, "o": [r3(x) for x in g["origin"]], "r": [r3(x) for x in (g.get("rotation") or [0, 0, 0])], "q": quads}
        bones.append(b)
        for c in node["children"]:
            if isinstance(c, str):
                for pts, uvs, n in (mesh_quads if els[c].get("type") == "mesh" else cube_quads)(els[c], shift):
                    for p, uv in zip(pts, uvs):
                        quads += [r3(p[0]), r3(p[1]), r3(p[2]), r3(uv[0]), r3(uv[1])]
                    quads += [r3(n[0]), r3(n[1]), r3(n[2])]
        for c in node["children"]:
            if not isinstance(c, str):
                walk(c, idx)
    loose = [n for n in d["outliner"] if isinstance(n, str)]
    assert not loose, "cubes outside groups: %d" % len(loose)
    for n in d["outliner"]:
        walk(n, -1)
    names = [b["n"] for b in bones]
    assert len(set(names)) == len(names), "duplicate bone names: " + str([n for n in names if names.count(n) > 1])
    anims = {}
    byuuid = {g["uuid"]: g["name"] for g in d["groups"]}
    # Blockbench 4.x subtracts the x and y rotation and the x position of a keyframe from the bone (bone rotations are added); files of format 5.0 are stored the plain way.
    old = int(str(d.get("meta", {}).get("format_version", "5.0")).split(".")[0]) < 5
    SIGN = {"rotation": (-1, -1, 1), "position": (-1, 1, 1)} if old else {}
    for a in d.get("animations", []):
        tracks = {}
        for key, an in a["animators"].items():
            bn = an.get("name") or byuuid.get(key)
            for kf in an.get("keyframes", []):
                dp = kf["data_points"][0]
                tracks.setdefault(bn, {}).setdefault(kf["channel"], []).append([r3(kf["time"])] + [r3(num(dp.get(ax)) * s) for ax, s in zip("xyz", SIGN.get(kf["channel"], (1, 1, 1)))])
        for t in tracks.values():
            for ch in t.values():
                ch.sort(key=lambda k: k[0])
        anims[a["name"]] = {"len": r3(a["length"]), "loop": a.get("loop", "once"), "t": tracks}
    outj = {"tex": [w * max(1, len(used)), h], "bones": bones, "anims": anims}
    mdir = sys.argv[3] if len(sys.argv) > 3 else os.path.join(ROOT, "src", "main", "resources", "assets", "aoe2", "models", "entity")
    os.makedirs(mdir, exist_ok=True)
    json.dump(outj, open(os.path.join(mdir, name + ".json"), "w"), separators=(",", ":"))
    tdir = sys.argv[4] if len(sys.argv) > 4 else os.path.join(ROOT, "src", "main", "resources", "assets", "aoe2", "textures", "entity")
    raw = lambda t: base64.b64decode(textures[t]["source"].split(",", 1)[1])
    if len(used) <= 1:
        open(os.path.join(tdir, name + ".png"), "wb").write(raw(used[0] if used else 0))
    else:                                                   # an atlas; textures of the file that are bigger than its resolution keep their pixels
        imgs = [Image.open(io.BytesIO(raw(t))).convert("RGBA") for t in used]
        cw, ch = max(i.width for i in imgs), max(i.height for i in imgs)
        atlas = Image.new("RGBA", (cw * len(imgs), ch))
        for k, i in enumerate(imgs):
            atlas.paste(i.resize((cw, ch), Image.NEAREST), (k * cw, 0))
        atlas.save(os.path.join(tdir, name + ".png"))
    pts = []
    for b in bones:
        q = b["q"]
        for base in range(0, len(q), 23):
            for k in range(4):
                pts.append((q[base + k * 5], q[base + k * 5 + 1], q[base + k * 5 + 2]))
    a = np.array(pts)
    print(name, "bones", len(bones), "quads", sum(len(b["q"]) // 23 for b in bones), "bbox min", a.min(0), "max", a.max(0), "anims", {k: v["len"] for k, v in anims.items()})


main()
