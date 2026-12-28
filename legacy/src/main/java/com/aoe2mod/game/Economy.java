package com.aoe2mod.game;

import com.aoe2mod.economy.ResourceData;
import com.aoe2mod.economy.ResourceType;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.UUID;

/**
 * Economy by owner UUID: online players use {@link ResourceData}; unseated scenario slots' virtual owners use storage
 * in {@link ScenarioState} (no HUD, money from villager deposits, trigger give/take, or cheats).
 */
public final class Economy {
    private Economy() {}

    /** Virtual owners use storage in ScenarioState: unseated scenario slots, or AI players (AiPlayers). */
    public static boolean virtual(MinecraftServer server, UUID id) {
        return ScenarioData.isSynthetic(id) || com.aoe2mod.game.ai.AiPlayers.isAi(server, id);
    }

    public static boolean known(MinecraftServer server, UUID id) {
        return virtual(server, id) || server.getPlayerList().getPlayer(id) != null;
    }

    public static int get(MinecraftServer server, UUID id, ResourceType t) {
        if (virtual(server, id)) return ScenarioState.get(server).res(id)[t.ordinal()];
        ServerPlayer p = server.getPlayerList().getPlayer(id);
        return p == null ? 0 : ResourceData.get(p, t);
    }

    /** Add (or subtract if negative) resources; returns false if this owner has no storage (offline player). */
    public static boolean add(MinecraftServer server, UUID id, ResourceType t, int amount) {
        if (virtual(server, id)) {
            ScenarioState st = ScenarioState.get(server);
            int[] r = st.res(id);
            r[t.ordinal()] = (int) Math.max(0, Math.min(ResourceData.MAX, (long) r[t.ordinal()] + amount));
            st.setDirty();
            return true;
        }
        ServerPlayer p = server.getPlayerList().getPlayer(id);
        if (p == null) return false;
        ResourceData.add(p, t, amount);
        return true;
    }

    public static boolean has(MinecraftServer server, UUID id, int food, int wood, int gold, int stone) {
        return get(server, id, ResourceType.FOOD) >= food && get(server, id, ResourceType.WOOD) >= wood
                && get(server, id, ResourceType.GOLD) >= gold && get(server, id, ResourceType.STONE) >= stone;
    }

    /** Deduct the exact price if all 4 are enough; otherwise deduct nothing and return false. */
    public static boolean spend(MinecraftServer server, UUID id, int food, int wood, int gold, int stone) {
        if (!has(server, id, food, wood, gold, stone)) return false;
        add(server, id, ResourceType.FOOD, -food); add(server, id, ResourceType.WOOD, -wood);
        add(server, id, ResourceType.GOLD, -gold); add(server, id, ResourceType.STONE, -stone);
        return true;
    }
}
