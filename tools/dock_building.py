"""Dock (bến tàu) - v414. Hai bản: Châu Âu (dock.json) và Châu Á (dock_asia.json), cùng cỡ 11x9x13 (x, y, z).
Mặt trước là z=0 và quay ra NƯỚC: hàng z=0..5 là cầu tàu (sàn gỗ ở y=-1, bên dưới là nước, BuildingPlacement cho phép), hàng z=6..12 nằm trên bờ (nhà thuyền).
Lõi ở giữa nền (5, 0, 6), luôn nằm trên bờ. Màu đội: blue_wool (PlayerColor.recolor).
Chạy: python3 tools/dock_building.py <thư mục data/aoe2>"""
import json, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from bgrid import Grid, stairs

W, H, D = 11, 9, 13
TEAM = "minecraft:blue_wool"


def hsh(*a):
    h = 17
    for v in a:
        h = (h * 31 + v * 7919 + 13) & 0xFFFFFF
    return h


def pier(g, plank, slab, post, lantern):
    """Cầu tàu chữ T: thân x=3..7 (z=2..5), đầu cầu x=1..9 (z=0..1). Sàn ở y=-1; cọc neo + đèn ở các góc."""
    for z in range(0, 6):
        for x in range(W):
            head = z <= 1 and 1 <= x <= 9
            body = 3 <= x <= 7
            if head or body:
                g.set(x, -1, z, plank if (x + z) % 3 else slab)
    for (x, z) in ((1, 0), (9, 0), (1, 1), (9, 1), (3, 5), (7, 5)):
        g.set(x, 0, z, post)
    for (x, z) in ((1, 0), (9, 0)):
        g.set(x, 1, z, post)
        g.set(x, 2, z, lantern)


def crane(g, x, z, log, fence):
    """Cần cẩu gỗ nhỏ trên cầu tàu: cột, tay đòn vươn ra phía nước, dây xích treo thùng."""
    g.fill(x, 0, z, x, 3, z, log + "[axis=y]")
    g.set(x, 4, z, log + "[axis=z]")
    g.set(x, 4, z - 1, log + "[axis=z]")
    g.set(x, 4, z - 2, fence)
    g.set(x, 3, z - 2, "minecraft:chain[axis=y]")
    g.set(x, 2, z - 2, "minecraft:barrel[facing=up]")


