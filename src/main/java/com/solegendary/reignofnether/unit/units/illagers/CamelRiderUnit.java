package com.solegendary.reignofnether.unit.units.illagers;

import com.solegendary.reignofnether.registrars.AttributeRegistrar;
import com.solegendary.reignofnether.resources.ResourceCost;
import com.solegendary.reignofnether.resources.ResourceCosts;
import com.solegendary.reignofnether.unit.RoceMounts;
import com.solegendary.reignofnether.unit.interfaces.Unit;
import com.solegendary.reignofnether.unit.units.villagers.VindicatorUnit;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

/** ROCE (Illager, Rider Pen): Camel Rider, a Vindicator on a camel (old mod v679 / v731). RoN Vindicator logic; stats from
 *  the old mod's Balance table (42 HP, 4.2 damage every 1.4 s, heavy armour). */
public class CamelRiderUnit extends VindicatorUnit {
    final static public float maxHealth = 80f, movementSpeed = 0.31f, attackDamage = 9f, attacksPerSecond = 0.5f, armorValue = 2f, rangedDamageResist = 0.15f;
    private boolean mountSpawned = false;

    public CamelRiderUnit(EntityType<? extends Vindicator> entityType, Level level) { super(entityType, level); }

    public static AttributeSupplier.Builder createAttributes() {
        return Unit.createDefaultAttributes()
                .add(Attributes.MOVEMENT_SPEED, movementSpeed).add(Attributes.ATTACK_DAMAGE, attackDamage).add(Attributes.ARMOR, armorValue)
                .add(Attributes.MAX_HEALTH, maxHealth).add(Attributes.FOLLOW_RANGE, Unit.getFollowRange())
                .add(AttributeRegistrar.ATTACK_DAMAGE.get(), attackDamage).add(AttributeRegistrar.ATTACKS_PER_SECOND.get(), attacksPerSecond)
                .add(AttributeRegistrar.ATTACK_RANGE.get(), 2).add(AttributeRegistrar.AGGRO_RANGE.get(), 10)
                .add(AttributeRegistrar.SIGHT_RANGE.get(), Unit.DEFAULT_SIGHT_RANGE)
                .add(AttributeRegistrar.RANGED_DAMAGE_RESIST.get(), rangedDamageResist).add(AttributeRegistrar.MAGIC_DAMAGE_RESIST.get(), 0);
    }

    @Override public ResourceCost getCost() { return ResourceCosts.CAMEL_RIDER; }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide() && isAlive()) {
            if (!mountSpawned && tickCount > 1) {
                mountSpawned = true;
                if (getVehicle() == null) RoceMounts.camel(this, movementSpeed);
            }
            RoceMounts.keepUp(this);
        }
    }

    @Override
    public void setupEquipmentAndUpgradesServer() {
        if (hasAnyEnchant()) return;
        this.setItemSlot(EquipmentSlot.MAINHAND, com.solegendary.reignofnether.roce.RoceWeapons.looksOnly(new ItemStack(Items.IRON_AXE)));
    }

    @Override
    public void remove(@NotNull RemovalReason reason) { RoceMounts.dismiss(this); super.remove(reason); }
    @Override
    public void addAdditionalSaveData(@NotNull CompoundTag t) { super.addAdditionalSaveData(t); t.putBoolean("roceMountSpawned", mountSpawned); }
    @Override
    public void readAdditionalSaveData(@NotNull CompoundTag t) { super.readAdditionalSaveData(t); mountSpawned = t.getBoolean("roceMountSpawned"); }
}
