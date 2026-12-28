package com.aoe2mod.client;

import com.aoe2mod.world.ArabiaLayout;
import com.aoe2mod.world.ArabiaMapPreview;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.WorldOptions;

import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalLong;
import java.util.concurrent.CompletableFuture;

/**
 * Own AoE2 menu for world creation: map list, layout preview (matching the seed if entered), use-map /
 * back-to-vanilla buttons. Opened by the "Age of Empires II..." button on the world creation screen, or automatically when an AoE2 World Type entry is picked.
 */
public class Aoe2WorldScreen extends Screen {
    /** preset id (data/aoe2/worldgen/world_preset/<id>.json), size, player count. Keep in sync with tools/gen_maps.py. */
    public record MapDef(String id, int size, int players) {
        public Component name() { return Component.translatable("screen.aoe2.world.map." + id); }
    }

    public static final MapDef[] MAPS = {new MapDef("arabia_tiny", 256, 2), new MapDef("arabia_small", 384, 4), new MapDef("arabia_medium", 512, 8), new MapDef("ron_arabia", 304, 4)};
    private static final long SAMPLE_SEED = 20261030L;

    private final CreateWorldScreen parent;
    private final Runnable onDone;
    private int selected;
    private DynamicTexture texture;
    private ResourceLocation textureLoc;
    private int previewSize, previewX, previewY;
    private ArabiaLayout layout;
    private boolean seedGiven;
    private long seed;
    private Button mapBar;
    private int lw = 160;                                  // v445: left column width (map picker bar + list) scales with the screen so full map / save names show
    private boolean listOpen;
    private int scroll;
    private static final int ROW_H = 18, MAX_ROWS = 6;
    private static final int BAR_Y = 58;
    // ---- Custom map
    private boolean custom;
    private final List<Path> saves = new ArrayList<>();
    private int savePick = -1;
    private Button modeStd, modeCustom, previewBtn, useBtn;
    private volatile int[] customPixels;
    private volatile boolean customLoading, customDone, customCopying;
    private volatile String customStatus = "";
    private boolean customUploaded;

    public Aoe2WorldScreen(CreateWorldScreen parent, Runnable onDone) {
        super(Component.translatable("screen.aoe2.world.title"));
        this.parent = parent;
        this.onDone = onDone;
        this.selected = 1;
        MapDef cur = Aoe2CreateHooks.currentMap(parent.getUiState());
        for (int i = 0; i < MAPS.length; i++) if (cur != null && MAPS[i].id().equals(cur.id())) selected = i;
    }

    @Override
    protected void init() {
        int p = Math.max(96, Math.min(176, height - 96));
        previewSize = p;
        lw = Math.max(160, Math.min(250, width - p - 40));
        int totalW = lw + 8 + p;
        int left = (width - totalW) / 2;
        previewX = left + lw + 8;
        previewY = 34;
        modeStd = addRenderableWidget(Button.builder(Component.translatable("screen.aoe2.world.mode_std"), b -> setMode(false)).bounds(left, 34, (lw - 2) / 2, 20).build());
        modeCustom = addRenderableWidget(Button.builder(Component.translatable("screen.aoe2.world.mode_custom"), b -> setMode(true)).bounds(left + (lw - 2) / 2 + 2, 34, (lw - 2) / 2, 20).build());
        mapBar = addRenderableWidget(Button.builder(Component.empty(), b -> { listOpen = !listOpen; scroll = Math.max(0, Math.min(scroll, count() - MAX_ROWS)); }).bounds(left, BAR_Y, lw, 20).build());
        previewBtn = addRenderableWidget(Button.builder(Component.translatable("screen.aoe2.world.custom_preview"), b -> startPreview()).bounds(left, BAR_Y + 24, lw, 20).build());
        int by = height - 28, bw = 110, gap = 6, bx = width / 2 - (bw * 3 + gap * 2) / 2;
        useBtn = addRenderableWidget(Button.builder(Component.translatable("screen.aoe2.world.use"), b -> apply()).bounds(bx, by, bw, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("screen.aoe2.world.off"), b -> off()).bounds(bx + bw + gap, by, bw, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("screen.aoe2.world.cancel"), b -> onClose()).bounds(bx + (bw + gap) * 2, by, bw, 20).build());
        if (texture != null) releaseTexture();
        texture = new DynamicTexture(new NativeImage(p, p, false));
        customUploaded = false;
        textureLoc = minecraft.getTextureManager().register("aoe2_map_preview", texture);
        if (saves.isEmpty() && minecraft != null) {
            saves.addAll(CustomMapPreview.listSaves(minecraft.gameDirectory.toPath().resolve("saves")));
        }
        custom = true;                                         // v739: built-in maps removed, only Custom map left (players download maps and pick the save, like RoN)
        modeStd.visible = false;
        modeCustom.visible = false;
        refreshMode();
    }

