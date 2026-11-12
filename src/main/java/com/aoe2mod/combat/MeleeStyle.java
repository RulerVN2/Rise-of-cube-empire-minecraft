package com.aoe2mod.combat;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/**
 * Kiểu đòn cận chiến suy ra từ vật cầm tay chính (dùng chung cho server và client):
 * "sword" (chém ngang, quét nhiều mục tiêu), "heavy" (rìu / chùy / đao: bổ từ trên xuống, quét nhiều mục tiêu),
 * "spear" (thương / đinh ba: đâm thẳng), "other" (còn lại: vung tay vanilla).
 */
public final class MeleeStyle {
    private MeleeStyle() {}

    public static String kind(Entity src) {
        if (!(src instanceof LivingEntity le)) return "other";
        ItemStack st = le.getMainHandItem();
        if (st.isEmpty()) return "other";
        String id = BuiltInRegistries.ITEM.getKey(st.getItem()).getPath();
        if (id.contains("spear") || id.contains("pike") || id.contains("lance") || id.contains("javelin")) return "spear";
        if (id.contains("axe") || id.contains("mace") || id.contains("scimitar") || id.contains("halberd")) return "heavy";
        if (id.contains("sword") || id.contains("katana") || id.contains("highlander") || id.contains("knight")) return "sword";
        return "other";
    }
}
