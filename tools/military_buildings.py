"""Barracks, Archery Range, Stable theo ảnh tham khảo (mẫu khối vanilla). Mặt trước là -z; lõi ở (w//2, 0, d//2), y=-1 là lớp nền."""
import math
from bgrid import Grid, stairs

STONES = ("minecraft:stone_bricks", "minecraft:stone_bricks", "minecraft:cobblestone", "minecraft:stone_bricks", "minecraft:mossy_stone_bricks")
PLASTER = "minecraft:calcite"
DLOG = "minecraft:dark_oak_log"


def hsh(*a):
    v = 2166136261
    for x in a:
        v = ((v ^ (int(x) & 0xFFFFFFFF)) * 16777619) & 0xFFFFFFFF
    return v


def stone(x, y, z):
    return STONES[hsh(x, y, z) % len(STONES)]


def tile_pick(base="birch", alt="jungle", k=2):
    """Mái ngói be + nâu hồng xen kẽ như ảnh."""
    def pick(a, pos, i):
        return alt if hsh(a, pos, i) % 5 < k else base
    return pick


def gable_roof(g, ridge_axis, y0, lo, hi, a0, a1, pick):
    """Mái hai dốc. ridge_axis='x': sống mái chạy theo x, các hàng theo z từ lo..hi (lẻ hàng). 'z': ngược lại.
    pick(a, pos, i) -> tên vật liệu (hoặc 'hay' để đặt khối rơm). Trả về y của đỉnh sống mái."""
    mid = (lo + hi) // 2
    for pos in range(lo, hi + 1):
        i = min(pos - lo, hi - pos)
        for a in range(a0, a1 + 1):
            base = pick(a, pos, i)
            P = (lambda y, blk: g.set(a, y, pos, blk)) if ridge_axis == "x" else (lambda y, blk: g.set(pos, y, a, blk))
            if pos == mid:
                if base == "hay":
                    P(y0 + i, "minecraft:hay_block")
                else:
                    P(y0 + i, f"minecraft:{base}_planks")
                P(y0 + i + 1, f"minecraft:{'spruce' if base == 'hay' else base}_slab[type=bottom]")
            elif base == "hay":
                P(y0 + i, "minecraft:hay_block")
            else:
                if ridge_axis == "x":
                    face = "south" if pos < mid else "north"
                else:
                    face = "east" if pos < mid else "west"
                P(y0 + i, stairs(base + "_stairs", face))
    return y0 + (mid - lo)


def post(g, x, y0, y1, z, block=DLOG):
    g.fill(x, y0, z, x, y1, z, f"{block}[axis=y]")


def dummy(g, x, z, y=0):
    """Hình nộm tập: cọc, thân rơm, hai tay, đầu bí."""
    g.set(x, y, z, "minecraft:oak_fence")
    g.set(x, y + 1, z, "minecraft:oak_fence")
    g.set(x, y + 2, z, "minecraft:hay_block")
    g.set(x - 1, y + 2, z, "minecraft:stripped_oak_log[axis=x]")
    g.set(x + 1, y + 2, z, "minecraft:stripped_oak_log[axis=x]")
    g.set(x, y + 3, z, "minecraft:carved_pumpkin[facing=north]")


def bush(g, x, y, z):
    g.set(x, y, z, "minecraft:oak_leaves[persistent=true,distance=7]")


