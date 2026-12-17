package com.solegendary.reignofnether.roce;

import com.solegendary.reignofnether.unit.units.piglins.GyrodyneUnit;
import com.solegendary.reignofnether.unit.units.villagers.AshigaruUnit;
import com.solegendary.reignofnether.unit.units.villagers.RocketSoldierUnit;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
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

/** ROCE v941 / v954 (ported from the old mod): cosmetic shot effects for the Villager Musketeer (amber), the Nether Gyrodyne (cyan) and the
 *  Villager Rocket Soldier (ember): muzzle flash, a particle trail along the projectile and an impact burst. Damage, cooldown and the
 *  projectile itself are untouched. Server side only (particles are sent to the clients); the round / streak sprites are drawn by the client
 *  renderers (GunArrowRenderer, RocketShellRenderer). */
@Mod.EventBusSubscriber(modid = "reignofnether")
public final class RoceVolleyFx {
    private RoceVolleyFx() {}

    private static final DustParticleOptions AMBER = new DustParticleOptions(new Vector3f(1f, .64f, .15f), 1.25f);
    private static final DustParticleOptions SKY = new DustParticleOptions(new Vector3f(.25f, .91f, 1f), .98f);
    private static final DustParticleOptions EMBER = new DustParticleOptions(new Vector3f(1f, .29f, .07f), 1.07f);

    /** value: 1 = Musketeer (amber), 2 = Gyrodyne (cyan), 3 = Rocket Soldier (ember) */
    private static final Map<Projectile, Integer> TRACKED = new IdentityHashMap<>();

    /** shot style of a shooter (also used by the client sprite renderers): 0 = none */
    public static int styleOf(Entity shooter) {
        if (shooter instanceof AshigaruUnit) return 1;
        if (shooter instanceof GyrodyneUnit) return 2;
        if (shooter instanceof RocketSoldierUnit) return 3;
        return 0;
    }

    private static DustParticleOptions dust(int style) { return style == 2 ? SKY : style == 3 ? EMBER : AMBER; }

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent evt) {
        if (evt.getLevel().isClientSide() || !(evt.getEntity() instanceof Projectile p) || !(evt.getLevel() instanceof ServerLevel sl)) return;
        int style = styleOf(p.getOwner());
        if (style == 0 || TRACKED.size() > 400) return;
        TRACKED.put(p, style);
        flash(sl, p.position(), style);
    }

    private static void flash(ServerLevel sl, Vec3 p, int style) {
        if (style == 3) {
            sl.sendParticles(EMBER, p.x, p.y, p.z, 4, .045, .045, .045, .01);
            sl.sendParticles(ParticleTypes.SMOKE, p.x, p.y, p.z, 3, .065, .065, .065, .018);
            return;
        }
        boolean air = style == 2;
        sl.sendParticles(dust(style), p.x, p.y, p.z, air ? 3 : 5, .07, .055, .07, .01);
        sl.sendParticles(air ? ParticleTypes.ELECTRIC_SPARK : ParticleTypes.FLAME, p.x, p.y, p.z, air ? 3 : 4, .06, .05, .06, .035);
        if (!air) sl.sendParticles(ParticleTypes.SMOKE, p.x, p.y, p.z, 4, .11, .08, .11, .022);
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ServerTickEvent evt) {
        if (evt.phase != TickEvent.Phase.END || TRACKED.isEmpty()) return;
        List<Projectile> done = new ArrayList<>();
        for (Iterator<Map.Entry<Projectile, Integer>> it = TRACKED.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<Projectile, Integer> e = it.next();
            Projectile a = e.getKey();
            if (a.isRemoved() || !a.isAlive() || a.onGround() || a.tickCount > 100 || a.getDeltaMovement().lengthSqr() < 0.01 || !(a.level() instanceof ServerLevel sl)) {   // stuck or old projectiles stop emitting
                done.add(a);
                continue;
            }
            Vec3 p = a.position();
            sl.sendParticles(dust(e.getValue()), p.x, p.y, p.z, 1, 0, 0, 0, 0);
        }
        done.forEach(TRACKED::remove);
    }

    @SubscribeEvent
    public static void onImpact(ProjectileImpactEvent evt) {
        if (!(evt.getProjectile() instanceof Projectile a) || !(a.level() instanceof ServerLevel sl)) return;
        Integer style = TRACKED.get(a);
        if (style == null) return;
        Vec3 p = evt.getRayTraceResult().getLocation();
        boolean air = style == 2;
        sl.sendParticles(dust(style), p.x, p.y, p.z, air ? 3 : 5, .1, .1, .1, .015);
        sl.sendParticles(air ? ParticleTypes.ELECTRIC_SPARK : ParticleTypes.CRIT, p.x, p.y, p.z, 4, .08, .08, .08, .075);
    }
}
