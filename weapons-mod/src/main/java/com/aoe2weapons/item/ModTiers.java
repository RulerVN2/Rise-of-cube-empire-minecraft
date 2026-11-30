package com.aoe2weapons.item;

import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.util.Lazy;

import java.util.function.Supplier;

/** Vật liệu vũ khí của từng đơn vị. */
public enum ModTiers implements Tier {
    //                 mining uses speed damageBonus enchant repair
    MILITIA(1, 200, 5.0F, 1.5F, 10, () -> Ingredient.of(Items.IRON_INGOT)),
    MAN_AT_ARMS(2, 280, 5.5F, 2.0F, 10, () -> Ingredient.of(Items.IRON_INGOT)),
    LONG_SWORDSMAN(2, 360, 6.0F, 2.5F, 10, () -> Ingredient.of(Items.IRON_INGOT)),
    SPEARMAN(1, 200, 5.0F, 0.5F, 9, () -> Ingredient.of(Items.IRON_NUGGET)),
    PIKEMAN(1, 230, 5.0F, 1.0F, 9, () -> Ingredient.of(Items.IRON_NUGGET)),
    SCOUT_CAVALRY(1, 220, 5.0F, 0.5F, 10, () -> Ingredient.of(Items.LEATHER)),
    KNIGHT(2, 420, 5.5F, 2.5F, 11, () -> Ingredient.of(Items.IRON_INGOT)),
    CAMEL_RIDER(1, 300, 5.0F, 1.5F, 10, () -> Ingredient.of(Items.GOLD_NUGGET)),
    STEPPE_LANCER(1, 280, 5.0F, 1.0F, 10, () -> Ingredient.of(Items.LEATHER)),
    // Imperial Age (Barracks)
    TWO_HANDED_SWORDSMAN(2, 480, 6.0F, 3.5F, 11, () -> Ingredient.of(Items.IRON_INGOT)),
    CHAMPION(3, 640, 6.5F, 4.5F, 12, () -> Ingredient.of(Items.IRON_INGOT)),
    HALBERDIER(2, 340, 5.0F, 2.0F, 10, () -> Ingredient.of(Items.IRON_NUGGET)),
    // Imperial Age (Stable)
    CATAPHRACT(3, 480, 6.0F, 3.0F, 12, () -> Ingredient.of(Items.IRON_INGOT)),
    ELITE_CATAPHRACT(3, 640, 6.0F, 4.0F, 13, () -> Ingredient.of(Items.IRON_INGOT)),
    LIGHT_CAVALRY(2, 300, 5.0F, 2.5F, 11, () -> Ingredient.of(Items.IRON_INGOT)),
    CAVALIER(3, 480, 6.0F, 3.0F, 12, () -> Ingredient.of(Items.IRON_INGOT)),
    PALADIN(3, 560, 6.0F, 3.5F, 12, () -> Ingredient.of(Items.IRON_INGOT)),
    HUSSAR(2, 320, 5.5F, 1.0F, 11, () -> Ingredient.of(Items.LEATHER)),
    HEAVY_CAMEL_RIDER(2, 400, 5.5F, 2.0F, 11, () -> Ingredient.of(Items.GOLD_NUGGET)),
    ELITE_STEPPE_LANCER(2, 360, 5.5F, 1.5F, 11, () -> Ingredient.of(Items.LEATHER)),
    HIGHLANDER(3, 620, 6.5F, 4.0F, 12, () -> Ingredient.of(Items.IRON_INGOT)),
    // Castle Age / Imperial Age (Castle): Celts
    WOAD_RAIDER(2, 420, 6.0F, 3.0F, 11, () -> Ingredient.of(Items.IRON_INGOT)),
    ELITE_WOAD_RAIDER(3, 560, 6.0F, 4.0F, 12, () -> Ingredient.of(Items.IRON_INGOT)),
    WAR_ENGINEER(1, 250, 5.0F, 0.0F, 10, () -> Ingredient.of(Items.IRON_INGOT)),
    VARANGIAN_GUARD(2, 440, 6.0F, 4.0F, 11, () -> Ingredient.of(Items.IRON_INGOT)),
    ELITE_VARANGIAN_GUARD(3, 600, 6.0F, 5.0F, 12, () -> Ingredient.of(Items.IRON_INGOT)),
    RAIDER(2, 320, 6.0F, 2.3F, 11, () -> Ingredient.of(Items.IRON_INGOT)),
    AXE_RAIDER(2, 410, 6.0F, 2.9F, 11, () -> Ingredient.of(Items.IRON_INGOT)),
    BEARDED_AXEMAN(3, 500, 6.0F, 3.5F, 11, () -> Ingredient.of(Items.IRON_INGOT)),
    GREAT_AXEMAN(3, 590, 6.0F, 4.6F, 11, () -> Ingredient.of(Items.IRON_INGOT)),
    HIRDMAN(3, 680, 6.0F, 5.8F, 11, () -> Ingredient.of(Items.IRON_INGOT)),
    WATCHMAN(2, 400, 5.5F, 2.4F, 10, () -> Ingredient.of(Items.IRON_INGOT)),             // v426 Britons
    ELITE_WATCHMAN(3, 520, 5.5F, 3.3F, 11, () -> Ingredient.of(Items.IRON_INGOT)),
    BERSERK(3, 500, 6.0F, 1.9F, 12, () -> Ingredient.of(Items.IRON_INGOT)),
    ELITE_BERSERK(3, 600, 6.0F, 3.2F, 12, () -> Ingredient.of(Items.IRON_INGOT)),
    HUSKARL(2, 440, 6.0F, 3.0F, 10, () -> Ingredient.of(Items.IRON_INGOT)),
    ELITE_HUSKARL(3, 600, 6.5F, 4.0F, 12, () -> Ingredient.of(Items.IRON_INGOT)),
    NINJA(2, 400, 5.0F, 2.0F, 11, () -> Ingredient.of(Items.IRON_INGOT)),
    ELITE_NINJA(3, 520, 5.5F, 3.0F, 12, () -> Ingredient.of(Items.IRON_INGOT)),
    SAMURAI(2, 440, 6.0F, 3.0F, 11, () -> Ingredient.of(Items.IRON_INGOT)),
    ELITE_SAMURAI(3, 620, 6.5F, 4.0F, 12, () -> Ingredient.of(Items.IRON_INGOT)),
    FIRE_LANCER(2, 380, 5.0F, 3.0F, 10, () -> Ingredient.of(Items.IRON_INGOT)),
    ELITE_FIRE_LANCER(3, 520, 5.0F, 4.0F, 11, () -> Ingredient.of(Items.IRON_INGOT)),
    HUSK_BLADE(2, 300, 5.5F, 2.0F, 10, () -> Ingredient.of(Items.BONE)),
    BRUTE_CLUB(2, 400, 5.0F, 3.5F, 8, () -> Ingredient.of(Items.BONE_BLOCK));

    private final int level;
    private final int uses;
    private final float speed;
    private final float damageBonus;
    private final int enchantmentValue;
    private final Lazy<Ingredient> repairIngredient;

    ModTiers(int level, int uses, float speed, float damageBonus, int enchantmentValue,
             Supplier<Ingredient> repairIngredient) {
        this.level = level;
        this.uses = uses;
        this.speed = speed;
        this.damageBonus = damageBonus;
        this.enchantmentValue = enchantmentValue;
        this.repairIngredient = Lazy.of(repairIngredient);
    }

    @Override public int getUses() { return uses; }
    @Override public float getSpeed() { return speed; }
    @Override public float getAttackDamageBonus() { return damageBonus; }
    @Override public int getLevel() { return level; }
    @Override public int getEnchantmentValue() { return enchantmentValue; }
    @Override public Ingredient getRepairIngredient() { return repairIngredient.get(); }
}
