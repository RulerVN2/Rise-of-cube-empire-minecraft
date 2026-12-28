package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * v353: preload the WHOLE MAP when playing with the RTS camera (as Reign of Nether recommends view-distance 25).
 * The integrated server (single player / LAN) takes view and simulation distance from the client's options every tick,
 * so just raising those two options enough to cover the map edges from wherever the player stands works:
 *  - the whole map's chunks are on the client => no more blank screen / "Loading terrain..." when the camera jumps far (minimap, Scout);
 *  - simulation distance covers the map => troops, farms, villagers far from the player keep running.
 * The player's original values are restored on leaving the world. options.txt isn't touched beyond the game's own saving.
 */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID, value = Dist.CLIENT)
public final class MapPreload {
    private static final Logger LOG = LoggerFactory.getLogger("aoe2");
    private static Integer origView, origSim;

    private MapPreload() {}

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || !RtsCamera.active) return;
        if (mc.player.tickCount % 20 != 0) return;
        if (!com.aoe2mod.ClientConfig.MAP_PRELOAD.get()) {                    // turned off in Settings: restore the original view distance
            if (origView != null) { mc.options.renderDistance().set(origView); origView = null; }
            if (origSim != null) { mc.options.simulationDistance().set(origSim); origSim = null; }
            return;
        }
        double size = mc.level.getWorldBorder().getSize();
        if (size > 2000.0D) return;                                          // normal world border (not a match map): skip
        int need = Math.min(com.aoe2mod.ClientConfig.PRELOAD_CAP.get(), Mth.clamp((int) Math.ceil(size / 16.0D) + 2, 12, 32));     // the player may stand in a corner: cover the map edge + 2 spare chunks
        var view = mc.options.renderDistance();
        if (view.get() < need) {
            if (origView == null) origView = view.get();
            view.set(need);
            LOG.info("[aoe2 {}] map preload: view distance {} -> {} (map {} blocks)", Aoe2Mod.BUILD, origView, view.get(), (int) size);
        }
        var sim = mc.options.simulationDistance();
        if (sim.get() < need) {
            if (origSim == null) origSim = sim.get();
            sim.set(need);
            LOG.info("[aoe2 {}] map preload: simulation distance {} -> {}", Aoe2Mod.BUILD, origSim, sim.get());
        }
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        Minecraft mc = Minecraft.getInstance();
        if (origView != null) { mc.options.renderDistance().set(origView); origView = null; }
        if (origSim != null) { mc.options.simulationDistance().set(origSim); origSim = null; }
    }
}
