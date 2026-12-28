package com.aoe2weapons.item;

import net.minecraft.world.item.BowItem;

/** The bow of Archers / Cavalry Archers. Its arrow damage factor is added in CombatEvents. */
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
