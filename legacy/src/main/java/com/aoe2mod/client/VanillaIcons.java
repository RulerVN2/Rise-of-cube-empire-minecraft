package com.aoe2mod.client;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Human and Nomad tech / weapon icons come from vanilla items drawn at runtime (no Mojang textures copied). */
public final class VanillaIcons {
    private VanillaIcons() {}

    private static final Map<String, Item> TECH = new HashMap<>();
    private static final Map<String, Item> WEAPON = new HashMap<>();

    static {
        // Human
        TECH.put("tier_2", Items.CLOCK);  TECH.put("tier_3", Items.CLOCK);
        TECH.put("spider_jockeys", Items.SPIDER_EYE);  TECH.put("ravager_cavalry", Items.SADDLE);
        TECH.put("plague_cloud", Items.DRAGON_BREATH);     // v850: not used by any other tech
        TECH.put("lingering_potions", Items.LINGERING_POTION); TECH.put("healing_potions", Items.SPLASH_POTION); TECH.put("water_potions", Items.WATER_BUCKET); TECH.put("husks", Items.SAND);  TECH.put("strays", Items.SNOWBALL); TECH.put("drowned", Items.TRIDENT); TECH.put("silverfish", Items.INFESTED_STONE); TECH.put("spider_webs", Items.COBWEB);
        // v600: the Horde uses vanilla items instead of GPT icons
        TECH.put("rotwood_axes", Items.STONE_AXE);  TECH.put("bone_housing", Items.BONE_MEAL);  TECH.put("fortified_wall", Items.STONE_BRICK_WALL);
        TECH.put("charred_axes", Items.GOLDEN_AXE);  TECH.put("gilded_picks", Items.GOLDEN_PICKAXE);  TECH.put("hoglin_cavalry", Items.SADDLE);  TECH.put("ghast_summoning", Items.GHAST_TEAR);  TECH.put("wither_rites", Items.WITHER_SKELETON_SKULL);  TECH.put("nether_housing", Items.NETHER_BRICKS);  TECH.put("blades", Items.IRON_SWORD);
        TECH.put("sharpened_axes", Items.IRON_AXE);
        TECH.put("tribal_axes", Items.WOODEN_AXE);
        TECH.put("tribal_picks", Items.STONE_PICKAXE);
        TECH.put("plating", Items.IRON_CHESTPLATE);
        TECH.put("reinforced_frame", Items.SHIELD);
        TECH.put("gunpowder", Items.GUNPOWDER);
        TECH.put("siege_ordnance", Items.PISTON);
        TECH.put("heavy_satchels", Items.BUNDLE);
        TECH.put("golem_smithing", Items.IRON_BLOCK);
        TECH.put("portal_capacity", Items.CHEST);
        TECH.put("brute_shields", Items.SHIELD);
        TECH.put("cleaving_flails", Items.IRON_AXE);
        TECH.put("greedy_tridents", Items.GOLD_NUGGET);
        TECH.put("cube_magma", Items.MAGMA_CREAM);
        TECH.put("bloodlust", Items.REDSTONE);
        TECH.put("soul_fireballs", Items.FIRE_CHARGE);
        TECH.put("fire_resistance", Items.BONE);
        TECH.put("wither_clouds", Items.WITHER_ROSE);
        TECH.put("blaze_firewall", Items.BLAZE_POWDER);
        TECH.put("mass_burial", Items.SKELETON_SKULL);
        TECH.put("slime_conversion", Items.SLIME_BALL);
        TECH.put("vigor", Items.HONEY_BOTTLE);
        TECH.put("arcane_focus", Items.GLOWSTONE_DUST);
        TECH.put("arcane_surge", Items.AMETHYST_SHARD);
        TECH.put("heavy_stones", Items.FLINT);
        TECH.put("iron_bindings", Items.CHAIN);
        TECH.put("drill_training", Items.NETHERITE_SWORD);  TECH.put("extended_muster", Items.GOAT_HORN);
        TECH.put("zeal", Items.ENCHANTED_BOOK);
        TECH.put("evoker_vexes", Items.TOTEM_OF_UNDYING);
        TECH.put("breaching", Items.DIAMOND_SWORD);
        TECH.put("fortifying", Items.GOLDEN_APPLE);

        TECH.put("resource_capacity", Items.CHEST);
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
        TECH.put("serrated_bones", Items.BONE);  TECH.put("bone_plating", Items.BONE_BLOCK);  TECH.put("bone_arrowheads", Items.ARROW);   // v838 The Horde
        TECH.put("beast_plating", Items.IRON_HORSE_ARMOR);  TECH.put("fungus_feed", Items.RED_MUSHROOM);
        TECH.put("fire_pots", Items.FIRE_CHARGE);
        TECH.put("plunder", Items.EMERALD);
        TECH.put("quick_charge", Items.CROSSBOW);
        TECH.put("maiming", Items.IRON_AXE);
        TECH.put("multishot", Items.ARROW);
        TECH.put("light_packs", Items.LEATHER);
        TECH.put("swift_legs", Items.SUGAR);
        TECH.put("tent_expansion", Items.WHITE_BED);
        TECH.put("outpost_2", Items.COBBLESTONE_WALL);
        TECH.put("outpost_3", Items.STONE_BRICK_WALL);

        // Weapons (ids used by Human / Nomad units)
        WEAPON.put("axe", Items.IRON_AXE);
        WEAPON.put("crossbow", Items.CROSSBOW);
        WEAPON.put("raider_spear", Items.TRIDENT);
        WEAPON.put("raider_torch", Items.TORCH);
        WEAPON.put("slave_tool", Items.IRON_PICKAXE);
        WEAPON.put("evoker_totem", Items.TOTEM_OF_UNDYING);
        WEAPON.put("catapult_stone", Items.COBBLESTONE);
    }

