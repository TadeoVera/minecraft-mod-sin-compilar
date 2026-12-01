package com.santy.colgantes.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.santy.colgantes.ColgantesMod;
import com.santy.colgantes.entity.ColganteEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * Tall, gaunt humanoid horror creature. Its silhouette is deliberately organic:
 * a restrained forward hunch, a smooth hornless skull and long articulated limbs.
 */
public class ColganteModel extends EntityModel<ColganteEntity> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            new ResourceLocation(ColgantesMod.MODID, "colgante"), "main");

    private final ModelPart root;
    private final ModelPart torso;
    private final ModelPart pelvis;
    private final ModelPart neck;
    private final ModelPart head;
    private final ModelPart jaw;
    private final ModelPart leftArm;
    private final ModelPart leftForearm;
    private final ModelPart rightArm;
    private final ModelPart rightForearm;
    private final ModelPart leftThigh;
    private final ModelPart leftShin;
    private final ModelPart rightThigh;
    private final ModelPart rightShin;

    public ColganteModel(ModelPart root) {
        this.root = root;
        this.torso = root.getChild("torso");
        this.pelvis = torso.getChild("pelvis");
        this.neck = torso.getChild("neck");
        this.head = neck.getChild("head");
        this.jaw = head.getChild("jaw");
        this.leftArm = torso.getChild("left_arm");
        this.leftForearm = leftArm.getChild("left_elbow").getChild("left_forearm");
        this.rightArm = torso.getChild("right_arm");
        this.rightForearm = rightArm.getChild("right_elbow").getChild("right_forearm");
        this.leftThigh = pelvis.getChild("left_thigh");
        this.leftShin = leftThigh.getChild("left_knee").getChild("left_shin");
        this.rightThigh = pelvis.getChild("right_thigh");
        this.rightShin = rightThigh.getChild("right_knee").getChild("right_shin");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition torso = root.addOrReplaceChild("torso", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.7F, -8.0F, -2.55F, 7.4F, 12.8F, 5.1F)
                .texOffs(28, 0).addBox(-4.1F, -6.2F, -2.95F, 8.2F, 5.6F, 0.8F)
                .texOffs(48, 0).addBox(-2.8F, -4.7F, 1.9F, 5.6F, 8.4F, 1.5F)
                .texOffs(0, 22).addBox(-0.8F, -8.5F, -0.75F, 1.6F, 13.0F, 1.5F),
                PartPose.offset(0.0F, 8.5F, 0.0F));

        // Subtle rib and spine relief keeps the silhouette gaunt without making it skeletal-animal.
        torso.addOrReplaceChild("left_ribs", CubeListBuilder.create().texOffs(24, 22)
                .addBox(-4.25F, -4.0F, -2.45F, 0.65F, 6.8F, 4.8F), PartPose.ZERO);
        torso.addOrReplaceChild("right_ribs", CubeListBuilder.create().texOffs(24, 22).mirror()
                .addBox(3.6F, -4.4F, -2.45F, 0.65F, 6.5F, 4.8F).mirror(false), PartPose.ZERO);
        torso.addOrReplaceChild("spine_knots", CubeListBuilder.create().texOffs(40, 22)
                .addBox(-0.8F, -6.5F, 2.15F, 1.6F, 10.0F, 0.8F), PartPose.ZERO);

        PartDefinition pelvis = torso.addOrReplaceChild("pelvis", CubeListBuilder.create()
                .texOffs(56, 22).addBox(-3.6F, -1.5F, -2.5F, 7.2F, 5.5F, 5.0F)
                .texOffs(80, 22).addBox(-2.3F, -2.2F, -2.9F, 4.6F, 2.2F, 5.8F),
                PartPose.offset(0.0F, 4.0F, 0.45F));

        PartDefinition neck = torso.addOrReplaceChild("neck", CubeListBuilder.create()
                .texOffs(0, 44).addBox(-1.8F, -4.7F, -2.0F, 3.6F, 6.6F, 4.0F)
                .texOffs(20, 44).addBox(-1.35F, -6.1F, -2.2F, 2.7F, 3.0F, 3.5F),
                PartPose.offset(0.0F, -6.5F, -1.25F));

        PartDefinition head = neck.addOrReplaceChild("head", CubeListBuilder.create()
                // Smooth, elongated human skull: no antlers, horns or deer muzzle.
                .texOffs(36, 44).addBox(-3.0F, -3.6F, -3.35F, 6.0F, 6.5F, 6.2F)
                .texOffs(64, 44).addBox(-2.45F, -1.35F, -4.05F, 4.9F, 3.6F, 1.25F)
                .texOffs(84, 44).addBox(-2.8F, -2.8F, -2.85F, 5.6F, 1.15F, 2.3F),
                PartPose.offset(0.0F, -4.0F, -1.25F));
        head.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(0, 60)
                .addBox(-1.9F, -0.1F, -3.9F, 3.8F, 1.55F, 3.4F)
                .texOffs(20, 60).addBox(-1.05F, 0.8F, -3.65F, 0.55F, 0.9F, 0.55F)
                .addBox(0.5F, 0.8F, -3.65F, 0.55F, 0.9F, 0.55F),
                PartPose.offset(0.0F, 1.65F, -0.15F));
        head.addOrReplaceChild("left_socket", CubeListBuilder.create().texOffs(28, 60)
                .addBox(-2.55F, -1.75F, -3.48F, 1.15F, 0.85F, 0.22F), PartPose.ZERO);
        head.addOrReplaceChild("right_socket", CubeListBuilder.create().texOffs(32, 60)
                .addBox(1.4F, -1.75F, -3.48F, 1.15F, 0.85F, 0.22F), PartPose.ZERO);
        head.addOrReplaceChild("nose_ridge", CubeListBuilder.create().texOffs(28, 62)
                .addBox(-0.42F, -1.1F, -3.64F, 0.84F, 1.8F, 0.38F), PartPose.ZERO);

        // Long, human-like arms with shoulder, elbow, wrist and separated fingers.
        PartDefinition leftArm = torso.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(40, 64).addBox(-1.25F, -0.8F, -1.5F, 2.5F, 8.8F, 3.0F)
                .texOffs(52, 64).addBox(-1.5F, 0.0F, -1.7F, 3.0F, 5.0F, 3.4F),
                PartPose.offset(-4.35F, -5.1F, -0.1F));
        PartDefinition leftElbow = leftArm.addOrReplaceChild("left_elbow", CubeListBuilder.create()
                .texOffs(64, 64).addBox(-1.3F, -1.1F, -1.35F, 2.6F, 2.3F, 2.7F),
                PartPose.offset(0.0F, 7.7F, 0.0F));
        PartDefinition leftForearm = leftElbow.addOrReplaceChild("left_forearm", CubeListBuilder.create()
                .texOffs(76, 64).addBox(-1.0F, 0.0F, -1.15F, 2.0F, 8.2F, 2.3F),
                PartPose.offset(0.0F, 0.45F, 0.0F));
        PartDefinition leftWrist = leftForearm.addOrReplaceChild("left_wrist", CubeListBuilder.create()
                .texOffs(88, 64).addBox(-1.0F, -0.5F, -1.2F, 2.0F, 1.6F, 2.4F),
                PartPose.offset(0.0F, 7.9F, 0.0F));
        addClaws(leftWrist, "left_claws", 1.0F);

        PartDefinition rightArm = torso.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(40, 78).addBox(-1.25F, -0.8F, -1.5F, 2.5F, 8.0F, 3.0F),
                PartPose.offset(4.35F, -5.1F, 0.0F));
        PartDefinition rightElbow = rightArm.addOrReplaceChild("right_elbow", CubeListBuilder.create()
                .texOffs(64, 78).addBox(-1.3F, -1.1F, -1.35F, 2.6F, 2.3F, 2.7F),
                PartPose.offset(0.0F, 7.4F, 0.0F));
        PartDefinition rightForearm = rightElbow.addOrReplaceChild("right_forearm", CubeListBuilder.create()
                .texOffs(76, 78).addBox(-1.0F, 0.0F, -1.15F, 2.0F, 8.6F, 2.3F),
                PartPose.offset(0.0F, 0.45F, 0.0F));
        PartDefinition rightWrist = rightForearm.addOrReplaceChild("right_wrist", CubeListBuilder.create()
                .texOffs(88, 78).addBox(-1.0F, -0.5F, -1.2F, 2.0F, 1.6F, 2.4F),
                PartPose.offset(0.0F, 8.25F, 0.0F));
        addClaws(rightWrist, "right_claws", -1.0F);

        // Long, lean legs with distinct knees, ankles and natural feet.
        PartDefinition leftThigh = pelvis.addOrReplaceChild("left_thigh", CubeListBuilder.create()
                .texOffs(0, 84).addBox(-1.4F, 0.0F, -1.5F, 2.8F, 6.7F, 3.0F),
                PartPose.offset(-2.45F, 2.5F, 0.0F));
        PartDefinition leftKnee = leftThigh.addOrReplaceChild("left_knee", CubeListBuilder.create()
                .texOffs(16, 84).addBox(-1.35F, -0.9F, -1.4F, 2.7F, 2.0F, 2.8F),
                PartPose.offset(0.0F, 6.2F, 0.0F));
        PartDefinition leftShin = leftKnee.addOrReplaceChild("left_shin", CubeListBuilder.create()
                .texOffs(32, 84).addBox(-0.85F, 0.0F, -0.9F, 1.7F, 8.3F, 1.8F),
                PartPose.offset(0.0F, 0.65F, 0.0F));
        PartDefinition leftAnkle = leftShin.addOrReplaceChild("left_ankle", CubeListBuilder.create()
                .texOffs(44, 84).addBox(-0.9F, -0.5F, -1.0F, 1.8F, 1.5F, 2.0F),
                PartPose.offset(0.0F, 8.0F, 0.0F));
        PartDefinition leftFoot = leftAnkle.addOrReplaceChild("left_foot", CubeListBuilder.create().texOffs(56, 84)
                .addBox(-1.0F, -0.15F, -2.45F, 2.0F, 1.35F, 3.55F),
                PartPose.offset(0.0F, 0.35F, -0.1F));
        leftFoot.addOrReplaceChild("left_toes", CubeListBuilder.create().texOffs(76, 84)
                .addBox(-0.9F, 0.15F, -2.8F, 0.55F, 0.55F, 1.15F)
                .addBox(-0.25F, 0.12F, -3.0F, 0.5F, 0.58F, 1.35F)
                .addBox(0.35F, 0.15F, -2.75F, 0.55F, 0.55F, 1.1F), PartPose.ZERO);

        PartDefinition rightThigh = pelvis.addOrReplaceChild("right_thigh", CubeListBuilder.create()
                .texOffs(0, 98).addBox(-1.4F, 0.0F, -1.5F, 2.8F, 6.5F, 3.0F),
                PartPose.offset(2.45F, 2.5F, 0.0F));
        PartDefinition rightKnee = rightThigh.addOrReplaceChild("right_knee", CubeListBuilder.create()
                .texOffs(16, 98).addBox(-1.35F, -0.9F, -1.4F, 2.7F, 2.0F, 2.8F),
                PartPose.offset(0.0F, 6.0F, 0.0F));
        PartDefinition rightShin = rightKnee.addOrReplaceChild("right_shin", CubeListBuilder.create()
                .texOffs(32, 98).addBox(-0.85F, 0.0F, -0.9F, 1.7F, 8.4F, 1.8F),
                PartPose.offset(0.0F, 0.65F, 0.0F));
        PartDefinition rightAnkle = rightShin.addOrReplaceChild("right_ankle", CubeListBuilder.create()
                .texOffs(44, 98).addBox(-0.9F, -0.5F, -1.0F, 1.8F, 1.5F, 2.0F),
                PartPose.offset(0.0F, 8.0F, 0.0F));
        PartDefinition rightFoot = rightAnkle.addOrReplaceChild("right_foot", CubeListBuilder.create().texOffs(56, 98)
                .addBox(-1.0F, -0.15F, -2.45F, 2.0F, 1.35F, 3.55F),
                PartPose.offset(0.0F, 0.35F, -0.1F));
        rightFoot.addOrReplaceChild("right_toes", CubeListBuilder.create().texOffs(76, 98)
                .addBox(-0.9F, 0.15F, -2.8F, 0.55F, 0.55F, 1.15F)
                .addBox(-0.25F, 0.12F, -3.0F, 0.5F, 0.58F, 1.35F)
                .addBox(0.35F, 0.15F, -2.75F, 0.55F, 0.55F, 1.1F), PartPose.ZERO);

        return LayerDefinition.create(mesh, 128, 128);
    }

    private static void addClaws(PartDefinition wrist, String name, float side) {
        wrist.addOrReplaceChild(name + "_thumb", CubeListBuilder.create().texOffs(96, 64)
                .addBox(-0.25F, 0.0F, -0.4F, 0.7F, 3.2F, 0.7F),
                PartPose.offsetAndRotation(side * 0.8F, 0.6F, -0.2F, 0.0F, 0.0F, side * 0.55F));
        wrist.addOrReplaceChild(name + "_finger_a", CubeListBuilder.create().texOffs(100, 64)
                .addBox(-0.3F, 0.0F, -0.35F, 0.65F, 4.1F, 0.65F),
                PartPose.offset(-0.65F, 0.55F, -0.35F));
        wrist.addOrReplaceChild(name + "_finger_b", CubeListBuilder.create().texOffs(104, 64)
                .addBox(-0.3F, 0.0F, -0.35F, 0.65F, 4.7F, 0.65F),
                PartPose.offset(0.0F, 0.55F, -0.4F));
        wrist.addOrReplaceChild(name + "_finger_c", CubeListBuilder.create().texOffs(108, 64)
                .addBox(-0.3F, 0.0F, -0.35F, 0.65F, 3.8F, 0.65F),
                PartPose.offset(0.65F, 0.55F, -0.2F));
    }

    @Override
    public void setupAnim(ColganteEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        float speed = Mth.clamp(limbSwingAmount, 0.0F, 1.0F);
        double horizontal = Math.sqrt(entity.getDeltaMovement().x * entity.getDeltaMovement().x
                + entity.getDeltaMovement().z * entity.getDeltaMovement().z);
        float run = Mth.clamp((float) (horizontal * 5.5D), 0.0F, 1.0F);
        boolean jumping = !entity.onGround() && entity.getDeltaMovement().y > 0.14D;
        float phase = limbSwing * 0.72F;
        float breath = Mth.sin(ageInTicks * 0.075F) * 0.028F;

        // Natural, restrained forward lean instead of the previous 45-degree tilt.
        // The chest stays mostly upright while the neck and head lead the movement.
        float idleHunch = 0.48F;
        float chaseHunch = 0.66F;
        torso.xRot = Mth.lerp(run, idleHunch, chaseHunch) + breath;
        if (jumping) torso.xRot = 0.28F + breath * 0.35F;
        if (entity.isLatched()) torso.xRot = 0.54F + breath;
        torso.yRot = Mth.sin(ageInTicks * 0.027F) * 0.022F + Mth.sin(phase) * 0.018F * speed;
        torso.zRot = Mth.sin(ageInTicks * 0.045F) * 0.012F;

        neck.xRot = -0.28F + Mth.sin(ageInTicks * 0.052F) * 0.055F - run * 0.13F;
        head.xRot = 0.12F + headPitch * Mth.DEG_TO_RAD * 0.36F
                + Mth.sin(ageInTicks * 0.11F) * 0.022F;
        head.yRot = netHeadYaw * Mth.DEG_TO_RAD * 0.62F;
        jaw.xRot = 0.08F + Mth.sin(ageInTicks * 0.18F) * 0.075F + run * 0.08F;

        float gait = (0.78F * run) + (0.08F * speed);
        leftArm.xRot = -0.34F + Mth.cos(phase + Mth.PI) * gait - run * 0.42F;
        rightArm.xRot = -0.40F + Mth.cos(phase) * gait - run * 0.38F;
        leftForearm.xRot = 0.04F + 0.38F * run + Mth.sin(phase + 0.6F) * 0.16F * run;
        rightForearm.xRot = 0.12F + 0.34F * run + Mth.sin(phase + Mth.PI + 0.6F) * 0.16F * run;

        leftThigh.xRot = 0.025F + Mth.cos(phase + Mth.PI) * 0.48F * run;
        rightThigh.xRot = -0.015F + Mth.cos(phase) * 0.48F * run;
        leftShin.xRot = 0.10F + Mth.sin(phase + 0.5F) * 0.52F * run;
        rightShin.xRot = 0.12F + Mth.sin(phase + Mth.PI + 0.5F) * 0.52F * run;

        if (jumping) {
            leftArm.xRot = -1.10F;
            rightArm.xRot = -0.92F;
            leftForearm.xRot = -0.55F;
            rightForearm.xRot = -0.72F;
            leftThigh.xRot = -0.48F;
            rightThigh.xRot = -0.28F;
            leftShin.xRot = 0.72F;
            rightShin.xRot = 0.62F;
            neck.xRot = -0.24F;
            jaw.xRot = 0.34F;
        }

        if (entity.isLatched()) {
            leftArm.xRot = -1.25F + Mth.sin(ageInTicks * 0.25F) * 0.16F;
            rightArm.xRot = -1.05F - Mth.sin(ageInTicks * 0.23F) * 0.14F;
            leftForearm.xRot = 0.72F;
            rightForearm.xRot = 0.62F;
            leftThigh.xRot = 0.68F;
            rightThigh.xRot = 0.48F;
            jaw.xRot = 0.52F + Mth.sin(ageInTicks * 0.25F) * 0.10F;
        }

        pelvis.xRot = 0.015F + Mth.sin(ageInTicks * 0.09F) * 0.015F;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight,
                               int packedOverlay, float red, float green, float blue, float alpha) {
        root.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
