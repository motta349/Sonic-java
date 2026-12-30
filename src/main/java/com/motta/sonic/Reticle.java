package com.motta.sonic;

import org.joml.Matrix3f;
import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** A mira do homing attack, com a textura do addon. */
@Mod.EventBusSubscriber(modid = SonicMod.ID, value = Dist.CLIENT)
public final class Reticle {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(SonicMod.ID, "textures/entity/homing_indicator.png");

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || Poses.target < 0) return;
        Entity target = mc.level.getEntity(Poses.target);
        if (target == null || !target.isAlive()) return;

        float partial = event.getPartialTick();
        Vec3 camera = event.getCamera().getPosition();
        Vec3 at = target.getPosition(partial).add(0, target.getBbHeight() / 2.0, 0).subtract(camera);
        boolean locked = Poses.get(mc.player.getId()).id() == Poses.HOMING;
        float time = mc.player.tickCount + partial;
        float size = Mth.clamp(target.getBbWidth(), 1F, 3F) * 0.6F / 16F;

        PoseStack pose = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        // "see through": a mira aparece por cima do mob
        RenderType type = RenderType.entityTranslucentEmissive(TEXTURE);
        VertexConsumer out = buffers.getBuffer(type);

        pose.pushPose();
        pose.translate(at.x, at.y, at.z);
        pose.mulPose(mc.getEntityRenderDispatcher().cameraOrientation());
        // puxa um pouco para a camera para nao ficar dentro do mob
        pose.translate(0, 0, target.getBbWidth() * 0.75F);
        pose.scale(size, size, size);

        float gap = locked ? 0F : 8F;
        float pulse = locked ? 1F + 0.5F * Math.abs(Mth.sin(time * 1.6F)) : 1F;
        for (int i = 0; i < 4; i++) {
            pose.pushPose();
            pose.mulPose(Axis.ZP.rotationDegrees(-90F * i));
            quad(pose, out, -16, 0, 16, 16, 0, 48, 0F);
            pose.translate(-gap, gap, 0);
            pose.scale(pulse, pulse, 1F);
            quad(pose, out, -16, 0, 16, 16, 0, 0, 0.1F);
            pose.popPose();
        }
        int frame = (int) (time / 2F) % 5;
        quad(pose, out, -3, -3, 6, 6, frame * 12, 16, 0.2F);
        pose.popPose();
        buffers.endBatch(type);
    }

    private static void quad(PoseStack pose, VertexConsumer out, float x, float y, float w, float h,
                             int u, int v, float z) {
        Matrix4f m = pose.last().pose();
        Matrix3f n = pose.last().normal();
        float u0 = u / 64F, u1 = (u + w) / 64F, v0 = v / 64F, v1 = (v + h) / 64F;
        vertex(m, n, out, x, y, z, u0, v1);
        vertex(m, n, out, x + w, y, z, u1, v1);
        vertex(m, n, out, x + w, y + h, z, u1, v0);
        vertex(m, n, out, x, y + h, z, u0, v0);
    }

    private static void vertex(Matrix4f m, Matrix3f n, VertexConsumer out, float x, float y, float z,
                               float u, float v) {
        out.vertex(m, x, y, z).color(255, 255, 255, 255).uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(LightTexture.FULL_BRIGHT).normal(n, 0F, 1F, 0F).endVertex();
    }
}
