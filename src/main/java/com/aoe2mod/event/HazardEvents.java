package com.aoe2mod.event;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.block.DepositBlock;
import com.aoe2mod.entity.AoeUnitEntity;
import com.aoe2mod.entity.VillagerUnit;
import net.minecraft.core.BlockPos;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * v202: ngựa / đơn vị đi vào bụi quả (hoặc bãi cá) không bị mất máu nữa.
 * Huỷ các sát thương môi trường (kẹt trong block, gai bụi quả, chen chúc) khi nạn nhân là đơn vị của mod
 * hoặc đang đứng chạm một DepositBlock.
 */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID)
public final class HazardEvents {
    private HazardEvents() {}

    @SubscribeEvent
    public static void onAttack(LivingAttackEvent event) {
        DamageSource src = event.getSource();
        if (!(src.is(DamageTypes.IN_WALL) || src.is(DamageTypes.SWEET_BERRY_BUSH) || src.is(DamageTypes.CRAMMING))) return;
        LivingEntity e = event.getEntity();
        if (e instanceof AoeUnitEntity || e instanceof VillagerUnit || e instanceof net.minecraft.world.entity.player.Player || touchesDeposit(e)) event.setCanceled(true);      // v921: người chơi cũng không chết ngạt (RoN EntityMixin.isInvulnerableTo(inWall)): công trình mọc lên đè lên camera / người chơi
    }

    /** v936 (RoN UnitServerEvents): sét trong cơn dông chỉ gây nửa sát thương lên lính / dân của mod (trước đây một cú sét giết cả cụm lính mỏng máu). */
    @SubscribeEvent
    public static void onLightning(net.minecraftforge.event.entity.living.LivingHurtEvent event) {
        if (!event.getSource().is(DamageTypes.LIGHTNING_BOLT)) return;
        LivingEntity e = event.getEntity();
        if (e instanceof AoeUnitEntity || e instanceof VillagerUnit) event.setAmount(event.getAmount() / 2.0F);
    }

    private static boolean touchesDeposit(Entity e) {
        AABB box = e.getBoundingBox().inflate(0.1);
        for (BlockPos p : BlockPos.betweenClosed(
                (int) Math.floor(box.minX), (int) Math.floor(box.minY), (int) Math.floor(box.minZ),
                (int) Math.floor(box.maxX), (int) Math.floor(box.maxY), (int) Math.floor(box.maxZ))) {
            if (e.level().getBlockState(p).getBlock() instanceof DepositBlock) return true;
        }
        return false;
    }
}
