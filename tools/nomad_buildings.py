"""Bộ kiến trúc Nomad (Pillager): lều da, trại gỗ thô, xương và sọ. 13 công trình cùng kích thước và cùng vị trí lõi với bản chung
(Great Tent = town_center, Tent = house, Loot Market = mill, War Camp = barracks, Beast Pen = stable, Shaman Hut = university,
Siege Camp = siege_workshop, Forge Tent = blacksmith, Outpost bậc 1/2/3 = watch_tower/guard_tower/keep).
Mặt trước là z=0; lõi ở giữa nền (w//2, 0, d//2) và luôn để trống. Màu đội: blue_wool (PlayerColor.recolor).
Dùng bởi gen_buildings.write_nomad_json -> data/aoe2/buildings/<id>_nomad.json."""
from bgrid import Grid

LOG = "minecraft:spruce_log[axis=y]"
LOG_X = "minecraft:spruce_log[axis=x]"
LOG_Z = "minecraft:spruce_log[axis=z]"
DARK = "minecraft:dark_oak_planks"
PLANK = "minecraft:spruce_planks"
FENCE = "minecraft:spruce_fence"
SLAB = "minecraft:spruce_slab[type=bottom]"
HIDE = "minecraft:brown_wool"
HIDE2 = "minecraft:red_terracotta"
GREY = "minecraft:gray_wool"
BONE = "minecraft:bone_block[axis=y]"
SKULL = "minecraft:skeleton_skull[rotation=0]"
STONE = "minecraft:cobblestone"
STONE2 = "minecraft:stone_bricks"
HAY = "minecraft:hay_block[axis=y]"
CHAIN = "minecraft:chain[axis=y]"
LANTERN = "minecraft:lantern[hanging=false]"
LANTERN_H = "minecraft:lantern[hanging=true]"
TEAM = "minecraft:blue_wool"
AIR = "minecraft:air"


