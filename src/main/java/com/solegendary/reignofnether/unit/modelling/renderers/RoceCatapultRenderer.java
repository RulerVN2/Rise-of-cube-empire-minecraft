package com.solegendary.reignofnether.unit.modelling.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.solegendary.reignofnether.unit.modelling.models.RoceBbModel;
import com.solegendary.reignofnether.unit.units.illagers.MountedCatapultUnit;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HorseRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.animal.horse.Variant;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.Map;
import java.util.WeakHashMap;

/** ROCE (old mod v939 MountedCatapultRenderer): the "Rook" cart (Blockbench) with a brown vanilla horse drawn in front of
 *  it (render only: never added to the world, no AI). */
@OnlyIn(Dist.CLIENT)
public class RoceCatapultRenderer extends RoceBbRenderer<MountedCatapultUnit> {
    private static final float SCALE = 1.5F, HORSE_SCALE = 0.90F;
    private static final double LEAD = 31.0D / 16.0D;
    private final HorseRenderer horseRenderer;
    private final Map<MountedCatapultUnit, View> views = new WeakHashMap<>();

    private static final class View {
        final Horse horse;
        int lastTick = -1;
        View(net.minecraft.world.level.Level level) {
            horse = new Horse(EntityType.HORSE, level);
            horse.setVariant(Variant.BROWN);
            horse.setSilent(true);
            horse.setOnGround(true);
        }
    }

    public RoceCatapultRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new RoceBbModel<>("mounted_catapult", RoceBbModel.Kind.CATAPULT), "mounted_catapult", SCALE, 1.3F, true);
        this.horseRenderer = new HorseRenderer(ctx);
    }

    @Override
    public void render(MountedCatapultUnit e, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffer, int light) {
        if (!e.isInvisible() && e.deathTime <= 0) renderHorse(e, Mth.rotLerp(partialTick, e.yBodyRotO, e.yBodyRot), partialTick, pose, buffer, light);
        super.render(e, yaw, partialTick, pose, buffer, light);
    }

    private void renderHorse(MountedCatapultUnit cart, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffer, int light) {
        View view = views.computeIfAbsent(cart, c -> new View(c.level()));
        Horse horse = view.horse;
        double rad = Math.toRadians(yaw);
        double dx = -Math.sin(rad) * LEAD * SCALE, dz = Math.cos(rad) * LEAD * SCALE;
        horse.setPos(cart.getX() + dx, cart.getY(), cart.getZ() + dz);
        horse.setYRot(yaw);
        horse.yRotO = horse.yBodyRotO = horse.yBodyRot = horse.yHeadRotO = horse.yHeadRot = yaw;
        horse.tickCount = cart.tickCount;
        if (view.lastTick != cart.tickCount) {
            float distance = (float) Math.hypot(cart.getX() - cart.xo, cart.getZ() - cart.zo);
            horse.walkAnimation.update(Math.min(1.0F, distance * 5.0F), 0.55F);
            view.lastTick = cart.tickCount;
        }
        pose.pushPose();
        try {
            pose.translate(dx, 0.0D, dz);
            float k = SCALE * HORSE_SCALE;
            pose.scale(k, k, k);
            horseRenderer.render(horse, yaw, partialTick, pose, buffer, light);
        } finally {
            pose.popPose();
        }
    }
}
