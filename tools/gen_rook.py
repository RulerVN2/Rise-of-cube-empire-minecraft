#!/usr/bin/env python3
"""v939: Mounted Catapult "Rook" (Illager, GPT, tools/art_nomad/mounted_catapult_rook/Rook.bbmodel) -> assets/aoe2/models/entity/mounted_catapult_rook.json + textures/entity/mounted_catapult_rook.png.
Bỏ khỏi bản chạy trong game: HORSE_PREVIEW_ONLY (ngựa mẫu, game vẽ ngựa vanilla riêng trong MountedCatapultRenderer) và flight / wake* (vệt bay của đá, game có đạn riêng).
Còn lại: coach (thân, cần ném sweep, đá stone, cờ pennant), wheel_west / wheel_east, dust* / fleck* (bụi và mảnh vụn lúc bắn). Màu đội = chín texture cùng UV, chép sẵn
trong textures/entity/mounted_catapult_rook_<màu>.png. Dùng: python3 tools/gen_rook.py"""
import json, os, subprocess, sys, tempfile

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SRC = os.path.join(ROOT, "tools", "art_nomad", "mounted_catapult_rook", "Rook.bbmodel")


def drop(name):
    return name == "HORSE_PREVIEW_ONLY" or name == "flight" or name.startswith("wake")


def prune(nodes):
    out = []
    for n in nodes:
        if isinstance(n, dict):
            if drop(n["name"]):
                continue
            n["children"] = prune(n["children"])
        out.append(n)
    return out


def main():
    d = json.load(open(SRC, encoding="utf-8"))
    d["outliner"] = prune(d["outliner"])
    # Rook uses Blockbench animator channels, not raw object-space XYZ.
    # Convert only these keys. Cube rest rotations are already right-handed.
    def ids(nodes):
        for node in nodes:
            if isinstance(node, dict):
                yield node["uuid"]
                yield from ids(node["children"])
    kept = set(ids(d["outliner"]))
    for clip in d["animations"]:
        clip["animators"] = {k: v for k, v in clip["animators"].items() if k in kept}
        for track in clip["animators"].values():
            for key in track["keyframes"]:
                axes = {"rotation": "xy", "position": "x"}.get(key["channel"], "")
                for point in key["data_points"]:
                    for axis in axes:
                        point[axis] = str(-float(point[axis]))
    with tempfile.TemporaryDirectory() as t:
        tmp = os.path.join(t, "Rook_clean.bbmodel")
        json.dump(d, open(tmp, "w"))
        subprocess.check_call([sys.executable, os.path.join(ROOT, "tools", "gen_bbmodel_entity.py"), "mounted_catapult_rook", tmp])


main()
