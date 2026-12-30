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

import com.solegendary.reignofnether.unit.interfaces.Unit;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

/** ROCE (Ancient, Ancient Monastery): Plague Doctor. It poisons an enemy from a distance, and throws a flask of blood at a wounded friend
 *  nearby. Model by the project owner (base: Beakmask Plague Doctor by @yair, CC BY 4.0). */
public class PlagueDoctorUnit extends RoceClipUnit implements AncientAnimated {
    final static public float maxHealth = 45f, movementSpeed = 0.25f, attackDamage = 4f, attacksPerSecond = 0.3f, attackRange = 12f, armorValue = 1f, rangedDamageResist = 0f;

    public PlagueDoctorUnit(EntityType<? extends Vindicator> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder createAttributes() {
        return roceAttributes(maxHealth, movementSpeed, attackDamage, attacksPerSecond, attackRange, armorValue, rangedDamageResist);
    }

    @Override protected float roceDamage() { return attackDamage; }
    @Override protected float roceAttacksPerSecond() { return attacksPerSecond; }
    @Override protected float roceSpeed() { return movementSpeed; }
    @Override protected float roceArmor() { return armorValue; }
    @Override public ResourceCost getCost() { return ResourceCosts.PLAGUE_DOCTOR; }
    @Override public int actClipAge() { return getActAge(); }
    public static final float HEAL = 14f;
    public static final int HEAL_COOLDOWN = 6 * 20, POISON_TICKS = 6 * 20;
    public static final double HEAL_REACH = 10;
    private int healCooldown = 40;

    @Override protected int releaseTick(boolean melee) { return melee ? 12 : 11; }
    @Override protected int clipTicks(boolean melee) { return melee ? 28 : 32; }
    @Override public String actClip() { return getActAge() < 0 ? null : isActMelee() ? "throw_heal" : "cast_poison"; }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide() || !isAlive() || --healCooldown > 0 || getActAge() >= 0 || tickCount % 5 != 0) return;
        LivingEntity worst = null;
        for (LivingEntity friend : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(HEAL_REACH)))
            if (friend != this && friend.isAlive() && friend instanceof Unit unit && unit.getOwnerName().equals(getOwnerName())
                    && friend.getHealth() <= friend.getMaxHealth() - HEAL * 0.5F && distanceTo(friend) <= HEAL_REACH
                    && (worst == null || friend.getHealth() / friend.getMaxHealth() < worst.getHealth() / worst.getMaxHealth()))
                worst = friend;
        if (worst != null && getNavigation().isDone()) {
            start(worst, worst.position(), true);
            healCooldown = HEAL_COOLDOWN;
        }
    }

    @Override
    protected void release(LivingEntity target, Vec3 point, boolean heal) {
        if (target == null) return;
        if (heal) {
            target.heal(HEAL);
            if (level() instanceof ServerLevel sl)
                sl.sendParticles(ParticleTypes.HEART, target.getX(), target.getY() + target.getBbHeight(), target.getZ(), 5, 0.3, 0.3, 0.3, 0);
            playSound(SoundEvents.SPLASH_POTION_BREAK, 0.8F, 1.0F);
        } else {
            target.hurt(damageSources().indirectMagic(this, this), getUnitAttackDamage());
            target.addEffect(new MobEffectInstance(MobEffects.POISON, POISON_TICKS, 0), this);
            if (level() instanceof ServerLevel sl)
                sl.sendParticles(ParticleTypes.ENTITY_EFFECT, target.getX(), target.getY() + 1, target.getZ(), 16, 0.3, 0.5, 0.3, 0);
            playSound(SoundEvents.WITCH_THROW, 1.0F, 0.8F);
        }
    }
}
