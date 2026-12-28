package com.aoe2mod.civ;

import com.aoe2mod.entity.AoeUnitEntity;
import com.aoe2mod.entity.VillagerUnit;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;

/** Put the player and their units in the vanilla team of their colour (names show in colour, PvP unchanged). */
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
        player.refreshDisplayName();                       // v447: chat names take the player's colour
        sb.addPlayerToTeam(player.getScoreboardName(), team(sb, c));
        for (var level : player.getServer().getAllLevels())
            for (Entity e : level.getAllEntities()) {
                boolean mine = (e instanceof AoeUnitEntity u && u.getOwnerUUID().filter(player.getUUID()::equals).isPresent())
                        || (e instanceof VillagerUnit v && v.getOwnerUUID().filter(player.getUUID()::equals).isPresent());
                if (mine) sb.addPlayerToTeam(e.getStringUUID(), team(sb, c));
            }
    }

    /** Called when a unit gets a new owner. */
    /** Units of a scenario slot with nobody seated: join that slot's colour team. */
    public static void joinColor(Entity unit, net.minecraft.server.MinecraftServer server, PlayerColor color) {
        Scoreboard sb = server.getScoreboard();
        sb.addPlayerToTeam(unit.getStringUUID(), team(sb, color));
    }

    public static void join(Entity unit, ServerPlayer owner) {
        Scoreboard sb = owner.getServer().getScoreboard();
        sb.addPlayerToTeam(unit.getStringUUID(), team(sb, CivData.getColor(owner)));
    }
}
