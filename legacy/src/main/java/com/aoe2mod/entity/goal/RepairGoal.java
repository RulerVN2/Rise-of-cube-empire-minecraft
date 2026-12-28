package com.aoe2mod.entity.goal;

import com.aoe2mod.block.OwnedBlockEntity;
import com.aoe2mod.building.BuildingExits;
import com.aoe2mod.building.BuildingHealth;
import com.aoe2mod.entity.VillagerUnit;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/** v684 (like RoN BuildRepairGoal): villagers walk up to their damaged building and rebuild lost blocks one by one, restoring health. Free. */
public class RepairGoal extends Goal {
    private final VillagerUnit villager;
    private int repath, swing, work;

    public RepairGoal(VillagerUnit villager) {
        this.villager = villager;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override public boolean canUse() { return villager.getRepairTarget() != null && !villager.level().isClientSide; }
    @Override public boolean canContinueToUse() { return canUse(); }
    @Override public void stop() { villager.setActivity(VillagerUnit.ACT_IDLE, 0); }

    @Override
    public void tick() {
        BlockPos core = villager.getRepairTarget();
        if (core == null || !(villager.level() instanceof ServerLevel level)) return;
        if (!(level.getBlockEntity(core) instanceof OwnedBlockEntity be) || !BuildingHealth.needsRepair(be)) {
            villager.setRepairTarget(null);
            return;
        }
        AABB fp = be.hitbox();
        Vec3 pos = villager.position();
        villager.getLookControl().setLookAt(fp.getCenter().x, fp.getCenter().y, fp.getCenter().z);
        double gx = Math.max(Math.max(fp.minX - pos.x, 0.0D), pos.x - fp.maxX), gz = Math.max(Math.max(fp.minZ - pos.z, 0.0D), pos.z - fp.maxZ);
        boolean near = gx * gx + gz * gz <= 3.0D * 3.0D && Math.abs(pos.y - fp.minY) <= 8.0D;
        villager.setActivity(near ? VillagerUnit.ACT_BUILDING : VillagerUnit.ACT_MOVING, 0);
        if (!near) {
            villager.setBuildingNow(false);
            if (--repath <= 0) {
                repath = 15;
                BlockPos p = BuildingExits.standNear(level, (int) Math.floor(Math.max(fp.minX - 1.0D, Math.min(fp.maxX + 1.0D, pos.x))),
                        (int) Math.floor(Math.max(fp.minZ - 1.0D, Math.min(fp.maxZ + 1.0D, pos.z))), (int) fp.minY);
                if (p != null) villager.moveToSmart(p, 1.15D, 0);
            }
            return;
        }
        villager.getNavigation().stop();
        villager.setBuildingNow(true);
        if (++work % 12 == 0) {                                          // rebuild a block every ~0.6 s
            BuildingHealth.repairStep(level, be);
            villager.swing(InteractionHand.MAIN_HAND);
            level.playSound(null, villager.blockPosition(), SoundEvents.WOOD_HIT, SoundSource.NEUTRAL, 0.4F, 1.1F + villager.getRandom().nextFloat() * 0.3F);
        }
    }
}
