"""Market (chợ) kiểu Tây Âu theo ảnh AoE2: sảnh nửa gỗ hai tầng mái dốc dài ở bên trái, cột cẩu/đèn canh trên nóc, sân chợ ở giữa,
hai dãy quầy mái che sọc (dọc mép phải và dọc phía trước) chất thùng, bao, dưa, rơm. 15x12x11, mặt trước là -z. Lõi (bàn giao dịch) ở (7,0,5) ngay sân."""
from bgrid import Grid, stairs
from military_buildings import stone, hsh, gable_roof, tile_pick, DLOG, PLASTER, bush
from university_building import walls

W, H, D = 15, 12, 11
AWN = ("minecraft:white_wool", "minecraft:orange_wool")


def awning(g, x, y, z, k):
    g.set(x, y, z, "minecraft:blue_wool" if k == 0 else AWN[k % 2])


def stall_goods(g, x, z, kind):
    """Hàng trên bàn quầy (y=1) cạnh quầy: thùng, bao rơm, dưa, bí, rương."""
    goods = ("minecraft:barrel[facing=up]", "minecraft:hay_block", "minecraft:melon", "minecraft:pumpkin", "minecraft:chest[facing=west]",
             "minecraft:barrel[facing=up]", "minecraft:composter")
    g.set(x, 0, z, "minecraft:spruce_planks")
    g.set(x, 1, z, goods[(kind + hsh(x, z)) % len(goods)])


def market():
    g = Grid(W, H, D)
    # ---- nền sân: sỏi/đất, lối đá từ cổng trước tới bàn giao dịch
    for x in range(W):
        for z in range(D):
            k = hsh(x, z, 4) % 9
            g.set(x, -1, z, "minecraft:gravel" if k == 0 else ("minecraft:coarse_dirt" if k < 3 else "minecraft:dirt_path"))
    for z in range(0, 6):
        for x in (6, 7, 8):
            g.set(x, -1, z, "minecraft:stone_bricks" if (x + z) % 2 else "minecraft:cobblestone")
    # ---- sảnh nửa gỗ (x0..6, z4..10): nền đá, sàn ván
    for x in range(0, 7):
        for z in range(4, 11):
            g.set(x, -1, z, "minecraft:stone_bricks")
            edge = x in (0, 6) or z in (4, 10)
            g.set(x, 0, z, stone(x, 0, z) if edge else ("minecraft:cobblestone" if (x + z) % 4 == 0 else "minecraft:spruce_planks"))
    walls(g, 0, 6, 4, 10, 4, ridge="x", post_every=3, win_rows=((2,), (3,)))
    for y in (1, 2, 3):                                              # cửa trước sảnh
        g.set(3, y, 4, "minecraft:air")
    g.set(3, 4, 4, f"{DLOG}[axis=x]")
    g.set(2, 2, 4, "minecraft:blue_wool"); g.set(4, 2, 4, "minecraft:blue_wool")
    g.set(6, 1, 7, "minecraft:air"); g.set(6, 2, 7, "minecraft:air")     # cửa hông ra sân chợ (tường đông)
    gable_roof(g, "x", 5, 4, 10, 0, 6, tile_pick("birch", "spruce", 2))
    # ---- cột cẩu + đèn canh trên nóc
    for y in (9, 10, 11):
        g.set(1, y, 7, "minecraft:spruce_fence")
    g.set(2, 11, 7, "minecraft:spruce_fence"); g.set(3, 11, 7, "minecraft:spruce_fence")
    g.set(3, 10, 7, "minecraft:lantern[hanging=true]")
    # ---- trong sảnh: kho hàng
    for x in (1, 2, 4, 5):
        g.set(x, 1, 9, "minecraft:barrel[facing=up]")
    g.set(1, 2, 9, "minecraft:barrel[facing=up]"); g.set(5, 2, 9, "minecraft:chest[facing=north]")
    g.set(5, 1, 6, "minecraft:hay_block"); g.set(1, 1, 6, "minecraft:hay_block"); g.set(1, 2, 6, "minecraft:hay_block")
    g.set(3, 1, 9, "minecraft:lectern[facing=south,has_book=false,powered=false]")
    # ---- dãy quầy phải (x12..14, z1..9): mái sọc, bàn hàng ở x=13
    for z in range(1, 10):
        for x in (12, 14):
            if z in (1, 5, 9):
                for y in (1, 2):
                    g.set(x, y, z, "minecraft:spruce_fence")
        awning(g, 12, 3, z, z % 3); awning(g, 13, 3, z, z % 3); awning(g, 14, 3, z, z % 3)
        if z % 2 == 0:
            stall_goods(g, 13, z, z)
        g.set(13, -1, z, "minecraft:coarse_dirt")
    for z in (1, 5, 9):
        g.set(12, 3, z, "minecraft:spruce_planks"); g.set(14, 3, z, "minecraft:spruce_planks")
    # ---- dãy quầy trước (x8..11, z0..2): mái sọc dọc mép trước
    for x in range(8, 12):
        for z in (0, 2):
            if x in (8, 11):
                for y in (1, 2):
                    g.set(x, y, z, "minecraft:spruce_fence")
        for z in (0, 1, 2):
            awning(g, x, 3, z, x % 3)
        if x in (9, 10):
            stall_goods(g, x, 1, x)
    for x, z in ((8, 0), (8, 2), (11, 0), (11, 2)):
        g.set(x, 3, z, "minecraft:spruce_planks")
    # ---- đồ trang trí sân: xe đẩy (cầu thang + thùng), thùng, bao, lồng
    g.set(10, 0, 6, "minecraft:barrel[facing=up]"); g.set(10, 0, 7, "minecraft:hay_block"); g.set(9, 0, 8, "minecraft:hay_block")
    g.set(9, 0, 6, "minecraft:spruce_stairs[facing=east,half=bottom,shape=straight]")
    g.set(11, 0, 8, "minecraft:chest[facing=west]")
    g.set(8, 0, 9, "minecraft:composter")
    for x, z in ((7, 0), (7, 10), (10, 3), (11, 4), (8, 7), (14, 0), (14, 10), (0, 0), (0, 3), (3, 0)):
        if g.b.get((x, 0, z)) is None and g.b.get((x, 1, z)) is None:
            bush(g, x, 0, z)
    return g
