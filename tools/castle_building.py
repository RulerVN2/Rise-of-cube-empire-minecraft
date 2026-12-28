"""Castle from the AoE2 image (detailed v91): stone walls with sloped base, buttresses, crenels + arrow slits, wall walk with railing and stairs,
4 round corner towers with machicolation + flags, tall gatehouse with portcullis / wooden door / big flag / lantern, multi storey keep with windows, decorative stone band, team flags, small turret roof + sharp green spire with gold tip.
Courtyard: paving, roofed well, training posts, barrels, straw, weapon racks, lamp posts; outside: wooden bridge, bushes, flowers.
21x32x21 (x, y, z), front is -z. The core (training stand) at (10,0,10) mid keep."""
from bgrid import Grid, stairs
from military_buildings import hsh, dummy, bush

W, H, D = 21, 28, 21
C = 10                                  # centre
WALL_Y = 7                              # wall walk surface (y of the slab)
TOWER_Y = 11                            # top of the corner tower shaft
KEEP_Y = 13                             # top of the keep shaft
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
    """Hollow round tower shaft, sloped base (outer stone stairs), decorative bands at band_ys, arrow slits at slit_ys."""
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
    # sloped base: stairs outside the tower foot
    ring = disc(cx, cz, r2 + 3.2) - cells
    for (x, z) in ring:
        if any((x + dx, z + dz) in edge for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1))):
            g.set(x, 0, z, stairs("stone_brick_stairs", face_to(cx, cz, x, z)))
    return cells, edge


def crown(g, cx, cz, r2_in, y, flag=True, blue_trim=True):
    """Projecting machicolation: a stone ring wider than the shaft on upside down stairs, then floor + alternating crenels."""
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
    # murder holes (machicolation) mid each face: iron bars just below the ledge
    for (x, z) in bedge:
        if (x == cx or z == cz) and (x, z) not in inner:
            g.set(x, y - 1, z, "minecraft:iron_bars")
    return big, bedge


