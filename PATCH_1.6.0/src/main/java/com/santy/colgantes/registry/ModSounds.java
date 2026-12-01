package com.santy.colgantes.registry;

import com.santy.colgantes.ColgantesMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, ColgantesMod.MODID);

    public static final RegistryObject<SoundEvent> COLGANTE_SPAWN = sound("colgante_spawn");
    public static final RegistryObject<SoundEvent> COLGANTE_CHASE = sound("colgante_chase");
    public static final RegistryObject<SoundEvent> COLGANTE_AMBIENT = sound("colgante_ambient");
    public static final RegistryObject<SoundEvent> CORRUPTED_ANIMAL_SCREECH = sound("corrupted_animal_screech");
    public static final RegistryObject<SoundEvent> CORRUPTED_ANIMAL_RADIO = sound("corrupted_animal_radio");
    public static final RegistryObject<SoundEvent> COLGANTE_HURT = sound("colgante_hurt");
    public static final RegistryObject<SoundEvent> COLGANTE_LATCH = sound("colgante_latch");
    public static final RegistryObject<SoundEvent> COLGANTE_ON_PLAYER = sound("colgante_on_player");
    public static final RegistryObject<SoundEvent> COLGANTE_RELEASE = sound("colgante_release");
    public static final RegistryObject<SoundEvent> COLGANTE_DEATH = sound("colgante_death");

    public static final RegistryObject<SoundEvent> PENITENTE_SPAWN = sound("penitente_spawn");
    public static final RegistryObject<SoundEvent> PENITENTE_ROAR = sound("penitente_roar");
    public static final RegistryObject<SoundEvent> PENITENTE_AMBIENT = sound("penitente_ambient");
    public static final RegistryObject<SoundEvent> PENITENTE_ATTACK = sound("penitente_attack");
    public static final RegistryObject<SoundEvent> PENITENTE_HURT = sound("penitente_hurt");
    public static final RegistryObject<SoundEvent> PENITENTE_DEATH = sound("penitente_death");

    // Compatibility aliases retained for older source references.
    public static final RegistryObject<SoundEvent> COLGANTE_SCREAM = COLGANTE_CHASE;
    public static final RegistryObject<SoundEvent> COLGANTE_FALL = COLGANTE_DEATH;

    private static RegistryObject<SoundEvent> sound(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(
                new ResourceLocation(ColgantesMod.MODID, name)));
    }

    private ModSounds() { }
}