    private int count() { return custom ? saves.size() : MAPS.length; }

    private void setMode(boolean c) {
        custom = c;
        listOpen = false;
        scroll = 0;
        customUploaded = false;
        refreshMode();
        if (!c && texture != null) select(selected);          // return the standard map's preview image
    }

    private void refreshMode() {
        if (modeStd == null) return;
        modeStd.active = custom;
        modeCustom.active = !custom;
        previewBtn.visible = custom;
        previewBtn.active = custom && savePick >= 0 && !customLoading && !customCopying;
        useBtn.setMessage(Component.translatable(custom ? "screen.aoe2.world.custom_create" : "screen.aoe2.world.use"));
        useBtn.active = !custom || (savePick >= 0 && !customCopying);
        updateBar();
    }

    private void updateBar() {
        if (mapBar == null) return;
        Component name = custom ? (savePick >= 0 ? Component.literal(saves.get(savePick).getFileName().toString()) : Component.translatable("screen.aoe2.world.custom_pick"))
                : MAPS[selected].name();
        mapBar.setMessage(Component.literal("").append(name).append(Component.literal("  \u25BC")));
    }

    private void pickSave(int idx) {
        savePick = idx;
        customPixels = null;
        customDone = false;
        customUploaded = false;
        customStatus = "";
        refreshMode();
    }

    private void startPreview() {
        if (savePick < 0 || customLoading) return;
        Path dir = saves.get(savePick);
        final int px = previewSize;
        customLoading = true;
        customDone = false;
        customUploaded = false;
        customPixels = null;
        refreshMode();
        CompletableFuture.supplyAsync(() -> CustomMapPreview.render(dir, px)).whenComplete((pix, err) -> {
            customPixels = err != null ? null : pix;
            customDone = true;
            customLoading = false;
        });
    }

    /** Copy a save into a new world (marked Custom map) then open it. */
    private void createCustom() {
        if (savePick < 0 || customCopying) return;
        Path src = saves.get(savePick);
        Path saveRoot = src.getParent();
        String wanted = parent.getUiState().getName();
        String base = wanted == null || wanted.isBlank() || wanted.equals("New World") ? src.getFileName() + " (AoE2)" : wanted.trim();
        String id = base.replaceAll("[\\\\/:*?\"<>|]", "_");
        String id0 = id;
        for (int n = 2; java.nio.file.Files.exists(saveRoot.resolve(id)); n++) id = id0 + " (" + n + ")";
        final String folder = id, display = base;
        customCopying = true;
        customStatus = "";
        refreshMode();
        CompletableFuture.runAsync(() -> copyWorld(src, saveRoot.resolve(folder), display)).whenComplete((v, err) -> minecraft.execute(() -> {
            customCopying = false;
            if (err != null) {
                customStatus = "error";
                refreshMode();
                return;
            }
            openWorld(folder);
        }));
    }

