package com.solegendary.reignofnether.unit.units.ancient;

import com.solegendary.reignofnether.resources.ResourceCost;
import com.solegendary.reignofnether.resources.ResourceCosts;
import com.solegendary.reignofnether.unit.interfaces.AncientAnimated;
import com.solegendary.reignofnether.unit.units.villagers.RoceClipUnit;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import com.solegendary.reignofnether.roce.AncientShots;
import com.solegendary.reignofnether.roce.RoceShipBolt;

/** ROCE (Ancient, Colossus): Kipchack, a horse archer who looses three arrows at once. Model by the project owner. */
public class KipchackUnit extends RoceClipUnit implements AncientAnimated {
    final static public float maxHealth = 85f, movementSpeed = 0.32f, attackDamage = 4f, attacksPerSecond = 0.35f, attackRange = 16f, armorValue = 2f, rangedDamageResist = 0.1f;

    public KipchackUnit(EntityType<? extends Vindicator> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder createAttributes() {
        return roceAttributes(maxHealth, movementSpeed, attackDamage, attacksPerSecond, attackRange, armorValue, rangedDamageResist);
    }

    @Override protected float roceDamage() { return attackDamage; }
    @Override protected float roceAttacksPerSecond() { return attacksPerSecond; }
    @Override protected float roceSpeed() { return movementSpeed; }
    @Override protected float roceArmor() { return armorValue; }
    @Override public ResourceCost getCost() { return ResourceCosts.KIPCHACK; }
    @Override protected int releaseTick(boolean melee) { return 15; }
    @Override protected int clipTicks(boolean melee) { return 30; }
    @Override public int actClipAge() { return getActAge(); }
    @Override public String runClip() { return "gallop"; }
    @Override public String actClip() { return getActAge() >= 0 ? "volley" : null; }

    @Override
    protected void release(LivingEntity target, Vec3 point, boolean melee) {
        for (int turn : new int[]{-3, 0, 3})
            AncientShots.bolt(this, target, point, modelPoint(0, 36, -12), RoceShipBolt.ANCIENT_ARROW, getUnitAttackDamage(), turn);
    }
}
