package com.solegendary.reignofnether.sandbox;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.List;
import java.util.function.Supplier;

/** ROCE: what a running test shows on screen: the objectives and the countdown. Small, so it can be sent every second. */
public class TriggerHudPacket {
    /** @param header a heading; otherwise an objective, done or still open */
    public record Objective(boolean header, boolean done, boolean onScreen, String brief, String text) {}

    private final List<Objective> objectives;
    private final int seconds;
    private final String label;
    private final List<String> locked;          // what this player may not produce

    public TriggerHudPacket(List<Objective> objectives, int seconds, String label, List<String> locked) {
        this.locked = locked;
        this.objectives = objectives;
        this.seconds = seconds;
        this.label = label;
    }

    public TriggerHudPacket(FriendlyByteBuf buf) {
        objectives = buf.readList(b -> new Objective(b.readBoolean(), b.readBoolean(), b.readBoolean(), b.readUtf(512), b.readUtf(512)));
        seconds = buf.readVarInt();
        label = buf.readUtf(512);
        locked = buf.readList(b -> b.readUtf(256));
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeCollection(objectives, (b, o) -> {
            b.writeBoolean(o.header);
            b.writeBoolean(o.done);
            b.writeBoolean(o.onScreen);
            b.writeUtf(o.brief, 512);
            b.writeUtf(o.text, 512);
        });
        buf.writeVarInt(seconds);
        buf.writeUtf(label, 512);
        buf.writeCollection(locked, (b, id) -> b.writeUtf(id, 256));
    }

    public boolean handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> TriggerClientEvents.hud(objectives, seconds, label, locked)));
        ctx.get().setPacketHandled(true);
        return true;
    }
}
