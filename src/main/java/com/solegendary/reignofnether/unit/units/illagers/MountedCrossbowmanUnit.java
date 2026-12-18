package com.solegendary.reignofnether.unit.units.illagers;

import com.solegendary.reignofnether.registrars.AttributeRegistrar;
import com.solegendary.reignofnether.resources.ResourceCost;
import com.solegendary.reignofnether.resources.ResourceCosts;
import com.solegendary.reignofnether.unit.RoceMounts;
import com.solegendary.reignofnether.unit.interfaces.Unit;
import com.solegendary.reignofnether.unit.units.villagers.PillagerUnit;
import net.minecraft.nbt.CompoundTag;
import com.solegendary.reignofnether.roce.RoceTech;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Pillager;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

/** ROCE (Illager, Rider Pen): Mounted Crossbowman, a Pillager on a horse in leather barding (old mod). RoN Pillager logic
 *  (crossbow); stats from the old mod's Balance table (26 HP, 2.9 pierce damage every 1.5 s, range 20). */
public class MountedCrossbowmanUnit extends PillagerUnit {
    final static public float maxHealth = 55f, movementSpeed = 0.32f, attackDamage = 3.5f, attacksPerSecond = 0.6f, attackRange = 20f, armorValue = 2f;
    private boolean mountSpawned = false;

    public MountedCrossbowmanUnit(EntityType<? extends Pillager> entityType, Level level) { super(entityType, level); }

    public static AttributeSupplier.Builder createAttributes() {
        return Unit.createDefaultAttributes()
                .add(Attributes.MOVEMENT_SPEED, movementSpeed).add(Attributes.MAX_HEALTH, maxHealth).add(Attributes.FOLLOW_RANGE, Unit.getFollowRange())
                .add(Attributes.ARMOR, armorValue)
                .add(AttributeRegistrar.ATTACK_DAMAGE.get(), attackDamage).add(AttributeRegistrar.ATTACKS_PER_SECOND.get(), attacksPerSecond)
                .add(AttributeRegistrar.ATTACK_RANGE.get(), attackRange).add(AttributeRegistrar.AGGRO_RANGE.get(), attackRange)
                .add(AttributeRegistrar.SIGHT_RANGE.get(), 20)
                .add(AttributeRegistrar.RANGED_DAMAGE_RESIST.get(), 0).add(AttributeRegistrar.MAGIC_DAMAGE_RESIST.get(), 0);
    }

    @Override public ResourceCost getCost() { return ResourceCosts.MOUNTED_CROSSBOWMAN; }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide() && isAlive() && !mountSpawned && tickCount > 1) {
            mountSpawned = true;
            if (getVehicle() == null) RoceMounts.horse(this, movementSpeed, Items.LEATHER_HORSE_ARMOR);
        }
        if (!level().isClientSide() && isAlive()) RoceMounts.keepUp(this);   // same mount rules as the Camel Rider
    }

    /** ROCE: every bolt pierces one extra target (the arrow code halves damage after the first hit); Fire Arrows sets the bolt alight */
    @Override
    public void shootCrossbowProjectile(LivingEntity pUser, LivingEntity pTarget, Projectile pProjectile, float pProjectileAngle, float pVelocity) {
        super.shootCrossbowProjectile(pUser, pTarget, pProjectile, pProjectileAngle, pVelocity);
        if (pProjectile instanceof AbstractArrow arrow) {
            arrow.setPierceLevel((byte) 1);
            if (RoceTech.fireArrows(this)) arrow.setSecondsOnFire(100);
        }
    }

    @Override
    public void remove(@NotNull RemovalReason reason) { RoceMounts.dismiss(this); super.remove(reason); }
    @Override
    public void addAdditionalSaveData(@NotNull CompoundTag t) { super.addAdditionalSaveData(t); t.putBoolean("roceMountSpawned", mountSpawned); }
    @Override
    public void readAdditionalSaveData(@NotNull CompoundTag t) { super.readAdditionalSaveData(t); mountSpawned = t.getBoolean("roceMountSpawned"); }
}
