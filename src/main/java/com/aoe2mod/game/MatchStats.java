package com.aoe2mod.game;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** v721: thống kê cả trận cho bảng tổng kết cuối trận (kiểu RoN MatchEndScreen). Chỉ giữ trong bộ nhớ, xóa khi bắt đầu ván mới. */
public final class MatchStats {
    private MatchStats() {}

    public static final class Row { public int buildings, units, military, resources; }

    private static final Map<UUID, Row> ROWS = new HashMap<>();

    public static synchronized Row row(UUID id) { return ROWS.computeIfAbsent(id, k -> new Row()); }
    public static synchronized Row peek(UUID id) { Row r = ROWS.get(id); return r == null ? new Row() : r; }
    public static synchronized void reset() { ROWS.clear(); }

    public static void building(UUID owner) { if (owner != null) synchronized (MatchStats.class) { row(owner).buildings++; } }
    public static void unit(UUID owner, String unitId) {
        if (owner == null) return;
        synchronized (MatchStats.class) { Row r = row(owner); r.units++; if (!"villager".equals(unitId)) r.military++; }
    }
    public static void resources(UUID owner, int amount) { if (owner != null && amount > 0) synchronized (MatchStats.class) { row(owner).resources += amount; } }
}
