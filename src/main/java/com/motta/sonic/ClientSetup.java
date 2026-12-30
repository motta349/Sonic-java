package com.motta.sonic;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Desenho dos aneis e os mostradores na tela. */
@Mod.EventBusSubscriber(modid = SonicMod.ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ClientSetup {
    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModContent.RING.get(), RingRenderer::new);
    }

    @SubscribeEvent
    public static void overlays(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("sonic_hud", (gui, graphics, partial, width, height) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.options.hideGui || mc.player.isSpectator()) return;
            // contador de aneis
            blit(graphics, "hud", 4, 6, 89, 14);
            blit(graphics, "ring", 46, 4, 16, 16);
            graphics.drawString(mc.font, String.valueOf(Poses.rings), 66, 8, 0xFFFFFF);
            // barra do boost: boost1 = cheia, boost7 = vazia
            int frame = 7 - Mth.ceil(Mth.clamp(Poses.energy, 0F, 1F) * 6F);
            blit(graphics, "boost" + frame, width - 127, height - 45, 121, 17);
        });
    }

    private static void blit(GuiGraphics graphics, String name, int x, int y, int w, int h) {
        graphics.blit(new ResourceLocation(SonicMod.ID, "textures/gui/" + name + ".png"), x, y, 0, 0, w, h, w, h);
    }
}
