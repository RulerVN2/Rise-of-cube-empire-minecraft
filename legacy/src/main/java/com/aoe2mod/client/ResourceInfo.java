package com.aoe2mod.client;

import com.aoe2mod.block.DepositBlock;
import com.aoe2mod.economy.GatherRates;
import com.aoe2mod.entity.WildGameEntity;
import com.aoe2mod.network.ModNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;

/**
 * Clicking a resource in the RTS camera shows what is left (like RoN): tree (total wood of the whole tree), gold / stone / berry / fish deposit
 * (reserve, asked from the server), game (Food when killed). Small panel top centre, closes after a few seconds or on a click elsewhere.
 */
public final class ResourceInfo {
    private static final long LIFE_MS = 9000L;
    private static String title = "", line = "";
    private static long until;
    private static BlockPos pendingPos;
    private static int pendingColor;

    private ResourceInfo() {}

    private static final org.slf4j.Logger LOG = com.mojang.logging.LogUtils.getLogger();

    /**
     * v202: pick the resource under the cursor with an OUTLINE ray (berry / fish deposits have no collision so a COLLIDER ray misses), passing leaves, grass, water;
     * hitting the ground, look for a resource right there (radius 1). Returns the DepositBlock / wood position, or null.
     */
    public static BlockPos pick(Minecraft mc, Vec3 o, Vec3 end) {
        if (mc.level == null || mc.player == null) return null;
        Vec3 dir = end.subtract(o).normalize();
        Vec3 from = o;
        for (int i = 0; i < 40; i++) {
            BlockHitResult h = mc.level.clip(new ClipContext(from, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, mc.player));
            if (h.getType() == HitResult.Type.MISS) return null;
            BlockPos bp = h.getBlockPos();
            BlockState st = mc.level.getBlockState(bp);
            if (st.getBlock() instanceof DepositBlock || st.is(BlockTags.LOGS) || GatherRates.isForage(st)) return bp;
            if (st.is(BlockTags.LEAVES) || st.getBlock() instanceof net.minecraft.world.level.block.BushBlock
                    || st.getCollisionShape(mc.level, bp).isEmpty()) {
                from = h.getLocation().add(dir.scale(0.02D));
                continue;
            }
            for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) for (int dy = 0; dy <= 2; dy++) {
                BlockPos q = bp.offset(dx, dy, dz);
                BlockState qs = mc.level.getBlockState(q);
                if (qs.getBlock() instanceof DepositBlock || qs.is(BlockTags.LOGS) || GatherRates.isForage(qs)) return q;
            }
            return null;
        }
        return null;
    }

    public static void clear() { until = 0L; pendingPos = null; }

    private static void show(String t, String l, int color) {
        title = t;
        line = l;
        pendingColor = color;
        until = System.currentTimeMillis() + LIFE_MS;
    }

    /** Wild game: Food when killed. Returns true if it is game. */
    public static boolean showGame(net.minecraft.world.entity.Entity e) {
        if (!(e instanceof WildGameEntity g)) return false;
        pendingPos = null;
        show(e.getName().getString(), "Food: " + g.getKind().food + "   (HP " + Math.round(g.getHealth()) + "/" + Math.round(g.getMaxHealth()) + ")", 0xFFE07070);
        return true;
    }

    /** Resource block under the cursor: tree, deposit. Returns true if handled (is a resource). */
    public static boolean showBlock(Minecraft mc, BlockPos pos) {
        if (mc.level == null) return false;
        BlockState st = mc.level.getBlockState(pos);
        if (st.getBlock() instanceof DepositBlock d) {
            pendingPos = pos;
            LOG.info("[aoe2 {}] resource click: deposit {} at {}", com.aoe2mod.Aoe2Mod.BUILD, d.kind, pos);
            String name = st.getBlock().getName().getString();
            show(name, "Checking...", 0xFFF0D060);
            ModNetwork.CHANNEL.sendToServer(new ModNetwork.ResourceQuery(pos));
            return true;
        }
        if (GatherRates.isForage(st)) {                                           // berry patch (pumpkin / melon): total Food of the patch
            int n = countPatch(mc, pos, st.getBlock());
            pendingPos = null;
            show(st.getBlock().getName().getString(), "Wood: " + (n * 12) + "   (" + n + " blocks)", 0xFFE08A1E);
            return true;
        }
        if (st.is(BlockTags.LOGS)) {
            int logs = countTree(mc, pos);
            pendingPos = null;
            show("Tree", "Wood: " + (logs * 5) + "   (" + logs + " logs)", 0xFF8BC34A);
            return true;
        }
        return false;
    }

    /** Number of connected same-type blocks (diagonals too) around `start`, at most 400. */
    private static int countPatch(Minecraft mc, BlockPos start, net.minecraft.world.level.block.Block block) {
        Set<BlockPos> seen = new HashSet<>();
        ArrayDeque<BlockPos> todo = new ArrayDeque<>();
        todo.add(start);
        seen.add(start);
        while (!todo.isEmpty() && seen.size() < 400) {
            BlockPos p = todo.poll();
            for (int dx = -1; dx <= 1; dx++) for (int dy = -1; dy <= 1; dy++) for (int dz = -1; dz <= 1; dz++) {
                BlockPos q = p.offset(dx, dy, dz);
                if (seen.contains(q) || mc.level.getBlockState(q).getBlock() != block) continue;
                seen.add(q);
                todo.add(q);
            }
        }
        return seen.size();
    }

    /** Number of connected logs around `start` (the whole tree), at most 600. */
    private static int countTree(Minecraft mc, BlockPos start) {
        Set<BlockPos> seen = new HashSet<>();
        ArrayDeque<BlockPos> todo = new ArrayDeque<>();
        todo.add(start);
        seen.add(start);
        while (!todo.isEmpty() && seen.size() < 600) {
            BlockPos p = todo.poll();
            for (int dx = -1; dx <= 1; dx++) for (int dy = -1; dy <= 1; dy++) for (int dz = -1; dz <= 1; dz++) {
                if (dx == 0 && dy == 0 && dz == 0) continue;
                BlockPos q = p.offset(dx, dy, dz);
                if (seen.contains(q) || !mc.level.getBlockState(q).is(BlockTags.LOGS)) continue;
                seen.add(q);
                todo.add(q);
            }
        }
        return seen.size();
    }

    /** Server replies with the reserve. */
    public static void onDeposit(BlockPos pos, int amount, int max) {
        Minecraft mc = Minecraft.getInstance();
        if (pendingPos == null || !pendingPos.equals(pos) || mc.level == null) return;
        BlockState st = mc.level.getBlockState(pos);
        String name = st.getBlock().getName().getString();
        String res = st.getBlock() instanceof DepositBlock d ? switch (d.kind.type) {
            case GOLD -> "Gold";
            case STONE -> "Stone";
            case FOOD -> "Food";
            default -> "";
        } : "";
        long keep = until;
        show(name, res + ": " + amount + " / " + max, 0xFFF0D060);
        if (keep > 0L && keep > System.currentTimeMillis()) until = keep;      // updating the number doesn't extend the display time
    }

    private static long lastRefresh;

    public static void draw(GuiGraphics g, Font font, int screenW) {
        if (System.currentTimeMillis() > until) return;
        long nowMs = System.currentTimeMillis();
        if (pendingPos != null && nowMs - lastRefresh > 1000L) {             // v477: the reserve panel updates every second (before it froze at the click value)
            lastRefresh = nowMs;
            ModNetwork.CHANNEL.sendToServer(new ModNetwork.ResourceQuery(pendingPos));
        }
        int w = Math.max(font.width(title), font.width(line)) + 16, h = 30;
        int x = screenW / 2 - w / 2, y = 40;
        g.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xFF000000);
        g.fill(x, y, x + w, y + h, 0xCC202830);
        g.drawCenteredString(font, title, screenW / 2, y + 4, pendingColor);
        g.drawCenteredString(font, line, screenW / 2, y + 17, 0xFFFFFFFF);
    }
}
