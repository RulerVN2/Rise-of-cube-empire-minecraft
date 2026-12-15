package com.aoe2mod.client;

/** SINH TỰ ĐỘNG bởi tools/gen_grave_hauler.py (dữ liệu: tools/art_horde/grave_hauler/) - đừng sửa tay.
 *  Grave Hauler: Corpse Wagon của The Horde, biến tấu từ "Breakwall Catapult" của @yair (CC BY), xem CREDITS.md.
 *  Mỗi quad = 4 đỉnh (x, y, z, u, v) + pháp tuyến (nx, ny, nz) = 23 số; toạ độ pixel của không gian model (y xuống), đỉnh tính theo PIVOT_* của từng phần. Texture 512x512. */
final class GraveHaulerQuads {
    private GraveHaulerQuads() {}

    static final int TEX = 512;
    static final float[] PIVOT_FRAME = {0F, 19.1293F, 0F};
    static final float[] PIVOT_WHLR0 = {8.7F, 19.1293F, -10.2F};
    static final float[] PIVOT_WHLR1 = {8.7F, 19.1293F, 10.2F};
    static final float[] PIVOT_WHLL0 = {-8.7F, 19.1293F, -10.2F};
    static final float[] PIVOT_WHLL1 = {-8.7F, 19.1293F, 10.2F};
    static final float[] PIVOT_WINCH = {0F, 17.9293F, 9F};
    static final float[] PIVOT_ARM = {0F, 16.7293F, -1.8F};
    static final float[] PIVOT_BUCKET = {0F, -3.6707F, 13.8F};
    static final float[] PIVOT_BOULDER = {0F, -6.0707F, 16.2F};

    /** Dữ liệu quad nằm trong assets/aoe2/models/grave_hauler_quads.bin (JVM giới hạn 64 KB bytecode mỗi phương thức nên không nhúng thành mảng Java): với mỗi phần theo thứ tự ['frame', 'whlR0', 'whlR1', 'whlL0', 'whlL1', 'winch', 'arm', 'bucket', 'boulder'], int số float rồi các float (big-endian). */
    private static final float[][] PARTS = load();

    private static float[][] load() {
        try (java.io.DataInputStream in = new java.io.DataInputStream(new java.io.BufferedInputStream(GraveHaulerQuads.class.getResourceAsStream("/assets/aoe2/models/grave_hauler_quads.bin")))) {
            float[][] out = new float[9][];
            for (int i = 0; i < out.length; i++) {
                out[i] = new float[in.readInt()];
                for (int j = 0; j < out[i].length; j++) out[i][j] = in.readFloat();
            }
            return out;
        } catch (java.io.IOException | NullPointerException e) {
            throw new IllegalStateException("grave_hauler_quads.bin is missing or corrupt", e);
        }
    }

    static final float[] FRAME = PARTS[0];
    static final float[] WHLR0 = PARTS[1];
    static final float[] WHLR1 = PARTS[2];
    static final float[] WHLL0 = PARTS[3];
    static final float[] WHLL1 = PARTS[4];
    static final float[] WINCH = PARTS[5];
    static final float[] ARM = PARTS[6];
    static final float[] BUCKET = PARTS[7];
    static final float[] BOULDER = PARTS[8];
}
