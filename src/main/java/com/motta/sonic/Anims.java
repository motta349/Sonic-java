package com.motta.sonic;

import java.util.Map;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** Gerado a partir das animacoes do addon. */
public final class Anims {
    /** Valores que as formulas das animacoes usam. */
    public static final class Context {
        float t, headX, headY, turn, speed;

        Context(float t, float headX, float headY, float turn, float speed) {
            this.t = t;
            this.headX = headX;
            this.headY = headY;
            this.turn = turn;
            this.speed = speed;
        }

        void wrap(float length, boolean loop) {
            if (length > 0F) t = loop ? t % length : Math.min(t, length);
        }
    }

    private static float sin(float degrees) {
        return Mth.sin(degrees * Mth.DEG_TO_RAD);
    }

    private static float cos(float degrees) {
        return Mth.cos(degrees * Mth.DEG_TO_RAD);
    }

    public static void idle(Map<String, ModelPart> bones, Context c) {
        c.wrap(8F, true);
        apply(bones.get("root"), null, new float[][] {{0F, 0F, 0F, 0F}}, c.t);
        apply(bones.get("pelvis"), new float[][] {{0F, - sin ( c.t * 100F ) * 2F, 0F, 0F}}, null, c.t);
        apply(bones.get("skull"), new float[][] {{0F, 2.5F + sin ( c.t * 100F ) * 4F, 0F, 0F}}, null, c.t);
        apply(bones.get("arm_left"), new float[][] {{0F, 10F - sin ( c.t * 100F ) * 4F, 0F, - 20F - sin ( c.t * 120F + 20F ) * 2F}}, new float[][] {{0F, 0F, 0F, 0F}}, c.t);
        apply(bones.get("arm_right"), new float[][] {{0F, 10F - sin ( c.t * 100F ) * 4F, 0F, 20F + sin ( c.t * 120F + 20F ) * 2F}}, null, c.t);
        apply(bones.get("hand_left"), new float[][] {{0F, - 15F + sin ( c.t * 100F ) * 8F, 0F, 0F}}, null, c.t);
        apply(bones.get("hand_right"), new float[][] {{0F, - 15F + sin ( c.t * 100F ) * 8F, 0F, 0F}}, null, c.t);
        apply(bones.get("leg_left"), new float[][] {{0F, 7.5F, -5F, -7.5F}}, new float[][] {{0F, 0.5F, 0F, 0F}}, c.t);
        apply(bones.get("leg_right"), new float[][] {{0F, 7.5F, 5F, 7.5F}}, new float[][] {{0F, -0.5F, 0F, 0F}}, c.t);
        apply(bones.get("foot_left"), new float[][] {{0F, -7.5F, 0F, 7.5F}}, null, c.t);
        apply(bones.get("foot_right"), new float[][] {{0F, -7.5F, 0F, -7.5F}}, null, c.t);
    }

    public static void walk(Map<String, ModelPart> bones, Context c) {
        c.wrap(0F, true);
        apply(bones.get("root"), new float[][] {{0F, sin ( c.t * 720F - 90F ) * 5F, sin ( c.t * 360F ) * 5F, sin ( c.t * 360F - 90F ) * 3F}}, new float[][] {{0F, 0F, - sin ( c.t * 720F ) * 1F - 1F, sin ( c.t * 720F - 90F ) * 2F}}, c.t);
        apply(bones.get("pelvis"), null, new float[][] {{0F, 0F, -1F, 0F}}, c.t);
        apply(bones.get("skull"), new float[][] {{0F, - sin ( c.t * 720F - 90F - 30F ) * 5F, 0F, - sin ( c.t * 360F - 90F - 30F ) * 5F}}, null, c.t);
        apply(bones.get("arm_left"), new float[][] {{0F, - sin ( c.t * 360F - 270F - 40F - 40F ) * 40F + 10F, 0F, - sin ( c.t * 720F + 270F ) * 10F - 17.5F}}, null, c.t);
        apply(bones.get("arm_right"), new float[][] {{0F, sin ( c.t * 360F - 270F - 40F - 40F ) * 40F + 10F, 0F, sin ( c.t * 720F + 270F ) * 10F + 17.5F}}, null, c.t);
        apply(bones.get("hand_left"), new float[][] {{0F, - sin ( c.t * 360F - 270F - 40F ) * 35F - 35F, 0F, 0F}}, null, c.t);
        apply(bones.get("hand_right"), new float[][] {{0F, sin ( c.t * 360F - 270F - 40F ) * 35F - 35F, 0F, 0F}}, null, c.t);
        apply(bones.get("leg_left"), new float[][] {{0F, sin ( c.t * 360F - 270F - 40F ) * 30F + 2F, 0F, 0F}}, new float[][] {{0F, 0F, sin ( c.t * 360F - 60F ) * 1F + 1F, 0F}}, c.t);
        apply(bones.get("leg_right"), new float[][] {{0F, - sin ( c.t * 360F - 270F - 40F ) * 30F + 2F, 0F, 0F}}, new float[][] {{0F, 0F, - sin ( c.t * 360F - 60F ) * 1F + 1F, 0F}}, c.t);
        apply(bones.get("foot_left"), new float[][] {{0F, - sin ( c.t * 360F - 40F - 90F ) * 30F - 5F, 0F, 0F}}, null, c.t);
        apply(bones.get("foot_right"), new float[][] {{0F, sin ( c.t * 360F - 40F - 90F ) * 30F - 5F, 0F, 0F}}, null, c.t);
    }

