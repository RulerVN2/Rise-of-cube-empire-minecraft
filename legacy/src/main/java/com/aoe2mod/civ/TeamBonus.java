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
 * Bonus đồng đội (như AoE2): bonus của civ X có hiệu lực cho CHÍNH người chơi civ X và mọi đồng minh thật sự của họ
 * (đội trong phòng chờ = hai bên cùng đặt ALLY, xem DiplomacyData.allied). Chỉ chạy phía server.
 * <ul>
 *   <li>Britons: Archery Range nhanh hơn 20%. Byzantines: Monastery nhanh hơn 20%. Celts: Siege Workshop nhanh hơn 20%. Goths: Barracks nhanh hơn 20%.</li>
 *   <li>Chinese: ruộng +10% thức ăn (thợ làm ruộng làm nhanh hơn 10%).</li>
 * </ul>
 * Civ của người đang offline lấy từ bộ nhớ đệm (cập nhật mỗi lần họ chọn civ / đăng nhập / được tra cứu lúc online).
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
        com.aoe2mod.game.ai.AiPlayers.Entry ai = com.aoe2mod.game.ai.AiPlayers.entry(server, id);      // người chơi máy
        if (ai != null && !ai.civ.isEmpty()) return ai.civ;
        return LAST.get(id);
    }

    /** `player` đang hưởng bonus đồng đội của civ `civId` (chính mình là civ đó, hoặc có đồng minh là civ đó). */
    public static boolean has(MinecraftServer server, @Nullable UUID player, String civId) {
        if (player == null) return false;
        if (civId.equals(civOf(server, player))) return true;
        DiplomacyData dip = DiplomacyData.get(server);
        for (UUID ally : dip.allies(player)) if (civId.equals(civOf(server, ally))) return true;
        return false;
    }

    /** Civ có bonus đồng đội "toà này huấn luyện nhanh hơn 20%" cho loại công trình `kind`; null nếu không có. */
    @Nullable
    public static String fasterBuildingCiv(AreaKind kind) {
        return switch (kind) {
            case SIEGE_WORKSHOP -> "celts";
            case BARRACKS -> "goths";
            default -> null;
        };
    }
}
