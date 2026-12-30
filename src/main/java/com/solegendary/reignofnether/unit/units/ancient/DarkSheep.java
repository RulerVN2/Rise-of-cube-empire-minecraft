package com.solegendary.reignofnether.unit.units.ancient;

import com.solegendary.reignofnether.building.BuildingPlacement;
import com.solegendary.reignofnether.building.BuildingServerEvents;
import com.solegendary.reignofnether.building.buildings.placements.PasturePlacement;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** ROCE (Ancient): the livestock of the Pasture. It stands still (no AI), only the owner's units can hurt it (roce.PastureAnimals),
 *  and it gives a Peasant 75 food. It leaves no experience, so the Sculk Catalysts of the pen do not spread from the slaughter. */
public class DarkSheep extends Sheep {

    public DarkSheep(EntityType<? extends Sheep> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createDarkSheepAttributes() {
        return Sheep.createAttributes().add(Attributes.MAX_HEALTH, 20.0D);
    }

    @Override public int getExperienceReward() { return 0; }

    /** no shearing, feeding or breeding: it is only meat */
    @Override public InteractionResult mobInteract(Player player, InteractionHand hand) { return InteractionResult.PASS; }

    @Override
    public void tick() {
        super.tick();
        // a Pasture that was destroyed or demolished takes its sheep with it
        if (level().isClientSide() || tickCount < 200 || tickCount % 40 != 0 || !getPersistentData().contains(PasturePlacement.HOME_TAG))
            return;
        BlockPos home = BlockPos.of(getPersistentData().getLong(PasturePlacement.HOME_TAG));
        for (BuildingPlacement building : BuildingServerEvents.getBuildings())
            if (building instanceof PasturePlacement && building.originPos.equals(home))
                return;
        discard();
    }
}
