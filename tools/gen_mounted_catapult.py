#!/usr/bin/env python3
"""Nhập model Mounted Catapult (GPT vẽ, tools/art_nomad/mounted_catapult/) -> client/MountedCatapult.java + textures/entity/mounted_catapult.png.
Texture gộp 128x280: máy 128x216 ở trên, ngựa 64x64 ở y=216 (UV ngựa cộng 216). Quy đổi y-up -> ModelPart: pivot -y (root +24), cube y -> -(y+h), góc X/Z đổi dấu."""
import json, os
from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SRC = os.path.join(ROOT, "tools", "art_nomad", "mounted_catapult")
JAVA = os.path.join(ROOT, "src", "main", "java", "com", "aoe2mod", "client", "MountedCatapult.java")
TEX = os.path.join(ROOT, "src", "main", "resources", "assets", "aoe2", "textures", "entity", "mounted_catapult.png")
HORSE_V = 216


def f(v):
    return ("%g" % round(v, 4)) + "F"


def main():
    d = json.load(open(os.path.join(SRC, "mounted_catapult.json")))
    parts, order = d["parts"], list(d["parts"])
    # cloth_* phải là part gốc (SiegeModel vẽ riêng để nhuộm màu đội): nếu nằm dưới part cha không xoay (vd. cờ dưới base) thì đưa lên gốc, cộng toạ độ cha
    for n in order:
        p = parts[n]
        if n.startswith("cloth_") and p["parent"] is not None:
            par = parts[p["parent"]]
            assert par["parent"] is None and not any(par["rot"]), n
            p["at"] = [p["at"][i] + par["at"][i] for i in range(3)]
            p["parent"] = None
    cubes = {p: [] for p in order}
    for c in d["cubes"]:
        u, v = c["uv"]
        if c["texture"].startswith("nomad_horse"):
            v += HORSE_V
        cubes[c["part"]].append((u, v, c["x"], -(c["y"] + c["h"]), c["z"], c["w"], c["h"], c["d"]))
    L = ["    public static LayerDefinition layer() {",
         "        MeshDefinition mesh = new MeshDefinition();",
         "        PartDefinition root = mesh.getRoot();"]
    for i, name in enumerate(order):
        p = parts[name]
        cl = "CubeListBuilder.create()"
        for (u, v, x, y, z, w, h, dd) in cubes[name]:
            cl += f".texOffs({u}, {v}).addBox({f(x)}, {f(y)}, {f(z)}, {f(w)}, {f(h)}, {f(dd)})"
        ax, ay, az = p["at"]
        rx, ry, rz = p["rot"]
        oy = (24 - ay) if p["parent"] is None else -ay
        pose = f"PartPose.offsetAndRotation({f(ax)}, {f(oy)}, {f(az)}, {f(-rx)}, {f(ry)}, {f(-rz)})" if (rx or ry or rz) else f"PartPose.offset({f(ax)}, {f(oy)}, {f(az)})"
        parent = "root" if p["parent"] is None else "p" + str(order.index(p["parent"]))
        L.append(f'        PartDefinition p{i} = {parent}.addOrReplaceChild("{name}", {cl}, {pose});')
    L.append("        return LayerDefinition.create(mesh, 128, %d);" % (HORSE_V + 64))
    L.append("    }")
    cloth = ", ".join(f'"{n}"' for n in order if n.startswith("cloth_") and parts[n]["parent"] is None)
    src = f'''package com.aoe2mod.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** SINH TỰ ĐỘNG bởi tools/gen_mounted_catapult.py (dữ liệu: tools/art_nomad/mounted_catapult/) - đừng sửa tay. Mounted Catapult của Nomad: máy ném đá giữa hai ngựa. */
public final class MountedCatapult {{
    private MountedCatapult() {{}}

    public static final String[] CLOTH = {{{cloth}}};

{chr(10).join(L)}
}}
'''
    open(JAVA, "w", encoding="utf-8", newline="\n").write(src)
    t = Image.new("RGBA", (128, HORSE_V + 64), (0, 0, 0, 0))
    t.paste(Image.open(os.path.join(SRC, "mounted_catapult_128x216.png")).convert("RGBA"), (0, 0))
    t.paste(Image.open(os.path.join(SRC, "nomad_horse_64x64.png")).convert("RGBA"), (0, HORSE_V))
    t.save(TEX)
    print("ok", sum(len(v) for v in cubes.values()), "cubes", len(order), "parts")


main()
