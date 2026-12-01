package com.santy.colgantes.client;

import com.santy.colgantes.ColgantesMod;
import com.santy.colgantes.registry.ModEntities;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ColgantesMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientModEvents {
    private ClientModEvents() { }

    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(ColganteModel.LAYER_LOCATION, ColganteModel::createBodyLayer);
        event.registerLayerDefinition(PenitenteModel.LAYER_LOCATION, PenitenteModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.COLGANTE.get(), ColganteRenderer::new);
        event.registerEntityRenderer(ModEntities.PENITENTE.get(), PenitenteRenderer::new);
    }
}
