#!/usr/bin/env python3
"""Công trình đặt một lần (Lumber Camp, Mining Camp, Mill): mẫu khối vanilla -> data/aoe2/buildings/*.json,
building/Building.java (sinh tự động), icon item, lang, công thức. Preview isometric: --preview out.png"""
import json, os, sys
from PIL import Image, ImageDraw

HERE = os.path.dirname(os.path.abspath(__file__))
RES = os.path.join(HERE, "..", "src", "main", "resources")
ASSETS = os.path.join(RES, "assets", "aoe2")
DATA = os.path.join(RES, "data", "aoe2")
JAVA = os.path.join(HERE, "..", "src", "main", "java", "com", "aoe2mod", "building", "Building.java")


from bgrid import Grid, stairs, shrink
from military_buildings import barracks, archery_range, stable
from blacksmith_building import blacksmith
from university_building import university
from market_building import market
from monastery_building import monastery
from xenon_building import xenon_hospital
from siege_workshop_building import siege_workshop
from castle_building import castle
from tower_buildings import watch_tower, guard_tower, keep, bombard_tower


def gable(g, y0, block, z_front=0, z_back=6, x0=0, x1=6):
    """Mái dốc hai phía theo trục x: hàng trước/ sau cao dần về giữa (z=3), ridge ở giữa."""
    mid = (z_front + z_back) // 2
    for i, z in enumerate(range(z_front, mid)):
        for x in range(x0, x1 + 1):
            g.set(x, y0 + i, z, stairs(block + "_stairs", "south"))
    for i, z in enumerate(range(z_back, mid, -1)):
        for x in range(x0, x1 + 1):
            g.set(x, y0 + i, z, stairs(block + "_stairs", "north"))
    top = y0 + (mid - z_front)
    for x in range(x0, x1 + 1):
        g.set(x, top, mid, f"minecraft:{block}_planks")
        g.set(x, top + 1, mid, f"minecraft:{block}_slab[type=bottom]")
    return top + 1


def lumber_camp():
    """Bãi xẻ gỗ kiểu AoE2 (9x9): cổng có cờ xanh, hàng rào, giàn cẩu có cưa treo, bàn cưa, giá gỗ, đống gỗ, đồ nghề."""
    g = Grid(9, 7, 9)
    # --- nền: sân đất nén, lối vào, vụn gỗ; góc để cỏ
    for x in range(1, 8):
        for z in range(1, 8):
            if (x, z) in ((1, 1), (7, 1), (1, 7), (7, 7)):
                continue
            k = (x * 3 + z * 5) % 7
            g.set(x, -1, z, "minecraft:podzol" if k == 0 else ("minecraft:coarse_dirt" if k < 3 else "minecraft:dirt_path"))
    for z in range(0, 5):
        g.set(4, -1, z, "minecraft:dirt_path")                       # lối vào từ cổng tới giàn
    # --- hàng rào quanh sân + cổng
    for x in range(0, 9):
        if x not in (3, 4, 5):
            g.set(x, 0, 0, "minecraft:oak_fence")
        g.set(x, 0, 8, "minecraft:oak_fence")
    for z in range(1, 8):
        g.set(0, 0, z, "minecraft:oak_fence")
        g.set(8, 0, z, "minecraft:oak_fence")
    for x, z in ((0, 0), (8, 0), (0, 8), (8, 8)):                     # trụ góc có đèn
        g.fill(x, 0, z, x, 1, z, "minecraft:spruce_log[axis=y]")
        g.set(x, 2, z, "minecraft:lantern[hanging=false]")
    for x in (3, 5):                                                  # trụ cổng cao, cờ xanh, đèn
        g.fill(x, 0, 0, x, 3, 0, "minecraft:stripped_spruce_log[axis=y]")
        g.set(x, 4, 0, "minecraft:lantern[hanging=false]")
    for y in (2, 3):
        g.set(2, y, 0, "minecraft:blue_wool")
        g.set(6, y, 0, "minecraft:blue_wool")
    g.set(4, 3, 0, "minecraft:spruce_log[axis=x]")                    # xà cổng
    g.set(4, 2, 0, "minecraft:blue_wool")
    g.set(3, 3, 0, "minecraft:stripped_spruce_log[axis=x]")
    g.set(5, 3, 0, "minecraft:stripped_spruce_log[axis=x]")
    # --- giàn cẩu ở giữa (lõi ở (4,0,4)): hai cột, xà ngang, thanh chống, xích treo cưa, cờ xanh
    for x in (2, 6):
        g.fill(x, 0, 4, x, 4, 4, "minecraft:spruce_log[axis=y]")
        g.set(x, 0, 3, "minecraft:spruce_stairs[facing=north,half=bottom,shape=straight]")
        g.set(x, 0, 5, "minecraft:spruce_stairs[facing=south,half=bottom,shape=straight]")
    g.fill(1, 5, 4, 7, 5, 4, "minecraft:spruce_log[axis=x]")
    g.set(3, 4, 4, "minecraft:spruce_stairs[facing=west,half=top,shape=straight]")
    g.set(5, 4, 4, "minecraft:spruce_stairs[facing=east,half=top,shape=straight]")
    for x in (1, 7):                                                  # cưa treo hai đầu
        g.set(x, 4, 4, "minecraft:chain[axis=y]")
        g.set(x, 3, 4, "minecraft:iron_bars")
        g.set(x, 2, 4, "minecraft:iron_bars")
        g.set(x, 6, 4, "minecraft:lantern[hanging=false]")
    g.set(4, 4, 4, "minecraft:chain[axis=y]")                         # xích giữa treo cưa lớn trên lõi
    g.set(4, 3, 4, "minecraft:chain[axis=y]")
    g.set(4, 2, 4, "minecraft:iron_bars")
    for x in (3, 5):                                                  # cờ xanh buông từ xà
        g.set(x, 3, 4, "minecraft:blue_wool")
        g.set(x, 2, 4, "minecraft:blue_wool")
    g.set(2, 6, 4, "minecraft:spruce_slab[type=bottom]")
    g.set(6, 6, 4, "minecraft:spruce_slab[type=bottom]")
    # --- bàn cưa (bên phải trước): stonecutter, bàn ván, vụn gỗ, khúc gỗ đang cưa
    g.set(6, 0, 2, "minecraft:stonecutter[facing=west]")
    g.set(7, 0, 2, "minecraft:oak_slab[type=bottom]")
    g.set(7, 0, 3, "minecraft:oak_slab[type=bottom]")
    g.set(7, 1, 2, "minecraft:stripped_oak_log[axis=z]")
    g.set(7, 1, 3, "minecraft:stripped_oak_log[axis=z]")
    for pos in ((5, 0, 2), (6, 0, 3), (5, 0, 3), (5, 0, 5), (6, 0, 6)):
        g.set(*pos, "minecraft:brown_carpet")
    g.set(2, 0, 2, "minecraft:grindstone[face=floor,facing=east]")
    g.set(3, 0, 1, "minecraft:crafting_table")
    # --- giá gỗ bên trái (3 tầng, trụ + gỗ xếp dọc)
    for z in (1, 7):
        g.fill(1, 0, z, 1, 2, z, "minecraft:spruce_fence")
    for z in range(2, 7):
        for y in range(3):
            g.set(1, y, z, "minecraft:oak_log[axis=z]" if (y + z) % 3 else "minecraft:spruce_log[axis=z]")
    for z in range(2, 6):
        for y in range(2):
            g.set(2, y, z, "minecraft:oak_log[axis=z]" if (y + z) % 2 else "minecraft:stripped_oak_log[axis=z]") if not (z == 2 and y == 0) else None
    # --- đống gỗ bên phải-sau (xếp ngang x)
    for x in range(4, 8):
        for z in (6, 7):
            for y in range(3 if x > 4 else 2):
                g.set(x, y, z, "minecraft:oak_log[axis=x]" if (x + y) % 2 else "minecraft:spruce_log[axis=x]")
    g.set(7, 3, 7, "minecraft:stripped_oak_log[axis=x]")
    g.set(6, 3, 7, "minecraft:stripped_oak_log[axis=x]")
    # --- gốc cây, thùng, rương, vạc nước
    g.set(3, 0, 7, "minecraft:stripped_oak_log[axis=y]")
    g.set(3, 0, 6, "minecraft:stripped_oak_log[axis=y]")
    g.set(3, 1, 7, "minecraft:stripped_oak_log[axis=y]")
    g.set(7, 0, 5, "minecraft:barrel[facing=up]")
    g.set(7, 1, 5, "minecraft:barrel[facing=up]")
    g.set(7, 0, 4, "minecraft:water_cauldron[level=3]")
    g.set(3, 0, 2, "minecraft:oak_log[axis=x]")
    g.set(2, 0, 6, "minecraft:chest[facing=east,type=single]")
    return g


