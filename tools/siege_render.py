"""Khung dựng model khối hộp kiểu Minecraft (ModelPart) cho vũ khí công thành, dùng chung cho:
  1) sinh code Java (client/SiegeModels.java) - cùng một dữ liệu nên hình xem trước = hình trong game (trừ ánh sáng),
  2) render xem trước bằng bộ rasterizer phần mềm (numpy) với đúng texture, và vẽ biểu tượng 32x32.
Quy ước: toạ độ nhập theo px, y TÍNH LÊN TRÊN từ mặt đất (với part gốc) / từ trục part; z âm = phía trước.
Góc xoay (rad) theo Minecraft: R = Rz*Ry*Rx trên toạ độ MC (y hướng xuống): xRot dương làm đầu -z cúi xuống, đỉnh trục +y(lên) ngả về -z."""
import math
import numpy as np

REGION = {"wood": 0, "iron": 64, "rope": 96, "stone": 112, "bronze": 128, "cloth": 184, "dark": 200}
TEX_W, TEX_H = 128, 216


class Model:
    def __init__(self, mid):
        self.id = mid
        self.parts = []          # dict(name, parent, at, rot, cubes)
        self._idx = {}

    def part(self, name, parent=None, at=(0, 0, 0), rot=(0, 0, 0)):
        assert name not in self._idx, name
        self._idx[name] = len(self.parts)
        self.parts.append(dict(name=name, parent=parent, at=at, rot=rot, cubes=[]))
        return name

    REG_H = {"wood": 64, "iron": 32, "rope": 16, "stone": 16, "bronze": 56, "cloth": 16, "dark": 16}

    def cube(self, part, region, x, y, z, w, h, d):
        """Tự chia nhỏ khối nếu UV (2d+2w rộng, d+h cao) vượt vùng texture của vật liệu."""
        H = self.REG_H[region]
        if 2 * d + 2 * w > 127.5 or d + h > H + 1e-6:
            if d >= w and d >= h:
                self.cube(part, region, x, y, z, w, h, d / 2); self.cube(part, region, x, y, z + d / 2, w, h, d / 2)
            elif w >= h:
                self.cube(part, region, x, y, z, w / 2, h, d); self.cube(part, region, x + w / 2, y, z, w / 2, h, d)
            else:
                self.cube(part, region, x, y, z, w, h / 2, d); self.cube(part, region, x, y + h / 2, z, w, h / 2, d)
            return
        self.parts[self._idx[part]]["cubes"].append((region, x, y, z, w, h, d))

    def count(self):
        return len(self.parts), sum(len(p["cubes"]) for p in self.parts)


# ------------------------------------------------------------------ Java
def java_layer(m):
    L = ["    private static LayerDefinition " + m.id + "() {",
         "        MeshDefinition mesh = new MeshDefinition();",
         "        PartDefinition root = mesh.getRoot();"]
    var = {}
    for i, p in enumerate(m.parts):
        v = "p" + str(i)
        var[p["name"]] = v
        cl = "CubeListBuilder.create()"
        for (reg, x, y, z, w, h, d) in p["cubes"]:
            cl += f".texOffs(0, {REGION[reg]}).addBox({x:g}F, {-(y + h):g}F, {z:g}F, {w:g}F, {h:g}F, {d:g}F)"
        ax, ay, az = p["at"]
        mcy = (24 - ay) if p["parent"] is None else -ay
        rx, ry, rz = p["rot"]
        pose = f"PartPose.offsetAndRotation({ax:g}F, {mcy:g}F, {az:g}F, {rx:g}F, {ry:g}F, {rz:g}F)" if (rx or ry or rz) else f"PartPose.offset({ax:g}F, {mcy:g}F, {az:g}F)"
        parent = "root" if p["parent"] is None else var[p["parent"]]
        L.append(f'        PartDefinition {v} = {parent}.addOrReplaceChild("{p["name"]}", {cl}, {pose});')
    L.append(f"        return LayerDefinition.create(mesh, {TEX_W}, {TEX_H});")
    L.append("    }")
    return "\n".join(L)


