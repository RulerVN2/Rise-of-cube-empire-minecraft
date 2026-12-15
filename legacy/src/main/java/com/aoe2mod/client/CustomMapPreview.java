package com.aoe2mod.client;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.Tag;

import java.io.DataInputStream;
import java.io.File;
import java.io.RandomAccessFile;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Ảnh xem trước nhìn từ trên xuống của một save Minecraft (Custom map): đọc trực tiếp các file region (.mca) của Overworld,
 * mỗi điểm ảnh lấy khối trên cùng của một cột. Chỉ hỗ trợ định dạng chunk 1.18+ (sections / block_states). Chạy ở luồng nền.
 */
public final class CustomMapPreview {
    private static final Pattern REGION = Pattern.compile("r\\.(-?\\d+)\\.(-?\\d+)\\.mca");
    private static final int VOID = 0xFF14110D;

    private CustomMapPreview() {}

    private static final class Section {
        int y; String[] palette; long[] data; int bits;
    }

    private static final class ChunkCols {
        final Section[] byY = new Section[24];          // y + 4 (-4..19)
    }

    /** Trả về ARGB px*px, hoặc null nếu save không có vùng nào / không đọc được. */
    public static int[] render(Path world, int px) {
        try {
            Path regionDir = world.resolve("region");
            if (!Files.isDirectory(regionDir)) return null;
            Map<Long, RandomAccessFile> files = new HashMap<>();
            int minCx = Integer.MAX_VALUE, maxCx = Integer.MIN_VALUE, minCz = Integer.MAX_VALUE, maxCz = Integer.MIN_VALUE;
            try (Stream<Path> st = Files.list(regionDir)) {
                for (Path f : (Iterable<Path>) st::iterator) {
                    Matcher m = REGION.matcher(f.getFileName().toString());
                    if (!m.matches() || Files.size(f) < 8192) continue;
                    int rx = Integer.parseInt(m.group(1)), rz = Integer.parseInt(m.group(2));
                    RandomAccessFile raf = new RandomAccessFile(f.toFile(), "r");
                    byte[] head = new byte[4096];
                    raf.readFully(head);
                    boolean any = false;
                    for (int i = 0; i < 1024; i++) {
                        int off = ((head[i * 4] & 255) << 16) | ((head[i * 4 + 1] & 255) << 8) | (head[i * 4 + 2] & 255);
                        if (off == 0) continue;
                        any = true;
                        int cx = rx * 32 + (i & 31), cz = rz * 32 + (i >> 5);
                        minCx = Math.min(minCx, cx); maxCx = Math.max(maxCx, cx);
                        minCz = Math.min(minCz, cz); maxCz = Math.max(maxCz, cz);
                    }
                    if (any) files.put(key(rx, rz), raf); else raf.close();
                }
            }
            if (files.isEmpty()) return null;
            double w = (maxCx - minCx + 1) * 16.0, h = (maxCz - minCz + 1) * 16.0;
            double scale = Math.max(1.0D, Math.max(w, h) / px);
            double offX = (px - w / scale) / 2.0D, offZ = (px - h / scale) / 2.0D;
            int[] out = new int[px * px];
            Map<Long, ChunkCols> cache = new LinkedHashMap<>(16, 0.75F, true) {
                @Override protected boolean removeEldestEntry(Map.Entry<Long, ChunkCols> e) { return size() > 96; }
            };
            for (int j = 0; j < px; j++) {
                for (int i = 0; i < px; i++) {
                    double fx = (i - offX) * scale, fz = (j - offZ) * scale;
                    if (fx < 0 || fz < 0 || fx >= w || fz >= h) { out[j * px + i] = VOID; continue; }
                    int wx = minCx * 16 + (int) fx, wz = minCz * 16 + (int) fz;
                    int cx = wx >> 4, cz = wz >> 4;
                    long ck = key(cx, cz);
                    ChunkCols cc = cache.get(ck);
                    if (cc == null && !cache.containsKey(ck)) {
                        cc = readChunk(files, cx, cz);
                        cache.put(ck, cc);
                    }
                    out[j * px + i] = cc == null ? VOID : colorAt(cc, wx & 15, wz & 15);
                }
            }
            for (RandomAccessFile r : files.values()) { try { r.close(); } catch (Exception ignored) { } }
            return out;
        } catch (Exception e) {
            return null;
        }
    }

