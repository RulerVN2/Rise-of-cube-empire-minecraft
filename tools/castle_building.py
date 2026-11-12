"""Castle theo ảnh AoE2 (làm kỹ v91): tường thành đá có chân vát, trụ chống, lỗ châu mai + khe bắn tên, đường đi trên tường có lan can và cầu thang,
4 tháp góc tròn có gờ đỡ (machicolation) + cờ, nhà cổng cao có lưới sắt / cửa gỗ / cờ lớn / đèn, tòa chính giữa nhiều tầng có cửa sổ, dải đá trang trí, cờ xanh màu đội, nóc có lầu nhỏ + chóp xanh nhọn đỉnh vàng.
Sân trong: lát đá, giếng có mái, cọc tập, thùng, rơm, kệ vũ khí, đèn cột; ngoài tường: cầu gỗ, bụi cây, hoa.
21x32x21 (x, y, z), mặt trước là -z. Lõi (bục huấn luyện) ở (10,0,10) giữa tòa chính."""
from bgrid import Grid, stairs
from military_buildings import hsh, dummy, bush

W, H, D = 21, 28, 21
C = 10                                  # tâm
WALL_Y = 7                              # mặt đi bộ trên tường (y của tấm slab)
TOWER_Y = 11                            # đỉnh thân tháp góc
KEEP_Y = 13                             # đỉnh thân tòa chính
CORNERS = [(3, 3), (17, 3), (3, 17), (17, 17)]
SB = "minecraft:stone_bricks"
SLAB = "minecraft:stone_brick_slab[type=bottom]"
SLAB_T = "minecraft:stone_brick_slab[type=top]"


def blk(x, y, z):
    k = hsh(x, y, z) % 11
    if k == 0:
        return "minecraft:mossy_stone_bricks"
    if k <= 2:
        return "minecraft:cracked_stone_bricks"
    if k == 3:
        return "minecraft:cobblestone"
    return SB


def disc(cx, cz, r2):
    return {(x, z) for x in range(cx - 8, cx + 9) for z in range(cz - 8, cz + 9)
            if 0 <= x < W and 0 <= z < D and (x - cx) ** 2 + (z - cz) ** 2 <= r2}


def edge_of(cells):
    return {(x, z) for (x, z) in cells if any((x + dx, z + dz) not in cells for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)))}


def face_to(cx, cz, x, z):
    dx, dz = cx - x, cz - z
    if abs(dx) >= abs(dz):
        return "east" if dx > 0 else "west"
    return "south" if dz > 0 else "north"


def out_to(cx, cz, x, z):
    return {"east": "west", "west": "east", "south": "north", "north": "south"}[face_to(cx, cz, x, z)]


def shaft(g, cx, cz, r2, y1, slit_ys=(), band_ys=()):
    """Thân tháp tròn rỗng, chân vát (bậc thang đá ngoài), dải trang trí ở band_ys, khe bắn tên ở slit_ys."""
    cells = disc(cx, cz, r2)
    edge = edge_of(cells)
    for y in range(0, y1 + 1):
        for (x, z) in edge:
            g.set(x, y, z, "minecraft:chiseled_stone_bricks" if y in band_ys else blk(x, y, z))
    for (x, z) in cells - edge:
        g.set(x, 0, z, "minecraft:dark_oak_planks" if (x + z) % 2 else "minecraft:spruce_planks")
    for sy in slit_ys:
        for (x, z) in edge:
            if (x == cx or z == cz or abs(x - cx) == abs(z - cz)) and hsh(x, z, sy) % 2 == 0:
                g.set(x, sy, z, "minecraft:iron_bars")
    # chân vát: bậc thang ngoài chân tháp
    ring = disc(cx, cz, r2 + 3.2) - cells
    for (x, z) in ring:
        if any((x + dx, z + dz) in edge for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1))):
            g.set(x, 0, z, stairs("stone_brick_stairs", face_to(cx, cz, x, z)))
    return cells, edge


