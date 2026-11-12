"""Bộ kiến trúc châu Á (Japanese / Chinese / Mongols): House, Barracks, Archery Range, cùng kích thước và cùng vị trí lõi với bản gốc.
Cột gỗ đỏ (mangrove), tường thạch cao (calcite), mái hip hai tầng lợp ngói (deepslate xám, dark prismarine xanh) có sừng cong ở góc.
Mặt trước là z=0 (lõi ở giữa nền: (w//2, 0, d//2)). Màu đội: blue_wool (PlayerColor.recolor)."""
from bgrid import Grid, stairs

PILLAR = "minecraft:stripped_mangrove_log[axis=y]"
BEAM = "minecraft:mangrove_planks"
BEAM_X = "minecraft:stripped_mangrove_log[axis=x]"
PLASTER = "minecraft:calcite"
STONE = "minecraft:stone_bricks"
DOOR = "minecraft:dark_oak_planks"
ROOF = "deepslate_tile"          # + _stairs / _slab
ROOF_G = "dark_prismarine"
HORN = "minecraft:stone_brick_slab[type=bottom]"
RIDGE = "minecraft:stone_brick_slab[type=bottom]"
TEAM = "minecraft:blue_wool"


def tiles(name):
    return f"minecraft:{name}s" if name == "deepslate_tile" else f"minecraft:{name}"


def hip(g, x0, x1, z0, z1, y, name, horn=False):
    """Một tầng mái: viền là bậc thang hướng vào giữa (hàng trước/sau theo z, hàng bên theo x), ruột đặc. horn: sừng cong ở bốn góc."""
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            if z == z0:
                g.set(x, y, z, stairs(name + "_stairs", "south"))
            elif z == z1:
                g.set(x, y, z, stairs(name + "_stairs", "north"))
            elif x == x0:
                g.set(x, y, z, stairs(name + "_stairs", "east"))
            elif x == x1:
                g.set(x, y, z, stairs(name + "_stairs", "west"))
            else:
                g.set(x, y, z, tiles(name))
    if horn:
        for x, z in ((x0, z0), (x1, z0), (x0, z1), (x1, z1)):
            g.set(x, y + 1, z, HORN)


def wall_rect(g, x0, x1, z0, z1, y0, y1, pillars_x, door=None, plaster=True):
    """Tường chữ nhật (chỉ viền): cột ở các x trong pillars_x (hàng trước/sau) và ở góc, thạch cao giữa các cột; door = (x_a, x_b) chừa cửa ở hàng trước."""
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            for z in range(z0, z1 + 1):
                edge = x in (x0, x1) or z in (z0, z1)
                if not edge:
                    continue
                if z == z0 and door and door[0] <= x <= door[1]:
                    continue
                pillar = (x in pillars_x and z in (z0, z1)) or (x in (x0, x1) and z in (z0, z1))
                g.set(x, y, z, PILLAR if pillar else PLASTER)


def pole(g, x, z, h, flag=True, side=1):
    g.fill(x, 0, z, x, h - 1, z, "minecraft:mangrove_fence")
    if flag:
        for y in (h - 2, h - 1):
            if 0 <= x + side < g.w:
                g.set(x + side, y, z, TEAM)


def ground(g, z_yard, hall_z0):
    for x in range(g.w):
        for z in range(g.d):
            if z < hall_z0:
                k = (x * 3 + z * 5) % 7
                g.set(x, -1, z, "minecraft:coarse_dirt" if k < 3 else ("minecraft:dirt_path" if k < 6 else "minecraft:gravel"))
            else:
                g.set(x, -1, z, STONE)


