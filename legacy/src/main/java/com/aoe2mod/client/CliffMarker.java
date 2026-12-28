package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

/**
 * v742: marks CLIFF EDGES in the RTS camera: where the ground drops 4+ blocks (walking soldiers would fall). Scans surface columns around the camera focus
 * twice a second, drawing a thin red line along the edge. Ignores buildings (hitbox) and thin things like tree trunks (a single tall column, low on all four sides).
 */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID, value = Dist.CLIENT)
public final class CliffMarker {
    private CliffMarker() {}

    /** v843: off. RoN has no cliff marker, and the red line around flattened start areas looked like a bug. */
    public static boolean ENABLED = false;

    private static final int RADIUS = 48, MIN_DROP = 4, MAX_EDGES = 4000;
    private static final float W = 0.14F;                       // line width
    private static final List<int[]> EDGES = new ArrayList<>();   // {x, y, z, direction 0..3}
    private static long lastScan = -1000L;
    private static final int[][] DIR = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    private static int h(Minecraft mc, int x, int z) {
        if (!mc.level.hasChunkAt(new net.minecraft.core.BlockPos(x, 64, z))) return Integer.MIN_VALUE;
        return mc.level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
    }

    private static void scan(Minecraft mc) {
        EDGES.clear();
        int cx = (int) Math.floor(RtsCamera.focusX()), cz = (int) Math.floor(RtsCamera.focusZ());
        List<AABB> boxes = new ArrayList<>();
        for (AABB b : com.aoe2mod.economy.AreaRegistry.clientBoxes.get()) boxes.add(b.inflate(1.5D));
        int n = RADIUS * 2 + 1;
        int[][] hm = new int[n][n];
        for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) hm[i][j] = h(mc, cx - RADIUS + i, cz - RADIUS + j);
        for (int i = 1; i < n - 1 && EDGES.size() < MAX_EDGES; i++) {
            for (int j = 1; j < n - 1 && EDGES.size() < MAX_EDGES; j++) {
                int y = hm[i][j];
                if (y == Integer.MIN_VALUE) continue;
                int x = cx - RADIUS + i, z = cz - RADIUS + j;
                boolean inBuilding = false;
                for (AABB b : boxes) if (b.contains(x + 0.5D, y - 0.5D, z + 0.5D) || (x + 0.5D >= b.minX && x + 0.5D <= b.maxX && z + 0.5D >= b.minZ && z + 0.5D <= b.maxZ && y - 1 <= b.maxY)) { inBuilding = true; break; }
                if (inBuilding) continue;
                for (int d = 0; d < 4; d++) {
                    int ny = hm[i + DIR[d][0]][j + DIR[d][1]];
                    if (ny == Integer.MIN_VALUE || y - ny < MIN_DROP) continue;
                    int oy = hm[i - DIR[d][0]][j - DIR[d][1]];                 // behind the edge must be flat, not a sharp column (tree trunk)
                    if (oy == Integer.MIN_VALUE || Math.abs(oy - y) > 1) continue;
                    EDGES.add(new int[]{x, y, z, d});
                }
            }
        }
    }

    @SubscribeEvent
    public static void onRender(RenderLevelStageEvent event) {
        if (!ENABLED || event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) return;
        Minecraft mc = Minecraft.getInstance();
        if (!RtsCamera.active || mc.level == null || mc.isPaused()) return;
        long now = System.currentTimeMillis();
        if (now - lastScan > 500L) { lastScan = now; scan(mc); }
        if (EDGES.isEmpty()) return;
        Vec3 cam = event.getCamera().getPosition();
        Matrix4f m = event.getPoseStack().last().pose();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        VertexConsumer vc = buffers.getBuffer(RenderType.debugQuads());
        for (int[] e : EDGES) {
            float x0 = (float) (e[0] - cam.x), x1 = x0 + 1.0F, z0 = (float) (e[2] - cam.z), z1 = z0 + 1.0F, y = (float) (e[1] + 0.05D - cam.y);
            switch (e[3]) {                                              // line sits close to the low side, on the high block face
                case 0 -> { x0 = x1 - W; }
                case 1 -> { x1 = x0 + W; }
                case 2 -> { z0 = z1 - W; }
                default -> { z1 = z0 + W; }
            }
            vc.vertex(m, x0, y, z0).color(1.0F, 0.15F, 0.1F, 0.85F).endVertex();
            vc.vertex(m, x0, y, z1).color(1.0F, 0.15F, 0.1F, 0.85F).endVertex();
            vc.vertex(m, x1, y, z1).color(1.0F, 0.15F, 0.1F, 0.85F).endVertex();
            vc.vertex(m, x1, y, z0).color(1.0F, 0.15F, 0.1F, 0.85F).endVertex();
        }
    }
}
