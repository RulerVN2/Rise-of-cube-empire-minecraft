#!/usr/bin/env python3
"""Convert a Blockbench free-format .bbmodel (cubes, optional single-axis rotations) into a Minecraft item model + textures.

Used for the Rocket Soldier (rocket_soldier) weapon: 'Aureon II' (supplied by the project owner), see CREDITS.md.
A rotated cube keeps only its -45..45 degree part (steps of 22.5) as the Minecraft element rotation; the multiple-of-90 part is baked into the
cube's from/to and into the faces (each face moves to the face it lands on, with the matching UV rotation).
usage: import_bbmodel_item.py <in.bbmodel> <model_name> [scale] [cx cy cz target centre] [credit text]
"""
import base64, itertools, json, math, sys, os

FACES = ("north", "south", "east", "west", "up", "down")
NORMAL = {"north": (0, 0, -1), "south": (0, 0, 1), "east": (1, 0, 0), "west": (-1, 0, 0), "up": (0, 1, 0), "down": (0, -1, 0)}
U_DIR = {"north": (-1, 0, 0), "south": (1, 0, 0), "east": (0, 0, -1), "west": (0, 0, 1), "up": (1, 0, 0), "down": (1, 0, 0)}


def rot_axis(ax, deg):
    c, s = round(math.cos(math.radians(deg))), round(math.sin(math.radians(deg)))
    if ax == 0: return [[1, 0, 0], [0, c, -s], [0, s, c]]
    if ax == 1: return [[c, 0, s], [0, 1, 0], [-s, 0, c]]
    return [[c, -s, 0], [s, c, 0], [0, 0, 1]]


def apply(R, v): return tuple(sum(R[i][j] * v[j] for j in range(3)) for i in range(3))


def cross(a, b): return (a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0])


def face_map(R):
    """{source face: (target face, uv rotation)} for a cube turned by R (a multiple of 90 degrees)."""
    out = {}
    for sf in FACES:
        n = apply(R, NORMAL[sf]); tf = next(f for f in FACES if NORMAL[f] == n)
        want = apply(R, U_DIR[sf]); nt = NORMAL[tf]; u = U_DIR[tf]
        for r in (0, 90, 180, 270):          # texture turned clockwise by r seen from outside = u turned by -r about the outward normal
            Rn = rot_about(nt, -r)
            if apply(Rn, u) == want:
                out[sf] = (tf, r); break
        else:
            raise AssertionError("no uv rotation for " + sf)
    return out


def rot_about(n, deg):
    ax = next(a for a in range(3) if n[a] != 0)
    return rot_axis(ax, deg * n[ax])


src, name = sys.argv[1], sys.argv[2]
CREDIT = sys.argv[7] if len(sys.argv) > 7 else "converted for this mod, see CREDITS.md"
scale = float(sys.argv[3]) if len(sys.argv) > 3 else 1.0
target = [float(v) for v in sys.argv[4:7]] if len(sys.argv) >= 7 else [12.0, 11.0, 8.0]
root = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src/main/resources/assets/aoe2")
bb = json.load(open(src))
texs = {}
for i, t in enumerate(bb["textures"]):
    data = base64.b64decode(t["source"].split(",", 1)[1])
    fn = f"{name}_{i}"
    open(os.path.join(root, "textures/item", fn + ".png"), "wb").write(data)
    texs[str(t["id"])] = (fn, t.get("uv_width", t["width"]) or t["width"], t.get("uv_height", t["height"]) or t["height"])
els = bb["elements"]
els = [e for e in els if e.get("type", "cube") == "cube"]
lo = [min(e["from"][a] for e in els) for a in range(3)]
hi = [max(e["to"][a] for e in els) for a in range(3)]
ctr = [(lo[a] + hi[a]) / 2 for a in range(3)]
def mv(p): return [round((p[a] - ctr[a]) * scale + target[a], 3) for a in range(3)]
out = []
for e in els:
    rotv = e.get("rotation") or [0, 0, 0]
    axes = [a for a in range(3) if abs(rotv[a]) > 1e-6]
    assert len(axes) <= 1, "rotation on several axes not supported"
    frm, to, mc_rot, fmap = e["from"], e["to"], None, {f: (f, 0) for f in FACES}
    if axes:
        ax = axes[0]
        ang = (rotv[ax] + 180.0) % 360.0 - 180.0
        k = round(ang / 90.0); rem = ang - 90.0 * k
        assert min(abs(rem - r) for r in (-45, -22.5, 0, 22.5, 45)) < 1e-6, "angle %s not usable" % rotv[ax]
        org = e.get("origin", [(frm[a] + to[a]) / 2 for a in range(3)])
        if k % 4:
            R = rot_axis(ax, 90.0 * (k % 4))
            pts = [[org[i] + apply(R, [q[j] - org[j] for j in range(3)])[i] for i in range(3)] for q in itertools.product(*zip(frm, to))]
            frm = [min(p[a] for p in pts) for a in range(3)]; to = [max(p[a] for p in pts) for a in range(3)]
            fmap = face_map(R)
        if abs(rem) > 1e-6:
            mc_rot = {"angle": rem, "axis": "xyz"[ax], "origin": mv(org)}
    faces = {}
    for side, f in e["faces"].items():
        fn, uw, uh = texs[str(f["texture"])]
        u = f["uv"]
        tf, r = fmap[side]
        faces[tf] = {"uv": [u[0] * 16 / uw, u[1] * 16 / uh, u[2] * 16 / uw, u[3] * 16 / uh], "texture": "#t" + str(f["texture"])}
        if r: faces[tf]["rotation"] = r
    el = {"from": mv(frm), "to": mv(to), "faces": faces}
    if mc_rot: el["rotation"] = mc_rot
    out.append(el)
disp = lambda r, t, s: {"rotation": r, "translation": t, "scale": [s] * 3}
model = {
    "credit": CREDIT,
    "textures": {("t" + k): "aoe2:item/" + v[0] for k, v in texs.items()},
    "elements": out,
    "display": {
        "gui": disp([0, 0, 45], [-0.18, -2.65, 0], 0.5), "fixed": disp([0, 0, 45], [-0.18, -2.65, 0], 0.5),
        "ground": disp([0, 0, 0], [0, 2, 0], 0.35),
        "thirdperson_righthand": disp([0, 90, 0], [0, 0, 0], 0.55), "thirdperson_lefthand": disp([0, 90, 0], [0, 0, 0], 0.55),
        "firstperson_righthand": disp([0, 90, 0], [0, 0, 0], 0.495), "firstperson_lefthand": disp([0, 90, 0], [0, 0, 0], 0.495)}}
model["textures"]["particle"] = model["textures"]["t0"]
json.dump(model, open(os.path.join(root, "models/item", name + ".json"), "w"), indent=1)
print("elements", len(out), "textures", len(texs), "bounds", [mv(lo), mv(hi)])