def mining_camp():
    g = Grid(7, 7, 7)
    for x in range(7):
        for z in range(7):
            g.set(x, -1, z, "minecraft:coarse_dirt" if (x + z) % 3 else "minecraft:gravel")
            if x in (2, 3, 4) and z in (1, 2, 3, 4, 5):
                g.set(x, -1, z, "minecraft:dirt_path")
    # gò đá phía sau (z=5..6) có cửa hầm ở giữa
    for x in range(7):
        for z in (5, 6):
            top = 3 + ((x * 2 + z) % 3 == 0) + (z == 6)
            for y in range(0, top):
                block = ("minecraft:cobblestone", "minecraft:andesite", "minecraft:stone")[(x + y + z) % 3]
                g.set(x, y, z, block)
    for (x, y, z, ore) in ((0, 1, 5, "gold_ore"), (6, 2, 5, "iron_ore"), (1, 2, 6, "coal_ore"), (5, 1, 6, "gold_ore"),
                           (0, 2, 6, "iron_ore"), (6, 1, 6, "coal_ore")):
        g.set(x, y, z, f"minecraft:{ore}")
    for y in range(0, 3):                                            # cửa hầm
        for x in (2, 3, 4):
            for z in (5, 6):
                g.set(x, y, z, "minecraft:air")
    for y in range(0, 3):
        g.set(2, y, 4, "minecraft:oak_fence")
        g.set(4, y, 4, "minecraft:oak_fence")
    g.fill(2, 3, 4, 4, 3, 4, "minecraft:spruce_log[axis=x]")
    g.set(3, 0, 5, "minecraft:rail[shape=north_south]")
    g.set(3, 0, 4, "minecraft:rail[shape=north_south]")
    g.set(3, 3, 5, "minecraft:lantern[hanging=true]")
    # cột đá + mái chái dốc về phía sau
    for x, z in ((0, 0), (6, 0), (0, 3), (6, 3)):
        g.fill(x, 0, z, x, 3, z, "minecraft:stone_bricks")
    for z in (0, 3):
        g.fill(0, 4, z, 6, 4, z, "minecraft:dark_oak_planks") if False else None
    for i, z in enumerate((0, 1, 2)):
        for x in range(7):
            g.set(x, 4 + i, z, stairs("dark_oak_stairs", "south"))
    for x in range(7):
        g.set(x, 6, 3, "minecraft:dark_oak_slab[type=bottom]")
        g.set(x, 5, 3, "minecraft:dark_oak_planks")
        g.set(x, 5, 4, "minecraft:dark_oak_planks") if x not in (2, 3, 4) else None
    for x in (1, 5):                                                  # tường thấp hai bên
        pass
    for z in (1, 2):
        g.set(0, 0, z, "minecraft:cobblestone_wall")
        g.set(6, 0, z, "minecraft:cobblestone_wall")
    # đống quặng, đe, đèn
    g.set(1, 0, 2, "minecraft:raw_gold_block")
    g.set(1, 0, 3, "minecraft:raw_gold_block")
    g.set(1, 1, 3, "minecraft:raw_gold_block")
    g.set(5, 0, 2, "minecraft:raw_iron_block")
    g.set(5, 0, 3, "minecraft:coal_block")
    g.set(5, 1, 3, "minecraft:coal_block")
    g.set(5, 0, 1, "minecraft:anvil[facing=north]")
    g.set(1, 0, 1, "minecraft:stone_bricks")
    g.set(1, 1, 1, "minecraft:lantern[hanging=false]")
    g.set(5, 4, 1, "minecraft:lantern[hanging=true]") if False else None
    return g


def mill():
    g = Grid(7, 9, 7)
    for x in range(7):
        for z in range(7):
            g.set(x, -1, z, "minecraft:dirt_path" if (x + z) % 4 else "minecraft:coarse_dirt")
    # tháp 5x5, rỗng 3x3, cửa ở mặt trước (z=1)
    for x in range(1, 6):
        for z in range(1, 6):
            if x in (1, 5) or z in (1, 5):
                g.fill(x, 0, z, x, 3, z, "minecraft:stone_bricks" if (x + z) % 2 else "minecraft:cobblestone")
    for y in (0, 1):
        g.set(3, y, 1, "minecraft:air")
    g.set(3, 2, 1, "minecraft:spruce_planks")
    g.fill(1, 3, 1, 5, 3, 5, "minecraft:spruce_planks")              # sàn trên
    g.fill(2, 4, 2, 4, 6, 4, "minecraft:spruce_planks")              # phần tháp trên 3x3
    g.fill(3, 4, 3, 3, 6, 3, "minecraft:air")
    for y in (4, 5):                                                  # đai gỗ
        pass
    g.fill(2, 7, 2, 4, 7, 4, "minecraft:spruce_planks")
    g.set(3, 8, 3, "minecraft:spruce_slab[type=bottom]")
    for x in range(1, 6):                                             # mái chìa tầng dưới
        for z in range(1, 6):
            if x in (1, 5) or z in (1, 5):
                g.set(x, 4, z, stairs("spruce_stairs", {1: "east"}.get(x, "west") if x in (1, 5) and z not in (1, 5) else ("south" if z == 1 else "north")))
    # trục và cánh quạt gió ở mặt trước (z=0)
    g.fill(3, 5, 1, 3, 5, 1, "minecraft:oak_log[axis=z]")
    g.set(3, 5, 0, "minecraft:oak_log[axis=z]")
    for x in (0, 1, 2, 4, 5, 6):
        g.set(x, 5, 0, "minecraft:oak_fence")
    for y in (2, 3, 4, 6, 7, 8):
        g.set(3, y, 0, "minecraft:oak_fence")
    for (x0, x1, y0, y1) in ((4, 5, 6, 8), (4, 6, 3, 4), (1, 2, 2, 4), (0, 2, 6, 7)):
        for x in range(x0, x1 + 1):
            for y in range(y0, y1 + 1):
                g.set(x, y, 0, "minecraft:white_wool")
    # sân: bao lúa, rơm, thùng, đèn
    for x, y, z in ((5, 0, 0), (6, 0, 0), (6, 0, 1), (6, 1, 0)):
        g.set(x, y, z, "minecraft:hay_block")
    g.set(0, 0, 1, "minecraft:composter[level=8]")
    g.set(0, 0, 2, "minecraft:composter[level=8]")
    g.set(6, 0, 4, "minecraft:barrel[facing=up]")
    g.set(0, 0, 5, "minecraft:oak_fence")
    g.set(0, 1, 5, "minecraft:lantern[hanging=false]")
    return g


