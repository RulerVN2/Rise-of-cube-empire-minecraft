package com.solegendary.reignofnether.unit.units.ancient;

import com.solegendary.reignofnether.resources.ResourceCost;
import com.solegendary.reignofnether.resources.ResourceCosts;
import com.solegendary.reignofnether.unit.Relationship;
import com.solegendary.reignofnether.unit.UnitServerEvents;
import com.solegendary.reignofnether.unit.interfaces.AncientAnimated;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;
import com.solegendary.reignofnether.unit.units.villagers.RoceVillagerSoldier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;

/** ROCE (Ancient, Colossus): Gladiator, two axes. Each swing chops twice, one arm after the other; every third swing is a two-handed slam
 *  that hits everything around the spot. Model by the project owner. */
public class GladiatorUnit extends RoceVillagerSoldier implements AncientAnimated {
    final static public float maxHealth = 220f, movementSpeed = 0.24f, attackDamage = 8f, attacksPerSecond = 0.4f, attackRange = 2f, armorValue = 4f, rangedDamageResist = 0.1f;

    public GladiatorUnit(EntityType<? extends Vindicator> type, Level level) { super(type, level); }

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
    @Override public ResourceCost getCost() { return ResourceCosts.GLADIATOR; }
    @Override public String blowClip() { return getSwings() % 3 == 0 ? "slam" : "attack"; }
    @Override public float blowImpact() { return getSwings() % 3 == 0 ? 1.1F : 0.6F; }

    public static final float SLAM_DAMAGE = 18f, SLAM_RADIUS = 2.5f;
    private static final EntityDataAccessor<Integer> SWINGS = SynchedEntityData.defineId(GladiatorUnit.class, EntityDataSerializers.INT);
    private Entity secondChop;
    private int secondChopTicks = 0;

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(SWINGS, 1);
    }

    public int getSwings() { return this.entityData.get(SWINGS); }

    @Override public float getBonusMeleeRange() { return 0.6f; }

    /** a unit's blow always does its attack damage, so the slam raises that for as long as it lasts */
    private boolean slamming = false;
    @Override public float getUnitAttackDamage() { return slamming ? SLAM_DAMAGE : super.getUnitAttackDamage(); }

    @Override
    public boolean doHurtTarget(@NotNull Entity target) {
        int swing = getSwings() + 1;
        this.entityData.set(SWINGS, swing);
        if (swing % 3 == 0) {
            secondChop = null;
            boolean hit = false;
            slamming = true;
            for (LivingEntity victim : level().getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate(SLAM_RADIUS)))
                if (victim != this && victim.isAlive()
                        && (victim == target || UnitServerEvents.getUnitToEntityRelationship(this, victim) == Relationship.HOSTILE))
                    hit |= victim.hurt(damageSources().mobAttack(this), SLAM_DAMAGE);
            slamming = false;
            playSound(SoundEvents.ANVIL_LAND, 0.6F, 0.6F);
            return hit;
        }
        boolean hit = super.doHurtTarget(target);
        secondChop = target;
        secondChopTicks = 10;
        return hit;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide() || secondChop == null || --secondChopTicks > 0) return;
        if (isAlive() && secondChop.isAlive() && distanceTo(secondChop) <= 4) {
            secondChop.invulnerableTime = 0;
            super.doHurtTarget(secondChop);
        }
        secondChop = null;
    }
}
