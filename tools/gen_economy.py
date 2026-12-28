#!/usr/bin/env python3
"""Resource HUD icons (16x16) + lang. Run: python3 tools/gen_economy.py"""
import json, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
ASSETS = os.path.join(HERE, "..", "src", "main", "resources", "assets", "aoe2")
OUT = os.path.join(ASSETS, "textures", "gui")


def px(img, pts, c):
    for x, y in pts:
        img.putpixel((x, y), c)


def outline(img):
    out = img.copy()
    for x in range(16):
        for y in range(16):
            if img.getpixel((x, y))[3] == 0:
                for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                    nx, ny = x + dx, y + dy
                    if 0 <= nx < 16 and 0 <= ny < 16 and img.getpixel((nx, ny))[3] > 0:
                        out.putpixel((x, y), (28, 18, 10, 255)); break
    return out


def icon_food():          # roast drumstick
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    meat, meat_d, meat_l, bone = (196, 98, 52, 255), (140, 62, 32, 255), (230, 140, 82, 255), (236, 226, 200, 255)
    for (cx, cy, r) in ((7, 6, 4.2),):
        for x in range(16):
            for y in range(16):
                d = ((x - cx) ** 2 + (y - cy) ** 2) ** 0.5
                if d <= r:
                    c = meat_l if (x - cx) + (y - cy) < -2 else (meat_d if (x - cx) + (y - cy) > 2 else meat)
                    im.putpixel((x, y), c)
    px(im, [(9, 9), (10, 10), (11, 11), (12, 12)], bone)
    px(im, [(12, 11), (13, 12), (13, 13), (12, 13), (14, 12), (12, 14)], bone)
    return outline(im)


def icon_wood():          # stacked logs
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    bark, bark_d, ring, ring_l = (120, 78, 42, 255), (84, 52, 28, 255), (214, 170, 104, 255), (236, 204, 142, 255)
    for (y0, x0, x1) in ((9, 1, 14), (3, 1, 14)):
        for x in range(x0, x1 + 1):
            for y in range(y0, y0 + 5):
                im.putpixel((x, y), bark if (y - y0) < 3 else bark_d)
        for y in range(y0, y0 + 5):
            for x in (x1 - 1, x1):
                im.putpixel((x, y), ring if (x + y) % 3 else ring_l)
    return outline(im)


def icon_gold():          # stacked gold ingots
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    hi, mid, lo = (252, 232, 120, 255), (222, 184, 64, 255), (160, 120, 36, 255)

    def bar(x0, y0, w):
        for x in range(x0, x0 + w):
            im.putpixel((x, y0), hi)
            im.putpixel((x, y0 + 1), mid)
            im.putpixel((x, y0 + 2), lo)
    bar(3, 11, 10); bar(1, 8, 6); bar(9, 8, 6); bar(5, 5, 6)
    px(im, [(6, 5), (10, 8), (3, 8)], (255, 250, 200, 255))
    return outline(im)


def icon_stone():         # rock
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    hi, mid, lo = (186, 188, 194, 255), (140, 142, 150, 255), (96, 98, 108, 255)
    for x in range(16):
        for y in range(16):
            d = (((x - 7.5) / 6.4) ** 2 + ((y - 9) / 5.2) ** 2)
            if d <= 1.0 or (4 <= x <= 10 and 3 <= y <= 5 and ((x - 7) / 3.4) ** 2 + ((y - 5) / 2.6) ** 2 <= 1.0):
                c = hi if (x + y) < 13 and y < 8 else (lo if (x + y) > 18 else mid)
                im.putpixel((x, y), c)
    px(im, [(6, 8), (7, 9), (8, 9), (10, 11)], lo)
    return outline(im)


