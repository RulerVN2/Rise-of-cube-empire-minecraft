package com.aoe2mod.building;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import javax.annotation.Nullable;

/** Hình học và kiểm tra chỗ đặt công trình (dùng chung cho server và khung xem trước ở client). */
public final class BuildingPlacement {
    private BuildingPlacement() {}

    /** Mặt trước của mẫu là -z (hướng bắc); xoay để mặt trước hướng về phía người chơi. */
    public static Rotation rotationFor(Direction look) {
        return switch (look) {
            case NORTH -> Rotation.CLOCKWISE_180;
            case EAST -> Rotation.COUNTERCLOCKWISE_90;
            case WEST -> Rotation.CLOCKWISE_90;
            default -> Rotation.NONE;
        };
    }

    /** Vị trí thế giới của ô (lx, ly, lz) trong mẫu; origin là ô giữa nền (nơi đặt lõi). */
    public static BlockPos worldPos(BlockPos origin, Building b, int lx, int ly, int lz, Rotation r) { return worldPos(origin, b, "", lx, ly, lz, r); }

    /** v751: như trên nhưng theo khung của bộ kiến trúc `v` (The Horde có khung riêng). */
    public static BlockPos worldPos(BlockPos origin, Building b, String v, int lx, int ly, int lz, Rotation r) {
        int rx = lx - b.w(v) / 2;
        int rz = lz - b.d(v) / 2;
        int wx;
        int wz;
        switch (r) {
            case CLOCKWISE_90 -> { wx = -rz; wz = rx; }
            case CLOCKWISE_180 -> { wx = -rx; wz = -rz; }
            case COUNTERCLOCKWISE_90 -> { wx = rz; wz = -rx; }
            default -> { wx = rx; wz = rz; }
        }
        return origin.offset(wx, ly, wz);
    }

    public static AABB footprint(BlockPos origin, Building b, Rotation r) { return footprint(origin, b, "", r); }

    public static AABB footprint(BlockPos origin, Building b, String v, Rotation r) {
        BlockPos a = worldPos(origin, b, v, 0, 0, 0, r);
        BlockPos c = worldPos(origin, b, v, b.w(v) - 1, 0, b.d(v) - 1, r);
        return new AABB(Math.min(a.getX(), c.getX()), origin.getY(), Math.min(a.getZ(), c.getZ()),
                Math.max(a.getX(), c.getX()) + 1, origin.getY() + b.h(v), Math.max(a.getZ(), c.getZ()) + 1);
    }

    /** v614 (như RoN: viền công trình không được chồng lên nhau dù khác độ cao): với công trình thường, vùng kiểm tra chồng chéo kéo dài suốt chiều cao thế giới. */
    public static AABB columnOf(AABB fp, Building b) {
        return b == Building.BRIDGE ? fp : new AABB(fp.minX, -64.0D, fp.minZ, fp.maxX, 320.0D, fp.maxZ);
    }

    /** Chỗ trống dưới nền sâu hơn 3 block thì dựng giàn giáo (tối đa chừng này block). */
    public static final int MAX_SCAFFOLD = 8;

    private static boolean open(BlockState s) {
        return s.isAir() || s.canBeReplaced();
    }

    /** Trả về null nếu đặt được, ngược lại là khóa lang sau "message.aoe2.building.". */
    @Nullable
    public static String check(Level level, BlockPos origin, Building b, Rotation r) { return check(level, origin, b, "", r); }

