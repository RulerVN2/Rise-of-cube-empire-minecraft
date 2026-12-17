package com.solegendary.reignofnether.roce;

import com.solegendary.reignofnether.building.production.ProductionItem;
import com.solegendary.reignofnether.building.production.ProductionItems;
import com.solegendary.reignofnether.resources.ResourceCost;
import net.minecraft.client.Minecraft;

/** ROCE, client only: the cost a tooltip shows is the local player's real cost (War Depot, Light Packs, Rapid Training), not the static default. */
public final class RoceClientCost {
    private RoceClientCost() {}

    public static ResourceCost forDisplay(ResourceCost cost) {
        Minecraft mc = Minecraft.getInstance();
        if (cost == null || mc == null || mc.player == null) return cost;
        ProductionItem item = ProductionItems.byDefaultCost(cost);
        if (item == null) return cost;
        return RoceTech.adjustCost(item, cost, true, mc.player.getName().getString());
    }
}
