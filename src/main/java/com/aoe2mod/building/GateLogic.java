package com.aoe2mod.building;

import com.aoe2mod.block.OwnedBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.List;
import java.util.UUID;

/**
 * Cổng (Palisade Gate / Stone Gate, v125): lối đi 4 ô rộng, 4 ô cao ở giữa (local x = 2..5, y = 0..3, mọi z), lõi nằm sẵn trong lối đi nhưng không va chạm.
 * Cánh cổng là các khối của mẫu: ĐÓNG = có khối, MỞ = không khí. Mặc định MỞ; ĐÓNG khi có kẻ địch trong 10 block,
 * trừ khi quân mình / đồng minh đang đứng sát cổng (trong 2,5 block) thì giữ mở cho họ đi qua. Server kiểm tra mỗi 10 tick.
 */
public final class GateLogic {
    public static final int DOOR_X0 = 2, DOOR_X1 = 5, DOOR_H = 4;   // v290: lối đi rộng 4 ô, cao 4 ô (cổng 8 ô rộng)
    private static final double FOE_RANGE = 10.0D, FRIEND_RANGE = 2.5D;

    private GateLogic() {}

    private static boolean isDoor(Building b, int x, int y) {
        return x >= DOOR_X0 && x <= DOOR_X1 && y < DOOR_H && !(x == b.width / 2 && y == 0);
    }

    public static void tick(ServerLevel level, OwnedBlockEntity be) {
        if ((level.getGameTime() + be.getBlockPos().getX() * 3L + be.getBlockPos().getZ()) % 10 != 0) return;
        apply(level, be);
    }

    /** Tính lại trạng thái cổng ngay (tự động / giữ mở / giữ đóng) rồi mở hoặc đóng nếu cần. */
    public static void apply(ServerLevel level, OwnedBlockEntity be) {
        if (!BuildingHealth.isBuilding(be)) return;
        Building b = be.getBuilding();
        AABB box = be.hitbox();
        UUID owner = be.getOwner();
        if (b == null || box == null || owner == null) return;
        boolean foe = false, friend = false;
        List<LivingEntity> near = level.getEntitiesOfClass(LivingEntity.class, box.inflate(FOE_RANGE, 3.0D, FOE_RANGE),
                e -> e.isAlive() && !e.isSpectator() && (e instanceof com.aoe2mod.entity.AoeUnitEntity || e instanceof com.aoe2mod.entity.VillagerUnit
                        || e instanceof com.aoe2mod.entity.TradeCartEntity || e instanceof net.minecraft.world.entity.player.Player));
        AABB close = box.inflate(FRIEND_RANGE, 1.0D, FRIEND_RANGE);
        for (LivingEntity e : near) {
            if (BuildingDefense.isFoe(level.getServer(), owner, e)) foe = true;
            else if (close.intersects(e.getBoundingBox())) friend = true;
        }
        boolean wantOpen = be.gateMode == 1 || (be.gateMode == 0 && (!foe || friend));
        set(level, be, b, wantOpen);
    }

    /** Mở / đóng cổng nếu trạng thái hiện tại khác. */
    private static void set(ServerLevel level, OwnedBlockEntity be, Building b, boolean open) {
        BuildingTemplate t = BuildingTemplate.get(level.getServer(), b);
        Rotation r = be.getBuildingRot();
        BlockPos core = be.getBlockPos();
        boolean changed = false;
        for (BuildingTemplate.Entry e : t.entries) {
            if (!isDoor(b, e.x(), e.y())) continue;
            BlockPos p = BuildingPlacement.worldPos(core, b, e.x(), e.y(), e.z(), r);
            if (!level.hasChunkAt(p)) continue;
            BlockState cur = level.getBlockState(p);
            if (open) {
                if (cur.isAir()) continue;
                if (cur.getBlock() != e.state().getBlock()) continue;                          // đừng phá khối lạ (vd. barrier, công trình khác)
                level.setBlock(p, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
                changed = true;
            } else {
                if (!cur.isAir()) continue;
                level.setBlock(p, e.state().rotate(r), 3);
                changed = true;
            }
        }
        if (changed) {                                                                   // v300: bụi + tia khói ở lối đi để thấy cổng đóng / mở
            Building bb = b;
            BlockPos mid = BuildingPlacement.worldPos(core, bb, (DOOR_X0 + DOOR_X1) / 2, 1, bb.depth / 2, r);
            level.sendParticles(open ? net.minecraft.core.particles.ParticleTypes.CLOUD : net.minecraft.core.particles.ParticleTypes.POOF,
                    mid.getX() + 0.5D, mid.getY() + 1.0D, mid.getZ() + 0.5D, 14, 1.6D, 1.0D, 1.6D, 0.02D);
        }
        if (changed) level.playSound(null, core, open ? net.minecraft.sounds.SoundEvents.WOODEN_DOOR_OPEN : net.minecraft.sounds.SoundEvents.WOODEN_DOOR_CLOSE,
                net.minecraft.sounds.SoundSource.BLOCKS, 0.8F, open ? 0.8F : 0.7F);
    }
}
