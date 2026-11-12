package com.aoe2mod.tech;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;

/** Cờ cheat của thế giới (hiện có "fast": huấn luyện, nghiên cứu và xây công trình nhanh gấp 20 lần). */
public class CheatData extends SavedData {
    private static final String NAME = "aoe2_cheat";
    public static final int FAST_FACTOR = 20;

    private boolean fast;
    private boolean aegis;

    public static CheatData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(CheatData::load, CheatData::new, NAME);
    }

    /** Hệ số tăng tốc: 1 bình thường, FAST_FACTOR khi bật cheat fast. */
    public static int speed(Level level) {
        return level.getServer() != null && get(level.getServer()).fast ? FAST_FACTOR : 1;
    }

    /** Cheat "aegis" (như AoE2): xây công trình, huấn luyện lính và nghiên cứu xong ngay lập tức. */
    public static boolean aegis(Level level) {
        return level.getServer() != null && get(level.getServer()).aegis;
    }

    public boolean isAegis() { return aegis; }

    public void setAegis(boolean aegis) {
        this.aegis = aegis;
        setDirty();
    }

    public boolean isFast() { return fast; }

    public void setFast(boolean fast) {
        this.fast = fast;
        setDirty();
    }

    private static CheatData load(CompoundTag tag) {
        CheatData d = new CheatData();
        d.fast = tag.getBoolean("Fast");
        d.aegis = tag.getBoolean("Aegis");
        return d;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putBoolean("Fast", fast);
        tag.putBoolean("Aegis", aegis);
        return tag;
    }
}
