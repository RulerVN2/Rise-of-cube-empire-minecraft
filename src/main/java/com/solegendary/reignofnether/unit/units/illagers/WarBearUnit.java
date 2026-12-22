package com.solegendary.reignofnether.unit.units.illagers;

import com.solegendary.reignofnether.registrars.AttributeRegistrar;
import com.solegendary.reignofnether.resources.ResourceCost;
import com.solegendary.reignofnether.resources.ResourceCosts;
import com.solegendary.reignofnether.unit.interfaces.Unit;
import com.solegendary.reignofnether.unit.units.neutral.PolarBearUnit;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.PolarBear;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** ROCE (Illager, Woodland Mansion, max 5): War Bear (old mod v904, model "Bramblehide Bear" by @yair, CC BY). RoN Polar
 *  Bear logic; a hit also swipes up to 6 enemies within 2.5 blocks of the target for 75% damage, slowing them briefly. */
public class WarBearUnit extends PolarBearUnit {
    final static public float maxHealth = 220f, movementSpeed = 0.3f, attackDamage = 14f, attacksPerSecond = 0.333f, armorValue = 3f, rangedDamageResist = 0.15f;
    public static final double SWIPE_RADIUS = 2.5;
    /** share of the bite each enemy around the target takes, and how many of them at most */
    public static final float SWIPE_SHARE = 0.4f;
    public static final int SWIPE_TARGETS = 3;

    public WarBearUnit(EntityType<? extends PolarBear> entityType, Level level) { super(entityType, level); }

    public static AttributeSupplier.Builder createAttributes() {
        return Unit.createDefaultAttributes()
                .add(Attributes.ATTACK_DAMAGE, attackDamage).add(Attributes.MOVEMENT_SPEED, movementSpeed).add(Attributes.MAX_HEALTH, maxHealth)
                .add(Attributes.FOLLOW_RANGE, Unit.getFollowRange()).add(Attributes.ARMOR, armorValue)
                .add(AttributeRegistrar.ATTACK_DAMAGE.get(), attackDamage).add(AttributeRegistrar.ATTACKS_PER_SECOND.get(), attacksPerSecond)
                .add(AttributeRegistrar.ATTACK_RANGE.get(), 2).add(AttributeRegistrar.AGGRO_RANGE.get(), 10)
                .add(AttributeRegistrar.SIGHT_RANGE.get(), Unit.DEFAULT_SIGHT_RANGE)
                .add(AttributeRegistrar.RANGED_DAMAGE_RESIST.get(), rangedDamageResist).add(AttributeRegistrar.MAGIC_DAMAGE_RESIST.get(), 0);
    }

    @Override public ResourceCost getCost() { return ResourceCosts.WAR_BEAR; }

    /** LivingEntityMixin replaces the amount of every melee hit by the attacker's own damage, so the smaller swipe has to be asked for here (it used to hit everyone for the full bite) */
    private boolean swiping = false;
    @Override public float getUnitAttackDamage() { return super.getUnitAttackDamage() * (swiping ? SWIPE_SHARE : 1f); }

    private boolean isFoe(LivingEntity e) {
        if (e == this || !e.isAlive() || isAlliedTo(e)) return false;
        return e instanceof Unit u && !u.getOwnerName().equals(getOwnerName());
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && target instanceof LivingEntity mauled && level() instanceof ServerLevel sl) {
            mauled.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20, 2));
            float dmg = attackDamage * SWIPE_SHARE;
            List<LivingEntity> near = new ArrayList<>(sl.getEntitiesOfClass(LivingEntity.class, mauled.getBoundingBox().inflate(SWIPE_RADIUS),
                    e -> e != mauled && isFoe(e)));
            near.sort(Comparator.comparingDouble(e -> e.distanceToSqr(mauled)));
            for (int i = 0; i < Math.min(SWIPE_TARGETS, near.size()); i++) {
                LivingEntity e = near.get(i);
                e.invulnerableTime = 0;
                swiping = true;
                boolean swiped;
                try { swiped = e.hurt(damageSources().mobAttack(this), dmg); } finally { swiping = false; }
                if (swiped)
                    e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20, 2));
            }
            sl.sendParticles(ParticleTypes.SWEEP_ATTACK, mauled.getX(), mauled.getY() + mauled.getBbHeight() * 0.5, mauled.getZ(), 3, 1.0, 0.2, 1.0, 0.0);
        }
        return hit;
    }
}
