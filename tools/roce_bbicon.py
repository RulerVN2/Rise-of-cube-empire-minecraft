#!/usr/bin/env python3
"""(ron-core paths) Face icon from a converted bbmodel: renders chosen bones from the front (orthographic, rest pose), crops to the visible pixels, pads to a square and
writes a 64x64 PNG (nearest-neighbour). Usage: render_bbicon.py <entity-name> <out.png> <bone,bone,...> [pad]"""
import json, math, os, sys
import numpy as np
from PIL import Image
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))

def rot(rx, ry, rz):
    rx, ry, rz = np.radians([rx, ry, rz])
    X = np.array([[1, 0, 0], [0, math.cos(rx), -math.sin(rx)], [0, math.sin(rx), math.cos(rx)]])
    Y = np.array([[math.cos(ry), 0, math.sin(ry)], [0, 1, 0], [-math.sin(ry), 0, math.cos(ry)]])
    Z = np.array([[math.cos(rz), -math.sin(rz), 0], [math.sin(rz), math.cos(rz), 0], [0, 0, 1]])
    return Z @ Y @ X

name, out, keep = sys.argv[1], sys.argv[2], set(sys.argv[3].split(","))
pad = float(sys.argv[4]) if len(sys.argv) > 4 else 0.08
d = json.load(open(os.path.join(ROOT, "src/main/resources/assets/reignofnether/models/entity/roce/%s.json" % name)))
tex = np.array(Image.open(os.path.join(ROOT, "src/main/resources/assets/reignofnether/textures/entities/roce/%s.png" % name)).convert("RGBA"))
TW, TH = d["tex"]
world = []
for b in d["bones"]:
    o = np.array(b["o"], float)
    M = np.eye(4); M[:3, 3] = o
    R = np.eye(4); R[:3, :3] = rot(*b["r"])
    T = np.eye(4); T[:3, 3] = -o
    world.append((world[b["p"]] if b["p"] >= 0 else np.eye(4)) @ M @ R @ T)
S = 24                                   # px per model unit while rendering
W = H = 1600
img = np.zeros((H, W, 4), np.uint8); zb = np.full((H, W), 1e9)
cx, cy = W / 2, H / 2
ys = [p[1] for b, M in zip(d["bones"], world) if b["n"] in keep for i in range(0, len(b["q"]), 23) for p in [M @ np.array([b["q"][i + 1], b["q"][i + 1], b["q"][i + 1], 1])]]
ymid = 0
allp = []
for b, M in zip(d["bones"], world):
    if b["n"] not in keep: continue
    q = b["q"]
    for i in range(0, len(q), 23):
        for k in range(4): allp.append((M @ np.array([q[i + k * 5], q[i + k * 5 + 1], q[i + k * 5 + 2], 1]))[:3])
allp = np.array(allp); mid = (allp.max(0) + allp.min(0)) / 2
def proj(p):                              # camera in front of the model (-z): +x is on the left of the screen
    return np.array([cx - (p[0] - mid[0]) * S, cy - (p[1] - mid[1]) * S, p[2]])
for b, M in zip(d["bones"], world):
    if b["n"] not in keep: continue
    q = b["q"]
    for i in range(0, len(q), 23):
        pts = [M @ np.array([q[i + k * 5], q[i + k * 5 + 1], q[i + k * 5 + 2], 1]) for k in range(4)]
        P = [proj(p[:3]) for p in pts]; uvs = [(q[i + k * 5 + 3], q[i + k * 5 + 4]) for k in range(4)]
        n = np.cross(pts[1][:3] - pts[0][:3], pts[2][:3] - pts[0][:3])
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
ys, xs = np.nonzero(img[:, :, 3])
x0, x1, y0, y1 = xs.min(), xs.max() + 1, ys.min(), ys.max() + 1
side = int(max(x1 - x0, y1 - y0) * (1 + pad * 2))
canvas = Image.new("RGBA", (side, side), (0, 0, 0, 0))
canvas.paste(Image.fromarray(img[y0:y1, x0:x1]), ((side - (x1 - x0)) // 2, (side - (y1 - y0)) // 2))
canvas.resize((64, 64), Image.NEAREST).save(out)
print(out, "from", name, sorted(keep))
