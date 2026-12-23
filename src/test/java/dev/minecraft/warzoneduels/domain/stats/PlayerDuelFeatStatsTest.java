package dev.minecraft.warzoneduels.domain.stats;

import dev.minecraft.warzoneduels.domain.DuelFeat;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PlayerDuelFeatStatsTest {
    @Test void repeatOpponentsAndMapsCountOnceWhileFeatsAddUp() {
        var stats = new PlayerDuelStats(UUID.randomUUID(), "Fighter");
        UUID rival = UUID.randomUUID();
        stats.recordKillWin(Set.of(DuelFeat.DUO_WIN), List.of(rival, UUID.randomUUID()), "desert");
        stats.recordKillWin(Set.of(DuelFeat.DUO_WIN, DuelFeat.OUTNUMBERED_WIN), List.of(rival), "Desert");
        stats.recordKillWin(Set.of(), List.of(), null);
        assertEquals(2, stats.feat(DuelFeat.DUO_WIN));
        assertEquals(1, stats.feat(DuelFeat.OUTNUMBERED_WIN));
        assertEquals(0, stats.feat(DuelFeat.QUICK_WIN));
        assertEquals(2, stats.rivalsBeaten().size());
        assertEquals(Set.of("desert"), stats.mapsWon());
        assertEquals(0, stats.wins());
    }

    @Test void rivalListIsBounded() {
        var stats = new PlayerDuelStats(UUID.randomUUID(), "Fighter");
        for (int i = 0; i < 150; i++) stats.recordKillWin(Set.of(), List.of(UUID.randomUUID()), "forest");
        assertEquals(100, stats.rivalsBeaten().size());
    }
}
