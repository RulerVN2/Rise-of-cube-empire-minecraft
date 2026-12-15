package com.aoe2mod.world;

import java.util.List;

/**
 * Ảnh xem trước map Arabia nhìn từ trên xuống (thuần Java, không phụ thuộc Minecraft): cây, mỏ vàng/đá, bụi quả và khu xuất phát
 * lấy đúng từ ArabiaLayout theo seed (giống hệt trong game); độ cao đồi trong ảnh là giả (chỉ để tạo bóng cho đẹp).
 * Trả về mảng ARGB p*p; các khu xuất phát đánh dấu bằng ô vuông, tọa độ tâm ô lấy qua markerX/markerY.
 */
public final class ArabiaMapPreview {
    public static final int[] SPOT_COLOR = {0xFF2F6B2A, 0xFFFFD42A, 0xFF8A8A8A, 0xFFD23A5A};   // TREE, GOLD, STONE, BERRY
    public static final int SEA_DEEP = 0xFF2A5C9E, SEA_SHALLOW = 0xFF3F7FC4, BEACH = 0xFFD9C98A;
    public static final int MARKER = 0xFFF4F4F4, MARKER_EDGE = 0xFF202020;
    public static final int MARKER_R = 5;

    private ArabiaMapPreview() {}

    private static final ArabiaLayout.Noise HILLS = (x, z) -> 0.55 * (0.9 * Math.sin(x * 0.045 + 1) * Math.cos(z * 0.04) + 0.5 * Math.sin((x + z) * 0.03));
    private static final ArabiaLayout.Noise DETAIL = (x, z) -> 0.0;

    /** Toạ độ pixel (tâm) của khu xuất phát `slot` trong ảnh p x p. */
    public static int markerX(ArabiaLayout l, int slot, int p) { return toPx(l.startX(slot), l.size, p); }

    public static int markerY(ArabiaLayout l, int slot, int p) { return toPx(l.startZ(slot), l.size, p); }

    private static int toPx(int w, int size, int p) { return (int) Math.floor((w + size / 2.0) * p / size); }

    public static int[] render(ArabiaLayout l, long seed, int p) {
        int[] px = new int[p * p];
        int size = l.size, half = size / 2;
        for (int py = 0; py < p; py++) {
            for (int pxx = 0; pxx < p; pxx++) {
                int x = (int) Math.floor((pxx + 0.5) * size / p) - half, z = (int) Math.floor((py + 0.5) * size / p) - half;
                int h = l.height(x, z, HILLS, DETAIL);
                int rgb;
                if (h < ArabiaLayout.SEA) rgb = h < ArabiaLayout.SEA - 6 ? SEA_DEEP : SEA_SHALLOW;
                else if (h <= ArabiaLayout.SEA + 1) rgb = BEACH;
                else {
                    double t = Math.max(-1, Math.min(1, (h - l.baseY()) / 7.0));
                    int r = (int) (190 + 25 * t), g = (int) (172 + 22 * t), b = (int) (94 + 15 * t);
                    rgb = 0xFF000000 | (Math.min(255, r) << 16) | (Math.min(255, g) << 8) | Math.min(255, b);
                }
                px[py * p + pxx] = rgb | 0xFF000000;
            }
        }
        List<ArabiaLayout.Spot> spots = l.spots(seed, -half, -half, half, half);
        for (int pass = 0; pass < 2; pass++) {                       // cây trước, mỏ/quả đè lên sau
            for (ArabiaLayout.Spot s : spots) {
                boolean tree = s.kind() == ArabiaLayout.TREE;
                if (tree != (pass == 0)) continue;
                int cx = toPx(s.x(), size, p), cy = toPx(s.z(), size, p);
                int r = tree ? 0 : 1;                                // cây 1px, mỏ/quả 2x2
                for (int dx = 0; dx <= r; dx++) for (int dy = 0; dy <= r; dy++) put(px, p, cx + dx, cy + dy, SPOT_COLOR[s.kind()]);
            }
        }
        for (int i = 0; i < l.players; i++) {
            int cx = markerX(l, i, p), cy = markerY(l, i, p);
            for (int dx = -MARKER_R; dx <= MARKER_R; dx++) for (int dy = -MARKER_R; dy <= MARKER_R; dy++) {
                boolean edge = Math.abs(dx) == MARKER_R || Math.abs(dy) == MARKER_R;
                put(px, p, cx + dx, cy + dy, edge ? MARKER_EDGE : MARKER);
            }
        }
        for (int i = 0; i < p; i++) {                                // viền khung ảnh
            put(px, p, i, 0, MARKER_EDGE); put(px, p, i, p - 1, MARKER_EDGE);
            put(px, p, 0, i, MARKER_EDGE); put(px, p, p - 1, i, MARKER_EDGE);
        }
        return px;
    }

    private static void put(int[] px, int p, int x, int y, int argb) {
        if (x >= 0 && y >= 0 && x < p && y < p) px[y * p + x] = argb;
    }
}
