package com.aoe2mod.tech;

import com.aoe2mod.economy.AreaKind;

/**
 * Một công nghệ nghiên cứu ở công trình: lên Age (toAge > 0, ở Town Center) hoặc nâng cấp lính (from -> to).
 * minAge: Age tối thiểu của người chơi để nghiên cứu. requires: công nghệ phải có trước (hoặc null).
 */
public record Tech(String id, AreaKind building, int minAge, int food, int wood, int gold, int stone, int ticks,
                   String requires, String from, String to, int toAge) {
    /** v538: không còn lương thực: phần giá food cũ cộng vào gỗ. */
    public Tech {
        wood += food + stone;   // v548: không còn đá
        food = 0;
        stone = 0;
        minAge = 0;             // v791: đã bỏ hệ Age: mọi công nghệ không đòi Age
    }

    public boolean isAge() { return toAge > 0; }

    /** Nâng cấp đổi lính (from -> to), khác với công nghệ cộng chỉ số của Blacksmith. */
    public boolean isUpgrade() { return toAge == 0 && from != null; }

    /** Công nghệ Blacksmith: cộng chỉ số cho lính (xem SmithBonuses). */
    public boolean isSmith() { return toAge == 0 && from == null; }
}
