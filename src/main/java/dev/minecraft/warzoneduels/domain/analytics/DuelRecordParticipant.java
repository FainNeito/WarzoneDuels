package dev.minecraft.warzoneduels.domain.analytics;

import java.util.UUID;

/** {@code gear} is what the player brought into the match, or null when it is not known. */
public record DuelRecordParticipant(UUID playerId, String playerName, int teamIndex, boolean winner, DuelGear gear) {
    public DuelRecordParticipant {
        if (playerId == null || playerName == null || playerName.isBlank()) {
            throw new IllegalArgumentException("An analytics participant requires an id and name.");
        }
        if (teamIndex != 1 && teamIndex != 2) {
            throw new IllegalArgumentException("Analytics team index must be 1 or 2.");
        }
    }

    public DuelRecordParticipant(UUID playerId, String playerName, int teamIndex, boolean winner) {
        this(playerId, playerName, teamIndex, winner, null);
    }
}
