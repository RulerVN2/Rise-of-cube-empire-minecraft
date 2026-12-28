"""Western European style Monastery from the AoE2 image: stone church, nave with brown tile roof (ridge along x), large arched stained glass window on the right gable,
square crenelated tower with spire at the back left, small arched porch before the tower, team colour trim, grass garden + small graveyard.
15x13x13 (x, y, z), front -z. Core (altar) at (7,0,6) in the nave."""
from bgrid import Grid, stairs
from military_buildings import stone, hsh, gable_roof, tile_pick, DLOG, bush
from university_building import hip_roof

W, H, D = 15, 14, 13
BLUE = "minecraft:blue_wool"
GLASS = ["blue", "light_blue", "red", "yellow", "orange", "purple"]


def stone_walls(g, x0, x1, z0, z1, top, ridge=None, band=True, pillar=3, windows=((2, 3),), skip=()):
    """Rectangular box stone wall: stone + corner/every `pillar` cells posts, green trim at the top row (y=top) of long walls, narrow glass windows; gables by ridge ('x'/'z')."""
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            if not (x in (x0, x1) or z in (z0, z1)) or (x, z) in skip:
                continue
            along_x = z in (z0, z1)
            gable = (ridge == "x" and not along_x) or (ridge == "z" and along_x)
            extra = 0
            if gable:
                extra = min(z - z0, z1 - z) if ridge == "x" else min(x - x0, x1 - x)
            corner = x in (x0, x1) and z in (z0, z1)
            pos = x - x0 if along_x else z - z0
            pil = corner or pos % pillar == 0
            for y in range(1, top + extra + 1):
                if y == top and extra == 0 and band and not pil:
                    g.set(x, y, z, BLUE)
                elif pil and y > 1:
                    g.set(x, y, z, "minecraft:stone_bricks")
                else:
                    g.set(x, y, z, stone(x, y, z))
            if not pil:
                for ys in windows:
                    if pos % pillar == pillar // 2 + (0 if pillar > 2 else 0) and ys[-1] <= top + extra - 1:
                        for y in ys:
                            g.set(x, y, z, f"minecraft:glass_pane[{'east=true,west=true' if along_x else 'north=true,south=true'}]")