    @Nullable
    public static String check(Level level, BlockPos origin, Building b, String v, Rotation r) {
        if (origin.getY() + b.h(v) >= level.getMaxBuildHeight() || origin.getY() - 4 <= level.getMinBuildHeight()) return "height";
        if (com.aoe2mod.economy.AreaRegistry.overlapsBuilding(level, columnOf(footprint(origin, b, v, r).deflate(0.01D), b))) return "overlap";   // không đặt đè lên công trình khác
        final boolean dock = b == Building.BRIDGE;          // v414: Dock được nhô ra nước (cầu tàu), lõi phải trên bờ
        int waterCols = 0;
        final boolean sunk = Building.sinks(b, v);                 // v837: bottom layer goes into the ground (RoN): it may replace solid ground
        for (int lx = 0; lx < b.w(v); lx++) {
            for (int lz = 0; lz < b.d(v); lz++) {
                BlockPos col = worldPos(origin, b, v, lx, 0, lz, r);
                BlockPos q = sunk ? col : col.below();
                BlockState qs = level.getBlockState(q);
                int depth = 0;
                boolean overWater = false;
                while (open(qs) || !qs.getFluidState().isEmpty()) {
                    if (!qs.getFluidState().isEmpty()) {
                        if (!dock) return "water";
                        overWater = true;
                        break;                                       // cột trên mặt nước: không cần biết đáy sâu bao nhiêu
                    }
                    depth++;
                    if (depth > MAX_SCAFFOLD) return "steep";
                    q = q.below();
                    qs = level.getBlockState(q);
                }
                if (overWater) waterCols++;
                for (int ly = sunk ? 1 : 0; ly < b.h(v); ly++) {
                    BlockState s = level.getBlockState(col.above(ly));
                    if (!s.getFluidState().isEmpty()) return "water";
                    if (!open(s) && !s.is(net.minecraft.tags.BlockTags.LEAVES)) return "blocked";   // lá cây không cản móng
                }
            }
        }
        if (dock) {
            BlockState under = level.getBlockState(origin.below());
            // v612: cầu: không đòi lõi trên bờ; mỗi đoạn nối đuôi nhau, cột nào trên nước thì đóng cọc
        }
        return null;
    }

    /** v414: hướng xoay của Dock sao cho nửa trước (cầu tàu) nằm trên nước nhiều nhất. */
    public static Rotation dockRotation(Level level, BlockPos origin, Building b) {
        Rotation best = Rotation.NONE;
        int bestN = -1;
        for (Rotation r : Rotation.values()) {
            int n = 0;
            for (int lx = 0; lx < b.width; lx++) {
                for (int lz = 0; lz < b.depth / 2; lz++) {
                    BlockPos c = worldPos(origin, b, lx, 0, lz, r);
                    if (!level.getFluidState(c.below()).isEmpty() || !level.getFluidState(c.below(2)).isEmpty()) n++;
                }
            }
            if (n > bestN) { bestN = n; best = r; }
        }
        return best;
    }

    /** Lấp đất dưới nền (tối đa 3 block); chỗ trống sâu hơn thì dựng giàn giáo từ mặt đất lên tới nền (như RoN). */
    public static void fillBase(Level level, BlockPos origin, Building b, Rotation r) { fillBase(level, origin, b, "", r); }

