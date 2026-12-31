package com.solegendary.reignofnether.sandbox;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.List;
import java.util.function.Supplier;

/** ROCE: the server's trigger list, for the sandbox menu and the markers on the map. */
public class TriggerSyncPacket {
    private final boolean running, finished, frozen;
    private final List<Trigger> triggers;
    private final List<Integer> fired;

    public TriggerSyncPacket(boolean running, boolean finished, boolean frozen, List<Trigger> triggers, List<Integer> fired) {
        this.fired = fired;
        this.running = running;
        this.finished = finished;
        this.frozen = frozen;
        this.triggers = triggers;
    }

    public TriggerSyncPacket(FriendlyByteBuf buf) {
        running = buf.readBoolean();
        finished = buf.readBoolean();
        frozen = buf.readBoolean();
        triggers = buf.readList(Trigger::read);
        fired = buf.readList(FriendlyByteBuf::readVarInt);
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeBoolean(running);
        buf.writeBoolean(finished);
        buf.writeBoolean(frozen);
        buf.writeCollection(triggers, (b, t) -> t.write(b));
        buf.writeCollection(fired, FriendlyByteBuf::writeVarInt);
    }

    public boolean handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> TriggerClientEvents.receive(running, finished, frozen, triggers, fired)));
        ctx.get().setPacketHandled(true);
        return true;
    }
}
