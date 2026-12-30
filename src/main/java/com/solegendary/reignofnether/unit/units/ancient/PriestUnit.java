package com.solegendary.reignofnether.unit.units.ancient;

import com.solegendary.reignofnether.ability.Abilities;
import com.solegendary.reignofnether.ability.AbilityClientboundPacket;
import com.solegendary.reignofnether.ability.abilities.ConvertEnemy;
import com.solegendary.reignofnether.keybinds.Keybindings;
import com.solegendary.reignofnether.registrars.MobEffectRegistrar;
import com.solegendary.reignofnether.resources.ResourceCost;
import com.solegendary.reignofnether.resources.ResourceCosts;
import com.solegendary.reignofnether.roce.AncientShots;
import com.solegendary.reignofnether.roce.RoceShipBolt;
import com.solegendary.reignofnether.unit.UnitAction;
import com.solegendary.reignofnether.unit.UnitServerEvents;
import com.solegendary.reignofnether.unit.interfaces.AncientAnimated;
import com.solegendary.reignofnether.unit.interfaces.AttackerUnit;
import com.solegendary.reignofnether.unit.interfaces.HeroUnit;
import com.solegendary.reignofnether.unit.interfaces.Unit;
import com.solegendary.reignofnether.unit.units.villagers.RoceClipUnit;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

/** ROCE (Ancient, Ancient Monastery): Priest. His staff throws a black orb, and with "Convert" he takes one enemy unit over to his side.
 *  Model, mana numbers and clips by the project owner. */
public class PriestUnit extends RoceClipUnit implements AncientAnimated {
    final static public float maxHealth = 45f, movementSpeed = 0.23f, attackDamage = 6f, attacksPerSecond = 0.35f, attackRange = 12f, armorValue = 1f, rangedDamageResist = 0f;
    public static final int MAX_MANA = 100, CONVERT_MANA = 60, CONVERT_COOLDOWN = 30 * 20, CONVERT_TICK = 30, CONVERT_CLIP = 40;
    public static final float CONVERT_RANGE = 10f;
    private static final EntityDataAccessor<Integer> MANA = SynchedEntityData.defineId(PriestUnit.class, EntityDataSerializers.INT);

    private static final Abilities ABILITIES = new Abilities();
    private static final ConvertEnemy CONVERT = new ConvertEnemy();
    static { ABILITIES.add(CONVERT, Keybindings.abilitySlot1); }
    private Abilities priestAbilities = ABILITIES.clone();

    /** the enemy he was told to convert: he walks into range, then casts */
    @Nullable private LivingEntity convertTarget;
    private int regenTicks;
    private float savedCooldown;

    public PriestUnit(EntityType<? extends Vindicator> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder createAttributes() {
        return roceAttributes(maxHealth, movementSpeed, attackDamage, attacksPerSecond, attackRange, armorValue, rangedDamageResist);
    }

    @Override protected float roceDamage() { return attackDamage; }
    @Override protected float roceAttacksPerSecond() { return attacksPerSecond; }
    @Override protected float roceSpeed() { return movementSpeed; }
    @Override protected float roceArmor() { return armorValue; }
    @Override public ResourceCost getCost() { return ResourceCosts.PRIEST; }

    @Override public void updateAbilityButtons() { priestAbilities = ABILITIES.clone(); }
    @Override public Abilities getAbilities() { return priestAbilities; }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(MANA, MAX_MANA);
    }

    public int getMana() { return this.entityData.get(MANA); }
    public void setMana(int mana) { this.entityData.set(MANA, Math.max(0, Math.min(MAX_MANA, mana))); }
    public boolean isConverting() { return getActAge() >= 0 && isActMelee(); }
    public boolean hasConvertOrder() { return convertTarget != null || isConverting(); }

    /** ready for a new Convert order */
    public boolean canConvert() {
        return isAlive() && getMana() >= CONVERT_MANA && !isConverting() && CONVERT.getCooldown(this) <= 0;
    }

    /** what may be converted: a living unit of an enemy player, not a hero, not a ship, not one that rides or is ridden */
    public boolean isConvertible(LivingEntity target) {
        return target != null && target != this && target.isAlive() && !target.isRemoved() && target.level() == level()
                && target instanceof Unit && !(target instanceof HeroUnit)
                && !(target instanceof com.solegendary.reignofnether.roce.ShipPrototype)
                && !target.isPassenger() && !target.isVehicle()
                && RoceShipBolt.enemy(this, target);
    }

    public void orderConvert(LivingEntity target) {
        if (level().isClientSide() || !canConvert() || !isConvertible(target)) return;
        Unit.fullResetBehaviours(this);
        cancelAct();
        convertTarget = target;
    }

    private boolean inCastRange(LivingEntity target) { return distanceTo(target) <= CONVERT_RANGE && hasLineOfSight(target); }

    private boolean silenced() {
        return hasEffect(MobEffectRegistrar.STUN.get()) || hasEffect(MobEffectRegistrar.FREEZE.get()) || hasEffect(MobEffectRegistrar.UNCONTROLLABLE.get());
    }

