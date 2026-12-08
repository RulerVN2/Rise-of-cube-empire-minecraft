#!/usr/bin/env python3
"""v783: Villager buildings taken straight from Reign of Nether's own structures (GPL-3.0, SoLegendary), converted with import_ron_nether.convert:
town_centre -> town_center_human, stockpile_oak -> lumber_camp_human + mining_camp_human, market_villagers1 -> mill_human,
library -> university_human, castle -> keep_human, watchtower -> watch_tower_human (v780). (v784: villager_house, barracks, blacksmith too.)
Stable, Siege Workshop and Guard Tower have no Villager structure in RoN and keep the Nova models.
Usage: python3 tools/import_ron_human.py <dir with the RoN .nbt files> [--dry]   Prints the Building.VARIANT_FRAMES lines."""
import json, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import import_ron_nether as n
import import_ron_horde as h

JOBS = [("town_centre", ["town_center"]), ("stockpile_oak", ["lumber_camp", "mining_camp"]), ("market_villagers1", ["mill"]),
        ("library", ["university"]), ("castle", ["keep"]), ("watchtower", ["watch_tower"]), ("villager_house", ["house"]), ("barracks", ["barracks"]), ("blacksmith", ["blacksmith"])]


def main(argv):
    src = next(a for a in argv if not a.startswith("--"))
    for ron, slots in JOBS:
        t = n.convert(os.path.join(src, ron + ".nbt"), None)
        h.add_team_marker(t)
        for s in slots:
            print(f'java.util.Map.entry("{s}", new int[]{{{t["size"][0]}, {t["size"][1]}, {t["size"][2]}}}),   // {ron} {len(t["blocks"])} blocks')
            if "--dry" not in argv:
                with open(os.path.join(n.OUT, s + "_human.json"), "w") as o:
                    json.dump(t, o, separators=(",", ":"))


if __name__ == "__main__":
    main(sys.argv[1:])
