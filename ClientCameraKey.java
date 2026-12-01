package com.santy.colgantes.client;

import com.santy.colgantes.ColgantesMod;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.api.distmarker.Dist;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = ColgantesMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientCameraKey {
    public static final KeyMapping TOGGLE_CINEMATIC_CAMERA = new KeyMapping(
            "key.colgantes.toggle_camera", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, "key.categories.misc");

    private ClientCameraKey() { }

    @SubscribeEvent
    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(TOGGLE_CINEMATIC_CAMERA);
    }
}
