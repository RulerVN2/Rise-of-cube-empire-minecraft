package com.aoe2mod.market;

import com.aoe2mod.economy.ResourceData;
import com.aoe2mod.economy.ResourceType;
import com.aoe2mod.tech.PlayerTechData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * AoE2-style Market: base prices of food/wood/stone (gold fixed 100) PER player.
 * Buying 100 costs base*(1+fee) gold, selling 100 gives base*(1-fee) gold (base fee 30%, Guilds lowers to 15%).
 * Each buy base +3, each sell base -3 (limits 20..9999); price drifts back to 100 (the drift numbers are our own design, unverified).
 * Tribute: send 100 of a resource to another player, who receives (100 - fee%); Coinage lowers 30→20%, Banking →10% (unverified).
 */
public class MarketData extends SavedData {
    private static final String NAME = "aoe2_market";
    public static final int LOT = 100;
    public static final int STEP = 3;
    public static final int MIN_PRICE = 20, MAX_PRICE = 9999;
    public static final int DRIFT_TICKS = 300;                  // every 15 s the base price drifts 1 toward 100

    private final Map<UUID, int[]> prices = new HashMap<>();   // [food, wood, stone]

    public static MarketData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(MarketData::load, MarketData::new, NAME);
    }

    private static int idx(ResourceType t) {
        return switch (t) { case FOOD -> 0; case WOOD -> 1; case STONE -> 2; default -> -1; };
    }

    private int[] entry(UUID id) { return prices.computeIfAbsent(id, k -> new int[]{100, 100, 100}); }

    /** Base price (gold per 100). Gold always 100. */
    public int base(UUID id, ResourceType t) {
        int i = idx(t);
        return i < 0 ? 100 : entry(id)[i];
    }

    public static int tradeFee(MinecraftServer server, UUID id) {
        return PlayerTechData.get(server).has(id, "guilds") ? 15 : 30;
    }

    public static int tributeFee(MinecraftServer server, UUID id) {
        PlayerTechData d = PlayerTechData.get(server);
        return d.has(id, "banking") ? 10 : d.has(id, "coinage") ? 20 : 30;
    }

    public static int buyPrice(int base, int fee) { return (int) Math.ceil(base * (100 + fee) / 100.0D); }
    public static int sellPrice(int base, int fee) { return (int) Math.floor(base * (100 - fee) / 100.0D); }

    /** Drift toward 100; returns true if any price changed. */
    public boolean drift() {
        boolean changed = false;
        for (int[] p : prices.values()) {
            for (int i = 0; i < 3; i++) {
                if (p[i] > 100) { p[i]--; changed = true; }
                else if (p[i] < 100) { p[i]++; changed = true; }
            }
        }
        if (changed) setDirty();
        return changed;
    }

    // ------------------------------------------------------------------ client command: "mkt:b:food", "mkt:s:wood", "mkt:t:gold:Name"
    /** Handle a market command; returns the error's lang key or null on success. */
    @Nullable
    public static String handle(ServerPlayer p, String order) {
        String[] a = order.split(":", 4);
        if (a.length < 3) return "message.aoe2.market.bad";
        ResourceType t = ResourceType.byKey(a[2]);
        if (t == null) return "message.aoe2.market.bad";
        MinecraftServer server = p.server;
        UUID id = p.getUUID();
        switch (a[1]) {
            case "b" -> {
                if (t == ResourceType.GOLD) return "message.aoe2.market.bad";
                MarketData d = get(server);
                int cost = buyPrice(d.base(id, t), tradeFee(server, id));
                if (!ResourceData.spend(p, 0, 0, cost, 0)) return "message.aoe2.market.no_gold";
                ResourceData.add(p, t, LOT);
                d.shift(id, t, STEP);
            }
            case "s" -> {
                if (t == ResourceType.GOLD) return "message.aoe2.market.bad";
                MarketData d = get(server);
                int gain = sellPrice(d.base(id, t), tradeFee(server, id));
                if (ResourceData.get(p, t) < LOT) return "message.aoe2.market.no_res";
                ResourceData.add(p, t, -LOT);
                ResourceData.add(p, ResourceType.GOLD, gain);
                d.shift(id, t, -STEP);
            }
            default -> { return "message.aoe2.market.bad"; }
        }
        return null;
    }

    /** v565: Market removed, so tribute no longer requires one (always true). */
    public static boolean hasMarket(ServerPlayer p) { return true; }

    /** Tribute 100 resources from `p` to `to` (no Market needed; fixed 30% fee). Returns the error's lang key or null. */
    @Nullable
    public static String tribute(ServerPlayer p, ServerPlayer to, ResourceType t) {
        if (to == null || to == p) return "message.aoe2.market.no_target";
        if (!hasMarket(p)) return "message.aoe2.market.need_market";
        if (ResourceData.get(p, t) < LOT) return "message.aoe2.market.no_res";
        int fee = tributeFee(p.server, p.getUUID());
        int got = LOT * (100 - fee) / 100;
        ResourceData.add(p, t, -LOT);
        ResourceData.add(to, t, got);
        p.displayClientMessage(Component.translatable("message.aoe2.market.tribute_sent", LOT, Component.translatable("gui.aoe2.res." + t.key()), to.getName()), true);
        to.displayClientMessage(Component.translatable("message.aoe2.market.tribute_got", got, Component.translatable("gui.aoe2.res." + t.key()), p.getName()), false);
        return null;
    }

    private void shift(UUID id, ResourceType t, int delta) {
        int i = idx(t);
        if (i < 0) return;
        int[] p = entry(id);
        p[i] = Math.max(MIN_PRICE, Math.min(MAX_PRICE, p[i] + delta));
        setDirty();
    }

    // ------------------------------------------------------------------ save
    @Override
    public CompoundTag save(CompoundTag tag) {
        CompoundTag all = new CompoundTag();
        for (Map.Entry<UUID, int[]> e : prices.entrySet()) all.putIntArray(e.getKey().toString(), e.getValue());
        tag.put("prices", all);
        return tag;
    }

    public static MarketData load(CompoundTag tag) {
        MarketData d = new MarketData();
        CompoundTag all = tag.getCompound("prices");
        for (String k : all.getAllKeys()) {
            int[] v = all.getIntArray(k);
            if (v.length == 3) {
                try { d.prices.put(UUID.fromString(k), v); } catch (IllegalArgumentException ignored) {}
            }
        }
        return d;
    }
}
