#!/usr/bin/env python3
"""Nhập model Wagon Cannon (Mr.Chilly, Sketchfab "Minecraft - Wagon Cannon (Free)") -> client/WagonCannon.java + textures/entity/wagon_cannon.png.
Nguồn: tools/art_human/wagon_cannon/wagon_cannon.bbmodel (Blockbench, box UV 128x128). Dùng làm model của Bombard Cannon (Human).
Chuyển hệ: Blockbench y-up px, trước là -z -> ModelPart: pivot y = -y (part gốc +24), cube y = -(to_y - origin_y), góc X/Z đổi dấu, Y giữ (như gen_corpse_wagon.py).
Part gốc có tên đặc biệt cho SiegeModel: wheel_l / wheel_r (quay theo quãng đường), recoil (nòng pháo giật lùi lúc bắn); phần còn lại là "base" đứng yên.
Cha con trong từng nhóm giữ nguyên; cube có góc riêng thành part con riêng. Không làm tròn kích thước."""
import json, os, shutil

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SRC = os.path.join(ROOT, "tools", "art_human", "wagon_cannon")
JAVA = os.path.join(ROOT, "src", "main", "java", "com", "aoe2mod", "client", "WagonCannon.java")
ASSETS = os.path.join(ROOT, "src", "main", "resources", "assets", "aoe2")


def f(v):
    v = round(v, 4)
    return ("%g" % (0.0 if v == 0 else v)) + "F"


def main():
    d = json.load(open(os.path.join(SRC, "wagon_cannon.bbmodel"), encoding="utf-8"))
    els = {e["uuid"]: e for e in d["elements"]}
    lines = []
    counter = [0]

    def pose(origin, parent_origin, rot):
        ox, oy, oz = origin
        if parent_origin is None:
            px, py, pz, dy = ox, 24 - oy, oz, 0
        else:
            px, py, pz = ox - parent_origin[0], -(oy - parent_origin[1]), oz - parent_origin[2]
        rx, ry, rz = rot or (0, 0, 0)
        if abs(rx) > 1e-4 or abs(ry) > 1e-4 or abs(rz) > 1e-4:
            import math
            r = lambda a: math.radians(a)
            return f"PartPose.offsetAndRotation({f(px)}, {f(py)}, {f(pz)}, {f(-r(rx))}, {f(r(ry))}, {f(-r(rz))})"
        return f"PartPose.offset({f(px)}, {f(py)}, {f(pz)})"

    def cube(e, origin):
        fx, fy, fz = e["from"]; tx, ty, tz = e["to"]
        u, v = e.get("uv_offset", [0, 0])
        w, h, dd = tx - fx, ty - fy, tz - fz
        return f".texOffs({int(u)}, {int(v)}).addBox({f(fx - origin[0])}, {f(-(ty - origin[1]))}, {f(fz - origin[2])}, {f(w)}, {f(h)}, {f(dd)})"

    def emit(name, group_origin, group_rot, children, parent_var, parent_origin):
        """Sinh một part cho nhóm; trả về biến Java."""
        counter[0] += 1
        var = f"p{counter[0]}_{name}"
        cl, extra = "CubeListBuilder.create()", []
        for ch in children:
            if isinstance(ch, str):
                e = els[ch]
                rot = e.get("rotation") or [0, 0, 0]
                if any(abs(x) > 1e-4 for x in rot):
                    extra.append(e)
                else:
                    cl += cube(e, group_origin)
        lines.append(f'        PartDefinition {var} = {parent_var}.addOrReplaceChild("{name}", {cl}, {pose(group_origin, parent_origin, group_rot)});')
        for e in extra:
            counter[0] += 1
            ev = f"p{counter[0]}_cube"
            o = e["origin"]
            c2 = "CubeListBuilder.create()" + cube(e, o)
            lines.append(f'        PartDefinition {ev} = {var}.addOrReplaceChild("rot_{counter[0]}", {c2}, {pose(o, group_origin, e["rotation"])});')
        for ch in children:
            if not isinstance(ch, str):
                emit(ch["name"], ch["origin"], ch.get("rotation"), ch["children"], var, group_origin)
        return var

    def find(nodes, name):
        for n in nodes:
            if isinstance(n, dict):
                if n["name"] == name:
                    return n
                r = find(n["children"], name)
                if r:
                    return r
        return None

    root_node = find(d["outliner"], "old_cannon")
    base = find(d["outliner"], "oc_base")
    cannon = find(d["outliner"], "oc_cannon")
    lw, rw = find(d["outliner"], "wheels_leftwheel"), find(d["outliner"], "wheels_rightwheel")
    for n, nm in ((base, "oc_base"), (cannon, "oc_cannon"), (lw, "left wheel"), (rw, "right wheel")):
        assert n is not None, nm
    emit("base", base["origin"], base.get("rotation"), base["children"], "root", None)
    emit("recoil", cannon["origin"], cannon.get("rotation"), cannon["children"], "root", None)
    emit("wheel_l", lw["origin"], lw.get("rotation"), lw["children"], "root", None)
    emit("wheel_r", rw["origin"], rw.get("rotation"), rw["children"], "root", None)
    ncubes = len(d["elements"])
    src = f'''package com.aoe2mod.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** SINH TỰ ĐỘNG bởi tools/gen_wagon_cannon.py (dữ liệu: tools/art_human/wagon_cannon/, {ncubes} cube) - đừng sửa tay.
 *  Wagon Cannon của Mr.Chilly (Sketchfab, tải miễn phí theo lời tác giả): model của Bombard Cannon (Human). */
public final class WagonCannon {{
    private WagonCannon() {{}}

    public static LayerDefinition layer() {{
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
{chr(10).join(lines)}
        return LayerDefinition.create(mesh, 128, 128);
    }}
}}
'''
    open(JAVA, "w", encoding="utf-8", newline="\n").write(src)
    shutil.copy(os.path.join(SRC, "wagon_cannon_128x128.png"), os.path.join(ASSETS, "textures", "entity", "wagon_cannon.png"))
    print("ok", ncubes, "cubes", len(lines), "parts")


main()