def lumber_camp_small():
    """Bãi gỗ gọn (5x5x5): hàng rào, cổng có cờ xanh, giàn cẩu treo cưa trên lõi (2,0,2), đống gỗ, bàn cưa."""
    g = Grid(5, 5, 5)
    for x in range(5):
        for z in range(5):
            k = (x * 3 + z * 5) % 7
            g.set(x, -1, z, "minecraft:podzol" if k == 0 else ("minecraft:coarse_dirt" if k < 3 else "minecraft:dirt_path"))
    for x in range(5):
        if x != 2:
            g.set(x, 0, 0, "minecraft:oak_fence")
        g.set(x, 0, 4, "minecraft:oak_fence")
    for z in range(1, 4):
        g.set(0, 0, z, "minecraft:oak_fence")
        g.set(4, 0, z, "minecraft:oak_fence")
    for x, z in ((0, 0), (4, 0), (0, 4), (4, 4)):
        g.fill(x, 0, z, x, 1, z, "minecraft:spruce_log[axis=y]")
        g.set(x, 2, z, "minecraft:lantern[hanging=false]")
    for x in (1, 3):                                                  # cổng
        g.fill(x, 0, 0, x, 2, 0, "minecraft:stripped_spruce_log[axis=y]")
        g.set(x, 3, 0, "minecraft:blue_wool")
    g.set(2, 2, 0, "minecraft:spruce_log[axis=x]")
    for x in (1, 3):                                                  # giàn cẩu quanh lõi
        g.fill(x, 0, 2, x, 3, 2, "minecraft:spruce_log[axis=y]")
    g.fill(1, 4, 2, 3, 4, 2, "minecraft:spruce_log[axis=x]")
    g.set(2, 3, 2, "minecraft:chain[axis=y]")
    g.set(2, 2, 2, "minecraft:chain[axis=y]")
    g.set(2, 1, 2, "minecraft:iron_bars")
    for z in (3, 4):                                                  # đống gỗ
        for y in range(2):
            g.set(3, y, z, "minecraft:oak_log[axis=x]" if (y + z) % 2 else "minecraft:spruce_log[axis=x]")
            g.set(4, y, z, "minecraft:oak_log[axis=x]" if (y + z) % 2 == 0 else "minecraft:spruce_log[axis=x]")
    g.set(4, 2, 3, "minecraft:stripped_oak_log[axis=x]")
    g.set(1, 0, 3, "minecraft:stonecutter[facing=east]")              # bàn cưa
    g.set(1, 0, 1, "minecraft:crafting_table")
    g.set(3, 0, 1, "minecraft:barrel[facing=up]")
    return g


def mining_camp_small():
    """Trại đào mỏ gọn (5x5x5): gò đá có quặng ở phía sau, cửa hầm chống gỗ, đèn, thùng, rương."""
    g = Grid(5, 5, 5)
    for x in range(5):
        for z in range(5):
            g.set(x, -1, z, "minecraft:coarse_dirt" if (x + z) % 3 else "minecraft:gravel")
    for z in range(0, 3):
        g.set(2, -1, z, "minecraft:dirt_path")
    for x in range(5):                                                # gò đá phía sau (z=3..4), hầm ở giữa
        for z in (3, 4):
            top = 3 + (x % 2 == 0) * (z == 4)
            for y in range(0, top):
                if x == 2 and z == 3 and y < 2:
                    continue
                g.set(x, y, z, ("minecraft:cobblestone", "minecraft:andesite", "minecraft:stone")[(x + y + z) % 3])
    for (x, y, z, ore) in ((0, 1, 3, "gold_ore"), (4, 2, 3, "iron_ore"), (1, 2, 4, "coal_ore"), (3, 1, 4, "gold_ore")):
        g.set(x, y, z, "minecraft:" + ore)
    for x in (1, 3):                                                  # khung chống cửa hầm
        g.fill(x, 0, 2, x, 2, 2, "minecraft:spruce_log[axis=y]")
    g.fill(1, 3, 2, 3, 3, 2, "minecraft:spruce_log[axis=x]")
    g.set(2, 2, 2, "minecraft:lantern[hanging=true]")
    g.set(0, 0, 0, "minecraft:barrel[facing=up]")
    g.set(4, 0, 0, "minecraft:chest[facing=west,type=single]")
    g.set(0, 0, 2, "minecraft:cobblestone")
    g.set(4, 0, 2, "minecraft:cobblestone")
    g.set(4, 1, 2, "minecraft:cobblestone_slab[type=bottom]")
    return g


def town_center_small():
    """Town Center gọn kiểu Reign of Nether (11x10x11): nhà khung gỗ - vữa chữ thập, hai mái chái giao nhau, cửa chính ở đầu hồi
    phía trước (-z) có bậc thềm + cờ đỏ. Lõi ở (5,0,5) giữa sảnh."""
    g = Grid(11, 10, 11)
    LOG = "minecraft:spruce_log"
    PLASTER = "minecraft:calcite"
    A = (1, 9, 3, 7)      # cánh ngang (x0, x1, z0, z1)
    B = (3, 7, 1, 9)      # cánh dọc, nhô ra phía trước
    C = 5

    def inrect(r, x, z):
        return r[0] <= x <= r[1] and r[2] <= z <= r[3]

    def inH(x, z):
        return inrect(A, x, z) or inrect(B, x, z)

    def roof(x, z):
        ha = 8 - abs(z - C) if (0 <= x <= 10 and 2 <= z <= 8) else -1
        hb = 8 - abs(x - C) if (2 <= x <= 8 and 0 <= z <= 10) else -1
        return ha, hb

    for x in range(11):                                               # sân đất
        for z in range(11):
            k = (x * 7 + z * 3) % 11
            if k == 0:
                g.set(x, -1, z, "minecraft:coarse_dirt")
            elif k == 1:
                g.set(x, -1, z, "minecraft:podzol")
    for z in range(0, 2):
        for x in range(4, 7):
            g.set(x, -1, z, "minecraft:dirt_path")
    per = set()
    for x in range(11):                                               # nền + sàn
        for z in range(11):
            if not inH(x, z):
                continue
            edge = not (inH(x - 1, z) and inH(x + 1, z) and inH(x, z - 1) and inH(x, z + 1))
            if edge:
                per.add((x, z))
            g.set(x, -1, z, "minecraft:stone_bricks")
            g.set(x, 0, z, "minecraft:stone_bricks" if edge else "minecraft:spruce_planks")
    for (x, z) in sorted(per):                                        # tường
        ns = (not inH(x, z - 1)) or (not inH(x, z + 1))
        ew = (not inH(x - 1, z)) or (not inH(x + 1, z))
        ha, hb = roof(x, z)
        top = max(ha, hb) - 1
        corner = ns and ew
        post = corner or (ns and not ew and x % 2 == 1) or (ew and not ns and z % 2 == 1)
        door = (z == B[2] and 4 <= x <= 6)
        for y in range(1, top + 1):
            if door and y <= 3:
                continue
            if post:
                g.set(x, y, z, f"{LOG}[axis=y]")
            elif y == 1:
                g.set(x, y, z, "minecraft:stone_bricks")
            elif y == 4:
                g.set(x, y, z, f"{LOG}[axis=x]" if ns else f"{LOG}[axis=z]")
            elif y == 3 and (x + z) % 2 == 0 and top >= 4:
                g.set(x, y, z, "minecraft:glass_pane")
            else:
                g.set(x, y, z, PLASTER)
    for x in (3, 7):                                                  # cờ đỏ hai bên cửa
        for y in (2, 3):
            g.set(x, y, 0, "minecraft:red_wool")
    for x in (3, 7):                                                  # trụ cổng + đèn
        g.fill(x, 0, 0, x, 3, 0, f"{LOG}[axis=y]")
        g.set(x, 4, 0, "minecraft:lantern[hanging=false]")
    g.set(5, 4, 1, f"{LOG}[axis=x]")
    for x in range(4, 7):                                             # bậc thềm
        g.set(x, 0, 0, "minecraft:stone_brick_stairs[facing=south,half=bottom,shape=straight]")
    for z in range(2, 9):                                             # mái: lấy mái cao hơn của hai chái
        for x in range(0, 11):
            ha, hb = roof(x, z)
            if z in (0, 1, 9, 10):
                pass
            h = max(ha, hb)
            if h < 5:
                continue
            if ha >= hb:
                if z == C:
                    g.set(x, h, z, "minecraft:oak_planks"); g.set(x, h + 1, z, "minecraft:oak_slab[type=bottom]")
                else:
                    g.set(x, h, z, stairs("oak_stairs", "south" if z < C else "north"))
            else:
                if x == C:
                    g.set(x, h, z, "minecraft:oak_planks"); g.set(x, h + 1, z, "minecraft:oak_slab[type=bottom]")
                else:
                    g.set(x, h, z, stairs("oak_stairs", "east" if x < C else "west"))
    for z in (0, 1, 9, 10):                                           # đoạn mái chái dọc nhô ra trước/sau
        for x in range(2, 9):
            h = 8 - abs(x - C)
            if h < 5:
                continue
            if x == C:
                g.set(x, h, z, "minecraft:oak_planks"); g.set(x, h + 1, z, "minecraft:oak_slab[type=bottom]")
            else:
                g.set(x, h, z, stairs("oak_stairs", "east" if x < C else "west"))
    g.set(9, 1, 9 - 0, "minecraft:hay_block") if not inH(9, 9) else None
    g.set(1, 0, 1, "minecraft:barrel[facing=up]")
    g.set(9, 0, 1, "minecraft:hay_block")
    return g


