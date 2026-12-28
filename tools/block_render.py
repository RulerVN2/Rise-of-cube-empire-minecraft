#!/usr/bin/env python3
"""Render isometric images of buildings from a block list (approximate shapes: slab, stairs, fence, wall, lantern...) with
procedural textures. Preview only; no effect on the mod."""
import math, random
import numpy as np
from PIL import Image


def h(*a):
    v = 2166136261
    for x in a:
        v = ((v ^ (int(x) & 0xFFFFFFFF)) * 16777619) & 0xFFFFFFFF
    return v / 4294967295.0


def clamp(c):
    return tuple(max(0, min(255, int(x))) for x in c)


def jitter(c, k, amp):
    return clamp([x + (k - 0.5) * amp for x in c])


def make_tex(name, kind):
    """16x16 texture for (block, kind) with kind in top/side/end."""
    t = np.zeros((16, 16, 3), dtype=np.uint8)
    seed = sum(map(ord, name)) * 7 + {"top": 1, "side": 2, "end": 3}[kind]
    for y in range(16):
        for x in range(16):
            n = h(x, y, seed)
            t[y, x] = tex_px(name, kind, x, y, n)
    return t


PLANKS = {"oak_planks": (170, 136, 84), "spruce_planks": (118, 86, 50), "dark_oak_planks": (70, 46, 22),
          "spruce_slab": (118, 86, 50), "dark_oak_slab": (70, 46, 22), "oak_slab": (170, 136, 84),
          "spruce_stairs": (118, 86, 50), "spruce_fence_gate": (118, 86, 50), "dark_oak_stairs": (70, 46, 22), "oak_stairs": (170, 136, 84),
          "oak_fence": (170, 136, 84), "spruce_fence": (118, 86, 50), "barrel": (140, 106, 60),
          "crafting_table": (150, 112, 64),
          "birch_planks": (200, 180, 120), "birch_stairs": (200, 180, 120), "birch_slab": (200, 180, 120), "birch_fence": (200, 180, 120),
          "jungle_planks": (160, 112, 78), "jungle_stairs": (160, 112, 78), "jungle_slab": (160, 112, 78),
          "acacia_planks": (170, 92, 52), "acacia_stairs": (170, 92, 52), "acacia_slab": (170, 92, 52),
          "dark_oak_fence": (70, 46, 22), "mangrove_planks": (118, 54, 52), "mangrove_stairs": (118, 54, 52),
          "dark_oak_trapdoor": (70, 46, 22), "spruce_trapdoor": (118, 86, 50), "oak_trapdoor": (170, 136, 84)}
LOGS = {"oak_log": ((104, 80, 46), (176, 144, 90)), "spruce_log": ((74, 52, 30), (130, 96, 56)),
        "stripped_oak_log": ((178, 146, 92), (190, 158, 104)), "stripped_spruce_log": ((134, 100, 60), (150, 114, 68)),
        "dark_oak_log": ((62, 42, 22), (78, 56, 30)), "stripped_dark_oak_log": ((92, 66, 36), (104, 76, 42)),
        "birch_log": ((206, 202, 190), (196, 176, 116))}
STONE = {"cobblestone": (126, 126, 126), "stone_bricks": (130, 130, 134), "andesite": (136, 136, 138),
         "stone": (124, 124, 124), "cobblestone_wall": (126, 126, 126), "stone_brick_wall": (130, 130, 134),
         "mossy_cobblestone": (104, 124, 100), "cracked_stone_bricks": (122, 122, 126), "polished_andesite_slab": (140, 142, 142), "cobblestone_stairs": (126, 126, 126), "cobblestone_slab": (126, 126, 126),
         "mossy_stone_bricks": (110, 128, 106), "polished_andesite": (140, 142, 142), "stone_brick_stairs": (130, 130, 134),
         "quartz_block": (234, 230, 222), "smooth_quartz": (238, 234, 226), "quartz_bricks": (228, 224, 214), "quartz_pillar": (232, 228, 220), "chiseled_quartz_block": (226, 222, 212), "quartz_stairs": (234, 230, 222), "quartz_slab": (234, 230, 222), "smooth_quartz_slab": (238, 234, 226), "red_nether_bricks": (112, 22, 26), "red_nether_brick_stairs": (112, 22, 26), "polished_diorite": (192, 192, 196),
         "mud_bricks": (140, 106, 80), "mud_brick_stairs": (140, 106, 80), "mud_brick_slab": (140, 106, 80), "smooth_stone": (150, 150, 150), "stone_brick_stairs": (130, 130, 134), "stone_brick_slab": (130, 130, 134)}

