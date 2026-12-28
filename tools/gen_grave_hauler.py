#!/usr/bin/env python3
"""Grave Hauler (bbmodel, Blockbench free-format, face-UV, texture 512x512) -> client/GraveHaulerQuads.java + textures/entity/grave_hauler.png.
Source: tools/art_horde/grave_hauler/Grave_Hauler.bbmodel, a variant of 'Breakwall Catapult' by @yair (CC BY), see CREDITS.md.
Like gen_airship.py every face is a quad (x, y, z, u, v) x4 + normal, drawn directly (client/GraveHaulerModel.java), because the faces have free UVs.
Conventions (checked against the model's own preview): BB space is y-up, front is -z, rotations are right-handed with R = Rz*Ry*Rx about the element/group origin.
Model space: x,z kept, y_model = 24 - y, everything scaled by S (BB px -> model px).
Parts: frame (static body, parent of all others), whlR0/whlR1/whlL0/whlL1, winch, arm (parent of bucket), bucket (parent of boulder), boulder.
Usage: gen_grave_hauler.py [--preview out.png]"""
import json, math, os, shutil, struct, sys
import numpy as np

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SRC = os.path.join(ROOT, "tools", "art_horde", "grave_hauler")
JAVA = os.path.join(ROOT, "src", "main", "java", "com", "aoe2mod", "client", "GraveHaulerQuads.java")
TEX = os.path.join(ROOT, "src", "main", "resources", "assets", "aoe2", "textures", "entity", "grave_hauler.png")
S = 0.30
TEXSIZE = 512
FACE_DIR = {"north": (0, 0, -1), "south": (0, 0, 1), "east": (1, 0, 0), "west": (-1, 0, 0), "up": (0, 1, 0), "down": (0, -1, 0)}


def rot(rx, ry, rz):
    rx, ry, rz = np.radians([rx, ry, rz])
    X = np.array([[1, 0, 0], [0, math.cos(rx), -math.sin(rx)], [0, math.sin(rx), math.cos(rx)]])
    Y = np.array([[math.cos(ry), 0, math.sin(ry)], [0, 1, 0], [-math.sin(ry), 0, math.cos(ry)]])
    Z = np.array([[math.cos(rz), -math.sin(rz), 0], [math.sin(rz), math.cos(rz), 0], [0, 0, 1]])
    return Z @ Y @ X


def cube_quads(e):
    """Quads in BB space (y-up, absolute): [(corner xyz x4, uv x4, normal)]."""
    fx, fy, fz = e["from"]; tx, ty, tz = e["to"]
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
        if u1 == u2 or v1 == v2:
            continue
        xs = {round(p[0], 4) for p in c}; ys = {round(p[1], 4) for p in c}; zs = {round(p[2], 4) for p in c}
        if (len(xs) > 1) + (len(ys) > 1) + (len(zs) > 1) < 2:
            continue
        pts = [o + R @ (np.array(p, dtype=float) - o) for p in c]
        n = R @ np.array(FACE_DIR[face], dtype=float)
        out.append((pts, [(u1, v1), (u2, v1), (u2, v2), (u1, v2)], n))
    return out