def town_center():
    """Town Center kiểu AoE2 (21x15x21): nhà khung gỗ - vữa hình chữ thập (hai cánh giao nhau, mái chái chéo mái),
    mái ván gỗ, cửa chính ở đầu hồi cánh trước có cầu thang + cờ đỏ, hai chái mở có cột gỗ ở hai góc lõm phía trước.
    Lõi ở (10,0,10) giữa sảnh. Mặt trước là -z."""
    g = Grid(21, 15, 21)
    LOG = "minecraft:spruce_log"
    PLASTER = "minecraft:calcite"
    ROOF = "oak"
    A = (2, 18, 9, 15)       # cánh ngang (x0,x1,z0,z1) - tường
    B = (7, 13, 4, 18)       # cánh dọc, nhô ra phía trước
    CX, CZ = 10, 12          # đường sống mái cánh B (x) và cánh A (z)

    def inrect(r, x, z):
        return r[0] <= x <= r[1] and r[2] <= z <= r[3]

    def inH(x, z):
        return inrect(A, x, z) or inrect(B, x, z)

    def roof_h(x, z):
        ha = 9 + 4 - abs(z - CZ) if (1 <= x <= 19 and 8 <= z <= 16) else -1
        hb = 9 + 4 - abs(x - CX) if (6 <= x <= 14 and 3 <= z <= 19) else -1
        return ha, hb

    # --- sân: đường đất tới cầu thang, vài mảng đất
    for x in range(21):
        for z in range(21):
            k = (x * 7 + z * 3) % 11
            if k == 0:
                g.set(x, -1, z, "minecraft:coarse_dirt")
            elif k == 1:
                g.set(x, -1, z, "minecraft:podzol")
    for z in range(0, 4):
        for x in range(8, 13):
            g.set(x, -1, z, "minecraft:dirt_path")
    # --- bệ nền (y0) và sàn
    per = set()
    for x in range(21):
        for z in range(21):
            if not inH(x, z):
                continue
            edge = not (inH(x - 1, z) and inH(x + 1, z) and inH(x, z - 1) and inH(x, z + 1))
            if edge:
                per.add((x, z))
            g.set(x, -1, z, "minecraft:stone_bricks")
            g.set(x, 0, z, "minecraft:stone_bricks" if edge else "minecraft:spruce_planks")
    # --- tường: cao tới sát mái, dầm sàn tầng 2 ở y5
    for (x, z) in sorted(per):
        ns = (not inH(x, z - 1)) or (not inH(x, z + 1))
        ew = (not inH(x - 1, z)) or (not inH(x + 1, z))
        ha, hb = roof_h(x, z)
        top = max(ha, hb) - 1
        post = (ns and ew) or (ns and not ew and x % 4 == 2) or (ew and not ns and z % 4 == 0)
        door = (z == B[2] and 9 <= x <= 11)
        if z == B[2] and x == CX:
            post = False
        for y in range(1, top + 1):
            if door and y <= 4:
                continue
            if post:
                g.set(x, y, z, f"{LOG}[axis=y]")
            elif y == 5:
                g.set(x, y, z, f"{LOG}[axis=x]" if ns else f"{LOG}[axis=z]")
            elif y == 1:
                g.set(x, y, z, "minecraft:stone_bricks")
            else:
                g.set(x, y, z, PLASTER)
        if z == B[2] and x == CX:                                 # cột giữa đầu hồi phía trên cửa
            for y in range(5, top + 1):
                g.set(x, y, z, f"{LOG}[axis=y]")
        if door:
            g.set(x, 4, z, "minecraft:dark_oak_planks")
        # cửa sổ: tầng 1 (y3) và tầng 2 (y7) giữa các cột
        if not post and not door:
            if ns and not ew and x % 4 == 0:
                for y in (3, 7):
                    if y <= top - 1:
                        g.set(x, y, z, "minecraft:glass_pane[east=true,west=true]")
            if ew and not ns and z % 4 == 2:
                for y in (3, 7):
                    if y <= top - 1:
                        g.set(x, y, z, "minecraft:glass_pane[north=true,south=true]")
    # --- sàn tầng 2 (y5) trong sảnh
    for x in range(21):
        for z in range(21):
            if inH(x, z) and (x, z) not in per:
                g.set(x, 5, z, "minecraft:spruce_planks")
    # --- mái: hai mái chái giao nhau, lấy độ cao lớn hơn
    for x in range(21):
        for z in range(21):
            ha, hb = roof_h(x, z)
            if ha < 0 and hb < 0:
                continue
            if ha >= hb:
                y = ha
                if z == CZ:
                    g.set(x, y, z, f"minecraft:{ROOF}_planks")
                    g.set(x, y + 1, z, f"minecraft:{ROOF}_slab[type=bottom]")
                else:
                    g.set(x, y, z, stairs(ROOF + "_stairs", "south" if z < CZ else "north"))
                    if hb == ha and x == CX:                       # giao hai sống mái
                        pass
            else:
                y = hb
                if x == CX:
                    g.set(x, y, z, f"minecraft:{ROOF}_planks")
                    g.set(x, y + 1, z, f"minecraft:{ROOF}_slab[type=bottom]")
                else:
                    g.set(x, y, z, stairs(ROOF + "_stairs", "east" if x < CX else "west"))
    g.set(CX, 13, CZ, f"minecraft:{ROOF}_planks")
    g.set(CX, 14, CZ, f"minecraft:{ROOF}_slab[type=bottom]")
    # --- cầu thang trước cửa, cờ đỏ, đèn
    for x in (9, 10, 11):
        g.set(x, 0, 3, stairs("oak_stairs", "south"))
        g.set(x, -1, 3, "minecraft:stone_bricks")
    for x in (8, 12):
        for y in (2, 3, 4):
            g.set(x, y, 3, "minecraft:red_wool")
    for x in (8, 12):
        g.set(x, 1, 3, "minecraft:oak_fence")
        g.set(x, 5, 3, "minecraft:lantern[hanging=true]")
    # --- hai chái mở dọc hai bên cánh trước (trái x 1..6, phải x 14..19; z 1..8), mái dốc lên sát tường cánh B
    for mirror in (False, True):
        def X(x):
            return 20 - x if mirror else x
        for z in range(1, 9):
            for x in range(1, 7):
                g.set(X(x), 3 + (x - 1), z, stairs(ROOF + "_stairs", "west" if mirror else "east"))
        for z in (1, 4, 6, 8):                                     # cột mép ngoài + xà dọc
            g.fill(X(1), 0, z, X(1), 1, z, f"{LOG}[axis=y]")
        for z in range(1, 9):
            g.set(X(1), 2, z, f"{LOG}[axis=z]")
        g.set(X(2), 3, 3, "minecraft:lantern[hanging=true]")
        g.fill(X(6), 0, 1, X(6), 1, 1, f"{LOG}[axis=y]")           # cột trong ở đầu trước
        for x in range(2, 7):
            g.set(X(x), 3 + (x - 1) - 1, 1, f"{LOG}[axis=x]") if x == 6 else None
    # chái trái: thùng, rương, rơm, bánh xe (hàng rào)
    for pos in ((2, 0, 8), (3, 0, 8), (2, 1, 8)):
        g.set(*pos, "minecraft:barrel[facing=up]")
    g.set(4, 0, 8, "minecraft:chest[facing=south]")
    for pos in ((2, 0, 5), (2, 0, 4), (3, 0, 5)):
        g.set(*pos, "minecraft:hay_block")
    g.set(5, 0, 6, "minecraft:oak_fence")
    # chái phải: bàn thợ, đe, thùng
    g.set(16, 0, 8, "minecraft:crafting_table")
    g.set(17, 0, 8, "minecraft:anvil")
    for pos in ((18, 0, 8), (18, 0, 5), (18, 1, 5)):
        g.set(*pos, "minecraft:barrel[facing=up]")
    g.set(15, 0, 5, "minecraft:oak_fence")
    # --- đồ ngoài sân
    for z in (11, 12, 13):
        g.set(0, 0, z, "minecraft:oak_fence")
        g.set(20, 0, z, "minecraft:oak_fence")
    g.set(0, 1, 12, "minecraft:lantern[hanging=false]")
    g.set(20, 1, 12, "minecraft:lantern[hanging=false]")
    for pos in ((0, 0, 15), (0, 0, 16), (0, 1, 15)):
        g.set(*pos, "minecraft:hay_block")
    g.set(20, 0, 16, "minecraft:chest[facing=west]")
    g.set(20, 0, 17, "minecraft:barrel[facing=up]")
    # --- trong sảnh (lõi ở (10,0,10) thay ô sàn y0)
    g.set(5, 1, 12, "minecraft:crafting_table")
    g.set(15, 1, 12, "minecraft:chest[facing=west]")
    for pos in ((4, 1, 14), (5, 1, 14), (15, 1, 14), (10, 1, 17)):
        g.set(*pos, "minecraft:barrel[facing=up]")
    for x, z in ((8, 10), (12, 10), (10, 14)):
        g.set(x, 4, z, "minecraft:lantern[hanging=true]")
    return g


