package com.solegendary.reignofnether.roce;

import com.solegendary.reignofnether.alliance.AlliancesServerEvents;
import com.solegendary.reignofnether.building.addon.GarrisonableBuildingAddon;
import com.solegendary.reignofnether.unit.interfaces.Unit;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.network.NetworkHooks;

import java.util.HashSet;
import java.util.Set;

/** PROTOTYPE: the Piercer Galley's bolt, which goes through every enemy on its line (each hurt once), and the Monster Canoe's bone dart and the Raven Longboat's arrows, which stop in the first.
 *  Both fly straight and stop at terrain or at the end of their range. */
public class RoceShipBolt extends Entity {
    public static final double SPEED = 1.6;
    private LivingEntity shooter;
    private float damage;
    private double left;
    private final Set<Integer> struck = new HashSet<>();

    public RoceShipBolt(EntityType<? extends RoceShipBolt> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    public void launch(LivingEntity by, Vec3 from, Vec3 direction, float hurt, double range) {
        shooter = by;
        damage = hurt;
        left = range;
        setPos(from);
        setDeltaMovement(direction.scale(SPEED));
        setYRot((float) Math.toDegrees(Math.atan2(-direction.x, direction.z)));
        setXRot((float) -Math.toDegrees(Math.asin(direction.y)));
        yRotO = getYRot();
        xRotO = getXRot();
    }

    /** which shot this is: the Piercer Galley's bolt, the Monster Canoe's bone dart or the Raven Longboat's arrow */
    public static final int BOLT = 0, BONE = 1, ARROW = 2, CHARIOT = 3, ANCIENT_ARROW = 4, ANCIENT_BOLT = 5, HARPOON = 6, UMBRAL_ORB = 7,
            STEAM_MINE = 8, IRON_ARROW = 9, HEX = 10, FIRE_DART = 11, BIRDSHOT = 12;
    /** the Steam Submarine's mine follows the ship it was sent at, more slowly than a bolt flies */
    private LivingEntity quarry;
    public void seek(LivingEntity target) { quarry = target; setDeltaMovement(getDeltaMovement().scale(0.5)); }
    private static final net.minecraft.network.syncher.EntityDataAccessor<Integer> LOOK =
            net.minecraft.network.syncher.SynchedEntityData.defineId(RoceShipBolt.class, net.minecraft.network.syncher.EntityDataSerializers.INT);
    public void setLook(int look) { entityData.set(LOOK, look); }
    public int look() { return entityData.get(LOOK); }

    /** the Steam Chariot's arrow also hits what it was shot at when that is not another player's unit (an animal, a monster) */
    private LivingEntity intended;
    public void aimAt(LivingEntity target) { intended = target; }

    public int enemiesStruck() { return struck.size(); }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) return;
        if (shooter == null || left <= 0) { discard(); return; }
        if (quarry != null && quarry.isAlive()) {
            Vec3 course = quarry.getBoundingBox().getCenter().subtract(position()).normalize().scale(SPEED * 0.5);
            setDeltaMovement(course);
            setYRot((float) Math.toDegrees(Math.atan2(-course.x, course.z)));
        }
        Vec3 from = position(), to = from.add(getDeltaMovement());
        // a shooter on a tower shoots out through that tower's own rail and roof, as RoN's arrows do (AbstractArrowMixin)
        var home = shooter instanceof Unit u ? GarrisonableBuildingAddon.getGarrison(u) : null;
        var wall = level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this) {
            @Override
            public VoxelShape getBlockShape(BlockState state, BlockGetter getter, BlockPos pos) {
                return home != null && home.isPosInsideBuilding(pos) ? Shapes.empty() : super.getBlockShape(state, getter, pos);
            }
        });
        if (wall.getType() != HitResult.Type.MISS) to = wall.getLocation();
        for (LivingEntity victim : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().expandTowards(getDeltaMovement()).inflate(1.0))) {
            if (victim == shooter || !victim.isAlive() || struck.contains(victim.getId()) || !(victim == intended || enemy(shooter, victim))) continue;
            if (victim.getBoundingBox().inflate(0.3).clip(from, to).isEmpty() && !victim.getBoundingBox().inflate(0.3).contains(from)) continue;
            struck.add(victim.getId());
            if (look() >= ANCIENT_ARROW) victim.invulnerableTime = 0;     // arrows of one volley all count
            victim.hurt(damageSources().mobProjectile(this, shooter), damage);
            if (look() != BOLT) { discard(); return; }
        }
        ((net.minecraft.server.level.ServerLevel) level()).sendParticles(ParticleTypes.CRIT, getX(), getY(), getZ(), 2, 0.05, 0.05, 0.05, 0);
        left -= from.distanceTo(to);
        setPos(to);
        if (wall.getType() != HitResult.Type.MISS) {
            if (shooter instanceof ShipPrototype ship) ship.shotStruck(wall.getBlockPos(), ship.hull().siege());
            discard();
        }
    }

    /** units of other players who are not allies; anything that is not a unit is left alone */
    public static boolean enemy(LivingEntity shooter, LivingEntity victim) {
        return shooter instanceof Unit mine && victim instanceof Unit theirs && !mine.getOwnerName().equals(theirs.getOwnerName())
                && !AlliancesServerEvents.isAllied(mine.getOwnerName(), theirs.getOwnerName());
    }

    @Override protected void defineSynchedData() { entityData.define(LOOK, BOLT); }
    @Override protected void readAdditionalSaveData(CompoundTag tag) { }
    @Override protected void addAdditionalSaveData(CompoundTag tag) { }
    @Override public boolean shouldBeSaved() { return false; }
    @Override public Packet<ClientGamePacketListener> getAddEntityPacket() { return NetworkHooks.getEntitySpawningPacket(this); }
}
