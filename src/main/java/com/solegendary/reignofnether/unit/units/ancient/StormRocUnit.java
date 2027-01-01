package com.solegendary.reignofnether.unit.units.ancient;

import com.solegendary.reignofnether.entities.RoceShell;
import com.solegendary.reignofnether.registrars.AttributeRegistrar;
import com.solegendary.reignofnether.resources.ResourceCost;
import com.solegendary.reignofnether.resources.ResourceCosts;
import com.solegendary.reignofnether.roce.AncientShots;
import com.solegendary.reignofnether.unit.interfaces.AncientAnimated;
import com.solegendary.reignofnether.unit.interfaces.Unit;
import com.solegendary.reignofnether.unit.units.piglins.GyrodyneUnit;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** ROCE (Ancient, Colossus): Storm Roc, a great bird whose rider throws a heavy mace down. It flies like the Gyrodyne.
 *  Model by the project owner. */
public class StormRocUnit extends GyrodyneUnit implements AncientAnimated, com.solegendary.reignofnether.unit.interfaces.DirectHitShooter {
    final static public float attackDamage = 14f, attacksPerSecond = 0.33f, maxHealth = 90f, armorValue = 0f, movementSpeed = 0.3f, attackRange = 14f, aggroRange = 14f;
    public static final int RELEASE_TICK = 15, CLIP_TICKS = 40;
    private static final EntityDataAccessor<Integer> ACT_AGE = SynchedEntityData.defineId(StormRocUnit.class, EntityDataSerializers.INT);
    private LivingEntity actTarget;
    private Vec3 actPoint;
    // the mace comes down on the head, where its blast (measured from the feet) is weak: a direct hit deals the attack damage
    private LivingEntity directHit;
    @Override public LivingEntity getDirectHit() { return directHit; }
    @Override public void setDirectHit(LivingEntity victim) { directHit = victim; }

    public StormRocUnit(EntityType<? extends Ghast> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder createAttributes() {
        return Unit.createDefaultAttributes()
                .add(Attributes.ATTACK_DAMAGE, attackDamage)
                .add(Attributes.MOVEMENT_SPEED, movementSpeed)
                .add(Attributes.MAX_HEALTH, maxHealth)
                .add(Attributes.ARMOR, armorValue)
                .add(AttributeRegistrar.ATTACK_DAMAGE.get(), attackDamage)
                .add(AttributeRegistrar.ATTACKS_PER_SECOND.get(), attacksPerSecond)
                .add(AttributeRegistrar.ATTACK_RANGE.get(), attackRange)
                .add(AttributeRegistrar.AGGRO_RANGE.get(), aggroRange)
                .add(AttributeRegistrar.SIGHT_RANGE.get(), 24)
                .add(AttributeRegistrar.RANGED_DAMAGE_RESIST.get(), 0)
                .add(AttributeRegistrar.MAGIC_DAMAGE_RESIST.get(), 0);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(ACT_AGE, -1);
    }

    @Override public ResourceCost getCost() { return ResourceCosts.STORM_ROC; }
    @Override protected boolean disarmsNearGround() { return false; }
    // doubled in onExplosion: 12 a mace, about 4 a second, as a Rocket Soldier; half a Demolisher
    @Override public float getBuildingDamage() { return 6f; }
    @Override protected SoundEvent getHurtSound(DamageSource src) { return SoundEvents.PHANTOM_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.PHANTOM_DEATH; }

    @Override public String idleClip() { return "hover"; }
    @Override public String moveClip() { return "fly"; }
    @Override public String actClip() { return this.entityData.get(ACT_AGE) >= 0 ? "throw" : null; }
    @Override public int actClipAge() { return this.entityData.get(ACT_AGE); }

    @Override
    public void performUnitRangedAttack(LivingEntity target, float velocity) { startThrow(target, target.position()); }

    @Override
    public void performUnitRangedAttack(double x, double y, double z, float velocity) { startThrow(null, new Vec3(x, y, z)); }

    private void startThrow(LivingEntity target, Vec3 point) {
        if (level().isClientSide() || this.entityData.get(ACT_AGE) >= 0) return;
        actTarget = target;
        actPoint = point;
        this.entityData.set(ACT_AGE, 0);
    }

    @Override
    public void tick() {
        super.tick();
        int age = this.entityData.get(ACT_AGE);
        if (level().isClientSide() || age < 0) return;
        if (age == RELEASE_TICK && isAlive()) {
            LivingEntity target = actTarget != null && actTarget.isAlive() ? actTarget : null;
            double yaw = Math.toRadians(getYRot());
            Vec3 from = position().add(-Math.sin(yaw) * 1.1 - Math.cos(yaw) * 0.7, 1.65, Math.cos(yaw) * 1.1 - Math.sin(yaw) * 0.7);
            AncientShots.lob(this, target, actPoint, from, RoceShell.SOUL_MACE, 1.5F, 0.9);
        }
        this.entityData.set(ACT_AGE, age + 1 >= CLIP_TICKS ? -1 : age + 1);
    }
}
