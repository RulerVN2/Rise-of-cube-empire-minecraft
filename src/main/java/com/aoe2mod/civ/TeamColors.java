package com.aoe2mod.civ;

import com.aoe2mod.entity.AoeUnitEntity;
import com.aoe2mod.entity.VillagerUnit;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;

/** Đưa người chơi và đơn vị của họ vào team vanilla theo màu (tên hiện đúng màu, không đổi PvP). */
public final class TeamColors {
    private TeamColors() {}

    private static PlayerTeam team(Scoreboard sb, PlayerColor c) {
        PlayerTeam t = sb.getPlayerTeam(c.teamName());
        if (t == null) {
            t = sb.addPlayerTeam(c.teamName());
            t.setColor(c.chat);
        }
        return t;
    }

    public static void apply(ServerPlayer player) {
        Scoreboard sb = player.getServer().getScoreboard();
        PlayerColor c = CivData.getColor(player);
        player.refreshDisplayName();                       // v447: tên trong chat đổi sang đúng màu người chơi
        sb.addPlayerToTeam(player.getScoreboardName(), team(sb, c));
        for (var level : player.getServer().getAllLevels())
            for (Entity e : level.getAllEntities()) {
                boolean mine = (e instanceof AoeUnitEntity u && u.getOwnerUUID().filter(player.getUUID()::equals).isPresent())
                        || (e instanceof VillagerUnit v && v.getOwnerUUID().filter(player.getUUID()::equals).isPresent());
                if (mine) sb.addPlayerToTeam(e.getStringUUID(), team(sb, c));
            }
    }

    /** Gọi khi một đơn vị có chủ mới. */
    /** Đơn vị của ô kịch bản không có người ngồi: vào team màu của ô. */
    public static void joinColor(Entity unit, net.minecraft.server.MinecraftServer server, PlayerColor color) {
        Scoreboard sb = server.getScoreboard();
        sb.addPlayerToTeam(unit.getStringUUID(), team(sb, color));
    }

    public static void join(Entity unit, ServerPlayer owner) {
        Scoreboard sb = owner.getServer().getScoreboard();
        sb.addPlayerToTeam(unit.getStringUUID(), team(sb, CivData.getColor(owner)));
    }
}
