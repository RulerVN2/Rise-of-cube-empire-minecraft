package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.entity.AoeUnitEntity;
import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;
import java.util.Map;

/**
 * New Human / Nomad art (GPT): current (temporary) unit id + faction -> art name and base mob frame.
 * ILLAGER: skin theo UV Pillager / Vindicator / Evoker (Nomad). VILLAGER: skin theo UV Villager (Human, Slave).
 * Skins at textures/entity/unit/art/<name>_skin.png. Units without new art use the old skin.
 */
public final class UnitArt {
    private UnitArt() {}

    public enum Frame { ILLAGER, VILLAGER, GOLEM, SKELETON, WITCH, PIGLIN }

    /** overlay: profession layer drawn over the skin (the Villager's vanilla texture), or null. */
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

    /** v580: Illager Invasion skins (MIT) on the standard Illager UV, see CREDITS.md. */
    private static Art invasion(String name) {
        return new Art("ii_" + name, Frame.ILLAGER, new ResourceLocation(Aoe2Mod.MODID, "textures/entity/unit/art/ii_" + name + ".png"));
    }

    private static final Map<String, Art> HUMAN = new HashMap<>();
    private static final Map<String, Art> NOMAD = new HashMap<>();
    private static final Map<String, Art> HORDE = new HashMap<>();
    private static final Map<String, Art> VAN_HORDE = new HashMap<>();   // v582: The Horde uses vanilla textures (like Reign of Nether)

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
        HORDE.put("witch", art("witch", Frame.VILLAGER));                 // Witch: 64x64 Villager body atlas
        Art axe = art("axeman", Frame.ILLAGER);
        for (String u : new String[]{"axeman", "militia", "man_at_arms"}) NOMAD.put(u, axe);
        NOMAD.put("evoker", art("evoker", Frame.ILLAGER));
        NOMAD.put("windcaller", illager("illusioner"));          // v793: vanilla Illusioner
        NOMAD.put("pillager", art("pillager", Frame.ILLAGER));
        NOMAD.put("mounted_crossbowman", art("mounted_crossbowman", Frame.ILLAGER));
        NOMAD.put("raider", art("raider", Frame.ILLAGER));
        NOMAD.put("nordic_troops", art("nordic_troops", Frame.ILLAGER));      // v907: skin from the Nordic Pillager Blockbench model (Pillager UV)
        NOMAD.put("monk", art("evoker", Frame.ILLAGER));
        // Trial: vanilla textures (ClientConfig.VANILLA_UNIT_TRIAL)
        VAN_HUMAN.put("swordman", villager("weaponsmith"));
        VAN_HUMAN.put("field_medic", villager("cleric"));
        VAN_NOMAD.put("axeman", illager("vindicator"));
        VAN_NOMAD.put("pillager", illager("pillager"));
        // v574: every Human / Nomad soldier with a matching vanilla frame uses the vanilla texture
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

    /** Which mob frames were built successfully (if assembly fails turn off that frame's new art and fall back to the old skin instead of crashing). */
    public static volatile boolean illagerOk, villagerOk, golemOk, skeletonOk, witchOk, piglinOk;

    public static boolean frameOk(Frame f) { return f == Frame.ILLAGER ? illagerOk : f == Frame.GOLEM ? golemOk : f == Frame.SKELETON ? skeletonOk : f == Frame.WITCH ? witchOk : f == Frame.PIGLIN ? piglinOk : villagerOk; }

