package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.entity.AoeUnitEntity;
import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;
import java.util.Map;

/**
 * Bản vẽ mới của Human / Nomad (GPT): id đơn vị hiện tại (tạm) + phe -> tên bản vẽ và khung mob gốc.
 * ILLAGER: skin theo UV Pillager / Vindicator / Evoker (Nomad). VILLAGER: skin theo UV Villager (Human, Slave).
 * Skin nằm ở textures/entity/unit/art/<tên>_skin.png. Đơn vị chưa có bản vẽ dùng skin cũ.
 */
public final class UnitArt {
    private UnitArt() {}

    public enum Frame { ILLAGER, VILLAGER, GOLEM, SKELETON, WITCH, PIGLIN }

    /** overlay: lớp nghề vẽ chồng lên skin (texture vanilla của Villager), hoặc null. */
    public record Art(String name, Frame frame, ResourceLocation skin, ResourceLocation overlay) {
        public Art(String name, Frame frame, ResourceLocation skin) { this(name, frame, skin, null); }
    }

    private static final Map<String, Art> VAN_HUMAN = new HashMap<>();
    private static final Map<String, Art> VAN_NOMAD = new HashMap<>();
    private static final ResourceLocation VANILLA_VILLAGER = new ResourceLocation("minecraft", "textures/entity/villager/villager.png");

    private static Art villager(String profession) {
        return new Art("vanilla_" + profession, Frame.VILLAGER, VANILLA_VILLAGER,
                new ResourceLocation("minecraft", "textures/entity/villager/profession/" + profession + ".png"));
    }

    private static Art illager(String mob) {
        return new Art("vanilla_" + mob, Frame.ILLAGER, new ResourceLocation("minecraft", "textures/entity/illager/" + mob + ".png"));
    }

    /** v580: skin Illager Invasion (MIT) theo UV Illager chuẩn, xem CREDITS.md. */
    private static Art invasion(String name) {
        return new Art("ii_" + name, Frame.ILLAGER, new ResourceLocation(Aoe2Mod.MODID, "textures/entity/unit/art/ii_" + name + ".png"));
    }

    private static final Map<String, Art> HUMAN = new HashMap<>();
    private static final Map<String, Art> NOMAD = new HashMap<>();
    private static final Map<String, Art> HORDE = new HashMap<>();
    private static final Map<String, Art> VAN_HORDE = new HashMap<>();   // v582: The Horde dùng texture vanilla (như Reign of Nether)

    private static Art art(String name, Frame f) {
        return new Art(name, f, new ResourceLocation(Aoe2Mod.MODID, "textures/entity/unit/art/" + name + "_skin.png"));
    }

    static {
        Art sword = art("swordsman", Frame.VILLAGER), cav = art("cavalry", Frame.VILLAGER);
        for (String u : new String[]{"swordman", "militia", "man_at_arms", "long_swordsman"}) HUMAN.put(u, sword);
        HUMAN.put("field_medic", art("field_medic", Frame.VILLAGER));
        for (String u : new String[]{"knight", "cavalier", "paladin"}) HUMAN.put(u, cav);
        HUMAN.put("ashigaru", art("musketeer", Frame.VILLAGER));
        HUMAN.put("rocket_soldier", art("rocket_soldier", Frame.VILLAGER));
        HUMAN.put("monk", art("field_medic", Frame.VILLAGER));
        HUMAN.put("iron_golem", art("iron_golem", Frame.GOLEM));
        HORDE.put("witch", art("witch", Frame.VILLAGER));                 // Witch: atlas thân Villager 64x64
        Art axe = art("axeman", Frame.ILLAGER);
        for (String u : new String[]{"axeman", "militia", "man_at_arms"}) NOMAD.put(u, axe);
        NOMAD.put("evoker", art("evoker", Frame.ILLAGER));
        NOMAD.put("windcaller", illager("illusioner"));          // v793: vanilla Illusioner
        NOMAD.put("pillager", art("pillager", Frame.ILLAGER));
        NOMAD.put("mounted_crossbowman", art("mounted_crossbowman", Frame.ILLAGER));
        NOMAD.put("raider", art("raider", Frame.ILLAGER));
        NOMAD.put("nordic_troops", art("nordic_troops", Frame.ILLAGER));      // v907: skin from the Nordic Pillager Blockbench model (Pillager UV)
        NOMAD.put("monk", art("evoker", Frame.ILLAGER));
        // Thử nghiệm: texture vanilla (ClientConfig.VANILLA_UNIT_TRIAL)
        VAN_HUMAN.put("swordman", villager("weaponsmith"));
        VAN_HUMAN.put("field_medic", villager("cleric"));
        VAN_NOMAD.put("axeman", illager("vindicator"));
        VAN_NOMAD.put("pillager", illager("pillager"));
        // v574: mọi lính Human / Nomad có khung vanilla tương ứng đều dùng texture vanilla
        VAN_HUMAN.put("militia", villager("mason"));
        VAN_HUMAN.put("man_at_arms", villager("weaponsmith"));
        VAN_HUMAN.put("long_swordsman", villager("armorer"));
        for (String u : new String[]{"knight", "cavalier", "paladin"}) VAN_HUMAN.put(u, villager("armorer"));
        VAN_HUMAN.put("monk", villager("cleric"));
        VAN_HUMAN.put("ashigaru", villager("fletcher"));
        VAN_HUMAN.put("rocket_soldier", villager("toolsmith"));
        for (String u : new String[]{"militia", "man_at_arms"}) VAN_NOMAD.put(u, illager("vindicator"));
        VAN_NOMAD.put("raider", invasion("savager"));
        VAN_NOMAD.put("mounted_crossbowman", invasion("provoker"));
        VAN_NOMAD.put("evoker", illager("evoker"));
        VAN_NOMAD.put("windcaller", illager("illusioner"));
        VAN_NOMAD.put("monk", illager("evoker"));
        VAN_HORDE.put("skeleton_archer", new Art("vanilla_skeleton", Frame.SKELETON, new ResourceLocation("minecraft", "textures/entity/skeleton/skeleton.png")));
        VAN_HORDE.put("witch", new Art("vanilla_witch", Frame.WITCH, new ResourceLocation("minecraft", "textures/entity/witch.png")));
    }