    // ---- Buildings: one representative vanilla item
    private static final Map<String, Item> BUILDING = new HashMap<>();
    // ---- Human units: one item (weapon / horse armour); mod items (musket, rocket) use aoe2:<name>
    private static final Map<String, Item> HUMAN_UNIT = new HashMap<>();
    // ---- Nomad units: an Illager mob egg as background + a small badge bottom right to tell variants apart
    private record Badge(Item base, Item badge) {}
    /** Front face of vanilla mobs: type, head centre height (blocks from feet), head width (blocks). */
    private record Head(net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.LivingEntity> type, float y, float w) {}
    private static final Map<Item, Head> HEADS = new HashMap<>();
    private static final Map<net.minecraft.world.entity.EntityType<?>, net.minecraft.world.entity.LivingEntity> MOBS = new HashMap<>();
    private static net.minecraft.world.level.Level mobLevel;
    private static final Map<String, Badge> NOMAD_UNIT = new HashMap<>();
    private static final Map<String, Badge> NETHER_UNIT = new HashMap<>();

    static {
        BUILDING.put("town_center", Items.BELL);          BUILDING.put("house", Items.OAK_PLANKS);
        BUILDING.put("lumber_camp", Items.OAK_LOG);      BUILDING.put("mining_camp", Items.IRON_ORE);
        BUILDING.put("mill", Items.COMPOSTER);           BUILDING.put("market", Items.EMERALD_BLOCK);
        BUILDING.put("barracks", Items.GRINDSTONE);       BUILDING.put("stable", Items.HAY_BLOCK);
        BUILDING.put("blacksmith", Items.ANVIL);          BUILDING.put("university", Items.ENCHANTING_TABLE);
        BUILDING.put("siege_workshop", Items.DISPENSER);  BUILDING.put("watch_tower", Items.COBBLESTONE);
        BUILDING.put("guard_tower", Items.STONE_BRICKS);      BUILDING.put("keep", Items.DEEPSLATE_BRICKS);
        BUILDING.put("bastion", Items.POLISHED_BLACKSTONE_BRICKS);   BUILDING.put("wither_shrine", Items.WITHER_SKELETON_SKULL);   BUILDING.put("basalt_springs", Items.MAGMA_BLOCK);   BUILDING.put("iron_golem_building", Items.IRON_BLOCK);
        BUILDING.put("portal", Items.OBSIDIAN);   BUILDING.put("portal_basic", Items.CRYING_OBSIDIAN);   BUILDING.put("portal_blue", Items.WARPED_PLANKS);   BUILDING.put("portal_military", Items.RED_NETHER_BRICKS);   BUILDING.put("fortress", Items.POLISHED_BLACKSTONE_BRICKS);   BUILDING.put("dark_tower", Items.CHISELED_POLISHED_BLACKSTONE);   BUILDING.put("hoglin_stable", Items.CRIMSON_NYLIUM);   BUILDING.put("flame_spire", Items.SOUL_CAMPFIRE);   BUILDING.put("nether_house", Items.NETHER_BRICKS);   BUILDING.put("portal_blue", Items.WARPED_NYLIUM);   BUILDING.put("central_portal", Items.CRYING_OBSIDIAN);   BUILDING.put("bridge", Items.OAK_SLAB);   BUILDING.put("palisade_wall", Items.OAK_FENCE);   BUILDING.put("stone_wall", Items.COBBLESTONE_WALL);
        BUILDING.put("fortified_wall", Items.STONE_BRICK_WALL);
        BUILDING.put("witch_hut", Items.CAULDRON);        BUILDING.put("crypt", Items.SKELETON_SKULL);   // The Horde
        BUILDING.put("swamp_nest", Items.SLIME_BLOCK);
        BUILDING.put("palisade_gate", Items.OAK_FENCE_GATE); BUILDING.put("stone_gate", Items.IRON_BLOCK);

        HUMAN_UNIT.put("swordman", Items.IRON_SWORD); HUMAN_UNIT.put("field_medic", Items.GOLDEN_APPLE); HUMAN_UNIT.put("wizard", Items.BLAZE_ROD);
        HUMAN_UNIT.put("militia", Items.STONE_SWORD);     HUMAN_UNIT.put("man_at_arms", Items.IRON_SWORD);
        HUMAN_UNIT.put("long_swordsman", Items.DIAMOND_SWORD);
        HUMAN_UNIT.put("knight", Items.IRON_HORSE_ARMOR); HUMAN_UNIT.put("cavalier", Items.GOLDEN_HORSE_ARMOR);
        HUMAN_UNIT.put("paladin", Items.DIAMOND_HORSE_ARMOR);
        HUMAN_UNIT.put("monk", Items.GOLDEN_APPLE);       HUMAN_UNIT.put("bombard_cannon", Items.TNT);
        HUMAN_UNIT.put("battering_ram", Items.IRON_BLOCK);

        HEADS.put(Items.VINDICATOR_SPAWN_EGG, new Head(net.minecraft.world.entity.EntityType.VINDICATOR, 1.62F, 0.62F));
        HEADS.put(Items.PILLAGER_SPAWN_EGG, new Head(net.minecraft.world.entity.EntityType.PILLAGER, 1.62F, 0.62F));
        HEADS.put(Items.EVOKER_SPAWN_EGG, new Head(net.minecraft.world.entity.EntityType.EVOKER, 1.62F, 0.62F));
        HEADS.put(Items.RAVAGER_SPAWN_EGG, new Head(net.minecraft.world.entity.EntityType.RAVAGER, 1.95F, 1.1F));
        HEADS.put(Items.HORSE_SPAWN_EGG, new Head(net.minecraft.world.entity.EntityType.HORSE, 1.45F, 0.9F));
        // v623: Nether: Piglin Brute face as faction icon; units = mob face + weapon badge
        HEADS.put(Items.PIGLIN_SPAWN_EGG, new Head(net.minecraft.world.entity.EntityType.PIGLIN, 1.62F, 0.62F));
        HEADS.put(Items.PIGLIN_BRUTE_SPAWN_EGG, new Head(net.minecraft.world.entity.EntityType.PIGLIN_BRUTE, 1.62F, 0.62F));
        HEADS.put(Items.HOGLIN_SPAWN_EGG, new Head(net.minecraft.world.entity.EntityType.HOGLIN, 1.1F, 0.9F));
        HEADS.put(Items.WITHER_SKELETON_SPAWN_EGG, new Head(net.minecraft.world.entity.EntityType.WITHER_SKELETON, 2.0F, 0.62F));
        HEADS.put(Items.BLAZE_SPAWN_EGG, new Head(net.minecraft.world.entity.EntityType.BLAZE, 1.5F, 0.8F));
        HEADS.put(Items.MAGMA_CUBE_SPAWN_EGG, new Head(net.minecraft.world.entity.EntityType.MAGMA_CUBE, 0.5F, 0.5F));
        NETHER_UNIT.put("villager", new Badge(Items.PIGLIN_SPAWN_EGG, Items.IRON_PICKAXE));
        NETHER_UNIT.put("piglin_grunt", new Badge(Items.PIGLIN_SPAWN_EGG, Items.GOLDEN_SWORD));
        NETHER_UNIT.put("piglin_headhunter", new Badge(Items.PIGLIN_SPAWN_EGG, Items.TRIDENT));
        NETHER_UNIT.put("piglin_marksman", new Badge(Items.PIGLIN_SPAWN_EGG, Items.CROSSBOW));
        NETHER_UNIT.put("piglin_brute", new Badge(Items.PIGLIN_BRUTE_SPAWN_EGG, Items.GOLDEN_AXE));
        NETHER_UNIT.put("marauder", new Badge(Items.PIGLIN_BRUTE_SPAWN_EGG, Items.IRON_AXE));
        NETHER_UNIT.put("strider", new Badge(Items.STRIDER_SPAWN_EGG, Items.WARPED_FUNGUS_ON_A_STICK));
        NETHER_UNIT.put("hoglin", new Badge(Items.HOGLIN_SPAWN_EGG, Items.CRIMSON_FUNGUS));
        NETHER_UNIT.put("baby_hoglin", new Badge(Items.HOGLIN_SPAWN_EGG, Items.LEATHER));
        NETHER_UNIT.put("witherborn", new Badge(Items.WITHER_SKELETON_SPAWN_EGG, Items.WITHER_ROSE));
        NETHER_UNIT.put("wither_skeleton", new Badge(Items.WITHER_SKELETON_SPAWN_EGG, Items.STONE_SWORD));
        NETHER_UNIT.put("blaze", new Badge(Items.BLAZE_SPAWN_EGG, Items.BLAZE_ROD));
        NETHER_UNIT.put("ghast", new Badge(Items.GHAST_SPAWN_EGG, Items.FIRE_CHARGE)); NETHER_UNIT.put("gilded_tusker", new Badge(Items.PIGLIN_SPAWN_EGG, Items.CROSSBOW));
        NETHER_UNIT.put("magma_cube", new Badge(Items.MAGMA_CUBE_SPAWN_EGG, Items.MAGMA_BLOCK));
        NOMAD_UNIT.put("axeman", new Badge(Items.VINDICATOR_SPAWN_EGG, Items.IRON_AXE)); NOMAD_UNIT.put("evoker", new Badge(Items.EVOKER_SPAWN_EGG, Items.TOTEM_OF_UNDYING)); NOMAD_UNIT.put("windcaller", new Badge(Items.EVOKER_SPAWN_EGG, Items.FEATHER));
        NOMAD_UNIT.put("militia", new Badge(Items.VINDICATOR_SPAWN_EGG, Items.STONE_AXE));
        NOMAD_UNIT.put("man_at_arms", new Badge(Items.VINDICATOR_SPAWN_EGG, Items.IRON_AXE));
        NOMAD_UNIT.put("pillager", new Badge(Items.PILLAGER_SPAWN_EGG, Items.CROSSBOW));
        NOMAD_UNIT.put("mounted_crossbowman", new Badge(Items.PILLAGER_SPAWN_EGG, Items.SADDLE));
        NOMAD_UNIT.put("raider", new Badge(Items.PILLAGER_SPAWN_EGG, Items.TORCH));
        NOMAD_UNIT.put("nordic_troops", new Badge(Items.PILLAGER_SPAWN_EGG, Items.SHIELD));
        NOMAD_UNIT.put("monk", new Badge(Items.EVOKER_SPAWN_EGG, Items.TOTEM_OF_UNDYING));
        NOMAD_UNIT.put("ravager", new Badge(Items.RAVAGER_SPAWN_EGG, Items.SADDLE));
        NOMAD_UNIT.put("battering_ram", new Badge(Items.RAVAGER_SPAWN_EGG, Items.OAK_PLANKS));
        NOMAD_UNIT.put("capped_ram", new Badge(Items.RAVAGER_SPAWN_EGG, Items.IRON_CHESTPLATE));
        NOMAD_UNIT.put("mounted_catapult", new Badge(Items.HORSE_SPAWN_EGG, Items.COBBLESTONE));
        NOMAD_UNIT.put("onager", new Badge(Items.HORSE_SPAWN_EGG, Items.FIRE_CHARGE));
    }

