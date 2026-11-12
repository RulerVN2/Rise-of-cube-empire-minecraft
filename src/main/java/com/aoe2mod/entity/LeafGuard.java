package com.aoe2mod.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Lính / dân làng / xe buôn không được đứng trên lá cây (v351: cũng không đứng trên bí ngô / dưa hấu). Lá chạm đất cao 1 block nên lính nhảy lên được, rồi leo tiếp theo tán cây.
 * Pathfinding đã coi lá là chặn đường, nhưng các lệnh di chuyển trực tiếp (moveControl) hoặc bị đẩy vẫn có thể đưa lính lên lá.
 * Hàm này chạy phía server vài tick một lần: thấy đang đứng trên lá thì đưa xuống mặt đất không phải lá gần nhất (tìm theo vòng tròn mở rộng).
 */
public final class LeafGuard {
    private LeafGuard() {}

    public static void check(Mob m) {
        if (m.level().isClientSide || m.tickCount % 3 != 0) return;
        Entity root = m.getRootVehicle();                                    // lính cưỡi thú: kiểm tra và dịch chuyển cả cụm
        if (!m.onGround() && !root.onGround()) return;
        if (!onLeaves(m.level(), root)) return;
        BlockPos safe = findGround(m.level(), root);
        if (safe == null) return;
        root.moveTo(safe.getX() + 0.5D, safe.getY(), safe.getZ() + 0.5D, root.getYRot(), root.getXRot());
        root.setDeltaMovement(0.0D, 0.0D, 0.0D);
        root.fallDistance = 0.0F;
        m.getNavigation().stop();                                            // để các goal tìm đường lại từ mặt đất
    }

    private static boolean onLeaves(Level level, Entity e) {
        BlockPos below = BlockPos.containing(e.getX(), e.getY() - 0.2D, e.getZ());
        BlockState st = level.getBlockState(below);
        return st.is(BlockTags.LEAVES) || cropBlock(st);
    }

    /** v351: bí ngô / dưa hấu là khối thức ăn để thu hoạch, không phải nền đi: lính không được đứng lên trên. */
    static boolean cropBlock(BlockState st) {
        return st.is(net.minecraft.world.level.block.Blocks.PUMPKIN) || st.is(net.minecraft.world.level.block.Blocks.MELON)
                || st.is(net.minecraft.world.level.block.Blocks.CARVED_PUMPKIN)
                || st.is(net.minecraft.world.level.block.Blocks.SWEET_BERRY_BUSH) || st.getBlock() instanceof com.aoe2mod.block.DepositBlock;
    }

    /** Ô đứng được (đáy là khối đặc không phải lá, 2 ô trên là trống) gần nhất, quét xuống dưới tán lá; null nếu không có. */
    static BlockPos findGround(Level level, Entity e) {
        BlockPos o = e.blockPosition();
        for (int r = 0; r <= 6; r++) {
            BlockPos best = null;
            double bestD = 1.0E9D;
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;       // chỉ lấy viền vòng thứ r
                    BlockPos c = standable(level, o.getX() + dx, o.getY(), o.getZ() + dz);
                    if (c == null) continue;
                    double d = c.distSqr(o);
                    if (d < bestD) { bestD = d; best = c; }
                }
            }
            if (best != null) return best;
        }
        return null;
    }

    /** Từ độ cao y xuống tối đa 14 block trong cột (x, z): ô đứng được đầu tiên có nền không phải lá. */
    private static BlockPos standable(Level level, int x, int y, int z) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int yy = y + 1; yy >= y - 14 && yy > level.getMinBuildHeight(); yy--) {
            p.set(x, yy, z);
            BlockState floor = level.getBlockState(p.below());
            if (floor.is(BlockTags.LEAVES) || cropBlock(floor)) continue;              // vẫn là lá / bí ngô / dưa hấu: tiếp tục xuống
            if (floor.isAir() || !floor.getFluidState().isEmpty()) continue;
            if (!level.getFluidState(p).isEmpty()) continue;                       // không đáp xuống nước
            if (!floor.isFaceSturdy(level, p.below(), net.minecraft.core.Direction.UP)) continue;
            if (!level.getBlockState(p).getCollisionShape(level, p).isEmpty() || !level.getBlockState(p.above()).getCollisionShape(level, p.above()).isEmpty()) continue;   // thiếu chỗ đứng (lá / khối đè lên đầu)
            return p.immutable();
        }
        return null;
    }
}