    /** Khung mob nào dựng thành công (nếu ghép khung lỗi thì tắt bản vẽ mới của khung đó, quay về skin cũ thay vì sập game). */
    public static volatile boolean illagerOk, villagerOk, golemOk, skeletonOk, witchOk, piglinOk;

    public static boolean frameOk(Frame f) { return f == Frame.ILLAGER ? illagerOk : f == Frame.GOLEM ? golemOk : f == Frame.SKELETON ? skeletonOk : f == Frame.WITCH ? witchOk : f == Frame.PIGLIN ? piglinOk : villagerOk; }

    /** Bản vẽ mới của lính này, hoặc null nếu dùng skin cũ (phe chưa rõ / chưa có bản vẽ / khung chưa dựng được). */
    public static Art of(AoeUnitEntity e) {
        String civ = e.getCivId();
        Art a = null;
        if (com.aoe2mod.ClientConfig.VANILLA_UNIT_TRIAL.get())
            a = "human".equals(civ) ? VAN_HUMAN.get(e.getUnit().id) : "nomad".equals(civ) ? VAN_NOMAD.get(e.getUnit().id) : "horde".equals(civ) ? VAN_HORDE.get(e.getUnit().id) : null;
        if (a == null) a = "human".equals(civ) ? HUMAN.get(e.getUnit().id) : "nomad".equals(civ) ? NOMAD.get(e.getUnit().id) : "horde".equals(civ) ? HORDE.get(e.getUnit().id) : null;
        if (a == null) a = fallback(e.getUnit().id);   // v586: quân sinh ra khi civ của chủ khác phe (cheat spawnall, quân thu phục) vẫn dùng bản vẽ của phe đúng
        if (a == null && "witch".equals(e.getUnit().id)) a = com.aoe2mod.ClientConfig.VANILLA_UNIT_TRIAL.get() ? VAN_HORDE.get("witch") : art("witch", Frame.VILLAGER);   // Witch luôn mặc áo phù thủy
        if ("witch".equals(e.getUnit().id)) a = VAN_HORDE.get("witch");         // v608: Witch luôn là Witch vanilla như Reign of Nether (texture, khung, tay khoanh)
        if ("wither_skeleton".equals(e.getUnit().id)) a = new Art("vanilla_wither_skeleton", Frame.SKELETON, new ResourceLocation("minecraft", "textures/entity/skeleton/wither_skeleton.png"));   // v618
        if ("witherborn".equals(e.getUnit().id)) a = new Art("vanilla_wither_skeleton", Frame.SKELETON, new ResourceLocation("minecraft", "textures/entity/skeleton/wither_skeleton.png"));   // v815 RoN Witherborn
        if ("stray".equals(e.getUnit().id)) a = new Art("vanilla_stray", Frame.SKELETON, new ResourceLocation("minecraft", "textures/entity/skeleton/stray.png"));   // v632
        String uid = e.getUnit().id;
        if (uid.equals("piglin_grunt") || uid.equals("piglin_headhunter") || uid.equals("piglin_marksman")) a = new Art("vanilla_piglin", Frame.PIGLIN, new ResourceLocation("minecraft", "textures/entity/piglin/piglin.png"));   // v623
        if (uid.equals("piglin_brute")) a = new Art("vanilla_piglin_brute", Frame.PIGLIN, new ResourceLocation("minecraft", "textures/entity/piglin/piglin_brute.png"));
        if (uid.equals("marauder")) a = new Art("vanilla_marauder", Frame.PIGLIN, new ResourceLocation("minecraft", "textures/entity/piglin/piglin_brute.png"));   // v771: Marauder uses the Brute frame, bigger (see AoeUnitRenderer)
        a = knightSkin(e, civ, a);
        return a != null && frameOk(a.frame()) ? a : null;
    }

