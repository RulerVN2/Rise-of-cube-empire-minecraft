package com.solegendary.reignofnether.roce;

import com.solegendary.reignofnether.ReignOfNether;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.Ingredient;

/** ROCE armour ported from the old mod: dyeable sets that only give the unit its look (stats come from the unit's armour attribute). */
public final class RoceArmor {
    private RoceArmor() {}

    public enum Material implements ArmorMaterial {
        /** old mod v583: Immersive Armors "heavy" set for the Zombie Brute (The Horde). Defence 8 in total (was 16, which with the unit's own 5 gave 80% melee reduction): about 50% now. */
        ZOMBIE_BRUTE("zombie_brute", 16, new int[]{2, 3, 2, 1}, 11, SoundEvents.ARMOR_EQUIP_IRON, 0x4F6B3A);

        private static final int[] BASE_DURABILITY = {11, 16, 15, 13};
        private final String name; private final int mult; private final int[] defense; private final int ench; private final SoundEvent sound; private final int color;

        Material(String name, int mult, int[] defense, int ench, SoundEvent sound, int color) {
            this.name = name; this.mult = mult; this.defense = defense; this.ench = ench; this.sound = sound; this.color = color;
        }
        public int defaultColor() { return color; }
        @Override public int getDurabilityForType(ArmorItem.Type t) { return BASE_DURABILITY[t.ordinal()] * mult; }
        @Override public int getDefenseForType(ArmorItem.Type t) { return defense[t.ordinal()]; }
        @Override public int getEnchantmentValue() { return ench; }
        @Override public SoundEvent getEquipSound() { return sound; }
        @Override public Ingredient getRepairIngredient() { return Ingredient.of(Items.IRON_INGOT); }
        @Override public String getName() { return ReignOfNether.MOD_ID + ":" + name; }
        @Override public float getToughness() { return 0.0F; }
        @Override public float getKnockbackResistance() { return 0.0F; }
    }

    /** dyeable armour that shows its unit colour until dyed */
    public static class Tinted extends DyeableArmorItem {
        private final int defaultColor;
        public Tinted(Material m, ArmorItem.Type type) {
            super(m, type, new Item.Properties());
            this.defaultColor = m.defaultColor();
        }
        @Override public int getColor(ItemStack stack) {
            CompoundTag display = stack.getTagElement("display");
            return display != null && display.contains("color", Tag.TAG_ANY_NUMERIC) ? display.getInt("color") : defaultColor;
        }
    }
}