def java_file(models):
    body = "\n\n".join(java_layer(m) for m in models)
    cases = "\n".join(f'            case "{m.id}" -> {m.id}();' for m in models)
    ids = ", ".join(f'"{m.id}"' for m in models)

    def names(m, pre):
        return ", ".join(f'"{p["name"]}"' for p in m.parts if p["parent"] is None and p["name"].startswith(pre))
    wcases = "\n".join(f'            case "{m.id}" -> new String[]{{{names(m, "wheel_")}}};' for m in models)
    ccases = "\n".join(f'            case "{m.id}" -> new String[]{{{names(m, "cloth_")}}};' for m in models)
    return f'''package com.aoe2mod.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** SINH TỰ ĐỘNG bởi tools/gen_siege_art.py (dữ liệu: tools/siege_models.py) - đừng sửa tay. Hình dạng 9 vũ khí công thành. */
public final class SiegeModels {{
    private SiegeModels() {{}}

    public static LayerDefinition create(String id) {{
        return switch (id) {{
{cases}
            case "mounted_catapult" -> MountedCatapult.layer();
            case "corpse_wagon" -> CorpseWagon.layer();
            default -> throw new IllegalArgumentException(id);
        }};
    }}

    /** Tên các part gốc (bánh xe wheel_* / wheel_s_* nhỏ, vải cloth_*) để SiegeModel biết cái nào cần quay / nhuộm. */
    public static String[] wheels(String id) {{
        return switch (id) {{
{wcases}
            case "corpse_wagon" -> CorpseWagon.WHEELS;
            default -> new String[0];
        }};
    }}

    public static String[] cloth(String id) {{
        return switch (id) {{
{ccases}
            case "mounted_catapult" -> MountedCatapult.CLOTH;
            case "corpse_wagon" -> CorpseWagon.CLOTH;
            default -> new String[0];
        }};
    }}

    public static final String[] IDS = {{{ids}, "mounted_catapult", "corpse_wagon"}};

{body}
}}
'''


# ------------------------------------------------------------------ rasterizer
def _rot(rx, ry, rz):
    cx, sx, cy, sy, cz, sz = math.cos(rx), math.sin(rx), math.cos(ry), math.sin(ry), math.cos(rz), math.sin(rz)
    Rx = np.array([[1, 0, 0], [0, cx, -sx], [0, sx, cx]])
    Ry = np.array([[cy, 0, sy], [0, 1, 0], [-sy, 0, cy]])
    Rz = np.array([[cz, -sz, 0], [sz, cz, 0], [0, 0, 1]])
    return Rz @ Ry @ Rx


def _faces(m, pose=None, tint=None):
    """Danh sách mặt: (4 đỉnh thế giới [x, yUp, z], rect texture, hệ số tối, region)."""
    pose = pose or {}
    mats = {}
    out = []
    for p in m.parts:
        ax, ay, az = p["at"]
        mcy = (24 - ay) if p["parent"] is None else -ay
        extra = pose.get(p["name"], (0, 0, 0))
        R = _rot(p["rot"][0] + extra[0], p["rot"][1] + extra[1], p["rot"][2] + extra[2])
        off = np.array([ax, mcy, az], dtype=float)
        if len(extra) > 3:
            off = off + np.array(extra[3:6])
        if p["parent"] is None:
            Rw, Tw = R, off
        else:
            Rp, Tp = mats[p["parent"]]
            Rw, Tw = Rp @ R, Rp @ off + Tp
        mats[p["name"]] = (Rw, Tw)
        for (reg, x, y, z, w, h, d) in p["cubes"]:
            x0, x1, y0, y1, z0, z1 = x, x + w, -(y + h), -y, z, z + d
            v = {k: np.array(c, float) for k, c in {
                "000": (x0, y0, z0), "100": (x1, y0, z0), "010": (x0, y1, z0), "110": (x1, y1, z0),
                "001": (x0, y0, z1), "101": (x1, y0, z1), "011": (x0, y1, z1), "111": (x1, y1, z1)}.items()}
            u0, v0 = 0, REGION[reg]
            # (tên, 4 đỉnh (gốc, +U, +U+V, +V), rect texture)
            faces = [
                ("front", ("100", "000", "010", "110"), (u0 + d, v0 + d, w, h)),           # -z
                ("back", ("001", "101", "111", "011"), (u0 + 2 * d + w, v0 + d, w, h)),   # +z
                ("right", ("000", "001", "011", "010"), (u0, v0 + d, d, h)),              # -x
                ("left", ("101", "100", "110", "111"), (u0 + d + w, v0 + d, d, h)),       # +x
                ("top", ("100", "101", "001", "000"), (u0 + d, v0, w, d)),                # y_mc nhỏ = phía trên
                ("bottom", ("010", "011", "111", "110"), (u0 + d + w, v0, w, d)),
            ]
            ctr = Rw @ np.array([(x0 + x1) / 2, (y0 + y1) / 2, (z0 + z1) / 2]) + Tw
            for name, ks, rect in faces:
                pts = np.array([Rw @ v[k] + Tw for k in ks])
                pts[:, 1] = 24 - pts[:, 1]
                out.append((pts, rect, reg, p["name"], np.array([ctr[0], 24 - ctr[1], ctr[2]])))
    return out


