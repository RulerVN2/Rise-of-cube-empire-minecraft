#!/usr/bin/env python3
"""Resources for soldiers with faction specific ids (swordman, axeman, field_medic, evoker): fallback skin, card, egg, lang, recipe."""
import json, os, shutil, sys
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
import gen_units as G
A, R = G.ASSETS, G.RECIPES
ROWS = [  # id, EN, VI, colour, base skin, weapon
    ("swordman", "Swordman", "Kiếm Sĩ", 0x3D63B8, "man_at_arms", "man_at_arms_sword"),
    ("axeman", "Axeman", "Chiến Binh Rìu", 0xB8603D, "man_at_arms", "axe_raider_axe"),
    ("field_medic", "Field Medic", "Quân Y", 0xE0A030, "monk", "monk_staff"),
    ("iron_golem", "Iron Golem", "Người Sắt", 0xB9B9B0, "man_at_arms", ""),
    ("evoker", "Evoker", "Triệu Hồi Sư", 0x8A3DB8, "monk", "monk_staff"),
]
en = json.load(open(os.path.join(A, "lang", "en_us.json"), encoding="utf-8"))
vp = os.path.join(HERE, "lang_vi", "vi_vn.json"); vi = json.load(open(vp, encoding="utf-8"))
for (i, e, v, col, base, w) in ROWS:
    shutil.copy(os.path.join(A, "textures", "entity", "unit", base + ".png"), os.path.join(A, "textures", "entity", "unit", i + ".png"))
    G.make_card(os.path.join(A, "textures", "item", f"{i}_summon_card.png"), col)
    G.wj(os.path.join(A, "models", "item", f"{i}_summon_card.json"), {"parent": "minecraft:item/generated", "textures": {"layer0": f"aoe2:item/{i}_summon_card"}})
    G.wj(os.path.join(A, "models", "item", f"{i}_spawn_egg.json"), {"parent": "minecraft:item/template_spawn_egg"})
    G.wj(os.path.join(R, f"{i}_summon_card.json"), {"type": "minecraft:crafting_shapeless", "category": "misc",
         "ingredients": [{"item": "minecraft:paper"}, ({"item": f"aoe2:{w}"} if w else {"item": "minecraft:iron_block"}), {"item": "minecraft:gold_nugget"}], "result": {"item": f"aoe2:{i}_summon_card", "count": 2}})
    for L, n in ((en, e), (vi, v)):
        L[f"entity.aoe2.{i}"] = n
        L[f"item.aoe2.{i}_spawn_egg"] = f"{n} Spawn Egg" if L is en else f"Trứng {n}"
        L[f"item.aoe2.{i}_summon_card"] = f"{n} Summon Card" if L is en else f"Thẻ Triệu Hồi {n}"
# display names per design (each id now belongs to exactly one faction)
en["entity.aoe2.knight"] = "Cavalry"; vi["entity.aoe2.knight"] = "Kỵ Binh"
G.wj(os.path.join(A, "lang", "en_us.json"), en); G.wj(vp, vi)