# =============================================================================== BARRACKS
def barracks():
    """15x13x19. Sân có tường (đáy đá, mép ván be), cổng đá có vòm ở góc trước trái, sảnh nửa gỗ hai tầng ở phía sau,
    mái ngói be - nâu hồng, dải xanh dưới cửa sổ tầng 2, hình nộm tập trong sân. Lõi ở giữa sân (7,0,9)."""
    W, H, D = 15, 13, 19
    g = Grid(W, H, D)
    HZ0, HZ1 = 11, 17                    # tường sảnh theo z
    MID = (HZ0 - 1 + HZ1 + 1) // 2       # 14
    # --- nền sân: đường đá + đất
    for x in range(W):
        for z in range(D):
            k = hsh(x, z) % 9
            g.set(x, -1, z, "minecraft:gravel" if k == 0 else ("minecraft:coarse_dirt" if k < 3 else "minecraft:dirt_path"))
    for z in range(0, 11):
        for x in (3, 4):
            g.set(x, -1, z, "minecraft:stone_bricks" if (z + x) % 2 else "minecraft:cobblestone")   # lối từ cổng
    for z in range(5, 11):
        for x in range(5, 11):
            g.set(x, -1, z, "minecraft:dirt_path")
    # --- sảnh: bệ đá, sàn ván
    for x in range(W):
        for z in range(HZ0, HZ1 + 1):
            edge = x in (0, W - 1) or z in (HZ0, HZ1)
            g.set(x, -1, z, "minecraft:stone_bricks")
            g.set(x, 0, z, stone(x, 0, z) if edge else "minecraft:spruce_planks")
    # --- tường sảnh
    def roof_y(z):
        return 6 + min(z - (HZ0 - 1), (HZ1 + 1) - z)
    posts_front = {0, 5, 9, 14}
    for x in range(W):
        for z in range(HZ0, HZ1 + 1):
            if not (x in (0, W - 1) or z in (HZ0, HZ1)):
                continue
            ends = x in (0, W - 1)
            top = roof_y(z) - 1 if ends else 6
            is_post = (x in (0, W - 1) and z in (HZ0, MID, HZ1)) or (z in (HZ0, HZ1) and x in posts_front)
            for y in range(1, top + 1):
                if z == HZ0 and 6 <= x <= 8 and y <= 3:
                    continue                                   # cửa vòm
                if is_post:
                    g.set(x, y, z, f"{DLOG}[axis=y]")
                elif y == 1:
                    g.set(x, y, z, stone(x, y, z))
                elif y == 4 and z in (HZ0,):
                    g.set(x, y, z, "minecraft:blue_wool")      # dải xanh trước sảnh
                elif y == 4:
                    g.set(x, y, z, f"{DLOG}[axis={'z' if ends else 'x'}]")
                else:
                    g.set(x, y, z, PLASTER)
            # cửa sổ
            if not is_post:
                if z in (HZ0, HZ1) and x in (2, 3, 11, 12):
                    for y in (2, 3, 5, 6):
                        if y != 4 and not (z == HZ1 and y in (2, 3) and False):
                            g.set(x, y, z, "minecraft:glass_pane[east=true,west=true]")
                if ends and z in (HZ0 + 2, HZ1 - 2):
                    for y in (2, 3):
                        g.set(x, y, z, "minecraft:glass_pane[north=true,south=true]")
    for y in range(5, 7):                                      # xà nối cột ngay dưới mái
        pass
    # vòm cửa: lintel + thang đá + cổng gỗ lùi vào
    g.set(6, 4, HZ0, stairs("stone_brick_stairs", "east", "top"))
    g.set(7, 4, HZ0, "minecraft:stone_bricks")
    g.set(8, 4, HZ0, stairs("stone_brick_stairs", "west", "top"))
    for x in (6, 8):
        for y in (1, 2, 3):
            g.set(x, y, HZ0 + 1, "minecraft:dark_oak_planks")
    g.set(7, 3, HZ0 + 1, "minecraft:dark_oak_planks")
    for x in (6, 7, 8):
        g.set(x, 0, HZ0 - 1, stairs("stone_brick_stairs", "south"))
        g.set(x, -1, HZ0 - 1, "minecraft:stone_bricks")
    # --- mái sảnh (sống mái chạy theo x)
    gable_roof(g, "x", 6, HZ0 - 1, HZ1 + 1, 0, W - 1, tile_pick())
    # --- trong sảnh
    for x, z in ((3, 14), (11, 14)):
        g.set(x, 4, z, "minecraft:lantern[hanging=true]")
    for x in (2, 3, 4):
        g.set(x, 1, HZ1 - 1, "minecraft:barrel[facing=up]")
    for x in (10, 11, 12):
        g.set(x, 1, HZ1 - 1, "minecraft:hay_block") if x != 11 else g.set(x, 1, HZ1 - 1, "minecraft:smithing_table")
    g.set(3, 1, 14, "minecraft:fletching_table")
    g.set(11, 1, 14, "minecraft:anvil[facing=east]")
    for z in (13, 14, 15):
        g.set(1, 1, z, "minecraft:oak_fence")
        g.set(13, 1, z, "minecraft:oak_fence")
    g.set(7, 1, 15, "minecraft:red_carpet") if False else None
    # --- tường sân: đáy đá, mép ván be
    for z in range(1, HZ0):
        for x in (0, W - 1):
            g.set(x, 0, z, stone(x, 0, z)); g.set(x, 1, z, stone(x, 1, z)); g.set(x, 2, z, "minecraft:birch_planks")
    for x in range(7, W - 1):
        g.set(x, 0, 0, stone(x, 0, 0)); g.set(x, 1, 0, stone(x, 1, 0)); g.set(x, 2, 0, "minecraft:birch_planks")
    for x, z in ((14, 0), (0, 10), (14, 10)):                  # trụ góc
        g.set(x, 3, z, "minecraft:lantern[hanging=false]")
    for z in (3, 7):                                           # cột chống mép tường (nâu)
        for x in (0, W - 1):
            g.set(x, 1, z, f"{DLOG}[axis=y]")
    # --- cổng đá (góc trước trái): khối đặc, khoét lối, mái sống mái theo z
    GW, GD = 7, 5
    def gtop(x):
        return 3 + min(x, GW - 1 - x)
    for x in range(GW):
        for z in range(GD):
            for y in range(0, gtop(x) + 1):
                g.set(x, y, z, stone(x, y, z))
    for x in range(2, 5):
        for z in range(GD):
            for y in range(0, 3):
                g.set(x, y, z, "minecraft:air")
    for z in range(GD):
        g.set(2, 2, z, stairs("stone_brick_stairs", "west", "top"))
        g.set(4, 2, z, stairs("stone_brick_stairs", "east", "top"))
        g.set(3, 2, z, "minecraft:stone_bricks")
    gable_roof(g, "z", 4, 0, GW - 1, 0, GD - 1, tile_pick("jungle", "birch", 2))
    for x in (1, 5):                                           # cờ xanh hai bên vòm
        g.set(x, 1, 0, "minecraft:blue_wool")
        g.set(x, 2, 0, "minecraft:blue_wool")
    g.set(1, 3, 0, "minecraft:lantern[hanging=false]")
    g.set(5, 3, 0, "minecraft:lantern[hanging=false]")
    # --- sân: hình nộm, kệ, rơm, bụi cây
    dummy(g, 4, 6)
    dummy(g, 10, 6)
    dummy(g, 11, 3)
    for z in (2, 3):
        g.set(13, 0, z, "minecraft:barrel[facing=up]")
    g.set(13, 0, 5, "minecraft:hay_block")
    g.set(13, 1, 5, "minecraft:hay_block")
    g.set(1, 0, 8, "minecraft:hay_block")
    g.set(1, 0, 9, "minecraft:hay_block")
    for x, z in ((1, 1), (13, 9), (1, 10), (13, 1)):
        if g.b.get((x, 0, z)) is None:
            bush(g, x, 0, z)
    return g


