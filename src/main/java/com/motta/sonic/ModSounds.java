package com.motta.sonic;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, SonicMod.ID);

    public static final RegistryObject<SoundEvent> PUNCH = sound("punch");
    public static final RegistryObject<SoundEvent> HOMING = sound("homing_attack");
    public static final RegistryObject<SoundEvent> LOCK_ON = sound("lock_on");
    public static final RegistryObject<SoundEvent> SPINDASH = sound("spindash");
    public static final RegistryObject<SoundEvent> SPIN = sound("spin");
    public static final RegistryObject<SoundEvent> STOMP = sound("stomp");
    public static final RegistryObject<SoundEvent> JUMP = sound("jump_ball");

    public static final RegistryObject<SoundEvent> RING = sound("ring");
    public static final RegistryObject<SoundEvent> RING_SPREAD = sound("ring_spread");
    public static final RegistryObject<SoundEvent> BOOST = sound("boost");
    public static final RegistryObject<SoundEvent> BRAKE = sound("brake");

    private static RegistryObject<SoundEvent> sound(String name) {
        return SOUNDS.register(name,
                () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(SonicMod.ID, name)));
    }
}
