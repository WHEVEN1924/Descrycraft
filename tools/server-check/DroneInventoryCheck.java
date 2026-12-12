package dev.descrycraft.descrycraft.check;

import dev.descrycraft.descrycraft.item.DroneModules;
import dev.descrycraft.descrycraft.item.ReconDroneItem;
import dev.descrycraft.descrycraft.registry.ModDataComponents;
import dev.descrycraft.descrycraft.registry.ModEntities;
import dev.descrycraft.descrycraft.registry.ModItems;
import net.minecraft.world.entity.EntitySpawnReason;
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
            check(ModItems.SIGNAL_MODULE_MK1.get().canInstallOn(stack), "Unexpected prerequisite");
        }
        System.out.println("Verified drone inventory and module round trips");
    }
}
