package com.aoe2mod.unit;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

/**
 * v587: soldier voice = the matching vanilla mob voice (like Reign of Nether, where soldiers are vanilla mobs).
 * Human: Villager / Iron Golem; Nomad: Pillager / Vindicator / Evoker / Ravager; Horde: Skeleton / Husk / Zombie / Witch / Slime / Spider / Creeper.
 * Siege engines keep wood sounds (handled in AoeUnitEntity).
 */
public final class UnitVoices {
    private UnitVoices() {}

    public record Voice(SoundEvent ambient, SoundEvent hurt, SoundEvent death) {}

    private static final Voice VILLAGER = new Voice(SoundEvents.VILLAGER_AMBIENT, SoundEvents.VILLAGER_HURT, SoundEvents.VILLAGER_DEATH);

    private static final Voice WOLF = new Voice(SoundEvents.WOLF_AMBIENT, SoundEvents.WOLF_HURT, SoundEvents.WOLF_DEATH);
    private static final Voice PILLAGER = new Voice(SoundEvents.PILLAGER_AMBIENT, SoundEvents.PILLAGER_HURT, SoundEvents.PILLAGER_DEATH);
    private static final Voice VINDICATOR = new Voice(SoundEvents.VINDICATOR_AMBIENT, SoundEvents.VINDICATOR_HURT, SoundEvents.VINDICATOR_DEATH);
    private static final Voice EVOKER = new Voice(SoundEvents.EVOKER_AMBIENT, SoundEvents.EVOKER_HURT, SoundEvents.EVOKER_DEATH);
    private static final Voice ZOMBIE_VILLAGER = new Voice(SoundEvents.ZOMBIE_VILLAGER_AMBIENT, SoundEvents.ZOMBIE_VILLAGER_HURT, SoundEvents.ZOMBIE_VILLAGER_DEATH);

    /** v631: select / order acknowledgement = the unit's own voice per faction (before always Pillager / Villager for every faction). */
    public static SoundEvent ack(net.minecraft.world.entity.Entity e) {
        if (e instanceof com.aoe2mod.entity.AoeUnitEntity u) {
            if (u.getUnit().isSiege() || u.isShip()) return SoundEvents.WOOD_HIT;
            Voice v = of(u.getUnit().id, u.getCivId());
            return v.ambient() != null ? v.ambient() : v.hurt();
        }
        if (e instanceof com.aoe2mod.entity.VillagerUnit w && !"human".equals(w.civId()) && !w.civId().isEmpty()) {
            Voice v = of("villager", w.civId());
            return v.ambient() != null ? v.ambient() : v.hurt();
        }
        return SoundEvents.VILLAGER_YES;
    }

    /** Voice by soldier id, faction unknown (for soldiers of unknown faction / cheat spawns). */
    public static Voice of(String id) { return of(id, ""); }

    /**
     * v604: voice per faction. Human: all Villager (except Wolf = Wolf). Nomad: the Illager family (bows / crossbows = Pillager, melee = Vindicator,
     * casters / support = Evoker, Slave = Pillager). Horde: each mob's own sounds (Zombie Worker = Zombie Villager).
     */
    public static Voice of(String id, String civ) {
        if ("llama".equals(id)) return new Voice(SoundEvents.LLAMA_AMBIENT, SoundEvents.LLAMA_HURT, SoundEvents.LLAMA_DEATH);          // v679
        if ("camel_rider".equals(id)) return new Voice(SoundEvents.CAMEL_AMBIENT, SoundEvents.CAMEL_HURT, SoundEvents.CAMEL_DEATH);
        if ("human".equals(civ)) return "wolf".equals(id) ? WOLF : VILLAGER;
        if ("nomad".equals(civ)) return nomad(id);
        if ("horde".equals(civ)) return horde(id);
        if ("nether".equals(civ)) return nether(id);
        return legacy(id);
    }

