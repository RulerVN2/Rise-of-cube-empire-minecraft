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

/** ROCE: the sandbox trigger menu: pick a condition and an action, click the places on the map, test. */
public class TriggerClientEvents {
    private static final Minecraft MC = Minecraft.getInstance();
    private static final String KEY = "sandbox.reignofnether.trigger.";
    private static final int[] SECONDS = { 5, 15, 30, 60, 120, 300 }, RADII = { 4, 8, 12, 20 };
    private static final int[] COUNTS = { 3, 5, 10, 20 }, AMOUNTS = { 100, 300, 500, 1000 };

    private static List<Trigger> triggers = new ArrayList<>();
    private static boolean running = false, finished = false, frozen = false;

    private static int condition = 0, action = 0, value = 1, amount = 1, unit = 0, after = -1;
    /** what the next click on the map sets: nothing, the condition's area or the action's point */
    private enum Placing { NONE, AREA, POINT }
    private static Placing placing = Placing.NONE;
    private static BlockPos area = BlockPos.ZERO;
    private static boolean menuOpen = false;

    public static void receive(boolean isRunning, boolean isFinished, boolean isFrozen, List<Trigger> list) {
        running = isRunning;
        finished = isFinished;
        frozen = isFrozen;
        triggers = list;
        if (after >= triggers.size()) after = -1;
    }

    private static Trigger.Condition condition() { return Trigger.Condition.values()[condition]; }
    private static Trigger.Action action() { return Trigger.Action.values()[action]; }

    private static int value() {
        int[] list = condition() == Trigger.Condition.TIMER ? SECONDS : RADII;
        return list[value % list.length];
    }

