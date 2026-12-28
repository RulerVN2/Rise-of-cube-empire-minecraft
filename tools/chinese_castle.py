"""Chinese Castle 19x28x19 (x, y, z), front z=0, core (training stand) at (9,0,9) mid great hall.
Stone walls with sloped base + crenels, 4 curved roof corner pavilions, red gatehouse with lanterns, 5 storey pagoda hall with red pillars and grey tiles, gold top + team flags, paved yard with a well."""
import json, os, sys
from bgrid import Grid, stairs
from asian_buildings import PILLAR, BEAM, PLASTER, STONE, ROOF, TEAM, hip, wall_rect, tiles, dummy

W, H, D = 19, 28, 19
SB = "minecraft:stone_bricks"
SLAB = "minecraft:stone_brick_slab[type=bottom]"
PANE_X = "minecraft:white_stained_glass_pane[north=true,south=true]"
PANE_Z = "minecraft:white_stained_glass_pane[east=true,west=true]"
LANT_H = "minecraft:lantern[hanging=true]"
WALL = set()
for a in (2, 3, 15, 16):
    for b in range(2, 17):
        WALL.add((a, b)); WALL.add((b, a))


RSLAB = "minecraft:deepslate_tile_slab[type=bottom]"


def eave(g, x0, x1, z0, z1, y, lant=True):
    """Hip roof + outer eaves of slabs, four corners lifted 2 steps (curved roof), lanterns hung at corners."""
    hip(g, x0, x1, z0, z1, y, "deepslate_tile", horn=True)
    a, b, c, d = x0 - 1, x1 + 1, z0 - 1, z1 + 1
    for x in range(a, b + 1):
        for z in range(c, d + 1):
            if x in (a, b) or z in (c, d):
                corner = x in (a, b) and z in (c, d)
                near = (x in (a, b) and (z in (c + 1, d - 1))) or (z in (c, d) and (x in (a + 1, b - 1)))
                g.set(x, y + (1 if corner else 0), z, RSLAB)
                if corner:
                    g.set(x, y, z, RSLAB)
                    if lant:
                        g.set(x, y - 1, z, LANT_H)
                elif near:
                    g.set(x, y, z, RSLAB)


def beam_top(g, x0, x1, z0, z1, y):
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            if (x in (x0, x1) or z in (z0, z1)) and g.b.get((x, y, z)) == PLASTER:
                g.set(x, y, z, BEAM)


