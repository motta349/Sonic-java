package com.motta.sonic;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Lado do servidor: alvo do homing, dano dos golpes. */
@Mod.EventBusSubscriber(modid = SonicMod.ID)
public final class Combat {
    private static final double RANGE = 10.0;
    private static final float HOMING_DAMAGE = 6F, DRAGON_DAMAGE = 10F;
    private static final float DASH_DAMAGE = 5F, BOOST_DAMAGE = 10F, STOMP_DAMAGE = 8F;
    private static final int HOSTILE_TICKS = 600;

    private static final class State {
        int pose;
        float yaw;
        float lean;
        int poseTime;
        int target = -1;
        long safeUntil;
        int combo;
        long lastPunch;
    }

    private static final Map<UUID, State> STATES = new HashMap<>();
    // quem atacou quem: mobs de mods que nao usam o "alvo" padrao
    private static final Map<UUID, Map<UUID, Long>> ATTACKERS = new HashMap<>();

    private static State state(Player player) {
        return STATES.computeIfAbsent(player.getUUID(), id -> new State());
    }

    static int pose(Player player) {
        State state = STATES.get(player.getUUID());
        return state == null ? Poses.NONE : state.pose;
    }

    static void onAction(ServerPlayer player, Network.Action action) {
        State state = state(player);
        switch (action.type()) {
            case Network.Action.POSE -> {
                int pose = action.value() & 15;
                if (pose != state.pose) {
                    if (state.pose == Poses.HOMING) state.safeUntil = player.level().getGameTime() + 10;
                    boolean endedBoost = state.pose == Poses.BOOST;
                    state.pose = pose;
                    if (endedBoost) Rings.sync(player);
                    state.poseTime = 0;
                    if (pose == Poses.CHARGE) play(player, ModSounds.SPINDASH.get());
                    if (pose == Poses.DASH) play(player, ModSounds.SPIN.get());
                    if (pose == Poses.BOOST) play(player, ModSounds.BOOST.get());
                    if (pose == Poses.HOMING || pose == Poses.AIRDASH) play(player, ModSounds.HOMING.get());
                }
                state.yaw = ((action.value() >> 4) & 511) - 180F;
                state.lean = ((action.value() >> 13) & 511) - 180F;
                player.refreshDimensions(); // o tamanho muda no spin
                Network.toTracking(player, new Network.PoseSync(player.getId(), pose, state.yaw, state.lean));
            }
            case Network.Action.HOMING_HIT -> {
                Entity entity = player.level().getEntity(action.value());
                if (state.pose == Poses.HOMING && entity instanceof LivingEntity target && isTarget(player, target)
                        && player.getBoundingBox().inflate(3.0).intersects(target.getBoundingBox())) {
                    target.invulnerableTime = 0;
                    target.hurt(player.damageSources().playerAttack(player),
                            target instanceof EnderDragon ? DRAGON_DAMAGE : HOMING_DAMAGE);
                    play(player, ModSounds.PUNCH.get());
                }
            }
            case Network.Action.STOMP_LAND -> {
                if (state.pose == Poses.STOMP) stomp(player);
            }
            default -> {}
        }
    }

