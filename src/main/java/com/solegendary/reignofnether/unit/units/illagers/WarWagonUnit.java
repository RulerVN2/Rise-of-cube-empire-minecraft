package com.solegendary.reignofnether.unit.units.illagers;

import com.solegendary.reignofnether.ability.Abilities;
import com.solegendary.reignofnether.ability.abilities.DeployWarWagon;
import com.solegendary.reignofnether.resources.ResourceCost;
import com.solegendary.reignofnether.resources.ResourceCosts;
import com.solegendary.reignofnether.unit.units.villagers.RoceVillagerSoldier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** ROCE (Illager, Siege Camp): War Wagon. A mobile war camp: it does not fight, but "Deploy" unpacks it into a Mini War Camp
 *  (Raider / Vindicator / Pillager) and the camp can be packed back into a wagon (see roce/WarWagon). Model: Blockbench "War Wagon". */
public class WarWagonUnit extends RoceVillagerSoldier {
    final static public float maxHealth = 70f, movementSpeed = 0.30f, armorValue = 4f;

    private static final Abilities WAGON_ABILITIES = new Abilities();
    static { WAGON_ABILITIES.add(new DeployWarWagon()); }

    public WarWagonUnit(EntityType<? extends Vindicator> entityType, Level level) { super(entityType, level); }

    public static AttributeSupplier.Builder createAttributes() {
        return roceAttributes(maxHealth, movementSpeed, 0f, 1f, 2f, armorValue, 0f);
    }

    @Override protected boolean armed() { return false; }
    @Override public boolean canAttackBuildings() { return false; }
    @Override protected VillagerProfession profession() { return null; }
    @Override protected boolean ranged() { return false; }
    @Override protected ItemStack mainHandItem() { return ItemStack.EMPTY; }
    @Override protected float roceDamage() { return 0f; }
    @Override protected float roceAttacksPerSecond() { return 1f; }
    @Override protected float roceSpeed() { return movementSpeed; }
    @Override protected float roceArmor() { return armorValue; }
    @Override public ResourceCost getCost() { return ResourceCosts.WAR_WAGON; }
    @Override public Abilities getAbilities() { return WAGON_ABILITIES; }
    @Override public void updateAbilityButtons() { }
}
