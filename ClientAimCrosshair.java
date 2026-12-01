package com.santy.colgantes.client;

import com.santy.colgantes.ColgantesMod;
import net.minecraft.client.Camera;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Vector3f;

/**
 * Replaces the centered vanilla reticle in the shoulder camera with a tiny
 * reticle projected onto the player's actual view ray. The camera can move to
 * the side without changing where the player is aiming.
 */
@Mod.EventBusSubscriber(modid = ColgantesMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE,
        value = net.minecraftforge.api.distmarker.Dist.CLIENT)
public final class ClientAimCrosshair {
    private static final double AIM_RANGE = 64.0D;
    private static final double MISS_MARKER_DISTANCE = 48.0D;
    private static final float MIN_FOV = 20.0F;
    private static final float MAX_FOV = 150.0F;

    private ClientAimCrosshair() { }

    @SubscribeEvent
    public static void onCrosshairOverlay(RenderGuiOverlayEvent.Pre event) {
        if (!event.getOverlay().equals(VanillaGuiOverlay.CROSSHAIR.type())) return;

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null
                || !ClientCameraEvents.isCinematicEnabled()
                || minecraft.options.getCameraType() != CameraType.THIRD_PERSON_BACK) {
            return;
        }

        // Suppress the vanilla screen-center crosshair only while the shoulder
        // camera is active. The custom reticle is drawn at the projected aim.
        event.setCanceled(true);

        Camera camera = minecraft.gameRenderer.getMainCamera();
        if (camera == null || !camera.isInitialized()) return;

        float partialTick = event.getPartialTick();
        Vec3 eye = minecraft.player.getEyePosition(partialTick);
        Vec3 playerLook = minecraft.player.getViewVector(partialTick).normalize();
        // Prefer the result already calculated by Minecraft so entity hits are
        // represented too. If there is no target, fall back to the player's own
        // eye ray (not the detached camera's ray).
        HitResult aimHit = minecraft.hitResult;
        if (aimHit == null || aimHit.getType() == HitResult.Type.MISS) {
            aimHit = minecraft.player.pick(AIM_RANGE, partialTick, false);
        }
        Vec3 aimPoint = aimHit == null || aimHit.getType() == HitResult.Type.MISS
                ? eye.add(playerLook.scale(MISS_MARKER_DISTANCE))
                : aimHit.getLocation();

        Vec3 cameraPosition = camera.getPosition();
        Vec3 toAim = aimPoint.subtract(cameraPosition);

        Vector3f lookVector = camera.getLookVector();
        Vector3f leftVector = camera.getLeftVector();
        Vector3f upVector = camera.getUpVector();
        Vec3 cameraForward = new Vec3(lookVector.x(), lookVector.y(), lookVector.z()).normalize();
        Vec3 cameraRight = new Vec3(-leftVector.x(), -leftVector.y(), -leftVector.z()).normalize();
        Vec3 cameraUp = new Vec3(upVector.x(), upVector.y(), upVector.z()).normalize();

        double forwardDistance = toAim.dot(cameraForward);
        if (forwardDistance <= 0.05D) return;

        int screenWidth = event.getWindow().getGuiScaledWidth();
        int screenHeight = event.getWindow().getGuiScaledHeight();
        if (screenWidth <= 0 || screenHeight <= 0) return;

        double fov = Mth.clamp((float) ClientCameraEvents.getCurrentFov(), MIN_FOV, MAX_FOV);
        double tanHalfVerticalFov = Math.tan(Math.toRadians(fov) * 0.5D);
        double aspect = (double) screenWidth / (double) screenHeight;
        double halfViewHeight = forwardDistance * tanHalfVerticalFov;
        double halfViewWidth = halfViewHeight * aspect;
        if (halfViewHeight <= 1.0E-6D || halfViewWidth <= 1.0E-6D) return;

        double normalizedX = toAim.dot(cameraRight) / halfViewWidth;
        double normalizedY = toAim.dot(cameraUp) / halfViewHeight;

        // Do not pin the reticle to an arbitrary screen edge when the player is
        // looking outside the camera's visible frustum.
        if (Math.abs(normalizedX) > 1.0D || Math.abs(normalizedY) > 1.0D) return;

        // Round instead of truncating: the projected aim point is usually
        // sub-pixel. Flooring it biases the reticle by up to one pixel and can
        // make one arm appear to have a larger center gap than the others.
        int centerX = (int) Math.round((normalizedX + 1.0D) * 0.5D * screenWidth);
        int centerY = (int) Math.round((1.0D - normalizedY) * 0.5D * screenHeight);
        drawMinimalReticle(event, centerX, centerY);
    }

    private static void drawMinimalReticle(RenderGuiOverlayEvent.Pre event, int centerX, int centerY) {
        var graphics = event.getGuiGraphics();
        int shadow = 0xB8000000;
        int light = 0xE6F4F6F7;

        // All four arms are built as exact 90-degree rotations of the same
        // rectangle. Using an even 2 px core around a shared pixel-grid center
        // avoids the one-pixel bias that made the left gap look wider.
        final int gap = 2;
        final int length = 5;
        final int halfCore = 1;   // 2 px core thickness
        final int halfShadow = 2; // 4 px dark backing thickness
        final int shadowOverhang = 1;
        final int near = gap;
        final int far = gap + length;

        // Top
        graphics.fill(centerX - halfShadow, centerY - far - shadowOverhang,
                centerX + halfShadow, centerY - near + shadowOverhang, shadow);
        graphics.fill(centerX - halfCore, centerY - far,
                centerX + halfCore, centerY - near, light);

        // Bottom (exact vertical mirror of top)
        graphics.fill(centerX - halfShadow, centerY + near - shadowOverhang,
                centerX + halfShadow, centerY + far + shadowOverhang, shadow);
        graphics.fill(centerX - halfCore, centerY + near,
                centerX + halfCore, centerY + far, light);

        // Left (top rotated 90 degrees)
        graphics.fill(centerX - far - shadowOverhang, centerY - halfShadow,
                centerX - near + shadowOverhang, centerY + halfShadow, shadow);
        graphics.fill(centerX - far, centerY - halfCore,
                centerX - near, centerY + halfCore, light);

        // Right (exact horizontal mirror of left)
        graphics.fill(centerX + near - shadowOverhang, centerY - halfShadow,
                centerX + far + shadowOverhang, centerY + halfShadow, shadow);
        graphics.fill(centerX + near, centerY - halfCore,
                centerX + far, centerY + halfCore, light);
    }

}
