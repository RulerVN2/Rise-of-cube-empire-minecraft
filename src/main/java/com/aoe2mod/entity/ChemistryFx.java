package com.aoe2mod.entity;

import com.aoe2mod.Aoe2Mod;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Chemistry: mũi tên / lao / rìu ném / mũi tên Scorpion của người chơi đã nghiên cứu Chemistry có tia lửa ở đầu khi bay (chỉ hiệu ứng, không đốt cháy
 * mục tiêu). Đơn vị súng (Hand Cannoneer, Huo Hu Gunner) không có. Chạy phía server: gửi hạt qua gói hạt, nên client không cần mã riêng.
 */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID)
public final class ChemistryFx {
    private static final List<AbstractArrow> LIVE = new ArrayList<>();

    private ChemistryFx() {}

    /** Gọi ngay sau khi tạo đạn của `shooter`: nếu chủ có Chemistry thì theo dõi để vẽ tia lửa. */
    public static void track(AoeUnitEntity shooter, AbstractArrow proj) {
        if (shooter.ownerHasTech("chemistry") && LIVE.size() < 600) LIVE.add(proj);
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || LIVE.isEmpty()) return;
        Iterator<AbstractArrow> it = LIVE.iterator();
        while (it.hasNext()) {
            AbstractArrow a = it.next();
            if (a.isRemoved() || a.tickCount > 160) { it.remove(); continue; }
            if (a.tickCount < 1 || !(a.level() instanceof ServerLevel sl)) continue;
            Vec3 v = a.getDeltaMovement();
            if (v.lengthSqr() < 0.04D) { it.remove(); continue; }               // đã cắm xuống đất
            Vec3 tip = a.position().add(v.normalize().scale(0.45D));
            sl.sendParticles(ParticleTypes.SMALL_FLAME, tip.x, tip.y, tip.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            if (a.tickCount % 2 == 0) sl.sendParticles(ParticleTypes.FIREWORK, tip.x, tip.y, tip.z, 1, 0.03D, 0.03D, 0.03D, 0.02D);
        }
    }
}
