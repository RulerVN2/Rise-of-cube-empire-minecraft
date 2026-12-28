#!/usr/bin/env python3
"""Import the Gyrodyne model (Immersive Aircraft, GPL-3.0; texture by stohun) -> client/GyrodyneQuads.java + textures/entity/gyrodyne.png.
Source: tools/art_human/gyrodyne/gyrodyne.bbmodel (Blockbench, face UV, 128x128 texture). The model has free UV faces so it does NOT go through ModelPart/CubeListBuilder:
each face is a 4 vertex quad (x,y,z,u,v), drawn directly with VertexConsumer (client/GyrodyneModel.java).
Coordinates: bbmodel y-up px, front -z; Minecraft model space: y_model = 24 - y, x and z unchanged (like gen_wagon_cannon.py).
Mesh: vertex coords relative to the mesh origin. The rotor (group 'propeller') is separate, vertices relative to the spin axis (the group's origin)."""
import json, math, os, shutil

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SRC = os.path.join(ROOT, "tools", "art_human", "gyrodyne")
JAVA = os.path.join(ROOT, "src", "main", "java", "com", "aoe2mod", "client", "GyrodyneQuads.java")
TEX = os.path.join(ROOT, "src", "main", "resources", "assets", "aoe2", "textures", "entity", "gyrodyne.png")


def cube_quads(e):
    fx, fy, fz = e["from"]; tx, ty, tz = e["to"]
    out = []
    # (face) -> 4 corners in TL, TR, BR, BL order of the image seen from outside (vanilla model JSON convention)
    corners = {
        "north": [(tx, ty, fz), (fx, ty, fz), (fx, fy, fz), (tx, fy, fz)],
        "south": [(fx, ty, tz), (tx, ty, tz), (tx, fy, tz), (fx, fy, tz)],
        "east": [(tx, ty, tz), (tx, ty, fz), (tx, fy, fz), (tx, fy, tz)],
        "west": [(fx, ty, fz), (fx, ty, tz), (fx, fy, tz), (fx, fy, fz)],
        "up": [(fx, ty, fz), (tx, ty, fz), (tx, ty, tz), (fx, ty, tz)],
        "down": [(fx, fy, tz), (tx, fy, tz), (tx, fy, fz), (fx, fy, fz)],
    }
    for face, c in corners.items():
        fd = e["faces"].get(face)
        if not fd or fd.get("texture") is None:
            continue
        u1, v1, u2, v2 = fd["uv"]
        if u1 == u2 or v1 == v2:
            continue
        pts = [(u1, v1), (u2, v1), (u2, v2), (u1, v2)]
        xs = {round(p[0], 4) for p in c}; ys = {round(p[1], 4) for p in c}; zs = {round(p[2], 4) for p in c}
        if (len(xs) > 1) + (len(ys) > 1) + (len(zs) > 1) < 2:
            continue                                             # zero area face
        out.append([(c[i], pts[i]) for i in range(4)])
    return out


def mesh_quads(e):
    ox, oy, oz = e["origin"]
    out = []
    for fd in e["faces"].values():
        vs = fd["vertices"]
        if len(vs) < 4:
            continue
        for tri in ([vs] if len(vs) == 4 else []):
            q = []
            for vid in tri:
                x, y, z = e["vertices"][vid]
                u, v = fd["uv"][vid]
                q.append(((x + ox, y + oy, z + oz), (u, v)))
            out.append(q)
    return out


def main():
    d = json.load(open(os.path.join(SRC, "gyrodyne.bbmodel"), encoding="utf-8"))
    els = {e["uuid"]: e for e in d["elements"]}
    rotor_group = None
    def walk(ns):
        nonlocal rotor_group
        for n in ns:
            if isinstance(n, dict):
                if n["name"] == "propeller":
                    rotor_group = n
                walk(n["children"])
    walk(d["outliner"])
    assert rotor_group is not None
    rotor_ids = set(c for c in rotor_group["children"] if isinstance(c, str))
    static_q, rotor_q = [], []
    for u, e in els.items():
        qs = mesh_quads(e) if e.get("type") == "mesh" else cube_quads(e)
        (rotor_q if u in rotor_ids else static_q).extend(qs)
    px, py, pz = rotor_group["origin"]
    allv = [p for q in static_q + rotor_q for p, _ in q]
    cx = sum(v[0] for v in allv) / len(allv); cy = sum(v[1] for v in allv) / len(allv); cz = sum(v[2] for v in allv) / len(allv)

    def fmt(v):
        v = round(v, 4)
        return ("%g" % (0.0 if v == 0 else v)) + "F"

    def emit(qs, pivot):
        rows = []
        for q in qs:
            m = [((p[0] - pivot[0]), (24.0 - p[1]) - (24.0 - pivot[1]), (p[2] - pivot[2])) for p, _ in q]    # y_model = 24 - y
            a = [m[1][i] - m[0][i] for i in range(3)]; b = [m[2][i] - m[0][i] for i in range(3)]
            n = [a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]]
            ln = math.sqrt(sum(t * t for t in n)) or 1.0
            n = [t / ln for t in n]
            qc = [sum(p[0][i] for p in q) / 4 - (cx, cy, cz)[i] for i in range(3)]       # (in bbmodel space)
            ny_world = -n[1]                                                                # normalise to bbmodel space to compare directions
            dot = n[0] * qc[0] + ny_world * qc[1] + n[2] * qc[2]
            if dot < 0:
                n = [-t for t in n]
            vals = []
            for (p, uv), mm in zip(q, m):
                vals += [mm[0], mm[1], mm[2], uv[0], uv[1]]
            vals += n
            rows.append("        " + ", ".join(fmt(t) for t in vals) + ",")
        return "\n".join(rows)

    zero = (0.0, 0.0, 0.0)
    src = f'''package com.aoe2mod.client;

/** AUTO-GENERATED by tools/gen_gyrodyne.py (data: tools/art_human/gyrodyne/) - don't edit by hand.
 *  Immersive Aircraft's Gyrodyne (GPL-3.0; texture redone by stohun). Each quad = 4 vertices (x, y, z, u, v) + normal (nx, ny, nz) = 23 numbers, pixel coordinates in Minecraft model space, texture 128x128. */
final class GyrodyneQuads {{
    private GyrodyneQuads() {{}}

    static final int TEX = 128;
    /** Main rotor's pivot (model space, pixels); ROTOR vertices are relative to it. */
    static final float[] ROTOR_PIVOT = {{{fmt(px)}, {fmt(24.0 - py)}, {fmt(pz)}}};

    /** Body, frame, fins, control stick (static; vertices in original model coordinates, y_model = 24 - y). */
    static final float[] FRAME = {{
{emit(static_q, (0.0, 24.0, 0.0))}
    }};

    /** Main rotor (rotates about the Y axis through ROTOR_PIVOT). */
    static final float[] ROTOR = {{
{emit(rotor_q, (px, py, pz))}
    }};
}}
'''
    open(JAVA, "w", encoding="utf-8", newline="\n").write(src)
    shutil.copy(os.path.join(SRC, "gyrodyne_128x128.png"), TEX)
    print("ok frame quads", len(static_q), "rotor quads", len(rotor_q), "pivot", px, py, pz)


main()
