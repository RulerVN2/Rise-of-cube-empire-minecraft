#!/usr/bin/env python3
"""v358: Heavy Mounted Crossbowman has its own crossbow (heavy_mounted_crossbowman_crossbow), not shared with Mounted Crossbowman.
Sinh model (sao tu Mounted, doi ten), texture goc (sao tu Mounted, bi ghi de boi tools/art_override), lang va cong thuc. Chay truoc apply_overrides."""
import json, os, shutil
HERE = os.path.dirname(os.path.abspath(__file__))
RES = os.path.join(HERE, "..", "src", "main", "resources")
A = os.path.join(RES, "assets", "aoe2")
SRC, DST = "mounted_crossbowman_crossbow", "heavy_mounted_crossbowman_crossbow"
SUF = ["", "_pulling_0", "_pulling_1", "_pulling_2", "_arrow", "_firework"]
for s in SUF:
    with open(os.path.join(A, "models", "item", SRC + s + ".json"), encoding="utf-8") as f:
        txt = f.read().replace(SRC, DST)
    with open(os.path.join(A, "models", "item", DST + s + ".json"), "w", encoding="utf-8") as f:
        f.write(txt)
    shutil.copyfile(os.path.join(A, "textures", "item", SRC + s + ".png"), os.path.join(A, "textures", "item", DST + s + ".png"))
def lang(path, name):
    if not os.path.exists(path):
        return
    with open(path, encoding="utf-8") as f:
        d = json.load(f)
    d["item.aoe2." + DST] = name
    with open(path, "w", encoding="utf-8") as f:
        json.dump(d, f, ensure_ascii=False, indent=2)
        f.write("\n")
lang(os.path.join(A, "lang", "en_us.json"), "Heavy Cranequin Crossbow")
lang(os.path.join(A, "lang", "vi_vn.json"), "Nỏ Cranequin Hạng Nặng")
lang(os.path.join(HERE, "lang_vi", "vi_vn.json"), "Nỏ Cranequin Hạng Nặng")
rec = {"type": "minecraft:crafting_shapeless", "category": "equipment",
       "ingredients": [{"item": "aoe2:" + SRC}, {"item": "minecraft:iron_ingot"}, {"item": "minecraft:iron_ingot"}, {"item": "minecraft:iron_ingot"}],
       "result": {"item": "aoe2:" + DST}}
with open(os.path.join(RES, "data", "aoe2", "recipes", DST + ".json"), "w", encoding="utf-8") as f:
    json.dump(rec, f, ensure_ascii=False, indent=2)
    f.write("\n")
