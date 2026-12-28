#!/usr/bin/env python3
"""Human Barracks v547 (concept approved 30/11): timber frame barracks 9 x 11 x 8, no stone floor, grass yard.
Generates tools/art_human/blueprints/barrack.txt then data/aoe2/buildings/barracks_human.json (via gen_nomad_pack.blueprint_json).
Front at low z (yard z0..2), hall z3..10. Core cell (4,0,5) left empty."""
import json, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import gen_nomad_pack as g

W, H, D = 9, 8, 11
B = {}
def put(x, y, z, blk): B[(x, y, z)] = blk
AIR = "minecraft:air"
STONE, PLASTER, PLANKS = "minecraft:stone_bricks", "minecraft:smooth_sandstone", "minecraft:spruce_planks"
def log(axis): return f"minecraft:oak_log[axis={axis}]"
def bars(ns): return "minecraft:iron_bars[east=%s,north=%s,south=%s,west=%s,waterlogged=false]" % (("false", "true", "true", "false") if ns else ("true", "false", "false", "true"))
def fence(e=False, w=False): return "minecraft:oak_fence[east=%s,north=false,south=false,west=%s,waterlogged=false]" % (str(e).lower(), str(w).lower())
def stair(f, top=False): return f"minecraft:spruce_stairs[facing={f},half=bottom,shape=straight,waterlogged=false]"

# --- ground / floor layer (y=-1): grass yard, dirt path, plank floor in the hall
for x in range(W):
    for z in range(D):
        put(x, -1, z, PLANKS if z >= 4 and 0 < x < 8 and z < 10 else "minecraft:grass_block[snowy=false]")
for z in range(0, 4):
    put(4, -1, z, "minecraft:dirt_path")
put(4, -1, 3, "minecraft:dirt_path")

# --- hall z3..10 (wall frame), ridge axis along x
Z0, Z1 = 3, 10
door = (4, Z0)
for x in range(W):
    for z in range(Z0, Z1 + 1):
        if not (x in (0, 8) or z in (Z0, Z1)):
            continue
        corner = x in (0, 8) and z in (Z0, Z1)
        put(x, 0, z, STONE)
        for y in (1, 2):
            win = y == 2 and ((z in (Z0, Z1) and x in (2, 6)) or (x in (0, 8) and z in (5, 8)))
            if corner or (x == 4 and z == Z1):
                put(x, y, z, log("y"))
            elif win:
                put(x, y, z, bars(z not in (Z0, Z1)))
            else:
                put(x, y, z, PLASTER)
        put(x, 3, z, log("x" if z in (Z0, Z1) else "z"))
# wooden door on the front (storeys 0-1), plank lintel on storey 2
for y, half in ((0, "lower"), (1, "upper")):
    put(4, y, Z0, f"minecraft:spruce_door[facing=south,half={half},hinge=left,open=false,powered=false]")
put(4, 2, Z0, PLANKS)
# team colour panels beside the door (instead of hanging flags)
for x in (2, 6):
    for y in (1, 2):
        put(x, y, Z0, "minecraft:blue_wool")
# two slope spruce roof (front z3 -> low, peak at z6/z7)
roof = {3: 4, 4: 5, 5: 6, 6: 7, 7: 7, 8: 6, 9: 5, 10: 4}
for z, ry in roof.items():
    for x in range(W):
        put(x, ry, z, stair("south" if z <= 6 else "north"))
    for y in range(4, ry):
        for x in (0, 8):
            put(x, y, z, PLASTER)
# porch: 2 posts, slab roof
for x in (3, 5):
    for y in range(0, 3):
        put(x, y, 2, fence())
for x in range(3, 6):
    put(x, 3, 2, "minecraft:spruce_slab[type=top,waterlogged=false]")
# yard: fence + archery target on straw + barrel + team colour flagpole
for x in (1, 2, 3, 5, 6, 7):                      # x=4: entrance to the yard
    put(x, 0, 0, fence(e=x in (1, 2, 5, 6), w=x in (2, 3, 6, 7)))
for x in (2, 6):
    put(x, 0, 1, "minecraft:hay_block[axis=y]")
    put(x, 1, 1, "minecraft:target[power=0]")
put(8, 0, 1, "minecraft:barrel[facing=up,open=false]"); put(8, 0, 0, "minecraft:barrel[facing=up,open=false]")
put(8, 1, 1, "minecraft:barrel[facing=up,open=false]")
for y in range(0, 3):
    put(0, y, 2, fence())
put(1, 2, 2, "minecraft:blue_wool"); put(2, 2, 2, "minecraft:blue_wool")

# --- write the blueprint
chars = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ"
legend = {AIR: "."}
for blk in sorted(set(B.values())):
    legend[blk] = chars[len(legend) - 1]
assert (4, 0, 5) not in B
out = [f"SIZE: {W} x {H} x {D}"] + [f"{c} = {b}" for b, c in legend.items()]
for y in range(-1, H):
    out.append(f"LAYER y={y}")
    for z in range(D):
        out.append("".join(legend[B.get((x, y, z), AIR)] for x in range(W)))
out.append(f"CHECK: số block khác không khí = {len(B)}")
path = os.path.join(g.HERE, "art_human", "blueprints", "barrack.txt")
open(path, "w", encoding="utf-8").write("\n".join(out) + "\n")
j = g.blueprint_json(path)
with open(os.path.join(g.DATA, "barracks_human.json"), "w", encoding="utf-8") as f:
    json.dump(j, f); f.write("\n")
print("ok", j["size"], len(j["blocks"]))
