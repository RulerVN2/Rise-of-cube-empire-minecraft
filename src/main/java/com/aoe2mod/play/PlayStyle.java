package com.aoe2mod.play;

/**
 * Hai cách chơi, đặt cho cả thế giới (lệnh /aoe2 style):
 * ADVENTURE = phiêu lưu: thẻ triệu hồi + trứng, đi cùng lính, bấm từng lính.
 * RTS = chiến lược: không dùng thẻ, lính được huấn luyện ở công trình bằng tài nguyên, điều khiển bằng chế độ chỉ huy (phím G).
 */
public enum PlayStyle {
    ADVENTURE("adventure"), RTS("rts");

    public final String key;

    PlayStyle(String key) { this.key = key; }

    public static PlayStyle byOrdinal(int i) {
        PlayStyle[] v = values();
        return v[Math.floorMod(i, v.length)];
    }

    /** Giá trị client đang biết (server gửi khi vào thế giới và mỗi khi đổi). */
    public static PlayStyle client = ADVENTURE;
}