    @Override protected int releaseTick(boolean convert) { return convert ? CONVERT_TICK : 12; }
    @Override protected int clipTicks(boolean convert) { return convert ? CONVERT_CLIP : 30; }
    @Override public String idleClip() { return "animation.ancient.priest.idle"; }
    @Override public String moveClip() { return "animation.ancient.priest.walk"; }
    @Override public String actClip() { return getActAge() < 0 ? null : "animation.ancient.priest." + (isActMelee() ? "convert" : "attack"); }
    @Override public int actClipAge() { return getActAge(); }

    @Override
    public void performUnitRangedAttack(LivingEntity target, float velocity) {
        if (!hasConvertOrder()) super.performUnitRangedAttack(target, velocity);
    }

    @Override
    public void performUnitRangedAttack(double x, double y, double z, float velocity) {
        if (!hasConvertOrder()) super.performUnitRangedAttack(x, y, z, velocity);
    }

    /** a new order (or a stun) ends the cast; nothing is paid for a cast that did not finish */
    @Override
    public void resetBehaviours() {
        convertTarget = null;
        if (!level().isClientSide() && isConverting() && getActAge() < CONVERT_TICK) cancelAct();
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide() || !isAlive()) return;
        if (savedCooldown > 0 && tickCount > 5) {      // after a load: put the cooldown back, on the clients too
            setCooldown(CONVERT, savedCooldown);
            AbilityClientboundPacket.sendSetCooldownPacket(getId(), UnitAction.CONVERT_ENEMY, savedCooldown);
            savedCooldown = 0;
        }
        if (!isConverting() && ++regenTicks >= 20) { regenTicks = 0; setMana(getMana() + 1); }

        LivingEntity target = convertTarget;
        if (target == null) return;
        boolean casting = isConverting();
        if (silenced() || !isConvertible(target) || (casting && getActAge() <= CONVERT_TICK && !inCastRange(target))) {
            convertTarget = null;
            if (casting && getActAge() < CONVERT_TICK) cancelAct();
            return;
        }
        if (getTargetGoal().getTarget() != null) setUnitAttackTarget(null);
        if (casting) {
            if (getActAge() % 4 == 0 && level() instanceof ServerLevel sl)
                sl.sendParticles(ParticleTypes.ENCHANT, target.getX(), target.getY() + target.getBbHeight() + 0.4, target.getZ(), 12, 0.3, 0.3, 0.3, 0.6);
        } else if (getActAge() < 0) {
            if (inCastRange(target)) {
                getMoveGoal().stopMoving();
                start(target, target.position(), true);
                playSound(SoundEvents.EVOKER_PREPARE_SUMMON, 0.8F, 1.3F);
            } else if (tickCount % 10 == 0 || getNavigation().isDone()) {
                getMoveGoal().setMoveTarget(target.blockPosition());
            }
        }
    }

    @Override
    protected void release(@Nullable LivingEntity target, Vec3 point, boolean convert) {
        if (!convert) {
            AncientShots.bolt(this, target, point, modelPoint(6, 27, -6), RoceShipBolt.UMBRAL_ORB, getUnitAttackDamage(), 0);
            return;
        }
        LivingEntity victim = convertTarget;
        convertTarget = null;
        if (victim == null || victim != target || getMana() < CONVERT_MANA || !isConvertible(victim) || !inCastRange(victim)) return;
        convert((Unit) victim, victim);
        setMana(getMana() - CONVERT_MANA);
        setCooldown(CONVERT, CONVERT_COOLDOWN);
        AbilityClientboundPacket.sendSetCooldownPacket(getId(), UnitAction.CONVERT_ENEMY, CONVERT_COOLDOWN);
    }

    /** the unit changes sides: owner (and with it army and population), old orders, and the orders others had on it */
    private void convert(Unit unit, LivingEntity entity) {
        com.solegendary.reignofnether.building.buildings.placements.PasturePlacement.release(unit);
        Unit.fullResetBehaviours(unit);
        unit.setOwnerName(getOwnerName());
        unit.setAnchor(new BlockPos(0, 0, 0));
        for (LivingEntity other : UnitServerEvents.getAllUnits())
            if (other instanceof Unit ally && ally.getOwnerName().equals(getOwnerName()) && ally instanceof AttackerUnit
                    && ally.getTargetGoal().getTarget() == entity)
                Unit.fullResetBehaviours(ally);
        if (level() instanceof ServerLevel sl)
            sl.sendParticles(ParticleTypes.SCULK_SOUL, entity.getX(), entity.getEyeY(), entity.getZ(), 30, 0.3, 0.5, 0.3, 0.05);
        playSound(SoundEvents.EVOKER_CAST_SPELL, 1.0F, 1.2F);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("roceMana", getMana());
        tag.putFloat("roceConvertCooldown", savedCooldown > 0 ? savedCooldown : CONVERT.getCooldown(this));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("roceMana")) setMana(tag.getInt("roceMana"));
        savedCooldown = tag.getFloat("roceConvertCooldown");
    }
}
