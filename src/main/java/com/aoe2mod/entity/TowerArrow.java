package com.aoe2mod.entity;

import com.aoe2mod.building.BuildingDefense;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.UUID;

/** Mũi tên của Castle / tháp: là Arrow vanilla không có người bắn; chỉ trúng kẻ địch của chủ công trình (và quái vật), bay xuyên quân bạn / trung lập. */
public class TowerArrow extends Arrow implements com.aoe2mod.event.ProjectileEvents.StuckAccess {
    @Override public boolean aoe2$inGround() { return this.inGround; }
    @Override public void aoe2$setInGround(boolean v) { this.inGround = v; }
    @Nullable private UUID ownerPlayer;
    /** v287: hộp của công trình đã bắn; khối trong hộp này không chặn mũi tên (tên bắn từ đỉnh tháp / Castle, có thể bắt đầu bên trong khối mái / tường). */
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

    /** v735: client không nhận originBox từ server, nên tự dò từ điểm xuất phát (cùng luật với server) để mũi tên không dính vào chính công trình bắn. */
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

    /** v493 (luật AoE2): mũi tên tháp / Castle cắm vào công trình địch vẫn gây sát thương nhỏ (xuyên giáp, tối thiểu 10% đòn gốc). */
    @Override
    protected void onHitBlock(net.minecraft.world.phys.BlockHitResult hit) {
        super.onHitBlock(hit);
        if (level() instanceof net.minecraft.server.level.ServerLevel sl && ownerPlayer != null)
            com.aoe2mod.building.BuildingHealth.damageAt(sl, hit.getLocation(), 0.6D, CHIP, ownerPlayer, com.aoe2mod.building.BuildingHealth.Hit.PIERCE);
    }

    /** Sát thương gốc của một mũi tên lên công trình (trước giáp xuyên). */
    public static final float CHIP = 1.0F;
}