class G(Grid):
    """Lưới bỏ qua ô lõi (w//2, 0, d//2) để lõi luôn trống."""

    def set(self, x, y, z, block):
        if (x, y, z) == (self.w // 2, 0, self.d // 2):
            return
        super().set(x, y, z, block)


def ground(g, x0=0, x1=None, z0=0, z1=None, stone=None):
    x1 = g.w - 1 if x1 is None else x1
    z1 = g.d - 1 if z1 is None else z1
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            k = (x * 3 + z * 5) % 7
            g.set(x, -1, z, "minecraft:coarse_dirt" if k < 3 else ("minecraft:dirt_path" if k < 5 else "minecraft:podzol"))
    if stone:
        for (x0_, x1_, z0_, z1_) in stone:
            for x in range(x0_, x1_ + 1):
                for z in range(z0_, z1_ + 1):
                    g.set(x, -1, z, STONE if (x + z) % 3 else "minecraft:mossy_cobblestone")


def ring(g, x0, x1, z0, z1, y, blk):
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            if x in (x0, x1) or z in (z0, z1):
                g.set(x, y, z, blk)


def rect(g, x0, x1, z0, z1, y, blk):
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            g.set(x, y, z, blk)


def column(g, x, z, y0, y1, blk):
    for y in range(y0, y1 + 1):
        g.set(x, y, z, blk)


def stepped(g, x0, x1, z0, z1, y, mats):
    """Mái bậc thang: mỗi lớp là một viền thu vào 1 ô; khi còn hẹp (<=2) thì lấp đặc rồi dừng. mats xoay vòng theo lớp. Trả về y lớp cuối."""
    i = 0
    while x0 <= x1 and z0 <= z1:
        blk = mats[i % len(mats)]
        if x1 - x0 <= 1 or z1 - z0 <= 1:
            rect(g, x0, x1, z0, z1, y, blk)
            return y
        ring(g, x0, x1, z0, z1, y, blk)
        x0 += 1; x1 -= 1; z0 += 1; z1 -= 1; y += 1; i += 1
    return y - 1


def flag(g, x, z, y0, y1):
    """Cột cờ: hàng rào từ y0 đến y1, vải đội ở hai ô trên cùng bên +x."""
    column(g, x, z, y0, y1, FENCE)
    for y in (y1 - 1, y1):
        if x + 1 < g.w:
            g.set(x + 1, y, z, TEAM)


def skull_post(g, x, z, y0, h):
    column(g, x, z, y0, y0 + h - 1, FENCE)
    g.set(x, y0 + h, z, SKULL)


def stakes(g, x0, x1, z0, z1, gap_x=None, y=0):
    """Hàng rào cọc nhọn bao quanh: hàng rào gỗ cao 2, cọc ngoài cao hơn; gap_x = (a, b) chừa cổng ở hàng z=z0."""
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            if not (x in (x0, x1) or z in (z0, z1)):
                continue
            if z == z0 and gap_x and gap_x[0] <= x <= gap_x[1]:
                continue
            g.set(x, y, z, FENCE)
            g.set(x, y + 1, z, FENCE)
            if (x + z) % 2 == 0:
                g.set(x, y + 2, z, FENCE)


# --------------------------------------------------------------------------------------------- Tent (house) 4x5x4, lõi (2,0,2)
def house():
    g = G(4, 5, 4)
    ground(g)
    ring(g, 0, 3, 0, 3, 0, HIDE)
    ring(g, 0, 3, 0, 3, 1, HIDE2)
    g.set(1, 0, 0, AIR); g.set(2, 0, 0, AIR); g.set(1, 1, 0, TEAM)
    rect(g, 1, 2, 1, 2, 2, HIDE)
    g.set(1, 2, 1, HIDE2)
    flag(g, 1, 1, 3, 4)
    g.set(0, 0, 2, "minecraft:barrel[facing=up]")
    return g


# --------------------------------------------------------------------------------------------- Great Tent (town_center) 11x10x11, lõi (5,0,5)
def town_center():
    g = G(11, 10, 11)
    ground(g, stone=[(3, 7, 0, 1)])
    ring(g, 2, 8, 2, 8, 0, HIDE)
    ring(g, 2, 8, 2, 8, 1, HIDE2)
    for x in (4, 5, 6):
        g.set(x, 0, 2, AIR); g.set(x, 1, 2, AIR)
    g.set(3, 0, 2, HIDE); g.set(7, 0, 2, HIDE)
    for x in (3, 7):
        column(g, x, 1, 0, 2, LOG)                                          # cột cửa
    for x in range(3, 8):
        g.set(x, 2, 1, LOG_X)
    # mái: viền hiên (inset 1) rồi thu dần vào
    stepped(g, 1, 9, 1, 9, 2, [HIDE, HIDE2, HIDE, GREY])
    for x, z in ((1, 1), (9, 1), (1, 9), (9, 9)):
        column(g, x, z, 0, 1, FENCE)
    column(g, 5, 5, 1, 8, FENCE)
    for y in (7, 8, 9):
        g.set(6, y, 5, TEAM)
    g.set(5, 9, 5, SKULL)
    # nội thất
    g.set(3, 0, 4, "minecraft:campfire[facing=north,lit=true]")
    g.set(7, 0, 4, "minecraft:chest[facing=west]")
    g.set(3, 0, 7, "minecraft:barrel[facing=up]"); g.set(4, 0, 7, "minecraft:barrel[facing=up]")
    g.set(7, 0, 7, HAY); g.set(7, 1, 7, HAY)
    g.set(5, 1, 3, LANTERN_H); g.set(5, 2, 3, CHAIN)
    # sân trước: cọc sọ, đèn, hàng rào
    skull_post(g, 1, 0, 0, 2)
    skull_post(g, 9, 0, 0, 2)
    g.set(2, 0, 0, LANTERN); g.set(8, 0, 0, LANTERN)
    for x in (0, 10):
        for z in (3, 5, 7):
            g.set(x, 0, z, HAY if z == 5 else "minecraft:barrel[facing=up]")
    g.set(0, 0, 9, "minecraft:campfire[facing=east,lit=true]")
    g.set(10, 0, 9, "minecraft:cauldron")
    return g


# --------------------------------------------------------------------------------------------- Lumber Camp 5x5x5, lõi (2,0,2)
def lumber_camp():
    g = G(5, 5, 5)
    ground(g, stone=[(1, 3, 1, 3)])
    for x, z in ((0, 0), (4, 0), (0, 4), (4, 4)):
        column(g, x, z, 0, 2, LOG)
    rect(g, 0, 4, 0, 4, 3, HIDE)
    ring(g, 0, 4, 0, 4, 3, HIDE2)
    rect(g, 1, 3, 1, 3, 4, SLAB)
    g.set(2, 2, 0, TEAM)
    g.set(1, 0, 3, "minecraft:stripped_spruce_log[axis=y]")            # gốc cây chặt
    for y in (0, 1):
        for z in (2, 3, 4):
            g.set(4, y, z, LOG_Z)
    g.set(3, 0, 3, "minecraft:grindstone[face=floor,facing=north]")
    g.set(0, 0, 2, "minecraft:barrel[facing=up]")
    return g


# --------------------------------------------------------------------------------------------- Mining Camp 5x5x5, lõi (2,0,2)
def mining_camp():
    g = G(5, 5, 5)
    ground(g, stone=[(1, 3, 1, 3)])
    for x, z in ((0, 0), (4, 0), (0, 4), (4, 4)):
        column(g, x, z, 0, 2, LOG)
    rect(g, 0, 4, 0, 4, 3, GREY)
    ring(g, 0, 4, 0, 4, 3, DARK)
    rect(g, 1, 3, 1, 3, 4, SLAB)
    g.set(2, 2, 0, TEAM)
    for x in (1, 2, 3):
        g.set(x, 0, 0, "minecraft:rail[shape=east_west]")
    g.set(0, 0, 1, "minecraft:cauldron"); g.set(0, 1, 1, "minecraft:raw_gold_block")
    for (x, y, z, b) in ((4, 0, 1, "gold_ore"), (4, 0, 2, "cobblestone"), (4, 1, 2, "raw_gold_block"), (4, 0, 3, "andesite"),
                         (3, 0, 4, "stone"), (3, 1, 4, "cobblestone_slab[type=bottom]"), (2, 0, 4, "cobblestone")):
        g.set(x, y, z, "minecraft:" + b)
    g.set(0, 0, 3, "minecraft:barrel[facing=up]")
    g.set(1, 2, 3, LANTERN_H)
    return g


# --------------------------------------------------------------------------------------------- Loot Market (mill) 5x7x5, lõi (2,0,2)
def mill():
    g = G(5, 7, 5)
    ground(g, stone=[(0, 4, 0, 4)])
    for x, z in ((0, 0), (4, 0), (0, 4), (4, 4)):
        column(g, x, z, 0, 3, LOG)
    for x in range(5):
        for z in range(5):
            g.set(x, 4, z, HIDE2 if x % 2 == 0 else "minecraft:white_wool")
    ring(g, 0, 4, 0, 4, 5, DARK)
    rect(g, 1, 3, 1, 3, 5, HIDE2)
    rect(g, 2, 2, 2, 2, 6, FENCE)
    g.set(3, 6, 2, TEAM)
    # quầy hàng
    for x in (1, 3):
        g.set(x, 0, 1, "minecraft:chest[facing=south]")
    g.set(0, 0, 2, "minecraft:barrel[facing=up]"); g.set(0, 0, 3, "minecraft:barrel[facing=up]")
    g.set(4, 0, 2, "minecraft:gold_block"); g.set(4, 0, 3, HAY)
    g.set(1, 0, 4, "minecraft:cauldron"); g.set(3, 0, 4, "minecraft:barrel[facing=up]")
    g.set(2, 3, 0, LANTERN_H); g.set(2, 3, 4, LANTERN_H)
    return g


# --------------------------------------------------------------------------------------------- War Camp (barracks) 9x8x11, lõi (4,0,5)
def barracks():
    g = G(9, 8, 11)
    ground(g, stone=[(2, 6, 4, 5)])
    stakes(g, 0, 8, 0, 4, gap_x=(3, 5))
    # bãi tập: bia gỗ, giá vũ khí
    for x in (1, 7):
        g.set(x, 0, 2, FENCE); g.set(x, 1, 2, HAY); g.set(x, 2, 2, HAY)
    g.set(2, 0, 3, "minecraft:spruce_slab[type=bottom]"); g.set(3, 0, 3, "minecraft:spruce_slab[type=bottom]")
    g.set(2, 1, 3, "minecraft:end_rod[facing=up]"); g.set(3, 1, 3, "minecraft:end_rod[facing=up]")
    g.set(6, 0, 3, "minecraft:barrel[facing=up]")
    # lều dài: tường da, mái bậc thang
    ring(g, 1, 7, 6, 10, 0, HIDE)
    ring(g, 1, 7, 6, 10, 1, HIDE2)
    for x in (3, 4, 5):
        g.set(x, 0, 6, AIR); g.set(x, 1, 6, AIR)
    stepped(g, 0, 8, 5, 10, 2, [HIDE, HIDE2, HIDE])
    for x, z in ((0, 5), (8, 5), (0, 10), (8, 10)):
        column(g, x, z, 0, 1, LOG)
    g.set(4, 2, 5, TEAM); g.set(3, 2, 5, TEAM); g.set(5, 2, 5, TEAM)
    flag(g, 0, 4, 0, 6)
    # nội thất
    for z in (8, 9):
        g.set(2, 0, z, HAY); g.set(6, 0, z, HAY)
    g.set(4, 0, 9, "minecraft:barrel[facing=up]")
    return g


# --------------------------------------------------------------------------------------------- Beast Pen (stable) 9x7x7, lõi (4,0,3)
def stable():
    g = G(9, 7, 7)
    ground(g)
    stakes(g, 0, 8, 0, 6, gap_x=(3, 5))
    g.set(3, 0, 0, "minecraft:spruce_fence_gate[facing=south,open=false]")
    g.set(4, 0, 0, "minecraft:spruce_fence_gate[facing=south,open=false]")
    g.set(5, 0, 0, "minecraft:spruce_fence_gate[facing=south,open=false]")
    for x in (3, 4, 5):
        g.set(x, 1, 0, AIR); g.set(x, 2, 0, AIR)
    # mái che phía sau
    for x, z in ((1, 4), (7, 4), (1, 6), (7, 6), (4, 6)):
        column(g, x, z, 0, 2, LOG)
    rect(g, 1, 7, 4, 6, 3, HIDE)
    ring(g, 1, 7, 4, 6, 3, HIDE2)
    rect(g, 2, 6, 5, 5, 4, SLAB)
    for x in range(2, 7):
        if x != 4:
            g.set(x, 0, 6, DARK); g.set(x, 1, 6, DARK); g.set(x, 2, 6, DARK)
    g.set(4, 1, 6, SKULL)
    for x in (2, 3, 5, 6):
        g.set(x, 0, 5, HAY)
    g.set(1, 0, 2, "minecraft:cauldron"); g.set(7, 0, 2, "minecraft:water_cauldron[level=3]")
    g.set(6, 3, 4, TEAM); g.set(2, 3, 4, TEAM)
    skull_post(g, 0, 0, 2, 0)
    g.set(0, 2, 0, SKULL); g.set(8, 2, 0, SKULL)
    g.set(2, 0, 4, "minecraft:barrel[facing=up]")
    return g


# --------------------------------------------------------------------------------------------- Shaman Hut (university) 15x11x13, lõi (7,0,6)
def university():
    g = G(15, 11, 13)
    ground(g)
    # vòng nghi lễ trước chòi
    for x in range(3, 12):
        for z in range(0, 2):
            g.set(x, -1, z, "minecraft:polished_blackstone" if (x + z) % 2 else "minecraft:blackstone")
    for x in (3, 11):
        g.set(x, -1, 1, "minecraft:red_terracotta")
    # chòi hình chóp: tường xương + gỗ tối, mái bậc thang
    ring(g, 3, 11, 2, 10, 0, DARK)
    ring(g, 3, 11, 2, 10, 1, BONE)
    ring(g, 3, 11, 2, 10, 2, DARK)
    for x, z in ((3, 2), (11, 2), (3, 10), (11, 10)):
        column(g, x, z, 0, 2, LOG)
    for y in (0, 1):
        g.set(7, y, 2, AIR)
    g.set(7, 2, 2, BONE)
    y = stepped(g, 3, 11, 2, 10, 3, [HIDE2, GREY, HIDE2, GREY])
    column(g, 7, 6, 3, 8, FENCE)
    g.set(7, 9, 6, CHAIN); g.set(7, 10, 6, SKULL)
    g.set(8, 8, 6, TEAM)
    # nội thất
    g.set(5, 0, 5, "minecraft:cauldron"); g.set(9, 0, 5, "minecraft:soul_campfire[facing=north,lit=true]")
    g.set(5, 0, 8, "minecraft:bookshelf"); g.set(9, 0, 8, "minecraft:bookshelf")
    g.set(7, 0, 9, "minecraft:lectern[facing=north]")
    # bên ngoài: trụ xương có sọ, ngọn lửa hồn
    for x in (1, 13):
        for z in (4, 8):
            column(g, x, z, 0, 2, BONE)
            g.set(x, 3, z, SKULL)
    g.set(2, 0, 0, "minecraft:soul_campfire[facing=south,lit=true]"); g.set(12, 0, 0, "minecraft:soul_campfire[facing=south,lit=true]")
    g.set(0, 0, 1, "minecraft:amethyst_cluster[facing=up]"); g.set(14, 0, 1, "minecraft:amethyst_cluster[facing=up]")
    for x in (2, 12):
        g.set(x, 0, 11, "minecraft:barrel[facing=up]")
    return g


# --------------------------------------------------------------------------------------------- Siege Camp (siege_workshop) 15x13x13, lõi (7,0,6)
def siege_workshop():
    g = G(15, 13, 13)
    ground(g, stone=[(8, 14, 2, 10)])
    # khung xưởng bên trái: cột gỗ, mái da
    for x, z in ((1, 3), (5, 3), (1, 10), (5, 10), (1, 6), (5, 6)):
        column(g, x, z, 0, 4, LOG)
    for x in (1, 5):
        for z in range(3, 11):
            g.set(x, 5, z, LOG_Z)
    for z in (3, 6, 10):
        for x in range(1, 6):
            g.set(x, 5, z, LOG_X)
    rect(g, 1, 5, 3, 10, 6, HIDE)
    ring(g, 1, 5, 3, 10, 6, HIDE2)
    rect(g, 2, 4, 4, 9, 7, SLAB)
    g.set(3, 0, 5, "minecraft:crafting_table"); g.set(3, 0, 8, "minecraft:grindstone[face=floor,facing=east]")
    g.set(2, 0, 4, "minecraft:barrel[facing=up]"); g.set(2, 0, 9, "minecraft:chest[facing=east]")
    for z in (5, 8):
        g.set(4, 0, z, "minecraft:spruce_slab[type=bottom]")
    # máy bắn đá đang dựng bên phải: bệ, bánh, cần
    for x in range(9, 14):
        g.set(x, 0, 4, LOG_X); g.set(x, 0, 8, LOG_X)
    for z in range(4, 9):
        g.set(9, 0, z, LOG_Z); g.set(13, 0, z, LOG_Z)
    for z in (3, 9):
        for x in (10, 12):
            g.set(x, 0, z, DARK)                                           # bánh xe
    for z in (5, 7):                                                   # hai trụ đỡ trục quay của cần
        column(g, 11, z, 0, 2, LOG)
    for z in (5, 6, 7):
        g.set(11, 3, z, LOG_Z)
    # cần bắn: hàng rào chéo, đầu cao có muôi đựng đá, đuôi thấp
    for (x, y) in ((13, 1), (12, 2), (11, 3), (10, 4), (9, 5), (8, 6)):
        g.set(x, y, 6, FENCE)
    g.set(8, 7, 6, "minecraft:cauldron")
    g.set(13, 0, 6, "minecraft:cobblestone")
    for (x, z) in ((10, 2), (11, 2), (12, 2), (14, 3), (14, 9), (13, 11)):
        g.set(x, 0, z, "minecraft:stone" if (x + z) % 2 else "minecraft:mossy_cobblestone")
    g.set(10, 1, 2, "minecraft:stone"); g.set(11, 1, 2, "minecraft:mossy_cobblestone")
    # cổng và cờ phía trước
    flag(g, 0, 0, 0, 9)
    skull_post(g, 7, 1, 0, 2)
    g.set(6, 0, 1, LANTERN); g.set(8, 0, 1, LANTERN)
    for y in (5, 6):
        g.set(0, y, 1, TEAM)
    g.set(7, 0, 11, "minecraft:campfire[facing=north,lit=true]")
    return g


# --------------------------------------------------------------------------------------------- Forge Tent (blacksmith) 9x10x11, lõi (4,0,5)
def blacksmith():
    g = G(9, 10, 11)
    ground(g, stone=[(1, 7, 4, 10)])
    for x, z in ((1, 4), (7, 4), (1, 10), (7, 10), (4, 4)):
        column(g, x, z, 0, 2, LOG)
    stepped(g, 1, 7, 4, 10, 3, [HIDE, HIDE2, HIDE])
    for x in range(2, 7):
        if x != 4:
            for y in (0, 1, 2):
                g.set(x, y, 10, DARK)
    # lò rèn và ống khói gạch
    g.set(6, 0, 9, "minecraft:blast_furnace[facing=west,lit=true]")
    g.set(6, 1, 9, "minecraft:bricks")
    for y in range(0, 9):
        g.set(7, y, 9, "minecraft:bricks") if y > 2 else None
    g.set(7, 9, 9, "minecraft:campfire[facing=north,lit=true]")
    g.set(5, 0, 9, "minecraft:anvil[facing=east]")
    g.set(3, 0, 9, "minecraft:smithing_table"); g.set(2, 0, 8, "minecraft:lava_cauldron")
    g.set(2, 0, 6, "minecraft:grindstone[face=floor,facing=north]")
    g.set(6, 0, 6, "minecraft:barrel[facing=up]"); g.set(6, 0, 7, "minecraft:water_cauldron[level=3]")
    for x in (3, 4, 5):
        g.set(x, 2, 4, TEAM) if x == 4 else None
    g.set(3, 3, 4, TEAM); g.set(5, 3, 4, TEAM)
    # sân trước: đe trên gốc cây, giá vũ khí
    g.set(2, 0, 2, "minecraft:stripped_spruce_log[axis=y]"); g.set(2, 1, 2, "minecraft:anvil[facing=north]")
    for x in (5, 6, 7):
        g.set(x, 0, 2, SLAB)
    g.set(5, 1, 2, "minecraft:end_rod[facing=up]"); g.set(6, 1, 2, "minecraft:end_rod[facing=up]"); g.set(7, 1, 2, "minecraft:end_rod[facing=up]")
    flag(g, 0, 0, 0, 6)
    skull_post(g, 8, 1, 0, 2)
    g.set(3, 0, 0, "minecraft:campfire[facing=south,lit=true]")
    return g


# --------------------------------------------------------------------------------------------- Outpost: tháp canh theo bậc
def _tower(w, h, stone_h, plat_y, braces, banner_top=True, big=False):
    g = G(w, h, w)
    c = w // 2
    lo, hi = 1, w - 2
    ground(g)
    legs = [(lo, lo), (hi, lo), (lo, hi), (hi, hi)]
    # chân tháp
    for x, z in legs:
        column(g, x, z, 0, plat_y - 1, LOG)
    if stone_h:
        for y in range(0, stone_h):
            for x in range(lo, hi + 1):
                for z in range(lo, hi + 1):
                    if x in (lo, hi) or z in (lo, hi):
                        g.set(x, y, z, STONE if (x + z + y) % 5 else "minecraft:mossy_cobblestone")
        for y in (1, 2):                                                       # cổng
            g.set(c, y, lo, AIR) if y <= 2 else None
        g.set(c, 0, lo, AIR)
        for y in (2,):
            for x in (lo + 1, hi - 1):
                g.set(x, y, lo, "minecraft:iron_bars")
        for x, z in legs:
            column(g, x, z, 0, stone_h - 1, LOG)
    for by in braces:
        ring(g, lo, hi, lo, hi, by, PLANK)
    # sàn và lan can
    rect(g, 0, w - 1, 0, w - 1, plat_y, PLANK)
    ring(g, 0, w - 1, 0, w - 1, plat_y + 1, FENCE)
    for x, z in ((0, 0), (w - 1, 0), (0, w - 1), (w - 1, w - 1)):
        column(g, x, z, plat_y + 1, plat_y + 2, LOG)
    if big:
        for x in range(0, w):
            for z in (0, w - 1):
                if x % 2 == 0:
                    g.set(x, plat_y + 2, z, FENCE)
    # thang
    for y in range(0, plat_y):
        g.set(c, y, lo + 1, "minecraft:ladder[facing=south]") if (c, y, lo + 1) != (c, 0, c) else None
    g.set(c, plat_y, lo + 1, AIR)
    # mái da
    top = stepped(g, 0, w - 1, 0, w - 1, plat_y + 3, [HIDE, HIDE2, HIDE])
    if banner_top:
        for y in (top - 1, top):
            g.set(c + 1, y, c, TEAM) if c + 1 < w and top < h else None
    for x in (c,):
        g.set(x, plat_y + 1, 0, SKULL) if big else None
    g.set(c - 1, plat_y + 1, 0, LANTERN) if big else None
    return g


def watch_tower():
    return _tower(7, 22, 0, 15, (3, 7, 11))


def guard_tower():
    return _tower(7, 23, 4, 16, (6, 10, 14), big=False)


def keep():
    g = G(9, 18, 9)
    ground(g)
    lo, hi = 1, 7
    # thân đá thô (cổng phía trước, khe tên bằng song sắt)
    for y in range(0, 8):
        for x in range(lo, hi + 1):
            for z in range(lo, hi + 1):
                if x in (lo, hi) or z in (lo, hi):
                    g.set(x, y, z, STONE if (x + z + y) % 5 else "minecraft:mossy_cobblestone")
    for y in (0, 1, 2):
        for x in (3, 4, 5):
            g.set(x, y, lo, AIR)
    for x in (3, 5):
        g.set(x, 3, lo, LOG_X)
    g.set(4, 3, lo, LOG_X)
    for y in (4, 5):
        for x, z in ((2, lo), (6, lo), (lo, 4), (hi, 4), (4, hi)):
            g.set(x, y, z, "minecraft:iron_bars")
    for x, z in ((lo, lo), (hi, lo), (lo, hi), (hi, hi)):
        column(g, x, z, 0, 8, LOG)
    ring(g, lo, hi, lo, hi, 8, DARK)
    # tầng gỗ phía trên (thu vào), sàn canh có lan can
    ring(g, 0, 8, 0, 8, 9, PLANK)
    rect(g, 0, 8, 0, 8, 9, PLANK)
    ring(g, 0, 8, 0, 8, 10, FENCE)
    for x, z in ((0, 0), (8, 0), (0, 8), (8, 8)):
        column(g, x, z, 10, 12, LOG)
    for x in (2, 4, 6):
        for z in (0, 8):
            g.set(x, 11, z, FENCE)
    # tháp gỗ ở giữa
    for y in range(9, 14):
        for x in range(2, 7):
            for z in range(2, 7):
                if x in (2, 6) or z in (2, 6):
                    g.set(x, y, z, PLANK if (x + z) % 2 else DARK)
    for y in (10, 11):
        g.set(4, y, 2, AIR)
    for y in (11, 12):
        for x, z in ((3, 2), (5, 2), (2, 4), (6, 4), (4, 6)):
            g.set(x, y, z, "minecraft:iron_bars")
    for x, z in ((2, 2), (6, 2), (2, 6), (6, 6)):
        column(g, x, z, 9, 14, LOG)
    top = stepped(g, 1, 7, 1, 7, 14, [HIDE, HIDE2, HIDE, GREY])
    column(g, 4, 4, top, min(top + 2, 17), FENCE)
    g.set(5, 16, 4, TEAM); g.set(5, 17, 4, TEAM)
    # sọ trên cổng, đuốc hai bên cổng
    for x in (2, 6):
        g.set(x, 2, 0, LANTERN)
        skull_post(g, x, 0, 0, 2)
    g.set(4, 0, 6, "minecraft:barrel[facing=up]"); g.set(3, 0, 6, "minecraft:chest[facing=north]")
    return g


NOMAD = {"house": house, "town_center": town_center, "lumber_camp": lumber_camp, "mining_camp": mining_camp, "mill": mill,
         "barracks": barracks, "stable": stable, "university": university, "siege_workshop": siege_workshop,
         "blacksmith": blacksmith, "watch_tower": watch_tower, "guard_tower": guard_tower, "keep": keep}
