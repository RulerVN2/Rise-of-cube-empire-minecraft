package com.aoe2mod.civ;

import java.util.List;
import java.util.Set;

/** Nền văn minh. FILE SINH TỰ ĐỘNG từ tools/aoe2_civs.py bằng tools/gen_civs.py: đừng sửa tay. */
public enum Civ {
    BRITONS("britons", 0x2F56A6,
            List.of(new PlayerBonus("max_health", 4.0D, false)),
            List.of(new UnitBonus(Set.of("foot_archer"), 0.0D, 0.0D, 0.0D, 0.0D, 4.0D, 0.0D)),
            List.of(),
            Set.of("cavalry_archer", "hand_cannoneer", "camel_rider", "heavy_cavalry_archer", "hussar", "heavy_camel_rider", "paladin", "redemption", "atonement", "heresy", "stone_shaft_mining", "crop_rotation", "siege_onager", "siege_ram", "bombard_cannon", "bombard_tower", "parthian_tactics", "steppe_lancer", "elite_steppe_lancer", "elite_cannon_galleon", "incendiaries", "wagon_laager", "ninja", "elite_ninja", "ashigaru", "taiko_drummer", "highlander", "carnyx_player", "war_engineer", "fire_lancer", "elite_fire_lancer", "rocket_cart", "heavy_rocket_cart", "huo_hu_gunner", "fork_cart", "heavy_fork_cart", "lou_chuan", "dragon_ship", "royal_saiones", "camara", "smoke_bomber", "oriflamme_bearer", "scara", "longship", "elite_longship", "catapult_galleon", "raider", "axe_raider", "bearded_axeman", "great_axeman", "hirdman", "norse_bowman", "hird_bowman", "marksman_of_the_hird", "berserk", "elite_berserk", "xenon_hospital", "varangian_guard", "elite_varangian_guard", "dromon", "yam_network", "drill", "ordonnance_companies", "chivalry", "greek_fire", "logistica", "stronghold", "furor_celtica", "great_wall", "rocketry", "anarchy", "perfusion", "yasama", "kataparuto", "chieftains", "bogsveigar", "mangudai", "elite_mangudai", "throwing_axeman", "elite_throwing_axeman", "cataphract", "elite_cataphract", "woad_raider", "elite_woad_raider", "chu_ko_nu", "elite_chu_ko_nu", "huskarl", "elite_huskarl", "samurai", "elite_samurai")),
    MONGOLS("mongols", 0x3F8F9B,
            List.of(new PlayerBonus("movement_speed", 0.08D, true)),
            List.of(new UnitBonus(Set.of("cavalry_archer"), 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.25D), new UnitBonus(Set.of("light_cavalry", "steppe_lancer"), 0.3D, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D)),
            List.of(),
            Set.of("hand_cannoneer", "paladin", "halberdier", "plate_barding_armor", "ring_archer_armor", "guilds", "block_printing", "sanctity", "illumination", "theocracy", "redemption", "two_man_saw", "crop_rotation", "bombard_cannon", "architecture", "treadmill_crane", "arrowslits", "keep", "bombard_tower", "mounted_crossbowman", "heavy_mounted_crossbowman", "cranequins", "dry_dock", "elite_cannon_galleon", "clinker_construction", "incendiaries", "oil_smithy", "wagon_laager", "watchman", "elite_watchman", "ninja", "elite_ninja", "ashigaru", "taiko_drummer", "highlander", "carnyx_player", "war_engineer", "fire_lancer", "elite_fire_lancer", "rocket_cart", "heavy_rocket_cart", "huo_hu_gunner", "fork_cart", "heavy_fork_cart", "lou_chuan", "dragon_ship", "royal_saiones", "camara", "oriflamme_bearer", "scara", "longship", "elite_longship", "catapult_galleon", "raider", "axe_raider", "bearded_axeman", "great_axeman", "hirdman", "norse_bowman", "hird_bowman", "marksman_of_the_hird", "berserk", "elite_berserk", "xenon_hospital", "varangian_guard", "elite_varangian_guard", "dromon", "yeomen", "warwolf", "ordonnance_companies", "chivalry", "greek_fire", "logistica", "stronghold", "furor_celtica", "great_wall", "rocketry", "anarchy", "perfusion", "yasama", "kataparuto", "chieftains", "bogsveigar", "longbowman", "elite_longbowman", "throwing_axeman", "elite_throwing_axeman", "cataphract", "elite_cataphract", "woad_raider", "elite_woad_raider", "chu_ko_nu", "elite_chu_ko_nu", "huskarl", "elite_huskarl", "samurai", "elite_samurai")),
    FRANKS("franks", 0x2B4C9E,
            List.of(new PlayerBonus("armor", 2.0D, false)),
            List.of(new UnitBonus(Set.of("cavalry"), 0.2D, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D)),
            List.of(),
            Set.of("cavalry_archer", "camel_rider", "arbalester", "heavy_cavalry_archer", "hussar", "heavy_camel_rider", "bracer", "ring_archer_armor", "guilds", "redemption", "atonement", "stone_shaft_mining", "two_man_saw", "siege_onager", "siege_ram", "keep", "bombard_tower", "bloodlines", "thumb_ring", "parthian_tactics", "steppe_lancer", "elite_steppe_lancer", "heavy_warships", "fast_fire_ship", "shipwright", "elite_cannon_galleon", "clinker_construction", "oil_smithy", "wagon_laager", "watchman", "elite_watchman", "ninja", "elite_ninja", "ashigaru", "taiko_drummer", "highlander", "carnyx_player", "war_engineer", "fire_lancer", "elite_fire_lancer", "rocket_cart", "heavy_rocket_cart", "huo_hu_gunner", "fork_cart", "heavy_fork_cart", "lou_chuan", "dragon_ship", "royal_saiones", "camara", "smoke_bomber", "longship", "elite_longship", "catapult_galleon", "raider", "axe_raider", "bearded_axeman", "great_axeman", "hirdman", "norse_bowman", "hird_bowman", "marksman_of_the_hird", "berserk", "elite_berserk", "xenon_hospital", "varangian_guard", "elite_varangian_guard", "dromon", "yeomen", "warwolf", "yam_network", "drill", "greek_fire", "logistica", "stronghold", "furor_celtica", "great_wall", "rocketry", "anarchy", "perfusion", "yasama", "kataparuto", "chieftains", "bogsveigar", "longbowman", "elite_longbowman", "mangudai", "elite_mangudai", "cataphract", "elite_cataphract", "woad_raider", "elite_woad_raider", "chu_ko_nu", "elite_chu_ko_nu", "huskarl", "elite_huskarl", "samurai", "elite_samurai")),
    BYZANTINES("byzantines", 0x6B2E8A,
            List.of(new PlayerBonus("max_health", 2.0D, false), new PlayerBonus("armor", 1.0D, false)),
            List.of(new UnitBonus(Set.of("camel", "skirmisher", "pike"), 0.0D, 0.0D, 0.0D, 1.0D, 0.0D, 0.0D)),
            List.of(),
            Set.of("blast_furnace", "herbal_medicine", "heavy_scorpion", "siege_onager", "masonry", "architecture", "siege_engineers", "sappers", "bloodlines", "steppe_lancer", "elite_steppe_lancer", "mounted_crossbowman", "heavy_mounted_crossbowman", "cranequins", "parthian_tactics", "shipwright", "cannon_galleon", "elite_cannon_galleon", "oil_smithy", "wagon_laager", "watchman", "elite_watchman", "ninja", "elite_ninja", "ashigaru", "taiko_drummer", "highlander", "carnyx_player", "war_engineer", "fire_lancer", "elite_fire_lancer", "rocket_cart", "heavy_rocket_cart", "huo_hu_gunner", "fork_cart", "heavy_fork_cart", "lou_chuan", "dragon_ship", "royal_saiones", "camara", "smoke_bomber", "oriflamme_bearer", "scara", "longship", "elite_longship", "catapult_galleon", "raider", "axe_raider", "bearded_axeman", "great_axeman", "hirdman", "norse_bowman", "hird_bowman", "marksman_of_the_hird", "berserk", "elite_berserk", "yeomen", "warwolf", "yam_network", "drill", "ordonnance_companies", "chivalry", "stronghold", "furor_celtica", "great_wall", "rocketry", "anarchy", "perfusion", "yasama", "kataparuto", "chieftains", "bogsveigar", "longbowman", "elite_longbowman", "mangudai", "elite_mangudai", "throwing_axeman", "elite_throwing_axeman", "woad_raider", "elite_woad_raider", "chu_ko_nu", "elite_chu_ko_nu", "huskarl", "elite_huskarl", "samurai", "elite_samurai")),
    CELTS("celts", 0x2E8B57,
            List.of(new PlayerBonus("max_health", 2.0D, false)),
            List.of(new UnitBonus(Set.of("infantry"), 0.0D, 0.0D, 0.15D, 0.0D, 0.0D, 0.0D), new UnitBonus(Set.of("siege"), 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.25D)),
            List.of(),
            Set.of("hand_cannoneer", "bombard_cannon", "camel_rider", "heavy_camel_rider", "arbalester", "steppe_lancer", "elite_steppe_lancer", "crop_rotation", "architecture", "treadmill_crane", "bombard_tower", "plate_barding_armor", "bracer", "squires", "two_man_saw", "block_printing", "illumination", "redemption", "atonement", "bloodlines", "theocracy", "champion", "cavalry_archer", "heavy_cavalry_archer", "parthian_tactics", "thumb_ring", "cranequins", "fast_fire_ship", "elite_cannon_galleon", "shipwright", "siphons", "incendiaries", "clinker_construction", "oil_smithy", "wagon_laager", "watchman", "elite_watchman", "ninja", "elite_ninja", "ashigaru", "taiko_drummer", "war_engineer", "fire_lancer", "elite_fire_lancer", "rocket_cart", "heavy_rocket_cart", "huo_hu_gunner", "fork_cart", "heavy_fork_cart", "lou_chuan", "dragon_ship", "royal_saiones", "camara", "smoke_bomber", "oriflamme_bearer", "scara", "longship", "elite_longship", "catapult_galleon", "raider", "axe_raider", "bearded_axeman", "great_axeman", "hirdman", "norse_bowman", "hird_bowman", "marksman_of_the_hird", "berserk", "elite_berserk", "xenon_hospital", "varangian_guard", "elite_varangian_guard", "dromon", "yeomen", "warwolf", "yam_network", "drill", "ordonnance_companies", "chivalry", "greek_fire", "logistica", "great_wall", "rocketry", "anarchy", "perfusion", "yasama", "kataparuto", "chieftains", "bogsveigar", "longbowman", "elite_longbowman", "mangudai", "elite_mangudai", "throwing_axeman", "elite_throwing_axeman", "cataphract", "elite_cataphract", "chu_ko_nu", "elite_chu_ko_nu", "huskarl", "elite_huskarl", "samurai", "elite_samurai")),
    CHINESE("chinese", 0xC0392B,
            List.of(),
            List.of(),
            List.of(),
            Set.of("hand_cannoneer", "camel_rider", "heavy_camel_rider", "hussar", "heavy_cavalry_archer", "paladin", "redemption", "heresy", "guilds", "crop_rotation", "gambesons", "hoardings", "siege_engineers", "mangonel", "onager", "siege_onager", "bombard_cannon", "battering_ram", "capped_ram", "siege_ram", "steppe_lancer", "elite_steppe_lancer", "mounted_crossbowman", "heavy_mounted_crossbowman", "cranequins", "parthian_tactics", "fast_fire_ship", "cannon_galleon", "elite_cannon_galleon", "incendiaries", "oil_smithy", "wagon_laager", "watchman", "elite_watchman", "ninja", "elite_ninja", "ashigaru", "taiko_drummer", "highlander", "carnyx_player", "royal_saiones", "camara", "smoke_bomber", "oriflamme_bearer", "scara", "longship", "elite_longship", "catapult_galleon", "raider", "axe_raider", "bearded_axeman", "great_axeman", "hirdman", "norse_bowman", "hird_bowman", "marksman_of_the_hird", "berserk", "elite_berserk", "xenon_hospital", "varangian_guard", "elite_varangian_guard", "dromon", "yeomen", "warwolf", "yam_network", "drill", "ordonnance_companies", "chivalry", "greek_fire", "logistica", "stronghold", "furor_celtica", "anarchy", "perfusion", "yasama", "kataparuto", "chieftains", "bogsveigar", "longbowman", "elite_longbowman", "mangudai", "elite_mangudai", "throwing_axeman", "elite_throwing_axeman", "cataphract", "elite_cataphract", "woad_raider", "elite_woad_raider", "huskarl", "elite_huskarl", "samurai", "elite_samurai")),
    GOTHS("goths", 0x1F4E9C,
            List.of(),
            List.of(),
            List.of(),
            Set.of("arbalester", "siege_ram", "siege_onager", "paladin", "camel_rider", "heavy_camel_rider", "plate_barding_armor", "plate_mail_armor", "gambesons", "arson", "hoardings", "gold_shaft_mining", "redemption", "atonement", "heresy", "block_printing", "arrowslits", "guard_tower", "keep", "bombard_tower", "stone_wall", "fortified_wall", "stone_gate", "cavalier", "hand_cannoneer", "bombard_cannon", "steppe_lancer", "elite_steppe_lancer", "mounted_crossbowman", "heavy_mounted_crossbowman", "cranequins", "thumb_ring", "parthian_tactics", "heavy_warships", "fast_fire_ship", "dry_dock", "shipwright", "siphons", "incendiaries", "clinker_construction", "cannon_galleon", "elite_cannon_galleon", "bracer", "oil_smithy", "watchman", "elite_watchman", "ninja", "elite_ninja", "ashigaru", "taiko_drummer", "highlander", "carnyx_player", "war_engineer", "fire_lancer", "elite_fire_lancer", "rocket_cart", "heavy_rocket_cart", "huo_hu_gunner", "fork_cart", "heavy_fork_cart", "lou_chuan", "dragon_ship", "smoke_bomber", "oriflamme_bearer", "scara", "longship", "elite_longship", "catapult_galleon", "raider", "axe_raider", "bearded_axeman", "great_axeman", "hirdman", "norse_bowman", "hird_bowman", "marksman_of_the_hird", "berserk", "elite_berserk", "xenon_hospital", "varangian_guard", "elite_varangian_guard", "yeomen", "warwolf", "yam_network", "drill", "ordonnance_companies", "chivalry", "greek_fire", "logistica", "stronghold", "furor_celtica", "great_wall", "rocketry", "yasama", "kataparuto", "chieftains", "bogsveigar", "longbowman", "elite_longbowman", "mangudai", "elite_mangudai", "throwing_axeman", "elite_throwing_axeman", "cataphract", "elite_cataphract", "woad_raider", "elite_woad_raider", "chu_ko_nu", "elite_chu_ko_nu", "samurai", "elite_samurai")),
    JAPANESE("japanese", 0xA3202F,
            List.of(),
            List.of(),
            List.of(),
            Set.of("hand_cannoneer", "hussar", "paladin", "camel_rider", "heavy_camel_rider", "siege_ram", "siege_onager", "bombard_cannon", "plate_barding_armor", "architecture", "bombard_tower", "heresy", "herbal_medicine", "sappers", "crop_rotation", "stone_shaft_mining", "guilds", "steppe_lancer", "elite_steppe_lancer", "mounted_crossbowman", "heavy_mounted_crossbowman", "cranequins", "elite_cannon_galleon", "shipwright", "incendiaries", "oil_smithy", "wagon_laager", "watchman", "elite_watchman", "highlander", "carnyx_player", "war_engineer", "fire_lancer", "elite_fire_lancer", "rocket_cart", "heavy_rocket_cart", "huo_hu_gunner", "fork_cart", "heavy_fork_cart", "lou_chuan", "dragon_ship", "royal_saiones", "camara", "smoke_bomber", "oriflamme_bearer", "scara", "longship", "elite_longship", "catapult_galleon", "raider", "axe_raider", "bearded_axeman", "great_axeman", "hirdman", "norse_bowman", "hird_bowman", "marksman_of_the_hird", "berserk", "elite_berserk", "xenon_hospital", "varangian_guard", "elite_varangian_guard", "dromon", "yeomen", "warwolf", "yam_network", "drill", "ordonnance_companies", "chivalry", "greek_fire", "logistica", "stronghold", "furor_celtica", "great_wall", "rocketry", "anarchy", "perfusion", "chieftains", "bogsveigar", "longbowman", "elite_longbowman", "mangudai", "elite_mangudai", "throwing_axeman", "elite_throwing_axeman", "cataphract", "elite_cataphract", "woad_raider", "elite_woad_raider", "chu_ko_nu", "elite_chu_ko_nu", "huskarl", "elite_huskarl")),
    VIKINGS("vikings", 0x2F7F6F,
            List.of(),
            List.of(new UnitBonus(Set.of("infantry", "!pike"), 0.15D, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D)),
            List.of(),
            Set.of("militia", "man_at_arms", "long_swordsman", "two_handed_swordsman", "champion", "archer", "crossbowman", "arbalester", "halberdier", "thumb_ring", "hand_cannoneer", "parthian_tactics", "cavalry_archer", "heavy_cavalry_archer", "hussar", "paladin", "camel_rider", "heavy_camel_rider", "bloodlines", "husbandry", "siege_onager", "bombard_cannon", "plate_barding_armor", "keep", "bombard_tower", "arrowslits", "redemption", "atonement", "heresy", "theocracy", "cannon_galleon", "elite_cannon_galleon", "stone_shaft_mining", "guilds", "incendiaries", "shipwright", "steppe_lancer", "elite_steppe_lancer", "oil_smithy", "wagon_laager", "watchman", "elite_watchman", "ninja", "elite_ninja", "ashigaru", "taiko_drummer", "highlander", "carnyx_player", "war_engineer", "fire_lancer", "elite_fire_lancer", "rocket_cart", "heavy_rocket_cart", "huo_hu_gunner", "fork_cart", "heavy_fork_cart", "lou_chuan", "dragon_ship", "royal_saiones", "camara", "smoke_bomber", "oriflamme_bearer", "scara", "xenon_hospital", "dromon", "yeomen", "warwolf", "yam_network", "drill", "ordonnance_companies", "chivalry", "greek_fire", "logistica", "stronghold", "furor_celtica", "great_wall", "rocketry", "anarchy", "perfusion", "yasama", "kataparuto", "longbowman", "elite_longbowman", "mangudai", "elite_mangudai", "throwing_axeman", "elite_throwing_axeman", "cataphract", "elite_cataphract", "woad_raider", "elite_woad_raider", "chu_ko_nu", "elite_chu_ko_nu", "huskarl", "elite_huskarl", "samurai", "elite_samurai"));

