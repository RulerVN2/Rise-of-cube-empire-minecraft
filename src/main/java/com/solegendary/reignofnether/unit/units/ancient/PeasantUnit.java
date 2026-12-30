package com.solegendary.reignofnether.unit.units.ancient;

import com.solegendary.reignofnether.building.Buildings;
import com.solegendary.reignofnether.hud.buttons.Button;
import com.solegendary.reignofnether.resources.ResourceCost;
import com.solegendary.reignofnether.resources.ResourceCosts;
import com.solegendary.reignofnether.unit.units.villagers.VillagerUnit;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.loading.FMLEnvironment;

import java.util.ArrayList;
import java.util.List;

/** ROCE (Ancient): the Peasant, the worker of the fifth faction (sandbox only for now). All worker logic is RoN's VillagerUnit;
 *  it has its own cost and look, no Call to Arms, and builds the Ancient Pasture. */
public class PeasantUnit extends VillagerUnit {

    public PeasantUnit(EntityType<? extends Vindicator> entityType, Level level) {
        super(entityType, level);
    }

    private static final com.solegendary.reignofnether.ability.Abilities NO_ABILITIES = new com.solegendary.reignofnether.ability.Abilities();
    @Override public com.solegendary.reignofnether.ability.Abilities getAbilities() { return NO_ABILITIES; }
    @Override public void updateAbilityButtons() { }

    /** the build menu: what the Ancient faction has so far */
    @Override
    public List<Button> getAbilityButtons() {
        List<Button> buttons = new ArrayList<>();
        if (FMLEnvironment.dist == Dist.CLIENT)
            for (var building : Buildings.ancientFaction())
                buttons.add(building.getBuildButton(null));
        return buttons;
    }

    /** Ore Satchels: half as much again while gathering ore */
    @Override
    public int getMaxResources() {
        int max = super.getMaxResources();
        var gather = getGatherResourceGoal();
        if (gather == null || gather.getTargetResourceName() != com.solegendary.reignofnether.resources.ResourceName.ORE) return max;
        boolean satchels = com.solegendary.reignofnether.roce.RoceTech.has(getOwnerName(),
                com.solegendary.reignofnether.building.production.ProductionItems.RESEARCH_ANCIENT_ORE_CAPACITY, level().isClientSide());
        return satchels ? max * 3 / 2 : max;
    }

    @Override
    public ResourceCost getCost() { return ResourceCosts.PEASANT; }
}
