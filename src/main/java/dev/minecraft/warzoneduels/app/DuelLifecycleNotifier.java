package dev.minecraft.warzoneduels.app;

import dev.minecraft.warzoneduels.api.event.DuelLifecycleEvent;
import dev.minecraft.warzoneduels.domain.DuelEndReason;
import org.bukkit.World;
import org.bukkit.util.BoundingBox;

import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

/** Announces the current match to other plugins (REQ-048). Main thread only. */
final class DuelLifecycleNotifier {
    private final Consumer<DuelLifecycleEvent> publisher;
    private DuelLifecycleEvent current;

    DuelLifecycleNotifier(Consumer<DuelLifecycleEvent> publisher) {
        this.publisher = publisher;
    }

    void started(World world, BoundingBox arena, List<UUID> participants, String mapName) {
        released();
        current = new DuelLifecycleEvent(DuelLifecycleEvent.Phase.STARTED, UUID.randomUUID(), world, arena, participants, mapName, "");
        publisher.accept(current);
    }

    void ended(DuelEndReason reason) {
        if (current != null) {
            current = next(DuelLifecycleEvent.Phase.ENDED, reason.name());
            publisher.accept(current);
        }
    }

    void released() {
        if (current != null) {
            DuelLifecycleEvent event = next(DuelLifecycleEvent.Phase.RELEASED, current.getReason());
            current = null;
            publisher.accept(event);
        }
    }

    private DuelLifecycleEvent next(DuelLifecycleEvent.Phase phase, String reason) {
        return new DuelLifecycleEvent(phase, current.getMatchId(), current.getWorld(), current.getArena(),
            current.getParticipants(), current.getMapName(), reason);
    }
}
