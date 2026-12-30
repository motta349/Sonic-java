package com.motta.sonic;

import java.util.HashMap;
import java.util.Map;

import org.joml.Matrix3f;
import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderArmEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Troca o modelo de todos os jogadores pelo Sonic. */
@Mod.EventBusSubscriber(modid = SonicMod.ID, value = Dist.CLIENT)
public final class SonicRenderer {
    private static final ResourceLocation SKIN = new ResourceLocation(SonicMod.ID, "textures/entity/sonic.png");
    private static final ResourceLocation BALL_SKIN = new ResourceLocation(SonicMod.ID, "textures/entity/sonic_ball.png");
    private static final float DEG = (float) Math.PI / 180F;

    private static final ResourceLocation DASH_SKIN = new ResourceLocation(SonicMod.ID, "textures/entity/sonic_dash.png");

    private static ModelPart sonic;
    private static ModelPart ball;

    private static void load() {
        if (sonic != null) return;
        sonic = SonicModels.sonic().bakeRoot();
        ball = SonicModels.ball().bakeRoot();
        ModelPart full = part(sonic, "sonic", "root", "full");
        part(full, "pelvis", "skull", "blink").visible = false; // palpebra
        ModelPart ballRoot = part(ball, "sonic", "root");
        ballRoot.getChild("tails2").visible = false;
        part(ballRoot, "ball", "spinball", "sword").visible = false;
    }

    private static ModelPart part(ModelPart start, String... path) {
        ModelPart p = start;
        for (String name : path) p = p.getChild(name);
        return p;
    }

    @SubscribeEvent
    public static void onRenderPlayer(RenderPlayerEvent.Pre event) {
        Player player = event.getEntity();
        if (player.isSpectator() || player.isInvisible() || player.isSleeping()) return;
        load();
        event.setCanceled(true);

        float partial = event.getPartialTick();
        PoseStack pose = event.getPoseStack();
        float bodyYaw = Mth.rotLerp(partial, player.yBodyRotO, player.yBodyRot);
        float headYaw = Mth.wrapDegrees(Mth.rotLerp(partial, player.yHeadRotO, player.yHeadRot) - bodyYaw);
        float pitch = Mth.lerp(partial, player.xRotO, player.getXRot());
        Poses.Pose state = Poses.get(player.getId());
        boolean climbing = state.id() == Poses.CLIMB;
        boolean airDash = state.id() == Poses.AIRDASH;
        boolean somersault = state.id() == Poses.SOMERSAULT;
        boolean inBall = !climbing && !airDash && !somersault && (state.id() != Poses.NONE
                || !player.onGround() && !player.isInWater() && !player.getAbilities().flying
                && !player.isPassenger() && Math.abs(player.getY() - player.yo) > 0.01);
        if (climbing) {
            bodyYaw = state.yaw();
            headYaw = 0F;
            pitch = 0F;
        }

        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(180F - bodyYaw));
        if (climbing) { // pes na parede, corpo para fora
            pose.translate(0F, 0.9F, -0.3F);
            pose.mulPose(Axis.XP.rotationDegrees(90F));
            pose.mulPose(Axis.YP.rotationDegrees(state.lean())); // vira na parede
        }
        pose.scale(-0.9375F, -0.9375F, 0.9375F);
        pose.translate(0F, -1.501F, 0F);

