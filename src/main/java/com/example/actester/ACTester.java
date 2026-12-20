package com.example.actester;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.options.KeyBinding;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.text.LiteralText;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

public class ACTester implements ClientModInitializer {
    private static KeyBinding kSpeed, kFly, kNoFall, kTimer, kReach, kXray, kAura;

    @Override
    public void onInitializeClient() {
        String cat = "category.actester";
        kSpeed = reg("key.actester.speed", GLFW.GLFW_KEY_V, cat);
        kFly = reg("key.actester.fly", GLFW.GLFW_KEY_G, cat);
        kNoFall = reg("key.actester.nofall", GLFW.GLFW_KEY_N, cat);
        kTimer = reg("key.actester.timer", GLFW.GLFW_KEY_B, cat);
        kReach = reg("key.actester.reach", GLFW.GLFW_KEY_R, cat);
        kXray = reg("key.actester.xray", GLFW.GLFW_KEY_X, cat);
        kAura = reg("key.actester.killaura", GLFW.GLFW_KEY_K, cat);

        ClientTickEvents.END_CLIENT_TICK.register(this::onTick);
    }

    private static KeyBinding reg(String name, int key, String cat) {
        return KeyBindingHelper.registerKeyBinding(new KeyBinding(name, key, cat));
    }

    public static void msg(String text) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player != null) mc.player.sendMessage(new LiteralText("[AC] " + text), false);
    }

    private void onTick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p == null) return;

        while (kSpeed.wasPressed()) { Config.speed = !Config.speed; msg("speed " + Config.speed); }
        while (kFly.wasPressed()) { Config.fly = !Config.fly; msg("fly " + Config.fly); }
        while (kNoFall.wasPressed()) { Config.nofall = !Config.nofall; msg("nofall " + Config.nofall); }
        while (kTimer.wasPressed()) { Config.timer = !Config.timer; msg("timer " + Config.timer); }
        while (kAura.wasPressed()) { Config.killaura = !Config.killaura; msg("killaura " + Config.killaura); }
        while (kXray.wasPressed()) { XRay.set(!XRay.enabled); msg("xray " + XRay.enabled); }

        if (Config.speed) moveHorizontal(p, 0.2873 * Config.speedMult);

        if (Config.fly) {
            double vy = 0;
            if (mc.options.keyJump.isPressed()) vy = Config.flySpeed;
            else if (mc.options.keySneak.isPressed()) vy = -Config.flySpeed;
            else if (Config.flyJitter) vy = (p.age % 2 == 0) ? 0.03 : -0.03;
            Vec3d v = p.getVelocity();
            p.setVelocity(v.x, vy, v.z);
            if (!Config.speed) moveHorizontal(p, Config.flySpeed);
        }

        if (Config.timer) {
            for (int i = 0; i < Config.timerExtra; i++) {
                p.networkHandler.sendPacket(new PlayerMoveC2SPacket.Both(
                        p.getX(), p.getY(), p.getZ(), p.yaw, p.pitch, p.isOnGround()));
            }
        }

        if (kReach.isPressed()) reachHit(p);
        if (Config.killaura) killAura(mc, p);
    }

    private void moveHorizontal(ClientPlayerEntity p, double speed) {
        float f = p.input.movementForward;
        float s = p.input.movementSideways;
        if (f == 0 && s == 0) return;
        double len = Math.sqrt(f * f + s * s);
        f /= len;
        s /= len;
        double yaw = Math.toRadians(p.yaw);
        double sin = Math.sin(yaw), cos = Math.cos(yaw);
        double vx = (-sin * f + cos * s) * speed;
        double vz = (cos * f + sin * s) * speed;
        p.setVelocity(vx, p.getVelocity().y, vz);
    }

    private void reachHit(ClientPlayerEntity p) {
        if (p.getAttackCooldownProgress(0.0f) < 0.9f) return;
        double dist = Config.reachDist;
        Vec3d eye = p.getCameraPosVec(1.0f);
        Vec3d look = p.getRotationVec(1.0f);
        Vec3d end = eye.add(look.multiply(dist));
        Box box = p.getBoundingBox().stretch(look.multiply(dist)).expand(1.0);
        EntityHitResult r = ProjectileUtil.raycast(p, eye, end, box,
                e -> e != p && !e.isSpectator() && e.isAttackable(), dist * dist);
        if (r == null) return;
        p.networkHandler.sendPacket(new PlayerInteractEntityC2SPacket(r.getEntity(), p.isSneaking()));
        p.swingHand(Hand.MAIN_HAND);
        p.resetLastAttackedTicks();
    }

    private void killAura(MinecraftClient mc, ClientPlayerEntity p) {
        if (mc.world == null) return;
        if (p.getAttackCooldownProgress(0.0f) < Config.kaCooldown) return;

        Entity best = null;
        double bestD = Config.kaRange * Config.kaRange;
        for (Entity e : mc.world.getEntities()) {
            if (e == p || !(e instanceof LivingEntity) || e instanceof ArmorStandEntity || !e.isAlive()) continue;
            if (e instanceof PlayerEntity ? !Config.kaPlayers : !Config.kaMobs) continue;
            double d = p.squaredDistanceTo(e);
            if (d < bestD) { bestD = d; best = e; }
        }
        if (best == null) return;

        if (Config.kaRotate) {
            Vec3d eye = p.getCameraPosVec(1.0f);
            Vec3d t = best.getPos().add(0, best.getHeight() / 2.0, 0);
            double dx = t.x - eye.x, dy = t.y - eye.y, dz = t.z - eye.z;
            double h = Math.sqrt(dx * dx + dz * dz);
            p.yaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
            p.pitch = (float) -Math.toDegrees(Math.atan2(dy, h));
        }

        p.networkHandler.sendPacket(new PlayerInteractEntityC2SPacket(best, p.isSneaking()));
        p.swingHand(Hand.MAIN_HAND);
        p.resetLastAttackedTicks();
    }
}
