#!/usr/bin/env python3
"""(Old, replaced by tools/import_ron36.py since v752: rerunning overwrites the v752 templates.)
v750: import 3 building packs (tools/art_packs/Pack1-3.schem, Sponge v3 / WorldEdit) for Illager, The Horde, Villager.

Use:  python3 tools/import_packs.py            -> print the plan (frames, trimmed parts) then write data/aoe2/buildings/<slot>_<civ>.json
       python3 tools/import_packs.py --dry      -> print the plan only
       python3 tools/import_packs.py --preview d -> also write previews d/<slot>_<civ>.png

How it works:
- Each pack is many buildings on a white / grey concrete floor (y=0). Split by columns with blocks (dropping dirt / grass, y=0), each big cluster
  is one building; small clusters (lamps, posts, barrels) nearby (<= 3 cells) merge in.
- "Body" = columns with blocks from height 3 up. Low decoration at the edges is trimmed until it fits the frame, never the body.
- (v751) Horde templates were then cut tight with tools/horde_frames.py, own frames in Building.HORDE_FRAMES.
- Frame: widened just enough to keep the decoration, at most +4 per side over the old frame (House +2 as many are built).
  Buildings whose body still exceeds the limit are NOT imported (old template kept).
- May rotate 90 degrees (facing / axis / north..west / rotation rotate along).
- Faction colour: coloured wool / carpet / banner / bed (except white, black, brown, grey) -> blue_* (PlayerColor turns blue_* into player colour);
  buildings without any get 1 blue_wool on the tallest column.
- purple_stained_glass -> magenta_stained_glass (BuildingTemplate turns purple glass in templates into the Nether gate).
- Layer y=0 under kept columns (dirt, grass) becomes the template's foundation layer y=-1. The core cell (W/2, 0, D/2) is removed like import_schem.py.
Needs numpy + scipy (dev machine only, the JSON result is committed)."""
import gzip, json, os, re, sys
import numpy as np
from scipy import ndimage

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
from import_litematic import nbt  # noqa: E402

ROOT = os.path.dirname(HERE)
OUT = os.path.join(ROOT, "src/main/resources/data/aoe2/buildings")
JAVA = os.path.join(ROOT, "src/main/java/com/aoe2mod/building/Building.java")
PACKS = os.path.join(HERE, "art_packs")

# building order in the pack (sorted by row z/8 then x) -> mod building slot; names per the concept art
MAP = {
    "horde": ("Pack2", {9: ("town_center", "Hollow Hall"), 7: ("house", "Bone House"), 4: ("lumber_camp", "Rot Depot"),
                        11: ("mill", "Brew Station"), 8: ("barracks", "Bone Pit"), 5: ("crypt", "Crypt"), 2: ("swamp_nest", "Swamp Nest"),
                        1: ("witch_hut", "Witch Hut"), 12: ("stable", "Spider Den"), 10: ("siege_workshop", "Blight Forge"),
                        6: ("university", "Ritual Circle"), 3: ("blacksmith", "Graveyard")}),
    "nomad": ("Pack1", {10: ("town_center", "Great Tent"), 5: ("house", "Tent"), 2: ("lumber_camp", "Storage Pit"),
                        1: ("market", "Loot Market"), 11: ("barracks", "War Camp"), 8: ("stable", "Beast Pen"), 6: ("university", "Shaman Hut"),
                        3: ("siege_workshop", "Siege Camp"), 12: ("blacksmith", "Forge Tent"), 9: ("watch_tower", "Outpost I"),
                        7: ("guard_tower", "Outpost II"), 4: ("keep", "Outpost III")}),
    "human": ("Pack3", {6: ("town_center", "Town Center"), 5: ("house", "Farm House"), 9: ("lumber_camp", "Storage Pit"),
                        12: ("mill", "Governor Center"), 8: ("barracks", "Barrack"), 7: ("stable", "Stable"), 10: ("university", "Academy"),
                        11: ("siege_workshop", "War Workshop"), 4: ("blacksmith", "Blacksmith"), 2: ("watch_tower", "Watch Tower"),
                        3: ("guard_tower", "Guard Tower"), 1: ("keep", "Keep")}),
}
ALSO = {"lumber_camp": ["mining_camp"]}          # Mining Camp shares the Storage Pit template (like import_schem.py)
GROW = {"house": 2}                              # widen each side by at most; default 4
BODY_Y = 3
GROUND = {"coarse_dirt", "podzol", "dirt", "grass_block", "rooted_dirt", "dirt_path", "gravel", "moss_block", "mycelium",
          "short_grass", "tall_grass", "fern", "large_fern", "sand"}
