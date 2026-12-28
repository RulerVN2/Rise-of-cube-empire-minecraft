"""Xenon Hospital (Byzantines, public 'xenon' hospital): white quartz hall with columns + arched windows, front colonnade, red tile roof, central dome with gold cross,
red cross on the facade, sick beds + red carpet + medicine shelves inside, low walled yard, front flower garden, well + herb garden behind.
13x14x13 (x, y, z), front -z. Core (stand) at (6,0,6) mid hall."""
from bgrid import Grid, stairs
from military_buildings import hsh, bush

W, H, D = 13, 14, 13
X0, X1, Z0, Z1 = 2, 10, 3, 10
QS = "minecraft:quartz_stairs"


def qst(facing, half="bottom"):
    return f"{QS}[facing={facing},half={half},shape=straight]"


def xenon_hospital():
    g = Grid(W, H, D)
    # ---- floor: grass, gravel, paved path from gate to porch
    for x in range(W):
        for z in range(D):
            k = hsh(x, z) % 9
            border = x in (0, W - 1) or z in (0, D - 1)
            if border:
                g.set(x, -1, z, "minecraft:grass_block")
            else:
                g.set(x, -1, z, "minecraft:gravel" if k == 0 else ("minecraft:coarse_dirt" if k < 2 else "minecraft:grass_block"))
    for z in range(0, 3):                                              # main path
        for x in (5, 6, 7):
            g.set(x, -1, z, "minecraft:polished_andesite" if (x + z) % 2 else "minecraft:stone_bricks")
    # ---- low wall around the yard (gate gap mid front), lit corner posts
    for x in range(W):
        for z in range(D):
            if x in (0, W - 1) or z in (0, D - 1):
                if z == 0 and 5 <= x <= 7:
                    continue
                g.set(x, 0, z, "minecraft:stone_brick_wall")
    for x, z in ((0, 0), (W - 1, 0), (0, D - 1), (W - 1, D - 1), (4, 0), (8, 0)):
        g.set(x, 0, z, "minecraft:stone_bricks"); g.set(x, 1, z, "minecraft:lantern[hanging=false]")
    # ---- floor + hall walls
    for x in range(X0, X1 + 1):
        for z in range(Z0, Z1 + 1):
            g.set(x, -1, z, "minecraft:stone_bricks")
            edge = x in (X0, X1) or z in (Z0, Z1)
            g.set(x, 0, z, "minecraft:smooth_quartz" if edge else ("minecraft:quartz_block" if (x + z) % 2 else "minecraft:polished_diorite"))
    for x in range(X0, X1 + 1):
        for z in range(Z0, Z1 + 1):
            if not (x in (X0, X1) or z in (Z0, Z1)):
                continue
            corner = x in (X0, X1) and z in (Z0, Z1)
            pos = (x - X0) if z in (Z0, Z1) else (z - Z0)
            pillar = corner or pos % 4 == 0
            for y in range(1, 6):
                if pillar:
                    g.set(x, y, z, "minecraft:quartz_pillar[axis=y]")
                elif y == 5:
                    g.set(x, y, z, "minecraft:chiseled_quartz_block")
                else:
                    g.set(x, y, z, "minecraft:smooth_quartz" if hsh(x, y, z) % 4 else "minecraft:quartz_bricks")
            g.set(x, 1, z, "minecraft:chiseled_quartz_block") if pillar else None          # column bases
            if not pillar and pos % 4 == 2:                                                 # arched window between two columns
                pane = "east=true,west=true" if z in (Z0, Z1) else "north=true,south=true"
                for y in (2, 3):
                    g.set(x, y, z, f"minecraft:white_stained_glass_pane[{pane}]")
                face = "north" if z == Z0 else "south" if z == Z1 else "west" if x == X0 else "east"
                g.set(x, 4, z, qst(face, "top"))
    # ---- main door (x=6, z=3) + colonnade + steps + red cross
    for y in (1, 2):
        g.set(6, y, Z0, "minecraft:air")
    g.set(6, 3, Z0, "minecraft:red_concrete")
    for y in (4, 5):
        g.set(6, y, Z0, "minecraft:red_concrete")
    g.set(5, 4, Z0, "minecraft:red_concrete"); g.set(7, 4, Z0, "minecraft:red_concrete")
    for x in (4, 8):                                                   # porch: 2 columns 4 high, capitals + flat roof + pediment
        for y in range(0, 5):
            g.set(x, y, 1, "minecraft:quartz_pillar[axis=y]")
        g.set(x, 5, 1, "minecraft:chiseled_quartz_block")
    for x in range(4, 9):
        for z in (1, 2):
            g.set(x, 5, z, "minecraft:quartz_slab[type=bottom]") if not (x in (4, 8) and z == 1) else None
            g.set(x, -1, z, "minecraft:stone_bricks")
        g.set(x, 5, 1, "minecraft:chiseled_quartz_block" if x in (4, 8) else "minecraft:quartz_bricks")
    for x in range(5, 8):
        g.set(x, 6, 1, qst("south")); g.set(x, 6, 2, "minecraft:quartz_slab[type=bottom]")
    g.set(6, 7, 1, "minecraft:quartz_slab[type=bottom]")
    for x in range(5, 8):                                              # steps
        g.set(x, 0, 0, qst("south"))
    for x in range(4, 9):
        g.set(x, 0, 2, "minecraft:smooth_quartz")
    # ---- red tile pyramid roof: y6, y7, y8 (solid)
    for i, y in ((0, 6), (1, 7), (2, 8)):
        a, b, c, d = X0 + i, X1 - i, Z0 + i, Z1 - i
        for x in range(a, b + 1):
            for z in range(c, d + 1):
                if i == 2:
                    g.set(x, y, z, "minecraft:red_nether_bricks")
                    continue
                if not (x in (a, b) or z in (c, d)):
                    continue
                corner = x in (a, b) and z in (c, d)
                if corner:
                    g.set(x, y, z, "minecraft:red_nether_bricks")
                elif z == c:
                    g.set(x, y, z, stairs("red_nether_brick_stairs", "south"))
                elif z == d:
                    g.set(x, y, z, stairs("red_nether_brick_stairs", "north"))
                elif x == a:
                    g.set(x, y, z, stairs("red_nether_brick_stairs", "east"))
                else:
                    g.set(x, y, z, stairs("red_nether_brick_stairs", "west"))
    # inner ceiling
    for x in range(X0 + 1, X1):
        for z in range(Z0 + 1, Z1):
            if g.b.get((x, 6, z)) is None:
                g.set(x, 6, z, "minecraft:smooth_quartz_slab[type=top]")
    # ---- central dome (x5..7, z5..7): round drum + dome + gold cross
    for x in range(5, 8):
        for z in range(5, 8):
            for y in (9, 10):
                ring = x in (5, 7) or z in (5, 7)
                if ring:
                    g.set(x, y, z, "minecraft:quartz_bricks" if (x, z) in ((5, 5), (5, 7), (7, 5), (7, 7)) else "minecraft:white_stained_glass_pane" if y == 10 else "minecraft:smooth_quartz")
                else:
                    g.set(x, y, z, "minecraft:air")
            g.set(x, 11, z, "minecraft:smooth_quartz")
    for x, z, f in ((5, 6, "east"), (7, 6, "west"), (6, 5, "south"), (6, 7, "north")):
        g.set(x, 11, z, qst(f))
    g.set(6, 11, 6, "minecraft:quartz_block")
    g.set(6, 12, 6, "minecraft:gold_block"); g.set(6, 13, 6, "minecraft:gold_block")
    g.set(5, 13, 6, "minecraft:gold_block") if False else None
    # ---- interior
    for z in range(4, 10):
        g.set(6, 1, z, "minecraft:red_carpet") if z != 6 else None
    for z in (4, 6, 8):
        g.set(3, 1, z, "minecraft:white_bed[facing=east,part=foot]"); g.set(4, 1, z, "minecraft:white_bed[facing=east,part=head]")
        g.set(9, 1, z, "minecraft:red_bed[facing=west,part=foot]"); g.set(8, 1, z, "minecraft:red_bed[facing=west,part=head]")
    for z in (5, 7):
        g.set(3, 1, z, "minecraft:potted_red_tulip"); g.set(9, 1, z, "minecraft:potted_white_tulip")
    for x in (4, 5):
        g.set(x, 1, 9, "minecraft:bookshelf"); g.set(x, 2, 9, "minecraft:bookshelf")
    for x in (7, 8):
        g.set(x, 1, 9, "minecraft:bookshelf"); g.set(x, 2, 9, "minecraft:bookshelf")
    g.set(6, 2, 9, "minecraft:lectern[facing=north,has_book=false,powered=false]")
    g.set(3, 1, 9, "minecraft:brewing_stand[has_bottle_0=false,has_bottle_1=false,has_bottle_2=false]")
    g.set(9, 1, 9, "minecraft:cauldron")
    g.set(3, 1, 3 + 1, "minecraft:white_bed[facing=east,part=foot]")
    for x, z in ((4, 4), (8, 4), (4, 8), (8, 8)):
        g.set(x, 5, z, "minecraft:lantern[hanging=true]")
    g.set(6, 5, 6, "minecraft:lantern[hanging=true]")
    # ---- garden: front flower bed (fenced), well + herb garden behind
    for x0 in (1, 9):
        for x in range(x0, x0 + 3):
            for z in (1, 2):
                if g.b.get((x, -1, z)) == "minecraft:stone_bricks":
                    continue
                g.set(x, 0, z, ("minecraft:red_tulip", "minecraft:white_tulip", "minecraft:azure_bluet", "minecraft:cornflower")[hsh(x, z) % 4])
    for x, z in ((1, 3), (11, 3)):
        bush(g, x, 0, z)
    g.set(2, 0, 11, "minecraft:cobblestone_wall"); g.set(4, 0, 11, "minecraft:cobblestone_wall")
    g.set(2, 1, 11, "minecraft:cobblestone_wall"); g.set(4, 1, 11, "minecraft:cobblestone_wall")
    g.set(3, 0, 11, "minecraft:water_cauldron[level=3]")
    for x in range(2, 5):
        g.set(x, 2, 11, "minecraft:stone_brick_slab[type=bottom]")
    for x in range(6, 11):                                              # herb row
        for z in (11, 12):
            if z == 11 or x % 2 == 0:
                g.set(x, 0, z, ("minecraft:allium", "minecraft:lily_of_the_valley", "minecraft:blue_orchid", "minecraft:oxeye_daisy")[(x + z) % 4])
    g.set(6, 0, 12, "minecraft:composter[level=4]"); g.set(11, 0, 11, "minecraft:hay_block")
    for x, z in ((1, 5), (1, 9), (11, 5), (11, 9), (0, 6), (12, 6), (6, 12)):
        if g.b.get((x, 0, z)) is None:
            bush(g, x, 0, z)
    for x in range(W):
        for z in range(D):
            if g.b.get((x, 0, z)) is None and g.b.get((x, -1, z)) == "minecraft:grass_block" and (x, z) != (6, 6):
                h = hsh(x, z, 13) % 100
                if h < 16:
                    g.set(x, 0, z, "minecraft:grass")
                elif h < 26:
                    g.set(x, 0, z, "minecraft:red_tulip" if h % 2 else "minecraft:white_tulip")
    return g
