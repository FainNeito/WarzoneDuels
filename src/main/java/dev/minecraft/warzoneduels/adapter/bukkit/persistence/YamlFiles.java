package dev.minecraft.warzoneduels.adapter.bukkit.persistence;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Consumer;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;

/** Loads plugin data. A damaged file is copied aside first, because the next save replaces it. */
final class YamlFiles {
    private YamlFiles() {
    }

    static YamlConfiguration load(File file, Consumer<String> warning) {
        YamlConfiguration yaml = new YamlConfiguration();
        if (!file.isFile()) {
            return yaml;
        }
        try {
            yaml.load(file);
            return yaml;
        } catch (IOException | InvalidConfigurationException | RuntimeException ex) {
            Path copy = file.toPath().resolveSibling(file.getName() + ".unreadable-" + System.currentTimeMillis());
            try {
                Files.copy(file.toPath(), copy);
                warning.accept(file.getName() + " could not be read and starts empty. The old file is kept as "
                    + copy.getFileName() + ": " + ex.getMessage());
            } catch (IOException copyFailure) {
                warning.accept(file.getName() + " could not be read or copied aside: " + copyFailure.getMessage());
            }
            return new YamlConfiguration();
        }
    }
}
