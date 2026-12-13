package com.quang.tft;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

public class ShopNpcRenderer extends HumanoidMobRenderer<ShopNpc, HumanoidModel<ShopNpc>> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation("textures/entity/player/wide/steve.png");

    public ShopNpcRenderer(EntityRendererProvider.Context context) {
        super(context, new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER)), 0.5f);
    }

    @Override
    public ResourceLocation getTextureLocation(ShopNpc entity) {
        return TEXTURE;
    }
}
