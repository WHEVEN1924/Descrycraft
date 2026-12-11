package dev.descrycraft.descrycraft.server;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.descrycraft.descrycraft.Descrycraft;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.storage.LevelResource;
import org.slf4j.Logger;

/**
 * World scoped drone rules, kept in the overworld's data storage so they survive a restart.
 */
public class DroneSettings extends SavedData {
    private static final Logger LOGGER = LogUtils.getLogger();

    // Defaults to on: worlds saved before the rule existed should keep the feature enabled.
    public static final Codec<DroneSettings> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.BOOL.optionalFieldOf("DoorInteraction", true).forGetter(s -> s.doorInteraction))
            .apply(i, DroneSettings::new));

    public static final SavedDataType<DroneSettings> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath(Descrycraft.MOD_ID, "settings"), DroneSettings::new, CODEC);

    /** Whether a pilot may use the drone's own reach to work doors, trapdoors and fence gates. */
    private boolean doorInteraction;

    public DroneSettings() {
        this(true);
    }

    public DroneSettings(boolean doorInteraction) {
        this.doorInteraction = doorInteraction;
    }

    public static DroneSettings get(MinecraftServer server) {
        var storage = server.overworld().getDataStorage();
        DroneSettings settings = storage.get(TYPE);
        if (settings != null) {
            return settings;
        }
        settings = new DroneSettings();
        Path legacy = server.getWorldPath(LevelResource.DATA).resolve("descrycraft_settings.dat");
        if (Files.isRegularFile(legacy)) {
            try {
                CompoundTag root = NbtIo.readCompressed(legacy, NbtAccounter.create(1024 * 1024));
                CompoundTag data = root.getCompound("data").orElseThrow(
                        () -> new IOException("Legacy drone settings have no data compound"));
                settings.doorInteraction = data.getBooleanOr("DoorInteraction", true);
            } catch (IOException error) {
                throw new IllegalStateException("Could not migrate drone settings from " + legacy, error);
            }
            LOGGER.info("Migrated legacy drone settings from {}", legacy);
        }
        storage.set(TYPE, settings);
        settings.setDirty();
        return settings;
    }

    public boolean isDoorInteraction() {
        return this.doorInteraction;
    }

    public void setDoorInteraction(boolean value) {
        if (this.doorInteraction != value) {
            this.doorInteraction = value;
            this.setDirty();
        }
    }
}
