package dev.descrycraft.descrycraft.client;

import dev.descrycraft.descrycraft.entity.ReconDroneEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;

/** Local receiver audio. Both loops retire with their cockpit motor instance. */
final class FlightSound extends AbstractTickableSoundInstance {
    private final DroneMotorSound motor;
    private final ReconDroneEntity drone;
    private final boolean wind;

    FlightSound(DroneMotorSound motor, ReconDroneEntity drone, boolean wind) {
        super(SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath(
                "descrycraft", wind ? "flight_wind" : "link_noise")),
                SoundSource.NEUTRAL, SoundInstance.createUnseededRandom());
        this.motor = motor;
        this.drone = drone;
        this.wind = wind;
        looping = true;
        relative = true;
        attenuation = SoundInstance.Attenuation.NONE;
        volume = 0.0F;
    }

    @Override
    public boolean canStartSilent() {
        return true;
    }

    @Override
    public void tick() {
        var player = Minecraft.getInstance().player;
        if (motor.isStopped() || player == null || drone.isRemoved()
                || DroneController.getLinkedId() != drone.getId()) {
            stop();
            return;
        }
        float target = 0.0F;
        if (drone.hasBattery() && !drone.isCharging() && !drone.isDetonated() && !drone.isRecalling()) {
            double level = wind ? motor.speed()
                    : DroneSignal.visualLoss(drone, Math.sqrt(drone.distanceToSqr(player)));
            target = (float) (level * level * (wind ? 0.22D : 0.14D));
        }
        volume += (target - volume) * 0.32F;
    }
}
