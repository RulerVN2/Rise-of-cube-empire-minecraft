package com.solegendary.reignofnether.sandbox;

import com.solegendary.reignofnether.registrars.PacketHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** ROCE: one brush dab, road segment or undo from a sandbox player. Checked on the server: sandbox player with op rights only. */
public class TerrainPacket {
    private final boolean undo;
    private final TerrainEdit.Tool tool;
    private final BlockPos pos, from;
    private final int radius, material, flatY, stroke;

    private TerrainPacket(boolean undo, TerrainEdit.Tool tool, BlockPos pos, BlockPos from, int radius, int material, int flatY, int stroke) {
        this.undo = undo; this.tool = tool; this.pos = pos; this.from = from;
        this.radius = radius; this.material = material; this.flatY = flatY; this.stroke = stroke;
    }

    public static void dab(TerrainEdit.Tool tool, BlockPos pos, BlockPos from, int radius, int material, int flatY, int stroke) {
        PacketHandler.INSTANCE.sendToServer(new TerrainPacket(false, tool, pos, from == null ? pos : from, radius, material, flatY, stroke));
    }

    public static void undo() {
        PacketHandler.INSTANCE.sendToServer(new TerrainPacket(true, TerrainEdit.Tool.PAINT, BlockPos.ZERO, BlockPos.ZERO, 1, 0, 0, 0));
    }

    public TerrainPacket(FriendlyByteBuf buf) {
        this(buf.readBoolean(), buf.readEnum(TerrainEdit.Tool.class), buf.readBlockPos(), buf.readBlockPos(),
                buf.readVarInt(), buf.readVarInt(), buf.readInt(), buf.readInt());
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeBoolean(undo);
        buf.writeEnum(tool);
        buf.writeBlockPos(pos);
        buf.writeBlockPos(from);
        buf.writeVarInt(radius);
        buf.writeVarInt(material);
        buf.writeInt(flatY);
        buf.writeInt(stroke);
    }

    public boolean handle(Supplier<NetworkEvent.Context> ctx) {
        ServerPlayer player = ctx.get().getSender();
        if (player != null && SandboxServer.isSandboxOp(player)) {
            if (!TerrainEdit.allowed())
                player.displayClientMessage(Component.translatable("sandbox.reignofnether.terrain.match_running"), true);
            else if (undo) {
                int n = TerrainEdit.undo(player.serverLevel(), player.getUUID());
                player.displayClientMessage(Component.translatable(n > 0 ? "sandbox.reignofnether.terrain.undone"
                        : "sandbox.reignofnether.terrain.nothing_to_undo", n), true);
            } else
                TerrainEdit.apply(player.serverLevel(), player.getUUID(), stroke, tool, pos, from, radius, material, flatY);
        }
        ctx.get().setPacketHandled(true);
        return true;
    }
}
