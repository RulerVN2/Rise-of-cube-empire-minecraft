package com.solegendary.reignofnether.unit.units.monsters;

import com.solegendary.reignofnether.registrars.AttributeRegistrar;
import com.solegendary.reignofnether.resources.ResourceCost;
import com.solegendary.reignofnether.resources.ResourceCosts;
import com.solegendary.reignofnether.unit.interfaces.Unit;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

/** ROCE (The Horde, Graveyard): Zombie Brute (old mod). RoN Zombie logic with the old mod's stats: slow, heavily armoured melee. */
public class ZombieBruteUnit extends ZombieUnit {
    final static public float attackDamage = 9f;
    final static public float attacksPerSecond = 0.5f;
    final static public float maxHealth = 45f;
    final static public float armorValue = 5f;
    final static public float movementSpeed = 0.22f;
    final static public float attackRange = 2;
    final static public float aggroRange = 10;
    final static public float rangedDamageResist = 0.2f;

    public ZombieBruteUnit(EntityType<? extends Zombie> entityType, Level level) { super(entityType, level); }

    public static AttributeSupplier.Builder createAttributes() {
        return Unit.createDefaultAttributes()
                .add(Attributes.MOVEMENT_SPEED, movementSpeed)
                .add(Attributes.ATTACK_DAMAGE, attackDamage)
                .add(Attributes.ARMOR, armorValue)
                .add(Attributes.MAX_HEALTH, maxHealth)
                .add(Attributes.FOLLOW_RANGE, Unit.getFollowRange())
                .add(AttributeRegistrar.ATTACK_DAMAGE.get(), attackDamage)
                .add(AttributeRegistrar.ATTACKS_PER_SECOND.get(), attacksPerSecond)
                .add(AttributeRegistrar.ATTACK_RANGE.get(), attackRange)
                .add(AttributeRegistrar.AGGRO_RANGE.get(), aggroRange)
                .add(AttributeRegistrar.SIGHT_RANGE.get(), Unit.DEFAULT_SIGHT_RANGE)
                .add(AttributeRegistrar.RANGED_DAMAGE_RESIST.get(), rangedDamageResist)
                .add(AttributeRegistrar.MAGIC_DAMAGE_RESIST.get(), 0)
                .add(Attributes.SPAWN_REINFORCEMENTS_CHANCE, 0);
    }

    @Override public ResourceCost getCost() { return ResourceCosts.ZOMBIE_BRUTE; }

    /** old mod: Brute Warhammer in hand and the Immersive "heavy" armour set; the helmet is only for looks, the sun still burns it like a plain Zombie. */
    @Override
    public void setupEquipmentAndUpgradesServer() {
        this.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, com.solegendary.reignofnether.roce.RoceWeapons.looksOnly(new net.minecraft.world.item.ItemStack(com.solegendary.reignofnether.registrars.ItemRegistrar.BRUTE_WARHAMMER.get())));
        this.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new net.minecraft.world.item.ItemStack(com.solegendary.reignofnether.registrars.ItemRegistrar.ZOMBIE_BRUTE_HELMET.get()));
        this.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new net.minecraft.world.item.ItemStack(com.solegendary.reignofnether.registrars.ItemRegistrar.ZOMBIE_BRUTE_CHESTPLATE.get()));
        this.setItemSlot(net.minecraft.world.entity.EquipmentSlot.LEGS, new net.minecraft.world.item.ItemStack(com.solegendary.reignofnether.registrars.ItemRegistrar.ZOMBIE_BRUTE_LEGGINGS.get()));
        this.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, new net.minecraft.world.item.ItemStack(com.solegendary.reignofnether.registrars.ItemRegistrar.ZOMBIE_BRUTE_BOOTS.get()));
    }

    @Override
    public SunlightEffect getSunlightEffect() { return SunlightEffect.FIRE; }
}
