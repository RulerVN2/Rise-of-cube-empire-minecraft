package com.aoe2mod.tech;

import com.aoe2mod.civ.TeamColors;
import com.aoe2mod.entity.AoeUnitEntity;
import com.aoe2mod.registry.ModEntities;
import com.aoe2mod.unit.UnitType;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.animal.horse.AbstractHorse;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Đổi lính cũ thành lính đời mới khi nghiên cứu xong nâng cấp (giữ chủ, lệnh, thế đứng, tỉ lệ máu). */
public final class UnitUpgrades {
    private UnitUpgrades() {}

    /** Mọi lính `from` của `owner` đang nạp ở mọi chiều không gian được nâng thành đời hiện tại. */
    public static int convertAll(MinecraftServer server, UUID owner, String from) {
        String target = Techs.resolve(PlayerTechData.get(server).techs(owner), from);
        if (target.equals(from)) return 0;
        int n = 0;
        for (ServerLevel level : server.getAllLevels()) {
            List<AoeUnitEntity> found = new ArrayList<>();
            for (Entity e : level.getAllEntities()) {
                if (e instanceof AoeUnitEntity u && u.isAlive() && u.getUnit().id.equals(from)
                        && u.getOwnerUUID().map(owner::equals).orElse(false)) found.add(u);
            }
            for (AoeUnitEntity u : found) if (replace(u, UnitType.byId(target)) != null) n++;
        }
        return n;
    }

    /** Áp lại chỉ số công nghệ Blacksmith cho mọi lính của `owner` đang nạp (sau khi nghiên cứu xong). */
    public static void refreshAll(MinecraftServer server, UUID owner) {
        for (ServerLevel level : server.getAllLevels()) {
            for (Entity e : level.getAllEntities()) {
                if (e instanceof AoeUnitEntity u && u.isAlive() && u.getOwnerUUID().map(owner::equals).orElse(false)) u.refreshSmith();
                else if (e instanceof com.aoe2mod.entity.VillagerUnit v && v.isAlive() && v.getOwnerUUID().map(owner::equals).orElse(false)) v.refreshEcon();
            }
        }
    }

    /** Thay `old` bằng một lính mới thuộc loại `to`, cùng chỗ đứng và trạng thái. */
    public static AoeUnitEntity replace(AoeUnitEntity old, UnitType to) {
        if (!(old.level() instanceof ServerLevel level) || !old.isAlive() || old.getUnit() == to) return null;
        AoeUnitEntity neu = ModEntities.UNITS.get(to).get().create(level);
        if (neu == null) return null;
        neu.moveTo(old.getX(), old.getY(), old.getZ(), old.getYRot(), old.getXRot());
        neu.inheritFrom(old);
        neu.finalizeSpawn(level, level.getCurrentDifficultyAt(old.blockPosition()), MobSpawnType.MOB_SUMMONED, null, null);
        Entity vehicle = old.getVehicle();
        old.stopRiding();
        if (vehicle instanceof AbstractHorse) vehicle.discard();     // kỵ binh cũ để lại ngựa: bỏ ngựa cũ
        old.discard();
        level.addFreshEntity(neu);
        neu.getOwnerUUID().ifPresent(id -> {
            ServerPlayer sp = level.getServer().getPlayerList().getPlayer(id);
            if (sp != null) TeamColors.join(neu, sp);
            else if (com.aoe2mod.game.ai.AiPlayers.isAi(level.getServer(), id)) TeamColors.joinColor(neu, level.getServer(), com.aoe2mod.civ.Owners.color(level.getServer(), id));   // người chơi máy
        });
        return neu;
    }
}
