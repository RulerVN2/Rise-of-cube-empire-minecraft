package com.aoe2weapons.item;

import net.minecraft.world.item.BowItem;

/** Cung của Archer / Cavalry Archer. Hệ số sát thương mũi tên được cộng thêm trong CombatEvents. */
public class ArcherBowItem extends BowItem implements RangedBoost {
    private final double damageMultiplier;

    public ArcherBowItem(Properties properties, double damageMultiplier) {
        super(properties);
        this.damageMultiplier = damageMultiplier;
    }

    @Override
    public double getArrowDamageMultiplier() {
        return damageMultiplier;
    }

    @Override
    public int getEnchantmentValue() {
        return 12;
    }
}
