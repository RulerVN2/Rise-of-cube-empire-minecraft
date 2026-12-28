#!/usr/bin/env python3
"""The Horde soldier resources (slice 2): skins, summon cards, eggs, weapons, lang, recipes. Run: python3 tools/gen_horde_units.py"""
import json, os, shutil, sys
HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import gen_units as G
from PIL import Image

SRC = os.path.join(HERE, "art_horde", "Horde_Units")
A, R = G.ASSETS, G.RECIPES
# id, EN, VI, weapon id, egg colours, weapon EN, weapon VI, weapon recipe
UNITS = [
    ("skeleton_archer", "Skeleton Archer", "Xạ Thủ Xương", "skeleton_bow", 0xC9C5B0, "Skeleton Bow", "Cung Xương",
     ["minecraft:bone", "minecraft:string", "minecraft:bone"]),
    ("husk", "Husk", "Xác Khô", "husk_blade", 0xB89B5E, "Husk Blade", "Lưỡi Xác Khô",
     ["minecraft:bone", "minecraft:iron_ingot", "minecraft:rotten_flesh"]),
    ("zombie_brute", "Zombie Brute", "Xác Sống Hộ Pháp", "brute_club", 0x4F6B3A, "Brute Club", "Chùy Hộ Pháp",
     ["minecraft:bone_block", "minecraft:iron_ingot", "minecraft:rotten_flesh"]),
    ("witch", "Witch", "Phù Thủy", "witch_flask", 0x6A3D8C, "Witch Flask", "Bình Phù Thủy",
     ["minecraft:glass_bottle", "minecraft:gunpowder", "minecraft:spider_eye"]),
    ("slime", "Slime", "Slime", None, 0x6DBE5A, "", "", ["minecraft:slime_ball"]),
    ("slime_small", "Small Slime", "Slime Nhỏ", None, 0x8FD47A, "", "", ["minecraft:slime_ball"]),
    ("spider", "Spider", "Nhện", None, 0x3A2E2A, "", "", ["minecraft:string"]),
    ("cave_spider", "Cave Spider", "Nhện Hang", None, 0x1F5A5C, "", "", ["minecraft:spider_eye"]),
    ("creeper", "Creeper", "Creeper", None, 0x4CA03A, "", "", ["minecraft:gunpowder"]),
]


def main():
    en = json.load(open(os.path.join(A, "lang", "en_us.json"), encoding="utf-8"))
    vp = os.path.join(HERE, "lang_vi", "vi_vn.json")
    vi = json.load(open(vp, encoding="utf-8"))
    tpl = json.load(open(os.path.join(A, "models", "item", "militia_mace.json")))
    for (i, e, v, w, col, we, wv, rec) in UNITS:
        if w is None:                                                     # beasts: skins in art/, no weapon
            src = "slime" if i == "slime_small" else i
            shutil.copy(os.path.join(SRC, f"{src}_skin.png"), os.path.join(A, "textures", "entity", "unit", "art", f"{i}_skin.png"))
            shutil.copy(os.path.join(SRC, f"{src}_skin.png"), os.path.join(A, "textures", "entity", "unit", f"{i}.png"))
            G.make_card(os.path.join(A, "textures", "item", f"{i}_summon_card.png"), col)
            G.wj(os.path.join(A, "models", "item", f"{i}_summon_card.json"), {"parent": "minecraft:item/generated", "textures": {"layer0": f"aoe2:item/{i}_summon_card"}})
            G.wj(os.path.join(A, "models", "item", f"{i}_spawn_egg.json"), {"parent": "minecraft:item/template_spawn_egg"})
            G.wj(os.path.join(R, f"{i}_summon_card.json"), {"type": "minecraft:crafting_shapeless", "category": "misc",
                 "ingredients": [{"item": "minecraft:paper"}, {"item": rec[0]}, {"item": "minecraft:gold_nugget"}], "result": {"item": f"aoe2:{i}_summon_card", "count": 2}})
            for L, n in ((en, e), (vi, v)):
                L[f"entity.aoe2.{i}"] = n
                L[f"item.aoe2.{i}_spawn_egg"] = f"{n} Spawn Egg" if L is en else f"Trứng {n}"
                L[f"item.aoe2.{i}_summon_card"] = f"{n} Summon Card" if L is en else f"Thẻ Triệu Hồi {n}"
            continue
        shutil.copy(os.path.join(SRC, f"{i}_skin.png"), os.path.join(A, "textures", "entity", "unit", f"{i}.png"))
        shutil.copy(os.path.join(SRC, "flask_blast.png" if w == "witch_flask" else f"{i}_weapon.png"), os.path.join(A, "textures", "item", f"{w}.png"))
        if w == "skeleton_bow":
            G.wj(os.path.join(A, "models", "item", f"{w}.json"), {"parent": "minecraft:item/bow", "textures": {"layer0": f"aoe2:item/{w}"}})
        else:
            m = dict(tpl); m["textures"] = {"layer0": f"aoe2:item/{w}"}
            G.wj(os.path.join(A, "models", "item", f"{w}.json"), m)
        G.make_card(os.path.join(A, "textures", "item", f"{i}_summon_card.png"), col)
        G.wj(os.path.join(A, "models", "item", f"{i}_summon_card.json"),
             {"parent": "minecraft:item/generated", "textures": {"layer0": f"aoe2:item/{i}_summon_card"}})
        G.wj(os.path.join(A, "models", "item", f"{i}_spawn_egg.json"), {"parent": "minecraft:item/template_spawn_egg"})
        G.wj(os.path.join(R, f"{i}_summon_card.json"), {
            "type": "minecraft:crafting_shapeless", "category": "misc",
            "ingredients": [{"item": "minecraft:paper"}, {"item": f"aoe2:{w}"}, {"item": "minecraft:gold_nugget"}],
            "result": {"item": f"aoe2:{i}_summon_card", "count": 2}})
        G.wj(os.path.join(R, f"{w}.json"), {
            "type": "minecraft:crafting_shapeless", "category": "equipment",
            "ingredients": [{"item": x} for x in rec], "result": {"item": f"aoe2:{w}"}})
        for L, n, wn in ((en, e, we), (vi, v, wv)):
            L[f"entity.aoe2.{i}"] = n
            L[f"item.aoe2.{w}"] = wn
            L[f"item.aoe2.{i}_spawn_egg"] = f"{n} Spawn Egg" if L is en else f"Trứng {n}"
            L[f"item.aoe2.{i}_summon_card"] = f"{n} Summon Card" if L is en else f"Thẻ Triệu Hồi {n}"
    for art in ("witch", "zombie_worker", "necromancer_witch"):                     # blueprints use the Villager frame (Witch) / Zombie (Worker)
        shutil.copy(os.path.join(SRC, f"{art}_skin.png"), os.path.join(A, "textures", "entity", "unit", "art", f"{art}_skin.png"))
    G.wj(os.path.join(A, "lang", "en_us.json"), en)
    G.wj(vp, vi)


main()
