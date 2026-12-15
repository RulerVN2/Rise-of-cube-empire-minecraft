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
 * Lính của người chơi (kiểu mod Recruits). Không cần thuê bằng Emerald: khi bị triệu hồi bằng bất kỳ
 * cách nào (trứng, thẻ, /summon, dispenser...) lính tự thuộc về người chơi gần nhất.
 * Khác Recruits: không hồi máu bằng thức ăn (sau này dùng Monk) và đơn vị bắn xa không tốn đạn.
 */
public class AoeUnitEntity extends PathfinderMob implements GarrisonAgent {
    private static final EntityDataAccessor<Optional<UUID>> DATA_OWNER =
            SynchedEntityData.defineId(AoeUnitEntity.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Boolean> DATA_PLANTED =
            SynchedEntityData.defineId(AoeUnitEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_COMMAND =
            SynchedEntityData.defineId(AoeUnitEntity.class, EntityDataSerializers.INT);

    /** Trebuchet: 0 = đã gấp (đi được, không bắn được) ... PACK_TICKS = đã dựng (bắn được, không đi được). */
    private static final EntityDataAccessor<Integer> DATA_PACK =
            SynchedEntityData.defineId(AoeUnitEntity.class, EntityDataSerializers.INT);
    /** Creeper (The Horde): số tick ngòi đã cháy (0 = chưa châm), đồng bộ để client vẽ phồng lên. */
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

    /** registerGoals() chạy trong constructor của Mob (trước khi gán field), nên getUnit() tự suy ra từ EntityType. */
    private UnitType unit;
    /** Cờ trong NBT riêng của ngựa do kỵ binh cưỡi (không rớt đồ khi chết). */
    public static final String MOUNT_TAG = "aoe2_mount";
    private boolean mountDone;
    /** Người đang ngồi trong xe ram (Garrison): bộ binh / dân làng làm xe nhanh và mạnh hơn. */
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

    /** Đặt nền văn minh và đồng bộ xuống client (để vẽ đúng skin theo phe). */
    private void setCiv(String c) { civId = c; if (!level().isClientSide) entityData.set(DATA_CIV, c); }
    private double civRange;
    private double civRate;
    /** Cộng thêm từ công nghệ Blacksmith của chủ (đạn, tầm bắn); đòn cận chiến và giáp đi qua attribute. */
    private double smithProj;
    private double smithRange;
    private double smithAccuracy;
    private boolean smithInit;
    /** Công trình kẻ thù (toạ độ lõi) mà vũ khí công thành đang nhắm; chỉ ở server, không lưu. */
    @Nullable private BlockPos siegeTarget;
    /** v932 (RoN Attack Ground): điểm đất bắn tới; mọi lệnh khác xoá nó (setCommand). */
    @Nullable public BlockPos groundTarget;
    private double smithMelee = Double.NaN;
    private double smithArmor = Double.NaN;

    /** v591: hồi chiêu và vũng bình của Witch (chỉ server, không lưu). */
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
        }   // v589: Slime nhảy thật như vanilla
        else if (this.unit != null && !this.unit.tags.contains("air") && !this.unit.tags.contains("ship") && (this.unit.isSiege() || this.getBbWidth() > 1.0F))
            this.setMaxUpStep(1.0F);   // v839: siege / wide units (2+ blocks) step up 1 block like a vanilla Ravager or horse; vanilla MoveControl never makes a mob wider than ~1.5 blocks jump (it compares the squared distance with the width), so they got stuck at 1-block steps
        if (this.unit != null && this.unit.tags.contains("air")) this.moveControl = new AirMoveControl(this);       // v605: không quân (Gyrodyne) bay lơ lửng
        this.noCulling = true;   // không bị cắt theo khối nhìn (camera RTS làm đơn vị nhấp nháy lúc mất lúc có)
        this.setPersistenceRequired();
    }

    /** Không quân (tag "air"): lơ lửng cao hơn tầm với của lính cận chiến, chỉ đơn vị tầm xa không phải vũ khí công thành mới đánh được. */
    /** v687: không quân (Phantom, Gyrodyne, Airship) không chịu sát thương rơi: có lúc mất lệnh bay / bị kẹt rồi rơi xuống là chết. */
    @Override
    public boolean causeFallDamage(float dist, float mult, DamageSource source) { return !isAirUnit() && super.causeFallDamage(dist, mult, source); }

    public boolean isAirUnit() { return getUnit() != null && getUnit().tags.contains("air"); }

    /** Đánh được không quân: lính tầm xa bắn đạn (cung, nỏ, súng); cận chiến và vũ khí công thành thì không. */
    public boolean canHitAir() { return getUnit() != null && getUnit().isRanged() && !getUnit().isSiege(); }

    @Override
    protected net.minecraft.world.entity.ai.navigation.PathNavigation createNavigation(Level level) {
        UnitType u = getUnit();
        return u != null && u.tags.contains("air") ? new AirNavigation(this, level) : u != null && u.tags.contains("lava_walker") ? new LavaNavigation(this, level) : new UnitNavigation(this, level);      // v734: bản vá RoN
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
                .add(Attributes.MAX_HEALTH, com.aoe2mod.unit.Balance.has(unit.id) ? com.aoe2mod.unit.Balance.of(unit.id).hp() : unit.health)      // v540: bảng cân bằng
                .add(Attributes.MOVEMENT_SPEED, com.aoe2mod.unit.Balance.has(unit.id) ? com.aoe2mod.unit.Balance.of(unit.id).speed() : unit.speed)
                .add(Attributes.ATTACK_DAMAGE, (ship || unit.tags.contains("golem")) && !unit.isRanged() ? unit.projDamage : 1.0D)       // lính: cộng thêm sát thương của vũ khí cầm tay; tàu cận chiến (v414): projDamage là sát thương mỗi đòn
                .add(com.aoe2mod.registry.ModAttributes.PIERCE_ARMOR.get(), 0.0D)
                .add(Attributes.FOLLOW_RANGE, 64.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, ship ? 1.0D : 0.1D);
    }

    /** Tàu (v414): đơn vị đi trên nước, xem ShipUnit. */
    public boolean isShip() { return getUnit().tags.contains("ship"); }

    // ------------------------------------------------------------ dữ liệu / lưu trữ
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

