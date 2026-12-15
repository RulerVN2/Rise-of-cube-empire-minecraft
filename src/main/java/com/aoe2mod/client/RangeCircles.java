package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.building.Building;
import com.aoe2mod.economy.AreaKind;
import com.aoe2mod.game.LocalNightRules;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * v815: RoN range indicators (BlockClientEvents.onRenderLevel): the top faces of the ground blocks on a circle's edge are tinted.
 * Night sources are always drawn (black, 60% alpha; RoN "no overlaps" mode: parts inside another night source are culled), green 30% when the
 * building is selected. A selected building also shows its own range (tower / Town Center arrows, Villager Call to Arms), and the building
 * being placed shows the range it will have.
 */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID, value = Dist.CLIENT)
public final class RangeCircles {
    private RangeCircles() {}

    private record Key(int x, int z, int r, boolean night) {}
    private static final Map<Key, List<BlockPos>> CACHE = new HashMap<>();
    private static long cacheAt;

    /** Range a building kind shows when selected or placed (0 = none). Night range is handled separately. */
    public static int rangeOf(AreaKind k, String civ) {
        int r = (int) Math.round(com.aoe2mod.building.BuildingDefense.range(k));
        if (k == AreaKind.TOWN_CENTER && "human".equals(civ)) r = Math.max(r, com.aoe2mod.game.MilitiaConversion.RANGE);
        if (k == AreaKind.BLACKSMITH && "horde".equals(civ)) r = (int) com.aoe2mod.building.BuildingDefense.BONE_PIT_RANGE;          // v939: Bone Pit
        return r;
    }

    /** Ring cells at horizontal distance r (RoN CircleUtil.getCircle: one block wide), optionally culled where another night circle covers them. */
    public static List<int[]> ring(int cx, int cz, int r, List<int[]> cullBy) {
        List<int[]> out = new ArrayList<>();
        Set<Long> seen = new HashSet<>();
        int n = Math.max(32, (int) (Math.PI * 2 * r * 1.5));
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2 * i / n;
            int x = (int) Math.floor(cx + 0.5 + Math.cos(a) * r), z = (int) Math.floor(cz + 0.5 + Math.sin(a) * r);
            if (!seen.add(((long) x << 32) ^ (z & 0xFFFFFFFFL))) continue;
            boolean culled = false;
            if (cullBy != null) for (int[] o : cullBy) {
                if (o[0] == cx && o[1] == cz) continue;
                double dx = x + 0.5 - o[0], dz = z + 0.5 - o[1], rr = o[2] - LocalNightRules.VISIBLE_BORDER_ADJ;
                if (dx * dx + dz * dz < rr * rr) { culled = true; break; }
            }
            if (!culled) out.add(new int[]{x, z});
        }
        return out;
    }

    private static List<BlockPos> cells(Level lv, int cx, int cz, int r, boolean night, List<int[]> nights) {
        Key k = new Key(cx, cz, r, night);
        List<BlockPos> c = CACHE.get(k);
        if (c != null) return c;
        c = new ArrayList<>();
        for (int[] p : ring(cx, cz, r, night ? nights : null)) {
            int y = lv.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, p[0], p[1]) - 1;
            c.add(new BlockPos(p[0], y, p[1]));
        }
        CACHE.put(k, c);
        return c;
    }

    @SubscribeEvent
    public static void onRender(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || !RtsCamera.active) return;
        long now = System.currentTimeMillis();
        if (now - cacheAt > 3000L) { CACHE.clear(); cacheAt = now; }       // terrain and building list change slowly
        Vec3 cam = event.getCamera().getPosition();
        PoseStack ps = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        VertexConsumer vc = buffers.getBuffer(RenderType.debugQuads());
        List<int[]> nights = LocalNight.zones();
        BlockPos sel = ClientBuilding.pos;
        for (int[] z : nights) {
            boolean selected = sel != null && Math.abs(sel.getX() - z[0]) <= 1 && Math.abs(sel.getZ() - z[1]) <= 1;
            int r = z[2] - LocalNightRules.VISIBLE_BORDER_ADJ;
            for (BlockPos p : cells(mc.level, z[0], z[1], r, true, nights))
                if (selected) face(ps, vc, cam, p, 0F, 0.8F, 0F, 0.3F); else face(ps, vc, cam, p, 0F, 0F, 0F, 0.6F);
        }
        String civ = com.aoe2mod.tech.ClientTech.civ;
        if (sel != null) {
            int r = rangeOf(ClientBuilding.kind, civ);
            if (r > 0) for (BlockPos p : cells(mc.level, sel.getX(), sel.getZ(), r, false, null)) face(ps, vc, cam, p, 0F, 0.8F, 0F, 0.3F);
        }
        if (BuildPreview.ghostBox != null && now - BuildPreview.ghostStamp < 200L && BuildPreview.ghostBuilding != null) {
            Building b = BuildPreview.ghostBuilding;
            int gx = (int) Math.floor(BuildPreview.ghostBox.getCenter().x), gz = (int) Math.floor(BuildPreview.ghostBox.getCenter().z);
            int r = rangeOf(b.core, civ);
            if (b == Building.TOWN_CENTER && "horde".equals(civ)) r = Math.max(r, LocalNightRules.RANGE_REDUCED - LocalNightRules.VISIBLE_BORDER_ADJ);   // RoN getDefaultNightRange
            if (b == Building.KEEP && "horde".equals(civ)) r = Math.max(r, LocalNightRules.RANGE_MAIN - LocalNightRules.VISIBLE_BORDER_ADJ);                  // v820: Stronghold night range 60
            if (r > 0) for (int[] p : ring(gx, gz, r, null)) {
                int y = mc.level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, p[0], p[1]) - 1;
                face(ps, vc, cam, new BlockPos(p[0], y, p[1]), 0F, 0.8F, 0F, 0.3F);
            }
        }
        buffers.endBatch(RenderType.debugQuads());
    }

    private static void face(PoseStack ps, VertexConsumer vc, Vec3 cam, BlockPos p, float r, float g, float b, float a) {
        var m = ps.last().pose();
        float x0 = (float) (p.getX() - cam.x), x1 = x0 + 1F, z0 = (float) (p.getZ() - cam.z), z1 = z0 + 1F, y = (float) (p.getY() + 1.01D - cam.y);
        vc.vertex(m, x0, y, z0).color(r, g, b, a).endVertex();
        vc.vertex(m, x0, y, z1).color(r, g, b, a).endVertex();
        vc.vertex(m, x1, y, z1).color(r, g, b, a).endVertex();
        vc.vertex(m, x1, y, z0).color(r, g, b, a).endVertex();
    }
}
