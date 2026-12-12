package dev.descrycraft.descrycraft.registry;

import dev.descrycraft.descrycraft.Descrycraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@EventBusSubscriber(modid = Descrycraft.MOD_ID)
public final class DroneEffects {
    public static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(Registries.MOB_EFFECT, Descrycraft.MOD_ID);

    public static final DeferredHolder<MobEffect, MobEffect> FRAGMENT =
            EFFECTS.register("fragment_hit", () -> new MobEffect(MobEffectCategory.HARMFUL, 0xBC573B) {
                @Override
                public boolean shouldApplyEffectTickThisTick(int remaining, int amplifier) {
                    // 26.3 invokes this before decrementing duration. Tick on 20, 40 and 60.
                    return remaining % 20 == 1;
                }

                @Override
                public boolean applyEffectTick(ServerLevel level, LivingEntity target, int amplifier) {
                    target.hurtServer(level, level.damageSources().magic(), 1.0F);
                    return true;
                }
            });

    public static final DeferredHolder<MobEffect, MobEffect> SUPPRESSED =
            EFFECTS.register("suppressed", () -> new MobEffect(MobEffectCategory.HARMFUL, 0x9384AD) {});

    @SubscribeEvent
    public static void onSpawn(EntityJoinLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || event.loadedFromDisk()
                || !(event.getEntity() instanceof Projectile shot)
                || !(shot.getOwner() instanceof LivingEntity owner) || !(owner instanceof Enemy)
                || !owner.hasEffect(SUPPRESSED)) {
            return;
        }
        Vec3 velocity = shot.getDeltaMovement();
        float angle = (level.getRandom().nextBoolean() ? 1 : -1) * (0.85F + level.getRandom().nextFloat() * 0.9F);
        Vec3 skew = velocity.yRot(angle);
        shot.shoot(skew.x, skew.y, skew.z, (float) velocity.length(), 0);
    }

    private DroneEffects() {}
}
