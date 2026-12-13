package com.aoe2mod.unit;

import java.util.HashMap;
import java.util.Map;

/**
 * Bảng cân bằng 3 phe (v540), nguồn số duy nhất cho giá, chỗ ở, máu, tốc độ, sát thương, nhịp đánh, tầm, giáp.
 * v911: sát thương tính như RoN (xem armorPoints / armorFactor bên dưới), không còn bảng Warcraft 3.
 * Thang Minecraft: máu ~ Warcraft 3 / 16, sát thương ~ / 6, nhịp đánh = giây x 20 tick. Số đặt tay + mô phỏng thô, CHƯA cân bằng qua chơi thật.
 * Đơn vị không có trong bảng (dòng AoE2 cũ) giữ cơ chế cũ.
 */
public final class Balance {
    private Balance() {}

    public enum Atk { NORMAL, PIERCE, SIEGE, MAGIC }

    public enum Arm { LIGHT, MEDIUM, HEAVY, FORTIFIED, UNARMORED }

    /**
     * v911: tính sát thương như Reign of Nether. Không còn bảng loại đòn x loại giáp, không còn bonus khắc chế.
     * Sát thương = sát thương gốc x (1 - giáp% kiểu Minecraft) x (1 - kháng tầm xa nếu là đạn); đòn phép bỏ qua giáp.
     * "Loại giáp" cũ chỉ còn dùng để đổi sang điểm giáp Minecraft khi tạo lính.
     */
    public static double armorPoints(Stat s) {
        double base = switch (s.arm()) { case LIGHT, UNARMORED -> 0.0D; case MEDIUM -> 2.0D; case HEAVY -> 6.0D; case FORTIFIED -> 10.0D; };
        return base + 2.0D * s.armor();
    }

    /** Kháng sát thương tầm xa (RANGED_DAMAGE_RESIST của RoN): lính giáp nặng chịu tên tốt hơn. */
    public static double rangedResist(Stat s) {
        return switch (s.arm()) { case HEAVY -> 0.15D; case FORTIFIED -> 0.30D; default -> 0.0D; };
    }

    /** Phần sát thương còn lại sau giáp, đúng công thức vanilla mà RoN dùng (CombatRules.getDamageAfterAbsorb(1, giáp, độ cứng)). */
    public static double armorFactor(double armor, double toughness) {
        return net.minecraft.world.damagesource.CombatRules.getDamageAfterAbsorb(1.0F, (float) Math.max(0.0D, armor), (float) toughness);
    }

    /**
     * gold, wood: giá; pop: chỗ ở; ticks: thời gian luyện; age: đời tối thiểu (0..2);
     * hp, speed (thuộc tính MOVEMENT_SPEED); atk, dmg, cd (tick giữa hai đòn), range (0 = cận chiến); arm, armor (điểm).
     */
    public record Stat(int gold, int wood, int pop, int ticks, int age, double hp, double speed,
                       Atk atk, double dmg, int cd, float range, Arm arm, double armor) {}

    private static final Map<String, Stat> T = new HashMap<>();

    private static void s(String id, int gold, int wood, int pop, int sec, int age, double hp, double speed,
                          Atk atk, double dmg, int cd, float range, Arm arm, double armor) {
        T.put(id, new Stat(gold, wood, pop, sec * 20, age, hp, speed, atk, dmg, cd, range, arm, armor));
    }

