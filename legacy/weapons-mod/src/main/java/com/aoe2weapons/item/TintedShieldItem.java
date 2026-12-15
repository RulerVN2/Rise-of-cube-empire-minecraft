package com.aoe2weapons.item;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.DyeableLeatherItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.ToolAction;
import net.minecraftforge.common.ToolActions;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.util.Lazy;

import java.util.function.Supplier;

/**
 * Khiên nhuộm được (mặt khiên đổi màu, viền kim loại/gỗ giữ nguyên).
 * Vẫn chặn đòn như khiên vanilla; rửa màu bằng cauldron có nước.
 */
public class TintedShieldItem extends Item implements DyeableLeatherItem, Equipable {
    private final int defaultColor;
    private final Lazy<Ingredient> repairIngredient;

    public TintedShieldItem(Properties properties, int defaultColor, Supplier<Ingredient> repairIngredient) {
        super(properties);
        this.defaultColor = defaultColor;
        this.repairIngredient = Lazy.of(repairIngredient);
    }

    @Override
    public int getColor(ItemStack stack) {
        CompoundTag display = stack.getTagElement("display");
        return display != null && display.contains("color", Tag.TAG_ANY_NUMERIC)
                ? display.getInt("color") : defaultColor;
    }

    // ShieldItem có getColor tĩnh trùng tên với DyeableLeatherItem nên không kế thừa được: tự cài hành vi chắn đòn.
    @Override public UseAnim getUseAnimation(ItemStack stack) { return UseAnim.BLOCK; }
    @Override public int getUseDuration(ItemStack stack) { return 72000; }
    @Override public EquipmentSlot getEquipmentSlot() { return EquipmentSlot.OFFHAND; }
    @Override public boolean canPerformAction(ItemStack stack, ToolAction action) { return ToolActions.DEFAULT_SHIELD_ACTIONS.contains(action); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
        return repairIngredient.get().test(repair) || super.isValidRepairItem(toRepair, repair);
    }
}
