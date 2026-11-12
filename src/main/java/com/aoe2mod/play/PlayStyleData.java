package com.aoe2mod.play;

import com.aoe2mod.network.ModNetwork;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.network.PacketDistributor;

/** Cách chơi của thế giới, lưu cùng dữ liệu thế giới (overworld). */
public class PlayStyleData extends SavedData {
    private static final String NAME = "aoe2_play_style";
    private PlayStyle style = PlayStyle.ADVENTURE;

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

    /** Cách chơi hiện tại, dùng được ở cả server lẫn client. */
    /** Creative chỉ miễn phí / miễn điều kiện ngoài chế độ RTS; trong RTS vẫn phải trả tài nguyên, có dân làng xây, và bị giới hạn dân số. */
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
