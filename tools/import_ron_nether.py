#!/usr/bin/env python3
"""v763: convert 4 Reign of Nether (GPL-3.0, SoLegendary) structures into the mod's Nether building templates:
fortress, hoglin_stables -> hoglin_stable, portal_basic, portal_military.

Use:  python3 tools/import_ron_nether.py <folder with fortress.nbt, hoglin_stables.nbt, portal_basic.nbt, portal_military.nbt> [--dry]
(The .nbt files are in the RoN repo, src/main/resources/data/reignofnether/structures/.)

- Blocks keep their states (RoN is already 1.20.1). RoN's y=0 layer is the building floor, so no extra y=-1 foundation layer.
- The core cell (w/2, 0, d/2) is removed so the mod places the core block.
- Portal: the mod's 8x7x7 frame is kept (Portal conversion shares the frame), so RoN's 8x6x5 portal is centred in it (+1 in z);
  empty cells inside the obsidian frame are filled with 6 purple glass (BuildingTemplate turns purple glass into glowing portals like the old ones).
"""
import json, os, sys
import nbtlib

OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources", "data", "aoe2", "buildings")
JOBS = [  # (RoN file, mod name, fixed frame or None)
    ("fortress", "fortress", None),
    ("hoglin_stables", "hoglin_stable", None),
    ("portal_basic", "portal_basic", (8, 7, 7)),
    ("portal_military", "portal_military", (8, 7, 7)),
]
SKIP = {"minecraft:air", "minecraft:structure_void", "minecraft:cave_air", "minecraft:void_air"}


def state(p):
    props = p.get("Properties")
    s = str(p["Name"])
    if props:
        s += "[" + ",".join(f"{k}={str(v)}" for k, v in sorted(props.items())) + "]"
    return s


def convert(path, fixed):
    f = nbtlib.load(path, gzipped=True)
    W, H, L = [int(x) for x in f["size"]]
    pal = [state(p) for p in f["palette"]]
    blocks = []
    for b in f["blocks"]:
        st = pal[int(b["state"])]
        if st.split("[")[0] in SKIP: continue
        blocks.append([int(b["pos"][0]), int(b["pos"][1]), int(b["pos"][2]), st])
    if fixed:
        FW, FH, FL = fixed
        ox, oz = (FW - W) // 2, (FL - L) // 2
        blocks = [[x + ox, y, z + oz, s] for x, y, z, s in blocks]
        W, L = FW, FL
        # fill the gap inside the obsidian frame with purple glass (glowing portal)
        occ = {(x, y, z) for x, y, z, _ in blocks}
        zs = {z for x, y, z, s in blocks if "obsidian" in s and y >= 2}
        assert len(zs) == 1, zs
        zc = zs.pop()
        xs = sorted({x for x, y, z, s in blocks if "obsidian" in s and y >= 2 and z == zc})
        for x in range(xs[0] + 1, xs[-1]):
            for y in range(2, 5):
                if (x, y, zc) not in occ:
                    blocks.append([x, y, zc, "minecraft:purple_stained_glass"])
        fh = FH
    else:
        fh = max(b[1] for b in blocks) + 2
    core = (W // 2, 0, L // 2)
    blocks = [b for b in blocks if (b[0], b[1], b[2]) != core]
    p, out = [], []
    for x, y, z, s in blocks:
        if s not in p: p.append(s)
        out.append([x, y, z, p.index(s)])
    return {"size": [W, fh, L], "palette": p, "blocks": out}


def main(argv):
    src = next(a for a in argv if not a.startswith("--"))
    for ron, name, fixed in JOBS:
        t = convert(os.path.join(src, ron + ".nbt"), fixed)
        w, h, d = t["size"]
        print(f"{ron:16} -> {name:15} khung {w}x{h}x{d}  {len(t['blocks'])} khối  {len(t['palette'])} loại")
        if "--dry" not in argv:
            with open(os.path.join(OUT, name + ".json"), "w") as o:
                json.dump(t, o, separators=(",", ":"))
        print(f'            Building.{name.upper()} -> {w}, {h}, {d}')


if __name__ == "__main__":
    main(sys.argv[1:])
