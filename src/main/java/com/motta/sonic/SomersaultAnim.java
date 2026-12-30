package com.motta.sonic;

import java.util.Map;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** Gerado a partir de animation.sonic.somersault do addon. */
public final class SomersaultAnim {
    private static float sinDeg(float degrees) {
        return Mth.sin(degrees * Mth.DEG_TO_RAD);
    }

    public static void apply(Map<String, ModelPart> bones, float t) {
        apply(bones.get("full"), new float[][] {{0F, 0F, 0F, 0F}, {0.2083F, 0F, 0F, -162.5F}, {0.4167F, 0F, 90F, -360F}, {0.5417F, -65.7415F, 21.6999F, -385.183F}, {0.6667F, -192.5F, 0F, -360F}, {0.8333F, -360F, 0F, -360F}}, new float[][] {{0F, 0F, -1F, 0F}, {0.0833F, 0.2F, -3.4F, 0F}, {0.2083F, 1F, -7F, 0F}, {0.2917F, 5.4F, -4.6F, 0F}, {0.4167F, 2F, -3F, 0F}, {0.6667F, 0F, -6F, -2F}, {0.8333F, 0F, 0F, 0F}}, t);
        apply(bones.get("pelvis"), new float[][] {{0F, 0F, 0F, 0F}, {0.4167F, 0F, 0F, 0F}, {0.625F, -5F, 0F, 0F}, {0.8333F, 0F, 0F, 0F}}, null, t);
        apply(bones.get("skull"), new float[][] {{0F, 65F, 0F, 0F}, {0.2083F, 23.6915F, 30.3264F, 39.2735F}, {0.4167F, 17.6801F, -12.3914F, -1.6575F}, {0.625F, -25F, 0F, 0F}, {0.8333F, 25F, 0F, 0F}}, new float[][] {{0F, 0F, -2F, -2F}, {0.2083F, 0F, 0F, 0F}, {0.625F, 0F, 0F, 0F}, {0.8333F, 0F, 0F, 0F}}, t);
        apply(bones.get("chest"), new float[][] {{0F, 0F, 0F, 0F}, {0.2083F, 0F, 5F, 0F}, {0.4167F, 0F, 0F, 0F}, {0.625F, -4F, 0F, 0F}, {0.8333F, -10F, 0F, 0F}}, new float[][] {{0.625F, 0F, 0F, 0F}, {0.8333F, 0F, 0F, 0F}}, t);
        apply(bones.get("arm_left"), new float[][] {{0F, -45F, 0F, 0F}, {0.2083F, -60.6722F, -38.6208F, -19.324F}, {0.4167F, -42.9793F, -27.5579F, -33.796F}, {0.625F, -25.79F, -16.53F, -72.28F}, {0.8333F, 0F, 0F, -130F}}, new float[][] {{0.625F, 0F, 0F, 0F}, {0.8333F, 0F, 0F, 0F}}, t);
        apply(bones.get("arm_right"), new float[][] {{0F, -45F, 0F, 0F}, {0.2083F, -60.6722F, 38.6208F, 19.3239F}, {0.4167F, -50.395F, 23.1633F, 34.8771F}, {0.625F, -30.24F, 13.9F, 74.93F}, {0.8333F, 0F, 0F, 135F}}, new float[][] {{0.625F, 0F, 0F, 0F}, {0.8333F, 0F, 0F, 0F}}, t);
        apply(bones.get("hand_left"), new float[][] {{0F, -52.5F, 0F, 0F}, {0.2083F, -37.5F, 0F, 0F}, {0.4167F, -36.4129F, 43.018F, -7.5219F}, {0.625F, -25F, 0F, 0F}, {0.8333F, 0F, 0F, -25F}}, null, t);
        apply(bones.get("hand_right"), new float[][] {{0F, -52.5F, 0F, 0F}, {0.2083F, -30F, 0F, 0F}, {0.4167F, -27.2266F, -22.521F, 11.1483F}, {0.625F, -25F, 0F, 0F}, {0.8333F, 0F, 0F, 20F}}, null, t);
        apply(bones.get("leg_left"), new float[][] {{0F, 55F, 0F, 0F}, {0.2083F, 45F, 0F, -17.5F}, {0.4167F, -67.2065F, -17.4621F, 2.116F}, {0.625F, 19.37F, 5.0785F, -14.1328F}, {0.8333F, 7.5F, -10F, -7.5F}}, new float[][] {{0F, 0F, 3F, -8F}, {0.2083F, 0F, 0F, -3F}, {0.4167F, 1F, 1F, -2F}, {0.625F, 0.5F, 0F, 0F}, {0.8333F, 0.5F, 0F, -1F}}, t);
        apply(bones.get("leg_right"), new float[][] {{0F, 55F, 0F, 0F}, {0.2083F, 22.5F, 0F, 17.5F}, {0.4167F, -68.7495F, 19.3381F, -7.0007F}, {0.625F, 21.5562F, -6.6079F, 16.2407F}, {0.8333F, 25F, 12.5F, 12.5F}}, new float[][] {{0F, 0F, 3F, -8F}, {0.2083F, 0F, 0F, -3F}, {0.4167F, 0F, 1F, 0F}, {0.625F, -0.5F, 0F, 0F}, {0.8333F, -1F, 2F, -4F}}, t);
        apply(bones.get("foot_left"), new float[][] {{0F, -55F, 0F, 0F}, {0.2083F, 20F, 0F, 0F}, {0.4167F, 12.5F, 0F, 0F}, {0.625F, 45F, 0F, 0F}, {0.8333F, 17.5F, 0F, 0F}}, null, t);
        apply(bones.get("foot_right"), new float[][] {{0F, -55F, 0F, 0F}, {0.2083F, 22.5F, 0F, 0F}, {0.4167F, 12.5F, 0F, 0F}, {0.625F, 55F, 0F, 0F}, {0.8333F, 22.5F, 0F, 0F}}, null, t);
    }

    private static void apply(ModelPart part, float[][] rotation, float[][] position, float t) {
        if (rotation != null) {
            part.xRot += sample(rotation, t, 1) * Mth.DEG_TO_RAD;
            part.yRot += sample(rotation, t, 2) * Mth.DEG_TO_RAD;
            part.zRot += sample(rotation, t, 3) * Mth.DEG_TO_RAD;
        }
        if (position != null) {
            part.x += sample(position, t, 1);
            part.y -= sample(position, t, 2);
            part.z += sample(position, t, 3);
        }
    }

    private static float sample(float[][] keys, float t, int axis) {
        if (t <= keys[0][0]) return keys[0][axis];
        for (int i = 1; i < keys.length; i++) {
            if (t <= keys[i][0]) {
                float f = (t - keys[i - 1][0]) / (keys[i][0] - keys[i - 1][0]);
                return Mth.lerp(f, keys[i - 1][axis], keys[i][axis]);
            }
        }
        return keys[keys.length - 1][axis];
    }
}
