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
 * Gates (Palisade Gate / Stone Gate, v125): a passage 4 wide, 4 high in the middle (local x = 2..5, y = 0..3, any z), the core sits in the passage without collision.
 * The doors are template blocks: CLOSED = blocks present, OPEN = air. Default OPEN; CLOSED when an enemy is within 10 blocks,
 * unless own / allied troops stand right at the gate (within 2.5 blocks), then it stays open for them. The server checks every 10 ticks.
 */
public final class GateLogic {
    public static final int DOOR_X0 = 2, DOOR_X1 = 5, DOOR_H = 4;   // v290: passage 4 wide, 4 high (gate 8 wide)
    private static final double FOE_RANGE = 10.0D, FRIEND_RANGE = 2.5D;

    private GateLogic() {}

    private static boolean isDoor(Building b, int x, int y) {
        return x >= DOOR_X0 && x <= DOOR_X1 && y < DOOR_H && !(x == b.width / 2 && y == 0);
    }

    public static void tick(ServerLevel level, OwnedBlockEntity be) {
        if ((level.getGameTime() + be.getBlockPos().getX() * 3L + be.getBlockPos().getZ()) % 10 != 0) return;
        apply(level, be);
    }

    /** Recompute the gate state at once (auto / held open / held closed) then open or close if needed. */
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

    /** Open / close the gate if the current state differs. */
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
                if (cur.getBlock() != e.state().getBlock()) continue;                          // don't break foreign blocks (e.g. barrier, another building)
                level.setBlock(p, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
                changed = true;
            } else {
                if (!cur.isAir()) continue;
                level.setBlock(p, e.state().rotate(r), 3);
                changed = true;
            }
        }
        if (changed) {                                                                   // v300: dust + smoke wisp in the passage to show the gate closing / opening
            Building bb = b;
            BlockPos mid = BuildingPlacement.worldPos(core, bb, (DOOR_X0 + DOOR_X1) / 2, 1, bb.depth / 2, r);
            level.sendParticles(open ? net.minecraft.core.particles.ParticleTypes.CLOUD : net.minecraft.core.particles.ParticleTypes.POOF,
                    mid.getX() + 0.5D, mid.getY() + 1.0D, mid.getZ() + 0.5D, 14, 1.6D, 1.0D, 1.6D, 0.02D);
        }
        if (changed) level.playSound(null, core, open ? net.minecraft.sounds.SoundEvents.WOODEN_DOOR_OPEN : net.minecraft.sounds.SoundEvents.WOODEN_DOOR_CLOSE,
                net.minecraft.sounds.SoundSource.BLOCKS, 0.8F, open ? 0.8F : 0.7F);
    }
}