KINDS = [  # id, name, main colour, top face icon, recipe (shapeless)
    ("lumber_area", "Lumber Area", (86, 140, 62), "wood", ["tag:minecraft:logs", "minecraft:stick", "minecraft:iron_axe"]),
    ("farm_area", "Farm Area", (214, 190, 70), "food", ["minecraft:wheat_seeds", "minecraft:stick", "minecraft:iron_hoe"]),
    ("gold_area", "Gold Mining Area", (222, 184, 64), "gold", ["minecraft:gold_ingot", "minecraft:stick", "minecraft:iron_pickaxe"]),
    ("stone_area", "Stone Quarry Area", (140, 142, 150), "stone", ["minecraft:cobblestone", "minecraft:stick", "minecraft:iron_pickaxe"]),
    ("hunt_area", "Hunting Area", (170, 86, 58), "food", ["minecraft:bow", "minecraft:stick", "minecraft:leather"]),
    ("fish_area", "Fishing Area", (70, 132, 192), "food", ["minecraft:fishing_rod", "minecraft:stick", "minecraft:iron_ingot"]),
    ("lumber_camp_core", "Lumber Camp Stockpile", (86, 140, 62), "wood", None),
    ("mining_camp_core", "Mining Camp Stockpile", (150, 150, 158), "gold", None),
    ("mill_core", "Mill Stockpile", (214, 190, 70), "food", None),
    ("town_center_core", "Town Center Stockpile", (190, 150, 80), "food", None),
    ("barracks_core", "Barracks Training Post", (61, 99, 184), "sword", None),
    ("archery_range_core", "Archery Range Training Post", (214, 184, 58), "bow", None),
    ("stable_core", "Stable Training Post", (139, 77, 184), "horse", None),
    ("house_core", "House Hearth", (200, 150, 96), "house", None),
    ("blacksmith_core", "Blacksmith Forge", (110, 118, 130), "anvil", None),
    ("university_core", "University Lectern", (96, 132, 188), "book", None),
    ("market_core", "Market Stall", (214, 170, 60), "coin", None),
    ("monastery_core", "Monastery Altar", (122, 134, 170), "cross", None),
    ("xenon_hospital_core", "Xenon Hospital Ward", (196, 70, 70), "cross", None),
    ("siege_workshop_core", "Siege Workshop Assembly Post", (120, 84, 52), "gear", None),
    ("castle_core", "Castle Keep Post", (150, 150, 158), "castle", None),
    ("watch_tower_core", "Watch Tower Beacon", (150, 150, 158), "tower", None),
    ("guard_tower_core", "Guard Tower Beacon", (120, 120, 130), "tower", None),
    ("keep_core", "Keep Beacon", (110, 110, 122), "tower", None),
    ("bombard_tower_core", "Bombard Tower Beacon", (84, 88, 96), "tower", None),
    ("palisade_wall_core", "Palisade Wall Post", (150, 108, 62), "wall", None),
    ("stone_wall_core", "Stone Wall Block", (150, 150, 158), "wall", None),
    ("fortified_wall_core", "Fortified Wall Block", (112, 114, 124), "wall", None),
    ("palisade_gate_core", "Palisade Gate Post", (150, 108, 62), "gate", None),
    ("stone_gate_core", "Stone Gate Post", (150, 150, 158), "gate", None),
    ("drop_off", "Drop-off Post", (176, 64, 56), None, ["minecraft:chest", "tag:minecraft:planks", "minecraft:iron_ingot"]),
]


def _line(a, b):
    (x0, y0), (x1, y1) = a, b
    n = max(abs(x1 - x0), abs(y1 - y0))
    return [(round(x0 + (x1 - x0) * i / n), round(y0 + (y1 - y0) * i / n)) for i in range(n + 1)]


