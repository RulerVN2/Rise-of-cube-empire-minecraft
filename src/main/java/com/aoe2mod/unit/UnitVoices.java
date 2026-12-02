package com.aoe2mod.unit;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

/**
 * v587: giọng của lính = giọng mob vanilla tương ứng (như Reign of Nether, nơi lính chính là mob vanilla).
 * Human: Villager / Iron Golem; Nomad: Pillager / Vindicator / Evoker / Ravager; Horde: Skeleton / Husk / Zombie / Witch / Slime / Spider / Creeper.
 * Máy công thành giữ tiếng gỗ (xử lý ở AoeUnitEntity).
 */
public final class UnitVoices {
    private UnitVoices() {}

    public record Voice(SoundEvent ambient, SoundEvent hurt, SoundEvent death) {}

    private static final Voice VILLAGER = new Voice(SoundEvents.VILLAGER_AMBIENT, SoundEvents.VILLAGER_HURT, SoundEvents.VILLAGER_DEATH);

    public static Voice of(String id) {
        return switch (id) {
            case "iron_golem" -> new Voice(null, SoundEvents.IRON_GOLEM_HURT, SoundEvents.IRON_GOLEM_DEATH);
            case "crossbowman", "mounted_crossbowman" -> new Voice(SoundEvents.PILLAGER_AMBIENT, SoundEvents.PILLAGER_HURT, SoundEvents.PILLAGER_DEATH);
            case "raider", "axeman", "militia", "man_at_arms" -> new Voice(SoundEvents.VINDICATOR_AMBIENT, SoundEvents.VINDICATOR_HURT, SoundEvents.VINDICATOR_DEATH);
            case "summoner" -> new Voice(SoundEvents.EVOKER_AMBIENT, SoundEvents.EVOKER_HURT, SoundEvents.EVOKER_DEATH);
            case "battering_ram", "capped_ram" -> new Voice(SoundEvents.RAVAGER_AMBIENT, SoundEvents.RAVAGER_HURT, SoundEvents.RAVAGER_DEATH);
            case "skeleton_archer" -> new Voice(SoundEvents.SKELETON_AMBIENT, SoundEvents.SKELETON_HURT, SoundEvents.SKELETON_DEATH);
            case "zombie" -> new Voice(SoundEvents.ZOMBIE_AMBIENT, SoundEvents.ZOMBIE_HURT, SoundEvents.ZOMBIE_DEATH);
            case "husk" -> new Voice(SoundEvents.HUSK_AMBIENT, SoundEvents.HUSK_HURT, SoundEvents.HUSK_DEATH);
            case "zombie_brute" -> new Voice(SoundEvents.ZOMBIE_AMBIENT, SoundEvents.ZOMBIE_HURT, SoundEvents.ZOMBIE_DEATH);
            case "witch" -> new Voice(SoundEvents.WITCH_AMBIENT, SoundEvents.WITCH_HURT, SoundEvents.WITCH_DEATH);
            case "slime" -> new Voice(null, SoundEvents.SLIME_HURT, SoundEvents.SLIME_DEATH);
            case "slime_small" -> new Voice(null, SoundEvents.SLIME_HURT_SMALL, SoundEvents.SLIME_DEATH_SMALL);
            case "spider", "cave_spider", "spider_jockey" -> new Voice(SoundEvents.SPIDER_AMBIENT, SoundEvents.SPIDER_HURT, SoundEvents.SPIDER_DEATH);
            case "creeper" -> new Voice(null, SoundEvents.CREEPER_HURT, SoundEvents.CREEPER_DEATH);
            case "wolf" -> new Voice(SoundEvents.WOLF_AMBIENT, SoundEvents.WOLF_HURT, SoundEvents.WOLF_DEATH);
            default -> VILLAGER;
        };
    }
}