# =============================================================================== ARCHERY RANGE
def archery_range():
    """19x17x15. Tháp bát giác cao có mái chóp ở trái sau (thang gỗ + sàn lan can), sảnh nửa gỗ mái ngói be - nâu hồng ở phải
    (sống mái theo x), mái hiên kéo dài ra trước có cột và đống gỗ, hàng bia bắn phía trước trái. Lõi trong sảnh (9,0,7)."""
    W, H, D = 19, 17, 15
    g = Grid(W, H, D)
    HX0, HX1, HZ0, HZ1 = 8, 18, 5, 11        # tường sảnh
    for x in range(W):
        for z in range(D):
            k = hsh(x, z, 3) % 8
            g.set(x, -1, z, "minecraft:coarse_dirt" if k < 2 else ("minecraft:dirt_path" if k < 6 else "minecraft:gravel"))
    for x in range(HX0, HX1 + 1):
        for z in range(HZ0, HZ1 + 1):
            edge = x in (HX0, HX1) or z in (HZ0, HZ1)
            g.set(x, -1, z, "minecraft:stone_bricks")
            g.set(x, 0, z, stone(x, 0, z) if edge else "minecraft:spruce_planks")
    MIDZ = (HZ0 - 1 + HZ1 + 1) // 2          # 8

    def roof_y(z):
        return 6 + min(z - (HZ0 - 1), (HZ1 + 1) - z)
    for x in range(HX0, HX1 + 1):
        for z in range(HZ0, HZ1 + 1):
            if not (x in (HX0, HX1) or z in (HZ0, HZ1)):
                continue
            ends = x in (HX0, HX1)                            # đầu hồi (trái/phải) cao tới mái
            top = roof_y(z) - 1 if ends else 6
            is_post = (ends and z in (HZ0, MIDZ, HZ1)) or ((z in (HZ0, HZ1)) and x in (HX0, 11, 15, HX1))
            for y in range(1, top + 1):
                if z == HZ0 and 12 <= x <= 14 and y <= 3:
                    continue                                   # cửa chính
                if is_post:
                    g.set(x, y, z, f"{DLOG}[axis=y]")
                elif y == 1:
                    g.set(x, y, z, stone(x, y, z))
                elif y == 4:
                    g.set(x, y, z, f"{DLOG}[axis={'z' if ends else 'x'}]")
                else:
                    g.set(x, y, z, PLASTER)
            if not is_post:
                if z == HZ0 and x in (9, 10, 16, 17):
                    for y in (2, 3, 5, 6):
                        g.set(x, y, z, "minecraft:glass_pane[east=true,west=true]")
                if z == HZ1 and x in (10, 11, 15, 16):
                    for y in (2, 3, 5, 6):
                        g.set(x, y, z, "minecraft:glass_pane[east=true,west=true]")
                if ends and z in (HZ0 + 2, HZ1 - 2) and x == HX1:
                    for y in (2, 3):
                        g.set(x, y, z, "minecraft:glass_pane[north=true,south=true]")
    g.set(12, 4, HZ0, stairs("stone_brick_stairs", "east", "top"))
    g.set(13, 4, HZ0, "minecraft:stone_bricks")
    g.set(14, 4, HZ0, stairs("stone_brick_stairs", "west", "top"))
    for x in (12, 14):
        for y in (1, 2, 3):
            g.set(x, y, HZ0 + 1, "minecraft:dark_oak_planks")
    g.set(13, 3, HZ0 + 1, "minecraft:dark_oak_planks")
    # mái sảnh: sống mái theo x, các hàng theo z 4..12
    gable_roof(g, "x", 6, HZ0 - 1, HZ1 + 1, HX0 - 1, HX1, tile_pick())
    # mái hiên kéo dài ra trước (hai hàng tiếp nối dốc mái), cột gỗ và đống gỗ
    for x in range(10, 19):
        for z, y in ((3, 5), (2, 4)):
            g.set(x, y, z, stairs("birch_stairs" if hsh(x, z) % 3 else "jungle_stairs", "south"))
    for x in (10, 13, 16, 18):
        post(g, x, 0, 3, 2, "minecraft:spruce_log")
    for x in range(11, 18):
        for y in (0, 1):
            g.set(x, y, 4, "minecraft:oak_log[axis=x]" if (x + y) % 2 else "minecraft:spruce_log[axis=x]")
    g.set(18, 0, 3, "minecraft:barrel[facing=up]")
    g.set(10, 0, 3, "minecraft:hay_block")
    for x in (11, 15):                                        # cờ xanh hai bên cửa (dưới mái hiên)
        for y in (2, 3):
            g.set(x, y, HZ0 - 2, "minecraft:blue_wool")
    # --- tháp bát giác: tâm (4,8), cao tới y9
    CX, CZ = 4, 8

    def in_oct(dx, dz, r=2):
        return abs(dx) <= r and abs(dz) <= r and not (abs(dx) == r and abs(dz) == r)
    for dx in range(-2, 3):
        for dz in range(-2, 3):
            if not in_oct(dx, dz):
                continue
            x, z = CX + dx, CZ + dz
            edge = abs(dx) == 2 or abs(dz) == 2
            g.set(x, -1, z, "minecraft:stone_bricks")
            g.set(x, 0, z, stone(x, 0, z) if edge else "minecraft:spruce_planks")
            if not edge:
                continue
            cardinal = (dx == 0 or dz == 0)
            for y in range(1, 10):
                if y <= 3:
                    g.set(x, y, z, stone(x, y, z))
                elif cardinal:
                    g.set(x, y, z, f"{DLOG}[axis=y]")
                elif y in (6, 7):
                    g.set(x, y, z, "minecraft:glass_pane[east=true,west=true]" if abs(dz) == 2 else "minecraft:glass_pane[north=true,south=true]")
                elif y == 5:
                    g.set(x, y, z, f"{DLOG}[axis={'x' if abs(dz) == 2 else 'z'}]")
                else:
                    g.set(x, y, z, PLASTER)
    for y in (1, 2):
        g.set(CX, y, CZ - 2, "minecraft:air")                  # cửa tháp ở mặt trước
    for dx in range(-1, 2):                                    # sàn lửng y4 trong tháp
        for dz in range(-1, 2):
            g.set(CX + dx, 4, CZ + dz, "minecraft:spruce_planks")
    g.set(CX, 7, CZ, "minecraft:lantern[hanging=true]") if False else None
    # mái chóp
    for layer, (y, r2) in enumerate(((10, 10), (11, 6), (12, 2), (13, 1), (14, 0))):
        cs = {(dx, dz) for dx in range(-3, 4) for dz in range(-3, 4) if dx * dx + dz * dz <= r2}
        for dx, dz in cs:
            x, z = CX + dx, CZ + dz
            pick = "jungle" if hsh(dx, dz, layer) % 3 == 0 else "birch"
            edge = any(((dx + a, dz + b) not in cs) for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1)))
            if r2 == 0:
                g.set(x, y, z, f"minecraft:{pick}_planks")
                g.set(x, y + 1, z, f"minecraft:{pick}_slab[type=bottom]")
            elif edge:
                if abs(dx) >= abs(dz):
                    face = "east" if dx < 0 else "west"
                else:
                    face = "south" if dz < 0 else "north"
                g.set(x, y, z, stairs(f"{pick}_stairs", face))
            else:
                g.set(x, y, z, f"minecraft:{pick}_planks")
    # --- thang gỗ lên sàn trái tháp: bậc theo +z ở x=1, sàn y4 có lan can, cửa vào tháp ở y5
    for i, z in enumerate(range(2, 7)):
        g.set(1, i, z, stairs("spruce_stairs", "south"))
        for y in range(0, i):
            g.set(1, y, z, "minecraft:spruce_planks") if y == i - 1 else None
    for z in range(7, 11):
        g.set(1, 4, z, "minecraft:spruce_planks")
        g.set(0, 4, z, "minecraft:spruce_planks")
        g.set(0, 5, z, "minecraft:oak_fence")
    g.set(1, 5, 10, "minecraft:oak_fence")
    g.set(0, 5, 6, "minecraft:oak_fence") if False else None
    for z in (7, 10):
        post(g, 0, 0, 3, z, "minecraft:spruce_log")
    for y in (5, 6):
        g.set(2, y, CZ, "minecraft:air")                      # cửa sàn -> tháp
    g.set(2, 4, CZ, "minecraft:spruce_planks")
    # --- bia bắn: đường ván + 3 bia trên cọc
    for x in range(2, 10):
        g.set(x, -1, 1, "minecraft:spruce_planks")
    for tx, tz in ((3, 1), (6, 2), (9, 1)):
        g.set(tx, 0, tz, "minecraft:oak_fence")
        g.set(tx, 1, tz, "minecraft:target")
        g.set(tx, 0, tz + 1, "minecraft:hay_block")
    for x, z in ((3, 4), (8, 4)):
        g.set(x, 0, z, "minecraft:barrel[facing=up]")
    # --- trong sảnh
    for x, z in ((11, 8), (16, 8)):
        g.set(x, 4, z, "minecraft:lantern[hanging=true]")
    g.set(17, 1, 10, "minecraft:fletching_table")
    for x in (16, 15):
        g.set(x, 1, 10, "minecraft:barrel[facing=up]")
    for z in (7, 8):
        g.set(17, 1, z, "minecraft:hay_block")
    for x, z in ((0, 12), (18, 13), (7, 13), (0, 0)):
        bush(g, x, 0, z)
    return g


