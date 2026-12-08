#!/usr/bin/env python3
"""Software preview of a models/entity/<name>.json (rest pose or an animation time) from the front-left-above. Usage: preview_bbentity.py <name> out.png [anim time]"""
import json, math, os, sys
import numpy as np
from PIL import Image
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))

def rot(rx, ry, rz):
    rx, ry, rz = np.radians([rx, ry, rz])
    X = np.array([[1, 0, 0], [0, math.cos(rx), -math.sin(rx)], [0, math.sin(rx), math.cos(rx)]])
    Y = np.array([[math.cos(ry), 0, math.sin(ry)], [0, 1, 0], [-math.sin(ry), 0, math.cos(ry)]])
    Z = np.array([[math.cos(rz), -math.sin(rz), 0], [math.sin(rz), math.cos(rz), 0], [0, 0, 1]])
    return Z @ Y @ X

def sample(ch, t, default):
    if not ch: return np.array(default, float)
    if t <= ch[0][0]: return np.array(ch[0][1:], float)
    for a, b in zip(ch, ch[1:]):
        if t <= b[0]:
            f = (t - a[0]) / max(1e-9, b[0] - a[0])
            return np.array(a[1:], float) * (1 - f) + np.array(b[1:], float) * f
    return np.array(ch[-1][1:], float)

d = json.load(open(os.path.join(ROOT, "src/main/resources/assets/aoe2/models/entity/%s.json" % sys.argv[1])))
tex = np.array(Image.open(os.path.join(ROOT, "src/main/resources/assets/aoe2/textures/entity/%s.png" % sys.argv[1])).convert("RGBA"))
TW, TH = d["tex"]
anim = d["anims"].get(sys.argv[3]) if len(sys.argv) > 3 else None
t = float(sys.argv[4]) if len(sys.argv) > 4 else 0
world = []
for b in d["bones"]:
    tr = (anim or {"t": {}})["t"].get(b["n"], {})
    r = np.array(b["r"], float) + sample(tr.get("rotation"), t, [0, 0, 0])
    p = sample(tr.get("position"), t, [0, 0, 0])
    s = sample(tr.get("scale"), t, [1, 1, 1])
    o = np.array(b["o"], float)
    M = np.eye(4); M[:3, 3] = o + p
    R = np.eye(4); R[:3, :3] = rot(*r) @ np.diag(s)
    T = np.eye(4); T[:3, 3] = -o
    L = M @ R @ T
    world.append((world[b["p"]] if b["p"] >= 0 else np.eye(4)) @ L)
W = H = 800
img = np.zeros((H, W, 4), np.uint8); img[:] = (30, 28, 36, 255); zb = np.full((H, W), 1e9)
az, el = math.radians(-35), math.radians(-20)
ca, sa, ce, se = math.cos(az), math.sin(az), math.cos(el), math.sin(el)
def proj(p):
    x, y, z = p[0], p[1] - 24, p[2]
    x1 = ca * x + sa * z; z1 = -sa * x + ca * z
    y2 = ce * y - se * z1; z2 = se * y + ce * z1
    return np.array([W / 2 + x1 * 7, H * 0.5 - y2 * 7, z2])
for b, M in zip(d["bones"], world):
    q = b["q"]
    for i in range(0, len(q), 23):
        pts = [M @ np.array([q[i + k * 5], q[i + k * 5 + 1], q[i + k * 5 + 2], 1]) for k in range(4)]
        P = [proj(p[:3]) for p in pts]; uvs = [(q[i + k * 5 + 3], q[i + k * 5 + 4]) for k in range(4)]
        for tri in ((0, 1, 2), (0, 2, 3)):
            a, bb, c = (P[j] for j in tri); ua, ub, uc = (np.array(uvs[j]) for j in tri)
            minx, maxx = int(max(0, min(a[0], bb[0], c[0]))), int(min(W - 1, max(a[0], bb[0], c[0])))
            miny, maxy = int(max(0, min(a[1], bb[1], c[1]))), int(min(H - 1, max(a[1], bb[1], c[1])))
            den = (bb[1] - c[1]) * (a[0] - c[0]) + (c[0] - bb[0]) * (a[1] - c[1])
            if abs(den) < 1e-9: continue
            for y in range(miny, maxy + 1):
                for x in range(minx, maxx + 1):
                    w1 = ((bb[1] - c[1]) * (x - c[0]) + (c[0] - bb[0]) * (y - c[1])) / den
                    w2 = ((c[1] - a[1]) * (x - c[0]) + (a[0] - c[0]) * (y - c[1])) / den
                    w3 = 1 - w1 - w2
                    if min(w1, w2, w3) < -1e-6: continue
                    z = w1 * a[2] + w2 * bb[2] + w3 * c[2]
                    if z >= zb[y, x]: continue
                    uv = w1 * ua + w2 * ub + w3 * uc
                    px = tex[min(TH - 1, max(0, int(uv[1]))), min(TW - 1, max(0, int(uv[0])))]
                    if px[3] < 128: continue
                    zb[y, x] = z; img[y, x] = px
Image.fromarray(img).save(sys.argv[2])
