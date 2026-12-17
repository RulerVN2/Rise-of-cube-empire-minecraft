package com.solegendary.reignofnether.unit.units.illagers;

import com.solegendary.reignofnether.resources.ResourceCost;
import com.solegendary.reignofnether.resources.ResourceCosts;
import com.solegendary.reignofnether.unit.units.villagers.VillagerUnit;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** ROCE (Illager): the Slave, the Illager worker. All worker logic (gather, build, repair, farm, professions) is RoN's
 *  VillagerUnit; only the cost, the crop it replants (potatoes, for the Potato Farm) and the look (Wild Pillager) differ. */
public class SlaveUnit extends VillagerUnit {

    public SlaveUnit(EntityType<? extends Vindicator> entityType, Level level) {
        super(entityType, level);
    }

    /** Call to Arms is a Villager (Town Centre) mechanic: the Slave has no such ability or button. */
    private static final com.solegendary.reignofnether.ability.Abilities SLAVE_ABILITIES = new com.solegendary.reignofnether.ability.Abilities();
    @Override public com.solegendary.reignofnether.ability.Abilities getAbilities() { return SLAVE_ABILITIES; }
    @Override public void updateAbilityButtons() { }

    @Override
    public ResourceCost getCost() { return ResourceCosts.SLAVE; }

    @Override
    public BlockState getReplantBlockState() { return Blocks.POTATOES.defaultBlockState(); }
}
