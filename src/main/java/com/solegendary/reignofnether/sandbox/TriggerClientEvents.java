package com.solegendary.reignofnether.sandbox;

import com.solegendary.reignofnether.ReignOfNether;
import com.solegendary.reignofnether.building.BuildingClientEvents;
import com.solegendary.reignofnether.cursor.CursorClientEvents;
import com.solegendary.reignofnether.guiscreen.TopdownGui;
import com.solegendary.reignofnether.hud.HudClientEvents;
import com.solegendary.reignofnether.hud.buttons.Button;
import com.solegendary.reignofnether.keybinds.Keybinding;
import com.solegendary.reignofnether.orthoview.OrthoviewClientEvents;
import com.solegendary.reignofnether.unit.UnitClientEvents;
import com.solegendary.reignofnether.util.MyRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

import static com.solegendary.reignofnether.util.MiscUtil.fcs;

/** ROCE: the sandbox trigger tab: opens the editor, picks places on the map, shows the triggers and runs the test. */
public class TriggerClientEvents {
    private static final Minecraft MC = Minecraft.getInstance();
    private static final String KEY = "sandbox.reignofnether.trigger.";
    private static List<Trigger> triggers = new ArrayList<>();
    private static List<Integer> fired = new ArrayList<>();
    private static boolean running = false, finished = false, frozen = false;
    private static int selected = 0;

    /** what the next click on the map sets: nothing, the chosen trigger's area or its spawn point */
    enum Placing { NONE, AREA, POINT }
    private static Placing placing = Placing.NONE;
    private static boolean menuOpen = false;

    public static void receive(boolean isRunning, boolean isFinished, boolean isFrozen, List<Trigger> list, List<Integer> done) {
        boolean changed = running != isRunning || !triggers.equals(list) || !fired.equals(done);
        running = isRunning;
        finished = isFinished;
        frozen = isFrozen;
        triggers = new ArrayList<>(list);
        fired = done;
        select(selected);
        if (changed && MC.screen instanceof TriggerScreen screen) screen.reload();
    }

    static List<Trigger> triggers() { return triggers; }
    static boolean running() { return running; }
    static boolean fired(int i) { return fired.contains(i); }
    static int selected() { return selected; }
    static void select(int i) { selected = Math.max(0, Math.min(i, triggers.size() - 1)); }

    // the editor's changes: shown at once, then confirmed by the server's answer
    static void put(int i, Trigger t) {
        if (i < 0 || i >= triggers.size()) return;
        triggers.set(i, t);
        TriggerPacket.update(i, t);
    }

    static void append(Trigger t) {
        if (triggers.size() >= TriggerServerEvents.MAX_TRIGGERS) return;
        triggers.add(t);
        selected = triggers.size() - 1;
        TriggerPacket.add(t);
    }

    static void delete(int i) {
        if (i < 0 || i >= triggers.size()) return;
        TriggerPacket.remove(i);
        triggers.remove(i);
        select(i);
    }

    static void shift(int i, int by) {
        if (i + by < 0 || i + by >= triggers.size()) return;
        TriggerPacket.move(i, by);
        selected = i + by;          // the server renumbers who waits for whom and sends the list back
    }

    static void pick(int i, Placing what) {
        select(i);
        placing = what;
    }

    private static boolean showing() {
        return MC.level != null && MC.player != null && OrthoviewClientEvents.isEnabled()
                && SandboxClientEvents.sandboxMenuType == SandboxMenuType.TRIGGERS && SandboxClientEvents.isSandboxPlayer()
                && UnitClientEvents.getSelectedUnits().isEmpty() && BuildingClientEvents.getSelectedBuildings().isEmpty();
    }

    // ---- menu ----

