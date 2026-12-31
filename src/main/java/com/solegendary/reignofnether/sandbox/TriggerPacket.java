package com.solegendary.reignofnether.sandbox;

import com.solegendary.reignofnether.registrars.PacketHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** ROCE: a sandbox player edits or tests the triggers. Checked on the server: sandbox player with op rights only. */
public class TriggerPacket {
    public enum Op { REQUEST, ADD, UPDATE, REMOVE, MOVE, CLEAR, START, STOP, FREEZE, UNFREEZE }

    private final Op op;
    private final Trigger trigger;          // only with ADD and UPDATE
    private final int index, by;            // which trigger, and which way to move it

    private TriggerPacket(Op op, Trigger trigger, int index, int by) {
        this.index = index;
        this.by = by;
        this.op = op;
        this.trigger = trigger;
    }

    public static void send(Op op) { PacketHandler.INSTANCE.sendToServer(new TriggerPacket(op, null, -1, 0)); }

    public static void add(Trigger trigger) { PacketHandler.INSTANCE.sendToServer(new TriggerPacket(Op.ADD, trigger, -1, 0)); }

    public static void update(int index, Trigger trigger) { PacketHandler.INSTANCE.sendToServer(new TriggerPacket(Op.UPDATE, trigger, index, 0)); }

    public static void remove(int index) { PacketHandler.INSTANCE.sendToServer(new TriggerPacket(Op.REMOVE, null, index, 0)); }

    public static void move(int index, int by) { PacketHandler.INSTANCE.sendToServer(new TriggerPacket(Op.MOVE, null, index, by)); }

    public TriggerPacket(FriendlyByteBuf buf) {
        op = buf.readEnum(Op.class);
        index = buf.readVarInt();
        by = buf.readVarInt();
        trigger = op == Op.ADD || op == Op.UPDATE ? Trigger.read(buf) : null;
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeEnum(op);
        buf.writeVarInt(index);
        buf.writeVarInt(by);
        if (op == Op.ADD || op == Op.UPDATE) trigger.write(buf);
    }

    public boolean handle(Supplier<NetworkEvent.Context> ctx) {
        ServerPlayer player = ctx.get().getSender();
        if (player != null && SandboxServer.isSandboxOp(player)) {
            var level = player.serverLevel();
            switch (op) {
                case ADD -> TriggerServerEvents.add(level, trigger);
                case UPDATE -> TriggerServerEvents.update(level, index, trigger);
                case REMOVE -> TriggerServerEvents.remove(level, index);
                case MOVE -> TriggerServerEvents.move(level, index, by);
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
