package com.motta.sonic;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Contador de aneis e aneis pelo mundo. */
@Mod.EventBusSubscriber(modid = SonicMod.ID)
public final class Rings {
    private static final String KEY = "sonicRings";
    private static final int MAX_NATURAL = 45; // aneis soltos pelo mundo perto de cada jogador
    private static final int LINE = 5;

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

    /** Aneis nao se perdem com dano nem com a morte. */
    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        event.getEntity().getPersistentData().putInt(KEY, get(event.getOriginal()));
    }

    /** Espalha fileiras de aneis pelo mundo, em volta dos jogadores. */
    @SubscribeEvent
    public static void onWorld(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)
                || player.tickCount % 40 != 0 || player.isSpectator()) return;
        ServerLevel level = player.serverLevel();
        if (!level.dimensionType().hasSkyLight()) return; // so na superficie
        AABB area = player.getBoundingBox().inflate(64, 96, 64);
        if (level.getEntitiesOfClass(RingEntity.class, area, RingEntity::isNatural).size() >= MAX_NATURAL) return;

        RandomSource random = player.getRandom();
        double angle = random.nextDouble() * Math.PI * 2;
        double distance = 16 + random.nextDouble() * 40;
        double x = player.getX() + Math.cos(angle) * distance;
        double z = player.getZ() + Math.sin(angle) * distance;
        double direction = random.nextDouble() * Math.PI * 2;
        int lastY = Integer.MIN_VALUE;
        for (int i = 0; i < LINE; i++) {
            int bx = Mth.floor(x + Math.cos(direction) * i * 2);
            int bz = Mth.floor(z + Math.sin(direction) * i * 2);
            if (!level.hasChunkAt(new BlockPos(bx, 0, bz))) return;
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bx, bz);
            if (lastY != Integer.MIN_VALUE && Math.abs(y - lastY) > 2) return;
            lastY = y;
            RingEntity ring = new RingEntity(ModContent.RING.get(), level);
            ring.setPos(bx + 0.5, y + 0.3, bz + 0.5);
            ring.setNatural();
            level.addFreshEntity(ring);
        }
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