    private static Voice nether(String id) {          // v623
        return switch (id) {
            case "piglin_brute", "marauder" -> new Voice(SoundEvents.PIGLIN_BRUTE_AMBIENT, SoundEvents.PIGLIN_BRUTE_HURT, SoundEvents.PIGLIN_BRUTE_DEATH);
            case "hoglin" -> new Voice(SoundEvents.HOGLIN_AMBIENT, SoundEvents.HOGLIN_HURT, SoundEvents.HOGLIN_DEATH);
            case "wither_skeleton" -> new Voice(SoundEvents.WITHER_SKELETON_AMBIENT, SoundEvents.WITHER_SKELETON_HURT, SoundEvents.WITHER_SKELETON_DEATH);
            case "blaze" -> new Voice(SoundEvents.BLAZE_AMBIENT, SoundEvents.BLAZE_HURT, SoundEvents.BLAZE_DEATH);
            case "ghast" -> new Voice(SoundEvents.GHAST_AMBIENT, SoundEvents.GHAST_HURT, SoundEvents.GHAST_DEATH);
            case "bonecrack_crawler" -> new Voice(SoundEvents.SKELETON_AMBIENT, SoundEvents.SKELETON_HURT, SoundEvents.SKELETON_DEATH);
            case "flittermass_swarm" -> new Voice(SoundEvents.BAT_AMBIENT, SoundEvents.BAT_HURT, SoundEvents.BAT_DEATH);
            case "zoglin" -> new Voice(SoundEvents.ZOGLIN_AMBIENT, SoundEvents.ZOGLIN_HURT, SoundEvents.ZOGLIN_DEATH);
            case "baby_hoglin" -> new Voice(SoundEvents.HOGLIN_AMBIENT, SoundEvents.HOGLIN_HURT, SoundEvents.HOGLIN_DEATH);
            case "witherborn" -> new Voice(SoundEvents.WITHER_SKELETON_AMBIENT, SoundEvents.WITHER_SKELETON_HURT, SoundEvents.WITHER_SKELETON_DEATH);
            case "strider" -> new Voice(SoundEvents.STRIDER_AMBIENT, SoundEvents.STRIDER_HURT, SoundEvents.STRIDER_DEATH);
            case "magma_cube" -> new Voice(null, SoundEvents.MAGMA_CUBE_HURT, SoundEvents.MAGMA_CUBE_DEATH);
            default -> new Voice(SoundEvents.PIGLIN_AMBIENT, SoundEvents.PIGLIN_HURT, SoundEvents.PIGLIN_DEATH);        // Laborer, Grunt, Headhunter, Marksman
        };
    }

    private static Voice nomad(String id) {
        if ("villager".equals(id)) return PILLAGER;                                  // Slave wears the Pillager skin
        UnitType u = UnitType.byId(id);
        if (u != null) {
            if (u.tags.contains("monk")) return EVOKER;                               // Evoker / support
            if (u.tags.contains("foot_archer") || u.tags.contains("cavalry_archer") || u.tags.contains("cannoneer")) return PILLAGER;
        }
        return switch (id) {
            case "evoker", "field_medic", "monk" -> EVOKER;
            case "lava_tank" -> new Voice(SoundEvents.BLAZE_AMBIENT, SoundEvents.BLAZE_HURT, SoundEvents.BLAZE_DEATH);
            case "gilded_tusker" -> new Voice(SoundEvents.PIGLIN_BRUTE_AMBIENT, SoundEvents.PIGLIN_BRUTE_HURT, SoundEvents.PIGLIN_BRUTE_DEATH);
            case "war_bear" -> new Voice(SoundEvents.POLAR_BEAR_WARNING, SoundEvents.POLAR_BEAR_HURT, SoundEvents.POLAR_BEAR_DEATH);
            case "windcaller" -> new Voice(SoundEvents.ILLUSIONER_AMBIENT, SoundEvents.ILLUSIONER_HURT, SoundEvents.ILLUSIONER_DEATH);
            case "pillager", "mounted_crossbowman", "airship" -> PILLAGER;
            case "battering_ram", "capped_ram", "ravager" -> new Voice(SoundEvents.RAVAGER_AMBIENT, SoundEvents.RAVAGER_HURT, SoundEvents.RAVAGER_DEATH);
            default -> VINDICATOR;                                                    // Raider, Axeman, cavalry, other infantry
        };
    }

