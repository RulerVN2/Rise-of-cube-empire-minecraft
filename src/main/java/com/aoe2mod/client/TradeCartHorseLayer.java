package com.aoe2mod.client;

import com.aoe2mod.entity.TradeCartEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.HorseModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.horse.Horse;

/** Con ngựa Minecraft kéo xe buôn: dùng model + texture ngựa vanilla (màu chọn theo UUID xe), chạy cùng nhịp bước của xe. */
public class TradeCartHorseLayer extends RenderLayer<TradeCartEntity, TradeCartModel> {
    /** Gốc model ngựa nằm trước gốc thực thể (px); đuôi ngựa chạm tới đầu càng của xe. */
    public static final float HORSE_Z = -19.0F;

    private static final String[] COATS = {"brown", "chestnut", "black", "darkbrown", "gray", "creamy", "white"};

    private final HorseModel<Horse> horse;
    private Horse dummy;                   // thực thể giả chỉ để HorseModel đọc trạng thái (không ăn / đứng / cưỡi)

    public TradeCartHorseLayer(RenderLayerParent<TradeCartEntity, TradeCartModel> parent, EntityRendererProvider.Context ctx) {
        super(parent);
        this.horse = new HorseModel<>(ctx.bakeLayer(ModelLayers.HORSE));
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffer, int light, TradeCartEntity entity, float limbSwing, float limbSwingAmount,
                       float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        if (dummy == null || dummy.level() != entity.level()) dummy = EntityType.HORSE.create(entity.level());
        if (dummy == null) return;
        ResourceLocation tex = new ResourceLocation("textures/entity/horse/horse_" + COATS[Math.floorMod(entity.getUUID().hashCode(), COATS.length)] + ".png");
        pose.pushPose();
        pose.translate(0.0F, 0.0F, HORSE_Z / 16.0F);
        horse.prepareMobModel(dummy, limbSwing, limbSwingAmount, partialTick);
        horse.setupAnim(dummy, limbSwing, limbSwingAmount, ageInTicks, 0.0F, 0.0F);
        VertexConsumer vc = buffer.getBuffer(RenderType.entityCutoutNoCull(tex));
        horse.renderToBuffer(pose, vc, light, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
        pose.popPose();
    }
}