MIL_ICONS = {  # 16x16 icon on the core face: sword, bow, horseshoe
    "tower": [(5, 3), (7, 3), (9, 3), (11, 3), (5, 4), (6, 4), (7, 4), (8, 4), (9, 4), (10, 4), (11, 4)] + [(x, y) for y in range(5, 13) for x in (6, 11)] + [(x, 12) for x in range(5, 13)] + [(8, 8), (9, 8), (8, 9), (9, 9)],
    "castle": [(3, 4), (5, 4), (7, 4), (9, 4), (11, 4), (13, 4)] + [(x, 5) for x in range(3, 14)] + [(x, y) for y in range(6, 13) for x in (3, 13)] + [(x, 12) for x in range(3, 14)] + [(7, 12 - i) for i in range(5)] + [(8, 12 - i) for i in range(5)] + [(6, 7), (9, 7)],
    "sword": _line((4, 11), (11, 4)) + _line((3, 12), (5, 10)) + _line((5, 12), (3, 10)) + [(11, 3), (12, 3), (12, 4)] + _line((9, 6), (6, 9)),
    "bow": [(10, 3), (11, 4), (12, 5), (12, 6), (12, 7), (12, 8), (12, 9), (12, 10), (11, 11), (10, 12)] + _line((10, 3), (10, 12)) + _line((4, 8), (11, 8)) + [(11, 7), (11, 9), (10, 6), (10, 10)],
    "house": [(8, 3), (7, 4), (9, 4), (6, 5), (10, 5), (5, 6), (11, 6), (4, 7), (12, 7), (4, 8), (12, 8), (4, 9), (12, 9), (4, 10), (12, 10), (4, 11), (5, 11), (6, 11), (7, 11), (9, 11), (10, 11), (11, 11), (12, 11), (7, 8), (8, 8), (9, 8), (7, 9), (9, 9), (7, 10), (9, 10)],
    "book": [(3, 4), (4, 4), (5, 4), (6, 4), (7, 5), (8, 5), (9, 4), (10, 4), (11, 4), (12, 4), (3, 5), (12, 5), (3, 6), (12, 6), (3, 7), (12, 7), (3, 8), (12, 8), (3, 9), (12, 9), (3, 10), (4, 10), (5, 10), (6, 10), (7, 10), (8, 10), (9, 10), (10, 10), (11, 10), (12, 10), (7, 6), (8, 6), (7, 7), (8, 7), (7, 8), (8, 8), (7, 9), (8, 9), (5, 6), (10, 6), (5, 8), (10, 8)],
    "anvil": [(4, 5), (5, 5), (6, 5), (7, 5), (8, 5), (9, 5), (10, 5), (11, 5), (12, 5), (3, 6), (4, 6), (5, 6), (6, 6), (7, 6), (8, 6), (9, 6), (10, 6), (11, 6), (6, 7), (7, 7), (8, 7), (9, 7), (7, 8), (8, 8), (7, 9), (8, 9), (6, 10), (7, 10), (8, 10), (9, 10), (5, 11), (6, 11), (7, 11), (8, 11), (9, 11), (10, 11)],
    "coin": [(6, 3), (7, 3), (8, 3), (9, 3), (5, 4), (10, 4), (4, 5), (11, 5), (4, 6), (11, 6), (4, 7), (11, 7), (4, 8), (11, 8), (4, 9), (11, 9), (5, 10), (10, 10), (6, 11), (7, 11), (8, 11), (9, 11), (7, 5), (8, 5), (7, 6), (8, 6), (7, 7), (8, 7), (7, 8), (8, 8), (7, 9), (8, 9)],
    "cross": [(7, 3), (8, 3), (7, 4), (8, 4), (7, 5), (8, 5), (4, 6), (5, 6), (6, 6), (7, 6), (8, 6), (9, 6), (10, 6), (11, 6), (4, 7), (5, 7), (6, 7), (7, 7), (8, 7), (9, 7), (10, 7), (11, 7), (7, 8), (8, 8), (7, 9), (8, 9), (7, 10), (8, 10), (7, 11), (8, 11), (7, 12), (8, 12)],
    "gear": [(7, 3), (8, 3), (7, 4), (8, 4), (3, 7), (3, 8), (4, 7), (4, 8), (11, 7), (11, 8), (12, 7), (12, 8), (7, 12), (8, 12), (7, 11), (8, 11),
             (5, 5), (6, 5), (9, 5), (10, 5), (5, 10), (6, 10), (9, 10), (10, 10), (5, 6), (10, 6), (5, 9), (10, 9), (6, 6), (9, 6), (6, 9), (9, 9),
             (6, 7), (6, 8), (9, 7), (9, 8), (7, 6), (8, 6), (7, 9), (8, 9)],
    "horse": [(5, 4), (6, 4), (9, 4), (10, 4), (4, 5), (5, 5), (10, 5), (11, 5), (4, 6), (11, 6), (4, 7), (11, 7), (4, 8), (11, 8), (4, 9), (5, 9), (10, 9), (11, 9), (4, 10), (5, 10), (10, 10), (11, 10), (3, 11), (4, 11), (11, 11), (12, 11)],
}


