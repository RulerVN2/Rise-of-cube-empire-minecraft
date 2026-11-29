#!/usr/bin/env python3
"""Nhập bản vẽ công trình Human (tools/art_human/blueprints/*.txt) -> data/aoe2/buildings/<id>_human.json. Dùng lại bộ đọc của gen_nomad_pack."""
import json, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import gen_nomad_pack as g

ART = os.path.join(g.HERE, "art_human")
BUILDING_ID = {"farm_house": "house", "town_center": "town_center", "lumber_camp": "lumber_camp", "mining_camp": "mining_camp",
               "governor_center": "mill", "barrack": "barracks", "stable": "stable", "academy": "university",
               "war_workshop": "siege_workshop", "blacksmith": "blacksmith", "watch_tower": "watch_tower",
               "guard_tower": "guard_tower", "keep": "keep"}


def write_buildings():
    for name, bid in BUILDING_ID.items():
        j = g.blueprint_json(os.path.join(ART, "blueprints", name + ".txt"))
        ref = json.load(open(os.path.join(g.DATA, bid + ".json"), encoding="utf-8"))["size"]
        assert j["size"][0] == ref[0] and j["size"][2] == ref[2] and j["size"][1] <= ref[1], (name, j["size"], ref)
        with open(os.path.join(g.DATA, bid + "_human.json"), "w", encoding="utf-8") as f:
            json.dump(j, f); f.write("\n")
        print("ok", name, "->", bid + "_human.json", j["size"], len(j["blocks"]))


if __name__ == "__main__":
    write_buildings()
