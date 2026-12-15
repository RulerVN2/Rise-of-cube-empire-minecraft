package com.aoe2mod.diplomacy;

import com.aoe2mod.entity.AoeUnitEntity;
import com.aoe2mod.entity.TradeCartEntity;
import com.aoe2mod.entity.VillagerUnit;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.saveddata.SavedData;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Quan hệ ngoại giao giữa người chơi, lưu cùng thế giới. Mỗi người chơi A đặt thái độ của MÌNH với B (mặc định NEUTRAL: không tự đánh nhau,
 * giống hành vi trước đây).
 * <ul>
 *   <li>ENEMY: lính của A ở thế Aggressive tự tìm đánh lính / dân / người chơi của B trong tầm 10 block.</li>
 *   <li>ALLY: chỉ có hiệu lực khi CẢ HAI cùng đặt ALLY với nhau (tránh bị lợi dụng): lính không đánh nhau, không làm đau nhau.</li>
 * </ul>
 */
public class DiplomacyData extends SavedData {
    private static final String NAME = "aoe2_diplomacy";

    private final Map<UUID, Map<UUID, Stance>> stances = new HashMap<>();

    public static DiplomacyData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(DiplomacyData::load, DiplomacyData::new, NAME);
    }

    public Stance stance(UUID from, UUID to) {
        Map<UUID, Stance> m = stances.get(from);
        Stance s = m == null ? null : m.get(to);
        return s == null ? Stance.NEUTRAL : s;
    }

    public void set(UUID from, UUID to, Stance s) {
        if (from.equals(to)) return;
        Map<UUID, Stance> m = stances.computeIfAbsent(from, k -> new HashMap<>());
        if (s == Stance.NEUTRAL) m.remove(to); else m.put(to, s);
        setDirty();
    }

    /** Mọi đồng minh thật sự (hai bên cùng đặt ALLY) của `id`. */
    public java.util.List<UUID> allies(UUID id) {
        java.util.List<UUID> out = new java.util.ArrayList<>();
        Map<UUID, Stance> m = stances.get(id);
        if (m == null) return out;
        for (Map.Entry<UUID, Stance> e : m.entrySet()) if (e.getValue() == Stance.ALLY && allied(id, e.getKey())) out.add(e.getKey());
        return out;
    }

    /** /aoe2 newgame: xóa mọi quan hệ (về Neutral). */
    public void clearAll() {
        stances.clear();
        setDirty();
    }

    /** Đồng minh thật sự: cả hai cùng đặt ALLY. */
    public boolean allied(UUID a, UUID b) { return stance(a, b) == Stance.ALLY && stance(b, a) == Stance.ALLY; }

    // ------------------------------------------------------------------ tiện ích cho thực thể
    /** UUID người chơi sở hữu thực thể (người chơi thì chính nó; lính / dân / xe buôn thì chủ); null nếu không có chủ. */
    @Nullable
    public static UUID ownerOf(Entity e) {
        if (e instanceof Player p) return p.getUUID();
        if (e instanceof AoeUnitEntity u) return u.getOwnerUUID().orElse(null);
        if (e instanceof VillagerUnit v) return v.getOwnerUUID().orElse(null);
        if (e instanceof TradeCartEntity c) return c.getOwnerUUID().orElse(null);
        return null;
    }

    /** `self` (có chủ) và `other` là đồng minh thật sự (khác chủ). Chỉ chạy phía server. */
    public static boolean alliedTo(Entity self, @Nullable UUID selfOwner, Entity other) {
        if (selfOwner == null || self.level().isClientSide || self.getServer() == null) return false;
        UUID oo = ownerOf(other);
        return oo != null && !oo.equals(selfOwner) && get(self.getServer()).allied(selfOwner, oo);
    }

    /** `other` thuộc người chơi mà chủ của `self` đã đặt là kẻ thù. Chỉ chạy phía server. */
    public static boolean enemyOf(Entity self, @Nullable UUID selfOwner, Entity other) {
        if (selfOwner == null || self.level().isClientSide || self.getServer() == null) return false;
        UUID oo = ownerOf(other);
        return oo != null && !oo.equals(selfOwner) && get(self.getServer()).stance(selfOwner, oo) == Stance.ENEMY;
    }

    // ------------------------------------------------------------------ lưu
    @Override
    public CompoundTag save(CompoundTag tag) {
        CompoundTag all = new CompoundTag();
        for (Map.Entry<UUID, Map<UUID, Stance>> e : stances.entrySet()) {
            CompoundTag m = new CompoundTag();
            for (Map.Entry<UUID, Stance> s : e.getValue().entrySet()) m.putInt(s.getKey().toString(), s.getValue().ordinal());
            all.put(e.getKey().toString(), m);
        }
        tag.put("stances", all);
        return tag;
    }

    public static DiplomacyData load(CompoundTag tag) {
        DiplomacyData d = new DiplomacyData();
        CompoundTag all = tag.getCompound("stances");
        for (String k : all.getAllKeys()) {
            try {
                UUID from = UUID.fromString(k);
                CompoundTag m = all.getCompound(k);
                for (String t : m.getAllKeys()) d.set(from, UUID.fromString(t), Stance.byOrdinal(m.getInt(t)));
            } catch (IllegalArgumentException ignored) {}
        }
        d.setDirty(false);
        return d;
    }
}
