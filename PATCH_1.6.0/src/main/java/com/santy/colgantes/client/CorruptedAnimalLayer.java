package com.santy.colgantes.client;

import com.santy.colgantes.ColgantesMod;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.Fox;
import net.minecraft.world.entity.animal.MushroomCow;
import net.minecraft.world.entity.animal.Ocelot;
import net.minecraft.world.entity.animal.Panda;
import net.minecraft.world.entity.animal.Parrot;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.animal.PolarBear;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.animal.Turtle;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.entity.animal.camel.Camel;
import net.minecraft.world.entity.animal.frog.Frog;
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraft.world.entity.animal.horse.Donkey;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.animal.horse.Llama;
import net.minecraft.world.entity.animal.horse.Mule;

/** Adds an organic wound/necrosis overlay to the original animal model and UV skin. */
public final class CorruptedAnimalLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
    public CorruptedAnimalLayer(RenderLayerParent<T, M> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffers, int packedLight, T entity,
                       float limbSwing, float limbSwingAmount, float partialTick,
                       float ageInTicks, float netHeadYaw, float headPitch) {
        if (!(entity instanceof Animal animal) || !animal.isAggressive() || !isNight(animal)) return;
        String skin = textureKey(animal);
        if (skin == null) return;
        ResourceLocation texture = new ResourceLocation(ColgantesMod.MODID,
                "textures/entity/mutated_animals/" + skin + ".png");
        VertexConsumer consumer = buffers.getBuffer(RenderType.entityTranslucent(texture));
        getParentModel().renderToBuffer(poseStack, consumer, packedLight,
                OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
    }

    private static boolean isNight(Animal animal) {
        long time = Math.floorMod(animal.level().getDayTime(), 24000L);
        return animal.level().dimension() == net.minecraft.world.level.Level.OVERWORLD
                && time >= 13000L && time < 23000L;
    }

    private static String textureKey(Animal animal) {
        if (animal instanceof MushroomCow) return "mooshroom";
        if (animal instanceof Cow) return "cow";
        if (animal instanceof Pig) return "pig";
        if (animal instanceof Chicken) return "chicken";
        if (animal instanceof Sheep) return "sheep";
        if (animal instanceof Wolf) return "wolf";
        if (animal instanceof Cat) return "cat";
        if (animal instanceof Ocelot) return "ocelot";
        if (animal instanceof Rabbit) return "rabbit";
        if (animal instanceof Fox) return "fox";
        if (animal instanceof Goat) return "goat";
        if (animal instanceof PolarBear) return "polar_bear";
        if (animal instanceof Panda) return "panda";
        if (animal instanceof Donkey) return "donkey";
        if (animal instanceof Mule) return "mule";
        if (animal instanceof Llama) return "llama";
        if (animal instanceof Horse) return "horse";
        if (animal instanceof Parrot) return "parrot";
        if (animal instanceof Turtle) return "turtle";
        if (animal instanceof Bee) return "bee";
        if (animal instanceof Axolotl) return "axolotl";
        if (animal instanceof Frog) return "frog";
        if (animal instanceof Camel) return "camel";
        return null;
    }
}
