"""Dòng tháp canh theo ảnh tham khảo: tháp đá tròn phủ thường xuân, đỉnh là sàn gỗ bát giác có mái nhọn (Watch Tower); Guard Tower (đá sạch, mái sẫm, gờ xanh),
Keep (tháp vuông to, lỗ châu mai, tháp nhỏ bốn góc), Bombard Tower (tháp lùn nóc hở, đặt khẩu đại bác). Mặt trước -z, lõi ở (w//2, 0, d//2)."""
from bgrid import Grid, stairs
from military_buildings import hsh, stone
from castle_building import disc, edge_of


def base_ground(g, border=1, mossy=True):
    for x in range(g.w):
        for z in range(g.d):
            k = hsh(x, z) % 7
            ring = x < border or z < border or x >= g.w - border or z >= g.d - border
            g.set(x, -1, z, ("minecraft:coarse_dirt" if k < 2 else "minecraft:grass_block") if ring else
                  ("minecraft:cobblestone" if k < 3 else "minecraft:stone_bricks"))


def ivy(g, cells, edge, ymax, density):
    """Thường xuân bám vào mặt ngoài: dây leo đặt ở ô trống sát thân đá (đúng hướng bám), rải ngẫu nhiên theo độ cao."""
    for (x, z) in edge:
        for (dx, dz, face) in ((1, 0, "west"), (-1, 0, "east"), (0, 1, "north"), (0, -1, "south")):
            ox, oz = x + dx, z + dz
            if (ox, oz) in cells or not (0 <= ox < g.w and 0 <= oz < g.d):
                continue
            for y in range(0, ymax):
                if (ox, y, oz) in g.b or (x, y, z) not in g.b:
                    continue
                if hsh(ox, y, oz, 77) % 100 < density * (1.0 - 0.5 * y / ymax) * 100:
                    g.set(ox, y, oz, f"minecraft:vine[{face}=true]")


def wood_top(g, cx, cz, y, cells, wall, roof, trim, glass=True):
    """Sàn gỗ bát giác nhô ra, tường gỗ có cửa sổ, mái nhọn nhiều bậc."""
    wide = disc(cx, cz, 12.5)
    wedge = edge_of(wide)
    for (x, z) in wide:
        if 0 <= x < g.w and 0 <= z < g.d:
            g.set(x, y, z, trim)                                    # sàn / đế nhô ra
    mid = disc(cx, cz, 8.5)
    medge = edge_of(mid)
    for yy in (y + 1, y + 2):
        for (x, z) in medge:
            if (x == cx or z == cz) and yy == y + 2 and glass:
                g.set(x, yy, z, "minecraft:glass_pane[%s]" % ("east=true,west=true" if z != cz else "north=true,south=true"))
            elif yy == y + 2 and (x + z) % 3 == 0 and glass:
                g.set(x, yy, z, "minecraft:iron_bars")
            else:
                g.set(x, yy, z, wall)
    # mái nón: đĩa nhỏ dần
    for i, r2 in enumerate([12.5, 8.5, 5.0, 2.2, 0.6]):
        for (x, z) in disc(cx, cz, r2):
            if 0 <= x < g.w and 0 <= z < g.d:
                g.set(x, y + 3 + i, z, roof)
    g.set(cx, y + 8, cz, "minecraft:oak_fence")
    g.set(cx, y + 9, cz, "minecraft:oak_fence")
    g.set(cx + 1, y + 9, cz, "minecraft:blue_wool") if cx + 1 < g.w else None


def round_shaft(g, cx, cz, r2, y1, floor="minecraft:spruce_planks", door_dir=(0, -1), slits=(3, 6)):
    cells = disc(cx, cz, r2)
    edge = edge_of(cells)
    for y in range(0, y1 + 1):
        for (x, z) in edge:
            g.set(x, y, z, stone(x, y, z))
    for (x, z) in cells - edge:
        g.set(x, 0, z, floor)
    for sy in slits:
        for (x, z) in edge:
            if (x == cx or z == cz) and (x, z) != (cx + door_dir[0] * 99, cz):
                g.set(x, sy, z, "minecraft:iron_bars")
    # cửa vòm hướng -z
    for (x, z) in list(edge):
        if x == cx and z < cz:
            for y in (1, 2):
                g.set(x, y, z, "minecraft:air")
            g.set(x, 3, z, "minecraft:stone_bricks")
    return cells, edge


