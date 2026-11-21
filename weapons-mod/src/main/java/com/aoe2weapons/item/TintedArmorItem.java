package com.aoe2weapons.item;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.DyeableArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Giáp nhuộm được (như giáp da): nhuộm bằng thuốc nhuộm trên bàn chế tạo,
 * rửa màu bằng cauldron có nước. Khi chưa nhuộm sẽ dùng màu mặc định của đơn vị.
 */
public class TintedArmorItem extends DyeableArmorItem {
    private final int defaultColor;

    public TintedArmorItem(ArmorMaterial material, ArmorItem.Type type, int defaultColor, Item.Properties props) {
        super(material, type, props);
        this.defaultColor = defaultColor;
    }

    @Override
    public int getColor(ItemStack stack) {
        CompoundTag display = stack.getTagElement("display");
        return display != null && display.contains("color", Tag.TAG_ANY_NUMERIC)
                ? display.getInt("color") : defaultColor;
    }
}
