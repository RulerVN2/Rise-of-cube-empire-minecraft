package com.aoe2mod.civ;

import com.aoe2mod.diplomacy.DiplomacyData;
import com.aoe2mod.economy.AreaKind;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Team bonus (like AoE2): civ X's bonus applies to the civ X player THEMSELF and all their true allies
 * (lobby team = both sides set ALLY, see DiplomacyData.allied). Server side only.
 * <ul>
 *   <li>Britons: Archery Range 20% faster. Byzantines: Monastery 20% faster. Celts: Siege Workshop 20% faster. Goths: Barracks 20% faster.</li>
 *   <li>Chinese: farms +10% food (farmers work 10% faster).</li>
 * </ul>
 * Civs of offline players come from a cache (updated when they choose a civ / log in / are looked up while online).
 */
public final class TeamBonus {
    private static final Map<UUID, String> LAST = new HashMap<>();

    private TeamBonus() {}

    public static void remember(UUID id, @Nullable String civ) {
        if (civ != null) LAST.put(id, civ);
    }

    @Nullable
    public static String civOf(MinecraftServer server, UUID id) {
        ServerPlayer p = server.getPlayerList().getPlayer(id);
        if (p != null) {
            Civ c = CivData.getCiv(p);
            if (c != null) { LAST.put(id, c.id); return c.id; }
        }
        com.aoe2mod.game.ai.AiPlayers.Entry ai = com.aoe2mod.game.ai.AiPlayers.entry(server, id);      // AI player
        if (ai != null && !ai.civ.isEmpty()) return ai.civ;
        return LAST.get(id);
    }

    /** `player` currently has civ `civId`'s team bonus (being that civ, or having an ally of that civ). */
    public static boolean has(MinecraftServer server, @Nullable UUID player, String civId) {
        if (player == null) return false;
        if (civId.equals(civOf(server, player))) return true;
        DiplomacyData dip = DiplomacyData.get(server);
        for (UUID ally : dip.allies(player)) if (civId.equals(civOf(server, ally))) return true;
        return false;
    }

    /** Civ with the team bonus "this building trains 20% faster" for building type `kind`; null if none. */
    @Nullable
    public static String fasterBuildingCiv(AreaKind kind) {
        return switch (kind) {
            case SIEGE_WORKSHOP -> "celts";
            case BARRACKS -> "goths";
            default -> null;
        };
    }
}
