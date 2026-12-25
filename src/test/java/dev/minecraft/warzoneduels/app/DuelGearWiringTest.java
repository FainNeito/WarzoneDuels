package dev.minecraft.warzoneduels.app;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/** REQ-049: gear is read before the plugin touches the player, and from the archive after a restart. */
class DuelGearWiringTest {
    private final String source = read();

    @Test
    void gearIsReadBeforeThePlayerIsPrepared() {
        int start = source.indexOf("activeDuel = stagedDuel;");
        int gear = source.indexOf("DuelGearReader.read(loadout, participant.getInventory().getHeldItemSlot())", start);
        int prepared = source.indexOf("prepareCombatant(participant);", start);
        assertTrue(start > 0 && gear > start && gear < prepared);
    }

    @Test
    void aResumedMatchUsesTheSavedLoadout() {
        int resumed = source.indexOf("activeDuel = persistedRuntime.activeDuel();");
        int gear = source.indexOf("loadoutArchiveStore.loadLatestPreDuel(participant.playerId())", resumed);
        assertTrue(resumed > 0 && gear > resumed && gear - resumed < 600);
    }

    @Test
    void everyRecordedMatchCarriesTheGear() {
        assertEquals(source.split("duelAnalyticsService\\.recordDuel\\(", -1).length,
            source.split("duelAnalyticsService\\.recordDuel\\([^;]*startingGear\\);", -1).length);
    }

    private static String read() {
        try {
            return Files.readString(Path.of("src/main/java/dev/minecraft/warzoneduels/app/DuelService.java"));
        } catch (java.io.IOException ex) {
            throw new java.io.UncheckedIOException(ex);
        }
    }
}
