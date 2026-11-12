"""Siege Workshop (xưởng công thành) theo ảnh AoE2: nhà kho khung gỗ trên nền đá, tường vữa trắng giữa các cột gỗ sẫm, mái ngói hai dốc nhô ra phía trước,
mặt trước mở rộng (cửa đôi mở sát cột), bên trong đang lắp Battering Ram và Mangonel, ngoài sân có cần cẩu gỗ đang nhấc khúc gỗ, bánh xe, đống gỗ, thùng, cờ xanh màu đội.
15x14x13 (x, y, z), mặt trước là -z. Lõi (trụ lắp ráp) ở (7,0,6) giữa nhà."""
from bgrid import Grid, drop_layer
from military_buildings import hsh, gable_roof, tile_pick, bush

W, H, D = 15, 14, 13        # v193: siege_workshop() bỏ 1 lớp (y=4) nên Building cao 13 (thấp hơn 1 block cho đỡ che tầm nhìn)
LOG = "minecraft:dark_oak_log"
PLANK = "minecraft:spruce_planks"
DPLANK = "minecraft:dark_oak_planks"
PLASTER = "minecraft:calcite"
X0, X1, Z0, Z1 = 2, 12, 4, 11          # thân nhà (tường ngoài)
BAY0, BAY1 = 5, 9                       # cửa lớn mặt trước (x)
POSTS_X = (2, 4, 7, 10, 12)
POSTS_Z = (4, 8, 11)


def base_course(x, y, z):
    k = hsh(x, y, z) % 5
    return "minecraft:cobblestone" if k == 0 else ("minecraft:mossy_stone_bricks" if k == 1 else "minecraft:stone_bricks")


