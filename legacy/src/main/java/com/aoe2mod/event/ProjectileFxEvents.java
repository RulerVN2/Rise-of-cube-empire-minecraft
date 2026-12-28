package com.aoe2mod.event;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.entity.AoeUnitEntity;
import com.aoe2mod.entity.SiegeBolt;
import com.aoe2mod.entity.ThrownJavelin;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

/**
 * Trail + impact effects of soldiers' projectiles (arrows, javelins, axes, lead shot). All particles only, no damage change.
 * Trail: the server tracks arrows in flight and sprinkles particles every few ticks (the client has no own entity to draw trails).
 */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID)
public class ProjectileFxEvents {
    private static final List<AbstractArrow> FLYING = new ArrayList<>();

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) return;
        if (event.getEntity() instanceof AbstractArrow a && !(a instanceof SiegeBolt) && a.getOwner() instanceof AoeUnitEntity) {
            if (FLYING.size() < 600) FLYING.add(a);
        }
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || FLYING.isEmpty()) return;
        FLYING.removeIf(a -> {
            if (!a.isAlive() || a.isRemoved() || (a.tickCount > 3 && a.getDeltaMovement().lengthSqr() < 0.01D) || a.tickCount > 100) return true;
            if (!(a.level() instanceof ServerLevel sl) || a.tickCount < 2) return false;
            boolean javelin = a instanceof ThrownJavelin;
            int kind = javelin ? ((ThrownJavelin) a).getKind() : -1;
            Vec3 p = a.position();
            if (kind == 2) {                                              // lead shot: thin smoke trail + sparks
                sl.sendParticles(ParticleTypes.SMOKE, p.x, p.y, p.z, 1, 0.02D, 0.02D, 0.02D, 0.0D);
                if (a.tickCount % 2 == 0) sl.sendParticles(ParticleTypes.CRIT, p.x, p.y, p.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            } else if (javelin) {                                         // javelin / axe: white gust
                if (a.tickCount % 2 == 0) sl.sendParticles(ParticleTypes.CLOUD, p.x, p.y, p.z, 0, 0.0D, 0.0D, 0.0D, 0.0D);
            } else if (a.tickCount % 2 == 0) {                            // arrow: thin light streak
                sl.sendParticles(ParticleTypes.CRIT, p.x, p.y, p.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            }
            return false;
        });
    }

    @SubscribeEvent
    public static void onImpact(ProjectileImpactEvent event) {
        if (!(event.getProjectile() instanceof AbstractArrow a) || a instanceof SiegeBolt) return;
        if (!(a.level() instanceof ServerLevel sl) || !(a.getOwner() instanceof AoeUnitEntity)) return;
        HitResult hit = event.getRayTraceResult();
        Vec3 p = hit.getLocation();
        boolean lead = a instanceof ThrownJavelin tj && tj.getKind() == 2;
        if (hit.getType() == HitResult.Type.BLOCK) {
            BlockPos bp = ((BlockHitResult) hit).getBlockPos();
            BlockState st = sl.getBlockState(bp);
            if (!st.isAir()) sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, st), p.x, p.y, p.z, lead ? 12 : 5, 0.12D, 0.12D, 0.12D, 0.08D);
            if (lead) {
                sl.sendParticles(ParticleTypes.POOF, p.x, p.y, p.z, 4, 0.1D, 0.1D, 0.1D, 0.03D);
                sl.sendParticles(ParticleTypes.FLAME, p.x, p.y, p.z, 3, 0.05D, 0.05D, 0.05D, 0.03D);
                sl.playSound(null, p.x, p.y, p.z, SoundEvents.STONE_HIT, SoundSource.NEUTRAL, 0.7F, 1.4F);
            }
        } else {                                                          // hit a body: blood / small fire + flash
            sl.sendParticles(ParticleTypes.CRIT, p.x, p.y, p.z, lead ? 10 : 6, 0.15D, 0.15D, 0.15D, 0.25D);
            if (lead) {
                sl.sendParticles(ParticleTypes.SMOKE, p.x, p.y, p.z, 5, 0.12D, 0.12D, 0.12D, 0.02D);
                sl.sendParticles(ParticleTypes.FLAME, p.x, p.y, p.z, 3, 0.08D, 0.08D, 0.08D, 0.03D);
            }
        }
    }
}
