package com.motta.sonic;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Poderes do Sonic: corrida que acelera, corrida na agua e sem dano de queda. */
@Mod.EventBusSubscriber(modid = SonicMod.ID)
public final class Abilities {
    private static final UUID SPEED_ID = UUID.fromString("6b1a4b8e-6f1c-4d53-9a53-0d6a2f4c9b11");
    private static final UUID STEP_ID = UUID.fromString("9e2c7d40-2a8f-4a0b-8f1e-51c3b7a6d222");

    private static final UUID PUNCH_ID = UUID.fromString("0f7c2d11-8a53-4a0e-9d0b-7c2a9e4b1c33");
    private static final double PUNCH_BONUS = 3.0;  // soco de mao vazia: 1 + 3 = 4 de dano
    private static final double BASE_BONUS = 0.1;   // velocidade extra sempre
    private static final double RUN_BONUS = 2.8;    // extra com a corrida no maximo
    private static final int RAMP_TICKS = 100;      // 5 segundos ate o maximo
    private static final double WATER_HEIGHT = 0.9;  // pes na superficie (a agua vai ate 0.89) // altura dos pes a partir do bloco de agua

    // uma entrada para o cliente e outra para o servidor
    private static final Map<String, Integer> charge = new ConcurrentHashMap<>();

    private static int liquidGrace; // so o jogador local
    static final double RUN_SPEED = 0.75; // blocos por tick: quando os bracos vao para tras
    private static int fast; // so o jogador local
    private static int keepRun; // embalo do spin dash, so o jogador local

    /** Saiu do spin dash: entra correndo na velocidade que carregou (1 = maxima). */
    static void spinOut(Player player, float power) {
        charge.put(player.getUUID() + "c", Math.round(RAMP_TICKS * power));
        keepRun = 40;
    }

    /** Correu rapido o bastante ha pouco: pode correr em liquidos e paredes. */
    static boolean isFast() {
        return fast > 0;
    }

    @SubscribeEvent
    public static void onTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Player player = event.player;
        boolean client = player.level().isClientSide;

        // o movimento do jogador e calculado no cliente dele
        boolean local = client && player.isLocalPlayer();
        // o jogo corta a corrida ao molhar os pes: religa para nao travar na superficie
        if (local && liquidGrace > 0) {
            liquidGrace--;
            if (player.zza > 0 && !player.isShiftKeyDown()) player.setSprinting(true);
        }

        if (local && keepRun > 0) {
            keepRun--;
            if (player.zza > 0 && !player.isShiftKeyDown()) player.setSprinting(true);
        }

        String key = player.getUUID() + (client ? "c" : "s");
        int c = charge.getOrDefault(key, 0);
        c = player.isSprinting() ? Math.min(RAMP_TICKS, c + 1) : local && keepRun > 0 ? c : 0;
        charge.put(key, c);

        setModifier(player.getAttribute(Attributes.MOVEMENT_SPEED), SPEED_ID,
                BASE_BONUS + RUN_BONUS * c / RAMP_TICKS, AttributeModifier.Operation.MULTIPLY_TOTAL);
        setModifier(player.getAttribute(Attributes.ATTACK_DAMAGE), PUNCH_ID,
                player.getMainHandItem().isEmpty() ? PUNCH_BONUS : 0.0, AttributeModifier.Operation.ADDITION);
        // sempre sobe 1 bloco sem pular (e nao agarra em vitoria-regia)
        setModifier(player.getAttribute(ForgeMod.STEP_HEIGHT_ADDITION.get()), STEP_ID,
                0.5, AttributeModifier.Operation.ADDITION);

        // correr na lava pega fogo; sem resistencia ao fogo, queima depois de 1 s e afunda
        if (!client && !player.isCreative() && !player.isSpectator() && player.getRemainingFireTicks() <= 0) {
            FluidState under = liquidUnder(player);
            if (under != null && under.is(FluidTags.LAVA)) player.setRemainingFireTicks(119);
        }