def siege_workshop():
    g = Grid(W, H, D)
    # ---- nền: cỏ rìa, sân đất nén / sỏi, lối đá lát từ cửa ra
    for x in range(W):
        for z in range(D):
            k = hsh(x, z) % 9
            border = x in (0, W - 1) or z in (0, D - 1)
            if border:
                g.set(x, -1, z, "minecraft:coarse_dirt" if k < 2 else "minecraft:grass_block")
            else:
                g.set(x, -1, z, "minecraft:gravel" if k == 0 else ("minecraft:coarse_dirt" if k < 4 else "minecraft:dirt_path"))
    for x in range(BAY0 - 1, BAY1 + 2):
        for z in range(0, 4):
            g.set(x, -1, z, "minecraft:cobblestone" if (x + z) % 2 else "minecraft:stone_bricks")
    # ---- sàn
    for x in range(X0, X1 + 1):
        for z in range(Z0, Z1 + 1):
            g.set(x, -1, z, "minecraft:cobblestone")
            edge = x in (X0, X1) or z in (Z0, Z1)
            g.set(x, 0, z, DPLANK if edge else (PLANK if (x * 3 + z) % 4 else "minecraft:spruce_slab[type=double]"))
    # ---- tường: chân đá (y1), khung gỗ sẫm + vữa (y2-4), xà ngang (y5)
    for x in range(X0, X1 + 1):
        for z in range(Z0, Z1 + 1):
            if not (x in (X0, X1) or z in (Z0, Z1)):
                continue
            along_x = z in (Z0, Z1)
            post = (x in POSTS_X) if along_x else (z in POSTS_Z)
            if x in (X0, X1) and z in (Z0, Z1):
                post = True
            g.set(x, 1, z, base_course(x, 1, z))
            for y in (2, 3, 4):
                if post:
                    g.set(x, y, z, LOG + "[axis=y]")
                else:
                    win = y == 3 and not (along_x and z == Z0) and (x + z) % 2 == 0
                    g.set(x, y, z, "minecraft:glass_pane[%s]" % ("east=true,west=true" if along_x else "north=true,south=true") if win else PLASTER)
            g.set(x, 5, z, LOG + ("[axis=x]" if along_x else "[axis=z]"))
    # cửa lớn mặt trước: trống y1-3, xà đỡ bằng dầm + hai dầm chống góc
    for x in range(BAY0, BAY1 + 1):
        for y in (1, 2, 3, 4):
            g.set(x, y, Z0, "minecraft:air")
        g.set(x, 5, Z0, LOG + "[axis=x]")
    g.set(BAY0, 4, Z0, "minecraft:dark_oak_stairs[facing=east,half=top,shape=straight]")
    g.set(BAY1, 4, Z0, "minecraft:dark_oak_stairs[facing=west,half=top,shape=straight]")
    for y in (1, 2, 3, 4):                                        # hai cánh cửa mở áp sát cột
        g.set(4, y, Z0 - 1, "minecraft:spruce_trapdoor[facing=north,half=bottom,open=true]")
        g.set(10, y, Z0 - 1, "minecraft:spruce_trapdoor[facing=north,half=bottom,open=true]")
    for y in (1, 2, 3):                                           # cửa sau
        g.set(7, y, Z1, "minecraft:air")
    g.set(7, 4, Z1, LOG + "[axis=x]")
    # ---- mái: sống mái theo z, nhô ra 1 ô trước / hai bên; đầu hồi trước và sau
    gable_roof(g, "z", 6, 1, 13, 3, 12, tile_pick("spruce", "jungle", 2))
    for z in range(Z0, Z1 + 1):                                   # lấp khe dưới mái ở hai bức tường dài
        for x in (X0, X1):
            g.set(x, 6, z, DPLANK)
    for x in range(X0, X1 + 1):                                   # đầu hồi: ván + cột + cửa sổ tròn nhỏ
        i = min(x - 1, 13 - x)
        for y in range(6, 6 + i):
            for z in (Z0, Z1):
                g.set(x, y, z, PLASTER if (x + y) % 2 == 0 and x not in (4, 7, 10) else PLANK)
    for x in (4, 7, 10):
        for y in range(6, 6 + min(x - 1, 13 - x)):
            for z in (Z0, Z1):
                g.set(x, y, z, LOG + "[axis=y]")
    for z in (Z0,):
        g.set(7, 9, z, "minecraft:glass_pane[north=true,south=true]")
        g.set(7, 10, z, "minecraft:glass_pane[north=true,south=true]")
        for x, y in ((5, 6), (9, 6)):
            g.set(x, y, z, "minecraft:dark_oak_stairs[facing=east,half=bottom,shape=straight]" if x == 5 else "minecraft:dark_oak_stairs[facing=west,half=bottom,shape=straight]")
    # ---- trong nhà: xà ngang + đèn treo
    for z in (6, 9):
        for x in range(X0 + 1, X1):
            g.set(x, 5, z, LOG + "[axis=x]")
    for x, z in ((4, 6), (10, 6), (4, 9), (10, 9)):
        g.set(x, 4, z, "minecraft:lantern[hanging=true]")
    # Battering Ram đang lắp (trái): khúc gỗ, khung chữ A, bánh xe, đầu bịt sắt
    for z in range(5, 11):
        g.set(4, 2, z, "minecraft:stripped_oak_log[axis=z]")
    g.set(4, 2, 4, "minecraft:air")
    g.set(4, 2, 5, "minecraft:iron_block")
    for z in (6, 9):
        for x in (3, 5):
            g.set(x, 1, z, "minecraft:dark_oak_fence"); g.set(x, 2, z, "minecraft:dark_oak_fence")
        g.set(3, 3, z, "minecraft:spruce_stairs[facing=east,half=bottom,shape=straight]")
        g.set(5, 3, z, "minecraft:spruce_stairs[facing=west,half=bottom,shape=straight]")
        g.set(4, 3, z, PLANK)
    for z in (6, 9):                                              # bánh xe hai bên
        g.set(3, 0, z, DPLANK)
    for z in (5, 7, 8, 10):
        g.set(3, 1, z, "minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true]")
        g.set(5, 1, z, "minecraft:dark_oak_trapdoor[facing=west,half=bottom,open=true]")
    # Mangonel đang dựng (phải): đế, hai trụ, trục, cần ném, gáo
    for x in range(9, 12):
        for z in range(6, 11):
            g.set(x, 1, z, "minecraft:dark_oak_slab[type=bottom]")
    for z in (7, 10):
        for y in (1, 2, 3):
            g.set(10, y, z, LOG + "[axis=y]")
    g.set(10, 3, 8, LOG + "[axis=z]"); g.set(10, 3, 9, LOG + "[axis=z]")
    g.set(11, 3, 8, "minecraft:spruce_fence"); g.set(11, 3, 9, "minecraft:spruce_fence")
    g.set(11, 4, 8, "minecraft:spruce_fence")
    g.set(11, 5, 8, "minecraft:cauldron")
    for z in (6, 10):
        g.set(9, 1, z, "minecraft:barrel[facing=up]")
    g.set(9, 2, 6, "minecraft:cobblestone")                       # tảng đá đợi nạp
    # quầy thợ sau lưng + giá đồ nghề
    g.set(5, 1, Z1 - 1, "minecraft:crafting_table"); g.set(6, 1, Z1 - 1, "minecraft:grindstone[face=floor,facing=north]")
    g.set(8, 1, Z1 - 1, "minecraft:anvil[facing=east]"); g.set(9, 1, Z1 - 1, "minecraft:chest[facing=north]")
    g.set(7, 1, 10, "minecraft:barrel[facing=up]")
    # ---- cờ xanh màu đội + đèn ở trụ trước
    g.set(3, 3, Z0 - 1, "minecraft:blue_wall_banner[facing=north]")
    g.set(11, 3, Z0 - 1, "minecraft:blue_wall_banner[facing=north]")
    # ---- bậc thềm cửa
    for x in range(BAY0, BAY1 + 1):
        g.set(x, 0, Z0 - 1, "minecraft:stone_brick_slab[type=bottom]")
    # ---- cần cẩu gỗ ở sân trước trái, đang nhấc một khúc gỗ
    for y in range(0, 8):
        g.set(1, y, 2, LOG + "[axis=y]")
    for x in range(1, 5):
        g.set(x, 7, 2, LOG + "[axis=x]")
    g.set(2, 6, 2, "minecraft:dark_oak_stairs[facing=east,half=top,shape=straight]")
    for y in (4, 5, 6):
        g.set(3, y, 2, "minecraft:chain[axis=y]")
    for x in range(2, 5):
        g.set(x, 3, 2, "minecraft:stripped_oak_log[axis=x]")
    g.set(1, -1, 2, "minecraft:stone_bricks")
    # ---- sân: bánh xe dựng, đống gỗ, thùng, ván xếp, hàng rào, đèn
    for z in (7, 8, 9):                                           # đống gỗ bên trái nhà
        g.set(0, 0, z, "minecraft:stripped_oak_log[axis=z]"); g.set(1, 0, z, "minecraft:stripped_oak_log[axis=z]")
    for z in (8, 9):
        g.set(0, 1, z, "minecraft:stripped_oak_log[axis=z]")
    for z in (5, 6):                                              # bánh xe dựng sát tường trái
        g.set(1, 0, z, "minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true]")
        g.set(1, 1, z, "minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true]")
    for z in (5, 6, 7):                                           # ván xếp + thùng bên phải nhà
        g.set(13, 0, z, PLANK); g.set(14, 0, z, PLANK)
    g.set(13, 1, 6, PLANK); g.set(14, 1, 6, PLANK)
    g.set(13, 0, 9, "minecraft:barrel[facing=up]"); g.set(14, 0, 9, "minecraft:barrel[facing=up]"); g.set(14, 0, 10, "minecraft:barrel[facing=up]")
    g.set(13, 1, 9, "minecraft:barrel[facing=up]")
    for x in (12, 13, 14):                                        # hàng rào sân trước phải
        g.set(x, 0, 1, "minecraft:oak_fence")
    g.set(11, 0, 1, "minecraft:oak_fence"); g.set(11, 1, 1, "minecraft:lantern[hanging=false]")
    g.set(3, 0, 1, "minecraft:oak_fence"); g.set(3, 1, 1, "minecraft:lantern[hanging=false]")
    for x, z in ((0, 3), (14, 3), (0, 12), (14, 12), (6, 12), (9, 12), (1, 12), (13, 4), (0, 5)):
        if g.b.get((x, 0, z)) is None:
            bush(g, x, 0, z)
    for x in range(W):
        for z in range(D):
            if g.b.get((x, 0, z)) is None and g.b.get((x, -1, z)) == "minecraft:grass_block":
                h = hsh(x, z, 7) % 100
                if h < 22:
                    g.set(x, 0, z, "minecraft:grass")
                elif h < 28:
                    g.set(x, 0, z, "minecraft:poppy" if h % 2 else "minecraft:dandelion")
    g = drop_layer(g, 4)                                          # v193: thấp hơn 1 block (bỏ lớp tường y=4); xà ngang y=5 -> 4, mái tụt theo
    for x, z in ((4, 6), (10, 6), (4, 9), (10, 9)):               # đèn treo dưới xà (xà giờ ở y=4, đèn ở y=3)
        g.set(x, 3, z, "minecraft:lantern[hanging=true]")
    return g
