package com.solegendary.reignofnether.roce;

/** ROCE: picks which of the four armour colour sets (blue / red / green / purple) matches the colour the player actually SEES for a unit.
 *  The colour shown follows the "alliance colours" / "player colours" toggle (PlayerColors.getPlayerDisplayColorHex), so armour must
 *  follow that hex, not the owner's internal player colour id (otherwise a unit drawn blue in alliance mode could wear red armour). Pure Java so JUnit can test it. */
public final class RoceTeamColor {
    private RoceTeamColor() {}

    public enum Set { BLUE, RED, GREEN, PURPLE }

    private static final float[] HUES = {225f, 0f, 120f, 280f};   // degrees, in Set order

    /** false for grey / white / black (no real team colour). */
    public static boolean hasTeamColor(int rgb) {
        int r = (rgb >> 16) & 255, g = (rgb >> 8) & 255, b = rgb & 255;
        int max = Math.max(r, Math.max(g, b)), min = Math.min(r, Math.min(g, b));
        return max != 0 && (max - min) / (float) max >= 0.25f;
    }

    public static Set classify(int rgb) {
        int r = (rgb >> 16) & 255, g = (rgb >> 8) & 255, b = rgb & 255;
        int max = Math.max(r, Math.max(g, b)), min = Math.min(r, Math.min(g, b));
        if (max == 0 || (max - min) / (float) max < 0.25f) return Set.BLUE;   // grey / white / black: plain default set
        float d = max - min, h;
        if (max == r) h = ((g - b) / d) % 6f;
        else if (max == g) h = (b - r) / d + 2f;
        else h = (r - g) / d + 4f;
        h *= 60f;
        if (h < 0) h += 360f;
        Set best = Set.BLUE;
        float bestDist = Float.MAX_VALUE;
        Set[] all = Set.values();
        for (int i = 0; i < all.length; i++) {
            float dist = Math.abs(h - HUES[i]);
            if (dist > 180f) dist = 360f - dist;
            if (dist < bestDist - 0.001f || (Math.abs(dist - bestDist) <= 0.001f && all[i] == Set.GREEN)) { bestDist = dist; best = all[i]; }
        }
        return best;
    }
}
