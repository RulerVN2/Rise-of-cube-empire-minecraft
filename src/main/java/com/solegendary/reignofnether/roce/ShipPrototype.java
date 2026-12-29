package com.solegendary.reignofnether.roce;

import com.solegendary.reignofnether.ability.Abilities;
import com.solegendary.reignofnether.ability.Ability;
import com.solegendary.reignofnether.entities.RoceShell;
import com.solegendary.reignofnether.registrars.AttributeRegistrar;
import com.solegendary.reignofnether.resources.ResourceCost;
import com.solegendary.reignofnether.resources.ResourceCosts;
import com.solegendary.reignofnether.unit.Checkpoint;
import com.solegendary.reignofnether.unit.EnemySearchBehaviour;
import com.solegendary.reignofnether.unit.goals.*;
import com.solegendary.reignofnether.unit.interfaces.AttackerUnit;
import com.solegendary.reignofnether.unit.interfaces.Unit;
import com.solegendary.reignofnether.util.MiscUtil;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.ai.goal.Goal;
import com.solegendary.reignofnether.registrars.EntityRegistrar;
import com.solegendary.reignofnether.registrars.ItemRegistrar;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.PriorityQueue;

/** PROTOTYPE Villager and Illager fleets (docs/IDEA_NAVAL.md, phase 1): RTS units that can be selected,
 *  sent across water and told what to shoot. Not buildable (spawn with /roce-ship). The transports carry nothing yet. Written from the behaviour notes, no code from the Nations mod. */
public class ShipPrototype extends PathfinderMob implements Unit, AttackerUnit {

    public static final float SPEED = 0.20f, TURN = 3f;
    /** how far the water surface is above the entity's feet (the models have y = 0 at the waterline) */
    public static final float WATERLINE = 0.39f;
    private static final byte ATTACK_EVENT = 70;

    public enum Weapon { NONE, BOLT, CANNON, FLAME, STONE, DART, PAYLOAD, MAGMA, OBSIDIAN }

    /** The four fleets. release = tick of the attack clip at which the shot leaves; muzzle = how far ahead and above the waterline
     *  (artist's notes). model = the converted model files, clips = the animation name prefix inside them. The numbers are placeholders. */
    public enum Hull {
        TRANSPORT(200, 0, 0, 0, 0, 0, 0, Weapon.NONE, "villager_ship_transport", "villager.transport"),
        PIERCER(180, 20, 60, 10, 24 / 16f, 14 / 16f, 30, Weapon.BOLT, "villager_ship_piercer", "villager.piercer"),
        STEAM_CANNON(260, 30, 100, 9, 28 / 16f, 15 / 16f, 30, Weapon.CANNON, "villager_ship_steam_cannon", "villager.steam_cannon"),
        PIRATE_TRANSPORT(200, 0, 0, 0, 0, 0, 0, Weapon.NONE, "illager_ship_transport", "illager.transport_ship"),
        FLAME_WARCOG(230, 6, 80, 5, 31 / 16f, 13 / 16f, 5.5f, Weapon.FLAME, "illager_ship_flame_warcog", "illager.flame_warcog"),
        CATAPULT_GALLEON(240, 30, 120, 11, 15.22f / 16, 32.06f / 16, 36, Weapon.STONE, "illager_ship_catapult_galleon", "illager.catapult_galleon"),
        DARK_TRANSPORT(200, 0, 0, 0, 0, 0, 0, Weapon.NONE, "horde_ship_dark_transport", "horde.dark_transport"),
        MONSTER_CANOE(90, 3, 16, 5, 15 / 16f, 7 / 16f, 7, Weapon.DART, "horde_ship_monster_canoe", "horde.monster_canoe"),
        ZOMBIE_SIEGE_SHIP(280, 14, 60, 13, 15.98f / 16, 34.95f / 16, 14, Weapon.PAYLOAD, "horde_ship_zombie_siege", "horde.zombie_siege_ship"),
        NETHER_TRANSPORT(200, 0, 0, 0, 0, 0, 0, Weapon.NONE, "nether_ship_transport", "nether.nether_transport"),
        LAVA_GHAST(150, 14, 50, 9, 11 / 16f, 10 / 16f, 20, Weapon.MAGMA, "nether_ship_lava_ghast", "nether.lava_ghast"),
        OBSIDIAN_WARSHIP(320, 35, 100, 13, 22 / 16f, 17 / 16f, 30, Weapon.OBSIDIAN, "nether_ship_obsidian_warship", "nether.obsidian_warship");

