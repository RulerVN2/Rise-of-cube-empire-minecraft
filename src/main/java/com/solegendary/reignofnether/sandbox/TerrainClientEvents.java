package com.solegendary.reignofnether.sandbox;

import com.solegendary.reignofnether.ReignOfNether;
import com.solegendary.reignofnether.building.BuildingClientEvents;
import com.solegendary.reignofnether.cursor.CursorClientEvents;
import com.solegendary.reignofnether.hud.HudClientEvents;
import com.solegendary.reignofnether.hud.buttons.Button;
import com.solegendary.reignofnether.keybinds.Keybinding;
import com.solegendary.reignofnether.orthoview.OrthoviewClientEvents;
import com.solegendary.reignofnether.unit.UnitClientEvents;
import com.solegendary.reignofnether.util.MyRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

import static com.solegendary.reignofnether.util.MiscUtil.fcs;

/** ROCE: the client half of the sandbox terrain tools: the menu, the brush under the cursor and its outline. */
public class TerrainClientEvents {
    private static final Minecraft MC = Minecraft.getInstance();
    private static final int[] SIZES = { 1, 2, 3, 5, 7, 10 };

    private static TerrainEdit.Tool tool = null;
    private static int size = 2;                        // index into SIZES
    private static int ground = 0, road = 0, tree = 0;
    private static boolean painting = false;
    private static int stroke = (int) System.nanoTime(), ticks = 0, flatY = 0;
    private static BlockPos lastDab = null, roadStart = null;

    public static TerrainEdit.Tool tool() { return tool; }

    /** the terrain menu is showing and a tool is picked: clicks on the world belong to the brush */
    private static boolean active() {
        return tool != null && MC.level != null && MC.player != null && OrthoviewClientEvents.isEnabled()
                && SandboxClientEvents.sandboxMenuType == SandboxMenuType.TERRAIN && SandboxClientEvents.isSandboxPlayer()
                && UnitClientEvents.getSelectedUnits().isEmpty() && BuildingClientEvents.getSelectedBuildings().isEmpty();
    }

    private static void pick(TerrainEdit.Tool t) {
        tool = tool == t ? null : t;
        roadStart = null;
        painting = false;
    }

    // ---- menu ----

    public static List<Button> buttons() {
        List<Button> buttons = new ArrayList<>();
        buttons.add(toolButton(TerrainEdit.Tool.PAINT, "item/brush"));
        buttons.add(toolButton(TerrainEdit.Tool.ROAD, "block/dirt_path_top"));
        buttons.add(toolButton(TerrainEdit.Tool.TREES, "block/oak_sapling"));
        buttons.add(toolButton(TerrainEdit.Tool.RAISE, "item/iron_shovel"));
        buttons.add(toolButton(TerrainEdit.Tool.LOWER, "item/iron_pickaxe"));
        buttons.add(toolButton(TerrainEdit.Tool.FLATTEN, "item/iron_hoe"));
        buttons.add(toolButton(TerrainEdit.Tool.SMOOTH, "item/feather"));
        buttons.add(toolButton(TerrainEdit.Tool.ERASE, "item/barrier"));
        buttons.add(materialButton());
        buttons.add(button("Terrain brush size", "item/spyglass", () -> false,
                () -> size = (size + 1) % SIZES.length, () -> size = (size + SIZES.length - 1) % SIZES.length,
                I18n.get("sandbox.reignofnether.terrain.size", SIZES[size]), I18n.get("sandbox.reignofnether.terrain.cycle")));
        buttons.add(button("Terrain undo", "item/clock_00", () -> false, TerrainPacket::undo, null,
                I18n.get("sandbox.reignofnether.terrain.undo")));
        return buttons;
    }

    private static Button toolButton(TerrainEdit.Tool t, String texture) {
        String key = "sandbox.reignofnether.terrain." + t.name().toLowerCase(java.util.Locale.ROOT);
        return button("Terrain " + t.name(), texture, () -> tool == t, () -> pick(t), null, I18n.get(key), I18n.get(key + ".how"));
    }

    private static Button materialButton() {
        if (tool == TerrainEdit.Tool.TREES) {
            String name = TerrainEdit.TREES[tree];
            return button("Terrain tree", "block/" + (name.equals("mixed") ? "azalea_top" : name + "_sapling"), () -> false,
                    () -> tree = (tree + 1) % TerrainEdit.TREES.length,
                    () -> tree = (tree + TerrainEdit.TREES.length - 1) % TerrainEdit.TREES.length,
                    I18n.get("sandbox.reignofnether.terrain.tree." + name), I18n.get("sandbox.reignofnether.terrain.cycle"));
        }
        boolean roads = tool == TerrainEdit.Tool.ROAD;
        Block[] list = roads ? TerrainEdit.ROADS : TerrainEdit.GROUNDS;
        Block block = list[roads ? road : ground];
        return button("Terrain material", "block/" + texture(block), () -> false,
                () -> { if (tool == TerrainEdit.Tool.ROAD) road = (road + 1) % list.length; else ground = (ground + 1) % list.length; },
                () -> { if (tool == TerrainEdit.Tool.ROAD) road = (road + list.length - 1) % list.length; else ground = (ground + list.length - 1) % list.length; },
                block.getName().getString(), I18n.get("sandbox.reignofnether.terrain.cycle"));
    }

    private static String texture(Block b) {
        String id = BuiltInRegistries.BLOCK.getKey(b).getPath();
        if (b == Blocks.GRASS_BLOCK) return "grass_block_side";
        if (b == Blocks.DIRT_PATH || b == Blocks.PODZOL || b == Blocks.MYCELIUM) return id + "_top";
        if (b == Blocks.SNOW_BLOCK) return "snow";
        return id;
    }