    private static void stomp(ServerPlayer player) {
        for (LivingEntity target : player.level().getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(3.0, 1.5, 3.0), e -> canHit(player, e))) {
            if (target.hurt(player.damageSources().playerAttack(player), STOMP_DAMAGE)) {
                target.knockback(0.9, player.getX() - target.getX(), player.getZ() - target.getZ());
            }
        }
        ((ServerLevel) player.level()).sendParticles(ParticleTypes.EXPLOSION,
                player.getX(), player.getY() + 0.2, player.getZ(), 6, 1.2, 0.1, 1.2, 0.0);
        play(player, ModSounds.STOMP.get());
    }

    private static void play(ServerPlayer player, SoundEvent sound) {
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                sound, SoundSource.PLAYERS, 0.7F, 1.0F);
    }

    /** Golpes em area nunca acertam jogadores, bichos domados ou suportes de armadura. */
    private static boolean canHit(Player player, LivingEntity e) {
        if (e == player || e instanceof Player || e instanceof ArmorStand || !e.isAlive()) return false;
        if (e instanceof TamableAnimal pet && pet.isTame()) return false;
        return !e.isAlliedTo(player);
    }

    /** Alvo do homing: qualquer mob hostil (de mod tambem) ou que esteja querendo te atacar. */
    private static boolean isTarget(Player player, LivingEntity e) {
        if (!canHit(player, e) || e.isInvisible()) return false;
        if (e instanceof Enemy || e.getType().getCategory() == MobCategory.MONSTER) return true;
        if (e instanceof Mob mob && mob.getTarget() == player) return true;
        if (e instanceof NeutralMob neutral && player.getUUID().equals(neutral.getPersistentAngerTarget())) return true;
        Long until = ATTACKERS.getOrDefault(player.getUUID(), Map.of()).get(e.getUUID());
        return until != null && until > player.level().getGameTime();
    }

    private static int findTarget(ServerPlayer player) {
        Vec3 eye = player.getEyePosition();
        // so vale o que esta na frente do jogador
        Vec3 look = Vec3.directionFromRotation(0, player.getYRot());
        int best = -1;
        double bestScore = Double.MAX_VALUE;
        AABB area = player.getBoundingBox().inflate(RANGE);
        for (LivingEntity e : player.level().getEntitiesOfClass(LivingEntity.class, area, t -> isTarget(player, t))) {
            Vec3 to = e.getBoundingBox().getCenter().subtract(eye);
            double distance = to.length();
            if (distance > RANGE || !player.hasLineOfSight(e)) continue;
            double dot = new Vec3(to.x, 0, to.z).normalize().dot(look);
            if (dot < 0.25) continue; // atras ou muito de lado
            double score = distance * (2.0 - dot);
            if (score < bestScore) {
                bestScore = score;
                best = e.getId();
            }
        }
        return best;
    }

    @SubscribeEvent
    public static void onTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        State state = state(player);
        state.poseTime++;

        if (state.pose == Poses.STOMP || state.pose == Poses.HOMING || state.pose == Poses.CLIMB
                || state.pose == Poses.DASH) {
            player.resetFallDistance();
        }

        if (state.pose == Poses.DASH && state.poseTime <= 130) {
            for (LivingEntity target : player.level().getEntitiesOfClass(LivingEntity.class,
                    player.getBoundingBox().inflate(1.0, 0.3, 1.0), e -> canHit(player, e))) {
                if (target.invulnerableTime <= 0
                        && target.hurt(player.damageSources().playerAttack(player), DASH_DAMAGE)) {
                    target.knockback(1.2, player.getX() - target.getX(), player.getZ() - target.getZ());
                }
            }
        }

        if (state.pose == Poses.CHARGE || state.pose == Poses.DASH) {
            ((ServerLevel) player.level()).sendParticles(ParticleTypes.POOF,
                    player.getX(), player.getY() + 0.1, player.getZ(), 2, 0.3, 0.05, 0.3, 0.02);
        }

        // durante o homing a mira fica presa no alvo atual
        if (state.pose == Poses.BOOST) {
            Rings.drain(player);
            player.resetFallDistance();
            for (LivingEntity target : player.level().getEntitiesOfClass(LivingEntity.class,
                    player.getBoundingBox().inflate(1.5, 0.5, 1.5), e -> canHit(player, e))) {
                if (target.invulnerableTime <= 0
                        && target.hurt(player.damageSources().playerAttack(player), BOOST_DAMAGE)) {
                    target.knockback(1.6, player.getX() - target.getX(), player.getZ() - target.getZ());
                }
            }
        }

        if (player.tickCount % 3 == 0 && state.pose != Poses.HOMING) {
            // a mira so aparece no ar, como no addon
            int target = player.onGround() || player.isSpectator() || player.isPassenger()
                    ? -1 : findTarget(player);
            if (target != state.target) {
                state.target = target;
                Network.toPlayer(player, new Network.Target(target));
            }
        }
    }

    /** Nada acerta o jogador enquanto ele faz o homing attack. */
    @SubscribeEvent
    public static void onIncomingAttack(LivingAttackEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)
                || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        State state = state(player);
        // no spin dash so passam fogo e dano de pocao
        if ((state.pose == Poses.CHARGE || state.pose == Poses.DASH)
                && !event.getSource().is(DamageTypeTags.IS_FIRE)
                && !event.getSource().is(DamageTypes.MAGIC)
                && !event.getSource().is(DamageTypes.INDIRECT_MAGIC)) {
            event.setCanceled(true);
            return;
        }
        if (state.pose == Poses.HOMING && state.poseTime <= 100
                || player.level().getGameTime() < state.safeUntil) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onHurt(LivingHurtEvent event) {
        if (event.getEntity() instanceof ServerPlayer hurt && event.getAmount() > 0F) {
            Network.toPlayer(hurt, new Network.Hurt()); // sai do spin e afunda na lava
        }
        if (event.getEntity() instanceof ServerPlayer player
                && event.getSource().getEntity() instanceof LivingEntity attacker && attacker != player) {
            ATTACKERS.computeIfAbsent(player.getUUID(), id -> new HashMap<>())
                    .put(attacker.getUUID(), player.level().getGameTime() + HOSTILE_TICKS);
        }
    }

    @SubscribeEvent
    public static void onAttack(AttackEntityEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && event.getTarget() instanceof LivingEntity) {
            play(player, ModSounds.PUNCH.get());
            // sequencia de socos do addon
            State state = state(player);
            long now = player.level().getGameTime();
            state.combo = now - state.lastPunch > 25 ? 0 : (state.combo + 1) % 4;
            state.lastPunch = now;
            Network.toAll(player, new Network.Punch(player.getId(), state.combo));
        }
    }

    @SubscribeEvent
    public static void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof Player other && event.getEntity() instanceof ServerPlayer viewer) {
            State state = state(other);
            Network.toPlayer(viewer, new Network.PoseSync(other.getId(), state.pose, state.yaw, state.lean));
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        STATES.remove(event.getEntity().getUUID());
        ATTACKERS.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        STATES.remove(event.getEntity().getUUID());
        ATTACKERS.remove(event.getEntity().getUUID());
    }
}
