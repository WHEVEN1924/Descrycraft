package dev.descrycraft.descrycraft.client;

import dev.descrycraft.descrycraft.entity.ReconDroneEntity;
import dev.descrycraft.descrycraft.item.DroneModules;
import net.minecraft.client.Minecraft;

/** Local camera offsets. Movement uses the airframe axes, the existing look packet carries the lens. */
final class DroneOptics {
    private float yaw;
    private float pitch;
    private double zoom = 1;
    private int power;
    private boolean enabled;

    void reset() {
        yaw = pitch = 0;
        zoom = 1;
        power = 0;
        enabled = false;
    }

    boolean update(ReconDroneEntity drone, float dx, float dy, double seconds) {
        if (!drone.hasModule(DroneModules.GIMBAL) || drone.isRecalling()) {
            reset();
            return false;
        }
        enabled = true;
        double ease = 1 - Math.exp(-seconds / 0.10);
        zoom += ((1 << power) - zoom) * ease;
        boolean held = KeyMappings.GIMBAL.isDown() && Minecraft.getInstance().gui.screen() == null;
        if (held) {
            yaw = (float) Math.clamp(yaw + dx / zoom, -135.0, 135.0);
            pitch = (float) Math.clamp(pitch + dy / zoom, -90 - drone.getXRot(), 90 - drone.getXRot());
        } else {
            yaw *= 1 - ease;
            pitch *= 1 - ease;
            if (Math.abs(yaw) < 0.01F) yaw = 0;
            if (Math.abs(pitch) < 0.01F) pitch = 0;
        }
        return held;
    }

    void scroll(double delta) {
        if (enabled && delta != 0 && Minecraft.getInstance().gui.screen() == null) {
            power = Math.clamp(power + (delta > 0 ? 1 : -1), 0, 3);
        }
    }

    float fov(double degrees) {
        if (zoom == 1.0D) return (float) degrees;
        double halfAngle = Math.toRadians(Math.clamp(degrees, 1.0D, 179.0D)) / 2;
        return (float) (2 * Math.toDegrees(Math.atan(Math.tan(halfAngle) / zoom)));
    }

    float yaw() { return yaw; }
    float pitch() { return pitch; }
    double zoom() { return zoom; }
    int magnification() { return 1 << power; }
}
