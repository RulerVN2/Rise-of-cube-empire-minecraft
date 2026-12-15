package com.aoe2mod.entity;

import com.aoe2mod.registry.ModEntities;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.level.Level;

/**
 * v676: mũi tên của lính. Là Arrow vanilla nhưng kiểu thực thể riêng với tầm đồng bộ 160 block: Arrow vanilla chỉ gửi cho client
 * trong 64 block quanh THÂN người chơi, mà camera RTS bay xa thân nên mũi tên ở nơi giao tranh không hiện ra (chỉ thấy lính chết).
 */
public class UnitArrow extends Arrow implements com.aoe2mod.event.ProjectileEvents.StuckAccess {
    @Override public boolean aoe2$inGround() { return this.inGround; }
    @Override public void aoe2$setInGround(boolean v) { this.inGround = v; }
    public UnitArrow(EntityType<? extends UnitArrow> type, Level level) {
        super(type, level);
    }

    /** v735 (như RoN): lính đứng trong / trên công trình của mình bắn thì tên bay xuyên công trình đó (cả server lẫn client, tránh tên client cắm vào tường). */
    @javax.annotation.Nullable public net.minecraft.world.phys.AABB originBox;
    private boolean originChecked;

    @Override
    public void tick() {
        if (!originChecked) { originChecked = true; originBox = com.aoe2mod.economy.AreaRegistry.boxAround(level(), position(), 1.0D); }
        super.tick();
        com.aoe2mod.event.ProjectileEvents.freeIfStuckInPassable(this, originBox);
        // v936 (RoN AbstractArrowMixin.tickDespawn): mũi tên của lính cắm đất quá 10 giây thì xoá (vanilla giữ 60 giây), để trận lớn không chất hàng trăm mũi tên gây giật
        if (!level().isClientSide() && this.inGround && ++groundTicks >= 200) discard();
    }

    private int groundTicks;

    public UnitArrow(Level level, LivingEntity shooter) {
        super(ModEntities.UNIT_ARROW.get(), level);
        this.setOwner(shooter);
        this.setPos(shooter.getX(), shooter.getEyeY() - 0.1D, shooter.getZ());
    }
}
