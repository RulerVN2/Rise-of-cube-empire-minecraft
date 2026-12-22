package com.solegendary.reignofnether.unit.units.villagers;

import com.solegendary.reignofnether.ability.Abilities;
import com.solegendary.reignofnether.ability.abilities.ToggleShield;
import com.solegendary.reignofnether.keybinds.Keybindings;
import com.solegendary.reignofnether.resources.ResourceCost;
import com.solegendary.reignofnether.resources.ResourceCosts;
import com.solegendary.reignofnether.unit.Relationship;
import com.solegendary.reignofnether.unit.UnitServerEvents;
import com.solegendary.reignofnether.unit.interfaces.ShieldStanceUnit;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;

/** ROCE (Villager): Steam Vanguard (Barracks, needs a Castle: tier 3 infantry). Model and design by the project owner.
 *  <ul><li>building up steam: every blow that lands (on a unit or a building) adds {@link #DAMAGE_PER_BLOW} attack damage to the next ones, up to {@link #MAX_STEAM_DAMAGE};
 *  {@link #CALM_TICKS} ticks without fighting (no blow landed, no hit taken from an enemy) reset it,</li>
 *  <li>Shield Stance: the same toggle as the Brute (Nether): less projectile damage, slower, no knockback.</li></ul> */
public class SteamVanguardUnit extends RoceVillagerSoldier implements ShieldStanceUnit {

    final static public float maxHealth = 110f;
    final static public float movementSpeed = 0.25f;
    final static public float attackDamage = 7f;
    final static public float attacksPerSecond = 0.5f;
    final static public float attackRange = 2f;
    final static public float armorValue = 6f;
    final static public float rangedDamageResist = 0.2f;

    public static final int DAMAGE_PER_BLOW = 1;
    /** the most extra damage a fight can build up (7 + 10 = 17 a blow) */
    public static final int MAX_STEAM_DAMAGE = 10;
    /** 10 seconds */
    public static final int CALM_TICKS = 200;

    public static final Abilities ABILITIES = new Abilities();
    static { ABILITIES.add(new ToggleShield(), Keybindings.abilitySlot1); }

    // synced: the HUD shows the current damage, the model shows the raised shield
    private static final EntityDataAccessor<Integer> STEAM = SynchedEntityData.defineId(SteamVanguardUnit.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> SHIELD_UP = SynchedEntityData.defineId(SteamVanguardUnit.class, EntityDataSerializers.BOOLEAN);
    private int calmTicks = 0;

    public SteamVanguardUnit(EntityType<? extends Vindicator> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return roceAttributes(maxHealth, movementSpeed, attackDamage, attacksPerSecond, attackRange, armorValue, rangedDamageResist);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(STEAM, 0);
        this.entityData.define(SHIELD_UP, false);
    }

    @Override @Nullable protected VillagerProfession profession() { return null; }
    @Override protected boolean ranged() { return false; }
    @Override protected ItemStack mainHandItem() { return ItemStack.EMPTY; }   // lance and shield are part of the model
    @Override protected float roceDamage() { return attackDamage; }
    @Override protected float roceAttacksPerSecond() { return attacksPerSecond; }
    @Override protected float roceSpeed() { return movementSpeed; }
    @Override protected float roceArmor() { return armorValue; }
    @Override public ResourceCost getCost() { return ResourceCosts.STEAM_VANGUARD; }
    @Override public Abilities getAbilities() { return ABILITIES; }
    @Override public void updateAbilityButtons() { }
    /** the lance reaches a little further than a sword */
    @Override public float getBonusMeleeRange() { return 0.3f; }

    // ---- building up steam

    /** extra attack damage gathered by the blows of this fight */
    public int getSteamDamage() { return this.entityData.get(STEAM); }

    @Override public float getUnitAttackDamage() { return super.getUnitAttackDamage() + getSteamDamage(); }

    /** called after a blow has dealt its damage, so the blow itself does not profit from its own bonus (buildings: MeleeAttackBuildingGoal) */
    public void onBlowLanded() {
        if (level().isClientSide()) return;
        this.entityData.set(STEAM, Math.min(MAX_STEAM_DAMAGE, getSteamDamage() + DAMAGE_PER_BLOW));
        calmTicks = 0;
    }

    @Override
    public boolean doHurtTarget(@NotNull Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit) onBlowLanded();
        return hit;
    }

    @Override
    public boolean hurt(@NotNull DamageSource source, float amount) {
        boolean hurt = super.hurt(source, amount);
        if (hurt && !level().isClientSide() && source.getEntity() instanceof LivingEntity attacker && attacker != this
                && UnitServerEvents.getUnitToEntityRelationship(this, attacker) == Relationship.HOSTILE)
            calmTicks = 0;
        return hurt;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide() || getSteamDamage() == 0) return;
        if (++calmTicks >= CALM_TICKS) {
            calmTicks = 0;
            this.entityData.set(STEAM, 0);
        }
    }

    // ---- Shield Stance (same numbers as the Brute's)

    @Override public boolean isHoldingUpShield() { return this.entityData.get(SHIELD_UP); }
    @Override public boolean canUseShieldStance() { return true; }

    @Override
    public void toggleShield() {
        if (level().isClientSide()) return;   // synced
        this.entityData.set(SHIELD_UP, !isHoldingUpShield());
        this.playSound(SoundEvents.ARMOR_EQUIP_IRON, 1.0F, isHoldingUpShield() ? 0.8F : 1.1F);
        // restart a running move order at the new speed
        BlockPos bp = getMoveGoal().getMoveTarget();
        getMoveGoal().stopMoving();
        getMoveGoal().setMoveTarget(bp);
    }

    @Override public float getSpeedModifier() { return isHoldingUpShield() ? ToggleShield.MOVESPEED_MULTIPLIER : 1.0f; }

    @Override
    public double getUnitRangedArmorPercentage() {
        double base = super.getUnitRangedArmorPercentage();
        return isHoldingUpShield() ? 1 - (1 - ToggleShield.PROJECTILE_DAMAGE_RESIST) * (1 - base) : base;
    }

    @Override
    public void addAdditionalSaveData(@NotNull CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("isHoldingupShield", isHoldingUpShield());
    }

    @Override
    public void readAdditionalSaveData(@NotNull CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(SHIELD_UP, tag.getBoolean("isHoldingupShield"));
    }
}
