package com.solegendary.reignofnether.unit.modelling.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.solegendary.reignofnether.unit.goals.MeleeAttackBuildingGoal;
import com.solegendary.reignofnether.unit.modelling.models.VillagerUnitModel;
import com.solegendary.reignofnether.unit.units.villagers.RaiderUnit;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

// based on VindicatorRenderer
@OnlyIn(Dist.CLIENT)
public class RaiderUnitRenderer extends AbstractVillagerUnitRenderer<RaiderUnit> {
    private static final ResourceLocation VINDICATOR_UNIT = ResourceLocation.fromNamespaceAndPath("reignofnether", "textures/entities/vindicator_unit.png");

    public RaiderUnitRenderer(EntityRendererProvider.Context p_174439_) {
        super(p_174439_, new VillagerUnitModel<>(p_174439_.bakeLayer(VillagerUnitModel.LAYER_LOCATION)), 0.5F);
        this.addLayer(new RoceOathLayer<>(this));
        this.addLayer(new RoceFjordArms<>(this));
    }

    public ResourceLocation getTextureLocation(RaiderUnit p_116324_) {
        return VINDICATOR_UNIT;
    }
}