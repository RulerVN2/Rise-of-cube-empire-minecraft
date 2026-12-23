package com.solegendary.reignofnether.unit.units.monsters;

import com.solegendary.reignofnether.registrars.AttributeRegistrar;
import com.solegendary.reignofnether.resources.ResourceCost;
import com.solegendary.reignofnether.resources.ResourceCosts;
import com.solegendary.reignofnether.roce.RoceTech;
import com.solegendary.reignofnether.unit.Relationship;
import com.solegendary.reignofnether.unit.UnitServerEvents;
import com.solegendary.reignofnether.unit.interfaces.Unit;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** ROCE (The Horde, Stronghold): Abomination, the faction's heavy tank. Model by the project owner. RoN Zombie logic: slow, a very large pool of health.
 *  Poison Aura: Poison I on every living enemy unit within {@link #AURA_RADIUS} blocks, as long as it stays there; undead and engines are immune, several auras do not add up.
 *  Every third blow is a Double Chop: the cleaver of the arm on its back also strikes the target and up to two more enemies beside it for {@link #CHOP_SHARE} of the damage. */
public class AbominationUnit extends ZombieUnit {
    final static public float attackDamage = 7f;
    final static public float attacksPerSecond = 0.5f;
    final static public float maxHealth = 250f;
    final static public float armorValue = 4f;
    final static public float movementSpeed = 0.21f;
    final static public float attackRange = 2;
    final static public float aggroRange = 10;
    final static public float rangedDamageResist = 0.2f;

    public static final int BLOWS_PER_CHOP = 3;
    public static final float CHOP_SHARE = 0.6f;
    public static final double CHOP_RADIUS = 2;
    /** enemies struck by the second cleaver, the target included */
    public static final int CHOP_TARGETS = 3;

    /** the drawn size of the model; the ring of the aura is 3 blocks wide in the model itself */
    public static final float MODEL_SCALE = 1.1f;
    public static final double AURA_RADIUS = 3 * MODEL_SCALE;
    private static final int AURA_POISON_TICKS = 36;

    // synced: the model plays the double chop while this is set
    private static final EntityDataAccessor<Boolean> CHOPPING = SynchedEntityData.defineId(AbominationUnit.class, EntityDataSerializers.BOOLEAN);
    private int blows = 0, chopTicks = 0;
    /** LivingEntityMixin replaces the amount of every melee hit by the attacker's own damage, so the weaker second cleaver has to be asked for here */
    private boolean secondCleaver = false;

    public AbominationUnit(EntityType<? extends Zombie> entityType, Level level) { super(entityType, level); }

    public static AttributeSupplier.Builder createAttributes() {
        return Unit.createDefaultAttributes()
                .add(Attributes.MOVEMENT_SPEED, movementSpeed)
                .add(Attributes.ATTACK_DAMAGE, attackDamage)
                .add(Attributes.ARMOR, armorValue)
                .add(Attributes.MAX_HEALTH, maxHealth)
                .add(Attributes.FOLLOW_RANGE, Unit.getFollowRange())
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8)
                .add(AttributeRegistrar.ATTACK_DAMAGE.get(), attackDamage)
                .add(AttributeRegistrar.ATTACKS_PER_SECOND.get(), attacksPerSecond)
                .add(AttributeRegistrar.ATTACK_RANGE.get(), attackRange)
                .add(AttributeRegistrar.AGGRO_RANGE.get(), aggroRange)
                .add(AttributeRegistrar.SIGHT_RANGE.get(), Unit.DEFAULT_SIGHT_RANGE)
                .add(AttributeRegistrar.RANGED_DAMAGE_RESIST.get(), rangedDamageResist)
                .add(AttributeRegistrar.MAGIC_DAMAGE_RESIST.get(), 0)
                .add(Attributes.SPAWN_REINFORCEMENTS_CHANCE, 0);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(CHOPPING, false);
    }

    public boolean isDoubleChopping() { return this.entityData.get(CHOPPING); }

    @Override public ResourceCost getCost() { return ResourceCosts.ABOMINATION; }

    @Override public float getUnitAttackDamage() { return super.getUnitAttackDamage() * (secondCleaver ? CHOP_SHARE : 1f); }

    private boolean isFoe(LivingEntity e) {
        return e != this && e.isAlive() && !isAlliedTo(e) && e instanceof Unit u && !u.getOwnerName().equals(getOwnerName());
    }

    @Override
    public boolean doHurtTarget(@NotNull Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (!hit || !(level() instanceof ServerLevel sl)) return hit;
        boolean chop = ++blows % BLOWS_PER_CHOP == 0;
        this.entityData.set(CHOPPING, chop);
        chopTicks = 0;
        if (chop) {
            List<LivingEntity> near = new ArrayList<>(sl.getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate(CHOP_RADIUS), e -> e == target ? e.isAlive() : isFoe(e)));
            near.sort(Comparator.comparingDouble(e -> e.distanceToSqr(target)));
            secondCleaver = true;
            try {
                for (LivingEntity e : near.subList(0, Math.min(CHOP_TARGETS, near.size()))) {
                    e.invulnerableTime = 0;
                    e.hurt(damageSources().mobAttack(this), attackDamage * CHOP_SHARE);
                }
            } finally { secondCleaver = false; }
            sl.sendParticles(ParticleTypes.SWEEP_ATTACK, target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ(), 2, 0.8, 0.2, 0.8, 0.0);
        }
        return hit;
    }

    @Override
    public void tick() {
        super.tick();
        // over before the next blow, so that blows against buildings use the plain swing
        if (!level().isClientSide() && isDoubleChopping() && ++chopTicks >= 32) this.entityData.set(CHOPPING, false);
        if (!level().isClientSide() && isAlive() && (tickCount + getId()) % 20 == 0) poisonAround();
    }

    private void poisonAround() {
        for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(AURA_RADIUS, 1.5, AURA_RADIUS))) {
            if (!isFoe(e) || UnitServerEvents.getUnitToEntityRelationship(this, e) != Relationship.HOSTILE || e.getMobType() == MobType.UNDEAD || RoceTech.isMachine(e)
                    || Math.hypot(e.getX() - getX(), e.getZ() - getZ()) > AURA_RADIUS) continue;
            MobEffectInstance old = e.getEffect(MobEffects.POISON);
            if (old == null || old.getAmplifier() == 0 && old.getDuration() < AURA_POISON_TICKS)
                e.addEffect(new MobEffectInstance(MobEffects.POISON, AURA_POISON_TICKS, 0, false, true), this);
        }
    }

    /** the ring of the aura is wider than its own box */
    @Override public AABB getBoundingBoxForCulling() { return getBoundingBox().inflate(AURA_RADIUS); }

    @Override public SunlightEffect getSunlightEffect() { return SunlightEffect.FIRE; }
}
