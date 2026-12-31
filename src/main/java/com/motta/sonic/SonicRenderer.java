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
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderArmEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Troca o modelo de todos os jogadores pelo Sonic. */
@Mod.EventBusSubscriber(modid = SonicMod.ID, value = Dist.CLIENT)
public final class SonicRenderer {
    private static final ResourceLocation SKIN = new ResourceLocation(SonicMod.ID, "textures/entity/sonic.png");
    private static final ResourceLocation BALL_SKIN = new ResourceLocation(SonicMod.ID, "textures/entity/sonic_ball.png");
    private static final float DEG = (float) Math.PI / 180F;

    private static final ResourceLocation DASH_SKIN = new ResourceLocation(SonicMod.ID, "textures/entity/sonic_dash.png");

    private static final ResourceLocation BOOST_SKIN = new ResourceLocation(SonicMod.ID, "textures/entity/boost.png");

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

    // ticks parado de cada jogador (contados mesmo em primeira pessoa)
    private static final Map<Integer, Integer> IDLE = new HashMap<>();
    private static final int IDLE_TAP = 160, IDLE_LIE = 440, LIE_DOWN = 13;

    // quem pode mostrar a animacao de queda: saiu do chao sem pular, ou depois de dash no ar e homing
    private static final Map<Integer, Boolean> FALL = new HashMap<>();
    private static final Map<Integer, Integer> AIRBORNE = new HashMap<>(); // ticks no ar

    private static void trackFall(Player player) {
        int id = player.getId();
        int pose = Poses.get(id).id();
        boolean air = !player.onGround();
        if (!air) FALL.put(id, false);
        else if (AIRBORNE.getOrDefault(id, 0) == 0) FALL.put(id, player.getY() - player.yo <= 0.05);
        if (pose == Poses.AIRDASH || pose == Poses.HOMING || pose == Poses.TRICK) FALL.put(id, true);
        if (pose == Poses.STOMP || pose == Poses.SOMERSAULT) FALL.put(id, false);
        int ticks = air ? AIRBORNE.getOrDefault(id, 0) + 1 : 0;
        if (ticks >= 100) FALL.put(id, true); // 5 segundos no ar: sai da bola
        AIRBORNE.put(id, ticks);
    }

    // freada: ticks desde que comecou e velocidade do tick anterior
    private static final Map<Integer, Integer> BRAKE = new HashMap<>();
    private static final Map<Integer, Double> SPEED = new HashMap<>();
    private static final int BRAKE_TICKS = 10;
    private static final double BRAKE_FROM = 0.6; // so freia se estava correndo muito

