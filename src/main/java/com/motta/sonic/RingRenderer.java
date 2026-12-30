package com.motta.sonic;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class RingRenderer extends EntityRenderer<RingEntity> {
    private static final ResourceLocation TEXTURE = new ResourceLocation(SonicMod.ID, "textures/entity/ring.png");
    private final ModelPart model = SonicModels.ring().bakeRoot();

    public RingRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(RingEntity ring, float yaw, float partial, PoseStack pose,
                       MultiBufferSource buffers, int light) {
        pose.pushPose();
        pose.translate(0F, -0.37F, 0F);
        pose.mulPose(Axis.YP.rotationDegrees((ring.tickCount + partial) * 9F));
        pose.scale(-1F, -1F, 1F);
        pose.translate(0F, -1.501F, 0F);
        model.render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)),
                Math.max(light, 0xA000A0), OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(RingEntity ring) {
        return TEXTURE;
    }
}
