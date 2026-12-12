package dev.descrycraft.descrycraft.server;

import dev.descrycraft.descrycraft.Descrycraft;
import dev.descrycraft.descrycraft.network.SmokePayload;
import dev.descrycraft.descrycraft.entity.ReconDroneEntity;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = Descrycraft.MOD_ID)
public final class SmokeClouds {
    private static final int VOLUME = SmokePayload.VOLUME;
    private static final Map<ServerLevel, List<SmokeClouds>> ACTIVE = new IdentityHashMap<>();
    private final Set<ServerPlayer> sent = new HashSet<>();
    private final BlockPos origin;
    private final Set<BlockPos> seen = new HashSet<>();
    private final PriorityQueue<BlockPos> frontier;
    private final List<BlockPos> cells = new ArrayList<>();
    private int ticks = 300;
    private double radiusSquared;

    public SmokeClouds(BlockPos origin) {
        this.origin = origin;
        frontier = new PriorityQueue<>(Comparator.comparingDouble((BlockPos p) -> p.distSqr(origin))
                .thenComparing(Comparator.naturalOrder()));
        frontier.add(origin);
        seen.add(origin);
    }

    // Only expand through face-connected air. Prefer cells nearest the origin even around obstacles.
    public boolean fill(Predicate<BlockPos> open) {
        for (int budget = 4096; budget > 0 && !frontier.isEmpty() && cells.size() < VOLUME; budget--) {
            BlockPos pos = frontier.remove();
            if (open.test(pos)) {
                cells.add(pos);
                radiusSquared = Math.max(radiusSquared, pos.distSqr(origin));
            } else if (pos.equals(origin)) {
                // A partial collision shape can leave the centre inside a non-air cell.
                // Pick one connected side so a closed wall never seeds both rooms.
                for (Direction direction : Direction.values()) {
                    BlockPos seed = pos.relative(direction);
                    if (open.test(seed)) {
                        frontier.add(seed);
                        seen.add(seed);
                        break;
                    }
                }
                continue;
            } else {
                continue;
            }
            for (Direction direction : Direction.values()) {
                BlockPos next = pos.relative(direction);
                if (seen.add(next)) frontier.add(next);
            }
        }
        if (cells.size() < VOLUME && !frontier.isEmpty()) return false;
        frontier.clear();
        seen.clear();
        return true;
    }

    public List<BlockPos> cells() {
        return Collections.unmodifiableList(cells);
    }

    public static void release(ServerLevel level, BlockPos at) {
        ACTIVE.computeIfAbsent(level, key -> new ArrayList<>()).add(new SmokeClouds(at));
    }

    private boolean tick(ServerLevel level) {
        if (!frontier.isEmpty() && !fill(pos -> level.isInWorldBounds(pos) && level.hasChunkAt(pos)
                && level.getWorldBorder().isWithinBounds(pos) && level.getBlockState(pos).isAir())) return false;
        if (cells.isEmpty()) return true;
        if (ticks % 10 == 0) {
            sent.retainAll(level.players());
            double range = Math.sqrt(radiusSquared) + 64 + ReconDroneEntity.maxLinkRange();
            for (ServerPlayer player : level.players()) {
                if (sent.contains(player)) continue;
                var camera = player.getCamera().position();
                if (origin.distToCenterSqr(camera) <= range * range) {
                    PacketDistributor.sendToPlayer(player, new SmokePayload(cells(), ticks));
                    sent.add(player);
                }
            }
        }
        return --ticks <= 0;
    }

    @SubscribeEvent
    public static void tickLevel(LevelTickEvent.Post event) {
        if (event.getLevel() instanceof ServerLevel level) {
            var clouds = ACTIVE.get(level);
            if (clouds != null) clouds.removeIf(cloud -> cloud.tick(level));
        }
    }

    @SubscribeEvent
    public static void unload(LevelEvent.Unload event) {
        if (event.getLevel() instanceof ServerLevel level) ACTIVE.remove(level);
    }
}
