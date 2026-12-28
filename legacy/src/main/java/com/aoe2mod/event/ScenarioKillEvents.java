package com.aoe2mod.event;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.diplomacy.DiplomacyData;
import com.aoe2mod.entity.AoeUnitEntity;
import com.aoe2mod.entity.VillagerUnit;
import com.aoe2mod.game.MatchData;
import com.aoe2mod.game.ScenarioData;
import com.aoe2mod.game.ScenarioState;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.UUID;

/** Count enemies killed per scenario slot: flag kills_<slot> (for the "enemies killed" condition and counting objectives). */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID)
public final class ScenarioKillEvents {
    private ScenarioKillEvents() {}

    /** A player joining mid-match: resend the objective list next beat. */
    @SubscribeEvent
    public static void onLogin(net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent event) { com.aoe2mod.game.ScenarioRuntime.resetObjectiveSync(); }

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        var victim = event.getEntity();
        if (victim.level().isClientSide || !(victim instanceof AoeUnitEntity || victim instanceof VillagerUnit)) return;
        var server = victim.getServer();
        if (server == null || ScenarioData.get(server) == null) return;
        Entity killer = event.getSource().getEntity();
        if (killer == null) return;
        UUID ko = DiplomacyData.ownerOf(killer), vo = DiplomacyData.ownerOf(victim);
        if (ko == null || vo == null || ko.equals(vo) || DiplomacyData.get(server).allied(ko, vo)) return;
        int slot = ScenarioData.slotOfSynthetic(ko);
        if (slot == 0) { int i = MatchData.get(server).slotOf(ko); slot = i >= 0 ? i + 1 : 0; }
        if (slot == 0) return;
        ScenarioState st = ScenarioState.get(server);
        st.flags.merge("kills_" + slot, 1, Integer::sum);
        st.setDirty();
    }
}
