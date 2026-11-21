package com.aoe2weapons.registry;

import com.aoe2weapons.WeaponsMod;
import com.aoe2weapons.item.*;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SwordItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** TỰ SINH bởi tools/sync_weapons_mod.py từ ModItems của mod chính. Đừng sửa tay: sửa ở mod chính rồi chạy lại script. */
public class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, WeaponsMod.MODID);

    public static final RegistryObject<Item> MILITIA_MACE = ITEMS.register("militia_mace",
            () -> new SwordItem(ModTiers.MILITIA, 3, -2.4F, new Item.Properties()));
    public static final RegistryObject<Item> MAN_AT_ARMS_SWORD = ITEMS.register("man_at_arms_sword",
            () -> new SwordItem(ModTiers.MAN_AT_ARMS, 3, -2.4F, new Item.Properties()));
    public static final RegistryObject<Item> SPEARMAN_SPEAR = ITEMS.register("spearman_spear",
            () -> new SpearItem(ModTiers.SPEARMAN, 3.0F, -2.8F, 1.0D, new Item.Properties()));
    public static final RegistryObject<Item> LONG_SWORDSMAN_SWORD = ITEMS.register("long_swordsman_sword",
            () -> new SwordItem(ModTiers.LONG_SWORDSMAN, 3, -2.4F, new Item.Properties()));
    public static final RegistryObject<Item> PIKEMAN_PIKE = ITEMS.register("pikeman_pike",
            () -> new SpearItem(ModTiers.PIKEMAN, 3.0F, -3.0F, 2.0D, new Item.Properties()));
    public static final RegistryObject<Item> TWO_HANDED_SWORDSMAN_SWORD = ITEMS.register("two_handed_swordsman_sword",
            () -> new SwordItem(ModTiers.TWO_HANDED_SWORDSMAN, 3, -2.8F, new Item.Properties()));
    public static final RegistryObject<Item> CHAMPION_SWORD = ITEMS.register("champion_sword",
            () -> new SwordItem(ModTiers.CHAMPION, 3, -2.7F, new Item.Properties()));
    public static final RegistryObject<Item> HIGHLANDER_SWORD = ITEMS.register("highlander_sword",
            () -> new SwordItem(ModTiers.HIGHLANDER, 3, -2.7F, new Item.Properties()));
    public static final RegistryObject<Item> HALBERDIER_HALBERD = ITEMS.register("halberdier_halberd",
            () -> new SpearItem(ModTiers.HALBERDIER, 3.0F, -3.1F, 2.2D, new Item.Properties()));
    public static final RegistryObject<Item> FIRE_LANCER_SPEAR = ITEMS.register("fire_lancer_spear",
            () -> new SpearItem(ModTiers.FIRE_LANCER, 3.0F, -3.0F, 2.0D, new Item.Properties()));
    public static final RegistryObject<Item> ELITE_FIRE_LANCER_SPEAR = ITEMS.register("elite_fire_lancer_spear",
            () -> new SpearItem(ModTiers.ELITE_FIRE_LANCER, 3.0F, -3.0F, 2.1D, new Item.Properties()));
    public static final RegistryObject<Item> ARCHER_BOW = ITEMS.register("archer_bow",
            () -> new ArcherBowItem(new Item.Properties().durability(480), 1.25D));
    public static final RegistryObject<Item> CROSSBOWMAN_CROSSBOW = ITEMS.register("crossbowman_crossbow",
            () -> new UnitCrossbowItem(new Item.Properties().durability(520), 1.2D, 0));
    public static final RegistryObject<Item> SKIRMISHER_JAVELIN = ITEMS.register("skirmisher_javelin",
            () -> new JavelinItem(new Item.Properties().stacksTo(16), 2.2D, 2.2F, 12));
    public static final RegistryObject<Item> ELITE_SKIRMISHER_JAVELIN = ITEMS.register("elite_skirmisher_javelin",
            () -> new JavelinItem(new Item.Properties().stacksTo(16), 2.8D, 2.5F, 10));
    public static final RegistryObject<Item> CAVALRY_ARCHER_BOW = ITEMS.register("cavalry_archer_bow",
            () -> new ArcherBowItem(new Item.Properties().durability(420), 1.15D));
    public static final RegistryObject<Item> MOUNTED_CROSSBOWMAN_CROSSBOW = ITEMS.register("mounted_crossbowman_crossbow",
            () -> new UnitCrossbowItem(new Item.Properties().durability(480), 1.5D, 24));
    public static final RegistryObject<Item> HEAVY_MOUNTED_CROSSBOWMAN_CROSSBOW = ITEMS.register("heavy_mounted_crossbowman_crossbow",
            () -> new UnitCrossbowItem(new Item.Properties().durability(680), 1.5D, 24));
    public static final RegistryObject<Item> ARBALESTER_CROSSBOW = ITEMS.register("arbalester_crossbow",
            () -> new UnitCrossbowItem(new Item.Properties().durability(680), 1.45D, 0));
    public static final RegistryObject<Item> HEAVY_CAVALRY_ARCHER_BOW = ITEMS.register("heavy_cavalry_archer_bow",
            () -> new ArcherBowItem(new Item.Properties().durability(560), 1.35D));
    public static final RegistryObject<Item> HAND_CANNONEER_CANNON = ITEMS.register("hand_cannoneer_cannon",
            () -> new HandCannonItem(new Item.Properties().durability(420), 9.0D, 50));
    public static final RegistryObject<Item> ASHIGARU_MUSKET = ITEMS.register("ashigaru_musket",
            () -> new HandCannonItem(new Item.Properties().durability(420), 7.2D, 40));
    public static final RegistryObject<Item> HUO_HU_GUN = ITEMS.register("huo_hu_gun",
            () -> new HandCannonItem(new Item.Properties().durability(420), 6.0D, 80));
    public static final RegistryObject<Item> SCOUT_CAVALRY_LANCE = ITEMS.register("scout_cavalry_lance",
            () -> new SpearItem(ModTiers.SCOUT_CAVALRY, 3.0F, -2.6F, 1.5D, new Item.Properties()));
    public static final RegistryObject<Item> KNIGHT_LANCE = ITEMS.register("knight_lance",
            () -> new SpearItem(ModTiers.KNIGHT, 3.0F, -2.9F, 1.6D, new Item.Properties()));
    public static final RegistryObject<Item> KNIGHT_SWORD = ITEMS.register("knight_sword",
            () -> new SwordItem(ModTiers.KNIGHT, 3, -2.4F, new Item.Properties()));
    public static final RegistryObject<Item> CAMEL_RIDER_SCIMITAR = ITEMS.register("camel_rider_scimitar",
            () -> new SwordItem(ModTiers.CAMEL_RIDER, 3, -2.4F, new Item.Properties()));
    public static final RegistryObject<Item> STEPPE_LANCER_LANCE = ITEMS.register("steppe_lancer_lance",
            () -> new SpearItem(ModTiers.STEPPE_LANCER, 3.0F, -2.5F, 2.6D, new Item.Properties()));
    public static final RegistryObject<Item> PALADIN_LANCE = ITEMS.register("paladin_lance",
            () -> new SpearItem(ModTiers.PALADIN, 3.0F, -2.9F, 1.8D, new Item.Properties()));
    public static final RegistryObject<Item> PALADIN_SWORD = ITEMS.register("paladin_sword",
            () -> new SwordItem(ModTiers.PALADIN, 3, -2.4F, new Item.Properties()));
    public static final RegistryObject<Item> HUSSAR_SWORD = ITEMS.register("hussar_sword",
            () -> new SwordItem(ModTiers.HUSSAR, 3, -2.3F, new Item.Properties()));
    public static final RegistryObject<Item> HEAVY_CAMEL_RIDER_SCIMITAR = ITEMS.register("heavy_camel_rider_scimitar",
            () -> new SwordItem(ModTiers.HEAVY_CAMEL_RIDER, 3, -2.4F, new Item.Properties()));
    public static final RegistryObject<Item> ELITE_STEPPE_LANCER_LANCE = ITEMS.register("elite_steppe_lancer_lance",
            () -> new SpearItem(ModTiers.ELITE_STEPPE_LANCER, 3.0F, -2.4F, 2.8D, new Item.Properties()));
    public static final RegistryObject<Item> LONGBOWMAN_BOW = ITEMS.register("longbowman_bow",
            () -> new ArcherBowItem(new Item.Properties().durability(560), 1.5D));
    public static final RegistryObject<Item> ELITE_LONGBOWMAN_BOW = ITEMS.register("elite_longbowman_bow",
            () -> new ArcherBowItem(new Item.Properties().durability(720), 1.7D));
    public static final RegistryObject<Item> THROWING_AXEMAN_AXE = ITEMS.register("throwing_axeman_axe",
            () -> new JavelinItem(new Item.Properties().stacksTo(16), 3.0D, 1.5F, 16));
    public static final RegistryObject<Item> ELITE_THROWING_AXEMAN_AXE = ITEMS.register("elite_throwing_axeman_axe",
            () -> new JavelinItem(new Item.Properties().stacksTo(16), 3.8D, 1.7F, 14));
    public static final RegistryObject<Item> CATAPHRACT_SWORD = ITEMS.register("cataphract_sword",
            () -> new SwordItem(ModTiers.CATAPHRACT, 3, -2.4F, new Item.Properties()));
    public static final RegistryObject<Item> ELITE_CATAPHRACT_SWORD = ITEMS.register("elite_cataphract_sword",
            () -> new SwordItem(ModTiers.ELITE_CATAPHRACT, 3, -2.4F, new Item.Properties()));
    public static final RegistryObject<Item> HUSKARL_SWORD = ITEMS.register("huskarl_sword",
            () -> new SwordItem(ModTiers.HUSKARL, 3, -2.5F, new Item.Properties()));
    public static final RegistryObject<Item> ELITE_HUSKARL_SWORD = ITEMS.register("elite_huskarl_sword",
            () -> new SwordItem(ModTiers.ELITE_HUSKARL, 3, -2.5F, new Item.Properties()));
    public static final RegistryObject<Item> NINJA_SWORD = ITEMS.register("ninja_sword",
            () -> new SwordItem(ModTiers.NINJA, 3, -2.0F, new Item.Properties()));
    public static final RegistryObject<Item> NINJA_SHURIKEN = ITEMS.register("ninja_shuriken", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> ELITE_NINJA_SWORD = ITEMS.register("elite_ninja_sword",
            () -> new SwordItem(ModTiers.ELITE_NINJA, 3, -2.0F, new Item.Properties()));
    public static final RegistryObject<Item> ELITE_NINJA_SHURIKEN = ITEMS.register("elite_ninja_shuriken", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> SAMURAI_KATANA = ITEMS.register("samurai_katana",
            () -> new SwordItem(ModTiers.SAMURAI, 3, -2.2F, new Item.Properties()));
    public static final RegistryObject<Item> ELITE_SAMURAI_KATANA = ITEMS.register("elite_samurai_katana",
            () -> new SwordItem(ModTiers.ELITE_SAMURAI, 3, -2.2F, new Item.Properties()));
    public static final RegistryObject<Item> WAR_ENGINEER_MALLET = ITEMS.register("war_engineer_mallet",
            () -> new SwordItem(ModTiers.WAR_ENGINEER, 1, -2.6F, new Item.Properties()));
    public static final RegistryObject<Item> VARANGIAN_GUARD_AXE = ITEMS.register("varangian_guard_axe",
            () -> new SwordItem(ModTiers.VARANGIAN_GUARD, 3, -2.6F, new Item.Properties()));
    public static final RegistryObject<Item> ELITE_VARANGIAN_GUARD_AXE = ITEMS.register("elite_varangian_guard_axe",
            () -> new SwordItem(ModTiers.ELITE_VARANGIAN_GUARD, 3, -2.6F, new Item.Properties()));
    public static final RegistryObject<Item> RAIDER_AXE = ITEMS.register("raider_axe",
            () -> new SwordItem(ModTiers.RAIDER, 3, -2.5F, new Item.Properties()));
    public static final RegistryObject<Item> AXE_RAIDER_AXE = ITEMS.register("axe_raider_axe",
            () -> new SwordItem(ModTiers.AXE_RAIDER, 3, -2.5F, new Item.Properties()));
    public static final RegistryObject<Item> BEARDED_AXEMAN_AXE = ITEMS.register("bearded_axeman_axe",
            () -> new SwordItem(ModTiers.BEARDED_AXEMAN, 3, -2.5F, new Item.Properties()));
    public static final RegistryObject<Item> GREAT_AXEMAN_AXE = ITEMS.register("great_axeman_axe",
            () -> new SwordItem(ModTiers.GREAT_AXEMAN, 3, -2.5F, new Item.Properties()));
    public static final RegistryObject<Item> HIRDMAN_AXE = ITEMS.register("hirdman_axe",
            () -> new SwordItem(ModTiers.HIRDMAN, 3, -2.5F, new Item.Properties()));
    public static final RegistryObject<Item> WATCHMAN_BILL = ITEMS.register("watchman_bill",
            () -> new SpearItem(ModTiers.WATCHMAN, 3.0F, -3.0F, 2.0D, new Item.Properties()));
    public static final RegistryObject<Item> ELITE_WATCHMAN_BILL = ITEMS.register("elite_watchman_bill",
            () -> new SpearItem(ModTiers.ELITE_WATCHMAN, 3.0F, -3.0F, 2.1D, new Item.Properties()));
    public static final RegistryObject<Item> NORSE_BOWMAN_BOW = ITEMS.register("norse_bowman_bow",
            () -> new ArcherBowItem(new Item.Properties().durability(480), 1.25D));
    public static final RegistryObject<Item> HIRD_BOWMAN_BOW = ITEMS.register("hird_bowman_bow",
            () -> new ArcherBowItem(new Item.Properties().durability(600), 1.40D));
    public static final RegistryObject<Item> MARKSMAN_OF_THE_HIRD_BOW = ITEMS.register("marksman_of_the_hird_bow",
            () -> new ArcherBowItem(new Item.Properties().durability(720), 1.55D));
    public static final RegistryObject<Item> BERSERK_AXE = ITEMS.register("berserk_axe",
            () -> new SwordItem(ModTiers.BERSERK, 3, -2.5F, new Item.Properties()));
    public static final RegistryObject<Item> ELITE_BERSERK_AXE = ITEMS.register("elite_berserk_axe",
            () -> new SwordItem(ModTiers.ELITE_BERSERK, 3, -2.5F, new Item.Properties()));
    public static final RegistryObject<Item> WOAD_RAIDER_AXE = ITEMS.register("woad_raider_axe",
            () -> new SwordItem(ModTiers.WOAD_RAIDER, 3, -2.6F, new Item.Properties()));
    public static final RegistryObject<Item> ELITE_WOAD_RAIDER_AXE = ITEMS.register("elite_woad_raider_axe",
            () -> new SwordItem(ModTiers.ELITE_WOAD_RAIDER, 3, -2.6F, new Item.Properties()));
    public static final RegistryObject<Item> CHU_KO_NU_CROSSBOW = ITEMS.register("chu_ko_nu_crossbow",
            () -> new UnitCrossbowItem(new Item.Properties().durability(560), 1.4D, 0));
    public static final RegistryObject<Item> ELITE_CHU_KO_NU_CROSSBOW = ITEMS.register("elite_chu_ko_nu_crossbow",
            () -> new UnitCrossbowItem(new Item.Properties().durability(720), 1.6D, 0));
    public static final RegistryObject<Item> MANGUDAI_BOW = ITEMS.register("mangudai_bow",
            () -> new ArcherBowItem(new Item.Properties().durability(500), 1.4D));
    public static final RegistryObject<Item> ELITE_MANGUDAI_BOW = ITEMS.register("elite_mangudai_bow",
            () -> new ArcherBowItem(new Item.Properties().durability(680), 1.6D));
    public static final RegistryObject<Item> LIGHT_CAVALRY_SWORD = ITEMS.register("light_cavalry_sword",
            () -> new SwordItem(ModTiers.LIGHT_CAVALRY, 3, -2.3F, new Item.Properties()));
    public static final RegistryObject<Item> CAVALIER_SWORD = ITEMS.register("cavalier_sword",
            () -> new SwordItem(ModTiers.CAVALIER, 3, -2.4F, new Item.Properties()));
    public static final RegistryObject<Item> SCARA_LANCE = ITEMS.register("scara_lance",
            () -> new SpearItem(ModTiers.PALADIN, 3.5F, -2.7F, 2.4D, new Item.Properties()));
    public static final RegistryObject<Item> ROYAL_SAIONES_LANCE = ITEMS.register("royal_saiones_lance",
            () -> new SpearItem(ModTiers.STEPPE_LANCER, 3.5F, -2.5F, 2.6D, new Item.Properties()));
}
