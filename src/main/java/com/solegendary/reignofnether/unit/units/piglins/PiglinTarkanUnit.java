package com.solegendary.reignofnether.unit.units.piglins;

import com.solegendary.reignofnether.resources.ResourceCost;
import com.solegendary.reignofnether.resources.ResourceCosts;
import com.solegendary.reignofnether.unit.units.villagers.RoceVillagerSoldier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/** ROCE (Nether, Nether Stable): Piglin Tarkan, a Piglin with shield and torch riding an Ember Hoglin (Blockbench model Piglin_Tarkan: gallop / torch_strike).
 *  ONE wide entity (the rider and the mount are only drawn), so every RTS rule works on a single body, like the Camel Rider. Fast melee cavalry:
 *  the torch sets what it hits on fire for 3 seconds, the shield takes the edge off arrows. */
public class PiglinTarkanUnit extends RoceVillagerSoldier {
    final static public float maxHealth = 80f, movementSpeed = 0.34f, attackDamage = 6.0f, attacksPerSecond = 0.5f, armorValue = 3f, rangedDamageResist = 0.15f;
    public static final int TORCH_BURN_SECONDS = 3;

    public PiglinTarkanUnit(EntityType<? extends Vindicator> entityType, Level level) {
        super(entityType, level);
        setMaxUpStep(1.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return roceAttributes(maxHealth, movementSpeed, attackDamage, attacksPerSecond, 2f, armorValue, rangedDamageResist);
    }

    @Override protected VillagerProfession profession() { return null; }
    @Override protected boolean ranged() { return false; }
    @Override protected ItemStack mainHandItem() { return new ItemStack(Items.TORCH); }
    @Override protected float roceDamage() { return attackDamage; }
    @Override protected float roceAttacksPerSecond() { return attacksPerSecond; }
    @Override protected float roceSpeed() { return movementSpeed; }
    @Override protected float roceArmor() { return armorValue; }
    @Override public ResourceCost getCost() { return ResourceCosts.PIGLIN_TARKAN; }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && target instanceof LivingEntity victim && !level().isClientSide())
            victim.setSecondsOnFire(TORCH_BURN_SECONDS);
        return hit;
    }
}
