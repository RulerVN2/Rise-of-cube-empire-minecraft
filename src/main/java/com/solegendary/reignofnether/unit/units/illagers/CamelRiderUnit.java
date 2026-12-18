package com.solegendary.reignofnether.unit.units.illagers;

import com.solegendary.reignofnether.registrars.AttributeRegistrar;
import com.solegendary.reignofnether.resources.ResourceCost;
import com.solegendary.reignofnether.resources.ResourceCosts;
import com.solegendary.reignofnether.unit.interfaces.Unit;
import com.solegendary.reignofnether.unit.units.villagers.VindicatorUnit;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/** ROCE (Illager, Beast Pen): Camel Rider, a Vindicator on a camel (old mod v679 / v731). ONE entity: a wide (camel-sized) RoN Vindicator unit, so every
 *  RTS rule (paths, move, attack, reach) works on one body. The camel and the rider are only drawn (CamelRiderRenderer); there is no real camel. */
public class CamelRiderUnit extends VindicatorUnit {
    final static public float maxHealth = 85f, movementSpeed = 0.31f, attackDamage = 4.2f, attacksPerSecond = 0.714f, armorValue = 10f, rangedDamageResist = 0.15f;

    public CamelRiderUnit(EntityType<? extends Vindicator> entityType, Level level) { super(entityType, level); setMaxUpStep(1.0F); }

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
    public void setupEquipmentAndUpgradesServer() {
        if (hasAnyEnchant()) return;
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_AXE));
    }
}
