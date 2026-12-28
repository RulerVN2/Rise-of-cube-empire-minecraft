package com.aoe2mod.tech;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Blacksmith techs: add stats to every soldier in a group (by UnitType tag) of the player who researched them.
 * Scope per AoE2: melee attack line (Forging) for Barracks + Stable; ranged line (Fletching) for every Archery Range soldier
 * EXCEPT Rocket Soldier; archer armour line includes Rocket Soldier. Per-level values are our own Minecraft balance (table below).
 * AoE2 armour splits melee/pierce; Minecraft has one armour stat so they're merged (level 3 +2 because AoE2 gives +2 pierce).
 */
public final class SmithBonuses {
    private SmithBonuses() {}

    /** Tech group. */
    public enum Group { MELEE, RANGED, INF_ARMOR, CAV_ARMOR, ARCHER_ARMOR, BALLISTIC, SIEGE }

    /** A tech's effect: melee damage, projectile damage, range (blocks) and armour. */
    public record Effect(Group group, int tier, double melee, double proj, double range, double armor, double accuracy, Item icon) {}

    public static final Map<String, Effect> EFFECTS = new LinkedHashMap<>();

    private static void add(String id, Group g, int tier, double melee, double proj, double range, double armor, Item icon) {
        EFFECTS.put(id, new Effect(g, tier, melee, proj, range, armor, 0, icon));
    }

    /** University techs for ranged soldiers: more projectile damage and/or accuracy (accuracy = percent less spread). */
    private static void addBallistic(String id, int tier, double proj, double accuracy, Item icon) {
        EFFECTS.put(id, new Effect(Group.BALLISTIC, tier, 0, proj, 0, 0, accuracy, icon));
    }

    static {
        // Human: Blades (melee), Plating (infantry armour), Gunpowder (gun rounds, bows too). Nomad: Honed Axes, Hide Armor, Bolt Tips.
        add("blades", Group.MELEE, 1, 1.0D, 0.5D, 0, 0, Items.IRON_SWORD);
        add("honed_axes", Group.MELEE, 1, 1.0D, 0.5D, 0, 0, Items.DIAMOND_AXE);
        add("plating", Group.INF_ARMOR, 1, 0, 0, 0, 1.0D, Items.IRON_CHESTPLATE);
        add("hide_armor", Group.INF_ARMOR, 1, 0, 0, 0, 1.0D, Items.LEATHER_CHESTPLATE);
        add("bolt_tips", Group.RANGED, 1, 0, 0.5D, 2.0D, 0, Items.SPECTRAL_ARROW);
        add("serrated_bones", Group.MELEE, 1, 1.0D, 0.5D, 0, 0, Items.BONE);          // v838 The Horde
        add("bone_plating", Group.INF_ARMOR, 1, 0, 0, 0, 1.0D, Items.BONE_BLOCK);
        add("bone_arrowheads", Group.RANGED, 1, 0, 0.5D, 2.0D, 0, Items.ARROW);
        add("siege_ordnance", Group.SIEGE, 1, 0, 3.0D, 0, 0, Items.TNT);       // Human: siege rounds +3 damage
        add("heavy_stones", Group.SIEGE, 1, 0, 2.0D, 0, 0, Items.FLINT);                 // v898 Nomad: Mangonel +2 damage
        addBallistic("gunpowder", 1, 0.5D, 0, Items.GUNPOWDER);
        // University: Ballistics (tighter shots, hits moving targets), Chemistry (+damage, Rocket Soldier too)
    }

    public static boolean isSmith(String techId) { return EFFECTS.containsKey(techId); }

    /** Whether units with this tag benefit from the tech group. */
    public static boolean applies(Group g, Set<String> tags) {
        return switch (g) {
            case MELEE -> tags.contains("infantry") || tags.contains("cavalry") || tags.contains("ship_hulk");      // v414: Hulk line benefits from Forging / Iron Casting / Blast Furnace
            case RANGED -> tags.contains("foot_archer") || tags.contains("cavalry_archer") || tags.contains("skirmisher") || tags.contains("ship_ranged");   // v414: Galley line benefits from Fletching / Bodkin / Bracer
            case INF_ARMOR -> tags.contains("infantry");
            case CAV_ARMOR -> tags.contains("cavalry");
            case SIEGE -> tags.contains("siege");
            case ARCHER_ARMOR, BALLISTIC -> tags.contains("foot_archer") || tags.contains("cavalry_archer") || tags.contains("skirmisher")
                    || tags.contains("cannoneer");
            // (v414) archer armour not applied to ships; Ballistics / Chemistry for the Galley line: see total()
        };
    }

    /** A soldier's total bonuses (by tag) when the owner has techs `have`. */
    /** armor = pierce; meleeArmor = melee (AoE2: each armour level +1 melee, +1/+1/+2 pierce). */
    public record Total(double melee, double proj, double range, double armor, double accuracy, double meleeArmor) {
        public static final Total NONE = new Total(0, 0, 0, 0, 0, 0);

        public boolean isNone() { return melee == 0 && proj == 0 && range == 0 && armor == 0 && accuracy == 0; }
    }

    public static Total total(Set<String> have, Set<String> tags) {
        double melee = 0, proj = 0, range = 0, armor = 0, accuracy = 0, meleeArmor = 0;
        for (Map.Entry<String, Effect> e : EFFECTS.entrySet()) {
            boolean shipBallistic = e.getValue().group() == Group.BALLISTIC && tags.contains("ship_ranged");      // v414: Ballistics / Chemistry also apply to the Galley line
            if (!have.contains(e.getKey()) || !(applies(e.getValue().group(), tags) || shipBallistic)) continue;
            Effect f = e.getValue();
            melee += f.melee(); proj += f.proj(); range += f.range(); armor += f.armor(); accuracy += f.accuracy();
            if (f.armor() > 0) meleeArmor += 1.0D;
        }
        if (have.contains("bogsveigar") && (tags.contains("foot_archer") || tags.contains("ship_longship"))) proj += 0.5D;      // Bogsveigar (Vikings): +1 arrow damage (mod scale 0.5)
        return new Total(melee, proj, range, armor, Math.min(0.75D, accuracy), meleeArmor);
    }

    /** Tech icon (item) in the panel; null if not a blacksmith tech. */
    public static Item icon(String techId) {
        Effect e = EFFECTS.get(techId);
        return e == null ? null : e.icon();
    }

    /** Lang key of a blacksmith tech description. */
    public static String descKey(String techId) { return "tech.aoe2." + techId + ".desc"; }
}
