package com.aoe2mod.economy;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

import javax.annotation.Nullable;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Ruộng do Villager tự dựng: ô 5x5, giữa là 1 ô nước, 24 ô farmland trồng lúa mì. Toạ độ "tâm" có y = mặt đất
 * (tầng cây trồng); farmland và nước nằm ở y-1. Mỗi ruộng chỉ một Villager làm (như AoE2).
 */
public final class FarmPlots {
    /** v664: kinh tế chỉ còn Gỗ + Vàng: tắt Farm ở mọi phe (nút, lệnh, AI). Mã ruộng giữ lại để thế giới cũ vẫn tải được. */
    public static final boolean ENABLED = false;
    public static final int HALF = 2;
    public static final int CELLS = (2 * HALF + 1) * (2 * HALF + 1);      // 25 (ô giữa là nước)
    public static final int COST_WOOD = 60;
    private static final int MIN_RING = 7, MAX_RING = 18;
    private static final Map<Long, Long> RESERVED = new ConcurrentHashMap<>();   // tâm → thời điểm hết giữ chỗ
    private static final Map<Long, java.util.UUID> HOLDER = new ConcurrentHashMap<>();   // tâm → dân làng đang giữ chỗ (v473)

    /** v473: xoá mọi giữ chỗ (đổi / vào thế giới mới) — bản đồ này là static nên trước đây giữ chỗ cũ sống sót qua các lần vào thế giới. */
    public static void clearAll() { RESERVED.clear(); HOLDER.clear(); }

    public static void reserve(BlockPos center, long until, java.util.UUID holder) { reserve(center, until); HOLDER.put(center.asLong(), holder); }

    /** Giữ chỗ chỉ có nghĩa khi dân làng giữ nó còn sống và vẫn đang có lệnh dựng đúng chỗ đó. */
    private static boolean stale(ServerLevel level, long key) {
        java.util.UUID h = HOLDER.get(key);
        if (h == null) return false;
        if (level.getEntity(h) instanceof com.aoe2mod.entity.VillagerUnit v && v.isAlive()) {
            BlockPos fo = v.getFarmOrder();
            return fo == null || fo.asLong() != key;
        }
        return true;
    }

    private FarmPlots() {}

    public static void reserve(BlockPos center, long until) { RESERVED.put(center.asLong(), until); }

    public static void release(BlockPos center) { RESERVED.remove(center.asLong()); HOLDER.remove(center.asLong()); }

    private static boolean reservedNear(ServerLevel level, BlockPos c, long now) {
        for (Map.Entry<Long, Long> e : RESERVED.entrySet()) {
            if (e.getValue() < now || stale(level, e.getKey())) continue;
            BlockPos o = BlockPos.of(e.getKey());
            if (Math.abs(o.getX() - c.getX()) <= 2 * HALF + 1 && Math.abs(o.getZ() - c.getZ()) <= 2 * HALF + 1) return true;
        }
        return false;
    }