    /** v945: ảnh nhìn từ trên xuống của một cửa sổ vuông (x0, z0, span block) trong save, px*px điểm ảnh ARGB; chỗ chưa có chunk = VOID. Chạy ở luồng nền. */
    public static int[] renderWindow(Path world, int x0, int z0, int span, int px) {
        Map<Long, RandomAccessFile> files = new HashMap<>();
        try {
            Path regionDir = world.resolve("region");
            if (!Files.isDirectory(regionDir)) return null;
            for (int rx = Math.floorDiv(x0 >> 4, 32); rx <= Math.floorDiv((x0 + span - 1) >> 4, 32); rx++)
                for (int rz = Math.floorDiv(z0 >> 4, 32); rz <= Math.floorDiv((z0 + span - 1) >> 4, 32); rz++) {
                    Path f = regionDir.resolve("r." + rx + "." + rz + ".mca");
                    if (Files.exists(f) && Files.size(f) >= 8192) files.put(key(rx, rz), new RandomAccessFile(f.toFile(), "r"));
                }
            if (files.isEmpty()) return null;
            int[] out = new int[px * px], hy = new int[px * px];
            Map<Long, ChunkCols> cache = new LinkedHashMap<>(16, 0.75F, true) {
                @Override protected boolean removeEldestEntry(Map.Entry<Long, ChunkCols> e) { return size() > 96; }
            };
            int minY = Integer.MAX_VALUE, maxY = Integer.MIN_VALUE;
            int[] one = new int[1];
            for (int j = 0; j < px; j++) {
                for (int i = 0; i < px; i++) {
                    int wx = x0 + (int) ((long) i * span / px), wz = z0 + (int) ((long) j * span / px);
                    int cx = wx >> 4, cz = wz >> 4;
                    long ck = key(cx, cz);
                    ChunkCols cc = cache.get(ck);
                    if (cc == null && !cache.containsKey(ck)) { cc = readChunk(files, cx, cz); cache.put(ck, cc); }
                    int c = cc == null ? -1 : topAt(cc, wx & 15, wz & 15, one);
                    out[j * px + i] = c;
                    hy[j * px + i] = one[0];
                    if (c >= 0) { minY = Math.min(minY, one[0]); maxY = Math.max(maxY, one[0]); }
                }
            }
            // độ sáng theo độ cao TƯƠNG ĐỐI trong cửa sổ (map ở độ cao nào cũng đọc được, không bị tối vì y thấp)
            double range = Math.max(1, maxY - minY);
            for (int k = 0; k < out.length; k++) {
                int c = out[k];
                if (c < 0) { out[k] = VOID; continue; }
                double shade = 0.85D + 0.3D * (hy[k] - minY) / range;
                int r = (int) Math.min(255, ((c >> 16) & 255) * shade), g = (int) Math.min(255, ((c >> 8) & 255) * shade), b = (int) Math.min(255, (c & 255) * shade);
                out[k] = 0xFF000000 | (r << 16) | (g << 8) | b;
            }
            return out;
        } catch (Exception e) {
            return null;
        } finally {
            for (RandomAccessFile r : files.values()) { try { r.close(); } catch (Exception ignored) { } }
        }
    }

    private static long key(int a, int b) { return ((long) a << 32) ^ (b & 0xFFFFFFFFL); }

    private static ChunkCols readChunk(Map<Long, RandomAccessFile> files, int cx, int cz) {
        try {
            RandomAccessFile f = files.get(key(Math.floorDiv(cx, 32), Math.floorDiv(cz, 32)));
            if (f == null) return null;
            f.seek(4L * ((cx & 31) + (cz & 31) * 32));
            int e = f.readInt();
            int sector = e >>> 8;
            if (sector == 0) return null;
            f.seek(sector * 4096L);
            int len = f.readInt();
            int comp = f.readByte();
            if (len < 2 || len > (1 << 24) || (comp & 128) != 0) return null;
            byte[] buf = new byte[len - 1];
            f.readFully(buf);
            java.io.InputStream in = new java.io.ByteArrayInputStream(buf);
            if (comp == 1) in = new java.util.zip.GZIPInputStream(in);
            else if (comp == 2) in = new java.util.zip.InflaterInputStream(in);
            CompoundTag root = NbtIo.read(new DataInputStream(new java.io.BufferedInputStream(in)));
            if (!root.contains("sections", Tag.TAG_LIST)) return null;
            ChunkCols cc = new ChunkCols();
            ListTag secs = root.getList("sections", Tag.TAG_COMPOUND);
            for (int i = 0; i < secs.size(); i++) {
                CompoundTag s = secs.getCompound(i);
                int y = s.getByte("Y") + 4;
                if (y < 0 || y >= 24 || !s.contains("block_states", Tag.TAG_COMPOUND)) continue;
                CompoundTag bs = s.getCompound("block_states");
                ListTag pal = bs.getList("palette", Tag.TAG_COMPOUND);
                if (pal.isEmpty()) continue;
                Section sec = new Section();
                sec.y = y;
                sec.palette = new String[pal.size()];
                for (int k = 0; k < pal.size(); k++) sec.palette[k] = pal.getCompound(k).getString("Name");
                sec.data = bs.contains("data", Tag.TAG_LONG_ARRAY) ? bs.getLongArray("data") : null;
                sec.bits = Math.max(4, 32 - Integer.numberOfLeadingZeros(Math.max(1, sec.palette.length - 1)));
                cc.byY[y] = sec;
            }
            return cc;
        } catch (Exception ex) {
            return null;
        }
    }