def _disc(g, cx, cz, r2):
    return {(x, z) for x in range(g.w) for z in range(g.d) if (x - cx) ** 2 + (z - cz) ** 2 <= r2}


def _toward(cx, cz, x, z):
    """Hướng từ ô (x, z) nhìn về tâm (dùng cho bậc thang: phần cao hướng vào tâm)."""
    dx, dz = cx - x, cz - z
    if abs(dx) >= abs(dz):
        return "east" if dx > 0 else "west"
    return "south" if dz > 0 else "north"


def _outward(cx, cz, x, z):
    """Hướng từ tâm (cx, cz) ra phía ô (x, z) (bậc thang mái: phần thấp quay ra ngoài)."""
    dx, dz = x - cx, z - cz
    if abs(dx) >= abs(dz):
        return "east" if dx > 0 else "west"
    return "south" if dz > 0 else "north"


def _deco_tower(g, y1, wall, roof, trim, ivy_d, band, plinth, slits):
    """Tháp tròn 7 ô trong lưới 9x9 (chừa một ô viền quanh để trang trí): bậc thềm + cột đèn ở cửa, đế đá cuội, gờ băng trang trí,
    lỗ châu mai, ban công gỗ nhô ra có lan can + cờ đội treo bên dưới, phòng gác ván có cửa kính, mái nón nhiều lớp, cột cờ."""
    cx = cz = 3
    base_ground(g, border=1)
    cells = _disc(g, cx, cz, 6.5)
    edge = edge_of(cells)
    for y in range(0, y1 + 1):
        for (x, z) in edge:
            g.set(x, y, z, stone(x, y, z))
    for (x, z) in cells - edge:
        g.set(x, 0, z, "minecraft:spruce_planks")
    for sy in slits:                                              # lỗ châu mai: khe chữ thập có khung đá
        for (x, z) in edge:
            if x == cx or z == cz:
                g.set(x, sy, z, "minecraft:iron_bars")
                g.set(x, sy + 1, z, "minecraft:stone_brick_slab[type=bottom]") if sy + 1 < y1 else None
    for (x, z) in edge:                                           # đế: đá cuội / rêu ở hai hàng dưới cùng, gờ băng
        for y in (0, 1):
            g.set(x, y, z, plinth[hsh(x, y, z) % len(plinth)])
        for by in band:
            g.set(x, by, z, "minecraft:chiseled_stone_bricks" if (x + z) % 2 == 0 else "minecraft:polished_andesite")
    # --- cửa chính ở mặt -z (z = 1), cánh cửa ván + vòm đá + bậc thềm + hai cột đèn
    g.set(cx, 1, 1, "minecraft:spruce_door[facing=north,half=lower,hinge=left,open=false]")
    g.set(cx, 2, 1, "minecraft:spruce_door[facing=north,half=upper,hinge=left,open=false]")
    g.set(cx, 3, 1, "minecraft:chiseled_stone_bricks")
    g.set(cx - 1, 2, 1, stairs("stone_brick_stairs", "east", "top"))
    g.set(cx + 1, 2, 1, stairs("stone_brick_stairs", "west", "top"))
    g.set(cx, 0, 0, stairs("stone_brick_stairs", "south"))
    for dx in (-2, 2):
        g.set(cx + dx, 0, 0, "minecraft:stone_brick_wall"); g.set(cx + dx, 1, 0, "minecraft:stone_brick_wall")
        g.set(cx + dx, 2, 0, "minecraft:lantern[hanging=false]")
    # --- thường xuân và vật dụng quanh chân tháp (thùng, rơm, giá vũ khí)
    ivy(g, cells, edge, y1, ivy_d)
    g.set(1, 0, 5, "minecraft:barrel[facing=up]"); g.set(2, 0, 5, "minecraft:hay_block[axis=y]")
    g.set(5, 0, 5, "minecraft:barrel[facing=up]"); g.set(5, 0, 4, "minecraft:fletching_table")
    g.set(5, 0, 1, "minecraft:target"); g.set(1, 0, 1, "minecraft:target")
    # --- ban công gỗ: gờ đá đỡ phía dưới (bậc úp ngược), sàn nhô ra bán kính ~4,5, lan can, cờ đội treo dưới sàn
    yb = y1 + 1
    wide = _disc(g, cx, cz, 12.5)
    for (x, z) in wide - cells:
        g.set(x, yb - 1, z, stairs("stone_brick_stairs", _toward(cx, cz, x, z), "top"))
        g.set(x, yb, z, trim)
    for (x, z) in cells:
        g.set(x, yb, z, trim)
    wedge = edge_of(wide)
    for (x, z) in wedge:
        g.set(x, yb + 1, z, "minecraft:dark_oak_log[axis=y]" if (x + z) % 3 == 0 else "minecraft:spruce_fence")
        if (x + z) % 3 == 0:
            g.set(x, yb + 2, z, "minecraft:lantern[hanging=false]") if (x == cx or z == cz) else None
    for (x, z, f) in ((cx, 0, "north"), (cx, 8, "south"), (0, cz, "west"), (8, cz, "east")):
        g.set(x, yb - 1, z, "minecraft:blue_wall_banner[facing=%s]" % f) if False else None
    for (x, y, z, f) in ((cx - 1, y1 - 1, 0, "north"), (cx + 1, y1 - 1, 0, "north"), (cx, y1 - 1, 6, "south"), (0, y1 - 1, cz, "west"), (6, y1 - 1, cz, "east")):
        g.set(x, y, z, "minecraft:blue_wall_banner[facing=%s]" % f)
    # --- phòng gác: tường ván có cửa kính, cột góc bằng gỗ sẫm
    mid = _disc(g, cx, cz, 6.5)
    medge = edge_of(mid)
    for yy in (yb + 1, yb + 2, yb + 3):
        for (x, z) in medge:
            if (x == cx or z == cz) and yy == yb + 2:
                g.set(x, yy, z, "minecraft:glass_pane[%s]" % ("east=true,west=true" if z != cz else "north=true,south=true"))
            elif (x - cx) ** 2 + (z - cz) ** 2 >= 5 and (x + z) % 2 == 0:
                g.set(x, yy, z, "minecraft:dark_oak_log[axis=y]")
            else:
                g.set(x, yy, z, wall)
    for (x, z) in mid - medge:
        g.set(x, yb + 1, z, "minecraft:air")
    g.set(cx, yb + 1, cz, "minecraft:lantern[hanging=false]") if False else None
    # --- mái nón: mỗi lớp là một vòng bậc thang nghiêng vào trong (độ dốc thật), mép nhô ra che lan can, cột cờ
    top = yb + 4
    for i, r2 in enumerate([13.0, 7.0, 3.0, 1.0]):
        layer = _disc(g, cx, cz, r2)
        ledge = edge_of(layer)
        for (x, z) in layer:
            g.set(x, top + i, z, roof if (x, z) not in ledge else stairs("dark_oak_stairs" if "dark_oak" in roof else "spruce_stairs", _toward(cx, cz, x, z)))
    for k in (0, 1, 2):
        g.set(cx, top + 4 + k, cz, "minecraft:oak_fence")
    g.set(cx + 1, top + 6, cz, "minecraft:blue_wool"); g.set(cx + 2, top + 6, cz, "minecraft:blue_wool"); g.set(cx + 1, top + 5, cz, "minecraft:blue_wool")
    return g


