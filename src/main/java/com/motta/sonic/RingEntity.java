package com.motta.sonic;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

/** Anel parado (colocado) ou solto (caindo e quicando, some em 10 s). */
public class RingEntity extends Entity {
    private boolean loose;
    private boolean natural;
    private int delay;
    private int life;

    public RingEntity(EntityType<? extends RingEntity> type, Level level) {
        super(type, level);
    }

    public void launch(Vec3 motion, int pickupDelay) {
        loose = true;
        delay = pickupDelay;
        setDeltaMovement(motion);
    }

    /** Anel que o proprio mundo criou: some depois de 5 minutos. */
    public void setNatural() {
        natural = true;
    }

    public boolean isNatural() {
        return natural;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) return;
        if (natural && ++life > 6000) {
            discard();
            return;
        }
        if (loose) {
            Vec3 v = getDeltaMovement().add(0, -0.04, 0);
            setDeltaMovement(v);
            move(MoverType.SELF, v);
            double y = onGround() && v.y < -0.1 ? -v.y * 0.6 : getDeltaMovement().y;
            setDeltaMovement(getDeltaMovement().x * 0.96, y, getDeltaMovement().z * 0.96);
            if (++life > 200) {
                discard();
                return;
            }
        }
        if (delay > 0) {
            delay--;
            return;
        }
        for (ServerPlayer player : level().getEntitiesOfClass(ServerPlayer.class,
                getBoundingBox().inflate(0.6), p -> p.isAlive() && !p.isSpectator())) {
            Rings.collect(player);
            discard();
            return;
        }
    }

    @Override
    protected void defineSynchedData() {}

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        loose = tag.getBoolean("Loose");
        natural = tag.getBoolean("Natural");
        life = tag.getInt("Life");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putBoolean("Loose", loose);
        tag.putBoolean("Natural", natural);
        tag.putInt("Life", life);
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
