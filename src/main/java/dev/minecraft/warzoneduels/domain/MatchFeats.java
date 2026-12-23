package dev.minecraft.warzoneduels.domain;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * What happened during one match that its final result alone does not show.
 * Kept in memory only: a match resumed after a restart never calls begin, so it earns nothing that depends on timing or damage.
 */
public final class MatchFeats {
    private static final long QUICK_WIN_MILLIS = 30_000L;

    private final Set<UUID> hurtPlayerIds = new HashSet<>();
    private final Set<UUID> outnumberedPlayerIds = new HashSet<>();
    private boolean begun;
    private long beganAtMillis;

    /** Combat has opened. */
    public void begin(long nowMillis) {
        hurtPlayerIds.clear();
        outnumberedPlayerIds.clear();
        begun = true;
        beganAtMillis = nowMillis;
    }

    public void hurt(UUID playerId) {
        hurtPlayerIds.add(playerId);
    }

    /** Call after each elimination that leaves the match running. */
    public void eliminated(ActiveDuel duel, Set<UUID> eliminatedPlayerIds) {
        if (!begun || duel == null) {
            return;
        }
        markOutnumbered(duel.teamOne(), duel.teamTwo(), eliminatedPlayerIds);
        markOutnumbered(duel.teamTwo(), duel.teamOne(), eliminatedPlayerIds);
    }

    private void markOutnumbered(MatchTeam team, MatchTeam opponents, Set<UUID> eliminatedPlayerIds) {
        List<MatchParticipant> survivors = TeamMatchPolicy.survivingParticipants(team, eliminatedPlayerIds);
        if (survivors.size() == 1 && TeamMatchPolicy.survivingParticipants(opponents, eliminatedPlayerIds).size() >= 2) {
            outnumberedPlayerIds.add(survivors.getFirst().playerId());
        }
    }

    /** Every member of the winning team with their feats, or nothing unless the match ended by a kill. */
    public Map<UUID, Set<DuelFeat>> earned(ActiveDuel duel, UUID winnerId, DuelEndReason reason, long nowMillis) {
        if (reason != DuelEndReason.KILL || duel == null || winnerId == null || duel.teamOf(winnerId) == null) {
            return Map.of();
        }
        MatchTeam winners = duel.teamOf(winnerId);
        Map<UUID, Set<DuelFeat>> earned = new LinkedHashMap<>();
        for (MatchParticipant winner : winners.participants()) {
            Set<DuelFeat> feats = EnumSet.noneOf(DuelFeat.class);
            if (winners.size() == 1) {
                addSoloFeats(feats, winner.playerId(), nowMillis);
            } else if (winners.size() == 2) {
                feats.add(DuelFeat.DUO_WIN);
            } else {
                feats.add(DuelFeat.TRIO_WIN);
            }
            if (outnumberedPlayerIds.contains(winner.playerId())) {
                feats.add(DuelFeat.OUTNUMBERED_WIN);
            }
            earned.put(winner.playerId(), feats);
        }
        return earned;
    }

    private void addSoloFeats(Set<DuelFeat> feats, UUID playerId, long nowMillis) {
        if (!begun) {
            return;
        }
        if (nowMillis - beganAtMillis <= QUICK_WIN_MILLIS) {
            feats.add(DuelFeat.QUICK_WIN);
        }
        if (!hurtPlayerIds.contains(playerId)) {
            feats.add(DuelFeat.FLAWLESS_WIN);
        }
    }
}