def watch_tower():
    """7x22x7: tháp đá tròn phủ thường xuân, cửa ván có vòm + bậc thềm + cột đèn, thùng / rơm / bia tập bắn quanh chân, ban công gỗ có cờ đội, mái nón."""
    g = Grid(7, 22, 7)
    return _deco_tower(g, 9, "minecraft:spruce_planks", "minecraft:spruce_planks", "minecraft:dark_oak_planks", 0.35, (4, 8),
                       ["minecraft:cobblestone", "minecraft:mossy_cobblestone", "minecraft:cobblestone", "minecraft:stone_bricks"], (3, 6))


def guard_tower():
    """7x23x7: như Watch Tower nhưng đá sạch hơn, mái dark oak, ba lớp lỗ châu mai, ít thường xuân."""
    g = Grid(7, 23, 7)
    return _deco_tower(g, 10, "minecraft:dark_oak_planks", "minecraft:dark_oak_planks", "minecraft:spruce_planks", 0.12, (4, 9),
                       ["minecraft:stone_bricks", "minecraft:cobblestone", "minecraft:stone_bricks", "minecraft:chiseled_stone_bricks"], (3, 6, 8))


def keep():
    """Lâu đài canh 9x18x9: thân vuông 5x5 bằng đá, bốn tháp góc 3x3 cao hơn có mái nhọn + cờ, chân đá cuội/đá phiến, gờ băng,
    cửa vòm có chấn song + bậc thềm + cột đèn, cửa sổ có cánh chớp, cờ treo, lỗ châu mai nhô (machicolation) trên nóc, chòi gác ở giữa."""
    g = Grid(9, 18, 9)
    c = 4
    for x in range(9):                                            # nền: viền đất cỏ, trong là đá
        for z in range(9):
            k = hsh(x, z) % 7
            ring = x < 1 or z < 1 or x > 7 or z > 7
            g.set(x, -1, z, ("minecraft:coarse_dirt" if k < 2 else "minecraft:grass_block") if ring else
                  ("minecraft:cobblestone" if k < 3 else "minecraft:stone_bricks"))
    tur = {(x, z) for x in (0, 1, 2, 6, 7, 8) for z in (0, 1, 2, 6, 7, 8)}
    body = {(x, z) for x in range(2, 7) for z in range(2, 7)}
    bedge = edge_of(body)
    plinth = ["minecraft:cobblestone", "minecraft:mossy_cobblestone", "minecraft:stone_bricks", "minecraft:deepslate_bricks"]
    for (x, z) in body:                                           # thân
        if (x, z) in bedge:
            for y in range(0, 10):
                g.set(x, y, z, stone(x, y, z))
            for y in (0, 1):
                g.set(x, y, z, plinth[hsh(x, y, z) % 4])
            for by in (6, 9):
                g.set(x, by, z, "minecraft:chiseled_stone_bricks" if (x + z) % 2 == 0 else "minecraft:polished_andesite")
        else:
            g.set(x, 0, z, "minecraft:spruce_planks")
    for (tx, tz) in ((1, 1), (7, 1), (1, 7), (7, 7)):             # bốn tháp góc
        cells = {(tx + dx, tz + dz) for dx in (-1, 0, 1) for dz in (-1, 0, 1)}
        for (x, z) in cells:
            if (x, z) == (tx, tz):
                g.set(x, 0, z, "minecraft:spruce_planks")
                continue
            for y in range(0, 13):
                g.set(x, y, z, stone(x, y, z))
            for y in (0, 1):
                g.set(x, y, z, plinth[hsh(x, y, z) % 4])
            for by in (5, 11):
                g.set(x, by, z, "minecraft:chiseled_stone_bricks" if (x + z) % 2 == 0 else "minecraft:polished_andesite")
        ox = -1 if tx < c else 1
        oz = -1 if tz < c else 1
        for y in (3, 8):
            g.set(tx + ox, y, tz, "minecraft:iron_bars"); g.set(tx, y, tz + oz, "minecraft:iron_bars")
        # mái nhọn nhiều bậc: y13 vành bậc thang ngoài, y14 dấu cộng bậc thang, y15 đỉnh nhọn, rồi cột cờ + cờ xanh
        for (x, z) in cells:
            if (x, z) == (tx, tz):
                g.set(x, 13, z, "minecraft:dark_oak_planks"); g.set(x, 14, z, "minecraft:dark_oak_planks"); g.set(x, 15, z, "minecraft:dark_oak_planks")
            else:
                g.set(x, 13, z, stairs("dark_oak_stairs", _outward(tx, tz, x, z)))
        for (dx, dz) in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            g.set(tx + dx, 14, tz + dz, stairs("dark_oak_stairs", _outward(tx, tz, tx + dx, tz + dz)))
        for y in (16, 17):
            g.set(tx, y, tz, "minecraft:oak_fence")
        g.set(tx - ox, 17, tz, "minecraft:blue_wool"); g.set(tx - 2 * ox, 17, tz, "minecraft:blue_wool"); g.set(tx - ox, 16, tz, "minecraft:blue_wool")
    ivy(g, body, bedge, 9, 0.16)
    # cửa vòm ở mặt -z (z = 2): cánh cửa ván, chấn song, đá đỉnh vòm, bậc thềm, hai cột đèn
    g.set(c, 1, 2, "minecraft:dark_oak_door[facing=north,half=lower,hinge=left,open=false]")
    g.set(c, 2, 2, "minecraft:dark_oak_door[facing=north,half=upper,hinge=left,open=false]")
    g.set(c, 3, 2, "minecraft:iron_bars")
    g.set(c, 4, 2, "minecraft:chiseled_stone_bricks")
    g.set(c - 1, 3, 2, stairs("stone_brick_stairs", "east", "top"))
    g.set(c + 1, 3, 2, stairs("stone_brick_stairs", "west", "top"))
    g.set(c, 0, 1, stairs("stone_brick_stairs", "south")); g.set(c, 0, 0, stairs("stone_brick_stairs", "south"))
    for dx in (-1, 1):
        g.set(c + dx, 0, 0, "minecraft:stone_brick_wall"); g.set(c + dx, 1, 0, "minecraft:stone_brick_wall")
        g.set(c + dx, 2, 0, "minecraft:lantern[hanging=false]")
    # cửa sổ có cánh chớp mỗi mặt (tầng 7-8)
    for (wx, wz, f, ax) in ((c, 2, "north", "x"), (c, 6, "south", "x"), (2, c, "west", "z"), (6, c, "east", "z")):
        for y in (7, 8):
            g.set(wx, y, wz, "minecraft:glass_pane[%s]" % ("east=true,west=true" if ax == "x" else "north=true,south=true"))
        ox, oz = (0, -1) if f == "north" else (0, 1) if f == "south" else (-1, 0) if f == "west" else (1, 0)
        for d in (-1, 1):
            px, pz = (wx + d, wz) if ax == "x" else (wx, wz + d)
            for y in (7, 8):
                g.set(px + ox, y, pz + oz, "minecraft:dark_oak_trapdoor[facing=%s,half=bottom,open=true]" % f)
    for dx in (-1, 1):                                            # cờ treo hai bên cửa
        g.set(c + dx, 5, 1, "minecraft:blue_wall_banner[facing=north]")
    g.set(3, 0, 7, "minecraft:barrel[facing=up]"); g.set(4, 0, 7, "minecraft:hay_block[axis=y]"); g.set(5, 0, 7, "minecraft:barrel[facing=up]")
    # nóc: sàn đá, lỗ châu mai nhô ra (bậc úp ngược), tường chắn răng cưa
    for x in range(1, 8):
        for z in range(1, 8):
            if (x, z) in tur:
                continue
            if x in (1, 7) or z in (1, 7):
                g.set(x, 9, z, stairs("stone_brick_stairs", _toward(c, c, x, z), "top"))
                g.set(x, 10, z, "minecraft:stone_bricks")
                g.set(x, 11, z, "minecraft:stone_bricks" if (x + z) % 2 == 0 else "minecraft:stone_brick_slab[type=bottom]")
            else:
                g.set(x, 10, z, "minecraft:stone_bricks")
    # chòi gác giữa nóc: tường đá có cửa sổ kính, mái phiến, cột cờ
    for x in (3, 4, 5):
        for z in (3, 4, 5):
            if (x, z) == (c, c):
                continue
            win = (x, z) in ((4, 3), (3, 4), (5, 4), (4, 5))
            g.set(x, 11, z, "minecraft:glass_pane[%s]" % ("east=true,west=true" if z != 4 else "north=true,south=true") if win else "minecraft:stone_bricks")
            g.set(x, 12, z, "minecraft:stone_bricks")
    # chòi gác lên một tầng nữa, mái chóp 3 bậc (cao hơn bốn tháp góc), đỉnh vàng + cờ đội
    for x in (3, 4, 5):
        for z in (3, 4, 5):
            if (x, z) == (c, c):
                continue
            win = (x, z) in ((4, 3), (3, 4), (5, 4), (4, 5))
            g.set(x, 13, z, "minecraft:glass_pane[%s]" % ("east=true,west=true" if z != 4 else "north=true,south=true") if win else "minecraft:stone_bricks")
    g.set(c, 12, c, "minecraft:lantern[hanging=false]")
    for x in range(2, 7):                                         # y14: mái 5x5 nhô ra, vành bậc thang
        for z in range(2, 7):
            if x in (2, 6) or z in (2, 6):
                g.set(x, 14, z, stairs("dark_oak_stairs", _outward(c, c, x, z)))
            else:
                g.set(x, 14, z, "minecraft:dark_oak_planks")
    for x in (3, 4, 5):                                           # y15: 3x3
        for z in (3, 4, 5):
            if (x, z) == (c, c):
                g.set(x, 15, z, "minecraft:dark_oak_planks")
            else:
                g.set(x, 15, z, stairs("dark_oak_stairs", _outward(c, c, x, z)))
    g.set(c, 16, c, "minecraft:dark_oak_fence") if False else g.set(c, 16, c, "minecraft:oak_fence")
    g.set(c, 17, c, "minecraft:gold_block")
    g.set(c + 1, 16, c, "minecraft:blue_wool"); g.set(c + 2, 16, c, "minecraft:blue_wool"); g.set(c + 1, 15, c, "minecraft:blue_wool")
    return g


