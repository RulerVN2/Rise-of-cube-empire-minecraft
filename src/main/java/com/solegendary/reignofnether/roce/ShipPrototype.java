package com.solegendary.reignofnether.roce;

import com.solegendary.reignofnether.ability.Abilities;
import com.solegendary.reignofnether.ability.Ability;
import com.solegendary.reignofnether.building.BuildingPlacement;
import com.solegendary.reignofnether.building.BuildingServerEvents;
import com.solegendary.reignofnether.building.BuildingUtils;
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
 *  sent across water and told what to shoot. Not buildable (spawn with /roce-ship).
 *  The four transports carry land units: order units to follow one to board, order the transport onto dry land to put them ashore. Written from the behaviour notes, no code from the Nations mod. */
public class ShipPrototype extends PathfinderMob implements Unit, AttackerUnit, com.solegendary.reignofnether.unit.interfaces.RoceSiegeUnit {

    public static final float SPEED = 0.20f, TURN = 3f;
    /** every ship (model, hit box, muzzle, deck, shots) is this much larger than the artist's model, so that the crew fits the hull */
    public static final float SIZE = 1.75f;
    /** how far the water surface is above the entity's feet (the models have y = 0 at the waterline) */
    public static final float WATERLINE = 0.39f;
    private static final byte ATTACK_EVENT = 70;

    public enum Weapon { NONE, BOLT, CANNON, FLAME, STONE, DART, PAYLOAD, MAGMA, OBSIDIAN, ANCHOR, VOLLEY, RAM, GRAPPLE, BALLISTA, PEBBLES, SUBMARINE, FLAGSHIP, WITCH, CRUISER, CARAVEL }

    /** The four fleets. release = tick of the attack clip at which the shot leaves; muzzle = how far ahead and above the waterline
     *  (artist's notes). model = the converted model files, clips = the animation name prefix inside them. The numbers are placeholders. */
    public enum Hull {
        TRANSPORT(160, 0, 0, 0, 0, 0, 0, Weapon.NONE, "villager_ship_transport", "villager.transport"),
        PIERCER(126, 20, 60, 10, 24 / 16f, 14 / 16f, 30, Weapon.BOLT, "villager_ship_piercer", "villager.piercer"),
        STEAM_CANNON(182, 30, 100, 9, 28 / 16f, 15 / 16f, 30, Weapon.CANNON, "villager_ship_steam_cannon", "villager.steam_cannon"),
        ANCHOR_CARRACK(168, 30, 100, 16, 0, 14 / 16f, 8, Weapon.ANCHOR, "villager_ship_anchor_carrack", "roce.anchor_carrack"),
        PIRATE_TRANSPORT(160, 0, 0, 0, 0, 0, 0, Weapon.NONE, "illager_ship_transport", "illager.transport_ship"),
        FLAME_WARCOG(161, 6, 80, 5, 31 / 16f, 13 / 16f, 7.5f, Weapon.FLAME, "illager_ship_flame_warcog", "illager.flame_warcog"),
        CATAPULT_GALLEON(168, 30, 120, 11, 15.22f / 16, 32.06f / 16, 36, Weapon.STONE, "illager_ship_catapult_galleon", "illager.catapult_galleon"),
        RAVEN_LONGBOAT(140, 7, 70, 9, 10 / 16f, 14 / 16f, 20, Weapon.VOLLEY, "illager_ship_raven_longboat", "roce.raven_longboat"),
        DARK_TRANSPORT(160, 0, 0, 0, 0, 0, 0, Weapon.NONE, "horde_ship_dark_transport", "horde.dark_transport"),
        MONSTER_CANOE(63, 3, 16, 5, 15 / 16f, 7 / 16f, 9, Weapon.DART, "horde_ship_monster_canoe", "horde.monster_canoe"),
        ZOMBIE_SIEGE_SHIP(196, 14, 60, 13, 15.98f / 16, 34.95f / 16, 14, Weapon.PAYLOAD, "horde_ship_zombie_siege", "horde.zombie_siege_ship"),
        BONE_RAM(168, 32, 100, 15, 0, 11 / 16f, 7.5f, Weapon.RAM, "horde_ship_bone_ram", "roce.bone_ram"),
        NETHER_TRANSPORT(160, 0, 0, 0, 0, 0, 0, Weapon.NONE, "nether_ship_transport", "nether.nether_transport"),
        LAVA_GHAST(105, 14, 50, 9, 11 / 16f, 10 / 16f, 20, Weapon.MAGMA, "nether_ship_lava_ghast", "nether.lava_ghast"),
        OBSIDIAN_WARSHIP(224, 35, 100, 13, 22 / 16f, 17 / 16f, 30, Weapon.OBSIDIAN, "nether_ship_obsidian_warship", "nether.obsidian_warship"),
        BASTION_FORK(182, 22, 100, 19, 0, 12 / 16f, 7.8f, Weapon.GRAPPLE, "nether_ship_bastion_fork", "roce.bastion_fork"),
        // the Ancient fleet (the owner's Ancient Navy V2 pack); muzzles from the artist's models
        ANCIENT_TRANSPORT(160, 0, 0, 0, 0, 0, 0, Weapon.NONE, "ancient_ship_dark_transport", "ancient.dark_transport"),
        TRIREME(140, 24, 60, 16, 31 / 16f, 17 / 16f, 30, Weapon.BALLISTA, "ancient_ship_trireme", "ancient.trireme"),
        DROMON(182, 6, 110, 11, -5 / 16f, 23 / 16f, 32, Weapon.PEBBLES, "ancient_ship_dromon", "ancient.dromon"),
        FIRE_GALLEY(161, 6, 80, 5, 34 / 16f, 14 / 16f, 7.5f, Weapon.FLAME, "ancient_ship_fire_galley", "ancient.fire_galley"),
        // the elite (tier 4) warships (the owner's ROCE Elite Warships pack): main weapon against ships, siege weapon against buildings and soldiers
        STEAM_SUBMARINE(224, 60, 100, 6, 36 / 16f, -4 / 16f, 18, Weapon.SUBMARINE, "villager_ship_steam_submarine", "villager.steam_submarine"),
        RAIDER_FLAGSHIP(315, 45, 60, 6, 44 / 16f, 16 / 16f, 20, Weapon.FLAGSHIP, "illager_ship_raider_flagship", "illager.raider_flagship"),
        WITCH_DESTROYER(266, 35, 60, 8, 21 / 16f, 19 / 16f, 18, Weapon.WITCH, "horde_ship_witch_destroyer", "horde.witch_destroyer"),
        NETHER_CRUISER(294, 4, 100, 6, 33 / 16f, 16 / 16f, 19, Weapon.CRUISER, "nether_ship_nether_cruiser", "nether.nether_cruiser"),
        ANCIENT_CARAVEL(294, 6, 80, 6, 45 / 16f, 16 / 16f, 24, Weapon.CARAVEL, "ancient_ship_caravel", "ancient.ancient_caravel");

