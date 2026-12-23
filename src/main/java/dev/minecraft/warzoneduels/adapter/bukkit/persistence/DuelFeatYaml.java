package dev.minecraft.warzoneduels.adapter.bukkit.persistence;

import dev.minecraft.warzoneduels.domain.DuelFeat;
import dev.minecraft.warzoneduels.domain.stats.PlayerDuelStats;
import org.bukkit.configuration.ConfigurationSection;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Harder-milestone records inside one player's stats.yml section. The counts are what EnthusiaTags reads. */
final class DuelFeatYaml {
    private static final String ADVANCEMENTS = "advancements.";
    private static final String RIVALS = "rivals";
    private static final String MAPS = "maps-won";

    private DuelFeatYaml() {
    }

    /** Immutable copy taken on the server thread for the background writer. */
    record Snapshot(Map<DuelFeat, Integer> feats, List<String> rivals, List<String> maps) {
        static Snapshot of(PlayerDuelStats stats) {
            Map<DuelFeat, Integer> feats = new EnumMap<>(DuelFeat.class);
            for (DuelFeat feat : DuelFeat.values()) {
                feats.put(feat, stats.feat(feat));
            }
            return new Snapshot(feats, stats.rivalsBeaten().stream().map(UUID::toString).toList(), List.copyOf(stats.mapsWon()));
        }
    }

    static void read(ConfigurationSection player, PlayerDuelStats stats) {
        for (DuelFeat feat : DuelFeat.values()) {
            stats.setFeat(feat, player.getInt(ADVANCEMENTS + feat.key(), 0));
        }
        List<UUID> rivals = new ArrayList<>();
        for (String id : player.getStringList(RIVALS)) {
            try {
                rivals.add(UUID.fromString(id));
            } catch (IllegalArgumentException ignored) {
                // One damaged entry must not cost the player their other records.
            }
        }
        stats.restoreRecords(rivals, player.getStringList(MAPS));
    }

    static void write(ConfigurationSection player, PlayerDuelStats stats) {
        write(player, Snapshot.of(stats));
    }

    static void write(ConfigurationSection player, Snapshot snapshot) {
        snapshot.feats().forEach((feat, value) -> player.set(ADVANCEMENTS + feat.key(), value));
        player.set(ADVANCEMENTS + "rivals-beaten", snapshot.rivals().size());
        player.set(ADVANCEMENTS + "maps-won", snapshot.maps().size());
        player.set(RIVALS, snapshot.rivals());
        player.set(MAPS, snapshot.maps());
    }
}
