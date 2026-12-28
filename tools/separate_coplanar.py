#!/usr/bin/env python3
"""Moves faces that lie in the same plane a hair apart, so they do not flicker (z-fighting). Shapes, UVs and textures are not changed.

Works on the converted models (assets/reignofnether/models/entity/roce/*.json) and on the 3D weapon models listed in ITEMS.
Run it after tools/gen_bbmodel_entity.py. Running it twice changes nothing the second time.
Usage: separate_coplanar.py [--check] [name ...]      --check only reports and exits with 1 if faces still share a plane

The RTS camera has a depth range of 6000 blocks, so one depth step is 6000 / 2^24 = 0.00036 blocks. Faces are kept 0.002 blocks apart, measured at the
size the unit is drawn. Of two overlapping faces the higher one stays on top; when they are level, the smaller one (the detail) goes on top."""
import json, math, os, re, sys
import numpy as np

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ASSETS = os.path.join(ROOT, "src/main/resources/assets/reignofnether/models")
EVENTS = os.path.join(ROOT, "src/main/java/com/solegendary/reignofnether/ClientModEvents.java")
ITEMS = ["fjord_nordic_javelin", "fjord_nordic_sword", "fjord_raider_spear"]
GAP = 0.002 * 16            # model units at scale 1
BORES = {("villager_cannon", "barrel")}      # hollow barrels: on the inside the long dark wall goes on top, not the short bands around it
FX = re.compile(r"(miasma|venom|strike|skid|reel|steam|smoke|flash|spark|puff|drip|fly|sky|impact|slash|dust|ember)(_|$)")   # effect cubes: they fly about, nothing to keep apart


def rot(r):
    x, y, z = np.radians(r); c, s = math.cos, math.sin
    X = np.array([[1, 0, 0], [0, c(x), -s(x)], [0, s(x), c(x)]])
    Y = np.array([[c(y), 0, s(y)], [0, 1, 0], [-s(y), 0, c(y)]])
    Z = np.array([[c(z), -s(z), 0], [s(z), c(z), 0], [0, 0, 1]])
    return Z @ Y @ X


def overlap(a, b, n):
    """True if two rectangles in (nearly) the same plane share more than an edge (separating axis test in the plane)."""
    for q in (a, b):
        for k in (0, 1):
            ax = q[k + 1] - q[k]; l = np.linalg.norm(ax)
            if l < 1e-6: return False
            p, r = a @ ax / l, b @ ax / l
            if min(p.max(), r.max()) - max(p.min(), r.min()) < 0.02: return False
    return True


def solve(quads, gap, bore=False):
    """Repeats solve_once until no two faces share a plane (moving one face can bring it next to another)."""
    total, first = np.zeros(len(quads)), None
    for _ in range(15):
        s, ab = solve_once([(p + n * t, n) for (p, n), t in zip(quads, total)], gap, bore)
        if first is None: first = ab
        if not ab: break
        total += s
    return total, first


def solve_once(quads, gap, bore):
    """quads: list of (4x3 points, unit normal). Returns the outward shift of every quad."""
    P = np.array([q[0] for q in quads]); N = np.array([q[1] for q in quads])
    area = np.linalg.norm(np.cross(P[:, 1] - P[:, 0], P[:, 2] - P[:, 1]), axis=1)
    C = P.mean(1)
    if bore: area[((C.mean(0) - C) * N).sum(1) > 0.5] *= -1            # faces that look at the axis: larger one on top
    rad = np.linalg.norm(P - C[:, None], axis=2).max(1)
    above = []                                          # (lower, upper, height of upper over lower)
    for i in range(len(P)):
        j = np.arange(i + 1, len(P))
        dz = (C[j] - C[i]) @ N[i]
        j = j[(N[j] @ N[i] > 0.9999) & (np.abs(dz) < gap * 0.9) & (np.linalg.norm(C[j] - C[i], axis=1) < rad[i] + rad[j])]
        for k in j:
            if not overlap(P[i], P[k], N[i]): continue
            d = float((C[k] - C[i]) @ N[i])
            up = d > 0 if abs(d) > 0.004 else area[k] <= area[i] + 1e-6
            above.append((i, int(k), d) if up else (int(k), i, -d))
    shift = np.zeros(len(P))
    for _ in range(12):
        moved = False
        for lo, hi, d in above:
            need = shift[lo] + gap - d
            if shift[hi] < need - 1e-6: shift[hi] = need; moved = True
        if not moved: break
    return shift, above


