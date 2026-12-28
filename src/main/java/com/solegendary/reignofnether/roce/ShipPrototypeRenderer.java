package com.solegendary.reignofnether.roce;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/** PLACEHOLDER look of the ship prototype: a box hull, mast, sail and four guns in vanilla textures, until a person designs the model. */
public class ShipPrototypeRenderer extends MobRenderer<ShipPrototype, ShipPrototypeRenderer.Hull> {

    private static final ResourceLocation PLANKS = ResourceLocation.withDefaultNamespace("textures/block/oak_planks.png");

    public ShipPrototypeRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new Hull(layer().bakeRoot()), 1.5F);
    }

    @Override public ResourceLocation getTextureLocation(ShipPrototype ship) { return PLANKS; }

    // model space: y points down and 24 is the entity's feet, the bow is toward -z
    private static LayerDefinition layer() {
        MeshDefinition mesh = new MeshDefinition();
        CubeListBuilder hull = CubeListBuilder.create().texOffs(0, 0)
                .addBox(-16, 16, -28, 32, 8, 56)      // bottom
                .addBox(-18, 6, -28, 4, 10, 56)       // left side
                .addBox(14, 6, -28, 4, 10, 56)        // right side
                .addBox(-14, 4, 24, 28, 12, 6)        // stern
                .addBox(-10, 8, -36, 20, 12, 8)       // bow
                .addBox(-1.5F, -40, -2, 3, 56, 3);    // mast
        for (int z = -18; z <= 14; z += 10)
            hull = hull.addBox(-24, 8, z, 8, 3, 3).addBox(16, 8, z, 8, 3, 3);   // guns, both sides
        mesh.getRoot().addOrReplaceChild("hull", hull, PartPose.ZERO);
        mesh.getRoot().addOrReplaceChild("sail", CubeListBuilder.create().texOffs(0, 0).addBox(-18, -36, 1, 36, 28, 1), PartPose.ZERO);
        return LayerDefinition.create(mesh, 16, 16);
    }

    public static class Hull extends EntityModel<ShipPrototype> {
        private final ModelPart root;
        Hull(ModelPart root) { this.root = root; }
        @Override public void setupAnim(ShipPrototype ship, float a, float b, float c, float d, float e) { }
        @Override public void renderToBuffer(PoseStack pose, VertexConsumer out, int light, int overlay, float r, float g, float bl, float alpha) {
            root.render(pose, out, light, overlay, r, g, bl, alpha);
        }
    }
}