def pennant(g, x, y, z, length=3, h=2, dirx=1):
    """Wooden flagpole + blue pennant (blue_* changes with team colour)."""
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
    # ============================================================ floor
    for x in range(W):
        for z in range(D):
            k = hsh(x, z) % 9
            inside = 1 <= x <= 19 and 1 <= z <= 19
            if not inside:
                g.set(x, -1, z, "minecraft:coarse_dirt" if k < 2 else "minecraft:grass_block")
            else:
                g.set(x, -1, z, "minecraft:cobblestone")
    # alternating paved courtyard, main path from the gate to the keep door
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

    # ============================================================ 4 corner towers
    tcells = set()
    for (cx, cz) in CORNERS:
        cells, edge = shaft(g, cx, cz, 6.6, TOWER_Y, slit_ys=(4, 8), band_ys=(6,))
        crown(g, cx, cz, 6.6, TOWER_Y + 1)
        tcells |= cells
        pennant(g, cx, TOWER_Y + 2, cz, dirx=1 if cx < C else -1)
    # door from yard into the tower (facing the centre)
    for (cx, cz) in CORNERS:
        dx = 1 if cx < C else -1
        dz = 1 if cz < C else -1
        for y in (1, 2):
            g.set(cx + dx * 2, y, cz, "minecraft:air")
        g.set(cx + dx * 2, 3, cz, SB)

    # ============================================================ curtain walls (2 thick) + wall walk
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
                g.set(x, WALL_Y + 1, z, SB if (x + z) % 2 == 0 else SLAB)       # crenels
            else:
                g.set(x, WALL_Y, z, SLAB)                                       # walkway floor
                g.set(x, WALL_Y + 1, z, "minecraft:cobblestone_wall") if (x + z) % 2 == 0 else None  # railing (low, inner side)
    # wall base slope: small steps + buttresses every 4 cells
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
    # arrow slits on the wall face
    for x in (8, 12):
        g.set(x, 3, 1, "minecraft:iron_bars"); g.set(x, 4, 1, "minecraft:iron_bars")
        g.set(x, 3, 19, "minecraft:iron_bars"); g.set(x, 4, 19, "minecraft:iron_bars")
    for z in (7, 10, 13):
        g.set(1, 3, z, "minecraft:iron_bars"); g.set(1, 4, z, "minecraft:iron_bars")
        g.set(19, 3, z, "minecraft:iron_bars"); g.set(19, 4, z, "minecraft:iron_bars")

    # ============================================================ front gatehouse: higher than the walls, arch, portcullis, wooden door, flags, lanterns
    for x in range(8, 13):
        for z in (1, 2):
            for y in range(WALL_Y, 11):
                g.set(x, y, z, "minecraft:chiseled_stone_bricks" if y == 9 and x in (8, 12) else blk(x, y, z))
            g.set(x, 11, z, SB if (x + z) % 2 else SLAB)
    for x in (8, 12):
        for y in range(WALL_Y, 11):
            g.set(x, y, 0, SB)                                           # projecting piers on both sides
        g.set(x, 11, 0, SB); g.set(x, 12, 0, SLAB)
    for x in range(9, 12):                                              # passage + arch
        for z in (1, 2):
            for y in range(0, 5):
                g.set(x, y, z, "minecraft:air")
            g.set(x, 5, z, SB if x == 10 else "minecraft:chiseled_stone_bricks")
    for z in (1, 2):
        g.set(9, 4, z, stairs("stone_brick_stairs", "east", "top"))
        g.set(11, 4, z, stairs("stone_brick_stairs", "west", "top"))
        g.set(10, 4, z, "minecraft:air")
    for y in (3, 4):                                                    # portcullis half raised
        for x in range(9, 12):
            g.set(x, y, 1, "minecraft:iron_bars")
    g.set(10, 4, 1, "minecraft:lantern[hanging=true]") if (10, 4, 1) not in g.b else None
    # big flag + small flags on the gatehouse
    g.set(9, 8, 0, "minecraft:blue_wall_banner[facing=north]")
    g.set(11, 8, 0, "minecraft:blue_wall_banner[facing=north]")
    g.set(10, 8, 0, "minecraft:blue_wall_banner[facing=north]")
    pennant(g, 10, 12, 1, dirx=1)
    # wooden bridge + railing + lamp posts in front
    for x in range(9, 12):
        g.set(x, 0, 0, "minecraft:dark_oak_planks")

    # ============================================================ stairs up to the wall walk (left / right)
    for i in range(0, 7):
        z = 14 - i
        for (x, f) in ((3, "north"), (17, "north")):
            g.set(x, i, z, stairs("stone_brick_stairs", f))
            for y in range(0, i):
                g.set(x, y, z, SB)
    g.set(3, WALL_Y, 7, SLAB); g.set(17, WALL_Y, 7, SLAB)

    # ============================================================ keep
    cells, edge = shaft(g, C, C, 18.2, KEEP_Y, slit_ys=(), band_ys=(5, 10))
    # windows: two storeys, glass + iron bars, on diagonals and sides
    for (x, z) in edge:
        dx, dz = x - C, z - C
        if (abs(dx) == abs(dz) or dx == 0 or dz == 0) and (x, z) != (C, C - 4):
            for y in (7, 8):
                g.set(x, y, z, "minecraft:glass_pane[%s]" % ("east=true,west=true" if abs(dz) > abs(dx) else "north=true,south=true"))
        if abs(dx) == 4 and abs(dz) == 1 or abs(dz) == 4 and abs(dx) == 1:
            g.set(x, 12, z, "minecraft:iron_bars")
            g.set(x, 13, z, "minecraft:iron_bars")
    # main door: two storey arch, facing -z
    for x in (9, 10, 11):
        for y in (1, 2, 3):
            g.set(x, y, 6, "minecraft:air")
        g.set(x, 4, 6, "minecraft:chiseled_stone_bricks" if x != 10 else SB)
    g.set(9, 3, 6, stairs("stone_brick_stairs", "east", "top")); g.set(11, 3, 6, stairs("stone_brick_stairs", "west", "top"))
    for (x, z) in cells - edge:                                         # wooden floor, blue carpet from door to core
        g.set(x, 0, z, "minecraft:dark_oak_planks" if (x + z) % 2 else "minecraft:spruce_planks")
    # keep: machicolation + crenels
    crown(g, C, C, 18.2, KEEP_Y + 1, flag=False)
    # rooftop turret (drum) with windows + flags on four sides, then a sharp green spire with gold tip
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
    for y in range(KEEP_Y + 12, KEEP_Y + 14):                          # v193: flagpole 1 block shorter
        g.set(C, y, C, "minecraft:oak_fence")
    g.set(C, KEEP_Y + 14, C, "minecraft:gold_block")
    g.set(C + 1, KEEP_Y + 13, C, "minecraft:blue_wool"); g.set(C + 2, KEEP_Y + 13, C, "minecraft:blue_wool"); g.set(C + 1, KEEP_Y + 12, C, "minecraft:blue_wool")
    # blue flags hung on the keep: both sides of the main door, sides + back
    for (x, z, f) in ((8, 5, "north"), (12, 5, "north"), (5, C, "west"), (15, C, "east"), (C, 15, "south")):
        for y in (8, 9, 10):
            if y == 8:
                g.set(x, y, z, f"minecraft:blue_wall_banner[facing={f}]") if (x, y, z) not in g.b else None
    for (x, z, f) in ((C - 1, 5, "north"), (C + 1, 5, "north")):
        g.set(x, 11, z, f"minecraft:blue_wall_banner[facing={f}]") if (x, 11, z) not in g.b else None
    # flags hung inside the yard on curtain walls + corner towers
    for x in (7, 13):
        g.set(x, 4, 3, "minecraft:blue_wall_banner[facing=south]") if (x, 4, 3) not in g.b else None
        g.set(x, 4, 17, "minecraft:blue_wall_banner[facing=north]") if (x, 4, 17) not in g.b else None
    for z in (8, 12):
        g.set(3, 4, z, "minecraft:blue_wall_banner[facing=east]") if (3, 4, z) not in g.b else None
        g.set(17, 4, z, "minecraft:blue_wall_banner[facing=west]") if (17, 4, z) not in g.b else None

    # ============================================================ yard decoration
    # roofed well (left)
    g.set(4, 0, 10, "minecraft:water_cauldron[level=3]")
    for (x, z) in ((3, 10), (5, 10), (4, 9), (4, 11)):
        g.set(x, 0, z, "minecraft:cobblestone_wall")
    for x in (3, 5):
        g.set(x, 1, 10, "minecraft:oak_fence"); g.set(x, 2, 10, "minecraft:oak_fence")
    for x in (3, 4, 5):
        g.set(x, 3, 10, "minecraft:spruce_slab[type=bottom]")
    # training area (right): posts, weapon racks
    dummy(g, 16, 8); dummy(g, 16, 12)
    for z in (9, 10, 11):
        g.set(17, 0, z, "minecraft:oak_fence"); g.set(17, 1, z, "minecraft:oak_fence")
    # barrels, straw, woodpile
    for (x, z) in ((4, 5), (5, 5), (4, 15), (16, 15), (17, 15)):
        g.set(x, 0, z, "minecraft:barrel[facing=up]")
    g.set(4, 1, 5, "minecraft:barrel[facing=up]")
    for (x, z) in ((5, 15), (6, 15), (5, 16)):
        g.set(x, 0, z, "minecraft:hay_block")
    g.set(5, 1, 15, "minecraft:hay_block")
    # lamp posts along the main path
    for (x, z) in ((8, 4), (12, 4)):
        g.set(x, 0, z, "minecraft:cobblestone_wall"); g.set(x, 1, z, "minecraft:cobblestone_wall"); g.set(x, 2, z, "minecraft:lantern[hanging=false]")
    # both sides of the outer gate: lamp posts + bushes + flowers
    for x in (7, 13):
        g.set(x, 0, 0, "minecraft:cobblestone_wall") if (x, 0, 0) not in g.b else None
    for (x, z) in ((0, 0), (20, 0), (0, 20), (20, 20), (6, 0), (14, 0), (0, 6), (20, 6), (0, 14), (20, 14)):
        if (x, 0, z) not in g.b:
            bush(g, x, 0, z)
    for (x, z) in ((5, 0), (15, 0), (0, 5), (20, 5), (6, 20), (14, 20), (0, 15), (20, 15), (2, 0), (18, 0), (4, 20), (16, 20)):
        if (x, 0, z) not in g.b:
            g.set(x, 0, z, ("minecraft:poppy", "minecraft:dandelion", "minecraft:cornflower")[hsh(x, z) % 3])
    # lanterns in the keep entrance
    g.set(10, 3, 7, "minecraft:lantern[hanging=true]") if (10, 4, 7) in g.b else None
    return g


CUT = (8, 12)          # v131: shrink the 21x21 Castle to 19x19 by removing two x columns and two z rows (details intact, core still centred)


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
