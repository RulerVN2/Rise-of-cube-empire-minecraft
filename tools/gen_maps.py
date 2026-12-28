#!/usr/bin/env python3
"""Maps for the world creation screen: Arabia biome (dry, no rain, no mobs), world preset (shown in the World Type button),
game spawning in Arabia, lang. The terrain generator is Java (world/ArabiaChunkGenerator). Runs in build_all (after gen_game)."""
import json, os

HERE = os.path.dirname(os.path.abspath(__file__))
DATA = os.path.join(HERE, "..", "src", "main", "resources", "data")
ASSETS = os.path.join(HERE, "..", "src", "main", "resources", "assets", "aoe2")

PRESETS = {  # id: (display name, size, players)
    "arabia_tiny": ("Rise of Cubic Empire: Arabia (Tiny, 2 players)", 256, 2),
    "arabia_small": ("Rise of Cubic Empire: Arabia (Small, 4 players)", 384, 4),
    "arabia_medium": ("Rise of Cubic Empire: Arabia (Medium, 8 players)", 512, 8),
    "ron_arabia": ("Rise of Cubic Empire: RoN Arabia (4 players)", 304, 4),   # size 304 = baked map from "[Tribute] RoN Arabia" (world/RonMap)
    "age_of_empires": ("Rise of Cubic Empire...", 384, 4),   # the only entry in the World Type button: choosing it opens the AoE2 menu (client/Aoe2WorldScreen)
}
MENU = "age_of_empires"