        ModelPart model = inBall ? ball : sonic;
        if (inBall) {
            poseBall(state.id(), player.tickCount + partial);
        } else {
            animate(player, partial, headYaw, pitch, climbing);
            if (airDash) poseAnimation(state.seconds(), false);
            if (somersault) poseAnimation(state.seconds(), true);
        }
        VertexConsumer buffer = event.getMultiBufferSource()
                .getBuffer(RenderType.entityCutoutNoCull(inBall ? BALL_SKIN : SKIN));
        int light = event.getPackedLight();
        int overlay = LivingEntityRenderer.getOverlayCoords(player, 0F);
        model.render(pose, buffer, light, overlay, 1F, 1F, 1F, 1F);
        if (airDash) renderDashEffect(state.seconds(), pose, event.getMultiBufferSource());
        if (!inBall) {
            SonicArmor.render(player, sonic, pose, event.getMultiBufferSource(), light, overlay);
            renderItem(player, HumanoidArm.RIGHT, pose, event.getMultiBufferSource(), light);
            renderItem(player, HumanoidArm.LEFT, pose, event.getMultiBufferSource(), light);
        }
        pose.popPose();
    }

    /** Bola: normal no pulo, achatada carregando o spin dash, baixa rolando. */
    private static void poseBall(int id, float time) {
        ModelPart shell = part(ball, "sonic", "root", "ball");
        shell.resetPose();
        shell.xScale = shell.yScale = shell.zScale = 1F;
        if (id == Poses.CHARGE) { // animation.ball.spindash
            shell.xRot = -52.5F * DEG;
            shell.y += 7F;
            shell.z -= 2F;
            shell.xScale = 0.8F;
            shell.zScale = 1.9F;
        } else if (id == Poses.DASH) { // bola do sonic.after_spindash
            shell.y += 7.5F;
            shell.xScale = shell.yScale = shell.zScale = 1.25F;
        }
        shell.getChild("spinball").xRot = time * 72F * DEG; // animation.ball.spin
    }

    private static void poseAnimation(float seconds, boolean somersault) {
        sonic.getAllParts().forEach(ModelPart::resetPose);
        ModelPart full = part(sonic, "sonic", "root", "full");
        ModelPart pelvis = full.getChild("pelvis");
        Map<String, ModelPart> bones = new HashMap<>();
        bones.put("full", full);
        bones.put("pelvis", pelvis);
        bones.put("skull", pelvis.getChild("skull"));
        bones.put("chest", pelvis.getChild("chest"));
        for (String side : new String[] {"left", "right"}) {
            bones.put("arm_" + side, pelvis.getChild("arm_" + side));
            bones.put("hand_" + side, part(pelvis, "arm_" + side, "hand_" + side));
            bones.put("leg_" + side, full.getChild("leg_" + side));
            bones.put("foot_" + side, part(full, "leg_" + side, "foot_" + side));
        }
        if (somersault) SomersaultAnim.apply(bones, Math.min(seconds, 0.8333F));
        else DashAnim.apply(bones, Math.min(seconds, 0.7083F));
    }

    /** O efeito do dash do addon: 16 quadros de 32x32 lado a lado. */
    private static void renderDashEffect(float seconds, PoseStack pose, MultiBufferSource buffers) {
        int frame = (int) (seconds * 24F);
        if (frame > 15) return;
        VertexConsumer out = buffers.getBuffer(RenderType.entityTranslucent(DASH_SKIN));
        float u0 = frame / 17F, u1 = (frame + 1) / 17F;
        // coordenadas do modelo: y para baixo, 24 = chao
        float x0 = -10.5F / 16F, x1 = 11.5F / 16F, y0 = (24F - 25F) / 16F, y1 = (24F - 3F) / 16F;
        float z = -9F / 16F;
        Matrix4f m = pose.last().pose();
        Matrix3f n = pose.last().normal();
        vertex(out, m, n, x0, y1, z, u0, 1F);
        vertex(out, m, n, x1, y1, z, u1, 1F);
        vertex(out, m, n, x1, y0, z, u1, 0F);
        vertex(out, m, n, x0, y0, z, u0, 0F);
    }

    private static void vertex(VertexConsumer out, Matrix4f m, Matrix3f n, float x, float y, float z,
                               float u, float v) {
        out.vertex(m, x, y, z).color(255, 255, 255, 255).uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(LightTexture.FULL_BRIGHT).normal(n, 0F, 0F, -1F).endVertex();
    }

    private static void renderItem(Player player, HumanoidArm arm, PoseStack pose,
                                   MultiBufferSource buffers, int light) {
        boolean main = player.getMainArm() == arm;
        ItemStack stack = main ? player.getMainHandItem() : player.getOffhandItem();
        if (stack.isEmpty()) return;
        boolean left = arm == HumanoidArm.LEFT;
        String side = left ? "left" : "right";
        pose.pushPose();
        ModelPart part = sonic;
        for (String name : new String[] {"sonic", "root", "full", "pelvis", "arm_" + side, "hand_" + side}) {
            part = part.getChild(name);
            part.translateAndRotate(pose);
        }
        pose.mulPose(Axis.XP.rotationDegrees(-90F));
        pose.mulPose(Axis.YP.rotationDegrees(180F));
        pose.translate(0F, 0.0625F, -0.25F);
        Minecraft.getInstance().gameRenderer.itemInHandRenderer.renderItem(player, stack,
                left ? ItemDisplayContext.THIRD_PERSON_LEFT_HAND : ItemDisplayContext.THIRD_PERSON_RIGHT_HAND,
                left, pose, buffers, light);
        pose.popPose();
    }

    private static void animate(Player player, float partial, float headYaw, float pitch, boolean climbing) {
        sonic.getAllParts().forEach(ModelPart::resetPose);
        // chapeu e costas somem quando tem armadura por cima; o mesmo para os sapatos
        ModelPart body = part(sonic, "sonic", "root", "full");
        boolean boots = SonicArmor.wears(player, EquipmentSlot.FEET);
        part(body, "leg_left", "foot_left").visible = !boots;
        part(body, "leg_right", "foot_right").visible = !boots;
        part(body, "pelvis", "skull", "hat").visible = !SonicArmor.wears(player, EquipmentSlot.HEAD);
        part(body, "pelvis", "chest", "back").visible = !SonicArmor.wears(player, EquipmentSlot.CHEST);
        ModelPart pelvis = part(sonic, "sonic", "root", "full", "pelvis");
        ModelPart head = pelvis.getChild("skull");
        ModelPart armL = pelvis.getChild("arm_left");
        ModelPart armR = pelvis.getChild("arm_right");
        ModelPart full = part(sonic, "sonic", "root", "full");
        ModelPart legL = full.getChild("leg_left");
        ModelPart legR = full.getChild("leg_right");

        float pos = player.walkAnimation.position(partial);
        float amount = Math.min(1F, player.walkAnimation.speed(partial));
        boolean running = climbing || player.isSprinting() && amount > 0.5F;

        head.yRot = headYaw * DEG;
        head.xRot = pitch * DEG;

        if (running) {
            float cycle = (player.tickCount + partial) * 1.6F;
            float lean = 30F * DEG;
            pelvis.xRot = lean;
            head.xRot -= lean;
            // bracos jogados para tras, como no addon
            armL.xRot = 80F * DEG;
            armL.yRot = 40F * DEG;
            armR.xRot = 80F * DEG;
            armR.yRot = -40F * DEG;
            legL.xRot = Mth.cos(cycle) * 1.3F;
            legR.xRot = Mth.cos(cycle + (float) Math.PI) * 1.3F;
        } else {
            float swing = Mth.cos(pos * 0.6662F) * amount;
            legL.xRot = -swing * 1.2F;
            legR.xRot = swing * 1.2F;
            armL.xRot = swing;
            armR.xRot = -swing;
            armL.zRot = -0.12F;
            armR.zRot = 0.12F;
        }
        if (player.attackAnim > 0F) {
            armR.xRot -= Mth.sin(Mth.sqrt(player.getAttackAnim(partial)) * (float) Math.PI) * 1.6F;
        }
        if (player.isCrouching()) {
            pelvis.xRot = 0.45F;
            head.xRot -= 0.45F;
        }
    }

    /** Braco em primeira pessoa. */
    @SubscribeEvent
    public static void onRenderArm(RenderArmEvent event) {
        load();
        event.setCanceled(true);
        boolean right = event.getArm() == HumanoidArm.RIGHT;
        sonic.getAllParts().forEach(ModelPart::resetPose);
        ModelPart arm = part(sonic, "sonic", "root", "full", "pelvis", right ? "arm_right" : "arm_left");
        arm.setPos(right ? -5F : 5F, 2F, 0F); // mesmo ponto do braco vanilla
        arm.zRot = right ? 0.1F : -0.1F;
        VertexConsumer buffer = event.getMultiBufferSource().getBuffer(RenderType.entityCutoutNoCull(SKIN));
        arm.render(event.getPoseStack(), buffer, event.getPackedLight(), OverlayTexture.NO_OVERLAY);
        SonicArmor.renderArm(event.getPlayer(), right ? "arm_right" : "arm_left", arm,
                event.getPoseStack(), event.getMultiBufferSource(), event.getPackedLight());
        arm.resetPose();
    }
}
