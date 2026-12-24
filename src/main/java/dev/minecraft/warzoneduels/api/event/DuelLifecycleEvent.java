package dev.minecraft.warzoneduels.api.event;

import org.bukkit.World;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.bukkit.util.BoundingBox;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Tells other plugins when a match occupies the arena. Fired on the main thread and not
 * cancellable. Every STARTED is followed by exactly one RELEASED with the same match ID, and by ENDED in between when
 * the match has a result.
 */
public final class DuelLifecycleEvent extends Event {
    public enum Phase {
        /** The map is loaded and every participant stands on their plate; the countdown is about to begin. */
        STARTED,
        /** The result is decided. Players may stay in the arena for the victory moment. */
        ENDED,
        /** Participants are about to leave and the arena is about to be reset. */
        RELEASED
    }

    private static final HandlerList HANDLERS = new HandlerList();
    private final Phase phase;
    private final UUID matchId;
    private final World world;
    private final BoundingBox arena;
    private final List<UUID> participants;
    private final String mapName;
    private final String reason;

    public DuelLifecycleEvent(Phase phase, UUID matchId, World world, BoundingBox arena, List<UUID> participants,
                              String mapName, String reason) {
        this.phase = Objects.requireNonNull(phase, "phase");
        this.matchId = Objects.requireNonNull(matchId, "matchId");
        this.world = world;
        this.arena = arena.clone();
        this.participants = List.copyOf(participants);
        this.mapName = mapName;
        this.reason = reason;
    }

    public Phase getPhase() {
        return phase;
    }

    /** Unique to this match. Not stored in duel history. */
    public UUID getMatchId() {
        return matchId;
    }

    public World getWorld() {
        return world;
    }

    /** Whole-block bounds of the arena; the maximum is exclusive. */
    public BoundingBox getArena() {
        return arena.clone();
    }

    public List<UUID> getParticipants() {
        return participants;
    }

    public String getMapName() {
        return mapName;
    }

    /** A DuelEndReason name, or an empty string before the match has a result. */
    public String getReason() {
        return reason;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
