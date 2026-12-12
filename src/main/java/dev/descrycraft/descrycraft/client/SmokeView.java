package dev.descrycraft.descrycraft.client;

import dev.descrycraft.descrycraft.Descrycraft;
import dev.descrycraft.descrycraft.network.SmokePayload;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

@EventBusSubscriber(modid = Descrycraft.MOD_ID, value = Dist.CLIENT)
public final class SmokeView {
    private record Cloud(List<BlockPos> cells, Set<BlockPos> occupied, long end) {}
    private static final List<Cloud> CLOUDS = new ArrayList<>();
    private static ClientLevel world;

    private static void syncWorld() {
        if (world != Minecraft.getInstance().level) {
            world = Minecraft.getInstance().level;
            CLOUDS.clear();
        }
    }

    public static void receive(SmokePayload payload, IPayloadContext context) {
        syncWorld();
        if (world != null && !payload.cells().isEmpty()) {
            CLOUDS.add(new Cloud(payload.cells(), new HashSet<>(payload.cells()), world.getGameTime() + payload.ticks()));
        }
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        syncWorld();
        if (world == null || Minecraft.getInstance().isPaused()) return;
        CLOUDS.removeIf(cloud -> world.getGameTime() >= cloud.end);
        for (Cloud cloud : CLOUDS) {
            var random = world.getRandom();
            int count = Math.min(180, 2 * cloud.cells.size());
            for (int i = 0; i < count; ++i) {
                BlockPos p = cloud.cells.get(random.nextInt(cloud.cells.size()));
                world.addParticle(ParticleTypes.LARGE_SMOKE, p.getX() + random.nextDouble(),
                        p.getY() + random.nextDouble(), p.getZ() + random.nextDouble(), 0, 0.025, 0);
            }
        }
    }

    private static boolean inside(ViewportEvent event) {
        BlockPos pos = BlockPos.containing(event.getCamera().position());
        for (Cloud cloud : CLOUDS) if (cloud.occupied.contains(pos)) return true;
        return false;
    }

    @SubscribeEvent
    public static void fog(ViewportEvent.RenderFog event) {
        if (inside(event)) {
            event.setNearPlaneDistance(0);
            event.setFarPlaneDistance(2.5F);
        }
    }

    @SubscribeEvent
    public static void color(ViewportEvent.ComputeFogColor event) {
        if (inside(event)) {
            event.setRed(0.43F);
            event.setGreen(0.44F);
            event.setBlue(0.46F);
        }
    }
}
