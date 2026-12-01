package com.santy.colgantes.client;

import com.santy.colgantes.ColgantesMod;
import com.santy.colgantes.registry.ModEntities;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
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
    @SuppressWarnings({"rawtypes", "unchecked"})
    public static void addCorruptedAnimalLayers(EntityRenderersEvent.AddLayers event) {
        addMutationLayer(event, EntityType.COW);
        addMutationLayer(event, EntityType.MOOSHROOM);
        addMutationLayer(event, EntityType.PIG);
        addMutationLayer(event, EntityType.CHICKEN);
        addMutationLayer(event, EntityType.SHEEP);
        addMutationLayer(event, EntityType.WOLF);
        addMutationLayer(event, EntityType.CAT);
        addMutationLayer(event, EntityType.OCELOT);
        addMutationLayer(event, EntityType.RABBIT);
        addMutationLayer(event, EntityType.FOX);
        addMutationLayer(event, EntityType.GOAT);
        addMutationLayer(event, EntityType.POLAR_BEAR);
        addMutationLayer(event, EntityType.PANDA);
        addMutationLayer(event, EntityType.DONKEY);
        addMutationLayer(event, EntityType.MULE);
        addMutationLayer(event, EntityType.LLAMA);
        addMutationLayer(event, EntityType.HORSE);
        addMutationLayer(event, EntityType.PARROT);
        addMutationLayer(event, EntityType.TURTLE);
        addMutationLayer(event, EntityType.BEE);
        addMutationLayer(event, EntityType.AXOLOTL);
        addMutationLayer(event, EntityType.FROG);
        addMutationLayer(event, EntityType.CAMEL);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void addMutationLayer(EntityRenderersEvent.AddLayers event, EntityType<? extends Animal> type) {
        LivingEntityRenderer renderer = event.getRenderer(type);
        if (renderer != null) renderer.addLayer(new CorruptedAnimalLayer(renderer));
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.COLGANTE.get(), ColganteRenderer::new);
        event.registerEntityRenderer(ModEntities.PENITENTE.get(), PenitenteRenderer::new);
    }
}
