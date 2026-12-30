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

import com.solegendary.reignofnether.unit.Relationship;
import com.solegendary.reignofnether.unit.UnitServerEvents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;

/** ROCE (Ancient, Silent Barracks): Flamethrower. A short jet of soul fire that hurts every enemy in front of it for as long as the jet runs.
 *  Model by the project owner. */
public class FlamethrowerUnit extends RoceClipUnit implements AncientAnimated {
    final static public float maxHealth = 60f, movementSpeed = 0.23f, attackDamage = 2.5f, attacksPerSecond = 0.25f, attackRange = 5f, armorValue = 2f, rangedDamageResist = 0f;

    public FlamethrowerUnit(EntityType<? extends Vindicator> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder createAttributes() {
        return roceAttributes(maxHealth, movementSpeed, attackDamage, attacksPerSecond, attackRange, armorValue, rangedDamageResist);
    }

    @Override protected float roceDamage() { return attackDamage; }
    @Override protected float roceAttacksPerSecond() { return attacksPerSecond; }
    @Override protected float roceSpeed() { return movementSpeed; }
    @Override protected float roceArmor() { return armorValue; }
    @Override public ResourceCost getCost() { return ResourceCosts.FLAMETHROWER; }
    @Override protected int releaseTick(boolean melee) { return 5; }
    @Override protected int clipTicks(boolean melee) { return 40; }
    @Override public int actClipAge() { return getActAge(); }
    /** the jet runs from tick 5 to tick 29 of the clip and hurts every 4 ticks: 7 pulses */
    public static final int LAST_FLAME_TICK = 29, PULSE_TICKS = 4;
    public static final double REACH = 6;

    @Override public String actClip() { return getActAge() >= 0 ? "attack" : null; }

    @Override protected void release(LivingEntity target, Vec3 point, boolean melee) { playSound(SoundEvents.BLAZE_SHOOT, 1.0F, 0.8F); }

    @Override
    public void tick() {
        super.tick();
        int age = getActAge() - 1;      // the tick that was just run
        if (level().isClientSide() || !isAlive() || age < 5 || age > LAST_FLAME_TICK || (age - 5) % PULSE_TICKS != 0) return;
        Vec3 nozzle = modelPoint(0, 20, -30), ahead = modelPoint(0, 20, -62).subtract(nozzle).normalize();
        if (level() instanceof ServerLevel serverLevel)
            for (int i = 0; i < 8; i++) {
                Vec3 p = nozzle.add(ahead.scale(i * 0.45));
                serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, p.x, p.y, p.z, 2, 0.05 * i, 0.04 * i, 0.05 * i, 0.01);
            }
        for (LivingEntity victim : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(REACH))) {
            if (victim == this || UnitServerEvents.getUnitToEntityRelationship(this, victim) != Relationship.HOSTILE) continue;
            Vec3 to = victim.position().subtract(position());
            double flat = Math.hypot(to.x, to.z);
            if (flat > REACH || Math.abs(to.y) > 2.5 || (to.x * ahead.x + to.z * ahead.z) < flat * 0.82) continue;   // about 35 degrees to each side
            victim.invulnerableTime = 0;
            if (victim.hurt(damageSources().mobAttack(this), getUnitAttackDamage()))
                victim.setSecondsOnFire(2);
        }
    }
}
