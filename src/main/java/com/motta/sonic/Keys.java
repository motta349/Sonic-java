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

    public static final KeyMapping BOOST = key("boost", GLFW.GLFW_KEY_K);
    public static final KeyMapping WATER = key("water", GLFW.GLFW_KEY_G);
    public static final KeyMapping WALL = key("wall", GLFW.GLFW_KEY_J);

    private static KeyMapping key(String name, int code) {
        return new KeyMapping("key.sonicmod." + name, InputConstants.Type.KEYSYM, code, "key.categories.sonicmod");
    }

    @SubscribeEvent
    public static void register(RegisterKeyMappingsEvent event) {
        event.register(SPINDASH);
        event.register(BOOST);
        event.register(WATER);
        event.register(WALL);
    }
}
