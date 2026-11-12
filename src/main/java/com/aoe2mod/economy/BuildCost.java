package com.aoe2mod.economy;

import com.aoe2mod.building.Building;
import com.aoe2mod.civ.Civ;
import com.aoe2mod.civ.CivData;
import net.minecraft.world.entity.player.Player;

/** Giá xây công trình sau bonus của civ: Britons (Town Center -50% gỗ), Franks (Castle -15%). Trả {food, wood, gold, stone}. */
public final class BuildCost {
    private BuildCost() {}

    public static int[] of(Building b, String civId) {
        int[] c = {b.food, b.wood, b.gold, b.stone};
        if ("britons".equals(civId) && b.id.equals("town_center")) c[1] = Math.round(c[1] * 0.5F);
        if ("japanese".equals(civId) && (b.id.equals("mill") || b.id.equals("lumber_camp") || b.id.equals("mining_camp"))) c[1] = Math.round(c[1] * 0.5F);   // Japanese: Mill / Lumber Camp / Mining Camp -50%
        if ("franks".equals(civId) && b.id.equals("castle")) for (int i = 0; i < 4; i++) c[i] = Math.round(c[i] * 0.85F);
        return c;
    }

    /** Giá hiển thị phía client: bonus civ của chính mình + bonus đồng đội Vikings (Dock -15%) theo ClientTech. */
    public static int[] client(Building b) {
        int[] c = of(b, com.aoe2mod.tech.ClientTech.civ);
        if (b.id.equals("dock") && com.aoe2mod.tech.ClientTech.team.contains("vikings"))
            for (int i = 0; i < 4; i++) c[i] = Math.round(c[i] * 0.85F);
        return c;
    }

    public static int[] of(Building b, Player p) {
        Civ civ = CivData.getCiv(p);
        int[] c = of(b, civ == null ? "" : civ.id);
        if (b.id.equals("dock") && p instanceof net.minecraft.server.level.ServerPlayer sp && com.aoe2mod.civ.TeamBonus.has(sp.getServer(), sp.getUUID(), "vikings"))
            for (int i = 0; i < 4; i++) c[i] = Math.round(c[i] * 0.85F);       // v419 bonus đồng đội Vikings: Dock rẻ hơn 15%
        return c;
    }
}
