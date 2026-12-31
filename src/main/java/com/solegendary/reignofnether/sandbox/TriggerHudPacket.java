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

    public TriggerHudPacket(List<Objective> objectives, int seconds, String label) {
        this.objectives = objectives;
        this.seconds = seconds;
        this.label = label;
    }

    public TriggerHudPacket(FriendlyByteBuf buf) {
        objectives = buf.readList(b -> new Objective(b.readBoolean(), b.readBoolean(), b.readBoolean(), b.readUtf(512), b.readUtf(512)));
        seconds = buf.readVarInt();
        label = buf.readUtf(512);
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
    }

    public boolean handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> TriggerClientEvents.hud(objectives, seconds, label)));
        ctx.get().setPacketHandled(true);
        return true;
    }
}