def house_small():
    """Nhà dân (4x5x4): tường thạch cao + cột gỗ vân sam, mái hai dốc, cửa vòm phía trước (-z), màu đội trên xà, lõi ở (2,0,2)."""
    g = Grid(4, 5, 4)
    for x in range(4):
        for z in range(4):
            k = (x * 5 + z * 3) % 7
            g.set(x, -1, z, "minecraft:cobblestone" if k % 3 else "minecraft:mossy_cobblestone")
    for x in range(1, 3):
        for z in range(1, 3):
            g.set(x, 0, z, "minecraft:spruce_planks")
    for x, z in ((0, 0), (3, 0), (0, 3), (3, 3)):                       # cột góc
        g.fill(x, 0, z, x, 2, z, "minecraft:spruce_log[axis=y]")
    for x in range(1, 3):                                              # tường trước / sau
        for y in range(2):
            g.set(x, y, 0, "minecraft:white_wool")
            g.set(x, y, 3, "minecraft:white_wool")
        g.set(x, 2, 0, "minecraft:spruce_planks")
        g.set(x, 2, 3, "minecraft:spruce_planks")
    for z in range(1, 3):                                              # tường hai bên
        for y in range(2):
            g.set(0, y, z, "minecraft:white_wool")
            g.set(3, y, z, "minecraft:white_wool")
        g.set(0, 2, z, "minecraft:spruce_planks")
        g.set(3, 2, z, "minecraft:spruce_planks")
    g.set(2, 0, 0, "minecraft:air"); g.set(2, 1, 0, "minecraft:air")    # cửa vòm
    g.set(2, 2, 0, "minecraft:spruce_log[axis=x]")
    g.set(1, 1, 0, "minecraft:glass_pane[east=true,west=true]")
    g.set(1, 1, 3, "minecraft:glass_pane[east=true,west=true]")
    g.set(0, 1, 1, "minecraft:glass_pane[north=true,south=true]")
    g.set(3, 1, 2, "minecraft:glass_pane[north=true,south=true]")
    g.set(1, 2, 0, "minecraft:blue_wool")                              # màu đội
    g.set(1, 2, 3, "minecraft:blue_wool"); g.set(2, 2, 3, "minecraft:blue_wool")
    # mái hai dốc dọc theo trục x: mép hiên z=0 / z=3, đỉnh là hai bậc z=1 / z=2
    for x in range(4):
        g.set(x, 3, 0, stairs("spruce_stairs", "south"))
        g.set(x, 3, 3, stairs("spruce_stairs", "north"))
        for z in (1, 2):
            g.set(x, 3, z, "minecraft:spruce_planks")
        g.set(x, 4, 1, stairs("spruce_stairs", "south"))
        g.set(x, 4, 2, stairs("spruce_stairs", "north"))
    g.set(1, 1, 2, "minecraft:barrel[facing=up]")
    g.set(1, 2, 1, "minecraft:lantern[hanging=true]")
    return g


def palisade_wall():
    """Tường cọc gỗ (2x4x2, = 1 ô AoE2): thân gỗ vân sam dựng đứng, đầu cọc nhọn bằng hàng rào. Lõi ở (1,0,1)."""
    g = Grid(2, 4, 2)
    for x in range(2):
        for z in range(2):
            log = "minecraft:spruce_log[axis=y]" if (x + z) % 2 == 0 else "minecraft:stripped_spruce_log[axis=y]"
            g.fill(x, 0, z, x, 2, z, log)
            g.set(x, 3, z, "minecraft:spruce_fence")
    return g


def stone_wall():
    """Tường đá (2x5x2, = 1 ô AoE2): gạch đá (lẫn gạch nứt / rêu), nền đá cuội, răng cưa trên đỉnh. Lõi ở (1,0,1)."""
    g = Grid(2, 5, 2)
    for x in range(2):
        for z in range(2):
            g.set(x, -1, z, "minecraft:cobblestone")
            for y in range(4):
                k = (x * 3 + y * 5 + z * 7) % 9
                g.set(x, y, z, "minecraft:cracked_stone_bricks" if k == 0 else "minecraft:mossy_stone_bricks" if k == 4 and y < 2 else "minecraft:stone_bricks")
    g.set(0, 4, 0, "minecraft:stone_brick_wall")
    g.set(1, 4, 1, "minecraft:stone_brick_wall")
    g.set(1, 4, 0, "minecraft:stone_brick_slab[type=bottom]")
    g.set(0, 4, 1, "minecraft:stone_brick_slab[type=bottom]")
    return g