def render(m, tex, size=(520, 420), yaw=-35.0, pitch=26.0, scale=None, pose=None, tint=(0.72, 0.18, 0.14), bg=None, hide=()):
    """Trả về ảnh RGBA. yaw: độ quay quanh trục dọc (0 = nhìn từ phía trước -z). tint: màu vải đội."""
    W, H = size
    T = np.array(tex.convert("RGBA"), dtype=np.uint8)
    yawr, pr = math.radians(yaw), math.radians(pitch)
    c, s = math.cos(yawr), math.sin(yawr)
    cp, sp = math.cos(pr), math.sin(pr)
    faces = _faces(m, pose)
    if scale is None:   # tự vừa khung
        allp = np.concatenate([f[0] for f in faces])
        X, Y, Z = allp[:, 0], allp[:, 1], allp[:, 2]
        x1 = X * c - Z * s
        y2 = Y * cp + (X * s + Z * c) * sp
        scale = min(W * 0.86 / max(1e-6, x1.max() - x1.min()), H * 0.86 / max(1e-6, y2.max() - y2.min()))
        ox, oy = (x1.max() + x1.min()) / 2, (y2.max() + y2.min()) / 2
    else:
        ox = oy = 0.0
    zbuf = np.full((H, W), 1e9)
    img = np.zeros((H, W, 4), dtype=np.float32)
    cx, cy = W / 2 - ox * scale, (H * 0.68 if ox == 0 and oy == 0 else H / 2) + oy * scale
    Lv = np.array([-0.45, 0.85, -0.55]); Lv /= np.linalg.norm(Lv)

    def proj(P):
        X, Y, Z = P[:, 0], P[:, 1], P[:, 2]
        x1 = X * c - Z * s
        z1 = X * s + Z * c
        y2 = Y * cp + z1 * sp
        dep = z1 * cp - Y * sp
        return np.stack([cx + x1 * scale, cy - y2 * scale], 1), dep

    for pts, rect, reg, pname, ctr in faces:
        if pname in hide:
            continue
        A3, B3 = pts[1] - pts[0], pts[3] - pts[0]
        n = np.cross(A3, B3)
        ln = np.linalg.norm(n)
        if ln < 1e-9:
            continue
        n = n / ln
        if np.dot(n, pts[0] - ctr) < 0:
            n = -n
        shade = 0.46 + 0.54 * max(0.0, float(np.dot(n, Lv)))
        scr, dep = proj(pts)
        # chỉ vẽ mặt hướng về camera
        view = np.array([-s * cp * 0 + 0, 0, 0])
        A, B = scr[1] - scr[0], scr[3] - scr[0]
        det = A[0] * B[1] - A[1] * B[0]
        if abs(det) < 1e-6:
            continue
        minx, maxx = int(max(0, math.floor(scr[:, 0].min()))), int(min(W - 1, math.ceil(scr[:, 0].max())))
        miny, maxy = int(max(0, math.floor(scr[:, 1].min()))), int(min(H - 1, math.ceil(scr[:, 1].max())))
        if minx > maxx or miny > maxy:
            continue
        xs, ys = np.meshgrid(np.arange(minx, maxx + 1) + 0.5, np.arange(miny, maxy + 1) + 0.5)
        dx, dy = xs - scr[0, 0], ys - scr[0, 1]
        u = (dx * B[1] - dy * B[0]) / det
        v = (A[0] * dy - A[1] * dx) / det
        mask = (u >= 0) & (u < 1) & (v >= 0) & (v < 1)
        if not mask.any():
            continue
        d0 = dep[0] + u * (dep[1] - dep[0]) + v * (dep[3] - dep[0])
        tx, ty, tw, th = rect
        px = np.clip((tx + np.floor(u * tw)).astype(int), 0, TEX_W - 1)
        py = np.clip((ty + np.floor(v * th)).astype(int), 0, TEX_H - 1)
        col = T[py, px].astype(np.float32)
        if reg == "cloth":
            col[..., 0] *= tint[0]; col[..., 1] *= tint[1]; col[..., 2] *= tint[2]
        col[..., :3] *= shade
        sub = zbuf[miny:maxy + 1, minx:maxx + 1]
        take = mask & (d0 < sub) & (col[..., 3] > 8)
        sub[take] = d0[take]
        reg_img = img[miny:maxy + 1, minx:maxx + 1]
        reg_img[take] = col[take]
    out = Image_from(img, bg)
    return out


def Image_from(img, bg=None):
    from PIL import Image, ImageDraw
    im = Image.fromarray(np.clip(img, 0, 255).astype(np.uint8), "RGBA")
    if bg is not None:
        base = Image.new("RGBA", im.size, bg)
        base.alpha_composite(im)
        return base
    return im
