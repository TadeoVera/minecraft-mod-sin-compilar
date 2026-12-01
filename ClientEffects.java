package com.santy.colgantes.client;

import com.santy.colgantes.ColgantesMod;
import com.santy.colgantes.network.ModNetwork;
import com.santy.colgantes.network.StruggleC2S;
import com.mojang.blaze3d.shaders.FogShape;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.level.LightLayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = ColgantesMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class ClientEffects {
    private static final double HORROR_GAMMA = 0.11D;
    private static Double savedGamma = null;

    private ClientEffects() { }

    /**
     * Temporarily lowers the world gamma during the horror night and in
     * genuinely unlit caves. The user's original gamma is restored as soon
     * as the scene is no longer dark or the player leaves the world. This
     * darkens the ambient image without adding a hard dependency on a
     * particular flashlight mod or changing its own beam settings.
     */
    @SubscribeEvent
    public static void updateAmbientDarkness(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null) {
            restoreGamma(minecraft);
            return;
        }

        float night = fogIntensity(minecraft.level.getDayTime());
        var playerPos = minecraft.player.blockPosition();
        boolean underground = !minecraft.level.canSeeSky(playerPos);
        int blockLight = minecraft.level.getBrightness(LightLayer.BLOCK, playerPos);
        float caveDarkness = underground && blockLight <= 3 ? 1.0F : 0.0F;
        float darkness = Math.max(night, caveDarkness);

        if (darkness <= 0.02F) {
            restoreGamma(minecraft);
            return;
        }

        if (savedGamma == null) {
            savedGamma = minecraft.options.gamma().get();
        }

        // Never brighten a player who already chose a lower gamma. At full
        // horror intensity, gamma is capped at 0.11 for a much darker base scene.
        double targetGamma = Math.min(savedGamma, HORROR_GAMMA);
        double appliedGamma = savedGamma + (targetGamma - savedGamma) * darkness;
        if (Math.abs(minecraft.options.gamma().get() - appliedGamma) > 0.005D) {
            minecraft.options.gamma().set(appliedGamma);
        }
    }

    private static void restoreGamma(Minecraft minecraft) {
        if (savedGamma == null) return;
        minecraft.options.gamma().set(savedGamma);
        savedGamma = null;
    }

    @SubscribeEvent
    public static void onMouseClick(InputEvent.MouseButton.Pre event) {
        if (event.getButton() != GLFW.GLFW_MOUSE_BUTTON_LEFT || event.getAction() != GLFW.GLFW_PRESS) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null || minecraft.screen != null) return;
        ModNetwork.CHANNEL.sendToServer(new StruggleC2S());
    }

    @SubscribeEvent
    public static void renderFog(ViewportEvent.RenderFog event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null) return;
        if (event.getMode() != FogRenderer.FogMode.FOG_TERRAIN || event.getType() != FogType.NONE) return;

        float intensity = fogIntensity(minecraft.level.getDayTime());
        if (intensity <= 0.005F) return;
        boolean cave = !minecraft.level.canSeeSky(minecraft.player.blockPosition());
        if (cave) intensity *= 0.72F;

        // Let dynamic flashlights reveal actual block textures farther into the haze.
        // Fog is still present, but its full blend begins farther away so lit surfaces
        // do not collapse into a flat grey silhouette at flashlight range.
        float targetDistance = cave ? 17.0F : 27.0F;
        float farDistance = event.getFarPlaneDistance() + (targetDistance - event.getFarPlaneDistance()) * intensity;
        event.setNearPlaneDistance(Math.min(event.getNearPlaneDistance(), 1.5F));
        event.setFarPlaneDistance(Math.max(4.0F, farDistance));
        event.setFogShape(FogShape.SPHERE);
        // Keep our near fog distances authoritative; otherwise vanilla can
        // overwrite them later in the same render pass. Cave detection uses
        // the player position, never the camera position, so roof collisions
        // cannot suddenly reveal distant terrain.
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void colorFog(ViewportEvent.ComputeFogColor event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null) return;
        float intensity = fogIntensity(minecraft.level.getDayTime());
        if (intensity <= 0.005F) return;
        boolean cave = !minecraft.level.canSeeSky(minecraft.player.blockPosition());
        if (cave) intensity *= 0.72F;
        // Cold, desaturated blue-charcoal haze. It gives the distance a winter
        // atmosphere without turning the whole scene into a bright grey wall.
        float red = cave ? 0.030F : 0.048F;
        float green = cave ? 0.040F : 0.062F;
        float blue = cave ? 0.055F : 0.086F;
        event.setRed(lerp(intensity, event.getRed(), red));
        event.setGreen(lerp(intensity, event.getGreen(), green));
        event.setBlue(lerp(intensity, event.getBlue(), blue));
    }

    private static float fogIntensity(long rawTime) {
        float time = (float) Math.floorMod(rawTime, 24000L);
        float enters = smoothstep(12000.0F, 13600.0F, time);
        float leaves = 1.0F - smoothstep(21800.0F, 24000.0F, time);
        return Math.max(0.0F, Math.min(1.0F, enters * leaves));
    }

    private static float smoothstep(float edge0, float edge1, float value) {
        float x = Math.max(0.0F, Math.min(1.0F, (value - edge0) / (edge1 - edge0)));
        return x * x * (3.0F - 2.0F * x);
    }

    private static float lerp(float delta, float start, float end) {
        return start + delta * (end - start);
    }
}