    public static void jog(Map<String, ModelPart> bones, Context c) {
        c.wrap(0.75F, true);
        apply(bones.get("root"), new float[][] {{0F, 10F, 0F, 0F}}, new float[][] {{0F, 0F, 1F, 2F}, {0.2083F, 0F, 0F, 0F}, {0.375F, 0F, 1.24F, 2F}, {0.5833F, 0F, 0.23F, 0F}, {0.75F, 0F, 1F, 2F}}, c.t);
        apply(bones.get("pelvis"), new float[][] {{0F, 15.0547F, -4.8293F, -1.2971F}, {0.375F, 15.0547F, 4.8293F, 1.2971F}, {0.75F, 15.0547F, -4.8293F, -1.2971F}}, new float[][] {{0F, 0F, -1F, 0F}}, c.t);
        apply(bones.get("skull"), new float[][] {{0F, - 17.5462F + c.headX / 2F, 4.8812F + c.headY / 2F, -1.0848F}, {0.1667F, - 20.9527F + c.headX / 2F, 2.2883F + c.headY / 2F, -0.4595F}, {0.375F, - 17.5071F + c.headX / 2F, - 2.4786F + c.headY / 2F, 0.3266F}, {0.5417F, - 17.6486F + c.headX / 2F, - 0.7913F + c.headY / 2F, 0.1471F}, {0.75F, - 17.5462F + c.headX / 2F, 4.8812F + c.headY / 2F, -1.0848F}}, null, c.t);
        apply(bones.get("chest"), new float[][] {{0F, 0F, -12.5F, 0F}, {0.375F, 0F, 12.5F, 0F}, {0.75F, 0F, -12.5F, 0F}}, null, c.t);
        apply(bones.get("arm_left"), new float[][] {{0F, 56.9402F, 23.5711F, -14.5895F}, {0.375F, -87.4312F, 12.2766F, -43.643F}, {0.75F, 56.9402F, 23.5711F, -14.5895F}}, null, c.t);
        apply(bones.get("arm_right"), new float[][] {{0F, -84.9312F, -12.2766F, 43.643F}, {0.375F, 56.9402F, -23.5711F, 14.5895F}, {0.75F, -84.9312F, -12.2766F, 43.643F}}, null, c.t);
        apply(bones.get("hand_left"), new float[][] {{0F, 0.0932F, -53.8529F, 9.4567F}, {0.5417F, -55.4815F, -26.3245F, 2.5359F}, {0.75F, 0.0932F, -53.8529F, 9.4567F}}, null, c.t);
        apply(bones.get("hand_right"), new float[][] {{0F, -65.8967F, 21.8798F, -8.6536F}, {0.5417F, 22.4511F, 50.3399F, 18.6525F}, {0.75F, -65.8967F, 21.8798F, -8.6536F}}, null, c.t);
        apply(bones.get("leg_left"), new float[][] {{0F, -64.7574F, -5.7386F, -4.8372F}, {0.375F, 72.3583F, 7.151F, -2.2671F}, {0.5417F, 51.3004F, 0.7062F, -3.5521F}, {0.75F, -64.7574F, -5.7386F, -4.8372F}}, new float[][] {{0F, 0F, 0F, 0F}, {0.1667F, 0F, 0F, 1F}, {0.375F, 0F, 0F, 0F}, {0.5417F, 0F, 0F, -4F}, {0.625F, 0F, 0F, -3F}, {0.75F, 0F, 0F, 0F}}, c.t);
        apply(bones.get("leg_right"), new float[][] {{0F, 72.3583F, -7.151F, 2.2671F}, {0.1667F, 50.1341F, -0.8455F, 3.5235F}, {0.375F, -59.59F, 5.46F, 4.78F}, {0.5417F, -9.5533F, -0.8455F, 3.5236F}, {0.75F, 72.3583F, -7.151F, 2.2671F}}, new float[][] {{0F, 0F, 0F, 0F}, {0.1667F, 0F, 0F, -4F}, {0.375F, 0F, 0F, 0F}, {0.5417F, 0F, 0F, 1.5F}, {0.75F, 0F, 0F, 0F}}, c.t);
        apply(bones.get("foot_left"), new float[][] {{0F, -15F, 0F, 0F}, {0.1667F, -12.4285F, -0.8172F, -0.1754F}, {0.375F, 20F, 0F, 0F}, {0.75F, -15F, 0F, 0F}}, null, c.t);
        apply(bones.get("foot_right"), new float[][] {{0F, 17.5F, 0F, 0F}, {0.375F, -15F, 0F, 0F}, {0.5417F, 11.25F, 0F, 0F}, {0.75F, 17.5F, 0F, 0F}}, null, c.t);
    }

    public static void run(Map<String, ModelPart> bones, Context c) {
        c.wrap(0.3333F, true);
        apply(bones.get("root"), new float[][] {{0F, 0F, 0F, Mth.clamp ( c.turn * 0.05F , - 35F , 35F ) * 0.9F}}, new float[][] {{0F, 0F, -3F, 0F}}, c.t);
        apply(bones.get("pelvis"), new float[][] {{0F, -0.16F, 2.97F, 0F}, {0.0417F, 2.5F, 2.5F, 0F}, {0.0833F, 0F, 0F, 0F}, {0.125F, -2.5F, -2.5F, 0F}, {0.2083F, 2.5F, -2.5F, 0F}, {0.2917F, -2.5F, 2.5F, 0F}, {0.3333F, -0.16F, 2.97F, 0F}}, new float[][] {{0F, 0F, 0F, 0F}, {0.0833F, 0F, -1F, 0F}, {0.1667F, 0F, 0F, 0F}, {0.25F, 0F, -1F, 0F}, {0.3333F, 0F, 0F, 0F}}, c.t);
        apply(bones.get("skull"), new float[][] {{0F, 12.5F + c.headX / 2F, c.headY / 2F, Mth.clamp ( - c.turn * 0.05F , - 35F , 35F )}}, new float[][] {{0F, 0F, 0F, -3F}}, c.t);
        apply(bones.get("chest"), new float[][] {{0F, 42.5689F, 1.1668F, 0.7052F}}, new float[][] {{0F, 0F, 1F, -3F}}, c.t);
        apply(bones.get("arm_left"), new float[][] {{0F, 88.603F, 42.4926F + ( Mth.clamp ( c.turn * 0.1F , 0F , 35F ) ), 2.6809F}}, new float[][] {{0F, 0F, 1F, -1F}}, c.t);
        apply(bones.get("arm_right"), new float[][] {{0F, 90.6434F, - 42.7573F + ( Mth.clamp ( c.turn * 0.1F , - 35F , 0F ) ), -3.6384F}}, new float[][] {{0F, 0F, 1F, -1F}}, c.t);
        apply(bones.get("hand_left"), new float[][] {{0F, 4.2851F, -15.0885F, 13.3082F}}, null, c.t);
        apply(bones.get("hand_right"), new float[][] {{0F, 4.2466F, 15.1881F, -13.3245F}}, null, c.t);
        apply(bones.get("leg_left"), new float[][] {{0F, -22.5F, 0F, 0F}, {0.0833F, 25F, 0F, 0F}, {0.1667F, 107.5F, 0F, 0F}, {0.25F, 95F, 0F, 0F}, {0.3333F, -22.5F, 0F, 0F}}, new float[][] {{0F, 0F, 3F, 0F}, {0.1667F, 0F, 3F, 0F}, {0.25F, 1.44F, 1.88F, -3F}, {0.2917F, 0.81F, 6.37F, -4.69F}, {0.3333F, 0F, 3F, 0F}}, c.t);
        apply(bones.get("leg_right"), new float[][] {{0F, 107.5F, 0F, 0F}, {0.0833F, 95F, 0F, 0F}, {0.1667F, -22.5F, 0F, 0F}, {0.25F, 25F, 0F, 0F}, {0.3333F, 107.5F, 0F, 0F}}, new float[][] {{0F, 0F, 3F, 0F}, {0.0833F, -0.56F, 1.88F, -3F}, {0.125F, -0.32F, 6.62F, -4.56F}, {0.1667F, 0F, 3F, 0F}, {0.25F, 0F, 3F, -2F}, {0.3333F, 0F, 3F, 0F}}, c.t);
        apply(bones.get("foot_left"), new float[][] {{0F, -10F, 0F, 0F}, {0.1667F, 27.5F, 0F, 0F}, {0.2083F, 40.62F, 0F, 0F}, {0.3333F, -10F, 0F, 0F}}, null, c.t);
        apply(bones.get("foot_right"), new float[][] {{0F, 27.5F, 0F, 0F}, {0.0417F, 40.62F, 0F, 0F}, {0.1667F, -10F, 0F, 0F}, {0.3333F, 27.5F, 0F, 0F}}, null, c.t);
    }