def fortified_wall():
    """Tường kiên cố (2x6x2): chân đá phiến sẫm (deepslate), thân gạch đá có băng chạm khắc, răng cưa cao hơn Stone Wall. Lõi ở (1,0,1)."""
    g = Grid(2, 6, 2)
    for x in range(2):
        for z in range(2):
            g.set(x, -1, z, "minecraft:deepslate_bricks")
            for y in range(5):
                k = (x * 3 + y * 5 + z * 7) % 9
                if y < 2:
                    blk = "minecraft:cracked_deepslate_bricks" if k == 0 else "minecraft:deepslate_bricks"
                elif y == 3:
                    blk = "minecraft:chiseled_stone_bricks"
                else:
                    blk = "minecraft:cracked_stone_bricks" if k == 0 else "minecraft:stone_bricks"
                g.set(x, y, z, blk)
    g.set(0, 5, 0, "minecraft:stone_brick_wall")
    g.set(1, 5, 1, "minecraft:stone_brick_wall")
    g.set(1, 5, 0, "minecraft:stone_brick_slab[type=bottom]")
    g.set(0, 5, 1, "minecraft:stone_brick_slab[type=bottom]")
    return g


def palisade_gate():
    """Cổng gỗ (8x7x2, v290: rộng 4 ô, cao 4 ô): hai trụ gỗ vân sam (x 0..1 và 6..7) có đầu nhọn, xà ngang, cánh cổng ván (x 2..5, y 0..3). Lõi ở (4,0,1) nằm trong lối đi (không va chạm)."""
    g = Grid(8, 7, 2)
    for x in (0, 1, 6, 7):
        for z in range(2):
            log = "minecraft:spruce_log[axis=y]" if (x + z) % 2 == 0 else "minecraft:stripped_spruce_log[axis=y]"
            g.fill(x, 0, z, x, 5, z, log)
            g.set(x, 6, z, "minecraft:spruce_fence")
    for x in (2, 3, 4, 5):
        for z in range(2):
            g.set(x, 4, z, "minecraft:spruce_log[axis=x]")
            g.set(x, 5, z, "minecraft:spruce_planks")
            g.set(x, 6, z, "minecraft:spruce_fence")
            for y in range(4):
                g.set(x, y, z, "minecraft:spruce_planks")
    return g


def stone_gate():
    """Cổng đá (8x8x2, v290: rộng 4 ô, cao 4 ô): hai tháp cổng gạch đá (x 0..1 và 6..7) có răng cưa, vòm trên lối đi, chấn song sắt (x 2..5, y 0..3). Lõi ở (4,0,1) nằm trong lối đi (không va chạm)."""
    g = Grid(8, 8, 2)
    for x in (0, 1, 6, 7):
        for z in range(2):
            g.set(x, -1, z, "minecraft:cobblestone")
            for y in range(7):
                k = (x * 3 + y * 5 + z * 7) % 9
                g.set(x, y, z, "minecraft:cracked_stone_bricks" if k == 0 else "minecraft:mossy_stone_bricks" if k == 4 and y < 2 else "minecraft:stone_bricks")
            if (x + z) % 2 == 0:
                g.set(x, 7, z, "minecraft:stone_brick_wall")
            else:
                g.set(x, 7, z, "minecraft:stone_brick_slab[type=bottom]")
    for x in (2, 3, 4, 5):
        for z in range(2):
            g.set(x, -1, z, "minecraft:cobblestone")
            for y in range(4):
                g.set(x, y, z, "minecraft:iron_bars[east=true,west=true]")
            for y in range(4, 7):
                g.set(x, y, z, "minecraft:stone_bricks")
            g.set(x, 7, z, "minecraft:stone_brick_wall" if z == 0 else "minecraft:stone_brick_slab[type=bottom]")
    return g


# Kích thước thu nhỏ (w, h, d) kiểu Reign of Nether: công trình gọn, đỡ tốn diện tích. Bản vẽ gốc (cỡ AoE2 lớn) được thu nhỏ bằng shrink().
TARGET = {"lumber_camp": (5, 5, 5), "mining_camp": (5, 5, 5), "mill": (5, 7, 5), "town_center": (11, 10, 11),
          "barracks": (9, 8, 11), "archery_range": (11, 9, 9), "stable": (9, 7, 7)}


def small(bid, fn):
    return lambda: shrink(fn(), *TARGET[bid])


