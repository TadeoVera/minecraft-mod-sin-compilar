package com.santy.colgantes.client;

import com.santy.colgantes.ColgantesMod;
import com.santy.colgantes.entity.ColganteEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class ColganteRenderer extends MobRenderer<ColganteEntity, ColganteModel> {
    private static final ResourceLocation TEXTURE = new ResourceLocation(ColgantesMod.MODID,
            "textures/entity/colgante.png");

    public ColganteRenderer(EntityRendererProvider.Context context) {
        super(context, new ColganteModel(context.bakeLayer(ColganteModel.LAYER_LOCATION)), 0.30F);
    }

    @Override
    public ResourceLocation getTextureLocation(ColganteEntity entity) {
        return TEXTURE;
    }
}
