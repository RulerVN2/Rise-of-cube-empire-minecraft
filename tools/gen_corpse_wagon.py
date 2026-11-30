#!/usr/bin/env python3
"""Nhập model Corpse Wagon V2 (GPT, tools/art_horde/corpse_wagon_v2/) -> client/CorpseWagon.java + textures/entity/corpse_wagon.png.
Hệ y-up px, z âm phía trước -> ModelPart: pivot y = -y (part gốc +24), cube y = -(y+h), góc X/Z đổi dấu, Y giữ (thứ tự xoay X rồi Y rồi Z
khớp rotationZYX của ModelPart). base đứng yên ở gốc toạ độ nên các con trực tiếp của base (swing, recoil, cloth_flag, bánh...) được đưa lên
part gốc để SiegeModel tìm thấy theo tên; quan hệ cha con khác giữ nguyên (cargo_head_* dưới recoil, rock dưới swing). Không làm tròn kích thước."""
import json, os, shutil

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SRC = os.path.join(ROOT, "tools", "art_horde", "corpse_wagon_v2")
JAVA = os.path.join(ROOT, "src", "main", "java", "com", "aoe2mod", "client", "CorpseWagon.java")
ASSETS = os.path.join(ROOT, "src", "main", "resources", "assets", "aoe2")


def f(v):
    return ("%g" % round(v, 4)) + "F"


def main():
    d = json.load(open(os.path.join(SRC, "corpse_wagon.json"), encoding="utf-8"))
    parts, order = d["parts"], list(d["parts"])
    base = parts["base"]
    assert base["parent"] is None and not any(base["rot"]) and not any(base["at"])
    for n in order:
        if parts[n]["parent"] == "base":
            parts[n]["parent"] = None                                   # base là đồng nhất: đưa lên gốc
    assert len(d["cubes"]) == 103 and len(order) == 23, (len(d["cubes"]), len(order))
    cubes = {p: [] for p in order}
    for c in d["cubes"]:
        u, v = c["uv"]
        cubes[c["part"]].append((u, v, c["x"], -(c["y"] + c["h"]), c["z"], c["w"], c["h"], c["d"]))
    L = ["    public static LayerDefinition layer() {",
         "        MeshDefinition mesh = new MeshDefinition();",
         "        PartDefinition root = mesh.getRoot();"]
    # cha phải được tạo trước con
    done, seq = set(), []
    while len(seq) < len(order):
        for n in order:
            if n in done: continue
            par = parts[n]["parent"]
            if par is None or par in done:
                seq.append(n); done.add(n)
    for name in seq:
        p = parts[name]
        cl = "CubeListBuilder.create()"
        for (u, v, x, y, z, w, h, dd) in cubes[name]:
            cl += f".texOffs({u}, {v}).addBox({f(x)}, {f(y)}, {f(z)}, {f(w)}, {f(h)}, {f(dd)})"
        ax, ay, az = p["at"]
        rx, ry, rz = p["rot"]
        oy = (24 - ay) if p["parent"] is None else -ay
        pose = f"PartPose.offsetAndRotation({f(ax)}, {f(oy)}, {f(az)}, {f(-rx)}, {f(ry)}, {f(-rz)})" if (rx or ry or rz) else f"PartPose.offset({f(ax)}, {f(oy)}, {f(az)})"
        parent = "root" if p["parent"] is None else "p_" + p["parent"]
        L.append(f'        PartDefinition p_{name} = {parent}.addOrReplaceChild("{name}", {cl}, {pose});')
    L.append("        return LayerDefinition.create(mesh, 128, 216);")
    L.append("    }")
    rest = -parts["swing"]["rot"][0]
    fire = -d["poses"]["fire"]["swing_x"]
    src = f'''package com.aoe2mod.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** SINH TỰ ĐỘNG bởi tools/gen_corpse_wagon.py (dữ liệu: tools/art_horde/corpse_wagon_v2/, 103 cube / 23 part) - đừng sửa tay.
 *  Corpse Wagon của The Horde: xe chở xác, gàu ném đầu zombie. */
public final class CorpseWagon {{
    private CorpseWagon() {{}}

    public static final String[] CLOTH = {{"cloth_flag"}};
    public static final String[] WHEELS = {{"wheel_l", "wheel_r"}};
    /** Góc cần ném (hệ ModelPart): nghỉ và lúc quật (theo poses trong JSON). */
    public static final float SWING_REST = {f(rest)}, SWING_FIRE = {f(fire)};
    /** Thùng giật lùi tối đa (px) lúc ném. */
    public static final float RECOIL = {f(d["poses"]["fire"]["recoil_z"])};

{chr(10).join(L)}
}}
'''
    open(JAVA, "w", encoding="utf-8", newline="\n").write(src)
    shutil.copy(os.path.join(SRC, "corpse_wagon_128x216.png"), os.path.join(ASSETS, "textures", "entity", "corpse_wagon.png"))
    shutil.copy(os.path.join(SRC, "corpse_wagon_head.png"), os.path.join(ASSETS, "textures", "gui", "unit_head", "corpse_wagon_head.png"))
    print("ok", sum(len(v) for v in cubes.values()), "cubes", len(order), "parts")


main()
