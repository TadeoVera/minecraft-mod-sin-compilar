package com.santy.colgantes.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.santy.colgantes.ColgantesMod;
import com.santy.colgantes.entity.PenitenteEntity;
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
 * The Penitente: a towering, malformed humanoid with drawn-out proportions,
 * a narrow split face, exposed teeth and asymmetrical flesh growths. The pose
 * is hunched and predatory rather than a static stone-statue silhouette.
 */
public class PenitenteModel extends EntityModel<PenitenteEntity> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            new ResourceLocation(ColgantesMod.MODID, "penitente"), "main");

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart neck;
    private final ModelPart head;
    private final ModelPart jaw;
    private final ModelPart rightArm;
    private final ModelPart rightForearm;
    private final ModelPart leftArm;
    private final ModelPart leftForearm;
    private final ModelPart rightLeg;
    private final ModelPart rightShin;
    private final ModelPart leftLeg;
    private final ModelPart leftShin;

    public PenitenteModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.neck = body.getChild("neck");
        this.head = neck.getChild("head");
        this.jaw = head.getChild("jaw");
        this.rightArm = body.getChild("right_arm");
        this.rightForearm = rightArm.getChild("right_elbow").getChild("right_forearm");
        this.leftArm = body.getChild("left_arm");
        this.leftForearm = leftArm.getChild("left_elbow").getChild("left_forearm");
        this.rightLeg = body.getChild("right_leg");
        this.rightShin = rightLeg.getChild("right_knee").getChild("right_shin");
        this.leftLeg = body.getChild("left_leg");
        this.leftShin = leftLeg.getChild("left_knee").getChild("left_shin");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // A narrow, stretched torso with a gaunt waist. The broad square chest
        // from the previous version made the creature read as a stone statue.
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-6.8F, -28.0F, -5.1F, 13.6F, 28.0F, 10.2F)
                .texOffs(56, 0).addBox(-5.1F, -23.5F, -5.9F, 10.2F, 14.5F, 1.35F)
                .texOffs(88, 0).addBox(-5.0F, -3.5F, -4.8F, 10.0F, 6.5F, 9.6F)
                .texOffs(0, 48).addBox(-1.25F, -27.0F, 4.75F, 2.5F, 25.0F, 1.7F),
                PartPose.ZERO);

        // Uneven shoulder and back tissue: a raised mass on one side, a hollow
        // shoulder on the other, plus ribs visible beneath stretched skin.
        body.addOrReplaceChild("left_back_hump", CubeListBuilder.create().texOffs(56, 22)
                .addBox(3.2F, -30.0F, 1.1F, 7.0F, 12.5F, 6.7F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.10F, 0.0F, -0.16F));
        body.addOrReplaceChild("right_shoulder_mass", CubeListBuilder.create().texOffs(88, 22)
                .addBox(-11.0F, -26.0F, -6.7F, 6.5F, 10.0F, 12.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.08F, 0.0F, 0.10F));
        body.addOrReplaceChild("rib_left", CubeListBuilder.create().texOffs(56, 44)
                .addBox(-7.1F, -21.0F, -6.0F, 2.0F, 17.0F, 1.5F), PartPose.ZERO);
        body.addOrReplaceChild("rib_right", CubeListBuilder.create().texOffs(56, 44).mirror()
                .addBox(5.1F, -20.0F, -6.0F, 2.0F, 16.0F, 1.5F).mirror(false), PartPose.ZERO);
        body.addOrReplaceChild("sternum_fold", CubeListBuilder.create().texOffs(72, 44)
                .addBox(-2.3F, -24.0F, -6.35F, 4.6F, 16.0F, 1.0F), PartPose.ZERO);
        body.addOrReplaceChild("left_tendon", CubeListBuilder.create().texOffs(108, 44)
                .addBox(4.9F, -24.0F, -5.8F, 1.2F, 17.0F, 1.0F), PartPose.ZERO);
        body.addOrReplaceChild("right_tendon", CubeListBuilder.create().texOffs(108, 44).mirror()
                .addBox(-6.0F, -23.0F, -5.8F, 1.1F, 16.0F, 1.0F).mirror(false), PartPose.ZERO);

        PartDefinition neck = body.addOrReplaceChild("neck", CubeListBuilder.create()
                .texOffs(0, 82).addBox(-3.2F, -9.5F, -3.7F, 6.4F, 12.0F, 7.4F)
                .texOffs(34, 82).addBox(-2.2F, -12.5F, -3.4F, 4.4F, 6.5F, 6.8F),
                PartPose.offsetAndRotation(0.0F, -26.5F, -0.2F, 0.08F, 0.0F, 0.0F));

        // The head is deliberately narrower and longer. Its face is not a flat
        // rectangle: one temple is swollen, the other drawn tight, with a split
        // vertical mouth and uneven sockets instead of round Moai-like eyes.
        PartDefinition head = neck.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 100).addBox(-5.0F, -12.0F, -5.6F, 10.0F, 15.5F, 10.6F)
                .texOffs(80, 82).addBox(-5.7F, -7.6F, -4.8F, 2.5F, 8.0F, 8.8F)
                .texOffs(80, 82).addBox(3.2F, -9.0F, -4.7F, 2.7F, 8.5F, 8.7F)
                .texOffs(0, 64).addBox(-3.0F, -2.5F, -6.8F, 6.0F, 3.4F, 2.2F),
                PartPose.offset(0.0F, -8.8F, -1.0F));

        // Sunken, mismatched eye sockets. One is almost closed; the other has a
        // tiny wet-looking glint set deep inside it.
        head.addOrReplaceChild("left_eye_socket", CubeListBuilder.create().texOffs(140, 0)
                .addBox(-5.2F, -6.5F, -7.0F, 3.0F, 1.65F, 0.55F), PartPose.ZERO);
        head.addOrReplaceChild("right_eye_socket", CubeListBuilder.create().texOffs(152, 0)
                .addBox(1.9F, -7.1F, -6.95F, 2.45F, 1.3F, 0.55F), PartPose.ZERO);
        head.addOrReplaceChild("right_eye_glint", CubeListBuilder.create().texOffs(180, 0)
                .addBox(2.8F, -6.95F, -7.18F, 0.45F, 0.38F, 0.12F), PartPose.ZERO);

        // A collapsed nose ridge and a narrow vertical wound-like mouth, not a
        // flat horizontal line. These details break the statue-mask expression.
        head.addOrReplaceChild("nose_ridge", CubeListBuilder.create().texOffs(184, 0)
                .addBox(-0.75F, -5.2F, -7.25F, 1.25F, 4.2F, 0.9F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.04F, 0.0F, -0.08F));
        head.addOrReplaceChild("mouth_split", CubeListBuilder.create().texOffs(164, 0)
                .addBox(-1.45F, -1.6F, -7.15F, 2.9F, 7.4F, 0.6F), PartPose.ZERO);
        head.addOrReplaceChild("left_cheek_tear", CubeListBuilder.create().texOffs(192, 0)
                .addBox(-5.1F, -0.4F, -6.9F, 0.7F, 4.8F, 0.3F), PartPose.ZERO);

        PartDefinition jaw = head.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(42, 100)
                .addBox(-3.6F, -0.2F, -6.4F, 7.2F, 5.5F, 7.2F)
                .texOffs(96, 100).addBox(-2.4F, 3.8F, -5.9F, 4.8F, 2.2F, 6.4F),
                PartPose.offset(0.0F, 3.0F, -0.2F));

        // A few irregular teeth are visible only inside the split mouth. They
        // are small, stained and uneven, not a clean cartoon grin.
        head.addOrReplaceChild("upper_teeth", CubeListBuilder.create().texOffs(196, 0)
                .addBox(-1.2F, 1.4F, -7.42F, 0.75F, 1.25F, 0.45F)
                .addBox(0.35F, 1.8F, -7.42F, 0.7F, 0.9F, 0.45F), PartPose.ZERO);
        jaw.addOrReplaceChild("lower_teeth", CubeListBuilder.create().texOffs(200, 0)
                .addBox(-0.9F, -0.3F, -7.55F, 0.7F, 1.0F, 0.45F)
                .addBox(0.35F, -0.1F, -7.55F, 0.65F, 0.8F, 0.45F), PartPose.ZERO);

        // Arms are long and stringy. The right arm hangs lower and ends in a
        // broad, damaged hand; the left arm is thinner and held closer to the ribs.
        PartDefinition rightArm = body.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(64, 52).addBox(-2.8F, -1.8F, -3.4F, 5.6F, 15.5F, 6.8F)
                .texOffs(64, 80).addBox(-3.2F, 4.2F, -3.8F, 6.4F, 7.5F, 7.5F),
                PartPose.offset(-8.6F, -23.5F, 0.0F));
        PartDefinition rightElbow = rightArm.addOrReplaceChild("right_elbow", CubeListBuilder.create()
                .texOffs(88, 52).addBox(-2.6F, -2.8F, -2.9F, 5.2F, 5.8F, 5.8F),
                PartPose.offset(0.0F, 13.3F, 0.0F));
        PartDefinition rightForearm = rightElbow.addOrReplaceChild("right_forearm", CubeListBuilder.create()
                .texOffs(0, 74).addBox(-2.1F, 0.0F, -2.4F, 4.2F, 17.5F, 4.8F),
                PartPose.offset(0.0F, 1.0F, 0.0F));
        PartDefinition rightHand = rightForearm.addOrReplaceChild("right_hand", CubeListBuilder.create()
                .texOffs(30, 74).addBox(-3.0F, 0.0F, -3.2F, 6.0F, 5.7F, 6.4F),
                PartPose.offset(0.0F, 17.0F, 0.0F));
        addLargeFingers(rightHand, "right_fingers");

        PartDefinition leftArm = body.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(64, 96).addBox(-2.3F, -1.8F, -2.9F, 4.6F, 13.5F, 5.8F),
                PartPose.offset(8.0F, -24.0F, 0.0F));
        PartDefinition leftElbow = leftArm.addOrReplaceChild("left_elbow", CubeListBuilder.create()
                .texOffs(96, 52).addBox(-2.2F, -2.6F, -2.7F, 4.4F, 5.2F, 5.4F),
                PartPose.offset(0.0F, 10.8F, 0.0F));
        PartDefinition leftForearm = leftElbow.addOrReplaceChild("left_forearm", CubeListBuilder.create()
                .texOffs(32, 86).addBox(-1.8F, 0.0F, -2.2F, 3.6F, 15.0F, 4.4F),
                PartPose.offset(0.0F, 0.8F, 0.0F));
        PartDefinition leftHand = leftForearm.addOrReplaceChild("left_hand", CubeListBuilder.create()
                .texOffs(32, 104).addBox(-2.7F, 0.0F, -2.8F, 5.4F, 5.0F, 5.6F),
                PartPose.offset(0.0F, 14.5F, 0.0F));
        addLargeFingers(leftHand, "left_fingers");

        PartDefinition rightLeg = body.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(0, 48).addBox(-3.0F, 0.0F, -3.4F, 6.0F, 15.0F, 6.8F),
                PartPose.offset(-3.8F, -1.0F, 0.0F));
        PartDefinition rightKnee = rightLeg.addOrReplaceChild("right_knee", CubeListBuilder.create()
                .texOffs(40, 48).addBox(-2.8F, -2.8F, -3.2F, 5.6F, 5.5F, 6.4F),
                PartPose.offset(0.0F, 14.0F, 0.0F));
        PartDefinition rightShin = rightKnee.addOrReplaceChild("right_shin", CubeListBuilder.create()
                .texOffs(48, 96).addBox(-2.0F, 0.0F, -2.3F, 4.0F, 16.5F, 4.6F),
                PartPose.offset(0.0F, 1.0F, 0.0F));
        rightShin.addOrReplaceChild("right_foot", CubeListBuilder.create().texOffs(96, 0)
                .addBox(-3.0F, 0.0F, -5.6F, 6.0F, 3.8F, 9.5F), PartPose.offset(0.0F, 15.8F, -0.4F));

        PartDefinition leftLeg = body.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(0, 64).addBox(-2.5F, 0.0F, -3.0F, 5.0F, 13.0F, 6.0F),
                PartPose.offset(3.8F, -1.0F, 0.35F));
        PartDefinition leftKnee = leftLeg.addOrReplaceChild("left_knee", CubeListBuilder.create()
                .texOffs(40, 64).addBox(-2.4F, -2.5F, -2.9F, 4.8F, 5.0F, 5.8F),
                PartPose.offset(0.0F, 12.0F, 0.0F));
        PartDefinition leftShin = leftKnee.addOrReplaceChild("left_shin", CubeListBuilder.create()
                .texOffs(48, 78).addBox(-1.8F, 0.0F, -2.0F, 3.6F, 15.5F, 4.0F),
                PartPose.offset(0.0F, 1.0F, 0.0F));
        leftShin.addOrReplaceChild("left_foot", CubeListBuilder.create().texOffs(96, 18)
                .addBox(-2.7F, 0.0F, -5.2F, 5.4F, 3.4F, 8.8F), PartPose.offset(0.0F, 14.6F, -0.45F));

        return LayerDefinition.create(mesh, 256, 256);
    }

    private static void addLargeFingers(PartDefinition hand, String name) {
        hand.addOrReplaceChild(name + "_a", CubeListBuilder.create().texOffs(112, 0)
                .addBox(-0.8F, 0.0F, -0.8F, 1.6F, 6.7F, 1.6F), PartPose.offset(-1.9F, 4.1F, -1.5F));
        hand.addOrReplaceChild(name + "_b", CubeListBuilder.create().texOffs(112, 8)
                .addBox(-0.8F, 0.0F, -0.8F, 1.6F, 7.4F, 1.6F), PartPose.offset(0.0F, 4.1F, -1.9F));
        hand.addOrReplaceChild(name + "_c", CubeListBuilder.create().texOffs(112, 16)
                .addBox(-0.8F, 0.0F, -0.8F, 1.6F, 6.0F, 1.6F), PartPose.offset(1.9F, 4.1F, -1.5F));
    }

    @Override
    public void setupAnim(PenitenteEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        float walk = Mth.clamp(limbSwingAmount, 0.0F, 1.0F);
        float phase = limbSwing * 0.34F;
        float pursuit = entity.getTarget() != null ? 1.0F : 0.0F;
        float slowPulse = Mth.sin(ageInTicks * 0.035F);

        // The whole upper body leans forward; when it has a target, the neck
        // stretches and the jaw opens slightly as if breathing through the slit.
        body.xRot = 0.34F + slowPulse * 0.025F + 0.10F * pursuit;
        body.yRot = Mth.sin(ageInTicks * 0.018F) * 0.018F;
        body.zRot = Mth.sin(ageInTicks * 0.022F) * 0.018F;

        neck.xRot = -0.24F - 0.075F * pursuit + Mth.sin(ageInTicks * 0.052F) * 0.025F;
        head.xRot = 0.10F + headPitch * Mth.DEG_TO_RAD * 0.16F
                + Mth.sin(ageInTicks * 0.061F) * 0.025F - 0.045F * pursuit;
        head.yRot = netHeadYaw * Mth.DEG_TO_RAD * 0.18F;
        head.zRot = Mth.sin(ageInTicks * 0.026F) * 0.035F;
        jaw.xRot = 0.18F + Mth.sin(ageInTicks * 0.055F) * 0.055F + 0.14F * pursuit;

        // Uneven, low-hanging arms. The creature doesn't march like a golem:
        // one hand drags, the other twitches close to the ribs.
        rightArm.xRot = -0.34F + Mth.cos(phase + Mth.PI) * 0.38F * walk;
        leftArm.xRot = 0.22F + Mth.cos(phase) * 0.26F * walk;
        rightArm.zRot = -0.17F + Mth.sin(ageInTicks * 0.035F) * 0.025F;
        leftArm.zRot = 0.13F + Mth.sin(ageInTicks * 0.047F) * 0.028F;
        rightForearm.xRot = 0.52F + 0.22F * walk + Mth.sin(phase + 0.5F) * 0.11F;
        leftForearm.xRot = 0.28F + Mth.sin(phase + 1.0F) * 0.13F * walk;

        rightLeg.xRot = Mth.cos(phase) * 0.40F * walk;
        leftLeg.xRot = Mth.cos(phase + Mth.PI) * 0.36F * walk;
        rightShin.xRot = 0.18F + Mth.sin(phase + 1.0F) * 0.25F * walk;
        leftShin.xRot = 0.15F + Mth.sin(phase + Mth.PI + 1.0F) * 0.22F * walk;

        float attack = entity.getAttackAnim(0.0F);
        if (attack > 0.0F) {
            float swing = Mth.sin(Mth.sqrt(attack) * Mth.PI);
            body.yRot = -0.28F * swing;
            rightArm.xRot = -1.70F * swing - 0.32F;
            rightForearm.xRot = -0.48F * swing + 0.32F;
            head.xRot -= 0.10F * swing;
            jaw.xRot += 0.12F * swing;
        }
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight,
                               int packedOverlay, float red, float green, float blue, float alpha) {
        root.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
