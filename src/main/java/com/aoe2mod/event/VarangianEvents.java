package com.aoe2mod.event;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.building.BuildingDefense;
import com.aoe2mod.economy.ResourceData;
import com.aoe2mod.economy.ResourceType;
import com.aoe2mod.entity.AoeUnitEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Varangian Guard (Byzantines): đánh trúng đơn vị địch thì chủ nhận vàng. 35 vàng/phút (Elite 42), đòn đánh cách nhau 2 giây => 1.17 (1.4) vàng mỗi đòn; phần lẻ cộng dồn. */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID)
public final class VarangianEvents {
    private static final Map<UUID, Double> PENDING = new HashMap<>();

    private VarangianEvents() {}

    @SubscribeEvent
    public static void onHurt(LivingHurtEvent event) {
        if (!(event.getSource().getEntity() instanceof AoeUnitEntity u) || !u.getUnit().id.endsWith("varangian_guard")) return;
        UUID owner = u.getOwnerUUID().orElse(null);
        LivingEntity target = event.getEntity();
        if (owner == null || !(u.level().getServer() != null) || !BuildingDefense.isFoe(u.level().getServer(), owner, target)) return;
        ServerPlayer p = u.level().getServer().getPlayerList().getPlayer(owner);
        if (p == null) return;
        double per = (u.getUnit().id.startsWith("elite_") ? 42.0D : 35.0D) / 30.0D;
        double acc = PENDING.merge(owner, per, Double::sum);
        int whole = (int) acc;
        if (whole > 0) {
            ResourceData.add(p, ResourceType.GOLD, whole);
            PENDING.put(owner, acc - whole);
        }
    }
}
