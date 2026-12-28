package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;
import org.lwjgl.glfw.GLFW;


/**
 * In-world fog of war (only with the RTS camera, client only, purely visual):
 *  - unexplored: ~80% dim (v353, before fully black); explored but not visible: ~50% dim; visible: normal.
 *  - entities (soldiers, villagers, animals, other players) outside vision are not drawn.
 * Vision and explored areas are shared with the Minimap (soldiers 30, villagers 24, buildings 32 blocks, +8 per Town Watch / Town Patrol).
 * The overlay is 2x2-block cells laid just above the terrain (by heightmap), merged per row to reduce rectangles.
 * J toggles. Limitation: players with a modified client can still see enemies (not blocked server side).
 */
public final class Fog {
    public static boolean enabled = true;
    /** Overlay strength for explored areas (0..1). */
    private static final float DARK_ALPHA = 0.5F;
    /** v353: unexplored areas are dimmed (terrain faintly visible) instead of fully black. */
    private static final float UNEXPLORED_ALPHA = 0.8F;
    private static final int CELL = 2;
    private static final int MAX_HALF = 110;                  // maximum half side of the drawn area around the camera look point
    private static final double LIFT = 0.04D;                 // lift the overlay off block faces to avoid z-fighting

    public static final KeyMapping TOGGLE = new KeyMapping("key.aoe2.fog_toggle", InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_J, "key.categories.aoe2");

    // grid of the drawn area: origin (gx0, gz0) in blocks, w x h cells
    private static int gx0, gz0, gw, gh;
    private static byte[] state = new byte[0];                // 0 unexplored, 1 explored, 2 visible
    private static short[] height = new short[0];             // Y of the cell top (-32768 = chunk not loaded)
    private static int lastUpdate = -1000;
    private static boolean pending;                           // cells still without a chunk: update in bursts to cover black as soon as it arrives (no terrain leak)
    private static double lastFx = Double.NaN, lastFz = Double.NaN;

    /** Camera jumps to a new point (minimap): rebuild the grid next tick instead of waiting up to 0.5 s. */
    public static void invalidate() { lastUpdate = -1000; }

    private static final java.util.Map<net.minecraft.world.entity.Entity, Long> LAST_SEEN = new java.util.WeakHashMap<>();

    private Fog() {}

    public static boolean active() { return enabled && RtsCamera.active && ClientMatch.fogOn(); }

    // ------------------------------------------------------------------ update the grid
    private static void update(Minecraft mc) {
        Minimap.updateVision(mc);
        double[] c = RtsCamera.groundCorners();
        double minX = Double.MAX_VALUE, maxX = -Double.MAX_VALUE, minZ = Double.MAX_VALUE, maxZ = -Double.MAX_VALUE;
        for (int i = 0; i < 4; i++) {
            minX = Math.min(minX, c[i * 2]); maxX = Math.max(maxX, c[i * 2]);
            minZ = Math.min(minZ, c[i * 2 + 1]); maxZ = Math.max(maxZ, c[i * 2 + 1]);
        }
        double fx = RtsCamera.focusX(), fz = RtsCamera.focusZ();
        int x0 = Mth.floor(Math.max(minX - 6, fx - MAX_HALF)) & ~1, x1 = Mth.ceil(Math.min(maxX + 6, fx + MAX_HALF));
        int z0 = Mth.floor(Math.max(minZ - 6, fz - MAX_HALF)) & ~1, z1 = Mth.ceil(Math.min(maxZ + 6, fz + MAX_HALF));
        gx0 = x0;
        gz0 = z0;
        gw = Math.max(0, (x1 - x0) / CELL);
        gh = Math.max(0, (z1 - z0) / CELL);
        int n = gw * gh;
        if (state.length < n) { state = new byte[n]; height = new short[n]; }
        var level = mc.level;
        boolean missing = false;
        for (int j = 0; j < gh; j++) {
            for (int i = 0; i < gw; i++) {
                int wx = gx0 + i * CELL, wz = gz0 + j * CELL;
                int idx = j * gw + i;
                state[idx] = (byte) (Minimap.isExplored(mc, wx, wz) ? 1 : 0);
                LevelChunk chunk = level.getChunkSource().getChunkNow(wx >> 4, wz >> 4);
                if (chunk == null) missing = true;
                height[idx] = chunk == null ? Short.MIN_VALUE
                        : (short) (chunk.getHeight(Heightmap.Types.MOTION_BLOCKING, wx & 15, wz & 15) + 1);
            }
        }
        pending = missing;
        lastFx = fx;
        lastFz = fz;
        for (double[] s : Minimap.visionSources()) {                      // mark cells within vision radius
            double r = s[2];
            int i0 = Math.max(0, (int) Math.floor((s[0] - r - gx0) / CELL)), i1 = Math.min(gw - 1, (int) Math.ceil((s[0] + r - gx0) / CELL));
            int j0 = Math.max(0, (int) Math.floor((s[1] - r - gz0) / CELL)), j1 = Math.min(gh - 1, (int) Math.ceil((s[1] + r - gz0) / CELL));
            for (int j = j0; j <= j1; j++) {
                double dz = gz0 + j * CELL + 1.0D - s[1];
                for (int i = i0; i <= i1; i++) {
                    double dx = gx0 + i * CELL + 1.0D - s[0];
                    if (dx * dx + dz * dz <= r * r) state[j * gw + i] = 2;
                }
            }
        }
    }