# =============================================================================== STABLE
def stable():
    """15x10x11. Mái tranh dài (nâu xám, mảng rơm vàng), sống mái theo x; mặt trước hở có cột gỗ + dải xanh dưới mái;
    đầu trái là phòng yên cương kín có ống khói; chuồng ngựa có vách, máng cỏ, đống rơm ngoài. Lõi (7,0,5)."""
    W, H, D = 15, 11, 11
    g = Grid(W, H, D)
    for x in range(W):
        for z in range(D):
            k = hsh(x, z, 5) % 7
            g.set(x, -1, z, "minecraft:podzol" if k == 0 else ("minecraft:coarse_dirt" if k < 3 else ("minecraft:dirt_path" if k < 6 else "minecraft:dirt")))
    # nền chuồng: ván + rơm
    for x in range(W):
        for z in range(2, 9):
            g.set(x, -1, z, "minecraft:coarse_dirt" if (x + z) % 3 else "minecraft:podzol")
    for x in range(0, 5):                                     # phòng yên cương sàn ván
        for z in range(2, 9):
            g.set(x, -1, z, "minecraft:stone_bricks")
            g.set(x, 0, z, "minecraft:spruce_planks")
    # --- tường: phòng trái kín, tường sau kín, cột trước
    RIDGE = 5
    def roof_y(z):
        return 4 + min(z - 1, 9 - z)
    for z in range(2, 9):
        for x in range(W):
            edge_back = z == 8
            edge_front = z == 2
            end_left = x == 0
            room_wall = x <= 4 and (edge_front or edge_back or end_left or x == 4)
            if not (edge_back or end_left or room_wall or (edge_front and x in (5, 8, 11, 14)) or (x == W - 1 and z in (2, 8))):
                continue
            top = roof_y(z) - 1 if (end_left or x == W - 1) else 4
            is_post = (x in (0, 4, 5, 8, 11, 14)) and (z in (2, 8)) or (x in (0, W - 1) and z in (2, 5, 8)) or (x == 4 and z in (2, 8))
            for y in range(0 if (room_wall or edge_back) else 1, top + 1):
                if edge_front and x == 2 and y in (1, 2):
                    continue                                   # cửa phòng yên cương
                if is_post:
                    g.set(x, y, z, "minecraft:spruce_log[axis=y]")
                elif y <= 1 and (edge_back or room_wall):
                    g.set(x, y, z, stone(x, y, z))
                elif edge_front and not room_wall:
                    continue
                else:
                    g.set(x, y, z, PLASTER if y != 3 else "minecraft:spruce_planks")
    # cột trước phần chuồng hở + dải xanh
    for x in (5, 8, 11, 14):
        post(g, x, 1, 4, 2, "minecraft:spruce_log")
    for x in range(5, 15):
        if x not in (5, 8, 11, 14):
            g.set(x, 4, 2, "minecraft:blue_wool")
    for x in (6, 7, 9, 10, 12, 13):                            # cửa sổ phòng sau/chuồng
        pass
    for x in (2, 3):
        g.set(x, 3, 8, "minecraft:glass_pane[east=true,west=true]")
        g.set(x, 2, 8, "minecraft:glass_pane[east=true,west=true]")
    g.set(1, 3, 2, "minecraft:glass_pane[east=true,west=true]")
    g.set(3, 3, 2, "minecraft:glass_pane[east=true,west=true]")
    # vách chuồng + máng cỏ
    for x in (8, 11):
        for z in (3, 4, 5, 6):
            g.set(x, 0, z, "minecraft:oak_fence")
        g.set(x, 1, 3, "minecraft:oak_fence") if False else None
    for x in (6, 9, 12):
        g.set(x, 0, 7, "minecraft:hay_block")
        g.set(x, 1, 7, "minecraft:hay_block") if x == 9 else None
        g.set(x - 1, 0, 7, "minecraft:barrel[facing=up]") if x == 12 else None
    g.set(14, 0, 3, "minecraft:water_cauldron[level=3]")
    for z in (3, 4):
        g.set(14, 0, z + 2, "minecraft:oak_fence") if False else None
    # phòng yên cương: rương, bàn, giá
    g.set(1, 1, 7, "minecraft:chest[facing=south]")
    g.set(2, 1, 7, "minecraft:barrel[facing=up]")
    g.set(3, 1, 7, "minecraft:loom[facing=south]") if False else g.set(3, 1, 7, "minecraft:crafting_table")
    g.set(2, 3, 4, "minecraft:lantern[hanging=true]")
    g.set(9, 3, 4, "minecraft:lantern[hanging=true]")
    # --- mái tranh dài
    def thatch(a, pos, i):
        if i >= 2 and a >= 6 and hsh(a, pos) % 3 != 0:
            return "hay"
        if i >= 1 and a >= 9 and hsh(a, pos, 2) % 3 == 0:
            return "hay"
        return "spruce"
    gable_roof(g, "x", 4, 1, 9, 0, W - 1, thatch)
    for x in range(W):                                        # dải xanh dọc mép mái phía trước và sau
        g.set(x, 4, 1, "minecraft:blue_wool")
        g.set(x, 4, 9, "minecraft:blue_wool")
    # ống khói đá xuyên mái
    for y in range(1, 9):
        g.set(1, y, 7, "minecraft:stone_bricks" if y % 3 else "minecraft:cobblestone")
    g.set(1, 9, 7, "minecraft:cobblestone_wall")
    g.set(1, 10, 7, "minecraft:cobblestone_wall")
    # --- ngoài: đống rơm, xe, hàng rào quanh, thùng
    for pos in ((13, 0, 9), (14, 0, 9), (13, 0, 10), (14, 0, 10), (14, 1, 10), (13, 1, 10), (14, 1, 9)):
        g.set(*pos, "minecraft:hay_block")
    g.set(10, 0, 9, "minecraft:barrel[facing=up]")
    for x in range(6, 13):
        if x not in (8, 9, 10):
            g.set(x, 0, 0, "minecraft:oak_fence")
    g.set(5, 0, 0, "minecraft:spruce_log[axis=y]")
    g.set(13, 0, 0, "minecraft:spruce_log[axis=y]")
    g.set(5, 1, 0, "minecraft:lantern[hanging=false]")
    g.set(13, 1, 0, "minecraft:lantern[hanging=false]")
    bush(g, 0, 0, 1)
    bush(g, 0, 0, 9)
    return g
