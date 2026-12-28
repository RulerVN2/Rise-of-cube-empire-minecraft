package com.aoe2mod.play;

import com.aoe2mod.network.ModNetwork;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.network.PacketDistributor;

/** The world's play style, saved with world data (overworld). */
public class PlayStyleData extends SavedData {
    private static final String NAME = "aoe2_play_style";
    private PlayStyle style = PlayStyle.RTS;

    public static PlayStyleData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(PlayStyleData::load, PlayStyleData::new, NAME);
    }

    private static PlayStyleData load(CompoundTag tag) {
        PlayStyleData d = new PlayStyleData();
        d.style = PlayStyle.byOrdinal(tag.getInt("Style"));
        return d;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putInt("Style", style.ordinal());
        return tag;
    }

    public PlayStyle current() { return style; }

    /** The current play style, usable on server and client. */
    /** Creative is only free / requirement-free outside RTS mode; in RTS you still pay, have villagers build and are population capped. */
    public static boolean freeBuild(net.minecraft.world.entity.player.Player p) {
        return p.getAbilities().instabuild && current(p.level()) != PlayStyle.RTS;
    }

    public static PlayStyle current(Level level) {
        MinecraftServer server = level.getServer();
        return server != null ? get(server).style : PlayStyle.client;
    }

    public static void set(MinecraftServer server, PlayStyle style) {
        PlayStyleData d = get(server);
        d.style = style;
        d.setDirty();
        ModNetwork.CHANNEL.send(PacketDistributor.ALL.noArg(), new ModNetwork.SyncPlayStyle(style.ordinal()));
    }
}
