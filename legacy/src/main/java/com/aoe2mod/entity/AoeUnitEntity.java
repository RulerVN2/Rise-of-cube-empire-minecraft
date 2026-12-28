package com.aoe2mod.entity;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.civ.Civ;
import com.aoe2mod.civ.CivData;
import com.aoe2mod.entity.goal.DefendOwnerGoal;
import com.aoe2mod.entity.goal.FollowOwnerUnitGoal;
import com.aoe2mod.entity.goal.UnitRangedAttackGoal;
import com.aoe2mod.entity.goal.UnitWanderGoal;
import com.aoe2mod.unit.UnitCommand;
import com.aoe2mod.unit.UnitType;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.animal.horse.Markings;
import net.minecraft.world.entity.animal.horse.Variant;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.Optional;
import java.util.UUID;

/**
 * The player's soldiers (like the Recruits mod). No Emerald hiring: however summoned
 * (egg, card, /summon, dispenser...) a soldier belongs to the nearest player.
 * Unlike Recruits: no food healing (Monks later) and ranged units use no ammo.
 */
public class AoeUnitEntity extends PathfinderMob implements GarrisonAgent {
    private static final EntityDataAccessor<Optional<UUID>> DATA_OWNER =
            SynchedEntityData.defineId(AoeUnitEntity.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Boolean> DATA_PLANTED =
            SynchedEntityData.defineId(AoeUnitEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_COMMAND =
            SynchedEntityData.defineId(AoeUnitEntity.class, EntityDataSerializers.INT);

    /** Trebuchet: 0 = folded (can move, can't shoot) ... PACK_TICKS = set up (can shoot, can't move). */
    private static final EntityDataAccessor<Integer> DATA_PACK =
            SynchedEntityData.defineId(AoeUnitEntity.class, EntityDataSerializers.INT);
    /** Creeper (The Horde): fuse ticks burned (0 = not lit), synced so the client draws the swelling. */
    private static final EntityDataAccessor<Integer> DATA_FUSE =
            SynchedEntityData.defineId(AoeUnitEntity.class, EntityDataSerializers.INT);
    public static final int PACK_TICKS = 80;
    private boolean wantUnpack;
    private static final EntityDataAccessor<Integer> DATA_STANCE =
            SynchedEntityData.defineId(AoeUnitEntity.class, EntityDataSerializers.INT);

    private static final UUID CIV_HP = UUID.fromString("b2f0a3d1-0c6e-4c1a-9a51-3e5b7f0c0001");
    private static final UUID CIV_DMG = UUID.fromString("b2f0a3d1-0c6e-4c1a-9a51-3e5b7f0c0002");
    private static final UUID CIV_SPEED = UUID.fromString("b2f0a3d1-0c6e-4c1a-9a51-3e5b7f0c0003");
    private static final UUID CIV_ARMOR = UUID.fromString("b2f0a3d1-0c6e-4c1a-9a51-3e5b7f0c0004");
    private static final UUID SMITH_ATK = UUID.fromString("b2f0a3d1-0c6e-4c1a-9a51-3e5b7f0c0005");
    private static final UUID BASE_ARMOR_M = UUID.fromString("b2f0a3d1-0c6e-4c1a-9a51-3e5b7f0c0041");
    private static final UUID BASE_ARMOR_P = UUID.fromString("b2f0a3d1-0c6e-4c1a-9a51-3e5b7f0c0042");
    private double baseArmorM = Double.NaN, baseArmorP = Double.NaN;
    private double smithMeleeArmor;
    private static final UUID SMITH_ARMOR = UUID.fromString("b2f0a3d1-0c6e-4c1a-9a51-3e5b7f0c0006");
    private static final UUID MIL_HP = UUID.fromString("b2f0a3d1-0c6e-4c1a-9a51-3e5b7f0c0011");
    private static final UUID MIL_SPEED = UUID.fromString("b2f0a3d1-0c6e-4c1a-9a51-3e5b7f0c0012");
    private static final UUID MIL_ARMOR = UUID.fromString("b2f0a3d1-0c6e-4c1a-9a51-3e5b7f0c0013");
    private com.aoe2mod.tech.MilTech.Total mil = com.aoe2mod.tech.MilTech.Total.NONE;
    private boolean milInit;

    /** registerGoals() runs in Mob's constructor (before fields are set), so getUnit() derives from EntityType. */
    private UnitType unit;
    /** A flag in the private NBT of cavalry horses (no drops on death). */
    public static final String MOUNT_TAG = "aoe2_mount";
    private boolean mountDone;
    /** People inside a ram (Garrison): infantry / villagers make it faster and stronger. */
    public final com.aoe2mod.building.GarrisonStore riders = new com.aoe2mod.building.GarrisonStore();
    private int boostCount = -1;
    @Nullable private BlockPos garrisonCore;
    private int garrisonRam = -1;
    private int garrisonUntil;
    private static final net.minecraft.network.syncher.EntityDataAccessor<String> DATA_CIV =
            net.minecraft.network.syncher.SynchedEntityData.defineId(AoeUnitEntity.class, net.minecraft.network.syncher.EntityDataSerializers.STRING);
    private String civId = "";
    /** v815: RoN ability state mirrored to clients (UnitAbilities.encode). */
    private static final net.minecraft.network.syncher.EntityDataAccessor<String> DATA_ABIL =
            net.minecraft.network.syncher.SynchedEntityData.defineId(AoeUnitEntity.class, net.minecraft.network.syncher.EntityDataSerializers.STRING);
    public void setAbilitySync(String s) { if (!level().isClientSide && !s.equals(entityData.get(DATA_ABIL))) entityData.set(DATA_ABIL, s); }
    public String getAbilitySync() { return entityData.get(DATA_ABIL); }

    /** Set the civilization and sync to the client (to draw the right faction skin). */
    private void setCiv(String c) { civId = c; if (!level().isClientSide) entityData.set(DATA_CIV, c); }
    private double civRange;
    private double civRate;
    /** Extra from the owner's Blacksmith techs (arrows, range); melee and armour go through attributes. */
    private double smithProj;
    private double smithRange;
    private double smithAccuracy;
    private boolean smithInit;
    /** Enemy building (core position) a siege weapon targets; server only, not saved. */
    @Nullable private BlockPos siegeTarget;
    /** v932 (RoN Attack Ground): ground point to fire at; any other command clears it (setCommand). */
    @Nullable public BlockPos groundTarget;
    private double smithMelee = Double.NaN;
    private double smithArmor = Double.NaN;

    /** v591: the Witch's cooldown and potion pool (server only, not saved). */
    private com.aoe2mod.game.WitchPotions.State witchState;
    public com.aoe2mod.game.WitchPotions.State witchState() { if (witchState == null) witchState = new com.aoe2mod.game.WitchPotions.State(); return witchState; }

    public AoeUnitEntity(EntityType<? extends AoeUnitEntity> type, Level level) {
        super(type, level);
        this.unit = getUnit();
        if (this.unit != null && (this.unit.id.startsWith("slime") || this.unit.id.equals("magma_cube"))) {         // v824 RoN SlimeUnit: rolls when far from its target, hops when close
            this.hopControl = new SlimeHopControl(this);
            this.rollControl = new SlimeRollControl(this);
            this.moveControl = this.rollControl;
            this.setMaxUpStep(1.15F);
        }   // v589: Slime really hops like vanilla
        else if (this.unit != null && !this.unit.tags.contains("air") && !this.unit.tags.contains("ship") && (this.unit.isSiege() || this.getBbWidth() > 1.0F))
            this.setMaxUpStep(1.0F);   // v839: siege / wide units (2+ blocks) step up 1 block like a vanilla Ravager or horse; vanilla MoveControl never makes a mob wider than ~1.5 blocks jump (it compares the squared distance with the width), so they got stuck at 1-block steps
        if (this.unit != null && this.unit.tags.contains("air")) this.moveControl = new AirMoveControl(this);       // v605: air (Gyrodyne) hovers
        this.noCulling = true;   // not culled by view blocks (the RTS camera made units blink in and out)
        this.setPersistenceRequired();
    }

    /** Air (tag "air"): hovers above melee reach, only ranged non-siege units can hit it. */
    /** v687: air (Phantom, Gyrodyne, Airship) takes no fall damage: sometimes losing the fly order / getting stuck then falling was death. */
    @Override
    public boolean causeFallDamage(float dist, float mult, DamageSource source) { return !isAirUnit() && super.causeFallDamage(dist, mult, source); }

    public boolean isAirUnit() { return getUnit() != null && getUnit().tags.contains("air"); }

    /** Can hit air: ranged shooters (bow, crossbow, gun); melee and siege can't. */
    public boolean canHitAir() { return getUnit() != null && getUnit().isRanged() && !getUnit().isSiege(); }

    @Override
    protected net.minecraft.world.entity.ai.navigation.PathNavigation createNavigation(Level level) {
        UnitType u = getUnit();
        return u != null && u.tags.contains("air") ? new AirNavigation(this, level) : u != null && u.tags.contains("lava_walker") ? new LavaNavigation(this, level) : new UnitNavigation(this, level);      // v734: RoN patch
    }

    public UnitType getUnit() {
        if (unit == null) {
            ResourceLocation key = ForgeRegistries.ENTITY_TYPES.getKey(getType());
            unit = UnitType.byId(key == null ? "militia" : key.getPath());
        }
        return unit;
    }

    public static AttributeSupplier.Builder createAttributes(UnitType unit) {
        boolean ship = unit.tags.contains("ship");
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, com.aoe2mod.unit.Balance.has(unit.id) ? com.aoe2mod.unit.Balance.of(unit.id).hp() : unit.health)      // v540: balance table
                .add(Attributes.MOVEMENT_SPEED, com.aoe2mod.unit.Balance.has(unit.id) ? com.aoe2mod.unit.Balance.of(unit.id).speed() : unit.speed)
                .add(Attributes.ATTACK_DAMAGE, (ship || unit.tags.contains("golem")) && !unit.isRanged() ? unit.projDamage : 1.0D)       // soldiers: plus held weapon damage; melee ships (v414): projDamage is damage per hit
                .add(com.aoe2mod.registry.ModAttributes.PIERCE_ARMOR.get(), 0.0D)
                .add(Attributes.FOLLOW_RANGE, 64.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, ship ? 1.0D : 0.1D);
    }

    /** Ships (v414): water units, see ShipUnit. */
    public boolean isShip() { return getUnit().tags.contains("ship"); }

    // ------------------------------------------------------------ data / storage
    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_OWNER, Optional.empty());
        this.entityData.define(DATA_COMMAND, UnitCommand.FOLLOW.ordinal());
        this.entityData.define(DATA_PLANTED, false);
        this.entityData.define(DATA_STANCE, com.aoe2mod.unit.UnitStance.AGGRESSIVE.ordinal());
        this.entityData.define(DATA_PACK, 0);
        this.entityData.define(DATA_CIV, "");
        this.entityData.define(DATA_ABIL, "");
        this.entityData.define(DATA_FUSE, 0);
        this.entityData.define(DATA_SLIME, 0);
        this.entityData.define(DATA_HOPPING, false);
        this.entityData.define(DATA_SIEGE, 0);
    }

    // ------------------------------------------------------------ v824: RoN SlimeUnit movement / squish / roll state
    private static final EntityDataAccessor<Boolean> DATA_HOPPING = SynchedEntityData.defineId(AoeUnitEntity.class, EntityDataSerializers.BOOLEAN);
    private SlimeHopControl hopControl;
    private SlimeRollControl rollControl;
    public float squish, oSquish, targetSquish, rollAngle, oRollAngle;
    private double prevRollX, prevRollZ;
    private boolean slimeWasOnGround;

    public boolean isHopping() { return this.entityData.get(DATA_HOPPING); }

    /** Server: RoN picks jumping when the target is within 6 blocks and rolling otherwise. */
    private void chooseSlimeMovement() {
        if (hopControl == null || !onGround()) return;
        LivingEntity t = getTarget();
        boolean hop = t != null && t.isAlive() && distanceToSqr(t) < 36.0D;
        if (hop != isHopping()) {
            this.entityData.set(DATA_HOPPING, hop);
            this.moveControl = hop ? hopControl : rollControl;
        }
    }

    /** Both sides, before super.tick (as Slime.tick): squish eases to its target. */
    private void slimeSquishStart() { squish += (targetSquish - squish) * 0.5F; oSquish = squish; }

    /** Both sides, after super.tick: landing / take-off squish, roll angle (client), magma floor (server). */
    private void slimeTickEnd() {
        boolean magma = getUnit().id.equals("magma_cube");
        if (onGround() && !slimeWasOnGround) {
            if (level().isClientSide) landParticles(magma);
            else {
                playSound(magma ? SoundEvents.MAGMA_CUBE_SQUISH : SoundEvents.SLIME_SQUISH, 0.4F * slimeSize(), 0.7F + random.nextFloat() * 0.2F);
                if (magma) createMagma();
            }
            targetSquish = -0.5F;
        } else if (!onGround() && slimeWasOnGround) targetSquish = 1.0F;
        slimeWasOnGround = onGround();
        targetSquish *= 0.9F;
        if (level().isClientSide) handleRoll(magma);
        else if (magma && tickCount % 20 == 0) createMagma();
        if (!level().isClientSide && tickCount % 5 == 0) chooseSlimeMovement();
        if (isInWater() || isInLava()) setDeltaMovement(getDeltaMovement().x, 0.25D, getDeltaMovement().z);      // RoN: slimes float
    }

    private void landParticles(boolean magma) {
        int n = slimeSize();
        for (int j = 0; j < n * 8; j++) {
            float f = random.nextFloat() * 6.2831855F, f1 = random.nextFloat() * 0.5F + 0.5F;
            level().addParticle(magma ? net.minecraft.core.particles.ParticleTypes.FLAME : net.minecraft.core.particles.ParticleTypes.ITEM_SLIME,
                    getX() + Mth.sin(f) * n * 0.5F * f1, getY(), getZ() + Mth.cos(f) * n * 0.5F * f1, 0.0D, 0.0D, 0.0D);
        }
    }

    /** RoN SlimeUnit.handleRoll: the body turns a quarter per ~3 blocks moved, settling on the nearest quarter at rest (client only, for the renderer). */
    private void handleRoll(boolean magma) {
        double dx = getX() - prevRollX, dz = getZ() - prevRollZ;
        double moved = Math.sqrt(dx * dx + dz * dz);
        prevRollX = getX(); prevRollZ = getZ();
        oRollAngle = rollAngle;
        if (magma && isHopping()) {                                                   // RoN MagmaCubeUnit: while hopping it settles upright (multiples of 180)
            float diff = Math.round(rollAngle / 180.0F) * 180.0F - rollAngle;
            rollAngle += Math.signum(diff) * Math.min(Math.abs(diff), 12.0F);
        } else {
            boolean moving = moved > 0.005D;
            float target = moving ? ((float) Math.floor(rollAngle / 90.0F) + 1.0F) * 90.0F : Math.round(rollAngle / 90.0F) * 90.0F;
            float maxStep = moving ? (float) (moved * (isHopping() ? 44.0F : 33.0F)) : 12.0F;
            float diff = target - rollAngle;
            rollAngle += Math.signum(diff) * Math.min(Math.abs(diff), maxStep);
        }
        if (rollAngle >= 360.0F) { rollAngle -= 360.0F; oRollAngle -= 360.0F; }
    }

    /** RoN MagmaCubeUnit.createMagma: a size 4+ cube with Cube Magma leaves a floor of walkable magma (1 / 5 / 9 / 13 / 21 blocks by size) on natural ground for 5 seconds. */
    private void createMagma() {
        if (!(level() instanceof net.minecraft.server.level.ServerLevel sl) || slimeSize() < 4 || !ownerHasTech("cube_magma")) return;
        BlockPos on = getOnPos();
        int s = slimeSize();
        java.util.List<BlockPos> ps = new java.util.ArrayList<>();
        ps.add(on);
        if (s >= 3) { ps.add(on.north()); ps.add(on.east()); ps.add(on.south()); ps.add(on.west()); }
        if (s >= 4) { ps.add(on.north().east()); ps.add(on.south().west()); ps.add(on.north().west()); ps.add(on.south().east()); }
        if (s >= 5) { ps.add(on.north(2)); ps.add(on.south(2)); ps.add(on.east(2)); ps.add(on.west(2)); }
        if (s >= 6) {
            ps.add(on.north(2).east()); ps.add(on.south(2).east()); ps.add(on.north(2).west()); ps.add(on.south(2).west());
            ps.add(on.east(2).south()); ps.add(on.west(2).south()); ps.add(on.east(2).north()); ps.add(on.west(2).north());
        }
        for (BlockPos p : ps) {
            var st = sl.getBlockState(p);
            boolean natural = st.is(net.minecraft.tags.BlockTags.DIRT) || st.is(net.minecraft.tags.BlockTags.SAND) || st.is(net.minecraft.tags.BlockTags.BASE_STONE_OVERWORLD)
                    || st.is(net.minecraft.tags.BlockTags.BASE_STONE_NETHER) || st.is(net.minecraft.world.level.block.Blocks.GRAVEL) || st.is(net.minecraft.world.level.block.Blocks.SOUL_SAND);
            if (natural) com.aoe2mod.ability.TempBlocks.addReplacing(sl, p, com.aoe2mod.registry.ModBlocks.WALKABLE_MAGMA.get().defaultBlockState(), 100);   // buildings are not made of these, so they are never replaced
        }
    }

    // ------------------------------------------------------------ v733: RoN-style Slime (SlimeUnit): size 1..6, health / damage / hitbox by size
    private static final EntityDataAccessor<Integer> DATA_SIEGE = SynchedEntityData.defineId(AoeUnitEntity.class, EntityDataSerializers.INT);   // v910: Ravager Siege Mode (0 none, 1 burrowing, 2 sieged, 3 unburrowing)
    private static final EntityDataAccessor<Integer> DATA_SLIME = SynchedEntityData.defineId(AoeUnitEntity.class, EntityDataSerializers.INT);
    public static final int SLIME_START = 2, SLIME_MAX = 6;
    /** RoN's health by size (getMaxHealthForSize); the mod scales it relative to the unit type's base health in the balance table. */
    private static final int[] RON_SLIME_HP = {15, 15, 50, 90, 135, 180, 225};
    private static final UUID SLIME_HP = UUID.fromString("6d1f2a0e-5b7c-4a1e-9e3d-0c7a5b1f7733");
    private static final UUID SLIME_ATK = UUID.fromString("6d1f2a0e-5b7c-4a1e-9e3d-0c7a5b1f7734");

    public boolean isSizedSlime() { UnitType u = getUnit(); return u != null && (u.id.equals("slime") || u.id.equals("slime_small") || u.id.equals("magma_cube")); }      // v823: the Magma Cube is a SlimeUnit in RoN too

    private int slimeBase() { return getUnit().id.equals("slime_small") ? 1 : SLIME_START; }

    public int slimeSize() { int s = this.entityData.get(DATA_SLIME); return s > 0 ? s : slimeBase(); }

    public void setSlimeSize(int n, boolean resetHealth) {
        n = net.minecraft.util.Mth.clamp(n, 1, SLIME_MAX);
        this.entityData.set(DATA_SLIME, n);
        refreshDimensions();
        removeModifier(Attributes.MAX_HEALTH, SLIME_HP);
        removeModifier(Attributes.ATTACK_DAMAGE, SLIME_ATK);
        addModifier(Attributes.MAX_HEALTH, SLIME_HP, RON_SLIME_HP[n] / (double) RON_SLIME_HP[slimeBase()] - 1.0D, AttributeModifier.Operation.MULTIPLY_TOTAL);
        addModifier(Attributes.ATTACK_DAMAGE, SLIME_ATK, n / (double) slimeBase() - 1.0D, AttributeModifier.Operation.MULTIPLY_TOTAL);   // RoN: 2 damage per size
        if (resetHealth) setHealth(getMaxHealth());
        else if (getHealth() > getMaxHealth()) setHealth(getMaxHealth());
    }

    /** Max health of size n in the mod's current health ratio. */
    private float slimeHpFor(int n) { return getMaxHealth() / RON_SLIME_HP[slimeSize()] * RON_SLIME_HP[n]; }

    /** RoN getSizeForHealth. */
    private int slimeSizeForHealth(float h) {
        if (h >= slimeHpFor(5)) return 6;
        if (h > slimeHpFor(4)) return 5;
        if (h > slimeHpFor(3)) return 4;
        if (h > slimeHpFor(2)) return 3;
        if (h > slimeHpFor(1)) return 2;
        return 1;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (DATA_SLIME.equals(key)) refreshDimensions();
        if (DATA_SIEGE.equals(key) && level().isClientSide()) siegeTicks = siegeState() == SIEGE_SIEGED ? SIEGE_TRANSITION_TICKS : 0;      // client: like RoN, the server version manages siegeTicks itself
    }

    @Override
    public net.minecraft.world.entity.EntityDimensions getDimensions(net.minecraft.world.entity.Pose pose) {
        if (isSizedSlime()) { float w = 0.52F * slimeSize(); return net.minecraft.world.entity.EntityDimensions.scalable(w, w); }    // like the vanilla Slime
        return super.getDimensions(pose);
    }

    @Nullable private UUID consumeTarget;
    private int consumeUntil;

    /** RoN ConsumeSlime: can eat a same-owner Slime no bigger than itself, when not at max size or missing health. */
    public boolean canConsume(AoeUnitEntity t) {
        return t != this && isSizedSlime() && t.isSizedSlime() && t.isAlive() && t.getOwnerUUID().equals(getOwnerUUID())
                && slimeSize() >= t.slimeSize() && (slimeSize() < SLIME_MAX || getHealth() < getMaxHealth());
    }

    public void orderConsume(UUID t) {
        resetBehaviours();                                        // v950 (RoN): a new order cancels the old work
        consumeTarget = t;
        consumeUntil = this.tickCount + 600;
        setTarget(null);
        setRally(null);
        setCommand(UnitCommand.HOLD);
    }

    private void tickConsume() {
        if (this.tickCount > consumeUntil || !(level() instanceof net.minecraft.server.level.ServerLevel sl)) { consumeTarget = null; return; }
        if (!(sl.getEntity(consumeTarget) instanceof AoeUnitEntity t) || !canConsume(t)) { consumeTarget = null; return; }
        double reach = (getBbWidth() + t.getBbWidth()) * 0.5D + 0.8D;
        if (distanceToSqr(t) <= reach * reach) { consume(t); consumeTarget = null; return; }
        if (getNavigation().isDone() || this.tickCount % 20 == 0) getNavigation().moveTo(t, 1.0D);
    }

    /** RoN doHurtTarget with consumeTarget: grow by half the eaten size, heal, the eaten one vanishes (no splitting). */
    public void consume(AoeUnitEntity t) {
        float per = getMaxHealth() / RON_SLIME_HP[slimeSize()];            // mod health / RoN health
        float heal = t.slimeSize() != 1 ? t.getMaxHealth() / 2.0F + 20.0F * per : t.getMaxHealth();
        setSlimeSize(Math.min(SLIME_MAX, slimeSize() + t.slimeSize() / 2), false);
        heal(heal);
        if (level() instanceof net.minecraft.server.level.ServerLevel sl)
            sl.sendParticles(net.minecraft.core.particles.ParticleTypes.ITEM_SLIME, t.getX(), t.getY() + 0.4D, t.getZ(), 14, 0.3D, 0.3D, 0.3D, 0.05D);
        playSound(SoundEvents.SLIME_SQUISH, 1.0F, 0.8F);
        t.discard();
    }

    public int getFuse() { return this.entityData.get(DATA_FUSE); }

    public void setFuse(int f) { this.entityData.set(DATA_FUSE, f); }

    @Override
    public void die(net.minecraft.world.damagesource.DamageSource source) {
        super.die(source);
        if (!level().isClientSide) com.aoe2mod.game.HordeMonsters.onDeath(this);      // Slime splits...
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        getOwnerUUID().ifPresent(id -> tag.putUUID("Owner", id));
        tag.putInt("Command", getCommand().ordinal());
        tag.putBoolean("Planted", this.entityData.get(DATA_PLANTED));
        tag.putInt("Stance", getStance().ordinal());
        if (rally != null) tag.putLong("Rally", rally.asLong());
        if (buildSite != null) tag.putLong("BuildSite", buildSite.asLong());
        if (scenarioSlot > 0) tag.putInt("ScenarioSlot", scenarioSlot);
        tag.putString("Civ", civId);
        tag.putBoolean("MountDone", mountDone);
        riders.save(tag);
        if (this.entityData.get(DATA_SLIME) > 0) tag.putInt("SlimeSize", this.entityData.get(DATA_SLIME));
        if (siegeState() != SIEGE_NONE) { tag.putInt("SiegeState", siegeState()); tag.putFloat("SiegeYaw", siegeYaw); }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(DATA_OWNER, tag.hasUUID("Owner") ? Optional.of(tag.getUUID("Owner")) : Optional.empty());
        this.entityData.set(DATA_COMMAND, UnitCommand.byOrdinal(tag.getInt("Command")).ordinal());
        this.entityData.set(DATA_PLANTED, tag.getBoolean("Planted"));
        this.entityData.set(DATA_STANCE, tag.getInt("Stance"));
        this.entityData.set(DATA_SIEGE, tag.getInt("SiegeState"));
        this.siegeYaw = tag.getFloat("SiegeYaw");
        this.siegeTicks = SIEGE_TRANSITION_TICKS;
        this.rally = tag.contains("Rally") ? net.minecraft.core.BlockPos.of(tag.getLong("Rally")) : null;
        this.buildSite = tag.contains("BuildSite") ? net.minecraft.core.BlockPos.of(tag.getLong("BuildSite")) : null;
        this.scenarioSlot = tag.getInt("ScenarioSlot");
        setCiv(tag.getString("Civ"));
        this.mountDone = tag.getBoolean("MountDone");
        riders.load(tag);
        applyCivBonuses(false);
        if (tag.contains("SlimeSize")) setSlimeSize(tag.getInt("SlimeSize"), false);
    }

    public Optional<UUID> getOwnerUUID() { return this.entityData.get(DATA_OWNER); }

    /** Player slot assigned by the Map Builder (1..8, 0 = Gaia). Read when a scenario match starts. */
    public int scenarioSlot;

    /** v478: number of opening fire volleys the Fire Lancer has sprayed (read by GameTest). */
    public int openingVolleys;

    /** Take an owner by scenario slot (may be a fixed UUID of an unseated slot, so no Player). */
    public void adoptScenario(UUID owner, Civ civ, com.aoe2mod.civ.PlayerColor color) {
        this.entityData.set(DATA_OWNER, Optional.of(owner));
        if (level() instanceof net.minecraft.server.level.ServerLevel sl) {
            com.aoe2mod.pop.PopData.setWeight(sl.getServer(), getUUID(), com.aoe2mod.unit.UnitPop.of(getUnit().id));
            com.aoe2mod.pop.PopData.retarget(sl.getServer(), null, owner, getUUID());
            com.aoe2mod.civ.TeamColors.joinColor(this, sl.getServer(), color);
        }
        setCiv(civ == null ? "" : civ.id);
        applyCivBonuses(true);
        refreshSmith();
        Player op = this.level().getPlayerByUUID(owner);
        int rgb = (op != null ? com.aoe2mod.civ.CivData.getColor(op) : color).rgb;
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack stack = getItemBySlot(slot);
            if (stack.getItem() instanceof net.minecraft.world.item.DyeableLeatherItem d) d.setColor(stack, rgb);
            else if (stack.getItem() instanceof net.minecraft.world.item.ShieldItem)
                stack.getOrCreateTagElement("BlockEntityTag").putInt("Base", nearestDye(rgb).getId());   // vanilla shield: banner base in team colour
        }
    }

    /** Vanilla dye colour nearest the team colour (so vanilla shields show the team). */
    private static net.minecraft.world.item.DyeColor nearestDye(int rgb) {
        net.minecraft.world.item.DyeColor best = net.minecraft.world.item.DyeColor.WHITE;
        long bd = Long.MAX_VALUE;
        for (net.minecraft.world.item.DyeColor d : net.minecraft.world.item.DyeColor.values()) {
            int c = d.getTextColor();
            long dr = ((c >> 16) & 255) - ((rgb >> 16) & 255), dg = ((c >> 8) & 255) - ((rgb >> 8) & 255), db = (c & 255) - (rgb & 255);
            long dist = dr * dr + dg * dg + db * db;
            if (dist < bd) { bd = dist; best = d; }
        }
        return best;
    }

    /**
     * Apply the owner's Blacksmith techs to this soldier: melee damage and armour via attributes (synced to client),
     * arrow damage and range via own fields. Only acts when values change; safe to call repeatedly.
     */
    public void refreshSmith() {
        if (!(level() instanceof net.minecraft.server.level.ServerLevel sl)) return;
        com.aoe2mod.tech.SmithBonuses.Total t = com.aoe2mod.tech.SmithBonuses.Total.NONE;
        UUID owner = getOwnerUUID().orElse(null);
        com.aoe2mod.tech.MilTech.Total m = com.aoe2mod.tech.MilTech.Total.NONE;
        if (owner != null) {
            java.util.Set<String> have = com.aoe2mod.tech.PlayerTechData.get(sl.getServer()).techs(owner);
            t = com.aoe2mod.tech.SmithBonuses.total(have, getUnit().tags);
            m = com.aoe2mod.tech.MilTech.total(have, getUnit().id, getUnit().tags);
        }
        refreshMil(m);
        smithProj = t.proj();
        smithRange = t.range();
        smithAccuracy = Math.min(0.9D, t.accuracy() + m.accuracy());
        refreshMonk();
        refreshBaseArmor();
        if (smithInit && t.melee() == smithMelee && t.armor() == smithArmor && t.meleeArmor() == smithMeleeArmor) return;
        smithInit = true;
        smithMelee = t.melee();
        smithArmor = t.armor();
        smithMeleeArmor = t.meleeArmor();
        removeModifier(Attributes.ATTACK_DAMAGE, SMITH_ATK);
        removeModifier(Attributes.ARMOR, SMITH_ARMOR);
        removeModifier(com.aoe2mod.registry.ModAttributes.PIERCE_ARMOR.get(), SMITH_ARMOR);
        addModifier(Attributes.ATTACK_DAMAGE, SMITH_ATK, t.melee(), AttributeModifier.Operation.ADDITION);
        addModifier(Attributes.ARMOR, SMITH_ARMOR, t.meleeArmor(), AttributeModifier.Operation.ADDITION);
        addModifier(com.aoe2mod.registry.ModAttributes.PIERCE_ARMOR.get(), SMITH_ARMOR, t.armor(), AttributeModifier.Operation.ADDITION);
    }

    // ------------------------------------------------------------ Monk
    private static final UUID MONK_HP = UUID.fromString("b2f0a3d1-0c6e-4c1a-9a51-3e5b7f0c0007");
    private static final UUID MONK_SPEED = UUID.fromString("b2f0a3d1-0c6e-4c1a-9a51-3e5b7f0c0008");
    private int monkRecharge;
    private double monkRange;
    private boolean monkSanct;
    private boolean monkFervor;
    private boolean monkInit;

    public int getMonkRecharge() { return monkRecharge; }
    public void setMonkRecharge(int ticks) { this.monkRecharge = Math.max(0, ticks); }

    /** Whether this soldier's owner researched tech `id` (server only). */
    public boolean ownerHasTech(String id) {
        return level() instanceof net.minecraft.server.level.ServerLevel sl
                && com.aoe2mod.tech.MonkTech.has(sl.getServer(), getOwnerUUID().orElse(null), id);
    }

    /** Barracks / Archery Range / Stable / unique techs (MilTech): health, speed (mount too), armour. */
    private void refreshMil(com.aoe2mod.tech.MilTech.Total m) {
        if (getVehicle() instanceof LivingEntity v) {                     // the mount runs at the tech speed
            AttributeInstance vs = v.getAttribute(Attributes.MOVEMENT_SPEED);
            AttributeModifier cur = vs == null ? null : vs.getModifier(MIL_SPEED);
            if (vs != null && (cur == null ? 0.0D : cur.getAmount()) != m.speed()) {
                vs.removeModifier(MIL_SPEED);
                if (m.speed() != 0) vs.addPermanentModifier(new AttributeModifier(MIL_SPEED, "aoe2 tech", m.speed(), AttributeModifier.Operation.MULTIPLY_BASE));
            }
        }
        if (milInit && m.equals(mil)) return;
        double oldHp = milInit ? mil.hp() : 0.0D;
        milInit = true;
        mil = m;
        removeModifier(Attributes.MAX_HEALTH, MIL_HP);
        removeModifier(Attributes.MOVEMENT_SPEED, MIL_SPEED);
        removeModifier(Attributes.ARMOR, MIL_ARMOR);
        removeModifier(com.aoe2mod.registry.ModAttributes.PIERCE_ARMOR.get(), MIL_ARMOR);
        addModifier(Attributes.MAX_HEALTH, MIL_HP, m.hp(), AttributeModifier.Operation.ADDITION);
        addModifier(Attributes.MOVEMENT_SPEED, MIL_SPEED, m.speed(), AttributeModifier.Operation.MULTIPLY_BASE);
        addModifier(Attributes.ARMOR, MIL_ARMOR, m.meleeArmor(), AttributeModifier.Operation.ADDITION);
        addModifier(com.aoe2mod.registry.ModAttributes.PIERCE_ARMOR.get(), MIL_ARMOR, m.armor(), AttributeModifier.Operation.ADDITION);
        if (m.hp() > oldHp) heal((float) (m.hp() - oldHp));
    }

    /** Monk's Fervor (speed), Sanctity (health), Block Printing (range). */
    private void refreshMonk() {
        if (!getUnit().tags.contains("monk")) return;
        boolean sanct = ownerHasTech("sanctity");
        boolean fervor = ownerHasTech("fervor");
        monkRange = ownerHasTech("block_printing") ? com.aoe2mod.tech.MonkTech.RANGE_BLOCK_PRINTING : 0;
        if (monkInit && sanct == monkSanct && fervor == monkFervor) return;
        monkInit = true;
        monkSanct = sanct;
        monkFervor = fervor;
        removeModifier(Attributes.MAX_HEALTH, MONK_HP);
        removeModifier(Attributes.MOVEMENT_SPEED, MONK_SPEED);
        addModifier(Attributes.MAX_HEALTH, MONK_HP, sanct ? com.aoe2mod.tech.MonkTech.HP_SANCTITY : 0, AttributeModifier.Operation.ADDITION);
        addModifier(Attributes.MOVEMENT_SPEED, MONK_SPEED, fervor ? com.aoe2mod.tech.MonkTech.SPEED_FERVOR : 0, AttributeModifier.Operation.MULTIPLY_BASE);
        if (sanct) heal((float) com.aoe2mod.tech.MonkTech.HP_SANCTITY);
    }

    public double getSmithProj() { return smithProj; }

    /** Witch: total gold drained (debug / test). */

    /** Number of melee hits landed (debug / test). */
    public int meleeHits;
    private int mountedCd;

    /**
     * v544: melee cavalry strikes on its own when the target is in reach (horizontal from the horse), not relying on MeleeAttackGoal: mounted, that goal
     * often doesn't run (the horse holds movement) so cavalry stood beside archers for tens of seconds without striking. In reach, rein the horse in.
     */
    /** The horse with AI removed (weak: expires when unloaded; goals rebuilt on reload are removed again). */
    private static final java.util.Set<Mob> TAMED_MOUNTS = java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());

    private void mountedStrike() {
        // v546: cavalry horses lose all their own AI (PanicGoal made a shot horse bolt so cavalry couldn't close on archers); they only follow the rider.
        if (getVehicle() instanceof Mob hm && hm.getPersistentData().getBoolean(MOUNT_TAG) && TAMED_MOUNTS.add(hm)) {
            hm.goalSelector.removeAllGoals(g -> true);
            hm.targetSelector.removeAllGoals(g -> true);
        }
        if (!(getVehicle() instanceof LivingEntity horse) || getUnit().isRanged() || getUnit().isSiege()) return;
        if (mountedCd > 0) { mountedCd--; return; }
        LivingEntity t = getTarget();
        if (t == null || !t.isAlive() || getStance() == com.aoe2mod.unit.UnitStance.PASSIVE) return;
        double dx = t.getX() - horse.getX(), dz = t.getZ() - horse.getZ();
        double reach = horse.getBbWidth() * 0.5D + t.getBbWidth() * 0.5D + 1.3D;
        if (dx * dx + dz * dz > reach * reach || Math.abs(t.getY() - horse.getY()) > 2.5D) return;
        if (horse instanceof Mob hm) hm.getNavigation().stop();
        getNavigation().stop();
        getLookControl().setLookAt(t, 30.0F, 30.0F);
        var bal = com.aoe2mod.unit.Balance.of(getUnit().id);
        mountedCd = Math.max(8, (int) Math.round((bal != null ? bal.cd() : 20) / (1.0D + getCivRate())));
        swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        doHurtTarget(t);
    }
    public double getSmithRange() { return smithRange; }

    /** Percent of projectile spread reduced (Ballistics). */
    public double getSmithAccuracy() { return smithAccuracy; }

    /** Counts this unit in the owner's population (idempotent). */
    private void trackPop() {
        if (level() instanceof net.minecraft.server.level.ServerLevel sl) {
            com.aoe2mod.pop.PopData.setWeight(sl.getServer(), getUUID(), com.aoe2mod.unit.UnitPop.of(getUnit().id));     // v539: housing per type
            getOwnerUUID().ifPresent(o -> com.aoe2mod.pop.PopData.track(sl.getServer(), o, getUUID()));
        }
    }

    /** Real death / removal frees housing; only unloading still counts. */
    @Override
    public void remove(RemovalReason reason) {
        if (reason.shouldDestroy() && !riders.isEmpty() && level() instanceof net.minecraft.server.level.ServerLevel sl) { if (isShip()) com.aoe2mod.building.Garrison.sinkRiders(sl, this); else com.aoe2mod.building.Garrison.releaseRiders(sl, this); }   // ship sunk: people die with it; ram destroyed: riders jump out
        if (reason.shouldDestroy() && level() instanceof net.minecraft.server.level.ServerLevel sl) {
            getOwnerUUID().ifPresent(o -> com.aoe2mod.pop.PopData.untrack(sl.getServer(), o, getUUID()));
            net.minecraft.world.damagesource.DamageSource ds = getLastDamageSource();      // v354: diagnostic "vanishing unit": log removal reason, position, last damage source
            org.slf4j.LoggerFactory.getLogger("aoe2").info("[aoe2 {}] unit removed: {} id={} reason={} pos=({}, {}, {}) hp={} lastDamage={}", com.aoe2mod.Aoe2Mod.BUILD,
                    getUnit().id, getId(), reason, net.minecraft.util.Mth.floor(getX()), net.minecraft.util.Mth.floor(getY()), net.minecraft.util.Mth.floor(getZ()), String.format("%.1f", getHealth()), ds == null ? "none" : ds.getMsgId());
        }
        super.remove(reason);
    }

    public void setOwner(@Nullable Player player) {
        UUID prevOwner = getOwnerUUID().orElse(null);
        this.entityData.set(DATA_OWNER, Optional.ofNullable(player).map(Entity::getUUID));
        if (level() instanceof net.minecraft.server.level.ServerLevel sl) {
            com.aoe2mod.pop.PopData.setWeight(sl.getServer(), getUUID(), com.aoe2mod.unit.UnitPop.of(getUnit().id));
            com.aoe2mod.pop.PopData.retarget(sl.getServer(), prevOwner, player == null ? null : player.getUUID(), getUUID());
        }
        Civ civ = player == null ? null : CivData.getCiv(player);
        setCiv(civ == null ? "" : civ.id);
        applyCivBonuses(true);
        refreshSmith();
        dyeGear();
        if (player instanceof net.minecraft.server.level.ServerPlayer sp) com.aoe2mod.civ.TeamColors.join(this, sp);
    }

    /** Upgrade: take over owner, order, stance, rally point, civ, name and health ratio from the old soldier. */
    public void inheritFrom(AoeUnitEntity old) {
        this.entityData.set(DATA_OWNER, old.entityData.get(DATA_OWNER));
        trackPop();
        this.entityData.set(DATA_COMMAND, old.entityData.get(DATA_COMMAND));
        this.entityData.set(DATA_STANCE, old.entityData.get(DATA_STANCE));
        this.rally = old.rally;
        setCiv(old.civId);
        if (old.hasCustomName()) setCustomName(old.getCustomName());
        applyCivBonuses(false);
        refreshSmith();
        float frac = old.getMaxHealth() <= 0 ? 1F : old.getHealth() / old.getMaxHealth();
        setHealth(Math.max(1F, getMaxHealth() * frac));
        setPersistenceRequired();
    }

    /** The owner's civ bonuses: health/damage/speed/armour via attributes, range and fire rate via own fields. */
    private void applyCivBonuses(boolean healToFull) {
        removeModifier(Attributes.MAX_HEALTH, CIV_HP);
        removeModifier(Attributes.ATTACK_DAMAGE, CIV_DMG);
        removeModifier(Attributes.MOVEMENT_SPEED, CIV_SPEED);
        removeModifier(Attributes.ARMOR, CIV_ARMOR);
        removeModifier(com.aoe2mod.registry.ModAttributes.PIERCE_ARMOR.get(), CIV_ARMOR);
        double hp = 0, dmg = 0, speed = 0, armor = 0;
        civRange = 0;
        civRate = 0;
        Civ civ = Civ.byId(civId);
        if (civ != null) {
            for (Civ.UnitBonus b : civ.units) {
                if (!b.matches(getUnit().tags)) continue;
                hp += b.hp(); dmg += b.dmg(); speed += b.speed(); armor += b.armor();
                civRange += b.range(); civRate += b.rate();
            }
        }
        addModifier(Attributes.MAX_HEALTH, CIV_HP, hp, AttributeModifier.Operation.MULTIPLY_BASE);
        addModifier(Attributes.ATTACK_DAMAGE, CIV_DMG, dmg, AttributeModifier.Operation.MULTIPLY_BASE);
        addModifier(Attributes.MOVEMENT_SPEED, CIV_SPEED, speed, AttributeModifier.Operation.MULTIPLY_BASE);
        addModifier(Attributes.ARMOR, CIV_ARMOR, armor, AttributeModifier.Operation.ADDITION);
        addModifier(com.aoe2mod.registry.ModAttributes.PIERCE_ARMOR.get(), CIV_ARMOR, armor, AttributeModifier.Operation.ADDITION);   // civ "+armour" bonus applies to both kinds
        if (healToFull) setHealth(getMaxHealth());
    }

    private void removeModifier(net.minecraft.world.entity.ai.attributes.Attribute attribute, UUID id) {
        AttributeInstance inst = getAttribute(attribute);
        if (inst != null) inst.removeModifier(id);
    }

    private void addModifier(net.minecraft.world.entity.ai.attributes.Attribute attribute, UUID id, double amount,
                             AttributeModifier.Operation op) {
        AttributeInstance inst = getAttribute(attribute);
        if (inst != null && amount != 0.0D) inst.addPermanentModifier(new AttributeModifier(id, "aoe2 civ", amount, op));
    }

    /** Total armour from worn equipment (four pieces) for the ARMOR attribute. */
    private double equipmentArmor() {
        double sum = 0.0D;
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            for (AttributeModifier mod : getItemBySlot(slot).getAttributeModifiers(slot).get(Attributes.ARMOR)) sum += mod.getAmount();
        }
        return sum;
    }

    /** Base armour per the AoE2 table (unit/BaseArmor): melee = table (compensating gear armour), pierce = table. Not in the table: keep gear armour for both. */
    private void refreshBaseArmor() {
        if (getUnit().isSiege() && !isWagon() && !isShip()) return;      // siege ships (v417) still have BaseArmor armour
        double eq = equipmentArmor();
        int[] t = com.aoe2mod.unit.BaseArmor.of(getUnit().id);
        double m = t != null ? t[0] : (isWagon() ? WAGON_ARMOR : eq), p = t != null ? t[1] : (isWagon() ? WAGON_ARMOR : eq);
        var bal = com.aoe2mod.unit.Balance.of(getUnit().id);
        if (bal != null) { m = com.aoe2mod.unit.Balance.armorPoints(bal); p = m; }   // v911: Minecraft armour points like RoN (old armour types converted to points)
        double cm = m - eq;
        if (cm == baseArmorM && p == baseArmorP && getAttribute(Attributes.ARMOR) != null && getAttribute(Attributes.ARMOR).getModifier(BASE_ARMOR_M) != null) return;
        baseArmorM = cm;
        baseArmorP = p;
        removeModifier(Attributes.ARMOR, BASE_ARMOR_M);
        removeModifier(com.aoe2mod.registry.ModAttributes.PIERCE_ARMOR.get(), BASE_ARMOR_P);
        if (cm != 0.0D) addModifier(Attributes.ARMOR, BASE_ARMOR_M, cm, AttributeModifier.Operation.ADDITION);
        addModifier(com.aoe2mod.registry.ModAttributes.PIERCE_ARMOR.get(), BASE_ARMOR_P, p, AttributeModifier.Operation.ADDITION);
    }

    /** Added range (blocks) and faster-firing factor from the owner's civilization. */
    public double getCivRange() { return civRange + smithRange + monkRange + mil.range(); }
    public double getCivRate() { return civRate + mil.rate() + japaneseInfantryRate() + (oriflammeTicks > 0 ? ORIFLAMME_RATE : 0.0D) + (taikoTicks > 0 ? TAIKO_RATE : 0.0D); }

    /** Japanese: infantry attacks 33% faster from Feudal Age (by the owner's current age, server only). */
    private double japaneseInfantryRate() {
        if (!"japanese".equals(civId) || level().isClientSide || !getUnit().tags.contains("infantry") || getOwnerUUID().isEmpty()) return 0.0D;
        net.minecraft.server.MinecraftServer srv = level().getServer();
        return srv != null && com.aoe2mod.tech.PlayerTechData.get(srv).age(getOwnerUUID().get()) >= 1 ? 0.33D : 0.0D;
    }

    // ------------------------------------------------------------ Carnyx (Celts, v205)
    private static final int CARNYX_COOLDOWN = 300;          // 15 s cooldown
    private static final int CARNYX_BUFF_TICKS = 200;        // lasts at most 10 s (ends early if both hits were received)
    private static final double CARNYX_RADIUS = 10.0D;       // troops around the blower get the effect
    private static final double CARNYX_TRIGGER = 16.0D;      // blow when an enemy is within this range
    private int carnyxCooldown, carnyxTicks, carnyxHits;

    public boolean hasCarnyx() { return carnyxHits > 0 && carnyxTicks > 0; }

    /** Damage factor for the enemy's next hit (first x0.70; second x0.90), used once. */
    public float takeCarnyxCut() {
        if (!hasCarnyx()) return 1.0F;
        float k = carnyxHits >= 2 ? 0.70F : 0.90F;
        carnyxHits--;
        if (carnyxHits <= 0) carnyxTicks = 0;
        return k;
    }

    /** Horn blower: blows when an enemy is near; all same-owner soldiers within 10 blocks get the effect; then 15 s cooldown. */
    private void tickCarnyx() {
        if (carnyxCooldown > 0) { carnyxCooldown--; return; }
        if (this.tickCount % 10 != 3 || !(level() instanceof net.minecraft.server.level.ServerLevel sl)) return;
        var owner = getOwnerUUID();
        if (owner.isEmpty()) return;
        boolean foe = !sl.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(CARNYX_TRIGGER),
                e -> e != this && e.isAlive() && !(e instanceof DummyTarget)
                        && com.aoe2mod.building.BuildingDefense.isFoe(sl.getServer(), owner.get(), e)).isEmpty();
        if (!foe) return;
        carnyxCooldown = CARNYX_COOLDOWN;
        swing(InteractionHand.MAIN_HAND);
        playSound(SoundEvents.RAVAGER_ROAR, 1.6F, 0.55F);
        sl.sendParticles(net.minecraft.core.particles.ParticleTypes.NOTE, getX(), getY() + 2.0D, getZ(), 6, 0.5D, 0.3D, 0.5D, 0.5D);
        for (AoeUnitEntity u : sl.getEntitiesOfClass(AoeUnitEntity.class, getBoundingBox().inflate(CARNYX_RADIUS),
                e -> e.isAlive() && owner.equals(e.getOwnerUUID()) && !e.getUnit().isSiege())) {
            if (u.distanceToSqr(this) > CARNYX_RADIUS * CARNYX_RADIUS) continue;
            u.carnyxHits = 2;
            u.carnyxTicks = CARNYX_BUFF_TICKS;
            sl.sendParticles(net.minecraft.core.particles.ParticleTypes.CRIT, u.getX(), u.getY() + u.getBbHeight() + 0.2D, u.getZ(), 4, 0.25D, 0.1D, 0.25D, 0.05D);
        }
    }

    // ------------------------------------------------------------ Garrison (v344)
    @Override @Nullable public BlockPos garrisonCore() { return garrisonCore; }
    @Override public int garrisonRam() { return garrisonRam; }
    @Override public int garrisonUntil() { return garrisonUntil; }

    @Override
    public void orderGarrison(@Nullable BlockPos core, int ramId, int untilTick) {
        if (core != null || ramId >= 0) resetBehaviours();      // v950 (RoN): a garrison order cancels old work (walking, boarding, riding...)
        this.garrisonCore = core;
        this.garrisonRam = ramId;
        this.garrisonUntil = untilTick;
        if (core != null || ramId >= 0) { setRally(null); setTarget(null); setSiegeTarget(null); }
        else getNavigation().stop();
    }

    /** Cavalry leaving a building gets a new horse. */
    public void resetMount() { this.mountDone = false; }

    /** Number of infantry / villagers in the ram. */
    public int ramBoosters() {
        if (isShip()) return 0;                                           // transport ship: passengers don't make it faster / stronger
        int n = 0;
        for (CompoundTag t : riders.list()) if (com.aoe2mod.building.Garrison.boostsRam(t)) n++;
        return n;
    }

    /** +10 building damage per infantryman / villager in the ram. */
    public float ramBonusDamage() { return 10.0F * ramBoosters(); }

    /** People boarding / leaving a ram: update speed (+0.05 tiles/s each, relative to the cart's base speed). */
    public void onRidersChanged() {
        int n = ramBoosters();
        if (n == boostCount) return;
        boostCount = n;
        AttributeInstance sp = getAttribute(Attributes.MOVEMENT_SPEED);
        if (sp == null) return;
        sp.removeModifier(com.aoe2mod.building.Garrison.RAM_BOOST);
        if (n > 0) {
            // AoE2: a +0.05 step on base speed 0.5 (Battering Ram) => +10% per infantryman
            sp.addPermanentModifier(new AttributeModifier(com.aoe2mod.building.Garrison.RAM_BOOST, "aoe2_ram_boost", 0.10D * n, AttributeModifier.Operation.MULTIPLY_BASE));
        }
    }

    // ------------------------------------------------------------ Wagon Laager (Goths, v205)
    private static final int WAGON_SEATS = 4;
    private static final double WAGON_ARMOR = 6.0D;
    private java.util.UUID boardTarget;
    private int boardUntil;

    private boolean isWagon() { return getUnit().tags.contains("siege_wagon"); }

    /** Planted (Hold order, PERMANENT): the cart stands still, blocks the way, takes archers onto its deck. */
    public boolean isPlanted() { return isWagon() && this.entityData.get(DATA_PLANTED); }

    public boolean canPlant() { return isWagon() && !this.entityData.get(DATA_PLANTED); }

    /** Planting the cart: can never be undone. */
    public void plant() {
        if (!canPlant()) return;
        setRally(null);
        setTarget(null);
        getNavigation().stop();
        this.entityData.set(DATA_PLANTED, true);
        setCommand(UnitCommand.HOLD);
        if (level() instanceof net.minecraft.server.level.ServerLevel sl) {
            playSound(SoundEvents.ANVIL_LAND, 0.8F, 0.7F);
            sl.sendParticles(new net.minecraft.core.particles.BlockParticleOption(net.minecraft.core.particles.ParticleTypes.BLOCK,
                    net.minecraft.world.level.block.Blocks.DIRT.defaultBlockState()), getX(), getY() + 0.1D, getZ(), 24, 0.9D, 0.1D, 0.9D, 0.05D);
        }
    }

    public boolean wagonHasSeat() { return getPassengers().size() < WAGON_SEATS; }

    /** Boarding order: walk to the cart then board when close (max 30 s). */
    public void orderBoard(java.util.UUID wagon) {
        resetBehaviours();
        boardTarget = wagon;
        boardUntil = this.tickCount + 600;
    }

    private void tickBoard() {
        if (boardTarget == null) return;
        if (this.tickCount > boardUntil || !(level() instanceof net.minecraft.server.level.ServerLevel sl)) { boardTarget = null; return; }
        if (this.tickCount % 5 != 0) return;
        if (!(sl.getEntity(boardTarget) instanceof AoeUnitEntity w) || !w.isAlive() || !w.isPlanted()) { boardTarget = null; return; }
        if (distanceToSqr(w) <= 4.5D * 4.5D) {
            boardTarget = null;
            if (w.wagonHasSeat()) {
                setRally(null);
                setCommand(UnitCommand.HOLD);
                getNavigation().stop();
                startRiding(w, true);
            }
        }
    }

    // ------------------------------------------------------------ v910: Ravager Siege Mode (RoN ToggleSiegeMode)
    public static final int SIEGE_NONE = 0, SIEGE_BURROWING = 1, SIEGE_SIEGED = 2, SIEGE_UNBURROWING = 3;
    public static final int SIEGE_TRANSITION_TICKS = 40;
    public static final float SIEGE_SINK_DEPTH = 0.75F;
    public static final double SIEGE_FRONT_HALF_ANGLE = 60.0D;
    private int siegeTicks;
    private float siegeYaw;

    public int siegeState() { return this.entityData.get(DATA_SIEGE); }
    public boolean isSiegeLocked() { return siegeState() != SIEGE_NONE; }
    public boolean isSieged() { return siegeState() == SIEGE_SIEGED; }
    public boolean hasPillagerRider() { return getFirstPassenger() instanceof AoeUnitEntity a && a.getUnit().id.equals("pillager"); }
    /** Pillager rider of a Ravager in Siege Mode: double range, minimum range, arcing shots, bigger explosive arrows. */
    public boolean isSieging() { return getVehicle() instanceof AoeUnitEntity v && AoeUnitEntity.isRavager(v.getUnit().id) && v.isSieged(); }

    private void setSiegeState(int s) {
        this.entityData.set(DATA_SIEGE, s);
        this.siegeTicks = 0;
        com.aoe2mod.ability.UnitAbilities.setOn(this, "siege_mode", s == SIEGE_BURROWING || s == SIEGE_SIEGED);
    }

    public boolean startSiege() {
        if (!isRavager(getUnit().id) || siegeState() != SIEGE_NONE || !hasPillagerRider() || level().isClientSide()) return false;
        siegeYaw = getYRot();
        getNavigation().stop();
        setTarget(null);
        setSiegeState(SIEGE_BURROWING);
        siegeFx();
        return true;
    }

    public boolean stopSiege() {
        int s = siegeState();
        if (s != SIEGE_BURROWING && s != SIEGE_SIEGED) return false;
        int start = s == SIEGE_BURROWING ? SIEGE_TRANSITION_TICKS - siegeTicks : 0;      // cancelled midway: rise from the current depth
        setSiegeState(SIEGE_UNBURROWING);
        siegeTicks = Math.max(0, Math.min(SIEGE_TRANSITION_TICKS, start));
        siegeFx();
        return true;
    }

    public boolean toggleSiege() { return siegeState() == SIEGE_NONE ? startSiege() : stopSiege(); }

    /** 0 = fully up, 1 = fully sunk (smoothed). Used by the renderer and rider height. */
    public float siegeProgress(float partialTick) {
        float t = Math.min(1.0F, (siegeTicks + partialTick) / SIEGE_TRANSITION_TICKS);
        float p = switch (siegeState()) { case SIEGE_BURROWING -> t; case SIEGE_SIEGED -> 1.0F; case SIEGE_UNBURROWING -> 1.0F - t; default -> 0.0F; };
        return p * p * (3.0F - 2.0F * p);
    }

    public float siegeSink(float partialTick) { return siegeState() == SIEGE_NONE ? 0.0F : siegeProgress(partialTick) * SIEGE_SINK_DEPTH; }

    public boolean siegeTransitioning() { return siegeState() == SIEGE_BURROWING || siegeState() == SIEGE_UNBURROWING; }

    /** Only targets in the front arc (±60° around the facing when digging in) can be hit. */
    public boolean isInFront(LivingEntity t) {
        if (!isSiegeLocked()) return true;
        double dx = t.getX() - getX(), dz = t.getZ() - getZ(), len = Math.sqrt(dx * dx + dz * dz);
        if (len < 1.0E-4D) return true;
        float yaw = siegeYaw * ((float) Math.PI / 180.0F);
        return (dx * -net.minecraft.util.Mth.sin(yaw) + dz * net.minecraft.util.Mth.cos(yaw)) / len >= Math.cos(Math.toRadians(SIEGE_FRONT_HALF_ANGLE));
    }

    private void siegeFx() {
        var below = level().getBlockState(blockPosition().below());
        if (below.isAir()) return;
        playSound(below.getSoundType().getBreakSound(), 1.5F, 0.4F + (random.nextFloat() - 0.5F) * 0.2F);
        if (level() instanceof net.minecraft.server.level.ServerLevel sl)
            sl.sendParticles(new net.minecraft.core.particles.BlockParticleOption(net.minecraft.core.particles.ParticleTypes.BLOCK, below), getX(), getY(), getZ(), 50, 1.0D, 0.1D, 1.0D, 0.15D);
    }

    private void tickSiege() {
        int state = siegeState();
        siegeTicks++;
        if (!level().isClientSide()) {                                       // lock facing (server only; the client gets it via vanilla rotation sync)
            setYRot(siegeYaw); yRotO = siegeYaw; yBodyRot = siegeYaw; yBodyRotO = siegeYaw; yHeadRot = siegeYaw; yHeadRotO = siegeYaw;
        }
        getNavigation().stop();
        var dm = getDeltaMovement();
        setDeltaMovement(0.0D, Math.min(dm.y, 0.0D), 0.0D);
        if (state != SIEGE_SIEGED && siegeTicks % 4 == 0) siegeFx();
        if (level().isClientSide()) return;
        if (state != SIEGE_UNBURROWING && !hasPillagerRider()) { stopSiege(); return; }      // Pillager dismounts / dies: rise up
        LivingEntity t = getTarget();
        if (t != null && !isInFront(t)) setTarget(null);                    // only hit ahead
        if (siegeTicks >= SIEGE_TRANSITION_TICKS) {
            if (state == SIEGE_BURROWING) setSiegeState(SIEGE_SIEGED);
            else if (state == SIEGE_UNBURROWING) setSiegeState(SIEGE_NONE);
        }
    }

    @Override
    public void move(net.minecraft.world.entity.MoverType type, net.minecraft.world.phys.Vec3 v) {
        super.move(type, isSiegeLocked() ? new net.minecraft.world.phys.Vec3(0.0D, v.y, 0.0D) : v);
    }

    @Override
    public void push(double x, double y, double z) { if (!isSiegeLocked()) super.push(x, y, z); }

    @Override
    public void knockback(double strength, double x, double z) { if (!isSiegeLocked()) super.knockback(strength, x, z); }

    // ------------------------------------------------------------ v732: RoN-style riding (MountGoal / Eject)
    /** Riding pairs like RoN: Skeleton / Stray ride Spider (Cave Spider ~ Poison Spider too), Headhunter rides Hoglin. */
    public static boolean mountPair(String rider, String mount) {
        return (("skeleton_archer".equals(rider) || "stray".equals(rider)) && ("spider".equals(mount) || "cave_spider".equals(mount)))
                || ("piglin_headhunter".equals(rider) && "hoglin".equals(mount))
                || (("pillager".equals(rider) || "evoker".equals(rider)) && isRavager(mount));          // v740 (RoN MountGoal): Pillager / Evoker ride Ravager
    }

    public static boolean isRavager(String id) { return "ravager".equals(id); }       // v909: RoN Ravager (separate unit); Battering Ram is no longer a mount

    /** Research needed to ride this beast. */
    public static String mountTech(String mount) { return isRavager(mount) ? "ravager_cavalry" : mount.contains("spider") ? "spider_jockeys" : "hoglin_cavalry"; }       // v909: RoN: Ravager Cavalry (Keep) unlocks the Mount Ravager button

    public boolean isMountFor(AoeUnitEntity rider) { return rider != null && rider != this && mountPair(rider.getUnit().id, getUnit().id); }

    /** Vanilla-style seat height: the beast's ridingOffset + the rider's myRidingOffset. */
    public double seatHeight() {
        return switch (getUnit().id) {
            case "spider" -> 0.45D - 0.6D + 0.40D;          // Spider 0.9 x 0.5; Skeleton -0.6 (RoN uses exactly this vanilla formula, but in this mod the Skeleton still sank into the Spider's back so v800 raises it 0.40)
            case "cave_spider" -> 0.25D - 0.6D + 0.28D;
            case "hoglin" -> 1.25D - 0.45D;         // Hoglin cao 1,4 - 0,15; Piglin -0,45
            case "ravager" -> 2.1D - 0.6D;   // Ravager vanilla: ridingOffset 2,1; Illager -0,6
            default -> getBbHeight() * 0.75D;
        };
    }

    private java.util.UUID mountTarget;
    private int mountUntil;

    /** Mount order: walk to the beast then climb on within 2 blocks (RoN MountGoal.RANGE), max 30 s. */
    public void orderMount(java.util.UUID mount) {
        resetBehaviours();
        mountTarget = mount;
        mountUntil = this.tickCount + 600;
        setTarget(null);
        setRally(null);
        setCommand(UnitCommand.HOLD);
    }

    public boolean isMounting() { return mountTarget != null; }

    /** RoN MountGoal.SEARCH_RANGE: mount search range of the Mount button (30 blocks). */
    public static final double MOUNT_SEARCH_RANGE = 30.0D;

    /**
     * RoN MountGoal.autofind: find the nearest same-owner, free, matching mount within {@code range} blocks then order riding.
     * {@code needTech}: require the owner researched the unlock (AI); the player's Mount button is already locked by research so not needed.
     */
    public boolean autoMount(double range, boolean needTech) {
        if (isPassenger() || !(level() instanceof net.minecraft.server.level.ServerLevel sl)) return false;
        UUID owner = getOwnerUUID().orElse(null);
        if (owner == null) return false;
        AoeUnitEntity best = null;
        for (AoeUnitEntity m : sl.getEntitiesOfClass(AoeUnitEntity.class, getBoundingBox().inflate(range),
                x -> x.isAlive() && !x.isVehicle() && x.isMountFor(this) && x.getOwnerUUID().filter(owner::equals).isPresent() && x.distanceTo(this) <= range))
            if (best == null || m.distanceToSqr(this) < best.distanceToSqr(this)) best = m;
        if (best == null) return false;
        String tech = mountTech(best.getUnit().id);
        if (needTech && !tech.isEmpty() && !com.aoe2mod.tech.PlayerTechData.get(sl.getServer()).techs(owner).contains(tech)) return false;
        orderMount(best.getUUID());
        return true;
    }

    /** v732: the AI mounts like RoN MountGoal.autofind: same owner, free, within 16 blocks, researched. */
    private void aiAutoMount(net.minecraft.server.level.ServerLevel sl) {
        UUID owner = getOwnerUUID().orElse(null);
        if (owner == null || !com.aoe2mod.game.ai.AiPlayers.isAi(sl.getServer(), owner)) return;
        String uid = getUnit().id;
        if (!uid.equals("skeleton_archer") && !uid.equals("stray") && !uid.equals("piglin_headhunter")) return;
        autoMount(16.0D, true);
    }

    private void tickMount() {
        if (this.tickCount > mountUntil || !(level() instanceof net.minecraft.server.level.ServerLevel sl)) { mountTarget = null; return; }
        if (this.tickCount % 5 != 0) return;
        if (!(sl.getEntity(mountTarget) instanceof AoeUnitEntity m) || !m.isAlive() || m.isVehicle() || !m.isMountFor(this)
                || !m.getOwnerUUID().equals(getOwnerUUID()) || isPassenger()) { mountTarget = null; return; }
        double dx = getX() - m.getX(), dz = getZ() - m.getZ();
        if (dx * dx + dz * dz <= 2.0D * 2.0D) {
            mountTarget = null;
            getNavigation().stop();
            setTarget(null);
            startRiding(m, true);
            return;
        }
        if (getNavigation().isDone() || this.tickCount % 20 == 0) getNavigation().moveTo(m, 1.0D);
    }

    @Override
    protected boolean canAddPassenger(Entity p) {
        if (!isWagon()) return p instanceof AoeUnitEntity a && isMountFor(a) && getPassengers().isEmpty();      // v732: only RoN riding pairs
        return wagonHasSeat() && p instanceof AoeUnitEntity a && a.getUnit().tags.contains("foot_archer");
    }

    @Override
    protected void positionRider(Entity p, Entity.MoveFunction f) {
        if (!isWagon() && p instanceof AoeUnitEntity a && isMountFor(a)) { f.accept(p, getX(), getY() + seatHeight() - siegeSink(1.0F), getZ()); return; }      // v732
        if (!isWagon()) { super.positionRider(p, f); return; }
        int i = Math.max(0, getPassengers().indexOf(p));
        double dx = (i % 2 == 0) ? -0.45D : 0.45D, dz = (i < 2) ? -0.55D : 0.55D;
        net.minecraft.world.phys.Vec3 v = new net.minecraft.world.phys.Vec3(dx, 0.0D, dz).yRot(-this.yBodyRot * ((float) Math.PI / 180.0F));
        f.accept(p, getX() + v.x, getY() + 0.62D, getZ() + v.z);
    }

    @Override public boolean shouldRiderSit() { return !isWagon(); }                       // archers stand on the deck, not sit
    @Override public boolean canBeCollidedWith() { return isPlanted() && isAlive(); }     // a planted cart blocks like a wall
    @Override public boolean isPushable() { return !isPlanted() && !isSiegeLocked() && super.isPushable(); }

    @Override
    public void travel(net.minecraft.world.phys.Vec3 v) {
        if (isPlanted()) {
            setDeltaMovement(0.0D, getDeltaMovement().y, 0.0D);
            super.travel(net.minecraft.world.phys.Vec3.ZERO);
            return;
        }
        super.travel(v);
    }

    // ------------------------------------------------------------ Scara (Franks, v433)
    /** Scara aura: same-owner Knight-line cavalry (Knight, Cavalier, Paladin) within 6 blocks get +1 melee damage (no stacking across Scaras). */
    private static final UUID SCARA_ATK = UUID.fromString("b2f0a3d1-0c6e-4c1a-9a51-3e5b7f0c0033");
    private static final double SCARA_RADIUS = 6.0D;
    private int scaraTicks;

    private boolean scaraTarget() {
        String id = getUnit().id;
        return id.equals("knight") || id.equals("cavalier") || id.equals("paladin");
    }

    /** Every 0.5 s refresh a 1.5 s buff on the Knight line around the Scara (+1 ATTACK_DAMAGE at start, removed when it ends). */
    private void tickScara() {
        if (this.tickCount % 10 != 7 || !(level() instanceof net.minecraft.server.level.ServerLevel sl)) return;
        var owner = getOwnerUUID();
        if (owner.isEmpty()) return;
        int n = 0;
        for (AoeUnitEntity u : sl.getEntitiesOfClass(AoeUnitEntity.class, getBoundingBox().inflate(SCARA_RADIUS),
                e -> e != this && e.isAlive() && owner.equals(e.getOwnerUUID()) && e.scaraTarget())) {
            if (u.distanceToSqr(this) > SCARA_RADIUS * SCARA_RADIUS) continue;
            if (u.scaraTicks <= 0) u.addModifier(Attributes.ATTACK_DAMAGE, SCARA_ATK, 1.0D, AttributeModifier.Operation.ADDITION);
            u.scaraTicks = 30;
            n++;
        }
        if (n > 0 && this.tickCount % 20 == 7)
            sl.sendParticles(net.minecraft.core.particles.ParticleTypes.CRIT, getX(), getY() + 2.1D, getZ(), 3, 0.4D, 0.2D, 0.4D, 0.1D);
    }

    // ------------------------------------------------------------ Oriflamme (Franks, v203)
    /** Oriflamme Bearer aura: +12% attack speed, +1 pierce armour (arrow damage multiplied by the factor below). */
    public static final double ORIFLAMME_RATE = 0.12D;
    public static final float ORIFLAMME_PIERCE_MULT = 0.94F;
    private static final double ORIFLAMME_RADIUS = 8.0D;
    private int oriflammeTicks;

    public boolean hasOriflamme() { return oriflammeTicks > 0; }

    /** Franks' Foot Soldiers (infantry, spears too) and Light Horsemen (Scout, Light Cavalry, Hussar). */
    private boolean oriflammeTarget() {
        var tg = getUnit().tags;
        return "franks".equals(civId) && (tg.contains("infantry") || tg.contains("pike") || tg.contains("light_cavalry"));
    }

    /** Banner bearer: every 0.5 s refresh a 1.5 s aura for same-owner Franks soldiers within 8 blocks. */
    private void tickOriflamme() {
        if (this.tickCount % 10 != 5 || !(level() instanceof net.minecraft.server.level.ServerLevel sl)) return;
        var owner = getOwnerUUID();
        if (owner.isEmpty()) return;
        for (AoeUnitEntity u : sl.getEntitiesOfClass(AoeUnitEntity.class, getBoundingBox().inflate(ORIFLAMME_RADIUS),
                e -> e != this && e.isAlive() && owner.equals(e.getOwnerUUID()) && e.oriflammeTarget())) {
            if (u.distanceToSqr(this) <= ORIFLAMME_RADIUS * ORIFLAMME_RADIUS) u.oriflammeTicks = 30;
        }
        if (this.tickCount % 20 == 5) {
            sl.sendParticles(net.minecraft.core.particles.ParticleTypes.WAX_ON, getX(), getY() + 2.1D, getZ(), 3, 0.3D, 0.2D, 0.3D, 0.0D);
        }
    }

    /** Taiko Drummer (Japanese): war drums, same-owner infantry within 8 blocks attacks 12% faster (no stacking). */
    public static final double TAIKO_RATE = 0.12D;
    private static final double TAIKO_RADIUS = 8.0D;
    private int taikoTicks;

    public boolean hasTaikoBeat() { return taikoTicks > 0; }

    /** Influence radius of a support unit (blocks), 0 if not one; the client draws the ring (SupportAuraRenderer). */
    public double auraRadius() {
        return switch (getUnit().id) {
            case "taiko_drummer" -> TAIKO_RADIUS;
            case "oriflamme_bearer" -> ORIFLAMME_RADIUS;
            case "scara" -> SCARA_RADIUS;
            case "carnyx_player" -> CARNYX_RADIUS;
            case "smoke_bomber" -> 18.0D;            // smoke bomb throw range (SmokeThrowGoal.RANGE)
            default -> 0.0D;
        };
    }

    private boolean taikoTarget() {
        var tg = getUnit().tags;
        return tg.contains("infantry") || tg.contains("pike");
    }

    /** Every 0.5 s refresh a 1.5 s buff on nearby infantry; each second a drum beat (sound, note, drumstick swing) if soldiers are listening. */
    private void tickTaiko() {
        if (this.tickCount % 10 != 3 || !(level() instanceof net.minecraft.server.level.ServerLevel sl)) return;
        var owner = getOwnerUUID();
        if (owner.isEmpty()) return;
        int n = 0;
        for (AoeUnitEntity u : sl.getEntitiesOfClass(AoeUnitEntity.class, getBoundingBox().inflate(TAIKO_RADIUS),
                e -> e != this && e.isAlive() && owner.equals(e.getOwnerUUID()) && e.taikoTarget())) {
            if (u.distanceToSqr(this) > TAIKO_RADIUS * TAIKO_RADIUS) continue;
            u.taikoTicks = 30;
            n++;
        }
        if (n > 0 && this.tickCount % 20 == 3) {
            swing(InteractionHand.MAIN_HAND);
            playSound(SoundEvents.NOTE_BLOCK_BASEDRUM.value(), 1.4F, 0.6F);
            sl.sendParticles(net.minecraft.core.particles.ParticleTypes.NOTE, getX(), getY() + 2.1D, getZ(), 2, 0.4D, 0.2D, 0.4D, 0.5D);
        }
    }

    /** The owner's civilization id ("" if none). */
    public String getCivId() { return level().isClientSide ? entityData.get(DATA_CIV) : civId; }

    private int highlanderHits;
    private int highlanderDelay;
    private float highlanderDamage;
    @Nullable private LivingEntity highlanderTarget;

    /** Highlander (Celts): every 3rd attack's second slash, 50% of base damage. */
    private void tickHighlander() {
        if (highlanderDelay <= 0 || --highlanderDelay > 0) return;
        LivingEntity t = highlanderTarget;
        highlanderTarget = null;
        if (t == null || !t.isAlive() || distanceToSqr(t) > 16.0D || !(level() instanceof net.minecraft.server.level.ServerLevel sl)) return;
        swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        t.invulnerableTime = 0;                              // drop the first hit's invulnerability frame so the second lands
        t.hurt(damageSources().mobAttack(this), highlanderDamage);
        sl.sendParticles(net.minecraft.core.particles.ParticleTypes.CRIT, t.getX(), t.getY() + t.getBbHeight() * 0.6D, t.getZ(), 8, 0.25D, 0.25D, 0.25D, 0.15D);
        playSound(net.minecraft.sounds.SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 0.9F);
    }

    /** Logistica (Byzantines): Cataphract deals 25% splash to enemies adjacent to the target. */
    /** v904: stun (War Bear): until this tick can't strike / shoot (plus extreme slow to stand still). */
    public long stunUntil;

    public boolean isStunned() { return level().getGameTime() < stunUntil; }

    public void stun(int ticks) {
        stunUntil = Math.max(stunUntil, level().getGameTime() + ticks);
        resetBehaviours();                                                // v952 (RoN: STUN / FREEZE -> fullResetBehaviours): stun drops all current orders
        setRally(null);
        addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, ticks, 9, false, true));
    }

    @Override
    public boolean doHurtTarget(net.minecraft.world.entity.Entity target) {
        if (isSiegeLocked() && target instanceof LivingEntity sle && !isInFront(sle)) return false;      // v910: Siege Mode: only hits ahead
        if (isStunned()) return false;
        boolean hit = super.doHurtTarget(target);
        if (hit && getUnit().id.equals("war_bear") && target instanceof LivingEntity mauled) com.aoe2mod.event.RonTechEvents.bearSwipe(this, mauled);   // v904
        if (hit) meleeHits++;
        if (hit && getUnit().id.equals("marauder") && target instanceof LivingEntity stunned && meleeHits % 3 == 0) {     // v823 RoN Marauder big hit (every third attack): +3 damage, knockback 1.5 (x0.5 as vanilla), stun 2 s
            stunned.hurt(damageSources().mobAttack(this), 3.0F);
            stunned.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 40, 6));
            double dx = stunned.getX() - getX(), dz = stunned.getZ() - getZ();
            stunned.knockback(0.75D, -dx, -dz);
            com.aoe2mod.event.RonTechEvents.cleave(this, stunned);                              // Cleaving Flails (RoN: only on the big hit)
            playSound(net.minecraft.sounds.SoundEvents.ANVIL_LAND, 0.5F, 1.4F);
        }
        if (hit && target instanceof LivingEntity maimed && (getUnit().id.equals("axeman") || getUnit().id.equals("raider")) && ownerHasTech("maiming"))
            maimed.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, com.aoe2mod.tech.MilTech.MAIMING_TICKS, 0));   // Maiming (Nomad): slow
        if (hit && target instanceof LivingEntity ronT) com.aoe2mod.event.RonTechEvents.onMeleeHit(this, ronT);      // v810: Cleaving Flails, Cube Magma
        if (hit && getUnit().id.equals("highlander") && target instanceof LivingEntity victim && ++highlanderHits % 3 == 0) {
            highlanderTarget = victim;                       // 3rd hit: one more swing after 6 ticks
            highlanderDelay = 6;
            highlanderDamage = (float) getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.5F;
        }
        if (hit && getUnit().id.contains("cataphract") && level() instanceof net.minecraft.server.level.ServerLevel sl && ownerHasTech("logistica")) {
            UUID owner = getOwnerUUID().orElse(null);
            float dmg = (float) getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.25F;
            for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate(1.2D),
                    x -> x != target && x != this && x.isAlive() && com.aoe2mod.building.BuildingDefense.isFoe(sl.getServer(), owner, x))) {
                e.hurt(damageSources().mobAttack(this), dmg);
            }
        }
        return hit;
    }

    @Nullable
    public LivingEntity getOwner() {
        return getOwnerUUID().map(id -> (LivingEntity) this.level().getPlayerByUUID(id)).orElse(null);
    }

    @Nullable private net.minecraft.core.BlockPos rally;
    /** v685: the group moving together (null = alone). */
    @Nullable public GroupPace pace;

    @Nullable public net.minecraft.core.BlockPos getRally() { return rally; }

    public void setRally(@Nullable net.minecraft.core.BlockPos pos) {
        this.rally = pos;
        if (pos != null && isEngineer()) { buildSite = null; buildingNow = false; chargeTarget = null; }     // a move order drops the current job
    }

    // ---- War Engineer (Chinese): builds walls, plants explosives, repairs siege weapons (see EngineerGoal)
    private net.minecraft.core.BlockPos buildSite;
    private boolean buildingNow;
    private net.minecraft.core.BlockPos chargeTarget;
    private int chargeCooldown;

    public boolean isEngineer() { return getUnit().tags.contains("engineer"); }
    @Nullable public net.minecraft.core.BlockPos getBuildSite() { return buildSite; }
    public void setBuildSite(@Nullable net.minecraft.core.BlockPos pos) { this.buildSite = pos; if (pos == null) buildingNow = false; else { chargeTarget = null; rally = null; } }
    public boolean isBuildingNow() { return buildingNow; }
    public void setBuildingNow(boolean v) { this.buildingNow = v; }
    @Nullable public net.minecraft.core.BlockPos getChargeTarget() { return chargeTarget; }
    public void setChargeTarget(@Nullable net.minecraft.core.BlockPos pos) { this.chargeTarget = pos; if (pos != null) { buildSite = null; buildingNow = false; rally = null; } }
    public int getChargeCooldown() { return chargeCooldown; }
    public void setChargeCooldown(int t) { this.chargeCooldown = Math.max(0, t); }

    public com.aoe2mod.unit.UnitStance getStance() {
        return com.aoe2mod.unit.UnitStance.byOrdinal(this.entityData.get(DATA_STANCE));
    }

    public void setStance(com.aoe2mod.unit.UnitStance stance) {
        this.entityData.set(DATA_STANCE, stance.ordinal());
        if (stance == com.aoe2mod.unit.UnitStance.PASSIVE) setTarget(null);
    }

    /** PASSIVE stance: never takes a target. */
    @Override
    public void setTarget(@Nullable LivingEntity target) {
        if (target != null && getStance() == com.aoe2mod.unit.UnitStance.PASSIVE) target = null;
        if (target instanceof AoeUnitEntity air && air.isAirUnit() && !canHitAir()) target = null;      // v605: melee / siege can't target air
        // v952 (RoN AttackerUnit.tick): a player's building attack order is "forced": retaliating doesn't pull the unit off the building to fight soldiers (a new attack-unit order clears siegeTarget first)
        if (target != null && siegeTarget != null && !getUnit().isSiege() && getCommand() == UnitCommand.WANDER) return;
        // like AoE2: while carrying out a move (MOVE) they don't turn to fight on their own (soldiers used to stop mid-way by taking a target)
        if (target != null && getCommand() == UnitCommand.MOVE && getRally() != null && !attackMove) return;      // v863: attack-move (RoN Attack on the ground) still fights
        super.setTarget(target);
    }

    /** Same-type, same-owner soldiers within `radius` of this one (itself included). */
    public java.util.List<AoeUnitEntity> sameTypeNearby(double radius) {
        java.util.Optional<UUID> owner = getOwnerUUID();
        return this.level().getEntitiesOfClass(AoeUnitEntity.class, getBoundingBox().inflate(radius),
                u -> u.isAlive() && u.getUnit() == getUnit() && u.getOwnerUUID().equals(owner)
                        && u.distanceToSqr(this) <= radius * radius);
    }

    @Nullable public BlockPos getSiegeTarget() { return siegeTarget; }

    public void setSiegeTarget(@Nullable BlockPos pos) { this.siegeTarget = pos; }

    public UnitCommand getCommand() { return UnitCommand.byOrdinal(this.entityData.get(DATA_COMMAND)); }

    /** "Move to" order: drop the current target before setting the destination (a fighting soldier given a move order used to keep fighting until the target died). */
    /** v863: RoN attack-move: the MOVE order keeps engaging enemies met on the way (cleared by any other order). */
    public boolean attackMove;

    /**
     * v949 (RoN Unit.resetBehaviours): every new order cancels all current work first. A move order used to clear only target and destination, while
     * garrison orders (60 s, priority 0), boarding, riding, eating a Slime, planting explosives, attacking buildings, firing at ground stayed alive underneath
     * and kept control, so soldiers obeyed one order then stood ignoring the next.
     */
    public void resetBehaviours() {
        setTarget(null);
        attackMove = false;
        groundTarget = null;
        siegeTarget = null;
        garrisonCore = null; garrisonRam = -1; garrisonUntil = 0;
        boardTarget = null;
        mountTarget = null;
        consumeTarget = null;
        chargeTarget = null;
        if (isEngineer()) { buildSite = null; buildingNow = false; }
        getNavigation().stop();
    }

    public void orderMove(net.minecraft.core.BlockPos to) {
        resetBehaviours();
        attackMove = false;
        setTarget(null);
        setRally(to);
        setCommand(UnitCommand.MOVE);
    }

    public void setCommand(UnitCommand command) {
        if (isPlanted()) return;
        if (command == UnitCommand.MOVE && (siegeState() == SIEGE_SIEGED || siegeState() == SIEGE_BURROWING)) stopSiege();      // v910: move order: rise first                                          // a planted Wagon Laager stays put forever (HOLD)
        this.entityData.set(DATA_COMMAND, command.ordinal());
        if (command != UnitCommand.MOVE) attackMove = false;
        this.groundTarget = null;
        if (command != UnitCommand.WANDER) this.siegeTarget = null;       // other orders (move, hold, follow) cancel a building attack order
    }

    // ------------------------------------------------------------ AI
    @Override
    protected void registerGoals() {
        final boolean ship = isShip();                                    // v414: ships don't float like creatures, don't open doors, don't garrison, don't follow the owner / wander
        if (!ship) {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        if (!isAirUnit() && (!getUnit().isSiege() || com.aoe2mod.building.Garrison.ramCapacity(getUnit().id) == 0)) this.goalSelector.addGoal(0, new com.aoe2mod.entity.goal.GarrisonGoal(this));
        if (getNavigation() instanceof net.minecraft.world.entity.ai.navigation.GroundPathNavigation g) g.setCanOpenDoors(true);
        avoidWater(this);
        if (isLavaWalker()) allowLava(this);            // v771: Strider
        if (!isAirUnit()) this.goalSelector.addGoal(1, new net.minecraft.world.entity.ai.goal.OpenDoorGoal(this, true));
        }
        if (getUnit().tags.contains("monk")) {
            // Monks don't fight: convert enemies, heal allies, avoid monsters
            this.goalSelector.addGoal(1, new com.aoe2mod.entity.goal.MonkConvertGoal(this));
            this.goalSelector.addGoal(1, new net.minecraft.world.entity.ai.goal.AvoidEntityGoal<>(this,
                    net.minecraft.world.entity.monster.Monster.class, 8.0F, 1.0D, 1.25D));
            this.goalSelector.addGoal(2, new com.aoe2mod.entity.goal.MonkHealGoal(this));
        } else if (getUnit().tags.contains("engineer")) {
            // War Engineer: no fighting, avoids monsters; builds walls, plants explosives, repairs siege
            this.goalSelector.addGoal(1, new com.aoe2mod.entity.goal.EngineerGoal(this));
            this.goalSelector.addGoal(1, new net.minecraft.world.entity.ai.goal.AvoidEntityGoal<>(this,
                    net.minecraft.world.entity.monster.Monster.class, 8.0F, 1.0D, 1.25D));
        } else if (getUnit().tags.contains("siege_wagon") || getUnit().tags.contains("ship_transport")) {
            // Wagon Laager: attacks nothing, just a fort cart / firing platform for foot archers
        } else if (getUnit().tags.contains("witch")) {
            // v614: Witch like RoN: no normal attack, only throws potions (game/WitchPotions); avoids monsters
            this.goalSelector.addGoal(1, new net.minecraft.world.entity.ai.goal.AvoidEntityGoal<>(this,
                    net.minecraft.world.entity.monster.Monster.class, 8.0F, 1.0D, 1.25D));
        } else if (getUnit().id.equals("oriflamme_bearer") || getUnit().id.equals("carnyx_player") || getUnit().id.equals("taiko_drummer")) {
            // Oriflamme Bearer / Carnyx Player: no fighting, support only; avoid monsters
            this.goalSelector.addGoal(1, new net.minecraft.world.entity.ai.goal.AvoidEntityGoal<>(this,
                    net.minecraft.world.entity.monster.Monster.class, 8.0F, 1.0D, 1.25D));
        } else if (getUnit().id.equals("smoke_bomber")) {
            // Smoke Bomber: no fighting, only smoke bombs that make enemies deal less damage
            this.goalSelector.addGoal(1, new com.aoe2mod.entity.goal.SmokeThrowGoal(this));
        } else if (getUnit().tags.contains("bomber")) {
            this.goalSelector.addGoal(1, new com.aoe2mod.entity.goal.AirshipBombGoal(this));      // v613: airship drops TNT + Pillager self defence
        } else if (getUnit().isSiege()) {
            // siege engines operate on their own: pick targets (units, buildings) in range, advance / back off and fire
            this.goalSelector.addGoal(1, new com.aoe2mod.entity.goal.SiegeAttackGoal(this));
        } else if (getUnit().isRanged()) {
            this.goalSelector.addGoal(1, new UnitRangedAttackGoal(this));
            this.goalSelector.addGoal(1, new com.aoe2mod.entity.goal.UnitBuildingAttackGoal(this));      // ranged soldiers also shoot buildings when ordered
        } else {
            this.goalSelector.addGoal(1, new com.aoe2mod.entity.goal.AoeMeleeGoal(this, 1.15D, true));
            this.goalSelector.addGoal(1, new com.aoe2mod.entity.goal.UnitBuildingAttackGoal(this));      // attack buildings when ordered (v127)
        }
        this.goalSelector.addGoal(2, new com.aoe2mod.entity.goal.UnitMoveGoal(this, 1.1D));
        if (!ship) {
        this.goalSelector.addGoal(2, new FollowOwnerUnitGoal(this, 1.1D, 5.0F, 2.5F));
        this.goalSelector.addGoal(3, new UnitWanderGoal(this, 0.8D));
        this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));
        }

        if (getUnit().tags.contains("monk")) {
            // Monks only target soldiers / villagers of diplomatic enemies (to convert); player attack orders also set the target
            this.targetSelector.addGoal(5, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, true, false,
                    target -> com.aoe2mod.entity.goal.MonkConvertGoal.convertible(this, target)
                            && com.aoe2mod.diplomacy.DiplomacyData.enemyOf(this, getOwnerUUID().orElse(null), target)) {
                @Override
                public boolean canUse() {
                    return getStance() == com.aoe2mod.unit.UnitStance.AGGRESSIVE && getMonkRecharge() <= 0 && super.canUse();
                }
            });
            return;
        }
        if (getUnit().id.equals("oriflamme_bearer") || getUnit().id.equals("carnyx_player") || getUnit().id.equals("taiko_drummer") || getUnit().tags.contains("siege_wagon") || getUnit().tags.contains("engineer") || getUnit().tags.contains("ship_fishing")) return;   // don't pick targets
        if (getUnit().tags.contains("siege_ram")) return;                    // Battering Ram only attacks buildings (SiegeAttackGoal finds them)
        this.targetSelector.addGoal(1, new DefendOwnerGoal(this, true));    // who attacks the owner
        this.targetSelector.addGoal(2, new DefendOwnerGoal(this, false));   // the owner's target
        this.targetSelector.addGoal(3, new HurtByTargetGoal(this));
        // mustSee = false: RTS soldiers take enemies even when hidden by buildings / trees (vanilla drops an unseen target after 3 s), then go around to fight
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Mob.class, 10, false, false,
                target -> target instanceof Enemy && !(target instanceof AoeUnitEntity)) {   // v473: Dummy Target is also an auto target (AGGRESSIVE stance) to test melee soldiers
            @Override
            public boolean canUse() {                                       // only actively search for enemies in AGGRESSIVE stance
                return getStance() == com.aoe2mod.unit.UnitStance.AGGRESSIVE && super.canUse();
            }
        });
        // diplomatic enemies (players set Enemy): their soldiers / villagers / the player
        this.targetSelector.addGoal(5, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, false, false,
                target -> com.aoe2mod.diplomacy.DiplomacyData.enemyOf(this, getOwnerUUID().orElse(null), target)) {
            @Override
            public boolean canUse() {
                return getStance() == com.aoe2mod.unit.UnitStance.AGGRESSIVE && super.canUse();
            }
        });
    }

    /** RTS camera: hidden by buildings / trees shows a team-colour outline (client only, see ClientOcclusion). */
    @Override
    public boolean isCurrentlyGlowing() {
        if (level().isClientSide && net.minecraftforge.fml.loading.FMLEnvironment.dist.isClient()
                && com.aoe2mod.client.ClientOcclusion.hidden(this)) return true;
        return super.isCurrentlyGlowing();
    }

    /** v796: the Wizard clears bad effects (poison, slow, wither, fire...) from itself and own / allied soldiers within 7 blocks, every 2 s. */
    private void wizardDispel() {
        int cleaned = 0;
        for (net.minecraft.world.entity.Mob m : level().getEntitiesOfClass(net.minecraft.world.entity.Mob.class, getBoundingBox().inflate(7.0D),
                x -> x.isAlive() && (x == this || isAlliedTo(x)))) {
            boolean fixed = m.isOnFire() && m.getRemainingFireTicks() > 0;
            for (net.minecraft.world.effect.MobEffectInstance e : new java.util.ArrayList<>(m.getActiveEffects())) {
                if (e.getEffect().getCategory() == net.minecraft.world.effect.MobEffectCategory.HARMFUL) { m.removeEffect(e.getEffect()); fixed = true; }
            }
            if (fixed) {
                m.clearFire();
                cleaned++;
                if (level() instanceof net.minecraft.server.level.ServerLevel sl)
                    sl.sendParticles(net.minecraft.core.particles.ParticleTypes.HAPPY_VILLAGER, m.getX(), m.getY() + m.getBbHeight() * 0.6D, m.getZ(), 6, 0.3D, 0.4D, 0.3D, 0.0D);
            }
        }
        if (cleaned > 0) playSound(net.minecraft.sounds.SoundEvents.EVOKER_CAST_SPELL, 0.5F, 1.4F);
    }

    private int stuckChecks;

    /** v835: a unit whose hitbox sits inside solid blocks for two checks in a row (e.g. a Town Center was finished over it, a wide siege unit like the Gilded Tusker) is moved to the nearest free ground outside. */
    private void tickUnstick() {
        if (!isAlive() || isPassenger() || isNoGravity() || level().noCollision(this)) { stuckChecks = 0; return; }
        if (++stuckChecks < 2) return;
        net.minecraft.world.phys.AABB box = getBoundingBox();
        for (int r = 1; r <= 12; r++) {
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;
                    for (int dy = 0; dy <= 3; dy++) {
                        net.minecraft.world.phys.AABB t = box.move(dx, dy, dz);
                        if (!level().noCollision(this, t)) continue;
                        net.minecraft.core.BlockPos below = net.minecraft.core.BlockPos.containing((t.minX + t.maxX) / 2.0D, t.minY - 0.5D, (t.minZ + t.maxZ) / 2.0D);
                        if (level().getBlockState(below).isAir() || !level().getFluidState(below.above()).isEmpty()) continue;
                        getNavigation().stop();
                        teleportTo(getX() + dx, getY() + dy, getZ() + dz);
                        stuckChecks = 0;
                        return;
                    }
                }
            }
        }
    }

    private double stkX, stkZ;
    private int stkTicks;

    /** For tests: pretend the unit has been standing still on its path for 15 seconds. */
    public void debugForceStuck() { stkTicks = 150; stkX = getX(); stkZ = getZ(); }

    /**
     * v916: a unit that has a path but hardly moves (caught on a ledge, a fence, a corner or a crowd) is helped along, whatever order it follows:
     * after 1.5 s and 3 s it jumps, after 4 s it plans the path again, after 8 s it is set down on the path node after the next one.
     * Checked every 10 ticks, only while a path is active; flyers, ships, passengers and burrowed Ravagers are left alone.
     */
    private int inBuildingTicks;

    /** v918: a soldier that has been standing inside a building's footprint (a Town Center was finished over it, a foundation was dug around it) for 4 s is set down on free ground next to the building. */
    private void evictFromBuilding() {
        if (!(level() instanceof net.minecraft.server.level.ServerLevel sl) || tickCount < 100) { inBuildingTicks = 0; return; }
        net.minecraft.world.phys.AABB found = null;
        net.minecraft.world.phys.Vec3 pos = position().add(0.0D, 0.5D, 0.0D);
        for (com.aoe2mod.block.OwnedBlockEntity be : com.aoe2mod.economy.AreaRegistry.all(sl)) {
            if (!com.aoe2mod.building.BuildingHealth.isBuilding(be) || be.getKind().isGate()) continue;
            net.minecraft.world.phys.AABB b = be.hitbox();
            if (b != null && b.deflate(0.3D, 0.0D, 0.3D).contains(pos)) { found = b; break; }
        }
        if (found == null) { inBuildingTicks = 0; return; }
        if ((inBuildingTicks += 10) < 40) return;
        inBuildingTicks = 0;
        int cx = (int) Math.floor(getX()), cz = (int) Math.floor(getZ());
        net.minecraft.core.BlockPos best = null;
        double bd = Double.MAX_VALUE;
        for (int x = (int) Math.floor(found.minX) - 3; x <= (int) Math.ceil(found.maxX) + 3; x++)
            for (int z = (int) Math.floor(found.minZ) - 3; z <= (int) Math.ceil(found.maxZ) + 3; z++) {
                if (x >= found.minX - 0.2D && x + 1 <= found.maxX + 0.2D && z >= found.minZ - 0.2D && z + 1 <= found.maxZ + 0.2D) continue;
                for (int y = (int) Math.floor(found.minY) - 3; y <= (int) Math.floor(found.minY) + 3; y++) {
                    net.minecraft.core.BlockPos c = new net.minecraft.core.BlockPos(x, y, z), below = c.below();
                    if (!level().getBlockState(c).getCollisionShape(level(), c).isEmpty() || !level().getBlockState(c.above()).getCollisionShape(level(), c.above()).isEmpty()) continue;
                    if (level().getBlockState(below).getCollisionShape(level(), below).isEmpty() || !level().getFluidState(c).isEmpty() || !level().getFluidState(below).isEmpty()) continue;
                    double d = (x - cx) * (double) (x - cx) + (z - cz) * (double) (z - cz);
                    if (d < bd) { bd = d; best = c; }
                }
            }
        if (best != null) { getNavigation().stop(); teleportTo(best.getX() + 0.5D, best.getY(), best.getZ() + 0.5D); }
    }

    private void tickStuck() {
        evictFromBuilding();
        var nav = getNavigation();
        if (!isAlive() || isPassenger() || isAirUnit() || isShip() || isSiegeLocked() || isNoGravity() || nav.isDone()) { stkTicks = 0; stkX = getX(); stkZ = getZ(); return; }
        double dx = getX() - stkX, dz = getZ() - stkZ;
        stkX = getX(); stkZ = getZ();
        if (dx * dx + dz * dz > 0.04D) { stkTicks = 0; return; }
        stkTicks += 10;
        if (stkTicks == 30 || stkTicks == 60) getJumpControl().jump();
        if (stkTicks == 80) {                                                       // v919: plan again with the RoN-style grid A* (vanilla recomputePath is disabled in UnitNavigation)
            net.minecraft.core.BlockPos tp = nav.getTargetPos();
            if (tp != null) { net.minecraft.world.level.pathfinder.Path fp = RtsPath.find(this, tp, 6000); if (fp != null) nav.moveTo(fp, 1.1D); }
        }
        if (stkTicks < 160) return;
        stkTicks = 0;
        net.minecraft.world.level.pathfinder.Path p = nav.getPath();
        if (p == null) return;
        for (int i = Math.min(p.getNextNodeIndex() + 1, p.getNodeCount() - 1); i >= p.getNextNodeIndex(); i--) {
            net.minecraft.world.level.pathfinder.Node n = p.getNode(i);
            double tx = n.x + 0.5D, ty = n.y, tz = n.z + 0.5D;
            if (Math.abs(ty - getY()) > 3.0D || (tx - getX()) * (tx - getX()) + (tz - getZ()) * (tz - getZ()) > 36.0D) continue;       // only a short hop
            if (!level().noCollision(this, getBoundingBox().move(tx - getX(), ty - getY(), tz - getZ()))) continue;
            net.minecraft.core.BlockPos under = net.minecraft.core.BlockPos.containing(tx, ty - 0.5D, tz);
            if (!level().getBlockState(under).isFaceSturdy(level(), under, net.minecraft.core.Direction.UP)) continue;               // never set a unit down over a hole / void
            teleportTo(tx, ty, tz);
            return;
        }
    }

    /** Cavalry: the body faces the same way as the horse (otherwise they sit sideways). */
    @Override
    public void tick() {
        if (isSizedSlime()) slimeSquishStart();
        super.tick();
        if (isSizedSlime()) slimeTickEnd();
        com.aoe2mod.game.MilitiaConversion.tick(this);
        if (!level().isClientSide && tickCount > 200 && getUnit().id.equals("silverfish")) { discard(); return; }      // v815 RoN: silverfish live 10 s
        if (!level().isClientSide) com.aoe2mod.ability.UnitAbilities.tick(this);                                     // v815 RoN abilities (cooldowns, autocast, wither cloud)
        if (!level().isClientSide && tickCount % 10 == 0 && isAlive() && com.aoe2mod.game.LocalNightRules.BURNS.contains(getUnit().id)
                && com.aoe2mod.game.GloomZone.sunBurns(this)) setSecondsOnFire(8);          // v815: RoN undead burn in daylight outside night sources
        if (!level().isClientSide && getUnit().id.equals("bat") && isAlive()) {                                   // v915 RoN BatUnit: harmless spy, Slowness I in daylight outside night sources
            if (tickCount == 2) setStance(com.aoe2mod.unit.UnitStance.PASSIVE);
            if (tickCount % 10 == 0 && com.aoe2mod.game.GloomZone.sunSlows(this))
                addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 15, 0));
        }
        if (!level().isClientSide && tickCount % 40 == 5 && getUnit().id.equals("wizard") && isAlive()) wizardDispel();
        if (!level().isClientSide && tickCount % 100 == 17 && isAlive() && ownerHasTech("fortifying") && getAbsorptionAmount() < 6.0F) setAbsorptionAmount(Math.min(6.0F, getAbsorptionAmount() + 2.0F));      // v810 Fortifying
        if (isLavaWalker()) tickLavaWalk();
        if (siegeState() != SIEGE_NONE) tickSiege();
        if (!level().isClientSide && this.tickCount % 10 == 3) tickStuck();                                         // v916: stuck on terrain while following a path -> jump, repath, hop
        if (!level().isClientSide && this.tickCount % 20 == 11) tickUnstick();                                       // v835: unit left inside a block (building finished on top of it) -> pop out
        if (!level().isClientSide) tickHighlander();
        if (!level().isClientSide && this.tickCount % 20 == 7 && getUnit().id.endsWith("berserk") && getHealth() < getMaxHealth()) heal(0.37F);      // Berserk: regenerates 40 health/min per AoE2 (mod scale ~0.37/s)
        if (getVehicle() instanceof LivingEntity v) {
            this.yBodyRot = v.yBodyRot;
            this.yBodyRotO = v.yBodyRotO;
            var st = getUnit().style;
            boolean archer = isAggressive() && (st == com.aoe2mod.unit.UnitType.Style.BOW || st == com.aoe2mod.unit.UnitType.Style.LONGBOW || st == com.aoe2mod.unit.UnitType.Style.CROSSBOW);
            if (archer) {
                // mounted archers: turn the torso (up to 110 degrees from the horse) to the target so both arms aim straight, not arms bent sideways
                float rel = net.minecraft.util.Mth.clamp(net.minecraft.util.Mth.wrapDegrees(this.yHeadRot - v.yBodyRot), -110.0F, 110.0F);
                this.yBodyRot = v.yBodyRot + rel;
                this.yBodyRotO = this.yBodyRot;
                this.yHeadRot = this.yBodyRot + net.minecraft.util.Mth.clamp(net.minecraft.util.Mth.wrapDegrees(this.yHeadRot - this.yBodyRot), -10.0F, 10.0F);
            } else {
                float d = net.minecraft.util.Mth.clamp(net.minecraft.util.Mth.wrapDegrees(this.yHeadRot - this.yBodyRot), -60.0F, 60.0F);
                this.yHeadRot = this.yBodyRot + d;
            }
        }
    }

    /** Trebuchet: setup progress 0..1 (0 = folded, 1 = set up). The client uses it for animation. */
    public float getUnpackFraction() { return this.entityData.get(DATA_PACK) / (float) PACK_TICKS; }

    public boolean isUnpacked() { return this.entityData.get(DATA_PACK) >= PACK_TICKS; }

    /** Called by SiegeAttackGoal every tick when it wants to fire: the Trebuchet stands still and sets up (in customServerAiStep). */
    public void requestUnpack() { this.wantUnpack = true; }

    private void tickPack() {
        boolean want = wantUnpack;
        wantUnpack = false;
        int p = this.entityData.get(DATA_PACK);
        int step = ownerHasTech("kataparuto") ? 4 : 1;                       // Kataparuto (Japanese): Trebuchet packs / unpacks 4x faster
        int np = want ? Math.min(PACK_TICKS, p + step) : Math.max(0, p - step);
        if (np != p) {
            this.entityData.set(DATA_PACK, np);
            if (p == 0 || p == PACK_TICKS || np == 0 || np == PACK_TICKS) {
                this.playSound(np > p ? net.minecraft.sounds.SoundEvents.WOOD_PLACE : net.minecraft.sounds.SoundEvents.SCAFFOLDING_PLACE, 1.2F, np > p ? 0.6F : 0.8F);
                if (this.level() instanceof net.minecraft.server.level.ServerLevel sl && (np == PACK_TICKS || np == 0))
                    sl.sendParticles(net.minecraft.core.particles.ParticleTypes.CLOUD, getX(), getY() + 0.2D, getZ(), 10, 1.0D, 0.1D, 1.0D, 0.02D);
            }
        }
        if (want || np > 0) this.getNavigation().stop();                  // setting up / set up / folding: can't move
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (getUnit() == com.aoe2mod.unit.UnitType.NORDIC_TROOPS) {      // v907: javelin every 20 s, then the battleaxe (driven here, not as a goal)
            if (nordicJavelin == null) nordicJavelin = new com.aoe2mod.entity.goal.NordicJavelinGoal(this);
            nordicJavelin.tick();
        }
        if (this.tickCount % 20 == 5 && (boostCount < 0 || !riders.isEmpty() || boostCount > 0)) onRidersChanged();      // reapply speed after loading
        final boolean ship = isShip();
        if (!ship) {
        LeafGuard.check(this);                                          // don't stand on leaves
        WaterGuard.check(this);                                         // don't step into water, go around
        }
        if (getUnit().tags.contains("siege_trebuchet")) tickPack();
        if (getUnit().tags.contains("witch")) {                                          // v591: Witch throws potions on its own like Reign of Nether
            if (witchState == null) witchState = new com.aoe2mod.game.WitchPotions.State();
            com.aoe2mod.game.WitchPotions.tick(this, witchState);
        }
        if (getUnit().tags.contains("monster")) com.aoe2mod.game.HordeMonsters.tick(this);  // The Horde: Creeper lights its fuse...
        mountedStrike();
        // HOLD: stand still, still attack / shoot enemies in range
        if (getCommand() == UnitCommand.HOLD) this.getNavigation().stop();
        if (!ship && this.tickCount % 20 == 7) getOwnerUUID().ifPresent(o -> com.aoe2mod.building.BuildingExits.escapeIfInside(this, o));
        if (this.tickCount % 40 == 3) { trackPop(); refreshSmith(); }
        if (monkRecharge > 0) monkRecharge--;
        if (chargeCooldown > 0) chargeCooldown--;
        if (oriflammeTicks > 0) oriflammeTicks--;
        if (scaraTicks > 0 && --scaraTicks <= 0) removeModifier(Attributes.ATTACK_DAMAGE, SCARA_ATK);
        if (getUnit().id.equals("scara")) tickScara();
        if (taikoTicks > 0) taikoTicks--;
        if (getUnit().id.equals("taiko_drummer")) tickTaiko();
        if (getUnit().id.equals("oriflamme_bearer")) tickOriflamme();
        if (getUnit().id.equals("carnyx_player")) tickCarnyx();
        if (carnyxTicks > 0 && --carnyxTicks <= 0) carnyxHits = 0;
        if (isWagon() && !isPlanted() && !getPassengers().isEmpty()) ejectPassengers();     // leaving Hold: everyone gets off
        if (boardTarget != null) tickBoard();
        if (consumeTarget != null) tickConsume();
        if (!level().isClientSide && isSizedSlime() && this.entityData.get(DATA_SLIME) == 0) setSlimeSize(slimeBase(), true);    // v733: RoN starting size (2), small Slime size 1
        if (mountTarget != null) tickMount();
        else if (this.tickCount % 100 == 37 && !isPassenger() && level() instanceof net.minecraft.server.level.ServerLevel sl0) aiAutoMount(sl0);
        else if (isPassenger() && getVehicle() instanceof AoeUnitEntity w && w.isWagon() && getCommand() == UnitCommand.MOVE) stopRiding();   // move order: dismount
        if (getUnit().mounted && !mountDone && !this.isPassenger()) spawnMount();
    }

    /**
     * Cavalry get a horse on spawn: tamed, saddled (and armoured by unit), owned by the owner.
     * While mounted, Mob's getNavigation() returns the horse's navigation so every goal steers the horse.
     */
    /** v771: Strider (tag "lava_walker") stands and walks on lava, immune to fire, like the vanilla / RoN Strider. */
    public boolean isLavaWalker() { return getUnit() != null && getUnit().tags.contains("lava_walker"); }

    @Override
    public boolean canStandOnFluid(net.minecraft.world.level.material.FluidState fluid) { return isLavaWalker() && fluid.is(net.minecraft.tags.FluidTags.LAVA); }

    @Override
    public boolean fireImmune() { return isLavaWalker() || super.fireImmune(); }

    /** Allow paths through lava / fire (reverses the avoidWater part for fire). */
    public static void allowLava(net.minecraft.world.entity.Mob mob) {
        mob.setPathfindingMalus(net.minecraft.world.level.pathfinder.BlockPathTypes.LAVA, 0.0F);
        mob.setPathfindingMalus(net.minecraft.world.level.pathfinder.BlockPathTypes.DANGER_FIRE, 0.0F);
        mob.setPathfindingMalus(net.minecraft.world.level.pathfinder.BlockPathTypes.DAMAGE_FIRE, 0.0F);
    }

    /** Like vanilla Strider.tick(): in lava it floats to the surface (stands on it), if sunk deep it is pushed up. */
    private void tickLavaWalk() {
        if (!isInLava()) return;
        net.minecraft.world.phys.shapes.CollisionContext ctx = net.minecraft.world.phys.shapes.CollisionContext.of(this);
        if (ctx.isAbove(net.minecraft.world.level.block.LiquidBlock.STABLE_SHAPE, blockPosition(), true) && !level().getFluidState(blockPosition().above()).is(net.minecraft.tags.FluidTags.LAVA)) this.setOnGround(true);
        else this.setDeltaMovement(this.getDeltaMovement().scale(0.5D).add(0.0D, 0.05D, 0.0D));
    }

    /** Land units never path through water (they only swim if pushed in). */
    public static void avoidWater(net.minecraft.world.entity.Mob mob) {
        mob.setPathfindingMalus(net.minecraft.world.level.pathfinder.BlockPathTypes.WATER, -1.0F);
        mob.setPathfindingMalus(net.minecraft.world.level.pathfinder.BlockPathTypes.WATER_BORDER, 2.0F);
        mob.setPathfindingMalus(net.minecraft.world.level.pathfinder.BlockPathTypes.DANGER_FIRE, -1.0F);
        mob.setPathfindingMalus(net.minecraft.world.level.pathfinder.BlockPathTypes.DAMAGE_FIRE, -1.0F);
    }

    private void spawnMount() {
        mountDone = true;
        Horse horse = EntityType.HORSE.create(this.level());
        if (horse == null) return;
        horse.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), 0.0F);
        horse.setTamed(true);
        avoidWater(horse);
        getOwnerUUID().ifPresent(horse::setOwnerUUID);
        horse.getAttribute(Attributes.MAX_HEALTH).setBaseValue(30.0D);
        horse.setHealth(30.0F);
        horse.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.3375D);
        horse.getAttribute(Attributes.FOLLOW_RANGE).setBaseValue(64.0D);       // v483: the rider uses the HORSE's navigation (Mob.getNavigation), vanilla horses only have range 16 so cavalry couldn't find detours
        Item armor = switch (getUnit().horseArmor) {
            case "leather" -> Items.LEATHER_HORSE_ARMOR;
            case "iron" -> Items.IRON_HORSE_ARMOR;
            case "gold" -> Items.GOLDEN_HORSE_ARMOR;
            case "diamond" -> Items.DIAMOND_HORSE_ARMOR;
            default -> null;
        };
        // Horse variant / saddle / armour setters are private so go through NBT (Horse reads it back on load).
        net.minecraft.nbt.CompoundTag ht = horse.saveWithoutId(new net.minecraft.nbt.CompoundTag());
        ht.putInt("Variant", this.getRandom().nextInt(7) | (this.getRandom().nextInt(5) << 8));
        ht.put("SaddleItem", new ItemStack(Items.SADDLE).save(new net.minecraft.nbt.CompoundTag()));
        if (armor != null) ht.put("ArmorItem", new ItemStack(armor).save(new net.minecraft.nbt.CompoundTag()));
        horse.load(ht);
        horse.setPersistenceRequired();
        horse.getPersistentData().putBoolean(MOUNT_TAG, true);
        this.level().addFreshEntity(horse);
        this.startRiding(horse, true);
    }

    // ------------------------------------------------------------ factions
    @Override
    public boolean isAlliedTo(Entity other) {
        if (super.isAlliedTo(other)) return true;
        Optional<UUID> owner = getOwnerUUID();
        if (owner.isEmpty()) return false;
        if (other.getUUID().equals(owner.get())) return true;
        if (other instanceof AoeUnitEntity u && owner.equals(u.getOwnerUUID())) return true;
        return com.aoe2mod.diplomacy.DiplomacyData.alliedTo(this, owner.get(), other);   // diplomatic allies (both set Ally)
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        if (target instanceof AoeUnitEntity air && air.isAirUnit() && !canHitAir()) return false;
        return !isAlliedTo(target) && super.canAttack(target);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.is(net.minecraft.tags.DamageTypeTags.IS_FALL) && isAirUnit()) return false;
        Entity attacker = source.getEntity();
        boolean siegeBlast = source.getDirectEntity() instanceof com.aoe2mod.entity.SiegeBoulder sb && sb.isFriendlyFire();       // siege friendly fire (Mangonel, Bombard, Trebuchet, Rocket Cart...; not the Scorpion)
        if (attacker != null && isAlliedTo(attacker) && !siegeBlast) return false;   // not hurt by allies / owner
        if (getUnit().id.equals("magma_cube")) {                                 // v823 RoN MagmaCubeUnit.hurt: immune to fire and lava; melee attackers catch fire (20 ticks per size)
            if (source.is(net.minecraft.tags.DamageTypeTags.IS_FIRE)) return false;
            if (slimeSize() >= 2 && attacker instanceof AoeUnitEntity ma && !ma.getUnit().isRanged() && !ma.getUnit().isSiege()) ma.setRemainingFireTicks(40 * slimeSize() / 2);
        }
        boolean res = super.hurt(source, amount);
        if (res && isSizedSlime() && isAlive() && level() instanceof net.minecraft.server.level.ServerLevel sl) {      // v733: RoN SlimeUnit.hurt: shrinks with health, splits off a size 1 Slime
            int now = slimeSize(), want = slimeSizeForHealth(getHealth());
            if (want < now) {
                int n = getUnit().id.equals("magma_cube") ? 0 : (now >= 2 ? 1 : 0) + (now >= 4 ? 1 : 0) + (now >= 6 ? 1 : 0);      // RoN: the Magma Cube shrinks without spawning small ones (spawnTinySlime is empty)
                for (int i = 0; i < n; i++) com.aoe2mod.game.HordeMonsters.spawnTiny(sl, this, i, n);
            }
            if (want != now) setSlimeSize(want, false);
        }
        return res;
    }

    // ------------------------------------------------------------ interaction
    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) return super.mobInteract(player, hand);
        boolean mine = getOwnerUUID().isPresent() && player.getUUID().equals(getOwnerUUID().get());
        if (mine && player.isShiftKeyDown()) {     // Shift + right click: open the command panel (even holding an item)
            if (player instanceof net.minecraft.server.level.ServerPlayer sp) com.aoe2mod.network.ModNetwork.openUnitMenu(sp, this);
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        if (!player.getItemInHand(hand).isEmpty()) return super.mobInteract(player, hand);
        if (getOwnerUUID().isEmpty()) {          // unowned soldier: the first to touch it becomes owner
            if (!this.level().isClientSide) {
                setOwner(player);
                player.displayClientMessage(Component.translatable("message.aoe2.unit.claimed"), true);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        if (!mine) return InteractionResult.PASS;
        if (!this.level().isClientSide) {
            setCommand(getCommand().next());
            player.displayClientMessage(Component.translatable("message.aoe2.unit.command",
                    this.getDisplayName(), Component.translatable("message.aoe2.command." + getCommand().key)), true);
        }
        return InteractionResult.sidedSuccess(this.level().isClientSide);
    }

    // ------------------------------------------------------------ initialisation
    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                        MobSpawnType reason, @Nullable SpawnGroupData data, @Nullable CompoundTag tag) {
        SpawnGroupData result = super.finalizeSpawn(level, difficulty, reason, data, tag);
        if (getOwnerUUID().isEmpty()) {          // belongs to the nearest player, however spawned
            Player nearest = level.getNearestPlayer(this, 64.0D);
            if (nearest != null) setOwner(nearest);
        }
        equipUnit();
        return result;
    }

    private void equipUnit() {
        if (getUnit().isSiege() || isShip()) return;                        // siege engines / ships hold no weapon / armour
        if (!getUnit().tags.contains("witch")) equip(EquipmentSlot.MAINHAND, getUnit().weapon);      // v608: Witch empty handed like vanilla / Reign of Nether (thrown potions are only projectiles)
        if (getUnit().offhand != null) equip(EquipmentSlot.OFFHAND, getUnit().offhand);
        equip(EquipmentSlot.HEAD, getUnit().armor + "_helmet");
        equip(EquipmentSlot.CHEST, getUnit().armor + "_chestplate");
        equip(EquipmentSlot.LEGS, getUnit().armor + "_leggings");
        equip(EquipmentSlot.FEET, getUnit().armor + "_boots");
        for (EquipmentSlot slot : EquipmentSlot.values()) setDropChance(slot, 0.0F);
        applyBalanceMelee();
        dyeGear();
    }

    /** Armour and shield dyed in the owner's player colour (cloth/leather; metal is an unchanged overlay). */
    public void dyeGear() {
        Optional<UUID> id = getOwnerUUID();
        if (id.isEmpty()) return;
        Player owner = this.level().getPlayerByUUID(id.get());
        if (owner == null) return;
        int rgb = com.aoe2mod.civ.CivData.getColor(owner).rgb;
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack stack = getItemBySlot(slot);
            if (stack.getItem() instanceof net.minecraft.world.item.DyeableLeatherItem d) d.setColor(stack, rgb);
        }
    }

    /** v540: melee damage per hit = balance table (minus the held weapon already added); tech / civ still add via separate modifiers. */
    private com.aoe2mod.entity.goal.NordicJavelinGoal nordicJavelin;

    /** v907: called after the held weapon changes (Nordic Troops swap javelin / battleaxe). */
    public void refreshMeleeDamage() { applyBalanceMelee(); }

    private void applyBalanceMelee() {
        var bal = com.aoe2mod.unit.Balance.of(getUnit().id);
        var attr = getAttribute(Attributes.ATTACK_DAMAGE);
        if (bal == null || bal.range() > 0 || getUnit().isSiege() || attr == null) return;
        double weapon = 0.0D;
        ItemStack w = getMainHandItem();
        for (AttributeModifier m : w.getAttributeModifiers(EquipmentSlot.MAINHAND).get(Attributes.ATTACK_DAMAGE)) weapon += m.getAmount();
        attr.setBaseValue(bal.dmg() - weapon);
    }

    private void equip(EquipmentSlot slot, String itemName) {
        // a "namespace:" name (e.g. minecraft:iron_sword) is a vanilla item; without it, a mod item
        ResourceLocation id = itemName.indexOf(':') >= 0 ? new ResourceLocation(itemName) : new ResourceLocation(Aoe2Mod.MODID, itemName);
        Item item = ForgeRegistries.ITEMS.getValue(id);
        if (item != null && item != net.minecraft.world.item.Items.AIR) setItemSlot(slot, new ItemStack(item));
    }

    // ------------------------------------------------------------ other
    /** Sit on the saddle like a player (default 0 makes soldiers float above the horse). */
    @Override public double getMyRidingOffset() { return -0.45D; }
    @Override public boolean removeWhenFarAway(double distance) { return false; }
    // v587: vanilla mob voices by unit type (UnitVoices); siege engines still sound wooden
    @Override protected SoundEvent getHurtSound(DamageSource source) { return getUnit().isSiege() || isShip() ? SoundEvents.WOOD_HIT : com.aoe2mod.unit.UnitVoices.of(getUnit().id, getCivId()).hurt(); }
    @Override protected SoundEvent getDeathSound() { return getUnit().isSiege() || isShip() ? SoundEvents.WOOD_BREAK : com.aoe2mod.unit.UnitVoices.of(getUnit().id, getCivId()).death(); }
    @Override protected SoundEvent getAmbientSound() { return getUnit().isSiege() || isShip() || getTarget() != null ? null : com.aoe2mod.unit.UnitVoices.of(getUnit().id, getCivId()).ambient(); }
    @Override public int getAmbientSoundInterval() { return 320; }
    @Override protected float getSoundVolume() { return 0.6F; }
    @Override protected float getStandingEyeHeight(net.minecraft.world.entity.Pose pose,
                                                   net.minecraft.world.entity.EntityDimensions dim) { return getUnit().isSiege() || isShip() ? dim.height * 0.8F : isSizedSlime() ? dim.height * 0.625F : 1.74F; }
}
