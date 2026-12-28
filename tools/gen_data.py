#!/usr/bin/env python3
"""
Generate item models, language file and crafting recipes from aoe2_sets.py.
Run:  python3 tools/gen_data.py
"""
import json
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
from aoe2_sets import SETS, PIECES, SHIELDS, SECOND_WEAPONS

RES = os.path.join(HERE, "..", "src", "main", "resources")
ASSETS = os.path.join(RES, "assets", "aoe2")
RECIPES = os.path.join(RES, "data", "aoe2", "recipes")


def write(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        json.dump(obj, f, ensure_ascii=False, indent=2)
        f.write("\n")


def ing(s):
    return {"tag": s[4:]} if s.startswith("tag:") else {"item": s}


# ------------------------------------------------------------------ models
def gen_models():
    for s in SETS:
        w = s["weapon"]
        d = os.path.join(ASSETS, "models", "item")
        if w["kind"] in ("bow", "bow_composite", "bow_heavy", "bow_long", "bow_long_elite", "bow_mangudai", "bow_mangudai_elite"):
            tex = lambda n: {"layer0": f"aoe2:item/{n}"}
            write(os.path.join(d, f"{w['id']}.json"), {
                "parent": "minecraft:item/bow", "display": BOW_DISPLAY,
                "textures": tex(w["id"]),
                "overrides": [
                    {"predicate": {"pulling": 1}, "model": f"aoe2:item/{w['id']}_pulling_0"},
                    {"predicate": {"pulling": 1, "pull": 0.65}, "model": f"aoe2:item/{w['id']}_pulling_1"},
                    {"predicate": {"pulling": 1, "pull": 0.9}, "model": f"aoe2:item/{w['id']}_pulling_2"},
                ]})
            for i in range(3):
                write(os.path.join(d, f"{w['id']}_pulling_{i}.json"), {
                    "parent": "minecraft:item/bow", "display": BOW_DISPLAY,
                    "textures": tex(f"{w['id']}_pulling_{i}")})
        elif w["kind"] in ("crossbow", "cranequin", "arbalest", "repeater", "repeater_elite"):
            write(os.path.join(d, f"{w['id']}.json"), {
                "parent": "minecraft:item/crossbow", "display": CROSSBOW_DISPLAY,
                "textures": {"layer0": f"aoe2:item/{w['id']}"},
                "overrides": [
                    {"predicate": {"pulling": 1}, "model": f"aoe2:item/{w['id']}_pulling_0"},
                    {"predicate": {"pulling": 1, "pull": 0.58}, "model": f"aoe2:item/{w['id']}_pulling_1"},
                    {"predicate": {"pulling": 1, "pull": 1.0}, "model": f"aoe2:item/{w['id']}_pulling_2"},
                    {"predicate": {"charged": 1}, "model": f"aoe2:item/{w['id']}_arrow"},
                    {"predicate": {"charged": 1, "firework": 1}, "model": f"aoe2:item/{w['id']}_firework"},
                ]})
            for st in ("pulling_0", "pulling_1", "pulling_2", "arrow", "firework"):
                write(os.path.join(d, f"{w['id']}_{st}.json"), {
                    "parent": "minecraft:item/crossbow", "display": CROSSBOW_DISPLAY,
                    "textures": {"layer0": f"aoe2:item/{w['id']}_{st}"}})
        elif w["kind"] == "smoke_pot":
            write(os.path.join(d, f"{w['id']}.json"), {
                "parent": "minecraft:item/generated", "display": POT_HAND,
                "textures": {"layer0": f"aoe2:item/{w['id']}"}})
        else:
            write(os.path.join(d, f"{w['id']}.json"), {
                "parent": "minecraft:item/handheld", "display": BIG_HAND,
                "textures": {"layer0": f"aoe2:item/{w['id']}"}})
        w2 = SECOND_WEAPONS.get(s["id"])
        if w2:
            write(os.path.join(d, f"{w2['id']}.json"), {
                "parent": "minecraft:item/handheld", "display": BIG_HAND,
                "textures": {"layer0": f"aoe2:item/{w2['id']}"}})
        sh = SHIELDS.get(s["id"])
        if sh:
            write(os.path.join(d, f"{sh['id']}.json"), {
                "parent": "minecraft:item/generated", "display": SHIELD_HAND,
                "textures": {"layer0": f"aoe2:item/{sh['id']}", "layer1": f"aoe2:item/{sh['id']}_overlay"}})
        for p in PIECES:
            name = f"{s['id']}_{p}"
            write(os.path.join(d, f"{name}.json"), {
                "parent": "minecraft:item/generated",
                "textures": {"layer0": f"aoe2:item/{name}",
                             "layer1": f"aoe2:item/{name}_overlay"}})


# Held weapons bigger than default handheld (vanilla scale 0.85/0.68).
def _hand(ry, rz, s3, s1):
    return {
        "thirdperson_righthand": {"rotation": [0, -90, 55], "translation": [0, 5, 1], "scale": [s3] * 3},
        "thirdperson_lefthand": {"rotation": [0, 90, -55], "translation": [0, 5, 1], "scale": [s3] * 3},
        "firstperson_righthand": {"rotation": [0, -90, 25], "translation": [1.13, 3.2, 1.13], "scale": [s1] * 3},
        "firstperson_lefthand": {"rotation": [0, 90, -25], "translation": [1.13, 3.2, 1.13], "scale": [s1] * 3},
    }
BIG_HAND = _hand(0, 0, 1.45, 1.05)
# Smoke bomb pot: a flat item held upright (not tilted like weapons), bigger than default
POT_HAND = {
    "thirdperson_righthand": {"rotation": [0, 0, 0], "translation": [0, 3, 1], "scale": [1.0] * 3},
    "thirdperson_lefthand": {"rotation": [0, 0, 0], "translation": [0, 3, 1], "scale": [1.0] * 3},
    "firstperson_righthand": {"rotation": [0, -90, 25], "translation": [1.13, 3.2, 1.13], "scale": [0.9] * 3},
    "firstperson_lefthand": {"rotation": [0, 90, -25], "translation": [1.13, 3.2, 1.13], "scale": [0.9] * 3},
}
def _scaled(base, k3, k1):
    out = {}
    for key, v in base.items():
        k = k3 if key.startswith("thirdperson") else k1
        out[key] = {"rotation": v["rotation"], "translation": v["translation"], "scale": [k, k, k]}
    return out
# Bows/crossbows bigger than vanilla (vanilla scale 0.9 / 0.68) for every ranged weapon.
BOW_DISPLAY = _scaled({
    "thirdperson_righthand": {"rotation": [-80, 260, -40], "translation": [-1, -2, 2.5]},
    "thirdperson_lefthand": {"rotation": [-80, -280, 40], "translation": [-1, -2, 2.5]},
    "firstperson_righthand": {"rotation": [0, -90, 25], "translation": [1.13, 3.2, 1.13]},
    "firstperson_lefthand": {"rotation": [0, 90, -25], "translation": [1.13, 3.2, 1.13]}}, 1.4, 1.2)
CROSSBOW_DISPLAY = _scaled({
    "thirdperson_righthand": {"rotation": [-90, 0, -60], "translation": [2, 0.1, -3]},
    "thirdperson_lefthand": {"rotation": [-90, 0, 30], "translation": [2, 0.1, -3]},
    "firstperson_righthand": {"rotation": [-90, 0, -55], "translation": [1.13, 3.2, 1.13]},
    "firstperson_lefthand": {"rotation": [-90, 0, 35], "translation": [1.13, 3.2, 1.13]}}, 1.35, 1.1)

# Player shields: face turned outward from the arm (soldiers use their own UnitHandLayer).
SHIELD_HAND = {
    "thirdperson_righthand": {"rotation": [0, 90, 0], "translation": [1, 3, 0], "scale": [1.0] * 3},
    "thirdperson_lefthand": {"rotation": [0, -90, 0], "translation": [-1, 3, 0], "scale": [1.0] * 3},
    "firstperson_righthand": {"rotation": [0, 90, 0], "translation": [-3, 2, 0], "scale": [1.0] * 3},
    "firstperson_lefthand": {"rotation": [0, -90, 0], "translation": [3, 2, 0], "scale": [1.0] * 3},
}


# ------------------------------------------------------------------ lang
def gen_lang():
    en = {"creativetab.aoe2.aoe2_tab": "Rise of Cubic Empire"}
    vi = {"creativetab.aoe2.aoe2_tab": "Rise of Cubic Empire"}
    for s in SETS:
        w = s["weapon"]
        en[f"item.aoe2.{w['id']}"] = w["en"]
        vi[f"item.aoe2.{w['id']}"] = w["vi"]
        w2 = SECOND_WEAPONS.get(s["id"])
        if w2:
            en[f"item.aoe2.{w2['id']}"] = w2["en"]
            vi[f"item.aoe2.{w2['id']}"] = w2["vi"]
        sh = SHIELDS.get(s["id"])
        if sh:
            en[f"item.aoe2.{sh['id']}"] = sh["en"]
            vi[f"item.aoe2.{sh['id']}"] = sh["vi"]
        for p in PIECES:
            en[f"item.aoe2.{s['id']}_{p}"] = s["names"][p][0]
            vi[f"item.aoe2.{s['id']}_{p}"] = s["names"][p][1]
    write(os.path.join(ASSETS, "lang", "en_us.json"), en)
    write(os.path.join(ASSETS, "lang", "vi_vn.json"), vi)


# ------------------------------------------------------------------ recipes
TEMPLATES = {
    "helmet": ["PPP", "P S"],
    "chestplate": ["P P", "PSP", "PPP"],
    "leggings": ["PPP", "P S", "P P"],
    "boots": ["P P", "S P"],
}


def shaped(pattern, key, result, count=1):
    r = {"item": result}
    if count > 1:
        r["count"] = count
    return {"type": "minecraft:crafting_shaped", "category": "equipment",
            "pattern": pattern, "key": {k: ing(v) for k, v in key.items()}, "result": r}


def shapeless(items, result, count=1):
    r = {"item": result}
    if count > 1:
        r["count"] = count
    return {"type": "minecraft:crafting_shapeless", "category": "equipment",
            "ingredients": [ing(i) for i in items], "result": r}


def gen_recipes():
    R = {}
    # ---- weapons
    R["militia_mace"] = shaped(["I", "C", "S"], {"I": "minecraft:iron_ingot", "C": "minecraft:cobblestone",
                                                  "S": "minecraft:stick"}, "aoe2:militia_mace")
    # Man-at-Arms is the upgrade of Militia (like the Feudal Age in game)
    R["man_at_arms_sword"] = shapeless(["aoe2:militia_mace", "minecraft:iron_ingot", "minecraft:iron_ingot"],
                                       "aoe2:man_at_arms_sword")
    # Castle Age: upgrade from the Feudal Age unit
    R["long_swordsman_sword"] = shapeless(["aoe2:man_at_arms_sword"] + ["minecraft:iron_ingot"] * 3,
                                          "aoe2:long_swordsman_sword")
    R["pikeman_pike"] = shapeless(["aoe2:spearman_spear", "minecraft:stick", "minecraft:stick",
                                   "minecraft:iron_ingot"], "aoe2:pikeman_pike")
    R["spearman_spear"] = shaped(["N", "S", "S"], {"N": "minecraft:iron_nugget", "S": "minecraft:stick"},
                                 "aoe2:spearman_spear")
    R["archer_bow"] = shapeless(["minecraft:bow", "minecraft:leather", "minecraft:string"], "aoe2:archer_bow")
    R["skirmisher_javelin"] = shaped(["F", "S"], {"F": "minecraft:flint", "S": "minecraft:stick"},
                                     "aoe2:skirmisher_javelin", 2)
    R["scout_cavalry_lance"] = shaped(["IL", "S ", "S "], {"I": "minecraft:iron_ingot", "L": "minecraft:leather",
                                                           "S": "minecraft:stick"}, "aoe2:scout_cavalry_lance")
    # Imperial Age - Barracks (upgrade from the Castle Age unit)
    R["two_handed_swordsman_sword"] = shapeless(["aoe2:long_swordsman_sword"] + ["minecraft:iron_ingot"] * 3,
                                                "aoe2:two_handed_swordsman_sword")
    R["champion_sword"] = shapeless(["aoe2:two_handed_swordsman_sword", "minecraft:iron_ingot",
                                     "minecraft:iron_ingot", "minecraft:gold_ingot"], "aoe2:champion_sword")
    R["halberdier_halberd"] = shapeless(["aoe2:pikeman_pike"] + ["minecraft:iron_ingot"] * 3,
                                        "aoe2:halberdier_halberd")
    # Castle Age - Archery Range
    R["pillager_crossbow"] = shapeless(["minecraft:crossbow", "minecraft:iron_ingot", "minecraft:leather"],
                                          "aoe2:pillager_crossbow")
    R["elite_skirmisher_javelin"] = shapeless(["aoe2:skirmisher_javelin", "aoe2:skirmisher_javelin",
                                               "minecraft:iron_nugget"], "aoe2:elite_skirmisher_javelin", 2)
    R["cavalry_archer_bow"] = shapeless(["minecraft:bow", "minecraft:leather", "minecraft:feather"],
                                        "aoe2:cavalry_archer_bow")
    R["mounted_crossbowman_crossbow"] = shapeless(["aoe2:pillager_crossbow", "minecraft:iron_ingot",
                                                   "minecraft:iron_ingot", "minecraft:leather"],
                                                  "aoe2:mounted_crossbowman_crossbow")
    # Imperial Age - Archery Range
    R["arbalester_crossbow"] = shapeless(["aoe2:pillager_crossbow", "minecraft:iron_ingot",
                                          "minecraft:iron_ingot", "minecraft:tripwire_hook"],
                                         "aoe2:arbalester_crossbow")
    R["longbowman_bow"] = shapeless(["aoe2:archer_bow", "minecraft:stick", "minecraft:string"], "aoe2:longbowman_bow")
    R["elite_longbowman_bow"] = shapeless(["aoe2:longbowman_bow", "minecraft:gold_nugget", "minecraft:feather"],
                                          "aoe2:elite_longbowman_bow")
    R["throwing_axeman_axe"] = shapeless(["minecraft:iron_axe", "minecraft:flint", "minecraft:leather"],
                                         "aoe2:throwing_axeman_axe")
    R["elite_throwing_axeman_axe"] = shapeless(["aoe2:throwing_axeman_axe", "minecraft:iron_ingot",
                                                "minecraft:gold_nugget"], "aoe2:elite_throwing_axeman_axe")
    R["huskarl_sword"] = shapeless(["minecraft:iron_sword", "minecraft:blue_dye", "minecraft:iron_ingot"], "aoe2:huskarl_sword")
    R["elite_huskarl_sword"] = shapeless(["aoe2:huskarl_sword", "minecraft:iron_ingot", "minecraft:gold_nugget"], "aoe2:elite_huskarl_sword")
    R["fire_lancer_spear"] = shapeless(["aoe2:spearman_spear", "minecraft:gunpowder", "minecraft:iron_ingot", "minecraft:blue_dye"],
                                       "aoe2:fire_lancer_spear")
    R["elite_fire_lancer_spear"] = shapeless(["aoe2:fire_lancer_spear", "minecraft:gunpowder", "minecraft:gold_nugget"],
                                             "aoe2:elite_fire_lancer_spear")
    R["chu_ko_nu_crossbow"] = shapeless(["minecraft:crossbow", "minecraft:tripwire_hook", "minecraft:iron_ingot"],
                                        "aoe2:chu_ko_nu_crossbow")
    R["elite_chu_ko_nu_crossbow"] = shapeless(["aoe2:chu_ko_nu_crossbow", "minecraft:iron_ingot", "minecraft:gold_nugget"],
                                              "aoe2:elite_chu_ko_nu_crossbow")
    R["highlander_sword"] = shapeless(["aoe2:two_handed_swordsman_sword", "minecraft:iron_ingot",
                                          "minecraft:iron_ingot", "minecraft:red_dye"], "aoe2:highlander_sword")
    R["raider_axe"] = shapeless(["minecraft:iron_axe", "minecraft:iron_ingot", "minecraft:brown_dye"], "aoe2:raider_axe")
    R["axe_raider_axe"] = shapeless(["minecraft:iron_axe", "minecraft:iron_ingot", "minecraft:brown_dye"], "aoe2:axe_raider_axe")
    R["bearded_axeman_axe"] = shapeless(["minecraft:iron_axe", "minecraft:iron_ingot", "minecraft:brown_dye"], "aoe2:bearded_axeman_axe")
    R["great_axeman_axe"] = shapeless(["minecraft:iron_axe", "minecraft:iron_ingot", "minecraft:brown_dye"], "aoe2:great_axeman_axe")
    R["hirdman_axe"] = shapeless(["minecraft:iron_axe", "minecraft:iron_ingot", "minecraft:brown_dye"], "aoe2:hirdman_axe")
    R["berserk_axe"] = shapeless(["minecraft:iron_axe", "minecraft:iron_ingot", "minecraft:brown_dye"], "aoe2:berserk_axe")
    R["elite_berserk_axe"] = shapeless(["minecraft:iron_axe", "minecraft:iron_ingot", "minecraft:brown_dye"], "aoe2:elite_berserk_axe")
    R["norse_bowman_bow"] = shapeless(["minecraft:bow", "minecraft:leather", "minecraft:green_dye"], "aoe2:norse_bowman_bow")
    R["hird_bowman_bow"] = shapeless(["minecraft:bow", "minecraft:leather", "minecraft:green_dye"], "aoe2:hird_bowman_bow")
    R["marksman_of_the_hird_bow"] = shapeless(["minecraft:bow", "minecraft:leather", "minecraft:green_dye"], "aoe2:marksman_of_the_hird_bow")
    R["varangian_guard_axe"] = shapeless(["minecraft:iron_axe", "minecraft:chain", "minecraft:iron_ingot"], "aoe2:varangian_guard_axe")
    R["elite_varangian_guard_axe"] = shapeless(["aoe2:varangian_guard_axe", "minecraft:iron_ingot", "minecraft:gold_nugget"], "aoe2:elite_varangian_guard_axe")
    R["war_engineer_mallet"] = shapeless(["minecraft:iron_axe", "minecraft:gunpowder", "minecraft:red_dye"], "aoe2:war_engineer_mallet")
    R["woad_raider_axe"] = shapeless(["minecraft:iron_axe", "minecraft:lapis_lazuli", "minecraft:leather"],
                                       "aoe2:woad_raider_axe")
    R["elite_woad_raider_axe"] = shapeless(["aoe2:woad_raider_axe", "minecraft:iron_ingot", "minecraft:gold_nugget"],
                                             "aoe2:elite_woad_raider_axe")
    R["cataphract_sword"] = shapeless(["aoe2:man_at_arms_sword", "minecraft:chain", "minecraft:gold_nugget"],
                                      "aoe2:cataphract_sword")
    R["elite_cataphract_sword"] = shapeless(["aoe2:cataphract_sword", "minecraft:iron_ingot", "minecraft:gold_ingot"],
                                            "aoe2:elite_cataphract_sword")
    R["cataphract_shield"] = shapeless(["minecraft:shield", "minecraft:iron_ingot", "minecraft:lapis_lazuli"],
                                       "aoe2:cataphract_shield")
    R["elite_cataphract_shield"] = shapeless(["aoe2:cataphract_shield", "minecraft:iron_ingot", "minecraft:gold_nugget"],
                                             "aoe2:elite_cataphract_shield")
    R["mangudai_bow"] = shapeless(["aoe2:cavalry_archer_bow", "minecraft:feather", "minecraft:gold_nugget"],
                                  "aoe2:mangudai_bow")
    R["elite_mangudai_bow"] = shapeless(["aoe2:mangudai_bow", "minecraft:iron_ingot", "minecraft:lapis_lazuli"],
                                        "aoe2:elite_mangudai_bow")
    R["light_cavalry_sword"] = shapeless(["aoe2:scout_cavalry_lance", "minecraft:leather", "minecraft:iron_nugget"],
                                         "aoe2:light_cavalry_sword")
    R["light_cavalry_shield"] = shapeless(["minecraft:shield", "minecraft:leather", "minecraft:copper_ingot"],
                                          "aoe2:light_cavalry_shield")
    R["hussar_shield"] = shapeless(["minecraft:shield", "minecraft:leather", "minecraft:gold_nugget"],
                                   "aoe2:hussar_shield")
    R["cavalier_sword"] = shapeless(["aoe2:knight_sword", "minecraft:iron_ingot", "minecraft:gold_nugget"],
                                    "aoe2:cavalier_sword")
    R["cavalier_shield"] = shapeless(["aoe2:knight_shield", "minecraft:iron_nugget", "minecraft:gold_nugget"],
                                     "aoe2:cavalier_shield")
    R["heavy_cavalry_archer_bow"] = shapeless(["aoe2:cavalry_archer_bow", "minecraft:iron_ingot",
                                               "minecraft:leather", "minecraft:bone"],
                                              "aoe2:heavy_cavalry_archer_bow")
    R["huo_hu_gun"] = shapeless(["aoe2:rocket_soldier_cannon", "minecraft:red_dye", "minecraft:iron_ingot"], "aoe2:huo_hu_gun")
    R["ashigaru_musket"] = shaped(["II ", "SG "], {"I": "minecraft:iron_ingot", "S": "minecraft:stick",
                                                   "G": "minecraft:gunpowder"}, "aoe2:ashigaru_musket")
    R["rocket_soldier_cannon"] = shaped(["III", "SG "], {"I": "minecraft:iron_ingot", "S": "minecraft:stick",
                                                         "G": "minecraft:gunpowder"},
                                        "aoe2:rocket_soldier_cannon")
    # Imperial Age - Stable (upgrade from the Castle Age unit)
    R["paladin_lance"] = shapeless(["aoe2:knight_lance", "minecraft:iron_ingot", "minecraft:iron_ingot",
                                    "minecraft:gold_nugget"], "aoe2:paladin_lance")
    R["paladin_sword"] = shapeless(["aoe2:knight_sword", "minecraft:iron_ingot", "minecraft:gold_nugget"],
                                   "aoe2:paladin_sword")
    R["paladin_shield"] = shapeless(["aoe2:knight_shield", "minecraft:iron_ingot", "minecraft:gold_nugget"],
                                    "aoe2:paladin_shield")
    R["hussar_sword"] = shapeless(["aoe2:man_at_arms_sword", "minecraft:leather", "minecraft:iron_ingot",
                                   "minecraft:gold_nugget"], "aoe2:hussar_sword")
    R["heavy_camel_rider_scimitar"] = shapeless(["aoe2:camel_rider_scimitar", "minecraft:iron_ingot",
                                                 "minecraft:leather"], "aoe2:heavy_camel_rider_scimitar")
    R["heavy_camel_rider_shield"] = shapeless(["aoe2:camel_rider_shield", "minecraft:iron_ingot",
                                               "minecraft:gold_nugget"], "aoe2:heavy_camel_rider_shield")
    R["elite_steppe_lancer_lance"] = shapeless(["aoe2:steppe_lancer_lance", "minecraft:iron_ingot",
                                                "minecraft:leather", "minecraft:stick"],
                                               "aoe2:elite_steppe_lancer_lance")
    # ---- shields
    R["militia_shield"] = shaped(["PLP", "PPP", " P "], {"P": "tag:minecraft:planks", "L": "minecraft:leather"},
                                 "aoe2:militia_shield")
    R["man_at_arms_shield"] = shapeless(["aoe2:militia_shield", "minecraft:iron_ingot", "minecraft:iron_ingot"],
                                        "aoe2:man_at_arms_shield")
    R["long_swordsman_shield"] = shapeless(["aoe2:man_at_arms_shield", "minecraft:iron_ingot",
                                            "minecraft:iron_ingot"], "aoe2:long_swordsman_shield")
    R["skirmisher_shield"] = shaped(["PLP", "LPL"], {"P": "tag:minecraft:planks", "L": "minecraft:leather"},
                                    "aoe2:skirmisher_shield")
    R["elite_skirmisher_shield"] = shapeless(["aoe2:skirmisher_shield", "minecraft:iron_ingot",
                                              "minecraft:iron_nugget"], "aoe2:elite_skirmisher_shield")
    # Castle Age - Stable
    R["knight_lance"] = shapeless(["aoe2:scout_cavalry_lance", "minecraft:iron_ingot", "minecraft:iron_ingot",
                                   "minecraft:leather"], "aoe2:knight_lance")
    R["knight_sword"] = shapeless(["aoe2:long_swordsman_sword", "minecraft:iron_ingot", "minecraft:leather"],
                                  "aoe2:knight_sword")
    R["camel_rider_scimitar"] = shapeless(["aoe2:man_at_arms_sword", "minecraft:leather", "minecraft:gold_nugget"],
                                          "aoe2:camel_rider_scimitar")
    R["steppe_lancer_lance"] = shapeless(["aoe2:scout_cavalry_lance", "minecraft:stick", "minecraft:iron_nugget"],
                                         "aoe2:steppe_lancer_lance")
    R["knight_shield"] = shapeless(["aoe2:long_swordsman_shield", "minecraft:iron_ingot", "minecraft:leather"],
                                   "aoe2:knight_shield")
    R["camel_rider_shield"] = shapeless(["aoe2:militia_shield", "minecraft:gold_nugget", "minecraft:leather"],
                                        "aoe2:camel_rider_shield")
    # ---- armour
    militia = {
        "helmet": (["III", "L L"], {"I": "minecraft:iron_ingot", "L": "minecraft:leather"}),
        "chestplate": (["W W", "WLW", "WWW"], {"W": "tag:minecraft:wool", "L": "minecraft:leather"}),
        "leggings": (["LLL", "L L", "I I"], {"L": "minecraft:leather", "I": "minecraft:iron_ingot"}),
        "boots": (["L L", "I I"], {"L": "minecraft:leather", "I": "minecraft:iron_ingot"}),
    }
    for s in SETS:
        for p in PIECES:
            name = f"{s['id']}_{p}"
            if s["ingredients"] is None:
                pat, key = militia[p]
            else:
                pat, key = TEMPLATES[p], {"P": s["ingredients"][0], "S": s["ingredients"][1]}
            R[name] = shaped(pat, key, f"aoe2:{name}")

    # check no 2 recipes collide (even mirrored)
    seen = {}
    for name, r in R.items():
        if r["type"] != "minecraft:crafting_shaped":
            continue
        rows = [[json.dumps(r["key"].get(c)) if c != " " else "_" for c in row] for row in r["pattern"]]
        a = tuple(tuple(x) for x in rows)
        b = tuple(tuple(reversed(x)) for x in rows)
        for form in (a, b):
            if form in seen and seen[form] != name:
                sys.exit(f"Công thức trùng: {name} và {seen[form]}")
        seen[a] = name
        seen[b] = name
    for name, r in R.items():
        write(os.path.join(RECIPES, f"{name}.json"), r)


if __name__ == "__main__":
    gen_models()
    gen_lang()
    gen_recipes()
    # Monk is a unit only: its gear items (monk_helmet ..., monk_staff) are not registered in ModItems, so crafting recipes for them
    # fail to load ("Unknown item 'aoe2:monk_helmet'" in the log). Drop them.
    import glob
    for f in glob.glob(os.path.join(RECIPES, "monk_*.json")):
        os.remove(f)
    print("ok: models, lang, recipes")
