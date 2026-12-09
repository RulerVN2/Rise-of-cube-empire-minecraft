package com.aoe2mod.network;

import com.aoe2mod.game.GloomZone;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** v815: night sources (x, z, radius) and the real server day time, sent every second (RoN time packet + building list). */
public final class GloomSync {
    private GloomSync() {}

    public record Msg(List<int[]> zones, long dayTime) {
        static void encode(Msg m, FriendlyByteBuf buf) {
            buf.writeVarInt(m.zones.size());
            for (int[] z : m.zones) { buf.writeInt(z[0]); buf.writeInt(z[1]); buf.writeVarInt(z[2]); }
            buf.writeLong(m.dayTime);
        }

        static Msg decode(FriendlyByteBuf buf) {
            int n = Math.min(buf.readVarInt(), 256);
            List<int[]> out = new ArrayList<>(n);
            for (int i = 0; i < n; i++) out.add(new int[]{buf.readInt(), buf.readInt(), buf.readVarInt()});
            return new Msg(out, buf.readLong());
        }

        static void handle(Msg m, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.aoe2mod.client.LocalNight.set(m.zones, m.dayTime)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** Server: gom vùng Gloom của người chơi/AI phe Horde rồi gửi cho mọi người. */
    public static void broadcast(MinecraftServer server) {
        ModNetwork.CHANNEL.send(PacketDistributor.ALL.noArg(), new Msg(GloomZone.sources(server), server.overworld().getDayTime()));
    }
}
