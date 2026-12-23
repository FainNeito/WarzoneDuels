package dev.minecraft.warzoneduels.app;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Source contracts for REQ-043. */
class MatchStateContractTest {
    private static String source(String path) throws IOException {
        return Files.readString(Path.of("src/main/java/dev/minecraft/warzoneduels/" + path));
    }

    private static String method(String source, String signature) {
        int start = source.indexOf(signature);
        assertTrue(start >= 0, signature);
        return source.substring(start, source.indexOf("\n    }\n", start));
    }

    @Test void startDuelKeepsItsOrder() throws IOException {
        String start = method(source("app/DuelService.java"), "private boolean startDuel(MatchTeam");
        assertTrue(start.indexOf("saveLatestPreDuel(") > start.indexOf("arenaTerrainService.loadSnapshot("));
        assertTrue(start.indexOf("saveLatestPreDuel(") < start.indexOf("prepareCombatant(participant)"));
    }

    @Test void preparationHandlesParticipants() throws IOException {
        String service = source("app/DuelService.java");
        assertTrue(method(service, "public void handleQuit(").contains("cancelPreparingDuel("));
        assertTrue(method(service, "private void cancelPreparingDuel(").contains("refundWagerIfHeld("));
        assertTrue(method(service, "private boolean rejectUnavailableBuilder(").contains("preparingDuel != null"));
        assertTrue(method(service, "public void sendRequest(Player").contains("preparingDuel != null"));
    }

    @Test void resultsUseAccountIds() throws IOException {
        String service = source("app/DuelService.java");
        assertTrue(service.contains("payoutWager(winnerId)"));
        assertFalse(service.contains("payoutWager(onlineWinner)"));
    }

    @Test void claimUpdatesTheEntry() throws IOException {
        String claim = method(source("app/SpoilsService.java"), "public boolean claimSingleItem(");
        assertTrue(claim.contains("entry.mutableItems().set(itemIndex, "));
    }

    @Test void storesUseTheSharedLoader() throws IOException {
        for (String store : new String[] {"PlayerStatsStore", "SpoilsStore", "LoadoutArchiveStore", "RuntimeStateStore"}) {
            assertFalse(source("adapter/bukkit/persistence/" + store + ".java").contains("loadConfiguration("), store);
        }
    }
}