    public static List<Button> buttons() {
        if (!menuOpen) {                       // the list is asked for each time the tab opens
            menuOpen = true;
            TriggerPacket.send(TriggerPacket.Op.REQUEST);
        }
        List<Button> buttons = new ArrayList<>();
        if (!running)
            buttons.add(press("Campaign setup", frozen ? "block/blue_ice" : "item/snowball", frozen,
                    () -> TriggerPacket.send(frozen ? TriggerPacket.Op.UNFREEZE : TriggerPacket.Op.FREEZE), KEY + (frozen ? "unfreeze" : "freeze")));
        buttons.add(press("Trigger editor", "item/writable_book", false, () -> {
            placing = Placing.NONE;
            TriggerPacket.send(TriggerPacket.Op.REQUEST);
            MC.setScreen(new TriggerScreen());
        }, KEY + "open"));
        buttons.add(press("Trigger test", running ? "block/redstone_torch" : "block/lever", running, () -> {
            placing = Placing.NONE;
            TriggerPacket.send(running ? TriggerPacket.Op.STOP : TriggerPacket.Op.START);
        }, KEY + (running ? "stop" : "test")));
        return buttons;
    }

    private static Button press(String name, String texture, boolean selected, Runnable left, String key) {
        return button(name, texture, selected, left, null, List.of(fcs(I18n.get(key), true), fcs(I18n.get(key + ".how"))));
    }

    private static Button button(String name, String texture, boolean selected, Runnable left, Runnable right,
                                 List<net.minecraft.util.FormattedCharSequence> tips) {
        return new Button(name, Button.itemIconSize, ResourceLocation.fromNamespaceAndPath("minecraft", "textures/" + texture + ".png"),
                (Keybinding) null, () -> selected, () -> false, () -> true, left, right, tips);
    }

    // ---- the map ----

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onPress(ScreenEvent.MouseButtonPressed.Pre evt) {
        if (!showing() || placing == Placing.NONE || !(evt.getScreen() instanceof TopdownGui)
                || HudClientEvents.isMouseOverAnyButtonOrHud()) return;
        evt.setCanceled(true);
        if (evt.getButton() != GLFW.GLFW_MOUSE_BUTTON_1 && evt.getButton() != GLFW.GLFW_MOUSE_BUTTON_2) return;
        if (evt.getButton() == GLFW.GLFW_MOUSE_BUTTON_1 && selected < triggers.size()) {
            Trigger t = triggers.get(selected);
            BlockPos at = CursorClientEvents.getPreselectedBlockPos();
            put(selected, new Trigger(t.condition(), placing == Placing.AREA ? at : t.area(), t.value(), t.action(),
                    placing == Placing.POINT ? at : t.point(), t.unit(), t.amount(), t.after(), t.text(), t.name(), t.enabled(),
                    t.player(), t.repeat(), t.product()));
        }
        placing = Placing.NONE;          // picked, or cancelled with the right button: back to the editor
        MC.setScreen(new TriggerScreen());
    }

    /** the list of triggers, and what the next click will do */
    @SubscribeEvent
    public static void onDrawScreen(ScreenEvent.Render.Post evt) {
        if (!showing() || !(evt.getScreen() instanceof TopdownGui)) {
            if (SandboxClientEvents.sandboxMenuType != SandboxMenuType.TRIGGERS) {
                menuOpen = false;
                placing = Placing.NONE;
            }
            return;
        }
        List<String> lines = new ArrayList<>();
        lines.add(I18n.get(KEY + (finished ? "list_finished" : running ? "list_running" : frozen ? "list_frozen" : "list")));
        for (int i = 0; i < triggers.size(); i++) lines.add(describe(i, triggers.get(i)));
        if (triggers.isEmpty()) lines.add(I18n.get(KEY + "empty"));
        if (placing != Placing.NONE) lines.add(I18n.get(KEY + (placing == Placing.AREA ? "click_area" : "click_point")));
        Font font = MC.font;
        var graphics = evt.getGuiGraphics();
        // beside the resource icons, under the block info; small, and wrapped to the width that is left
        float scale = 0.75f;
        int left = 96, top = 36;
        int room = (int) ((evt.getScreen().width - left - 40) / scale);
        List<net.minecraft.util.FormattedCharSequence> wrapped = new ArrayList<>();
        for (String s : lines) wrapped.addAll(font.split(net.minecraft.network.chat.Component.literal(s), room));
        int width = 0;
        for (var s : wrapped) width = Math.max(width, font.width(s));
        graphics.pose().pushPose();
        graphics.pose().translate(left, top, 0);
        graphics.pose().scale(scale, scale, 1);
        graphics.fill(-3, -3, width + 3, wrapped.size() * 10 + 1, 0xA0000000);
        int y = 0;
        for (var s : wrapped) {
            graphics.drawString(font, s, 0, y, 0xFFFFFF);
            y += 10;
        }
        graphics.pose().popPose();
    }

