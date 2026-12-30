package com.motta.sonic;

import java.util.function.Supplier;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public final class Network {
    private static final String VERSION = "5";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(SonicMod.ID, "main"), () -> VERSION, VERSION::equals, VERSION::equals);

    /** Cliente -> servidor. */
    public record Action(int type, int value) {
        public static final int POSE = 0, HOMING_HIT = 1, STOMP_LAND = 2;
    }

    /** Servidor -> cliente: pose de um jogador. */
    public record PoseSync(int playerId, int pose, float yaw, float lean) {}

    /** Servidor -> cliente: alvo do homing attack (-1 = nenhum). */
    public record Target(int entityId) {}

    /** Servidor -> cliente: soco numa entidade. */
    public record Punch(int playerId, int combo) {}

    /** Servidor -> cliente: quantos aneis voce tem. */
    public record RingCount(int count, float energy) {}

    /** Servidor -> cliente: voce levou dano. */
    public record Hurt() {}

    public static void register() {
        CHANNEL.registerMessage(3, Punch.class,
                (m, b) -> { b.writeVarInt(m.playerId()); b.writeVarInt(m.combo()); },
                b -> new Punch(b.readVarInt(), b.readVarInt()),
                (m, c) -> onClient(c, () -> Poses.punch(m.playerId(), m.combo())));
        CHANNEL.registerMessage(4, RingCount.class,
                (m, b) -> { b.writeVarInt(m.count()); b.writeFloat(m.energy()); },
                b -> new RingCount(b.readVarInt(), b.readFloat()),
                (m, c) -> onClient(c, () -> Poses.setRings(m.count(), m.energy())));
        CHANNEL.registerMessage(5, Hurt.class,
                (m, b) -> {},
                b -> new Hurt(),
                (m, c) -> onClient(c, Poses::hurt));
        CHANNEL.registerMessage(0, Action.class,
                (m, b) -> { b.writeVarInt(m.type()); b.writeInt(m.value()); },
                b -> new Action(b.readVarInt(), b.readInt()),
                Network::onAction);
        CHANNEL.registerMessage(1, PoseSync.class,
                (m, b) -> { b.writeVarInt(m.playerId()); b.writeVarInt(m.pose()); b.writeFloat(m.yaw()); b.writeFloat(m.lean()); },
                (FriendlyByteBuf b) -> new PoseSync(b.readVarInt(), b.readVarInt(), b.readFloat(), b.readFloat()),
                (m, c) -> onClient(c, () -> Poses.set(m.playerId(), m.pose(), m.yaw(), m.lean())));
        CHANNEL.registerMessage(2, Target.class,
                (m, b) -> b.writeInt(m.entityId()),
                b -> new Target(b.readInt()),
                (m, c) -> onClient(c, () -> Poses.setTarget(m.entityId())));
    }

    private static void onAction(Action message, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> {
            ServerPlayer player = ctx.getSender();
            if (player != null) Combat.onAction(player, message);
        });
        ctx.setPacketHandled(true);
    }

    private static void onClient(Supplier<NetworkEvent.Context> context, Runnable task) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> task));
        ctx.setPacketHandled(true);
    }

    public static void toTracking(Player player, Object message) {
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY.with(() -> player), message);
    }

    public static void toAll(Player player, Object message) {
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player), message);
    }

    public static void toPlayer(ServerPlayer player, Object message) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), message);
    }
}
