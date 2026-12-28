package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.ClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * v404: the mod's settings screen (opened from a button in the Esc menu): performance options for weak machines + effect toggles.
 * All values are saved in config/aoe2-client.toml (ClientConfig) and apply at once.
 */
public class Aoe2SettingsScreen extends Screen {
    private static final int[] DRAW = {64, 96, 128, 192, 256, 384};
    private static final int[] MINI = {10, 20, 40, 60, 100};
    private static final int[] HUD = {0, 2, 3, 4};
    private static final int[] CAP = {8, 12, 16, 20, 24, 32};
    private final Screen parent;

    public Aoe2SettingsScreen(Screen parent) {
        super(Component.translatable("gui.aoe2.settings.title"));
        this.parent = parent;
    }

    private static void save() {
        try { ClientConfig.SPEC.save(); } catch (RuntimeException ignored) { }
    }

    private static Component onOff(boolean v) { return Component.translatable(v ? "options.on" : "options.off"); }

    private void toggle(int col, int row, String key, ForgeConfigSpec.BooleanValue v) {
        int x = width / 2 - 154 + col * 158, y = 40 + row * 24;
        Button b = Button.builder(Component.translatable("gui.aoe2.settings." + key, onOff(v.get())), btn -> {
            v.set(!v.get());
            save();
            btn.setMessage(Component.translatable("gui.aoe2.settings." + key, onOff(v.get())));
        }).bounds(x, y, 150, 20).build();
        b.setTooltip(Tooltip.create(Component.translatable("gui.aoe2.settings." + key + ".tip")));
        addRenderableWidget(b);
    }

    private static int next(int[] opts, int cur) {
        for (int i = 0; i < opts.length; i++) if (opts[i] > cur) return opts[i];
        return opts[0];
    }

    private void cycle(int col, int row, String key, ForgeConfigSpec.IntValue v, int[] opts) {
        int x = width / 2 - 154 + col * 158, y = 40 + row * 24;
        Button b = Button.builder(Component.translatable("gui.aoe2.settings." + key, v.get()), btn -> {
            v.set(next(opts, v.get()));
            save();
            btn.setMessage(Component.translatable("gui.aoe2.settings." + key, v.get()));
        }).bounds(x, y, 150, 20).build();
        b.setTooltip(Tooltip.create(Component.translatable("gui.aoe2.settings." + key + ".tip")));
        addRenderableWidget(b);
    }

    @Override
    protected void init() {
        toggle(0, 0, "map_preload", ClientConfig.MAP_PRELOAD);
        cycle(1, 0, "preload_cap", ClientConfig.PRELOAD_CAP, CAP);
        cycle(0, 1, "unit_draw", ClientConfig.UNIT_DRAW_DISTANCE, DRAW);
        cycle(1, 1, "minimap_refresh", ClientConfig.MINIMAP_REFRESH, MINI);
        toggle(0, 2, "fog_slow", ClientConfig.FOG_SLOW);
        toggle(1, 2, "occlusion", ClientConfig.OCCLUSION_GLOW);
        toggle(0, 3, "melee_trails", ClientConfig.MELEE_TRAILS);
        toggle(1, 3, "hide_border", ClientConfig.HIDE_BORDER_EFFECT);
        cycle(0, 4, "hud_scale", ClientConfig.HUD_MAX_SCALE, HUD);
        int y = 40 + 5 * 24 + 10;
        addRenderableWidget(Button.builder(Component.translatable("gui.aoe2.settings.preset_low"), b -> preset(true)).bounds(width / 2 - 154, y, 150, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.aoe2.settings.preset_default"), b -> preset(false)).bounds(width / 2 + 4, y, 150, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> onClose()).bounds(width / 2 - 75, y + 30, 150, 20).build());
    }

    private void preset(boolean low) {
        ClientConfig.MAP_PRELOAD.set(!low);
        ClientConfig.PRELOAD_CAP.set(low ? 12 : 32);
        ClientConfig.UNIT_DRAW_DISTANCE.set(low ? 96 : 192);
        ClientConfig.MINIMAP_REFRESH.set(low ? 40 : 20);
        ClientConfig.FOG_SLOW.set(low);
        ClientConfig.OCCLUSION_GLOW.set(!low);
        ClientConfig.MELEE_TRAILS.set(!low);
        save();
        rebuildWidgets();
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        renderBackground(g);
        g.drawCenteredString(font, title, width / 2, 14, 0xFFE9C46A);
        g.drawCenteredString(font, Component.translatable("gui.aoe2.settings.hint"), width / 2, 26, 0xFFA0A0A0);
        super.render(g, mx, my, pt);
    }

    @Override
    public void onClose() { minecraft.setScreen(parent); }

    @Mod.EventBusSubscriber(modid = Aoe2Mod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
    public static final class Hooks {
        private Hooks() {}

        /** Settings button at the top left of the Esc menu. */
        @SubscribeEvent
        public static void onInit(ScreenEvent.Init.Post event) {
            if (!(event.getScreen() instanceof PauseScreen screen)) return;
            event.addListener(Button.builder(Component.translatable("gui.aoe2.settings.open"),
                    b -> Minecraft.getInstance().setScreen(new Aoe2SettingsScreen(screen))).bounds(6, 6, 150, 20).build());
        }

        /** Don't draw units / villagers / animals too far from the camera (unitDrawDistance). */
        @SubscribeEvent
        public static void onRenderLiving(RenderLivingEvent.Pre<?, ?> event) {
            if (UnitPortrait.drawing) return;                        // v724: 3D portraits aren't distance culled
            var e = event.getEntity();
            if (!(e instanceof com.aoe2mod.entity.AoeUnitEntity || e instanceof com.aoe2mod.entity.VillagerUnit || e instanceof com.aoe2mod.entity.WildGameEntity)) return;
            var cam = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
            double d = ClientConfig.UNIT_DRAW_DISTANCE.get();
            double dx = e.getX() - cam.x, dz = e.getZ() - cam.z;
            if (dx * dx + dz * dz > d * d) event.setCanceled(true);
        }
    }
}
