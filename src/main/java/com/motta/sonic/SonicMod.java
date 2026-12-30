package com.motta.sonic;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(SonicMod.ID)
public class SonicMod {
    public static final String ID = "sonicmod";

    public SonicMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModSounds.SOUNDS.register(bus);
        ModContent.register(bus);
        Network.register();
    }
}