# --- Asian architecture set (asian_buildings.py)
PLANKS.update({"mangrove_slab": (118, 54, 52), "mangrove_fence": (118, 54, 52), "mangrove_trapdoor": (118, 54, 52)})
LOGS.update({"stripped_mangrove_log": ((124, 56, 54), (136, 66, 62)), "mangrove_log": ((84, 40, 38), (118, 54, 52))})
for _n, _c in (("deepslate_tiles", (58, 62, 70)), ("deepslate_tile_stairs", (58, 62, 70)), ("deepslate_tile_slab", (58, 62, 70)),
               ("dark_prismarine", (46, 96, 78)), ("dark_prismarine_stairs", (46, 96, 78)), ("dark_prismarine_slab", (46, 96, 78)),
               ("calcite", (222, 222, 216))):
    STONE[_n] = _c


def tex_px(name, kind, x, y, n):
    if name in PLANKS:
        base = PLANKS[name]
        c = jitter(base, n, 18)
        if y % 4 == 3:
            c = clamp([v * 0.78 for v in c])
        if (x + (y // 4) * 5) % 8 == 0:
            c = clamp([v * 0.88 for v in c])
        return c
    if name in LOGS:
        side, end = LOGS[name]
        if kind == "end" or (kind == "top" and False):
            ring = int(max(abs(x - 7.5), abs(y - 7.5)))
            c = jitter(end if ring % 2 == 0 else tuple(v * 0.82 for v in end), n, 12)
            if ring > 6:
                c = jitter(side, n, 14)
            return c
        c = jitter(side, n, 16)
        if x % 4 == 1:
            c = clamp([v * 0.86 for v in c])
        return c
    if name in STONE:
        base = STONE[name]
        c = jitter(base, n, 22)
        if "bricks" in name or "brick" in name:
            if y % 4 == 3 or (x + (y // 4) * 4) % 8 == 7:
                c = clamp([v * 0.72 for v in c])
        elif n > 0.8:
            c = clamp([v * 0.78 for v in c])
        return c
    table = {
        **NOMAD_COLORS,
        "hay_block": ((206, 172, 48), 0.3), "gold_block": ((246, 208, 60), 0.12), "red_concrete": ((168, 38, 34), 0.05), "white_stained_glass_pane": ((220, 232, 242), 0.06), "red_bed": ((176, 38, 38), 0.08), "white_bed": ((236, 236, 240), 0.05), "cauldron": ((58, 58, 64), 0.2), "red_tulip": ((210, 40, 40), 0.15), "white_tulip": ((235, 235, 245), 0.1), "allium": ((170, 110, 220), 0.12), "lily_of_the_valley": ((240, 240, 240), 0.1), "blue_orchid": ((40, 170, 220), 0.12), "oxeye_daisy": ((240, 240, 240), 0.1), "brewing_stand": ((90, 80, 70), 0.2), "potted_red_tulip": ((200, 60, 60), 0.15), "potted_white_tulip": ((235, 235, 245), 0.1), "brown_carpet": ((116, 80, 48), 0.25), "chain": ((60, 64, 74), 0.2), "stonecutter": ((136, 136, 140), 0.25), "water_cauldron": ((58, 58, 64), 0.2), "chest": ((156, 114, 52), 0.2), "podzol": ((106, 74, 38), 0.4), "blue_wool": ((44, 76, 196), 0.12), "iron_bars": ((150, 152, 158), 0.2), "white_wool": ((236, 236, 238), 0.06), "red_wool": ((170, 36, 36), 0.12), "calcite": ((214, 214, 208), 0.08), "glass_pane": ((170, 210, 224), 0.1), "spruce_planks": ((118, 86, 50), 0.2), "coal_block": ((34, 34, 38), 0.3),
        "raw_gold_block": ((226, 184, 64), 0.4), "raw_iron_block": ((206, 156, 124), 0.4), "gold_ore": ((130, 130, 130), 0.3),
        "iron_ore": ((130, 130, 130), 0.3), "coal_ore": ((130, 130, 130), 0.3), "anvil": ((60, 60, 66), 0.2),
        "lantern": ((250, 214, 110), 0.2), "dirt_path": ((150, 118, 70), 0.4), "coarse_dirt": ((112, 78, 50), 0.4),
        "gravel": ((140, 136, 134), 0.5), "grass_block": ((92, 150, 62), 0.45), "composter": ((120, 84, 46), 0.2),
        "grindstone": ((150, 150, 150), 0.2), "rail": ((120, 100, 80), 0.3), "core": ((196, 150, 86), 0.3),
        "white_terracotta": ((210, 178, 160), 0.15), "blue_carpet": ((44, 76, 196), 0.1), "oak_leaves": ((62, 118, 40), 0.35),
        "carved_pumpkin": ((214, 122, 22), 0.15), "target": ((222, 206, 176), 0.1), "moss_block": ((88, 124, 44), 0.3),
        "red_carpet": ((170, 36, 36), 0.1), "yellow_wool": ((240, 200, 50), 0.1), "white_carpet": ((236, 236, 238), 0.06),
        "lectern": ((170, 136, 84), 0.2), "fletching_table": ((196, 170, 110), 0.2), "smithing_table": ((60, 60, 66), 0.2),
        "vine": ((44, 110, 36), 0.2), "grass": ((84, 160, 56), 0.2), "fern": ((60, 130, 60), 0.2), "poppy": ((210, 40, 40), 0.15),
        "dandelion": ((240, 210, 40), 0.15), "cornflower": ((70, 100, 230), 0.15), "azure_bluet": ((235, 235, 245), 0.1),
        "bookshelf": ((150, 112, 64), 0.3), "loom": ((190, 160, 110), 0.2), "campfire": ((70, 50, 30), 0.3), "dirt": ((118, 84, 56), 0.4), "stripped_oak_wood": ((178, 146, 92), 0.2),
        "blue_stained_glass_pane": ((50, 80, 210), 0.1), "light_blue_stained_glass_pane": ((90, 170, 230), 0.1), "red_stained_glass_pane": ((200, 50, 50), 0.1),
        "yellow_stained_glass_pane": ((236, 210, 60), 0.1), "orange_stained_glass_pane": ((230, 140, 40), 0.1), "purple_stained_glass_pane": ((140, 60, 190), 0.1),
        "green_stained_glass_pane": ((70, 150, 70), 0.1), "white_candle": ((236, 232, 220), 0.05), "chiseled_stone_bricks": ((120, 120, 124), 0.15), "red_wool": ((170, 36, 36), 0.12)}
    if name == "target":
        if kind == "top":
            r = max(abs(x - 7.5), abs(y - 7.5))
            ring = int(r // 2)
            return clamp((210, 40, 40) if ring in (0, 2) else (236, 232, 222))
        c = jitter((226, 208, 150), n, 30)
        return clamp([v * 0.82 for v in c]) if y % 4 == 3 else c
    base, amp = table.get(name, ((160, 160, 160), 0.2))
    c = jitter(base, n, amp * 255)
    if name in ("gold_ore", "iron_ore", "coal_ore") and n > 0.72:
        c = {"gold_ore": (240, 200, 70), "iron_ore": (216, 170, 140), "coal_ore": (30, 30, 34)}[name]
    if name == "hay_block" and y % 4 == 1:
        c = clamp([v * 0.8 for v in c])
    if name == "composter" and y < 3:
        c = (70, 50, 30)
    return c


_TEX = {}


def tex(name, kind):
    k = (name, kind)
    if k not in _TEX:
        _TEX[k] = make_tex(name, kind)
    return _TEX[k]


def parse(s):
    name = s.split(":")[1].split("[")[0]
    props = {}
    if "[" in s:
        for kv in s[s.index("[") + 1:-1].split(","):
            a, b = kv.split("=")
            props[a] = b
    return name, props


PLANTS = {"grass": (84, 160, 56), "fern": (60, 130, 60), "poppy": (210, 40, 40), "dandelion": (240, 210, 40),
          "cornflower": (70, 100, 230), "azure_bluet": (235, 235, 245), "sweet_berry_bush": (70, 120, 50)}


def boxes_for(name, props):
    """List of boxes (x0,y0,z0,x1,y1,z1) in a 1x1x1 cell (y up, front is -z)."""
    if name == "air":
        return []
    if name in PLANTS:
        return [(0.2, 0, 0.2, 0.8, 0.6, 0.8)]
    if name == "vine":
        out = []
        if props.get("south") == "true": out.append((0, 0, 0.92, 1, 1, 1))
        if props.get("north") == "true": out.append((0, 0, 0, 1, 1, 0.08))
        if props.get("east") == "true": out.append((0.92, 0, 0, 1, 1, 1))
        if props.get("west") == "true": out.append((0, 0, 0, 0.08, 1, 1))
        return out
    if name.endswith("_slab"):
        return [(0, 0, 0, 1, 0.5, 1)]
    if name.endswith("_stairs"):
        f = props.get("facing", "north")
        if props.get("half") == "top":
            low = {"north": (0, 0, 0, 1, 0.5, 0.5), "south": (0, 0, 0.5, 1, 0.5, 1),
                   "west": (0, 0, 0, 0.5, 0.5, 1), "east": (0.5, 0, 0, 1, 0.5, 1)}[f]
            return [(0, 0.5, 0, 1, 1, 1), low]
        top = {"north": (0, 0.5, 0, 1, 1, 0.5), "south": (0, 0.5, 0.5, 1, 1, 1),
               "west": (0, 0.5, 0, 0.5, 1, 1), "east": (0.5, 0.5, 0, 1, 1, 1)}[f]
        return [(0, 0, 0, 1, 0.5, 1), top]
    if name.endswith("glass_pane"):
        if props.get("east") == "true" or props.get("west") == "true":
            return [(0, 0, 0.45, 1, 1, 0.55)]
        return [(0.45, 0, 0, 0.55, 1, 1)]
    if name == "iron_bars":
        return [(0.43, 0, 0.43, 0.57, 1, 0.57)]
    if name.endswith("_fence_gate"):
        return [(0, 0.3, 0.44, 1, 0.94, 0.56)] if props.get("facing", "north") in ("north", "south") else [(0.44, 0.3, 0, 0.56, 0.94, 1)]
    if name == "end_rod":
        return [(0.43, 0, 0.43, 0.57, 1, 0.57)]
    if name == "chain":
        return [(0.44, 0, 0.44, 0.56, 1, 0.56)]
    if name.endswith("_carpet"):
        return [(0, 0, 0, 1, 0.0625, 1)]
    if name == "stonecutter":
        return [(0, 0, 0, 1, 0.56, 1)]
    if name == "chest":
        return [(0.06, 0, 0.06, 0.94, 0.875, 0.94)]
    if name.endswith("_fence"):
        return [(0.375, 0, 0.375, 0.625, 1, 0.625)]
    if name.endswith("_wall"):
        return [(0.25, 0, 0.25, 0.75, 0.9, 0.75)]
    if name == "lantern":
        if props.get("hanging") == "true":
            return [(0.31, 0.06, 0.31, 0.69, 0.5, 0.69), (0.4, 0.5, 0.4, 0.6, 1, 0.6)]
        return [(0.31, 0, 0.31, 0.69, 0.44, 0.69)]
    if name == "rail":
        return [(0.1, 0, 0.0, 0.9, 0.06, 1.0)] if props.get("shape", "north_south") == "north_south" else [(0, 0, 0.1, 1, 0.06, 0.9)]
    if name == "dirt_path":
        return [(0, 0, 0, 1, 0.94, 1)]
    if name == "anvil":
        return [(0.12, 0, 0.12, 0.88, 0.25, 0.88), (0.25, 0.25, 0.3, 0.75, 0.65, 0.7), (0.0, 0.65, 0.15, 1, 1, 0.85)]
    if name == "grindstone":
        return [(0.2, 0, 0.1, 0.8, 0.8, 0.9)]
    if name == "composter":
        return [(0, 0, 0, 1, 1, 1)]
    return [(0, 0, 0, 1, 1, 1)]


def render(blocks, size, scale=44, yaw=142, pitch=30, margin=2, ground=True, bg=((178, 214, 238), (214, 232, 244))):
    """blocks: {(x,y,z): 'minecraft:name[props]'}; size=(w,h,d). Returns an RGBA image."""
    w, hh, d = size
    cells = dict(blocks)
    pts_x, pts_y, pts_d, cols = [], [], [], []
    yawr, pitr = math.radians(yaw), math.radians(pitch)
    cy, sy_, cp, sp = math.cos(yawr), math.sin(yawr), math.cos(pitch * math.pi / 180), math.sin(pitr)
    cx0, cz0 = w / 2, d / 2

    def project(P):
        X = P[:, 0] - cx0
        Y = P[:, 1]
        Z = P[:, 2] - cz0
        Xr = X * cy + Z * sy_
        Zr = -X * sy_ + Z * cy
        Yr = Y * cp - Zr * sp
        depth = Y * sp + Zr * cp
        return Xr, Yr, depth

    light = {"top": 1.0, "front": 0.84, "side": 0.68}

    def add_box(bx, by, bz, box, name, props):
        x0, y0, z0, x1, y1, z1 = box
        axis = props.get("axis", "y")
        n = int(max(8, scale * 0.75))
        n = int(max(8, scale * 1.2))
        cam_x = -cp * sy_
        cam_z = cp * cy
        ii, jj = np.meshgrid((np.arange(n) + 0.5) / n, (np.arange(n) + 0.5) / n)
        ii, jj = ii.ravel(), jj.ravel()
        for fname in ("top", "front", "side"):
            if fname == "top":
                P = np.stack([bx + x0 + ii * (x1 - x0), np.full_like(ii, by + y1), bz + z0 + jj * (z1 - z0)], 1)
                u, v = ii, jj
                kind = "end" if axis == "y" and name in LOGS else "top"
            elif fname == "front":
                zf = z0 if cam_z < 0 else z1
                P = np.stack([bx + x0 + ii * (x1 - x0), by + y0 + (1 - jj) * (y1 - y0), np.full_like(ii, bz + zf)], 1)
                u, v = ii, jj
                kind = "end" if axis == "z" and name in LOGS else "side"
            else:
                xs = x0 if cam_x < 0 else x1
                P = np.stack([np.full_like(ii, bx + xs), by + y0 + (1 - jj) * (y1 - y0), bz + z0 + ii * (z1 - z0)], 1)
                u, v = ii, jj
                kind = "end" if axis == "x" and name in LOGS else "side"
            t = tex(name if name != "stripped_oak_log" else name, kind)
            tu = np.minimum((u * 16).astype(int), 15)
            tv = np.minimum((v * 16).astype(int), 15)
            if name in LOGS and axis != "y" and kind == "side":
                tu, tv = tv, tu
            c = t[tv, tu].astype(float) * light[fname]
            Xr, Yr, dep = project(P)
            pts_x.append(Xr); pts_y.append(Yr); pts_d.append(dep); cols.append(c)

    for (x, y, z), s in cells.items():
        name, props = parse(s)
        for box in boxes_for(name, props):
            add_box(x, y, z, box, name, props)
    if ground:
        for x in range(-margin, w + margin):
            for z in range(-margin, d + margin):
                for y in (-2, -1):
                    if y == -1 and (x, y, z) in cells:
                        continue
                    if (x, y, z) in cells:
                        continue
                    name = "grass_block" if y == -1 and not (0 <= x < w and 0 <= z < d) else ("dirt" if y == -2 else "grass_block")
                    if y == -1 and (0 <= x < w and 0 <= z < d):
                        name = "grass_block"
                    add_box(x, y, z, (0, 0, 0, 1, 1, 1), name, {})
    X = np.concatenate(pts_x); Y = np.concatenate(pts_y); D = np.concatenate(pts_d); C = np.concatenate(cols)
    minx, maxx, miny, maxy = X.min(), X.max(), Y.min(), Y.max()
    W = int((maxx - minx) * scale) + 24
    H = int((maxy - miny) * scale) + 24
    sx = ((X - minx) * scale + 12).astype(int)
    sy = ((maxy - Y) * scale + 12).astype(int)
    order = np.argsort(D, kind="stable")                    # far first, near last (near overwrites)
    img = np.zeros((H, W, 4), dtype=np.uint8)
    for yy in range(H):                                     # sky background
        t = yy / max(1, H - 1)
        img[yy, :, :3] = [int(bg[0][i] * (1 - t) + bg[1][i] * t) for i in range(3)]
        img[yy, :, 3] = 255
    ok = (sx >= 0) & (sx < W) & (sy >= 0) & (sy < H)
    o = order[ok[order]]
    img[sy[o], sx[o], :3] = np.clip(C[o], 0, 255).astype(np.uint8)
    return Image.fromarray(img, "RGBA")

# --- Nomad architecture set (nomad_buildings.py): preview colours
NOMAD_COLORS = {"brown_wool": ((112, 76, 44), 0.12), "gray_wool": ((88, 90, 94), 0.1), "red_terracotta": ((148, 66, 50), 0.12),
                "bone_block": ((226, 220, 196), 0.1), "skeleton_skull": ((220, 220, 210), 0.1), "blackstone": ((40, 36, 42), 0.15),
                "polished_blackstone": ((52, 48, 56), 0.12), "bricks": ((150, 84, 66), 0.2), "soul_campfire": ((60, 120, 140), 0.2),
                "campfire": ((150, 100, 40), 0.2), "amethyst_cluster": ((150, 110, 200), 0.2), "lava_cauldron": ((220, 100, 30), 0.2),
                "smithing_table": ((70, 60, 60), 0.2), "grindstone": ((130, 130, 136), 0.2), "lectern": ((140, 106, 60), 0.2),
                "bookshelf": ((120, 90, 50), 0.3), "ladder": ((130, 96, 56), 0.2), "crafting_table": ((150, 112, 64), 0.2)}
