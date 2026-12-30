package com.motta.sonic;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** Lembra em quais chunks o sorteio de anel ja foi feito. */
public class RingChunks extends SavedData {
    private final Map<Long, Long> rolled = new HashMap<>();

    static RingChunks of(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(RingChunks::load, RingChunks::new, "sonicmod_rings");
    }

    private static RingChunks load(CompoundTag tag) {
        RingChunks data = new RingChunks();
        long[] chunks = tag.getLongArray("Chunks");
        long[] times = tag.getLongArray("Times");
        for (int i = 0; i < Math.min(chunks.length, times.length); i++) data.rolled.put(chunks[i], times[i]);
        return data;
    }

    boolean due(long chunk, long now, long wait) {
        Long last = rolled.get(chunk);
        return last == null || now - last >= wait;
    }

    void mark(long chunk, long now) {
        rolled.put(chunk, now);
        setDirty();
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        long[] chunks = new long[rolled.size()];
        long[] times = new long[rolled.size()];
        int i = 0;
        for (Map.Entry<Long, Long> entry : rolled.entrySet()) {
            chunks[i] = entry.getKey();
            times[i++] = entry.getValue();
        }
        tag.putLongArray("Chunks", chunks);
        tag.putLongArray("Times", times);
        return tag;
    }
}
