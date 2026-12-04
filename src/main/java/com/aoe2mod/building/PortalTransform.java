package com.aoe2mod.building;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.block.OwnedBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.phys.AABB;

import java.util.UUID;

/**
 * v664 (như RoN): Nether xây một Portal trơn rồi chọn biến nó thành Military Portal (huấn luyện quân) hoặc Civilian Portal (chỗ ở).
 * Biến đổi tức thì: trả phần chênh giá, dỡ mẫu cũ, dựng mẫu mới ở cùng ô lõi và cùng hướng; vùng Nether của cổng giữ nguyên.
 */
public final class PortalTransform {
    private PortalTransform() {}

    public static boolean target(Building to) { return to == Building.PORTAL_MILITARY || to == Building.PORTAL_BLUE; }

    /** Giá biến đổi (gỗ, vàng) = giá công trình đích trừ giá Portal trơn. */
    public static int woodCost(Building to) { return Math.max(0, to.wood - Building.PORTAL_BASIC.wood); }
    public static int goldCost(Building to) { return Math.max(0, to.gold - Building.PORTAL_BASIC.gold); }

    /** null nếu thành công; ngược lại là mã lỗi ("bad", "nores"). */
    public static String apply(ServerLevel level, BlockPos core, UUID owner, Building to) {
        if (!target(to) || !(level.getBlockEntity(core) instanceof OwnedBlockEntity be) || be.getBuilding() != Building.PORTAL_BASIC
                || owner == null || !owner.equals(be.getOwner())) return "bad";
        if (!com.aoe2mod.game.Economy.spend(level.getServer(), owner, 0, woodCost(to), goldCost(to), 0)) return "nores";
        Rotation rot = be.getBuildingRot();
        AABB box = be.hitbox();
        if (box != null) {
            BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
            for (int x = (int) Math.floor(box.minX); x < box.maxX; x++)
                for (int y = (int) Math.floor(box.minY); y < box.maxY; y++)
                    for (int z = (int) Math.floor(box.minZ); z < box.maxZ; z++) {
                        p.set(x, y, z);
                        if (p.equals(core) || level.getBlockState(p).isAir()) continue;
                        level.setBlock(p, Blocks.AIR.defaultBlockState(), 2 | 16);
                    }
        }
        com.aoe2mod.game.NetherZone.retarget(level.getServer(), core, to);           // trước khi gỡ lõi: vùng không bị coi là đã mất cổng
        level.setBlock(core, Blocks.AIR.defaultBlockState(), 3);
        BuildingPlacement.buildInstantly(level, core, to, rot, owner, com.aoe2mod.civ.Owners.color(level.getServer(), owner).ordinal());
        level.playSound(null, core, SoundEvents.PORTAL_TRIGGER, SoundSource.BLOCKS, 0.6F, 1.4F);
        org.slf4j.LoggerFactory.getLogger("aoe2").info("[aoe2 {}] portal at {} transformed into {} (owner {})", Aoe2Mod.BUILD, core, to.id, owner);
        return null;
    }
}
