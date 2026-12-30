package com.motta.sonic;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.material.FluidState;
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
    private static final double BASE_BONUS = 0.2;   // velocidade extra sempre
    private static final double RUN_BONUS = 1.8;    // extra com a corrida no maximo
    private static final int RAMP_TICKS = 60;       // 3 segundos ate o maximo
    private static final double WATER_HEIGHT = 1.11; // acima da vitoria-regia (1.094) // altura dos pes a partir do bloco de agua

    // uma entrada para o cliente e outra para o servidor
    private static final Map<String, Integer> charge = new ConcurrentHashMap<>();

    @SubscribeEvent
    public static void onTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Player player = event.player;
        boolean client = player.level().isClientSide;

        String key = player.getUUID() + (client ? "c" : "s");
        int c = charge.getOrDefault(key, 0);
        c = player.isSprinting() ? Math.min(RAMP_TICKS, c + 1) : 0;
        charge.put(key, c);

        setModifier(player.getAttribute(Attributes.MOVEMENT_SPEED), SPEED_ID,
                BASE_BONUS + RUN_BONUS * c / RAMP_TICKS, AttributeModifier.Operation.MULTIPLY_TOTAL);
        setModifier(player.getAttribute(Attributes.ATTACK_DAMAGE), PUNCH_ID,
                player.getMainHandItem().isEmpty() ? PUNCH_BONUS : 0.0, AttributeModifier.Operation.ADDITION);
        // sempre sobe 1 bloco sem pular (e nao agarra em vitoria-regia)
        setModifier(player.getAttribute(ForgeMod.STEP_HEIGHT_ADDITION.get()), STEP_ID,
                0.5, AttributeModifier.Operation.ADDITION);

        if (!client) player.getFoodData().setFoodLevel(20); // nunca para de correr por fome
        // o movimento do jogador e calculado no cliente dele
        waterRun(player, client && player.isLocalPlayer());
    }

    private static void waterRun(Player player, boolean move) {
        if (!(player.isSprinting() || isDashing(player, player.level().isClientSide)) || player.isShiftKeyDown() || player.getAbilities().flying
                || player.isFallFlying() || player.isPassenger()) return;
        Vec3 v = player.getDeltaMovement();
        if (v.y > 0.05) return; // pulando

        BlockPos pos = BlockPos.containing(player.getX(), player.getY() - 0.4, player.getZ());
        FluidState fluid = player.level().getFluidState(pos);
        if (!fluid.is(FluidTags.WATER) || !player.level().getFluidState(pos.above()).isEmpty()) return;

        double target = pos.getY() + WATER_HEIGHT;
        if (player.getY() > target + 0.35) return;

        player.resetFallDistance();
        if (move) {
            player.setPos(player.getX(), target, player.getZ());
            player.setDeltaMovement(v.x, 0.0, v.z);
            player.setOnGround(true);
        }
    }

    private static boolean isDashing(Player player, boolean client) {
        return client && Poses.get(player.getId()).id() == Poses.DASH;
    }

    private static void setModifier(AttributeInstance attribute, UUID id, double amount,
                                    AttributeModifier.Operation operation) {
        if (attribute == null) return;
        AttributeModifier old = attribute.getModifier(id);
        if (old != null && old.getAmount() == amount) return;
        attribute.removeModifier(id);
        if (amount != 0) attribute.addTransientModifier(new AttributeModifier(id, "sonic", amount, operation));
    }

    /** Caixa de colisao e visao na altura do modelo do Sonic. */
    @SubscribeEvent
    public static void onSize(EntityEvent.Size event) {
        if (!(event.getEntity() instanceof Player)) return;
        Pose pose = event.getPose();
        if (pose == Pose.STANDING) {
            event.setNewSize(EntityDimensions.scalable(0.6F, 1.4F));
            event.setNewEyeHeight(1.2F);
        } else if (pose == Pose.CROUCHING) {
            event.setNewSize(EntityDimensions.scalable(0.6F, 1.2F));
            event.setNewEyeHeight(1.0F);
        }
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