    private static Voice horde(String id) {
        if ("villager".equals(id)) return ZOMBIE_VILLAGER;                            // Zombie Worker = Zombie Villager
        return legacy(id);                                                            // Horde mobs already use their own sounds
    }

    private static Voice legacy(String id) {
        return switch (id) {
            case "iron_golem" -> new Voice(null, SoundEvents.IRON_GOLEM_HURT, SoundEvents.IRON_GOLEM_DEATH);
            case "pillager", "mounted_crossbowman" -> new Voice(SoundEvents.PILLAGER_AMBIENT, SoundEvents.PILLAGER_HURT, SoundEvents.PILLAGER_DEATH);
            case "raider", "axeman", "militia", "man_at_arms" -> new Voice(SoundEvents.VINDICATOR_AMBIENT, SoundEvents.VINDICATOR_HURT, SoundEvents.VINDICATOR_DEATH);
            case "evoker" -> new Voice(SoundEvents.EVOKER_AMBIENT, SoundEvents.EVOKER_HURT, SoundEvents.EVOKER_DEATH);
            case "battering_ram", "capped_ram", "ravager" -> new Voice(SoundEvents.RAVAGER_AMBIENT, SoundEvents.RAVAGER_HURT, SoundEvents.RAVAGER_DEATH);
            case "stray", "stray_goat" -> new Voice(SoundEvents.STRAY_AMBIENT, SoundEvents.STRAY_HURT, SoundEvents.STRAY_DEATH);
            case "skeleton_archer" -> new Voice(SoundEvents.SKELETON_AMBIENT, SoundEvents.SKELETON_HURT, SoundEvents.SKELETON_DEATH);
            case "zombie" -> new Voice(SoundEvents.ZOMBIE_AMBIENT, SoundEvents.ZOMBIE_HURT, SoundEvents.ZOMBIE_DEATH);
            case "drowned" -> new Voice(SoundEvents.DROWNED_AMBIENT, SoundEvents.DROWNED_HURT, SoundEvents.DROWNED_DEATH);
            case "silverfish" -> new Voice(SoundEvents.SILVERFISH_AMBIENT, SoundEvents.SILVERFISH_HURT, SoundEvents.SILVERFISH_DEATH);
            case "husk" -> new Voice(SoundEvents.HUSK_AMBIENT, SoundEvents.HUSK_HURT, SoundEvents.HUSK_DEATH);
            case "zombie_brute" -> new Voice(SoundEvents.ZOMBIE_AMBIENT, SoundEvents.ZOMBIE_HURT, SoundEvents.ZOMBIE_DEATH);
            case "witch" -> new Voice(SoundEvents.WITCH_AMBIENT, SoundEvents.WITCH_HURT, SoundEvents.WITCH_DEATH);
            case "slime" -> new Voice(null, SoundEvents.SLIME_HURT, SoundEvents.SLIME_DEATH);
            case "slime_small" -> new Voice(null, SoundEvents.SLIME_HURT_SMALL, SoundEvents.SLIME_DEATH_SMALL);
            case "spider", "cave_spider" -> new Voice(SoundEvents.SPIDER_AMBIENT, SoundEvents.SPIDER_HURT, SoundEvents.SPIDER_DEATH);
            case "creeper" -> new Voice(null, SoundEvents.CREEPER_HURT, SoundEvents.CREEPER_DEATH);
            case "bat" -> new Voice(SoundEvents.BAT_AMBIENT, SoundEvents.BAT_HURT, SoundEvents.BAT_DEATH);
            case "phantom" -> new Voice(SoundEvents.PHANTOM_AMBIENT, SoundEvents.PHANTOM_HURT, SoundEvents.PHANTOM_DEATH);
            case "wolf" -> new Voice(SoundEvents.WOLF_AMBIENT, SoundEvents.WOLF_HURT, SoundEvents.WOLF_DEATH);
            default -> VILLAGER;
        };
    }
}