def rack(g, x0, x1, z):
    for x in (x0, x1):
        g.fill(x, 0, z, x, 2, z, "minecraft:mangrove_fence")
    g.set((x0 + x1) // 2, 0, z, "minecraft:mangrove_slab[type=bottom]")
    for x in range(x0 + 1, x1):
        g.set(x, 0, z, "minecraft:mangrove_slab[type=bottom]")
        g.set(x, 1, z, "minecraft:end_rod[facing=up]")
    if x1 - x0 >= 2:
        g.set(x0 + 1, 2, z, "minecraft:end_rod[facing=up]")


def dummy(g, x, z):
    g.set(x, 0, z, "minecraft:mangrove_fence")
    g.set(x, 1, z, "minecraft:hay_block")
    g.set(x, 2, z, "minecraft:hay_block")


# ---------------------------------------------------------------------------------------------- House 4x5x4, lõi (2,0,2)
def house():
    g = Grid(4, 5, 4)
    for x in range(4):
        for z in range(4):
            g.set(x, -1, z, STONE if (x + z) % 3 else "minecraft:cobblestone")
    for y in (0, 1):
        for x in range(4):
            for z in range(4):
                if x in (1, 2) and z in (1, 2):
                    continue
                if (x in (0, 3)) and (z in (0, 3)):
                    g.set(x, y, z, PILLAR)
                else:
                    g.set(x, y, z, PLASTER)
    g.set(2, 0, 0, "minecraft:air"); g.set(2, 1, 0, "minecraft:air")      # cửa vòm phía trước
    g.set(1, 1, 0, TEAM)                                                  # màu đội cạnh cửa
    g.set(0, 1, 1, "minecraft:white_stained_glass_pane[north=true,south=true]")
    g.set(3, 1, 2, "minecraft:white_stained_glass_pane[north=true,south=true]")
    g.set(1, 1, 3, "minecraft:white_stained_glass_pane[east=true,west=true]")
    g.set(1, 0, 2, "minecraft:barrel[facing=up]")
    g.set(1, 1, 2, "minecraft:lantern[hanging=false]")
    hip(g, 0, 3, 0, 3, 2, ROOF, horn=False)
    for x, z in ((0, 0), (3, 0), (0, 3), (3, 3)):
        g.set(x, 3, z, HORN)                                              # sừng góc
    g.fill(1, 3, 1, 2, 3, 2, tiles(ROOF))
    g.fill(1, 4, 1, 2, 4, 2, RIDGE)
    return g


# ---------------------------------------------------------------------------------------------- Barracks 9x8x11, lõi (4,0,5)
def barracks():
    g = Grid(9, 8, 11)
    ground(g, 5, 5)
    # --- đại sảnh: tường inset x1..7, z6..9; hiên rộng ở viền x0..8, z5..10
    wall_rect(g, 1, 7, 6, 9, 0, 1, pillars_x=(2, 6), door=(3, 5))
    for x in range(1, 8):
        for z in (6, 9):
            g.set(x, 2, z, BEAM)
    for z in (7, 8):
        g.set(1, 2, z, BEAM); g.set(7, 2, z, BEAM)
    for x in (3, 4, 5):
        g.set(x, 2, 6, BEAM)                                              # xà cửa
    for x in (3, 5):
        g.set(x, 1, 5, "minecraft:lantern[hanging=true]") if False else None
    for x in (2, 6):
        g.set(x, 2, 5, "minecraft:lantern[hanging=true]")
    g.set(1, 1, 6, TEAM); g.set(7, 1, 6, TEAM)                            # màu đội ở cột trước
    for z in (7, 8):
        g.set(1, 1, z, "minecraft:white_stained_glass_pane[north=true,south=true]")
        g.set(7, 1, z, "minecraft:white_stained_glass_pane[north=true,south=true]")
    for x in (2, 4, 6):
        g.set(x, 1, 9, "minecraft:white_stained_glass_pane[east=true,west=true]")
    g.set(3, 0, 8, "minecraft:barrel[facing=up]"); g.set(5, 0, 8, "minecraft:barrel[facing=up]")
    g.set(4, 2, 8, "minecraft:lantern[hanging=true]") if False else None
    # --- mái tầng 1 (xanh): y3 hiên ngoài + tấm đặc, y4 tầng trong
    hip(g, 0, 8, 5, 10, 3, ROOF_G, horn=True)
    g.fill(1, 3, 6, 7, 3, 9, tiles(ROOF_G))
    hip(g, 1, 7, 6, 9, 4, ROOF_G)
    g.fill(2, 4, 7, 6, 4, 8, tiles(ROOF_G))
    # --- tầng cửa sổ trời y5
    for x in range(2, 7):
        for z in (7, 8):
            g.set(x, 5, z, PILLAR if x in (2, 6) else PLASTER)
    # --- mái tầng 2 (xám): y6 hiên, y7 đỉnh
    hip(g, 1, 7, 6, 9, 6, ROOF, horn=True)
    g.fill(2, 6, 7, 6, 6, 8, tiles(ROOF))
    for x in range(2, 7):
        g.set(x, 7, 7, stairs(ROOF + "_stairs", "south"))
        g.set(x, 7, 8, stairs(ROOF + "_stairs", "north"))
    g.set(2, 7, 7, stairs("stone_brick_stairs", "south", "top")) if False else None
    # --- sân trước: giá vũ khí, bù nhìn, cờ, thùng
    rack(g, 1, 3, 3)
    rack(g, 5, 7, 3)
    dummy(g, 3, 1); dummy(g, 5, 1)
    pole(g, 0, 4, 4, side=1); pole(g, 8, 4, 4, side=-1)
    for pos in ((8, 0, 2), (7, 0, 2), (8, 1, 2)):
        g.set(*pos, "minecraft:barrel[facing=up]")
    return g


# ---------------------------------------------------------------------------------------------- Archery Range 11x9x9, lõi (5,0,4)
def archery_range():
    g = Grid(11, 9, 9)
    ground(g, 4, 4)
    wall_rect(g, 1, 9, 5, 7, 0, 1, pillars_x=(3, 7), door=(4, 6))
    for x in range(1, 10):
        for z in (5, 7):
            g.set(x, 2, z, BEAM)
    g.set(1, 2, 6, BEAM); g.set(9, 2, 6, BEAM)
    g.set(1, 1, 5, TEAM); g.set(9, 1, 5, TEAM)
    for x in (3, 7):
        g.set(x, 2, 4, "minecraft:lantern[hanging=true]")
    for x in (3, 5, 7):
        g.set(x, 1, 7, "minecraft:white_stained_glass_pane[east=true,west=true]")
    for z in (6,):
        g.set(1, 1, z, "minecraft:white_stained_glass_pane[north=true,south=true]")
        g.set(9, 1, z, "minecraft:white_stained_glass_pane[north=true,south=true]")
    hip(g, 0, 10, 4, 8, 3, ROOF_G, horn=True)
    g.fill(1, 3, 5, 9, 3, 7, tiles(ROOF_G))
    hip(g, 1, 9, 5, 7, 4, ROOF_G)
    for x in range(2, 9):
        g.set(x, 5, 6, PILLAR if x in (2, 8) else PLASTER)
    hip(g, 1, 9, 5, 7, 6, ROOF, horn=True)
    for x in range(2, 9):
        g.set(x, 7, 6, RIDGE)
        g.set(x, 6, 6, tiles(ROOF)) if False else None
    g.set(1, 8, 6, "minecraft:stone_brick_stairs[facing=east,half=bottom,shape=straight]")
    g.set(9, 8, 6, "minecraft:stone_brick_stairs[facing=west,half=bottom,shape=straight]")
    # --- sân bắn: bia rơm trên cọc, giá cung, thùng tên, cờ
    for x in (2, 5, 8):
        g.set(x, 0, 1, "minecraft:mangrove_fence")
        g.set(x, 1, 1, "minecraft:target")
    rack(g, 1, 3, 3)
    rack(g, 7, 9, 3)
    for x in (5, 6):
        g.set(x, 0, 3, "minecraft:barrel[facing=up]")
        g.set(x, 1, 3, "minecraft:end_rod[facing=up]")
    pole(g, 0, 3, 4, side=1); pole(g, 10, 3, 4, side=-1)
    return g


def fence_at(cells, x, z, name="minecraft:mangrove_fence"):
    """Hàng rào nối liền: cells là tập (x,z) cùng lớp; thuộc tính north/east/south/west theo láng giềng trong cells."""
    props = []
    for k, (dx, dz) in (("north", (0, -1)), ("east", (1, 0)), ("south", (0, 1)), ("west", (-1, 0))):
        if (x + dx, z + dz) in cells:
            props.append(f"{k}=true")
    return f"{name}[{','.join(props)}]" if props else name


def yard_dirt(g, x0=0, x1=None, z0=0, z1=None):
    x1 = g.w - 1 if x1 is None else x1
    z1 = g.d - 1 if z1 is None else z1
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            k = (x * 3 + z * 5) % 7
            g.set(x, -1, z, "minecraft:coarse_dirt" if k < 3 else ("minecraft:dirt_path" if k < 6 else "minecraft:gravel"))


# ---------------------------------------------------------------------------------------------- Town Center 11x10x11, lõi (5,0,5)
def town_center():
    """Đại sảnh hai tầng mái trên nền đá (x1..9, z1..8), lan can gỗ, thềm bậc phía trước, tháp canh nhỏ ở góc sau phải, sân có giếng/thùng/rơm."""
    g = Grid(11, 10, 11)
    yard_dirt(g)
    for x in range(1, 10):
        for z in range(1, 9):
            g.set(x, -1, z, STONE)
            inner = 3 <= x <= 7 and 3 <= z <= 6
            g.set(x, 0, z, "minecraft:dark_oak_planks" if inner else STONE)
    for x in (4, 5, 6):                                                   # thềm bậc ở cổng
        g.set(x, 0, 0, stairs("stone_brick_stairs", "south"))
    rail = set()                                                          # lan can quanh nền
    for x in range(1, 10):
        rail.add((x, 1)); rail.add((x, 8))
    for z in range(1, 9):
        rail.add((1, z)); rail.add((9, z))
    for x in (4, 5, 6):
        rail.discard((x, 1))
    for (x, z) in sorted(rail):
        g.set(x, 1, z, fence_at(rail, x, z))
    # --- tường sảnh (x2..8, z2..7), cửa 3 ô ở x4..6
    wall_rect(g, 2, 8, 2, 7, 1, 2, pillars_x=(3, 7), door=(4, 6))
    for x in range(2, 9):
        for z in (2, 7):
            g.set(x, 3, z, BEAM)
    for z in range(3, 7):
        g.set(2, 3, z, BEAM); g.set(8, 3, z, BEAM)
    g.set(5, 3, 2, TEAM)                                                  # màu đội trên cửa
    for x in (4, 6):
        g.set(x, 2, 2, "minecraft:lantern[hanging=true]")
    for z in (4, 5):
        g.set(2, 2, z, "minecraft:white_stained_glass_pane[north=true,south=true]")
        g.set(8, 2, z, "minecraft:white_stained_glass_pane[north=true,south=true]")
    for x in (4, 6):
        g.set(x, 2, 7, "minecraft:white_stained_glass_pane[east=true,west=true]")
    # --- mái tầng 1 (xanh): hiên ngoài y4 + tầng trong y5
    hip(g, 1, 9, 1, 8, 4, ROOF_G, horn=True)
    hip(g, 2, 8, 2, 7, 5, ROOF_G)
    # --- tầng cửa sổ trời y6
    wall_rect(g, 3, 7, 3, 6, 6, 6, pillars_x=(3, 7))
    g.set(5, 6, 3, TEAM)
    for x in (4, 6):
        g.set(x, 6, 6, "minecraft:white_stained_glass_pane[east=true,west=true]")
    # --- mái tầng 2 (xám): hiên y7, đỉnh y8, nóc y9
    hip(g, 2, 8, 2, 7, 7, ROOF, horn=True)
    hip(g, 3, 7, 3, 6, 8, ROOF, horn=True)
    for x in (4, 5, 6):
        for z in (4, 5):
            g.set(x, 9, z, RIDGE)
    # --- trong sảnh
    g.set(3, 1, 6, "minecraft:barrel[facing=up]"); g.set(7, 1, 6, "minecraft:barrel[facing=up]")
    g.set(3, 1, 3, "minecraft:hay_block"); g.set(7, 1, 3, "minecraft:hay_block")
    g.set(5, 3, 4, "minecraft:lantern[hanging=true]")
    # --- tháp canh góc sau phải (x9..10, z9..10)
    for x in (9, 10):
        for z in (9, 10):
            g.fill(x, 0, z, x, 4, z, "minecraft:mangrove_fence")
            g.set(x, 0, z, PILLAR); g.set(x, 1, z, PILLAR)
            g.set(x, 5, z, BEAM)
            g.set(x, 6, z, "minecraft:mangrove_fence")
            g.set(x, 7, z, tiles(ROOF_G))
            g.set(x, 8, z, HORN)
    g.set(9, 6, 9, TEAM)
    # --- cờ cổng
    pole(g, 0, 0, 5, side=1); pole(g, 10, 0, 5, side=-1)
    # --- sân: giếng, thùng, rơm, rương
    g.set(0, 0, 3, "minecraft:water_cauldron[level=3]")
    for (x, y, z, b) in ((0, 0, 4, "barrel"), (0, 0, 5, "barrel"), (0, 0, 6, "hay_block"), (0, 1, 6, "hay_block"), (0, 0, 7, "hay_block"),
                         (10, 0, 2, "barrel"), (10, 0, 3, "barrel"), (10, 1, 2, "barrel"), (10, 0, 5, "hay_block"), (10, 0, 6, "hay_block"),
                         (10, 1, 5, "hay_block"), (2, 0, 9, "hay_block"), (3, 0, 9, "hay_block"), (2, 0, 10, "hay_block"),
                         (5, 0, 10, "barrel"), (6, 0, 10, "barrel"), (6, 1, 10, "barrel")):
        g.set(x, y, z, "minecraft:" + b + ("[facing=up]" if b == "barrel" else ""))
    g.set(8, 0, 10, "minecraft:chest[facing=north,type=single]")
    return g


# ---------------------------------------------------------------------------------------------- Lumber Camp 5x5x5, lõi (2,0,2)
def lumber_camp():
    """Nhà gỗ mở bốn cột đỏ, mái ngói một tầng, đống gỗ, gốc chặt, bàn cưa."""
    g = Grid(5, 5, 5)
    for x in range(5):
        for z in range(5):
            k = (x * 3 + z * 5) % 7
            g.set(x, -1, z, "minecraft:podzol" if k == 0 else ("minecraft:coarse_dirt" if k < 3 else "minecraft:dirt_path"))
    for x, z in ((1, 1), (3, 1), (1, 3), (3, 3)):
        g.fill(x, 0, z, x, 2, z, PILLAR)
    for x in range(1, 4):
        for z in (1, 3):
            g.set(x, 3, z, BEAM)
    g.set(1, 3, 2, BEAM); g.set(3, 3, 2, BEAM)
    g.set(2, 3, 1, TEAM)
    hip(g, 0, 4, 0, 4, 4, ROOF_G)
    for y in range(3):                                                    # vách sau bằng ván
        g.set(2, y, 3, "minecraft:spruce_planks")
    g.set(2, 2, 3, "minecraft:iron_bars")
    for x in (1, 3):
        g.set(x, 2, 0, "minecraft:lantern[hanging=true]") if False else None
    g.set(2, 2, 1, "minecraft:lantern[hanging=true]")
    # đống gỗ bên phải, gốc chặt + bàn cưa bên trái
    for z in (0, 1, 2, 3, 4):
        g.set(4, 0, z, "minecraft:oak_log[axis=z]" if z % 2 else "minecraft:spruce_log[axis=z]")
    for z in (1, 2, 3):
        g.set(4, 1, z, "minecraft:stripped_oak_log[axis=z]")
    g.set(4, 2, 2, "minecraft:oak_log[axis=z]")
    g.set(0, 0, 1, "minecraft:oak_log[axis=y]")                           # gốc chặt
    g.set(0, 0, 3, "minecraft:stonecutter[facing=east]")
    g.set(0, 0, 4, "minecraft:barrel[facing=up]")
    g.set(1, 0, 4, "minecraft:barrel[facing=up]")
    g.set(3, 0, 4, "minecraft:spruce_planks")
    return g


# ---------------------------------------------------------------------------------------------- Mining Camp 5x5x5, lõi (2,0,2)
def mining_camp():
    """Nhà mở trên nền đá, mái ngói, lò rèn ở vách sau, đường ray + thùng quặng phía trước, đống đá và vàng."""
    g = Grid(5, 5, 5)
    for x in range(5):
        for z in range(5):
            g.set(x, -1, z, "minecraft:coarse_dirt" if (x + z) % 3 else "minecraft:gravel")
    for x in range(1, 4):
        for z in range(1, 4):
            g.set(x, -1, z, STONE)
    for x, z in ((1, 1), (3, 1), (1, 3), (3, 3)):
        g.fill(x, 0, z, x, 2, z, PILLAR)
    for x in range(1, 4):
        for z in (1, 3):
            g.set(x, 3, z, BEAM)
    g.set(1, 3, 2, BEAM); g.set(3, 3, 2, BEAM)
    g.set(2, 3, 1, TEAM)
    hip(g, 0, 4, 0, 4, 4, ROOF_G)
    g.set(2, 0, 3, "minecraft:blast_furnace[facing=north,lit=false]")      # lò rèn ở vách sau
    g.set(2, 1, 3, STONE)
    g.set(2, 2, 3, "minecraft:iron_bars")
    g.set(2, 2, 1, "minecraft:lantern[hanging=true]")
    for x in (1, 2, 3):                                                   # đường ray phía trước
        g.set(x, 0, 0, "minecraft:rail[shape=east_west]")
    g.set(0, 0, 0, "minecraft:cauldron"); g.set(0, 1, 0, "minecraft:raw_iron_block")   # thùng quặng
    g.set(4, 0, 0, "minecraft:cauldron"); g.set(4, 1, 0, "minecraft:raw_gold_block")
    for (x, y, z, b) in ((4, 0, 1, "gold_ore"), (4, 0, 2, "cobblestone"), (4, 1, 2, "raw_gold_block"), (4, 0, 3, "andesite"),
                         (4, 0, 4, "cobblestone"), (3, 0, 4, "stone"), (3, 1, 4, "cobblestone_slab[type=bottom]")):
        g.set(x, y, z, "minecraft:" + b)
    g.set(0, 0, 2, "minecraft:composter"); g.set(0, 0, 3, "minecraft:composter")
    g.set(0, 0, 4, "minecraft:barrel[facing=up]"); g.set(1, 0, 4, "minecraft:barrel[facing=up]")
    for y in range(3):                                                    # giàn cẩu nhỏ
        g.set(0, y, 1, "minecraft:mangrove_fence")
    return g


# ---------------------------------------------------------------------------------------------- Mill 5x7x5, lõi (2,0,2)
def mill():
    """Nhà xay hình chữ nhật hẹp, nóc dọc theo z, đầu hồi quay ra trước, cối đá, bao rơm, giá phơi rơm ở bốn góc."""
    g = Grid(5, 7, 5)
    for x in range(5):
        for z in range(5):
            g.set(x, -1, z, STONE if 1 <= x <= 3 and 1 <= z <= 3 else ("minecraft:coarse_dirt" if (x + z) % 3 else "minecraft:dirt_path"))
    for x, z in ((1, 1), (3, 1), (1, 3), (3, 3)):
        g.fill(x, 0, z, x, 2, z, PILLAR)
    g.fill(2, 0, 3, 2, 2, 3, PLASTER)                                     # vách sau
    g.set(2, 1, 3, "minecraft:white_stained_glass_pane[east=true,west=true]")
    for x in (1, 2, 3):
        for z in (1, 3):
            g.set(x, 3, z, BEAM)
    g.set(1, 3, 2, BEAM); g.set(3, 3, 2, BEAM)
    g.set(2, 4, 1, TEAM); g.set(2, 4, 3, PLASTER)                         # đầu hồi
    for z in range(5):
        g.set(0, 3, z, stairs(ROOF_G + "_stairs", "east"))
        g.set(4, 3, z, stairs(ROOF_G + "_stairs", "west"))
        g.set(1, 4, z, stairs(ROOF_G + "_stairs", "east"))
        g.set(3, 4, z, stairs(ROOF_G + "_stairs", "west"))
        g.set(2, 5, z, tiles(ROOF_G))
    for z in range(1, 4):
        g.set(2, 6, z, RIDGE)
    g.set(2, 6, 0, "minecraft:stone_brick_stairs[facing=north,half=bottom,shape=straight]")
    g.set(2, 6, 4, "minecraft:stone_brick_stairs[facing=south,half=bottom,shape=straight]")
    g.set(2, 2, 1, "minecraft:lantern[hanging=true]")
    # trong nhà: cối đá, thùng, bao rơm
    g.set(1, 0, 2, "minecraft:barrel[facing=up]")
    g.set(3, 0, 2, "minecraft:grindstone[face=floor,facing=north]")
    g.set(2, 0, 2, "minecraft:air") if False else None
    # ngoài hiên: giá phơi rơm ở bốn góc, bao rơm
    for x, z in ((0, 0), (4, 0), (0, 4), (4, 4)):
        g.set(x, 0, z, "minecraft:mangrove_fence"); g.set(x, 1, z, "minecraft:mangrove_fence"); g.set(x, 2, z, "minecraft:hay_block")
    g.set(0, 0, 2, "minecraft:hay_block"); g.set(4, 0, 1, "minecraft:barrel[facing=up]"); g.set(4, 0, 3, "minecraft:hay_block")
    g.set(0, 0, 1, "minecraft:composter"); g.set(0, 0, 3, "minecraft:composter")
    g.set(1, 0, 0, "minecraft:barrel[facing=up]")
    return g


# ---------------------------------------------------------------------------------------------- mái đầu hồi (gable)
def gable(g, a0, a1, b0, b1, y, name, axis):
    """Mái hai dốc: sống mái chạy dọc trục `axis` ("x": dọc theo x, hàng thay đổi theo z; "z": ngược lại), dải a0..a1 dọc sống, b0..b1 ngang.
    Hàng ngoài cùng ở độ cao y, mỗi hàng vào trong cao thêm 1; ruột lẻ có hàng ngói giữa + nóc slab, ruột chẵn có hai hàng bậc đối nhau + nóc slab."""
    n = b1 - b0 + 1
    lo, hi = ("south", "north") if axis == "x" else ("east", "west")

    def put(a, b, yy, blk):
        if axis == "x":
            g.set(a, yy, b, blk)
        else:
            g.set(b, yy, a, blk)
    for a in range(a0, a1 + 1):
        for k in range(n // 2):
            put(a, b0 + k, y + k, stairs(name + "_stairs", lo))
            put(a, b1 - k, y + k, stairs(name + "_stairs", hi))
        if n % 2:
            put(a, b0 + n // 2, y + n // 2, tiles(name))
            put(a, b0 + n // 2, y + n // 2 + 1, RIDGE)
        else:
            put(a, b0 + n // 2 - 1, y + n // 2, RIDGE)
            put(a, b0 + n // 2, y + n // 2, RIDGE)


def gable_fill(g, a, b0, b1, y, axis, blk=PLASTER, trim=BEAM):
    """Lấp tam giác đầu hồi tại mặt phẳng a (dưới hàng mái ở y + k), viền đỏ ở mép trên."""
    for b in range(b0, b1 + 1):
        k = min(b - b0, b1 - b)
        for yy in range(y, y + k):
            v = trim if yy == y + k - 1 else blk
            if axis == "x":
                g.set(a, yy, b, v)
            else:
                g.set(b, yy, a, v)


def air(g, x0, y0, z0, x1, y1, z1):
    g.fill(x0, y0, z0, x1, y1, z1, "minecraft:air")


def stone_ground(g, x0, x1, z0, z1):
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            g.set(x, -1, z, "minecraft:cobblestone" if (x * 3 + z) % 7 == 0 else STONE)


def barrel_at(g, x, y, z):
    g.set(x, y, z, "minecraft:barrel[facing=up]")


# ---------------------------------------------------------------------------------------------- Stable 9x7x7, lõi (4,0,3)
def stable():
    """Chuồng ngựa hở mặt trước: mái ngói xanh hai dốc, hai buồng có vách rào, rơm, máng nước, thanh buộc ngựa ở sân trước."""
    g = Grid(9, 7, 7)
    yard_dirt(g)
    for x in range(9):
        for z in range(2, 7):
            g.set(x, -1, z, "minecraft:cobblestone" if (x + z) % 4 == 0 else STONE)
    for x in (0, 2, 6, 8):
        g.fill(x, 0, 3, x, 2, 3, PILLAR)
    for x in range(9):
        for y in range(3):
            g.set(x, y, 6, PILLAR if x in (0, 4, 8) else PLASTER)
    for x in (0, 8):
        for z in (4, 5):
            g.fill(x, 0, z, x, 2, z, PLASTER)
    for x in range(1, 8):
        g.set(x, 3, 3, BEAM)
    g.set(4, 3, 3, TEAM)
    gable(g, 0, 8, 2, 6, 3, ROOF_G, "x")
    gable_fill(g, 0, 2, 6, 3, "x"); gable_fill(g, 8, 2, 6, 3, "x")
    g.set(0, 3, 4, TEAM); g.set(8, 3, 4, TEAM)
    part = {(2, 4), (2, 5), (6, 4), (6, 5)}                                # vách buồng
    for (x, z) in sorted(part):
        g.set(x, 0, z, fence_at(part, x, z)); g.set(x, 1, z, fence_at(part, x, z))
    for (x, y, z) in ((1, 0, 4), (1, 1, 4), (7, 0, 4), (7, 1, 4)):
        g.set(x, y, z, "minecraft:hay_block")
    g.set(1, 0, 5, "minecraft:water_cauldron[level=3]"); g.set(7, 0, 5, "minecraft:water_cauldron[level=3]")
    barrel_at(g, 3, 0, 5); barrel_at(g, 5, 0, 5)
    for x in (3, 5):
        g.set(x, 2, 3, "minecraft:lantern[hanging=true]")
    rail = {(1, 0), (2, 0), (6, 0), (7, 0)}                               # thanh buộc ngựa
    for (x, z) in sorted(rail):
        g.set(x, 0, z, fence_at(rail, x, z))
    g.set(0, 0, 1, "minecraft:hay_block"); g.set(8, 0, 1, "minecraft:hay_block"); barrel_at(g, 8, 0, 0)
    pole(g, 0, 1, 5, side=1); pole(g, 8, 2, 5, side=-1) if False else None
    return g


# ---------------------------------------------------------------------------------------------- Blacksmith 9x10x11, lõi (4,0,5)
def blacksmith():
    """Xưởng rèn mở sườn phải: mái hai dốc cong, lò rèn có ống khói ở vách sau, đe, cối mài, giá vũ khí, củi."""
    g = Grid(9, 10, 11)
    yard_dirt(g)
    for x in range(1, 8):
        for z in range(3, 10):
            g.set(x, -1, z, STONE)
    for x in (1, 7):
        for z in (3, 6, 9):
            g.fill(x, 0, z, x, 3, z, PILLAR)
    for z in range(3, 10):
        g.set(1, 4, z, BEAM); g.set(7, 4, z, BEAM)
    for x in range(1, 8):
        g.set(x, 4, 3, BEAM); g.set(x, 4, 9, BEAM)
    for z in (4, 5, 7, 8):                                                # vách trái
        g.fill(1, 0, z, 1, 3, z, PLASTER)
        g.set(1, 2, z, "minecraft:white_stained_glass_pane[north=true,south=true]") if z in (4, 7) else None
    for x in range(2, 7):                                                 # vách sau
        for y in range(4):
            g.set(x, y, 9, PLASTER)
    for x in (3, 4, 5):
        for y in range(4):
            g.set(x, y, 9, STONE)
    g.set(4, 0, 9, "minecraft:furnace[facing=north,lit=true]")
    g.set(4, 1, 9, "minecraft:stone_bricks")
    for y in range(10):                                                   # ống khói sau lưng
        g.set(4, y, 10, "minecraft:stone_bricks")
        if y < 6:
            g.set(3, y, 10, "minecraft:stone_bricks"); g.set(5, y, 10, "minecraft:stone_bricks")
    g.set(4, 9, 10, "minecraft:cobblestone_wall")
    gable(g, 2, 9, 0, 8, 4, ROOF_G, "z")
    gable_fill(g, 3, 0, 8, 4, "z"); gable_fill(g, 9, 0, 8, 4, "z")
    g.set(4, 5, 3, TEAM)
    g.set(4, 3, 3, "minecraft:lantern[hanging=true]")
    g.set(4, 0, 7, "minecraft:anvil[facing=east]")
    g.set(3, 0, 8, "minecraft:lava_cauldron"); g.set(5, 0, 8, "minecraft:coal_block"); g.set(5, 1, 8, "minecraft:coal_block")
    g.set(6, 0, 4, "minecraft:grindstone[face=floor,facing=east]")
    g.set(6, 0, 7, "minecraft:water_cauldron[level=3]"); g.set(2, 0, 8, "minecraft:water_cauldron[level=3]")
    barrel_at(g, 8, 0, 3); barrel_at(g, 8, 1, 3); barrel_at(g, 8, 0, 4)
    for (x, y, z) in ((0, 0, 5), (0, 0, 6), (0, 1, 5), (0, 0, 7)):
        g.set(x, y, z, "minecraft:oak_log[axis=z]")
    rack(g, 0, 2, 1); rack(g, 6, 8, 1)
    g.set(4, 0, 1, "minecraft:mangrove_fence"); g.set(4, 1, 1, "minecraft:iron_block"); g.set(4, 2, 1, "minecraft:iron_bars")
    pole(g, 0, 0, 5, side=1); pole(g, 8, 0, 5, side=-1)
    return g


# ---------------------------------------------------------------------------------------------- Market 15x12x11, lõi (7,0,5)
def stall(g, x0, x1, z0, z1, canopy):
    for x, z in ((x0, z0), (x1, z0), (x0, z1), (x1, z1)):
        g.fill(x, 0, z, x, 2, z, PILLAR)
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            edge = x in (x0, x1) or z in (z0, z1)
            if edge:
                g.set(x, 3, z, BEAM)
            g.set(x, 4, z, canopy)
    for x in range(x0 + 1, x1):
        for z in range(z0 + 1, z1):
            g.set(x, 5, z, canopy)
    g.set((x0 + x1) // 2, 2, z0, "minecraft:lantern[hanging=true]")


def market():
    """Chợ sân trong: hai quầy mái bạt (đỏ, xanh nhạt), cổng lầu hai tầng ở phía sau, lan can quanh nền, hàng hóa, thùng, rơm."""
    g = Grid(15, 12, 11)
    stone_ground(g, 0, 14, 0, 10)
    rail = set()
    for x in range(15):
        rail.add((x, 0)); rail.add((x, 10))
    for z in range(11):
        rail.add((0, z)); rail.add((14, z))
    for x in (6, 7, 8):
        rail.discard((x, 0))
    for (x, z) in sorted(rail):
        g.set(x, 0, z, fence_at(rail, x, z))
    stall(g, 1, 4, 2, 5, "minecraft:red_wool")
    stall(g, 10, 13, 2, 5, "minecraft:light_blue_wool")
    for (x, y, z, b) in ((2, 0, 3, "melon"), (3, 0, 3, "pumpkin"), (2, 0, 4, "hay_block"), (3, 0, 4, "barrel[facing=up]"),
                         (11, 0, 3, "chest[facing=south,type=single]"), (12, 0, 3, "barrel[facing=up]"), (11, 0, 4, "bookshelf"), (12, 0, 4, "composter")):
        g.set(x, y, z, "minecraft:" + b)
    # --- cổng lầu phía sau (x5..9, z7..9), mái hai tầng
    wall_rect(g, 5, 9, 7, 9, 0, 2, pillars_x=(5, 9), door=(6, 8))
    air(g, 6, 0, 8, 8, 2, 8)
    for x in range(5, 10):
        for z in (7, 9):
            g.set(x, 3, z, BEAM)
    g.set(5, 3, 8, BEAM); g.set(9, 3, 8, BEAM)
    g.set(7, 3, 7, TEAM)
    g.set(6, 2, 7, "minecraft:lantern[hanging=true]"); g.set(8, 2, 7, "minecraft:lantern[hanging=true]")
    hip(g, 4, 10, 6, 10, 4, ROOF_G, horn=True)
    hip(g, 5, 9, 7, 9, 5, ROOF_G)
    for x in (6, 7, 8):
        for y in (6, 7):
            g.set(x, y, 8, PILLAR if x in (6, 8) else PLASTER)
    g.set(7, 6, 8, TEAM)
    hip(g, 5, 9, 7, 9, 8, ROOF, horn=True)
    g.fill(6, 9, 8, 8, 9, 8, tiles(ROOF))
    g.fill(6, 10, 8, 8, 10, 8, RIDGE)
    g.set(6, 11, 8, HORN); g.set(8, 11, 8, HORN)
    # --- sân: hàng hóa
    for (x, y, z, b) in ((1, 0, 7, "hay_block"), (1, 0, 8, "barrel[facing=up]"), (1, 1, 8, "barrel[facing=up]"), (2, 0, 8, "barrel[facing=up]"),
                         (13, 0, 7, "chest[facing=west,type=single]"), (13, 0, 8, "barrel[facing=up]"), (13, 1, 8, "barrel[facing=up]"), (12, 0, 8, "barrel[facing=up]"),
                         (1, 0, 1, "hay_block"), (2, 0, 1, "hay_block"), (13, 0, 1, "barrel[facing=up]"), (5, 0, 3, "barrel[facing=up]"), (9, 0, 3, "barrel[facing=up]")):
        g.set(x, y, z, "minecraft:" + b)
    return g


# ---------------------------------------------------------------------------------------------- Monastery 15x14x13, lõi (7,0,6)
def _hall_gable(g, x0, x1, name, door_side):
    """Điện nhỏ 5x7 (x0..x1, z2..8): tường x0+1..x1-1, z3..7, mái hai dốc dọc theo z, cửa mở về phía sân."""
    wx0, wx1 = x0 + 1, x1 - 1
    wall_rect(g, wx0, wx1, 3, 7, 0, 2, pillars_x=((wx0 + wx1) // 2,))
    for z in range(3, 8):
        g.set(wx0, 3, z, BEAM); g.set(wx1, 3, z, BEAM)
    dx = wx1 if door_side == "east" else wx0
    air(g, dx, 0, 5, dx, 1, 5)
    g.set(dx, 2, 5, BEAM)
    for z in (4, 6):
        wx = wx0 if door_side == "east" else wx1
        g.set(wx, 1, z, "minecraft:white_stained_glass_pane[north=true,south=true]")
    gable(g, 2, 8, x0, x1, 3, name, "z")
    gable_fill(g, 3, x0, x1, 3, "z"); gable_fill(g, 7, x0, x1, 3, "z")
    g.set((x0 + x1) // 2, 3, 3, TEAM)


def monastery():
    """Tu viện: sân lát đá, hai điện (xám, xanh) hai bên, tháp chùa bốn tầng ở phía sau, cổng, đèn đá, cây cảnh. Lõi (lư hương) ở giữa sân."""
    g = Grid(15, 14, 13)
    yard_dirt(g)
    stone_ground(g, 0, 14, 1, 12)
    rail = set()
    for x in list(range(0, 5)) + list(range(10, 15)):
        rail.add((x, 1))
    for z in range(1, 13):
        rail.add((0, z)); rail.add((14, z))
    for x in range(15):
        rail.add((x, 12))
    for (x, z) in sorted(rail):
        g.set(x, 0, z, fence_at(rail, x, z))
    _hall_gable(g, 0, 4, ROOF, "east")
    _hall_gable(g, 10, 14, ROOF_G, "west")
    # --- tháp chùa
    wall_rect(g, 6, 8, 8, 10, 0, 2, pillars_x=())
    air(g, 7, 0, 8, 7, 1, 8)
    g.set(7, 2, 8, BEAM)
    hip(g, 5, 9, 7, 11, 3, ROOF)
    for y0 in (4, 7, 10):
        wall_rect(g, 6, 8, 8, 10, y0, y0 + 1, pillars_x=())
        hip(g, 5, 9, 7, 11, y0 + 2, ROOF, horn=(y0 == 10))
    g.set(7, 5, 8, TEAM)
    g.set(7, 13, 9, "minecraft:mangrove_fence")
    # --- cổng
    for x in (6, 8):
        g.fill(x, 0, 1, x, 3, 1, PILLAR)
    g.set(7, 3, 1, TEAM)
    g.set(7, 2, 1, "minecraft:lantern[hanging=true]")
    hip(g, 5, 9, 0, 2, 4, ROOF_G, horn=False)
    # --- sân: đèn đá, cây cảnh
    for x in (5, 9):
        g.set(x, 0, 3, "minecraft:stone_brick_wall"); g.set(x, 1, 3, "minecraft:stone_brick_wall"); g.set(x, 2, 3, "minecraft:lantern[hanging=false]")
    g.set(6, 0, 5, "minecraft:potted_oak_sapling"); g.set(8, 0, 5, "minecraft:potted_oak_sapling")
    for (x, y, z) in ((2, 0, 10), (12, 0, 10)):
        g.set(x, y, z, "minecraft:hay_block")
    pole(g, 4, 2, 5, side=-1) if False else None
    return g


# ---------------------------------------------------------------------------------------------- University 15x11x13, lõi (7,0,6)
def university():
    """Học viện: sảnh sau hai tầng mái có kệ sách, dãy nhà trước có cổng giữa, đài thiên văn bên phải (cầu đồng), sân trong lát đá."""
    g = Grid(15, 11, 13)
    yard_dirt(g)
    stone_ground(g, 1, 13, 0, 12)
    # --- sảnh sau (R0 x1..13, z7..12)
    for x in range(2, 13):
        for y in range(3):
            g.set(x, y, 11, PILLAR if x % 2 == 0 and x in (2, 12) else PLASTER)
    for z in (9, 10):
        for y in range(3):
            g.set(2, y, z, PLASTER); g.set(12, y, z, PLASTER)
    for x in range(2, 13, 2):
        g.fill(x, 0, 8, x, 2, 8, PILLAR)
    for y in range(3):
        g.set(2, y, 8, PILLAR); g.set(12, y, 8, PILLAR); g.set(2, y, 11, PILLAR); g.set(12, y, 11, PILLAR)
    for x in range(3, 12):
        g.set(x, 0, 10, "minecraft:bookshelf"); g.set(x, 1, 10, "minecraft:bookshelf")
    g.set(7, 0, 9, "minecraft:lectern"); g.set(5, 0, 9, "minecraft:barrel[facing=up]"); g.set(9, 0, 9, "minecraft:barrel[facing=up]")
    hip(g, 1, 13, 7, 12, 3, ROOF_G, horn=True)
    hip(g, 2, 12, 8, 11, 4, ROOF_G)
    wall_rect(g, 3, 11, 9, 10, 5, 5, pillars_x=(3, 7, 11))
    g.set(7, 5, 9, TEAM)
    hip(g, 2, 12, 8, 11, 6, ROOF, horn=True)
    hip(g, 3, 11, 9, 10, 7, ROOF, horn=True)
    # --- dãy nhà trước (R0 x1..13, z0..3), cổng giữa x6..8
    wall_rect(g, 2, 12, 1, 2, 0, 2, pillars_x=(2, 5, 9, 12))
    air(g, 6, 0, 1, 8, 1, 2)
    for x in (6, 7, 8):
        for z in (1, 2):
            g.set(x, 2, z, BEAM)
    g.set(7, 2, 1, TEAM)
    g.set(6, 1, 1, "minecraft:lantern[hanging=true]") if False else None
    hip(g, 1, 13, 0, 3, 3, ROOF_G, horn=True)
    hip(g, 2, 12, 1, 2, 4, ROOF_G)
    for x in range(3, 12):
        for z in (1, 2):
            g.set(x, 5, z, RIDGE)
    # --- điện trái nhỏ (x1..3, z4..6)
    wall_rect(g, 1, 3, 4, 6, 0, 2, pillars_x=())
    air(g, 3, 0, 5, 3, 1, 5)
    g.set(3, 2, 5, BEAM)
    hip(g, 1, 3, 4, 6, 3, ROOF_G)
    g.set(2, 4, 5, RIDGE)
    # --- đài thiên văn phải (x11..13, z4..6)
    wall_rect(g, 11, 13, 4, 6, 0, 2, pillars_x=())
    air(g, 11, 0, 5, 11, 1, 5)
    g.set(11, 2, 5, BEAM)
    for x in range(11, 14):
        for z in range(4, 7):
            g.set(x, 3, z, BEAM)
    ringc = {(x, z) for x in range(11, 14) for z in range(4, 7) if x in (11, 13) or z in (4, 6)}
    for (x, z) in sorted(ringc):
        g.set(x, 4, z, fence_at(ringc, x, z))
    g.set(12, 4, 5, "minecraft:copper_block")
    g.set(12, 5, 5, "minecraft:lightning_rod[facing=up]")
    # --- sân + đồ vật
    g.set(5, 0, 6, "minecraft:barrel[facing=up]"); g.set(9, 0, 6, "minecraft:lectern")
    g.set(6, 0, 4, "minecraft:chest[facing=south,type=single]")
    g.set(1, 0, 8, "minecraft:chest[facing=east,type=single]") if False else None
    pole(g, 0, 1, 6, side=1)
    g.set(13, 0, 0, "minecraft:stone_brick_wall"); g.set(13, 1, 0, "minecraft:lantern[hanging=false]")
    return g


# ---------------------------------------------------------------------------------------------- Siege Workshop 15x13x13, lõi (7,0,6)
def siege_workshop():
    """Xưởng công thành: sảnh mở bốn phía (cột đỏ cao 5), mái xanh + mái hai dốc xám, lò rèn ở vách sau, khung máy, gỗ cây, bánh xe."""
    g = Grid(15, 13, 13)
    yard_dirt(g)
    stone_ground(g, 1, 13, 1, 11)
    for x in (2, 7, 12):
        for z in (2, 6, 10):
            if (x, z) == (7, 6):
                continue
            g.fill(x, 0, z, x, 4, z, PILLAR)
    for x in range(2, 13):
        g.set(x, 5, 2, BEAM); g.set(x, 5, 10, BEAM)
    for z in range(2, 11):
        g.set(2, 5, z, BEAM); g.set(12, 5, z, BEAM); g.set(7, 5, z, BEAM)
    for x in range(3, 12):                                                # vách sau
        if x == 7:
            continue
        for y in range(5):
            g.set(x, y, 10, PLASTER)
    for y in range(3):
        g.set(3, y, 9, STONE); g.set(4, y, 9, STONE)
    g.set(3, 0, 9, "minecraft:furnace[facing=north,lit=true]")
    g.set(4, 0, 9, "minecraft:anvil[facing=north]")
    hip(g, 1, 13, 1, 11, 6, ROOF_G, horn=True)
    hip(g, 2, 12, 2, 10, 7, ROOF_G)
    gable(g, 3, 11, 3, 9, 8, ROOF, "x")
    gable_fill(g, 3, 3, 9, 8, "x"); gable_fill(g, 11, 3, 9, 8, "x")
    g.set(3, 9, 6, TEAM); g.set(11, 9, 6, TEAM)
    g.set(7, 4, 2, "minecraft:lantern[hanging=true]") if False else None
    g.set(7, 4, 3, "minecraft:lantern[hanging=true]") if False else None
    for (x, z) in ((5, 2), (9, 2), (5, 10), (9, 10)):
        pass
    # --- khung máy công thành bên trái
    for z in (4, 5, 6, 7):
        g.set(4, 0, z, "minecraft:spruce_log[axis=z]")
    for z in (5, 6):
        g.fill(4, 1, z, 4, 3, z, "minecraft:mangrove_fence")
    g.set(4, 4, 5, "minecraft:spruce_log[axis=z]"); g.set(4, 4, 6, "minecraft:spruce_log[axis=z]")
    for z in (5, 6):
        g.set(3, 0, z, "minecraft:spruce_trapdoor[facing=east,half=bottom,open=true]")
        g.set(5, 0, z, "minecraft:spruce_trapdoor[facing=west,half=bottom,open=true]")
    # --- thân cây phá cổng bên phải
    for x in (9, 10, 11):
        g.set(x, 1, 8, "minecraft:dark_oak_log[axis=x]")
    for x in (9, 11):
        g.set(x, 0, 8, "minecraft:mangrove_fence")
    rack(g, 9, 11, 4)
    for (x, y, z) in ((2, 0, 1), (3, 0, 1), (4, 0, 1), (2, 1, 1), (3, 1, 1)):
        g.set(x, y, z, "minecraft:spruce_log[axis=x]")
    for (x, y, z) in ((10, 0, 1), (11, 0, 1), (12, 0, 1), (11, 1, 1)):
        g.set(x, y, z, "minecraft:stripped_spruce_log[axis=x]")
    barrel_at(g, 11, 0, 3); barrel_at(g, 12, 0, 4); barrel_at(g, 3, 0, 3)
    pole(g, 0, 0, 7, side=1); pole(g, 14, 0, 7, side=-1)
    return g


ASIA = {"house": house, "barracks": barracks, "archery_range": archery_range,
        "town_center": town_center, "lumber_camp": lumber_camp, "mining_camp": mining_camp, "mill": mill,
        "stable": stable, "blacksmith": blacksmith, "market": market, "monastery": monastery,
        "university": university, "siege_workshop": siege_workshop}
