#!/usr/bin/env python3
"""Import The Horde building blueprints (tools/art_horde/blueprints/*.txt) -> data/aoe2/buildings/<id>_horde.json.
Buildings reuse the mod's old slots (same Building id) so blueprints smaller than the frame are PADDED with air so the core (width/2, 0, depth/2) matches.
New buildings (witch_hut, crypt, swamp_nest) also write the base <id>.json since no other faction can build them.
Use: python3 tools/gen_horde_pack.py"""
import json, os, sys
HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import gen_nomad_pack as gn

DATA = gn.DATA
ART = os.path.join(HERE, "art_horde", "blueprints")
# blueprint name -> mod Building id (faction name -> building slot)
BUILDING_ID = {"hollow_hall": "town_center", "bone_house": "house", "rot_depot": "lumber_camp", "brew_station": "mill",
               "bone_pit": "barracks", "spider_den": "stable", "blight_forge": "siege_workshop", "ritual_circle": "university",
               "graveyard": "blacksmith", "witch_hut": "witch_hut", "crypt": "crypt", "swamp_nest": "swamp_nest"}
NEW = {"witch_hut", "crypt", "swamp_nest"}


def padded(j, ref):
    w, h, d = j["size"]
    rw, rh, rd = ref
    assert w <= rw and d <= rd and h <= rh, (j["size"], ref)
    dx, dz = rw // 2 - w // 2, rd // 2 - d // 2
    blocks = [[x + dx, y, z + dz, i] for x, y, z, i in j["blocks"]]
    assert not any(b[0] == rw // 2 and b[1] == 0 and b[2] == rd // 2 for b in blocks), "ô lõi bị chặn sau khi đệm"
    return {"size": [rw, h, rd], "palette": j["palette"], "blocks": blocks}


def write_buildings():
    for name, bid in BUILDING_ID.items():
        j = gn.blueprint_json(os.path.join(ART, name + ".txt"))
        if bid in NEW:
            out = {bid + ".json": j}
        else:
            ref = json.load(open(os.path.join(DATA, bid + ".json"), encoding="utf-8"))["size"]
            out = {bid + "_horde.json": padded(j, ref)}
        for fn, obj in out.items():
            with open(os.path.join(DATA, fn), "w", encoding="utf-8") as f:
                json.dump(obj, f); f.write("\n")
            print("ok", name, "->", fn, obj["size"], len(obj["blocks"]))


if __name__ == "__main__":
    write_buildings()


# ---- resources for the 3 new buildings (core, icon, lang, recipe)
from PIL import Image
ASSETS = gn.ASSETS
NEW_INFO = {  # id: (name, core colour, recipe)
    "witch_hut": ("Witch Hut", (120, 70, 150), ["tag:minecraft:planks", "minecraft:cauldron", "minecraft:spider_eye"]),
    "crypt": ("Crypt", (110, 112, 104), ["minecraft:mossy_cobblestone", "minecraft:iron_bars", "minecraft:bone"]),
    "swamp_nest": ("Swamp Nest", (86, 150, 70), ["minecraft:slime_ball", "tag:minecraft:planks", "minecraft:lily_pad"]),
}


def iso_icon(name, size=64):
    """Isometric image (white background) -> size x size icon, transparent background, cropped tight."""
    im = Image.open(os.path.join(HERE, "art_horde", "iso", name + "_isometric.png")).convert("RGBA")
    px = im.load()
    for y in range(im.height):
        for x in range(im.width):
            r, g, b, a = px[x, y]
            if r > 244 and g > 244 and b > 244:
                px[x, y] = (0, 0, 0, 0)
    im = im.crop(im.getbbox())
    s = (size - 4) / max(im.width, im.height)
    im = im.resize((max(1, round(im.width * s)), max(1, round(im.height * s))), Image.NEAREST)
    out = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    out.alpha_composite(im, ((size - im.width) // 2, size - 2 - im.height if im.height < size - 4 else (size - im.height) // 2))
    return out


def tint(src, col):
    im = Image.open(src).convert("RGBA")
    px = im.load()
    for y in range(im.height):
        for x in range(im.width):
            r, g, b, a = px[x, y]
            l = (r + g + b) / 3 / 128.0
            px[x, y] = (min(255, int(col[0] * l)), min(255, int(col[1] * l)), min(255, int(col[2] * l)), a)
    return im


def wj(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        json.dump(obj, f, ensure_ascii=False, indent=2); f.write("\n")


def write_assets():
    tx = os.path.join(ASSETS, "textures")
    for bid, (name, col, recipe) in NEW_INFO.items():
        for face in ("top", "bottom", "side"):
            tint(os.path.join(tx, "block", f"stable_core_{face}.png"), col).save(os.path.join(tx, "block", f"{bid}_core_{face}.png"))
        wj(os.path.join(ASSETS, "blockstates", bid + "_core.json"), {"variants": {"": {"model": f"aoe2:block/{bid}_core"}}})
        wj(os.path.join(ASSETS, "models", "block", bid + "_core.json"), {"parent": "minecraft:block/cube_bottom_top", "textures": {
            "top": f"aoe2:block/{bid}_core_top", "bottom": f"aoe2:block/{bid}_core_bottom", "side": f"aoe2:block/{bid}_core_side"}})
        wj(os.path.join(ASSETS, "models", "item", bid + ".json"), {"parent": "minecraft:item/generated", "textures": {"layer0": f"aoe2:item/{bid}"}})
        ic = iso_icon(bid)
        for sub in ("item", "gui/building", "gui/bicon"):
            os.makedirs(os.path.join(tx, sub), exist_ok=True)
            ic.save(os.path.join(tx, sub, bid + ".png"))
        wj(os.path.join(DATA, "recipes", bid + ".json"), {"type": "minecraft:crafting_shapeless", "category": "misc",
            "ingredients": [({"tag": r[4:]} if r.startswith("tag:") else {"item": r}) for r in recipe], "result": {"item": "aoe2:" + bid}})
    lang_p = os.path.join(ASSETS, "lang", "en_us.json")
    lang = json.load(open(lang_p, encoding="utf-8"))
    for bid, (name, col, recipe) in NEW_INFO.items():
        lang[f"item.aoe2.{bid}"] = name
        lang[f"block.aoe2.{bid}_core"] = name + " Training Post"
        lang[f"gui.aoe2.train.title.{bid}_core"] = name + " - Train"
    wj(lang_p, lang)
    # building icons from the GPT images for all 12 (used when the Horde has own icons)
    out = os.path.join(tx, "gui", "horde", "building")
    os.makedirs(out, exist_ok=True)
    for name in BUILDING_ID:
        iso_icon(name).save(os.path.join(out, name + ".png"))


if __name__ == "__main__":
    write_assets()
