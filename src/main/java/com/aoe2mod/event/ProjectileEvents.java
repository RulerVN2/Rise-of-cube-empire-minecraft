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
    @SubscribeEvent
    public static void onImpact(ProjectileImpactEvent event) {
        if (!(event.getRayTraceResult() instanceof BlockHitResult hit)) return;
        Projectile p = event.getProjectile();
        if (p instanceof TowerArrow ta && ta.originBox != null && ta.originBox.contains(hit.getLocation())) {      // v287: tên vừa rời công trình bắn: không va vào chính nó
            event.setCanceled(true);
            return;
        }
        boolean ours = p instanceof SiegeBoulder || p instanceof SiegeBolt || p instanceof ThrownJavelin || p instanceof TowerArrow
                || (p instanceof AbstractArrow && p.getOwner() instanceof AoeUnitEntity);
        if (!ours) return;
        BlockState st = p.level().getBlockState(hit.getBlockPos());
        if (!st.is(BlockTags.LEAVES) && !st.is(BlockTags.LOGS)) return;
        if (AreaRegistry.isInsideBuilding(p.level(), hit.getBlockPos())) return;           // gỗ của công trình vẫn chặn
        event.setCanceled(true);
    }
}