def bombard_tower():
    """7x13x7: thân đá lùn r=3 cao 7, nóc hở có lỗ châu mai, đặt đại bác (nòng sắt trên bệ gỗ) hướng ra phía trước."""
    g = Grid(7, 13, 7)
    base_ground(g)
    cells, edge = round_shaft(g, 3, 3, 11.5, 7, slits=(3,))
    ivy(g, cells, edge, 7, 0.10)
    for (x, z) in disc(3, 3, 12.5):
        g.set(x, 7, z, "minecraft:stone_bricks" if (x, z) in edge else "minecraft:stone_brick_slab[type=top]")
    wide = disc(3, 3, 12.5)
    wedge = edge_of(wide)
    for (x, z) in wide:
        if (x, z) in wedge:
            g.set(x, 8, z, "minecraft:stone_bricks" if (x + z) % 2 == 0 else "minecraft:stone_brick_slab[type=bottom]")
    # đại bác: bệ gỗ + nòng (khối sắt/than) hướng -z, bánh xe
    g.set(3, 8, 3, "minecraft:dark_oak_planks")
    g.set(2, 8, 3, "minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true]")
    g.set(4, 8, 3, "minecraft:dark_oak_trapdoor[facing=west,half=bottom,open=true]")
    g.set(3, 9, 3, "minecraft:coal_block"); g.set(3, 9, 2, "minecraft:iron_block"); g.set(3, 9, 1, "minecraft:coal_block")
    # cột cờ
    for y in range(8, 11):
        g.set(5, y, 4, "minecraft:oak_fence")
    g.set(6, 10, 4, "minecraft:blue_wool")
    g.set(3, 4, 0, "minecraft:blue_wall_banner[facing=north]") if (3, 4, 0) not in g.b else None
    return g
