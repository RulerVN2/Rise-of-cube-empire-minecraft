package com.aoe2mod.entity;

import com.aoe2mod.registry.ModEntities;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.level.Level;

/**
 * v676: soldiers' arrows. A vanilla Arrow but its own entity type with 160-block tracking: vanilla arrows are only sent to clients
 * within 64 blocks of the player's BODY, while the RTS camera flies far from it so arrows at battles didn't show (only deaths).
 */
public class UnitArrow extends Arrow implements com.aoe2mod.event.ProjectileEvents.StuckAccess {
    @Override public boolean aoe2$inGround() { return this.inGround; }
    @Override public void aoe2$setInGround(boolean v) { this.inGround = v; }
    public UnitArrow(EntityType<? extends UnitArrow> type, Level level) {
        super(type, level);
    }

    /** v735 (like RoN): soldiers standing in / on own building shoot through it (server and client, so client arrows don't stick in walls). */
    @javax.annotation.Nullable public net.minecraft.world.phys.AABB originBox;
    private boolean originChecked;

    @Override
    public void tick() {
        if (!originChecked) { originChecked = true; originBox = com.aoe2mod.economy.AreaRegistry.boxAround(level(), position(), 1.0D); }
        super.tick();
        com.aoe2mod.event.ProjectileEvents.freeIfStuckInPassable(this, originBox);
        // v936 (RoN AbstractArrowMixin.tickDespawn): soldiers' arrows stuck in the ground are removed after 10 s (vanilla keeps 60), so big battles don't pile up hundreds and lag
        if (!level().isClientSide() && this.inGround && ++groundTicks >= 200) discard();
    }

    private int groundTicks;

    public UnitArrow(Level level, LivingEntity shooter) {
        super(ModEntities.UNIT_ARROW.get(), level);
        this.setOwner(shooter);
        this.setPos(shooter.getX(), shooter.getEyeY() - 0.1D, shooter.getZ());
    }
}
