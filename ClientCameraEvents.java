package com.santy.colgantes.client;

import com.santy.colgantes.ColgantesMod;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ColgantesMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class ClientCameraEvents {
    // Move the camera to the player's actual screen-right side. Minecraft's
    // camera-left basis is the opposite of the intuitive world X direction.
    private static final double SHOULDER_OFFSET = 0.82D;
    private static final double RUN_IN_DISTANCE = 0.42D;
    private static final double CAMERA_CLOSER_DISTANCE = 0.62D;
    private static final double CAMERA_WALL_MARGIN = 0.10D;

    private static net.minecraft.client.multiplayer.ClientLevel lastLevel;
    private static boolean cinematicEnabled = true;

    // Smoothed on client ticks so changes in speed do not make the camera snap.
    private static float movementBlend;
    private static float runBlend;
    private static float gaitPhase;
    private static double currentFov = 70.0D;

    private ClientCameraEvents() { }

    public static boolean isCinematicEnabled() {
        return cinematicEnabled;
    }

    public static double getCurrentFov() {
        return currentFov;
    }

    @SubscribeEvent
    public static void onComputeFov(ViewportEvent.ComputeFov event) {
        currentFov = event.getFOV();
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null) {
            lastLevel = null;
            movementBlend = 0.0F;
            runBlend = 0.0F;
            gaitPhase = 0.0F;
            return;
        }

        if (lastLevel != minecraft.level) {
            lastLevel = minecraft.level;
            cinematicEnabled = true;
            movementBlend = 0.0F;
            runBlend = 0.0F;
            gaitPhase = 0.0F;
            minecraft.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        }

        while (ClientCameraKey.TOGGLE_CINEMATIC_CAMERA.consumeClick()) {
            cinematicEnabled = !cinematicEnabled;
            minecraft.options.setCameraType(cinematicEnabled
                    ? CameraType.THIRD_PERSON_BACK : CameraType.FIRST_PERSON);
            minecraft.player.displayClientMessage(Component.literal(cinematicEnabled
                    ? "Cámara cinematográfica: activada" : "Cámara cinematográfica: desactivada")
                    .withStyle(cinematicEnabled ? ChatFormatting.GRAY : ChatFormatting.YELLOW), true);
        }

        // Use horizontal velocity to distinguish standing, walking and sprinting.
        Vec3 velocity = minecraft.player.getDeltaMovement();
        double horizontalSpeed = Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z);
        boolean grounded = minecraft.player.onGround()
                && !minecraft.player.isPassenger()
                && !minecraft.player.isSwimming();

        float movementTarget = grounded
                ? Mth.clamp((float) (horizontalSpeed / 0.13D), 0.0F, 1.0F)
                : 0.0F;
        if (horizontalSpeed < 0.008D) movementTarget = 0.0F;

        float runTarget = grounded && minecraft.player.isSprinting() ? movementTarget : 0.0F;
        movementBlend = Mth.lerp(0.24F, movementBlend, movementTarget);
        runBlend = Mth.lerp(0.20F, runBlend, runTarget);

        // One smooth gait phase drives the tiny walking bob and the stronger sprint bob.
        gaitPhase += (0.22F + 0.14F * runBlend) * movementBlend;
        float twoPi = (float) (Math.PI * 2.0D);
        if (gaitPhase > twoPi * 1000.0F) gaitPhase %= twoPi;
    }

    @SubscribeEvent
    public static void onCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!cinematicEnabled || minecraft.player == null || minecraft.level == null
                || minecraft.options.getCameraType() != CameraType.THIRD_PERSON_BACK) return;

        float partial = (float) event.getPartialTick();
        float run = Mth.clamp(runBlend, 0.0F, 1.0F);
        float moving = Mth.clamp(movementBlend, 0.0F, 1.0F);
        float phase = gaitPhase + partial * (0.22F + 0.14F * run) * moving;

        // Very restrained footsteps while walking; a more noticeable, still soft
        // up/down and side-to-side gait while sprinting.
        float verticalAmount = 0.006F + 0.027F * run;
        float lateralAmount = 0.003F + 0.014F * run;
        float verticalBob = Mth.sin(phase * 2.0F) * verticalAmount * moving;
        float lateralSway = Mth.cos(phase) * lateralAmount * moving;
        float rollSway = Mth.sin(phase) * (0.10F + 0.48F * run) * moving;
        float pitchSway = Mth.cos(phase * 2.0F) * (0.04F + 0.16F * run) * moving;

        event.setRoll(event.getRoll() + rollSway);
        event.setPitch(event.getPitch() + pitchSway);

        float yawRadians = event.getYaw() * Mth.DEG_TO_RAD;
        float pitchRadians = event.getPitch() * Mth.DEG_TO_RAD;

        // Camera-local right and forward vectors. The lateral offset moves the
        // camera to the player's right, leaving the avatar visibly left of center.
        // In Minecraft's third-person-back view, screen-right points toward
        // negative world X when yaw is zero. Using the opposite basis was the
        // reason the previous camera put the avatar on the right of the frame.
        Vec3 right = new Vec3(-Mth.cos(yawRadians), 0.0D, -Mth.sin(yawRadians));
        Vec3 forward = new Vec3(
                -Mth.sin(yawRadians) * Mth.cos(pitchRadians),
                -Mth.sin(pitchRadians),
                Mth.cos(yawRadians) * Mth.cos(pitchRadians)
        ).normalize();

        Vec3 cameraStart = event.getCamera().getPosition();
        Vec3 shoulderOffset = right.scale(SHOULDER_OFFSET);

        // Keep the shoulder shift from cutting through a nearby wall or pillar.
        Vec3 shoulderTarget = cameraStart.add(shoulderOffset);
        BlockHitResult wall = minecraft.level.clip(new ClipContext(
                cameraStart,
                shoulderTarget,
                ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE,
                minecraft.player
        ));
        if (wall.getType() != HitResult.Type.MISS) {
            double available = Math.max(0.0D,
                    cameraStart.distanceTo(wall.getLocation()) - CAMERA_WALL_MARGIN);
            shoulderOffset = shoulderOffset.normalize().scale(Math.min(SHOULDER_OFFSET, available));
        }

        // Sprinting gently shortens the camera distance; walking keeps the normal
        // third-person distance. This is a positional zoom, not an FOV distortion.
        Vec3 runIn = forward.scale(RUN_IN_DISTANCE * run);
        // Bring the shoulder camera closer without changing FOV.
        Vec3 closer = forward.scale(CAMERA_CLOSER_DISTANCE);
        Vec3 gaitOffset = right.scale(lateralSway).add(0.0D, verticalBob, 0.0D);
        Vec3 desiredCamera = cameraStart.add(shoulderOffset).add(runIn).add(closer).add(gaitOffset);
        event.getCamera().setPosition(desiredCamera.x, desiredCamera.y, desiredCamera.z);
    }
}