# id, tên, hàm, lõi (AreaKind), màu lõi, icon trên mặt lõi, chi phí (food, wood, gold, stone), tick/lớp, công thức
BUILDINGS = [
    ("lumber_camp", "Lumber Camp", lumber_camp_small, "LUMBER_CAMP", (86, 140, 62), "wood", (0, 100, 0, 0), 50,
     ["tag:minecraft:logs", "tag:minecraft:planks", "minecraft:iron_axe"]),
    ("mining_camp", "Mining Camp", mining_camp_small, "MINING_CAMP", (150, 150, 158), "gold", (0, 100, 0, 0), 50,
     ["minecraft:cobblestone", "tag:minecraft:planks", "minecraft:iron_pickaxe"]),
    ("mill", "Mill", small("mill", mill), "MILL", (214, 190, 70), "food", (0, 100, 0, 0), 50,
     ["minecraft:wheat", "tag:minecraft:planks", "minecraft:stick"]),
    ("town_center", "Town Center", town_center_small, "TOWN_CENTER", (200, 60, 50), "food", (0, 275, 0, 100), 60,
     ["minecraft:stone_bricks", "tag:minecraft:planks", "minecraft:iron_ingot", "minecraft:red_wool"]),
    ("house", "House", house_small, "HOUSE", (200, 150, 96), "house", (0, 25, 0, 0), 30,
     ["tag:minecraft:planks", "tag:minecraft:logs", "minecraft:white_wool"]),
    ("blacksmith", "Blacksmith", blacksmith, "BLACKSMITH", (110, 118, 130), "anvil", (0, 150, 0, 0), 50,
     ["minecraft:stone_bricks", "tag:minecraft:planks", "minecraft:iron_ingot", "minecraft:anvil"]),
    ("market", "Market", market, "MARKET", (214, 170, 60), "coin", (0, 175, 0, 0), 50,
     ["tag:minecraft:planks", "minecraft:gold_ingot", "minecraft:barrel", "minecraft:emerald"]),
    ("monastery", "Monastery", monastery, "MONASTERY", (122, 134, 170), "cross", (0, 0, 0, 175), 60, ["minecraft:stone_bricks", "minecraft:gold_ingot", "minecraft:book", "minecraft:lectern"]),
    ("xenon_hospital", "Xenon Hospital", xenon_hospital, "XENON_HOSPITAL", (196, 70, 70), "cross", (0, 150, 0, 50), 45,
     ["minecraft:quartz_block", "minecraft:red_nether_bricks", "minecraft:white_bed", "minecraft:golden_apple"]),
    ("siege_workshop", "Siege Workshop", siege_workshop, "SIEGE_WORKSHOP", (120, 84, 52), "gear", (0, 200, 0, 0), 55,
     ["tag:minecraft:planks", "minecraft:dark_oak_log", "minecraft:iron_ingot", "minecraft:piston"]),
    ("castle", "Castle", castle, "CASTLE", (150, 150, 158), "castle", (0, 0, 0, 650), 80,
     ["minecraft:stone_bricks", "minecraft:iron_ingot", "minecraft:blue_banner", "minecraft:crossbow"]),
    ("watch_tower", "Watch Tower", watch_tower, "WATCH_TOWER", (150, 150, 158), "tower", (0, 35, 0, 125), 60,
     ["minecraft:stone_bricks", "tag:minecraft:planks", "minecraft:vine", "minecraft:bow"]),
    ("guard_tower", "Guard Tower", guard_tower, "GUARD_TOWER", (120, 120, 130), "tower", (0, 35, 0, 125), 60,
     ["minecraft:stone_bricks", "minecraft:dark_oak_planks", "minecraft:iron_ingot", "minecraft:bow"]),
    ("keep", "Keep", keep, "KEEP", (110, 110, 122), "tower", (0, 35, 0, 125), 70,
     ["minecraft:stone_bricks", "minecraft:iron_ingot", "minecraft:blue_banner", "minecraft:arrow"]),
    ("bombard_tower", "Bombard Tower", bombard_tower, "BOMBARD_TOWER", (84, 88, 96), "tower", (0, 0, 100, 125), 60,
     ["minecraft:stone_bricks", "minecraft:gunpowder", "minecraft:iron_block", "minecraft:gold_ingot"]),
    ("university", "University", university, "UNIVERSITY", (96, 132, 188), "book", (0, 200, 0, 0), 50,
     ["minecraft:stone_bricks", "tag:minecraft:planks", "minecraft:bookshelf", "minecraft:book"]),
    ("barracks", "Barracks", small("barracks", barracks), "BARRACKS", (61, 99, 184), "sword", (0, 175, 0, 0), 60,
     ["minecraft:stone_bricks", "tag:minecraft:planks", "minecraft:iron_sword"]),
    ("archery_range", "Archery Range", small("archery_range", archery_range), "ARCHERY_RANGE", (214, 184, 58), "bow", (0, 175, 0, 0), 60,
     ["minecraft:hay_block", "tag:minecraft:planks", "minecraft:bow"]),
    ("stable", "Stable", small("stable", stable), "STABLE", (139, 77, 184), "horse", (0, 175, 0, 0), 60,
     ["minecraft:hay_block", "tag:minecraft:planks", "minecraft:leather"]),
    # Tường (AoE2 DE, CHƯA kiểm chứng: Palisade 2 gỗ / ô, Stone Wall 5 đá / ô). Một đoạn 2x2 block = 1 ô AoE2; kéo thả để đặt cả dãy.
    ("palisade_wall", "Palisade Wall", palisade_wall, "PALISADE_WALL", (150, 108, 62), None, (0, 2, 0, 0), 30,
     ["tag:minecraft:logs", "minecraft:stick"]),
    ("stone_wall", "Stone Wall", stone_wall, "STONE_WALL", (150, 150, 158), None, (0, 0, 0, 5), 32,
     ["minecraft:stone_bricks", "minecraft:cobblestone"]),
    ("fortified_wall", "Fortified Wall", fortified_wall, "FORTIFIED_WALL", (112, 114, 124), None, (0, 0, 0, 5), 32,
     ["minecraft:deepslate_bricks", "minecraft:stone_bricks"]),
    # Cổng (v125; AoE2 DE: Palisade Gate 30 gỗ, Gate 30 đá, CHƯA kiểm chứng). Mở cho quân mình, đóng khi địch lại gần (GateLogic).
    ("palisade_gate", "Palisade Gate", palisade_gate, "PALISADE_GATE", (150, 108, 62), None, (0, 30, 0, 0), 30,
     ["tag:minecraft:logs", "minecraft:stick", "minecraft:iron_ingot"]),
    ("stone_gate", "Stone Gate", stone_gate, "STONE_GATE", (150, 150, 158), None, (0, 0, 0, 30), 32,
     ["minecraft:stone_bricks", "minecraft:iron_bars"]),
    # v414 Dock (tools/dock_building.py; bản Châu Á ghi bởi dock_building.write trong main). AoE2: 150 gỗ.
    ("dock", "Dock", lambda: __import__("dock_building").europe(), "DOCK", (120, 86, 52), None, (0, 150, 0, 0), 50,
     ["tag:minecraft:planks", "minecraft:spruce_log", "minecraft:iron_ingot", "tag:minecraft:boats"]),
]


def bname(s):
    return s.split("[")[0].split(":")[1]


def write_json():
    os.makedirs(os.path.join(DATA, "buildings"), exist_ok=True)
    for bid, name, fn, core, color, icon, cost, ticks, recipe in BUILDINGS:
        g = fn()
        palette = sorted({v for v in g.b.values()})
        idx = {p: i for i, p in enumerate(palette)}
        blocks = [[x, y, z, idx[v]] for (x, y, z), v in sorted(g.b.items(), key=lambda kv: (kv[0][1], kv[0][0], kv[0][2]))]
        with open(os.path.join(DATA, "buildings", bid + ".json"), "w", encoding="utf-8") as f:
            json.dump({"size": [g.w, g.h, g.d], "palette": palette, "blocks": blocks}, f)
            f.write("\n")


def write_asia_json():
    """Bộ kiến trúc châu Á (asian_buildings.py): <id>_asia.json cùng kích thước với bản chung; civ Japanese / Chinese / Mongols dùng (BuildingTemplate.variantOf)."""
    from asian_buildings import ASIA
    base = {b[0]: b[2]() for b in BUILDINGS}
    for bid, fn in ASIA.items():
        g = fn()
        assert (g.w, g.h, g.d) == (base[bid].w, base[bid].h, base[bid].d), (bid, (g.w, g.h, g.d))
        palette = sorted({v for v in g.b.values()})
        idx = {p: i for i, p in enumerate(palette)}
        blocks = [[x, y, z, idx[v]] for (x, y, z), v in sorted(g.b.items(), key=lambda kv: (kv[0][1], kv[0][0], kv[0][2]))]
        with open(os.path.join(DATA, "buildings", bid + "_asia.json"), "w", encoding="utf-8") as f:
            json.dump({"size": [g.w, g.h, g.d], "palette": palette, "blocks": blocks}, f)
            f.write("\n")


def write_nomad_json():
    """Bộ kiến trúc Nomad (nomad_buildings.py): <id>_nomad.json cùng kích thước với bản chung; civ Nomad dùng (BuildingTemplate.variantOf)."""
    from nomad_buildings import NOMAD
    base = {b[0]: b[2]() for b in BUILDINGS}
    for bid, fn in NOMAD.items():
        g = fn()
        assert (g.w, g.h, g.d) == (base[bid].w, base[bid].h, base[bid].d), (bid, (g.w, g.h, g.d))
        palette = sorted({v for v in g.b.values()})
        idx = {p: i for i, p in enumerate(palette)}
        blocks = [[x, y, z, idx[v]] for (x, y, z), v in sorted(g.b.items(), key=lambda kv: (kv[0][1], kv[0][0], kv[0][2]))]
        with open(os.path.join(DATA, "buildings", bid + "_nomad.json"), "w", encoding="utf-8") as f:
            json.dump({"size": [g.w, g.h, g.d], "palette": palette, "blocks": blocks}, f)
            f.write("\n")


def write_java():
    rows = []
    for bid, name, fn, core, color, icon, cost, ticks, recipe in BUILDINGS:
        g = fn()
        rows.append(f'    {bid.upper()}("{bid}", {g.w}, {g.h}, {g.d}, AreaKind.{core}, {cost[0]}, {cost[1]}, {cost[2]}, {cost[3]}, {ticks})')
    src = f'''package com.aoe2mod.building;

import com.aoe2mod.economy.AreaKind;

/** SINH TỰ ĐỘNG bởi tools/gen_buildings.py - đừng sửa tay. Lõi công trình luôn nằm ở giữa mặt nền (ô giữa, y=0). */
public enum Building {{
{",\n".join(rows)};

    public final String id;
    public final int width, height, depth;
    public final AreaKind core;
    public final int food, wood, gold, stone;
    public final int layerTicks;

    Building(String id, int width, int height, int depth, AreaKind core, int food, int wood, int gold, int stone, int layerTicks) {{
        this.id = id;
        this.width = width;
        this.height = height;
        this.depth = depth;
        this.core = core;
        this.food = food;
        this.wood = wood;
        this.gold = gold;
        this.stone = stone;
        this.layerTicks = layerTicks;
    }}

    public static Building byId(String id) {{
        for (Building b : values()) if (b.id.equals(id)) return b;
        return null;
    }}

    /** Đoạn tường: đặt bằng kéo thả thành một dãy (xem RtsPlacement). */
    public boolean isWall() {{ return core.isWall(); }}
}}
'''
    os.makedirs(os.path.dirname(JAVA), exist_ok=True)
    with open(JAVA, "w", encoding="utf-8") as f:
        f.write(src)


