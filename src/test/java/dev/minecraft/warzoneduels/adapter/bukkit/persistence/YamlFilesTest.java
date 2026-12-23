package dev.minecraft.warzoneduels.adapter.bukkit.persistence;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class YamlFilesTest {
    @TempDir Path directory;

    @Test void keepsACopyOfAnUnreadableFileAndNamesIt() throws Exception {
        Path file = directory.resolve("stats.yml");
        String damaged = "players:\n  a: [broken";
        Files.writeString(file, damaged);
        List<String> warnings = new ArrayList<>();
        assertTrue(YamlFiles.load(file.toFile(), warnings::add).getKeys(false).isEmpty());
        List<Path> copies;
        try (var files = Files.list(directory)) {
            copies = files.filter(path -> path.getFileName().toString().startsWith("stats.yml.unreadable-")).toList();
        }
        assertEquals(1, copies.size());
        assertEquals(damaged, Files.readString(copies.getFirst()));
        assertEquals(1, warnings.size());
        assertTrue(warnings.getFirst().contains(copies.getFirst().getFileName().toString()));
    }

    @Test void readsGoodAndMissingFilesQuietly() throws Exception {
        List<String> warnings = new ArrayList<>();
        assertTrue(YamlFiles.load(directory.resolve("none.yml").toFile(), warnings::add).getKeys(false).isEmpty());
        Path file = directory.resolve("good.yml");
        Files.writeString(file, "a: 1\n");
        assertEquals(1, YamlFiles.load(file.toFile(), warnings::add).getInt("a"));
        assertTrue(warnings.isEmpty());
    }
}
