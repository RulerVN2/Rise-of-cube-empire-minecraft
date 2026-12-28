package com.aoe2mod.entity.goal;

import com.aoe2mod.entity.AoeUnitEntity;
import com.aoe2mod.unit.UnitCommand;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/**
 * MOVE order: walk to the rally point, on arrival (or stuck too long) switch to HOLD.
 * Only repath when the destination changes, the path ended short, or no progress for long (constant repathing made soldiers stutter).
 */
public class UnitMoveGoal extends Goal {
    private final AoeUnitEntity unit;
    private final double speed;
    private BlockPos pathFor;
    private int sinceRepath;
    private int fails;
    private int total;
    private double bestD;
    private int noProgress;
    private double legD = Double.MAX_VALUE;        // ship: distance to destination at the start of this leg

    public UnitMoveGoal(AoeUnitEntity unit, double speed) {
        this.unit = unit;
        this.speed = speed;
        setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() { return unit.getCommand() == UnitCommand.MOVE && unit.getRally() != null && unit.getTarget() == null; }

    @Override public boolean canContinueToUse() { return canUse(); }

    @Override public void start() { pathFor = null; fails = 0; total = 0; bestD = Double.MAX_VALUE; noProgress = 0; }

    @Override
    public void tick() {
        BlockPos r = unit.getRally();
        if (r == null) return;
        double d = unit.distanceToSqr(r.getX() + 0.5, r.getY(), r.getZ() + 0.5);
        if (unit.isAirUnit()) {                              // v605: air hovers high so only horizontal distance counts
            double ax = unit.getX() - (r.getX() + 0.5), az = unit.getZ() - (r.getZ() + 0.5);
            d = ax * ax + az * az;
        }
        if (unit.isShip()) {                                 // v414: ships only use horizontal distance (the click point is the sea bed / shore)
            double hx = unit.getX() - (r.getX() + 0.5), hz = unit.getZ() - (r.getZ() + 0.5);
            d = hx * hx + hz * hz;
            if (unit.getNavigation().isDone() && r.equals(pathFor) && sinceRepath > 4) {
                if (Math.sqrt(legD) - Math.sqrt(d) > 3.0D) pathFor = null;                     // the last leg got closer (long routes go in legs): next leg
                else {                                                                         // no more progress: at the water cell nearest the destination, stop
                    unit.setCommand(UnitCommand.IDLE);
                    return;
                }
            }
        }
        if (d < 4.0D || ++total > (unit.isShip() ? 3600 : 1200)) {                    // arrived (or over 1 min): hold position
            unit.setCommand(UnitCommand.IDLE);
            unit.getNavigation().stop();
            return;
        }
        if (d < bestD - 0.25D) { bestD = d; noProgress = 0; } else noProgress++;
        var nav = unit.getNavigation();
        if (noProgress > 160 && !unit.isAirUnit() && !unit.isShip() && unit.level() instanceof net.minecraft.server.level.ServerLevel sl) {      // v686: stuck long (e.g. Mounted Catapult at a gold deposit): hop to a standable cell 3 blocks toward the destination
            double ex = r.getX() + 0.5 - unit.getX(), ez = r.getZ() + 0.5 - unit.getZ(), el = Math.max(0.01D, Math.sqrt(ex * ex + ez * ez));
            BlockPos p = com.aoe2mod.building.BuildingExits.standNear(sl, (int) Math.floor(unit.getX() + ex / el * 3.0D), (int) Math.floor(unit.getZ() + ez / el * 3.0D), unit.getBlockY());
            if (p != null) unit.teleportTo(p.getX() + 0.5D, p.getY(), p.getZ() + 0.5D);
            noProgress = 0;
        }
        if (unit.pace != null && !unit.isAirUnit() && !unit.isShip() && !nav.isDone()) nav.setSpeedModifier(speed * unit.pace.multiplier(unit));
        sinceRepath++;
        boolean need = !r.equals(pathFor) || (nav.isDone() && sinceRepath > 5) || noProgress > 40;
        if (!need) return;
        if (d < 9.0D && nav.isDone() && pathFor != null && r.equals(pathFor)) {   // next to the destination with no path left (cell taken by an ally): just stop
            unit.setCommand(UnitCommand.IDLE);
            return;
        }
        pathFor = r;
        sinceRepath = 0;
        noProgress = 0;
        legD = d;
        boolean ok = unit.isAirUnit() || unit.isShip() ? nav.moveTo(r.getX() + 0.5, r.getY(), r.getZ() + 0.5, speed) : com.aoe2mod.entity.RtsPath.moveTo(unit, r.getX() + 0.5, r.getY(), r.getZ() + 0.5, unit.pace != null && !unit.isAirUnit() && !unit.isShip() ? speed * unit.pace.multiplier(unit) : speed);
        fails = ok ? 0 : fails + 1;
        if (fails > 6) unit.setCommand(UnitCommand.IDLE);
    }
}
