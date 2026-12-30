package com.solegendary.reignofnether.building.buildings.placements;

import com.solegendary.reignofnether.building.Building;
import com.solegendary.reignofnether.building.BuildingBlock;
import com.solegendary.reignofnether.building.BuildingPlacement;
import com.solegendary.reignofnether.registrars.EntityRegistrar;
import com.solegendary.reignofnether.resources.ResourceName;
import com.solegendary.reignofnether.resources.Resources;
import com.solegendary.reignofnether.resources.ResourcesClientboundPacket;
import com.solegendary.reignofnether.resources.ResourcesServerEvents;
import com.solegendary.reignofnether.roce.PastureAnimals;
import com.solegendary.reignofnether.unit.UnitServerEvents;
import com.solegendary.reignofnether.unit.interfaces.Unit;
import com.solegendary.reignofnether.unit.interfaces.WorkerUnit;
import com.solegendary.reignofnether.unit.packets.UnitSyncClientboundPacket;
import com.solegendary.reignofnether.unit.units.ancient.DarkSheep;
import com.solegendary.reignofnether.unit.units.ancient.PeasantUnit;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.Rotation;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** ROCE (Ancient): the Pasture. It keeps up to 2 Dark Sheep in the pen and 2 Peasants who slaughter them for food.
 *  A Peasant belongs to the pen through a tag on itself; any other order of the player removes it (UnitActionItem). */
public class PasturePlacement extends BuildingPlacement {
    /** on a Peasant: the Pasture it works at. On a Dark Sheep: the Pasture it was born in. */
    public static final String WORKER_TAG = "rocePasture", HOME_TAG = "rocePastureHome";
    public static final int MAX_WORKERS = 2, MAX_SHEEP = 2, SHEEP_TICKS = 40 * 20;
    private static final int[][] PEN_SPOTS = {{2, 4}, {6, 4}, {4, 6}, {4, 2}};   // free cells of the 9 x 9 pen, beside the hay house

    private int sheepTicks = SHEEP_TICKS - 40;
    private boolean adopted = false;
    private final List<PeasantUnit> builders = new ArrayList<>();   // who was building it on the last tick before it was finished

    public PasturePlacement(Building building, Level level, BlockPos originPos, Rotation rotation, String ownerName, ArrayList<BuildingBlock> blocks, boolean isCapitol) {
        super(building, level, originPos, rotation, ownerName, blocks, isCapitol);
        // the drawing has the gate closed; it stays open so that the Peasants can walk in (the sheep have no AI and cannot leave)
        for (BuildingBlock block : getBlocks())
            if (block.getBlockState().getBlock() instanceof FenceGateBlock)
                block.setBlockState(block.getBlockState().setValue(FenceGateBlock.OPEN, true));
    }

    public List<DarkSheep> sheep() {
        return level.getEntitiesOfClass(DarkSheep.class,
                new net.minecraft.world.phys.AABB(minCorner, maxCorner.offset(1, 1, 1)).inflate(1), LivingEntity::isAlive);
    }

    public List<PeasantUnit> workers() {
        List<PeasantUnit> list = new ArrayList<>();
        for (LivingEntity le : UnitServerEvents.getAllUnits())
            if (le instanceof PeasantUnit peasant && peasant.isAlive() && peasant.level() == level && worksHere(peasant))
                list.add(peasant);
        return list;
    }

    public boolean worksHere(PeasantUnit peasant) {
        return peasant.getPersistentData().contains(WORKER_TAG) && peasant.getPersistentData().getLong(WORKER_TAG) == originPos.asLong()
                && peasant.getOwnerName().equals(ownerName);
    }

    /** takes the Peasant on if there is room for it */
    public boolean assign(PeasantUnit peasant) {
        if (level.isClientSide() || !isBuilt || !peasant.getOwnerName().equals(ownerName))
            return false;
        if (!worksHere(peasant) && workers().size() >= MAX_WORKERS)
            return false;
        peasant.getGatherResourceGoal().setTargetResourceName(ResourceName.NONE);
        peasant.getPersistentData().putLong(WORKER_TAG, originPos.asLong());
        return true;
    }