    public static void boost(Map<String, ModelPart> bones, Context c) {
        c.wrap(0.22F, true);
        apply(bones.get("root"), new float[][] {{0F, 0F, 0F, Mth.clamp ( c.turn * 0.05F , - 35F , 35F ) * 0.9F}}, null, c.t);
        apply(bones.get("skull"), new float[][] {{0F, 15F + c.headX / 2F, c.headY / 2F, Mth.clamp ( - c.turn * 0.05F , - 35F , 35F )}, {0.125F, 15F + c.headX / 2F, c.headY / 2F, Mth.clamp ( - c.turn * 0.05F , - 35F , 35F )}, {0.2083F, 15F + c.headX / 2F, c.headY / 2F, Mth.clamp ( - c.turn * 0.05F , - 35F , 35F )}}, new float[][] {{0F, 0F, -5F, -2F}, {0.0417F, 0F, -5.25F, -2F}, {0.125F, 0F, -5F, -2F}, {0.1667F, 0F, -5.25F, -2F}, {0.2083F, 0F, -5F, -2F}}, c.t);
        apply(bones.get("chest"), new float[][] {{0F, 75.34F, 3.2114F, 12.0868F}, {0.0417F, 75.2185F, 0.0002F, 0.0095F}, {0.125F, 75.34F, -3.2114F, -12.0868F}, {0.1667F, 75.2185F, -0.0002F, -0.0095F}, {0.2083F, 75.34F, 3.2114F, 12.0868F}}, new float[][] {{0F, 0F, -5F, -2F}, {0.0417F, 0F, -5.25F, -2F}, {0.125F, 0F, -5F, -2F}, {0.1667F, 0F, -5.25F, -2F}, {0.2083F, 0F, -5F, -2F}}, c.t);
        apply(bones.get("arm_left"), new float[][] {{0F, 105.915F, 19.2911F + Mth.clamp ( c.turn * 0.1F , 0F , 35F ), 5.3815F}, {0.125F, 105.915F, 19.2911F + Mth.clamp ( c.turn * 0.1F , 0F , 35F ), 5.3815F}, {0.2083F, 105.915F, 19.2911F + Mth.clamp ( c.turn * 0.1F , 0F , 35F ), 5.3815F}}, new float[][] {{0F, 0F, -4.5F, -1F}, {0.0417F, 0F, -4.75F, -1F}, {0.125F, 0F, -4.5F, -1F}, {0.1667F, 0F, -4.75F, -1F}, {0.2083F, 0F, -4.5F, -1F}}, c.t);
        apply(bones.get("arm_right"), new float[][] {{0F, 106.174F, - 21.6938F + Mth.clamp ( c.turn * 0.1F , - 35F , 0F ), -6.1191F}, {0.125F, 106.174F, - 21.6938F + Mth.clamp ( c.turn * 0.1F , - 35F , 0F ), -6.1191F}, {0.2083F, 106.174F, - 21.6938F + Mth.clamp ( c.turn * 0.1F , - 35F , 0F ), -6.1191F}}, new float[][] {{0F, 0F, -4.5F, -1F}, {0.0417F, 0F, -4.75F, -1F}, {0.125F, 0F, -4.5F, -1F}, {0.1667F, 0F, -4.75F, -1F}, {0.2083F, 0F, -4.5F, -1F}}, c.t);
        apply(bones.get("hand_left"), new float[][] {{0F, -7.5F, 0F, 12.5F}, {0.125F, -7.5F, 0F, 12.5F}, {0.2083F, -7.5F, 0F, 12.5F}}, null, c.t);
        apply(bones.get("hand_right"), new float[][] {{0F, -7.5F, 0F, -12.5F}, {0.125F, -7.5F, 0F, -12.5F}, {0.2083F, -7.5F, 0F, -12.5F}}, null, c.t);
        apply(bones.get("leg_left"), new float[][] {{0F, -62.2978F, 6.6486F, 3.4787F}, {0.0417F, 46.9694F, 0.4141F, -10.5836F}, {0.0833F, 74.602F, 7.4409F, -7.278F}, {0.125F, 102.5F, 0F, 0F}, {0.1667F, 92.5F, 0F, 0F}, {0.2083F, -62.2978F, 6.6486F, 3.4787F}}, new float[][] {{0F, 0.25F, -2.5F, 1F}, {0.0417F, 1F, -2.75F, -1.5F}, {0.125F, 0.25F, -0.5F, 3F}, {0.1667F, 0.25F, -3.75F, -2.5F}, {0.2083F, 0.25F, -2.5F, 1F}}, c.t);
        apply(bones.get("leg_right"), new float[][] {{0F, 105F, 0F, 0F}, {0.0417F, 95.0047F, 2.4906F, 0.2179F}, {0.0833F, 31.7524F, 1.2453F, 0.109F}, {0.125F, -7.8236F, -1.0449F, -7.9249F}, {0.1667F, 45.7709F, 1.3355F, 8.9154F}, {0.2083F, 105F, 0F, 0F}}, new float[][] {{0F, 0F, -0.75F, 2.75F}, {0.0417F, 0F, -3F, -2.25F}, {0.0833F, 0F, 0.82F, -1.45F}, {0.125F, 0F, -0.4F, -0.55F}, {0.1667F, -0.75F, -2.65F, -2.05F}, {0.2083F, 0F, -0.75F, 2.75F}}, c.t);
        apply(bones.get("foot_left"), new float[][] {{0F, -12.5F, 0F, 0F}, {0.0417F, -47.0628F, 7.3555F, 6.7934F}, {0.0833F, 45.0852F, -8.0563F, -7.2156F}, {0.125F, 35.6484F, -10.2124F, -7.2468F}, {0.1667F, 2.5F, 0F, 0F}, {0.2083F, -12.5F, 0F, 0F}}, null, c.t);
        apply(bones.get("foot_right"), new float[][] {{0F, 33.1259F, 10.518F, 6.7929F}, {0.0417F, 5F, 0F, 0F}, {0.0833F, -1.83F, 0F, 0F}, {0.125F, 7.1886F, -0.9438F, 7.4407F}, {0.1667F, -43.7542F, -5.4329F, -5.1782F}, {0.2083F, 33.1259F, 10.518F, 6.7929F}}, null, c.t);
    }

    public static void riding(Map<String, ModelPart> bones, Context c) {
        c.wrap(0F, true);
        apply(bones.get("root"), null, new float[][] {{0F, 0F, -2F, 0F}}, c.t);
        apply(bones.get("pelvis"), new float[][] {{0F, - sin ( c.t * 100F ) * 2F, 0F, 0F}}, null, c.t);
        apply(bones.get("skull"), new float[][] {{0F, 2.5F + c.headX / 2F + sin ( c.t * 100F ) * 4F, c.headY / 2F, 0F}}, null, c.t);
        apply(bones.get("arm_left"), new float[][] {{0F, - 36F - sin ( c.t * 100F ) * 4F, 0F, - 20F - sin ( c.t * 120F + 20F ) * 2F}}, new float[][] {{0F, 0F, 0F, 0F}}, c.t);
        apply(bones.get("arm_right"), new float[][] {{0F, - 36F - sin ( c.t * 100F ) * 4F, 0F, 20F + sin ( c.t * 120F + 20F ) * 2F}}, null, c.t);
        apply(bones.get("hand_left"), new float[][] {{0F, sin ( c.t * 100F ) * 8F, 0F, 0F}}, null, c.t);
        apply(bones.get("hand_right"), new float[][] {{0F, sin ( c.t * 100F ) * 8F, 0F, 0F}}, null, c.t);
        apply(bones.get("leg_left"), new float[][] {{0F, -72.5F, -17.5F, 0F}}, null, c.t);
        apply(bones.get("leg_right"), new float[][] {{0F, -72.5F, 17.5F, 0F}}, new float[][] {{0F, 0F, 0F, 0F}}, c.t);
        apply(bones.get("foot_left"), new float[][] {{0F, 0F, 0F, 0F}}, null, c.t);
        apply(bones.get("foot_right"), new float[][] {{0F, 0F, 0F, 0F}}, null, c.t);
    }