    static {
        // ---- Human (Liên Minh): bền, giáp dày, chất lượng; đắt, nhiều chỗ ở
        s("swordman",       150,  20, 2, 20, 0, 30, 0.27, Atk.NORMAL, 2.4, 27, 0,  Arm.HEAVY, 2);
        s("militia",          50, 0, 1, 15, 0, 30, 0.28, Atk.NORMAL, 3.0, 27, 0,  Arm.MEDIUM, 0);   // v786: như RoN (30 HP, 3 sát thương, 0.28 tốc độ); chỉ có khi dân làng được gọi
        s("ashigaru",       215, 45, 3, 26, 1, 32, 0.27, Atk.PIERCE, 4.0, 30, 20, Arm.MEDIUM, 0);    // Musketeer
        s("knight",         240, 60, 4, 30, 2, 46, 0.32, Atk.NORMAL, 4.6, 28, 0,  Arm.HEAVY, 4);     // Cavalry
        s("rocket_soldier", 180, 80, 3, 30, 2, 22, 0.26, Atk.SIEGE,  7.5, 70, 26, Arm.MEDIUM, 0);    // Rocket Soldier (Blunderbuss MusketMod)
        s("field_medic", 135, 10, 2, 28, 2, 22, 0.25, Atk.MAGIC,  1.6, 40, 0,  Arm.UNARMORED, 0);
        s("iron_golem", 250, 50, 4, 45, 2, 120, 0.22, Atk.NORMAL, 10.0, 50, 0,  Arm.HEAVY, 0);   // v817: như RoN (120 HP, 10 sát thương, 0.4 đòn/giây, tốc độ 0.22, không giáp)
        // ---- Nomad (Du mục): nhanh, bắn xa, giáp mỏng; rẻ hơn, nhiều gỗ hơn
        s("axeman",         130, 20, 2, 24, 0, 29, 0.28, Atk.NORMAL, 2.6, 26, 0,  Arm.MEDIUM, 1);
        s("raider", 125, 15, 2, 20, 0, 24, 0.32, Atk.NORMAL, 2.3, 24, 0,  Arm.LIGHT, 1);
        s("pillager", 100, 80, 2, 32, 1, 19, 0.27, Atk.PIERCE, 3.4, 30, 22, Arm.MEDIUM, 0);
        s("mounted_crossbowman", 150, 40, 3, 28, 1, 26, 0.32, Atk.PIERCE, 2.9, 30, 20, Arm.MEDIUM, 0);
        s("wizard",         160, 40, 3, 32, 0, 28, 0.26, Atk.MAGIC,  3.2, 50, 20, Arm.UNARMORED, 0);   // v795: Villager caster (Academy): ranged magic, strong against heavy armour
        s("windcaller",     170, 50, 3, 35, 0, 32, 0.28, Atk.MAGIC,  3.6, 60, 22, Arm.UNARMORED, 0);   // v793: RoN Windcaller (illusioner-style caster): slow magic bolts that push the target back
        s("evoker",       200, 60, 3, 35, 0, 40, 0.25, Atk.MAGIC,  3.0, 160, 10, Arm.UNARMORED, 0);   // v814: pure RoN Evoker (Shaman Hut): 40 HP, fangs line (range 10) / circle (close), 8 s cycle as RoN; no healing
        // ---- The Horde: bầy rẻ, máu thấp, 1 chỗ ở; Zombie Brute là lính chịu đòn
        s("zombie",          75, 0, 1, 18, 0, 13, 0.25, Atk.NORMAL, 1.3, 22, 0,  Arm.MEDIUM, 0);   // Horde tier 1 (Barracks), vanilla Zombie
        s("drowned",         75, 0, 1, 18, 0, 13, 0.25, Atk.NORMAL, 1.3, 22, 0,  Arm.MEDIUM, 0);   // v815 RoN Drowned (= Zombie stats; Drowned research)
        s("zoglin",         120, 20, 2, 25, 0, 26, 0.33, Atk.NORMAL, 3.0, 29, 0,  Arm.MEDIUM, 0);   // v815 RoN Zoglin (100 food + 40 ore), Graveyard
        s("silverfish",      25, 0, 0, 1, 0, 3.3, 0.25, Atk.NORMAL, 0.9, 26, 0, Arm.LIGHT, 0);     // v815 RoN Silverfish (spawned by the Silverfish research, 10 s life)
        s("husk",            80, 10, 1, 18, 1, 16, 0.26, Atk.NORMAL, 1.5, 22, 0,  Arm.HEAVY, 0);
        s("skeleton_archer", 50, 45, 1, 18, 0, 11, 0.28, Atk.PIERCE, 2.0, 28, 20, Arm.MEDIUM, 0);
        s("stray",           50, 45, 1, 18, 1, 13, 0.28, Atk.PIERCE, 1.8, 28, 20, Arm.MEDIUM, 0);   // v632: Skeleton lạnh, đạn làm chậm (StrayEvents), mở từ Age 1
        s("stray_goat",      90, 45, 2, 28, 1, 20, 0.33, Atk.PIERCE, 1.8, 28, 20, Arm.MEDIUM, 0);   // v792: Stray on a goat: faster, sturdier Stray (same slowing arrows); opens after the Strays research
        s("zombie_brute",   160, 40, 3, 35, 1, 40, 0.22, Atk.NORMAL, 3.6, 36, 0,  Arm.HEAVY, 2);
        s("boomhand_gunner", 320, 110, 4, 45, 1, 42, 0.27, Atk.SIEGE, 2.3, 90, 10, Arm.HEAVY, 1);   // v820 Villager Castle (max 3): 5 fire-charge pellets per blast (dmg is per pellet, x1.9 point-blank to x0.3 at 9 blocks), x2.2 shot damage vs buildings from ~13 blocks
        s("bonecrack_crawler", 190, 50, 3, 32, 1, 34, 0.35, Atk.NORMAL, 4.2, 22, 0,  Arm.LIGHT, 0);    // v818 Stronghold (max 4): fast flanker, Scream slows enemies around it
        s("flittermass_swarm", 180, 60, 4, 40, 1, 45, 0.24, Atk.NORMAL, 2.4, 16, 0,  Arm.MEDIUM, 0);   // v818 Stronghold (max 2): fast bites that heal it (Siphon), Bat Swarm withers an area
        s("witch",           150, 70, 3, 35, 0, 40, 0.25, Atk.MAGIC,  1.8, 32, 8, Arm.UNARMORED, 0);   // v804 như RoN: 90 thức ăn+90 gỗ+90 quặng, 35 s, dân số 3, 40 máu, tầm ném 8, kháng phép 60%
        // quái thu phục (Swamp Nest): xem game/HordeMonsters
        s("slime", 110, 50, 2, 25, 0, 50, 0.25, Atk.NORMAL, 4.0, 40, 0,  Arm.MEDIUM, 0);   // v823 RoN SlimeUnit: size 2 = 50 HP, 2 damage per size every 2 s (sizes 1..6: 15 / 50 / 90 / 135 / 180 / 225 HP)     // chết thì tách 3 Slime nhỏ
        s("slime_small",      0,  0, 0, 1,  0, 15, 0.25, Atk.NORMAL, 2.0, 40, 0,  Arm.LIGHT, 0);      // v823 RoN size 1 Slime: 15 HP, 2 damage; no housing      // không luyện được, không tính chỗ ở
        s("spider",         110, 20, 2, 25, 0, 22, 0.33, Atk.NORMAL, 2.2, 22, 0,  Arm.LIGHT, 1);      // nhanh, quấy rối
        s("elf_warden",     120, 20, 2, 20, 1, 26, 0.28, Atk.NORMAL, 2.3, 26, 0,  Arm.MEDIUM, 1);   // Elves: bộ binh rừng (bản xem trước, chưa có phe)
        s("elf_ranger",     110, 30, 2, 22, 1, 17, 0.28, Atk.PIERCE, 2.2, 28, 22, Arm.LIGHT, 0);    // Elves: cung thủ rừng (bản xem trước)
        s("wolf",            60, 0, 1, 15, 0, 12, 0.40, Atk.NORMAL, 1.2, 20, 0,  Arm.UNARMORED, 0);   // Human tier 1 (Barracks): dò đường, rất nhanh, sát thương nhỏ
        s("gyrodyne",       180, 70, 3, 36, 2, 34, 0.30, Atk.PIERCE, 2.6, 18, 18, Arm.LIGHT, 0);   // Human không quân (Siege Workshop): lơ lửng 4.5 block, chỉ lính tầm xa đánh được
        s("airship",        200, 120, 4, 50, 2, 60, 0.14, Atk.NORMAL, 9.0, 60, 0,  Arm.LIGHT, 0);   // Illager không quân (Siege Workshop): bay chậm, thả TNT (chỉ sát thương, không phá khối), Pillager bắn tự vệ
        // v618: Nether (bản khung, chưa có công trình luyện)
        s("piglin_grunt", 75, 15, 1, 15, 0, 22, 0.27, Atk.NORMAL, 2.2, 24, 0, Arm.MEDIUM, 0);
        s("piglin_headhunter", 90, 60, 2, 25, 0, 16, 0.28, Atk.PIERCE, 2.6, 26, 14, Arm.LIGHT, 0);
        s("piglin_marksman", 110, 60, 1, 22, 1, 15, 0.27, Atk.PIERCE, 3.2, 30, 22, Arm.LIGHT, 0);
        s("piglin_brute", 150, 30, 2, 25, 1, 46, 0.26, Atk.NORMAL, 4.3, 34, 0, Arm.HEAVY, 2);
        s("llama",          150, 40, 2, 28, 2, 28, 0.30, Atk.PIERCE, 3.0, 34, 14, Arm.LIGHT, 0);   // v679: Villager Stable, khạc nhổ tầm trung
        s("camel_rider",    190, 50, 3, 30, 2, 42, 0.31, Atk.NORMAL, 4.2, 28, 0,  Arm.HEAVY, 2);   // v679: Illager Stable, Vindicator cưỡi Camel
        s("bat",             50, 0, 1, 15, 0, 10, 0.28, Atk.NORMAL, 0.0, 40, 0, Arm.UNARMORED, 0);   // v914 RoN Bat: 10 HP, 50 food, 15 s, 1 pop, flying scout that does not fight
        s("baby_hoglin",     50, 0, 1, 15, 0, 9, 0.33, Atk.NORMAL, 0.5, 40, 0, Arm.LIGHT, 0);     // v815 RoN Baby Hoglin: scout from the Central Portal
        s("witherborn",       0, 0, 5, 30, 0, 51, 0.28, Atk.NORMAL, 10.0, 24, 0, Arm.MEDIUM, 0);   // v815 RoN Witherborn (hero, free, max 1), hits wither the target
        s("hoglin", 150, 25, 3, 35, 1, 32, 0.34, Atk.NORMAL, 3.0, 26, 0, Arm.MEDIUM, 1);
        s("wither_skeleton", 190, 30, 3, 40, 2, 34, 0.28, Atk.NORMAL, 3.8, 28, 0, Arm.MEDIUM, 1);
        s("blaze", 140, 40, 2, 30, 2, 24, 0.28, Atk.MAGIC, 3.0, 26, 16, Arm.UNARMORED, 0);
        s("ghast", 260, 75, 4, 60, 3, 50, 0.16, Atk.MAGIC, 7.0, 60, 24, Arm.LIGHT, 0);
        s("marauder", 240, 70, 4, 40, 2, 140, 0.28, Atk.NORMAL, 7.0, 50, 0, Arm.HEAVY, 0);   // v823 RoN Marauder: 140 HP, 7 damage every 2.5 s, every third hit +3, knockback and 2 s stun (Cleaving Flails spreads it)       // RoN Marauder (140 hp, 7 dmg, 0.4 attacks/s), scaled like the other Nether units
        s("strider", 50, 0, 1, 15, 0, 30, 0.32, Atk.NORMAL, 0.5, 40, 0, Arm.LIGHT, 0);          // RoN Strider: cheap fast scout, walks on lava
        s("magma_cube", 130, 60, 2, 25, 2, 50, 0.25, Atk.NORMAL, 4.0, 40, 0, Arm.HEAVY, 0);   // v823 RoN MagmaCubeUnit (a SlimeUnit): same sizes / HP / damage as the Slime; sets targets on fire, burns melee attackers, immune to fire
        s("phantom",         85, 15, 1, 16, 1, 14, 0.38, Atk.NORMAL, 2.0, 20, 0,  Arm.LIGHT, 0);   // Horde không quân (Crypt): lao xuống đánh cận chiến, chỉ lính tầm xa đánh được
        s("cave_spider", 80, 20, 2, 25, 1, 17, 0.33, Atk.NORMAL, 1.5, 22, 0,  Arm.LIGHT, 0);      // + độc 3 giây mỗi đòn
        s("creeper", 160, 0, 2, 35, 1, 20, 0.27, Atk.SIEGE,  0.5, 30, 0,  Arm.HEAVY, 0);      // áp sát thì châm ngòi 1,5 giây rồi nổ (HordeMonsters)
        // ---- công thành (chiến đấu giữ cơ chế máy công thành riêng; bảng này lo giá / chỗ ở / đời)
        s("bombard_cannon", 220, 70, 3, 45, 2, 44, 0.20, Atk.SIEGE, 12.0, 90, 28, Arm.FORTIFIED, 2);   // Human Cannon
        s("battering_ram",  260, 120, 4, 60, 2, 80, 0.25, Atk.SIEGE,  0.0, 100, 0, Arm.FORTIFIED, 3);   // Nomad Rhino Ram
        s("ravager",        350, 60, 5, 60, 2, 110, 0.25, Atk.NORMAL, 4.0, 33, 0, Arm.MEDIUM, 1);        // v909 RoN Ravager (250 HP, 7 dmg, 0.6 attacks/s, 400f+50w+150ore, 60 s, 7 pop) scaled to this mod
        s("corpse_wagon",   150, 70, 3, 40, 1, 30, 0.17, Atk.SIEGE,  8.0, 110, 22, Arm.FORTIFIED, 1);  // Horde: ném đầu zombie (nổ nhỏ + độc), Age 2
        s("gilded_tusker",  230, 100, 3, 45, 2, 40, 0.2, Atk.SIEGE,  14.0, 90, 26, Arm.MEDIUM, 0);   // v797: Nether ballista (Stormbolt Ballista, Piglin version): direct-fire bolts at units and buildings
        s("nordic_troops",  200, 60, 3, 36, 2, 40, 0.28, Atk.NORMAL, 3.4, 26, 0, Arm.MEDIUM, 2);   // v907 Illager Woodland Mansion (unlimited): javelin 6 dmg every 20 s, then axe
        s("war_bear",       300, 120, 5, 50, 2, 220, 0.3, Atk.NORMAL, 14.0, 60, 0, Arm.HEAVY, 2);   // v904 Illager Woodland Mansion (max 5): paw swipe hits every foe in a 2.5-block arc for huge damage and stuns 1.5 s
        s("lava_tank",      260, 110, 4, 55, 2, 80, 0.2, Atk.MAGIC, 1.2, 12, 6, Arm.HEAVY, 2);   // v827: Nether flame tank: short-range fire cone (hits every foe in it, sets them on fire)
        s("mangonel",       190, 70, 3, 43, 2, 19, 0.36, Atk.SIEGE,  9.7, 66, 28, Arm.MEDIUM, 0);     // Nomad Mounted Catapult
    }

