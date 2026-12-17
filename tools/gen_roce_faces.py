#!/usr/bin/env python3
"""ROCE unit icons in the RoN style (textures/mobheads/roce_<unit>.png, 64x64): the FRONT of the head scaled to fill the frame.
 - Villager / Illager frame skins: head front (8x10 at 8,8) + hat layer (40,8), nearest-neighbour to 48x64 like RoN's villager.png.
 - Blockbench units: roce_bbicon.py renders the chosen bones from the front.
 - Zombie Brute: Zombie face (RoN zombie.png) under the heavy helmet (tinted base layer + overlay).
Run from the repo root: python3 tools/gen_roce_faces.py   (idempotent; never run from inside tools/)"""
import os, subprocess, sys
from PIL import Image
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "src/main/resources/assets/reignofnether/textures")
OUT = os.path.join(RES, "mobheads")

def head_icon(skin, out, hat_layer=True):
    im = Image.open(os.path.join(RES, "entities/roce", skin + ".png")).convert("RGBA")
    face = im.crop((8, 8, 16, 18))
    hat = im.crop((40, 8, 48, 18))
    if hat_layer:
        face.alpha_composite(hat)
    icon = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    icon.paste(face.resize((48, 64), Image.NEAREST), (8, 0))
    icon.save(os.path.join(OUT, out + ".png"))

def bb_icon(model, out, bones, pad="0.03"):
    subprocess.check_call([sys.executable, os.path.join(ROOT, "tools/roce_bbicon.py"), model, os.path.join(OUT, out + ".png"), bones, pad], cwd=ROOT)

def brute():
    zombie = Image.open(os.path.join(OUT, "zombie.png")).convert("RGBA")           # 64x64 = 8x8 face x8
    arm = os.path.join(RES, "models/armor")
    def front(name):  # humanoid armour head front 8x8 at (8,8)
        return Image.open(os.path.join(arm, name)).convert("RGBA").crop((8, 8, 16, 16)).resize((64, 64), Image.NEAREST)
    base, over = front("zombie_brute_layer_1.png"), front("zombie_brute_layer_1_overlay.png")
    tint = (0x4F, 0x6B, 0x3A)
    px = base.load()
    for y in range(64):
        for x in range(64):
            r, g, b, a = px[x, y]
            px[x, y] = (r * tint[0] // 255, g * tint[1] // 255, b * tint[2] // 255, a)
    zombie.alpha_composite(base); zombie.alpha_composite(over)
    zombie.save(os.path.join(OUT, "roce_zombie_brute.png"))

if __name__ == "__main__":
    # Villager armour units (Swordman, Musketeer, Knight, Field Medic): tools/gen_roce_oath_icons.py.
    # Illager heads from their skins (the Slave's hat layer hides the whole face, so it is left out) and Blockbench models for Wizard, Boomhand Gunner, War Bear.
    head_icon("slave", "roce_slave", hat_layer=False)
    head_icon("nordic_troops", "roce_nordic_troops", hat_layer=False)
    head_icon("mounted_crossbowman", "roce_mounted_crossbowman", hat_layer=False)   # Provoker skin (Illager UV)
    head_icon("rocket_soldier_face", "roce_rocket_soldier", hat_layer=True)          # old mod rocket_soldier_skin head
    bb_icon("wizard", "roce_wizard", "h_head,beard,beard_tip,hat,hat_mid,hat_top,hat_tip")
    bb_icon("boomhand_gunner", "roce_boomhand_gunner", "head")
    bb_icon("war_bear", "roce_war_bear", "head,jaw,earR,earL")
    bb_icon("bonecrack_crawler", "roce_bonecrack_crawler", "head,jaw")
    bb_icon("stray_goat", "roce_stray_goat", "head3")
    bb_icon("flittermass_swarm", "roce_flittermass_swarm", "core,jaw,puff0,puff1,puff2,puff3")
    bb_icon("lava_tank", "roce_lava_tank", "body,h_head,canon,wheel_L_1,wheel_R_1,wheel_L_2,wheel_R_2")
    bb_icon("gilded_tusker", "roce_gilded_tusker", "carriage,wheelR,wheelL,cradle,armR,armL,stringR,stringL,nock,bolt,winch")
    bb_icon("corpse_wagon", "roce_corpse_wagon", "frame,whlR0,whlR1,whlL0,whlL1,winch,arm,bucket")
    bb_icon("chainhook_brute", "roce_zombie_brute", "head,neck,sackTip")   # Chainhook Brute (the Horde)
