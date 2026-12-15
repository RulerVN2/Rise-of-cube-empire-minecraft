package com.aoe2mod.economy;

import com.aoe2mod.network.ModNetwork;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/**
 * Số dư tài nguyên của từng người chơi, lưu trong persistent data (sống sót qua chết / đăng nhập lại).
 * Mọi thay đổi đi qua class này để tự đồng bộ lên HUD của client.
 */
public final class ResourceData {
    private static final String KEY = "aoe2_resources";
    public static final int MAX = 1_000_000;

    private ResourceData() {}

    private static CompoundTag root(Player player) {
        CompoundTag persistent = player.getPersistentData();
        if (!persistent.contains(Player.PERSISTED_NBT_TAG, 10)) persistent.put(Player.PERSISTED_NBT_TAG, new CompoundTag());
        CompoundTag data = persistent.getCompound(Player.PERSISTED_NBT_TAG);
        if (!data.contains(KEY, 10)) data.put(KEY, new CompoundTag());
        return data.getCompound(KEY);
    }

    public static int get(Player player, ResourceType type) {
        return root(player).getInt(type.key());
    }

    public static int[] getAll(Player player) {
        int[] values = new int[ResourceType.values().length];
        for (ResourceType t : ResourceType.values()) values[t.ordinal()] = get(player, t);
        return values;
    }

    public static void set(Player player, ResourceType type, int amount) {
        root(player).putInt(type.key(), Math.max(0, Math.min(MAX, amount)));
        sync(player);
    }

    public static void add(Player player, ResourceType type, int amount) {
        if (amount == 0) return;
        set(player, type, (int) Math.min(MAX, (long) get(player, type) + amount));
    }

    public static boolean has(Player player, int food, int wood, int gold, int stone) {
        return get(player, ResourceType.FOOD) >= food && get(player, ResourceType.WOOD) >= wood
                && get(player, ResourceType.GOLD) >= gold && get(player, ResourceType.STONE) >= stone;
    }

    /** Trừ đúng giá nếu đủ cả 4 loại; trả về false (không trừ gì) nếu thiếu. */
    public static boolean spend(Player player, int food, int wood, int gold, int stone) {
        if (!has(player, food, wood, gold, stone)) return false;
        CompoundTag r = root(player);
        r.putInt("food", r.getInt("food") - food);
        r.putInt("wood", r.getInt("wood") - wood);
        r.putInt("gold", r.getInt("gold") - gold);
        r.putInt("stone", r.getInt("stone") - stone);
        sync(player);
        return true;
    }

    public static void copy(Player from, Player to) {
        to.getPersistentData();
        root(to).merge(root(from));
    }

    public static void sync(Player player) {
        if (player instanceof ServerPlayer sp) ModNetwork.syncResources(sp, getAll(sp));
    }
}
