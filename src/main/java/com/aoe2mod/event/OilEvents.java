package com.aoe2mod.event;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.building.BuildingDefense;
import com.aoe2mod.entity.AoeUnitEntity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

/**
 * Oil Smithy (Britons) là đơn vị hỗ trợ: dầu KHÔNG gây sát thương, chỉ đánh dấu kẻ địch trong vùng ({@link #DURATION} tick).
 * Lính bắn cung đi bộ (foot_archer) và Trebuchet của phe mình bắn trúng mục tiêu đang dính dầu thì gây thêm {@link #BONUS}
 * sát thương và đốt mục tiêu {@link #BURN} giây (lửa chỉ đốt kẻ địch). Mỗi lần đánh dấu chỉ kích hoạt một lần.
 */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID)
public class OilEvents {
    public static final long DURATION = 240L;      // 12 giây
    public static final float BONUS = 0.5F;        // +50% sát thương
    public static final int BURN = 4;              // giây

    private static final Map<UUID, Long> MARKS = new HashMap<>();

    public static void mark(LivingEntity e) {
        long now = e.level().getGameTime();
        if (MARKS.size() > 256) MARKS.values().removeIf(t -> t < now);
        MARKS.put(e.getUUID(), now + DURATION);
    }

    private static boolean marked(LivingEntity e) {
        Long t = MARKS.get(e.getUUID());
        if (t == null) return false;
        if (t < e.level().getGameTime()) { MARKS.remove(e.getUUID()); return false; }
        return true;
    }

    @SubscribeEvent
    public static void onHurt(LivingHurtEvent event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide || MARKS.isEmpty() || !marked(target)) return;
        Entity src = event.getSource().getEntity();
        if (!(src instanceof AoeUnitEntity shooter) || event.getSource().getDirectEntity() == src) return;   // chỉ đạn bắn tới, không tính cận chiến
        var tags = shooter.getUnit().tags;
        if (!tags.contains("foot_archer") && !tags.contains("siege_trebuchet")) return;
        if (!BuildingDefense.isFoe(target.getServer(), shooter.getOwnerUUID().orElse(null), target)) return;   // chỉ kẻ địch
        MARKS.remove(target.getUUID());
        event.setAmount(event.getAmount() * (1.0F + BONUS));
        target.setSecondsOnFire(BURN);
        if (target.level() instanceof ServerLevel sl)
            sl.sendParticles(ParticleTypes.FLAME, target.getX(), target.getY() + target.getBbHeight() * 0.5D, target.getZ(), 14, 0.3D, 0.4D, 0.3D, 0.03D);
    }

    /** Kẻ địch dính dầu nhỏ giọt hạt tối màu để người chơi biết chúng đang bị đánh dấu. */
    @SubscribeEvent
    public static void onTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel l) || MARKS.isEmpty()) return;
        if (l.getGameTime() % 4 != 0 || l.dimension() != ServerLevel.OVERWORLD) return;
        long now = l.getGameTime();
        for (Iterator<Map.Entry<UUID, Long>> it = MARKS.entrySet().iterator(); it.hasNext(); ) {
            var m = it.next();
            if (m.getValue() < now) { it.remove(); continue; }
            Entity e = l.getEntity(m.getKey());
            if (e == null || !e.isAlive()) { if (e != null) it.remove(); continue; }
            l.sendParticles(ParticleTypes.DRIPPING_OBSIDIAN_TEAR, e.getX(), e.getY() + e.getBbHeight() * 0.8D, e.getZ(), 2, 0.25D, 0.2D, 0.25D, 0.0D);
            l.sendParticles(ParticleTypes.FLAME, e.getX(), e.getY() + e.getBbHeight() * 0.5D, e.getZ(), 3, 0.25D, 0.4D, 0.25D, 0.01D);     // dính dầu: ngọn lửa nhỏ bao quanh
            l.sendParticles(ParticleTypes.SMOKE, e.getX(), e.getY() + e.getBbHeight() * 1.0D, e.getZ(), 1, 0.2D, 0.1D, 0.2D, 0.01D);
        }
    }
}
