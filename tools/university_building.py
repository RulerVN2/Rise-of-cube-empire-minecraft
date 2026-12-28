"""Western European style University from the AoE2 image: long two storey hall with brown roof (ridge along x), a porch projecting forward with a cross gable and wooden steps,
square spired tower on the right, yard with a statue on a plinth, team colour band around the walls, glass windows + dark oak posts, bushes.
13x11x11, front -z. Core (lectern) at (6,0,5) in the main hall."""
from bgrid import Grid, stairs
from military_buildings import stone, hsh, gable_roof, tile_pick, DLOG, PLASTER, bush

W, H, D = 13, 11, 11
BAND = "minecraft:blue_wool"


def pick():
    return tile_pick("spruce", "jungle", 2)           # brown wooden tiles mixed with dark brown


def hip_roof(g, x0, x1, z0, z1, y0, base="spruce"):
    """Spire: each layer a ring of stairs facing the centre, corners planks; last layer solid."""
    i = 0
    while x0 + i <= x1 - i and z0 + i <= z1 - i:
        a, b, c, d = x0 + i, x1 - i, z0 + i, z1 - i
        y = y0 + i
        for x in range(a, b + 1):
            for z in range(c, d + 1):
                ring = x in (a, b) or z in (c, d)
                if not ring:
                    continue
                corner = x in (a, b) and z in (c, d)
                if b - a < 2 or d - c < 2 or corner:
                    g.set(x, y, z, f"minecraft:{base}_planks")
                elif z == c:
                    g.set(x, y, z, stairs(f"{base}_stairs", "south"))
                elif z == d:
                    g.set(x, y, z, stairs(f"{base}_stairs", "north"))
                elif x == a:
                    g.set(x, y, z, stairs(f"{base}_stairs", "east"))
                else:
                    g.set(x, y, z, stairs(f"{base}_stairs", "west"))
        if b - a < 2 or d - c < 2:
            for x in range(a, b + 1):
                for z in range(c, d + 1):
                    g.set(x, y, z, f"minecraft:{base}_planks")
            g.set((a + b) // 2, y + 1, (c + d) // 2, f"minecraft:{base}_slab[type=bottom]")
            break
        i += 1


def walls(g, x0, x1, z0, z1, top, ridge=None, post_every=3, band=True, win_rows=((2,), (4,))):
    """Rectangular box walls: stone base (y1), plaster, green band (y3), wooden beam (y=top), wooden posts; pointed gables following the roof if there is a ridge ('x'/'z')."""
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            if not (x in (x0, x1) or z in (z0, z1)):
                continue
            along_x = z in (z0, z1)                                   # walls along x (front/back)
            gable = (ridge == "x" and not along_x) or (ridge == "z" and along_x)
            extra = 0
            if gable:
                if ridge == "x":
                    extra = min(z - z0, z1 - z)
                else:
                    extra = min(x - x0, x1 - x)
            corner = x in (x0, x1) and z in (z0, z1)
            pos = x - x0 if along_x else z - z0
            is_post = corner or pos % post_every == 0
            for y in range(1, top + extra + 1):
                if is_post:
                    g.set(x, y, z, f"{DLOG}[axis=y]")
                elif y == 1:
                    g.set(x, y, z, stone(x, y, z))
                elif y == top and extra == 0:
                    g.set(x, y, z, f"{DLOG}[axis={'x' if along_x else 'z'}]")
                elif y == 3 and band:
                    g.set(x, y, z, BAND)
                else:
                    g.set(x, y, z, PLASTER)
            if not is_post and not corner:
                for ys in win_rows:
                    for y in ys:
                        if y <= top + extra - 1 and (pos % post_every) == post_every // 2:
                            g.set(x, y, z, f"minecraft:glass_pane[{'east=true,west=true' if along_x else 'north=true,south=true'}]")


def _core():
    g = Grid(W, H, D)
    # ---- floor: gravel/dirt yard, stone path from porch to statue
    for x in range(W):
        for z in range(D):
            k = hsh(x, z) % 9
            g.set(x, -1, z, "minecraft:gravel" if k == 0 else ("minecraft:coarse_dirt" if k < 3 else "minecraft:dirt_path"))
    for x in range(2, 7):
        for z in range(0, 3):
            g.set(x, -1, z, "minecraft:stone_bricks" if (x + z) % 2 else "minecraft:cobblestone")
    for x in range(7, 10):
        for z in range(0, 3):
            g.set(x, -1, z, "minecraft:stone_bricks")
    # ---- main hall A (x0..8, z4..10): stone base + plank floor
    for x in range(0, 9):
        for z in range(4, 11):
            g.set(x, -1, z, "minecraft:stone_bricks")
            edge = x in (0, 8) or z in (4, 10)
            g.set(x, 0, z, stone(x, 0, z) if edge else ("minecraft:cobblestone" if (x + z) % 4 == 0 else "minecraft:spruce_planks"))
    walls(g, 0, 8, 4, 10, 5, ridge="x", post_every=4)
    # ---- porch B (x2..6, z1..3): cross gable, main door + wooden steps
    for x in range(2, 7):
        for z in range(1, 4):
            g.set(x, -1, z, "minecraft:stone_bricks")
            g.set(x, 0, z, "minecraft:spruce_planks")
    walls(g, 2, 6, 1, 3, 5, ridge="z", post_every=4, win_rows=((2,), (4,)))
    for z in (1, 2, 3):                                       # B opens into hall A: remove B's back wall (it is A's front wall)
        pass
    for x in (3, 4, 5):                                       # cut hall A's front wall for the entrance
        for y in (1, 2, 3):
            g.set(x, y, 4, "minecraft:air")
    for y in (1, 2, 3):                                       # main door mid porch front
        g.set(4, y, 1, "minecraft:air")
    g.set(4, 4, 1, f"{DLOG}[axis=x]")
    g.set(3, 4, 1, "minecraft:blue_wool"); g.set(5, 4, 1, "minecraft:blue_wool")
    for x in (3, 4, 5):                                       # wooden steps before the door
        g.set(x, 0, 0, stairs("spruce_stairs", "south"))
        g.set(x, -1, 0, "minecraft:stone_bricks")
    # ---- tower C (x9..12, z3..6): two storeys, spire
    for x in range(9, 13):
        for z in range(3, 7):
            g.set(x, -1, z, "minecraft:stone_bricks")
            edge = x in (9, 12) or z in (3, 6)
            g.set(x, 0, z, stone(x, 0, z) if edge else "minecraft:spruce_planks")
    walls(g, 9, 12, 3, 6, 6, post_every=4, win_rows=((2,), (4, 5)))
    # ---- roof
    gable_roof(g, "x", 6, 4, 10, 0, 8, pick())                # main hall (ridge along x)
    gable_roof(g, "z", 6, 2, 6, 1, 4, pick())                 # porch: ridge along z, over the main hall roof
    hip_roof(g, 9, 12, 3, 6, 7)                               # tower
    # ---- in the hall: bookshelves, lectern, enchanting table, lamps (core at (6,0,5))
    for x in range(1, 8):
        if x in (3, 5):
            continue
        g.set(x, 1, 9, "minecraft:bookshelf"); g.set(x, 2, 9, "minecraft:bookshelf"); g.set(x, 3, 9, "minecraft:bookshelf")
    g.set(3, 1, 9, "minecraft:lectern[facing=south,has_book=false,powered=false]")
    g.set(5, 1, 9, "minecraft:lectern[facing=south,has_book=false,powered=false]")
    for z in (6, 7, 8):
        g.set(1, 1, z, "minecraft:bookshelf"); g.set(1, 2, z, "minecraft:bookshelf")
    g.set(7, 1, 6, "minecraft:enchanting_table")
    g.set(7, 1, 8, "minecraft:barrel[facing=up]")
    for x, z in ((1, 9), (7, 9), (1, 5), (7, 7)):
        g.set(x, 4 if (x, z) in ((1, 5), (7, 7)) else 4, z, "minecraft:lantern[hanging=false]")
    g.set(10, 1, 4, "minecraft:bookshelf"); g.set(11, 1, 5, "minecraft:bookshelf")        # in the tower
    g.set(11, 1, 4, "minecraft:lantern[hanging=false]")
    # ---- paved yard right of the porch (no statue): benches on both sides
    for x in range(7, 10):
        for z in range(0, 3):
            g.set(x, 0, z, "minecraft:stone_brick_slab[type=bottom]" if (x + z) % 2 else "minecraft:cobblestone_slab[type=bottom]")
    g.set(8, 0, 2, "minecraft:spruce_stairs[facing=north,half=bottom,shape=straight]")
    g.set(8, 0, 0, "minecraft:spruce_stairs[facing=south,half=bottom,shape=straight]")
    # ---- bushes, barrels, benches
    for x, z in ((0, 3), (1, 3), (7, 3), (8, 3), (0, 0), (12, 2), (11, 2), (10, 7), (12, 7), (0, 1), (6, 0)):
        if g.b.get((x, 0, z)) is None:
            bush(g, x, 0, z)
    g.set(1, 0, 2, "minecraft:spruce_stairs[facing=east,half=bottom,shape=straight]")
    g.set(10, 0, 2, "minecraft:barrel[facing=up]")
    return g


PAD = 1                                                 # garden border around the building
FLOWERS = ("poppy", "dandelion", "cornflower", "azure_bluet")


def university():
    """Core building + 1 cell garden border: grass, ferns, flowers, bushes and ivy climbing walls. Core still centred (7,0,6)."""
    inner = _core()
    g = Grid(W + 2 * PAD, H, D + 2 * PAD)
    for (x, y, z), b in inner.b.items():
        g.set(x + PAD, y, z + PAD, b)
    GW, GD = W + 2 * PAD, D + 2 * PAD
    keep = {"minecraft:coarse_dirt", "minecraft:dirt_path", "minecraft:gravel"}
    for x in range(GW):
        for z in range(GD):
            border = x < PAD or z < PAD or x >= GW - PAD or z >= GD - PAD
            if border:
                g.set(x, -1, z, "minecraft:coarse_dirt" if hsh(x, z, 3) % 5 == 0 else "minecraft:grass_block")
            if g.b.get((x, 0, z)) is not None or g.b.get((x, -1, z)) not in keep | {"minecraft:grass_block"}:
                continue
            path = 3 <= x <= 7 and z <= 4            # path from the porch: left empty
            if path or (x, z) == (GW // 2, GD // 2):
                continue
            h = hsh(x, z, 11) % 100
            ground = g.b.get((x, -1, z))
            if ground == "minecraft:gravel" and not border:
                continue
            plant = None
            if h < 13:
                plant = "minecraft:oak_leaves[persistent=true,distance=7]"
            elif h < 38:
                plant = "minecraft:grass"
            elif h < 46:
                plant = "minecraft:fern"
            elif h < 54:
                plant = "minecraft:" + FLOWERS[hsh(x, z, 5) % len(FLOWERS)]
            if plant:
                g.set(x, -1, z, "minecraft:grass_block")
                g.set(x, 0, z, plant)
    # ivy on outer walls (needs an empty cell against the wall)
    def vine(x, y, z, face):
        if g.b.get((x, y, z)) is None:
            g.set(x, y, z, f"minecraft:vine[{face}=true]")
    for x in list(range(PAD, PAD + 9)):
        if hsh(x, 1, 9) % 3 == 0 and not (PAD + 2 <= x <= PAD + 6):
            for y in (1, 2, 3):
                vine(x, y, PAD + 3, "south")                 # main hall front (z=4 -> vines at z=3)
    for z in range(PAD + 5, PAD + 11):
        if hsh(1, z, 9) % 3 == 0:
            for y in (1, 2):
                vine(PAD - 1, y, z, "east")                  # left gable wall (x=0)
    for z in range(PAD + 4, PAD + 7):
        if hsh(2, z, 9) % 2 == 0:
            for y in (1, 2, 3, 4):
                vine(PAD + 13, y, z, "west")                 # right wall of the tower (x=12)
    return g
