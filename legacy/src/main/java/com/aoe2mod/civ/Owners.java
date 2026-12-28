package com.aoe2mod.civ;

import com.aoe2mod.game.ai.AiPlayers;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import javax.annotation.Nullable;
import java.util.UUID;

/** Civ / colour of an owner by UUID: online player (CivData), AI player (AiPlayers), or last remembered civ (TeamBonus). */
public final class Owners {
    private Owners() {}

    @Nullable
    public static Civ civ(@Nullable MinecraftServer server, @Nullable UUID id) {
        if (server == null || id == null) return null;
        ServerPlayer p = server.getPlayerList().getPlayer(id);
        if (p != null) return CivData.getCiv(p);
        AiPlayers.Entry ai = AiPlayers.entry(server, id);
        if (ai != null) return Civ.byId(ai.civ);
        return null;
    }

    public static PlayerColor color(MinecraftServer server, UUID id) {
        ServerPlayer p = server.getPlayerList().getPlayer(id);
        if (p != null) return CivData.getColor(p);
        AiPlayers.Entry ai = AiPlayers.entry(server, id);
        return PlayerColor.byOrdinal(ai == null ? 0 : ai.color);
    }

    /** Like CivData.allows but by UUID: unknown civ means everything. */
    public static boolean allows(MinecraftServer server, UUID id, String thing) {
        Civ c = civ(server, id);
        return c == null || c.has(thing);
    }
}
