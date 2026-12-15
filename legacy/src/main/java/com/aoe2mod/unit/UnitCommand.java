package com.aoe2mod.unit;

/**
 * Lệnh của chủ: đi theo / giữ vị trí / tự do / tiến tới điểm tập kết (xong thì giữ vị trí).
 * Chuột phải bằng tay không chỉ xoay vòng FOLLOW → HOLD → WANDER; MOVE chỉ đặt từ bảng lệnh.
 */
public enum UnitCommand {
    FOLLOW("follow"), HOLD("hold"), WANDER("wander"), MOVE("move"),
    /** RTS: đứng chờ nhưng vẫn tự đuổi / đánh kẻ địch theo thế trận (mặc định của lính RTS, và sau khi tới điểm tập kết). HOLD thì đứng yên hẳn. */
    IDLE("idle");

    public final String key;

    UnitCommand(String key) { this.key = key; }

    public UnitCommand next() {
        return switch (this) {
            case FOLLOW -> HOLD;
            case HOLD -> WANDER;
            default -> FOLLOW;
        };
    }

    public static UnitCommand byOrdinal(int i) {
        UnitCommand[] v = values();
        return v[Math.floorMod(i, v.length)];
    }
}
