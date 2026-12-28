package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.block.ConstructionSiteBlockEntity;
import com.aoe2mod.block.DepositBlock;
import com.aoe2mod.block.OwnedBlockEntity;
import com.aoe2mod.civ.PlayerColor;
import com.aoe2mod.entity.AoeUnitEntity;
import com.aoe2mod.entity.VillagerUnit;
import com.aoe2mod.entity.WildGameEntity;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.math.Axis;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.scores.Team;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;

/**
 * AoE2-style diamond minimap (bottom right): terrain from loaded chunks, player-coloured dots for soldiers,
 * villagers and buildings, orange game, deposits in own colours. Keys: M toggles, ] zoom in, [ zoom out.
 */
public final class Minimap {
    private static final int TEX = 256;                       // pixels per texture side
    private static final int[] BLOCKS_PER_PIXEL = {1, 2, 4, 8};
    private static final int SIZE = 60;                       // side of the square before rotation (diamond width ≈ 105); v132 shrunk from 96

    public static final KeyMapping TOGGLE = new KeyMapping("key.aoe2.minimap_toggle", InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_M, "key.categories.aoe2");
    public static final KeyMapping ZOOM_IN = new KeyMapping("key.aoe2.minimap_zoom_in", InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_RIGHT_BRACKET, "key.categories.aoe2");
    public static final KeyMapping ZOOM_OUT = new KeyMapping("key.aoe2.minimap_zoom_out", InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_LEFT_BRACKET, "key.categories.aoe2");

    public static final KeyMapping LOCK = new KeyMapping("key.aoe2.minimap_lock", InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_UNKNOWN, "key.categories.aoe2");

    /** v893: RoN Night Circles Mode (ALL / NO_OVERLAPS / OFF): black rings around The Horde's night zones (Town Center, Stronghold). Default like RoN: NO_OVERLAPS. */
    public static final KeyMapping NIGHT = new KeyMapping("key.aoe2.minimap_night", InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_BACKSLASH, "key.categories.aoe2");
    private static int nightMode = 1;                         // 0 ALL, 1 NO_OVERLAPS, 2 OFF

    // v884: RoN minimap (RTS camera): fixed-size map window (small ≈ 240 blocks, large ≈ 480), centre only moves when the camera leaves the window (dragged along the edge), centre lock, Shift + left click = centre at the click.
    private static boolean rtsLarge = false, rtsLocked = false, rtsCentred = false;
    private static double rtsCx, rtsCz;

    /** Re-centre the window at (x, z) and unlock (RoN forceMapCentre). */
    public static void recentre(double x, double z) { rtsLocked = false; rtsCx = x; rtsCz = z; rtsCentred = true; lastBuildTick = -1000; }

    private static void panToCamera() {
        double half = TEX * (rtsLarge ? 2.0D : 1.0D) / 2.0D;
        double fx = RtsCamera.focusX(), fz = RtsCamera.focusZ();
        if (!rtsCentred) { rtsCx = fx; rtsCz = fz; rtsCentred = true; return; }
        if (rtsLocked) return;
        double ox = rtsCx, oz = rtsCz;
        if (fx > rtsCx + half) rtsCx = fx - half; else if (fx < rtsCx - half) rtsCx = fx + half;       // camera leaves the window: the centre follows the edge (RoN updateMapTexture)
        if (fz > rtsCz + half) rtsCz = fz - half; else if (fz < rtsCz - half) rtsCz = fz + half;
        if (ox != rtsCx || oz != rtsCz) lastBuildTick = -1000;
    }

    private static final ResourceLocation TEXTURE_ID = new ResourceLocation(Aoe2Mod.MODID, "minimap");
    private static DynamicTexture texture;
    private static boolean visible = true;
    private static int zoom = 1;
    private static int lastBuildTick = -1000;
    private static int originX, originZ;                      // top-left corner (block) of the drawn area
    private static double texStep = 1.0D;                      // blocks / pixel of the texture (RTS camera: the whole map fits the texture)
    private static final List<Marker> BUILDINGS = new ArrayList<>();

    private record Marker(int x, int z, int color, boolean built, java.util.UUID owner, int half, boolean tc) {}
    private static double centerX, centerZ;                   // minimap centre: RTS camera if on, otherwise the player
    private record Source(int id, double x, double z, double r) {}

    private static final int CELL = 2;                              // exploration memory: 1 cell = 2x2 blocks
    private static final int VIS_PLAYER = 40, VIS_UNIT = 30, VIS_VILLAGER = 24, VIS_BUILDING = 32;
    /** Explored area: per dimension → chunk → 64 cells (8x8), each cell = 0x1000000 | rgb, 0 = unknown. */
    private static final java.util.Map<String, java.util.Map<Long, int[]>> EXPLORED = new java.util.HashMap<>();
    private static final java.util.Map<Integer, double[]> LAST_SCAN = new java.util.HashMap<>();
    private static final List<Source> SOURCES = new ArrayList<>();
    private static boolean dirty;
    private static int lastSaveTick;
    private static String worldKey = null;

    private Minimap() {}

