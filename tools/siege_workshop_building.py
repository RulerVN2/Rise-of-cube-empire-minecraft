"""Siege Workshop from the AoE2 image: timber frame shed on a stone base, white plaster between dark posts, two slope tile roof overhanging the front,
wide front opening (double doors open against the posts), a Battering Ram and Mangonel being assembled inside, outside a wooden crane lifting a log, wheels, woodpile, barrels, team colour flags.
15x14x13 (x, y, z), front -z. Core (assembly post) at (7,0,6) mid building."""
from bgrid import Grid, drop_layer
from military_buildings import hsh, gable_roof, tile_pick, bush

W, H, D = 15, 14, 13        # v193: siege_workshop() drops 1 layer (y=4) so the Building is 13 high (1 lower to block less view)
LOG = "minecraft:dark_oak_log"
PLANK = "minecraft:spruce_planks"
DPLANK = "minecraft:dark_oak_planks"
PLASTER = "minecraft:calcite"
X0, X1, Z0, Z1 = 2, 12, 4, 11          # body (outer walls)
BAY0, BAY1 = 5, 9                       # front big door (x)
POSTS_X = (2, 4, 7, 10, 12)
POSTS_Z = (4, 8, 11)


def base_course(x, y, z):
    k = hsh(x, y, z) % 5
    return "minecraft:cobblestone" if k == 0 else ("minecraft:mossy_stone_bricks" if k == 1 else "minecraft:stone_bricks")


def siege_workshop():
    g = Grid(W, H, D)
    # ---- floor: grass edge, packed dirt / gravel yard, paved path from the door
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
    # ---- floor
    for x in range(X0, X1 + 1):
        for z in range(Z0, Z1 + 1):
            g.set(x, -1, z, "minecraft:cobblestone")
            edge = x in (X0, X1) or z in (Z0, Z1)
            g.set(x, 0, z, DPLANK if edge else (PLANK if (x * 3 + z) % 4 else "minecraft:spruce_slab[type=double]"))
    # ---- walls: stone base (y1), dark timber frame + plaster (y2-4), top beam (y5)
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
    # front big door: empty y1-3, lintel beam + two corner braces
    for x in range(BAY0, BAY1 + 1):
        for y in (1, 2, 3, 4):
            g.set(x, y, Z0, "minecraft:air")
        g.set(x, 5, Z0, LOG + "[axis=x]")
    g.set(BAY0, 4, Z0, "minecraft:dark_oak_stairs[facing=east,half=top,shape=straight]")
    g.set(BAY1, 4, Z0, "minecraft:dark_oak_stairs[facing=west,half=top,shape=straight]")
    for y in (1, 2, 3, 4):                                        # two doors open against the posts
        g.set(4, y, Z0 - 1, "minecraft:spruce_trapdoor[facing=north,half=bottom,open=true]")
        g.set(10, y, Z0 - 1, "minecraft:spruce_trapdoor[facing=north,half=bottom,open=true]")
    for y in (1, 2, 3):                                           # back door
        g.set(7, y, Z1, "minecraft:air")
    g.set(7, 4, Z1, LOG + "[axis=x]")
    # ---- roof: ridge along z, overhang 1 front / sides; front and back gables
    gable_roof(g, "z", 6, 1, 13, 3, 12, tile_pick("spruce", "jungle", 2))
    for z in range(Z0, Z1 + 1):                                   # fill the gap under the roof on the long walls
        for x in (X0, X1):
            g.set(x, 6, z, DPLANK)
    for x in range(X0, X1 + 1):                                   # gables: planks + posts + small round window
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
    # ---- inside: cross beams + hanging lamps
    for z in (6, 9):
        for x in range(X0 + 1, X1):
            g.set(x, 5, z, LOG + "[axis=x]")
    for x, z in ((4, 6), (10, 6), (4, 9), (10, 9)):
        g.set(x, 4, z, "minecraft:lantern[hanging=true]")
    # Battering Ram being built (left): log, A frames, wheels, iron cap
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
    for z in (6, 9):                                              # wheels on both sides
        g.set(3, 0, z, DPLANK)
    for z in (5, 7, 8, 10):
        g.set(3, 1, z, "minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true]")
        g.set(5, 1, z, "minecraft:dark_oak_trapdoor[facing=west,half=bottom,open=true]")
    # Mangonel being raised (right): base, two posts, axle, arm, bucket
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
    g.set(9, 2, 6, "minecraft:cobblestone")                       # boulder waiting to load
    # workbench behind + tool rack
    g.set(5, 1, Z1 - 1, "minecraft:crafting_table"); g.set(6, 1, Z1 - 1, "minecraft:grindstone[face=floor,facing=north]")
    g.set(8, 1, Z1 - 1, "minecraft:anvil[facing=east]"); g.set(9, 1, Z1 - 1, "minecraft:chest[facing=north]")
    g.set(7, 1, 10, "minecraft:barrel[facing=up]")
    # ---- team colour flags + lamps on front posts
    g.set(3, 3, Z0 - 1, "minecraft:blue_wall_banner[facing=north]")
    g.set(11, 3, Z0 - 1, "minecraft:blue_wall_banner[facing=north]")
    # ---- door step
    for x in range(BAY0, BAY1 + 1):
        g.set(x, 0, Z0 - 1, "minecraft:stone_brick_slab[type=bottom]")
    # ---- wooden crane in the front left yard, lifting a log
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
    # ---- yard: standing wheel, woodpile, barrels, stacked planks, fence, lamp
    for z in (7, 8, 9):                                           # woodpile left of the building
        g.set(0, 0, z, "minecraft:stripped_oak_log[axis=z]"); g.set(1, 0, z, "minecraft:stripped_oak_log[axis=z]")
    for z in (8, 9):
        g.set(0, 1, z, "minecraft:stripped_oak_log[axis=z]")
    for z in (5, 6):                                              # wheel leaning on the left wall
        g.set(1, 0, z, "minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true]")
        g.set(1, 1, z, "minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true]")
    for z in (5, 6, 7):                                           # stacked planks + barrels right of the building
        g.set(13, 0, z, PLANK); g.set(14, 0, z, PLANK)
    g.set(13, 1, 6, PLANK); g.set(14, 1, 6, PLANK)
    g.set(13, 0, 9, "minecraft:barrel[facing=up]"); g.set(14, 0, 9, "minecraft:barrel[facing=up]"); g.set(14, 0, 10, "minecraft:barrel[facing=up]")
    g.set(13, 1, 9, "minecraft:barrel[facing=up]")
    for x in (12, 13, 14):                                        # front right yard fence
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
    g = drop_layer(g, 4)                                          # v193: 1 block lower (wall layer y=4 removed); beam y=5 -> 4, roof follows
    for x, z in ((4, 6), (10, 6), (4, 9), (10, 9)):               # lamps hanging under the beam (beam now y=4, lamp y=3)
        g.set(x, 3, z, "minecraft:lantern[hanging=true]")
    return g
