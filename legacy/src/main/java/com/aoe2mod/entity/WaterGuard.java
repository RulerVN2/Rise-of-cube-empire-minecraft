package com.aoe2mod.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Land units may not step into water. Pathfinding blocks water (AoeUnitEntity.avoidWater) but partial paths,
 * archers backing off, being pushed, chasing targets... can still put a soldier in water.
 * <ul>
 *   <li>Ahead (~0.8 block along the movement) is water, or a bank dropping into water within 2 blocks: stop, drop the path so the goal goes around.</li>
 *   <li>If already in water (pushed, spawned): swim to shore; after 3 s still not out, move to the nearest dry ground.</li>
 * </ul>
 * Server side only. Mounted soldiers: the mount is handled too.
 */
public final class WaterGuard {
    private static final String WET = "aoe2_wet";

    private WaterGuard() {}

    public static void check(Mob m) {
        if (m.level().isClientSide) return;
        Entity root = m.getRootVehicle();
        Level level = m.level();
        if (root.isInWater() || root.isUnderWater()) {                       // in the water
            int wet = root.getPersistentData().getInt(WET) + 1;
            root.getPersistentData().putInt(WET, wet);
            if (wet > 60) {
                BlockPos dry = LeafGuard.findGround(level, root);
                if (dry != null) {
                    root.moveTo(dry.getX() + 0.5D, dry.getY(), dry.getZ() + 0.5D, root.getYRot(), root.getXRot());
                    root.setDeltaMovement(Vec3.ZERO);
                    root.fallDistance = 0.0F;
                    m.getNavigation().stop();
                }
                root.getPersistentData().putInt(WET, 0);
            }
            return;
        }
        if (root.getPersistentData().getInt(WET) != 0) root.getPersistentData().putInt(WET, 0);
        Vec3 v = root.getDeltaMovement();
        double hs = Math.sqrt(v.x * v.x + v.z * v.z);
        if (hs < 0.02D || !root.onGround()) return;
        double ax = root.getX() + v.x / hs * 0.8D, az = root.getZ() + v.z / hs * 0.8D;
        if (!waterAhead(level, ax, root.getY(), az)) return;
        root.setDeltaMovement(0.0D, v.y, 0.0D);                              // stop right at the water's edge
        m.getNavigation().stop();                                            // the goal finds a new path (water banned in pathfinding)
        m.getMoveControl().setWantedPosition(root.getX(), root.getY(), root.getZ(), 0.0D);
    }

    /** Column (x, z): from the feet down 2 blocks, true if the first non-air block is water. */
    private static boolean waterAhead(Level level, double x, double y, double z) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        int top = (int) Math.floor(y + 0.1D);
        for (int yy = top; yy >= top - 2; yy--) {
            p.set(Math.floor(x), yy, Math.floor(z));
            BlockState st = level.getBlockState(p);
            if (st.getFluidState().is(FluidTags.WATER)) return true;
            if (!st.getCollisionShape(level, p).isEmpty()) return false;     // solid ground: safe
        }
        return false;
    }
}
