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
 * Hitbox của công trình đã xây xong: mọi ô TRỐNG trong vùng chiếm (sân trong, sảnh, cửa vòm...) được lấp bằng khối barrier vô hình,
 * nên lính / dân / mob không thể chui vào hay đi xuyên qua công trình, và tìm đường (pathfinding) coi cả vùng như một khối đặc.
 * Khi lõi công trình bị phá, các khối barrier này được gỡ.
 */
public final class BuildingHitbox {
    private BuildingHitbox() {}

    /** Cờ setBlock: gửi cho client (2) + không cập nhật hình dạng hàng xóm (16) cho nhẹ. */
    private static final int FLAGS = 2 | 16;

    /** Khối hộp hitbox (toạ độ thế giới): vùng chiếm, từ nền tới đỉnh công trình. */
    public static AABB box(BlockPos core, Building b, Rotation r) { return BuildingPlacement.footprint(core, b, r); }
    public static AABB box(BlockPos core, Building b, String v, Rotation r) { return BuildingPlacement.footprint(core, b, v, r); }

    private static boolean fillable(BlockState s) {
        return s.isAir() || (s.canBeReplaced() && s.getFluidState().isEmpty());
    }

    /** Đưa mọi mob (không phải người chơi) đang đứng trong vùng ra ngoài rồi lấp các ô trống. Trả về số khối đã đặt. */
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
                    if (lx == b.w(v) / 2 && ly == 0 && lz == b.d(v) / 2) continue;          // ô lõi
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

    /** Gỡ các khối barrier trong vùng chiếm (khi công trình bị phá). Trả về số khối đã gỡ. */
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
