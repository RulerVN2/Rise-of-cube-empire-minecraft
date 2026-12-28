#!/usr/bin/env python3
"""Run every generator in the right order. The mod ships English only: the Vietnamese version is kept in tools/lang_vi/ (not packed into the mod)."""
import os, shutil, subprocess, sys
HERE = os.path.dirname(os.path.abspath(__file__))
for s in ("gen_data.py", "gen_units.py", "gen_civs.py", "gen_economy.py", "gen_unit_icons.py", "gen_siege_art.py", "gen_tech_icons.py", "gen_trade_cart.py", "gen_worldgen.py", "gen_game.py", "gen_maps.py", "gen_buildings.py", "gen_textures.py", "gen_hd.py", "gen_field.py", "gen_cmd_icons.py", "gen_building_icons.py", "gen_effect_icons.py", "gen_heavy_xbow.py", "gen_naval_art.py", "apply_overrides.py"):
    subprocess.run([sys.executable, os.path.join(HERE, s)], check=True, stdout=subprocess.DEVNULL)
vi = os.path.join(HERE, "..", "src", "main", "resources", "assets", "aoe2", "lang", "vi_vn.json")
os.makedirs(os.path.join(HERE, "lang_vi"), exist_ok=True)
if os.path.exists(vi):
    shutil.move(vi, os.path.join(HERE, "lang_vi", "vi_vn.json"))
# Monk is a unit only (its gear items are not registered in ModItems): drop recipes that would fail to load ("Unknown item 'aoe2:monk_*'")
import glob
for f in glob.glob(os.path.join(HERE, "..", "src", "main", "resources", "data", "aoe2", "recipes", "monk_*.json")):
    os.remove(f)
print("ok: all generated, English only")