        public final int health, damage, cooldown, release;
        public final float muzzleAhead, muzzleUp, range;
        public final Weapon weapon;
        public final String model, clips;
        /** Nether hulls sail lava as well as water */
        public boolean sailsLava() { return model.startsWith("nether_"); }
        /** the artists' speed ratios to their transport (Horde proposal); the others sail alike */
        public float speed() { return this.weapon == Weapon.DART ? 1.55f : this.weapon == Weapon.PAYLOAD ? 0.73f : 1f; }
        /** drawn model of a lobbed shot, 0 = a cannonball (see RocketShellRenderer) */
        int shotLook() { return weapon == Weapon.STONE ? 1 : weapon == Weapon.PAYLOAD ? 2 : weapon == Weapon.MAGMA ? 3 : weapon == Weapon.OBSIDIAN ? 4 : 0; }
        float blast() { return weapon == Weapon.MAGMA ? 1.5f : weapon == Weapon.PAYLOAD ? 2f : 2.5f; }
        Hull(int health, int damage, int cooldown, int release, float muzzleAhead, float muzzleUp, float range, Weapon weapon, String model, String clips) {
            this.health = health; this.damage = damage; this.cooldown = cooldown; this.release = release;
            this.muzzleAhead = muzzleAhead; this.muzzleUp = muzzleUp; this.range = range;
            this.weapon = weapon; this.model = model; this.clips = "animation." + clips + ".";
        }
    }

    /** Flame Warcog: the fire burns for this long after the clip reaches its release tick, biting every PULSE ticks. */
    private static final int FLAME_TICKS = 30, PULSE = 5;
    private static final double DRAUGHT = 0.5;
    private static final int MAX_NODES = 20000;
    private int flameLeft;

    private final List<BlockPos> path = new ArrayList<>();
    private int chaseCooldown;
    private float throttle;
    private int cooldown, windUp = -1;
    /** client: entity age at which the running attack clip started, -1000 = none */
    public int attackStart = -1000;
    public int shotsFired;
    /** degrees between the heading and the target when the last attack started */
    public float lastAimError = 180;

    public ShipPrototype(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        setNoGravity(true);
    }

    private Hull hull;
    public Hull hull() {
        if (hull == null)
            for (Hull h : Hull.values()) if (ShipPrototypeCommand.type(h) == getType()) hull = h;
        return hull;
    }
    private boolean armed() { return hull().weapon != Weapon.NONE; }

    public static AttributeSupplier.Builder createAttributes(Hull hull) {
        return Unit.createDefaultAttributes()
                .add(Attributes.MAX_HEALTH, hull.health).add(Attributes.ARMOR, 8).add(Attributes.KNOCKBACK_RESISTANCE, 1)
                .add(Attributes.MOVEMENT_SPEED, SPEED * hull.speed()).add(Attributes.ATTACK_DAMAGE, hull.damage)
                .add(AttributeRegistrar.ATTACK_DAMAGE.get(), hull.damage)
                .add(AttributeRegistrar.ATTACKS_PER_SECOND.get(), hull.cooldown == 0 ? 0 : 20.0 / hull.cooldown)
                .add(AttributeRegistrar.ATTACK_RANGE.get(), hull.range)
                .add(AttributeRegistrar.AGGRO_RANGE.get(), 28)
                .add(AttributeRegistrar.SIGHT_RANGE.get(), 30)
                .add(AttributeRegistrar.RANGED_DAMAGE_RESIST.get(), 0)
                .add(AttributeRegistrar.MAGIC_DAMAGE_RESIST.get(), 0);
    }

    /** Orders go to the ship's own water route instead of the vanilla ground navigation. */
    private class ShipMoveGoal extends MoveToTargetBlockGoal {
        ShipMoveGoal() { super(ShipPrototype.this, false, 0); }
        @Override public boolean canUse() { return false; }
        @Override public void setMoveTarget(@Nullable BlockPos bp) {
            if (bp != null) MiscUtil.addUnitCheckpoint(ShipPrototype.this, bp, true);
            boolean changed = !Objects.equals(bp, moveTarget);
            moveTarget = bp;
            if (!changed || level().isClientSide()) return;
            if (bp == null || !sailTo(bp)) { path.clear(); moveTarget = null; }
        }
        @Override public void stopMoving() {
            super.stopMoving();
            path.clear();
        }
        void arrived() { moveTarget = null; }
    }