    public static void laying(Map<String, ModelPart> bones, Context c) {
        c.wrap(0.625F, false);
        apply(bones.get("root"), null, new float[][] {{0F, 0F, 0F, 0F}, {0.125F, -1F, -1.5F, 0F}, {0.25F, -1F, -3F, 0F}, {0.375F, 0F, -5F, 0F}, {0.5F, 0F, -10F, 0F}, {0.625F, 0F, -10F, 0F}}, c.t);
        apply(bones.get("pelvis"), new float[][] {{0F, 0F, 0F, 0F}, {0.25F, 3.6165F, -19.6835F, -10.6276F}, {0.375F, 15.0214F, -13.3596F, -49.2692F}, {0.5F, 3.7477F, 0.3827F, -68.6972F}, {0.625F, 0F, 50F, -90F}}, new float[][] {{0F, 0F, 0F, 0F}, {0.25F, 0F, 0F, 0F}}, c.t);
        apply(bones.get("skull"), new float[][] {{0F, 0F, 0F, 0F}, {0.1667F, 32.7488F, 19.4877F, 6.0649F}, {0.375F, 42.3266F, 31.0083F, 16.7184F}, {0.625F, -52.5F, -20F, 87.5F}}, null, c.t);
        apply(bones.get("chest"), new float[][] {{0F, 0F, 0F, 0F}, {0.0833F, 0F, -10F, 0F}, {0.25F, 0F, 0F, 0F}}, null, c.t);
        apply(bones.get("arm_left"), new float[][] {{0F, -10F, 0F, -17.5F}, {0.25F, -4.6548F, -8.8605F, -79.6392F}, {0.375F, -52.5615F, -29.001F, -55.9484F}, {0.5F, -95.2554F, 26.871F, -45.5134F}, {0.625F, -122.5F, 0F, 0F}}, new float[][] {{0F, 0F, 0F, 1F}, {0.5F, 0F, 0F, -2F}, {0.625F, 0F, -4F, 0F}}, c.t);
        apply(bones.get("arm_right"), new float[][] {{0F, 0F, 0F, 12.5F}, {0.0833F, 0.6073F, 0.28F, 17.4566F}, {0.25F, 0.6387F, 0.1983F, 24.9563F}, {0.375F, 0.4274F, -0.5142F, 92.4531F}, {0.625F, -177.5F, 0F, 25F}}, new float[][] {{0F, 0F, 0F, 0F}, {0.0833F, 0F, -1F, 0F}, {0.25F, -2F, -3F, 0F}, {0.375F, 0F, 0F, 0F}, {0.5F, -1F, 1F, 0F}, {0.625F, 1F, 2F, 0F}}, c.t);
        apply(bones.get("hand_left"), new float[][] {{0F, 0F, 0F, 0F}, {0.25F, 0F, 0F, -17.5F}, {0.5F, -8.7503F, -15.997F, -4.5381F}, {0.625F, 0F, 17.5F, -27.5F}}, null, c.t);
        apply(bones.get("hand_right"), new float[][] {{0F, 0F, 0F, 0F}, {0.25F, 0F, 0F, -10F}, {0.375F, 0F, 0F, -10F}, {0.4583F, -57.5F, 3.3333F, -20F}, {0.625F, -45F, 10F, -40F}}, null, c.t);
        apply(bones.get("leg_left"), new float[][] {{0F, 0F, -30F, 0F}, {0.25F, -25.9219F, -38.4015F, -29.6716F}, {0.375F, -71.2293F, -44.0618F, -51.7804F}, {0.5F, -91.7486F, -29.6993F, -3.4563F}, {0.625F, -80F, -40F, 15F}}, new float[][] {{0F, 0.5F, 0F, 0F}, {0.25F, 1F, 2F, 0F}, {0.375F, 1F, 3F, 0F}, {0.5F, 0F, 3F, 0F}, {0.625F, -1F, 3F, 1F}}, c.t);
        apply(bones.get("leg_right"), new float[][] {{0F, 15F, 5F, 10F}, {0.25F, 40F, 0F, 0F}, {0.375F, 39.2427F, 25.7386F, -35.0669F}, {0.5F, 2.9655F, 6.0717F, -100.603F}, {0.625F, 0F, 0F, -90F}}, new float[][] {{0F, -0.5F, -0.1F, -1F}, {0.125F, -1F, 0.4F, -3.5F}, {0.25F, -1F, 2F, -5F}, {0.5F, 0F, -1F, 0F}, {0.625F, 0F, -2F, 0F}}, c.t);
        apply(bones.get("foot_left"), new float[][] {{0F, 0F, 0F, 0F}, {0.375F, 22.5F, 0F, 0F}, {0.625F, 17.5F, 0F, 0F}}, null, c.t);
        apply(bones.get("foot_right"), new float[][] {{0F, -12.5F, 0F, -10F}, {0.125F, -27.5F, 0F, 0F}, {0.25F, -30F, 0F, 0F}, {0.375F, -91.6065F, 48.5906F, -40.8934F}, {0.5F, -68.8547F, 10.396F, 8.0958F}, {0.625F, 25F, 0F, 0F}}, null, c.t);
    }

    public static void attack(Map<String, ModelPart> bones, Context c) {
        c.wrap(0.4167F, false);
        apply(bones.get("root"), null, new float[][] {{0F, 0F, 0F, 0F}, {0.125F, 0F, 0F, - 4F}, {0.2083F, 0F, 1F, - 2.2F}, {0.3333F, 0F, 0F, - 1F}}, c.t);
        apply(bones.get("pelvis"), new float[][] {{0F, 0F, 12.5F, 0F}}, null, c.t);
        apply(bones.get("skull"), new float[][] {{0F, 15F, 0F, 0F}, {0.1667F, 2.6844F, -29.9353F, -1.6037F}, {0.3333F, 15.7058F, -39.9063F, -2.4946F}}, new float[][] {{0F, 0F, 0F, 0F}, {0.1667F, 0F, 0F, -1F}}, c.t);
        apply(bones.get("chest"), new float[][] {{0F, 0F, 0F, 0F}, {0.1667F, 0F, -50F, 0F}, {0.25F, 0F, -60F, 0F}, {0.3333F, 0F, -65F, 0F}}, null, c.t);
        apply(bones.get("arm_left"), new float[][] {{0F, -31.7232F, 3.9571F, -17.1703F}, {0.1667F, 99.5694F, 23.9847F, -43.9945F}, {0.25F, 108.842F, 8.1932F, -44.24F}, {0.3333F, 101.342F, 8.1932F, -44.24F}}, new float[][] {{0F, 0F, 0F, 1F}, {0.1667F, 0F, 1F, 3F}, {0.25F, -2F, 1F, 3F}}, c.t);
        apply(bones.get("arm_right"), new float[][] {{0F, -12.5F, 22.5F, 0F}, {0.0833F, -83.6453F, 10.1185F, 24.8014F}, {0.1667F, -79.7907F, -2.2631F, 49.6027F}, {0.25F, -114.31F, -52.6403F, 65.9541F}, {0.3333F, -104.31F, -52.6403F, 65.9541F}}, new float[][] {{0F, 0F, 1F, 1F}, {0.1667F, 0F, 0F, -4F}, {0.25F, 2F, 0F, -4F}, {0.3333F, 3F, 0F, -4F}}, c.t);
        apply(bones.get("hand_left"), new float[][] {{0F, -17.5F, 0F, 0F}, {0.1667F, -20F, 0F, 0F}, {0.25F, -10F, 0F, 0F}, {0.3333F, -17.5F, 0F, 0F}}, null, c.t);
        apply(bones.get("hand_right"), new float[][] {{0.2083F, -10F, 0F, 0F}, {0.3333F, -22.5F, 0F, 0F}}, null, c.t);
        apply(bones.get("leg_left"), new float[][] {{0F, 35F, 0F, 0F}, {0.1667F, 44.3035F, -2.8057F, -17.389F}, {0.25F, 51.8035F, -2.8057F, -17.389F}, {0.3333F, 56.8035F, -2.8057F, -17.389F}}, new float[][] {{0F, 0F, 3F, -5F}, {0.1667F, 2F, 3F, -2F}, {0.25F, 2F, 3F, -2F}, {0.3333F, 2F, 2F, -2F}}, c.t);
        apply(bones.get("leg_right"), new float[][] {{0F, 10F, 42.5F, 0F}, {0.1667F, 37.1038F, 11.7928F, 8.6121F}, {0.25F, 42.1038F, 11.7928F, 8.6121F}, {0.3333F, 39.6038F, 11.7928F, 8.6121F}}, new float[][] {{0F, -1F, 0F, -1F}, {0.1667F, -1F, 1F, -3F}, {0.25F, -1F, 2F, -4F}, {0.3333F, -1F, 2F, -4F}}, c.t);
        apply(bones.get("foot_left"), new float[][] {{0.1667F, 0F, 0F, 0F}, {0.25F, 15F, 0F, 0F}, {0.3333F, 20F, 0F, 0F}}, null, c.t);
        apply(bones.get("foot_right"), new float[][] {{0F, -10.0845F, -7.3855F, 1.3096F}, {0.1667F, 20F, 0F, 0F}, {0.25F, 25F, 0F, 0F}, {0.3333F, 27.5F, 0F, 0F}}, null, c.t);
    }