def entity(name, scale, check):
    path = os.path.join(ASSETS, "entity/roce", name + ".json"); d = json.load(open(path)); gap = GAP / scale
    clips = d["anims"]; clip = next((c for c in ("idle", "loaded_idle", "aim") if c in clips), None); tr = clips[clip]["t"] if clip else {}
    world, items = [], []                               # items: (bone, offset in q, points in the bone, normal in the bone)
    for bi, b in enumerate(d["bones"]):
        first = lambda ch, z: np.array(tr.get(b["n"], {}).get(ch, [[0] + z])[0][1:4], float)
        o = np.array(b["o"], float); M = np.eye(4)
        M[:3, :3] = rot(first("rotation", [0, 0, 0]) + np.array(b["r"], float)) @ np.diag(first("scale", [1, 1, 1]))
        M[:3, 3] = o + first("position", [0, 0, 0]) - M[:3, :3] @ o
        world.append((world[b["p"]] if b["p"] >= 0 else np.eye(4)) @ M)
        for k in range(0, len(b["q"]), 23):
            r = np.array(b["q"][k:k + 23], float); items.append((bi, k, r[:20].reshape(4, 5)[:, :3], r[20:] / np.linalg.norm(r[20:])))
    shift = np.zeros(len(items)); pairs = 0
    for bi in range(len(d["bones"])):                   # inside a bone: always in the same place relative to each other
        idx = [i for i, t in enumerate(items) if t[0] == bi]
        if len(idx) > 1:
            s, ab = solve([items[i][2:] for i in idx], gap, (name, d["bones"][bi]["n"]) in BORES); shift[idx] = s; pairs += len(ab)
    vis = [i for i, t in enumerate(items) if not FX.match(d["bones"][t[0]]["n"]) and abs(np.linalg.det(world[t[0]][:3, :3]) - 1) < 0.01]
    quads = []
    for i in vis:                                       # between bones: only in the standing pose
        bi, _, p, n = items[i]; R = world[bi][:3, :3]; quads.append(((p + n * shift[i]) @ R.T + world[bi][:3, 3], R @ n))
    s, ab = solve(quads, gap); shift[vis] += s; pairs += len(ab)
    if pairs and not check:
        for i, (bi, k, p, n) in enumerate(items):
            if shift[i] == 0: continue
            q = d["bones"][bi]["q"]; p = p + n * shift[i]
            for c in range(4):
                for a in range(3):
                    if abs(n[a]) > 1e-6: q[k + c * 5 + a] = round(float(p[c, a]), 3)
        json.dump(d, open(path, "w"), separators=(",", ":"))
    return pairs, int((shift > 0).sum()), float(shift.max()) * scale / 16


def item(name, check):
    path = os.path.join(ASSETS, "item", name + ".json"); src = open(path, encoding="utf-8").read(); d = json.loads(src)
    face = {"west": (0, -1), "east": (0, 1), "down": (1, -1), "up": (1, 1), "north": (2, -1), "south": (2, 1)}
    groups = {}
    for i, e in enumerate(d["elements"]):
        groups.setdefault(json.dumps(e.get("rotation"), sort_keys=True), []).append(i)
    pairs = moved = 0; top = 0.0
    for ids in groups.values():
        keys, quads = [], []
        for i in ids:
            f, t = np.array(d["elements"][i]["from"], float), np.array(d["elements"][i]["to"], float)
            for s in d["elements"][i]["faces"]:
                a, sg = face[s]; u, v = [x for x in range(3) if x != a]; P = np.zeros((4, 3)); P[:, a] = t[a] if sg > 0 else f[a]
                P[:, u] = [f[u], t[u], t[u], f[u]]; P[:, v] = [f[v], f[v], t[v], t[v]]; n = np.zeros(3); n[a] = sg
                keys.append((i, a, sg)); quads.append((P, n))
        s, ab = solve(quads, GAP); pairs += len(ab); moved += int((s > 0).sum()); top = max(top, float(s.max()) / 16)
        for (i, a, sg), x in zip(keys, s):
            if x > 0: e = d["elements"][i]; k = "to" if sg > 0 else "from"; e[k][a] = round(e[k][a] + sg * float(x), 3)
    if pairs and not check:
        ind = re.match(r"\{\n( +|\t)", src)
        json.dump(d, open(path, "w", encoding="utf-8"), **({"indent": ind.group(1)} if ind else {"separators": (",", ":")}))
    return pairs, moved, top


def main():
    check = "--check" in sys.argv; only = [a for a in sys.argv[1:] if not a.startswith("--")]; java = open(EVENTS, encoding="utf-8").read(); bad = 0
    for f in sorted(os.listdir(os.path.join(ASSETS, "entity/roce"))) + [i + ".json" for i in ITEMS]:
        n = f[:-5]
        if only and n not in only: continue
        if n in ITEMS:
            r = item(n, check)
            for _ in range(10):                         # moving a side of a box also stretches its neighbours, so look again
                if check or not item(n, False)[0]: break
        else:
            m = re.search(r'RoceBbModel<>\("%s".*?, ([0-9.]+)F, [0-9.]+F, (?:true|false)' % n, java); r = entity(n, float(m.group(1)) if m else 1.0, check)
        bad += r[0]; print("%-24s overlapping pairs %4d  faces moved %4d  furthest %.4f blocks" % ((n,) + r))
    sys.exit(1 if check and bad else 0)


if __name__ == "__main__":
    main()