def main():
    d = json.load(open(os.path.join(SRC, "Grave_Hauler.bbmodel"), encoding="utf-8"))
    els = {e["uuid"]: e for e in d["elements"]}
    groups = {g["uuid"]: g for g in d["groups"]}
    parts = {}
    def walk(node):
        g = groups[node["uuid"]]
        parts[g["name"]] = {"origin": np.array(g["origin"], dtype=float), "cubes": [els[c] for c in node["children"] if isinstance(c, str)]}
        for c in node["children"]:
            if not isinstance(c, str):
                walk(c)
    for n in d["outliner"]:
        walk(n)
    order = ["frame", "whlR0", "whlR1", "whlL0", "whlL1", "winch", "arm", "bucket", "boulder"]
    for k in order:
        assert k in parts, k

    def model(p):          # BB -> model space (unscaled pivot handling done by caller)
        return np.array([p[0] * S, 24.0 - p[1] * S, p[2] * S])

    def fmt(v):
        v = round(float(v), 4)
        return ("%g" % (0.0 if v == 0 else v)) + "F"

    arrays, pivots, count = {}, {}, {}
    blob = bytearray()
    for k in order:
        pv = model(parts[k]["origin"]); pivots[k] = pv
        rows = []
        vals_all = []
        for e in parts[k]["cubes"]:
            for pts, uvs, n in cube_quads(e):
                vals = []
                for p, uv in zip(pts, uvs):
                    m = model(p) - pv
                    vals += [m[0], m[1], m[2], uv[0], uv[1]]
                vals += [n[0], -n[1], n[2]]
                rows.append(1); vals_all += vals
        blob += struct.pack(">i", len(vals_all)) + struct.pack(">%df" % len(vals_all), *vals_all)
        count[k] = len(rows)

    def const(name):
        return name.upper()

    body = "".join(f"    static final float[] {const(k)} = PARTS[{i}];\n" for i, k in enumerate(order))
    BIN = os.path.join(ROOT, "src", "main", "resources", "assets", "aoe2", "models", "grave_hauler_quads.bin")
    os.makedirs(os.path.dirname(BIN), exist_ok=True)
    open(BIN, "wb").write(bytes(blob))
    pv = "".join(f"    static final float[] PIVOT_{const(k)} = {{{fmt(pivots[k][0])}, {fmt(pivots[k][1])}, {fmt(pivots[k][2])}}};\n" for k in order)
    src = f'''package com.aoe2mod.client;

/** AUTO-GENERATED by tools/gen_grave_hauler.py (data: tools/art_horde/grave_hauler/) - don't edit by hand.
 *  Grave Hauler: The Horde's Corpse Wagon, a variation of @yair's "Breakwall Catapult" (CC BY), see CREDITS.md.
 *  Each quad = 4 vertices (x, y, z, u, v) + normal (nx, ny, nz) = 23 numbers; pixel coordinates in model space (y down), vertices relative to each part's PIVOT_*. Texture 512x512. */
final class GraveHaulerQuads {{
    private GraveHaulerQuads() {{}}

    static final int TEX = {TEXSIZE};
{pv}
    /** Quad data is in assets/aoe2/models/grave_hauler_quads.bin (the JVM limits a method to 64 KB of bytecode so it is not embedded as a Java array): for each part in order {order}, an int float count then the floats (big-endian). */
    private static final float[][] PARTS = load();

    private static float[][] load() {{
        try (java.io.DataInputStream in = new java.io.DataInputStream(new java.io.BufferedInputStream(GraveHaulerQuads.class.getResourceAsStream("/assets/aoe2/models/grave_hauler_quads.bin")))) {{
            float[][] out = new float[{len(order)}][];
            for (int i = 0; i < out.length; i++) {{
                out[i] = new float[in.readInt()];
                for (int j = 0; j < out[i].length; j++) out[i][j] = in.readFloat();
            }}
            return out;
        }} catch (java.io.IOException | NullPointerException e) {{
            throw new IllegalStateException("grave_hauler_quads.bin is missing or corrupt", e);
        }}
    }}

{body}}}
'''
    open(JAVA, "w", encoding="utf-8", newline="\n").write(src)
    shutil.copy(os.path.join(SRC, "grave_hauler.png"), TEX)
    print("ok quads per part", count)
    if "--preview" in sys.argv:
        preview(d, parts, order, sys.argv[sys.argv.index("--preview") + 1])


def preview(d, parts, order, out):
    """Software render (z-buffer) of the rest pose from a front-left-above camera, to compare with Grave_Hauler_Preview.jpg."""
    from PIL import Image
    tex = np.array(Image.open(os.path.join(SRC, "grave_hauler.png")).convert("RGBA"))
    W = H = 900
    img = np.zeros((H, W, 4), dtype=np.uint8); img[:] = (30, 28, 36, 255)
    zb = np.full((H, W), 1e9)
    az, el = math.radians(35), math.radians(-25)            # camera looks at the front (-z) from the front-left
    ca, sa, ce, se = math.cos(az), math.sin(az), math.cos(el), math.sin(el)
    def proj(p):
        x, y, z = p[0] - 0, p[1] - 55, p[2] - 3
        x1 = ca * x + sa * z; z1 = -sa * x + ca * z          # yaw
        y2 = ce * y - se * z1; z2 = se * y + ce * z1         # pitch
        return np.array([W / 2 + x1 * 5.2, H * 0.55 - y2 * 5.2, z2])
    for k in order:
        for e in parts[k]["cubes"]:
            for pts, uvs, n in cube_quads(e):
                P = [proj(p) for p in pts]
                for tri in ((0, 1, 2), (0, 2, 3)):
                    a, b, c = (P[i] for i in tri)
                    ua, ub, uc = (np.array(uvs[i]) for i in tri)
                    minx, maxx = int(max(0, min(a[0], b[0], c[0]))), int(min(W - 1, max(a[0], b[0], c[0])))
                    miny, maxy = int(max(0, min(a[1], b[1], c[1]))), int(min(H - 1, max(a[1], b[1], c[1])))
                    den = (b[1] - c[1]) * (a[0] - c[0]) + (c[0] - b[0]) * (a[1] - c[1])
                    if abs(den) < 1e-9: continue
                    for y in range(miny, maxy + 1):
                        for x in range(minx, maxx + 1):
                            w1 = ((b[1] - c[1]) * (x - c[0]) + (c[0] - b[0]) * (y - c[1])) / den
                            w2 = ((c[1] - a[1]) * (x - c[0]) + (a[0] - c[0]) * (y - c[1])) / den
                            w3 = 1 - w1 - w2
                            if w1 < -1e-6 or w2 < -1e-6 or w3 < -1e-6: continue
                            z = w1 * a[2] + w2 * b[2] + w3 * c[2]
                            if z >= zb[y, x]: continue
                            uv = w1 * ua + w2 * ub + w3 * uc
                            tx = min(TEXSIZE - 1, max(0, int(uv[0]))); ty = min(TEXSIZE - 1, max(0, int(uv[1])))
                            px = tex[ty, tx]
                            if px[3] < 128: continue
                            zb[y, x] = z; img[y, x] = px
    Image.fromarray(img).save(out)


main()