    private static String describe(int i, Trigger t) {
        String mark = !t.enabled() ? "§8○ " : t.incomplete() ? "§c! " : running ? (fired(i) ? "§a✔ " : "§e… ") : "";
        return mark + TriggerScreen.title(i);
    }

    @SubscribeEvent
    public static void onRender(RenderLevelStageEvent evt) {
        if (evt.getStage() != RenderLevelStageEvent.Stage.AFTER_CUTOUT_BLOCKS || !showing()) return;
        // all the numbers first: drawing text flushes the line buffer, which would lose rings drawn before it
        for (int i = 0; i < triggers.size(); i++) {
            Trigger t = triggers.get(i);
            if (t.condition().needsArea() && !t.area().equals(BlockPos.ZERO)) label(evt, t.area(), String.valueOf(i + 1), 0xFFFFD83D);
            if (t.action().needsPoint() && !t.point().equals(BlockPos.ZERO))
                label(evt, t.point(), String.valueOf(i + 1), t.action() == Trigger.Action.ATTACK_WAVE ? 0xFFFF5050 : 0xFF60FF60);
        }
        for (int i = 0; i < triggers.size(); i++) {
            Trigger t = triggers.get(i);
            boolean mine = i == selected;
            if (t.condition().needsArea() && !t.area().equals(BlockPos.ZERO)) {
                ring(evt, t.area(), t.value(), 1, 0.85f, 0.2f);
                if (mine) ring(evt, t.area(), t.value() + 0.4, 1, 1, 1);
            }
            if (t.action().needsPoint() && !t.point().equals(BlockPos.ZERO)) {
                boolean enemy = t.action() == Trigger.Action.ATTACK_WAVE;
                ring(evt, t.point(), 2.5, enemy ? 1 : 0.3f, enemy ? 0.25f : 1, 0.25f);
                if (mine) {
                    ring(evt, t.point(), 2.9, 1, 1, 1);
                    if (t.condition().needsArea() && !t.area().equals(BlockPos.ZERO))
                        MyRenderer.drawLine(evt.getPoseStack(), null, Vec3.atCenterOf(t.point()).add(0, 0.7, 0),
                                Vec3.atCenterOf(t.area()).add(0, 0.7, 0), 1, enemy ? 0.25f : 1, 0.25f, 1);
                }
            }
        }
        if (placing != Placing.NONE && !HudClientEvents.isMouseOverAnyButtonOrHud() && selected < triggers.size())
            ring(evt, CursorClientEvents.getPreselectedBlockPos(), placing == Placing.AREA ? triggers.get(selected).value() : 2.5, 1, 1, 1);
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

    /** the trigger's number, floating over its place and always facing the camera */
    private static void label(RenderLevelStageEvent evt, BlockPos at, String text, int colour) {
        var camera = evt.getCamera();
        Vec3 from = camera.getPosition();
        var pose = evt.getPoseStack();
        pose.pushPose();
        pose.translate(at.getX() + 0.5 - from.x, at.getY() + 3 - from.y, at.getZ() + 0.5 - from.z);
        pose.mulPose(camera.rotation());
        pose.scale(-0.2f, -0.2f, 0.2f);
        var buffers = MC.renderBuffers().bufferSource();
        MC.font.drawInBatch(text, -MC.font.width(text) / 2f, -4, colour, false, pose.last().pose(), buffers,
                Font.DisplayMode.SEE_THROUGH, 0x80000000, LightTexture.FULL_BRIGHT);
        pose.popPose();
    }
}
