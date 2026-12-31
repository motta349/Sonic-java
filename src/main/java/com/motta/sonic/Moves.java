package com.motta.sonic;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.MovementInputUpdateEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Movimentos do proprio jogador (o movimento e calculado no cliente). */
@Mod.EventBusSubscriber(modid = SonicMod.ID, value = Dist.CLIENT)
public final class Moves {
    private static final int MAX_CHARGE = 40;
    private static final double HOMING_SPEED = 1.5, BOUNCE_UP = 0.55, BOUNCE_BACK = 0.3;
    private static final double STOMP_SPEED = 2.0, STOMP_BOUNCE = 1.0;
    private static final double CLIMB_SPEED = 0.45, KICK_SPEED = 0.38;
    private static final int MAX_CLIMB = 200, KICK_TICKS = 8;
    private static final double AIR_DASH_SPEED = 0.9;
    private static final int AIR_DASH_PUSH = 5, AIR_DASH_ANIM = 14;
    private static boolean usedAirDash;
    private static final double JUMP_SPEED = 0.5; // toque: ~2 blocos; segurando: ~4
    private static final int JUMP_HOLD = 5, SOMERSAULT_TIME = 17;
    private static int jumpHold, waterHold;
    private static boolean releaseSpin;
    private static boolean wallChain; // pulou de uma parede e ainda nao caiu no chao
    private static final int TRICKS = 4, TRICK_TICKS = 18;
    private static final int BALL_AIR_LIMIT = 100; // 5 segundos no ar e sai da bola
    private static double momentum; // velocidade levada para o pulo
    private static boolean carry;   // pulo saido do spin dash: mantem mesmo sem apertar W
    private static float lean;
    private static final double BOOST_SPEED = 1.8;

    private static int pose = Poses.NONE;
    private static int ticks, charge, dashTime, airTicks, recentRun, kickTicks, blocked, targetSeen = -1;
    private static boolean jumpWas, sneakWas;
    private static Direction wall = Direction.NORTH;
    private static Entity homingTarget;

    public static boolean isDashing() {
        return pose == Poses.DASH;
    }

    /** Carregando o spin dash nao da para andar. */
    @SubscribeEvent
    public static void onInput(MovementInputUpdateEvent event) {
        if (pose == Poses.CHARGE) {
            event.getInput().forwardImpulse = 0F;
            event.getInput().leftImpulse = 0F;
        }
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        pose = Poses.NONE;
        kickTicks = 0;
        homingTarget = null;
        Poses.clear();
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.isPaused()) return;

        boolean jump = player.input.jumping;
        boolean sneak = player.input.shiftKeyDown;
        boolean jumpPressed = jump && !jumpWas;
        boolean sneakPressed = sneak && !sneakWas;
        jumpWas = jump;
        sneakWas = sneak;

        boolean wasGrounded = airTicks == 0;
        airTicks = player.onGround() ? 0 : airTicks + 1;
        if (player.onGround()) {
            usedAirDash = false;
            wallChain = false;
        }
        if (Poses.noLava > 0) Poses.noLava--;
        if (!Keys.SPINDASH.isDown()) releaseSpin = false;
        if (player.isSprinting() || pose == Poses.DASH) recentRun = 20;
        else if (recentRun > 0) recentRun--;

        // aviso sonoro quando a mira pega um alvo novo
        if (Poses.target != targetSeen) {
            targetSeen = Poses.target;
            if (targetSeen >= 0) {
                mc.getSoundManager().play(SimpleSoundInstance.forUI(ModSounds.LOCK_ON.get(), 1.0F, 0.6F));
            }
        }

        if (player.isSpectator() || player.isPassenger() || player.isFallFlying() || !player.isAlive()) {
            set(player, Poses.NONE);
            kickTicks = 0;
            return;
        }

