package dev.descrycraft.descrycraft.check;

import dev.descrycraft.descrycraft.item.DroneModules;
import dev.descrycraft.descrycraft.item.ReconDroneItem;
import dev.descrycraft.descrycraft.registry.ModDataComponents;
import dev.descrycraft.descrycraft.registry.ModEntities;
import dev.descrycraft.descrycraft.registry.ModItems;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import dev.descrycraft.descrycraft.entity.DroneImpact;
import dev.descrycraft.descrycraft.registry.DroneEffects;
import dev.descrycraft.descrycraft.server.SmokeClouds;
import dev.descrycraft.descrycraft.network.SmokePayload;
import dev.descrycraft.descrycraft.network.FitRequest;
import dev.descrycraft.descrycraft.server.DroneFitting;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/** Only compiled for the disposable dedicated-server smoke test. */
@EventBusSubscriber(modid = "descrycraft")
public final class DroneInventoryCheck {
    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }

    @SubscribeEvent
    public static void verify(ServerStartedEvent event) {
        var level = event.getServer().overworld();
        var player = FakePlayerFactory.getMinecraft(level);
        var inv = player.getInventory();
        inv.clearContent();
        inv.setSelectedSlot(0);
        player.getAbilities().instabuild = false;
        var hull = DroneModules.droneStack(DroneModules.HIGH_EXPLOSIVE | DroneModules.SPEED, true);
        DroneModules.setOff(hull, DroneModules.SPEED);
        inv.setItem(0, hull);
        inv.setItem(1, new ItemStack(ModItems.SMOKE.get(), 2));
        var request = new FitRequest(0, DroneModules.SMOKE);
        var fittingTick = new PlayerTickEvent.Post(player);
        DroneFitting.start(player, request);
        inv.setSelectedSlot(2);
        player.tickCount++;
        DroneFitting.tick(fittingTick);
        inv.setSelectedSlot(0);
        player.tickCount += 200;
        DroneFitting.tick(fittingTick);
        check(inv.getItem(1).getCount() == 2 && inv.getItem(0) == hull, "Fitting survived hand change");
        DroneFitting.start(player, request);
        for (int n = 1; n <= 199; ++n) {
            player.tickCount++;
            DroneFitting.tick(fittingTick);
        }
        check(inv.getItem(1).getCount() == 2 && inv.getItem(0) == hull, "Fitting completed early");
        player.tickCount++;
        DroneFitting.tick(fittingTick);
        check(DroneModules.activeOf(inv.getItem(0)) == DroneModules.SMOKE
                && DroneModules.offOf(inv.getItem(0)) == DroneModules.SPEED
                && inv.getItem(1).getCount() == 1 && inv.countItem(ModItems.HIGH_EXPLOSIVE.get()) == 1,
                "Fitting lost or duplicated an item");
        DroneFitting.start(player, new FitRequest(0, 0));
        player.tickCount += 200;
        DroneFitting.tick(fittingTick);
        check(DroneModules.of(inv.getItem(0)) == DroneModules.SPEED && inv.countItem(ModItems.SMOKE.get()) == 2,
                "Return to default failed");
        DroneFitting.start(player, request);
        inv.setItem(1, ItemStack.EMPTY);
        player.tickCount += 200;
        DroneFitting.tick(fittingTick);
        check(DroneModules.of(inv.getItem(0)) == DroneModules.SPEED, "Missing item installed");
        inv.clearContent();
        System.out.println("Verified 200-tick fitting and cancellation");
        var legacy = new ItemStack(ModItems.RECON_DRONE.get());
        legacy.set(ModDataComponents.DRONE_MODULES.get(), 3 | DroneModules.FOLLOW);
        check(DroneModules.attackHull(legacy) && DroneModules.of(legacy) == DroneModules.FOLLOW,
                "Legacy role was lost or exposed as a board");
        for (boolean attack : new boolean[]{false, true}) {
            var type = attack ? ModEntities.ATTACK_DRONE.get() : ModEntities.RECON_DRONE.get();
            var drone = type.create(level, EntitySpawnReason.SPAWN_ITEM_USE);
            check(drone != null && drone.isAttackDrone() == attack, "Wrong entity type");
            var pack = new ItemStack(ModItems.COPPER_BATTERY.get());
            ModItems.COPPER_BATTERY.get().setCharge(pack, 13);
            drone.setBattery(pack);
            check(drone.flightSpeed() * 20 > 5.612, "Bare cruise too slow");
            double onset = drone.staticOnset();
            drone.setModules(DroneModules.FOLLOW | DroneModules.GIMBAL);
            drone.setModulesOff(DroneModules.FOLLOW);
            check(drone.hasModule(DroneModules.GIMBAL) != attack, "Gimbal eligibility");
            check(attack || drone.staticOnset() > onset, "Optical link upgrade");
            var stack = drone.toStack();
            check(stack.is(attack ? ModItems.ATTACK_DRONE.get() : ModItems.RECON_DRONE.get()), "Wrong return item");
            check(DroneModules.attackHull(stack) == attack && DroneModules.offOf(stack) == DroneModules.FOLLOW,
                    "Loadout did not survive pickup");
            check(ItemStack.matches(pack, ReconDroneItem.batteryOf(stack)), "Battery changed");
            var ops = level.registryAccess().createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE);
            var saved = ItemStack.CODEC.encodeStart(ops, stack).getOrThrow();
            stack = ItemStack.CODEC.parse(ops, saved).getOrThrow();
            check(ItemStack.matches(pack, ReconDroneItem.batteryOf(stack)), "Battery changed after saving");
            check(DroneModules.remove(stack, DroneModules.GIMBAL).is(ModItems.GIMBAL_MODULE.get()), "Lost board");
            check(DroneModules.remove(stack, DroneModules.GIMBAL).isEmpty(), "Duplicated board");
            check(ModItems.GIMBAL_MODULE.get().canInstallOn(stack) != attack, "Bench hull filter");
            check(ModItems.SMOKE.get().canInstallOn(stack) == attack, "Smoke eligibility");
            DroneModules.install(stack, DroneModules.SMOKE);
            check(!ModItems.HIGH_EXPLOSIVE.get().canInstallOn(stack), "Simultaneous payloads");
            if (attack) check(DroneModules.remove(stack, DroneModules.SMOKE).is(ModItems.SMOKE.get()), "Smoke removal");
            check(ModItems.SIGNAL_MODULE_MK1.get().canInstallOn(stack), "Unexpected prerequisite");
        }
        var origin = new BlockPos(8, 100, 8);
        for (int wall : new int[]{100, 0, -1}) {
            var cloud = new SmokeClouds(origin);
            while (!cloud.fill(p -> wall < 0 ? p.distSqr(origin) <= 1 : p.getX() <= 8 + wall)) {}
            check(cloud.cells().size() == (wall < 0 ? 7 : 14137), "Wrong volume");
            var buf = io.netty.buffer.Unpooled.buffer();
            try {
                var packet = new SmokePayload(cloud.cells(), 300);
                SmokePayload.STREAM_CODEC.encode(buf, packet);
                check(packet.equals(SmokePayload.STREAM_CODEC.decode(buf)), "Smoke packet round trip");
            } finally {
                buf.release();
            }
            if (wall == 0) check(cloud.cells().stream().allMatch(p -> p.getX() <= 8), "Smoke crossed wall");
            if (wall == 100) check(cloud.cells().stream().allMatch(p -> p.distSqr(origin) <= 225), "Wrong radius");
        }
        level.setChunkForced(0, 0, true);
        level.getChunkSource().tick(() -> true, false);
        long deadline = System.nanoTime() + 15_000_000_000L;
        event.getServer().managedBlock(() -> level.isPositionEntityTicking(origin) || System.nanoTime() > deadline);
        check(level.isPositionEntityTicking(origin), "Test chunk not ticking");
        var drone = ModEntities.ATTACK_DRONE.get().create(level, EntitySpawnReason.COMMAND);
        drone.setBattery(new ItemStack(ModItems.COPPER_BATTERY.get()));
        var center = new net.minecraft.world.phys.Vec3(8.5, 100.5, 8.5);
        for (int distance : new int[]{1, 6, -5, 10, 11, 3, 4}) {
            boolean heavy = distance == 3 || distance == 4;
            drone.setModules(heavy ? DroneModules.HIGH_EXPLOSIVE : 0);
            var target = EntityTypes.COW.create(level, EntitySpawnReason.COMMAND);
            target.getAttribute(Attributes.MAX_HEALTH).setBaseValue(200);
            target.setHealth(200);
            target.setPos(distance >= 10 ? center.add(0, distance, 0) : center.add(distance, 0, 0));
            check(level.addFreshEntity(target) && level.getEntity(target.getId()) == target, "Target not loaded at " + distance);
            var hit = origin.above();
            var hard = distance == 3 ? Blocks.OBSIDIAN : Blocks.NETHERITE_BLOCK;
            if (heavy) {
                level.setBlockAndUpdate(hit, hard.defaultBlockState());
                level.setBlockAndUpdate(hit.above(), hard.defaultBlockState());
            }
            if (distance == -5) {
                for (var pos : BlockPos.betweenClosed(origin.offset(-2,-1,-1), origin.offset(-2,2,1)))
                    level.setBlockAndUpdate(pos, Blocks.STONE.defaultBlockState());
            }
            DroneImpact.apply(level, drone, center, heavy ? hit : null);
            int damage = switch (distance) { case 1 -> 15; case 6 -> 30; case 3 -> 80; default -> 0; };
            check(target.getHealth() == 200 - damage, "Unexpected health at " + distance + " = " + target.getHealth());
            check(target.hasEffect(DroneEffects.FRAGMENT) == (!heavy && distance <= 10), "Fragment range");
            check(target.hasEffect(DroneEffects.SUPPRESSED) == (!heavy && distance <= 6), "Suppression range");
            if (heavy) {
                check(level.getBlockState(hit).isAir() && level.getBlockState(hit.above()).is(hard), "Direct block");
                level.removeBlock(hit.above(), false);
            }
            if (distance == 10) {
                for (int tick = 1; tick <= 60; tick++) {
                    target.baseTick();
                    check(target.getHealth() == 200 - tick / 20, "Fragment tick " + tick);
                }
            }
            target.discard();
        }
        for (boolean witch : new boolean[]{false, true}) {
            var owner = (witch ? EntityTypes.WITCH : EntityTypes.SKELETON).create(level, EntitySpawnReason.COMMAND);
            owner.setPos(center);
            level.addFreshEntity(owner);
            owner.addEffect(new net.minecraft.world.effect.MobEffectInstance(DroneEffects.SUPPRESSED, 60));
            var shot = (witch ? EntityTypes.SPLASH_POTION : EntityTypes.ARROW).create(level, EntitySpawnReason.COMMAND);
            shot.setPos(center);
            shot.setOwner(owner);
            shot.shoot(1, 0, 0, 1, 0);
            level.addFreshEntity(shot);
            check(Math.abs(shot.getDeltaMovement().z) > 0.7, "Suppression failed " + witch);
            shot.discard();
            owner.discard();
        }
        level.setChunkForced(0, 0, false);
        System.out.println("Verified impact, cover and smoke volume");
        System.out.println("Verified drone inventory and module round trips");
    }
}