    /** Bonus lên người chơi: thuộc tính (max_health, armor, movement_speed), lượng, mult=true là cộng theo tỉ lệ. */
    public record PlayerBonus(String attribute, double amount, boolean multiplier) {}

    /** Bonus lên lính có ít nhất một tag trùng. hp/dmg/speed là phân số; armor, range cộng thẳng; rate = bắn nhanh hơn. */
    public record UnitBonus(Set<String> tags, double hp, double dmg, double speed, double armor, double range, double rate) {
        public boolean matches(Set<String> unitTags) {
            boolean any = false;
            for (String t : tags) {
                if (t.startsWith("!")) { if (unitTags.contains(t.substring(1))) return false; }      // "!pike": loại đơn vị có tag này
                else if (unitTags.contains(t)) any = true;
            }
            return any;
        }
    }

    public record KitItem(String item, int count) {}

    public final String id;
    public final int color;
    public final List<PlayerBonus> player;
    public final List<UnitBonus> units;
    public final List<KitItem> kit;
    /** Đơn vị / công nghệ không có trong cây công nghệ của civ. */
    public final Set<String> lacks;

    Civ(String id, int color, List<PlayerBonus> player, List<UnitBonus> units, List<KitItem> kit, Set<String> lacks) {
        this.id = id;
        this.color = color;
        this.player = player;
        this.units = units;
        this.kit = kit;
        this.lacks = lacks;
    }

    /** Civ này có đơn vị / công nghệ `id` trong cây công nghệ không. */
    public boolean has(String id) { return !lacks.contains(id); }

    public static Civ byId(String id) {
        for (Civ c : values()) if (c.id.equals(id)) return c;
        return null;
    }
}