    private static final Map<String, Art> KNIGHT_SKIN = new HashMap<>();

    /** v615: Swordman và Knight của Villager mặc giáp Villager Knight (Annoying Villagers, GPL-3.0) theo màu đội: xanh dương / đỏ / xanh lá / tím; màu khác giữ skin cũ. */
    private static Art knightSkin(AoeUnitEntity e, String civ, Art cur) {
        if (!"human".equals(civ)) return cur;
        String id = e.getUnit().id;
        if (!(id.equals("swordman") || id.equals("knight"))) return cur;
        net.minecraft.world.scores.Team t = e.getTeam();
        if (!(t instanceof net.minecraft.world.scores.PlayerTeam pt)) return cur;
        String c = switch (pt.getColor()) {
            case BLUE -> "blue"; case RED -> "red"; case DARK_GREEN -> "green"; case DARK_PURPLE -> "purple"; default -> null;
        };
        if (c == null) return cur;
        return KNIGHT_SKIN.computeIfAbsent(c, k -> new Art("vk_" + k, Frame.VILLAGER, new ResourceLocation(Aoe2Mod.MODID, "textures/entity/unit/art/vk_" + k + ".png")));
    }

    /** Husk / Zombie Brute: khung Zombie giữ nguyên, chỉ đổi sang texture vanilla; null nếu không áp dụng. */
    public static ResourceLocation vanillaZombieSkin(AoeUnitEntity e) {
        if (!com.aoe2mod.ClientConfig.VANILLA_UNIT_TRIAL.get()) return null;   // v588: theo id lính, không phụ thuộc civ của chủ
        return switch (e.getUnit().id) {
            case "zombie" -> new ResourceLocation("minecraft", "textures/entity/zombie/zombie.png");
            case "husk" -> new ResourceLocation("minecraft", "textures/entity/zombie/husk.png");
            case "drowned" -> new ResourceLocation("minecraft", "textures/entity/zombie/drowned.png");
            case "zombie_brute" -> new ResourceLocation("minecraft", "textures/entity/zombie/zombie.png");
            default -> null;
        };
    }

    /** Tìm bản vẽ theo id lính khi civ hiện tại không có: thử Nomad, Horde rồi Human (trong mỗi phe ưu tiên bản vanilla). */
    private static Art fallback(String id) {
        boolean van = com.aoe2mod.ClientConfig.VANILLA_UNIT_TRIAL.get();
        for (Map<String, Art> m : van ? java.util.List.of(VAN_NOMAD, VAN_HORDE, VAN_HUMAN, NOMAD, HORDE, HUMAN) : java.util.List.of(NOMAD, HORDE, HUMAN)) {
            Art a = m.get(id);
            if (a != null && frameOk(a.frame())) return a;
        }
        return null;
    }

    /** Skin dân làng theo phe: Worker (Human) hoặc Slave (Nomad); null nếu phe chưa rõ. */
    public static ResourceLocation villagerSkin(String civ) {
        if (!villagerOk) return null;
        if ("human".equals(civ)) return com.aoe2mod.ClientConfig.VANILLA_UNIT_TRIAL.get() ? VANILLA_VILLAGER      // v592: Peasant = Villager vanilla như RoN
                : art("worker", Frame.VILLAGER).skin();
        if ("nomad".equals(civ)) return new ResourceLocation(Aoe2Mod.MODID, "textures/entity/unit/art/slave_wild_pillager.png"); // v924: Wild Pillager (@octopuslab, CC BY) — trước đó v593 Pillager lumberjack (CC BY 4.0)
        return null;
    }

    /** v595: Zombie Worker (Horde) = khung + skin Zombie Villager vanilla; null nếu không phải Horde hoặc tắt chế độ vanilla. */
    public static ResourceLocation zombieVillagerSkin(String civ) {
        if (!"horde".equals(civ) || !com.aoe2mod.ClientConfig.VANILLA_UNIT_TRIAL.get()) return null;
        return new ResourceLocation("minecraft", "textures/entity/zombie_villager/zombie_villager.png");
    }

    /** The Horde: Zombie Worker vẽ bằng khung Zombie với skin riêng; null nếu không phải Horde. */
    public static ResourceLocation zombieWorkerSkin(String civ) {
        if (!"horde".equals(civ)) return null;
        return com.aoe2mod.ClientConfig.VANILLA_UNIT_TRIAL.get() ? new ResourceLocation("minecraft", "textures/entity/zombie/zombie.png")
                : new ResourceLocation(Aoe2Mod.MODID, "textures/entity/unit/art/zombie_worker_skin.png");
    }
}
