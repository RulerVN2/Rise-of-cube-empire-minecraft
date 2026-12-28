#!/usr/bin/env python3
"""v549: import the Concept Revamp pack (.schem Sponge v2) -> data/aoe2/buildings/<slot>_<civ>.json.
Use: python3 tools/import_schem.py <Faction_Concept_Revamp folder>
- Offset y=-1: the schem's first layer is the template's y=-1 foundation layer.
- Templates smaller than the Building frame are centred in it (core cell (W/2,0,D/2) stays centred); the block at the core cell (y0) is removed, blocks above kept.
- Human Barracks keeps v547 (tools/gen_barracks_human.py), not overwritten."""
import gzip, json, os, re, struct, sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "src/main/resources/data/aoe2/buildings")

SLOTS = {
    "Human": {"academy": "university", "farm_house": "house", "governor_center": "mill", "guard_tower": "guard_tower", "keep": "keep",
              "stable": "stable", "storage_pit": "lumber_camp", "town_center": "town_center", "great_hall": "town_center", "war_workshop": "siege_workshop",
              "watch_tower": "watch_tower", "blacksmith": "blacksmith", "barracks": "barracks"},
    "Nomad": {"beast_pen": "stable", "forge_tent": "blacksmith", "great_tent": "town_center", "outpost_1": "watch_tower",
              "outpost_2": "guard_tower", "outpost_3": "keep", "shaman_hut": "university", "siege_camp": "siege_workshop",
              "storage_pit": "lumber_camp", "tent": "house", "war_camp": "barracks"},
    "Horde": {"blight_forge": "siege_workshop", "bone_house": "house", "bone_pit": "barracks", "brew_station": "mill", "crypt": "crypt",
              "graveyard": "blacksmith", "hollow_hall": "town_center", "ritual_circle": "university", "rot_depot": "lumber_camp", "storage_pit": "lumber_camp",
              "spider_den": "stable", "swamp_nest": "swamp_nest", "witch_hut": "witch_hut",
              "watch_tower": "watch_tower", "guard_tower": "guard_tower", "keep": "keep"},
}


def read_nbt(b):
    p = [0]
    def rd(f):
        v = struct.unpack_from(f, b, p[0]); p[0] += struct.calcsize(f); return v[0]
    def s():
        n = rd(">H"); r = b[p[0]:p[0] + n].decode(); p[0] += n; return r
    def pay(t):
        if t == 1: return rd(">b")
        if t == 2: return rd(">h")
        if t == 3: return rd(">i")
        if t == 4: return rd(">q")
        if t == 5: return rd(">f")
        if t == 6: return rd(">d")
        if t == 7:
            n = rd(">i"); v = b[p[0]:p[0] + n]; p[0] += n; return v
        if t == 8: return s()
        if t == 9:
            tt = rd(">b"); n = rd(">i"); return [pay(tt) for _ in range(n)]
        if t == 10:
            d = {}
            while True:
                tt = rd(">b")
                if tt == 0: return d
                k = s(); d[k] = pay(tt)
        if t == 11:
            n = rd(">i"); v = list(struct.unpack_from(">%di" % n, b, p[0])); p[0] += 4 * n; return v
        if t == 12:
            n = rd(">i"); v = list(struct.unpack_from(">%dq" % n, b, p[0])); p[0] += 8 * n; return v
        raise ValueError(t)
    t = rd(">b"); s(); return pay(t)


def load(path):
    d = read_nbt(gzip.open(path).read()); d = d.get("Schematic", d)
    W, H, L = d["Width"], d["Height"], d["Length"]
    if "Blocks" in d:                                  # Sponge v3 (Kodari): Blocks.Palette / Blocks.Data, the first layer is the foundation
        pal = {v: k for k, v in d["Blocks"]["Palette"].items()}; data = d["Blocks"]["Data"]
    else:
        pal = {v: k for k, v in d["Palette"].items()}; data = d["BlockData"]
    i, vals = 0, []
    while i < len(data):
        v = sh = 0
        while True:
            b = data[i]; i += 1; v |= (b & 0x7F) << sh; sh += 7
            if not b & 0x80: break
        vals.append(v)
    assert len(vals) == W * H * L, (path, len(vals), W * H * L)
    blocks = []
    for idx, v in enumerate(vals):
        name = pal[v]
        if name.split("[")[0] in ("minecraft:air", "minecraft:cave_air", "minecraft:void_air"): continue
        x = idx % W; z = (idx // W) % L; y = idx // (W * L)
        blocks.append((x, y - 1, z, name))
    return W, H, L, blocks


def building_dims():
    src = open(os.path.join(ROOT, "src/main/java/com/aoe2mod/building/Building.java"), encoding="utf-8").read()
    return {m.group(1): tuple(map(int, m.groups()[1:4])) for m in re.finditer(r'\w+\("(\w+)", (\d+), (\d+), (\d+),', src)}


def convert(path, slot, dims):
    W, H, L, blocks = load(path)
    bw, bh, bd = dims[slot]
    dh = H - 1
    assert W <= bw and L <= bd and dh <= bh, (path, slot, (W, dh, L), dims[slot])
    ox, oz = (bw - W) // 2, (bd - L) // 2
    assert (bw - W) % 2 == 0 and (bd - L) % 2 == 0, (path, "lệch tâm")
    pal, out = [], []
    for x, y, z, n in blocks:
        if n not in pal: pal.append(n)
        out.append([x + ox, y, z + oz, pal.index(n)])
    core = (bw // 2, 0, bd // 2)
    out = [b for b in out if tuple(b[:3]) != core]          # v564: the core cell (one y0 cell) will be replaced by the core block; the template's block there is removed, free to build above
    assert any(n.startswith("minecraft:blue_") for n in pal), (path, "thiếu blue_wool")
    return {"size": [bw, bh, bd], "palette": pal, "blocks": out}


def main(src, only=None):
    """only = faction name (e.g. "Nomad"): a flat folder with that faction's <name>.schem; bad files skipped with an error."""
    dims = building_dims()
    for fac, m in SLOTS.items():
        if only and fac != only: continue
        civ = fac.lower()
        for name, slot in m.items():
            p = os.path.join(src, name + ".schem") if only else os.path.join(src, fac, name + ".schem")
            if only and not os.path.exists(p): print("THIEU", fac, name); continue
            try:
                j = convert(p, slot, dims)
            except AssertionError as e:
                if not only: raise
                print("BO QUA", fac, name, e); continue
            targets = [slot]
            if slot == "lumber_camp": targets.append("mining_camp")      # Mining Camp merged into Storage Pit: same type
            for t in targets:
                with open(os.path.join(OUT, f"{t}_{civ}.json"), "w", encoding="utf-8") as f:
                    json.dump(j, f); f.write("\n")
            print("ok", fac, name, "->", slot, j["size"], len(j["blocks"]))


if __name__ == "__main__":
    main(sys.argv[1], sys.argv[2] if len(sys.argv) > 2 else None)
