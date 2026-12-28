package com.aoe2weapons.item;

import com.aoe2weapons.WeaponsMod;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.util.Lazy;

import java.util.function.Supplier;

/**
 * Each unit's armour material. The name "aoe2:<name>" makes Forge find the texture at
 * assets/aoe2/textures/models/armor/<name>_layer_1.png (+ _overlay) and _layer_2.png (+ _overlay).
 * defaultColor is the undyed colour (the AoE2 player colour).
 */
public enum ModArmorMaterials implements ArmorMaterial {
    //  name            dura  defense {helmet, chest, legs, boots}  ench  sound                             color     repair
    MILITIA("militia", 10, new int[]{2, 4, 3, 1}, 9, SoundEvents.ARMOR_EQUIP_CHAIN, 0x3D63B8,
            () -> Ingredient.of(Items.IRON_INGOT)),
    MAN_AT_ARMS("man_at_arms", 13, new int[]{2, 5, 4, 2}, 10, SoundEvents.ARMOR_EQUIP_CHAIN, 0xB83D3D,
            () -> Ingredient.of(Items.IRON_INGOT)),
    LONG_SWORDSMAN("long_swordsman", 15, new int[]{3, 6, 4, 2}, 11, SoundEvents.ARMOR_EQUIP_CHAIN, 0xE08A2E,
            () -> Ingredient.of(Items.IRON_INGOT)),
    SPEARMAN("spearman", 10, new int[]{1, 4, 3, 1}, 9, SoundEvents.ARMOR_EQUIP_LEATHER, 0x3DA04A,
            () -> Ingredient.of(Items.LEATHER)),
    PIKEMAN("pikeman", 12, new int[]{2, 4, 3, 2}, 10, SoundEvents.ARMOR_EQUIP_CHAIN, 0x1F8F7A,
            () -> Ingredient.of(Items.LEATHER)),
    PILLAGER("pillager", 9, new int[]{1, 3, 3, 1}, 12, SoundEvents.ARMOR_EQUIP_LEATHER, 0x8FA82E,
            () -> Ingredient.of(Items.LEATHER)),
    ARCHER("archer", 7, new int[]{1, 2, 2, 1}, 12, SoundEvents.ARMOR_EQUIP_LEATHER, 0xD6B83A,
            () -> Ingredient.of(Items.LEATHER)),
    SKIRMISHER("skirmisher", 7, new int[]{1, 3, 2, 1}, 12, SoundEvents.ARMOR_EQUIP_LEATHER, 0x3AB8C4,
            () -> Ingredient.of(Items.LEATHER)),
    ELITE_SKIRMISHER("elite_skirmisher", 9, new int[]{1, 3, 2, 2}, 12, SoundEvents.ARMOR_EQUIP_LEATHER, 0xC24E9A,
            () -> Ingredient.of(Items.LEATHER)),
    CAVALRY_ARCHER("cavalry_archer", 8, new int[]{1, 3, 2, 1}, 11, SoundEvents.ARMOR_EQUIP_LEATHER, 0xA8472E,
            () -> Ingredient.of(Items.LEATHER)),
    MOUNTED_CROSSBOWMAN("mounted_crossbowman", 11, new int[]{2, 4, 3, 1}, 11, SoundEvents.ARMOR_EQUIP_CHAIN, 0x2F72C8,
            () -> Ingredient.of(Items.LEATHER)),
    SCOUT_CAVALRY("scout_cavalry", 9, new int[]{1, 3, 3, 1}, 11, SoundEvents.ARMOR_EQUIP_LEATHER, 0x8B4DB8,
            () -> Ingredient.of(Items.LEATHER)),
    KNIGHT("knight", 16, new int[]{3, 6, 5, 2}, 11, SoundEvents.ARMOR_EQUIP_IRON, 0x4B3F9A,
            () -> Ingredient.of(Items.IRON_INGOT)),
    ZOMBIE_BRUTE("zombie_brute", 16, new int[]{3, 6, 5, 2}, 11, SoundEvents.ARMOR_EQUIP_IRON, 0x4F6B3A,
            () -> Ingredient.of(Items.IRON_INGOT)),
    CAMEL_RIDER("camel_rider", 11, new int[]{2, 4, 3, 1}, 11, SoundEvents.ARMOR_EQUIP_CHAIN, 0xD9A441,
            () -> Ingredient.of(Items.LEATHER)),
    STEPPE_LANCER("steppe_lancer", 9, new int[]{1, 3, 2, 1}, 11, SoundEvents.ARMOR_EQUIP_LEATHER, 0x8B2F3C,
            () -> Ingredient.of(Items.LEATHER)),
    // Imperial Age (Barracks)
    TWO_HANDED_SWORDSMAN("two_handed_swordsman", 18, new int[]{3, 7, 5, 2}, 11, SoundEvents.ARMOR_EQUIP_IRON, 0xC8531F,
            () -> Ingredient.of(Items.IRON_INGOT)),
    CHAMPION("champion", 22, new int[]{4, 8, 6, 3}, 12, SoundEvents.ARMOR_EQUIP_IRON, 0x8E2A6B,
            () -> Ingredient.of(Items.IRON_INGOT)),
    HIGHLANDER("highlander", 21, new int[]{3, 7, 5, 3}, 12, SoundEvents.ARMOR_EQUIP_IRON, 0xA83232,
            () -> Ingredient.of(Items.IRON_INGOT)),
    HALBERDIER("halberdier", 16, new int[]{3, 6, 5, 2}, 10, SoundEvents.ARMOR_EQUIP_CHAIN, 0x137A68,
            () -> Ingredient.of(Items.IRON_INGOT)),
    // Imperial Age (Archery Range)
    ARBALESTER("arbalester", 13, new int[]{2, 5, 4, 2}, 12, SoundEvents.ARMOR_EQUIP_CHAIN, 0x5E8A2B,
            () -> Ingredient.of(Items.IRON_INGOT)),
    HEAVY_CAVALRY_ARCHER("heavy_cavalry_archer", 12, new int[]{2, 5, 3, 2}, 11, SoundEvents.ARMOR_EQUIP_CHAIN, 0x7E2A1C,
            () -> Ingredient.of(Items.IRON_INGOT)),
    HUO_HU_GUNNER("huo_hu_gunner", 10, new int[]{1, 3, 2, 1}, 11, SoundEvents.ARMOR_EQUIP_LEATHER, 0xC0392B,
            () -> Ingredient.of(Items.LEATHER)),
    ASHIGARU("ashigaru", 10, new int[]{2, 4, 3, 1}, 11, SoundEvents.ARMOR_EQUIP_LEATHER, 0x3A3F4B,
            () -> Ingredient.of(Items.LEATHER)),
    ROCKET_SOLDIER("rocket_soldier", 10, new int[]{2, 4, 3, 1}, 11, SoundEvents.ARMOR_EQUIP_LEATHER, 0x4A5568,
            () -> Ingredient.of(Items.LEATHER)),
    // Castle (unique units)
    LONGBOWMAN("longbowman", 8, new int[]{1, 3, 2, 1}, 12, SoundEvents.ARMOR_EQUIP_LEATHER, 0x2F56A6,
            () -> Ingredient.of(Items.LEATHER)),
    ELITE_LONGBOWMAN("elite_longbowman", 12, new int[]{2, 5, 3, 2}, 12, SoundEvents.ARMOR_EQUIP_CHAIN, 0x2B4C9E,
            () -> Ingredient.of(Items.IRON_INGOT)),
    THROWING_AXEMAN("throwing_axeman", 14, new int[]{2, 5, 4, 2}, 11, SoundEvents.ARMOR_EQUIP_LEATHER, 0x2B4C9E,
            () -> Ingredient.of(Items.LEATHER)),
    ELITE_THROWING_AXEMAN("elite_throwing_axeman", 18, new int[]{3, 6, 5, 2}, 11, SoundEvents.ARMOR_EQUIP_CHAIN, 0x1F3A8A,
            () -> Ingredient.of(Items.IRON_INGOT)),
    WOAD_RAIDER("woad_raider", 12, new int[]{1, 3, 2, 1}, 11, SoundEvents.ARMOR_EQUIP_LEATHER, 0x2E8B57,
            () -> Ingredient.of(Items.LEATHER)),
    ELITE_WOAD_RAIDER("elite_woad_raider", 16, new int[]{2, 4, 3, 2}, 11, SoundEvents.ARMOR_EQUIP_LEATHER, 0x1F6B40,
            () -> Ingredient.of(Items.IRON_INGOT)),
    WAR_ENGINEER("war_engineer", 8, new int[]{1, 2, 2, 1}, 10, SoundEvents.ARMOR_EQUIP_LEATHER, 0xC0392B,
            () -> Ingredient.of(Items.LEATHER)),
    VARANGIAN_GUARD("varangian_guard", 16, new int[]{3, 5, 4, 2}, 10, SoundEvents.ARMOR_EQUIP_CHAIN, 0x2C5AA6,
            () -> Ingredient.of(Items.IRON_INGOT)),
    ELITE_VARANGIAN_GUARD("elite_varangian_guard", 20, new int[]{3, 6, 5, 2}, 12, SoundEvents.ARMOR_EQUIP_CHAIN, 0x1B3F85,
            () -> Ingredient.of(Items.IRON_INGOT)),
    RAIDER("raider", 10, new int[]{1, 3, 2, 1}, 10, SoundEvents.ARMOR_EQUIP_CHAIN, 0x8B6B4A,
            () -> Ingredient.of(Items.IRON_INGOT)),
    AXE_RAIDER("axe_raider", 13, new int[]{2, 4, 3, 1}, 10, SoundEvents.ARMOR_EQUIP_CHAIN, 0x7A5C3C,
            () -> Ingredient.of(Items.IRON_INGOT)),
    BEARDED_AXEMAN("bearded_axeman", 16, new int[]{2, 5, 3, 2}, 10, SoundEvents.ARMOR_EQUIP_CHAIN, 0x5E7A5A,
            () -> Ingredient.of(Items.IRON_INGOT)),
    GREAT_AXEMAN("great_axeman", 19, new int[]{3, 5, 4, 2}, 10, SoundEvents.ARMOR_EQUIP_CHAIN, 0x3E6E64,
            () -> Ingredient.of(Items.IRON_INGOT)),
    HIRDMAN("hirdman", 22, new int[]{3, 6, 5, 2}, 10, SoundEvents.ARMOR_EQUIP_CHAIN, 0x2F7F6F,
            () -> Ingredient.of(Items.IRON_INGOT)),
    WATCHMAN("watchman", 12, new int[]{1, 3, 2, 1}, 10, SoundEvents.ARMOR_EQUIP_CHAIN, 0x3B6FB5,
            () -> Ingredient.of(Items.IRON_INGOT)),
    ELITE_WATCHMAN("elite_watchman", 17, new int[]{2, 5, 3, 2}, 10, SoundEvents.ARMOR_EQUIP_CHAIN, 0x2A4F94,
            () -> Ingredient.of(Items.IRON_INGOT)),
    NORSE_BOWMAN("norse_bowman", 8, new int[]{1, 2, 2, 1}, 12, SoundEvents.ARMOR_EQUIP_LEATHER, 0x9C7A3C,
            () -> Ingredient.of(Items.LEATHER)),
    HIRD_BOWMAN("hird_bowman", 11, new int[]{2, 4, 3, 1}, 12, SoundEvents.ARMOR_EQUIP_LEATHER, 0x6E8A4A,
            () -> Ingredient.of(Items.LEATHER)),
    MARKSMAN_OF_THE_HIRD("marksman_of_the_hird", 14, new int[]{2, 5, 3, 2}, 12, SoundEvents.ARMOR_EQUIP_LEATHER, 0x2F7F6F,
            () -> Ingredient.of(Items.LEATHER)),
    BERSERK("berserk", 14, new int[]{1, 3, 2, 1}, 10, SoundEvents.ARMOR_EQUIP_LEATHER, 0x8E2A2A,
            () -> Ingredient.of(Items.LEATHER)),
    ELITE_BERSERK("elite_berserk", 17, new int[]{2, 4, 3, 2}, 10, SoundEvents.ARMOR_EQUIP_LEATHER, 0x6A1717,
            () -> Ingredient.of(Items.LEATHER)),
    HUSKARL("huskarl", 17, new int[]{3, 6, 5, 2}, 10, SoundEvents.ARMOR_EQUIP_IRON, 0x2F5FAE,
            () -> Ingredient.of(Items.IRON_INGOT)),
    ELITE_HUSKARL("elite_huskarl", 22, new int[]{3, 7, 6, 3}, 12, SoundEvents.ARMOR_EQUIP_IRON, 0x1B3F85,
            () -> Ingredient.of(Items.IRON_INGOT)),
    NINJA("ninja", 11, new int[]{1, 3, 2, 1}, 11, SoundEvents.ARMOR_EQUIP_LEATHER, 0x2B3A55,
            () -> Ingredient.of(Items.LEATHER)),
    ELITE_NINJA("elite_ninja", 15, new int[]{2, 4, 3, 1}, 12, SoundEvents.ARMOR_EQUIP_CHAIN, 0x1C2438,
            () -> Ingredient.of(Items.IRON_INGOT)),
    SAMURAI("samurai", 16, new int[]{3, 6, 5, 2}, 11, SoundEvents.ARMOR_EQUIP_IRON, 0xA3202F,
            () -> Ingredient.of(Items.IRON_INGOT)),
    ELITE_SAMURAI("elite_samurai", 21, new int[]{3, 7, 6, 3}, 12, SoundEvents.ARMOR_EQUIP_IRON, 0x7E1624,
            () -> Ingredient.of(Items.IRON_INGOT)),
    FIRE_LANCER("fire_lancer", 14, new int[]{2, 5, 4, 1}, 10, SoundEvents.ARMOR_EQUIP_CHAIN, 0x2A5C9E,
            () -> Ingredient.of(Items.IRON_INGOT)),
    ELITE_FIRE_LANCER("elite_fire_lancer", 18, new int[]{3, 6, 5, 2}, 11, SoundEvents.ARMOR_EQUIP_IRON, 0x1B3F7A,
            () -> Ingredient.of(Items.IRON_INGOT)),
    CHU_KO_NU("chu_ko_nu", 12, new int[]{2, 4, 3, 1}, 11, SoundEvents.ARMOR_EQUIP_LEATHER, 0xC0392B,
            () -> Ingredient.of(Items.LEATHER)),
    ELITE_CHU_KO_NU("elite_chu_ko_nu", 16, new int[]{2, 5, 4, 2}, 11, SoundEvents.ARMOR_EQUIP_CHAIN, 0x8E1F14,
            () -> Ingredient.of(Items.IRON_INGOT)),
    CATAPHRACT("cataphract", 20, new int[]{3, 7, 5, 3}, 11, SoundEvents.ARMOR_EQUIP_IRON, 0x2B4C9E,
            () -> Ingredient.of(Items.IRON_INGOT)),
    ELITE_CATAPHRACT("elite_cataphract", 25, new int[]{4, 8, 6, 3}, 12, SoundEvents.ARMOR_EQUIP_IRON, 0x1F3A8A,
            () -> Ingredient.of(Items.IRON_INGOT)),
    MANGUDAI("mangudai", 11, new int[]{2, 4, 3, 2}, 11, SoundEvents.ARMOR_EQUIP_LEATHER, 0x2F6FB5,
            () -> Ingredient.of(Items.LEATHER)),
    ELITE_MANGUDAI("elite_mangudai", 15, new int[]{3, 6, 4, 2}, 12, SoundEvents.ARMOR_EQUIP_CHAIN, 0x23468F,
            () -> Ingredient.of(Items.IRON_INGOT)),
    LIGHT_CAVALRY("light_cavalry", 10, new int[]{2, 4, 3, 1}, 11, SoundEvents.ARMOR_EQUIP_LEATHER, 0x3A6EC0,
            () -> Ingredient.of(Items.LEATHER)),
    // Imperial Age (Stable)
    CAVALIER("cavalier", 20, new int[]{3, 7, 5, 2}, 12, SoundEvents.ARMOR_EQUIP_IRON, 0x3B5BAA,
            () -> Ingredient.of(Items.IRON_INGOT)),
    SMOKE_BOMBER("smoke_bomber", 15, new int[]{3, 6, 4, 2}, 12, SoundEvents.ARMOR_EQUIP_CHAIN, 0x7A2E2E,
            () -> Ingredient.of(Items.IRON_INGOT)),
    CARNYX_PLAYER("carnyx_player", 12, new int[]{2, 5, 4, 2}, 11, SoundEvents.ARMOR_EQUIP_LEATHER, 0x2E8B57,
            () -> Ingredient.of(Items.LEATHER)),
    ORIFLAMME_BEARER("oriflamme_bearer", 15, new int[]{2, 5, 4, 2}, 12, SoundEvents.ARMOR_EQUIP_CHAIN, 0xB02A2A,
            () -> Ingredient.of(Items.IRON_INGOT)),
    TAIKO_DRUMMER("taiko_drummer", 10, new int[]{1, 3, 2, 1}, 11, SoundEvents.ARMOR_EQUIP_LEATHER, 0x1F2A52,
            () -> Ingredient.of(Items.LEATHER)),
    ROYAL_SAIONES("royal_saiones", 10, new int[]{2, 4, 3, 1}, 11, SoundEvents.ARMOR_EQUIP_LEATHER, 0xAA2A2A,
            () -> Ingredient.of(Items.LEATHER)),
    SCARA("scara", 16, new int[]{3, 6, 5, 2}, 11, SoundEvents.ARMOR_EQUIP_CHAIN, 0x2A4FA0,
            () -> Ingredient.of(Items.IRON_INGOT)),
    PALADIN("paladin", 24, new int[]{4, 8, 6, 3}, 12, SoundEvents.ARMOR_EQUIP_IRON, 0x1F3A8A,
            () -> Ingredient.of(Items.IRON_INGOT)),
    HUSSAR("hussar", 11, new int[]{2, 4, 3, 2}, 11, SoundEvents.ARMOR_EQUIP_LEATHER, 0x2F9E8F,
            () -> Ingredient.of(Items.LEATHER)),
    HEAVY_CAMEL_RIDER("heavy_camel_rider", 15, new int[]{3, 6, 4, 2}, 11, SoundEvents.ARMOR_EQUIP_CHAIN, 0xB5651D,
            () -> Ingredient.of(Items.LEATHER)),
    ELITE_STEPPE_LANCER("elite_steppe_lancer", 12, new int[]{2, 5, 3, 2}, 11, SoundEvents.ARMOR_EQUIP_CHAIN, 0xB0283A,
            () -> Ingredient.of(Items.LEATHER));

