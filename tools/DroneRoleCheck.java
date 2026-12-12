import dev.descrycraft.descrycraft.item.DroneModules;

/** Check both installation orders and every possible legacy loadout, including disabled boards. */
public final class DroneRoleCheck {
    public static void main(String[] args) {
        for (int flag : DroneModules.FLAGS) {
            boolean recon = DroneModules.has(flag, DroneModules.RECON_ONLY);
            if (DroneModules.incompatible(flag, DroneModules.ATTACK) != recon
                    || DroneModules.incompatible(DroneModules.ATTACK, flag) != recon) {
                throw new AssertionError("Incorrect conflict for " + flag);
            }
        }
        for (int mask = 0; mask <= DroneModules.ALL; mask++) {
            for (int off = 0; off <= DroneModules.ALL; off++) {
                int result = DroneModules.running(mask, off);
                int excluded = (mask & DroneModules.ATTACK) != 0 ? DroneModules.RECON_ONLY : 0;
                if (result != (mask & ~off & ~excluded)) {
                    throw new AssertionError("Unexpected active set for " + mask + "/" + off);
                }
            }
        }
        System.out.println("Drone role checks passed");
    }
}
