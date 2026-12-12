package com.aoe2mod.tech;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Công nghệ của Blacksmith: cộng chỉ số cho mọi lính thuộc nhóm (theo tag của UnitType) của người chơi đã nghiên cứu.
 * Phạm vi theo AoE2: nhóm tấn công cận chiến (Forging) cho Barracks + Stable; nhóm tầm xa (Fletching) cho mọi lính Archery Range
 * TRỪ Rocket Soldier; nhóm giáp cung thủ cho cả Rocket Soldier. Giá trị theo cấp là cân bằng riêng cho Minecraft (chỉnh ở bảng dưới).
 * Giáp AoE2 chia cận chiến/xuyên; Minecraft chỉ có một chỉ số giáp nên gộp lại (cấp thứ ba +2 vì AoE2 cho +2 giáp xuyên).
 */
public final class SmithBonuses {
    private SmithBonuses() {}

    /** Nhóm công nghệ. */
    public enum Group { MELEE, RANGED, INF_ARMOR, CAV_ARMOR, ARCHER_ARMOR, BALLISTIC, SIEGE }

    /** Hiệu ứng của một công nghệ: sát thương đòn đánh gần, sát thương đạn, tầm bắn (block) và giáp. */
    public record Effect(Group group, int tier, double melee, double proj, double range, double armor, double accuracy, Item icon) {}

    public static final Map<String, Effect> EFFECTS = new LinkedHashMap<>();

    private static void add(String id, Group g, int tier, double melee, double proj, double range, double armor, Item icon) {
        EFFECTS.put(id, new Effect(g, tier, melee, proj, range, armor, 0, icon));
    }

    /** Công nghệ University cho lính bắn xa: thêm sát thương đạn và/hoặc độ chụm (accuracy = phần trăm giảm độ lệch đạn). */
    private static void addBallistic(String id, int tier, double proj, double accuracy, Item icon) {
        EFFECTS.put(id, new Effect(Group.BALLISTIC, tier, 0, proj, 0, 0, accuracy, icon));
    }

    static {
        // Human: Blades (cận chiến), Plating (giáp bộ binh), Gunpowder (đạn súng, kể cả cung nỏ). Nomad: Honed Axes, Hide Armor, Bolt Tips.
        add("blades", Group.MELEE, 1, 1.0D, 0.5D, 0, 0, Items.IRON_SWORD);
        add("honed_axes", Group.MELEE, 1, 1.0D, 0.5D, 0, 0, Items.DIAMOND_AXE);
        add("plating", Group.INF_ARMOR, 1, 0, 0, 0, 1.0D, Items.IRON_CHESTPLATE);
        add("hide_armor", Group.INF_ARMOR, 1, 0, 0, 0, 1.0D, Items.LEATHER_CHESTPLATE);
        add("bolt_tips", Group.RANGED, 1, 0, 0.5D, 2.0D, 0, Items.SPECTRAL_ARROW);
        add("serrated_bones", Group.MELEE, 1, 1.0D, 0.5D, 0, 0, Items.BONE);          // v838 The Horde
        add("bone_plating", Group.INF_ARMOR, 1, 0, 0, 0, 1.0D, Items.BONE_BLOCK);
        add("bone_arrowheads", Group.RANGED, 1, 0, 0.5D, 2.0D, 0, Items.ARROW);
        add("siege_ordnance", Group.SIEGE, 1, 0, 3.0D, 0, 0, Items.TNT);       // Human: đạn công thành +3 sát thương
        add("heavy_stones", Group.SIEGE, 1, 0, 2.0D, 0, 0, Items.FLINT);                 // v898 Nomad: Mangonel +2 sát thương
        add("raiders_hide", Group.ARCHER_ARMOR, 1, 0, 0, 0, 1.0D, Items.LEATHER_HELMET);   // v898 Nomad: Pillager / Mounted Crossbowman +1 giáp
        addBallistic("gunpowder", 1, 0.5D, 0, Items.GUNPOWDER);
        // University: Ballistics (đạn chụm hơn, trúng mục tiêu đang chạy), Chemistry (+sát thương, cả Rocket Soldier)
    }

    public static boolean isSmith(String techId) { return EFFECTS.containsKey(techId); }

    /** Đơn vị có tag này có hưởng nhóm công nghệ không. */
    public static boolean applies(Group g, Set<String> tags) {
        return switch (g) {
            case MELEE -> tags.contains("infantry") || tags.contains("cavalry") || tags.contains("ship_hulk");      // v414: dòng Hulk hưởng Forging / Iron Casting / Blast Furnace
            case RANGED -> tags.contains("foot_archer") || tags.contains("cavalry_archer") || tags.contains("skirmisher") || tags.contains("ship_ranged");   // v414: dòng Galley hưởng Fletching / Bodkin / Bracer
            case INF_ARMOR -> tags.contains("infantry");
            case CAV_ARMOR -> tags.contains("cavalry");
            case SIEGE -> tags.contains("siege");
            case ARCHER_ARMOR, BALLISTIC -> tags.contains("foot_archer") || tags.contains("cavalry_archer") || tags.contains("skirmisher")
                    || tags.contains("cannoneer");
            // (v414) giáp cung thủ không áp cho tàu; Ballistics / Chemistry của dòng Galley: xem total()
        };
    }

    /** Tổng cộng thêm của một lính (theo tag) khi chủ đã có các công nghệ `have`. */
    /** armor = giáp xuyên; meleeArmor = giáp cận chiến (AoE2: mỗi cấp giáp +1 cận chiến, +1/+1/+2 xuyên). */
    public record Total(double melee, double proj, double range, double armor, double accuracy, double meleeArmor) {
        public static final Total NONE = new Total(0, 0, 0, 0, 0, 0);

        public boolean isNone() { return melee == 0 && proj == 0 && range == 0 && armor == 0 && accuracy == 0; }
    }

    public static Total total(Set<String> have, Set<String> tags) {
        double melee = 0, proj = 0, range = 0, armor = 0, accuracy = 0, meleeArmor = 0;
        for (Map.Entry<String, Effect> e : EFFECTS.entrySet()) {
            boolean shipBallistic = e.getValue().group() == Group.BALLISTIC && tags.contains("ship_ranged");      // v414: Ballistics / Chemistry cũng áp cho dòng Galley
            if (!have.contains(e.getKey()) || !(applies(e.getValue().group(), tags) || shipBallistic)) continue;
            Effect f = e.getValue();
            melee += f.melee(); proj += f.proj(); range += f.range(); armor += f.armor(); accuracy += f.accuracy();
            if (f.armor() > 0) meleeArmor += 1.0D;
        }
        if (have.contains("bogsveigar") && (tags.contains("foot_archer") || tags.contains("ship_longship"))) proj += 0.5D;      // Bogsveigar (Vikings): +1 sát thương tên (thang mod 0,5)
        return new Total(melee, proj, range, armor, Math.min(0.75D, accuracy), meleeArmor);
    }

    /** Biểu tượng (vật phẩm) của công nghệ trong bảng; null nếu không phải công nghệ nhà rèn. */
    public static Item icon(String techId) {
        Effect e = EFFECTS.get(techId);
        return e == null ? null : e.icon();
    }

    /** Khóa lang mô tả của công nghệ nhà rèn. */
    public static String descKey(String techId) { return "tech.aoe2." + techId + ".desc"; }
}