    /** Màu gốc (chưa đổ bóng) của khối trên cùng và độ cao của nó (outY[0]); -1 nếu cột trống. */
    private static int topAt(ChunkCols cc, int lx, int lz, int[] outY) {
        for (int sy = 23; sy >= 0; sy--) {
            Section s = cc.byY[sy];
            if (s == null) continue;
            for (int ly = 15; ly >= 0; ly--) {
                String name = blockAt(s, lx, ly, lz);
                if (skip(name)) continue;
                outY[0] = (sy - 4) * 16 + ly;
                return baseColor(name);
            }
        }
        return -1;
    }

    private static int colorAt(ChunkCols cc, int lx, int lz) {
        for (int sy = 23; sy >= 0; sy--) {
            Section s = cc.byY[sy];
            if (s == null) continue;
            for (int ly = 15; ly >= 0; ly--) {
                String name = blockAt(s, lx, ly, lz);
                if (skip(name)) continue;
                int wy = (sy - 4) * 16 + ly;
                double shade = Math.max(0.6D, Math.min(1.15D, 0.82D + (wy - 64) / 160.0D));
                int c = baseColor(name);
                int r = (int) Math.min(255, ((c >> 16) & 255) * shade), g = (int) Math.min(255, ((c >> 8) & 255) * shade), b = (int) Math.min(255, (c & 255) * shade);
                return 0xFF000000 | (r << 16) | (g << 8) | b;
            }
        }
        return VOID;
    }

    private static String blockAt(Section s, int x, int y, int z) {
        if (s.palette.length == 1 || s.data == null) return s.palette[0];
        int idx = (y * 16 + z) * 16 + x;
        int per = 64 / s.bits;
        int li = idx / per;
        if (li >= s.data.length) return s.palette[0];
        int v = (int) ((s.data[li] >>> ((idx % per) * s.bits)) & ((1L << s.bits) - 1));
        return v < s.palette.length ? s.palette[v] : s.palette[0];
    }

    private static boolean skip(String n) {
        return n.endsWith("air") || n.equals("minecraft:barrier") || n.equals("minecraft:light") || n.equals("minecraft:structure_void")
                || n.endsWith("glass") || n.endsWith("glass_pane") || n.equals("minecraft:grass") || n.equals("minecraft:short_grass")
                || n.equals("minecraft:tall_grass") || n.endsWith("torch");
    }

    private static int baseColor(String full) {
        String n = full.startsWith("minecraft:") ? full.substring(10) : full;
        if (n.contains("water") || n.equals("kelp") || n.equals("seagrass") || n.equals("kelp_plant") || n.equals("tall_seagrass")) return 0x3F6FD8;
        if (n.contains("lava") || n.equals("magma_block")) return 0xE0701A;
        if (n.equals("grass_block") || n.equals("moss_block") || n.equals("slime_block")) return 0x5D9B3A;
        if (n.contains("podzol") || n.equals("mycelium")) return 0x6B5A44;
        if (n.contains("leaves") || n.equals("vine") || n.equals("azalea")) return 0x2F6E2A;
        if (n.contains("snow") || n.equals("white_wool") || n.equals("white_concrete")) return 0xF0F4F4;
        if (n.contains("ice")) return 0xA5C8F0;
        if (n.contains("red_sand") || n.contains("red_sandstone")) return 0xB8602A;
        if (n.contains("sandstone")) return 0xD9C98C;
        if (n.contains("sand")) return 0xDBCF8F;
        if (n.contains("gravel")) return 0x888078;
        if (n.contains("terracotta")) return 0xA0603A;
        if (n.contains("log") || n.contains("wood") || n.contains("planks") || n.contains("stem") || n.contains("fence") || n.contains("door")) return 0x7A5A33;
        if (n.contains("dirt") || n.contains("farmland") || n.contains("path") || n.contains("mud") || n.contains("rooted")) return 0x7A5A3C;
        if (n.contains("brick")) return 0x96574A;
        if (n.contains("deepslate") || n.contains("blackstone") || n.contains("obsidian") || n.contains("bedrock")) return 0x484850;
        if (n.contains("netherrack") || n.contains("crimson")) return 0x7A2E2E;
        if (n.contains("stone") || n.contains("andesite") || n.contains("diorite") || n.contains("granite") || n.contains("tuff") || n.contains("calcite") || n.contains("cobble")) return 0x8A8A8A;
        if (n.contains("wool") || n.contains("concrete") || n.contains("terra")) { int h = n.hashCode(); return 0x606060 | (h & 0x7F7F7F); }
        int h = n.hashCode();
        return 0x707070 | (h & 0x5F5F5F);
    }

    /** Các thư mục trong saves/ có level.dat, mới sửa nhất trước. */
    public static List<Path> listSaves(Path savesDir) {
        List<Path> out = new ArrayList<>();
        if (!Files.isDirectory(savesDir)) return out;
        try (Stream<Path> st = Files.list(savesDir)) {
            st.filter(p -> Files.isDirectory(p) && Files.exists(p.resolve("level.dat"))).forEach(out::add);
        } catch (Exception ignored) { }
        out.sort((a, b) -> Long.compare(new File(b.toString(), "level.dat").lastModified(), new File(a.toString(), "level.dat").lastModified()));
        return out;
    }
}
