package com.example.totemshift.client;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.network.chat.Component;

/** Estado de la camara libre. Todo es local: no se envia nada al servidor. */
public final class FreecamState {

    public static boolean active = false;
    public static double x, y, z;
    public static float yaw, pitch;

    private static long lastNanos = 0L;

    private static final double BASE_SPEED = 10.0;   // bloques por segundo
    private static final double SPRINT_MULT = 3.0;

    private FreecamState() {}

    public static void toggle(Minecraft mc) {
        if (mc.player == null) {
            active = false;
            return;
        }
        if (!active) {
            x = mc.player.getX();
            y = mc.player.getEyeY();
            z = mc.player.getZ();
            yaw = mc.player.getYRot();
            pitch = mc.player.getXRot();
            lastNanos = System.nanoTime();
            active = true;
            mc.player.sendSystemMessage(Component.literal("Camara libre: ACTIVADA"));
        } else {
            active = false;
            mc.player.sendSystemMessage(Component.literal("Camara libre: DESACTIVADA"));
        }
    }

    /** Giro del raton mientras la camara libre esta activa. */
    public static void rotate(double dYaw, double dPitch) {
        yaw += (float) (dYaw * 0.15);
        pitch += (float) (dPitch * 0.15);
        if (pitch > 90f) pitch = 90f;
        if (pitch < -90f) pitch = -90f;
    }

    /** Teclas de movimiento/ataque/uso que el jugador real NO debe recibir en freecam. */
    public static boolean blocks(KeyMapping key) {
        Options o = Minecraft.getInstance().options;
        return key == o.keyUp || key == o.keyDown || key == o.keyLeft || key == o.keyRight
            || key == o.keyJump || key == o.keyShift || key == o.keySprint
            || key == o.keyAttack || key == o.keyUse;
    }

    public static boolean isAttackOrUse(KeyMapping key) {
        Options o = Minecraft.getInstance().options;
        return key == o.keyAttack || key == o.keyUse;
    }

    private static boolean raw(KeyMapping key) {
        return ((RawKeyState) (Object) key).smallshield$rawDown();
    }

    /** Mueve la camara segun las teclas fisicas, una vez por fotograma. */
    public static void frame(Minecraft mc) {
        long now = System.nanoTime();
        double dt = Math.min((now - lastNanos) / 1.0e9, 0.1);
        lastNanos = now;

        Options o = mc.options;
        double forward = (raw(o.keyUp) ? 1 : 0) - (raw(o.keyDown) ? 1 : 0);
        double strafe = (raw(o.keyRight) ? 1 : 0) - (raw(o.keyLeft) ? 1 : 0);
        double vertical = (raw(o.keyJump) ? 1 : 0) - (raw(o.keyShift) ? 1 : 0);

        double speed = BASE_SPEED * (raw(o.keySprint) ? SPRINT_MULT : 1.0) * dt;

        double yr = Math.toRadians(yaw);
        double pr = Math.toRadians(pitch);

        double fx = -Math.sin(yr) * Math.cos(pr);
        double fy = -Math.sin(pr);
        double fz = Math.cos(yr) * Math.cos(pr);

        double rx = -Math.cos(yr);
        double rz = -Math.sin(yr);

        x += (fx * forward + rx * strafe) * speed;
        y += (fy * forward + vertical) * speed;
        z += (fz * forward + rz * strafe) * speed;
    }
}