def europe():
    g = Grid(W, H, D)
    LOG, PLANK, DPL, PLASTER = "minecraft:dark_oak_log", "minecraft:spruce_planks", "minecraft:dark_oak_planks", "minecraft:calcite"
    # ---- nền trên bờ (z=6..12): bến đá + lối sỏi
    for x in range(W):
        for z in range(6, D):
            k = hsh(x, z) % 7
            if z == 6:
                g.set(x, -1, z, "minecraft:stone_bricks" if k else "minecraft:mossy_stone_bricks")
            else:
                g.set(x, -1, z, "minecraft:gravel" if k == 0 else ("minecraft:cobblestone" if k < 3 else "minecraft:coarse_dirt"))
    pier(g, PLANK, "minecraft:spruce_slab[type=double]", "minecraft:spruce_fence", "minecraft:lantern[hanging=false]")
    crane(g, 7, 3, LOG, "minecraft:spruce_fence")
    g.set(4, 0, 1, "minecraft:barrel[facing=up]"); g.set(5, 0, 0, "minecraft:barrel[facing=up]")
    g.set(3, 0, 3, "minecraft:composter")                      # thùng cá
    g.set(2, 0, 0, "minecraft:hay_block[axis=y]")
    # ---- nhà thuyền x=1..9, z=7..12: chân đá, khung gỗ + vữa, mái hai dốc theo trục x (đầu hồi nhìn ra nước)
    X0, X1, Z0, Z1 = 1, 9, 7, 12
    for x in range(X0, X1 + 1):
        for z in range(Z0, Z1 + 1):
            edge = x in (X0, X1) or z in (Z0, Z1)
            g.set(x, -1, z, "minecraft:cobblestone")
            if not edge:
                continue
            post = (x in (X0, 5, X1) and z in (Z0, Z1)) or (x in (X0, X1) and z in (Z0, 10, Z1))
            door = z == Z0 and 3 <= x <= 7                   # cửa lớn nhìn ra cầu tàu (thuyền kéo lên)
            if door:
                continue
            g.set(x, 0, z, "minecraft:stone_bricks" if hsh(x, 0, z) % 4 else "minecraft:cobblestone")
            for y in (1, 2, 3):
                if post:
                    g.set(x, y, z, LOG + "[axis=y]")
                else:
                    win = y == 2 and z != Z0 and (x + z) % 2 == 1
                    g.set(x, y, z, ("minecraft:glass_pane[%s]" % ("east=true,west=true" if z in (Z0, Z1) else "north=true,south=true")) if win else PLASTER)
    for x in (X0 + 2, X1 - 2):                                     # hai bên cửa: cột gỗ
        g.fill(x, 0, Z0, x, 3, Z0, LOG + "[axis=y]")
    for x in range(3, 8):                                          # xà trên cửa + cờ đội
        g.set(x, 3, Z0, LOG + "[axis=x]")
    g.set(5, 3, Z0, TEAM)
    # mái: dốc theo x (x=0..4 lên dần y=4..8), nóc ở x=5 (y=8), nhô ra 1 ô phía trước
    for z in range(Z0 - 1, Z1 + 1):
        for x in range(0, 5):
            g.set(x, 4 + x, z, stairs("dark_oak_stairs", "east"))
            g.set(W - 1 - x, 4 + x, z, stairs("dark_oak_stairs", "west"))
        g.set(5, 8, z, "minecraft:dark_oak_slab[type=bottom]")
    for z in (Z0, Z1):                                             # đầu hồi
        for x in range(X0, X1 + 1):
            top = 4 + min(x, W - 1 - x)
            for y in range(4, top):
                if (x, y, z) not in g.b:
                    g.set(x, y, z, LOG + "[axis=y]" if x == 5 else PLASTER)
    g.set(5, 6, Z0, TEAM)                                          # cờ đội trên đầu hồi
    # bên trong: thân thuyền đang đóng (đơn giản) + bàn thợ
    for z in (9, 10):
        g.set(5, 0, z, "minecraft:spruce_slab[type=bottom]")
    g.set(4, 0, 9, stairs("spruce_stairs", "east")); g.set(6, 0, 9, stairs("spruce_stairs", "west"))
    g.set(4, 0, 10, stairs("spruce_stairs", "east")); g.set(6, 0, 10, stairs("spruce_stairs", "west"))
    g.set(2, 0, 11, "minecraft:crafting_table"); g.set(8, 0, 11, "minecraft:barrel[facing=up]")
    # sân bên: đống gỗ, lưới phơi
    g.set(0, 0, 8, LOG + "[axis=z]"); g.set(0, 0, 9, LOG + "[axis=z]"); g.set(0, 1, 8, LOG + "[axis=z]")
    g.set(10, 0, 7, "minecraft:spruce_fence"); g.set(10, 1, 7, "minecraft:spruce_fence"); g.set(10, 0, 9, "minecraft:spruce_fence"); g.set(10, 1, 9, "minecraft:spruce_fence")
    g.set(10, 1, 8, "minecraft:white_wool")                         # lưới / buồm phơi
    return g


