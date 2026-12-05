package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.entity.AoeUnitEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.IllagerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.AbstractIllager;

/** Vẽ Airship (Illager, không quân) bằng AirshipModel, thêm lớp khí cầu nhuộm màu và một Pillager ngồi trên thuyền. */
public class AirshipRenderer extends MobRenderer<AoeUnitEntity, AirshipModel> {
    private static final ResourceLocation TEXTURE = new ResourceLocation(Aoe2Mod.MODID, "textures/entity/airship.png");
    private static final ResourceLocation BALLOON = new ResourceLocation(Aoe2Mod.MODID, "textures/entity/airship_color.png");
    private static final ResourceLocation PILLAGER = new ResourceLocation("minecraft", "textures/entity/illager/pillager.png");

    public AirshipRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new AirshipModel(), 1.2F);
        final AirshipModel body = this.getModel();
        this.addLayer(new RenderLayer<>(this) {                         // khí cầu: màu xám-xanh kiểu Illager (Raid banner)
            @Override
            public void render(PoseStack pose, MultiBufferSource buf, int light, AoeUnitEntity e, float limb, float limbAmt,
                               float partial, float age, float yaw, float pitch) {
                if (e.isInvisible()) return;
                body.renderBalloon(pose, buf.getBuffer(RenderType.entityCutoutNoCull(BALLOON)), light, OverlayTexture.NO_OVERLAY, 0.55F, 0.62F, 0.66F);
            }
        });
        final IllagerModel<AbstractIllager> pilot = new IllagerModel<>(ctx.bakeLayer(ModelLayers.PILLAGER));
        pilot.root().getChild("right_arm").visible = false;           // chỉ hiện hai tay khoanh (arms)
        pilot.root().getChild("left_arm").visible = false;
        this.addLayer(new RenderLayer<>(this) {                         // Pillager ngồi lái (hình ảnh); vị trí ghế lấy từ 'controller' của model gốc (z ≈ +9.5 px)
            @Override
            public void render(PoseStack pose, MultiBufferSource buf, int light, AoeUnitEntity e, float limb, float limbAmt,
                               float partial, float age, float yaw, float pitch) {
                if (e.isInvisible()) return;
                pose.pushPose();
                pose.translate(0.0F, -0.30F, 0.59F);          // v680: nâng và phóng to để thấy rõ Pillager lái
                pose.scale(0.66F, 0.66F, 0.66F);
                pilot.renderToBuffer(pose, buf.getBuffer(RenderType.entityCutoutNoCull(PILLAGER)), light, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
                pose.popPose();
            }
        });
    }

    /** Model gốc cao ~3,3 block, rộng 1,7: phóng to gấp đôi cho dễ thấy (cần chỉnh khi xem trong game). */
    @Override
    protected void scale(AoeUnitEntity entity, PoseStack pose, float partialTick) {
        pose.scale(2.0F, 2.0F, 2.0F);
    }

    @Override
    public ResourceLocation getTextureLocation(AoeUnitEntity entity) { return TEXTURE; }
}
