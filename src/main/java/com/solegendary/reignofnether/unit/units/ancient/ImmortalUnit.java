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

import com.solegendary.reignofnether.ability.Abilities;
import com.solegendary.reignofnether.ability.abilities.ImmortalStance;
import com.solegendary.reignofnether.keybinds.Keybindings;
import com.solegendary.reignofnether.roce.AncientShots;
import com.solegendary.reignofnether.roce.RoceShipBolt;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;

/** ROCE (Ancient, Silent Barracks): Immortal. A button swaps between spear and shield (hand to hand) and bow (16 ticks, during which it
 *  cannot attack). Model by the project owner. */
public class ImmortalUnit extends RoceClipUnit implements AncientAnimated {
    final static public float maxHealth = 90f, movementSpeed = 0.25f, attackDamage = 9f, attacksPerSecond = 0.5f, attackRange = 16f, armorValue = 6f, rangedDamageResist = 0.25f;

    public ImmortalUnit(EntityType<? extends Vindicator> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder createAttributes() {
        return roceAttributes(maxHealth, movementSpeed, attackDamage, attacksPerSecond, attackRange, armorValue, rangedDamageResist);
    }

    @Override protected float roceAttacksPerSecond() { return attacksPerSecond; }
    @Override protected float roceSpeed() { return movementSpeed; }
    @Override protected float roceArmor() { return armorValue; }
    @Override public ResourceCost getCost() { return ResourceCosts.IMMORTAL; }
    public static final float BOW_DAMAGE = 8f, SPEAR_RANGE = 3f;
    public static final int SWAP_TICKS = 16;
    private static final EntityDataAccessor<Boolean> BOW = SynchedEntityData.defineId(ImmortalUnit.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> SWAP_AGE = SynchedEntityData.defineId(ImmortalUnit.class, EntityDataSerializers.INT);
    private static final Abilities ABILITIES = new Abilities();
    static { ABILITIES.add(new ImmortalStance(), Keybindings.abilitySlot1); }
    private Abilities immortalAbilities = ABILITIES.clone();

    @Override public void updateAbilityButtons() { immortalAbilities = ABILITIES.clone(); }
    @Override public Abilities getAbilities() { return immortalAbilities; }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(BOW, false);
        this.entityData.define(SWAP_AGE, -1);
    }

    public boolean isBow() { return this.entityData.get(BOW); }
    public boolean isSwapping() { return this.entityData.get(SWAP_AGE) >= 0; }

    public void setBow(boolean bow) {
        if (level().isClientSide() || bow == isBow() || isSwapping()) return;
        cancelAct();
        this.entityData.set(BOW, bow);
        this.entityData.set(SWAP_AGE, 0);
        swapWeapons(false);
    }

    @Override public float getAttackRange() { return isBow() ? super.getAttackRange() : SPEAR_RANGE; }
    @Override protected float roceDamage() { return isBow() ? BOW_DAMAGE : attackDamage; }
    @Override public double getShownDamage() { return roceDamage(); }
    @Override protected boolean useMelee(LivingEntity target) { return !isBow(); }
    @Override protected int releaseTick(boolean melee) { return melee ? 8 : 15; }
    @Override protected int clipTicks(boolean melee) { return melee ? 17 : 24; }
    @Override public String idleClip() { return isBow() ? "bow_ready" : "guard"; }
    @Override public String moveClip() { return isBow() ? "bow_walk" : "march"; }
    @Override public String actClip() {
        if (isSwapping()) return isBow() ? "to_bow" : "to_spear";
        return getActAge() < 0 ? null : isActMelee() ? "thrust" : "shoot";
    }
    @Override public int actClipAge() { return isSwapping() ? this.entityData.get(SWAP_AGE) : getActAge(); }

    @Override
    public void performUnitRangedAttack(LivingEntity target, float velocity) {
        if (!isSwapping()) super.performUnitRangedAttack(target, velocity);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide() || !isSwapping()) return;
        int age = this.entityData.get(SWAP_AGE) + 1;
        this.entityData.set(SWAP_AGE, age >= SWAP_TICKS ? -1 : age);
    }

    @Override
    protected void release(LivingEntity target, Vec3 point, boolean melee) {
        if (!melee) {
            AncientShots.bolt(this, target, point, modelPoint(3, 30, -10), RoceShipBolt.ANCIENT_ARROW, getUnitAttackDamage(), 0);
        } else if (target != null && distanceTo(target) <= SPEAR_RANGE + 1.5F) {
            doHurtTarget(target);
            playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 0.8F);
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("roceBow", isBow());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(BOW, tag.getBoolean("roceBow"));
        if (!level().isClientSide()) swapWeapons(false);
    }
}
