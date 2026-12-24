package dev.minecraft.warzoneduels.app;

import dev.minecraft.warzoneduels.api.event.DuelLifecycleEvent;
import dev.minecraft.warzoneduels.api.event.DuelLifecycleEvent.Phase;
import dev.minecraft.warzoneduels.domain.DuelEndReason;
import org.bukkit.util.BoundingBox;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/** REQ-048: every announced match is released exactly once, whatever path ends it. */
class DuelLifecycleNotifierTest {
    private final List<DuelLifecycleEvent> events = new ArrayList<>();
    private final DuelLifecycleNotifier notifier = new DuelLifecycleNotifier(events::add);
    private final List<UUID> players = List.of(UUID.randomUUID(), UUID.randomUUID());

    private void start() {
        notifier.started(null, new BoundingBox(0, 0, 0, 5, 5, 5), players, "Colosseum");
    }

    private List<Phase> phases() {
        return events.stream().map(DuelLifecycleEvent::getPhase).toList();
    }

    @Test void normalMatchSharesOneIdAcrossAllPhases() {
        start();
        notifier.ended(DuelEndReason.KILL);
        notifier.released();
        assertEquals(List.of(Phase.STARTED, Phase.ENDED, Phase.RELEASED), phases());
        assertEquals(1, events.stream().map(DuelLifecycleEvent::getMatchId).distinct().count());
        assertEquals("KILL", events.get(1).getReason());
        assertEquals(players, events.get(2).getParticipants());
    }

    @Test void releaseIsSentOnceAndNeverWithoutAStart() {
        notifier.ended(DuelEndReason.DRAW);
        notifier.released();
        start();
        notifier.released();
        notifier.released();
        assertEquals(List.of(Phase.STARTED, Phase.RELEASED), phases());
    }

    @Test void aSecondMatchGetsItsOwnId() {
        start();
        notifier.released();
        start();
        assertNotEquals(events.get(0).getMatchId(), events.get(2).getMatchId());
    }

    @Test void duelServiceReleasesOnEveryPathAndBeforePlayersLeave() throws Exception {
        String service = Files.readString(Path.of("src/main/java/dev/minecraft/warzoneduels/app/DuelService.java")).replace("\r\n", "\n");
        String finish = body(service, "private void finishConcludedDuel(");
        assertTrue(finish.indexOf("lifecycle.released()") >= 0
            && finish.indexOf("lifecycle.released()") < finish.indexOf("finishParticipantExit("), "Release comes before the exit teleport");
        assertTrue(body(service, "public void disable(").contains("lifecycle.released()"), "Plugin disable releases the match");
        assertTrue(body(service, "private void concludeDuel(\n").contains("lifecycle.ended(reason)"));
        String start = body(service, "private boolean startDuel(MatchTeam");
        assertTrue(start.indexOf("teleportToAssignedSpawn(") < start.indexOf("lifecycle.started(")
            && start.indexOf("lifecycle.started(") < start.indexOf("startCountdown("), "Start is announced once everyone is in place");
    }

    private static String body(String source, String boundary) {
        int start = source.indexOf(boundary);
        assertTrue(start >= 0, boundary + " is missing");
        String body = source.substring(start);
        return body.substring(0, body.indexOf("\n    }") + 6);
    }
}