BASE = {"white_concrete", "light_gray_concrete"}
AIR = {"air", "cave_air", "void_air"}
NEUTRAL = {"white", "black", "brown", "gray", "light_gray"}
COLORS = ["light_blue", "light_gray", "white", "orange", "magenta", "yellow", "lime", "pink", "gray", "cyan", "purple", "blue",
          "brown", "green", "red", "black"]


# ORIGINAL frame (v749, before widening): the limit counts from here, so reruns don't widen on top of widened frames
BASE_DIMS = {"town_center": [11, 12, 11], "house": [9, 9, 7], "lumber_camp": [8, 7, 8], "mining_camp": [8, 7, 8], "mill": [9, 10, 9], "barracks": [10, 10, 11], "crypt": [10, 13, 10], "swamp_nest": [9, 8, 9], "witch_hut": [7, 13, 7], "stable": [10, 9, 8], "siege_workshop": [15, 13, 13], "university": [15, 14, 13], "blacksmith": [10, 11, 11], "market": [15, 12, 11], "watch_tower": [7, 22, 7], "guard_tower": [7, 23, 7], "keep": [11, 20, 11]}


def dims():
    return {k: list(v) for k, v in BASE_DIMS.items()}


def load(path):
    s = nbt(gzip.decompress(open(path, "rb").read()))
    s = s.get("Schematic", s)
    W, H, L = s["Width"], s["Height"], s["Length"]
    b = s["Blocks"] if "Blocks" in s else {"Palette": s["Palette"], "Data": s["BlockData"]}   # v3 (Blocks) or v2 (Palette/BlockData at root)
    inv = {v: k for k, v in b["Palette"].items()}
    raw, vals, i = bytes(x & 0xFF for x in b["Data"]), [], 0
    while i < len(raw):
        v = sh = 0
        while True:
            c = raw[i]; i += 1; v |= (c & 127) << sh; sh += 7
            if not c & 128: break
        vals.append(v)
    return np.array(vals).reshape(H, L, W), inv


def short(state): return state.replace("minecraft:", "").split("[")[0]


