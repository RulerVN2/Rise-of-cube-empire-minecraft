#!/usr/bin/env python3
"""Convert a Blockbench free-format .bbmodel (plain cubes, no rotations) into a Minecraft item model + textures.

Used for the Rocket Soldier (hand_cannoneer) weapon: 'Rocket Luncher' by @wildgamer (CC BY), see CREDITS.md.
usage: import_bbmodel_item.py <in.bbmodel> <model_name> [scale] [cx cy cz target centre]
"""
import base64, json, sys, os
src, name = sys.argv[1], sys.argv[2]
scale = float(sys.argv[3]) if len(sys.argv) > 3 else 1.0
target = [float(v) for v in sys.argv[4:7]] if len(sys.argv) >= 7 else [12.0, 11.0, 8.0]
root = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src/main/resources/assets/aoe2")
bb = json.load(open(src))
texs = {}
for i, t in enumerate(bb["textures"]):
    data = base64.b64decode(t["source"].split(",", 1)[1])
    fn = f"{name}_{i}"
    open(os.path.join(root, "textures/item", fn + ".png"), "wb").write(data)
    texs[str(t["id"])] = (fn, t.get("uv_width", t["width"]) or t["width"], t.get("uv_height", t["height"]) or t["height"])
els = bb["elements"]
lo = [min(e["from"][a] for e in els) for a in range(3)]
hi = [max(e["to"][a] for e in els) for a in range(3)]
ctr = [(lo[a] + hi[a]) / 2 for a in range(3)]
def mv(p): return [round((p[a] - ctr[a]) * scale + target[a], 3) for a in range(3)]
out = []
for e in els:
    assert "rotation" not in e, "rotated cubes not supported"
    faces = {}
    for side, f in e["faces"].items():
        fn, uw, uh = texs[str(f["texture"])]
        u = f["uv"]
        faces[side] = {"uv": [u[0] * 16 / uw, u[1] * 16 / uh, u[2] * 16 / uw, u[3] * 16 / uh], "texture": "#t" + str(f["texture"])}
    out.append({"from": mv(e["from"]), "to": mv(e["to"]), "faces": faces})
disp = lambda r, t, s: {"rotation": r, "translation": t, "scale": [s] * 3}
model = {
    "credit": "Model 'Rocket Luncher' by @wildgamer (Blockbench Workshop, CC BY); converted + scaled for this mod, see CREDITS.md",
    "textures": {("t" + k): "aoe2:item/" + v[0] for k, v in texs.items()},
    "elements": out,
    "display": {
        "gui": disp([0, 0, 45], [-0.18, -2.65, 0], 0.5), "fixed": disp([0, 0, 45], [-0.18, -2.65, 0], 0.5),
        "ground": disp([0, 0, 0], [0, 2, 0], 0.35),
        "thirdperson_righthand": disp([0, 90, 0], [0, 0, 0], 0.55), "thirdperson_lefthand": disp([0, 90, 0], [0, 0, 0], 0.55),
        "firstperson_righthand": disp([0, 90, 0], [0, 0, 0], 0.495), "firstperson_lefthand": disp([0, 90, 0], [0, 0, 0], 0.495)}}
model["textures"]["particle"] = model["textures"]["t0"]
json.dump(model, open(os.path.join(root, "models/item", name + ".json"), "w"), indent=1)
print("elements", len(out), "textures", len(texs), "bounds", [mv(lo), mv(hi)])