def crown(g, cx, cz, r2_in, y, flag=True, blue_trim=True):
    """Gờ đỡ (machicolation) nhô ra: vòng đá lớn hơn thân đặt trên bậc úp, rồi sàn + lỗ châu mai xen kẽ."""
    inner = disc(cx, cz, r2_in)
    big = disc(cx, cz, r2_in + 4.6)
    bedge = edge_of(big)
    for (x, z) in big:
        if (x, z) in inner:
            g.set(x, y, z, SLAB)
        else:
            g.set(x, y, z, SB)
    for (x, z) in bedge:
        if (x, z) not in inner:
            g.set(x, y - 1, z, stairs("stone_brick_stairs", face_to(cx, cz, x, z), "top"))
        if (x + z) % 2 == 0:
            g.set(x, y + 1, z, SB)
        else:
            g.set(x, y + 1, z, SLAB)
    # lỗ ném (machicolation) ở giữa mỗi mặt: iron bars ngay dưới gờ
    for (x, z) in bedge:
        if (x == cx or z == cz) and (x, z) not in inner:
            g.set(x, y - 1, z, "minecraft:iron_bars")
    return big, bedge


def pennant(g, x, y, z, length=3, h=2, dirx=1):
    """Cột cờ gỗ + cờ đuôi nheo xanh (blue_* đổi theo màu đội)."""
    for i in range(0, 6):
        g.set(x, y + i, z, "minecraft:oak_fence")
    for i in range(length):
        for j in range(h - (1 if i == length - 1 else 0)):
            xx = x + dirx * (i + 1)
            if 0 <= xx < W:
                g.set(xx, y + 5 - j, z, "minecraft:blue_wool")
    g.set(x, y + 6, z, "minecraft:gold_block")


def cone(g, cx, cz, y, r2s, block="minecraft:blue_wool"):
    for i, r2 in enumerate(r2s):
        for (x, z) in disc(cx, cz, r2):
            g.set(x, y + i, z, block)


