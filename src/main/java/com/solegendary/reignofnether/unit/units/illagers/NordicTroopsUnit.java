package com.solegendary.reignofnether.unit.units.illagers;

import com.solegendary.reignofnether.registrars.AttributeRegistrar;
import com.solegendary.reignofnether.resources.ResourceCost;
import com.solegendary.reignofnether.resources.ResourceCosts;
import com.solegendary.reignofnether.unit.interfaces.Unit;
import com.solegendary.reignofnether.unit.units.villagers.VindicatorUnit;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/** ROCE (Illager, Woodland Mansion): Nordic Troops (old mod v907): axe and shield infantry with high pierce armour (arrows
 *  and bolts deal only 65%) that throws a 6-damage javelin every 20 s at a target 4 to 12 blocks away, then closes in. */
public class NordicTroopsUnit extends VindicatorUnit {
    final static public float maxHealth = 70f, movementSpeed = 0.28f, attackDamage = 6f, attacksPerSecond = 0.5f, armorValue = 3f, rangedDamageResist = 0.35f;
    public static final float JAVELIN_DAMAGE = 6.0f;
    public static final int JAVELIN_COOLDOWN = 400;
    public static final String JAVELIN_TAG = "roce_javelin";
    private int javelinCooldown = 0;

    public NordicTroopsUnit(EntityType<? extends Vindicator> entityType, Level level) { super(entityType, level); }

    public static AttributeSupplier.Builder createAttributes() {
        return Unit.createDefaultAttributes()
                .add(Attributes.MOVEMENT_SPEED, movementSpeed).add(Attributes.ATTACK_DAMAGE, attackDamage).add(Attributes.ARMOR, armorValue)
                .add(Attributes.MAX_HEALTH, maxHealth).add(Attributes.FOLLOW_RANGE, Unit.getFollowRange())
                .add(AttributeRegistrar.ATTACK_DAMAGE.get(), attackDamage).add(AttributeRegistrar.ATTACKS_PER_SECOND.get(), attacksPerSecond)
                .add(AttributeRegistrar.ATTACK_RANGE.get(), 2).add(AttributeRegistrar.AGGRO_RANGE.get(), 12)
                .add(AttributeRegistrar.SIGHT_RANGE.get(), Unit.DEFAULT_SIGHT_RANGE)
                .add(AttributeRegistrar.RANGED_DAMAGE_RESIST.get(), rangedDamageResist).add(AttributeRegistrar.MAGIC_DAMAGE_RESIST.get(), 0);
    }

    @Override public ResourceCost getCost() { return ResourceCosts.NORDIC_TROOPS; }

    @Override
    public void setupEquipmentAndUpgradesServer() {
        if (hasAnyEnchant()) return;
        // 6 + 3 = 9 in melee; the thrown javelin uses the plain attack damage (6)
        this.setItemSlot(EquipmentSlot.MAINHAND, com.solegendary.reignofnether.roce.RoceWeapons.withBonus(new ItemStack(com.solegendary.reignofnether.registrars.ItemRegistrar.NORDIC_BATTLEAXE.get()), 3));
        this.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
    }

    // synched: the javelin is in hand (ready) - the client raises the arm and draws the javelin instead of the sword
    private static final net.minecraft.network.syncher.EntityDataAccessor<Boolean> JAVELIN_READY =
            net.minecraft.network.syncher.SynchedEntityData.defineId(NordicTroopsUnit.class, net.minecraft.network.syncher.EntityDataSerializers.BOOLEAN);
    @Override protected void defineSynchedData() { super.defineSynchedData(); this.entityData.define(JAVELIN_READY, false); }
    public boolean isJavelinReady() { return this.entityData.get(JAVELIN_READY); }
    private void setJavelinReady(boolean b) { if (isJavelinReady() != b) this.entityData.set(JAVELIN_READY, b); }

    public static final int JAVELIN_WINDUP = 10;     // ticks with the arm raised before the javelin leaves the hand
    private int javelinWindup = 0, javelinLost = 0;

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide() || !isAlive()) return;
        if (javelinCooldown > 0) { javelinCooldown--; setJavelinReady(false); return; }
        setJavelinReady(true);
        LivingEntity t = getTargetGoal() != null ? getTargetGoal().getTarget() : null;
        boolean ok = t != null && t.isAlive();
        if (ok) { double d = distanceTo(t); ok = d >= 2.5 && d <= 16 && hasLineOfSight(t); }
        if (!ok) { if (++javelinLost > 20) javelinWindup = 0; return; }   // the target flickers while units re-aim: keep the wind-up for a second
        javelinLost = 0;
        if (javelinWindup < JAVELIN_WINDUP) { javelinWindup++; return; }
        javelinWindup = 0;
        com.solegendary.reignofnether.entities.ThrownJavelin jav = new com.solegendary.reignofnether.entities.ThrownJavelin(
                com.solegendary.reignofnether.registrars.EntityRegistrar.THROWN_JAVELIN.get(), level());
        jav.setOwner(this);
        jav.setPos(getX(), getEyeY() - 0.1, getZ());
        double dx = t.getX() - jav.getX(), dy = t.getY(0.5) - jav.getY(), dz = t.getZ() - jav.getZ();
        jav.shoot(dx, dy + Math.sqrt(dx * dx + dz * dz) * 0.06, dz, 1.9F, 1.0F);
        jav.pickup = AbstractArrow.Pickup.DISALLOWED;
        jav.getPersistentData().putBoolean(JAVELIN_TAG, true);
        level().addFreshEntity(jav);
        playSound(SoundEvents.TRIDENT_THROW, 1.0F, 0.9F);
        swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        javelinCooldown = JAVELIN_COOLDOWN;
        setJavelinReady(false);
    }
}
