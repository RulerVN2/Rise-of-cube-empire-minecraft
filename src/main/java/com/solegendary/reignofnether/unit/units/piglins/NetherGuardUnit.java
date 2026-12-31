package com.solegendary.reignofnether.unit.units.piglins;

import com.solegendary.reignofnether.registrars.AttributeRegistrar;
import com.solegendary.reignofnether.resources.ResourceCost;
import com.solegendary.reignofnether.resources.ResourceCosts;
import com.solegendary.reignofnether.unit.units.villagers.RoceVillagerSoldier;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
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

/** ROCE (Nether, Portal Military, needs a Bastion: tier 2 infantry): Nether Guard, a Piglin with pick and buckler.
 *  Model and design by the project owner. The longer it keeps landing blows, the faster it swings: every blow shortens the next
 *  swing (20, 18, 16, then 13 ticks, no faster), and {@link #CALM_TICKS} ticks without a landed blow start over. Damage never changes. */
public class NetherGuardUnit extends RoceVillagerSoldier {

    final static public float maxHealth = 90f, movementSpeed = 0.27f, attackDamage = 6f, attacksPerSecond = 1f, attackRange = 2f, armorValue = 3f, rangedDamageResist = 0f;
    /** ticks between two blows after 0, 1, 2 and 3 landed ones */
    public static final int[] CYCLE = {20, 18, 16, 13};
    public static final int CALM_TICKS = 60;
    /** the tick of each clip at which the pick strikes (artist's notes) */
    private static final int IMPACT = 11, FRENZY_IMPACT = 7;

    // synced: the number of the last swing, doubled, plus one if it is a frenzied one
    private static final EntityDataAccessor<Integer> SWING = SynchedEntityData.defineId(NetherGuardUnit.class, EntityDataSerializers.INT);
    private int chain, calm, striking;
    private LivingEntity victim;
    /** client: entity age at which the running swing clip started, -1000 = none */
    public int swingStart = -1000;

    public NetherGuardUnit(EntityType<? extends Vindicator> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder createAttributes() {
        return roceAttributes(maxHealth, movementSpeed, attackDamage, attacksPerSecond, attackRange, armorValue, rangedDamageResist);
    }

    @Override protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(SWING, 0);
    }

    @Override @Nullable protected VillagerProfession profession() { return null; }
    @Override protected boolean ranged() { return false; }
    @Override protected ItemStack mainHandItem() { return ItemStack.EMPTY; }   // pick and buckler are part of the model
    @Override protected float roceDamage() { return attackDamage; }
    @Override protected float roceAttacksPerSecond() { return attacksPerSecond; }
    @Override protected float roceSpeed() { return movementSpeed; }
    @Override protected float roceArmor() { return armorValue; }
    @Override public ResourceCost getCost() { return ResourceCosts.NETHER_GUARD; }

    /** how far the frenzy has built up, 0 to 3 */
    public int getChain() { return chain; }
    public boolean isFrenzied() { return (this.entityData.get(SWING) & 1) == 1; }

    private void startSwing() {
        this.entityData.set(SWING, (this.entityData.get(SWING) / 2 + 1) * 2 + (chain >= CYCLE.length - 1 ? 1 : 0));
    }

    private void setChain(int blows) {
        chain = blows;
        getAttribute(AttributeRegistrar.ATTACKS_PER_SECOND.get()).setBaseValue(20.0 / CYCLE[chain]);
    }

    /** a blow landed, on a unit or a building (MeleeAttackBuildingGoal) */
    public void onBlowLanded() {
        if (level().isClientSide()) return;
        calm = 0;
        if (chain < CYCLE.length - 1) setChain(chain + 1);
    }

    /** a building is struck at once by its own goal: only the swing is shown here */
    public void onBuildingBlow() {
        if (level().isClientSide()) return;
        startSwing();
        onBlowLanded();
    }

    /** the swing starts now and the pick strikes when the clip says so */
    @Override
    public boolean doHurtTarget(@NotNull Entity target) {
        if (level().isClientSide() || striking > 0 || !(target instanceof LivingEntity living)) return false;
        victim = living;
        striking = chain >= CYCLE.length - 1 ? FRENZY_IMPACT : IMPACT;
        startSwing();
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) return;
        if (striking > 0 && --striking == 0) {
            // ordered away, or the victim got out of reach: the pick hits air
            if (victim != null && victim.isAlive() && isAlive() && distanceTo(victim) <= attackRange + (getBbWidth() + victim.getBbWidth()) / 2 + 0.5f
                    && super.doHurtTarget(victim))
                onBlowLanded();
            victim = null;
        }
        if (chain > 0 && ++calm >= CALM_TICKS) setChain(0);
    }

    @Override public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (SWING.equals(key) && level().isClientSide()) swingStart = tickCount;
    }
}
