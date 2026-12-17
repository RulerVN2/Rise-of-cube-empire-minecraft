package com.solegendary.reignofnether.entities;

import com.solegendary.reignofnether.alliance.AlliancesServerEvents;
import com.solegendary.reignofnether.unit.interfaces.Unit;
import com.solegendary.reignofnether.unit.units.monsters.AbstractTotem;
import com.solegendary.reignofnether.util.MiscUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** ROCE (Nether): Healing Ward, placed by the Piglin Doctor. Heals allied units in range 5 for 2 HP every second for 20 seconds.
 *  Wards never stack: a unit is healed by at most one ward per second, however many wards cover it. */
public class HealingWard extends AbstractTotem {
    public static final int LIFETIME_SECONDS = 20;
    public static final float RANGE = 5f;
    public static final float HEAL = 2f;
    public static final int MAX_PER_PLAYER = 3;

    /** unit -> game tick it was last healed by any ward (shared by all wards = no stacking). */
    private static final Map<UUID, Long> LAST_HEAL = new HashMap<>();

    public HealingWard(EntityType<? extends Mob> type, Level level) {
        super(type, level);
        this.lifeTimeTicks = LIFETIME_SECONDS * 20;
        this.auraDurationTicks = 130;    // only the ambient sound of AbstractTotem's (empty) aura uses this
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide() || !(level() instanceof ServerLevel sl) || isDeadOrDying()) return;
        if (tickCount % 20 != 0) return;
        long now = sl.getGameTime();
        for (Mob mob : MiscUtil.getEntitiesWithinRange(position(), RANGE, Mob.class, level())) {
            if (!(mob instanceof Unit unit) || mob instanceof AbstractTotem) continue;
            if (!AlliancesServerEvents.isAlliedOrOwned(unit.getOwnerName(), getOwnerName())) continue;
            if (mob.getHealth() >= mob.getMaxHealth() || !mob.isAlive()) continue;
            Long last = LAST_HEAL.get(mob.getUUID());
            if (last != null && now - last < 20) continue;
            LAST_HEAL.put(mob.getUUID(), now);
            mob.heal(HEAL);
            sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, mob.getX(), mob.getY() + 1.0, mob.getZ(), 4, 0.3, 0.4, 0.3, 0.0);
        }
        if (tickCount % 100 == 0) LAST_HEAL.values().removeIf(t -> now - t > 200);
        sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getY() + 1.6, getZ(), 2, 0.2, 0.2, 0.2, 0.0);
    }

    /** For tests: forget who was healed. */
    public static void clearHealLog() { LAST_HEAL.clear(); }
}