    // ------------------------------------------------------------ v733: Slime kiểu RoN (SlimeUnit): cỡ 1..6, máu / sát thương / hitbox theo cỡ
    private static final EntityDataAccessor<Integer> DATA_SIEGE = SynchedEntityData.defineId(AoeUnitEntity.class, EntityDataSerializers.INT);   // v910: Ravager Siege Mode (0 none, 1 burrowing, 2 sieged, 3 unburrowing)
    private static final EntityDataAccessor<Integer> DATA_SLIME = SynchedEntityData.defineId(AoeUnitEntity.class, EntityDataSerializers.INT);
    public static final int SLIME_START = 2, SLIME_MAX = 6;
    /** Máu theo cỡ của RoN (getMaxHealthForSize); mod quy theo tỉ lệ so với máu gốc của loại lính trong bảng cân bằng. */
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
        addModifier(Attributes.ATTACK_DAMAGE, SLIME_ATK, n / (double) slimeBase() - 1.0D, AttributeModifier.Operation.MULTIPLY_TOTAL);   // RoN: 2 sát thương mỗi cỡ
        if (resetHealth) setHealth(getMaxHealth());
        else if (getHealth() > getMaxHealth()) setHealth(getMaxHealth());
    }

    /** Máu tối đa của cỡ n theo tỉ lệ máu hiện tại của mod. */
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
        if (DATA_SIEGE.equals(key) && level().isClientSide()) siegeTicks = siegeState() == SIEGE_SIEGED ? SIEGE_TRANSITION_TICKS : 0;      // client: như RoN, bản server tự quản siegeTicks
    }

    @Override
    public net.minecraft.world.entity.EntityDimensions getDimensions(net.minecraft.world.entity.Pose pose) {
        if (isSizedSlime()) { float w = 0.52F * slimeSize(); return net.minecraft.world.entity.EntityDimensions.scalable(w, w); }    // như Slime vanilla
        return super.getDimensions(pose);
    }

    @Nullable private UUID consumeTarget;
    private int consumeUntil;

    /** RoN ConsumeSlime: ăn được Slime cùng chủ không lớn hơn mình, khi mình chưa tối đa cỡ hoặc còn thiếu máu. */
    public boolean canConsume(AoeUnitEntity t) {
        return t != this && isSizedSlime() && t.isSizedSlime() && t.isAlive() && t.getOwnerUUID().equals(getOwnerUUID())
                && slimeSize() >= t.slimeSize() && (slimeSize() < SLIME_MAX || getHealth() < getMaxHealth());
    }

    public void orderConsume(UUID t) {
        resetBehaviours();                                        // v950 (RoN): lệnh mới huỷ việc cũ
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

    /** RoN doHurtTarget với consumeTarget: lớn thêm nửa cỡ con bị ăn, hồi máu, con bị ăn biến mất (không tách). */
    public void consume(AoeUnitEntity t) {
        float per = getMaxHealth() / RON_SLIME_HP[slimeSize()];            // máu mod / máu RoN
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
        if (!level().isClientSide) com.aoe2mod.game.HordeMonsters.onDeath(this);      // Slime tách đôi...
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

    /** Ô người chơi do Map Builder gán (1..8, 0 = Gaia). Mod đọc khi ván kịch bản bắt đầu. */
    public int scenarioSlot;

    /** v478: số loạt lửa mở màn Fire Lancer đã phun (GameTest đọc). */
    public int openingVolleys;

    /** Nhận chủ theo ô kịch bản (chủ có thể là UUID cố định của ô không ai ngồi, nên không có Player). */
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
                stack.getOrCreateTagElement("BlockEntityTag").putInt("Base", nearestDye(rgb).getId());   // khiên vanilla: nền banner theo màu đội
        }
    }

    /** Màu nhuộm vanilla gần nhất với màu đội (để khiên vanilla mang màu đội). */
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
     * Áp công nghệ Blacksmith của chủ lên lính này: sát thương cận chiến và giáp qua attribute (đồng bộ về client),
     * sát thương đạn và tầm bắn qua trường riêng. Chỉ làm việc khi giá trị đổi; an toàn khi gọi nhiều lần.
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

    /** Chủ của lính này đã nghiên cứu công nghệ `id` chưa (chỉ phía server). */
    public boolean ownerHasTech(String id) {
        return level() instanceof net.minecraft.server.level.ServerLevel sl
                && com.aoe2mod.tech.MonkTech.has(sl.getServer(), getOwnerUUID().orElse(null), id);
    }

    /** Công nghệ Barracks / Archery Range / Stable / unique tech (MilTech): máu, tốc độ (cả ngựa đang cưỡi), giáp. */
    private void refreshMil(com.aoe2mod.tech.MilTech.Total m) {
        if (getVehicle() instanceof LivingEntity v) {                     // ngựa đang cưỡi chạy theo tốc độ công nghệ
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

    /** Fervor (tốc độ), Sanctity (máu), Block Printing (tầm) của Monk. */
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

    /** Witch: tổng vàng đã hút (gỡ lỗi / test). */

    /** Số đòn cận chiến đã trúng (gỡ lỗi / test). */
    public int meleeHits;
    private int mountedCd;

    /**
     * v544: kỵ binh cận chiến tự chém khi mục tiêu trong tầm (tính ngang từ thân ngựa), không phụ thuộc MeleeAttackGoal: khi cưỡi ngựa goal đó
     * nhiều lúc không chạy (ngựa giữ quyền di chuyển) nên kỵ binh đứng sát cung thủ hàng chục giây mà không chém. Tới tầm thì ghìm ngựa lại.
     */
    /** Ngựa đã gỡ AI riêng (yếu: tự hết khi ngựa bị dỡ khỏi bộ nhớ, lúc nạp lại goals dựng lại thì gỡ lại). */
    private static final java.util.Set<Mob> TAMED_MOUNTS = java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());

    private void mountedStrike() {
        // v546: ngựa của kỵ binh bỏ hết AI riêng (PanicGoal làm ngựa bị bắn thì chạy loạn, kỵ binh không áp sát được cung thủ); chỉ đi theo người cưỡi.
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

    /** Phần trăm giảm độ lệch đạn (Ballistics). */
    public double getSmithAccuracy() { return smithAccuracy; }

    /** Ghi đơn vị này vào dân số của chủ (idempotent). */
    private void trackPop() {
        if (level() instanceof net.minecraft.server.level.ServerLevel sl) {
            com.aoe2mod.pop.PopData.setWeight(sl.getServer(), getUUID(), com.aoe2mod.unit.UnitPop.of(getUnit().id));     // v539: chỗ ở theo loại
            getOwnerUUID().ifPresent(o -> com.aoe2mod.pop.PopData.track(sl.getServer(), o, getUUID()));
        }
    }

    /** Chết / bị xóa thật sự thì trả lại chỗ ở; chỉ bị bỏ nạp (unload) thì vẫn tính. */
    @Override
    public void remove(RemovalReason reason) {
        if (reason.shouldDestroy() && !riders.isEmpty() && level() instanceof net.minecraft.server.level.ServerLevel sl) { if (isShip()) com.aoe2mod.building.Garrison.sinkRiders(sl, this); else com.aoe2mod.building.Garrison.releaseRiders(sl, this); }   // tàu chìm: người chết theo; xe ram bị phá: người trong xe nhảy ra
        if (reason.shouldDestroy() && level() instanceof net.minecraft.server.level.ServerLevel sl) {
            getOwnerUUID().ifPresent(o -> com.aoe2mod.pop.PopData.untrack(sl.getServer(), o, getUUID()));
            net.minecraft.world.damagesource.DamageSource ds = getLastDamageSource();      // v354: chẩn đoán "đơn vị biến mất": ghi lý do gỡ, vị trí, nguồn sát thương cuối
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

    /** Nâng cấp: nhận lại chủ, lệnh, thế đứng, điểm tập kết, civ, tên và tỉ lệ máu của lính cũ. */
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

    /** Bonus nền văn minh của chủ: máu/sát thương/tốc độ/giáp qua attribute, tầm bắn và tốc độ bắn qua trường riêng. */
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
        addModifier(com.aoe2mod.registry.ModAttributes.PIERCE_ARMOR.get(), CIV_ARMOR, armor, AttributeModifier.Operation.ADDITION);   // bonus civ "+giáp" cộng cho cả hai loại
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

    /** Tổng giáp do trang bị đang mặc (bốn món giáp) cho thuộc tính ARMOR. */
    private double equipmentArmor() {
        double sum = 0.0D;
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            for (AttributeModifier mod : getItemBySlot(slot).getAttributeModifiers(slot).get(Attributes.ARMOR)) sum += mod.getAmount();
        }
        return sum;
    }

    /** Giáp gốc theo bảng AoE2 (unit/BaseArmor): giáp cận chiến = bảng (bù trừ giáp trang bị), giáp xuyên = bảng. Không có trong bảng: giữ giáp trang bị cho cả hai. */
    private void refreshBaseArmor() {
        if (getUnit().isSiege() && !isWagon() && !isShip()) return;      // tàu công thành (v417) vẫn có giáp theo BaseArmor
        double eq = equipmentArmor();
        int[] t = com.aoe2mod.unit.BaseArmor.of(getUnit().id);
        double m = t != null ? t[0] : (isWagon() ? WAGON_ARMOR : eq), p = t != null ? t[1] : (isWagon() ? WAGON_ARMOR : eq);
        var bal = com.aoe2mod.unit.Balance.of(getUnit().id);
        if (bal != null) { m = com.aoe2mod.unit.Balance.armorPoints(bal); p = m; }   // v911: điểm giáp Minecraft như RoN (loại giáp cũ đổi sang điểm)
        double cm = m - eq;
        if (cm == baseArmorM && p == baseArmorP && getAttribute(Attributes.ARMOR) != null && getAttribute(Attributes.ARMOR).getModifier(BASE_ARMOR_M) != null) return;
        baseArmorM = cm;
        baseArmorP = p;
        removeModifier(Attributes.ARMOR, BASE_ARMOR_M);
        removeModifier(com.aoe2mod.registry.ModAttributes.PIERCE_ARMOR.get(), BASE_ARMOR_P);
        if (cm != 0.0D) addModifier(Attributes.ARMOR, BASE_ARMOR_M, cm, AttributeModifier.Operation.ADDITION);
        addModifier(com.aoe2mod.registry.ModAttributes.PIERCE_ARMOR.get(), BASE_ARMOR_P, p, AttributeModifier.Operation.ADDITION);
    }

    /** Tầm bắn cộng thêm (block) và hệ số bắn nhanh hơn từ nền văn minh của chủ. */
    public double getCivRange() { return civRange + smithRange + monkRange + mil.range(); }
    public double getCivRate() { return civRate + mil.rate() + japaneseInfantryRate() + (oriflammeTicks > 0 ? ORIFLAMME_RATE : 0.0D) + (taikoTicks > 0 ? TAIKO_RATE : 0.0D); }

    /** Japanese: bộ binh đánh nhanh hơn 33% từ Feudal Age (tính theo đời hiện tại của chủ, chỉ trên server). */
    private double japaneseInfantryRate() {
        if (!"japanese".equals(civId) || level().isClientSide || !getUnit().tags.contains("infantry") || getOwnerUUID().isEmpty()) return 0.0D;
        net.minecraft.server.MinecraftServer srv = level().getServer();
        return srv != null && com.aoe2mod.tech.PlayerTechData.get(srv).age(getOwnerUUID().get()) >= 1 ? 0.33D : 0.0D;
    }

    // ------------------------------------------------------------ Carnyx (Celts, v205)
    private static final int CARNYX_COOLDOWN = 300;          // 15 giây hồi
    private static final int CARNYX_BUFF_TICKS = 200;        // hiệu lực tối đa 10 giây (hết sớm nếu đã nhận đủ hai đòn)
    private static final double CARNYX_RADIUS = 10.0D;       // quân quanh người thổi nhận hiệu ứng
    private static final double CARNYX_TRIGGER = 16.0D;      // có địch trong tầm này thì thổi
    private int carnyxCooldown, carnyxTicks, carnyxHits;

    public boolean hasCarnyx() { return carnyxHits > 0 && carnyxTicks > 0; }

    /** Hệ số sát thương cho đòn của kẻ địch kế tiếp (đòn đầu x0,70; đòn hai x0,90) và dùng một lượt. */
    public float takeCarnyxCut() {
        if (!hasCarnyx()) return 1.0F;
        float k = carnyxHits >= 2 ? 0.70F : 0.90F;
        carnyxHits--;
        if (carnyxHits <= 0) carnyxTicks = 0;
        return k;
    }

    /** Người thổi kèn: có địch gần thì thổi; mọi lính cùng chủ trong bán kính 10 block nhận hiệu ứng; rồi hồi 15 giây. */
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
        if (core != null || ramId >= 0) resetBehaviours();      // v950 (RoN): lệnh vào đồn trú huỷ việc cũ (đi, lên xe, cưỡi...)
        this.garrisonCore = core;
        this.garrisonRam = ramId;
        this.garrisonUntil = untilTick;
        if (core != null || ramId >= 0) { setRally(null); setTarget(null); setSiegeTarget(null); }
        else getNavigation().stop();
    }

    /** Kỵ binh ra khỏi công trình thì được cấp ngựa mới. */
    public void resetMount() { this.mountDone = false; }

    /** Số bộ binh / dân làng trong xe ram. */
    public int ramBoosters() {
        if (isShip()) return 0;                                           // tàu vận tải: người trên tàu không làm tàu nhanh / mạnh hơn
        int n = 0;
        for (CompoundTag t : riders.list()) if (com.aoe2mod.building.Garrison.boostsRam(t)) n++;
        return n;
    }

    /** +10 sát thương công trình mỗi bộ binh / dân làng trong xe ram. */
    public float ramBonusDamage() { return 10.0F * ramBoosters(); }

    /** Người lên / xuống xe ram: cập nhật tốc độ (+0,05 ô/giây mỗi người, tính theo tốc độ nền của xe). */
    public void onRidersChanged() {
        int n = ramBoosters();
        if (n == boostCount) return;
        boostCount = n;
        AttributeInstance sp = getAttribute(Attributes.MOVEMENT_SPEED);
        if (sp == null) return;
        sp.removeModifier(com.aoe2mod.building.Garrison.RAM_BOOST);
        if (n > 0) {
            // AoE2: một bước +0,05 trên tốc độ nền 0,5 (Battering Ram) => +10% mỗi bộ binh
            sp.addPermanentModifier(new AttributeModifier(com.aoe2mod.building.Garrison.RAM_BOOST, "aoe2_ram_boost", 0.10D * n, AttributeModifier.Operation.MULTIPLY_BASE));
        }
    }

    // ------------------------------------------------------------ Wagon Laager (Goths, v205)
    private static final int WAGON_SEATS = 4;
    private static final double WAGON_ARMOR = 6.0D;
    private java.util.UUID boardTarget;
    private int boardUntil;

    private boolean isWagon() { return getUnit().tags.contains("siege_wagon"); }

    /** Đã cắm chân xuống đất (lệnh Hold, VĨNH VIỄN): xe đứng yên, chặn đường, nhận cung thủ lên sàn. */
    public boolean isPlanted() { return isWagon() && this.entityData.get(DATA_PLANTED); }

    public boolean canPlant() { return isWagon() && !this.entityData.get(DATA_PLANTED); }

    /** Cắm xe xuống đất: không bao giờ gỡ lại được. */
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

    /** Lệnh lên xe: đi tới xe rồi lên khi đủ gần (tối đa 30 giây). */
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
    /** Người cưỡi Pillager của một Ravager đang ở Siege Mode: tầm bắn gấp đôi, tầm tối thiểu, bắn vòng cung, tên nổ lớn hơn. */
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
        int start = s == SIEGE_BURROWING ? SIEGE_TRANSITION_TICKS - siegeTicks : 0;      // huỷ giữa chừng: trồi lên từ độ sâu hiện tại
        setSiegeState(SIEGE_UNBURROWING);
        siegeTicks = Math.max(0, Math.min(SIEGE_TRANSITION_TICKS, start));
        siegeFx();
        return true;
    }

    public boolean toggleSiege() { return siegeState() == SIEGE_NONE ? startSiege() : stopSiege(); }

    /** 0 = trồi hẳn, 1 = chìm hẳn (làm mượt). Dùng cho renderer và độ cao người cưỡi. */
    public float siegeProgress(float partialTick) {
        float t = Math.min(1.0F, (siegeTicks + partialTick) / SIEGE_TRANSITION_TICKS);
        float p = switch (siegeState()) { case SIEGE_BURROWING -> t; case SIEGE_SIEGED -> 1.0F; case SIEGE_UNBURROWING -> 1.0F - t; default -> 0.0F; };
        return p * p * (3.0F - 2.0F * p);
    }

    public float siegeSink(float partialTick) { return siegeState() == SIEGE_NONE ? 0.0F : siegeProgress(partialTick) * SIEGE_SINK_DEPTH; }

    public boolean siegeTransitioning() { return siegeState() == SIEGE_BURROWING || siegeState() == SIEGE_UNBURROWING; }

    /** Mục tiêu nằm trong cung phía trước (±60° quanh hướng lúc đào xuống) mới đánh được. */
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
        if (!level().isClientSide()) {                                       // khoá hướng nhìn (chỉ server; client nhận qua đồng bộ xoay của vanilla)
            setYRot(siegeYaw); yRotO = siegeYaw; yBodyRot = siegeYaw; yBodyRotO = siegeYaw; yHeadRot = siegeYaw; yHeadRotO = siegeYaw;
        }
        getNavigation().stop();
        var dm = getDeltaMovement();
        setDeltaMovement(0.0D, Math.min(dm.y, 0.0D), 0.0D);
        if (state != SIEGE_SIEGED && siegeTicks % 4 == 0) siegeFx();
        if (level().isClientSide()) return;
        if (state != SIEGE_UNBURROWING && !hasPillagerRider()) { stopSiege(); return; }      // Pillager xuống / chết: trồi lên
        LivingEntity t = getTarget();
        if (t != null && !isInFront(t)) setTarget(null);                    // chỉ đánh phía trước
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

    // ------------------------------------------------------------ v732: cưỡi kiểu RoN (MountGoal / Eject)
    /** Cặp cưỡi như RoN: Skeleton / Stray cưỡi Spider (cả Cave Spider ~ Poison Spider), Headhunter cưỡi Hoglin. */
    public static boolean mountPair(String rider, String mount) {
        return (("skeleton_archer".equals(rider) || "stray".equals(rider)) && ("spider".equals(mount) || "cave_spider".equals(mount)))
                || ("piglin_headhunter".equals(rider) && "hoglin".equals(mount))
                || (("pillager".equals(rider) || "evoker".equals(rider)) && isRavager(mount));          // v740 (RoN MountGoal): Pillager / Evoker cưỡi Ravager
    }

    public static boolean isRavager(String id) { return "ravager".equals(id); }       // v909: RoN Ravager (đơn vị riêng); Battering Ram không còn là thú cưỡi

    /** Nghiên cứu phải có để cưỡi loại thú này. */
    public static String mountTech(String mount) { return isRavager(mount) ? "ravager_cavalry" : mount.contains("spider") ? "spider_jockeys" : "hoglin_cavalry"; }       // v909: RoN: Ravager Cavalry (Keep) mở nút Mount Ravager

    public boolean isMountFor(AoeUnitEntity rider) { return rider != null && rider != this && mountPair(rider.getUnit().id, getUnit().id); }

    /** Độ cao chỗ ngồi kiểu vanilla: ridingOffset của thú + myRidingOffset của người cưỡi. */
    public double seatHeight() {
        return switch (getUnit().id) {
            case "spider" -> 0.45D - 0.6D + 0.40D;          // Spider cao 0,9 x 0,5; Skeleton -0,6 (RoN dùng đúng công thức vanilla này, nhưng ở mod này Skeleton vẫn lút vào lưng Spider nên v800 nâng thêm 0,40)
            case "cave_spider" -> 0.25D - 0.6D + 0.28D;
            case "hoglin" -> 1.25D - 0.45D;         // Hoglin cao 1,4 - 0,15; Piglin -0,45
            case "ravager" -> 2.1D - 0.6D;   // Ravager vanilla: ridingOffset 2,1; Illager -0,6
            default -> getBbHeight() * 0.75D;
        };
    }

    private java.util.UUID mountTarget;
    private int mountUntil;

    /** Lệnh cưỡi: đi tới con thú rồi leo lên khi trong 2 block (RoN MountGoal.RANGE), tối đa 30 giây. */
    public void orderMount(java.util.UUID mount) {
        resetBehaviours();
        mountTarget = mount;
        mountUntil = this.tickCount + 600;
        setTarget(null);
        setRally(null);
        setCommand(UnitCommand.HOLD);
    }

    public boolean isMounting() { return mountTarget != null; }

    /** RoN MountGoal.SEARCH_RANGE: khoảng tìm thú cưỡi của nút Mount (30 block). */
    public static final double MOUNT_SEARCH_RANGE = 30.0D;

    /**
     * RoN MountGoal.autofind: tìm thú cưỡi cùng chủ, còn trống, đúng cặp, gần nhất trong {@code range} block rồi ra lệnh cưỡi.
     * {@code needTech}: đòi chủ đã nghiên cứu món mở khoá (AI); nút Mount của người chơi đã bị khoá bởi nghiên cứu nên không cần.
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

    /** v732: máy (AI) tự cưỡi như RoN MountGoal.autofind: thú cùng chủ, còn trống, trong 16 block, đã có nghiên cứu. */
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
        if (!isWagon()) return p instanceof AoeUnitEntity a && isMountFor(a) && getPassengers().isEmpty();      // v732: chỉ cặp cưỡi kiểu RoN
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

    @Override public boolean shouldRiderSit() { return !isWagon(); }                       // cung thủ đứng trên sàn xe, không ngồi
    @Override public boolean canBeCollidedWith() { return isPlanted() && isAlive(); }     // xe cắm chân chặn đường như tường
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
    /** Aura của Scara: kỵ binh dòng Knight (Knight, Cavalier, Paladin) cùng chủ trong bán kính 6 block được +1 sát thương cận chiến (không cộng dồn giữa nhiều Scara). */
    private static final UUID SCARA_ATK = UUID.fromString("b2f0a3d1-0c6e-4c1a-9a51-3e5b7f0c0033");
    private static final double SCARA_RADIUS = 6.0D;
    private int scaraTicks;

    private boolean scaraTarget() {
        String id = getUnit().id;
        return id.equals("knight") || id.equals("cavalier") || id.equals("paladin");
    }

    /** Mỗi 0,5 giây gia hạn buff 1,5 giây cho Knight-line quanh Scara (cộng +1 ATTACK_DAMAGE khi bắt đầu, trừ khi hết). */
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
    /** Aura của Oriflamme Bearer: +12% tốc độ đánh, +1 giáp cung (sát thương đạn nhân hệ số dưới đây). */
    public static final double ORIFLAMME_RATE = 0.12D;
    public static final float ORIFLAMME_PIERCE_MULT = 0.94F;
    private static final double ORIFLAMME_RADIUS = 8.0D;
    private int oriflammeTicks;

    public boolean hasOriflamme() { return oriflammeTicks > 0; }

    /** Foot Soldier (bộ binh, kể cả giáo / thương) và Light Horsemen (Scout, Light Cavalry, Hussar) của Franks. */
    private boolean oriflammeTarget() {
        var tg = getUnit().tags;
        return "franks".equals(civId) && (tg.contains("infantry") || tg.contains("pike") || tg.contains("light_cavalry"));
    }

    /** Người cầm cờ: mỗi 0,5 giây gia hạn aura 1,5 giây cho lính Franks cùng chủ trong bán kính 8 block. */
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

    /** Taiko Drummer (Japanese): tiếng trống chiến, bộ binh cùng chủ trong 8 block đánh nhanh hơn 12% (không cộng dồn giữa nhiều tay trống). */
    public static final double TAIKO_RATE = 0.12D;
    private static final double TAIKO_RADIUS = 8.0D;
    private int taikoTicks;

    public boolean hasTaikoBeat() { return taikoTicks > 0; }

    /** Bán kính ảnh hưởng của đơn vị hỗ trợ (block), 0 nếu không phải; client dùng để vẽ vòng tầm ảnh hưởng (SupportAuraRenderer). */
    public double auraRadius() {
        return switch (getUnit().id) {
            case "taiko_drummer" -> TAIKO_RADIUS;
            case "oriflamme_bearer" -> ORIFLAMME_RADIUS;
            case "scara" -> SCARA_RADIUS;
            case "carnyx_player" -> CARNYX_RADIUS;
            case "smoke_bomber" -> 18.0D;            // tầm ném bom khói (SmokeThrowGoal.RANGE)
            default -> 0.0D;
        };
    }

    private boolean taikoTarget() {
        var tg = getUnit().tags;
        return tg.contains("infantry") || tg.contains("pike");
    }

    /** Mỗi 0,5 giây gia hạn buff 1,5 giây cho bộ binh quanh đó; cứ 1 giây đánh một nhịp trống (âm thanh, nốt nhạc, vung dùi) nếu có lính nghe. */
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

    /** Id nền văn minh của chủ ("" nếu không có). */
    public String getCivId() { return level().isClientSide ? entityData.get(DATA_CIV) : civId; }

    private int highlanderHits;
    private int highlanderDelay;
    private float highlanderDamage;
    @Nullable private LivingEntity highlanderTarget;

    /** Highlander (Celts): nhát chém thứ hai của đòn đánh thứ 3, gây 50% sát thương cơ bản. */
    private void tickHighlander() {
        if (highlanderDelay <= 0 || --highlanderDelay > 0) return;
        LivingEntity t = highlanderTarget;
        highlanderTarget = null;
        if (t == null || !t.isAlive() || distanceToSqr(t) > 16.0D || !(level() instanceof net.minecraft.server.level.ServerLevel sl)) return;
        swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        t.invulnerableTime = 0;                              // bỏ khung bất tử của nhát đầu để nhát hai ăn sát thương
        t.hurt(damageSources().mobAttack(this), highlanderDamage);
        sl.sendParticles(net.minecraft.core.particles.ParticleTypes.CRIT, t.getX(), t.getY() + t.getBbHeight() * 0.6D, t.getZ(), 8, 0.25D, 0.25D, 0.25D, 0.15D);
        playSound(net.minecraft.sounds.SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 0.9F);
    }

    /** Logistica (Byzantines): Cataphract gây 25% sát thương lan cho kẻ địch sát cạnh mục tiêu. */
    /** v904: choáng (War Bear): tới tick này không đánh / bắn được (kèm làm chậm cực mạnh để đứng yên). */
    public long stunUntil;

    public boolean isStunned() { return level().getGameTime() < stunUntil; }

    public void stun(int ticks) {
        stunUntil = Math.max(stunUntil, level().getGameTime() + ticks);
        resetBehaviours();                                                // v952 (RoN: STUN / FREEZE -> fullResetBehaviours): choáng thì mất hết lệnh đang làm
        setRally(null);
        addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, ticks, 9, false, true));
    }

    @Override
    public boolean doHurtTarget(net.minecraft.world.entity.Entity target) {
        if (isSiegeLocked() && target instanceof LivingEntity sle && !isInFront(sle)) return false;      // v910: Siege Mode: chỉ đánh phía trước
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
            maimed.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, com.aoe2mod.tech.MilTech.MAIMING_TICKS, 0));   // Maiming (Nomad): làm chậm
        if (hit && target instanceof LivingEntity ronT) com.aoe2mod.event.RonTechEvents.onMeleeHit(this, ronT);      // v810: Cleaving Flails, Cube Magma
        if (hit && getUnit().id.equals("highlander") && target instanceof LivingEntity victim && ++highlanderHits % 3 == 0) {
            highlanderTarget = victim;                       // đòn thứ 3: vung thêm nhát nữa sau 6 tick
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
    /** v685: nhóm đang đi chung (null = đi riêng). */
    @Nullable public GroupPace pace;

    @Nullable public net.minecraft.core.BlockPos getRally() { return rally; }

    public void setRally(@Nullable net.minecraft.core.BlockPos pos) {
        this.rally = pos;
        if (pos != null && isEngineer()) { buildSite = null; buildingNow = false; chargeTarget = null; }     // lệnh đi thì bỏ việc đang làm
    }

    // ---- War Engineer (Chinese): xây tường, đặt thuốc nổ, sửa vũ khí công thành (xem EngineerGoal)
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

    /** Thế trận PASSIVE: không bao giờ nhận mục tiêu. */
    @Override
    public void setTarget(@Nullable LivingEntity target) {
        if (target != null && getStance() == com.aoe2mod.unit.UnitStance.PASSIVE) target = null;
        if (target instanceof AoeUnitEntity air && air.isAirUnit() && !canHitAir()) target = null;      // v605: cận chiến / công thành không nhắm được không quân
        // v952 (RoN AttackerUnit.tick): lệnh đánh công trình do người chơi ra là "forced": bị đánh trả cũng không bỏ công trình quay ra đánh lính (lệnh đánh lính mới thì xoá siegeTarget trước)
        if (target != null && siegeTarget != null && !getUnit().isSiege() && getCommand() == UnitCommand.WANDER) return;
        // như AoE2: đang thi hành lệnh đi (MOVE) thì không tự quay ra đánh (trước đây lính khựng lại giữa đường vì tự nhận mục tiêu)
        if (target != null && getCommand() == UnitCommand.MOVE && getRally() != null && !attackMove) return;      // v863: attack-move (RoN Attack on the ground) still fights
        super.setTarget(target);
    }

    /** Các lính cùng loại, cùng chủ trong bán kính `radius` quanh lính này (gồm chính nó). */
    public java.util.List<AoeUnitEntity> sameTypeNearby(double radius) {
        java.util.Optional<UUID> owner = getOwnerUUID();
        return this.level().getEntitiesOfClass(AoeUnitEntity.class, getBoundingBox().inflate(radius),
                u -> u.isAlive() && u.getUnit() == getUnit() && u.getOwnerUUID().equals(owner)
                        && u.distanceToSqr(this) <= radius * radius);
    }

    @Nullable public BlockPos getSiegeTarget() { return siegeTarget; }

    public void setSiegeTarget(@Nullable BlockPos pos) { this.siegeTarget = pos; }

    public UnitCommand getCommand() { return UnitCommand.byOrdinal(this.entityData.get(DATA_COMMAND)); }

    /** Lệnh "đi tới": bỏ mục tiêu đang đánh rồi mới đặt điểm đến (trước đây lính đang giao chiến nhận lệnh đi nhưng vẫn đứng đánh tới khi mục tiêu chết). */
    /** v863: RoN attack-move: the MOVE order keeps engaging enemies met on the way (cleared by any other order). */
    public boolean attackMove;

    /**
     * v949 (RoN Unit.resetBehaviours): mọi lệnh mới huỷ hết việc đang làm trước khi nhận việc mới. Trước đây lệnh đi chỉ xoá mục tiêu và đích, còn lệnh
     * vào đồn trú (kéo dài 60 giây, mục tiêu ưu tiên 0), lên xe, cưỡi, ăn Slime, đặt thuốc nổ, đánh công trình, bắn đất vẫn còn sống ngầm
     * và chiếm quyền điều khiển nên lính nghe một lệnh rồi đứng yên không nghe lệnh tiếp.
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
        if (command == UnitCommand.MOVE && (siegeState() == SIEGE_SIEGED || siegeState() == SIEGE_BURROWING)) stopSiege();      // v910: lệnh đi: trồi lên trước                                          // Wagon Laager đã cắm xuống thì mãi đứng yên (HOLD)
        this.entityData.set(DATA_COMMAND, command.ordinal());
        if (command != UnitCommand.MOVE) attackMove = false;
        this.groundTarget = null;
        if (command != UnitCommand.WANDER) this.siegeTarget = null;       // lệnh khác (đi, giữ, theo) huỷ lệnh đánh công trình
    }

    // ------------------------------------------------------------ AI
    @Override
    protected void registerGoals() {
        final boolean ship = isShip();                                    // v414: tàu không nổi kiểu sinh vật, không mở cửa, không vào đồn trú, không đi theo chủ / đi lang thang
        if (!ship) {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        if (!isAirUnit() && (!getUnit().isSiege() || com.aoe2mod.building.Garrison.ramCapacity(getUnit().id) == 0)) this.goalSelector.addGoal(0, new com.aoe2mod.entity.goal.GarrisonGoal(this));
        if (getNavigation() instanceof net.minecraft.world.entity.ai.navigation.GroundPathNavigation g) g.setCanOpenDoors(true);
        avoidWater(this);
        if (isLavaWalker()) allowLava(this);            // v771: Strider
        if (!isAirUnit()) this.goalSelector.addGoal(1, new net.minecraft.world.entity.ai.goal.OpenDoorGoal(this, true));
        }
        if (getUnit().tags.contains("monk")) {
            // Monk không chiến đấu: cải đạo kẻ địch, chữa đồng đội, tránh quái vật
            this.goalSelector.addGoal(1, new com.aoe2mod.entity.goal.MonkConvertGoal(this));
            this.goalSelector.addGoal(1, new net.minecraft.world.entity.ai.goal.AvoidEntityGoal<>(this,
                    net.minecraft.world.entity.monster.Monster.class, 8.0F, 1.0D, 1.25D));
            this.goalSelector.addGoal(2, new com.aoe2mod.entity.goal.MonkHealGoal(this));
        } else if (getUnit().tags.contains("engineer")) {
            // War Engineer: không đánh, tránh quái vật; xây tường, đặt thuốc nổ, sửa vũ khí công thành
            this.goalSelector.addGoal(1, new com.aoe2mod.entity.goal.EngineerGoal(this));
            this.goalSelector.addGoal(1, new net.minecraft.world.entity.ai.goal.AvoidEntityGoal<>(this,
                    net.minecraft.world.entity.monster.Monster.class, 8.0F, 1.0D, 1.25D));
        } else if (getUnit().tags.contains("siege_wagon") || getUnit().tags.contains("ship_transport")) {
            // Wagon Laager: không đánh gì, chỉ là xe vây / bệ bắn cho foot archer
        } else if (getUnit().tags.contains("witch")) {
            // v614: Witch như RoN: không có đòn đánh thường, chỉ ném bình (game/WitchPotions); tránh quái vật
            this.goalSelector.addGoal(1, new net.minecraft.world.entity.ai.goal.AvoidEntityGoal<>(this,
                    net.minecraft.world.entity.monster.Monster.class, 8.0F, 1.0D, 1.25D));
        } else if (getUnit().id.equals("oriflamme_bearer") || getUnit().id.equals("carnyx_player") || getUnit().id.equals("taiko_drummer")) {
            // Oriflamme Bearer / Carnyx Player: không đánh, chỉ hỗ trợ; tránh quái vật
            this.goalSelector.addGoal(1, new net.minecraft.world.entity.ai.goal.AvoidEntityGoal<>(this,
                    net.minecraft.world.entity.monster.Monster.class, 8.0F, 1.0D, 1.25D));
        } else if (getUnit().id.equals("smoke_bomber")) {
            // Smoke Bomber: không đánh, chỉ ném bom khói làm địch gây ít sát thương hơn
            this.goalSelector.addGoal(1, new com.aoe2mod.entity.goal.SmokeThrowGoal(this));
        } else if (getUnit().tags.contains("bomber")) {
            this.goalSelector.addGoal(1, new com.aoe2mod.entity.goal.AirshipBombGoal(this));      // v613: airship thả TNT + Pillager tự vệ
        } else if (getUnit().isSiege()) {
            // vũ khí công thành tự vận hành: tự nhắm địch (lính, công trình) trong tầm, tự tiến lên / lùi lại và bắn
            this.goalSelector.addGoal(1, new com.aoe2mod.entity.goal.SiegeAttackGoal(this));
        } else if (getUnit().isRanged()) {
            this.goalSelector.addGoal(1, new UnitRangedAttackGoal(this));
            this.goalSelector.addGoal(1, new com.aoe2mod.entity.goal.UnitBuildingAttackGoal(this));      // lính tầm xa cũng bắn công trình khi được lệnh
        } else {
            this.goalSelector.addGoal(1, new com.aoe2mod.entity.goal.AoeMeleeGoal(this, 1.15D, true));
            this.goalSelector.addGoal(1, new com.aoe2mod.entity.goal.UnitBuildingAttackGoal(this));      // đánh công trình khi được lệnh (v127)
        }
        this.goalSelector.addGoal(2, new com.aoe2mod.entity.goal.UnitMoveGoal(this, 1.1D));
        if (!ship) {
        this.goalSelector.addGoal(2, new FollowOwnerUnitGoal(this, 1.1D, 5.0F, 2.5F));
        this.goalSelector.addGoal(3, new UnitWanderGoal(this, 0.8D));
        this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));
        }

        if (getUnit().tags.contains("monk")) {
            // Monk chỉ nhắm lính / dân của kẻ thù ngoại giao (để cải đạo); lệnh tấn công của người chơi cũng đặt mục tiêu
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
        if (getUnit().id.equals("oriflamme_bearer") || getUnit().id.equals("carnyx_player") || getUnit().id.equals("taiko_drummer") || getUnit().tags.contains("siege_wagon") || getUnit().tags.contains("engineer") || getUnit().tags.contains("ship_fishing")) return;   // không chọn mục tiêu
        if (getUnit().tags.contains("siege_ram")) return;                    // Battering Ram chỉ đánh công trình (SiegeAttackGoal tự tìm)
        this.targetSelector.addGoal(1, new DefendOwnerGoal(this, true));    // ai đánh chủ
        this.targetSelector.addGoal(2, new DefendOwnerGoal(this, false));   // mục tiêu của chủ
        this.targetSelector.addGoal(3, new HurtByTargetGoal(this));
        // mustSee = false: lính RTS tự nhận địch cả khi bị công trình / cây che (vanilla bỏ mục tiêu nếu không thấy 3 giây), rồi vòng qua để tới đánh
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Mob.class, 10, false, false,
                target -> target instanceof Enemy && !(target instanceof AoeUnitEntity)) {   // v473: Dummy Target cũng là mục tiêu tự động (thế AGGRESSIVE) để thử lính cận chiến
            @Override
            public boolean canUse() {                                       // chỉ chủ động tìm địch khi ở thế AGGRESSIVE
                return getStance() == com.aoe2mod.unit.UnitStance.AGGRESSIVE && super.canUse();
            }
        });
        // kẻ thù ngoại giao (người chơi đã đặt Enemy): lính / dân / chính người chơi đó
        this.targetSelector.addGoal(5, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, false, false,
                target -> com.aoe2mod.diplomacy.DiplomacyData.enemyOf(this, getOwnerUUID().orElse(null), target)) {
            @Override
            public boolean canUse() {
                return getStance() == com.aoe2mod.unit.UnitStance.AGGRESSIVE && super.canUse();
            }
        });
    }

    /** Camera RTS: bị công trình / cây che thì hiện viền màu đội (chỉ phía client, xem ClientOcclusion). */
    @Override
    public boolean isCurrentlyGlowing() {
        if (level().isClientSide && net.minecraftforge.fml.loading.FMLEnvironment.dist.isClient()
                && com.aoe2mod.client.ClientOcclusion.hidden(this)) return true;
        return super.isCurrentlyGlowing();
    }

    /** v796: Wizard giải hiệu ứng xấu (độc, chậm, héo, cháy...) cho bản thân và lính mình / đồng minh trong 7 block, mỗi 2 giây. */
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

    /** Kỵ binh: thân người quay cùng hướng con ngựa (nếu không sẽ ngồi lệch ngang). */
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
        if (!level().isClientSide && this.tickCount % 20 == 7 && getUnit().id.endsWith("berserk") && getHealth() < getMaxHealth()) heal(0.37F);      // Berserk: tự hồi 40 máu/phút theo AoE2 (thang mod ~0,37/giây)
        if (getVehicle() instanceof LivingEntity v) {
            this.yBodyRot = v.yBodyRot;
            this.yBodyRotO = v.yBodyRotO;
            var st = getUnit().style;
            boolean archer = isAggressive() && (st == com.aoe2mod.unit.UnitType.Style.BOW || st == com.aoe2mod.unit.UnitType.Style.LONGBOW || st == com.aoe2mod.unit.UnitType.Style.CROSSBOW);
            if (archer) {
                // cung thủ trên ngựa: xoay người (tới 110 độ so với ngựa) về phía mục tiêu để hai tay giương cung thẳng hướng bắn, thay vì tay bị bẻ ngang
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

    /** Trebuchet: tiến độ dựng 0..1 (0 = gấp, 1 = đã dựng xong). Client dùng để làm hoạt hình. */
    public float getUnpackFraction() { return this.entityData.get(DATA_PACK) / (float) PACK_TICKS; }

    public boolean isUnpacked() { return this.entityData.get(DATA_PACK) >= PACK_TICKS; }

    /** SiegeAttackGoal gọi mỗi tick khi muốn bắn: Trebuchet đứng yên và dựng lên (trong customServerAiStep). */
    public void requestUnpack() { this.wantUnpack = true; }

    private void tickPack() {
        boolean want = wantUnpack;
        wantUnpack = false;
        int p = this.entityData.get(DATA_PACK);
        int step = ownerHasTech("kataparuto") ? 4 : 1;                       // Kataparuto (Japanese): Trebuchet tháo / lắp nhanh gấp 4
        int np = want ? Math.min(PACK_TICKS, p + step) : Math.max(0, p - step);
        if (np != p) {
            this.entityData.set(DATA_PACK, np);
            if (p == 0 || p == PACK_TICKS || np == 0 || np == PACK_TICKS) {
                this.playSound(np > p ? net.minecraft.sounds.SoundEvents.WOOD_PLACE : net.minecraft.sounds.SoundEvents.SCAFFOLDING_PLACE, 1.2F, np > p ? 0.6F : 0.8F);
                if (this.level() instanceof net.minecraft.server.level.ServerLevel sl && (np == PACK_TICKS || np == 0))
                    sl.sendParticles(net.minecraft.core.particles.ParticleTypes.CLOUD, getX(), getY() + 0.2D, getZ(), 10, 1.0D, 0.1D, 1.0D, 0.02D);
            }
        }
        if (want || np > 0) this.getNavigation().stop();                  // đang dựng / đã dựng / đang gấp: không đi được
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (getUnit() == com.aoe2mod.unit.UnitType.NORDIC_TROOPS) {      // v907: javelin every 20 s, then the battleaxe (driven here, not as a goal)
            if (nordicJavelin == null) nordicJavelin = new com.aoe2mod.entity.goal.NordicJavelinGoal(this);
            nordicJavelin.tick();
        }
        if (this.tickCount % 20 == 5 && (boostCount < 0 || !riders.isEmpty() || boostCount > 0)) onRidersChanged();      // áp lại tốc độ sau khi nạp
        final boolean ship = isShip();
        if (!ship) {
        LeafGuard.check(this);                                          // không đứng trên lá cây
        WaterGuard.check(this);                                         // không bước xuống nước, vòng qua
        }
        if (getUnit().tags.contains("siege_trebuchet")) tickPack();
        if (getUnit().tags.contains("witch")) {                                          // v591: Witch tự ném bình như Reign of Nether
            if (witchState == null) witchState = new com.aoe2mod.game.WitchPotions.State();
            com.aoe2mod.game.WitchPotions.tick(this, witchState);
        }
        if (getUnit().tags.contains("monster")) com.aoe2mod.game.HordeMonsters.tick(this);  // The Horde: Creeper châm ngòi...
        mountedStrike();
        // HOLD: đứng yên, vẫn đánh/bắn khi kẻ địch trong tầm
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
        if (isWagon() && !isPlanted() && !getPassengers().isEmpty()) ejectPassengers();     // rời Hold: mọi người xuống xe
        if (boardTarget != null) tickBoard();
        if (consumeTarget != null) tickConsume();
        if (!level().isClientSide && isSizedSlime() && this.entityData.get(DATA_SLIME) == 0) setSlimeSize(slimeBase(), true);    // v733: cỡ khởi đầu RoN (2), Slime nhỏ cỡ 1
        if (mountTarget != null) tickMount();
        else if (this.tickCount % 100 == 37 && !isPassenger() && level() instanceof net.minecraft.server.level.ServerLevel sl0) aiAutoMount(sl0);
        else if (isPassenger() && getVehicle() instanceof AoeUnitEntity w && w.isWagon() && getCommand() == UnitCommand.MOVE) stopRiding();   // lệnh đi: xuống xe
        if (getUnit().mounted && !mountDone && !this.isPassenger()) spawnMount();
    }

    /**
     * Kỵ binh có ngựa ngay khi spawn: ngựa đã thuần hoá, có yên (và giáp ngựa theo đơn vị), thuộc về chủ.
     * Khi cưỡi, getNavigation() của Mob tự trả về navigation của ngựa nên mọi goal điều khiển được ngựa.
     */
    /** v771: Strider (tag "lava_walker") đứng và đi được trên lava, miễn nhiễm lửa, như Strider vanilla / RoN. */
    public boolean isLavaWalker() { return getUnit() != null && getUnit().tags.contains("lava_walker"); }

    @Override
    public boolean canStandOnFluid(net.minecraft.world.level.material.FluidState fluid) { return isLavaWalker() && fluid.is(net.minecraft.tags.FluidTags.LAVA); }

    @Override
    public boolean fireImmune() { return isLavaWalker() || super.fireImmune(); }

    /** Cho đường đi qua lava / lửa (đảo lại phần avoidWater cho lửa). */
    public static void allowLava(net.minecraft.world.entity.Mob mob) {
        mob.setPathfindingMalus(net.minecraft.world.level.pathfinder.BlockPathTypes.LAVA, 0.0F);
        mob.setPathfindingMalus(net.minecraft.world.level.pathfinder.BlockPathTypes.DANGER_FIRE, 0.0F);
        mob.setPathfindingMalus(net.minecraft.world.level.pathfinder.BlockPathTypes.DAMAGE_FIRE, 0.0F);
    }

    /** Như Strider.tick() vanilla: đang ở trong lava thì nổi lên mặt (đứng trên mặt lava), chìm sâu thì được đẩy lên. */
    private void tickLavaWalk() {
        if (!isInLava()) return;
        net.minecraft.world.phys.shapes.CollisionContext ctx = net.minecraft.world.phys.shapes.CollisionContext.of(this);
        if (ctx.isAbove(net.minecraft.world.level.block.LiquidBlock.STABLE_SHAPE, blockPosition(), true) && !level().getFluidState(blockPosition().above()).is(net.minecraft.tags.FluidTags.LAVA)) this.setOnGround(true);
        else this.setDeltaMovement(this.getDeltaMovement().scale(0.5D).add(0.0D, 0.05D, 0.0D));
    }

    /** Đơn vị trên bộ không bao giờ chọn đường đi qua nước (chỉ bơi nếu bị đẩy xuống). */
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
        horse.getAttribute(Attributes.FOLLOW_RANGE).setBaseValue(64.0D);       // v483: người cưỡi dùng navigation của NGỰA (Mob.getNavigation), ngựa vanilla chỉ có tầm 16 nên kỵ binh không tìm được đường vòng
        Item armor = switch (getUnit().horseArmor) {
            case "leather" -> Items.LEATHER_HORSE_ARMOR;
            case "iron" -> Items.IRON_HORSE_ARMOR;
            case "gold" -> Items.GOLDEN_HORSE_ARMOR;
            case "diamond" -> Items.DIAMOND_HORSE_ARMOR;
            default -> null;
        };
        // Biến thể/yên/giáp ngựa có setter private nên đi qua NBT (Horse đọc lại khi load).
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

    // ------------------------------------------------------------ phe phái
    @Override
    public boolean isAlliedTo(Entity other) {
        if (super.isAlliedTo(other)) return true;
        Optional<UUID> owner = getOwnerUUID();
        if (owner.isEmpty()) return false;
        if (other.getUUID().equals(owner.get())) return true;
        if (other instanceof AoeUnitEntity u && owner.equals(u.getOwnerUUID())) return true;
        return com.aoe2mod.diplomacy.DiplomacyData.alliedTo(this, owner.get(), other);   // đồng minh ngoại giao (cả hai cùng đặt Ally)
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
        boolean siegeBlast = source.getDirectEntity() instanceof com.aoe2mod.entity.SiegeBoulder sb && sb.isFriendlyFire();       // friendly fire của máy công thành (Mangonel, Bombard, Trebuchet, Rocket Cart...; Scorpion thì không)
        if (attacker != null && isAlliedTo(attacker) && !siegeBlast) return false;   // không bị đồng đội/chủ làm đau
        if (getUnit().id.equals("magma_cube")) {                                 // v823 RoN MagmaCubeUnit.hurt: immune to fire and lava; melee attackers catch fire (20 ticks per size)
            if (source.is(net.minecraft.tags.DamageTypeTags.IS_FIRE)) return false;
            if (slimeSize() >= 2 && attacker instanceof AoeUnitEntity ma && !ma.getUnit().isRanged() && !ma.getUnit().isSiege()) ma.setRemainingFireTicks(40 * slimeSize() / 2);
        }
        boolean res = super.hurt(source, amount);
        if (res && isSizedSlime() && isAlive() && level() instanceof net.minecraft.server.level.ServerLevel sl) {      // v733: RoN SlimeUnit.hurt: nhỏ lại theo máu, bắn ra Slime cỡ 1
            int now = slimeSize(), want = slimeSizeForHealth(getHealth());
            if (want < now) {
                int n = getUnit().id.equals("magma_cube") ? 0 : (now >= 2 ? 1 : 0) + (now >= 4 ? 1 : 0) + (now >= 6 ? 1 : 0);      // RoN: the Magma Cube shrinks without spawning small ones (spawnTinySlime is empty)
                for (int i = 0; i < n; i++) com.aoe2mod.game.HordeMonsters.spawnTiny(sl, this, i, n);
            }
            if (want != now) setSlimeSize(want, false);
        }
        return res;
    }

    // ------------------------------------------------------------ tương tác
    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) return super.mobInteract(player, hand);
        boolean mine = getOwnerUUID().isPresent() && player.getUUID().equals(getOwnerUUID().get());
        if (mine && player.isShiftKeyDown()) {     // Shift + chuột phải: mở bảng lệnh (kể cả khi đang cầm vật phẩm)
            if (player instanceof net.minecraft.server.level.ServerPlayer sp) com.aoe2mod.network.ModNetwork.openUnitMenu(sp, this);
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        if (!player.getItemInHand(hand).isEmpty()) return super.mobInteract(player, hand);
        if (getOwnerUUID().isEmpty()) {          // lính vô chủ: người đầu tiên chạm vào sẽ là chủ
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

    // ------------------------------------------------------------ khởi tạo
    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                        MobSpawnType reason, @Nullable SpawnGroupData data, @Nullable CompoundTag tag) {
        SpawnGroupData result = super.finalizeSpawn(level, difficulty, reason, data, tag);
        if (getOwnerUUID().isEmpty()) {          // thuộc về người chơi gần nhất, bất kể cách spawn
            Player nearest = level.getNearestPlayer(this, 64.0D);
            if (nearest != null) setOwner(nearest);
        }
        equipUnit();
        return result;
    }

    private void equipUnit() {
        if (getUnit().isSiege() || isShip()) return;                        // máy công thành / tàu không cầm vũ khí / mặc giáp
        if (!getUnit().tags.contains("witch")) equip(EquipmentSlot.MAINHAND, getUnit().weapon);      // v608: Witch tay không như Witch vanilla / Reign of Nether (bình ném chỉ là đạn, không cầm trên tay)
        if (getUnit().offhand != null) equip(EquipmentSlot.OFFHAND, getUnit().offhand);
        equip(EquipmentSlot.HEAD, getUnit().armor + "_helmet");
        equip(EquipmentSlot.CHEST, getUnit().armor + "_chestplate");
        equip(EquipmentSlot.LEGS, getUnit().armor + "_leggings");
        equip(EquipmentSlot.FEET, getUnit().armor + "_boots");
        for (EquipmentSlot slot : EquipmentSlot.values()) setDropChance(slot, 0.0F);
        applyBalanceMelee();
        dyeGear();
    }

    /** Giáp và khiên nhuộm theo màu người chơi của chủ (phần vải/da; kim loại là lớp overlay giữ nguyên). */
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

    /** v540: sát thương cận chiến mỗi đòn = bảng cân bằng (trừ phần vũ khí cầm tay đã cộng sẵn); công nghệ / civ vẫn cộng thêm bằng modifier riêng. */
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
        // tên có "namespace:" (vd minecraft:iron_sword) là vật phẩm vanilla; không có thì là vật phẩm của mod
        ResourceLocation id = itemName.indexOf(':') >= 0 ? new ResourceLocation(itemName) : new ResourceLocation(Aoe2Mod.MODID, itemName);
        Item item = ForgeRegistries.ITEMS.getValue(id);
        if (item != null && item != net.minecraft.world.item.Items.AIR) setItemSlot(slot, new ItemStack(item));
    }

    // ------------------------------------------------------------ khác
    /** Ngồi sát yên như người chơi (mặc định 0 làm lính lơ lửng phía trên lưng ngựa). */
    @Override public double getMyRidingOffset() { return -0.45D; }
    @Override public boolean removeWhenFarAway(double distance) { return false; }
    // v587: giọng mob vanilla theo từng loại lính (UnitVoices); máy công thành vẫn là tiếng gỗ
    @Override protected SoundEvent getHurtSound(DamageSource source) { return getUnit().isSiege() || isShip() ? SoundEvents.WOOD_HIT : com.aoe2mod.unit.UnitVoices.of(getUnit().id, getCivId()).hurt(); }
    @Override protected SoundEvent getDeathSound() { return getUnit().isSiege() || isShip() ? SoundEvents.WOOD_BREAK : com.aoe2mod.unit.UnitVoices.of(getUnit().id, getCivId()).death(); }
    @Override protected SoundEvent getAmbientSound() { return getUnit().isSiege() || isShip() || getTarget() != null ? null : com.aoe2mod.unit.UnitVoices.of(getUnit().id, getCivId()).ambient(); }
    @Override public int getAmbientSoundInterval() { return 320; }
    @Override protected float getSoundVolume() { return 0.6F; }
    @Override protected float getStandingEyeHeight(net.minecraft.world.entity.Pose pose,
                                                   net.minecraft.world.entity.EntityDimensions dim) { return getUnit().isSiege() || isShip() ? dim.height * 0.8F : isSizedSlime() ? dim.height * 0.625F : 1.74F; }
}