        public final int health, damage, cooldown, release;
        public final float muzzleAhead, muzzleUp, range;
        public final Weapon weapon;
        public final String model, clips;
        /** health a building loses to one hit: a shell, a ram, one bite of fire, one bolt or arrow; for the Dromon, the whole volley of stones.
         *  The Lava Ghast only hunts ships. The numbers are placeholders. */
        public float siege() {
            return switch (this) {
                case PIERCER -> 8; case STEAM_CANNON -> 18; case ANCHOR_CARRACK -> 18;
                case FLAME_WARCOG, FIRE_GALLEY -> 2; case CATAPULT_GALLEON -> 24; case RAVEN_LONGBOAT -> 3;
                case MONSTER_CANOE -> 1; case ZOMBIE_SIEGE_SHIP -> 20; case BONE_RAM -> 30;
                case OBSIDIAN_WARSHIP -> 20; case BASTION_FORK -> 12;
                case TRIREME -> 10; case DROMON -> 30;
                case STEAM_SUBMARINE -> 35; case RAIDER_FLAGSHIP -> 40; case WITCH_DESTROYER -> 24; case NETHER_CRUISER -> 45; case ANCIENT_CARAVEL -> 45;
                default -> 0;
            };
        }
        /** Nether hulls sail lava as well as water */
        public boolean sailsLava() { return model.startsWith("nether_"); }
        public boolean elite() { return weapon.ordinal() >= Weapon.SUBMARINE.ordinal(); }
        // an elite ship's weapon against buildings: when the shot leaves, the reload, and where from (ahead and above the waterline)
        int siegeRelease() { return this == STEAM_SUBMARINE ? 9 : this == RAIDER_FLAGSHIP ? 10 : 11; }
        int siegeCooldown() { return this == NETHER_CRUISER ? 120 : 100; }
        float siegeAhead() { return switch (this) { case STEAM_SUBMARINE -> 30 / 16f; case RAIDER_FLAGSHIP -> 23 / 16f; case NETHER_CRUISER -> 6 / 16f; default -> 2 / 16f; }; }
        float siegeUp() { return switch (this) { case STEAM_SUBMARINE -> 14 / 16f; case RAIDER_FLAGSHIP -> 24 / 16f; case NETHER_CRUISER -> 34 / 16f; default -> 32 / 16f; }; }
        /** the artists' speed ratios to their transport (Horde proposal); the others sail alike */
        public float speed() { return switch (this.weapon) { case SUBMARINE, FLAGSHIP, WITCH, CRUISER, CARAVEL -> 0.85f; case DART -> 1.55f; case PAYLOAD -> 0.73f; case VOLLEY -> 1.2f; case RAM -> 0.9f; default -> 1f; }; }
        /** drawn model of a lobbed shot, 0 = a cannonball (see RocketShellRenderer) */
        int shotLook() { return weapon == Weapon.STONE ? 1 : weapon == Weapon.PAYLOAD ? 2 : weapon == Weapon.MAGMA ? 3 : weapon == Weapon.OBSIDIAN ? 4 : 0; }
        float blast() { return weapon == Weapon.MAGMA ? 1.5f : weapon == Weapon.PAYLOAD ? 2f : 2.5f; }
        Hull(int health, int damage, int cooldown, int release, float muzzleAhead, float muzzleUp, float range, Weapon weapon, String model, String clips) {
            this.health = health; this.damage = damage; this.cooldown = cooldown; this.release = release;
            this.muzzleAhead = muzzleAhead; this.muzzleUp = muzzleUp; this.range = range;
            this.weapon = weapon; this.model = model; this.clips = "animation." + clips + ".";
        }
    }

    /** Steam Submarine depth: the whole dive or surfacing takes SHIFT_TICKS, the Witch Destroyer's change of ammunition SWITCH_TICKS */
    public static final int SURFACE = 0, DIVING = 1, SUBMERGED = 2, SURFACING = 3, SHIFT_TICKS = 32, SWITCH_TICKS = 20;
    /** Witch Destroyer ammunition */
    public static final int MAGIC = 0, ACID = 1;
    private static final int ACID_DAMAGE = 30, ACID_COOLDOWN = 80, ACID_RELEASE = 11, CORROSION_TICKS = 120;
    private static final java.util.UUID CORROSION = java.util.UUID.fromString("6f1c7b0e-2a55-4d1b-9a4e-0c3d5e8f2b71");
    private static final EntityDataAccessor<Integer> MODE = SynchedEntityData.defineId(ShipPrototype.class, EntityDataSerializers.INT);
    private static final byte SIEGE_EVENT = 72;
    private int shiftLeft, corrosionLeft;
    private boolean aimingSiege;
    /** client: entity age at which the mode last changed; whether the running attack clip is the one against buildings */
    public int modeStart = -1000;
    public boolean attackingBuilding;

    public int mode() { return entityData.get(MODE); }
    public boolean isSubmerged() { return hull().weapon == Weapon.SUBMARINE && mode() == SUBMERGED; }
    private boolean shifting() { return shiftLeft > 0; }

    /** the ship's ability button: the submarine dives or surfaces, the destroyer loads its other ammunition */
    public void toggleMode() {
        if (level().isClientSide() || shifting() || windUp >= 0) return;
        if (hull().weapon == Weapon.SUBMARINE) {
            if (mode() == SURFACE && getTarget() != null && !(getTarget() instanceof ShipPrototype)) getTargetGoal().setTarget(null);
            entityData.set(MODE, mode() == SURFACE ? DIVING : SURFACING);
            shiftLeft = SHIFT_TICKS;
        } else if (hull().weapon == Weapon.WITCH) {
            shiftLeft = SWITCH_TICKS;
            entityData.set(MODE, mode() == MAGIC ? ACID : MAGIC);
        }
    }

    private void tickModes() {
        if (shiftLeft > 0 && --shiftLeft == 0 && hull().weapon == Weapon.SUBMARINE)
            entityData.set(MODE, mode() == DIVING ? SUBMERGED : SURFACE);
        if (corrosionLeft > 0 && --corrosionLeft == 0) getAttribute(Attributes.ARMOR).removeModifier(CORROSION);
    }

