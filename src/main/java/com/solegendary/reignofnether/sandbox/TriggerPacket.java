package com.solegendary.reignofnether.sandbox;

import com.solegendary.reignofnether.registrars.PacketHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** ROCE: a sandbox player edits or tests the triggers. Checked on the server: sandbox player with op rights only. */
public class TriggerPacket {
    public enum Op { REQUEST, ADD, REMOVE_LAST, CLEAR, START, STOP, FREEZE, UNFREEZE }

    private final Op op;
    private final Trigger trigger;          // only with ADD

    private TriggerPacket(Op op, Trigger trigger) {
        this.op = op;
        this.trigger = trigger;
    }

    public static void send(Op op) { PacketHandler.INSTANCE.sendToServer(new TriggerPacket(op, null)); }

    public static void add(Trigger trigger) { PacketHandler.INSTANCE.sendToServer(new TriggerPacket(Op.ADD, trigger)); }

    public TriggerPacket(FriendlyByteBuf buf) {
        op = buf.readEnum(Op.class);
        trigger = op == Op.ADD ? Trigger.read(buf) : null;
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeEnum(op);
        if (op == Op.ADD) trigger.write(buf);
    }

    public boolean handle(Supplier<NetworkEvent.Context> ctx) {
        ServerPlayer player = ctx.get().getSender();
        if (player != null && SandboxServer.isSandboxOp(player)) {
            var level = player.serverLevel();
            switch (op) {
                case ADD -> TriggerServerEvents.add(level, trigger);
                case REMOVE_LAST -> TriggerServerEvents.removeLast(level);
                case CLEAR -> TriggerServerEvents.clear(level);
                case START -> TriggerServerEvents.start(level, player.getName().getString());
                case STOP -> TriggerServerEvents.stop();
                case FREEZE -> { if (!TriggerServerEvents.running() && TerrainEdit.allowed()) CampaignFreeze.set(player.server, true, player.getName().getString()); }
                case UNFREEZE -> CampaignFreeze.set(player.server, false, null);
                case REQUEST -> {}
            }
            TriggerServerEvents.sync(player);
        }
        ctx.get().setPacketHandled(true);
        return true;
    }
}
