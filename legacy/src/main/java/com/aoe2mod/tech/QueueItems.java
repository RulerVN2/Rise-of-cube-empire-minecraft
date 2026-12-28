package com.aoe2mod.tech;

import com.aoe2mod.economy.TrainRecipe;
import net.minecraft.network.chat.Component;

/** A building queue item is a unit id ("militia") or a tech ("tech:man_at_arms"). Shared by server/client. */
public final class QueueItems {
    private QueueItems() {}

    public static boolean isTech(String item) { return item.startsWith(Techs.PREFIX); }

    public static Tech tech(String item) { return isTech(item) ? Techs.byId(item.substring(Techs.PREFIX.length())) : null; }

    /** {food, wood, gold, stone, ticks}; null if the item is no longer valid. */
    public static int[] cost(String item) {
        if (isTech(item)) {
            Tech t = tech(item);
            return t == null ? null : new int[]{t.food(), t.wood(), t.gold(), t.stone(), t.ticks()};
        }
        TrainRecipe r = TrainRecipe.byId(item);
        return r == null ? null : new int[]{r.food(), r.wood(), r.gold(), r.stone(), r.ticks()};
    }

    /** Tech display name. */
    public static Component techName(Tech t) {
        if (t.isAge()) return Component.translatable("gui.aoe2.tech.age", Component.translatable("tech.aoe2." + t.id()));
        if (t.isSmith()) return Component.translatable("tech.aoe2." + t.id());
        return Component.translatable("gui.aoe2.tech.upgrade", Component.translatable("entity.aoe2." + t.to()));
    }

    /** Effect description (Blacksmith techs only), null if none. */
    public static Component techDesc(Tech t) {
        return t.isSmith() ? Component.translatable(SmithBonuses.descKey(t.id())) : null;
    }

    public static Component name(String item) {
        Tech t = tech(item);
        if (t != null) return techName(t);
        return com.aoe2mod.unit.UnitNames.of(item, ClientTech.civ);
    }
}
