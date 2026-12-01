package com.santy.colgantes;

import com.santy.colgantes.network.ModNetwork;
import com.santy.colgantes.registry.ModEntities;
import com.santy.colgantes.registry.ModSounds;
import com.santy.colgantes.util.PlayerEvents;
import com.santy.colgantes.util.WorldEvents;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(ColgantesMod.MODID)
public class ColgantesMod {
    public static final String MODID = "colgantes";

    public ColgantesMod() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModEntities.ENTITY_TYPES.register(modBus);
        ModSounds.SOUNDS.register(modBus);
        modBus.addListener(ModEntities::registerAttributes);
        modBus.addListener(WorldEvents::onAttributeModification);
        ModNetwork.register();
        MinecraftForge.EVENT_BUS.register(WorldEvents.class);
        MinecraftForge.EVENT_BUS.register(PlayerEvents.class);
    }
}