    public static void attack2(Map<String, ModelPart> bones, Context c) {
        c.wrap(0.5417F, false);
        apply(bones.get("root"), null, new float[][] {{0F, 0F, 0F, - 1F}, {0.125F, 0F, 1F, 2.5F}, {0.25F, 0F, 2F, - 1F}, {0.375F, 0F, 0F, - 3F}}, c.t);
        apply(bones.get("full"), new float[][] {{0F, 0F, 0F, 0F}, {0.25F, 0F, - 360F, 0F}, {0.375F, 0F, - 402.5F, 0F}, {0.5417F, 0F, - 407.5F, 0F}}, null, c.t);
        apply(bones.get("pelvis"), new float[][] {{0F, 0F, 0F, 0F}, {0.25F, -13.2897F, 46.0381F, -18.1672F}, {0.375F, 0F, 0F, 0F}}, null, c.t);
        apply(bones.get("skull"), new float[][] {{0F, 15.7058F, -39.9063F, -2.4946F}, {0.25F, 17.5F, -27.5F, 0F}, {0.375F, 18.4372F, -8.3359F, 5.5549F}, {0.5417F, 23.6039F, -10.6283F, 4.5435F}}, null, c.t);
        apply(bones.get("chest"), new float[][] {{0F, 0F, -65F, 0F}, {0.25F, 0F, 0F, 0F}, {0.5417F, 0F, -10F, 0F}}, null, c.t);
        apply(bones.get("arm_left"), new float[][] {{0F, 101.342F, 8.1932F, -44.24F}, {0.25F, 18.5161F, -76.3028F, -137.92F}, {0.375F, 64.9253F, 30.9617F, -58.0284F}, {0.5417F, 69.9253F, 30.9617F, -58.0284F}}, new float[][] {{0F, -2F, 1F, 3F}, {0.25F, 0F, 0F, 0F}, {0.375F, 0F, 0F, 1F}}, c.t);
        apply(bones.get("arm_right"), new float[][] {{0F, -104.31F, -52.6403F, 65.9541F}, {0.25F, 34.2322F, 47.1352F, 79.0066F}, {0.375F, -99.8752F, -19.4547F, 90.6978F}, {0.5417F, -89.8752F, -19.4547F, 90.6978F}}, new float[][] {{0F, 3F, 0F, -4F}, {0.25F, 0F, 0F, 1F}, {0.375F, 0F, 0F, -1F}, {0.5417F, 0F, 0F, -1F}}, c.t);
        apply(bones.get("hand_left"), new float[][] {{0F, -17.5F, 0F, 0F}, {0.25F, -22.5F, 0F, -22.5F}, {0.375F, -36.476F, 7.301F, -6.5524F}, {0.5417F, -43.976F, 7.301F, -6.5524F}}, null, c.t);
        apply(bones.get("hand_right"), new float[][] {{0F, -22.5F, 0F, 0F}, {0.25F, -25F, 0F, 0F}, {0.375F, -52.5F, 0F, 0F}, {0.5417F, -70F, 0F, 0F}}, null, c.t);
        apply(bones.get("leg_left"), new float[][] {{0F, 56.8035F, -2.8057F, -17.389F}, {0.125F, -10.1461F, -18.8656F, -97.4911F}, {0.25F, -97.6144F, -9.9138F, -88.6816F}, {0.375F, 25.624F, -19.8121F, -43.5445F}, {0.5417F, 30.624F, -19.8121F, -43.5445F}}, new float[][] {{0F, 2F, 2F, -2F}, {0.25F, 0F, 1F, -2F}, {0.375F, 1F, 1F, 0F}, {0.5417F, 1F, 0F, 0F}}, c.t);
        apply(bones.get("leg_right"), new float[][] {{0F, 39.6038F, 11.7928F, 8.6121F}, {0.25F, -5.1619F, 83.0226F, -36.7225F}, {0.375F, 53.337F, 2.1014F, 15.6234F}, {0.5417F, 50.7457F, 3.8936F, 13.8779F}}, new float[][] {{0F, -1F, 2F, -4F}, {0.25F, -3F, 2F, 1F}, {0.375F, -1F, 2F, -5F}, {0.5417F, -1F, 2F, -4F}}, c.t);
        apply(bones.get("foot_left"), new float[][] {{0F, 20F, 0F, 0F}, {0.125F, -8.1361F, 39.7149F, -5.2194F}, {0.25F, -32.5F, 0F, 0F}, {0.375F, 17.5F, 0F, 0F}, {0.5417F, 10F, 0F, 0F}}, null, c.t);
        apply(bones.get("foot_right"), new float[][] {{0F, 27.5F, 0F, 0F}, {0.25F, 20.2427F, -5.7385F, -4.8373F}, {0.375F, -15.3113F, -12.3912F, -1.3283F}, {0.5417F, -10.3113F, -12.3912F, -1.3283F}}, null, c.t);
    }

