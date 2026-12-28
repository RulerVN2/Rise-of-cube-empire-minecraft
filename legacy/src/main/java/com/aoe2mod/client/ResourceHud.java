package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.economy.ResourceType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Resource bar top left: icon + number, like AoE2 (food, wood, gold, stone). */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ResourceHud {
    private static final ResourceLocation[] ICONS = new ResourceLocation[4];

    static {
        for (ResourceType t : ResourceType.values()) {
            ICONS[t.ordinal()] = new ResourceLocation(Aoe2Mod.MODID, "textures/gui/resource_" + t.key() + ".png");
        }
    }

    private ResourceHud() {}

    private static net.minecraft.world.item.ItemStack[] STACKS;

    /** v366: resource icons are vanilla items: food = beef, wood = oak log, gold = raw gold, stone = cobblestone. */
    public static void draw(net.minecraft.client.gui.GuiGraphics g, int ordinal, int x, int y, int size) {
        if (STACKS == null) STACKS = new net.minecraft.world.item.ItemStack[] {
                new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.BEEF),
                new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.OAK_LOG),
                new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.RAW_GOLD),
                new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.COBBLESTONE)};
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(size / 16.0F, size / 16.0F, 1.0F);
        g.renderItem(STACKS[Math.max(0, Math.min(3, ordinal))], 0, 0);
        g.pose().popPose();
    }

    /** 16x16 resource icons in ResourceType order (used by the carry bar over villagers' heads). */
    public static ResourceLocation icon(int ordinal) { return ICONS[Math.max(0, Math.min(ICONS.length - 1, ordinal))]; }

    @SubscribeEvent
    public static void onRegister(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("resources", (gui, g, partialTick, width, height) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.options.hideGui || mc.player == null || mc.options.renderDebug) return;
            render(g, mc);
        });
    }

    private static final int[] GATHER = new int[4];
    private static int idle, gatherStamp = -1000;

    /** Count own villagers by the resource they gather (every half second) for the small number cell right of each row. */
    private static void countGatherers(Minecraft mc) {
        if (mc.level == null || mc.player == null) return;
        int t = (int) (mc.level.getGameTime());
        if (Math.abs(t - gatherStamp) < 10) return;
        gatherStamp = t;
        java.util.Arrays.fill(GATHER, 0);
        idle = 0;
        java.util.UUID me = mc.player.getUUID();
        for (com.aoe2mod.entity.VillagerUnit v : mc.level.getEntitiesOfClass(com.aoe2mod.entity.VillagerUnit.class, mc.player.getBoundingBox().inflate(300.0D))) {
            if (!v.isAlive() || !v.getOwnerUUID().filter(me::equals).isPresent()) continue;
            var res = v.getProfession().resource;
            if (res == null) idle++;
            else GATHER[res.ordinal()]++;
        }
    }

    private static void row(GuiGraphics g, Minecraft mc, int y, Runnable icon, String value, int valueColor, String count, int countColor) {
        HudSkin.panel(g, 2, y, 21, y + 18);                                                // square icon cell like RoN
        HudSkin.panel(g, 20, y, 66, y + 18);
        HudSkin.panel(g, 65, y, 87, y + 18);
        icon.run();
        g.drawCenteredString(mc.font, value, 43, y + 5, valueColor);
        g.drawCenteredString(mc.font, count, 76, y + 5, countColor);
    }

    /** v842: bottom of the resource panel (rows + the "need houses" line), so the global queue starts under it like RoN. */
    public static int bottomY() {
        int rows = 2 + (ClientPop.enabled ? 1 : 0);
        return 3 + rows * 19 + (ClientPop.enabled && ClientPop.full() ? 11 : 0);
    }

    /** RoN style: vertical column top left, each row = icon | amount | small gatherer count cell; population and Age at the bottom. */
    private static void render(GuiGraphics g, Minecraft mc) {
        countGatherers(mc);
        int y = 3;
        for (ResourceType t : ResourceType.values()) {
            if (t == ResourceType.FOOD || t == ResourceType.STONE) continue;   // v538: no more provisions; v548: no more stone
            final int yy = y;
            int n = GATHER[t.ordinal()];
            row(g, mc, y, () -> draw(g, t.ordinal(), 5, yy + 3, 12),
                    Integer.toString(ClientResources.get(t.ordinal())), 0xFFFFFFFF, Integer.toString(n), n > 0 ? 0xFF7CFC00 : 0xFF8A7A5C);
            y += 19;
        }
        if (ClientPop.enabled) {
            final int yy = y;
            boolean full = ClientPop.full(), near = !full && ClientPop.count >= ClientPop.cap - 2;
            HudSkin.panel(g, 2, y, 21, y + 18);                                            // v856 (RoN): population = one wide cell, no third number cell (idle villagers already have the J button on the right)
            HudSkin.panel(g, 20, y, 87, y + 18);
            VanillaIcons.drawPop(g, 5, yy + 3, 12);
            g.drawCenteredString(mc.font, ClientPop.count + "/" + ClientPop.cap, 54, y + 5, full ? 0xFFFF5555 : near ? 0xFFFFD060 : 0xFFFFFFFF);
            y += 19;
        }
        // v807: Age bar removed (unlock through buildings and research like RoN / Warcraft 3)
        if (ClientPop.enabled && ClientPop.full())
            g.drawString(mc.font, net.minecraft.network.chat.Component.translatable("gui.aoe2.pop.need_houses"), 4, y + 2, 0xFFFF5555, true);
    }
}
