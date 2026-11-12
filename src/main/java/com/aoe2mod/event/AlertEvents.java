package com.aoe2mod.event;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.diplomacy.DiplomacyData;
import com.aoe2mod.diplomacy.Stance;
import com.aoe2mod.network.ModNetwork;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Cảnh báo "đang bị tấn công" như AoE2: lính / dân / người chơi / công trình của bạn bị kẻ địch đánh -> tù và + chấm đỏ minimap (tối đa 1 lần / 12 giây). */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID)
public final class AlertEvents {
    private static final long COOLDOWN = 100L;
    private static final Map<UUID, Long> LAST = new HashMap<>();

    private AlertEvents() {}

    /** Báo cho `owner` rằng có thứ của họ bị `attackerOwner` (null = quái / không rõ) tấn công tại (x, z). */
    public static void notify(MinecraftServer server, UUID owner, UUID attackerOwner, boolean hostileMob, double x, double z) {
        if (owner == null) return;
        if (attackerOwner != null) {
            if (attackerOwner.equals(owner)) return;
            DiplomacyData dip = DiplomacyData.get(server);
            if (dip.stance(owner, attackerOwner) == Stance.ALLY) return;      // trung lập đánh vẫn là bị tấn công
        } else if (!hostileMob) return;
        long now = server.overworld().getGameTime();
        Long last = LAST.get(owner);
        if (last != null && now - last < COOLDOWN) return;
        ServerPlayer p = server.getPlayerList().getPlayer(owner);
        if (p == null) return;
        LAST.put(owner, now);
        com.mojang.logging.LogUtils.getLogger().info("[aoe2] AttackAlert -> {} at {},{}", p.getName().getString(), (int) x, (int) z);
        ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> p), new ModNetwork.AttackAlert((float) x, (float) z));
    }

    @SubscribeEvent
    public static void onHurt(LivingHurtEvent event) {
        LivingEntity v = event.getEntity();
        if (v.level().isClientSide || v.getServer() == null) return;
        UUID owner = DiplomacyData.ownerOf(v);
        if (owner == null) return;
        Entity src = event.getSource().getEntity();
        if (src == null) src = event.getSource().getDirectEntity();
        if (src == null || src == v) return;
        notify(v.getServer(), owner, DiplomacyData.ownerOf(src), src instanceof Enemy, v.getX(), v.getZ());
    }
}
