package com.santy.colgantes.network;

import com.santy.colgantes.ColgantesMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public final class ModNetwork {
    private static final String PROTOCOL = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(ColgantesMod.MODID, "main"),
            () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);
    private static boolean registered;

    private ModNetwork() { }

    public static void register() {
        if (registered) return;
        registered = true;
        CHANNEL.registerMessage(0, StruggleC2S.class,
                (message, buffer) -> { },
                buffer -> new StruggleC2S(),
                StruggleC2S::handle);
    }
}
