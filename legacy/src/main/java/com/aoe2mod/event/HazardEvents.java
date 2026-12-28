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
 * v202: horses / units walking into berry bushes (or fish deposits) no longer lose health.
 * Cancel environmental damage (stuck in a block, berry thorns, crowding) when the victim is a mod unit
 * or is touching a DepositBlock.
 */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID)
public final class HazardEvents {
    private HazardEvents() {}

    @SubscribeEvent
    public static void onAttack(LivingAttackEvent event) {
        DamageSource src = event.getSource();
        if (!(src.is(DamageTypes.IN_WALL) || src.is(DamageTypes.SWEET_BERRY_BUSH) || src.is(DamageTypes.CRAMMING))) return;
        LivingEntity e = event.getEntity();
        if (e instanceof AoeUnitEntity || e instanceof VillagerUnit || e instanceof net.minecraft.world.entity.player.Player || touchesDeposit(e)) event.setCanceled(true);      // v921: players don't suffocate either (RoN EntityMixin.isInvulnerableTo(inWall)): buildings rising over the camera / player
    }

    /** v936 (RoN UnitServerEvents): storm lightning deals only half damage to mod soldiers / villagers (one bolt used to kill a cluster of fragile troops). */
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