    public static void attack3(Map<String, ModelPart> bones, Context c) {
        c.wrap(0.5F, false);
        apply(bones.get("root"), null, new float[][] {{0F, 0F, 0F, - 3F}, {0.125F, 0F, 0F, - 2F}, {0.2083F, 0F, 1F, - 3F}, {0.2917F, 0F, 3F, - 4F}, {0.375F, 0F, 2F, - 3F}, {0.5F, 0F, 0F, - 2F}}, c.t);
        apply(bones.get("full"), new float[][] {{0F, 0F, -407.5F, 0F}, {0.125F, 0F, -290F, 0F}, {0.2083F, 0F, -257.5F, 0F}}, null, c.t);
        apply(bones.get("skull"), new float[][] {{0F, 23.6039F, -10.6283F, 4.5435F}, {0.125F, 22.8004F, -44.1984F, -14.7259F}, {0.2083F, -14.5799F, -37.2227F, -11.084F}, {0.2917F, -17.1752F, -25.353F, -15.6878F}, {0.375F, -21.386F, -20.7094F, -17.7032F}, {0.5F, -18.1221F, -19.2253F, -12.6227F}}, new float[][] {{0.125F, 0F, 0F, 0F}, {0.2917F, 0F, 0F, 1F}, {0.375F, 0F, 0F, 1F}, {0.5F, 0F, 0F, 0F}}, c.t);
        apply(bones.get("chest"), new float[][] {{0F, 0F, -10F, 0F}, {0.125F, -2.613F, -9.656F, 15.2207F}, {0.2083F, -14.8369F, 5.4742F, 1.1281F}, {0.2917F, -15.148F, 12.7196F, -0.8355F}, {0.375F, -15.5056F, 17.542F, -2.2041F}, {0.5F, -8.0056F, 17.542F, -2.2041F}}, null, c.t);
        apply(bones.get("arm_left"), new float[][] {{0F, 69.9253F, 30.9617F, -58.0284F}, {0.125F, 179.807F, -26.0632F, -258.049F}, {0.2083F, 194.629F, -8.8073F, -330.02F}, {0.2917F, 200.128F, 40.4217F, -319.479F}, {0.375F, 191.498F, 43.1609F, -332.395F}, {0.5F, 234.866F, 21.1752F, -315.648F}}, new float[][] {{0F, 0F, 0F, 1F}, {0.125F, 0F, 0F, 0F}, {0.2083F, 0F, 2F, 0F}, {0.2917F, 0F, 2F, -1F}, {0.5F, 0F, 2F, -1F}}, c.t);
        apply(bones.get("arm_right"), new float[][] {{0F, -89.8752F, -19.4547F, 90.6978F}, {0.125F, 10.917F, -22.8758F, 61.3887F}, {0.2083F, 24.8886F, -18.5586F, 43.2414F}, {0.2917F, 24.8886F, -18.5586F, 43.2414F}, {0.375F, 17.3886F, -18.5586F, 43.2414F}, {0.5F, 7.3886F, -18.5586F, 43.2414F}}, new float[][] {{0.2083F, 0F, 0F, -1F}, {0.2917F, 0F, 0F, 0F}}, c.t);
        apply(bones.get("hand_left"), new float[][] {{0F, -43.976F, 7.301F, -6.5524F}, {0.125F, 3.5845F, 6.5328F, 33.7465F}, {0.375F, 2.6984F, 6.9444F, 26.2056F}, {0.5F, -11.7046F, 6.6828F, 31.2343F}}, null, c.t);
        apply(bones.get("hand_right"), new float[][] {{0F, -70F, 0F, 0F}, {0.125F, -87.5F, 0F, 0F}, {0.2083F, -97.5F, 0F, 0F}, {0.2917F, -87.5F, 0F, 0F}, {0.375F, -75F, 0F, 0F}, {0.5F, -60F, 0F, 0F}}, null, c.t);
        apply(bones.get("leg_left"), new float[][] {{0F, 30.624F, -19.8121F, -43.5445F}, {0.125F, 54.3742F, -32.2186F, -12.9754F}, {0.2083F, 70.8825F, -58.125F, -32.605F}, {0.2917F, 65.8825F, -58.125F, -32.605F}, {0.375F, 60.8825F, -58.125F, -32.605F}, {0.5F, 55.8825F, -58.125F, -32.605F}}, new float[][] {{0F, 1F, 0F, 0F}, {0.125F, 1F, 2F, -3F}, {0.2083F, 5F, 5F, -4F}, {0.375F, 4F, 5F, -4F}, {0.5F, 3F, 4F, -4F}}, c.t);
        apply(bones.get("leg_right"), new float[][] {{0F, 50.7457F, 3.8936F, 13.8779F}, {0.125F, 25.4053F, -5.0231F, 15.1446F}, {0.2083F, 18.7969F, 15.2752F, 24.9434F}, {0.2917F, 20.6315F, 16.0671F, 22.4806F}, {0.375F, 19.2006F, 17.7714F, 17.567F}, {0.5F, 17.6065F, 19.351F, 12.5624F}}, new float[][] {{0F, -1F, 2F, -4F}, {0.125F, -1F, 1F, -1F}}, c.t);
        apply(bones.get("foot_left"), new float[][] {{0F, 10F, 0F, 0F}, {0.125F, 17.5F, 0F, 0F}, {0.2917F, 12.5F, 0F, 0F}, {0.375F, 7.5F, 0F, 0F}, {0.5F, 2.5F, 0F, 0F}}, null, c.t);
        apply(bones.get("foot_right"), new float[][] {{0F, -10.3113F, -12.3912F, -1.3283F}, {0.125F, 11.9417F, 4.728F, 2.3242F}, {0.2083F, 14.4006F, -0.1643F, 1.2909F}, {0.2917F, 14.1075F, 2.925F, -10.8263F}, {0.375F, 16.5943F, -1.8669F, -12.2545F}, {0.5F, -0.9057F, -1.8669F, -12.2545F}}, null, c.t);
    }

