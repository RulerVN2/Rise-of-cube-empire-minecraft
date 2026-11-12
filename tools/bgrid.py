"""Lưới khối dùng chung cho các generator công trình."""


class Grid:
    def __init__(self, w, h, d):
        self.w, self.h, self.d = w, h, d
        self.b = {}

    def set(self, x, y, z, block):
        assert 0 <= x < self.w and -1 <= y < self.h and 0 <= z < self.d, (x, y, z)
        self.b[(x, y, z)] = block

    def fill(self, x0, y0, z0, x1, y1, z1, block):
        for x in range(x0, x1 + 1):
            for y in range(y0, y1 + 1):
                for z in range(z0, z1 + 1):
                    self.set(x, y, z, block)


def drop_layer(g, y_drop):
    """Bỏ nguyên một lớp ngang y_drop của lưới (mọi khối ở các lớp trên tụt xuống 1), làm công trình thấp đi 1 block; trả về Grid mới cao h-1."""
    out = Grid(g.w, g.h - 1, g.d)
    for (x, y, z), blk in g.b.items():
        if y == y_drop:
            continue
        out.b[(x, y - 1 if y > y_drop else y, z)] = blk
    return out


def stairs(block, facing, half="bottom"):
    return f"minecraft:{block}[facing={facing},half={half},shape=straight]"


def shrink(g, w, h, d, thresh=0.34, keep_floor=True):
    """Thu nhỏ một công trình bằng cách lấy mẫu theo khối: mỗi ô của lưới mới đại diện cho một hộp ô của lưới cũ,
    chọn khối phổ biến nhất (bỏ qua không khí); ô đủ đặc mới giữ lại. Tâm (lõi) vẫn ở giữa. Trả về Grid mới cỡ (w, h, d)."""
    out = Grid(w, h, d)
    sx, sh, sz = g.w / w, g.h / h, g.d / d
    for x in range(w):
        x0, x1 = int(round(x * sx)), max(int(round(x * sx)) + 1, int(round((x + 1) * sx)))
        for z in range(d):
            z0, z1 = int(round(z * sz)), max(int(round(z * sz)) + 1, int(round((z + 1) * sz)))
            for y in range(-1, h):
                if y == -1:
                    ys = [-1]
                else:
                    y0 = int(round(y * sh))
                    ys = range(y0, max(y0 + 1, int(round((y + 1) * sh))))
                cnt = {}
                vol = 0
                for xx in range(x0, min(x1, g.w)):
                    for zz in range(z0, min(z1, g.d)):
                        for yy in ys:
                            vol += 1
                            blk = g.b.get((xx, yy, zz))
                            if blk is not None:
                                cnt[blk] = cnt.get(blk, 0) + 1
                if not cnt:
                    continue
                tot = sum(cnt.values())
                need = 0.0 if y == -1 else thresh
                if vol and tot / vol >= need:
                    # khối đặc (không phải cửa/hàng rào mảnh) được ưu tiên khi hòa
                    best = max(cnt.items(), key=lambda kv: (kv[1], "stairs" not in kv[0] and "slab" not in kv[0], kv[0]))[0]
                    out.set(x, y, z, best)
    return out
