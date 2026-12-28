package com.aoe2weapons.item;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Pillager / Mounted Crossbowman crossbow: stronger bolts than a normal crossbow,
 * and may have a "cooldown" after each shot (Mounted Crossbowman fires slowly but hits hard).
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
        // Just fired (from loaded -> empty): apply the cooldown
        if (wasCharged && fireCooldown > 0 && !isCharged(result.getObject())) {
            player.getCooldowns().addCooldown(this, fireCooldown);
        }
        return result;
    }
}
