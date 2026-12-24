package com.solegendary.reignofnether.unit.units.villagers;

import com.solegendary.reignofnether.registrars.AttributeRegistrar;
import com.solegendary.reignofnether.resources.ResourceCost;
import com.solegendary.reignofnether.resources.ResourceCosts;
import com.solegendary.reignofnether.unit.Relationship;
import com.solegendary.reignofnether.unit.UnitServerEvents;
import com.solegendary.reignofnether.unit.interfaces.Unit;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

/** ROCE (Villager): Steam Engine (first called Steam Tank, internal ids keep that name; War Workshop, needs a Castle). Model by the project owner (Ironvale V2). A slow armoured steam engine:
 *  <ul><li>melee blows that wreck buildings (building damage x5),</li>
 *  <li>it crushes enemy ground units it drives over (damage and a shove every {@link #CRUSH_INTERVAL} ticks) and is not pushed back by them,</li>
 *  <li>with the Pressure Gauge research, two flak guns that automatically shoot enemy flying units in {@link #AA_RANGE} blocks (the model's attack_air clip).</li></ul> */
public class SteamTankUnit extends RoceVillagerSoldier {

    final static public float maxHealth = 300f;
    final static public float movementSpeed = 0.17f;
    final static public float attackDamage = 14f;
    final static public float attacksPerSecond = 0.5f;
    final static public float attackRange = 3f;
    final static public float armorValue = 8f;
    final static public float rangedDamageResist = 0.2f;

    /** damage of one crush, every CRUSH_INTERVAL ticks per victim while the tank is moving */
    public static final float CRUSH_DAMAGE = 6f;
    public static final int CRUSH_INTERVAL = 10;
    /** flak: damage per shot, ticks between shots (the two guns alternate), range in blocks */
    public static final float AA_DAMAGE = 4f;
    public static final int AA_INTERVAL = 10;
    public static final float AA_RANGE = 18f;
    /** the attack_air clip of the model lasts 2.4 s */
    public static final int AA_CLIP_TICKS = 48;
    public static final float BUILDING_DAMAGE_BONUS = 4.0f;

    private static final EntityDataAccessor<Integer> AIR_AGE = SynchedEntityData.defineId(SteamTankUnit.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> AIR_TARGET = SynchedEntityData.defineId(SteamTankUnit.class, EntityDataSerializers.INT);
    private int gun = 0;
    private double lastCheckX, lastCheckZ;

    public SteamTankUnit(EntityType<? extends Vindicator> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return roceAttributes(maxHealth, movementSpeed, attackDamage, attacksPerSecond, attackRange, armorValue, rangedDamageResist)
                .add(AttributeRegistrar.BUILDING_DAMAGE_BONUS.get(), BUILDING_DAMAGE_BONUS)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(AIR_AGE, -1);
        this.entityData.define(AIR_TARGET, -1);
    }

    /** ticks since the flak clip began; -1 when the guns are idle (synced so the client model can play attack_air) */
    public int getAirAge() { return this.entityData.get(AIR_AGE); }

    /** entity id of the flying unit the flak last fired at, -1 before the first shot (synced: the client aims the turret and the rockets at it) */
    public int getAirTargetId() { return this.entityData.get(AIR_TARGET); }

    @Override @Nullable protected VillagerProfession profession() { return null; }
    @Override protected boolean ranged() { return false; }
    @Override protected ItemStack mainHandItem() { return ItemStack.EMPTY; }
    @Override protected float roceDamage() { return attackDamage; }
    @Override protected float roceAttacksPerSecond() { return attacksPerSecond; }
    @Override protected float roceSpeed() { return movementSpeed; }
    @Override protected float roceArmor() { return armorValue; }
    @Override public ResourceCost getCost() { return ResourceCosts.STEAM_TANK; }
    /** the hull is wide: reach is measured from its centre */
    @Override public float getAttackRange() { return attackRange; }

    /** units pushing against the hull cannot stop it (their shove would otherwise slow it down in a crowd) */
    @Override public boolean isPushable() { return false; }

    /** plain (generic) damage that still names the tank as the attacker, so kills are credited to it; vanilla armour applies */
    private net.minecraft.world.damagesource.DamageSource steamSource() {
        return new net.minecraft.world.damagesource.DamageSource(
                level().registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.GENERIC), this);
    }

    private boolean isFoe(LivingEntity e) {
        if (e == this || !e.isAlive() || !(e instanceof Unit)) return false;
        return UnitServerEvents.getUnitToEntityRelationship(this, e) == Relationship.HOSTILE;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide() || !isAlive()) return;
        int age = getAirAge();
        if (age >= 0) {
            age++;
            if (age >= AA_CLIP_TICKS) age = -1;
            this.entityData.set(AIR_AGE, age);
        }
        if (tickCount % CRUSH_INTERVAL == 0) {
            // "moving" = it really changed place since the last check (robust whether it walks by navigation or is moved by a script)
            boolean moving = (getX() - lastCheckX) * (getX() - lastCheckX) + (getZ() - lastCheckZ) * (getZ() - lastCheckZ) > 0.09;
            lastCheckX = getX(); lastCheckZ = getZ();
            if (moving) crush();
        }
        if (tickCount % AA_INTERVAL == 0 && com.solegendary.reignofnether.roce.RoceTech.flakGuns(this))
            shootFlak();
    }

    /** damages and shoves every enemy ground unit under the hull */
    private void crush() {
        for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(0.1, 0, 0.1),
                x -> isFoe(x) && !((Unit) x).isFlyingUnit())) {
            e.invulnerableTime = 0;
            if (e.hurt(steamSource(), CRUSH_DAMAGE))
                e.knockback(0.5, getX() - e.getX(), getZ() - e.getZ());
        }
    }

    /** one of the two flak guns fires at the nearest enemy flying unit in range */
    private void shootFlak() {
        LivingEntity best = null;
        double bestD = Double.MAX_VALUE;
        for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(AA_RANGE),
                x -> isFoe(x) && ((Unit) x).isFlyingUnit())) {
            double d = distanceToSqr(e);
            if (d <= AA_RANGE * AA_RANGE && d < bestD) { best = e; bestD = d; }
        }
        if (best == null) return;
        if (getAirAge() < 0) this.entityData.set(AIR_AGE, 0);
        this.entityData.set(AIR_TARGET, best.getId());
        gun ^= 1;
        double yaw = Math.toRadians(yBodyRot);
        double side = gun == 0 ? -0.72 : 0.72;
        // the two launch tubes stand at the back of the hull
        Vec3 muzzle = new Vec3(getX() + Math.cos(yaw) * side + Math.sin(yaw) * 0.9, getY() + 2.5, getZ() + Math.sin(yaw) * side - Math.cos(yaw) * 0.9);
        Vec3 to = best.getEyePosition().subtract(muzzle);
        if (level() instanceof ServerLevel sl) {
            int steps = Math.max(2, (int) (to.length() * 1.5));
            for (int i = 1; i <= steps; i += 2) {
                Vec3 p = muzzle.add(to.scale(i / (double) steps));
                sl.sendParticles(ParticleTypes.FIREWORK, p.x, p.y, p.z, 1, 0.02, 0.02, 0.02, 0.0);
            }
            sl.sendParticles(ParticleTypes.LARGE_SMOKE, muzzle.x, muzzle.y, muzzle.z, 3, 0.1, 0.1, 0.1, 0.01);
        }
        this.playSound(SoundEvents.FIREWORK_ROCKET_BLAST, 1.0F, 1.1F);
        best.invulnerableTime = 0;
        best.hurt(steamSource(), AA_DAMAGE);
    }
}
