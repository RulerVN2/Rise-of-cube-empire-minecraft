package com.aoe2mod.entity.goal;

import com.aoe2mod.block.OwnedBlockEntity;
import com.aoe2mod.building.BuildingExits;
import com.aoe2mod.building.BuildingHealth;
import com.aoe2mod.building.Garrison;
import com.aoe2mod.entity.AoeUnitEntity;
import com.aoe2mod.entity.GarrisonAgent;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/** Đi tới công trình (hoặc xe ram) đã được lệnh rồi chui vào; hết hạn hoặc mục tiêu mất thì bỏ lệnh. Ưu tiên cao nhất (0) để thắng mọi hành vi khác. */
public class GarrisonGoal extends Goal {
    private final PathfinderMob mob;
    private final GarrisonAgent agent;
    private int repath;

    public GarrisonGoal(PathfinderMob mob) {
        this.mob = mob;
        this.agent = (GarrisonAgent) mob;
        setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() { return agent.garrisonCore() != null || agent.garrisonRam() >= 0; }

    @Override
    public boolean canContinueToUse() { return canUse(); }

    @Override
    public void start() { repath = 0; }

    private void clear() { agent.orderGarrison(null, -1, 0); }

    @Override
    public void tick() {
        if (!(mob.level() instanceof ServerLevel sl)) return;
        if (mob.tickCount > agent.garrisonUntil()) { clear(); return; }
        BlockPos core = agent.garrisonCore();
        if (core != null) {
            OwnedBlockEntity be = BuildingHealth.at(sl, core);
            if (be == null) { clear(); return; }
            if (BuildingExits.atEdge(core, be.getKind(), mob.position())) {          // tới mép công trình: chui vào
                Garrison.enter(sl, be, mob);
                clear();
                return;
            }
            if (--repath <= 0) {
                repath = 10;
                BlockPos p = BuildingExits.approachPoint(sl, core, be.getKind(), mob.blockPosition());
                if (p != null) mob.getNavigation().moveTo(p.getX() + 0.5D, p.getY(), p.getZ() + 0.5D, 1.15D);
            }
            return;
        }
        if (!(sl.getEntity(agent.garrisonRam()) instanceof AoeUnitEntity ram) || !ram.isAlive()) { clear(); return; }
        if (mob.distanceTo(ram) <= (ram.isShip() ? 7.0F : 2.8F)) {                                           // tới sát xe ram: lên xe
            Garrison.board(sl, ram, mob);
            clear();
            return;
        }
        if (--repath <= 0) {
            repath = 10;
            mob.getNavigation().moveTo(ram, 1.15D);
        }
    }
}
