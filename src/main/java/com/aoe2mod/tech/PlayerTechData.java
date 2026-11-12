package com.aoe2mod.tech;

import com.aoe2mod.economy.AreaRegistry;
import com.aoe2mod.network.ModNetwork;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.network.PacketDistributor;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Age, công nghệ đã nghiên cứu và số công trình đang có của từng người chơi (lưu cùng thế giới). */
public class PlayerTechData extends SavedData {
    private static final String NAME = "aoe2_tech";

    private static class Entry {
        int age;
        final Set<String> techs = new HashSet<>();
    }

    private final Map<UUID, Entry> map = new HashMap<>();

    public static PlayerTechData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(PlayerTechData::load, PlayerTechData::new, NAME);
    }

    private Entry entry(UUID id) { return map.computeIfAbsent(id, k -> new Entry()); }

    public int age(UUID id) { return entry(id).age; }

    public boolean has(UUID id, String tech) { return entry(id).techs.contains(tech); }

    public Set<String> techs(UUID id) { return Collections.unmodifiableSet(entry(id).techs); }

    // ---- thay đổi (đều đồng bộ cho người chơi nếu đang online)
    public static void setAge(MinecraftServer server, UUID id, int age) {
        PlayerTechData d = get(server);
        d.entry(id).age = Math.max(0, Math.min(Age.values().length - 1, age));
        d.setDirty();
        sync(server, id);
    }

    public static void addTech(MinecraftServer server, UUID id, String tech) {
        PlayerTechData d = get(server);
        d.entry(id).techs.add(tech);
        d.setDirty();
        sync(server, id);
    }

    /** Hoàn thành một công nghệ: lên Age thì đặt Age, nâng cấp thì thêm vào danh sách. */
    public static void complete(MinecraftServer server, UUID id, Tech tech) {
        if (tech.isAge()) setAge(server, id, tech.toAge());
        else addTech(server, id, tech.id());
    }

    public static void clear(MinecraftServer server, UUID id) {
        PlayerTechData d = get(server);
        Entry e = d.entry(id);
        e.age = 0;
        e.techs.clear();
        d.setDirty();
        sync(server, id);
    }

    public static void sync(MinecraftServer server, UUID id) {
        ServerPlayer p = server.getPlayerList().getPlayer(id);
        if (p != null) sync(p);
    }

    /** ";franks,mongols": bonus đồng đội tầm nhìn đang hưởng (bản thân hoặc đồng minh là civ đó). Cập nhật mỗi lần sync. */
    private static String teamSuffix(ServerPlayer player) {
        StringBuilder sb = new StringBuilder();
        for (String c : new String[]{"franks", "mongols", "vikings"})
            if (com.aoe2mod.civ.TeamBonus.has(player.server, player.getUUID(), c)) sb.append(sb.length() == 0 ? ";" : ",").append(c);
        return sb.toString();
    }

    public static void sync(ServerPlayer player) {
        PlayerTechData d = get(player.server);
        Entry e = d.entry(player.getUUID());
        StringBuilder b = new StringBuilder();
        AreaRegistry.countByOwner(player.serverLevel(), player.getUUID()).forEach((k, v) -> b.append(k).append(':').append(v).append(','));
        ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                new ModNetwork.SyncTech(e.age, String.join(",", e.techs), b.toString(),
                        java.util.Optional.ofNullable(com.aoe2mod.civ.CivData.getCiv(player)).map(c -> c.id).orElse("") + teamSuffix(player)));
    }

    // ---- lưu trữ
    private static PlayerTechData load(CompoundTag tag) {
        PlayerTechData d = new PlayerTechData();
        for (Tag t : tag.getList("Players", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) t;
            if (!c.hasUUID("Id")) continue;
            Entry e = d.entry(c.getUUID("Id"));
            e.age = c.getInt("Age");
            for (Tag s : c.getList("Techs", Tag.TAG_STRING)) e.techs.add(s.getAsString());
        }
        return d;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        map.forEach((id, e) -> {
            CompoundTag c = new CompoundTag();
            c.putUUID("Id", id);
            c.putInt("Age", e.age);
            ListTag ts = new ListTag();
            for (String s : e.techs) ts.add(StringTag.valueOf(s));
            c.put("Techs", ts);
            list.add(c);
        });
        tag.put("Players", list);
        return tag;
    }
}