    public static void attack4(Map<String, ModelPart> bones, Context c) {
        c.wrap(0.5F, false);
        apply(bones.get("root"), null, new float[][] {{0F, 0F, 0F, - 2F}, {0.1667F, 0F, -2F, - 2F}, {0.2917F, 0F, 0F, - 3F}, {0.4167F, 0F, -1.5F, - 2F}, {0.5F, 0F, -1.7F, - 1.5F}}, c.t);
        apply(bones.get("full"), new float[][] {{0F, 0F, -257.5F, 0F}, {0.0833F, 0F, -292.5F, 0F}, {0.1667F, 0F, -320F, 0F}, {0.2917F, 0F, -400F, 0F}, {0.4167F, 0F, -420F, 0F}}, null, c.t);
        apply(bones.get("skull"), new float[][] {{0F, -18.1221F, -19.2253F, -12.6227F}, {0.0833F, 6.9054F, -33.3893F, -7.0898F}, {0.1667F, 7.624F, -40.8294F, -8.2782F}, {0.2917F, 7.2657F, -10.1654F, -11.9834F}, {0.4167F, 0.8261F, -8.5375F, -4.1449F}, {0.5F, -2.2595F, -13.4514F, -1.6494F}}, new float[][] {{0F, 0F, 0F, 0F}}, c.t);
        apply(bones.get("chest"), new float[][] {{0F, -8.0056F, 17.542F, -2.2041F}, {0.0833F, -0.131F, 0.202F, 0.1961F}, {0.1667F, -0.1341F, -12.298F, 0.225F}, {0.4167F, -0.2139F, -52.298F, 0.3659F}, {0.5F, -0.2421F, -57.298F, 0.4004F}}, null, c.t);
        apply(bones.get("arm_left"), new float[][] {{0F, 234.866F, 21.1752F, -315.648F}, {0.2083F, 387.546F, -39.6706F, -456.781F}, {0.4167F, 442.081F, -34.7321F, -426.868F}, {0.5F, 447.081F, -34.7321F, -426.868F}}, new float[][] {{0F, 0F, 2F, -1F}, {0.2083F, 0F, 1F, 2F}, {0.4167F, -2F, 0F, 2F}}, c.t);
        apply(bones.get("arm_right"), new float[][] {{0F, 7.3886F, -18.5586F, 43.2414F}, {0.0833F, -16.9698F, -14.7059F, 58.3785F}, {0.1667F, -1.9698F, -14.7059F, 58.3785F}, {0.2917F, -66.9698F, -14.7059F, 58.3785F}, {0.4167F, -79.7796F, 4.9737F, 61.9757F}, {0.5F, -83.0073F, 6.2594F, 54.5509F}}, new float[][] {{0.1667F, 0F, 0F, 0F}, {0.2917F, 0F, 0F, -1.5F}, {0.4167F, 1F, 0F, -3F}, {0.5F, 1F, 0F, -3F}}, c.t);
        apply(bones.get("hand_left"), new float[][] {{0F, -11.7046F, 6.6828F, 31.2343F}, {0.0833F, -13.1468F, 2.8889F, 14.087F}, {0.1667F, -0.9428F, -0.5793F, -0.5117F}, {0.4167F, -48.4428F, -0.5793F, -0.5117F}, {0.5F, -38.4428F, -0.5793F, -0.5117F}}, null, c.t);
        apply(bones.get("hand_right"), new float[][] {{0F, -60F, 0F, 0F}, {0.0833F, -35F, 0F, 0F}, {0.1667F, -12.5F, 0F, 0F}, {0.2917F, -30F, 0F, 0F}, {0.4167F, -17.5F, 0F, 0F}, {0.5F, -22.5F, 0F, 0F}}, null, c.t);
        apply(bones.get("leg_left"), new float[][] {{0F, 55.8825F, -58.125F, -32.605F}, {0.0833F, 13.3825F, -58.125F, -32.605F}, {0.1667F, 48.3825F, -58.125F, -32.605F}, {0.2917F, 86.8402F, -66.627F, -72.7349F}, {0.4167F, 94.5852F, -76.6012F, -70.3676F}, {0.5F, 99.5852F, -76.6012F, -70.3676F}}, new float[][] {{0F, 3F, 4F, -4F}, {0.0833F, 1F, 0F, -1F}, {0.1667F, 2F, 2F, -1F}, {0.2917F, 2F, 0F, 1F}, {0.4167F, 3F, 1F, 1F}, {0.5F, 3F, 1F, 1F}}, c.t);
        apply(bones.get("leg_right"), new float[][] {{0F, 17.6065F, 19.351F, 12.5624F}, {0.0833F, 36.6382F, 7.902F, 29.4729F}, {0.1667F, 39.7818F, -2.6725F, 43.4512F}, {0.2917F, -165.218F, -2.6725F, 43.4512F}, {0.5F, -170.485F, -3.511F, 48.3876F}}, new float[][] {{0F, -1F, 1F, -1F}, {0.0833F, -1F, 2F, -4F}, {0.1667F, 4F, 2F, -8F}, {0.2917F, 1F, 2F, -2F}, {0.5F, 1F, 1F, -2F}}, c.t);
        apply(bones.get("foot_left"), new float[][] {{0F, 2.5F, 0F, 0F}, {0.0833F, -35F, 0F, 0F}, {0.1667F, -12.0869F, 3.2114F, 14.6598F}, {0.2917F, 1.252F, -15.6356F, 12.8572F}, {0.4167F, -11.248F, -15.6356F, 12.8572F}, {0.5F, -16.248F, -15.6356F, 12.8572F}}, null, c.t);
        apply(bones.get("foot_right"), new float[][] {{0F, -0.9057F, -1.8669F, -12.2545F}, {0.0833F, 21.5943F, -1.8669F, -12.2545F}, {0.1667F, 41.5943F, -1.8669F, -12.2545F}, {0.5F, 43.8285F, 16.6406F, 4.7722F}}, null, c.t);
    }

    public static void jumpdash(Map<String, ModelPart> bones, Context c) {
        c.wrap(0.7083F, false);
        apply(bones.get("full"), new float[][] {{0F, 0F, 0F, 0F}, {0.0833F, 5F, 0F, 0F}, {0.2083F, 20F, 0F, 0F}, {0.3333F, 17.5F, 0F, 0F}, {0.4167F, 17.5F, 0F, 0F}, {0.5417F, 0F, 0F, 0F}}, new float[][] {{0.0833F, 0F, 0F, 0F}, {0.2083F, 0F, 0F, -6F}, {0.3333F, 0F, 0F, -7F}, {0.4167F, 0F, 0F, -8F}, {0.5833F, 0F, 0F, 0F}}, c.t);
        apply(bones.get("pelvis"), new float[][] {{0F, 0F, 0F, 0F}, {0.0833F, 10F, 0F, 0F}, {0.2083F, 30F, 0F, 0F}, {0.4167F, 30F, 0F, 0F}, {0.5417F, 0F, 0F, 0F}}, null, c.t);
        apply(bones.get("skull"), new float[][] {{0F, 25F, 0F, 0F}, {0.0833F, 25F, 0F, 0F}, {0.2083F, -40F, 0F, 0F}, {0.3333F, -45F, 0F, 0F}, {0.4167F, -37.5F, 0F, 0F}, {0.5417F, 25F + sin ( c.t * 100F + 20F ) * 5F, 0F, 0F}}, null, c.t);
        apply(bones.get("chest"), new float[][] {{0F, -10F, 0F, 0F}, {0.0833F, 0F, 0F, 0F}, {0.3333F, -2.5F, 0F, 0F}, {0.4167F, -7.5F, 0F, 0F}, {0.5417F, - 10F - sin ( c.t * 100F + 20F ) * 3F, 0F, 0F}}, null, c.t);
        apply(bones.get("arm_left"), new float[][] {{0F, 0F, 0F, -130F}, {0.0833F, 0F, 0F, -92.5F}, {0.2083F, -2.629F, -47.7266F, -75.3576F}, {0.3333F, 4.871F, -47.7266F, -75.3576F}, {0.4167F, 15.1447F, -46.6419F, -82.5423F}, {0.5417F, 0F, 0F, - 130F - sin ( c.t * 100F - 2F ) * - 6F}}, new float[][] {{0F, 0F, 0F, 0F}, {0.2083F, 0F, 0F, 0F}, {0.5417F, 0F, 0F, 0F}}, c.t);
        apply(bones.get("arm_right"), new float[][] {{0F, 0F, 0F, 135F}, {0.0833F, 0F, 0F, 95F}, {0.2083F, 14.1366F, 44.7358F, 85.5256F}, {0.3333F, 19.1366F, 44.7358F, 85.5256F}, {0.4167F, 28.4139F, 42.5197F, 91.7205F}, {0.5417F, 0F, - 0F - sin ( c.t * 120F - 2F ) * - 6F, 135F - sin ( c.t * 120F - 2F ) * 6F}}, null, c.t);
        apply(bones.get("hand_left"), new float[][] {{0F, 0F, 0F, -25F}, {0.0833F, 0F, 0F, 5F}, {0.2083F, -22.5F, 0F, 5F}, {0.3333F, -35F, 0F, 5F}, {0.4167F, -40F, 0F, 5F}, {0.5417F, 0F, 0F, - 25F + sin ( c.t * 100F * 2F ) * 5F}}, null, c.t);
        apply(bones.get("hand_right"), new float[][] {{0F, 0F, 0F, 20F}, {0.0833F, 0F, 0F, -7.5F}, {0.2083F, -47.5F, 0F, -7.5F}, {0.3333F, -55F, 0F, -7.5F}, {0.4167F, -60F, 0F, -7.5F}, {0.5417F, 0F, 0F, 20F + sin ( c.t * 100F * 2F ) * 5F}}, null, c.t);
        apply(bones.get("leg_left"), new float[][] {{0F, 7.5F, -10F, -7.5F}, {0.0833F, 25F, -10F, -7.5F}, {0.2083F, 40.7425F, -2.4469F, -14.0646F}, {0.3333F, 45.7425F, -2.4469F, -14.0646F}, {0.4167F, 43.2425F, -2.4469F, -14.0646F}, {0.5417F, 7.5F + sin ( c.t * 100F + 20F ) * 6F, -10F, -7.5F}}, new float[][] {{0F, 0.5F, 0F, -1F}, {0.2083F, 0.5F, 0F, 0F}, {0.3333F, 0.5F, 0F, -1F}, {0.5417F, 0.5F, 0F, -1F}}, c.t);
        apply(bones.get("leg_right"), new float[][] {{0F, 25F, 12.5F, 12.5F}, {0.0833F, 30F, 12.5F, 12.5F}, {0.2083F, 70.5128F, -3.7158F, 19.122F}, {0.3333F, 73.0128F, -3.7158F, 19.122F}, {0.4167F, 75.5128F, -3.7158F, 19.122F}, {0.5417F, 25F - sin ( c.t * 80F + 20F ) * 6F, 12.5F, 12.5F}}, new float[][] {{0F, -1F, 2F, -4F}, {0.0833F, -1F, 3F, -4F}, {0.2083F, -1F, 0F, 1F}, {0.3333F, -1F, 0F, -1F}, {0.4167F, -1F, 0F, -2F}, {0.5417F, -1F, 2F, -4F}}, c.t);
        apply(bones.get("foot_left"), new float[][] {{0F, 17.5F, 0F, 0F}, {0.0833F, 25F, 0F, 0F}, {0.2083F, 35F, 0F, 0F}, {0.3333F, 40F, 0F, 0F}, {0.5417F, 17.5F + sin ( c.t * 100F * 2F ) * 5F, 0F, 0F}}, null, c.t);
        apply(bones.get("foot_right"), new float[][] {{0F, 22.5F, 0F, 0F}, {0.0833F, 7.5F, 0F, 0F}, {0.2083F, 17.5F, 0F, 0F}, {0.3333F, 22.5F, 0F, 0F}, {0.4167F, 27.5F, 0F, 0F}, {0.5417F, 22.5F + sin ( c.t * 100F * 2F ) * 5F, 0F, 0F}}, null, c.t);
    }