def wj(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        json.dump(obj, f, indent=2); f.write("\n")


def biome():
    wj(os.path.join(DATA, "aoe2", "worldgen", "biome", "arabia.json"), {
        "has_precipitation": False, "temperature": 0.9, "downfall": 0.0,
        "creature_spawn_probability": 0.25,
        "effects": {
            "sky_color": 7907327, "fog_color": 12638463, "water_color": 4159204, "water_fog_color": 329011,
            "grass_color": int("BDAE5E", 16), "foliage_color": int("A39A45", 16),
            "mood_sound": {"sound": "minecraft:ambient.cave", "tick_delay": 6000, "block_search_extent": 8, "offset": 2.0}},
        "spawners": {k: [] for k in ("monster", "creature", "ambient", "axolotls", "underground_water_creature",
                                     "water_creature", "water_ambient", "misc")},
        "spawn_costs": {}, "carvers": {}, "features": [[] for _ in range(11)]})


def presets():
    nether = {"type": "minecraft:the_nether", "generator": {
        "type": "minecraft:noise", "settings": "minecraft:nether",
        "biome_source": {"type": "minecraft:multi_noise", "preset": "minecraft:nether"}}}
    end = {"type": "minecraft:the_end", "generator": {
        "type": "minecraft:noise", "settings": "minecraft:end", "biome_source": {"type": "minecraft:the_end"}}}
    for pid, (_, size, players) in PRESETS.items():
        wj(os.path.join(DATA, "aoe2", "worldgen", "world_preset", pid + ".json"), {"dimensions": {
            "minecraft:overworld": {"type": "minecraft:overworld", "generator": {
                "type": "aoe2:arabia", "size": size, "players": players,
                "biome_source": {"type": "minecraft:fixed", "biome": "aoe2:arabia"}}},
            "minecraft:the_nether": nether, "minecraft:the_end": end}})
    # the World Type button only has 1 AoE2 entry (opens the menu); real maps are in the secondary list (hold Alt) for the menu to find
    wj(os.path.join(DATA, "minecraft", "tags", "worldgen", "world_preset", "normal.json"),
       {"replace": False, "values": ["aoe2:" + MENU]})
    wj(os.path.join(DATA, "minecraft", "tags", "worldgen", "world_preset", "extended.json"),
       {"replace": False, "values": ["aoe2:" + p for p in PRESETS if p != MENU]})


def animals():
    for name in ("deer_biomes", "boar_biomes"):
        p = os.path.join(DATA, "aoe2", "tags", "worldgen", "biome", name + ".json")
        d = json.load(open(p))
        if "aoe2:arabia" not in d["values"]:
            d["values"].append("aoe2:arabia")
        wj(p, d)


def lang():
    en = {"biome.aoe2.arabia": "Arabia",
          "message.aoe2.map.welcome": "Arabia: your Town Center is ready, with 3 villagers and 200 of each resource. Good luck!",
          "message.aoe2.map.extra": "Arabia: all start positions are taken, so you have no Town Center. Build your own.",
          "screen.aoe2.world.title": "Rise of Cubic Empire",
          "screen.aoe2.world.open": "Rise of Cubic Empire...",
          "screen.aoe2.world.open_on": "Rise of Cubic Empire: %s...",
          "screen.aoe2.world.maps": "Maps",
          "screen.aoe2.world.use": "Use this map",
          "screen.aoe2.world.off": "Normal Minecraft",
          "screen.aoe2.world.cancel": "Cancel",
          "screen.aoe2.world.size": "Size: %s x %s blocks",
          "screen.aoe2.world.players": "Players: %s",
          "screen.aoe2.world.start": "Start: Town Center, 3 villagers, 200 of each resource",
          "screen.aoe2.world.seed_random": "Preview with a sample seed (the real seed is random)",
          "screen.aoe2.world.seed_set": "Preview for seed %s",
          "screen.aoe2.world.legend": "Legend",
          "screen.aoe2.world.legend_start": "Start position (Town Center)",
          "screen.aoe2.world.legend_tree": "Forest",
          "screen.aoe2.world.legend_gold": "Gold",
          "screen.aoe2.world.legend_stone": "Stone",
          "screen.aoe2.world.legend_berry": "Berries",
          "screen.aoe2.world.note": "Hills in the preview are only illustrative.",
          "screen.aoe2.world.map.arabia_tiny": "Arabia (Tiny)",
          "screen.aoe2.world.map.arabia_small": "Arabia (Small)",
          "screen.aoe2.world.map.arabia_medium": "Arabia (Medium)",
          "screen.aoe2.world.map.ron_arabia": "RoN Arabia (fan-made tribute)"}
    en.update({"generator.aoe2." + p: name for p, (name, _, _) in PRESETS.items()})
    vi = {"biome.aoe2.arabia": "Arabia",
          "message.aoe2.map.welcome": "Arabia: Town Center của bạn đã sẵn sàng, kèm 3 dân làng và 200 mỗi loại tài nguyên. Chúc may mắn!",
          "message.aoe2.map.extra": "Arabia: các vị trí xuất phát đã hết, bạn không có Town Center. Hãy tự xây.",
          "generator.aoe2.arabia_tiny": "Rise of Cubic Empire: Arabia (Nhỏ, 2 người)", "generator.aoe2.arabia_small": "Rise of Cubic Empire: Arabia (Vừa, 4 người)", "generator.aoe2.arabia_medium": "Rise of Cubic Empire: Arabia (Lớn, 8 người)", "screen.aoe2.world.map.arabia_medium": "Arabia (Lớn)",
          "generator.aoe2.ron_arabia": "Rise of Cubic Empire: RoN Arabia (4 người)", "screen.aoe2.world.map.ron_arabia": "RoN Arabia (bản tribute fan-made)"}
    for fn, extra in (("en_us.json", en), ("vi_vn.json", vi)):
        p = os.path.join(ASSETS, "lang", fn)
        if not os.path.exists(p):
            continue
        d = json.load(open(p, encoding="utf-8"))
        d.update(extra)
        with open(p, "w", encoding="utf-8") as f:
            json.dump(d, f, ensure_ascii=False, indent=2); f.write("\n")


def main():
    biome(); presets(); animals(); lang()
    print("ok: maps")


if __name__ == "__main__":
    main()
