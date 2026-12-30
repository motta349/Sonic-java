package com.motta.sonic;

import java.util.HashMap;
import java.util.Map;

/** Estado visual guardado no cliente (nao usa classes exclusivas do cliente). */
public final class Poses {
    public static final int NONE = 0, CHARGE = 1, DASH = 2, HOMING = 3, STOMP = 4, CLIMB = 5;

    public record Pose(int id, float yaw) {}

    private static final Map<Integer, Pose> POSES = new HashMap<>();
    public static int target = -1;

    public static void set(int entityId, int pose, float yaw) {
        if (pose == NONE) POSES.remove(entityId);
        else POSES.put(entityId, new Pose(pose, yaw));
    }

    public static Pose get(int entityId) {
        return POSES.getOrDefault(entityId, new Pose(NONE, 0F));
    }

    public static void setTarget(int entityId) {
        target = entityId;
    }

    public static void clear() {
        POSES.clear();
        target = -1;
    }
}
