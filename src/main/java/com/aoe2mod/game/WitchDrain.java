package com.aoe2mod.game;

import com.aoe2mod.economy.GatherRates;
import com.aoe2mod.economy.ResourceType;
import com.aoe2mod.entity.AoeUnitEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.AABB;

import javax.annotation.Nullable;
import java.util.List;
import java.util.UUID;

/**
 * The Horde: Witch đứng cạnh mỏ vàng (trong 5 block, không đang đi / đánh) thì hút vàng cho chủ, như "Zombie Worker chặt gỗ, Witch hút vàng".
 * Mỗi mỏ (khối vàng gần nhất) tối đa {@link #PER_MINE} Witch cùng hút; Witch thứ 6 trở đi đứng chờ. Không làm cạn mỏ (CHƯA có).
 * Nhịp: {@link #AMOUNT} vàng mỗi {@link #PERIOD} tick mỗi Witch (~1 vàng / giây, gần bằng một dân đào vàng). Số tạm, CHƯA cân bằng.
 */
public final class WitchDrain {
    private WitchDrain() {}

    public static final int PER_MINE = 5, PERIOD = 40, AMOUNT = 2;
    public static final double REACH = 5.0D;

    public static boolean isWitch(AoeUnitEntity u) { return u.getUnit().tags.contains("witch"); }

    /** Gọi mỗi tick server của Witch. */
    public static void tick(AoeUnitEntity w) {
        if (!(w.level() instanceof ServerLevel sl) || (w.tickCount + w.getId()) % PERIOD != 0) return;
        if (w.getTarget() != null || w.getCommand() == com.aoe2mod.unit.UnitCommand.MOVE) return;
        UUID owner = w.getOwnerUUID().orElse(null);
        if (owner == null) return;
        BlockPos ore = goldNear(sl, w.blockPosition(), REACH);
        if (ore == null) return;
        if (rank(sl, w, ore) >= PER_MINE) return;                          // mỏ này đã đủ 5 Witch
        if (!Economy.add(sl.getServer(), owner, ResourceType.GOLD, AMOUNT)) return;
        w.drained += AMOUNT;
        sl.sendParticles(ParticleTypes.SOUL, ore.getX() + 0.5D, ore.getY() + 0.8D, ore.getZ() + 0.5D, 3, 0.3D, 0.3D, 0.3D, 0.02D);
        sl.sendParticles(ParticleTypes.WITCH, w.getX(), w.getY() + 1.6D, w.getZ(), 2, 0.2D, 0.2D, 0.2D, 0.0D);
    }

    /** Thứ tự của Witch này trong các Witch đang hút cùng mỏ (theo id thực thể): 0..4 được hút. */
    private static int rank(ServerLevel sl, AoeUnitEntity me, BlockPos ore) {
        List<AoeUnitEntity> near = sl.getEntitiesOfClass(AoeUnitEntity.class, new AABB(ore).inflate(REACH + 1.0D),
                u -> u.isAlive() && isWitch(u) && u.getTarget() == null && u.getCommand() != com.aoe2mod.unit.UnitCommand.MOVE);
        int r = 0;
        for (AoeUnitEntity u : near) if (u != me && u.getId() < me.getId() && goldNear(sl, u.blockPosition(), REACH) != null) r++;   // cả cụm mỏ quanh đó tính chung
        return r;
    }

    /** Khối vàng (quặng / mỏ) gần nhất trong bán kính r; null nếu không có. */
    @Nullable
    public static BlockPos goldNear(ServerLevel sl, BlockPos c, double r) {
        int ir = (int) Math.ceil(r);
        BlockPos best = null;
        double bd = r * r;
        for (BlockPos p : BlockPos.betweenClosed(c.offset(-ir, -3, -ir), c.offset(ir, 4, ir))) {
            var g = GatherRates.forBlock(sl.getBlockState(p));
            if (g == null || g.type() != ResourceType.GOLD || com.aoe2mod.economy.AreaRegistry.isInsideBuilding(sl, p)) continue;
            double d = p.distSqr(c);
            if (d < bd) { bd = d; best = p.immutable(); }
        }
        return best;
    }
}