    private static void trackBrake(Player player) {
        int id = player.getId();
        double speed = Math.hypot(player.getX() - player.xo, player.getZ() - player.zo);
        double before = SPEED.getOrDefault(id, 0.0);
        SPEED.put(id, speed);
        boolean free = player.onGround() && Poses.get(id).id() == Poses.NONE && !player.isPassenger()
                && !player.getAbilities().flying;
        Integer ticks = BRAKE.get(id);
        if (ticks != null) {
            if (!free || ticks >= BRAKE_TICKS || speed > before + 0.05) BRAKE.remove(id);
            else BRAKE.put(id, ticks + 1);
        } else if (free && !player.horizontalCollision && before >= BRAKE_FROM && speed < before * 0.7) {
            BRAKE.put(id, 0);
            player.level().playLocalSound(player.getX(), player.getY(), player.getZ(), ModSounds.BRAKE.get(),
                    SoundSource.PLAYERS, 0.5F, 1.4F, false); // tom usado no addon
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        Player player = event.player;
        if (event.phase != TickEvent.Phase.END || !player.level().isClientSide) return;
        trackFall(player);
        trackBrake(player);
        boolean still = Math.abs(player.getX() - player.xo) < 0.02 && Math.abs(player.getZ() - player.zo) < 0.02
                && Math.abs(player.getY() - player.yo) < 0.02 && !player.isCrouching() && !player.isSleeping()
                && !player.isPassenger() && player.attackAnim == 0F && !player.isUsingItem() && player.hurtTime == 0
                && Poses.get(player.getId()).id() == Poses.NONE && Poses.getPunch(player.getId()) == null;
        IDLE.put(player.getId(), still ? IDLE.getOrDefault(player.getId(), 0) + 1 : 0);
    }

    @SubscribeEvent
    public static void onRenderPlayer(RenderPlayerEvent.Pre event) {
        Player player = event.getEntity();
        if (player.isSpectator() || player.isInvisible()) return;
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
        boolean boosting = state.id() == Poses.BOOST;
        boolean sleeping = player.isSleeping() && player.getBedOrientation() != null;
        Poses.Punch punch = Poses.getPunch(player.getId());
        boolean crawling = player.getPose() == net.minecraft.world.entity.Pose.SWIMMING && Abilities.noRoom(player);
        boolean falling = state.id() == Poses.NONE && !player.onGround() && !player.getAbilities().flying
                && !player.isPassenger() && FALL.getOrDefault(player.getId(), false);
        boolean trick = state.id() == Poses.TRICK;
        boolean inBall = !crawling && !falling && !trick && !climbing && !airDash && !somersault && !boosting && !sleeping && punch == null && (state.id() != Poses.NONE
                || !player.onGround() && !player.getAbilities().flying
                && !player.isPassenger() && Math.abs(player.getY() - player.yo) > 0.01);
        if (climbing) {
            bodyYaw = state.yaw();
            headYaw = 0F;
            pitch = 0F;
        }

        pose.pushPose();
        if (sleeping) { // deitado no colchao, cabeca para a cabeceira
            Direction bed = player.getBedOrientation();
            bodyYaw = bed.toYRot() - 90F;
            headYaw = 0F;
            pitch = 0F;
            pose.translate(-bed.getStepX() * 0.5F, -0.1F, -bed.getStepZ() * 0.5F);
        }
        pose.mulPose(Axis.YP.rotationDegrees(180F - bodyYaw));
        if (climbing) { // pes na parede, corpo para fora
            pose.translate(0F, 0.9F, -0.3F);
            pose.mulPose(Axis.XP.rotationDegrees(90F));
            pose.mulPose(Axis.YP.rotationDegrees(state.lean())); // vira na parede
        }
        if (crawling) { // deitado de brucos, como o rastejar do Minecraft
            pose.mulPose(Axis.XP.rotationDegrees(-90F));
            pose.translate(0F, -0.7F, 0.3F);
        }
        pose.scale(-0.9375F, -0.9375F, 0.9375F);
        pose.translate(0F, -1.501F, 0F);

        ModelPart model = inBall ? ball : sonic;
        if (inBall) {
            poseBall(state.id(), player.tickCount + partial);
        } else {
            sonic.getAllParts().forEach(ModelPart::resetPose);
            showParts(player);
            if (crawling) crawl(player.walkAnimation.position(partial));
            else animate(player, state, punch, partial, headYaw, pitch);
        }
        VertexConsumer buffer = event.getMultiBufferSource()
                .getBuffer(RenderType.entityCutoutNoCull(inBall ? BALL_SKIN : SKIN));
        int light = event.getPackedLight();
        int overlay = LivingEntityRenderer.getOverlayCoords(player, 0F);
        model.render(pose, buffer, light, overlay, 1F, 1F, 1F, 1F);
        if (boosting) renderBoost(player.tickCount, pose, event.getMultiBufferSource());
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

    /** Ossos do modelo pelo nome, para aplicar as animacoes do addon. */
    private static Map<String, ModelPart> bones() {
        ModelPart root = part(sonic, "sonic", "root");
        ModelPart full = root.getChild("full");
        ModelPart pelvis = full.getChild("pelvis");
        Map<String, ModelPart> bones = new HashMap<>();
        bones.put("root", root);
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
        return bones;
    }

    /** As mesmas contas da animacao de nado do jogador vanilla. */
    private static void crawl(float swing) {
        Map<String, ModelPart> bones = bones();
        ModelPart left = bones.get("arm_left"), right = bones.get("arm_right");
        float step = swing % 26F;
        float x, leftZ, rightZ;
        if (step < 14F) {
            float a = 1.8707964F * (-65F * step + step * step) / (-65F * 14F + 14F * 14F);
            x = 0F;
            leftZ = Mth.PI + a;
            rightZ = Mth.PI - a;
        } else if (step < 22F) {
            float f = (step - 14F) / 8F;
            x = Mth.HALF_PI * f;
            leftZ = 5.012389F - 1.8707964F * f;
            rightZ = 1.2707963F + 1.8707964F * f;
        } else {
            float f = (step - 22F) / 4F;
            x = Mth.HALF_PI - Mth.HALF_PI * f;
            leftZ = rightZ = Mth.PI;
        }
        left.xRot = right.xRot = x;
        left.yRot = right.yRot = Mth.PI;
        left.zRot = leftZ;
        right.zRot = rightZ;
        bones.get("leg_left").xRot = 0.3F * Mth.cos(swing / 3F + Mth.PI);
        bones.get("leg_right").xRot = 0.3F * Mth.cos(swing / 3F);
        bones.get("skull").xRot = -Mth.PI / 4F;
    }

    /** Aura do boost. */
    private static void renderBoost(int tick, PoseStack pose, MultiBufferSource buffers) {
        VertexConsumer out = buffers.getBuffer(RenderType.entityTranslucent(BOOST_SKIN));
        Matrix4f m = pose.last().pose();
        Matrix3f n = pose.last().normal();
        for (float[] quad : BoostAura.FRAMES[tick % BoostAura.FRAMES.length]) {
            for (int i = 0; i < 4; i++) {
                vertex(out, m, n, quad[i * 5], 1.501F - quad[i * 5 + 1], quad[i * 5 + 2],
                        quad[i * 5 + 3], quad[i * 5 + 4]);
            }
        }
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

    /** Chapeu e costas somem com armadura por cima; o mesmo para os sapatos. */
    private static void showParts(Player player) {
        ModelPart body = part(sonic, "sonic", "root", "full");
        boolean boots = SonicArmor.wears(player, EquipmentSlot.FEET);
        part(body, "leg_left", "foot_left").visible = !boots;
        part(body, "leg_right", "foot_right").visible = !boots;
        part(body, "pelvis", "skull", "hat").visible = !SonicArmor.wears(player, EquipmentSlot.HEAD);
        part(body, "pelvis", "chest", "back").visible = !SonicArmor.wears(player, EquipmentSlot.CHEST);
    }

    /** Escolhe a animacao do addon conforme o que o jogador esta fazendo. */
    private static void animate(Player player, Poses.Pose state, Poses.Punch punch, float partial,
                                float headYaw, float pitch) {
        Map<String, ModelPart> bones = bones();
        double speed = Math.hypot(player.getX() - player.xo, player.getZ() - player.zo);
        float time = (player.tickCount + partial) / 20F;
        float turn = Mth.clamp(Mth.wrapDegrees(player.yBodyRot - player.yBodyRotO) * 20F, -700F, 700F);
        Anims.Context c = new Anims.Context(time, pitch, headYaw, turn, (float) speed * 20F);

        if (player.isSleeping()) {
            c.t = player.getSleepTimer() > 0 && player.getSleepTimer() < 13 ? player.getSleepTimer() / 20F : 1F;
            Anims.laying(bones, c);
            return;
        }
        if (state.id() == Poses.TRICK) {
            c.t = state.seconds();
            switch (Math.round(state.lean())) {
                case 1 -> Anims.trick2(bones, c);
                case 2 -> Anims.trick3(bones, c);
                case 3 -> Anims.trick4(bones, c);
                default -> Anims.trick(bones, c);
            }
        } else if (punch == null && state.id() == Poses.NONE && !player.onGround() && !player.getAbilities().flying
                && !player.isPassenger() && FALL.getOrDefault(player.getId(), false)) {
            Anims.fall(bones, c);
        } else if (state.id() == Poses.AIRDASH) {
            c.t = state.seconds();
            Anims.jumpdash(bones, c);
        } else if (state.id() == Poses.SOMERSAULT) {
            c.t = state.seconds();
            Anims.somersault(bones, c);
        } else if (state.id() == Poses.BOOST) {
            Anims.boost(bones, c);
        } else if (player.isPassenger()) {
            Anims.riding(bones, c);
        } else if (punch != null) {
            c.t = punch.seconds();
            switch (punch.combo()) {
                case 1 -> Anims.attack2(bones, c);
                case 2 -> Anims.attack3(bones, c);
                case 3 -> Anims.attack4(bones, c);
                default -> Anims.attack(bones, c);
            }
        } else if (BRAKE.containsKey(player.getId())) {
            c.t = (BRAKE.get(player.getId()) + partial) / 10F; // a animacao roda em dobro, como no addon
            Anims.brake(bones, c);
        } else if (state.id() == Poses.CLIMB || speed >= Abilities.RUN_SPEED
                || speed > 0.03 && Abilities.liquidUnder(player) != null) { // no liquido: bracos para tras
            Anims.run(bones, c);
        } else if (speed > 0.42) {
            c.t = time * 1.4F;
            Anims.jog(bones, c);
        } else if (speed > 0.03) {
            c.t = time * 1.2F;
            Anims.walk(bones, c);
        } else {
            // como no addon: parado, batendo o pe, deita e fica deitado
            int still = IDLE.getOrDefault(player.getId(), 0);
            float ticks = still + partial;
            if (still < IDLE_TAP) {
                Anims.idle(bones, c);
            } else if (still < IDLE_LIE) {
                c.t = (ticks - IDLE_TAP) / 20F;
                Anims.idle2(bones, c);
            } else if (still < IDLE_LIE + LIE_DOWN) {
                c.t = (ticks - IDLE_LIE) / 20F;
                Anims.laying(bones, c);
            } else {
                c.t = (ticks - IDLE_LIE - LIE_DOWN) / 20F;
                Anims.idle3(bones, c);
            }
        }
        // braco balancando ao quebrar blocos
        if (punch == null && player.attackAnim > 0F) {
            bones.get("arm_right").xRot -=
                    Mth.sin(Mth.sqrt(player.getAttackAnim(partial)) * (float) Math.PI) * 1.6F;
        }
        if (player.isCrouching()) {
            bones.get("pelvis").xRot += 0.45F;
            bones.get("skull").xRot -= 0.45F;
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