def segment(a, inv, min_cols=14, near=3):
    names = {k: short(v) for k, v in inv.items()}
    ids = lambda group: np.array(sorted(k for k, v in names.items() if v in group) or [-1])
    solid = ~np.isin(a, ids(AIR | BASE))
    body = solid.copy(); body[0] = False
    body &= ~np.isin(a, ids(GROUND))
    cols = body.any(axis=0)
    lab, n = ndimage.label(cols, structure=np.ones((3, 3)))
    sizes = ndimage.sum(cols, lab, range(1, n + 1))
    big = [i + 1 for i, s in enumerate(sizes) if s >= min_cols]
    dist, (iz, ix) = ndimage.distance_transform_edt(~np.isin(lab, big), return_indices=True)
    final = np.where(cols & (dist <= near), lab[iz, ix], 0)
    out = []
    for b_ in big:
        zs, xs = np.nonzero(final == b_)
        out.append((int(zs.min()), int(xs.min()), final == b_))
    out.sort(key=lambda r: (r[0] // 8, r[1]))
    return solid, [m for _, _, m in out]


# ---- rotate block states 90 degrees clockwise (top view: x -> z)
ROT = {"north": "east", "east": "south", "south": "west", "west": "north"}


def rotate_state(st):
    base, _, props = st.partition("[")
    if not props: return st
    kv = dict(p.split("=") for p in props[:-1].split(","))
    out = {}
    for k, v in kv.items():
        if k in ROT: out[ROT[k]] = v                                # walls / fences / panes / vines: rename sides
        elif k == "facing" and v in ROT: out[k] = ROT[v]
        elif k == "axis": out[k] = {"x": "z", "z": "x"}.get(v, v)
        elif k == "rotation": out[k] = str((int(v) + 4) % 16)
        elif k == "shape" and ("rail" in base):
            out[k] = {"north_south": "east_west", "east_west": "north_south", "ascending_north": "ascending_east", "ascending_east": "ascending_south",
                      "ascending_south": "ascending_west", "ascending_west": "ascending_north", "north_east": "south_east", "south_east": "south_west",
                      "south_west": "north_west", "north_west": "north_east"}.get(v, v)
        else: out[k] = v
    return base + "[" + ",".join(f"{k}={v}" for k, v in out.items()) + "]"


# Minecraft 1.21+ blocks (pack built on a newer version) -> nearest 1.20.1 block
NEWER = {"short_grass": "grass", "iron_chain": "chain", "tuff_bricks": "tuff", "polished_tuff": "tuff", "chiseled_tuff": "tuff",
         "chiseled_tuff_bricks": "tuff", "tuff_wall": "cobbled_deepslate_wall", "polished_tuff_wall": "cobbled_deepslate_wall",
         "tuff_brick_wall": "cobbled_deepslate_wall", "tuff_slab": "cobbled_deepslate_slab", "polished_tuff_slab": "cobbled_deepslate_slab",
         "tuff_brick_slab": "cobbled_deepslate_slab", "tuff_stairs": "cobbled_deepslate_stairs", "polished_tuff_stairs": "cobbled_deepslate_stairs",
         "tuff_brick_stairs": "cobbled_deepslate_stairs"}
DROP_PROPS = {"decorated_pot": {"cracked"}}                  # property added in 1.20.3


def to_1201(st):
    base, sep, props = st.partition("[")
    n = base.replace("minecraft:", "")
    if n == "crafter": return "minecraft:crafting_table"                      # v752: crafter added in 1.21
    if n.endswith("lightning_rod") and n != "lightning_rod": n = "lightning_rod"   # oxidized / waxed lightning rods added in 1.21.9
    if n.endswith("copper_trapdoor"): n = "iron_trapdoor"
    elif n.endswith("copper_door"): n = "iron_door"
    elif n.endswith("copper_grate") or n.endswith("chiseled_copper") or n.endswith("copper_bulb"):
        n = n.replace("copper_grate", "cut_copper").replace("chiseled_copper", "cut_copper").replace("copper_bulb", "cut_copper"); props = ""; sep = ""
    n = NEWER.get(n, n)
    drop = DROP_PROPS.get(n, set()) | ({"powered"} if n.endswith("_skull") or n.endswith("_head") else set())   # heads' powered added in 1.20.2
    if props and drop:
        kv = [p for p in props[:-1].split(",") if p.split("=")[0] not in drop]
        props = ",".join(kv) + "]" if kv else ""
        if not props: sep = ""
    return "minecraft:" + n + (sep + props if props else "")


def team_color(st):
    st = to_1201(st)
    base, sep, props = st.partition("[")
    n = base.replace("minecraft:", "")
    if n == "purple_stained_glass": return "minecraft:magenta_stained_glass" + sep + props
    for kind in ("_wool", "_carpet", "_banner", "_wall_banner", "_bed"):
        if n.endswith(kind):
            col = n[: -len(kind)]
            if col in COLORS and col not in NEUTRAL:
                return "minecraft:blue" + kind + sep + props
    return st


def build_one(a, inv, solid, mask, frame_wd, grow_cap):
    """-> (blocks [(x,y,z,state)], template size W,L, height, info) or None if the body exceeds the limit."""
    zs, xs = np.nonzero(mask)
    z0, z1, x0, x1 = zs.min(), zs.max() + 1, xs.min(), xs.max() + 1
    sub, sol = a[:, z0:z1, x0:x1], solid[:, z0:z1, x0:x1] & mask[z0:z1, x0:x1][None]
    sol[0] &= mask[z0:z1, x0:x1]
    L, W = sol.shape[1:]
    bz, bx = np.nonzero(sol[BODY_Y:].any(axis=0))
    body = (bx.max() - bx.min() + 1, bz.max() - bz.min() + 1)
    return dict(sub=sub, sol=sol, W=W, L=L, body=body, bx=(bx.min(), bx.max()), bz=(bz.min(), bz.max()),
                H=int(np.nonzero(sol.any(axis=(1, 2)))[0].max()))


def place(info, inv, fw, fd):
    """Pick rotation + crop window (fw x fd) keeping the most blocks while holding the whole body."""
    best = None
    for rot in (0, 1):
        W, L = (info["W"], info["L"]) if rot == 0 else (info["L"], info["W"])
        bW, bL = info["body"] if rot == 0 else info["body"][::-1]
        if bW > fw or bL > fd: continue
        cnt = info["sol"].sum(axis=0)
        if rot: cnt = np.rot90(cnt, k=-1)       # after rotation: array [z', x'] with x' = L-1-z, z' = x
        bxs = (info["bx"] if rot == 0 else (info["L"] - 1 - info["bz"][1], info["L"] - 1 - info["bz"][0]))
        bzs = (info["bz"] if rot == 0 else info["bx"])
        cw, cl = min(W, fw), min(L, fd)
        for ox in range(max(0, bxs[1] - cw + 1), min(bxs[0], W - cw) + 1):
            for oz in range(max(0, bzs[1] - cl + 1), min(bzs[0], L - cl) + 1):
                s = int(cnt[oz:oz + cl, ox:ox + cw].sum())
                if best is None or s > best[0]: best = (s, rot, ox, oz, cw, cl)
    return best


def convert(info, inv, fw, fh, fd, plan):
    s, rot, ox, oz, cw, cl = plan
    H = info["sol"].shape[0]
    offx, offz = (fw - cw) // 2, (fd - cl) // 2
    core = (fw // 2, 0, fd // 2)
    blocks = []
    for y in range(H):
        zz, xx = np.nonzero(info["sol"][y])
        for z, x in zip(zz, xx):
            st = inv[int(info["sub"][y, z, x])]
            if rot:
                x, z = info["L"] - 1 - z, x
                st = rotate_state(st)
            if not (ox <= x < ox + cw and oz <= z < oz + cl): continue
            p = (int(x - ox + offx), y - 1, int(z - oz + offz))
            if p == core or p[1] >= fh: continue
            blocks.append((*p, team_color(st)))
    if not any("minecraft:blue_" in b[3] for b in blocks):                 # no faction colour blocks: stick 1 green wool on top
        top = max(blocks, key=lambda b: (b[1], -abs(b[0] - fw // 2) - abs(b[2] - fd // 2)))
        if top[1] + 1 < fh: blocks.append((top[0], top[1] + 1, top[2], "minecraft:blue_wool"))
        else: blocks[blocks.index(top)] = (*top[:3], "minecraft:blue_wool")
    pal, out = [], []
    for x, y, z, st in blocks:
        if st not in pal: pal.append(st)
        out.append([x, y, z, pal.index(st)])
    return {"size": [fw, fh, fd], "palette": pal, "blocks": out}, len(blocks)


def main(argv):
    dry = "--dry" in argv
    prev = argv[argv.index("--preview") + 1] if "--preview" in argv else None
    D = dims()
    items = {}                                     # slot -> [(civ, idx, name, info, inv)]
    cache = {}
    for civ, (pack, m) in MAP.items():
        a, inv = load(os.path.join(PACKS, pack + ".schem"))
        solid, masks = segment(a, inv)
        assert len(masks) == 12, (pack, len(masks))
        for idx, (slot, name) in m.items():
            items.setdefault(slot, []).append((civ, idx, name, build_one(a, inv, solid, masks[idx - 1], None, None), inv))
    frames, plans = {}, []
    for slot, lst in items.items():
        bw, bh, bd = D[slot]
        g = GROW.get(slot, 4)
        cap = (bw + g, bd + g)
        fits = lambda w, l, fw, fd: (w <= fw and l <= fd) or (l <= fw and w <= fd)
        keep = [t for t in lst if fits(*t[3]["body"], *cap)]
        for t in lst:
            if t not in keep: print(f"BỎ   {t[0]:5} {slot:15} {t[2]:16} thân {t[3]['body'][0]}x{t[3]['body'][1]} > giới hạn {cap[0]}x{cap[1]} (giữ mẫu cũ)")
        best = None                                # smallest frame >= the old, <= the limit, keeping the most decoration
        for fw in range(bw, cap[0] + 1):
            for fd in range(bd, cap[1] + 1):
                if not all(fits(*t[3]["body"], fw, fd) for t in keep): continue
                lost = sum(t[3]["sol"].sum() - place(t[3], t[4], fw, fd)[0] for t in keep)
                key = (lost > 0, fw * fd, abs(fw - fd)) if lost == 0 else (True, lost, fw * fd)
                if best is None or key < best[0]: best = (key, fw, fd)
        if not keep: continue
        fw, fd = best[1], best[2]
        fh = max(bh, max(t[3]["H"] for t in keep))
        frames[slot] = (fw, fh, fd)
        for t in keep:
            pl = place(t[3], t[4], fw, fd)
            j, n = convert(t[3], t[4], fw, fh, fd, pl)
            lost = int(t[3]["sol"].sum() - pl[0])
            print(f"NHẬP {t[0]:5} {slot:15} {t[2]:16} khung {bw}x{bd}h{bh} -> {fw}x{fd}h{fh}  xoay {pl[1] * 90:>2}°  cắt {lost} khối  ({n} khối)")
            plans.append((t[0], slot, j))
    if dry: return frames
    for civ, slot, j in plans:
        for target in [slot] + ALSO.get(slot, []):
            with open(os.path.join(OUT, f"{target}_{civ}.json"), "w", encoding="utf-8") as f:
                json.dump(j, f); f.write("\n")
            if prev:
                from import_litematic import render
                os.makedirs(prev, exist_ok=True)
                cells = [(b[0], b[1] + 1, b[2], j["palette"][b[3]].replace("minecraft:", "").split("[")[0]) for b in j["blocks"]]
                render(cells, (j["size"][0], j["size"][1] + 1, j["size"][2]), os.path.join(prev, f"{target}_{civ}.png"))
    for slot in list(frames):
        for t in ALSO.get(slot, []): frames[t] = frames[slot]
    print("KHUNG MỚI:", json.dumps(frames))
    return frames


if __name__ == "__main__":
    main(sys.argv[1:])
