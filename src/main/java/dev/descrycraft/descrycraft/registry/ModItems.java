package dev.descrycraft.descrycraft.registry;

import dev.descrycraft.descrycraft.Descrycraft;
import dev.descrycraft.descrycraft.item.BatteryItem;
import dev.descrycraft.descrycraft.item.DroneModuleItem;
import dev.descrycraft.descrycraft.item.DroneModules;
import dev.descrycraft.descrycraft.item.ReconDroneItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Descrycraft.MOD_ID);

    /** The bench the drone is opened up on. Four iron ingots and a redstone dust. */
    public static final DeferredItem<BlockItem> MODULE_WORKBENCH =
            ITEMS.registerSimpleBlockItem("module_workbench", ModBlocks.MODULE_WORKBENCH);

    /** Airframe the drone is assembled on. One redstone block and four iron ingots. */
    public static final DeferredItem<Item> DRONE_CHASSIS = ITEMS.registerSimpleItem("drone_chassis");

    /** One rotor. The drone takes four of them. One iron ingot and two iron nuggets. */
    public static final DeferredItem<Item> DRONE_PROPELLER = ITEMS.registerSimpleItem("drone_propeller");

    public static final DeferredItem<ReconDroneItem> RECON_DRONE =
            ITEMS.registerItem("recon_drone", ReconDroneItem::new,
                    () -> new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON));

    /**
     * The fitting bay every other board needs. Without it a drone has nowhere to seat a module,
     * so this is the first thing to build and the gate on everything else.
     */
    public static final DeferredItem<DroneModuleItem> CUSTOMIZATION_MODULE =
            ITEMS.registerItem("customization_module", properties -> new DroneModuleItem(properties,
                    DroneModules.CUSTOMIZATION, 0), () -> new Item.Properties().stacksTo(16));

    /** Warhead board: turns the drone itself into the munition. */
    public static final DeferredItem<DroneModuleItem> ATTACK_MODULE =
            ITEMS.registerItem("attack_module", properties -> new DroneModuleItem(properties,
                    DroneModules.ATTACK, DroneModules.CUSTOMIZATION), () -> new Item.Properties().stacksTo(16));

    /**
     * Signal booster, first tier: thirty-two more blocks of leash.
     *
     * <p>The second tier gates on the first rather than on the fitting bay alone, which is the
     * whole point of having two items instead of one: you cannot skip straight to the long range.
     */
    public static final DeferredItem<DroneModuleItem> SIGNAL_MODULE_MK1 =
            ITEMS.registerItem("signal_module_mk1", properties -> new DroneModuleItem(properties,
                    DroneModules.SIGNAL_MK1, DroneModules.CUSTOMIZATION), () -> new Item.Properties().stacksTo(16));

    public static final DeferredItem<DroneModuleItem> SIGNAL_MODULE_MK2 =
            ITEMS.registerItem("signal_module_mk2", properties -> new DroneModuleItem(properties,
                    DroneModules.SIGNAL_MK2, DroneModules.CUSTOMIZATION | DroneModules.SIGNAL_MK1), () -> new Item.Properties().stacksTo(16));

    /** Governor removal: the cruise ceiling stops being the airframe's limit. */
    public static final DeferredItem<DroneModuleItem> SPEED_MODULE =
            ITEMS.registerItem("speed_module", properties -> new DroneModuleItem(properties,
                    DroneModules.SPEED, DroneModules.CUSTOMIZATION), () -> new Item.Properties().stacksTo(16));

    /**
     * Recon package: the board that makes the drone's sensors worth something.
     *
     * <p>It is a gate rather than a plain stat stick - without it the container scanner and the
     * radar refuse to seat - but it also widens the cone and the reach on its own, so fitting it
     * is useful before either of its dependants exists.
     */
    public static final DeferredItem<DroneModuleItem> RECON_BOOST_MODULE =
            ITEMS.registerItem("recon_boost_module", properties -> new DroneModuleItem(properties,
                    DroneModules.RECON_BOOST, DroneModules.CUSTOMIZATION), () -> new Item.Properties().stacksTo(16));

    /** Container scanner: chests, barrels and the like, marked on the owner's screen. */
    public static final DeferredItem<DroneModuleItem> CONTAINER_MARKER_MODULE =
            ITEMS.registerItem("container_marker_module", properties -> new DroneModuleItem(properties,
                    DroneModules.CONTAINER_MARKER,
                    DroneModules.CUSTOMIZATION | DroneModules.RECON_BOOST), () -> new Item.Properties().stacksTo(16));

    /** Radar: hostiles show amber, players red. */
    public static final DeferredItem<DroneModuleItem> ALERT_RADAR_MODULE =
            ITEMS.registerItem("alert_radar_module", properties -> new DroneModuleItem(properties,
                    DroneModules.ALERT_RADAR,
                    DroneModules.CUSTOMIZATION | DroneModules.RECON_BOOST), () -> new Item.Properties().stacksTo(16));

    /**
     * Follow package: the drone walks the owner's trail instead of hovering where it was left.
     *
     * <p>Only needs the fitting bay. Following is about where the drone goes, not about how far it
     * can see, so gating it behind {@code RECON_BOOST} would be a rule without a reason.
     */
    public static final DeferredItem<DroneModuleItem> FOLLOW_MODULE =
            ITEMS.registerItem("follow_module", properties -> new DroneModuleItem(properties,
                    DroneModules.FOLLOW, DroneModules.CUSTOMIZATION), () -> new Item.Properties().stacksTo(16));

    /**
     * The cheap pack: a quarter of a full charge, so a quarter of the flight time.
     *
     * <p>Stackable while fresh - an absent charge component is what makes that work, since two
     * packs that both carry an explicit "full" marker would refuse to merge.
     */
    public static final DeferredItem<BatteryItem> COPPER_BATTERY =
            ITEMS.registerItem("copper_battery", properties -> new BatteryItem(properties, BatteryItem.COPPER_CAPACITY),
                    () -> new Item.Properties().stacksTo(16));

    /**
     * Half of the graphite pack, and useless on its own - the recipe for the pack needs two of
     * them, which is what makes it a prerequisite rather than an ingredient you might skip.
     */
    public static final DeferredItem<Item> GRAPHITE_ELECTRODE = ITEMS.registerSimpleItem("graphite_electrode");

    public static final DeferredItem<BatteryItem> GRAPHITE_BATTERY =
            ITEMS.registerItem("graphite_battery", properties -> new BatteryItem(properties, BatteryItem.GRAPHITE_CAPACITY),
                    () -> new Item.Properties().stacksTo(16));

    private ModItems() {
    }
}