def monastery():
    g = Grid(W, H, D)
    # ---- floor: grass at edges, gravel/dirt yard inside, stone path from the door
    for x in range(W):
        for z in range(D):
            border = x in (0, W - 1) or z in (0, D - 1)
            k = hsh(x, z) % 9
            if border:
                g.set(x, -1, z, "minecraft:coarse_dirt" if hsh(x, z, 3) % 5 == 0 else "minecraft:grass_block")
            else:
                g.set(x, -1, z, "minecraft:gravel" if k == 0 else ("minecraft:coarse_dirt" if k < 3 else "minecraft:grass_block"))
    for z in range(0, 3):
        for x in (3,):
            g.set(x, -1, z, "minecraft:stone_bricks" if z % 2 else "minecraft:cobblestone")
    for x in range(3, 8):
        g.set(x, -1, 1 if x == 3 else 0, "minecraft:cobblestone")
    # ---- nave: x5..13, z4..10, walls 5 high, gable roof along x
    for x in range(5, 14):
        for z in range(4, 11):
            g.set(x, -1, z, "minecraft:stone_bricks")
            edge = x in (5, 13) or z in (4, 10)
            g.set(x, 0, z, stone(x, 0, z) if edge else ("minecraft:stone_bricks" if (x + z) % 3 else "minecraft:polished_andesite"))
    stone_walls(g, 5, 13, 4, 10, 5, ridge="x", pillar=3, windows=((2, 3, 4),))
    gable_roof(g, "x", 6, 4, 10, 5, 13, tile_pick("spruce", "jungle", 2))
    # ---- big arched stained glass window on the right gable (x=13), facing +x
    arch = {2: (5, 9), 3: (5, 9), 4: (5, 9), 5: (6, 8), 6: (7, 7)}
    for y, (a, b) in arch.items():
        for z in range(a, b + 1):
            col = GLASS[(z * 2 + y) % len(GLASS)] if (z + y) % 2 == 0 else GLASS[(z + y * 3) % len(GLASS)]
            g.set(13, y, z, f"minecraft:{col}_stained_glass_pane[north=true,south=true]")
    for z in range(5, 10):                                    # stone frame + middle mullion
        g.set(13, 1, z, "minecraft:chiseled_stone_bricks")
    g.set(13, 4, 7, "minecraft:stone_brick_wall[up=true]") if False else None
    for y, (a, b) in arch.items():
        for z in (a - 1, b + 1):
            if g.b.get((13, y, z)) is not None and "glass" in g.b.get((13, y, z), ""):
                continue
            g.set(13, y, z, "minecraft:stone_bricks")
    # ---- side door at the front of the nave (x=9, z=4) to the yard: stone arch
    for y in (1, 2):
        g.set(9, y, 4, "minecraft:air")
    g.set(9, 3, 4, "minecraft:stone_brick_slab[type=bottom]")
    g.set(9, 0, 3, "minecraft:stone_brick_stairs[facing=south,half=bottom,shape=straight]")
    g.set(9, -1, 3, "minecraft:stone_bricks")
    # ---- tower (x1..5, z5..9): 9 high, crenels, spire
    for x in range(1, 6):
        for z in range(5, 10):
            g.set(x, -1, z, "minecraft:stone_bricks")
            edge = x in (1, 5) or z in (5, 9)
            g.set(x, 0, z, stone(x, 0, z) if edge else "minecraft:spruce_planks")
    stone_walls(g, 1, 5, 5, 9, 9, band=False, pillar=4, windows=((5, 6), (7, 7)))
    for x in range(1, 6):
        for z in range(5, 10):
            if x in (1, 5) or z in (5, 9):
                corner = x in (1, 5) and z in (5, 9)
                if corner:
                    g.set(x, 10, z, "minecraft:stone_bricks"); g.set(x, 11, z, "minecraft:stone_brick_slab[type=bottom]")
                elif (x + z) % 2 == 0:
                    g.set(x, 10, z, "minecraft:stone_bricks")
    hip_roof(g, 2, 4, 6, 8, 10, base="spruce")
    for y in (1, 2, 3):                                       # passage between tower and nave
        g.set(5, y, 7, "minecraft:air")
    g.set(5, 4, 7, "minecraft:stone_brick_slab[type=bottom]")
    # green band around the tower (y=4)
    for x in range(1, 6):
        for z in range(5, 10):
            if (x in (1, 5) or z in (5, 9)) and g.b.get((x, 4, z), "").startswith("minecraft:stone") and hsh(x, z) % 2 == 0:
                g.set(x, 4, z, BLUE)
    # ---- porch (x2..4, z2..5): low, gable along z, arched door in front
    for x in range(2, 5):
        for z in range(2, 5):
            g.set(x, -1, z, "minecraft:stone_bricks")
            g.set(x, 0, z, "minecraft:spruce_planks")
    stone_walls(g, 2, 4, 2, 5, 3, ridge="z", pillar=2, band=False, windows=(), skip=((2, 5), (3, 5), (4, 5)))
    for y in (1, 2):
        g.set(3, y, 2, "minecraft:air")
    g.set(2, 3, 2, "minecraft:stone_bricks"); g.set(4, 3, 2, "minecraft:stone_bricks")
    g.set(3, 3, 2, "minecraft:stone_brick_slab[type=bottom]")
    g.set(2, 2, 2, "minecraft:stone_brick_stairs[facing=east,half=top,shape=straight]") if False else None
    for x in (2, 4):
        g.set(x, 3, 2, BLUE)
    gable_roof(g, "z", 4, 2, 4, 2, 5, tile_pick("spruce", "jungle", 2))
    g.set(3, 0, 1, "minecraft:stone_brick_stairs[facing=south,half=bottom,shape=straight]")
    g.set(3, -1, 1, "minecraft:stone_bricks")
    # ---- nave interior: red carpet down the aisle, pews (wooden benches), altar + lectern at the end, lamps
    for x in range(6, 13):
        g.set(x, 0, 7, "minecraft:red_carpet") if False else None
    for x in range(6, 12):
        for z in (5, 9):
            if x % 2 == 0:
                g.set(x, 1, z, "minecraft:spruce_stairs[facing=east,half=bottom,shape=straight]")
    g.set(12, 1, 7, "minecraft:chiseled_stone_bricks")
    g.set(12, 2, 7, "minecraft:lectern[facing=west,has_book=false,powered=false]")
    g.set(12, 1, 6, "minecraft:bookshelf"); g.set(12, 1, 8, "minecraft:bookshelf")
    for x, z in ((6, 6), (6, 8), (11, 6), (11, 8)):
        g.set(x, 4, z, "minecraft:lantern[hanging=true]")
    g.set(2, 1, 6, "minecraft:lectern[facing=east,has_book=false,powered=false]")
    g.set(4, 1, 8, "minecraft:chest[facing=west]")
    g.set(2, 1, 8, "minecraft:barrel[facing=up]")
    g.set(3, 4, 7, "minecraft:lantern[hanging=true]")
    # ---- garden + small graveyard in the right yard
    for x, z in ((10, 1), (12, 1), (11, 3), (13, 2)):
        g.set(x, 0, z, "minecraft:stone_brick_slab[type=bottom]")
    g.set(10, 0, 2, "minecraft:cobblestone_wall"); g.set(12, 0, 3, "minecraft:cobblestone_wall")
    g.set(7, 0, 2, "minecraft:oak_fence"); g.set(7, 1, 2, "minecraft:lantern[hanging=false]")
    for x, z in ((0, 3), (0, 8), (0, 11), (14, 2), (14, 11), (1, 11), (5, 12), (9, 12), (12, 12), (1, 1), (13, 0)):
        if g.b.get((x, 0, z)) is None:
            bush(g, x, 0, z)
    for x in range(W):
        for z in range(D):
            if g.b.get((x, 0, z)) is None and g.b.get((x, -1, z)) == "minecraft:grass_block" and (x, z) != (7, 6):
                h = hsh(x, z, 11) % 100
                if h < 20:
                    g.set(x, 0, z, "minecraft:grass")
                elif h < 28:
                    g.set(x, 0, z, "minecraft:poppy" if h % 2 else "minecraft:dandelion")
    return g
