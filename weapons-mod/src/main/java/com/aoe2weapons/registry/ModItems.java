package com.aoe2weapons.registry;

import com.aoe2weapons.WeaponsMod;
import com.aoe2weapons.item.*;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** TỰ SINH bởi tools/sync_weapons_mod.py từ ModItems của mod chính. Đừng sửa tay: sửa ở mod chính rồi chạy lại script. */
public class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, WeaponsMod.MODID);
    /** Giáp và khiên nhuộm được (màu item phía client, rửa trong cauldron). */
    public static final List<RegistryObject<Item>> DYEABLE_ARMOR = new ArrayList<>();
    private static final Supplier<Ingredient> WOOD = () -> Ingredient.of(ItemTags.PLANKS);
    private static final Supplier<Ingredient> IRON = () -> Ingredient.of(Items.IRON_INGOT);

    public static final RegistryObject<Item> RAIDER_SPEAR = ITEMS.register("raider_spear",
            () -> new SwordItem(net.minecraft.world.item.Tiers.STONE, 3, -2.4F, new Item.Properties()));
    public static final RegistryObject<Item> NORDIC_JAVELIN = ITEMS.register("nordic_javelin",
            () -> new JavelinItem(new Item.Properties().stacksTo(16), 3.0D, 1.6F, 16));
    public static final RegistryObject<Item> MILITIA_MACE = ITEMS.register("militia_mace",
            () -> new SwordItem(ModTiers.MILITIA, 3, -2.4F, new Item.Properties()));
    static { registerShield("militia_shield", ModArmorMaterials.MILITIA, 240, WOOD); }
    static { registerArmorSet("militia", ModArmorMaterials.MILITIA); }
    public static final RegistryObject<Item> MAN_AT_ARMS_SWORD = ITEMS.register("man_at_arms_sword",
            () -> new SwordItem(ModTiers.MAN_AT_ARMS, 3, -2.4F, new Item.Properties()));
    static { registerShield("man_at_arms_shield", ModArmorMaterials.MAN_AT_ARMS, 300, IRON); }
    static { registerArmorSet("man_at_arms", ModArmorMaterials.MAN_AT_ARMS); }
    public static final RegistryObject<Item> SPEARMAN_SPEAR = ITEMS.register("spearman_spear",
            () -> new SpearItem(ModTiers.SPEARMAN, 3.0F, -2.8F, 1.0D, new Item.Properties()));
    static { registerArmorSet("spearman", ModArmorMaterials.SPEARMAN); }
    public static final RegistryObject<Item> LONG_SWORDSMAN_SWORD = ITEMS.register("long_swordsman_sword",
            () -> new SwordItem(ModTiers.LONG_SWORDSMAN, 3, -2.4F, new Item.Properties()));
    static { registerShield("long_swordsman_shield", ModArmorMaterials.LONG_SWORDSMAN, 380, IRON); }
    static { registerArmorSet("long_swordsman", ModArmorMaterials.LONG_SWORDSMAN); }
    public static final RegistryObject<Item> PIKEMAN_PIKE = ITEMS.register("pikeman_pike",
            () -> new SpearItem(ModTiers.PIKEMAN, 3.0F, -3.0F, 2.0D, new Item.Properties()));
    static { registerArmorSet("pikeman", ModArmorMaterials.PIKEMAN); }
    public static final RegistryObject<Item> TWO_HANDED_SWORDSMAN_SWORD = ITEMS.register("two_handed_swordsman_sword",
            () -> new SwordItem(ModTiers.TWO_HANDED_SWORDSMAN, 3, -2.8F, new Item.Properties()));
    static { registerArmorSet("two_handed_swordsman", ModArmorMaterials.TWO_HANDED_SWORDSMAN); }
    public static final RegistryObject<Item> CHAMPION_SWORD = ITEMS.register("champion_sword",
            () -> new SwordItem(ModTiers.CHAMPION, 3, -2.7F, new Item.Properties()));
    static { registerArmorSet("champion", ModArmorMaterials.CHAMPION); }
    public static final RegistryObject<Item> HIGHLANDER_SWORD = ITEMS.register("highlander_sword",
            () -> new SwordItem(ModTiers.HIGHLANDER, 3, -2.7F, new Item.Properties()));
    static { registerShield("highlander_shield", ModArmorMaterials.HIGHLANDER, 400, WOOD); }
    static { registerArmorSet("highlander", ModArmorMaterials.HIGHLANDER); }
    public static final RegistryObject<Item> HALBERDIER_HALBERD = ITEMS.register("halberdier_halberd",
            () -> new SpearItem(ModTiers.HALBERDIER, 3.0F, -3.1F, 2.2D, new Item.Properties()));
    static { registerArmorSet("halberdier", ModArmorMaterials.HALBERDIER); }
    public static final RegistryObject<Item> FIRE_LANCER_SPEAR = ITEMS.register("fire_lancer_spear",
            () -> new SpearItem(ModTiers.FIRE_LANCER, 3.0F, -3.0F, 2.0D, new Item.Properties()));
    static { registerArmorSet("fire_lancer", ModArmorMaterials.FIRE_LANCER); }
    public static final RegistryObject<Item> ELITE_FIRE_LANCER_SPEAR = ITEMS.register("elite_fire_lancer_spear",
            () -> new SpearItem(ModTiers.ELITE_FIRE_LANCER, 3.0F, -3.0F, 2.1D, new Item.Properties()));
    static { registerArmorSet("elite_fire_lancer", ModArmorMaterials.ELITE_FIRE_LANCER); }
    public static final RegistryObject<Item> HUSK_BLADE = ITEMS.register("husk_blade",
            () -> new SwordItem(ModTiers.HUSK_BLADE, 3, -2.4F, new Item.Properties()));
    public static final RegistryObject<Item> BRUTE_CLUB = ITEMS.register("brute_club",
            () -> new SwordItem(ModTiers.BRUTE_CLUB, 3, -2.8F, new Item.Properties()));
    public static final RegistryObject<Item> SKELETON_BOW = ITEMS.register("skeleton_bow",
            () -> new ArcherBowItem(new Item.Properties().durability(480), 1.0D));
    public static final RegistryObject<Item> ARCHER_BOW = ITEMS.register("archer_bow",
            () -> new ArcherBowItem(new Item.Properties().durability(480), 1.25D));
    static { registerArmorSet("archer", ModArmorMaterials.ARCHER); }
    public static final RegistryObject<Item> PILLAGER_CROSSBOW = ITEMS.register("pillager_crossbow",
            () -> new UnitCrossbowItem(new Item.Properties().durability(520), 1.2D, 0));
    static { registerArmorSet("pillager", ModArmorMaterials.PILLAGER); }
    public static final RegistryObject<Item> SKIRMISHER_JAVELIN = ITEMS.register("skirmisher_javelin",
            () -> new JavelinItem(new Item.Properties().stacksTo(16), 2.2D, 2.2F, 12));
    static { registerShield("skirmisher_shield", ModArmorMaterials.SKIRMISHER, 220, WOOD); }
    static { registerArmorSet("skirmisher", ModArmorMaterials.SKIRMISHER); }
    public static final RegistryObject<Item> ELITE_SKIRMISHER_JAVELIN = ITEMS.register("elite_skirmisher_javelin",
            () -> new JavelinItem(new Item.Properties().stacksTo(16), 2.8D, 2.5F, 10));
    static { registerShield("elite_skirmisher_shield", ModArmorMaterials.ELITE_SKIRMISHER, 300, IRON); }
    static { registerArmorSet("elite_skirmisher", ModArmorMaterials.ELITE_SKIRMISHER); }
    public static final RegistryObject<Item> CAVALRY_ARCHER_BOW = ITEMS.register("cavalry_archer_bow",
            () -> new ArcherBowItem(new Item.Properties().durability(420), 1.15D));
    static { registerArmorSet("cavalry_archer", ModArmorMaterials.CAVALRY_ARCHER); }
    public static final RegistryObject<Item> MOUNTED_CROSSBOWMAN_CROSSBOW = ITEMS.register("mounted_crossbowman_crossbow",
            () -> new UnitCrossbowItem(new Item.Properties().durability(480), 1.5D, 24));
    static { registerArmorSet("mounted_crossbowman", ModArmorMaterials.MOUNTED_CROSSBOWMAN); }
    public static final RegistryObject<Item> HEAVY_MOUNTED_CROSSBOWMAN_CROSSBOW = ITEMS.register("heavy_mounted_crossbowman_crossbow",
            () -> new UnitCrossbowItem(new Item.Properties().durability(680), 1.5D, 24));
    public static final RegistryObject<Item> ARBALESTER_CROSSBOW = ITEMS.register("arbalester_crossbow",
            () -> new UnitCrossbowItem(new Item.Properties().durability(680), 1.45D, 0));
    static { registerArmorSet("arbalester", ModArmorMaterials.ARBALESTER); }
    public static final RegistryObject<Item> HEAVY_CAVALRY_ARCHER_BOW = ITEMS.register("heavy_cavalry_archer_bow",
            () -> new ArcherBowItem(new Item.Properties().durability(560), 1.35D));
    static { registerArmorSet("heavy_cavalry_archer", ModArmorMaterials.HEAVY_CAVALRY_ARCHER); }
    public static final RegistryObject<Item> ROCKET_SOLDIER_CANNON = ITEMS.register("rocket_soldier_cannon",
            () -> new HandCannonItem(new Item.Properties().durability(420), 9.0D, 50));
    static { registerArmorSet("rocket_soldier", ModArmorMaterials.ROCKET_SOLDIER); }
    public static final RegistryObject<Item> ASHIGARU_MUSKET = ITEMS.register("ashigaru_musket",
            () -> new HandCannonItem(new Item.Properties().durability(420), 7.2D, 40));
    static { registerArmorSet("ashigaru", ModArmorMaterials.ASHIGARU); }
    public static final RegistryObject<Item> HUO_HU_GUN = ITEMS.register("huo_hu_gun",
            () -> new HandCannonItem(new Item.Properties().durability(420), 6.0D, 80));
    static { registerArmorSet("huo_hu_gunner", ModArmorMaterials.HUO_HU_GUNNER); }
    public static final RegistryObject<Item> SCOUT_CAVALRY_LANCE = ITEMS.register("scout_cavalry_lance",
            () -> new SpearItem(ModTiers.SCOUT_CAVALRY, 3.0F, -2.6F, 1.5D, new Item.Properties()));
    static { registerArmorSet("scout_cavalry", ModArmorMaterials.SCOUT_CAVALRY); }
    public static final RegistryObject<Item> KNIGHT_LANCE = ITEMS.register("knight_lance",
            () -> new SpearItem(ModTiers.KNIGHT, 3.0F, -2.9F, 1.6D, new Item.Properties()));
    public static final RegistryObject<Item> KNIGHT_SWORD = ITEMS.register("knight_sword",
            () -> new SwordItem(ModTiers.KNIGHT, 3, -2.4F, new Item.Properties()));
    static { registerShield("knight_shield", ModArmorMaterials.KNIGHT, 400, IRON); }
    static { registerArmorSet("knight", ModArmorMaterials.KNIGHT); }
    static { registerArmorSet("zombie_brute", ModArmorMaterials.ZOMBIE_BRUTE); }
    public static final RegistryObject<Item> CAMEL_RIDER_SCIMITAR = ITEMS.register("camel_rider_scimitar",
            () -> new SwordItem(ModTiers.CAMEL_RIDER, 3, -2.4F, new Item.Properties()));
    static { registerShield("camel_rider_shield", ModArmorMaterials.CAMEL_RIDER, 260, WOOD); }
    static { registerArmorSet("camel_rider", ModArmorMaterials.CAMEL_RIDER); }
    public static final RegistryObject<Item> STEPPE_LANCER_LANCE = ITEMS.register("steppe_lancer_lance",
            () -> new SpearItem(ModTiers.STEPPE_LANCER, 3.0F, -2.5F, 2.6D, new Item.Properties()));
    static { registerArmorSet("steppe_lancer", ModArmorMaterials.STEPPE_LANCER); }
    public static final RegistryObject<Item> PALADIN_LANCE = ITEMS.register("paladin_lance",
            () -> new SpearItem(ModTiers.PALADIN, 3.0F, -2.9F, 1.8D, new Item.Properties()));
    public static final RegistryObject<Item> PALADIN_SWORD = ITEMS.register("paladin_sword",
            () -> new SwordItem(ModTiers.PALADIN, 3, -2.4F, new Item.Properties()));
    static { registerShield("paladin_shield", ModArmorMaterials.PALADIN, 560, IRON); }
    static { registerArmorSet("paladin", ModArmorMaterials.PALADIN); }
    public static final RegistryObject<Item> HUSSAR_SWORD = ITEMS.register("hussar_sword",
            () -> new SwordItem(ModTiers.HUSSAR, 3, -2.3F, new Item.Properties()));
    static { registerShield("hussar_shield", ModArmorMaterials.HUSSAR, 220, WOOD); }
    static { registerArmorSet("hussar", ModArmorMaterials.HUSSAR); }
    public static final RegistryObject<Item> HEAVY_CAMEL_RIDER_SCIMITAR = ITEMS.register("heavy_camel_rider_scimitar",
            () -> new SwordItem(ModTiers.HEAVY_CAMEL_RIDER, 3, -2.4F, new Item.Properties()));
    static { registerShield("heavy_camel_rider_shield", ModArmorMaterials.HEAVY_CAMEL_RIDER, 340, IRON); }
    static { registerArmorSet("heavy_camel_rider", ModArmorMaterials.HEAVY_CAMEL_RIDER); }
    public static final RegistryObject<Item> ELITE_STEPPE_LANCER_LANCE = ITEMS.register("elite_steppe_lancer_lance",
            () -> new SpearItem(ModTiers.ELITE_STEPPE_LANCER, 3.0F, -2.4F, 2.8D, new Item.Properties()));
    static { registerArmorSet("elite_steppe_lancer", ModArmorMaterials.ELITE_STEPPE_LANCER); }
    public static final RegistryObject<Item> LONGBOWMAN_BOW = ITEMS.register("longbowman_bow",
            () -> new ArcherBowItem(new Item.Properties().durability(560), 1.5D));
    static { registerArmorSet("longbowman", ModArmorMaterials.LONGBOWMAN); }
    public static final RegistryObject<Item> ELITE_LONGBOWMAN_BOW = ITEMS.register("elite_longbowman_bow",
            () -> new ArcherBowItem(new Item.Properties().durability(720), 1.7D));
    static { registerArmorSet("elite_longbowman", ModArmorMaterials.ELITE_LONGBOWMAN); }
    public static final RegistryObject<Item> THROWING_AXEMAN_AXE = ITEMS.register("throwing_axeman_axe",
            () -> new JavelinItem(new Item.Properties().stacksTo(16), 3.0D, 1.5F, 16));
    static { registerArmorSet("throwing_axeman", ModArmorMaterials.THROWING_AXEMAN); }
    public static final RegistryObject<Item> ELITE_THROWING_AXEMAN_AXE = ITEMS.register("elite_throwing_axeman_axe",
            () -> new JavelinItem(new Item.Properties().stacksTo(16), 3.8D, 1.7F, 14));
    static { registerArmorSet("elite_throwing_axeman", ModArmorMaterials.ELITE_THROWING_AXEMAN); }
    public static final RegistryObject<Item> CATAPHRACT_SWORD = ITEMS.register("cataphract_sword",
            () -> new SwordItem(ModTiers.CATAPHRACT, 3, -2.4F, new Item.Properties()));
    static { registerShield("cataphract_shield", ModArmorMaterials.CATAPHRACT, 420, IRON); }
    static { registerArmorSet("cataphract", ModArmorMaterials.CATAPHRACT); }
    public static final RegistryObject<Item> ELITE_CATAPHRACT_SWORD = ITEMS.register("elite_cataphract_sword",
            () -> new SwordItem(ModTiers.ELITE_CATAPHRACT, 3, -2.4F, new Item.Properties()));
    static { registerShield("elite_cataphract_shield", ModArmorMaterials.ELITE_CATAPHRACT, 560, IRON); }
    static { registerArmorSet("elite_cataphract", ModArmorMaterials.ELITE_CATAPHRACT); }
    public static final RegistryObject<Item> HUSKARL_SWORD = ITEMS.register("huskarl_sword",
            () -> new SwordItem(ModTiers.HUSKARL, 3, -2.5F, new Item.Properties()));
    static { registerShield("huskarl_shield", ModArmorMaterials.HUSKARL, 420, IRON); }
    static { registerArmorSet("huskarl", ModArmorMaterials.HUSKARL); }
    public static final RegistryObject<Item> ELITE_HUSKARL_SWORD = ITEMS.register("elite_huskarl_sword",
            () -> new SwordItem(ModTiers.ELITE_HUSKARL, 3, -2.5F, new Item.Properties()));
    static { registerShield("elite_huskarl_shield", ModArmorMaterials.ELITE_HUSKARL, 560, IRON); }
    static { registerArmorSet("elite_huskarl", ModArmorMaterials.ELITE_HUSKARL); }
    public static final RegistryObject<Item> NINJA_SWORD = ITEMS.register("ninja_sword",
            () -> new SwordItem(ModTiers.NINJA, 3, -2.0F, new Item.Properties()));
    public static final RegistryObject<Item> NINJA_SHURIKEN = ITEMS.register("ninja_shuriken", () -> new Item(new Item.Properties()));
    static { registerArmorSet("ninja", ModArmorMaterials.NINJA); }
    public static final RegistryObject<Item> ELITE_NINJA_SWORD = ITEMS.register("elite_ninja_sword",
            () -> new SwordItem(ModTiers.ELITE_NINJA, 3, -2.0F, new Item.Properties()));
    public static final RegistryObject<Item> ELITE_NINJA_SHURIKEN = ITEMS.register("elite_ninja_shuriken", () -> new Item(new Item.Properties()));
    static { registerArmorSet("elite_ninja", ModArmorMaterials.ELITE_NINJA); }
    public static final RegistryObject<Item> SAMURAI_KATANA = ITEMS.register("samurai_katana",
            () -> new SwordItem(ModTiers.SAMURAI, 3, -2.2F, new Item.Properties()));
    static { registerArmorSet("samurai", ModArmorMaterials.SAMURAI); }
    public static final RegistryObject<Item> ELITE_SAMURAI_KATANA = ITEMS.register("elite_samurai_katana",
            () -> new SwordItem(ModTiers.ELITE_SAMURAI, 3, -2.2F, new Item.Properties()));
    static { registerArmorSet("elite_samurai", ModArmorMaterials.ELITE_SAMURAI); }
    public static final RegistryObject<Item> WAR_ENGINEER_MALLET = ITEMS.register("war_engineer_mallet",
            () -> new SwordItem(ModTiers.WAR_ENGINEER, 1, -2.6F, new Item.Properties()));
    static { registerArmorSet("war_engineer", ModArmorMaterials.WAR_ENGINEER); }
    public static final RegistryObject<Item> VARANGIAN_GUARD_AXE = ITEMS.register("varangian_guard_axe",
            () -> new SwordItem(ModTiers.VARANGIAN_GUARD, 3, -2.6F, new Item.Properties()));
    static { registerArmorSet("varangian_guard", ModArmorMaterials.VARANGIAN_GUARD); }
    public static final RegistryObject<Item> ELITE_VARANGIAN_GUARD_AXE = ITEMS.register("elite_varangian_guard_axe",
            () -> new SwordItem(ModTiers.ELITE_VARANGIAN_GUARD, 3, -2.6F, new Item.Properties()));
    static { registerArmorSet("elite_varangian_guard", ModArmorMaterials.ELITE_VARANGIAN_GUARD); }
    public static final RegistryObject<Item> RAIDER_AXE = ITEMS.register("raider_axe",
            () -> new SwordItem(ModTiers.RAIDER, 3, -2.5F, new Item.Properties()));
    static { registerShield("raider_shield", ModArmorMaterials.RAIDER, 260, WOOD); }
    static { registerArmorSet("raider", ModArmorMaterials.RAIDER); }
    public static final RegistryObject<Item> AXE_RAIDER_AXE = ITEMS.register("axe_raider_axe",
            () -> new SwordItem(ModTiers.AXE_RAIDER, 3, -2.5F, new Item.Properties()));
    static { registerShield("axe_raider_shield", ModArmorMaterials.AXE_RAIDER, 300, WOOD); }
    static { registerArmorSet("axe_raider", ModArmorMaterials.AXE_RAIDER); }
    public static final RegistryObject<Item> BEARDED_AXEMAN_AXE = ITEMS.register("bearded_axeman_axe",
            () -> new SwordItem(ModTiers.BEARDED_AXEMAN, 3, -2.5F, new Item.Properties()));
    static { registerShield("bearded_axeman_shield", ModArmorMaterials.BEARDED_AXEMAN, 340, IRON); }
    static { registerArmorSet("bearded_axeman", ModArmorMaterials.BEARDED_AXEMAN); }
    public static final RegistryObject<Item> GREAT_AXEMAN_AXE = ITEMS.register("great_axeman_axe",
            () -> new SwordItem(ModTiers.GREAT_AXEMAN, 3, -2.5F, new Item.Properties()));
    static { registerShield("great_axeman_shield", ModArmorMaterials.GREAT_AXEMAN, 380, IRON); }
    static { registerArmorSet("great_axeman", ModArmorMaterials.GREAT_AXEMAN); }
    public static final RegistryObject<Item> HIRDMAN_AXE = ITEMS.register("hirdman_axe",
            () -> new SwordItem(ModTiers.HIRDMAN, 3, -2.5F, new Item.Properties()));
    static { registerShield("hirdman_shield", ModArmorMaterials.HIRDMAN, 420, IRON); }
    static { registerArmorSet("hirdman", ModArmorMaterials.HIRDMAN); }
    public static final RegistryObject<Item> WATCHMAN_BILL = ITEMS.register("watchman_bill",
            () -> new SpearItem(ModTiers.WATCHMAN, 3.0F, -3.0F, 2.0D, new Item.Properties()));
    static { registerShield("watchman_shield", ModArmorMaterials.WATCHMAN, 280, WOOD); }
    static { registerArmorSet("watchman", ModArmorMaterials.WATCHMAN); }
    public static final RegistryObject<Item> ELITE_WATCHMAN_BILL = ITEMS.register("elite_watchman_bill",
            () -> new SpearItem(ModTiers.ELITE_WATCHMAN, 3.0F, -3.0F, 2.1D, new Item.Properties()));
    static { registerShield("elite_watchman_shield", ModArmorMaterials.ELITE_WATCHMAN, 400, IRON); }
    static { registerArmorSet("elite_watchman", ModArmorMaterials.ELITE_WATCHMAN); }
    public static final RegistryObject<Item> NORSE_BOWMAN_BOW = ITEMS.register("norse_bowman_bow",
            () -> new ArcherBowItem(new Item.Properties().durability(480), 1.25D));
    static { registerShield("norse_bowman_shield", ModArmorMaterials.NORSE_BOWMAN, 260, WOOD); }
    static { registerArmorSet("norse_bowman", ModArmorMaterials.NORSE_BOWMAN); }
    public static final RegistryObject<Item> HIRD_BOWMAN_BOW = ITEMS.register("hird_bowman_bow",
            () -> new ArcherBowItem(new Item.Properties().durability(600), 1.40D));
    static { registerShield("hird_bowman_shield", ModArmorMaterials.HIRD_BOWMAN, 300, WOOD); }
    static { registerArmorSet("hird_bowman", ModArmorMaterials.HIRD_BOWMAN); }
    public static final RegistryObject<Item> MARKSMAN_OF_THE_HIRD_BOW = ITEMS.register("marksman_of_the_hird_bow",
            () -> new ArcherBowItem(new Item.Properties().durability(720), 1.55D));
    static { registerShield("marksman_of_the_hird_shield", ModArmorMaterials.MARKSMAN_OF_THE_HIRD, 420, IRON); }
    static { registerArmorSet("marksman_of_the_hird", ModArmorMaterials.MARKSMAN_OF_THE_HIRD); }
    public static final RegistryObject<Item> BERSERK_AXE = ITEMS.register("berserk_axe",
            () -> new SwordItem(ModTiers.BERSERK, 3, -2.5F, new Item.Properties()));
    static { registerShield("berserk_shield", ModArmorMaterials.BERSERK, 300, WOOD); }
    static { registerArmorSet("berserk", ModArmorMaterials.BERSERK); }
    public static final RegistryObject<Item> ELITE_BERSERK_AXE = ITEMS.register("elite_berserk_axe",
            () -> new SwordItem(ModTiers.ELITE_BERSERK, 3, -2.5F, new Item.Properties()));
    static { registerShield("elite_berserk_shield", ModArmorMaterials.ELITE_BERSERK, 400, WOOD); }
    static { registerArmorSet("elite_berserk", ModArmorMaterials.ELITE_BERSERK); }
    public static final RegistryObject<Item> WOAD_RAIDER_AXE = ITEMS.register("woad_raider_axe",
            () -> new SwordItem(ModTiers.WOAD_RAIDER, 3, -2.6F, new Item.Properties()));
    static { registerShield("woad_raider_shield", ModArmorMaterials.WOAD_RAIDER, 300, WOOD); }
    static { registerArmorSet("woad_raider", ModArmorMaterials.WOAD_RAIDER); }
    public static final RegistryObject<Item> ELITE_WOAD_RAIDER_AXE = ITEMS.register("elite_woad_raider_axe",
            () -> new SwordItem(ModTiers.ELITE_WOAD_RAIDER, 3, -2.6F, new Item.Properties()));
    static { registerShield("elite_woad_raider_shield", ModArmorMaterials.ELITE_WOAD_RAIDER, 440, IRON); }
    static { registerArmorSet("elite_woad_raider", ModArmorMaterials.ELITE_WOAD_RAIDER); }
    public static final RegistryObject<Item> CHU_KO_NU_CROSSBOW = ITEMS.register("chu_ko_nu_crossbow",
            () -> new UnitCrossbowItem(new Item.Properties().durability(560), 1.4D, 0));
    static { registerArmorSet("chu_ko_nu", ModArmorMaterials.CHU_KO_NU); }
    public static final RegistryObject<Item> ELITE_CHU_KO_NU_CROSSBOW = ITEMS.register("elite_chu_ko_nu_crossbow",
            () -> new UnitCrossbowItem(new Item.Properties().durability(720), 1.6D, 0));
    static { registerArmorSet("elite_chu_ko_nu", ModArmorMaterials.ELITE_CHU_KO_NU); }
    public static final RegistryObject<Item> MANGUDAI_BOW = ITEMS.register("mangudai_bow",
            () -> new ArcherBowItem(new Item.Properties().durability(500), 1.4D));
    static { registerArmorSet("mangudai", ModArmorMaterials.MANGUDAI); }
    public static final RegistryObject<Item> ELITE_MANGUDAI_BOW = ITEMS.register("elite_mangudai_bow",
            () -> new ArcherBowItem(new Item.Properties().durability(680), 1.6D));
    static { registerArmorSet("elite_mangudai", ModArmorMaterials.ELITE_MANGUDAI); }
    public static final RegistryObject<Item> LIGHT_CAVALRY_SWORD = ITEMS.register("light_cavalry_sword",
            () -> new SwordItem(ModTiers.LIGHT_CAVALRY, 3, -2.3F, new Item.Properties()));
    static { registerShield("light_cavalry_shield", ModArmorMaterials.LIGHT_CAVALRY, 200, WOOD); }
    static { registerArmorSet("light_cavalry", ModArmorMaterials.LIGHT_CAVALRY); }
    public static final RegistryObject<Item> CAVALIER_SWORD = ITEMS.register("cavalier_sword",
            () -> new SwordItem(ModTiers.CAVALIER, 3, -2.4F, new Item.Properties()));
    static { registerShield("cavalier_shield", ModArmorMaterials.CAVALIER, 420, IRON); }
    static { registerArmorSet("cavalier", ModArmorMaterials.CAVALIER); }
    static { registerArmorSet("smoke_bomber", ModArmorMaterials.SMOKE_BOMBER); }
    static { registerArmorSet("carnyx_player", ModArmorMaterials.CARNYX_PLAYER); }
    static { registerArmorSet("oriflamme_bearer", ModArmorMaterials.ORIFLAMME_BEARER); }
    static { registerArmorSet("taiko_drummer", ModArmorMaterials.TAIKO_DRUMMER); }
    public static final RegistryObject<Item> SCARA_LANCE = ITEMS.register("scara_lance",
            () -> new SpearItem(ModTiers.PALADIN, 3.5F, -2.7F, 2.4D, new Item.Properties()));
    static { registerShield("scara_shield", ModArmorMaterials.SCARA, 480, IRON); }
    static { registerArmorSet("scara", ModArmorMaterials.SCARA); }
    public static final RegistryObject<Item> ROYAL_SAIONES_LANCE = ITEMS.register("royal_saiones_lance",
            () -> new SpearItem(ModTiers.STEPPE_LANCER, 3.5F, -2.5F, 2.6D, new Item.Properties()));
    static { registerShield("royal_saiones_shield", ModArmorMaterials.ROYAL_SAIONES, 300,
                () -> net.minecraft.world.item.crafting.Ingredient.of(net.minecraft.world.item.Items.LEATHER)); }
    static { registerArmorSet("royal_saiones", ModArmorMaterials.ROYAL_SAIONES); }

    private static void registerArmorSet(String prefix, ModArmorMaterials material) {
        for (ArmorItem.Type type : ArmorItem.Type.values()) {
            RegistryObject<Item> obj = ITEMS.register(prefix + "_" + type.getName(),
                    () -> new TintedArmorItem(material, type, material.getDefaultColor(), new Item.Properties()));
            DYEABLE_ARMOR.add(obj);
        }
    }

    private static void registerShield(String name, ModArmorMaterials material, int durability, Supplier<Ingredient> repair) {
        DYEABLE_ARMOR.add(ITEMS.register(name, () -> new TintedShieldItem(
                new Item.Properties().durability(durability), material.getDefaultColor(), repair)));
    }
}