    /** acid on the hull: -3 armour for a while, never stacked */
    public void corrode() {
        corrosionLeft = CORROSION_TICKS;
        var armour = getAttribute(Attributes.ARMOR);
        if (armour.getModifier(CORROSION) == null)
            armour.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(CORROSION, "acid", -3,
                    net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADDITION));
    }

    @Override public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (MODE.equals(key) && level().isClientSide()) modeStart = tickCount;
    }

    /** an elite ship turns its main weapon on ships; buildings and soldiers ashore take its siege weapon, except that
     *  the Witch Destroyer, which has no siege weapon, turns its hex cannon on both */
    private boolean mayShoot(Aim aim) {
        if (!hull().elite()) return true;
        if (shifting()) return false;
        if (aim.unit instanceof ShipPrototype) return true;
        return canBombard();
    }

    /** what is not a ship: a submarine's deck gun is no use under water */
    private boolean canBombard() { return !isSubmerged(); }

    /** whether this aim is for the siege weapon: any building, and for an elite ship anything that is not a ship */
    private boolean siegeAim(Aim aim) { return hull().elite() && hull().weapon != Weapon.WITCH ? !(aim.unit instanceof ShipPrototype) : aim.unit == null; }

    /** the Witch Destroyer firing on a soldier or a building: always the hex cannon, whatever is loaded (acid is for hulls) */
    private boolean hexAshore(Aim aim) { return hull().weapon == Weapon.WITCH && !(aim.unit instanceof ShipPrototype); }

    /** Flame Warcog: the fire burns for this long after the clip reaches its release tick, biting every PULSE ticks. */
    private static final int FLAME_TICKS = 30, PULSE = 5;
    /** Dromon: seven stones leave together and fan out, this many degrees between neighbours; each hurts what it lands on */
    public static final int PEBBLE_COUNT = 7;
    private static final double PEBBLE_FAN = 2.0;
    private static final double DRAUGHT = 0.5;
    private static final int MAX_NODES = 20000, SHORE_REACH = 9;
    private int flameLeft;

    /** Raven Longboat: three arrows, one every other tick of the attack clip, from the three racks (artist's notes: sideways -5, 0, 5 pixels; the middle one higher) */
    private static final int ARROWS = 3, ARROW_GAP = 2;
    private int arrowsLeft, arrowWait;
    /** Bastion Fork: the hooks hold the target from the clamp (tick 19) to the end of the pull (tick 30), bringing it to HOLD blocks from the ship */
    private static final int PULL_TICKS = 11;
    private static final double HOLD = 5.5;
    /** Anchor Carrack: half the width of the lane the thrown anchor sweeps (the anchor is 19 pixels wide) */
    private static final double ANCHOR_HALF = 9.5 / 16 * SIZE;
    private LivingEntity gripped;
    private int gripLeft;

    /** transports: how many land units fit, how close one has to come to step aboard, and the tick of the unload clip at which the ramp is down */
    public static final int CAPACITY = 6, RAMP_TICKS = 20;
    public static final double BOARD_REACH = 5.5, LAND_REACH = 7;
    private static final double DECK = 0.5 * SIZE, MAX_PASSENGER_WIDTH = 1.2;
    private static final byte UNLOAD_EVENT = 71;
    private BlockPos unloadAt;
    private int ramp = -1;
    /** client: entity age at which the running unload clip started, -1000 = none */
    public int unloadStart = -1000;

    /** a hull is long and narrow: a line HALF blocks to bow and stern of the ship. Lines closer than BEAM push their
     *  ships apart, at most PUSH blocks a tick, so ships lie 3.2 apart side by side and 5.5 bow to stern */
    public static final double HALF = 1.15, BEAM = 3.2, PUSH = 0.06;
    /** how long a ship that others are in the way of may get no closer to its waypoint before it settles for where it is */
    private static final int STUCK_TICKS = 80;
    private boolean touching;
    /** the elite warships are longer and wider than the rest */
    private double half() { return hull().elite() ? 2.8 : HALF; }
    private double beam() { return hull().elite() ? 4.4 : BEAM; }
    private double closest = Double.MAX_VALUE;
    private int stuck;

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
        refreshDimensions();
        updateAbilityButtons();
    }

    private Hull hull;
    public Hull hull() {
        if (hull == null)
            for (Hull h : Hull.values()) if (ShipPrototypeCommand.type(h) == getType()) hull = h;
        return hull;
    }
    private boolean armed() { return hull().weapon != Weapon.NONE; }
    public boolean isTransport() { return hull().weapon == Weapon.NONE; }

    /** an own walking unit that is small enough; mounted units and ships stay ashore */
    public boolean canBoard(LivingEntity e) {
        return isTransport() && e instanceof Unit u && !(e instanceof ShipPrototype) && e.isAlive() && !e.isPassenger() && !e.isVehicle()
                && !u.isFlyingUnit() && e.getBbWidth() < MAX_PASSENGER_WIDTH && u.getOwnerName().equals(getOwnerName())
                && getPassengers().size() < CAPACITY;
    }

    /** every unit that has been told to follow this transport steps aboard once it is close */
    private void takeAboard() {
        for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(BOARD_REACH, 3, BOARD_REACH))) {
            if (!canBoard(e) || ((Unit) e).getFollowTarget() != this || Math.hypot(e.getX() - getX(), e.getZ() - getZ()) > BOARD_REACH) continue;
            Unit.fullResetBehaviours((Unit) e);
            e.startRiding(this);
        }
    }

    /** a dry block a unit can stand on, within reach of the hull */
    private List<BlockPos> landingSpots(BlockPos near) {
        List<BlockPos> spots = new ArrayList<>();
        int reach = (int) LAND_REACH;
        for (int dx = -reach; dx <= reach; dx++) for (int dz = -reach; dz <= reach; dz++) for (int dy = -1; dy <= 3; dy++) {
            BlockPos p = blockPosition().offset(dx, dy, dz);
            if (dx * dx + dz * dz > LAND_REACH * LAND_REACH) continue;
            if (level().getBlockState(p.below()).getCollisionShape(level(), p.below()).isEmpty()) continue;
            boolean free = true;
            for (BlockPos c : new BlockPos[] { p, p.above() })
                free &= level().getBlockState(c).getCollisionShape(level(), c).isEmpty() && level().getFluidState(c).isEmpty();
            if (free) spots.add(p);
        }
        spots.sort(java.util.Comparator.comparingDouble(p -> p.distSqr(near)));
        return spots;
    }

    private void putAshore(BlockPos near) {
        List<BlockPos> spots = landingSpots(near);
        int i = 0;
        for (var passenger : List.copyOf(getPassengers())) {
            if (spots.isEmpty()) break;
            BlockPos spot = spots.get(Math.min(i++, spots.size() - 1));
            passenger.stopRiding();
            passenger.teleportTo(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5);
            if (passenger instanceof Unit u) {
                Unit.fullResetBehaviours(u);
                // no anchor: an anchored unit drops its orders and walks back whenever it is idle or far away
                u.setAnchor(new BlockPos(0, 0, 0));
            }
        }
    }

    @Override protected boolean canAddPassenger(net.minecraft.world.entity.Entity e) { return isTransport() && getPassengers().size() < CAPACITY; }
    /** passengers do not steer: without this the first mob aboard would take over the ship's navigation */
    @Override @Nullable public LivingEntity getControllingPassenger() { return null; }
    @Override public boolean shouldRiderSit() { return false; }

    /** two rows of three on the deck */
    @Override protected void positionRider(net.minecraft.world.entity.Entity passenger, net.minecraft.world.entity.Entity.MoveFunction move) {
        int i = Math.max(0, getPassengers().indexOf(passenger));
        double side = i % 2 == 0 ? -0.55 : 0.55, ahead = (1 - i / 2) * 1.1;
        // the Ancient transport has three benches, forward of its canopy (the artist's z = -12, -5, 2 pixels)
        if (hull() == Hull.ANCIENT_TRANSPORT) ahead = (12 - 7 * (i / 2)) / 16.0 * SIZE;
        float rad = getYRot() * Mth.DEG_TO_RAD;
        move.accept(passenger, getX() - Mth.sin(rad) * ahead + Mth.cos(rad) * side, getY() + WATERLINE + DECK,
                getZ() + Mth.cos(rad) * ahead + Mth.sin(rad) * side);
    }

    @Override protected void addPassenger(net.minecraft.world.entity.Entity passenger) {
        super.addPassenger(passenger);
        if (level().isClientSide()) {
            com.solegendary.reignofnether.hud.HudClientEvents.removeFromControlGroups(passenger.getId());
            com.solegendary.reignofnether.unit.UnitClientEvents.getSelectedUnits().removeIf(u -> u.getId() == passenger.getId());
        }
    }

    /** the units aboard go down with the ship */
    @Override public void die(net.minecraft.world.damagesource.DamageSource source) {
        var aboard = List.copyOf(getPassengers());
        super.die(source);
        for (var passenger : aboard) {
            passenger.stopRiding();
            passenger.kill();
        }
    }

    @Override public net.minecraft.world.entity.EntityDimensions getDimensions(net.minecraft.world.entity.Pose pose) {
        return super.getDimensions(pose).scale(SIZE);
    }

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
            // an order onto dry land with units aboard means: put them ashore there
            unloadAt = bp != null && isTransport() && !getPassengers().isEmpty() && water(bp) == null ? bp : null;
            ramp = -1;
            if (bp == null || !sailTo(bp)) { path.clear(); moveTarget = null; unloadAt = null; }
        }
        @Override public void stopMoving() {
            super.stopMoving();
            path.clear();
            unloadAt = null;
            ramp = -1;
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

    // ---- buildings ----
    // RoN's building goals walk on the ground, so a ship keeps the building it was sent against here
    private BuildingPlacement buildingTarget;
    private boolean buildingForced;
    private BlockPos aimBlock;

    @Override public BuildingPlacement ownBuildingTarget() { return buildingTarget; }
    @Override public boolean ownBuildingForced() { return buildingForced && buildingTarget != null; }

    /** read by the explosion of a shell, which takes away twice what is named here (BuildingServerEvents.onExplosion) */
    @Override public float getBuildingDamage() { return hull().siege() / 2; }

    public void dropBuilding(BuildingPlacement building) {
        if (building == buildingTarget) { buildingTarget = null; buildingForced = false; aimBlock = null; }
    }

    @Override public void setAttackBuildingTarget(BlockPos pos, boolean forced) {
        if (!canAttackBuildings()) { AttackerUnit.super.setAttackBuildingTarget(pos, forced); return; }
        BuildingPlacement building = BuildingUtils.findBuilding(level().isClientSide(), pos);
        if (building == null) return;
        if (!building.isAttackable()) {
            if (!level().isClientSide())
                com.solegendary.reignofnether.hud.HudClientboundPacket.showTempMessageI18n(getOwnerName(), "hud.actionbuttons.reignofnether.cannot_attack");
            return;
        }
        if (level().isClientSide()) {
            MiscUtil.addUnitCheckpoint(this, new BlockPos(building.centrePos.getX(), building.originPos.getY() + 1, building.centrePos.getZ()), false);
            return;
        }
        if (building != buildingTarget) { aimBlock = null; chaseCooldown = 0; }
        buildingForced = forced || (building == buildingTarget && buildingForced);
        buildingTarget = building;
        if (forced) targetGoal.setTarget(null);
    }

    /** a building the player ordered this ship against is not dropped for a unit that comes by */
    @Override public void setUnitAttackTarget(@Nullable LivingEntity target) {
        if (target != null) {
            if (ownBuildingForced()) return;
            buildingTarget = null;
        }
        if (target != null && hull().elite() && !(target instanceof ShipPrototype) && !canBombard()) return;
        AttackerUnit.super.setUnitAttackTarget(target);
    }

    /** on its own a ship only picks a building it can already reach with its weapon: it does not sail off after one inland */
    @Override public void attackClosestEnemy(net.minecraft.server.level.ServerLevel level, LivingEntity closest, float lockRange) {
        if (ownBuildingForced()) return;
        if (hull().elite() && closest != null && !(closest instanceof ShipPrototype)) {     // a unit ashore must not hide an enemy ship from it
            var ship = level.getEntitiesOfClass(ShipPrototype.class, getBoundingBox().inflate(lockRange), s -> s.isAlive() && RoceShipBolt.enemy(this, s) && distanceTo(s) <= lockRange)
                    .stream().min(java.util.Comparator.comparingDouble(this::distanceTo)).orElse(null);
            // no ship about: shell the soldiers it can reach, but do not sail off after one inland
            closest = ship != null ? ship : canBombard() && distanceTo(closest) <= hull().range ? closest : null;
        }
        if (closest != null) { AttackerUnit.super.attackClosestEnemy(level, closest, lockRange); return; }
        if (!canAttackBuildings() || getOwnerName().isEmpty() && !level.getGameRules().getRule(com.solegendary.reignofnether.registrars.GameRuleRegistrar.NEUTRAL_AGGRO).get()) return;
        BuildingPlacement building = MiscUtil.findClosestAttackableBuilding(this, Math.min(lockRange, hull().range));
        if (building == null) return;
        BlockPos block = nearestBlock(building);
        if (block != null && Math.sqrt(distanceToSqr(Vec3.atCenterOf(block))) <= hull().range) setAttackBuildingTarget(building.originPos, false);
    }

    /** the standing block of a building closest to the ship, above its bottom layer if there is one */
    private BlockPos nearestBlock(BuildingPlacement building) {
        BlockPos best = null, floor = null;
        double bestDistance = Double.MAX_VALUE, floorDistance = Double.MAX_VALUE;
        for (var block : building.getBlocks()) {
            BlockPos p = block.getBlockPos();
            if (block.getBlockState().isAir() || !block.isPlaced(level())) continue;
            double d = distanceToSqr(Vec3.atCenterOf(p));
            if (p.getY() > building.originPos.getY()) { if (d < bestDistance) { bestDistance = d; best = p; } }
            else if (d < floorDistance) { floorDistance = d; floor = p; }
        }
        return best != null ? best : floor;
    }

    /** what the next shot is aimed at: a unit, or else a block of a building */
    private record Aim(double x, double mid, double z, double low, LivingEntity unit, BuildingPlacement building) {
        static Aim at(LivingEntity e) { return new Aim(e.getX(), e.getY() + e.getBbHeight() / 2, e.getZ(), e.getY() + 0.5, e, null); }
        static Aim at(BlockPos p, BuildingPlacement b) { return new Aim(p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, p.getY() + 0.5, null, b); }
    }

    private Aim buildingAim() {
        if (buildingTarget == null) return null;
        if (!BuildingServerEvents.getBuildings().contains(buildingTarget) || !buildingTarget.isAttackable()) { dropBuilding(buildingTarget); return null; }
        if (aimBlock == null || tickCount % 10 == 0 || level().getBlockState(aimBlock).isAir()) aimBlock = nearestBlock(buildingTarget);
        if (aimBlock == null) { dropBuilding(buildingTarget); return null; }
        return Aim.at(aimBlock, buildingTarget);
    }

    private double reachOf(Aim aim) {
        return aim.unit != null ? distanceTo(aim.unit) : Math.sqrt(distanceToSqr(aim.x, aim.mid, aim.z));
    }

    private void damageBuilding(BuildingPlacement building, float health) {
        if (health <= 0 || building == null || !building.isAttackable()) return;
        building.lastAttacker = this;
        building.damage(health);      // a building's health falls by what damage() is given
    }

    /** a bolt, arrow or stone of this ship has struck a block: a building it was sent against, or any enemy building in the way, is hurt */
    public void shotStruck(BlockPos pos, float health) {
        BuildingPlacement building = BuildingUtils.findBuilding(false, pos);
        if (building == null) return;
        if (building != buildingTarget && (building.ownerName.isEmpty()
                || com.solegendary.reignofnether.alliance.AlliancesServerEvents.isAlliedOrOwned(getOwnerName(), building.ownerName))) return;
        damageBuilding(building, health);
    }

    public boolean isSailing() { return !path.isEmpty(); }
    public void stopSailing() { path.clear(); unloadAt = null; ramp = -1; }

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

    /** like nearestWater, but further out, never on top of another ship, and clear of buildings so a new ship does not lie
     *  inside the over-water half of its shipyard: where a shipyard puts a new one. A pond too small for that still gets it. */
    public BlockPos freeWater(BlockPos p) {
        BlockPos clear = freeWater(p, true);
        return clear != null ? clear : freeWater(p, false);
    }

    private BlockPos freeWater(BlockPos p, boolean offBuildings) {
        for (int r = 0; r <= (offBuildings ? 14 : 10); r++)
            for (int dx = -r; dx <= r; dx++) for (int dz = -r; dz <= r; dz++) {
                if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;
                BlockPos w = water(p.offset(dx, 0, dz));
                if (w != null && navigable(w) && (!offBuildings || !byBuilding(w)) && level().getEntitiesOfClass(ShipPrototype.class,
                        new net.minecraft.world.phys.AABB(w.above()).inflate(3, 2, 3)).isEmpty()) return w;
            }
        return null;
    }

    /** within half a hull of any building's footprint */
    private boolean byBuilding(BlockPos w) {
        for (var building : BuildingServerEvents.getBuildings()) {
            BlockPos min = building.minCorner, max = building.maxCorner;
            if (w.getX() >= min.getX() - 3 && w.getX() <= max.getX() + 3 && w.getZ() >= min.getZ() - 3 && w.getZ() <= max.getZ() + 3)
                return true;
        }
        return false;
    }

    /** Sails to the clicked block, or (dry land, a shore) to the reachable water closest to it.
     *  false if this ship's water comes no closer than SHORE_REACH blocks to it. */
    public boolean sailTo(BlockPos dest) { return sailTo(dest, SHORE_REACH); }

    /** as above, giving up only if the water comes no closer than {@code reach} blocks */
    private boolean sailTo(BlockPos dest, double reach) {
        seenCells = new it.unimi.dsi.fastutil.longs.Long2BooleanOpenHashMap();
        seenNavigable = new it.unimi.dsi.fastutil.longs.Long2BooleanOpenHashMap();
        seenOpen = new it.unimi.dsi.fastutil.longs.Long2BooleanOpenHashMap();
        try {
            return search(dest, reach);
        } finally {
            seenCells = seenNavigable = seenOpen = null;
        }
    }

    private boolean search(BlockPos dest, double reach) {
        path.clear();
        closest = Double.MAX_VALUE;
        stuck = 0;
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
                double c = cost.get(p) + Math.sqrt(dx * dx + dz * dz) + (openWater(q) ? 0 : 1.5);
                if (c < cost.getOrDefault(q, Double.MAX_VALUE)) {
                    cost.put(q, c);
                    from.put(q, p);
                    open.add(Map.entry(q, c + Math.sqrt(q.distSqr(goal))));
                }
            }
        }
        if (best.distSqr(goal) > reach * reach) return false;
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
            if (!(seenCells == null ? openCell(c) : seenCells.computeIfAbsent(c.asLong(), (java.util.function.LongPredicate) k -> openCell(c)))) return false;
        }
        return true;
    }

    private boolean openCell(BlockPos c) { return isWater(c) && level().getBlockState(c.above()).isAir(); }

    /** only during a path search, which asks about the same cells many times: what was read once is kept */
    private it.unimi.dsi.fastutil.longs.Long2BooleanOpenHashMap seenCells, seenNavigable, seenOpen;

    private boolean navigable(BlockPos p) { return seenCells == null ? square(p, 2) : seenNavigable.computeIfAbsent(p.asLong(), (java.util.function.LongPredicate) k -> square(p, 2)); }
    /** room to turn: cells without it cost more, and a straightened leg must have it */
    private boolean openWater(BlockPos p) { return seenCells == null ? square(p, 3) : seenOpen.computeIfAbsent(p.asLong(), (java.util.function.LongPredicate) k -> square(p, 3)); }

    private boolean clearLine(BlockPos a, BlockPos b) {
        int steps = (int) Math.ceil(Math.sqrt(a.distSqr(b)) * 2);
        for (int i = 0; i <= steps; i++) {
            double t = (double) i / Math.max(steps, 1);
            if (!openWater(new BlockPos(Mth.floor(Mth.lerp(t, a.getX() + 0.5, b.getX() + 0.5)), a.getY(),
                    Mth.floor(Mth.lerp(t, a.getZ() + 0.5, b.getZ() + 0.5))))) return false;
        }
        return true;
    }

    @Override
    public void travel(Vec3 input) {
        if (level().isClientSide()) return;
        if (cooldown > 0) cooldown--;
        tickModes();
        BlockPos w = water(blockPosition());
        if (w == null) return;
        if (path.isEmpty() && moveGoal.getMoveTarget() != null) moveGoal.arrived();     // ordered to where it already is
        if (isTransport() && unloadAt == null && tickCount % 5 == 0) takeAboard();
        LivingEntity gunTarget = armed() ? getTargetGoal().getTarget() : null;
        if (gunTarget != null && !gunTarget.isAlive()) gunTarget = null;
        if (hull().weapon == Weapon.MAGMA && !(gunTarget instanceof ShipPrototype)) gunTarget = null;   // the Lava Ghast only hunts ships
        if (ownBuildingForced()) gunTarget = null;
        Aim aim = gunTarget != null ? Aim.at(gunTarget) : buildingAim();
        if (aim != null && !mayShoot(aim)) aim = null;
        // a target out of range is chased (not while holding position, and a move order comes first)
        if (aim != null && moveGoal.getMoveTarget() == null && windUp < 0) {
            // the anchor, the ram and the hooks are drawn at a fixed length: their ships stop dead at that distance instead of coasting into the target
            boolean reaching = hull().weapon == Weapon.ANCHOR || hull().weapon == Weapon.RAM || hull().weapon == Weapon.GRAPPLE;
            float stop = hull().weapon == Weapon.GRAPPLE ? hull().range - 0.4f : reaching ? Math.min(hull().range - 0.7f, 6.8f)
                    : Math.max(hull().range - 2, hull().range * 0.85f);
            if (reachOf(aim) <= stop) {
                path.clear();
                if (reaching) throttle = 0;
            }
            else if (!getHoldPosition() && chaseCooldown-- <= 0) {
                chaseCooldown = 40;
                if (aim.unit != null && !(hull().elite() && !(aim.unit instanceof ShipPrototype))) sailTo(aim.unit.blockPosition());
                else if (aim.unit != null) sailTo(aim.unit.blockPosition(), Math.max(SHORE_REACH, hull().range));
                else if (!sailTo(BlockPos.containing(aim.x, aim.mid, aim.z), Math.max(SHORE_REACH, hull().range)) && !buildingForced) dropBuilding(aim.building);
            }
        }
        float wanted = getYRot(), power = 0;
        if (!path.isEmpty()) {
            Vec3 to = Vec3.atBottomCenterOf(path.get(0)).subtract(position());
            double flat = Math.sqrt(to.x * to.x + to.z * to.z);
            if (flat < closest - 0.25) { closest = flat; stuck = 0; }
            else if (touching) stuck++;
            // another ship may be sitting on the waypoint: then near enough will do
            if (flat < (path.size() == 1 ? 1.5 : 2.5) || stuck > STUCK_TICKS) {
                path.remove(0);
                closest = Double.MAX_VALUE;
                stuck = 0;
                if (path.isEmpty()) moveGoal.arrived();
            } else {
                wanted = yawTo(to.x, to.z);
                float error = Math.abs(Mth.wrapDegrees(wanted - getYRot()));
                power = error > 70 ? 0.15f : error > 25 ? 0.5f : 1f;
                if (path.size() == 1) power = Math.min(power, (float) Math.max(0.2, flat / 3));
            }
        } else if (unloadAt != null) {
            // stern first: the ramp is at the back; the Ancient transport's bridge is on its left side, so it comes alongside
            wanted = hull() == Hull.ANCIENT_TRANSPORT ? yawTo(unloadAt.getX() + 0.5 - getX(), unloadAt.getZ() + 0.5 - getZ()) + 90
                    : yawTo(getX() - unloadAt.getX() - 0.5, getZ() - unloadAt.getZ() - 0.5);
            if (ramp < 0 && Math.abs(Mth.wrapDegrees(wanted - getYRot())) < 8) {
                ramp = RAMP_TICKS;
                level().broadcastEntityEvent(this, UNLOAD_EVENT);
            }
            if (ramp >= 0 && ramp-- == 0) {
                putAshore(unloadAt);
                unloadAt = null;
            }
        } else if (aim != null) {
            wanted = yawTo(aim.x - getX(), aim.z - getZ());     // both warships shoot over the bow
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
        keepApart();
        if (path.isEmpty() && moveGoal.getMoveTarget() == null) shoot(wanted, aim);
        else { windUp = -1; flameLeft = 0; arrowsLeft = 0; gripLeft = 0; }
        if (flameLeft > 0 && flameLeft-- % PULSE == 0) burn();
        if (arrowsLeft > 0 && --arrowWait <= 0) looseArrow(aim);
        if (gripLeft > 0) pull();
    }

    /** The shortest way from the other hull's line to this one's: {x, z}. */
    public static double[] between(ShipPrototype a, ShipPrototype b) {
        double al = a.half(), bl = b.half();
        double ax = -Mth.sin(a.getYRot() * Mth.DEG_TO_RAD) * al, az = Mth.cos(a.getYRot() * Mth.DEG_TO_RAD) * al;
        double bx = -Mth.sin(b.getYRot() * Mth.DEG_TO_RAD) * bl, bz = Mth.cos(b.getYRot() * Mth.DEG_TO_RAD) * bl;
        double cx = a.getX() - b.getX(), cz = a.getZ() - b.getZ();
        double cross = ax * bz - az * bx;
        if (Math.abs(cross) > 1e-6 && Math.abs((cx * az - cz * ax) / cross) <= 1 && Math.abs((cx * bz - cz * bx) / cross) <= 1)
            return new double[] {0, 0};     // the lines cross
        double[] best = null;
        for (int end = -1; end <= 1; end += 2) {
            // an end of a against line b, and an end of b against line a
            double px = cx + end * ax, pz = cz + end * az;
            double t = Mth.clamp((px * bx + pz * bz) / (bl * bl), -1, 1);
            best = shorter(best, px - t * bx, pz - t * bz);
            double qx = -cx + end * bx, qz = -cz + end * bz;
            double u = Mth.clamp((qx * ax + qz * az) / (al * al), -1, 1);
            best = shorter(best, u * ax - qx, u * az - qz);
        }
        return best;
    }

    private static double[] shorter(double[] best, double x, double z) {
        return best == null || x * x + z * z < best[0] * best[0] + best[1] * best[1] ? new double[] {x, z} : best;
    }

    /** Moves this ship away from any hull closer than BEAM (the other one does the same), never out of water it can sail. */
    private void keepApart() {
        double x = 0, z = 0;
        for (var other : level().getEntitiesOfClass(ShipPrototype.class, getBoundingBox().inflate(half() + 2.8 + 4.4, 1, half() + 2.8 + 4.4), s -> s != this && s.isAlive())) {
            double[] v = between(this, other);
            double d = Math.sqrt(v[0] * v[0] + v[1] * v[1]);
            double clear = (beam() + other.beam()) / 2;
            if (d >= clear) continue;
            double dx = v[0], dz = v[1], length = d;
            if (length < 0.01) {      // the lines cross: part the centres
                dx = getX() - other.getX();
                dz = getZ() - other.getZ();
                length = Math.sqrt(dx * dx + dz * dz);
            }
            if (length < 0.01) {      // exactly on top of each other: the two ids pick opposite ways
                double a = (getId() + other.getId()) * 2.4;
                dx = Math.cos(a) * (getId() < other.getId() ? 1 : -1);
                dz = Math.sin(a) * (getId() < other.getId() ? 1 : -1);
                length = 1;
            }
            double step = Math.min(PUSH, (clear - d) * 0.1);
            x += dx / length * step;
            z += dz / length * step;
        }
        touching = x != 0 || z != 0;
        if (!touching) return;
        double length = Math.sqrt(x * x + z * z);
        if (length > PUSH) { x *= PUSH / length; z *= PUSH / length; }
        BlockPos here = water(blockPosition()), there = water(BlockPos.containing(getX() + x, getY(), getZ() + z));
        if (there != null && (navigable(there) || here != null && !navigable(here) && square(there, 1)))
            move(MoverType.SELF, new Vec3(x, 0, z));
    }

    /** one arrow of the volley, at the target if it is still there */
    private void looseArrow(Aim target) {
        int i = ARROWS - arrowsLeft;
        arrowsLeft--;
        arrowWait = ARROW_GAP;
        if (target == null) { arrowsLeft = 0; return; }
        float rad = getYRot() * Mth.DEG_TO_RAD;
        double side = (i - 1) * 5.0 / 16 * SIZE, ahead = hull().muzzleAhead * SIZE;
        double up = WATERLINE + (hull().muzzleUp + (i == 1 ? 10 / 16f : 0)) * SIZE;
        Vec3 from = new Vec3(getX() - Mth.sin(rad) * ahead + Mth.cos(rad) * side, getY() + up, getZ() + Mth.cos(rad) * ahead + Mth.sin(rad) * side);
        Vec3 to = new Vec3(target.x, target.mid, target.z).subtract(from);
        RoceShipBolt arrow = new RoceShipBolt(EntityRegistrar.SHIP_BOLT.get(), level());
        arrow.setLook(RoceShipBolt.ARROW);
        arrow.launch(this, from, to.normalize(), hull().damage, hull().range);
        level().addFreshEntity(arrow);
    }

    /** the thrown anchor: every enemy in the lane ahead of the bow, once */
    private void sweepAnchor() {
        float rad = getYRot() * Mth.DEG_TO_RAD;
        Vec3 ahead = new Vec3(-Mth.sin(rad), 0, Mth.cos(rad));
        float reach = hull().range;
        for (LivingEntity victim : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(reach + 2, 3, reach + 2))) {
            if (victim == this || !victim.isAlive() || !RoceShipBolt.enemy(this, victim)) continue;
            Vec3 to = victim.position().subtract(position());
            double size = victim.getBbWidth() / 2;
            double along = to.x * ahead.x + to.z * ahead.z, side = Math.abs(to.x * ahead.z - to.z * ahead.x);
            if (along <= 0 || along - size > reach || side > size + ANCHOR_HALF || Math.abs(to.y) > 3) continue;
            victim.hurt(damageSources().mobAttack(this), hull().damage);
        }
    }

    /** drags the hooked target towards the bow; it lets go when the target dies or is close enough */
    private void pull() {
        gripLeft--;
        if (gripped == null || !gripped.isAlive()) { gripLeft = 0; return; }
        Vec3 to = position().subtract(gripped.position());
        double flat = Math.sqrt(to.x * to.x + to.z * to.z);
        if (flat <= HOLD) return;
        double step = (flat - HOLD) / (gripLeft + 1);
        gripped.move(MoverType.SELF, new Vec3(to.x / flat * step, 0, to.z / flat * step));
        gripped.hurtMarked = true;
    }

    private static float yawTo(double x, double z) { return (float) (Mth.atan2(z, x) * Mth.RAD_TO_DEG) - 90; }

    private static final float SWING_SLACK = 2;

    /** Turns bow on, starts the attack clip, and lets the shot go when the clip does. */
    private void shoot(float bearing, Aim aim) {
        // an anchor, ram or hook already swinging still lands on an enemy that has only just drifted out of reach
        boolean swinging = windUp >= 0 && (hull().weapon == Weapon.ANCHOR || hull().weapon == Weapon.RAM || hull().weapon == Weapon.GRAPPLE);
        if (aim == null || reachOf(aim) > hull().range + (swinging ? SWING_SLACK : 0)) { windUp = -1; return; }
        float error = Math.abs(Mth.wrapDegrees(bearing - getYRot()));
        if (windUp < 0 && cooldown == 0 && error < 8) {
            aimingSiege = siegeAim(aim);
            boolean siege = hull().elite() && aimingSiege && hull().weapon != Weapon.WITCH, acid = hull().weapon == Weapon.WITCH && mode() == ACID && !hexAshore(aim);
            windUp = siege ? hull().siegeRelease() : acid ? ACID_RELEASE : hull().release;
            cooldown = siege ? hull().siegeCooldown() : acid ? ACID_COOLDOWN : hull().cooldown;
            lastAimError = error;
            level().broadcastEntityEvent(this, siege || hexAshore(aim) ? SIEGE_EVENT : ATTACK_EVENT);
        }
        if (windUp >= 0 && hull().elite() && aimingSiege != siegeAim(aim)) windUp = -1;   // the other weapon is running
        if (windUp >= 0 && windUp-- == 0) fire(aim);
        if (hull().weapon == Weapon.CRUISER && !aimingSiege && (waves == 2 || waves == 1) && --waveWait <= 0) fireDarts(aim);
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == ATTACK_EVENT || id == SIEGE_EVENT) { attackStart = tickCount; attackingBuilding = id == SIEGE_EVENT; }
        else if (id == UNLOAD_EVENT) unloadStart = tickCount;
        else super.handleEntityEvent(id);
    }

    private void fire(Aim aim) {
        if (hull().elite()) { fireElite(aim); shotsFired++; return; }
        float rad = getYRot() * Mth.DEG_TO_RAD;
        Hull hull = hull();
        Vec3 muzzle = new Vec3(getX() - Mth.sin(rad) * hull.muzzleAhead * SIZE, getY() + WATERLINE + hull.muzzleUp * SIZE, getZ() + Mth.cos(rad) * hull.muzzleAhead * SIZE);
        double dx = aim.x - muzzle.x, dz = aim.z - muzzle.z, dy = aim.mid - muzzle.y;
        double flat = Math.max(0.1, Math.sqrt(dx * dx + dz * dz));
        if ((hull.weapon == Weapon.BOLT || hull.weapon == Weapon.DART || hull.weapon == Weapon.BALLISTA) && aim.unit != null && Math.abs(dy) < 1.5) dy = 0;      // a level shot, so the bolt stays at deck height for everyone behind the target
        if (hull.weapon == Weapon.FLAME) {
            flameLeft = FLAME_TICKS;
        } else if (hull.weapon == Weapon.VOLLEY) {
            arrowsLeft = ARROWS;
            looseArrow(aim);
        } else if (hull.weapon == Weapon.ANCHOR) {
            sweepAnchor();
            damageBuilding(aim.building, hull.siege());
        } else if (hull.weapon == Weapon.RAM) {
            if (aim.unit != null) aim.unit.hurt(damageSources().mobAttack(this), hull.damage);
            else damageBuilding(aim.building, hull.siege());
        } else if (hull.weapon == Weapon.GRAPPLE) {
            if (aim.unit != null) {
                aim.unit.hurt(damageSources().mobAttack(this), hull.damage);
                gripped = aim.unit;
                gripLeft = PULL_TICKS;
            } else damageBuilding(aim.building, hull.siege());
        } else if (hull.weapon == Weapon.BALLISTA) {
            RoceShipBolt harpoon = new RoceShipBolt(EntityRegistrar.SHIP_BOLT.get(), level());
            harpoon.setLook(RoceShipBolt.HARPOON);
            harpoon.launch(this, muzzle, new Vec3(dx, dy, dz).normalize(), hull.damage, hull.range);
            level().addFreshEntity(harpoon);
        } else if (hull.weapon == Weapon.PEBBLES) {
            throwPebbles(muzzle, dx, dz, aim.mid - muzzle.y, flat);
        } else if (hull.weapon == Weapon.BOLT || hull.weapon == Weapon.DART) {
            RoceShipBolt bolt = new RoceShipBolt(EntityRegistrar.SHIP_BOLT.get(), level());
            bolt.setLook(hull.weapon == Weapon.DART ? RoceShipBolt.BONE : RoceShipBolt.BOLT);
            bolt.launch(this, muzzle, new Vec3(dx, dy, dz).normalize(), hull.damage, hull.range);
            level().addFreshEntity(bolt);
        } else {
            RoceShell shell = new RoceShell(level(), this, new ItemStack(ItemRegistrar.CANNONBALL.get()), hull.blast());
            shell.setPos(muzzle);
            shell.setShipShot(hull.shotLook());
            double speed = hull.weapon == Weapon.STONE ? 1.3 : 1.4;
            double slope = RoceShell.launchSlope(flat, aim.low - muzzle.y, speed, 0.04);
            shell.shoot(dx / flat, slope, dz / flat, (float) speed, 0.5f);
            level().addFreshEntity(shell);
        }
        shotsFired++;
    }

    private int waves, waveWait;

    /** a point on this ship: ahead of its middle, to its side and above the waterline, in model units / 16 */
    private Vec3 onShip(float ahead, float side, float up) {
        float rad = getYRot() * Mth.DEG_TO_RAD, a = ahead * SIZE, s = side * SIZE;
        return new Vec3(getX() - Mth.sin(rad) * a + Mth.cos(rad) * s, getY() + WATERLINE + up * SIZE, getZ() + Mth.cos(rad) * a + Mth.sin(rad) * s);
    }

    private RoceShipBolt bolt(int look, Vec3 from, Vec3 direction, float damage) {
        RoceShipBolt bolt = new RoceShipBolt(EntityRegistrar.SHIP_BOLT.get(), level());
        bolt.setLook(look);
        bolt.launch(this, from, direction.normalize(), damage, hull().range + 4);
        level().addFreshEntity(bolt);
        return bolt;
    }

    private RoceShell lob(int look, Vec3 from, Aim aim, float blast) {
        double dx = aim.x - from.x, dz = aim.z - from.z, flat = Math.max(0.1, Math.sqrt(dx * dx + dz * dz)), speed = 1.3;
        RoceShell shell = new RoceShell(level(), this, new ItemStack(ItemRegistrar.CANNONBALL.get()), blast);
        shell.setPos(from);
        shell.setShipShot(look);
        shell.shoot(dx / flat, RoceShell.launchSlope(flat, aim.low - from.y, speed, 0.04), dz / flat, (float) speed, 0.2f);
        level().addFreshEntity(shell);
        return shell;
    }

    private void fireElite(Aim aim) {
        Hull hull = hull();
        if (siegeAim(aim) && hull.weapon != Weapon.WITCH) {
            int look = switch (hull) { case STEAM_SUBMARINE -> RoceShell.DECK_SHELL; case RAIDER_FLAGSHIP -> RoceShell.STONE_BALL;
                case NETHER_CRUISER -> RoceShell.FIRE_CHARGE; default -> RoceShell.SOUL_BOULDER; };
            lob(look, onShip(hull.siegeAhead(), 0, hull.siegeUp()), aim, 2.5f);
            return;
        }
        Vec3 mid = new Vec3(aim.x, aim.mid, aim.z);
        switch (hull.weapon) {
            case SUBMARINE -> {
                Vec3 from = onShip(hull.muzzleAhead, 0, isSubmerged() ? -32 / 16f : hull.muzzleUp);
                if (isSubmerged()) from = new Vec3(from.x, Math.max(from.y, getY() - 0.4), from.z);     // a shallow bed would stop the mine
                bolt(RoceShipBolt.STEAM_MINE, from, mid.subtract(from), hull.damage).seek(aim.unit);
            }
            case FLAGSHIP -> { Vec3 from = onShip(hull.muzzleAhead, 0, hull.muzzleUp); bolt(RoceShipBolt.IRON_ARROW, from, mid.subtract(from), hull.damage); }
            case WITCH -> {
                if (mode() == ACID && !hexAshore(aim)) lob(RoceShell.ACID_FLASK, onShip(7.61f / 16, 0, 29.19f / 16), aim, 1f).setAcid(ACID_DAMAGE);
                else { Vec3 from = onShip(hull.muzzleAhead, 0, hull.muzzleUp); bolt(RoceShipBolt.HEX, from, mid.subtract(from), hull.damage); }
            }
            case CRUISER -> { waves = 3; fireDarts(aim); }
            case CARAVEL -> {
                Vec3 from = onShip(hull.muzzleAhead, 0, hull.muzzleUp);
                double flat = Math.max(1, Math.hypot(mid.x - from.x, mid.z - from.z));
                Vec3 to = mid.subtract(from), across = new Vec3(-to.z / flat, 0, to.x / flat);
                for (int i = 0; i < 9; i++)
                    bolt(RoceShipBolt.BIRDSHOT, from, to.add(across.scale((i - 4) * 0.22)).add(0, ((i * 7) % 5 - 2) * 0.12, 0), hull.damage);
            }
            default -> { }
        }
    }

    /** one of the Cruiser's three waves of five darts, three ticks apart, fanned sideways */
    private void fireDarts(Aim aim) {
        if (siegeAim(aim)) { waves = 0; return; }
        int row = 3 - waves;
        waves--;
        waveWait = 3;
        for (int k = -2; k <= 2; k++) {
            Vec3 from = onShip(hull().muzzleAhead, k * 4 / 16f, (16 + 4 * row) / 16f);
            double flat = Math.max(1, Math.hypot(aim.x - from.x, aim.z - from.z));
            Vec3 to = new Vec3(aim.x, aim.mid, aim.z).subtract(from), across = new Vec3(-to.z / flat, 0, to.x / flat);
            bolt(RoceShipBolt.FIRE_DART, from, to.add(across.scale(k * 0.35)), hull().damage);
        }
    }

    private void throwPebbles(Vec3 muzzle, double dx, double dz, double dy, double flat) {
        double speed = 1.3;
        double slope = RoceShell.launchSlope(flat, dy, speed, 0.04);
        for (int i = 0; i < PEBBLE_COUNT; i++) {
            double turn = Math.toRadians((i - PEBBLE_COUNT / 2) * PEBBLE_FAN), cos = Math.cos(turn), sin = Math.sin(turn);
            RoceShell stone = new RoceShell(level(), this, new ItemStack(ItemRegistrar.CANNONBALL.get()), 1.0f);
            stone.setPos(muzzle);
            stone.setShipShot(RoceShell.PEBBLE);
            stone.setPebble(hull().damage);
            stone.shoot((dx * cos - dz * sin) / flat, slope, (dx * sin + dz * cos) / flat, (float) speed, 0.3f);
            level().addFreshEntity(stone);
        }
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
        Aim site = buildingAim();
        if (site != null) {
            double tx = site.x - getX(), tz = site.z - getZ();
            double along = tx * ahead.x + tz * ahead.z, side = Math.abs(tx * ahead.z - tz * ahead.x);
            if (along > 0 && reachOf(site) <= range && side <= 1 + 0.45 * along) damageBuilding(site.building, hull().siege());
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
        entityData.define(MODE, 0);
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
    @Override public void updateAbilityButtons() {
        abilities = new Abilities();
        if (hull().weapon == Weapon.SUBMARINE || hull().weapon == Weapon.WITCH)
            abilities.add(new com.solegendary.reignofnether.ability.abilities.ShipMode(), com.solegendary.reignofnether.keybinds.Keybindings.abilitySlot1);
    }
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
    @Override public ResourceCost getCost() { return cost(hull()); }

    public static ResourceCost cost(Hull hull) {
        return switch (hull) {
            case TRANSPORT, PIRATE_TRANSPORT, DARK_TRANSPORT, NETHER_TRANSPORT -> ResourceCosts.SHIP_TRANSPORT;
            case PIERCER -> ResourceCosts.SHIP_PIERCER;
            case STEAM_CANNON -> ResourceCosts.SHIP_STEAM_CANNON;
            case ANCHOR_CARRACK -> ResourceCosts.SHIP_ANCHOR_CARRACK;
            case FLAME_WARCOG -> ResourceCosts.SHIP_FLAME_WARCOG;
            case CATAPULT_GALLEON -> ResourceCosts.SHIP_CATAPULT_GALLEON;
            case RAVEN_LONGBOAT -> ResourceCosts.SHIP_RAVEN_LONGBOAT;
            case MONSTER_CANOE -> ResourceCosts.SHIP_MONSTER_CANOE;
            case ZOMBIE_SIEGE_SHIP -> ResourceCosts.SHIP_ZOMBIE_SIEGE_SHIP;
            case BONE_RAM -> ResourceCosts.SHIP_BONE_RAM;
            case LAVA_GHAST -> ResourceCosts.SHIP_LAVA_GHAST;
            case OBSIDIAN_WARSHIP -> ResourceCosts.SHIP_OBSIDIAN_WARSHIP;
            case BASTION_FORK -> ResourceCosts.SHIP_BASTION_FORK;
            case ANCIENT_TRANSPORT -> ResourceCosts.SHIP_TRANSPORT;
            case TRIREME -> ResourceCosts.SHIP_TRIREME;
            case DROMON -> ResourceCosts.SHIP_DROMON;
            case FIRE_GALLEY -> ResourceCosts.SHIP_FIRE_GALLEY;
            case STEAM_SUBMARINE -> ResourceCosts.SHIP_STEAM_SUBMARINE;
            case RAIDER_FLAGSHIP -> ResourceCosts.SHIP_RAIDER_FLAGSHIP;
            case WITCH_DESTROYER -> ResourceCosts.SHIP_WITCH_DESTROYER;
            case NETHER_CRUISER -> ResourceCosts.SHIP_NETHER_CRUISER;
            case ANCIENT_CARAVEL -> ResourceCosts.SHIP_ANCIENT_CARAVEL;
        };
    }
    public int getFogRevealDuration() { return 0; }
    public void setFogRevealDuration(int d) { }
    @Override public void resetBehaviours() { path.clear(); unloadAt = null; ramp = -1; buildingTarget = null; buildingForced = false; aimBlock = null; }
    @Override public LivingEntity getTarget() { return targetGoal == null ? null : targetGoal.getTarget(); }

    // ---- AttackerUnit ----
    @Override public boolean getWillRetaliate() { return armed(); }
    @Override public boolean getAggressiveWhenIdle() { return armed(); }
    @Override public BlockPos getAttackMoveTarget() { return attackMoveTarget; }
    @Override public void setAttackMoveTarget(@Nullable BlockPos bp) { attackMoveTarget = bp; }
    @Override public boolean canAttackBuildings() { return armed() && hull().weapon != Weapon.MAGMA; }
    @Override public Goal getAttackGoal() { return null; }
    @Override public Goal getAttackBuildingGoal() { return null; }
    @Override public EnemySearchBehaviour getEnemySearchBehaviour() { return search; }
    @Override public void setEnemySearchBehaviour(EnemySearchBehaviour b) { search = b; }
    @Override public double getShownDamage() { return hull().damage; }
    @Override public int getShownProjectiles() { return hull().weapon == Weapon.FLAME ? FLAME_TICKS / PULSE : hull().weapon == Weapon.VOLLEY ? ARROWS : hull().weapon == Weapon.PEBBLES ? PEBBLE_COUNT : hull().weapon == Weapon.CRUISER ? 15 : hull().weapon == Weapon.CARAVEL ? 9 : armed() ? 1 : 0; }

    @Override public void tick() {
        super.tick();
        Unit.tick(this);
        AttackerUnit.tick(this);
        if (!level().isClientSide() && tickCount % 10 == 0)      // no fighting from the deck
            for (var passenger : getPassengers())
                if (passenger instanceof LivingEntity le)
                    le.addEffect(new net.minecraft.world.effect.MobEffectInstance(com.solegendary.reignofnether.registrars.MobEffectRegistrar.DISARM.get(), 15, 0, true, false));
    }

    @Override public void remove(RemovalReason reason) {
        runOnDeathCommand(reason);
        super.remove(reason);
    }
    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        addUnitSaveData(tag);
        if (hull().elite()) tag.putInt("ShipMode", mode() == SUBMERGED || mode() == DIVING ? (hull().weapon == Weapon.SUBMARINE ? SUBMERGED : ACID) : mode() == ACID ? ACID : 0);
    }
    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(MODE, tag.getInt("ShipMode"));
        readUnitSaveData(tag);
    }
}
