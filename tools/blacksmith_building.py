"""Blacksmith in the Western European style of Barracks/Stable: stone base, half timbered hall (dark oak posts, plaster), beige - rose tile roof.
9x10x11, front is -z, core (anvil stand) mid yard (4,0,5)."""
from bgrid import Grid, stairs
from military_buildings import stone, hsh, gable_roof, tile_pick, DLOG, PLASTER, bush


def blacksmith():
    W, H, D = 9, 10, 11
    g = Grid(W, H, D)
    HZ0, HZ1 = 6, 10                                   # hall walls along z (z=6 is the open front showing the forge)
    # --- floor: cobble/gravel yard, stone path from gate to hall, plank hall floor
    for x in range(W):
        for z in range(D):
            k = hsh(x, z) % 9
            g.set(x, -1, z, "minecraft:gravel" if k == 0 else ("minecraft:coarse_dirt" if k < 3 else "minecraft:dirt_path"))
    for z in range(0, HZ0):
        for x in (3, 4, 5):
            g.set(x, -1, z, "minecraft:stone_bricks" if (z + x) % 2 else "minecraft:cobblestone")
    for x in range(W):
        for z in range(HZ0, HZ1 + 1):
            edge = x in (0, W - 1) or z in (HZ0, HZ1)
            g.set(x, -1, z, "minecraft:stone_bricks")
            g.set(x, 0, z, stone(x, 0, z) if edge else ("minecraft:cobblestone" if (x + z) % 3 == 0 else "minecraft:spruce_planks"))
    # --- hall walls
    def top_at(z):                                     # gable height by roof
        return 4 + min(z - HZ0, HZ1 - z)
    posts_front = {0, 2, 6, 8}
    for x in range(W):
        for z in range(HZ0, HZ1 + 1):
            if not (x in (0, W - 1) or z in (HZ0, HZ1)):
                continue
            ends = x in (0, W - 1)
            top = top_at(z) if ends else 4
            is_post = (ends and z in (HZ0, (HZ0 + HZ1) // 2, HZ1)) or (z in (HZ0, HZ1) and x in posts_front)
            for y in range(1, top + 1):
                if z == HZ0 and 3 <= x <= 5 and y <= 3:
                    continue                           # wide front opening: the forge is visible
                if is_post:
                    g.set(x, y, z, f"{DLOG}[axis=y]")
                elif y == 1:
                    g.set(x, y, z, stone(x, y, z))
                elif y == 4:
                    g.set(x, y, z, f"{DLOG}[axis={'z' if ends else 'x'}]")
                else:
                    g.set(x, y, z, PLASTER)
            if not is_post and not ends and z == HZ0:
                for y in (2, 3):
                    if x in (1, 7):
                        g.set(x, y, z, "minecraft:glass_pane[east=true,west=true]")
            if not is_post and z == HZ1 and x in (3, 5):
                for y in (2, 3):
                    g.set(x, y, z, "minecraft:glass_pane[east=true,west=true]")
            if ends and z in (HZ0 + 1, HZ1 - 1):
                for y in (2, 3):
                    g.set(x, y, z, "minecraft:glass_pane[north=true,south=true]")
    # team colour band on the front lintel (both sides of the opening)
    for x in (1, 7):
        g.set(x, 3, HZ0, "minecraft:blue_wool")
    g.set(3, 4, HZ0, f"{DLOG}[axis=x]")
    for x in (3, 4, 5):
        g.set(x, 4, HZ0, f"{DLOG}[axis=x]")
    # --- hall roof (ridge along x), beige - rose tiles
    gable_roof(g, "x", 5, HZ0, HZ1, 0, W - 1, tile_pick())
    # --- stone chimney at the back right, above the roof; fire on top
    for y in range(1, 9):
        for x, z in ((6, 9), (7, 9), (6, 10), (7, 10)):
            g.set(x, y, z, stone(x, y, z))
    for x, z in ((6, 9), (7, 9), (6, 10), (7, 10)):
        g.set(x, 9, z, "minecraft:stone_brick_slab[type=bottom]" if (x, z) != (6, 9) else "minecraft:stone_bricks")
    g.set(7, 9, 9, "minecraft:campfire[lit=true,facing=north]")
    # --- in the hall: forge, anvil, grindstone, smithing table, water barrel
    g.set(6, 1, 8, "minecraft:blast_furnace[facing=north,lit=true]")
    g.set(7, 1, 8, "minecraft:furnace[facing=north,lit=true]")
    g.set(6, 2, 8, "minecraft:stone_bricks"); g.set(7, 2, 8, "minecraft:stone_bricks")
    g.set(4, 1, 8, "minecraft:anvil[facing=east]")
    g.set(1, 1, 9, "minecraft:smithing_table")
    g.set(2, 1, 9, "minecraft:grindstone[face=floor,facing=north]")
    g.set(1, 1, 7, "minecraft:water_cauldron[level=3]")
    g.set(2, 1, 7, "minecraft:barrel[facing=up]")
    g.set(3, 1, 9, "minecraft:chest[facing=north]")
    for x in (2, 6):
        g.set(x, 3, 8, "minecraft:lantern[hanging=true]")
    # --- yard wall: stone base, beige plank top (sides and front), wooden gate with beam
    for z in range(0, HZ0):
        for x in (0, W - 1):
            g.set(x, 0, z, stone(x, 0, z)); g.set(x, 1, z, stone(x, 1, z)); g.set(x, 2, z, "minecraft:birch_planks")
    for x in range(1, W - 1):
        if 3 <= x <= 5:
            continue
        g.set(x, 0, 0, stone(x, 0, 0)); g.set(x, 1, 0, stone(x, 1, 0)); g.set(x, 2, 0, "minecraft:birch_planks")
    for x in (2, 6):                                   # gate posts
        for y in range(0, 4):
            g.set(x, y, 0, f"{DLOG}[axis=y]")
    for x in (3, 4, 5):
        g.set(x, 3, 0, f"{DLOG}[axis=x]")
    g.set(3, 2, 0, "minecraft:lantern[hanging=true]"); g.set(5, 2, 0, "minecraft:lantern[hanging=true]")
    for x in (1, 7):                                   # team flags at both sides of the gate
        g.set(x, 1, 0, "minecraft:blue_wool"); g.set(x, 2, 0, "minecraft:blue_wool")
    for x, z in ((0, 0), (W - 1, 0), (0, HZ0 - 1), (W - 1, HZ0 - 1)):
        g.set(x, 3, z, "minecraft:lantern[hanging=false]")
    # --- yard: outdoor anvil, water trough, coal, barrels, weapons waiting to be ground
    g.set(1, 0, 2, "minecraft:anvil[facing=north]")
    g.set(7, 0, 2, "minecraft:grindstone[face=floor,facing=south]")
    g.set(1, 0, 4, "minecraft:water_cauldron[level=3]")
    g.set(7, 0, 4, "minecraft:coal_block"); g.set(7, 1, 4, "minecraft:coal_block"); g.set(7, 0, 3, "minecraft:coal_block")
    g.set(1, 0, 1, "minecraft:barrel[facing=up]")
    g.set(7, 0, 1, "minecraft:barrel[facing=up]")
    g.set(2, 0, 4, "minecraft:oak_fence"); g.set(2, 1, 4, "minecraft:oak_fence")
    for x, z in ((1, 5), (7, 5)):
        if g.b.get((x, 0, z)) is None:
            bush(g, x, 0, z)
    return g
