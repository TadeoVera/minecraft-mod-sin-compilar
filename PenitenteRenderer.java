package com.santy.colgantes.client;

import com.santy.colgantes.ColgantesMod;
import com.santy.colgantes.entity.PenitenteEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class PenitenteRenderer extends MobRenderer<PenitenteEntity, PenitenteModel> {
    private static final ResourceLocation TEXTURE = new ResourceLocation(ColgantesMod.MODID, "textures/entity/penitente.png");

    public PenitenteRenderer(EntityRendererProvider.Context context) {
        super(context, new PenitenteModel(context.bakeLayer(PenitenteModel.LAYER_LOCATION)), 1.7F);
    }

    @Override
    public ResourceLocation getTextureLocation(PenitenteEntity entity) {
        return TEXTURE;
    }
}
