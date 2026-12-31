package com.solegendary.reignofnether.building.production;

import com.solegendary.reignofnether.building.buildings.placements.ProductionPlacement;

public class ActiveProduction {
    public boolean completed;
    public float ticksLeft;
    public ProductionItem item;
    /** server side: what was actually charged, so cancelling refunds exactly that even if a discount (War Depot...) has come or gone since */
    public com.solegendary.reignofnether.resources.ResourceCost paid;
    /** ROCE: ordered by a campaign trigger: costs nothing and needs no housing */
    public boolean scripted;
    /** ROCE: what a scripted unit is told once trained, or null */
    public java.util.function.Consumer<net.minecraft.world.entity.Entity> orders;
    public ActiveProduction(ProductionItem item, boolean isClientside, String ownerName) {
        this.item = item;
        this.ticksLeft = item.getCost(isClientside, ownerName).ticks;
    }

    public void complete(ProductionPlacement placement) {
        this.item.recordScore(placement);
        this.item.onComplete.accept(placement.getLevel(), placement);
        this.completed = true;
    }
}
