package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.entity.AoeUnitEntity;
import com.aoe2mod.entity.TradeCartEntity;
import com.aoe2mod.entity.VillagerUnit;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * v299: flicker diagnostics. Logs each time a unit is removed from / re-added to the client world while the RTS camera is on
 * (if a "flickering" unit is really the server untracking and retracking it the log fills with this). At most 80 lines.
 */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID, value = Dist.CLIENT)
public final class FlickerDiag {
    private static final Logger LOG = LoggerFactory.getLogger("FlickerDiag");
    private static int budget = 150;
    private static long since;

    private FlickerDiag() {}

    private static boolean unit(Entity e) { return e instanceof AoeUnitEntity || e instanceof VillagerUnit || e instanceof TradeCartEntity || e instanceof com.aoe2mod.entity.WildGameEntity; }

    private static void log(String what, Entity e) {
        Minecraft mc = Minecraft.getInstance();
        if (!RtsCamera.active) { since = 0L; return; }
        if (since == 0L) since = System.currentTimeMillis();
        if (System.currentTimeMillis() - since < 20000L) return;      // v304: skip the burst of entity spawns / removals at match start
        if (budget <= 0 || mc.player == null || !e.level().isClientSide || !unit(e)) return;
        budget--;
        double fx = RtsCamera.focusX(), fz = RtsCamera.focusZ();
        LOG.info("[aoe2 {}] {} {} #{} at ({}, {}) distFocus={} distPlayer={} reason={}", Aoe2Mod.BUILD, what, e.getType().builtInRegistryHolder().key().location().getPath(),
                e.getId(), Math.round(e.getX()), Math.round(e.getZ()), Math.round(Math.hypot(e.getX() - fx, e.getZ() - fz)),
                Math.round(Math.hypot(e.getX() - mc.player.getX(), e.getZ() - mc.player.getZ())), e.getRemovalReason());
    }

    @SubscribeEvent
    public static void onLeave(EntityLeaveLevelEvent event) { log("LEAVE", event.getEntity()); }

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) { log("JOIN", event.getEntity()); }
}
