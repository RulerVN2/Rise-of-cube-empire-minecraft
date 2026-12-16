package com.solegendary.reignofnether.unit.modelling.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.solegendary.reignofnether.unit.modelling.models.RoceSlaveModel;
import com.solegendary.reignofnether.unit.modelling.models.VillagerUnitModel;
import com.solegendary.reignofnether.unit.units.villagers.VillagerUnit;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.AbstractIllager;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/** ROCE (Illager): the Slave worker. RoN's VillagerUnitRenderer with the Wild Pillager frame and skin, no villager
 *  profession overlay (it is drawn for the villager UV and would not fit this skin). */
@OnlyIn(Dist.CLIENT)
public class SlaveUnitRenderer extends AbstractVillagerUnitRenderer<AbstractIllager> {
    private static final ResourceLocation SKIN = ResourceLocation.fromNamespaceAndPath("reignofnether", "textures/entities/roce/slave.png");

    public SlaveUnitRenderer(EntityRendererProvider.Context context) {
        super(context, new VillagerUnitModel<>(context.bakeLayer(RoceSlaveModel.LAYER_LOCATION)), 0.5F);
        this.addLayer(new ItemInHandLayer<AbstractIllager, VillagerUnitModel<AbstractIllager>>(this, context.getItemInHandRenderer()) {
            public void render(PoseStack pose, MultiBufferSource mbs, int light, AbstractIllager unit,
                               float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
                if (unit instanceof VillagerUnit v &&
                        ((v.getBuildRepairGoal() != null && v.getBuildRepairGoal().isBuilding()) ||
                        (v.getGatherResourceGoal() != null && v.getGatherResourceGoal().isGathering()) ||
                        (v.getTargetGoal() != null && v.getTargetGoal().getTarget() != null)))
                    super.render(pose, mbs, light, unit, limbSwing, limbSwingAmount, partialTicks, ageInTicks, netHeadYaw, headPitch);
            }
        });
    }

    @Override
    public ResourceLocation getTextureLocation(AbstractIllager unit) { return SKIN; }
}
