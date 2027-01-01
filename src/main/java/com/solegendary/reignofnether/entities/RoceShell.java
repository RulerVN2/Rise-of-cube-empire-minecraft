package com.solegendary.reignofnether.entities;

import com.solegendary.reignofnether.registrars.EntityRegistrar;
import com.solegendary.reignofnether.registrars.ItemRegistrar;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

/**
 * ROCE: a cannonball or rocket shot by the Cannon, Rocket Soldier and Boomhand Gunner (Villager).
 * On impact it explodes with the shooter as the exploder, so RoN's BuildingServerEvents.onExplosion damages buildings
 * (see RoceSiegeUnit) the same way it does for Ghast fireballs and mounted Pillager arrows.
 */
public class RoceShell extends ThrowableItemProjectile {
    private static final net.minecraft.network.syncher.EntityDataAccessor<Boolean> GREATBOLT =
            net.minecraft.network.syncher.SynchedEntityData.defineId(RoceShell.class, net.minecraft.network.syncher.EntityDataSerializers.BOOLEAN);

    private static final net.minecraft.network.syncher.EntityDataAccessor<Integer> SHIP_SHOT =
            net.minecraft.network.syncher.SynchedEntityData.defineId(RoceShell.class, net.minecraft.network.syncher.EntityDataSerializers.INT);

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(GREATBOLT, false);
        this.entityData.define(SHIP_SHOT, 0);
    }

    /** ROCE (Villager Cannon): the Greatbolt ability. Drawn as the big iron-tipped bolt model; its blast hurts buildings twice as much. */
    public void setGreatbolt(boolean v) { this.entityData.set(GREATBOLT, v); }
    public boolean isGreatbolt() { return this.entityData.get(GREATBOLT); }
    /** ROCE (ship prototypes): drawn as the tumbling shot of the ship's model, 0 = not from such a ship (see RocketShellRenderer.SHIP_SHOTS). */
    public static final int MORTAR_SHELL = 5, GOLEM_ROCK = 6, ECHO_STONE = 7, SOUL_MACE = 8, PEBBLE = 9;
    /** the elite warships' lobbed shots */
    public static final int DECK_SHELL = 10, STONE_BALL = 11, ACID_FLASK = 12, FIRE_CHARGE = 13, SOUL_BOULDER = 14;
    private float acid;
    public void setAcid(float damage) { acid = damage; }

    /** the Witch Destroyer's flask: hurts the enemies it breaks on and eats into a ship's armour; no crater */
    private void splashAcid(LivingEntity owner) {
        if (owner != null)
            for (LivingEntity victim : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(1.0))) {
                if (!victim.isAlive() || !com.solegendary.reignofnether.roce.RoceShipBolt.enemy(owner, victim)) continue;
                if (victim instanceof com.solegendary.reignofnether.roce.ShipPrototype ship) ship.corrode();
                victim.hurt(damageSources().mobProjectile(this, owner), acid);
            }
        if (level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.ITEM_SLIME, getX(), getY(), getZ(), 20, 0.5, 0.4, 0.5, 0.05);
            level().playSound(null, getX(), getY(), getZ(), net.minecraft.sounds.SoundEvents.SPLASH_POTION_BREAK, net.minecraft.sounds.SoundSource.NEUTRAL, 1.0F, 0.8F);
        }
        discard();
    }
    /** ROCE (Ancient Dromon): a small stone that breaks no blocks and hurts every enemy unit it lands on or beside, and each stone of a volley counts. 0 = an exploding shell */
    private float pebble = 0;
    public void setPebble(float damage) { this.pebble = damage; }
    public void setShipShot(int look) { this.entityData.set(SHIP_SHOT, look); }
    public int getShipShot() { return this.entityData.get(SHIP_SHOT); }
    private float radius = 1.0f;
    private int maxTicks = 100;
    private int fireSeconds = 0;
    private boolean rocketFx = false;

    /** Gyrodyne building rockets: a flame + smoke trail all the way and a bigger burst of fire and sparks on impact (visual only). */
    public RoceShell rocketFx() { this.rocketFx = true; return this; }

    /** ROCE tech Fire Pots: what the explosion hits burns for this many seconds (allies of the shooter excluded). */
    public void setFireSeconds(int s) { this.fireSeconds = s; }

    public RoceShell(EntityType<? extends ThrowableItemProjectile> type, Level level) {
        super(type, level);
    }

    public RoceShell(Level level, LivingEntity shooter, ItemStack look, float radius) {
        super(EntityRegistrar.ROCE_SHELL.get(), shooter, level);
        this.setItem(look);
        this.radius = radius;
    }

    /** slope (rise per flat block) of the lowest arc that is dy higher (or lower) than the shooter once it has flown {@code flat} blocks sideways
     *  (same drag 0.99 and gravity 0.04 as this projectile). Negative slopes are allowed: a shooter high in the air (Gyrodyne) must aim DOWN at a target
     *  well below it, or the shell flies on for ten blocks or more past it. Falls back to 45 degrees when the target is out of reach. */
    public static double launchSlope(double flat, double dy, double speed, double gravity) {
        // a target far below needs more than 45 degrees down (Storm Roc at its own feet): start at the straight line to it
        double lowest = Math.min(-1.0, dy / Math.max(flat, 0.5));
        for (double slope = lowest; slope <= 1.0; slope += 0.005) {
            double len = Math.sqrt(1 + slope * slope);
            double vx = speed / len, vy = speed * slope / len, x = 0, y = 0;
            for (int t = 0; t < 200; t++) {
                double px = x, py = y;
                x += vx; y += vy;
                vx *= 0.99; vy = vy * 0.99 - gravity;
                if (x >= flat) {
                    double f = (flat - px) / (x - px);   // height exactly at the target's distance, not at the end of the tick
                    if (py + (y - py) * f >= dy) return slope;
                    break;
                }
            }
        }
        return 1.0;
    }

    /** Shells fly over the shooter's own side: friendly units (and other shells) in the line of fire no longer make it burst mid-air. */
    @Override
    protected boolean canHitEntity(net.minecraft.world.entity.Entity target) {
        if (!super.canHitEntity(target)) return false;
        if (getOwner() instanceof com.solegendary.reignofnether.unit.interfaces.Unit ou && target instanceof com.solegendary.reignofnether.unit.interfaces.Unit tu)
            return !ou.getOwnerName().equals(tu.getOwnerName());
        return true;
    }

    private void landPebble(LivingEntity owner) {
        if (owner != null)
            for (LivingEntity victim : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(PEBBLE_REACH))) {
                if (!victim.isAlive() || !com.solegendary.reignofnether.roce.RoceShipBolt.enemy(owner, victim)) continue;
                victim.invulnerableTime = 0;
                victim.hurt(damageSources().mobProjectile(this, owner), pebble);
            }
        if (level() instanceof ServerLevel sl) {
            sl.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, net.minecraft.world.level.block.Blocks.COBBLED_DEEPSLATE.defaultBlockState()),
                    getX(), getY(), getZ(), 8, 0.3, 0.3, 0.3, 0.05);
            level().playSound(null, getX(), getY(), getZ(), net.minecraft.sounds.SoundEvents.STONE_BREAK, net.minecraft.sounds.SoundSource.NEUTRAL, 0.8F, 0.8F);
        }
        discard();
    }

    private static final double PEBBLE_REACH = 0.6;

    @Override
    protected Item getDefaultItem() { return ItemRegistrar.CANNONBALL.get(); }

    @Override
    protected float getGravity() { return 0.04f; }

    @Override
    public void tick() {
        super.tick();
        if (level() instanceof ServerLevel sl) {
            if (rocketFx) {
                sl.sendParticles(ParticleTypes.FLAME, getX(), getY(), getZ(), 2, 0.04, 0.04, 0.04, 0.01);
                sl.sendParticles(ParticleTypes.SMOKE, getX(), getY(), getZ(), 2, 0.06, 0.06, 0.06, 0.0);
                if (tickCount % 3 == 0) sl.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY(), getZ(), 1, 0.05, 0.05, 0.05, 0.0);
            } else if (tickCount % 2 == 0)
                sl.sendParticles(ParticleTypes.SMOKE, getX(), getY(), getZ(), 1, 0, 0, 0, 0);
        }
        if (tickCount > maxTicks && !level().isClientSide())
            discard();
    }

    /** like an arrow, a shell fired from a garrison passes the shooter's own tower instead of bursting on its floor */
    private boolean leavingGarrison(HitResult result) {
        if (!(result instanceof net.minecraft.world.phys.BlockHitResult block) || !(getOwner() instanceof com.solegendary.reignofnether.unit.interfaces.Unit unit))
            return false;
        var tower = com.solegendary.reignofnether.building.addon.GarrisonableBuildingAddon.getGarrison(unit);
        return tower != null && tower.isPosInsideBuilding(block.getBlockPos());
    }

    @Override
    protected void onHit(HitResult result) {
        if (leavingGarrison(result)) return;
        super.onHit(result);
        if (!level().isClientSide()) {
            // the hit is found before the shell makes this tick's step: go to the point where it touches the unit, or it bursts up to 1.6 blocks short of it
            // (0.3 = the margin the hit test itself adds; the location in the hit result is only the unit's feet)
            if (result instanceof net.minecraft.world.phys.EntityHitResult touched)
                touched.getEntity().getBoundingBox().inflate(0.3).clip(position(), position().add(getDeltaMovement())).ifPresent(this::setPos);
            LivingEntity owner = getOwner() instanceof LivingEntity le ? le : null;
            if (acid > 0) { splashAcid(owner); return; }
            if (pebble > 0) {
                if (result instanceof net.minecraft.world.phys.BlockHitResult block && owner instanceof com.solegendary.reignofnether.roce.ShipPrototype ship)
                    ship.shotStruck(block.getBlockPos(), ship.hull().siege() / com.solegendary.reignofnether.roce.ShipPrototype.PEBBLE_COUNT);
                landPebble(owner);
                return;
            }
            com.solegendary.reignofnether.unit.units.villagers.BombardCannonUnit cannon =
                    isGreatbolt() && owner instanceof com.solegendary.reignofnether.unit.units.villagers.BombardCannonUnit c ? c : null;
            // Rocket Soldier, Gilded Tusker: their blast is too small to hurt much, so a direct hit deals the unit's own attack damage
            com.solegendary.reignofnether.unit.interfaces.DirectHitShooter direct = owner instanceof com.solegendary.reignofnether.unit.interfaces.DirectHitShooter d ? d : null;
            if (direct != null && result instanceof net.minecraft.world.phys.EntityHitResult ehr && ehr.getEntity() instanceof LivingEntity victim) {
                victim.hurt(damageSources().mobProjectile(this, owner), direct.getUnitAttackDamage());
                direct.setDirectHit(victim);
            }
            if (cannon != null) cannon.blastBuildingMult = com.solegendary.reignofnether.ability.abilities.Greatbolt.DAMAGE_MULT;
            try {
                level().explode(owner, getX(), getY(), getZ(), radius, false, Level.ExplosionInteraction.BLOCK);
            } finally {
                if (cannon != null) cannon.blastBuildingMult = 1.0F;
                if (direct != null) direct.setDirectHit(null);
            }
            if (rocketFx && level() instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.FLAME, getX(), getY(), getZ(), 30, 0.6, 0.5, 0.6, 0.08);
                sl.sendParticles(ParticleTypes.FIREWORK, getX(), getY(), getZ(), 25, 0.5, 0.5, 0.5, 0.15);
                sl.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY(), getZ(), 12, 0.6, 0.4, 0.6, 0.03);
                level().playSound(null, getX(), getY(), getZ(), net.minecraft.sounds.SoundEvents.FIREWORK_ROCKET_BLAST, net.minecraft.sounds.SoundSource.NEUTRAL, 1.5F, 0.9F);
            }
            if (fireSeconds > 0)
                for (LivingEntity le : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(radius + 1.0)))
                    if (le != owner && !(owner instanceof com.solegendary.reignofnether.unit.interfaces.Unit ou && le instanceof com.solegendary.reignofnether.unit.interfaces.Unit lu && ou.getOwnerName().equals(lu.getOwnerName())))
                        le.setSecondsOnFire(fireSeconds);
            discard();
        }
    }
}
