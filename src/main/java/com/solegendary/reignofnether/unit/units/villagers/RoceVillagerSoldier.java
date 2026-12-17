package com.solegendary.reignofnether.unit.units.villagers;

import com.solegendary.reignofnether.ability.Abilities;
import com.solegendary.reignofnether.registrars.AttributeRegistrar;
import com.solegendary.reignofnether.resources.ResourceCost;
import com.solegendary.reignofnether.unit.goals.*;
import com.solegendary.reignofnether.unit.interfaces.AttackerUnit;
import com.solegendary.reignofnether.unit.interfaces.Unit;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;

/**
 * ROCE: a Villager-faction soldier drawn like RoN's Militia (villager body + profession outfit, item in hand)
 * and driven by RoN's own goals: MeleeAttackUnitGoal for melee, UnitBowAttackGoal for ranged (the weapon item is a BowItem),
 * RangedAttackBuildingGoal for units that can shell buildings ({@link #canShellBuildings()}).
 * Stats come from the old mod's balance table (legacy unit/Balance.java).
 */
public abstract class RoceVillagerSoldier extends MilitiaUnit {

    @Nullable RangedAttackBuildingGoal<?> roceBuildingGoal;   // no initialiser: assigned in registerGoals() during the super constructor
    private Abilities roceAbilities = new Abilities();

    protected RoceVillagerSoldier(EntityType<? extends Vindicator> entityType, Level level) {
        super(entityType, level);
        if (profession() != null)
            setVillagerData(getVillagerData().setProfession(profession()));
    }

    // ---- per-unit data
    @Nullable protected abstract VillagerProfession profession();
    protected abstract boolean ranged();
    protected abstract ItemStack mainHandItem();
    protected ItemStack offHandItem() { return ItemStack.EMPTY; }
    protected abstract float roceDamage();
    protected abstract float roceAttacksPerSecond();
    protected abstract float roceSpeed();
    protected abstract float roceArmor();
    public abstract ResourceCost getCost();
    /** true: also attacks buildings from range (explosive shots), like RoN's Ghast and mounted Pillager. */
    protected boolean canShellBuildings() { return false; }
    /** false: a non-combat unit (War Wagon) gets no attack or target goals. */
    protected boolean armed() { return true; }

    /** Attributes shared by every ROCE soldier; each unit passes its own numbers. */
    public static AttributeSupplier.Builder roceAttributes(float hp, float speed, float damage, float aps, float range,
                                                           float armor, float rangedResist) {
        return Unit.createDefaultAttributes()
                .add(Attributes.ATTACK_DAMAGE, damage)
                .add(Attributes.MOVEMENT_SPEED, speed)
                .add(Attributes.MAX_HEALTH, hp)
                .add(Attributes.FOLLOW_RANGE, Unit.getFollowRange())
                .add(Attributes.ARMOR, armor)
                .add(AttributeRegistrar.ATTACK_DAMAGE.get(), damage)
                .add(AttributeRegistrar.ATTACKS_PER_SECOND.get(), aps)
                .add(AttributeRegistrar.ATTACK_RANGE.get(), range)
                .add(AttributeRegistrar.AGGRO_RANGE.get(), Math.max(10, range))
                .add(AttributeRegistrar.SIGHT_RANGE.get(), Math.max(Unit.DEFAULT_SIGHT_RANGE, range + 4))
                .add(AttributeRegistrar.RANGED_DAMAGE_RESIST.get(), rangedResist)
                .add(AttributeRegistrar.MAGIC_DAMAGE_RESIST.get(), 0);
    }

    // ---- no Militia abilities (back to work / weapon swap)
    @Override public void updateAbilityButtons() { roceAbilities = new Abilities(); }
    @Override public Abilities getAbilities() { return roceAbilities; }

    @Override public boolean isUsingBow() { return ranged(); }
    @Override public float getMovementSpeed() { return roceSpeed(); }
    @Override public float getAttackRange() { return ranged() ? (float) getAttributeValue(AttributeRegistrar.ATTACK_RANGE.get()) : 2; }
    @Override public boolean canAttackBuildings() {
        return ranged() ? (canShellBuildings() && roceBuildingGoal != null) : getAttackBuildingGoal() != null;
    }
    @Override public Goal getAttackBuildingGoal() { return ranged() ? roceBuildingGoal : attackBuildingGoal; }
    @Override public void convertToVillager() { }

    @Override
    public void swapWeapons(boolean ignored) {
        this.setItemSlot(EquipmentSlot.MAINHAND, mainHandItem());
        this.setItemSlot(EquipmentSlot.OFFHAND, offHandItem());
        set(Attributes.MOVEMENT_SPEED, roceSpeed());
        set(Attributes.ARMOR, roceArmor());
        set(AttributeRegistrar.ATTACKS_PER_SECOND.get(), roceAttacksPerSecond());
        set(AttributeRegistrar.ATTACK_DAMAGE.get(), roceDamage());
        set(Attributes.ATTACK_DAMAGE, roceDamage());
    }

    private void set(net.minecraft.world.entity.ai.attributes.Attribute attr, double value) {
        AttributeInstance ai = getAttribute(attr);
        if (ai != null) ai.setBaseValue(value);
    }

    @Override
    protected void registerGoals() {
        initialiseGoals();
        if (ranged() && canShellBuildings())
            this.roceBuildingGoal = new RangedAttackBuildingGoal<>(this, this.rangedAttackGoal);
        this.goalSelector.addGoal(2, usePortalGoal);
        this.goalSelector.addGoal(1, new FloatGoal(this));
        if (armed()) {
            this.goalSelector.addGoal(2, ranged() ? rangedAttackGoal : attackGoal);
            if (ranged()) {
                if (roceBuildingGoal != null) this.goalSelector.addGoal(2, roceBuildingGoal);
            } else {
                this.goalSelector.addGoal(2, attackBuildingGoal);
            }
        }
        this.goalSelector.addGoal(2, garrisonGoal);
        if (armed()) this.targetSelector.addGoal(2, targetGoal);
        this.goalSelector.addGoal(3, moveGoal);
        this.goalSelector.addGoal(4, new RandomLookAroundUnitGoal(this));
    }
}
