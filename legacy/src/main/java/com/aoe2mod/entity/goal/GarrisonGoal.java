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

/** Walk to the ordered building (or ram) and get in; drop the order on timeout or lost target. Top priority (0) to beat every other behaviour. */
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
            if (BuildingExits.atEdge(core, be.getKind(), mob.position())) {          // at the building edge: get in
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
        if (mob.distanceTo(ram) <= (ram.isShip() ? 7.0F : 2.8F)) {                                           // beside the ram: board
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
