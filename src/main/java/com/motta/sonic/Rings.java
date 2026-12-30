package com.motta.sonic;

import net.minecraft.world.level.ChunkPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.monster.Enemy;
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

    private static final String BOOST_KEY = "sonicBoost";
    private static final float PER_RING = 0.2F;   // 5 aneis enchem a barra
    private static final int CHANCE = 6;          // em media 1 anel a cada 6 chunks
    private static final int RADIUS = 4;          // chunks em volta do jogador
    private static final long REROLL = 24000L;    // um chunk sem anel pode ganhar outro depois de um dia

    public static int get(Player player) {
        return player.getPersistentData().getInt(KEY);
    }

    private static void set(ServerPlayer player, int value) {
        player.getPersistentData().putInt(KEY, Math.max(0, Math.min(999, value)));
        sync(player);
    }

    static void sync(ServerPlayer player) {
        Network.toPlayer(player, new Network.RingCount(get(player), player.getPersistentData().getFloat(BOOST_KEY)));
    }

    /** Gasta a barra enquanto o boost esta ligado. */
    static void drain(ServerPlayer player) {
        float energy = player.getPersistentData().getFloat(BOOST_KEY);
        player.getPersistentData().putFloat(BOOST_KEY, Math.max(0F, energy - 1F / 140F));
    }

    static void collect(ServerPlayer player) {
        float energy = player.getPersistentData().getFloat(BOOST_KEY);
        player.getPersistentData().putFloat(BOOST_KEY, Math.min(1F, energy + PER_RING));
        set(player, get(player) + 1);
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                ModSounds.RING.get(), SoundSource.PLAYERS, 0.5F, 1.0F);
    }

    /** Aneis nao se perdem com dano nem com a morte. */
    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        event.getEntity().getPersistentData().putInt(KEY, get(event.getOriginal()));
        event.getEntity().getPersistentData().putFloat(BOOST_KEY,
                event.getOriginal().getPersistentData().getFloat(BOOST_KEY));
    }

    /** Aneis soltos, um por chunk e so em alguns chunks. */
    @SubscribeEvent
    public static void onWorld(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)
                || player.tickCount % 40 != 0 || player.isSpectator()) return;
        ServerLevel level = player.serverLevel();
        if (!level.dimensionType().hasSkyLight()) return; // so na superficie
        RingChunks done = RingChunks.of(level);
        RandomSource random = player.getRandom();
        ChunkPos center = player.chunkPosition();
        for (int cx = center.x - RADIUS; cx <= center.x + RADIUS; cx++) {
            for (int cz = center.z - RADIUS; cz <= center.z + RADIUS; cz++) {
                long key = ChunkPos.asLong(cx, cz);
                if (!done.due(key, level.getGameTime(), REROLL)) continue;
                if (level.getChunkSource().getChunkNow(cx, cz) == null || !level.areEntitiesLoaded(key)) continue;
                done.mark(key, level.getGameTime());
                if (random.nextInt(CHANCE) != 0) continue;
                ChunkPos chunk = new ChunkPos(cx, cz);
                AABB area = new AABB(chunk.getMinBlockX(), level.getMinBuildHeight(), chunk.getMinBlockZ(),
                        chunk.getMaxBlockX() + 1, level.getMaxBuildHeight(), chunk.getMaxBlockZ() + 1);
                if (!level.getEntitiesOfClass(RingEntity.class, area).isEmpty()) continue;
                int x = chunk.getMinBlockX() + random.nextInt(16);
                int z = chunk.getMinBlockZ() + random.nextInt(16);
                int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                RingEntity ring = new RingEntity(ModContent.RING.get(), level);
                ring.setPos(x + 0.5, y + 0.3, z + 0.5);
                level.addFreshEntity(ring);
            }
        }
    }

    /** Monstros derrotados pelo jogador soltam 1 anel. */
    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof Enemy) || event.getEntity().level().isClientSide
                || !(event.getSource().getEntity() instanceof Player)) return;
        RingEntity ring = new RingEntity(ModContent.RING.get(), event.getEntity().level());
        ring.setPos(event.getEntity().getX(), event.getEntity().getY() + 0.4, event.getEntity().getZ());
        ring.launch(new Vec3((event.getEntity().getRandom().nextDouble() - 0.5) * 0.25, 0.25,
                (event.getEntity().getRandom().nextDouble() - 0.5) * 0.25), 10);
        event.getEntity().level().addFreshEntity(ring);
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
