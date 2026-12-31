package com.motta.sonic;

import java.util.HashMap;
import java.util.Map;

/** Estado visual guardado no cliente (nao usa classes exclusivas do cliente). */
public final class Poses {
    public static final int NONE = 0, CHARGE = 1, DASH = 2, HOMING = 3, STOMP = 4, CLIMB = 5, AIRDASH = 6, SOMERSAULT = 7, BOOST = 8, TRICK = 9;

    public record Pose(int id, float yaw, float lean, long start) {
        /** Segundos desde que a pose comecou. */
        public float seconds() {
            return (System.currentTimeMillis() - start) / 1000F;
        }
    }

    private static final Map<Integer, Pose> POSES = new HashMap<>();
    public static int target = -1;
    // so no cliente
    public static int rings;
    public static float energy;
    public static boolean hurtNow;
    public static int noLava; // ticks sem correr na lava depois de levar dano
    public static boolean waterRun = true, wallRun = true;

    public record Punch(int combo, long start) {
        public float seconds() {
            return (System.currentTimeMillis() - start) / 1000F;
        }
    }

    private static final Map<Integer, Punch> PUNCHES = new HashMap<>();

    public static void punch(int entityId, int combo) {
        PUNCHES.put(entityId, new Punch(combo, System.currentTimeMillis()));
    }

    public static Punch getPunch(int entityId) {
        Punch punch = PUNCHES.get(entityId);
        return punch != null && punch.seconds() < 0.45F ? punch : null;
    }

    public static void setRings(int count, float boost) {
        rings = count;
        energy = boost;
    }

    public static void hurt() {
        hurtNow = true;
        noLava = 60;
    }

    public static void set(int entityId, int pose, float yaw, float lean) {
        if (pose == NONE) POSES.remove(entityId);
        else {
            Pose old = POSES.get(entityId);
            long start = old != null && old.id() == pose ? old.start() : System.currentTimeMillis();
            POSES.put(entityId, new Pose(pose, yaw, lean, start));
        }
    }

    public static Pose get(int entityId) {
        return POSES.getOrDefault(entityId, new Pose(NONE, 0F, 0F, 0L));
    }

    public static void setTarget(int entityId) {
        target = entityId;
    }

    public static void clear() {
        POSES.clear();
        PUNCHES.clear();
        rings = 0;
        energy = 0F;
        hurtNow = false;
        noLava = 0;
        target = -1;
    }
}
