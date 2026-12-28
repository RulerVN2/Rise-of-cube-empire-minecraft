package com.aoe2mod.event;

import com.aoe2mod.entity.AoeUnitEntity;
import com.aoe2mod.entity.TradeCartEntity;
import com.aoe2mod.entity.VillagerUnit;
import com.aoe2mod.entity.WildGameEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * v302: keep units, villagers, trade carts and game inside the map border (even with the lobby border effect off):
 * every half second, anyone outside (or at the edge) is brought back inside and their path stopped.
 */
@Mod.EventBusSubscriber
public final class BorderGuard {
    private BorderGuard() {}

    @SubscribeEvent
    public static void onTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level) || level.getGameTime() % 10L != 0L) return;
        if (com.aoe2mod.game.MatchControl.layout(level.getServer()) == null || level.dimension() != net.minecraft.world.level.Level.OVERWORLD) return;
        WorldBorder wb = level.getWorldBorder();
        double m = 1.5D;
        double x0 = wb.getMinX() + m, x1 = wb.getMaxX() - m, z0 = wb.getMinZ() + m, z1 = wb.getMaxZ() - m;
        for (Entity e : level.getAllEntities()) {
            if (!(e instanceof AoeUnitEntity || e instanceof VillagerUnit || e instanceof TradeCartEntity || e instanceof WildGameEntity)) continue;
            double cx = Mth.clamp(e.getX(), x0, x1), cz = Mth.clamp(e.getZ(), z0, z1);
            if (cx == e.getX() && cz == e.getZ()) continue;
            e.teleportTo(cx, e.getY(), cz);
            if (e instanceof Mob mob) mob.getNavigation().stop();
        }
    }
}
