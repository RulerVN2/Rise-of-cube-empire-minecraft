package com.solegendary.reignofnether.unit.units.ancient;

import com.solegendary.reignofnether.resources.ResourceCost;
import com.solegendary.reignofnether.resources.ResourceCosts;
import com.solegendary.reignofnether.unit.interfaces.AncientAnimated;
import com.solegendary.reignofnether.unit.units.villagers.RoceVillagerSoldier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;

/** ROCE (Ancient, Ancient Fort): Cataphract, heavy cavalry with sword and shield. Model by the project owner. */
public class CataphractUnit extends RoceVillagerSoldier implements AncientAnimated {
    final static public float maxHealth = 170f, movementSpeed = 0.3f, attackDamage = 12f, attacksPerSecond = 0.5f, attackRange = 2f, armorValue = 8f, rangedDamageResist = 0.25f;

    public CataphractUnit(EntityType<? extends Vindicator> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder createAttributes() {
        return roceAttributes(maxHealth, movementSpeed, attackDamage, attacksPerSecond, attackRange, armorValue, rangedDamageResist);
    }

    @Override @Nullable protected VillagerProfession profession() { return null; }
    @Override protected boolean ranged() { return false; }
    @Override protected ItemStack mainHandItem() { return ItemStack.EMPTY; }   // the weapons are part of the model
    @Override protected float roceDamage() { return attackDamage; }
    @Override protected float roceAttacksPerSecond() { return attacksPerSecond; }
    @Override protected float roceSpeed() { return movementSpeed; }
    @Override protected float roceArmor() { return armorValue; }
    @Override public ResourceCost getCost() { return ResourceCosts.CATAPHRACT; }
    @Override public String runClip() { return "gallop"; }
    @Override public float blowImpact() { return 0.55F; }
    @Override public float getBonusMeleeRange() { return 0.6f; }
}
