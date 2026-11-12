package com.aoe2mod.unit;

import java.util.Map;

/**
 * Giáp chống sát thương khắc chế (bonus) - v409. Trong AoE2 phần bonus bị giảm bởi giáp riêng (vd. Cataphract chống giáo).
 * Giá trị = tỉ lệ phần bonus bị loại bỏ (0 = không giảm, 1 = miễn nhiễm bonus). Dùng tỉ lệ vì bonus của mod là hệ số nhân, không phải số điểm AoE2.
 * Số theo trí nhớ, CHƯA kiểm chứng. Nguồn: "spear" (Spearman/Pikeman/Halberdier), "camel", "other".
 */
public final class BonusArmor {
    private static final Map<String, Map<String, Float>> TABLE = Map.of(
            "cataphract", Map.of("spear", 0.75F, "camel", 0.75F),
            "elite_cataphract", Map.of("spear", 0.90F, "camel", 0.90F));

    private BonusArmor() {}

    /** Tỉ lệ phần bonus bị giảm khi đơn vị {@code unitId} bị đánh bởi nguồn {@code cls}. */
    public static float resist(String unitId, String cls) {
        Map<String, Float> m = TABLE.get(unitId);
        return m == null ? 0.0F : m.getOrDefault(cls, 0.0F);
    }
}