    private static Button button(String name, String texture, BooleanSupplier selected, Runnable left, Runnable right, String... lines) {
        List<net.minecraft.util.FormattedCharSequence> tips = new ArrayList<>();
        for (int i = 0; i < lines.length; i++) tips.add(fcs(lines[i], i == 0));
        return new Button(name, Button.itemIconSize, ResourceLocation.fromNamespaceAndPath("minecraft", "textures/" + texture + ".png"),
                (Keybinding) null, selected::getAsBoolean, () -> false, () -> true, left, right, tips);
    }

    // ---- brush ----

    private static boolean overHud() { return HudClientEvents.isMouseOverAnyButtonOrHud(); }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onPress(ScreenEvent.MouseButtonPressed.Pre evt) {
        if (!active() || overHud()) return;
        if (evt.getButton() == GLFW.GLFW_MOUSE_BUTTON_2) {       // right click ends a road, then puts the brush down
            if (roadStart != null) roadStart = null;
            else pick(tool);
            evt.setCanceled(true);
            return;
        }
        if (evt.getButton() != GLFW.GLFW_MOUSE_BUTTON_1) return;
        evt.setCanceled(true);
        BlockPos at = CursorClientEvents.getPreselectedBlockPos();
        stroke++;
        if (tool == TerrainEdit.Tool.ROAD) {
            if (roadStart != null) TerrainPacket.dab(tool, at, roadStart, SIZES[size], road, 0, stroke);
            roadStart = at;
            return;
        }
        painting = true;
        ticks = 0;
        flatY = groundAt(at);
        dab(at);
    }

    /** the ground under the cursor, looking past plants */
    private static int groundAt(BlockPos at) {
        BlockPos p = at;
        while (p.getY() > MC.level.getMinBuildHeight() && MC.level.getBlockState(p).getCollisionShape(MC.level, p).isEmpty()) p = p.below();
        return p.getY();
    }

    private static void dab(BlockPos at) {
        lastDab = at;
        TerrainPacket.dab(tool, at, null, SIZES[size], tool == TerrainEdit.Tool.TREES ? tree : ground, flatY, stroke);
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent evt) {
        if (evt.phase != TickEvent.Phase.END || !painting) return;
        if (!active() || GLFW.glfwGetMouseButton(MC.getWindow().getWindow(), GLFW.GLFW_MOUSE_BUTTON_1) != GLFW.GLFW_PRESS) {
            painting = false;
            return;
        }
        if (++ticks % 3 != 0 || overHud()) return;
        BlockPos at = CursorClientEvents.getPreselectedBlockPos();
        boolean moved = lastDab == null || at.getX() != lastDab.getX() || at.getZ() != lastDab.getZ();
        // holding still keeps raising, lowering, levelling and smoothing, at a calmer pace; the others only work where the brush moves
        if (moved || ticks % 9 == 0 && (tool == TerrainEdit.Tool.RAISE || tool == TerrainEdit.Tool.LOWER
                || tool == TerrainEdit.Tool.FLATTEN || tool == TerrainEdit.Tool.SMOOTH))
            dab(at);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onKey(ScreenEvent.KeyPressed.Pre evt) {
        if (evt.getKeyCode() != GLFW.GLFW_KEY_Z || (evt.getModifiers() & GLFW.GLFW_MOD_CONTROL) == 0) return;
        if (MC.screen == null || !OrthoviewClientEvents.isEnabled() || SandboxClientEvents.sandboxMenuType != SandboxMenuType.TERRAIN
                || !SandboxClientEvents.isSandboxPlayer()) return;
        TerrainPacket.undo();
        evt.setCanceled(true);
    }

    @SubscribeEvent
    public static void onRender(RenderLevelStageEvent evt) {
        if (evt.getStage() != RenderLevelStageEvent.Stage.AFTER_CUTOUT_BLOCKS || !active() || overHud()) return;
        BlockPos at = CursorClientEvents.getPreselectedBlockPos();
        int r = tool == TerrainEdit.Tool.ROAD ? Math.max(0, (SIZES[size] - 1) / 2) : SIZES[size];
        ring(evt, at, r + 0.5, 1, 1, 1);
        if (tool == TerrainEdit.Tool.ROAD && roadStart != null) {
            ring(evt, roadStart, r + 0.5, 1, 0.8f, 0.2f);
            MyRenderer.drawLine(evt.getPoseStack(), null, Vec3.atCenterOf(roadStart).add(0, 0.8, 0), Vec3.atCenterOf(at).add(0, 0.8, 0), 1, 0.8f, 0.2f, 1);
        }
    }

    private static void ring(RenderLevelStageEvent evt, BlockPos c, double radius, float red, float green, float blue) {
        Vec3 last = null;
        for (int i = 0; i <= 48; i++) {
            double a = i * Math.PI * 2 / 48;
            double x = c.getX() + 0.5 + Math.cos(a) * radius, z = c.getZ() + 0.5 + Math.sin(a) * radius;
            int y = MC.level.getHeight(Heightmap.Types.MOTION_BLOCKING, (int) Math.floor(x), (int) Math.floor(z));     // the client is not sent the others
            Vec3 p = new Vec3(x, y + 0.15, z);
            if (last != null) MyRenderer.drawLine(evt.getPoseStack(), null, last, p, red, green, blue, 1);
            last = p;
        }
    }
}
