package com.solegendary.reignofnether.unit.units.piglins;

import com.solegendary.reignofnether.ability.Abilities;
import com.solegendary.reignofnether.ability.Ability;
import com.solegendary.reignofnether.ability.abilities.AttackGround;
import com.solegendary.reignofnether.fogofwar.FogOfWarClientboundPacket;
import com.solegendary.reignofnether.hud.TooltipColours;
import com.solegendary.reignofnether.keybinds.Keybindings;
import com.solegendary.reignofnether.registrars.AttributeRegistrar;
import com.solegendary.reignofnether.registrars.MobEffectRegistrar;
import com.solegendary.reignofnether.resources.ResourceCost;
import com.solegendary.reignofnether.resources.ResourceCosts;
import com.solegendary.reignofnether.unit.Checkpoint;
import com.solegendary.reignofnether.unit.EnemySearchBehaviour;
import com.solegendary.reignofnether.unit.UnitAnimationAction;
import com.solegendary.reignofnether.unit.controls.FlyingUnitMoveControl;
import com.solegendary.reignofnether.unit.goals.*;
import com.solegendary.reignofnether.unit.interfaces.AttackerUnit;
import com.solegendary.reignofnether.unit.interfaces.RangedAttackerUnit;
import com.solegendary.reignofnether.unit.interfaces.Unit;
import com.solegendary.reignofnether.unit.packets.UnitAnimationClientboundPacket;
import com.solegendary.reignofnether.util.MiscUtil;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.ForgeEventFactory;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import static com.solegendary.reignofnether.util.MiscUtil.fcs;

public class GyrodyneUnit extends Ghast implements Unit, AttackerUnit, RangedAttackerUnit, com.solegendary.reignofnether.unit.interfaces.RoceSiegeUnit {
    final static public float attackRange = 18; // only used by ranged units or melee building attackers

    public static final Abilities ABILITIES = new Abilities();
    static {
        ABILITIES.add(new AttackGround(attackRange), Keybindings.abilitySlot1);
    }

    //region
    @Override
    public void updateAbilityButtons() {
        abilities = ABILITIES.clone();
    }
    Object2ObjectArrayMap<Ability, Float> cooldowns = Unit.createCooldownMap();
    Object2ObjectArrayMap<Ability, Integer> charges = new Object2ObjectArrayMap<>();
    @Override public Object2ObjectArrayMap<Ability, Float> getAbilityCooldowns() { return cooldowns; }
    @Override public boolean hasAutocast(Ability ability) { return autocast == ability; }
    @Override public void setAutocast(Ability autocast) { this.autocast = autocast; }
    @Override public Object2ObjectArrayMap<Ability, Integer> getAbilityCharges() { return charges; }

    Ability autocast;


    private int eatingTicksLeft = 0;
    public void setEatingTicksLeft(int amount) { eatingTicksLeft = amount; }
    public int getEatingTicksLeft() { return eatingTicksLeft; }
    private BlockPos anchorPos = new BlockPos(0,0,0);
    public void setAnchor(BlockPos bp) { anchorPos = bp; }
    public BlockPos getAnchor() { return anchorPos; }

    private final ArrayList<Checkpoint> checkpoints = new ArrayList<>();
    public ArrayList<Checkpoint> getCheckpoints() { return checkpoints; };

    public GarrisonGoal getGarrisonGoal() { return null; }
    public boolean canGarrison() { return getGarrisonGoal() != null; }

    MoveToTargetBlockGoal usePortalGoal;
    public MoveToTargetBlockGoal getUsePortalGoal() { return usePortalGoal; }
    public boolean canUsePortal() { return getUsePortalGoal() != null; }

	public Abilities getAbilities() {return abilities;}
    public List<ItemStack> getItems() {return items;};
    public MoveToTargetBlockGoal getMoveGoal() {return moveGoal;}
    public SelectedTargetGoal<? extends LivingEntity> getTargetGoal() {return targetGoal;}
    public ReturnResourcesGoal getReturnResourcesGoal() {return returnResourcesGoal;}
    public int getMaxResources() {return maxResources;}
    public MountGoal getMountGoal() {return mountGoal;}

