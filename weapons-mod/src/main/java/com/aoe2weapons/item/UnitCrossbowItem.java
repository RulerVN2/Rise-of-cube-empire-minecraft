package com.aoe2weapons.item;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Nỏ của Crossbowman / Mounted Crossbowman: mũi tên mạnh hơn nỏ thường,
 * và có thể có thời gian "hồi" sau mỗi phát bắn (Mounted Crossbowman bắn chậm nhưng đau).
 */
public class UnitCrossbowItem extends CrossbowItem implements RangedBoost {
    private final double damageMultiplier;
    private final int fireCooldown;

    public UnitCrossbowItem(Properties properties, double damageMultiplier, int fireCooldownTicks) {
        super(properties);
        this.damageMultiplier = damageMultiplier;
        this.fireCooldown = fireCooldownTicks;
    }

    @Override
    public double getArrowDamageMultiplier() {
        return damageMultiplier;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        boolean wasCharged = isCharged(player.getItemInHand(hand));
        InteractionResultHolder<ItemStack> result = super.use(level, player, hand);
        // Vừa bắn xong (từ có đạn -> hết đạn): áp thời gian hồi
        if (wasCharged && fireCooldown > 0 && !isCharged(result.getObject())) {
            player.getCooldowns().addCooldown(this, fireCooldown);
        }
        return result;
    }
}