        if (player.isSwimming()) player.setSwimming(false);
        if (!client) player.getFoodData().setFoodLevel(20); // nunca para de correr por fome
        if (local) {
            double speed = Math.hypot(player.getX() - player.xo, player.getZ() - player.zo);
            if (speed >= RUN_SPEED || isDashing(player, true)) fast = 10;
            else if (fast > 0 && (player.onGround() || speed < 0.3 && !player.horizontalCollision)) fast--;
        }
        if (!local || Poses.waterRun) waterRun(player, local);
    }

    private static void waterRun(Player player, boolean move) {
        if (!(player.isSprinting() || isDashing(player, player.level().isClientSide)) || player.isShiftKeyDown() || player.getAbilities().flying
                || player.isFallFlying() || player.isPassenger()) return;
        if (move && !isFast()) return; // precisa de velocidade
        Vec3 v = player.getDeltaMovement();
        if (v.y > 0.05) return; // pulando

        BlockPos pos = BlockPos.containing(player.getX(), player.getY() - 0.4, player.getZ());
        FluidState fluid = player.level().getFluidState(pos);
        boolean lava = fluid.is(FluidTags.LAVA);
        if (fluid.isEmpty() || !player.level().getFluidState(pos.above()).isEmpty()) return; // qualquer liquido
        if (lava && move && Poses.noLava > 0) return; // levou dano: afunda

        double target = pos.getY() + WATER_HEIGHT;
        // vitoria-regia e afins: pisa em cima em vez de agarrar
        VoxelShape above = player.level().getBlockState(pos.above()).getCollisionShape(player.level(), pos.above());
        if (!above.isEmpty()) target = pos.getY() + 1 + above.max(Direction.Axis.Y);
        if (player.getY() > target + 0.35 || player.getY() < target - 0.6) return;

        player.resetFallDistance();
        if (move) {
            // nao puxa o jogador para dentro de um bloco da beirada
            if (!player.level().noCollision(player,
                    player.getBoundingBox().move(0, target - player.getY(), 0))) return;
            liquidGrace = 10;
            player.setPos(player.getX(), target, player.getZ());
            player.setDeltaMovement(v.x, 0.0, v.z);
            player.setOnGround(true);
            runningOnWater(player, v, lava);
        }
    }

    /** O liquido em cuja superficie o jogador esta, ou null. */
    static FluidState liquidUnder(Player player) {
        BlockPos pos = BlockPos.containing(player.getX(), player.getY() - 0.4, player.getZ());
        FluidState fluid = player.level().getFluidState(pos);
        double height = player.getY() - pos.getY();
        return fluid.isEmpty() || !player.level().getFluidState(pos.above()).isEmpty()
                || height < 0.7 || height > 1.3 ? null : fluid;
    }

    /** Nao ha espaco para o Sonic ficar em pe (buraco de um bloco). */
    static boolean noRoom(Player player) {
        return !player.level().noCollision(player, new AABB(player.getX() - 0.3, player.getY(), player.getZ() - 0.3,
                player.getX() + 0.3, player.getY() + 1.4, player.getZ() + 0.3).deflate(0.001));
    }

    private static boolean isDashing(Player player, boolean client) {
        int pose = client ? Poses.get(player.getId()).id() : Poses.NONE;
        return pose == Poses.DASH || pose == Poses.BOOST;
    }

    private static void setModifier(AttributeInstance attribute, UUID id, double amount,
                                    AttributeModifier.Operation operation) {
        if (attribute == null) return;
        AttributeModifier old = attribute.getModifier(id);
        if (old != null && old.getAmount() == amount) return;
        attribute.removeModifier(id);
        if (amount != 0) attribute.addTransientModifier(new AttributeModifier(id, "sonic", amount, operation));
    }

    /** Balanco da camera, respingos e passos, como correndo no chao. */
    private static void runningOnWater(Player player, Vec3 v, boolean lava) {
        float speed = (float) Math.min(0.1, v.horizontalDistance());
        player.bob = player.oBob + (speed - player.oBob) * 0.4F;
        for (int i = 0; i < 4; i++) {
            player.level().addParticle(lava ? ParticleTypes.SMOKE : ParticleTypes.SPLASH,
                    player.getX() + (player.getRandom().nextDouble() - 0.5) * 0.7, player.getY() + 0.05,
                    player.getZ() + (player.getRandom().nextDouble() - 0.5) * 0.7, -v.x, 0.1, -v.z);
        }
        if (player.tickCount % 4 == 0) {
            player.playSound(lava ? SoundEvents.LAVA_POP : SoundEvents.PLAYER_SWIM, 0.25F, 1.4F);
        }
    }

    public static boolean isSpinning(Player player) {
        int pose = player.level().isClientSide ? Poses.get(player.getId()).id() : Combat.pose(player);
        return pose == Poses.CHARGE || pose == Poses.DASH;
    }

    /** Caixa de colisao e visao na altura do modelo do Sonic (menor na forma de bola). */
    @SubscribeEvent
    public static void onSize(EntityEvent.Size event) {
        if (!(event.getEntity() instanceof Player player) || player.level() == null) return;
        Pose pose = event.getPose();
        if (pose == Pose.SLEEPING || pose == Pose.DYING) return;
        if (isSpinning(player)) {
            resize(event, 1.0F, 0.8F);
        } else if (player.tickCount > 0 && (pose == Pose.STANDING || pose == Pose.CROUCHING
                || pose == Pose.SWIMMING && player.isInWater()) && noRoom(player)) {
            resize(event, 0.6F, 0.4F); // rastejando
        } else if (pose == Pose.STANDING || pose == Pose.SWIMMING && player.isInWater()) {
            resize(event, 1.4F, 1.2F); // o Sonic nao nada
        } else if (pose == Pose.CROUCHING) {
            resize(event, 1.2F, 1.0F);
        }
    }

    private static void resize(EntityEvent.Size event, float height, float eye) {
        event.setNewSize(EntityDimensions.scalable(0.6F, height));
        event.setNewEyeHeight(eye);
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        event.getEntity().refreshDimensions();
    }

    @SubscribeEvent
    public static void onFall(LivingFallEvent event) {
        if (event.getEntity() instanceof Player) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        String id = event.getEntity().getUUID().toString();
        charge.remove(id + "c");
        charge.remove(id + "s");
    }
}
