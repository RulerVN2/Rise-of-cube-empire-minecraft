"""Preview the berry bush block model (JSON elements list) with a numpy rasterizer. Use: python3 bush_preview.py out.png"""
import sys, os, math, json
import numpy as np
from PIL import Image
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import gen_economy as ge

def tex_arr(im): return np.array(im.convert("RGBA"), dtype=np.uint8)

def render(model, texmap, size=(520, 420), yaw=35, pitch=32, scale=15.0, bg=(150, 190, 120, 255)):
    W, H = size
    img = np.zeros((H, W, 4), np.float32); zb = np.full((H, W), 1e9)
    yr, pr = math.radians(yaw), math.radians(pitch)
    c, s, cp, sp = math.cos(yr), math.sin(yr), math.cos(pr), math.sin(pr)
    L = np.array([-0.45, 0.85, -0.55]); L /= np.linalg.norm(L)
    cx, cy = W / 2, H * 0.78
    def proj(P):
        X, Y, Z = P[:, 0] - 8, P[:, 1], P[:, 2] - 8
        x1 = X * c - Z * s; z1 = X * s + Z * c
        return np.stack([cx + x1 * scale, cy - (Y * cp + z1 * sp) * scale], 1), z1 * cp - Y * sp
    # grass floor
    for e in model["elements"]:
        (x0, y0, z0), (x1, y1, z1) = e["from"], e["to"]
        V = {"000": (x0, y0, z0), "100": (x1, y0, z0), "010": (x0, y1, z0), "110": (x1, y1, z0),
             "001": (x0, y0, z1), "101": (x1, y0, z1), "011": (x0, y1, z1), "111": (x1, y1, z1)}
        F = {"north": ("100", "000", "010", "110"), "south": ("001", "101", "111", "011"), "west": ("000", "001", "011", "010"),
             "east": ("101", "100", "110", "111"), "up": ("010", "011", "111", "110"), "down": ("000", "100", "101", "001")}
        for fn, face in e["faces"].items():
            pts = np.array([V[k] for k in F[fn]], float)
            T = tex_arr(texmap[face["texture"][1:]]); u0, v0, u1, v1 = face["uv"]
            n = {"north": (0, 0, -1), "south": (0, 0, 1), "west": (-1, 0, 0), "east": (1, 0, 0), "up": (0, 1, 0), "down": (0, -1, 0)}[fn]
            shade = 0.5 + 0.5 * max(0, float(np.dot(n, L)))
            scr, dep = proj(pts)
            A, B = scr[1] - scr[0], scr[3] - scr[0]; det = A[0] * B[1] - A[1] * B[0]
            if abs(det) < 1e-6: continue
            mnx, mxx = int(max(0, scr[:, 0].min())), int(min(W - 1, scr[:, 0].max() + 1)); mny, mxy = int(max(0, scr[:, 1].min())), int(min(H - 1, scr[:, 1].max() + 1))
            xs, ys = np.meshgrid(np.arange(mnx, mxx + 1) + .5, np.arange(mny, mxy + 1) + .5)
            dx, dy = xs - scr[0, 0], ys - scr[0, 1]
            u = (dx * B[1] - dy * B[0]) / det; v = (A[0] * dy - A[1] * dx) / det
            m = (u >= 0) & (u < 1) & (v >= 0) & (v < 1)
            d = dep[0] + u * (dep[1] - dep[0]) + v * (dep[3] - dep[0])
            tx = np.clip((u0 + u * (u1 - u0)).astype(int), 0, 15); ty = np.clip((v0 + v * (v1 - v0)).astype(int), 0, 15)
            col = T[ty, tx].astype(np.float32); col[..., :3] *= shade
            sub = zb[mny:mxy + 1, mnx:mxx + 1]; take = m & (d < sub) & (col[..., 3] > 8)
            sub[take] = d[take]; img[mny:mxy + 1, mnx:mxx + 1][take] = col[take]
    out = Image.fromarray(np.clip(img, 0, 255).astype(np.uint8), "RGBA")
    base = Image.new("RGBA", (W, H), bg)
    d = Image.new("RGBA", (W, H)); 
    base.alpha_composite(out); return base

if __name__ == "__main__":
    wood = Image.new("RGBA", (16, 16), (70, 50, 30, 255))
    tm = {"leaf": ge.leaf_tex(False), "fruit": ge.fruit_tex(), "wood": wood}
    tmd = {"leaf": ge.leaf_tex(True), "fruit": ge.fruit_tex(), "wood": wood}
    a = render(ge.bush_model(False), tm); b = render(ge.bush_model(True), tmd)
    ic = ge.bush_tex(True).resize((256, 256), Image.NEAREST); ic2 = ge.bush_tex(False).resize((256, 256), Image.NEAREST)
    sh = Image.new("RGBA", (1040 + 520, 420 + 0), (150, 190, 120, 255))
    sh.alpha_composite(a, (0, 0)); sh.alpha_composite(b, (520, 0)); sh.alpha_composite(ic, (1040, 0)); sh.alpha_composite(ic2, (1040 + 256, 0))
    sh.save(sys.argv[1])
