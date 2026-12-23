package dev.minecraft.warzoneduels.adapter.bukkit.persistence;

import dev.minecraft.warzoneduels.domain.terrain.ArenaMapSnapshot;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CompletionException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ArenaMapSnapshotStoreTest {
    @TempDir Path folder;

    private static ArenaMapSnapshot map(String... blocks) {
        return new ArenaMapSnapshot("winter", "world", blocks.length, List.of(blocks));
    }

    private void save(ArenaMapSnapshot map) { new ArenaMapSnapshotStore(folder.toFile()).saveAsync(map, "maps", Runnable::run).join(); }

    private List<String> loaded() {
        return new ArenaMapSnapshotStore(folder.toFile()).loadAsync("winter", "maps", Runnable::run).join().blockDataEntries();
    }

    @Test void aFailedSaveKeepsTheOldMap() throws Exception {
        save(map("minecraft:snow_block", "minecraft:stone"));
        // An entry this long cannot be written, so the save stops halfway through the file.
        ArenaMapSnapshot broken = map("minecraft:ice", "x".repeat(70_000));
        assertThrows(CompletionException.class, () -> save(broken));
        assertEquals(List.of("minecraft:snow_block", "minecraft:stone"), loaded());
        try (var files = Files.list(folder.resolve("maps"))) {
            assertEquals(1, files.count(), "no temporary file is left behind");
        }
    }

    @Test void aGoodSaveReplacesTheOldMap() {
        save(map("minecraft:stone"));
        save(map("minecraft:ice"));
        assertEquals(List.of("minecraft:ice"), loaded());
    }
}