    public static void fillBase(Level level, BlockPos origin, Building b, String v, Rotation r) {
        BlockState scaffold = Blocks.SCAFFOLDING.defaultBlockState()
                .setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.STABILITY_DISTANCE, 0)
                .setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED, false);
        for (int lx = 0; lx < b.w(v); lx++) {
            for (int lz = 0; lz < b.d(v); lz++) {
                for (int ly = 0; ly < b.h(v); ly++) {                       // dọn lá cây nằm trong khối xây
                    BlockPos lp = worldPos(origin, b, v, lx, ly, lz, r);
                    if (level.getBlockState(lp).is(net.minecraft.tags.BlockTags.LEAVES)) level.setBlock(lp, Blocks.AIR.defaultBlockState(), 2 | 16);
                }
                BlockPos top = worldPos(origin, b, v, lx, 0, lz, r).below();
                if (b == Building.BRIDGE) {                      // v612 (cũ v414): cột trên mặt nước không lấp đất; đóng cọc gỗ xuống đáy ở một số cột
                    boolean water = false;
                    BlockPos w = top;
                    for (int i = 0; i < 4; i++) {
                        BlockState ws = level.getBlockState(w);
                        if (!ws.getFluidState().isEmpty()) { water = true; break; }
                        if (!open(ws)) break;
                        w = w.below();
                    }
                    if (water) {
                        if (lx % 2 == 1 && lz % 2 == 0) {
                            BlockPos p = top.below();
                            for (int i = 0; i < 12; i++) {
                                BlockState ps = level.getBlockState(p);
                                if (!open(ps) && ps.getFluidState().isEmpty()) break;
                                level.setBlock(p, Blocks.SPRUCE_LOG.defaultBlockState(), 2 | 16);
                                p = p.below();
                            }
                        }
                        continue;
                    }
                }
                int gap = 0;
                for (BlockPos q = top; gap <= MAX_SCAFFOLD && open(level.getBlockState(q)); q = q.below()) gap++;
                if (gap > 3 && gap <= MAX_SCAFFOLD) {
                    BlockPos q = top;
                    for (int i = 0; i < gap; i++) {
                        level.setBlock(q, scaffold.setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.BOTTOM, i == gap - 1), 2 | 16);
                        q = q.below();
                    }
                    continue;
                }
                BlockPos q = top;
                for (int i = 0; i < 3 && open(level.getBlockState(q)); i++) {
                    level.setBlock(q, Blocks.DIRT.defaultBlockState(), 3);
                    q = q.below();
                }
            }
        }
    }

    /** Gỡ giàn giáo dưới nền: xong công trình thì viền ngoài thành tường đá, ruột để trống; hủy xây thì gỡ sạch. */
    public static void clearScaffold(Level level, BlockPos origin, Building b, Rotation r, boolean finished) { clearScaffold(level, origin, b, "", r, finished); }

    public static void clearScaffold(Level level, BlockPos origin, Building b, String v, Rotation r, boolean finished) {
        for (int lx = 0; lx < b.w(v); lx++) {
            for (int lz = 0; lz < b.d(v); lz++) {
                boolean edge = lx == 0 || lz == 0 || lx == b.w(v) - 1 || lz == b.d(v) - 1;
                BlockPos q = worldPos(origin, b, v, lx, 0, lz, r).below();
                for (int i = 0; i <= MAX_SCAFFOLD + 1; i++) {
                    BlockState st = level.getBlockState(q);
                    if (st.is(Blocks.SCAFFOLDING)) {
                        level.setBlock(q, finished && edge ? Blocks.COBBLESTONE.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2 | 16);
                    } else if (i > 0 && !st.isAir()) break;
                    q = q.below();
                }
            }
        }
    }

    /** Dựng xong ngay cả công trình (dùng cho điểm xuất phát của map): nền, mọi khối, rồi lõi thuộc về chủ. */
    public static void buildInstantly(net.minecraft.server.level.ServerLevel level, BlockPos origin, Building b, Rotation r,
                                      @Nullable java.util.UUID owner, int color) {
        buildInstantly(level, origin, b, r, owner, color, true);
    }

    /** v667: placeBlocks = false: chỉ đặt lõi, chủ, hitbox, vùng (khối của mẫu do người gọi tự đặt dần, vd. Portal mọc viền gỗ). */
    public static void buildInstantly(net.minecraft.server.level.ServerLevel level, BlockPos origin, Building b, Rotation r,
                                      @Nullable java.util.UUID owner, int color, boolean placeBlocks) {
        String v = BuildingTemplate.variantOf(level.getServer(), owner);
        if (placeBlocks) fillBase(level, origin, b, v, r);
        BuildingTemplate t = BuildingTemplate.get(level.getServer(), b, v);
        for (BuildingTemplate.Entry e : placeBlocks ? t.entries : java.util.List.<BuildingTemplate.Entry>of()) {
            if (e.x() == b.w(v) / 2 && e.y() == 0 && e.z() == b.d(v) / 2) continue;       // ô lõi đặt sau
            level.setBlock(worldPos(origin, b, v, e.x(), e.y(), e.z(), r),
                    com.aoe2mod.civ.PlayerColor.byOrdinal(color).recolor(e.state()).rotate(r), 3);
        }
        level.setBlock(origin, com.aoe2mod.registry.ModBlocks.AREAS.get(b.core).get().defaultBlockState(), 3);
        if (level.getBlockEntity(origin) instanceof com.aoe2mod.block.OwnedBlockEntity owned) {
            owned.setBuilding(b, r, v);
            owned.setOwner(owner);
        }
        BuildingHitbox.seal(level, origin, b, v, r);
        if (com.aoe2mod.game.NetherZone.spreads(b)) com.aoe2mod.game.NetherZone.register(level, origin, owner, b);      // v623: mở vùng Nether
        com.aoe2mod.game.GloomZone.onBuilt(level, origin, b, owner);      // v630: Gloom của Horde
    }
}
