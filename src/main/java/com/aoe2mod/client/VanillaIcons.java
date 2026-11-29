package com.aoe2mod.client;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Biểu tượng công nghệ / vũ khí của Human và Nomad lấy từ vật phẩm vanilla, vẽ lúc chạy (không chép texture của Mojang). */
public final class VanillaIcons {
    private VanillaIcons() {}

    private static final Map<String, Item> TECH = new HashMap<>();
    private static final Map<String, Item> WEAPON = new HashMap<>();

    static {
        // Human
        TECH.put("tier_2", Items.CLOCK);  TECH.put("tier_3", Items.CLOCK);
        TECH.put("blades", Items.IRON_SWORD);
        TECH.put("sharpened_axes", Items.IRON_AXE);
        TECH.put("plating", Items.IRON_CHESTPLATE);
        TECH.put("reinforced_frame", Items.SHIELD);
        TECH.put("gunpowder", Items.GUNPOWDER);
        TECH.put("siege_ordnance", Items.TNT);
        TECH.put("heavy_satchels", Items.BUNDLE);
        TECH.put("rapid_training", Items.GOLDEN_CARROT);
        TECH.put("civil_guard", Items.IRON_HELMET);
        TECH.put("town_watch", Items.SPYGLASS);
        TECH.put("town_patrol", Items.COMPASS);
        TECH.put("guard_tower", Items.STONE_BRICKS);
        TECH.put("keep", Items.DEEPSLATE_BRICKS);
        TECH.put("loom", Items.WHITE_WOOL);
        TECH.put("wheelbarrow", Items.MINECART);
        TECH.put("hand_cart", Items.CHEST_MINECART);
        TECH.put("farm_house_expansion", Items.WHEAT);
        TECH.put("deep_picks", Items.IRON_PICKAXE);
        // Nomad
        TECH.put("honed_axes", Items.DIAMOND_AXE);
        TECH.put("bolt_tips", Items.SPECTRAL_ARROW);
        TECH.put("hide_armor", Items.LEATHER_CHESTPLATE);
        TECH.put("beast_plating", Items.IRON_HORSE_ARMOR);
        TECH.put("fire_pots", Items.FIRE_CHARGE);
        TECH.put("plunder", Items.EMERALD);
        TECH.put("light_packs", Items.LEATHER);
        TECH.put("swift_legs", Items.SUGAR);
        TECH.put("tent_expansion", Items.WHITE_BED);
        TECH.put("outpost_2", Items.COBBLESTONE_WALL);
        TECH.put("outpost_3", Items.STONE_BRICK_WALL);

        // Vũ khí (id dùng cho đơn vị Human / Nomad)
        WEAPON.put("axe", Items.IRON_AXE);
        WEAPON.put("crossbow", Items.CROSSBOW);
        WEAPON.put("raider_spear", Items.TRIDENT);
        WEAPON.put("raider_torch", Items.TORCH);
        WEAPON.put("slave_tool", Items.IRON_PICKAXE);
        WEAPON.put("summoner_totem", Items.TOTEM_OF_UNDYING);
        WEAPON.put("catapult_stone", Items.COBBLESTONE);
    }

    public static Item tech(String techId) { return TECH.get(techId); }
    public static Item weapon(String id) { return WEAPON.get(id); }

    /** Biểu tượng dân số (HUD): bánh mì. */
    public static void drawPop(GuiGraphics g, int x, int y, int size) {
        var pose = g.pose();
        pose.pushPose();
        pose.translate(x, y, 0);
        pose.scale(size / 16.0F, size / 16.0F, 1.0F);
        g.renderItem(new ItemStack(Items.BREAD), 0, 0);
        pose.popPose();
    }

    /** Vẽ vật phẩm vanilla co về size x size; trả false nếu id không có ánh xạ. */
    public static boolean drawTech(GuiGraphics g, String techId, int x, int y, int size) {
        Item it = TECH.get(techId);
        if (it == null) return false;
        var pose = g.pose();
        pose.pushPose();
        pose.translate(x, y, 0);
        float s = size / 16.0F;
        pose.scale(s, s, 1.0F);
        g.renderItem(new ItemStack(it), 0, 0);
        pose.popPose();
        return true;
    }
}