    /** This soldier's new art, or null to use the old skin (faction unknown / no art / frame not built). */
    public static Art of(AoeUnitEntity e) {
        String civ = e.getCivId();
        Art a = null;
        if (com.aoe2mod.ClientConfig.VANILLA_UNIT_TRIAL.get())
            a = "human".equals(civ) ? VAN_HUMAN.get(e.getUnit().id) : "nomad".equals(civ) ? VAN_NOMAD.get(e.getUnit().id) : "horde".equals(civ) ? VAN_HORDE.get(e.getUnit().id) : null;
        if (a == null) a = "human".equals(civ) ? HUMAN.get(e.getUnit().id) : "nomad".equals(civ) ? NOMAD.get(e.getUnit().id) : "horde".equals(civ) ? HORDE.get(e.getUnit().id) : null;
        if (a == null) a = fallback(e.getUnit().id);   // v586: troops spawned when the owner's civ differs (cheat spawnall, tamed troops) still use the right faction's art
        if (a == null && "witch".equals(e.getUnit().id)) a = com.aoe2mod.ClientConfig.VANILLA_UNIT_TRIAL.get() ? VAN_HORDE.get("witch") : art("witch", Frame.VILLAGER);   // Witch always wears the witch robe
        if ("witch".equals(e.getUnit().id)) a = VAN_HORDE.get("witch");         // v608: Witch is always the vanilla Witch like Reign of Nether (texture, frame, crossed arms)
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

    /** v615: the Villager Swordman and Knight wear Villager Knight armour (Annoying Villagers, GPL-3.0) by team colour: blue / red / green / purple; other colours keep the old skin. */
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

    /** Husk / Zombie Brute: keep the Zombie frame, only switch to the vanilla texture; null if not applicable. */
    public static ResourceLocation vanillaZombieSkin(AoeUnitEntity e) {
        if (!com.aoe2mod.ClientConfig.VANILLA_UNIT_TRIAL.get()) return null;   // v588: by soldier id, not the owner's civ
        return switch (e.getUnit().id) {
            case "zombie" -> new ResourceLocation("minecraft", "textures/entity/zombie/zombie.png");
            case "husk" -> new ResourceLocation("minecraft", "textures/entity/zombie/husk.png");
            case "drowned" -> new ResourceLocation("minecraft", "textures/entity/zombie/drowned.png");
            case "zombie_brute" -> new ResourceLocation("minecraft", "textures/entity/zombie/zombie.png");
            default -> null;
        };
    }

    /** Find art by soldier id when the current civ has none: try Nomad, Horde then Human (within a faction prefer vanilla). */
    private static Art fallback(String id) {
        boolean van = com.aoe2mod.ClientConfig.VANILLA_UNIT_TRIAL.get();
        for (Map<String, Art> m : van ? java.util.List.of(VAN_NOMAD, VAN_HORDE, VAN_HUMAN, NOMAD, HORDE, HUMAN) : java.util.List.of(NOMAD, HORDE, HUMAN)) {
            Art a = m.get(id);
            if (a != null && frameOk(a.frame())) return a;
        }
        return null;
    }

    /** Villager skin by faction: Worker (Human) or Slave (Nomad); null if unknown. */
    public static ResourceLocation villagerSkin(String civ) {
        if (!villagerOk) return null;
        if ("human".equals(civ)) return com.aoe2mod.ClientConfig.VANILLA_UNIT_TRIAL.get() ? VANILLA_VILLAGER      // v592: Peasant = vanilla Villager like RoN
                : art("worker", Frame.VILLAGER).skin();
        if ("nomad".equals(civ)) return new ResourceLocation(Aoe2Mod.MODID, "textures/entity/unit/art/slave_wild_pillager.png"); // v924: Wild Pillager (@octopuslab, CC BY); before that v593 Pillager lumberjack (CC BY 4.0)
        return null;
    }

    /** v595: Zombie Worker (Horde) = vanilla Zombie Villager frame + skin; null if not Horde or vanilla mode off. */
    public static ResourceLocation zombieVillagerSkin(String civ) {
        if (!"horde".equals(civ) || !com.aoe2mod.ClientConfig.VANILLA_UNIT_TRIAL.get()) return null;
        return new ResourceLocation("minecraft", "textures/entity/zombie_villager/zombie_villager.png");
    }

    /** The Horde: Zombie Worker drawn with the Zombie frame and own skin; null if not Horde. */
    public static ResourceLocation zombieWorkerSkin(String civ) {
        if (!"horde".equals(civ)) return null;
        return com.aoe2mod.ClientConfig.VANILLA_UNIT_TRIAL.get() ? new ResourceLocation("minecraft", "textures/entity/zombie/zombie.png")
                : new ResourceLocation(Aoe2Mod.MODID, "textures/entity/unit/art/zombie_worker_skin.png");
    }
}