def block_textures(color, icon_name):
    side = Image.new("RGBA", (16, 16), (110, 78, 46, 255))
    for y in range(16):
        for x in range(16):
            n = (x * 7 + y * 13) % 5
            side.putpixel((x, y), (110 - n * 4, 78 - n * 3, 46 - n * 2, 255))
        if y % 4 == 3:
            for x in range(16):
                side.putpixel((x, y), (70, 48, 28, 255))
    for y in range(5, 11):                      # profession colour band
        for x in range(16):
            side.putpixel((x, y), tuple(color) + (255,))
    for x in range(16):
        side.putpixel((x, 4), (40, 28, 16, 255)); side.putpixel((x, 11), (40, 28, 16, 255))
    top = Image.new("RGBA", (16, 16), tuple(max(0, c - 40) for c in color) + (255,))
    for i in range(16):
        for c in (top,):
            for (x, y) in ((i, 0), (i, 15), (0, i), (15, i)):
                c.putpixel((x, y), tuple(color) + (255,))
    if icon_name in MIL_ICONS:
        for (x, y) in MIL_ICONS[icon_name]:
            top.putpixel((x, y), (250, 240, 210, 255))
    elif icon_name:
        ic = Image.open(os.path.join(OUT, f"resource_{icon_name}.png")).convert("RGBA")
        top.alpha_composite(ic)
    else:                                      # Drop-off: arrow down into a chest
        for (x, y) in ((7, 3), (8, 3), (7, 4), (8, 4), (7, 5), (8, 5), (7, 6), (8, 6), (5, 7), (6, 7), (9, 7), (10, 7),
                       (6, 8), (9, 8), (7, 9), (8, 9)):
            top.putpixel((x, y), (250, 240, 210, 255))
        for x in range(3, 13):
            top.putpixel((x, 12), (250, 240, 210, 255))
    bottom = Image.new("RGBA", (16, 16), (84, 58, 34, 255))
    return side, top, bottom


def make_blocks():
    btex = os.path.join(ASSETS, "textures", "block")
    os.makedirs(btex, exist_ok=True)
    en = {}
    for bid, name, color, icon, recipe in KINDS:
        if icon == "gate":                       # gate core: thin plate at ground, no collision (passage)
            tex = {"palisade_gate_core": "minecraft:block/spruce_planks", "stone_gate_core": "minecraft:block/stone_bricks"}[bid]
            wj(os.path.join(ASSETS, "blockstates", f"{bid}.json"), {"variants": {"": {"model": f"aoe2:block/{bid}"}}})
            wj(os.path.join(ASSETS, "models", "block", f"{bid}.json"), {
                "parent": "minecraft:block/thin_block", "textures": {"particle": tex, "texture": tex}})
            en[f"block.aoe2.{bid}"] = name
            continue
        if icon == "wall":                       # wall core: use vanilla texture directly to blend into the wall
            tex = {"palisade_wall_core": ("minecraft:block/spruce_log", "minecraft:block/spruce_log_top"),
                   "stone_wall_core": ("minecraft:block/stone_bricks", "minecraft:block/stone_bricks"),
                   "fortified_wall_core": ("minecraft:block/deepslate_bricks", "minecraft:block/deepslate_bricks")}[bid]
            wj(os.path.join(ASSETS, "blockstates", f"{bid}.json"), {"variants": {"": {"model": f"aoe2:block/{bid}"}}})
            wj(os.path.join(ASSETS, "models", "block", f"{bid}.json"), {
                "parent": "minecraft:block/cube_column", "textures": {"end": tex[1], "side": tex[0]}})
            en[f"block.aoe2.{bid}"] = name
            continue
        side, top, bottom = block_textures(color, icon)
        side.save(os.path.join(btex, f"{bid}_side.png")); top.save(os.path.join(btex, f"{bid}_top.png"))
        bottom.save(os.path.join(btex, f"{bid}_bottom.png"))
        wj(os.path.join(ASSETS, "blockstates", f"{bid}.json"), {"variants": {"": {"model": f"aoe2:block/{bid}"}}})
        wj(os.path.join(ASSETS, "models", "block", f"{bid}.json"), {
            "parent": "minecraft:block/cube_bottom_top",
            "textures": {"top": f"aoe2:block/{bid}_top", "bottom": f"aoe2:block/{bid}_bottom", "side": f"aoe2:block/{bid}_side"}})
        if recipe is not None:
            wj(os.path.join(ASSETS, "models", "item", f"{bid}.json"), {"parent": f"aoe2:block/{bid}"})
            wj(os.path.join(HERE, "..", "src", "main", "resources", "data", "aoe2", "loot_tables", "blocks", f"{bid}.json"), {
                "type": "minecraft:block", "pools": [{"rolls": 1.0, "bonus_rolls": 0.0,
                    "entries": [{"type": "minecraft:item", "name": f"aoe2:{bid}"}],
                    "conditions": [{"condition": "minecraft:survives_explosion"}]}]})
            wj(os.path.join(HERE, "..", "src", "main", "resources", "data", "aoe2", "recipes", f"{bid}.json"), {
                "type": "minecraft:crafting_shapeless", "category": "misc",
                "ingredients": [({"tag": r[4:]} if r.startswith("tag:") else {"item": r}) for r in recipe],
                "result": {"item": f"aoe2:{bid}"}})
        en[f"block.aoe2.{bid}"] = name
    return en


