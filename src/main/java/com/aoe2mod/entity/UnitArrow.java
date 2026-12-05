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
public class UnitArrow extends Arrow {
    public UnitArrow(EntityType<? extends UnitArrow> type, Level level) {
        super(type, level);
    }

    public UnitArrow(Level level, LivingEntity shooter) {
        super(ModEntities.UNIT_ARROW.get(), level);
        this.setOwner(shooter);
        this.setPos(shooter.getX(), shooter.getEyeY() - 0.1D, shooter.getZ());
    }
}
