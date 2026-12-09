package com.aoe2mod.network;

import com.aoe2mod.block.ConstructionSiteBlockEntity;
import com.aoe2mod.block.OwnedBlockEntity;
import com.aoe2mod.economy.AreaRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.Supplier;

/**
 * Server → client: danh sách khung hitbox của mọi công trình (xong và đang xây) trong thế giới, để client vẽ viền.
 * Gửi lại khi có công trình thêm / bớt (gộp, tối đa mỗi 0,5 giây) và khi người chơi vào / đổi chiều không gian.
 */
public final class HitboxSync {
    private static final Set<ResourceKey<Level>> DIRTY = new HashSet<>();

    private HitboxSync() {}

    /** Đánh dấu thế giới cần gửi lại danh sách hitbox. */
    public static synchronized void markDirty(Level level) {
        if (!level.isClientSide) DIRTY.add(level.dimension());
    }

    /** Gọi định kỳ từ server tick: gửi những thế giới đã đánh dấu cho người chơi trong đó. */
    public static void flush(MinecraftServer server) {
        List<ResourceKey<Level>> dims;
        synchronized (HitboxSync.class) {
            if (DIRTY.isEmpty()) return;
            dims = new ArrayList<>(DIRTY);
            DIRTY.clear();
        }
        for (ResourceKey<Level> dim : dims) {
            ServerLevel sl = server.getLevel(dim);
            if (sl == null || sl.players().isEmpty()) continue;
            Msg msg = build(sl);
            for (ServerPlayer p : sl.players()) ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> p), msg);
        }
    }

    public static void sendTo(ServerPlayer player) {
        ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), build(player.serverLevel()));
    }

    private static Msg build(ServerLevel level) {
        List<Box> boxes = new ArrayList<>();
        for (OwnedBlockEntity be : AreaRegistry.all(level)) {
            AABB b = be.isRemoved() ? null : be.hitbox();
            if (b != null && boxes.size() < 1500) boxes.add(new Box(be.getBlockPos(), b, false, be.getOwner(), be.getHp() / Math.max(1F, be.getMaxHp()), be.getHp(), be.getMaxHp(), be.getBuilding() == null ? "" : be.getBuilding().id));
        }
        for (ConstructionSiteBlockEntity s : AreaRegistry.activeSites(level)) {
            if (boxes.size() < 1500) boxes.add(new Box(s.getBlockPos(), s.area(), true, s.getOwner(), s.progress(), 0F, 0F, s.building() == null ? "" : s.building().id));   // v840: foundation progress + id (click the foundation to see it, like RoN)
        }
        return new Msg(boxes);
    }

    /** Một khung hitbox: lõi, khối hộp (số nguyên), có phải công trường không, chủ. */
    public record Box(BlockPos core, AABB box, boolean site, @Nullable UUID owner, float frac, float hp, float max, String id) {
        public Box(BlockPos core, AABB box, boolean site, @Nullable UUID owner) { this(core, box, site, owner, 1.0F, 0F, 0F, ""); }
    }

    public record Msg(List<Box> boxes) {
        static void encode(Msg m, FriendlyByteBuf buf) {
            buf.writeVarInt(m.boxes.size());
            for (Box b : m.boxes) {
                buf.writeBlockPos(b.core);
                buf.writeVarInt((int) Math.floor(b.box.minX)); buf.writeVarInt((int) Math.floor(b.box.minY)); buf.writeVarInt((int) Math.floor(b.box.minZ));
                buf.writeVarInt((int) Math.round(b.box.maxX)); buf.writeVarInt((int) Math.round(b.box.maxY)); buf.writeVarInt((int) Math.round(b.box.maxZ));
                buf.writeBoolean(b.site);
                buf.writeBoolean(b.owner != null);
                if (b.owner != null) buf.writeUUID(b.owner);
                buf.writeFloat(b.frac);
                buf.writeFloat(b.hp); buf.writeFloat(b.max); buf.writeUtf(b.id, 48);      // v681: máu tuyệt đối + id công trình để bảng thông tin khi bấm
            }
        }

        static Msg decode(FriendlyByteBuf buf) {
            int n = Math.min(buf.readVarInt(), 1500);
            List<Box> out = new ArrayList<>(n);
            for (int i = 0; i < n; i++) {
                BlockPos core = buf.readBlockPos();
                int x0 = buf.readVarInt(), y0 = buf.readVarInt(), z0 = buf.readVarInt(), x1 = buf.readVarInt(), y1 = buf.readVarInt(), z1 = buf.readVarInt();
                boolean site = buf.readBoolean();
                UUID owner = buf.readBoolean() ? buf.readUUID() : null;
                out.add(new Box(core, new AABB(x0, y0, z0, x1, y1, z1), site, owner, buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readUtf(48)));
            }
            return new Msg(out);
        }

        static void handle(Msg m, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> com.aoe2mod.client.ClientHitboxes.set(m.boxes)));
            ctx.get().setPacketHandled(true);
        }
    }
}
