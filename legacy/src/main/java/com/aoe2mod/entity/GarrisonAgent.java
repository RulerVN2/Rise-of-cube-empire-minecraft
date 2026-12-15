package com.aoe2mod.entity;

import net.minecraft.core.BlockPos;

import javax.annotation.Nullable;

/** Đơn vị nhận được lệnh đồn trú: đi vào công trình (lõi core) hoặc lên xe ram (id thực thể). Xem GarrisonGoal. */
public interface GarrisonAgent {
    @Nullable BlockPos garrisonCore();

    /** Id thực thể xe ram cần lên, -1 nếu không có. */
    int garrisonRam();

    /** Quá tickCount này mà chưa vào được thì bỏ lệnh. */
    int garrisonUntil();

    /** Đặt lệnh (core = null và ramId = -1 để hủy). */
    void orderGarrison(@Nullable BlockPos core, int ramId, int untilTick);
}