def asia():
    g = Grid(W, H, D)
    PILLAR, BEAM, PLASTER = "minecraft:stripped_mangrove_log[axis=y]", "minecraft:mangrove_planks", "minecraft:calcite"
    ROOF = "deepslate_tile"
    for x in range(W):
        for z in range(6, D):
            k = hsh(x, z) % 6
            if z == 6:
                g.set(x, -1, z, "minecraft:polished_andesite" if k else "minecraft:stone_bricks")
            else:
                g.set(x, -1, z, "minecraft:gravel" if k == 0 else ("minecraft:smooth_stone" if k < 3 else "minecraft:coarse_dirt"))
    pier(g, "minecraft:dark_oak_planks", "minecraft:mangrove_slab[type=double]", "minecraft:mangrove_fence", "minecraft:lantern[hanging=false]")
    # cổng gỗ đỏ ở đầu cầu (kiểu torii): hai cột + xà ngang + sừng
    for x in (3, 7):
        g.fill(x, 0, 2, x, 3, 2, PILLAR)
    for x in range(2, 9):
        g.set(x, 4, 2, "minecraft:stripped_mangrove_log[axis=x]")
    g.set(2, 5, 2, "minecraft:mangrove_slab[type=bottom]"); g.set(8, 5, 2, "minecraft:mangrove_slab[type=bottom]")
    g.set(5, 3, 2, TEAM)
    g.set(4, 0, 0, "minecraft:barrel[facing=up]"); g.set(6, 0, 1, "minecraft:barrel[facing=up]"); g.set(8, 0, 0, "minecraft:composter")
    # ---- nhà thuyền x=1..9, z=7..12: cột gỗ đỏ + thạch cao, mái hip hai tầng lợp ngói, sừng cong
    X0, X1, Z0, Z1 = 1, 9, 7, 12
    for x in range(X0, X1 + 1):
        for z in range(Z0, Z1 + 1):
            g.set(x, -1, z, "minecraft:smooth_stone")
            edge = x in (X0, X1) or z in (Z0, Z1)
            if not edge:
                continue
            if z == Z0 and 3 <= x <= 7:
                continue
            pillar = (x in (X0, 5, X1) and z in (Z0, Z1)) or (x in (X0, X1) and z in (Z0, 10, Z1)) or (z == Z0 and x in (2, 8))
            for y in (0, 1, 2):
                g.set(x, y, z, PILLAR if pillar else (PLASTER if y else "minecraft:stone_bricks"))
            g.set(x, 3, z, BEAM)
    for x in range(3, 8):
        g.set(x, 3, Z0, BEAM)
    g.set(5, 2, Z0, TEAM)
    # mái tầng dưới (y=4): viền bậc thang nhô ra 1 ô, tầng trên (y=5..6) thu vào
    def tier(x0, x1, z0, z1, y, horn):
        for x in range(x0, x1 + 1):
            for z in range(z0, z1 + 1):
                if z == z0:
                    g.set(x, y, z, stairs(ROOF + "_stairs", "south"))
                elif z == z1:
                    g.set(x, y, z, stairs(ROOF + "_stairs", "north"))
                elif x == x0:
                    g.set(x, y, z, stairs(ROOF + "_stairs", "east"))
                elif x == x1:
                    g.set(x, y, z, stairs(ROOF + "_stairs", "west"))
                else:
                    g.set(x, y, z, "minecraft:deepslate_tiles")
        if horn:
            for (x, z) in ((x0, z0), (x1, z0), (x0, z1), (x1, z1)):
                g.set(x, y + 1, z, "minecraft:stone_brick_slab[type=bottom]")
    tier(0, 10, 6, 12, 4, True)
    for x in range(2, 9):                                         # cổ mái
        for z in range(8, 12):
            if x in (2, 8) or z in (8, 11):
                g.set(x, 5, z, PLASTER if (x + z) % 2 else BEAM)
    tier(1, 9, 7, 12, 6, True)
    for x in range(3, 8):
        g.set(x, 7, 9, "minecraft:deepslate_tile_slab[type=bottom]"); g.set(x, 7, 10, "minecraft:deepslate_tile_slab[type=bottom]")
    g.set(5, 7, 9, "minecraft:gold_block"); g.set(5, 8, 9, "minecraft:lightning_rod[facing=up]")
    # bên trong + sân
    g.set(4, 0, 9, stairs("mangrove_stairs", "east")); g.set(6, 0, 9, stairs("mangrove_stairs", "west")); g.set(5, 0, 9, "minecraft:mangrove_slab[type=bottom]")
    g.set(4, 0, 10, stairs("mangrove_stairs", "east")); g.set(6, 0, 10, stairs("mangrove_stairs", "west")); g.set(5, 0, 10, "minecraft:mangrove_slab[type=bottom]")
    g.set(2, 0, 11, "minecraft:barrel[facing=up]"); g.set(8, 0, 11, "minecraft:crafting_table")
    g.set(0, 0, 7, "minecraft:mangrove_fence"); g.set(0, 1, 7, "minecraft:lantern[hanging=false]")
    g.set(10, 0, 7, "minecraft:mangrove_fence"); g.set(10, 1, 7, "minecraft:lantern[hanging=false]")
    return g


def dump(g, path):
    palette = sorted(set(g.b.values()))
    idx = {p: i for i, p in enumerate(palette)}
    blocks = [[x, y, z, idx[v]] for (x, y, z), v in sorted(g.b.items(), key=lambda kv: (kv[0][1], kv[0][0], kv[0][2]))]
    with open(path, "w", encoding="utf-8") as f:
        json.dump({"size": [g.w, g.h, g.d], "palette": palette, "blocks": blocks}, f); f.write("\n")


def write(data_dir):
    e, a = europe(), asia()
    for g in (e, a):
        assert (5, 0, 6) not in g.b, "ô lõi phải trống"
        assert all(z >= 6 or y >= -1 for (x, y, z) in g.b)
    dump(e, os.path.join(data_dir, "buildings", "dock.json"))
    dump(a, os.path.join(data_dir, "buildings", "dock_asia.json"))
    return e, a


if __name__ == "__main__":
    e, a = write(sys.argv[1])
    print(len(e.b), len(a.b), "blocks")
