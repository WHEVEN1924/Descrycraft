package dev.descrycraft.descrycraft.entity;

import dev.descrycraft.descrycraft.Descrycraft;
import dev.descrycraft.descrycraft.item.DroneModules;
import dev.descrycraft.descrycraft.registry.DroneEffects;
import dev.descrycraft.descrycraft.server.SmokeClouds;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(modid = Descrycraft.MOD_ID)
public final class DroneImpact extends ExplosionDamageCalculator {
    // Server explosion events are synchronous. Key by source to keep chained events separate.
    private static final Map<DamageSource, DroneImpact> ACTIVE = new IdentityHashMap<>();
    private final boolean heavy;
    private final @Nullable BlockPos contact;
    private boolean fired;

    private DroneImpact(boolean heavy, @Nullable BlockPos contact) {
        this.heavy = heavy;
        this.contact = contact;
    }

    public static void apply(ServerLevel level, ReconDroneEntity drone, Vec3 at, @Nullable BlockPos contact) {
        if (!drone.isAttackDrone()) return;
        if (drone.hasModule(DroneModules.SMOKE)) {
            SmokeClouds.release(level, BlockPos.containing(at));
            return;
        }
        var rules = new DroneImpact(drone.hasModule(DroneModules.HIGH_EXPLOSIVE), contact);
        DamageSource source = level.damageSources().explosion(drone, drone.getPilot());
        ACTIVE.put(source, rules);
        try {
            // Vanilla checks entities out to twice its explosion power.
            level.explode(drone, source, rules, at.x, at.y, at.z, rules.heavy ? 1.5F : 3F,
                    false, Level.ExplosionInteraction.MOB);
        } finally {
            ACTIVE.remove(source);
        }
        if (rules.fired && !rules.heavy) {
            for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(10.01))) {
                double distance = target.distanceToSqr(at);
                if (!target.isAlive() || target.isSpectator() || distance > 100) continue;
                target.addEffect(new MobEffectInstance(DroneEffects.FRAGMENT, 60));
                if (distance <= 36) {
                    target.addEffect(new MobEffectInstance(DroneEffects.SUPPRESSED, 60));
                    if (target instanceof Player) {
                        target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60));
                        target.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 60));
                    }
                }
            }
        }
    }

    @Override
    public float getEntityDamageAmount(Explosion explosion, Entity entity, float exposure) {
        double distance = entity.distanceToSqr(explosion.center());
        if (heavy) return distance <= 9 ? 80 : 0;
        if (distance <= 1) return 15;
        return distance <= 36 && exposure > 0 ? 30 : 0;
    }

    @Override
    public boolean shouldBlockExplode(Explosion explosion, BlockGetter reader, BlockPos pos,
                                      BlockState state, float power) {
        return !heavy && pos.distToCenterSqr(explosion.center()) <= 1
                && state.getDestroySpeed(reader, pos) >= 0;
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void prepare(ExplosionEvent.Detonate event) {
        var explosion = event.getExplosion();
        DroneImpact rules = ACTIVE.get(explosion.getDamageSource());
        if (rules == null) return;
        rules.fired = true;
        if (!rules.heavy || explosion.getBlockInteraction() == Explosion.BlockInteraction.KEEP) return;
        // Build the exact sphere before protection mods filter the event. Vanilla handles drops.
        ServerLevel level = explosion.level();
        List<BlockPos> blocks = event.getAffectedBlocks();
        Vec3 center = explosion.center();
        for (BlockPos pos : BlockPos.betweenClosed(BlockPos.containing(center.subtract(3, 3, 3)),
                BlockPos.containing(center.add(3, 3, 3)))) {
            if (pos.distToCenterSqr(center) > 9 || !level.hasChunkAt(pos)) continue;
            BlockState state = level.getBlockState(pos);
            if (state.isAir() || state.liquid() || state.getDestroySpeed(level, pos) < 0) continue;
            boolean direct = pos.equals(rules.contact) && (state.is(Blocks.OBSIDIAN) || state.is(Blocks.NETHERITE_BLOCK));
            if (direct || state.getExplosionResistance(level, pos, explosion) < 1200F) {
                blocks.add(pos.immutable());
            }
        }
    }

    /** Resolve the collision face even when the drone's centre remains in the adjacent air cell. */
    static @Nullable BlockPos contact(ServerLevel level, AABB box, Vec3 blocked) {
        AABB edge = box.move(blocked.normalize().scale(0.001));
        BlockPos closest = null;
        double best = Double.POSITIVE_INFINITY;
        for (BlockPos pos : BlockPos.betweenClosed(BlockPos.containing(edge.minX, edge.minY, edge.minZ),
                BlockPos.containing(edge.maxX, edge.maxY, edge.maxZ))) {
            var shape = level.getBlockState(pos).getCollisionShape(level, pos);
            double distance = pos.distToCenterSqr(edge.getCenter());
            if (distance < best && shape.toAabbs().stream().anyMatch(part -> part.move(pos).intersects(edge))) {
                closest = pos.immutable();
                best = distance;
            }
        }
        return closest;
    }
}