        ticks++;
        toggles(player);
        if (Poses.hurtNow) {
            Poses.hurtNow = false;
            if (pose == Poses.CHARGE || pose == Poses.DASH) {
                releaseSpin = true; // precisa soltar o V para carregar de novo
                set(player, Poses.NONE);
            } else if (pose == Poses.TRICK) {
                set(player, Poses.NONE);
            }
        }
        if (Keys.BOOST.isDown() && Poses.energy > 0.01F
                && (pose == Poses.NONE || pose == Poses.AIRDASH || pose == Poses.SOMERSAULT
                || pose == Poses.TRICK)) {
            set(player, Poses.BOOST);
        }
        water(player, jump, jumpPressed);
        highJump(player, jump, wasGrounded);
        switch (pose) {
            case Poses.CHARGE -> charge(player, jump);
            case Poses.DASH -> dash(player, jumpPressed, sneakPressed);
            case Poses.HOMING -> homing(player);
            case Poses.STOMP -> stomp(player);
            case Poses.CLIMB -> climb(player, jumpPressed, sneakPressed);
            case Poses.AIRDASH -> airDash(player, sneakPressed);
            case Poses.BOOST -> boost(player, jumpPressed, sneakPressed);
            case Poses.SOMERSAULT -> somersault(player, jumpPressed, sneakPressed);
            case Poses.TRICK -> trick(player, jumpPressed, sneakPressed);
            default -> idle(player, jumpPressed, sneakPressed);
        }
        keepMomentum(player);
    }

    private static void idle(LocalPlayer player, boolean jumpPressed, boolean sneakPressed) {
        if (kickTicks > 0) {
            kickTicks--;
            Vec3 v = player.getDeltaMovement();
            player.setDeltaMovement(-wall.getStepX() * KICK_SPEED, v.y, -wall.getStepZ() * KICK_SPEED);
            if (player.onGround() || player.isInWater()) kickTicks = 0;
            // bateu na parede de frente: agarra nela
            if (player.horizontalCollision && kickTicks < KICK_TICKS - 1) chain(player);
            return;
        }
        if (wallChain && player.horizontalCollision && airTicks >= 2 && chain(player)) return;
        if (jumpPressed && airTicks <= 1) {
            player.playSound(ModSounds.JUMP.get(), 0.4F, 1.0F);
        }
        boolean air = airTicks >= 2 && !player.getAbilities().flying;

        if (Keys.SPINDASH.isDown() && player.onGround() && !releaseSpin) {
            charge = 0;
            set(player, Poses.CHARGE);
        } else if (jumpPressed && air && target(player) != null) {
            homingTarget = target(player);
            blocked = 0;
            set(player, Poses.HOMING);
        } else if (jumpPressed && air && !usedAirDash && !(player.isInWater() && player.horizontalCollision)) {
            usedAirDash = true;
            set(player, Poses.AIRDASH);
        } else if (sneakPressed && air) {
            set(player, Poses.STOMP);
        } else if (air && Poses.wallRun && Abilities.isFast() && player.input.forwardImpulse > 0
                && player.horizontalCollision) {
            startClimb(player);
        }
    }

    private static void airDash(LocalPlayer player, boolean sneakPressed) {
        if (sneakPressed) {
            set(player, Poses.STOMP);
        } else if (player.onGround() || ticks > AIR_DASH_ANIM) {
            set(player, Poses.NONE);
        } else if (target(player) != null && player.input.jumping && ticks > AIR_DASH_PUSH) {
            homingTarget = target(player);
            blocked = 0;
            set(player, Poses.HOMING);
        } else if (ticks <= AIR_DASH_PUSH) {
            Vec3 look = Vec3.directionFromRotation(0, player.getYRot());
            player.setDeltaMovement(look.x * AIR_DASH_SPEED, 0.05, look.z * AIR_DASH_SPEED);
            send(player);
        }
    }

    private static void toggles(LocalPlayer player) {
        while (Keys.WATER.consumeClick()) {
            Poses.waterRun = !Poses.waterRun;
            say(player, "Correr na agua: " + (Poses.waterRun ? "ligado" : "desligado"));
        }
        while (Keys.WALL.consumeClick()) {
            Poses.wallRun = !Poses.wallRun;
            say(player, "Correr na parede: " + (Poses.wallRun ? "ligado" : "desligado"));
        }
    }

    private static void say(LocalPlayer player, String text) {
        player.displayClientMessage(net.minecraft.network.chat.Component.literal(text), true);
    }

    private static void boost(LocalPlayer player, boolean jumpPressed, boolean sneakPressed) {
        Poses.energy = Math.max(0F, Poses.energy - 1F / 140F); // 7 segundos com a barra cheia
        recentRun = 20;
        boolean air = airTicks >= 2;
        if (!Keys.BOOST.isDown() || Poses.energy <= 0F) {
            set(player, Poses.NONE);
        } else if (jumpPressed && air && target(player) != null) {
            homingTarget = target(player);
            blocked = 0;
            set(player, Poses.HOMING);
        } else if (sneakPressed && air) {
            set(player, Poses.STOMP);
        } else if (air && Poses.wallRun && player.horizontalCollision) {
            startClimb(player);
        } else {
            Vec3 look = Vec3.directionFromRotation(0, player.getYRot());
            // no ar o boost segura a altura por meio segundo
            double y = air && ticks <= 10 ? 0.02 : player.getDeltaMovement().y;
            player.setDeltaMovement(look.x * BOOST_SPEED, y, look.z * BOOST_SPEED);
            send(player);
        }
    }

    private static Entity target(LocalPlayer player) {
        Entity e = Poses.target < 0 ? null : player.level().getEntity(Poses.target);
        return e instanceof LivingEntity living && living.isAlive() && player.distanceTo(e) < 14 ? e : null;
    }

    private static void charge(LocalPlayer player, boolean jump) {
        if (!player.onGround() || jump) {
            if (jump) releaseSpin = true; // pulou: para de carregar
            set(player, Poses.NONE);
        } else if (Keys.SPINDASH.isDown()) {
            charge = Math.min(MAX_CHARGE, charge + 1);
            player.setDeltaMovement(0, player.getDeltaMovement().y, 0);
            if (charge % 12 == 0) {
                player.playSound(ModSounds.SPINDASH.get(), 0.5F, 1.0F + charge / (float) MAX_CHARGE);
            }
            send(player); // acompanha a direcao do olhar
        } else {
            float power = charge / (float) MAX_CHARGE;
            dashTime = 15 + Math.round(125 * power * power); // de menos de 1 s ate 7 s
            set(player, Poses.DASH);
        }
    }

    private static void dash(LocalPlayer player, boolean jumpPressed, boolean sneakPressed) {
        float power = charge / (float) MAX_CHARGE;
        double speed = (0.6 + power) * (1.0 - 0.3 * Math.min(1.0, ticks / (double) dashTime));
        Vec3 look = Vec3.directionFromRotation(0, player.getYRot());
        if (jumpPressed && roomToStand(player)) { // sai do spin com a cambalhota do addon
            player.setDeltaMovement(look.x * speed, JUMP_SPEED, look.z * speed);
            jumpHold = JUMP_HOLD;
            airTicks = 2;
            momentum = speed;
            carry = true;
            Abilities.spinOut(player, power);
            set(player, Poses.SOMERSAULT);
            return;
        }
        if (sneakPressed) {
            set(player, Poses.NONE);
            return;
        }
        if (ticks >= dashTime || airTicks >= BALL_AIR_LIMIT) { // num buraco, passa a rastejar
            Abilities.spinOut(player, power);
            set(player, Poses.NONE);
            return;
        }
        player.setDeltaMovement(look.x * speed, player.getDeltaMovement().y, look.z * speed);
        send(player);
    }

    /** No ar o Sonic nao perde a velocidade com que saiu do chao. */
    private static void keepMomentum(LocalPlayer player) {
        if (pose == Poses.HOMING || pose == Poses.STOMP || pose == Poses.CLIMB || kickTicks > 0
                || player.horizontalCollision || player.isInWater() || player.getAbilities().flying) {
            momentum = 0;
            carry = false;
            return;
        }
        double speed = Math.hypot(player.getX() - player.xo, player.getZ() - player.zo);
        if (player.onGround() && !(carry && ticks == 0)) {
            momentum = speed;
            carry = false;
            return;
        }
        if (pose != Poses.NONE && pose != Poses.SOMERSAULT) return;
        float forward = player.input.forwardImpulse;
        if (forward < 0 || forward == 0 && !carry) { // soltou: freia normalmente
            momentum = Math.min(momentum, speed);
            carry = false;
            return;
        }
        if (momentum < 0.35) return;
        Vec3 look = Vec3.directionFromRotation(0, player.getYRot());
        double side = player.input.leftImpulse;
        Vec3 dir = forward == 0 ? look
                : new Vec3(look.x * forward + look.z * side, 0, look.z * forward - look.x * side).normalize();
        player.setDeltaMovement(dir.x * momentum, player.getDeltaMovement().y, dir.z * momentum);
    }

    private static boolean roomToStand(LocalPlayer player) {
        return player.level().noCollision(player, player.getBoundingBox().setMaxY(player.getY() + 1.4));
    }

    private static void somersault(LocalPlayer player, boolean jumpPressed, boolean sneakPressed) {
        if (sneakPressed && airTicks >= 2) {
            set(player, Poses.STOMP);
        } else if (ticks > SOMERSAULT_TIME || ticks > 3 && (player.onGround() || jumpPressed)) {
            set(player, Poses.NONE);
            if (jumpPressed) idle(player, true, false); // homing ou dash no ar
        }
    }

    /** Manobra depois do homing attack. */
    private static void trick(LocalPlayer player, boolean jumpPressed, boolean sneakPressed) {
        if (sneakPressed && airTicks >= 2) {
            set(player, Poses.STOMP);
        } else if (ticks > TRICK_TICKS || ticks > 3 && (player.onGround() || jumpPressed)) {
            set(player, Poses.NONE);
            if (jumpPressed) idle(player, true, false); // outro homing ou dash no ar
        }
    }

    private static void highJump(LocalPlayer player, boolean jump, boolean wasGrounded) {
        double vy = player.getDeltaMovement().y;
        // acabou de sair do chao com o pulo normal
        if (jump && wasGrounded && !player.onGround() && vy > 0.2 && vy < 0.45) {
            jumpHold = JUMP_HOLD;
        }
        if (jumpHold <= 0) return;
        if (!jump || player.onGround() || pose != Poses.NONE && pose != Poses.SOMERSAULT && pose != Poses.BOOST) {
            jumpHold = 0;
            return;
        }
        jumpHold--;
        Vec3 v = player.getDeltaMovement();
        // na agua o jogo soma 0.04 com o pulo apertado
        player.setDeltaMovement(v.x, player.isInWater() ? JUMP_SPEED - 0.04 : JUMP_SPEED, v.z);
    }

    /** Debaixo d'agua o Sonic anda, pula e usa os golpes como na terra (sem nadar). */
    private static void water(LocalPlayer player, boolean jump, boolean jumpPressed) {
        if (!player.isInWater() || player.getAbilities().flying
                || pose == Poses.HOMING || pose == Poses.STOMP || pose == Poses.CLIMB) {
            waterHold = 0;
            return;
        }
        Vec3 v = player.getDeltaMovement();
        double x = v.x, z = v.z;
        Vec3 forward = Vec3.directionFromRotation(0, player.getYRot());
        double f = player.input.forwardImpulse, s = player.input.leftImpulse;
        Vec3 move = new Vec3(forward.x * f + forward.z * s, 0, forward.z * f - forward.x * s);
        if (move.lengthSqr() > 1) move = move.normalize();
        if (pose == Poses.NONE || pose == Poses.SOMERSAULT || pose == Poses.AIRDASH || pose == Poses.TRICK) {
            // mesma velocidade da corrida no chao
            double speed = player.getAttributeValue(Attributes.MOVEMENT_SPEED) * 2.16;
            if (!player.isSprinting() && recentRun > 0) speed = Math.max(speed, 0.52);
            x = move.x * speed;
            z = move.z * speed;
        }
        // mesma gravidade do ar, usando o quanto se moveu neste tick
        double y = player.onGround() ? -0.08 : Math.max((player.getY() - player.yo - 0.08) * 0.98, -1.5);
        if (jump && player.onGround() && pose == Poses.NONE) {
            y = JUMP_SPEED;
        }
        if (jumpPressed && player.horizontalCollision) waterHold = 8;
        if (waterHold > 0 && jump) {
            waterHold--;
            y = 0.41;
        }
        // encostou numa beirada baixa: sai sozinho, sem apertar pulo
        Vec3 heading = pose == Poses.BOOST || pose == Poses.DASH ? forward : move;
        if (player.horizontalCollision && heading.lengthSqr() > 0.01 && player.level().noCollision(player,
                player.getBoundingBox().move(heading.x * 0.4, 1.2, heading.z * 0.4))) {
            y = 0.42;
        }
        // o jogo soma 0.04 quando o pulo esta apertado dentro da agua
        player.setDeltaMovement(x, jump ? y - 0.04 : y, z);
    }

    private static void homing(LocalPlayer player) {
        Entity target = homingTarget;
        if (target == null || !target.isAlive() || ticks > 80 || blocked > 4) {
            set(player, Poses.NONE);
            return;
        }
        Vec3 to = target.getBoundingBox().getCenter().subtract(player.getBoundingBox().getCenter());
        double distance = to.length();
        if (distance > 24) {
            set(player, Poses.NONE);
            return;
        }
        if (player.getBoundingBox().inflate(0.6).intersects(target.getBoundingBox())) {
            Network.CHANNEL.sendToServer(new Network.Action(Network.Action.HOMING_HIT, target.getId()));
            Vec3 flat = new Vec3(to.x, 0, to.z).normalize();
            player.setDeltaMovement(-flat.x * BOUNCE_BACK, BOUNCE_UP, -flat.z * BOUNCE_BACK);
            airTicks = 2;
            usedAirDash = false; // acertou: o dash volta
            set(player, Poses.TRICK);
            lean = player.getRandom().nextInt(TRICKS);
            send(player);
            return;
        }
        blocked = player.horizontalCollision || player.verticalCollision ? blocked + 1 : 0;
        Vec3 step = to.normalize().scale(Math.min(HOMING_SPEED, distance));
        player.setDeltaMovement(step);
    }

    private static void stomp(LocalPlayer player) {
        if (player.onGround()) {
            Network.CHANNEL.sendToServer(new Network.Action(Network.Action.STOMP_LAND, 0));
            player.setDeltaMovement(0, STOMP_BOUNCE, 0);
            set(player, Poses.NONE);
        } else if (ticks > BALL_AIR_LIMIT) {
            set(player, Poses.NONE);
        } else {
            player.setDeltaMovement(0, -STOMP_SPEED, 0);
        }
    }

    private static void startClimb(LocalPlayer player) {
        startClimb(player, Direction.fromYRot(player.getYRot()));
    }

    private static boolean startClimb(LocalPlayer player, Direction facing) {
        // parede com pelo menos 2 blocos de altura
        if (!touching(player, facing, 0.0) || !touching(player, facing, 1.3)) return false;
        wall = facing;
        set(player, Poses.CLIMB);
        return true;
    }

    /** Wall jump: agarra na parede em que bateu, sem precisar cair no chao. */
    private static boolean chain(LocalPlayer player) {
        if (!Poses.wallRun) return false;
        Direction old = wall;
        for (Direction dir : new Direction[] {old.getOpposite(), old.getClockWise(), old.getCounterClockWise()}) {
            if (startClimb(player, dir)) {
                kickTicks = 0;
                return true;
            }
        }
        return false;
    }

    private static boolean free(LocalPlayer player, double x, double y, double z) {
        return player.level().noCollision(player, player.getBoundingBox().move(x, y, z));
    }

    private static boolean touching(LocalPlayer player, Direction dir, double up) {
        return !player.level().noCollision(player, player.getBoundingBox()
                .contract(0, player.getBbHeight() - 0.5, 0).move(dir.getStepX() * 0.15, up, dir.getStepZ() * 0.15));
    }

    private static void climb(LocalPlayer player, boolean jumpPressed, boolean sneakPressed) {
        float up = player.input.forwardImpulse;
        float side = player.input.leftImpulse; // A/D viram na parede
        if (!Poses.wallRun) {
            set(player, Poses.NONE);
        } else if (jumpPressed && ticks > 2) { // pulo na parede: joga uns 3 blocos para longe
            kickTicks = KICK_TICKS;
            wallChain = true;
            player.setDeltaMovement(-wall.getStepX() * KICK_SPEED, 0.42, -wall.getStepZ() * KICK_SPEED);
            player.playSound(ModSounds.JUMP.get(), 0.6F, 1.0F);
            airTicks = 2;
            set(player, Poses.NONE);
        } else if (sneakPressed || up == 0 && side == 0 && ticks > 12 || ticks > MAX_CLIMB || up < 0 && player.onGround()) {
            recentRun = 0;
            set(player, Poses.NONE);
        } else if (up > 0 && !free(player, 0, CLIMB_SPEED, 0)
                && free(player, -wall.getStepX(), CLIMB_SPEED, -wall.getStepZ())) {
            // bloco saindo da parede: contorna por fora, como um degrau no chao
            player.setDeltaMovement(-wall.getStepX() * 0.35, 0, -wall.getStepZ() * 0.35);
            player.resetFallDistance();
            send(player);
        } else if (up > 0 && !touching(player, wall, 0.0)
                && !free(player, wall.getStepX() * 1.1, 1.2, wall.getStepZ() * 1.1)) {
            // passou do bloco e a parede continua: volta para ela subindo
            player.setDeltaMovement(wall.getStepX() * 0.35, CLIMB_SPEED, wall.getStepZ() * 0.35);
            player.resetFallDistance();
            send(player);
        } else if (!touching(player, wall, 0.0)) { // topo ou beirada
            if (up > 0) player.setDeltaMovement(wall.getStepX() * 0.3, 0.35, wall.getStepZ() * 0.3);
            recentRun = 0;
            set(player, Poses.NONE);
        } else {
            Vec3 move = new Vec3(side, up, 0).normalize().scale(CLIMB_SPEED);
            Direction left = wall.getCounterClockWise();
            player.setDeltaMovement(wall.getStepX() * 0.1 + left.getStepX() * move.x, move.y,
                    wall.getStepZ() * 0.1 + left.getStepZ() * move.x);
            player.resetFallDistance();
            lean = (float) Math.toDegrees(Math.atan2(side, up));
            send(player);
        }
    }

    private static void set(LocalPlayer player, int next) {
        if (pose == next) return;
        Poses.set(player.getId(), next, player.getYRot(), 0F);
        pose = next;
        ticks = 0;
        lean = 0F;
        send(player);
        player.refreshDimensions();
    }

    private static void send(LocalPlayer player) {
        float yaw = net.minecraft.util.Mth.wrapDegrees(pose == Poses.CLIMB ? wall.toYRot() : player.getYRot());
        Poses.set(player.getId(), pose, yaw, lean);
        Network.CHANNEL.sendToServer(new Network.Action(Network.Action.POSE,
                (Math.round(lean + 180F) << 13) | (Math.round(yaw + 180F) << 4) | pose));
    }
}
