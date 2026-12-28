package com.aoe2mod.building;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.List;

/**
 * Hitbox of a finished building: every EMPTY cell in the footprint (courtyard, hall, archway...) is filled with invisible barrier blocks,
 * so soldiers / villagers / mobs can't get in or walk through the building, and pathfinding treats the whole area as solid.
 * When the building core is broken, these barrier blocks are removed.
 */
public final class BuildingHitbox {
    private BuildingHitbox() {}

    /** setBlock flags: send to client (2) + no neighbour shape updates (16) to keep it light. */
    private static final int FLAGS = 2 | 16;

    /** Hitbox box (world coordinates): the footprint, from floor to roof. */
    public static AABB box(BlockPos core, Building b, Rotation r) { return BuildingPlacement.footprint(core, b, r); }
    public static AABB box(BlockPos core, Building b, String v, Rotation r) { return BuildingPlacement.footprint(core, b, v, r); }

    private static boolean fillable(BlockState s) {
        return s.isAir() || (s.canBeReplaced() && s.getFluidState().isEmpty());
    }

    /** Move every mob (not players) standing in the area outside, then fill the empty cells. Returns the number of blocks placed. */
    public static int seal(ServerLevel level, BlockPos core, Building b, Rotation r) { return seal(level, core, b, "", r); }

    public static int seal(ServerLevel level, BlockPos core, Building b, String v, Rotation r) {
        AABB box = box(core, b, v, r);
        List<LivingEntity> inside = level.getEntitiesOfClass(LivingEntity.class, box.inflate(0.05D), e -> !(e instanceof Player) && !e.isSpectator());
        for (LivingEntity e : inside) {
            BlockPos out = BuildingExits.exitFor(level, core, b.core);
            net.minecraft.world.entity.Entity body = e.getVehicle() != null ? e.getVehicle() : e;
            body.moveTo(out.getX() + 0.5D, out.getY(), out.getZ() + 0.5D, body.getYRot(), body.getXRot());
            body.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
        }
        int n = 0;
        BlockState barrier = Blocks.BARRIER.defaultBlockState();
        for (int lx = 0; lx < b.w(v); lx++) {
            for (int lz = 0; lz < b.d(v); lz++) {
                for (int ly = 0; ly < b.h(v); ly++) {
                    if (lx == b.w(v) / 2 && ly == 0 && lz == b.d(v) / 2) continue;          // core cell
                    BlockPos p = BuildingPlacement.worldPos(core, b, v, lx, ly, lz, r);
                    if (!level.hasChunkAt(p)) continue;
                    if (fillable(level.getBlockState(p))) {
                        level.setBlock(p, barrier, FLAGS);
                        n++;
                    }
                }
            }
        }
        return n;
    }

    /** Remove the barrier blocks in the footprint (when the building is broken). Returns the number removed. */
    public static int unseal(ServerLevel level, BlockPos core, Building b, Rotation r) { return unseal(level, core, b, "", r); }

    public static int unseal(ServerLevel level, BlockPos core, Building b, String v, Rotation r) {
        int n = 0;
        BlockState air = Blocks.AIR.defaultBlockState();
        for (int lx = 0; lx < b.w(v); lx++) {
            for (int lz = 0; lz < b.d(v); lz++) {
                for (int ly = 0; ly < b.h(v); ly++) {
                    BlockPos p = BuildingPlacement.worldPos(core, b, v, lx, ly, lz, r);
                    if (level.hasChunkAt(p) && level.getBlockState(p).is(Blocks.BARRIER)) {
                        level.setBlock(p, air, FLAGS);
                        n++;
                    }
                }
            }
        }
        return n;
    }
}