    private static void copyWorld(Path src, Path dst, String display) {
        try {
            java.nio.file.Files.walkFileTree(src, new java.nio.file.SimpleFileVisitor<>() {
                @Override public java.nio.file.FileVisitResult preVisitDirectory(Path d, java.nio.file.attribute.BasicFileAttributes a) throws java.io.IOException {
                    java.nio.file.Files.createDirectories(dst.resolve(src.relativize(d).toString()));
                    return java.nio.file.FileVisitResult.CONTINUE;
                }
                @Override public java.nio.file.FileVisitResult visitFile(Path f, java.nio.file.attribute.BasicFileAttributes a) throws java.io.IOException {
                    String name = f.getFileName().toString();
                    if (name.equals("session.lock")) return java.nio.file.FileVisitResult.CONTINUE;
                    java.nio.file.Files.copy(f, dst.resolve(src.relativize(f).toString()), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                    return java.nio.file.FileVisitResult.CONTINUE;
                }
            });
            for (String sub : new String[]{"playerdata", "stats", "advancements"}) deleteTree(dst.resolve(sub));
            Path data = dst.resolve("data");
            if (java.nio.file.Files.isDirectory(data)) {
                try (var st = java.nio.file.Files.list(data)) {
                    for (Path f : (Iterable<Path>) st::iterator) if (f.getFileName().toString().startsWith("aoe2_")) java.nio.file.Files.deleteIfExists(f);
                }
            }
            File lvl = dst.resolve("level.dat").toFile();
            net.minecraft.nbt.CompoundTag root = net.minecraft.nbt.NbtIo.readCompressed(lvl);
            net.minecraft.nbt.CompoundTag d = root.getCompound("Data");
            d.putString("LevelName", display);
            d.remove("Player");
            net.minecraft.nbt.NbtIo.writeCompressed(root, lvl);
            java.nio.file.Files.deleteIfExists(dst.resolve("level.dat_old"));
            java.nio.file.Files.writeString(dst.resolve(com.aoe2mod.game.MatchControl.CUSTOM_MARKER), "{\"source\": \"" + src.getFileName().toString().replace("\\", "/").replace("\"", "'") + "\"}\n");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static void deleteTree(Path p) throws java.io.IOException {
        if (!java.nio.file.Files.exists(p)) return;
        try (var st = java.nio.file.Files.walk(p)) {
            for (Path f : (Iterable<Path>) st.sorted(java.util.Comparator.reverseOrder())::iterator) java.nio.file.Files.deleteIfExists(f);
        }
    }

    /** Open the just created world; if it can't be called, go to the world list for the player to press Play. */
    private void openWorld(String folder) {
        try {
            var flows = minecraft.createWorldOpenFlows();
            for (String name : new String[]{"openWorld", "checkForBackupAndLoad"}) {
                try {
                    java.lang.reflect.Method m = flows.getClass().getMethod(name, String.class, Runnable.class);
                    m.invoke(flows, folder, (Runnable) () -> minecraft.setScreen(new net.minecraft.client.gui.screens.TitleScreen()));
                    return;
                } catch (NoSuchMethodException ignored) {
                }
            }
        } catch (Exception ignored) {
        }
        minecraft.setScreen(new net.minecraft.client.gui.screens.worldselection.SelectWorldScreen(new net.minecraft.client.gui.screens.TitleScreen()));
    }

    private void select(int idx) {
        selected = idx;
        updateBar();
        MapDef m = MAPS[idx];
        layout = new ArabiaLayout(m.size(), m.players());
        OptionalLong parsed = WorldOptions.parseSeed(parent.getUiState().getSeed());
        seedGiven = parsed.isPresent();
        seed = seedGiven ? parsed.getAsLong() : SAMPLE_SEED;
        int[] argb = ArabiaMapPreview.render(layout, seed, previewSize);
        NativeImage img = texture.getPixels();
        for (int y = 0; y < previewSize; y++) {
            for (int x = 0; x < previewSize; x++) {
                int c = argb[y * previewSize + x];
                int abgr = (c & 0xFF00FF00) | ((c >> 16) & 0xFF) | ((c & 0xFF) << 16);   // ARGB -> ABGR
                img.setPixelRGBA(x, y, abgr);
            }
        }
        texture.upload();
    }

    private void apply() {
        if (custom) { createCustom(); return; }
        Aoe2CreateHooks.setMap(parent.getUiState(), MAPS[selected].id());
        finish();
    }

    private void off() {
        Aoe2CreateHooks.setNormal(parent.getUiState());
        finish();
    }

    private void finish() {
        minecraft.setScreen(parent);
        onDone.run();
    }

    @Override
    public void onClose() {
        if (Aoe2CreateHooks.isMenuEntry(parent.getUiState())) Aoe2CreateHooks.setNormal(parent.getUiState());   // menu closed without a map chosen → drop the AoE2 entry
        finish();
    }

    @Override
    public void removed() {
        releaseTexture();
    }

    private void releaseTexture() {
        if (textureLoc != null) minecraft.getTextureManager().release(textureLoc);
        texture = null;
        textureLoc = null;
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        renderBackground(g);
        g.drawCenteredString(font, title, width / 2, 12, 0xFFFFFF);
        g.drawString(font, Component.translatable("screen.aoe2.world.maps"), previewX - lw - 8, 24, 0xAAAAAA, false);
        super.render(g, mx, my, pt);
        MapDef m = MAPS[selected];
        int left = previewX - lw - 8;
        if (custom) {
            renderCustom(g, left);
            renderList(g, mx, my);
            return;
        }
        int y = BAR_Y + 24 + 6;
        g.drawString(font, Component.translatable("screen.aoe2.world.size", m.size(), m.size()), left, y, 0xFFFFFF, false);
        g.drawString(font, Component.translatable("screen.aoe2.world.players", m.players()), left, y + 11, 0xFFFFFF, false);
        g.drawWordWrap(font, Component.translatable("screen.aoe2.world.start"), left, y + 22, lw, 0xCCCCCC);
        y += 22 + font.wordWrapHeight(Component.translatable("screen.aoe2.world.start"), lw) + 6;
        g.drawString(font, Component.translatable("screen.aoe2.world.legend"), left, y, 0xAAAAAA, false);
        y += 11;
        y = legend(g, left, y, ArabiaMapPreview.MARKER, "screen.aoe2.world.legend_start");
        y = legend(g, left, y, ArabiaMapPreview.SPOT_COLOR[ArabiaLayout.TREE], "screen.aoe2.world.legend_tree");
        y = legend(g, left, y, ArabiaMapPreview.SPOT_COLOR[ArabiaLayout.GOLD], "screen.aoe2.world.legend_gold");
        y = legend(g, left, y, ArabiaMapPreview.SPOT_COLOR[ArabiaLayout.STONE], "screen.aoe2.world.legend_stone");
        legend(g, left, y, ArabiaMapPreview.SPOT_COLOR[ArabiaLayout.BERRY], "screen.aoe2.world.legend_berry");
        if (textureLoc != null) g.blit(textureLoc, previewX, previewY, 0, 0, previewSize, previewSize, previewSize, previewSize);
        if (layout != null) {
            for (int i = 0; i < layout.players; i++) {
                int cx = previewX + ArabiaMapPreview.markerX(layout, i, previewSize), cy = previewY + ArabiaMapPreview.markerY(layout, i, previewSize);
                g.drawString(font, Integer.toString(i + 1), cx - 2, cy - 4, 0x202020, false);
            }
        }
        Component seedText = seedGiven ? Component.translatable("screen.aoe2.world.seed_set", Long.toString(seed))
                : Component.translatable("screen.aoe2.world.seed_random");
        g.drawCenteredString(font, seedText, previewX + previewSize / 2, previewY + previewSize + 4, 0xAAAAAA);
        g.drawCenteredString(font, Component.translatable("screen.aoe2.world.note"), previewX + previewSize / 2, previewY + previewSize + 15, 0x777777);
        renderList(g, mx, my);
    }

    private void renderCustom(GuiGraphics g, int left) {
        int y = BAR_Y + 24 + 24;
        g.drawWordWrap(font, Component.translatable("screen.aoe2.world.custom_info"), left, y, lw, 0xCCCCCC);
        y += font.wordWrapHeight(Component.translatable("screen.aoe2.world.custom_info"), lw) + 8;
        if (saves.isEmpty()) g.drawWordWrap(font, Component.translatable("screen.aoe2.world.custom_none"), left, y, lw, 0xFFAA66);
        if (customCopying) g.drawString(font, Component.translatable("screen.aoe2.world.custom_copying"), left, y, 0xFFE9C46A, false);
        else if ("error".equals(customStatus)) g.drawWordWrap(font, Component.translatable("screen.aoe2.world.custom_error"), left, y, lw, 0xFF6666);
        if (customDone && !customUploaded && texture != null) {
            int[] pix = customPixels;
            NativeImage img = texture.getPixels();
            for (int yy = 0; yy < previewSize; yy++) for (int xx = 0; xx < previewSize; xx++) {
                int c = pix == null ? 0xFF14110D : pix[yy * previewSize + xx];
                img.setPixelRGBA(xx, yy, (c & 0xFF00FF00) | ((c >> 16) & 0xFF) | ((c & 0xFF) << 16));
            }
            texture.upload();
            customUploaded = true;
        }
        g.fill(previewX - 1, previewY - 1, previewX + previewSize + 1, previewY + previewSize + 1, 0xFF3A3A3A);
        if (customUploaded && customPixels != null && textureLoc != null) {
            g.blit(textureLoc, previewX, previewY, 0, 0, previewSize, previewSize, previewSize, previewSize);
        } else {
            g.fill(previewX, previewY, previewX + previewSize, previewY + previewSize, 0xFF14110D);
            Component msg = customLoading ? Component.translatable("screen.aoe2.world.custom_loading")
                    : customDone ? Component.translatable("screen.aoe2.world.custom_nopreview")
                    : Component.translatable(savePick >= 0 ? "screen.aoe2.world.custom_press" : "screen.aoe2.world.custom_pick");
            g.drawCenteredString(font, msg, previewX + previewSize / 2, previewY + previewSize / 2 - 4, 0xAAAAAA);
        }
    }

    private void renderList(GuiGraphics g, int mx, int my) {
        if (listOpen) {
            int lx = previewX - lw - 8, ly = BAR_Y + 20, rows = Math.min(MAX_ROWS, Math.max(1, count()));
            g.pose().pushPose();
            g.pose().translate(0, 0, 200);
            g.fill(lx - 1, ly - 1, lx + lw + 1, ly + rows * ROW_H + 1, 0xFFFFFFFF);
            g.fill(lx, ly, lx + lw, ly + rows * ROW_H, 0xFF101010);
            for (int r = 0; r < rows; r++) {
                int idx = scroll + r;
                if (idx >= count()) break;
                int ry = ly + r * ROW_H;
                boolean cur = custom ? idx == savePick : idx == selected;
                boolean hov = mx >= lx && mx < lx + lw - 6 && my >= ry && my < ry + ROW_H;
                if (hov || cur) g.fill(lx, ry, lx + lw - 6, ry + ROW_H, cur ? 0xFF3A3A60 : 0xFF303030);
                Component label = custom ? Component.literal(font.plainSubstrByWidth(saves.get(idx).getFileName().toString(), lw - 14)) : MAPS[idx].name();
                g.drawString(font, label, lx + 4, ry + 5, 0xFFFFFF, false);
            }
            if (count() > MAX_ROWS) {                        // scrollbar
                int tot = rows * ROW_H, th = Math.max(10, tot * MAX_ROWS / count());
                int ty = ly + (tot - th) * scroll / (count() - MAX_ROWS);
                g.fill(lx + lw - 6, ly, lx + lw, ly + tot, 0xFF202020);
                g.fill(lx + 155, ty, lx + 159, ty + th, 0xFFA0A0A0);
            }
            g.pose().popPose();
        }
    }

    private boolean inList(double mx, double my) {
        int lx = previewX - lw - 8, ly = BAR_Y + 20, rows = Math.min(MAX_ROWS, Math.max(1, count()));
        return mx >= lx && mx < lx + lw && my >= ly && my < ly + rows * ROW_H;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (listOpen && !(mapBar != null && mapBar.isMouseOver(mx, my))) {
            if (inList(mx, my)) {
                int idx = scroll + (int) ((my - (BAR_Y + 20)) / ROW_H);
                if (idx >= 0 && idx < count()) { if (custom) pickSave(idx); else select(idx); }
            }
            listOpen = false;                                    // clicking outside the list closes it, without triggering buttons underneath
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double delta) {
        if (listOpen && count() > MAX_ROWS) {
            scroll = Math.max(0, Math.min(count() - MAX_ROWS, scroll - (int) Math.signum(delta)));
            return true;
        }
        return super.mouseScrolled(mx, my, delta);
    }

    private int legend(GuiGraphics g, int x, int y, int argb, String key) {
        g.fill(x, y + 1, x + 7, y + 8, 0xFF202020);
        g.fill(x + 1, y + 2, x + 6, y + 7, argb);
        g.drawString(font, Component.translatable(key), x + 11, y, 0xCCCCCC, false);
        return y + 11;
    }

    /** Used in CreateWorldScreen to show the button label. */
    public static Component buttonLabel(WorldCreationUiState state) {
        MapDef m = Aoe2CreateHooks.currentMap(state);
        return m == null ? Component.translatable("screen.aoe2.world.open")
                : Component.translatable("screen.aoe2.world.open_on", m.name());
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
