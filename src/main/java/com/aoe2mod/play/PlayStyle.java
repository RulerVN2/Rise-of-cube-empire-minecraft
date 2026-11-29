package com.aoe2mod.play;

/**
 * Cách chơi duy nhất còn lại: RTS = chiến lược (lính được huấn luyện ở công trình bằng tài nguyên, điều khiển bằng chế độ chỉ huy, phím G).
 * v507: đã bỏ chế độ Adventure (thẻ triệu hồi + trứng). Giữ enum một giá trị để mã cũ vẫn so sánh được và dữ liệu thế giới cũ vẫn đọc được.
 */
public enum PlayStyle {
    RTS("rts");

    public final String key;

    PlayStyle(String key) { this.key = key; }

    public static PlayStyle byOrdinal(int i) {
        PlayStyle[] v = values();
        return v[Math.floorMod(i, v.length)];
    }

    /** Giá trị client đang biết (server gửi khi vào thế giới và mỗi khi đổi). */
    public static PlayStyle client = RTS;
}