def castle():
    g = Grid(W, H, D)
    # floor: paved yard, dirt/gravel outside walls, smooth main path
    for x in range(W):
        for z in range(D):
            inside = 2 <= x <= 16 and 2 <= z <= 16
            k = (x * 3 + z * 5) % 7
            g.set(x, -1, z, SB if inside else ("minecraft:coarse_dirt" if k < 3 else ("minecraft:dirt_path" if k < 6 else "minecraft:gravel")))
    for x in (8, 9, 10):
        for z in range(0, 6):
            g.set(x, -1, z, "minecraft:smooth_stone")
    # 2 thick walls, y0..4, walkway y5 + outer crenels
    for (x, z) in WALL:
        g.fill(x, 0, z, x, 4, z, SB)
        outer = x in (2, 16) or z in (2, 16)
        if outer:
            if (x + z) % 2 == 0:
                g.set(x, 5, z, SB)
        else:
            g.set(x, 5, z, SLAB)
    # sloped base
    for z in range(2, 17):
        g.set(1, 0, z, stairs("stone_brick_stairs", "west")); g.set(17, 0, z, stairs("stone_brick_stairs", "east"))
    for x in range(2, 17):
        g.set(x, 0, 17, stairs("stone_brick_stairs", "south"))
        if not 7 <= x <= 11:
            g.set(x, 0, 1, stairs("stone_brick_stairs", "north"))
    # ---- gatehouse: x7..11, z1..4, passage x8..10
    g.fill(7, 0, 1, 11, 4, 4, SB)
    for x in (8, 9, 10):
        for y in range(0, 4):
            for z in range(0, 5):
                g.b.pop((x, y, z), None)
    for x in (8, 9, 10):
        for z in range(0, 5):
            g.set(x, -1, z, "minecraft:smooth_stone")
    for z in (1, 4):                                  # gate arch
        g.set(8, 3, z, stairs("stone_brick_stairs", "east", "top")); g.set(10, 3, z, stairs("stone_brick_stairs", "west", "top"))
        g.set(9, 3, z, SB)
    wall_rect(g, 7, 11, 1, 4, 5, 7, (9,))
    for z in (1, 4):
        g.set(8, 6, z, PANE_X); g.set(10, 6, z, PANE_X)
    g.set(9, 6, 1, TEAM)
    hip(g, 6, 12, 0, 5, 8, "deepslate_tile", horn=True)
    hip(g, 7, 11, 1, 4, 10, "deepslate_tile", horn=True)
    for (x, z) in ((6, 0), (12, 0), (6, 5), (12, 5)):
        g.set(x, 7, z, LANT_H)
    # ---- 4 corner pavilions: two front ones tall, two back ones low
    for (cx, cz) in ((3, 3), (15, 3), (3, 15), (15, 15)):
        low = cz > 10
        g.fill(cx - 1, 0, cz - 1, cx + 1, 5, cz + 1, SB)
        top = 7 if low else 9
        for (dx, dz) in ((-1, -1), (1, -1), (-1, 1), (1, 1)):
            g.fill(cx + dx, 6, cz + dz, cx + dx, top, cz + dz, PILLAR)
        for dx in (-1, 0, 1):
            for dz in (-1, 0, 1):
                if (dx or dz) and (dx == 0 or dz == 0):
                    g.set(cx + dx, top, cz + dz, BEAM)
        eave(g, cx - 2, cx + 2, cz - 2, cz + 2, top + 1, lant=False)
        g.set(cx, top, cz, LANT_H)
        if low:
            g.set(cx, top + 2, cz, "minecraft:gold_block")
        else:
            hip(g, cx - 1, cx + 1, cz - 1, cz + 1, top + 2, "deepslate_tile")
            g.set(cx, top + 3, cz, "minecraft:gold_block")
    # ---- 5 storey pagoda hall (body 4-5 blocks high, exposed red pillars + white walls)
    for x in range(7, 12):
        for z in range(7, 12):
            g.set(x, -1, z, "minecraft:polished_andesite")
    wall_rect(g, 6, 12, 6, 12, 0, 2, (9,), door=(8, 10))
    wall_rect(g, 6, 12, 6, 12, 3, 4, (9,))
    for x in (6, 12):
        g.fill(x, 0, 9, x, 4, 9, PILLAR)
        for z in (7, 8, 10, 11):
            g.set(x, 1, z, PANE_X); g.set(x, 2, z, PANE_X)
    for x in (7, 11):
        g.set(x, 2, 12, PANE_Z); g.set(x, 1, 12, PANE_Z)
        for y in (1, 2, 3):
            g.set(x, y, 6, TEAM)
    for (x, z) in ((7, 7), (11, 7), (7, 11), (11, 11)):
        g.set(x, 4, z, LANT_H)
    beam_top(g, 6, 12, 6, 12, 4)
    eave(g, 5, 13, 5, 13, 5)
    # storey 2: y6..9
    wall_rect(g, 7, 11, 7, 11, 6, 9, (9,))
    for y in (7, 8):
        for x in (7, 11):
            for z in (8, 10):
                g.set(x, y, z, PANE_X)
        for z in (7, 11):
            for x in (8, 10):
                g.set(x, y, z, PANE_Z)
        g.set(9, y, 7, PANE_Z); g.set(9, y, 11, PANE_Z)
    beam_top(g, 7, 11, 7, 11, 9)
    eave(g, 6, 12, 6, 12, 10)
    # storey 3: y11..14
    wall_rect(g, 8, 10, 8, 10, 11, 14, ())
    for y in (12, 13):
        g.set(9, y, 8, PANE_Z); g.set(9, y, 10, PANE_Z); g.set(8, y, 9, PANE_X); g.set(10, y, 9, PANE_X)
    beam_top(g, 8, 10, 8, 10, 14)
    eave(g, 7, 11, 7, 11, 15)
    # storey 4: pillars y16..18
    g.fill(9, 16, 9, 9, 18, 9, PILLAR)
    eave(g, 8, 10, 8, 10, 19)
    # storey 5: small tower + spire
    g.fill(9, 20, 9, 9, 21, 9, PILLAR)
    g.set(9, 22, 9, tiles("deepslate_tile"))
    for (dx, dz, f) in ((-1, 0, "east"), (1, 0, "west"), (0, -1, "south"), (0, 1, "north")):
        g.set(9 + dx, 22, 9 + dz, stairs("deepslate_tile_stairs", f))
    g.fill(9, 23, 9, 9, 24, 9, "minecraft:mangrove_fence")
    g.set(10, 23, 9, TEAM); g.set(10, 24, 9, TEAM)
    g.set(9, 25, 9, "minecraft:gold_block")
    g.set(9, 26, 9, "minecraft:lightning_rod[facing=up]")
    # ---- wall details: buttresses, slits, railing, flags
    for z in (6, 12):
        for y in range(0, 5):
            g.set(1, y, z, SB); g.set(17, y, z, SB)
    for x in (6, 12):
        for y in range(0, 5):
            g.set(x, y, 17, SB)
    for z in (5, 9, 13):
        g.set(2, 3, z, "minecraft:iron_bars"); g.set(16, 3, z, "minecraft:iron_bars")
    for x in (5, 9, 13):
        g.set(x, 3, 16, "minecraft:iron_bars")
    for z in range(5, 14):
        g.set(3, 6, z, "minecraft:mangrove_fence[north=true,south=true]"); g.set(15, 6, z, "minecraft:mangrove_fence[north=true,south=true]")
    for x in range(5, 14):
        g.set(x, 6, 15, "minecraft:mangrove_fence[east=true,west=true]")
    for (x, z) in ((4, 5), (4, 13)):
        pass
    for z in (6, 12):
        g.set(1, 5, z, TEAM); g.set(17, 5, z, TEAM)
    # stone plinth around the hall + steps before the door
    for x in range(5, 14):
        for z in range(5, 14):
            if x in (5, 13) or z in (5, 13):
                g.set(x, 0, z, SLAB)
    for x in (8, 9, 10):
        g.set(x, 0, 5, stairs("stone_brick_stairs", "north"))
    # ---- yard: well, training posts, stone lanterns, plants
    g.set(4, 0, 9, "minecraft:water_cauldron[level=3]")
    for (x, z) in ((4, 8), (4, 10), (5, 9)):
        g.set(x, 0, z, "minecraft:cobblestone_wall")
    dummy(g, 14, 8); dummy(g, 14, 10)
    for (x, z) in ((8, 5), (10, 5)):
        g.set(x, 0, z, "minecraft:cobblestone_wall"); g.set(x, 1, z, "minecraft:lantern[hanging=false]")
    for (x, z) in ((5, 13), (13, 13), (5, 5), (13, 5)):
        if (x, 0, z) not in g.b:
            g.set(x, 0, z, "minecraft:flowering_azalea")
    for (x, z) in ((6, 0), (12, 0)):
        g.fill(x, 0, z, x, 2, z, "minecraft:mangrove_fence") if (x, 0, z) not in g.b else None
    return g


def write(data_dir):
    g = castle()
    palette = sorted(set(g.b.values()))
    idx = {p: i for i, p in enumerate(palette)}
    blocks = [[x, y, z, idx[v]] for (x, y, z), v in sorted(g.b.items(), key=lambda kv: (kv[0][1], kv[0][0], kv[0][2]))]
    for name in ("castle_chinese.json", "castle_asia.json"):      # temporarily shared by all Asian civs (Japanese / Mongols have no own castle yet)
        with open(os.path.join(data_dir, "buildings", name), "w", encoding="utf-8") as f:
            json.dump({"size": [g.w, g.h, g.d], "palette": palette, "blocks": blocks}, f); f.write("\n")
    return g


if __name__ == "__main__":
    g = write(sys.argv[1])
    print(len(g.b), "blocks", (9, 0, 9) in g.b)
