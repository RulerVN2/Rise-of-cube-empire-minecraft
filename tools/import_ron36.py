#!/usr/bin/env python3
"""v752: import the 36 RoN scale buildings (tools/art_packs/ron36/<Faction>/NN_Name.schem, Sponge v3) for Villager (Human),
Illager (Nomad), The Horde (Horde). This set is already cut / scaled to Reign of Nether proportions (see ron36/DOC_TRUOC.txt,
Kich_thuoc_36.csv), so blocks are converted as is, NO further cutting or rotating.

Use:  python3 tools/import_ron36.py         -> write data/aoe2/buildings/<slot>_<civ>.json and print the frame table
       python3 tools/import_ron36.py --dry   -> print the frame table only
Print the Java lines for Building.VARIANT_FRAMES (own frames per architecture set).

Conventions:
- Layer y=0 of the file is the template's own ground (original min y = 0, or a file raised by a dirt underlayer) -> template y=-1
  (foundation layer, built with level 0). Horde templates taken from y=1 of the pack (no floor) keep y.
- Frame = W x (highest level + 2) x L of the file. The core cell (W/2, 0, L/2) is removed (the building core goes there).
- Faction colour: coloured wool / carpet / banner / bed -> blue_* (PlayerColor recolours), purple glass -> pink glass (like import_packs.py);
  templates without faction colour blocks get 1 green wool on top.
- Minecraft 1.21+ blocks converted to 1.20.1 with import_packs.py's to_1201.
"""
import csv, json, os, sys
HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import import_packs as ip  # noqa: E402

ROOT = os.path.dirname(HERE)
SRC = os.path.join(HERE, "art_packs", "ron36")
OUT = os.path.join(ROOT, "src/main/resources/data/aoe2/buildings")
SLOTS = {
    "Human": ("human", ["town_center", "house", "lumber_camp", "mill", "barracks", "stable", "university", "siege_workshop",
                        "blacksmith", "watch_tower", "guard_tower", "keep"]),
    "Nomad": ("nomad", ["town_center", "house", "lumber_camp", "market", "barracks", "stable", "university", "siege_workshop",
                        "blacksmith", "watch_tower", "guard_tower", "keep"]),
    "Horde": ("horde", ["town_center", "house", "lumber_camp", "witch_hut", "mill", "barracks", "crypt", "swamp_nest", "stable",
                        "siege_workshop", "university", "blacksmith"]),
}
SKIP = {("human", "keep")}            # project owner: drop the Villager's Keep (keep the old template)
ALSO = {"lumber_camp": ["mining_camp"]}


def foundation_rows():
    rows = {}
    with open(os.path.join(SRC, "Kich_thuoc_36.csv"), encoding="utf-8-sig") as f:
        for r in csv.DictReader(f):
            miny = int(r["Hop_goc_XYZ_min_max_trong_pack"].split("/")[0].split(",")[1])
            rows[r["File"]] = miny == 0 or int(r["Moi_Y"]) > int(r["Goc_Y"])
    return rows


def convert(path, has_base):
    a, inv = ip.load(path)
    H, L, W = a.shape
    dy = -1 if has_base else 0
    blocks = []
    for y in range(H):
        for z in range(L):
            for x in range(W):
                st = inv[int(a[y, z, x])]
                if ip.short(st) in ip.AIR: continue
                blocks.append([x, y + dy, z, ip.team_color(st)])
    top = max(b[1] for b in blocks)
    fh = top + 2
    core = (W // 2, 0, L // 2)
    blocks = [b for b in blocks if (b[0], b[1], b[2]) != core]
    if not any("minecraft:blue_" in b[3] for b in blocks):
        t = max(blocks, key=lambda b: (b[1], -abs(b[0] - W // 2) - abs(b[2] - L // 2)))
        blocks.append([t[0], t[1] + 1, t[2], "minecraft:blue_wool"])
    pal, out = [], []
    for x, y, z, st in blocks:
        if st not in pal: pal.append(st)
        out.append([x, y, z, pal.index(st)])
    return {"size": [W, fh, L], "palette": pal, "blocks": out}


def main(argv):
    dry = "--dry" in argv
    base = foundation_rows()
    java = []
    for fam, (civ, slots) in SLOTS.items():
        files = sorted(f for f in os.listdir(os.path.join(SRC, fam)) if f.endswith(".schem"))
        assert len(files) == 12, fam
        rows = []
        for f, slot in zip(files, slots):
            if (civ, slot) in SKIP:
                print(f"{civ:6} {slot:15} <- {f:24} BỎ QUA (giữ mẫu cũ)")
                continue
            t = convert(os.path.join(SRC, fam, f), base[f"{fam}/{f}"])
            w, h, d = t["size"]
            print(f"{civ:6} {slot:15} <- {f:24} khung {w}x{h}x{d}  {len(t['blocks'])} khối  nền={'có' if base[fam + '/' + f] else 'không'}")
            for s in [slot] + ALSO.get(slot, []):
                if not dry:
                    with open(os.path.join(OUT, f"{s}_{civ}.json"), "w") as o:
                        json.dump(t, o, separators=(",", ":"))
                rows.append(f'java.util.Map.entry("{s}", new int[]{{{w}, {h}, {d}}})')
        java.append(f'        java.util.Map.entry("{civ}", java.util.Map.ofEntries(\n            ' + ",\n            ".join(rows) + "))")
    print("\n// Building.VARIANT_FRAMES\n" + ",\n".join(java))


if __name__ == "__main__":
    main(sys.argv[1:])
