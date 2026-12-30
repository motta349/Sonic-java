package com.motta.sonic;

import java.util.Map;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** Gerado a partir de animation.sonic.jumpdash do addon. */
public final class DashAnim {
    private static float sinDeg(float degrees) {
        return Mth.sin(degrees * Mth.DEG_TO_RAD);
    }

    public static void apply(Map<String, ModelPart> bones, float t) {
        apply(bones.get("full"), new float[][] {{0F, 0F, 0F, 0F}, {0.0833F, 5F, 0F, 0F}, {0.2083F, 20F, 0F, 0F}, {0.3333F, 17.5F, 0F, 0F}, {0.4167F, 17.5F, 0F, 0F}, {0.5417F, 0F, 0F, 0F}}, new float[][] {{0.0833F, 0F, 0F, 0F}, {0.2083F, 0F, 0F, -6F}, {0.3333F, 0F, 0F, -7F}, {0.4167F, 0F, 0F, -8F}, {0.5833F, 0F, 0F, 0F}}, t);
        apply(bones.get("pelvis"), new float[][] {{0F, 0F, 0F, 0F}, {0.0833F, 10F, 0F, 0F}, {0.2083F, 30F, 0F, 0F}, {0.4167F, 30F, 0F, 0F}, {0.5417F, 0F, 0F, 0F}}, null, t);
        apply(bones.get("skull"), new float[][] {{0F, 25F, 0F, 0F}, {0.0833F, 25F, 0F, 0F}, {0.2083F, -40F, 0F, 0F}, {0.3333F, -45F, 0F, 0F}, {0.4167F, -37.5F, 0F, 0F}, {0.5417F, (25F+sinDeg(t*100F+20F)*5F), 0F, 0F}}, null, t);
        apply(bones.get("chest"), new float[][] {{0F, -10F, 0F, 0F}, {0.0833F, 0F, 0F, 0F}, {0.3333F, -2.5F, 0F, 0F}, {0.4167F, -7.5F, 0F, 0F}, {0.5417F, (-10F-sinDeg(t*100F+20F)*3F), 0F, 0F}}, null, t);
        apply(bones.get("arm_left"), new float[][] {{0F, 0F, 0F, -130F}, {0.0833F, 0F, 0F, -92.5F}, {0.2083F, -2.629F, -47.7266F, -75.3576F}, {0.3333F, 4.871F, -47.7266F, -75.3576F}, {0.4167F, 15.1447F, -46.6419F, -82.5423F}, {0.5417F, 0F, 0F, (-130F-sinDeg(t*100F-2F)*-6F)}}, new float[][] {{0F, 0F, 0F, 0F}, {0.2083F, 0F, 0F, 0F}, {0.5417F, 0F, 0F, 0F}}, t);
        apply(bones.get("arm_right"), new float[][] {{0F, 0F, 0F, 135F}, {0.0833F, 0F, 0F, 95F}, {0.2083F, 14.1366F, 44.7358F, 85.5256F}, {0.3333F, 19.1366F, 44.7358F, 85.5256F}, {0.4167F, 28.4139F, 42.5197F, 91.7205F}, {0.5417F, 0F, (-0F-sinDeg(t*120F-2F)*-6F), (135F-sinDeg(t*120F-2F)*6F)}}, null, t);
        apply(bones.get("hand_left"), new float[][] {{0F, 0F, 0F, -25F}, {0.0833F, 0F, 0F, 5F}, {0.2083F, -22.5F, 0F, 5F}, {0.3333F, -35F, 0F, 5F}, {0.4167F, -40F, 0F, 5F}, {0.5417F, 0F, 0F, (-25F+sinDeg(t*100F*2F)*5F)}}, null, t);
        apply(bones.get("hand_right"), new float[][] {{0F, 0F, 0F, 20F}, {0.0833F, 0F, 0F, -7.5F}, {0.2083F, -47.5F, 0F, -7.5F}, {0.3333F, -55F, 0F, -7.5F}, {0.4167F, -60F, 0F, -7.5F}, {0.5417F, 0F, 0F, (20F+sinDeg(t*100F*2F)*5F)}}, null, t);
        apply(bones.get("leg_left"), new float[][] {{0F, 7.5F, -10F, -7.5F}, {0.0833F, 25F, -10F, -7.5F}, {0.2083F, 40.7425F, -2.4469F, -14.0646F}, {0.3333F, 45.7425F, -2.4469F, -14.0646F}, {0.4167F, 43.2425F, -2.4469F, -14.0646F}, {0.5417F, (7.5F+sinDeg(t*100F+20F)*6F), -10F, -7.5F}}, new float[][] {{0F, 0.5F, 0F, -1F}, {0.2083F, 0.5F, 0F, 0F}, {0.3333F, 0.5F, 0F, -1F}, {0.5417F, 0.5F, 0F, -1F}}, t);
        apply(bones.get("leg_right"), new float[][] {{0F, 25F, 12.5F, 12.5F}, {0.0833F, 30F, 12.5F, 12.5F}, {0.2083F, 70.5128F, -3.7158F, 19.122F}, {0.3333F, 73.0128F, -3.7158F, 19.122F}, {0.4167F, 75.5128F, -3.7158F, 19.122F}, {0.5417F, (25F-sinDeg(t*80F+20F)*6F), 12.5F, 12.5F}}, new float[][] {{0F, -1F, 2F, -4F}, {0.0833F, -1F, 3F, -4F}, {0.2083F, -1F, 0F, 1F}, {0.3333F, -1F, 0F, -1F}, {0.4167F, -1F, 0F, -2F}, {0.5417F, -1F, 2F, -4F}}, t);
        apply(bones.get("foot_left"), new float[][] {{0F, 17.5F, 0F, 0F}, {0.0833F, 25F, 0F, 0F}, {0.2083F, 35F, 0F, 0F}, {0.3333F, 40F, 0F, 0F}, {0.5417F, (17.5F+sinDeg(t*100F*2F)*5F), 0F, 0F}}, null, t);
        apply(bones.get("foot_right"), new float[][] {{0F, 22.5F, 0F, 0F}, {0.0833F, 7.5F, 0F, 0F}, {0.2083F, 17.5F, 0F, 0F}, {0.3333F, 22.5F, 0F, 0F}, {0.4167F, 27.5F, 0F, 0F}, {0.5417F, (22.5F+sinDeg(t*100F*2F)*5F), 0F, 0F}}, null, t);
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
