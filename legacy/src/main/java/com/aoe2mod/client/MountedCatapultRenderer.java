package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.civ.PlayerColor;
import com.aoe2mod.entity.AoeUnitEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HorseRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.animal.horse.Variant;
import net.minecraft.world.level.Level;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * v939: Mounted Catapult "Rook". Team colour = nine textures with the same UV (mounted_catapult_rook_&lt;colour&gt;.png, nearest to the player's: purple uses pink),
 * draught horse = a brown vanilla Horse only for drawing (not added to the world, no tick, no AI; the Rook pack's helper template).
 */
public class MountedCatapultRenderer extends BbEntityRenderer {
    private static final float SCALE = 1.5F;
    private static final double LEAD = 31.0D / 16.0D;       // horse stands 31 px (model units) ahead of the cart base
    private static final float HORSE_SCALE = 0.90F;
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[PlayerColor.values().length];

    static {
        for (PlayerColor c : PlayerColor.values()) {
            String file = c == PlayerColor.PURPLE ? "pink" : c.id;          // pack has blue red green cyan orange yellow gray pink brown
            TEXTURES[c.ordinal()] = new ResourceLocation(Aoe2Mod.MODID, "textures/entity/mounted_catapult_rook_" + file + ".png");
        }
    }

    private final HorseRenderer horseRenderer;
    private final Map<AoeUnitEntity, View> views = new WeakHashMap<>();

    private static final class View {
        final Horse horse;
        int lastTick = -1;
        View(Level level) {
            horse = new Horse(EntityType.HORSE, level);
            horse.setVariant(Variant.BROWN);
            horse.setSilent(true);
            horse.setOnGround(true);
        }
    }

    public MountedCatapultRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new MountedCatapultModel(), "mounted_catapult_rook", SCALE, 1.3F, true);
        this.horseRenderer = new HorseRenderer(ctx);
    }

    @Override
    public ResourceLocation getTextureLocation(AoeUnitEntity e) {
        int rgb = TeamBandLayer.teamRgb(e);
        if (rgb < 0) return TEXTURES[PlayerColor.BLUE.ordinal()];
        PlayerColor best = PlayerColor.BLUE;
        long bd = Long.MAX_VALUE;
        for (PlayerColor c : PlayerColor.values()) {
            long dr = (rgb >> 16 & 255) - (c.rgb >> 16 & 255), dg = (rgb >> 8 & 255) - (c.rgb >> 8 & 255), db = (rgb & 255) - (c.rgb & 255);
            long d = dr * dr + dg * dg + db * db;
            if (d < bd) { bd = d; best = c; }
        }
        return TEXTURES[best.ordinal()];
    }

    @Override
    public void render(AoeUnitEntity e, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffer, int light) {
        if (!e.isInvisible() && e.deathTime <= 0) renderHorse(e, Mth.rotLerp(partialTick, e.yBodyRotO, e.yBodyRot), partialTick, pose, buffer, light);
        super.render(e, yaw, partialTick, pose, buffer, light);
    }

    /** Draw the horse at the cart's feet, before rotating or scaling (pose is at the entity's feet). */
    private void renderHorse(AoeUnitEntity cart, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffer, int light) {
        View view = views.computeIfAbsent(cart, c -> new View(c.level()));
        Horse horse = view.horse;
        float scale = modelScale();
        // The cart faces local -Z. Vanilla applies Y(180 - bodyYaw) to it.
        // This pose is still in world axes: use that same yaw, never head yaw.
        double rad = Math.toRadians(yaw);
        double dx = -Math.sin(rad) * LEAD * scale, dz = Math.cos(rad) * LEAD * scale;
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
            float k = scale * HORSE_SCALE;
            pose.scale(k, k, k);
            horseRenderer.render(horse, yaw, partialTick, pose, buffer, light);
        } finally {
            pose.popPose();
        }
    }
}