# ------------------------------------------------------------------------------ preview isometric
def scene(g):
    cells = dict(g.b)
    cells[(g.w // 2, 0, g.d // 2)] = "minecraft:core"
    return cells


def make_icon(g):
    import block_render
    im = block_render.render(scene(g), (g.w, g.h, g.d), scale=16, ground=False, bg=((0, 0, 0), (0, 0, 0)))
    arr = im.convert("RGBA")
    px = arr.load()
    for y in range(arr.height):                              # bỏ nền
        for x in range(arr.width):
            r, gg, b, a = px[x, y]
            if (r, gg, b) == (0, 0, 0):
                px[x, y] = (0, 0, 0, 0)
    bbox = arr.getbbox()
    arr = arr.crop(bbox)
    s = min(15 / arr.width, 15 / arr.height)
    arr = arr.resize((max(1, int(arr.width * s)), max(1, int(arr.height * s))), Image.LANCZOS)
    out = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    out.alpha_composite(arr, ((16 - arr.width) // 2, (16 - arr.height) // 2))
    return out


def make_hd_icon(g, size=32):
    """Biểu tượng rõ nét (size x size) của công trình cho menu xây của dân làng: render isometric, cắt sát, viền tối mảnh."""
    import block_render
    from PIL import ImageFilter
    im = block_render.render(scene(g), (g.w, g.h, g.d), scale=30, ground=False, bg=((0, 0, 0), (0, 0, 0))).convert("RGBA")
    px = im.load()
    for y in range(im.height):
        for x in range(im.width):
            if px[x, y][:3] == (0, 0, 0):
                px[x, y] = (0, 0, 0, 0)
    im = im.crop(im.getbbox())
    inner = size - 4
    s = min(inner / im.width, inner / im.height)
    im = im.resize((max(1, round(im.width * s)), max(1, round(im.height * s))), Image.LANCZOS)
    out = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    ox, oy = (size - im.width) // 2, size - 2 - im.height if im.height < inner else (size - im.height) // 2
    out.alpha_composite(im, (ox, oy))
    alpha = out.getchannel("A").point(lambda a: 255 if a > 40 else 0)
    edge = alpha.filter(ImageFilter.MaxFilter(3))
    outline = Image.new("RGBA", (size, size), (18, 10, 4, 235))
    outline.putalpha(edge)
    res = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    res.alpha_composite(outline)
    res.alpha_composite(out)
    return res


def preview(path, yaw=142, ids=None, scale=40):
    import block_render
    sel = [b for b in BUILDINGS if ids is None or b[0] in ids]
    ims = [block_render.render(scene(b[2]()), (b[2]().w, b[2]().h, b[2]().d), scale=scale, yaw=yaw) for b in sel]
    W = sum(i.width for i in ims) + 20 * (len(ims) + 1)
    H = max(i.height for i in ims) + 40
    sheet = Image.new("RGBA", (W, H), (30, 34, 40, 255))
    x = 20
    for im in ims:
        sheet.alpha_composite(im, (x, 20))
        x += im.width + 20
    sheet.save(path)


def wj(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        json.dump(obj, f, ensure_ascii=False, indent=2); f.write("\n")


def make_site_assets():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 255))
    for y in range(16):
        for x in range(16):
            plank = (150, 118, 70) if (y // 4) % 2 == 0 else (128, 98, 56)
            img.putpixel((x, y), plank + (255,))
    for i in range(16):
        for (x, y) in ((i, 0), (i, 15), (0, i), (15, i), (i, i), (15 - i, i)):
            img.putpixel((x, y), (86, 62, 34, 255))
    os.makedirs(os.path.join(ASSETS, "textures", "block"), exist_ok=True)
    img.save(os.path.join(ASSETS, "textures", "block", "construction_site.png"))
    wj(os.path.join(ASSETS, "blockstates", "construction_site.json"), {"variants": {"": {"model": "aoe2:block/construction_site"}}})
    wj(os.path.join(ASSETS, "models", "block", "construction_site.json"), {
        "parent": "minecraft:block/cube_all", "textures": {"all": "aoe2:block/construction_site"}})


def main():
    write_json()
    write_asia_json()
    write_nomad_json()
    import chinese_castle
    chinese_castle.write(DATA)
    import dock_building          # v414: Dock (Châu Âu + Châu Á)
    dock_building.write(DATA)
    write_java()
    lang_p = os.path.join(ASSETS, "lang", "en_us.json")
    lang = json.load(open(lang_p, encoding="utf-8"))
    for bid, name, fn, core, color, icon, cost, ticks, recipe in BUILDINGS:
        make_icon(fn()).save(os.path.join(ASSETS, "textures", "item", bid + ".png"))
        os.makedirs(os.path.join(ASSETS, "textures", "gui", "building"), exist_ok=True)
        make_hd_icon(fn()).save(os.path.join(ASSETS, "textures", "gui", "building", bid + ".png"))
        wj(os.path.join(ASSETS, "models", "item", bid + ".json"), {"parent": "minecraft:item/generated", "textures": {"layer0": f"aoe2:item/{bid}"}})
        lang[f"item.aoe2.{bid}"] = name
        wj(os.path.join(DATA, "recipes", bid + ".json"), {
            "type": "minecraft:crafting_shapeless", "category": "misc",
            "ingredients": [({"tag": r[4:]} if r.startswith("tag:") else {"item": r}) for r in recipe],
            "result": {"item": f"aoe2:{bid}"}})
    make_site_assets()
    lang.update({
        "block.aoe2.construction_site": "Construction Site",
        "message.aoe2.building.face": "Aim at the top of a block to place a building.",
        "message.aoe2.building.blocked": "Something is in the way of this building.",
        "message.aoe2.building.overlap": "Another building is already here.",
        "message.aoe2.building.water": "A building cannot be placed on or in water.",
        "message.aoe2.building.steep": "The ground here is too uneven.",
        "message.aoe2.building.height": "Not enough room above to build here.",
        "message.aoe2.building.site": "Another construction site is too close.",
        "message.aoe2.building.cost": "Not enough resources. Cost: %s",
        "message.aoe2.building.started": "Construction started. Stay out of the footprint.",
        "message.aoe2.building.waiting": "Move away from the construction site so building can continue.",
        "message.aoe2.building.destroyed": "Your %s was destroyed!",
        "message.aoe2.building.cancelled": "Construction cancelled. Resources refunded.",
        "message.aoe2.building.timeout": "Construction cancelled because the site stayed blocked. Resources refunded.",
        "tooltip.aoe2.building.cost": "Cost: %s",
        "tooltip.aoe2.building.hint": "Aim at the ground and use. Rotates to face you.",
        "gui.aoe2.command.place_wall": "Click to start the wall, click again to finish. Right click cancels.",
        "gui.aoe2.command.wall_end": "Click to finish the wall (%s segments). Right click cancels."})
    with open(lang_p, "w", encoding="utf-8") as f:
        json.dump(lang, f, ensure_ascii=False, indent=2); f.write("\n")
    print("ok: buildings")


if __name__ == "__main__":
    if len(sys.argv) > 2 and sys.argv[1] == "--preview":
        preview(sys.argv[2], ids=sys.argv[3].split(",") if len(sys.argv) > 3 else None)
    else:
        main()