    /** Base durability in order {helmet, chestplate, leggings, boots} (like vanilla). */
    private static final int[] BASE_DURABILITY = {11, 16, 15, 13};

    private final String name;
    private final int durabilityMultiplier;
    private final int[] defense;
    private final int enchantmentValue;
    private final SoundEvent equipSound;
    private final int defaultColor;
    private final Lazy<Ingredient> repairIngredient;

    ModArmorMaterials(String name, int durabilityMultiplier, int[] defense, int enchantmentValue,
                      SoundEvent equipSound, int defaultColor, Supplier<Ingredient> repairIngredient) {
        this.name = name;
        this.durabilityMultiplier = durabilityMultiplier;
        this.defense = defense;
        this.enchantmentValue = enchantmentValue;
        this.equipSound = equipSound;
        this.defaultColor = defaultColor;
        this.repairIngredient = Lazy.of(repairIngredient);
    }

    public int getDefaultColor() { return defaultColor; }

    @Override public int getDurabilityForType(ArmorItem.Type type) { return BASE_DURABILITY[type.ordinal()] * durabilityMultiplier; }
    @Override public int getDefenseForType(ArmorItem.Type type) { return defense[type.ordinal()]; }
    @Override public int getEnchantmentValue() { return enchantmentValue; }
    @Override public SoundEvent getEquipSound() { return equipSound; }
    @Override public Ingredient getRepairIngredient() { return repairIngredient.get(); }
    @Override public String getName() { return WeaponsMod.MODID + ":" + name; }
    @Override public float getToughness() { return 0.0F; }
    @Override public float getKnockbackResistance() { return 0.0F; }
}
