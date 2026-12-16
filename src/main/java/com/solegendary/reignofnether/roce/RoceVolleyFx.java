package com.solegendary.reignofnether.roce;

import com.solegendary.reignofnether.unit.units.piglins.GyrodyneUnit;
import com.solegendary.reignofnether.unit.units.villagers.AshigaruUnit;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/** ROCE v941 (ported from the old mod): purely cosmetic shot effects for the Villager Musketeer (amber) and the Nether Gyrodyne (cyan):
 *  muzzle flash, a particle trail along the arrow and an impact burst. Damage, cooldown and the projectile itself are untouched.
 *  Server side only (particles are sent to the clients), so no client renderer or new entity data is needed. */
@Mod.EventBusSubscriber(modid = "reignofnether")
public final class RoceVolleyFx {
    private RoceVolleyFx() {}

    private static final DustParticleOptions AMBER = new DustParticleOptions(new Vector3f(1f, .64f, .15f), 1.25f);
    private static final DustParticleOptions SKY = new DustParticleOptions(new Vector3f(.25f, .91f, 1f), .98f);

    private static final Map<AbstractArrow, Boolean> TRACKED = new IdentityHashMap<>();   // value: true = Gyrodyne (cyan)

    private static Boolean styleOf(Entity shooter) {
        if (shooter instanceof AshigaruUnit) return Boolean.FALSE;
        if (shooter instanceof GyrodyneUnit) return Boolean.TRUE;
        return null;
    }

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent evt) {
        if (evt.getLevel().isClientSide() || !(evt.getEntity() instanceof AbstractArrow arrow) || !(evt.getLevel() instanceof ServerLevel sl)) return;
        Boolean air = styleOf(arrow.getOwner());
        if (air == null || TRACKED.size() > 400) return;
        TRACKED.put(arrow, air);
        Vec3 p = arrow.position();
        flash(sl, p, air);
    }

    private static void flash(ServerLevel sl, Vec3 p, boolean air) {
        sl.sendParticles(air ? SKY : AMBER, p.x, p.y, p.z, air ? 3 : 5, .07, .055, .07, .01);
        sl.sendParticles(air ? ParticleTypes.ELECTRIC_SPARK : ParticleTypes.FLAME, p.x, p.y, p.z, air ? 3 : 4, .06, .05, .06, .035);
        if (!air) sl.sendParticles(ParticleTypes.SMOKE, p.x, p.y, p.z, 4, .11, .08, .11, .022);
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ServerTickEvent evt) {
        if (evt.phase != TickEvent.Phase.END || TRACKED.isEmpty()) return;
        List<AbstractArrow> done = new ArrayList<>();
        for (Iterator<Map.Entry<AbstractArrow, Boolean>> it = TRACKED.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<AbstractArrow, Boolean> e = it.next();
            AbstractArrow a = e.getKey();
            if (a.isRemoved() || !a.isAlive() || a.onGround() || a.tickCount > 100 || a.getDeltaMovement().lengthSqr() < 0.01 || !(a.level() instanceof ServerLevel sl)) {   // stuck or old arrows stop emitting
                done.add(a);
                continue;
            }
            Vec3 p = a.position();
            sl.sendParticles(e.getValue() ? SKY : AMBER, p.x, p.y, p.z, 1, 0, 0, 0, 0);
        }
        done.forEach(TRACKED::remove);
    }

    @SubscribeEvent
    public static void onImpact(ProjectileImpactEvent evt) {
        if (!(evt.getProjectile() instanceof AbstractArrow a) || !(a.level() instanceof ServerLevel sl)) return;
        Boolean air = TRACKED.get(a);
        if (air == null) return;
        Vec3 p = evt.getRayTraceResult().getLocation();
        sl.sendParticles(air ? SKY : AMBER, p.x, p.y, p.z, air ? 3 : 5, .1, .1, .1, .015);
        sl.sendParticles(air ? ParticleTypes.ELECTRIC_SPARK : ParticleTypes.CRIT, p.x, p.y, p.z, 4, .08, .08, .08, .075);
    }
}
