package com.santy.colgantes.registry;

import com.santy.colgantes.ColgantesMod;
import com.santy.colgantes.entity.ColganteEntity;
import com.santy.colgantes.entity.PenitenteEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ColgantesMod.MODID);

    public static final RegistryObject<EntityType<ColganteEntity>> COLGANTE = ENTITY_TYPES.register("colgante", () ->
            EntityType.Builder.of(ColganteEntity::new, MobCategory.MONSTER)
                    .sized(0.92F, 2.45F)
                    .clientTrackingRange(72)
                    .updateInterval(2)
                    .build("colgantes:colgante"));

    public static final RegistryObject<EntityType<PenitenteEntity>> PENITENTE = ENTITY_TYPES.register("penitente", () ->
            EntityType.Builder.of(PenitenteEntity::new, MobCategory.MONSTER)
                    .sized(1.85F, 4.6F)
                    .clientTrackingRange(96)
                    .updateInterval(2)
                    .build("colgantes:penitente"));

    private ModEntities() { }

    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(COLGANTE.get(), ColganteEntity.createAttributes().build());
        event.put(PENITENTE.get(), PenitenteEntity.createAttributes().build());
    }
}