    private static int amount() { return action().needsPoint() ? COUNTS[amount % COUNTS.length] : AMOUNTS[amount % AMOUNTS.length]; }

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
        buttons.add(cycle("Trigger condition", "item/clock_00", () -> condition = step(condition, 1, 4),
                () -> condition = step(condition, -1, 4), I18n.get(KEY + "when", I18n.get(KEY + "condition." + condition().name().toLowerCase()))));
        buttons.add(cycle("Trigger action", "item/firework_rocket", () -> action = step(action, 1, 6),
                () -> action = step(action, -1, 6), I18n.get(KEY + "then", I18n.get(KEY + "action." + action().name().toLowerCase()))));
        if (condition() != Trigger.Condition.LOST)
            buttons.add(cycle("Trigger value", "item/repeater", () -> value = step(value, 1, 12), () -> value = step(value, -1, 12),
                    I18n.get(KEY + (condition() == Trigger.Condition.TIMER ? "seconds" : "radius"), value())));
        if (action().needsPoint())
            buttons.add(cycle("Trigger unit", "item/iron_sword", () -> unit = step(unit, 1, Trigger.UNITS.length),
                    () -> unit = step(unit, -1, Trigger.UNITS.length),
                    I18n.get("entity.reignofnether." + Trigger.UNITS[unit])));
        if (action().needsPoint() || action() == Trigger.Action.RESOURCES)
            buttons.add(cycle("Trigger amount", "item/bundle", () -> amount = step(amount, 1, 4), () -> amount = step(amount, -1, 4),
                    I18n.get(KEY + "amount", amount())));
        buttons.add(cycle("Trigger after", "item/lead", () -> after = after + 1 >= triggers.size() ? -1 : after + 1,
                () -> after = after < 0 ? triggers.size() - 1 : after - 1,
                after < 0 ? I18n.get(KEY + "after_none") : I18n.get(KEY + "after", after + 1)));
        buttons.add(press("Trigger add", "item/writable_book", placing != Placing.NONE, TriggerClientEvents::beginAdd, KEY + "add"));
        buttons.add(press("Trigger remove", "item/shears", false, () -> TriggerPacket.send(TriggerPacket.Op.REMOVE_LAST), KEY + "remove"));
        buttons.add(press("Trigger clear", "item/barrier", false, () -> TriggerPacket.send(TriggerPacket.Op.CLEAR), KEY + "clear"));
        buttons.add(press("Trigger test", running ? "block/redstone_torch" : "block/lever", running, () -> {
            placing = Placing.NONE;
            TriggerPacket.send(running ? TriggerPacket.Op.STOP : TriggerPacket.Op.START);
        }, KEY + (running ? "stop" : "test")));
        return buttons;
    }

    private static int step(int i, int by, int size) { return Math.floorMod(i + by, size); }

    private static Button cycle(String name, String texture, Runnable left, Runnable right, String line) {
        return button(name, texture, false, left, right, List.of(fcs(line, true), fcs(I18n.get("sandbox.reignofnether.terrain.cycle"))));
    }

    private static Button press(String name, String texture, boolean selected, Runnable left, String key) {
        return button(name, texture, selected, left, null, List.of(fcs(I18n.get(key), true), fcs(I18n.get(key + ".how"))));
    }

    private static Button button(String name, String texture, boolean selected, Runnable left, Runnable right,
                                 List<net.minecraft.util.FormattedCharSequence> tips) {
        return new Button(name, Button.itemIconSize, ResourceLocation.fromNamespaceAndPath("minecraft", "textures/" + texture + ".png"),
                (Keybinding) null, () -> selected, () -> false, () -> true, left, right, tips);
    }

    private static void beginAdd() {
        if (running || placing != Placing.NONE) {
            placing = Placing.NONE;
            return;
        }
        area = BlockPos.ZERO;
        if (condition().needsArea()) placing = Placing.AREA;
        else if (action().needsPoint()) placing = Placing.POINT;
        else finish(BlockPos.ZERO);
    }

    private static void finish(BlockPos point) {
        TriggerPacket.add(new Trigger(condition(), area, value(), action(), point, unit, amount(), after, ""));
        placing = Placing.NONE;
    }

    // ---- the map ----

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onPress(ScreenEvent.MouseButtonPressed.Pre evt) {
        if (!showing() || placing == Placing.NONE || HudClientEvents.isMouseOverAnyButtonOrHud()) return;
        evt.setCanceled(true);
        if (evt.getButton() == GLFW.GLFW_MOUSE_BUTTON_2) placing = Placing.NONE;
        if (evt.getButton() != GLFW.GLFW_MOUSE_BUTTON_1) return;
        BlockPos at = CursorClientEvents.getPreselectedBlockPos();
        if (placing == Placing.AREA) {
            area = at;
            if (action().needsPoint()) placing = Placing.POINT;
            else finish(BlockPos.ZERO);
        } else
            finish(at);
    }

    /** the list of triggers, and what the next click will do */
    @SubscribeEvent
    public static void onDrawScreen(ScreenEvent.Render.Post evt) {
        if (!showing()) {
            if (SandboxClientEvents.sandboxMenuType != SandboxMenuType.TRIGGERS) {
                menuOpen = false;
                placing = Placing.NONE;
            }
            return;
        }
        List<String> lines = new ArrayList<>();
        lines.add(I18n.get(KEY + (finished ? "list_finished" : running ? "list_running" : frozen ? "list_frozen" : "list")));
        for (int i = 0; i < triggers.size(); i++) lines.add(describe(i, triggers.get(i)));
        if (!running && !triggers.isEmpty()) lines.add(I18n.get(KEY + "list_hint"));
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
        String when = I18n.get(KEY + "condition." + t.condition().name().toLowerCase());
        if (t.condition() == Trigger.Condition.TIMER) when += " " + t.value() + "s";
        String then = I18n.get(KEY + "action." + t.action().name().toLowerCase());
        if (t.action().needsPoint()) then += ": " + t.amount() + " " + I18n.get("entity.reignofnether." + t.unitName());
        if (t.action() == Trigger.Action.RESOURCES) then += " +" + t.amount();
        String wait = t.after() >= 0 ? I18n.get(KEY + "after", t.after() + 1) + ", " : "";
        String line = (i + 1) + ". " + wait + when + " → " + then;
        return t.text().isEmpty() ? line : line + " \"" + t.text() + "\"";
    }

    @SubscribeEvent
    public static void onRender(RenderLevelStageEvent evt) {
        if (evt.getStage() != RenderLevelStageEvent.Stage.AFTER_CUTOUT_BLOCKS || !showing()) return;
        // all the numbers first: drawing text flushes the line buffer, which would lose rings drawn before it
        for (int i = 0; i < triggers.size(); i++) {
            Trigger t = triggers.get(i);
            if (t.condition().needsArea()) label(evt, t.area(), String.valueOf(i + 1), 0xFFFFD83D);
            if (t.action().needsPoint())
                label(evt, t.point(), String.valueOf(i + 1), t.action() == Trigger.Action.ATTACK_WAVE ? 0xFFFF5050 : 0xFF60FF60);
        }
        for (Trigger t : triggers) {
            if (t.condition().needsArea()) ring(evt, t.area(), t.value(), 1, 0.85f, 0.2f);
            if (t.action().needsPoint()) {
                boolean enemy = t.action() == Trigger.Action.ATTACK_WAVE;
                ring(evt, t.point(), 2.5, enemy ? 1 : 0.3f, enemy ? 0.25f : 1, 0.25f);
            }
        }
        if (placing != Placing.NONE && !HudClientEvents.isMouseOverAnyButtonOrHud())
            ring(evt, CursorClientEvents.getPreselectedBlockPos(), placing == Placing.AREA ? value() : 2.5, 1, 1, 1);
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