    // ------------------------------------------------------------------ events
    @Mod.EventBusSubscriber(modid = Aoe2Mod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ModBus {
        @SubscribeEvent
        public static void onKeys(RegisterKeyMappingsEvent event) { event.register(TOGGLE); }
    }

    @Mod.EventBusSubscriber(modid = Aoe2Mod.MODID, value = Dist.CLIENT)
    public static class ForgeBus {
        /** v202: times Fog cancelled drawing an entity (flicker diagnostics; logged every 5 s). */
        public static volatile int fogCulled;
        @SubscribeEvent
        public static void onTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) return;
            Minecraft mc = Minecraft.getInstance();
            while (TOGGLE.consumeClick()) {
                enabled = !enabled;
                lastUpdate = -1000;
                if (mc.player != null) mc.player.displayClientMessage(Component.translatable(enabled ? "message.aoe2.fog.on" : "message.aoe2.fog.off"), true);
            }
            if (mc.player == null || mc.level == null || !active()) return;
            boolean moved = Double.isNaN(lastFx) || Math.abs(RtsCamera.focusX() - lastFx) > 1.5D || Math.abs(RtsCamera.focusZ() - lastFz) > 1.5D;
            boolean slow = com.aoe2mod.ClientConfig.FOG_SLOW.get();
            int every = moved ? (slow ? 3 : 1) : pending ? (slow ? 6 : 3) : (slow ? 20 : 10);                         // dragging the camera / new chunks arriving: update every tick to avoid revealing unexplored terrain
            if (mc.player.tickCount - lastUpdate >= every || mc.player.tickCount < lastUpdate) {
                lastUpdate = mc.player.tickCount;
                update(mc);
            }
        }

        @SubscribeEvent
        public static void onLogout(net.minecraftforge.client.event.ClientPlayerNetworkEvent.LoggingOut event) {
            gw = gh = 0;
            lastUpdate = -1000;
        }

        /** Don't draw entities outside vision. */
        @SubscribeEvent
        public static void onRenderLiving(RenderLivingEvent.Pre<?, ?> event) {
            if (!active() || gw == 0 || UnitPortrait.drawing) return;      // v724: the portrait's sample entity stands at (0,0,0), must not be culled by fog
            net.minecraft.world.entity.LivingEntity e = event.getEntity();
            long now = System.currentTimeMillis();
            if (Minimap.isVisible(e.getX(), e.getZ())) { LAST_SEEN.put(e, now); return; }
            Long seen = LAST_SEEN.get(e);
            if (seen != null && Minimap.isVisibleNear(e.getX(), e.getZ(), 5.0D)) { LAST_SEEN.put(e, now); return; }     // v302: delay at the vision edge (animals walking along it don't flicker)
            if (seen == null || now - seen > 400L) { event.setCanceled(true); fogCulled++; }          // just left vision < 0.4 s ago still drawn: no flicker at the fog edge
        }

        @SubscribeEvent
        public static void onRenderLevel(RenderLevelStageEvent event) {
            if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) return;
            if (!active() || gw == 0 || gh == 0) return;
            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null) return;
            Vec3 cam = event.getCamera().getPosition();
            PoseStack ps = event.getPoseStack();
            Matrix4f m = ps.last().pose();
            MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
            VertexConsumer vc = buffers.getBuffer(RenderType.debugQuads());
            for (int j = 0; j < gh; j++) {
                int i = 0;
                while (i < gw) {
                    int idx = j * gw + i;
                    byte s = state[idx];
                    short h = height[idx];
                    if (s == 2 || h == Short.MIN_VALUE) { i++; continue; }
                    int k = i + 1;                                   // merge adjacent cells with the same state and height
                    while (k < gw && state[j * gw + k] == s && height[j * gw + k] == h) k++;
                    float x0 = (float) (gx0 + i * CELL - cam.x), x1 = (float) (gx0 + k * CELL - cam.x);
                    float z0 = (float) (gz0 + j * CELL - cam.z), z1 = (float) (gz0 + (j + 1) * CELL - cam.z);
                    float y = (float) (h + LIFT - cam.y);
                    float a = s == 0 ? UNEXPLORED_ALPHA : DARK_ALPHA;
                    vc.vertex(m, x0, y, z0).color(0.0F, 0.0F, 0.0F, a).endVertex();
                    vc.vertex(m, x0, y, z1).color(0.0F, 0.0F, 0.0F, a).endVertex();
                    vc.vertex(m, x1, y, z1).color(0.0F, 0.0F, 0.0F, a).endVertex();
                    vc.vertex(m, x1, y, z0).color(0.0F, 0.0F, 0.0F, a).endVertex();
                    i = k;
                }
            }
            buffers.endBatch(RenderType.debugQuads());
        }
    }
}
