#!/usr/bin/env python3
"""Bake the fan-made "[Tribute] RoN Arabia" world (scan.py -> cols.pkl) into src/main/resources/data/aoe2/maps/ron_arabia.bin.
Coordinates are re-centred on 0 (old x/z - 7). Format (gzip, big endian): "RON1", S (303), then S*S ground records (row-major z then x:
byte y-70, byte surface 0 sand/1 grass/2 dirt), then int N objects: short x, short z, short y, byte type, byte aux.
types: 0 spruce log, 1 spruce leaves (aux = vanilla DISTANCE), 2 gold deposit, 3 stone deposit, 4 pumpkin, 5 short grass, 6 start marker (aux = slot)."""
import pickle, gzip, struct, os, sys
import numpy as np
from scipy import ndimage
HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(HERE, "..", "..", "src", "main", "resources", "data", "aoe2", "maps", "ron_arabia.bin")
names, cols = pickle.load(open(sys.argv[1] if len(sys.argv) > 1 else "cols.pkl", "rb"))
inv = {v: k.split(":")[1] for k, v in names.items()}
SH = 7; S = 303; H = 151
GROUND = {"sand": 0, "grass_block": 1, "dirt": 2}
ground = {}; objs = []
col = {}
for (x, z), v in cols.items():
    col[(x - SH, z - SH)] = sorted((y, inv[i]) for y, i in v if y > 0)
logs = set(); leaves = {}
for (x, z), v in col.items():
    gy, gb = 71, 2
    # contiguous ground run from y=70
    run = {y: b for y, b in v if b in GROUND}
    top = 70
    while top + 1 in run: top += 1
    gy, gb = top, run.get(top, "sand")
    feat = [(y, b) for y, b in v if b not in GROUND]
    if any(b in ("gold_ore", "iron_ore", "red_wool", "blue_wool", "purple_wool", "cyan_wool") for y, b in feat):
        gy, gb = 72, "sand"
    ground[(x, z)] = (gy, GROUND[gb])
    for y, b in feat:
        if b == "spruce_log": logs.add((x, y, z))
        elif b == "spruce_leaves": leaves[(x, y, z)] = 7
        elif b == "pumpkin": objs.append((x, z, y, 4, 0))
        elif b == "tall_grass": objs.append((x, z, y, 5, 0))
# leaf distance (vanilla: logs 0, each step through leaves +1)
from collections import deque
q = deque((p, 0) for p in logs); dist = {p: 0 for p in logs}
while q:
    (x, y, z), d = q.popleft()
    if d >= 6: continue
    for dx, dy, dz in ((1,0,0),(-1,0,0),(0,1,0),(0,-1,0),(0,0,1),(0,0,-1)):
        n = (x+dx, y+dy, z+dz)
        if n in leaves and n not in dist:
            dist[n] = d + 1; q.append((n, d + 1))
for p in logs: objs.append((p[0], p[2], p[1], 0, 0))
for p in leaves:
    d = dist.get(p)
    if d is None: continue
    objs.append((p[0], p[2], p[1], 1, d))
def comps(nm):
    m = np.zeros((S, S), int)
    for (x, z), v in col.items():
        if any(b == nm for y, b in v): m[z + H, x + H] = 1
    lab, n = ndimage.label(m, structure=np.ones((3, 3)))
    return [(float(np.where(lab == k)[1].mean()) - H, float(np.where(lab == k)[0].mean()) - H) for k in range(1, n + 1)]
SHAPE7 = [(0,0),(1,0),(2,0),(0,1),(1,1),(0,2),(2,2)]; SHAPE5 = [(0,0),(1,0),(0,1),(2,1),(1,2)]
for kind, nm, shape in ((2, "gold_ore", SHAPE7), (3, "iron_ore", SHAPE5)):
    for cx, cz in comps(nm):
        x0, z0 = int(round(cx)) - 1, int(round(cz)) - 1
        for dx, dz in shape:
            objs.append((x0 + dx, z0 + dz, 73, kind, 0))
starts = []
for slot, nm in enumerate(("blue_wool", "red_wool", "purple_wool", "cyan_wool")):
    (cx, cz), = comps(nm)
    objs.append((int(round(cx)), int(round(cz)), 72, 6, slot))
    starts.append((int(round(cx)), int(round(cz))))
# rim (outside playable area) was 70: raise to 72, then smooth so adjacent columns differ by <= 1 (units step up only 1 block)
for k, (gy, gb) in list(ground.items()):
    if gy < 72: ground[k] = (72, 0)
for _ in range(8):
    changed = False
    for (x, z), (gy, gb) in list(ground.items()):
        m = max([ground.get((x + dx, z + dz), (0, 0))[0] for dx, dz in ((1,0),(-1,0),(0,1),(0,-1))])
        if m - 1 > gy:
            ground[(x, z)] = (m - 1, gb); changed = True
    if not changed: break
print("starts", starts, "objs", len(objs))
os.makedirs(os.path.dirname(OUT), exist_ok=True)
with gzip.open(OUT, "wb") as f:
    f.write(b"RON1"); f.write(struct.pack(">i", S))
    for z in range(-H, H + 1):
        for x in range(-H, H + 1):
            gy, gb = ground.get((x, z), (72, 0))
            f.write(struct.pack(">bb", gy - 70, gb))
    f.write(struct.pack(">i", len(objs)))
    for x, z, y, t, a in objs: f.write(struct.pack(">hhhbb", x, z, y, t, a))
print(os.path.getsize(OUT), "bytes")
