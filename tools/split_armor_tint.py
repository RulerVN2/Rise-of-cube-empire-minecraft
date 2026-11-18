#!/usr/bin/env python3
"""Tách giáp ChatGPT (art_override/<bộ>_layer_N.png + _overlay.png đã gộp lại) thành lớp vải nhuộm màu đội (base, xám ~215) và lớp giữ nguyên màu (overlay).
Vải = pixel xám, nhẵn (ít nhiễu), sáng; lọc median + bỏ vệt nhỏ để thép / giáp xích không bị nhuộm lốm đốm. Bộ có thân không nhuộm thì không tách."""
import os, sys
import numpy as np
from PIL import Image, ImageFilter
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
import aoe2_sets as s
D = os.path.join(HERE, "art_override") + os.sep
METAL = ("cuirass", "plates", "lamellar", "pauldron_steel", "skirt_mail", "tassets", "gorget", "mail_collar")


def box(a, r):
    p = np.pad(a.astype(np.float64), r, mode="edge")
    out = np.zeros_like(a, dtype=np.float64)
    n = 2 * r + 1
    for dy in range(n):
        for dx in range(n):
            out += p[dy:dy + a.shape[0], dx:dx + a.shape[1]]
    return out / (n * n)


SRC = sys.argv[1] if len(sys.argv) > 1 else ""      # thư mục ảnh gốc 1024x512 của ChatGPT (armor/<bộ>_layer_N.png)


def down(path, f):
    a = np.asarray(Image.open(path).convert("RGB")).astype(np.float32)
    mag = (a[..., 0] > 230) & (a[..., 1] < 40) & (a[..., 2] > 230)
    al = (~mag).astype(np.float32)
    h, w = al.shape; sh, sw = h // f, w // f
    def bx(v): return v.reshape(sh, f, sw, f, *v.shape[2:]).mean(axis=(1, 3))
    A = bx(al); C = bx(a * al[..., None]) / np.maximum(A[..., None], 1e-6)
    out = np.zeros((sh, sw, 4), np.uint8); m = A > 0.5
    out[..., :3] = np.clip(C, 0, 255).astype(np.uint8); out[..., 3] = np.where(m, 255, 0); out[~m, :3] = 0
    return out


def run():
    for x in s.SETS:
        name = x["id"]
        c = x["chest"]
        tint = c.get("body") == "tint"
        metal = c.get("sleeves") == "mail" or any(c.get(k) for k in METAL)
        for L in (1, 2):
            full = down(os.path.join(SRC, f"{name}_layer_{L}.png"), 8)
            mask = np.zeros(full.shape[:2], bool)
            if tint:
                rgb = full[..., :3].astype(float)
                lum = rgb.mean(2)
                sat = rgb.max(2) - rgb.min(2)
                m1 = box(lum, 1); sd = np.sqrt(np.maximum(box(lum * lum, 1) - m1 * m1, 0))
                lo = 130
                mask = (full[..., 3] > 0) & (sat < 14) & (lum >= lo) & (sd < 26)
                mi = Image.fromarray((mask * 255).astype(np.uint8)).filter(ImageFilter.MedianFilter(5))
                mask = np.asarray(mi) > 127
                mask &= full[..., 3] > 0
                if L == 1:
                    mask[:32, :64] = False
            base = np.zeros_like(full); ov = full.copy()
            if mask.any():
                g = full[mask][:, :3].astype(float)
                k = 215 / max(g.mean(), 1)
                base[mask, :3] = np.clip(g * k, 0, 255).astype(np.uint8); base[mask, 3] = 255
                if metal:                      # thép / giáp xích: giữ 60% màu thật, 40% ánh màu đội (đồng nhất theo vùng, không lốm đốm)
                    ov[mask, 3] = 150
                else:
                    ov[mask] = 0
            Image.fromarray(base).save(D + f"{name}_layer_{L}.png"); Image.fromarray(ov).save(D + f"{name}_layer_{L}_overlay.png")


if __name__ == "__main__":
    run()
