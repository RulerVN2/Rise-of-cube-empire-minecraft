package com.solegendary.reignofnether.unit.modelling.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.solegendary.reignofnether.ReignOfNether;
import com.solegendary.reignofnether.entities.RoceShell;
import com.solegendary.reignofnether.unit.modelling.models.RoceBbModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** The cannon shell renderer, except that a Rocket Soldier's rocket is drawn as an ember round with a streak (see RoceGunSprite)
 *  and the Cannon's Greatbolt as the big iron-tipped bolt model with a muzzle flash and a trail (Nova Studio / @Hieu02 assets). */
public class RocketShellRenderer extends ThrownItemRenderer<RoceShell> {
    private static final ResourceLocation BOLT_TEX = ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "textures/entities/roce/greatbolt.png");
    private static final RenderType FLASH = RenderType.entityTranslucent(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "textures/fx/greatbolt_flash.png"));
    private static final RenderType TRAIL = RenderType.entityTranslucent(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "textures/fx/greatbolt_trail.png"));
    private static RoceBbModel<Mob> bolt;   // built on first use, on the render thread

    public RocketShellRenderer(EntityRendererProvider.Context ctx) { super(ctx, 1.5F, true); }

    @Override
    public void render(RoceShell shell, float yaw, float pt, PoseStack ps, MultiBufferSource buf, int light) {
        if (shell.getShipShot() > 0) { drawShipShot(shell, pt, ps, buf, light); return; }
        if (shell.isGreatbolt()) { drawGreatbolt(shell, pt, ps, buf, light); return; }
        if (RoceGunSprite.draw(shell, shell.getOwner(), pt, ps, buf)) return;
        super.render(shell, yaw, pt, ps, buf, light);
    }

    private static final String[] SHIP_SHOTS = {"illager_ship_stone_shot", "horde_ship_zombie_payload", "nether_ship_magma_shot", "nether_ship_obsidian_shot", "piglin_mortar_shell", "nether_golem_rock", "ancient_echo_stone", "ancient_soul_mace", "ancient_ship_pebble",
            "villager_ship_deck_shell", "illager_ship_stone_ball", "horde_ship_acid_flask", "nether_ship_fire_charge", "ancient_ship_soul_boulder"};
    @SuppressWarnings("unchecked")
    private static final RoceBbModel<Mob>[] shots = new RoceBbModel[SHIP_SHOTS.length];

    private static void drawShipShot(RoceShell shell, float pt, PoseStack ps, MultiBufferSource buf, int light) {
        int i = shell.getShipShot() - 1;
        if (shots[i] == null) shots[i] = new RoceBbModel<>(SHIP_SHOTS[i], RoceBbModel.Kind.STATIC);
        ps.pushPose();
        float turn = (shell.tickCount + pt) * 18.0F;
        ps.mulPose(Axis.XP.rotationDegrees(turn));
        ps.mulPose(Axis.ZP.rotationDegrees(turn * 0.6F));
        float size = i + 1 >= RoceShell.MORTAR_SHELL && i + 1 < RoceShell.PEBBLE ? 1.0F : com.solegendary.reignofnether.roce.ShipPrototype.SIZE;   // the land units' shots are drawn at their own size
        ps.scale(size, size, size);
        ps.translate(0.0F, 1.5F, 0.0F);      // the model is built in entity model space: y down, its origin 1.5 blocks up
        ps.scale(1.0F, -1.0F, 1.0F);
        ResourceLocation texture = ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "textures/entities/roce/" + SHIP_SHOTS[i] + ".png");
        shots[i].renderToBuffer(ps, buf.getBuffer(RenderType.entityCutoutNoCull(texture)), light, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
        ps.popPose();
    }

    private static void drawGreatbolt(RoceShell shell, float pt, PoseStack ps, MultiBufferSource buf, int light) {
        if (bolt == null) bolt = new RoceBbModel<>("greatbolt", RoceBbModel.Kind.PROP);
        Vec3 v = shell.getDeltaMovement();
        if (v.lengthSqr() < 1.0E-6) v = new Vec3(0, 0, 1);
        Vector3f dir = new Vector3f((float) v.x, (float) v.y, (float) v.z).normalize();

        // the model: tip towards -Z in its own space, flipped the way LivingEntityRenderer does, then turned to face the flight direction
        ps.pushPose();
        ps.mulPose(new Quaternionf().rotationTo(new Vector3f(0, 0, -1), dir));
        ps.scale(-1.0F, -1.0F, 1.0F);
        ps.translate(0.0F, -1.501F, 0.0F);
        bolt.renderToBuffer(ps, buf.getBuffer(RenderType.entityCutoutNoCull(BOLT_TEX)), light, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
        ps.popPose();

        // camera-facing sprites: the 8-frame strips (1 tick per frame) point to the left on the image, which is the flight direction
        Quaternionf camera = Minecraft.getInstance().getEntityRenderDispatcher().cameraOrientation();
        Vector3f local = new Vector3f(dir).rotate(new Quaternionf(camera).conjugate());
        float angle = (float) Math.atan2(local.y, local.x) + (float) Math.PI;
        int tick = shell.tickCount;
        ps.pushPose();
        ps.mulPose(camera);
        ps.pushPose();   // trail: loops, centred just behind the tail
        ps.translate(-local.x * 0.9F, -local.y * 0.9F, -local.z * 0.9F);
        ps.mulPose(Axis.ZP.rotation(angle));
        frame(ps, buf.getBuffer(TRAIL), 0.8F, tick % 8, 0.0F);
        ps.popPose();
        if (tick < 8) {   // muzzle flash: once, over the first 8 ticks, nose first
            ps.pushPose();
            ps.translate(local.x * 0.5F, local.y * 0.5F, local.z * 0.5F);
            ps.mulPose(Axis.ZP.rotation(angle));
            frame(ps, buf.getBuffer(FLASH), 1.0F, tick, -0.01F);
            ps.popPose();
        }
        ps.popPose();
    }

    /** one 32x32 frame of a 32x256 strip as a quad of side 2*half blocks */
    private static void frame(PoseStack pose, VertexConsumer vc, float half, int frame, float z) {
        Matrix4f m = pose.last().pose();
        Matrix3f n = pose.last().normal();
        float v0 = frame / 8.0F, v1 = (frame + 1) / 8.0F;
        float[][] c = {{-half, -half, 0, v1}, {half, -half, 1, v1}, {half, half, 1, v0}, {-half, half, 0, v0}};
        for (float[] p : c)
            vc.vertex(m, p[0], p[1], z).color(255, 255, 255, 255).uv(p[2], p[3]).overlayCoords(OverlayTexture.NO_OVERLAY)
                    .uv2(15728880).normal(n, 0, 0, 1).endVertex();
    }
}
