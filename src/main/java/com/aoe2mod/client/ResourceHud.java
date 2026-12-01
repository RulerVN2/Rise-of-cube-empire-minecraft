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

/** Thanh tài nguyên góc trên trái: icon + số, như AoE2 (food, wood, gold, stone). */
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

    /** v366: icon tài nguyên là item vanilla: thức ăn = thịt bò, gỗ = oak log, vàng = gold ingot, đá = cobblestone. */
    public static void draw(net.minecraft.client.gui.GuiGraphics g, int ordinal, int x, int y, int size) {
        if (ordinal == 1 || ordinal == 2) {                                   // v571: gỗ và vàng dùng icon pixel art của HUD (textures/gui/hud/status)
            g.blit(new ResourceLocation(Aoe2Mod.MODID, "textures/gui/hud/status/" + (ordinal == 1 ? "wood" : "gold") + ".png"), x, y, size, size, 0, 0, 32, 32, 32, 32);
            return;
        }
        if (STACKS == null) STACKS = new net.minecraft.world.item.ItemStack[] {
                new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.BEEF),
                new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.OAK_LOG),
                new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.GOLD_INGOT),
                new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.COBBLESTONE)};
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(size / 16.0F, size / 16.0F, 1.0F);
        g.renderItem(STACKS[Math.max(0, Math.min(3, ordinal))], 0, 0);
        g.pose().popPose();
    }

    /** Biểu tượng tài nguyên 16x16 theo thứ tự ResourceType (dùng cho thanh mang tài nguyên trên đầu dân làng). */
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

    /** Đếm dân làng của mình theo tài nguyên đang thu (mỗi nửa giây) cho ô số nhỏ bên phải mỗi hàng. */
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
        HudSkin.panel(g, 2, y, 62, y + 13);
        icon.run();
        g.drawString(mc.font, value, 19, y + 3, valueColor, true);
        HudSkin.panel(g, 63, y, 83, y + 13);
        g.drawCenteredString(mc.font, count, 73, y + 3, countColor);
    }

    /** Kiểu RoN: cột dọc ở góc trên trái, mỗi hàng = biểu tượng | số lượng | ô nhỏ số dân đang thu; dưới cùng là dân số và Age. */
    private static void render(GuiGraphics g, Minecraft mc) {
        countGatherers(mc);
        int y = 3;
        for (ResourceType t : ResourceType.values()) {
            if (t == ResourceType.FOOD || t == ResourceType.STONE) continue;   // v538: không còn lương thực; v548: không còn đá
            final int yy = y;
            int n = GATHER[t.ordinal()];
            row(g, mc, y, () -> draw(g, t.ordinal(), 5, yy + 1, 11),
                    Integer.toString(ClientResources.get(t.ordinal())), 0xFFFFFFFF, Integer.toString(n), n > 0 ? 0xFF7CFC00 : 0xFF8A7A5C);
            y += 14;
        }
        if (ClientPop.enabled) {
            final int yy = y;
            boolean full = ClientPop.full(), near = !full && ClientPop.count >= ClientPop.cap - 2;
            row(g, mc, y, () -> VanillaIcons.drawPop(g, 4, yy, 12), ClientPop.count + "/" + ClientPop.cap,
                    full ? 0xFFFF5555 : near ? 0xFFFFD060 : 0xFFFFFFFF, Integer.toString(idle), idle > 0 ? 0xFFFFD060 : 0xFF8A7A5C);
            y += 14;
        }
        net.minecraft.network.chat.Component age = net.minecraft.network.chat.Component.translatable("age.aoe2." + com.aoe2mod.tech.Age.byOrdinal(com.aoe2mod.tech.ClientTech.age).key);
        HudSkin.panel(g, 2, y, 83, y + 13);
        g.drawString(mc.font, mc.font.plainSubstrByWidth(age.getString(), 76), 6, y + 3, 0xFFE9C46A, true);
        y += 14;
        if (ClientPop.enabled && ClientPop.full())
            g.drawString(mc.font, net.minecraft.network.chat.Component.translatable("gui.aoe2.pop.need_houses"), 4, y + 2, 0xFFFF5555, true);
    }
}