def castle_full():
    g = Grid(W, H, D)
    # ============================================================ nền
    for x in range(W):
        for z in range(D):
            k = hsh(x, z) % 9
            inside = 1 <= x <= 19 and 1 <= z <= 19
            if not inside:
                g.set(x, -1, z, "minecraft:coarse_dirt" if k < 2 else "minecraft:grass_block")
            else:
                g.set(x, -1, z, "minecraft:cobblestone")
    # sân trong lát đá xen kẽ, đường chính từ cổng tới cửa tòa chính
    for x in range(3, 18):
        for z in range(3, 18):
            k = hsh(x, z) % 7
            g.set(x, -1, z, "minecraft:gravel" if k == 0 else ("minecraft:coarse_dirt" if k < 3 else "minecraft:dirt_path"))
    for x in range(9, 12):
        for z in range(0, 6):
            g.set(x, -1, z, SB if (x + z) % 2 else "minecraft:cobblestone")
    for z in range(3, 7):
        for x in range(8, 13):
            g.set(x, -1, z, SB if (x + z) % 2 else "minecraft:cobblestone")

    # ============================================================ 4 tháp góc
    tcells = set()
    for (cx, cz) in CORNERS:
        cells, edge = shaft(g, cx, cz, 6.6, TOWER_Y, slit_ys=(4, 8), band_ys=(6,))
        crown(g, cx, cz, 6.6, TOWER_Y + 1)
        tcells |= cells
        pennant(g, cx, TOWER_Y + 2, cz, dirx=1 if cx < C else -1)
    # cửa từ sân vào tháp (hướng về tâm)
    for (cx, cz) in CORNERS:
        dx = 1 if cx < C else -1
        dz = 1 if cz < C else -1
        for y in (1, 2):
            g.set(cx + dx * 2, y, cz, "minecraft:air")
        g.set(cx + dx * 2, 3, cz, SB)

    # ============================================================ tường rèm (dày 2) + đường đi trên tường
    def wall_cell(x, z):
        if (x, z) in tcells:
            return False
        front = z in (1, 2) and 6 <= x <= 14
        back = z in (18, 19) and 6 <= x <= 14
        left = x in (1, 2) and 6 <= z <= 14
        right = x in (18, 19) and 6 <= z <= 14
        return front or back or left or right

    for x in range(W):
        for z in range(D):
            if not wall_cell(x, z):
                continue
            outer = z == 1 or z == 19 or x == 1 or x == 19
            for y in range(0, WALL_Y):
                g.set(x, y, z, "minecraft:chiseled_stone_bricks" if y == 4 and outer and (x + z) % 5 == 0 else blk(x, y, z))
            if outer:
                g.set(x, WALL_Y, z, SB)
                g.set(x, WALL_Y + 1, z, SB if (x + z) % 2 == 0 else SLAB)       # lỗ châu mai
            else:
                g.set(x, WALL_Y, z, SLAB)                                       # sàn đi bộ
                g.set(x, WALL_Y + 1, z, "minecraft:cobblestone_wall") if (x + z) % 2 == 0 else None  # lan can (thấp, mặt trong)
    # chân vát tường: bậc nhỏ + trụ chống (buttress) cứ 4 ô
    for x in range(6, 15):
        for (z, f) in ((0, "north"), (20, "south")):
            if x not in (9, 10, 11) or z == 20:
                g.set(x, 0, z, stairs("stone_brick_stairs", f)) if (0 <= z < D) and (x, 0, z) not in g.b else None
    for z in range(6, 15):
        for (x, f) in ((0, "west"), (20, "east")):
            g.set(x, 0, z, stairs("stone_brick_stairs", f)) if (x, 0, z) not in g.b else None
    for x in (7, 13):
        for y in range(0, WALL_Y):
            g.set(x, y, 0, SB)
        g.set(x, WALL_Y, 0, SLAB_T)
    for x in (7, 13):
        for y in range(0, WALL_Y):
            g.set(x, y, 20, SB)
        g.set(x, WALL_Y, 20, SLAB_T)
    for z in (8, 12):
        for y in range(0, WALL_Y):
            g.set(0, y, z, SB); g.set(20, y, z, SB)
        g.set(0, WALL_Y, z, SLAB_T); g.set(20, WALL_Y, z, SLAB_T)
    # khe bắn tên trên mặt tường
    for x in (8, 12):
        g.set(x, 3, 1, "minecraft:iron_bars"); g.set(x, 4, 1, "minecraft:iron_bars")
        g.set(x, 3, 19, "minecraft:iron_bars"); g.set(x, 4, 19, "minecraft:iron_bars")
    for z in (7, 10, 13):
        g.set(1, 3, z, "minecraft:iron_bars"); g.set(1, 4, z, "minecraft:iron_bars")
        g.set(19, 3, z, "minecraft:iron_bars"); g.set(19, 4, z, "minecraft:iron_bars")

    # ============================================================ nhà cổng (gatehouse) mặt trước: cao hơn tường, vòm, lưới sắt, cửa gỗ, cờ, đèn
    for x in range(8, 13):
        for z in (1, 2):
            for y in range(WALL_Y, 11):
                g.set(x, y, z, "minecraft:chiseled_stone_bricks" if y == 9 and x in (8, 12) else blk(x, y, z))
            g.set(x, 11, z, SB if (x + z) % 2 else SLAB)
    for x in (8, 12):
        for y in range(WALL_Y, 11):
            g.set(x, y, 0, SB)                                           # trụ gờ nhô ra hai bên
        g.set(x, 11, 0, SB); g.set(x, 12, 0, SLAB)
    for x in range(9, 12):                                              # lối đi + vòm
        for z in (1, 2):
            for y in range(0, 5):
                g.set(x, y, z, "minecraft:air")
            g.set(x, 5, z, SB if x == 10 else "minecraft:chiseled_stone_bricks")
    for z in (1, 2):
        g.set(9, 4, z, stairs("stone_brick_stairs", "east", "top"))
        g.set(11, 4, z, stairs("stone_brick_stairs", "west", "top"))
        g.set(10, 4, z, "minecraft:air")
    for y in (3, 4):                                                    # lưới sắt kéo lên một nửa
        for x in range(9, 12):
            g.set(x, y, 1, "minecraft:iron_bars")
    g.set(10, 4, 1, "minecraft:lantern[hanging=true]") if (10, 4, 1) not in g.b else None
    # cờ lớn + cờ nhỏ trên nhà cổng
    g.set(9, 8, 0, "minecraft:blue_wall_banner[facing=north]")
    g.set(11, 8, 0, "minecraft:blue_wall_banner[facing=north]")
    g.set(10, 8, 0, "minecraft:blue_wall_banner[facing=north]")
    pennant(g, 10, 12, 1, dirx=1)
    # cầu gỗ + lan can + cột đèn ở phía trước
    for x in range(9, 12):
        g.set(x, 0, 0, "minecraft:dark_oak_planks")

    # ============================================================ cầu thang lên đường đi (trái / phải)
    for i in range(0, 7):
        z = 14 - i
        for (x, f) in ((3, "north"), (17, "north")):
            g.set(x, i, z, stairs("stone_brick_stairs", f))
            for y in range(0, i):
                g.set(x, y, z, SB)
    g.set(3, WALL_Y, 7, SLAB); g.set(17, WALL_Y, 7, SLAB)

    # ============================================================ tòa chính (keep)
    cells, edge = shaft(g, C, C, 18.2, KEEP_Y, slit_ys=(), band_ys=(5, 10))
    # cửa sổ: hai tầng, kính + song sắt, ở các hướng chéo và bên
    for (x, z) in edge:
        dx, dz = x - C, z - C
        if (abs(dx) == abs(dz) or dx == 0 or dz == 0) and (x, z) != (C, C - 4):
            for y in (7, 8):
                g.set(x, y, z, "minecraft:glass_pane[%s]" % ("east=true,west=true" if abs(dz) > abs(dx) else "north=true,south=true"))
        if abs(dx) == 4 and abs(dz) == 1 or abs(dz) == 4 and abs(dx) == 1:
            g.set(x, 12, z, "minecraft:iron_bars")
            g.set(x, 13, z, "minecraft:iron_bars")
    # cửa chính: vòm hai tầng, hướng -z
    for x in (9, 10, 11):
        for y in (1, 2, 3):
            g.set(x, y, 6, "minecraft:air")
        g.set(x, 4, 6, "minecraft:chiseled_stone_bricks" if x != 10 else SB)
    g.set(9, 3, 6, stairs("stone_brick_stairs", "east", "top")); g.set(11, 3, 6, stairs("stone_brick_stairs", "west", "top"))
    for (x, z) in cells - edge:                                         # sàn gỗ, thảm xanh từ cửa tới lõi
        g.set(x, 0, z, "minecraft:dark_oak_planks" if (x + z) % 2 else "minecraft:spruce_planks")
    # tòa chính: gờ đỡ + lỗ châu mai
    crown(g, C, C, 18.2, KEEP_Y + 1, flag=False)
    # lầu nhỏ trên nóc (drum) có cửa sổ + cờ treo bốn phía, rồi chóp xanh nhọn đỉnh vàng
    dcells = disc(C, C, 9.4)
    dedge = edge_of(dcells)
    for y in range(KEEP_Y + 2, KEEP_Y + 6):
        for (x, z) in dedge:
            g.set(x, y, z, "minecraft:chiseled_stone_bricks" if y == KEEP_Y + 2 else blk(x, y, z))
    for (x, z) in dedge:
        if x == C or z == C or abs(x - C) == abs(z - C):
            g.set(x, KEEP_Y + 4, z, "minecraft:glass_pane[%s]" % ("east=true,west=true" if abs(z - C) > abs(x - C) else "north=true,south=true"))
    for (x, z) in dcells - dedge:
        g.set(x, KEEP_Y + 2, z, SLAB)
    cone(g, C, C, KEEP_Y + 6, [14.0, 10.5, 7.0, 4.2, 2.2, 1.0])
    for y in range(KEEP_Y + 12, KEEP_Y + 14):                          # v193: cột cờ ngắn hơn 1 block
        g.set(C, y, C, "minecraft:oak_fence")
    g.set(C, KEEP_Y + 14, C, "minecraft:gold_block")
    g.set(C + 1, KEEP_Y + 13, C, "minecraft:blue_wool"); g.set(C + 2, KEEP_Y + 13, C, "minecraft:blue_wool"); g.set(C + 1, KEEP_Y + 12, C, "minecraft:blue_wool")
    # cờ xanh treo trên tòa chính: hai bên cửa chính, hai bên + mặt sau
    for (x, z, f) in ((8, 5, "north"), (12, 5, "north"), (5, C, "west"), (15, C, "east"), (C, 15, "south")):
        for y in (8, 9, 10):
            if y == 8:
                g.set(x, y, z, f"minecraft:blue_wall_banner[facing={f}]") if (x, y, z) not in g.b else None
    for (x, z, f) in ((C - 1, 5, "north"), (C + 1, 5, "north")):
        g.set(x, 11, z, f"minecraft:blue_wall_banner[facing={f}]") if (x, 11, z) not in g.b else None
    # cờ treo bên trong sân trên tường rèm + trên tháp góc
    for x in (7, 13):
        g.set(x, 4, 3, "minecraft:blue_wall_banner[facing=south]") if (x, 4, 3) not in g.b else None
        g.set(x, 4, 17, "minecraft:blue_wall_banner[facing=north]") if (x, 4, 17) not in g.b else None
    for z in (8, 12):
        g.set(3, 4, z, "minecraft:blue_wall_banner[facing=east]") if (3, 4, z) not in g.b else None
        g.set(17, 4, z, "minecraft:blue_wall_banner[facing=west]") if (17, 4, z) not in g.b else None

    # ============================================================ trang trí sân
    # giếng có mái (trái)
    g.set(4, 0, 10, "minecraft:water_cauldron[level=3]")
    for (x, z) in ((3, 10), (5, 10), (4, 9), (4, 11)):
        g.set(x, 0, z, "minecraft:cobblestone_wall")
    for x in (3, 5):
        g.set(x, 1, 10, "minecraft:oak_fence"); g.set(x, 2, 10, "minecraft:oak_fence")
    for x in (3, 4, 5):
        g.set(x, 3, 10, "minecraft:spruce_slab[type=bottom]")
    # khu tập luyện (phải): cọc tập, kệ vũ khí
    dummy(g, 16, 8); dummy(g, 16, 12)
    for z in (9, 10, 11):
        g.set(17, 0, z, "minecraft:oak_fence"); g.set(17, 1, z, "minecraft:oak_fence")
    # thùng, rơm, đống gỗ
    for (x, z) in ((4, 5), (5, 5), (4, 15), (16, 15), (17, 15)):
        g.set(x, 0, z, "minecraft:barrel[facing=up]")
    g.set(4, 1, 5, "minecraft:barrel[facing=up]")
    for (x, z) in ((5, 15), (6, 15), (5, 16)):
        g.set(x, 0, z, "minecraft:hay_block")
    g.set(5, 1, 15, "minecraft:hay_block")
    # cột đèn dọc đường chính
    for (x, z) in ((8, 4), (12, 4)):
        g.set(x, 0, z, "minecraft:cobblestone_wall"); g.set(x, 1, z, "minecraft:cobblestone_wall"); g.set(x, 2, z, "minecraft:lantern[hanging=false]")
    # hai bên cổng ngoài: cột đèn + bụi cây + hoa
    for x in (7, 13):
        g.set(x, 0, 0, "minecraft:cobblestone_wall") if (x, 0, 0) not in g.b else None
    for (x, z) in ((0, 0), (20, 0), (0, 20), (20, 20), (6, 0), (14, 0), (0, 6), (20, 6), (0, 14), (20, 14)):
        if (x, 0, z) not in g.b:
            bush(g, x, 0, z)
    for (x, z) in ((5, 0), (15, 0), (0, 5), (20, 5), (6, 20), (14, 20), (0, 15), (20, 15), (2, 0), (18, 0), (4, 20), (16, 20)):
        if (x, 0, z) not in g.b:
            g.set(x, 0, z, ("minecraft:poppy", "minecraft:dandelion", "minecraft:cornflower")[hsh(x, z) % 3])
    # đèn lồng trong lối vào tòa chính
    g.set(10, 3, 7, "minecraft:lantern[hanging=true]") if (10, 4, 7) in g.b else None
    return g


CUT = (8, 12)          # v131: thu nhỏ Castle 21x21 -> 19x19 bằng cách bỏ hai cột x và hai hàng z (chi tiết vẫn nguyên, lõi vẫn ở giữa)


def castle():
    g = castle_full()
    n = W - len(CUT)
    out = Grid(n, H, n)
    m = lambda v: v - sum(1 for c in CUT if v > c)
    for (x, y, z), blk in g.b.items():
        if x in CUT or z in CUT:
            continue
        out.set(m(x), y, m(z), blk)
    return out
