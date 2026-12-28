package com.aoe2mod.network;

import com.aoe2mod.client.CustomMapPreview;
import com.aoe2mod.game.MatchControl;
import com.aoe2mod.game.RtsMapData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.function.Supplier;

/**
 * v945: background image for the preview map in the Custom map lobby. The client only has chunks near the player so far starting points were black;
 * the server reads the save's region files (background thread), builds a 2-blocks-per-pixel image around the starting points and sends it once per player. The client draws it under real loaded chunks.
 */
public final class LobbyFill {
    private LobbyFill() {}

    public static final int SPAN = 640, PX = 320;

    private static volatile Data cache;
    private static boolean computing;
    private static final Set<UUID> SENT = new HashSet<>();

    private record Data(MinecraftServer server, int x0, int z0, byte[] rgb) {}

    public record Msg(int x0, int z0, int span, int px, byte[] rgb) {
        static void encode(Msg m, FriendlyByteBuf buf) {
            buf.writeInt(m.x0); buf.writeInt(m.z0); buf.writeVarInt(m.span); buf.writeVarInt(m.px);
            buf.writeByteArray(m.rgb);
        }

        static Msg decode(FriendlyByteBuf buf) {
            int x0 = buf.readInt(), z0 = buf.readInt(), span = buf.readVarInt(), px = buf.readVarInt();
            return new Msg(x0, z0, span, px, buf.readByteArray(1 << 20));
        }

        static void handle(Msg m, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.aoe2mod.client.ClientMatch.setFill(m.x0, m.z0, m.span, m.px, m.rgb)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** Called every ~2 s while the Custom map lobby is open. */
    public static void tick(MinecraftServer server) {
        RtsMapData rts = RtsMapData.get(server);
        if (rts == null || rts.starts.isEmpty()) return;
        Data d = cache;
        if (d != null && d.server != server) { reset(); d = null; }                 // world change (singleplayer into another save)
        if (d == null) {
            if (computing) return;
            computing = true;
            int x0 = Integer.MAX_VALUE, x1 = Integer.MIN_VALUE, z0 = Integer.MAX_VALUE, z1 = Integer.MIN_VALUE;
            for (int[] s : rts.starts.values()) { x0 = Math.min(x0, s[0]); x1 = Math.max(x1, s[0]); z0 = Math.min(z0, s[1]); z1 = Math.max(z1, s[1]); }
            final int ox = (x0 + x1) / 2 - SPAN / 2, oz = (z0 + z1) / 2 - SPAN / 2;
            final java.nio.file.Path world = server.getWorldPath(LevelResource.ROOT);
            java.util.concurrent.CompletableFuture.supplyAsync(() -> CustomMapPreview.renderWindow(world, ox, oz, SPAN, PX)).whenComplete((argb, err) -> server.execute(() -> {
                computing = false;
                byte[] rgb = new byte[PX * PX * 3];
                if (argb == null || err != null) { cache = new Data(server, ox, oz, new byte[0]); return; }    // unreadable: don't retry constantly
                for (int i = 0; i < PX * PX; i++) { rgb[i * 3] = (byte) (argb[i] >> 16); rgb[i * 3 + 1] = (byte) (argb[i] >> 8); rgb[i * 3 + 2] = (byte) argb[i]; }
                cache = new Data(server, ox, oz, rgb);
                SENT.clear();
            }));
            return;
        }
        if (d.rgb.length == 0) return;
        for (ServerPlayer p : server.getPlayerList().getPlayers())
            if (SENT.add(p.getUUID())) ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> p), new Msg(d.x0, d.z0, SPAN, PX, d.rgb));
    }

    /** New match / map change: rebuild the image next time. */
    public static void reset() { cache = null; SENT.clear(); }
}
