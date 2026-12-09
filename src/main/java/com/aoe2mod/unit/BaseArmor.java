package com.aoe2mod.unit;

import java.util.Map;

/**
 * Giáp gốc của từng đơn vị: {giáp cận chiến, giáp xuyên}. Số theo trí nhớ, CHƯA kiểm chứng; đơn vị không có trong bảng
 * giữ giáp trang bị cũ cho cả hai loại. Giáp trang bị (Minecraft) chỉ còn là hình dáng: AoeUnitEntity bù trừ để tổng đúng số này.
 * v828: bỏ 83 dòng của đơn vị AoE2 cũ không còn trong mod (chỉ còn đơn vị có trong UnitType).
 */
public final class BaseArmor {
    private static final Map<String, int[]> TABLE = Map.ofEntries(
            Map.entry("swordman", new int[]{0, 1}), Map.entry("axeman", new int[]{0, 1}), Map.entry("field_medic", new int[]{0, 0}), Map.entry("summoner", new int[]{0, 0}),
            Map.entry("militia", new int[]{0, 1}), Map.entry("crossbowman", new int[]{0, 0}),
            Map.entry("hand_cannoneer", new int[]{1, 0}), Map.entry("ashigaru", new int[]{1, 0}),
            Map.entry("mounted_crossbowman", new int[]{0, 0}), Map.entry("knight", new int[]{2, 2}),
            Map.entry("camel_rider", new int[]{0, 0}), Map.entry("raider", new int[]{0, 0}));

    private BaseArmor() {}

    /** {melee, pierce} của đơn vị, hoặc null nếu không có trong bảng. */
    public static int[] of(String unitId) { return TABLE.get(unitId); }
}
