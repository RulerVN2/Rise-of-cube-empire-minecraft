package com.aoe2mod.world;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.GZIPInputStream;

/**
 * Map "RoN Arabia" (dựa theo bản fan-made "[Tribute] RoN Arabia", tác giả cho phép dùng tự do): dữ liệu đã nướng sẵn
 * (tools/ron_import/bake.py -> data/aoe2/maps/ron_arabia.bin): độ cao + mặt đất từng cột, cây vân sam, bãi bí ngô, mỏ vàng / đá, 4 khu xuất phát.
 * Thuần Java (không phụ thuộc Minecraft). Toạ độ đã dời về tâm 0: x, z trong [-151, 151].
 */
public final class RonMap {
    public static final int SIZE = 304;                       // kích thước map (cạnh border) dùng nhận biết biến thể này
    public static final int LOG = 0, LEAF = 1, GOLD = 2, STONE = 3, PUMPKIN = 4, GRASS = 5, START = 6;
    public static final int FLAT_Y = 72;

    /** Một vật đặt trong map: block ở (x, y, z). aux: khoảng cách lá (LEAF) hoặc số ô xuất phát (START). */
    public record Obj(int x, int z, int y, int type, int aux) {}

    private static RonMap instance;

    private final int span;
    private final byte[] groundY, surface;
    private final Map<Long, List<Obj>> byChunk = new HashMap<>();
    private final List<Obj> all = new ArrayList<>();
    private final int[][] starts = new int[4][2];

    private RonMap(int span, byte[] groundY, byte[] surface) {
        this.span = span;
        this.groundY = groundY;
        this.surface = surface;
    }

    public static synchronized RonMap get() {
        if (instance == null) instance = load();
        return instance;
    }

    private static RonMap load() {
        try (InputStream raw = RonMap.class.getResourceAsStream("/data/aoe2/maps/ron_arabia.bin")) {
            if (raw == null) throw new IOException("ron_arabia.bin missing");
            DataInputStream in = new DataInputStream(new GZIPInputStream(raw));
            byte[] magic = new byte[4];
            in.readFully(magic);
            int span = in.readInt();
            byte[] gy = new byte[span * span], sf = new byte[span * span];
            for (int i = 0; i < span * span; i++) { gy[i] = in.readByte(); sf[i] = in.readByte(); }
            RonMap m = new RonMap(span, gy, sf);
            int n = in.readInt();
            java.util.List<Obj> objs = new ArrayList<>();
            for (int i = 0; i < n; i++) {
                Obj o = new Obj(in.readShort(), in.readShort(), in.readShort(), in.readByte(), in.readByte());
                if (o.type == START) { m.starts[Math.floorMod(o.aux, 4)] = new int[]{o.x, o.z}; continue; }
                if (o.type == GOLD) continue;                              // vàng của bản gốc bỏ hết, đặt lại theo GOLD_SITES
                objs.add(o);
            }
            for (Obj o : objs) m.add(o);
            for (int[] c : GOLD_SITES) for (int[] d : GOLD_SHAPE) m.add(new Obj(c[0] + d[0], c[1] + d[1], m.ground(c[0] + d[0], c[1] + d[1]) + 1, GOLD, 0));
            return m;
        } catch (IOException e) {
            throw new IllegalStateException("Cannot load RoN Arabia map data", e);
        }
    }

    private void add(Obj o) {
        all.add(o);
        byChunk.computeIfAbsent(chunkKey(o.x >> 4, o.z >> 4), k -> new ArrayList<>()).add(o);
    }

    /** Hình một mỏ vàng (7 khối quanh tâm). */
    private static final int[][] GOLD_SHAPE = {{-1, -1}, {-1, 0}, {-1, 1}, {0, -1}, {0, 0}, {1, -1}, {1, 1}};
    /**
     * Mỏ vàng kiểu Warcraft 3: mỗi khu xuất phát có một mỏ chính nằm sau lưng căn cứ, cách ~16 block (đi ngắn, dễ bảo vệ), một mỏ "expansion"
     * cách 40 block phía trước (cần ra ngoài mới lấy được), rồi tám mỏ trung lập xếp thành bốn cặp đối xứng xoay 180° quanh tâm
     * (khu xuất phát cũng đối xứng 180°) ở giữa và hai sườn map. Đã kiểm trên dữ liệu: nền phẳng, không đè cây.
     */
    public static final int[][] GOLD_SITES = {
        {-42, -114}, {42, 114}, {-112, 50}, {112, -50},                    // mỏ chính: khu xuất phát 0, 1, 2, 3
        {-14, -70}, {14, 70}, {-70, 70}, {70, -70},                        // expansion: mỗi người một
        {-28, 28}, {28, -28}, {-84, -28}, {84, 28}, {28, -56}, {-28, 56}, {-112, -42}, {112, 42}   // trung lập
    };

    private static long chunkKey(int cx, int cz) { return ((long) cx << 32) ^ (cz & 0xFFFFFFFFL); }

    private int idx(int x, int z) {
        int h = span / 2;
        int ix = Math.max(-h, Math.min(h, x)) + h, iz = Math.max(-h, Math.min(h, z)) + h;
        return iz * span + ix;
    }

    /** Độ cao block mặt đất (block đặc cao nhất) tại (x, z); ngoài vùng dữ liệu lấy cột biên gần nhất. */
    public int ground(int x, int z) { return 70 + groundY[idx(x, z)]; }

    /** 0 = cát, 1 = cỏ, 2 = đất. */
    public int surface(int x, int z) { return surface[idx(x, z)]; }

    public List<Obj> inChunk(int cx, int cz) {
        List<Obj> l = byChunk.get(chunkKey(cx, cz));
        return l == null ? List.of() : l;
    }

    public List<Obj> all() { return all; }

    public int startX(int slot) { return starts[Math.floorMod(slot, 4)][0]; }

    public int startZ(int slot) { return starts[Math.floorMod(slot, 4)][1]; }
}
