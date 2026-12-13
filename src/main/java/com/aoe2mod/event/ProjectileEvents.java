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
 * Tên, lao, đạn máy bắn đá và tên tháp của quân lính bay xuyên qua lá cây và thân cây (không bị rừng cản như Minecraft thường).
 * Khối thuộc công trình (tường gỗ, mái...) vẫn chặn đạn.
 */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID)
public class ProjectileEvents {
    /**
     * v735 (như RoN AbstractArrowMixin: tên không cắm vào khối của công trình bắn): tên bay xuyên khối mà sự kiện va chạm đã bỏ qua nhưng
     * dừng NGAY TRONG khối đó thì vanilla coi là "cắm xuống đất" và đứng hình. Gọi sau super.tick(): thả tên ra và đẩy đi tiếp một bước.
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
    /** Cầu nối tới trường protected `inGround` của AbstractArrow (UnitArrow / TowerArrow thực hiện). */
    public interface StuckAccess { boolean aoe2$inGround(); void aoe2$setInGround(boolean v); }

    @SubscribeEvent
    public static void onImpact(ProjectileImpactEvent event) {
        if (event.getRayTraceResult() instanceof net.minecraft.world.phys.EntityHitResult eh) {          // v453 / v907 (như RoN UnitServerEvents.onProjectileHit): đạn của lính bay xuyên qua quân mình và đồng minh, trừ khi chính nó là mục tiêu
            Projectile pr = event.getProjectile();
            if (pr.level().isClientSide || pr instanceof SiegeBoulder) return;
            net.minecraft.world.entity.Entity own = pr.getOwner(), tg = eh.getEntity();
            if (own == null || own == tg) return;
            boolean unitShot = pr instanceof AbstractArrow || pr instanceof ThrownJavelin || pr instanceof SiegeBolt || own instanceof AoeUnitEntity;      // v907: mọi loại đạn của lính (cầu lửa, bình ném, bom...) chứ không riêng tên / lao
            if (!unitShot) return;
            java.util.UUID a1 = com.aoe2mod.diplomacy.DiplomacyData.ownerOf(own), b1 = com.aoe2mod.diplomacy.DiplomacyData.ownerOf(tg);
            if (a1 == null || b1 == null) return;
            if (own instanceof net.minecraft.world.entity.Mob m && m.getTarget() == tg) return;            // RoN: chỉ bắn trúng đồng đội khi nhắm thẳng vào họ
            if (a1.equals(b1) || com.aoe2mod.diplomacy.DiplomacyData.alliedTo(own, a1, tg)) {
                event.setImpactResult(ProjectileImpactEvent.ImpactResult.SKIP_ENTITY);
                event.setCanceled(true);
            }
            return;
        }
        if (!(event.getRayTraceResult() instanceof BlockHitResult hit)) return;
        Projectile p = event.getProjectile();
        if (p instanceof TowerArrow ta && ta.originBox != null && ta.originBox.contains(hit.getLocation())) {      // v287: tên vừa rời công trình bắn: không va vào chính nó
            event.setCanceled(true);
            return;
        }
        if (p instanceof com.aoe2mod.entity.UnitArrow ua && ua.originBox != null && ua.originBox.contains(hit.getLocation())) {   // v735: lính đồn trú / đứng trên công trình bắn xuyên công trình của mình
            event.setCanceled(true);
            return;
        }
        if (p instanceof ThrownJavelin tj && tj.originBox != null && tj.originBox.contains(hit.getLocation())) {      // v907: lao ném từ trong / trên công trình của mình cũng xuyên qua công trình đó
            event.setImpactResult(ProjectileImpactEvent.ImpactResult.SKIP_ENTITY);
            event.setCanceled(true);
            return;
        }
        if (!p.level().isClientSide && p.getOwner() instanceof AoeUnitEntity shooter && !(p instanceof SiegeBoulder)) {      // v907 (như RoN: bắn từ trong công trình thì đạn không dính công trình đó): mọi loại đạn của lính (cầu lửa, bình ném, bom...) xuyên công trình mà người bắn đang đứng trong / trên
            var box = com.aoe2mod.economy.AreaRegistry.boxAround(p.level(), shooter.position(), 1.0D);
            if (box != null && box.contains(hit.getLocation())) {
                event.setImpactResult(ProjectileImpactEvent.ImpactResult.SKIP_ENTITY);
                event.setCanceled(true);
                return;
            }
        }
        boolean ours = p instanceof SiegeBoulder || p instanceof SiegeBolt || p instanceof ThrownJavelin || p instanceof TowerArrow
                || p instanceof com.aoe2mod.entity.UnitArrow || (p instanceof AbstractArrow && p.getOwner() instanceof AoeUnitEntity);      // v735: UnitArrow luôn là tên của mod (chủ có thể đã chết giữa đường)
        if (!ours) return;
        BlockState st = p.level().getBlockState(hit.getBlockPos());
        if (!st.is(BlockTags.LEAVES) && !st.is(BlockTags.LOGS)) return;
        if (AreaRegistry.isInsideBuilding(p.level(), hit.getBlockPos())) return;           // gỗ của công trình vẫn chặn
        event.setCanceled(true);
    }
}