    private ShipMoveGoal moveGoal;
    private SelectedTargetGoal<LivingEntity> targetGoal;

    @Override public void initialiseGoals() {
        moveGoal = new ShipMoveGoal();
        targetGoal = new SelectedTargetGoal<>(this, false, false);
    }
    @Override protected void registerGoals() {
        initialiseGoals();
        targetSelector.addGoal(2, targetGoal);
    }
    @Override public boolean removeWhenFarAway(double d) { return false; }
    @Override public boolean isPushedByFluid() { return false; }
    @Override public boolean canBreatheUnderwater() { return true; }
    @Override public boolean isPushable() { return false; }

    public boolean isSailing() { return !path.isEmpty(); }
    public void stopSailing() { path.clear(); }

    /** the closest water the hull fits in, up to 8 blocks from the clicked block */
    public BlockPos nearestWater(BlockPos p) {
        for (int r = 0; r <= 8; r++)
            for (int dx = -r; dx <= r; dx++) for (int dz = -r; dz <= r; dz++) {
                if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;
                BlockPos w = water(p.offset(dx, 0, dz));
                if (w != null && navigable(w)) return w;
            }
        return null;
    }

    /** Sails to the clicked block, or (dry land, a shore) to the reachable water closest to it.
     *  false if this ship's water comes no closer than 8 blocks to it. */
    public boolean sailTo(BlockPos dest) {
        path.clear();
        BlockPos start = water(blockPosition());
        if (start == null) return false;
        BlockPos goal = new BlockPos(dest.getX(), start.getY(), dest.getZ()), best = start;
        Map<BlockPos, BlockPos> from = new HashMap<>();
        Map<BlockPos, Double> cost = new HashMap<>();
        PriorityQueue<Map.Entry<BlockPos, Double>> open = new PriorityQueue<>(Map.Entry.comparingByValue());
        cost.put(start, 0.0);
        open.add(Map.entry(start, 0.0));
        for (int n = 0; !open.isEmpty() && n < MAX_NODES; n++) {
            BlockPos p = open.poll().getKey();
            if (p.distSqr(goal) < best.distSqr(goal)) best = p;
            if (p.equals(goal)) break;
            for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) {
                if (dx == 0 && dz == 0) continue;
                BlockPos q = p.offset(dx, 0, dz);
                if (!navigable(q) || (dx != 0 && dz != 0 && (!navigable(p.offset(dx, 0, 0)) || !navigable(p.offset(0, 0, dz))))) continue;
                // cells near the shore cost more, so the hull has room to turn
                double c = cost.get(p) + Math.sqrt(dx * dx + dz * dz) + (open5x5(q) ? 0 : 1.5);
                if (c < cost.getOrDefault(q, Double.MAX_VALUE)) {
                    cost.put(q, c);
                    from.put(q, p);
                    open.add(Map.entry(q, c + Math.sqrt(q.distSqr(goal))));
                }
            }
        }
        if (best.distSqr(goal) > 8 * 8) return false;
        List<BlockPos> full = new ArrayList<>();
        for (BlockPos c = best; c != null && !c.equals(start); c = from.get(c)) full.add(0, c);
        // straighten: keep only the corners that cannot be skipped
        BlockPos anchor = start;
        for (int i = 0; i < full.size(); i++)
            if (i + 1 == full.size() || !clearLine(anchor, full.get(i + 1))) {
                anchor = full.get(i);
                path.add(anchor);
            }
        return true;
    }

    /** the top water block in this column, around the given height */
    private BlockPos water(BlockPos p) {
        for (int dy = 3; dy >= -6; dy--) if (isWater(p.above(dy))) return p.above(dy);
        return null;
    }

    private boolean isWater(BlockPos p) {
        var fluid = level().getFluidState(p);
        return fluid.is(FluidTags.WATER) || hull().sailsLava() && fluid.is(FluidTags.LAVA);
    }

    private boolean square(BlockPos p, int r) {
        for (int dx = -r; dx <= r; dx++) for (int dz = -r; dz <= r; dz++) {
            BlockPos c = p.offset(dx, 0, dz);
            if (!isWater(c) || !level().getBlockState(c.above()).isAir()) return false;
        }
        return true;
    }

    private boolean navigable(BlockPos p) { return square(p, 1); }
    private boolean open5x5(BlockPos p) { return square(p, 2); }

    private boolean clearLine(BlockPos a, BlockPos b) {
        int steps = (int) Math.ceil(Math.sqrt(a.distSqr(b)) * 2);
        for (int i = 0; i <= steps; i++) {
            double t = (double) i / Math.max(steps, 1);
            if (!open5x5(new BlockPos(Mth.floor(Mth.lerp(t, a.getX() + 0.5, b.getX() + 0.5)), a.getY(),
                    Mth.floor(Mth.lerp(t, a.getZ() + 0.5, b.getZ() + 0.5))))) return false;
        }
        return true;
    }

    @Override
    public void travel(Vec3 input) {
        if (level().isClientSide()) return;
        if (cooldown > 0) cooldown--;
        BlockPos w = water(blockPosition());
        if (w == null) return;
        LivingEntity gunTarget = armed() ? getTargetGoal().getTarget() : null;
        if (gunTarget != null && !gunTarget.isAlive()) gunTarget = null;
        if (hull().weapon == Weapon.MAGMA && !(gunTarget instanceof ShipPrototype)) gunTarget = null;   // the Lava Ghast only hunts ships
        // a target out of range is chased (not while holding position, and a move order comes first)
        if (gunTarget != null && moveGoal.getMoveTarget() == null && windUp < 0) {
            if (distanceTo(gunTarget) <= Math.max(hull().range - 2, hull().range * 0.85f)) path.clear();
            else if (!getHoldPosition() && chaseCooldown-- <= 0) {
                chaseCooldown = 40;
                sailTo(gunTarget.blockPosition());
            }
        }
        float wanted = getYRot(), power = 0;
        if (!path.isEmpty()) {
            Vec3 to = Vec3.atBottomCenterOf(path.get(0)).subtract(position());
            double flat = Math.sqrt(to.x * to.x + to.z * to.z);
            if (flat < (path.size() == 1 ? 1.5 : 2.5)) {
                path.remove(0);
                if (path.isEmpty()) moveGoal.arrived();
            } else {
                wanted = yawTo(to.x, to.z);
                float error = Math.abs(Mth.wrapDegrees(wanted - getYRot()));
                power = error > 70 ? 0.15f : error > 25 ? 0.5f : 1f;
                if (path.size() == 1) power = Math.min(power, (float) Math.max(0.2, flat / 3));
            }
        } else if (gunTarget != null) {
            wanted = yawTo(gunTarget.getX() - getX(), gunTarget.getZ() - getZ());     // both warships shoot over the bow
        }
        setYRot(Mth.approachDegrees(getYRot(), wanted, TURN));
        setYBodyRot(getYRot());
        setYHeadRot(getYRot());
        throttle = Mth.lerp(0.12f, throttle, power);
        if (path.isEmpty() && throttle < 0.05f) throttle = 0;
        float rad = getYRot() * Mth.DEG_TO_RAD;
        double floatY = w.getY() + 1 - DRAUGHT;
        setDeltaMovement(-Mth.sin(rad) * SPEED * hull().speed() * throttle, floatY - getY(), Mth.cos(rad) * SPEED * hull().speed() * throttle);
        move(MoverType.SELF, getDeltaMovement());
        if (path.isEmpty() && moveGoal.getMoveTarget() == null) shoot(wanted, gunTarget);
        else { windUp = -1; flameLeft = 0; }
        if (flameLeft > 0 && flameLeft-- % PULSE == 0) burn();
    }

    private static float yawTo(double x, double z) { return (float) (Mth.atan2(z, x) * Mth.RAD_TO_DEG) - 90; }

    /** Turns bow on, starts the attack clip, and lets the shot go when the clip does. */
    private void shoot(float bearing, LivingEntity gunTarget) {
        if (gunTarget == null || distanceTo(gunTarget) > hull().range) { windUp = -1; return; }
        float error = Math.abs(Mth.wrapDegrees(bearing - getYRot()));
        if (windUp < 0 && cooldown == 0 && error < 8) {
            windUp = hull().release;
            cooldown = hull().cooldown;
            lastAimError = error;
            level().broadcastEntityEvent(this, ATTACK_EVENT);
        }
        if (windUp >= 0 && windUp-- == 0) fire(gunTarget);
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == ATTACK_EVENT) attackStart = tickCount;
        else super.handleEntityEvent(id);
    }

    private void fire(LivingEntity gunTarget) {
        float rad = getYRot() * Mth.DEG_TO_RAD;
        Hull hull = hull();
        Vec3 muzzle = new Vec3(getX() - Mth.sin(rad) * hull.muzzleAhead, getY() + WATERLINE + hull.muzzleUp, getZ() + Mth.cos(rad) * hull.muzzleAhead);
        double dx = gunTarget.getX() - muzzle.x, dz = gunTarget.getZ() - muzzle.z, dy = gunTarget.getY() + gunTarget.getBbHeight() / 2 - muzzle.y;
        double flat = Math.max(0.1, Math.sqrt(dx * dx + dz * dz));
        if ((hull.weapon == Weapon.BOLT || hull.weapon == Weapon.DART) && Math.abs(dy) < 1.5) dy = 0;      // a level shot, so the bolt stays at deck height for everyone behind the target
        if (hull.weapon == Weapon.FLAME) {
            flameLeft = FLAME_TICKS;
        } else if (hull.weapon == Weapon.BOLT || hull.weapon == Weapon.DART) {
            RoceShipBolt bolt = new RoceShipBolt(EntityRegistrar.SHIP_BOLT.get(), level());
            bolt.setBone(hull.weapon == Weapon.DART);
            bolt.launch(this, muzzle, new Vec3(dx, dy, dz).normalize(), hull.damage, hull.range);
            level().addFreshEntity(bolt);
        } else {
            RoceShell shell = new RoceShell(level(), this, new ItemStack(ItemRegistrar.CANNONBALL.get()), hull.blast());
            shell.setPos(muzzle);
            shell.setShipShot(hull.shotLook());
            double speed = hull.weapon == Weapon.STONE ? 1.3 : 1.4;
            double slope = RoceShell.launchSlope(flat, gunTarget.getY() + 0.5 - muzzle.y, speed, 0.04);
            shell.shoot(dx / flat, slope, dz / flat, (float) speed, 0.5f);
            level().addFreshEntity(shell);
        }
        shotsFired++;
    }

    /** one bite of the Warcog's fire: every enemy unit whose hull is inside the cone ahead of the dragon head, once, however many flame cubes touch it */
    private void burn() {
        float rad = getYRot() * Mth.DEG_TO_RAD;
        Vec3 ahead = new Vec3(-Mth.sin(rad), 0, Mth.cos(rad));
        float range = hull().range;
        for (LivingEntity victim : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(range + 2, 3, range + 2))) {
            if (victim == this || !victim.isAlive() || !RoceShipBolt.enemy(this, victim)) continue;
            Vec3 to = victim.position().subtract(position());
            double flat = Math.sqrt(to.x * to.x + to.z * to.z), size = victim.getBbWidth() / 2;
            double along = to.x * ahead.x + to.z * ahead.z, side = Math.abs(to.x * ahead.z - to.z * ahead.x);
            if (flat - size > range || along <= 0 || side > size + 0.45 * along || Math.abs(to.y) > 3) continue;
            victim.hurt(damageSources().mobAttack(this), hull().damage);
            victim.setSecondsOnFire(3);
        }
    }

    // ---- Unit ----
    private static final EntityDataAccessor<String> OWNER = SynchedEntityData.defineId(ShipPrototype.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Integer> ROLE = SynchedEntityData.defineId(ShipPrototype.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<String> ON_DEATH = SynchedEntityData.defineId(ShipPrototype.class, EntityDataSerializers.STRING);

    @Override protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(OWNER, "");
        entityData.define(ROLE, -1);
        entityData.define(ON_DEATH, "");
    }
    @Override public String getOwnerName() { return entityData.get(OWNER); }
    @Override public void setOwnerName(String name) { entityData.set(OWNER, name); }
    @Override public int getScenarioRoleIndex() { return entityData.get(ROLE); }
    @Override public void setScenarioRoleIndex(int index) { entityData.set(ROLE, index); }
    @Override public String getOnDeathCommand() { return entityData.get(ON_DEATH); }
    @Override public void setOnDeathCommand(String command) { entityData.set(ON_DEATH, command); }

    private final ArrayList<Checkpoint> checkpoints = new ArrayList<>();
    private final List<ItemStack> items = new ArrayList<>();
    private final Object2ObjectArrayMap<Ability, Float> cooldowns = Unit.createCooldownMap();
    private final Object2ObjectArrayMap<Ability, Integer> charges = new Object2ObjectArrayMap<>();
    private Abilities abilities = new Abilities();
    private Ability autocast;
    private BlockPos anchor = new BlockPos(0, 0, 0), attackMoveTarget;
    private LivingEntity followTarget;
    private boolean holdPosition;
    private int eatingTicks;
    private EnemySearchBehaviour search = EnemySearchBehaviour.NONE;

    @Override public ArrayList<Checkpoint> getCheckpoints() { return checkpoints; }
    @Override public List<ItemStack> getItems() { return items; }
    @Override public int getMaxResources() { return 0; }
    @Override public void updateAbilityButtons() { abilities = new Abilities(); }
    @Override public Abilities getAbilities() { return abilities; }
    @Override public Object2ObjectArrayMap<Ability, Float> getAbilityCooldowns() { return cooldowns; }
    @Override public Object2ObjectArrayMap<Ability, Integer> getAbilityCharges() { return charges; }
    @Override public boolean hasAutocast(Ability a) { return autocast == a; }
    @Override public void setAutocast(Ability a) { autocast = a; }
    @Override public BlockPos getAnchor() { return anchor; }
    @Override public void setAnchor(BlockPos bp) { anchor = bp; }
    @Override public GarrisonGoal getGarrisonGoal() { return null; }
    @Override public boolean canGarrison() { return false; }
    @Override public MoveToTargetBlockGoal getUsePortalGoal() { return null; }
    @Override public boolean canUsePortal() { return false; }
    @Override public MoveToTargetBlockGoal getMoveGoal() { return moveGoal; }
    @Override public SelectedTargetGoal<? extends LivingEntity> getTargetGoal() { return targetGoal; }
    @Override public ReturnResourcesGoal getReturnResourcesGoal() { return null; }
    public MountGoal getMountGoal() { return null; }
    @Override public LivingEntity getFollowTarget() { return followTarget; }
    @Override public void setFollowTarget(@Nullable LivingEntity t) { followTarget = t; }
    @Override public boolean getHoldPosition() { return holdPosition; }
    @Override public void setHoldPosition(boolean hold) { holdPosition = hold; if (hold) path.clear(); }
    @Override public void setEatingTicksLeft(int t) { eatingTicks = t; }
    @Override public int getEatingTicksLeft() { return eatingTicks; }
    @Override public ResourceCost getCost() { return ResourceCosts.AIRSHIP; }   // placeholder cost until a Shipyard exists
    public int getFogRevealDuration() { return 0; }
    public void setFogRevealDuration(int d) { }
    @Override public void resetBehaviours() { path.clear(); }
    @Override public LivingEntity getTarget() { return targetGoal == null ? null : targetGoal.getTarget(); }

    // ---- AttackerUnit ----
    @Override public boolean getWillRetaliate() { return armed(); }
    @Override public boolean getAggressiveWhenIdle() { return armed(); }
    @Override public BlockPos getAttackMoveTarget() { return attackMoveTarget; }
    @Override public void setAttackMoveTarget(@Nullable BlockPos bp) { attackMoveTarget = bp; }
    @Override public boolean canAttackBuildings() { return false; }
    @Override public Goal getAttackGoal() { return null; }
    @Override public Goal getAttackBuildingGoal() { return null; }
    @Override public EnemySearchBehaviour getEnemySearchBehaviour() { return search; }
    @Override public void setEnemySearchBehaviour(EnemySearchBehaviour b) { search = b; }
    @Override public double getShownDamage() { return hull().damage; }
    @Override public int getShownProjectiles() { return hull().weapon == Weapon.FLAME ? FLAME_TICKS / PULSE : armed() ? 1 : 0; }

    @Override public void tick() {
        super.tick();
        Unit.tick(this);
        AttackerUnit.tick(this);
    }

    @Override public void remove(RemovalReason reason) {
        runOnDeathCommand(reason);
        super.remove(reason);
    }
    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        addUnitSaveData(tag);
    }
    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        readUnitSaveData(tag);
    }
}
