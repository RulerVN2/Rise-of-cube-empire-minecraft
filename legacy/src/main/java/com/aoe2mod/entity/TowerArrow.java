package com.aoe2mod.entity;

import com.aoe2mod.building.BuildingDefense;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.UUID;

/** Castle / tower arrows: vanilla Arrows with no shooter; only hit the building owner's enemies (and monsters), pass through friends / neutrals. */
public class TowerArrow extends Arrow implements com.aoe2mod.event.ProjectileEvents.StuckAccess {
    @Override public boolean aoe2$inGround() { return this.inGround; }
    @Override public void aoe2$setInGround(boolean v) { this.inGround = v; }
    @Nullable private UUID ownerPlayer;
    /** v287: the firing building's box; blocks inside don't stop the arrow (fired from the top of a tower / Castle, it may start inside roof / wall blocks). */
    @Nullable public net.minecraft.world.phys.AABB originBox;

    public TowerArrow(net.minecraft.world.entity.EntityType<? extends TowerArrow> type, Level level) {
        super(type, level);
    }

    public TowerArrow(Level level, double x, double y, double z, @Nullable UUID ownerPlayer, double damage) {
        super(com.aoe2mod.registry.ModEntities.TOWER_ARROW.get(), level);
        this.setPos(x, y, z);
        this.ownerPlayer = ownerPlayer;
        this.setBaseDamage(damage);
        this.pickup = AbstractArrow.Pickup.DISALLOWED;
    }

    /** v735: the client doesn't get originBox from the server, so finds it from the start point (same rule as server) so arrows don't stick in the firing building. */
    @Override
    public void tick() {
        if (originBox == null && !originChecked) { originChecked = true; originBox = com.aoe2mod.economy.AreaRegistry.boxAround(level(), position(), 1.0D); }
        super.tick();
        com.aoe2mod.event.ProjectileEvents.freeIfStuckInPassable(this, originBox);
    }
    private boolean originChecked;

    @Override
    protected boolean canHitEntity(Entity e) {
        if (level().isClientSide || level().getServer() == null) return false;
        return BuildingDefense.isFoe(level().getServer(), ownerPlayer, e) && super.canHitEntity(e);
    }

    /** v493 (AoE2 rule): tower / Castle arrows sticking in enemy buildings still do small damage (piercing armour, at least 10% of the base hit). */
    @Override
    protected void onHitBlock(net.minecraft.world.phys.BlockHitResult hit) {
        super.onHitBlock(hit);
        if (level() instanceof net.minecraft.server.level.ServerLevel sl && ownerPlayer != null)
            com.aoe2mod.building.BuildingHealth.damageAt(sl, hit.getLocation(), 0.6D, CHIP, ownerPlayer, com.aoe2mod.building.BuildingHealth.Hit.PIERCE);
    }

    /** Base damage of one arrow against buildings (before pierce armour). */
    public static final float CHIP = 1.0F;
}
