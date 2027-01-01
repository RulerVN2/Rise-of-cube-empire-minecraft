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
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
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
    enum Placing { NONE, CONDITION_AREA, CONDITION_TARGET, EFFECT_POS, EFFECT_TO, EFFECT_TARGET }
    private static Placing placing = Placing.NONE;
    private static int placingItem = 0;                 // which condition or effect of the chosen trigger
    private static List<TriggerHudPacket.Objective> objectives = new ArrayList<>();
    private static int countdown = 0;
    private static String countdownLabel = "";
    private static boolean menuOpen = false;
    private static final int LINES = 8;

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

    static void pick(int i, Placing what, int item) {
        select(i);
        placing = what;
        placingItem = item;
    }

    public static void hud(List<TriggerHudPacket.Objective> list, int seconds, String label, List<String> locked) {
        ProductionLocks.receive(locked);
        objectives = new ArrayList<>(list);
        countdown = seconds;
        countdownLabel = label;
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
        if (evt.getButton() == GLFW.GLFW_MOUSE_BUTTON_1 && selected < triggers.size() && !place(triggers.get(selected)))
            return;                      // a target was wanted and there is nothing under the cursor: keep picking
        placing = Placing.NONE;          // picked, or cancelled with the right button: back to the editor
        MC.setScreen(new TriggerScreen());
    }

    private static boolean place(Trigger t) {
        BlockPos at = CursorClientEvents.getPreselectedBlockPos();
        boolean condition = placing == Placing.CONDITION_AREA || placing == Placing.CONDITION_TARGET;
        if (placingItem >= (condition ? t.conditions().size() : t.effects().size())) return true;
        switch (placing) {
            case CONDITION_AREA -> put(selected, t.withCondition(placingItem, t.conditions().get(placingItem).withPos(at)));
            case EFFECT_POS -> put(selected, t.withEffect(placingItem, t.effects().get(placingItem).withPos(at)));
            case EFFECT_TO -> put(selected, t.withEffect(placingItem, t.effects().get(placingItem).withTo(at)));
            case EFFECT_TARGET -> {
                TriggerEffect e = t.effects().get(placingItem);
                var building = BuildingClientEvents.getPreselectedBuilding();
                var units = UnitClientEvents.getPreselectedUnits();
                if (!units.isEmpty())
                    e = e.withTarget(units.get(0).blockPosition(), units.get(0).getStringUUID());
                else if (building != null)
                    e = e.withTarget(building.originPos, "");
                else return false;
                put(selected, t.withEffect(placingItem, e));
            }
            case CONDITION_TARGET -> {
                TriggerCondition c = t.conditions().get(placingItem);
                var building = BuildingClientEvents.getPreselectedBuilding();
                var units = UnitClientEvents.getPreselectedUnits();
                if (!units.isEmpty())
                    c = c.withPos(units.get(0).blockPosition()).withDetail(units.get(0).getStringUUID());
                else if (building != null)
                    c = c.withPos(building.originPos).withDetail("");
                else return false;
                put(selected, t.withCondition(placingItem, c));
            }
            case NONE -> {}
        }
        return true;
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
        // a few around the chosen one: the whole list is in the editor
        int from = Math.max(0, Math.min(selected - LINES / 2, triggers.size() - LINES)), to = Math.min(triggers.size(), from + LINES);
        for (int i = from; i < to; i++) lines.add(describe(i, triggers.get(i)));
        if (to - from < triggers.size()) lines.add("§7" + I18n.get(KEY + "more", triggers.size() - (to - from)));
        if (triggers.isEmpty()) lines.add(I18n.get(KEY + "empty"));
        if (placing != Placing.NONE) lines.add(I18n.get(KEY + switch (placing) {
            case CONDITION_AREA -> "click_area";
            case CONDITION_TARGET, EFFECT_TARGET -> "click_target";
            default -> "click_point";
        }));
        Font font = MC.font;
        var graphics = evt.getGuiGraphics();
        // beside the resource icons, under the block info; small, and wrapped to the width that is left
        float scale = 0.75f;
        int left = 96, top = 36;
        int room = (int) ((evt.getScreen().width - left - 40 - (hudShown() ? HUD_WIDTH : 0)) / scale);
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
        String mark = !t.enabled() ? "§8○ " : t.heading() ? "" : t.incomplete() ? "§c! " : running ? (fired(i) ? "§a✔ " : "§e… ") : "";
        return mark + TriggerScreen.title(i);
    }

    @SubscribeEvent
    public static void onRender(RenderLevelStageEvent evt) {
        if (evt.getStage() != RenderLevelStageEvent.Stage.AFTER_CUTOUT_BLOCKS || !showing()) return;
        // all the numbers first: drawing text flushes the line buffer, which would lose rings drawn before it
        for (int i = 0; i < triggers.size(); i++) {
            String number = String.valueOf(i + 1);
            for (TriggerCondition c : triggers.get(i).conditions())
                if (!c.pos().equals(BlockPos.ZERO)) label(evt, c.pos(), number, 0xFFFFD83D);
            for (TriggerEffect e : triggers.get(i).effects())
                if (e.type().needsPos() && !e.pos().equals(BlockPos.ZERO)) label(evt, e.pos(), number, 0xFF60C0FF);
        }
        // rings of every area, each one once and rougher than the chosen trigger's, which are also white and show
        // the way its units go: many triggers must not cost many frames
        var drawn = new java.util.HashSet<String>();
        for (int i = 0; i < triggers.size(); i++) {
            boolean mine = i == selected;
            for (TriggerCondition c : triggers.get(i).conditions()) {
                if (c.pos().equals(BlockPos.ZERO)) continue;
                double radius = c.type().needsArea() ? c.value() : 2.5;
                if (c.type().needsArea() || c.type().needsTarget()) {
                    if (mine) ring(evt, c.pos(), radius, 1, 0.85f, 0.2f);
                    else if (drawn.add(c.pos().asLong() + " " + radius)) ring(evt, c.pos(), radius, 1, 0.85f, 0.2f, 20);
                    if (mine) ring(evt, c.pos(), radius + 0.4, 1, 1, 1);
                }
            }
            for (TriggerEffect e : triggers.get(i).effects()) {
                if (!e.type().needsPos() || e.pos().equals(BlockPos.ZERO)) continue;
                double radius = e.type().onArea() ? e.radius() : 2.5;
                if (mine) ring(evt, e.pos(), radius, 0.35f, 0.75f, 1);
                else if (drawn.add(e.pos().asLong() + " " + radius)) ring(evt, e.pos(), radius, 0.35f, 0.75f, 1, 20);
                if (mine) ring(evt, e.pos(), radius + 0.4, 1, 1, 1);
                if (mine && !e.to().equals(BlockPos.ZERO)) {
                    ring(evt, e.to(), e.orders() && e.mode().equals("guard") ? e.radius() : 2, 0.35f, 1, 0.35f);
                    MyRenderer.drawLine(evt.getPoseStack(), null, Vec3.atCenterOf(e.pos()).add(0, 0.7, 0),
                            Vec3.atCenterOf(e.to()).add(0, 0.7, 0), 0.35f, 1, 0.35f, 1);
                }
            }
        }
        if (placing != Placing.NONE && placing != Placing.CONDITION_TARGET && placing != Placing.EFFECT_TARGET && !HudClientEvents.isMouseOverAnyButtonOrHud())
            ring(evt, CursorClientEvents.getPreselectedBlockPos(), placedRadius(), 1, 1, 1);
    }

    private static double placedRadius() {
        if (selected >= triggers.size()) return 2.5;
        Trigger t = triggers.get(selected);
        if (placing == Placing.CONDITION_AREA && placingItem < t.conditions().size()) return t.conditions().get(placingItem).value();
        if (placing == Placing.EFFECT_POS && placingItem < t.effects().size() && t.effects().get(placingItem).type().onArea())
            return t.effects().get(placingItem).radius();
        return 2.5;
    }

    // ---- what a running test shows ----

    @SubscribeEvent
    public static void onHud(RenderGuiEvent.Post evt) {
        if (MC.screen == null) drawHud(evt.getGuiGraphics(), MC.getWindow().getGuiScaledWidth(), -1, -1);
    }

    @SubscribeEvent
    public static void onHudOverMap(ScreenEvent.Render.Post evt) {
        if (evt.getScreen() instanceof TopdownGui)
            drawHud(evt.getGuiGraphics(), evt.getScreen().width, evt.getMouseX(), evt.getMouseY());
    }

    /** a click on the list opens the objectives panel; it must not reach the map behind it */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onHudPress(ScreenEvent.MouseButtonPressed.Pre evt) {
        if (!(evt.getScreen() instanceof TopdownGui) || objectives.isEmpty() || !over(evt.getMouseX(), evt.getMouseY())) return;
        evt.setCanceled(true);
        if (evt.getButton() == GLFW.GLFW_MOUSE_BUTTON_1) MC.setScreen(new ObjectivesScreen());
    }

    @SubscribeEvent
    public static void onLeave(ClientPlayerNetworkEvent.LoggingOut evt) {
        hud(List.of(), 0, "", List.of());
    }

    static List<TriggerHudPacket.Objective> objectives() { return objectives; }

    static String countdownLine() {
        return countdown <= 0 ? "" : (countdownLabel.isEmpty() ? "" : countdownLabel + " ") + "⌛ " + countdown / 60 + ":"
                + String.format("%02d", countdown % 60);
    }

    private static final int HUD_WIDTH = 160;
    private static int hudLeft, hudTop, hudRight, hudBottom;     // where the list was last drawn

    private static boolean hudShown() { return countdown > 0 || !objectives.isEmpty(); }

    private static boolean over(double x, double y) {
        return hudShown() && x >= hudLeft && x < hudRight && y >= hudTop && y < hudBottom;
    }

    /** an objective as one line: a heading, or an empty or ticked box before its words */
    static net.minecraft.network.chat.MutableComponent line(TriggerHudPacket.Objective o, String words) {
        if (o.header()) return net.minecraft.network.chat.Component.literal(words).withStyle(ChatFormatting.GOLD);
        return o.done()
                ? net.minecraft.network.chat.Component.literal("✔ ").withStyle(ChatFormatting.GREEN)
                        .append(net.minecraft.network.chat.Component.literal(words).withStyle(ChatFormatting.GRAY, ChatFormatting.STRIKETHROUGH))
                : net.minecraft.network.chat.Component.literal("☐ " + words).withStyle(ChatFormatting.WHITE);
    }

    /** the countdown and the objectives, under the buttons of the top right corner and left of those down the edge */
    private static void drawHud(GuiGraphics graphics, int width, int mouseX, int mouseY) {
        if (!hudShown()) return;
        Font font = MC.font;
        List<net.minecraft.util.FormattedCharSequence> wrapped = new ArrayList<>();
        int room = HUD_WIDTH - 10;
        if (countdown > 0)
            wrapped.addAll(font.split(net.minecraft.network.chat.Component.literal(countdownLine()).withStyle(ChatFormatting.YELLOW), room));
        if (!objectives.isEmpty()) {
            wrapped.addAll(font.split(net.minecraft.network.chat.Component.translatable(KEY + "objectives")
                    .withStyle(ChatFormatting.GOLD, ChatFormatting.UNDERLINE), room));
            for (var o : objectives)
                if (o.onScreen()) wrapped.addAll(font.split(line(o, o.brief()), room));
        }
        int wide = 0;
        for (var s : wrapped) wide = Math.max(wide, font.width(s));
        hudRight = width - 30;
        hudLeft = hudRight - wide - 6;
        hudTop = 33;
        hudBottom = hudTop + wrapped.size() * 10 + 5;
        graphics.pose().pushPose();
        graphics.pose().translate(0, 0, 200);
        graphics.fill(hudLeft, hudTop, hudRight, hudBottom, !objectives.isEmpty() && over(mouseX, mouseY) ? 0xC0303030 : 0xA0000000);
        int y = hudTop + 3;
        for (var s : wrapped) {
            graphics.drawString(font, s, hudLeft + 3, y, 0xFFFFFF);
            y += 10;
        }
        graphics.pose().popPose();
    }

    private static void ring(RenderLevelStageEvent evt, BlockPos c, double radius, float red, float green, float blue) {
        ring(evt, c, radius, red, green, blue, 48);
    }

    private static void ring(RenderLevelStageEvent evt, BlockPos c, double radius, float red, float green, float blue, int sides) {
        Vec3 last = null;
        for (int i = 0; i <= sides; i++) {
            double a = i * Math.PI * 2 / sides;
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