# ----------------------------------------------------------------------------- resource deposit on the ground
import random


def _rock_base(seed, base, spread):
    r = random.Random(seed)
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 255))
    for y in range(16):
        for x in range(16):
            n = r.randint(-spread, spread)
            im.putpixel((x, y), (base[0] + n, base[1] + n, base[2] + n, 255))
    return im


def _blob(im, cx, cy, rad, ramp, seed):
    r = random.Random(seed)
    for y in range(16):
        for x in range(16):
            d = (x - cx) ** 2 + (y - cy) ** 2
            if d <= rad * rad:
                k = 0 if (x - cx) + (y - cy) < -rad // 2 else (2 if (x - cx) + (y - cy) > rad // 2 else 1)
                if d >= (rad - 1) ** 2 and rad > 1:
                    k = 3
                im.putpixel((x, y), ramp[k] + (255,))


GOLD_RAMP = [(255, 236, 130), (232, 186, 52), (186, 134, 28), (110, 76, 18)]
STONE_RAMP = [(196, 198, 204), (150, 152, 160), (112, 114, 124), (66, 68, 78)]


def deposit_cube(kind, depleted):
    if kind == "gold":
        im = _rock_base(11, (122, 108, 88), 10)
        spots = [(4, 4, 3), (11, 5, 2), (7, 11, 3), (13, 12, 2), (2, 12, 1)]
        ramp = GOLD_RAMP
    else:
        im = _rock_base(23, (126, 128, 134), 12)
        spots = [(4, 4, 4), (11, 6, 3), (6, 12, 3), (13, 13, 2)]
        ramp = STONE_RAMP
    if depleted:                                # nearly empty: fewer pieces, dull soil
        for y in range(16):
            for x in range(16):
                c = im.getpixel((x, y)); im.putpixel((x, y), (c[0] * 3 // 4, c[1] * 3 // 4, c[2] * 3 // 4, 255))
        spots = spots[-2:]
        spots = [(x, y, max(1, r - 1)) for x, y, r in spots]
    for i, (x, y, r) in enumerate(spots):
        _blob(im, x, y, r, ramp, i)
    return im


def bush_tex(berries):
    """16x16 berry bush icon (item icon + break particles): round shaded bush, highlights and red berries."""
    r = random.Random(5)
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    greens = [(46, 96, 40), (62, 118, 48), (82, 144, 60), (104, 168, 72)]
    dry = [(98, 92, 44), (120, 108, 52), (140, 124, 60), (160, 140, 70)]
    pal = greens if berries else dry
    cx, cy = 7.5, 8.2
    for y in range(16):
        for x in range(16):
            dx, dy = (x - cx) / 7.2, (y - cy) / 6.4
            d = dx * dx + dy * dy
            if d <= 1.0 and y >= 2:
                light = 1.6 - (dy * 0.9 + dx * 0.5 + 1.0) * 0.9 + r.uniform(-0.35, 0.35)      # light top left, dark bottom right
                im.putpixel((x, y), pal[max(0, min(3, int(light * 1.6)))] + (255,))
    for x in range(6, 10):
        for y in range(13, 16):
            im.putpixel((x, y), (96, 66, 38, 255) if x < 8 else (70, 46, 26, 255))
    if berries:
        for (x, y) in ((4, 7), (8, 4), (11, 8), (6, 10), (10, 11), (3, 11), (8, 8)):
            im.putpixel((x, y), (206, 34, 58, 255)); im.putpixel((x + 1, y), (150, 18, 40, 255))
            im.putpixel((x, y - 1), (246, 110, 116, 255)); im.putpixel((x + 1, y + 1), (110, 12, 32, 255))
    return outline(im)


def leaf_tex(dry):
    """16x16 leaf tile for the bush blocks: light/dark 2x2 patches + a few transparent holes (cutout) for fluffiness."""
    r = random.Random(41 if dry else 40)
    pal = [(92, 92, 42), (118, 108, 50), (144, 126, 60), (168, 146, 76)] if dry else \
          [(40, 98, 38), (58, 124, 46), (80, 152, 58), (108, 182, 76), (140, 206, 98)]
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    patch = [[r.random() for _ in range(8)] for _ in range(8)]
    for y in range(16):
        for x in range(16):
            if r.random() < (0.10 if dry else 0.04):
                continue
            k = 0.65 * patch[y // 2][x // 2] + 0.35 * r.random()
            if y % 2 == 0 and x % 2 == 0: k += 0.12                    # top left edge of each patch lighter
            im.putpixel((x, y), pal[min(len(pal) - 1, int(k * len(pal)))] + (255,))
    return im


def fruit_tex():
    im = Image.new("RGBA", (16, 16), (206, 34, 58, 255))
    for y in range(16):
        for x in range(16):
            if x + y > 20: im.putpixel((x, y), (150, 18, 40, 255))
            elif x + y < 9: im.putpixel((x, y), (232, 70, 86, 255))
    for x in range(3, 7):
        im.putpixel((x, 3), (255, 190, 190, 255))
    return im


LEAF_BOXES = [   # [from, to] of the leaf clusters (px, some sticking out of the block)
    ([1, 0, 1], [15, 11, 15]), ([3, 9, 3], [13, 16, 13]), ([-3, 0, 2], [5, 8, 12]), ([11, 0, 4], [19, 9, 14]),
    ([4, 0, -3], [12, 7, 5]), ([3, 0, 11], [14, 8, 19]), ([9, 8, 0], [16, 13, 6]), ([-1, 6, 9], [5, 11, 15]),
]
LEAF_BOXES_DRY = [LEAF_BOXES[0], LEAF_BOXES[2], LEAF_BOXES[3], LEAF_BOXES[4]]
BERRIES = [(5, 2, -4), (9, 4, -4), (6, 5, -4), (-4, 2, 4), (-4, 5, 8), (-4, 2, 10), (19, 3, 6), (19, 6, 10), (19, 2, 12),
           (5, 2, 19), (9, 5, 19), (12, 3, 19), (5, 16, 5), (10, 16, 9), (0, 8, 5), (2, 8, 9), (13, 9, 7), (16, 9, 11),
           (12, 13, 1), (7, 7, 15), (1, 10, 12)]


def bush_model(dry):
    """Block model: overlapping leaf clusters (bigger than a block, sticking out), with 2x2x2 berries around."""
    full = {f: {"uv": [0, 0, 16, 16], "texture": "#leaf"} for f in ("north", "south", "east", "west", "up", "down")}
    els = [{"from": a, "to": b, "faces": full} for a, b in (LEAF_BOXES_DRY if dry else LEAF_BOXES)]
    els.append({"from": [7, 0, 7], "to": [9, 5, 9], "faces": {f: {"uv": [0, 0, 2, 5], "texture": "#wood"} for f in ("north", "south", "east", "west")}})
    if not dry:
        ff = {f: {"uv": [0, 0, 16, 16], "texture": "#fruit"} for f in ("north", "south", "east", "west", "up", "down")}
        for (x, y, z) in BERRIES:
            els.append({"from": [x, y, z], "to": [x + 2, y + 2, z + 2], "faces": ff})
    return {"render_type": "minecraft:cutout", "ambientocclusion": False,
            "textures": {"leaf": "aoe2:block/berry_leaf_dry" if dry else "aoe2:block/berry_leaf", "fruit": "aoe2:block/berry_fruit",
                         "wood": "minecraft:block/dark_oak_log", "particle": "aoe2:block/berry_leaf_dry" if dry else "aoe2:block/berry_leaf"},
            "elements": els}


def fish_tex(full):
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    r = random.Random(9)
    for y in range(16):                          # slightly dark water surface + ripples
        for x in range(16):
            dx, dy = x - 7.5, y - 7.5
            if dx * dx + dy * dy <= 49:
                im.putpixel((x, y), (30, 78, 120, 150) if (x + y) % 5 else (80, 140, 190, 170))
    if full:
        for (cx, cy, d) in ((4, 5, 1), (10, 4, -1), (8, 9, 1), (4, 11, -1), (11, 11, 1)):
            for i in range(4):
                im.putpixel((cx + d * i, cy), (210, 220, 230, 255) if i < 3 else (230, 150, 60, 255))
            im.putpixel((cx + d * 3, cy - 1), (230, 150, 60, 255)); im.putpixel((cx + d * 3, cy + 1), (230, 150, 60, 255))
            im.putpixel((cx + d * 1, cy - 1), (150, 170, 190, 255))
    return im


DEPOSITS = [  # id, EN name
    ("gold_deposit", "Gold Deposit"), ("stone_deposit", "Stone Deposit"),
    ("berry_bush", "Berry Bush"), ("fish_shoal", "Fish Shoal")]


def make_deposits():
    btex = os.path.join(ASSETS, "textures", "block")
    en = {}
    for bid, name in DEPOSITS:
        full = f"aoe2:block/{bid}"
        dep = f"aoe2:block/{bid}_depleted"
        if bid in ("gold_deposit", "stone_deposit"):
            k = bid.split("_")[0]
            deposit_cube(k, False).save(os.path.join(btex, f"{bid}.png"))
            deposit_cube(k, True).save(os.path.join(btex, f"{bid}_depleted.png"))
            for suffix in ("", "_depleted"):
                tex = f"aoe2:block/{bid}{suffix}"
                if suffix == "":                                  # v137: gold mine = vanilla Gold Ore, stone mine = Iron Ore (still its own rubble when depleted)
                    tex = "minecraft:block/gold_ore" if k == "gold" else "minecraft:block/iron_ore"
                wj(os.path.join(ASSETS, "models", "block", f"{bid}{suffix}.json"), {
                    "parent": "minecraft:block/cube_all", "textures": {"all": tex}})
        elif bid == "berry_bush":
            bush_tex(True).save(os.path.join(btex, f"{bid}.png")); bush_tex(False).save(os.path.join(btex, f"{bid}_depleted.png"))
            leaf_tex(False).save(os.path.join(btex, "berry_leaf.png")); leaf_tex(True).save(os.path.join(btex, "berry_leaf_dry.png"))
            fruit_tex().save(os.path.join(btex, "berry_fruit.png"))
            for suffix in ("", "_depleted"):
                wj(os.path.join(ASSETS, "models", "block", f"{bid}{suffix}.json"), bush_model(suffix != ""))
        else:
            fish_tex(True).save(os.path.join(btex, f"{bid}.png")); fish_tex(False).save(os.path.join(btex, f"{bid}_depleted.png"))
            for suffix in ("", "_depleted"):
                wj(os.path.join(ASSETS, "models", "block", f"{bid}{suffix}.json"), {
                    "render_type": "minecraft:translucent", "textures": {"t": f"aoe2:block/{bid}{suffix}", "particle": f"aoe2:block/{bid}{suffix}"},
                    "elements": [{"from": [0, 4, 0], "to": [16, 4.1, 16],
                                  "faces": {"up": {"uv": [0, 0, 16, 16], "texture": "#t"},
                                            "down": {"uv": [0, 0, 16, 16], "texture": "#t"}}}]})
        wj(os.path.join(ASSETS, "blockstates", f"{bid}.json"), {"variants": {
            "depleted=false,waterlogged=false": {"model": full}, "depleted=false,waterlogged=true": {"model": full},
            "depleted=true,waterlogged=false": {"model": dep}, "depleted=true,waterlogged=true": {"model": dep}}})
        wj(os.path.join(ASSETS, "models", "item", f"{bid}.json"), {
            "parent": "minecraft:item/generated" if bid in ("berry_bush", "fish_shoal") else full,
            **({"textures": {"layer0": full}} if bid in ("berry_bush", "fish_shoal") else {})})
        en[f"block.aoe2.{bid}"] = name
    return en


def wj(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        json.dump(obj, f, ensure_ascii=False, indent=2); f.write("\n")


def make_villager_skin():
    import gen_units
    gen_units.make_skin_rich(os.path.join(ASSETS, "textures", "entity", "villager.png"),
                             shirt=(150, 110, 70), pants=(86, 70, 58))
    from PIL import Image as I
    p = os.path.join(ASSETS, "textures", "entity", "villager.png")
    im = I.open(p).convert("RGBA")
    for x in range(8, 16):                      # straw/cloth hat on head
        for y in range(0, 2):
            im.putpixel((x, y), (200, 170, 100, 255))
    for x in range(8, 16):
        im.putpixel((x, 8), (200, 170, 100, 255)); im.putpixel((x, 9), (200, 170, 100, 255))
    im.save(p)


def main():
    os.makedirs(OUT, exist_ok=True)
    for name, f in (("food", icon_food), ("wood", icon_wood), ("gold", icon_gold), ("stone", icon_stone)):
        f().save(os.path.join(OUT, f"resource_{name}.png"))
    p = os.path.join(ASSETS, "lang", "en_us.json")
    d = json.load(open(p, encoding="utf-8"))
    make_villager_skin()
    d.update(make_blocks())
    d.update(make_deposits())
    d.update({"entity.aoe2.dummy_target": "Dummy Target", "entity.aoe2.dummy_target.smoked": "Dummy Target - Smoked %ss", "item.aoe2.dummy_target_spawn_egg": "Dummy Target Spawn Egg",
              "entity.aoe2.villager": "Villager", "item.aoe2.villager_spawn_egg": "Villager Spawn Egg",
              "profession.aoe2.idle": "Idle", "profession.aoe2.lumberjack": "Lumberjack",
              "profession.aoe2.farmer": "Farmer", "profession.aoe2.gold_miner": "Gold Miner",
              "profession.aoe2.stone_miner": "Stone Miner", "profession.aoe2.hunter": "Hunter",
              "profession.aoe2.fisher": "Fisher",
              "message.aoe2.villager.profession": "Villager profession: %s",
              "gui.aoe2.villager.title": "Villager orders", "gui.aoe2.villager.profession": "Profession",
              "gui.aoe2.villager.build_farm": "Build Farm (%s wood)",
              "gui.aoe2.villager.has_farm": "This villager already has a farm.",
              "gui.aoe2.villager.no_farm": "Builds next to the nearest Mill or Town Center.",
              "gui.aoe2.villager.need_wood": "Not enough wood.",
              "message.aoe2.farm.started": "The villager heads to the Mill to build a farm.",
              "message.aoe2.farm.done": "Farm built. The villager starts farming.",
              "message.aoe2.farm.busy": "This villager is already building a farm.",
              "message.aoe2.farm.nohost": "You need a Mill or Town Center nearby first.",
              "message.aoe2.farm.nosite": "No free flat ground for a farm near your Mill.",
              "message.aoe2.farm.nowood": "A farm costs %s wood.",
              "message.aoe2.farm.failed": "The villager could not build the farm. Wood refunded.",
              "resource.aoe2.food": "Food", "resource.aoe2.wood": "Wood", "resource.aoe2.gold": "Gold",
              "resource.aoe2.stone": "Stone",
              "message.aoe2.resources.show": "%s - Food: %s, Wood: %s, Gold: %s, Stone: %s",
              "message.aoe2.resources.changed": "Changed resources of %s player(s): %s %s",
              "message.aoe2.resources.unknown": "Unknown resource: %s (use food, wood, gold or stone)"})
    json.dump(d, open(p, "w", encoding="utf-8"), ensure_ascii=False, indent=2)
    open(p, "a", encoding="utf-8").write("\n")
    print("ok: economy")


if __name__ == "__main__":
    main()