    static void item(GuiGraphics g, ItemStack st, float x, float y, float size, float z) {
        var pose = g.pose();
        pose.pushPose();
        pose.translate(x, y, z);
        pose.scale(size / 16.0F, size / 16.0F, 1.0F);
        g.renderItem(st, 0, 0);
        pose.popPose();
    }

    /** Draw the mob's front (real render with the vanilla model, cropped to the head); false if no client world yet. */
    private static boolean drawHead(GuiGraphics g, Head h, int x, int y, int size) {
        var mc = net.minecraft.client.Minecraft.getInstance();
        if (mc.level == null) return false;
        if (mobLevel != mc.level) { MOBS.clear(); mobLevel = mc.level; }
        net.minecraft.world.entity.LivingEntity e = MOBS.computeIfAbsent(h.type(), t -> (net.minecraft.world.entity.LivingEntity) t.create(mc.level));
        if (e == null) return false;
        float scale = size / h.w();                                    // px per block: a head h.w blocks wide fills the cell
        int cx = x + size / 2, feet = Math.round(y + size / 2.0F + h.y() * scale);
        g.enableScissor(x, y, x + size, y + size);
        net.minecraft.client.gui.screens.inventory.InventoryScreen.renderEntityInInventoryFollowsMouse(g, cx, feet, Math.round(scale), 0.0F, 0.0F, e);
        g.disableScissor();
        return true;
    }

