#!/usr/bin/env python3
"""Datapack in the mod: disable caves (carver + noise cave), remove underground gold ore, scatter resource deposits on the surface.
Vanilla 1.20.1 source in tools/vanilla_src (already downloaded, no network). Run: python3 tools/gen_worldgen.py"""
import json, os

HERE = os.path.dirname(os.path.abspath(__file__))
DATA = os.path.join(HERE, "..", "src", "main", "resources", "data")
SRC = os.path.join(HERE, "vanilla_src", "worldgen")


def wj(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        json.dump(obj, f, indent=2); f.write("\n")


def no_caves():
    # 1) carver: probability 0
    for name in ("cave", "cave_extra_underground", "canyon"):
        d = json.load(open(os.path.join(SRC, "configured_carver", name + ".json")))
        d["config"]["probability"] = 0.0
        wj(os.path.join(DATA, "minecraft", "worldgen", "configured_carver", name + ".json"), d)
    # 2) noise caves (cheese/spaghetti/noodle/entrances): replace range_choice with solid sloped_cheese
    d = json.load(open(os.path.join(SRC, "noise_settings", "overworld.json")))
    count = [0]

    def walk(n):
        if isinstance(n, dict):
            if n.get("type") == "minecraft:range_choice" and n.get("input") == "minecraft:overworld/sloped_cheese":
                count[0] += 1
                return "minecraft:overworld/sloped_cheese"
            return {k: walk(v) for k, v in n.items()}
        if isinstance(n, list):
            return [walk(v) for v in n]
        if n == "minecraft:overworld/caves/noodle":      # noodle caves: replaced by a big constant (always solid)
            count[0] += 10
            return {"type": "minecraft:constant", "argument": 64.0}
        return n
    d["noise_router"]["final_density"] = walk(d["noise_router"]["final_density"])
    assert count[0] == 11, count
    wj(os.path.join(DATA, "minecraft", "worldgen", "noise_settings", "overworld.json"), d)


def patch(block, props, tries, spread, solid_below=True, water=False):
    state = {"Name": f"aoe2:{block}", "Properties": props}
    preds = [{"type": "minecraft:matching_fluids", "fluids": "minecraft:water"} if water
             else {"type": "minecraft:matching_blocks", "blocks": "minecraft:air"},
             {"type": "minecraft:solid", "offset": [0, -1, 0]}]
    return {"type": "minecraft:random_patch", "config": {
        "tries": tries, "xz_spread": spread, "y_spread": 1,
        "feature": {"feature": {"type": "minecraft:simple_block", "config": {
            "to_place": {"type": "minecraft:simple_state_provider", "state": state}}},
            "placement": [{"type": "minecraft:block_predicate_filter",
                           "predicate": {"type": "minecraft:all_of", "predicates": preds}}]}}}


def surface_deposits():
    dry = {"depleted": "false", "waterlogged": "false"}
    wet = {"depleted": "false", "waterlogged": "true"}
    # id, block, props, tries, spread, rarity (1/N chunk), heightmap, water, biome tag
    feats = [
        ("gold_field_rich", "gold_deposit", dry, 9, 3, 14, "MOTION_BLOCKING_NO_LEAVES", False, "#aoe2:gold_rich"),
        ("gold_field_rare", "gold_deposit", dry, 6, 2, 90, "MOTION_BLOCKING_NO_LEAVES", False, "#forge:is_overworld"),
        ("stone_field", "stone_deposit", dry, 12, 3, 9, "MOTION_BLOCKING_NO_LEAVES", False, "#forge:is_overworld"),
        ("berry_field", "berry_bush", dry, 8, 3, 16, "MOTION_BLOCKING_NO_LEAVES", False, "#aoe2:berry_biomes"),
        ("fish_field", "fish_shoal", wet, 6, 3, 8, "OCEAN_FLOOR_WG", True, "#aoe2:fish_biomes"),
    ]
    for fid, block, props, tries, spread, rarity, hm, water, biomes in feats:
        wj(os.path.join(DATA, "aoe2", "worldgen", "configured_feature", fid + ".json"), patch(block, props, tries, spread, water=water))
        wj(os.path.join(DATA, "aoe2", "worldgen", "placed_feature", fid + ".json"), {
            "feature": f"aoe2:{fid}",
            "placement": [{"type": "minecraft:rarity_filter", "chance": rarity}, {"type": "minecraft:in_square"},
                          {"type": "minecraft:heightmap", "heightmap": hm}, {"type": "minecraft:biome"}]})
        wj(os.path.join(DATA, "aoe2", "forge", "biome_modifier", fid + ".json"), {
            "type": "forge:add_features", "biomes": biomes, "features": f"aoe2:{fid}", "step": "vegetal_decoration"})
    # remove underground gold ore (gold is now on the surface)
    wj(os.path.join(DATA, "aoe2", "forge", "biome_modifier", "remove_gold_ore.json"), {
        "type": "forge:remove_features", "biomes": "#forge:is_overworld",
        "features": ["minecraft:ore_gold", "minecraft:ore_gold_lower", "minecraft:ore_gold_extra"],
        "steps": ["underground_ores"]})
    tags = {
        "gold_rich": ["#minecraft:is_hill", "#minecraft:is_mountain", "#minecraft:is_badlands"],
        "berry_biomes": ["#minecraft:is_forest", "#minecraft:is_taiga", "#minecraft:is_jungle", "minecraft:plains",
                         "minecraft:sunflower_plains", "minecraft:meadow", "minecraft:savanna"],
        "fish_biomes": ["#minecraft:is_river", "#minecraft:is_ocean", "minecraft:swamp", "minecraft:mangrove_swamp"],
    }
    for name, values in tags.items():
        wj(os.path.join(DATA, "aoe2", "tags", "worldgen", "biome", name + ".json"), {"replace": False, "values": values})


def main():
    no_caves()
    surface_deposits()
    print("ok: worldgen")


if __name__ == "__main__":
    main()