    public static void somersault(Map<String, ModelPart> bones, Context c) {
        c.wrap(0.8333F, false);
        apply(bones.get("full"), new float[][] {{0F, 0F, 0F, 0F}, {0.2083F, 0F, 0F, -162.5F}, {0.4167F, 0F, 90F, -360F}, {0.5417F, -65.7415F, 21.6999F, -385.183F}, {0.6667F, -192.5F, 0F, -360F}, {0.8333F, -360F, 0F, -360F}}, new float[][] {{0F, 0F, -1F, 0F}, {0.0833F, 0.2F, -3.4F, 0F}, {0.2083F, 1F, -7F, 0F}, {0.2917F, 5.4F, -4.6F, 0F}, {0.4167F, 2F, -3F, 0F}, {0.6667F, 0F, -6F, -2F}, {0.8333F, 0F, 0F, 0F}}, c.t);
        apply(bones.get("pelvis"), new float[][] {{0F, 0F, 0F, 0F}, {0.4167F, 0F, 0F, 0F}, {0.625F, -5F, 0F, 0F}, {0.8333F, 0F, 0F, 0F}}, null, c.t);
        apply(bones.get("skull"), new float[][] {{0F, 65F, 0F, 0F}, {0.2083F, 23.6915F, 30.3264F, 39.2735F}, {0.4167F, 17.6801F, -12.3914F, -1.6575F}, {0.625F, -25F, 0F, 0F}, {0.8333F, 25F, 0F, 0F}}, new float[][] {{0F, 0F, -2F, -2F}, {0.2083F, 0F, 0F, 0F}, {0.625F, 0F, 0F, 0F}, {0.8333F, 0F, 0F, 0F}}, c.t);
        apply(bones.get("chest"), new float[][] {{0F, 0F, 0F, 0F}, {0.2083F, 0F, 5F, 0F}, {0.4167F, 0F, 0F, 0F}, {0.625F, -4F, 0F, 0F}, {0.8333F, -10F, 0F, 0F}}, new float[][] {{0.625F, 0F, 0F, 0F}, {0.8333F, 0F, 0F, 0F}}, c.t);
        apply(bones.get("arm_left"), new float[][] {{0F, -45F, 0F, 0F}, {0.2083F, -60.6722F, -38.6208F, -19.324F}, {0.4167F, -42.9793F, -27.5579F, -33.796F}, {0.625F, -25.79F, -16.53F, -72.28F}, {0.8333F, 0F, 0F, -130F}}, new float[][] {{0.625F, 0F, 0F, 0F}, {0.8333F, 0F, 0F, 0F}}, c.t);
        apply(bones.get("arm_right"), new float[][] {{0F, -45F, 0F, 0F}, {0.2083F, -60.6722F, 38.6208F, 19.3239F}, {0.4167F, -50.395F, 23.1633F, 34.8771F}, {0.625F, -30.24F, 13.9F, 74.93F}, {0.8333F, 0F, 0F, 135F}}, new float[][] {{0.625F, 0F, 0F, 0F}, {0.8333F, 0F, 0F, 0F}}, c.t);
        apply(bones.get("hand_left"), new float[][] {{0F, -52.5F, 0F, 0F}, {0.2083F, -37.5F, 0F, 0F}, {0.4167F, -36.4129F, 43.018F, -7.5219F}, {0.625F, -25F, 0F, 0F}, {0.8333F, 0F, 0F, -25F}}, null, c.t);
        apply(bones.get("hand_right"), new float[][] {{0F, -52.5F, 0F, 0F}, {0.2083F, -30F, 0F, 0F}, {0.4167F, -27.2266F, -22.521F, 11.1483F}, {0.625F, -25F, 0F, 0F}, {0.8333F, 0F, 0F, 20F}}, null, c.t);
        apply(bones.get("leg_left"), new float[][] {{0F, 55F, 0F, 0F}, {0.2083F, 45F, 0F, -17.5F}, {0.4167F, -67.2065F, -17.4621F, 2.116F}, {0.625F, 19.37F, 5.0785F, -14.1328F}, {0.8333F, 7.5F, -10F, -7.5F}}, new float[][] {{0F, 0F, 3F, -8F}, {0.2083F, 0F, 0F, -3F}, {0.4167F, 1F, 1F, -2F}, {0.625F, 0.5F, 0F, 0F}, {0.8333F, 0.5F, 0F, -1F}}, c.t);
        apply(bones.get("leg_right"), new float[][] {{0F, 55F, 0F, 0F}, {0.2083F, 22.5F, 0F, 17.5F}, {0.4167F, -68.7495F, 19.3381F, -7.0007F}, {0.625F, 21.5562F, -6.6079F, 16.2407F}, {0.8333F, 25F, 12.5F, 12.5F}}, new float[][] {{0F, 0F, 3F, -8F}, {0.2083F, 0F, 0F, -3F}, {0.4167F, 0F, 1F, 0F}, {0.625F, -0.5F, 0F, 0F}, {0.8333F, -1F, 2F, -4F}}, c.t);
        apply(bones.get("foot_left"), new float[][] {{0F, -55F, 0F, 0F}, {0.2083F, 20F, 0F, 0F}, {0.4167F, 12.5F, 0F, 0F}, {0.625F, 45F, 0F, 0F}, {0.8333F, 17.5F, 0F, 0F}}, null, c.t);
        apply(bones.get("foot_right"), new float[][] {{0F, -55F, 0F, 0F}, {0.2083F, 22.5F, 0F, 0F}, {0.4167F, 12.5F, 0F, 0F}, {0.625F, 55F, 0F, 0F}, {0.8333F, 22.5F, 0F, 0F}}, null, c.t);
    }

    private static void apply(ModelPart part, float[][] rotation, float[][] position, float t) {
        if (part == null) return;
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