    /** Tìm chỗ trống bằng phẳng gần `core` nhất; null nếu không có. */
    @Nullable
    public static BlockPos findSite(ServerLevel level, BlockPos core) {
        long now = level.getGameTime();
        for (int r = MIN_RING; r <= MAX_RING; r++) {
            BlockPos best = null;
            double bestD = Double.MAX_VALUE;
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;
                    int cx = core.getX() + dx, cz = core.getZ() + dz;
                    BlockPos c = validCenter(level, cx, cz);
                    if (c == null || reservedNear(level, c, now)) continue;
                    double d = dx * dx + dz * dz;
                    if (d < bestD) {
                        bestD = d;
                        best = c;
                    }
                }
            }
            if (best != null) return best;
        }
        return null;
    }

    /**
     * Ruộng quanh một Mill / Town Center (Shift+bấm): chỗ trống gần nhất cách mép công trình ~1 ô, không đè công trình / ruộng khác / chỗ đã giữ.
     * `extent` = nửa cạnh lớn nhất của công trình (block).
     */
    @Nullable
    public static BlockPos findAround(ServerLevel level, BlockPos core, int extent) {
        long now = level.getGameTime();
        int r0 = extent + HALF + 2;
        for (int r = r0; r <= r0 + 12; r++) {
            BlockPos best = null;
            double bestD = Double.MAX_VALUE;
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;
                    int cx = core.getX() + dx, cz = core.getZ() + dz;
                    Check chk = check(level, cx, cz);
                    if (!chk.ok()) continue;
                    BlockPos c = new BlockPos(cx, chk.y(), cz);
                    if (reservedNear(level, c, now) || overlapsFarmOrBuilding(level, c)) continue;
                    double d = dx * dx + dz * dz;
                    if (d < bestD) { bestD = d; best = c; }
                }
            }
            if (best != null) return best;
        }
        return null;
    }

    private static boolean overlapsFarmOrBuilding(ServerLevel level, BlockPos c) {
        for (int dx = -HALF - 1; dx <= HALF + 1; dx++) {
            for (int dz = -HALF - 1; dz <= HALF + 1; dz++) {
                boolean edge = Math.abs(dx) == HALF + 1 || Math.abs(dz) == HALF + 1;
                BlockPos g = new BlockPos(c.getX() + dx, c.getY() - 1, c.getZ() + dz);
                if (com.aoe2mod.economy.AreaRegistry.isInsideBuilding(level, g)) return true;
                if (edge) continue;                                                          // viền ngoài chỉ để chừa khoảng cách với công trình
                if (level.getBlockState(g).getBlock() instanceof com.aoe2mod.block.FieldSoilBlock
                        || level.getBlockState(g.above()).getBlock() instanceof com.aoe2mod.block.FieldCropBlock) return true;
            }
        }
        return false;
    }

    /** Y của ô trống đầu tiên phía trên mặt đất (bỏ qua lá / thân cây / cỏ). Không dùng heightmap NO_LEAVES vì client không có heightmap đó. */
    public static int groundTop(net.minecraft.world.level.LevelReader level, int x, int z) {
        int y = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z);
        int min = level.getMinBuildHeight();
        while (y > min) {
            BlockState st = level.getBlockState(new BlockPos(x, y - 1, z));
            if (st.isAir() || st.is(BlockTags.LEAVES) || st.is(BlockTags.LOGS) || (st.canBeReplaced() && st.getFluidState().isEmpty())) y--;
            else break;
        }
        return y;
    }

    @Nullable
    private static BlockPos validCenter(ServerLevel level, int cx, int cz) {
        if (!level.hasChunksAt(cx - HALF, cz - HALF, cx + HALF, cz + HALF)) return null;
        int h = groundTop(level, cx, cz);
        for (int dx = -HALF; dx <= HALF; dx++) {
            for (int dz = -HALF; dz <= HALF; dz++) {
                int x = cx + dx, z = cz + dz;
                if (groundTop(level, x, z) != h) return null;
                if (!level.getBlockState(new BlockPos(x, h - 1, z)).is(BlockTags.DIRT)) return null;
                BlockState above = level.getBlockState(new BlockPos(x, h, z));
                if (!(above.isAir() || above.canBeReplaced()) || !above.getFluidState().isEmpty()) return null;
                if (!level.getBlockState(new BlockPos(x, h + 1, z)).isAir()) return null;
            }
        }
        return new BlockPos(cx, h, cz);
    }

    /**
     * Kiểm tra ruộng 5x5 tâm (cx, cz) đặt được ở bất kỳ đâu (không cần Mill / Town Center): địa hình lệch tối đa 2 block,
     * không đè nước / thân cây, phía trên thoáng. Trả về y tầng cây trồng (= cột cao nhất), hoặc Integer.MIN_VALUE nếu không đặt được.
     * Dùng chung client (ghost) và server (xác nhận); chỗ thấp hơn sẽ được đắp đất khi dựng.
     */
    public record Check(int y, String bad) {
        public boolean ok() { return bad == null; }
    }

    public static int checkCenter(net.minecraft.world.level.LevelReader level, int cx, int cz) {
        Check c = check(level, cx, cz);
        return c.ok() ? c.y() : Integer.MIN_VALUE;
    }

    /** Như checkCenter nhưng trả về lý do (khóa lang gui.aoe2.farm.bad.*) khi không đặt được. */
    public static Check check(net.minecraft.world.level.LevelReader level, int cx, int cz) {
        // v125 (như RoN): đặt gần như ở đâu cũng được. Ruộng tự san phẳng theo độ cao ở TÂM, dọn cây cỏ / đất nhô lên, đắp đất chỗ trũng.
        // Chỉ từ chối: chunk chưa nạp, dốc quá (>8 block), nước, hoặc đè công trình / ruộng khác (server kiểm tra thêm).
        if (!level.hasChunksAt(cx - HALF, cz - HALF, cx + HALF, cz + HALF)) return new Check(0, "chunk");
        int cy = groundTop(level, cx, cz);
        if (cy <= level.getMinBuildHeight() + 1) return new Check(cy, "chunk");
        for (int dx = -HALF; dx <= HALF; dx++) {
            for (int dz = -HALF; dz <= HALF; dz++) {
                int x = cx + dx, z = cz + dz;
                int h = groundTop(level, x, z);
                if (Math.abs(h - cy) > 8) return new Check(cy, "slope");
                if (!level.getBlockState(new BlockPos(x, h - 1, z)).getFluidState().isEmpty()) return new Check(cy, "water");
            }
        }
        return new Check(cy, null);
    }

    /** Chỗ này đã có ruộng khác đang được giữ chỗ chưa. */
    public static boolean taken(ServerLevel level, BlockPos center, long now) { return reservedNear(level, center, now); }

    /** Ô thứ i (0 = nước ở giữa, 1..24 = farmland) của ruộng có tâm `c`. */
    public static BlockPos cell(BlockPos c, int i) {
        if (i == 0) return c;
        int n = i - 1;
        int idx = n >= 12 ? n + 1 : n;                       // bỏ qua ô giữa (idx 12 trong lưới 5x5)
        return c.offset(idx % 5 - HALF, 0, idx / 5 - HALF);
    }

    /** Dựng ô thứ i (san phẳng theo tầng cây trồng y của tâm); trả về false nếu ô nằm trong công trình (bỏ qua). */
    public static boolean build(ServerLevel level, BlockPos c, int i) {
        BlockPos p = cell(c, i);
        BlockPos ground = p.below();
        if (com.aoe2mod.economy.AreaRegistry.isInsideBuilding(level, ground) || com.aoe2mod.economy.AreaRegistry.isInsideBuilding(level, p)) return false;
        int top = level.getHeight(Heightmap.Types.WORLD_SURFACE, p.getX(), p.getZ());
        for (int y = Math.min(top + 1, p.getY() + 12); y >= p.getY(); y--) {         // dọn mọi thứ nhô lên khỏi mặt ruộng (cây, cỏ, đất cao)
            BlockPos q = new BlockPos(p.getX(), y, p.getZ());
            BlockState st = level.getBlockState(q);
            if (st.isAir() || level.getBlockEntity(q) != null || com.aoe2mod.economy.AreaRegistry.isInsideBuilding(level, q)) continue;
            level.setBlock(q, Blocks.AIR.defaultBlockState(), 3);
        }
        for (int y = ground.getY(); y > ground.getY() - 10; y--) {                    // chỗ trũng: đắp đất tới khi chạm nền
            BlockPos fill = new BlockPos(p.getX(), y, p.getZ());
            BlockState st = level.getBlockState(fill);
            if (!(st.isAir() || st.canBeReplaced() || !st.getFluidState().isEmpty())) break;
            level.setBlock(fill, Blocks.DIRT.defaultBlockState(), 3);
        }
        if (i == 0) {
            level.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
            level.setBlock(ground, Blocks.WATER.defaultBlockState(), 3);
            return true;
        }
        level.setBlock(ground, com.aoe2mod.registry.ModBlocks.FIELD_SOIL.get().defaultBlockState(), 3);
        level.setBlock(p, com.aoe2mod.registry.ModBlocks.FIELD_CROP.get().defaultBlockState().setValue(CropBlock.AGE, 0), 3);
        return true;
    }

    // ---------------------------------------------------------------- v363: nền móng ruộng
    /** Thảm màu người chơi trải 5x5 ngay khi lệnh dựng ruộng được nhận, để người chơi thấy nông dân sẽ dựng ở đâu. Từng ô tự biến mất khi build() dọn ô đó. */
    public static void markFoundation(ServerLevel level, BlockPos c, net.minecraft.world.item.DyeColor dye) {
        net.minecraft.world.level.block.Block carpet = net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(
                new net.minecraft.resources.ResourceLocation("minecraft", dye.getName() + "_carpet"));
        if (carpet == Blocks.AIR) return;
        for (int i = 0; i < CELLS; i++) {
            BlockPos p = i == 0 ? c : cell(c, i);
            BlockState here = level.getBlockState(p);
            if (!(here.isAir() || (here.canBeReplaced() && here.getFluidState().isEmpty()))) continue;
            if (com.aoe2mod.economy.AreaRegistry.isInsideBuilding(level, p) || com.aoe2mod.economy.AreaRegistry.isInsideBuilding(level, p.below())) continue;
            if (!level.getBlockState(p.below()).isFaceSturdy(level, p.below(), net.minecraft.core.Direction.UP)) continue;
            level.setBlock(p, carpet.defaultBlockState(), 2);
        }
    }

    /** Gỡ phần thảm nền còn sót (lệnh bị hủy / nông dân chết / xong ruộng). Chỉ gỡ thảm ở tầng cây trồng của ruộng. */
    public static void clearFoundation(ServerLevel level, BlockPos c) {
        for (int i = 0; i < CELLS; i++) {
            BlockPos p = i == 0 ? c : cell(c, i);
            if (level.getBlockState(p).getBlock() instanceof net.minecraft.world.level.block.WoolCarpetBlock) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
        }
    }
}