    private static ItemStack mod(String name) {
        var it = net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("aoe2", name));
        return it == null || it == Items.AIR ? ItemStack.EMPTY : new ItemStack(it);
    }

    /** Draw a building icon with a vanilla item; false if not mapped. */
    public static boolean drawBuilding(GuiGraphics g, String buildingId, int x, int y, int size) {
        Item it = BUILDING.get(buildingId);
        if (it == null) return false;
        item(g, new ItemStack(it), x, y, size, 0.0F);
        return true;
    }

    /** Draw a Human / Nomad unit icon (by the current civ); false if not mapped. */
    /** GPT-drawn 32x32 head icon (textures/gui/unit_head/<art>_head.png): temporary unit id by civ -> new art name. */
    private static final Map<String, String> HUMAN_HEAD = new HashMap<>();
    private static final Map<String, String> NOMAD_HEAD = new HashMap<>();
    private static final Map<String, String> HORDE_HEAD = new HashMap<>();
    private static final Map<String, ResourceLocation> HEAD_TEX = new HashMap<>();

    static {
        for (String u : new String[]{"swordman", "militia", "man_at_arms", "long_swordsman"}) HUMAN_HEAD.put(u, "swordsman");
        HUMAN_HEAD.put("field_medic", "field_medic");
        for (String u : new String[]{"knight", "cavalier", "paladin"}) HUMAN_HEAD.put(u, "cavalry");
        HUMAN_HEAD.put("villager", "worker");  HUMAN_HEAD.put("ashigaru", "musketeer");
        HUMAN_HEAD.put("rocket_soldier", "rocket_soldier");  HUMAN_HEAD.put("monk", "field_medic");
        HUMAN_HEAD.put("bombard_cannon", "cannon");  HUMAN_HEAD.put("iron_golem", "iron_golem");
        for (String u : new String[]{"axeman", "militia", "man_at_arms"}) NOMAD_HEAD.put(u, "axeman");
        NOMAD_HEAD.put("evoker", "evoker");
        HORDE_HEAD.put("villager", "zombie_worker");  HORDE_HEAD.put("witch", "witch");  HORDE_HEAD.put("husk", "husk");  HORDE_HEAD.put("zombie", "zombie");      // The Horde (GPT head images)
        HORDE_HEAD.put("skeleton_archer", "skeleton_archer");  HORDE_HEAD.put("zombie_brute", "zombie_brute");
        for (String m : new String[]{"slime", "spider", "cave_spider", "creeper"}) HORDE_HEAD.put(m, m);
        HORDE_HEAD.put("slime_small", "slime");
        HORDE_HEAD.put("corpse_wagon", "corpse_wagon");
        NOMAD_HEAD.put("villager", "slave");  NOMAD_HEAD.put("pillager", "pillager");
        NOMAD_HEAD.put("mounted_crossbowman", "mounted_crossbowman");  NOMAD_HEAD.put("raider", "raider");
        NOMAD_HEAD.put("monk", "evoker");
        for (String u : new String[]{"battering_ram", "capped_ram", "ravager"}) NOMAD_HEAD.put(u, "rhino_ram");
    }

    private static boolean drawHeadPng(GuiGraphics g, String art, int x, int y, int size) {
        if (art == null) return false;
        ResourceLocation tex = HEAD_TEX.computeIfAbsent(art, a -> new ResourceLocation(com.aoe2mod.Aoe2Mod.MODID, "textures/gui/unit_head/" + a + "_head.png"));
        g.blit(tex, x, y, size, size, 0.0F, 0.0F, 32, 32, 32, 32);
        return true;
    }

    // ---- v546: unit icon = front of the head, cut straight from the unit's own skin by the vanilla frame UV (like player heads in the tab list),
    //      plus a vanilla item badge in the corner to tell units with the same frame apart. GPT head images no longer used.
    private enum Kind { VILLAGER, HUMANOID, GOLEM, CUBE, STRIDER, SPIDER, SLIME, RAVAGER, PIGLIN, GHAST, HOGLIN, MAGMA, WOLF, LLAMA, CAMEL }
    private record Face(ResourceLocation tex, Kind kind, int tw, int th, Item badge) {}
    private static final Map<String, Face> FACE_HUMAN = new HashMap<>(), FACE_NOMAD = new HashMap<>(), FACE_HORDE = new HashMap<>(), FACE_NETHER = new HashMap<>();
    private static final ResourceLocation SPIDER_EYES = new ResourceLocation("minecraft", "textures/entity/spider_eyes.png");

    private static Face art(String name, Kind k, Item badge) {
        int t = k == Kind.GOLEM ? 128 : 64;
        return new Face(new ResourceLocation(com.aoe2mod.Aoe2Mod.MODID, "textures/entity/unit/art/" + name + "_skin.png"), k, t, k == Kind.CUBE || k == Kind.SPIDER || k == Kind.SLIME ? 32 : t, badge);
    }

    private static Face vanilla(String path, Kind k, int tw, int th, Item badge) {
        return new Face(new ResourceLocation("minecraft", "textures/entity/" + path + ".png"), k, tw, th, badge);
    }

    static {
        // v629: Nether: faces cut straight from vanilla skins (like RoN's mobheads, but no images shipped)
        Face piglin = vanilla("piglin/piglin", Kind.PIGLIN, 64, 64, null);
        FACE_NETHER.put("villager", vanilla("piglin/zombified_piglin", Kind.PIGLIN, 64, 64, Items.IRON_PICKAXE));
        FACE_NETHER.put("piglin_grunt", vanilla("piglin/piglin", Kind.PIGLIN, 64, 64, Items.GOLDEN_SWORD));
        FACE_NETHER.put("piglin_headhunter", vanilla("piglin/piglin", Kind.PIGLIN, 64, 64, Items.TRIDENT));
        FACE_NETHER.put("piglin_marksman", vanilla("piglin/piglin", Kind.PIGLIN, 64, 64, Items.CROSSBOW));
        FACE_NETHER.put("piglin_brute", vanilla("piglin/piglin_brute", Kind.PIGLIN, 64, 64, Items.GOLDEN_AXE));
        FACE_NETHER.put("marauder", vanilla("piglin/piglin_brute", Kind.PIGLIN, 64, 64, Items.IRON_AXE));
        FACE_NETHER.put("strider", vanilla("strider/strider", Kind.STRIDER, 64, 128, Items.WARPED_FUNGUS_ON_A_STICK));
        FACE_NETHER.put("hoglin", vanilla("hoglin/hoglin", Kind.HOGLIN, 128, 64, Items.CRIMSON_FUNGUS));
        FACE_NETHER.put("baby_hoglin", vanilla("hoglin/hoglin", Kind.HOGLIN, 128, 64, Items.LEATHER));
        FACE_NETHER.put("witherborn", vanilla("skeleton/wither_skeleton", Kind.HUMANOID, 64, 32, Items.WITHER_ROSE));
        FACE_NETHER.put("wither_skeleton", vanilla("skeleton/wither_skeleton", Kind.HUMANOID, 64, 32, Items.STONE_SWORD));
        FACE_NETHER.put("blaze", vanilla("blaze", Kind.CUBE, 64, 32, Items.BLAZE_ROD));
        FACE_NETHER.put("magma_cube", vanilla("slime/magmacube", Kind.MAGMA, 64, 32, Items.MAGMA_BLOCK));   // v635
        FACE_NETHER.put("gilded_tusker", vanilla("piglin/piglin", Kind.PIGLIN, 64, 64, Items.CROSSBOW));   // v797 placeholder
        FACE_NETHER.put("ghast", vanilla("ghast/ghast", Kind.GHAST, 64, 32, Items.FIRE_CHARGE));
        // v640: the other three factions also cut faces from vanilla skins (like Nether), units told apart by item badges
        FACE_HUMAN.put("villager", vanilla("villager/villager", Kind.VILLAGER, 64, 64, Items.IRON_AXE));
        for (String u : new String[]{"swordman", "militia", "man_at_arms", "long_swordsman"}) FACE_HUMAN.put(u, vanilla("villager/villager", Kind.VILLAGER, 64, 64, Items.IRON_SWORD));
        FACE_HUMAN.put("ashigaru", vanilla("villager/villager", Kind.VILLAGER, 64, 64, Items.CROSSBOW));
        FACE_HUMAN.put("boomhand_gunner", vanilla("villager/villager", Kind.VILLAGER, 64, 64, Items.FIRE_CHARGE));
        FACE_HUMAN.put("rocket_soldier", vanilla("villager/villager", Kind.VILLAGER, 64, 64, Items.FIRE_CHARGE));
        for (String u : new String[]{"knight", "cavalier", "paladin"}) FACE_HUMAN.put(u, vanilla("villager/villager", Kind.VILLAGER, 64, 64, Items.IRON_HORSE_ARMOR));
        FACE_HUMAN.put("wizard", vanilla("villager/villager", Kind.VILLAGER, 64, 64, Items.BLAZE_ROD));   // v795
        for (String u : new String[]{"field_medic", "monk"}) FACE_HUMAN.put(u, vanilla("villager/villager", Kind.VILLAGER, 64, 64, Items.GOLDEN_APPLE));
        FACE_HUMAN.put("llama", vanilla("llama/creamy", Kind.LLAMA, 128, 64, Items.LEAD));          // v679: Llama face (eyes + muzzle + ears)
        FACE_HUMAN.put("wolf", vanilla("wolf/wolf", Kind.WOLF, 64, 32, null));       // v664
        FACE_HUMAN.put("iron_golem", vanilla("iron_golem/iron_golem", Kind.GOLEM, 128, 128, null));
        FACE_NOMAD.put("villager", vanilla("illager/pillager", Kind.VILLAGER, 64, 64, Items.IRON_SHOVEL));
        for (String u : new String[]{"axeman", "militia", "man_at_arms"}) FACE_NOMAD.put(u, vanilla("illager/vindicator", Kind.VILLAGER, 64, 64, Items.IRON_AXE));
        FACE_NOMAD.put("camel_rider", vanilla("camel/camel", Kind.CAMEL, 128, 128, Items.IRON_AXE));   // v679: Camel face
        FACE_NOMAD.put("nordic_troops", art("nordic_troops", Kind.VILLAGER, Items.SHIELD));   // v907
        FACE_NOMAD.put("raider", vanilla("illager/vindicator", Kind.VILLAGER, 64, 64, Items.TORCH));
        FACE_NOMAD.put("pillager", vanilla("illager/pillager", Kind.VILLAGER, 64, 64, Items.CROSSBOW));
        FACE_NOMAD.put("mounted_crossbowman", vanilla("illager/pillager", Kind.VILLAGER, 64, 64, Items.SADDLE));
        for (String u : new String[]{"evoker", "monk"}) FACE_NOMAD.put(u, vanilla("illager/evoker", Kind.VILLAGER, 64, 64, Items.TOTEM_OF_UNDYING));
        FACE_NOMAD.put("windcaller", vanilla("illager/illusioner", Kind.VILLAGER, 64, 64, Items.FEATHER));   // v793
        for (String u : new String[]{"battering_ram", "capped_ram", "ravager"})
            FACE_NOMAD.put(u, new Face(new ResourceLocation("minecraft", "textures/entity/illager/ravager.png"), Kind.RAVAGER, 128, 128, null));
        FACE_HORDE.put("villager", vanilla("zombie_villager/zombie_villager", Kind.VILLAGER, 64, 64, Items.IRON_HOE));
        FACE_HORDE.put("zombie", vanilla("zombie/zombie", Kind.HUMANOID, 64, 64, null));
        FACE_HORDE.put("husk", vanilla("zombie/husk", Kind.HUMANOID, 64, 64, null));
        FACE_HORDE.put("skeleton_archer", vanilla("skeleton/skeleton", Kind.HUMANOID, 64, 32, Items.BOW));
        FACE_HORDE.put("zombie_brute", new Face(new ResourceLocation(com.aoe2mod.Aoe2Mod.MODID, "textures/entity/unit/zombie_brute.png"), Kind.HUMANOID, 64, 64, Items.IRON_AXE));
        FACE_HORDE.put("stray", vanilla("skeleton/stray", Kind.HUMANOID, 64, 32, Items.BOW));
        FACE_HORDE.put("bonecrack_crawler", vanilla("skeleton/skeleton", Kind.HUMANOID, 64, 32, null));   FACE_HORDE.put("flittermass_swarm", vanilla("zombie/zombie", Kind.HUMANOID, 64, 64, null));   // v818 (the real faces come from HEAD3D)
        FACE_HORDE.put("stray_goat", vanilla("skeleton/stray", Kind.HUMANOID, 64, 32, Items.BOW));   // v792
        FACE_HORDE.put("witch", vanilla("witch", Kind.VILLAGER, 64, 128, null));
        FACE_HORDE.put("creeper", vanilla("creeper/creeper", Kind.CUBE, 64, 32, null));
        FACE_HORDE.put("spider", vanilla("spider/spider", Kind.SPIDER, 64, 32, null));
        FACE_HORDE.put("cave_spider", vanilla("spider/cave_spider", Kind.SPIDER, 64, 32, null));
        FACE_HORDE.put("drowned", vanilla("zombie/drowned", Kind.HUMANOID, 64, 64, Items.TRIDENT));
        FACE_HORDE.put("zoglin", vanilla("hoglin/zoglin", Kind.HOGLIN, 128, 64, null));
        FACE_HORDE.put("silverfish", vanilla("silverfish", Kind.CUBE, 64, 32, null));
        FACE_HORDE.put("slime", vanilla("slime/slime", Kind.SLIME, 64, 32, null));
        FACE_HORDE.put("slime_small", vanilla("slime/slime", Kind.SLIME, 64, 32, Items.SLIME_BALL));
    }

    /** Siege engines have no face: vanilla items. */
    private static final Map<String, Item> SIEGE_ITEM = Map.of("bombard_cannon", Items.TNT, "corpse_wagon", Items.ZOMBIE_HEAD,
            "mounted_catapult", Items.DISPENSER, "lava_tank", Items.LAVA_BUCKET, "wolf", Items.BONE);

    private static void part(GuiGraphics g, ResourceLocation t, int dx, int dy, int dw, int dh, int u, int v, int uw, int vh, int tw, int th) {
        g.blit(t, dx, dy, dw, dh, (float) u, (float) v, uw, vh, tw, th);
    }

    /** Draw the face on a 10x10 grid (unit = size / 10 px). */
    private static void drawFace(GuiGraphics g, Face f, int x, int y, int size) {
        var pose = g.pose();
        pose.pushPose();
        pose.translate(x, y, 0.0F);
        pose.scale(size / 10.0F, size / 10.0F, 1.0F);
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        com.mojang.blaze3d.systems.RenderSystem.defaultBlendFunc();
        ResourceLocation t = f.tex();
        int tw = f.tw(), th = f.th();
        switch (f.kind()) {
            case VILLAGER, GOLEM -> {                        // 8x10 head + 2x4 nose (Villager / Illager / Witch / Iron Golem)
                part(g, t, 1, 0, 8, 10, 8, 8, 8, 10, tw, th);
                if (f.kind() == Kind.VILLAGER) part(g, t, 1, 0, 8, 10, 40, 8, 8, 10, tw, th);     // hat / hair layer
                part(g, t, 4, 7, 2, 3, 26, 2, 2, 3, tw, th);
            }
            case HUMANOID -> {                               // Zombie / Husk / Skeleton: 8x8 face + hat layer
                part(g, t, 1, 1, 8, 8, 8, 8, 8, 8, tw, th);
                part(g, t, 1, 1, 8, 8, 40, 8, 8, 8, tw, th);
            }
            case CUBE -> part(g, t, 1, 1, 8, 8, 8, 8, 8, 8, tw, th);                      // Creeper
            case STRIDER -> part(g, t, 1, 2, 8, 7, 16, 16, 16, 14, tw, th);              // v839: Strider body front (texOffs 0,0, box 16x14x16): the CUBE crop at (8,8) was empty, so the face vanished
            case SPIDER -> {                                 // spider head + vanilla red eyes
                part(g, t, 1, 1, 8, 8, 40, 12, 8, 8, tw, th);
                part(g, SPIDER_EYES, 1, 1, 8, 8, 40, 12, 8, 8, 64, 32);
            }
            case SLIME -> {                                  // core + eyes + mouth, under the outer shell
                part(g, t, 2, 2, 6, 6, 6, 22, 6, 6, tw, th);
                part(g, t, 2, 3, 2, 2, 34, 2, 2, 2, tw, th);
                part(g, t, 6, 3, 2, 2, 34, 6, 2, 2, tw, th);
                part(g, t, 5, 6, 1, 1, 33, 9, 1, 1, tw, th);
                part(g, t, 1, 1, 8, 8, 8, 8, 8, 8, tw, th);
            }
            case MAGMA -> {                                  // v635: Magma Cube has no ready face tile: the body's dark red background + 2 eyes assembled from the texture's own pixels (orange above, yellow below)
                part(g, t, 1, 1, 8, 8, 8, 8, 8, 8, tw, th);
                part(g, t, 2, 3, 2, 1, 33, 18, 2, 1, tw, th);
                part(g, t, 6, 3, 2, 1, 37, 18, 2, 1, tw, th);
                part(g, t, 2, 4, 1, 1, 33, 27, 1, 1, tw, th);
                part(g, t, 3, 4, 1, 1, 34, 27, 1, 1, tw, th);
                part(g, t, 6, 4, 1, 1, 37, 27, 1, 1, tw, th);
                part(g, t, 7, 4, 1, 1, 38, 27, 1, 1, tw, th);
            }
            case RAVAGER -> part(g, t, 1, 0, 8, 10, 16, 16, 16, 20, tw, th);
            case PIGLIN -> {                                 // 10x8 Piglin head + 4x4 nose (Piglin / Brute / Zombified Piglin)
                part(g, t, 0, 1, 10, 8, 8, 8, 10, 8, tw, th);
                part(g, t, 3, 5, 4, 4, 32, 2, 4, 4, tw, th);
            }
            case GHAST -> part(g, t, 0, 0, 10, 10, 16, 16, 16, 16, tw, th);
            case HOGLIN -> {                                 // v664: top of the Hoglin head (eyes + muzzle, like RoN mobheads) instead of the muzzle front (only a nostril strip)
                part(g, t, 1, 0, 8, 10, 80, 1, 14, 19, tw, th);
                part(g, t, 0, 5, 1, 3, 2, 14, 2, 4, tw, th);                          // two tusks
                part(g, t, 9, 5, 1, 3, 12, 14, 2, 4, tw, th);
            }
            case LLAMA -> {                                  // v679: Llama: two ears + face with eyes (8x18 neck box) + 4x4 muzzle below
                part(g, t, 1, 0, 2, 3, 19, 2, 3, 3, tw, th);
                part(g, t, 7, 0, 2, 3, 19, 2, 3, 3, tw, th);
                part(g, t, 1, 2, 8, 8, 6, 20, 8, 8, tw, th);
                part(g, t, 3, 6, 4, 4, 9, 9, 4, 4, tw, th);
            }
            case CAMEL -> part(g, t, 0, 1, 10, 8, 25, 7, 13, 10, tw, th);   // v679: Camel face: head front + part of both sides (with eyes)
            case WOLF -> {                                   // v664: vanilla wolf face: 6x6 head + ears + muzzle
                part(g, t, 1, 2, 8, 8, 4, 4, 6, 6, tw, th);
                part(g, t, 1, 0, 2, 2, 17, 15, 2, 2, tw, th);
                part(g, t, 7, 0, 2, 2, 17, 15, 2, 2, tw, th);
                part(g, t, 3, 6, 4, 4, 4, 14, 3, 3, tw, th);
            }
        }
        pose.popPose();
        if (f.badge() != null) {
            float bs = size * 0.5F;
            ItemStack badge = f == FACE_HUMAN.get("ashigaru") ? mod("ashigaru_musket") : ItemStack.EMPTY;     // v900: the Musketeer carries Musket Mod's gun (formerly a crossbow)
            item(g, badge.isEmpty() ? new ItemStack(f.badge()) : badge, x + size - bs, y + size - bs, bs, 100.0F);
        }
    }

    private static Face face(String unitId) {
        String civ = com.aoe2mod.tech.ClientTech.civ;
        Map<String, Face> own = "nether".equals(civ) ? FACE_NETHER : "nomad".equals(civ) ? FACE_NOMAD : "horde".equals(civ) ? FACE_HORDE : FACE_HUMAN;
        Face f = own.get(unitId);
        if (f != null) return f;
        // v798: a unit of another civ (mixed armies in a test map / spectating) still gets its own face, not the missing-texture square
        for (Map<String, Face> m : java.util.List.of(FACE_HUMAN, FACE_NOMAD, FACE_HORDE, FACE_NETHER)) if (m != own && !unitId.equals("villager") && m.containsKey(unitId)) return m.get(unitId);
        return null;
    }

    // v594: unit icon = portrait rendered by the renderer (textures/gui/portrait/<id>.png, 64x64, green selection cell removed).
    private static final java.util.Set<String> PORTRAITS = java.util.Set.of("ashigaru", "axeman", "battering_ram", "bombard_cannon",
            "cave_spider", "corpse_wagon", "creeper", "pillager", "field_medic", "husk", "zombie", "iron_golem", "knight", "mounted_catapult",
            "mounted_crossbowman", "raider", "skeleton_archer", "slime", "slime_small", "spider", "evoker", "swordman", "villager",
            "witch", "zombie_brute");
    private static final boolean USE_PORTRAITS = false;
    private static final Map<String, ResourceLocation> PORTRAIT_TEX = new HashMap<>();

    /** Portrait name for (civ, unit); null if no image yet (Nomad/Horde villagers etc. use the old face icon). */
    private static String portraitName(String unitId) {
        if (!USE_PORTRAITS) return null;                                           // v640: every faction uses faces cut from vanilla skins like Nether
        String civ = com.aoe2mod.tech.ClientTech.civ;
        boolean nomad = "nomad".equals(civ), horde = "horde".equals(civ);
        if ("nether".equals(civ)) return null;                                      // v629: Nether doesn't use Human portraits
        if (unitId.equals("villager")) return nomad || horde ? null : "villager";
        String n = switch (unitId) {
            case "militia", "man_at_arms", "long_swordsman" -> nomad ? "axeman" : "swordman";
            case "cavalier", "paladin" -> "knight";
            case "monk" -> nomad ? "evoker" : "field_medic";
            case "capped_ram" -> "battering_ram";
            case "onager" -> "mounted_catapult";
            case "rocket_soldier" -> "ashigaru";
            default -> unitId;
        };
        return PORTRAITS.contains(n) ? n : null;
    }

    /** v623: faction icon: Illager = Vindicator face, Nether = Piglin Brute face (really drawn with the vanilla model); other factions draw PNGs as before. */
    public static void drawCivIcon(GuiGraphics g, com.aoe2mod.civ.Civ civ, int x, int y, int size) {
        if (civ != null && "nomad".equals(civ.id)) { drawFace(g, vanilla("illager/vindicator", Kind.VILLAGER, 64, 64, null), x, y, size); return; }       // v629: Vindicator face
        if (civ != null && "nether".equals(civ.id)) { drawFace(g, vanilla("piglin/piglin_brute", Kind.PIGLIN, 64, 64, null), x, y, size); return; }   // Piglin Brute face
        g.blit(new ResourceLocation(com.aoe2mod.Aoe2Mod.MODID, "textures/gui/civ/" + (civ == null ? "human" : civ.id) + ".png"), x, y, size, size, 0, 0, 32, 32, 32, 32);
    }

    /** v801: units drawn with a 3D model of their own (Chainhook Brute, Stray Goat, Wizard, Gilded Tusker, Cannon): icon = the real face of that model (tools/render_bbicon.py), for every civ view. */
    public static final java.util.Set<String> HEAD3D = java.util.Set.of("war_bear", "zombie_brute", "stray_goat", "wizard", "gilded_tusker", "bombard_cannon", "bonecrack_crawler", "flittermass_swarm", "boomhand_gunner", "marauder", "mounted_catapult");
    private static final Map<String, ResourceLocation> HEAD3D_TEX = new HashMap<>();

    public static boolean drawUnit(GuiGraphics g, String unitId, int x, int y, int size) {
        if (HEAD3D.contains(unitId)) {
            ResourceLocation t = HEAD3D_TEX.computeIfAbsent(unitId, a -> new ResourceLocation(com.aoe2mod.Aoe2Mod.MODID, "textures/gui/head3d/" + a + ".png"));
            com.mojang.blaze3d.systems.RenderSystem.enableBlend();
            g.blit(t, x, y, size, size, 0.0F, 0.0F, 64, 64, 64, 64);
            return true;
        }
        String pn = portraitName(unitId);
        if (pn != null) {
            ResourceLocation t = PORTRAIT_TEX.computeIfAbsent(pn, a -> new ResourceLocation(com.aoe2mod.Aoe2Mod.MODID, "textures/gui/portrait/" + a + ".png"));
            com.mojang.blaze3d.systems.RenderSystem.enableBlend();
            g.blit(t, x, y, size, size, 0.0F, 0.0F, 64, 64, 64, 64);
            return true;
        }
        Face f = face(unitId);
        if (f != null) { drawFace(g, f, x, y, size); return true; }
        Item si = SIEGE_ITEM.get(unitId);
        if (si != null) { item(g, new ItemStack(si), x, y, size, 0.0F); return true; }
        return drawUnitOld(g, unitId, x, y, size);
    }

    private static boolean drawUnitOld(GuiGraphics g, String unitId, int x, int y, int size) {
        boolean nomadCiv = "nomad".equals(com.aoe2mod.tech.ClientTech.civ);
        boolean hordeCiv = "horde".equals(com.aoe2mod.tech.ClientTech.civ);
        if (drawHeadPng(g, (nomadCiv ? NOMAD_HEAD : hordeCiv ? HORDE_HEAD : HUMAN_HEAD).get(unitId), x, y, size)) return true;
        if (!hordeCiv && HORDE_HEAD.containsKey(unitId) && !unitId.equals("villager") && drawHeadPng(g, HORDE_HEAD.get(unitId), x, y, size)) return true;
        if ("nomad".equals(com.aoe2mod.tech.ClientTech.civ) || "nether".equals(com.aoe2mod.tech.ClientTech.civ)) {
            Badge b = ("nether".equals(com.aoe2mod.tech.ClientTech.civ) ? NETHER_UNIT : NOMAD_UNIT).get(unitId);
            if (b != null) {
                Head hd = HEADS.get(b.base());
                if (hd == null || !drawHead(g, hd, x, y, size)) item(g, new ItemStack(b.base()), x, y, size, 0.0F);
                float bs = size * 0.55F;
                item(g, new ItemStack(b.badge()), x + size - bs, y + size - bs, bs, 100.0F);     // badge raised on top
                return true;
            }
        }
        ItemStack st = unitId.equals("ashigaru") ? mod("ashigaru_musket") : unitId.equals("rocket_soldier") ? mod("rocket_soldier_cannon") : ItemStack.EMPTY;
        if (st.isEmpty()) { Item it = HUMAN_UNIT.get(unitId); if (it != null) st = new ItemStack(it); }
        if (st.isEmpty()) return false;
        item(g, st, x, y, size, 0.0F);
        return true;
    }

    /** Nomad: Guard Tower / Keep are Outpost 2 / Outpost 3 (same tower unlock tech, icon by civ). */
    public static Item tech(String techId) {
        if ("nomad".equals(com.aoe2mod.tech.ClientTech.civ)) {
            if (techId.equals("guard_tower")) return TECH.get("outpost_2");
            if (techId.equals("keep")) return TECH.get("outpost_3");
        }
        return TECH.get(techId);
    }
    public static Item weapon(String id) { return WEAPON.get(id); }

    /** Population icon (HUD): bread. */
    public static void drawPop(GuiGraphics g, int x, int y, int size) {
        var pose = g.pose();
        pose.pushPose();
        pose.translate(x, y, 0);
        pose.scale(size / 16.0F, size / 16.0F, 1.0F);
        g.renderItem(new ItemStack(Items.BREAD), 0, 0);
        pose.popPose();
    }

    /** Draw a vanilla item scaled to size x size; false if the id has no mapping. */
    public static boolean drawTech(GuiGraphics g, String techId, int x, int y, int size) {
        Item it = tech(techId);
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
