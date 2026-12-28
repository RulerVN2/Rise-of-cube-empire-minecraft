package com.aoe2mod.entity;

import net.minecraft.core.BlockPos;

import javax.annotation.Nullable;

/** A unit ordered to garrison: enter a building (core) or board a ram (entity id). See GarrisonGoal. */
public interface GarrisonAgent {
    @Nullable BlockPos garrisonCore();

    /** Id of the ram entity to board, -1 if none. */
    int garrisonRam();

    /** Past this tickCount without getting in, drop the order. */
    int garrisonUntil();

    /** Set the order (core = null and ramId = -1 to cancel). */
    void orderGarrison(@Nullable BlockPos core, int ramId, int untilTick);
}
