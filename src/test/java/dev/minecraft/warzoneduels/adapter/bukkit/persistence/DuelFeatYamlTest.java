package dev.minecraft.warzoneduels.adapter.bukkit.persistence;

import dev.minecraft.warzoneduels.domain.DuelFeat;
import dev.minecraft.warzoneduels.domain.stats.PlayerDuelStats;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DuelFeatYamlTest {
    private final UUID player = UUID.randomUUID();

    @Test void survivesARestartWithTheCountsEnthusiaTagsReads() throws Exception {
        var stats = new PlayerDuelStats(player, "Fighter");
        UUID rival = UUID.randomUUID();
        stats.recordKillWin(Set.of(DuelFeat.TRIO_WIN), List.of(rival), "forest");
        var yaml = new YamlConfiguration();
        DuelFeatYaml.write(yaml, stats);
        var file = new YamlConfiguration();
        file.loadFromString(yaml.saveToString());
        assertEquals(1, file.getInt("advancements.trio-wins"));
        assertEquals(0, file.get("advancements.quick-wins"));
        assertEquals(1, file.getInt("advancements.rivals-beaten"));
        assertEquals(1, file.getInt("advancements.maps-won"));
        var restored = new PlayerDuelStats(player, "Fighter");
        DuelFeatYaml.read(file, restored);
        restored.recordKillWin(Set.of(DuelFeat.TRIO_WIN), List.of(rival), "desert");
        assertEquals(2, restored.feat(DuelFeat.TRIO_WIN));
        assertEquals(Set.of(rival), restored.rivalsBeaten());
        assertEquals(Set.of("forest", "desert"), restored.mapsWon());
    }

    @Test void olderFilesAndBadEntriesAreTolerated() {
        var yaml = new YamlConfiguration();
        yaml.set("rivals", List.of("not-a-player", player.toString()));
        var stats = new PlayerDuelStats(player, "Fighter");
        DuelFeatYaml.read(yaml, stats);
        assertEquals(Set.of(player), stats.rivalsBeaten());
        assertTrue(stats.mapsWon().isEmpty());
    }
}