    public static void release(Unit unit) {
        if (unit instanceof PeasantUnit peasant)
            peasant.getPersistentData().remove(WORKER_TAG);
    }

    @Override
    public void tick(Level tickLevel) {
        super.tick(tickLevel);
        if (tickLevel.isClientSide() || !(level instanceof ServerLevel serverLevel))
            return;
        if (!isBuilt) {
            builders.clear();
            for (LivingEntity le : UnitServerEvents.getAllUnits())
                if (le instanceof PeasantUnit peasant && peasant.getBuildRepairGoal().getBuildingTarget() == this)
                    builders.add(peasant);
            return;
        }
        if (++sheepTicks >= SHEEP_TICKS && sheep().size() < MAX_SHEEP && spawnSheep(serverLevel))
            sheepTicks = 0;
        if (serverLevel.getGameTime() % 10 != 0)
            return;
        if (!adopted) {                                 // first its builders, then any Peasant that stands idle beside it
            adopted = true;
            for (PeasantUnit peasant : builders) {
                var next = peasant.getBuildRepairGoal().getBuildingTarget();
                if (peasant.isAlive() && (next == null || next == this))   // not one that has gone on to build something else
                    assign(peasant);
            }
            builders.clear();
            for (LivingEntity le : UnitServerEvents.getAllUnits())
                if (le instanceof PeasantUnit peasant && peasant.isAlive() && peasant.level() == level
                        && peasant.distanceToSqr(centrePos.getCenter()) < 24 * 24 && WorkerUnit.isIdle(peasant))
                    assign(peasant);
        }
        for (PeasantUnit peasant : workers())
            direct(peasant);
    }

    private void direct(PeasantUnit peasant) {
        var building = peasant.getBuildRepairGoal().getBuildingTarget();
        if (building != null && building != this)
            return;                                     // sent to build or repair something else
        var returning = peasant.getReturnResourcesGoal();
        if (returning.getBuildingTarget() != null)
            return;
        if (Unit.atThresholdResources(peasant)) {
            peasant.getTargetGoal().setTarget(null);
            returning.returnToClosestBuilding();
            if (returning.getBuildingTarget() == null)
                bank(peasant);                          // no storage yet (the Ancient faction has none): the pen takes it
            return;
        }
        if (peasant.getTargetGoal().getTarget() instanceof DarkSheep target && target.isAlive())
            return;
        sheep().stream().min(Comparator.comparingDouble(peasant::distanceToSqr))
                .ifPresent(nearest -> peasant.getTargetGoal().setTarget(nearest));
    }

    private void bank(PeasantUnit peasant) {
        Resources res = Resources.getTotalResourcesFromItems(peasant.getItems());
        res.ownerName = ownerName;
        ResourcesServerEvents.addSubtractResources(res);
        ResourcesClientboundPacket.showFloatingText(res, peasant.getOnPos());
        peasant.getItems().clear();
        UnitSyncClientboundPacket.sendSyncResourcesPacket(peasant);
    }

    private boolean spawnSheep(ServerLevel serverLevel) {
        for (int[] spot : PEN_SPOTS) {
            BlockPos pos = minCorner.offset(spot[0], 0, spot[1]);
            if (!serverLevel.getBlockState(pos).isAir() || sheep().stream().anyMatch(s -> s.blockPosition().equals(pos)))
                continue;
            DarkSheep animal = PastureAnimals.spawn(serverLevel, EntityRegistrar.DARK_SHEEP.get(), pos, ownerName);
            if (animal == null)
                return false;
            animal.getPersistentData().putLong(HOME_TAG, originPos.asLong());
            return true;
        }
        return false;
    }
}
