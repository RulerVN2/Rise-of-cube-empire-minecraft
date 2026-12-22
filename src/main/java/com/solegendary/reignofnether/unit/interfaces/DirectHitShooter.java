package com.solegendary.reignofnether.unit.interfaces;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** A unit whose RoceShell deals the unit's attack damage to the enemy it strikes head-on, instead of the few points of its small blast.
 *  The struck unit is left out of that blast (BuildingServerEvents.onExplosion), everyone else near it still takes splash damage. */
public interface DirectHitShooter extends AttackerUnit {
    /** the unit being struck while its shell explodes, otherwise null */
    @Nullable LivingEntity getDirectHit();
    void setDirectHit(@Nullable LivingEntity victim);

    /** where to aim so a shell of this speed (blocks per tick) meets a walking target */
    default Vec3 leadTarget(LivingEntity target, double speed) {
        double ticks = Math.min(20, ((LivingEntity) this).distanceTo(target) / speed);
        return new Vec3(target.getX() + (target.getX() - target.xo) * ticks, target.getY(0.4), target.getZ() + (target.getZ() - target.zo) * ticks);
    }
}