    private MoveToTargetBlockGoal moveGoal;
    private SelectedTargetGoal<? extends LivingEntity> targetGoal;
    private ReturnResourcesGoal returnResourcesGoal;
    public MountGoal mountGoal;

    public LivingEntity getFollowTarget() { return followTarget; }
    public boolean getHoldPosition() { return holdPosition; }
    public void setHoldPosition(boolean holdPosition) { this.holdPosition = holdPosition; }

    // if true causes moveGoal and attackGoal to work together to allow attack moving
    // moves to a block but will chase/attack nearby monsters in range up to a certain distance away
    private LivingEntity followTarget = null; // if nonnull, continuously moves to the target
    private boolean holdPosition = false;
    private BlockPos attackMoveTarget = null;

    // which player owns this unit? this format ensures its synched to client without having to use packets
    // Refreshed by local writes and incoming entity data; hot reads avoid the data lock.
    private volatile String cachedOwnerName = "";

    public String getOwnerName() { return cachedOwnerName; }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
        if (ownerDataAccessor.equals(accessor)) {
            cachedOwnerName = this.entityData.get(ownerDataAccessor);
        }
        super.onSyncedDataUpdated(accessor);
    }
    public void setOwnerName(String name) { this.entityData.set(ownerDataAccessor, name); }
    public static final EntityDataAccessor<String> ownerDataAccessor =
            SynchedEntityData.defineId(GyrodyneUnit.class, EntityDataSerializers.STRING);

    // which scenario role does this unit use?
    public int getScenarioRoleIndex() { return this.entityData.get(scenarioRoleDataAccessor); }
    public void setScenarioRoleIndex(int index) { this.entityData.set(scenarioRoleDataAccessor, index); }
    public static final EntityDataAccessor<Integer> scenarioRoleDataAccessor =
            SynchedEntityData.defineId(GyrodyneUnit.class, EntityDataSerializers.INT);
    
    public String getOnDeathCommand() { return this.entityData.get(onDeathCommandDataAccessor); }
    public void setOnDeathCommand(String command) { this.entityData.set(onDeathCommandDataAccessor, command); }
    public static final EntityDataAccessor<String> onDeathCommandDataAccessor =
        SynchedEntityData.defineId(GyrodyneUnit.class, EntityDataSerializers.STRING);

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(ownerDataAccessor, "");
        this.entityData.define(scenarioRoleDataAccessor, -1);
        this.entityData.define(onDeathCommandDataAccessor, "");
    }

    @Nullable
    public ResourceCost getCost() {return ResourceCosts.GYRODYNE;}
    public boolean getWillRetaliate() {return willRetaliate;}
    public boolean getAggressiveWhenIdle() {return aggressiveWhenIdle && !isVehicle();}
    public BlockPos getAttackMoveTarget() { return attackMoveTarget; }
    public boolean canAttackBuildings() {return attackBuildingGoal != null;}
    /** Gyrodyne shells buildings with rocket bursts; units that only strafe (Phantom) turn this off. */
    protected boolean attacksBuildings() { return true; }

    /** building damage per rocket (x2 in onExplosion): about 4.4 per second at 1.1 rockets per second, like a Rocket Soldier for a similar price */
    @Override public float getBuildingDamage() { return 2.0f; }
    public Goal getAttackGoal() { return attackGoal; }
    public Goal getAttackBuildingGoal() { return attackBuildingGoal; }
    public void setAttackMoveTarget(@Nullable BlockPos bp) { this.attackMoveTarget = bp; }
    public void setFollowTarget(@Nullable LivingEntity target) { this.followTarget = target; }

    private EnemySearchBehaviour attackSearchBehaviour = EnemySearchBehaviour.NONE;
    public EnemySearchBehaviour getEnemySearchBehaviour() { return attackSearchBehaviour; }
    public void setEnemySearchBehaviour(EnemySearchBehaviour behaviour) { attackSearchBehaviour = behaviour; }

    private UnitBowAttackGoal<? extends LivingEntity> attackGoal;

    // endregion

    final static public float attackDamage = 2.6f;
    final static public float attacksPerSecond = 1.111f;
    final static public float aggroRange = 18;
    final static public boolean willRetaliate = true; // will attack when hurt by an enemy
    final static public boolean aggressiveWhenIdle = true;

    final static public float maxHealth = 50f;
    final static public float armorValue = 0.0f;
    final static public float movementSpeed = 0.3f;
    public int maxResources = 100;

    public int fogRevealDuration = 0; // set > 0 for the client who is attacked by this unit
    public int getFogRevealDuration() { return fogRevealDuration; }
    public void setFogRevealDuration(int duration) { fogRevealDuration = duration; }

    private Abilities abilities = ABILITIES.clone();
    private final List<ItemStack> items = new ArrayList<>();

    public static final int EXPLOSION_POWER = 2;

    private static final int SHOOTING_FACE_TICKS_MAX = 14;
    private int shootingFaceTicksLeft = 0;
    public boolean isShooting() { return shootingFaceTicksLeft > 0; }
    public void showShootingFace() { shootingFaceTicksLeft = SHOOTING_FACE_TICKS_MAX; }

    private RangedAttackGroundGoal<?> attackGroundGoal;
    @Override public RangedAttackGroundGoal<?> getRangedAttackGroundGoal() {
        return attackGroundGoal;
    }
    private RangedAttackBuildingGoal<?> attackBuildingGoal;

    public GyrodyneUnit(EntityType<? extends Ghast> entityType, Level level) {
        super(entityType, level);
        this.moveControl = new FlyingUnitMoveControl(this);
        this.navigation = new FlyingPathNavigation(this, level());

        updateAbilityButtons();
    }

    @Override
    public float getDamageAfterMagicAbsorb(DamageSource pSource, float pDamage) {
        pDamage = super.getDamageAfterMagicAbsorb(pSource, pDamage);
        if (MiscUtil.isMagicDamage(pSource))
            pDamage *= (1 - getUnitMagicArmorPercentage());
        return pDamage;
    }

    /** ROCE: blocks above the ground the unit cruises at (subclasses such as the Horde Phantom fly lower) */
    protected int getHoverHeight() { return 10; }
    /** ROCE: the rotary cannon cannot fire when the unit is too close to the ground; a subclass can switch that off */
    protected boolean disarmsNearGround() { return true; }

    @Override
    public boolean removeWhenFarAway(double d) { return false; }

    public static AttributeSupplier.Builder createAttributes() {
        return Unit.createDefaultAttributes()
                .add(Attributes.ATTACK_DAMAGE, GyrodyneUnit.attackDamage)
                .add(Attributes.MOVEMENT_SPEED, GyrodyneUnit.movementSpeed)
                .add(Attributes.MAX_HEALTH, GyrodyneUnit.maxHealth)
                .add(Attributes.ARMOR, GyrodyneUnit.armorValue)
                .add(AttributeRegistrar.ATTACK_DAMAGE.get(), attackDamage)
                .add(AttributeRegistrar.ATTACKS_PER_SECOND.get(), attacksPerSecond)
                .add(AttributeRegistrar.ATTACK_RANGE.get(), attackRange)
                .add(AttributeRegistrar.AGGRO_RANGE.get(), aggroRange)
                .add(AttributeRegistrar.SIGHT_RANGE.get(), 24)
                .add(AttributeRegistrar.RANGED_DAMAGE_RESIST.get(), 0)
                .add(AttributeRegistrar.MAGIC_DAMAGE_RESIST.get(), 0);
    }

    @Override // prevent vanilla logic for picking up items
    protected void pickUpItem(ItemEntity pItemEntity) { }

    @Override // destroy touching leaves, copied from Ravager AI
    protected void customServerAiStep() {
        if (this.isAlive() && this.horizontalCollision && ForgeEventFactory.getMobGriefingEvent(this.level(), this)) {
            boolean flag = false;
            AABB aabb = this.getBoundingBox().inflate(0.2);
            Iterator<BlockPos> var8 = BlockPos.betweenClosed(Mth.floor(aabb.minX), Mth.floor(aabb.minY), Mth.floor(aabb.minZ), Mth.floor(aabb.maxX), Mth.floor(aabb.maxY), Mth.floor(aabb.maxZ)).iterator();

            label62:
            while(true) {
                BlockPos blockpos;
                Block block;
                do {
                    if (!var8.hasNext())
                        break label62;
                    blockpos = var8.next();
                    BlockState blockstate = this.level().getBlockState(blockpos);
                    block = blockstate.getBlock();
                } while(!(block instanceof LeavesBlock));

                flag = this.level().destroyBlock(blockpos, true, this) || flag;
            }
        }
    }
    @Override
    public LivingEntity getTarget() {
        return this.targetGoal.getTarget();
    }

    public void tick() {
        if (disarmsNearGround() && tickCount % 10 == 0) {
            BlockPos bp = MiscUtil.getHighestNonAirBlock(level(), blockPosition(), false, true);
            BlockState lowestBs = level().getBlockState(bp.above());
            if (lowestBs.isAir()) {
                addEffect(new MobEffectInstance(MobEffectRegistrar.DISARM.get(), 15, 1, true, false));
            }
        }

        this.setCanPickUpLoot(false);
        super.tick();
        Unit.tick(this);
        AttackerUnit.tick(this);

        if (attackGroundGoal != null)
            attackGroundGoal.tick();

        if (shootingFaceTicksLeft > 0)
            shootingFaceTicksLeft -= 1;

        updateRotation();
    }

    @Override
    public void remove(@NotNull RemovalReason pReason) {
        this.runOnDeathCommand(pReason);
        super.remove(pReason);
    }

    @Override
    public void addAdditionalSaveData(@NotNull CompoundTag pCompound) {
        super.addAdditionalSaveData(pCompound);
        this.addUnitSaveData(pCompound);
    }

    @Override
    public void readAdditionalSaveData(@NotNull CompoundTag pCompound) {
        super.readAdditionalSaveData(pCompound);
        this.readUnitSaveData(pCompound);
    }

    public void updateRotation() {
        LivingEntity target = this.getTarget();
        BlockPos groundTarget = this.getRangedAttackGroundGoal().getGroundTarget();
        Vec3 dMove = this.getDeltaMovement();
        double x = 0;
        double z = 0;

        if (target != null) {
            x = target.getX() - this.getX();
            z = target.getZ() - this.getZ();
        } else if (groundTarget != null) {
            x = groundTarget.getX() - this.getX();
            z = groundTarget.getZ() - this.getZ();
        } else if (dMove.distanceTo(new Vec3(0,0,0)) > 0) {
            x = dMove.x();
            z = dMove.z();
        }

        if (Math.abs(x) > 0.05f || Math.abs(z) > 0.05f) {
            this.setYRot(-((float)Mth.atan2(x, z)) * 57.295776F);
            this.yBodyRot = this.getYRot();
        }
    }

    public void initialiseGoals() {
        this.usePortalGoal = new FlyingUsePortalGoal(this);
        this.moveGoal = new FlyingMoveToTargetGoal(this, 0, getHoverHeight());
        this.targetGoal = new SelectedTargetGoal<>(this, true, true);
        this.attackGoal = new UnitBowAttackGoal<>(this);
        this.attackGroundGoal = new RangedAttackGroundGoal<>(this, false, this.attackGoal);
        this.attackBuildingGoal = attacksBuildings() ? new RangedAttackBuildingGoal<>(this, this.attackGoal) : null; // ROCE: building orders fire rocket bursts (cannon arrows do not hurt blocks)
    }

    @Override
    protected void registerGoals() {
        initialiseGoals();
        this.goalSelector.addGoal(2, usePortalGoal);
        this.goalSelector.addGoal(2, attackGroundGoal);
        if (attackBuildingGoal != null) this.goalSelector.addGoal(2, attackBuildingGoal);
        this.goalSelector.addGoal(2, attackGoal);
        this.targetSelector.addGoal(2, targetGoal);
        this.goalSelector.addGoal(3, moveGoal);
    }

    @Override
    public void resetBehaviours() {
        this.getRangedAttackGroundGoal().stop();
    }

    @Override
    public void performUnitRangedAttack(LivingEntity pTarget, float velocity) {
        double x = pTarget.getX();
        double y = pTarget.getY();
        double z = pTarget.getZ();
        fireCannon(x, y, z);

        if (!level().isClientSide() && pTarget instanceof Unit unit)
            FogOfWarClientboundPacket.revealRangedUnit(unit.getOwnerName(), this.getId());
    }

    /** Ground / building orders (no entity target): a rocket burst that explodes on impact, so blocks and building health take damage. */
    @Override
    public void performUnitRangedAttack(double x, double y, double z, float velocity) {
        if (this.hasEffect(MobEffectRegistrar.DISARM.get()) || level().isClientSide())
            return;
        if (!attacksBuildings()) { fireCannon(x, y, z); return; }
        com.solegendary.reignofnether.entities.RoceShell rocket = new com.solegendary.reignofnether.entities.RoceShell(level(), this, new ItemStack(Items.FIREWORK_ROCKET), 1.6F).rocketFx();
        rocket.setPos(this.getX(), this.getY(0.3), this.getZ());
        double dx = x - rocket.getX(), dy = y - rocket.getY(), dz = z - rocket.getZ();
        double flat = Math.sqrt(dx * dx + dz * dz);
        rocket.shoot(dx, flat * com.solegendary.reignofnether.entities.RoceShell.launchSlope(flat, dy, 1.6, 0.04), dz, 1.6F, 1.0F);
        this.playSound(SoundEvents.FIREWORK_ROCKET_LAUNCH, 1.2F, 1.2F);
        if (level() instanceof net.minecraft.server.level.ServerLevel sl) {   // launch puff at the muzzle
            sl.sendParticles(net.minecraft.core.particles.ParticleTypes.FLAME, rocket.getX(), rocket.getY(), rocket.getZ(), 10, 0.15, 0.15, 0.15, 0.03);
            sl.sendParticles(net.minecraft.core.particles.ParticleTypes.CLOUD, rocket.getX(), rocket.getY(), rocket.getZ(), 6, 0.2, 0.2, 0.2, 0.02);
        }
        level().addFreshEntity(rocket);
    }

    private void fireCannon(double x, double y, double z) {
        if (this.hasEffect(MobEffectRegistrar.DISARM.get()))
            return;
        // ROCE (old mod): rotary cannon, a fast pierce shot (arrow; damage is the unit's attack damage in RoN's damage hook)
        com.solegendary.reignofnether.entities.GunRound arrow = new com.solegendary.reignofnether.entities.GunRound(
                com.solegendary.reignofnether.registrars.EntityRegistrar.GUN_ROUND.get(), level()).style(2);
        arrow.setOwner(this);
        arrow.setEnchantmentEffectsFromEntity(this, 1.0F);
        arrow.setPos(this.getX(), this.getY(0.3), this.getZ());
        double dx = x - arrow.getX(), dy = y + 0.5 - arrow.getY(), dz = z - arrow.getZ();
        arrow.shoot(dx, dy, dz, 2.4F, 1.0F);
        arrow.pickup = net.minecraft.world.entity.projectile.AbstractArrow.Pickup.DISALLOWED;
        this.playSound(SoundEvents.CROSSBOW_SHOOT, 1.5F, 1.6F);
        this.level().addFreshEntity(arrow);
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getAmbientSound() { return null; }
    @Override
    protected net.minecraft.sounds.SoundEvent getHurtSound(net.minecraft.world.damagesource.DamageSource src) { return SoundEvents.IRON_GOLEM_HURT; }
    @Override
    protected net.minecraft.sounds.SoundEvent getDeathSound() { return SoundEvents.GENERIC_EXPLODE; }

    // range bonus that an attacker gets when targeting this ghast, so that we can't just float high up out of range
    public double getAttackerRangeBonus(Mob attacker) {
        Vec2 attackerPos = new Vec2((float) attacker.getX(), (float) attacker.getZ());
        Vec2 ghastPos = new Vec2((float) this.getX(), (float) this.getZ());
        double horizDist = Math.sqrt(attackerPos.distanceToSqr(ghastPos));
        double vertiDist = Math.max(0, this.getY() - attacker.getY());

        // if we're directly under the ghast, just allow anything to attack it
        if (horizDist < 4)
            return vertiDist;
        else
            return vertiDist * 0.5f;
    }

    @Override
    public void setupEquipmentAndUpgradesClient() {

    }

    @Override
    public void setupEquipmentAndUpgradesServer() {
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW));
    }

    @Override
    public int getDamageTooltipColour() {
        return TooltipColours.GREEN;
    }




}
