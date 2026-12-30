package com.motta.sonic;

import org.lwjgl.glfw.GLFW;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Teclas: aparecem em Opcoes > Controles, categoria "Sonic". */
@Mod.EventBusSubscriber(modid = SonicMod.ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class Keys {
    public static final KeyMapping SPINDASH = new KeyMapping("key.sonicmod.spindash",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, "key.categories.sonicmod");

    @SubscribeEvent
    public static void register(RegisterKeyMappingsEvent event) {
        event.register(SPINDASH);
    }
}
