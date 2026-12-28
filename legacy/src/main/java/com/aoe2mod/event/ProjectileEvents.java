package com.aoe2mod.event;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.economy.AreaRegistry;
import com.aoe2mod.entity.AoeUnitEntity;
import com.aoe2mod.entity.SiegeBoulder;
import com.aoe2mod.entity.SiegeBolt;
import com.aoe2mod.entity.ThrownJavelin;
import com.aoe2mod.entity.TowerArrow;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Soldiers' arrows, javelins, catapult shots and tower arrows fly through leaves and logs (not blocked by forests like normal Minecraft).
 * Building blocks (wooden walls, roofs...) still stop projectiles.
 */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID)
public class ProjectileEvents {
    /**
     * v735 (like RoN AbstractArrowMixin: arrows don't stick in the firing building's blocks): arrows fly through blocks the impact event ignored, but
     * stopping INSIDE such a block vanilla treats as "stuck in ground" and freezes. Call after super.tick(): release the arrow and push it one step on.
     */
    public static void freeIfStuckInPassable(net.minecraft.world.entity.projectile.AbstractArrow a, @javax.annotation.Nullable net.minecraft.world.phys.AABB originBox) {
        if (!a.isNoPhysics() && stuckFlag(a)) {
            net.minecraft.world.phys.Vec3 v = a.getDeltaMovement();
            if (v.lengthSqr() < 0.01D) return;
            net.minecraft.core.BlockPos bp = a.blockPosition();
            net.minecraft.world.level.block.state.BlockState st = a.level().getBlockState(bp);
            boolean pass = originBox != null && originBox.contains(a.position());
            if (!pass && (st.is(BlockTags.LEAVES) || st.is(BlockTags.LOGS))) pass = a.level().isClientSide || !AreaRegistry.isInsideBuilding(a.level(), bp);
            if (!pass) return;
            setStuck(a, false);
            a.setPos(a.getX() + v.x, a.getY() + v.y, a.getZ() + v.z);
            a.setDeltaMovement(v.scale(0.99D).add(0.0D, -0.05D, 0.0D));
        }
    }
    private static boolean stuckFlag(net.minecraft.world.entity.projectile.AbstractArrow a) { return ((StuckAccess) a).aoe2$inGround(); }
    private static void setStuck(net.minecraft.world.entity.projectile.AbstractArrow a, boolean v) { ((StuckAccess) a).aoe2$setInGround(v); }
    /** Bridge to AbstractArrow's protected `inGround` field (implemented by UnitArrow / TowerArrow). */
    public interface StuckAccess { boolean aoe2$inGround(); void aoe2$setInGround(boolean v); }

    @SubscribeEvent
    public static void onImpact(ProjectileImpactEvent event) {
        if (event.getRayTraceResult() instanceof net.minecraft.world.phys.EntityHitResult eh) {          // v453 / v907 (like RoN UnitServerEvents.onProjectileHit): soldiers' projectiles pass through own and allied troops unless it is the target
            Projectile pr = event.getProjectile();
            if (pr.level().isClientSide || pr instanceof SiegeBoulder) return;
            net.minecraft.world.entity.Entity own = pr.getOwner(), tg = eh.getEntity();
            if (own == null || own == tg) return;
            boolean unitShot = pr instanceof AbstractArrow || pr instanceof ThrownJavelin || pr instanceof SiegeBolt || own instanceof AoeUnitEntity;      // v907: every soldier projectile type (fireballs, potions, bombs...) not just arrows / javelins
            if (!unitShot) return;
            java.util.UUID a1 = com.aoe2mod.diplomacy.DiplomacyData.ownerOf(own), b1 = com.aoe2mod.diplomacy.DiplomacyData.ownerOf(tg);
            if (a1 == null || b1 == null) return;
            if (own instanceof net.minecraft.world.entity.Mob m && m.getTarget() == tg) return;            // RoN: only hits an ally when aimed at them
            if (a1.equals(b1) || com.aoe2mod.diplomacy.DiplomacyData.alliedTo(own, a1, tg)) {
                event.setImpactResult(ProjectileImpactEvent.ImpactResult.SKIP_ENTITY);
                event.setCanceled(true);
            }
            return;
        }
        if (!(event.getRayTraceResult() instanceof BlockHitResult hit)) return;
        Projectile p = event.getProjectile();
        if (p instanceof TowerArrow ta && ta.originBox != null && ta.originBox.contains(hit.getLocation())) {      // v287: an arrow just leaving the firing building: doesn't collide with it
            event.setCanceled(true);
            return;
        }
        if (p instanceof com.aoe2mod.entity.UnitArrow ua && ua.originBox != null && ua.originBox.contains(hit.getLocation())) {   // v735: soldiers garrisoned / standing on a building shoot through their own building
            event.setCanceled(true);
            return;
        }
        if (p instanceof ThrownJavelin tj && tj.originBox != null && tj.originBox.contains(hit.getLocation())) {      // v907: javelins thrown from inside / atop own building pass through it too
            event.setImpactResult(ProjectileImpactEvent.ImpactResult.SKIP_ENTITY);
            event.setCanceled(true);
            return;
        }
        if (!p.level().isClientSide && p.getOwner() instanceof AoeUnitEntity shooter && !(p instanceof SiegeBoulder)) {      // v907 (like RoN: shots from inside a building don't hit it): every soldier projectile (fireballs, potions, bombs...) passes the building the shooter is in / on
            var box = com.aoe2mod.economy.AreaRegistry.boxAround(p.level(), shooter.position(), 1.0D);
            if (box != null && box.contains(hit.getLocation())) {
                event.setImpactResult(ProjectileImpactEvent.ImpactResult.SKIP_ENTITY);
                event.setCanceled(true);
                return;
            }
        }
        boolean ours = p instanceof SiegeBoulder || p instanceof SiegeBolt || p instanceof ThrownJavelin || p instanceof TowerArrow
                || p instanceof com.aoe2mod.entity.UnitArrow || (p instanceof AbstractArrow && p.getOwner() instanceof AoeUnitEntity);      // v735: UnitArrow is always the mod's arrow (the owner may have died midway)
        if (!ours) return;
        BlockState st = p.level().getBlockState(hit.getBlockPos());
        if (!st.is(BlockTags.LEAVES) && !st.is(BlockTags.LOGS)) return;
        if (AreaRegistry.isInsideBuilding(p.level(), hit.getBlockPos())) return;           // the building's wood still blocks
        event.setCanceled(true);
    }
}
