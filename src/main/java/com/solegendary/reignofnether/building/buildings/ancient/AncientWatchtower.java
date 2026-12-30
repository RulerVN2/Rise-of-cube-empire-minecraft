package com.solegendary.reignofnether.building.buildings.ancient;

import com.solegendary.reignofnether.building.BuildingPlacement;
import com.solegendary.reignofnether.building.BuildingUtils;
import com.solegendary.reignofnether.building.addon.GarrisonableBuildingAddon;
import com.solegendary.reignofnether.registrars.BlockRegistrar;
import com.solegendary.reignofnether.resources.ResourceCosts;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;

/** ROCE (Ancient): the Watchtower, 5 x 12 x 5. Up to 3 units stand on its deck. */
public class AncientWatchtower extends AncientBuilding implements GarrisonableBuildingAddon {

    public AncientWatchtower() {
        super("ancient_watchtower", "Ancient Watchtower", ResourceCosts.ANCIENT_WATCHTOWER, false, 240,
                () -> BlockRegistrar.ANCIENT_WATCHTOWER_CORE, Blocks.DEEPSLATE_TILES);
        setActiveAddon(GarrisonableBuildingAddon.class, this, true);
    }

    public int getAttackRange() { return 24; }
    public int getExternalAttackRangeBonus() { return 10; }

    @Override
    public BlockPos getEntryPosition(BuildingPlacement placement) {
        return placement.originPos.offset(BuildingUtils.rotatePos(new BlockPos(2, 9, 2), placement.rotation));
    }

    @Override
    public BlockPos getExitPosition(BuildingPlacement placement) {
        return placement.originPos.offset(BuildingUtils.rotatePos(new BlockPos(2, 1, 2), placement.rotation));
    }

    @Override
    public int getCapacity() { return 3; }

    public boolean canDestroyBlock(BlockPos relativeBp, BuildingPlacement placement) {
        return relativeBp.getY() != 8 && relativeBp.getY() != 9;     // the deck floor and its fence
    }
}
