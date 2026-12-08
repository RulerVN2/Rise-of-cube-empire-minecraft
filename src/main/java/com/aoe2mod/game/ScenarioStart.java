package com.aoe2mod.game;

import com.aoe2mod.building.Building;
import com.aoe2mod.building.BuildingPlacement;
import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Điểm xuất phát của kịch bản, giống AoE2 Scenario Editor: công trình đặt sẵn trong editor được dựng xong ngay khi ván bắt đầu
 * (miễn phí, thuộc chủ của ô: người ngồi hoặc chủ ảo của ô không ai ngồi).
 */
public final class ScenarioStart {
    private ScenarioStart() {}

    /** Dựng mọi công trình đặt sẵn. Trả về các ô (1..8) đã có Town Center được dựng. */
    public static Set<Integer> placeBuildings(MinecraftServer server, ScenarioData sc) {
        Set<Integer> tcSlots = new HashSet<>();
        ServerLevel ow = server.overworld();
        for (ScenarioData.Placed p : sc.buildings) {
            if (!sc.activeSlot(p.slot)) {
                LogUtils.getLogger().warn("[aoe2] scenario: building {} of slot {} is disabled, skipping", p.building, p.slot);
                continue;
            }
            Building b = Building.byId(p.building);
            if (b == null) { LogUtils.getLogger().warn("[aoe2] scenario: unknown building '{}'", p.building); continue; }
            Rotation rot = Rotation.values()[Math.floorMod(p.rot, 4)];
            int reach = Math.max(b.width, b.depth) / 2 + 2;
            for (int cx = (p.x - reach) >> 4; cx <= (p.x + reach) >> 4; cx++)
                for (int cz = (p.z - reach) >> 4; cz <= (p.z + reach) >> 4; cz++) ow.getChunk(cx, cz);   // nạp đủ chunk quanh nền
            int y = ow.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, p.x, p.z);
            BlockPos origin = null;
            String why = "";
            for (int dy : new int[]{0, -1}) {
                BlockPos o = new BlockPos(p.x, y + dy, p.z);
                String r = BuildingPlacement.check(ow, o, b, com.aoe2mod.building.BuildingTemplate.variantOf(server, ScenarioData.ownerOf(server, p.slot)), rot);
                if (r == null) { origin = o; break; }
                if (dy == 0) why = r;
            }
            if (origin == null) {
                LogUtils.getLogger().warn("[aoe2] scenario: could not place {} of slot {} at ({}, {}): {}", p.building, p.slot, p.x, p.z, why);
                continue;
            }
            UUID owner = ScenarioData.ownerOf(server, p.slot);
            BuildingPlacement.buildInstantly(ow, origin, b, rot, owner, sc.player(p.slot).color.ordinal());
            if (b.core == com.aoe2mod.economy.AreaKind.TOWN_CENTER) tcSlots.add(p.slot);
        }
        return tcSlots;
    }

    /** Toạ độ đứng của người chơi để camera nhìn vào điểm bắt đầu của ô (lùi ra khỏi nền công trình). */
    public static int[] cameraSpot(ScenarioData.Player pl) {
        int back = switch (pl.startKind) { case "town_center" -> 8; case "building" -> 10; default -> 0; };
        return new int[]{pl.startX, pl.startZ + back};
    }
}