    public static Stat of(String id) { return T.get(id); }

    /** Hệ số sát thương cận chiến lên công trình (mặc định 1): Raider cầm đuốc cướp phá x2,5. */
    public static double buildingMult(String id) {
        return switch (id) { case "raider" -> 2.5D; case "zombie_brute" -> 1.5D; default -> 1.0D; };
    }

    /** Nhịp bắn (tick) của đơn vị: theo bảng nếu có, không thì theo UnitType. */
    public static int interval(UnitType t) {
        Stat s = T.get(t.id);
        return s != null && s.range() > 0 && !t.isSiege() ? s.cd() : t.shootInterval;
    }

    /** Tầm bắn (block): theo bảng nếu có, không thì theo UnitType. */
    public static float range(UnitType t) {
        Stat s = T.get(t.id);
        return s != null && s.range() > 0 && !t.isSiege() ? s.range() : t.range();
    }

    /** Sát thương mỗi đòn mong muốn (đã chia sẵn cho vận tốc đạn ở CombatEvents) hoặc -1 nếu không theo bảng. */
    public static double damage(UnitType t) {
        Stat s = T.get(t.id);
        return s != null && !t.isSiege() ? s.dmg() : -1.0D;
    }

    public static Atk atkOf(UnitType t, boolean projectile) {
        Stat s = T.get(t.id);
        return s != null ? s.atk() : projectile ? Atk.PIERCE : Atk.NORMAL;
    }

    public static boolean has(String id) { return T.containsKey(id); }

    /** Giá dân làng theo phe (mọi phe 50 vàng). */
    public static int villagerGold(String civId) {
        return 50;   // v674: mọi phe đều 50 vàng
    }

    /** Loại giáp của dân làng: Vừa (như Peasant / Wisp). */
    public static final Arm VILLAGER_ARM = Arm.MEDIUM;
}
