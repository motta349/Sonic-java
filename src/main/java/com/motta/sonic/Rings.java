package com.motta.sonic;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Contador de aneis (some ao morrer). */
@Mod.EventBusSubscriber(modid = SonicMod.ID)
public final class Rings {
    private static final String KEY = "sonicRings";
    private static final String GRACE = "sonicRingGrace";
    private static final int MAX_SPREAD = 32;

    public static int get(Player player) {
        return player.getPersistentData().getInt(KEY);
    }

    private static void set(ServerPlayer player, int value) {
        player.getPersistentData().putInt(KEY, Math.max(0, Math.min(999, value)));
        sync(player);
    }

    private static void sync(ServerPlayer player) {
        Network.toPlayer(player, new Network.RingCount(get(player)));
    }

    static void collect(ServerPlayer player) {
        set(player, get(player) + 1);
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                ModSounds.RING.get(), SoundSource.PLAYERS, 0.5F, 1.0F);
    }

    /** Levou golpe tendo aneis: espalha os aneis e nao perde vida. Devolve true se protegeu. */
    static boolean protect(ServerPlayer player, DamageSource source) {
        if (player.getAbilities().invulnerable || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return false;
        long now = player.level().getGameTime();
        if (now < player.getPersistentData().getLong(GRACE)) return true; // piscando depois do golpe
        // so golpes de mobs, projeteis e explosoes
        if (source.getEntity() == null && !source.is(DamageTypeTags.IS_EXPLOSION)) return false;
        int rings = get(player);
        if (rings <= 0) return false;

        player.getPersistentData().putLong(GRACE, now + 30);
        int amount = Math.min(rings, MAX_SPREAD);
        for (int i = 0; i < amount; i++) {
            double angle = Math.PI * 2 * i / amount;
            double speed = 0.25 + 0.15 * (i % 2);
            RingEntity ring = new RingEntity(ModContent.RING.get(), player.level());
            ring.setPos(player.getX(), player.getY() + 0.6, player.getZ());
            ring.launch(new Vec3(Math.cos(angle) * speed, 0.3 + 0.15 * (i % 3), Math.sin(angle) * speed), 30);
            player.level().addFreshEntity(ring);
        }
        set(player, 0);
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                ModSounds.RING_SPREAD.get(), SoundSource.PLAYERS, 0.8F, 1.0F);
        return true;
    }

    /** Monstros derrotados pelo jogador soltam de 1 a 3 aneis. */
    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof Enemy) || event.getEntity().level().isClientSide
                || !(event.getSource().getEntity() instanceof Player)) return;
        int amount = 1 + event.getEntity().getRandom().nextInt(3);
        for (int i = 0; i < amount; i++) {
            RingEntity ring = new RingEntity(ModContent.RING.get(), event.getEntity().level());
            ring.setPos(event.getEntity().getX(), event.getEntity().getY() + 0.4, event.getEntity().getZ());
            ring.launch(new Vec3((event.getEntity().getRandom().nextDouble() - 0.5) * 0.25, 0.25,
                    (event.getEntity().getRandom().nextDouble() - 0.5) * 0.25), 10);
            event.getEntity().level().addFreshEntity(ring);
        }
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) sync(player);
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) sync(player);
    }

    @SubscribeEvent
    public static void onDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) sync(player);
    }
}