    // ------------------------------------------------------------------ register
    @Mod.EventBusSubscriber(modid = Aoe2Mod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ModBus {
        @SubscribeEvent
        public static void onKeys(RegisterKeyMappingsEvent event) {
            event.register(TOGGLE);
            event.register(ZOOM_IN);
            event.register(ZOOM_OUT);
            event.register(LOCK);
            event.register(NIGHT);
        }

        @SubscribeEvent
        public static void onOverlay(RegisterGuiOverlaysEvent event) {
            event.registerAboveAll("minimap", (gui, g, partialTick, width, height) -> {
                Minecraft mc = Minecraft.getInstance();
                if (!visible || mc.options.hideGui || mc.player == null || mc.level == null || mc.options.renderDebug) return;
                render(g, mc, width, height, partialTick);
            });
        }
    }

    @Mod.EventBusSubscriber(modid = Aoe2Mod.MODID, value = Dist.CLIENT)
    public static class ForgeBus {
        @SubscribeEvent
        public static void onTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) return;
            while (TOGGLE.consumeClick()) visible = !visible;
            while (ZOOM_IN.consumeClick()) { if (RtsCamera.active) rtsLarge = false; else zoom = Math.max(0, zoom - 1); lastBuildTick = -1000; }
            while (ZOOM_OUT.consumeClick()) { if (RtsCamera.active) rtsLarge = true; else zoom = Math.min(BLOCKS_PER_PIXEL.length - 1, zoom + 1); lastBuildTick = -1000; }
            while (LOCK.consumeClick()) { rtsLocked = !rtsLocked; }
            while (NIGHT.consumeClick()) {
                nightMode = (nightMode + 1) % 3;
                lastBuildTick = -1000;
                var pl = Minecraft.getInstance().player;
                if (pl != null) pl.displayClientMessage(Component.translatable("gui.aoe2.minimap.night." + nightMode), true);
            }
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null && dirty && mc.player.tickCount - lastSaveTick > 1200) save(mc);
        }

        @SubscribeEvent
        public static void onLogin(net.minecraftforge.client.event.ClientPlayerNetworkEvent.LoggingIn event) {
            Minecraft mc = Minecraft.getInstance();
            EXPLORED.clear();
            LAST_SCAN.clear();
            lastBuildTick = -1000;
            worldKey = keyOf(mc);
            load();
        }

        @SubscribeEvent
        public static void onLogout(net.minecraftforge.client.event.ClientPlayerNetworkEvent.LoggingOut event) {
            if (dirty) save(Minecraft.getInstance());
            EXPLORED.clear();
            LAST_SCAN.clear();
            worldKey = null;
        }
    }

    // ------------------------------------------------------------------ map centre
    private static void updateCenter(Minecraft mc) {
        if (RtsCamera.active) { centerX = RtsCamera.focusX(); centerZ = RtsCamera.focusZ(); }
        else { centerX = mc.player.getX(); centerZ = mc.player.getZ(); }
    }

    /** Half side (blocks) of the footprint of the building with core type `kind`. */
    private static int halfOf(com.aoe2mod.economy.AreaKind kind) {
        for (com.aoe2mod.building.Building b : com.aoe2mod.building.Building.values()) {
            if (b.core == kind) return Math.max(b.width, b.depth) / 2;
        }
        return 2;
    }

    // ------------------------------------------------------------------ draw terrain
    private static java.util.Map<Long, int[]> explored(Minecraft mc) {
        return EXPLORED.computeIfAbsent(mc.level.dimension().location().toString(), k -> new java.util.HashMap<>());
    }

    private static int cellIndex(int wx, int wz) { return ((wz >> 1) & 7) * 8 + ((wx >> 1) & 7); }
    private static long chunkKey(int wx, int wz) { return ChunkPos.asLong(wx >> 4, wz >> 4); }

    private static boolean visible(double x, double z) {
        if (!ClientMatch.fogOn()) return true;                                  // lobby fog off: see all units
        for (Source s : SOURCES) {
            double dx = x - s.x, dz = z - s.z;
            if (dx * dx + dz * dz <= s.r * s.r) return true;
        }
        return false;
    }

    // ------------------------------------------------------------------ shared with the in-world fog of war (Fog)
    /** (x, z) is within the player's vision (own soldiers, villagers, buildings). */
    public static boolean isVisible(double x, double z) { return visible(x, z); }

    /** Like isVisible but widens vision by `margin` blocks (for hysteresis at the fog edge). */
    public static boolean isVisibleNear(double x, double z, double margin) {
        if (!ClientMatch.fogOn()) return true;
        for (Source s : SOURCES) {
            double dx = x - s.x, dz = z - s.z, r = s.r + margin;
            if (dx * dx + dz * dz <= r * r) return true;
        }
        return false;
    }

    /** Has cell (wx, wz) ever been explored (including currently visible)? Call after updateVision. */
    public static boolean isExplored(Minecraft mc, int wx, int wz) {
        int[] cells = explored(mc).get(chunkKey(wx, wz));
        return cells != null && (cells[cellIndex(wx, wz)] & 0x1000000) != 0;
    }

    /** Current vision sources: {x, z, radius}. */
    public static List<double[]> visionSources() {
        List<double[]> out = new ArrayList<>(SOURCES.size());
        for (Source s : SOURCES) out.add(new double[]{s.x, s.z, s.r});
        return out;
    }

    /**
     * Update vision sources and explored area without drawing the minimap: scan buildings around the RTS camera (±160 blocks),
     * collect vision sources then remember the terrain. Fog calls it every 10 ticks while the RTS camera is on.
     */
    public static void updateVision(Minecraft mc) {
        if (mc.player == null || mc.level == null) return;
        scanBuildings(mc, Mth.floor(RtsCamera.focusX()) - 160, Mth.floor(RtsCamera.focusZ()) - 160, 320);
        collectSources(mc);
        explore(mc);
    }

    // Allies' shared vision (server sends every second): x, z, type (0 player, 1 soldier, 2 villager, 3 building)
    private static float[] allyX = new float[0], allyZ = new float[0];
    private static byte[] allyType = new byte[0];

    public static void setAllyVision(float[] xs, float[] zs, byte[] types) { allyX = xs; allyZ = zs; allyType = types; }

    // OWN troops far away (no client entity): the server sends positions, the minimap draws dots and treats them as vision (Scout scouting)
    private static int[] farId = new int[0];
    private static float[] farX = new float[0], farZ = new float[0];
    private static byte[] farType = new byte[0];

    /** /aoe2 newgame: forget the explored map. */
    public static void resetExplored() {
        EXPLORED.clear();
        LAST_SCAN.clear();
        lastBuildTick = -1000;
        dirty = true;
    }

    public static void setOwnFar(int[] ids, float[] xs, float[] zs, byte[] types) { farId = ids; farX = xs; farZ = zs; farType = types; }

    private static boolean farRemote(Minecraft mc, int i) { return mc.level.getEntity(farId[i]) == null; }

    /** Team bonus: Franks = Knight / Cavalier / Paladin +2 tiles; Mongols = Scout / Light Cavalry / Hussar +2 tiles (1 tile = 2 blocks). */
    private static double losBonus(Entity e) {
        if (!(e instanceof AoeUnitEntity u)) return 0;
        String id = u.getUnit().id;
        var team = com.aoe2mod.tech.ClientTech.team;
        if (team.contains("franks") && (id.equals("knight") || id.equals("cavalier") || id.equals("paladin"))) return 4;
        if (team.contains("mongols") && (id.equals("scout_cavalry") || id.equals("light_cavalry") || id.equals("hussar"))) return 4;
        return 0;
    }

    /** Vision: the player, own soldiers/villagers and own buildings (like AoE2 line of sight). */
    private static void collectSources(Minecraft mc) {
        SOURCES.clear();
        Player me = mc.player;
        SOURCES.add(new Source(-1, me.getX(), me.getZ(), VIS_PLAYER));
        for (Entity e : mc.level.entitiesForRendering()) {
            java.util.Optional<java.util.UUID> o = e instanceof AoeUnitEntity u ? u.getOwnerUUID()
                    : e instanceof VillagerUnit v ? v.getOwnerUUID() : java.util.Optional.empty();
            if (o.isPresent() && o.get().equals(me.getUUID()))
                SOURCES.add(new Source(e.getId(), e.getX(), e.getZ(), e instanceof VillagerUnit ? VIS_VILLAGER : VIS_UNIT + losBonus(e)));
        }
        // Town Watch / Town Patrol: each tech adds 8 blocks of vision to every building (AoE2: +4 tiles)
        double bR = VIS_BUILDING + (com.aoe2mod.tech.ClientTech.techs.contains("town_watch") ? 8 : 0)
                + (com.aoe2mod.tech.ClientTech.techs.contains("town_patrol") ? 8 : 0);
        for (Marker m : BUILDINGS)
            if (m.built && me.getUUID().equals(m.owner))
                SOURCES.add(new Source(-2 - (m.x * 31 + m.z), m.x + 0.5, m.z + 0.5, bR + (m.tc && "chinese".equals(com.aoe2mod.tech.ClientTech.civ) ? 14 : 0)));   // Chinese: Town Center +7 tiles (14 blocks)
        int[] tcs = ClientMatch.tcs;                                               // lobby "reveal Town Centers" on: like RoN, everyone sees starting positions
        for (int i = 0; i + 1 < tcs.length; i += 2) SOURCES.add(new Source(-3000000 - i, tcs[i] + 0.5, tcs[i + 1] + 0.5, 20));
        for (int i = 0; i < farId.length; i++)                                    // own troops far away: vision as when near
            if (farRemote(mc, i)) SOURCES.add(new Source(farId[i], farX[i], farZ[i], farType[i] == 2 ? VIS_VILLAGER : VIS_UNIT));
        for (int i = 0; i < allyX.length; i++) {                                  // allies share vision: same radius as own
            double r = switch (allyType[i]) { case 0 -> VIS_PLAYER; case 2 -> VIS_VILLAGER; case 3 -> VIS_BUILDING; default -> VIS_UNIT; };
            SOURCES.add(new Source(-1000000 - i, allyX[i], allyZ[i], r));
        }
    }

    /** Remember terrain around each vision source (2-block resolution), rescan only when the source moved. */
    private static void explore(Minecraft mc) {
        var map = explored(mc);
        var level = mc.level;
        for (Source s : SOURCES) {
            double[] last = LAST_SCAN.get(s.id);
            if (last != null && Math.abs(last[0] - s.x) < 5 && Math.abs(last[1] - s.z) < 5) continue;
            LAST_SCAN.put(s.id, new double[]{s.x, s.z});
            int r = (int) s.r;
            for (int wz = Mth.floor(s.z) - r; wz <= s.z + r; wz += CELL) {
                for (int wx = Mth.floor(s.x) - r; wx <= s.x + r; wx += CELL) {
                    double dx = wx - s.x, dz = wz - s.z;
                    if (dx * dx + dz * dz > s.r * s.r) continue;
                    int rgb = sampleColor(level, wx & ~1, wz & ~1, CELL);
                    if (rgb < 0) continue;
                    int[] cells = map.computeIfAbsent(chunkKey(wx, wz), k -> new int[64]);
                    cells[cellIndex(wx, wz)] = 0x1000000 | rgb;
                    dirty = true;
                }
            }
        }
        if (LAST_SCAN.size() > SOURCES.size() + 16) {
            java.util.Set<Integer> alive = new java.util.HashSet<>();
            for (Source s : SOURCES) alive.add(s.id);
            LAST_SCAN.keySet().retainAll(alive);
        }
    }

    private static int dim(int rgb) {                                // explored but no longer visible: dark grey
        int r = (rgb >> 16) & 255, g = (rgb >> 8) & 255, b = rgb & 255;
        int gray = (r * 3 + g * 4 + b * 2) / 9;
        return scale((((r + gray) / 2) << 16) | (((g + gray) / 2) << 8) | ((b + gray) / 2), 0.55F);
    }

    /** Buildings (and construction sites) in loaded chunks of the `span`-block square at corner (ox, oz). */
    private static void scanBuildings(Minecraft mc, int ox, int oz, int span) {
        var level = mc.level;
        BUILDINGS.clear();
        for (int cx = (ox >> 4); cx <= ((ox + span) >> 4); cx++) {
            for (int cz = (oz >> 4); cz <= ((oz + span) >> 4); cz++) {
                if (!(level.getChunk(cx, cz, ChunkStatus.FULL, false) instanceof net.minecraft.world.level.chunk.LevelChunk c)) continue;
                for (BlockEntity be : c.getBlockEntities().values()) {
                    if (be instanceof OwnedBlockEntity ob && !ob.getKind().placeable) {
                        BUILDINGS.add(new Marker(be.getBlockPos().getX(), be.getBlockPos().getZ(),
                                ownerColor(mc, ob.getOwner()), true, ob.getOwner(), halfOf(ob.getKind()), ob.getKind() == com.aoe2mod.economy.AreaKind.TOWN_CENTER));
                    } else if (be instanceof ConstructionSiteBlockEntity cs) {                       // v305: construction sites also get a player-colour square (no longer grey)
                        var a = cs.area();
                        int half = a == null ? 3 : Math.max(1, (int) (Math.max(a.getXsize(), a.getZsize()) / 2.0D));
                        BUILDINGS.add(new Marker(be.getBlockPos().getX(), be.getBlockPos().getZ(), ownerColor(mc, cs.getOwner()), false, cs.getOwner(), half, false));
                    }
                }
            }
        }
    }

    private static void rebuild(Minecraft mc) {
        if (texture == null) {
            texture = new DynamicTexture(new NativeImage(NativeImage.Format.RGBA, TEX, TEX, true));
            mc.getTextureManager().register(TEXTURE_ID, texture);
        }
        Player player = mc.player;
        updateCenter(mc);
        double mapCx = centerX, mapCz = centerZ;
        if (RtsCamera.active) {                                           // v884 (RoN): fixed-size map window, centre moves only when the camera leaves it
            panToCamera();
            mapCx = rtsCx;
            mapCz = rtsCz;
            texStep = rtsLarge ? 2.0D : 1.0D;
        } else {
            texStep = BLOCKS_PER_PIXEL[zoom];
        }
        int step = Math.max(1, (int) Math.round(texStep));
        originX = Mth.floor(mapCx - TEX * texStep / 2.0D);
        originZ = Mth.floor(mapCz - TEX * texStep / 2.0D);
        var level = mc.level;

        scanBuildings(mc, originX, originZ, (int) (TEX * texStep));
        collectSources(mc);
        explore(mc);

        var map = explored(mc);
        NativeImage img = texture.getPixels();
        for (int pz = 0; pz < TEX; pz++) {
            for (int px = 0; px < TEX; px++) {
                int wx = originX + (int) (px * texStep), wz = originZ + (int) (pz * texStep);
                int rgb = 0x000000;                                            // unexplored
                boolean live = visible(wx + step / 2.0, wz + step / 2.0);
                int c = live ? sampleColor(level, wx, wz, step) : -1;
                if (c >= 0) {
                    rgb = c;
                } else {
                    int[] cells = map.get(chunkKey(wx, wz));
                    int cell = cells == null ? 0 : cells[cellIndex(wx, wz)];
                    if ((cell & 0x1000000) != 0) rgb = dim(cell & 0xFFFFFF);
                }
                img.setPixelRGBA(px, pz, 0xFF000000 | ((rgb & 0xFF) << 16) | (rgb & 0xFF00) | ((rgb >> 16) & 0xFF));
            }
        }
        drawNightCircles(img, texStep, originX, originZ);
        texture.upload();
    }

    /**
     * v893 (RoN updateNightCircles): draw a 2-pixel black circle around each night source (LocalNight.zones: x, z, block radius).
     * NO_OVERLAPS drops arc parts inside another source's circle (RoN getCircleWithCulledOverlaps); OFF draws none.
     */
    private static void drawNightCircles(NativeImage img, double step, int ox, int oz) {
        if (nightMode == 2) return;
        List<int[]> zs = LocalNight.zones();
        for (int[] z : zs) {
            double rPx = z[2] / step;
            if (rPx < 2) continue;
            int n = (int) Math.ceil(2 * Math.PI * rPx * 2);
            for (int i = 0; i < n; i++) {
                double ang = i * 2 * Math.PI / n;
                double wx = z[0] + Math.cos(ang) * z[2], wz = z[1] + Math.sin(ang) * z[2];
                if (nightMode == 1) {
                    boolean covered = false;
                    for (int[] o : zs) {
                        if (o == z) continue;
                        double dx = wx - o[0], dz = wz - o[1];
                        if (dx * dx + dz * dz < (double) o[2] * o[2]) { covered = true; break; }
                    }
                    if (covered) continue;
                }
                int px = (int) Math.floor((wx - ox) / step), pz = (int) Math.floor((wz - oz) / step);
                for (int k = 0; k < 3; k++) {                                       // thickness like RoN: (x,z), (x-1,z), (x,z-1)
                    int qx = k == 1 ? px - 1 : px, qz = k == 2 ? pz - 1 : pz;
                    if (qx >= 0 && qx < TEX && qz >= 0 && qz < TEX) img.setPixelRGBA(qx, qz, 0xFF000000);
                }
            }
        }
    }

    /** Terrain colour of block column (wx,wz); -1 if the chunk isn't loaded. */
    static int sampleColor(net.minecraft.world.level.Level level, int wx, int wz, int step) {
        ChunkAccess chunk = level.getChunk(wx >> 4, wz >> 4, ChunkStatus.FULL, false);
        if (chunk == null) return -1;
        int top = chunk.getHeight(Heightmap.Types.WORLD_SURFACE, wx & 15, wz & 15);
        BlockPos pos = new BlockPos(wx, top - 1, wz);
        return colorOf(level, chunk, chunk.getBlockState(pos), pos, wx, wz, top, step);
    }

    private static int colorOf(net.minecraft.world.level.Level level, ChunkAccess chunk, BlockState st, BlockPos pos,
                               int wx, int wz, int top, int step) {
        if (st.is(net.minecraft.world.level.block.Blocks.PUMPKIN) || st.is(net.minecraft.world.level.block.Blocks.CARVED_PUMPKIN)) return 0xE0861A;   // v323: pumpkin patch = berry patch
        if (st.is(net.minecraft.world.level.block.Blocks.MELON)) return 0x8FC23A;
        if (st.getBlock() instanceof DepositBlock d) {                           // highlighted resource deposits
            return switch (d.kind) {
                case GOLD -> 0xFFD23C;
                case STONE -> 0xB4B4BE;
                case BERRIES -> 0xD02850;
                case FISH -> 0x60E0F0;
            };
        }
        int base;
        if (!st.getFluidState().isEmpty() && st.getFluidState().is(net.minecraft.tags.FluidTags.WATER)) {
            int floor = chunk.getHeight(Heightmap.Types.OCEAN_FLOOR, wx & 15, wz & 15);
            int depth = Mth.clamp(top - floor, 1, 14);
            float k = 1.0F - depth * 0.035F;
            return scale(0x3E78C8, k);
        }
        base = st.getMapColor(level, pos).col;
        if (base == 0) return 0x0B0E12;
        // raised-map shading: light from the northwest, compare height with the north and west cells
        int nz = wz - step, wx2 = wx - step;
        ChunkAccess nc = level.getChunk(wx >> 4, nz >> 4, ChunkStatus.FULL, false);
        ChunkAccess wc = level.getChunk(wx2 >> 4, wz >> 4, ChunkStatus.FULL, false);
        float k = 1.0F;
        if (nc != null) k += 0.11F * Mth.clamp(top - nc.getHeight(Heightmap.Types.WORLD_SURFACE, wx & 15, nz & 15), -3, 3);
        if (wc != null) k += 0.07F * Mth.clamp(top - wc.getHeight(Heightmap.Types.WORLD_SURFACE, wx2 & 15, wz & 15), -3, 3);
        k = Mth.clamp(k, 0.68F, 1.28F);
        return scale(base, k);
    }

    private static int scale(int rgb, float k) {
        int r = Mth.clamp((int) (((rgb >> 16) & 255) * k), 0, 255);
        int g = Mth.clamp((int) (((rgb >> 8) & 255) * k), 0, 255);
        int b = Mth.clamp((int) ((rgb & 255) * k), 0, 255);
        return (r << 16) | (g << 8) | b;
    }

    // ------------------------------------------------------------------ save/load explored area
    private static String keyOf(Minecraft mc) {
        String raw;
        if (mc.getSingleplayerServer() != null) raw = "sp_" + mc.getSingleplayerServer().getWorldData().getLevelName();
        else if (mc.getCurrentServer() != null) raw = "mp_" + mc.getCurrentServer().ip;
        else raw = "unknown";
        return raw.replaceAll("[^A-Za-z0-9_.-]", "_");
    }

    private static java.io.File file() {
        java.io.File dir = new java.io.File(Minecraft.getInstance().gameDirectory, "aoe2_minimap");
        dir.mkdirs();
        return new java.io.File(dir, worldKey + ".bin");
    }

    private static void save(Minecraft mc) {
        if (worldKey == null) return;
        try (java.io.DataOutputStream out = new java.io.DataOutputStream(new java.io.BufferedOutputStream(
                new java.util.zip.GZIPOutputStream(new java.io.FileOutputStream(file()))))) {
            out.writeInt(EXPLORED.size());
            for (var d : EXPLORED.entrySet()) {
                out.writeUTF(d.getKey());
                out.writeInt(d.getValue().size());
                for (var c : d.getValue().entrySet()) {
                    out.writeLong(c.getKey());
                    for (int v : c.getValue()) out.writeInt(v);
                }
            }
            dirty = false;
            if (mc.player != null) lastSaveTick = mc.player.tickCount;
        } catch (java.io.IOException e) {
            com.mojang.logging.LogUtils.getLogger().warn("[aoe2] Could not save minimap", e);
        }
    }

    private static void load() {
        java.io.File f = file();
        if (!f.exists()) return;
        try (java.io.DataInputStream in = new java.io.DataInputStream(new java.io.BufferedInputStream(
                new java.util.zip.GZIPInputStream(new java.io.FileInputStream(f))))) {
            int dims = in.readInt();
            for (int i = 0; i < dims; i++) {
                String dim = in.readUTF();
                int n = in.readInt();
                var map = new java.util.HashMap<Long, int[]>();
                for (int j = 0; j < n; j++) {
                    long key = in.readLong();
                    int[] cells = new int[64];
                    for (int k = 0; k < 64; k++) cells[k] = in.readInt();
                    map.put(key, cells);
                }
                EXPLORED.put(dim, map);
            }
        } catch (java.io.IOException e) {
            com.mojang.logging.LogUtils.getLogger().warn("[aoe2] Could not read minimap", e);
        }
    }

    // ------------------------------------------------------------------ player colour
    private static int colorOfTeam(Team team, int fallback) {
        if (team != null && team.getName().startsWith("aoe2_")) {
            for (PlayerColor c : PlayerColor.values()) if (team.getName().equals(c.teamName())) return c.rgb;
        }
        if (team != null && team.getColor() != null && team.getColor().getColor() != null) return team.getColor().getColor();   // v311: teams usually have chat colours
        return fallback;
    }

    private static final java.util.Map<java.util.UUID, Integer> OWNER_COLORS = new java.util.HashMap<>();   // v308: building owner colour learned from their player's / soldiers' team

    /** Owner colour: player's team, lobby slot colour (own), or learned from a same-owner soldier's team; unknown is grey. */
    private static int ownerColor(Minecraft mc, java.util.UUID owner) {
        if (owner == null) return 0xB0B0B0;
        Player p = mc.level.getPlayerByUUID(owner);
        if (p != null) {
            int c = colorOfTeam(p.getTeam(), -1);
            if (c != -1) { OWNER_COLORS.put(owner, c); return c; }
        }
        if (mc.player != null && owner.equals(mc.player.getUUID()) && ClientMatch.mySlot >= 0 && ClientMatch.mySlot < ClientMatch.color.length) {
            PlayerColor[] all = PlayerColor.values();
            int ci = ClientMatch.color[ClientMatch.mySlot];
            if (ci >= 0 && ci < all.length) { OWNER_COLORS.put(owner, all[ci].rgb); return all[ci].rgb; }
        }
        Integer known = OWNER_COLORS.get(owner);
        if (known != null) return known;
        for (Entity e : mc.level.entitiesForRendering()) {
            java.util.Optional<java.util.UUID> o = e instanceof AoeUnitEntity u ? u.getOwnerUUID() : e instanceof VillagerUnit v ? v.getOwnerUUID() : java.util.Optional.empty();
            if (o.isPresent() && o.get().equals(owner)) {
                int c = colorOfTeam(e.getTeam(), -1);
                if (c != -1) { OWNER_COLORS.put(owner, c); return c; }
            }
        }
        PlayerColor[] all = PlayerColor.values();                                          // v311: unknown colour -> stable colour from UUID, never grey
        int rgb = all[Math.floorMod(owner.hashCode(), all.length)].rgb;
        if (mc.player != null && owner.equals(mc.player.getUUID())) rgb = all[0].rgb;
        return rgb;
    }

    // ------------------------------------------------------------------ draw HUD
    /** Point (block) → screen coordinates relative to the diamond centre; null if outside the diamond. */
    private static float[] project(double dx, double dz) {
        float k = (float) SIZE / TEX;
        float x = (float) (dx / BLOCKS_PER_PIXEL[zoom]) * k, y = (float) (dz / BLOCKS_PER_PIXEL[zoom]) * k;
        float xr = (x - y) * 0.70710678F, yr = (x + y) * 0.70710678F * 0.5F;
        float hw = SIZE * 0.70710678F, hh = hw * 0.5F;
        if (Math.abs(xr) / hw + Math.abs(yr) / hh > 0.97F) return null;
        return new float[]{xr, yr};
    }

    private static void dot(GuiGraphics g, int cx, int cy, double dx, double dz, int rgb, int r) { dot(g, cx, cy, dx, dz, rgb, r, 0xFF000000); }

    private static void dot(GuiGraphics g, int cx, int cy, double dx, double dz, int rgb, int r, int border) {
        float[] p = project(dx, dz);
        if (p == null) return;
        int x = cx + Math.round(p[0]), y = cy + Math.round(p[1]);
        g.fill(x - r - 1, y - r - 1, x + r + 2, y + r + 2, border);
        g.fill(x - r, y - r, x + r + 1, y + r + 1, 0xFF000000 | rgb);
    }

    private static void render(GuiGraphics g, Minecraft mc, int width, int height, float partialTick) {
        if (texture == null || mc.player.tickCount - lastBuildTick >= (RtsCamera.active ? com.aoe2mod.ClientConfig.MINIMAP_REFRESH.get() : Math.max(10, com.aoe2mod.ClientConfig.MINIMAP_REFRESH.get() / 2)) || mc.player.tickCount < lastBuildTick) {
            rebuild(mc);
            lastBuildTick = mc.player.tickCount;
        }
        if (RtsCamera.active) { panToCamera(); renderSquare(g, mc, width, height); return; }
        int halfW = Math.round(SIZE * 0.70710678F);
        int cx = width - halfW - 10, cy = height - Math.round(halfW * 0.5F) - 12;
        updateCenter(mc);
        double px = centerX, pz = centerZ;

        // frame + terrain (square rotated 45° then squashed vertically 1/2 = 2:1 diamond)
        g.pose().pushPose();
        g.pose().translate(cx, cy, 0);
        g.pose().scale(1.0F, 0.5F, 1.0F);
        g.pose().mulPose(Axis.ZP.rotationDegrees(45.0F));
        int h = SIZE / 2;
        g.fill(-h - 4, -h - 4, h + 4, h + 4, 0xFF1A1208);
        g.fill(-h - 2, -h - 2, h + 2, h + 2, AlertClient.flashing() ? 0xFFFF2020 : 0xFFB08A3C);
        g.fill(-h - 1, -h - 1, h + 1, h + 1, 0xFF3B2C1A);
        // player position offset from the texture centre (rebuilt only every 0.5 s)
        float k = (float) SIZE / TEX;
        float offX = (float) ((originX + TEX * BLOCKS_PER_PIXEL[zoom] / 2.0 - px) / BLOCKS_PER_PIXEL[zoom]) * k;
        float offZ = (float) ((originZ + TEX * BLOCKS_PER_PIXEL[zoom] / 2.0 - pz) / BLOCKS_PER_PIXEL[zoom]) * k;
        g.pose().translate(offX, offZ, 0);
        g.blit(TEXTURE_ID, -h, -h, SIZE, SIZE, 0, 0, TEX, TEX, TEX, TEX);
        // buildings: footprint with a player-colour border (drawn in map coordinates so it rotates with terrain)
        int stepNow = BLOCKS_PER_PIXEL[zoom];
        for (Marker m : BUILDINGS) {
            if (!(mc.player.getUUID().equals(m.owner) || visible(m.x + 0.5, m.z + 0.5))) continue;
            double hf = m.half * 0.6D;                                       // v305: building squares smaller (60%)
            int x0 = Math.round((float) (m.x + 0.5D - hf - originX) / (float) stepNow * k) - h, x1 = Math.round((float) (m.x + 0.5D + hf - originX) / (float) stepNow * k) - h;
            int z0 = Math.round((float) (m.z + 0.5D - hf - originZ) / (float) stepNow * k) - h, z1 = Math.round((float) (m.z + 0.5D + hf - originZ) / (float) stepNow * k) - h;
            int minSz = m.color == 0xB0B0B0 ? 2 : 3;                                  // v351: neutral buildings (unknown owner) smaller
            if (x1 - x0 < minSz) { x1 = x0 + minSz; }
            if (z1 - z0 < minSz) { z1 = z0 + minSz; }
            int rgb = m.color;
            g.fill(x0 - 1, z0 - 1, x1 + 1, z1 + 1, 0xFF000000);                           // v308: solid player-colour square, black border
            g.fill(x0, z0, x1, z1, (m.built ? 0xFF000000 : 0xC0000000) | rgb);
        }
        // RTS camera: trapezoid of the viewed area (screen corners projected to the ground), rotated with the camera
        if (RtsCamera.active) {
            double[] c = RtsCamera.groundCorners();
            float[] mx = new float[4], mz = new float[4];
            for (int i = 0; i < 4; i++) {
                mx[i] = (float) ((c[i * 2] - originX) / stepNow * k) - h;
                mz[i] = (float) ((c[i * 2 + 1] - originZ) / stepNow * k) - h;
            }
            for (int i = 0; i < 4; i++) mapLine(g, mx[i], mz[i], mx[(i + 1) % 4], mz[(i + 1) % 4], 0xFFFFFFFF);
        }
        g.pose().popPose();

        // units
        double range = TEX * BLOCKS_PER_PIXEL[zoom] / 2.0;
        for (Entity e : mc.level.entitiesForRendering()) {
            if (e == mc.player || e.distanceToSqr(px, e.getY(), pz) > range * range) continue;
            int color;
            int r = 0;                                                     // v305: smaller soldier dots (1px + border)
            boolean seen = visible(e.getX(), e.getZ());
            if (e instanceof AoeUnitEntity || e instanceof VillagerUnit) {
                if (!seen) continue;
                if (e.getTeam() == null) {                                           // v351: neutral units (no team): small grey dot
                    float[] pn = project(e.getX() - px, e.getZ() - pz);
                    if (pn != null) tiny(g, cx + pn[0], cy + pn[1], 0x909090);
                    continue;
                }
                color = colorOfTeam(e.getTeam(), 0x909090);
            } else if (e instanceof WildGameEntity) {
                if (!seen) continue;
                float[] pt = project(e.getX() - px, e.getZ() - pz);                  // v351: game is just a small 2x2 dot without border
                if (pt != null) tiny(g, cx + pt[0], cy + pt[1], 0xE8963C);
                continue;
            } else if (e instanceof Player) {
                if (!seen) continue;
                color = colorOfTeam(e.getTeam(), 0xFFFFFF);
                r = 2;
            } else continue;
            dot(g, cx, cy, e.getX() - px, e.getZ() - pz, color, r, CommandScreen.isSelected(e.getId()) ? 0xFFFFFFFF : 0xFF000000);
        }

        for (double[] pg : AlertClient.active()) {                                  // under-attack alert: flashing red dot
            double dx = pg[0] - px, dz = pg[1] - pz;
            if (dx * dx + dz * dz > range * range) continue;
            dot(g, cx, cy, dx, dz, 0xFF2020, 3, 0xFFFFFFFF);
        }
        for (double[] pg : AlertClient.rings()) {                                   // shrinking square where attacked
            float[] pp = project(pg[0] - px, pg[1] - pz);
            if (pp == null) continue;
            ring(g, cx + Math.round(pp[0]), cy + Math.round(pp[1]), pg[2]);
        }
        for (int i = 0; i < farId.length; i++) {                                    // own troops far away (no client entity)
            if (!farRemote(mc, i)) continue;
            double dx = farX[i] - px, dz = farZ[i] - pz;
            if (dx * dx + dz * dz > range * range) continue;
            dot(g, cx, cy, dx, dz, colorOfTeam(mc.player.getTeam(), 0x909090), 0, CommandScreen.isSelected(farId[i]) ? 0xFFFFFFFF : 0xFF000000);
        }

        // player: white dot with colour border + look direction line (real standing spot, may be off-centre when the RTS camera is far)
        int me = colorOfTeam(mc.player.getTeam(), 0xFFFFFF);
        double yaw = Math.toRadians(mc.player.getYRot());
        double ox = mc.player.getX() - px, oz = mc.player.getZ() - pz;
        if (!RtsCamera.active) {
            for (int i = 3; i <= 7; i++) {
                dot(g, cx, cy, ox - Math.sin(yaw) * i * BLOCKS_PER_PIXEL[zoom], oz + Math.cos(yaw) * i * BLOCKS_PER_PIXEL[zoom], 0xFFFFFF, 0);
            }
        }
        float[] pp = project(ox, oz);
        if (pp != null) {
            int x = cx + Math.round(pp[0]), y = cy + Math.round(pp[1]);
            g.fill(x - 3, y - 3, x + 4, y + 4, 0xFF000000);
            g.fill(x - 2, y - 2, x + 3, y + 3, 0xFF000000 | me);
            g.fill(x - 1, y - 1, x + 2, y + 2, 0xFFFFFFFF);
        }
        // north indicator
        g.drawString(mc.font, "N", cx - 2, cy - Math.round(halfW * 0.5F) - 10, 0xFFE9C46A, true);
    }

    // ------------------------------------------------------------------ square RoN-style minimap (RTS camera)
    /** Side (GUI pixels) of the square minimap: big like RoN but at most half the screen height. */
    public static int squareSize(int height) {
        if (RtsCamera.active) return Math.max(64, Math.min(rtsLarge ? 240 : 120, height * 45 / 100));     // v894 (RoN mapGuiRadius 60 / 120): small 120, large 240 GUI pixels, at most half the screen
        return Math.max(64, Math.min(92, height * 11 / 50));
    }
    /** v815: RoN clock position: on the top-left corner of the square minimap, nudged up-left. */
    public static int clockX(int width, int height) { return sqX(width, height) - 12; }
    public static int clockY(int height) { return sqY(height) - 12; }
    public static boolean shown() { return visible; }

    private static int sqX(int width, int height) { return width - squareSize(height) - 6; }
    private static int sqY(int height) { return height - squareSize(height) - 6; }

    /** World (x, z) → GUI coordinates on the square minimap (north up, east right). */
    private static float[] sq(double wx, double wz, int width, int height) {
        double span = TEX * texStep;
        int s = squareSize(height);
        double u = (wx - originX) / span - 0.5D, v = (wz - originZ) / span - 0.5D;
        double phi = camPhi(), c = Math.cos(phi), sn = Math.sin(phi), k = camK(phi);
        double ru = (u * c - v * sn) * k, rv = (u * sn + v * c) * k;
        return new float[]{(float) (sqX(width, height) + (0.5D + ru) * s), (float) (sqY(height) + (0.5D + rv) * s)};
    }

    /**
     * v920 (like RoN: minimap content rotated -45 degrees to match the camera): the square map rotates with the RTS camera view so "up" on the minimap = "up" on screen.
     * Before, north was always up so with a rotated camera dragging / clicking on the minimap moved opposite to the view.
     * Clockwise angle (radians) of the map: the camera view (-sin yaw, cos yaw) must point to the top of the minimap.
     */
    private static double camPhi() { return Math.toRadians(180.0D - RtsCamera.yaw()); }

    /** Scale factor so the rotated image covers the square frame (like RoN: no empty corners). */
    private static double camK(double phi) { return Math.abs(Math.cos(phi)) + Math.abs(Math.sin(phi)); }

    /** Shrinking red square with white border (t: 0 -> 1 = 16px -> 3px radius). */
    private static void ring(GuiGraphics g, int x, int y, double t) {
        int r = Math.round((float) (16 - 13 * t));
        g.fill(x - r - 1, y - r - 1, x + r + 2, y - r + 1, 0xFFFFFFFF);
        g.fill(x - r - 1, y + r, x + r + 2, y + r + 2, 0xFFFFFFFF);
        g.fill(x - r - 1, y - r - 1, x - r + 1, y + r + 2, 0xFFFFFFFF);
        g.fill(x + r, y - r - 1, x + r + 2, y + r + 2, 0xFFFFFFFF);
        g.fill(x - r, y - r, x + r + 1, y - r + 1, 0xFFFF2020);
        g.fill(x - r, y + r, x + r + 1, y + r + 1, 0xFFFF2020);
        g.fill(x - r, y - r, x - r + 1, y + r + 1, 0xFFFF2020);
        g.fill(x + r, y - r, x + r + 1, y + r + 1, 0xFFFF2020);
    }

    /** v351: small dot for game / neutral units (no team): 2x2 pixels, no border, not to crowd out both armies. */
    private static void tiny(GuiGraphics g, float cx, float cy, int rgb) {
        int x = Math.round(cx), y = Math.round(cy);
        g.fill(x, y, x + 2, y + 2, 0xFF000000 | rgb);
    }

    private static void box(GuiGraphics g, float cx, float cy, int r, int rgb, int border) {
        int x = Math.round(cx), y = Math.round(cy);
        g.fill(x - r - 1, y - r - 1, x + r + 2, y + r + 2, border);
        g.fill(x - r, y - r, x + r + 1, y + r + 1, 0xFF000000 | rgb);
    }

    private static void renderSquare(GuiGraphics g, Minecraft mc, int width, int height) {
        int s = squareSize(height), x0 = sqX(width, height), y0 = sqY(height);
        if (AlertClient.flashing()) g.fill(x0 - 2, y0 - 2, x0 + s + 2, y0 + s + 2, 0xFFFF2020);      // v454: removed the multi-layer yellow frame, only a 1px black border (red on alert)
        g.fill(x0 - 1, y0 - 1, x0 + s + 1, y0 + s + 1, 0xFF000000);
        g.fill(x0, y0, x0 + s, y0 + s, 0xFF0A0A0A);
        g.enableScissor(x0, y0, x0 + s, y0 + s);
        {                                                                          // terrain rotated with the camera (v920)
            double phi = camPhi();
            g.pose().pushPose();
            g.pose().translate(x0 + s / 2.0F, y0 + s / 2.0F, 0.0F);
            g.pose().mulPose(Axis.ZP.rotation((float) phi));
            float kk = (float) camK(phi);
            g.pose().scale(kk, kk, 1.0F);
            g.blit(TEXTURE_ID, -s / 2, -s / 2, s, s, 0, 0, TEX, TEX, TEX, TEX);
            g.pose().popPose();
        }
        double span = TEX * texStep;
        // buildings: player-colour square, always at least 5px to be visible
        for (Marker m : BUILDINGS) {
            if (!(mc.player.getUUID().equals(m.owner) || visible(m.x + 0.5, m.z + 0.5))) continue;
            float[] p = sq(m.x + 0.5, m.z + 0.5, width, height);
            int r = Math.max(m.color == 0xB0B0B0 ? 0 : 1, Math.round((float) (m.half * 0.6D / span * s * camK(camPhi()))));   // v351: neutral buildings (unknown owner) smaller
            int rgb = m.color;
            g.fill(Math.round(p[0]) - r - 1, Math.round(p[1]) - r - 1, Math.round(p[0]) + r + 2, Math.round(p[1]) + r + 2, 0xFF000000);
            g.fill(Math.round(p[0]) - r, Math.round(p[1]) - r, Math.round(p[0]) + r + 1, Math.round(p[1]) + r + 1, (m.built ? 0xFF000000 : 0xC0000000) | rgb);
        }
        // units: 3x3 dot with black border (selected = white border), smaller orange game
        for (Entity e : mc.level.entitiesForRendering()) {
            if (e == mc.player) continue;
            int color, r = 0;
            if (e instanceof AoeUnitEntity || e instanceof VillagerUnit) {
                if (!visible(e.getX(), e.getZ())) continue;
                if (e.getTeam() == null) {                                           // v351: neutral units (no team): small grey dot
                    float[] pn = sq(e.getX(), e.getZ(), width, height);
                    tiny(g, pn[0], pn[1], 0x909090);
                    continue;
                }
                color = colorOfTeam(e.getTeam(), 0x909090);
            } else if (e instanceof WildGameEntity) {
                if (!visible(e.getX(), e.getZ())) continue;
                float[] pw = sq(e.getX(), e.getZ(), width, height);                  // v351: game is just a small 2x2 dot without border
                tiny(g, pw[0], pw[1], 0xE8963C);
                continue;
            } else continue;
            float[] p = sq(e.getX(), e.getZ(), width, height);
            box(g, p[0], p[1], r, color, CommandScreen.isSelected(e.getId()) ? 0xFFFFFFFF : 0xFF000000);
        }
        for (double[] pg : AlertClient.active()) {                                  // under-attack alert: flashing red dot
            float[] p = sq(pg[0], pg[1], width, height);
            box(g, p[0], p[1], 3, 0xFF2020, 0xFFFFFFFF);
        }
        for (double[] pg : AlertClient.rings()) {
            float[] p = sq(pg[0], pg[1], width, height);
            ring(g, Math.round(p[0]), Math.round(p[1]), pg[2]);
        }
        for (int i = 0; i < farId.length; i++) {                                    // own troops far away (no client entity)
            if (!farRemote(mc, i)) continue;
            float[] p = sq(farX[i], farZ[i], width, height);
            box(g, p[0], p[1], 0, colorOfTeam(mc.player.getTeam(), 0x909090), CommandScreen.isSelected(farId[i]) ? 0xFFFFFFFF : 0xFF000000);
        }
        // camera frame: screen corners projected to the ground
        double[] c = RtsCamera.groundCorners();
        float[] pts = new float[8];
        for (int i = 0; i < 4; i++) {
            float[] p = sq(c[i * 2], c[i * 2 + 1], width, height);
            pts[i * 2] = p[0];
            pts[i * 2 + 1] = p[1];
        }
        for (int i = 0; i < 4; i++) screenLine(g, pts[i * 2], pts[i * 2 + 1], pts[(i + 1) % 4 * 2], pts[(i + 1) % 4 * 2 + 1], 0xFFFFFFFF);
        g.disableScissor();
    }

    private static void screenLine(GuiGraphics g, float x0, float y0, float x1, float y1, int color) {
        float dx = x1 - x0, dy = y1 - y0;
        int n = Math.min(400, Math.max(1, (int) Math.ceil(Math.max(Math.abs(dx), Math.abs(dy)))));
        for (int i = 0; i <= n; i++) {
            int x = Math.round(x0 + dx * i / n), y = Math.round(y0 + dy * i / n);
            g.fill(x, y, x + 1, y + 1, color);
        }
    }

    /** 1-square line in (rotated) map coordinates, drawn with small squares. */
    private static void mapLine(GuiGraphics g, float x0, float z0, float x1, float z1, int color) {
        float dx = x1 - x0, dz = z1 - z0;
        int n = Math.max(1, (int) Math.ceil(Math.max(Math.abs(dx), Math.abs(dz))));
        n = Math.min(n, 400);
        for (int i = 0; i <= n; i++) {
            int x = Math.round(x0 + dx * i / n), z = Math.round(z0 + dz * i / n);
            g.fill(x, z, x + 1, z + 1, color);
        }
    }

    // ------------------------------------------------------------------ interaction (RTS camera)
    private static int centerX(int width) { return width - Math.round(SIZE * 0.70710678F) - 10; }
    private static int centerY(int height) { return height - Math.round(Math.round(SIZE * 0.70710678F) * 0.5F) - 12; }

    /** Whether the cursor (GUI coordinates) is on the minimap. */
    public static boolean contains(double mx, double my, int width, int height) {
        if (!visible) return false;
        if (RtsCamera.active) {
            int s = squareSize(height);
            return mx >= sqX(width, height) - 3 && mx <= sqX(width, height) + s + 3 && my >= sqY(height) - 3 && my <= sqY(height) + s + 3;
        }
        double hw = SIZE * 0.70710678D + 4, hh = hw * 0.5D;
        return Math.abs(mx - centerX(width)) / hw + Math.abs(my - centerY(height)) / hh <= 1.0D;
    }

    /** World point {x, z} under the cursor on the minimap; null if not on the map. */
    public static double[] screenToWorld(double mx, double my, int width, int height) {
        if (!contains(mx, my, width, height)) return null;
        if (RtsCamera.active) {
            int s = squareSize(height);
            double span = TEX * texStep;
            double fx = Mth.clamp((mx - sqX(width, height)) / s, 0.0D, 1.0D) - 0.5D, fz = Mth.clamp((my - sqY(height)) / s, 0.0D, 1.0D) - 0.5D;
            double phi = camPhi(), c = Math.cos(phi), sn = Math.sin(phi), k = camK(phi);
            double a = fx / k, b = fz / k;                                       // rotate back by the map angle
            double u = a * c + b * sn, v = -a * sn + b * c;
            return new double[]{originX + (u + 0.5D) * span, originZ + (v + 0.5D) * span};
        }
        double xr = mx - centerX(width), yr = my - centerY(height);
        double a = xr / 0.70710678D, b = yr / (0.70710678D * 0.5D);
        double mapX = (a + b) / 2.0D, mapY = (b - a) / 2.0D;
        double k = (double) SIZE / TEX;
        double step = BLOCKS_PER_PIXEL[zoom];
        return new double[]{centerX + mapX / k * step, centerZ + mapY / k * step};
    }
}
