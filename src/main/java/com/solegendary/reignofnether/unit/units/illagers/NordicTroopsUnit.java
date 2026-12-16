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
    final static public float maxHealth = 40f, movementSpeed = 0.28f, attackDamage = 3.4f, attacksPerSecond = 0.769f, armorValue = 6f, rangedDamageResist = 0.35f;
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
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(com.solegendary.reignofnether.registrars.ItemRegistrar.NORDIC_BATTLEAXE.get()));
        this.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide() || !isAlive()) return;
        if (javelinCooldown > 0) { javelinCooldown--; return; }
        LivingEntity t = getTargetGoal() != null ? getTargetGoal().getTarget() : null;
        if (t == null || !t.isAlive() || !hasLineOfSight(t)) return;
        double d = distanceTo(t);
        if (d < 4 || d > 12) return;
        AbstractArrow jav = ProjectileUtil.getMobArrow(this, new ItemStack(Items.ARROW), 1.0F);
        jav.setPos(getX(), getEyeY() - 0.1, getZ());
        double dx = t.getX() - jav.getX(), dy = t.getY(0.5) - jav.getY(), dz = t.getZ() - jav.getZ();
        jav.shoot(dx, dy + Math.sqrt(dx * dx + dz * dz) * 0.12, dz, 1.7F, 2.0F);
        jav.pickup = AbstractArrow.Pickup.DISALLOWED;
        jav.getPersistentData().putBoolean(JAVELIN_TAG, true);
        level().addFreshEntity(jav);
        playSound(SoundEvents.TRIDENT_THROW, 1.0F, 1.0F);
        swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        javelinCooldown = JAVELIN_COOLDOWN;
    }
}
