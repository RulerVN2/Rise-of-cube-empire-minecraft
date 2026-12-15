package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.entity.TradeCartEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;

/** Xe buôn: thùng gỗ hai bánh, hàng hóa chất đầy, càng kéo phía trước (-z). Texture 64x64 sinh bởi tools/gen_trade_cart.py. */
public class TradeCartModel extends EntityModel<TradeCartEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(new ResourceLocation(Aoe2Mod.MODID, "trade_cart"), "main");

    /** Dời thùng xe ra sau (px) so với gốc thực thể; ngựa đặt ở TradeCartHorseLayer.HORSE_Z. */
    public static final float CART_SHIFT = 14.0F;

    private final ModelPart root;
    private final ModelPart wheelL;
    private final ModelPart wheelR;

    public TradeCartModel(ModelPart root) {
        this.root = root;
        this.wheelL = root.getChild("cart").getChild("wheel_l");
        this.wheelR = root.getChild("cart").getChild("wheel_r");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        // toàn bộ thùng xe nằm dưới nhóm "cart" dời ra sau CART_SHIFT px để chừa chỗ cho con ngựa kéo phía trước (ngựa vẽ bởi TradeCartHorseLayer)
        PartDefinition p = mesh.getRoot().addOrReplaceChild("cart", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, CART_SHIFT));
        p.addOrReplaceChild("bed", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -3.0F, -9.0F, 12.0F, 3.0F, 18.0F), PartPose.offset(0.0F, 15.0F, 0.0F));
        p.addOrReplaceChild("rail_l", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, -5.0F, -9.0F, 1.0F, 5.0F, 18.0F), PartPose.offset(-5.0F, 12.0F, 0.0F));
        p.addOrReplaceChild("rail_r", CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, -5.0F, -9.0F, 1.0F, 5.0F, 18.0F), PartPose.offset(5.0F, 12.0F, 0.0F));
        p.addOrReplaceChild("rail_f", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -5.0F, -1.0F, 8.0F, 5.0F, 1.0F), PartPose.offset(0.0F, 12.0F, -8.0F));
        p.addOrReplaceChild("rail_b", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -5.0F, 0.0F, 8.0F, 5.0F, 1.0F), PartPose.offset(0.0F, 12.0F, 8.0F));
        p.addOrReplaceChild("load", CubeListBuilder.create().texOffs(0, 40).addBox(-4.0F, -6.0F, -6.0F, 8.0F, 6.0F, 12.0F), PartPose.offset(0.0F, 12.0F, 0.0F));
        p.addOrReplaceChild("pole", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, -1.0F, -13.0F, 2.0F, 2.0F, 13.0F), PartPose.offset(0.0F, 16.0F, -9.0F));
        // bánh xe = 3 tấm chồng nhau thành hình bát giác (tấm phụ là con của tấm chính nên quay cùng)
        for (String side : new String[]{"l", "r"}) {
            PartDefinition w = p.addOrReplaceChild("wheel_" + side, CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, -5.0F, -3.0F, 2.0F, 10.0F, 6.0F),
                    PartPose.offset(side.equals("l") ? -7.0F : 7.0F, 19.0F, 0.0F));
            w.addOrReplaceChild("rim_a", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, -3.0F, -5.0F, 2.0F, 6.0F, 10.0F), PartPose.ZERO);
            w.addOrReplaceChild("rim_b", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, -4.0F, -4.0F, 2.0F, 8.0F, 8.0F), PartPose.ZERO);
            w.addOrReplaceChild("hub", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -1.0F, -1.0F, 3.0F, 2.0F, 2.0F), PartPose.ZERO);
        }
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(TradeCartEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        float spin = limbSwing * 1.2F;                         // bánh xe quay theo quãng đường đi
        wheelL.xRot = spin;
        wheelR.xRot = spin;
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer buffer, int light, int overlay, float r, float g, float b, float a) {
        root.render(pose, buffer, light, overlay, r, g, b, a);
    }
}
